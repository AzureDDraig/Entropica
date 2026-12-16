package ddraig.net.entropica.block.biome42;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Rift-Plume Prairie Grass ({@code entropica:rift_plume_grass}) — {@code 2}-block-tall
 * swaying emerald-to-violet feathery prairie plume of {@code 4.42 Void-Touched Grasslands}
 * ({@code Light 4}). Shears drop itself; breaking yields existing {@code Void Fiber}.
 */
public class RiftPlumeGrassBlock extends DoublePlantBlock {

    protected static final VoxelShape SHAPE_LOWER = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    protected static final VoxelShape SHAPE_UPPER = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 14.0D, 14.0D);

    public RiftPlumeGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape base = state.getValue(HALF) == DoubleBlockHalf.UPPER ? SHAPE_UPPER : SHAPE_LOWER;
        return base.move(state.getOffset(pos));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("null_clover_turf".equals(path)
                || "void_stone".equals(path)
                || "pocket_glade_moss_pad".equals(path)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.ROOTED_DIRT)) {
            return true;
        }
        try {
            if (state.is(BlockTags.DIRT)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return super.mayPlaceOn(state, level, pos);
    }
}
