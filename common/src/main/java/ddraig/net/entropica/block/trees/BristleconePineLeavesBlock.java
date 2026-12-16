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
 * Bristlecone Crag-Pine Leaves — hardy dusty sage-green bristlecone needle tufts that
 * remain stable on windswept banner boughs without unexpected leaf decay and gently
 * drift dry sage-green needle motes in the wind.
 */
public class BristleconePineLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<BristleconePineLeavesBlock> CODEC = simpleCodec(BristleconePineLeavesBlock::new);

    public BristleconePineLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(16) != 0) {
            return;
        }
        BlockPos below = pos.below();
        if (level.getBlockState(below).isCollisionShapeFullBlock(level, below)) {
            return;
        }

        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + random.nextDouble();
        int color = (random.nextInt(4) == 0) ? 0x9E836D : 0x47624B;
        level.addParticle(new DustParticleOptions(color, 0.65F), x, y, z, 0.022D, -0.015D, 0.008D);
    }
}
