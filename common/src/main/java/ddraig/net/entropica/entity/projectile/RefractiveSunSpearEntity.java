package ddraig.net.entropica.entity.projectile;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.PolarizedSightEffect;
import ddraig.net.entropica.entity.mirage_fata_sprite.MirageFataAfterimageEntity;
import ddraig.net.entropica.entity.veil_fox.VeilFoxAfterimageEntity;
import ddraig.net.entropica.item.biome13.MirageVeilGogglesItem;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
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
 * Refractive Sun-Spear ({@code entropica:refractive_sun_spear}) — disposable ballistic glass-tipped
 * javelin of 3.30 Mirage Peaks.
 * <p>
 * Flies along a standard ballistic arc with zero homing and zero bouncing, shatters illusion
 * afterimages on contact, or deals {@code 2.0F} ({@code 1} heart) thrown damage and {@code 30s}
 * ({@code 600} ticks) of {@code Double Vision} to unprotected targets before shattering on impact.
 */
public class RefractiveSunSpearEntity extends ThrowableItemProjectile {

    public static final float DIRECT_HIT_DAMAGE = 2.0F;
    public static final int DOUBLE_VISION_TICKS = 600;

    private static final ResourceLocation SPEAR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "refractive_sun_spear");
    private static final ResourceLocation DOUBLE_VISION_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "double_vision");

    private static final DustParticleOptions SKY_CYAN_DUST = new DustParticleOptions(0x38BDF8, 0.65F);
    private static final DustParticleOptions SUNLIT_GOLD_DUST = new DustParticleOptions(0xFDE047, 0.65F);

    public RefractiveSunSpearEntity(EntityType<? extends RefractiveSunSpearEntity> type, Level level) {
        super(type, level);
    }

    public RefractiveSunSpearEntity(Level level, LivingEntity shooter) {
        this(level, shooter, new ItemStack(resolveDefaultSpearItem()));
    }

    public RefractiveSunSpearEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(resolveEntityType(), shooter, level, stack);
    }

    public RefractiveSunSpearEntity(Level level, double x, double y, double z) {
        this(level, x, y, z, new ItemStack(resolveDefaultSpearItem()));
    }

    public RefractiveSunSpearEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(resolveEntityType(), x, y, z, level, stack);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends RefractiveSunSpearEntity> resolveEntityType() {
        return (EntityType<? extends RefractiveSunSpearEntity>) BuiltInRegistries.ENTITY_TYPE
                .getValue(SPEAR_ID);
    }

    private static Item resolveDefaultSpearItem() {
        return BuiltInRegistries.ITEM.getOptional(SPEAR_ID).orElse(Items.SPECTRAL_ARROW);
    }

    @Override
    protected Item getDefaultItem() {
        return resolveDefaultSpearItem();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (target.isAlive()
                && (target instanceof MirageFataAfterimageEntity || target instanceof VeilFoxAfterimageEntity)) {
            return true;
        }
        return super.canHitEntity(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            DustParticleOptions glint = (this.tickCount % 2 == 0) ? SKY_CYAN_DUST : SUNLIT_GOLD_DUST;
            this.level().addParticle(
                    glint,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.12D,
                    this.getY() + (this.random.nextDouble() - 0.5D) * 0.12D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.12D,
                    0.0D,
                    0.006D,
                    0.0D
            );
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            Entity hit = result.getEntity();
            if (hit instanceof MirageFataAfterimageEntity || hit instanceof VeilFoxAfterimageEntity) {
                hit.discard();
            } else if (hit instanceof LivingEntity target) {
                target.hurtServer(
                        serverLevel,
                        serverLevel.damageSources().thrown(this, this.getOwner()),
                        DIRECT_HIT_DAMAGE
                );
                if (!MirageVeilGogglesItem.hasMirageVeilGoggles(target)
                        && !PolarizedSightEffect.hasPolarizedSight(target)) {
                    Entity owner = this.getOwner();
                    BuiltInRegistries.MOB_EFFECT.get(DOUBLE_VISION_ID).ifPresent(holder ->
                            target.addEffect(new MobEffectInstance(holder, DOUBLE_VISION_TICKS, 0), owner)
                    );
                }
            }
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 hitPos = result.getLocation();
            double x = hitPos.x;
            double y = hitPos.y;
            double z = hitPos.z;

            serverLevel.playSound(null, x, y, z, SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 0.9F, 1.35F);
            serverLevel.playSound(null, x, y, z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.NEUTRAL, 0.8F, 1.4F);

            serverLevel.sendParticles(ParticleTypes.END_ROD, x, y + 0.15D, z, 12, 0.25D, 0.25D, 0.25D, 0.05D);
            serverLevel.sendParticles(SKY_CYAN_DUST, x, y + 0.15D, z, 10, 0.28D, 0.24D, 0.28D, 0.03D);
            serverLevel.sendParticles(SUNLIT_GOLD_DUST, x, y + 0.15D, z, 8, 0.26D, 0.22D, 0.26D, 0.03D);

            this.discard();
        }
    }
}
