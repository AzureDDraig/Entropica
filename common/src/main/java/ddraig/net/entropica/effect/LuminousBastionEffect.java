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

import java.util.function.BiConsumer;

/**
 * Luminous Bastion ({@code entropica:luminous_bastion}) — warm golden Vitae &amp; Aegis Materia
 * mountain sanctuary blessing of 3.27 Luminous Crags, radiated by Luminous Crag Lanterns and
 * brewed from Vitae Orchids or Kintsugi Sapphires.
 * <ul>
 *   <li>Grants {@code +4.0} Armor ({@code +2.0} per extra amplifier &rarr; {@code +6.0} Strong).</li>
 *   <li>Grants {@code +0.35} Knockback Resistance.</li>
 *   <li>Continuously purges {@code Wither} and {@code ticksFrozen}.</li>
 *   <li>Restores {@code 1.0F} health every {@code 50} ticks ({@code 25} ticks Strong).</li>
 * </ul>
 */
public class LuminousBastionEffect extends MobEffect {

    public static final int COLOR = 0xF6C85C;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "luminous_bastion");
    public static final ResourceLocation MOD_ARMOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "luminous_bastion_armor");
    public static final ResourceLocation MOD_KNOCKBACK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "luminous_bastion_knockback_resistance");

    public LuminousBastionEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
        this.addAttributeModifier(
                Attributes.ARMOR,
                MOD_ARMOR_ID,
                4.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.KNOCKBACK_RESISTANCE,
                MOD_KNOCKBACK_ID,
                0.35D,
                AttributeModifier.Operation.ADD_VALUE
        );
    }

    public static double computeArmorBonus(int amplifier) {
        return 4.0D + 2.0D * Math.max(0, amplifier);
    }

    public static double computeKnockbackResistanceBonus(int amplifier) {
        return 0.35D;
    }

    @Override
    public void createModifiers(int amplifier, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(
                Attributes.ARMOR,
                new AttributeModifier(MOD_ARMOR_ID, computeArmorBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
        consumer.accept(
                Attributes.KNOCKBACK_RESISTANCE,
                new AttributeModifier(MOD_KNOCKBACK_ID, computeKnockbackResistanceBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
    }

    @Override
    public void addAttributeModifiers(AttributeMap attributeMap, int amplifier) {
        super.addAttributeModifiers(attributeMap, amplifier);
        AttributeInstance armorInst = attributeMap.getInstance(Attributes.ARMOR);
        if (armorInst != null) {
            armorInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_ARMOR_ID, computeArmorBonus(amplifier), AttributeModifier.Operation.ADD_VALUE));
        }
        AttributeInstance kbInst = attributeMap.getInstance(Attributes.KNOCKBACK_RESISTANCE);
        if (kbInst != null) {
            kbInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_KNOCKBACK_ID, computeKnockbackResistanceBonus(amplifier), AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.hasEffect(MobEffects.WITHER)) {
            entity.removeEffect(MobEffects.WITHER);
        }
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        int healInterval = amplifier >= 1 ? 25 : 50;
        if (entity.tickCount % healInterval == 0 && entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(1.0F);
        }
        return true;
    }

    public static Holder<MobEffect> resolveHolder() {
        if (ModEffects.LUMINOUS_BASTION.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.LUMINOUS_BASTION.get());
        }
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
            if (inst.getEffect().value() instanceof LuminousBastionEffect) {
                return inst.getAmplifier();
            }
        }
        return -1;
    }

    public static boolean hasLuminousBastion(LivingEntity entity) {
        return getActiveAmplifier(entity) >= 0;
    }
}
