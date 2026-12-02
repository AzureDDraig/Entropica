package ddraig.net.entropica.item.biome19;

import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.BlockEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Boreal Timber-Hatchet — Cyan Arcanite resonance timber-splitter with a Thick Tundra Fur-collared
 * Silver Pine haft and rear cant-hook claw (460 durability).
 * Cleanly fells up to 12 connected vertical trunk logs from the top down (hold Sneak for single-block chop),
 * harvests Silver Needles, Leaves, and carpets intact like Shears, and strips bark with a 5s Boreal Vigor surge.
 */
public class BorealTimberHatchetItem extends Item {

    public static final int MAX_FELL_LOGS = 12;
    public static final int SAP_SURGE_TICKS = 100;
    private static final AtomicBoolean FOLIAGE_HOOK_REGISTERED = new AtomicBoolean(false);
    private static final ThreadLocal<Boolean> FELLING_ACTIVE = ThreadLocal.withInitial(() -> false);

    private static final Map<Block, Block> VANILLA_STRIPPABLES = Map.ofEntries(
            Map.entry(Blocks.OAK_LOG, Blocks.STRIPPED_OAK_LOG),
            Map.entry(Blocks.OAK_WOOD, Blocks.STRIPPED_OAK_WOOD),
            Map.entry(Blocks.SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_LOG),
            Map.entry(Blocks.SPRUCE_WOOD, Blocks.STRIPPED_SPRUCE_WOOD),
            Map.entry(Blocks.BIRCH_LOG, Blocks.STRIPPED_BIRCH_LOG),
            Map.entry(Blocks.BIRCH_WOOD, Blocks.STRIPPED_BIRCH_WOOD),
            Map.entry(Blocks.JUNGLE_LOG, Blocks.STRIPPED_JUNGLE_LOG),
            Map.entry(Blocks.JUNGLE_WOOD, Blocks.STRIPPED_JUNGLE_WOOD),
            Map.entry(Blocks.ACACIA_LOG, Blocks.STRIPPED_ACACIA_LOG),
            Map.entry(Blocks.ACACIA_WOOD, Blocks.STRIPPED_ACACIA_WOOD),
            Map.entry(Blocks.DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_LOG),
            Map.entry(Blocks.DARK_OAK_WOOD, Blocks.STRIPPED_DARK_OAK_WOOD),
            Map.entry(Blocks.MANGROVE_LOG, Blocks.STRIPPED_MANGROVE_LOG),
            Map.entry(Blocks.MANGROVE_WOOD, Blocks.STRIPPED_MANGROVE_WOOD),
            Map.entry(Blocks.CHERRY_LOG, Blocks.STRIPPED_CHERRY_LOG),
            Map.entry(Blocks.CHERRY_WOOD, Blocks.STRIPPED_CHERRY_WOOD),
            Map.entry(Blocks.PALE_OAK_LOG, Blocks.STRIPPED_PALE_OAK_LOG),
            Map.entry(Blocks.PALE_OAK_WOOD, Blocks.STRIPPED_PALE_OAK_WOOD),
            Map.entry(Blocks.CRIMSON_STEM, Blocks.STRIPPED_CRIMSON_STEM),
            Map.entry(Blocks.CRIMSON_HYPHAE, Blocks.STRIPPED_CRIMSON_HYPHAE),
            Map.entry(Blocks.WARPED_STEM, Blocks.STRIPPED_WARPED_STEM),
            Map.entry(Blocks.WARPED_HYPHAE, Blocks.STRIPPED_WARPED_HYPHAE)
    );

    public BorealTimberHatchetItem(Properties properties) {
        super(properties
                .stacksTo(1)
                .durability(460)
                .enchantable(15)
                .component(DataComponents.WEAPON, new Weapon(1))
                .attributes(createAttributes()));
        registerFoliageAndFellingHookOnce();
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 6.0D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .build();
    }

