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
 * Tree #1 Beyond Pines (Option C — Tiered Glade Arch-Pear, strictly 1x1x1 full Logs & Wood — NO stairs!):
 * Supports both {@code 1x1} ({@code 10-13} blocks) and {@code 2x2} Great Glade Arch ({@code 14-18} blocks)
 * growth: a warm cinnamon-lenticel pear trunk splitting cleanly into sweeping full-block {@code aureate_pear_wood}
 * bough arches that hold three distinct, airy horizontal clouds of nectar-gold {@code aureate_pear_leaves}.
 */
public class TieredArchAureatePearFeature extends Feature<NoneFeatureConfiguration> {

    private final boolean mega;

    public TieredArchAureatePearFeature(Codec<NoneFeatureConfiguration> codec, boolean mega) {
        super(codec);
        this.mega = mega;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.AUREATE_PEAR_LOG.isBound()
                || !ModBlocks.AUREATE_PEAR_WOOD.isBound()
                || !ModBlocks.AUREATE_PEAR_LEAVES.isBound()) {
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

        int totalHeight = this.mega ? (13 + random.nextInt(4)) : (9 + random.nextInt(3));
        if (groundY + totalHeight + 4 >= level.getMaxY() - 1) {
            return false;
        }

        int trunkSpan = this.mega ? 2 : 1;
        int forkY = this.mega ? 5 : 4;
        for (int dy = 1; dy <= totalHeight; dy++) {
            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState logY = ModBlocks.AUREATE_PEAR_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.AUREATE_PEAR_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.AUREATE_PEAR_LEAVES.get().defaultBlockState();

        // 1. Upright Lower Orchard Trunk (strictly full 1x1x1 Log & 6-Sided Wood blocks — zero stairs!)
        for (int dx = 0; dx < trunkSpan; dx++) {
            for (int dz = 0; dz < trunkSpan; dz++) {
                for (int dy = -1; dy <= forkY; dy++) {
                    setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, logY);
                }
            }
        }
        if (this.mega) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                int rx = tx + (d.getStepX() > 0 ? 2 : d.getStepX());
                int rz = tz + (d.getStepZ() > 0 ? 2 : d.getStepZ());
                setBlockSafe(level, center, cursor, rx, groundY + 1, rz, woodY);
                setBlockSafe(level, center, cursor, rx, groundY, rz, woodY);
            }
        }

        // Choose orientation for the 3 sweeping arch boughs (left lower cloud, right mid cloud, rear-high apex cloud!)
        Direction[] dirs = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};
        Direction primary = dirs[random.nextInt(dirs.length)];
        Direction leftDir = primary.getCounterClockWise();
        Direction rightDir = primary.getClockWise();

        int reachSide = this.mega ? 4 : 3;
        int padRadSide = this.mega ? 3 : 2;
        int padRadTop = this.mega ? 4 : 3;

        // Arch #1: Lower-Left Sweeping Bough Cloud
        buildFullCubeArchBough(level, center, cursor,
                tx, groundY + forkY, tz,
                leftDir.getStepX() + primary.getStepX(), leftDir.getStepZ() + primary.getStepZ(),
                reachSide, 2, padRadSide, woodY, leaves);

        // Arch #2: Mid-Right Sweeping Bough Cloud (1-2 blocks higher than Arch #1)
        buildFullCubeArchBough(level, center, cursor,
                tx + (trunkSpan - 1), groundY + forkY, tz + (trunkSpan - 1),
                rightDir.getStepX() + primary.getStepX(), rightDir.getStepZ() + primary.getStepZ(),
                reachSide, 3, padRadSide, woodY, leaves);

        // Arch #3: Tall Sweeping Upper Glade Crown Arch curving back in opposite direction to totalHeight!
        int riseTop = totalHeight - forkY;
        buildFullCubeArchBough(level, center, cursor,
                tx, groundY + forkY, tz,
                -primary.getStepX(), -primary.getStepZ(),
                this.mega ? 3 : 2, riseTop, padRadTop, woodY, leaves);

        // Optional 4th companion cloud on 2x2 Great Glade Arch-Pear
        if (this.mega) {
            buildFullCubeArchBough(level, center, cursor,
                    tx + 1, groundY + forkY + 1, tz,
                    primary.getStepX(), primary.getStepZ(),
                    3, 4, 3, woodY, leaves);
        }

        return true;
    }

    /**
     * Builds a clean 6-connected diagonal/sweeping limb strictly out of full 1x1x1 {@code aureate_pear_wood}
     * cubes (never floating corners, zero stair blocks!) and crowns its tip with a layered blossom cloud.
     */
    private static void buildFullCubeArchBough(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                               int sx, int sy, int sz, int dirX, int dirZ,
                                               int horizSteps, int vertRise, int cloudRadius,
                                               BlockState wood, BlockState leaves) {
        int cx = sx;
        int cy = sy;
        int cz = sz;
        int steps = Math.max(horizSteps, vertRise);

        for (int i = 1; i <= steps; i++) {
            double frac = i / (double) steps;
            int nx = sx + (int) Math.round((dirX != 0 ? Integer.signum(dirX) : 0) * horizSteps * frac);
            int nz = sz + (int) Math.round((dirZ != 0 ? Integer.signum(dirZ) : 0) * horizSteps * frac);
            int ny = sy + (int) Math.round(vertRise * frac);

            // Step horizontally first if moved so every wood cube shares a full face with the previous cube!
            if (nx != cx || nz != cz) {
                if (nx != cx) {
                    cx = nx;
                    setBlockSafe(level, center, cursor, cx, cy, cz, wood);
                }
                if (nz != cz) {
                    cz = nz;
                    setBlockSafe(level, center, cursor, cx, cy, cz, wood);
                }
            }
            while (cy < ny) {
                cy++;
                setBlockSafe(level, center, cursor, cx, cy, cz, wood);
            }
        }

        // Layered airy flat-domed blossom cloud at (cx, cy, cz)
        placeBlossomCloudLayer(level, center, cursor, cx, cy, cz, cloudRadius, leaves);
        placeBlossomCloudLayer(level, center, cursor, cx, cy + 1, cz, Math.max(1, cloudRadius - 1), leaves);
        if (cloudRadius >= 3) {
            placeBlossomCloudLayer(level, center, cursor, cx, cy - 1, cz, cloudRadius - 2, leaves);
            placeBlossomCloudLayer(level, center, cursor, cx, cy + 2, cz, cloudRadius - 2, leaves);
        }
    }

    private static void placeBlossomCloudLayer(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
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
                || (ModBlocks.AUREATE_PEAR_SAPLING.isBound() && state.is(ModBlocks.AUREATE_PEAR_SAPLING.get()));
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
