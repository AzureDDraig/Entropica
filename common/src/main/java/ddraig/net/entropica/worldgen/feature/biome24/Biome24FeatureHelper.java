package ddraig.net.entropica.worldgen.feature.biome24;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.function.Supplier;

/**
 * Shared bootstrap-safe block state resolvers, natural rock foundation helpers,
 * directional crystal/shelf attachment helpers, and 3x3 chunk write guards for
 * Biome #24 ({@code 3.24 Lightning Peak}).
 *
 * <p>Strictly reuses existing blocks (ZERO new blocks, ZERO ice/snow blocks,
 * ZERO cut-masonry/brick blocks, ZERO cut_copper).</p>
 */
public final class Biome24FeatureHelper {

    public static final ResourceLocation FULGURITE_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_block");
    public static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    public static final ResourceLocation AEGIS_QUARTZ_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_block");
    public static final ResourceLocation AEGIS_QUARTZ_CLUSTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_cluster");
    public static final ResourceLocation QUARTZ_RUBBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_rubble");
    public static final ResourceLocation LOOSE_SCREE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "loose_scree_slab");
    public static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    public static final ResourceLocation BASALT_COLUMN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "basalt_column");
    public static final ResourceLocation AEGIS_SCREE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_scree_lantern");
    public static final ResourceLocation FULGURITE_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_pine_log");
    public static final ResourceLocation FULGURITE_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_pine_leaves");
    public static final ResourceLocation STATIC_FUNGAL_SHELF_CAP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "static_fungal_shelf_cap");
    public static final ResourceLocation SHIELDING_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shielding_bramble");
    public static final ResourceLocation ZEPHYR_GLASS_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_glass_grass");
    public static final ResourceLocation AEGIS_SPIRE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_spire_orchid");
    public static final ResourceLocation STATIC_SPEAR_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "static_spear_grass");
    public static final ResourceLocation STATIC_CONDUCTIVE_MAT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "static_conductive_mat");
    public static final ResourceLocation BIOMASS_CAPACITOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "biomass_capacitor");
    public static final ResourceLocation SIMURGH_WIND_TURBINE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "simurgh_wind_turbine");
    public static final ResourceLocation TOUGH_FIBER_ROPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tough_fiber_rope");

    private Biome24FeatureHelper() {}

    public static Block resolveRegisteredBlock(ResourceLocation id, Supplier<Block> modSupplier, Block fallback) {
        var regOpt = BuiltInRegistries.BLOCK.getOptional(id);
        if (regOpt.isPresent()) {
            return regOpt.get();
        }
        if (modSupplier != null) {
            try {
                Block block = modSupplier.get();
                if (block != null) {
                    return block;
                }
            } catch (Throwable ignored) {
            }
        }
        return fallback;
    }

    // --- Reused Entropica Block State Resolvers ---

    public static BlockState fulguriteBlock() {
        return resolveRegisteredBlock(FULGURITE_BLOCK_ID,
                () -> ModBlocks.FULGURITE_BLOCK.get(), Blocks.TUFF).defaultBlockState();
    }

    public static BlockState aegisPlatedStone() {
        return resolveRegisteredBlock(AEGIS_PLATED_STONE_ID,
                () -> ModBlocks.AEGIS_PLATED_STONE.get(), Blocks.ANDESITE).defaultBlockState();
    }

    public static BlockState aegisQuartzBlock() {
        return resolveRegisteredBlock(AEGIS_QUARTZ_BLOCK_ID,
                () -> ModBlocks.AEGIS_QUARTZ_BLOCK.get(), Blocks.QUARTZ_BLOCK).defaultBlockState();
    }

    public static BlockState aegisQuartzCluster(Direction facing) {
        BlockState state = resolveRegisteredBlock(AEGIS_QUARTZ_CLUSTER_ID,
                () -> ModBlocks.AEGIS_QUARTZ_CLUSTER.get(), Blocks.AMETHYST_CLUSTER).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, facing);
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    public static BlockState quartzRubble() {
        return resolveRegisteredBlock(QUARTZ_RUBBLE_ID,
                () -> ModBlocks.QUARTZ_RUBBLE.get(), Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState looseScreeSlab(SlabType type) {
        BlockState state = resolveRegisteredBlock(LOOSE_SCREE_SLAB_ID,
                () -> ModBlocks.LOOSE_SCREE_SLAB.get(), Blocks.COBBLESTONE_SLAB).defaultBlockState();
        if (state.hasProperty(SlabBlock.TYPE)) {
            state = state.setValue(SlabBlock.TYPE, type);
        }
        if (state.hasProperty(SlabBlock.WATERLOGGED)) {
            state = state.setValue(SlabBlock.WATERLOGGED, false);
        }
        return state;
    }

    public static BlockState coarseGravel() {
        return resolveRegisteredBlock(COARSE_GRAVEL_ID,
                () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState basaltColumn(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(BASALT_COLUMN_ID,
                () -> ModBlocks.BASALT_COLUMN.get(), Blocks.BASALT).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState aegisScreeLantern(boolean hanging) {
        BlockState state = resolveRegisteredBlock(AEGIS_SCREE_LANTERN_ID,
                () -> ModBlocks.AEGIS_SCREE_LANTERN.get(), Blocks.LANTERN).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HANGING)) {
            state = state.setValue(BlockStateProperties.HANGING, hanging);
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    public static BlockState fulguritePineLog(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(FULGURITE_PINE_LOG_ID,
                () -> ModBlocks.FULGURITE_PINE_LOG.get(), Blocks.SPRUCE_LOG).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState fulguritePineLeaves() {
        BlockState state = resolveRegisteredBlock(FULGURITE_PINE_LEAVES_ID,
                () -> ModBlocks.FULGURITE_PINE_LEAVES.get(), Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (state.hasProperty(LeavesBlock.PERSISTENT)) {
            state = state.setValue(LeavesBlock.PERSISTENT, true);
        }
        if (state.hasProperty(LeavesBlock.DISTANCE)) {
            state = state.setValue(LeavesBlock.DISTANCE, 1);
        }
        if (state.hasProperty(LeavesBlock.WATERLOGGED)) {
            state = state.setValue(LeavesBlock.WATERLOGGED, false);
        }
        return state;
    }

    public static BlockState shieldingBramble() {
        return resolveRegisteredBlock(SHIELDING_BRAMBLE_ID,
                () -> ModBlocks.SHIELDING_BRAMBLE.get(), Blocks.DEAD_BUSH).defaultBlockState();
    }

    public static BlockState zephyrGlassGrass() {
        return resolveRegisteredBlock(ZEPHYR_GLASS_GRASS_ID,
                () -> ModBlocks.ZEPHYR_GLASS_GRASS.get(), Blocks.SHORT_GRASS).defaultBlockState();
    }

    public static BlockState aegisSpireOrchid() {
        return resolveRegisteredBlock(AEGIS_SPIRE_ORCHID_ID,
                () -> ModBlocks.AEGIS_SPIRE_ORCHID.get(), Blocks.BLUE_ORCHID).defaultBlockState();
    }

    public static BlockState staticSpearGrass() {
        return resolveRegisteredBlock(STATIC_SPEAR_GRASS_ID,
                () -> ModBlocks.STATIC_SPEAR_GRASS.get(), Blocks.FERN).defaultBlockState();
    }

    public static BlockState staticConductiveMat() {
        return resolveRegisteredBlock(STATIC_CONDUCTIVE_MAT_ID,
                () -> ModBlocks.STATIC_CONDUCTIVE_MAT.get(), Blocks.GRAY_CARPET).defaultBlockState();
    }

    public static BlockState biomassCapacitor() {
        return resolveRegisteredBlock(BIOMASS_CAPACITOR_ID,
                () -> ModBlocks.BIOMASS_CAPACITOR.get(), Blocks.RAW_COPPER_BLOCK).defaultBlockState();
    }

    public static BlockState simurghWindTurbine(Direction facing) {
        BlockState state = resolveRegisteredBlock(SIMURGH_WIND_TURBINE_ID,
                () -> ModBlocks.SIMURGH_WIND_TURBINE.get(), Blocks.LIGHTNING_ROD).defaultBlockState();
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            state = state.setValue(HorizontalDirectionalBlock.FACING, facing);
        } else if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, facing);
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    public static BlockState toughFiberRope() {
        BlockState state = resolveRegisteredBlock(TOUGH_FIBER_ROPE_ID,
                () -> ModBlocks.TOUGH_FIBER_ROPE.get(), Blocks.SPRUCE_FENCE).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    // --- Natural Vanilla Rock, Copper & Spruce Timber Resolvers (Zero Bricks, Zero Cut Copper!) ---

    public static BlockState lightningRod(Direction facing) {
        return Blocks.LIGHTNING_ROD.defaultBlockState()
                .setValue(LightningRodBlock.FACING, facing)
                .setValue(LightningRodBlock.WATERLOGGED, false);
    }

    public static BlockState spruceLog(Direction.Axis axis) {
        return Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState strippedSpruceLog(Direction.Axis axis) {
        return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState spruceWood(Direction.Axis axis) {
        return Blocks.SPRUCE_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState sprucePlanks() {
        return Blocks.SPRUCE_PLANKS.defaultBlockState();
    }

    public static BlockState spruceSlab(SlabType type) {
        return Blocks.SPRUCE_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(SlabBlock.WATERLOGGED, false);
    }

    public static BlockState spruceStairs(Direction facing, Half half) {
        return Blocks.SPRUCE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half)
                .setValue(StairBlock.WATERLOGGED, false);
    }

    public static BlockState spruceFence() {
        return Blocks.SPRUCE_FENCE.defaultBlockState();
    }

    public static BlockState spruceTrapdoor(Direction facing, Half half, boolean open) {
        return Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
                .setValue(TrapDoorBlock.FACING, facing)
                .setValue(TrapDoorBlock.HALF, half)
                .setValue(TrapDoorBlock.OPEN, open)
                .setValue(TrapDoorBlock.WATERLOGGED, false);
    }

    public static BlockState cobblestoneSlab(SlabType type) {
        return Blocks.COBBLESTONE_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(SlabBlock.WATERLOGGED, false);
    }

    public static BlockState cobblestoneStairs(Direction facing, Half half) {
        return Blocks.COBBLESTONE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half)
                .setValue(StairBlock.WATERLOGGED, false);
    }

    public static BlockState cobblestoneWall() {
        return Blocks.COBBLESTONE_WALL.defaultBlockState();
    }

    public static BlockState andesiteSlab(SlabType type) {
        return Blocks.ANDESITE_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(SlabBlock.WATERLOGGED, false);
    }

    public static BlockState andesiteStairs(Direction facing, Half half) {
        return Blocks.ANDESITE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half)
                .setValue(StairBlock.WATERLOGGED, false);
    }

    public static BlockState andesiteWall() {
        return Blocks.ANDESITE_WALL.defaultBlockState();
    }

    // --- Chunk Write Guards & Tag-Safe Grounding Utilities ---

    public static boolean safeIsTag(BlockState state, TagKey<Block> tag) {
        try {
            return state.is(tag);
        } catch (IllegalStateException unboundTags) {
            return false;
        }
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

    public static boolean isRelayArchitectureBlock(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        return state.is(Blocks.CHEST)
                || state.is(Blocks.BARREL)
                || state.is(Blocks.CAMPFIRE)
                || state.is(Blocks.SPRUCE_PLANKS)
                || state.is(Blocks.SPRUCE_SLAB)
                || state.is(Blocks.SPRUCE_STAIRS);
    }

    public static boolean isNearRelayStructure(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int cx,
            int cy,
            int cz,
            int radius
    ) {
        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dz = -radius; dz <= radius; dz += 2) {
                if (!canWrite(level, centerChunk, cx + dx, cy, cz + dz)) {
                    continue;
                }
                for (int dy = -1; dy <= 3; dy++) {
                    cursor.set(cx + dx, cy + dy, cz + dz);
                    if (isRelayArchitectureBlock(level.getBlockState(cursor))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean isAirOrReplaceablePeakCover(BlockState state) {
        if (state.isAir()
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.DEAD_BUSH)) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        if (safeIsTag(state, BlockTags.REPLACEABLE) || safeIsTag(state, BlockTags.FLOWERS)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (SHIELDING_BRAMBLE_ID.equals(key)
                || ZEPHYR_GLASS_GRASS_ID.equals(key)
                || AEGIS_SPIRE_ORCHID_ID.equals(key)
                || STATIC_SPEAR_GRASS_ID.equals(key)) {
            return true;
        }
        return !state.blocksMotion() && state.canBeReplaced();
    }

    public static boolean isSolidPeakGround(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        if (safeIsTag(state, BlockTags.BASE_STONE_OVERWORLD)
                || safeIsTag(state, BlockTags.DIRT)
                || state.is(Blocks.STONE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.COPPER_ORE)
                || state.is(Blocks.DEEPSLATE_COPPER_ORE)
                || state.is(Blocks.RAW_COPPER_BLOCK)
                || state.is(Blocks.EXPOSED_COPPER)
                || state.is(Blocks.WEATHERED_COPPER)
                || state.is(Blocks.OXIDIZED_COPPER)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return FULGURITE_BLOCK_ID.equals(key)
                || AEGIS_PLATED_STONE_ID.equals(key)
                || AEGIS_QUARTZ_BLOCK_ID.equals(key)
                || QUARTZ_RUBBLE_ID.equals(key)
                || COARSE_GRAVEL_ID.equals(key)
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
        if (isSolidPeakGround(below) && isAirOrReplaceablePeakCover(atOrigin)) {
            return refY - 1;
        }

        int maxY = Math.min(level.getMaxY() - 4, refY + scanUp);
        int minY = Math.max(level.getMinY() + 2, refY - scanDown);
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            if (!isSolidPeakGround(level.getBlockState(cursor))) {
                continue;
            }
            cursor.set(x, y + 1, z);
            if (isAirOrReplaceablePeakCover(level.getBlockState(cursor))) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static void fillNaturalFoundationDown(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int startY,
            int z,
            BlockState fillPrimary,
            BlockState fillSecondary,
            int maxDepth
    ) {
        int minFillY = Math.max(level.getMinY() + 2, startY - maxDepth);
        for (int y = startY; y >= minFillY; y--) {
            if (!canWrite(level, centerChunk, x, y, z)) {
                break;
            }
            cursor.set(x, y, z);
            BlockState existing = level.getBlockState(cursor);
            if (isSolidPeakGround(existing) || existing.is(Blocks.BEDROCK)) {
                break;
            }
            double band = Math.sin(x * 0.55D + y * 0.35D) + Math.cos(z * 0.55D - y * 0.25D);
            level.setBlock(cursor, (band >= 0.0D) ? fillPrimary : fillSecondary,
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    public static boolean tryPlacePeakFlora(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            BlockState plantState
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlacePeakFloraDirect(level, centerChunk, cursor, x, y, z, plantState);
    }

    public static boolean tryPlacePeakFloraDirect(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            BlockState plantState
    ) {
        if (!canWrite(level, centerChunk, x, y, z)) {
            return false;
        }
        cursor.set(x, y, z);
        if (!isAirOrReplaceablePeakCover(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y - 1, z);
        if (!isSolidPeakGround(level.getBlockState(cursor))) {
            return false;
        }
        try {
            if (!plantState.canSurvive(level, new BlockPos(x, y, z))) {
                return false;
            }
        } catch (IllegalStateException | LinkageError ignored) {
        }
        safeSetNoShapeUpdate(level, centerChunk, cursor, x, y, z, plantState);
        return true;
    }

    public static boolean tryAttachStaticShelf(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int supportX,
            int supportY,
            int supportZ,
            Direction outwardDir
    ) {
        if (!outwardDir.getAxis().isHorizontal()) {
            return false;
        }
        int tx = supportX + outwardDir.getStepX();
        int tz = supportZ + outwardDir.getStepZ();
        if (!canWrite(level, centerChunk, tx, supportY, tz)) {
            return false;
        }
        cursor.set(supportX, supportY, supportZ);
        BlockState support = level.getBlockState(cursor);
        if (support.isAir() || !support.getFluidState().isEmpty() || support.canBeReplaced()) {
            return false;
        }
        cursor.set(tx, supportY, tz);
        if (!isAirOrReplaceablePeakCover(level.getBlockState(cursor))) {
            return false;
        }
        BlockState shelf = resolveRegisteredBlock(STATIC_FUNGAL_SHELF_CAP_ID,
                () -> ModBlocks.STATIC_FUNGAL_SHELF_CAP.get(), Blocks.BROWN_MUSHROOM).defaultBlockState();
        if (shelf.hasProperty(HorizontalDirectionalBlock.FACING)) {
            shelf = shelf.setValue(HorizontalDirectionalBlock.FACING, outwardDir);
        } else if (shelf.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            shelf = shelf.setValue(BlockStateProperties.HORIZONTAL_FACING, outwardDir);
        }
        try {
            if (!shelf.canSurvive(level, new BlockPos(tx, supportY, tz))) {
                return false;
            }
        } catch (IllegalStateException | LinkageError ignored) {
        }
        safeSetNoShapeUpdate(level, centerChunk, cursor, tx, supportY, tz, shelf);
        return true;
    }
}
