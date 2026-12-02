package ddraig.net.entropica.block.biome27;

import ddraig.net.entropica.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Gold-Veined Aegis Cluster ({@code entropica:gold_veined_aegis_cluster}) — 6-way directional,
 * waterloggable gold-and-sapphire Aegis crystal cluster sprouting from cliff ledges and geode
 * pockets across 3.27 Luminous Crags ({@code Light 11}, {@code cutout} render layer).
 */
public class GoldVeinedAegisClusterBlock extends AmethystClusterBlock {
    public static final EnumProperty<Direction> FACING = AmethystClusterBlock.FACING;
    public static final BooleanProperty WATERLOGGED = AmethystClusterBlock.WATERLOGGED;

    public GoldVeinedAegisClusterBlock(float height, float aabbOffset, Properties properties) {
        super(height, aabbOffset, properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(6) == 0) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
            double y = pos.getY() + 0.25D + random.nextDouble() * 0.50D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
            if (random.nextInt(3) == 0 && ModParticles.SPECTRUM_SPARKLE.isBound()) {
                level.addParticle(ModParticles.SPECTRUM_SPARKLE.get(), x, y, z, 0.98F, 0.84F, 0.34F);
            } else if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.012D, 0.0D);
            } else {
                int color = random.nextBoolean() ? 0xFDE047 : 0x3B82F6;
                level.addParticle(new DustParticleOptions(color, 0.62F), x, y, z, 0.0D, 0.012D, 0.0D);
            }
        }
    }
}
