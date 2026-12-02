package ddraig.net.entropica.item.biome18;

import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Cloud-Step Crampons — spiked iron, Zephyr Ice, and Aura-Glazed Pinion mountaineering boots (395 durability).
 * Grants crisp non-slip grip on ice ledges when walking, swift ice-skate momentum when sprinting on ice,
 * freeze immunity, +0.5 step height, +2.5 safe fall distance, and a mid-air Cloud Double-Jump!
 */
public class CloudStepCramponsItem extends Item {

    private static final class CramponJumpState {
        int airborneTicks;
        boolean wasJumpDown;
        boolean usedCloudJump;
    }

    private static final Map<String, CramponJumpState> CRAMPON_STATES = new ConcurrentHashMap<>();

    public CloudStepCramponsItem(Properties properties) {
        super(applyBootProperties(properties));
    }

    private static Properties applyBootProperties(Properties properties) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath("entropica", "cloud_step_crampons_feet");
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(EquipmentSlot.FEET);
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(modifierId, 2.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(modifierId, 1.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.STEP_HEIGHT, new AttributeModifier(modifierId, 0.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.SAFE_FALL_DISTANCE, new AttributeModifier(modifierId, 2.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .build();

        return properties
                .stacksTo(1)
                .durability(395)
                .enchantable(15)
                .equippable(EquipmentSlot.FEET)
                .attributes(modifiers);
    }

    public static boolean hasCloudStepCrampons(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        if (feet == null || feet.isEmpty()) {
            return false;
        }
        if (feet.getItem() instanceof CloudStepCramponsItem) {
            return true;
        }
        return ModItems.CLOUD_STEP_CRAMPONS.isBound() && feet.is(ModItems.CLOUD_STEP_CRAMPONS.get());
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        boolean isWorn = slot == EquipmentSlot.FEET || living.getItemBySlot(EquipmentSlot.FEET) == stack;
        if (isWorn && living.getTicksFrozen() > 0) {
            living.setTicksFrozen(0);
        }
    }

    public static void tickCramponMovement(LivingEntity entity) {
        if (entity == null || entity.level() == null) {
            return;
        }
        if (!entity.isAlive() || !hasCloudStepCrampons(entity)) {
            if (!CRAMPON_STATES.isEmpty()) {
                CRAMPON_STATES.remove((entity.level().isClientSide() ? "C:" : "S:") + entity.getUUID());
            }
            return;
        }

        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }

        String stateKey = (entity.level().isClientSide() ? "C:" : "S:") + entity.getUUID();
        CramponJumpState state = CRAMPON_STATES.computeIfAbsent(stateKey, k -> new CramponJumpState());

        // 1. Crisp Ice Grip & Sprinting Ice-Skate
        BlockPos belowPos = BlockPos.containing(entity.getX(), entity.getY() - 0.2D, entity.getZ());
        BlockState below = entity.level().getBlockState(belowPos);
        if (entity.onGround() && isIceBlock(below)) {
            Vec3 dm = entity.getDeltaMovement();
            if (!entity.isSprinting()) {
                boolean moving;
                if (entity instanceof ServerPlayer sp) {
                    var inp = sp.getLastClientInput();
                    moving = inp.forward() || inp.backward() || inp.left() || inp.right();
                } else {
                    moving = Math.abs(entity.zza) > 0.01F || Math.abs(entity.xxa) > 0.01F;
                }
                if (!moving) {
                    entity.setDeltaMovement(dm.x * 0.55D, dm.y, dm.z * 0.55D);
                }
            } else {
                double horiz = Math.hypot(dm.x, dm.z);
                if (horiz > 0.05D && horiz < 0.52D) {
                    entity.setDeltaMovement(dm.x * 1.055D, dm.y, dm.z * 1.055D);
                }
            }
        }

        // 2. Mid-Air Cloud Double-Jump
        if (entity.onGround() || entity.isInWater() || entity.onClimbable() || entity.isPassenger()) {
            state.airborneTicks = 0;
            state.usedCloudJump = false;
        } else {
            state.airborneTicks++;
        }

        boolean jumpDown = (entity instanceof ServerPlayer sp)
                ? sp.getLastClientInput().jump()
                : entity.isJumping();
        boolean flying = (entity instanceof Player p && p.getAbilities().flying) || entity.isFallFlying();

        if (state.airborneTicks >= 3
                && !state.usedCloudJump
                && jumpDown
                && !state.wasJumpDown
                && !flying) {
            state.usedCloudJump = true;
            Vec3 dm = entity.getDeltaMovement();
            Vec3 look = entity.getLookAngle();
            entity.setDeltaMovement(
                    dm.x * 0.85D + look.x * 0.20D,
                    Math.max(0.50D, dm.y * 0.25D + 0.48D),
                    dm.z * 0.85D + look.z * 0.20D
            );
            entity.resetFallDistance();
            if (entity.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CLOUD,
                        entity.getX(), entity.getY() + 0.05D, entity.getZ(),
                        12, 0.28D, 0.08D, 0.28D, 0.03D);
                sl.playSound(null, entity.blockPosition(),
                        SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 0.75F, 1.3F);
                sl.playSound(null, entity.blockPosition(),
                        SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.75F, 1.3F);
            }
        }

        state.wasJumpDown = jumpDown;
    }

    private static boolean isIceBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if ((ModBlocks.MIRAGE_ICE.isBound() && state.is(ModBlocks.MIRAGE_ICE.get()))
                || (ModBlocks.ZEPHYR_ICE.isBound() && state.is(ModBlocks.ZEPHYR_ICE.get()))) {
            return true;
        }
        try {
            return state.is(BlockTags.ICE);
        } catch (IllegalStateException ignored) {
            return state.is(Blocks.ICE) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Worn (Feet): Crisp non-slip ice grip when walking, swift ice-skate when sprinting, & freeze immunity.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Cloud-Step: Press Jump mid-air to perform a cushioned Cloud Double-Jump!")
                .withStyle(ChatFormatting.AQUA));
    }
}
