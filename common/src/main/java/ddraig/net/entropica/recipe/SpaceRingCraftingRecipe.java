package ddraig.net.entropica.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ddraig.net.entropica.component.SpaceRingState;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.OrbisCellItem;
import ddraig.net.entropica.item.SpaceRingItem;
import ddraig.net.entropica.item.VisFumeAmpouleItem;
import ddraig.net.entropica.registry.ModItems;
import ddraig.net.entropica.registry.ModRecipes;
import ddraig.net.entropica.spell.fuel.MateriaStageTable;
import ddraig.net.entropica.spell.fuel.SpellFuelService;
import ddraig.net.entropica.util.SpaceRingHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Dynamic Materia-scaling crafting & upgrading recipe for {@link SpaceRingItem}, shared between
 * standard Crafting Tables (3x3) and the Aetheric Synthesizer (5x5):
 * <ul>
 *     <li><b>Infuse Base Ring</b>: {@code 1x Arcanite Ring Band} + {@code 1+ Filled Materia Cells / Ampoules / Essences}
 *         (+ optional Eidolite + Crafting Table / Furnace) &rarr; {@code Space Ring} with dynamic 1–90 slots and
 *         64–8,192 stack size, returning empty Materia Cells/Ampoules.</li>
 *     <li><b>Direct 3x3 Circle Forge</b>: {@code 4x Arcanite Ingots} in a circle ({@code " A " / "ACA" / " A "})
 *         around a Filled Materia Cell (+ optional corner cells) &rarr; {@code Space Ring}.</li>
 *     <li><b>Expand / Upgrade Existing Space Ring</b>: {@code 1x Space Ring} + additional Filled Materia Cells
 *         and/or {@code Eidolite + Crafting Table / Furnace} &rarr; expanded {@code Space Ring} preserving all
 *         stored items, custom names, and {@code Sealed} enchantments.</li>
 * </ul>
 */
public class SpaceRingCraftingRecipe extends CustomRecipe {

