package ddraig.net.entropica.item.biome48;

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
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * I1 — Dust-Woven Heath Talisman ({@code entropica:dust_woven_talisman}) — Copper, {@code Tough-Fiber},
 * and dry olive-moss talisman cradling a glowing {@code Dust-Core Shard}, native to {@code 4.48 Dust-Silt Heath}.
 * <ul>
 *   <li>Stores {@code 0–100} Dust / Overgrowth Materia in {@link DataComponents#CUSTOM_DATA} ({@code "StoredMateria"}).</li>
 *   <li><b>Passive Dust-Haze Sight</b>: While carried on the hotbar or offhand with {@code >= 5 Materia},
 *       parts the {@code 20}-block dry dust fog of {@code Dust-Silt Heath} and automatically scrubs away
 *       {@link MobEffects#BLINDNESS} from {@code Wind-Blown Dust Scrub} or dust blasts ({@code -2 Materia} on active scrub).</li>
 *   <li><b>Right-Click ({@code -10 Materia}, {@code 10s} cooldown)</b>: Unleashes a {@code 5.0}-block
 *       {@code Silt-Squall Gust} that clears {@code Blindness}, {@code Darkness}, and {@code Slowness},
 *       grants {@code 8s} {@code Speed I} + {@code Slow Falling}, and blasts nearby hostile monsters backward
 *       in a blinding {@code 4s} dust puff.</li>
 * </ul>
 */
public class DustWovenTalismanItem extends Item {

    public static final ResourceLocation ITEM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "dust_woven_talisman");
    public static final ResourceLocation DUST_CORE_SHARD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "dust_core_shard");

    public static final String NBT_STORED_MATERIA = "StoredMateria";
    public static final int MAX_MATERIA = 100;
    public static final int PASSIVE_CLARITY_MIN_MATERIA = 5;
    public static final int PASSIVE_BLIND_CLEANSE_COST = 2;
    public static final int COST_PER_USE = 10;
    public static final int COOLDOWN_TICKS = 200;     // 10.0s
    public static final int BUFF_TICKS = 160;         // 8.0s
    public static final int MONSTER_BLIND_TICKS = 80; // 4.0s
    public static final double GUST_RADIUS = 5.0D;
    public static final int BAR_COLOR = 0xD97706;

    private static final DustParticleOptions SILT_OCHRE_DUST = new DustParticleOptions(0xC9B48C, 0.85F);
    private static final DustParticleOptions CORE_CRIMSON_DUST = new DustParticleOptions(0xEF4444, 0.72F);
    private static final DustParticleOptions OLIVE_MOSS_DUST = new DustParticleOptions(0x8B945E, 0.75F);

    public DustWovenTalismanItem(Properties properties) {
        super(properties
                .stacksTo(1)
                .rarity(Rarity.RARE)
                .component(DataComponents.CUSTOM_DATA, createPrechargedData()));
    }

    private static CustomData createPrechargedData() {
        CompoundTag tag = new CompoundTag();
        tag.putInt(NBT_STORED_MATERIA, MAX_MATERIA);
        return CustomData.of(tag);
    }

    public static int getStoredMateria(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return Mth.clamp(data.copyTag().getInt(NBT_STORED_MATERIA).orElse(0), 0, MAX_MATERIA);
    }

    public static void setStoredMateria(ItemStack stack, int value) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        int clamped = Mth.clamp(value, 0, MAX_MATERIA);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(NBT_STORED_MATERIA, clamped));
    }

    public static ItemStack createChargedStack(Item item) {
        ItemStack stack = new ItemStack(item);
        setStoredMateria(stack, MAX_MATERIA);
        return stack;
    }

    public static boolean isAcceptedEssence(EssenceType type) {
        return type == EssenceType.DUST || type == EssenceType.OVERGROWTH || type == EssenceType.EARTH;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        setStoredMateria(stack, MAX_MATERIA);
        return stack;
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player) {
        super.onCraftedBy(stack, player);
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        if (!data.copyTag().contains(NBT_STORED_MATERIA)) {
            setStoredMateria(stack, MAX_MATERIA);
        }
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
        return getStoredMateria(stack) >= COST_PER_USE ? BAR_COLOR : 0x78716C;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!(entity instanceof Player player) || !player.isAlive()) {
            return;
        }
        int stored = getStoredMateria(stack);
        if (stored < PASSIVE_CLARITY_MIN_MATERIA || !isOnHotbarOrOffhand(player, stack)) {
            return;
        }
        if (player.hasEffect(MobEffects.BLINDNESS)) {
            player.removeEffect(MobEffects.BLINDNESS);
            if (!player.getAbilities().instabuild) {
                setStoredMateria(stack, Math.max(0, stored - PASSIVE_BLIND_CLEANSE_COST));
            }
            level.sendParticles(SILT_OCHRE_DUST,
                    player.getX(), player.getY() + 1.2D, player.getZ(),
                    6, 0.25D, 0.20D, 0.25D, 0.02D);
        }
    }

    private static boolean isOnHotbarOrOffhand(Player player, ItemStack target) {
        if (player.getOffhandItem() == target) {
            return true;
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i) == target) {
                return true;
            }
        }
        return false;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        int current = getStoredMateria(stack);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                int added = trySiphonFromInventory(player, stack, MAX_MATERIA - current);
                if (added > 0) {
                    serverLevel.playSound(null, player.blockPosition(),
                            SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.28F);
                    player.displayClientMessage(Component.literal("Infused +" + added + " Dust / Overgrowth Materia ("
                                    + getStoredMateria(stack) + "/" + MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.GOLD), true);
                } else if (current >= MAX_MATERIA) {
                    player.displayClientMessage(Component.literal("Dust-Woven Heath Talisman is already full (100/100 Materia).")
                            .withStyle(ChatFormatting.GOLD), true);
                } else {
                    player.displayClientMessage(Component.literal("Carry Dust-Core Shards or Dust/Overgrowth Essences to recharge!")
                            .withStyle(ChatFormatting.RED), true);
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (current < COST_PER_USE && !player.getAbilities().instabuild) {
            if (!level.isClientSide()) {
                trySiphonFromInventory(player, stack, COST_PER_USE);
                current = getStoredMateria(stack);
                if (current < COST_PER_USE) {
                    player.displayClientMessage(Component.literal("Dust-Woven Heath Talisman needs 10 Dust / Overgrowth Materia!")
                            .withStyle(ChatFormatting.RED), true);
                    level.playSound(null, player.blockPosition(),
                            SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.7F, 1.2F);
                    return InteractionResult.FAIL;
                }
            } else if (!hasFuelPreview(player)) {
                return InteractionResult.FAIL;
            }
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (!player.getAbilities().instabuild) {
                setStoredMateria(stack, getStoredMateria(stack) - COST_PER_USE);
            }
            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            player.awardStat(Stats.ITEM_USED.get(this));

            // 1. Cleanse Blindness, Darkness, and Slowness
            player.removeEffect(MobEffects.BLINDNESS);
            player.removeEffect(MobEffects.DARKNESS);
            player.removeEffect(MobEffects.SLOWNESS);

            // 2. Grant 8s Speed I + Slow Falling (wind-light heath stride)
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, BUFF_TICKS, 0, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, BUFF_TICKS, 0, false, true, true));
            player.resetFallDistance();

            // 3. Swirling 5-block Silt-Squall Gust knocking back & blinding nearby hostile monsters
            double cx = player.getX();
            double cy = player.getY();
            double cz = player.getZ();
            double maxSq = GUST_RADIUS * GUST_RADIUS;
            AABB box = player.getBoundingBox().inflate(GUST_RADIUS, 2.5D, GUST_RADIUS);
            List<Monster> monsters = serverLevel.getEntitiesOfClass(
                    Monster.class,
                    box,
                    m -> m.isAlive() && m.distanceToSqr(cx, cy, cz) <= maxSq
            );
            for (Monster monster : monsters) {
                double dx = monster.getX() - cx;
                double dz = monster.getZ() - cz;
                double len = Math.max(0.05D, Math.hypot(dx, dz));
                Vec3 push = new Vec3((dx / len) * 1.15D, 0.36D, (dz / len) * 1.15D);
                monster.setDeltaMovement(monster.getDeltaMovement().add(push));
                monster.hurtMarked = true;
                monster.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, MONSTER_BLIND_TICKS, 0, false, true, true));
                monster.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, MONSTER_BLIND_TICKS, 1, false, true, true));
                serverLevel.sendParticles(SILT_OCHRE_DUST,
                        monster.getX(), monster.getY() + 0.7D, monster.getZ(),
                        10, 0.28D, 0.28D, 0.28D, 0.03D);
            }

            for (int i = 0; i < 24; i++) {
                double ang = (i / 24.0D) * (Math.PI * 2.0D);
                double rx = cx + Math.cos(ang) * 2.1D;
                double rz = cz + Math.sin(ang) * 2.1D;
                DustParticleOptions opt = (i % 5 == 0) ? CORE_CRIMSON_DUST : ((i % 3 == 0) ? OLIVE_MOSS_DUST : SILT_OCHRE_DUST);
                serverLevel.sendParticles(opt, rx, cy + 0.35D + (i % 4) * 0.2D, rz, 2, 0.12D, 0.08D, 0.12D, 0.02D);
            }
            serverLevel.sendParticles(ParticleTypes.ASH, cx, cy + 1.0D, cz, 18, 0.85D, 0.45D, 0.85D, 0.03D);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.9F, 1.18F);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.SAND_PLACE, SoundSource.PLAYERS, 0.75F, 1.22F);
        }

        return InteractionResult.SUCCESS;
    }

    private static boolean hasFuelPreview(Player player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (fuelValue(inv.getItem(i)) > 0) {
                return true;
            }
        }
        return fuelValue(player.getOffhandItem()) > 0;
    }

    private static int fuelValue(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        Item item = stack.getItem();
        if (item instanceof EssenceItem essenceItem && isAcceptedEssence(EssenceItem.getEssenceType(stack))) {
            int tier = essenceItem.getTier();
            return tier <= 0 ? 12 : (tier == 1 ? 25 : (tier == 2 ? 50 : 90));
        }
        if (item instanceof EssenceAmpouleItem ampoule && isAcceptedEssence(EssenceAmpouleItem.getEssenceType(stack))) {
            return ampoule.getTier() == 1 ? 25 : (ampoule.getTier() == 2 ? 50 : 100);
        }
        if (DUST_CORE_SHARD_ID.equals(BuiltInRegistries.ITEM.getKey(item))) {
            return 35;
        }
        return 0;
    }

    private static int trySiphonFromInventory(Player player, ItemStack talismanStack, int needed) {
        if (needed <= 0) {
            return 0;
        }
        int remaining = Math.min(needed, MAX_MATERIA - getStoredMateria(talismanStack));
        int totalAdded = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
            ItemStack s = inv.getItem(i);
            int val = fuelValue(s);
            if (val <= 0) {
                continue;
            }
            Item item = s.getItem();
            Item emptyVessel = null;
            if (item instanceof EssenceAmpouleItem amp) {
                String id = amp.getTier() <= 1 ? "small_ampoule" : (amp.getTier() == 2 ? "medium_ampoule" : "large_ampoule");
                emptyVessel = BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, id)).orElse(null);
            }
            s.shrink(1);
            if (emptyVessel != null) {
                ItemStack ret = new ItemStack(emptyVessel);
                if (!inv.add(ret)) {
                    player.drop(ret, false);
                }
            }
            int gain = Math.min(MAX_MATERIA - getStoredMateria(talismanStack), val);
            setStoredMateria(talismanStack, getStoredMateria(talismanStack) + gain);
            totalAdded += gain;
            remaining -= gain;
        }
        return totalAdded;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        int stored = getStoredMateria(stack);
        tooltipComponents.accept(Component.literal("Stored Dust / Overgrowth Materia: " + stored + " / " + MAX_MATERIA)
                .withStyle(stored >= PASSIVE_CLARITY_MIN_MATERIA ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal("Passive (Hotbar/Offhand, >= 5 Materia): Parts dry heath dust fog & clears Dust-Scrub blindness")
                .withStyle(ChatFormatting.YELLOW));
        tooltipComponents.accept(Component.literal("Right-Click (-10 Materia): Silt-Squall Gust — 8s Speed I + Slow Falling & blinds nearby foes")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.accept(Component.literal("Sneak + Right-Click: Recharge from Dust-Core Shards or Dust/Overgrowth Essences")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
