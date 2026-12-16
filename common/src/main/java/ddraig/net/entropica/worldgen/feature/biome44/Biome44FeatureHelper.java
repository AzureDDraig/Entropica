package ddraig.net.entropica.worldgen.feature.biome44;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.MateriaEchoFruitBlock;
import ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;

import java.lang.reflect.Proxy;

/**
 * Shared pure-cube, headless-safe worldgen helper for Biome #44
 * ({@code 4.44 Storm-Swept Plains}).
 * Enforces strict ground-only tree placement, overhead canopy anti-stacking,
 * horizontal sideways fallen trunks, pure-cube landforms, and sparse walkable flora.
 */
public final class Biome44FeatureHelper {

    public static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private Biome44FeatureHelper() {}

    public static Block resolveBlock(String path, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path);
        Block resolved = BuiltInRegistries.BLOCK.getValue(id);
        if (resolved != null && resolved != Blocks.AIR) {
            return resolved;
        }
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    public static BlockState overgrownStone() {
        return resolveBlock("overgrown_stone", Blocks.MOSSY_COBBLESTONE).defaultBlockState();
    }

    public static BlockState fulguriteGravelGlass() {
        return resolveBlock("fulgurite_gravel_glass", Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState chargedFulgurite() {
        return resolveBlock("charged_fulgurite", Blocks.ANDESITE).defaultBlockState();
    }

    public static BlockState windShearedFulgurite() {
        return resolveBlock("wind_sheared_fulgurite", Blocks.ANDESITE).defaultBlockState();
    }

    public static BlockState fulguriteBlock() {
        return resolveBlock("fulgurite_block", Blocks.ANDESITE).defaultBlockState();
    }

    public static BlockState zephyrUpdraftGrate() {
        BlockState st = resolveBlock("zephyr_updraft_grate", Blocks.ANDESITE).defaultBlockState();
        if (st.hasProperty(BlockStateProperties.POWERED)) {
            st = st.setValue(BlockStateProperties.POWERED, false);
        }
        return st;
    }

    public static BlockState axisLog(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            return st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return st;
    }

    public static BlockState oakLog(Direction.Axis axis) {
        return axisLog(Blocks.OAK_LOG, axis);
    }

    public static BlockState zephyrAshLog(Direction.Axis axis) {
        return axisLog(resolveBlock("zephyr_ash_log", Blocks.OAK_LOG), axis);
    }

    public static BlockState fulguritePineLog(Direction.Axis axis) {
        return axisLog(resolveBlock("fulgurite_pine_log", Blocks.OAK_LOG), axis);
    }

    public static BlockState persistentLeaves(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState oakLeaves() {
        return persistentLeaves(Blocks.OAK_LEAVES);
    }

    public static BlockState zephyrAshLeaves() {
        return persistentLeaves(resolveBlock("zephyr_ash_leaves", Blocks.OAK_LEAVES));
    }

    public static BlockState fulguritePineLeaves() {
        return persistentLeaves(resolveBlock("fulgurite_pine_leaves", Blocks.OAK_LEAVES));
    }

    public static BlockState fulguriteReed() {
        return dryFloraState(resolveBlock("fulgurite_reed", Blocks.SUGAR_CANE));
    }

    public static BlockState staticSpearGrass() {
        return dryFloraState(resolveBlock("static_spear_grass", Blocks.SHORT_GRASS));
    }

    public static BlockState galeThistle() {
        return dryFloraState(resolveBlock("gale_thistle", Blocks.DANDELION));
    }

    public static BlockState galeBloomDandelion() {
        return dryFloraState(resolveBlock("gale_bloom_dandelion", Blocks.DANDELION));
    }

    public static BlockState zephyrGlassGrass() {
        return dryFloraState(resolveBlock("zephyr_glass_grass", Blocks.SHORT_GRASS));
    }

    private static BlockState dryFloraState(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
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

    public static boolean isHeadlessTestLevel(WorldGenLevel level) {
        return level != null && (Proxy.isProxyClass(level.getClass()) || level.getLevel() == null);
    }

    public static boolean isFloraOrReplaceable(BlockState state) {
        if (state == null || state.isAir() || state.canBeReplaced()) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "fulgurite_reed".equals(path)
                || "static_spear_grass".equals(path)
                || "gale_thistle".equals(path)
                || "gale_bloom_dandelion".equals(path)
                || "zephyr_glass_grass".equals(path)
                || "materia_echo_fruit".equals(path);
    }

    public static boolean isDryReplaceable(BlockState state) {
        return state != null && state.getFluidState().isEmpty() && isFloraOrReplaceable(state);
    }

    public static boolean isPrairieFloraSoil(BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (PonderosaSpireAmberPineFeature.isLeavesOrCapBlock(state)
                || PonderosaSpireAmberPineFeature.isTreeTrunkBlock(state)) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.CLAY)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("overgrown_stone".equals(path) || path.startsWith("overgrown_") || path.endsWith("_turf")) {
            return true;
        }
        try {
            return state.is(BlockTags.DIRT);
        } catch (IllegalStateException | LinkageError ignored) {
            return false;
        }
    }

    public static boolean isPrairieGround(BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (PonderosaSpireAmberPineFeature.isLeavesOrCapBlock(state)
                || PonderosaSpireAmberPineFeature.isTreeTrunkBlock(state)
                || isFloraOrReplaceable(state)) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("zephyr_updraft_grate".equals(path)) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.STONE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.MOSSY_COBBLESTONE)
                || "overgrown_stone".equals(path)
                || "fulgurite_gravel_glass".equals(path)
                || "fulgurite_block".equals(path)
                || "wind_sheared_fulgurite".equals(path)
                || "charged_fulgurite".equals(path)) {
            return true;
        }
        return PonderosaSpireAmberPineFeature.isSoilOrRockBase(state);
    }

    /**
     * Strict overhead canopy, trunk, fluid, and structure anti-stacking validation
     * delegating to {@link PonderosaSpireAmberPineFeature#hasWorldgenTreeConflictOverhead}
     * plus an explicit scan above {@code aboveGroundPos} so trees never stack or spawn under roofs.
     */
    public static boolean hasOverheadCanopyOrTrunkConflict(
            WorldGenLevel level, BlockPos aboveGroundPos, ChunkPos center, BlockPos.MutableBlockPos cursor
    ) {
        int x = aboveGroundPos.getX();
        int groundY = aboveGroundPos.getY() - 1;
        int z = aboveGroundPos.getZ();
        if (PonderosaSpireAmberPineFeature.hasWorldgenTreeConflictOverhead(level, center, cursor, x, groundY, z)) {
            return true;
        }
        int maxCheckY = Math.min(level.getMaxY() - 2, groundY + 22);
        for (int cy = groundY + 1; cy <= maxCheckY; cy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int px = x + dx;
                    int pz = z + dz;
                    if (!isWithinWriteWindow(center, px, pz)) {
                        continue;
                    }
                    cursor.set(px, cy, pz);
                    BlockState st = level.getBlockState(cursor);
                    if (st.isAir()) {
                        continue;
                    }
                    if (!st.getFluidState().isEmpty()
                            || PonderosaSpireAmberPineFeature.isTreeTrunkBlock(st)
                            || (!PonderosaSpireAmberPineFeature.isLeavesOrCapBlock(st)
                                && PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(st))) {
                        return true;
                    }
                    if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1 && PonderosaSpireAmberPineFeature.isLeavesOrCapBlock(st)) {
                        return true;
                    }
                    String path = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
                    if ("zephyr_updraft_grate".equals(path)
                            || "wind_sheared_fulgurite".equals(path)
                            || "charged_fulgurite".equals(path)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Finds strict natural soil ground for trees, rejecting leaves, logs, water, bare rock, roofs,
     * and any column with an overhead canopy or trunk conflict.
     */
    public static int findStrictTreeGroundY(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int startY, int z
    ) {
        if (!isWithinWriteWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int clampedRef = Math.min(level.getMaxY() - 3, Math.max(level.getMinY() + 2, startY));
        cursor.set(x, clampedRef, z);
        BlockState atRef = level.getBlockState(cursor);
        if (!atRef.getFluidState().isEmpty()
                || PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(atRef)) {
            return Integer.MIN_VALUE;
        }
        cursor.set(x, clampedRef - 1, z);
        BlockState belowRef = level.getBlockState(cursor);
        if (!belowRef.getFluidState().isEmpty()
                || PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(belowRef)) {
            return Integer.MIN_VALUE;
        }

        int top = Math.min(level.getMaxY() - 3, startY + 3);
        int bot = Math.max(level.getMinY() + 2, startY - 5);
        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            BlockState ground = level.getBlockState(cursor);
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (!ground.getFluidState().isEmpty() || !above.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE;
            }
            if (PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(ground)) {
                return Integer.MIN_VALUE;
            }
            if (PonderosaSpireAmberPineFeature.isNaturalSoilOnly(ground)
                    && PonderosaSpireAmberPineFeature.isStrictSurfaceAboveGround(above, false)) {
                BlockPos groundPos = new BlockPos(x, y, z);
                if (!hasOverheadCanopyOrTrunkConflict(level, groundPos.above(), center, cursor)) {
                    return y;
                }
                return Integer.MIN_VALUE;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static int findPrairieGroundYNear(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int startY, int z, int upSearch, int downSearch
    ) {
        if (!isWithinWriteWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int top = Math.min(level.getMaxY() - 3, startY + upSearch);
        int bot = Math.max(level.getMinY() + 2, startY - downSearch);
        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            BlockState below = level.getBlockState(cursor);
            if (!below.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE;
            }
            if (PonderosaSpireAmberPineFeature.isLeavesOrCapBlock(below)) {
                continue;
            }
            if (PonderosaSpireAmberPineFeature.isTreeTrunkBlock(below)) {
                return Integer.MIN_VALUE;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isPrairieGround(below) && isDryReplaceable(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static void safeSetBlock(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState state
    ) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, UPDATE_FLAGS);
        }
    }

    public static void safeSetSoft(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState state
    ) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            cursor.set(x, y, z);
            if (isDryReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, state, UPDATE_FLAGS);
            }
        }
    }

    public static void safeSetLeaf(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState leafState
    ) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() + 1 && y < level.getMaxY() - 1) {
            cursor.set(x, y - 1, z);
            if (isPrairieGround(level.getBlockState(cursor))) {
                return;
            }
            cursor.set(x, y, z);
            if (isDryReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, leafState, UPDATE_FLAGS);
            }
        }
    }

    public static void fillFoundationDown(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int topY, int z, BlockState fill, BlockState cap, int maxDepth
    ) {
        if (!isWithinWriteWindow(center, x, z) || topY <= level.getMinY() || topY >= level.getMaxY() - 1) {
            return;
        }
        cursor.set(x, topY, z);
        BlockState existingTop = level.getBlockState(cursor);
        if (PonderosaSpireAmberPineFeature.isTreeTrunkBlock(existingTop)) {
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
            if (isFloraOrReplaceable(cur) || !cur.getFluidState().isEmpty()) {
                level.setBlock(cursor, fill, UPDATE_FLAGS);
            } else {
                break;
            }
        }
    }

    /**
     * Places {@link Blocks#GRAVEL} backed underneath by solid {@link Blocks#ANDESITE}
     * so gravity gravel never collapses into caves or overhangs.
     */
    public static void placeSupportedGravel(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
    ) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 2 || y >= level.getMaxY() - 1) {
            return;
        }
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (isFloraOrReplaceable(below) || !below.getFluidState().isEmpty()) {
            safeSetBlock(level, center, cursor, x, y - 1, z, andesite);
        }
        for (int d = 2; d <= 4; d++) {
            int by = y - d;
            if (by <= level.getMinY()) {
                break;
            }
            cursor.set(x, by, z);
            BlockState cur = level.getBlockState(cursor);
            if (isFloraOrReplaceable(cur) || !cur.getFluidState().isEmpty()) {
                level.setBlock(cursor, andesite, UPDATE_FLAGS);
            } else {
                break;
            }
        }
        safeSetBlock(level, center, cursor, x, y, z, Blocks.GRAVEL.defaultBlockState());
    }

    /**
     * Rare {@code 1-in-18} hanging {@code entropica:materia_echo_fruit} under open Oak or Zephyr-Ash leaves.
     */
    public static void tryPlaceRareEchoFruit(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int crownX, int crownY, int crownZ, RandomSource random
    ) {
        if (random.nextInt(18) != 0) {
            return;
        }
        ResourceLocation fruitId = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "materia_echo_fruit");
        Block fruitBlock = BuiltInRegistries.BLOCK.getOptional(fruitId).orElse(null);
        if (fruitBlock == null || fruitBlock == Blocks.AIR) {
            return;
        }
        for (int attempt = 0; attempt < 18; attempt++) {
            int lx = crownX + random.nextInt(7) - 3;
            int ly = crownY + random.nextInt(5) - 2;
            int lz = crownZ + random.nextInt(7) - 3;
            if (!isWithinWriteWindow(center, lx, lz) || ly <= level.getMinY() + 3 || ly >= level.getMaxY() - 2) {
                continue;
            }
            cursor.set(lx, ly, lz);
            BlockState leaf = level.getBlockState(cursor);
            if (!(leaf.getBlock() instanceof LeavesBlock)) {
                continue;
            }
            cursor.set(lx, ly - 1, lz);
            BlockState below = level.getBlockState(cursor);
            if (below.isAir() && below.getFluidState().isEmpty()) {
                BlockState fruitState = fruitBlock.defaultBlockState();
                if (fruitState.hasProperty(MateriaEchoFruitBlock.AGE)) {
                    fruitState = fruitState.setValue(MateriaEchoFruitBlock.AGE, random.nextInt(3));
                }
                level.setBlock(cursor, fruitState, UPDATE_FLAGS);
                return;
            }
        }
    }

    public static boolean tryPlaceStaticSpearGrass(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
    ) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return false;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isPrairieGround(below)) {
            return false;
        }
        BlockState spear = staticSpearGrass();
        if (!isHeadlessTestLevel(level)) {
            BlockPos pos = new BlockPos(x, y, z);
            boolean ok;
            try {
                ok = spear.canSurvive(level, pos);
            } catch (Throwable ignored) {
                ok = false;
            }
            if (!ok) {
                return false;
            }
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, spear, UPDATE_FLAGS);
        return true;
    }

    public static boolean tryPlacePrairieFlower(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState flowerState
    ) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return false;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isPrairieFloraSoil(below)) {
            return false;
        }
        if (!isHeadlessTestLevel(level)) {
            BlockPos pos = new BlockPos(x, y, z);
            boolean ok;
            try {
                ok = flowerState.canSurvive(level, pos);
            } catch (Throwable ignored) {
                ok = false;
            }
            if (!ok) {
                return false;
            }
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, flowerState, UPDATE_FLAGS);
        return true;
    }

    public static boolean tryPlaceZephyrGlassGrass(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
    ) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return false;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isPrairieFloraSoil(below)) {
            return false;
        }
        BlockState grassState = zephyrGlassGrass();
        if (!isHeadlessTestLevel(level)) {
            BlockPos pos = new BlockPos(x, y, z);
            boolean ok;
            try {
                ok = grassState.canSurvive(level, pos);
            } catch (Throwable ignored) {
                ok = false;
            }
            if (!ok) {
                safeSetBlock(level, center, cursor, x, y - 1, z, Blocks.GRASS_BLOCK.defaultBlockState());
            }
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, grassState, UPDATE_FLAGS);
        return true;
    }

    public static boolean bordersWaterAt(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int soilY, int z
    ) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int nx = x + dir.getStepX();
            int nz = z + dir.getStepZ();
            if (!isWithinWriteWindow(center, nx, nz)) {
                continue;
            }
            cursor.set(nx, soilY, nz);
            BlockState adj = level.getBlockState(cursor);
            if (adj.is(Blocks.WATER) || adj.getFluidState().is(Fluids.WATER)) {
                return true;
            }
        }
        return false;
    }

    public static int tryPlaceFulguriteReed(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, int height
    ) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 4 || height < 1) {
            return 0;
        }
        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return 0;
        }
        if (!bordersWaterAt(level, center, cursor, x, y - 1, z)) {
            return 0;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isPrairieFloraSoil(below)) {
            return 0;
        }
        BlockState reed = fulguriteReed();
        if (!isHeadlessTestLevel(level)) {
            BlockPos pos = new BlockPos(x, y, z);
            boolean ok;
            try {
                ok = reed.canSurvive(level, pos);
            } catch (Throwable ignored) {
                ok = false;
            }
            if (!ok) {
                safeSetBlock(level, center, cursor, x, y - 1, z, Blocks.GRASS_BLOCK.defaultBlockState());
            }
        }
        int clampedH = Math.min(3, height);
        int placed = 0;
        for (int dy = 0; dy < clampedH; dy++) {
            cursor.set(x, y + dy, z);
            BlockState cur = level.getBlockState(cursor);
            if (cur.isAir() && cur.getFluidState().isEmpty()) {
                level.setBlock(cursor, reed, UPDATE_FLAGS);
                placed++;
            } else {
                break;
            }
        }
        return placed;
    }
}
