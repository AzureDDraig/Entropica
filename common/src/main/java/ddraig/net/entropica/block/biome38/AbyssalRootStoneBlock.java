package ddraig.net.entropica.block.biome38;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.biome37.OvergrownSpreadHelper;
import net.minecraft.core.BlockPos;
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
 * Abyssal Root-Stone ({@code entropica:abyssal_root_stone}) &amp; Lagoon Overgrown Stone
 * ({@code entropica:lagoon_overgrown_stone}) — Grass-Block-style 16x16 hush-moss layer
 * overlaid directly onto default Minecraft {@link Blocks#STONE} ({@code 16} non-repeating variants).
 * <ul>
 *   <li>{@code fallOn}: cushions {@code 20%} of fall damage ({@code 0.80F} multiplier).</li>
 *   <li>{@code randomTick}: reverts to bare {@link Blocks#STONE} if smothered under solid opaque cover,
 *       and slowly spreads its moss mantle onto neighboring exposed {@link Blocks#STONE}.</li>
 *   <li>{@link BonemealableBlock}: spreads onto nearby {@link Blocks#STONE} and sprouts sparse grove flora.</li>
 * </ul>
 */
public class AbyssalRootStoneBlock extends Block implements BonemealableBlock {

    public static final MapCodec<AbyssalRootStoneBlock> CODEC = simpleCodec(AbyssalRootStoneBlock::new);

    private static final String[] SPROUT_FLORA_IDS = {
            "hush_bell_lily",
            "whisper_reed",
            "sun_dew_clover"
    };

    public AbyssalRootStoneBlock(Properties properties) {
        super(properties);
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
        if (!OvergrownSpreadHelper.canBeOvergrown(state, level, pos)) {
            level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
            return;
        }
        if (level.getMaxLocalRawBrightness(pos.above()) >= 6) {
            for (int i = 0; i < 4; i++) {
                BlockPos targetPos = pos.offset(
                        random.nextInt(3) - 1,
                        random.nextInt(5) - 3,
                        random.nextInt(3) - 1
                );
                BlockState targetState = level.getBlockState(targetPos);
                BlockState nextState = targetState.is(Blocks.STONE)
                        ? this.defaultBlockState()
                        : OvergrownSpreadHelper.getOvergrownStateForRock(
                                targetState, random, targetPos, level.getMaxLocalRawBrightness(targetPos.above()), null);
                if (nextState != null && OvergrownSpreadHelper.canPropagate(nextState, level, targetPos)) {
                    level.setBlockAndUpdate(targetPos, nextState);
                }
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
        for (int i = 0; i < 6; i++) {
            BlockPos target = pos.offset(random.nextInt(5) - 2, random.nextInt(3) - 1, random.nextInt(5) - 2);
            BlockState st = level.getBlockState(target);
            BlockPos above = target.above();
            if (!level.getBlockState(above).isAir()) {
                continue;
            }
            if (st.is(Blocks.STONE)) {
                level.setBlock(target, this.defaultBlockState(), 3);
            } else if (st.is(this) && random.nextInt(3) == 0) {
                String flId = SPROUT_FLORA_IDS[random.nextInt(SPROUT_FLORA_IDS.length)];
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
