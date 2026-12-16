package ddraig.net.entropica.item.biome41;

import ddraig.net.entropica.Entropica;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Barrow-Tread Boots ({@code entropica:barrow_tread_boots}) — Slate, bronze, and
 * {@code Barrow Moss}-cushioned burial-heath boots of {@code 4.41 Barrow Heath},
 * designed to pair with Biome 8's {@code Barrow-Slate Greaves}.
 * <ul>
 *   <li>{@code +15%} movement speed across heath turf, grass, moss, peat, and barrow masonry.</li>
 *   <li>{@code -40%} Undead &amp; Barrow sentry passive detection range.</li>
 *   <li>Cushions {@code 35%} moorland &amp; shaft fall damage ({@code +3.0} safe fall height).</li>
 * </ul>
 */
public class BarrowTreadBootsItem extends Item {

    public static final int DURABILITY = 460;

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_tread_boots")
    );

    public static final ResourceLocation HEATH_STRIDE_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(
            Entropica.MODID, "barrow_tread_heath_stride");

    public BarrowTreadBootsItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties props) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "barrow_tread_boots_feet");
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.FEET;
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR,
                        new AttributeModifier(modifierId, 2.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(modifierId, 1.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.SAFE_FALL_DISTANCE,
                        new AttributeModifier(modifierId, 3.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.FALL_DAMAGE_MULTIPLIER,
                        new AttributeModifier(modifierId, -0.35D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), slotGroup)
                .build();

        Equippable equippable = Equippable.builder(EquipmentSlot.FEET)
                .setEquipSound(SoundEvents.ARMOR_EQUIP_IRON)
                .setAsset(EQUIPMENT_ASSET)
                .build();

        return props
                .stacksTo(1)
                .durability(DURABILITY)
                .rarity(Rarity.UNCOMMON)
                .enchantable(15)
                .component(DataComponents.EQUIPPABLE, equippable)
                .attributes(modifiers);
    }

    public static boolean hasBarrowTreadBoots(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        if (feet == null || feet.isEmpty()) {
            return false;
        }
        if (feet.getItem() instanceof BarrowTreadBootsItem) {
            return true;
        }
        return "barrow_tread_boots".equals(BuiltInRegistries.ITEM.getKey(feet.getItem()).getPath());
    }

    public static boolean isHeathOrBarrowStrideSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("barrow_heath_turf".equals(path)
                || "barrow_moss".equals(path)
                || "grave_moss".equals(path)
                || "rotten_peat".equals(path)
                || "barrow_stone_bricks".equals(path)
                || "mossy_barrow_bricks".equals(path)
                || "cracked_barrow_bricks".equals(path)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MUD)) {
            return true;
        }
        try {
            if (state.is(BlockTags.DIRT)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        boolean isWorn = slot == EquipmentSlot.FEET || living.getItemBySlot(EquipmentSlot.FEET) == stack;
        AttributeInstance speedAttr = living.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr == null) {
            return;
        }
        if (isWorn && isHeathOrBarrowStrideSurface(level.getBlockState(living.getOnPos()))) {
            if (!speedAttr.hasModifier(HEATH_STRIDE_MODIFIER_ID)) {
                speedAttr.addTransientModifier(new AttributeModifier(
                        HEATH_STRIDE_MODIFIER_ID, 0.15D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        } else if (speedAttr.hasModifier(HEATH_STRIDE_MODIFIER_ID)) {
            speedAttr.removeModifier(HEATH_STRIDE_MODIFIER_ID);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Worn (Feet): +15% stride speed across heath turf, moss, peat & barrow stone.")
                .withStyle(ChatFormatting.GREEN));
        tooltipComponents.accept(Component.literal("Sepulcher Cushioning: -40% Undead & Barrow sentry detection and -35% fall damage (+3.0 safe fall).")
                .withStyle(ChatFormatting.AQUA));
    }
}
