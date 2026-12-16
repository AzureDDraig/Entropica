package ddraig.net.entropica.block.biome39;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fulgurite Gravel-Glass ({@code entropica:fulgurite_gravel_glass}) — skybolt-vitrified steppe
 * gravel and magnetite fused with glowing cyan silica seams ({@code Light 5}, comparator output {@code 4}).
 */
public class FulguriteGravelGlassBlock extends Block {

    public static final MapCodec<FulguriteGravelGlassBlock> CODEC = simpleCodec(FulguriteGravelGlassBlock::new);

    public FulguriteGravelGlassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return 4;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(24) == 0 && level.getBlockState(pos.above()).isAir()) {
            level.addParticle(
                    ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.2D + random.nextDouble() * 0.6D,
                    pos.getY() + 1.04D,
                    pos.getZ() + 0.2D + random.nextDouble() * 0.6D,
                    0.0D, 0.012D, 0.0D
            );
        }
    }
}
