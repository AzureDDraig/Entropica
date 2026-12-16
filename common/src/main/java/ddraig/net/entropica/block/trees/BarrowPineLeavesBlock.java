package ddraig.net.entropica.block.trees;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import ddraig.net.entropica.block.trees.EchoFruitingLeavesBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Barrow Black-Pine Leaves — deep blue-black spruce needles that drape weeping barrow
 * boughs without unexpected leaf decay and gently shed dark slate-spruce needle motes.
 */
public class BarrowPineLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<BarrowPineLeavesBlock> CODEC = simpleCodec(BarrowPineLeavesBlock::new);

    public BarrowPineLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(15) != 0) {
            return;
        }
        BlockPos below = pos.below();
        if (level.getBlockState(below).isCollisionShapeFullBlock(level, below)) {
            return;
        }

        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + random.nextDouble();
        int color = (random.nextInt(4) == 0) ? 0x386064 : 0x1E383C;
        level.addParticle(new DustParticleOptions(color, 0.65F), x, y, z, 0.005D, -0.016D, 0.005D);
    }
}
