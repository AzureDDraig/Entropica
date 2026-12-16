package ddraig.net.entropica.item.biome47;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.AmberSapCondenserBlockEntity;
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

import java.util.List;
import java.util.function.Consumer;

/**
 * I1-B — Moss-Wrapped Amber-Tear Charm ({@code entropica:amber_tear_charm}) — Golden honey-amber
 * teardrop wrapped in living {@code Vitae Moss} tendrils on a woven bark loop, native to {@code 4.47 Amber Glade}.
 * <ul>
 *   <li>Stores {@code 0–100} Oasis / Overgrowth Materia in {@link DataComponents#CUSTOM_DATA}
 *       ({@code "StoredMateria"}), pre-charged to {@code 100} and rechargeable from a charged
 *       {@code Amber Sap-Condenser} or Oasis/Overgrowth Essences &amp; Ampoules.</li>
 *   <li><b>Right-Click ({@code -10 Materia}, {@code 12s} cooldown)</b>: Cleanses {@code Poison},
 *       {@code Wither}, {@code Slowness}, and {@code Freezing}; grants {@code 10s} {@code Regeneration II}
 *       + {@code Absorption I}; and pulses a {@code 4.5}-block golden-sap ring that slows nearby hostile
 *       monsters ({@code Slowness II} for {@code 6s}) without slowing players or friendly wildlife.</li>
 * </ul>
 */
public class AmberTearCharmItem extends Item {

    public static final ResourceLocation ITEM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_tear_charm");

    public static final String NBT_STORED_MATERIA = "StoredMateria";
    public static final int MAX_MATERIA = 100;
    public static final int COST_PER_USE = 10;
    public static final int COOLDOWN_TICKS = 240;     // 12.0s
    public static final int RENEWAL_TICKS = 200;      // 10.0s
    public static final int MONSTER_SLOW_TICKS = 120; // 6.0s
    public static final double SAP_RING_RADIUS = 4.5D;
    public static final int BAR_COLOR = 0xF59E0B;

    private static final DustParticleOptions AMBER_SAP_DUST = new DustParticleOptions(0xF59E0B, 0.85F);
    private static final DustParticleOptions MOSS_LEAF_DUST = new DustParticleOptions(0x8AC44B, 0.75F);
    private static final DustParticleOptions DEW_GLINT_DUST = new DustParticleOptions(0x38BDF8, 0.70F);

