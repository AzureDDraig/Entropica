package ddraig.net.entropica.block.biome49;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.lighting.LightEngine;

/**
 * Row 1 Option C-v3 — Sinew-Blade Turf ({@code entropica:sinew_blade_turf}).
 * 100% all-red Jappa fibrous oxblood-to-scarlet sinew-grass turf split by dark blood-vein cracks
 * over {@link Blocks#DIRT}, native to {@code 4.49 Crimson Orchard} ({@code Blood + Overgrowth} Materia).
 * <ul>
 *   <li>Cushions falls by {@code 20%} ({@code 0.80F} fall damage multiplier).</li>
 *   <li>Spreads naturally onto adjacent exposed {@link Blocks#DIRT} in light {@code >= 9}, and reverts
 *       to {@link Blocks#DIRT} when smothered under solid opaque blocks or deep water.</li>
 *   <li>Gently releases upward-drifting crimson dust motes from the orchard floor.</li>
 *   <li>Bone Meal sprouts {@code Sanguine Chalice-Bloom}, {@code Crimson Vein-Fern},
 *       {@code Blood-Root Succulent}, and {@code Red Algae} mats.</li>
 * </ul>
 */
public class SinewBladeTurfBlock extends Block implements BonemealableBlock {

    public static final MapCodec<SinewBladeTurfBlock> CODEC = simpleCodec(SinewBladeTurfBlock::new);

    private static final DustParticleOptions RISING_CRIMSON_DUST =
            new DustParticleOptions(0xB91C1C, 0.52F);

    private static final ResourceLocation SANGUINE_CHALICE_BLOOM_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_chalice_bloom");
    private static final ResourceLocation CRIMSON_VEIN_FERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crimson_vein_fern");
    private static final ResourceLocation BLOOD_ROOT_SUCCULENT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blood_root_succulent");
    private static final ResourceLocation RED_ALGAE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "red_algae");

    public SinewBladeTurfBlock(Properties properties) {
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

    public static boolean canBeSinewTurf(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        BlockState above = level.getBlockState(abovePos);
        if (above.is(Blocks.SNOW) && above.getValue(SnowLayerBlock.LAYERS) == 1) {
            return true;
        }
        if (above.getFluidState().getAmount() == 8) {
            return false;
        }
        int blocked = LightEngine.getLightBlockInto(state, above, Direction.UP, above.getLightBlock());
        return blocked < 15;
    }

    public static boolean canPropagateSinewTurf(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos abovePos = pos.above();
        return canBeSinewTurf(state, level, pos) && !level.getFluidState(abovePos).is(FluidTags.WATER);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canBeSinewTurf(state, level, pos)) {
            level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
            return;
        }
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9) {
            BlockState defaultState = this.defaultBlockState();
            for (int i = 0; i < 4; i++) {
                BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                BlockState targetState = level.getBlockState(target);
                if (targetState.is(Blocks.DIRT) && canPropagateSinewTurf(defaultState, level, target)) {
                    level.setBlockAndUpdate(target, defaultState);
                }
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(26) == 0 && level.getBlockState(pos.above()).isAir()) {
            double x = pos.getX() + 0.12D + random.nextDouble() * 0.76D;
            double y = pos.getY() + 1.03D;
            double z = pos.getZ() + 0.12D + random.nextDouble() * 0.76D;
            level.addParticle(RISING_CRIMSON_DUST, x, y, z, 0.0D, 0.015D, 0.0D);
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
        Block chalice = BuiltInRegistries.BLOCK.getOptional(SANGUINE_CHALICE_BLOOM_ID).orElse(Blocks.POPPY);
        Block veinFern = BuiltInRegistries.BLOCK.getOptional(CRIMSON_VEIN_FERN_ID).orElse(Blocks.FERN);
        Block succulent = BuiltInRegistries.BLOCK.getOptional(BLOOD_ROOT_SUCCULENT_ID).orElse(Blocks.POPPY);
        Block redAlgae = BuiltInRegistries.BLOCK.getOptional(RED_ALGAE_ID).orElse(null);

        for (int i = 0; i < 14; i++) {
            BlockPos target = pos.above().offset(
                    random.nextInt(5) - 2,
                    random.nextInt(3) - 1,
                    random.nextInt(5) - 2
            );
            if (!level.getBlockState(target).isAir()) {
                continue;
            }
            BlockState soil = level.getBlockState(target.below());
            String soilPath = BuiltInRegistries.BLOCK.getKey(soil.getBlock()).getPath();
            if (!soil.is(this) && !"crimson_ridge_moss".equals(soilPath) && !"sanguine_stone".equals(soilPath)) {
                continue;
            }
            int roll = random.nextInt(10);
            BlockState plant;
            if (roll < 3) {
                plant = veinFern.defaultBlockState();
            } else if (roll < 6) {
                plant = chalice.defaultBlockState();
            } else if (roll < 8) {
                plant = succulent.defaultBlockState();
            } else if (redAlgae != null) {
                plant = redAlgae.defaultBlockState();
                if (plant.hasProperty(BlockStateProperties.WATERLOGGED)) {
                    plant = plant.setValue(BlockStateProperties.WATERLOGGED, false);
                }
            } else {
                continue;
            }
            if (plant.canSurvive(level, target)) {
                level.setBlock(target, plant, 3);
            }
        }
    }
}
