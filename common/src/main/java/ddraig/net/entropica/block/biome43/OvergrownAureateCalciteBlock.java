package ddraig.net.entropica.block.biome43;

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
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Overgrown Aureate Calcite ({@code entropica:overgrown_aureate_calcite}) — Grass-Block-style sunlit
 * meadow sod overlaid directly onto {@code Aureate Calcite} ({@code 16} rotated variants across
 * {@code 4.43 Radiant Fields}, sister block to {@code entropica:overgrown_stone}).
 * <ul>
 *   <li>{@code fallOn}: soft turf mantle cushions {@code 20%} of fall damage ({@code 0.80F} multiplier).</li>
 *   <li>{@code randomTick}: reverts to bare {@code entropica:aureate_calcite} if smothered under solid
 *       opaque cover, and slowly spreads onto neighboring exposed {@code Aureate Calcite}.</li>
 *   <li>{@link BonemealableBlock}: spreads onto nearby {@code Aureate Calcite} and sprouts
 *       {@code Sun-Chalice Lily}, {@code Golden Pollen-Plume Grass}, and {@code Sun-Dew Clover}.</li>
 * </ul>
 */
public class OvergrownAureateCalciteBlock extends Block implements BonemealableBlock {

    public static final MapCodec<OvergrownAureateCalciteBlock> CODEC = simpleCodec(OvergrownAureateCalciteBlock::new);

    private static final ResourceLocation AUREATE_CALCITE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aureate_calcite");
    private static final ResourceLocation SUN_CHALICE_LILY_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sun_chalice_lily");
    private static final ResourceLocation GOLDEN_POLLEN_GRASS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_pollen_grass");
    private static final ResourceLocation SUN_DEW_CLOVER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sun_dew_clover");

    public OvergrownAureateCalciteBlock(Properties properties) {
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
        Block aureateCalcite = BuiltInRegistries.BLOCK.getOptional(AUREATE_CALCITE_ID).orElse(Blocks.CALCITE);
        OvergrownSpreadHelper.randomTickOvergrown(state, level, pos, random, aureateCalcite.defaultBlockState());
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
        Block lily = BuiltInRegistries.BLOCK.getOptional(SUN_CHALICE_LILY_ID).orElse(Blocks.DANDELION);
        Block clover = BuiltInRegistries.BLOCK.getOptional(SUN_DEW_CLOVER_ID).orElse(Blocks.SHORT_GRASS);
        Block pollenGrass = BuiltInRegistries.BLOCK.getOptional(GOLDEN_POLLEN_GRASS_ID).orElse(null);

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
            } else if (OvergrownSpreadHelper.isOvergrownTurfBlock(st) && random.nextInt(2) == 0) {
                int roll = random.nextInt(6);
                if (roll == 0 && pollenGrass instanceof DoublePlantBlock && level.getBlockState(above.above()).isAir()) {
                    DoublePlantBlock.placeAt(level, pollenGrass.defaultBlockState(), above, 2);
                } else if (roll <= 2) {
                    BlockState fl = lily.defaultBlockState();
                    if (fl.canSurvive(level, above)) {
                        level.setBlock(above, fl, 3);
                    }
                } else {
                    BlockState cl = clover.defaultBlockState();
                    if (cl.canSurvive(level, above)) {
                        level.setBlock(above, cl, 3);
                    }
                }
            }
        }
    }
}
