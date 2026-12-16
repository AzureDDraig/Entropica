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
 * Feature #5: Sunlit Aureate Calcite &amp; Vitae Spring-Stone Spire Outcrop.
 */
public class AureateCalciteSpireFeature extends Feature<NoneFeatureConfiguration> {

    public AureateCalciteSpireFeature(Codec<NoneFeatureConfiguration> codec) {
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

        BlockState calcite = Biome43FeatureHelper.resolve("aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState springStone = Biome43FeatureHelper.resolve("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
        BlockState vanillaCalcite = Blocks.CALCITE.defaultBlockState();
        BlockState moss = Biome43FeatureHelper.resolve("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();

        int height = 4 + random.nextInt(4);
        int leanX = random.nextInt(3) - 1;
        int leanZ = random.nextInt(3) - 1;

        for (int dy = -1; dy <= height; dy++) {
            double t = Math.max(0.0D, dy / (double) height);
            double rad = (1.0D - t) * 1.85D + 0.55D;
            int cx = (int) Math.round(leanX * t);
            int cz = (int) Math.round(leanZ * t);
            int rCeil = (int) Math.ceil(rad);
            for (int dx = -rCeil; dx <= rCeil; dx++) {
                for (int dz = -rCeil; dz <= rCeil; dz++) {
                    if (dx * dx + dz * dz <= rad * rad) {
                        BlockPos p = ground.offset(cx + dx, dy, cz + dz);
                        BlockState blk = (dy == height || (dx == 0 && dz == 0))
                                ? calcite
                                : ((dy <= 0 && random.nextInt(3) == 0) ? moss : (random.nextInt(3) == 0 ? vanillaCalcite : springStone));
                        level.setBlock(p, blk, 2);
                    }
                }
            }
        }
        return true;
    }
}
