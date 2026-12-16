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
 * Feature #6: Sun-Warmed Overgrown Stone, Vitae Spring-Stone &amp; Vitae Moss Boulder Cluster.
 */
public class SunWarmedBoulderClusterFeature extends Feature<NoneFeatureConfiguration> {

    public SunWarmedBoulderClusterFeature(Codec<NoneFeatureConfiguration> codec) {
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

        BlockState overgrownCalcite = Biome43FeatureHelper.resolve("overgrown_aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState springStone = Biome43FeatureHelper.resolve("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
        BlockState calcite = Biome43FeatureHelper.resolve("aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState moss = Biome43FeatureHelper.resolve("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState lily = Biome43FeatureHelper.resolve("sun_chalice_lily", Blocks.DANDELION).defaultBlockState();

        int count = 2 + random.nextInt(2);
        for (int b = 0; b < count; b++) {
            BlockPos center = Biome43FeatureHelper.findDryGround(
                    level,
                    ground.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2),
                    3
            );
            if (center == null) {
                continue;
            }
            double rad = 1.4D + random.nextDouble() * 0.9D;
            int rCeil = (int) Math.ceil(rad);
            int topCenterY = Integer.MIN_VALUE;
            for (int dx = -rCeil; dx <= rCeil; dx++) {
                for (int dy = -1; dy <= rCeil; dy++) {
                    for (int dz = -rCeil; dz <= rCeil; dz++) {
                        double d = (dx * dx + dy * dy * 1.35D + dz * dz);
                        if (d <= rad * rad) {
                            BlockPos p = center.offset(dx, dy, dz);
                            double dAbove = (dx * dx + (dy + 1) * (dy + 1) * 1.35D + dz * dz);
                            boolean isTopSkin = dAbove > rad * rad;
                            BlockState st = isTopSkin
                                    ? (random.nextInt(3) == 0 ? moss : (random.nextInt(4) == 0 ? calcite : overgrownCalcite))
                                    : (random.nextBoolean() ? springStone : calcite);
                            level.setBlock(p, st, 2);
                            if (dx == 0 && dz == 0 && p.getY() > topCenterY) {
                                topCenterY = p.getY();
                            }
                        }
                    }
                }
            }
            if (topCenterY != Integer.MIN_VALUE && random.nextBoolean()) {
                BlockPos lilyPos = new BlockPos(center.getX(), topCenterY + 1, center.getZ());
                Biome43FeatureHelper.setFloraIfValid(level, lilyPos, lily);
            }
        }
        return true;
    }
}
