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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_grit_drift_streak}.
 */
public class DustSiltHeathGritDriftStreakFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathGritDriftStreakFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathGritDriftStreakFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int len = 3 + random.nextInt(3);
        boolean placed = false;
        for (int dx = -len; dx <= len; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == len && dz != 0) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz + (dx / 2);
                int gy = Biome48FeatureHelper.findGroundY(level, center, cursor, x, origin.getY(), z);
                if (gy == Integer.MIN_VALUE) continue;
                BlockState st = (dz == 0 && random.nextInt(4) == 0)
                        ? Biome48FeatureHelper.abrasiveGritDrift()
                        : Biome48FeatureHelper.greySand();
                placed |= Biome48FeatureHelper.setSupportedDeposit(level, center, new BlockPos(x, gy, z), st);
            }
        }
        return placed;
    
    }
}
