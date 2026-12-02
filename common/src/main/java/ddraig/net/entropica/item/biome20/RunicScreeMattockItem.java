package ddraig.net.entropica.item.biome20;

import ddraig.net.entropica.effect.BastionPoiseEffect;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Runic Scree Mattock — Aegis Bastion shield-head chisel-adze & geometric quartz hammer-poll
 * forged from Runic Aegis Shell Shards, Viscanite/Arcanite, and Tough Fiber Rope (560 durability).
 * Mines both Pickaxe and Shovel blocks at Diamond-tier speed, yields bonus Quartz from Quartz Rubble
 * and Gravel, harvests Shielding Bramble intact, stabilizes Loose Scree Slabs underfoot while held,
 * and right-clicks (6s CD) to raise a 1.5s projectile-deflecting Runic Bastion Guard with 0 durability loss.
 */
public class RunicScreeMattockItem extends Item {

    public static final int GUARD_DURATION_TICKS = 30;
    public static final int GUARD_COOLDOWN_TICKS = 120;
    public static final double SHOCKWAVE_RADIUS = 3.5D;

    private static final AtomicBoolean BREAK_HOOK_REGISTERED = new AtomicBoolean(false);
    private static final Map<UUID, Long> ACTIVE_GUARD_UNTIL_TICK = new ConcurrentHashMap<>();

    public RunicScreeMattockItem(Properties properties) {
        super(properties
                .stacksTo(1)
                .durability(560)
                .enchantable(15)
                .component(DataComponents.WEAPON, new Weapon(1))
                .attributes(createAttributes()));
        registerScreeBreakHookOnce();
        BastionPoiseEffect.registerCombatWardHookOnce();
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 6.5D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.5D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .build();
    }

