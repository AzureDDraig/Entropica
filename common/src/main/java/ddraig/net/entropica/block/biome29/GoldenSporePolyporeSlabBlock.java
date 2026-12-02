package ddraig.net.entropica.block.biome29;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.item.biome29.SporeStalkerMoccasinsItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Golden Spore Polypore Slab ({@code entropica:golden_spore_polypore_slab}) — springy shelf-fungus
 * canopy bracket slab of 3.29 Spore-Wood Alpine.
 * <ul>
 *   <li>{@code fallOn}: cuts fall damage to {@code 0.35F} ({@code 65%} cushion) when not sneaking.</li>
 *   <li>{@code updateEntityMovementAfterFallOn}: bounces upward at {@code -vy * 0.68D}, boosted to
 *       {@code 0.84D} when wearing {@link SporeStalkerMoccasinsItem}.</li>
 * </ul>
 */
public class GoldenSporePolyporeSlabBlock extends SlabBlock {
    public static final MapCodec<GoldenSporePolyporeSlabBlock> CODEC = simpleCodec(GoldenSporePolyporeSlabBlock::new);

    public static final float FALL_DAMAGE_MULTIPLIER = 0.35F;
    public static final double BASE_BOUNCE_FACTOR = 0.68D;
    public static final double MOCCASIN_BOUNCE_FACTOR = 0.84D;

    public GoldenSporePolyporeSlabBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends SlabBlock> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (entity.isSuppressingBounce()) {
            super.fallOn(level, state, pos, entity, fallDistance);
        } else {
            entity.causeFallDamage(fallDistance, FALL_DAMAGE_MULTIPLIER, level.damageSources().fall());
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && fallDistance >= 1.2D) {
            serverLevel.playSound(null, pos, SoundEvents.SHROOMLIGHT_STEP, SoundSource.BLOCKS, 0.65F, 1.22F);
            serverLevel.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                    entity.getX(), entity.getY() + 0.08D, entity.getZ(),
                    6, 0.28D, 0.10D, 0.28D, 0.02D);
            serverLevel.sendParticles(new DustParticleOptions(GoldenSporePolyporeBlock.GOLDEN_SPORE_COLOR, 0.75F),
                    entity.getX(), entity.getY() + 0.08D, entity.getZ(),
                    4, 0.24D, 0.08D, 0.24D, 0.02D);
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
}
