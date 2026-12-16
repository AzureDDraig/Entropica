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
 * Feature #4: Watertight Terraced Vitae Spring-Stone &amp; Aureate Calcite Pool
 * filled strictly with regular {@code Blocks.WATER} ({@code 0} unique fluids, {@code 0} bricks).
 */
public class TerracedSpringPoolFeature extends Feature<NoneFeatureConfiguration> {

    public TerracedSpringPoolFeature(Codec<NoneFeatureConfiguration> codec) {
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
        BlockPos rimBase = ground.below();
        int rx = 3 + random.nextInt(2);
        int rz = 3 + random.nextInt(2);

        // Verify terrain rim is level enough so water stays 100% watertight inside the stone lip!
        for (int dx = -rx - 1; dx <= rx + 1; dx++) {
            for (int dz = -rz - 1; dz <= rz + 1; dz++) {
                double n = (dx * dx) / (double) ((rx + 1) * (rx + 1)) + (dz * dz) / (double) ((rz + 1) * (rz + 1));
                if (n <= 1.05D && !Biome43FeatureHelper.isMeadowGround(level.getBlockState(rimBase.offset(dx, 0, dz)))) {
                    return false;
                }
            }
        }

        BlockState springStone = Biome43FeatureHelper.resolve("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
        BlockState calcite = Biome43FeatureHelper.resolve("aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState vitaeMoss = Biome43FeatureHelper.resolve("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState gildedTurf = Biome43FeatureHelper.resolve("gilded_vitae_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState lily = Biome43FeatureHelper.resolve("sun_chalice_lily", Blocks.DANDELION).defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -rx - 1; dx <= rx + 1; dx++) {
            for (int dz = -rz - 1; dz <= rz + 1; dz++) {
                double n = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                BlockPos pRim = rimBase.offset(dx, 0, dz);
                if (n <= 0.58D) {
                    level.setBlock(pRim.below(), (dx * 17 + dz * 31) % 3 == 0 ? calcite : springStone, 2);
                    level.setBlock(pRim, water, 2);
                    level.setBlock(pRim.above(), air, 2);
                } else if (n <= 1.15D) {
                    BlockState lip = (dx * 13 + dz * 29) % 4 == 0 ? calcite : ((dx * 7 + dz * 19) % 5 == 0 ? vitaeMoss : springStone);
                    level.setBlock(pRim.below(), springStone, 2);
                    level.setBlock(pRim, lip, 2);
                    level.setBlock(pRim.above(), air, 2);
                    if (random.nextInt(5) == 0 && (lip.is(vitaeMoss.getBlock()) || lip.is(calcite.getBlock()))) {
                        Biome43FeatureHelper.setFloraIfValid(level, pRim.above(), lily);
                    }
                } else if (n <= 1.45D && random.nextBoolean()) {
                    level.setBlock(pRim, gildedTurf, 2);
                }
            }
        }
        return true;
    }
}
