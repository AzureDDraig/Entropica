package ddraig.net.entropica.item.biome15;

import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

/**
 * Copper Silt-Sieve — copper-framed Tough-Fiber Rope panning mesh (128 durability).
 * Right-click Grey Sand, Sand, Red Sand, Gravel, or Coarse Gravel to sift out mineral nuggets,
 * quartz, Dust-Core Shards, and rare emeralds (with richer mineral yields on Grey Sand!).
 */
public class CopperSiltSieveItem extends Item {
    public static final int COOLDOWN_TICKS = 8;

    private static final ResourceLocation WIND_SCOURED_LOESS_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "wind_scoured_loess");
    private static final ResourceLocation ABRASIVE_GRIT_DRIFT_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "abrasive_grit_drift");
    private static final ResourceLocation SCOURED_GRIT_SHARD_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "scoured_grit_shard");
    private static final ResourceLocation STARLIT_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "starlit_taiga_loam");

    public CopperSiltSieveItem(Properties properties) {
        super(properties.stacksTo(1).durability(128));
    }

    public static boolean isAlpineGritOrLoess(BlockState state) {
        if (state == null) {
            return false;
        }
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return WIND_SCOURED_LOESS_ID.equals(blockId) || ABRASIVE_GRIT_DRIFT_ID.equals(blockId);
    }

    public static boolean isStarlitTaigaLoam(BlockState state) {
        if (state == null) {
            return false;
        }
        return STARLIT_TAIGA_LOAM_ID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    private static final ResourceLocation GREY_SAND_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "grey_sand");
    private static final ResourceLocation QUARTZ_RUBBLE_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "quartz_rubble");
    private static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath("entropica", "coarse_gravel");

    public static boolean isSiftable(BlockState state) {
        if (state == null) {
            return false;
        }
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return GREY_SAND_ID.equals(blockId)
                || QUARTZ_RUBBLE_ID.equals(blockId)
                || COARSE_GRAVEL_ID.equals(blockId)
                || isAlpineGritOrLoess(state)
                || isStarlitTaigaLoam(state)
                || state.is(Blocks.SAND)
                || state.is(Blocks.RED_SAND)
                || state.is(Blocks.GRAVEL);
    }

    public static Item rollSiftedMineral(RandomSource random, boolean isGreySand) {
        int roll = random.nextInt(100);
        if (isGreySand && roll < 44 && random.nextBoolean()) {
            // Grey Sand carries richer glacial-basalt metallic silt
            roll = random.nextInt(100);
        }
        if (roll < 24) {
            return Items.FLINT;
        } else if (roll < 44) {
            return Items.CLAY_BALL;
        } else if (roll < 62) {
            return Items.IRON_NUGGET;
        } else if (roll < 76) {
            return Items.GOLD_NUGGET;
        } else if (roll < 86) {
            return Items.RAW_COPPER;
        } else if (roll < 94) {
            return Items.QUARTZ;
        } else if (roll < 98) {
            return ModItems.DUST_CORE_SHARD.isBound() ? ModItems.DUST_CORE_SHARD.get() : Items.QUARTZ;
        } else {
            return Items.EMERALD;
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (!isSiftable(state)) {
            return super.useOn(ctx);
        }

        Player player = ctx.getPlayer();
        ItemStack stack = ctx.getItemInHand();
        if (player != null && player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            boolean isGreySand = ModBlocks.GREY_SAND.isBound() && state.is(ModBlocks.GREY_SAND.get());
            boolean isQuartzRubble = ModBlocks.QUARTZ_RUBBLE.isBound() && state.is(ModBlocks.QUARTZ_RUBBLE.get());
            boolean isAlpineGrit = isAlpineGritOrLoess(state);
            boolean isStarlitLoam = isStarlitTaigaLoam(state);

            serverLevel.levelEvent(2001, pos, Block.getId(state));
            serverLevel.removeBlock(pos, false);

            serverLevel.playSound(null, pos, SoundEvents.SAND_STEP, SoundSource.BLOCKS, 0.85F, 1.0F);
            serverLevel.playSound(null, pos, SoundEvents.BRUSH_SAND_COMPLETED, SoundSource.BLOCKS, 0.9F, 1.1F);
            if (isQuartzRubble || isAlpineGrit || isStarlitLoam) {
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.75F, 1.3F);
            }
            serverLevel.sendParticles(isStarlitLoam ? ParticleTypes.END_ROD : ParticleTypes.ASH,
                    pos.getX() + 0.5D, pos.getY() + 0.55D, pos.getZ() + 0.5D,
                    8, 0.25D, 0.2D, 0.25D, 0.02D);

            if (player != null) {
                player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
                stack.hurtAndBreak(1, player, ctx.getHand());
            }

            if (isStarlitLoam) {
                Item stardust = ModItems.STARDUST_FRAGMENT.isBound() ? ModItems.STARDUST_FRAGMENT.get() : Items.AMETHYST_SHARD;
                spawnSiftedStack(serverLevel, pos, new ItemStack(stardust, 1 + serverLevel.random.nextInt(2)));
                if (serverLevel.random.nextFloat() < 0.30F) {
                    spawnSiftedStack(serverLevel, pos, new ItemStack(Items.QUARTZ, 1));
                }
            } else if (isAlpineGrit) {
                Item shardItem = BuiltInRegistries.ITEM.getOptional(SCOURED_GRIT_SHARD_ID).orElse(Items.QUARTZ);
                int shardCount = 1 + serverLevel.random.nextInt(2);
                spawnSiftedStack(serverLevel, pos, new ItemStack(shardItem, shardCount));
                if (serverLevel.random.nextFloat() < 0.40F) {
                    spawnSiftedStack(serverLevel, pos, new ItemStack(Items.QUARTZ, 1));
                }
                if (serverLevel.random.nextFloat() < 0.25F && ModItems.AEGIS_QUARTZ.isBound()) {
                    spawnSiftedStack(serverLevel, pos, new ItemStack(ModItems.AEGIS_QUARTZ.get(), 1));
                }
                if (serverLevel.random.nextFloat() < 0.20F && ModItems.DUST_CORE_SHARD.isBound()) {
                    spawnSiftedStack(serverLevel, pos, new ItemStack(ModItems.DUST_CORE_SHARD.get(), 1));
                }
            } else if (isQuartzRubble) {
                spawnSiftedStack(serverLevel, pos, new ItemStack(Items.QUARTZ, 2));
                if (serverLevel.random.nextFloat() < 0.35F && ModItems.AEGIS_QUARTZ.isBound()) {
                    spawnSiftedStack(serverLevel, pos, new ItemStack(ModItems.AEGIS_QUARTZ.get(), 1));
                }
                if (serverLevel.random.nextFloat() < 0.15F && ModItems.DUST_CORE_SHARD.isBound()) {
                    spawnSiftedStack(serverLevel, pos, new ItemStack(ModItems.DUST_CORE_SHARD.get(), 1));
                }
            } else {
                int drops = serverLevel.random.nextFloat() < (isGreySand ? 0.65F : 0.35F) ? 2 : 1;
                for (int i = 0; i < drops; i++) {
                    Item reward = rollSiftedMineral(serverLevel.random, isGreySand);
                    spawnSiftedStack(serverLevel, pos, new ItemStack(reward));
                }
            }
        }

        return InteractionResult.SUCCESS;
    }

    private static void spawnSiftedStack(ServerLevel serverLevel, BlockPos pos, ItemStack rewardStack) {
        ItemEntity itemEntity = new ItemEntity(
                serverLevel,
                pos.getX() + 0.5D,
                pos.getY() + 0.65D,
                pos.getZ() + 0.5D,
                rewardStack
        );
        itemEntity.setDeltaMovement(
                (serverLevel.random.nextDouble() - 0.5D) * 0.12D,
                0.18D + serverLevel.random.nextDouble() * 0.08D,
                (serverLevel.random.nextDouble() - 0.5D) * 0.12D
        );
        itemEntity.setDefaultPickUpDelay();
        serverLevel.addFreshEntity(itemEntity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
        tooltipComponents.accept(Component.literal("Use on Sand/Gravel/Rubble/Loess: Sifts mineral drops from Sand, Gravel, Grey Sand, Quartz Rubble, or Alpine Loess & Grit.")
                .withStyle(ChatFormatting.GOLD));
        tooltipComponents.accept(Component.literal("Rich Yields: Grey Sand yields metals & Dust-Core Shards; Quartz Rubble yields 2x Quartz; Alpine Loess & Grit yield Scoured Grit-Shards.")
                .withStyle(ChatFormatting.AQUA));
    }
}
