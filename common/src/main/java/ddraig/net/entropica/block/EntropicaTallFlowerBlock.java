package ddraig.net.entropica.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Shared 2-block tall flower base providing fitted lower-stalk and upper-bouquet hitboxes
 * (with {@code state.getOffset(pos)} support) instead of {@link net.minecraft.world.level.block.DoublePlantBlock}'s
 * unshifted {@code 16x16x16} full block cube.
 */
public class EntropicaTallFlowerBlock extends TallFlowerBlock {
    protected static final VoxelShape SHAPE_LOWER = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    protected static final VoxelShape SHAPE_UPPER = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 15.0D, 14.0D);

    public EntropicaTallFlowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape base = state.getValue(HALF) == DoubleBlockHalf.UPPER ? SHAPE_UPPER : SHAPE_LOWER;
        return base.move(state.getOffset(pos));
    }
}
