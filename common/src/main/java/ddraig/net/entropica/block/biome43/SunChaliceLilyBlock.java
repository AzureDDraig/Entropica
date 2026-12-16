package ddraig.net.entropica.block.biome43;

import ddraig.net.entropica.block.EntropicaFlowerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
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
 * Sun-Chalice Lily ({@code entropica:sun_chalice_lily}) — true 3D multi-plane
 * cream-and-gold chalice lily of {@code 4.43 Radiant Fields} ({@code Light 6},
 * Flower-Pot compatible).
 * <ul>
 *   <li>Uses Entropica's 3D multi-plane floral architecture matching {@code Vitae Orchid}.</li>
 *   <li>Drops itself cleanly; crafts {@code Yellow Dye} and brews {@code Solar Pollen-Draught Ampoule}.</li>
 * </ul>
 */
public class SunChaliceLilyBlock extends EntropicaFlowerBlock implements BonemealableBlock {

    protected static final VoxelShape SHAPE = Block.box(2.5D, 0.0D, 2.5D, 13.5D, 15.0D, 13.5D);
    private static final DustParticleOptions CHALICE_GLOW_DUST = new DustParticleOptions(0xFFF3A8, 0.50F);

    public SunChaliceLilyBlock(Properties properties) {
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
        if ("gilded_vitae_turf".equals(path)
                || "gilded_spring_turf".equals(path)
                || "overgrown_aureate_calcite".equals(path)
                || path.startsWith("overgrown_")
                || "vitae_moss".equals(path)
                || "aureate_calcite".equals(path)
                || "vitae_spring_stone".equals(path)
                || "overgrown_stone".equals(path)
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
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(12) == 0) {
            level.addParticle(
                    CHALICE_GLOW_DUST,
                    pos.getX() + 0.35D + random.nextDouble() * 0.3D,
                    pos.getY() + 0.62D + random.nextDouble() * 0.18D,
                    pos.getZ() + 0.35D + random.nextDouble() * 0.3D,
                    0.0D, 0.01D, 0.0D
            );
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
        for (int i = 0; i < 6; i++) {
            BlockPos target = pos.offset(
                    random.nextInt(5) - 2,
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 2
            );
            if (level.getBlockState(target).isAir() && state.canSurvive(level, target)) {
                level.setBlock(target, this.defaultBlockState(), 3);
                break;
            }
        }
    }
}
