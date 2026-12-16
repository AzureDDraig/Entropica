package ddraig.net.entropica.block.biome47;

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
 * F1 — Amber-Tear Orchid ({@code entropica:amber_tear_orchid}) — Deep-emerald woodland slipper-orchid
 * of {@code 4.47 Amber Glade} cradling a glowing golden honey-resin teardrop ({@code Light 6}, Flower-Pot compatible).
 * <ul>
 *   <li>Strict ground-only placement (never floating on leaves, air, water, ice, snow layers, or logs).</li>
 *   <li>Right-clicking with a {@link Items#GLASS_BOTTLE} harvests {@code entropica:amber_nectar_bottle},
 *       while bare-handed right-clicking plucks a solidified {@code entropica:weeping_amber_tear} ({@code 0} new drop bloat)
 *       and sets {@link #HAS_NECTAR} to {@code false} until refilled on {@code randomTick}.</li>
 * </ul>
 */
public class AmberTearOrchidBlock extends EntropicaFlowerBlock implements BonemealableBlock {

    public static final BooleanProperty HAS_NECTAR = BooleanProperty.create("has_nectar");
    public static final VoxelShape SHAPE = Block.box(2.5D, 0.0D, 2.5D, 13.5D, 14.5D, 13.5D);

    public static final ResourceLocation BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_tear_orchid");
    public static final ResourceLocation AMBER_NECTAR_BOTTLE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_nectar_bottle");
    public static final ResourceLocation WEEPING_AMBER_TEAR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "weeping_amber_tear");

    private static final DustParticleOptions AMBER_SAP_DUST = new DustParticleOptions(0xF59E0B, 0.58F);
    private static final DustParticleOptions SPRING_DEW_DUST = new DustParticleOptions(0x8AC44B, 0.50F);

    public AmberTearOrchidBlock(Properties properties) {
        super(properties
                .offsetType(OffsetType.XZ)
                .lightLevel(AmberTearOrchidBlock::computeLightEmission)
                .randomTicks()
                .noCollision()
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(HAS_NECTAR, true));
    }

    public static int computeLightEmission(BlockState state) {
        return 6;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HAS_NECTAR);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(HAS_NECTAR) || super.isRandomlyTicking(state);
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
                || state.is(Blocks.FARMLAND)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (key != null && Entropica.MODID.equals(key.getNamespace())) {
            String path = key.getPath();
            if ("vitae_spring_stone".equals(path)
                    || "overgrown_aureate_calcite".equals(path)
                    || "overgrown_stone".equals(path)
                    || "vitae_moss".equals(path)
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

    public static Item resolveWeepingAmberTearItem() {
        return BuiltInRegistries.ITEM.getOptional(WEEPING_AMBER_TEAR_ID)
                .filter(item -> item != Items.AIR)
                .orElse(Items.HONEYCOMB);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (!state.getValue(HAS_NECTAR)) {
                if (!level.isClientSide()) {
                    player.displayClientMessage(
                            Component.literal("This Amber-Tear Orchid is still condensing fresh golden sap.")
                                    .withStyle(ChatFormatting.GOLD),
                            true
                    );
                }
                return InteractionResult.CONSUME;
            }
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                ItemStack filledBottle = new ItemStack(resolveNectarBottleItem());
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                if (stack.isEmpty() && !player.getAbilities().instabuild) {
                    player.setItemInHand(hand, filledBottle);
                } else if (!player.getInventory().add(filledBottle)) {
                    player.drop(filledBottle, false);
                }
                player.awardStat(Stats.ITEM_USED.get(Items.GLASS_BOTTLE));
                serverLevel.setBlock(pos, state.setValue(HAS_NECTAR, false), 3);
                serverLevel.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.06F);
                serverLevel.sendParticles(AMBER_SAP_DUST,
                        pos.getX() + 0.5D, pos.getY() + 0.68D, pos.getZ() + 0.5D,
                        7, 0.16D, 0.12D, 0.16D, 0.01D);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(HAS_NECTAR)) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                ItemStack tear = new ItemStack(resolveWeepingAmberTearItem());
                if (!player.getInventory().add(tear)) {
                    player.drop(tear, false);
                }
                serverLevel.setBlock(pos, state.setValue(HAS_NECTAR, false), 3);
                serverLevel.playSound(null, pos, SoundEvents.BEEHIVE_DRIP, SoundSource.BLOCKS, 0.9F, 1.15F);
                serverLevel.sendParticles(AMBER_SAP_DUST,
                        pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                        6, 0.14D, 0.10D, 0.14D, 0.01D);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(HAS_NECTAR)) {
            level.setBlock(pos, state.setValue(HAS_NECTAR, true), 3);
            level.sendParticles(AMBER_SAP_DUST,
                    pos.getX() + 0.5D, pos.getY() + 0.68D, pos.getZ() + 0.5D,
                    4, 0.14D, 0.10D, 0.14D, 0.01D);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        boolean hasNectar = state.getValue(HAS_NECTAR);
        if (random.nextInt(hasNectar ? 10 : 20) != 0) {
            return;
        }
        var offset = state.getOffset(pos);
        double x = pos.getX() + offset.x + 0.35D + random.nextDouble() * 0.30D;
        double y = pos.getY() + 0.54D + random.nextDouble() * 0.24D;
        double z = pos.getZ() + offset.z + 0.35D + random.nextDouble() * 0.30D;
        if (hasNectar && random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.DRIPPING_HONEY, x, y, z, 0.0D, 0.0D, 0.0D);
        } else {
            level.addParticle(random.nextBoolean() ? AMBER_SAP_DUST : SPRING_DEW_DUST, x, y, z, 0.0D, 0.008D, 0.0D);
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
        if (!state.getValue(HAS_NECTAR)) {
            level.setBlock(pos, state.setValue(HAS_NECTAR, true), 3);
            return;
        }
        BlockState freshState = this.defaultBlockState();
        for (int i = 0; i < 6; i++) {
            BlockPos target = pos.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            if (level.getBlockState(target).isAir() && freshState.canSurvive(level, target)) {
                level.setBlock(target, freshState, 3);
                break;
            }
        }
    }
}
