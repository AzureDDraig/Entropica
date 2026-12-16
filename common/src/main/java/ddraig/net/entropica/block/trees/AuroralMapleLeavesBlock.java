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
 * Auroral Prism-Maple Leaves — palmately-lobed seafoam-teal and blush-coral maple leaves
 * that shimmer gently (Light 2) in auroral groves and shimmering glades without unexpected
 * decay and drift alternating seafoam and coral maple motes below.
 */
public class AuroralMapleLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<AuroralMapleLeavesBlock> CODEC = simpleCodec(AuroralMapleLeavesBlock::new);

    public AuroralMapleLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(11) != 0) {
            return;
        }
        BlockPos below = pos.below();
        if (level.getBlockState(below).isCollisionShapeFullBlock(level, below)) {
            return;
        }

        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + random.nextDouble();
        int color = random.nextBoolean() ? 0x59A39B : 0xE0938B;
        level.addParticle(new DustParticleOptions(color, 0.72F), x, y, z, 0.008D, -0.015D, 0.008D);
    }
}
