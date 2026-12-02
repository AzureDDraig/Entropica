package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.entity.mirage_fata_sprite.MirageFataAfterimageEntity;
import ddraig.net.entropica.entity.mirage_fata_sprite.MirageFataSpriteEntity;
import ddraig.net.entropica.entity.veil_fox.VeilFoxAfterimageEntity;
import ddraig.net.entropica.entity.veil_fox.VeilFoxEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Polarized Sight ({@code entropica:polarized_sight}) — crystalline Mirage &amp; Taiga Materia
 * optical clarity of 3.30 Mirage Peaks.
 * <ul>
 *   <li>Instantly shatters afterimage decoys ({@link MirageFataAfterimageEntity}, {@link VeilFoxAfterimageEntity}).</li>
 *   <li>On hit non-player foes or invisible targets (e.g. via Splash/Lingering Potions or Tipped Arrows),
 *       strips invisibility, dispels nearby afterimages within {@code 6.0} blocks, and outlines with {@code Glowing}.</li>
 *   <li>On players and allies, purges {@link DoubleVisionEffect} and {@code Blindness}, blocks solar/blossom glare,
 *       and periodically outlines nearby invisible entities and real mirage fauna within {@code 20.0} blocks.</li>
 * </ul>
 */
public class PolarizedSightEffect extends MobEffect {

    public static final int COLOR = 0x74E4F2;
    public static final int SHATTER_CYAN_COLOR = 0x38BDF8;
    public static final double DECOY_DISPEL_RADIUS = 6.0D;
    public static final int EXPOSED_TARGET_GLOW_TICKS = 200;
    public static final double SCAN_RADIUS = 20.0D;
    public static final int SCAN_GLOW_TICKS = 50;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "polarized_sight");

    private static final DustParticleOptions CYAN_SHATTER_DUST =
            new DustParticleOptions(SHATTER_CYAN_COLOR, 0.90F);

    public PolarizedSightEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }

    public static boolean isAfterimageDecoy(Entity entity) {
        return entity instanceof MirageFataAfterimageEntity
                || entity instanceof VeilFoxAfterimageEntity;
    }

    private static void shatterDecoy(ServerLevel level, Entity decoy) {
        level.sendParticles(
                CYAN_SHATTER_DUST,
                decoy.getX(),
                decoy.getY(0.5D),
                decoy.getZ(),
                8,
                0.26D,
                0.30D,
                0.26D,
                0.02D
        );
        decoy.discard();
    }

    private static void dispelNearbyDecoys(ServerLevel level, LivingEntity center) {
        AABB box = center.getBoundingBox().inflate(DECOY_DISPEL_RADIUS);
        double maxDistSq = DECOY_DISPEL_RADIUS * DECOY_DISPEL_RADIUS;
        List<Entity> decoys = level.getEntities(
                center,
                box,
                other -> other.isAlive()
                        && isAfterimageDecoy(other)
                        && other.distanceToSqr(center) <= maxDistSq
        );
        for (Entity decoy : decoys) {
            shatterDecoy(level, decoy);
        }
    }

    private static void scanAndOutlineMirageTargets(ServerLevel level, LivingEntity observer) {
        AABB scanBox = observer.getBoundingBox().inflate(SCAN_RADIUS);
        double maxDistSq = SCAN_RADIUS * SCAN_RADIUS;
        List<LivingEntity> detected = level.getEntitiesOfClass(
                LivingEntity.class,
                scanBox,
                other -> other != observer
                        && other.isAlive()
                        && !other.isSpectator()
                        && !isAfterimageDecoy(other)
                        && ((other.isInvisible() || other.hasEffect(MobEffects.INVISIBILITY))
                                || other instanceof VeilFoxEntity
                                || other instanceof MirageFataSpriteEntity)
                        && other.distanceToSqr(observer) <= maxDistSq
        );
        for (LivingEntity target : detected) {
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, SCAN_GLOW_TICKS, 0, true, false, true));
        }
    }

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        super.onEffectAdded(entity, amplifier);
        if (isAfterimageDecoy(entity)) {
            if (entity.level() instanceof ServerLevel sl) {
                shatterDecoy(sl, entity);
            }
            return;
        }

        if (!(entity.level() instanceof ServerLevel sl)) {
            return;
        }

        if (!(entity instanceof Player)
                && (entity instanceof Enemy || entity.isInvisible() || entity.hasEffect(MobEffects.INVISIBILITY))) {
            entity.removeEffect(MobEffects.INVISIBILITY);
            entity.setInvisible(false);
            dispelNearbyDecoys(sl, entity);
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, EXPOSED_TARGET_GLOW_TICKS, 0, false, true, true));
            return;
        }

        DoubleVisionEffect.removeDoubleVision(entity);
        if (entity.hasEffect(MobEffects.BLINDNESS)) {
            entity.removeEffect(MobEffects.BLINDNESS);
        }
        scanAndOutlineMirageTargets(sl, entity);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 10 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (isAfterimageDecoy(entity)) {
            if (entity.level() instanceof ServerLevel sl) {
                shatterDecoy(sl, entity);
            } else {
                shatterDecoy(level, entity);
            }
            return false;
        }

        if (!(entity instanceof Player)
                && (entity instanceof Enemy || entity.isInvisible() || entity.hasEffect(MobEffects.INVISIBILITY))) {
            entity.removeEffect(MobEffects.INVISIBILITY);
            entity.setInvisible(false);
            dispelNearbyDecoys(level, entity);
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, EXPOSED_TARGET_GLOW_TICKS, 0, false, true, true));
            return true;
        }

        DoubleVisionEffect.removeDoubleVision(entity);
        if (entity.hasEffect(MobEffects.BLINDNESS)) {
            entity.removeEffect(MobEffects.BLINDNESS);
        }

        if (((level.getGameTime() / 10L) & 1L) == 0L) {
            scanAndOutlineMirageTargets(level, entity);
        }
        return true;
    }

    public static Holder<MobEffect> resolveHolder() {
        return BuiltInRegistries.MOB_EFFECT.get(EFFECT_ID).orElse(null);
    }

    public static int getActiveAmplifier(LivingEntity entity) {
        if (entity == null) {
            return -1;
        }
        Holder<MobEffect> holder = resolveHolder();
        if (holder != null) {
            MobEffectInstance inst = entity.getEffect(holder);
            if (inst != null) {
                return inst.getAmplifier();
            }
        }
        for (MobEffectInstance inst : entity.getActiveEffects()) {
            MobEffect effect = inst.getEffect().value();
            if (effect instanceof PolarizedSightEffect) {
                return inst.getAmplifier();
            }
            ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(effect);
            if (key != null && "polarized_sight".equals(key.getPath())) {
                return inst.getAmplifier();
            }
        }
        return -1;
    }

    public static boolean hasPolarizedSight(LivingEntity entity) {
        return getActiveAmplifier(entity) >= 0;
    }
}
