package ddraig.net.entropica.block.biome37;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Deep Moss Block ({@code 5} Deep Moss colors: {@code Teal, Yellow, Red, Blue, Purple} +
 * {@code 5} Glowing Deep Moss variants: {@code Orange, Lime, Blue, Neon, Argon}, {@code Light 7} on glowing).
 * <ul>
 *   <li>Crafted from {@code 4x Deep Moss Scrap} (and uncrafts back into {@code 4x Deep Moss Scrap}).</li>
 *   <li>Cushions {@code 35%} of fall damage ({@code 0.65F} multiplier).</li>
 *   <li>{@link BonemealableBlock}: inoculates adjacent bare {@link Blocks#DEEPSLATE} into
 *       {@code Overgrown Deepslate} of this exact {@link DeepMossType} strain, and spreads onto adjacent
 *       {@link Blocks#MOSS_BLOCK} or {@link Blocks#DIRT}.</li>
 * </ul>
 */
public class DeepMossBlock extends Block implements BonemealableBlock {

    public static final MapCodec<DeepMossBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    net.minecraft.util.StringRepresentable.fromEnum(DeepMossType::values)
                            .fieldOf("moss_type").forGetter(DeepMossBlock::getMossType),
                    propertiesCodec()
            ).apply(instance, DeepMossBlock::new)
    );

    private static final ResourceLocation OVERGROWN_DEEPSLATE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_deepslate");

    private final DeepMossType mossType;

    public DeepMossBlock(DeepMossType mossType, Properties properties) {
        super(properties);
        this.mossType = mossType;
    }

    public DeepMossType getMossType() {
        return this.mossType;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.65F, level.damageSources().fall());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        DustParticleOptions mote = this.mossType.getParticleOptions();
        if (mote != null && random.nextInt(14) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.05D + random.nextDouble() * 0.25D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(mote, x, y, z, 0.0D, 0.008D, 0.0D);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return level.getBlockState(pos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        Block overgrownDeepslate = BuiltInRegistries.BLOCK.getOptional(OVERGROWN_DEEPSLATE_ID).orElse(null);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (random.nextInt(3) != 0) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos target = pos.offset(dx, dy, dz);
                    BlockState st = level.getBlockState(target);
                    if (!level.getBlockState(target.above()).isAir()) {
                        continue;
                    }
                    if (st.is(Blocks.DEEPSLATE) && overgrownDeepslate instanceof OvergrownDeepslateBlock) {
                        level.setBlock(target, overgrownDeepslate.defaultBlockState()
                                .setValue(OvergrownDeepslateBlock.MOSS_TYPE, this.mossType), 3);
                        break;
                    } else if (st.is(Blocks.MOSS_BLOCK) || st.is(Blocks.DIRT)) {
                        level.setBlock(target, this.defaultBlockState(), 3);
                        break;
                    } else if ((st.is(this) || (overgrownDeepslate != null && st.is(overgrownDeepslate))) && random.nextInt(3) == 0) {
                        BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "deep_moss_mushroom"))
                                .ifPresent(mush -> {
                                    BlockState mushState = mush.defaultBlockState();
                                    if (mushState.hasProperty(OvergrownDeepslateBlock.MOSS_TYPE)) {
                                        mushState = mushState.setValue(OvergrownDeepslateBlock.MOSS_TYPE, this.mossType);
                                    }
                                    if (mushState.canSurvive(level, target.above())) {
                                        level.setBlock(target.above(), mushState, 3);
                                    }
                                });
                        break;
                    }
                }
            }
        }
    }
}
