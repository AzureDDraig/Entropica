package ddraig.net.entropica.worldgen.feature.biome30;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.block.EntropicaFloraGroundHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Biome #30 Natural Feature #12: Mirage-Blossom Taiga Cushion ({@code mirage_peaks_blossom_cushion}).
 * Rocky {@code Podzol} &amp; {@code Coarse Dirt} alpine cushion patch dotted with
 * {@code shimmering_mirage_blossom}, {@code shimmerpetal}, {@code silver_wintergreen},
 * {@code silver_needle_carpet}, and green {@code fern}, plus shared self-contained
 * block resolvers and foundation helpers for {@code 3.30 Mirage Peaks}.
 */
public class MirageBlossomTaigaCushionFeature extends Feature<NoneFeatureConfiguration> {

    static final int HIGH_CRAG_SNOW_MIN_Y = 162;

    static final ResourceLocation VITREOUS_STONE_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "vitreous_stone");
    static final ResourceLocation MIRAGE_STRATA_STONE_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "mirage_strata_stone");
    static final ResourceLocation MIRAGE_STRATA_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "mirage_strata_slab");
    static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "coarse_gravel");
    static final ResourceLocation MIRAGE_GLASS_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "mirage_glass");
    static final ResourceLocation MIRAGE_GLASS_PANE_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "mirage_glass_pane");
    static final ResourceLocation MIRAGE_ICE_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "mirage_ice");
    static final ResourceLocation SHIMMERING_MIRAGE_BLOSSOM_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "shimmering_mirage_blossom");
    static final ResourceLocation SHIMMERPETAL_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "shimmerpetal");
    static final ResourceLocation SILVER_WINTERGREEN_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_wintergreen");
    static final ResourceLocation SILVER_NEEDLE_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_needle_carpet");
    static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_pine_log");
    static final ResourceLocation SILVER_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_pine_wood");
    static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_pine_leaves");

    public MirageBlossomTaigaCushionFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int baseGy = findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 6, 10);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }

        int radius = 3 + random.nextInt(3); // 3..5 block cushion patch radius
        if (!isWithinWriteWindow(centerChunk, ox - radius - 1, oz - radius - 1)
                || !isWithinWriteWindow(centerChunk, ox + radius + 1, oz + radius + 1)) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState mirageBlossom = shimmeringMirageBlossom();
        BlockState shimmerpetalState = shimmerpetal();
        BlockState wintergreen = silverWintergreen(true);
        BlockState needleCarpet = silverNeedleCarpet();
        BlockState fern = Blocks.FERN.defaultBlockState();

        // Pass 1: Establish natural rocky Podzol & Coarse Dirt alpine cushion pockets
        int soilCells = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distSq = dx * dx + dz * dz;
                double maxR2 = radius * radius;
                if (distSq > maxR2) {
                    continue;
                }
                double falloff = 1.0D - (distSq / (maxR2 + 0.5D));
                if (random.nextDouble() > falloff * 0.88D + 0.15D) {
                    continue;
                }

                int x = ox + dx;
                int z = oz + dz;
                int gy = findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 4) {
                    continue;
                }

                cursor.set(x, gy, z);
                BlockState curGround = level.getBlockState(cursor);
                if (EntropicaFloraGroundHelper.isAnyIce(curGround)) {
                    continue;
                }

                // Leave occasional weathered alpine border stones protruding naturally around the cushion
                if (distSq >= (radius - 1) * (radius - 1) && random.nextFloat() < 0.30F) {
                    BlockState rimRock = random.nextBoolean() ? diorite : stone;
                    fillNaturalFoundationDown(level, centerChunk, cursor, x, gy, z, stone, rimRock, 4);
                    continue;
                }

                BlockState cushionSoil = random.nextFloat() < 0.62F ? podzol : coarseDirt;
                fillNaturalFoundationDown(level, centerChunk, cursor, x, gy, z, stone, cushionSoil, 4);
                soilCells++;
            }
        }

        if (soilCells < 4) {
            return false;
        }

        // Pass 2: Dot the cushion with Shimmering Mirage Blossom, Shimmerpetal, Silver Wintergreen,
        // Silver Needle Carpet, and green Fern
        int attempts = 4 + random.nextInt(3);
        int floraPlaced = 0;
        for (int i = 0; i < attempts; i++) {
            int dx = random.nextInt(radius * 2 + 1) - radius;
            int dz = random.nextInt(radius * 2 + 1) - radius;
            if (dx * dx + dz * dz > radius * radius) {
                continue;
            }
            int x = ox + dx;
            int z = oz + dz;
            int gy = findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 3, 4);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            int py = gy + 1;
            float roll = random.nextFloat();
            boolean placed;
            if (roll < 0.24F) {
                placed = tryPlaceAlpineFloraDirect(level, centerChunk, cursor, random, x, py, z, mirageBlossom, true);
            } else if (roll < 0.42F) {
                placed = tryPlaceAlpineFloraDirect(level, centerChunk, cursor, random, x, py, z, shimmerpetalState, true);
            } else if (roll < 0.62F) {
                placed = tryPlaceAlpineFloraDirect(level, centerChunk, cursor, random, x, py, z, wintergreen, true);
            } else if (roll < 0.80F) {
                placed = tryPlaceAlpineFloraDirect(level, centerChunk, cursor, random, x, py, z, fern, true);
            } else if (roll < 0.95F || gy > 152) {
                placed = tryPlaceNeedleCarpetDirect(level, centerChunk, cursor, x, py, z, needleCarpet);
            } else {
                placed = tryPlaceAlpineFloraDirect(
                        level, centerChunk, cursor, random, x, py, z, sweetBerryBush(random), true);
            }

            if (placed) {
                floraPlaced++;
            }
        }

        return soilCells >= 4;
    }

    // =========================================================================
    // Shared Biome #30 Self-Contained Block Resolvers & Natural Worldgen Helpers
    // =========================================================================

    static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    static BlockState nonWaterlogged(BlockState state) {
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    static BlockState vitreousStone() {
        return resolveBlock(VITREOUS_STONE_ID, Blocks.DIORITE).defaultBlockState();
    }

    static BlockState mirageStrataStone() {
        return resolveBlock(MIRAGE_STRATA_STONE_ID, Blocks.CALCITE).defaultBlockState();
    }

    static BlockState mirageStrataSlab(SlabType type) {
        BlockState st = resolveBlock(MIRAGE_STRATA_SLAB_ID, Blocks.DIORITE_SLAB).defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, type);
        }
        return nonWaterlogged(st);
    }

    static BlockState coarseGravel() {
        return resolveBlock(COARSE_GRAVEL_ID, Blocks.GRAVEL).defaultBlockState();
    }

    static BlockState mirageGlass() {
        return nonWaterlogged(resolveBlock(MIRAGE_GLASS_ID, Blocks.GLASS).defaultBlockState());
    }

    static BlockState mirageGlassPane() {
        return nonWaterlogged(resolveBlock(MIRAGE_GLASS_PANE_ID, Blocks.GLASS_PANE).defaultBlockState());
    }

    static BlockState mirageIce() {
        BlockState st = resolveBlock(MIRAGE_ICE_ID, Blocks.PACKED_ICE).defaultBlockState();
        Property<?> phased = st.getBlock().getStateDefinition().getProperty("phased");
        if (phased instanceof BooleanProperty bp) {
            st = st.setValue(bp, false);
        }
        return nonWaterlogged(st);
    }

    static BlockState shimmeringMirageBlossom() {
        return nonWaterlogged(resolveBlock(SHIMMERING_MIRAGE_BLOSSOM_ID, Blocks.AZURE_BLUET).defaultBlockState());
    }

    static BlockState shimmerpetal() {
        return nonWaterlogged(resolveBlock(SHIMMERPETAL_ID, Blocks.CORNFLOWER).defaultBlockState());
    }

    static BlockState silverWintergreen(boolean berried) {
        BlockState st = resolveBlock(SILVER_WINTERGREEN_ID, Blocks.FERN).defaultBlockState();
        Property<?> prop = st.getBlock().getStateDefinition().getProperty("berried");
        if (prop instanceof BooleanProperty bp) {
            st = st.setValue(bp, berried);
        }
        return nonWaterlogged(st);
    }

    static BlockState silverNeedleCarpet() {
        return nonWaterlogged(resolveBlock(SILVER_NEEDLE_CARPET_ID, Blocks.MOSS_CARPET).defaultBlockState());
    }

    static BlockState silverPineLog(Direction.Axis axis) {
        BlockState st = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState silverPineWood(Direction.Axis axis) {
        BlockState st = resolveBlock(SILVER_PINE_WOOD_ID, Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState spruceLog(Direction.Axis axis) {
        BlockState st = Blocks.SPRUCE_LOG.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState silverPineLeavesDecayable(int distance) {
        return configureDecayableLeafState(
                resolveBlock(SILVER_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES).defaultBlockState(), distance);
    }

    static BlockState spruceLeavesDecayable(int distance) {
        return configureDecayableLeafState(Blocks.SPRUCE_LEAVES.defaultBlockState(), distance);
    }

    static BlockState configureDecayableLeafState(BlockState st, int distance) {
        int clamped = Mth.clamp(distance, 1, 6);
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, clamped);
        }
        return nonWaterlogged(st);
    }

    static BlockState sweetBerryBush(RandomSource random) {
        BlockState st = Blocks.SWEET_BERRY_BUSH.defaultBlockState();
        if (st.hasProperty(SweetBerryBushBlock.AGE)) {
            st = st.setValue(SweetBerryBushBlock.AGE, 2 + random.nextInt(2));
        }
        return st;
    }

    static BlockState snowDustLayer() {
        BlockState st = Blocks.SNOW.defaultBlockState();
        return st.hasProperty(SnowLayerBlock.LAYERS) ? st.setValue(SnowLayerBlock.LAYERS, 1) : st;
    }

    static boolean isWithinWriteWindow(ChunkPos centerChunk, int x, int z) {
        return Math.abs((x >> 4) - centerChunk.x) <= 1 && Math.abs((z >> 4) - centerChunk.z) <= 1;
    }

    static boolean isProtectedBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.BEDROCK)
                || state.is(Blocks.SPAWNER)
                || state.is(Blocks.CHEST)
                || state.is(Blocks.TRAPPED_CHEST)
                || state.is(Blocks.BARREL)
                || state.getBlock() instanceof BaseEntityBlock) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return p.contains("spawner") || p.contains("chest") || p.contains("barrel");
    }

    static boolean safeHasTag(BlockState state, TagKey<Block> tag) {
        try {
            return state.is(tag);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean safeCanSurvive(BlockState state, WorldGenLevel level, BlockPos pos) {
        try {
            return state.canSurvive(level, pos);
        } catch (Throwable ignored) {
            BlockState below = level.getBlockState(pos.below());
            return !EntropicaFloraGroundHelper.isIceOrSnowLayer(below) && isAlpineSoilSubstrate(below);
        }
    }

    static boolean isNaturalMiragePeakGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.STONE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSSY_COBBLESTONE)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.SNOW_BLOCK)
                || safeHasTag(state, BlockTags.DIRT)
                || safeHasTag(state, BlockTags.BASE_STONE_OVERWORLD)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "vitreous_stone".equals(p)
                || "mirage_strata_stone".equals(p)
                || "coarse_gravel".equals(p);
    }

    static boolean isAlpineSoilSubstrate(BlockState state) {
        if (state == null || state.isAir() || EntropicaFloraGroundHelper.isIceOrSnowLayer(state)) {
            return false;
        }
        return state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || safeHasTag(state, BlockTags.DIRT);
    }

    static boolean isReplaceableAirOrCover(BlockState state) {
        if (state == null
                || state.isAir()
                || state.is(Blocks.SNOW)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || safeHasTag(state, BlockTags.REPLACEABLE)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "shimmering_mirage_blossom".equals(p)
                || "shimmerpetal".equals(p)
                || "silver_wintergreen".equals(p)
                || "silver_needle_carpet".equals(p);
    }

    static boolean isCanopyOrCoverPassThrough(BlockState state) {
        if (isReplaceableAirOrCover(state)
                || state.getBlock() instanceof LeavesBlock
                || safeHasTag(state, BlockTags.LEAVES)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "silver_pine_leaves".equals(p);
    }

    static boolean isLogBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.SPRUCE_LOG) || state.is(Blocks.SPRUCE_WOOD) || safeHasTag(state, BlockTags.LOGS)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "silver_pine_log".equals(p) || "silver_pine_wood".equals(p);
    }

    static boolean isConiferLeafBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.getBlock() instanceof LeavesBlock || safeHasTag(state, BlockTags.LEAVES)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "silver_pine_leaves".equals(p);
    }

    static int findGroundYNear(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int hintY, int z, int upSearch, int downSearch
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z)) {
            return Integer.MIN_VALUE;
        }
        int maxY = Math.min(level.getMaxY() - 3, hintY + upSearch);
        int minY = Math.max(level.getMinY() + 1, hintY - downSearch);
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            BlockState below = level.getBlockState(cursor);
            if (!below.getFluidState().isEmpty() || isProtectedBlock(below)) {
                return Integer.MIN_VALUE;
            }
            if (isCanopyOrCoverPassThrough(below)) {
                continue;
            }
            if (isNaturalMiragePeakGround(below)) {
                if (y - 1 > level.getMinY()) {
                    cursor.set(x, y - 1, z);
                    if (isProtectedBlock(level.getBlockState(cursor))) {
                        return Integer.MIN_VALUE;
                    }
                }
                cursor.set(x, y + 1, z);
                BlockState above = level.getBlockState(cursor);
                if (above.getFluidState().isEmpty() && isCanopyOrCoverPassThrough(above)) {
                    return y;
                }
            }
            return Integer.MIN_VALUE;
        }
        return Integer.MIN_VALUE;
    }

    static void safeSetBlock(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState state
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() || y >= level.getMaxY()) {
            return;
        }
        cursor.set(x, y, z);
        BlockState cur = level.getBlockState(cursor);
        if (isProtectedBlock(cur)) {
            return;
        }
        level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    static boolean safeSetAirOrCover(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState state
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() || y >= level.getMaxY()) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState cur = level.getBlockState(cursor);
        if (cur.getFluidState().isEmpty() && isReplaceableAirOrCover(cur)) {
            level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        return false;
    }

    static void fillNaturalFoundationDown(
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

    private static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    static boolean tryPlaceNeedleCarpet(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState carpetState
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceNeedleCarpetDirect(level, centerChunk, cursor, x, y, z, carpetState);
    }

    static boolean tryPlaceNeedleCarpetDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState carpetState
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState cur = level.getBlockState(cursor);
        if (!cur.getFluidState().isEmpty() || !isReplaceableAirOrCover(cur)) {
            return false;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (below.isAir()
                || !below.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || below.getBlock() instanceof SlabBlock
                || below.getBlock() instanceof IronBarsBlock) {
            return false;
        }
        if (!isAlpineSoilSubstrate(below) && !isNaturalMiragePeakGround(below)) {
            return false;
        }
        BlockPos pos = new BlockPos(x, y, z);
        if (safeCanSurvive(carpetState, level, pos)) {
            level.setBlock(pos, carpetState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        return false;
    }

    static boolean tryPlaceAlpineFlora(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor, RandomSource random,
            int x, int y, int z, BlockState floraState, boolean allowSoilPocket
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceAlpineFloraDirect(level, centerChunk, cursor, random, x, y, z, floraState, allowSoilPocket);
    }

    static boolean tryPlaceAlpineFloraDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor, RandomSource random,
            int x, int y, int z, BlockState floraState, boolean allowSoilPocket
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState cur = level.getBlockState(cursor);
        if (!cur.getFluidState().isEmpty() || !isReplaceableAirOrCover(cur)) {
            return false;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isNaturalMiragePeakGround(below)
                || !below.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || below.getBlock() instanceof SlabBlock) {
            return false;
        }

        BlockPos targetPos = new BlockPos(x, y, z);
        if (isAlpineSoilSubstrate(below) && safeCanSurvive(floraState, level, targetPos)) {
            level.setBlock(targetPos, floraState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        if (allowSoilPocket) {
            BlockState soil = random.nextFloat() < 0.65F
                    ? Blocks.PODZOL.defaultBlockState()
                    : Blocks.COARSE_DIRT.defaultBlockState();
            fillNaturalFoundationDown(level, centerChunk, cursor, x, y - 1, z, Blocks.STONE.defaultBlockState(), soil, 3);
            if (safeCanSurvive(floraState, level, targetPos)) {
                level.setBlock(targetPos, floraState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                return true;
            }
        }
        return false;
    }

    /**
     * Dusts exposed full-block high-crag stone or snow surfaces with a 1-layer {@code Snow} sheet
     * strictly when {@code y >= 162}, never placing snow on glass, slabs, liquids, or lower cols.
     */
    static void tryDustHighCragSnow(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
    ) {
        if (y < HIGH_CRAG_SNOW_MIN_Y
                || !isWithinWriteWindow(centerChunk, x, z)
                || y <= level.getMinY() + 1
                || y >= level.getMaxY() - 1) {
            return;
        }
        cursor.set(x, y, z);
        if (!level.getBlockState(cursor).isAir()) {
            return;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isNaturalMiragePeakGround(below)
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || below.getBlock() instanceof SlabBlock) {
            return;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockState snow = snowDustLayer();
        if (safeCanSurvive(snow, level, pos)) {
            level.setBlock(pos, snow, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    /**
     * Computes exact 6-neighbor BFS {@link LeavesBlock#DISTANCE} ({@code 1..6}) with
     * {@link LeavesBlock#PERSISTENT} = {@code false} from placed conifer logs so leaves never
     * decay spontaneously during worldgen yet decay cleanly if the trunk is felled.
     */
    static void refreshDecayableLeafDistances(
            WorldGenLevel level, ChunkPos centerChunk,
            List<BlockPos> placedLogs, List<BlockPos> placedLeaves
    ) {
        if (placedLeaves.isEmpty()) {
            return;
        }
        Set<BlockPos> leafSet = new HashSet<>(placedLeaves);
        Map<BlockPos, Integer> distMap = new HashMap<>();
        Queue<BlockPos> queue = new ArrayDeque<>();

        for (BlockPos logPos : placedLogs) {
            if (isWithinWriteWindow(centerChunk, logPos.getX(), logPos.getZ())
                    && isLogBlock(level.getBlockState(logPos))) {
                distMap.put(logPos, 0);
                queue.add(logPos);
            }
        }

        while (!queue.isEmpty()) {
            BlockPos current = queue.poll();
            int curDist = distMap.getOrDefault(current, 7);
            if (curDist >= 6) {
                continue;
            }
            for (Direction dir : Direction.values()) {
                BlockPos next = current.relative(dir);
                if (!leafSet.contains(next)) {
                    continue;
                }
                int nextDist = curDist + 1;
                if (nextDist < distMap.getOrDefault(next, 7)) {
                    distMap.put(next, nextDist);
                    queue.add(next);
                }
            }
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (BlockPos leafPos : placedLeaves) {
            if (!isWithinWriteWindow(centerChunk, leafPos.getX(), leafPos.getZ())) {
                continue;
            }
            BlockState cur = level.getBlockState(leafPos);
            if (!isConiferLeafBlock(cur)) {
                continue;
            }
            Integer d = distMap.get(leafPos);
            if (d == null || d > 6) {
                safeSetBlock(level, centerChunk, cursor,
                        leafPos.getX(), leafPos.getY(), leafPos.getZ(), Blocks.AIR.defaultBlockState());
            } else {
                BlockState updated = configureDecayableLeafState(cur, d);
                if (updated != cur) {
                    level.setBlock(leafPos, updated, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
    }

    /**
     * Connects any {@link IronBarsBlock} ({@code entropica:mirage_glass_pane}) horizontal arms
     * to adjacent glass, panes, or sturdy ridge rock inside a placed feature bounding box.
     */
    static void connectGlassPanesInRegion(
            WorldGenLevel level, ChunkPos centerChunk,
            int minX, int minY, int minZ, int maxX, int maxY, int maxZ
    ) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int x = minX; x <= maxX; x++) {
                    if (!isWithinWriteWindow(centerChunk, x, z)) {
                        continue;
                    }
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    if (!(state.getBlock() instanceof IronBarsBlock)) {
                        continue;
                    }
                    boolean north = canPaneAttachTo(level, x, y, z - 1, Direction.SOUTH);
                    boolean south = canPaneAttachTo(level, x, y, z + 1, Direction.NORTH);
                    boolean west = canPaneAttachTo(level, x - 1, y, z, Direction.EAST);
                    boolean east = canPaneAttachTo(level, x + 1, y, z, Direction.WEST);
                    BlockState connected = state
                            .setValue(CrossCollisionBlock.NORTH, north)
                            .setValue(CrossCollisionBlock.SOUTH, south)
                            .setValue(CrossCollisionBlock.WEST, west)
                            .setValue(CrossCollisionBlock.EAST, east);
                    if (connected != state) {
                        level.setBlock(cursor.immutable(), connected, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
            }
        }
    }

    private static boolean canPaneAttachTo(WorldGenLevel level, int nx, int ny, int nz, Direction faceTowardPane) {
        BlockPos nPos = new BlockPos(nx, ny, nz);
        BlockState neighbor = level.getBlockState(nPos);
        if (neighbor.isAir()) {
            return false;
        }
        if (neighbor.getBlock() instanceof IronBarsBlock) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(neighbor.getBlock()).getPath();
        if (p.contains("glass")) {
            return true;
        }
        try {
            return neighbor.isFaceSturdy(level, nPos, faceTowardPane);
        } catch (Throwable ignored) {
            return isNaturalMiragePeakGround(neighbor);
        }
    }
}
