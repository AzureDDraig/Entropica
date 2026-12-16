package ddraig.net.entropica.item.biome49;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.SanguineSapPressBlockEntity;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * I1 — Sanguine Heart-Root Talisman ({@code entropica:sanguine_heart_root_talisman}) — Faceted ruby
 * {@code Sanguine Hematite} heart-drop bound in living {@code Vitae Moss}, copper wire, and
 * {@code Blood-Root Iron-Oak} rootlets, native to {@code 4.49 Crimson Orchard}.
 * <ul>
 *   <li>Stores {@code 0–100} Blood / Overgrowth Materia in {@link DataComponents#CUSTOM_DATA}
 *       ({@code "StoredMateria"}), pre-charged to {@code 100}.</li>
 *   <li><b>Passive Ward ({@code Hotbar} / {@code Offhand}, {@code >= 5} Materia)</b>: Wards off sting
 *       and bleed damage when stepping on {@code Blood-Root Succulents} or brushing through
 *       {@code Blood-Tendril Brambles}, cleansing {@code Bleeding} automatically.</li>
 *   <li><b>Right-Click ({@code -12 Materia}, {@code 12s} cooldown)</b>: <i>Vitality Pulse</i> — cleanses
 *       {@code Blindness} (including {@code Nighthaunt Feline} pounce blindness), {@code Wither},
 *       {@code Weakness}, and {@code Bleeding}; grants {@code 8s} {@code Regeneration II} + {@code Strength I};
 *       and snares nearby hostile monsters within {@code 5} blocks ({@code Slowness II} for {@code 4s}).</li>
 *   <li><b>Sneak + Right-Click (or tap {@code Sanguine Sap-Press})</b>: Recharges from carried Blood /
 *       Overgrowth Materia sources.</li>
 * </ul>
 */
public class SanguineHeartRootTalismanItem extends Item {

    public static final ResourceLocation ITEM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_heart_root_talisman");
    private static final ResourceLocation BLEEDING_EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bleeding");

    public static final String NBT_STORED_MATERIA = "StoredMateria";
    public static final int MAX_MATERIA = 100;
    public static final int COST_PER_USE = 12;
    public static final int PASSIVE_WARD_MIN_MATERIA = 5;
    public static final int COOLDOWN_TICKS = 240;         // 12.0s
    public static final int VITALITY_PULSE_TICKS = 160;   // 8.0s
    public static final int MONSTER_SNARE_TICKS = 80;     // 4.0s
    public static final double PULSE_RADIUS = 5.0D;
    public static final int BAR_COLOR = 0xE11D48;

    private static final DustParticleOptions SANGUINE_RUBY_DUST = new DustParticleOptions(0xF43F5E, 0.85F);
    private static final DustParticleOptions IRON_OAK_ROOT_DUST = new DustParticleOptions(0x7F1D1D, 0.78F);
    private static final DustParticleOptions MOSS_VITAL_DUST = new DustParticleOptions(0x659E52, 0.72F);

    private static final Map<UUID, Long> WARD_DRAIN_COOLDOWNS = new ConcurrentHashMap<>();

    public SanguineHeartRootTalismanItem(Properties properties) {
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
        return getStoredMateria(stack) >= PASSIVE_WARD_MIN_MATERIA ? BAR_COLOR : 0x5B3A42;
    }

    public static void cleanseBleedingIfPresent(LivingEntity entity) {
        if (entity == null) {
            return;
        }
        Optional<Holder.Reference<MobEffect>> bleedOpt = BuiltInRegistries.MOB_EFFECT.get(BLEEDING_EFFECT_ID);
        bleedOpt.ifPresent(entity::removeEffect);
    }

    /**
     * Passively wards a player carrying a charged Sanguine Heart-Root Talisman ({@code >= 5} Materia)
     * in their Hotbar ({@code 0..8}) or Offhand against {@code Blood-Root Succulent} life-drain and
     * {@code Blood-Tendril Bramble} bleeding thorns.
     */
    public static boolean tryWardSanguineHazard(LivingEntity entity) {
        if (!(entity instanceof Player player) || !player.isAlive()) {
            return false;
        }
        ItemStack wardStack = findActiveTalismanInHotbarOrOffhand(player);
        if (wardStack.isEmpty()) {
            return false;
        }
        cleanseBleedingIfPresent(player);
        if (!player.getAbilities().instabuild && !player.level().isClientSide()) {
            long now = player.level().getGameTime();
            Long cooldownUntil = WARD_DRAIN_COOLDOWNS.get(player.getUUID());
            if (cooldownUntil == null || now >= cooldownUntil) {
                if (WARD_DRAIN_COOLDOWNS.size() > 256) {
                    WARD_DRAIN_COOLDOWNS.clear();
                }
                WARD_DRAIN_COOLDOWNS.put(player.getUUID(), now + 40L);
                setStoredMateria(wardStack, Math.max(0, getStoredMateria(wardStack) - 1));
            }
        }
        return true;
    }

    public static ItemStack findActiveTalismanInHotbarOrOffhand(Player player) {
        if (player == null) {
            return ItemStack.EMPTY;
        }
        ItemStack offhand = player.getOffhandItem();
        if (isChargedForPassiveWard(offhand, player.getAbilities().instabuild)) {
            return offhand;
        }
        Inventory inv = player.getInventory();
        for (int slot = 0; slot < Math.min(9, inv.getContainerSize()); slot++) {
            ItemStack candidate = inv.getItem(slot);
            if (isChargedForPassiveWard(candidate, player.getAbilities().instabuild)) {
                return candidate;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isChargedForPassiveWard(ItemStack stack, boolean creative) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof SanguineHeartRootTalismanItem)) {
            return false;
        }
        return creative || getStoredMateria(stack) >= PASSIVE_WARD_MIN_MATERIA;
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
                            SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.26F);
                    player.displayClientMessage(Component.literal("Infused +" + added + " Blood / Overgrowth Materia ("
                                    + getStoredMateria(stack) + "/" + MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.RED), true);
                } else if (current >= MAX_MATERIA) {
                    player.displayClientMessage(Component.literal("Sanguine Heart-Root Talisman is already full (100/100 Materia).")
                            .withStyle(ChatFormatting.RED), true);
                } else {
                    player.displayClientMessage(Component.literal("Carry a charged Sanguine Sap-Press, Sanguine Hematite Shard, or Blood/Overgrowth Essence to recharge!")
                            .withStyle(ChatFormatting.DARK_RED), true);
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (current < COST_PER_USE && !player.getAbilities().instabuild) {
            if (!level.isClientSide()) {
                trySiphonFromInventory(player, stack, COST_PER_USE);
                current = getStoredMateria(stack);
                if (current < COST_PER_USE) {
                    player.displayClientMessage(Component.literal("Sanguine Heart-Root Talisman needs 12 Blood / Overgrowth Materia!")
                            .withStyle(ChatFormatting.RED), true);
                    level.playSound(null, player.blockPosition(),
                            SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.7F, 1.20F);
                    return InteractionResult.FAIL;
                }
            } else if (!canAutoSiphonClientPreview(player)) {
                return InteractionResult.FAIL;
            }
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (!player.getAbilities().instabuild) {
                setStoredMateria(stack, getStoredMateria(stack) - COST_PER_USE);
            }
            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            player.awardStat(Stats.ITEM_USED.get(this));

            // 1. Cleanse Blindness (including Nighthaunt Feline pounce blindness), Wither, Weakness, and Bleeding
            player.removeEffect(MobEffects.BLINDNESS);
            player.removeEffect(MobEffects.WITHER);
            player.removeEffect(MobEffects.WEAKNESS);
            cleanseBleedingIfPresent(player);

            // 2. Grant 8s Crimson Orchard Vitality Pulse (Regeneration II + Strength I)
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, VITALITY_PULSE_TICKS, 1, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, VITALITY_PULSE_TICKS, 0, false, true, true));

            // 3. Root-snare nearby hostile monsters within 5 blocks (Slowness II for 4s)
            double cx = player.getX();
            double cy = player.getY();
            double cz = player.getZ();
            double maxSq = PULSE_RADIUS * PULSE_RADIUS;
            AABB box = player.getBoundingBox().inflate(PULSE_RADIUS, 2.5D, PULSE_RADIUS);
            List<Monster> monsters = serverLevel.getEntitiesOfClass(
                    Monster.class,
                    box,
                    m -> m.isAlive() && m.distanceToSqr(cx, cy, cz) <= maxSq
            );
            for (Monster monster : monsters) {
                monster.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, MONSTER_SNARE_TICKS, 1, false, true, true));
                serverLevel.sendParticles(SANGUINE_RUBY_DUST,
                        monster.getX(), monster.getY() + 0.55D, monster.getZ(),
                        8, 0.25D, 0.25D, 0.25D, 0.02D);
            }

            for (int i = 0; i < 22; i++) {
                double ang = (i / 22.0D) * (Math.PI * 2.0D);
                double rx = cx + Math.cos(ang) * 2.0D;
                double rz = cz + Math.sin(ang) * 2.0D;
                DustParticleOptions mote = (i % 4 == 0)
                        ? MOSS_VITAL_DUST
                        : (i % 2 == 0 ? SANGUINE_RUBY_DUST : IRON_OAK_ROOT_DUST);
                serverLevel.sendParticles(mote, rx, cy + 0.16D, rz, 2, 0.10D, 0.06D, 0.10D, 0.01D);
            }
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.95F, 1.18F);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 0.55F, 1.35F);
        }

        return InteractionResult.SUCCESS;
    }

    public static boolean isAcceptedEssence(EssenceType type) {
        return type == EssenceType.BLOOD || type == EssenceType.OVERGROWTH;
    }

    private static boolean canAutoSiphonClientPreview(Player player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.getItem() instanceof SanguineSapPressBlockItem
                    && SanguineSapPressBlockItem.getStoredMateria(s) >= 1) {
                return true;
            }
            if (isAcceptedFuelItem(s)) {
                return true;
            }
        }
        ItemStack offhand = player.getOffhandItem();
        return isAcceptedFuelItem(offhand)
                || (offhand.getItem() instanceof SanguineSapPressBlockItem
                && SanguineSapPressBlockItem.getStoredMateria(offhand) >= 1);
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
            String p = key.getPath();
            if ("sanguine_hematite_shard".equals(p)
                    || "sanguine_nectar".equals(p)
                    || "blood_root_pulp".equals(p)
                    || "nighthaunt_fur".equals(p)
                    || "ironwood_heart_core".equals(p)
                    || "sanguine_draught_ampoule".equals(p)) {
                return true;
            }
            if (p.endsWith("_ampoule")) {
                return isAcceptedEssence(EssenceAmpouleItem.getEssenceType(stack));
            }
        }
        return false;
    }

    public static int trySiphonFromInventory(Player player, ItemStack talisman, int requestedAmount) {
        int current = getStoredMateria(talisman);
        int maxPossible = Math.min(Math.max(0, requestedAmount), MAX_MATERIA - current);
        if (maxPossible <= 0) {
            return 0;
        }
        int totalAdded = 0;
        totalAdded += siphonFromSapPressStack(player, player.getOffhandItem(), maxPossible - totalAdded);
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && totalAdded < maxPossible; i++) {
            ItemStack invStack = inv.getItem(i);
            if (invStack == talisman || invStack.isEmpty()) {
                continue;
            }
            totalAdded += siphonFromSapPressStack(player, invStack, maxPossible - totalAdded);
        }
        if (totalAdded > 0) {
            setStoredMateria(talisman, current + totalAdded);
            current = getStoredMateria(talisman);
        }
        if (totalAdded < requestedAmount && current < MAX_MATERIA) {
            int fromOffhand = tryConsumeFuelStack(player, player.getOffhandItem(), MAX_MATERIA - current);
            if (fromOffhand > 0) {
                setStoredMateria(talisman, current + fromOffhand);
                return totalAdded + fromOffhand;
            }
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack invStack = inv.getItem(i);
                if (invStack == talisman || invStack.isEmpty()) {
                    continue;
                }
                int fromSlot = tryConsumeFuelStack(player, invStack, MAX_MATERIA - current);
                if (fromSlot > 0) {
                    setStoredMateria(talisman, current + fromSlot);
                    return totalAdded + fromSlot;
                }
            }
        }
        return totalAdded;
    }

    private static int siphonFromSapPressStack(Player player, ItemStack candidate, int needed) {
        if (needed <= 0 || candidate == null || candidate.isEmpty()
                || !(candidate.getItem() instanceof SanguineSapPressBlockItem)) {
            return 0;
        }
        int available = SanguineSapPressBlockItem.getStoredMateria(candidate);
        if (available <= 0) {
            return 0;
        }
        int drained = Math.min(available, needed);
        SanguineSapPressBlockItem.addChargeToStackOrSplit(player, candidate, -drained);
        return drained;
    }

    private static int tryConsumeFuelStack(Player player, ItemStack candidate, int spaceLeft) {
        if (candidate == null || candidate.isEmpty() || spaceLeft <= 0) {
            return 0;
        }
        int fuelValue = 0;
        Item remainder = null;
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(candidate.getItem());
        if (candidate.getItem() instanceof EssenceAmpouleItem essAmp) {
            if (isAcceptedEssence(EssenceAmpouleItem.getEssenceType(candidate))) {
                fuelValue = essAmp.getTier() == 1 ? 25 : (essAmp.getTier() == 2 ? 50 : 100);
                remainder = SanguineSapPressBlockEntity.resolveEmptyAmpouleForTier(essAmp.getTier());
            }
        } else if (candidate.getItem() instanceof EssenceItem essItem) {
            if (isAcceptedEssence(EssenceItem.getEssenceType(candidate))) {
                fuelValue = essItem.getTier() <= 0 ? 15 : (essItem.getTier() == 1 ? 25 : (essItem.getTier() == 2 ? 50 : 90));
            }
        } else if (Entropica.MODID.equals(key.getNamespace())) {
            String p = key.getPath();
            switch (p) {
                case "sanguine_hematite_shard" -> fuelValue = 20;
                case "blood_root_pulp", "nighthaunt_fur" -> fuelValue = 15;
                case "ironwood_heart_core" -> fuelValue = 50;
                case "sanguine_nectar" -> {
                    fuelValue = 30;
                    remainder = Items.GLASS_BOTTLE;
                }
                case "sanguine_draught_ampoule" -> {
                    fuelValue = 40;
                    remainder = SanguineSapPressBlockEntity.resolveEmptyAmpouleForTier(1);
                }
                default -> {
                    if (p.endsWith("_ampoule") && isAcceptedEssence(EssenceAmpouleItem.getEssenceType(candidate))) {
                        int tier = p.startsWith("large_") ? 3 : (p.startsWith("medium_") ? 2 : 1);
                        fuelValue = tier == 1 ? 25 : (tier == 2 ? 50 : 100);
                        remainder = SanguineSapPressBlockEntity.resolveEmptyAmpouleForTier(tier);
                    }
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
        tooltipComponents.accept(Component.literal("Stored Blood / Overgrowth Materia: " + stored + " / " + MAX_MATERIA)
                .withStyle(stored >= COST_PER_USE ? ChatFormatting.RED : ChatFormatting.DARK_GRAY));
        tooltipComponents.accept(Component.literal("Passive (Hotbar / Offhand, >= 5 Materia): Wards off Blood-Root Succulent & Bramble bleed/sting.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Right-Click (-12 Materia, 12s CD): Vitality Pulse — cleanses Blindness, Wither & Weakness; grants 8s Regen II + Strength I & snares nearby monsters.")
                .withStyle(ChatFormatting.YELLOW));
        tooltipComponents.accept(Component.literal("Sneak + Right-Click (or tap Sanguine Sap-Press): Recharge from Blood / Overgrowth Materia.")
                .withStyle(ChatFormatting.GRAY));
    }
}
