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
 * Hadal Buoyancy ({@code entropica:hadal_buoyancy}) — Abyss &amp; Taiga Materia deep-diving
 * pressure ward of {@code 3.36 Cold Abyssal Chasm}.
 * <ul>
 *   <li>Replenishes air supply underwater (native {@code Water Breathing} behavior) and negates
 *       Heavy-Water chasm pressure.</li>
 *   <li>Clears {@code Mining Fatigue} and cold-water freeze buildup while submerged or underground.</li>
 * </ul>
 */
public class HadalBuoyancyEffect extends MobEffect {

    public static final int COLOR = 0x228B9E;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "hadal_buoyancy");

    public HadalBuoyancyEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        super.onEffectAdded(entity, amplifier);
        entity.setTicksFrozen(0);
        entity.setIsInPowderSnow(false);
        if (entity.hasEffect(MobEffects.MINING_FATIGUE)) {
            entity.removeEffect(MobEffects.MINING_FATIGUE);
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        entity.setIsInPowderSnow(false);
        if (entity.getAirSupply() < entity.getMaxAirSupply()) {
            entity.setAirSupply(entity.getMaxAirSupply());
        }
        if (entity.hasEffect(MobEffects.MINING_FATIGUE)) {
            entity.removeEffect(MobEffects.MINING_FATIGUE);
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
            if (effect instanceof HadalBuoyancyEffect) {
                return inst.getAmplifier();
            }
            ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(effect);
            if (key != null && "hadal_buoyancy".equals(key.getPath())) {
                return inst.getAmplifier();
            }
        }
        return -1;
    }

    public static boolean hasHadalBuoyancy(LivingEntity entity) {
        return getActiveAmplifier(entity) >= 0;
    }
}
