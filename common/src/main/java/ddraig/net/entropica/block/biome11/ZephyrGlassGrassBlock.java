package ddraig.net.entropica.block.biome11;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.block.EntropicaFloraGroundHelper;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Zephyr Glass-Grass — wind-spun crystalline sedge of 2.11 Storm-Swept Icebergs.
 * Rooting into Zephyr Ice, solid snow blocks, or dirt (never thin snow layers or ordinary ice),
 * its springy glass blades gently cushion downward fall speed.
 */
public class ZephyrGlassGrassBlock extends BushBlock {
    public static final MapCodec<ZephyrGlassGrassBlock> CODEC = simpleCodec(ZephyrGlassGrassBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 14.0D, 14.0D);

    public ZephyrGlassGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.move(state.getOffset(pos));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null || state.isAir()) {
            return false;
        }
        if (EntropicaFloraGroundHelper.isSolidSnowBlock(state)
                || state.is(Blocks.STONE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.OBSIDIAN)
                || state.is(Blocks.CRYING_OBSIDIAN)) {
            return true;
        }
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("zephyr_ice".equals(path)
                || "void_stone".equals(path)
                || "fissured_void_rock".equals(path)
                || "aegis_plated_stone".equals(path)
                || "void_sand".equals(path)
                || "void_sand_turf".equals(path)) {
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
                                InsideBlockEffectApplier applier, boolean isInside) {
        super.entityInside(state, level, pos, entity, applier, isInside);
        if (entity instanceof LivingEntity living && living.getDeltaMovement().y < -0.22D) {
            Vec3 v = living.getDeltaMovement();
            living.setDeltaMovement(v.x, -0.22D, v.z);
            living.resetFallDistance();
        }
    }
}
