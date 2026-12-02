package ddraig.net.entropica.block.biome21;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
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
 * Penumbra Bellwort (entropica:penumbra_bellwort) — nodding velvet-indigo & silver-corona
 * twin bell cliff flora of 3.21 Shaded Ridge (Light 3, pottable).
 * Clings to basalt, basalt columns, chiseled eclipse basalt, deepslate, tuff, stone, dirt, moss,
 * Blue Frozen Moss, and Void Quartz Blocks; spreads nearby with Bone Meal and crafts 2x Purple Dye.
 */
public class PenumbraBellwortBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<PenumbraBellwortBlock> CODEC = simpleCodec(PenumbraBellwortBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    public PenumbraBellwortBlock(Properties properties) {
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
        if (floor.is(Blocks.BASALT)
                || floor.is(Blocks.SMOOTH_BASALT)
                || floor.is(Blocks.POLISHED_BASALT)
                || (ModBlocks.BASALT_COLUMN.isBound() && floor.is(ModBlocks.BASALT_COLUMN.get()))
                || (ModBlocks.CHISELED_ECLIPSE_BASALT.isBound() && floor.is(ModBlocks.CHISELED_ECLIPSE_BASALT.get()))
                || (ModBlocks.RUNED_BASALT_PILLAR.isBound() && floor.is(ModBlocks.RUNED_BASALT_PILLAR.get()))
                || (ModBlocks.BLUE_FROZEN_MOSS.isBound() && floor.is(ModBlocks.BLUE_FROZEN_MOSS.get()))
                || (ModBlocks.VOID_QUARTZ_BLOCK.isBound() && floor.is(ModBlocks.VOID_QUARTZ_BLOCK.get()))
                || (ModBlocks.BUDDING_VOID_QUARTZ.isBound() && floor.is(ModBlocks.BUDDING_VOID_QUARTZ.get()))
                || (ModBlocks.AEGIS_QUARTZ_BLOCK.isBound() && floor.is(ModBlocks.AEGIS_QUARTZ_BLOCK.get()))
                || floor.is(Blocks.DEEPSLATE)
                || floor.is(Blocks.COBBLED_DEEPSLATE)
                || floor.is(Blocks.POLISHED_DEEPSLATE)
                || floor.is(Blocks.TUFF)
                || floor.is(Blocks.BLACKSTONE)
                || floor.is(Blocks.STONE)
                || floor.is(Blocks.COBBLESTONE)
                || floor.is(Blocks.ANDESITE)
                || floor.is(Blocks.MOSS_BLOCK)
                || floor.is(Blocks.DIRT)
                || floor.is(Blocks.COARSE_DIRT)
                || floor.is(Blocks.GRASS_BLOCK)
                || floor.is(Blocks.PODZOL)) {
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
        boolean spread = false;
        for (int i = 0; i < 6; i++) {
            BlockPos target = pos.offset(
                    random.nextInt(5) - 2,
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 2
            );
            if (!target.equals(pos) && level.isEmptyBlock(target) && this.defaultBlockState().canSurvive(level, target)) {
                level.setBlock(target, this.defaultBlockState(), 2);
                spread = true;
                break;
            }
        }
        if (!spread) {
            popResource(level, pos, new ItemStack(this.asItem()));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(9) == 0) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
            double y = pos.getY() + 0.35D + random.nextDouble() * 0.45D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
            int color = random.nextInt(3) == 0 ? 0xA5F3FC : 0xA78BFA;
            level.addParticle(new DustParticleOptions(color, 0.55F), x, y, z, 0.0D, 0.008D, 0.0D);
        }
    }
}
