package ddraig.net.entropica.worldgen.feature.biome49;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
import ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.Optional;

/**
 * Shared headless-safe worldgen helper for Biome #49 ({@code 4.49 Crimson Orchard}, {@code entropica:crimson_orchard}).
 * Enforces:
 * <ul>
 *   <li>Strict ground-only anti-stacking checks for {@code Blood-Root Iron-Oak} trees and copses (never on leaves, logs, water, or structures).</li>
 *   <li>Solid non-falling {@code Sanguine Stone} backing beneath {@code Red Clay Sand} gorge terraces and {@code Sanguine Wells}.</li>
 *   <li>Safe {@code 3x3} chunk write-window clamping and {@code BuiltInRegistries} block resolution without triggering {@code ModBlocks.<clinit>}.</li>
 * </ul>
 */
public final class Biome49FeatureHelper {

    public static final int UPDATE_FLAGS = Biome46FeatureHelper.UPDATE_FLAGS;

    private Biome49FeatureHelper() {
    }

    public static Block resolveBlock(String path, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path);
        Optional<Block> opt = BuiltInRegistries.BLOCK.getOptional(id);
        if (opt.isPresent() && opt.get() != Blocks.AIR) {
            return opt.get();
        }
        return fallback;
    }

    public static BlockState sinewBladeTurf() {
        return resolveBlock("sinew_blade_turf", Blocks.GRASS_BLOCK).defaultBlockState();
    }

    public static BlockState sinewBladeTurfSlab() {
        BlockState st = resolveBlock("sinew_blade_turf_slab", Blocks.STONE_SLAB).defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState sanguineStone() {
        return resolveBlock("sanguine_stone", Blocks.STONE).defaultBlockState();
    }

    public static BlockState redClaySand() {
        return resolveBlock("red_clay_sand", Blocks.RED_SAND).defaultBlockState();
    }

    public static BlockState crimsonRidgeMoss() {
        return resolveBlock("crimson_ridge_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState bloodRootIronOakLog(Direction.Axis axis) {
        BlockState st = resolveBlock("blood_root_iron_oak_log", Blocks.DARK_OAK_LOG).defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            st = st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return st;
    }

    public static BlockState bloodRootIronOakWood(Direction.Axis axis) {
        BlockState st = resolveBlock("blood_root_iron_oak_wood", Blocks.DARK_OAK_WOOD).defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            st = st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return st;
    }

    public static BlockState bloodRootIronOakLeaves() {
        BlockState st = resolveBlock("blood_root_iron_oak_leaves", Blocks.DARK_OAK_LEAVES).defaultBlockState();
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

    public static BlockState redAlgae(boolean waterlogged) {
        BlockState st = resolveBlock("red_algae", Blocks.MOSS_CARPET).defaultBlockState();
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        }
        return st;
    }

    public static BlockState sanguineLily() {
        return resolveBlock("sanguine_lily", Blocks.LILY_PAD).defaultBlockState();
    }

    public static BlockState bloodRootSucculent() {
        return resolveBlock("blood_root_succulent", Blocks.POPPY).defaultBlockState();
    }

    public static BlockState sanguineChaliceBloom() {
        return resolveBlock("sanguine_chalice_bloom", Blocks.POPPY).defaultBlockState();
    }

    public static BlockState crimsonVeinFern() {
        return resolveBlock("crimson_vein_fern", Blocks.FERN).defaultBlockState();
    }

    public static BlockState bloodTendrilBramble(Direction facing) {
        BlockState st = resolveBlock("blood_tendril_bramble", Blocks.DEAD_BUSH).defaultBlockState();
        if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, facing);
        }
        return st;
    }

    public static BlockState sanguineCliffTendril(Direction facing) {
        BlockState st = resolveBlock("sanguine_cliff_tendril", Blocks.VINE).defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && facing.getAxis().isHorizontal()) {
            st = st.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        } else if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, facing);
        }
        return st;
    }

    public static BlockState sanguineFungalShelfCap(Direction facing) {
        BlockState st = resolveBlock("sanguine_fungal_shelf_cap", Blocks.RED_MUSHROOM).defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && facing.getAxis().isHorizontal()) {
            st = st.setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        } else if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, facing);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static boolean setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos pos, BlockState state) {
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, pos.getX(), pos.getZ())) {
            return false;
        }
        if (pos.getY() <= level.getMinY() + 1 || pos.getY() >= level.getMaxY() - 1) {
            return false;
        }
        level.setBlock(pos, state, UPDATE_FLAGS);
        return true;
    }

    public static boolean setSupportedClayOrTurf(WorldGenLevel level, ChunkPos center, BlockPos pos, BlockState topState) {
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, pos.getX(), pos.getZ())) {
            return false;
        }
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        String belowPath = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        if (below.isAir() || !below.getFluidState().isEmpty()
                || below.is(Blocks.SAND) || below.is(Blocks.RED_SAND) || below.is(Blocks.GRAVEL)
                || "red_clay_sand".equals(belowPath)) {
            setBlockSafe(level, center, belowPos, sanguineStone());
        }
        return setBlockSafe(level, center, pos, topState);
    }

    public static boolean isStrictOrchardTreeGround(BlockState state) {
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
        return "sinew_blade_turf".equals(path)
                || "crimson_ridge_moss".equals(path)
                || "vitae_moss".equals(path)
                || "overgrown_stone".equals(path);
    }

    public static boolean isOrchardGroundOrStone(BlockState state) {
        if (isStrictOrchardTreeGround(state)) {
            return true;
        }
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.getBlock() instanceof SlabBlock
                || state.getBlock() instanceof StairBlock
                || state.getBlock() instanceof FenceBlock
                || PonderosaSpireAmberPineFeature.isLeavesOrCapBlock(state)
                || PonderosaSpireAmberPineFeature.isTreeTrunkBlock(state)) {
            return false;
        }
        if (state.is(Blocks.STONE) || state.is(Blocks.RED_SAND) || state.is(Blocks.TERRACOTTA)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "sanguine_stone".equals(path) || "red_clay_sand".equals(path);
    }

    public static boolean isOrchardFloraOrAir(BlockState state) {
        if (state == null || state.isAir() || state.canBeReplaced()) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "sanguine_chalice_bloom".equals(path)
                || "crimson_vein_fern".equals(path)
                || "blood_root_succulent".equals(path)
                || "blood_tendril_bramble".equals(path)
                || "red_algae".equals(path)
                || "short_grass".equals(path)
                || "fern".equals(path);
    }

    public static boolean hasClearTreeSpace(WorldGenLevel level, ChunkPos center, BlockPos trunkBase, int height, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = 0; dy <= height + 2; dy++) {
            int r = (dy <= 1) ? 1 : radius;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    int wx = trunkBase.getX() + dx;
                    int wz = trunkBase.getZ() + dz;
                    if (!Biome46FeatureHelper.isWithinReadWindow(center, wx, wz)) {
                        return false;
                    }
                    cursor.set(wx, trunkBase.getY() + dy, wz);
                    BlockState st = level.getBlockState(cursor);
                    if (!st.getFluidState().isEmpty()) {
                        return false;
                    }
                    if (PonderosaSpireAmberPineFeature.isTreeTrunkBlock(st)
                            || PonderosaSpireAmberPineFeature.isLeavesOrCapBlock(st)
                            || PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(st)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public static int findOrchardGroundY(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int refY, int z) {
        if (!Biome46FeatureHelper.isWithinReadWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int top = Math.min(level.getMaxY() - 3, refY + 5);
        int bot = Math.max(level.getMinY() + 2, refY - 7);
        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            BlockState g = level.getBlockState(cursor);
            if (!g.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE;
            }
            if (Biome46FeatureHelper.isCanopyOrTrunkBlock(g)) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isOrchardGroundOrStone(g) && isOrchardFloraOrAir(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static boolean tryPlaceOrchardPlant(WorldGenLevel level, ChunkPos center, BlockPos pos, BlockState plantState) {
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, pos.getX(), pos.getZ())) {
            return false;
        }
        BlockState cur = level.getBlockState(pos);
        BlockState below = level.getBlockState(pos.below());
        if (!isOrchardFloraOrAir(cur) || !isOrchardGroundOrStone(below)) {
            return false;
        }
        if (plantState.canSurvive(level, pos)) {
            return setBlockSafe(level, center, pos, plantState);
        }
        return false;
    }

    public static boolean placeBloodRootIronOakTree(WorldGenLevel level, ChunkPos center, RandomSource random, BlockPos basePos, int height, boolean grandCanopy) {
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, basePos.getX(), basePos.getZ())) {
            return false;
        }
        BlockState ground = level.getBlockState(basePos.below());
        if (!isStrictOrchardTreeGround(ground)) {
            return false;
        }
        int checkRadius = grandCanopy ? 3 : 2;
        if (!hasClearTreeSpace(level, center, basePos, height, checkRadius)) {
            return false;
        }

        // Convert Dirt beneath root flare to Sinew-Blade Turf / Sanguine root anchor
        setBlockSafe(level, center, basePos.below(), Blocks.DIRT.defaultBlockState());

        // Main vertical Blood-Root Iron-Oak trunk
        for (int dy = 0; dy < height; dy++) {
            setBlockSafe(level, center, basePos.above(dy), bloodRootIronOakLog(Direction.Axis.Y));
        }

        // Gnarled crimson buttress roots on grand orchard oaks
        if (grandCanopy) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos rootPos = basePos.relative(dir);
                if (isOrchardGroundOrStone(level.getBlockState(rootPos.below()))
                        && isOrchardFloraOrAir(level.getBlockState(rootPos))) {
                    setBlockSafe(level, center, rootPos, bloodRootIronOakWood(Direction.Axis.Y));
                    if (random.nextBoolean() && isOrchardFloraOrAir(level.getBlockState(rootPos.above()))) {
                        setBlockSafe(level, center, rootPos.above(), bloodRootIronOakWood(Direction.Axis.Y));
                    }
                }
            }
        }

        // Trunk-mounted Sanguine Fungal Shelf-Caps (1-2 per mature tree)
        if (height >= 6) {
            Direction shelfDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos shelfPos = basePos.above(2 + random.nextInt(2)).relative(shelfDir);
            if (level.getBlockState(shelfPos).isAir()) {
                BlockState shelf = sanguineFungalShelfCap(shelfDir);
                if (shelf.canSurvive(level, shelfPos)) {
                    setBlockSafe(level, center, shelfPos, shelf);
                }
            }
        }

        // Outward crimson oak boughs + layered dark-red foliage crown
        BlockState leaves = bloodRootIronOakLeaves();
        int crownBase = height - (grandCanopy ? 3 : 2);
        int crownTop = height + 1;
        for (int cy = crownBase; cy <= crownTop; cy++) {
            int rad;
            if (cy == crownTop) {
                rad = 1;
            } else if (cy == crownBase) {
                rad = grandCanopy ? 2 : 2;
            } else {
                rad = grandCanopy ? 3 : 2;
            }
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) == rad && Math.abs(dz) == rad && (cy == crownTop || random.nextInt(3) != 0)) {
                        continue;
                    }
                    BlockPos lp = basePos.offset(dx, cy, dz);
                    if (level.getBlockState(lp).isAir()) {
                        setBlockSafe(level, center, lp, leaves);
                    }
                }
            }
        }

        if (grandCanopy) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos bough = basePos.above(height - 2).relative(dir);
                setBlockSafe(level, center, bough, bloodRootIronOakLog(dir.getAxis()));
                BlockPos tip = bough.relative(dir);
                if (level.getBlockState(tip).isAir()) {
                    setBlockSafe(level, center, tip, leaves);
                }
            }
        }
        return true;
    }
}