    private static void registerFoliageAndFellingHookOnce() {
        if (!FOLIAGE_HOOK_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        BlockEvent.BREAK.register((level, pos, state, player, xp) -> {
            if (level.isClientSide()
                    || !(level instanceof ServerLevel serverLevel)
                    || player == null
                    || FELLING_ACTIVE.get()) {
                return EventResult.pass();
            }
            ItemStack held = player.getMainHandItem();
            boolean holdingHatchet = held.getItem() instanceof BorealTimberHatchetItem
                    || (ModItems.BOREAL_TIMBER_HATCHET.isBound() && held.is(ModItems.BOREAL_TIMBER_HATCHET.get()));
            if (!holdingHatchet) {
                return EventResult.pass();
            }

            // 1. Shears-grade harvest on Silver Pine Leaves, vanilla/mod leaves, & Silver Needle Carpet
            if (!player.isCreative() && isShearableFoliage(state)) {
                Block broken = state.getBlock();
                if (ModBlocks.SILVER_PINE_LEAVES.isBound() && state.is(ModBlocks.SILVER_PINE_LEAVES.get()) && !player.isShiftKeyDown()) {
                    if (ModItems.SILVER_NEEDLES.isBound()) {
                        Block.popResource(serverLevel, pos,
                                new ItemStack(ModItems.SILVER_NEEDLES.get(), 1 + serverLevel.random.nextInt(2)));
                    }
                    if (serverLevel.random.nextFloat() < 0.08F && ModBlocks.SILVER_PINE_SAPLING.isBound()) {
                        Block.popResource(serverLevel, pos, new ItemStack(ModBlocks.SILVER_PINE_SAPLING.get()));
                    }
                } else if (broken.asItem() != Items.AIR) {
                    Block.popResource(serverLevel, pos, new ItemStack(broken));
                }
                serverLevel.removeBlock(pos, false);
                held.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                player.awardStat(Stats.BLOCK_MINED.get(broken));
                return EventResult.interruptFalse();
            }

            // 2. Top-Down Canopy Felling (up to 11 additional connected vertical logs = 12 total when not sneaking)
            if (!player.isShiftKeyDown() && isLogBlock(state)) {
                List<BlockPos> extraLogs = collectUpperTrunkLogs(serverLevel, pos, state.getBlock(), MAX_FELL_LOGS - 1);
                if (!extraLogs.isEmpty()) {
                    FELLING_ACTIVE.set(true);
                    try {
                        for (BlockPos logPos : extraLogs) {
                            if (held.isEmpty()) {
                                break;
                            }
                            BlockState logState = serverLevel.getBlockState(logPos);
                            serverLevel.destroyBlock(logPos, !player.isCreative(), player);
                            if (!player.isCreative() && logState.getDestroySpeed(serverLevel, logPos) != 0.0F) {
                                held.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                            }
                        }
                    } finally {
                        FELLING_ACTIVE.set(false);
                    }
                    grantSapSurge(serverLevel, player, pos);
                }
            }
            return EventResult.pass();
        });
    }

    private static List<BlockPos> collectUpperTrunkLogs(ServerLevel level, BlockPos origin, Block targetLog, int maxExtra) {
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        visited.add(origin);
        queue.add(origin);

        while (!queue.isEmpty() && found.size() < maxExtra * 2) {
            BlockPos cur = queue.poll();
            for (int dy = 0; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        BlockPos next = cur.offset(dx, dy, dz);
                        if (next.getY() < origin.getY()
                                || Math.abs(next.getX() - origin.getX()) > 2
                                || Math.abs(next.getZ() - origin.getZ()) > 2
                                || !visited.add(next)) {
                            continue;
                        }
                        if (level.getBlockState(next).is(targetLog)) {
                            found.add(next);
                            queue.add(next);
                        }
                    }
                }
            }
        }

