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
 * Blighted Bark Mulch ({@code entropica:blighted_bark_mulch}) — Row 2 Option A
 * spore-specked orchard bark mulch crafted ({@code 2x2}) from and dropping
 * {@code entropica:blighted_bark_flakes}. Cushions falls gently ({@code 0.65x})
 * around gnarled {@code Blight-Thorn} root rings in {@code 4.40 Blighted Orchard}.
 */
public class BlightedBarkMulchBlock extends Block {
    public static final MapCodec<BlightedBarkMulchBlock> CODEC = simpleCodec(BlightedBarkMulchBlock::new);

    public BlightedBarkMulchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.65F, level.damageSources().fall());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(42) != 0) {
            return;
        }
        if (!level.getBlockState(pos.above()).isAir()) {
            return;
        }
        double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
        double y = pos.getY() + 1.03D;
        double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
        int color = random.nextInt(4) == 0 ? 0xBA4CA6 : 0x74885A;
        level.addParticle(new DustParticleOptions(color, 0.55F), x, y, z, 0.0D, 0.01D, 0.0D);
    }
}
