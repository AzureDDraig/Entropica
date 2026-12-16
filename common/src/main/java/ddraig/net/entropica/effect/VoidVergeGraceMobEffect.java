package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * Void-Verge Grace ({@code entropica:void_verge_grace}) — {@code Null-U + Overgrowth} Materia
 * spatial-safety ward of {@code 4.42 Void-Touched Grasslands}, sister draught to {@code Mire-Ward}
 * and {@code Sepulcher-Ward}.
 * <ul>
 *   <li>Grants {@code +0.5} Step Height and {@code +16} Safe Fall Distance (cushioned falls).</li>
 *   <li>Passively purges {@code Levitation}, {@code Slowness}, and {@code Weakness}.</li>
 *   <li><b>Emergency Chasm Blink-Save</b>: Remembers your last safe solid footing and automatically
 *       phase-blinks you back up to solid ground if you plummet deep into a sinkhole or below the world!</li>
 * </ul>
 */
public class VoidVergeGraceMobEffect extends MobEffect {

    public static final int COLOR = 0x9868EE;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_verge_grace");
    public static final ResourceLocation MOD_STEP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_verge_grace_step");
    public static final ResourceLocation MOD_SAFE_FALL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_verge_grace_safe_fall");

    private static final Map<UUID, BlockPos> LAST_SAFE_LEDGE = new ConcurrentHashMap<>();

    public VoidVergeGraceMobEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
        this.addAttributeModifier(
                Attributes.STEP_HEIGHT,
                MOD_STEP_ID,
                0.5D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.SAFE_FALL_DISTANCE,
                MOD_SAFE_FALL_ID,
                16.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
    }

    @Override
    public void createModifiers(int amplifier, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(
                Attributes.STEP_HEIGHT,
                new AttributeModifier(MOD_STEP_ID, 0.5D, AttributeModifier.Operation.ADD_VALUE)
        );
        consumer.accept(
                Attributes.SAFE_FALL_DISTANCE,
                new AttributeModifier(MOD_SAFE_FALL_ID, 16.0D + amplifier * 8.0D, AttributeModifier.Operation.ADD_VALUE)
        );
    }

    @Override
    public void addAttributeModifiers(AttributeMap attributeMap, int amplifier) {
        super.addAttributeModifiers(attributeMap, amplifier);
        AttributeInstance stepInst = attributeMap.getInstance(Attributes.STEP_HEIGHT);
        if (stepInst != null) {
            stepInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_STEP_ID, 0.5D, AttributeModifier.Operation.ADD_VALUE));
        }
        AttributeInstance fallInst = attributeMap.getInstance(Attributes.SAFE_FALL_DISTANCE);
        if (fallInst != null) {
            fallInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_SAFE_FALL_ID, 16.0D + amplifier * 8.0D, AttributeModifier.Operation.ADD_VALUE));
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
        if (entity.hasEffect(MobEffects.SLOWNESS)) {
            entity.removeEffect(MobEffects.SLOWNESS);
        }
        if (entity.hasEffect(MobEffects.WEAKNESS)) {
            entity.removeEffect(MobEffects.WEAKNESS);
        }

        if (entity.onGround()) {
            BlockPos below = entity.blockPosition().below();
            BlockState floor = level.getBlockState(below);
            if (!floor.isAir() && floor.getFluidState().isEmpty()) {
                LAST_SAFE_LEDGE.put(entity.getUUID(), entity.blockPosition().immutable());
            }
            return true;
        }

        // Emergency Chasm / Void Blink-Save when plummeting > 14m or near minY!
        boolean nearVoidFloor = entity.getY() <= level.getMinY() + 6;
        boolean deepFastPlummet = entity.fallDistance > 14.0F && entity.getDeltaMovement().y < -0.62D;
        if (nearVoidFloor || deepFastPlummet) {
            BlockPos safe = LAST_SAFE_LEDGE.get(entity.getUUID());
            if (safe != null && safe.distSqr(entity.blockPosition()) <= 96.0D * 96.0D) {
                level.sendParticles(ParticleTypes.PORTAL,
                        entity.getX(), entity.getY() + 0.8D, entity.getZ(),
                        24, 0.35D, 0.45D, 0.35D, 0.16D);
                entity.teleportTo(safe.getX() + 0.5D, safe.getY() + 0.1D, safe.getZ() + 0.5D);
                entity.setDeltaMovement(0.0D, 0.0D, 0.0D);
                entity.resetFallDistance();
                entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false, true));
                level.sendParticles(ParticleTypes.END_ROD,
                        safe.getX() + 0.5D, safe.getY() + 0.9D, safe.getZ() + 0.5D,
                        18, 0.3D, 0.4D, 0.3D, 0.05D);
                level.playSound(null, safe, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.95F, 1.25F);
            } else {
                entity.resetFallDistance();
                entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, true, false, true));
            }
        }
        return true;
    }

    public static Holder<MobEffect> resolveHolder() {
        Optional<Holder.Reference<MobEffect>> ref = BuiltInRegistries.MOB_EFFECT.get(EFFECT_ID);
        if (ref.isPresent()) {
            return ref.get();
        }
        if (ModEffects.VOID_VERGE_GRACE.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.VOID_VERGE_GRACE.get());
        }
        return null;
    }
}
