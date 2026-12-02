package ddraig.net.entropica.block.trees;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Plantable Spore-Biome Mushroom that supports both {@code 1x1} single-mushroom and {@code 2x2}
 * mega-mushroom bone-meal growth via {@link TreeGrower}, while thriving on woodland soil, moss,
 * mycelium, podzol, mud, sand/dune substrates, and cavern/chasm stone.
 */
public class SporeGiantMushroomPlantBlock extends SaplingBlock {
    private static final VoxelShape MUSHROOM_SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D);

    public SporeGiantMushroomPlantBlock(TreeGrower grower, Properties properties) {
        super(grower, properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return MUSHROOM_SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (super.mayPlaceOn(state, level, pos)
                || state.is(BlockTags.MUSHROOM_GROW_BLOCK)
                || state.is(BlockTags.DIRT)
                || state.is(BlockTags.SAND)
                || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(Blocks.MUD)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.MOSS_BLOCK)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (key != null && "entropica".equals(key.getNamespace())) {
            String path = key.getPath();
            return path.contains("moss")
                    || path.contains("loam")
                    || path.contains("peat")
                    || path.contains("silt")
                    || path.contains("mud")
                    || path.contains("sand")
                    || path.contains("stone")
                    || path.contains("sludge")
                    || path.contains("myceli");
        }
        return false;
    }
}
