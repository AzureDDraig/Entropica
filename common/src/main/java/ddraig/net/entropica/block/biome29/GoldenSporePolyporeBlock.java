package ddraig.net.entropica.block.biome29;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.item.biome29.SporeStalkerMoccasinsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;

/**
 * Golden Spore Polypore ({@code entropica:golden_spore_polypore}) — resilient, springy shelf-fungus
 * block clinging to giant Spore-Wood &amp; Silver-Pine trunks in 3.29 Spore-Wood Alpine.
 * <ul>
 *   <li>{@code fallOn}: cuts fall damage to {@code 0.35F} ({@code 65%} cushion) when not sneaking.</li>
 *   <li>{@code updateEntityMovementAfterFallOn}: bounces upward at {@code -vy * 0.72D}, boosted to
 *       {@code 0.88D} when wearing {@link SporeStalkerMoccasinsItem}.</li>
 *   <li>Landing ({@code fallDistance >= 1.2F}) or stepping hard sets {@link #PULSED} to {@code true}
 *       for {@code 20} ticks, emitting {@code Redstone 6} and puffing golden spore particles.</li>
 * </ul>
 */
public class GoldenSporePolyporeBlock extends Block {
    public static final MapCodec<GoldenSporePolyporeBlock> CODEC = simpleCodec(GoldenSporePolyporeBlock::new);
    public static final BooleanProperty PULSED = BooleanProperty.create("pulsed");

    public static final float FALL_DAMAGE_MULTIPLIER = 0.35F;
    public static final double BASE_BOUNCE_FACTOR = 0.72D;
    public static final double MOCCASIN_BOUNCE_FACTOR = 0.88D;
    public static final int PULSE_TICKS = 20;
    public static final int PULSE_REDSTONE_SIGNAL = 6;
    public static final int GOLDEN_SPORE_COLOR = 0xDAC640;

    public GoldenSporePolyporeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PULSED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PULSED);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(PULSED) ? PULSE_REDSTONE_SIGNAL : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(PULSED) ? PULSE_REDSTONE_SIGNAL : 0;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (entity.isSuppressingBounce()) {
            super.fallOn(level, state, pos, entity, fallDistance);
        } else {
            entity.causeFallDamage(fallDistance, FALL_DAMAGE_MULTIPLIER, level.damageSources().fall());
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && fallDistance >= 1.2D) {
            triggerSporePulse(serverLevel, pos, state);
        }
    }

    @Override
    public void updateEntityMovementAfterFallOn(BlockGetter level, Entity entity) {
        if (entity.isSuppressingBounce()) {
            super.updateEntityMovementAfterFallOn(level, entity);
            return;
        }
        Vec3 delta = entity.getDeltaMovement();
        if (delta.y < 0.0D) {
            boolean hasMoccasins = entity instanceof LivingEntity living
                    && SporeStalkerMoccasinsItem.hasSporeStalkerMoccasins(living);
            double factor = hasMoccasins ? MOCCASIN_BOUNCE_FACTOR : BASE_BOUNCE_FACTOR;
            entity.setDeltaMovement(delta.x, -delta.y * factor, delta.z);
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (!level.isClientSide()
                && level instanceof ServerLevel serverLevel
                && !state.getValue(PULSED)
                && entity instanceof LivingEntity living
                && !living.isSteppingCarefully()
                && (living.isSprinting() || living.getDeltaMovement().horizontalDistanceSqr() >= 0.015D)) {
            triggerSporePulse(serverLevel, pos, state);
        }
    }

    public void triggerSporePulse(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.getValue(PULSED)) {
            level.setBlock(pos, state.setValue(PULSED, true), 3);
            level.updateNeighborsAt(pos, this);
        }
        level.scheduleTick(pos, this, PULSE_TICKS);
        level.playSound(null, pos, SoundEvents.SHROOMLIGHT_STEP, SoundSource.BLOCKS, 0.75F, 1.18F);
        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                pos.getX() + 0.5D, pos.getY() + 1.05D, pos.getZ() + 0.5D,
                8, 0.32D, 0.12D, 0.32D, 0.03D);
        level.sendParticles(new DustParticleOptions(GOLDEN_SPORE_COLOR, 0.85F),
                pos.getX() + 0.5D, pos.getY() + 1.05D, pos.getZ() + 0.5D,
                6, 0.28D, 0.10D, 0.28D, 0.02D);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(this)) {
            return;
        }
        if (state.getValue(PULSED)) {
            level.setBlock(pos, state.setValue(PULSED, false), 3);
            level.updateNeighborsAt(pos, this);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
        super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
        if (state.getValue(PULSED)) {
            level.updateNeighborsAt(pos, this);
        }
    }
}
