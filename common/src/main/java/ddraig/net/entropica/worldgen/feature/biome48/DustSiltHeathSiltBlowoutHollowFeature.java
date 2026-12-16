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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_silt_blowout_hollow}.
 */
public class DustSiltHeathSiltBlowoutHollowFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathSiltBlowoutHollowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathSiltBlowoutHollowFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int rx = 3 + random.nextInt(3);
        int rz = 2 + random.nextInt(3);
        boolean placed = false;
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                double norm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                if (norm > 1.05D) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int gy = Biome48FeatureHelper.findGroundY(level, center, cursor, x, origin.getY(), z);
                if (gy == Integer.MIN_VALUE) continue;
                BlockPos p = new BlockPos(x, gy, z);
                BlockState st = norm < 0.55D
                        ? (random.nextInt(4) == 0 ? Biome48FeatureHelper.coarseGravel() : Biome48FeatureHelper.greySand())
                        : (random.nextBoolean() ? Biome48FeatureHelper.windScouredLoess() : Blocks.GRAVEL.defaultBlockState());
                placed |= Biome48FeatureHelper.setSupportedDeposit(level, center, p, st);
            }
        }
        return placed;
    
    }
}
