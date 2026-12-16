package ddraig.net.entropica.worldgen.feature.biome31;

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
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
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
 * Biome #31 Natural Feature #12: Taiga-Margin Pine &amp; Berry Mosaic
 * ({@code amber_pine_vale_taiga_margin_mosaic}).
 *
 * <p>Boreal border patch of {@link Blocks#PODZOL}, {@link Blocks#COARSE_DIRT}, {@link Blocks#FERN},
 * {@code entropica:silver_wintergreen}, {@link Blocks#SWEET_BERRY_BUSH},
 * {@code entropica:amber_pine_sapling}, and {@code entropica:silver_pine_sapling}, plus shared
 * bootstrap-safe pure-cube natural block resolvers and foundation helpers for {@code 3.31 Amber Pine-Vale}
 * (strictly {@code 0} stairs, {@code 0} slabs, and {@code 0} bricks across all 12 natural features).</p>
 */
public class TaigaMarginPineBerryMosaicFeature extends Feature<NoneFeatureConfiguration> {

    static final ResourceLocation RESINOUS_PINE_DUFF_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "resinous_pine_duff");
    static final ResourceLocation SEEPING_PINE_PITCH_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "seeping_pine_pitch");
    static final ResourceLocation AMBER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "amber_pine_log");
    static final ResourceLocation AMBER_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "amber_pine_wood");
    static final ResourceLocation AMBER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "amber_pine_leaves");
    static final ResourceLocation AMBER_PINE_FENCE_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "amber_pine_fence");
    static final ResourceLocation AMBER_PINE_SAPLING_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "amber_pine_sapling");

    static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_pine_log");
    static final ResourceLocation SILVER_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_pine_wood");
    static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_pine_leaves");
    static final ResourceLocation SILVER_PINE_SAPLING_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_pine_sapling");
    static final ResourceLocation SILVER_NEEDLE_CARPET_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_needle_carpet");
    static final ResourceLocation SILVER_WINTERGREEN_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "silver_wintergreen");

    static final ResourceLocation VITAE_SPRING_STONE_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "vitae_spring_stone");
    static final ResourceLocation AURORAL_LILY_PAD_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "auroral_lily_pad");
    static final ResourceLocation AMBER_SUNDEW_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "amber_sundew");
    static final ResourceLocation AMBER_NECTAR_BLOSSOM_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "amber_nectar_blossom");

    static final ResourceLocation AMBER_LOG_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "amber_log");
    static final ResourceLocation FROST_WILLOW_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "frost_willow_leaves");
    static final ResourceLocation FROST_WILLOW_VINES_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "frost_willow_vines");
    static final ResourceLocation AMBER_RESIN_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "amber_resin_block");
    static final ResourceLocation GOLDEN_LICHEN_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "golden_lichen");
    static final ResourceLocation AMBER_TORCH_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "amber_torch");

    public TaigaMarginPineBerryMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int radius = 4 + random.nextInt(3); // 4..6 boreal border patch radius
        if (!isWithinWriteWindow(centerChunk, ox - radius - 1, oz - radius - 1)
                || !isWithinWriteWindow(centerChunk, ox + radius + 1, oz + radius + 1)) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState fern = Blocks.FERN.defaultBlockState();
        BlockState wintergreenBerried = silverWintergreen(true);
        BlockState wintergreenLeafy = silverWintergreen(false);
        BlockState amberSapling = amberPineSapling();
        BlockState silverSapling = silverPineSapling();

        // Pass 1: Establish boreal border mosaic of Podzol & Coarse Dirt
        int soilCells = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distSq = dx * dx + dz * dz;
                double maxR2 = radius * radius;
                if (distSq > maxR2) {
                    continue;
                }
                double falloff = 1.0D - (distSq / (maxR2 + 0.5D));
                if (random.nextDouble() > falloff * 0.88D + 0.14D) {
                    continue;
                }

                int x = ox + dx;
                int z = oz + dz;
                int gy = findGroundYNear(level, centerChunk, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 4) {
                    continue;
                }

                cursor.set(x, gy, z);
                if (EntropicaFloraGroundHelper.isAnyIce(level.getBlockState(cursor))) {
                    continue;
                }

                BlockState soil = random.nextFloat() < 0.64F ? podzol : coarseDirt;
                fillNaturalFoundationDown(level, centerChunk, cursor, x, gy, z, stone, soil, 4);
                soilCells++;
            }
        }

        if (soilCells < 6) {
            return false;
        }

        // Pass 2: Scatter Fern, Silver Wintergreen, Sweet Berry Bushes, and Amber/Silver Pine Saplings
        int attempts = 4 + random.nextInt(3);
        int floraPlaced = 0;
        for (int i = 0; i < attempts; i++) {
            int dx = random.nextInt(radius * 2 + 1) - radius;
            int dz = random.nextInt(radius * 2 + 1) - radius;
            int distSq = dx * dx + dz * dz;
            if (distSq > radius * radius) {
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
            if (roll < 0.36F) {
                placed = tryPlaceValeFloraDirect(level, centerChunk, cursor, random, x, py, z, fern, true);
            } else if (roll < 0.72F) {
                BlockState wg = random.nextBoolean() ? wintergreenBerried : wintergreenLeafy;
                placed = tryPlaceValeFloraDirect(level, centerChunk, cursor, random, x, py, z, wg, true);
            } else if (roll < 0.80F) {
                placed = tryPlaceValeFloraDirect(level, centerChunk, cursor, random, x, py, z, sweetBerryBush(random), true);
            } else if (roll < 0.90F) {
                placed = tryPlaceValeFloraDirect(level, centerChunk, cursor, random, x, py, z, amberSapling, true);
            } else {
                placed = tryPlaceValeFloraDirect(level, centerChunk, cursor, random, x, py, z, silverSapling, true);
            }

            if (placed) {
                floraPlaced++;
            } else if (distSq >= (radius - 1) * (radius - 1) && random.nextFloat() < 0.35F) {
                tryDustSnowLayer(level, centerChunk, cursor, x, py, z);
            }
        }

        return soilCells >= 6;
    }

    // =========================================================================
    // Shared Biome #31 Pure-Cube Block Resolvers & Natural Worldgen Helpers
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

    static BlockState resinousPineDuff() {
        return resolveBlock(RESINOUS_PINE_DUFF_ID, Blocks.PODZOL).defaultBlockState();
    }

    static BlockState seepingPinePitch() {
        return nonWaterlogged(resolveBlock(SEEPING_PINE_PITCH_ID, Blocks.HONEY_BLOCK).defaultBlockState());
    }

    static BlockState amberResinBlock() {
        return nonWaterlogged(resolveBlock(AMBER_RESIN_BLOCK_ID, Blocks.HONEY_BLOCK).defaultBlockState());
    }

    static BlockState vitaeSpringStone() {
        return resolveBlock(VITAE_SPRING_STONE_ID, Blocks.CALCITE).defaultBlockState();
    }

    static BlockState amberPineLog(Direction.Axis axis) {
        BlockState st = resolveBlock(AMBER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState amberPineWood(Direction.Axis axis) {
        BlockState st = resolveBlock(AMBER_PINE_WOOD_ID, Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState amberPineLeavesDecayable(int distance) {
        return configureDecayableLeafState(
                resolveBlock(AMBER_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES).defaultBlockState(), distance);
    }

    static BlockState silverPineLog(Direction.Axis axis) {
        BlockState st = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState silverPineWood(Direction.Axis axis) {
        BlockState st = resolveBlock(SILVER_PINE_WOOD_ID, Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState silverPineLeavesDecayable(int distance) {
        return configureDecayableLeafState(
                resolveBlock(SILVER_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES).defaultBlockState(), distance);
    }

    static BlockState amberLog(Direction.Axis axis) {
        BlockState st = resolveBlock(AMBER_LOG_ID, Blocks.OAK_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState frostWillowLeavesDecayable(int distance) {
        return configureDecayableLeafState(
                resolveBlock(FROST_WILLOW_LEAVES_ID, Blocks.AZALEA_LEAVES).defaultBlockState(), distance);
    }

    static BlockState frostWillowLeavesPersistent() {
        BlockState st = resolveBlock(FROST_WILLOW_LEAVES_ID, Blocks.AZALEA_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return nonWaterlogged(st);
    }

    static Block frostWillowVinesBlock() {
        return resolveBlock(FROST_WILLOW_VINES_ID, Blocks.VINE);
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

    static BlockState amberPineSapling() {
        return nonWaterlogged(resolveBlock(AMBER_PINE_SAPLING_ID, Blocks.SPRUCE_SAPLING).defaultBlockState());
    }

    static BlockState silverPineSapling() {
        return nonWaterlogged(resolveBlock(SILVER_PINE_SAPLING_ID, Blocks.SPRUCE_SAPLING).defaultBlockState());
    }

    static BlockState silverNeedleCarpet() {
        return nonWaterlogged(resolveBlock(SILVER_NEEDLE_CARPET_ID, Blocks.MOSS_CARPET).defaultBlockState());
    }

    static BlockState silverWintergreen(boolean berried) {
        BlockState st = resolveBlock(SILVER_WINTERGREEN_ID, Blocks.FERN).defaultBlockState();
        Property<?> prop = st.getBlock().getStateDefinition().getProperty("berried");
        if (prop instanceof BooleanProperty bp) {
            st = st.setValue(bp, berried);
        }
        return nonWaterlogged(st);
    }

    static BlockState auroralLilyPad() {
        return nonWaterlogged(resolveBlock(AURORAL_LILY_PAD_ID, Blocks.LILY_PAD).defaultBlockState());
    }

    static BlockState amberSundew() {
        return nonWaterlogged(resolveBlock(AMBER_SUNDEW_ID, Blocks.DANDELION).defaultBlockState());
    }

    static BlockState amberNectarBlossom() {
        return nonWaterlogged(resolveBlock(AMBER_NECTAR_BLOSSOM_ID, Blocks.ORANGE_TULIP).defaultBlockState());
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

    static BlockState amberPineFencePost() {
        BlockState st = resolveBlock(AMBER_PINE_FENCE_ID, Blocks.SPRUCE_FENCE).defaultBlockState();
        for (BooleanProperty arm : new BooleanProperty[]{
                CrossCollisionBlock.NORTH, CrossCollisionBlock.EAST,
                CrossCollisionBlock.SOUTH, CrossCollisionBlock.WEST
        }) {
            if (st.hasProperty(arm)) {
                st = st.setValue(arm, false);
            }
        }
        return nonWaterlogged(st);
    }

    static BlockState amberTorch() {
        return nonWaterlogged(resolveBlock(AMBER_TORCH_ID, Blocks.TORCH).defaultBlockState());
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
                || state.getBlock() instanceof BaseEntityBlock
                || state.getBlock() instanceof SlabBlock
                || state.getBlock() instanceof StairBlock) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return p.contains("spawner")
                || p.contains("chest")
                || p.contains("barrel")
                || p.contains("planks")
                || p.contains("fence")
                || p.contains("glass")
                || p.contains("basin");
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
            if (state.canSurvive(level, pos)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        if (state.getBlock() instanceof net.minecraft.world.level.block.VegetationBlock) {
            BlockState below = level.getBlockState(pos.below());
            return !EntropicaFloraGroundHelper.isIceOrSnowLayer(below) && isValeSoilSubstrate(below);
        }
        return false;
    }

    static boolean isNaturalValeGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.STONE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MUD)
                || state.is(Blocks.MOSSY_COBBLESTONE)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.SNOW_BLOCK)
                || safeHasTag(state, BlockTags.DIRT)
                || safeHasTag(state, BlockTags.BASE_STONE_OVERWORLD)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "resinous_pine_duff".equals(p)
                || "seeping_pine_pitch".equals(p)
                || "vitae_spring_stone".equals(p)
                || "amber_resin_block".equals(p)
                || "coarse_gravel".equals(p);
    }

    static boolean isValeSoilSubstrate(BlockState state) {
        if (state == null || state.isAir() || EntropicaFloraGroundHelper.isIceOrSnowLayer(state)) {
            return false;
        }
        if (state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.MOSS_BLOCK)
                || safeHasTag(state, BlockTags.DIRT)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "resinous_pine_duff".equals(p);
    }

    static boolean isReplaceableAirOrCover(BlockState state) {
        if (state == null
                || state.isAir()
                || state.is(Blocks.SNOW)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.BROWN_MUSHROOM)
                || state.is(Blocks.RED_MUSHROOM)
                || state.is(Blocks.GLOW_LICHEN)
                || safeHasTag(state, BlockTags.REPLACEABLE)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "amber_sundew".equals(p)
                || "amber_nectar_blossom".equals(p)
                || "silver_wintergreen".equals(p)
                || "silver_needle_carpet".equals(p)
                || "golden_lichen".equals(p)
                || "amber_pine_sapling".equals(p)
                || "silver_pine_sapling".equals(p)
                || "frost_willow_vines".equals(p);
    }

    static boolean isCanopyOrCoverPassThrough(BlockState state) {
        if (isReplaceableAirOrCover(state)
                || state.getBlock() instanceof LeavesBlock
                || safeHasTag(state, BlockTags.LEAVES)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "amber_pine_leaves".equals(p)
                || "silver_pine_leaves".equals(p)
                || "frost_willow_leaves".equals(p);
    }

    static boolean isLogBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.SPRUCE_LOG)
                || state.is(Blocks.SPRUCE_WOOD)
                || state.is(Blocks.OAK_LOG)
                || safeHasTag(state, BlockTags.LOGS)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "amber_pine_log".equals(p)
                || "amber_pine_wood".equals(p)
                || "silver_pine_log".equals(p)
                || "silver_pine_wood".equals(p)
                || "amber_log".equals(p)
                || "amber_wood".equals(p);
    }

    static boolean isConiferLeafBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.getBlock() instanceof LeavesBlock || safeHasTag(state, BlockTags.LEAVES)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "amber_pine_leaves".equals(p)
                || "silver_pine_leaves".equals(p)
                || "frost_willow_leaves".equals(p);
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
            if (isNaturalValeGround(below)) {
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

    static void clearWarmSnowAt(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() || y >= level.getMaxY()) {
            return;
        }
        cursor.set(x, y, z);
        if (level.getBlockState(cursor).is(Blocks.SNOW)) {
            level.setBlock(cursor, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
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
                || below.getBlock() instanceof SlabBlock) {
            return false;
        }
        if (!isValeSoilSubstrate(below) && !isNaturalValeGround(below)) {
            return false;
        }
        BlockPos pos = new BlockPos(x, y, z);
        if (safeCanSurvive(carpetState, level, pos)) {
            level.setBlock(pos, carpetState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        return false;
    }

    static boolean tryPlaceValeFlora(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor, RandomSource random,
            int x, int y, int z, BlockState floraState, boolean allowSoilPocket
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceValeFloraDirect(level, centerChunk, cursor, random, x, y, z, floraState, allowSoilPocket);
    }

    static boolean tryPlaceValeFloraDirect(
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
        if (!isNaturalValeGround(below)
                || !below.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || below.getBlock() instanceof SlabBlock) {
            return false;
        }

        BlockPos targetPos = new BlockPos(x, y, z);
        if (isValeSoilSubstrate(below) && safeCanSurvive(floraState, level, targetPos)) {
            level.setBlock(targetPos, floraState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        if (allowSoilPocket) {
            BlockState soil = random.nextFloat() < 0.58F ? resinousPineDuff() : Blocks.PODZOL.defaultBlockState();
            fillNaturalFoundationDown(level, centerChunk, cursor, x, y - 1, z, Blocks.STONE.defaultBlockState(), soil, 3);
            if (safeCanSurvive(floraState, level, targetPos)) {
                level.setBlock(targetPos, floraState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                return true;
            }
            // Fallback to Podzol if custom duff tag is not yet loaded during headless bootstrap
            fillNaturalFoundationDown(
                    level, centerChunk, cursor, x, y - 1, z,
                    Blocks.STONE.defaultBlockState(), Blocks.PODZOL.defaultBlockState(), 3);
            if (safeCanSurvive(floraState, level, targetPos)) {
                level.setBlock(targetPos, floraState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                return true;
            }
        }
        return false;
    }

    static void tryDustSnowLayer(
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
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isNaturalValeGround(below)
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || below.getBlock() instanceof SlabBlock) {
            return;
        }
        String path = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        if ("vitae_spring_stone".equals(path) || "seeping_pine_pitch".equals(path) || "resinous_pine_duff".equals(path)) {
            return;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockState snow = snowDustLayer();
        if (safeCanSurvive(snow, level, pos)) {
            level.setBlock(pos, snow, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    static boolean tryAttachGoldenLichen(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, Direction attachFace
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        int sx = x + attachFace.getStepX();
        int sy = y + attachFace.getStepY();
        int sz = z + attachFace.getStepZ();
        if (!isWithinWriteWindow(centerChunk, sx, sz)) {
            return false;
        }
        BlockPos supportPos = new BlockPos(sx, sy, sz);
        BlockState support = level.getBlockState(supportPos);
        boolean sturdy;
        try {
            sturdy = support.isFaceSturdy(level, supportPos, attachFace.getOpposite());
        } catch (Throwable ignored) {
            sturdy = isLogBlock(support) || isNaturalValeGround(support);
        }
        if (!sturdy) {
            return false;
        }

        Block lichenBlock = resolveBlock(GOLDEN_LICHEN_ID, Blocks.GLOW_LICHEN);
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        BooleanProperty targetProp = MultifaceBlock.getFaceProperty(attachFace);

        if (existing.is(lichenBlock) && existing.hasProperty(targetProp)) {
            level.setBlock(cursor, existing.setValue(targetProp, true), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        if (!existing.getFluidState().isEmpty() || !isReplaceableAirOrCover(existing)) {
            return false;
        }

        BlockState state = lichenBlock.defaultBlockState();
        for (Direction dir : Direction.values()) {
            BooleanProperty fp = GlowLichenBlock.getFaceProperty(dir);
            if (state.hasProperty(fp)) {
                state = state.setValue(fp, false);
            }
        }
        state = nonWaterlogged(state);
        if (!state.hasProperty(targetProp)) {
            return false;
        }
        state = state.setValue(targetProp, true);
        level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        return true;
    }

    static int hangSupportedWillowVineCurtain(
            WorldGenLevel level, ChunkPos centerChunk,
            BlockPos topPos, Direction inwardDir, Block vineBlock, int desiredLength
    ) {
        if (inwardDir.getAxis() == Direction.Axis.Y || desiredLength <= 0) {
            return 0;
        }
        if (!isWithinWriteWindow(centerChunk, topPos.getX(), topPos.getZ())) {
            return 0;
        }
        BlockPos inwardPos = topPos.relative(inwardDir);
        if (!isWithinWriteWindow(centerChunk, inwardPos.getX(), inwardPos.getZ())
                || !VineBlock.isAcceptableNeighbour(level, inwardPos, inwardDir)) {
            return 0;
        }

        BooleanProperty inwardProp = VineBlock.getPropertyForFace(inwardDir);
        BlockState baseVine = vineBlock.defaultBlockState();
        for (BooleanProperty prop : new BooleanProperty[]{
                VineBlock.UP, VineBlock.NORTH, VineBlock.SOUTH, VineBlock.EAST, VineBlock.WEST
        }) {
            if (baseVine.hasProperty(prop)) {
                baseVine = baseVine.setValue(prop, false);
            }
        }
        baseVine = nonWaterlogged(baseVine);
        if (!baseVine.hasProperty(inwardProp)) {
            return 0;
        }

        boolean hasOverheadSupport = VineBlock.isAcceptableNeighbour(level, topPos.above(), Direction.DOWN);
        int placed = 0;
        for (int i = 0; i < desiredLength; i++) {
            BlockPos curPos = topPos.below(i);
            if (curPos.getY() <= level.getMinY() + 2) {
                break;
            }
            BlockState existing = level.getBlockState(curPos);
            if ((!existing.isAir() && !existing.is(Blocks.SNOW)) || !existing.getFluidState().isEmpty()) {
                break;
            }

            BlockState segState = baseVine.setValue(inwardProp, true);
            if (i == 0 && hasOverheadSupport && segState.hasProperty(VineBlock.UP)) {
                segState = segState.setValue(VineBlock.UP, true);
            }
            if (!safeCanSurvive(segState, level, curPos)) {
                break;
            }
            level.setBlock(curPos, segState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            placed++;
        }
        return placed;
    }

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
}
