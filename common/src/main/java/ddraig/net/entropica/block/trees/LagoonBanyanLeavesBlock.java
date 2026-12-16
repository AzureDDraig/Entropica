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
 * Lagoon Banyan Leaves — lush, glossy tropical jade-emerald Ficus banyan leaves native
 * to Cypress Jungles, Steaming Lagoons, Thundering Bayous, and Luminous Wetlands.
 * Stays stable across wide banyan domes without unexpected decay and drifts warm jade dew motes.
 */
public class LagoonBanyanLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<LagoonBanyanLeavesBlock> CODEC = simpleCodec(LagoonBanyanLeavesBlock::new);

    public LagoonBanyanLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(14) != 0) {
            return;
        }
        BlockPos below = pos.below();
        if (level.getBlockState(below).isCollisionShapeFullBlock(level, below)) {
            return;
        }

        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + random.nextDouble();
        int color = (random.nextInt(3) == 0) ? 0x64C497 : 0x287A56;
        level.addParticle(new DustParticleOptions(color, 0.65F), x, y, z, 0.004D, -0.018D, 0.004D);
    }
}
