package ddraig.net.entropica.block.trees;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Blight-Thorn Hawthorn Leaves — lichen-dusted olive-moss hawthorn foliage native to
 * blighted orchards, sludge mires, and dry scrublands. Stays stable on wide crooked
 * hawthorn boughs without unexpected decay and drifts pale lichen-olive motes below.
 */
public class BlightThornLeavesBlock extends Block {
    public static final MapCodec<BlightThornLeavesBlock> CODEC = simpleCodec(BlightThornLeavesBlock::new);

    public BlightThornLeavesBlock(Properties properties) {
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
    public void randomTick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        EchoFruitingLeavesHelper.tryRareRandomTickEchoFruit(level, pos, random);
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
        int color = (random.nextInt(3) == 0) ? 0xBCC49F : 0x58693F;
        level.addParticle(new DustParticleOptions(color, 0.65F), x, y, z, 0.005D, -0.015D, 0.005D);
    }
}
