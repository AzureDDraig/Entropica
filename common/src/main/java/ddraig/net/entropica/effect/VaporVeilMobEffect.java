package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;

/**
 * Vapor Veil — Vapor & Aura Materia thermal mist blessing of 3.22 Vaporous Alpine,
 * uncorked from Vapor Draught Ampoules, radiated by Alpine Vapor Lanterns, howled by
 * friendly Vapor-Mist Wolves, and brewed from Vapor-Mist Pelts.
 * Grants +15% (+25% Strong) movement speed, buoyant updraft jump & fall cushioning,
 * passive freeze & fire thaw, and -55% (-75% Strong) monster visibility in rain, water, or mist.
 */
public class VaporVeilMobEffect extends MobEffect {

    public static final int COLOR = 0x99F6E4;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_veil");
    public static final ResourceLocation MOD_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_veil_speed");
    public static final ResourceLocation MOD_JUMP_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_veil_jump");
    public static final ResourceLocation MOD_SAFE_FALL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_veil_safe_fall");
    public static final ResourceLocation MOD_FALL_DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_veil_fall_damage");

    private static final ResourceKey<Biome> VAPOROUS_ALPINE_KEY = ResourceKey.create(
            Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vaporous_alpine"));
    private static final ResourceKey<Biome> STEAMING_SKERRIES_KEY = ResourceKey.create(
            Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "steaming_skerries"));
    private static final ResourceKey<Biome> AURORAL_SKERRIES_KEY = ResourceKey.create(
            Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "auroral_skerries"));

    public VaporVeilMobEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                MOD_SPEED_ID,
                0.15D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.JUMP_STRENGTH,
                MOD_JUMP_ID,
                0.14D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.SAFE_FALL_DISTANCE,
                MOD_SAFE_FALL_ID,
                5.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.FALL_DAMAGE_MULTIPLIER,
                MOD_FALL_DAMAGE_ID,
                -0.65D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }

    public static double computeSpeedBonus(int amplifier) {
        return amplifier >= 1 ? 0.25D : 0.15D;
    }

    public static double computeJumpBonus(int amplifier) {
        return amplifier >= 1 ? 0.22D : 0.14D;
    }

    public static double computeSafeFallBonus(int amplifier) {
        return 5.0D + 3.0D * Math.max(0, amplifier);
    }

    @Override
    public void createModifiers(int amplifier, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(
                Attributes.MOVEMENT_SPEED,
                new AttributeModifier(MOD_SPEED_ID, computeSpeedBonus(amplifier), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
        );
        consumer.accept(
                Attributes.JUMP_STRENGTH,
                new AttributeModifier(MOD_JUMP_ID, computeJumpBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
        consumer.accept(
                Attributes.SAFE_FALL_DISTANCE,
                new AttributeModifier(MOD_SAFE_FALL_ID, computeSafeFallBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
        );
        consumer.accept(
                Attributes.FALL_DAMAGE_MULTIPLIER,
                new AttributeModifier(MOD_FALL_DAMAGE_ID, -0.65D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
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
        AttributeInstance fallMultInst = attributeMap.getInstance(Attributes.FALL_DAMAGE_MULTIPLIER);
        if (fallMultInst != null) {
            fallMultInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_FALL_DAMAGE_ID, -0.65D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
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
        if (entity.isOnFire() || entity.getRemainingFireTicks() > 0) {
            entity.clearFire();
        }

        // Buoyant Vapor + Aura updraft fall cushioning on steep drops (> 3.2m)
        if (entity.fallDistance > 3.2F && entity.getDeltaMovement().y < -0.22D && !entity.isShiftKeyDown()) {
            double prevFall = entity.fallDistance;
            Vec3 dm = entity.getDeltaMovement();
            entity.setDeltaMovement(dm.x, Math.max(dm.y * 0.72D, -0.22D), dm.z);
            entity.hurtMarked = true;
            entity.resetFallDistance();
            if (prevFall > 3.5D && !entity.hasEffect(MobEffects.SLOW_FALLING)) {
                entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 25, 0, true, false, false));
            }
            if (level.getGameTime() % 4L == 0L) {
                level.sendParticles(ParticleTypes.CLOUD,
                        entity.getX(), entity.getY() + 0.1D, entity.getZ(),
                        1, 0.20D, 0.05D, 0.20D, 0.01D);
            }
        }
        return true;
    }

    public static Holder<MobEffect> resolveHolder() {
        if (ModEffects.VAPOR_VEIL.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.VAPOR_VEIL.get());
        }
        return BuiltInRegistries.MOB_EFFECT.get(EFFECT_ID).orElse(null);
    }

    public static int getActiveAmplifier(LivingEntity entity) {
        if (entity == null) {
            return -1;
        }
        MobEffect target = ModEffects.VAPOR_VEIL.isBound()
                ? ModEffects.VAPOR_VEIL.get()
                : BuiltInRegistries.MOB_EFFECT.getOptional(EFFECT_ID).orElse(null);
        if (target == null) {
            return -1;
        }
        for (MobEffectInstance inst : entity.getActiveEffects()) {
            if (inst.getEffect().value() == target) {
                return inst.getAmplifier();
            }
        }
        return -1;
    }

    public static boolean hasVaporVeil(LivingEntity entity) {
        return getActiveAmplifier(entity) >= 0;
    }

    public static boolean isInMistRainOrSteam(LivingEntity entity) {
        if (entity == null || entity.level() == null) {
            return false;
        }
        Level level = entity.level();
        if (entity.isInWaterOrRain()) {
            return true;
        }
        BlockPos origin = entity.blockPosition();
        Holder<Biome> biome = level.getBiome(origin);
        if (biome.is(VAPOROUS_ALPINE_KEY) || biome.is(STEAMING_SKERRIES_KEY) || biome.is(AURORAL_SKERRIES_KEY)) {
            return true;
        }
        for (BlockPos check : BlockPos.betweenClosed(origin.offset(-3, -2, -3), origin.offset(3, 2, 3))) {
            BlockState st = level.getBlockState(check);
            if ((ModBlocks.STEAM_VENT.isBound() && st.is(ModBlocks.STEAM_VENT.get()))
                    || (ModBlocks.GEYSER_SPOUT.isBound() && st.is(ModBlocks.GEYSER_SPOUT.get()))
                    || (ModBlocks.GEYSER_SINTER.isBound() && st.is(ModBlocks.GEYSER_SINTER.get()))
                    || (ModBlocks.STEAMING_SPRING_STONE.isBound() && st.is(ModBlocks.STEAMING_SPRING_STONE.get()))
                    || (ModBlocks.STEAMING_ICE.isBound() && st.is(ModBlocks.STEAMING_ICE.get()))
                    || (ModBlocks.ALPINE_VAPOR_LANTERN.isBound() && st.is(ModBlocks.ALPINE_VAPOR_LANTERN.get()))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the monster visibility multiplier from Vapor Veil:
     * 0.45D (-55% detection range) for Normal, 0.25D (-75% detection range) for Strong,
     * when standing in rain, water, geothermal steam, or mist biomes.
     */
    public static double getVisibilityMultiplier(LivingEntity entity) {
        int amp = getActiveAmplifier(entity);
        if (amp < 0 || !isInMistRainOrSteam(entity)) {
            return 1.0D;
        }
        return amp >= 1 ? 0.25D : 0.45D;
    }
}
