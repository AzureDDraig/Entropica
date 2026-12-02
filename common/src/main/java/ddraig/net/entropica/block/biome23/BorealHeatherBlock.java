package ddraig.net.entropica.block.biome23;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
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
 * Boreal Blight-Heather (entropica:boreal_heather) — dusky heather-mauve & chartreuse
 * spore-bell moorland shrub of 3.23 Boreal Heath (Light 3, pottable, BonemealableBlock).
 * Survives on dirt, grass, Mud, Rotten Peat, Necrotic Soil, and Barrow Moss; spreads with
 * Bone Meal, brews Potions of Mire-Ward, tempts & feeds Boreal Mire-Badgers, and crafts 1x Magenta Dye.
 */
public class BorealHeatherBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<BorealHeatherBlock> CODEC = simpleCodec(BorealHeatherBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    public BorealHeatherBlock(Properties properties) {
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
                || floor.is(Blocks.MYCELIUM)
                || floor.is(Blocks.MOSS_BLOCK)
                || floor.is(Blocks.MUD)
                || floor.is(Blocks.MUDDY_MANGROVE_ROOTS)
                || floor.is(Blocks.CLAY)
                || RottenPeatBlock.isRottenPeat(floor)
                || (ModBlocks.NECROTIC_SOIL.isBound() && floor.is(ModBlocks.NECROTIC_SOIL.get()))
                || (ModBlocks.BARROW_MOSS.isBound() && floor.is(ModBlocks.BARROW_MOSS.get()))) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(floor.getBlock()).getPath();
        if ("rotten_peat".equals(path) || "necrotic_soil".equals(path) || "barrow_moss".equals(path)) {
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
        if (random.nextInt(9) == 0) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
            double y = pos.getY() + 0.30D + random.nextDouble() * 0.45D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
            int color = random.nextInt(3) == 0 ? 0xBEF264 : 0xC490BF;
            level.addParticle(new DustParticleOptions(color, 0.50F), x, y, z, 0.0D, 0.008D, 0.0D);
        }
    }
}
