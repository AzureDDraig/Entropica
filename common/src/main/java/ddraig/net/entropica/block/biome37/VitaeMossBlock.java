package ddraig.net.entropica.block.biome37;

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
 * Vitae Moss ({@code entropica:vitae_moss}) — Woven Clover-Moss Carpet in Viridian Clover
 * (Texture C, Option B coloring) carpeting sunlit rolling meadows in {@code 4.37 Mossy Meadow},
 * {@code 4.43 Radiant Fields}, and {@code 5.65 Luminous Wetlands} ({@code Light 3},
 * {@code 16} non-repeating blockstate variants).
 * <ul>
 *   <li>{@code fallOn}: cushions {@code 35%} of fall damage ({@code 0.65F} multiplier).</li>
 *   <li>{@link BonemealableBlock}: converts adjacent bare {@code Stone} into {@code overgrown_stone},
 *       spreads onto adjacent {@code Dirt} / {@code Moss Block}, and sprouts sparse meadow wildflowers.</li>
 *   <li>Crafts {@code entropica:vitae_fertilizer} with Bone Meal.</li>
 * </ul>
 */
public class VitaeMossBlock extends Block implements BonemealableBlock {

    public static final MapCodec<VitaeMossBlock> CODEC = simpleCodec(VitaeMossBlock::new);

    private static final DustParticleOptions GOLDEN_POLLEN_MOTE =
            new DustParticleOptions(0xF6DE78, 0.54F);

    private static final ResourceLocation OVERGROWN_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "overgrown_stone");

    private static final String[] SPROUT_FLORA_IDS = {
            "sun_dew_clover",
            "meadow_butter_bell",
            "auroral_buttercup",
            "vitae_orchid"
    };

    public VitaeMossBlock(Properties properties) {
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
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(18) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.15D + random.nextDouble() * 0.70D;
            double y = pos.getY() + 1.05D + random.nextDouble() * 0.25D;
            double z = pos.getZ() + 0.15D + random.nextDouble() * 0.70D;
            level.addParticle(GOLDEN_POLLEN_MOTE, x, y, z, 0.0D, 0.008D, 0.0D);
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
                    BlockState overgrownRock = OvergrownSpreadHelper.getOvergrownStateForRock(
                            st, random, target, level.getMaxLocalRawBrightness(above), null);
                    if (overgrownRock != null) {
                        level.setBlock(target, overgrownRock, 3);
                        break;
                    } else if (st.is(Blocks.DIRT) || st.is(Blocks.GRASS_BLOCK) || st.is(Blocks.MOSS_BLOCK)) {
                        level.setBlock(target, this.defaultBlockState(), 3);
                        if (random.nextInt(5) == 0) {
                            String flId = SPROUT_FLORA_IDS[random.nextInt(SPROUT_FLORA_IDS.length)];
                            BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, flId))
                                    .ifPresent(fl -> {
                                        BlockState flState = fl.defaultBlockState();
                                        if (flState.canSurvive(level, above)) {
                                            level.setBlock(above, flState, 3);
                                        }
                                    });
                        }
                        break;
                    }
                }
            }
        }
    }
}
