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
 * Overgrown Rock ({@code entropica:overgrown_calcite}, {@code entropica:overgrown_diorite},
 * {@code entropica:overgrown_granite}, and bioluminescent {@code entropica:overgrown_deepslate}) —
 * Grass-Block-style Viridian Clover meadow sod over Calcite, Diorite, and Granite, plus
 * {@code Light 6} bioluminescent seafoam-jade cave moss over dark {@link Blocks#DEEPSLATE}.
 * <ul>
 *   <li>{@code fallOn}: soft moss/clover sod cushions {@code 20%} of fall damage ({@code 0.80F} multiplier).</li>
 *   <li>{@code randomTick}: spreads across exposed {@code Stone}, {@code Calcite}, {@code Diorite},
 *       {@code Granite}, {@code Deepslate}, and {@code Aureate Calcite} at full vanilla {@code GrassBlock}
 *       rate ({@code 4} attempts per tick; {@code >= 9} light for surface stones, {@code >= 5} light for
 *       bioluminescent {@code Overgrown Deepslate} so its own {@code Light 6} glow sustains cave spread).</li>
 *   <li>{@code animateTick}: bioluminescent {@code Overgrown Deepslate} drifts faint seafoam-aqua spore motes.</li>
 *   <li>{@link BonemealableBlock}: spreads onto adjacent bare rocks and sprouts meadow or glowing cave flora.</li>
 * </ul>
 */
public class OvergrownRockBlock extends Block implements BonemealableBlock {

    public static final MapCodec<OvergrownRockBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    BuiltInRegistries.BLOCK.byNameCodec().fieldOf("base_rock").forGetter(b -> b.baseRock),
                    propertiesCodec()
            ).apply(instance, OvergrownRockBlock::new)
    );

    private static final DustParticleOptions BIOLUM_DEEPSLATE_MOTE =
            new DustParticleOptions(0x76F2C2, 0.48F);

    private static final String[] SURFACE_FLORA_IDS = {
            "sun_dew_clover",
            "meadow_butter_bell",
            "auroral_buttercup"
    };

    private static final String[] BIOLUM_CAVE_FLORA_IDS = {
            "sun_dew_clover",
            "hush_bell_lily",
            "vitae_orchid"
    };

    private final Block baseRock;

    public OvergrownRockBlock(Block baseRock, Properties properties) {
        super(properties);
        this.baseRock = baseRock;
    }

    public Block getBaseRock() {
        return this.baseRock;
    }

    public boolean isBioluminescentCaveTurf() {
        return this.baseRock == Blocks.DEEPSLATE;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.80F, level.damageSources().fall());
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int minLight = isBioluminescentCaveTurf() ? 5 : 9;
        OvergrownSpreadHelper.randomTickOvergrown(state, level, pos, random, this.baseRock.defaultBlockState(), minLight);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (isBioluminescentCaveTurf() && random.nextInt(14) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.04D + random.nextDouble() * 0.22D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(BIOLUM_DEEPSLATE_MOTE, x, y, z, 0.0D, 0.007D, 0.0D);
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
        String[] floraPool = isBioluminescentCaveTurf() ? BIOLUM_CAVE_FLORA_IDS : SURFACE_FLORA_IDS;
        for (int i = 0; i < 8; i++) {
            BlockPos target = pos.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            BlockState st = level.getBlockState(target);
            BlockPos above = target.above();
            if (!level.getBlockState(above).isAir()) {
                continue;
            }
            BlockState overgrownTarget = OvergrownSpreadHelper.getOvergrownStateForRock(
                    st, random, target, level.getMaxLocalRawBrightness(above), null);
            if (overgrownTarget != null) {
                level.setBlock(target, overgrownTarget, 3);
            } else if (OvergrownSpreadHelper.isOvergrownTurfBlock(st) && random.nextInt(3) == 0) {
                String flId = floraPool[random.nextInt(floraPool.length)];
                BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, flId))
                        .ifPresent(fl -> {
                            BlockState flState = fl.defaultBlockState();
                            if (flState.canSurvive(level, above)) {
                                level.setBlock(above, flState, 3);
                            }
                        });
            }
        }
    }
}
