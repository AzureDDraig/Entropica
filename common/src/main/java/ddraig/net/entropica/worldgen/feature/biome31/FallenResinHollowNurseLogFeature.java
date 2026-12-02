package ddraig.net.entropica.worldgen.feature.biome31;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #31 Natural Feature #6: Fallen Resin-Hollow Nurse Log
 * ({@code amber_pine_vale_fallen_nurse_log}).
 *
 * <p>Horizontal {@code 6-9} block {@code 1x1x1} {@code entropica:amber_pine_log} lying grounded
 * on {@code entropica:resinous_pine_duff} &amp; {@link Blocks#PODZOL}, decorated with
 * {@code entropica:golden_lichen}, {@code entropica:amber_nectar_blossom}, and
 * {@link Blocks#BROWN_MUSHROOM} ({@code 0} stairs, {@code 0} slabs, {@code 0} bricks).</p>
 */
public class FallenResinHollowNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenResinHollowNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int startGroundY = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (startGroundY == Integer.MIN_VALUE || startGroundY <= level.getMinY() + 5) {
            return false;
        }

        int desiredLen = 6 + random.nextInt(4); // 6..9 block horizontal nurse log
        Direction bestDir = null;
        int bestLen = 0;

        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int run = measureGroundedShelf(level, centerChunk, cursor, ox, startGroundY, oz, candidate, desiredLen);
            if (run > bestLen) {
                bestLen = run;
                bestDir = candidate;
            }
        }

        if (bestDir == null || bestLen < 6) {
            return false;
        }

        Direction.Axis horizAxis = bestDir.getAxis();
        BlockState horizLog = TaigaMarginPineBerryMosaicFeature.amberPineLog(horizAxis);
        BlockState rootWood = TaigaMarginPineBerryMosaicFeature.amberPineWood(Direction.Axis.Y);
        BlockState resinHeart = TaigaMarginPineBerryMosaicFeature.amberResinBlock();
        BlockState duff = TaigaMarginPineBerryMosaicFeature.resinousPineDuff();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState blossom = TaigaMarginPineBerryMosaicFeature.amberNectarBlossom();
        BlockState brownMushroom = Blocks.BROWN_MUSHROOM.defaultBlockState();

        Direction leftFlank = bestDir.getCounterClockWise();
        Direction rightFlank = bestDir.getClockWise();
        int hollowIdx = bestLen / 2;

        // 1. Lay grounded Resinous Pine Duff & Podzol bed + horizontal 6..9 block Amber-Pine nurse log
        int[] logYAt = new int[bestLen];
        int prevGy = startGroundY;
        for (int i = 0; i < bestLen; i++) {
            int lx = ox + bestDir.getStepX() * i;
            int lz = oz + bestDir.getStepZ() * i;
            int gy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(level, centerChunk, cursor, lx, prevGy, lz, 1, 1);
            if (gy == Integer.MIN_VALUE) {
                gy = prevGy;
            }
            prevGy = gy;
            logYAt[i] = gy + 1;

            BlockState bedSoil = (i % 2 == 0) ? duff : podzol;
            TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, lx, gy, lz, stone, bedSoil, 4);

            // Place the horizontal 1x1x1 Amber-Pine Log (with a 1-block resin-hollow gap/core at mid-span)
            BlockState logSegment = (i == hollowIdx && random.nextFloat() < 0.45F) ? resinHeart : horizLog;
            TaigaMarginPineBerryMosaicFeature.safeSetBlock(level, centerChunk, cursor, lx, gy + 1, lz, logSegment);

            // Cushion both flanks of the nurse log with Podzol & Resinous Pine Duff
            for (Direction side : new Direction[]{leftFlank, rightFlank}) {
                int sx = lx + side.getStepX();
                int sz = lz + side.getStepZ();
                int sgy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, sx, gy, sz, 1, 2);
                if (sgy != Integer.MIN_VALUE && Math.abs(sgy - gy) <= 1) {
                    // Use Podzol where mushrooms will sprout so Brown Mushrooms survive in full daylight!
                    BlockState flankSoil = ((i + (side == leftFlank ? 0 : 1)) % 3 == 0) ? podzol : duff;
                    TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, sx, sgy, sz, stone, flankSoil, 3);
                    TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(level, centerChunk, cursor, sx, sgy + 1, sz);
                }
            }
        }

        // Small grounded 1x1x1 amber_pine_wood root flare at the butt end (i = 0)
        for (Direction side : new Direction[]{leftFlank, rightFlank}) {
            if (random.nextBoolean()) {
                int rx = ox + side.getStepX();
                int rz = oz + side.getStepZ();
                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, rx, logYAt[0] - 1, rz, stone, duff, 3);
                TaigaMarginPineBerryMosaicFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, rx, logYAt[0], rz, rootWood);
                break;
            }
        }

        // 2. Decorate nurse log with Golden Lichen, Brown Mushrooms, and Amber Nectar Blossoms
        int mushroomsPlaced = 0;
        for (int i = 0; i < bestLen; i++) {
            int lx = ox + bestDir.getStepX() * i;
            int lz = oz + bestDir.getStepZ() * i;
            int ly = logYAt[i];

            // Top of log: alternate Brown Mushroom (when shaded/survivable) and Golden Lichen
            BlockPos topPos = new BlockPos(lx, ly + 1, lz);
            if (i != hollowIdx && random.nextFloat() < 0.35F
                    && level.getBlockState(topPos).isAir()
                    && TaigaMarginPineBerryMosaicFeature.safeCanSurvive(brownMushroom, level, topPos)) {
                level.setBlock(topPos, brownMushroom, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                mushroomsPlaced++;
            } else if (random.nextFloat() < 0.58F) {
                TaigaMarginPineBerryMosaicFeature.tryAttachGoldenLichen(
                        level, centerChunk, cursor, lx, ly + 1, lz, Direction.DOWN);
            }

            // Side faces of log: Golden Lichen clinging to bark + flank Podzol mushrooms & Nectar Blossoms
            for (Direction side : new Direction[]{leftFlank, rightFlank}) {
                int sx = lx + side.getStepX();
                int sz = lz + side.getStepZ();
                int sgy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, sx, ly - 1, sz, 1, 1);
                if (sgy == Integer.MIN_VALUE) {
                    continue;
                }

                if (sgy + 1 == ly && random.nextFloat() < 0.42F) {
                    TaigaMarginPineBerryMosaicFeature.tryAttachGoldenLichen(
                            level, centerChunk, cursor, sx, ly, sz, side.getOpposite());
                } else {
                    float roll = random.nextFloat();
                    if (roll < 0.28F || (mushroomsPlaced == 0 && i == bestLen / 2)) {
                        // Podzol beneath guarantees Brown Mushroom survival even under open sky light 15!
                        TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                                level, centerChunk, cursor, sx, sgy, sz, stone, podzol, 3);
                        BlockPos mPos = new BlockPos(sx, sgy + 1, sz);
                        if (TaigaMarginPineBerryMosaicFeature.isReplaceableAirOrCover(level.getBlockState(mPos))
                                && TaigaMarginPineBerryMosaicFeature.safeCanSurvive(brownMushroom, level, mPos)) {
                            level.setBlock(mPos, brownMushroom, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                            mushroomsPlaced++;
                        }
                    } else if (roll < 0.56F) {
                        TaigaMarginPineBerryMosaicFeature.tryPlaceValeFlora(
                                level, centerChunk, cursor, random, sx, sgy + 1, sz, blossom, true);
                    }
                }
            }
        }

        return true;
    }

    private static int measureGroundedShelf(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int ox, int startGy, int oz, Direction dir, int maxLen
    ) {
        int prevGy = startGy;
        int len = 0;
        for (int i = 0; i < maxLen; i++) {
            int lx = ox + dir.getStepX() * i;
            int lz = oz + dir.getStepZ() * i;
            if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, lx + 1, lz + 1)
                    || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, lx - 1, lz - 1)) {
                break;
            }
            int gy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(level, centerChunk, cursor, lx, prevGy, lz, 1, 1);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - prevGy) > 1 || Math.abs(gy - startGy) > 2) {
                break;
            }
            cursor.set(lx, gy + 1, lz);
            if (!TaigaMarginPineBerryMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                break;
            }
            prevGy = gy;
            len++;
        }
        return len;
    }
}