    public SpaceRingCraftingRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !assembleFromCraftingInput(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return assembleFromCraftingInput(input);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remainders = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            ItemStack st = input.getItem(i);
            ItemStack drained = getDrainedRemainder(st);
            if (!drained.isEmpty()) {
                remainders.set(i, drained);
            }
        }
        return remainders;
    }

    /**
     * Returns the empty container left behind after draining 1 unit of a filled Materia Cell or Ampoule.
     */
    public static ItemStack getDrainedRemainder(ItemStack inputStack) {
        if (inputStack == null || inputStack.isEmpty()) return ItemStack.EMPTY;
        if (inputStack.getItem() instanceof OrbisCellItem) {
            // Return a clean empty cell of the exact same tier/type (Orbis Cell, Sublimated, Calix, Monad, Athanor)
            return new ItemStack(inputStack.getItem(), 1);
        }
        if (inputStack.getItem() instanceof VisFumeAmpouleItem fumeAmp) {
            return new ItemStack(fumeAmp.getBaseItem(), 1);
        }
        if (inputStack.getItem() instanceof EssenceAmpouleItem essAmp) {
            return switch (essAmp.getTier()) {
                case 1 -> new ItemStack(ModItems.SMALL_AMPOULE.get(), 1);
                case 2 -> new ItemStack(ModItems.MEDIUM_AMPOULE.get(), 1);
                default -> new ItemStack(ModItems.LARGE_AMPOULE.get(), 1);
            };
        }
        return ItemStack.EMPTY;
    }

    /**
     * Returns how much T2 Fumus equivalent ({@code Mfum}) a single unit of {@code stack} contributes
     * when consumed in crafting/upgrading a Space Ring, or {@code -1L} if {@code stack} is not a valid
     * filled Materia item.
     */
    public static long extractSingleItemMateriaMfum(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return -1L;

        if (stack.getItem() instanceof OrbisCellItem) {
            long mfum = SpellFuelService.getAvailableCellMfum(stack);
            return mfum > 0L ? mfum : -1L;
        }
        if (stack.getItem() instanceof VisFumeAmpouleItem fumeAmp) {
            if (VisFumeAmpouleItem.getEssenceType(stack) == null) return -1L;
            return Math.max(1L, fumeAmp.getCapacity());
        }
        if (stack.getItem() instanceof EssenceAmpouleItem essAmp) {
            if (EssenceAmpouleItem.getEssenceType(stack) == null) return -1L;
            long mraw = switch (essAmp.getTier()) {
                case 1 -> 4L;
                case 2 -> 16L;
                default -> 64L;
            };
            return mraw * MateriaStageTable.getMfumPerNativeUnit(1);
        }
        if (stack.getItem() instanceof EssenceItem ess && ess.getTier() >= 1) {
            if (EssenceItem.getEssenceType(stack) == null) return -1L;
            long mraw = switch (ess.getTier()) {
                case 1 -> 1L;
                case 2 -> 4L;
                default -> 16L;
            };
            return mraw * MateriaStageTable.getMfumPerNativeUnit(1);
        }
        return -1L;
    }

    public static ItemStack assembleFromCraftingInput(CraftingInput input) {
        // Check Direct 3x3 Circle Pattern (" A " / "ACA" / " A ") first
        if (input.width() == 3 && input.height() == 3) {
            ItemStack top = input.getItem(1);
            ItemStack left = input.getItem(3);
            ItemStack center = input.getItem(4);
            ItemStack right = input.getItem(5);
            ItemStack bottom = input.getItem(7);

            if (isArcaniteIngot(top) && isArcaniteIngot(left) && isArcaniteIngot(right) && isArcaniteIngot(bottom)
                    && extractSingleItemMateriaMfum(center) > 0L) {
                List<ItemStack> remainingExtras = new ArrayList<>();
                remainingExtras.add(center);
                for (int cornerIdx : new int[]{0, 2, 6, 8}) {
                    ItemStack corner = input.getItem(cornerIdx);
                    if (!corner.isEmpty()) {
                        remainingExtras.add(corner);
                    }
                }
                double bonus = (isChargedArcanite(top) ? 0.0625D : 0.0D)
                        + (isChargedArcanite(left) ? 0.0625D : 0.0D)
                        + (isChargedArcanite(right) ? 0.0625D : 0.0D)
                        + (isChargedArcanite(bottom) ? 0.0625D : 0.0D);
                return evaluateBaseOrUpgrade(ItemStack.EMPTY, true, 1.0D + bonus, remainingExtras);
            }
        }

        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            ItemStack st = input.getItem(i);
            if (!st.isEmpty()) {
                stacks.add(st);
            }
        }
        return evaluateShapelessStacks(stacks);
    }

    /**
     * Evaluates the 5x5 Aetheric Synthesizer grid (slots {@code 0..24}) for dynamic Space Ring creation or upgrading.
     */
    public static ItemStack assembleFromSynthesizerGrid(Container synthInventory) {
        // Also support 3x3 circle of 4 Arcanite Ingots anywhere on the 5x5 Synthesizer table with Materia in the middle!
        int minR = 5, maxR = -1, minC = 5, maxC = -1;
        List<ItemStack> allNonEmpty = new ArrayList<>();
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                ItemStack st = synthInventory.getItem(r * 5 + c);
                if (!st.isEmpty()) {
                    allNonEmpty.add(st);
                    if (r < minR) minR = r;
                    if (r > maxR) maxR = r;
                    if (c < minC) minC = c;
                    if (c > maxC) maxC = c;
                }
            }
        }
        if (allNonEmpty.isEmpty()) return ItemStack.EMPTY;

        if (maxR - minR + 1 == 3 && maxC - minC + 1 == 3) {
            ItemStack top = synthInventory.getItem(minR * 5 + (minC + 1));
            ItemStack left = synthInventory.getItem((minR + 1) * 5 + minC);
            ItemStack center = synthInventory.getItem((minR + 1) * 5 + (minC + 1));
            ItemStack right = synthInventory.getItem((minR + 1) * 5 + (minC + 2));
            ItemStack bottom = synthInventory.getItem((minR + 2) * 5 + (minC + 1));
            if (isArcaniteIngot(top) && isArcaniteIngot(left) && isArcaniteIngot(right) && isArcaniteIngot(bottom)) {
                if (center.isEmpty() && allNonEmpty.size() == 4) {
                    return new ItemStack(ModItems.ARCANITE_RING_BAND.get(), 1);
                }
                if (extractSingleItemMateriaMfum(center) > 0L) {
                    List<ItemStack> extras = new ArrayList<>();
                    extras.add(center);
                    for (int[] rc : new int[][]{{0, 0}, {0, 2}, {2, 0}, {2, 2}}) {
                        ItemStack corner = synthInventory.getItem((minR + rc[0]) * 5 + (minC + rc[1]));
                        if (!corner.isEmpty()) extras.add(corner);
                    }
                    double bonus = (isChargedArcanite(top) ? 0.0625D : 0.0D)
                            + (isChargedArcanite(left) ? 0.0625D : 0.0D)
                            + (isChargedArcanite(right) ? 0.0625D : 0.0D)
                            + (isChargedArcanite(bottom) ? 0.0625D : 0.0D);
                    return evaluateBaseOrUpgrade(ItemStack.EMPTY, true, 1.0D + bonus, extras);
                }
            }
        }

        return evaluateShapelessStacks(allNonEmpty);
    }

    private static ItemStack evaluateShapelessStacks(List<ItemStack> stacks) {
        if (stacks.size() < 2) return ItemStack.EMPTY;

        ItemStack baseBand = ItemStack.EMPTY;
        ItemStack existingRing = ItemStack.EMPTY;
        List<ItemStack> others = new ArrayList<>();

        for (ItemStack st : stacks) {
            if (st.is(ModItems.ARCANITE_RING_BAND.get())) {
                if (!baseBand.isEmpty() || !existingRing.isEmpty()) return ItemStack.EMPTY;
                baseBand = st;
            } else if (st.getItem() instanceof SpaceRingItem) {
                if (!existingRing.isEmpty() || !baseBand.isEmpty()) return ItemStack.EMPTY;
                existingRing = st;
            } else {
                others.add(st);
            }
        }

        if (baseBand.isEmpty() && existingRing.isEmpty()) {
            return ItemStack.EMPTY;
        }

        return evaluateBaseOrUpgrade(existingRing, !baseBand.isEmpty(), 1.0D, others);
    }

    private static ItemStack evaluateBaseOrUpgrade(
            ItemStack existingRing,
            boolean isNewBaseCreation,
            double materiaMultiplier,
            List<ItemStack> modifiers
    ) {
        if (modifiers.isEmpty()) return ItemStack.EMPTY;

        long totalAddedMfum = 0L;
        int materiaSourceCount = 0;
        int eidoliteUnits = 0; // 1 core = 2 units, 1 ingot = 1 unit (2 units required per Eidolic module)
        boolean wantCrafter = false;
        boolean wantFurnace = false;

        for (ItemStack st : modifiers) {
            long mfum = extractSingleItemMateriaMfum(st);
            if (mfum > 0L) {
                materiaSourceCount++;
                long scaled = Math.max(1L, Math.round(mfum * materiaMultiplier));
                try {
                    totalAddedMfum = Math.addExact(totalAddedMfum, scaled);
                } catch (ArithmeticException overflow) {
                    totalAddedMfum = Long.MAX_VALUE / 2L;
                }
                continue;
            }

            if (isEidoliteCore(st)) {
                eidoliteUnits += 2;
            } else if (isEidoliteIngot(st)) {
                eidoliteUnits += 1;
            } else if (st.is(Items.CRAFTING_TABLE)) {
                if (wantCrafter) return ItemStack.EMPTY;
                wantCrafter = true;
            } else if (st.is(Items.FURNACE) || st.is(ModItems.MATERIA_FURNACE_ITEM.get())) {
                if (wantFurnace) return ItemStack.EMPTY;
                wantFurnace = true;
            } else {
                // Unknown extraneous item in grid
                return ItemStack.EMPTY;
            }
        }

        int requestedModules = (wantCrafter ? 1 : 0) + (wantFurnace ? 1 : 0);
        if (requestedModules == 0 && eidoliteUnits > 0) {
            return ItemStack.EMPTY;
        }
        if (eidoliteUnits < requestedModules * 2 || eidoliteUnits > requestedModules * 2 + 1) {
            if (requestedModules > 0) return ItemStack.EMPTY;
        }

        if (isNewBaseCreation) {
            // Creating a brand-new Space Ring MUST include at least 1 filled Materia source!
            if (materiaSourceCount <= 0 || totalAddedMfum <= 0L) {
                return ItemStack.EMPTY;
            }
            ItemStack out = new ItemStack(ModItems.SPACE_RING.get(), 1);
            SpaceRingState state = SpaceRingState.fromInvestedMfum(totalAddedMfum, wantCrafter, wantFurnace);
            SpaceRingHelper.setState(out, state);
            return out;
        }

        // Upgrading an existing Space Ring
        SpaceRingState prevState = SpaceRingHelper.getState(existingRing);
        boolean addingNewCrafter = wantCrafter && !prevState.hasEidolicCrafter();
        boolean addingNewFurnace = wantFurnace && !prevState.hasEidolicFurnace();
        if ((wantCrafter && !addingNewCrafter) || (wantFurnace && !addingNewFurnace)) {
            return ItemStack.EMPTY;
        }
        boolean expandingMateria = materiaSourceCount > 0 && totalAddedMfum > 0L
                && (prevState.slotCount() < SpaceRingState.MAX_SLOTS
                || prevState.stackLimitFor64() < SpaceRingState.MAX_STACK_LIMIT_64);

        if (!addingNewCrafter && !addingNewFurnace && !expandingMateria) {
            return ItemStack.EMPTY;
        }

        ItemStack upgraded = existingRing.copyWithCount(1);
        SpaceRingState nextState = prevState.withAdditionalMateriaAndModules(
                totalAddedMfum,
                addingNewCrafter,
                addingNewFurnace
        );
        SpaceRingHelper.setState(upgraded, nextState);
        return upgraded;
    }

    private static boolean isArcaniteIngot(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(ModItems.ARCANITE_INGOT.get()) || stack.is(ModItems.CHARGED_ARCANITE_INGOT.get()));
    }

    private static boolean isChargedArcanite(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModItems.CHARGED_ARCANITE_INGOT.get());
    }

    private static boolean isEidoliteCore(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item == ModItems.EIDOLITE_CORE.get()
                || item == ModItems.CHARGED_EIDOLITE_CORE.get()
                || item == ModItems.ANCIENT_EIDOLITE_CORE.get();
    }

    private static boolean isEidoliteIngot(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(ModItems.EIDOLITE_INGOT.get()) || stack.is(ModItems.CHARGED_EIDOLITE_INGOT.get()));
    }

    @Override
    public RecipeSerializer<SpaceRingCraftingRecipe> getSerializer() {
        return ModRecipes.SPACE_RING_CRAFTING_SERIALIZER.get();
    }

    public static class Serializer implements RecipeSerializer<SpaceRingCraftingRecipe> {
        private final MapCodec<SpaceRingCraftingRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, SpaceRingCraftingRecipe> streamCodec;

        public Serializer() {
            this.codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(CustomRecipe::category)
            ).apply(inst, SpaceRingCraftingRecipe::new));

            this.streamCodec = StreamCodec.composite(
                    CraftingBookCategory.STREAM_CODEC, CustomRecipe::category,
                    SpaceRingCraftingRecipe::new
            );
        }

        @Override
        public MapCodec<SpaceRingCraftingRecipe> codec() {
            return this.codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SpaceRingCraftingRecipe> streamCodec() {
            return this.streamCodec;
        }
    }
}
