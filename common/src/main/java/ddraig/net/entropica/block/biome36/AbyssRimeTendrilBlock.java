package ddraig.net.entropica.block.biome36;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Frosted Abyss-Kelp Tendril ({@code entropica:abyss_rime_tendril}) — End-Tip block of the 2-block
 * Glow-Berry-style hanging cavern &amp; underwater kelp-vine of {@code 3.36 Cold Abyssal Chasm}
 * ({@code berries=false/true}, {@code waterlogged=false/true}).
 * <ul>
 *   <li>Pairs seamlessly with {@link AbyssRimeTendrilPlantBlock}.</li>
 *   <li>Natural growth rolls {@code ~35%} phosphor-lit ({@code berries=true}, {@code Light 7})
 *       and {@code ~65%} bare ({@code berries=false}, {@code Light 3}).</li>
 *   <li>Right-clicking a phosphor-lit bladder harvests {@code 1x entropica:abyssal_tendril} and resets to bare.</li>
 * </ul>
 */
public class AbyssRimeTendrilBlock extends GrowingPlantHeadBlock implements SimpleWaterloggedBlock {

    public static final MapCodec<AbyssRimeTendrilBlock> CODEC = simpleCodec(AbyssRimeTendrilBlock::new);
    public static final BooleanProperty BERRIES = BlockStateProperties.BERRIES;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    protected static final VoxelShape SHAPE = Block.box(2.0D, 2.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final float MIXED_BLADDER_CHANCE = 0.35F;

    private static final DustParticleOptions PHOSPHOR_BLADDER_SPARK =
            new DustParticleOptions(0x54EECC, 0.60F);

    public AbyssRimeTendrilBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false, 0.10D);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(AGE, 0)
                .setValue(BERRIES, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends GrowingPlantHeadBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BERRIES, WATERLOGGED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        BlockState base = super.getStateForPlacement(context);
        if (base == null) {
            base = this.defaultBlockState();
        }
        return base.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
        return 1;
    }

    @Override
    protected boolean canGrowInto(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }

    @Override
    protected Block getBodyBlock() {
        return BuiltInRegistries.BLOCK.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "abyss_rime_tendril_plant"));
    }

    @Override
    protected BlockState updateBodyAfterConvertedFromHead(BlockState headState, BlockState bodyState) {
        return bodyState
                .setValue(BERRIES, headState.getValue(BERRIES))
                .setValue(WATERLOGGED, headState.getValue(WATERLOGGED));
    }

    @Override
    protected BlockState getGrowIntoState(BlockState state, RandomSource random) {
        return super.getGrowIntoState(state, random)
                .setValue(BERRIES, random.nextFloat() < MIXED_BLADDER_CHANCE)
                .setValue(WATERLOGGED, state.getValue(WATERLOGGED));
    }

    @Override
    protected boolean canAttachTo(BlockState state) {
        return !state.isAir();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState aboveState = level.getBlockState(abovePos);
        if (aboveState.is(this) || aboveState.is(this.getBodyBlock())) {
            return true;
        }
        return canHangBeneath(aboveState, level, abovePos);
    }

    static boolean canHangBeneath(BlockState aboveState, LevelReader level, BlockPos abovePos) {
        if (aboveState == null || aboveState.isAir()) {
            return false;
        }
        if (aboveState.isFaceSturdy(level, abovePos, Direction.DOWN)) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(aboveState.getBlock());
        if (key != null) {
            String path = key.getPath();
            if (path.endsWith("_leaves")
                    || "deep_sea_slate".equals(path)
                    || "abyssal_chasm_moss".equals(path)
                    || "abyssal_lantern_cap_block".equals(path)
                    || "abyssal_lantern_cap_gill_block".equals(path)) {
                return true;
            }
        }
        try {
            return aboveState.is(BlockTags.LEAVES) || aboveState.is(BlockTags.ICE);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(BERRIES)) {
            if (!level.isClientSide() && ModItems.ABYSSAL_TENDRIL.isBound()) {
                popResource(level, pos, new ItemStack(ModItems.ABYSSAL_TENDRIL.get()));
                level.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 1.10F);
                level.setBlock(pos, state.setValue(BERRIES, false), 2);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (!state.getValue(BERRIES) && random.nextBoolean()) {
            level.setBlock(pos, state.setValue(BERRIES, true), 2);
        } else {
            BlockPos belowPos = pos.below();
            BlockState belowState = level.getBlockState(belowPos);
            if (belowState.isAir() || belowState.is(Blocks.WATER)) {
                int age = Math.min(25, state.getValue(AGE) + 1);
                level.setBlock(pos, this.updateBodyAfterConvertedFromHead(state, this.getBodyBlock().defaultBlockState()), 2);
                level.setBlock(belowPos, this.defaultBlockState()
                        .setValue(AGE, age)
                        .setValue(BERRIES, random.nextFloat() < MIXED_BLADDER_CHANCE)
                        .setValue(WATERLOGGED, belowState.is(Blocks.WATER)), 2);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getValue(BERRIES) && random.nextInt(7) == 0) {
            double x = pos.getX() + 0.30D + random.nextDouble() * 0.40D;
            double y = pos.getY() + 0.20D + random.nextDouble() * 0.55D;
            double z = pos.getZ() + 0.30D + random.nextDouble() * 0.40D;
            level.addParticle(PHOSPHOR_BLADDER_SPARK, x, y, z, 0.0D, 0.008D, 0.0D);
        }
    }
}
