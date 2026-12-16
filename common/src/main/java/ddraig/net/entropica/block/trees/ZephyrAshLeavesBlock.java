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
 * Zephyr Whisper-Ash Leaves — airy, sunlit meadow-green compound Fraxinus ash leaflets native
 * to Whispering Groves, Windswept Canopies, Static Steppes, and Storm-Swept Plains. Stays stable
 * on long wind-streaming boughs without unexpected decay and drifts breezy ash-leaf motes sideways.
 */
public class ZephyrAshLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<ZephyrAshLeavesBlock> CODEC = simpleCodec(ZephyrAshLeavesBlock::new);

    public ZephyrAshLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(13) != 0) {
            return;
        }
        BlockPos below = pos.below();
        if (level.getBlockState(below).isCollisionShapeFullBlock(level, below)) {
            return;
        }

        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + random.nextDouble();
        int color = (random.nextInt(3) == 0) ? 0xD2E6BE : 0x82A36D;
        level.addParticle(new DustParticleOptions(color, 0.62F), x, y, z, 0.028D, -0.014D, 0.012D);
    }
}
