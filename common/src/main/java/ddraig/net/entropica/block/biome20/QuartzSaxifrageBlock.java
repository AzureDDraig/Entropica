package ddraig.net.entropica.block.biome20;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Quartz Rock-Saxifrage (entropica:quartz_saxifrage) — crystalline quartz-spire alpine cushion flora
 * of 3.20 Cragged Scree (Light 3, pottable). Clings to bare gravel, Coarse Gravel, Quartz Rubble,
 * Loose Scree Slabs, Tuff, Andesite, and Stone, and spreads across dry scree ledges with Bone Meal.
 */
public class QuartzSaxifrageBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<QuartzSaxifrageBlock> CODEC = simpleCodec(QuartzSaxifrageBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    public QuartzSaxifrageBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState floor, BlockGetter level, BlockPos pos) {
        if (floor == null || floor.isAir()) {
            return false;
        }
        if ((ModBlocks.LOOSE_SCREE_SLAB.isBound() && floor.is(ModBlocks.LOOSE_SCREE_SLAB.get()))
                || (ModBlocks.QUARTZ_RUBBLE.isBound() && floor.is(ModBlocks.QUARTZ_RUBBLE.get()))
                || (ModBlocks.COARSE_GRAVEL.isBound() && floor.is(ModBlocks.COARSE_GRAVEL.get()))
                || (ModBlocks.AEGIS_QUARTZ_BLOCK.isBound() && floor.is(ModBlocks.AEGIS_QUARTZ_BLOCK.get()))
                || (ModBlocks.AEGIS_PLATED_STONE.isBound() && floor.is(ModBlocks.AEGIS_PLATED_STONE.get()))
                || (ModBlocks.GREY_SAND.isBound() && floor.is(ModBlocks.GREY_SAND.get()))
                || floor.is(Blocks.GRAVEL)
                || floor.is(Blocks.COARSE_DIRT)
                || floor.is(Blocks.STONE)
                || floor.is(Blocks.COBBLESTONE)
                || floor.is(Blocks.ANDESITE)
                || floor.is(Blocks.TUFF)
                || floor.is(Blocks.CALCITE)
                || floor.is(Blocks.QUARTZ_BLOCK)
                || floor.is(Blocks.SMOOTH_QUARTZ)) {
            return true;
        }
        try {
            return floor.is(BlockTags.DIRT) || floor.is(BlockTags.BASE_STONE_OVERWORLD);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return this.mayPlaceOn(level.getBlockState(below), level, below);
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
        for (int i = 0; i < 5; i++) {
            BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(2) - 1, random.nextInt(3) - 1);
            if (level.isEmptyBlock(target) && this.defaultBlockState().canSurvive(level, target)) {
                level.setBlock(target, this.defaultBlockState(), 2);
                break;
            }
        }
    }
}
