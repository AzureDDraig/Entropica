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
 * Aureate Blossom-Pear Leaves — sunlit nectar-gold and olive-spring flowering pear leaves
 * that stay stable on sweeping glade arch-boughs without unexpected decay and gently drift
 * warm cream-gold blossom petals below.
 */
public class AureatePearLeavesBlock extends Block {
    public static final MapCodec<AureatePearLeavesBlock> CODEC = simpleCodec(AureatePearLeavesBlock::new);

    public AureatePearLeavesBlock(Properties properties) {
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
        int color = (random.nextInt(3) == 0) ? 0xFFF6CC : 0xF7D56E;
        level.addParticle(new DustParticleOptions(color, 0.72F), x, y, z, 0.008D, -0.016D, 0.008D);
    }
}
