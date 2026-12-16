package ddraig.net.entropica.worldgen.feature.biome28;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #28 Natural Feature #12: Storm Ridge Flora Mosaic ({@code storm_swept_ridges_flora_mosaic}).
 * Wind-hardy alpine cushion patch mixing {@code Fulgurite Bramble}, {@code Cryo-Static Shrub},
 * {@code Gale-Bloom Dandelion}, {@code Gale Thistle}, {@code Zephyr-Glass Grass},
 * {@code Static Spear-Grass}, {@code Shielding Bramble}, and both {@code 1-tall} and {@code 2-tall}
 * {@code Aegis Rose} ({@code LOWER} + {@code UPPER} halves), plus shared package-private natural
 * ridge block resolvers and foundation guards for Biome #28 ({@code 3.28 Storm-Swept Ridges}).
 */
public class StormRidgeFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    static final ResourceLocation WIND_SHEARED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_sheared_fulgurite");
    static final ResourceLocation CHARGED_FULGURITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "charged_fulgurite");
    static final ResourceLocation FULGURITE_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_block");
    static final ResourceLocation FULGURITE_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_ice");
    static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");
    static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_leaves");
    static final ResourceLocation FULGURITE_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_pine_log");
    static final ResourceLocation STORM_RIDGE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_ridge_lantern");

    static final ResourceLocation FULGURITE_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_bramble");
    static final ResourceLocation CRYO_STATIC_SHRUB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cryo_static_shrub");
    static final ResourceLocation GALE_BLOOM_DANDELION_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "gale_bloom_dandelion");
    static final ResourceLocation GALE_THISTLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "gale_thistle");
    static final ResourceLocation ZEPHYR_GLASS_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_glass_grass");
    static final ResourceLocation STATIC_SPEAR_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "static_spear_grass");
    static final ResourceLocation SHIELDING_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shielding_bramble");
    static final ResourceLocation AEGIS_ROSE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_rose");
    static final ResourceLocation TALL_AEGIS_ROSE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tall_aegis_rose");

    public StormRidgeFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 6, 8);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }

        BlockState fulguriteBramble = fulguriteBramble();
        BlockState cryoStaticShrub = cryoStaticShrub();
        BlockState galeBloomDandelion = galeBloomDandelion();
        BlockState galeThistle = galeThistle();
        BlockState zephyrGlassGrass = zephyrGlassGrass();
        BlockState staticSpearGrass = staticSpearGrass();
        BlockState shieldingBramble = shieldingBramble();
        BlockState aegisRose = aegisRose();
        Block tallAegisRose = tallAegisRoseBlock();

        int attempts = 5 + random.nextInt(3);
        int placed = 0;

        for (int i = 0; i < attempts; i++) {
            int dx = random.nextInt(11) - 5;
            int dz = random.nextInt(11) - 5;
            if (dx * dx + dz * dz > 29) {
                continue;
            }
            int x = ox + dx;
            int z = oz + dz;
            int gy = findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 4, 5);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }
            int plantY = gy + 1;

            float roll = random.nextFloat();
            boolean ok;
            if (roll < 0.13F) {
                ok = tryPlaceSingleRidgeFloraDirect(level, centerChunk, cursor, random, x, plantY, z, fulguriteBramble, true);
            } else if (roll < 0.25F) {
                ok = tryPlaceSingleRidgeFloraDirect(level, centerChunk, cursor, random, x, plantY, z, cryoStaticShrub, true);
            } else if (roll < 0.37F) {
                ok = tryPlaceSingleRidgeFloraDirect(level, centerChunk, cursor, random, x, plantY, z, galeBloomDandelion, true);
            } else if (roll < 0.49F) {
                ok = tryPlaceSingleRidgeFloraDirect(level, centerChunk, cursor, random, x, plantY, z, galeThistle, true);
            } else if (roll < 0.62F) {
                ok = tryPlaceSingleRidgeFloraDirect(level, centerChunk, cursor, random, x, plantY, z, zephyrGlassGrass, true);
            } else if (roll < 0.74F) {
                ok = tryPlaceSingleRidgeFloraDirect(level, centerChunk, cursor, random, x, plantY, z, staticSpearGrass, true);
            } else if (roll < 0.84F) {
                ok = tryPlaceSingleRidgeFloraDirect(level, centerChunk, cursor, random, x, plantY, z, shieldingBramble, true);
            } else if (roll < 0.93F) {
                ok = tryPlaceSingleRidgeFloraDirect(level, centerChunk, cursor, random, x, plantY, z, aegisRose, true);
            } else {
                ok = tryPlaceDoubleRidgeFloraDirect(level, centerChunk, cursor, random, x, plantY, z, tallAegisRose);
            }

            if (ok) {
                placed++;
            }
        }

        return placed >= 1;
    }

    static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    static BlockState aegisPlatedStone() {
        return resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.ANDESITE).defaultBlockState();
    }

    static BlockState windShearedFulgurite() {
        return resolveBlock(WIND_SHEARED_FULGURITE_ID, Blocks.TUFF).defaultBlockState();
    }

    static BlockState chargedFulgurite() {
        return resolveBlock(CHARGED_FULGURITE_ID, Blocks.RAW_COPPER_BLOCK).defaultBlockState();
    }

    static BlockState fulguriteBlock() {
        return resolveBlock(FULGURITE_BLOCK_ID, Blocks.TUFF).defaultBlockState();
    }

    static BlockState fulguriteIce() {
        return resolveBlock(FULGURITE_ICE_ID, Blocks.PACKED_ICE).defaultBlockState();
    }

    static BlockState zephyrIce() {
        return resolveBlock(ZEPHYR_ICE_ID, Blocks.BLUE_ICE).defaultBlockState();
    }

    static BlockState coarseGravel() {
        return resolveBlock(COARSE_GRAVEL_ID, Blocks.GRAVEL).defaultBlockState();
    }

    static BlockState silverPineLogVertical() {
        BlockState st = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y) : st;
    }

    static BlockState silverPineLogHorizontal(Direction.Axis axis) {
        Direction.Axis horiz = (axis == Direction.Axis.Z) ? Direction.Axis.Z : Direction.Axis.X;
        BlockState st = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, horiz) : st;
    }

    static BlockState fulguritePineLogHorizontal(Direction.Axis axis) {
        Direction.Axis horiz = (axis == Direction.Axis.Z) ? Direction.Axis.Z : Direction.Axis.X;
        BlockState st = resolveBlock(FULGURITE_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, horiz) : st;
    }

    static BlockState silverPineLeavesPersistent() {
        BlockState st = resolveBlock(SILVER_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    static BlockState stormRidgeLanternStanding() {
        BlockState st = resolveBlock(STORM_RIDGE_LANTERN_ID, Blocks.LANTERN).defaultBlockState();
        if (st.hasProperty(LanternBlock.HANGING)) {
            st = st.setValue(LanternBlock.HANGING, false);
        } else {
            Property<?> p = st.getBlock().getStateDefinition().getProperty("hanging");
            if (p instanceof BooleanProperty bp) {
                st = st.setValue(bp, false);
            }
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    static BlockState fulguriteBramble() {
        return resolveBlock(FULGURITE_BRAMBLE_ID, Blocks.DEAD_BUSH).defaultBlockState();
    }

    static BlockState cryoStaticShrub() {
        return resolveBlock(CRYO_STATIC_SHRUB_ID, Blocks.DEAD_BUSH).defaultBlockState();
    }

    static BlockState galeBloomDandelion() {
        return resolveBlock(GALE_BLOOM_DANDELION_ID, Blocks.DANDELION).defaultBlockState();
    }

    static BlockState galeThistle() {
        return resolveBlock(GALE_THISTLE_ID, Blocks.DEAD_BUSH).defaultBlockState();
    }

    static BlockState zephyrGlassGrass() {
        return resolveBlock(ZEPHYR_GLASS_GRASS_ID, Blocks.SHORT_GRASS).defaultBlockState();
    }

    static BlockState staticSpearGrass() {
        return resolveBlock(STATIC_SPEAR_GRASS_ID, Blocks.FERN).defaultBlockState();
    }

    static BlockState shieldingBramble() {
        return resolveBlock(SHIELDING_BRAMBLE_ID, Blocks.DEAD_BUSH).defaultBlockState();
    }

    static BlockState aegisRose() {
        return resolveBlock(AEGIS_ROSE_ID, Blocks.CORNFLOWER).defaultBlockState();
    }

    static Block tallAegisRoseBlock() {
        return resolveBlock(TALL_AEGIS_ROSE_ID, Blocks.ROSE_BUSH);
    }

    static boolean isWithinWriteWindow(ChunkPos centerChunk, int x, int z) {
        return Math.abs((x >> 4) - centerChunk.x) <= 1 && Math.abs((z >> 4) - centerChunk.z) <= 1;
    }

    static boolean isProtectedStructureBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.SPAWNER) || state.is(Blocks.CHEST) || state.is(Blocks.BARREL) || state.is(Blocks.BEDROCK)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return p.contains("spawner")
                || p.contains("chest")
                || p.contains("barrel")
                || p.contains("lantern");
    }

    static boolean isNaturalRidgeGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.STONE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.RAW_COPPER_BLOCK)
                || state.is(Blocks.COPPER_ORE)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || safeHasTag(state, BlockTags.DIRT)
                || safeHasTag(state, BlockTags.BASE_STONE_OVERWORLD)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "aegis_plated_stone".equals(p)
                || "wind_sheared_fulgurite".equals(p)
                || "charged_fulgurite".equals(p)
                || "fulgurite_block".equals(p)
                || "fulgurite_ice".equals(p)
                || "zephyr_ice".equals(p)
                || "coarse_gravel".equals(p);
    }

    static boolean isReplaceableAirOrCover(BlockState state) {
        if (state == null
                || state.isAir()
                || state.is(Blocks.SNOW)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.FERN)
                || safeHasTag(state, BlockTags.REPLACEABLE)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "zephyr_glass_grass".equals(p)
                || "static_spear_grass".equals(p)
                || "silver_needle_carpet".equals(p);
    }

    private static boolean safeHasTag(BlockState state, TagKey<Block> tag) {
        try {
            return state.is(tag);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    private static boolean safeCanSurvive(BlockState flora, WorldGenLevel level, BlockPos pos) {
        try {
            return flora.canSurvive(level, pos);
        } catch (IllegalStateException ignored) {
            BlockState below = level.getBlockState(pos.below());
            return below.is(Blocks.COARSE_DIRT) || below.is(Blocks.PODZOL);
        }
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
            if (!below.getFluidState().isEmpty() || isProtectedStructureBlock(below)) {
                return Integer.MIN_VALUE;
            }
            if (isNaturalRidgeGround(below)) {
                if (y - 1 > level.getMinY()) {
                    cursor.set(x, y - 1, z);
                    if (isProtectedStructureBlock(level.getBlockState(cursor))) {
                        return Integer.MIN_VALUE;
                    }
                }
                cursor.set(x, y + 1, z);
                BlockState above = level.getBlockState(cursor);
                if (above.getFluidState().isEmpty() && isReplaceableAirOrCover(above)) {
                    return y;
                }
            }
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
        if (isProtectedStructureBlock(cur) || cur.is(Blocks.BEDROCK)) {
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

    static boolean tryPlaceSingleRidgeFlora(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor, RandomSource random,
            int x, int y, int z, BlockState flora, boolean allowSoilPocket
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceSingleRidgeFloraDirect(level, centerChunk, cursor, random, x, y, z, flora, allowSoilPocket);
    }

    static boolean tryPlaceSingleRidgeFloraDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor, RandomSource random,
            int x, int y, int z, BlockState flora, boolean allowSoilPocket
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
        if (!isNaturalRidgeGround(below) || !below.getFluidState().isEmpty()) {
            return false;
        }

        BlockPos targetPos = new BlockPos(x, y, z);
        if (safeCanSurvive(flora, level, targetPos)) {
            level.setBlock(targetPos, flora, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        if (allowSoilPocket) {
            BlockState soil = random.nextBoolean() ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.PODZOL.defaultBlockState();
            fillNaturalFoundationDown(level, centerChunk, cursor, x, y - 1, z, Blocks.STONE.defaultBlockState(), soil, 3);
            if (safeCanSurvive(flora, level, targetPos)) {
                level.setBlock(targetPos, flora, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                return true;
            }
        }
        return false;
    }

    static boolean tryPlaceDoubleRidgeFlora(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor, RandomSource random,
            int x, int y, int z, Block doublePlantBlock
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceDoubleRidgeFloraDirect(level, centerChunk, cursor, random, x, y, z, doublePlantBlock);
    }

    static boolean tryPlaceDoubleRidgeFloraDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor, RandomSource random,
            int x, int y, int z, Block doublePlantBlock
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState curLower = level.getBlockState(cursor);
        if (!curLower.getFluidState().isEmpty() || !isReplaceableAirOrCover(curLower)) {
            return false;
        }
        cursor.set(x, y + 1, z);
        BlockState curUpper = level.getBlockState(cursor);
        if (!curUpper.getFluidState().isEmpty() || !isReplaceableAirOrCover(curUpper)) {
            return false;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isNaturalRidgeGround(below) || !below.getFluidState().isEmpty()) {
            return false;
        }

        BlockState base = doublePlantBlock.defaultBlockState();
        if (!base.hasProperty(DoublePlantBlock.HALF)) {
            return tryPlaceSingleRidgeFloraDirect(level, centerChunk, cursor, random, x, y, z, base, true);
        }

        BlockState lower = base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState upper = base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
        BlockPos lowerPos = new BlockPos(x, y, z);
        BlockPos upperPos = new BlockPos(x, y + 1, z);

        if (!safeCanSurvive(lower, level, lowerPos)) {
            BlockState soil = random.nextBoolean() ? Blocks.PODZOL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
            fillNaturalFoundationDown(level, centerChunk, cursor, x, y - 1, z, Blocks.STONE.defaultBlockState(), soil, 3);
        }
        if (!safeCanSurvive(lower, level, lowerPos)) {
            return false;
        }

        level.setBlock(lowerPos, lower, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        level.setBlock(upperPos, upper, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        return true;
    }
}
