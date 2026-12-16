package ddraig.net.entropica.block.trees;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Standard non-decaying Entropica custom tree leaf block with a very rare chance to
 * sprout a hanging {@code entropica:materia_echo_fruit} bud beneath an open bough.
 */
public class EchoFruitingLeavesBlock extends Block {
    public static final MapCodec<EchoFruitingLeavesBlock> CODEC = simpleCodec(EchoFruitingLeavesBlock::new);

    public EchoFruitingLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        EchoFruitingLeavesHelper.tryRareRandomTickEchoFruit(level, pos, random);
    }
}
