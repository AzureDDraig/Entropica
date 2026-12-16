package ddraig.net.entropica.item.biome36;

import ddraig.net.entropica.Entropica;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * Abyssal Ballast-Greaves ({@code entropica:abyssal_ballast_boots}) — brass-riveted Deep-Sea Slate
 * diving greaves of {@code 3.36 Cold Abyssal Chasm} ({@code 500} durability, {@code +2.0} Armor,
 * {@code +1.0} Toughness, {@code +0.50} Water Movement Efficiency, {@code +3.5} Safe Fall Distance,
 * {@code -40%} Fall Damage Multiplier).
 * <ul>
 *   <li>Negates Heavy-Water chasm pressure and clears cold-water freeze buildup.</li>
 *   <li>Boosts underwater swim stride and grips {@code Blue Ice} / {@code Packed Ice} ledges cleanly.</li>
 * </ul>
 */
public class AbyssalBallastBootsItem extends Item {

    public static final int DURABILITY = 500;

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "abyssal_ballast_boots")
    );

    public AbyssalBallastBootsItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties props) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "abyssal_ballast_boots_feet");
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.FEET;
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR,
                        new AttributeModifier(modifierId, 2.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(modifierId, 1.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.STEP_HEIGHT,
                        new AttributeModifier(modifierId, 0.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.SAFE_FALL_DISTANCE,
                        new AttributeModifier(modifierId, 3.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.FALL_DAMAGE_MULTIPLIER,
                        new AttributeModifier(modifierId, -0.40D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), slotGroup);

        Optional<Holder.Reference<Attribute>> waterEff =
                BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.withDefaultNamespace("water_movement_efficiency"));
        waterEff.ifPresent(holder -> builder.add(
                holder,
                new AttributeModifier(modifierId, 0.50D, AttributeModifier.Operation.ADD_VALUE),
                slotGroup
        ));

        Equippable equippable = Equippable.builder(EquipmentSlot.FEET)
                .setEquipSound(SoundEvents.ARMOR_EQUIP_NETHERITE)
                .setAsset(EQUIPMENT_ASSET)
                .build();

        return props
                .stacksTo(1)
                .durability(DURABILITY)
                .rarity(Rarity.UNCOMMON)
                .enchantable(16)
                .component(DataComponents.EQUIPPABLE, equippable)
                .attributes(builder.build());
    }

    public static boolean hasAbyssalBallastBoots(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        if (feet == null || feet.isEmpty()) {
            return false;
        }
        if (feet.getItem() instanceof AbyssalBallastBootsItem) {
            return true;
        }
        return "abyssal_ballast_boots".equals(BuiltInRegistries.ITEM.getKey(feet.getItem()).getPath());
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        boolean isWorn = slot == EquipmentSlot.FEET || living.getItemBySlot(EquipmentSlot.FEET) == stack;
        if (!isWorn) {
            return;
        }
        if (living.getTicksFrozen() > 0) {
            living.setTicksFrozen(0);
        }
        living.setIsInPowderSnow(false);
        if (living.isInWater() && living.isSwimming()) {
            Vec3 dm = living.getDeltaMovement();
            double horizSq = dm.x * dm.x + dm.z * dm.z;
            if (horizSq > 1.0E-5D && horizSq < 0.14D) {
                living.setDeltaMovement(dm.x * 1.06D, dm.y, dm.z * 1.06D);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Worn (Feet): Negates Heavy-Water chasm pressure & boosts cold-water swim stride (+50%).")
                .withStyle(ChatFormatting.DARK_AQUA));
        tooltipComponents.accept(Component.literal("Ballast Cleats: Clears frost buildup, grips ice shelves, and cuts fall damage by 40%.")
                .withStyle(ChatFormatting.AQUA));
    }
}
