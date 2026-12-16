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
 * Mushroom #2 (Option A — Deep Bell-Lantern Abyssal Lantern-Cap, 1x1 Growth):
 * Grows a 12–16 block tall fluted obsidian-chitin stalk anchored by buttressed hyphae roots,
 * crowned by a deep, rounded bell-shaped twilight slate-violet cap with phosphor sea-green
 * lantern-gill blocks hanging visibly beneath the bell rim.
 */
public class DeepBellAbyssalLanternCapFeature extends Feature<NoneFeatureConfiguration> {

    public DeepBellAbyssalLanternCapFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.ABYSSAL_LANTERN_CAP_STEM.isBound()
                || !ModBlocks.ABYSSAL_LANTERN_CAP_HYPHAE.isBound()
                || !ModBlocks.ABYSSAL_LANTERN_CAP_BLOCK.isBound()
                || !ModBlocks.ABYSSAL_LANTERN_CAP_PORE_BLOCK.isBound()
                || !ModBlocks.ABYSSAL_LANTERN_CAP_GILL_BLOCK.isBound()) {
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
            int pad = 5;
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
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, 1, true)) {
            return false;
        }

        int height = 12 + random.nextInt(5); // 12..16
        if (groundY + height + 5 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState stemY = ModBlocks.ABYSSAL_LANTERN_CAP_STEM.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState hyphaeY = ModBlocks.ABYSSAL_LANTERN_CAP_HYPHAE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState cap = ModBlocks.ABYSSAL_LANTERN_CAP_BLOCK.get().defaultBlockState();
        BlockState pore = ModBlocks.ABYSSAL_LANTERN_CAP_PORE_BLOCK.get().defaultBlockState();
        BlockState gill = ModBlocks.ABYSSAL_LANTERN_CAP_GILL_BLOCK.get().defaultBlockState();

        // 1. Fluted Obsidian-Chitin Stalk & Cardinal Root Buttresses
        for (int dy = -1; dy <= height; dy++) {
            setBlockSafe(level, center, cursor, tx, groundY + dy, tz, stemY);
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rx = tx + dir.getStepX();
            int rz = tz + dir.getStepZ();
            setBlockSafe(level, center, cursor, rx, groundY, rz, hyphaeY);
            setBlockSafe(level, center, cursor, rx, groundY + 1, rz, hyphaeY);
            if (random.nextBoolean()) {
                setBlockSafe(level, center, cursor, rx, groundY + 2, rz, hyphaeY);
            }
        }

        // 2. Deep Rounded Bell-Lantern Cap (exact Option A silhouette!)
        int bellRimY = groundY + height - 2;

        // Hanging Phosphor Lantern-Gill Drops peeking below the bell rim (bellRimY - 1)
        int[][] hangingGillOffsets = {
                {-2, 0}, {2, 0}, {0, -2}, {0, 2},
                {-2, -2}, {2, -2}, {-2, 2}, {2, 2},
                {-1, 0}, {1, 0}, {0, -1}, {0, 1}
        };
        for (int[] off : hangingGillOffsets) {
            setSoftSafe(level, center, cursor, tx + off[0], bellRimY - 1, tz + off[1], gill);
        }

        // Lower Bell Skirt (bellRimY): hollow 7x7 rounded square skirt of cap blocks w/ glowing gill interior
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                int absX = Math.abs(dx);
                int absZ = Math.abs(dz);
                if (absX == 3 && absZ == 3) {
                    continue;
                }
                boolean outerRing = absX == 3 || absZ == 3 || (absX == 2 && absZ == 2);
                setSoftSafe(level, center, cursor, tx + dx, bellRimY, tz + dz, outerRing ? cap : gill);
            }
        }

        // Mid-Bell Body (bellRimY + 1 and bellRimY + 2): 5x5 rounded bell wall around jelly pore core
        for (int layer = 1; layer <= 2; layer++) {
            int y = bellRimY + layer;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    int absX = Math.abs(dx);
                    int absZ = Math.abs(dz);
                    if (layer == 2 && absX == 2 && absZ == 2) {
                        continue;
                    }
                    boolean outer = absX == 2 || absZ == 2;
                    setSoftSafe(level, center, cursor, tx + dx, y, tz + dz, outer ? cap : pore);
                }
            }
        }

        // Upper Bell Shoulder (bellRimY + 3): 3x3 + cardinal shoulders
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 2) {
                    setSoftSafe(level, center, cursor, tx + dx, bellRimY + 3, tz + dz, cap);
                }
            }
        }

        // Rounded Bell Crown (bellRimY + 4): 3x3 cross/square cap
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                    continue;
                }
                setSoftSafe(level, center, cursor, tx + dx, bellRimY + 4, tz + dz, cap);
            }
        }

        return true;
    }

    static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.ABYSSAL_LANTERN_CAP_MUSHROOM.isBound() && state.is(ModBlocks.ABYSSAL_LANTERN_CAP_MUSHROOM.get()));
    }

    static void setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                             int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, 2);
        }
    }

    static void setSoftSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                            int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            if (isReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, state, 2);
            }
        }
    }
}
