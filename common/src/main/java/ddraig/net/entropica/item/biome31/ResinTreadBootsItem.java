package ddraig.net.entropica.item.biome31;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome31.SeepingPinePitchBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Resin-Tread Ranger Boots ({@code entropica:resin_tread_boots}) — cognac-amber and oiled leather
 * woodland ranger boots of 3.31 Amber Pine-Vale ({@code 450} durability, {@code +2.0} Armor,
 * {@code +1.0} Armor Toughness, {@code +3.0} Safe Fall Distance, {@code -35%} Fall Damage Multiplier).
 * <ul>
 *   <li>Clears freeze buildup and {@code Powder Snow} chill when worn.</li>
 *   <li>Strides cleanly across {@link SeepingPinePitchBlock}, {@code Sweet Berry Bushes}, and
 *       {@code Honey Blocks} without sticky {@code Slowness}.</li>
 * </ul>
 */
public class ResinTreadBootsItem extends Item {

    public static final int DURABILITY = 450;

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "resin_tread_boots")
    );

    public ResinTreadBootsItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties props) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "resin_tread_boots_feet");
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

    public static boolean hasResinTreadBoots(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        if (feet == null || feet.isEmpty()) {
            return false;
        }
        if (feet.getItem() instanceof ResinTreadBootsItem) {
            return true;
        }
        return "resin_tread_boots".equals(BuiltInRegistries.ITEM.getKey(feet.getItem()).getPath());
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
        if (isStickyOrSnagSurface(level.getBlockState(feetPos))
                || isStickyOrSnagSurface(level.getBlockState(belowFeetPos))) {
            if (living.hasEffect(MobEffects.SLOWNESS)) {
                living.removeEffect(MobEffects.SLOWNESS);
            }
        }
    }

    private static boolean isStickyOrSnagSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        if (block instanceof SeepingPinePitchBlock
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.HONEY_BLOCK)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        return key != null
                && Entropica.MODID.equals(key.getNamespace())
                && "seeping_pine_pitch".equals(key.getPath());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Worn (Feet): Walks freely on Seeping Pine-Pitch, Honey Blocks & Sweet Berry Bushes without Slowness.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Amber Soles: Clears frost buildup and cuts fall damage by 35% (+3 safe fall height).")
                .withStyle(ChatFormatting.AQUA));
    }
}
