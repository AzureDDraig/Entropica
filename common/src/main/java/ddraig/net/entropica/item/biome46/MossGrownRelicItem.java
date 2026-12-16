package ddraig.net.entropica.item.biome46;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.MirageSunCatcherBlockEntity;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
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
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Moss-Grown Prism Relic ({@code entropica:moss_grown_relic}) — Ancient vine-wrapped gilded prism
 * charm recovered from the shrines of {@code 4.46 Shimmering Glade}.
 * <ul>
 *   <li>Stores {@code 0–100} Mirage / Overgrowth Materia in {@link DataComponents#CUSTOM_DATA}
 *       ({@code "StoredMateria"}), pre-charged to {@code 100} and rechargeable from carried
 *       Mirage/Overgrowth Essences, Ampoules, {@code Mirage Pollen}, or by right-clicking a
 *       charged {@code Mirage Sun-Catcher}.</li>
 *   <li><b>Right-Click ({@code -10 Materia}, {@code 12s} = {@code 240t} cooldown)</b>:
 *       Cleanses {@code Double Vision}, {@code Poison}, {@code Slowness}, and {@code Blindness};
 *       grants {@code 8s} ({@code 160t}) of {@code Mirage Phasing}, {@code Polarized Sight}, and
 *       {@code Regeneration I} plus {@code 5s} ({@code 100t}) of {@code Invisibility}; and leaves
 *       a harmless golden-leaf &amp; cyan-prism shimmer decoy burst at the caster's position.</li>
 * </ul>
 */
public class MossGrownRelicItem extends Item {

    public static final ResourceLocation ITEM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "moss_grown_relic");
    public static final ResourceLocation MIRAGE_PHASING_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_phasing");
    public static final ResourceLocation POLARIZED_SIGHT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "polarized_sight");

    public static final String NBT_STORED_MATERIA = "StoredMateria";
    public static final int MAX_MATERIA = 100;
    public static final int COST_PER_USE = 10;
    public static final int COOLDOWN_TICKS = 240; // 12.0s
    public static final int MIRAGE_EFFECT_TICKS = 160; // 8.0s
    public static final int REGENERATION_TICKS = 160; // 8.0s
    public static final int INVISIBILITY_TICKS = 100; // 5.0s
    public static final int BAR_COLOR = 0x67E8F9;

    private static final DustParticleOptions GOLDEN_LEAF_DUST = new DustParticleOptions(0xE8C44A, 0.85F);
    private static final DustParticleOptions MOSS_LEAF_DUST = new DustParticleOptions(0xA8C84A, 0.75F);
    private static final DustParticleOptions CYAN_PRISM_DUST = new DustParticleOptions(0x67E8F9, 0.85F);

    public MossGrownRelicItem(Properties properties) {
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

    public static ItemStack createChargedStack() {
        Item relic = BuiltInRegistries.ITEM.getValue(ITEM_ID);
        return createChargedStack(relic);
    }

    public static ItemStack createChargedStack(Item relicItem) {
        ItemStack stack = new ItemStack(relicItem);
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
        return getStoredMateria(stack) >= COST_PER_USE ? BAR_COLOR : 0x5B7A53;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        int current = getStoredMateria(stack);

        // Sneak + Right-Click manually refills up to MAX_MATERIA from carried Mirage Sun-Catcher or Mirage/Overgrowth Essences & Ampoules
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                int added = trySiphonFromInventory(player, stack, MAX_MATERIA - current);
                if (added > 0) {
                    serverLevel.playSound(null, player.blockPosition(),
                            SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.38F);
                    player.displayClientMessage(Component.literal("Infused +" + added + " Mirage / Overgrowth Materia ("
                                    + getStoredMateria(stack) + "/" + MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.GOLD), true);
                } else if (current >= MAX_MATERIA) {
                    player.displayClientMessage(Component.literal("Moss-Grown Prism Relic is already full (100/100 Materia).")
                            .withStyle(ChatFormatting.GOLD), true);
                } else {
                    player.displayClientMessage(Component.literal("Carry a charged Mirage Sun-Catcher or Mirage/Overgrowth Essence to recharge!")
                            .withStyle(ChatFormatting.RED), true);
                }
            }
            return InteractionResult.SUCCESS;
        }

        // Auto-siphon 10 Materia from a carried Mirage Sun-Catcher or Mirage/Overgrowth Essence when charge < 10
        if (current < COST_PER_USE && !player.getAbilities().instabuild) {
            if (!level.isClientSide()) {
                trySiphonFromInventory(player, stack, COST_PER_USE);
                current = getStoredMateria(stack);
                if (current < COST_PER_USE) {
                    player.displayClientMessage(Component.literal("Moss-Grown Prism Relic needs 10 Mirage / Overgrowth Materia! Tap or carry a charged Mirage Sun-Catcher or Mirage Essence.")
                            .withStyle(ChatFormatting.RED), true);
                    level.playSound(null, player.blockPosition(),
                            SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.7F, 1.25F);
                    return InteractionResult.FAIL;
                }
            } else if (!canAutoSiphonClientPreview(player)) {
                return InteractionResult.FAIL;
            }
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            double decoyX = player.getX();
            double decoyY = player.getY();
            double decoyZ = player.getZ();

            if (!player.getAbilities().instabuild) {
                setStoredMateria(stack, getStoredMateria(stack) - COST_PER_USE);
            }
            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            player.awardStat(Stats.ITEM_USED.get(this));

            // 1. Cleanse Double Vision, Poison, Slowness, and Blindness
            MirageSunCatcherBlockEntity.clearDoubleVisionEffect(player);
            player.removeEffect(MobEffects.POISON);
            player.removeEffect(MobEffects.SLOWNESS);
            player.removeEffect(MobEffects.BLINDNESS);

            // 2. Grant 8s (160t) Mirage Phasing & Polarized Sight, 8s (160t) Regeneration I, and 5s (100t) Invisibility
            Holder<MobEffect> miragePhasing = BuiltInRegistries.MOB_EFFECT.get(MIRAGE_PHASING_ID).orElse(null);
            if (miragePhasing != null) {
                player.addEffect(new MobEffectInstance(miragePhasing, MIRAGE_EFFECT_TICKS, 0, false, true, true));
            }
            Holder<MobEffect> polarizedSight = BuiltInRegistries.MOB_EFFECT.get(POLARIZED_SIGHT_ID).orElse(null);
            if (polarizedSight != null) {
                player.addEffect(new MobEffectInstance(polarizedSight, MIRAGE_EFFECT_TICKS, 0, false, true, true));
            }
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGENERATION_TICKS, 0, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, INVISIBILITY_TICKS, 0, false, true, true));

            // 3. Emit harmless golden-leaf & cyan-prism shimmer decoy burst at player's spot + chime audio
            emitShimmerDecoyBurst(serverLevel, decoyX, decoyY, decoyZ);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.32F);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.85F, 1.18F);
        }

        return InteractionResult.SUCCESS;
    }

    private static void emitShimmerDecoyBurst(ServerLevel level, double x, double y, double z) {
        // Silhouette ring of golden leaves, mossy leaves, and cyan prism light mimicking a standing decoy
        for (int i = 0; i < 16; i++) {
            double angle = (i / 16.0D) * (Math.PI * 2.0D);
            double rx = x + Math.cos(angle) * 0.45D;
            double rz = z + Math.sin(angle) * 0.45D;
            double ry = y + 0.25D + (i % 4) * 0.42D;
            level.sendParticles(i % 2 == 0 ? GOLDEN_LEAF_DUST : CYAN_PRISM_DUST,
                    rx, ry, rz, 2, 0.08D, 0.12D, 0.08D, 0.01D);
        }
        level.sendParticles(MOSS_LEAF_DUST, x, y + 0.95D, z, 14, 0.28D, 0.55D, 0.28D, 0.02D);
        level.sendParticles(CYAN_PRISM_DUST, x, y + 1.10D, z, 16, 0.24D, 0.50D, 0.24D, 0.03D);
        level.sendParticles(ParticleTypes.END_ROD, x, y + 1.0D, z, 10, 0.22D, 0.48D, 0.22D, 0.03D);
    }

    public static boolean hasChargedSunCatcher(Player player, int minMateria) {
        if (player == null) {
            return false;
        }
        if (player.getOffhandItem().getItem() instanceof MirageSunCatcherBlockItem
                && MirageSunCatcherBlockItem.getStoredMateria(player.getOffhandItem()) >= minMateria) {
            return true;
        }
        if (player.getMainHandItem().getItem() instanceof MirageSunCatcherBlockItem
                && MirageSunCatcherBlockItem.getStoredMateria(player.getMainHandItem()) >= minMateria) {
            return true;
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.getItem() instanceof MirageSunCatcherBlockItem
                    && MirageSunCatcherBlockItem.getStoredMateria(s) >= minMateria) {
                return true;
            }
        }
        return false;
    }

    private static boolean canAutoSiphonClientPreview(Player player) {
        if (hasChargedSunCatcher(player, 1)) {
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

    public static boolean isAcceptedEssence(EssenceType type) {
        return type == EssenceType.MIRAGE || type == EssenceType.OVERGROWTH;
    }

    private static boolean isAcceptedFuelItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof EssenceAmpouleItem) {
            return isAcceptedEssence(EssenceAmpouleItem.getEssenceType(stack));
        }
        if (stack.getItem() instanceof EssenceItem) {
            return isAcceptedEssence(EssenceItem.getEssenceType(stack));
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (Entropica.MODID.equals(key.getNamespace())) {
            if ("mirage_pollen".equals(key.getPath())) {
                return true;
            }
            if (key.getPath().endsWith("_ampoule")) {
                return isAcceptedEssence(EssenceAmpouleItem.getEssenceType(stack));
            }
        }
        return false;
    }

    public static int trySiphonFromInventory(Player player, ItemStack relic, int requestedAmount) {
        int current = getStoredMateria(relic);
        int maxPossible = Math.min(Math.max(0, requestedAmount), MAX_MATERIA - current);
        if (maxPossible <= 0) {
            return 0;
        }

        int totalAdded = 0;

        // 1. Siphon directly from carried Mirage Sun-Catchers first (offhand -> inventory)
        totalAdded += siphonFromSunCatcherStack(player, player.getOffhandItem(), maxPossible - totalAdded);
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && totalAdded < maxPossible; i++) {
            ItemStack invStack = inv.getItem(i);
            if (invStack == relic || invStack.isEmpty()) {
                continue;
            }
            totalAdded += siphonFromSunCatcherStack(player, invStack, maxPossible - totalAdded);
        }

        if (totalAdded > 0) {
            setStoredMateria(relic, current + totalAdded);
            current = getStoredMateria(relic);
        }

        // 2. If still short, draw from Mirage / Overgrowth Ampoules, Essences, or Mirage Pollen
        if (totalAdded < requestedAmount && current < MAX_MATERIA) {
            int fromOffhand = tryConsumeEssenceFuelStack(player, player.getOffhandItem(), MAX_MATERIA - current);
            if (fromOffhand > 0) {
                setStoredMateria(relic, current + fromOffhand);
                return totalAdded + fromOffhand;
            }
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack invStack = inv.getItem(i);
                if (invStack == relic || invStack.isEmpty()) {
                    continue;
                }
                int fromSlot = tryConsumeEssenceFuelStack(player, invStack, MAX_MATERIA - current);
                if (fromSlot > 0) {
                    setStoredMateria(relic, current + fromSlot);
                    return totalAdded + fromSlot;
                }
            }
        }

        return totalAdded;
    }

    private static int siphonFromSunCatcherStack(Player player, ItemStack candidate, int needed) {
        if (needed <= 0 || candidate == null || candidate.isEmpty()
                || !(candidate.getItem() instanceof MirageSunCatcherBlockItem)) {
            return 0;
        }
        int available = MirageSunCatcherBlockItem.getStoredMateria(candidate);
        if (available <= 0) {
            return 0;
        }
        int drained = Math.min(available, needed);
        MirageSunCatcherBlockItem.addChargeToStackOrSplit(player, candidate, -drained);
        return drained;
    }

    private static int tryConsumeEssenceFuelStack(Player player, ItemStack candidate, int spaceLeft) {
        if (candidate == null || candidate.isEmpty() || spaceLeft <= 0) {
            return 0;
        }
        int fuelValue = 0;
        Item remainder = null;

        ResourceLocation key = BuiltInRegistries.ITEM.getKey(candidate.getItem());
        if (candidate.getItem() instanceof EssenceAmpouleItem essAmp) {
            EssenceType t = EssenceAmpouleItem.getEssenceType(candidate);
            if (isAcceptedEssence(t)) {
                fuelValue = essAmp.getTier() == 1 ? 25 : (essAmp.getTier() == 2 ? 50 : 100);
                remainder = MirageSunCatcherBlockEntity.resolveEmptyAmpouleForTier(essAmp.getTier());
            }
        } else if (candidate.getItem() instanceof EssenceItem essItem) {
            EssenceType t = EssenceItem.getEssenceType(candidate);
            if (isAcceptedEssence(t)) {
                fuelValue = essItem.getTier() <= 0 ? 15 : (essItem.getTier() == 1 ? 25 : (essItem.getTier() == 2 ? 50 : 90));
            }
        } else if (Entropica.MODID.equals(key.getNamespace())) {
            if ("mirage_pollen".equals(key.getPath())) {
                fuelValue = 15;
            } else if (key.getPath().endsWith("_ampoule")) {
                EssenceType t = EssenceAmpouleItem.getEssenceType(candidate);
                if (isAcceptedEssence(t)) {
                    int tier = key.getPath().startsWith("large_") ? 3 : (key.getPath().startsWith("medium_") ? 2 : 1);
                    fuelValue = tier == 1 ? 25 : (tier == 2 ? 50 : 100);
                    remainder = MirageSunCatcherBlockEntity.resolveEmptyAmpouleForTier(tier);
                }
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
        tooltipComponents.accept(Component.literal("Stored Mirage / Overgrowth Materia: " + stored + " / " + MAX_MATERIA)
                .withStyle(stored >= COST_PER_USE ? ChatFormatting.AQUA : ChatFormatting.RED));
        tooltipComponents.accept(Component.literal("Right-Click (-10 Materia, 12s CD): Cleanses Double Vision, Poison, Slowness & Blindness; grants 8s Mirage Phasing, Polarized Sight & Regen I + 5s Invisibility & shimmer decoy.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Sneak + Right-Click (or tap Mirage Sun-Catcher): Recharge from Mirage / Overgrowth Materia.")
                .withStyle(ChatFormatting.GRAY));
    }
}
