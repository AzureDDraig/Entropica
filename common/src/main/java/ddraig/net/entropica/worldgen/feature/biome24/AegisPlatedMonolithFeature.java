package ddraig.net.entropica.worldgen.feature.biome24;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #24 Feature 3: {@code lightning_peak_aegis_plated_monolith}
 * Angular {@code Aegis-Plated Stone}, {@code Aegis Quartz Block}, and {@code Andesite}
 * summit monolith studded with directional {@code Aegis Quartz Clusters}.
 */
public class AegisPlatedMonolithFeature extends Feature<NoneFeatureConfiguration> {

    public AegisPlatedMonolithFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 12) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 4);
        if (gy == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        int height = 5 + random.nextInt(4); // 5..8
        BlockState aegisStone = Biome24FeatureHelper.aegisPlatedStone();
        BlockState aegisQuartz = Biome24FeatureHelper.aegisQuartzBlock();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();

        for (int dy = -1; dy <= height; dy++) {
            int y = gy + dy;
            int span = (dy <= 1) ? 1 : 0;
            for (int dx = -span; dx <= span; dx++) {
                for (int dz = -span; dz <= span; dz++) {
                    if (span == 1 && Math.abs(dx) == 1 && Math.abs(dz) == 1 && dy >= 1) {
                        continue;
                    }
                    if (dy == -1) {
                        Biome24FeatureHelper.fillNaturalFoundationDown(
                                level, centerChunk, cursor, cx + dx, y, cz + dz, andesite, stone, 4);
                    }
                    BlockState block = (dx == 0 && dz == 0 && dy >= 2 && dy <= height - 1 && random.nextBoolean())
                            ? aegisQuartz
                            : (random.nextFloat() < 0.70F ? aegisStone : andesite);
                    Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, y, cz + dz, block);
                }
            }

            if (dy >= 2 && dy <= height - 1) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    if (random.nextFloat() < 0.35F) {
                        int tx = cx + dir.getStepX();
                        int tz = cz + dir.getStepZ();
                        if (Biome24FeatureHelper.canWrite(level, centerChunk, tx, y, tz)) {
                            cursor.set(tx, y, tz);
                            if (Biome24FeatureHelper.isAirOrReplaceablePeakCover(level.getBlockState(cursor))) {
                                Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, tx, y, tz,
                                        Biome24FeatureHelper.aegisQuartzCluster(dir));
                            }
                        }
                    }
                }
            }
        }

        Biome24FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, cx, gy + height + 1, cz,
                Biome24FeatureHelper.aegisQuartzCluster(Direction.UP));
        return true;
    }
}
