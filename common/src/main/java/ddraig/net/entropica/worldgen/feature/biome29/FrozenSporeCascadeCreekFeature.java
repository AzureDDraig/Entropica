package ddraig.net.entropica.worldgen.feature.biome29;

import com.mojang.serialization.Codec;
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
 * Biome #29 Natural Feature #11: Frozen Spore Cascade Creek ({@code spore_wood_alpine_cascade_creek}).
 * Stepped {@code 6-9} block slope runnel of {@code Spore-Glazed Ice}, {@code Packed Ice},
 * {@code Mossy Cobblestone}, and {@code Gravel} bordered by cushioned {@code Frozen Spore Moss} banks.
 */
public class FrozenSporeCascadeCreekFeature extends Feature<NoneFeatureConfiguration> {

    public FrozenSporeCascadeCreekFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int startGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox, origin.getY(), oz, 5, 10);
        if (startGy == Integer.MIN_VALUE) {
            return false;
        }

        int targetSteps = 6 + random.nextInt(4); // 6..9 stepped blocks along slope
        Direction runnelDir = null;
        int bestSteps = 0;
        int bestDrop = Integer.MIN_VALUE;

        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int prevY = startGy;
            int valid = 0;
            for (int s = 0; s < targetSteps; s++) {
                int sx = ox + candidate.getStepX() * s;
                int sz = oz + candidate.getStepZ() * s;
                int sgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, sx, prevY, sz, 1, 2);
                if (sgy == Integer.MIN_VALUE || sgy > prevY + 1 || prevY - sgy > 2) {
                    break;
                }
                prevY = sgy;
                valid++;
            }
            int drop = startGy - prevY;
            if (valid >= 6 && (valid > bestSteps || (valid == bestSteps && drop > bestDrop))) {
                bestSteps = valid;
                bestDrop = drop;
                runnelDir = candidate;
            }
        }

        if (runnelDir == null || bestSteps < 6) {
            return false;
        }

        Direction perpDir = runnelDir.getClockWise();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState sporeGlazedIce = SporePodTaigaFloraMosaicFeature.sporeGlazedIce();
        BlockState sporeMoss = SporePodTaigaFloraMosaicFeature.frozenSporeMoss();
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();
        BlockState mossCarpet = SporePodTaigaFloraMosaicFeature.frozenSporeMossCarpet();

        int prevCenterY = startGy;
        int placedCells = 0;

        for (int s = 0; s < bestSteps; s++) {
            double meander = 0.55D * Math.sin(s * 0.8D);
            int lateralShift = (int) Math.round(meander);
            int cx = ox + runnelDir.getStepX() * s + perpDir.getStepX() * lateralShift;
            int cz = oz + runnelDir.getStepZ() * s + perpDir.getStepZ() * lateralShift;

            int centerGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, cx, prevCenterY, cz, 1, 2);
            if (centerGy == Integer.MIN_VALUE) {
                break;
            }
            int channelY = Math.min(prevCenterY, centerGy);
            prevCenterY = channelY;

            for (int w = -2; w <= 2; w++) {
                int wx = cx + perpDir.getStepX() * w;
                int wz = cz + perpDir.getStepZ() * w;
                int wgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, wx, channelY, wz, 2, 3);
                if (wgy == Integer.MIN_VALUE) {
                    continue;
                }

                boolean isChannel = (w == 0) || (Math.abs(w) == 1 && (s % 2 == 0) && random.nextFloat() < 0.45F);
                if (isChannel) {
                    int bedY = Math.min(wgy, channelY);
                    BlockState cascadeBed = pickCascadeBedBlock(random, sporeGlazedIce, packedIce, mossyCobble, gravel);
                    SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, bedY, wz, packedIce, cascadeBed, 5);
                    for (int clearY = bedY + 1; clearY <= wgy + 1; clearY++) {
                        cursor.set(wx, clearY, wz);
                        BlockState above = level.getBlockState(cursor);
                        if (SporePodTaigaFloraMosaicFeature.isNaturalAlpineGround(above)
                                || SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(above)) {
                            SporePodTaigaFloraMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, wx, clearY, wz, Blocks.AIR.defaultBlockState());
                        }
                    }
                    placedCells++;
                } else if (Math.abs(w) <= 2) {
                    // Bordering Frozen Spore Moss creek banks (with Mossy Cobblestone & Loam accents)
                    if (Math.abs(w) == 2 && random.nextFloat() < 0.35F) {
                        continue;
                    }
                    int bankY = Math.max(wgy, channelY);
                    float bankRoll = random.nextFloat();
                    BlockState bankCap = bankRoll < 0.68F ? sporeMoss : (bankRoll < 0.86F ? mossyCobble : loam);
                    SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, bankY, wz, stone, bankCap, 5);
                    placedCells++;

                    if (random.nextFloat() < 0.28F) {
                        SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                                level, centerChunk, cursor, wx, bankY + 1, wz, mossCarpet);
                    } else if (random.nextFloat() < 0.16F) {
                        SporePodTaigaFloraMosaicFeature.tryPlaceSingleTaigaFlora(
                                level, centerChunk, cursor, random, wx, bankY + 1, wz,
                                SporePodTaigaFloraMosaicFeature.yellowSporePod(random), false);
                    }
                }
            }
        }

        return placedCells >= 14;
    }

    private BlockState pickCascadeBedBlock(
            RandomSource random,
            BlockState sporeGlazedIce,
            BlockState packedIce,
            BlockState mossyCobble,
            BlockState gravel
    ) {
        float roll = random.nextFloat();
        if (roll < 0.46F) {
            return sporeGlazedIce;
        }
        if (roll < 0.74F) {
            return packedIce;
        }
        return roll < 0.88F ? mossyCobble : gravel;
    }
}
