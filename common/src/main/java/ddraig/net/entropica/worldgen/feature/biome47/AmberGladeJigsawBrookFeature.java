package ddraig.net.entropica.worldgen.feature.biome47;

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
 * Biome #47 Feature #1: Reskinned Jigsaw Warm-Amber Brook ({@code amber_glade_warm_amber_brook}).
 * Reuses the 12 {@code mossy_meadow_buttercup_brook/*.nbt} Jigsaw stream pieces inside a worldgen Feature
 * ({@code 0} duplicated {@code .nbt} files), reskinning banks and blooms into {@code Vitae Spring Stone},
 * {@code Overgrown Stone}, {@code Overgrown Aureate Calcite}, {@code Vitae Moss}, floating
 * {@code Mist-Veil Marshmallows} on regular clear {@code Water}, {@code Amber-Tear Orchids},
 * {@code Amber Nectar Blossoms}, and {@code Meadow Butter-Bells}.
 */
public class AmberGladeJigsawBrookFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeJigsawBrookFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeJigsawBrookFeature() {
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
                AmberGladeJigsawBrookFeature::reskinToAmberGlade
        );
    }

    public static BlockState reskinToAmberGlade(BlockState state, RandomSource random) {
        if (state == null || state.isAir()) {
            return Blocks.AIR.defaultBlockState();
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return switch (path) {
            case "vitae_spring_stone" -> Biome47FeatureHelper.vitaeSpringStone();
            case "calcite" -> random.nextInt(100) < 55
                    ? Biome47FeatureHelper.vitaeSpringStone()
                    : Biome47FeatureHelper.overgrownAureateCalcite();
            case "clay", "gravel" -> random.nextInt(100) < 65
                    ? Biome47FeatureHelper.vitaeSpringStone()
                    : Blocks.GRAVEL.defaultBlockState();
            case "auroral_lily_pad", "lily_pad" -> random.nextInt(100) < 70
                    ? Biome47FeatureHelper.mistVeilMarshmallow()
                    : Blocks.LILY_PAD.defaultBlockState();
            case "auroral_buttercup", "meadow_butter_bell", "sun_dew_clover" -> pickAmberBrookBloom(random);
            case "overgrown_stone" -> Biome47FeatureHelper.overgrownStone();
            case "vitae_moss", "moss_block" -> Biome47FeatureHelper.vitaeMoss();
            case "water" -> Blocks.WATER.defaultBlockState();
            default -> state;
        };
    }

    private static BlockState pickAmberBrookBloom(RandomSource random) {
        return switch (random.nextInt(3)) {
            case 0 -> Biome47FeatureHelper.amberTearOrchid();
            case 1 -> Biome47FeatureHelper.amberNectarBlossom();
            default -> Biome47FeatureHelper.meadowButterBell();
        };
    }
}
