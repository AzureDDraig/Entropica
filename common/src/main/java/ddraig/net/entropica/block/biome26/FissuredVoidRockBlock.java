package ddraig.net.entropica.block.biome26;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fissured Void-Rock ({@code entropica:fissured_void_rock}) — striated obsidian & rift-schist
 * fault seam lining deep Void-Cracked Alpine fissures.
 * <ul>
 *   <li>Emits expanding horizontal purple void particle rings from exposed cracks.</li>
 *   <li>Drops {@code 1–3} Void Crystal Shards (Fortune-scaled) or itself with Silk Touch.</li>
 * </ul>
 */
public class FissuredVoidRockBlock extends Block {
    public FissuredVoidRockBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(3) != 0) {
            return;
        }

        boolean topAir = level.getBlockState(pos.above()).isAir();
        boolean sideAir = false;
        if (!topAir) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (level.getBlockState(pos.relative(dir)).isAir()) {
                    sideAir = true;
                    break;
                }
            }
        }
        if (!topAir && !sideAir) {
            return;
        }

        long time = level.getGameTime();
        double radius = 0.35D + (time % 20L) * 0.06D;
        double cx = pos.getX() + 0.5D;
        double cy = topAir ? pos.getY() + 1.04D : pos.getY() + 0.55D;
        double cz = pos.getZ() + 0.5D;
        double angleOffset = (time % 60L) * 0.1047D;

        for (int i = 0; i < 6; i++) {
            double theta = angleOffset + (Math.PI * 2.0D * i) / 6.0D;
            double cos = Math.cos(theta);
            double sin = Math.sin(theta);
            double px = cx + cos * radius;
            double pz = cz + sin * radius;
            if (i % 2 == 0) {
                level.addParticle(ParticleTypes.WITCH, px, cy, pz, cos * 0.015D, 0.025D, sin * 0.015D);
            } else {
                level.addParticle(ParticleTypes.PORTAL, px, cy, pz, cos * 0.02D, 0.035D, sin * 0.02D);
            }
        }
    }
}
