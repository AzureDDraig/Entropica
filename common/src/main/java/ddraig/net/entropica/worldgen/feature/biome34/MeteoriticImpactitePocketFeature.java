package ddraig.net.entropica.worldgen.feature.biome34;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #34 Feature #8: Meteoritic Impactite Pocket ({@code astral_valleys_impactite_pocket}).
 * Pure-cube Astral Impactite & Budding Astral Impactite crater pocket growing Stardust Crystal Clusters.
 */
public class MeteoriticImpactitePocketFeature extends Feature<NoneFeatureConfiguration> {

    public MeteoriticImpactitePocketFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), 4, 6);
        if (gy == Integer.MIN_VALUE) {
            return false;
        }

        BlockState impactite = AstralValleysFeatureHelper.astralImpactite();
        BlockState budding = AstralValleysFeatureHelper.buddingAstralImpactite();
        BlockState upCluster = AstralValleysFeatureHelper.stardustCrystalCluster(Direction.UP);

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int distSq = dx * dx + dz * dz;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                if (distSq <= 4) {
                    BlockState floor = (distSq == 0 || random.nextInt(3) == 0) ? budding : impactite;
                    AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, x, gy, z, impactite, floor, 3);
                    if (random.nextInt(3) == 0 && AstralValleysFeatureHelper.isWithinWriteWindow(center, x, z)) {
                        cursor.set(x, gy + 1, z);
                        if (level.getBlockState(cursor).isAir()) {
                            level.setBlock(cursor, upCluster, 2);
                        }
                    }
                } else if (distSq <= 10) {
                    int rimH = 1 + (random.nextInt(3) == 0 ? 1 : 0);
                    AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, x, gy, z, impactite, impactite, 3);
                    for (int y = 1; y <= rimH; y++) {
                        AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, x, gy + y, z, impactite);
                    }
                }
            }
        }
        return true;
    }
}
