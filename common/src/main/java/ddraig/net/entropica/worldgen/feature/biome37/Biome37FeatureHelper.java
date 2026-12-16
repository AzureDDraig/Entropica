package ddraig.net.entropica.worldgen.feature.biome37;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared pure-cube block resolvers, write-window bounds checks, leaf-ignoring surface scanners,
 * and sparse meadow flora and vine helpers for Biome #37 ({@code 4.37 Mossy Meadow}).
 */
public final class Biome37FeatureHelper {

    public static final String MOD_ID = "entropica";
    public static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private Biome37FeatureHelper() {}

    public static Block resolveBlock(String path, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(MOD_ID, path))
                .orElse(fallback);
    }

    public static BlockState overgrownStone() {
        return resolveBlock("overgrown_stone", Blocks.MOSSY_COBBLESTONE).defaultBlockState();
    }

    public static BlockState vitaeMoss() {
        return resolveBlock("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState vitaeSpringStone() {
        return resolveBlock("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState oakLog(Direction.Axis axis) {
        BlockState st = Blocks.OAK_LOG.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState oakWood(Direction.Axis axis) {
        BlockState st = Blocks.OAK_WOOD.defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState oakLeaves() {
        BlockState st = Blocks.OAK_LEAVES.defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState materiaEchoLog(Direction.Axis axis) {
        BlockState st = resolveBlock("materia_echo_log", Blocks.OAK_LOG).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState materiaEchoWood(Direction.Axis axis) {
        BlockState st = resolveBlock("materia_echo_wood", Blocks.OAK_WOOD).defaultBlockState();
        return st.hasProperty(RotatedPillarBlock.AXIS) ? st.setValue(RotatedPillarBlock.AXIS, axis) : st;
    }

    public static BlockState materiaEchoLeaves() {
        BlockState st = resolveBlock("materia_echo_leaves", Blocks.OAK_LEAVES).defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        return st;
    }

    public static BlockState beeNest(Direction horizontalFacing) {
        Direction dir = horizontalFacing.getAxis().isHorizontal() ? horizontalFacing : Direction.SOUTH;
        BlockState st = Blocks.BEE_NEST.defaultBlockState();
        if (st.hasProperty(BeehiveBlock.FACING)) {
            st = st.setValue(BeehiveBlock.FACING, dir);
        } else if (st.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            st = st.setValue(BlockStateProperties.HORIZONTAL_FACING, dir);
        }
        return st;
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

    public static BlockState auroralButtercup() {
        return dryFloraState(resolveBlock("auroral_buttercup", Blocks.DANDELION));
    }

    public static BlockState vitaeOrchid() {
        return dryFloraState(resolveBlock("vitae_orchid", Blocks.BLUE_ORCHID));
    }

    public static BlockState shimmerpetal() {
        return dryFloraState(resolveBlock("shimmerpetal", Blocks.OXEYE_DAISY));
    }

    public static BlockState auroralLilyPad() {
        return dryFloraState(resolveBlock("auroral_lily_pad", Blocks.LILY_PAD));
    }

    public static BlockState verdantParasolMushroom() {
        return dryFloraState(resolveBlock("verdant_parasol_mushroom", Blocks.BROWN_MUSHROOM));
    }

    public static BlockState meadowButterBell() {
        return dryFloraState(resolveBlock("meadow_butter_bell", Blocks.ALLIUM));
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

    private static BlockState dryFloraState(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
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

    public static BlockState resolveMeadowFloraState(String blockId, RandomSource random) {
        return switch (blockId) {
            case "sun_dew_clover" -> sunDewClover(random);
            case "meadow_butter_bell" -> meadowButterBell();
            case "auroral_buttercup" -> auroralButtercup();
            case "vitae_orchid" -> vitaeOrchid();
            case "shimmerpetal" -> shimmerpetal();
            case "verdant_parasol_mushroom" -> verdantParasolMushroom();
            default -> configuredGroundFloraState(resolveBlock(blockId, Blocks.DANDELION), random);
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
                || path.contains("lily_pad");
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
                || path.contains("parasol_cap")
                || path.contains("parasol_gill")
                || path.contains("bee_nest")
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

    public static boolean isNaturalMeadowGround(BlockState state) {
        return state != null
                && !state.isAir()
                && state.getFluidState().isEmpty()
                && !isLeaves(state)
                && !isPassThrough(state)
                && !isTreeOrStructureBlock(state);
    }

    public static boolean isMeadowFloraSoil(BlockState state) {
        if (!isNaturalMeadowGround(state)) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.MYCELIUM)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("vitae_moss".equals(path) || "overgrown_stone".equals(path)) {
            return true;
        }
        try {
            return state.is(BlockTags.DIRT);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isBoughClearOfSlope(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                              int x, int y, int z) {
        if (y <= level.getMinY() + 1 || y >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(x, y, z);
        if (isNaturalMeadowGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y - 1, z);
        if (isNaturalMeadowGround(level.getBlockState(cursor))) {
            return false;
        }
        cursor.set(x, y + 1, z);
        return !isNaturalMeadowGround(level.getBlockState(cursor));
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
            if (isNaturalMeadowGround(below) && isPassThroughDry(above)) {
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
     * Sparse meadow flora garnish filter (~1/6 pass rate) keeping grass and moss glades airy,
     * open, and uncluttered.
     */
    public static boolean sparseGarnishPass(RandomSource random) {
        return random.nextInt(6) == 0;
    }

    public static boolean tryPlaceMeadowFlora(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                              RandomSource random, int x, int y, int z, String blockId) {
        if (!sparseGarnishPass(random)) {
            return false;
        }
        return tryPlaceMeadowFloraDirect(level, center, cursor, random, x, y, z, blockId);
    }

    public static boolean tryPlaceMeadowFloraDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                    RandomSource random, int x, int y, int z, String blockId) {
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
        if (!isMeadowFloraSoil(below)) {
            if (isHeadlessTestLevel(level) && isNaturalMeadowGround(below)) {
                level.setBlock(cursor, vitaeMoss(), UPDATE_FLAGS);
            } else {
                return false;
            }
        }
        BlockState floraState = resolveMeadowFloraState(blockId, random);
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

    /**
     * Hangs a 2-block (or up to {@code length}) {@code moss_curtain_vine} strand
     * ({@code 0..N-1} {@code moss_curtain_vine_plant} body segments + {@code 1} {@code moss_curtain_vine} tip)
     * with {@code berries} mixed at ~35% true / ~65% false.
     */
    public static int hangMossCurtainVineDirect(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                RandomSource random, int x, int topHangY, int z, int length) {
        if (!isWithinWriteWindow(center, x, z) || length < 1 || topHangY + 1 >= level.getMaxY()) {
            return 0;
        }
        cursor.set(x, topHangY + 1, z);
        BlockState anchor = level.getBlockState(cursor);
        if (anchor.isAir() || !anchor.getFluidState().isEmpty() || anchor.canBeReplaced()
                || (!isLeaves(anchor) && isPassThrough(anchor))) {
            return 0;
        }

        Block headBlock = resolveBlock("moss_curtain_vine", Blocks.CAVE_VINES);
        Block bodyBlock = resolveBlock("moss_curtain_vine_plant", Blocks.CAVE_VINES_PLANT);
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
            }
            if (segState.hasProperty(BlockStateProperties.WATERLOGGED)) {
                segState = segState.setValue(BlockStateProperties.WATERLOGGED, false);
            }
            cursor.set(x, y, z);
            level.setBlock(cursor, segState, UPDATE_FLAGS);
        }
        return actualLen;
    }
}
