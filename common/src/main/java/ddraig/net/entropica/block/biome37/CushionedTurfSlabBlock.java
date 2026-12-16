package ddraig.net.entropica.block.biome37;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cushioned Moss &amp; Overgrown-Stone Slab ({@code entropica:vitae_moss_slab},
 * {@code entropica:overgrown_stone_slab}, {@code entropica:lagoon_overgrown_stone_slab},
 * {@code entropica:overgrown_aureate_calcite_slab}, {@code entropica:overgrown_calcite_slab},
 * {@code entropica:overgrown_diorite_slab}, {@code entropica:overgrown_granite_slab},
 * and bioluminescent {@code entropica:overgrown_deepslate_slab}).
 * <ul>
 *   <li>Preserves the {@code 20%} soft moss/turf fall-damage reduction ({@code 0.80F} multiplier).</li>
 *   <li>Block models map {@code uv: [0, 0, 16, 8]} (top half of the side texture) on both
 *       bottom and top slabs so the overhanging turf fringe always crowns the slab rim.</li>
 *   <li>Bioluminescent {@code Light 6} slabs ({@code overgrown_deepslate_slab}) emit faint seafoam-aqua spore motes.</li>
 * </ul>
 */
public class CushionedTurfSlabBlock extends SlabBlock {

    public static final MapCodec<CushionedTurfSlabBlock> CODEC = simpleCodec(CushionedTurfSlabBlock::new);

    private static final DustParticleOptions BIOLUM_SLAB_MOTE =
            new DustParticleOptions(0x76F2C2, 0.45F);

    public CushionedTurfSlabBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends SlabBlock> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.80F, level.damageSources().fall());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (state.getLightEmission() >= 6 && random.nextInt(18) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 0.58D + random.nextDouble() * 0.50D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(BIOLUM_SLAB_MOTE, x, y, z, 0.0D, 0.006D, 0.0D);
        }
    }
}
