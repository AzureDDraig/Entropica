package ddraig.net.entropica.block.biome46;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.EntropicaFloraGroundHelper;
import ddraig.net.entropica.block.EntropicaFlowerBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Sun-Dew Prism-Lily ({@code entropica:sun_dew_prism_lily}) — Sculpted 3D pearlescent-and-gold
 * chalice lily of {@code 4.46 Shimmering Glade} ({@code Light 6}, Flower-Pot compatible).
 * <ul>
 *   <li>Inherits fitted flower hitbox + horizontal offset alignment ({@link OffsetType#XZ}) and
 *       strict solid-ground placement (never floating on leaves, air, ice, snow layers, or logs).</li>
 *   <li>Emits {@code Light 6} and subtle golden-cyan shimmer particles.</li>
 *   <li>Right-clicking with a {@link Items#GLASS_BOTTLE} harvests {@code entropica:amber_nectar_bottle}
 *       (fallback {@link Items#HONEY_BOTTLE}) and sets {@link #HAS_DEW} to {@code false} until
 *       refilled on {@code randomTick}.</li>
 * </ul>
 */
public class SunDewPrismLilyBlock extends EntropicaFlowerBlock implements BonemealableBlock {

    public static final BooleanProperty HAS_DEW = BooleanProperty.create("has_dew");
    public static final VoxelShape SHAPE = Block.box(2.5D, 0.0D, 2.5D, 13.5D, 14.5D, 13.5D);

    public static final ResourceLocation BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sun_dew_prism_lily");
    public static final ResourceLocation AMBER_NECTAR_BOTTLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_nectar_bottle");

    private static final DustParticleOptions GOLDEN_SHIMMER_DUST = new DustParticleOptions(0xFDE68A, 0.55F);
    private static final DustParticleOptions CYAN_PRISM_DUST = new DustParticleOptions(0x67E8F9, 0.50F);

    public SunDewPrismLilyBlock(Properties properties) {
        super(properties
                .offsetType(OffsetType.XZ)
                .lightLevel(SunDewPrismLilyBlock::computeLightEmission)
                .randomTicks()
                .noCollision()
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(HAS_DEW, true));
    }

    public static int computeLightEmission(BlockState state) {
        return 6;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HAS_DEW);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(HAS_DEW) || super.isRandomlyTicking(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.move(state.getOffset(pos));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null
                || state.isAir()
                || !state.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(state)
                || EntropicaFloraGroundHelper.isLeavesBlock(state)
                || EntropicaFloraGroundHelper.isLogOrWoodOrPlanks(state)) {
            return false;
        }
        if (!state.isFaceSturdy(level, pos, Direction.UP)
                && !state.is(Blocks.FARMLAND)
                && !state.is(Blocks.MUD)) {
            return false;
        }
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.MUD)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.FARMLAND)
                || EntropicaFloraGroundHelper.isEntropicaMineralSandOrClay(state)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (key != null && Entropica.MODID.equals(key.getNamespace())) {
            String path = key.getPath();
            if ("overgrown_aureate_calcite".equals(path)
                    || "overgrown_stone".equals(path)
                    || "vitae_moss".equals(path)
                    || "aureate_calcite".equals(path)
                    || "vitreous_stone".equals(path)
                    || path.startsWith("overgrown_")
                    || path.endsWith("_turf")
                    || path.endsWith("_moss")
                    || path.endsWith("_loam")) {
                return true;
            }
        }
        try {
            if (state.is(BlockTags.DIRT)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return super.mayPlaceOn(state, level, pos);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        if (belowState.isAir()
                || !belowState.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(belowState)
                || EntropicaFloraGroundHelper.isLeavesBlock(belowState)
                || EntropicaFloraGroundHelper.isLogOrWoodOrPlanks(belowState)) {
            return false;
        }
        return this.mayPlaceOn(belowState, level, belowPos);
    }

    public static Item resolveNectarBottleItem() {
        return BuiltInRegistries.ITEM.getOptional(AMBER_NECTAR_BOTTLE_ID)
                .filter(item -> item != Items.AIR)
                .orElse(Items.HONEY_BOTTLE);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (!state.getValue(HAS_DEW)) {
                if (!level.isClientSide()) {
                    player.displayClientMessage(
                            Component.literal("This Sun-Dew Prism-Lily is still condensing fresh golden sun-dew.")
                                    .withStyle(ChatFormatting.YELLOW),
                            true
                    );
                }
                return InteractionResult.CONSUME;
            }

            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                Item nectarItem = resolveNectarBottleItem();
                ItemStack filledBottle = new ItemStack(nectarItem);

                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                if (stack.isEmpty() && !player.getAbilities().instabuild) {
                    player.setItemInHand(hand, filledBottle);
                } else if (!player.getInventory().add(filledBottle)) {
                    player.drop(filledBottle, false);
                }

                player.awardStat(Stats.ITEM_USED.get(Items.GLASS_BOTTLE));
                serverLevel.setBlock(pos, state.setValue(HAS_DEW, false), 3);

                serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.08F);
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.55F, 1.45F);
                serverLevel.sendParticles(GOLDEN_SHIMMER_DUST,
                        pos.getX() + 0.5D, pos.getY() + 0.68D, pos.getZ() + 0.5D,
                        6, 0.16D, 0.12D, 0.16D, 0.01D);
                serverLevel.sendParticles(CYAN_PRISM_DUST,
                        pos.getX() + 0.5D, pos.getY() + 0.72D, pos.getZ() + 0.5D,
                        4, 0.14D, 0.10D, 0.14D, 0.01D);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(HAS_DEW)) {
            level.setBlock(pos, state.setValue(HAS_DEW, true), 3);
            level.sendParticles(GOLDEN_SHIMMER_DUST,
                    pos.getX() + 0.5D, pos.getY() + 0.68D, pos.getZ() + 0.5D,
                    4, 0.14D, 0.10D, 0.14D, 0.01D);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        boolean hasDew = state.getValue(HAS_DEW);
        int chance = hasDew ? 9 : 18;
        if (random.nextInt(chance) != 0) {
            return;
        }
        var offset = state.getOffset(pos);
        double x = pos.getX() + offset.x + 0.34D + random.nextDouble() * 0.32D;
        double y = pos.getY() + 0.58D + random.nextDouble() * 0.24D;
        double z = pos.getZ() + offset.z + 0.34D + random.nextDouble() * 0.32D;

        int choice = random.nextInt(3);
        if (choice == 0) {
            level.addParticle(GOLDEN_SHIMMER_DUST, x, y, z, 0.0D, 0.010D, 0.0D);
        } else if (choice == 1) {
            level.addParticle(CYAN_PRISM_DUST, x, y, z, 0.0D, 0.010D, 0.0D);
        } else if (hasDew) {
            level.addParticle(ParticleTypes.END_ROD, x, y + 0.05D, z, 0.0D, 0.006D, 0.0D);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (!state.getValue(HAS_DEW)) {
            level.setBlock(pos, state.setValue(HAS_DEW, true), 3);
            return;
        }
        BlockState freshState = this.defaultBlockState();
        for (int i = 0; i < 6; i++) {
            BlockPos target = pos.offset(
                    random.nextInt(5) - 2,
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 2
            );
            if (level.getBlockState(target).isAir() && freshState.canSurvive(level, target)) {
                level.setBlock(target, freshState, 3);
                break;
            }
        }
    }
}
