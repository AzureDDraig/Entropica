package ddraig.net.entropica.effect;

import ddraig.net.entropica.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * Aura Crest — pearlescent rose-gold mountaineer blessing of 2.18 Aura-Glazed Peak,
 * uncorked from Aura Draught Ampoules and brewed from Aura-Glazed Pinions.
 * Quickens stride (+15% Movement Speed), elevates leap power (+0.16 Jump Strength),
 * extends safe fall distance (+5.0), clears freeze buildup and Mining Fatigue,
 * and gently cushions steep descents when not sneaking.
 */
public class AuraCrestEffect extends MobEffect {

    public static final ResourceLocation MOD_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "aura_crest_speed");
    public static final ResourceLocation MOD_JUMP_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "aura_crest_jump");
    public static final ResourceLocation MOD_SAFE_FALL_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "aura_crest_safe_fall");

    public AuraCrestEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF48FB1);
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                MOD_SPEED_ID,
                0.15D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.JUMP_STRENGTH,
                MOD_JUMP_ID,
                0.16D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.SAFE_FALL_DISTANCE,
                MOD_SAFE_FALL_ID,
                5.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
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
        if (entity.hasEffect(MobEffects.MINING_FATIGUE)) {
            entity.removeEffect(MobEffects.MINING_FATIGUE);
        }
        if (entity.fallDistance > 3.0D && entity.getDeltaMovement().y < -0.24D && !entity.isShiftKeyDown()) {
            Vec3 dm = entity.getDeltaMovement();
            entity.setDeltaMovement(dm.x, Math.max(dm.y * 0.72D, -0.24D), dm.z);
            entity.hurtMarked = true;
            entity.resetFallDistance();
            if (level.getGameTime() % 4L == 0L) {
                level.sendParticles(ParticleTypes.CLOUD,
                        entity.getX(), entity.getY() + 0.1D, entity.getZ(),
                        1, 0.18D, 0.05D, 0.18D, 0.01D);
            }
        }
        return true;
    }

    public static boolean hasAuraCrest(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        MobEffect target = ModEffects.AURA_CREST.isBound()
                ? ModEffects.AURA_CREST.get()
                : BuiltInRegistries.MOB_EFFECT
                        .getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "aura_crest"))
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
