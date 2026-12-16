package ddraig.net.entropica.worldgen.feature.biome22;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.function.Supplier;

/**
 * Shared bootstrap-safe block state resolvers, geothermal pool containment helpers,
 * natural terrain foundation skirts, willow vine hanging helpers, and 3x3 chunk write guards
 * for Biome #22 ({@code 3.22 Vaporous Alpine}).
 */
public final class Biome22FeatureHelper {

    // --- Biome #22 New Blocks ---
    public static final ResourceLocation GEYSER_SINTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "geyser_sinter");
    public static final ResourceLocation GEYSER_SPOUT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "geyser_spout");
    public static final ResourceLocation ALPINE_VAPOR_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "alpine_vapor_lantern");
    public static final ResourceLocation ALPINE_MIST_BELL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "alpine_mist_bell");

    // --- Smart Reused Geothermal, Flora & Atmospheric Entropica Blocks ---
    public static final ResourceLocation STEAM_VENT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "steam_vent");
    public static final ResourceLocation STEAMING_SPRING_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "steaming_spring_stone");
    public static final ResourceLocation STEAMING_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "steaming_ice");
    public static final ResourceLocation VAPOR_CONDENSER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_condenser");
    public static final ResourceLocation VAPOR_LIFT_MAT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_lift_mat");
    public static final ResourceLocation VAPOR_WEAVER_LICHEN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_weaver_lichen");
    public static final ResourceLocation MIST_VEIL_FERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mist_veil_fern");
    public static final ResourceLocation MIST_VEIL_MARSHMALLOW_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mist_veil_marshmallow");
    public static final ResourceLocation AURORAL_BUTTERCUP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "auroral_buttercup");
    public static final ResourceLocation FROST_WILLOW_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frost_willow_leaves");
    public static final ResourceLocation FROST_WILLOW_VINES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frost_willow_vines");
    public static final ResourceLocation CLOUD_BANK_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cloud_bank_block");
    public static final ResourceLocation BLUE_FROZEN_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blue_frozen_moss");
    public static final ResourceLocation BLUE_FROZEN_MOSS_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blue_frozen_moss_carpet");
    public static final ResourceLocation BASALT_COLUMN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "basalt_column");
    public static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    public static final ResourceLocation TOUGH_FIBER_ROPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tough_fiber_rope");

    // --- Reused Aesthetic Glass Blocks ---
    public static final ResourceLocation VAPOR_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_glass");
    public static final ResourceLocation AURA_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aura_glass");
    public static final ResourceLocation PEACH_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "peach_glass");

    // --- Reused Silver Pine & Amber Timber Sets ---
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

    public static final ResourceLocation AMBER_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_log");
    public static final ResourceLocation STRIPPED_AMBER_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_amber_log");
    public static final ResourceLocation STRIPPED_AMBER_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_amber_wood");
    public static final ResourceLocation AMBER_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_planks");
    public static final ResourceLocation AMBER_STAIRS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_stairs");
    public static final ResourceLocation AMBER_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_slab");
    public static final ResourceLocation AMBER_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_fence");
    public static final ResourceLocation AMBER_BARREL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_barrel");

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

    private Biome22FeatureHelper() {}

    public record ValleyRimAnchor(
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

    // --- Biome #22 New Block Resolvers ---

    public static BlockState geyserSinter() {
        return resolveRegisteredBlock(GEYSER_SINTER_ID,
                () -> ModBlocks.GEYSER_SINTER.get(), Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState geyserSpout(boolean waterlogged) {
        BlockState state = resolveRegisteredBlock(GEYSER_SPOUT_ID,
                () -> ModBlocks.GEYSER_SPOUT.get(), Blocks.SMOOTH_BASALT).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        }
        return state;
    }

    public static BlockState alpineVaporLantern(boolean hanging) {
        BlockState state = resolveRegisteredBlock(ALPINE_VAPOR_LANTERN_ID,
                () -> ModBlocks.ALPINE_VAPOR_LANTERN.get(), Blocks.LANTERN).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HANGING)) {
            state = state.setValue(BlockStateProperties.HANGING, hanging);
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    public static BlockState alpineMistBell() {
        return resolveRegisteredBlock(ALPINE_MIST_BELL_ID,
                () -> ModBlocks.ALPINE_MIST_BELL.get(), Blocks.PINK_TULIP).defaultBlockState();
    }

    // --- Geothermal, Botanical & Mineral Block Resolvers ---

    public static BlockState steamVent() {
        return resolveRegisteredBlock(STEAM_VENT_ID,
                () -> ModBlocks.STEAM_VENT.get(), Blocks.MAGMA_BLOCK).defaultBlockState();
    }

    public static BlockState steamingSpringStone() {
        return resolveRegisteredBlock(STEAMING_SPRING_STONE_ID,
                () -> ModBlocks.STEAMING_SPRING_STONE.get(), Blocks.SMOOTH_BASALT).defaultBlockState();
    }

    public static BlockState vaporCondenser() {
        return resolveRegisteredBlock(VAPOR_CONDENSER_ID,
                () -> ModBlocks.VAPOR_CONDENSER.get(), Blocks.TUFF).defaultBlockState();
    }

    public static BlockState vaporLiftMat() {
        return resolveRegisteredBlock(VAPOR_LIFT_MAT_ID,
                () -> ModBlocks.VAPOR_LIFT_MAT.get(), Blocks.MOSS_CARPET).defaultBlockState();
    }

    public static Block vaporWeaverLichenBlock() {
        return resolveRegisteredBlock(VAPOR_WEAVER_LICHEN_ID,
                () -> ModBlocks.VAPOR_WEAVER_LICHEN.get(), Blocks.GLOW_LICHEN);
    }

    public static BlockState vaporWeaverLichen(Direction attachFace) {
        Block lichenBlock = vaporWeaverLichenBlock();
        BlockState state = lichenBlock.defaultBlockState();
        for (Direction dir : Direction.values()) {
            BooleanProperty faceProp = MultifaceBlock.getFaceProperty(dir);
            if (state.hasProperty(faceProp)) {
                state = state.setValue(faceProp, false);
            }
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        BooleanProperty targetProp = MultifaceBlock.getFaceProperty(attachFace);
        if (state.hasProperty(targetProp)) {
            state = state.setValue(targetProp, true);
        }
        return state;
    }

    public static BlockState mistVeilFern() {
        return resolveRegisteredBlock(MIST_VEIL_FERN_ID,
                () -> ModBlocks.MIST_VEIL_FERN.get(), Blocks.FERN).defaultBlockState();
    }

    public static BlockState mistVeilMarshmallow() {
        return resolveRegisteredBlock(MIST_VEIL_MARSHMALLOW_ID,
                () -> ModBlocks.MIST_VEIL_MARSHMALLOW.get(), Blocks.OXEYE_DAISY).defaultBlockState();
    }

    public static BlockState auroralButtercup() {
        return resolveRegisteredBlock(AURORAL_BUTTERCUP_ID,
                () -> ModBlocks.AURORAL_BUTTERCUP.get(), Blocks.DANDELION).defaultBlockState();
    }

    public static BlockState persistentFrostWillowLeaves() {
        Block block = resolveRegisteredBlock(FROST_WILLOW_LEAVES_ID,
                () -> ModBlocks.FROST_WILLOW_LEAVES.get(), Blocks.AZALEA_LEAVES);
        return makePersistentLeaves(block);
    }

    public static Block frostWillowVinesBlock() {
        return resolveRegisteredBlock(FROST_WILLOW_VINES_ID,
                () -> ModBlocks.FROST_WILLOW_VINES.get(), Blocks.VINE);
    }

    public static BlockState cloudBankBlock() {
        return resolveRegisteredBlock(CLOUD_BANK_BLOCK_ID,
                () -> ModBlocks.CLOUD_BANK_BLOCK.get(), Blocks.SNOW_BLOCK).defaultBlockState();
    }

    public static BlockState blueFrozenMoss() {
        return resolveRegisteredBlock(BLUE_FROZEN_MOSS_ID,
                () -> ModBlocks.BLUE_FROZEN_MOSS.get(), Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState blueFrozenMossCarpet() {
        return resolveRegisteredBlock(BLUE_FROZEN_MOSS_CARPET_ID,
                () -> ModBlocks.BLUE_FROZEN_MOSS_CARPET.get(), Blocks.MOSS_CARPET).defaultBlockState();
    }

    public static BlockState basaltColumn(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(BASALT_COLUMN_ID,
                () -> ModBlocks.BASALT_COLUMN.get(), Blocks.BASALT).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState basalt(Direction.Axis axis) {
        BlockState state = Blocks.BASALT.defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState coarseGravel() {
        return resolveRegisteredBlock(COARSE_GRAVEL_ID,
                () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState toughFiberRope() {
        return resolveRegisteredBlock(TOUGH_FIBER_ROPE_ID,
                () -> ModBlocks.TOUGH_FIBER_ROPE.get(), Blocks.SPRUCE_FENCE).defaultBlockState();
    }

    public static BlockState tuffWall() {
        return Blocks.TUFF_WALL.defaultBlockState();
    }

    public static BlockState tuffSlab(SlabType type) {
        return Blocks.TUFF_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    public static BlockState tuffStairs(Direction facing, Half half) {
        return Blocks.TUFF_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half);
    }

    public static BlockState vaporGlass() {
        return resolveBlock(VAPOR_GLASS_ID, Blocks.CYAN_STAINED_GLASS).defaultBlockState();
    }

    public static BlockState auraGlass() {
        return resolveBlock(AURA_GLASS_ID, Blocks.ORANGE_STAINED_GLASS).defaultBlockState();
    }

    public static BlockState peachGlass() {
        return resolveBlock(PEACH_GLASS_ID, Blocks.PINK_STAINED_GLASS).defaultBlockState();
    }

    // --- Silver Pine & Amber Architectural Timber Resolvers ---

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
        return resolveRegisteredBlock(SILVER_PINE_FENCE_ID,
                () -> ModBlocks.SILVER_PINE_FENCE.get(), Blocks.SPRUCE_FENCE).defaultBlockState();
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
        Block block = resolveRegisteredBlock(SILVER_PINE_LEAVES_ID,
                () -> ModBlocks.SILVER_PINE_LEAVES.get(), Blocks.SPRUCE_LEAVES);
        return makePersistentLeaves(block);
    }

    public static BlockState amberLog(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(AMBER_LOG_ID,
                () -> ModBlocks.AMBER_LOG.get(), Blocks.OAK_LOG).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState strippedAmberLog(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(STRIPPED_AMBER_LOG_ID,
                () -> ModBlocks.STRIPPED_AMBER_LOG.get(), Blocks.STRIPPED_OAK_LOG).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState strippedAmberWood(Direction.Axis axis) {
        BlockState state = resolveRegisteredBlock(STRIPPED_AMBER_WOOD_ID,
                () -> ModBlocks.STRIPPED_AMBER_WOOD.get(), Blocks.STRIPPED_OAK_WOOD).defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS)) {
            state = state.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return state;
    }

    public static BlockState amberPlanks() {
        return resolveRegisteredBlock(AMBER_PLANKS_ID,
                () -> ModBlocks.AMBER_PLANKS.get(), Blocks.OAK_PLANKS).defaultBlockState();
    }

    public static BlockState amberStairs(Direction facing, Half half) {
        BlockState state = resolveRegisteredBlock(AMBER_STAIRS_ID,
                () -> ModBlocks.AMBER_STAIRS.get(), Blocks.OAK_STAIRS).defaultBlockState();
        if (state.hasProperty(StairBlock.FACING)) {
            state = state.setValue(StairBlock.FACING, facing);
        }
        if (state.hasProperty(StairBlock.HALF)) {
            state = state.setValue(StairBlock.HALF, half);
        }
        return state;
    }

    public static BlockState amberSlab(SlabType type) {
        BlockState state = resolveRegisteredBlock(AMBER_SLAB_ID,
                () -> ModBlocks.AMBER_SLAB.get(), Blocks.OAK_SLAB).defaultBlockState();
        if (state.hasProperty(SlabBlock.TYPE)) {
            state = state.setValue(SlabBlock.TYPE, type);
        }
        return state;
    }

    public static BlockState amberFence() {
        return resolveRegisteredBlock(AMBER_FENCE_ID,
                () -> ModBlocks.AMBER_FENCE.get(), Blocks.OAK_FENCE).defaultBlockState();
    }

    public static BlockState amberBarrel(Direction facing) {
        BlockState state = resolveRegisteredBlock(AMBER_BARREL_ID,
                () -> ModBlocks.AMBER_BARREL.get(), Blocks.BARREL).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, facing);
        }
        return state;
    }

    private static BlockState makePersistentLeaves(Block leavesBlock) {
        BlockState state = leavesBlock.defaultBlockState();
        if (state.hasProperty(LeavesBlock.PERSISTENT)) {
            state = state.setValue(LeavesBlock.PERSISTENT, true);
        } else if (state.hasProperty(BlockStateProperties.PERSISTENT)) {
            state = state.setValue(BlockStateProperties.PERSISTENT, true);
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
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

    public static boolean isPavilionArchitectureBlock(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        if (state.is(Blocks.CHEST) || state.is(Blocks.BARREL)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return SILVER_PINE_PLANKS_ID.equals(key)
                || AMBER_PLANKS_ID.equals(key)
                || SILVER_PINE_STAIRS_ID.equals(key)
                || AMBER_STAIRS_ID.equals(key)
                || VAPOR_GLASS_ID.equals(key)
                || AURA_GLASS_ID.equals(key)
                || PEACH_GLASS_ID.equals(key)
                || VAPOR_CONDENSER_ID.equals(key)
                || VAPOR_LIFT_MAT_ID.equals(key);
    }

    public static boolean isNearPavilionStructure(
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
                    if (isPavilionArchitectureBlock(level.getBlockState(cursor))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean safeIsTag(BlockState state, TagKey<Block> tag) {
        try {
            return state.is(tag);
        } catch (IllegalStateException unboundTags) {
            return false;
        }
    }

    public static boolean isAirOrReplaceableAlpineCover(BlockState state) {
        if (state.isAir() || state.is(Blocks.SNOW) || state.is(Blocks.MOSS_CARPET)) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        if (safeIsTag(state, BlockTags.REPLACEABLE) || safeIsTag(state, BlockTags.FLOWERS)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (ALPINE_MIST_BELL_ID.equals(key)
                || MIST_VEIL_FERN_ID.equals(key)
                || MIST_VEIL_MARSHMALLOW_ID.equals(key)
                || AURORAL_BUTTERCUP_ID.equals(key)
                || VAPOR_WEAVER_LICHEN_ID.equals(key)
                || BLUE_FROZEN_MOSS_CARPET_ID.equals(key)) {
            return true;
        }
        return !state.blocksMotion() && state.canBeReplaced();
    }

    public static boolean isSolidAlpineGround(BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty() || state.is(Blocks.SNOW)) {
            return false;
        }
        if (safeIsTag(state, BlockTags.BASE_STONE_OVERWORLD)
                || safeIsTag(state, BlockTags.DIRT)
                || state.is(Blocks.STONE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.MUD)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return GEYSER_SINTER_ID.equals(key)
                || STEAMING_SPRING_STONE_ID.equals(key)
                || STEAM_VENT_ID.equals(key)
                || STEAMING_ICE_ID.equals(key)
                || BASALT_COLUMN_ID.equals(key)
                || BLUE_FROZEN_MOSS_ID.equals(key)
                || COARSE_GRAVEL_ID.equals(key)
                || CLOUD_BANK_BLOCK_ID.equals(key);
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
        if (isSolidAlpineGround(below) && isAirOrReplaceableAlpineCover(atOrigin)) {
            return refY - 1;
        }

        int maxY = Math.min(level.getMaxY() - 4, refY + scanUp);
        int minY = Math.max(level.getMinY() + 2, refY - scanDown);
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            if (!isSolidAlpineGround(level.getBlockState(cursor))) {
                continue;
            }
            cursor.set(x, y + 1, z);
            if (isAirOrReplaceableAlpineCover(level.getBlockState(cursor))) {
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
            if (isSolidAlpineGround(existing) || existing.is(Blocks.BEDROCK)) {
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

    public static void tryPlaceAlpineFlora(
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
        tryPlaceAlpineFloraDirect(level, centerChunk, cursor, x, y, z, floraState);
    }

    public static void tryPlaceAlpineFloraDirect(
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

    public static void tryClingVaporLichen(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            Direction supportFace
    ) {
        if (!canWrite(level, centerChunk, x, y, z)) {
            return;
        }
        int sx = x + supportFace.getStepX();
        int sy = y + supportFace.getStepY();
        int sz = z + supportFace.getStepZ();
        if (!canWrite(level, centerChunk, sx, sy, sz)) {
            return;
        }
        cursor.set(sx, sy, sz);
        if (!level.getBlockState(cursor).isFaceSturdy(level, cursor, supportFace.getOpposite())) {
            return;
        }
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        if (!existing.isAir() && !existing.is(Blocks.SNOW)) {
            return;
        }
        BlockState lichen = vaporWeaverLichen(supportFace);
        if (lichen.canSurvive(level, cursor)) {
            level.setBlock(cursor, lichen, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    /**
     * Hangs a vertical curtain of {@code entropica:frost_willow_vines} backed by an inward leaf/log face
     * (and overhead leaf face on segment 0) so {@code VineBlock.canSurvive} is satisfied on every segment.
     */
    public static int hangSupportedWillowVineCurtain(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int topX,
            int topY,
            int topZ,
            Direction inwardDir,
            int desiredLength
    ) {
        if (inwardDir.getAxis() == Direction.Axis.Y || desiredLength <= 0) {
            return 0;
        }
        int inX = topX + inwardDir.getStepX();
        int inZ = topZ + inwardDir.getStepZ();
        if (!canWrite(level, centerChunk, inX, topY, inZ) || !canWrite(level, centerChunk, topX, topY, topZ)) {
            return 0;
        }
        BlockPos inwardPos = new BlockPos(inX, topY, inZ);
        if (!VineBlock.isAcceptableNeighbour(level, inwardPos, inwardDir)) {
            return 0;
        }

        Block vineBlock = frostWillowVinesBlock();
        BooleanProperty inwardProp = VineBlock.getPropertyForFace(inwardDir);
        BlockState baseVine = cleanVineState(vineBlock);
        if (!baseVine.hasProperty(inwardProp)) {
            return 0;
        }

        BlockPos topPos = new BlockPos(topX, topY, topZ);
        boolean hasOverheadSupport = VineBlock.isAcceptableNeighbour(level, topPos.above(), Direction.DOWN);
        int placed = 0;

        for (int i = 0; i < desiredLength; i++) {
            int curY = topY - i;
            if (!canWrite(level, centerChunk, topX, curY, topZ) || curY <= level.getMinY() + 2) {
                break;
            }
            cursor.set(topX, curY, topZ);
            BlockState existing = level.getBlockState(cursor);
            if (!existing.isAir() && !existing.is(Blocks.SNOW)) {
                break;
            }
            if (!existing.getFluidState().isEmpty()) {
                break;
            }

            BlockState segState = baseVine.setValue(inwardProp, true);
            if (i == 0 && hasOverheadSupport && segState.hasProperty(VineBlock.UP)) {
                segState = segState.setValue(VineBlock.UP, true);
            }
            BlockPos segPos = cursor.immutable();
            if (!segState.canSurvive(level, segPos)) {
                break;
            }
            level.setBlock(segPos, segState, Block.UPDATE_CLIENTS);
            placed++;
        }
        return placed;
    }

    private static BlockState cleanVineState(Block vineBlock) {
        BlockState state = vineBlock.defaultBlockState();
        for (BooleanProperty prop : new BooleanProperty[]{
                VineBlock.UP, VineBlock.NORTH, VineBlock.SOUTH, VineBlock.EAST, VineBlock.WEST
        }) {
            if (state.hasProperty(prop)) {
                state = state.setValue(prop, false);
            }
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    /**
     * Scans for a gentle or steep alpine meadow valley-rim drop-off with uphill backing so
     * rim shelves and geothermal alcoves anchor naturally into slopes without floating.
     */
    public static ValleyRimAnchor findVerifiedValleyRimAnchor(
            WorldGenLevel level,
            BlockPos rawOrigin,
            RandomSource random,
            int minDropBlocks
    ) {
        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 14) {
            return null;
        }
        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int baseX = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int baseZ = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int startDir = random.nextInt(EIGHT_DIRS.length);

        for (int d = 0; d < EIGHT_DIRS.length; d++) {
            double[] dir = EIGHT_DIRS[(startDir + d) % EIGHT_DIRS.length];
            double ux = dir[0];
            double uz = dir[1];
            double nx = -uz;
            double nz = ux;

            int lipY = findGroundYNear(level, centerChunk, cursor, baseX, rawOrigin.getY(), baseZ, 5, 6);
            if (lipY == Integer.MIN_VALUE) {
                continue;
            }
            int backX = (int) Math.round(baseX - ux * 3.0D);
            int backZ = (int) Math.round(baseZ - uz * 3.0D);
            int fwdX = (int) Math.round(baseX + ux * 4.0D);
            int fwdZ = (int) Math.round(baseZ + uz * 4.0D);
            if (!canWrite(level, centerChunk, backX, lipY, backZ) || !canWrite(level, centerChunk, fwdX, lipY, fwdZ)) {
                continue;
            }
            int backY = findGroundYNear(level, centerChunk, cursor, backX, lipY + 3, backZ, 6, 6);
            int fwdY = findGroundYNear(level, centerChunk, cursor, fwdX, lipY, fwdZ, 4, 12);
            if (backY != Integer.MIN_VALUE && fwdY != Integer.MIN_VALUE
                    && backY >= lipY - 1 && (lipY - fwdY) >= minDropBlocks) {
                return new ValleyRimAnchor(baseX, lipY, baseZ, ux, uz, nx, nz);
            }
        }
        return null;
    }
}
