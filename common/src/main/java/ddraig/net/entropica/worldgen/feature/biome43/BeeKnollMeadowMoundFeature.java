package ddraig.net.entropica.worldgen.feature.biome43;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * Feature #10: Sunlit Gilded Spring-Turf &amp; Vitae Moss Bee-Knoll Mound with Aureate Pear Stump &amp; Bee Nest.
 */
public class BeeKnollMeadowMoundFeature extends Feature<NoneFeatureConfiguration> {

    public BeeKnollMeadowMoundFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos ground = Biome43FeatureHelper.findDryGround(level, context.origin(), 5);
        if (ground == null) {
            return false;
        }

        BlockState gildedTurf = Biome43FeatureHelper.resolve("gilded_vitae_turf", Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState moss = Biome43FeatureHelper.resolve("vitae_moss", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState calcite = Biome43FeatureHelper.resolve("aureate_calcite", Blocks.CALCITE).defaultBlockState();
        BlockState pearLog = Biome43FeatureHelper.axis(Biome43FeatureHelper.resolve("aureate_pear_log", Blocks.OAK_LOG), Direction.Axis.Y);
        BlockState pearLeaves = Biome43FeatureHelper.persistentLeaves(Biome43FeatureHelper.resolve("aureate_pear_leaves", Blocks.AZALEA_LEAVES));
        BlockState lily = Biome43FeatureHelper.resolve("sun_chalice_lily", Blocks.DANDELION).defaultBlockState();
        Block pollenGrass = Biome43FeatureHelper.resolve("golden_pollen_grass", Blocks.TALL_GRASS);

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq <= 10) {
                    level.setBlock(ground.offset(dx, -1, dz), calcite, 2);
                    for (int fd = 2; fd <= 4; fd++) {
                        BlockPos fPos = ground.offset(dx, -fd, dz);
                        BlockState fCur = level.getBlockState(fPos);
                        if (fCur.isAir() || fCur.canBeReplaced() || !fCur.getFluidState().isEmpty()) {
                            level.setBlock(fPos, calcite, 2);
                        } else {
                            break;
                        }
                    }
                    level.setBlock(ground.offset(dx, 0, dz), distSq <= 3 ? moss : gildedTurf, 2);
                    if (distSq >= 3 && distSq <= 9) {
                        BlockPos top = ground.offset(dx, 1, dz);
                        if (random.nextInt(3) == 0) {
                            Biome43FeatureHelper.setFloraIfValid(level, top, lily);
                        } else if (random.nextInt(4) == 0 && pollenGrass instanceof DoublePlantBlock
                                && level.getBlockState(top).isAir()
                                && level.getBlockState(top.above()).isAir()
                                && Biome43FeatureHelper.safeCanSurvive(level, top, pollenGrass.defaultBlockState())) {
                            DoublePlantBlock.placeAt(level, pollenGrass.defaultBlockState(), top, 2);
                        }
                    }
                }
            }
        }

        // Central blossoming Aureate Pear stump + wild Bee Nest
        level.setBlock(ground.above(1), pearLog, 2);
        level.setBlock(ground.above(2), pearLog, 2);
        level.setBlock(ground.above(3), pearLeaves, 2);
        Biome43FeatureHelper.setIfAirOrReplaceable(level, ground.offset(1, 2, 0), Blocks.BEE_NEST.defaultBlockState());
        return true;
    }
}
