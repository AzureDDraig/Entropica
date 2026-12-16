package ddraig.net.entropica.block.biome39;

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
 * Steppe Turf-Stone ({@code entropica:steppe_turf_stone}) — Golden-Chartreuse Prairie Turf
 * overlaid directly onto default Minecraft {@code Stone} ({@code 16} rotated variants across
 * {@code 4.39 Static Steppe}).
 */
public class SteppeTurfStoneBlock extends Block implements BonemealableBlock {

    public static final MapCodec<SteppeTurfStoneBlock> CODEC = simpleCodec(SteppeTurfStoneBlock::new);

    private static final String[] SPROUT_FLORA_IDS = {
            "galvanic_feather_grass",
            "static_spear_grass",
            "spark_thistle",
            "lodestone_lichen_mat"
    };

    public SteppeTurfStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.85F, level.damageSources().fall());
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos abovePos = pos.above();
        if (level.getBlockState(abovePos).isSolidRender()) {
            level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
            return;
        }
        if (level.getMaxLocalRawBrightness(abovePos) >= 9 && random.nextInt(4) == 0) {
            BlockPos targetPos = pos.offset(
                    random.nextInt(3) - 1,
                    random.nextInt(3) - 1,
                    random.nextInt(3) - 1
            );
            if (level.getBlockState(targetPos).is(Blocks.STONE)
                    && !level.getBlockState(targetPos.above()).isSolidRender()) {
                level.setBlockAndUpdate(targetPos, this.defaultBlockState());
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
