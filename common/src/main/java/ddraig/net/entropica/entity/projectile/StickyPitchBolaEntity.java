package ddraig.net.entropica.entity.projectile;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.particles.DustParticleOptions;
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
 * Sticky Pitch Bola ({@code entropica:sticky_pitch_bola}) — disposable sap-weighted hunting bola
 * of 3.31 Amber Pine-Vale.
 * <p>
 * Flies along a clean ballistic arc with zero homing and zero bouncing, dealing {@code 2.0F}
 * ({@code 1} heart) thrown damage, inflicting {@code Slowness III} ({@code 6s}), and pinning
 * upward leaps before bursting into golden-cognac pitch droplets on impact.
 */
public class StickyPitchBolaEntity extends ThrowableItemProjectile {

    public static final float DIRECT_HIT_DAMAGE = 2.0F;
    public static final int SLOWNESS_TICKS = 120;
    public static final int SLOWNESS_AMPLIFIER = 2;

    public static final ResourceLocation BOLA_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sticky_pitch_bola");

    private static final DustParticleOptions COGNAC_PITCH_DUST = new DustParticleOptions(0xD97706, 0.85F);
    private static final DustParticleOptions GOLDEN_AMBER_DUST = new DustParticleOptions(0xFBBF24, 0.75F);

    public StickyPitchBolaEntity(EntityType<? extends StickyPitchBolaEntity> type, Level level) {
        super(type, level);
    }

    public StickyPitchBolaEntity(Level level, LivingEntity shooter) {
        this(level, shooter, new ItemStack(resolveDefaultBolaItem()));
    }

    public StickyPitchBolaEntity(Level level, LivingEntity shooter, ItemStack stack) {
        super(resolveEntityType(), shooter, level, stack);
    }

    public StickyPitchBolaEntity(Level level, double x, double y, double z) {
        this(level, x, y, z, new ItemStack(resolveDefaultBolaItem()));
    }

    public StickyPitchBolaEntity(Level level, double x, double y, double z, ItemStack stack) {
        super(resolveEntityType(), x, y, z, level, stack);
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends StickyPitchBolaEntity> resolveEntityType() {
        return (EntityType<? extends StickyPitchBolaEntity>) BuiltInRegistries.ENTITY_TYPE
                .getValue(BOLA_ID);
    }

    private static Item resolveDefaultBolaItem() {
        return BuiltInRegistries.ITEM.getOptional(BOLA_ID).orElse(Items.SLIME_BALL);
    }

    @Override
    protected Item getDefaultItem() {
        return resolveDefaultBolaItem();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            DustParticleOptions mote = (this.tickCount % 2 == 0) ? COGNAC_PITCH_DUST : GOLDEN_AMBER_DUST;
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
            target.addEffect(
                    new MobEffectInstance(MobEffects.SLOWNESS, SLOWNESS_TICKS, SLOWNESS_AMPLIFIER),
                    this.getOwner()
            );
            Vec3 v = target.getDeltaMovement();
            target.setDeltaMovement(v.x * 0.25D, Math.min(0.0D, v.y), v.z * 0.25D);
            target.hurtMarked = true;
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

            serverLevel.playSound(null, x, y, z, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.NEUTRAL, 0.95F, 0.90F);

            serverLevel.sendParticles(COGNAC_PITCH_DUST, x, y + 0.15D, z, 12, 0.28D, 0.24D, 0.28D, 0.02D);
            serverLevel.sendParticles(GOLDEN_AMBER_DUST, x, y + 0.15D, z, 8, 0.25D, 0.22D, 0.25D, 0.02D);

            this.discard();
        }
    }
}
