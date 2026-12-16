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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_erratic_boulder}.
 */
public class DustSiltHeathErraticBoulderFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathErraticBoulderFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathErraticBoulderFeature() {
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
        int ox = origin.getX();
        int oz = origin.getZ();
        boolean placed = Biome48FeatureHelper.setBlockSafe(level, center, new BlockPos(ox, gy + 1, oz), Biome48FeatureHelper.overgrownStone());
        int gyE = Biome48FeatureHelper.findGroundY(level, center, cursor, ox + 1, gy + 1, oz);
        if (gyE != Integer.MIN_VALUE) {
            Biome48FeatureHelper.setBlockSafe(level, center, new BlockPos(ox + 1, gyE + 1, oz), Blocks.STONE.defaultBlockState());
        }
        int gyTail = Biome48FeatureHelper.findGroundY(level, center, cursor, ox + 2, gy + 1, oz);
        if (gyTail != Integer.MIN_VALUE) {
            Biome48FeatureHelper.setSupportedDeposit(level, center, new BlockPos(ox + 2, gyTail, oz), Biome48FeatureHelper.greySand());
        }
        return placed;
    
    }
}
