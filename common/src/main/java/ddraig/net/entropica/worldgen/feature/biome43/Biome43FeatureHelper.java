package ddraig.net.entropica.worldgen.feature.biome43;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Shared pure-cube, headless-safe worldgen helper for Biome #43
 * ({@code 4.43 Radiant Fields} — {@code Vitae + Overgrowth} Materia).
 * Strictly zero bricks/tiles, zero checkerboards, zero unique fluids.
 */
public final class Biome43FeatureHelper {

    private Biome43FeatureHelper() {}

    public static Block resolve(String path, Block fallback) {
        return BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path))
                .orElse(fallback);
    }

    public static BlockState axis(Block block, Direction.Axis axis) {
        BlockState st = block.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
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

    public static boolean isMeadowGround(BlockState state) {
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
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.STONE)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("gilded_vitae_turf".equals(path)
                || "vitae_moss".equals(path)
                || "aureate_calcite".equals(path)
                || "overgrown_aureate_calcite".equals(path)
                || "vitae_spring_stone".equals(path)
                || "overgrown_stone".equals(path)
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
            if (isMeadowGround(floor) && (at.isAir() || at.canBeReplaced()) && at.getFluidState().isEmpty()) {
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
        if (below.isAir() || !below.getFluidState().isEmpty() || !isMeadowGround(below)) {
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
