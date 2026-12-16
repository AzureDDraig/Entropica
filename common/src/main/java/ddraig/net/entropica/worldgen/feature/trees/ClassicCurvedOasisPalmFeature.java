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
 * Tree #8 Beyond Pines (Option A — Classic Curved Oasis Palm, 1x1 Primary Growth, strictly 1x1x1 full cubes):
 * Grows a slender 12–15 block ringed sandy-tan palm trunk curving gracefully in face-connected cubes
 * up to a crisp 8-ray star of arching & drooping sunlit oasis fan-palm fronds.
 */
public class ClassicCurvedOasisPalmFeature extends Feature<NoneFeatureConfiguration> {

    public ClassicCurvedOasisPalmFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.OASIS_PALM_LOG.isBound()
                || !ModBlocks.OASIS_PALM_WOOD.isBound()
                || !ModBlocks.OASIS_PALM_LEAVES.isBound()) {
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
            int pad = 7;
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
        if (groundY + height + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        Direction leanDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int lx = leanDir.getStepX();
        int lz = leanDir.getStepZ();

        BlockState logY = ModBlocks.OASIS_PALM_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState wood = ModBlocks.OASIS_PALM_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.OASIS_PALM_LEAVES.get().defaultBlockState();

        // Basal root brace cubes
        setBlockSafe(level, center, cursor, tx - lx, groundY + 1, tz - lz, wood);
        setBlockSafe(level, center, cursor, tx - lx, groundY, tz - lz, wood);

        int s1 = Math.max(4, height / 3);
        int s2 = Math.max(s1 + 3, (height * 2) / 3);
        int s3 = height - 2;

        int cx = tx;
        int cz = tz;
        for (int dy = -1; dy <= height; dy++) {
            if (dy == s1 || dy == s2 || dy == s3) {
                setBlockSafe(level, center, cursor, cx, groundY + dy, cz, wood);
                cx += lx;
                cz += lz;
            }
            setBlockSafe(level, center, cursor, cx, groundY + dy, cz, (dy >= height - 1) ? wood : logY);
        }

        place8WayStarCrown(level, center, cursor, cx, groundY + height, cz, 5, 4, leaves);
        return true;
    }

    static void place8WayStarCrown(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                   int cx, int cy, int cz, int cardLen, int diagLen, BlockState leaves) {
        setLeafSafe(level, center, cursor, cx, cy + 1, cz, leaves);
        int[][] cardinals = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : cardinals) {
            int dx = d[0], dz = d[1];
            int[][] steps = (cardLen >= 5)
                    ? new int[][]{{dx, 1, dz}, {dx, 0, dz}, {dx, 0, dz}, {dx, -1, dz}, {dx, -1, dz}}
                    : new int[][]{{dx, 1, dz}, {dx, 0, dz}, {dx, 0, dz}, {dx, -1, dz}};
            placeSleekFrond(level, center, cursor, cx, cy, cz, steps, leaves);
        }

        int[][] diags = {{1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
        for (int[] d : diags) {
            int dx = d[0], dz = d[1];
            int[][] steps = (diagLen >= 4)
                    ? new int[][]{{dx, 1, dz}, {dx, 0, 0}, {0, -1, dz}, {dx, -1, dz}}
                    : new int[][]{{dx, 1, dz}, {dx, 0, 0}, {0, -1, dz}};
            placeSleekFrond(level, center, cursor, cx, cy, cz, steps, leaves);
        }
    }

    static void placeSleekFrond(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                int cx, int cy, int cz, int[][] steps, BlockState leaves) {
        int x = cx, y = cy, z = cz;
        setLeafSafe(level, center, cursor, x, y, z, leaves);
        for (int[] s : steps) {
            if (s[0] != 0) {
                x += s[0];
                setLeafSafe(level, center, cursor, x, y, z, leaves);
            }
            if (s[2] != 0) {
                z += s[2];
                setLeafSafe(level, center, cursor, x, y, z, leaves);
            }
            if (s[1] != 0) {
                y += s[1];
                setLeafSafe(level, center, cursor, x, y, z, leaves);
            }
        }
    }

    static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.OASIS_PALM_SAPLING.isBound() && state.is(ModBlocks.OASIS_PALM_SAPLING.get()));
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
