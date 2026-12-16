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
 * Tree #7 Beyond Pines (Option C — Lagoon Arching Walk-Through Banyan, 1x1 & 2x2 Mega Growth, strictly 1x1x1 full cubes):
 * Grows 4 corner stilt-root pillars rising in clean face-connected 6-sided-bark full-cube arches
 * into an elevated central banyan heart-trunk (leaving an open walk-through / boat-through lagoon tunnel below!)
 * crowned by a wide jade-emerald Ficus banyan canopy.
 */
public class LagoonArchingBanyanFeature extends Feature<NoneFeatureConfiguration> {
    private final boolean mega;

    public LagoonArchingBanyanFeature(Codec<NoneFeatureConfiguration> codec, boolean mega) {
        super(codec);
        this.mega = mega;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.LAGOON_BANYAN_LOG.isBound()
                || !ModBlocks.LAGOON_BANYAN_WOOD.isBound()
                || !ModBlocks.LAGOON_BANYAN_LEAVES.isBound()) {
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
            int pad = this.mega ? 8 : 6;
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
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, this.mega ? 2 : 1, true)) {
            return false;
        }

        int height = this.mega ? (13 + random.nextInt(4)) : (10 + random.nextInt(3)); // 10..12 (1x1) or 13..16 (2x2)
        if (groundY + height + 5 >= level.getMaxY() - 1) {
            return false;
        }

        int trunkSpan = this.mega ? 2 : 1;
        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        // Clear sapling blocks at origin so the walk-through arch underneath opens cleanly!
        for (int dx = 0; dx < trunkSpan; dx++) {
            for (int dz = 0; dz < trunkSpan; dz++) {
                cursor.set(tx + dx, groundY + 1, tz + dz);
                if (ModBlocks.LAGOON_BANYAN_SAPLING.isBound() && level.getBlockState(cursor).is(ModBlocks.LAGOON_BANYAN_SAPLING.get())) {
                    level.removeBlock(cursor, false);
                }
            }
        }

        BlockState logY = ModBlocks.LAGOON_BANYAN_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState wood = ModBlocks.LAGOON_BANYAN_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.LAGOON_BANYAN_LEAVES.get().defaultBlockState();

        // 1. Four Corner Full-Cube Stilt-Root Arches (exact Option C pure-cube geometry!)
        int legOut = this.mega ? 3 : 2;
        int legStraightTop = this.mega ? 3 : 2;
        int[][] corners = this.mega
                ? new int[][]{{-legOut, -legOut, 0, 0}, {1 + legOut, -legOut, 1, 0}, {-legOut, 1 + legOut, 0, 1}, {1 + legOut, 1 + legOut, 1, 1}}
                : new int[][]{{-legOut, -legOut, 0, 0}, {legOut, -legOut, 0, 0}, {-legOut, legOut, 0, 0}, {legOut, legOut, 0, 0}};

        int archJoinY = groundY + legStraightTop;
        for (int[] c : corners) {
            int lx = tx + c[0];
            int lz = tz + c[1];
            int goalX = tx + c[2];
            int goalZ = tz + c[3];

            // Anchor leg down into lagoon bed / slope (-3..legStraightTop) + full-cube foot pads
            for (int dy = -3; dy <= legStraightTop; dy++) {
                if (dy >= 1 || isReplaceableOrWater(level, lx, groundY + dy, lz, cursor)) {
                    setBlockSafe(level, center, cursor, lx, groundY + dy, lz, wood);
                }
            }
            int sx = c[0] > 0 ? 1 : -1;
            int sz = c[1] > 0 ? 1 : -1;
            setFootSafe(level, center, cursor, lx + sx, groundY + 1, lz, wood);
            setFootSafe(level, center, cursor, lx, groundY + 1, lz + sz, wood);

            // Step inward with 100% face-connected 6-sided-bark cubes
            int cx = lx;
            int cz = lz;
            int cy = groundY + legStraightTop;
            while (cx != goalX || cz != goalZ) {
                if (Math.abs(goalX - cx) >= Math.abs(goalZ - cz) && cx != goalX) {
                    cx += (goalX > cx) ? 1 : -1;
                } else if (cz != goalZ) {
                    cz += (goalZ > cz) ? 1 : -1;
                }
                setBlockSafe(level, center, cursor, cx, cy, cz, wood);
                cy++;
                setBlockSafe(level, center, cursor, cx, cy, cz, wood);
            }
            archJoinY = Math.max(archJoinY, cy);
        }

        // 2. Elevated Central Banyan Heart-Trunk + Spreading Full-Cube Bough Cross
        int canopyBaseY = groundY + height - 2;
        for (int y = archJoinY - 1; y <= canopyBaseY + 1; y++) {
            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    setBlockSafe(level, center, cursor, tx + dx, y, tz + dz, (y == archJoinY - 1) ? wood : logY);
                }
            }
        }

        int boughSteps = this.mega ? 3 : 2;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int bx0 = tx + (this.mega && dir.getStepX() > 0 ? 1 : 0);
            int bz0 = tz + (this.mega && dir.getStepZ() > 0 ? 1 : 0);
            for (int step = 1; step <= boughSteps; step++) {
                int by = canopyBaseY - 1 + (step >= 2 ? 1 : 0);
                setBlockSafe(level, center, cursor, bx0 + dir.getStepX() * step, by, bz0 + dir.getStepZ() * step, wood);
                if (step == 2) {
                    setBlockSafe(level, center, cursor, bx0 + dir.getStepX() * step, canopyBaseY - 1, bz0 + dir.getStepZ() * step, wood);
                }
            }
        }

        // 3. Broad Flat-Domed Jade-Canopy Crown
        double[] radii = this.mega
                ? new double[]{5.8D, 6.4D, 5.6D, 4.3D, 2.7D}
                : new double[]{4.2D, 4.8D, 4.1D, 3.0D, 1.8D};
        double midOff = this.mega ? 0.5D : 0.0D;
        int scan = this.mega ? 7 : 5;

        for (int layer = 0; layer < radii.length; layer++) {
            double r2 = radii[layer] * radii[layer];
            for (int dx = -scan; dx <= scan + 1; dx++) {
                for (int dz = -scan; dz <= scan + 1; dz++) {
                    double rx = dx - midOff;
                    double rz = dz - midOff;
                    double ang = Math.atan2(rz, rx);
                    if (rx * rx + rz * rz <= r2 * (1.0D + 0.06D * Math.cos(4.0D * ang))) {
                        setLeafSafe(level, center, cursor, tx + dx, canopyBaseY + layer, tz + dz, leaves);
                    }
                }
            }
        }

        return true;
    }

    private static boolean isReplaceableOrWater(WorldGenLevel level, int x, int y, int z, BlockPos.MutableBlockPos cursor) {
        cursor.set(x, y, z);
        BlockState st = level.getBlockState(cursor);
        return isReplaceable(st) || !st.getFluidState().isEmpty();
    }

    private static void setFootSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                    int x, int y, int z, BlockState wood) {
        for (int dy = 0; dy >= -2; dy--) {
            if (isReplaceableOrWater(level, x, y + dy, z, cursor)) {
                setBlockSafe(level, center, cursor, x, y + dy, z, wood);
            }
        }
    }

    private static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.LAGOON_BANYAN_SAPLING.isBound() && state.is(ModBlocks.LAGOON_BANYAN_SAPLING.get()));
    }

    private static void setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                     int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, 2);
        }
    }

    private static void setLeafSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                    int x, int y, int z, BlockState leaves) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            if (isReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, leaves, 2);
            }
        }
    }
}
