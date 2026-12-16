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
 * Feature #12: Sweeping prairie flora mosaic of {@code Rift-Plume Prairie Grass},
 * {@code Phase-Snap Bellflower}, {@code Void-Stalker Orchid}, {@code Null-Field Bramble},
 * and {@code Short Grass} across {@code Singularity Clover-Turf} &amp; floating spires!
 */
public class VoidTouchedGrasslandsFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public VoidTouchedGrasslandsFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        Block plumeBlock = Biome42FeatureHelper.resolve("rift_plume_grass", Blocks.TALL_GRASS);
        BlockState bellflower = Biome42FeatureHelper.resolve("phase_snap_bellflower", Blocks.CORNFLOWER).defaultBlockState();
        BlockState voidOrchid = Biome42FeatureHelper.resolve("void_stalker_orchid", Blocks.ALLIUM).defaultBlockState();
        BlockState nullBramble = Biome42FeatureHelper.resolve("null_field_bramble", Blocks.FERN).defaultBlockState();
        BlockState shortGrass = Blocks.SHORT_GRASS.defaultBlockState();

        int placed = 0;
        for (int i = 0; i < 28; i++) {
            int dx = random.nextInt(13) - 6;
            int dz = random.nextInt(13) - 6;
            BlockPos pos = Biome42FeatureHelper.findDryGround(level, origin.offset(dx, 0, dz), 6);
            if (pos == null || !level.getBlockState(pos).isAir()) {
                continue;
            }
            int roll = random.nextInt(20);
            if (roll < 6 && plumeBlock instanceof DoublePlantBlock
                    && level.getBlockState(pos.above()).isAir()
                    && Biome42FeatureHelper.safeCanSurvive(level, pos, plumeBlock.defaultBlockState())) {
                DoublePlantBlock.placeAt(level, plumeBlock.defaultBlockState(), pos, 2);
                placed++;
            } else if (roll < 11 && Biome42FeatureHelper.safeCanSurvive(level, pos, bellflower)) {
                level.setBlock(pos, bellflower, 2);
                placed++;
            } else if (roll < 13 && Biome42FeatureHelper.safeCanSurvive(level, pos, voidOrchid)) {
                level.setBlock(pos, voidOrchid, 2);
                placed++;
            } else if (roll < 15 && Biome42FeatureHelper.safeCanSurvive(level, pos, nullBramble)) {
                level.setBlock(pos, nullBramble, 2);
                placed++;
            } else if (Biome42FeatureHelper.safeCanSurvive(level, pos, shortGrass)) {
                level.setBlock(pos, shortGrass, 2);
                placed++;
            }
        }
        return placed > 0;
    }
}
