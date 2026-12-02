package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModEffects;
import ddraig.net.entropica.spell.engine.SpellLingeringZoneManager;
import ddraig.net.entropica.util.EntityHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.function.BiConsumer;

/**
 * Umbral Aegis — Eclipse & Aegis Materia ridge-warden blessing of 3.21 Shaded Ridge,
 * uncorked from Penumbra Draught Ampoules, radiated by Eclipse Ridge Lanterns, and brewed
 * from Eclipse Ibex Horns.
 * Grants +4 Armor (+2 per amplifier -> +6 Strong), -50% Fall Damage (+2 Safe Fall Distance),
 * cleanses Blindness & Darkness every tick, sustains flicker-free Night Vision (>= 260 ticks),
 * and cuts hostile monster visibility & aggro detection range (-35% Normal, -50%+ Strong).
 */
public class UmbralAegisEffect extends MobEffect {

    public static final ResourceLocation MOD_ARMOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "umbral_aegis_armor");
    public static final ResourceLocation MOD_FALL_DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "umbral_aegis_fall_damage");
    public static final ResourceLocation MOD_SAFE_FALL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "umbral_aegis_safe_fall");

    public UmbralAegisEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x7C3AED);
        this.addAttributeModifier(
                Attributes.ARMOR,
                MOD_ARMOR_ID,
                4.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.FALL_DAMAGE_MULTIPLIER,
                MOD_FALL_DAMAGE_ID,
                -0.50D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.SAFE_FALL_DISTANCE,
                MOD_SAFE_FALL_ID,
                2.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
    }

    public static double computeArmorBonus(int amplifier) {
        return 4.0D + 2.0D * Math.max(0, amplifier);
    }

    public static double computeSafeFallBonus(int amplifier) {
        return 2.0D + 1.0D * Math.max(0, amplifier);
    }

    @Override
    public void createModifiers(int amplifier, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(
                Attributes.ARMOR,
                new AttributeModifier(MOD_ARMOR_ID, computeArmorBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
        consumer.accept(
                Attributes.FALL_DAMAGE_MULTIPLIER,
                new AttributeModifier(MOD_FALL_DAMAGE_ID, -0.50D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
        );
        consumer.accept(
                Attributes.SAFE_FALL_DISTANCE,
                new AttributeModifier(MOD_SAFE_FALL_ID, computeSafeFallBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
    }

    @Override
    public void addAttributeModifiers(AttributeMap attributeMap, int amplifier) {
        super.addAttributeModifiers(attributeMap, amplifier);
        AttributeInstance armorInst = attributeMap.getInstance(Attributes.ARMOR);
        if (armorInst != null) {
            armorInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_ARMOR_ID,
                    computeArmorBonus(amplifier),
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }
        AttributeInstance fallMultInst = attributeMap.getInstance(Attributes.FALL_DAMAGE_MULTIPLIER);
        if (fallMultInst != null) {
            fallMultInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_FALL_DAMAGE_ID,
                    -0.50D,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            ));
        }
        AttributeInstance safeFallInst = attributeMap.getInstance(Attributes.SAFE_FALL_DISTANCE);
        if (safeFallInst != null) {
            safeFallInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_SAFE_FALL_ID,
                    computeSafeFallBonus(amplifier),
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.hasEffect(MobEffects.BLINDNESS)) {
            entity.removeEffect(MobEffects.BLINDNESS);
        }
        if (entity.hasEffect(MobEffects.DARKNESS)) {
            entity.removeEffect(MobEffects.DARKNESS);
        }

        // Maintain smooth, flicker-free Night Vision (>= 260 ticks buffer)
        MobEffectInstance currentNv = entity.getEffect(MobEffects.NIGHT_VISION);
        if (currentNv == null || currentNv.getDuration() < 265) {
            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 320, 0, true, false, false));
        }

        // Refresh pre-detection stealth shroud visibility hook in CommonLivingEntityMixin
        long now = level.getGameTime();
        CompoundTag data = EntityHelper.getPersistentData(entity);
        String stealthKey = amplifier >= 1
                ? SpellLingeringZoneManager.TAG_UMBRAL_SHROUD_UNTIL
                : SpellLingeringZoneManager.TAG_ARID_VEIL_UNTIL;
        long prevUntil = data.getLong(stealthKey).orElse(0L);
        if (prevUntil < now + 15L) {
            data.putLong(stealthKey, now + 15L);
        }

        // Periodically shed distant unprovoked monster aggro (-35% Normal, -50% Strong)
        if ((now + entity.getId()) % 10L == 0L) {
            double rangeMult = amplifier >= 1 ? 0.50D : 0.65D;
            for (Mob mob : level.getEntitiesOfClass(
                    Mob.class,
                    entity.getBoundingBox().inflate(32.0D),
                    m -> m.isAlive() && m.getTarget() == entity && m.getLastHurtByMob() != entity
            )) {
                double effectiveRange = mob.getAttributeValue(Attributes.FOLLOW_RANGE) * rangeMult;
                if (mob.distanceToSqr(entity) > effectiveRange * effectiveRange) {
                    mob.setTarget(null);
                    mob.getNavigation().stop();
                }
            }
        }

        return true;
    }

    public static Holder<MobEffect> resolveHolder() {
        if (ModEffects.UMBRAL_AEGIS.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.UMBRAL_AEGIS.get());
        }
        MobEffect fallback = BuiltInRegistries.MOB_EFFECT
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "umbral_aegis"))
                .orElse(null);
        return fallback != null ? BuiltInRegistries.MOB_EFFECT.wrapAsHolder(fallback) : null;
    }

    public static boolean hasUmbralAegis(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        MobEffect target = ModEffects.UMBRAL_AEGIS.isBound()
                ? ModEffects.UMBRAL_AEGIS.get()
                : BuiltInRegistries.MOB_EFFECT
                        .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "umbral_aegis"))
                        .orElse(null);
        if (target == null) {
            return false;
        }
        for (MobEffectInstance inst : entity.getActiveEffects()) {
            if (inst.getEffect().value() == target) {
                return true;
            }
        }
        return false;
    }
}
