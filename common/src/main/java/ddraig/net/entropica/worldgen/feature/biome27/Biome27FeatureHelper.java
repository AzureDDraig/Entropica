package ddraig.net.entropica.worldgen.feature.biome27;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Shared bootstrap-safe natural block resolvers, foundation builders, 2-tall flora helpers,
 * and 3x3 chunk write-window guards for Biome #27 ({@code 3.27 Luminous Crags}).
 *
 * <p>Strictly 100% brick-free and zero {@code gold_block} or {@code raw_gold_block}: all natural formations use
 * rough {@code Aureate Calcite}, {@code Calcite}, {@code Aegis-Plated Stone}, {@code Stone},
 * {@code Diorite}, {@code Tuff}, {@code Vitae Spring Stone}, {@code Gold-Veined Aegis Crystal},
 * sparse {@code Gold Ore}, {@code Silver-Pine}, and {@code Glazed Amber} timber.</p>
 */
public final class Biome27FeatureHelper {

    public static final ResourceLocation AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aureate_calcite");
    public static final ResourceLocation GOLD_VEINED_AEGIS_CRYSTAL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "gold_veined_aegis_crystal");
    public static final ResourceLocation GOLD_VEINED_AEGIS_CLUSTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "gold_veined_aegis_cluster");
    public static final ResourceLocation KINTSUGI_SAPPHIRE_ORE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "kintsugi_sapphire_ore");
    public static final ResourceLocation LUMINOUS_CRAG_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "luminous_crag_lantern");

    public static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    public static final ResourceLocation VITAE_SPRING_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_spring_stone");
    public static final ResourceLocation GOLDEN_LICHEN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_lichen");

    public static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    public static final ResourceLocation STRIPPED_SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_silver_pine_log");
    public static final ResourceLocation SILVER_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_wood");
    public static final ResourceLocation SILVER_PINE_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_leaves");

    public static final ResourceLocation AMBER_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_log");
    public static final ResourceLocation AMBER_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_wood");
    public static final ResourceLocation GLAZED_AMBER_LEAVES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "glazed_amber_leaves");

    public static final ResourceLocation AEGIS_ROSE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_rose");
    public static final ResourceLocation TALL_AEGIS_ROSE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tall_aegis_rose");
    public static final ResourceLocation VITAE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_orchid");
    public static final ResourceLocation TALL_VITAE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tall_vitae_orchid");
    public static final ResourceLocation AEGIS_SPIRE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_spire_orchid");
    public static final ResourceLocation TALL_AEGIS_SPIRE_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tall_aegis_spire_orchid");
    public static final ResourceLocation RIMEBLOOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rimebloom");
    public static final ResourceLocation FROSTBITE_BLOSSOM_ALT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frostbite_blossom");
    public static final ResourceLocation SHIELDING_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shielding_bramble");

    private Biome27FeatureHelper() {
    }

    public static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    public static BlockState aureateCalcite() {
        return resolveBlock(AUREATE_CALCITE_ID, Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState goldVeinedAegisCrystal() {
        return resolveBlock(GOLD_VEINED_AEGIS_CRYSTAL_ID, Blocks.AMETHYST_BLOCK).defaultBlockState();
    }

    public static BlockState goldVeinedAegisCluster(Direction facing) {
        return orientCluster(resolveBlock(GOLD_VEINED_AEGIS_CLUSTER_ID, Blocks.AMETHYST_CLUSTER).defaultBlockState(), facing);
    }

    public static BlockState kintsugiSapphireOre() {
        return resolveBlock(KINTSUGI_SAPPHIRE_ORE_ID, Blocks.GOLD_ORE).defaultBlockState();
    }

    public static BlockState aegisPlatedStone() {
        return resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.DIORITE).defaultBlockState();
    }

    public static BlockState vitaeSpringStone() {
        return resolveBlock(VITAE_SPRING_STONE_ID, Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState luminousCragLantern(boolean hanging) {
        BlockState st = resolveBlock(LUMINOUS_CRAG_LANTERN_ID, Blocks.LANTERN).defaultBlockState();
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

    public static BlockState silverPineLogVertical() {
        BlockState st = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y) : st;
    }

    public static BlockState silverPineLogHorizontal(Direction.Axis axis) {
        Direction.Axis horiz = (axis == Direction.Axis.Y) ? Direction.Axis.X : axis;
        BlockState st = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, horiz) : st;
    }

    public static BlockState strippedSilverPineLogHorizontal(Direction.Axis axis) {
        Direction.Axis horiz = (axis == Direction.Axis.Y) ? Direction.Axis.X : axis;
        BlockState st = resolveBlock(STRIPPED_SILVER_PINE_LOG_ID, Blocks.STRIPPED_SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, horiz) : st;
    }

    public static BlockState silverPineWood(Direction.Axis axis) {
        BlockState st = resolveBlock(SILVER_PINE_WOOD_ID, Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState silverPineLeaves() {
        return persistentLeaves(resolveBlock(SILVER_PINE_LEAVES_ID, Blocks.SPRUCE_LEAVES).defaultBlockState());
    }

    public static BlockState amberLog(Direction.Axis axis) {
        BlockState st = resolveBlock(AMBER_LOG_ID, Blocks.OAK_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState amberWood(Direction.Axis axis) {
        BlockState st = resolveBlock(AMBER_WOOD_ID, Blocks.OAK_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState glazedAmberLeaves() {
        return persistentLeaves(resolveBlock(GLAZED_AMBER_LEAVES_ID, Blocks.AZALEA_LEAVES).defaultBlockState());
    }

    private static BlockState persistentLeaves(BlockState st) {
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState aegisRose() {
        return resolveBlock(AEGIS_ROSE_ID, Blocks.CORNFLOWER).defaultBlockState();
    }

    public static Block tallAegisRoseBlock() {
        return resolveBlock(TALL_AEGIS_ROSE_ID, Blocks.ROSE_BUSH);
    }

    public static BlockState vitaeOrchid() {
        return resolveBlock(VITAE_ORCHID_ID, Blocks.DANDELION).defaultBlockState();
    }

    public static Block tallVitaeOrchidBlock() {
        return resolveBlock(TALL_VITAE_ORCHID_ID, Blocks.SUNFLOWER);
    }

    public static BlockState aegisSpireOrchid() {
        return resolveBlock(AEGIS_SPIRE_ORCHID_ID, Blocks.BLUE_ORCHID).defaultBlockState();
    }

    public static Block tallAegisSpireOrchidBlock() {
        return resolveBlock(TALL_AEGIS_SPIRE_ORCHID_ID, Blocks.LILAC);
    }

    public static BlockState frostbiteBlossom() {
        Block frostbite = BuiltInRegistries.BLOCK.getOptional(FROSTBITE_BLOSSOM_ALT_ID)
                .orElseGet(() -> resolveBlock(RIMEBLOOM_ID, Blocks.AZURE_BLUET));
        return frostbite.defaultBlockState();
    }

    public static BlockState shieldingBramble() {
        return resolveBlock(SHIELDING_BRAMBLE_ID, Blocks.DEAD_BUSH).defaultBlockState();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState orientCluster(BlockState st, Direction facing) {
        if (st.hasProperty(AmethystClusterBlock.FACING)) {
            st = st.setValue(AmethystClusterBlock.FACING, facing);
        } else if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, facing);
        } else {
            Property<?> prop = st.getBlock().getStateDefinition().getProperty("facing");
            if (prop instanceof EnumProperty ep && ep.getPossibleValues().contains(facing)) {
                st = st.setValue(ep, facing);
            }
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static boolean isWithinWriteWindow(ChunkPos centerChunk, int x, int z) {
        return Math.abs((x >> 4) - centerChunk.x) <= 1 && Math.abs((z >> 4) - centerChunk.z) <= 1;
    }

    public static boolean isProtectedStructureBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return p.contains("spawner")
                || p.contains("chest")
                || p.contains("barrel")
                || p.contains("bricks")
                || p.contains("pillar")
                || p.contains("chiseled")
                || p.contains("stairs")
                || p.contains("slab")
                || p.contains("lantern")
                || "polished_diorite".equals(p)
                || "smooth_quartz".equals(p);
    }

    public static boolean isNaturalCragGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.STONE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.GOLD_ORE)
                || state.is(Blocks.RAW_GOLD_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SNOW_BLOCK)
                || safeHasTag(state, BlockTags.DIRT)
                || safeHasTag(state, BlockTags.BASE_STONE_OVERWORLD)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "aureate_calcite".equals(p)
                || "aegis_plated_stone".equals(p)
                || "vitae_spring_stone".equals(p)
                || "gold_veined_aegis_crystal".equals(p)
                || "kintsugi_sapphire_ore".equals(p)
                || "coarse_gravel".equals(p);
    }

    public static boolean isReplaceableAirOrCover(BlockState state) {
        if (state == null
                || state.isAir()
                || state.is(Blocks.SNOW)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.MOSS_CARPET)
                || state.is(Blocks.GLOW_LICHEN)
                || safeHasTag(state, BlockTags.REPLACEABLE)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "golden_lichen".equals(p)
                || "silver_needle_carpet".equals(p);
    }

    private static boolean safeHasTag(BlockState state, TagKey<Block> tag) {
        try {
            return state.is(tag);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static int findGroundYNear(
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
            if (isNaturalCragGround(below)) {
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

    public static void safeSetBlock(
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

    public static void safeSetAirOrCover(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState state
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() || y >= level.getMaxY()) {
            return;
        }
        cursor.set(x, y, z);
        BlockState cur = level.getBlockState(cursor);
        if (cur.getFluidState().isEmpty() && isReplaceableAirOrCover(cur)) {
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

    public static boolean tryPlaceCluster(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, Direction facing
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        BlockPos supportPos = new BlockPos(x, y, z).relative(facing.getOpposite());
        if (!isWithinWriteWindow(centerChunk, supportPos.getX(), supportPos.getZ())) {
            return false;
        }
        BlockState support = level.getBlockState(supportPos);
        if (!support.isFaceSturdy(level, supportPos, facing)) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState cur = level.getBlockState(cursor);
        if (!cur.getFluidState().isEmpty() || !isReplaceableAirOrCover(cur)) {
            return false;
        }
        level.setBlock(cursor, goldVeinedAegisCluster(facing), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        return true;
    }

    public static boolean tryAttachLichen(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, Direction attachFace, boolean golden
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
        if (!support.isFaceSturdy(level, supportPos, attachFace.getOpposite())) {
            return false;
        }

        Block lichenBlock = golden
                ? resolveBlock(GOLDEN_LICHEN_ID, Blocks.GLOW_LICHEN)
                : Blocks.GLOW_LICHEN;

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
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        if (!state.hasProperty(targetProp)) {
            return false;
        }
        state = state.setValue(targetProp, true);
        level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        return true;
    }

    /**
     * Places a 1-tall crag flower or bramble at {@code (x, y, z)}, optionally tucking a natural
     * {@code Moss Block} pocket beneath if the plant requires dirt soil.
     */
    private static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    public static boolean tryPlaceSingleCragFlora(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState flora, boolean allowMossRootPocket
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceSingleCragFloraDirect(level, centerChunk, cursor, x, y, z, flora, allowMossRootPocket);
    }

    public static boolean tryPlaceSingleCragFloraDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState flora, boolean allowMossRootPocket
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
        if (!isNaturalCragGround(below) || !below.getFluidState().isEmpty()) {
            return false;
        }

        BlockPos targetPos = new BlockPos(x, y, z);
        if (flora.canSurvive(level, targetPos)) {
            level.setBlock(targetPos, flora, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        if (allowMossRootPocket) {
            safeSetBlock(level, centerChunk, cursor, x, y - 1, z, Blocks.MOSS_BLOCK.defaultBlockState());
            if (flora.canSurvive(level, targetPos)) {
                level.setBlock(targetPos, flora, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                return true;
            }
        }
        return false;
    }

    /**
     * Places a 2-tall bush ({@code tall_aegis_rose}, {@code tall_vitae_orchid}, or {@code tall_aegis_spire_orchid})
     * with {@link DoublePlantBlock#HALF} set cleanly to {@link DoubleBlockHalf#LOWER} + {@link DoubleBlockHalf#UPPER},
     * tucking a natural {@code Moss Block} soil pocket underneath when on bare crag stone/calcite so it never pops off!
     */
    public static boolean tryPlaceDoubleCragFlora(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, Block doublePlantBlock
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceDoubleCragFloraDirect(level, centerChunk, cursor, x, y, z, doublePlantBlock);
    }

    public static boolean tryPlaceDoubleCragFloraDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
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
        if (!isNaturalCragGround(below) || !below.getFluidState().isEmpty()) {
            return false;
        }

        BlockState base = doublePlantBlock.defaultBlockState();
        if (!base.hasProperty(DoublePlantBlock.HALF)) {
            return tryPlaceSingleCragFloraDirect(level, centerChunk, cursor, x, y, z, base, true);
        }

        BlockState lower = base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState upper = base.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
        BlockPos lowerPos = new BlockPos(x, y, z);
        BlockPos upperPos = new BlockPos(x, y + 1, z);

        if (!lower.canSurvive(level, lowerPos)) {
            safeSetBlock(level, centerChunk, cursor, x, y - 1, z, Blocks.MOSS_BLOCK.defaultBlockState());
        }
        if (!lower.canSurvive(level, lowerPos)) {
            return false;
        }

        level.setBlock(lowerPos, lower, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        level.setBlock(upperPos, upper, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        return true;
    }
}
