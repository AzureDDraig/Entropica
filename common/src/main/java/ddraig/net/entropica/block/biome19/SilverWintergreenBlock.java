package ddraig.net.entropica.block.biome19;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Hoarfrost Wintergreen (entropica:silver_wintergreen) — glossy silver-rimmed boreal herb
 * of 3.19 Silver-Pine Taiga. Thrives on moss, coarse dirt, podzol, and snow; right-clicking
 * harvests 1–2x Silver Needles and clears chill & Slowness cleanly with zero thorn damage,
 * regrowing peacefully over time or with Bone Meal.
 */
public class SilverWintergreenBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<SilverWintergreenBlock> CODEC = simpleCodec(SilverWintergreenBlock::new);
    public static final BooleanProperty BERRIED = BooleanProperty.create("berried");
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);

    public SilverWintergreenBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BERRIED, true));
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BERRIED);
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
        if ((ModBlocks.BLUE_FROZEN_MOSS.isBound() && floor.is(ModBlocks.BLUE_FROZEN_MOSS.get()))
                || (ModBlocks.COARSE_GRAVEL.isBound() && floor.is(ModBlocks.COARSE_GRAVEL.get()))
                || floor.is(Blocks.MOSS_BLOCK)
                || floor.is(Blocks.SNOW_BLOCK)
                || floor.is(Blocks.COARSE_DIRT)
                || floor.is(Blocks.PODZOL)
                || floor.is(Blocks.GRASS_BLOCK)
                || floor.is(Blocks.DIRT)
                || floor.is(Blocks.TUFF)
                || floor.is(Blocks.GRAVEL)) {
            return true;
        }
        try {
            return floor.is(BlockTags.DIRT) || floor.is(BlockTags.SNOW);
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
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(BERRIED) && random.nextInt(5) == 0) {
            level.setBlock(pos, state.setValue(BERRIED, true), 2);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (state.getValue(BERRIED) && ModItems.SILVER_NEEDLES.isBound()) {
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                int count = 1 + serverLevel.random.nextInt(2);
                Block.popResource(serverLevel, pos, new ItemStack(ModItems.SILVER_NEEDLES.get(), count));
                serverLevel.setBlock(pos, state.setValue(BERRIED, false), 2);
                if (player.getTicksFrozen() > 0) {
                    player.setTicksFrozen(0);
                }
                if (player.hasEffect(MobEffects.SLOWNESS)) {
                    player.removeEffect(MobEffects.SLOWNESS);
                }
                serverLevel.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES,
                        SoundSource.BLOCKS, 0.9F, 1.15F);
                serverLevel.sendParticles(new DustParticleOptions(0x9BE2D4, 0.8F),
                        pos.getX() + 0.5D, pos.getY() + 0.45D, pos.getZ() + 0.5D,
                        6, 0.22D, 0.2D, 0.22D, 0.02D);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effectApplier, boolean isInside) {
        super.entityInside(state, level, pos, entity, effectApplier, isInside);
        if (!level.isClientSide() && entity instanceof Player player && player.getTicksFrozen() > 0) {
            player.setTicksFrozen(Math.max(0, player.getTicksFrozen() - 2));
        }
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
        if (!state.getValue(BERRIED)) {
            level.setBlock(pos, state.setValue(BERRIED, true), 2);
            return;
        }
        for (int i = 0; i < 4; i++) {
            BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(2) - 1, random.nextInt(3) - 1);
            if (level.isEmptyBlock(target) && this.defaultBlockState().canSurvive(level, target)) {
                level.setBlock(target, this.defaultBlockState(), 2);
                break;
            }
        }
    }
}
