package ddraig.net.entropica.worldgen.feature.biome46;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #46 Feature #1: Reskinned Jigsaw Fata-Morgana Brook ({@code shimmering_glade_fata_morgana_brook}).
 *
 * <p>Reuses the 12 existing {@code data/entropica/structure/mossy_meadow_buttercup_brook/*.nbt}
 * Jigsaw stream templates directly at runtime, chaining {@code 3-5} non-overlapping stream pieces
 * and capping all outlets with pond/seep/seal terminators, reskinning banks and blooms into the
 * Shimmering Glade vitreous {@code glass_sand}, {@code overgrown_aureate_calcite}, {@code vitae_moss},
 * and mirage/sun-dew flower palette inside the safe {@code 3x3} chunk write window.
 */
public class ShimmeringGladeJigsawBrookFeature extends Feature<NoneFeatureConfiguration> {

    public ShimmeringGladeJigsawBrookFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeJigsawBrookFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        ChunkPos center = new ChunkPos(context.origin());
        return Biome46FeatureHelper.assembleAndPlaceReskinnedBrook(
                context.level(),
                center,
                context.random(),
                context.origin(),
                Biome46FeatureHelper.BUTTERCUP_BROOK_FOLDER,
                ShimmeringGladeJigsawBrookFeature::reskinToShimmeringGlade
        );
    }

    public static BlockState reskinToShimmeringGlade(BlockState state, RandomSource random) {
        if (state == null || state.isAir()) {
            return Blocks.AIR.defaultBlockState();
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return switch (path) {
            case "vitae_spring_stone" -> Biome46FeatureHelper.glassSand();
            case "calcite" -> random.nextInt(100) < 60
                    ? Biome46FeatureHelper.overgrownAureateCalcite()
                    : Biome46FeatureHelper.glassSand();
            case "clay" -> Biome46FeatureHelper.vitreousStone();
            case "auroral_lily_pad" -> Blocks.LILY_PAD.defaultBlockState();
            case "auroral_buttercup", "meadow_butter_bell", "sun_dew_clover" -> pickGladeBrookBloom(random);
            case "overgrown_stone" -> Biome46FeatureHelper.overgrownStone();
            case "vitae_moss" -> Biome46FeatureHelper.vitaeMoss();
            case "moss_block" -> Blocks.MOSS_BLOCK.defaultBlockState();
            case "gravel" -> Blocks.GRAVEL.defaultBlockState();
            case "water" -> Blocks.WATER.defaultBlockState();
            default -> state;
        };
    }

    private static BlockState pickGladeBrookBloom(RandomSource random) {
        return switch (random.nextInt(3)) {
            case 0 -> Biome46FeatureHelper.shimmeringMirageBlossom();
            case 1 -> Biome46FeatureHelper.sunDewPrismLily();
            default -> Biome46FeatureHelper.amberNectarBlossom();
        };
    }
}
