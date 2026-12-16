package ddraig.net.entropica.block.biome37;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Color-matched Deep-Moss Mushroom Cap Block ({@code entropica:deep_moss_mushroom_cap_block}) —
 * supports all {@code 11} {@link DeepMossType} strains ({@code Normal} verdant green, {@code 5} matte
 * Deep Moss colors, and {@code 5} vibrant Glowing Deep Moss variants emitting {@code Light 10}).
 * Softens fall damage by {@code 45%} and puffs strain-tinted spore motes on landing.
 */
public class DeepMossMushroomCapBlock extends Block {

    public static final MapCodec<DeepMossMushroomCapBlock> CODEC = simpleCodec(DeepMossMushroomCapBlock::new);
    public static final EnumProperty<DeepMossType> MOSS_TYPE = OvergrownDeepslateBlock.MOSS_TYPE;

    public DeepMossMushroomCapBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(MOSS_TYPE, DeepMossType.NORMAL));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOSS_TYPE);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return state.getValue(MOSS_TYPE).applyToStack(new ItemStack(this), MOSS_TYPE);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.55F, level.damageSources().fall());
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && fallDistance > 1.0D) {
            DeepMossType strain = state.getValue(MOSS_TYPE);
            serverLevel.sendParticles(
                    new DustParticleOptions(strain.getAccentSporeHex(), 0.85F),
                    entity.getX(), pos.getY() + 1.05D, entity.getZ(),
                    8, 0.35D, 0.10D, 0.35D, 0.03D
            );
            serverLevel.sendParticles(
                    new DustParticleOptions(strain.getParticleHex(), 0.75F),
                    entity.getX(), pos.getY() + 1.05D, entity.getZ(),
                    6, 0.30D, 0.08D, 0.30D, 0.02D
            );
        }
    }
}
