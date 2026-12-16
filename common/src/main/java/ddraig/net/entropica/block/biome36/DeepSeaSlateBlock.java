package ddraig.net.entropica.block.biome36;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Deep-Sea Slate ({@code entropica:deep_sea_slate}) — Midnight-Indigo Trench Slate (Option A),
 * canonical water-worn chasm stone of {@code 3.36 Cold Abyssal Chasm} ({@code 16} non-repeating
 * blockstate variants).
 */
public class DeepSeaSlateBlock extends Block {

    public DeepSeaSlateBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(40) == 0 && level.getBlockState(pos.below()).isAir()
                && (level.getBlockState(pos.above()).is(Blocks.WATER)
                || level.getBlockState(pos.above()).is(Blocks.BLUE_ICE)
                || level.getBlockState(pos.above()).is(Blocks.PACKED_ICE))) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() - 0.05D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(ParticleTypes.DRIPPING_WATER, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }
}
