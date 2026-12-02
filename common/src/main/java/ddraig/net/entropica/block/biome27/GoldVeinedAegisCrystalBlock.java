package ddraig.net.entropica.block.biome27;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Gold-Veined Aegis Crystal ({@code entropica:gold_veined_aegis_crystal}) — radiant Vitaic gold
 * &amp; Aegis crystal matrix jutting out of sheer crag ledges in 3.27 Luminous Crags
 * ({@code Light 11}, {@code SoundType.AMETHYST}, chimes on projectile impact).
 */
public class GoldVeinedAegisCrystalBlock extends AmethystBlock {
    public static final MapCodec<GoldVeinedAegisCrystalBlock> CODEC = simpleCodec(GoldVeinedAegisCrystalBlock::new);

    public GoldVeinedAegisCrystalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends AmethystBlock> codec() {
        return CODEC;
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        super.onProjectileHit(level, state, hit, projectile);
        if (!level.isClientSide()) {
            BlockPos pos = hit.getBlockPos();
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS,
                    1.0F, 0.90F + level.random.nextFloat() * 0.45F);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(10) == 0) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 0.15D + random.nextDouble() * 0.85D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            if (random.nextInt(3) == 0 && ModParticles.SPECTRUM_SPARKLE.isBound()) {
                level.addParticle(ModParticles.SPECTRUM_SPARKLE.get(), x, y, z, 0.98F, 0.82F, 0.30F);
            } else if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.012D, 0.0D);
            } else {
                int color = random.nextBoolean() ? 0xFACC48 : 0x60A5FA;
                level.addParticle(new DustParticleOptions(color, 0.60F), x, y, z, 0.0D, 0.012D, 0.0D);
            }
        }
    }
}
