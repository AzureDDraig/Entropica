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
 * Pine #5 (Option B — Craggy Blood-Ridge Sanguine Red-Pine):
 * Supports both {@code 1x1} ({@code 11-15} blocks) and {@code 2x2} Great Craggy ({@code 15-20} blocks)
 * growth: a rugged hematite-bark highland trunk anchored by iron-grip roots, leaning into an organic
 * crag S-curve with exposed lower timber, asymmetric horizontal side-bough pads on alternating flanks,
 * and a broad domed crimson-garnet crown pad at the summit.
 */
public class CraggyBloodRidgeSanguinePineFeature extends Feature<NoneFeatureConfiguration> {

    private final boolean mega;

    public CraggyBloodRidgeSanguinePineFeature(Codec<NoneFeatureConfiguration> codec, boolean mega) {
        super(codec);
        this.mega = mega;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.SANGUINE_PINE_LOG.isBound()
                || !ModBlocks.SANGUINE_PINE_WOOD.isBound()
                || !ModBlocks.SANGUINE_PINE_LEAVES.isBound()) {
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

        int height = this.mega ? (15 + random.nextInt(6)) : (11 + random.nextInt(5));
        if (groundY + height + 3 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        Direction[] cardinals = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};
        Direction leanDir = cardinals[random.nextInt(cardinals.length)];
        int lx = leanDir.getStepX();
        int lz = leanDir.getStepZ();
        int px = (lx == 0) ? 1 : 0;
        int pz = (lz == 0) ? 1 : 0;

        BlockState logY = ModBlocks.SANGUINE_PINE_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.SANGUINE_PINE_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.SANGUINE_PINE_LEAVES.get().defaultBlockState();

        // 1. Rugged Crag-Grip Root Base (-2 .. +1)
        int trunkSpan = this.mega ? 2 : 1;
        for (int dx = 0; dx < trunkSpan; dx++) {
            for (int dz = 0; dz < trunkSpan; dz++) {
                for (int dy = -2; dy <= 1; dy++) {
                    setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, logY);
                }
            }
        }
        // Knuckled root toes gripping the rock around the base
        for (Direction rootDir : cardinals) {
            int rx = tx + (rootDir.getStepX() > 0 ? trunkSpan : rootDir.getStepX());
            int rz = tz + (rootDir.getStepZ() > 0 ? trunkSpan : rootDir.getStepZ());
            if (rootDir == leanDir.getOpposite() || random.nextBoolean()) {
                setBlockSafe(level, center, cursor, rx, groundY, rz, woodY);
                setBlockSafe(level, center, cursor, rx, groundY - 1, rz, woodY);
            }
        }

