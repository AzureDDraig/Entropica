package ddraig.net.entropica.block.biome21;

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
 * 6-way directional, waterloggable Void Quartz growth stage block (Small Bud -> Medium Bud ->
 * Large Bud -> Void Quartz Cluster) sprouting off Budding Void Quartz and basalt spires in
 * 3.21 Shaded Ridge.
 */
public class VoidQuartzClusterBlock extends AmethystClusterBlock {
    public static final EnumProperty<Direction> FACING = AmethystClusterBlock.FACING;
    public static final BooleanProperty WATERLOGGED = AmethystClusterBlock.WATERLOGGED;

    private final boolean fullCluster;

    public VoidQuartzClusterBlock(float height, float aabbOffset, boolean fullCluster, Properties properties) {
        super(height, aabbOffset, properties);
        this.fullCluster = fullCluster;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        int chance = this.fullCluster ? 5 : 10;
        if (random.nextInt(chance) == 0) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.50D;
            double y = pos.getY() + 0.25D + random.nextDouble() * 0.50D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.50D;
            if (this.fullCluster && random.nextInt(3) == 0 && ModParticles.SPECTRUM_SPARKLE.isBound()) {
                level.addParticle(ModParticles.SPECTRUM_SPARKLE.get(), x, y, z, 0.49F, 0.23F, 0.93F);
            } else if (random.nextInt(3) == 0) {
                level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.01D, 0.0D);
            } else {
                int color = random.nextBoolean() ? 0x8B5CF6 : 0x67E8F9;
                level.addParticle(new DustParticleOptions(color, 0.65F), x, y, z, 0.0D, 0.01D, 0.0D);
            }
        }
    }
}
