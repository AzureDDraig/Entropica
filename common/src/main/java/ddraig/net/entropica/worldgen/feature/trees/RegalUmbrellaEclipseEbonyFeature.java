package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Tree #5 Beyond Pines (Option A — Regal Umbrella Eclipse Ebony, 2x2 Mega Growth):
 * Grows a 13–17 block majestic Diospyros ebony on a thick 2x2 velvet-obsidian trunk
 * with full-cube cross-buttress roots and upper bough braces flaring into a wide,
 * stepped umbrella dome of deep mulberry-plum {@code eclipse_ebony_leaves}.
 */
public class RegalUmbrellaEclipseEbonyFeature extends Feature<NoneFeatureConfiguration> {

    public RegalUmbrellaEclipseEbonyFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.ECLIPSE_EBONY_LOG.isBound()
                || !ModBlocks.ECLIPSE_EBONY_WOOD.isBound()
                || !ModBlocks.ECLIPSE_EBONY_LEAVES.isBound()) {
            return false;
        }

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        ChunkPos center = new ChunkPos(origin);
        boolean isSaplingGrowth = level instanceof ServerLevel;

        int tx = origin.getX();
        int tz = origin.getZ();

        if (!isSaplingGrowth) {
            int pad = 8;
            if (tx < center.getMinBlockX() - (16 - pad) || tx > center.getMaxBlockX() + (15 - pad)
                    || tz < center.getMinBlockZ() - (16 - pad) || tz > center.getMaxBlockZ() + (15 - pad)) {
                return false;
            }
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int groundY = isSaplingGrowth
                ? origin.getY() - 1
                : PonderosaSpireAmberPineFeature.findSoilGroundY(level, center, cursor, tx, origin.getY(), tz);
        if (groundY == Integer.MIN_VALUE
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, 2, true)) {
            return false;
        }

        int height = 13 + random.nextInt(5); // 13..17
        if (groundY + height + 5 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!StatelyForestEclipseEbonyFeature.isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState logY = ModBlocks.ECLIPSE_EBONY_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.ECLIPSE_EBONY_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.ECLIPSE_EBONY_LEAVES.get().defaultBlockState();

        // 1. Thick 2x2 Velvet-Obsidian Trunk + Stepped Full-Cube Cross-Buttress Roots (exact Option A silhouette!)
        int canopyBaseY = groundY + height - 2;
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int y = groundY - 2; y <= canopyBaseY + 1; y++) {
                    StatelyForestEclipseEbonyFeature.setBlockSafe(level, center, cursor, tx + dx, y, tz + dz, logY);
                }
            }
        }

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sx = tx + (dir.getStepX() > 0 ? 1 : 0);
            int sz = tz + (dir.getStepZ() > 0 ? 1 : 0);
            // Stepped full-cube basal buttress roots
            for (int dy = -1; dy <= 2; dy++) {
                StatelyForestEclipseEbonyFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX(), groundY + dy, sz + dir.getStepZ(), woodY);
            }
            StatelyForestEclipseEbonyFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX() * 2, groundY + 1, sz + dir.getStepZ() * 2, woodY);
            StatelyForestEclipseEbonyFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX() * 2, groundY, sz + dir.getStepZ() * 2, woodY);

            // Upper full-cube bough braces supporting the wide umbrella rim
            for (int step = 1; step <= 3; step++) {
                int by = canopyBaseY - 2 + (step >= 2 ? 1 : 0);
                StatelyForestEclipseEbonyFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX() * step, by, sz + dir.getStepZ() * step, woodY);
                if (step == 2) {
                    StatelyForestEclipseEbonyFeature.setBlockSafe(level, center, cursor, sx + dir.getStepX(), canopyBaseY - 1, sz + dir.getStepZ(), woodY);
                }
            }
        }

        // 2. Wide Stepped Umbrella Dome Canopy (layers canopyBaseY .. canopyBaseY + 4)
        double[] radiiSq = {28.5D, 25.0D, 18.5D, 11.5D, 5.5D};
        for (int layer = 0; layer < radiiSq.length; layer++) {
            double rSq = radiiSq[layer];
            for (int dx = -5; dx <= 6; dx++) {
                for (int dz = -5; dz <= 6; dz++) {
                    double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                    if (distSq <= rSq) {
                        StatelyForestEclipseEbonyFeature.setLeafSafe(level, center, cursor, tx + dx, canopyBaseY + layer, tz + dz, leaves);
                    }
                }
            }
        }

        return true;
    }
}
