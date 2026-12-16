package ddraig.net.entropica.worldgen.feature.biome48;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Optional;

/**
 * Shared worldgen helper for Biome #48 ({@code 4.48 Dust-Silt Heath}, {@code entropica:dust_silt_heath}).
 * Enforces barren wind-scoured terrain, solid non-falling backing beneath Grey Sand &amp; Gravel deposits,
 * strict ground-only anti-stacking tree checks, and Option 0 block/flora reuse.
 */
public final class Biome48FeatureHelper {

    public static final int UPDATE_FLAGS = Biome46FeatureHelper.UPDATE_FLAGS;

    private Biome48FeatureHelper() {
    }

    public static Block resolveBlock(String path, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path);
        Optional<Block> opt = BuiltInRegistries.BLOCK.getOptional(id);
        if (opt.isPresent() && opt.get() != Blocks.AIR) {
            return opt.get();
        }
        return fallback;
    }

    public static BlockState silverPineLog(Direction.Axis axis) {
        BlockState st = resolveBlock("silver_pine_log", Blocks.SPRUCE_LOG).defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            st = st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return st;
    }

    public static BlockState spruceLog(Direction.Axis axis) {
        return Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState heathConiferLeaves(RandomSource random) {
        Block leaf = random.nextInt(5) < 3
                ? resolveBlock("silver_pine_leaves", Blocks.SPRUCE_LEAVES)
                : Blocks.SPRUCE_LEAVES;
        BlockState st = leaf.defaultBlockState();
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

    public static BlockState greySand() {
        return resolveBlock("grey_sand", Blocks.SAND).defaultBlockState();
    }

    public static BlockState windScouredLoess() {
        return resolveBlock("wind_scoured_loess", Blocks.COARSE_DIRT).defaultBlockState();
    }

    public static BlockState coarseGravel() {
        return resolveBlock("coarse_gravel", Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState abrasiveGritDrift() {
        return resolveBlock("abrasive_grit_drift", Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState overgrownStone() {
        return resolveBlock("overgrown_stone", Blocks.MOSSY_COBBLESTONE).defaultBlockState();
    }

    public static BlockState windBlownDustScrub() {
        return resolveBlock("wind_blown_dust_scrub", Blocks.DEAD_BUSH).defaultBlockState();
    }

    public static BlockState auraDriftSedge() {
        return resolveBlock("aura_drift_sedge", Blocks.SHORT_GRASS).defaultBlockState();
    }

    public static BlockState borealHeather() {
        return resolveBlock("boreal_heather", Blocks.DEAD_BUSH).defaultBlockState();
    }

    public static BlockState cairnBellHeather() {
        return resolveBlock("cairn_bell_heather", Blocks.SHORT_GRASS).defaultBlockState();
    }

    public static BlockState silverNeedleCarpet() {
        return resolveBlock("silver_needle_carpet", Blocks.SHORT_GRASS).defaultBlockState();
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

    /**
     * Places a surface deposit block (including gravity Grey Sand / Gravel) while guaranteeing a solid,
     * non-falling Wind-Scoured Loess or Stone block directly underneath so cave ceilings never collapse.
     */
    public static boolean setSupportedDeposit(WorldGenLevel level, ChunkPos center, BlockPos pos, BlockState depositState) {
        BlockPos belowPos = pos.below();
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, pos.getX(), pos.getZ())) {
            return false;
        }
        BlockState below = level.getBlockState(belowPos);
        if (below.isAir() || !below.getFluidState().isEmpty() || below.is(Blocks.SAND) || below.is(Blocks.GRAVEL)
                || "grey_sand".equals(BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath())) {
            setBlockSafe(level, center, belowPos, windScouredLoess());
        }
        return setBlockSafe(level, center, pos, depositState);
    }

    public static boolean isHeathGround(BlockState state) {
        if (Biome46FeatureHelper.isStrictTreeNaturalGround(state)) {
            return true;
        }
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.is(Blocks.COARSE_DIRT) || state.is(Blocks.GRAVEL) || state.is(Blocks.SAND) || state.is(Blocks.STONE)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "grey_sand".equals(path)
                || "wind_scoured_loess".equals(path)
                || "coarse_gravel".equals(path)
                || "abrasive_grit_drift".equals(path);
    }

    public static int findGroundY(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int refY, int z) {
        if (!Biome46FeatureHelper.isWithinReadWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int top = Math.min(level.getMaxY() - 3, refY + 4);
        int bot = Math.max(level.getMinY() + 2, refY - 6);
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
            if (isHeathGround(g) && Biome46FeatureHelper.isDryReplaceable(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static boolean tryPlaceHeathPlant(WorldGenLevel level, ChunkPos center, BlockPos pos, BlockState plantState) {
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, pos.getX(), pos.getZ())) {
            return false;
        }
        BlockState cur = level.getBlockState(pos);
        BlockState below = level.getBlockState(pos.below());
        if (!Biome46FeatureHelper.isDryReplaceable(cur) || !isHeathGround(below)) {
            return false;
        }
        if (plantState.canSurvive(level, pos)) {
            return setBlockSafe(level, center, pos, plantState);
        }
        return false;
    }
}
