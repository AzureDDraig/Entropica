package ddraig.net.entropica.worldgen.feature.biome19;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Shared bootstrap-safe block state resolvers, terrain grounding checks,
 * and 3x3 chunk write-window guards (plus full {@link ServerLevel} sapling-growth support)
 * for Biome #19 ({@code 3.19 Silver-Pine Taiga}).
 */
public final class Biome19FeatureHelper {

    public static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    public static final ResourceLocation SILVER_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_wood");
    public static final ResourceLocation STRIPPED_SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_silver_pine_log");
    public static final ResourceLocation STRIPPED_SILVER_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_silver_pine_wood");
    public static final ResourceLocation SILVER_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_planks");
    public static final ResourceLocation SILVER_PINE_STAIRS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_stairs");
    public static final ResourceLocation SILVER_PINE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_slab");
    public static final ResourceLocation SILVER_PINE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_fence");
    public static final ResourceLocation SILVER_PINE_BARREL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_barrel");
    public static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_leaves");
    public static final ResourceLocation SILVER_PINE_SAPLING_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_sapling");

    public static final ResourceLocation SILVER_NEEDLE_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_needle_carpet");
    public static final ResourceLocation SILVER_PINE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_lantern");
    public static final ResourceLocation SILVER_WINTERGREEN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_wintergreen");

