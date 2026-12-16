package ddraig.net.entropica.util;

import ddraig.net.entropica.component.SpaceRingState;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.OrbisCellItem;
import ddraig.net.entropica.item.SpaceRingItem;
import ddraig.net.entropica.item.VisFumeAmpouleItem;
import ddraig.net.entropica.registry.ModDataComponents;
import ddraig.net.entropica.registry.ModEnchantments;
import ddraig.net.entropica.registry.ModItems;
import ddraig.net.entropica.spell.fuel.MateriaStageTable;
import ddraig.net.entropica.spell.fuel.SpellFuelService;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Shared rules for {@link SpaceRingItem}:
 * <ul>
 *     <li>{@code Sealed} enchantment inspection (Tiers 1–10), first-open player binding, and higher-tier Materia unsealing</li>
 *     <li>Small Materia open cost ({@link #OPEN_COST_MFUM}) across any carried Materia source</li>
 *     <li>Eidolite portable Materia Furnace background smelting</li>
 *     <li>Compact oversized stack count and Materia stage formatting</li>
 * </ul>
 */
public final class SpaceRingHelper {

    /** Small Materia spark cost (in T2 Fumus equivalent) required to open a Space Ring on the go. */
    public static final long OPEN_COST_MFUM = 16L;

    /** Materia spark cost (in T2 Fumus equivalent) per item smelted by the Eidolic Furnace upgrade. */
    public static final long SMELT_COST_MFUM = 16L;

    public static final ResourceLocation EIDOLIC_RING_MODEL =
            ResourceLocation.fromNamespaceAndPath("entropica", "space_ring_eidolic");

    private static final String[] ROMAN = {
            "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"
    };

    private static final String[] STAGE_NAMES = {
            "Raw Essence",
            "Materia Fumus",
            "Materia Sublimata",
            "Materia Liquida",
            "Materia Volatilis",
            "Materia Coagulata",
            "Materia Ichor",
            "Materia Transmutata",
            "Materia Perfecta",
            "Materia Liminalia"
    };

    private SpaceRingHelper() {
    }

    public static SpaceRingState getState(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return SpaceRingState.DEFAULT;
        SpaceRingState s = stack.get(ModDataComponents.SPACE_RING_STATE.get());
        return s != null ? s : SpaceRingState.DEFAULT;
    }

    public static void setState(ItemStack stack, SpaceRingState state) {
        if (stack == null || stack.isEmpty()) return;
        stack.set(ModDataComponents.SPACE_RING_STATE.get(), state);
        syncItemModel(stack, state);
    }

    public static void syncItemModel(ItemStack stack, SpaceRingState state) {
        if (stack == null || stack.isEmpty()) return;
        if (state.hasEidolicCrafter() || state.hasEidolicFurnace()) {
            stack.set(DataComponents.ITEM_MODEL, EIDOLIC_RING_MODEL);
        } else {
            stack.remove(DataComponents.ITEM_MODEL);
        }
    }

    /**
     * Returns the {@code entropica:sealed} enchantment level ({@code 1..10}), or {@code 0} if not present.
     */
    public static int getSealedLevel(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return 0;
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (var entry : enchantments.entrySet()) {
            if (entry.getKey().is(ModEnchantments.SEALED)) {
                return Math.clamp(entry.getIntValue(), 0, 10);
            }
        }
        return 0;
    }

    /**
     * Returns {@code true} if the ring has {@code Sealed} AND is already bound to a different player.
     */
    public static boolean isLockedForPlayer(ItemStack ringStack, Player player) {
        int sealed = getSealedLevel(ringStack);
        if (sealed <= 0 || player == null) return false;
        SpaceRingState state = getState(ringStack);
        return state.ownerUuid().isPresent() && !state.ownerUuid().get().equals(player.getUUID());
    }

    /**
     * Normalizes owner binding when a player opens an accessible ring:
     * <ul>
     *     <li>If {@code Sealed} is NOT present, ensures any stale owner binding is cleared.</li>
     *     <li>If {@code Sealed} IS present and {@code ownerUuid} is empty, binds the ring to {@code player}!</li>
     * </ul>
     *
     * @return {@code true} if this open just newly bound the Sealed ring to {@code player}.
     */
    public static boolean normalizeAndBindOnOpen(ItemStack ringStack, Player player) {
        if (ringStack == null || ringStack.isEmpty() || player == null) return false;
        int sealed = getSealedLevel(ringStack);
        SpaceRingState state = getState(ringStack);

        if (sealed <= 0) {
            if (state.ownerUuid().isPresent() || !state.ownerName().isEmpty()) {
                setState(ringStack, state.withoutOwner());
            }
            return false;
        }

        if (state.ownerUuid().isEmpty()) {
            setState(ringStack, state.withOwner(player.getUUID(), player.getScoreboardName()));
            return true;
        }
        return false;
    }

    /**
     * Removes the {@code Sealed} enchantment and clears the bound owner from the Space Ring.
     */
    public static void clearSealAndOwner(ItemStack ringStack) {
        if (ringStack == null || ringStack.isEmpty()) return;
        EnchantmentHelper.updateEnchantments(ringStack,
                mutable -> mutable.removeIf(holder -> holder.is(ModEnchantments.SEALED)));
        SpaceRingState state = getState(ringStack);
        setState(ringStack, state.withoutOwner());
    }

    /**
     * Computes the unsealing cost in T2 Fumus equivalents for breaking {@code Sealed} level {@code 1..9}.
     * Level 10 cannot be unsealed.
     */
    public static long getUnsealCostMfum(int sealedLevel) {
        if (sealedLevel <= 0 || sealedLevel >= 10) return Long.MAX_VALUE;
        int requiredStage = sealedLevel + 1;
        return MateriaStageTable.getBaseMfumCastCost(requiredStage);
    }

    /**
     * Attempts to break a {@code Sealed (1..9)} enchantment using strictly higher-tier Materia
     * ({@code sourceTier >= sealedLevel + 1}) carried by {@code player}.
     * Tier 10 ({@code Sealed X}) can NEVER be unsealed.
     */
    public static boolean tryConsumeHigherTierMateriaToUnseal(Player player, int sealedLevel, boolean simulate) {
        if (player == null || sealedLevel <= 0 || sealedLevel >= 10) {
            return false;
        }
        if (player.isCreative()) {
            return true;
        }

        int minTier = sealedLevel + 1;
        long neededMfum = getUnsealCostMfum(sealedLevel);
        long satisfied = drainPlayerMateriaWithMinTier(player, minTier, neededMfum, true);
        if (satisfied < neededMfum) {
            return false;
        }
        if (!simulate) {
            drainPlayerMateriaWithMinTier(player, minTier, neededMfum, false);
        }
        return true;
    }

    /**
     * Attempts to consume {@code neededMfum} of ANY Materia stage ({@code T1..T10}) from {@code player}
     * (used for the small Materia cost when opening a Space Ring).
     */
    public static boolean tryConsumeAnyPlayerMateria(Player player, long neededMfum, boolean simulate) {
        if (player == null) return false;
        if (player.isCreative() || neededMfum <= 0L) return true;

        long satisfied = drainPlayerMateriaWithMinTier(player, 1, neededMfum, true);
        if (satisfied < neededMfum) {
            return false;
        }
        if (!simulate) {
            drainPlayerMateriaWithMinTier(player, 1, neededMfum, false);
        }
        return true;
    }

    private static long drainPlayerMateriaWithMinTier(Player player, int minTier, long neededMfum, boolean simulate) {
        long remaining = neededMfum;
        Inventory inv = player.getInventory();

        // 1. Orbis Cells / Calixes / Cores (T2..T10) matching tier >= minTier
        List<Integer> cellSlots = new ArrayList<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (st.getItem() instanceof OrbisCellItem) {
                int cellTier = OrbisCellItem.getTier(st);
                if (cellTier >= minTier && SpellFuelService.getAvailableCellMfum(st) > 0L) {
                    cellSlots.add(i);
                }
            }
        }
        // For normal opening (minTier == 1), drain lowest sufficient cell first; for unsealing, drain matching tier cleanly
        cellSlots.sort((a, b) -> Integer.compare(OrbisCellItem.getTier(inv.getItem(a)), OrbisCellItem.getTier(inv.getItem(b))));
        for (int idx : cellSlots) {
            if (remaining <= 0L) break;
            ItemStack cellStack = inv.getItem(idx);
            ItemStack working = simulate ? cellStack.copy() : cellStack;
            remaining -= SpellFuelService.drainFromOrbisCellStack(working, 1, remaining, simulate);
        }

        // 2. Tier 2 Materia Fumus Ampoules (if minTier <= 2)
        if (remaining > 0L && minTier <= 2) {
            for (int i = 0; i < inv.getContainerSize() && remaining > 0L; i++) {
                ItemStack st = inv.getItem(i);
                if (st.getItem() instanceof VisFumeAmpouleItem fumeAmp && VisFumeAmpouleItem.getEssenceType(st) != null) {
                    long mfumPerAmp = Math.max(1L, fumeAmp.getCapacity());
                    int avail = st.getCount();
                    long neededCount = Math.min(avail, (remaining + mfumPerAmp - 1L) / mfumPerAmp);
                    long got = Math.min(remaining, neededCount * mfumPerAmp);
                    if (!simulate && neededCount > 0L) {
                        st.shrink((int) neededCount);
                        ItemStack emptyAmp = new ItemStack(fumeAmp.getBaseItem(), (int) neededCount);
                        if (!inv.add(emptyAmp)) {
                            player.drop(emptyAmp, false);
                        }
                    }
                    remaining -= got;
                }
            }
        }

        // 3. Tier 1 Raw Essence Ampoules & Raw Essence Items (if minTier <= 1)
        if (remaining > 0L && minTier <= 1) {
            for (int i = 0; i < inv.getContainerSize() && remaining > 0L; i++) {
                ItemStack st = inv.getItem(i);
                if (st.getItem() instanceof EssenceAmpouleItem amp && EssenceAmpouleItem.getEssenceType(st) != null) {
                    long mraw = switch (amp.getTier()) {
                        case 1 -> 4L;
                        case 2 -> 16L;
                        default -> 64L;
                    };
                    long mfumPerAmp = mraw * MateriaStageTable.getMfumPerNativeUnit(1);
                    int avail = st.getCount();
                    long neededCount = Math.min(avail, (remaining + mfumPerAmp - 1L) / mfumPerAmp);
                    long got = Math.min(remaining, neededCount * mfumPerAmp);
                    if (!simulate && neededCount > 0L) {
                        st.shrink((int) neededCount);
                        ItemStack emptyAmp = switch (amp.getTier()) {
                            case 1 -> new ItemStack(ModItems.SMALL_AMPOULE.get(), (int) neededCount);
                            case 2 -> new ItemStack(ModItems.MEDIUM_AMPOULE.get(), (int) neededCount);
                            default -> new ItemStack(ModItems.LARGE_AMPOULE.get(), (int) neededCount);
                        };
                        if (!inv.add(emptyAmp)) {
                            player.drop(emptyAmp, false);
                        }
                    }
                    remaining -= got;
                }
            }

            for (int i = 0; i < inv.getContainerSize() && remaining > 0L; i++) {
                ItemStack st = inv.getItem(i);
                if (st.getItem() instanceof EssenceItem ess && ess.getTier() >= 1 && EssenceItem.getEssenceType(st) != null) {
                    long mraw = switch (ess.getTier()) {
                        case 1 -> 1L;
                        case 2 -> 4L;
                        default -> 16L;
                    };
                    long mfumPerItem = mraw * MateriaStageTable.getMfumPerNativeUnit(1);
                    int avail = st.getCount();
                    long neededCount = Math.min(avail, (remaining + mfumPerItem - 1L) / mfumPerItem);
                    long got = Math.min(remaining, neededCount * mfumPerItem);
                    if (!simulate && neededCount > 0L) {
                        st.shrink((int) neededCount);
                    }
                    remaining -= got;
                }
            }
        }

        return neededMfum - Math.max(0L, remaining);
    }

    /**
     * Ticks the optional Eidolite Materia Furnace inside a {@link SpaceRingItem}.
     *
     * @return {@code true} if the ring's state changed on this tick.
     */
    public static boolean tickRingFurnace(ServerLevel level, Player player, ItemStack ringStack) {
        if (ringStack == null || ringStack.isEmpty() || !(ringStack.getItem() instanceof SpaceRingItem)) {
            return false;
        }
        SpaceRingState state = getState(ringStack);
        if (!state.hasEidolicFurnace()) return false;
        if (isLockedForPlayer(ringStack, player)) return false;

        SpaceRingState.FurnaceState fs = state.furnaceState();
        if (!fs.active() || fs.inputTemplate().isEmpty() || fs.inputCount() <= 0) {
            if (fs.smeltProgress() > 0) {
                setState(ringStack, state.withFurnaceState(new SpaceRingState.FurnaceState(
                        fs.inputTemplate(), fs.inputCount(),
                        fs.outputTemplate(), fs.outputCount(),
                        0, fs.maxSmeltTime(), fs.active()
                )));
                return true;
            }
            return false;
        }

        SingleRecipeInput recipeInput = new SingleRecipeInput(fs.inputTemplate().copyWithCount(1));
        var match = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, recipeInput, level);
        if (match.isEmpty()) {
            if (fs.smeltProgress() > 0) {
                setState(ringStack, state.withFurnaceState(new SpaceRingState.FurnaceState(
                        fs.inputTemplate(), fs.inputCount(),
                        fs.outputTemplate(), fs.outputCount(),
                        0, fs.maxSmeltTime(), fs.active()
                )));
                return true;
            }
            return false;
        }

        ItemStack result = match.get().value().assemble(recipeInput, level.registryAccess());
        if (result.isEmpty()) return false;

        int maxOut = state.getMaxCountForItem(result);
        if (!fs.outputTemplate().isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(fs.outputTemplate(), result)) {
                return false;
            }
            if (fs.outputCount() + result.getCount() > maxOut) {
                return false;
            }
        }

        int targetCookTime = Math.max(20, match.get().value().cookingTime() / 2);

        // Verify Materia fuel before starting or finishing a smelt cycle
        if (fs.smeltProgress() == 0 && !canSupplySmeltFuel(player, state)) {
            return false;
        }

        int nextProgress = fs.smeltProgress() + 1;
        if (nextProgress < targetCookTime) {
            setState(ringStack, state.withFurnaceState(new SpaceRingState.FurnaceState(
                    fs.inputTemplate(), fs.inputCount(),
                    fs.outputTemplate(), fs.outputCount(),
                    nextProgress, targetCookTime, fs.active()
            )));
            return true;
        }

        // Complete 1 smelt item, draining SMELT_COST_MFUM from internal ring cells or player inventory
        SpaceRingState afterFuelState = consumeSmeltFuel(player, state);
        if (afterFuelState == null) {
            return false;
        }

        int newInCount = fs.inputCount() - 1;
        ItemStack newInTemplate = newInCount > 0 ? fs.inputTemplate() : ItemStack.EMPTY;
        ItemStack newOutTemplate = result.copyWithCount(1);
        int newOutCount = fs.outputCount() + result.getCount();

        SpaceRingState finalState = afterFuelState.withFurnaceState(new SpaceRingState.FurnaceState(
                newInTemplate, newInCount,
                newOutTemplate, newOutCount,
                0, targetCookTime, fs.active()
        ));
        setState(ringStack, finalState);
        return true;
    }

    private static boolean canSupplySmeltFuel(Player player, SpaceRingState state) {
        if (player.isCreative()) return true;
        for (SpaceRingState.StoredEntry e : state.items()) {
            if (e.template().getItem() instanceof OrbisCellItem && SpellFuelService.getAvailableCellMfum(e.template()) >= SMELT_COST_MFUM) {
                return true;
            }
            if (e.template().getItem() instanceof EssenceItem ess && ess.getTier() >= 1 && e.count() >= 2) {
                return true;
            }
        }
        return tryConsumeAnyPlayerMateria(player, SMELT_COST_MFUM, true);
    }

    private static SpaceRingState consumeSmeltFuel(Player player, SpaceRingState state) {
        if (player.isCreative()) return state;
        // 1. Check Orbis Cells or Raw Essence stored directly inside the Space Ring first
        Map<Integer, SpaceRingState.StoredEntry> map = state.toMutableSlotMap();
        for (Map.Entry<Integer, SpaceRingState.StoredEntry> entry : map.entrySet()) {
            SpaceRingState.StoredEntry se = entry.getValue();
            if (se.count() == 1 && se.template().getItem() instanceof OrbisCellItem
                    && SpellFuelService.getAvailableCellMfum(se.template()) >= SMELT_COST_MFUM) {
                ItemStack working = se.template().copyWithCount(1);
                long got = SpellFuelService.drainFromOrbisCellStack(working, 1, SMELT_COST_MFUM, false);
                if (got >= SMELT_COST_MFUM) {
                    map.put(entry.getKey(), new SpaceRingState.StoredEntry(entry.getKey(), working, 1));
                    return state.fromSlotMap(map);
                }
            }
            if (se.template().getItem() instanceof EssenceItem ess && ess.getTier() >= 1) {
                long mfumEach = (switch (ess.getTier()) {
                    case 1 -> 1L;
                    case 2 -> 4L;
                    default -> 16L;
                }) * 8L;
                int needed = (int) ((SMELT_COST_MFUM + mfumEach - 1L) / mfumEach);
                if (se.count() >= needed) {
                    int left = se.count() - needed;
                    if (left <= 0) {
                        map.remove(entry.getKey());
                    } else {
                        map.put(entry.getKey(), new SpaceRingState.StoredEntry(entry.getKey(), se.template(), left));
                    }
                    return state.fromSlotMap(map);
                }
            }
        }
        // 2. Fallback to player inventory Materia
        if (tryConsumeAnyPlayerMateria(player, SMELT_COST_MFUM, false)) {
            return state;
        }
        return null;
    }

    public static String toRoman(int level) {
        int idx = Math.clamp(level, 1, 10) - 1;
        return ROMAN[idx];
    }

    public static String getMateriaStageName(int tier) {
        int idx = Math.clamp(tier, 1, 10) - 1;
        return STAGE_NAMES[idx];
    }

    public static String formatCompactCount(int count) {
        if (count < 1000) {
            return Integer.toString(count);
        }
        if (count < 10_000) {
            double k = count / 1000.0D;
            return String.format(java.util.Locale.ROOT, "%.1fK", Math.floor(k * 10.0D) / 10.0D);
        }
        return (count / 1000) + "K";
    }
}
