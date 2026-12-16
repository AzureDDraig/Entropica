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
 * Sepulcher Weeping-Yew Leaves — trailing dark churchyard yew strands dotted with ruby
 * yew aril berries. Stays stable on long hanging weeping curtains without unexpected
 * decay and gently drifts dark yew needles and occasional crimson berry motes below.
 */
public class SepulcherYewLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<SepulcherYewLeavesBlock> CODEC = simpleCodec(SepulcherYewLeavesBlock::new);

    public SepulcherYewLeavesBlock(Properties properties) {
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
        int color = (random.nextInt(5) == 0) ? 0xC94A4A : 0x32543F;
        level.addParticle(new DustParticleOptions(color, 0.65F), x, y, z, 0.004D, -0.016D, 0.004D);
    }
}
