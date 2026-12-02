package ddraig.net.entropica.block.biome18;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Cloud-Bank Cushion — solidified billowy mountain cloud layer of 2.18 Aura-Glazed Peak
 * infused with Aura, Glacial, and Air Materia.
 * Negates 100% of fall damage with zero bounce so climbers land cleanly, yields a soft 2px
 * cushion sink underfoot, and lets sneaking climbers sink gently down through cloud ledges.
 */
public class CloudBankBlock extends HalfTransparentBlock {
    public static final MapCodec<CloudBankBlock> CODEC = simpleCodec(CloudBankBlock::new);
    protected static final VoxelShape CUSHION_COLLISION_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 14.0D, 16.0D);

    public CloudBankBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HalfTransparentBlock> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.resetFallDistance();
        if (fallDistance > 1.5D && level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, pos, SoundEvents.WOOL_FALL, SoundSource.BLOCKS, 0.85F, 1.15F);
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    entity.getX(), pos.getY() + 0.92D, entity.getZ(),
                    10, 0.30D, 0.08D, 0.30D, 0.025D);
        }
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext ecc
                && ecc.getEntity() != null
                && ecc.getEntity().isShiftKeyDown()) {
            return Shapes.empty();
        }
        return CUSHION_COLLISION_SHAPE;
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effectApplier, boolean isInside) {
        super.entityInside(state, level, pos, entity, effectApplier, isInside);
        entity.resetFallDistance();
        if (entity.isShiftKeyDown()) {
            Vec3 dm = entity.getDeltaMovement();
            if (dm.y < -0.14D) {
                entity.setDeltaMovement(dm.x * 0.85D, -0.14D, dm.z * 0.85D);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(14) == 0) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 0.92D + random.nextDouble() * 0.15D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            double vx = (random.nextDouble() - 0.5D) * 0.008D;
            double vz = (random.nextDouble() - 0.5D) * 0.008D;
            level.addParticle(ParticleTypes.CLOUD, x, y, z, vx, 0.01D, vz);
        }
    }
}
