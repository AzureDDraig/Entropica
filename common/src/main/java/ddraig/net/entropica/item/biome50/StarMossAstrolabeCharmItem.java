package ddraig.net.entropica.item.biome50;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * I1 — Star-Moss Astrolabe Charm ({@code entropica:star_moss_astrolabe_charm}) — Astral-Marble &amp;
 * Auroral-Moss pocket astrolabe for Biome #50 ({@code 4.50 Astral Grove}).
 * <ul>
 *   <li>Stores {@code 0–100} Astral/Overgrowth Materia (newly crafted charms start at {@code 100}).</li>
 *   <li><b>Passive in Hotbar or Offhand</b> ({@code >= 5 Materia}): suppresses {@code Darkness} and outlines
 *       invisible or mist-cloaked stalkers within {@code 14} blocks in glowing cyan ({@code Glowing}).</li>
 *   <li><b>Right-Click — Starfall Canopy Pulse</b> ({@code -10 Materia}, {@code 10s} cooldown): clears
 *       {@code Darkness} &amp; {@code Blindness}, grants {@code 10s} of {@code Night Vision}, {@code Slow Falling},
 *       and {@code Jump Boost II}, and outlines nearby hostile monsters within {@code 18} blocks for {@code 8s}.</li>
 *   <li><b>Rechargeable</b> at a {@code Star-Dew Condenser}, while bathing in {@code Liquid Starlight},
 *       or via Shift-Right-Click with Astral/Overgrowth Essences, Ampoules, or {@code Stardust Fragments}.</li>
 * </ul>
 */
public class StarMossAstrolabeCharmItem extends Item {

    public static final String NBT_STORED_MATERIA = "StoredMateria";
    public static final String NBT_INITIALIZED = "AstrolabeInitialized";
    public static final int MAX_MATERIA = 100;
    public static final int PASSIVE_MIN_MATERIA = 5;
    public static final int PULSE_MATERIA_COST = 10;
    public static final int PULSE_COOLDOWN_TICKS = 200; // 10 seconds
    public static final double PASSIVE_REVEAL_RADIUS = 14.0D;
    public static final double ACTIVE_PULSE_RADIUS = 18.0D;

    private static final DustParticleOptions STARLIGHT_CYAN_DUST = new DustParticleOptions(0x67E8F9, 0.72F);
    private static final DustParticleOptions STARLIGHT_VIOLET_DUST = new DustParticleOptions(0xA855F7, 0.68F);

    public StarMossAstrolabeCharmItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static int getStoredMateria(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        if (!tag.getBoolean(NBT_INITIALIZED).orElse(false) && !tag.contains(NBT_STORED_MATERIA)) {
            return MAX_MATERIA;
        }
        return Mth.clamp(tag.getInt(NBT_STORED_MATERIA).orElse(0), 0, MAX_MATERIA);
    }

