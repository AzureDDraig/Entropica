package ddraig.net.entropica.block.biome20;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Quartz Rubble — gravity-falling mineral scree of 3.20 Cragged Scree studded with geometric
 * milky-white Quartz and luminous cyan Aegis Quartz prisms (Light 2).
 * Yields Nether Quartz + Aegis Quartz when mined, and can be panned with a Copper Silt-Sieve.
 */
public class QuartzRubbleBlock extends ColoredFallingBlock {
    public static final ColorRGBA DUST_COLOR = new ColorRGBA(0xCBD5E1);
    public static final MapCodec<QuartzRubbleBlock> RUBBLE_CODEC = simpleCodec(QuartzRubbleBlock::new);

    public QuartzRubbleBlock(Properties properties) {
        super(DUST_COLOR, properties);
    }

    @Override
    public MapCodec<? extends ColoredFallingBlock> codec() {
        return RUBBLE_CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(24) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.04D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(new DustParticleOptions(0xA5F3FC, 0.55F), x, y, z, 0.0D, 0.008D, 0.0D);
        }
    }
}
