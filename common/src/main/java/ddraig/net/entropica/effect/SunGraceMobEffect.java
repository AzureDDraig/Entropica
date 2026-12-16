package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Sun-Grace ({@code entropica:sun_grace}) — Vitae &amp; Overgrowth Materia solar blessing
 * brewed from {@code Sun-Chalice Lily} and {@code Golden Pollen} in {@code 4.43 Radiant Fields}.
 * <ul>
 *   <li>Purges {@code Poison}, {@code Wither}, {@code Nausea}, and {@code Weakness} on application
 *       and continuously wards against toxin buildup while active.</li>
 *   <li>Restores {@code +1.5F} HP every {@code 60} ticks ({@code +2.0F} in direct sunlight) and
 *       gently mends {@code +1} durability on worn gear in direct daylight every {@code 120} ticks.</li>
 * </ul>
 */
public class SunGraceMobEffect extends MobEffect {

    public static final int COLOR = 0xF8CC46;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sun_grace");

    private static final EquipmentSlot[] MEND_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND,
            EquipmentSlot.OFFHAND
    };

    public SunGraceMobEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }

    public static void purgeToxins(LivingEntity entity) {
        if (entity.hasEffect(MobEffects.POISON)) {
            entity.removeEffect(MobEffects.POISON);
        }
        if (entity.hasEffect(MobEffects.WITHER)) {
            entity.removeEffect(MobEffects.WITHER);
        }
        if (entity.hasEffect(MobEffects.NAUSEA)) {
            entity.removeEffect(MobEffects.NAUSEA);
        }
        if (entity.hasEffect(MobEffects.WEAKNESS)) {
            entity.removeEffect(MobEffects.WEAKNESS);
        }
    }

    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        super.onEffectAdded(entity, amplifier);
        purgeToxins(entity);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int interval = Math.max(20, 60 >> Math.min(2, amplifier));
        return duration % interval == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        purgeToxins(entity);
        boolean sunlit = level.isBrightOutside() && level.canSeeSky(entity.blockPosition().above());
        float healAmt = sunlit ? 2.0F : 1.5F;
        if (entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(healAmt);
        }
        if (sunlit && entity.tickCount % 120 < 60) {
            for (EquipmentSlot slot : MEND_SLOTS) {
                ItemStack piece = entity.getItemBySlot(slot);
                if (!piece.isEmpty() && piece.isDamaged()) {
                    piece.setDamageValue(Math.max(0, piece.getDamageValue() - 1));
                    break;
                }
            }
        }
        return true;
    }

    public static Holder<MobEffect> resolveHolder() {
        return BuiltInRegistries.MOB_EFFECT.get(EFFECT_ID).orElse(null);
    }
}
