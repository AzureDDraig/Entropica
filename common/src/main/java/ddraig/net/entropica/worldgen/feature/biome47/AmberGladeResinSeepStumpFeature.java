package ddraig.net.entropica.worldgen.feature.biome47;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #47 Feature #8: Ancient Resin-Seep Amber-Wood Stump ({@code amber_glade_resin_seep_stump}).
 */
public class AmberGladeResinSeepStumpFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeResinSeepStumpFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeResinSeepStumpFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome47FeatureHelper.findGroundY(level, center, cursor, origin.getX(), origin.getY(), origin.getZ());
        if (gy == Integer.MIN_VALUE) {
            return false;
        }
        BlockPos core = new BlockPos(origin.getX(), gy + 1, origin.getZ());
        Biome47FeatureHelper.setBlockSafe(level, center, core, Biome47FeatureHelper.amberResinBlock());
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sx = origin.getX() + dir.getStepX();
            int sz = origin.getZ() + dir.getStepZ();
            int sgy = Biome47FeatureHelper.findGroundY(level, center, cursor, sx, gy, sz);
            if (sgy != Integer.MIN_VALUE && Math.abs(sgy - gy) <= 1) {
                BlockPos rim = new BlockPos(sx, sgy + 1, sz);
                Biome47FeatureHelper.setBlockSafe(level, center, rim, Biome47FeatureHelper.amberLog(Direction.Axis.Y));
                if (random.nextBoolean() && level.getBlockState(rim.above()).isAir()) {
                    Biome47FeatureHelper.setBlockSafe(level, center, rim.above(), Biome47FeatureHelper.vitaeMossSlab());
                }
            }
        }
        return true;
    }
}
