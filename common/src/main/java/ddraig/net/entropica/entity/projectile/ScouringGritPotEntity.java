package ddraig.net.entropica.entity.projectile;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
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
import java.util.Optional;

/**
 * Scouring Grit-Pot ({@code entropica:scouring_grit_pot}) — disposable ceramic grit canister
 * of 3.32 Dust-Scoured Alpine.
 * <p>
 * Flies along a clean ballistic arc with zero homing and zero bouncing, dealing {@code 2.0F}
 * ({@code 1} heart) direct hit damage before shattering on impact into a {@code 2.5}-block
 * abrasive cloud that applies {@code 12s} {@code Armor Erosion II} and {@code 3s} {@code Blindness}.
 */
public class ScouringGritPotEntity extends ThrowableItemProjectile {

    public static final float DIRECT_HIT_DAMAGE = 2.0F;
    public static final double SPLASH_RADIUS = 2.5D;
    public static final int EROSION_TICKS = 240;
    public static final int EROSION_AMPLIFIER = 1;
    public static final int BLINDNESS_TICKS = 60;

    public static final ResourceLocation POT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "scouring_grit_pot");

    private static final ResourceLocation ARMOR_EROSION_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "armor_erosion");

    private static final DustParticleOptions OCHRE_SLATE_DUST = new DustParticleOptions(0xB89B72, 0.90F);
    private static final DustParticleOptions CYAN_AEGIS_DUST = new DustParticleOptions(0x7CE0EA, 0.80F);

    public ScouringGritPotEntity(EntityType<? extends ScouringGritPotEntity> type, Level level) {
        super(type, level);
    }

    public ScouringGritPotEntity(Level level, LivingEntity shooter) {
        this(level, shooter, new ItemStack(resolveDefaultPotItem()));
    }

    public ScouringGritPotEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(resolveEntityType(), shooter, level, stack);
    }

    public ScouringGritPotEntity(Level level, double x, double y, double z) {
        this(level, x, y, z, new ItemStack(resolveDefaultPotItem()));
    }

    public ScouringGritPotEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(resolveEntityType(), x, y, z, level, stack);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends ScouringGritPotEntity> resolveEntityType() {
        return (EntityType<? extends ScouringGritPotEntity>) BuiltInRegistries.ENTITY_TYPE
                .getValue(POT_ID);
    }

    private static Item resolveDefaultPotItem() {
        return BuiltInRegistries.ITEM.getOptional(POT_ID).orElse(Items.BRICK);
    }

    @Override
    protected Item getDefaultItem() {
        return resolveDefaultPotItem();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            DustParticleOptions mote = (this.tickCount % 2 == 0) ? OCHRE_SLATE_DUST : CYAN_AEGIS_DUST;
            this.level().addParticle(
                    mote,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.14D,
                    this.getY() + (this.random.nextDouble() - 0.5D) * 0.14D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.14D,
                    0.0D,
                    -0.008D,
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

            serverLevel.playSound(null, x, y, z, SoundEvents.DECORATED_POT_SHATTER, SoundSource.NEUTRAL, 1.0F, 1.05F);
            serverLevel.playSound(null, x, y, z, SoundEvents.SAND_BREAK, SoundSource.NEUTRAL, 0.85F, 0.95F);

            serverLevel.sendParticles(OCHRE_SLATE_DUST, x, y + 0.15D, z, 16, 0.45D, 0.30D, 0.45D, 0.03D);
            serverLevel.sendParticles(CYAN_AEGIS_DUST, x, y + 0.15D, z, 10, 0.40D, 0.28D, 0.40D, 0.03D);
            serverLevel.sendParticles(ParticleTypes.ASH, x, y + 0.20D, z, 14, 0.50D, 0.32D, 0.50D, 0.02D);

            Entity owner = this.getOwner();
            LivingEntity directTarget = (result instanceof EntityHitResult ehr
                    && ehr.getEntity() instanceof LivingEntity direct) ? direct : null;

            Optional<Holder.Reference<MobEffect>> erosionHolderOpt = BuiltInRegistries.MOB_EFFECT.get(ARMOR_EROSION_ID);
            Holder<MobEffect> erosionHolder = erosionHolderOpt.orElse(null);

            if (directTarget != null && directTarget.isAlive() && !directTarget.isSpectator()) {
                applySplashEffects(directTarget, owner, erosionHolder);
            }

            double maxDistSq = SPLASH_RADIUS * SPLASH_RADIUS;
            AABB splashBox = AABB.ofSize(hitPos, SPLASH_RADIUS * 2.0D, SPLASH_RADIUS * 2.0D, SPLASH_RADIUS * 2.0D)
                    .inflate(0.5D);
            List<LivingEntity> candidates = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    splashBox,
                    e -> e.isAlive() && !e.isSpectator()
            );

            for (LivingEntity candidate : candidates) {
                if (candidate == directTarget) {
                    continue;
                }
                if (owner != null && candidate == owner) {
                    continue;
                }
                if (candidate.distanceToSqr(x, y, z) <= maxDistSq) {
                    applySplashEffects(candidate, owner, erosionHolder);
                }
            }

            this.discard();
        }
    }

    private static void applySplashEffects(LivingEntity target, Entity owner, Holder<MobEffect> erosionHolder) {
        if (erosionHolder != null) {
            target.addEffect(new MobEffectInstance(erosionHolder, EROSION_TICKS, EROSION_AMPLIFIER), owner);
        }
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_TICKS, 0), owner);
    }
}
