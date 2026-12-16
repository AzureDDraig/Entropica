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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_solitary_wind_pine}.
 */
public class DustSiltHeathSolitaryWindPineFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathSolitaryWindPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathSolitaryWindPineFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int height = 5 + random.nextInt(2);
        int groundY = Biome46FeatureHelper.findStrictTreeGroundY(
                level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), height + 3);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        int ox = origin.getX();
        int oz = origin.getZ();
        for (int dy = 1; dy <= height; dy++) {
            int lean = dy >= height - 1 ? 1 : 0;
            Biome48FeatureHelper.setBlockSafe(level, center, new BlockPos(ox + lean, groundY + dy, oz),
                    Biome48FeatureHelper.silverPineLog(Direction.Axis.Y));
        }
        // Sparse wind-flagged one-sided leeward (+X) needle tufts
        for (int ly = 3; ly <= height + 1; ly++) {
            int lean = ly >= height - 1 ? 1 : 0;
            for (int dx = 0; dx <= 2; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 2 && dz != 0) continue;
                    if (ly == height + 1 && (dx > 1 || dz != 0)) continue;
                    BlockPos lp = new BlockPos(ox + lean + dx, groundY + ly, oz + dz);
                    if (Biome46FeatureHelper.isDryReplaceable(level.getBlockState(lp))) {
                        Biome48FeatureHelper.setBlockSafe(level, center, lp, Biome48FeatureHelper.heathConiferLeaves(random));
                    }
                }
            }
        }
        return true;
    
    }
}
