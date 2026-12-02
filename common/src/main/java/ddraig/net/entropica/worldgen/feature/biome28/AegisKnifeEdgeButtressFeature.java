package ddraig.net.entropica.worldgen.feature.biome28;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #28 Natural Feature #3: Aegis Knife-Edge Buttress ({@code storm_swept_ridges_aegis_buttress}).
 * Steep layered storm-rock rib ({@code 6-11} blocks tall, tapered to a razor crest) of
 * {@code Stone}, {@code Andesite}, {@code Tuff}, and {@code Aegis-Plated Stone}.
 */
public class AegisKnifeEdgeButtressFeature extends Feature<NoneFeatureConfiguration> {

    public AegisKnifeEdgeButtressFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int gy = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 8, 10);
        if (gy == Integer.MIN_VALUE || gy < 104) {
            return false;
        }

        Direction strikeDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction perpDir = strikeDir.getClockWise();
        int halfLen = 3 + random.nextInt(2); // 7..9 block total spine length
        int peakHeight = 6 + random.nextInt(6); // 6..11 blocks tall

        int endGy1 = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor,
                cx - strikeDir.getStepX() * halfLen, gy, cz - strikeDir.getStepZ() * halfLen, 5, 7);
        int endGy2 = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor,
                cx + strikeDir.getStepX() * halfLen, gy, cz + strikeDir.getStepZ() * halfLen, 5, 7);
        if (endGy1 == Integer.MIN_VALUE || endGy2 == Integer.MIN_VALUE) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState aegisStone = StormRidgeFloraMosaicFeature.aegisPlatedStone();

        int placed = 0;
        for (int s = -halfLen; s <= halfLen; s++) {
            double spineNorm = Math.abs(s) / (double) (halfLen + 0.6D);
            int localPeakH = Math.max(2, Mth.floor(peakHeight * (1.0D - spineNorm * spineNorm * 0.75D)));
            int spineX = cx + strikeDir.getStepX() * s;
            int spineZ = cz + strikeDir.getStepZ() * s;
            int spineGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, spineX, gy, spineZ, 5, 7);
            if (spineGy == Integer.MIN_VALUE) {
                continue;
            }

            for (int t = -1; t <= 1; t++) {
                int x = spineX + perpDir.getStepX() * t;
                int z = spineZ + perpDir.getStepZ() * t;
                int colGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, x, spineGy, z, 4, 6);
                if (colGy == Integer.MIN_VALUE) {
                    continue;
                }

                // Taper flanks sharply so upper half forms a 1-block knife-edge crest (t == 0)
                int colHeight = (t == 0) ? localPeakH : Math.max(1, localPeakH / 2 - (Math.abs(s) == halfLen ? 1 : 0));

                // Anchor foundation deep into natural slope so no buttress block ever floats
                StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, colGy, z, stone, andesite, 7);

                for (int h = 1; h <= colHeight; h++) {
                    int y = colGy + h;
                    int band = Math.floorMod(h + s, 4);
                    BlockState layerState;
                    if (h >= colHeight - 1 && t == 0) {
                        layerState = (random.nextFloat() < 0.70F) ? aegisStone : andesite;
                    } else if (band == 0) {
                        layerState = aegisStone;
                    } else if (band == 1) {
                        layerState = andesite;
                    } else if (band == 2) {
                        layerState = tuff;
                    } else {
                        layerState = stone;
                    }
                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, x, y, z, layerState);
                    placed++;
                }
            }
        }

        return placed >= 20;
    }
}
