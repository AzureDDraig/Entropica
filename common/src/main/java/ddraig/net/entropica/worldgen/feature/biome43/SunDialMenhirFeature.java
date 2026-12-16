package ddraig.net.entropica.worldgen.feature.biome43;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Feature #9: Ancient Pure-Cube Sun-Dial Standing Menhir of Vitae Spring-Stone &amp; Aureate Calcite.
 */
public class SunDialMenhirFeature extends Feature<NoneFeatureConfiguration> {

    public SunDialMenhirFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos ground = Biome43FeatureHelper.findDryGround(level, context.origin(), 5);
        if (ground == null) {
            return false;
        }

        BlockState springStone = Biome43FeatureHelper.resolve("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
        BlockState calcite = Biome43FeatureHelper.resolve("aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState moss = Biome43FeatureHelper.resolve("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState lily = Biome43FeatureHelper.resolve("sun_chalice_lily", Blocks.DANDELION).defaultBlockState();

        int h = 4 + random.nextInt(3);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 1) {
                    level.setBlock(ground.offset(dx, -1, dz), springStone, 2);
                    level.setBlock(ground.offset(dx, 0, dz), (dx == 0 && dz == 0) ? calcite : moss, 2);
                }
            }
        }
        for (int dy = 1; dy <= h; dy++) {
            level.setBlock(ground.above(dy), dy == h ? calcite : springStone, 2);
        }

        // 4 Cardinal hour-marker stones + Sun-Chalice Lilies at radius 3
        int[][] cardinals = {{3, 0}, {-3, 0}, {0, 3}, {0, -3}};
        for (int[] c : cardinals) {
            BlockPos mPos = Biome43FeatureHelper.findDryGround(level, ground.offset(c[0], 0, c[1]), 2);
            if (mPos != null) {
                level.setBlock(mPos.below(), calcite, 2);
                Biome43FeatureHelper.setFloraIfValid(level, mPos, lily);
            }
        }
        return true;
    }
}
