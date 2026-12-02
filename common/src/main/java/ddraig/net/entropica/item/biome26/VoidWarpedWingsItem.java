package ddraig.net.entropica.item.biome26;

import ddraig.net.entropica.Entropica;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/**
 * Void-Warped Wings ({@code entropica:void_warped_wings}) — armored obsidian-membrane glider
 * forged from Elytra, Obsidian Gargoyle Wings, Void Crystal Shards, Void-Root Cord, and Glacial Aegis Plate.
 * <ul>
 *   <li>Chest slot glider ({@code 648} durability, {@code +3} Armor, {@code +1} Armor Toughness).</li>
 *   <li>Right-clicking while airborne, fall-flying, or while Void-Warped Wings are equipped in the chest
 *       triggers a {@code 9}-block raycast-clamped Spatial Blink Dash along the look vector ({@code 4s} cooldown).</li>
 * </ul>
 */
public class VoidWarpedWingsItem extends Item {

    public static final int DURABILITY = 648;
    public static final int BLINK_COOLDOWN_TICKS = 80;
    public static final double MAX_BLINK_DISTANCE = 9.0D;

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_warped_wings")
    );

    public VoidWarpedWingsItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties props) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_warped_wings_chest");
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.CHEST;
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(modifierId, 3.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(modifierId, 1.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .build();

        Equippable equippable = Equippable.builder(EquipmentSlot.CHEST)
                .setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
                .setAsset(EQUIPMENT_ASSET)
                .setDamageOnHurt(false)
                .build();

        return props
                .stacksTo(1)
                .durability(DURABILITY)
                .rarity(Rarity.RARE)
                .enchantable(15)
                .component(DataComponents.GLIDER, Unit.INSTANCE)
                .component(DataComponents.EQUIPPABLE, equippable)
                .attributes(modifiers);
    }

    public static boolean isVoidWarpedWings(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof VoidWarpedWingsItem) {
            return true;
        }
        return "void_warped_wings".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
    }

    public static boolean hasVoidWarpedWings(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        return isVoidWarpedWings(entity.getItemBySlot(EquipmentSlot.CHEST));
    }

    private static boolean isUsableNotBroken(ItemStack stack) {
        return stack.getMaxDamage() <= 0 || stack.getDamageValue() < stack.getMaxDamage() - 1;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);
        ItemStack chestStack = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean chestEquipped = isVoidWarpedWings(chestStack);

        if (chestEquipped || player.isFallFlying() || !player.onGround()) {
            ItemStack activeWing = chestEquipped ? chestStack : heldStack;
            EquipmentSlot activeSlot = chestEquipped
                    ? EquipmentSlot.CHEST
                    : (hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);

            if (performSpatialBlinkDash(level, player, activeWing, activeSlot)) {
                if (activeWing != heldStack && heldStack.getItem() instanceof VoidWarpedWingsItem) {
                    player.getCooldowns().addCooldown(heldStack, BLINK_COOLDOWN_TICKS);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.FAIL;
        }

        // Grounded and chest slot does not hold Void-Warped Wings: equip if empty (or swap via Equippable)
        if (chestStack.isEmpty()) {
            return super.use(level, player, hand);
        }
        return super.use(level, player, hand);
    }

    /**
     * Executes a 9-block raycast-clamped forward Spatial Blink Dash along {@code player.getLookAngle()}.
     */
    public static boolean performSpatialBlinkDash(Level level, Player player, ItemStack wingStack, EquipmentSlot slot) {
        if (player == null || wingStack == null || wingStack.isEmpty()) {
            return false;
        }
        if (player.getCooldowns().isOnCooldown(wingStack) || !isUsableNotBroken(wingStack)) {
            return false;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            Vec3 startPos = player.position();
            Vec3 eyePos = player.getEyePosition();
            Vec3 look = player.getLookAngle().normalize();
            Vec3 rayEnd = eyePos.add(look.scale(MAX_BLINK_DISTANCE));

            BlockHitResult hit = serverLevel.clip(new ClipContext(
                    eyePos,
                    rayEnd,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    player
            ));

            double hitDist = hit.getType() == HitResult.Type.MISS
                    ? MAX_BLINK_DISTANCE
                    : Math.max(0.0D, eyePos.distanceTo(hit.getLocation()) - 0.35D);

            Vec3 destination = startPos;
            double eyeOffset = player.getEyeHeight();
            for (double d = hitDist; d >= 0.5D; d -= 0.5D) {
                Vec3 candidateEye = eyePos.add(look.scale(d));
                Vec3 candidateFeet = new Vec3(candidateEye.x, candidateEye.y - eyeOffset, candidateEye.z);
                if (serverLevel.noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(candidateFeet))) {
                    destination = candidateFeet;
                    break;
                }
            }

            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    startPos.x, startPos.y + 0.9D, startPos.z,
                    18, 0.30D, 0.45D, 0.30D, 0.25D);

            int steps = 16;
            for (int i = 0; i <= steps; i++) {
                double t = (double) i / (double) steps;
                double px = startPos.x + (destination.x - startPos.x) * t;
                double py = startPos.y + 0.85D + (destination.y - startPos.y) * t;
                double pz = startPos.z + (destination.z - startPos.z) * t;
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, px, py, pz, 2, 0.10D, 0.10D, 0.10D, 0.02D);
                if (i % 2 == 0) {
                    serverLevel.sendParticles(ParticleTypes.PORTAL, px, py, pz, 2, 0.12D, 0.12D, 0.12D, 0.08D);
                }
            }

            serverLevel.playSound(null, startPos.x, startPos.y, startPos.z,
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.95F, 1.15F);

            player.teleportTo(destination.x, destination.y, destination.z);

            double carriedSpeed = Math.max(player.getDeltaMovement().length(), player.isFallFlying() ? 0.90D : 0.55D);
            Vec3 momentum = look.scale(Math.min(carriedSpeed, 1.45D));
            double newVy = player.isFallFlying() ? momentum.y : Math.max(momentum.y * 0.65D, 0.12D);
            player.setDeltaMovement(momentum.x, newVy, momentum.z);
            player.hasImpulse = true;
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.hurtMarked = true;
                wingStack.hurtAndBreak(2, serverPlayer, slot);
            }
            player.resetFallDistance();
            player.getCooldowns().addCooldown(wingStack, BLINK_COOLDOWN_TICKS);

            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    destination.x, destination.y + 0.9D, destination.z,
                    16, 0.28D, 0.40D, 0.28D, 0.06D);
            serverLevel.playSound(null, destination.x, destination.y, destination.z,
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.25F);
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Worn (Chest): Armored Gargoyle-Membrane Elytra (+3 Armor, +1 Toughness).")
                .withStyle(ChatFormatting.AQUA));
        tooltipComponents.accept(Component.literal("Spatial Blink: Right-click mid-air to blink 9 blocks forward and reset fall height (4s cooldown).")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
