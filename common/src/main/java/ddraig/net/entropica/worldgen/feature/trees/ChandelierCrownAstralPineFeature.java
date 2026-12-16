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
 * Pine #4 (Option D — 1x1 Sapling &amp; Worldgen Feature):
 * Upswept Crown-Chandelier Pine ({@code 15-20} blocks tall) — tall straight exposed lower
 * {@code astral_pine_log} trunk topped in the upper half by upward-curving candelabra limbs
 * holding lush {@code astral_pine_leaves} tufts around a central star-spire leader.
 */
public class ChandelierCrownAstralPineFeature extends Feature<NoneFeatureConfiguration> {

    public ChandelierCrownAstralPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.ASTRAL_PINE_LOG.isBound()
                || !ModBlocks.ASTRAL_PINE_WOOD.isBound()
                || !ModBlocks.ASTRAL_PINE_LEAVES.isBound()) {
            return false;
        }

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        ChunkPos center = new ChunkPos(origin);
        boolean isSaplingGrowth = level instanceof ServerLevel;

        int tx = origin.getX();
        int tz = origin.getZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = isSaplingGrowth
                ? origin.getY() - 1
                : PonderosaSpireAmberPineFeature.findGroundY(level, center, cursor, tx, origin.getY(), tz);
        if (groundY == Integer.MIN_VALUE
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, 1, false)) {
            return false;
        }

        int height = 15 + random.nextInt(6); // 15..20 blocks tall
        if (groundY + height + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState logY = ModBlocks.ASTRAL_PINE_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.ASTRAL_PINE_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.ASTRAL_PINE_LEAVES.get().defaultBlockState();

        // 1. Tall clean central trunk anchored into soil (-1 .. height)
        for (int dy = -1; dy <= height; dy++) {
            setBlockSafe(level, center, cursor, tx, groundY + dy, tz, logY);
        }

        // 2. Lower & upper chandelier candelabra rings curving outward and sweeping straight upward!
        int lowerForkY = Math.max(7, (int) Math.round(height * 0.50D));
        int upperForkY = Math.min(height - 3, lowerForkY + 3);

        int[][] cardinals = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] dir : cardinals) {
            int dx = dir[0];
            int dz = dir[1];
            // Outer candelabra arms from lowerForkY: step out 1, step out 2 + up 1, step out 3 + up 2..4
            setBlockSafe(level, center, cursor, tx + dx, groundY + lowerForkY, tz + dz, woodY);
            setBlockSafe(level, center, cursor, tx + dx * 2, groundY + lowerForkY + 1, tz + dz * 2, woodY);
            int tipY = lowerForkY + 3 + random.nextInt(2);
            for (int y = lowerForkY + 2; y <= tipY; y++) {
                setBlockSafe(level, center, cursor, tx + dx * 3, groundY + y, tz + dz * 3, woodY);
            }
            placeTuft(level, center, cursor, tx + dx * 3, groundY + tipY, tz + dz * 3, leaves, 1);
        }

        // Diagonal upper candelabra arms from upperForkY
        int[][] diagonals = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        for (int[] diag : diagonals) {
            int dx = diag[0];
            int dz = diag[1];
            setBlockSafe(level, center, cursor, tx + dx, groundY + upperForkY, tz + dz, woodY);
            int tipY = height - 1;
            for (int y = upperForkY + 1; y <= tipY; y++) {
                setBlockSafe(level, center, cursor, tx + dx * 2, groundY + y, tz + dz * 2, woodY);
            }
            placeTuft(level, center, cursor, tx + dx * 2, groundY + tipY, tz + dz * 2, leaves, 1);
        }

        // 3. Central crown tuft & spire tip
        placeTuft(level, center, cursor, tx, groundY + height, tz, leaves, 2);
        setLeafSafe(level, center, cursor, tx, groundY + height + 2, tz, leaves);

        return true;
    }

    static void placeTuft(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                          int cx, int cy, int cz, BlockState leaves, int radius) {
        for (int dy = -1; dy <= 2; dy++) {
            double maxR = (dy == 2) ? 0.5D : ((dy == 1) ? radius * 0.85D : radius + 0.35D);
            int b = (int) Math.ceil(maxR);
            for (int dx = -b; dx <= b; dx++) {
                for (int dz = -b; dz <= b; dz++) {
                    if (Math.hypot(dx, dz) <= maxR) {
                        setLeafSafe(level, center, cursor, cx + dx, cy + dy, cz + dz, leaves);
                    }
                }
            }
        }
    }

    static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.ASTRAL_PINE_SAPLING.isBound() && state.is(ModBlocks.ASTRAL_PINE_SAPLING.get()));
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
