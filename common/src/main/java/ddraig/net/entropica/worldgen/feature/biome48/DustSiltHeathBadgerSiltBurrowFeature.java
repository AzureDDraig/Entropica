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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_badger_silt_burrow}.
 */
public class DustSiltHeathBadgerSiltBurrowFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathBadgerSiltBurrowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathBadgerSiltBurrowFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome48FeatureHelper.findGroundY(level, center, cursor, origin.getX(), origin.getY(), origin.getZ());
        if (gy == Integer.MIN_VALUE) return false;
        boolean placed = false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int lgy = Biome48FeatureHelper.findGroundY(level, center, cursor, x, gy + 1, z);
                if (lgy == Integer.MIN_VALUE) continue;
                BlockState st = (dx == 0 && dz == 0)
                        ? Blocks.COARSE_DIRT.defaultBlockState()
                        : (random.nextBoolean() ? Biome48FeatureHelper.greySand() : Biome48FeatureHelper.windScouredLoess());
                placed |= Biome48FeatureHelper.setSupportedDeposit(level, center, new BlockPos(x, lgy, z), st);
            }
        }
        return placed;
    
    }
}
