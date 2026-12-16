package ddraig.net.entropica.block.biome42;

import ddraig.net.entropica.block.EntropicaFlowerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Phase-Snap Bellflower ({@code entropica:phase_snap_bellflower}) — Light-3D indigo-violet &amp;
 * emerald nodding prairie bellflower of {@code 4.42 Void-Touched Grasslands} ({@code Light 5},
 * Flower-Pot compatible).
 * <ul>
 *   <li>Playfully phase-blinks {@code 1–2} blocks away onto nearby turf with a soft portal pop
 *       if sprinted through!</li>
 *   <li>Drops itself cleanly when mined or sheared; crafts Purple Dye and brews {@code Void-Verge Draught}.</li>
 * </ul>
 */
public class PhaseSnapBellflowerBlock extends EntropicaFlowerBlock implements BonemealableBlock {

    protected static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.5D, 13.0D);

    public PhaseSnapBellflowerBlock(Properties properties) {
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
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if ("null_clover_turf".equals(path)
                || "void_stone".equals(path)
                || "pocket_glade_moss_pad".equals(path)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MUD)) {
            return true;
        }
        try {
            if (state.is(BlockTags.DIRT)) {
                return true;
            }
        } catch (IllegalStateException ignored) {
        }
        return super.mayPlaceOn(state, level, pos);
    }

    @Override
    protected void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity,
            InsideBlockEffectApplier effectApplier,
            boolean isInside
    ) {
        super.entityInside(state, level, pos, entity, effectApplier, isInside);
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity) || !entity.isSprinting()) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        for (int attempt = 0; attempt < 10; attempt++) {
            int dx = random.nextInt(5) - 2;
            int dz = random.nextInt(5) - 2;
            if (dx == 0 && dz == 0) {
                continue;
            }
            for (int dy = 1; dy >= -1; dy--) {
                BlockPos dest = pos.offset(dx, dy, dz);
                if (serverLevel.getBlockState(dest).isAir() && state.canSurvive(serverLevel, dest)) {
                    serverLevel.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    serverLevel.setBlock(dest, state, 3);
                    serverLevel.sendParticles(ParticleTypes.PORTAL,
                            pos.getX() + 0.5D, pos.getY() + 0.35D, pos.getZ() + 0.5D,
                            8, 0.2D, 0.2D, 0.2D, 0.08D);
                    serverLevel.sendParticles(ParticleTypes.PORTAL,
                            dest.getX() + 0.5D, dest.getY() + 0.35D, dest.getZ() + 0.5D,
                            8, 0.2D, 0.2D, 0.2D, 0.08D);
                    serverLevel.playSound(null, dest, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.BLOCKS, 0.35F, 1.55F);
                    return;
                }
            }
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
        popResource(level, pos, new ItemStack(this));
    }
}
