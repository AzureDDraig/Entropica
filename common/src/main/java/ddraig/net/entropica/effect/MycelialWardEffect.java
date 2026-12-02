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
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Mycelial Ward ({@code entropica:mycelial_ward}) — golden Spore &amp; Taiga Materia woodland
 * clarity and trail-warden blessing of 3.29 Spore-Wood Alpine, radiated by Spore-Warden Lanterns
 * and brewed into Spore-Pine Draught Ampoules.
 * <ul>
 *   <li>Grants {@code +20%} Movement Speed ({@code +10%} per extra level, {@code ADD_MULTIPLIED_TOTAL}).</li>
 *   <li>Grants {@code +0.25} Knockback Resistance ({@code ADD_VALUE}) and {@code +2.0} Safe Fall Distance ({@code ADD_VALUE}).</li>
 *   <li>Every {@code 20} ticks, clears {@code Nausea}, {@code Poison}, and {@code Blindness}, thaws
 *       freeze buildup, and outlines hostile {@link Enemy} monsters within {@code 12.0} blocks with
 *       {@code Glowing} ({@code 50} ticks) through dense yellow spore mist.</li>
 * </ul>
 */
public class MycelialWardEffect extends MobEffect {

    public static final int COLOR = 0xDAC640;
    public static final double THREAT_OUTLINE_RADIUS = 12.0D;
    public static final int THREAT_GLOW_TICKS = 50;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_ward");
    public static final ResourceLocation MOD_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_ward_speed");
    public static final ResourceLocation MOD_KNOCKBACK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_ward_knockback_resistance");
    public static final ResourceLocation MOD_SAFE_FALL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycelial_ward_safe_fall_distance");

    public MycelialWardEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                MOD_SPEED_ID,
                0.20D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.KNOCKBACK_RESISTANCE,
                MOD_KNOCKBACK_ID,
                0.25D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.SAFE_FALL_DISTANCE,
                MOD_SAFE_FALL_ID,
                2.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
    }

    public static double computeSpeedBonus(int amplifier) {
        return 0.20D + 0.10D * Math.max(0, amplifier);
    }

    public static double computeKnockbackResistanceBonus(int amplifier) {
        return 0.25D;
    }

    public static double computeSafeFallBonus(int amplifier) {
        return 2.0D;
    }

    @Override
    public void createModifiers(int amplifier, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(
                Attributes.MOVEMENT_SPEED,
                new AttributeModifier(MOD_SPEED_ID, computeSpeedBonus(amplifier), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
        );
        consumer.accept(
                Attributes.KNOCKBACK_RESISTANCE,
                new AttributeModifier(MOD_KNOCKBACK_ID, computeKnockbackResistanceBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
        consumer.accept(
                Attributes.SAFE_FALL_DISTANCE,
                new AttributeModifier(MOD_SAFE_FALL_ID, computeSafeFallBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
    }

    @Override
    public void addAttributeModifiers(AttributeMap attributeMap, int amplifier) {
        super.addAttributeModifiers(attributeMap, amplifier);
        AttributeInstance speedInst = attributeMap.getInstance(Attributes.MOVEMENT_SPEED);
        if (speedInst != null) {
            speedInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_SPEED_ID, computeSpeedBonus(amplifier), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        AttributeInstance kbInst = attributeMap.getInstance(Attributes.KNOCKBACK_RESISTANCE);
        if (kbInst != null) {
            kbInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_KNOCKBACK_ID, computeKnockbackResistanceBonus(amplifier), AttributeModifier.Operation.ADD_VALUE));
        }
        AttributeInstance safeFallInst = attributeMap.getInstance(Attributes.SAFE_FALL_DISTANCE);
        if (safeFallInst != null) {
            safeFallInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_SAFE_FALL_ID, computeSafeFallBonus(amplifier), AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.hasEffect(MobEffects.NAUSEA)) {
            entity.removeEffect(MobEffects.NAUSEA);
        }
        if (entity.hasEffect(MobEffects.POISON)) {
            entity.removeEffect(MobEffects.POISON);
        }
        if (entity.hasEffect(MobEffects.BLINDNESS)) {
            entity.removeEffect(MobEffects.BLINDNESS);
        }

        int frozen = entity.getTicksFrozen();
        if (frozen > 0) {
            entity.setTicksFrozen(Math.max(0, frozen - 40));
        }

        if (!(entity instanceof Enemy)) {
            AABB scanBox = entity.getBoundingBox().inflate(THREAT_OUTLINE_RADIUS);
            double maxDistSq = (THREAT_OUTLINE_RADIUS + 0.5D) * (THREAT_OUTLINE_RADIUS + 0.5D);
            List<LivingEntity> threats = level.getEntitiesOfClass(LivingEntity.class, scanBox,
                    e -> e != entity
                            && e instanceof Enemy
                            && e.isAlive()
                            && !e.isSpectator()
                            && e.distanceToSqr(entity) <= maxDistSq);
            for (LivingEntity threat : threats) {
                threat.addEffect(new MobEffectInstance(MobEffects.GLOWING, THREAT_GLOW_TICKS, 0, true, false, true));
            }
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
            if (effect instanceof MycelialWardEffect) {
                return inst.getAmplifier();
            }
            ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(effect);
            if (key != null && "mycelial_ward".equals(key.getPath())) {
                return inst.getAmplifier();
            }
        }
        return -1;
    }

    public static boolean hasMycelialWard(LivingEntity entity) {
        return getActiveAmplifier(entity) >= 0;
    }
}
