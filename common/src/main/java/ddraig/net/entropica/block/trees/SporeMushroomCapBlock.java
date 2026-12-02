package ddraig.net.entropica.block.trees;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cushioned Giant Mushroom Cap Block — softens fall damage by 45% on giant fungal canopies
 * and releases a gentle puff of biome-tinted spore motes on landing.
 */
public class SporeMushroomCapBlock extends Block {
    public static final MapCodec<SporeMushroomCapBlock> CODEC =
            simpleCodec(p -> new SporeMushroomCapBlock(p, 0x38855D, 0x8CF0CF));

    private final int primarySporeColor;
    private final int accentSporeColor;

    public SporeMushroomCapBlock(Properties properties, int primarySporeColor, int accentSporeColor) {
        super(properties);
        this.primarySporeColor = primarySporeColor;
        this.accentSporeColor = accentSporeColor;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.55F, level.damageSources().fall());
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && fallDistance > 1.0D) {
            serverLevel.sendParticles(new DustParticleOptions(this.accentSporeColor, 0.85F),
                    entity.getX(), pos.getY() + 1.05D, entity.getZ(),
                    8, 0.35D, 0.1D, 0.35D, 0.03D);
            serverLevel.sendParticles(new DustParticleOptions(this.primarySporeColor, 0.75F),
                    entity.getX(), pos.getY() + 1.05D, entity.getZ(),
                    6, 0.30D, 0.08D, 0.30D, 0.02D);
        }
    }
}
