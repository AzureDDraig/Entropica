package ddraig.net.entropica.block.biome31;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Resinous Pine-Duff ({@code entropica:resinous_pine_duff}) — warm, non-sticky Oasis &amp; Taiga Materia
 * pine-needle humus earth of 3.31 Amber Pine-Vale ({@code 0} slowdown).
 * <ul>
 *   <li>{@code stepOn}: gently warms frostbitten travelers ({@code -6} freeze ticks).</li>
 *   <li>{@code fallOn}: cushions {@code 25%} of fall damage.</li>
 *   <li>{@code randomTick}: gently nurtures saplings, berry bushes, and valid {@link BonemealableBlock}
 *       flora directly above with warm amber dust motes.</li>
 * </ul>
 */
public class ResinousPineDuffBlock extends Block {

    public static final MapCodec<ResinousPineDuffBlock> CODEC = simpleCodec(ResinousPineDuffBlock::new);
    public static final int WARM_AMBER_DUST_COLOR = 0xF59E0B;

    private static final DustParticleOptions WARM_AMBER_DUST =
            new DustParticleOptions(WARM_AMBER_DUST_COLOR, 0.75F);

    public ResinousPineDuffBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (level instanceof ServerLevel && entity instanceof LivingEntity living) {
            if (living.getTicksFrozen() > 0) {
                living.setTicksFrozen(Math.max(0, living.getTicksFrozen() - 6));
            }
        }
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        super.fallOn(level, state, pos, entity, fallDistance * 0.75D);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (random.nextInt(4) != 0) {
            return;
        }

        BlockPos abovePos = pos.above();
        BlockState aboveState = level.getBlockState(abovePos);
        if (aboveState.getBlock() instanceof BonemealableBlock growable
                && growable.isValidBonemealTarget(level, abovePos, aboveState)
                && random.nextInt(3) == 0) {
            aboveState.randomTick(level, abovePos, random);
            level.sendParticles(
                    WARM_AMBER_DUST,
                    abovePos.getX() + 0.5D,
                    abovePos.getY() + 0.35D,
                    abovePos.getZ() + 0.5D,
                    2,
                    0.22D,
                    0.16D,
                    0.22D,
                    0.01D
            );
        }
    }
}
