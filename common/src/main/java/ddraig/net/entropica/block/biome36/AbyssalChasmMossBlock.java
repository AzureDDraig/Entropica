package ddraig.net.entropica.block.biome36;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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
 * Abyssal Chasm-Moss ({@code entropica:abyssal_chasm_moss}) — Deep-Teal &amp; Pine Chasm-Moss
 * (Option A) carpeting subterranean terraces over {@code Deep-Sea Slate} in
 * {@code 3.36 Cold Abyssal Chasm}, {@code 4.38 Whispering Grove}, and {@code 5.77 Submerged Trench}
 * ({@code Light 2}, {@code 16} non-repeating blockstate variants).
 * <ul>
 *   <li>{@code fallOn}: cushions {@code 35%} of cavern fall damage ({@code 0.65F} multiplier).</li>
 *   <li>{@code stepOn}: eases cold-pool freeze buildup underfoot ({@code -4} freeze ticks).</li>
 *   <li>{@link BonemealableBlock}: spreads onto adjacent {@code deep_sea_slate} / {@code deepslate}
 *       and sprouts sparse subterranean flora.</li>
 * </ul>
 */
public class AbyssalChasmMossBlock extends Block implements BonemealableBlock {

    public static final MapCodec<AbyssalChasmMossBlock> CODEC = simpleCodec(AbyssalChasmMossBlock::new);

    private static final DustParticleOptions ABYSS_TEAL_MOTE = new DustParticleOptions(0x52CCC0, 0.62F);
    private static final DustParticleOptions RIME_PINE_MOTE = new DustParticleOptions(0x9AEAF6, 0.56F);

    private static final ResourceLocation DEEP_SEA_SLATE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "deep_sea_slate");

    private static final String[] SPROUT_FLORA_IDS = {
            "hadal_bell_anemone",
            "rime_cap_mushroom",
            "silver_star_fern",
            "abyssal_lantern_cap_mushroom"
    };

    public AbyssalChasmMossBlock(Properties properties) {
        super(properties);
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
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (entity instanceof LivingEntity living && living.getTicksFrozen() > 0) {
            living.setTicksFrozen(Math.max(0, living.getTicksFrozen() - 4));
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Block slate = BuiltInRegistries.BLOCK.getOptional(DEEP_SEA_SLATE_ID).orElse(Blocks.DEEPSLATE);
        BlockPos abovePos = pos.above();
        BlockState aboveState = level.getBlockState(abovePos);

        if (aboveState.isSolidRender()) {
            level.setBlockAndUpdate(pos, slate.defaultBlockState());
            return;
        }

        if (random.nextInt(4) == 0) {
            BlockPos targetPos = pos.offset(
                    random.nextInt(3) - 1,
                    random.nextInt(3) - 1,
                    random.nextInt(3) - 1
            );
            BlockState targetState = level.getBlockState(targetPos);
            BlockState targetAbove = level.getBlockState(targetPos.above());
            if ((targetState.is(slate) || targetState.is(Blocks.DEEPSLATE))
                    && !targetAbove.isSolidRender()) {
                level.setBlockAndUpdate(targetPos, this.defaultBlockState());
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(26) == 0 && !level.getBlockState(pos.above()).isSolidRender()) {
            double x = pos.getX() + 0.14D + random.nextDouble() * 0.72D;
            double y = pos.getY() + 1.03D;
            double z = pos.getZ() + 0.14D + random.nextDouble() * 0.72D;
            DustParticleOptions mote = random.nextBoolean() ? ABYSS_TEAL_MOTE : RIME_PINE_MOTE;
            level.addParticle(mote, x, y, z, 0.0D, 0.010D, 0.0D);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        BlockState above = level.getBlockState(pos.above());
        return above.isAir() || above.is(Blocks.WATER);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        Block slate = BuiltInRegistries.BLOCK.getOptional(DEEP_SEA_SLATE_ID).orElse(Blocks.DEEPSLATE);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 3) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos targetPos = pos.offset(dx, dy, dz);
                    BlockPos abovePos = targetPos.above();
                    BlockState aboveState = level.getBlockState(abovePos);
                    if (!aboveState.isAir() && !aboveState.is(Blocks.WATER)) {
                        continue;
                    }
                    BlockState targetState = level.getBlockState(targetPos);
                    if ((targetState.is(slate) || targetState.is(Blocks.DEEPSLATE)) && random.nextFloat() < 0.60F) {
                        level.setBlock(targetPos, this.defaultBlockState(), 3);
                        targetState = this.defaultBlockState();
                    }
                    if (targetState.is(this) && aboveState.isAir() && random.nextFloat() < 0.22F) {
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
