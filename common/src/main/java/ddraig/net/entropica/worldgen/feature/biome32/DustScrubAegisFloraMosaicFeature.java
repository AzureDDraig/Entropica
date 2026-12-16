package ddraig.net.entropica.worldgen.feature.biome32;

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
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #32 Natural Feature #12: Dust-Scrub &amp; Aegis Flora Mosaic
 * ({@code dust_scoured_alpine_flora_mosaic}).
 *
 * <p>Natural dry-alpine ground patchwork ({@code 6-9} block radius) of
 * {@code entropica:wind_scoured_loess} and {@code entropica:grey_sand} dotted with
 * {@code entropica:wind_blown_dust_scrub}, {@code entropica:quartz_saxifrage}, and occasional
 * {@code entropica:aegis_rose} and {@code entropica:aegis_spire_orchid}, plus shared bootstrap-safe
 * pure-cube block resolvers and alpine foundation helpers for {@code 3.32 Dust-Scoured Alpine}
 * (strictly {@code 0} stairs, {@code 0} slabs, {@code 0} fences, {@code 0} bricks,
 * {@code 0} lanterns/torches, {@code 0} sedge, and {@code 0} cushion-thistle).</p>
 */
public class DustScrubAegisFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    static final ResourceLocation WIND_SCOURED_LOESS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_scoured_loess");
    static final ResourceLocation ABRASIVE_GRIT_DRIFT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "abrasive_grit_drift");
    static final ResourceLocation GREY_SAND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "grey_sand");
    static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    static final ResourceLocation AEGIS_QUARTZ_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_block");
    static final ResourceLocation QUARTZ_RUBBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_rubble");

    static final ResourceLocation BRISTLECONE_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_log");
    static final ResourceLocation BRISTLECONE_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_wood");
    static final ResourceLocation STRIPPED_BRISTLECONE_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_bristlecone_pine_log");
    static final ResourceLocation STRIPPED_BRISTLECONE_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_bristlecone_pine_wood");
    static final ResourceLocation BRISTLECONE_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bristlecone_pine_leaves");

    static final ResourceLocation AEGIS_QUARTZ_CLUSTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_quartz_cluster");
    static final ResourceLocation WIND_BLOWN_DUST_SCRUB_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_blown_dust_scrub");
    static final ResourceLocation SHIELDING_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shielding_bramble");
    static final ResourceLocation QUARTZ_SAXIFRAGE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_saxifrage");
    static final ResourceLocation AEGIS_ROSE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_rose");
    static final ResourceLocation AEGIS_SPIRE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_spire_orchid");

    public DustScrubAegisFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int radius = 6 + random.nextInt(4); // 6..9 block dry-alpine patchwork radius
        if (!isWithinWriteWindow(centerChunk, ox - radius - 1, oz - radius - 1)
                || !isWithinWriteWindow(centerChunk, ox + radius + 1, oz + radius + 1)) {
            return false;
        }

        BlockState deepStone = Blocks.ANDESITE.defaultBlockState();
        BlockState loess = windScouredLoess();
        BlockState greySand = greySand();
        BlockState aegisRose = aegisRose();
        BlockState aegisOrchid = aegisSpireOrchid();

        boolean rippleAlongX = random.nextBoolean();

        // Pass 1: Lay wind-rippled patchwork of wind_scoured_loess and grey_sand
        int soilCells = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distSq = dx * dx + dz * dz;
                double maxR2 = radius * radius;
                if (distSq > maxR2) {
                    continue;
                }
                double falloff = 1.0D - (distSq / (maxR2 + 0.5D));
                if (random.nextDouble() > falloff * 0.86D + 0.16D) {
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

                int bandCoord = rippleAlongX ? (dx + dz / 2) : (dz + dx / 2);
                boolean sandBand = Math.floorMod(bandCoord, 3) == 0;
                BlockState substrate = (sandBand ? random.nextFloat() < 0.72F : random.nextFloat() < 0.25F)
                        ? greySand
                        : loess;
                fillNaturalFoundationDown(level, centerChunk, cursor, x, gy, z, deepStone, substrate, 4);
                clearSnowLayerAt(level, centerChunk, cursor, x, gy + 1, z);
                soilCells++;
            }
        }

        if (soilCells < 10) {
            return false;
        }

        // Pass 2: Dot patchwork with wind_blown_dust_scrub, quartz_saxifrage, and occasional aegis_rose / aegis_spire_orchid
        int attempts = 5 + random.nextInt(3);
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
            if (roll < 0.42F) {
                placed = tryPlaceDustScrubDirect(level, centerChunk, cursor, x, py, z, true);
            } else if (roll < 0.78F) {
                placed = tryPlaceSaxifrageDirect(level, centerChunk, cursor, x, py, z);
            } else if (roll < 0.90F) {
                placed = tryPlaceAegisFlowerDirect(level, centerChunk, cursor, x, py, z, aegisRose, true);
            } else {
                placed = tryPlaceAegisFlowerDirect(level, centerChunk, cursor, x, py, z, aegisOrchid, true);
            }

            if (placed) {
                floraPlaced++;
            }
        }

        // Guarantee deterministic success on small/flat pads if random rolls clustered
        if (floraPlaced < 2) {
            int[][] fallbackOffsets = {{0, 0}, {2, -1}, {-2, 1}, {1, 2}, {-1, -2}, {3, 1}};
            for (int[] off : fallbackOffsets) {
                if (floraPlaced >= 2) {
                    break;
                }
                int fx = ox + off[0];
                int fz = oz + off[1];
                int fgy = findGroundYNear(level, centerChunk, cursor, fx, baseGy, fz, 2, 3);
                if (fgy != Integer.MIN_VALUE) {
                    boolean ok = (floraPlaced % 2 == 0)
                            ? tryPlaceDustScrubDirect(level, centerChunk, cursor, fx, fgy + 1, fz, true)
                            : tryPlaceSaxifrageDirect(level, centerChunk, cursor, fx, fgy + 1, fz);
                    if (ok) {
                        floraPlaced++;
                    }
                }
            }
        }

        return soilCells >= 10 && floraPlaced >= 1;
    }

    // =========================================================================
    // Shared Biome #32 Pure-Cube Block Resolvers & Safe Alpine Worldgen Helpers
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

    static BlockState windScouredLoess() {
        return resolveBlock(WIND_SCOURED_LOESS_ID, Blocks.COARSE_DIRT).defaultBlockState();
    }

    static BlockState abrasiveGritDrift() {
        return resolveBlock(ABRASIVE_GRIT_DRIFT_ID, Blocks.GRAVEL).defaultBlockState();
    }

    static BlockState greySand() {
        return resolveBlock(GREY_SAND_ID, Blocks.COARSE_DIRT).defaultBlockState();
    }

    static BlockState aegisPlatedStone() {
        return resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.ANDESITE).defaultBlockState();
    }

    static BlockState aegisQuartzBlock() {
        return resolveBlock(AEGIS_QUARTZ_BLOCK_ID, Blocks.SMOOTH_QUARTZ).defaultBlockState();
    }

    static BlockState quartzRubble() {
        return resolveBlock(QUARTZ_RUBBLE_ID, Blocks.GRAVEL).defaultBlockState();
    }

    static BlockState bristleconePineLog(Direction.Axis axis) {
        BlockState st = resolveBlock(BRISTLECONE_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState bristleconePineWood(Direction.Axis axis) {
        BlockState st = resolveBlock(BRISTLECONE_PINE_WOOD_ID, Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState strippedBristleconePineLog(Direction.Axis axis) {
        BlockState st = resolveBlock(STRIPPED_BRISTLECONE_PINE_LOG_ID, Blocks.STRIPPED_SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState strippedBristleconePineWood(Direction.Axis axis) {
        BlockState st = resolveBlock(STRIPPED_BRISTLECONE_PINE_WOOD_ID, Blocks.STRIPPED_SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    static BlockState bristleconePineLeaves() {
        BlockState st = resolveBlock(BRISTLECONE_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return nonWaterlogged(st);
    }

    static BlockState aegisQuartzCluster(Direction outwardFacing) {
        BlockState st = resolveBlock(AEGIS_QUARTZ_CLUSTER_ID, Blocks.AMETHYST_CLUSTER).defaultBlockState();
        if (st.hasProperty(AmethystClusterBlock.FACING)) {
            st = st.setValue(AmethystClusterBlock.FACING, outwardFacing);
        } else if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, outwardFacing);
        }
        return nonWaterlogged(st);
    }

    static BlockState windBlownDustScrub() {
        return nonWaterlogged(resolveBlock(WIND_BLOWN_DUST_SCRUB_ID, Blocks.DEAD_BUSH).defaultBlockState());
    }

    static BlockState shieldingBramble() {
        return nonWaterlogged(resolveBlock(SHIELDING_BRAMBLE_ID, Blocks.DEAD_BUSH).defaultBlockState());
    }

    static BlockState quartzSaxifrage() {
        return nonWaterlogged(resolveBlock(QUARTZ_SAXIFRAGE_ID, Blocks.WHITE_TULIP).defaultBlockState());
    }

    static BlockState aegisRose() {
        return nonWaterlogged(resolveBlock(AEGIS_ROSE_ID, Blocks.BLUE_ORCHID).defaultBlockState());
    }

    static BlockState aegisSpireOrchid() {
        return nonWaterlogged(resolveBlock(AEGIS_SPIRE_ORCHID_ID, Blocks.AZURE_BLUET).defaultBlockState());
    }

    static boolean isWithinWriteWindow(ChunkPos centerChunk, int x, int z) {
        return Math.abs((x >> 4) - centerChunk.x) <= 1 && Math.abs((z >> 4) - centerChunk.z) <= 1;
    }

    static boolean safeHasTag(BlockState state, TagKey<Block> tag) {
        try {
            return state.is(tag);
        } catch (Throwable ignored) {
            return false;
        }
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
                || state.getBlock() instanceof StairBlock
                || state.getBlock() instanceof FenceBlock
                || state.getBlock() instanceof WallBlock) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return p.contains("spawner")
                || p.contains("chest")
                || p.contains("barrel")
                || p.contains("planks")
                || p.contains("fence")
                || p.contains("glass");
    }

    static boolean isValidAlpineGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.STONE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.SAND)
                || state.is(Blocks.SMOOTH_QUARTZ)
                || safeHasTag(state, BlockTags.DIRT)
                || safeHasTag(state, BlockTags.BASE_STONE_OVERWORLD)
                || safeHasTag(state, BlockTags.SAND)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "wind_scoured_loess".equals(p)
                || "abrasive_grit_drift".equals(p)
                || "grey_sand".equals(p)
                || "aegis_plated_stone".equals(p)
                || "aegis_quartz_block".equals(p)
                || "quartz_rubble".equals(p)
                || "coarse_gravel".equals(p);
    }

    static boolean isDustScrubSubstrate(BlockState below) {
        if (below == null || below.isAir() || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)) {
            return false;
        }
        if (below.is(Blocks.COARSE_DIRT) || below.is(Blocks.SAND) || below.is(Blocks.RED_SAND)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        return "grey_sand".equals(p) || safeHasTag(below, BlockTags.SAND);
    }

    static boolean isAegisFlowerSubstrate(BlockState below) {
        if (below == null || below.isAir() || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)) {
            return false;
        }
        if (below.is(Blocks.COARSE_DIRT)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.STONE)
                || below.is(Blocks.TUFF)
                || below.is(Blocks.CALCITE)
                || below.is(Blocks.DEEPSLATE)
                || safeHasTag(below, BlockTags.DIRT)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        return "wind_scoured_loess".equals(p)
                || "aegis_plated_stone".equals(p)
                || "aegis_quartz_block".equals(p);
    }

    static boolean isSaxifrageSubstrate(BlockState below) {
        if (below == null || below.isAir() || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)) {
            return false;
        }
        return isValidAlpineGround(below);
    }

    static boolean isSolidDikeHost(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.SMOOTH_QUARTZ)
                || state.is(Blocks.STONE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.CALCITE)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "aegis_plated_stone".equals(p) || "aegis_quartz_block".equals(p);
    }

    static boolean isReplaceableAirOrCover(BlockState state) {
        if (state == null
                || state.isAir()
                || state.is(Blocks.SNOW)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.DEAD_BUSH)
                || safeHasTag(state, BlockTags.REPLACEABLE)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "wind_blown_dust_scrub".equals(p)
                || "quartz_saxifrage".equals(p)
                || "aegis_rose".equals(p)
                || "aegis_spire_orchid".equals(p)
                || "shielding_bramble".equals(p)
                || "bristlecone_pine_sapling".equals(p);
    }

    static boolean isCanopyOrCoverPassThrough(BlockState state) {
        if (isReplaceableAirOrCover(state)
                || state.getBlock() instanceof LeavesBlock
                || safeHasTag(state, BlockTags.LEAVES)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "bristlecone_pine_leaves".equals(p);
    }

    static boolean isLogBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (safeHasTag(state, BlockTags.LOGS)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return p.endsWith("_log") || p.endsWith("_wood");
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
            if (isValidAlpineGround(below)) {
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
        if (isProtectedBlock(level.getBlockState(cursor))) {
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

    static boolean safeSetLeaf(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState leafState
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState cur = level.getBlockState(cursor);
        if (cur.getFluidState().isEmpty() && isCanopyOrCoverPassThrough(cur) && !isLogBlock(cur)) {
            level.setBlock(cursor, leafState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        return false;
    }

    static void clearSnowLayerAt(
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

    static boolean safeCanSurvive(BlockState state, WorldGenLevel level, BlockPos pos) {
        try {
            if (state.canSurvive(level, pos)) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        BlockState below = level.getBlockState(pos.below());
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("wind_blown_dust_scrub".equals(p)) {
            return isDustScrubSubstrate(below);
        }
        if ("quartz_saxifrage".equals(p)) {
            return isSaxifrageSubstrate(below);
        }
        if ("aegis_rose".equals(p) || "aegis_spire_orchid".equals(p)) {
            return isAegisFlowerSubstrate(below);
        }
        if ("shielding_bramble".equals(p)) {
            return !EntropicaFloraGroundHelper.isIceOrSnowLayer(below) && isValidAlpineGround(below);
        }
        if (state.getBlock() instanceof VegetationBlock) {
            return !EntropicaFloraGroundHelper.isIceOrSnowLayer(below) && isValidAlpineGround(below);
        }
        return false;
    }

    private static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    static boolean tryPlaceDustScrub(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, boolean ensureSandPocket
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceDustScrubDirect(level, centerChunk, cursor, x, y, z, ensureSandPocket);
    }

    static boolean tryPlaceDustScrubDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, boolean ensureSandPocket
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
        if (!below.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || below.getBlock() instanceof SlabBlock
                || !isValidAlpineGround(below)) {
            return false;
        }
        if (!isDustScrubSubstrate(below)) {
            if (!ensureSandPocket) {
                return false;
            }
            fillNaturalFoundationDown(
                    level, centerChunk, cursor, x, y - 1, z,
                    Blocks.ANDESITE.defaultBlockState(), greySand(), 3);
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockState scrub = windBlownDustScrub();
        if (safeCanSurvive(scrub, level, pos)) {
            level.setBlock(pos, scrub, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        return false;
    }

    static boolean tryPlaceSaxifrage(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceSaxifrageDirect(level, centerChunk, cursor, x, y, z);
    }

    static boolean tryPlaceSaxifrageDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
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
        if (!below.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || below.getBlock() instanceof SlabBlock
                || !isSaxifrageSubstrate(below)) {
            return false;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockState sax = quartzSaxifrage();
        if (safeCanSurvive(sax, level, pos)) {
            level.setBlock(pos, sax, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        return false;
    }

    static boolean tryPlaceAegisFlower(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState flowerState, boolean ensureLoessPocket
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceAegisFlowerDirect(level, centerChunk, cursor, x, y, z, flowerState, ensureLoessPocket);
    }

    static boolean tryPlaceAegisFlowerDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState flowerState, boolean ensureLoessPocket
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
        if (!below.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || below.getBlock() instanceof SlabBlock
                || !isValidAlpineGround(below)) {
            return false;
        }
        if (!isAegisFlowerSubstrate(below)) {
            if (!ensureLoessPocket) {
                return false;
            }
            fillNaturalFoundationDown(
                    level, centerChunk, cursor, x, y - 1, z,
                    Blocks.ANDESITE.defaultBlockState(), windScouredLoess(), 3);
        }
        BlockPos pos = new BlockPos(x, y, z);
        if (safeCanSurvive(flowerState, level, pos)) {
            level.setBlock(pos, flowerState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        return false;
    }

    static boolean tryPlaceShieldingBramble(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceShieldingBrambleDirect(level, centerChunk, cursor, x, y, z);
    }

    static boolean tryPlaceShieldingBrambleDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z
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
        if (!below.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || below.getBlock() instanceof SlabBlock
                || !isValidAlpineGround(below)) {
            return false;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockState bramble = shieldingBramble();
        if (safeCanSurvive(bramble, level, pos)) {
            level.setBlock(pos, bramble, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        return false;
    }

    static boolean tryPlaceAegisQuartzCluster(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, Direction outwardFacing
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        int hx = x - outwardFacing.getStepX();
        int hy = y - outwardFacing.getStepY();
        int hz = z - outwardFacing.getStepZ();
        if (!isWithinWriteWindow(centerChunk, hx, hz) || hy <= level.getMinY() || hy >= level.getMaxY()) {
            return false;
        }
        cursor.set(hx, hy, hz);
        if (!isSolidDikeHost(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState target = level.getBlockState(cursor);
        if (!target.getFluidState().isEmpty() || !isReplaceableAirOrCover(target)) {
            return false;
        }
        BlockState cluster = aegisQuartzCluster(outwardFacing);
        level.setBlock(new BlockPos(x, y, z), cluster, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        return true;
    }
}
