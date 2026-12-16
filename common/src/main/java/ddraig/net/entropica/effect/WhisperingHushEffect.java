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

/**
 * Whispering Hush ({@code entropica:whispering_hush}) — Abyss &amp; Overgrowth Materia
 * stealth &amp; grove-pool blessing of {@code 4.38 Whispering Grove}.
 * <ul>
 *   <li>Shields against {@code Whispering Grove} nighttime pool Undertow chill ({@code Slowness}).</li>
 *   <li>Restores air supply while wading or diving in woodland spring pools and muffles movement noise.</li>
 * </ul>
 */
public class WhisperingHushEffect extends MobEffect {

    public static final int COLOR = 0x44C8C0;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "whispering_hush");

    public WhisperingHushEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.isInWater()) {
            if (entity.getAirSupply() < entity.getMaxAirSupply()) {
                entity.setAirSupply(Math.min(entity.getMaxAirSupply(), entity.getAirSupply() + 40));
            }
            if (entity.hasEffect(MobEffects.SLOWNESS)) {
                entity.removeEffect(MobEffects.SLOWNESS);
            }
        }
        return true;
    }

    public static Holder<MobEffect> resolveHolder() {
        return BuiltInRegistries.MOB_EFFECT.get(EFFECT_ID).orElse(null);
    }

    public static boolean hasWhisperingHush(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        Holder<MobEffect> holder = resolveHolder();
        return holder != null && entity.hasEffect(holder);
    }
}
