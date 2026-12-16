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
 * Tree #6 Beyond Pines (Option A — Wind-Streaming Whisper-Ash, 1x1 & 2x2 Mega Growth, strictly 1x1x1 full cubes):
 * Grows a slender stepped pale lichen-ash trunk that leans 1–2 blocks leeward mid-way up,
 * extending face-connected full-cube windward and leeward bough arms beneath an airy,
 * wind-streaming sunlit meadow-ash canopy and lower leeward trailing leaf plume.
 */
public class WindStreamingZephyrAshFeature extends Feature<NoneFeatureConfiguration> {
    private final boolean mega;

    public WindStreamingZephyrAshFeature(Codec<NoneFeatureConfiguration> codec, boolean mega) {
        super(codec);
        this.mega = mega;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.ZEPHYR_ASH_LOG.isBound()
                || !ModBlocks.ZEPHYR_ASH_WOOD.isBound()
                || !ModBlocks.ZEPHYR_ASH_LEAVES.isBound()) {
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

        int height = this.mega ? (14 + random.nextInt(5)) : (10 + random.nextInt(4)); // 10..13 (1x1) or 14..18 (2x2)
        if (groundY + height + 4 >= level.getMaxY() - 1) {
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

        Direction leeDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction crossDir = leeDir.getClockWise();
        int lx = leeDir.getStepX();
        int lz = leeDir.getStepZ();
        int cx = crossDir.getStepX();
        int cz = crossDir.getStepZ();

        BlockState logY = ModBlocks.ZEPHYR_ASH_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState wood = ModBlocks.ZEPHYR_ASH_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.ZEPHYR_ASH_LEAVES.get().defaultBlockState();

        // 1. Stepped Full-Cube Wind-Leaning Lichen-Ash Trunk (100% face-connected 1x1x1 cubes, zero stairs/slabs!)
        int stepY1 = Math.max(4, height / 2 - 1);
        int stepY2 = this.mega ? Math.max(stepY1 + 3, (height * 3) / 4) : (height + 10);

        if (this.mega) {
            // Subtle windward root brace on 2x2 mega trees so they hold fast against gale winds
            for (int i = 0; i <= 1; i++) {
                int rx = tx + (lx < 0 ? 1 : 0) - lx + cx * (i == 1 ? 0 : 0);
                int rz = tz + (lz < 0 ? 1 : 0) - lz;
                setBlockSafe(level, center, cursor, rx + (cz != 0 ? 0 : i), groundY + 1, rz + (cx != 0 ? 0 : i), wood);
                setBlockSafe(level, center, cursor, rx + (cz != 0 ? 0 : i), groundY, rz + (cx != 0 ? 0 : i), wood);
            }
        }

        int curShift = 0;
        for (int dy = -1; dy <= height - 1; dy++) {
            int nextShift = (dy >= stepY2) ? 2 : (dy >= stepY1 ? 1 : 0);
            if (nextShift > curShift) {
                // Place overlapping full-cube elbow so vertical columns connect face-to-face cleanly!
                for (int dx = 0; dx < trunkSpan; dx++) {
                    for (int dz = 0; dz < trunkSpan; dz++) {
                        setBlockSafe(level, center, cursor, tx + dx + lx * curShift, groundY + dy, tz + dz + lz * curShift, wood);
                    }
                }
                curShift = nextShift;
            }
            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    BlockState st = (dy >= height - 2) ? wood : logY;
                    setBlockSafe(level, center, cursor, tx + dx + lx * curShift, groundY + dy, tz + dz + lz * curShift, st);
                }
            }
        }

        int topX = tx + lx * curShift;
        int topZ = tz + lz * curShift;
        int forkY = groundY + height - 3;

        // 2. Full-Cube Windward Stub & Stepped Leeward Bough Arm (exact Option A silhouette!)
        setBlockSafe(level, center, cursor, topX - lx, forkY, topZ - lz, wood);
        setBlockSafe(level, center, cursor, topX - lx, forkY + 1, topZ - lz, wood);

        int armLen = this.mega ? 4 : 3;
        int armX = topX + (this.mega && lx > 0 ? 1 : 0);
        int armZ = topZ + (this.mega && lz > 0 ? 1 : 0);
        int armY = forkY - 1;
        for (int s = 1; s <= armLen; s++) {
            setBlockSafe(level, center, cursor, armX + lx * s, armY, armZ + lz * s, wood);
            if (s == 2 || s == armLen) {
                armY++;
                setBlockSafe(level, center, cursor, armX + lx * s, armY, armZ + lz * s, wood);
            }
        }

        // 3. Wind-Streaming Meadow-Ash Crown + Leeward Trailing Plume
        placeStreamingCloud(level, center, cursor, topX + lx, groundY + height - 1, topZ + lz,
                lx, lz, cx, cz, this.mega ? 3.4D : 2.5D, this.mega ? 4.8D : 3.6D, this.mega ? 3 : 2, leaves, random);

        // Trailing lower leeward cloud at the tip of the stepped leeward arm
        placeStreamingCloud(level, center, cursor, armX + lx * armLen, armY + 1, armZ + lz * armLen,
                lx, lz, cx, cz, this.mega ? 2.4D : 1.8D, this.mega ? 3.2D : 2.4D, 2, leaves, random);

        return true;
    }

    private void placeStreamingCloud(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                     int cxPos, int cyPos, int czPos,
                                     int lx, int lz, int crossX, int crossZ,
                                     double crossRad, double streamRad, int halfH,
                                     BlockState leaves, RandomSource random) {
        int maxReach = (int) Math.ceil(streamRad) + 2;
        for (int dy = -halfH; dy <= halfH; dy++) {
            double vNorm = (dy * dy) / Math.pow(halfH + 0.65D, 2);
            for (int s = -maxReach; s <= maxReach + 1; s++) {
                // Asymmetric wind-stream: tighter windward (-s), elongated leeward (+s)
                double sScale = (s < 0) ? (crossRad * 0.85D) : streamRad;
                double sNorm = (s * s) / (sScale * sScale);
                for (int w = -maxReach; w <= maxReach; w++) {
                    double wNorm = (w * w) / (crossRad * crossRad);
                    double total = sNorm + wNorm + vNorm;
                    if (total <= 1.0D || (total <= 1.16D && s > 0 && random.nextInt(3) == 0)) {
                        int wx = cxPos + lx * s + crossX * w;
                        int wz = czPos + lz * s + crossZ * w;
                        setLeafSafe(level, center, cursor, wx, cyPos + dy, wz, leaves);
                    }
                }
            }
        }
    }

    private static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.ZEPHYR_ASH_SAPLING.isBound() && state.is(ModBlocks.ZEPHYR_ASH_SAPLING.get()));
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
