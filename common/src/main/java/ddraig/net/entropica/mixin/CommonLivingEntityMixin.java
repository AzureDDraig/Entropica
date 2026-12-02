package ddraig.net.entropica.mixin;

import ddraig.net.entropica.spell.engine.SpellCombatReactionEngine;
import ddraig.net.entropica.spell.engine.SpellLingeringZoneManager;
import ddraig.net.entropica.util.EntityHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Stealth &amp; Obscuration Mob Detection + Persistent Materia Hex Anti-Milk Mixin:
 * <ul>
 *     <li>Section 6.9 Umbral <i>Shroud of Silence &amp; Stealth</i>: cuts hostile mob AI detection range by an exact 60% (0.40x).</li>
 *     <li>Section 6.12 Arid <i>Sandstorm Veil</i>: cuts hostile mob AI detection range by an exact 50% (0.50x).</li>
 *     <li>Section 5.6 Persistent Indefinite Curses (Anti-Milk Purge Rule): Milk Buckets clear normal non-hex potion effects
 *         while preserving active Materia Hex debuffs on the same tick.</li>
 * </ul>
 */
@Mixin(LivingEntity.class)
public abstract class CommonLivingEntityMixin {

    @Unique
    private static final ThreadLocal<List<MobEffectInstance>> entropica$HEX_CLEAR_SNAPSHOT = new ThreadLocal<>();

    @Unique
    private static final ThreadLocal<List<MobEffectInstance>> entropica$HEX_MILK_USE_SNAPSHOT = new ThreadLocal<>();

    @Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
    private void entropica$reduceUmbralShroudVisibility(@Nullable Entity lookingEntity, CallbackInfoReturnable<Double> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level() != null) {
            long now = self.level().getGameTime();
            var data = EntityHelper.getPersistentData(self);
            if (data.getLong(SpellLingeringZoneManager.TAG_NULL_U_VEIL_UNTIL).orElse(0L) > now) {
                // Section 6.32 Null_U Abyssal Zero-Acoustic Veil: cuts hostile mob detection range by an exact 70% (0.30x)!
                cir.setReturnValue(cir.getReturnValueD() * 0.30D);
            } else if (data.getLong(SpellLingeringZoneManager.TAG_UMBRAL_SHROUD_UNTIL).orElse(0L) > now
                    || data.getLong(SpellLingeringZoneManager.TAG_ABYSS_SHROUD_UNTIL).orElse(0L) > now) {
                // Section 6.9 Umbral Shroud & Section 6.34 Abyss Hadopelagic Trench Shroud: cuts mob detection range by 60% (0.40x)!
                cir.setReturnValue(cir.getReturnValueD() * 0.40D);
            } else if (data.getLong(SpellLingeringZoneManager.TAG_ARID_VEIL_UNTIL).orElse(0L) > now) {
                cir.setReturnValue(cir.getReturnValueD() * 0.50D);
            }

            // Biome #22 Vapor Veil (-55% / -75% in rain, water, or mist) & Mist-Veil Fern crouch stealth (-50%)
            double vaporVeilMult = ddraig.net.entropica.effect.VaporVeilMobEffect.getVisibilityMultiplier(self);
            if (vaporVeilMult < 1.0D) {
                cir.setReturnValue(cir.getReturnValueD() * vaporVeilMult);
            } else if (ddraig.net.entropica.block.biome2.MistVeilFernBlock.hasMistFernCrouchStealth(self)) {
                cir.setReturnValue(cir.getReturnValueD() * 0.50D);
            }
        }
    }

    @Inject(method = "removeAllEffects", at = @At("HEAD"))
    private void entropica$captureHexEffectsBeforeRemoveAll(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level() != null && !self.level().isClientSide() && self.isAlive()
                && SpellCombatReactionEngine.hasAnyActivePersistentHex(self)) {
            entropica$HEX_CLEAR_SNAPSHOT.set(SpellCombatReactionEngine.captureHexEffectsBeforeClear(self));
        } else {
            entropica$HEX_CLEAR_SNAPSHOT.remove();
        }
    }

    @Inject(method = "removeAllEffects", at = @At("RETURN"))
    private void entropica$restoreHexEffectsAfterRemoveAll(CallbackInfoReturnable<Boolean> cir) {
        List<MobEffectInstance> snapshot = entropica$HEX_CLEAR_SNAPSHOT.get();
        entropica$HEX_CLEAR_SNAPSHOT.remove();
        if (snapshot == null) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level() != null && !self.level().isClientSide() && self.isAlive()
                && SpellCombatReactionEngine.hasAnyActivePersistentHex(self)) {
            SpellCombatReactionEngine.restoreHexEffectsAfterClear(self, snapshot);
        }
    }

    @Inject(method = "completeUsingItem", at = @At("HEAD"))
    private void entropica$captureHexEffectsBeforeMilkUse(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level() != null && !self.level().isClientSide() && self.isAlive()
                && self.getUseItem().is(Items.MILK_BUCKET)
                && SpellCombatReactionEngine.hasAnyActivePersistentHex(self)) {
            entropica$HEX_MILK_USE_SNAPSHOT.set(SpellCombatReactionEngine.captureHexEffectsBeforeClear(self));
        } else {
            entropica$HEX_MILK_USE_SNAPSHOT.remove();
        }
    }

    @Inject(method = "completeUsingItem", at = @At("RETURN"))
    private void entropica$restoreHexEffectsAfterMilkUse(CallbackInfo ci) {
        List<MobEffectInstance> snapshot = entropica$HEX_MILK_USE_SNAPSHOT.get();
        entropica$HEX_MILK_USE_SNAPSHOT.remove();
        if (snapshot == null) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level() != null && !self.level().isClientSide() && self.isAlive()
                && SpellCombatReactionEngine.hasAnyActivePersistentHex(self)) {
            SpellCombatReactionEngine.restoreHexEffectsAfterClear(self, snapshot);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void entropica$tickBiomeEnvironmentalPhysics(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        ddraig.net.entropica.worldgen.biome.EntropicaBiomeEnvironmentHandler.tickLivingEntity(self);
        ddraig.net.entropica.item.biome18.CloudStepCramponsItem.tickCramponMovement(self);
    }
}
