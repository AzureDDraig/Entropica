package ddraig.net.entropica.worldgen.feature.biome48;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_dust_scrub_drift}.
 */
public class DustSiltHeathDustScrubDriftFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathDustScrubDriftFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathDustScrubDriftFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        boolean placed = false;
        int tries = 3 + random.nextInt(3);
        for (int i = 0; i < tries; i++) {
            int dx = (i == 0) ? 0 : random.nextInt(7) - 3;
            int dz = (i == 0) ? 0 : random.nextInt(7) - 3;
            int x = origin.getX() + dx;
            int z = origin.getZ() + dz;
            int gy = Biome48FeatureHelper.findGroundY(level, center, cursor, x, origin.getY(), z);
            if (gy == Integer.MIN_VALUE) continue;
            BlockState plant = (random.nextInt(4) == 0)
                    ? Blocks.DEAD_BUSH.defaultBlockState()
                    : Biome48FeatureHelper.windBlownDustScrub();
            if (plant.is(Blocks.DEAD_BUSH)) {
                // Ensure Dead Bush sits on coarse dirt / grey sand so canSurvive succeeds
                Biome48FeatureHelper.setSupportedDeposit(level, center, new BlockPos(x, gy, z), Blocks.COARSE_DIRT.defaultBlockState());
            }
            placed |= Biome48FeatureHelper.tryPlaceHeathPlant(level, center, new BlockPos(x, gy + 1, z), plant);
        }
        return placed;
    
    }
}
