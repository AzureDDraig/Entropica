package ddraig.net.entropica.entity.projectile;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * Hematite Ridge-Spike ({@code entropica:hematite_ridge_spike}) — disposable thrown barbed
 * quartz-hematite spike of {@code 3.33 Blood-Stone Ridges} ({@code 0} homing, {@code 0} bouncing).
 * <p>
 * Deals {@code 2.0F} ({@code 1} heart) direct hit damage and inflicts {@code 6s} ({@code 120} ticks)
 * of {@code Bleeding I} ({@code entropica:bleeding}).
 */
public class HematiteRidgeSpikeEntity extends ThrowableItemProjectile {

    public static final float DIRECT_HIT_DAMAGE = 2.0F;
    public static final int BLEEDING_TICKS = 120;
    public static final int BLEEDING_AMPLIFIER = 0;

    public static final ResourceLocation SPIKE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "hematite_ridge_spike");

    private static final ResourceLocation BLEEDING_EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bleeding");

    private static final DustParticleOptions CRIMSON_SPARK = new DustParticleOptions(0xB81D2E, 0.80F);
    private static final DustParticleOptions QUARTZ_GLINT = new DustParticleOptions(0xF0E6E8, 0.65F);

    public HematiteRidgeSpikeEntity(EntityType<? extends HematiteRidgeSpikeEntity> type, Level level) {
        super(type, level);
    }

    public HematiteRidgeSpikeEntity(Level level, LivingEntity shooter) {
        this(level, shooter, new ItemStack(resolveDefaultSpikeItem()));
    }

    public HematiteRidgeSpikeEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(resolveEntityType(), shooter, level, stack);
    }

    public HematiteRidgeSpikeEntity(Level level, double x, double y, double z) {
        this(level, x, y, z, new ItemStack(resolveDefaultSpikeItem()));
    }

    public HematiteRidgeSpikeEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(resolveEntityType(), x, y, z, level, stack);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends HematiteRidgeSpikeEntity> resolveEntityType() {
        return (EntityType<? extends HematiteRidgeSpikeEntity>) BuiltInRegistries.ENTITY_TYPE
                .getValue(SPIKE_ID);
    }

    private static Item resolveDefaultSpikeItem() {
        return BuiltInRegistries.ITEM.getOptional(SPIKE_ID).orElse(Items.FLINT);
    }

    @Override
    protected Item getDefaultItem() {
        return resolveDefaultSpikeItem();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            DustParticleOptions mote = (this.tickCount % 3 == 0) ? QUARTZ_GLINT : CRIMSON_SPARK;
            this.level().addParticle(
                    mote,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.10D,
                    this.getY() + (this.random.nextDouble() - 0.5D) * 0.10D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.10D,
                    0.0D,
                    -0.005D,
                    0.0D
            );
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level() instanceof ServerLevel serverLevel && result.getEntity() instanceof LivingEntity target) {
            target.hurtServer(
                    serverLevel,
                    serverLevel.damageSources().thrown(this, this.getOwner()),
                    DIRECT_HIT_DAMAGE
            );
            Optional<Holder.Reference<MobEffect>> bleedingOpt = BuiltInRegistries.MOB_EFFECT.get(BLEEDING_EFFECT_ID);
            bleedingOpt.ifPresent(holder ->
                    target.addEffect(new MobEffectInstance(holder, BLEEDING_TICKS, BLEEDING_AMPLIFIER), this.getOwner())
            );
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 hitPos = result.getLocation();
            serverLevel.playSound(
                    null,
                    hitPos.x, hitPos.y, hitPos.z,
                    SoundEvents.TRIDENT_HIT_GROUND,
                    SoundSource.NEUTRAL,
                    0.75F,
                    1.35F
            );
            serverLevel.sendParticles(CRIMSON_SPARK, hitPos.x, hitPos.y + 0.1D, hitPos.z, 10, 0.18D, 0.18D, 0.18D, 0.02D);
            serverLevel.sendParticles(QUARTZ_GLINT, hitPos.x, hitPos.y + 0.1D, hitPos.z, 6, 0.15D, 0.15D, 0.15D, 0.02D);
            this.discard();
        }
    }
}
