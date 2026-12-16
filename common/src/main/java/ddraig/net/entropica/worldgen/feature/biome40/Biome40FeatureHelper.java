package ddraig.net.entropica.worldgen.feature.biome40;

import ddraig.net.entropica.block.MateriaEchoFruitBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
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

/**
 * Shared pure-cube block resolvers, chunk-safe bounds checks, and orchard soil/flora helpers
 * for Biome #40 ({@code 4.40 Blighted Orchard}).
 *
 * <p>Strictly enforces: zero {@code necrotic_soil}, zero {@code materia_echo} wood, and zero
 * stairs/slabs/fences/walls in natural features.</p>
 */
public final class Biome40FeatureHelper {

    public static final String MOD_ID = "entropica";
    public static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private Biome40FeatureHelper() {}

    public static Block resolveBlock(String path, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
        Block resolved = BuiltInRegistries.BLOCK.getValue(id);
        if (resolved != null && resolved != Blocks.AIR) {
            return resolved;
        }
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    public static BlockState blightedBarkMulch() {
        return resolveBlock("blighted_bark_mulch", Blocks.PODZOL).defaultBlockState();
    }

    public static BlockState blightFungalCapBlock() {
        return resolveBlock("blight_fungal_cap_block", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState rottenPeat() {
        return resolveBlock("rotten_peat", Blocks.MUD).defaultBlockState();
    }

    public static BlockState blightThornLog(Direction.Axis axis) {
        BlockState st = resolveBlock("blight_thorn_log", Blocks.DARK_OAK_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState strippedBlightThornLog(Direction.Axis axis) {
        BlockState st = resolveBlock("stripped_blight_thorn_log", Blocks.STRIPPED_DARK_OAK_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState blightThornWood(Direction.Axis axis) {
        BlockState st = resolveBlock("blight_thorn_wood", Blocks.DARK_OAK_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState blightThornLeaves() {
        BlockState st = resolveBlock("blight_thorn_leaves", Blocks.OAK_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState blightBlossomBell() {
        return dryFloraState(resolveBlock("blight_blossom_bell", Blocks.DANDELION));
    }

    public static BlockState sootVeilBlightCap() {
        return dryFloraState(resolveBlock("soot_veil_blight_cap", Blocks.BROWN_MUSHROOM));
    }

    public static BlockState borealHeather() {
        return dryFloraState(resolveBlock("boreal_heather", Blocks.FERN));
    }

    public static BlockState bloodTendrilBramble() {
        return dryFloraState(resolveBlock("blood_tendril_bramble", Blocks.SWEET_BERRY_BUSH));
    }

    public static BlockState echoFruitState(int age) {
        BlockState st = resolveBlock("materia_echo_fruit", Blocks.AIR).defaultBlockState();
        if (st.hasProperty(MateriaEchoFruitBlock.AGE)) {
            st = st.setValue(MateriaEchoFruitBlock.AGE, Math.max(0, Math.min(2, age)));
        }
        return st;
    }

    public static BlockState blightShelfCapFacing(Direction outward) {
        BlockState st = resolveBlock("blight_fungal_shelf_cap", Blocks.AIR).defaultBlockState();
        if (st.isAir()) {
            return st;
        }
        if (st.hasProperty(HorizontalDirectionalBlock.FACING) && outward.getAxis().isHorizontal()) {
            st = st.setValue(HorizontalDirectionalBlock.FACING, outward);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState dryFloraState(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static boolean isWithinWriteWindow(ChunkPos center, int x, int z) {
        int minX = (center.x << 4) - 14;
        int maxX = (center.x << 4) + 29;
        int minZ = (center.z << 4) - 14;
        int maxZ = (center.z << 4) + 29;
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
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

    public static boolean isLogOrStructure(BlockState state) {
        return ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(state);
    }

    public static boolean isPassThrough(BlockState state) {
        if (state == null || state.isAir() || state.canBeReplaced() || isLeaves(state)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("blight_blossom_bell".equals(path)
                || "soot_veil_blight_cap".equals(path)
                || "boreal_heather".equals(path)
                || "blood_tendril_bramble".equals(path)
                || "blight_fungal_shelf_cap".equals(path)
                || "materia_echo_fruit".equals(path)) {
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

    public static boolean isNaturalOrchardGround(BlockState state) {
        return state != null
                && !state.isAir()
                && state.getFluidState().isEmpty()
                && !isLeaves(state)
                && !isPassThrough(state)
                && !isLogOrStructure(state);
    }

    public static boolean isOrchardFloraSoil(BlockState state) {
        if (!isNaturalOrchardGround(state)) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MUD)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("blighted_bark_mulch".equals(path) || "rotten_peat".equals(path)) {
            return true;
        }
        try {
            return state.is(BlockTags.DIRT);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static int findGroundYNear(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                      int x, int startY, int z, int upSearch, int downSearch) {
        if (!isWithinWriteWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int top = Math.min(level.getMaxY() - 2, startY + upSearch);
        int bot = Math.max(level.getMinY() + 2, startY - Math.max(downSearch, 24));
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
            if (isNaturalOrchardGround(below) && isPassThroughDry(above)) {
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

    public static void fillFoundationDown(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                          int x, int topY, int z, BlockState subFill, BlockState topBlock, int maxDepth) {
        safeSetBlock(level, center, cursor, x, topY, z, topBlock);
        for (int d = 1; d <= maxDepth; d++) {
            int y = topY - d;
            if (y <= level.getMinY() + 1) {
                break;
            }
            cursor.set(x, y, z);
            BlockState cur = level.getBlockState(cursor);
            if (cur.isAir() || !cur.getFluidState().isEmpty() || isPassThrough(cur)) {
                safeSetBlock(level, center, cursor, x, y, z, subFill);
            } else {
                break;
            }
        }
    }

    public static void tryAttachShelfCap(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         int barkX, int barkY, int barkZ, Direction outward) {
        BlockState shelf = blightShelfCapFacing(outward);
        if (shelf.isAir()) {
            return;
        }
        int sx = barkX + outward.getStepX();
        int sz = barkZ + outward.getStepZ();
        if (!isWithinWriteWindow(center, sx, sz) || barkY <= level.getMinY() + 1 || barkY >= level.getMaxY() - 1) {
            return;
        }
        cursor.set(barkX, barkY, barkZ);
        BlockState support = level.getBlockState(cursor);
        if (support.isAir() || !support.getFluidState().isEmpty() || isPassThrough(support)) {
            return;
        }
        cursor.set(sx, barkY, sz);
        if (level.getBlockState(cursor).isAir()) {
            try {
                if (!shelf.canSurvive(level, new BlockPos(sx, barkY, sz))) {
                    return;
                }
            } catch (IllegalStateException | LinkageError ignored) {
            }
            level.setBlock(cursor, shelf, UPDATE_FLAGS);
        }
    }
}
