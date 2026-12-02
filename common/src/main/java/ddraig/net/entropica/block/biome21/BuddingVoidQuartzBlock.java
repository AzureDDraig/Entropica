package ddraig.net.entropica.block.biome21;

import ddraig.net.entropica.block.BuddingCrystalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * Budding Void Quartz (entropica:budding_void_quartz) — living Abyssal Corona crystal heart
 * embedded in basalt & Void Quartz spires of 3.21 Shaded Ridge (Light 4, randomTicks).
 * Slowly sprouts and advances Small -> Medium -> Large -> Void Quartz Cluster on all 6 exposed
 * air or still-water faces.
 */
public class BuddingVoidQuartzBlock extends BuddingCrystalBlock {

    public BuddingVoidQuartzBlock(
            Properties properties,
            Supplier<Block> smallBud,
            Supplier<Block> mediumBud,
            Supplier<Block> largeBud,
            Supplier<Block> cluster
    ) {
        super(properties, smallBud, mediumBud, largeBud, cluster);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(8) == 0) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 0.15D + random.nextDouble() * 0.70D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.01D, 0.0D);
            } else {
                int color = random.nextBoolean() ? 0x7C3AED : 0x67E8F9;
                level.addParticle(new DustParticleOptions(color, 0.70F), x, y, z, 0.0D, 0.01D, 0.0D);
            }
        }
    }
}
