package ddraig.net.entropica.block.biome19;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.block.EntropicaFloraGroundHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Silver Needle Carpet — pure dense woven metallic silver-green pine-needles layer
 * of 3.19 Silver-Pine Taiga. Cushions 35% of fall damage beneath tall Silver Pines,
 * grants a gentle +10% woodland stride boost, eases freeze buildup, and dampens footsteps.
 */
public class SilverNeedleCarpetBlock extends CarpetBlock {
    public static final MapCodec<SilverNeedleCarpetBlock> CODEC = simpleCodec(SilverNeedleCarpetBlock::new);

    public SilverNeedleCarpetBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CarpetBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState below = level.getBlockState(belowPos);
        if (below.isAir()
                || !below.getFluidState().isEmpty()
                || EntropicaFloraGroundHelper.isLeavesBlock(below)
                || EntropicaFloraGroundHelper.isIceOrSnowLayer(below)) {
            return false;
        }
        return below.isFaceSturdy(level, belowPos, Direction.UP)
                || EntropicaFloraGroundHelper.isSolidSnowBlock(below);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.65F, level.damageSources().fall());
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effectApplier, boolean isInside) {
        super.entityInside(state, level, pos, entity, effectApplier, isInside);
        if (entity instanceof LivingEntity living) {
            if (!level.isClientSide() && living.getTicksFrozen() > 0) {
                living.setTicksFrozen(Math.max(0, living.getTicksFrozen() - 2));
            }
            if (living.onGround() && !living.isShiftKeyDown()) {
                Vec3 dm = living.getDeltaMovement();
                double horizSq = dm.x * dm.x + dm.z * dm.z;
                if (horizSq > 0.0004D && horizSq < 0.09D) {
                    living.setDeltaMovement(dm.x * 1.06D, dm.y, dm.z * 1.06D);
                }
            }
        }
    }
}
