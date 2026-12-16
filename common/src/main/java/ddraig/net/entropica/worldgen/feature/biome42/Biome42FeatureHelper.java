package ddraig.net.entropica.worldgen.feature.biome42;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/**
 * Shared pure-cube, headless-safe worldgen helper for Biome #42
 * ({@code 4.42 Void-Touched Grasslands} — {@code Null-U + Overgrowth} Materia).
 * Strictly zero bricks/tiles, zero checkerboards, zero stairs/slabs/fences/walls.
 */
public final class Biome42FeatureHelper {

    private Biome42FeatureHelper() {}

    public static Block resolve(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }

    public static BlockState axis(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static boolean isPrairieGround(BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(state)) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.STONE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.DEEPSLATE)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("null_clover_turf".equals(path)
                || "void_stone".equals(path)
                || "fissured_void_rock".equals(path)
                || path.endsWith("_turf")
                || path.endsWith("_moss")) {
            return true;
        }
        try {
            return state.is(BlockTags.DIRT) || state.is(BlockTags.BASE_STONE_OVERWORLD);
        } catch (IllegalStateException | LinkageError ignored) {
            return false;
        }
    }

    @Nullable
    public static BlockPos findDryGround(WorldGenLevel level, BlockPos origin, int searchSpan) {
        for (int dy = searchSpan; dy >= -searchSpan; dy--) {
            BlockPos check = origin.offset(0, dy, 0);
            BlockState floor = level.getBlockState(check.below());
            BlockState at = level.getBlockState(check);
            if (isPrairieGround(floor) && (at.isAir() || at.canBeReplaced()) && at.getFluidState().isEmpty()) {
                return check;
            }
        }
        return null;
    }

    public static void setIfAirOrReplaceable(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState cur = level.getBlockState(pos);
        if (cur.isAir() || (cur.canBeReplaced() && cur.getFluidState().isEmpty())) {
            level.setBlock(pos, state, 2);
        }
    }

    public static boolean safeCanSurvive(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState below = level.getBlockState(pos.below());
        if (below.isAir() || !below.getFluidState().isEmpty() || !isPrairieGround(below)) {
            return false;
        }
        try {
            return state.canSurvive(level, pos);
        } catch (IllegalStateException | LinkageError ignored) {
            return true;
        }
    }

    public static void setFloraIfValid(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState cur = level.getBlockState(pos);
        if ((cur.isAir() || (cur.canBeReplaced() && cur.getFluidState().isEmpty()))
                && cur.getFluidState().isEmpty()
                && safeCanSurvive(level, pos, state)) {
            level.setBlock(pos, state, 2);
        }
    }
}