    public AmberTearCharmItem(Properties properties) {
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

    public static ItemStack createChargedStack(Item charmItem) {
        ItemStack stack = new ItemStack(charmItem);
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

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                int added = trySiphonFromInventory(player, stack, MAX_MATERIA - current);
                if (added > 0) {
                    serverLevel.playSound(null, player.blockPosition(),
                            SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.32F);
                    player.displayClientMessage(Component.literal("Infused +" + added + " Oasis / Overgrowth Materia ("
                                    + getStoredMateria(stack) + "/" + MAX_MATERIA + ").")
                            .withStyle(ChatFormatting.GOLD), true);
                } else if (current >= MAX_MATERIA) {
                    player.displayClientMessage(Component.literal("Moss-Wrapped Amber-Tear Charm is already full (100/100 Materia).")
                            .withStyle(ChatFormatting.GOLD), true);
                } else {
                    player.displayClientMessage(Component.literal("Carry a charged Amber Sap-Condenser or Oasis/Overgrowth Essence to recharge!")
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
                    player.displayClientMessage(Component.literal("Moss-Wrapped Amber-Tear Charm needs 10 Oasis / Overgrowth Materia!")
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
            if (!player.getAbilities().instabuild) {
                setStoredMateria(stack, getStoredMateria(stack) - COST_PER_USE);
            }
            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            player.awardStat(Stats.ITEM_USED.get(this));

            // 1. Cleanse Poison, Wither, Slowness, and Freezing
            player.removeEffect(MobEffects.POISON);
            player.removeEffect(MobEffects.WITHER);
            player.removeEffect(MobEffects.SLOWNESS);
            if (player.getTicksFrozen() > 0) {
                player.setTicksFrozen(0);
            }

            // 2. Grant 10s Oasis Spring Renewal (Regeneration II + Absorption I)
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, RENEWAL_TICKS, 1, false, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, RENEWAL_TICKS, 0, false, true, true));

            // 3. Pulse harmless golden-sap ring slowing nearby hostile monsters (Slowness II for 6s)
            double cx = player.getX();
            double cy = player.getY();
            double cz = player.getZ();
            double maxSq = SAP_RING_RADIUS * SAP_RING_RADIUS;
            AABB box = player.getBoundingBox().inflate(SAP_RING_RADIUS, 2.5D, SAP_RING_RADIUS);
            List<Monster> monsters = serverLevel.getEntitiesOfClass(
                    Monster.class,
                    box,
                    m -> m.isAlive() && m.distanceToSqr(cx, cy, cz) <= maxSq
            );
            for (Monster monster : monsters) {
                monster.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, MONSTER_SLOW_TICKS, 1, false, true, true));
                serverLevel.sendParticles(AMBER_SAP_DUST,
                        monster.getX(), monster.getY() + 0.5D, monster.getZ(),
                        8, 0.25D, 0.25D, 0.25D, 0.02D);
            }

            for (int i = 0; i < 20; i++) {
                double ang = (i / 20.0D) * (Math.PI * 2.0D);
                double rx = cx + Math.cos(ang) * 1.85D;
                double rz = cz + Math.sin(ang) * 1.85D;
                serverLevel.sendParticles(i % 3 == 0 ? MOSS_LEAF_DUST : (i % 5 == 0 ? DEW_GLINT_DUST : AMBER_SAP_DUST),
                        rx, cy + 0.15D, rz, 2, 0.10D, 0.06D, 0.10D, 0.01D);
            }
            serverLevel.sendParticles(ParticleTypes.DRIPPING_HONEY, cx, cy + 1.1D, cz, 8, 0.30D, 0.35D, 0.30D, 0.01D);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.95F, 1.24F);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 0.85F, 1.12F);
        }

        return InteractionResult.SUCCESS;
    }

    public static boolean isAcceptedEssence(EssenceType type) {
        return type == EssenceType.OASIS || type == EssenceType.OVERGROWTH;
    }

    private static boolean canAutoSiphonClientPreview(Player player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.getItem() instanceof AmberSapCondenserBlockItem
                    && AmberSapCondenserBlockItem.getStoredMateria(s) >= 1) {
                return true;
            }
            if (isAcceptedFuelItem(s)) {
                return true;
            }
        }
        return isAcceptedFuelItem(player.getOffhandItem())
                || (player.getOffhandItem().getItem() instanceof AmberSapCondenserBlockItem
                && AmberSapCondenserBlockItem.getStoredMateria(player.getOffhandItem()) >= 1);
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
            if ("weeping_amber_tear".equals(p) || "amber_chunk".equals(p)) {
                return true;
            }
            if (p.endsWith("_ampoule")) {
                return isAcceptedEssence(EssenceAmpouleItem.getEssenceType(stack));
            }
        }
        return false;
    }

    public static int trySiphonFromInventory(Player player, ItemStack charm, int requestedAmount) {
        int current = getStoredMateria(charm);
        int maxPossible = Math.min(Math.max(0, requestedAmount), MAX_MATERIA - current);
        if (maxPossible <= 0) {
            return 0;
        }
        int totalAdded = 0;
        totalAdded += siphonFromCondenserStack(player, player.getOffhandItem(), maxPossible - totalAdded);
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && totalAdded < maxPossible; i++) {
            ItemStack invStack = inv.getItem(i);
            if (invStack == charm || invStack.isEmpty()) {
                continue;
            }
            totalAdded += siphonFromCondenserStack(player, invStack, maxPossible - totalAdded);
        }
        if (totalAdded > 0) {
            setStoredMateria(charm, current + totalAdded);
            current = getStoredMateria(charm);
        }
        if (totalAdded < requestedAmount && current < MAX_MATERIA) {
            int fromOffhand = tryConsumeFuelStack(player, player.getOffhandItem(), MAX_MATERIA - current);
            if (fromOffhand > 0) {
                setStoredMateria(charm, current + fromOffhand);
                return totalAdded + fromOffhand;
            }
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack invStack = inv.getItem(i);
                if (invStack == charm || invStack.isEmpty()) {
                    continue;
                }
                int fromSlot = tryConsumeFuelStack(player, invStack, MAX_MATERIA - current);
                if (fromSlot > 0) {
                    setStoredMateria(charm, current + fromSlot);
                    return totalAdded + fromSlot;
                }
            }
        }
        return totalAdded;
    }

    private static int siphonFromCondenserStack(Player player, ItemStack candidate, int needed) {
        if (needed <= 0 || candidate == null || candidate.isEmpty()
                || !(candidate.getItem() instanceof AmberSapCondenserBlockItem)) {
            return 0;
        }
        int available = AmberSapCondenserBlockItem.getStoredMateria(candidate);
        if (available <= 0) {
            return 0;
        }
        int drained = Math.min(available, needed);
        AmberSapCondenserBlockItem.addChargeToStackOrSplit(player, candidate, -drained);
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
                remainder = AmberSapCondenserBlockEntity.resolveEmptyAmpouleForTier(essAmp.getTier());
            }
        } else if (candidate.getItem() instanceof EssenceItem essItem) {
            if (isAcceptedEssence(EssenceItem.getEssenceType(candidate))) {
                fuelValue = essItem.getTier() <= 0 ? 15 : (essItem.getTier() == 1 ? 25 : (essItem.getTier() == 2 ? 50 : 90));
            }
        } else if (Entropica.MODID.equals(key.getNamespace())) {
            String p = key.getPath();
            if ("weeping_amber_tear".equals(p) || "amber_chunk".equals(p)) {
                fuelValue = 15;
            } else if (p.endsWith("_ampoule") && isAcceptedEssence(EssenceAmpouleItem.getEssenceType(candidate))) {
                int tier = p.startsWith("large_") ? 3 : (p.startsWith("medium_") ? 2 : 1);
                fuelValue = tier == 1 ? 25 : (tier == 2 ? 50 : 100);
                remainder = AmberSapCondenserBlockEntity.resolveEmptyAmpouleForTier(tier);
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
        tooltipComponents.accept(Component.literal("Stored Oasis / Overgrowth Materia: " + stored + " / " + MAX_MATERIA)
                .withStyle(stored >= COST_PER_USE ? ChatFormatting.GOLD : ChatFormatting.RED));
        tooltipComponents.accept(Component.literal("Right-Click (-10 Materia, 12s CD): Cleanses Poison, Wither, Slowness & Freezing; grants 10s Regen II + Absorption I & slows nearby monsters in golden sap.")
                .withStyle(ChatFormatting.YELLOW));
        tooltipComponents.accept(Component.literal("Sneak + Right-Click (or tap Amber Sap-Condenser): Recharge from Oasis / Overgrowth Materia.")
                .withStyle(ChatFormatting.GRAY));
    }
}
