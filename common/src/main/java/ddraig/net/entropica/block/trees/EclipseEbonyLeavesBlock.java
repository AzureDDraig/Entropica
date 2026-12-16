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
 * Eclipse Ebony Leaves — glossy deep mulberry-plum Diospyros ebony leaves native to
 * shadowed woods, eclipsed mangroves, dunes, and spirelands. Stays stable on wide
 * umbrella canopies without unexpected decay and drifts twilight-plum motes below.
 */
public class EclipseEbonyLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<EclipseEbonyLeavesBlock> CODEC = simpleCodec(EclipseEbonyLeavesBlock::new);

    public EclipseEbonyLeavesBlock(Properties properties) {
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
        int color = (random.nextInt(3) == 0) ? 0x85569E : 0x452A57;
        level.addParticle(new DustParticleOptions(color, 0.65F), x, y, z, 0.004D, -0.015D, 0.004D);
    }
}
