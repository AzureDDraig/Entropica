package ddraig.net.entropica.block.biome38;

import com.mojang.serialization.MapCodec;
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
 * Whispering Moss ({@code entropica:whispering_moss}) &amp; Lagoon Turf-Moss ({@code entropica:lagoon_turf_moss})
 * — Full 6-sided 16x16 Abyss + Overgrowth hush-moss blocks ({@code Light 3}, {@code 16} non-repeating variants).
 * <ul>
 *   <li>{@code fallOn}: cushions {@code 35%} of fall damage ({@code 0.65F} multiplier) and muffles impact.</li>
 *   <li>{@link BonemealableBlock}: converts adjacent bare {@link Blocks#STONE} into its companion moss-topped stone
 *       ({@code abyssal_root_stone} or {@code lagoon_overgrown_stone}), spreads onto adjacent soil, and sprouts sparse grove flora.</li>
 * </ul>
 */
public class WhisperingMossBlock extends Block implements BonemealableBlock {

    public static final MapCodec<WhisperingMossBlock> CODEC = simpleCodec(WhisperingMossBlock::new);

    private static final DustParticleOptions CYAN_HUSH_MOTE =
            new DustParticleOptions(0x5CE6DA, 0.52F);

    private static final String[] SPROUT_FLORA_IDS = {
            "hush_bell_lily",
            "whisper_reed",
            "sun_dew_clover"
    };

    private final ResourceLocation companionStoneId;

    public WhisperingMossBlock(Properties properties) {
        this(properties, "abyssal_root_stone");
    }

    public WhisperingMossBlock(Properties properties, String companionStonePath) {
        super(properties);
        this.companionStoneId = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, companionStonePath);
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
        if (random.nextInt(20) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.05D + random.nextDouble() * 0.25D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(CYAN_HUSH_MOTE, x, y, z, 0.0D, 0.006D, 0.0D);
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
        Block companionStone = BuiltInRegistries.BLOCK.getOptional(this.companionStoneId).orElse(Blocks.MOSS_BLOCK);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (random.nextInt(3) != 0) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos target = pos.offset(dx, dy, dz);
                    BlockState st = level.getBlockState(target);
                    BlockPos above = target.above();
                    if (!level.getBlockState(above).isAir()) {
                        continue;
                    }
                    if (st.is(Blocks.STONE)) {
                        level.setBlock(target, companionStone.defaultBlockState(), 3);
                        break;
                    } else if (st.is(Blocks.DIRT) || st.is(Blocks.MOSS_BLOCK) || st.is(Blocks.GRASS_BLOCK)) {
                        level.setBlock(target, this.defaultBlockState(), 3);
                        break;
                    } else if (st.is(this) && random.nextInt(4) == 0) {
                        String flId = SPROUT_FLORA_IDS[random.nextInt(SPROUT_FLORA_IDS.length)];
                        BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, flId))
                                .ifPresent(fl -> {
                                    BlockState flState = fl.defaultBlockState();
                                    if (flState.canSurvive(level, above)) {
                                        level.setBlock(above, flState, 3);
                                    }
                                });
                        break;
                    }
                }
            }
        }
    }
}