        // Sort strictly top-down so upper canopy trunk logs break first!
        found.sort((a, b) -> Integer.compare(b.getY(), a.getY()));
        return found.size() > maxExtra ? found.subList(0, maxExtra) : found;
    }

    public static boolean isLogBlock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if ((ModBlocks.SILVER_PINE_LOG.isBound() && state.is(ModBlocks.SILVER_PINE_LOG.get()))
                || (ModBlocks.SILVER_PINE_WOOD.isBound() && state.is(ModBlocks.SILVER_PINE_WOOD.get()))
                || (ModBlocks.STRIPPED_SILVER_PINE_LOG.isBound() && state.is(ModBlocks.STRIPPED_SILVER_PINE_LOG.get()))
                || (ModBlocks.STRIPPED_SILVER_PINE_WOOD.isBound() && state.is(ModBlocks.STRIPPED_SILVER_PINE_WOOD.get()))) {
            return true;
        }
        try {
            return state.is(BlockTags.LOGS);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isShearableFoliage(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        if ((ModBlocks.SILVER_PINE_LEAVES.isBound() && state.is(ModBlocks.SILVER_PINE_LEAVES.get()))
                || (ModBlocks.SILVER_NEEDLE_CARPET.isBound() && state.is(ModBlocks.SILVER_NEEDLE_CARPET.get()))
                || (ModBlocks.BLUE_FROZEN_MOSS_CARPET.isBound() && state.is(ModBlocks.BLUE_FROZEN_MOSS_CARPET.get()))
                || state.is(Blocks.MOSS_CARPET)
                || state.is(Blocks.VINE)
                || state.is(Blocks.COBWEB)) {
            return true;
        }
        try {
            return state.is(BlockTags.LEAVES);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    public static boolean isWoodOrBorealTarget(BlockState state) {
        if (isLogBlock(state) || isShearableFoliage(state)) {
            return true;
        }
        if (state == null || state.isAir()) {
            return false;
        }
        if (state.is(Blocks.MOSS_BLOCK)
                || (ModBlocks.BLUE_FROZEN_MOSS.isBound() && state.is(ModBlocks.BLUE_FROZEN_MOSS.get()))) {
            return true;
        }
        try {
            return state.is(BlockTags.MINEABLE_WITH_AXE) || state.is(BlockTags.MINEABLE_WITH_HOE);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (isShearableFoliage(state)) {
            return 14.0F;
        }
        if (isWoodOrBorealTarget(state)) {
            return 10.5F;
        }
        return 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return isWoodOrBorealTarget(state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(1, miningEntity, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        BlockState state = level.getBlockState(pos);
        BlockState stripped = resolveStrippedState(state);
        if (stripped == null) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            serverLevel.setBlock(pos, stripped, 11);
            serverLevel.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.05F);
            if (player != null) {
                EquipmentSlot slot = context.getHand() == InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                context.getItemInHand().hurtAndBreak(1, player, slot);
                grantSapSurge(serverLevel, player, pos);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static BlockState resolveStrippedState(BlockState state) {
        Block strippedBlock = null;
        if (ModBlocks.SILVER_PINE_LOG.isBound() && state.is(ModBlocks.SILVER_PINE_LOG.get())
                && ModBlocks.STRIPPED_SILVER_PINE_LOG.isBound()) {
            strippedBlock = ModBlocks.STRIPPED_SILVER_PINE_LOG.get();
        } else if (ModBlocks.SILVER_PINE_WOOD.isBound() && state.is(ModBlocks.SILVER_PINE_WOOD.get())
                && ModBlocks.STRIPPED_SILVER_PINE_WOOD.isBound()) {
            strippedBlock = ModBlocks.STRIPPED_SILVER_PINE_WOOD.get();
        } else if (VANILLA_STRIPPABLES.containsKey(state.getBlock())) {
            strippedBlock = VANILLA_STRIPPABLES.get(state.getBlock());
        }
        if (strippedBlock == null) {
            return null;
        }
        BlockState out = strippedBlock.defaultBlockState();
        if (state.hasProperty(RotatedPillarBlock.AXIS) && out.hasProperty(RotatedPillarBlock.AXIS)) {
            out = out.setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
        }
        return out;
    }

    private static void grantSapSurge(ServerLevel level, Player player, BlockPos pos) {
        if (player.getTicksFrozen() > 0) {
            player.setTicksFrozen(0);
        }
        Holder<MobEffect> vigor = BorealDraughtAmpouleItem.resolveBorealVigorHolder();
        if (vigor != null) {
            player.addEffect(new MobEffectInstance(vigor, SAP_SURGE_TICKS, 0, false, true, true));
        }
        level.sendParticles(new DustParticleOptions(0x88D8C2, 0.85F),
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                7, 0.28D, 0.28D, 0.28D, 0.02D);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Timber-Splitter: Fells up to 12 trunk logs top-down (Sneak = 1 block) & shears Needles/Leaves.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Bark Strip / Canopy Fell: Clears Freeze & grants 5s Boreal Vigor.")
                .withStyle(ChatFormatting.AQUA));
    }
}
