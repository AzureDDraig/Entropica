package ddraig.net.entropica.item.biome44;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.VitaeCoreBlockEntity;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.VisFumeAmpouleItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Wind-Runner's Feather ({@code entropica:wind_runner_feather}) — Canonical Sky-Chest relic of the
 * {@code Zephyr Gale Obelisk} ({@code Structure 11}) and craftable storm-plume of {@code 4.44 Storm-Swept Plains}.
 * <ul>
 *   <li>Stores {@code 0–100} Storm/Aura Materia in {@link DataComponents#CUSTOM_DATA} ({@code "StoredMateria"}),
 *       starting at {@code 100} when crafted or created via {@link #createChargedStack()}.</li>
 *   <li><b>Right-Click ({@code -10 Materia}, {@code 1.2s} cooldown)</b>: Launches the wielder along their look vector
 *       ({@code 1.30D} normal, {@code 1.95D} [{@code 1.5x}] in rain or thunderstorms, plus {@code +0.42D} lift),
 *       resets fall distance, and grants {@code 6s Slow Falling} + {@code 4s Speed II}. Automatically siphons
 *       {@code 10 Storm Materia} from any carried {@code Storm Capacitor} (or Storm/Aura Essence) when below {@code 10}!</li>
 *   <li><b>Held in Mainhand or Offhand</b>: Cushions and resets dangerous fall distance ({@code > 3.2} blocks)
 *       whenever at least {@code 2} Materia is stored (or a charged {@code Storm Capacitor} is carried).</li>
 * </ul>
 */
public class WindRunnerFeatherItem extends Item {

    public static final ResourceLocation ITEM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_runner_feather");

    public static final String NBT_STORED_MATERIA = "StoredMateria";
    public static final int MAX_MATERIA = 100;
    public static final int COST_PER_GALE = 10;
    public static final int GALE_COOLDOWN_TICKS = 24;
    public static final double NORMAL_LAUNCH_SPEED = 1.30D;
    public static final double STORM_LAUNCH_SPEED = 1.95D; // 1.5x during rain or thunderstorms
    public static final double UPWARD_LIFT = 0.42D;
    public static final float CUSHION_FALL_THRESHOLD = 3.2F;
    public static final int BAR_COLOR = 0x5EEBFF;

    public WindRunnerFeatherItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.RARE));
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

    public static ItemStack createChargedStack() {
        Item feather = BuiltInRegistries.ITEM.getValue(ITEM_ID);
        return createChargedStack(feather);
    }

    public static ItemStack createChargedStack(Item featherItem) {
        ItemStack stack = new ItemStack(featherItem);
        setStoredMateria(stack, MAX_MATERIA);
        return stack;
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
        return getStoredMateria(stack) >= COST_PER_GALE ? BAR_COLOR : 0x4A6B74;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        int current = getStoredMateria(stack);

        // Sneak + Right-Click manually refills up to MAX_MATERIA from Storm Capacitors or Storm/Aura Essences
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                int added = trySiphonFromInventory(player, stack, MAX_MATERIA - current);
                if (added > 0) {
                    serverLevel.playSound(null, player.blockPosition(),
                            SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.4F);
                    player.displayClientMessage(Component.literal("Siphoned +" + added + " Storm Materia ("
                                    + getStoredMateria(stack) + "/" + MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.AQUA), true);
                } else if (current >= MAX_MATERIA) {
                    player.displayClientMessage(Component.literal("Wind-Runner's Feather is already full (100/100 Storm Materia).")
                            .withStyle(ChatFormatting.AQUA), true);
                } else {
                    player.displayClientMessage(Component.literal("Carry a charged Storm Capacitor or Storm/Aura Essence to recharge!")
                            .withStyle(ChatFormatting.RED), true);
                }
            }
            return InteractionResult.SUCCESS;
        }

        // Auto-siphon 10 Storm Materia from carried Storm Capacitor (or Storm/Aura Essence) when charge < 10
        if (current < COST_PER_GALE && !player.getAbilities().instabuild) {
            if (!level.isClientSide()) {
                trySiphonFromInventory(player, stack, COST_PER_GALE);
                current = getStoredMateria(stack);
                if (current < COST_PER_GALE) {
                    player.displayClientMessage(Component.literal("Wind-Runner's Feather needs 10 Storm/Aura Materia! Carry a charged Storm Capacitor or Storm Essence.")
                            .withStyle(ChatFormatting.RED), true);
                    level.playSound(null, player.blockPosition(),
                            SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.7F, 1.25F);
                    return InteractionResult.FAIL;
                }
            } else if (!canAutoSiphonClientPreview(player)) {
                return InteractionResult.FAIL;
            }
        }

        boolean stormBoosted = level.isRaining() || level.isThundering();
        double launchSpeed = stormBoosted ? STORM_LAUNCH_SPEED : NORMAL_LAUNCH_SPEED;
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(
                look.x * launchSpeed,
                look.y * launchSpeed + UPWARD_LIFT,
                look.z * launchSpeed
        );
        player.hurtMarked = true;
        player.resetFallDistance();

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (!player.getAbilities().instabuild) {
                setStoredMateria(stack, getStoredMateria(stack) - COST_PER_GALE);
            }
            player.getCooldowns().addCooldown(stack, GALE_COOLDOWN_TICKS);
            player.awardStat(Stats.ITEM_USED.get(this));

            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120, 0, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 80, 1, false, true, true));

            serverLevel.sendParticles(ParticleTypes.GUST,
                    player.getX(), player.getY() + 0.35D, player.getZ(),
                    2, 0.25D, 0.15D, 0.25D, 0.01D);
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    player.getX(), player.getY() + 0.2D, player.getZ(),
                    16, 0.35D, 0.18D, 0.35D, 0.08D);
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    player.getX(), player.getY() + 0.5D, player.getZ(),
                    stormBoosted ? 18 : 10, 0.35D, 0.25D, 0.35D, 0.12D);

            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.95F, stormBoosted ? 1.3F : 1.15F);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 0.85F, 1.2F);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        boolean heldInHand = slot == EquipmentSlot.MAINHAND
                || slot == EquipmentSlot.OFFHAND
                || living.getMainHandItem() == stack
                || living.getOffhandItem() == stack;
        if (!heldInHand || entity.fallDistance <= CUSHION_FALL_THRESHOLD) {
            return;
        }

        boolean hasCharge = getStoredMateria(stack) >= 2
                || (living instanceof Player player
                && (player.getAbilities().instabuild || hasChargedStormCapacitor(player, 2)));
        if (!hasCharge) {
            return;
        }

        Vec3 dm = entity.getDeltaMovement();
        if (dm.y < -0.52D) {
            entity.setDeltaMovement(dm.x, -0.52D, dm.z);
            entity.hurtMarked = true;
        }
        entity.resetFallDistance();
        level.sendParticles(ParticleTypes.CLOUD,
                entity.getX(), entity.getY() + 0.05D, entity.getZ(),
                2, 0.2D, 0.05D, 0.2D, 0.01D);
    }

    public static boolean hasChargedStormCapacitor(Player player, int minMateria) {
        if (player == null) {
            return false;
        }
        if (player.getOffhandItem().getItem() instanceof StormCapacitorBlockItem
                && StormCapacitorBlockItem.getStoredMateria(player.getOffhandItem()) >= minMateria) {
            return true;
        }
        if (player.getMainHandItem().getItem() instanceof StormCapacitorBlockItem
                && StormCapacitorBlockItem.getStoredMateria(player.getMainHandItem()) >= minMateria) {
            return true;
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.getItem() instanceof StormCapacitorBlockItem
                    && StormCapacitorBlockItem.getStoredMateria(s) >= minMateria) {
                return true;
            }
        }
        return false;
    }

    private static boolean canAutoSiphonClientPreview(Player player) {
        if (hasChargedStormCapacitor(player, 1)) {
            return true;
        }
        if (isAcceptedFuelItem(player.getOffhandItem())) {
            return true;
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (isAcceptedFuelItem(inv.getItem(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAcceptedEssence(EssenceType type) {
        return type == EssenceType.STORM
                || type == EssenceType.AURA
                || type == EssenceType.LIGHTNING
                || type == EssenceType.AIR;
    }

    private static boolean isAcceptedFuelItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof VisFumeAmpouleItem) {
            return isAcceptedEssence(VisFumeAmpouleItem.getEssenceType(stack));
        }
        if (stack.getItem() instanceof EssenceAmpouleItem) {
            return isAcceptedEssence(EssenceAmpouleItem.getEssenceType(stack));
        }
        if (stack.getItem() instanceof EssenceItem) {
            return isAcceptedEssence(EssenceItem.getEssenceType(stack));
        }
        return false;
    }

    public static int trySiphonFromInventory(Player player, ItemStack feather, int requestedAmount) {
        int current = getStoredMateria(feather);
        int maxPossible = Math.min(Math.max(0, requestedAmount), MAX_MATERIA - current);
        if (maxPossible <= 0) {
            return 0;
        }

        int totalAdded = 0;

        // 1. Siphon directly from carried Storm Capacitors first (offhand -> inventory)
        totalAdded += siphonFromCapacitorStack(player, player.getOffhandItem(), maxPossible - totalAdded);
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && totalAdded < maxPossible; i++) {
            ItemStack invStack = inv.getItem(i);
            if (invStack == feather || invStack.isEmpty()) {
                continue;
            }
            totalAdded += siphonFromCapacitorStack(player, invStack, maxPossible - totalAdded);
        }

        if (totalAdded > 0) {
            setStoredMateria(feather, current + totalAdded);
            current = getStoredMateria(feather);
        }

        // 2. If still short, draw from Storm / Aura / Lightning / Air Ampoules or Essences
        if (totalAdded < requestedAmount && current < MAX_MATERIA) {
            int fromOffhand = tryConsumeEssenceFuelStack(player, player.getOffhandItem(), MAX_MATERIA - current);
            if (fromOffhand > 0) {
                setStoredMateria(feather, current + fromOffhand);
                return totalAdded + fromOffhand;
            }
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack invStack = inv.getItem(i);
                if (invStack == feather || invStack.isEmpty()) {
                    continue;
                }
                int fromSlot = tryConsumeEssenceFuelStack(player, invStack, MAX_MATERIA - current);
                if (fromSlot > 0) {
                    setStoredMateria(feather, current + fromSlot);
                    return totalAdded + fromSlot;
                }
            }
        }

        return totalAdded;
    }

    private static int siphonFromCapacitorStack(Player player, ItemStack candidate, int needed) {
        if (needed <= 0 || candidate == null || candidate.isEmpty()
                || !(candidate.getItem() instanceof StormCapacitorBlockItem)) {
            return 0;
        }
        int available = StormCapacitorBlockItem.getStoredMateria(candidate);
        if (available <= 0) {
            return 0;
        }
        int drained = Math.min(available, needed);
        StormCapacitorBlockItem.addChargeToStackOrSplit(player, candidate, -drained);
        return drained;
    }

    private static int tryConsumeEssenceFuelStack(Player player, ItemStack candidate, int spaceLeft) {
        if (candidate == null || candidate.isEmpty() || spaceLeft <= 0) {
            return 0;
        }
        int fuelValue = 0;
        Item remainder = null;

        if (candidate.getItem() instanceof VisFumeAmpouleItem fume) {
            EssenceType t = VisFumeAmpouleItem.getEssenceType(candidate);
            if (isAcceptedEssence(t)) {
                fuelValue = Math.max(25, fume.getCapacity());
                remainder = fume.getBaseItem();
            }
        } else if (candidate.getItem() instanceof EssenceAmpouleItem essAmp) {
            EssenceType t = EssenceAmpouleItem.getEssenceType(candidate);
            if (isAcceptedEssence(t)) {
                fuelValue = essAmp.getTier() == 1 ? 25 : (essAmp.getTier() == 2 ? 50 : 100);
                remainder = VitaeCoreBlockEntity.resolveAmpouleForTier(essAmp.getTier());
            }
        } else if (candidate.getItem() instanceof EssenceItem essItem) {
            EssenceType t = EssenceItem.getEssenceType(candidate);
            if (isAcceptedEssence(t)) {
                fuelValue = essItem.getTier() <= 0 ? 15 : (essItem.getTier() == 1 ? 25 : (essItem.getTier() == 2 ? 50 : 90));
            }
        }

        if (fuelValue <= 0) {
            return 0;
        }
        candidate.shrink(1);
        if (remainder != null) {
            ItemStack empty = new ItemStack(remainder);
            if (!player.getInventory().add(empty)) {
                player.drop(empty, false);
            }
        }
        return Math.min(spaceLeft, fuelValue);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        int stored = getStoredMateria(stack);
        tooltipComponents.accept(Component.literal("Stored Storm Materia: " + stored + " / " + MAX_MATERIA)
                .withStyle(stored >= COST_PER_GALE ? ChatFormatting.AQUA : ChatFormatting.RED));
        tooltipComponents.accept(Component.literal("Right-Click (-10 Materia): Gale-dash boost + 6s Slow Falling & 4s Speed II (1.5x power in rain or storms!).")
                .withStyle(ChatFormatting.YELLOW));
        tooltipComponents.accept(Component.literal("Held in Hand: Cushions steep falls. Auto-siphons from carried Storm Capacitors!")
                .withStyle(ChatFormatting.GRAY));
    }
}
