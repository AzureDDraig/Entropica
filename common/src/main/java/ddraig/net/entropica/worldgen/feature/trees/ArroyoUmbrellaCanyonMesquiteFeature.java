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
 * Tree #9 Beyond Pines (Option A — Spreading Arroyo Umbrella-Mesquite, 1x1 & 2x2 Mega Growth, strictly 1x1x1 full cubes):
 * Grows a gnarled desert-ironwood trunk rising 5–7 blocks before forking into 3–4 wide crooked
 * face-connected limbs supporting flat-topped arroyo-lime desert shade pads.
 */
public class ArroyoUmbrellaCanyonMesquiteFeature extends Feature<NoneFeatureConfiguration> {
    private final boolean mega;

    public ArroyoUmbrellaCanyonMesquiteFeature(Codec<NoneFeatureConfiguration> codec, boolean mega) {
        super(codec);
        this.mega = mega;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.CANYON_MESQUITE_LOG.isBound()
                || !ModBlocks.CANYON_MESQUITE_WOOD.isBound()
                || !ModBlocks.CANYON_MESQUITE_LEAVES.isBound()) {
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
            int pad = this.mega ? 9 : 7;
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

        int forkH = this.mega ? (6 + random.nextInt(3)) : (5 + random.nextInt(2)); // 5..6 (1x1) or 6..8 (2x2)
        if (groundY + forkH + 9 >= level.getMaxY() - 1) {
            return false;
        }

        int trunkSpan = this.mega ? 2 : 1;
        for (int dy = 1; dy <= forkH + 4; dy++) {
            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState logY = ModBlocks.CANYON_MESQUITE_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState wood = ModBlocks.CANYON_MESQUITE_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.CANYON_MESQUITE_LEAVES.get().defaultBlockState();

        // 1. Gnarled Full-Cube Desert-Ironwood Trunk + Root Knuckles
        for (int dy = -2; dy <= forkH; dy++) {
            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, (dy == forkH) ? wood : logY);
                }
            }
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rx = tx + (this.mega && dir.getStepX() > 0 ? 1 : 0) + dir.getStepX();
            int rz = tz + (this.mega && dir.getStepZ() > 0 ? 1 : 0) + dir.getStepZ();
            setBlockSafe(level, center, cursor, rx, groundY + 1, rz, wood);
            setBlockSafe(level, center, cursor, rx, groundY, rz, wood);
            if (random.nextBoolean()) {
                setBlockSafe(level, center, cursor, rx, groundY + 2, rz, wood);
            }
        }

        // 2. Three (1x1) or Four (2x2) Crooked Face-Connected Arroyo Limbs + Flat-Topped Shade Pads
        Direction d0 = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction d1 = d0.getClockWise();
        Direction d2 = d0.getOpposite();
        Direction d3 = d0.getCounterClockWise();

        int reach = this.mega ? 5 : 4;
        growMesquiteLimbAndPad(level, center, cursor,
                tx + (this.mega && d0.getStepX() > 0 ? 1 : 0), groundY + forkH, tz + (this.mega && d0.getStepZ() > 0 ? 1 : 0),
                d0.getStepX(), d0.getStepZ(), d1.getStepX(), d1.getStepZ(), reach, 4, this.mega ? 3.8D : 3.1D, wood, leaves);

        growMesquiteLimbAndPad(level, center, cursor,
                tx + (this.mega && d1.getStepX() > 0 ? 1 : 0), groundY + forkH, tz + (this.mega && d1.getStepZ() > 0 ? 1 : 0),
                d1.getStepX(), d1.getStepZ(), d2.getStepX(), d2.getStepZ(), reach, 4, this.mega ? 3.6D : 3.0D, wood, leaves);

        growMesquiteLimbAndPad(level, center, cursor,
                tx + (this.mega && d2.getStepX() > 0 ? 1 : 0), groundY + forkH, tz + (this.mega && d2.getStepZ() > 0 ? 1 : 0),
                d2.getStepX(), d2.getStepZ(), d3.getStepX(), d3.getStepZ(), reach - 1, 5, this.mega ? 3.8D : 3.2D, wood, leaves);

        if (this.mega) {
            growMesquiteLimbAndPad(level, center, cursor,
                    tx + (d3.getStepX() > 0 ? 1 : 0), groundY + forkH, tz + (d3.getStepZ() > 0 ? 1 : 0),
                    d3.getStepX(), d3.getStepZ(), d0.getStepX(), d0.getStepZ(), reach, 4, 3.6D, wood, leaves);
        }

        return true;
    }

    private void growMesquiteLimbAndPad(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                        int sx, int sy, int sz, int dx, int dz, int sideX, int sideZ,
                                        int outSteps, int riseSteps, double padRad,
                                        BlockState wood, BlockState leaves) {
        int x = sx, y = sy, z = sz;
        for (int s = 1; s <= outSteps; s++) {
            x += dx;
            z += dz;
            setBlockSafe(level, center, cursor, x, y, z, wood);
            if (s == 2) {
                x += sideX;
                z += sideZ;
                setBlockSafe(level, center, cursor, x, y, z, wood);
            }
            if (s <= riseSteps) {
                y++;
                setBlockSafe(level, center, cursor, x, y, z, wood);
            }
        }
        while (riseSteps > outSteps) {
            y++;
            setBlockSafe(level, center, cursor, x, y, z, wood);
            riseSteps--;
        }

        // Flat-topped 2-layer desert shade pad
        double[] radii = {padRad, padRad - 1.0D};
        int lim = (int) Math.ceil(padRad) + 1;
        for (int layer = 0; layer < radii.length; layer++) {
            double r2 = radii[layer] * radii[layer];
            for (int ox = -lim; ox <= lim; ox++) {
                for (int oz = -lim; oz <= lim; oz++) {
                    double ang = Math.atan2(oz, ox);
                    if (ox * ox + oz * oz <= r2 * (1.0D + 0.08D * Math.cos(3.0D * ang + 0.5D))) {
                        setLeafSafe(level, center, cursor, x + ox, y + layer, z + oz, leaves);
                    }
                }
            }
        }
    }

    private static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.CANYON_MESQUITE_SAPLING.isBound() && state.is(ModBlocks.CANYON_MESQUITE_SAPLING.get()));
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
