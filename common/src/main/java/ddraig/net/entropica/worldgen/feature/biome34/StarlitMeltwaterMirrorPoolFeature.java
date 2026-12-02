package ddraig.net.entropica.worldgen.feature.biome34;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #34 Feature #6: Starlit Meltwater Mirror-Pool ({@code astral_valleys_meltwater_mirror_pool}).
 * Pure-cube spring pool rimmed in raw Astral Marble & Star-Sparkle Grass with Stardust Bells.
 */
public class StarlitMeltwaterMirrorPoolFeature extends Feature<NoneFeatureConfiguration> {

    public StarlitMeltwaterMirrorPoolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int poolY = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), 4, 6);
        if (poolY == Integer.MIN_VALUE || poolY <= level.getMinY() + 5) {
            return false;
        }

        // Verify rim stays solid so water never spills down a cliff
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (dx * dx + dz * dz <= 16) {
                    int sy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX() + dx, poolY, origin.getZ() + dz, 2, 2);
                    if (sy == Integer.MIN_VALUE || Math.abs(sy - poolY) > 1) {
                        return false;
                    }
                }
            }
        }

        BlockState marble = AstralValleysFeatureHelper.astralMarble();
        BlockState loam = AstralValleysFeatureHelper.starlitTaigaLoam();
        BlockState grass = AstralValleysFeatureHelper.starSparkleGrass();
        BlockState water = Blocks.WATER.defaultBlockState();

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int distSq = dx * dx + dz * dz;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                if (distSq <= 7) {
                    AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, x, poolY - 1, z, marble);
                    AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, x, poolY, z, water);
                    AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, x, poolY + 1, z, Blocks.AIR.defaultBlockState());
                } else if (distSq <= 16) {
                    BlockState rim = (random.nextInt(3) == 0) ? marble : grass;
                    AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, x, poolY, z, loam, rim, 3);
                    AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, x, poolY + 1, z, Blocks.AIR.defaultBlockState());
                    if (rim == grass && random.nextInt(3) == 0) {
                        if (random.nextBoolean()) {
                            AstralValleysFeatureHelper.tryPlaceTallFlora(level, center, cursor, x, poolY + 1, z, "stardust_bell");
                        } else {
                            AstralValleysFeatureHelper.tryPlaceFlora(level, center, cursor, x, poolY + 1, z, "astral_lupine");
                        }
                    }
                }
            }
        }
        return true;
    }
}
