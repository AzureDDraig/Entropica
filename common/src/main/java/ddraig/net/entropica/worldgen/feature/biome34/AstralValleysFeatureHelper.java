package ddraig.net.entropica.worldgen.feature.biome34;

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
 * {@code Star-Dew Beard-Moss} helpers for Biome #34 ({@code 3.34 Astral Valleys}).
 * Strictly {@code 0} stairs, slabs, fences, bricks, or lanterns in natural features!
 */
public final class AstralValleysFeatureHelper {

    private AstralValleysFeatureHelper() {}

    public static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }

    public static BlockState starSparkleGrass() {
        return resolveBlock("star_sparkle_grass_block", Blocks.GRASS_BLOCK).defaultBlockState();
    }

    public static BlockState starlitTaigaLoam() {
        return resolveBlock("starlit_taiga_loam", Blocks.PODZOL).defaultBlockState();
    }

    public static BlockState auroralFeatherMoss() {
        return resolveBlock("auroral_feather_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState astralMarble() {
        return resolveBlock("astral_marble", Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState astralImpactite() {
        return resolveBlock("astral_impactite", Blocks.DEEPSLATE).defaultBlockState();
    }

    public static BlockState buddingAstralImpactite() {
        return resolveBlock("budding_astral_impactite", Blocks.BUDDING_AMETHYST).defaultBlockState();
    }

    public static BlockState stardustCrystalBlock() {
        return resolveBlock("stardust_crystal_block", Blocks.AMETHYST_BLOCK).defaultBlockState();
    }

    public static BlockState stardustCrystalCluster(Direction facing) {
        BlockState st = resolveBlock("stardust_crystal_cluster", Blocks.AMETHYST_CLUSTER).defaultBlockState();
        if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, facing);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState astralPineLog(Direction.Axis axis) {
        BlockState st = resolveBlock("astral_pine_log", Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState astralPineWood(Direction.Axis axis) {
        BlockState st = resolveBlock("astral_pine_wood", Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState astralPineLeaves() {
        BlockState st = resolveBlock("astral_pine_leaves", Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState silverPineLog(Direction.Axis axis) {
        BlockState st = resolveBlock("silver_pine_log", Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState silverPineLeaves() {
        BlockState st = resolveBlock("silver_pine_leaves", Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState astralVeilWillowLog(Direction.Axis axis) {
        BlockState st = resolveBlock("astral_veil_willow_log", Blocks.OAK_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState astralVeilWillowLeaves() {
        BlockState st = resolveBlock("astral_veil_willow_leaves", Blocks.AZALEA_LEAVES).defaultBlockState();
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

    public static boolean isNaturalValleyGround(BlockState state) {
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
            if (isNaturalValleyGround(below) && isPassThrough(above) && above.getFluidState().isEmpty()) {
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
                        if (isNaturalValleyGround(level.getBlockState(cursor))) {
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
                    BlockState low = level.getBlockState(cursor);
                    cursor.set(x, y + 1, z);
                    BlockState up = level.getBlockState(cursor);
                    if (low.isAir() && low.getFluidState().isEmpty() && up.isAir() && up.getFluidState().isEmpty()) {
                        cursor.set(x, y - 1, z);
                        if (isNaturalValleyGround(level.getBlockState(cursor))) {
                            BlockState lowerState = b.defaultBlockState();
                            BlockState upperState = b.defaultBlockState();
                            if (lowerState.hasProperty(DoublePlantBlock.HALF)) {
                                lowerState = lowerState.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
                                upperState = upperState.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
                            }
                            BlockPos lowPos = new BlockPos(x, y, z);
                            boolean ok;
                            try {
                                ok = lowerState.canSurvive(level, lowPos);
                            } catch (IllegalStateException | LinkageError ignored) {
                                ok = true;
                            }
                            if (ok) {
                                level.setBlock(lowPos, lowerState, 2);
                                level.setBlock(lowPos.above(), upperState, 2);
                            }
                        }
                    }
                });
    }

    /**
     * Places a mixed-growth 2-block Glow-Berry-style {@code Star-Dew Beard-Moss} strand
     * ({@code 0..N-1} {@code star_dew_beard_moss_plant} body blocks + {@code 1} {@code star_dew_beard_moss} head tip).
     */
    public static void tryHangBeardMossStrand(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                              RandomSource random, int x, int topHangY, int z, int length) {
        if (!sparseGarnishPass(x, topHangY, z)) {
            return;
        }
        if (!isWithinWriteWindow(center, x, z) || length < 1 || topHangY + 1 >= level.getMaxY()) {
            return;
        }
        Block headBlock = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "star_dew_beard_moss")).orElse(null);
        Block bodyBlock = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "star_dew_beard_moss_plant")).orElse(null);
        if (headBlock == null || bodyBlock == null) {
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
            canHang = headBlock.defaultBlockState().canSurvive(level, topPos);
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
            BlockState st = level.getBlockState(cursor);
            if (st.isAir() && st.getFluidState().isEmpty()) {
                actualLen++;
            } else {
                break;
            }
        }
        if (actualLen <= 0) {
            return;
        }

        for (int i = 0; i < actualLen; i++) {
            int y = topHangY - i;
            boolean isTip = (i == actualLen - 1);
            boolean dewLit = random.nextFloat() < 0.35F;
            BlockState segState = (isTip ? headBlock : bodyBlock).defaultBlockState();
            if (segState.hasProperty(BlockStateProperties.BERRIES)) {
                segState = segState.setValue(BlockStateProperties.BERRIES, dewLit);
            }
            cursor.set(x, y, z);
            level.setBlock(cursor, segState, 2);
        }
    }
}
