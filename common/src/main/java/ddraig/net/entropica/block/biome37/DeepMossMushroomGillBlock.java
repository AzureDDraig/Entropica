package ddraig.net.entropica.block.biome37;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Color-matched Deep-Moss Mushroom Gill Block ({@code entropica:deep_moss_mushroom_gill_block}) —
 * lines the sheltered underside of subterranean Deep-Moss Mushroom canopies across all {@code 11}
 * {@link DeepMossType} strains ({@code Light 13} on the {@code 5} vibrant glowing variants,
 * {@code Light 0} on matte variants), drifting strain-colored spore motes below.
 */
public class DeepMossMushroomGillBlock extends Block {

    public static final MapCodec<DeepMossMushroomGillBlock> CODEC = simpleCodec(DeepMossMushroomGillBlock::new);
    public static final EnumProperty<DeepMossType> MOSS_TYPE = OvergrownDeepslateBlock.MOSS_TYPE;

    public DeepMossMushroomGillBlock(Properties properties) {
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
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        DeepMossType strain = state.getValue(MOSS_TYPE);
        int chance = strain.isGlowing() ? 9 : 26;
        if (random.nextInt(chance) != 0) {
            return;
        }
        BlockPos below = pos.below();
        if (level.getBlockState(below).isCollisionShapeFullBlock(level, below)) {
            return;
        }
        double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
        double y = pos.getY() - 0.05D;
        double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
        int color = random.nextBoolean() ? strain.getAccentSporeHex() : strain.getParticleHex();
        level.addParticle(new DustParticleOptions(color, strain.isGlowing() ? 0.68F : 0.45F), x, y, z, 0.002D, -0.018D, 0.002D);
    }
}
