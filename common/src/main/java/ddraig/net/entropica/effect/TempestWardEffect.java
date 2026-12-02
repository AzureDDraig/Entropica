package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.function.BiConsumer;

/**
 * Tempest Ward ({@code entropica:tempest_ward}) — cyan storm-grounding Aegis &amp; Aura Materia
 * ridge blessing of 3.28 Storm-Swept Ridges, pulsed by Storm-Ridge Lanterns, Fulgurite Storm-Maces,
 * Gale-Anchor Crampons, and Tempest-Ward Draught Ampoules.
 * <ul>
 *   <li>Grants {@code +4.0} Armor per level ({@code ADD_VALUE}).</li>
 *   <li>Grants {@code +0.50} Knockback Resistance ({@code ADD_VALUE}).</li>
 *   <li>Grants {@code +0.12} Movement Speed per level ({@code ADD_MULTIPLIED_TOTAL}).</li>
 *   <li>Every {@code 20} ticks, thaws {@code 40} ticks of freeze buildup.</li>
 * </ul>
 */
public class TempestWardEffect extends MobEffect {

    public static final int COLOR = 0x4CC6F8;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tempest_ward");
    public static final ResourceLocation MOD_ARMOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tempest_ward_armor");
    public static final ResourceLocation MOD_KNOCKBACK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tempest_ward_knockback_resistance");
    public static final ResourceLocation MOD_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "tempest_ward_movement_speed");

    public TempestWardEffect() {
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
                0.50D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                MOD_SPEED_ID,
                0.12D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }

    public static double computeArmorBonus(int amplifier) {
        return 4.0D * (Math.max(0, amplifier) + 1);
    }

    public static double computeKnockbackResistanceBonus(int amplifier) {
        return 0.50D;
    }

    public static double computeSpeedBonus(int amplifier) {
        return 0.12D * (Math.max(0, amplifier) + 1);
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
        consumer.accept(
                Attributes.MOVEMENT_SPEED,
                new AttributeModifier(MOD_SPEED_ID, computeSpeedBonus(amplifier), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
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
        AttributeInstance speedInst = attributeMap.getInstance(Attributes.MOVEMENT_SPEED);
        if (speedInst != null) {
            speedInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_SPEED_ID, computeSpeedBonus(amplifier), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        int frozen = entity.getTicksFrozen();
        if (frozen > 0) {
            entity.setTicksFrozen(Math.max(0, frozen - 40));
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
            if (inst.getEffect().value() instanceof TempestWardEffect) {
                return inst.getAmplifier();
            }
        }
        return -1;
    }

    public static boolean hasTempestWard(LivingEntity entity) {
        return getActiveAmplifier(entity) >= 0;
    }
}
