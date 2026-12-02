package ddraig.net.entropica.block.biome27;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Block of Kintsugi Sapphire ({@code entropica:kintsugi_sapphire_block}) — solid gold-mended
 * cobalt sapphire storage &amp; beacon base block ({@code Light 11}, {@code SoundType.AMETHYST}).
 */
public class KintsugiSapphireBlock extends Block {
    public static final MapCodec<KintsugiSapphireBlock> CODEC = simpleCodec(KintsugiSapphireBlock::new);

    public KintsugiSapphireBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        super.onProjectileHit(level, state, hit, projectile);
        if (!level.isClientSide()) {
            BlockPos pos = hit.getBlockPos();
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS,
                    1.0F, 0.95F + level.random.nextFloat() * 0.35F);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(14) == 0 && level.isEmptyBlock(pos.above())) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.03D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            int color = random.nextBoolean() ? 0xF6C85C : 0x3B82F6;
            level.addParticle(new DustParticleOptions(color, 0.58F), x, y, z, 0.0D, 0.010D, 0.0D);
        }
    }
}
