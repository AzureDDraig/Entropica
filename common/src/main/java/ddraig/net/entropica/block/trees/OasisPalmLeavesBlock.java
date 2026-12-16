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
 * Oasis Fan-Palm Leaves — sunlit oasis-green pleated fan-palm fronds native to
 * Glassified Steppes, Luminous Dunes, Vapor Dunes, Overgrowth Dunes, and Amber Mangroves.
 * Stays stable along long arching palm fronds without unexpected decay and drifts warm sunlit pollen motes.
 */
public class OasisPalmLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<OasisPalmLeavesBlock> CODEC = simpleCodec(OasisPalmLeavesBlock::new);

    public OasisPalmLeavesBlock(Properties properties) {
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
        int color = (random.nextInt(3) == 0) ? 0xA6DB70 : 0x56943B;
        level.addParticle(new DustParticleOptions(color, 0.62F), x, y, z, 0.008D, -0.015D, 0.006D);
    }
}
