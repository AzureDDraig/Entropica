package ddraig.net.entropica.worldgen.feature.biome28;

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
 * Biome #28 Natural Feature #5: Zephyr Ice Couloir ({@code storm_swept_ridges_ice_couloir}).
 * Sloped alpine chute ribbon of {@code Packed Ice}, {@code Blue Ice}, and {@code Zephyr Ice}
 * bordered by natural {@code Andesite} and {@code Stone} talus shoulders.
 */
public class ZephyrIceCouloirFeature extends Feature<NoneFeatureConfiguration> {

    public ZephyrIceCouloirFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int startGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox, origin.getY(), oz, 6, 8);
        if (startGy == Integer.MIN_VALUE || startGy < 106) {
            return false;
        }

        int targetSteps = 7 + random.nextInt(4); // 7..10 blocks along slope
        Direction chuteDir = null;
        int bestSteps = 0;

        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int prevY = startGy;
            int valid = 0;
            for (int s = 0; s < targetSteps; s++) {
                int sx = ox + candidate.getStepX() * s;
                int sz = oz + candidate.getStepZ() * s;
                int sgy = StormRidgeFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, sx, prevY, sz, 2, 3);
                if (sgy == Integer.MIN_VALUE || Math.abs(sgy - prevY) > 3) {
                    break;
                }
                prevY = sgy;
                valid++;
            }
            if (valid > bestSteps) {
                bestSteps = valid;
                chuteDir = candidate;
            }
        }

        if (chuteDir == null || bestSteps < 6) {
            return false;
        }

        Direction sideDir = chuteDir.getClockWise();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState zephyrIce = StormRidgeFloraMosaicFeature.zephyrIce();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState coarseGravel = StormRidgeFloraMosaicFeature.coarseGravel();

        int prevCenterY = startGy;
        int placed = 0;

        for (int s = 0; s < bestSteps; s++) {
            int cx = ox + chuteDir.getStepX() * s;
            int cz = oz + chuteDir.getStepZ() * s;
            int centerGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, cx, prevCenterY, cz, 2, 3);
            if (centerGy == Integer.MIN_VALUE) {
                break;
            }
            prevCenterY = centerGy;

            for (int w = -2; w <= 2; w++) {
                int wx = cx + sideDir.getStepX() * w;
                int wz = cz + sideDir.getStepZ() * w;
                int wgy = StormRidgeFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, wx, centerGy, wz, 3, 4);
                if (wgy == Integer.MIN_VALUE) {
                    continue;
                }

                if (Math.abs(w) <= 1) {
                    // Sunken sloped alpine ice chute ribbon
                    int iceY = Math.min(wgy, centerGy);
                    BlockState chuteIce;
                    if (w == 0) {
                        chuteIce = (random.nextFloat() < 0.55F) ? zephyrIce : blueIce;
                    } else {
                        float roll = random.nextFloat();
                        chuteIce = roll < 0.50F ? packedIce : (roll < 0.80F ? blueIce : zephyrIce);
                    }
                    StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, iceY, wz, packedIce, chuteIce, 5);
                    for (int clearY = iceY + 1; clearY <= wgy + 1; clearY++) {
                        cursor.set(wx, clearY, wz);
                        if (StormRidgeFloraMosaicFeature.isNaturalRidgeGround(level.getBlockState(cursor))
                                || StormRidgeFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                            StormRidgeFloraMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, wx, clearY, wz, Blocks.AIR.defaultBlockState());
                        }
                    }
                    placed++;
                } else {
                    // Natural Andesite & Stone talus shoulders framing both flanks of the couloir
                    int shoulderY = Math.max(wgy, centerGy) + (random.nextFloat() < 0.65F ? 1 : 0);
                    float roll = random.nextFloat();
                    BlockState talus = roll < 0.50F ? andesite : (roll < 0.88F ? stone : coarseGravel);
                    StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, shoulderY, wz, stone, talus, 5);
                    placed++;
                }
            }
        }

        return placed >= 18;
    }
}
