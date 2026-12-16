package ddraig.net.entropica.worldgen.feature.biome43;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Feature #12: Sunlit Meadow Flora Mosaic of 2-tall {@code Golden Pollen-Plume Grass},
 * 3D {@code Sun-Chalice Lily}, {@code Sun-Dew Clover}, and short meadow grass.
 */
public class RadiantFieldsFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public RadiantFieldsFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        Block pollenGrass = Biome43FeatureHelper.resolve("golden_pollen_grass", Blocks.TALL_GRASS);
        BlockState lily = Biome43FeatureHelper.resolve("sun_chalice_lily", Blocks.DANDELION).defaultBlockState();
        BlockState clover = Biome43FeatureHelper.resolve("sun_dew_clover", Blocks.SHORT_GRASS).defaultBlockState();
        BlockState shortGrass = Blocks.SHORT_GRASS.defaultBlockState();

        int placed = 0;
        for (int i = 0; i < 28; i++) {
            int dx = random.nextInt(13) - 6;
            int dz = random.nextInt(13) - 6;
            BlockPos spot = Biome43FeatureHelper.findDryGround(level, origin.offset(dx, 0, dz), 4);
            if (spot == null || !level.getBlockState(spot).isAir()) {
                continue;
            }
            int roll = random.nextInt(12);
            if (roll < 4 && pollenGrass instanceof DoublePlantBlock && level.getBlockState(spot.above()).isAir()) {
                DoublePlantBlock.placeAt(level, pollenGrass.defaultBlockState(), spot, 2);
                placed++;
            } else if (roll < 7) {
                if (lily.canSurvive(level, spot)) {
                    level.setBlock(spot, lily, 2);
                    placed++;
                }
            } else if (roll < 9) {
                if (clover.canSurvive(level, spot)) {
                    level.setBlock(spot, clover, 2);
                    placed++;
                }
            } else if (shortGrass.canSurvive(level, spot)) {
                level.setBlock(spot, shortGrass, 2);
                placed++;
            }
        }
        return placed > 0;
    }
}
