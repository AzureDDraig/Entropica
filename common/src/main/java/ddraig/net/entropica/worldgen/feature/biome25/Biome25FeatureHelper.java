package ddraig.net.entropica.worldgen.feature.biome25;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.NecroticRoseOfJerichoBlock;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.function.Supplier;

/**
 * Shared bootstrap-safe natural block resolvers, foundation builders, and 3x3 chunk write guards
 * for Biome #25 ({@code 3.25 Frost-Tomb Barrow}).
 *
 * <p>Strictly zero cut-brick or tile blocks in natural worldgen features; surface formations use
 * rough {@code Cobbled Deepslate}, {@code Tuff}, {@code Basalt Column}, {@code Aegis-Plated Stone},
 * {@code Packed Ice}, {@code Blue Ice}, {@code Podzol}, {@code Necrotic Soil}, and {@code Silver-Pine} timber.</p>
 */
public final class Biome25FeatureHelper {

    public static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    public static final ResourceLocation STRIPPED_SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_silver_pine_log");
    public static final ResourceLocation SILVER_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_wood");
    public static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_leaves");
    public static final ResourceLocation SILVER_NEEDLE_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_needle_carpet");
    public static final ResourceLocation NECROTIC_SOIL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "necrotic_soil");
    public static final ResourceLocation BARROW_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_moss");
    public static final ResourceLocation BARROW_MOSS_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_moss_carpet");
    public static final ResourceLocation GRAVE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "grave_moss");
    public static final ResourceLocation CRYPT_GRAVE_ROOT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crypt_grave_root");
    public static final ResourceLocation RIME_CAP_MUSHROOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rime_cap_mushroom");
    public static final ResourceLocation BARROW_FUNGAL_SHELF_CAP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_fungal_shelf_cap");
    public static final ResourceLocation NECROTIC_ROSE_OF_JERICHO_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "necrotic_rose_of_jericho");
    public static final ResourceLocation TALL_NECROTIC_ROSE_OF_JERICHO_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tall_necrotic_rose_of_jericho");
    public static final ResourceLocation CRYPT_SIPHON_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crypt_siphon_lantern");
    public static final ResourceLocation RUNED_BRAZIER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "runed_brazier");
    public static final ResourceLocation BASALT_COLUMN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "basalt_column");
    public static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    public static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");

    private Biome25FeatureHelper() {}

    public static Block resolveRegisteredBlock(ResourceLocation id, Supplier<Block> supplier, Block fallback) {
        var opt = BuiltInRegistries.BLOCK.getOptional(id);
        if (opt.isPresent()) {
            return opt.get();
        }
        if (supplier != null) {
            try {
                Block b = supplier.get();
                if (b != null) {
                    return b;
                }
            } catch (Throwable ignored) {
            }
        }
        return fallback;
    }

    public static BlockState silverPineLog(Direction.Axis axis) {
        BlockState st = resolveRegisteredBlock(SILVER_PINE_LOG_ID,
                () -> ModBlocks.SILVER_PINE_LOG.get(), Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState strippedSilverPineLog(Direction.Axis axis) {
        BlockState st = resolveRegisteredBlock(STRIPPED_SILVER_PINE_LOG_ID,
                () -> ModBlocks.STRIPPED_SILVER_PINE_LOG.get(), Blocks.STRIPPED_SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState silverPineWood(Direction.Axis axis) {
        BlockState st = resolveRegisteredBlock(SILVER_PINE_WOOD_ID,
                () -> ModBlocks.SILVER_PINE_WOOD.get(), Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState spruceLog(Direction.Axis axis) {
        return Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState spruceWood(Direction.Axis axis) {
        return Blocks.SPRUCE_WOOD.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState silverPineLeaves() {
        BlockState st = resolveRegisteredBlock(SILVER_PINE_LEAVES_ID,
                () -> ModBlocks.SILVER_PINE_LEAVES.get(), Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        return st;
    }

    public static BlockState spruceLeaves() {
        return Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
    }

    public static BlockState silverNeedleCarpet() {
        return resolveRegisteredBlock(SILVER_NEEDLE_CARPET_ID,
                () -> ModBlocks.SILVER_NEEDLE_CARPET.get(), Blocks.MOSS_CARPET).defaultBlockState();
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

    public static BlockState cryptGraveRoot() {
        return resolveRegisteredBlock(CRYPT_GRAVE_ROOT_ID,
                () -> ModBlocks.CRYPT_GRAVE_ROOT.get(), Blocks.FERN).defaultBlockState();
    }

    public static BlockState rimeCapMushroom() {
        return resolveRegisteredBlock(RIME_CAP_MUSHROOM_ID,
                () -> ModBlocks.RIME_CAP_MUSHROOM.get(), Blocks.BROWN_MUSHROOM).defaultBlockState();
    }

    public static BlockState necroticRoseOfJericho(boolean blooming) {
        BlockState st = resolveRegisteredBlock(NECROTIC_ROSE_OF_JERICHO_ID,
                () -> ModBlocks.NECROTIC_ROSE_OF_JERICHO.get(), Blocks.DEAD_BUSH).defaultBlockState();
        if (st.hasProperty(NecroticRoseOfJerichoBlock.BLOOMING)) {
            st = st.setValue(NecroticRoseOfJerichoBlock.BLOOMING, blooming);
        }
        return st;
    }

    public static Block tallNecroticRoseOfJerichoBlock() {
        return resolveRegisteredBlock(TALL_NECROTIC_ROSE_OF_JERICHO_ID,
                () -> ModBlocks.TALL_NECROTIC_ROSE_OF_JERICHO.get(), Blocks.LARGE_FERN);
    }

    public static BlockState cryptSiphonLantern(boolean hanging) {
        BlockState st = resolveRegisteredBlock(CRYPT_SIPHON_LANTERN_ID,
                () -> ModBlocks.CRYPT_SIPHON_LANTERN.get(), Blocks.SOUL_LANTERN).defaultBlockState();
        if (st.hasProperty(LanternBlock.HANGING)) {
            st = st.setValue(LanternBlock.HANGING, hanging);
        } else {
            Property<?> p = st.getBlock().getStateDefinition().getProperty("hanging");
            if (p instanceof BooleanProperty bp) {
                st = st.setValue(bp, hanging);
            }
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState runedBrazier(boolean lit) {
        BlockState st = resolveRegisteredBlock(RUNED_BRAZIER_ID,
                () -> ModBlocks.RUNED_BRAZIER.get(), Blocks.SOUL_CAMPFIRE).defaultBlockState();
        if (st.hasProperty(BlockStateProperties.LIT)) {
            st = st.setValue(BlockStateProperties.LIT, lit);
        } else {
            Property<?> p = st.getBlock().getStateDefinition().getProperty("lit");
            if (p instanceof BooleanProperty bp) {
                st = st.setValue(bp, lit);
            }
        }
        return st;
    }

    public static BlockState basaltColumn(Direction.Axis axis) {
        BlockState st = resolveRegisteredBlock(BASALT_COLUMN_ID,
                () -> ModBlocks.BASALT_COLUMN.get(), Blocks.POLISHED_BASALT).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState aegisPlatedStone() {
        return resolveRegisteredBlock(AEGIS_PLATED_STONE_ID,
                () -> ModBlocks.AEGIS_PLATED_STONE.get(), Blocks.ANDESITE).defaultBlockState();
    }

    public static BlockState coarseGravel() {
        return resolveRegisteredBlock(COARSE_GRAVEL_ID,
                () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL).defaultBlockState();
    }

    public static boolean isWithinWriteWindow(ChunkPos centerChunk, int x, int z) {
        return Math.abs((x >> 4) - centerChunk.x) <= 1 && Math.abs((z >> 4) - centerChunk.z) <= 1;
    }

    public static boolean isTombStructureBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return p.contains("barrow_pillar")
                || p.contains("chiseled_frost_barrow")
                || p.contains("frost_breath_trap")
                || p.contains("barrow_burial_urn")
                || p.contains("spawner")
                || p.contains("chest");
    }

    public static boolean isNearCatacombsStructure(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int cx, int cy, int cz, int radius
    ) {
        for (int dx = -radius; dx <= radius; dx += 4) {
            for (int dz = -radius; dz <= radius; dz += 4) {
                int x = cx + dx;
                int z = cz + dz;
                if (!isWithinWriteWindow(centerChunk, x, z)) {
                    continue;
                }
                cursor.set(x, cy, z);
                if (isTombStructureBlock(level.getBlockState(cursor))) {
                    return true;
                }
                cursor.set(x, cy + 1, z);
                if (isTombStructureBlock(level.getBlockState(cursor))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isNaturalBarrowGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.STONE)
                || state.is(Blocks.GRAVEL)
                || state.is(BlockTags.DIRT)
                || state.is(BlockTags.BASE_STONE_OVERWORLD)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "necrotic_soil".equals(p)
                || "barrow_moss".equals(p)
                || "coarse_gravel".equals(p)
                || "aegis_plated_stone".equals(p)
                || "basalt_column".equals(p);
    }

    public static boolean isReplaceableAirOrCover(BlockState state) {
        if (state == null || state.isAir() || state.is(Blocks.SNOW) || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.FERN) || state.is(BlockTags.REPLACEABLE)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "silver_needle_carpet".equals(p)
                || "barrow_moss_carpet".equals(p)
                || "grave_moss".equals(p);
    }

    public static int findGroundYNear(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int hintY, int z, int upSearch, int downSearch
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z)) {
            return Integer.MIN_VALUE;
        }
        int maxY = Math.min(level.getMaxY() - 2, hintY + upSearch);
        int minY = Math.max(level.getMinY() + 1, hintY - downSearch);
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            BlockState below = level.getBlockState(cursor);
            if (!below.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE;
            }
            if (isNaturalBarrowGround(below)) {
                cursor.set(x, y + 1, z);
                BlockState above = level.getBlockState(cursor);
                if (above.getFluidState().isEmpty() && isReplaceableAirOrCover(above)) {
                    return y;
                }
            }
        }
        return Integer.MIN_VALUE;
    }

    public static void safeSetBlock(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState state
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() || y >= level.getMaxY()) {
            return;
        }
        cursor.set(x, y, z);
        BlockState cur = level.getBlockState(cursor);
        if (isTombStructureBlock(cur) || cur.is(Blocks.BEDROCK)) {
            return;
        }
        level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    public static void safeSetAirOrLeaves(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState state
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() || y >= level.getMaxY()) {
            return;
        }
        cursor.set(x, y, z);
        BlockState cur = level.getBlockState(cursor);
        if (isReplaceableAirOrCover(cur)) {
            level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    public static void fillNaturalFoundationDown(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int topY, int z, BlockState deepState, BlockState capState, int maxDepth
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z)) {
            return;
        }
        safeSetBlock(level, centerChunk, cursor, x, topY, z, capState);
        for (int d = 1; d <= maxDepth; d++) {
            int y = topY - d;
            if (y <= level.getMinY()) {
                break;
            }
            cursor.set(x, y, z);
            BlockState existing = level.getBlockState(cursor);
            if (existing.isAir() || !existing.getFluidState().isEmpty() || isReplaceableAirOrCover(existing)) {
                level.setBlock(cursor, deepState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            } else {
                break;
            }
        }
    }

    public static void tryAttachBarrowShelf(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int trunkX, int trunkY, int trunkZ, Direction outDir
    ) {
        int sx = trunkX + outDir.getStepX();
        int sz = trunkZ + outDir.getStepZ();
        if (!isWithinWriteWindow(centerChunk, sx, sz)) {
            return;
        }
        cursor.set(sx, trunkY, sz);
        if (!isReplaceableAirOrCover(level.getBlockState(cursor))) {
            return;
        }
        BlockState shelf = resolveRegisteredBlock(BARROW_FUNGAL_SHELF_CAP_ID,
                () -> ModBlocks.BARROW_FUNGAL_SHELF_CAP.get(), Blocks.BROWN_MUSHROOM).defaultBlockState();
        if (shelf.hasProperty(HorizontalDirectionalBlock.FACING)) {
            shelf = shelf.setValue(HorizontalDirectionalBlock.FACING, outDir);
        } else if (shelf.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            shelf = shelf.setValue(BlockStateProperties.HORIZONTAL_FACING, outDir);
        }
        if (shelf.hasProperty(BlockStateProperties.WATERLOGGED)) {
            shelf = shelf.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        if (shelf.canSurvive(level, cursor)) {
            level.setBlock(cursor, shelf, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    public static void tryPlaceBarrowFlora(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState flora
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return;
        }
        tryPlaceBarrowFloraDirect(level, centerChunk, cursor, x, y, z, flora);
    }

    public static void tryPlaceBarrowFloraDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState flora
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() || y >= level.getMaxY() - 1) {
            return;
        }
        cursor.set(x, y, z);
        if (!isReplaceableAirOrCover(level.getBlockState(cursor))) {
            return;
        }
        if (flora.canSurvive(level, cursor)) {
            level.setBlock(cursor, flora, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    public static void tryPlaceTallJericho(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return;
        }
        tryPlaceTallJerichoDirect(level, centerChunk, cursor, x, y, z);
    }

    public static void tryPlaceTallJerichoDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() || y >= level.getMaxY() - 2) {
            return;
        }
        cursor.set(x, y, z);
        if (!isReplaceableAirOrCover(level.getBlockState(cursor))) {
            return;
        }
        cursor.set(x, y + 1, z);
        if (!level.getBlockState(cursor).isAir()) {
            return;
        }
        Block tall = tallNecroticRoseOfJerichoBlock();
        BlockState lower = tall.defaultBlockState();
        if (lower.hasProperty(DoublePlantBlock.HALF)) {
            lower = lower.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
            BlockState upper = tall.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
            cursor.set(x, y, z);
            if (lower.canSurvive(level, cursor)) {
                level.setBlock(cursor, lower, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                cursor.set(x, y + 1, z);
                level.setBlock(cursor, upper, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }
}
