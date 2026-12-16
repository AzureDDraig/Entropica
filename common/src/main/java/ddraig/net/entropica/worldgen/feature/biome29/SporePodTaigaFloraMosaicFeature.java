package ddraig.net.entropica.worldgen.feature.biome29;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.EntropicaFloraGroundHelper;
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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #29 Natural Feature #12: Spore-Pod Taiga Flora Mosaic ({@code spore_wood_alpine_flora_mosaic}).
 * Forest-floor patch ({@code 5x5} radius) placing {@code Yellow Spore Pod}, {@code Spore-Burst Puffball},
 * {@code Silver Wintergreen}, {@code Fern}, {@code Brown Mushroom}, {@code Frozen Spore Moss Carpet}
 * (strictly never on bare ice), and {@code Silver Needle Carpet}, plus shared package-private block
 * resolvers and natural foundation guards for Biome #29 ({@code 3.29 Spore-Wood Alpine}).
 */
public class SporePodTaigaFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    static final ResourceLocation MYCELIAL_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_taiga_loam");
    static final ResourceLocation FROZEN_SPORE_MOSS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frozen_spore_moss");
    static final ResourceLocation FROZEN_SPORE_MOSS_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frozen_spore_moss_carpet");
    static final ResourceLocation SPORE_GLAZED_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_glazed_ice");
    static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    static final ResourceLocation SILVER_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_wood");
    static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_leaves");
    static final ResourceLocation SILVER_PINE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_fence");
    static final ResourceLocation SPORE_WOOD_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_log");
    static final ResourceLocation SPORE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood");
    static final ResourceLocation FROZEN_SPORE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frozen_spore_leaves");
    static final ResourceLocation GLAZE_CAP_MUSHROOM_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "glaze_cap_mushroom_block");
    static final ResourceLocation GOLDEN_SPORE_POLYPORE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_spore_polypore");
    static final ResourceLocation GOLDEN_SPORE_POLYPORE_SLAB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_spore_polypore_slab");
    static final ResourceLocation YELLOW_SPORE_POD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "yellow_spore_pod");
    static final ResourceLocation GOLDEN_PINE_BEARD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_pine_beard");
    static final ResourceLocation SPORE_WARDEN_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_warden_lantern");
    static final ResourceLocation SILVER_NEEDLE_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_needle_carpet");
    static final ResourceLocation SILVER_WINTERGREEN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_wintergreen");
    static final ResourceLocation SPORE_BURST_PUFFBALL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_burst_puffball");
    static final ResourceLocation SPORE_BEARING_PITCHER_PLUMP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_bearing_pitcher_plump");
    static final ResourceLocation SPORE_FUNGAL_SHELF_CAP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_fungal_shelf_cap");

    public SporePodTaigaFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 6, 12);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }

        BlockState sporeBurstPuffball = sporeBurstPuffball();
        BlockState silverWintergreen = silverWintergreen();
        BlockState fern = Blocks.FERN.defaultBlockState();
        BlockState brownMushroom = Blocks.BROWN_MUSHROOM.defaultBlockState();
        BlockState sporeMossCarpet = frozenSporeMossCarpet();
        BlockState silverNeedleCarpet = silverNeedleCarpet();

        int attempts = 6 + random.nextInt(3);
        int placed = 0;

        for (int i = 0; i < attempts; i++) {
            int dx = random.nextInt(11) - 5;
            int dz = random.nextInt(11) - 5;
            if (dx * dx + dz * dz > 25) {
                continue;
            }
            int x = ox + dx;
            int z = oz + dz;
            int gy = findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 4, 5);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            cursor.set(x, gy, z);
            BlockState ground = level.getBlockState(cursor);
            if (EntropicaFloraGroundHelper.isIceOrSnowLayer(ground)) {
                continue;
            }

            int plantY = gy + 1;
            float roll = random.nextFloat();
            boolean ok;
            if (roll < 0.22F) {
                ok = tryPlaceSingleTaigaFloraDirect(level, centerChunk, cursor, random, x, plantY, z, yellowSporePod(random), true);
            } else if (roll < 0.34F) {
                ok = tryPlaceSingleTaigaFloraDirect(level, centerChunk, cursor, random, x, plantY, z, sporeBurstPuffball, true);
            } else if (roll < 0.49F) {
                ok = tryPlaceSingleTaigaFloraDirect(level, centerChunk, cursor, random, x, plantY, z, silverWintergreen, true);
            } else if (roll < 0.62F) {
                ok = tryPlaceSingleTaigaFloraDirect(level, centerChunk, cursor, random, x, plantY, z, fern, true);
            } else if (roll < 0.72F) {
                ok = tryPlaceSingleTaigaFloraDirect(level, centerChunk, cursor, random, x, plantY, z, brownMushroom, true);
            } else if (roll < 0.86F) {
                ok = tryPlaceCarpetNoIceDirect(level, centerChunk, cursor, x, plantY, z, sporeMossCarpet);
            } else {
                ok = tryPlaceCarpetNoIceDirect(level, centerChunk, cursor, x, plantY, z, silverNeedleCarpet);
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

    static BlockState nonWaterlogged(BlockState state) {
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return state;
    }

    static BlockState mycelialTaigaLoam() {
        return resolveBlock(MYCELIAL_TAIGA_LOAM_ID, Blocks.PODZOL).defaultBlockState();
    }

    static BlockState frozenSporeMoss() {
        return resolveBlock(FROZEN_SPORE_MOSS_ID, Blocks.MOSS_BLOCK).defaultBlockState();
    }

    static BlockState frozenSporeMossCarpet() {
        return nonWaterlogged(resolveBlock(FROZEN_SPORE_MOSS_CARPET_ID, Blocks.MOSS_CARPET).defaultBlockState());
    }

    static BlockState sporeGlazedIce() {
        return resolveBlock(SPORE_GLAZED_ICE_ID, Blocks.PACKED_ICE).defaultBlockState();
    }

    static BlockState silverPineLog(Direction.Axis axis) {
        BlockState st = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState silverPineWood(Direction.Axis axis) {
        BlockState st = resolveBlock(SILVER_PINE_WOOD_ID, Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState silverPineLeavesPersistent() {
        BlockState st = resolveBlock(SILVER_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        return nonWaterlogged(st);
    }

    static BlockState silverPineFence() {
        return nonWaterlogged(resolveBlock(SILVER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE).defaultBlockState());
    }

    static BlockState sporeWoodLog(Direction.Axis axis) {
        BlockState st = resolveBlock(SPORE_WOOD_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState sporeWood(Direction.Axis axis) {
        BlockState st = resolveBlock(SPORE_WOOD_ID, Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState frozenSporeLeavesPersistent() {
        BlockState st = resolveBlock(FROZEN_SPORE_LEAVES_ID, Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        return nonWaterlogged(st);
    }

    static BlockState glazeCapMushroomBlock() {
        return nonWaterlogged(resolveBlock(GLAZE_CAP_MUSHROOM_BLOCK_ID, Blocks.BROWN_MUSHROOM_BLOCK).defaultBlockState());
    }

    static BlockState goldenSporePolypore() {
        return nonWaterlogged(resolveBlock(GOLDEN_SPORE_POLYPORE_ID, Blocks.BROWN_MUSHROOM_BLOCK).defaultBlockState());
    }

    static BlockState goldenSporePolyporeSlab(SlabType type) {
        Block fallbackSlab = resolveBlock(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_wood_slab"), Blocks.SPRUCE_SLAB);
        BlockState st = resolveBlock(GOLDEN_SPORE_POLYPORE_SLAB_ID, fallbackSlab).defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, type);
        }
        return nonWaterlogged(st);
    }

    static BlockState yellowSporePod(RandomSource random) {
        BlockState st = nonWaterlogged(resolveBlock(YELLOW_SPORE_POD_ID, Blocks.BROWN_MUSHROOM).defaultBlockState());
        for (String propName : new String[]{"pods", "clusters", "count", "stage"}) {
            Property<?> prop = st.getBlock().getStateDefinition().getProperty(propName);
            if (prop instanceof IntegerProperty ip) {
                List<Integer> vals = new ArrayList<>(ip.getPossibleValues());
                if (!vals.isEmpty()) {
                    st = st.setValue(ip, vals.get(random.nextInt(vals.size())));
                }
                break;
            }
        }
        return st;
    }

    static Block goldenPineBeardBlock() {
        return resolveBlock(GOLDEN_PINE_BEARD_ID, Blocks.HANGING_ROOTS);
    }

    static BlockState sporeWardenLanternHanging() {
        BlockState st = resolveBlock(SPORE_WARDEN_LANTERN_ID, Blocks.LANTERN).defaultBlockState();
        if (st.hasProperty(LanternBlock.HANGING)) {
            st = st.setValue(LanternBlock.HANGING, true);
        } else {
            Property<?> p = st.getBlock().getStateDefinition().getProperty("hanging");
            if (p instanceof BooleanProperty bp) {
                st = st.setValue(bp, true);
            }
        }
        return nonWaterlogged(st);
    }

    static BlockState silverNeedleCarpet() {
        return nonWaterlogged(resolveBlock(SILVER_NEEDLE_CARPET_ID, Blocks.MOSS_CARPET).defaultBlockState());
    }

    static BlockState silverWintergreen() {
        BlockState st = resolveBlock(SILVER_WINTERGREEN_ID, Blocks.FERN).defaultBlockState();
        Property<?> berried = st.getBlock().getStateDefinition().getProperty("berried");
        if (berried instanceof BooleanProperty bp) {
            st = st.setValue(bp, true);
        }
        return nonWaterlogged(st);
    }

    static BlockState sporeBurstPuffball() {
        return nonWaterlogged(resolveBlock(SPORE_BURST_PUFFBALL_ID, Blocks.BROWN_MUSHROOM).defaultBlockState());
    }

    static BlockState sporeBearingPitcherUp() {
        BlockState st = resolveBlock(SPORE_BEARING_PITCHER_PLUMP_ID, Blocks.RED_MUSHROOM).defaultBlockState();
        if (st.hasProperty(BlockStateProperties.FACING)
                && BlockStateProperties.FACING.getPossibleValues().contains(Direction.UP)) {
            st = st.setValue(BlockStateProperties.FACING, Direction.UP);
        }
        return nonWaterlogged(st);
    }

    static BlockState sporeFungalShelfFacing(Direction outwardHoriz) {
        BlockState st = resolveBlock(SPORE_FUNGAL_SHELF_CAP_ID, Blocks.BROWN_MUSHROOM).defaultBlockState();
        if (st.hasProperty(HorizontalDirectionalBlock.FACING)) {
            st = st.setValue(HorizontalDirectionalBlock.FACING, outwardHoriz);
        } else if (st.hasProperty(BlockStateProperties.FACING)
                && BlockStateProperties.FACING.getPossibleValues().contains(outwardHoriz)) {
            st = st.setValue(BlockStateProperties.FACING, outwardHoriz);
        }
        return nonWaterlogged(st);
    }

    static BlockState snowDustLayer() {
        BlockState st = Blocks.SNOW.defaultBlockState();
        return st.hasProperty(SnowLayerBlock.LAYERS) ? st.setValue(SnowLayerBlock.LAYERS, 1) : st;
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

    static boolean isNaturalAlpineGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.STONE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.MOSSY_COBBLESTONE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || safeHasTag(state, BlockTags.DIRT)
                || safeHasTag(state, BlockTags.BASE_STONE_OVERWORLD)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "mycelial_taiga_loam".equals(p)
                || "frozen_spore_moss".equals(p)
                || "spore_glazed_ice".equals(p)
                || "coarse_gravel".equals(p);
    }

    static boolean isSoilOrMossSubstrate(BlockState state) {
        if (state == null || state.isAir() || EntropicaFloraGroundHelper.isIceOrSnowLayer(state)) {
            return false;
        }
        if (state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.SNOW_BLOCK)
                || safeHasTag(state, BlockTags.DIRT)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "mycelial_taiga_loam".equals(p) || "frozen_spore_moss".equals(p);
    }

    static boolean isReplaceableAirOrCover(BlockState state) {
        if (state == null
                || state.isAir()
                || state.is(Blocks.SNOW)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.BROWN_MUSHROOM)
                || safeHasTag(state, BlockTags.REPLACEABLE)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "frozen_spore_moss_carpet".equals(p)
                || "silver_needle_carpet".equals(p)
                || "yellow_spore_pod".equals(p)
                || "golden_pine_beard".equals(p)
                || "spore_burst_puffball".equals(p)
                || "silver_wintergreen".equals(p);
    }

    static boolean isCanopyOrFoliagePassThrough(BlockState state) {
        if (isReplaceableAirOrCover(state) || state.getBlock() instanceof LeavesBlock || safeHasTag(state, BlockTags.LEAVES)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "silver_pine_leaves".equals(p)
                || "frozen_spore_leaves".equals(p)
                || "glaze_cap_mushroom_block".equals(p);
    }

    static boolean safeHasTag(BlockState state, TagKey<Block> tag) {
        try {
            return state.is(tag);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    static boolean safeCanSurvive(BlockState blockState, WorldGenLevel level, BlockPos pos) {
        try {
            return blockState.canSurvive(level, pos);
        } catch (IllegalStateException ignored) {
            BlockState below = level.getBlockState(pos.below());
            return !EntropicaFloraGroundHelper.isIceOrSnowLayer(below) && isSoilOrMossSubstrate(below);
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
            if (isCanopyOrFoliagePassThrough(below)) {
                continue;
            }
            if (isNaturalAlpineGround(below)) {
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

    static boolean tryPlaceCarpetNoIce(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState carpetState
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceCarpetNoIceDirect(level, centerChunk, cursor, x, y, z, carpetState);
    }

    static boolean tryPlaceCarpetNoIceDirect(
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
        if (below.isAir() || !below.getFluidState().isEmpty() || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)) {
            return false;
        }
        BlockPos targetPos = new BlockPos(x, y, z);
        if (safeCanSurvive(carpetState, level, targetPos)) {
            level.setBlock(targetPos, carpetState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        return false;
    }

    static boolean tryPlaceSingleTaigaFlora(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor, RandomSource random,
            int x, int y, int z, BlockState flora, boolean allowSoilPocket
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceSingleTaigaFloraDirect(level, centerChunk, cursor, random, x, y, z, flora, allowSoilPocket);
    }

    static boolean tryPlaceSingleTaigaFloraDirect(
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
        if (!isNaturalAlpineGround(below) || !below.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)) {
            return false;
        }

        BlockPos targetPos = new BlockPos(x, y, z);
        if (safeCanSurvive(flora, level, targetPos)) {
            level.setBlock(targetPos, flora, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        if (allowSoilPocket) {
            BlockState soil = random.nextFloat() < 0.50F
                    ? mycelialTaigaLoam()
                    : (random.nextBoolean() ? frozenSporeMoss() : Blocks.PODZOL.defaultBlockState());
            fillNaturalFoundationDown(level, centerChunk, cursor, x, y - 1, z, Blocks.STONE.defaultBlockState(), soil, 3);
            if (safeCanSurvive(flora, level, targetPos)) {
                level.setBlock(targetPos, flora, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                return true;
            }
        }
        return false;
    }

    /**
     * Places a {@code 1..3} block hanging {@code entropica:golden_pine_beard} strand top-down beneath
     * a canopy leaf or mushroom-cap support block, leaving at least 1 block of air clearance above the
     * ground so strands drape naturally in midair.
     */
    static int placeHangingPineBeardStrand(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int startY, int z, int requestedLen
    ) {
        if (!sparseGarnishPass(x, startY, z)) {
            return 0;
        }
        if (!isWithinWriteWindow(centerChunk, x, z) || requestedLen <= 0) {
            return 0;
        }
        cursor.set(x, startY + 1, z);
        if (level.getBlockState(cursor).isAir()) {
            return 0;
        }

        int clearLen = 0;
        for (int d = 0; d < requestedLen; d++) {
            int y = startY - d;
            if (y <= level.getMinY() + 2) {
                break;
            }
            cursor.set(x, y, z);
            if (!level.getBlockState(cursor).isAir()) {
                break;
            }
            cursor.set(x, y - 1, z);
            if (!level.getBlockState(cursor).isAir()) {
                break;
            }
            clearLen++;
        }
        if (clearLen <= 0) {
            return 0;
        }

        Block beardBlock = goldenPineBeardBlock();
        BlockState baseState = nonWaterlogged(beardBlock.defaultBlockState());
        Property<?> tipProp = beardBlock.getStateDefinition().getProperty("tip");
        BooleanProperty boolTip = (tipProp instanceof BooleanProperty bp) ? bp : null;

        int placed = 0;
        for (int d = 0; d < clearLen; d++) {
            int y = startY - d;
            BlockPos pos = new BlockPos(x, y, z);
            BlockState segState = baseState;
            if (boolTip != null) {
                segState = segState.setValue(boolTip, d == clearLen - 1);
            }
            if (beardBlock instanceof VineBlock && segState.hasProperty(VineBlock.UP)) {
                segState = segState.setValue(VineBlock.UP, d == 0);
            }
            if (!safeCanSurvive(segState, level, pos)) {
                if (placed > 0 && boolTip != null) {
                    BlockPos prevPos = new BlockPos(x, y + 1, z);
                    BlockState prevState = level.getBlockState(prevPos);
                    if (prevState.is(beardBlock) && prevState.hasProperty(boolTip)) {
                        level.setBlock(prevPos, prevState.setValue(boolTip, true), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
                break;
            }
            level.setBlock(pos, segState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            placed++;
        }
        return placed;
    }

    static void tryDustWithSnow(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return;
        }
        cursor.set(x, y, z);
        if (!level.getBlockState(cursor).isAir()) {
            return;
        }
        BlockState snow = snowDustLayer();
        BlockPos pos = new BlockPos(x, y, z);
        if (safeCanSurvive(snow, level, pos)) {
            level.setBlock(pos, snow, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
