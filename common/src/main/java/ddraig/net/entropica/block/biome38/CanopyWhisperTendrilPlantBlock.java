package ddraig.net.entropica.block.biome38;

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
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Canopy Whisper-Tendril Plant ({@code entropica:canopy_whisper_tendril_plant}) — Body-Segment
 * block of the 2-block hanging banyan &amp; spore-cypress vine ({@code berries=false/true}, {@code Light 3 / 8}).
 */
public class CanopyWhisperTendrilPlantBlock extends GrowingPlantBodyBlock implements BonemealableBlock {

    public static final MapCodec<CanopyWhisperTendrilPlantBlock> CODEC = simpleCodec(CanopyWhisperTendrilPlantBlock::new);
    public static final BooleanProperty BERRIES = BlockStateProperties.BERRIES;
    protected static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);

    private static final DustParticleOptions CYAN_PEARL_MOTE =
            new DustParticleOptions(0x64EEEC, 0.54F);

    public CanopyWhisperTendrilPlantBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false);
        this.registerDefaultState(this.stateDefinition.any().setValue(BERRIES, false));
    }

    @Override
    protected MapCodec<? extends GrowingPlantBodyBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BERRIES);
    }

    @Override
    protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock) BuiltInRegistries.BLOCK.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "canopy_whisper_tendril"));
    }

    @Override
    protected BlockState updateHeadAfterConvertedFromBody(BlockState bodyState, BlockState headState) {
        return headState.setValue(BERRIES, bodyState.getValue(BERRIES));
    }

    @Override
    protected boolean canAttachTo(BlockState state) {
        return !state.isAir();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        if (!belowState.is(this) && !belowState.is(this.getHeadBlock())) {
            return false;
        }
        BlockPos abovePos = pos.above();
        BlockState aboveState = level.getBlockState(abovePos);
        if (aboveState.is(this) || aboveState.is(this.getHeadBlock())) {
            return true;
        }
        return CanopyWhisperTendrilBlock.canHangBeneath(aboveState, level, abovePos);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(BERRIES)) {
            if (!level.isClientSide() && ModItems.ABYSSAL_TENDRIL.isBound()) {
                popResource(level, pos, new ItemStack(ModItems.ABYSSAL_TENDRIL.get()));
                level.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 1.18F);
                level.setBlock(pos, state.setValue(BERRIES, false), 2);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getValue(BERRIES) && random.nextInt(12) == 0) {
            level.addParticle(
                    CYAN_PEARL_MOTE,
                    pos.getX() + 0.25D + random.nextDouble() * 0.50D,
                    pos.getY() + 0.20D + random.nextDouble() * 0.60D,
                    pos.getZ() + 0.25D + random.nextDouble() * 0.50D,
                    0.0D, -0.008D, 0.0D
            );
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return !state.getValue(BERRIES);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(BERRIES, true), 2);
    }
}
