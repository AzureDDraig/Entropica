package ddraig.net.entropica.worldgen.feature.biome46;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.Fluids;

import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

/**
 * Shared headless-safe worldgen helper and reusable Jigsaw-brook template reskinner
 * for Biome #46 ({@code 4.46 Shimmering Glade}, {@code entropica:shimmering_glade}).
 *
 * <p>Enforces:
 * <ul>
 *   <li>Safe {@code 3x3} chunk write-window clamping with a 1-block outer safety margin.</li>
 *   <li>Strict natural ground-only tree &amp; copse placement plus a full {@code 7x7}
 *       overhead trunk/canopy anti-stacking scan.</li>
 *   <li>Anchored non-collapsing {@code entropica:glass_sand} placement, solid-bough/arch
 *       vanilla Glowberry Vines ({@link Blocks#CAVE_VINES_PLANT} / {@link Blocks#CAVE_VINES}),
 *       and reusable NBT Jigsaw brook assembly/reskinning.</li>
 * </ul>
 */
public final class Biome46FeatureHelper {

    public static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    public static final String BUTTERCUP_BROOK_FOLDER = "mossy_meadow_buttercup_brook";

    private static final Map<String, ParsedBrookPiece> BROOK_TEMPLATE_CACHE = new ConcurrentHashMap<>();

    private Biome46FeatureHelper() {
    }

    // =========================================================================
    // SAFE BLOCK LOOKUPS (Row 1 Option 0 + Row 2 Option 0 + F1 Sun-Dew Prism-Lily + F2 Glowberry Vines)
    // =========================================================================

