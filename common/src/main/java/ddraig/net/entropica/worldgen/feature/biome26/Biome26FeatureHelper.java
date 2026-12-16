package ddraig.net.entropica.worldgen.feature.biome26;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

/**
 * Shared bootstrap-safe natural block resolvers, foundation builders, and 3x3 chunk write guards
 * for Biome #26 ({@code 3.26 Void-Cracked Alpine}).
 *
 * <p>Strictly zero masonry or cut stone blocks in natural worldgen features; surface and chasm
 * formations use rough {@code Void Stone}, {@code Fissured Void Rock}, {@code Aegis-Plated Stone},
 * {@code Deepslate}, {@code Cobbled Deepslate}, {@code Obsidian}, {@code Crying Obsidian},
 * {@code Basalt Column}, {@code Coarse Gravel}, {@code Void-Sand Turf}, and {@code Silver-Pine} timber.</p>
 */
public final class Biome26FeatureHelper {

    public static final ResourceLocation VOID_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_stone");
    public static final ResourceLocation FISSURED_VOID_ROCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fissured_void_rock");
    public static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    public static final ResourceLocation VOID_CRYSTAL_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_crystal_block");
    public static final ResourceLocation VOID_CRYSTAL_CLUSTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_crystal_cluster");
    public static final ResourceLocation AEGIS_CRYSTAL_CLUSTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_crystal_cluster");
    public static final ResourceLocation BASALT_COLUMN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "basalt_column");
    public static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    public static final ResourceLocation VOID_SAND_TURF_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_sand_turf");
    public static final ResourceLocation SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_log");
    public static final ResourceLocation STRIPPED_SILVER_PINE_LOG_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stripped_silver_pine_log");
    public static final ResourceLocation SILVER_PINE_WOOD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_wood");
    public static final ResourceLocation ECLIPSE_RIDGE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_ridge_lantern");
    public static final ResourceLocation VOID_WEAVER_VINE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_weaver_vine");
    public static final ResourceLocation VOID_WEAVER_VINE_PLANT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_weaver_vine_plant");
    public static final ResourceLocation ZEPHYR_GLASS_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_glass_grass");
    public static final ResourceLocation NULL_FIELD_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "null_field_bramble");
    public static final ResourceLocation NULL_FRINGE_TUSSOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "null_fringe_tussock");
    public static final ResourceLocation SHIELDING_BRAMBLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shielding_bramble");
    public static final ResourceLocation VOID_STALKER_ORCHID_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_stalker_orchid");

    private Biome26FeatureHelper() {
    }

    public static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    public static BlockState voidStone() {
        return resolveBlock(VOID_STONE_ID, Blocks.COBBLED_DEEPSLATE).defaultBlockState();
    }

    public static BlockState fissuredVoidRock() {
        return resolveBlock(FISSURED_VOID_ROCK_ID, Blocks.CRYING_OBSIDIAN).defaultBlockState();
    }

    public static BlockState aegisPlatedStone() {
        return resolveBlock(AEGIS_PLATED_STONE_ID, Blocks.ANDESITE).defaultBlockState();
    }

    public static BlockState voidCrystalBlock() {
        return resolveBlock(VOID_CRYSTAL_BLOCK_ID, Blocks.AMETHYST_BLOCK).defaultBlockState();
    }

    public static BlockState voidCrystalCluster(Direction facing) {
        return orientCluster(resolveBlock(VOID_CRYSTAL_CLUSTER_ID, Blocks.AMETHYST_CLUSTER).defaultBlockState(), facing);
    }

    public static BlockState aegisCrystalCluster(Direction facing) {
        return orientCluster(resolveBlock(AEGIS_CRYSTAL_CLUSTER_ID, Blocks.AMETHYST_CLUSTER).defaultBlockState(), facing);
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

    public static BlockState basaltColumn(Direction.Axis axis) {
        BlockState st = resolveBlock(BASALT_COLUMN_ID, Blocks.POLISHED_BASALT).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState deepslateAxis(Direction.Axis axis) {
        return Blocks.DEEPSLATE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    public static BlockState coarseGravel() {
        return resolveBlock(COARSE_GRAVEL_ID, Blocks.GRAVEL).defaultBlockState();
    }

    public static BlockState voidSandTurf() {
        return resolveBlock(VOID_SAND_TURF_ID, Blocks.COARSE_DIRT).defaultBlockState();
    }

    public static BlockState silverPineLog(Direction.Axis axis) {
        Direction.Axis horizSafe = (axis == Direction.Axis.Y) ? Direction.Axis.X : axis;
        BlockState st = resolveBlock(SILVER_PINE_LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, horizSafe) : st;
    }

    public static BlockState strippedSilverPineLog(Direction.Axis axis) {
        Direction.Axis horizSafe = (axis == Direction.Axis.Y) ? Direction.Axis.X : axis;
        BlockState st = resolveBlock(STRIPPED_SILVER_PINE_LOG_ID, Blocks.STRIPPED_SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, horizSafe) : st;
    }

    public static BlockState silverPineWood(Direction.Axis axis) {
        Direction.Axis horizSafe = (axis == Direction.Axis.Y) ? Direction.Axis.X : axis;
        BlockState st = resolveBlock(SILVER_PINE_WOOD_ID, Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, horizSafe) : st;
    }

    public static BlockState eclipseRidgeLantern(boolean hanging) {
        BlockState st = resolveBlock(ECLIPSE_RIDGE_LANTERN_ID, Blocks.SOUL_LANTERN).defaultBlockState();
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

    public static BlockState zephyrGlassGrass() {
        return resolveBlock(ZEPHYR_GLASS_GRASS_ID, Blocks.SHORT_GRASS).defaultBlockState();
    }

    public static BlockState nullFieldBramble() {
        return resolveBlock(NULL_FIELD_BRAMBLE_ID, Blocks.DEAD_BUSH).defaultBlockState();
    }

    public static BlockState nullFringeTussock() {
        return resolveBlock(NULL_FRINGE_TUSSOCK_ID, Blocks.FERN).defaultBlockState();
    }

    public static BlockState shieldingBramble() {
        return resolveBlock(SHIELDING_BRAMBLE_ID, Blocks.DEAD_BUSH).defaultBlockState();
    }

    public static BlockState voidStalkerOrchid() {
        return resolveBlock(VOID_STALKER_ORCHID_ID, Blocks.CORNFLOWER).defaultBlockState();
    }

    public static BlockState voidWeaverVineSegment(boolean isTip, @Nullable Direction wallFace) {
        Block headBlock = BuiltInRegistries.BLOCK.getOptional(VOID_WEAVER_VINE_ID).orElse(Blocks.WEEPING_VINES);
        Block bodyBlock = BuiltInRegistries.BLOCK.getOptional(VOID_WEAVER_VINE_PLANT_ID).orElse(
                headBlock == Blocks.WEEPING_VINES ? Blocks.WEEPING_VINES_PLANT : headBlock
        );
        Block target = isTip ? headBlock : bodyBlock;
        BlockState st = target.defaultBlockState();

        if (target instanceof VineBlock) {
            if (wallFace != null && wallFace.getAxis().isHorizontal()) {
                st = st.setValue(VineBlock.getPropertyForFace(wallFace), true);
            } else {
                st = st.setValue(VineBlock.UP, true);
            }
            return st;
        }

        Property<?> tipProp = target.getStateDefinition().getProperty("tip");
        if (tipProp instanceof BooleanProperty bp) {
            st = st.setValue(bp, isTip);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    private static boolean sparseGarnishPass(int x, int y, int z) {
        long h = (x * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (z * 0x94D049BB133111EBL);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        return ((h >>> 56) & 0xFFL) < 52L;
    }

    public static int placeHangingVineStrand(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int startBelowY,
            int z,
            int maxLen,
            @Nullable Direction wallFace
    ) {
        if (!sparseGarnishPass(x, startBelowY, z)) {
            return 0;
        }
        return placeHangingVineStrandDirect(level, centerChunk, cursor, x, startBelowY, z, maxLen, wallFace);
    }

    public static int placeHangingVineStrandDirect(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int startBelowY,
            int z,
            int maxLen,
            @Nullable Direction wallFace
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || maxLen <= 0 || startBelowY + 1 >= level.getMaxY()) {
            return 0;
        }
        BlockState firstSeg = voidWeaverVineSegment(true, wallFace);
        BlockPos topPos = new BlockPos(x, startBelowY, z);
        if (firstSeg.getBlock() instanceof VineBlock && wallFace != null && wallFace.getAxis().isHorizontal()) {
            BlockPos wallPos = topPos.relative(wallFace);
            BlockState wallState = level.getBlockState(wallPos);
            if (wallState.isAir() || !wallState.getFluidState().isEmpty() || wallState.canBeReplaced()) {
                return 0;
            }
        } else {
            cursor.set(x, startBelowY + 1, z);
            BlockState anchor = level.getBlockState(cursor);
            if (anchor.isAir() || !anchor.getFluidState().isEmpty() || anchor.canBeReplaced()) {
                return 0;
            }
            boolean canHang;
            try {
                canHang = firstSeg.canSurvive(level, topPos);
            } catch (IllegalStateException | LinkageError ignored) {
                canHang = anchor.isFaceSturdy(level, topPos.above(), Direction.DOWN);
            }
            if (!canHang) {
                return 0;
            }
        }
        int actualLen = 0;
        for (int i = 0; i < maxLen; i++) {
            int y = startBelowY - i;
            if (y <= level.getMinY() + 1 || y >= level.getMaxY()) {
                break;
            }
            cursor.set(x, y, z);
            if (!level.getBlockState(cursor).isAir()) {
                break;
            }
            actualLen++;
        }
        for (int i = 0; i < actualLen; i++) {
            int y = startBelowY - i;
            boolean isTip = (i == actualLen - 1);
            BlockState vineSt = voidWeaverVineSegment(isTip, i == 0 ? wallFace : wallFace);
            cursor.set(x, y, z);
            level.setBlock(cursor, vineSt, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        return actualLen;
    }

    public static boolean tryPlaceCrystalCluster(
            WorldGenLevel level,
            ChunkPos centerChunk,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z,
            Direction facing,
            boolean aegisVariant
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(x, y, z);
        if (!isReplaceableAirOrCover(level.getBlockState(cursor))) {
            return false;
        }
        BlockState cluster = aegisVariant ? aegisCrystalCluster(facing) : voidCrystalCluster(facing);
        level.setBlock(cursor, cluster, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        return true;
    }

    public static boolean isWithinWriteWindow(ChunkPos centerChunk, int x, int z) {
        return Math.abs((x >> 4) - centerChunk.x) <= 1 && Math.abs((z >> 4) - centerChunk.z) <= 1;
    }

    public static boolean isVaultStructureBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return p.contains("void_stone_pillar")
                || p.contains("chiseled_void_stone")
                || p.contains("void_gravity_trap")
                || p.contains("spawner")
                || p.contains("chest");
    }

    public static boolean isNearVaultStructure(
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
                if (isVaultStructureBlock(level.getBlockState(cursor))) {
                    return true;
                }
                cursor.set(x, cy + 1, z);
                if (isVaultStructureBlock(level.getBlockState(cursor))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isNaturalAlpineGround(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.STONE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.OBSIDIAN)
                || state.is(Blocks.CRYING_OBSIDIAN)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.PACKED_ICE)
                || safeHasTag(state, BlockTags.DIRT)
                || safeHasTag(state, BlockTags.BASE_STONE_OVERWORLD)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "void_stone".equals(p)
                || "fissured_void_rock".equals(p)
                || "aegis_plated_stone".equals(p)
                || "void_sand_turf".equals(p)
                || "void_sand".equals(p)
                || "void_crystal_block".equals(p)
                || "basalt_column".equals(p)
                || "coarse_gravel".equals(p);
    }

    public static boolean isReplaceableAirOrCover(BlockState state) {
        if (state == null || state.isAir() || state.is(Blocks.SNOW) || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.FERN) || safeHasTag(state, BlockTags.REPLACEABLE)) {
            return true;
        }
        String p = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "zephyr_glass_grass".equals(p)
                || "null_fringe_tussock".equals(p)
                || "silver_needle_carpet".equals(p);
    }

    private static boolean safeHasTag(BlockState state, net.minecraft.tags.TagKey<Block> tag) {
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
        int maxY = Math.min(level.getMaxY() - 2, hintY + upSearch);
        int minY = Math.max(level.getMinY() + 1, hintY - downSearch);
        for (int y = maxY; y >= minY; y--) {
            cursor.set(x, y, z);
            BlockState below = level.getBlockState(cursor);
            if (!below.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE;
            }
            if (isNaturalAlpineGround(below)) {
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
        if (isVaultStructureBlock(cur) || cur.is(Blocks.BEDROCK)) {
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

    public static boolean tryPlaceRiftFlora(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState flora, boolean forcePlaceOnVoidStone
    ) {
        if (!sparseGarnishPass(x, y, z)) {
            return false;
        }
        return tryPlaceRiftFloraDirect(level, centerChunk, cursor, x, y, z, flora, forcePlaceOnVoidStone);
    }

    public static boolean tryPlaceRiftFloraDirect(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState flora, boolean forcePlaceOnVoidStone
    ) {
        if (!isWithinWriteWindow(centerChunk, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(x, y, z);
        if (!isReplaceableAirOrCover(level.getBlockState(cursor))) {
            return false;
        }
        if (flora.canSurvive(level, cursor)) {
            level.setBlock(cursor, flora, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return true;
        }
        if (forcePlaceOnVoidStone) {
            cursor.set(x, y - 1, z);
            if (isNaturalAlpineGround(level.getBlockState(cursor))) {
                safeSetBlock(level, centerChunk, cursor, x, y - 1, z, voidSandTurf());
                cursor.set(x, y, z);
                level.setBlock(cursor, flora, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                return true;
            }
        }
        return false;
    }
}
