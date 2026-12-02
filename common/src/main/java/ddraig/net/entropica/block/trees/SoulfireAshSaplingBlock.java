package ddraig.net.entropica.block.trees;

import ddraig.net.entropica.worldgen.feature.trees.CandelabraSoulfireAshFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Soulfire Char-Ash Sapling — grows on both standard Overworld soil/moss AND volcanic Nether
 * substrates (Soul Sand, Soul Soil, Basalt, Smooth Basalt, Blackstone, Netherrack, Magma Block).
 */
public class SoulfireAshSaplingBlock extends SaplingBlock {
    public SoulfireAshSaplingBlock(TreeGrower treeGrower, Properties properties) {
        super(treeGrower, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos) || CandelabraSoulfireAshFeature.isVolcanicOrSoil(state);
    }
}
