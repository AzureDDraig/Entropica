package ddraig.net.entropica.worldgen.feature.biome20;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #20 Feature #2 (Official {@code 3.20} Spec): {@code Geometric Quartz & Aegis Monolith Outcrop}
 * ({@code 7-15} blocks tall).
 *
 * <p>Implements <i>"Geometric quartz blocks rise from the rubble"</i>: clustered hexagonal and stepped
 * columns of {@code Quartz Pillar}, {@code Smooth Quartz}, {@code Quartz Block}, {@code Calcite}, and
 * glowing {@code entropica:aegis_quartz_block} + {@code entropica:aegis_quartz_cluster} rooted deeply
 * into local slope strata (zero floating overhang bases) inside a {@code Quartz Rubble} &amp;
 * {@code Coarse Gravel} collar.</p>
 */
public class GeometricQuartzMonolithFeature extends Feature<NoneFeatureConfiguration> {

    public GeometricQuartzMonolithFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGroundY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 5, 6);
        if (centerGroundY == Integer.MIN_VALUE) {
            return false;
        }

        int mainH = 7 + random.nextInt(8); // 7..14 blocks tall
        BlockState quartzPillar = Biome20FeatureHelper.quartzPillar(Direction.Axis.Y);
        BlockState smoothQuartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState quartzBlock = Blocks.QUARTZ_BLOCK.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState aegisQuartz = Biome20FeatureHelper.aegisQuartzBlock();
        BlockState aegisClusterUp = Biome20FeatureHelper.aegisQuartzCluster(Direction.UP);
        BlockState quartzRubble = Biome20FeatureHelper.quartzRubble();
        BlockState coarseGravel = Biome20FeatureHelper.coarseGravel();
        BlockState screeSlab = Biome20FeatureHelper.looseScreeSlab(SlabType.BOTTOM);

        // 1. Grounded Quartz Rubble & Coarse Gravel talus collar around monolith base
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r > 3.4D) {
                    continue;
                }
                int gx = cx + dx;
                int gz = cz + dz;
                int gy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, gx, centerGroundY, gz, 5, 6);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }
                BlockState collar = (r <= 2.2D || ((dx + dz) & 1) == 0) ? quartzRubble : coarseGravel;
                Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, gx, gy, gz, collar);
                if (r >= 2.0D && r <= 3.2D && ((dx * 2 + dz) & 1) == 0) {
                    cursor.set(gx, gy + 1, gz);
                    if (Biome20FeatureHelper.canWrite(level, centerChunk, gx, gy + 1, gz)
                            && level.getBlockState(cursor).isAir()) {
                        Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, gx, gy + 1, gz, screeSlab);
                    }
                }
            }
        }

        // 2. Stepped geometric hexagonal/cross prism columns (every column rooted 3 blocks into local ground!)
        int[][] offsets = {
                { 0,  0, mainH},
                { 1,  0, mainH - 2},
                {-1,  0, mainH - 2},
                { 0,  1, mainH - 2},
                { 0, -1, mainH - 2},
                {-1, -1, Math.max(4, (int) (mainH * 0.68))},
                {-2, -1, Math.max(3, (int) (mainH * 0.52))},
                {-1, -2, Math.max(3, (int) (mainH * 0.50))},
                { 1,  1, Math.max(4, (int) (mainH * 0.62))},
                { 2,  1, Math.max(3, (int) (mainH * 0.46))},
                { 1,  2, Math.max(3, (int) (mainH * 0.44))},
                {-2,  1, Math.max(2, (int) (mainH * 0.36))},
                { 2, -1, Math.max(2, (int) (mainH * 0.36))}
        };

        for (int[] col : offsets) {
            int dx = col[0];
            int dz = col[1];
            int colH = col[2];
            int wx = cx + dx;
            int wz = cz + dz;
            int localGy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerGroundY, wz, 6, 8);
            int startY = (localGy == Integer.MIN_VALUE) ? (centerGroundY - 3) : Math.min(localGy - 2, centerGroundY - 2);
            int topY = centerGroundY + colH;

            Biome20FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, startY - 1, wz, calcite, quartzBlock, 6);
            for (int y = startY; y <= topY; y++) {
                BlockState blk;
                if (y == topY) {
                    blk = (((dx + dz) & 1) == 0) ? aegisQuartz : smoothQuartz;
                } else if (Math.floorMod(y + dx, 4) == 0) {
                    blk = aegisQuartz;
                } else if (Math.floorMod(y, 3) == 0) {
                    blk = (((dx + dz) % 3 == 0) ? calcite : quartzBlock);
                } else {
                    blk = quartzPillar;
                }
                Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, y, wz, blk);
            }
        }

        // 3. Crown primary & secondary prism tips with glowing Aegis Quartz Clusters!
        int[][] crownTips = {
                {0, 0, mainH + 1},
                {-1, -1, Math.max(4, (int) (mainH * 0.68)) + 1},
                {1, 1, Math.max(4, (int) (mainH * 0.62)) + 1}
        };
        for (int[] tip : crownTips) {
            int tx = cx + tip[0];
            int ty = centerGroundY + tip[2];
            int tz = cz + tip[1];
            cursor.set(tx, ty, tz);
            if (Biome20FeatureHelper.canWrite(level, centerChunk, tx, ty, tz) && level.getBlockState(cursor).isAir()) {
                Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, tx, ty, tz, aegisClusterUp);
            }
        }

        return true;
    }
}
