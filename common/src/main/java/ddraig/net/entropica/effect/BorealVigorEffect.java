package ddraig.net.entropica.effect;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Boreal Vigor — metallic silver-jade woodland vitality blessing of 3.19 Silver-Pine Taiga,
 * uncorked from Boreal Draught Ampoules and brewed from Thick Tundra Fur or Silver Needles.
 * Grants +15% Movement Speed, +20% Block-Break Haste, +0.5 Movement Efficiency, solid footing
 * atop Powder Snow, continuous freeze clearing, and gentle woodland regeneration (0.5 Heart / 4s)
 * while standing on boreal moss/snow/needles or sheltered beneath leaf canopies.
 */
public class BorealVigorEffect extends MobEffect {

    public static final ResourceLocation MOD_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_vigor_speed");
    public static final ResourceLocation MOD_HASTE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_vigor_haste");
    public static final ResourceLocation MOD_FOOTING_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_vigor_footing");

    public BorealVigorEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x58B89C);
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                MOD_SPEED_ID,
                0.15D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.BLOCK_BREAK_SPEED,
                MOD_HASTE_ID,
                0.20D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.MOVEMENT_EFFICIENCY,
                MOD_FOOTING_ID,
                0.50D,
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
        entity.setIsInPowderSnow(false);

        // Solid footing over Powder Snow when not sneaking
        BlockPos feetPos = entity.blockPosition();
        if (!entity.isShiftKeyDown() && level.getBlockState(feetPos).is(Blocks.POWDER_SNOW)) {
            Vec3 dm = entity.getDeltaMovement();
            if (dm.y < 0.0D) {
                entity.setDeltaMovement(dm.x, 0.08D, dm.z);
                entity.hurtMarked = true;
            }
            entity.resetFallDistance();
        }

        // Gentle woodland vitality recovery: 0.5 Heart (1.0 HP) every 4 seconds on boreal turf or beneath leaves
        if (level.getGameTime() % 80L == 0L && entity.getHealth() < entity.getMaxHealth()) {
            if (isOnBorealTurfOrUnderCanopy(level, entity)) {
                entity.heal(1.0F + amplifier * 0.5F);
            }
        }
        return true;
    }

    private static boolean isOnBorealTurfOrUnderCanopy(ServerLevel level, LivingEntity entity) {
        BlockPos feet = entity.blockPosition();
        BlockState atFeet = level.getBlockState(feet);
        BlockState below = level.getBlockState(entity.getOnPos());

        if (isBorealTurf(atFeet) || isBorealTurf(below)) {
            return true;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = 2; dy <= 12; dy++) {
            cursor.set(feet.getX(), feet.getY() + dy, feet.getZ());
            BlockState above = level.getBlockState(cursor);
            if (isCanopyLeaf(above)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBorealTurf(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if ((ModBlocks.SILVER_NEEDLE_CARPET.isBound() && state.is(ModBlocks.SILVER_NEEDLE_CARPET.get()))
                || (ModBlocks.BLUE_FROZEN_MOSS.isBound() && state.is(ModBlocks.BLUE_FROZEN_MOSS.get()))
                || (ModBlocks.BLUE_FROZEN_MOSS_CARPET.isBound() && state.is(ModBlocks.BLUE_FROZEN_MOSS_CARPET.get()))
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MOSS_CARPET)
                || state.is(Blocks.SNOW)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.GRASS_BLOCK)) {
            return true;
        }
        try {
            return state.is(BlockTags.SNOW);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    private static boolean isCanopyLeaf(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (ModBlocks.SILVER_PINE_LEAVES.isBound() && state.is(ModBlocks.SILVER_PINE_LEAVES.get())) {
            return true;
        }
        try {
            return state.is(BlockTags.LEAVES);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean hasBorealVigor(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        MobEffect target = ModEffects.BOREAL_VIGOR.isBound()
                ? ModEffects.BOREAL_VIGOR.get()
                : BuiltInRegistries.MOB_EFFECT
                        .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_vigor"))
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
