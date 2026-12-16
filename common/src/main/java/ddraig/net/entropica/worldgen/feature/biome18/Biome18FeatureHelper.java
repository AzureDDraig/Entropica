package ddraig.net.entropica.worldgen.feature.biome18;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Optional;

/**
 * Shared bootstrap-safe block state resolvers, 3x3 chunk write-window guards,
 * and strict mountain cliff-edge anchoring utilities for Biome #18
 * ({@code 2.18 Aura-Glazed Peak}).
 */
public final class Biome18FeatureHelper {

    public static final ResourceLocation MIRAGE_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_ice");
    public static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");
    public static final ResourceLocation CLOUD_BANK_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cloud_bank_block");
    public static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    public static final ResourceLocation SILVER_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_planks");
    public static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_leaves");
    public static final ResourceLocation AURA_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aura_glass");
    public static final ResourceLocation ZEPHYR_UPDRAFT_GRATE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_updraft_grate");
    public static final ResourceLocation WIND_BAFFLE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_baffle_lantern");
    public static final ResourceLocation TOUGH_FIBER_ROPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tough_fiber_rope");
    public static final ResourceLocation GLACIAL_HEART_ROOT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "glacial_heart_root");
    public static final ResourceLocation AURA_DRIFT_SEDGE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aura_drift_sedge");
    public static final ResourceLocation ZEPHYR_GLASS_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_glass_grass");

    private static final double[][] EIGHT_DIRS = {
            {1.0D, 0.0D},
            {-1.0D, 0.0D},
            {0.0D, 1.0D},
            {0.0D, -1.0D},
            {0.70710678D, 0.70710678D},
            {-0.70710678D, 0.70710678D},
            {0.70710678D, -0.70710678D},
            {-0.70710678D, -0.70710678D}
    };

    private Biome18FeatureHelper() {}

    public record CliffAnchor(
            int lipX,
            int lipY,
            int lipZ,
            double ux,
            double uz,
            double nx,
            double nz
    ) {
        public int worldX(double u, double w) {
            return (int) Math.round(lipX + ux * u + nx * w);
        }

        public int worldZ(double u, double w) {
            return (int) Math.round(lipZ + uz * u + nz * w);
        }
    }

    /**
     * Scans horizontally in 8 directions from {@code rawOrigin} to locate a genuine mountain cliff edge:
     * <ul>
     *   <li>Solid rock/ice/calcite wall on the uphill side ({@code -dir}) for {@code requiredUphillBlocks}+ blocks</li>
     *   <li>Open air drop of {@code >= requiredDropBlocks} blocks on the downhill side ({@code +dir})</li>
     * </ul>
     * Returns {@code null} on flat ground, gentle hills, caves, water, or floating air so overhangs NEVER
     * generate as floating sky islands.
     */
    public static CliffAnchor findVerifiedCliffEdge(
            WorldGenLevel level,
            BlockPos rawOrigin,
            RandomSource random,
            int requiredUphillBlocks,
            int requiredDropBlocks
    ) {
        if (rawOrigin.getY() < 92 || rawOrigin.getY() >= level.getMaxY() - 18) {
            return null;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int baseX = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 3, centerChunk.getMaxBlockX() - 3);
        int baseZ = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 3, centerChunk.getMaxBlockZ() - 3);

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int startDir = random.nextInt(EIGHT_DIRS.length);

        for (int d = 0; d < EIGHT_DIRS.length; d++) {
            double[] dir = EIGHT_DIRS[(startDir + d) % EIGHT_DIRS.length];
            double ux = dir[0];
            double uz = dir[1];
            double nx = -uz;
            double nz = ux;

            for (int step = -2; step <= 2; step++) {
                int candX = (int) Math.round(baseX + ux * step);
                int candZ = (int) Math.round(baseZ + uz * step);
                if (Math.abs(candX - rawOrigin.getX()) > 2 || Math.abs(candZ - rawOrigin.getZ()) > 2) {
                    continue;
                }

                int lipY = findLipYNear(level, cursor, candX, rawOrigin.getY(), candZ);
                if (lipY == Integer.MIN_VALUE) {
                    continue;
                }

                if (!hasSolidUphillWall(level, cursor, candX, lipY, candZ, ux, uz, nx, nz, requiredUphillBlocks)) {
                    continue;
                }
                if (!hasSheerDownhillDrop(level, cursor, candX, lipY, candZ, ux, uz, nx, nz, requiredDropBlocks)) {
                    continue;
                }

                return new CliffAnchor(candX, lipY, candZ, ux, uz, nx, nz);
            }
        }
        return null;
    }

    private static int findLipYNear(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int refY, int z) {
        int maxY = Math.min(level.getMaxY() - 16, refY + 4);
        int minY = Math.max(92, refY - 4);
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            BlockState top = level.getBlockState(cursor);
            if (!isSolidCliffTerrain(top)) {
                continue;
            }
            cursor.set(x, y - 1, z);
            if (!isSolidCliffTerrain(level.getBlockState(cursor))) {
                continue;
            }
            cursor.set(x, y - 2, z);
            if (!isSolidCliffTerrain(level.getBlockState(cursor))) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState a1 = level.getBlockState(cursor);
            cursor.set(x, y + 2, z);
            BlockState a2 = level.getBlockState(cursor);
            if (isAirOrSoftSnow(a1) && isAirOrSoftSnow(a2)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private static boolean hasSolidUphillWall(
            WorldGenLevel level,
            BlockPos.MutableBlockPos cursor,
            int lipX,
            int lipY,
            int lipZ,
            double ux,
            double uz,
            double nx,
            double nz,
            int requiredUphillBlocks
    ) {
        for (int b = 1; b <= requiredUphillBlocks; b++) {
            int wx = (int) Math.round(lipX - ux * b);
            int wz = (int) Math.round(lipZ - uz * b);
            int topSolid = findHighestSolidCliffY(level, cursor, wx, lipY + 8, lipY - 4, wz);
            if (topSolid < lipY - 2) {
                return false;
            }
            // Verify deep solid cliff backing below the lip
            cursor.set(wx, lipY - 3, wz);
            if (!isSolidCliffTerrain(level.getBlockState(cursor))) {
                return false;
            }
            cursor.set(wx, lipY - 5, wz);
            if (!isSolidCliffTerrain(level.getBlockState(cursor))) {
                return false;
            }
        }

        // Verify lateral mountain width at b = 3 and b = 5 so thin 1-wide spires are skipped
        for (int b : new int[]{3, Math.min(5, requiredUphillBlocks)}) {
            for (int lat : new int[]{-2, 2}) {
                int wx = (int) Math.round(lipX - ux * b + nx * lat);
                int wz = (int) Math.round(lipZ - uz * b + nz * lat);
                int flankTop = findHighestSolidCliffY(level, cursor, wx, lipY + 8, lipY - 5, wz);
                if (flankTop < lipY - 4) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean hasSheerDownhillDrop(
            WorldGenLevel level,
            BlockPos.MutableBlockPos cursor,
            int lipX,
            int lipY,
            int lipZ,
            double ux,
            double uz,
            double nx,
            double nz,
            int requiredDropBlocks
    ) {
        for (int fwd : new int[]{3, 5, 7}) {
            int wx = (int) Math.round(lipX + ux * fwd);
            int wz = (int) Math.round(lipZ + uz * fwd);
            int minClearY = lipY - requiredDropBlocks + 1;
            if (minClearY <= level.getMinY() + 2) {
                return false;
            }
            for (int y = lipY + 2; y >= minClearY; y--) {
                cursor.set(wx, y, wz);
                BlockState state = level.getBlockState(cursor);
                if (!state.getFluidState().isEmpty() || isSolidCliffTerrain(state)) {
                    return false;
                }
            }
        }

        // Lateral air drop verification at fwd = 4 so alcove/balcony flanks also overhang open air
        int flankDrop = Math.max(9, requiredDropBlocks - 2);
        for (int lat : new int[]{-2, 2}) {
            int wx = (int) Math.round(lipX + ux * 4 + nx * lat);
            int wz = (int) Math.round(lipZ + uz * 4 + nz * lat);
            for (int y = lipY + 1; y >= lipY - flankDrop + 1; y--) {
                cursor.set(wx, y, wz);
                BlockState state = level.getBlockState(cursor);
                if (!state.getFluidState().isEmpty() || isSolidCliffTerrain(state)) {
                    return false;
                }
            }
        }
        return true;
    }

    public static int findHighestSolidCliffY(
            WorldGenLevel level,
            BlockPos.MutableBlockPos cursor,
            int x,
            int maxScanY,
            int minScanY,
            int z
    ) {
        int top = Math.min(level.getMaxY() - 2, maxScanY);
        int bot = Math.max(level.getMinY() + 2, minScanY);
        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            if (isSolidCliffTerrain(level.getBlockState(cursor))) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static boolean isSolidCliffTerrain(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty() || state.is(Blocks.SNOW)) {
            return false;
        }
        if (state.is(Blocks.STONE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.ICE)
                || state.is(Blocks.SNOW_BLOCK)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return MIRAGE_ICE_ID.equals(key) || ZEPHYR_ICE_ID.equals(key);
    }

    public static boolean isAirOrSoftSnow(BlockState state) {
        if (state.isAir() || state.is(Blocks.SNOW)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return CLOUD_BANK_BLOCK_ID.equals(key)
                || AURA_DRIFT_SEDGE_ID.equals(key)
                || ZEPHYR_GLASS_GRASS_ID.equals(key)
                || GLACIAL_HEART_ROOT_ID.equals(key);
    }

    public static boolean isProtectedBlock(BlockState state) {
        return state.is(Blocks.BEDROCK)
                || state.is(Blocks.CHEST)
                || state.is(Blocks.TRAPPED_CHEST)
                || state.is(Blocks.SPAWNER)
                || state.is(Blocks.END_PORTAL_FRAME);
    }

    /**
     * Safely writes inside the {@code ±14}-block horizontal window around {@code rawOrigin}
     * and within the {@code 3x3} chunk region centered on {@code centerChunk}, guaranteeing
     * zero {@code Detected setBlock in a far chunk} warnings.
     */
    public static boolean safeSetBlock(
            WorldGenLevel level,
            BlockPos rawOrigin,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int wx,
            int wy,
            int wz,
            BlockState state,
            int flags
    ) {
        if (wy <= level.getMinY() + 1 || wy >= level.getMaxY() - 1) {
            return false;
        }
        if (Math.abs(wx - rawOrigin.getX()) > 14 || Math.abs(wz - rawOrigin.getZ()) > 14) {
            return false;
        }
        if (Math.abs((wx >> 4) - centerChunk.x) > 1 || Math.abs((wz >> 4) - centerChunk.z) > 1) {
            return false;
        }
        cursor.set(wx, wy, wz);
        BlockState existing = level.getBlockState(cursor);
        if (isProtectedBlock(existing)) {
            return false;
        }
        return level.setBlock(cursor, state, flags);
    }

    public static boolean safeSetIfAir(
            WorldGenLevel level,
            BlockPos rawOrigin,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int wx,
            int wy,
            int wz,
            BlockState state,
            int flags
    ) {
        if (wy <= level.getMinY() + 1 || wy >= level.getMaxY() - 1) {
            return false;
        }
        if (Math.abs(wx - rawOrigin.getX()) > 14 || Math.abs(wz - rawOrigin.getZ()) > 14) {
            return false;
        }
        if (Math.abs((wx >> 4) - centerChunk.x) > 1 || Math.abs((wz >> 4) - centerChunk.z) > 1) {
            return false;
        }
        cursor.set(wx, wy, wz);
        BlockState existing = level.getBlockState(cursor);
        if (!existing.isAir() && !existing.is(Blocks.SNOW)) {
            return false;
        }
        return level.setBlock(cursor, state, flags);
    }

    /**
     * Places a multi-block hanging {@code entropica:glacial_heart_root} curtain top-down into open air.
     */
    public static int placeHeartRootCurtain(
            WorldGenLevel level,
            BlockPos rawOrigin,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int wx,
            int topRootY,
            int wz,
            int length
    ) {
        Optional<Block> rootOpt = BuiltInRegistries.BLOCK.getOptional(GLACIAL_HEART_ROOT_ID);
        if (rootOpt.isEmpty() || length <= 0) {
            return 0;
        }
        if (topRootY + 1 >= level.getMaxY() || Math.abs(wx - rawOrigin.getX()) > 14 || Math.abs(wz - rawOrigin.getZ()) > 14) {
            return 0;
        }
        cursor.set(wx, topRootY + 1, wz);
        BlockState anchor = level.getBlockState(cursor);
        if (anchor.isAir() || !anchor.getFluidState().isEmpty() || anchor.canBeReplaced()) {
            return 0;
        }
        BlockState rootState = rootOpt.get().defaultBlockState();
        BlockPos topPos = new BlockPos(wx, topRootY, wz);
        boolean ceilingOk;
        try {
            ceilingOk = rootState.canSurvive(level, topPos);
        } catch (IllegalStateException | LinkageError ignored) {
            ceilingOk = anchor.isFaceSturdy(level, topPos.above(), Direction.DOWN);
        }
        if (!ceilingOk) {
            return 0;
        }
        int placed = 0;
        for (int dy = 0; dy < length; dy++) {
            int ry = topRootY - dy;
            if (ry <= level.getMinY() + 2) {
                break;
            }
            if (Math.abs(wx - rawOrigin.getX()) > 14 || Math.abs(wz - rawOrigin.getZ()) > 14) {
                break;
            }
            cursor.set(wx, ry, wz);
            if (!level.getBlockState(cursor).isAir()) {
                break;
            }
            if (safeSetBlock(level, rawOrigin, centerChunk, cursor, wx, ry, wz, rootState,
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE)) {
                placed++;
            } else {
                break;
            }
        }
        return placed;
    }

    private static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    public static void tryPlaceFlora(
            WorldGenLevel level,
            BlockPos rawOrigin,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int wx,
            int wy,
            int wz,
            ResourceLocation floraId
    ) {
        if (!sparseGarnishPass(wx, wy, wz)) {
            return;
        }
        Optional<Block> floraOpt = BuiltInRegistries.BLOCK.getOptional(floraId);
        if (floraOpt.isEmpty()) {
            return;
        }
        if (Math.abs(wx - rawOrigin.getX()) > 14 || Math.abs(wz - rawOrigin.getZ()) > 14) {
            return;
        }
        cursor.set(wx, wy - 1, wz);
        BlockState below = level.getBlockState(cursor);
        if (!isSolidCliffTerrain(below) && !CLOUD_BANK_BLOCK_ID.equals(BuiltInRegistries.BLOCK.getKey(below.getBlock()))) {
            return;
        }
        cursor.set(wx, wy, wz);
        BlockState at = level.getBlockState(cursor);
        if (!at.isAir() && !at.is(Blocks.SNOW)) {
            return;
        }
        BlockState floraState = nonWaterlogged(floraOpt.get().defaultBlockState());
        BlockPos targetPos = new BlockPos(wx, wy, wz);
        boolean canSurvive;
        try {
            canSurvive = floraState.canSurvive(level, targetPos);
        } catch (IllegalStateException | LinkageError ignored) {
            canSurvive = true;
        }
        if (!canSurvive) {
            return;
        }
        safeSetBlock(level, rawOrigin, centerChunk, cursor, wx, wy, wz, floraState,
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    public static BlockState mirageIce() {
        Block block = BuiltInRegistries.BLOCK.getOptional(MIRAGE_ICE_ID).orElse(Blocks.BLUE_ICE);
        BlockState state = block.defaultBlockState();
        for (Property<?> prop : state.getProperties()) {
            if ("phased".equals(prop.getName()) && prop instanceof BooleanProperty boolProp) {
                return state.setValue(boolProp, false);
            }
        }
        return state;
    }

    public static BlockState zephyrIce() {
        return BuiltInRegistries.BLOCK.getOptional(ZEPHYR_ICE_ID).orElse(Blocks.PACKED_ICE).defaultBlockState();
    }

    public static BlockState cloudBankBlock() {
        return BuiltInRegistries.BLOCK.getOptional(CLOUD_BANK_BLOCK_ID).orElse(Blocks.SNOW_BLOCK).defaultBlockState();
    }

    public static BlockState silverPineLog(Direction.Axis axis) {
        Block block = BuiltInRegistries.BLOCK.getOptional(SILVER_PINE_LOG_ID).orElse(Blocks.SPRUCE_LOG);
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState silverPinePlanks() {
        return BuiltInRegistries.BLOCK.getOptional(SILVER_PINE_PLANKS_ID).orElse(Blocks.SPRUCE_PLANKS).defaultBlockState();
    }

    public static BlockState persistentSilverPineLeaves() {
        Block block = BuiltInRegistries.BLOCK.getOptional(SILVER_PINE_LEAVES_ID).orElse(Blocks.SPRUCE_LEAVES);
        BlockState state = nonWaterlogged(block.defaultBlockState());
        if (state.hasProperty(BlockStateProperties.PERSISTENT)) {
            state = state.setValue(BlockStateProperties.PERSISTENT, true);
        }
        return state;
    }

    public static BlockState auraGlass() {
        Block block = BuiltInRegistries.BLOCK.getOptional(AURA_GLASS_ID).orElse(Blocks.PINK_STAINED_GLASS);
        return nonWaterlogged(block.defaultBlockState());
    }

    public static BlockState zephyrUpdraftGrate() {
        Block block = BuiltInRegistries.BLOCK.getOptional(ZEPHYR_UPDRAFT_GRATE_ID).orElse(Blocks.CALCITE);
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.POWERED)) {
            state = state.setValue(BlockStateProperties.POWERED, false);
        }
        return state;
    }

    public static BlockState windBaffleLantern() {
        Block block = BuiltInRegistries.BLOCK.getOptional(WIND_BAFFLE_LANTERN_ID).orElse(Blocks.LANTERN);
        return nonWaterlogged(block.defaultBlockState());
    }

    public static BlockState toughFiberRope() {
        Block block = BuiltInRegistries.BLOCK.getOptional(TOUGH_FIBER_ROPE_ID).orElse(Blocks.OAK_FENCE);
        return nonWaterlogged(block.defaultBlockState());
    }

    public static BlockState nonWaterlogged(BlockState state) {
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }
}
