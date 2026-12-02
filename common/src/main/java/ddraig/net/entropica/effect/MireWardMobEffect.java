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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiConsumer;

/**
 * Mire-Ward — Blight & Overgrowth Materia bog-striding ward of 3.23 Boreal Heath,
 * uncorked from Mire-Ward Draught Ampoules, radiated by Peat-Ward Lanterns, shaken from
 * friendly Boreal Mire-Badgers, and brewed from Boreal Blight-Heather.
 * Grants +20% (+30% Strong) movement speed, +4 (+6 Strong) Armor Toughness, and passive
 * removal/immunity to Poison and Necrotic Slime bog slowness.
 */
public class MireWardMobEffect extends MobEffect {

    public static final int COLOR = 0x84CC16;

    public static final ResourceLocation EFFECT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mire_ward");
    public static final ResourceLocation MOD_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mire_ward_speed");
    public static final ResourceLocation MOD_TOUGHNESS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mire_ward_toughness");

    public MireWardMobEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                MOD_SPEED_ID,
                0.20D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.ARMOR_TOUGHNESS,
                MOD_TOUGHNESS_ID,
                4.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
    }

    public static double computeSpeedBonus(int amplifier) {
        return amplifier >= 1 ? 0.30D : 0.20D;
    }

    public static double computeToughnessBonus(int amplifier) {
        return amplifier >= 1 ? 6.0D : 4.0D;
    }

    @Override
    public void createModifiers(int amplifier, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(
                Attributes.MOVEMENT_SPEED,
                new AttributeModifier(MOD_SPEED_ID, computeSpeedBonus(amplifier), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
        );
        consumer.accept(
                Attributes.ARMOR_TOUGHNESS,
                new AttributeModifier(MOD_TOUGHNESS_ID, computeToughnessBonus(amplifier), AttributeModifier.Operation.ADD_VALUE)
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
        AttributeInstance toughnessInst = attributeMap.getInstance(Attributes.ARMOR_TOUGHNESS);
        if (toughnessInst != null) {
            toughnessInst.addOrReplacePermanentModifier(new AttributeModifier(
                    MOD_TOUGHNESS_ID, computeToughnessBonus(amplifier), AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.hasEffect(MobEffects.POISON)) {
            entity.removeEffect(MobEffects.POISON);
        }
        if (entity.hasEffect(MobEffects.SLOWNESS) && isInBogOrNecroticSlime(level, entity)) {
            entity.removeEffect(MobEffects.SLOWNESS);
        }
        return true;
    }

    private static boolean isInBogOrNecroticSlime(ServerLevel level, LivingEntity entity) {
        BlockState atFeet = level.getBlockState(entity.blockPosition());
        BlockState below = level.getBlockState(entity.getOnPos());
        return isBogBlock(atFeet) || isBogBlock(below);
    }

    private static boolean isBogBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.MUD) || state.is(Blocks.MUDDY_MANGROVE_ROOTS)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return "necrotic_slime_patch".equals(path)
                || "necrotic_slime_block".equals(path)
                || "rotten_peat".equals(path)
                || "necrotic_soil".equals(path);
    }

    public static Holder<MobEffect> resolveHolder() {
        if (ModEffects.MIRE_WARD.isBound()) {
            return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MIRE_WARD.get());
        }
        return BuiltInRegistries.MOB_EFFECT.get(EFFECT_ID).orElse(null);
    }

    public static int getActiveAmplifier(LivingEntity entity) {
        if (entity == null) {
            return -1;
        }
        MobEffect target = ModEffects.MIRE_WARD.isBound()
                ? ModEffects.MIRE_WARD.get()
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

    public static boolean hasMireWard(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (ModEffects.MIRE_WARD.isBound()
                && entity.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.MIRE_WARD.get()))) {
            return true;
        }
        return getActiveAmplifier(entity) >= 0;
    }
}
