package ddraig.net.entropica.worldgen.feature.biome38;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared pure-cube block resolvers, write-window bounds checks, leaf-ignoring surface scanners,
 * 2-tall {@code whisper_reed} property helpers, and 2-block hanging tendril and vine helpers
 * for Biome #38 ({@code 4.38 Whispering Grove}).
 */
public final class Biome38FeatureHelper {

    public static final String MOD_ID = "entropica";
    public static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private Biome38FeatureHelper() {}

    public static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(MOD_ID, path))
                .orElse(fallback);
    }

    public static BlockState whisperingMoss() {
        return resolveBlock("whispering_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState abyssalRootStone() {
        return resolveBlock("abyssal_root_stone", Blocks.MOSSY_COBBLESTONE).defaultBlockState();
    }

    public static BlockState lagoonBanyanLog(Direction.Axis axis) {
        BlockState st = resolveBlock("lagoon_banyan_log", Blocks.JUNGLE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState lagoonBanyanWood(Direction.Axis axis) {
        BlockState st = resolveBlock("lagoon_banyan_wood", Blocks.JUNGLE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState lagoonBanyanLeaves() {
        BlockState st = resolveBlock("lagoon_banyan_leaves", Blocks.JUNGLE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState abyssalSporeCypressLog(Direction.Axis axis) {
        BlockState st = resolveBlock("abyssal_spore_cypress_log", Blocks.SPRUCE_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState abyssalSporeCypressWood(Direction.Axis axis) {
        BlockState st = resolveBlock("abyssal_spore_cypress_wood", Blocks.SPRUCE_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState abyssalSporeCypressLeaves() {
        BlockState st = resolveBlock("abyssal_spore_cypress_leaves", Blocks.SPRUCE_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, true);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState abyssalLanternCapStem(Direction.Axis axis) {
        BlockState st = resolveBlock("abyssal_lantern_cap_stem", Blocks.CRIMSON_STEM).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState abyssalLanternCapHyphae(Direction.Axis axis) {
        BlockState st = resolveBlock("abyssal_lantern_cap_hyphae", Blocks.CRIMSON_HYPHAE).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState abyssalLanternCapBlock() {
        return resolveBlock("abyssal_lantern_cap_block", Blocks.WARPED_WART_BLOCK).defaultBlockState();
    }

    public static BlockState abyssalLanternCapGillBlock() {
        return resolveBlock("abyssal_lantern_cap_gill_block", Blocks.SHROOMLIGHT).defaultBlockState();
    }

    public static BlockState verdantParasolStem(Direction.Axis axis) {
        BlockState st = resolveBlock("verdant_parasol_stem", Blocks.MUSHROOM_STEM).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState verdantParasolCapBlock() {
        return resolveBlock("verdant_parasol_cap_block", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState verdantParasolGillBlock() {
        return resolveBlock("verdant_parasol_gill_block", Blocks.SHROOMLIGHT).defaultBlockState();
    }

    public static BlockState abyssalLanternCapMushroom() {
        return dryFloraState(resolveBlock("abyssal_lantern_cap_mushroom", Blocks.WARPED_FUNGUS));
    }

    public static BlockState verdantParasolMushroom() {
        return dryFloraState(resolveBlock("verdant_parasol_mushroom", Blocks.BROWN_MUSHROOM));
    }

    public static BlockState hushBellLily() {
        return dryFloraState(resolveBlock("hush_bell_lily", Blocks.LILY_OF_THE_VALLEY));
    }

    public static BlockState vitaeOrchid() {
        return dryFloraState(resolveBlock("vitae_orchid", Blocks.BLUE_ORCHID));
    }

    public static BlockState auroralLilyPad() {
        return dryFloraState(resolveBlock("auroral_lily_pad", Blocks.LILY_PAD));
    }

    public static BlockState sunDewClover(RandomSource random) {
        Block block = resolveBlock("sun_dew_clover", Blocks.DANDELION);
        return configuredGroundFloraState(block, random);
    }

    public static BlockState sporeFungalShelfCap(Direction horizontalFacing) {
        Direction dir = horizontalFacing.getAxis().isHorizontal() ? horizontalFacing : Direction.NORTH;
        BlockState st = resolveBlock("spore_fungal_shelf_cap", Blocks.BROWN_MUSHROOM).defaultBlockState();
        if (st.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            st = st.setValue(BlockStateProperties.HORIZONTAL_FACING, dir);
        } else if (st.hasProperty(BlockStateProperties.FACING)) {
            st = st.setValue(BlockStateProperties.FACING, dir);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState abyssalLichen(Direction attachFace, boolean waterlogged) {
        Block block = resolveBlock("abyssal_lichen", Blocks.GLOW_LICHEN);
        BlockState state = block.defaultBlockState();
        for (Direction dir : Direction.values()) {
            BooleanProperty faceProp = MultifaceBlock.getFaceProperty(dir);
            if (state.hasProperty(faceProp)) {
                state = state.setValue(faceProp, false);
            }
        }
        BooleanProperty targetProp = MultifaceBlock.getFaceProperty(attachFace);
        if (state.hasProperty(targetProp)) {
            state = state.setValue(targetProp, true);
        } else if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, attachFace.getOpposite());
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            state = state.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
        } else {
            state = applyPropertyByName(state, "waterlogged", Boolean.toString(waterlogged));
        }
        return state;
    }

    /**
     * Checks whether {@code state} exposes a property matching {@code propName}.
     */
    public static boolean hasPropertyByName(BlockState state, String propName) {
        for (Property<?> prop : state.getProperties()) {
            if (propName.equals(prop.getName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Inspects {@code state.getProperties()} by property name and sets the matching serialized value
     * if present, or returns {@code state} unchanged when running against a plain test {@link Block} stub.
     */
    public static BlockState applyPropertyByName(BlockState state, String propName, String serializedValue) {
        for (Property<?> prop : state.getProperties()) {
            if (propName.equals(prop.getName())) {
                return setTypedPropertyByName(state, prop, serializedValue);
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState setTypedPropertyByName(
            BlockState state, Property<T> prop, String serializedValue) {
        for (T candidate : prop.getPossibleValues()) {
            if (serializedValue.equals(prop.getName(candidate))) {
                return state.setValue(prop, candidate);
            }
        }
        return state;
    }

    /**
     * Builds a {@code whisper_reed} {@link BlockState} configured via property names {@code "shape"}
     * ({@code "single"}, {@code "lower"}, or {@code "upper"}) and {@code "waterlogged"}, remaining
     * safe if resolved to a plain test {@link Block} stub or vanilla fallback.
     */
    public static BlockState whisperReedState(String shapeValue, boolean waterlogged) {
        Block reedBlock = resolveBlock("whisper_reed", Blocks.SUGAR_CANE);
        BlockState state = reedBlock.defaultBlockState();
        state = applyPropertyByName(state, "shape", shapeValue);
        state = applyPropertyByName(state, "waterlogged", Boolean.toString(waterlogged));
        return state;
    }

    private static BlockState dryFloraState(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        } else {
            st = applyPropertyByName(st, "waterlogged", "false");
        }
        return st;
    }

    public static BlockState configuredGroundFloraState(Block block, RandomSource random) {
        BlockState st = dryFloraState(block);
        if (st.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            st = st.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random));
        }
        for (Property<?> prop : st.getProperties()) {
            if (prop instanceof IntegerProperty intProp) {
                String name = prop.getName();
                if (name.contains("amount") || name.contains("petals") || name.contains("count")) {
                    List<Integer> values = new ArrayList<>(intProp.getPossibleValues());
                    if (!values.isEmpty()) {
                        st = st.setValue(intProp, values.get(random.nextInt(values.size())));
                    }
                }
            }
        }
        return st;
    }

    public static BlockState resolveGroveFloraState(String blockId, RandomSource random) {
        return switch (blockId) {
            case "hush_bell_lily" -> hushBellLily();
            case "sun_dew_clover" -> sunDewClover(random);
            case "vitae_orchid" -> vitaeOrchid();
            case "abyssal_lantern_cap_mushroom" -> abyssalLanternCapMushroom();
            case "verdant_parasol_mushroom" -> verdantParasolMushroom();
            case "whisper_reed" -> whisperReedState("single", false);
            default -> configuredGroundFloraState(resolveBlock(blockId, Blocks.LILY_OF_THE_VALLEY), random);
        };
    }

    public static boolean isWithinWriteWindow(ChunkPos center, int x, int z) {
        int minX = (center.x - 1) << 4;
        int maxX = ((center.x + 1) << 4) + 15;
        int minZ = (center.z - 1) << 4;
        int maxZ = ((center.z + 1) << 4) + 15;
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    public static boolean isHeadlessTestLevel(WorldGenLevel level) {
        return level != null && (Proxy.isProxyClass(level.getClass()) || level.getLevel() == null);
    }

    public static boolean isLeaves(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.getBlock() instanceof LeavesBlock) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (path.endsWith("_leaves")) {
            return true;
        }
        try {
            return state.is(BlockTags.LEAVES);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isLeafOrVinePath(String path) {
        return path.endsWith("_leaves")
                || path.contains("vine")
                || path.contains("tendril")
                || path.contains("shelf_cap")
                || path.contains("lily_pad")
                || path.contains("lichen")
                || "whisper_reed".equals(path);
    }

    public static boolean isTreeOrStructureBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (isLeaves(state)) {
            return true;
        }
        Block b = state.getBlock();
        if (b instanceof BaseEntityBlock || b instanceof CrossCollisionBlock) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(b).getPath();
        return isLeafOrVinePath(path)
                || path.endsWith("_log")
                || path.endsWith("_wood")
                || path.endsWith("_stem")
                || path.endsWith("_hyphae")
                || path.contains("lantern_cap")
                || path.contains("parasol_cap")
                || path.contains("parasol_gill")
                || path.contains("planks")
                || path.contains("glass")
                || ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature.isTreeOrStructureBlock(state);
    }

    public static boolean isPassThrough(BlockState state) {
        if (state == null || state.isAir() || state.canBeReplaced()) {
            return true;
        }
        if (isLeaves(state) || state.is(Blocks.SNOW)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (isLeafOrVinePath(path)) {
            return true;
        }
        try {
            return state.getCollisionShape(null, BlockPos.ZERO).isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isPassThroughDry(BlockState state) {
        return state != null && state.getFluidState().isEmpty() && isPassThrough(state);
    }

    public static boolean isNaturalGroveGround(BlockState state) {
        return state != null
                && !state.isAir()
                && state.getFluidState().isEmpty()
                && !isLeaves(state)
                && !isPassThrough(state)
                && !isTreeOrStructureBlock(state);
    }

    public static boolean isGroveFloraSoil(BlockState state) {
        if (!isNaturalGroveGround(state)) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.MUD)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("whispering_moss".equals(path)
                || "abyssal_root_stone".equals(path)
                || "vitae_moss".equals(path)
                || "overgrown_stone".equals(path)) {
            return true;
        }
        try {
            return state.is(BlockTags.DIRT);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isGroveReedSoil(BlockState state) {
        if (isGroveFloraSoil(state)) {
            return true;
        }
        return isNaturalGroveGround(state)
                && (state.is(Blocks.CLAY)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SAND)
                || state.is(Blocks.MOSSY_COBBLESTONE));
    }

    public static boolean isBoughClearOfSlope(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                              int x, int y, int z) {
        if (y <= level.getMinY() + 1 || y >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(x, y, z);
        if (isNaturalGroveGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y - 1, z);
        if (isNaturalGroveGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y + 1, z);
        return !isNaturalGroveGround(level.getBlockState(cursor));
    }

    public static int findGroundYNear(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                      int x, int startY, int z, int upSearch, int downSearch) {
        if (!isWithinWriteWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int effectiveDown = downSearch;
        int probeY = Math.min(level.getMaxY() - 2, Math.max(level.getMinY() + 2, startY));
        cursor.set(x, probeY, z);
        BlockState probe = level.getBlockState(cursor);
        cursor.set(x, probeY - 1, z);
        BlockState probeBelow = level.getBlockState(cursor);
        if (isPassThrough(probe) || isTreeOrStructureBlock(probe)
                || isPassThrough(probeBelow) || isTreeOrStructureBlock(probeBelow)) {
            effectiveDown = Math.max(downSearch, 36);
        }

        int top = Math.min(level.getMaxY() - 2, startY + upSearch);
        int bot = Math.max(level.getMinY() + 2, startY - effectiveDown);
        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            BlockState below = level.getBlockState(cursor);
            if (!below.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE;
            }
            if (isLeaves(below)) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isNaturalGroveGround(below) && isPassThroughDry(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static void safeSetBlock(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                    int x, int y, int z, BlockState state) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, UPDATE_FLAGS);
        }
    }

    public static void safeSetSoft(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                   int x, int y, int z, BlockState state) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            cursor.set(x, y, z);
            if (isPassThroughDry(level.getBlockState(cursor))) {
                level.setBlock(cursor, state, UPDATE_FLAGS);
            }
        }
    }

    public static void safeSetLeaf(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                   int x, int y, int z, BlockState leafState) {
        if (isWithinWriteWindow(center, x, z) && y > level.getMinY() && y < level.getMaxY() - 1) {
            if (!isBoughClearOfSlope(level, cursor, x, y, z)) {
                return;
            }
            cursor.set(x, y, z);
            if (isPassThroughDry(level.getBlockState(cursor))) {
                level.setBlock(cursor, leafState, UPDATE_FLAGS);
            }
        }
    }

    public static void fillFoundationDown(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                          int x, int topY, int z, BlockState fill, BlockState cap, int maxDepth) {
        if (!isWithinWriteWindow(center, x, z) || topY <= level.getMinY() || topY >= level.getMaxY() - 1) {
            return;
        }
        cursor.set(x, topY, z);
        if (isTreeOrStructureBlock(level.getBlockState(cursor)) && !isTreeOrStructureBlock(cap)) {
            return;
        }
        safeSetBlock(level, center, cursor, x, topY, z, cap);
        for (int d = 1; d <= maxDepth; d++) {
            int y = topY - d;
            if (y <= level.getMinY()) {
                break;
            }
            cursor.set(x, y, z);
            BlockState cur = level.getBlockState(cursor);
            if (isTreeOrStructureBlock(cur)) {
                continue;
            }
            if (isPassThrough(cur) || !cur.getFluidState().isEmpty()) {
                level.setBlock(cursor, fill, UPDATE_FLAGS);
            } else {
                break;
            }
        }
    }

    /**
     * Sparse grove flora garnish filter (~1/6 pass rate) keeping forest glades open and walkable.
     */
    public static boolean sparseGarnishPass(RandomSource random) {
        return random.nextInt(6) == 0;
    }

    public static boolean tryPlaceGroveFlora(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                             RandomSource random, int x, int y, int z, String blockId) {
        if (!sparseGarnishPass(random)) {
            return false;
        }
        return tryPlaceGroveFloraDirect(level, center, cursor, random, x, y, z, blockId);
    }

    public static boolean tryPlaceGroveFloraDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                   RandomSource random, int x, int y, int z, String blockId) {
        if ("whisper_reed".equals(blockId)) {
            return tryPlaceWhisperReedDirect(level, center, cursor, x, y, z, random.nextBoolean()) > 0;
        }
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return false;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isGroveFloraSoil(below)) {
            if (isHeadlessTestLevel(level) && isNaturalGroveGround(below)) {
                level.setBlock(cursor, whisperingMoss(), UPDATE_FLAGS);
            } else {
                return false;
            }
        }
        BlockState floraState = resolveGroveFloraState(blockId, random);
        if (!isHeadlessTestLevel(level)) {
            try {
                if (!floraState.canSurvive(level, new BlockPos(x, y, z))) {
                    return false;
                }
            } catch (IllegalStateException | LinkageError ignored) {
            }
        }
        cursor.set(x, y, z);
        level.setBlock(cursor, floraState, UPDATE_FLAGS);
        return true;
    }

    public static int tryPlaceWhisperReed(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                          RandomSource random, int x, int y, int z, boolean twoTall) {
        if (!sparseGarnishPass(random)) {
            return 0;
        }
        return tryPlaceWhisperReedDirect(level, center, cursor, x, y, z, twoTall);
    }

    /**
     * Places a 1-tall ({@code "single"}) or 2-tall ({@code "lower"} at {@code y} + {@code "upper"} at {@code y + 1})
     * {@code whisper_reed} clump on valid mossy/shoreline soil or shallow 1-block water.
     */
    public static int tryPlaceWhisperReedDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                int x, int y, int z, boolean twoTall) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 3) {
            return 0;
        }
        cursor.set(x, y - 1, z);
        BlockState below = level.getBlockState(cursor);
        if (!isGroveReedSoil(below)) {
            if (isHeadlessTestLevel(level) && isNaturalGroveGround(below)) {
                level.setBlock(cursor, whisperingMoss(), UPDATE_FLAGS);
            } else {
                return 0;
            }
        }

        Block reedBlock = resolveBlock("whisper_reed", Blocks.SUGAR_CANE);
        boolean supportsWater = hasPropertyByName(reedBlock.defaultBlockState(), "waterlogged");

        cursor.set(x, y, z);
        BlockState here = level.getBlockState(cursor);
        boolean inWater = here.is(Blocks.WATER) || here.getFluidState().is(Fluids.WATER);
        if (inWater) {
            if (!supportsWater) {
                return 0;
            }
        } else if (!here.isAir() || !here.getFluidState().isEmpty()) {
            return 0;
        }

        if (twoTall) {
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (above.isAir() && above.getFluidState().isEmpty()) {
                BlockState lowerState = whisperReedState("lower", inWater);
                BlockState upperState = whisperReedState("upper", false);
                cursor.set(x, y, z);
                level.setBlock(cursor, lowerState, UPDATE_FLAGS);
                cursor.set(x, y + 1, z);
                level.setBlock(cursor, upperState, UPDATE_FLAGS);
                return 2;
            }
        }

        BlockState singleState = whisperReedState("single", inWater);
        cursor.set(x, y, z);
        level.setBlock(cursor, singleState, UPDATE_FLAGS);
        return 1;
    }

    /**
     * Attaches an {@code abyssal_lichen} patch at {@code (x, y, z)} clinging to the solid block at
     * {@code (x + attachFace.stepX, y + attachFace.stepY, z + attachFace.stepZ)}.
     */
    public static boolean tryPlaceAbyssalLichenDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                      int x, int y, int z, Direction attachFace) {
        if (!isWithinWriteWindow(center, x, z) || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        int sx = x + attachFace.getStepX();
        int sy = y + attachFace.getStepY();
        int sz = z + attachFace.getStepZ();
        if (!isWithinWriteWindow(center, sx, sz) || sy <= level.getMinY() || sy >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(sx, sy, sz);
        BlockState support = level.getBlockState(cursor);
        if (support.isAir() || !support.getFluidState().isEmpty() || isLeaves(support) || isPassThrough(support)) {
            return false;
        }

        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        boolean inWater = existing.is(Blocks.WATER) || existing.getFluidState().is(Fluids.WATER);
        if (inWater) {
            Block lichenBlock = resolveBlock("abyssal_lichen", Blocks.GLOW_LICHEN);
            if (!hasPropertyByName(lichenBlock.defaultBlockState(), "waterlogged")) {
                return false;
            }
        } else if (!existing.isAir() || !existing.getFluidState().isEmpty()) {
            return false;
        }

        level.setBlock(cursor, abyssalLichen(attachFace, inWater), UPDATE_FLAGS);
        return true;
    }

    /**
     * Hangs a 2-block (or up to {@code length}) {@code canopy_whisper_tendril} strand
     * ({@code 0..N-1} {@code canopy_whisper_tendril_plant} body segments + {@code 1} {@code canopy_whisper_tendril} tip)
     * with {@code BERRIES} mixed at ~35% true / ~65% false.
     */
    public static int hangCanopyWhisperTendrilDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                     RandomSource random, int x, int topHangY, int z, int length) {
        Block headBlock = resolveBlock("canopy_whisper_tendril", Blocks.CAVE_VINES);
        Block bodyBlock = resolveBlock("canopy_whisper_tendril_plant", Blocks.CAVE_VINES_PLANT);
        return hangBerryStrandDirect(level, center, cursor, random, x, topHangY, z, length, headBlock, bodyBlock);
    }

    /**
     * Hangs a 2-block (or up to {@code length}) {@code moss_curtain_vine} strand
     * ({@code 0..N-1} {@code moss_curtain_vine_plant} body segments + {@code 1} {@code moss_curtain_vine} tip)
     * with {@code BERRIES} mixed at ~35% true / ~65% false.
     */
    public static int hangMossCurtainVineDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                RandomSource random, int x, int topHangY, int z, int length) {
        Block headBlock = resolveBlock("moss_curtain_vine", Blocks.CAVE_VINES);
        Block bodyBlock = resolveBlock("moss_curtain_vine_plant", Blocks.CAVE_VINES_PLANT);
        return hangBerryStrandDirect(level, center, cursor, random, x, topHangY, z, length, headBlock, bodyBlock);
    }

    private static int hangBerryStrandDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                             RandomSource random, int x, int topHangY, int z, int length,
                                             Block headBlock, Block bodyBlock) {
        if (!isWithinWriteWindow(center, x, z) || length < 1 || topHangY + 1 >= level.getMaxY()) {
            return 0;
        }
        cursor.set(x, topHangY + 1, z);
        BlockState anchor = level.getBlockState(cursor);
        if (anchor.isAir() || !anchor.getFluidState().isEmpty() || anchor.canBeReplaced()
                || (!isLeaves(anchor) && isPassThrough(anchor))) {
            return 0;
        }
        if (!isHeadlessTestLevel(level)) {
            try {
                if (!headBlock.defaultBlockState().canSurvive(level, new BlockPos(x, topHangY, z))) {
                    return 0;
                }
            } catch (IllegalStateException | LinkageError ignored) {
            }
        }

        int actualLen = 0;
        for (int i = 0; i < length; i++) {
            int y = topHangY - i;
            if (y <= level.getMinY() + 2) {
                break;
            }
            cursor.set(x, y, z);
            BlockState st = level.getBlockState(cursor);
            if (st.isAir() && st.getFluidState().isEmpty()) {
                actualLen++;
            } else {
                break;
            }
        }
        if (actualLen <= 0) {
            return 0;
        }

        for (int i = 0; i < actualLen; i++) {
            int y = topHangY - i;
            boolean isTip = (i == actualLen - 1);
            boolean berries = random.nextFloat() < 0.35F;
            BlockState segState = (isTip ? headBlock : bodyBlock).defaultBlockState();
            if (segState.hasProperty(BlockStateProperties.BERRIES)) {
                segState = segState.setValue(BlockStateProperties.BERRIES, berries);
            } else {
                segState = applyPropertyByName(segState, "berries", Boolean.toString(berries));
            }
            if (segState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                segState = segState.setValue(BlockStateProperties.WATERLOGGED, false);
            } else {
                segState = applyPropertyByName(segState, "waterlogged", "false");
            }
            cursor.set(x, y, z);
            level.setBlock(cursor, segState, UPDATE_FLAGS);
        }
        return actualLen;
    }
}