    public static void setStoredMateria(ItemStack stack, int amount) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        int clamped = Mth.clamp(amount, 0, MAX_MATERIA);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putBoolean(NBT_INITIALIZED, true);
            tag.putInt(NBT_STORED_MATERIA, clamped);
        });
    }

    public static boolean isAcceptedFuelMateria(EssenceType type) {
        return type == EssenceType.ASTRAL
                || type == EssenceType.OVERGROWTH
                || type == EssenceType.MIRAGE
                || type == EssenceType.RADIANT;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getStoredMateria(stack) / (float) MAX_MATERIA);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        int stored = getStoredMateria(stack);
        if (stored >= 50) {
            return 0x67E8F9; // Starlight Cyan
        }
        if (stored >= PASSIVE_MIN_MATERIA) {
            return 0xA855F7; // Astral Violet
        }
        return 0x64748B;     // Dormant Slate
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!(entity instanceof Player player) || !player.isAlive() || player.isSpectator()) {
            return;
        }

        // Active passively in hotbar (slots 0..8) or offhand
        boolean inHotbarOrOffhand = (slot == EquipmentSlot.OFFHAND) || isInPlayerHotbar(player, stack);
        if (!inHotbarOrOffhand) {
            return;
        }

        int stored = getStoredMateria(stack);
        if (stored < PASSIVE_MIN_MATERIA || level.getGameTime() % 20L != 0L) {
            return;
        }

        boolean performedWard = false;
        if (player.hasEffect(MobEffects.DARKNESS)) {
            player.removeEffect(MobEffects.DARKNESS);
            performedWard = true;
        }

        AABB scanBox = player.getBoundingBox().inflate(PASSIVE_REVEAL_RADIUS);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                scanBox,
                e -> e != player && e.isAlive() && isCloakedOrStalkerTarget(e)
        );
        for (LivingEntity target : targets) {
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 65, 0, true, true, true));
            performedWard = true;
        }

        // Gentle Materia upkeep only when actively suppressing Darkness or revealing stalkers (every 8 seconds)
        if (performedWard && level.getGameTime() % 160L == 0L) {
            setStoredMateria(stack, stored - 1);
        }
    }

    private static boolean isInPlayerHotbar(Player player, ItemStack stack) {
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i) == stack) {
                return true;
            }
        }
        return false;
    }

    public static boolean isCloakedOrStalkerTarget(LivingEntity entity) {
        if (entity.isInvisible()) {
            return true;
        }
        String path = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
        return path.contains("astral_mirage_stalker") || path.contains("mirage") || path.contains("nighthaunt");
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack charmStack = player.getItemInHand(hand);

        // 1. Shift-Right-Click: Refuel from Astral/Overgrowth Materia item in opposite hand!
        if (player.isShiftKeyDown()) {
            InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            ItemStack fuelStack = player.getItemInHand(otherHand);
            if (tryRefuelFromStack(level, player, otherHand, charmStack, fuelStack)) {
                return InteractionResult.SUCCESS;
            }
        }

        // 2. Right-Click: Starfall Canopy Pulse (-10 Materia, 10s cooldown)
        int stored = getStoredMateria(charmStack);
        if (stored < PULSE_MATERIA_COST) {
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.literal("Star-Moss Astrolabe Charm needs at least "
                                + PULSE_MATERIA_COST + " Materia (" + stored + "/" + MAX_MATERIA + ").")
                        .withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (!player.getAbilities().instabuild) {
                setStoredMateria(charmStack, stored - PULSE_MATERIA_COST);
            }
            player.getCooldowns().addCooldown(charmStack, PULSE_COOLDOWN_TICKS);

            player.removeEffect(MobEffects.DARKNESS);
            player.removeEffect(MobEffects.BLINDNESS);
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 200, 1, false, true, true));

            AABB pulseBox = player.getBoundingBox().inflate(ACTIVE_PULSE_RADIUS);
            List<LivingEntity> hostiles = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    pulseBox,
                    e -> e != player && e.isAlive() && (e instanceof Enemy || isCloakedOrStalkerTarget(e))
            );
            for (LivingEntity target : hostiles) {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0, false, true, true));
            }

            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    18, 0.75D, 0.55D, 0.75D, 0.05D);
            serverLevel.sendParticles(STARLIGHT_CYAN_DUST,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    16, 0.85D, 0.50D, 0.85D, 0.03D);
            serverLevel.sendParticles(STARLIGHT_VIOLET_DUST,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    12, 0.85D, 0.50D, 0.85D, 0.03D);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 0.9F, 1.35F);
        }

        return InteractionResult.SUCCESS;
    }

    public static boolean tryRefuelFromStack(Level level, Player player, InteractionHand fuelHand,
                                             ItemStack charmStack, ItemStack fuelStack) {
        if (fuelStack.isEmpty()) {
            return false;
        }
        int current = getStoredMateria(charmStack);
        if (current >= MAX_MATERIA) {
            return false;
        }

        int gain = 0;
        Item remainder = null;
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(fuelStack.getItem());
        if (Entropica.MODID.equals(key.getNamespace())) {
            String path = key.getPath();
            if ("stardust_fragment".equals(path) || "mirage_dust".equals(path)) {
                gain = 20;
            } else if ("stardust_nectar".equals(path)) {
                gain = 35;
                remainder = Items.GLASS_BOTTLE;
            } else if ("starlight_draught_ampoule".equals(path)) {
                gain = 35;
                remainder = BuiltInRegistries.ITEM.getOptional(
                        ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "small_ampoule")).orElse(null);
            }
        }
        if (gain <= 0) {
            if (fuelStack.getItem() instanceof EssenceAmpouleItem amp) {
                if (isAcceptedFuelMateria(EssenceAmpouleItem.getEssenceType(fuelStack))) {
                    gain = amp.getTier() == 1 ? 25 : (amp.getTier() == 2 ? 50 : 100);
                    String emptyId = amp.getTier() <= 1 ? "small_ampoule" : (amp.getTier() == 2 ? "medium_ampoule" : "large_ampoule");
                    remainder = BuiltInRegistries.ITEM.getOptional(
                            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, emptyId)).orElse(null);
                }
            } else if (fuelStack.getItem() instanceof EssenceItem ess) {
                if (isAcceptedFuelMateria(EssenceItem.getEssenceType(fuelStack))) {
                    gain = ess.getTier() <= 0 ? 15 : (ess.getTier() == 1 ? 25 : (ess.getTier() == 2 ? 50 : 85));
                }
            }
        }

        if (gain <= 0) {
            return false;
        }
        if (!level.isClientSide()) {
            setStoredMateria(charmStack, current + gain);
            if (!player.getAbilities().instabuild) {
                fuelStack.shrink(1);
                if (remainder != null && remainder != Items.AIR) {
                    ItemStack empty = new ItemStack(remainder);
                    if (fuelStack.isEmpty()) {
                        player.setItemInHand(fuelHand, empty);
                    } else if (!player.getInventory().add(empty)) {
                        player.drop(empty, false);
                    }
                }
            }
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.30F);
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        int stored = getStoredMateria(stack);
        tooltipComponents.accept(Component.literal("Stored Astral Materia: " + stored + " / " + MAX_MATERIA)
                .withStyle(stored >= PASSIVE_MIN_MATERIA ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal("Hotbar/Offhand: Reveals cloaked stalkers within 14m & wards Darkness")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltipComponents.accept(Component.literal("Right-Click (-10 Materia): Starfall Canopy Pulse (Night Vision, Slow Falling & Jump II)")
                .withStyle(ChatFormatting.GRAY));
    }
}
