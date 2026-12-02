package ddraig.net.entropica.item.biome26;

import ddraig.net.entropica.Entropica;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Rift-Step Boots ({@code entropica:rift_boots}) — Obsidian Gargoyle Wing & Runic Aegis Shell
 * spatial mountaineering boots ({@code 445} durability, {@code +3} Armor, {@code +2} Toughness,
 * {@code +1.5} Safe Fall Distance).
 * <ul>
 *   <li>Immune to Gravity-Shear Rift Traps and Null-Field Bramble thorns.</li>
 *   <li>Negates minor falls ({@code < 7} blocks), cuts fall distance accumulation by {@code 75%}
 *       near void rifts, strips hostile {@code Levitation} when sneaking, and grants {@code 1}
 *       mid-air low-gravity Rift-Step boost per jump!</li>
 * </ul>
 */
public class RiftStepBootsItem extends Item {

    public static final int DURABILITY = 445;

    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET = ResourceKey.create(
            EquipmentAssets.ROOT_ID,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rift_boots")
    );

    private static final ResourceKey<Biome> VOID_CRACKED_ALPINE_KEY = ResourceKey.create(
            Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_cracked_alpine"));
    private static final ResourceKey<Biome> NULL_FRINGE_KEY = ResourceKey.create(
            Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "null_fringe"));

    private static final class RiftBootState {
        int lastTickProcessed = -1;
        int airborneTicks = 0;
        boolean wasJumpDown = false;
        boolean wasSprintDown = false;
        boolean usedMidAirBoost = false;
        double peakAirY = 0.0D;
    }

    private static final Map<String, RiftBootState> BOOT_STATES = new ConcurrentHashMap<>();

    public RiftStepBootsItem(Properties properties) {
        super(configureProperties(properties));
    }

    public static Properties configureProperties(Properties props) {
        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rift_boots_feet");
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.FEET;
        ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(modifierId, 3.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(modifierId, 2.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
                .add(Attributes.SAFE_FALL_DISTANCE, new AttributeModifier(modifierId, 1.5D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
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

    public static boolean hasRiftBoots(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        if (feet == null || feet.isEmpty()) {
            return false;
        }
        if (feet.getItem() instanceof RiftStepBootsItem) {
            return true;
        }
        return "rift_boots".equals(BuiltInRegistries.ITEM.getKey(feet.getItem()).getPath());
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (entity instanceof Player player) {
            boolean isWorn = slot == EquipmentSlot.FEET || player.getItemBySlot(EquipmentSlot.FEET) == stack;
            if (isWorn) {
                tickRiftBoots(player);
            }
        }
    }

    public static void tickRiftBoots(Player player) {
        if (player == null || player.level() == null) {
            return;
        }
        String stateKey = (player.level().isClientSide() ? "C:" : "S:") + player.getUUID();
        if (!player.isAlive() || !hasRiftBoots(player)) {
            if (!BOOT_STATES.isEmpty()) {
                BOOT_STATES.remove(stateKey);
            }
            return;
        }

        RiftBootState state = BOOT_STATES.computeIfAbsent(stateKey, k -> new RiftBootState());
        if (state.lastTickProcessed == player.tickCount) {
            return;
        }
        state.lastTickProcessed = player.tickCount;

        // 1. Sneak to anchor and strip hostile Levitation immediately
        if (!player.level().isClientSide() && player.isShiftKeyDown() && player.hasEffect(MobEffects.LEVITATION)) {
            player.removeEffect(MobEffects.LEVITATION);
            player.resetFallDistance();
        }

        // 2. Track airborne state & cushion falls (< 7 blocks always negated; -75% accumulation near void rifts)
        if (player.onGround() || player.isInWater() || player.isInLava() || player.onClimbable() || player.isPassenger()) {
            state.airborneTicks = 0;
            state.usedMidAirBoost = false;
            state.peakAirY = player.getY();
        } else {
            state.airborneTicks++;
            if (player.getY() > state.peakAirY) {
                state.peakAirY = player.getY();
            }
            double drop = state.peakAirY - player.getY();
            if (drop < 7.0D) {
                player.resetFallDistance();
            } else if (isNearVoidRift(player) && player.fallDistance > 0.0F) {
                float riftCushioned = (float) Math.max(0.0D, (drop - 4.5D) * 0.25D);
                if (player.fallDistance > riftCushioned) {
                    player.fallDistance = riftCushioned;
                }
            }
        }

        // 3. 1 Mid-Air Low-Gravity Boost per jump when pressing Jump or Sprint mid-air
        boolean jumpDown;
        boolean sprintDown;
        if (player instanceof ServerPlayer sp) {
            var inp = sp.getLastClientInput();
            jumpDown = inp.jump();
            sprintDown = inp.sprint();
        } else {
            jumpDown = player.isJumping();
            sprintDown = player.isSprinting();
        }
        boolean flying = player.getAbilities().flying || player.isFallFlying();
        boolean boostEdge = (jumpDown && !state.wasJumpDown) || (sprintDown && !state.wasSprintDown);

        if (state.airborneTicks >= 4 && !state.usedMidAirBoost && boostEdge && !flying) {
            state.usedMidAirBoost = true;
            state.peakAirY = player.getY();

            Vec3 dm = player.getDeltaMovement();
            Vec3 look = player.getLookAngle();
            player.setDeltaMovement(
                    dm.x * 0.85D + look.x * 0.26D,
                    Math.max(0.48D, dm.y * 0.25D + 0.46D),
                    dm.z * 0.85D + look.z * 0.26D
            );
            player.hasImpulse = true;
            if (player instanceof ServerPlayer sp) {
                sp.hurtMarked = true;
            }
            player.resetFallDistance();

            if (player.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.REVERSE_PORTAL,
                        player.getX(), player.getY() + 0.08D, player.getZ(),
                        14, 0.26D, 0.08D, 0.26D, 0.04D);
                sl.sendParticles(ParticleTypes.PORTAL,
                        player.getX(), player.getY() + 0.10D, player.getZ(),
                        10, 0.22D, 0.06D, 0.22D, 0.10D);
                sl.playSound(null, player.blockPosition(),
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.55F, 1.45F);
            }
        }

        state.wasJumpDown = jumpDown;
        state.wasSprintDown = sprintDown;
    }

    public static boolean isNearVoidRift(LivingEntity entity) {
        Level level = entity.level();
        BlockPos origin = entity.blockPosition();
        if (origin.getY() <= 16) {
            return true;
        }
        Holder<Biome> biome = level.getBiome(origin);
        if (biome.is(VOID_CRACKED_ALPINE_KEY) || biome.is(NULL_FRINGE_KEY)) {
            return true;
        }
        for (BlockPos check : BlockPos.betweenClosed(origin.offset(-2, -3, -2), origin.offset(2, 1, 2))) {
            BlockState st = level.getBlockState(check);
            if (!st.isAir()) {
                String path = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
                if ("void_stone".equals(path)
                        || "fissured_void_rock".equals(path)
                        || "void_gravity_trap".equals(path)
                        || "void_crystal_block".equals(path)
                        || "void_crystal_cluster".equals(path)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Worn (Feet): Immune to Gravity-Shear Traps & Null-Field Brambles; Sneak strips Levitation.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Rift-Step: Negates falls < 7m (-75% fall buildup near rifts) + 1 mid-air Jump/Sprint boost!")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