    private static void registerScreeBreakHookOnce() {
        if (!BREAK_HOOK_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (level.isClientSide()
                    || !(level instanceof ServerLevel serverLevel)
                    || player == null
                    || player.isCreative()) {
                return EventResult.pass();
            }
            ItemStack held = player.getMainHandItem();
            if (!isMattockStack(held)) {
                return EventResult.pass();
            }

            // 1. Shears-grade intact harvest on Shielding Bramble
            if (ModBlocks.SHIELDING_BRAMBLE.isBound() && state.is(ModBlocks.SHIELDING_BRAMBLE.get()) && !player.isShiftKeyDown()) {
                Block bramble = state.getBlock();
                if (bramble.asItem() != Items.AIR) {
                    Block.popResource(serverLevel, pos, new ItemStack(bramble));
                }
                serverLevel.removeBlock(pos, false);
                held.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                player.awardStat(Stats.BLOCK_MINED.get(bramble));
                return EventResult.interruptFalse();
            }

            // 2. Prospector bonus Quartz & Aegis Quartz when breaking Quartz Rubble or Gravel without Silk Touch
            if (!hasSilkTouch(serverLevel, held)) {
                if (ModBlocks.QUARTZ_RUBBLE.isBound() && state.is(ModBlocks.QUARTZ_RUBBLE.get())) {
                    Block.popResource(serverLevel, pos, new ItemStack(Items.QUARTZ, 1));
                    if (serverLevel.random.nextFloat() < 0.20F && ModItems.AEGIS_QUARTZ.isBound()) {
                        Block.popResource(serverLevel, pos, new ItemStack(ModItems.AEGIS_QUARTZ.get(), 1));
                    }
                } else if (state.is(Blocks.GRAVEL)
                        || (ModBlocks.COARSE_GRAVEL.isBound() && state.is(ModBlocks.COARSE_GRAVEL.get()))) {
                    if (serverLevel.random.nextFloat() < 0.20F) {
                        Block.popResource(serverLevel, pos, new ItemStack(Items.QUARTZ, 1));
                    }
                }
            }

            return EventResult.pass();
        });
    }

    private static boolean hasSilkTouch(ServerLevel level, ItemStack tool) {
        if (tool == null || tool.isEmpty()) {
            return false;
        }
        return level.registryAccess()
                .lookup(Registries.ENCHANTMENT)
                .flatMap(reg -> reg.get(Enchantments.SILK_TOUCH))
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, tool) > 0)
                .orElse(false);
    }

    public static boolean isMattockStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof RunicScreeMattockItem
                || (ModItems.RUNIC_SCREE_MATTOCK.isBound() && stack.is(ModItems.RUNIC_SCREE_MATTOCK.get()));
    }

    public static boolean isHoldingMattock(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        return isMattockStack(entity.getMainHandItem()) || isMattockStack(entity.getOffhandItem());
    }

    public static boolean isActivelyGuarding(LivingEntity entity, long gameTime) {
        if (entity == null) {
            return false;
        }
        Long expiry = ACTIVE_GUARD_UNTIL_TICK.get(entity.getUUID());
        if (expiry == null) {
            return false;
        }
        if (gameTime > expiry) {
            ACTIVE_GUARD_UNTIL_TICK.remove(entity.getUUID());
            return false;
        }
        return isHoldingMattock(entity);
    }

    public static boolean isScreeOrBrambleFastTarget(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        return (ModBlocks.SHIELDING_BRAMBLE.isBound() && state.is(ModBlocks.SHIELDING_BRAMBLE.get()))
                || (ModBlocks.LOOSE_SCREE_SLAB.isBound() && state.is(ModBlocks.LOOSE_SCREE_SLAB.get()))
                || (ModBlocks.QUARTZ_RUBBLE.isBound() && state.is(ModBlocks.QUARTZ_RUBBLE.get()))
                || (ModBlocks.COARSE_GRAVEL.isBound() && state.is(ModBlocks.COARSE_GRAVEL.get()))
                || state.is(Blocks.GRAVEL);
    }

    public static boolean isMattockMineable(BlockState state) {
        if (isScreeOrBrambleFastTarget(state)) {
            return true;
        }
        if (state == null || state.isAir()) {
            return false;
        }
        try {
            if (state.is(BlockTags.INCORRECT_FOR_DIAMOND_TOOL)) {
                return false;
            }
            return state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_SHOVEL);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isScreeOrBrambleFastTarget(state)) {
            return 13.5F;
        }
        if (isMattockMineable(state)) {
            return 9.0F;
        }
        return 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return isMattockMineable(state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(1, miningEntity, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (ACTIVE_GUARD_UNTIL_TICK.size() > 512) {
                ACTIVE_GUARD_UNTIL_TICK.clear();
            }
            ACTIVE_GUARD_UNTIL_TICK.put(player.getUUID(), serverLevel.getGameTime() + GUARD_DURATION_TICKS);
            player.getCooldowns().addCooldown(stack, GUARD_COOLDOWN_TICKS);

            Holder<MobEffect> poiseHolder = BastionDraughtAmpouleItem.resolveBastionPoiseHolder();
            if (poiseHolder != null) {
                player.addEffect(new MobEffectInstance(poiseHolder, 80, 0, false, true, true));
            }

            // Knock back nearby hostile attackers and inflict brief Slowness II scree stagger
            AABB box = player.getBoundingBox().inflate(SHOCKWAVE_RADIUS, 2.0D, SHOCKWAVE_RADIUS);
            List<LivingEntity> hostiles = serverLevel.getEntitiesOfClass(LivingEntity.class, box,
                    e -> e instanceof Enemy && e.isAlive() && e != player);
            for (LivingEntity foe : hostiles) {
                Vec3 push = foe.position().subtract(player.position());
                double horiz = Math.hypot(push.x, push.z);
                if (horiz > 0.001D) {
                    foe.push((push.x / horiz) * 0.55D, 0.22D, (push.z / horiz) * 0.55D);
                    foe.hurtMarked = true;
                }
                foe.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), player);
            }

            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 0.9F, 1.08F);
            serverLevel.playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75F, 1.25F);
            serverLevel.sendParticles(new DustParticleOptions(0x26C6E4, 0.95F),
                    player.getX(), player.getY() + 0.9D, player.getZ(),
                    14, 0.55D, 0.35D, 0.55D, 0.03D);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Bastion Mattock: Diamond-speed Pickaxe + Shovel, bonus Quartz on Quartz Rubble & anchors Scree Slabs.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Right-Click (6s CD): 1.5s Runic Bastion Guard deflects projectiles (0 durability loss) & staggers foes.")
                .withStyle(ChatFormatting.AQUA));
    }
}
