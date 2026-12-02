package ddraig.net.entropica.block.biome2;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.block.biome22.GeyserSinterBlock;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.util.EntityHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mist-Veil Fern — silver-fronded geothermal fern with a warm peach heart,
 * thriving amid the steam-shrouded gravel islets of the Auroral Skerries
 * and the warm terraced meadows of 3.22 Vaporous Alpine.
 * Crouching inside its fronds grants brief mist stealth (-50% monster visibility).
 */
public class MistVeilFernBlock extends VegetationBlock {
    public static final MapCodec<MistVeilFernBlock> CODEC = simpleCodec(MistVeilFernBlock::new);
    protected static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 13.0D, 14.0D);
    public static final String TAG_MIST_FERN_STEALTH_UNTIL = "entropica_mist_veil_fern_stealth_until";

    public MistVeilFernBlock(Properties properties) {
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
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (ddraig.net.entropica.block.EntropicaFloraGroundHelper.isIceOrSnowLayer(state)) {
            return false;
        }
        return state.is(BlockTags.DIRT)
                || ddraig.net.entropica.block.EntropicaFloraGroundHelper.isSolidSnowBlock(state)
                || state.is(Blocks.GRAVEL)
                || (ModBlocks.COARSE_GRAVEL.isBound() && state.is(ModBlocks.COARSE_GRAVEL.get()))
                || (ModBlocks.STEAMING_SPRING_STONE.isBound() && state.is(ModBlocks.STEAMING_SPRING_STONE.get()))
                || (ModBlocks.VITAE_SPRING_STONE.isBound() && state.is(ModBlocks.VITAE_SPRING_STONE.get()))
                || GeyserSinterBlock.isSinterBlock(state)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.TUFF)
                || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.STONE)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.POLISHED_BASALT);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        super.entityInside(state, level, pos, entity, effectApplier, isPrecise);
        if (entity instanceof LivingEntity living && living.isShiftKeyDown()) {
            long until = level.getGameTime() + 25L;
            var data = EntityHelper.getPersistentData(living);
            if (data.getLong(TAG_MIST_FERN_STEALTH_UNTIL).orElse(0L) < until) {
                data.putLong(TAG_MIST_FERN_STEALTH_UNTIL, until);
            }
        }
    }

    public static boolean hasMistFernCrouchStealth(LivingEntity entity) {
        if (entity == null || entity.level() == null) {
            return false;
        }
        long now = entity.level().getGameTime();
        if (EntityHelper.getPersistentData(entity).getLong(TAG_MIST_FERN_STEALTH_UNTIL).orElse(0L) > now) {
            return true;
        }
        if (entity.isShiftKeyDown()) {
            BlockState atFeet = entity.level().getBlockState(entity.blockPosition());
            return (ModBlocks.MIST_VEIL_FERN.isBound() && atFeet.is(ModBlocks.MIST_VEIL_FERN.get()))
                    || atFeet.getBlock() instanceof MistVeilFernBlock;
        }
        return false;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(7) == 0) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.5D;
            double y = pos.getY() + 0.3D + random.nextDouble() * 0.45D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.5D;
            if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.01D, 0.0D);
            } else {
                level.addParticle(ParticleTypes.CLOUD, x, y, z,
                        (random.nextDouble() - 0.5D) * 0.01D, 0.015D, (random.nextDouble() - 0.5D) * 0.01D);
            }
        }
    }
}
