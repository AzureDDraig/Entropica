package ddraig.net.entropica.item.biome28;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.effect.TempestWardEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Gale-Anchor Crampons ({@code entropica:gale_anchor_crampons}) — copper-grounded Wind-Sheared
 * Fulgurite &amp; Patina Aegis Plate storm-climbing boots ({@code 480} durability, {@code +3.0}
 * Armor, {@code +2.0} Toughness, {@code +0.45} Knockback Resistance, {@code +2.0} Safe Fall Distance).
 * <ul>
 *   <li>Clears freeze buildup, steadies horizontal ice slip unless sprint-jumping, and cushions
 *       short ridge drops ({@code < 5.5} blocks).</li>
 *   <li>Absorbs nearby lightning strikes via {@link #onAbsorbNearbyLightning(LivingEntity)} to grant
 *       {@code Speed II}, {@code Absorption II}, and {@code Tempest Ward}!</li>
 * </ul>
 */
public class GaleAnchorCramponsItem extends Item {

    public static final int DURABILITY = 480;
    public static final double CUSHIONED_DROP_HEIGHT = 5.5D;

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "gale_anchor_crampons")
    );

    private static final Set<String> SLICK_MOD_ICE_PATHS = Set.of(
            "zephyr_ice",
            "fulgurite_ice",
            "mirage_ice",
            "glimmer_ice",
            "rotten_ice"
    );

    private static final class CramponRidgeState {
        int lastTickProcessed = -1;
        double peakAirY = 0.0D;
    }

    private static final Map<String, CramponRidgeState> CRAMPON_STATES = new ConcurrentHashMap<>();

    public GaleAnchorCramponsItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties props) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                Entropica.MODID, "gale_anchor_crampons_feet");
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.FEET;
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR,
                        new AttributeModifier(modifierId, 3.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(modifierId, 2.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.KNOCKBACK_RESISTANCE,
                        new AttributeModifier(modifierId, 0.45D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.SAFE_FALL_DISTANCE,
                        new AttributeModifier(modifierId, 2.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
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

    public static boolean hasGaleAnchorCrampons(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        if (feet == null || feet.isEmpty()) {
            return false;
        }
        if (feet.getItem() instanceof GaleAnchorCramponsItem) {
            return true;
        }
        return "gale_anchor_crampons".equals(BuiltInRegistries.ITEM.getKey(feet.getItem()).getPath());
    }

    /**
     * Grounds a nearby lightning strike into the wearer's crampons, clearing freeze and granting
     * {@code Speed II} ({@code 160t}), {@code Absorption II} ({@code 240t}), and {@code Tempest Ward} ({@code 200t}).
     */
    public static void onAbsorbNearbyLightning(LivingEntity entity) {
        if (entity == null || !entity.isAlive()) {
            return;
        }
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 1, false, true, true));
        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 1, false, true, true));

        Holder<MobEffect> tempestWardHolder = TempestWardEffect.resolveHolder();
        if (tempestWardHolder != null) {
            entity.addEffect(new MobEffectInstance(tempestWardHolder, 200, 0, false, true, true));
        } else {
            entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 0, false, true, true));
        }

        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    entity.getX(), entity.getY() + 0.25D, entity.getZ(),
                    14, 0.30D, 0.18D, 0.30D, 0.05D);
            serverLevel.playSound(null, entity.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (entity instanceof LivingEntity living) {
            boolean isWorn = slot == EquipmentSlot.FEET || living.getItemBySlot(EquipmentSlot.FEET) == stack;
            if (isWorn) {
                tickWornCrampons(living);
            }
        }
    }

    public static void tickWornCrampons(LivingEntity living) {
        if (living == null || living.level() == null) {
            return;
        }
        String stateKey = (living.level().isClientSide() ? "C:" : "S:") + living.getUUID();
        if (!living.isAlive() || !hasGaleAnchorCrampons(living)) {
            if (!CRAMPON_STATES.isEmpty()) {
                CRAMPON_STATES.remove(stateKey);
            }
            return;
        }

        CramponRidgeState state = CRAMPON_STATES.computeIfAbsent(stateKey, k -> new CramponRidgeState());
        if (state.lastTickProcessed == living.tickCount) {
            return;
        }
        state.lastTickProcessed = living.tickCount;

        // 1. Clear freeze buildup on snow & ice ridges
        if (living.getTicksFrozen() > 0) {
            living.setTicksFrozen(0);
        }

        // 2. Steady horizontal ice slip when not sprint-jumping
        BlockPos belowPos = BlockPos.containing(living.getX(), living.getY() - 0.2D, living.getZ());
        BlockState below = living.level().getBlockState(belowPos);
        if (living.onGround() && isIceOrSnowSurface(below)) {
            boolean jumpDown = (living instanceof ServerPlayer sp)
                    ? sp.getLastClientInput().jump()
                    : living.isJumping();
            boolean sprintJumping = living.isSprinting() && jumpDown;
            if (!sprintJumping) {
                boolean activelyMoving;
                if (living instanceof ServerPlayer sp) {
                    var inp = sp.getLastClientInput();
                    activelyMoving = inp.forward() || inp.backward() || inp.left() || inp.right();
                } else {
                    activelyMoving = Math.abs(living.zza) > 0.01F || Math.abs(living.xxa) > 0.01F;
                }
                if (!activelyMoving) {
                    Vec3 dm = living.getDeltaMovement();
                    if (Math.abs(dm.x) > 0.002D || Math.abs(dm.z) > 0.002D) {
                        living.setDeltaMovement(dm.x * 0.50D, dm.y, dm.z * 0.50D);
                        if (living instanceof ServerPlayer sp) {
                            sp.hurtMarked = true;
                        }
                    }
                }
            }
        }

        // 3. Cushion short ridge drops (< 5.5 blocks)
        if (living.onGround() || living.isInWater() || living.isInLava() || living.onClimbable() || living.isPassenger()) {
            state.peakAirY = living.getY();
        } else {
            if (living.getY() > state.peakAirY) {
                state.peakAirY = living.getY();
            }
            double drop = state.peakAirY - living.getY();
            if (drop < CUSHIONED_DROP_HEIGHT) {
                living.resetFallDistance();
            }
        }
    }

    private static boolean isIceOrSnowSurface(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.FROSTED_ICE)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.SNOW)
                || state.is(Blocks.POWDER_SNOW)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (Entropica.MODID.equals(key.getNamespace()) && SLICK_MOD_ICE_PATHS.contains(key.getPath())) {
            return true;
        }
        try {
            return state.is(BlockTags.ICE) || state.is(BlockTags.SNOW);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Worn (Feet): Stops ice sliding, clears freeze buildup, and cushions drops under 5.5 blocks.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Storm Grounding: Nearby lightning grants Speed II, Absorption II & Tempest Ward!")
                .withStyle(ChatFormatting.AQUA));
    }
}
