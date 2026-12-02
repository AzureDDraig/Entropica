package ddraig.net.entropica.worldgen.feature.biome20;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #20 Feature #12: {@code Dry Alpine Scree Flora & Saxifrage Mosaic}.
 *
 * <p>Scatters hardy cushions of {@code entropica:quartz_saxifrage}, {@code Shielding Bramble} tufts,
 * {@code Wind-Blown Dust Scrub}, {@code Gale Thistle}, and sparse {@code Loose Scree Slabs} across
 * dry gravel, coarse dirt, and fragmented mountain stone.</p>
 */
public class CraggedScreeFloraPatchFeature extends Feature<NoneFeatureConfiguration> {

    public CraggedScreeFloraPatchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        BlockState saxifrage = Biome20FeatureHelper.quartzSaxifrage();
        BlockState bramble = Biome20FeatureHelper.shieldingBramble();
        BlockState dustScrub = Biome20FeatureHelper.windBlownDustScrub();
        BlockState galeThistle = Biome20FeatureHelper.galeThistle();
        BlockState screeSlab = Biome20FeatureHelper.looseScreeSlab(SlabType.BOTTOM);

        int placed = 0;
        int tries = 14 + random.nextInt(8);
        for (int i = 0; i < tries; i++) {
            int dx = random.nextInt(9) - 4;
            int dz = random.nextInt(9) - 4;
            if (dx * dx + dz * dz > 20) {
                continue;
            }
            int wx = cx + dx;
            int wz = cz + dz;
            int gy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, rawOrigin.getY(), wz, 4, 4);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            cursor.set(wx, gy + 1, wz);
            if (!Biome20FeatureHelper.canWrite(level, centerChunk, wx, gy + 1, wz)
                    || !level.getBlockState(cursor).isAir()) {
                continue;
            }

            float roll = random.nextFloat();
            if (roll < 0.44F) {
                if (saxifrage.canSurvive(level, cursor)) {
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + 1, wz, saxifrage);
                    placed++;
                }
            } else if (roll < 0.64F) {
                if (dustScrub.canSurvive(level, cursor)) {
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + 1, wz, dustScrub);
                    placed++;
                }
            } else if (roll < 0.80F) {
                if (galeThistle.canSurvive(level, cursor)) {
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + 1, wz, galeThistle);
                    placed++;
                }
            } else if (roll < 0.92F) {
                if (bramble.canSurvive(level, cursor)) {
                    Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + 1, wz, bramble);
                    placed++;
                }
            } else {
                Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, gy + 1, wz, screeSlab);
                placed++;
            }
        }

        return placed > 0;
    }
}
