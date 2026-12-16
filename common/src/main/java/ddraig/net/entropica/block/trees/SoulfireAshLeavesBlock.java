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
 * Soulfire Char-Ash Leaves — cobalt soul-pyre volcanic ash foliage (Light Level 3) native to
 * Brimstone Chimneys, Soulfire Basalt-Fjords, Blighted Volcanic, Void-Cracked Nether, and Radiant Basalt-Flats.
 * Stays stable across candelabra and caldera canopies without decay and flickers azure soulfire ember sparks.
 */
public class SoulfireAshLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<SoulfireAshLeavesBlock> CODEC = simpleCodec(SoulfireAshLeavesBlock::new);

    public SoulfireAshLeavesBlock(Properties properties) {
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

        boolean rising = random.nextBoolean();
        BlockPos neighbor = rising ? pos.above() : pos.below();
        if (level.getBlockState(neighbor).isCollisionShapeFullBlock(level, neighbor)) {
            return;
        }

        double x = pos.getX() + random.nextDouble();
        double y = rising ? (pos.getY() + 1.05D) : (pos.getY() - 0.05D);
        double z = pos.getZ() + random.nextDouble();
        int color = (random.nextInt(3) == 0) ? 0x6EC2FF : 0x3866A3;
        double vy = rising ? 0.018D : -0.012D;
        level.addParticle(new DustParticleOptions(color, 0.65F), x, y, z, 0.004D, vy, 0.004D);
    }
}
