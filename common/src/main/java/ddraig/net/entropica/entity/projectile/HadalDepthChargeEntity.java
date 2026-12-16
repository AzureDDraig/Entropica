package ddraig.net.entropica.entity.projectile;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Hadal Depth-Charge ({@code entropica:hadal_depth_charge}) — disposable thrown Deep-Sea Slate
 * hydro-pressure sphere of {@code 3.36 Cold Abyssal Chasm} ({@code 0} block griefing, {@code 0} homing).
 * <ul>
 *   <li>Maintains crisp velocity underwater ({@code getWaterInertia -> 0.96F}).</li>
 *   <li>Deals {@code 2.0F} ({@code 1} heart) direct/splash hydro-pressure damage and triggers a
 *       {@code 3.5}-block pressure pulse ({@code 5s} {@code Slowness II} + radial knockback).</li>
 * </ul>
 */
public class HadalDepthChargeEntity extends ThrowableItemProjectile {

    public static final float DIRECT_HIT_DAMAGE = 2.0F;
    public static final int SLOWNESS_TICKS = 100;
    public static final int SLOWNESS_AMPLIFIER = 1;
    public static final double PULSE_RADIUS = 3.5D;
    public static final double PULSE_KNOCKBACK = 0.78D;

    public static final ResourceLocation CHARGE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "hadal_depth_charge");

    private static final DustParticleOptions HADAL_PHOSPHOR_SPARK = new DustParticleOptions(0x44D6D0, 0.78F);
    private static final DustParticleOptions ABYSS_INDIGO_SPARK = new DustParticleOptions(0x264B78, 0.72F);

    public HadalDepthChargeEntity(EntityType<? extends HadalDepthChargeEntity> type, Level level) {
        super(type, level);
    }

    public HadalDepthChargeEntity(Level level, LivingEntity shooter) {
        this(level, shooter, new ItemStack(resolveDefaultChargeItem()));
    }

    public HadalDepthChargeEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(resolveEntityType(), shooter, level, stack);
    }

    public HadalDepthChargeEntity(Level level, double x, double y, double z) {
        this(level, x, y, z, new ItemStack(resolveDefaultChargeItem()));
    }

    public HadalDepthChargeEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(resolveEntityType(), x, y, z, level, stack);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends HadalDepthChargeEntity> resolveEntityType() {
        return (EntityType<? extends HadalDepthChargeEntity>) BuiltInRegistries.ENTITY_TYPE
                .getValue(CHARGE_ID);
    }

    private static Item resolveDefaultChargeItem() {
        return BuiltInRegistries.ITEM.getOptional(CHARGE_ID).orElse(Items.SNOWBALL);
    }

    @Override
    protected Item getDefaultItem() {
        return resolveDefaultChargeItem();
    }

    @Override
    public void tick() {
        Vec3 preWaterVel = this.getDeltaMovement();
        super.tick();
        if (this.isInWater()) {
            // Keep hydro-pressure sphere gliding briskly underwater instead of stalling
            this.setDeltaMovement(preWaterVel.x * 0.95D, preWaterVel.y * 0.95D - 0.015D, preWaterVel.z * 0.95D);
        }
        if (this.level().isClientSide()) {
            DustParticleOptions mote = (this.tickCount % 2 == 0) ? HADAL_PHOSPHOR_SPARK : ABYSS_INDIGO_SPARK;
            this.level().addParticle(
                    mote,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.14D,
                    this.getY() + (this.random.nextDouble() - 0.5D) * 0.10D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.14D,
                    0.0D, 0.005D, 0.0D
            );
            if (this.isInWater()) {
                this.level().addParticle(ParticleTypes.BUBBLE, this.getX(), this.getY(), this.getZ(), 0.0D, 0.02D, 0.0D);
            }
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
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOWNESS_TICKS, SLOWNESS_AMPLIFIER), this.getOwner());
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 hitPos = result.getLocation();
            Entity owner = this.getOwner();
            Entity directHit = (result instanceof EntityHitResult ehr) ? ehr.getEntity() : null;

            AABB pulseBox = new AABB(
                    hitPos.x - PULSE_RADIUS, hitPos.y - PULSE_RADIUS, hitPos.z - PULSE_RADIUS,
                    hitPos.x + PULSE_RADIUS, hitPos.y + PULSE_RADIUS, hitPos.z + PULSE_RADIUS
            );
            List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(LivingEntity.class, pulseBox,
                    e -> e.isAlive() && e != owner && e.position().distanceToSqr(hitPos) <= PULSE_RADIUS * PULSE_RADIUS);

            for (LivingEntity target : nearby) {
                if (target != directHit) {
                    target.hurtServer(
                            serverLevel,
                            serverLevel.damageSources().thrown(this, owner),
                            DIRECT_HIT_DAMAGE
                    );
                }
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOWNESS_TICKS, SLOWNESS_AMPLIFIER), owner);

                double dx = target.getX() - hitPos.x;
                double dz = target.getZ() - hitPos.z;
                if ((dx * dx + dz * dz) < 1.0E-5D) {
                    Vec3 mv = this.getDeltaMovement();
                    dx = mv.x;
                    dz = mv.z;
                }
                double dist = Math.max(0.001D, Math.hypot(dx, dz));
                target.knockback(PULSE_KNOCKBACK, -dx / dist, -dz / dist);
                target.hurtMarked = true;
            }

            serverLevel.playSound(
                    null, hitPos.x, hitPos.y, hitPos.z,
                    SoundEvents.CONDUIT_ACTIVATE, SoundSource.NEUTRAL, 0.85F, 1.35F
            );
            serverLevel.playSound(
                    null, hitPos.x, hitPos.y, hitPos.z,
                    SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.NEUTRAL, 0.65F, 0.85F
            );
            serverLevel.sendParticles(ParticleTypes.SPLASH, hitPos.x, hitPos.y + 0.15D, hitPos.z, 16, 0.45D, 0.25D, 0.45D, 0.08D);
            serverLevel.sendParticles(ParticleTypes.GLOW, hitPos.x, hitPos.y + 0.20D, hitPos.z, 10, 0.35D, 0.25D, 0.35D, 0.03D);
            serverLevel.sendParticles(HADAL_PHOSPHOR_SPARK, hitPos.x, hitPos.y + 0.15D, hitPos.z, 10, 0.32D, 0.22D, 0.32D, 0.03D);
            this.discard();
        }
    }
}
