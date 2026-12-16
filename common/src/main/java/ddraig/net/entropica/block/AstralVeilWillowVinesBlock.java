package ddraig.net.entropica.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Astral-Veil Willow Vines ({@code entropica:astral_veil_willow_vines}) — cascading starlit
 * weeping willow curtain with a fitted hanging-vine hitbox.
 */
public class AstralVeilWillowVinesBlock extends Block {
    public static final MapCodec<AstralVeilWillowVinesBlock> CODEC = simpleCodec(AstralVeilWillowVinesBlock::new);
    protected static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);

    public AstralVeilWillowVinesBlock(Properties properties) {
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
        BlockPos above = pos.above();
        BlockState up = level.getBlockState(above);
        if (up.isAir()) {
            return false;
        }
        if (up.is(this) || up.getBlock() instanceof LeavesBlock) {
            return true;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(up.getBlock());
        if (key != null) {
            String path = key.getPath();
            if (path.contains("leaves") || path.contains("log") || path.contains("wood")) {
                return true;
            }
        }
        if (up.isFaceSturdy(level, above, Direction.DOWN) || up.isCollisionShapeFullBlock(level, above)) {
            return true;
        }
        try {
            return up.is(BlockTags.LEAVES) || up.is(BlockTags.LOGS);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess,
                                     BlockPos pos, Direction direction, BlockPos neighborPos,
                                     BlockState neighborState, RandomSource random) {
        if (direction == Direction.UP && !state.canSurvive(level, pos)) {
            tickAccess.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }
}
