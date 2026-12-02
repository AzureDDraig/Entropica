package ddraig.net.entropica.item.biome34;

import ddraig.net.entropica.Entropica;
import net.minecraft.ChatFormatting;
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
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Star-Strider Boots ({@code entropica:star_strider_boots}) — Stardust-Crystal Greaves (Option D)
 * crafted from {@code Stardust Fragments}, {@code Starlight Cloth}, and {@code Astral-Pine Planks}
 * in {@code 3.34 Astral Valleys} ({@code 480} durability, {@code +2.0} Armor, {@code +1.0} Toughness,
 * {@code +0.5} Step Height, {@code +3.5} Safe Fall Distance, {@code -40%} Fall Damage Multiplier).
 * <ul>
 *   <li>Clears freeze buildup and {@code Powder Snow} chill when worn (also tagged in {@code freeze_immune_wearables}).</li>
 *   <li>Dampens footstep vibrations for quiet striding near Veil Foxes, Owls, and Sculk sensors.</li>
 * </ul>
 */
public class StarStriderBootsItem extends Item {

    public static final int DURABILITY = 480;

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "star_strider_boots")
    );

    public StarStriderBootsItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties props) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "star_strider_boots_feet");
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.FEET;
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR,
                        new AttributeModifier(modifierId, 2.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(modifierId, 1.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.STEP_HEIGHT,
                        new AttributeModifier(modifierId, 0.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.SAFE_FALL_DISTANCE,
                        new AttributeModifier(modifierId, 3.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.FALL_DAMAGE_MULTIPLIER,
                        new AttributeModifier(modifierId, -0.40D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), slotGroup)
                .build();

        Equippable equippable = Equippable.builder(EquipmentSlot.FEET)
                .setEquipSound(SoundEvents.ARMOR_EQUIP_DIAMOND)
                .setAsset(EQUIPMENT_ASSET)
                .build();

        return props
                .stacksTo(1)
                .durability(DURABILITY)
                .rarity(Rarity.UNCOMMON)
                .enchantable(16)
                .component(DataComponents.EQUIPPABLE, equippable)
                .attributes(modifiers);
    }

    public static boolean hasStarStriderBoots(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        if (feet == null || feet.isEmpty()) {
            return false;
        }
        if (feet.getItem() instanceof StarStriderBootsItem) {
            return true;
        }
        return "star_strider_boots".equals(BuiltInRegistries.ITEM.getKey(feet.getItem()).getPath());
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
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Worn (Feet): +0.5 smooth valley slope step-assist & quiet muffled footsteps.")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltipComponents.accept(Component.literal("Stardust Greaves: Clears frost buildup and cuts fall damage by 40% (+3.5 safe fall height).")
                .withStyle(ChatFormatting.AQUA));
    }
}
