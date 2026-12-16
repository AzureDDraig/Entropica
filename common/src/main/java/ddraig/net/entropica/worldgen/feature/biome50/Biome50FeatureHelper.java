package ddraig.net.entropica.worldgen.feature.biome50;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Optional;

/**
 * Headless-safe block resolver, 3x3 chunk write-window guard, ground-only surface finder,
 * and anti-stacking tree spacing validator for Biome #50 ({@code 4.50 Astral Grove}).
 * <p>
 * Strictly enforces {@code 0} {@code Astral Mirror} blocks in all natural terrain and worldgen features!
 */
public final class Biome50FeatureHelper {

    public static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private Biome50FeatureHelper() {
    }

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

    public static BlockState starSparkleGrass() {
        return resolveBlock("star_sparkle_grass_block", Blocks.GRASS_BLOCK).defaultBlockState();
    }

    public static BlockState starlitLoam() {
        return resolveBlock("starlit_taiga_loam", Blocks.DIRT).defaultBlockState();
    }

    public static BlockState auroralFeatherMoss() {
        return resolveBlock("auroral_feather_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState vitaeMoss() {
        return resolveBlock("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState overgrownStone() {
        return resolveBlock("overgrown_stone", Blocks.MOSSY_COBBLESTONE).defaultBlockState();
    }

    public static BlockState astralMarble() {
        return resolveBlock("astral_marble", Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState runedAstralMarble() {
        return resolveBlock("runed_astral_marble", Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState buddingAstralMarble() {
        return resolveBlock("budding_astral_marble", Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState astralImpactite() {
        return resolveBlock("astral_impactite", Blocks.BLACKSTONE).defaultBlockState();
    }

    public static BlockState buddingAstralImpactite() {
        return resolveBlock("budding_astral_impactite", Blocks.AMETHYST_BLOCK).defaultBlockState();
    }

    public static BlockState astralCrystalBlock() {
        return resolveBlock("astral_crystal_block", Blocks.AMETHYST_BLOCK).defaultBlockState();
    }

    public static BlockState stardustCrystalBlock() {
        return resolveBlock("stardust_crystal_block", Blocks.AMETHYST_BLOCK).defaultBlockState();
    }

    public static BlockState directionalCluster(String id, Direction facing) {
        Block b = resolveBlock(id, Blocks.AMETHYST_CLUSTER);
        BlockState st = b.defaultBlockState();
        if (st.hasProperty(AmethystClusterBlock.FACING)) {
            st = st.setValue(AmethystClusterBlock.FACING, facing);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState liquidStarlightSource() {
        return resolveBlock("liquid_starlight_block", Blocks.WATER).defaultBlockState();
    }

    public static BlockState axisPillar(String id, Direction.Axis axis, Block fallback) {
        BlockState st = resolveBlock(id, fallback).defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            st = st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return st;
    }

    public static BlockState astralWoodLog(Direction.Axis axis) {
        return axisPillar("astral_wood_log", axis, Blocks.DARK_OAK_LOG);
    }

    public static BlockState astralWoodAllBark(Direction.Axis axis) {
        return axisPillar("astral_wood_wood", axis, Blocks.DARK_OAK_WOOD);
    }

    public static BlockState strippedAstralWoodLog(Direction.Axis axis) {
        return axisPillar("stripped_astral_wood_log", axis, Blocks.STRIPPED_BIRCH_LOG);
    }

    public static BlockState constellationWoodLog(Direction.Axis axis) {
        return axisPillar("constellation_wood_log", axis, Blocks.SPRUCE_LOG);
    }

    public static BlockState constellationWoodAllBark(Direction.Axis axis) {
        return axisPillar("constellation_wood_wood", axis, Blocks.SPRUCE_WOOD);
    }

    public static BlockState strippedConstellationWoodLog(Direction.Axis axis) {
        return axisPillar("stripped_constellation_wood_log", axis, Blocks.STRIPPED_WARPED_STEM);
    }

    public static BlockState persistentLeaves(String id) {
        BlockState st = resolveBlock(id, Blocks.AZALEA_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState astralWoodLeaves() {
        return persistentLeaves("astral_wood_leaves");
    }

    public static BlockState constellationWoodLeaves() {
        return persistentLeaves("constellation_wood_leaves");
    }

    public static BlockState stardustBell() {
        return resolveBlock("stardust_bell", Blocks.BLUE_ORCHID).defaultBlockState();
    }

    public static BlockState astralLupine() {
        return resolveBlock("astral_lupine", Blocks.ALLIUM).defaultBlockState();
    }

    public static BlockState silverStarFern() {
        return resolveBlock("silver_star_fern", Blocks.FERN).defaultBlockState();
    }

    public static BlockState stardustAloe() {
        return resolveBlock("stardust_aloe", Blocks.AZURE_BLUET).defaultBlockState();
    }

    public static BlockState auroralLilyPad() {
        return resolveBlock("auroral_lily_pad", Blocks.LILY_PAD).defaultBlockState();
    }

    public static BlockState starDewBeardMoss() {
        return resolveBlock("star_dew_beard_moss", Blocks.HANGING_ROOTS).defaultBlockState();
    }

    public static BlockState astralVeilWillowVine() {
        return resolveBlock("astral_veil_willow_vines", Blocks.WEEPING_VINES).defaultBlockState();
    }

    public static boolean isWithinSafeWriteWindow(ChunkPos centerChunk, BlockPos pos) {
        int minX = centerChunk.getMinBlockX() - 15;
        int maxX = centerChunk.getMaxBlockX() + 15;
        int minZ = centerChunk.getMinBlockZ() - 15;
        int maxZ = centerChunk.getMaxBlockZ() + 15;
        return pos.getX() >= minX && pos.getX() <= maxX && pos.getZ() >= minZ && pos.getZ() <= maxZ;
    }

    public static boolean safeSetBlock(WorldGenLevel level, ChunkPos centerChunk, BlockPos pos, BlockState state) {
        if (!isWithinSafeWriteWindow(centerChunk, pos)) {
            return false;
        }
        if (pos.getY() <= level.getMinY() + 1 || pos.getY() >= level.getMaxY() - 1) {
            return false;
        }
        level.setBlock(pos, state, UPDATE_FLAGS);
        return true;
    }

    private static boolean safeIsTag(BlockState state, net.minecraft.tags.TagKey<Block> tag) {
        try {
            return state.is(tag);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isNaturalGroveGround(BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.getBlock() instanceof LeavesBlock || safeIsTag(state, BlockTags.LEAVES) || safeIsTag(state, BlockTags.LOGS)) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (path.contains("leaves") || path.contains("log") || path.contains("_wood") || path.contains("planks")
                || path.contains("vine") || path.contains("crystal") || path.contains("mirror")) {
            return false;
        }
        return safeIsTag(state, BlockTags.DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.STONE)
                || state.is(Blocks.CALCITE)
                || "star_sparkle_grass_block".equals(path)
                || "starlit_taiga_loam".equals(path)
                || "auroral_feather_moss".equals(path)
                || "vitae_moss".equals(path)
                || "overgrown_stone".equals(path)
                || "astral_marble".equals(path);
    }

    /**
     * Scans downward from the motion-blocking surface through any leaves, logs, vines, or small flora
     * to find genuine solid natural ground (returning {@code Integer.MIN_VALUE} over water or tree tops).
     */
    public static int findGroveGroundY(WorldGenLevel level, int x, int z) {
        int topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        int startY = Math.min(level.getMaxY() - 3, topY + 2);
        int minY = Math.max(level.getMinY() + 4, topY - 22);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = startY; y >= minY; y--) {
            cursor.set(x, y, z);
            BlockState st = level.getBlockState(cursor);
            if (!st.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE;
            }
            if (st.isAir() || st.canBeReplaced()
                    || safeIsTag(st, BlockTags.REPLACEABLE)
                    || safeIsTag(st, BlockTags.FLOWERS)
                    || safeIsTag(st, BlockTags.SMALL_FLOWERS)) {
                continue;
            }
            if (st.getBlock() instanceof LeavesBlock || safeIsTag(st, BlockTags.LEAVES) || safeIsTag(st, BlockTags.LOGS)) {
                return Integer.MIN_VALUE;
            }
            String path = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
            if (path.contains("leaves") || path.contains("log") || path.contains("_wood")) {
                return Integer.MIN_VALUE;
            }
            if (isNaturalGroveGround(st)) {
                return y;
            }
            return Integer.MIN_VALUE;
        }
        return Integer.MIN_VALUE;
    }

    /**
     * Prevents tree-on-tree stacking or overlapping trunks by ensuring no existing logs or leaves occupy
     * the lateral trunk column or lower canopy clearance volume.
     */
    public static boolean hasClearTreeSpace(WorldGenLevel level, BlockPos baseGround, int trunkCheckRadius, int height) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = 1; dy <= height; dy++) {
            int rad = dy <= 4 ? Math.max(2, trunkCheckRadius - 1) : trunkCheckRadius;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    cursor.set(baseGround.getX() + dx, baseGround.getY() + dy, baseGround.getZ() + dz);
                    BlockState st = level.getBlockState(cursor);
                    if (st.isAir()) {
                        continue;
                    }
                    if (!st.getFluidState().isEmpty()) {
                        return false;
                    }
                    if (st.getBlock() instanceof LeavesBlock || safeIsTag(st, BlockTags.LOGS) || safeIsTag(st, BlockTags.LEAVES)) {
                        return false;
                    }
                    String path = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
                    if (path.contains("log") || path.contains("leaves") || path.contains("_wood") || path.contains("planks")) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public static void placePlantSafe(WorldGenLevel level, ChunkPos centerChunk, BlockPos pos, BlockState plantState) {
        if (!isWithinSafeWriteWindow(centerChunk, pos)) {
            return;
        }
        if (!level.getBlockState(pos).isAir()) {
            return;
        }
        if (plantState.getBlock() instanceof DoublePlantBlock) {
            if (!level.getBlockState(pos.above()).isAir()) {
                return;
            }
            safeSetBlock(level, centerChunk, pos, plantState.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
            safeSetBlock(level, centerChunk, pos.above(), plantState.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
        } else {
            safeSetBlock(level, centerChunk, pos, plantState);
        }
    }
}
