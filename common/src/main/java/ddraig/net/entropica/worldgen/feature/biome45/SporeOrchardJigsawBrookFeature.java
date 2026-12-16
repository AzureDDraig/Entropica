package ddraig.net.entropica.worldgen.feature.biome45;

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
 * Biome #45 Feature #1: Reskinned Jigsaw Mycelial Brook ({@code spore_orchard_mycelial_brook}).
 *
 * <p>Reuses the 12 existing {@code data/entropica/structure/mossy_meadow_buttercup_brook/*.nbt}
 * Jigsaw templates directly at runtime, chaining {@code 3-5} non-overlapping stream pieces and
 * capping all outlets with pond/seep/seal terminators, reskinning blocks into the Spore Orchard
 * mycelial loam, mud, overgrown-stone, and spore-flora palette, and draping the brook watertight
 * onto the terrain inside the safe {@code 3x3} chunk write window.
 */
public class SporeOrchardJigsawBrookFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardJigsawBrookFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardJigsawBrookFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        ChunkPos center = new ChunkPos(context.origin());
        return Biome45FeatureHelper.assembleAndPlaceReskinnedBrook(
                context.level(),
                center,
                context.random(),
                context.origin(),
                Biome45FeatureHelper.BUTTERCUP_BROOK_FOLDER,
                SporeOrchardJigsawBrookFeature::reskinToSporeOrchard
        );
    }

    public static BlockState reskinToSporeOrchard(BlockState state, RandomSource random) {
        if (state == null || state.isAir()) {
            return Blocks.AIR.defaultBlockState();
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return switch (path) {
            case "vitae_spring_stone" -> Biome45FeatureHelper.mycelialTaigaLoam();
            case "calcite" -> random.nextInt(100) < 65
                    ? Blocks.MUD.defaultBlockState()
                    : Biome45FeatureHelper.overgrownStone();
            case "auroral_lily_pad" -> Blocks.LILY_PAD.defaultBlockState();
            case "auroral_buttercup", "meadow_butter_bell", "sun_dew_clover" -> pickSporeBrookFlora(random);
            case "overgrown_stone" -> Biome45FeatureHelper.overgrownStone();
            case "vitae_moss" -> Biome45FeatureHelper.vitaeMoss();
            case "moss_block" -> Blocks.MOSS_BLOCK.defaultBlockState();
            case "gravel" -> Blocks.GRAVEL.defaultBlockState();
            case "clay" -> Blocks.CLAY.defaultBlockState();
            case "water" -> Blocks.WATER.defaultBlockState();
            default -> state;
        };
    }

    private static BlockState pickSporeBrookFlora(RandomSource random) {
        return switch (random.nextInt(5)) {
            case 0 -> Biome45FeatureHelper.yellowSporePod();
            case 1 -> Biome45FeatureHelper.sporeBurstPuffball();
            case 2 -> Biome45FeatureHelper.verdantParasolMushroom();
            case 3 -> Blocks.BROWN_MUSHROOM.defaultBlockState();
            default -> Blocks.RED_MUSHROOM.defaultBlockState();
        };
    }
}
