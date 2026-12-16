package ddraig.net.entropica.block.trees;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Translucent glowing foliage for Biome #50 ({@code 4.50 Astral Grove}):
 * <ul>
 *   <li>{@code entropica:astral_wood_leaves} ({@code L1} Nebula Weeping Dome-Willow — silver-periwinkle starlight mist)</li>
 *   <li>{@code entropica:constellation_wood_leaves} ({@code L2} Helix-Core Constellation Tree — seafoam-cyan starlight mist)</li>
 * </ul>
 * Culls shared interior faces between adjacent matching canopy blocks so translucent cloud-tier
 * discs and weeping domes look like soft frosted nebula glass, and drifts stardust motes below.
 */
public class TranslucentAstralLeavesBlock extends EchoFruitingLeavesBlock {

    public static final MapCodec<TranslucentAstralLeavesBlock> CODEC =
            simpleCodec(props -> new TranslucentAstralLeavesBlock(props, 0x80A4E6, 0xDFEEFF));

    private final int primaryRgb;
    private final int secondaryRgb;

    public TranslucentAstralLeavesBlock(Properties properties, int primaryRgb, int secondaryRgb) {
        super(properties);
        this.primaryRgb = primaryRgb;
        this.secondaryRgb = secondaryRgb;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
        if (adjacentBlockState.is(this)) {
            return true;
        }
        return super.skipRendering(state, adjacentBlockState, side);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(14) != 0) {
            return;
        }
        BlockPos below = pos.below();
        if (level.getBlockState(below).isCollisionShapeFullBlock(level, below)) {
            return;
        }
        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + random.nextDouble();
        int rgb = (random.nextInt(3) == 0) ? this.secondaryRgb : this.primaryRgb;
        level.addParticle(new DustParticleOptions(rgb, 0.58F), x, y, z, 0.004D, -0.015D, 0.004D);
    }
}
