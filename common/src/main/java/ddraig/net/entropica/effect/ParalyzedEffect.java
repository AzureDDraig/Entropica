package ddraig.net.entropica.effect;

import ddraig.net.entropica.spell.engine.SpellCombatReactionEngine;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public class ParalyzedEffect extends MobEffect {

    public ParalyzedEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        if (!entity.level().isClientSide()) {
            MobEffectInstance self = entity.getEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
            int rem = self != null ? Math.min(2, Math.max(1, self.getDuration())) : 2;
            entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, rem, 255, false, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, rem, 250, false, false, false));
        }
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        MobEffectInstance self = entity.getEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
        int rem = self != null ? Math.min(2, Math.max(1, self.getDuration())) : 2;
        entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, rem, 255, false, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, rem, 250, false, false, false));
        if (entity instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setAggressive(false);
            if (mob.isUsingItem()) {
                mob.stopUsingItem();
            }
            if (!SpellCombatReactionEngine.isBossEntity(level, mob)) {
                Vec3 vel = mob.getDeltaMovement();
                mob.setDeltaMovement(0.0D, Math.min(0.0D, vel.y), 0.0D);
                mob.hasImpulse = true;
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration > 0;
    }
}
