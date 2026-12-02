package ddraig.net.entropica.item.biome30;

import ddraig.net.entropica.Entropica;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Mirage-Step Ranger Boots ({@code entropica:mirage_step_boots}) — Vitreous Glass Shard,
 * Silver-Pine, and leather/fur alpine ranger boots of 3.30 Mirage Peaks ({@code 460} durability,
 * {@code +2.0} Armor, {@code +1.5} Armor Toughness, {@code +0.5} Step Height, {@code +2.0} Safe Fall Distance).
 * <ul>
 *   <li>Walks smoothly atop {@code Powder Snow} unless sneaking and clears freeze buildup.</li>
 *   <li>Grants smooth {@code 1}-block uphill step-up and shields against underfoot
 *       {@code Vitreous Crag-Stone} and {@code Shimmering Mirage Blossom} glare.</li>
 * </ul>
 */
public class MirageStepBootsItem extends Item {

    public static final int DURABILITY = 460;

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_step_boots")
    );

    public MirageStepBootsItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties props) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "mirage_step_boots_feet");
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.FEET;
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR,
                        new AttributeModifier(modifierId, 2.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(modifierId, 1.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.STEP_HEIGHT,
                        new AttributeModifier(modifierId, 0.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.SAFE_FALL_DISTANCE,
                        new AttributeModifier(modifierId, 2.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .build();

        Equippable equippable = Equippable.builder(EquipmentSlot.FEET)
                .setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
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

    public static boolean hasMirageStepBoots(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        if (feet == null || feet.isEmpty()) {
            return false;
        }
        if (feet.getItem() instanceof MirageStepBootsItem) {
            return true;
        }
        return "mirage_step_boots".equals(BuiltInRegistries.ITEM.getKey(feet.getItem()).getPath());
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

        tickWornBoots(level, living);
    }

    public static void tickWornBoots(ServerLevel level, LivingEntity living) {
        if (living.getTicksFrozen() > 0) {
            living.setTicksFrozen(0);
        }
        living.setIsInPowderSnow(false);

        BlockPos feetPos = living.blockPosition();
        BlockPos belowFeetPos = BlockPos.containing(living.getX(), living.getY() - 0.12D, living.getZ());
        boolean inPowderSnow = level.getBlockState(feetPos).is(Blocks.POWDER_SNOW);
        boolean atopPowderSnow = !inPowderSnow && level.getBlockState(belowFeetPos).is(Blocks.POWDER_SNOW);

        if (!living.isShiftKeyDown() && (inPowderSnow || atopPowderSnow)) {
            Vec3 dm = living.getDeltaMovement();
            if (dm.y < 0.0D) {
                double targetVy = inPowderSnow ? 0.08D : 0.0D;
                living.setDeltaMovement(dm.x, targetVy, dm.z);
                living.setOnGround(!inPowderSnow);
                living.hurtMarked = true;
                if (living instanceof ServerPlayer sp) {
                    sp.hurtMarked = true;
                }
            }
            living.resetFallDistance();
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Worn (Feet): Walks atop Powder Snow and grants smooth 1-block uphill step-up.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Crag Stride: Blocks underfoot Vitreous Crag-Stone and Shimmering Mirage Blossom glare.")
                .withStyle(ChatFormatting.AQUA));
    }
}
