package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Tree #10 Beyond Pines (Option A — Basalt-Fjord Candelabra Char-Ash, 1x1 Growth, strictly 1x1x1 full cubes):
 * Grows an obsidian-cinder trunk rising into 4 upward-curving full-cube candelabra arms + central spire,
 * crowned by 5 cobalt soul-pyre brazier flame plumes.
 */
public class CandelabraSoulfireAshFeature extends Feature<NoneFeatureConfiguration> {

    public CandelabraSoulfireAshFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.SOULFIRE_ASH_LOG.isBound()
                || !ModBlocks.SOULFIRE_ASH_WOOD.isBound()
                || !ModBlocks.SOULFIRE_ASH_LEAVES.isBound()) {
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
        int groundY;
        if (isSaplingGrowth) {
            groundY = origin.getY() - 1;
        } else {
            groundY = findVolcanicOrSoilGroundY(level, center, cursor, tx, origin.getY(), tz);
            if (groundY == Integer.MIN_VALUE) {
                return false;
            }
        }

        int spireH = 11 + random.nextInt(3); // 11..13 (+5 plume = 15..17 total)
        if (groundY + spireH + 6 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= spireH; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState logY = ModBlocks.SOULFIRE_ASH_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState wood = ModBlocks.SOULFIRE_ASH_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.SOULFIRE_ASH_LEAVES.get().defaultBlockState();

        // 1. Central Obsidian-Cinder Trunk + Basal Basalt Root Braces
        for (int dy = -1; dy <= spireH; dy++) {
            setBlockSafe(level, center, cursor, tx, groundY + dy, tz, (dy >= spireH - 1) ? wood : logY);
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            setBlockSafe(level, center, cursor, tx + dir.getStepX(), groundY + 1, tz + dir.getStepZ(), wood);
            setBlockSafe(level, center, cursor, tx + dir.getStepX(), groundY + 2, tz + dir.getStepZ(), wood);
        }

        // 2. Four Upward-Curving Full-Cube Candelabra Arms + 5 Cobalt Soul-Pyre Brazier Plumes
        int forkY = groundY + spireH - 5;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int dx = dir.getStepX();
            int dz = dir.getStepZ();
            int ax = tx, ay = forkY, az = tz;

            int[][] steps = {{dx, 0, dz}, {dx, 1, dz}, {dx, 1, dz}, {0, 2, 0}};
            for (int[] st : steps) {
                if (st[0] != 0) {
                    ax += st[0];
                    setBlockSafe(level, center, cursor, ax, ay, az, wood);
                }
                if (st[2] != 0) {
                    az += st[2];
                    setBlockSafe(level, center, cursor, ax, ay, az, wood);
                }
                for (int u = 0; u < st[1]; u++) {
                    ay++;
                    setBlockSafe(level, center, cursor, ax, ay, az, wood);
                }
            }
            placeFlamePlume(level, center, cursor, ax, ay, az, 1.55D, 4, leaves);
        }

        placeFlamePlume(level, center, cursor, tx, groundY + spireH, tz, 1.95D, 5, leaves);
        return true;
    }

    static void placeFlamePlume(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                int cx, int cy, int cz, double baseRad, int plumeH, BlockState leaves) {
        int lim = (int) Math.ceil(baseRad) + 1;
        for (int dy = -1; dy < plumeH; dy++) {
            double u = (dy + 1) / (double) plumeH;
            double rad = (dy == plumeH - 1) ? 0.8D : (baseRad * Math.sin(Math.PI * (0.20D + 0.72D * (1.0D - u * 0.65D))));
            double r2 = rad * rad;
            for (int dx = -lim; dx <= lim; dx++) {
                for (int dz = -lim; dz <= lim; dz++) {
                    if (dx * dx + dz * dz <= r2) {
                        setLeafSafe(level, center, cursor, cx + dx, cy + dy, cz + dz, leaves);
                    }
                }
            }
        }
        setLeafSafe(level, center, cursor, cx, cy + plumeH, cz, leaves);
    }

    static int findVolcanicOrSoilGroundY(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         int x, int startY, int z) {
        int surfaceY = PonderosaSpireAmberPineFeature.findGroundY(level, center, cursor, x, startY, z);
        if (surfaceY != Integer.MIN_VALUE) {
            return surfaceY;
        }
        if (!PonderosaSpireAmberPineFeature.canWrite(level, center, x, startY, z)) {
            return Integer.MIN_VALUE;
        }
        int top = Math.min(level.getMaxY() - 8, startY + 12);
        int bottom = Math.max(level.getMinY() + 4, startY - 16);
        for (int y = top; y >= bottom; y--) {
            cursor.set(x, y, z);
            BlockState ground = level.getBlockState(cursor);
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isVolcanicOrSoil(ground)
                    && isReplaceable(above)
                    && !PonderosaSpireAmberPineFeature.hasWorldgenTreeConflictOverhead(level, center, cursor, x, y, z)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static boolean isVolcanicOrSoil(BlockState state) {
        return state.is(BlockTags.DIRT)
                || state.is(BlockTags.NYLIUM)
                || state.is(BlockTags.SOUL_FIRE_BASE_BLOCKS)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.NETHERRACK)
                || state.is(Blocks.MAGMA_BLOCK);
    }

    static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.SOULFIRE_ASH_SAPLING.isBound() && state.is(ModBlocks.SOULFIRE_ASH_SAPLING.get()));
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
