package ddraig.net.entropica.block;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.client.particle.TimedTintableParticleOption;
import ddraig.net.entropica.item.biome3.CryoInsulatedArmorItem;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RimebloomBlock extends FlowerBlock {
    protected static final VoxelShape SHAPE = Block.box(2.5D, 0.0D, 2.5D, 13.5D, 14.5D, 13.5D);

    public RimebloomBlock(Properties properties) {
        super(MobEffects.SLOWNESS, 4, properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.move(state.getOffset(pos));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.ICE)
                || state.is(Blocks.SNOW_BLOCK)
                || (ModBlocks.ROTTEN_ICE.isBound() && state.is(ModBlocks.ROTTEN_ICE.get()))
                || (ModBlocks.BLIGHTED_PACKED_ICE.isBound() && state.is(ModBlocks.BLIGHTED_PACKED_ICE.get()))
                || (ModBlocks.GLIMMER_ICE.isBound() && state.is(ModBlocks.GLIMMER_ICE.get()))
                || (ModBlocks.AEGIS_QUARTZ_BLOCK.isBound() && state.is(ModBlocks.AEGIS_QUARTZ_BLOCK.get()))
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.STONE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.TUFF)
                || (ModBlocks.AUREATE_CALCITE.isBound() && state.is(ModBlocks.AUREATE_CALCITE.get()))
                || (ModBlocks.AEGIS_PLATED_STONE.isBound() && state.is(ModBlocks.AEGIS_PLATED_STONE.get()))
                || (ModBlocks.VITAE_SPRING_STONE.isBound() && state.is(ModBlocks.VITAE_SPRING_STONE.get()));
    }
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effectApplier, boolean isInside) {
        super.entityInside(state, level, pos, entity, effectApplier, isInside);
        if (!level.isClientSide() && entity instanceof LivingEntity living && !CryoInsulatedArmorItem.hasFullCryoInsulation(living)) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 0, false, true, true));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
            double y = pos.getY() + 0.3 + random.nextDouble() * 0.4;
            double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
            level.addParticle(new TimedTintableParticleOption(ModParticles.TINTABLE_MIST.get(), 0.88f, 0.95f, 0.99f, 30, 1.2f, (float)(random.nextDouble()*6.28), 0.02f, TimedTintableParticleOption.MODE_NOISE, 0f, 0f, 0f), x, y, z, 0.0, 0.01, 0.0);
        }
    }
}
