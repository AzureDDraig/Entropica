package ddraig.net.entropica.block.biome40;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Blight Fungal Cap Block ({@code entropica:blight_fungal_cap_block}) — Row 3 Option C
 * soft spore-crusted emerald-sage fungal cap block ({@code Light 4}), crafted ({@code 2x2})
 * from and dropping {@code entropica:blight_fungal_cap}.
 */
public class BlightFungalCapBlock extends Block {
    public static final MapCodec<BlightFungalCapBlock> CODEC = simpleCodec(BlightFungalCapBlock::new);

    public BlightFungalCapBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.45F, level.damageSources().fall());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(24) != 0) {
            return;
        }
        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() + 1.05D;
        double z = pos.getZ() + random.nextDouble();
        level.addParticle(new DustParticleOptions(0x52CC48, 0.65F), x, y, z, 0.004D, 0.012D, 0.004D);
    }
}
