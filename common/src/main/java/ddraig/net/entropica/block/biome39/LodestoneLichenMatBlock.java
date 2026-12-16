package ddraig.net.entropica.block.biome39;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Lodestone Lichen-Mat ({@code entropica:lodestone_lichen_mat}) — low 4-way crustose golden-teal
 * lichen rosette growing across steppe rocks, fulgurite outcrops, and turf ({@code Light 3}).
 */
public class LodestoneLichenMatBlock extends Block implements BonemealableBlock {

    public static final MapCodec<LodestoneLichenMatBlock> CODEC = simpleCodec(LodestoneLichenMatBlock::new);
    public static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 1.5D, 16.0D);

    public LodestoneLichenMatBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (below == null
                || below.isAir()
                || !below.getFluidState().isEmpty()
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isLeavesBlock(below)
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isIceOrSnowLayer(below)
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isLogOrWoodOrPlanks(below)) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        if ("steppe_turf_stone".equals(path)
                || "magnetic_iron_sand".equals(path)
                || "shattered_fulgurite".equals(path)
                || "fulgurite_gravel_glass".equals(path)
                || "fulgurite_block".equals(path)
                || "charged_fulgurite".equals(path)
                || "wind_sheared_fulgurite".equals(path)
                || below.is(Blocks.STONE)
                || below.is(Blocks.BASALT)
                || below.is(Blocks.TUFF)
                || below.is(Blocks.CALCITE)
                || below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.MOSS_BLOCK)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.COARSE_DIRT)) {
            return true;
        }
        try {
            if (below.is(BlockTags.DIRT)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return below.isFaceSturdy(level, belowPos, Direction.UP);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        for (int i = 0; i < 4; i++) {
            BlockPos targetPos = pos.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
            if (level.getBlockState(targetPos).isAir() && this.defaultBlockState().canSurvive(level, targetPos)) {
                level.setBlock(targetPos, this.defaultBlockState(), 2);
                return;
            }
        }
    }
}
