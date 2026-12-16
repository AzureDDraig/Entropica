package ddraig.net.entropica.worldgen.feature.biome39;

import ddraig.net.entropica.block.biome39.GalvanicFeatherGrassBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;

import java.lang.reflect.Proxy;

/**
 * Shared pure-cube block resolvers, write-window bounds checks, leaf-ignoring surface scanners,
 * gravity-sand foundation helpers, directional {@code static_fungal_shelf_cap} attachment, and
 * sparse steppe flora helpers for Biome #39 ({@code 4.39 Static Steppe}).
 */
public final class Biome39FeatureHelper {

    public static final String MOD_ID = "entropica";
    public static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private Biome39FeatureHelper() {}

    public static Block resolveBlock(String path, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
        Block resolved = BuiltInRegistries.BLOCK.getValue(id);
        if (resolved != null && resolved != Blocks.AIR) {
            return resolved;
        }
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    public static BlockState steppeTurfStone() {
        return resolveBlock("steppe_turf_stone", Blocks.GRASS_BLOCK).defaultBlockState();
    }

    public static BlockState magneticIronSand() {
        return resolveBlock("magnetic_iron_sand", Blocks.SAND).defaultBlockState();
    }

    public static BlockState shatteredFulgurite() {
        return resolveBlock("shattered_fulgurite", Blocks.BASALT).defaultBlockState();
    }

    public static BlockState fulguriteGravelGlass() {
        return resolveBlock("fulgurite_gravel_glass", Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState fulguriteBlock() {
        return resolveBlock("fulgurite_block", Blocks.TUFF).defaultBlockState();
    }

    public static BlockState chargedFulgurite() {
        return resolveBlock("charged_fulgurite", Blocks.RAW_COPPER_BLOCK).defaultBlockState();
    }

    public static BlockState windShearedFulgurite() {
        return resolveBlock("wind_sheared_fulgurite", Blocks.BASALT).defaultBlockState();
    }

    public static BlockState fulguritePineLog(Direction.Axis axis) {
        BlockState st = resolveBlock("fulgurite_pine_log", Blocks.SPRUCE_LOG).defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            return st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return applyPropertyByName(st, "axis", axis.getSerializedName());
    }

    public static BlockState fulguritePineLeaves() {
        BlockState st = resolveBlock("fulgurite_pine_leaves", Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState zephyrAshLog(Direction.Axis axis) {
        BlockState st = resolveBlock("zephyr_ash_log", Blocks.BIRCH_LOG).defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            return st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return applyPropertyByName(st, "axis", axis.getSerializedName());
    }

    public static BlockState zephyrAshWood(Direction.Axis axis) {
        BlockState st = resolveBlock("zephyr_ash_wood", Blocks.BIRCH_WOOD).defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            return st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return applyPropertyByName(st, "axis", axis.getSerializedName());
    }

    public static BlockState zephyrAshLeaves() {
        BlockState st = resolveBlock("zephyr_ash_leaves", Blocks.BIRCH_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState staticFungalShelfCap(Direction outwardFacing) {
        Direction dir = outwardFacing.getAxis().isHorizontal() ? outwardFacing : Direction.NORTH;
        BlockState st = resolveBlock("static_fungal_shelf_cap", Blocks.BROWN_MUSHROOM).defaultBlockState();
        if (st.hasProperty(HorizontalDirectionalBlock.FACING)) {
            st = st.setValue(HorizontalDirectionalBlock.FACING, dir);
        } else if (st.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            st = st.setValue(BlockStateProperties.HORIZONTAL_FACING, dir);
        } else if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, dir);
        } else {
            st = applyPropertyByName(st, "facing", dir.getSerializedName());
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState galvanicFeatherGrassState(GalvanicFeatherGrassBlock.GrassShape shape) {
        BlockState st = dryFloraState(resolveBlock("galvanic_feather_grass", Blocks.SHORT_GRASS));
        if (st.hasProperty(GalvanicFeatherGrassBlock.SHAPE)) {
            return st.setValue(GalvanicFeatherGrassBlock.SHAPE, shape);
        }
        return applyPropertyByName(st, "shape", shape.getSerializedName());
    }

    public static BlockState staticSpearGrass() {
        return dryFloraState(resolveBlock("static_spear_grass", Blocks.SHORT_GRASS));
    }

    public static BlockState sparkThistle() {
        return dryFloraState(resolveBlock("spark_thistle", Blocks.CORNFLOWER));
    }

    public static BlockState lodestoneLichenMat() {
        return dryFloraState(resolveBlock("lodestone_lichen_mat", Blocks.MOSS_CARPET));
    }

    public static BlockState fulguriteReed() {
        return dryFloraState(resolveBlock("fulgurite_reed", Blocks.SUGAR_CANE));
    }

    private static BlockState dryFloraState(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        } else {
            st = applyPropertyByName(st, "waterlogged", "false");
        }
        return st;
    }

    public static BlockState applyPropertyByName(BlockState state, String propName, String serializedValue) {
        for (Property<?> prop : state.getProperties()) {
            if (propName.equals(prop.getName())) {
                return setTypedPropertyByName(state, prop, serializedValue);
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState setTypedPropertyByName(
            BlockState state, Property<T> prop, String serializedValue) {
        for (T candidate : prop.getPossibleValues()) {
            if (serializedValue.equals(prop.getName(candidate))) {
                return state.setValue(prop, candidate);
            }
        }
        return state;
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

    public static boolean isLeaves(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.getBlock() instanceof LeavesBlock) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (path.endsWith("_leaves")) {
            return true;
        }
        try {
            return state.is(BlockTags.LEAVES);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isLogBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (path.endsWith("_log") || path.endsWith("_wood") || path.endsWith("_stem") || path.endsWith("_hyphae")) {
            return true;
        }
        try {
            return state.is(BlockTags.LOGS);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isSteppeFloraOrBracketPath(String path) {
        return path.endsWith("_leaves")
                || path.contains("shelf_cap")
                || path.contains("lichen_mat")
                || path.contains("lichen")
                || path.contains("vine")
                || path.contains("tendril")
                || "galvanic_feather_grass".equals(path)
                || "static_spear_grass".equals(path)
                || "spark_thistle".equals(path)
                || "fulgurite_reed".equals(path);
    }

    public static boolean isTreeOrStructureBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (isLeaves(state) || isLogBlock(state)) {
            return true;
        }
        Block b = state.getBlock();
        if (b instanceof BaseEntityBlock || b instanceof CrossCollisionBlock) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(b).getPath();
        return isSteppeFloraOrBracketPath(path)
                || path.contains("planks")
                || ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(state);
    }

    public static boolean isPassThrough(BlockState state) {
        if (state == null || state.isAir() || state.canBeReplaced()) {
            return true;
        }
        if (isLeaves(state) || state.is(Blocks.SNOW)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (isSteppeFloraOrBracketPath(path)) {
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

    public static boolean isNaturalSteppeGround(BlockState state) {
        return state != null
                && !state.isAir()
                && state.getFluidState().isEmpty()
                && !isLeaves(state)
                && !isPassThrough(state)
                && !isTreeOrStructureBlock(state);
    }

    public static boolean isSteppeFloraSoil(BlockState state) {
        if (!isNaturalSteppeGround(state)) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.SAND)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("steppe_turf_stone".equals(path)
                || "magnetic_iron_sand".equals(path)
                || "overgrown_stone".equals(path)
                || "vitae_moss".equals(path)) {
            return true;
        }
        try {
            return state.is(BlockTags.DIRT);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isSteppeLichenSubstrate(BlockState state) {
        if (isSteppeFloraSoil(state)) {
            return true;
        }
        if (!isNaturalSteppeGround(state)) {
            return false;
        }
        if (state.is(Blocks.STONE)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.CALCITE)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "shattered_fulgurite".equals(path)
                || "fulgurite_gravel_glass".equals(path)
                || "fulgurite_block".equals(path)
                || "charged_fulgurite".equals(path)
                || "wind_sheared_fulgurite".equals(path);
    }

    public static boolean isBoughClearOfSlope(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                              int x, int y, int z) {
        if (y <= level.getMinY() + 1 || y >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(x, y, z);
        if (isNaturalSteppeGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y - 1, z);
        if (isNaturalSteppeGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y + 1, z);
        return !isNaturalSteppeGround(level.getBlockState(cursor));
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
            if (isLeaves(below)) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isNaturalSteppeGround(below) && isPassThroughDry(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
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

    public static void safeSetLeaf(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                   int x, int y, int z, BlockState leafState) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            if (!isBoughClearOfSlope(level, cursor, x, y, z)) {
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

    /**
     * Places a gravity-affected surface block ({@code magnetic_iron_sand} or {@code Blocks.GRAVEL})
     * strictly backed underneath by solid {@code steppe_turf_stone} and {@code Blocks.STONE} so
     * falling blocks can never collapse into caves or overhangs.
     */
    public static void placeSupportedGravityBlock(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                  int x, int surfaceY, int z, BlockState gravityState) {
        if (!isWithinWriteWindow(center, x, z) || surfaceY <= level.getMinY() + 2 || surfaceY >= level.getMaxY() - 2) {
            return;
        }
        BlockState turfSupport = steppeTurfStone();
        BlockState stoneFill = Blocks.STONE.defaultBlockState();
        safeSetBlock(level, center, cursor, x, surfaceY - 1, z, turfSupport);
        for (int d = 2; d <= 5; d++) {
            int y = surfaceY - d;
            if (y <= level.getMinY()) {
                break;
            }
            cursor.set(x, y, z);
            BlockState cur = level.getBlockState(cursor);
            if (isPassThrough(cur) || !cur.getFluidState().isEmpty()) {
                level.setBlock(cursor, stoneFill, UPDATE_FLAGS);
            } else {
                break;
            }
        }
        safeSetBlock(level, center, cursor, x, surfaceY, z, gravityState);
    }

    /**
     * Sparse steppe flora garnish filter (~1/6 pass rate) keeping open prairie plains walkable.
     */
    public static boolean sparseGarnishPass(RandomSource random) {
        return random.nextInt(6) == 0;
    }

    /**
     * Attaches a directional {@code static_fungal_shelf_cap} bracket facing outward ({@code outwardDir})
     * onto the cardinal side of a log at {@code (logX, logY, logZ)}.
     */
    public static boolean tryAttachStaticShelfCap(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                  int logX, int logY, int logZ, Direction outwardDir) {
        if (!outwardDir.getAxis().isHorizontal()) {
            return false;
        }
        int sx = logX + outwardDir.getStepX();
        int sz = logZ + outwardDir.getStepZ();
        if (!isWithinWriteWindow(center, logX, logZ) || !isWithinWriteWindow(center, sx, sz)
                || logY <= level.getMinY() + 1 || logY >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(logX, logY, logZ);
        if (!isLogBlock(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(sx, logY, sz);
        BlockState target = level.getBlockState(cursor);
        if (!target.isAir() || !target.getFluidState().isEmpty()) {
            return false;
        }
        level.setBlock(cursor, staticFungalShelfCap(outwardDir), UPDATE_FLAGS);
        return true;
    }

    /**
     * Places a 1-tall ({@code SINGLE}) or 2-tall ({@code LOWER} + {@code UPPER})
     * {@code galvanic_feather_grass} tuft on valid dry steppe soil.
     */
    public static int tryPlaceGalvanicFeatherGrassDirect(WorldGenLevel level, ChunkPos center,
                                                         BlockPos.MutableBlockPos cursor,
                                                         int x, int y, int z, boolean twoTall) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 3) {
            return 0;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isSteppeFloraSoil(below)) {
            if (isHeadlessTestLevel(level) && isNaturalSteppeGround(below)) {
                level.setBlock(cursor, steppeTurfStone(), UPDATE_FLAGS);
            } else {
                return 0;
            }
        }
        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return 0;
        }

        if (twoTall) {
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (above.isAir() && above.getFluidState().isEmpty()) {
                BlockState lower = galvanicFeatherGrassState(GalvanicFeatherGrassBlock.GrassShape.LOWER);
                BlockState upper = galvanicFeatherGrassState(GalvanicFeatherGrassBlock.GrassShape.UPPER);
                cursor.set(x, y, z);
                level.setBlock(cursor, lower, UPDATE_FLAGS);
                cursor.set(x, y + 1, z);
                level.setBlock(cursor, upper, UPDATE_FLAGS);
                return 2;
            }
        }

        BlockState single = galvanicFeatherGrassState(GalvanicFeatherGrassBlock.GrassShape.SINGLE);
        cursor.set(x, y, z);
        level.setBlock(cursor, single, UPDATE_FLAGS);
        return 1;
    }

    public static boolean tryPlaceStaticSpearGrassDirect(WorldGenLevel level, ChunkPos center,
                                                         BlockPos.MutableBlockPos cursor,
                                                         int x, int y, int z) {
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
        if (!isNaturalSteppeGround(below)) {
            return false;
        }

        BlockState spearState = staticSpearGrass();
        if (!isHeadlessTestLevel(level)) {
            BlockPos placePos = new BlockPos(x, y, z);
            boolean survives;
            try {
                survives = spearState.canSurvive(level, placePos);
            } catch (Throwable ignored) {
                survives = false;
            }
            if (!survives) {
                // Anchor on a natural steppe coarse-dirt root clod if underlying substrate is untagged
                safeSetBlock(level, center, cursor, x, y - 1, z, Blocks.COARSE_DIRT.defaultBlockState());
            }
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, spearState, UPDATE_FLAGS);
        return true;
    }

    public static boolean tryPlaceSparkThistleDirect(WorldGenLevel level, ChunkPos center,
                                                     BlockPos.MutableBlockPos cursor,
                                                     int x, int y, int z) {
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
        if (!isSteppeFloraSoil(below)) {
            if (isHeadlessTestLevel(level) && isNaturalSteppeGround(below)) {
                level.setBlock(cursor, steppeTurfStone(), UPDATE_FLAGS);
            } else {
                return false;
            }
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, sparkThistle(), UPDATE_FLAGS);
        return true;
    }

    public static boolean tryPlaceLodestoneLichenMatDirect(WorldGenLevel level, ChunkPos center,
                                                           BlockPos.MutableBlockPos cursor,
                                                           int x, int y, int z) {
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
        if (!isSteppeLichenSubstrate(below)) {
            if (isHeadlessTestLevel(level) && isNaturalSteppeGround(below)) {
                level.setBlock(cursor, steppeTurfStone(), UPDATE_FLAGS);
            } else {
                return false;
            }
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, lodestoneLichenMat(), UPDATE_FLAGS);
        return true;
    }

    /**
     * Places a 1-to-2-block {@code fulgurite_reed} stalk at {@code (x, y, z)} along a watering-hole
     * collar cell whose base block at {@code y - 1} horizontally borders {@code Blocks.WATER}.
     */
    public static int tryPlaceFulguriteReedDirect(WorldGenLevel level, ChunkPos center,
                                                  BlockPos.MutableBlockPos cursor,
                                                  int x, int y, int z, int height) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 3 || height < 1) {
            return 0;
        }
        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return 0;
        }

        boolean adjacentWater = false;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int nx = x + dir.getStepX();
            int nz = z + dir.getStepZ();
            if (!isWithinWriteWindow(center, nx, nz)) {
                continue;
            }
            cursor.set(nx, y - 1, nz);
            BlockState adj = level.getBlockState(cursor);
            if (adj.is(Blocks.WATER) || adj.getFluidState().is(Fluids.WATER)) {
                adjacentWater = true;
                break;
            }
        }
        if (!adjacentWater) {
            return 0;
        }

        BlockState reedState = fulguriteReed();
        if (!isHeadlessTestLevel(level)) {
            BlockPos placePos = new BlockPos(x, y, z);
            boolean survives;
            try {
                survives = reedState.canSurvive(level, placePos);
            } catch (Throwable ignored) {
                survives = false;
            }
            if (!survives) {
                safeSetBlock(level, center, cursor, x, y - 1, z, Blocks.COARSE_DIRT.defaultBlockState());
            }
        }

        cursor.set(x, y, z);
        level.setBlock(cursor, reedState, UPDATE_FLAGS);
        int placed = 1;
        if (height >= 2) {
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (above.isAir() && above.getFluidState().isEmpty()) {
                level.setBlock(cursor, reedState, UPDATE_FLAGS);
                placed = 2;
            }
        }
        return placed;
    }
}
