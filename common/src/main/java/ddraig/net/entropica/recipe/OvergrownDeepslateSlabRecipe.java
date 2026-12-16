package ddraig.net.entropica.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome37.DeepMossType;
import ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock;
import ddraig.net.entropica.item.biome37.DeepMossScrapItem;
import ddraig.net.entropica.item.biome37.OvergrownDeepslateBlockItem;
import ddraig.net.entropica.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Preserves {@link DeepMossType} strain lore across all {@code 11} strains when crafting:
 * <ul>
 *   <li>{@code 3x Overgrown Deepslate} (horizontal {@code 3x1} row, matching strain) &rarr;
 *       {@code 6x Overgrown Deepslate Slab} (same strain)</li>
 *   <li>{@code 2x Overgrown Deepslate Slab} (matching strain) &rarr;
 *       {@code 1x Overgrown Deepslate} (same strain)</li>
 *   <li>{@code 1x Overgrown Deepslate Slab (Normal)} + {@code 1x Deep Moss Scrap} &rarr;
 *       {@code 1x Overgrown Deepslate Slab} (inoculated with that Scrap's strain)</li>
 * </ul>
 */
public class OvergrownDeepslateSlabRecipe extends CustomRecipe {

    public OvergrownDeepslateSlabRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !assembleResult(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return assembleResult(input);
    }

    public static ItemStack assembleResult(CraftingInput input) {
        Item fullItem = BuiltInRegistries.ITEM.getValue(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_deepslate"));
        Item slabItem = BuiltInRegistries.ITEM.getValue(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_deepslate_slab"));

        List<ItemStack> nonEmpty = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            ItemStack st = input.getItem(i);
            if (!st.isEmpty()) {
                nonEmpty.add(st);
            }
        }

        // Case 1: 3x Overgrown Deepslate in a single horizontal row (width == 3, height == 1) -> 6x Overgrown Deepslate Slab (same strain)
        if (nonEmpty.size() == 3 && input.width() == 3 && input.height() == 1) {
            DeepMossType commonStrain = null;
            for (ItemStack st : nonEmpty) {
                if (!st.is(fullItem)) {
                    return ItemStack.EMPTY;
                }
                DeepMossType strain = OvergrownDeepslateBlockItem.getMossType(st);
                if (commonStrain == null) {
                    commonStrain = strain;
                } else if (commonStrain != strain) {
                    return ItemStack.EMPTY;
                }
            }
            if (commonStrain != null) {
                return commonStrain.applyToStack(new ItemStack(slabItem, 6), OvergrownDeepslateBlock.MOSS_TYPE);
            }
        }

        // Case 2: 2 items -> either 2x Overgrown Deepslate Slab (same strain) -> 1x Overgrown Deepslate (same strain),
        // OR 1x Overgrown Deepslate Slab (Normal) + 1x Deep Moss Scrap -> 1x Overgrown Deepslate Slab (Scrap strain)
        if (nonEmpty.size() == 2) {
            ItemStack a = nonEmpty.get(0);
            ItemStack b = nonEmpty.get(1);
            if (a.is(slabItem) && b.is(slabItem)) {
                DeepMossType sa = OvergrownDeepslateBlockItem.getMossType(a);
                DeepMossType sb = OvergrownDeepslateBlockItem.getMossType(b);
                if (sa == sb) {
                    return sa.applyToStack(new ItemStack(fullItem, 1), OvergrownDeepslateBlock.MOSS_TYPE);
                }
            }
            ItemStack slabStack = a.is(slabItem) ? a : (b.is(slabItem) ? b : ItemStack.EMPTY);
            ItemStack scrapStack = a.getItem() instanceof DeepMossScrapItem ? a
                    : (b.getItem() instanceof DeepMossScrapItem ? b : ItemStack.EMPTY);
            if (!slabStack.isEmpty() && !scrapStack.isEmpty()
                    && OvergrownDeepslateBlockItem.getMossType(slabStack) == DeepMossType.NORMAL
                    && scrapStack.getItem() instanceof DeepMossScrapItem scrapItem) {
                return scrapItem.getMossType().applyToStack(new ItemStack(slabItem, 1), OvergrownDeepslateBlock.MOSS_TYPE);
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<OvergrownDeepslateSlabRecipe> getSerializer() {
        return ModRecipes.OVERGROWN_DEEPSLATE_SLAB_SERIALIZER.get();
    }

    public static class Serializer implements RecipeSerializer<OvergrownDeepslateSlabRecipe> {
        private final MapCodec<OvergrownDeepslateSlabRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, OvergrownDeepslateSlabRecipe> streamCodec;

        public Serializer() {
            this.codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(CustomRecipe::category)
            ).apply(inst, OvergrownDeepslateSlabRecipe::new));

            this.streamCodec = StreamCodec.composite(
                    CraftingBookCategory.STREAM_CODEC, CustomRecipe::category,
                    OvergrownDeepslateSlabRecipe::new
            );
        }

        @Override
        public MapCodec<OvergrownDeepslateSlabRecipe> codec() {
            return this.codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, OvergrownDeepslateSlabRecipe> streamCodec() {
            return this.streamCodec;
        }
    }
}
