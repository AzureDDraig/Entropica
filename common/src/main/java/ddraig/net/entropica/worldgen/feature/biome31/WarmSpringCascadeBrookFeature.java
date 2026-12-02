package ddraig.net.entropica.worldgen.feature.biome31;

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
 * Biome #31 Natural Feature #8: Warm Spring Cascade Brook
 * ({@code amber_pine_vale_warm_cascade_brook}).
 *
 * <p>Stepped {@code 1x1x1} {@link Blocks#STONE}, {@link Blocks#TUFF}, and glowing
 * {@code entropica:vitae_spring_stone} cascading warm {@link Blocks#WATER} channel
 * cutting a thawed strip through snow-dusted {@link Blocks#PODZOL} banks
 * ({@code 0} stairs, {@code 0} slabs, {@code 0} bricks).</p>
 */
public class WarmSpringCascadeBrookFeature extends Feature<NoneFeatureConfiguration> {

    public WarmSpringCascadeBrookFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int headGy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (headGy == Integer.MIN_VALUE || headGy <= level.getMinY() + 8 || headGy + 8 >= level.getMaxY() - 1) {
            return false;
        }

        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox - 10, oz - 10)
                || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox + 10, oz + 10)) {
            return false;
        }

        // Choose whichever cardinal direction slopes naturally downward (or is gently level) over 7 blocks
        Direction flowDir = null;
        int footGy = Integer.MIN_VALUE;
        int bestDrop = -99;

        for (Direction cand : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int endX = ox + cand.getStepX() * 7;
            int endZ = oz + cand.getStepZ() * 7;
            int egy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, endX, headGy, endZ, 2, 5);
            if (egy == Integer.MIN_VALUE) {
                continue;
            }
            int drop = headGy - egy;
            if (drop >= -1 && drop <= 4 && drop > bestDrop) {
                // Verify terrain just past the catch pool does not drop off a cliff
                int beyondY = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, endX + cand.getStepX() * 2, egy, endZ + cand.getStepZ() * 2, 2, 3);
                if (beyondY != Integer.MIN_VALUE && beyondY >= egy - 1) {
                    bestDrop = drop;
                    flowDir = cand;
                    footGy = egy;
                }
            }
        }

        if (flowDir == null) {
            return false;
        }

        Direction sideDir = flowDir.getClockWise();
        Direction backDir = flowDir.getOpposite();

        // Stepped profile: 2 gentle 1x1x1 rock steps descending from springhead (stepY0) down to catch basin (catchY)
        int catchY = Math.min(headGy, footGy);
        int midY = catchY + 1;
        int topY = catchY + 2;

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState springStone = TaigaMarginPineBerryMosaicFeature.vitaeSpringStone();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState sundew = TaigaMarginPineBerryMosaicFeature.amberSundew();
        BlockState blossom = TaigaMarginPineBerryMosaicFeature.amberNectarBlossom();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Build 100% sealed stepped rock trough & snow-dusted Podzol outer banks BEFORE placing water!
        //    Steps along s = -1 (headwall) .. 8 (sealed toe):
        //    s = -1      : 2-block high Tuff/Stone/Vitae springhead rock backstop
        //    s = 0..1    : Upper springhead shelf at topY
        //    s = 2..4    : Middle cascade step at midY
        //    s = 5..7    : Lower catch pool basin at catchY (width lat = -1..+1)
        //    s = 8       : Solid sealed catch-pool dam rim at catchY
        for (int s = -1; s <= 8; s++) {
            int tierY = (s <= 1) ? topY : (s <= 4 ? midY : catchY);
            int waterHalfW = (s >= 5 && s <= 7) ? 1 : 0;

            for (int lat = -3; lat <= 3; lat++) {
                int wx = ox + flowDir.getStepX() * s + sideDir.getStepX() * lat;
                int wz = oz + flowDir.getStepZ() * s + sideDir.getStepZ() * lat;

                boolean isWaterSlot = (s >= 0 && s <= 7) && Math.abs(lat) <= waterHalfW;
                boolean isInnerRim = !isWaterSlot && Math.abs(lat) <= waterHalfW + 1 && s >= -1 && s <= 8;

                if (isWaterSlot) {
                    BlockState bedRock = (s == 0 || s == 3 || s == 6 || random.nextFloat() < 0.65F)
                            ? springStone
                            : (random.nextBoolean() ? tuff : stone);
                    TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, tierY - 1, wz, stone, bedRock, 6);
                    // Temporary solid seal block during Pass 1
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, tierY, wz, tuff);
                    for (int ch = 1; ch <= 4; ch++) {
                        TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, tierY + ch, wz, air);
                    }
                } else if (isInnerRim) {
                    int rimTopY = (s == -1 && Math.abs(lat) <= 1) ? (topY + 1) : tierY;
                    BlockState rimBlock;
                    if (s == -1) {
                        rimBlock = (lat == 0) ? springStone : tuff;
                    } else if (Math.abs(lat) == waterHalfW + 1 && s <= 4) {
                        rimBlock = ((s + lat) & 1) == 0 ? tuff : (random.nextFloat() < 0.45F ? springStone : stone);
                    } else {
                        rimBlock = random.nextFloat() < 0.65F ? podzol : tuff;
                    }
                    TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, rimTopY, wz, stone, rimBlock, 6);
                    // Ensure upper step sidewalls seal the drop transition cleanly
                    if (s == 2 && Math.abs(lat) == 1) {
                        TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, topY, wz, tuff);
                    } else if (s == 5 && Math.abs(lat) == 2) {
                        TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, midY, wz, stone);
                    }
                    for (int ch = 1; ch <= 3; ch++) {
                        cursor.set(wx, rimTopY + ch, wz);
                        BlockState above = level.getBlockState(cursor);
                        if (!above.isAir()
                                && (TaigaMarginPineBerryMosaicFeature.isNaturalValeGround(above)
                                || TaigaMarginPineBerryMosaicFeature.isReplaceableAirOrCover(above))) {
                            TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, wx, rimTopY + ch, wz, air);
                        }
                    }
                } else {
                    // Outer snow-dusted Podzol banks flanking the warm thawed brook strip
                    int bankGy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                            level, centerChunk, cursor, wx, tierY, wz, 2, 3);
                    if (bankGy != Integer.MIN_VALUE) {
                        TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                                level, centerChunk, cursor, wx, bankGy, wz, stone, podzol, 4);
                        TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(
                                level, centerChunk, cursor, wx, bankGy + 1, wz);
                        if (random.nextFloat() < 0.62F) {
                            TaigaMarginPineBerryMosaicFeature.tryDustSnowLayer(
                                    level, centerChunk, cursor, wx, bankGy + 1, wz);
                        }
                    }
                }
            }
        }

        // Backstop behind headwall (s = -2, lat = -1..+1) so the upper spring source is 100% enclosed
        for (int lat = -1; lat <= 1; lat++) {
            int bx = ox + backDir.getStepX() * 2 + sideDir.getStepX() * lat;
            int bz = oz + backDir.getStepZ() * 2 + sideDir.getStepZ() * lat;
            TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, bx, topY, bz, stone, tuff, 6);
        }

        // 2. Place warm cascading water from the catch pool up to the springhead & schedule fluid tick
        for (int s = 7; s >= 0; s--) {
            int tierY = (s <= 1) ? topY : (s <= 4 ? midY : catchY);
            int waterHalfW = (s >= 5) ? 1 : 0;
            for (int lat = -waterHalfW; lat <= waterHalfW; lat++) {
                int wx = ox + flowDir.getStepX() * s + sideDir.getStepX() * lat;
                int wz = oz + flowDir.getStepZ() * s + sideDir.getStepZ() * lat;
                TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, wx, tierY, wz, water);
                if (s == 0 || s == 2) {
                    BlockPos cascadePos = new BlockPos(wx, tierY, wz);
                    level.scheduleTick(cascadePos, net.minecraft.world.level.material.Fluids.WATER, 1);
                }
            }
        }

        // 3. Dot the warm thawed inner rim with 2..3 Amber Sundew / Amber Nectar Blossoms
        for (int s = 1; s <= 7; s += 2) {
            int tierY = (s <= 1) ? topY : (s <= 4 ? midY : catchY);
            int rimLat = (s >= 5 ? 2 : 1) * (random.nextBoolean() ? 1 : -1);
            int fx = ox + flowDir.getStepX() * s + sideDir.getStepX() * rimLat;
            int fz = oz + flowDir.getStepZ() * s + sideDir.getStepZ() * rimLat;
            if (random.nextFloat() < 0.55F) {
                BlockState fl = random.nextBoolean() ? sundew : blossom;
                TaigaMarginPineBerryMosaicFeature.tryPlaceValeFlora(
                        level, centerChunk, cursor, random, fx, tierY + 1, fz, fl, true);
            }
        }

        return true;
    }
}
