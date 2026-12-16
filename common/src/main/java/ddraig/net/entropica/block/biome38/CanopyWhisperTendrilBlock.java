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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Canopy Whisper-Tendril ({@code entropica:canopy_whisper_tendril}) — End-Tip block of the 2-block
 * hanging banyan &amp; spore-cypress vine of {@code 4.38 Whispering Grove}
 * ({@code berries=false/true}, {@code Light 3 / 8}).
 * <ul>
 *   <li>Pairs seamlessly with {@link CanopyWhisperTendrilPlantBlock}.</li>
 *   <li>Natural growth rolls {@code ~35%} glowing cyan hush-pearls ({@code berries=true}, {@code Light 8}).</li>
 *   <li>Right-clicking a glowing pearl picks {@code 1x entropica:abyssal_tendril} and resets to bare.</li>
 * </ul>
 */
public class CanopyWhisperTendrilBlock extends GrowingPlantHeadBlock {

    public static final MapCodec<CanopyWhisperTendrilBlock> CODEC = simpleCodec(CanopyWhisperTendrilBlock::new);
    public static final BooleanProperty BERRIES = BlockStateProperties.BERRIES;
    protected static final VoxelShape SHAPE = Block.box(2.0D, 2.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final float MIXED_PEARL_CHANCE = 0.35F;

    private static final DustParticleOptions CYAN_PEARL_MOTE =
            new DustParticleOptions(0x64EEEC, 0.54F);

    public CanopyWhisperTendrilBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false, 0.10D);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(AGE, 0)
                .setValue(BERRIES, false));
    }

    @Override
    protected MapCodec<? extends GrowingPlantHeadBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BERRIES);
    }

    @Override
    protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
        return 1;
    }

    @Override
    protected boolean canGrowInto(BlockState state) {
        return state.isAir();
    }

    @Override
    protected Block getBodyBlock() {
        return BuiltInRegistries.BLOCK.getValue(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "canopy_whisper_tendril_plant"));
    }

    @Override
    protected BlockState updateBodyAfterConvertedFromHead(BlockState headState, BlockState bodyState) {
        return bodyState.setValue(BERRIES, headState.getValue(BERRIES));
    }

    @Override
    protected BlockState getGrowIntoState(BlockState state, RandomSource random) {
        return super.getGrowIntoState(state, random)
                .setValue(BERRIES, random.nextFloat() < MIXED_PEARL_CHANCE);
    }

    @Override
    protected boolean canAttachTo(BlockState state) {
        return !state.isAir();
    }

    public static boolean canHangBeneath(BlockState aboveState, LevelReader level, BlockPos abovePos) {
        if (aboveState == null || aboveState.isAir()) {
            return false;
        }
        if (aboveState.getBlock() instanceof LeavesBlock
                || ddraig.net.entropica.block.trees.EchoFruitingLeavesHelper.isImplementedEntropicaHostLeaves(aboveState)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(aboveState.getBlock()).getPath();
        if (path.endsWith("_leaves")
                || path.endsWith("_cap_block")
                || path.endsWith("_gill_block")
                || path.endsWith("_moss_block")
                || "whispering_moss".equals(path)
                || "vitae_moss".equals(path)
                || "deep_moss".equals(path)
                || "abyssal_chasm_moss".equals(path)
                || "crimson_ridge_moss".equals(path)) {
            return true;
        }
        try {
            if (aboveState.is(BlockTags.LEAVES) || aboveState.is(BlockTags.LOGS)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return aboveState.isFaceSturdy(level, abovePos, Direction.DOWN);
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
        if (state.getValue(BERRIES) && random.nextInt(10) == 0) {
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
        return !state.getValue(BERRIES) || super.isValidBonemealTarget(level, pos, state);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (!state.getValue(BERRIES)) {
            level.setBlock(pos, state.setValue(BERRIES, true), 2);
        } else {
            super.performBonemeal(level, random, pos, state);
        }
    }
}
