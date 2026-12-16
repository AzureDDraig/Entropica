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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_gravel_scree_pan}.
 */
public class DustSiltHeathGravelScreePanFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathGravelScreePanFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathGravelScreePanFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int rad = 2 + random.nextInt(2);
        boolean placed = false;
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                if (dx * dx + dz * dz > rad * rad + 1) continue;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int gy = Biome48FeatureHelper.findGroundY(level, center, cursor, x, origin.getY(), z);
                if (gy == Integer.MIN_VALUE) continue;
                BlockState st = (dx + dz) % 3 == 0
                        ? Blocks.COARSE_DIRT.defaultBlockState()
                        : (random.nextBoolean() ? Biome48FeatureHelper.coarseGravel() : Blocks.GRAVEL.defaultBlockState());
                placed |= Biome48FeatureHelper.setSupportedDeposit(level, center, new BlockPos(x, gy, z), st);
            }
        }
        return placed;
    
    }
}
