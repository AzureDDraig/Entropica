package ddraig.net.entropica.block.biome34;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Star-Sparkle Grass Block ({@code entropica:star_sparkle_grass_block}) — Midnight-Indigo Stardust Turf
 * of {@code 3.34 Astral Valleys}, {@code 4.50 Astral Grove}, and {@code 5.71 Astral Bayou} ({@code Light 3}).
 * <ul>
 *   <li>{@code fallOn}: cushions {@code 25%} of fall damage ({@code 0.75F} damage multiplier).</li>
 *   <li>{@code stepOn}: gently eases subalpine chill ({@code -4} freeze ticks).</li>
 *   <li>{@code randomTick}: spreads onto adjacent {@code starlit_taiga_loam} or {@code dirt} with air/light above,
 *       and reverts to {@code starlit_taiga_loam} if smothered beneath a solid opaque block.</li>
 *   <li>{@link BonemealableBlock}: sprouts Astral &amp; Taiga valley wildflowers and ferns.</li>
 * </ul>
 */
public class StarSparkleGrassBlock extends Block implements BonemealableBlock {

    public static final MapCodec<StarSparkleGrassBlock> CODEC = simpleCodec(StarSparkleGrassBlock::new);

    private static final DustParticleOptions VIOLET_STARDUST_MOTE = new DustParticleOptions(0xA855F7, 0.70F);
    private static final DustParticleOptions CYAN_STARLIGHT_MOTE = new DustParticleOptions(0x67E8F9, 0.62F);

    private static final ResourceLocation STARLIT_TAIGA_LOAM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "starlit_taiga_loam");

    private static final String[] SPROUT_FLORA_IDS = {
            "astral_lupine",
            "silver_star_fern",
            "stardust_aloe",
            "rime_star_tussock",
            "rimebloom"
    };

    public StarSparkleGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.75F, level.damageSources().fall());
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (entity instanceof LivingEntity living && living.getTicksFrozen() > 0) {
            living.setTicksFrozen(Math.max(0, living.getTicksFrozen() - 4));
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Block loam = BuiltInRegistries.BLOCK.getOptional(STARLIT_TAIGA_LOAM_ID).orElse(Blocks.DIRT);
        BlockPos abovePos = pos.above();
        BlockState aboveState = level.getBlockState(abovePos);

        if (aboveState.isSolidRender()) {
            level.setBlockAndUpdate(pos, loam.defaultBlockState());
            return;
        }

        if (level.getMaxLocalRawBrightness(abovePos) >= 4) {
            for (int i = 0; i < 4; i++) {
                BlockPos targetPos = pos.offset(
                        random.nextInt(3) - 1,
                        random.nextInt(5) - 3,
                        random.nextInt(3) - 1
                );
                BlockState targetState = level.getBlockState(targetPos);
                BlockPos targetAbove = targetPos.above();
                BlockState targetAboveState = level.getBlockState(targetAbove);
                if ((targetState.is(loam) || targetState.is(Blocks.DIRT))
                        && !targetAboveState.isSolidRender()
                        && targetAboveState.getFluidState().isEmpty()) {
                    level.setBlockAndUpdate(targetPos, this.defaultBlockState());
                }
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        long dayTime = level.getDayTime() % 24000L;
        boolean isNight = dayTime >= 13000L && dayTime <= 23000L;
        int chance = isNight ? 12 : 34;
        if (random.nextInt(chance) == 0 && level.isEmptyBlock(pos.above())) {
            double x = pos.getX() + 0.12D + random.nextDouble() * 0.76D;
            double y = pos.getY() + 1.03D;
            double z = pos.getZ() + 0.12D + random.nextDouble() * 0.76D;
            if (isNight && random.nextInt(4) == 0) {
                level.addParticle(ParticleTypes.END_ROD, x, y + 0.04D, z, 0.0D, 0.012D, 0.0D);
            } else {
                DustParticleOptions mote = random.nextBoolean() ? VIOLET_STARDUST_MOTE : CYAN_STARLIGHT_MOTE;
                level.addParticle(mote, x, y, z, 0.0D, 0.014D, 0.0D);
            }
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
        Block loam = BuiltInRegistries.BLOCK.getOptional(STARLIT_TAIGA_LOAM_ID).orElse(Blocks.DIRT);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 3) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos targetPos = pos.offset(dx, dy, dz);
                    BlockPos abovePos = targetPos.above();
                    if (!level.getBlockState(abovePos).isAir()) {
                        continue;
                    }
                    BlockState targetState = level.getBlockState(targetPos);
                    if ((targetState.is(loam) || targetState.is(Blocks.DIRT)) && random.nextFloat() < 0.60F) {
                        level.setBlock(targetPos, this.defaultBlockState(), 3);
                        targetState = this.defaultBlockState();
                    }
                    if (targetState.is(this) && random.nextFloat() < 0.30F) {
                        String floraId = SPROUT_FLORA_IDS[random.nextInt(SPROUT_FLORA_IDS.length)];
                        BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, floraId))
                                .ifPresent(floraBlock -> {
                                    BlockState floraState = floraBlock.defaultBlockState();
                                    if (floraState.canSurvive(level, abovePos)) {
                                        level.setBlock(abovePos, floraState, 3);
                                    }
                                });
                    }
                }
            }
        }
    }
}
