package ddraig.net.entropica.worldgen.feature.biome20;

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
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Shared bootstrap-safe block state resolvers, terrain grounding checks,
 * and 3x3 chunk write-window guards for Biome #20 ({@code 3.20 Cragged Scree}).
 */
public final class Biome20FeatureHelper {

    // --- Biome #20 New Blocks ---
    public static final ResourceLocation LOOSE_SCREE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "loose_scree_slab");
    public static final ResourceLocation QUARTZ_RUBBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_rubble");
    public static final ResourceLocation AEGIS_SCREE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_scree_lantern");
    public static final ResourceLocation QUARTZ_SAXIFRAGE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_saxifrage");

    // --- Reused Entropica Blocks ---
    public static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    public static final ResourceLocation SHIELDING_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shielding_bramble");
    public static final ResourceLocation AEGIS_QUARTZ_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_block");
    public static final ResourceLocation AEGIS_QUARTZ_CLUSTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_cluster");
    public static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    public static final ResourceLocation AEGIS_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_glass");
    public static final ResourceLocation ARID_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "arid_glass");
    public static final ResourceLocation GREY_SAND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "grey_sand");
    public static final ResourceLocation WIND_BLOWN_DUST_SCRUB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_blown_dust_scrub");
    public static final ResourceLocation GALE_THISTLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "gale_thistle");
    public static final ResourceLocation TOUGH_FIBER_ROPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tough_fiber_rope");
    public static final ResourceLocation BASALT_COLUMN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "basalt_column");

    // --- Reused Silver Pine Architectural Timber Set ---
    public static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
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

    private Biome20FeatureHelper() {}

    public static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    public static BlockState looseScreeSlab(SlabType type) {
        BlockState state = resolveBlock(LOOSE_SCREE_SLAB_ID, Blocks.ANDESITE_SLAB).defaultBlockState();
        if (state.hasProperty(SlabBlock.TYPE)) {
            state = state.setValue(SlabBlock.TYPE, type);
        }
        return state;
    }

    public static BlockState reinforcedLooseScreeSlab(SlabType type) {
        BlockState state = looseScreeSlab(type);
        for (var prop : state.getProperties()) {
            if (prop instanceof net.minecraft.world.level.block.state.properties.BooleanProperty boolProp
                    && ("reinforced".equals(prop.getName()) || "persistent".equals(prop.getName()))) {
                state = state.setValue(boolProp, true);
            }
        }
        return state;
    }

    public static BlockState quartzRubble() {
        return resolveBlock(QUARTZ_RUBBLE_ID, Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState aegisScreeLantern(boolean hanging) {
        BlockState state = resolveBlock(AEGIS_SCREE_LANTERN_ID, Blocks.LANTERN).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HANGING)) {
            state = state.setValue(BlockStateProperties.HANGING, hanging);
        }
        return state;
    }

    public static BlockState quartzSaxifrage() {
        return resolveBlock(QUARTZ_SAXIFRAGE_ID, Blocks.SHORT_GRASS).defaultBlockState();
    }

    public static BlockState coarseGravel() {
        return resolveBlock(COARSE_GRAVEL_ID, Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState shieldingBramble() {
        return resolveBlock(SHIELDING_BRAMBLE_ID, Blocks.DEAD_BUSH).defaultBlockState();
    }

    public static BlockState aegisQuartzBlock() {
        return resolveBlock(AEGIS_QUARTZ_BLOCK_ID, Blocks.QUARTZ_BLOCK).defaultBlockState();
    }

    public static BlockState aegisQuartzCluster(Direction facing) {
        BlockState state = resolveBlock(AEGIS_QUARTZ_CLUSTER_ID, Blocks.AMETHYST_CLUSTER).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, facing);
        }
        return state;
    }

    public static BlockState aegisPlatedStone() {
        return resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.POLISHED_ANDESITE).defaultBlockState();
    }

    public static BlockState aegisGlass() {
        return resolveBlock(AEGIS_GLASS_ID, Blocks.LIGHT_BLUE_STAINED_GLASS).defaultBlockState();
    }

    public static BlockState aridGlass() {
        return resolveBlock(ARID_GLASS_ID, Blocks.YELLOW_STAINED_GLASS).defaultBlockState();
    }

    public static BlockState greySand() {
        return resolveBlock(GREY_SAND_ID, Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState windBlownDustScrub() {
        return resolveBlock(WIND_BLOWN_DUST_SCRUB_ID, Blocks.DEAD_BUSH).defaultBlockState();
    }

    public static BlockState galeThistle() {
        return resolveBlock(GALE_THISTLE_ID, Blocks.DEAD_BUSH).defaultBlockState();
    }

    public static BlockState toughFiberRope() {
        return resolveBlock(TOUGH_FIBER_ROPE_ID, Blocks.SPRUCE_FENCE).defaultBlockState();
    }

    public static BlockState basaltColumn(Direction.Axis axis) {
        BlockState state = resolveBlock(BASALT_COLUMN_ID, Blocks.BASALT).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState quartzPillar(Direction.Axis axis) {
        BlockState state = Blocks.QUARTZ_PILLAR.defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState smoothQuartzStairs(Direction facing, Half half) {
        return Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half);
    }

    public static BlockState smoothQuartzSlab(SlabType type) {
        return Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type);
    }

    public static BlockState tuffSlab(SlabType type) {
        return Blocks.TUFF_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type);
    }

    public static BlockState silverPineLog(Direction.Axis axis) {
        BlockState state = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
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

    /**
     * Places a block without scheduling gravity fall ticks or neighbor shape cascades during worldgen
     * so {@code Loose Scree Slabs}, {@code Coarse Gravel}, {@code Quartz Rubble}, and {@code Tough Fiber Rope}
     * remain peacefully anchored until stepped on or disturbed in gameplay.
     */
    public static void safeSetNoShapeUpdate(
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
        level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    public static boolean isAirOrReplaceableScreeCover(BlockState state) {
        if (state.isAir() || state.is(Blocks.SNOW)) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (QUARTZ_SAXIFRAGE_ID.equals(key)
                || WIND_BLOWN_DUST_SCRUB_ID.equals(key)
                || GALE_THISTLE_ID.equals(key)) {
            return true;
        }
        return !state.blocksMotion() && state.canBeReplaced();
    }

    public static boolean isSolidScreeGround(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty() || state.is(Blocks.SNOW)) {
            return false;
        }
        if (state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.DIRT)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.QUARTZ_BLOCK)
                || state.is(Blocks.QUARTZ_PILLAR)
                || state.is(Blocks.SMOOTH_QUARTZ)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.POLISHED_ANDESITE)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return COARSE_GRAVEL_ID.equals(key)
                || QUARTZ_RUBBLE_ID.equals(key)
                || GREY_SAND_ID.equals(key)
                || AEGIS_QUARTZ_BLOCK_ID.equals(key)
                || AEGIS_PLATED_STONE_ID.equals(key)
                || BASALT_COLUMN_ID.equals(key);
    }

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
        cursor.set(x, refY - 1, z);
        BlockState below = level.getBlockState(cursor);
        cursor.set(x, refY, z);
        BlockState atOrigin = level.getBlockState(cursor);
        if (isSolidScreeGround(below) && (isAirOrReplaceableScreeCover(atOrigin)
                || LOOSE_SCREE_SLAB_ID.equals(BuiltInRegistries.BLOCK.getKey(atOrigin.getBlock())))) {
            return refY - 1;
        }

        int maxY = Math.min(level.getMaxY() - 4, refY + scanUp);
        int minY = Math.max(level.getMinY() + 2, refY - scanDown);
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            if (!isSolidScreeGround(level.getBlockState(cursor))) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isAirOrReplaceableScreeCover(above)
                    || LOOSE_SCREE_SLAB_ID.equals(BuiltInRegistries.BLOCK.getKey(above.getBlock()))) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static void fillFoundationDown(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int startY,
            int z,
            BlockState fillA,
            BlockState fillB,
            int maxDepth
    ) {
        int minFillY = Math.max(level.getMinY() + 2, startY - maxDepth);
        for (int y = startY; y >= minFillY; y--) {
            if (!canWrite(level, centerChunk, x, y, z)) {
                break;
            }
            cursor.set(x, y, z);
            BlockState existing = level.getBlockState(cursor);
            if (isSolidScreeGround(existing)
                    || existing.is(Blocks.BEDROCK)
                    || existing.is(Blocks.DEEPSLATE)) {
                break;
            }
            level.setBlock(cursor, (((x + y + z) & 1) == 0) ? fillA : fillB,
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    public static void tryPlaceScreeFlora(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            BlockState floraState
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return;
        }
        if (!canWrite(level, centerChunk, x, y, z)) {
            return;
        }
        cursor.set(x, y, z);
        if (!level.getBlockState(cursor).isAir()) {
            return;
        }
        if (floraState.canSurvive(level, cursor)) {
            level.setBlock(cursor, floraState, Block.UPDATE_CLIENTS);
        }
    }
}
