package ddraig.net.entropica.worldgen.feature.biome49;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #49 Feature #1: Reskinned Jigsaw Sanguine Gorge Brook ({@code crimson_orchard_sanguine_gorge_brook}).
 * Reuses the 12 {@code mossy_meadow_buttercup_brook/*.nbt} Jigsaw stream pieces ({@code 0} duplicate {@code .nbt} files),
 * reskinning channel beds and gorge banks into {@code Sanguine Stone}, {@code Red Clay Sand}, {@code Sinew-Blade Turf},
 * {@code Crimson Ridge Moss}, {@code Red Algae}, {@code Blood-Root Succulents}, and floating {@code Sanguine Lilies}
 * on harmless crimson-tinted {@code Water}.
 */
public class CrimsonOrchardSanguineGorgeBrookFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardSanguineGorgeBrookFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardSanguineGorgeBrookFeature() {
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
                CrimsonOrchardSanguineGorgeBrookFeature::reskinToCrimsonOrchard,
                Biome49FeatureHelper.redClaySand(),
                Biome49FeatureHelper.sanguineStone()
        );
    }

    public static BlockState reskinToCrimsonOrchard(BlockState state, RandomSource random) {
        if (state == null || state.isAir()) {
            return Blocks.AIR.defaultBlockState();
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return switch (path) {
            case "vitae_spring_stone", "calcite" -> random.nextInt(100) < 60
                    ? Biome49FeatureHelper.sanguineStone()
                    : Biome49FeatureHelper.redClaySand();
            case "clay", "gravel" -> random.nextInt(100) < 70
                    ? Biome49FeatureHelper.redClaySand()
                    : Biome49FeatureHelper.sanguineStone();
            case "auroral_lily_pad", "lily_pad" -> Biome49FeatureHelper.sanguineLily();
            case "auroral_buttercup", "meadow_butter_bell", "sun_dew_clover" -> pickCrimsonBrookFlora(random);
            case "overgrown_stone" -> random.nextInt(100) < 65
                    ? Biome49FeatureHelper.sinewBladeTurf()
                    : Biome49FeatureHelper.sanguineStone();
            case "vitae_moss", "moss_block" -> Biome49FeatureHelper.crimsonRidgeMoss();
            case "water" -> Blocks.WATER.defaultBlockState();
            default -> state;
        };
    }

    private static BlockState pickCrimsonBrookFlora(RandomSource random) {
        return switch (random.nextInt(4)) {
            case 0 -> Biome49FeatureHelper.bloodRootSucculent();
            case 1 -> Biome49FeatureHelper.sanguineChaliceBloom();
            case 2 -> Biome49FeatureHelper.redAlgae(false);
            default -> Biome49FeatureHelper.crimsonVeinFern();
        };
    }
}
