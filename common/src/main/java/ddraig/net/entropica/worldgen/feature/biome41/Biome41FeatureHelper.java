package ddraig.net.entropica.worldgen.feature.biome41;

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
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Shared pure-cube block resolvers, chunk-safe write bounds, and moorland ground helpers
 * for Biome #41 ({@code 4.41 Barrow Heath}).
 *
 * <p>Strictly enforces: zero bricks/tiles in natural features, zero checkerboards,
 * zero {@code materia_echo} wood, and zero stairs/slabs/fences/walls.</p>
 */
public final class Biome41FeatureHelper {

    public static final String MOD_ID = "entropica";
    public static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private Biome41FeatureHelper() {}

    public static Block resolveBlock(String path, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
        Block resolved = BuiltInRegistries.BLOCK.getValue(id);
        if (resolved != null && resolved != Blocks.AIR) {
            return resolved;
        }
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    public static BlockState barrowHeathTurf() {
        return resolveBlock("barrow_heath_turf", Blocks.GRASS_BLOCK).defaultBlockState();
    }

    public static BlockState barrowMoss() {
        return resolveBlock("barrow_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState graveMoss() {
        return dryFloraState(resolveBlock("grave_moss", Blocks.MOSS_CARPET));
    }

    public static BlockState rottenPeat() {
        return resolveBlock("rotten_peat", Blocks.MUD).defaultBlockState();
    }

    public static BlockState sepulcherYewLog(Direction.Axis axis) {
        BlockState st = resolveBlock("sepulcher_yew_log", Blocks.DARK_OAK_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState strippedSepulcherYewLog(Direction.Axis axis) {
        BlockState st = resolveBlock("stripped_sepulcher_yew_log", Blocks.STRIPPED_DARK_OAK_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState sepulcherYewWood(Direction.Axis axis) {
        BlockState st = resolveBlock("sepulcher_yew_wood", Blocks.DARK_OAK_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState cairnBellHeather() {
        return dryFloraState(resolveBlock("cairn_bell_heather", Blocks.FERN));
    }

    public static BlockState borealHeather() {
        return dryFloraState(resolveBlock("boreal_heather", Blocks.SHORT_GRASS));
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
        if ("cairn_bell_heather".equals(path)
                || "boreal_heather".equals(path)
                || "grave_moss".equals(path)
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

    public static boolean isNaturalHeathGround(BlockState state) {
        return state != null
                && !state.isAir()
                && state.getFluidState().isEmpty()
                && !isLeaves(state)
                && !isPassThrough(state)
                && !isLogOrStructure(state);
    }

    public static boolean isHeathFloraSoil(BlockState state) {
        if (!isNaturalHeathGround(state)) {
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
        if ("barrow_heath_turf".equals(path) || "barrow_moss".equals(path) || "rotten_peat".equals(path)) {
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
            if (isNaturalHeathGround(below) && isPassThroughDry(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static boolean safeSetBlock(WorldGenLevel level, ChunkPos center, BlockPos pos, BlockState state) {
        if (!isWithinWriteWindow(center, pos.getX(), pos.getZ())) {
            return false;
        }
        if (pos.getY() <= level.getMinY() + 1 || pos.getY() >= level.getMaxY() - 1) {
            return false;
        }
        level.setBlock(pos, state, UPDATE_FLAGS);
        return true;
    }

    public static void tryPlaceDryFlora(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                        int x, int groundY, int z, BlockState flora) {
        if (!isWithinWriteWindow(center, x, z) || flora.isAir()) {
            return;
        }
        cursor.set(x, groundY, z);
        if (!isHeathFloraSoil(level.getBlockState(cursor))) {
            return;
        }
        BlockPos abovePos = new BlockPos(x, groundY + 1, z);
        BlockState above = level.getBlockState(abovePos);
        if (above.isAir() || (above.canBeReplaced() && above.getFluidState().isEmpty())) {
            try {
                if (!flora.canSurvive(level, abovePos)) {
                    return;
                }
            } catch (IllegalStateException | LinkageError ignored) {
            }
            safeSetBlock(level, center, abovePos, flora);
        }
    }
}
