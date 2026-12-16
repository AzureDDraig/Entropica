package ddraig.net.entropica.worldgen.feature.biome42;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Feature #4: Small hovering {@code Singularity Clover-Turf} &amp; {@code Void Stone} sod-islet
 * floating {@code +5..+9} blocks above a shallow {@code Void Stone} prairie dimple.
 */
public class LevitatingCloverSodIsletFeature extends Feature<NoneFeatureConfiguration> {

    public LevitatingCloverSodIsletFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = Biome42FeatureHelper.findDryGround(level, context.origin(), 6);
        if (base == null || base.getY() + 14 >= level.getMaxY()) {
            return false;
        }

        BlockState cloverTurf = Biome42FeatureHelper.resolve("null_clover_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState voidStone = Biome42FeatureHelper.resolve("void_stone", Blocks.DEEPSLATE).defaultBlockState();
        BlockState fissuredVoid = Biome42FeatureHelper.resolve("fissured_void_rock", Blocks.CRYING_OBSIDIAN).defaultBlockState();
        BlockState voidCrystal = Biome42FeatureHelper.resolve("void_crystal_block", Blocks.AMETHYST_BLOCK).defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState bellflower = Biome42FeatureHelper.resolve("phase_snap_bellflower", Blocks.CORNFLOWER).defaultBlockState();
        Block plumeGrass = Biome42FeatureHelper.resolve("rift_plume_grass", Blocks.TALL_GRASS);

        int rad = 2 + random.nextInt(2); // radius 2..3 (5..7 wide)
        int lift = 5 + random.nextInt(5); // +5..+9 blocks high!

        // Ground Void-Stone dimple directly below the hovering islet
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 <= rad * rad) {
                    BlockPos gp = base.offset(dx, -1, dz);
                    if (Biome42FeatureHelper.isPrairieGround(level.getBlockState(gp))) {
                        level.setBlock(gp, d2 == 0 ? fissuredVoid : voidStone, 2);
                    }
                }
            }
        }

        // Hovering sod-islet cap + tapered Void-Stone root cone
        BlockPos isleTop = base.above(lift);
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > rad * rad + 1) {
                    continue;
                }
                Biome42FeatureHelper.setIfAirOrReplaceable(level, isleTop.offset(dx, 0, dz), cloverTurf);
                if (d2 <= rad * rad - 1) {
                    Biome42FeatureHelper.setIfAirOrReplaceable(level, isleTop.offset(dx, -1, dz), dirt);
                }
                if (d2 <= 2) {
                    Biome42FeatureHelper.setIfAirOrReplaceable(level, isleTop.offset(dx, -2, dz), d2 == 0 ? fissuredVoid : voidStone);
                }
            }
        }
        Biome42FeatureHelper.setIfAirOrReplaceable(level, isleTop.below(3), voidCrystal);

        // Crown flora on top of the hovering sod-islet
        if (plumeGrass instanceof DoublePlantBlock
                && level.getBlockState(isleTop.above()).isAir()
                && level.getBlockState(isleTop.above(2)).isAir()
                && Biome42FeatureHelper.safeCanSurvive(level, isleTop.above(), plumeGrass.defaultBlockState())) {
            DoublePlantBlock.placeAt(level, plumeGrass.defaultBlockState(), isleTop.above(), 2);
        }
        Biome42FeatureHelper.setFloraIfValid(level, isleTop.offset(1, 1, 0), bellflower);
        return true;
    }
}
