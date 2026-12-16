package ddraig.net.entropica.worldgen.feature.biome33;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Shared pure-cube block resolvers, write-window bounds checks, and mixed-growth
 * {@code Sanguine Cliff-Tendril} helpers for Biome #33 ({@code 3.33 Blood-Stone Ridges}).
 */
public final class BloodStoneFeatureHelper {

    private BloodStoneFeatureHelper() {}

    public static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }

    public static BlockState sanguineStone() {
        return resolveBlock("sanguine_stone", Blocks.RED_TERRACOTTA).defaultBlockState();
    }

    public static BlockState crimsonRidgeMoss() {
        return resolveBlock("crimson_ridge_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState redClaySand() {
        return resolveBlock("red_clay_sand", Blocks.RED_SAND).defaultBlockState();
    }

    public static BlockState aegisPlatedStone() {
        return resolveBlock("aegis_plated_stone", Blocks.TUFF).defaultBlockState();
    }

    public static BlockState aegisQuartzBlock() {
        return resolveBlock("aegis_quartz_block", Blocks.QUARTZ_BLOCK).defaultBlockState();
    }

    public static BlockState quartzRubble() {
        return resolveBlock("quartz_rubble", Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState aegisQuartzCluster(Direction facing) {
        BlockState st = resolveBlock("aegis_quartz_cluster", Blocks.AMETHYST_CLUSTER).defaultBlockState();
        if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, facing);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState sanguinePineLog(Direction.Axis axis) {
        BlockState st = resolveBlock("sanguine_pine_log", Blocks.CRIMSON_STEM).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState sanguinePineWood(Direction.Axis axis) {
        BlockState st = resolveBlock("sanguine_pine_wood", Blocks.CRIMSON_HYPHAE).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState sanguinePineLeaves() {
        BlockState st = resolveBlock("sanguine_pine_leaves", Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static boolean isWithinWriteWindow(ChunkPos center, int x, int z) {
        int minX = (center.x - 1) << 4;
        int maxX = ((center.x + 1) << 4) + 15;
        int minZ = (center.z - 1) << 4;
        int maxZ = ((center.z + 1) << 4) + 15;
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    public static boolean isLeafOrVinePath(String path) {
        return path.endsWith("_leaves")
                || path.contains("vine")
                || path.contains("tendril")
                || path.contains("beard_moss");
    }

    public static boolean isTreeOrStructureBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block b = state.getBlock();
        if (b instanceof LeavesBlock || b instanceof BaseEntityBlock
                || b instanceof StairBlock || b instanceof SlabBlock || b instanceof CrossCollisionBlock) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(b).getPath();
        return isLeafOrVinePath(path)
                || path.endsWith("_log")
                || path.endsWith("_wood")
                || path.endsWith("_stem")
                || path.endsWith("_hyphae")
                || path.contains("planks")
                || path.startsWith("sanguine_clay_")
                || path.contains("glass");
    }

    public static boolean isPassThrough(BlockState state) {
        if (state.isAir() || state.canBeReplaced()) {
            return true;
        }
        Block b = state.getBlock();
        if (b instanceof LeavesBlock || state.is(Blocks.SNOW)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(b).getPath();
        if (isLeafOrVinePath(path)) {
            return true;
        }
        return state.getCollisionShape(null, BlockPos.ZERO).isEmpty();
    }

    public static boolean isNaturalRidgeGround(BlockState state) {
        return state != null
                && !state.isAir()
                && state.getFluidState().isEmpty()
                && !isPassThrough(state)
                && !isTreeOrStructureBlock(state);
    }

    public static int findGroundYNear(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                      int x, int startY, int z, int upSearch, int downSearch) {
        if (!isWithinWriteWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int effectiveDown = downSearch;
        int probeY = Math.min(level.getMaxY() - 2, Math.max(level.getMinY() + 2, startY));
        cursor.set(x, probeY, z);
        BlockState probe = level.getBlockState(cursor);
        cursor.set(x, probeY - 1, z);
        BlockState probeBelow = level.getBlockState(cursor);
        if (isPassThrough(probe) || isTreeOrStructureBlock(probe)
                || isPassThrough(probeBelow) || isTreeOrStructureBlock(probeBelow)) {
            effectiveDown = Math.max(downSearch, 36);
        }

        int top = Math.min(level.getMaxY() - 2, startY + upSearch);
        int bot = Math.max(level.getMinY() + 2, startY - effectiveDown);
        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            BlockState below = level.getBlockState(cursor);
            if (!below.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isNaturalRidgeGround(below) && isPassThrough(above) && above.getFluidState().isEmpty()) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static void safeSetBlock(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                    int x, int y, int z, BlockState state) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, 2);
        }
    }

    public static void safeSetLeaf(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                   int x, int y, int z, BlockState leafState) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            cursor.set(x, y, z);
            if (isPassThrough(level.getBlockState(cursor))) {
                level.setBlock(cursor, leafState, 2);
            }
        }
    }

    public static void fillFoundationDown(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                          int x, int topY, int z, BlockState fill, BlockState cap, int maxDepth) {
        if (!isWithinWriteWindow(center, x, z) || topY <= level.getMinY() || topY >= level.getMaxY() - 1) {
            return;
        }
        cursor.set(x, topY, z);
        if (isTreeOrStructureBlock(level.getBlockState(cursor)) && !isTreeOrStructureBlock(cap)) {
            return;
        }
        safeSetBlock(level, center, cursor, x, topY, z, cap);
        for (int d = 1; d <= maxDepth; d++) {
            int y = topY - d;
            if (y <= level.getMinY()) {
                break;
            }
            cursor.set(x, y, z);
            BlockState cur = level.getBlockState(cursor);
            if (isTreeOrStructureBlock(cur)) {
                continue;
            }
            if (isPassThrough(cur) || !cur.getFluidState().isEmpty()) {
                level.setBlock(cursor, fill, 2);
            } else {
                break;
            }
        }
    }

    private static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    public static void tryPlaceFlora(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                     int x, int y, int z, String blockId) {
        if (!sparseGarnishPass(x, y, z)) {
            return;
        }
        tryPlaceFloraDirect(level, center, cursor, x, y, z, blockId);
    }

    public static void tryPlaceFloraDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                           int x, int y, int z, String blockId) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() || y >= level.getMaxY() - 1) {
            return;
        }
        BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, blockId))
                .ifPresent(b -> {
                    cursor.set(x, y, z);
                    BlockState here = level.getBlockState(cursor);
                    if (here.isAir() && here.getFluidState().isEmpty()) {
                        cursor.set(x, y - 1, z);
                        if (isNaturalRidgeGround(level.getBlockState(cursor))) {
                            BlockState st = b.defaultBlockState();
                            BlockPos targetPos = new BlockPos(x, y, z);
                            boolean ok;
                            try {
                                ok = st.canSurvive(level, targetPos);
                            } catch (IllegalStateException | LinkageError ignored) {
                                ok = true;
                            }
                            if (ok) {
                                level.setBlock(targetPos, st, 2);
                            }
                        }
                    }
                });
    }

    public static void tryPlaceTallFlora(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         int x, int y, int z, String blockId) {
        if (!sparseGarnishPass(x, y, z)) {
            return;
        }
        tryPlaceTallFloraDirect(level, center, cursor, x, y, z, blockId);
    }

    public static void tryPlaceTallFloraDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                               int x, int y, int z, String blockId) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() || y >= level.getMaxY() - 2) {
            return;
        }
        BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, blockId))
                .ifPresent(b -> {
                    cursor.set(x, y, z);
                    BlockState s0 = level.getBlockState(cursor);
                    cursor.set(x, y + 1, z);
                    BlockState s1 = level.getBlockState(cursor);
                    if (s0.isAir() && s0.getFluidState().isEmpty() && s1.isAir() && s1.getFluidState().isEmpty()) {
                        cursor.set(x, y - 1, z);
                        if (isNaturalRidgeGround(level.getBlockState(cursor))) {
                            BlockState lower = b.defaultBlockState();
                            BlockState upper = b.defaultBlockState();
                            if (lower.hasProperty(DoublePlantBlock.HALF)) {
                                lower = lower.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
                                upper = upper.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
                            }
                            BlockPos lowPos = new BlockPos(x, y, z);
                            boolean ok;
                            try {
                                ok = lower.canSurvive(level, lowPos);
                            } catch (IllegalStateException | LinkageError ignored) {
                                ok = true;
                            }
                            if (ok) {
                                level.setBlock(lowPos, lower, 2);
                                level.setBlock(lowPos.above(), upper, 2);
                            }
                        }
                    }
                });
    }

    /**
     * Places a 1-to-maxLen mixed-growth Sanguine Cliff-Tendril chain hanging downward into air
     * (`0..N-1` `sanguine_cliff_tendril_plant` body blocks + `1` `sanguine_cliff_tendril` end tip).
     */
    public static void tryHangMixedCliffTendril(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                RandomSource random, int x, int topHangY, int z, int length) {
        if (!sparseGarnishPass(x, topHangY, z)) {
            return;
        }
        if (!isWithinWriteWindow(center, x, z) || length < 1 || topHangY + 1 >= level.getMaxY()) {
            return;
        }
        var headOpt = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_cliff_tendril"));
        var bodyOpt = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_cliff_tendril_plant"));
        if (headOpt.isEmpty() || bodyOpt.isEmpty()) {
            return;
        }
        cursor.set(x, topHangY + 1, z);
        BlockState anchor = level.getBlockState(cursor);
        if (anchor.isAir() || !anchor.getFluidState().isEmpty() || anchor.canBeReplaced()) {
            return;
        }
        BlockPos topPos = new BlockPos(x, topHangY, z);
        boolean canHang;
        try {
            canHang = headOpt.get().defaultBlockState().canSurvive(level, topPos);
        } catch (IllegalStateException | LinkageError ignored) {
            canHang = anchor.isFaceSturdy(level, topPos.above(), Direction.DOWN)
                    || ddraig.net.entropica.block.trees.EchoFruitingLeavesHelper.isImplementedEntropicaHostLeaves(anchor);
        }
        if (!canHang) {
            return;
        }
        int actualLen = 0;
        for (int i = 0; i < length; i++) {
            int y = topHangY - i;
            if (y <= level.getMinY() + 2) {
                break;
            }
            cursor.set(x, y, z);
            if (!level.getBlockState(cursor).isAir()) {
                break;
            }
            actualLen++;
        }
        if (actualLen < 1) {
            return;
        }
        for (int i = 0; i < actualLen; i++) {
            int y = topHangY - i;
            boolean isTip = (i == actualLen - 1);
            BlockState st = (isTip ? headOpt.get() : bodyOpt.get()).defaultBlockState();
            if (st.hasProperty(BlockStateProperties.BERRIES)) {
                st = st.setValue(BlockStateProperties.BERRIES, random.nextFloat() < 0.35F);
            }
            safeSetBlock(level, center, cursor, x, y, z, st);
        }
    }
}
