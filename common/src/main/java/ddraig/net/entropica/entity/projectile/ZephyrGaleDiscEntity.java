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

/**
 * Zephyr Gale-Disc ({@code entropica:zephyr_gale_disc}) — disposable thrown Aegis-Quartz and
 * wind-fiber disc of {@code 3.35 Aura Alpine} ({@code 0} homing, {@code 0} bouncing).
 * <p>
 * Deals {@code 2.0F} ({@code 1} heart) direct hit damage, grants {@code 3s} ({@code 60} ticks)
 * of {@code Slow Falling}, and delivers a crisp {@code 0.85D} wind-gust knockback with slight
 * upward lift before bursting into cloud and wind-sweep particles.
 */
public class ZephyrGaleDiscEntity extends ThrowableItemProjectile {

    public static final float DIRECT_HIT_DAMAGE = 2.0F;
    public static final int SLOW_FALLING_TICKS = 60;
    public static final double WIND_GUST_KNOCKBACK = 0.85D;

    public static final ResourceLocation DISC_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_gale_disc");

    private static final DustParticleOptions ZEPHYR_GALE_SPARK = new DustParticleOptions(0x6CD8F8, 0.76F);
    private static final DustParticleOptions AEGIS_PRISM_SPARK = new DustParticleOptions(0xF6C0DA, 0.70F);

    public ZephyrGaleDiscEntity(EntityType<? extends ZephyrGaleDiscEntity> type, Level level) {
        super(type, level);
    }

    public ZephyrGaleDiscEntity(Level level, LivingEntity shooter) {
        this(level, shooter, new ItemStack(resolveDefaultDiscItem()));
    }

    public ZephyrGaleDiscEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(resolveEntityType(), shooter, level, stack);
    }

    public ZephyrGaleDiscEntity(Level level, double x, double y, double z) {
        this(level, x, y, z, new ItemStack(resolveDefaultDiscItem()));
    }

    public ZephyrGaleDiscEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(resolveEntityType(), x, y, z, level, stack);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends ZephyrGaleDiscEntity> resolveEntityType() {
        return (EntityType<? extends ZephyrGaleDiscEntity>) BuiltInRegistries.ENTITY_TYPE
                .getValue(DISC_ID);
    }

    private static Item resolveDefaultDiscItem() {
        return BuiltInRegistries.ITEM.getOptional(DISC_ID).orElse(Items.QUARTZ);
    }

    @Override
    protected Item getDefaultItem() {
        return resolveDefaultDiscItem();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            DustParticleOptions mote = (this.tickCount % 2 == 0) ? ZEPHYR_GALE_SPARK : AEGIS_PRISM_SPARK;
            this.level().addParticle(
                    mote,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.12D,
                    this.getY() + (this.random.nextDouble() - 0.5D) * 0.08D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.12D,
                    0.0D,
                    0.004D,
                    0.0D
            );
            if (this.tickCount % 3 == 0) {
                this.level().addParticle(
                        ParticleTypes.CLOUD,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        0.0D,
                        0.006D,
                        0.0D
                );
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
            target.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SLOW_FALLING_TICKS, 0), this.getOwner());

            Vec3 motion = this.getDeltaMovement();
            double dx = motion.x;
            double dz = motion.z;
            if ((dx * dx + dz * dz) < 1.0E-6D) {
                dx = target.getX() - this.getX();
                dz = target.getZ() - this.getZ();
            }
            double dist = Math.max(0.001D, Math.hypot(dx, dz));
            target.knockback(WIND_GUST_KNOCKBACK, -dx / dist, -dz / dist);
            Vec3 post = target.getDeltaMovement();
            if (post.y < 0.24D) {
                target.setDeltaMovement(post.x, 0.24D, post.z);
            }
            target.hurtMarked = true;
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
                    SoundEvents.BREEZE_DEFLECT,
                    SoundSource.NEUTRAL,
                    0.85F,
                    1.30F
            );
            serverLevel.playSound(
                    null,
                    hitPos.x, hitPos.y, hitPos.z,
                    SoundEvents.AMETHYST_CLUSTER_BREAK,
                    SoundSource.NEUTRAL,
                    0.65F,
                    1.35F
            );
            serverLevel.sendParticles(ParticleTypes.CLOUD, hitPos.x, hitPos.y + 0.15D, hitPos.z, 10, 0.28D, 0.18D, 0.28D, 0.04D);
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, hitPos.x, hitPos.y + 0.25D, hitPos.z, 2, 0.18D, 0.10D, 0.18D, 0.0D);
            serverLevel.sendParticles(ZEPHYR_GALE_SPARK, hitPos.x, hitPos.y + 0.12D, hitPos.z, 8, 0.22D, 0.18D, 0.22D, 0.02D);
            serverLevel.sendParticles(AEGIS_PRISM_SPARK, hitPos.x, hitPos.y + 0.12D, hitPos.z, 6, 0.20D, 0.16D, 0.20D, 0.02D);
            this.discard();
        }
    }
}
