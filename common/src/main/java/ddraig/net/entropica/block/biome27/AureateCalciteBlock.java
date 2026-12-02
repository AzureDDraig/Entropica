package ddraig.net.entropica.block.biome27;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Aureate Calcite ({@code entropica:aureate_calcite}) — natural warm golden-veined alpine
 * Calcite of 3.27 Luminous Crags ({@code Light 5}, {@code SoundType.CALCITE}).
 * Gently thaws frost buildup when stepped on.
 */
public class AureateCalciteBlock extends Block {
    public static final MapCodec<AureateCalciteBlock> CODEC = simpleCodec(AureateCalciteBlock::new);

    public AureateCalciteBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (entity instanceof LivingEntity living && living.getTicksFrozen() > 0) {
            living.setTicksFrozen(Math.max(0, living.getTicksFrozen() - 4));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(18) == 0 && level.isEmptyBlock(pos.above())) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.03D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(new DustParticleOptions(0xFDE68A, 0.50F), x, y, z, 0.0D, 0.010D, 0.0D);
        }
    }
}
