package ddraig.net.entropica.block.biome27;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Kintsugi Sapphire Ore ({@code entropica:kintsugi_sapphire_ore}) — natural mountaintop gem seam
 * infused with liquid gold &amp; deep cobalt Aegis sapphire exclusively at high altitude in
 * 3.27 Luminous Crags ({@code Light 4}, drops {@code 3-7} XP when mined without Silk Touch).
 */
public class KintsugiSapphireOreBlock extends DropExperienceBlock {

    public KintsugiSapphireOreBlock(Properties properties) {
        super(UniformInt.of(3, 7), properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(16) == 0) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            int color = random.nextBoolean() ? 0xFACC48 : 0x2563EB;
            level.addParticle(new DustParticleOptions(color, 0.52F), x, y, z, 0.0D, 0.008D, 0.0D);
        }
    }
}
