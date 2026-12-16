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
 * Pine #3 (Option C — Windswept Banner-Bough Bristlecone Crag-Pine):
 * Supports both {@code 1x1} ({@code 10-14} blocks) and {@code 2x2} Great Banner ({@code 15-19} blocks)
 * growth: a wind-sculpted trunk curving slightly into the gale while horizontal bough arms and
 * dusty sage-green {@code bristlecone_pine_leaves} pads stream cleanly to one leeward side like a flag.
 */
public class WindsweptBannerBristleconePineFeature extends Feature<NoneFeatureConfiguration> {

    private final boolean mega;

    public WindsweptBannerBristleconePineFeature(Codec<NoneFeatureConfiguration> codec, boolean mega) {
        super(codec);
        this.mega = mega;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.BRISTLECONE_PINE_LOG.isBound()
                || !ModBlocks.BRISTLECONE_PINE_WOOD.isBound()
                || !ModBlocks.BRISTLECONE_PINE_LEAVES.isBound()) {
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
                : PonderosaSpireAmberPineFeature.findGroundY(level, center, cursor, tx, origin.getY(), tz);
        if (groundY == Integer.MIN_VALUE
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, this.mega ? 2 : 1, false)) {
            return false;
        }

        int height = this.mega ? (14 + random.nextInt(5)) : (10 + random.nextInt(5));
        if (groundY + height + 3 >= level.getMaxY() - 1) {
            return false;
        }

        // Choose a leeward gale direction (all horizontal banner boughs stream toward leeDir!)
        Direction[] dirs = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};
        Direction leeDir = dirs[random.nextInt(dirs.length)];
        int wx = leeDir.getStepX();
        int wz = leeDir.getStepZ();
        // Perpendicular axis for bough width
        int px = (wx == 0) ? 1 : 0;
        int pz = (wz == 0) ? 1 : 0;

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState logY = ModBlocks.BRISTLECONE_PINE_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.BRISTLECONE_PINE_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState armLog = ModBlocks.BRISTLECONE_PINE_LOG.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, wx != 0 ? Direction.Axis.X : Direction.Axis.Z);
        BlockState leaves = ModBlocks.BRISTLECONE_PINE_LEAVES.get().defaultBlockState();

        // 1. Grounded basal root grip (-2 .. 1)
        int trunkSpan = this.mega ? 2 : 1;
        for (int dx = 0; dx < trunkSpan; dx++) {
            for (int dz = 0; dz < trunkSpan; dz++) {
                for (int dy = -2; dy <= 1; dy++) {
                    setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, logY);
                }
            }
        }
        // Windward anchor root block gripping the crag
        setBlockSafe(level, center, cursor, tx - wx, groundY, tz - wz, woodY);
        setBlockSafe(level, center, cursor, tx - wx, groundY - 1, tz - wz, woodY);

        // 2. Gently leaning trunk curving smoothly toward leeDir as it rises (exact Option C silhouette!)
        int curX = tx;
        int curZ = tz;
        int maxLean = this.mega ? 4 : 3;
        for (int dy = 1; dy <= height; dy++) {
            double frac = (dy - 1) / (double) Math.max(1, height - 1);
            int targetShift = (int) Math.round(Math.pow(frac, 1.15D) * maxLean);
            curX = tx + wx * targetShift;
            curZ = tz + wz * targetShift;

            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    BlockState trunkState = (dy > 2 && targetShift > (int) Math.round(Math.pow((dy - 2) / (double) Math.max(1, height - 1), 1.15D) * maxLean))
                            ? woodY : logY;
                    setBlockSafe(level, center, cursor, curX + dx, groundY + dy, curZ + dz, trunkState);
                }
            }
        }

        // 3. Three to four horizontal leeward Banner-Bough shelves streaming strictly downwind!
        int firstShelfY = Math.max(4, height / 3);
        int shelfStep = 3;
        for (int sy = firstShelfY; sy <= height; sy += shelfStep) {
            double frac = (sy - 1) / (double) Math.max(1, height - 1);
            int shift = (int) Math.round(Math.pow(frac, 1.15D) * maxLean);
            int ax = tx + wx * shift;
            int az = tz + wz * shift;

            int bannerLen = (sy >= height - 1) ? (this.mega ? 5 : 4) : (this.mega ? 6 : 5) - (sy == firstShelfY ? 1 : 0);
            int armLen = Math.max(2, bannerLen - 2);

            // Horizontal woody bough arm reaching downwind
            for (int step = 1; step <= armLen; step++) {
                setBlockSafe(level, center, cursor, ax + wx * step, groundY + sy, az + wz * step, armLog);
            }

            // Flat wind-streamed sage-needle pad wrapping and trailing downwind past the arm tip
            for (int step = 0; step <= bannerLen; step++) {
                int halfW = (step == 0 || step == bannerLen) ? 1 : (this.mega ? 2 : 1);
                for (int side = -halfW; side <= halfW; side++) {
                    int lx = ax + wx * step + px * side;
                    int lz = az + wz * step + pz * side;
                    setLeafSafe(level, center, cursor, lx, groundY + sy + 1, lz, leaves);
                    if (step >= 1 && (Math.abs(side) < halfW || step < bannerLen)) {
                        setLeafSafe(level, center, cursor, lx, groundY + sy, lz, leaves);
                    }
                    // Trailing leeward drip at very tip of banner bough
                    if (step >= bannerLen - 1 && side == 0) {
                        setLeafSafe(level, center, cursor, lx, groundY + sy - 1, lz, leaves);
                    }
                }
            }
        }

        // Ensure crown crest above top of trunk is capped in wind-swept needles
        for (int step = -1; step <= (this.mega ? 4 : 3); step++) {
            for (int side = -1; side <= 1; side++) {
                if (step == -1 && side != 0) {
                    continue;
                }
                setLeafSafe(level, center, cursor, curX + wx * step + px * side, groundY + height + 1, curZ + wz * step + pz * side, leaves);
            }
        }

        return true;
    }

    private static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.BRISTLECONE_PINE_SAPLING.isBound() && state.is(ModBlocks.BRISTLECONE_PINE_SAPLING.get()));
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
