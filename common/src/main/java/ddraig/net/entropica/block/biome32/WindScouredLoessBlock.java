package ddraig.net.entropica.block.biome32;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Wind-Scoured Loess ({@code entropica:wind_scoured_loess}) — Pebbled Crag-Silt Earth
 * of 3.32 Dust-Scoured Alpine ({@code 0} hazard).
 * <ul>
 *   <li>{@code fallOn}: cushions falls by {@code 25%} ({@code 0.75F} damage multiplier).</li>
 *   <li>{@code stepOn}: gently eases dry alpine chill ({@code -3} freeze ticks).</li>
 *   <li>{@code animateTick}: subtle 1-in-45 dry ash mote drifting across exposed sky-lit ridges.</li>
 * </ul>
 */
public class WindScouredLoessBlock extends Block {

    public static final MapCodec<WindScouredLoessBlock> CODEC = simpleCodec(WindScouredLoessBlock::new);

    public WindScouredLoessBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.75F, level.damageSources().fall());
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
        BlockPos above = pos.above();
        if (random.nextInt(45) == 0 && level.isEmptyBlock(above) && level.canSeeSky(above)) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.05D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(ParticleTypes.ASH, x, y, z, 0.02D, 0.004D, 0.008D);
        }
    }
}
