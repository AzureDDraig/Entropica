package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModEffects;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * Sepulcher-Ward ({@code entropica:sepulcher_ward}) — Barrow &amp; Overgrowth Materia
 * burial-heath ward of {@code 4.41 Barrow Heath}, sister draught to {@code Mire-Ward}.
 * <ul>
 *   <li>Grants {@code +4} ({@code +6} Strong) Armor Toughness and {@code +50%} Knockback Resistance.</li>
 *   <li>Passively purges {@code Hunger}, {@code Darkness}, and {@code Blindness}.</li>
 *   <li>Maintains Shroud-Proof Tomb-Sight ({@code Night Vision}) that cannot be snuffed out
 *       by the {@code Sepulcher Shroud} inside Long-Barrow tombs!</li>
 * </ul>
 */
public class SepulcherWardMobEffect extends MobEffect {

    public static final int COLOR = 0x6BAE88;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sepulcher_ward");
    public static final ResourceLocation MOD_TOUGHNESS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sepulcher_ward_toughness");
    public static final ResourceLocation MOD_KNOCKBACK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sepulcher_ward_knockback");

    public SepulcherWardMobEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
        this.addAttributeModifier(
                Attributes.ARMOR_TOUGHNESS,
                MOD_TOUGHNESS_ID,
                4.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.KNOCKBACK_RESISTANCE,
                MOD_KNOCKBACK_ID,
                0.50D,
                AttributeModifier.Operation.ADD_VALUE
        );
    }

    public static double computeToughnessBonus(int amplifier) {
        return amplifier >= 1 ? 6.0D : 4.0D;
    }

    public static double computeKnockbackBonus(int amplifier) {
        return amplifier >= 1 ? 0.65D : 0.50D;
    }

    @Override
    public void createModifiers(int amplifier, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(
                Attributes.ARMOR_TOUGHNESS,
                new AttributeModifier(MOD_TOUGHNESS_ID, computeToughnessBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
        consumer.accept(
                Attributes.KNOCKBACK_RESISTANCE,
                new AttributeModifier(MOD_KNOCKBACK_ID, computeKnockbackBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
    }

    @Override
    public void addAttributeModifiers(AttributeMap attributeMap, int amplifier) {
        super.addAttributeModifiers(attributeMap, amplifier);
        AttributeInstance toughnessInst = attributeMap.getInstance(Attributes.ARMOR_TOUGHNESS);
        if (toughnessInst != null) {
            toughnessInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_TOUGHNESS_ID, computeToughnessBonus(amplifier), AttributeModifier.Operation.ADD_VALUE));
        }
        AttributeInstance kbInst = attributeMap.getInstance(Attributes.KNOCKBACK_RESISTANCE);
        if (kbInst != null) {
            kbInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_KNOCKBACK_ID, computeKnockbackBonus(amplifier), AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.hasEffect(MobEffects.HUNGER)) {
            entity.removeEffect(MobEffects.HUNGER);
        }
        if (entity.hasEffect(MobEffects.DARKNESS)) {
            entity.removeEffect(MobEffects.DARKNESS);
        }
        if (entity.hasEffect(MobEffects.BLINDNESS)) {
            entity.removeEffect(MobEffects.BLINDNESS);
        }

        // Maintain steady Shroud-Proof Tomb-Sight (> 220 ticks prevents vanilla Night Vision flicker!)
        MobEffectInstance nv = entity.getEffect(MobEffects.NIGHT_VISION);
        if (nv == null || nv.getDuration() < 240) {
            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 310, 0, true, false, false));
        }
        return true;
    }

    public static Holder<MobEffect> resolveHolder() {
        if (ModEffects.SEPULCHER_WARD != null && ModEffects.SEPULCHER_WARD.isPresent()) {
            Optional<Holder.Reference<MobEffect>> ref = BuiltInRegistries.MOB_EFFECT.get(EFFECT_ID);
            if (ref.isPresent()) {
                return ref.get();
            }
        }
        return BuiltInRegistries.MOB_EFFECT.get(EFFECT_ID).orElse(null);
    }

    public static boolean hasSepulcherWard(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        Holder<MobEffect> holder = resolveHolder();
        return holder != null && entity.hasEffect(holder);
    }
}
