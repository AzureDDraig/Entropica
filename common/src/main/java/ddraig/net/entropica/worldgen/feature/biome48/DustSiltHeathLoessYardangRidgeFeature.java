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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_loess_yardang_ridge}.
 */
public class DustSiltHeathLoessYardangRidgeFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathLoessYardangRidgeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathLoessYardangRidgeFeature() {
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
            int halfW = Math.abs(dx) >= len - 1 ? 0 : 1;
            for (int dz = -halfW; dz <= halfW; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int gy = Biome48FeatureHelper.findGroundY(level, center, cursor, x, origin.getY(), z);
                if (gy == Integer.MIN_VALUE) continue;
                placed |= Biome48FeatureHelper.setBlockSafe(level, center, new BlockPos(x, gy, z), Biome48FeatureHelper.windScouredLoess());
                if (dz == 0 && Math.abs(dx) <= len - 1) {
                    BlockState crest = (Math.abs(dx) == 0 && random.nextBoolean())
                            ? Blocks.STONE.defaultBlockState()
                            : Biome48FeatureHelper.windScouredLoess();
                    placed |= Biome48FeatureHelper.setBlockSafe(level, center, new BlockPos(x, gy + 1, z), crest);
                }
            }
        }
        return placed;
    
    }
}
