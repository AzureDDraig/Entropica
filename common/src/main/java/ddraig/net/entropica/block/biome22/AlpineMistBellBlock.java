package ddraig.net.entropica.block.biome22;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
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
 * Alpine Mist-Bell (entropica:alpine_mist_bell) — dew-beaded peach-rose & mist-silver
 * thermal meadow blossom of 3.22 Vaporous Alpine (Light 4, pottable, BonemealableBlock).
 * Thrives on dirt, grass, moss, Geyser Sinter, Calcite, Tuff, and Steaming Spring Stone;
 * tempts & breeds Vapor-Mist Wolves and crafts 1x Pink Dye.
 */
public class AlpineMistBellBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<AlpineMistBellBlock> CODEC = simpleCodec(AlpineMistBellBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    public AlpineMistBellBlock(Properties properties) {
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
        if (floor.is(Blocks.DIRT)
                || floor.is(Blocks.GRASS_BLOCK)
                || floor.is(Blocks.COARSE_DIRT)
                || floor.is(Blocks.PODZOL)
                || floor.is(Blocks.ROOTED_DIRT)
                || floor.is(Blocks.MOSS_BLOCK)
                || floor.is(Blocks.CALCITE)
                || floor.is(Blocks.TUFF)
                || floor.is(Blocks.BASALT)
                || floor.is(Blocks.SMOOTH_BASALT)
                || floor.is(Blocks.STONE)
                || GeyserSinterBlock.isSinterBlock(floor)
                || (ModBlocks.STEAMING_SPRING_STONE.isBound() && floor.is(ModBlocks.STEAMING_SPRING_STONE.get()))
                || (ModBlocks.BLUE_FROZEN_MOSS.isBound() && floor.is(ModBlocks.BLUE_FROZEN_MOSS.get()))
                || (ModBlocks.COARSE_GRAVEL.isBound() && floor.is(ModBlocks.COARSE_GRAVEL.get()))) {
            return true;
        }
        try {
            return floor.is(BlockTags.DIRT);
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
        if (random.nextInt(8) == 0) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
            double y = pos.getY() + 0.32D + random.nextDouble() * 0.45D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.CLOUD, x, y, z, 0.0D, 0.012D, 0.0D);
            } else {
                int color = random.nextInt(3) == 0 ? 0x99F6E4 : 0xFFC2AE;
                level.addParticle(new DustParticleOptions(color, 0.52F), x, y, z, 0.0D, 0.008D, 0.0D);
            }
        }
    }
}
