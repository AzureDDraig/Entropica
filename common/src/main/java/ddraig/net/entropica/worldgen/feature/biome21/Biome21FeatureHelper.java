package ddraig.net.entropica.worldgen.feature.biome21;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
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

import java.util.function.Supplier;

/**
 * Shared bootstrap-safe block state resolvers, 4-stage Void Quartz crystal helpers,
 * cliff-edge verification, terrain grounding checks, and 3x3 chunk write-window guards
 * for Biome #21 ({@code 3.21 Shaded Ridge}).
 */
public final class Biome21FeatureHelper {

    // --- Biome #21 New Blocks (Void Quartz 4-Stage Family, Lantern & Flora) ---
    public static final ResourceLocation VOID_QUARTZ_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_quartz_block");
    public static final ResourceLocation BUDDING_VOID_QUARTZ_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "budding_void_quartz");
    public static final ResourceLocation SMALL_VOID_QUARTZ_BUD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "small_void_quartz_bud");
    public static final ResourceLocation MEDIUM_VOID_QUARTZ_BUD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "medium_void_quartz_bud");
    public static final ResourceLocation LARGE_VOID_QUARTZ_BUD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "large_void_quartz_bud");
    public static final ResourceLocation VOID_QUARTZ_CLUSTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_quartz_cluster");
    public static final ResourceLocation ECLIPSE_RIDGE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_ridge_lantern");
    public static final ResourceLocation PENUMBRA_BELLWORT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "penumbra_bellwort");

    // --- Smart Reused Entropica Blocks ---
    public static final ResourceLocation BASALT_COLUMN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "basalt_column");
    public static final ResourceLocation CHISELED_ECLIPSE_BASALT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chiseled_eclipse_basalt");
    public static final ResourceLocation RUNED_BASALT_PILLAR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "runed_basalt_pillar");
    public static final ResourceLocation BLUE_FROZEN_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blue_frozen_moss");
    public static final ResourceLocation BLUE_FROZEN_MOSS_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blue_frozen_moss_carpet");
    public static final ResourceLocation SHADOWED_ECLIPSE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shadowed_eclipse_moss");
    public static final ResourceLocation AEGIS_SPIRE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_spire_orchid");
    public static final ResourceLocation AEGIS_QUARTZ_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_block");
    public static final ResourceLocation AEGIS_QUARTZ_CLUSTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_cluster");
    public static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    public static final ResourceLocation ECLIPSE_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_glass");
    public static final ResourceLocation PENUMBRA_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "penumbra_glass");
    public static final ResourceLocation AEGIS_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_glass");
    public static final ResourceLocation TOUGH_FIBER_ROPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tough_fiber_rope");
    public static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");

    // --- Reused Silver Pine Architectural Timber Set ---
    public static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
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

    private static final double[][] EIGHT_DIRS = {
            {1.0D, 0.0D},
            {-1.0D, 0.0D},
            {0.0D, 1.0D},
            {0.0D, -1.0D},
            {0.70710678D, 0.70710678D},
            {-0.70710678D, 0.70710678D},
            {0.70710678D, -0.70710678D},
            {-0.70710678D, -0.70710678D}
    };

    private Biome21FeatureHelper() {}

    public record CliffAnchor(
            int lipX,
            int lipY,
            int lipZ,
            double ux,
            double uz,
            double nx,
            double nz
    ) {
        public int worldX(double u, double w) {
            return (int) Math.round(lipX + ux * u + nx * w);
        }

        public int worldZ(double u, double w) {
            return (int) Math.round(lipZ + uz * u + nz * w);
        }
    }

    public static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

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

    // --- Biome #21 Void Quartz 4-Stage Growth & New Block Resolvers ---

    public static BlockState voidQuartzBlock() {
        return resolveRegisteredBlock(VOID_QUARTZ_BLOCK_ID,
                () -> ModBlocks.VOID_QUARTZ_BLOCK.get(), Blocks.AMETHYST_BLOCK).defaultBlockState();
    }

    public static BlockState buddingVoidQuartz() {
        return resolveRegisteredBlock(BUDDING_VOID_QUARTZ_ID,
                () -> ModBlocks.BUDDING_VOID_QUARTZ.get(), Blocks.BUDDING_AMETHYST).defaultBlockState();
    }

    public static BlockState smallVoidQuartzBud(Direction facing) {
        return directionalCrystal(resolveRegisteredBlock(SMALL_VOID_QUARTZ_BUD_ID,
                () -> ModBlocks.SMALL_VOID_QUARTZ_BUD.get(), Blocks.SMALL_AMETHYST_BUD), facing, false);
    }

    public static BlockState mediumVoidQuartzBud(Direction facing) {
        return directionalCrystal(resolveRegisteredBlock(MEDIUM_VOID_QUARTZ_BUD_ID,
                () -> ModBlocks.MEDIUM_VOID_QUARTZ_BUD.get(), Blocks.MEDIUM_AMETHYST_BUD), facing, false);
    }

    public static BlockState largeVoidQuartzBud(Direction facing) {
        return directionalCrystal(resolveRegisteredBlock(LARGE_VOID_QUARTZ_BUD_ID,
                () -> ModBlocks.LARGE_VOID_QUARTZ_BUD.get(), Blocks.LARGE_AMETHYST_BUD), facing, false);
    }

    public static BlockState voidQuartzCluster(Direction facing) {
        return directionalCrystal(resolveRegisteredBlock(VOID_QUARTZ_CLUSTER_ID,
                () -> ModBlocks.VOID_QUARTZ_CLUSTER.get(), Blocks.AMETHYST_CLUSTER), facing, false);
    }

    public static BlockState voidQuartzGrowth(int stage, Direction facing, boolean waterlogged) {
        Block block = switch (Mth.clamp(stage, 1, 4)) {
            case 1 -> resolveRegisteredBlock(SMALL_VOID_QUARTZ_BUD_ID,
                    () -> ModBlocks.SMALL_VOID_QUARTZ_BUD.get(), Blocks.SMALL_AMETHYST_BUD);
            case 2 -> resolveRegisteredBlock(MEDIUM_VOID_QUARTZ_BUD_ID,
                    () -> ModBlocks.MEDIUM_VOID_QUARTZ_BUD.get(), Blocks.MEDIUM_AMETHYST_BUD);
            case 3 -> resolveRegisteredBlock(LARGE_VOID_QUARTZ_BUD_ID,
                    () -> ModBlocks.LARGE_VOID_QUARTZ_BUD.get(), Blocks.LARGE_AMETHYST_BUD);
            default -> resolveRegisteredBlock(VOID_QUARTZ_CLUSTER_ID,
                    () -> ModBlocks.VOID_QUARTZ_CLUSTER.get(), Blocks.AMETHYST_CLUSTER);
        };
        return directionalCrystal(block, facing, waterlogged);
    }

    private static BlockState directionalCrystal(Block block, Direction facing, boolean waterlogged) {
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, facing);
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        }
        return state;
    }

    public static BlockState eclipseRidgeLantern(boolean hanging) {
        BlockState state = resolveRegisteredBlock(ECLIPSE_RIDGE_LANTERN_ID,
                () -> ModBlocks.ECLIPSE_RIDGE_LANTERN.get(), Blocks.LANTERN).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HANGING)) {
            state = state.setValue(BlockStateProperties.HANGING, hanging);
        }
        return state;
    }

    public static BlockState penumbraBellwort() {
        return resolveRegisteredBlock(PENUMBRA_BELLWORT_ID,
                () -> ModBlocks.PENUMBRA_BELLWORT.get(), Blocks.SHORT_GRASS).defaultBlockState();
    }

    // --- Smart Reused Block Resolvers ---

    public static BlockState basaltColumn(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(BASALT_COLUMN_ID,
                () -> ModBlocks.BASALT_COLUMN.get(), Blocks.BASALT).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState polishedBasalt(Direction.Axis axis) {
        BlockState state = Blocks.POLISHED_BASALT.defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState chiseledEclipseBasalt() {
        return resolveRegisteredBlock(CHISELED_ECLIPSE_BASALT_ID,
                () -> ModBlocks.CHISELED_ECLIPSE_BASALT.get(), Blocks.POLISHED_BASALT).defaultBlockState();
    }

    public static BlockState runedBasaltPillar(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(RUNED_BASALT_PILLAR_ID,
                () -> ModBlocks.RUNED_BASALT_PILLAR.get(), Blocks.POLISHED_BASALT).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState blueFrozenMoss() {
        return resolveRegisteredBlock(BLUE_FROZEN_MOSS_ID,
                () -> ModBlocks.BLUE_FROZEN_MOSS.get(), Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState blueFrozenMossCarpet() {
        return resolveRegisteredBlock(BLUE_FROZEN_MOSS_CARPET_ID,
                () -> ModBlocks.BLUE_FROZEN_MOSS_CARPET.get(), Blocks.MOSS_CARPET).defaultBlockState();
    }

    public static BlockState shadowedEclipseMoss() {
        return resolveRegisteredBlock(SHADOWED_ECLIPSE_MOSS_ID,
                () -> ModBlocks.SHADOWED_ECLIPSE_MOSS.get(), Blocks.MOSS_CARPET).defaultBlockState();
    }

    public static BlockState aegisSpireOrchid() {
        return resolveRegisteredBlock(AEGIS_SPIRE_ORCHID_ID,
                () -> ModBlocks.AEGIS_SPIRE_ORCHID.get(), Blocks.BLUE_ORCHID).defaultBlockState();
    }

    public static BlockState aegisQuartzBlock() {
        return resolveRegisteredBlock(AEGIS_QUARTZ_BLOCK_ID,
                () -> ModBlocks.AEGIS_QUARTZ_BLOCK.get(), Blocks.QUARTZ_BLOCK).defaultBlockState();
    }

    public static BlockState aegisQuartzCluster(Direction facing) {
        return directionalCrystal(resolveRegisteredBlock(AEGIS_QUARTZ_CLUSTER_ID,
                () -> ModBlocks.AEGIS_QUARTZ_CLUSTER.get(), Blocks.AMETHYST_CLUSTER), facing, false);
    }

    public static BlockState aegisPlatedStone() {
        return resolveRegisteredBlock(AEGIS_PLATED_STONE_ID,
                () -> ModBlocks.AEGIS_PLATED_STONE.get(), Blocks.DEEPSLATE).defaultBlockState();
    }

    public static BlockState eclipseGlass() {
        return resolveBlock(ECLIPSE_GLASS_ID, Blocks.PURPLE_STAINED_GLASS).defaultBlockState();
    }

    public static BlockState penumbraGlass() {
        return resolveBlock(PENUMBRA_GLASS_ID, Blocks.BLACK_STAINED_GLASS).defaultBlockState();
    }

    public static BlockState aegisGlass() {
        return resolveBlock(AEGIS_GLASS_ID, Blocks.CYAN_STAINED_GLASS).defaultBlockState();
    }

    public static BlockState toughFiberRope() {
        return resolveRegisteredBlock(TOUGH_FIBER_ROPE_ID,
                () -> ModBlocks.TOUGH_FIBER_ROPE.get(), Blocks.SPRUCE_FENCE).defaultBlockState();
    }

    public static BlockState coarseGravel() {
        return resolveRegisteredBlock(COARSE_GRAVEL_ID,
                () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState cobbledDeepslateSlab(SlabType type) {
        return Blocks.COBBLED_DEEPSLATE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    public static BlockState deepslateTileStairs(Direction facing, Half half) {
        return Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half);
    }

    public static BlockState silverPineLog(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(SILVER_PINE_LOG_ID,
                () -> ModBlocks.SILVER_PINE_LOG.get(), Blocks.SPRUCE_LOG).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState strippedSilverPineLog(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(STRIPPED_SILVER_PINE_LOG_ID,
                () -> ModBlocks.STRIPPED_SILVER_PINE_LOG.get(), Blocks.STRIPPED_SPRUCE_LOG).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState strippedSilverPineWood(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(STRIPPED_SILVER_PINE_WOOD_ID,
                () -> ModBlocks.STRIPPED_SILVER_PINE_WOOD.get(), Blocks.STRIPPED_SPRUCE_WOOD).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState silverPinePlanks() {
        return resolveRegisteredBlock(SILVER_PINE_PLANKS_ID,
                () -> ModBlocks.SILVER_PINE_PLANKS.get(), Blocks.SPRUCE_PLANKS).defaultBlockState();
    }

    public static BlockState silverPineStairs(Direction facing, Half half) {
        BlockState state = resolveRegisteredBlock(SILVER_PINE_STAIRS_ID,
                () -> ModBlocks.SILVER_PINE_STAIRS.get(), Blocks.SPRUCE_STAIRS).defaultBlockState();
        if (state.hasProperty(StairBlock.FACING)) {
            state = state.setValue(StairBlock.FACING, facing);
        }
        if (state.hasProperty(StairBlock.HALF)) {
            state = state.setValue(StairBlock.HALF, half);
        }
        return state;
    }

    public static BlockState silverPineSlab(SlabType type) {
        BlockState state = resolveRegisteredBlock(SILVER_PINE_SLAB_ID,
                () -> ModBlocks.SILVER_PINE_SLAB.get(), Blocks.SPRUCE_SLAB).defaultBlockState();
        if (state.hasProperty(SlabBlock.TYPE)) {
            state = state.setValue(SlabBlock.TYPE, type);
        }
        return state;
    }

    public static BlockState silverPineFence() {
        return resolveBlock(SILVER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE).defaultBlockState();
    }

    public static BlockState silverPineBarrel(Direction facing) {
        BlockState state = resolveRegisteredBlock(SILVER_PINE_BARREL_ID,
                () -> ModBlocks.SILVER_PINE_BARREL.get(), Blocks.BARREL).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, facing);
        }
        return state;
    }

    public static BlockState persistentSilverPineLeaves() {
        BlockState state = resolveRegisteredBlock(SILVER_PINE_LEAVES_ID,
                () -> ModBlocks.SILVER_PINE_LEAVES.get(), Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.PERSISTENT)) {
            state = state.setValue(BlockStateProperties.PERSISTENT, true);
        }
        return state;
    }

    // --- Chunk Write Guards & Grounding Utilities ---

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

    public static boolean isAirOrReplaceableRidgeCover(BlockState state) {
        if (state.isAir() || state.is(Blocks.SNOW)) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (PENUMBRA_BELLWORT_ID.equals(key)
                || SHADOWED_ECLIPSE_MOSS_ID.equals(key)
                || BLUE_FROZEN_MOSS_CARPET_ID.equals(key)
                || AEGIS_SPIRE_ORCHID_ID.equals(key)) {
            return true;
        }
        return !state.blocksMotion() && state.canBeReplaced();
    }

    public static boolean isSolidRidgeGround(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty() || state.is(Blocks.SNOW)) {
            return false;
        }
        if (state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.DIRT)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.POLISHED_BASALT)
                || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.TUFF)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return BASALT_COLUMN_ID.equals(key)
                || CHISELED_ECLIPSE_BASALT_ID.equals(key)
                || RUNED_BASALT_PILLAR_ID.equals(key)
                || VOID_QUARTZ_BLOCK_ID.equals(key)
                || BUDDING_VOID_QUARTZ_ID.equals(key)
                || AEGIS_QUARTZ_BLOCK_ID.equals(key)
                || AEGIS_PLATED_STONE_ID.equals(key)
                || BLUE_FROZEN_MOSS_ID.equals(key)
                || COARSE_GRAVEL_ID.equals(key);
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
        if (isSolidRidgeGround(below) && isAirOrReplaceableRidgeCover(atOrigin)) {
            return refY - 1;
        }

        int maxY = Math.min(level.getMaxY() - 4, refY + scanUp);
        int minY = Math.max(level.getMinY() + 2, refY - scanDown);
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            if (!isSolidRidgeGround(level.getBlockState(cursor))) {
                continue;
            }
            cursor.set(x, y + 1, z);
            if (isAirOrReplaceableRidgeCover(level.getBlockState(cursor))) {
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
            if (isSolidRidgeGround(existing)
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

    public static void tryPlaceRidgeFlora(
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
        tryPlaceRidgeFloraDirect(level, centerChunk, cursor, x, y, z, floraState);
    }

    public static void tryPlaceRidgeFloraDirect(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            BlockState floraState
    ) {
        if (!canWrite(level, centerChunk, x, y, z)) {
            return;
        }
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        if (!existing.isAir() && !existing.is(Blocks.SNOW)) {
            return;
        }
        if (floraState.canSurvive(level, cursor)) {
            level.setBlock(cursor, floraState, Block.UPDATE_CLIENTS);
        }
    }

    public static void tryPlaceCrystalOnFace(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int hostX,
            int hostY,
            int hostZ,
            Direction dir,
            int stage
    ) {
        int tx = hostX + dir.getStepX();
        int ty = hostY + dir.getStepY();
        int tz = hostZ + dir.getStepZ();
        if (!canWrite(level, centerChunk, tx, ty, tz)) {
            return;
        }
        cursor.set(hostX, hostY, hostZ);
        if (!level.getBlockState(cursor).isFaceSturdy(level, cursor, dir)) {
            return;
        }
        cursor.set(tx, ty, tz);
        BlockState target = level.getBlockState(cursor);
        boolean water = target.is(Blocks.WATER);
        if (!target.isAir() && !target.is(Blocks.SNOW) && !water) {
            return;
        }
        BlockState crystal = voidQuartzGrowth(stage, dir, water);
        level.setBlock(cursor, crystal, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    /**
     * Scans horizontally in 8 directions from {@code rawOrigin} to locate a genuine mountain cliff drop-off
     * with solid uphill rock backing ({@code requiredUphillBlocks}+ blocks) and sheer open air drop-off
     * ({@code >= requiredDropBlocks} blocks) on the downhill side — preventing any floating overhangs.
     */
    public static CliffAnchor findVerifiedCliffEdge(
            WorldGenLevel level,
            BlockPos rawOrigin,
            RandomSource random,
            int requiredUphillBlocks,
            int requiredDropBlocks
    ) {
        if (rawOrigin.getY() < 76 || rawOrigin.getY() >= level.getMaxY() - 16) {
            return null;
        }
        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int baseX = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int baseZ = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int startDir = random.nextInt(EIGHT_DIRS.length);

        for (int d = 0; d < EIGHT_DIRS.length; d++) {
            double[] dir = EIGHT_DIRS[(startDir + d) % EIGHT_DIRS.length];
            double ux = dir[0];
            double uz = dir[1];
            double nx = -uz;
            double nz = ux;

            for (int step = -2; step <= 2; step++) {
                int candX = (int) Math.round(baseX + ux * step);
                int candZ = (int) Math.round(baseZ + uz * step);
                if (!canWrite(level, centerChunk, candX, rawOrigin.getY(), candZ)) {
                    continue;
                }
                int lipY = findCliffLipYNear(level, centerChunk, cursor, candX, rawOrigin.getY(), candZ);
                if (lipY == Integer.MIN_VALUE) {
                    continue;
                }
                if (!hasSolidUphillBacking(level, centerChunk, cursor, candX, lipY, candZ, ux, uz, nx, nz, requiredUphillBlocks)) {
                    continue;
                }
                if (!hasDownhillDrop(level, centerChunk, cursor, candX, lipY, candZ, ux, uz, requiredDropBlocks)) {
                    continue;
                }
                return new CliffAnchor(candX, lipY, candZ, ux, uz, nx, nz);
            }
        }
        return null;
    }

    private static int findCliffLipYNear(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int refY,
            int z
    ) {
        int maxY = Math.min(level.getMaxY() - 14, refY + 5);
        int minY = Math.max(76, refY - 5);
        for (int y = maxY; y >= minY; y--) {
            if (!canWrite(level, centerChunk, x, y, z)) {
                continue;
            }
            cursor.set(x, y, z);
            if (!isSolidRidgeGround(level.getBlockState(cursor))) {
                continue;
            }
            cursor.set(x, y - 1, z);
            if (!isSolidRidgeGround(level.getBlockState(cursor))) {
                continue;
            }
            cursor.set(x, y - 2, z);
            if (!isSolidRidgeGround(level.getBlockState(cursor))) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState a1 = level.getBlockState(cursor);
            cursor.set(x, y + 2, z);
            BlockState a2 = level.getBlockState(cursor);
            if (isAirOrReplaceableRidgeCover(a1) && isAirOrReplaceableRidgeCover(a2)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private static boolean hasSolidUphillBacking(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int lipX,
            int lipY,
            int lipZ,
            double ux,
            double uz,
            double nx,
            double nz,
            int requiredUphillBlocks
    ) {
        for (int b = 1; b <= requiredUphillBlocks; b++) {
            int wx = (int) Math.round(lipX - ux * b);
            int wz = (int) Math.round(lipZ - uz * b);
            if (!canWrite(level, centerChunk, wx, lipY, wz)) {
                return false;
            }
            int topSolid = findGroundYNear(level, centerChunk, cursor, wx, lipY + 4, wz, 6, 8);
            if (topSolid == Integer.MIN_VALUE || topSolid < lipY - 2) {
                return false;
            }
            cursor.set(wx, lipY - 3, wz);
            if (!isSolidRidgeGround(level.getBlockState(cursor))) {
                return false;
            }
        }
        for (int lat : new int[]{-2, 2}) {
            int wx = (int) Math.round(lipX - ux * 3 + nx * lat);
            int wz = (int) Math.round(lipZ - uz * 3 + nz * lat);
            if (!canWrite(level, centerChunk, wx, lipY, wz)) {
                return false;
            }
            int flankY = findGroundYNear(level, centerChunk, cursor, wx, lipY + 3, wz, 6, 8);
            if (flankY == Integer.MIN_VALUE || flankY < lipY - 4) {
                return false;
            }
        }
        return true;
    }

    private static boolean hasDownhillDrop(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int lipX,
            int lipY,
            int lipZ,
            double ux,
            double uz,
            int requiredDropBlocks
    ) {
        for (int fwd : new int[]{3, 5, 7}) {
            int wx = (int) Math.round(lipX + ux * fwd);
            int wz = (int) Math.round(lipZ + uz * fwd);
            int minClearY = lipY - requiredDropBlocks + 1;
            if (!canWrite(level, centerChunk, wx, minClearY, wz)) {
                return false;
            }
            for (int y = lipY + 1; y >= minClearY; y--) {
                cursor.set(wx, y, wz);
                BlockState state = level.getBlockState(cursor);
                if (!state.getFluidState().isEmpty() || isSolidRidgeGround(state)) {
                    return false;
                }
            }
        }
        return true;
    }
}
