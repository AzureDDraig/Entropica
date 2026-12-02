package ddraig.net.entropica.item.biome29;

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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Spore-Stalker Moccasins ({@code entropica:spore_stalker_moccasins}) — soft-soled Thick Tundra Fur,
 * Mossy Aegis Plate, and Golden Spore Sac woodland trail boots of 3.29 Spore-Wood Alpine
 * ({@code 460} durability, {@code +2.0} Armor, {@code +1.5} Armor Toughness, {@code +0.20}
 * Knockback Resistance, {@code +3.0} Safe Fall Distance).
 * <ul>
 *   <li>Treads silently over {@code Yellow Spore Pods} without popping them and boosts bounce height
 *       on {@code Golden Spore Polypore} blocks &amp; slabs.</li>
 *   <li>Clears {@code ticksFrozen} and spore/moss {@code Nausea}, and buoys smoothly atop
 *       {@code Powder Snow} unless sneaking.</li>
 * </ul>
 */
public class SporeStalkerMoccasinsItem extends Item {

    public static final int DURABILITY = 460;

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_stalker_moccasins")
    );

    public SporeStalkerMoccasinsItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties props) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "spore_stalker_moccasins_feet");
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.FEET;
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR,
                        new AttributeModifier(modifierId, 2.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(modifierId, 1.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.KNOCKBACK_RESISTANCE,
                        new AttributeModifier(modifierId, 0.20D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.SAFE_FALL_DISTANCE,
                        new AttributeModifier(modifierId, 3.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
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

    public static boolean hasSporeStalkerMoccasins(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        if (feet == null || feet.isEmpty()) {
            return false;
        }
        if (feet.getItem() instanceof SporeStalkerMoccasinsItem) {
            return true;
        }
        return "spore_stalker_moccasins".equals(BuiltInRegistries.ITEM.getKey(feet.getItem()).getPath());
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

        tickWornMoccasins(level, living);
    }

    public static void tickWornMoccasins(ServerLevel level, LivingEntity living) {
        if (living.getTicksFrozen() > 0) {
            living.setTicksFrozen(0);
        }
        living.setIsInPowderSnow(false);

        if (living.hasEffect(MobEffects.NAUSEA)) {
            living.removeEffect(MobEffects.NAUSEA);
        }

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
        tooltipComponents.accept(Component.literal("Worn (Feet): Walks atop Powder Snow, clears Freeze & spore Nausea, and never pops Yellow Spore Pods.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Polypore Spring: Boosts bounce height on Golden Spore Polypore shelves & slabs.")
                .withStyle(ChatFormatting.YELLOW));
    }
}
