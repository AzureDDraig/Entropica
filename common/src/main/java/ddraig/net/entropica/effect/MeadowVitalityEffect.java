package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Meadow Vitality ({@code entropica:meadow_vitality}) — Overgrowth &amp; Vitae Materia
 * restorative blessing of {@code 4.37 Mossy Meadow}.
 * <ul>
 *   <li>Purges {@code Poison} and {@code Wither} on application and continuously shields against
 *       their buildup while active.</li>
 *   <li>Gently restores {@code +1.0F} health and {@code +1} food/saturation every {@code 80} ticks
 *       ({@code 4.0s}), amplified when standing in sunlight!</li>
 * </ul>
 */
public class MeadowVitalityEffect extends MobEffect {

    public static final int COLOR = 0x72BC34;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "meadow_vitality");

    public MeadowVitalityEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        super.onEffectAdded(entity, amplifier);
        if (entity.hasEffect(MobEffects.POISON)) {
            entity.removeEffect(MobEffects.POISON);
        }
        if (entity.hasEffect(MobEffects.WITHER)) {
            entity.removeEffect(MobEffects.WITHER);
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int interval = Math.max(20, 80 >> Math.min(2, amplifier));
        return duration % interval == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.hasEffect(MobEffects.POISON)) {
            entity.removeEffect(MobEffects.POISON);
        }
        if (entity.hasEffect(MobEffects.WITHER)) {
            entity.removeEffect(MobEffects.WITHER);
        }
        boolean sunlit = level.isBrightOutside() && level.canSeeSky(entity.blockPosition());
        float healAmt = sunlit ? 1.5F : 1.0F;
        if (entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(healAmt);
        }
        if (entity instanceof Player player && player.getFoodData().needsFood()) {
            player.getFoodData().eat(1, 0.25F);
        }
        return true;
    }

    public static Holder<MobEffect> resolveHolder() {
        return BuiltInRegistries.MOB_EFFECT.get(EFFECT_ID).orElse(null);
    }
}