        // 2. Craggy S-Curved Trunk (sweeps out to maxSway around 55% height, then hooks gently back near the crown)
        int maxSway = this.mega ? 3 : 2;
        int[] spineX = new int[height + 1];
        int[] spineZ = new int[height + 1];
        for (int dy = 1; dy <= height; dy++) {
            double t = (dy - 1) / (double) Math.max(1, height - 1);
            double curve = Math.sin(t * Math.PI * 0.85D);
            int shift = (int) Math.round(curve * maxSway);
            int sideDrift = (t > 0.55D) ? 1 : 0;
            spineX[dy] = tx + lx * shift + px * sideDrift;
            spineZ[dy] = tz + lz * shift + pz * sideDrift;

            boolean stepped = dy > 1 && (spineX[dy] != spineX[dy - 1] || spineZ[dy] != spineZ[dy - 1]);
            BlockState state = stepped ? woodY : logY;
            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    setBlockSafe(level, center, cursor, spineX[dy] + dx, groundY + dy, spineZ[dy] + dz, state);
                }
            }
            // Bridge diagonal steps cleanly with 6-sided bark so trunk never disconnects visually
            if (stepped) {
                setBlockSafe(level, center, cursor, spineX[dy - 1], groundY + dy, spineZ[dy - 1], woodY);
            }
        }

        // 3. Three Asymmetric Windswept Flat Foliage Pads on Alternating Sides (exact Option B silhouette!)
        int pad1Y = Math.max(4, (int) Math.round(height * 0.42D));
        int pad2Y = Math.max(pad1Y + 2, (int) Math.round(height * 0.62D));
        int pad3Y = Math.max(pad2Y + 2, (int) Math.round(height * 0.80D));

        placeSideBoughPad(level, center, cursor,
                spineX[pad1Y], groundY + pad1Y, spineZ[pad1Y],
                -lx, -lz, this.mega ? 4 : 3, this.mega ? 3 : 2, woodY, leaves);

        placeSideBoughPad(level, center, cursor,
                spineX[pad2Y] + (trunkSpan - 1) * lx, groundY + pad2Y, spineZ[pad2Y] + (trunkSpan - 1) * lz,
                lx, lz, this.mega ? 4 : 3, this.mega ? 3 : 2, woodY, leaves);

        placeSideBoughPad(level, center, cursor,
                spineX[pad3Y], groundY + pad3Y, spineZ[pad3Y],
                px, pz, this.mega ? 3 : 2, 2, woodY, leaves);

        if (this.mega) {
            int padExtraY = Math.max(4, pad1Y + 1);
            placeSideBoughPad(level, center, cursor,
                    spineX[padExtraY], groundY + padExtraY, spineZ[padExtraY],
                    -px, -pz, 3, 2, woodY, leaves);
        }

        // 4. Broad Domed Flat-Topped Crown Pad at the Summit
        int topX = spineX[height];
        int topZ = spineZ[height];
        int crownRad = this.mega ? 4 : 3;
        for (Direction armDir : cardinals) {
            for (int s = 1; s <= crownRad - 2; s++) {
                setBlockSafe(level, center, cursor, topX + armDir.getStepX() * s, groundY + height, topZ + armDir.getStepZ() * s, woodY);
            }
        }
        placeFlatNeedlePad(level, center, cursor, topX, groundY + height, topZ, crownRad, leaves);
        placeFlatNeedlePad(level, center, cursor, topX, groundY + height + 1, topZ, crownRad - 1, leaves);
        placeFlatNeedlePad(level, center, cursor, topX, groundY + height + 2, topZ, Math.max(1, crownRad - 2), leaves);

        return true;
    }

    private static void placeSideBoughPad(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                          int startX, int y, int startZ, int dirX, int dirZ,
                                          int reach, int padRadius, BlockState wood, BlockState leaves) {
        int endX = startX + dirX * reach;
        int endZ = startZ + dirZ * reach;
        for (int step = 1; step <= reach; step++) {
            int by = y + (step == reach ? 0 : (step == 1 ? -1 : 0));
            setBlockSafe(level, center, cursor, startX + dirX * step, by, startZ + dirZ * step, wood);
            if (step == 2) {
                setBlockSafe(level, center, cursor, startX + dirX, y, startZ + dirZ, wood);
            }
        }
        placeFlatNeedlePad(level, center, cursor, endX, y, endZ, padRadius, leaves);
        placeFlatNeedlePad(level, center, cursor, endX, y + 1, endZ, Math.max(1, padRadius - 1), leaves);
    }

    private static void placeFlatNeedlePad(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                           int cx, int cy, int cz, int radius, BlockState leaves) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (Math.abs(dx) == radius && Math.abs(dz) == radius && radius >= 2) {
                    continue;
                }
                if (dx * dx + dz * dz <= radius * radius + 1) {
                    setLeafSafe(level, center, cursor, cx + dx, cy, cz + dz, leaves);
                }
            }
        }
    }

    private static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.SANGUINE_PINE_SAPLING.isBound() && state.is(ModBlocks.SANGUINE_PINE_SAPLING.get()));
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
