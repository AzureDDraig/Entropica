package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;

/**
 * Rift-Stride ({@code entropica:rift_stride}) — spatial low-gravity & void-chasm blessing
 * of 3.26 Void-Cracked Alpine, brewed from Void-Weaver Vines or uncorked from Null Draught Ampoules.
 * <ul>
 *   <li>Clears hostile {@code Levitation} and protects against Gravity-Shear Rift Traps.</li>
 *   <li>Grants {@code +0.14} Jump Strength per level and {@code +8.0} Safe Fall Distance.</li>
 *   <li>While airborne and not crouching, caps downward fall speed to {@code -0.10} blocks/tick
 *       for controlled chasm gliding (crouch to drop freely) and resets fall distance.</li>
 * </ul>
 */
public class RiftStrideEffect extends MobEffect {

    public static final int COLOR = 0xB45AF8;
    public static final double MAX_GLIDE_FALL_SPEED = -0.10D;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rift_stride");
    public static final ResourceLocation MOD_JUMP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rift_stride_jump");
    public static final ResourceLocation MOD_SAFE_FALL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rift_stride_safe_fall");

    public RiftStrideEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
        this.addAttributeModifier(
                Attributes.JUMP_STRENGTH,
                MOD_JUMP_ID,
                0.14D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.SAFE_FALL_DISTANCE,
                MOD_SAFE_FALL_ID,
                8.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
    }

    public static double computeJumpBonus(int amplifier) {
        return 0.14D * (Math.max(0, amplifier) + 1);
    }

    public static double computeSafeFallBonus(int amplifier) {
        return 8.0D + 4.0D * Math.max(0, amplifier);
    }

    @Override
    public void createModifiers(int amplifier, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(
                Attributes.JUMP_STRENGTH,
                new AttributeModifier(MOD_JUMP_ID, computeJumpBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
        consumer.accept(
                Attributes.SAFE_FALL_DISTANCE,
                new AttributeModifier(MOD_SAFE_FALL_ID, computeSafeFallBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
    }

    @Override
    public void addAttributeModifiers(AttributeMap attributeMap, int amplifier) {
        super.addAttributeModifiers(attributeMap, amplifier);
        AttributeInstance jumpInst = attributeMap.getInstance(Attributes.JUMP_STRENGTH);
        if (jumpInst != null) {
            jumpInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_JUMP_ID, computeJumpBonus(amplifier), AttributeModifier.Operation.ADD_VALUE));
        }
        AttributeInstance safeFallInst = attributeMap.getInstance(Attributes.SAFE_FALL_DISTANCE);
        if (safeFallInst != null) {
            safeFallInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_SAFE_FALL_ID, computeSafeFallBonus(amplifier), AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.hasEffect(MobEffects.LEVITATION)) {
            entity.removeEffect(MobEffects.LEVITATION);
        }

        if (canApplyRiftGlide(entity) && entity.getDeltaMovement().y < MAX_GLIDE_FALL_SPEED) {
            Vec3 dm = entity.getDeltaMovement();
            entity.setDeltaMovement(dm.x, MAX_GLIDE_FALL_SPEED, dm.z);
            entity.hurtMarked = true;
            entity.resetFallDistance();
            if (level.getGameTime() % 6L == 0L) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                        entity.getX(), entity.getY() + 0.08D, entity.getZ(),
                        1, 0.18D, 0.04D, 0.18D, 0.01D);
            }
        }
        return true;
    }

    public static void tickClientAndServerGlide(LivingEntity entity) {
        if (entity == null || entity.level() == null || !hasRiftStride(entity)) {
            return;
        }
        if (!entity.level().isClientSide() && entity.hasEffect(MobEffects.LEVITATION)) {
            entity.removeEffect(MobEffects.LEVITATION);
        }
        if (canApplyRiftGlide(entity) && entity.getDeltaMovement().y < MAX_GLIDE_FALL_SPEED) {
            Vec3 dm = entity.getDeltaMovement();
            entity.setDeltaMovement(dm.x, MAX_GLIDE_FALL_SPEED, dm.z);
            if (!entity.level().isClientSide() && !entity.isClientAuthoritative()) {
                entity.hurtMarked = true;
            }
            entity.resetFallDistance();
        }
    }

    private static boolean canApplyRiftGlide(LivingEntity entity) {
        if (entity.onGround()
                || entity.isShiftKeyDown()
                || entity.isInWater()
                || entity.isInLava()
                || entity.onClimbable()
                || entity.isPassenger()
                || entity.isFallFlying()) {
            return false;
        }
        return !(entity instanceof Player player && player.getAbilities().flying);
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
            if (inst.getEffect().value() instanceof RiftStrideEffect) {
                return inst.getAmplifier();
            }
        }
        return -1;
    }

    public static boolean hasRiftStride(LivingEntity entity) {
        return getActiveAmplifier(entity) >= 0;
    }
}
