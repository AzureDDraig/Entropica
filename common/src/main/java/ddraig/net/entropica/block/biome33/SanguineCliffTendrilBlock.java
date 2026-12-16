package ddraig.net.entropica.block.biome33;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import ddraig.net.entropica.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Sanguine Cliff-Tendril ({@code entropica:sanguine_cliff_tendril}) — End-Tip block of the
 * 2-block Glow-Berry-style hanging Sanguine vine ({@code berries=false/true}, mixed growth).
 * <ul>
 *   <li>Pairs seamlessly at {@code y=0} with {@link SanguineCliffTendrilPlantBlock} ({@code y=15}).</li>
 *   <li>Natural downward growth rolls {@code ~30%} dew-lit ({@code berries=true}, {@code Light 6})
 *       and {@code ~70%} bare ({@code berries=false}) for mixed-growth chains.</li>
 *   <li>Right-clicking a dew-lit segment harvests {@code 1x entropica:sanguine_nectar} and resets to bare.</li>
 * </ul>
 */
public class SanguineCliffTendrilBlock extends GrowingPlantHeadBlock {

    public static final MapCodec<SanguineCliffTendrilBlock> CODEC = simpleCodec(SanguineCliffTendrilBlock::new);
    public static final BooleanProperty BERRIES = BlockStateProperties.BERRIES;
    protected static final VoxelShape SHAPE = Block.box(2.0D, 2.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final float MIXED_DEW_CHANCE = 0.30F;

    public SanguineCliffTendrilBlock(Properties properties) {
        super(properties, Direction.DOWN, SHAPE, false, 0.10D);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(BERRIES, false));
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
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ddraig.net.entropica.Entropica.MODID, "sanguine_cliff_tendril_plant"));
    }

    @Override
    protected BlockState updateBodyAfterConvertedFromHead(BlockState headState, BlockState bodyState) {
        return bodyState.setValue(BERRIES, headState.getValue(BERRIES));
    }

    @Override
    protected BlockState getGrowIntoState(BlockState state, RandomSource random) {
        return super.getGrowIntoState(state, random)
                .setValue(BERRIES, random.nextFloat() < MIXED_DEW_CHANCE);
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
        return aboveState.isFaceSturdy(level, abovePos, Direction.DOWN)
                || ddraig.net.entropica.block.trees.EchoFruitingLeavesHelper.isImplementedEntropicaHostLeaves(aboveState);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(BERRIES)) {
            if (!level.isClientSide() && ModItems.SANGUINE_NECTAR.isBound()) {
                popResource(level, pos, new ItemStack(ModItems.SANGUINE_NECTAR.get()));
                level.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 1.0F);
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
            super.performBonemeal(level, random, pos, state);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getValue(BERRIES) && random.nextInt(5) == 0 && ModParticles.SPECTRUM_SPARKLE.isBound()) {
            double x = pos.getX() + 0.30D + random.nextDouble() * 0.40D;
            double y = pos.getY() + 0.20D + random.nextDouble() * 0.50D;
            double z = pos.getZ() + 0.30D + random.nextDouble() * 0.40D;
            level.addParticle(ModParticles.SPECTRUM_SPARKLE.get(), x, y, z, 0.92F, 0.18F, 0.25F);
        }
    }
}
