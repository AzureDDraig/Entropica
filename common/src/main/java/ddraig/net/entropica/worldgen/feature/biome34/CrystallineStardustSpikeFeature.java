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
 * Biome #34 Feature #3: Crystalline Stardust Spike ({@code astral_valleys_stardust_spike}).
 * Canonical tapered Stardust Crystal spire bursting from an Astral Impactite collar with Stardust Clusters.
 */
public class CrystallineStardustSpikeFeature extends Feature<NoneFeatureConfiguration> {

    public CrystallineStardustSpikeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), 5, 7);
        if (gy == Integer.MIN_VALUE || gy + 12 >= level.getMaxY() - 2) {
            return false;
        }

        BlockState impactite = AstralValleysFeatureHelper.astralImpactite();
        BlockState budding = AstralValleysFeatureHelper.buddingAstralImpactite();
        BlockState crystal = AstralValleysFeatureHelper.stardustCrystalBlock();

        // Impactite basal collar
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq <= 5) {
                    int colH = (distSq <= 2) ? 2 : 1;
                    AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor,
                            origin.getX() + dx, gy, origin.getZ() + dz, impactite, impactite, 4);
                    for (int y = 1; y <= colH; y++) {
                        BlockState b = (random.nextInt(5) == 0) ? budding : impactite;
                        AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, origin.getX() + dx, gy + y, origin.getZ() + dz, b);
                    }
                }
            }
        }

        // Tapered crystalline stardust spire
        int spireH = 6 + random.nextInt(4);
        for (int y = 1; y <= spireH; y++) {
            AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, origin.getX(), gy + y, origin.getZ(), crystal);
            if (y <= spireH - 2) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    if (y <= (spireH / 2) || random.nextBoolean()) {
                        int sx = origin.getX() + dir.getStepX();
                        int sz = origin.getZ() + dir.getStepZ();
                        AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, sx, gy + y, sz, crystal);
                        if (random.nextInt(3) == 0) {
                            int cx = sx + dir.getStepX();
                            int cz = sz + dir.getStepZ();
                            if (AstralValleysFeatureHelper.isWithinWriteWindow(center, cx, cz)) {
                                cursor.set(cx, gy + y, cz);
                                if (level.getBlockState(cursor).isAir()) {
                                    level.setBlock(cursor, AstralValleysFeatureHelper.stardustCrystalCluster(dir), 2);
                                }
                            }
                        }
                    }
                }
            }
        }
        // Crown upward cluster
        cursor.set(origin.getX(), gy + spireH + 1, origin.getZ());
        if (AstralValleysFeatureHelper.isWithinWriteWindow(center, origin.getX(), origin.getZ()) && level.getBlockState(cursor).isAir()) {
            level.setBlock(cursor, AstralValleysFeatureHelper.stardustCrystalCluster(Direction.UP), 2);
        }
        return true;
    }
}
