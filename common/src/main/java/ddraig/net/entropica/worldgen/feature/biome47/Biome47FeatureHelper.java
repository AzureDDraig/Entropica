package ddraig.net.entropica.worldgen.feature.biome47;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.Optional;

/**
 * Shared worldgen helper for Biome #47 ({@code 4.47 Amber Glade}, {@code entropica:amber_glade}).
 * Enforces safe 3x3 chunk write-window clamping, strict natural ground-only anti-stacking tree checks,
 * watertight clear-water warm Amber Springs, and zero custom fluid / zero bloat block reuse.
 */
public final class Biome47FeatureHelper {

    public static final int UPDATE_FLAGS = Biome46FeatureHelper.UPDATE_FLAGS;

    private Biome47FeatureHelper() {
    }

    public static Block resolveBlock(String path, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path);
        Optional<Block> opt = BuiltInRegistries.BLOCK.getOptional(id);
        if (opt.isPresent() && opt.get() != Blocks.AIR) {
            return opt.get();
        }
        return fallback;
    }

    public static BlockState amberLog(Direction.Axis axis) {
        BlockState st = resolveBlock("amber_log", Blocks.OAK_LOG).defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            st = st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return st;
    }

    public static BlockState aureatePearLog(Direction.Axis axis) {
        BlockState st = resolveBlock("aureate_pear_log", Blocks.OAK_LOG).defaultBlockState();
        if (st.hasProperty(RotatedPillarBlock.AXIS)) {
            st = st.setValue(RotatedPillarBlock.AXIS, axis);
        }
        return st;
    }

    public static BlockState naturalLeaves(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(LeavesBlock.PERSISTENT)) {
            st = st.setValue(LeavesBlock.PERSISTENT, false);
        }
        if (st.hasProperty(LeavesBlock.DISTANCE)) {
            st = st.setValue(LeavesBlock.DISTANCE, 1);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static BlockState amberCanopyLeaf(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 12) {
            return naturalLeaves(resolveBlock("glazed_amber_leaves", Blocks.OAK_LEAVES));
        }
        if (roll < 26) {
            return naturalLeaves(resolveBlock("aureate_pear_leaves", Blocks.OAK_LEAVES));
        }
        return naturalLeaves(resolveBlock("amber_leaves", Blocks.OAK_LEAVES));
    }

    public static BlockState copseCanopyLeaf(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 42) {
            return naturalLeaves(resolveBlock("aureate_pear_leaves", Blocks.OAK_LEAVES));
        }
        if (roll < 78) {
            return naturalLeaves(resolveBlock("amber_leaves", Blocks.OAK_LEAVES));
        }
        return naturalLeaves(Blocks.OAK_LEAVES);
    }

    public static BlockState vitaeSpringStone() {
        return resolveBlock("vitae_spring_stone", Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState overgrownStone() {
        return resolveBlock("overgrown_stone", Blocks.MOSSY_COBBLESTONE).defaultBlockState();
    }

    public static BlockState overgrownStoneSlab() {
        return bottomDrySlab(resolveBlock("overgrown_stone_slab", Blocks.MOSSY_COBBLESTONE_SLAB));
    }

    public static BlockState overgrownAureateCalcite() {
        return resolveBlock("overgrown_aureate_calcite", Blocks.CALCITE).defaultBlockState();
    }

    public static BlockState vitaeMoss() {
        return resolveBlock("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
    }

    public static BlockState vitaeMossSlab() {
        return bottomDrySlab(resolveBlock("vitae_moss_slab", Blocks.MOSS_CARPET));
    }

    public static BlockState amberResinBlock() {
        return resolveBlock("amber_resin_block", Blocks.HONEYCOMB_BLOCK).defaultBlockState();
    }

    public static BlockState amberTearOrchid() {
        return resolveBlock("amber_tear_orchid", Blocks.ORANGE_TULIP).defaultBlockState();
    }

    public static BlockState amberNectarBlossom() {
        return resolveBlock("amber_nectar_blossom", Blocks.ORANGE_TULIP).defaultBlockState();
    }

    public static BlockState meadowButterBell() {
        return resolveBlock("meadow_butter_bell", Blocks.DANDELION).defaultBlockState();
    }

    public static BlockState mistVeilMarshmallow() {
        return resolveBlock("mist_veil_marshmallow", Blocks.LILY_PAD).defaultBlockState();
    }

    public static BlockState amberSundew() {
        return resolveBlock("amber_sundew", Blocks.ORANGE_TULIP).defaultBlockState();
    }

    public static BlockState sunDewClover() {
        return resolveBlock("sun_dew_clover", Blocks.SHORT_GRASS).defaultBlockState();
    }

    private static BlockState bottomDrySlab(Block block) {
        BlockState st = block.defaultBlockState();
        if (st.hasProperty(SlabBlock.TYPE)) {
            st = st.setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        }
        if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
            st = st.setValue(BlockStateProperties.WATERLOGGED, false);
        }
        return st;
    }

    public static boolean setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos pos, BlockState state) {
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, pos.getX(), pos.getZ())) {
            return false;
        }
        if (pos.getY() <= level.getMinY() + 1 || pos.getY() >= level.getMaxY() - 1) {
            return false;
        }
        level.setBlock(pos, state, UPDATE_FLAGS);
        return true;
    }

    public static boolean isAmberGladeGround(BlockState state) {
        if (Biome46FeatureHelper.isStrictTreeNaturalGround(state)) {
            return true;
        }
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "vitae_spring_stone".equals(path);
    }

    public static int findGroundY(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor, int x, int refY, int z) {
        if (!Biome46FeatureHelper.isWithinReadWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int top = Math.min(level.getMaxY() - 3, refY + 4);
        int bot = Math.max(level.getMinY() + 2, refY - 6);
        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            BlockState g = level.getBlockState(cursor);
            if (!g.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE;
            }
            if (Biome46FeatureHelper.isCanopyOrTrunkBlock(g)) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (isAmberGladeGround(g) && Biome46FeatureHelper.isDryReplaceable(above)) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static boolean tryPlaceGladePlant(WorldGenLevel level, ChunkPos center, BlockPos pos, BlockState plantState) {
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, pos.getX(), pos.getZ())) {
            return false;
        }
        BlockState cur = level.getBlockState(pos);
        BlockState below = level.getBlockState(pos.below());
        if (!Biome46FeatureHelper.isDryReplaceable(cur) || !isAmberGladeGround(below)) {
            return false;
        }
        if (plantState.canSurvive(level, pos)) {
            return setBlockSafe(level, center, pos, plantState);
        }
        return false;
    }

    public static void tryAttachGoldenLichen(WorldGenLevel level, ChunkPos center, BlockPos trunkPos, Direction face) {
        BlockPos target = trunkPos.relative(face);
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, target.getX(), target.getZ())) {
            return;
        }
        if (!level.getBlockState(target).isAir()) {
            return;
        }
        Block lichen = resolveBlock("golden_lichen", Blocks.GLOW_LICHEN);
        BlockState st = lichen.defaultBlockState();
        BooleanProperty prop = MultifaceBlock.getFaceProperty(face.getOpposite());
        if (st.hasProperty(prop)) {
            st = st.setValue(prop, true);
            if (st.canSurvive(level, target)) {
                setBlockSafe(level, center, target, st);
            }
        }
    }
}
