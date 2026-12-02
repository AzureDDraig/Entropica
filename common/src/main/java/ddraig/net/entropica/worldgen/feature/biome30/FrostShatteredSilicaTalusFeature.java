package ddraig.net.entropica.worldgen.feature.biome30;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.block.EntropicaFloraGroundHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #30 Natural Feature #10: Frost-Shattered Silica Talus ({@code mirage_peaks_silica_talus}).
 * Tumbled alpine scree fan ({@code 4-7} radius) of angular {@code vitreous_stone} boulders,
 * {@code Diorite}, {@code Andesite}, and {@code entropica:coarse_gravel} (always solidly
 * underpinned so loose gravel never collapses into voids, with light snow strictly at {@code Y >= 162}).
 */
public class FrostShatteredSilicaTalusFeature extends Feature<NoneFeatureConfiguration> {

    public FrostShatteredSilicaTalusFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int baseGy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                level, centerChunk, cursor, ox, origin.getY(), oz, 6, 10);
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6) {
            return false;
        }

        int radius = 4 + random.nextInt(4); // 4..7 block scree fan radius
        if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, ox - radius - 1, oz - radius - 1)
                || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, ox + radius + 1, oz + radius + 1)) {
            return false;
        }

        BlockState vitreous = MirageBlossomTaigaCushionFeature.vitreousStone();
        BlockState coarseGravel = MirageBlossomTaigaCushionFeature.coarseGravel();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();

        // Slight downslope fan elongation
        double fanAngle = random.nextDouble() * Math.PI * 2.0D;
        double cosA = Math.cos(fanAngle);
        double sinA = Math.sin(fanAngle);

        int screePlaced = 0;

        // Pass 1: Lay scree apron of Coarse Gravel, Diorite, Andesite & Vitreous Stone clasts
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double along = dx * cosA + dz * sinA;
                double across = -dx * sinA + dz * cosA;
                // Fan widens slightly toward one side like a natural mountain talus cone
                double widthScale = 0.72D + 0.28D * ((along + radius) / (2.0D * radius));
                double norm = (along * along) / (double) (radius * radius)
                        + (across * across) / Math.max(2.0D, (radius * widthScale) * (radius * widthScale));
                if (norm > 1.0D) {
                    continue;
                }
                if (norm > 0.55D && random.nextDouble() > (1.15D - norm) * 1.4D) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;
                int gy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                        level, centerChunk, cursor, wx, baseGy, wz, 5, 6);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 6) {
                    continue;
                }

                cursor.set(wx, gy, wz);
                if (EntropicaFloraGroundHelper.isAnyIce(level.getBlockState(cursor))) {
                    continue;
                }

                float roll = random.nextFloat();
                BlockState screeBlock;
                if (roll < 0.42F) {
                    screeBlock = coarseGravel;
                } else if (roll < 0.66F) {
                    screeBlock = vitreous;
                } else if (roll < 0.84F) {
                    screeBlock = diorite;
                } else {
                    screeBlock = andesite;
                }

                // Always underpin scree (especially falling coarse_gravel!) with solid stone down to bedrock/rock
                MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, gy, wz, stone, screeBlock, 6);
                screePlaced++;

                if (gy + 1 >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y && random.nextFloat() < 0.30F) {
                    MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                            level, centerChunk, cursor, wx, gy + 1, wz);
                }
            }
        }

        if (screePlaced < 8) {
            return false;
        }

        // Pass 2: Tumble 2..4 angular Vitreous Stone & Diorite frost-shattered boulders across the scree fan
        int boulderCount = 2 + random.nextInt(3);
        int innerBound = Math.max(1, radius - 2);
        for (int b = 0; b < boulderCount; b++) {
            int bdx = (b == 0) ? 0 : (random.nextInt(innerBound * 2 + 1) - innerBound);
            int bdz = (b == 0) ? 0 : (random.nextInt(innerBound * 2 + 1) - innerBound);
            int bx = ox + bdx;
            int bz = oz + bdz;
            int bgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor, bx, baseGy, bz, 5, 6);
            if (bgy == Integer.MIN_VALUE) {
                continue;
            }

            int bHeight = 1 + random.nextInt(2); // 1..2 blocks proud of scree slope
            for (int rx = -1; rx <= 1; rx++) {
                for (int rz = -1; rz <= 1; rz++) {
                    if (Math.abs(rx) == 1 && Math.abs(rz) == 1 && random.nextFloat() < 0.60F) {
                        continue;
                    }
                    if ((rx != 0 || rz != 0) && random.nextFloat() < 0.30F) {
                        continue;
                    }
                    int cxPos = bx + rx;
                    int czPos = bz + rz;
                    int cgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                            level, centerChunk, cursor, cxPos, bgy, czPos, 2, 3);
                    if (cgy == Integer.MIN_VALUE || Math.abs(cgy - bgy) > 2) {
                        continue;
                    }

                    int localTop = cgy + ((rx == 0 && rz == 0) ? bHeight : 1);
                    MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, cxPos, cgy, czPos, stone, diorite, 5);
                    for (int y = cgy + 1; y <= localTop; y++) {
                        BlockState boulderMat = random.nextFloat() < 0.62F
                                ? vitreous
                                : (random.nextBoolean() ? diorite : andesite);
                        MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                                level, centerChunk, cursor, cxPos, y, czPos, boulderMat);
                    }
                    if (localTop + 1 >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y
                            && random.nextFloat() < 0.42F) {
                        MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                                level, centerChunk, cursor, cxPos, localTop + 1, czPos);
                    }
                }
            }
        }

        return true;
    }
}