    public static final ResourceLocation VITAE_SPRING_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_spring_stone");
    public static final ResourceLocation BLUE_FROZEN_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blue_frozen_moss");
    public static final ResourceLocation BLUE_FROZEN_MOSS_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blue_frozen_moss_carpet");
    public static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    public static final ResourceLocation TOUGH_FIBER_ROPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tough_fiber_rope");
    public static final ResourceLocation TAIGA_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "taiga_glass");
    public static final ResourceLocation OVERGROWTH_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrowth_glass");
    public static final ResourceLocation MIST_VEIL_FERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mist_veil_fern");
    public static final ResourceLocation RIMEBLOOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rimebloom");
    public static final ResourceLocation AURORAL_BUTTERCUP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "auroral_buttercup");
    public static final ResourceLocation FROST_FUNGAL_SHELF_CAP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frost_fungal_shelf_cap");
    public static final ResourceLocation ENTROPIC_ORE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "entropic_ore");

    private Biome19FeatureHelper() {}

    public static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    public static BlockState silverPineLog(Direction.Axis axis) {
        BlockState state = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState silverPineWood(Direction.Axis axis) {
        BlockState state = resolveBlock(SILVER_PINE_WOOD_ID, Blocks.SPRUCE_WOOD).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState strippedSilverPineLog(Direction.Axis axis) {
        BlockState state = resolveBlock(STRIPPED_SILVER_PINE_LOG_ID, Blocks.STRIPPED_SPRUCE_LOG).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState strippedSilverPineWood(Direction.Axis axis) {
        BlockState state = resolveBlock(STRIPPED_SILVER_PINE_WOOD_ID, Blocks.STRIPPED_SPRUCE_WOOD).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState silverPinePlanks() {
        return resolveBlock(SILVER_PINE_PLANKS_ID, Blocks.SPRUCE_PLANKS).defaultBlockState();
    }

    public static BlockState silverPineStairs(Direction facing, Half half) {
        BlockState state = resolveBlock(SILVER_PINE_STAIRS_ID, Blocks.SPRUCE_STAIRS).defaultBlockState();
        if (state.hasProperty(StairBlock.FACING)) {
            state = state.setValue(StairBlock.FACING, facing);
        }
        if (state.hasProperty(StairBlock.HALF)) {
            state = state.setValue(StairBlock.HALF, half);
        }
        return state;
    }

    public static BlockState silverPineSlab(SlabType type) {
        BlockState state = resolveBlock(SILVER_PINE_SLAB_ID, Blocks.SPRUCE_SLAB).defaultBlockState();
        if (state.hasProperty(SlabBlock.TYPE)) {
            state = state.setValue(SlabBlock.TYPE, type);
        }
        return state;
    }

    public static BlockState silverPineFence() {
        return resolveBlock(SILVER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE).defaultBlockState();
    }

    public static BlockState silverPineBarrel(Direction facing) {
        BlockState state = resolveBlock(SILVER_PINE_BARREL_ID, Blocks.BARREL).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, facing);
        }
        return state;
    }

    public static BlockState persistentSilverPineLeaves() {
        BlockState state = resolveBlock(SILVER_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.PERSISTENT)) {
            state = state.setValue(BlockStateProperties.PERSISTENT, true);
        }
        return state;
    }

    public static BlockState silverPineSapling() {
        return resolveBlock(SILVER_PINE_SAPLING_ID, Blocks.SPRUCE_SAPLING).defaultBlockState();
    }

    public static BlockState silverNeedleCarpet() {
        return resolveBlock(SILVER_NEEDLE_CARPET_ID, Blocks.MOSS_CARPET).defaultBlockState();
    }

    public static BlockState silverPineLantern(boolean hanging) {
        BlockState state = resolveBlock(SILVER_PINE_LANTERN_ID, Blocks.LANTERN).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HANGING)) {
            state = state.setValue(BlockStateProperties.HANGING, hanging);
        }
        return state;
    }

    public static BlockState silverWintergreen() {
        BlockState state = resolveBlock(SILVER_WINTERGREEN_ID, Blocks.SWEET_BERRY_BUSH).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.AGE_3)) {
            state = state.setValue(BlockStateProperties.AGE_3, 2);
        } else if (state.hasProperty(BlockStateProperties.AGE_2)) {
            state = state.setValue(BlockStateProperties.AGE_2, 2);
        }
        return state;
    }

    public static BlockState vitaeSpringStone() {
        return resolveBlock(VITAE_SPRING_STONE_ID, Blocks.TUFF).defaultBlockState();
    }

    public static BlockState blueFrozenMoss() {
        return resolveBlock(BLUE_FROZEN_MOSS_ID, Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState blueFrozenMossCarpet() {
        return resolveBlock(BLUE_FROZEN_MOSS_CARPET_ID, Blocks.MOSS_CARPET).defaultBlockState();
    }

    public static BlockState coarseGravel() {
        return resolveBlock(COARSE_GRAVEL_ID, Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState toughFiberRope() {
        return resolveBlock(TOUGH_FIBER_ROPE_ID, Blocks.SPRUCE_FENCE).defaultBlockState();
    }

    public static BlockState taigaGlass() {
        return resolveBlock(TAIGA_GLASS_ID, Blocks.CYAN_STAINED_GLASS).defaultBlockState();
    }

    public static BlockState overgrowthGlass() {
        return resolveBlock(OVERGROWTH_GLASS_ID, Blocks.GREEN_STAINED_GLASS).defaultBlockState();
    }

    public static BlockState entropicOre() {
        return resolveBlock(ENTROPIC_ORE_ID, Blocks.TUFF).defaultBlockState();
    }

    public static BlockState snowLayers(int layers) {
        int clamped = Math.max(1, Math.min(8, layers));
        return Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, clamped);
    }

    public static BlockState litCampfire() {
        BlockState state = Blocks.CAMPFIRE.defaultBlockState();
        if (state.hasProperty(CampfireBlock.LIT)) {
            state = state.setValue(CampfireBlock.LIT, true);
        }
        return state;
    }

    public static boolean canWrite(WorldGenLevel level, ChunkPos centerChunk, int x, int y, int z) {
        if (y <= level.getMinY() || y >= level.getMaxY() - 1) {
            return false;
        }
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.hasChunk(x >> 4, z >> 4);
        }
        int cx = x >> 4;
        int cz = z >> 4;
        return Math.abs(cx - centerChunk.x) <= 1 && Math.abs(cz - centerChunk.z) <= 1;
    }

    public static void safeSetBlock(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            BlockState state
    ) {
        if (!canWrite(level, centerChunk, x, y, z)) {
            return;
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, state, Block.UPDATE_CLIENTS);
    }

    public static void safeSetIfReplaceable(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            BlockState state
    ) {
        if (!canWrite(level, centerChunk, x, y, z)) {
            return;
        }
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        if (isAirSnowOrReplaceableFoliage(existing)) {
            level.setBlock(cursor, state, Block.UPDATE_CLIENTS);
        }
    }

    public static boolean isAirSnowOrReplaceableFoliage(BlockState state) {
        if (state.isAir() || state.is(Blocks.SNOW)) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        return state.is(BlockTags.LEAVES)
                || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.REPLACEABLE_BY_TREES)
                || state.canBeReplaced();
    }

    public static boolean isAirOrSoftGroundCover(BlockState state) {
        if (state.isAir() || state.is(Blocks.SNOW) || state.is(Blocks.MOSS_CARPET)) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (SILVER_NEEDLE_CARPET_ID.equals(key) || BLUE_FROZEN_MOSS_CARPET_ID.equals(key)) {
            return true;
        }
        return !state.blocksMotion() && state.canBeReplaced();
    }

    public static boolean isSolidBorealGround(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty() || state.is(Blocks.SNOW)) {
            return false;
        }
        if (state.is(BlockTags.DIRT)
                || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.MOSSY_COBBLESTONE)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return BLUE_FROZEN_MOSS_ID.equals(key)
                || VITAE_SPRING_STONE_ID.equals(key)
                || COARSE_GRAVEL_ID.equals(key);
    }

    /**
     * Finds solid boreal soil/stone ground near {@code refY}, working identically for both
     * natural worldgen chunk placement and player sapling Bone-Meal growth.
     */
    public static int findGroundYNear(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int refY,
            int z,
            int scanUp,
            int scanDown
    ) {
        if (!canWrite(level, centerChunk, x, refY, z)) {
            return Integer.MIN_VALUE;
        }
        // Fast path for sapling growth where refY is directly above solid soil
        cursor.set(x, refY - 1, z);
        BlockState directlyBelow = level.getBlockState(cursor);
        cursor.set(x, refY, z);
        BlockState atOrigin = level.getBlockState(cursor);
        if (isSolidBorealGround(directlyBelow) && isAirSnowOrReplaceableFoliage(atOrigin)) {
            return refY - 1;
        }

        int maxY = Math.min(level.getMaxY() - 4, refY + scanUp);
        int minY = Math.max(level.getMinY() + 2, refY - scanDown);
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            BlockState st = level.getBlockState(cursor);
            if (!isSolidBorealGround(st)) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isAirOrSoftGroundCover(above) || above.is(BlockTags.SAPLINGS)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    public static void tryPlaceCarpetOrSnow(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int groundY,
            int z,
            BlockState coverState
    ) {
        if (!coverState.is(Blocks.SNOW) && !sparseGarnishPass(x, groundY, z)) {
            return;
        }
        if (!canWrite(level, centerChunk, x, groundY + 1, z)) {
            return;
        }
        cursor.set(x, groundY, z);
        if (!isSolidBorealGround(level.getBlockState(cursor))) {
            return;
        }
        cursor.set(x, groundY + 1, z);
        BlockState above = level.getBlockState(cursor);
        if (above.isAir() || above.is(Blocks.SNOW)) {
            if (coverState.canSurvive(level, cursor)) {
                level.setBlock(cursor, coverState, Block.UPDATE_CLIENTS);
            }
        }
    }

    public static void tryPlaceFlora(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            ResourceLocation floraId,
            Block fallback
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return;
        }
        tryPlaceFloraDirect(level, centerChunk, cursor, x, y, z, floraId, fallback);
    }

    public static void tryPlaceFloraDirect(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            ResourceLocation floraId,
            Block fallback
    ) {
        if (!canWrite(level, centerChunk, x, y, z)) {
            return;
        }
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        if (!existing.isAir() && !existing.is(Blocks.SNOW)) {
            return;
        }
        Block block = resolveBlock(floraId, fallback);
        BlockState state = block.defaultBlockState();
        if (floraId.equals(SILVER_WINTERGREEN_ID)) {
            state = silverWintergreen();
        }
        if (state.canSurvive(level, cursor)) {
            level.setBlock(cursor, state, Block.UPDATE_CLIENTS);
        }
    }
}