    public static Block resolveBlock(String path, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path);
        Optional<Block> opt = BuiltInRegistries.BLOCK.getOptional(id);
        if (opt.isPresent() && opt.get() != Blocks.AIR) {
            return opt.get();
        }
        Block direct = BuiltInRegistries.BLOCK.getValue(id);
        if (direct != null && direct != Blocks.AIR) {
            return direct;
        }
        return fallback;
    }

    /**
     * Resolves {@code entropica:sun_dew_prism_lily} via {@link BuiltInRegistries#BLOCK#getOptional}
     * with fallback to {@code entropica:shimmering_mirage_blossom} so features work cleanly
     * both before and after block registration.
     */
    public static Block resolveSunDewPrismLilyBlock() {
        ResourceLocation lilyId = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sun_dew_prism_lily");
        Optional<Block> opt = BuiltInRegistries.BLOCK.getOptional(lilyId);
        if (opt.isPresent() && opt.get() != Blocks.AIR) {
            return opt.get();
        }
        return resolveBlock("shimmering_mirage_blossom", Blocks.OXEYE_DAISY);
    }

    public static BlockState axisBlock(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            st = st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return st;
    }

    public static BlockState birchLog(Direction.Axis axis) {
        return axisBlock(Blocks.BIRCH_LOG, axis);
    }

    public static BlockState aureatePearLog(Direction.Axis axis) {
        return axisBlock(resolveBlock("aureate_pear_log", Blocks.BIRCH_LOG), axis);
    }

    public static BlockState naturalLeaves(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState birchLeaves() {
        return naturalLeaves(Blocks.BIRCH_LEAVES);
    }

    public static BlockState aureatePearLeaves() {
        return naturalLeaves(resolveBlock("aureate_pear_leaves", Blocks.BIRCH_LEAVES));
    }

    /**
     * Layered golden glade canopy leaf mix: {@code 85%} {@link Blocks#BIRCH_LEAVES}
     * ({@code persistent=false}) + {@code 15%} {@code entropica:aureate_pear_leaves}
     * ({@code persistent=false}).
     */
    public static BlockState goldenBirchCanopyLeaf(RandomSource random) {
        return random.nextInt(100) < 15 ? aureatePearLeaves() : birchLeaves();
    }

    /**
     * Aureate copse canopy leaf mix: {@code 70%} {@link Blocks#BIRCH_LEAVES} +
     * {@code 30%} {@code entropica:aureate_pear_leaves} ({@code persistent=false}).
     */
    public static BlockState aureateCopseCanopyLeaf(RandomSource random) {
        return random.nextInt(100) < 30 ? aureatePearLeaves() : birchLeaves();
    }

    public static BlockState glowberryVineBody(RandomSource random) {
        BlockState st = Blocks.CAVE_VINES_PLANT.defaultBlockState();
        if (st.hasProperty(CaveVines.BERRIES)) {
            st = st.setValue(CaveVines.BERRIES, random.nextFloat() < 0.22F);
        }
        return st;
    }

    public static BlockState glowberryVineTip(RandomSource random, boolean forceBerries) {
        BlockState st = Blocks.CAVE_VINES.defaultBlockState();
        if (st.hasProperty(GrowingPlantHeadBlock.AGE)) {
            st = st.setValue(GrowingPlantHeadBlock.AGE, 23 + random.nextInt(3));
        }
        if (st.hasProperty(CaveVines.BERRIES)) {
            st = st.setValue(CaveVines.BERRIES, forceBerries || random.nextFloat() < 0.45F);
        }
        return st;
    }

    public static BlockState shimmeringMirageBlossom() {
        return dryState(resolveBlock("shimmering_mirage_blossom", Blocks.BLUE_ORCHID));
    }

    public static BlockState amberNectarBlossom() {
        return dryState(resolveBlock("amber_nectar_blossom", Blocks.DANDELION));
    }

    public static BlockState shimmerpetal() {
        return dryState(resolveBlock("shimmerpetal", Blocks.ALLIUM));
    }

    public static BlockState sunDewPrismLily() {
        Block block = resolveSunDewPrismLilyBlock();
        BlockState st = dryState(block);
        Property<?> hasDew = block.getStateDefinition().getProperty("has_dew");
        if (hasDew instanceof BooleanProperty boolProp) {
            st = st.setValue(boolProp, true);
        }
        return st;
    }

    public static BlockState goldenPollenGrassLower() {
        Block block = resolveBlock("golden_pollen_grass", Blocks.TALL_GRASS);
        BlockState st = dryState(block);
        if (st.hasProperty(DoublePlantBlock.HALF)) {
            st = st.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
        }
        return st;
    }

    public static BlockState goldenPollenGrassUpper() {
        Block block = resolveBlock("golden_pollen_grass", Blocks.TALL_GRASS);
        BlockState st = dryState(block);
        if (st.hasProperty(DoublePlantBlock.HALF)) {
            st = st.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
        }
        return st;
    }

    public static BlockState sunDewClover() {
        return dryState(resolveBlock("sun_dew_clover", Blocks.SHORT_GRASS));
    }

    public static BlockState mossCurtainVineTip(RandomSource random) {
        BlockState st = resolveBlock("moss_curtain_vine", Blocks.CAVE_VINES).defaultBlockState();
        if (st.hasProperty(GrowingPlantHeadBlock.AGE)) {
            st = st.setValue(GrowingPlantHeadBlock.AGE, 23 + random.nextInt(3));
        }
        if (st.hasProperty(BlockStateProperties.BERRIES)) {
            st = st.setValue(BlockStateProperties.BERRIES, random.nextFloat() < 0.40F);
        }
        return st;
    }

    public static BlockState glassSand() {
        return resolveBlock("glass_sand", Blocks.SAND).defaultBlockState();
    }

    public static BlockState vitreousStone() {
        return resolveBlock("vitreous_stone", Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState overgrownStone() {
        return resolveBlock("overgrown_stone", Blocks.STONE).defaultBlockState();
    }

    public static BlockState overgrownStoneSlab() {
        return bottomDrySlab(resolveBlock("overgrown_stone_slab", Blocks.STONE_SLAB));
    }

    public static BlockState overgrownAureateCalcite() {
        return resolveBlock("overgrown_aureate_calcite", Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState overgrownAureateCalciteSlab() {
        return bottomDrySlab(resolveBlock("overgrown_aureate_calcite_slab", Blocks.STONE_SLAB));
    }

    public static BlockState overgrownCalcite() {
        return resolveBlock("overgrown_calcite", Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState vitaeMoss() {
        return resolveBlock("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState vitaeMossSlab() {
        return bottomDrySlab(resolveBlock("vitae_moss_slab", Blocks.MOSS_CARPET));
    }

    private static BlockState bottomDrySlab(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    private static BlockState dryState(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    // =========================================================================
    // WRITE-WINDOW, GROUND, AND STRICT ANTI-STACKING TREE VALIDATION
    // =========================================================================

    /**
     * Safe {@code 3x3} chunk write window with a 1-block margin from the outer edge.
     */
    public static boolean isWithinWriteWindow(ChunkPos center, int x, int z) {
        int minX = ((center.x - 1) << 4) + 1;
        int maxX = ((center.x + 1) << 4) + 14;
        int minZ = ((center.z - 1) << 4) + 1;
        int maxZ = ((center.z + 1) << 4) + 14;
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    public static boolean isWithinReadWindow(ChunkPos center, int x, int z) {
        return Math.abs((x >> 4) - center.x) <= 1 && Math.abs((z >> 4) - center.z) <= 1;
    }

    public static boolean isHeadlessTestLevel(WorldGenLevel level) {
        return level != null && (Proxy.isProxyClass(level.getClass()) || level.getLevel() == null);
    }

    public static boolean isFloraOrReplaceable(BlockState state) {
        if (state == null || state.isAir() || state.canBeReplaced()) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "shimmering_mirage_blossom".equals(path)
                || "amber_nectar_blossom".equals(path)
                || "shimmerpetal".equals(path)
                || "sun_dew_prism_lily".equals(path)
                || "golden_pollen_grass".equals(path)
                || "sun_dew_clover".equals(path)
                || "moss_carpet".equals(path)
                || "short_grass".equals(path)
                || "tall_grass".equals(path)
                || "fern".equals(path)
                || "lily_pad".equals(path);
    }

    public static boolean isDryReplaceable(BlockState state) {
        return state != null && state.getFluidState().isEmpty() && isFloraOrReplaceable(state);
    }

    /**
     * Strict natural ground check for Shimmering Glade trees and copses:
     * ONLY {@code Grass Block}, {@code Dirt}, {@code Coarse Dirt}, {@code Podzol},
     * {@code Moss Block}, {@code Vitae Moss}, {@code Overgrown Stone},
     * {@code Overgrown Aureate Calcite}, or {@code Overgrown Calcite}.
     * NEVER leaves, logs, wood, slabs, vines, water, or structure blocks!
     */
    public static boolean isStrictTreeNaturalGround(BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.getBlock() instanceof SlabBlock
                || state.getBlock() instanceof StairBlock
                || state.getBlock() instanceof FenceBlock
                || PonderosaSpireAmberPineFeature.isLeavesOrCapBlock(state)
                || PonderosaSpireAmberPineFeature.isTreeTrunkBlock(state)
                || PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(state)) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MOSS_BLOCK)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "vitae_moss".equals(path)
                || "overgrown_stone".equals(path)
                || "overgrown_aureate_calcite".equals(path)
                || "overgrown_calcite".equals(path)
                || "sinew_blade_turf".equals(path)
                || "crimson_ridge_moss".equals(path);
    }

    public static boolean isGladeGroundOrRock(BlockState state) {
        if (isStrictTreeNaturalGround(state)) {
            return true;
        }
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.getBlock() instanceof SlabBlock
                || state.getBlock() instanceof StairBlock
                || state.getBlock() instanceof FenceBlock
                || PonderosaSpireAmberPineFeature.isLeavesOrCapBlock(state)
                || PonderosaSpireAmberPineFeature.isTreeTrunkBlock(state)
                || isFloraOrReplaceable(state)) {
            return false;
        }
        if (state.is(Blocks.STONE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.GRAVEL)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "glass_sand".equals(path)
                || "vitreous_stone".equals(path)
                || "sanguine_stone".equals(path)
                || "red_clay_sand".equals(path)
                || PonderosaSpireAmberPineFeature.isSoilOrRockBase(state);
    }

    public static boolean isCanopyOrTrunkBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (PonderosaSpireAmberPineFeature.isTreeTrunkBlock(state)
                || PonderosaSpireAmberPineFeature.isLeavesOrCapBlock(state)) {
            return true;
        }
        if (state.is(Blocks.CAVE_VINES) || state.is(Blocks.CAVE_VINES_PLANT)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return path.endsWith("_log")
                || path.endsWith("_wood")
                || path.endsWith("_stem")
                || path.endsWith("_hyphae")
                || path.endsWith("_leaves")
                || "cave_vines".equals(path)
                || "cave_vines_plant".equals(path)
                || "moss_curtain_vine".equals(path)
                || "moss_curtain_vine_plant".equals(path);
    }

    /**
     * Full {@code 7x7} (horizontal radius {@code 3}) trunk and canopy clearance scan from
     * {@code groundY + 1} to {@code groundY + height + 4}, ensuring trees and copses NEVER
     * stack on top of or overlap each other.
     */
    public static boolean hasOverheadCanopyOrTrunkConflict(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int groundY, int z, int height
    ) {
        int maxCheckY = Math.min(level.getMaxY() - 2, groundY + Math.max(height + 4, 15));
        for (int cy = groundY + 1; cy <= maxCheckY; cy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    int px = x + dx;
                    int pz = z + dz;
                    if (!isWithinReadWindow(center, px, pz)) {
                        continue;
                    }
                    cursor.set(px, cy, pz);
                    BlockState st = level.getBlockState(cursor);
                    if (st.isAir()) {
                        continue;
                    }
                    if (!st.getFluidState().isEmpty()
                            || isCanopyOrTrunkBlock(st)
                            || PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(st)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Locates strict natural tree ground at {@code (x, z)} and verifies full {@code 7x7}
     * trunk &amp; canopy clearance above {@code groundY}.
     */
    public static int findStrictTreeGroundY(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int startY, int z, int height
    ) {
        if (!isWithinWriteWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int clampedRef = Math.min(level.getMaxY() - 3, Math.max(level.getMinY() + 2, startY));
        cursor.set(x, clampedRef, z);
        BlockState atRef = level.getBlockState(cursor);
        if (!atRef.getFluidState().isEmpty()
                || isCanopyOrTrunkBlock(atRef)
                || PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(atRef)) {
            return Integer.MIN_VALUE;
        }
        cursor.set(x, clampedRef - 1, z);
        BlockState belowRef = level.getBlockState(cursor);
        if (!belowRef.getFluidState().isEmpty()
                || isCanopyOrTrunkBlock(belowRef)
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
            if (isCanopyOrTrunkBlock(ground) || PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(ground)) {
                return Integer.MIN_VALUE;
            }
            if (isStrictTreeNaturalGround(ground) && isDryReplaceable(above)) {
                if (!hasOverheadCanopyOrTrunkConflict(level, center, cursor, x, y, z, height)) {
                    return y;
                }
                return Integer.MIN_VALUE;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static int findGladeGroundYNear(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int startY, int z, int upSearch, int downSearch
    ) {
        if (!isWithinReadWindow(center, x, z)) {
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
            if (isCanopyOrTrunkBlock(below)) {
                continue;
            }
            if (PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(below)) {
                return Integer.MIN_VALUE;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isGladeGroundOrRock(below) && isDryReplaceable(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    // =========================================================================
    // SAFE BLOCK WRITERS, NON-COLLAPSING GLASS-SAND FOUNDATIONS, GLOWBERRY VINES & FLORA
    // =========================================================================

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
            if (isGladeGroundOrRock(level.getBlockState(cursor))) {
                return;
            }
            cursor.set(x, y, z);
            if (isDryReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, leafState, UPDATE_FLAGS);
            }
        }
    }

    public static boolean isGravitySandOrGravel(BlockState state) {
        if (state == null) {
            return false;
        }
        if (state.getBlock() instanceof FallingBlock || state.is(Blocks.GRAVEL) || state.is(Blocks.SAND)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "glass_sand".equals(path);
    }

    /**
     * Places {@code cap} at {@code topY} and fills downward up to {@code maxDepth} into any
     * replaceable/fluid gap. Whenever {@code cap} is a gravity block such as {@code entropica:glass_sand},
     * guarantees a non-falling solid rock cushion directly at {@code topY - 1} if {@code topY - 1}
     * is air, fluid, replaceable, or unsupported so {@code glass_sand} can NEVER collapse into caves.
     */
    public static void fillFoundationDown(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int topY, int z, BlockState fill, BlockState cap, int maxDepth
    ) {
        if (!isWithinWriteWindow(center, x, z) || topY <= level.getMinY() + 1 || topY >= level.getMaxY() - 1) {
            return;
        }
        cursor.set(x, topY, z);
        BlockState existingTop = level.getBlockState(cursor);
        if (PonderosaSpireAmberPineFeature.isTreeTrunkBlock(existingTop)) {
            return;
        }
        BlockState safeFill = isGravitySandOrGravel(fill) ? vitreousStone() : fill;
        if (isGravitySandOrGravel(cap)) {
            cursor.set(x, topY - 1, z);
            BlockState directlyBelow = level.getBlockState(cursor);
            if (isFloraOrReplaceable(directlyBelow)
                    || !directlyBelow.getFluidState().isEmpty()
                    || isGravitySandOrGravel(directlyBelow)) {
                level.setBlock(cursor, safeFill, UPDATE_FLAGS);
            }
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
                level.setBlock(cursor, safeFill, UPDATE_FLAGS);
            } else {
                break;
            }
        }
    }

    private static boolean isValidGlowberrySupport(WorldGenLevel level, BlockPos supportPos, BlockState support) {
        if (support == null || support.isAir() || !support.getFluidState().isEmpty()) {
            return false;
        }
        if (support.getBlock() instanceof SlabBlock) {
            return support.hasProperty(SlabBlock.TYPE) && support.getValue(SlabBlock.TYPE) != SlabType.BOTTOM;
        }
        if (!isHeadlessTestLevel(level)) {
            try {
                return support.isFaceSturdy(level, supportPos, Direction.DOWN);
            } catch (Throwable ignored) {
            }
        }
        if (support.getBlock() instanceof LeavesBlock) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(support.getBlock()).getPath();
        return support.is(Blocks.BIRCH_LOG)
                || support.is(Blocks.STONE)
                || support.is(Blocks.CALCITE)
                || "aureate_pear_log".equals(path)
                || "overgrown_stone".equals(path)
                || "overgrown_aureate_calcite".equals(path)
                || "overgrown_calcite".equals(path)
                || "vitae_moss".equals(path)
                || "vitreous_stone".equals(path);
    }

    /**
     * Hangs a {@code 1-3} block vanilla Glowberry Vine strand ({@link Blocks#CAVE_VINES_PLANT}
     * + terminal {@link Blocks#CAVE_VINES} with {@code CaveVines.BERRIES = true} on ~45% of tips,
     * or forced when {@code forceTipBerries} is true) strictly underneath a solid tree bough
     * (or mossy bough knot tucked inside a double-thick leaf bough) or natural {@code Overgrown Stone}
     * / {@code Overgrown Aureate Calcite} arch — NEVER floating in empty air.
     */
    public static boolean tryHangGlowberryStrand(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            RandomSource random, int x, int supportY, int z, int desiredLength, boolean forceTipBerries
    ) {
        if (!isWithinWriteWindow(center, x, z)
                || supportY <= level.getMinY() + 4
                || supportY >= level.getMaxY() - 2) {
            return false;
        }
        int clampedDesired = Math.max(1, Math.min(3, desiredLength));
        BlockPos supportPos = new BlockPos(x, supportY, z);
        cursor.set(x, supportY, z);
        BlockState support = level.getBlockState(cursor);
        if (support.isAir() || !support.getFluidState().isEmpty()) {
            return false;
        }

        // Vanilla CaveVines requires isFaceSturdy(DOWN); if called under a double-layered canopy leaf bough,
        // tuck an internal mossy bough knot inside the leaf layer so the vine hangs beneath the leafy bough
        // without ever popping off when leaves update DISTANCE.
        if (support.getBlock() instanceof LeavesBlock) {
            cursor.set(x, supportY + 1, z);
            BlockState aboveLeaf = level.getBlockState(cursor);
            if (!(aboveLeaf.getBlock() instanceof LeavesBlock) && !PonderosaSpireAmberPineFeature.isTreeTrunkBlock(aboveLeaf)) {
                return false;
            }
            BlockState knot = vitaeMoss();
            safeSetBlock(level, center, cursor, x, supportY, z, knot);
            support = knot;
        }

        if (!isValidGlowberrySupport(level, supportPos, support)) {
            return false;
        }

        // Determine maximum hang length that preserves at least 1-2 blocks of open air clearance above terrain
        int actualLen = 0;
        for (int len = 1; len <= clampedDesired; len++) {
            cursor.set(x, supportY - len, z);
            BlockState seg = level.getBlockState(cursor);
            cursor.set(x, supportY - len - 1, z);
            BlockState clearanceBelow = level.getBlockState(cursor);
            if (seg.isAir() && seg.getFluidState().isEmpty()
                    && clearanceBelow.isAir() && clearanceBelow.getFluidState().isEmpty()) {
                actualLen = len;
            } else {
                break;
            }
        }

        if (actualLen <= 0) {
            return false;
        }

        BlockState firstState = (actualLen == 1)
                ? glowberryVineTip(random, forceTipBerries)
                : glowberryVineBody(random);
        if (!isHeadlessTestLevel(level)) {
            try {
                if (!firstState.canSurvive(level, new BlockPos(x, supportY - 1, z))) {
                    return false;
                }
            } catch (Throwable ignored) {
                return false;
            }
        }

        for (int d = 1; d < actualLen; d++) {
            safeSetBlock(level, center, cursor, x, supportY - d, z, glowberryVineBody(random));
        }
        safeSetBlock(level, center, cursor, x, supportY - actualLen, z, glowberryVineTip(random, forceTipBerries));
        return true;
    }

    /**
     * Places a Shimmering Glade ground plant (including 2-block-tall {@code entropica:golden_pollen_grass})
     * at {@code (x, y, z)} after ensuring a compatible natural root substrate at {@code y - 1}.
     */
    public static boolean tryPlaceGladeFlora(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState floraState
    ) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 3) {
            return false;
        }
        boolean isDouble = floraState.getBlock() instanceof DoublePlantBlock
                || "golden_pollen_grass".equals(BuiltInRegistries.BLOCK.getKey(floraState.getBlock()).getPath());

        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return false;
        }
        if (isDouble) {
            cursor.set(x, y + 1, z);
            BlockState upperHere = level.getBlockState(cursor);
            if (!upperHere.isAir() || !upperHere.getFluidState().isEmpty()) {
                return false;
            }
        }

        cursor.set(x, y - 1, z);
        BlockState soil = level.getBlockState(cursor);
        if (!isGladeGroundOrRock(soil)) {
            return false;
        }

        String floraPath = BuiltInRegistries.BLOCK.getKey(floraState.getBlock()).getPath();
        String soilPath = BuiltInRegistries.BLOCK.getKey(soil.getBlock()).getPath();

        // Ensure root pocket compatibility so zero flora blocks ever pop off on block updates
        if ("shimmering_mirage_blossom".equals(floraPath)) {
            if ("glass_sand".equals(soilPath) || soil.is(Blocks.GRAVEL)) {
                safeSetBlock(level, center, cursor, x, y - 1, z, vitreousStone());
            } else if ("vitae_moss".equals(soilPath)
                    || "overgrown_stone".equals(soilPath)
                    || "overgrown_aureate_calcite".equals(soilPath)
                    || "overgrown_calcite".equals(soilPath)) {
                safeSetBlock(level, center, cursor, x, y - 1, z, Blocks.MOSS_BLOCK.defaultBlockState());
            }
        } else if ("amber_nectar_blossom".equals(floraPath)
                || "short_grass".equals(floraPath)
                || "tall_grass".equals(floraPath)
                || "fern".equals(floraPath)) {
            if (!soil.is(Blocks.GRASS_BLOCK)
                    && !soil.is(Blocks.DIRT)
                    && !soil.is(Blocks.COARSE_DIRT)
                    && !soil.is(Blocks.PODZOL)
                    && !soil.is(Blocks.MOSS_BLOCK)) {
                safeSetBlock(level, center, cursor, x, y - 1, z, Blocks.MOSS_BLOCK.defaultBlockState());
            }
        } else if ("sun_dew_prism_lily".equals(floraPath) || "golden_pollen_grass".equals(floraPath)) {
            if ("glass_sand".equals(soilPath)
                    || "vitreous_stone".equals(soilPath)
                    || soil.is(Blocks.STONE)
                    || soil.is(Blocks.CALCITE)
                    || soil.is(Blocks.GRAVEL)) {
                safeSetBlock(level, center, cursor, x, y - 1, z, vitaeMoss());
            }
        } else if ("sun_dew_clover".equals(floraPath)) {
            if ("glass_sand".equals(soilPath) || soil.is(Blocks.GRAVEL)) {
                safeSetBlock(level, center, cursor, x, y - 1, z, vitaeMoss());
            }
        }

        BlockState lowerToPlace = isDouble ? goldenPollenGrassLower() : floraState;
        BlockPos plantPos = new BlockPos(x, y, z);

        if (!isHeadlessTestLevel(level)) {
            try {
                if (!lowerToPlace.canSurvive(level, plantPos)) {
                    safeSetBlock(level, center, cursor, x, y - 1, z, Blocks.MOSS_BLOCK.defaultBlockState());
                    if (!lowerToPlace.canSurvive(level, plantPos)) {
                        return false;
                    }
                }
            } catch (Throwable ignored) {
                return false;
            }
        }

        if (isDouble) {
            safeSetBlock(level, center, cursor, x, y, z, lowerToPlace);
            safeSetBlock(level, center, cursor, x, y + 1, z, goldenPollenGrassUpper());
        } else {
            safeSetBlock(level, center, cursor, x, y, z, lowerToPlace);
        }
        return true;
    }

    // =========================================================================
    // REUSABLE NBT JIGSAW BROOK TEMPLATE LOADER, ASSEMBLER & TERRAIN DRAPER
    // =========================================================================

    public record JigsawSocket(
            int lx,
            int ly,
            int lz,
            Direction localFront,
            String name,
            String target,
            String pool,
            BlockState finalState
    ) {
        public boolean isIncomingBrookSocket() {
            return "entropica:brook_in".equals(name);
        }

        public boolean isOutgoingBrookSocket() {
            return "entropica:brook_in".equals(target);
        }
    }

    public record TemplateBlockEntry(int lx, int ly, int lz, BlockState state, JigsawSocket jigsaw) {
    }

    public record ParsedBrookPiece(
            String pieceName,
            int sizeX,
            int sizeY,
            int sizeZ,
            List<TemplateBlockEntry> blocks,
            List<JigsawSocket> incomingSockets,
            List<JigsawSocket> outgoingSockets
    ) {
    }

    private record PlacedPieceInstance(
            ParsedBrookPiece piece,
            Rotation rotation,
            int anchorX,
            int anchorZ,
            int minX,
            int maxX,
            int minZ,
            int maxZ
    ) {
        boolean intersectsXZ(int oMinX, int oMaxX, int oMinZ, int oMaxZ) {
            return this.minX <= oMaxX && this.maxX >= oMinX && this.minZ <= oMaxZ && this.maxZ >= oMinZ;
        }
    }

    private record OpenOutgoingSocket(
            int worldX,
            int worldZ,
            Direction worldFront,
            int depth
    ) {
    }

    private record WeightedPieceChoice(String name, int weight) {
    }

    private static final class AssembledBrookColumn {
        final int wx;
        final int wz;
        BlockState ly0;
        BlockState ly1;
        BlockState ly2;
        BlockState ly3;

        AssembledBrookColumn(int wx, int wz) {
            this.wx = wx;
            this.wz = wz;
        }

        boolean isWaterChannel() {
            return ly1 != null && (ly1.is(Blocks.WATER) || ly1.getFluidState().is(Fluids.WATER));
        }
    }

    private static final List<WeightedPieceChoice> STREAM_SEGMENT_POOL = List.of(
            new WeightedPieceChoice("straight_01", 5),
            new WeightedPieceChoice("straight_02", 4),
            new WeightedPieceChoice("straight_s_bend", 3),
            new WeightedPieceChoice("curve_left", 4),
            new WeightedPieceChoice("curve_right", 4),
            new WeightedPieceChoice("stepping_stone_ford", 2),
            new WeightedPieceChoice("fork_y", 2)
    );

    public static ParsedBrookPiece loadBrookPiece(WorldGenLevel level, String structureFolder, String pieceName) {
        String cacheKey = structureFolder + "/" + pieceName;
        return BROOK_TEMPLATE_CACHE.computeIfAbsent(cacheKey, key -> readBrookPieceNbt(level, structureFolder, pieceName));
    }

    private static ParsedBrookPiece readBrookPieceNbt(WorldGenLevel level, String structureFolder, String pieceName) {
        String nbtPath = "data/" + Entropica.MODID + "/structure/" + structureFolder + "/" + pieceName + ".nbt";
        CompoundTag root = null;
        try {
            InputStream in = Biome46FeatureHelper.class.getClassLoader().getResourceAsStream(nbtPath);
            if (in == null) {
                in = Biome46FeatureHelper.class.getResourceAsStream("/" + nbtPath);
            }
            if (in != null) {
                try (InputStream closeable = in) {
                    root = NbtIo.readCompressed(closeable, NbtAccounter.unlimitedHeap());
                }
            }
        } catch (Exception ignored) {
            root = null;
        }

        if (root == null && !isHeadlessTestLevel(level)) {
            try {
                ServerLevel serverLevel = level.getLevel();
                if (serverLevel != null && serverLevel.getServer() != null) {
                    ResourceLocation resLoc = ResourceLocation.fromNamespaceAndPath(
                            Entropica.MODID, "structure/" + structureFolder + "/" + pieceName + ".nbt");
                    try (InputStream resIn = serverLevel.getServer().getResourceManager().open(resLoc)) {
                        root = NbtIo.readCompressed(resIn, NbtAccounter.unlimitedHeap());
                    }
                }
            } catch (Exception ignored) {
                root = null;
            }
        }

        if (root == null) {
            return new ParsedBrookPiece(pieceName, 0, 0, 0, List.of(), List.of(), List.of());
        }

        ListTag sizeList = root.getListOrEmpty("size");
        int sizeX = sizeList.getIntOr(0, 0);
        int sizeY = sizeList.getIntOr(1, 0);
        int sizeZ = sizeList.getIntOr(2, 0);

        ListTag paletteTag = root.getListOrEmpty("palette");
        List<BlockState> paletteStates = new ArrayList<>(paletteTag.size());
        List<String> paletteNames = new ArrayList<>(paletteTag.size());
        List<Direction> paletteJigsawFronts = new ArrayList<>(paletteTag.size());

        for (int i = 0; i < paletteTag.size(); i++) {
            CompoundTag entry = paletteTag.getCompoundOrEmpty(i);
            String blockName = entry.getStringOr("Name", "minecraft:air");
            CompoundTag props = entry.getCompoundOrEmpty("Properties");
            paletteNames.add(blockName);
            paletteStates.add(parseBlockStateFromNbt(blockName, props));
            if ("minecraft:jigsaw".equals(blockName)) {
                paletteJigsawFronts.add(parseJigsawFrontDirection(props.getStringOr("orientation", "north_up")));
            } else {
                paletteJigsawFronts.add(Direction.NORTH);
            }
        }

        ListTag blocksTag = root.getListOrEmpty("blocks");
        List<TemplateBlockEntry> entries = new ArrayList<>(blocksTag.size());
        List<JigsawSocket> incoming = new ArrayList<>(2);
        List<JigsawSocket> outgoing = new ArrayList<>(3);

        for (int i = 0; i < blocksTag.size(); i++) {
            CompoundTag bTag = blocksTag.getCompoundOrEmpty(i);
            ListTag posTag = bTag.getListOrEmpty("pos");
            int lx = posTag.getIntOr(0, 0);
            int ly = posTag.getIntOr(1, 0);
            int lz = posTag.getIntOr(2, 0);
            int stateIdx = bTag.getIntOr("state", 0);
            if (stateIdx < 0 || stateIdx >= paletteStates.size()) {
                continue;
            }
            BlockState rawState = paletteStates.get(stateIdx);
            String rawName = paletteNames.get(stateIdx);
            JigsawSocket socket = null;
            if ("minecraft:jigsaw".equals(rawName)) {
                CompoundTag nbt = bTag.getCompoundOrEmpty("nbt");
                String sockName = nbt.getStringOr("name", "minecraft:empty");
                String sockTarget = nbt.getStringOr("target", "minecraft:empty");
                String sockPool = nbt.getStringOr("pool", "minecraft:empty");
                String finalStateStr = nbt.getStringOr("final_state", "minecraft:water");
                BlockState finalState = parseInlineBlockStateString(finalStateStr);
                socket = new JigsawSocket(
                        lx, ly, lz,
                        paletteJigsawFronts.get(stateIdx),
                        sockName, sockTarget, sockPool, finalState
                );
                if (socket.isIncomingBrookSocket()) {
                    incoming.add(socket);
                }
                if (socket.isOutgoingBrookSocket()) {
                    outgoing.add(socket);
                }
            }
            entries.add(new TemplateBlockEntry(lx, ly, lz, rawState, socket));
        }

        return new ParsedBrookPiece(pieceName, sizeX, sizeY, sizeZ, entries, incoming, outgoing);
    }

    private static Direction parseJigsawFrontDirection(String orientation) {
        if (orientation == null || orientation.isEmpty()) {
            return Direction.NORTH;
        }
        int sep = orientation.indexOf('_');
        String frontPart = sep > 0 ? orientation.substring(0, sep) : orientation;
        return switch (frontPart) {
            case "south" -> Direction.SOUTH;
            case "east" -> Direction.EAST;
            case "west" -> Direction.WEST;
            default -> Direction.NORTH;
        };
    }

    private static BlockState parseInlineBlockStateString(String stateSpec) {
        if (stateSpec == null || stateSpec.isEmpty()) {
            return Blocks.WATER.defaultBlockState();
        }
        String blockName = stateSpec;
        CompoundTag props = new CompoundTag();
        int bracket = stateSpec.indexOf('[');
        if (bracket > 0) {
            blockName = stateSpec.substring(0, bracket);
            int endBracket = stateSpec.indexOf(']', bracket);
            if (endBracket > bracket + 1) {
                String[] pairs = stateSpec.substring(bracket + 1, endBracket).split(",");
                for (String pair : pairs) {
                    int eq = pair.indexOf('=');
                    if (eq > 0) {
                        props.putString(pair.substring(0, eq).trim(), pair.substring(eq + 1).trim());
                    }
                }
            }
        }
        return parseBlockStateFromNbt(blockName.trim(), props);
    }

    private static BlockState parseBlockStateFromNbt(String blockName, CompoundTag props) {
        ResourceLocation id = ResourceLocation.tryParse(blockName);
        if (id == null) {
            return Blocks.AIR.defaultBlockState();
        }
        Block block = BuiltInRegistries.BLOCK.getOptional(id).orElse(Blocks.AIR);
        BlockState state = block.defaultBlockState();
        if (props != null && !props.isEmpty()) {
            StateDefinition<Block, BlockState> def = block.getStateDefinition();
            for (String key : props.keySet()) {
                Property<?> prop = def.getProperty(key);
                if (prop != null) {
                    state = applyPropertyString(state, prop, props.getStringOr(key, ""));
                }
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState applyPropertyString(BlockState state, Property<T> prop, String valueStr) {
        Optional<T> parsed = prop.getValue(valueStr);
        return parsed.map(v -> state.setValue(prop, v)).orElse(state);
    }

    private static int rotateLocalX(int lx, int lz, Rotation rot) {
        return switch (rot) {
            case NONE -> lx;
            case CLOCKWISE_90 -> -lz;
            case CLOCKWISE_180 -> -lx;
            case COUNTERCLOCKWISE_90 -> lz;
        };
    }

    private static int rotateLocalZ(int lx, int lz, Rotation rot) {
        return switch (rot) {
            case NONE -> lz;
            case CLOCKWISE_90 -> lx;
            case CLOCKWISE_180 -> -lz;
            case COUNTERCLOCKWISE_90 -> -lx;
        };
    }

    private static int[] computeRotatedBoundsXZ(ParsedBrookPiece piece, Rotation rot, int anchorX, int anchorZ) {
        int c0x = anchorX;
        int c0z = anchorZ;
        int c1x = anchorX + rotateLocalX(piece.sizeX() - 1, piece.sizeZ() - 1, rot);
        int c1z = anchorZ + rotateLocalZ(piece.sizeX() - 1, piece.sizeZ() - 1, rot);
        int minX = Math.min(c0x, c1x);
        int maxX = Math.max(c0x, c1x);
        int minZ = Math.min(c0z, c1z);
        int maxZ = Math.max(c0z, c1z);
        return new int[]{minX, maxX, minZ, maxZ};
    }

    private static Rotation findAligningRotation(Direction localIncomingFront, Direction requiredWorldFront) {
        for (Rotation rot : Rotation.values()) {
            if (rot.rotate(localIncomingFront) == requiredWorldFront) {
                return rot;
            }
        }
        return Rotation.NONE;
    }

    /**
     * Reusable reskinned Jigsaw brook feature assembler and watertight terrain draper.
     *
     * <p>Assembles {@code 3-5} connected non-overlapping pieces from {@code structureFolder},
     * caps every outgoing water socket with pond/seep/seal terminators, replaces Jigsaw blocks
     * with their {@code final_state}, reskins blocks through {@code reskinMapper}, and drapes
     * the channel watertight onto the {@link WorldGenLevel} surface inside the safe {@code 3x3}
     * chunk write window.
     */
    public static boolean assembleAndPlaceReskinnedBrook(
            WorldGenLevel level,
            ChunkPos center,
            RandomSource random,
            BlockPos origin,
            String structureFolder,
            BiFunction<BlockState, RandomSource, BlockState> reskinMapper
    ) {
        return assembleAndPlaceReskinnedBrook(
                level, center, random, origin, structureFolder, reskinMapper, glassSand(), vitreousStone());
    }

    public static boolean assembleAndPlaceReskinnedBrook(
            WorldGenLevel level,
            ChunkPos center,
            RandomSource random,
            BlockPos origin,
            String structureFolder,
            BiFunction<BlockState, RandomSource, BlockState> reskinMapper,
            BlockState customSynthBank,
            BlockState customSolidRockAnchor
    ) {
        ParsedBrookPiece spring01 = loadBrookPiece(level, structureFolder, "springhead_01");
        ParsedBrookPiece springFork = loadBrookPiece(level, structureFolder, "springhead_fork");
        ParsedBrookPiece sealCap = loadBrookPiece(level, structureFolder, "seal_cap");
        if (spring01.blocks().isEmpty() || sealCap.blocks().isEmpty()) {
            return false;
        }

        boolean forkFirst = !springFork.blocks().isEmpty() && random.nextInt(5) >= 3;
        List<ParsedBrookPiece> springChoices = forkFirst
                ? List.of(springFork, spring01)
                : (springFork.blocks().isEmpty() ? List.of(spring01) : List.of(spring01, springFork));

        List<Rotation> rotations = new ArrayList<>(List.of(Rotation.values()));
        shuffleList(rotations, random);

        List<PlacedPieceInstance> bestAssembly = null;
        List<OpenOutgoingSocket> bestUncapped = List.of();

        outerSearch:
        for (ParsedBrookPiece startPiece : springChoices) {
            for (Rotation startRot : rotations) {
                int midLx = startPiece.sizeX() / 2;
                int midLz = startPiece.sizeZ() / 2;
                int anchorX = origin.getX() - rotateLocalX(midLx, midLz, startRot);
                int anchorZ = origin.getZ() - rotateLocalZ(midLx, midLz, startRot);
                int[] sb = computeRotatedBoundsXZ(startPiece, startRot, anchorX, anchorZ);
                if (!fitsWriteWindowWithBankMargin(center, sb)) {
                    continue;
                }

                List<PlacedPieceInstance> placed = new ArrayList<>(6);
                PlacedPieceInstance rootInst = new PlacedPieceInstance(
                        startPiece, startRot, anchorX, anchorZ, sb[0], sb[1], sb[2], sb[3]);
                placed.add(rootInst);

                if (!allOutgoingCanAtLeastSeal(rootInst, placed, center, sealCap)) {
                    continue;
                }

                Deque<OpenOutgoingSocket> queue = new ArrayDeque<>();
                enqueueOutgoingSockets(rootInst, 1, queue);
                List<OpenOutgoingSocket> uncapped = new ArrayList<>(2);

                int targetStreamPieces = 3 + random.nextInt(2); // 3..4 before terminators -> 3..5 total pieces
                while (!queue.isEmpty()) {
                    OpenOutgoingSocket open = queue.poll();
                    boolean shouldContinueStream = open.depth() <= 2 && placed.size() < targetStreamPieces;

                    PlacedPieceInstance attached = null;
                    if (shouldContinueStream) {
                        List<WeightedPieceChoice> pool = new ArrayList<>(STREAM_SEGMENT_POOL);
                        if (placed.size() >= 3) {
                            pool.removeIf(c -> "fork_y".equals(c.name()));
                        }
                        for (String candName : weightedShuffleNames(pool, random)) {
                            ParsedBrookPiece candPiece = loadBrookPiece(level, structureFolder, candName);
                            attached = tryAttachCandidate(candPiece, open, placed, center, sealCap, true);
                            if (attached != null) {
                                break;
                            }
                        }
                    }

                    if (attached != null) {
                        placed.add(attached);
                        enqueueOutgoingSockets(attached, open.depth() + 1, queue);
                    } else {
                        PlacedPieceInstance termInst = null;
                        List<WeightedPieceChoice> termChoices = List.of(
                                new WeightedPieceChoice("dew_pond_end", 12),
                                new WeightedPieceChoice("mossy_seep_end", 12)
                        );
                        for (String termName : weightedShuffleNames(termChoices, random)) {
                            ParsedBrookPiece termPiece = loadBrookPiece(level, structureFolder, termName);
                            termInst = tryAttachCandidate(termPiece, open, placed, center, sealCap, false);
                            if (termInst != null) {
                                break;
                            }
                        }
                        if (termInst == null) {
                            termInst = tryAttachCandidate(sealCap, open, placed, center, sealCap, false);
                        }
                        if (termInst != null) {
                            placed.add(termInst);
                        } else {
                            uncapped.add(open);
                        }
                    }
                }

                if (placed.size() >= 3 && uncapped.isEmpty()) {
                    bestAssembly = placed;
                    bestUncapped = uncapped;
                    break outerSearch;
                }
                if (bestAssembly == null || (placed.size() > bestAssembly.size() && uncapped.size() <= bestUncapped.size())) {
                    bestAssembly = placed;
                    bestUncapped = uncapped;
                }
            }
        }

        if (bestAssembly == null || bestAssembly.size() < 2) {
            return false;
        }

        Map<Long, AssembledBrookColumn> columns = new LinkedHashMap<>();
        BlockState defaultBed = customSolidRockAnchor != null ? customSolidRockAnchor : vitreousStone();
        BlockState bankCollar = customSynthBank != null ? customSynthBank : glassSand();

        for (PlacedPieceInstance inst : bestAssembly) {
            for (TemplateBlockEntry entry : inst.piece().blocks()) {
                int wx = inst.anchorX() + rotateLocalX(entry.lx(), entry.lz(), inst.rotation());
                int wz = inst.anchorZ() + rotateLocalZ(entry.lx(), entry.lz(), inst.rotation());
                BlockState baseState = (entry.jigsaw() != null) ? entry.jigsaw().finalState() : entry.state();
                baseState = baseState.rotate(inst.rotation());
                BlockState reskinned = reskinMapper.apply(baseState, random);

                AssembledBrookColumn col = columns.computeIfAbsent(packXZ(wx, wz), k -> new AssembledBrookColumn(wx, wz));
                switch (entry.ly()) {
                    case 0 -> col.ly0 = reskinned;
                    case 1 -> col.ly1 = reskinned;
                    case 2 -> col.ly2 = reskinned;
                    case 3 -> col.ly3 = reskinned;
                    default -> {
                    }
                }
            }
        }

        for (OpenOutgoingSocket uncapped : bestUncapped) {
            AssembledBrookColumn col = columns.get(packXZ(uncapped.worldX(), uncapped.worldZ()));
            if (col != null) {
                col.ly1 = bankCollar;
                col.ly2 = Blocks.AIR.defaultBlockState();
            }
        }

        return drapeWatertightBrookColumns(level, center, origin, columns, defaultBed, bankCollar);
    }

    private static PlacedPieceInstance tryAttachCandidate(
            ParsedBrookPiece candPiece,
            OpenOutgoingSocket open,
            List<PlacedPieceInstance> placed,
            ChunkPos center,
            ParsedBrookPiece sealCap,
            boolean requireSealLookahead
    ) {
        if (candPiece == null || candPiece.blocks().isEmpty() || candPiece.incomingSockets().isEmpty()) {
            return null;
        }
        JigsawSocket inSock = candPiece.incomingSockets().get(0);
        Rotation rot = findAligningRotation(inSock.localFront(), open.worldFront().getOpposite());
        int targetInX = open.worldX() + open.worldFront().getStepX();
        int targetInZ = open.worldZ() + open.worldFront().getStepZ();
        int anchorX = targetInX - rotateLocalX(inSock.lx(), inSock.lz(), rot);
        int anchorZ = targetInZ - rotateLocalZ(inSock.lx(), inSock.lz(), rot);
        int[] bounds = computeRotatedBoundsXZ(candPiece, rot, anchorX, anchorZ);

        if (!fitsWriteWindowWithBankMargin(center, bounds)) {
            return null;
        }
        for (PlacedPieceInstance existing : placed) {
            if (existing.intersectsXZ(bounds[0], bounds[1], bounds[2], bounds[3])) {
                return null;
            }
        }

        PlacedPieceInstance inst = new PlacedPieceInstance(
                candPiece, rot, anchorX, anchorZ, bounds[0], bounds[1], bounds[2], bounds[3]);
        if (requireSealLookahead) {
            List<PlacedPieceInstance> nextPlaced = new ArrayList<>(placed.size() + 1);
            nextPlaced.addAll(placed);
            nextPlaced.add(inst);
            if (!allOutgoingCanAtLeastSeal(inst, nextPlaced, center, sealCap)) {
                return null;
            }
        }
        return inst;
    }

    private static boolean allOutgoingCanAtLeastSeal(
            PlacedPieceInstance inst,
            List<PlacedPieceInstance> placedWithInst,
            ChunkPos center,
            ParsedBrookPiece sealCap
    ) {
        for (JigsawSocket out : inst.piece().outgoingSockets()) {
            int wx = inst.anchorX() + rotateLocalX(out.lx(), out.lz(), inst.rotation());
            int wz = inst.anchorZ() + rotateLocalZ(out.lx(), out.lz(), inst.rotation());
            Direction wFront = inst.rotation().rotate(out.localFront());
            OpenOutgoingSocket probe = new OpenOutgoingSocket(wx, wz, wFront, 99);
            if (tryAttachCandidate(sealCap, probe, placedWithInst, center, sealCap, false) == null) {
                return false;
            }
        }
        return true;
    }

    private static void enqueueOutgoingSockets(PlacedPieceInstance inst, int depth, Deque<OpenOutgoingSocket> queue) {
        for (JigsawSocket out : inst.piece().outgoingSockets()) {
            int wx = inst.anchorX() + rotateLocalX(out.lx(), out.lz(), inst.rotation());
            int wz = inst.anchorZ() + rotateLocalZ(out.lx(), out.lz(), inst.rotation());
            Direction wFront = inst.rotation().rotate(out.localFront());
            queue.add(new OpenOutgoingSocket(wx, wz, wFront, depth));
        }
    }

    private static boolean fitsWriteWindowWithBankMargin(ChunkPos center, int[] bounds) {
        return isWithinWriteWindow(center, bounds[0] - 1, bounds[2] - 1)
                && isWithinWriteWindow(center, bounds[1] + 1, bounds[3] + 1);
    }

    private static boolean drapeWatertightBrookColumns(
            WorldGenLevel level,
            ChunkPos center,
            BlockPos origin,
            Map<Long, AssembledBrookColumn> columns,
            BlockState defaultBed,
            BlockState synthBank
    ) {
        if (columns.isEmpty()) {
            return false;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minWorldY = level.getMinY() + 6;
        int maxWorldY = level.getMaxY() - 6;
        int refY = Math.max(minWorldY, Math.min(maxWorldY, origin.getY()));

        List<AssembledBrookColumn> snapshot = new ArrayList<>(columns.values());
        BlockState synthBed = defaultBed;
        for (AssembledBrookColumn col : snapshot) {
            if (!col.isWaterChannel()) {
                continue;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    int nx = col.wx + dx;
                    int nz = col.wz + dz;
                    if (!isWithinWriteWindow(center, nx, nz)) {
                        return false;
                    }
                    columns.computeIfAbsent(packXZ(nx, nz), k -> {
                        AssembledBrookColumn collar = new AssembledBrookColumn(nx, nz);
                        collar.ly0 = synthBed;
                        collar.ly1 = synthBank;
                        collar.ly2 = Blocks.AIR.defaultBlockState();
                        return collar;
                    });
                }
            }
        }

        Map<Long, Integer> groundCache = new HashMap<>();
        int submergedCount = 0;
        for (AssembledBrookColumn col : columns.values()) {
            int g = sampleBrookGroundY(level, center, cursor, groundCache, col.wx, col.wz, refY);
            if (g == Integer.MIN_VALUE) {
                return false;
            }
            cursor.set(col.wx, g + 1, col.wz);
            BlockState above = level.getBlockState(cursor);
            if (!above.getFluidState().isEmpty()) {
                submergedCount++;
            }
        }
        if (submergedCount * 4 > columns.size()) {
            return false;
        }

        Map<Long, Integer> waterYMap = new HashMap<>();
        int globalMinWaterY = Integer.MAX_VALUE;
        int globalMaxWaterY = Integer.MIN_VALUE;

        for (AssembledBrookColumn col : columns.values()) {
            if (!col.isWaterChannel()) {
                continue;
            }
            int minNbG = Integer.MAX_VALUE;
            int maxNbG = Integer.MIN_VALUE;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int ng = sampleBrookGroundY(level, center, cursor, groundCache, col.wx + dx, col.wz + dz, refY);
                    if (ng == Integer.MIN_VALUE) {
                        return false;
                    }
                    if (ng < minNbG) {
                        minNbG = ng;
                    }
                    if (ng > maxNbG) {
                        maxNbG = ng;
                    }
                }
            }
            if (maxNbG - minNbG > 4) {
                return false;
            }
            int wY = Math.max(minWorldY, Math.min(maxWorldY - 4, minNbG));
            waterYMap.put(packXZ(col.wx, col.wz), wY);
            if (wY < globalMinWaterY) {
                globalMinWaterY = wY;
            }
            if (wY > globalMaxWaterY) {
                globalMaxWaterY = wY;
            }
        }

        if (waterYMap.isEmpty() || globalMaxWaterY - globalMinWaterY > 6) {
            return false;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState solidRockAnchor = defaultBed;

        // 1. Place watertight stream beds (anchoring sand/gravel over solid rock), water, and lily pads
        for (AssembledBrookColumn col : columns.values()) {
            if (!col.isWaterChannel()) {
                continue;
            }
            int wY = waterYMap.get(packXZ(col.wx, col.wz));
            int localG = groundCache.get(packXZ(col.wx, col.wz));

            BlockState bedTop = (col.ly0 != null && !col.ly0.isAir() && !col.ly0.is(Blocks.WATER)) ? col.ly0 : defaultBed;
            BlockState bedDeep = isGravitySandOrGravel(bedTop) ? solidRockAnchor : bedTop;
            safeSetBlock(level, center, cursor, col.wx, wY - 2, col.wz, bedDeep);
            safeSetBlock(level, center, cursor, col.wx, wY - 1, col.wz, bedTop);
            safeSetBlock(level, center, cursor, col.wx, wY, col.wz, Blocks.WATER.defaultBlockState());

            boolean calmPool = true;
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                Integer nbW = waterYMap.get(packXZ(col.wx + dir.getStepX(), col.wz + dir.getStepZ()));
                if (nbW != null && nbW != wY) {
                    calmPool = false;
                    break;
                }
            }

            int clearStart = wY + 1;
            if (col.ly2 != null && !col.ly2.isAir()) {
                String ly2Path = BuiltInRegistries.BLOCK.getKey(col.ly2.getBlock()).getPath();
                if ((!ly2Path.contains("lily_pad") && !ly2Path.contains("sanguine_lily")) || calmPool) {
                    safeSetBlock(level, center, cursor, col.wx, wY + 1, col.wz, col.ly2);
                    clearStart = wY + 2;
                }
            }

            int clearTop = Math.min(maxWorldY, Math.max(wY + 3, localG + 2));
            for (int y = clearStart; y <= clearTop; y++) {
                if (canCarveBrookAir(level, center, cursor, col.wx, y, col.wz)) {
                    safeSetBlock(level, center, cursor, col.wx, y, col.wz, air);
                }
            }
        }

        // 2. Place watertight glass_sand, overgrown_aureate_calcite, vitae_moss & overgrown_stone bank collars and flora
        for (AssembledBrookColumn col : columns.values()) {
            if (col.isWaterChannel() || col.ly1 == null || col.ly1.isAir()) {
                continue;
            }
            int localG = groundCache.get(packXZ(col.wx, col.wz));

            int maxAdjWaterY = Integer.MIN_VALUE;
            int minAdjWaterY = Integer.MAX_VALUE;
            int cardinalWaterCount = 0;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    Integer nbW = waterYMap.get(packXZ(col.wx + dx, col.wz + dz));
                    if (nbW != null) {
                        if (nbW > maxAdjWaterY) {
                            maxAdjWaterY = nbW;
                        }
                        if (nbW < minAdjWaterY) {
                            minAdjWaterY = nbW;
                        }
                        if (Math.abs(dx) + Math.abs(dz) == 1) {
                            cardinalWaterCount++;
                        }
                    }
                }
            }

            int bankTopY;
            if (cardinalWaterCount >= 3 && maxAdjWaterY != Integer.MIN_VALUE) {
                bankTopY = maxAdjWaterY;
            } else if (maxAdjWaterY != Integer.MIN_VALUE) {
                bankTopY = Math.max(localG, maxAdjWaterY);
            } else {
                bankTopY = localG;
            }
            bankTopY = Math.max(minWorldY, Math.min(maxWorldY - 4, bankTopY));

            int baseRefY = (minAdjWaterY != Integer.MAX_VALUE)
                    ? Math.min(bankTopY, minAdjWaterY)
                    : Math.min(bankTopY, globalMinWaterY);
            int foundationBottom = Math.max(level.getMinY() + 2, baseRefY - 2);

            BlockState rawFoundation = (col.ly0 != null && !col.ly0.isAir() && !col.ly0.is(Blocks.WATER))
                    ? col.ly0
                    : defaultBed;
            BlockState solidFoundation = isGravitySandOrGravel(rawFoundation) ? solidRockAnchor : rawFoundation;

            for (int y = foundationBottom; y < bankTopY; y++) {
                if (canOverwriteBankGround(level, center, cursor, col.wx, y, col.wz)) {
                    safeSetBlock(level, center, cursor, col.wx, y, col.wz, solidFoundation);
                }
            }

            if (canOverwriteBankGround(level, center, cursor, col.wx, bankTopY, col.wz)) {
                fillFoundationDown(level, center, cursor, col.wx, bankTopY, col.wz, solidFoundation, col.ly1, 2);
            }

            int clearTop = Math.min(maxWorldY, Math.max(bankTopY + 1, localG + 1));
            for (int y = bankTopY + 1; y <= clearTop; y++) {
                if (canCarveBrookAir(level, center, cursor, col.wx, y, col.wz)) {
                    safeSetBlock(level, center, cursor, col.wx, y, col.wz, air);
                }
            }

            if (col.ly2 != null && !col.ly2.isAir()) {
                tryPlaceGladeFlora(level, center, cursor, col.wx, bankTopY + 1, col.wz, col.ly2);
            }
        }

        return true;
    }

    private static int sampleBrookGroundY(
            WorldGenLevel level,
            ChunkPos center,
            BlockPos.MutableBlockPos cursor,
            Map<Long, Integer> cache,
            int x,
            int z,
            int refY
    ) {
        long key = packXZ(x, z);
        Integer cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        if (!isWithinReadWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int top = Math.min(level.getMaxY() - 4, refY + 10);
        int bot = Math.max(level.getMinY() + 4, refY - 12);
        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            BlockState st = level.getBlockState(cursor);
            if (st.isAir() || isFloraOrReplaceable(st) || isCanopyOrTrunkBlock(st)) {
                continue;
            }
            if (!st.getFluidState().isEmpty()) {
                continue;
            }
            if (PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(st)) {
                return Integer.MIN_VALUE;
            }
            if (isGladeGroundOrRock(st)) {
                cache.put(key, y);
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private static boolean canOverwriteBankGround(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int y, int z
    ) {
        if (!isWithinWriteWindow(center, x, z)) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        if (existing == null || existing.isAir()) {
            return true;
        }
        return !PonderosaSpireAmberPineFeature.isTreeTrunkBlock(existing)
                && !PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(existing);
    }

    private static boolean canCarveBrookAir(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int y, int z
    ) {
        if (!isWithinWriteWindow(center, x, z)) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        if (existing == null || existing.isAir()) {
            return true;
        }
        if (existing.getBlock() instanceof StairBlock
                || existing.getBlock() instanceof SlabBlock
                || existing.getBlock() instanceof FenceBlock
                || existing.getBlock() instanceof ChestBlock) {
            return false;
        }
        if (isCanopyOrTrunkBlock(existing)) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(existing.getBlock()).getPath();
        if (path.contains("planks") || path.contains("log") || path.contains("wood")
                || path.contains("chest") || path.contains("lantern")) {
            return false;
        }
        try {
            if (existing.is(BlockTags.LOGS) || existing.is(BlockTags.PLANKS)) {
                return false;
            }
        } catch (IllegalStateException ignored) {
        }
        return true;
    }

    private static List<String> weightedShuffleNames(List<WeightedPieceChoice> pool, RandomSource random) {
        List<WeightedPieceChoice> remaining = new ArrayList<>(pool);
        List<String> ordered = new ArrayList<>(remaining.size());
        while (!remaining.isEmpty()) {
            int totalWeight = 0;
            for (WeightedPieceChoice c : remaining) {
                totalWeight += Math.max(1, c.weight());
            }
            int roll = random.nextInt(totalWeight);
            int acc = 0;
            int pickedIdx = 0;
            for (int i = 0; i < remaining.size(); i++) {
                acc += Math.max(1, remaining.get(i).weight());
                if (roll < acc) {
                    pickedIdx = i;
                    break;
                }
            }
            ordered.add(remaining.remove(pickedIdx).name());
        }
        return ordered;
    }

    private static <T> void shuffleList(List<T> list, RandomSource random) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            T tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }

    private static long packXZ(int x, int z) {
        return (((long) x) << 32) ^ (z & 0xFFFFFFFFL);
    }
}
