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
 * Tree #5 Beyond Pines (Option B — Stately Forest Eclipse Ebony, 1x1 Growth, strictly 1x1x1 full cubes):
 * Grows a 12–15 block tall 1x1 velvet-obsidian ebony trunk with a full-cube upper branch collar
 * supporting a dense, sculpted oval hardwood crown of deep mulberry-plum {@code eclipse_ebony_leaves}.
 */
public class StatelyForestEclipseEbonyFeature extends Feature<NoneFeatureConfiguration> {

    public StatelyForestEclipseEbonyFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int height = 12 + random.nextInt(4); // 12..15
        if (groundY + height + 3 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState logY = ModBlocks.ECLIPSE_EBONY_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.ECLIPSE_EBONY_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.ECLIPSE_EBONY_LEAVES.get().defaultBlockState();

        // 1. Clean 1x1 Velvet-Obsidian Trunk + Upper Full-Cube Shoulder Collar (exact Option B silhouette!)
        int crownStart = Math.max(5, (int) Math.round(height * 0.40D));
        for (int dy = -1; dy <= height - 2; dy++) {
            setBlockSafe(level, center, cursor, tx, groundY + dy, tz, logY);
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            setBlockSafe(level, center, cursor, tx + dir.getStepX(), groundY + crownStart - 1, tz + dir.getStepZ(), woodY);
            setBlockSafe(level, center, cursor, tx + dir.getStepX(), groundY + crownStart, tz + dir.getStepZ(), woodY);
        }

        // 2. Dense Oval Hardwood Crown (radius tapers symmetrically around middle)
        int crownSpan = (height + 1) - crownStart;
        for (int dy = crownStart; dy <= height + 1; dy++) {
            double u = (dy - crownStart) / (double) Math.max(1, crownSpan);
            double profile = Math.sin(Math.PI * (0.14D + 0.76D * u));
            double rad = Math.max(1.1D, 3.1D * profile);
            double radSq = rad * rad;

            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx * dx + dz * dz <= radSq) {
                        setLeafSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, leaves);
                    }
                }
            }
        }

        return true;
    }

    static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.ECLIPSE_EBONY_SAPLING.isBound() && state.is(ModBlocks.ECLIPSE_EBONY_SAPLING.get()));
    }

    static void setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                             int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, 2);
        }
    }

    static void setLeafSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                            int x, int y, int z, BlockState leaves) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            if (isReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, leaves, 2);
            }
        }
    }
}
