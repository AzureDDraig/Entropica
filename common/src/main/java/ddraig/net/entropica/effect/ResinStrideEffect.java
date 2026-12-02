package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * Resin Stride ({@code entropica:resin_stride}) — warm Oasis &amp; Taiga Materia
 * sap-slick footing effect of 3.31 Amber Pine-Vale.
 * <ul>
 *   <li>Clears {@code Slowness} so sticky pine-pitch and sap hazards cannot bog down stride.</li>
 *   <li>Clears {@code Powder Snow} immersion chill and gently melts away freeze buildup.</li>
 * </ul>
 */
public class ResinStrideEffect extends MobEffect {

    public static final int COLOR = 0xEEA62A;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "resin_stride");

    public ResinStrideEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        super.onEffectAdded(entity, amplifier);
        if (entity.hasEffect(MobEffects.SLOWNESS)) {
            entity.removeEffect(MobEffects.SLOWNESS);
        }
        entity.setIsInPowderSnow(false);
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(Math.max(0, entity.getTicksFrozen() - 3));
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.hasEffect(MobEffects.SLOWNESS)) {
            entity.removeEffect(MobEffects.SLOWNESS);
        }
        entity.setIsInPowderSnow(false);
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(Math.max(0, entity.getTicksFrozen() - 3));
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
            if (effect instanceof ResinStrideEffect) {
                return inst.getAmplifier();
            }
            ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(effect);
            if (key != null && "resin_stride".equals(key.getPath())) {
                return inst.getAmplifier();
            }
        }
        return -1;
    }

    public static boolean hasResinStride(LivingEntity entity) {
        return getActiveAmplifier(entity) >= 0;
    }
}
