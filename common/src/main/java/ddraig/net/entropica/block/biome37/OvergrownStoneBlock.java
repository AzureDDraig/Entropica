package ddraig.net.entropica.block.biome37;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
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
 * Overgrown Stone ({@code entropica:overgrown_stone}) — Grass-Block-style Viridian Clover moss
 * turf layer overlaid directly onto default Minecraft {@code Stone} ({@code 16} non-repeating
 * variants across {@code 4.37 Mossy Meadow} and Climatic Zone 3).
 * <ul>
 *   <li>{@code fallOn}: soft moss top cushions {@code 20%} of fall damage ({@code 0.80F} multiplier).</li>
 *   <li>{@code randomTick}: reverts to bare {@link Blocks#STONE} if smothered under solid opaque cover,
 *       and slowly spreads its Viridian Clover moss mantle onto neighboring exposed {@link Blocks#STONE}.</li>
 *   <li>{@link BonemealableBlock}: sprouts sparse meadow clovers and buttercups on top.</li>
 * </ul>
 */
public class OvergrownStoneBlock extends Block implements BonemealableBlock {

    public static final MapCodec<OvergrownStoneBlock> CODEC = simpleCodec(OvergrownStoneBlock::new);

    private static final String[] SPROUT_FLORA_IDS = {
            "sun_dew_clover",
            "meadow_butter_bell",
            "auroral_buttercup"
    };

    public OvergrownStoneBlock(Properties properties) {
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
        OvergrownSpreadHelper.randomTickOvergrown(state, level, pos, random, Blocks.STONE.defaultBlockState());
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
