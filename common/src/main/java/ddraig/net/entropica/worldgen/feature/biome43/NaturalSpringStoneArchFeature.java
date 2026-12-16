package ddraig.net.entropica.worldgen.feature.biome43;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Feature #8: Natural Sunlit Vitae Spring-Stone &amp; Aureate Calcite Ribbon Arch crowned with Gilded Spring-Turf.
 */
public class NaturalSpringStoneArchFeature extends Feature<NoneFeatureConfiguration> {

    public NaturalSpringStoneArchFeature(Codec<NoneFeatureConfiguration> codec) {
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

        boolean alongX = random.nextBoolean();
        int halfSpan = 4 + random.nextInt(2);
        int archHeight = 4 + random.nextInt(2);

        BlockPos footA = alongX ? ground.offset(-halfSpan, 0, 0) : ground.offset(0, 0, -halfSpan);
        BlockPos footB = alongX ? ground.offset(halfSpan, 0, 0) : ground.offset(0, 0, halfSpan);
        if (Biome43FeatureHelper.findDryGround(level, footA, 3) == null
                || Biome43FeatureHelper.findDryGround(level, footB, 3) == null) {
            return false;
        }

        BlockState springStone = Biome43FeatureHelper.resolve("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
        BlockState calcite = Biome43FeatureHelper.resolve("aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState gildedTurf = Biome43FeatureHelper.resolve("gilded_vitae_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState lily = Biome43FeatureHelper.resolve("sun_chalice_lily", Blocks.DANDELION).defaultBlockState();

        int steps = halfSpan * 4;
        for (int i = 0; i <= steps; i++) {
            float u = (i / (float) steps) * 2.0F - 1.0F; // -1..1
            int spanOff = Math.round(u * halfSpan);
            int yOff = Math.round((1.0F - u * u) * archHeight) - 1;
            for (int w = -1; w <= 1; w++) {
                if (Math.abs(w) == 1 && Math.abs(u) < 0.55F && random.nextBoolean()) {
                    continue;
                }
                BlockPos p = alongX ? ground.offset(spanOff, yOff, w) : ground.offset(w, yOff, spanOff);
                level.setBlock(p, (Math.abs(u) < 0.35F || random.nextInt(3) == 0) ? calcite : springStone, 2);
                if (Math.abs(u) < 0.45F && w == 0) {
                    level.setBlock(p.above(), gildedTurf, 2);
                    if (i == steps / 2) {
                        Biome43FeatureHelper.setFloraIfValid(level, p.above(2), lily);
                    }
                }
            }
        }
        return true;
    }
}
