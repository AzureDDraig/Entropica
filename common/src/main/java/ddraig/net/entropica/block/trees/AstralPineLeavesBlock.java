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
 * Astral Star-Pine Leaves — star-dusted twilight-indigo pine needles that stay stable on
 * wide chandelier candelabra limbs without unexpected decay and gently drift soft starlight
 * periwinkle and deep indigo needle motes below.
 */
public class AstralPineLeavesBlock extends EchoFruitingLeavesBlock {
    public static final MapCodec<AstralPineLeavesBlock> CODEC = simpleCodec(AstralPineLeavesBlock::new);

    public AstralPineLeavesBlock(Properties properties) {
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
        int color = (random.nextInt(3) == 0) ? 0xA8B4E0 : 0x2B4463;
        level.addParticle(new DustParticleOptions(color, 0.65F), x, y, z, 0.006D, -0.015D, 0.006D);
    }
}
