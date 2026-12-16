package ddraig.net.entropica.block.trees;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Translucent log &amp; stripped heartwood pillar block used by Biome #50 ({@code 4.50 Astral Grove})
 * {@code Astral Wood} ({@code L1}) and {@code Constellation Wood} ({@code L2}).
 * <p>
 * Culls internal shared faces between adjacent blocks of the same translucent log/heartwood type
 * so tall glowing star-sap trunks and hollow nurse logs render seamlessly without internal grid lines.
 */
public class TranslucentRotatedPillarBlock extends RotatedPillarBlock {

    public TranslucentRotatedPillarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
        if (adjacentBlockState.is(this)) {
            return true;
        }
        return super.skipRendering(state, adjacentBlockState, side);
    }
}
