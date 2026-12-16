package ddraig.net.entropica.worldgen.feature.biome36;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;

import java.lang.reflect.Proxy;
import java.util.Optional;

/**
 * Shared pure-cube block resolvers, subterranean floor and ceiling scanners, write-window bounds checks,
 * and sparse garnish helpers for Biome #36 ({@code 3.36 Cold Abyssal Chasm} — Overworld Caves).
 * Uses strictly natural full cubes, logs, ice, water, magma/soul sand, and chasm flora.
 */
public final class Biome36FeatureHelper {

    public static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private Biome36FeatureHelper() {}

    public static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }

    public static BlockState deepSeaSlate() {
        return resolveBlock("deep_sea_slate", Blocks.DEEPSLATE).defaultBlockState();
    }

    public static BlockState abyssalChasmMoss() {
        return resolveBlock("abyssal_chasm_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState barrowMoss() {
        return resolveBlock("barrow_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState barrowMossCarpet() {
        return resolveBlock("barrow_moss_carpet", Blocks.MOSS_CARPET).defaultBlockState();
    }

    public static BlockState abyssalLichen(Direction attachFace, boolean waterlogged) {
        Block block = resolveBlock("abyssal_lichen", Blocks.GLOW_LICHEN);
        BlockState state = block.defaultBlockState();
        for (Direction dir : Direction.values()) {
            BooleanProperty faceProp = MultifaceBlock.getFaceProperty(dir);
            if (state.hasProperty(faceProp)) {
                state = state.setValue(faceProp, false);
            }
        }
        BooleanProperty targetProp = MultifaceBlock.getFaceProperty(attachFace);
        if (state.hasProperty(targetProp)) {
            state = state.setValue(targetProp, true);
        } else if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, attachFace.getOpposite());
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        }
        return state;
    }

    public static BlockState hadalBellAnemone(boolean waterlogged) {
        Optional<Block> opt = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "hadal_bell_anemone"));
        Block block = opt.orElse(waterlogged ? Blocks.SEA_PICKLE : Blocks.BLUE_ORCHID);
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        }
        return state;
    }

    public static BlockState barrowPineLog(Direction.Axis axis) {
        BlockState st = resolveBlock("barrow_pine_log", Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState barrowPineWood(Direction.Axis axis) {
        BlockState st = resolveBlock("barrow_pine_wood", Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState barrowPineLeaves() {
        BlockState st = resolveBlock("barrow_pine_leaves", Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState abyssalLanternCapStem(Direction.Axis axis) {
        BlockState st = resolveBlock("abyssal_lantern_cap_stem", Blocks.CRIMSON_STEM).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState abyssalLanternCapHyphae(Direction.Axis axis) {
        BlockState st = resolveBlock("abyssal_lantern_cap_hyphae", Blocks.CRIMSON_HYPHAE).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState abyssalLanternCapBlock() {
        return resolveBlock("abyssal_lantern_cap_block", Blocks.WARPED_WART_BLOCK).defaultBlockState();
    }

    public static BlockState abyssalLanternCapGillBlock() {
        return resolveBlock("abyssal_lantern_cap_gill_block", Blocks.SHROOMLIGHT).defaultBlockState();
    }

    public static BlockState abyssalLanternCapPoreBlock() {
        return resolveBlock("abyssal_lantern_cap_pore_block", Blocks.MUSHROOM_STEM).defaultBlockState();
    }

    public static BlockState abyssalLanternCapMushroom() {
        return resolveBlock("abyssal_lantern_cap_mushroom", Blocks.WARPED_FUNGUS).defaultBlockState();
    }

    public static BlockState rimeCapMushroom() {
        return resolveBlock("rime_cap_mushroom", Blocks.BROWN_MUSHROOM).defaultBlockState();
    }

    public static BlockState silverStarFern() {
        return resolveBlock("silver_star_fern", Blocks.FERN).defaultBlockState();
    }

    public static BlockState bismuthOre() {
        return resolveBlock("bismuth_ore", Blocks.DEEPSLATE_DIAMOND_ORE).defaultBlockState();
    }

    public static BlockState basalt(Direction.Axis axis) {
        return Blocks.BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState polishedBasalt(Direction.Axis axis) {
        return Blocks.POLISHED_BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static boolean isWithinWriteWindow(ChunkPos center, int x, int z) {
        int minX = (center.x - 1) << 4;
        int maxX = ((center.x + 1) << 4) + 15;
        int minZ = (center.z - 1) << 4;
        int maxZ = ((center.z + 1) << 4) + 15;
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    public static boolean isHeadlessTestLevel(WorldGenLevel level) {
        return level != null && (Proxy.isProxyClass(level.getClass()) || level.getLevel() == null);
    }

    public static boolean isLeafOrVinePath(String path) {
        return path.endsWith("_leaves")
                || path.contains("vine")
                || path.contains("tendril")
                || path.contains("weeproot")
                || path.contains("lichen");
    }

    public static boolean isTreeOrStructureBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block b = state.getBlock();
        if (b instanceof LeavesBlock || b instanceof BaseEntityBlock || b instanceof CrossCollisionBlock) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(b).getPath();
        return isLeafOrVinePath(path)
                || path.endsWith("_log")
                || path.endsWith("_wood")
                || path.endsWith("_stem")
                || path.endsWith("_hyphae")
                || path.contains("lantern_cap")
                || path.contains("planks")
                || path.contains("glass")
                || path.endsWith("_stairs")
                || path.endsWith("_slab")
                || path.endsWith("_wall");
    }

    public static boolean isPassThrough(BlockState state) {
        if (state == null || state.isAir() || state.canBeReplaced()) {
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
        try {
            return state.getCollisionShape(null, BlockPos.ZERO).isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isPassThroughDry(BlockState state) {
        return state != null && state.getFluidState().isEmpty() && isPassThrough(state);
    }

    public static boolean isPassThroughOrWater(BlockState state) {
        if (state == null) {
            return false;
        }
        if (state.is(Blocks.WATER) || state.getFluidState().is(Fluids.WATER)) {
            return true;
        }
        return state.getFluidState().isEmpty() && isPassThrough(state);
    }

    public static boolean isNaturalCaveGround(BlockState state) {
        return state != null
                && !state.isAir()
                && state.getFluidState().isEmpty()
                && !isPassThrough(state)
                && !isTreeOrStructureBlock(state);
    }

    public static boolean isClearOfCaveWall(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                            int x, int y, int z) {
        if (y <= level.getMinY() + 1 || y >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(x, y, z);
        if (isNaturalCaveGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y - 1, z);
        if (isNaturalCaveGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y + 1, z);
        return !isNaturalCaveGround(level.getBlockState(cursor));
    }

    public static int measureVerticalClearance(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                               int x, int groundY, int z, int maxCheck) {
        int clear = 0;
        for (int dy = 1; dy <= maxCheck; dy++) {
            int y = groundY + dy;
            if (y >= level.getMaxY() - 2) {
                break;
            }
            cursor.set(x, y, z);
            if (isPassThroughDry(level.getBlockState(cursor))) {
                clear++;
            } else {
                break;
            }
        }
        return clear;
    }

    public static int findCaveFloorYNear(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         int x, int startY, int z) {
        return findCaveFloorYNear(level, center, cursor, x, startY, z, 14, 18);
    }

    /**
     * Scans vertically around {@code startY} (clamped to level bounds so both subterranean caves at
     * {@code Y = -52..28} and headless unit-test platforms around {@code origin.getY()} are found),
     * with a subterranean {@code baseY <= 36} fallback if {@code startY} was high in open air.
     */
    public static int findCaveFloorYNear(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         int x, int startY, int z, int upSearch, int downSearch) {
        if (!isWithinWriteWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int found = scanDryFloorWindow(level, cursor, x, startY, z, upSearch, downSearch);
        if (found != Integer.MIN_VALUE) {
            return found;
        }
        int baseY = Mth.clamp(startY, level.getMinY() + 8, 36);
        if (baseY != startY) {
            return scanDryFloorWindow(level, cursor, x, baseY, z, 14, 18);
        }
        return Integer.MIN_VALUE;
    }

    private static int scanDryFloorWindow(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                          int x, int anchorY, int z, int upSearch, int downSearch) {
        int top = Math.min(level.getMaxY() - 4, anchorY + upSearch);
        int bot = Math.max(level.getMinY() + 2, anchorY - downSearch);
        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            BlockState below = level.getBlockState(cursor);
            if (!isNaturalCaveGround(below)) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isPassThroughDry(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static int findCaveFloorDryOrWaterYNear(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                   int x, int startY, int z, int upSearch, int downSearch) {
        if (!isWithinWriteWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int found = scanDryOrWaterFloorWindow(level, cursor, x, startY, z, upSearch, downSearch);
        if (found != Integer.MIN_VALUE) {
            return found;
        }
        int baseY = Mth.clamp(startY, level.getMinY() + 8, 36);
        if (baseY != startY) {
            return scanDryOrWaterFloorWindow(level, cursor, x, baseY, z, 14, 18);
        }
        return Integer.MIN_VALUE;
    }

    private static int scanDryOrWaterFloorWindow(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                                 int x, int anchorY, int z, int upSearch, int downSearch) {
        int top = Math.min(level.getMaxY() - 4, anchorY + upSearch);
        int bot = Math.max(level.getMinY() + 2, anchorY - downSearch);
        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            BlockState below = level.getBlockState(cursor);
            if (!isNaturalCaveGround(below)) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isPassThroughOrWater(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    /**
     * Scans upward then downward near {@code startY} for a solid natural cave ceiling block at {@code y}
     * with open air (or water) immediately below at {@code y - 1}.
     */
    public static int findCaveCeilingYNear(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                           int x, int startY, int z, int upSearch, int downSearch) {
        if (!isWithinWriteWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int found = scanCeilingWindow(level, cursor, x, startY, z, upSearch, downSearch);
        if (found != Integer.MIN_VALUE) {
            return found;
        }
        int baseY = Mth.clamp(startY, level.getMinY() + 8, 36);
        if (baseY != startY) {
            return scanCeilingWindow(level, cursor, x, baseY, z, 14, 18);
        }
        return Integer.MIN_VALUE;
    }

    private static int scanCeilingWindow(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                         int x, int anchorY, int z, int upSearch, int downSearch) {
        int minCeil = level.getMinY() + 6;
        int maxCeil = level.getMaxY() - 4;
        int mid = Mth.clamp(anchorY, minCeil, maxCeil);
        int top = Math.min(maxCeil, anchorY + upSearch);
        int bot = Math.max(minCeil, anchorY - downSearch);

        for (int y = mid; y <= top; y++) {
            if (isCeilingAt(level, cursor, x, y, z)) {
                return y;
            }
        }
        for (int y = mid - 1; y >= bot; y--) {
            if (isCeilingAt(level, cursor, x, y, z)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private static boolean isCeilingAt(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int y, int z) {
        cursor.set(x, y, z);
        if (!isNaturalCaveGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        return isPassThroughDry(below);
    }

    public static void safeSetBlock(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                    int x, int y, int z, BlockState state) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, UPDATE_FLAGS);
        }
    }

    public static void safeSetSoft(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                   int x, int y, int z, BlockState state) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            cursor.set(x, y, z);
            if (isPassThroughDry(level.getBlockState(cursor))) {
                level.setBlock(cursor, state, UPDATE_FLAGS);
            }
        }
    }

    public static void safeSetCaveLeaf(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                       int x, int y, int z, BlockState leafState) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            if (!isClearOfCaveWall(level, cursor, x, y, z)) {
                return;
            }
            cursor.set(x, y, z);
            if (isPassThroughDry(level.getBlockState(cursor))) {
                level.setBlock(cursor, leafState, UPDATE_FLAGS);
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
                level.setBlock(cursor, fill, UPDATE_FLAGS);
            } else {
                break;
            }
        }
    }

    public static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    public static void tryPlaceCaveFlora(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         int x, int y, int z, String blockId) {
        if (!sparseGarnishPass(x, y, z)) {
            return;
        }
        tryPlaceCaveFloraDirect(level, center, cursor, x, y, z, blockId);
    }

    public static boolean tryPlaceCaveFloraDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                  int x, int y, int z, String blockId) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return false;
        }
        cursor.set(x, y - 1, z);
        if (!isNaturalCaveGround(level.getBlockState(cursor))) {
            return false;
        }
        Block fallback = switch (blockId) {
            case "rime_cap_mushroom" -> Blocks.BROWN_MUSHROOM;
            case "abyssal_lantern_cap_mushroom" -> Blocks.WARPED_FUNGUS;
            case "barrow_moss_carpet" -> Blocks.MOSS_CARPET;
            default -> Blocks.FERN;
        };
        Block block = resolveBlock(blockId, fallback);
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        BlockPos targetPos = new BlockPos(x, y, z);
        try {
            if (!st.canSurvive(level, targetPos)) {
                return false;
            }
        } catch (IllegalStateException | LinkageError ignored) {
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, st, UPDATE_FLAGS);
        return true;
    }

    public static void tryPlaceAnemone(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                       int x, int y, int z, boolean waterlogged) {
        if (!sparseGarnishPass(x, y, z)) {
            return;
        }
        tryPlaceAnemoneDirect(level, center, cursor, x, y, z, waterlogged);
    }

    public static boolean tryPlaceAnemoneDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                int x, int y, int z, boolean waterlogged) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        if (waterlogged) {
            if (!here.is(Blocks.WATER) && !here.getFluidState().is(Fluids.WATER)) {
                return false;
            }
        } else if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return false;
        }
        cursor.set(x, y - 1, z);
        if (!isNaturalCaveGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, hadalBellAnemone(waterlogged), UPDATE_FLAGS);
        return true;
    }

    public static void tryPlaceLichen(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                      int x, int y, int z, Direction attachFace) {
        if (!sparseGarnishPass(x, y, z)) {
            return;
        }
        cursor.set(x, y, z);
        boolean inWater = level.getBlockState(cursor).getFluidState().is(Fluids.WATER);
        tryPlaceLichenDirect(level, center, cursor, x, y, z, attachFace, inWater);
    }

    public static boolean tryPlaceLichenDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                               int x, int y, int z, Direction attachFace, boolean waterlogged) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        int sx = x + attachFace.getStepX();
        int sy = y + attachFace.getStepY();
        int sz = z + attachFace.getStepZ();
        if (!isWithinWriteWindow(center, sx, sz) || sy <= level.getMinY() || sy >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(sx, sy, sz);
        if (!isNaturalCaveGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        if (waterlogged) {
            if (!existing.is(Blocks.WATER) && !existing.getFluidState().is(Fluids.WATER)) {
                return false;
            }
        } else if (!existing.isAir() || !existing.getFluidState().isEmpty()) {
            return false;
        }
        level.setBlock(cursor, abyssalLichen(attachFace, waterlogged), UPDATE_FLAGS);
        return true;
    }

    /**
     * Hangs a 2-block {@code abyss_rime_tendril} strand ({@code 0..N-1} {@code abyss_rime_tendril_plant}
     * body segments above + {@code 1} {@code abyss_rime_tendril} head tip at bottom), gated by
     * {@link #sparseGarnishPass(int, int, int)}.
     */
    public static void tryHangTendril(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                      RandomSource random, int x, int topHangY, int z, int length) {
        if (!sparseGarnishPass(x, topHangY, z)) {
            return;
        }
        tryHangTendrilDirect(level, center, cursor, random, x, topHangY, z, length);
    }

    public static int tryHangTendrilDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                           RandomSource random, int x, int topHangY, int z, int length) {
        if (!isWithinWriteWindow(center, x, z) || length < 1 || topHangY + 1 >= level.getMaxY()) {
            return 0;
        }
        cursor.set(x, topHangY + 1, z);
        BlockState anchor = level.getBlockState(cursor);
        if (anchor.isAir() || !anchor.getFluidState().isEmpty() || anchor.canBeReplaced()
                || (!ddraig.net.entropica.block.EntropicaFloraGroundHelper.isLeavesBlock(anchor) && isPassThrough(anchor))) {
            return 0;
        }

        Block headBlock = resolveBlock("abyss_rime_tendril", resolveBlock("abyssal_weeproot", Blocks.CAVE_VINES));
        Block bodyBlock = resolveBlock("abyss_rime_tendril_plant", resolveBlock("abyssal_weeproot_plant", Blocks.CAVE_VINES_PLANT));
        try {
            if (!headBlock.defaultBlockState().canSurvive(level, new BlockPos(x, topHangY, z))) {
                return 0;
            }
        } catch (IllegalStateException | LinkageError ignored) {
        }
        boolean supportsWater = headBlock.defaultBlockState().hasProperty(BlockStateProperties.WATERLOGGED)
                && bodyBlock.defaultBlockState().hasProperty(BlockStateProperties.WATERLOGGED);

        int actualLen = 0;
        for (int i = 0; i < length; i++) {
            int y = topHangY - i;
            if (y <= level.getMinY() + 2) {
                break;
            }
            cursor.set(x, y, z);
            BlockState st = level.getBlockState(cursor);
            boolean inWater = st.is(Blocks.WATER) || st.getFluidState().is(Fluids.WATER);
            if ((st.isAir() && st.getFluidState().isEmpty()) || (inWater && supportsWater)) {
                actualLen++;
            } else {
                break;
            }
        }
        if (actualLen <= 0) {
            return 0;
        }

        for (int i = 0; i < actualLen; i++) {
            int y = topHangY - i;
            cursor.set(x, y, z);
            BlockState existing = level.getBlockState(cursor);
            boolean inWater = existing.is(Blocks.WATER) || existing.getFluidState().is(Fluids.WATER);
            boolean isTip = (i == actualLen - 1);
            boolean berries = random.nextInt(3) == 0;

            BlockState segState = (isTip ? headBlock : bodyBlock).defaultBlockState();
            if (segState.hasProperty(BlockStateProperties.BERRIES)) {
                segState = segState.setValue(BlockStateProperties.BERRIES, berries);
            }
            if (segState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                segState = segState.setValue(BlockStateProperties.WATERLOGGED, inWater);
            }
            level.setBlock(cursor, segState, UPDATE_FLAGS);
        }
        return actualLen;
    }

    public static void tryHangWeeproot(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                       RandomSource random, int x, int topHangY, int z, int length) {
        if (!sparseGarnishPass(x, topHangY, z)) {
            return;
        }
        tryHangWeeprootDirect(level, center, cursor, random, x, topHangY, z, length);
    }

    public static int tryHangWeeprootDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                            RandomSource random, int x, int topHangY, int z, int length) {
        if (!isWithinWriteWindow(center, x, z) || length < 1 || topHangY + 1 >= level.getMaxY()) {
            return 0;
        }
        cursor.set(x, topHangY + 1, z);
        BlockState anchor = level.getBlockState(cursor);
        if (anchor.isAir() || !anchor.getFluidState().isEmpty() || anchor.canBeReplaced()
                || (!ddraig.net.entropica.block.EntropicaFloraGroundHelper.isLeavesBlock(anchor) && isPassThrough(anchor))) {
            return 0;
        }

        Block headBlock = resolveBlock("abyssal_weeproot", Blocks.WEEPING_VINES);
        Block bodyBlock = resolveBlock("abyssal_weeproot_plant", Blocks.WEEPING_VINES_PLANT);
        try {
            if (!headBlock.defaultBlockState().canSurvive(level, new BlockPos(x, topHangY, z))) {
                return 0;
            }
        } catch (IllegalStateException | LinkageError ignored) {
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
            return 0;
        }

        for (int i = 0; i < actualLen; i++) {
            int y = topHangY - i;
            boolean isTip = (i == actualLen - 1);
            BlockState segState = (isTip ? headBlock : bodyBlock).defaultBlockState();
            if (segState.hasProperty(BlockStateProperties.BERRIES)) {
                segState = segState.setValue(BlockStateProperties.BERRIES, random.nextInt(3) == 0);
            }
            cursor.set(x, y, z);
            level.setBlock(cursor, segState, UPDATE_FLAGS);
        }
        return actualLen;
    }
}
