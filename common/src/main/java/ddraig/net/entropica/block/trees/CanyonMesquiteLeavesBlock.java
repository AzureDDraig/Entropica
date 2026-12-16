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
 * Canyon Mesquite Leaves — feathery bipinnate arroyo-lime desert ironwood/mesquite leaflets
 * native to Red-Sand Arches, Thundering Dunes, Dust-Swept Canyons, and Aura Dunes.
 * Stays stable across wide flat-topped desert shade pads without unexpected decay and drifts warm honey-pollen motes.
 */
public class CanyonMesquiteLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<CanyonMesquiteLeavesBlock> CODEC = simpleCodec(CanyonMesquiteLeavesBlock::new);

    public CanyonMesquiteLeavesBlock(Properties properties) {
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
        int color = (random.nextInt(3) == 0) ? 0xC8DE78 : 0x5B874B;
        level.addParticle(new DustParticleOptions(color, 0.60F), x, y, z, 0.012D, -0.014D, 0.008D);
    }
}
