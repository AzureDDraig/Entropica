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
 * Tree #4 Beyond Pines (Option A — Grand Flame Sugar-Maple Auroral Prism-Maple, strictly 1x1x1 full cubes):
 * Supports both {@code 1x1} ({@code 11-14} blocks) and {@code 2x2} Grand Flame ({@code 15-19} blocks)
 * growth: a pearlescent silver-maple trunk with full-cube stepped root flares supporting a stately,
 * sculpted flame/oval Sugar-Maple crown of shimmering seafoam-and-coral {@code auroral_maple_leaves}.
 */
public class GrandFlameAuroralMapleFeature extends Feature<NoneFeatureConfiguration> {

    private final boolean mega;

    public GrandFlameAuroralMapleFeature(Codec<NoneFeatureConfiguration> codec, boolean mega) {
        super(codec);
        this.mega = mega;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.AURORAL_MAPLE_LOG.isBound()
                || !ModBlocks.AURORAL_MAPLE_WOOD.isBound()
                || !ModBlocks.AURORAL_MAPLE_LEAVES.isBound()) {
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
            int pad = this.mega ? 7 : 5;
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

        int height = this.mega ? (15 + random.nextInt(5)) : (11 + random.nextInt(4));
        if (groundY + height + 3 >= level.getMaxY() - 1) {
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

        BlockState logY = ModBlocks.AURORAL_MAPLE_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.AURORAL_MAPLE_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.AURORAL_MAPLE_LEAVES.get().defaultBlockState();

        // 1. Pearlescent Silver-Maple Trunk + Full-Cube Root Flares (exact Option A silhouette!)
        int trunkTop = height - 2;
        for (int dx = 0; dx < trunkSpan; dx++) {
            for (int dz = 0; dz < trunkSpan; dz++) {
                for (int dy = -2; dy <= trunkTop; dy++) {
                    setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, logY);
                }
            }
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rx = tx + (dir.getStepX() > 0 ? trunkSpan : dir.getStepX());
            int rz = tz + (dir.getStepZ() > 0 ? trunkSpan : dir.getStepZ());
            setBlockSafe(level, center, cursor, rx, groundY + 1, rz, woodY);
            setBlockSafe(level, center, cursor, rx, groundY, rz, woodY);
            setBlockSafe(level, center, cursor, rx, groundY - 1, rz, woodY);
            if (this.mega) {
                setSoftWoodSafe(level, center, cursor, rx + dir.getStepX(), groundY + 1, rz + dir.getStepZ(), woodY);
            }
        }

        // 2. Internal Ascending Maple Limbs inside the Flame Crown
        int crownStart = Math.max(4, (int) Math.round(height * 0.30D));
        int midY = groundY + (crownStart + height) / 2;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sx = tx + (dir.getStepX() > 0 ? (trunkSpan - 1) : 0);
            int sz = tz + (dir.getStepZ() > 0 ? (trunkSpan - 1) : 0);
            int reach = this.mega ? 2 : 1;
            for (int s = 1; s <= reach; s++) {
                setBlockSafe(level, center, cursor, sx + dir.getStepX() * s, midY - 2 + s, sz + dir.getStepZ() * s, woodY);
                setBlockSafe(level, center, cursor, sx + dir.getStepX() * s, midY + 1 + s, sz + dir.getStepZ() * s, woodY);
            }
        }

        // 3. Sculpted Flame / Teardrop Oval Sugar-Maple Crown (widest around 38% up the crown, tapering gracefully to a flame point!)
        double centerOff = this.mega ? 0.5D : 0.0D;
        double maxRad = this.mega ? 4.4D : 3.2D;
        int crownSpan = (height + 1) - crownStart;
        int bound = this.mega ? 5 : 4;

        for (int dy = crownStart; dy <= height + 1; dy++) {
            double u = (dy - crownStart) / (double) Math.max(1, crownSpan); // 0.0 at skirt -> 1.0 at flame tip
            double profile;
            if (u < 0.35D) {
                // Rounded lower Sugar-Maple skirt flaring rapidly to full breadth
                double s = u / 0.35D;
                profile = 0.55D + 0.45D * Math.sin(s * (Math.PI / 2.0D));
            } else {
                // Graceful flame-tapered upper cone-dome
                double s = (u - 0.35D) / 0.65D;
                profile = Math.cos(s * (Math.PI / 2.0D) * 0.92D);
            }
            double layerRad = Math.max(0.75D, maxRad * profile);
            double radSq = layerRad * layerRad;

            for (int dx = -bound; dx <= bound + (this.mega ? 1 : 0); dx++) {
                for (int dz = -bound; dz <= bound + (this.mega ? 1 : 0); dz++) {
                    double rx = dx - centerOff;
                    double rz = dz - centerOff;
                    // Subtle 4-lobed maple fluting around the middle so it looks sculpted rather than a plain sphere!
                    double angle = Math.atan2(rz, rx);
                    double lobeMod = (u > 0.15D && u < 0.75D) ? (1.0D + 0.07D * Math.cos(4.0D * angle)) : 1.0D;
                    if (rx * rx + rz * rz <= radSq * lobeMod) {
                        setLeafSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, leaves);
                    }
                }
            }
        }

        return true;
    }

    private static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.AURORAL_MAPLE_SAPLING.isBound() && state.is(ModBlocks.AURORAL_MAPLE_SAPLING.get()));
    }

    private static void setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                     int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, 2);
        }
    }

    private static void setSoftWoodSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                        int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            if (isReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, state, 2);
            }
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
