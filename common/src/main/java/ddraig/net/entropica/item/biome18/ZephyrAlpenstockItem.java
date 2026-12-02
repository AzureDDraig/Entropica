package ddraig.net.entropica.item.biome18;

import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.component.DataComponents;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Zephyr Alpenstock — Aura-glazed mountaineer ice-axe of 2.18 Aura-Glazed Peak (384 durability).
 * Rapidly carves ice (14x) and mountain stone/calcite (8x), harvests ice blocks cleanly intact without
 * melting into water, and right-clicks against cliff faces to arrest falls and vault upward.
 */
public class ZephyrAlpenstockItem extends Item {

    public static final int VAULT_COOLDOWN_TICKS = 30;
    private static final AtomicBoolean ICE_HARVEST_HOOK_REGISTERED = new AtomicBoolean(false);

    public ZephyrAlpenstockItem(Properties properties) {
        super(properties
                .stacksTo(1)
                .durability(384)
                .enchantable(15)
                .component(DataComponents.WEAPON, new Weapon(1))
                .attributes(createAttributes()));
        registerCleanIceHarvestHookOnce();
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 3.0D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.0D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .build();
    }

    private static void registerCleanIceHarvestHookOnce() {
        if (!ICE_HARVEST_HOOK_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (level.isClientSide()
                    || !(level instanceof ServerLevel serverLevel)
                    || player == null
                    || player.isCreative()) {
                return EventResult.pass();
            }
            if (!isIceTarget(state)) {
                return EventResult.pass();
            }
            ItemStack held = player.getMainHandItem();
            boolean holdingAlpenstock = held.getItem() instanceof ZephyrAlpenstockItem
                    || (ModItems.ZEPHYR_ALPENSTOCK.isBound() && held.is(ModItems.ZEPHYR_ALPENSTOCK.get()));
            if (!holdingAlpenstock || hasSilkTouch(serverLevel, held)) {
                return EventResult.pass();
            }
            Block brokenBlock = state.getBlock();
            if (brokenBlock.asItem() == Items.AIR) {
                return EventResult.pass();
            }
            Block.popResource(serverLevel, pos, new ItemStack(brokenBlock));
            serverLevel.removeBlock(pos, false);
            held.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            player.awardStat(Stats.BLOCK_MINED.get(brokenBlock));
            player.causeFoodExhaustion(0.005F);
            return EventResult.interruptFalse();
        });
    }

    public static boolean isIceTarget(BlockState state) {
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

    public static boolean isPickaxeTarget(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.CALCITE)) {
            return true;
        }
        try {
            return state.is(BlockTags.MINEABLE_WITH_PICKAXE);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isIceTarget(state)) {
            return 14.0F;
        }
        if (isPickaxeTarget(state)) {
            return 8.0F;
        }
        return 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return isIceTarget(state) || isPickaxeTarget(state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (state.getDestroySpeed(level, pos) != 0.0F) {
                stack.hurtAndBreak(1, miningEntity, EquipmentSlot.MAINHAND);
            }
            if (!(miningEntity instanceof Player) && state.is(Blocks.ICE) && !hasSilkTouch(serverLevel, stack)) {
                serverLevel.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                Block.popResource(serverLevel, pos, new ItemStack(Blocks.ICE));
            }
        }
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        return tryVaultOnCliff(context.getLevel(), player, context.getHand());
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return tryVaultOnCliff(level, player, hand);
    }

    private InteractionResult tryVaultOnCliff(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }
        if (!hasCliffAnchorNearby(level, player)) {
            return InteractionResult.PASS;
        }

        player.resetFallDistance();
        Vec3 dm = player.getDeltaMovement();
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(
                dm.x * 0.45D + look.x * 0.22D,
                Math.max(0.78D, dm.y * 0.2D + 0.78D),
                dm.z * 0.45D + look.z * 0.22D
        );
        player.hurtMarked = true;
        player.getCooldowns().addCooldown(stack, VAULT_COOLDOWN_TICKS);

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            stack.hurtAndBreak(1, player, hand);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.8F, 1.35F);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 1.4F);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    player.getX(), player.getY() + 0.9D, player.getZ(),
                    8, 0.28D, 0.25D, 0.28D, 0.04D);
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    player.getX(), player.getY() + 0.3D, player.getZ(),
                    6, 0.25D, 0.12D, 0.25D, 0.025D);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }

    private static boolean hasCliffAnchorNearby(Level level, Player player) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() == HitResult.Type.BLOCK
                && hit.getLocation().distanceToSqr(player.getEyePosition()) <= 3.5D * 3.5D) {
            BlockPos hitPos = hit.getBlockPos();
            if (isVaultableCliffBlock(level, hitPos, level.getBlockState(hitPos))) {
                return true;
            }
        }

        double px = player.getX();
        double pz = player.getZ();
        int minX = Mth.floor(px - 1.35D);
        int maxX = Mth.floor(px + 1.35D);
        int minY = Mth.floor(player.getY() + 0.2D);
        int maxY = Mth.floor(player.getY() + 1.6D);
        int minZ = Mth.floor(pz - 1.35D);
        int maxZ = Mth.floor(pz + 1.35D);
        double maxHorizSq = 1.35D * 1.35D;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                double closestX = Mth.clamp(px, x, x + 1.0D);
                double dx = px - closestX;
                for (int z = minZ; z <= maxZ; z++) {
                    double closestZ = Mth.clamp(pz, z, z + 1.0D);
                    double dz = pz - closestZ;
                    if (dx * dx + dz * dz <= maxHorizSq) {
                        cursor.set(x, y, z);
                        if (isVaultableCliffBlock(level, cursor, level.getBlockState(cursor))) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static boolean isVaultableCliffBlock(Level level, BlockPos pos, BlockState state) {
        if (state == null || state.isAir() || !state.getFluidState().isEmpty()) {
            return false;
        }
        return !state.getCollisionShape(level, pos).isEmpty() || isIceTarget(state);
    }

    private static boolean hasSilkTouch(ServerLevel level, ItemStack tool) {
        if (tool == null || tool.isEmpty()) {
            return false;
        }
        if (EnchantmentHelper.hasTag(tool, EnchantmentTags.PREVENTS_ICE_MELTING)) {
            return true;
        }
        return level.registryAccess()
                .lookup(Registries.ENCHANTMENT)
                .flatMap(reg -> reg.get(Enchantments.SILK_TOUCH))
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, tool) > 0)
                .orElse(false);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Ice-Axe: Carves Ice intact without Silk Touch (14x) & mines Calcite/Stone (8x).")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Right-Click Cliff Face: Arrests falls and vaults upward (1.5s cooldown).")
                .withStyle(ChatFormatting.AQUA));
    }
}
