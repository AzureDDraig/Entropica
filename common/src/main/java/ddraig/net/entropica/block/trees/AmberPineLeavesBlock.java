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
 * Amber-Resin Pine Leaves — deep evergreen conifer boughs studded with warm amber resin buds.
 * Remains stable across wide twin-crown canopies without unexpected decay and gently sheds
 * dark pine needles and warm resin motes into the air below.
 */
public class AmberPineLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<AmberPineLeavesBlock> CODEC = simpleCodec(AmberPineLeavesBlock::new);

    public AmberPineLeavesBlock(Properties properties) {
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
        int color = (random.nextInt(4) == 0) ? 0xC87E28 : 0x295040;
        level.addParticle(new DustParticleOptions(color, 0.68F), x, y, z, 0.008D, -0.018D, 0.006D);
    }
}
