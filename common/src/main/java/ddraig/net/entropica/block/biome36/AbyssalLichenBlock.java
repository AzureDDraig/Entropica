package ddraig.net.entropica.block.biome36;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Abyssal Lichen ({@code entropica:abyssal_lichen}) — canonical glowing bioluminescent cave and
 * underwater trench lichen of {@code 3.36 Cold Abyssal Chasm} ({@code Light 8}, native 6-face
 * {@link GlowLichenBlock} + {@code WATERLOGGED} support).
 * <ul>
 *   <li>Survives both on dry cavern ceilings/walls and submerged inside flooded trenches.</li>
 *   <li>Harvests intact with Shears, or yields {@code entropica:abyssal_tendril} when broken.</li>
 * </ul>
 */
public class AbyssalLichenBlock extends GlowLichenBlock {

    private static final DustParticleOptions ABYSSAL_PHOSPHOR_MOTE =
            new DustParticleOptions(0x40C6CE, 0.60F);

    public AbyssalLichenBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (entity instanceof LivingEntity living && living.getTicksFrozen() > 0) {
            living.setTicksFrozen(Math.max(0, living.getTicksFrozen() - 3));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(12) == 0) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 0.15D + random.nextDouble() * 0.70D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(ABYSSAL_PHOSPHOR_MOTE, x, y, z, 0.0D, 0.008D, 0.0D);
        }
    }
}
