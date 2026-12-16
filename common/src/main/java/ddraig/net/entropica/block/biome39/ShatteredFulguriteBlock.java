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
 * Shattered Fulgurite ({@code entropica:shattered_fulgurite}) — fractured dark fulgurite glass
 * veined with glowing cyan static fissures ({@code Light 6}, comparator output {@code 6}).
 */
public class ShatteredFulguriteBlock extends Block {

    public static final MapCodec<ShatteredFulguriteBlock> CODEC = simpleCodec(ShatteredFulguriteBlock::new);

    public ShatteredFulguriteBlock(Properties properties) {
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
        return 6;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(18) == 0 && level.getBlockState(pos.above()).isAir()) {
            level.addParticle(
                    ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.2D + random.nextDouble() * 0.6D,
                    pos.getY() + 1.04D,
                    pos.getZ() + 0.2D + random.nextDouble() * 0.6D,
                    0.0D, 0.015D, 0.0D
            );
        }
    }
}
