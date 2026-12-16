package ddraig.net.entropica.worldgen.feature.biome23;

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
 * Shared bootstrap-safe block state resolvers, bog-pool containment helpers,
 * natural terrain foundation skirts, fungal-shelf attachment helpers, and 3x3 chunk write guards
 * for Biome #23 ({@code 3.23 Boreal Heath}).
 */
public final class Biome23FeatureHelper {

    // --- Biome #23 Lean New Blocks (3 total) ---
    public static final ResourceLocation ROTTEN_PEAT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rotten_peat");
    public static final ResourceLocation BOREAL_HEATHER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_heather");
    public static final ResourceLocation PEAT_WARD_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "peat_ward_lantern");

    // --- Reused Bog, Barrow & Blight Blocks ---
    public static final ResourceLocation NECROTIC_SLIME_PATCH_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "necrotic_slime_patch");
    public static final ResourceLocation NECROTIC_SLIME_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "necrotic_slime_block");
    public static final ResourceLocation NECROTIC_SOIL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "necrotic_soil");
    public static final ResourceLocation BARROW_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_moss");
    public static final ResourceLocation BARROW_MOSS_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_moss_carpet");
    public static final ResourceLocation GRAVE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "grave_moss");
    public static final ResourceLocation SOOT_VEIL_BLIGHT_CAP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "soot_veil_blight_cap");
    public static final ResourceLocation BLIGHT_FUNGAL_SHELF_CAP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blight_fungal_shelf_cap");
    public static final ResourceLocation NECROTIC_ROSE_OF_JERICHO_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "necrotic_rose_of_jericho");
    public static final ResourceLocation TOUGH_FIBER_ROPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tough_fiber_rope");

    private Biome23FeatureHelper() {}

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

    // --- Biome #23 New Block Resolvers ---

    public static BlockState rottenPeat() {
        return resolveBlock(ROTTEN_PEAT_ID, Blocks.PODZOL).defaultBlockState();
    }

    public static BlockState borealHeather() {
        return resolveBlock(BOREAL_HEATHER_ID, Blocks.ALLIUM).defaultBlockState();
    }

    public static BlockState peatWardLantern(boolean hanging) {
        BlockState state = resolveBlock(PEAT_WARD_LANTERN_ID, Blocks.LANTERN).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HANGING)) {
            state = state.setValue(BlockStateProperties.HANGING, hanging);
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    // --- Reused Bog, Blight & Barrow Block Resolvers ---

    public static BlockState necroticSlimePatch() {
        return resolveRegisteredBlock(NECROTIC_SLIME_PATCH_ID,
                () -> ModBlocks.NECROTIC_SLIME_PATCH.get(), Blocks.MOSS_CARPET).defaultBlockState();
    }

    public static BlockState necroticSlimeBlock() {
        return resolveRegisteredBlock(NECROTIC_SLIME_BLOCK_ID,
                () -> ModBlocks.NECROTIC_SLIME_BLOCK.get(), Blocks.SLIME_BLOCK).defaultBlockState();
    }

    public static BlockState necroticSoil() {
        return resolveRegisteredBlock(NECROTIC_SOIL_ID,
                () -> ModBlocks.NECROTIC_SOIL.get(), Blocks.COARSE_DIRT).defaultBlockState();
    }

    public static BlockState barrowMoss() {
        return resolveRegisteredBlock(BARROW_MOSS_ID,
                () -> ModBlocks.BARROW_MOSS.get(), Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState barrowMossCarpet() {
        return resolveRegisteredBlock(BARROW_MOSS_CARPET_ID,
                () -> ModBlocks.BARROW_MOSS_CARPET.get(), Blocks.MOSS_CARPET).defaultBlockState();
    }

    public static BlockState graveMoss() {
        return resolveRegisteredBlock(GRAVE_MOSS_ID,
                () -> ModBlocks.GRAVE_MOSS.get(), Blocks.MOSS_CARPET).defaultBlockState();
    }

    public static BlockState sootVeilBlightCap() {
        BlockState state = resolveRegisteredBlock(SOOT_VEIL_BLIGHT_CAP_ID,
                () -> ModBlocks.SOOT_VEIL_BLIGHT_CAP.get(), Blocks.BROWN_MUSHROOM).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, Direction.UP);
        }
        return state;
    }

    public static BlockState blightFungalShelfCap(Direction outwardFacing) {
        BlockState state = resolveRegisteredBlock(BLIGHT_FUNGAL_SHELF_CAP_ID,
                () -> ModBlocks.BLIGHT_FUNGAL_SHELF_CAP.get(), Blocks.BROWN_MUSHROOM).defaultBlockState();
        Direction horizontal = outwardFacing.getAxis().isHorizontal() ? outwardFacing : Direction.NORTH;
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            state = state.setValue(HorizontalDirectionalBlock.FACING, horizontal);
        }
        return state;
    }

    public static BlockState necroticRoseOfJericho() {
        return resolveRegisteredBlock(NECROTIC_ROSE_OF_JERICHO_ID,
                () -> ModBlocks.NECROTIC_ROSE_OF_JERICHO.get(), Blocks.DEAD_BUSH).defaultBlockState();
    }

    public static BlockState toughFiberRope() {
        BlockState state = resolveRegisteredBlock(TOUGH_FIBER_ROPE_ID,
                () -> ModBlocks.TOUGH_FIBER_ROPE.get(), Blocks.OAK_FENCE).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    public static BlockState barrel(Direction facing) {
        BlockState state = Blocks.BARREL.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, facing);
        }
        return state;
    }

    // --- Vanilla Boreal Spruce & Natural Moorland Stone Helpers ---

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

    public static BlockState persistentSpruceLeaves() {
        return Blocks.SPRUCE_LEAVES.defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, true)
                .setValue(LeavesBlock.WATERLOGGED, false);
    }

    public static BlockState tuffWall() {
        return Blocks.TUFF_WALL.defaultBlockState();
    }

    public static BlockState cobblestoneWall() {
        return Blocks.COBBLESTONE_WALL.defaultBlockState();
    }

    public static BlockState mossyCobblestoneWall() {
        return Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState();
    }

    public static BlockState mossyCobblestoneSlab(SlabType type) {
        return Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type)
                .setValue(SlabBlock.WATERLOGGED, false);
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

    public static boolean isShielingArchitectureBlock(BlockState state) {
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

    public static boolean isNearShielingStructure(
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
                    if (isShielingArchitectureBlock(level.getBlockState(cursor))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean isAirOrReplaceableHeathCover(BlockState state) {
        if (state.isAir()
                || state.is(Blocks.SNOW)
                || state.is(Blocks.MOSS_CARPET)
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
        if (BOREAL_HEATHER_ID.equals(key)
                || BARROW_MOSS_CARPET_ID.equals(key)
                || GRAVE_MOSS_ID.equals(key)
                || SOOT_VEIL_BLIGHT_CAP_ID.equals(key)
                || NECROTIC_ROSE_OF_JERICHO_ID.equals(key)
                || NECROTIC_SLIME_PATCH_ID.equals(key)) {
            return true;
        }
        return !state.blocksMotion() && state.canBeReplaced();
    }

    public static boolean isSolidHeathGround(BlockState state) {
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
                || state.is(Blocks.MUD)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.MOSSY_COBBLESTONE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SNOW_BLOCK)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return ROTTEN_PEAT_ID.equals(key)
                || NECROTIC_SOIL_ID.equals(key)
                || BARROW_MOSS_ID.equals(key)
                || NECROTIC_SLIME_BLOCK_ID.equals(key);
    }

    public static boolean isLogSupportBlock(BlockState state) {
        if (state.is(Blocks.SPRUCE_LOG)
                || state.is(Blocks.STRIPPED_SPRUCE_LOG)
                || state.is(Blocks.SPRUCE_WOOD)
                || state.is(Blocks.STRIPPED_SPRUCE_WOOD)) {
            return true;
        }
        return safeIsTag(state, BlockTags.LOGS);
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
        if (isSolidHeathGround(below) && isAirOrReplaceableHeathCover(atOrigin)) {
            return refY - 1;
        }

        int maxY = Math.min(level.getMaxY() - 4, refY + scanUp);
        int minY = Math.max(level.getMinY() + 2, refY - scanDown);
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            if (!isSolidHeathGround(level.getBlockState(cursor))) {
                continue;
            }
            cursor.set(x, y + 1, z);
            if (isAirOrReplaceableHeathCover(level.getBlockState(cursor))) {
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
            if (isSolidHeathGround(existing) || existing.is(Blocks.BEDROCK)) {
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

    public static boolean tryPlaceHeathFlora(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            BlockState floraState
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceHeathFloraDirect(level, centerChunk, cursor, x, y, z, floraState);
    }

    public static boolean tryPlaceHeathFloraDirect(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            BlockState floraState
    ) {
        if (!canWrite(level, centerChunk, x, y, z)) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        if (!existing.isAir() && !existing.is(Blocks.SNOW)) {
            return false;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isSolidHeathGround(below)) {
            return false;
        }
        cursor.set(x, y, z);
        boolean canSurvive;
        try {
            canSurvive = floraState.canSurvive(level, cursor);
        } catch (IllegalStateException unboundTags) {
            canSurvive = true;
        }
        if (canSurvive) {
            level.setBlock(cursor, floraState, Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }

    /**
     * Attaches a horizontal {@code Blight Fungal Shelf Cap} onto an adjacent log block with
     * tag-safe fallback so headless verification never hits unbound block tags.
     */
    public static boolean tryAttachBlightShelf(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int logX,
            int logY,
            int logZ,
            Direction outwardDir
    ) {
        if (!outwardDir.getAxis().isHorizontal()) {
            return false;
        }
        int sx = logX + outwardDir.getStepX();
        int sz = logZ + outwardDir.getStepZ();
        if (!canWrite(level, centerChunk, logX, logY, logZ) || !canWrite(level, centerChunk, sx, logY, sz)) {
            return false;
        }
        cursor.set(logX, logY, logZ);
        if (!isLogSupportBlock(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(sx, logY, sz);
        BlockState existing = level.getBlockState(cursor);
        if (!existing.isAir() && !existing.is(Blocks.SNOW)) {
            return false;
        }
        BlockState shelf = blightFungalShelfCap(outwardDir);
        boolean canSurvive;
        try {
            canSurvive = shelf.canSurvive(level, cursor);
        } catch (IllegalStateException unboundTags) {
            canSurvive = true;
        }
        if (canSurvive) {
            level.setBlock(cursor, shelf, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        return false;
    }
}
