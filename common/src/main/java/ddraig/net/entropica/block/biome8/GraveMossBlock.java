package ddraig.net.entropica.block.biome8;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Grave-Moss — thin 2px Barrow Materia moss pad draping ancient barrow stones and necrotic soil.
 * Muffles footsteps/vibrations and cuts mob detection range by 50%, but drains hunger if a
 * player stands still on it for over 5 seconds without Barrow-Slate Greaves.
 */
public class GraveMossBlock extends Block {
    public static final MapCodec<GraveMossBlock> CODEC = simpleCodec(GraveMossBlock::new);
    protected static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);

    public GraveMossBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        if (belowState.isAir()
                || !belowState.getFluidState().isEmpty()
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isIceOrSnowLayer(belowState)
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isLeavesBlock(belowState)) {
            return false;
        }
        if (belowState.isFaceSturdy(level, belowPos, Direction.UP)
                || belowState.is(Blocks.SNOW_BLOCK)
                || (ModBlocks.NECROTIC_SOIL.isBound() && belowState.is(ModBlocks.NECROTIC_SOIL.get()))) {
            return true;
        }
        try {
            return belowState.is(BlockTags.DIRT);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    public static boolean isStandingOnGraveMoss(Level level, LivingEntity entity) {
        if (level == null || entity == null || !ModBlocks.GRAVE_MOSS.isBound()) {
            return false;
        }
        Block moss = ModBlocks.GRAVE_MOSS.get();
        BlockPos feetPos = entity.blockPosition();
        if (level.getBlockState(feetPos).is(moss) || level.getBlockState(feetPos.above()).is(moss)) {
            return true;
        }
        BlockPos onPos = entity.getOnPos();
        return level.getBlockState(onPos).is(moss) || level.getBlockState(onPos.above()).is(moss);
    }
}
