package ddraig.net.entropica.block.trees;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bioluminescent Giant Mushroom Gill Block — lines the underside of giant fungal umbrellas
 * and bell-caps, casting warm/cool lantern glow and drifting luminous spore motes below.
 */
public class SporeMushroomGillBlock extends Block {
    public static final MapCodec<SporeMushroomGillBlock> CODEC =
            simpleCodec(p -> new SporeMushroomGillBlock(p, 0x72DBBA, 0x99F2D4));

    private final int gillGlowColor;
    private final int sporeGlintColor;

    public SporeMushroomGillBlock(Properties properties, int gillGlowColor, int sporeGlintColor) {
        super(properties);
        this.gillGlowColor = gillGlowColor;
        this.sporeGlintColor = sporeGlintColor;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(10) != 0) {
            return;
        }
        BlockPos below = pos.below();
        if (level.getBlockState(below).isCollisionShapeFullBlock(level, below)) {
            return;
        }
        double x = pos.getX() + 0.15D + random.nextDouble() * 0.7D;
        double y = pos.getY() - 0.06D;
        double z = pos.getZ() + 0.15D + random.nextDouble() * 0.7D;
        int color = random.nextBoolean() ? this.sporeGlintColor : this.gillGlowColor;
        level.addParticle(new DustParticleOptions(color, 0.7F), x, y, z, 0.003D, -0.02D, 0.003D);
    }
}
