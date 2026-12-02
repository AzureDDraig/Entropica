package ddraig.net.entropica.block;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.client.particle.TimedTintableParticleOption;
import ddraig.net.entropica.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Static Spear-Grass — stiff, arc-charged alpine sedge native to Conductive Peaks &amp; Storm-Wind Pass.
 * Roots into mountain rock, fulgurite, solid snow, and soil; sneaking or insulated boots avoid the prickle.
 */
public class StaticSpearGrassBlock extends BushBlock {
    public static final MapCodec<StaticSpearGrassBlock> CODEC = simpleCodec(StaticSpearGrassBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 14.0D, 14.0D);

    public StaticSpearGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (EntropicaFloraGroundHelper.isSolidSnowBlock(state)
                || state.is(Blocks.STONE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.COPPER_ORE)
                || state.is(Blocks.DEEPSLATE_COPPER_ORE)
                || state.is(Blocks.RAW_COPPER_BLOCK)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("aegis_plated_stone".equals(path)
                || "quartz_rubble".equals(path)
                || "zephyr_ice".equals(path)
                || "wind_scoured_loess".equals(path)
                || "starlit_taiga_loam".equals(path)
                || "resinous_pine_duff".equals(path)
                || path.contains("fulgurite")
                || path.contains("conductive")) {
            return true;
        }
        try {
            return !EntropicaFloraGroundHelper.isIceOrSnowLayer(state) && state.is(BlockTags.DIRT);
        } catch (IllegalStateException ignored) {
            return false;
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effectApplier, boolean isInside) {
        super.entityInside(state, level, pos, entity, effectApplier, isInside);
        if (level.isClientSide() || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (entity.isSteppingCarefully()) {
            return;
        }
        ItemStack feet = living.getItemBySlot(EquipmentSlot.FEET);
        if (!feet.isEmpty()) {
            String bootPath = BuiltInRegistries.ITEM.getKey(feet.getItem()).getPath();
            if (bootPath.contains("leather") || bootPath.contains("faraday")
                    || bootPath.contains("insulated") || bootPath.contains("storm")
                    || bootPath.contains("cryo")) {
                living.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, false, true, true));
                return;
            }
        }
        boolean moving = entity.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D
                || Math.abs(entity.getDeltaMovement().y) > 0.02D;
        if (moving && living.hurtTime == 0) {
            living.hurt(level.damageSources().lightningBolt(), 1.0F);
            living.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 1, false, true, true));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
            double y = pos.getY() + 0.2 + random.nextDouble() * 0.6;
            double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
            level.addParticle(new TimedTintableParticleOption(
                    ModParticles.TINTABLE_ARC.get(), 0.22f, 0.74f, 0.97f, 12, 1.0f,
                    (float) (random.nextDouble() * 6.28), 0.2f,
                    TimedTintableParticleOption.MODE_JITTER, 0.04f, 0f, 0f),
                    x, y, z, 0.0, 0.0, 0.0);
        }
    }
}
