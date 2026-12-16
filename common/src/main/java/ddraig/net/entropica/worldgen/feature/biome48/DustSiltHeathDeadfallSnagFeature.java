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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_deadfall_snag}.
 */
public class DustSiltHeathDeadfallSnagFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathDeadfallSnagFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathDeadfallSnagFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        boolean alongX = random.nextBoolean();
        int len = 3 + random.nextInt(2);
        int gy0 = Biome48FeatureHelper.findGroundY(level, center, cursor, origin.getX(), origin.getY(), origin.getZ());
        if (gy0 == Integer.MIN_VALUE) return false;
        boolean placed = false;
        Direction.Axis axis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        for (int i = 0; i < len; i++) {
            int x = origin.getX() + (alongX ? i - 1 : 0);
            int z = origin.getZ() + (alongX ? 0 : i - 1);
            int gy = Biome48FeatureHelper.findGroundY(level, center, cursor, x, gy0 + 1, z);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - gy0) > 1) continue;
            placed |= Biome48FeatureHelper.setBlockSafe(level, center, new BlockPos(x, gy + 1, z), Biome48FeatureHelper.silverPineLog(axis));
            if (i == len - 1) {
                int sx = x + 1;
                int sgy = Biome48FeatureHelper.findGroundY(level, center, cursor, sx, gy + 1, z);
                if (sgy != Integer.MIN_VALUE) {
                    Biome48FeatureHelper.setSupportedDeposit(level, center, new BlockPos(sx, sgy, z), Biome48FeatureHelper.greySand());
                }
            }
        }
        return placed;
    
    }
}
