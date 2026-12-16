package ddraig.net.entropica.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Shimmerpetal ({@code entropica:shimmerpetal}) — bioluminescent crystalline lotus flower
 * attuned to ambient Materia currents. Supports placement on soil, moss, stone, and crystal geode surfaces.
 */
public class ShimmerpetalBlock extends EntropicaFlowerBlock {
    protected static final VoxelShape SHAPE = Block.box(2.5D, 0.0D, 2.5D, 13.5D, 15.0D, 13.5D);

    public ShimmerpetalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.move(state.getOffset(pos));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null
                || state.isAir()
                || !state.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(state)
                || EntropicaFloraGroundHelper.isLeavesBlock(state)
                || EntropicaFloraGroundHelper.isLogOrWoodOrPlanks(state)) {
            return false;
        }
        if (super.mayPlaceOn(state, level, pos)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.AMETHYST_BLOCK)
                || state.is(Blocks.BUDDING_AMETHYST)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.STONE)
                || state.is(Blocks.DEEPSLATE)) {
            return true;
        }
        try {
            if (state.is(BlockTags.DIRT) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.BASE_STONE_NETHER)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return state.isFaceSturdy(level, pos, Direction.UP);
    }
}
