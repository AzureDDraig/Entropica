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
 * Stardust Flare-Dart ({@code entropica:stardust_flare_dart}) — disposable thrown starlight
 * crystal dart of {@code 3.34 Astral Valleys} ({@code 0} homing, {@code 0} bouncing).
 * <p>
 * Deals {@code 2.0F} ({@code 1} heart) direct hit damage and tags the target with {@code 10s}
 * ({@code 200} ticks) of {@code Glowing} and {@code 3s} ({@code 60} ticks) of {@code Slowness I}
 * to illuminate creatures across dark valleys and caverns.
 */
public class StardustFlareDartEntity extends ThrowableItemProjectile {

    public static final float DIRECT_HIT_DAMAGE = 2.0F;
    public static final int GLOWING_TICKS = 200;
    public static final int SLOWNESS_TICKS = 60;

    public static final ResourceLocation DART_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stardust_flare_dart");

    private static final DustParticleOptions CYAN_FLARE_SPARK = new DustParticleOptions(0x67E8F9, 0.78F);
    private static final DustParticleOptions VIOLET_STARDUST_SPARK = new DustParticleOptions(0xC084FC, 0.72F);

    public StardustFlareDartEntity(EntityType<? extends StardustFlareDartEntity> type, Level level) {
        super(type, level);
    }

    public StardustFlareDartEntity(Level level, LivingEntity shooter) {
        this(level, shooter, new ItemStack(resolveDefaultDartItem()));
    }

    public StardustFlareDartEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(resolveEntityType(), shooter, level, stack);
    }

    public StardustFlareDartEntity(Level level, double x, double y, double z) {
        this(level, x, y, z, new ItemStack(resolveDefaultDartItem()));
    }

    public StardustFlareDartEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(resolveEntityType(), x, y, z, level, stack);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends StardustFlareDartEntity> resolveEntityType() {
        return (EntityType<? extends StardustFlareDartEntity>) BuiltInRegistries.ENTITY_TYPE
                .getValue(DART_ID);
    }

    private static Item resolveDefaultDartItem() {
        return BuiltInRegistries.ITEM.getOptional(DART_ID).orElse(Items.AMETHYST_SHARD);
    }

    @Override
    protected Item getDefaultItem() {
        return resolveDefaultDartItem();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            DustParticleOptions mote = (this.tickCount % 2 == 0) ? CYAN_FLARE_SPARK : VIOLET_STARDUST_SPARK;
            this.level().addParticle(
                    mote,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.08D,
                    this.getY() + (this.random.nextDouble() - 0.5D) * 0.08D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.08D,
                    0.0D,
                    -0.004D,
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
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOWING_TICKS, 0), this.getOwner());
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOWNESS_TICKS, 0), this.getOwner());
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
                    SoundEvents.AMETHYST_CLUSTER_BREAK,
                    SoundSource.NEUTRAL,
                    0.80F,
                    1.40F
            );
            serverLevel.sendParticles(ParticleTypes.END_ROD, hitPos.x, hitPos.y + 0.12D, hitPos.z, 10, 0.22D, 0.22D, 0.22D, 0.03D);
            serverLevel.sendParticles(CYAN_FLARE_SPARK, hitPos.x, hitPos.y + 0.10D, hitPos.z, 8, 0.18D, 0.18D, 0.18D, 0.02D);
            serverLevel.sendParticles(VIOLET_STARDUST_SPARK, hitPos.x, hitPos.y + 0.10D, hitPos.z, 8, 0.18D, 0.18D, 0.18D, 0.02D);
            this.discard();
        }
    }
}
