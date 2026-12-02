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
 * Biome #31 Natural Feature #11: Gnarled Amber-Root Den
 * ({@code amber_pine_vale_gnarled_root_den}).
 *
 * <p>Sheltered walk-in hollow formed by arched {@code 1x1x1} full-cube
 * {@code entropica:amber_pine_wood} and {@code entropica:amber_pine_log} roots
 * ({@code 0} stairs, {@code 0} slabs, {@code 0} bricks) carpeted inside with
 * {@code entropica:silver_needle_carpet} and {@code entropica:resinous_pine_duff}.</p>
 */
public class GnarledAmberRootDenFeature extends Feature<NoneFeatureConfiguration> {

    public GnarledAmberRootDenFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6 || baseGy + 9 >= level.getMaxY() - 1) {
            return false;
        }

        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox - 5, oz - 5)
                || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox + 5, oz + 5)) {
            return false;
        }

        // Verify gentle terrain across the 7x7 root-mound footprint and select a clear walk-in front direction
        Direction frontDir = null;
        for (Direction cand : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            boolean ok = true;
            for (int dx = -2; dx <= 2 && ok; dx += 2) {
                for (int dz = -2; dz <= 2 && ok; dz += 2) {
                    int gy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                            level, centerChunk, cursor, ox + dx, baseGy, oz + dz, 2, 3);
                    if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 2) {
                        ok = false;
                    }
                }
            }
            if (!ok) {
                continue;
            }
            int fx = ox + cand.getStepX() * 3;
            int fz = oz + cand.getStepZ() * 3;
            int fgy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, fx, baseGy, fz, 2, 2);
            if (fgy != Integer.MIN_VALUE && Math.abs(fgy - baseGy) <= 1) {
                frontDir = cand;
                break;
            }
        }

        if (frontDir == null) {
            return false;
        }

        for (int dy = 1; dy <= 5; dy++) {
            cursor.set(ox, baseGy + dy, oz);
            if (!TaigaMarginPineBerryMosaicFeature.isCanopyOrCoverPassThrough(level.getBlockState(cursor))) {
                return false;
            }
        }

        Direction backDir = frontDir.getOpposite();
        Direction sideDir = frontDir.getClockWise();

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState duff = TaigaMarginPineBerryMosaicFeature.resinousPineDuff();
        BlockState needleCarpet = TaigaMarginPineBerryMosaicFeature.silverNeedleCarpet();
        BlockState woodY = TaigaMarginPineBerryMosaicFeature.amberPineWood(Direction.Axis.Y);
        BlockState woodSide = TaigaMarginPineBerryMosaicFeature.amberPineWood(sideDir.getAxis());
        BlockState woodDepth = TaigaMarginPineBerryMosaicFeature.amberPineWood(frontDir.getAxis());
        BlockState logY = TaigaMarginPineBerryMosaicFeature.amberPineLog(Direction.Axis.Y);
        BlockState air = Blocks.AIR.defaultBlockState();

        // Local coordinates:
        // depth = -2 (front entrance arch) .. +2 (back root wall)
        // lat   = -2 (left root rib) .. +2 (right root rib)

        // 1. Lay grounded Resinous Pine Duff & Podzol floor across the den & entrance apron
        for (int depth = -3; depth <= 2; depth++) {
            for (int lat = -2; lat <= 2; lat++) {
                int wx = ox + backDir.getStepX() * depth + sideDir.getStepX() * lat;
                int wz = oz + backDir.getStepZ() * depth + sideDir.getStepZ() * lat;
                BlockState floorMat = (Math.abs(lat) <= 1 && depth >= -2 && depth <= 1)
                        ? duff
                        : (random.nextFloat() < 0.65F ? duff : podzol);
                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, baseGy, wz, stone, floorMat, 5);
                for (int dy = 1; dy <= 3; dy++) {
                    if (Math.abs(lat) <= 1 && depth >= -3 && depth <= 1 && (dy <= 2 || (dy == 3 && depth >= -1 && depth <= 0))) {
                        TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, baseGy + dy, wz, air);
                    }
                }
            }
        }

        // 2. Build pure 1x1x1 arched Amber-Pine Wood & Amber-Pine Log root walls (U-shell + front arch)
        for (int depth = -2; depth <= 2; depth++) {
            for (int lat = -2; lat <= 2; lat++) {
                boolean sideWall = Math.abs(lat) == 2;
                boolean backWall = depth == 2;
                boolean frontJamb = depth == -2 && Math.abs(lat) == 2;

                if (!sideWall && !backWall) {
                    continue;
                }
                // Taper front corners slightly at dy = 3 for a natural root-mound silhouette
                int maxWallDy = (frontJamb) ? 2 : 2;
                int wx = ox + backDir.getStepX() * depth + sideDir.getStepX() * lat;
                int wz = oz + backDir.getStepZ() * depth + sideDir.getStepZ() * lat;

                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, baseGy, wz, stone, woodY, 5);
                for (int dy = 1; dy <= maxWallDy; dy++) {
                    BlockState rootMat = (dy == 1 && (depth == 0 || lat == 0)) ? logY : woodY;
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, baseGy + dy, wz, rootMat);
                }
            }
        }

        // 3. Arched 1x1x1 root-crown canopy at dy = 3..4 + ancient weathered stump remnant on top
        for (int depth = -2; depth <= 2; depth++) {
            for (int lat = -2; lat <= 2; lat++) {
                double norm = (depth * depth) / 5.2D + (lat * lat) / 5.2D;
                if (norm > 1.05D) {
                    continue;
                }
                int wx = ox + backDir.getStepX() * depth + sideDir.getStepX() * lat;
                int wz = oz + backDir.getStepZ() * depth + sideDir.getStepZ() * lat;

                // Keep central interior dome (depth = -1..0, lat = 0) vaulted up to dy = 3 air, roofed at dy = 4!
                if (lat == 0 && (depth == -1 || depth == 0)) {
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, baseGy + 4, wz, woodDepth);
                    continue;
                }

                BlockState archBlock = (depth == -2) ? woodSide : ((Math.abs(lat) == 2) ? woodDepth : woodY);
                TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, wx, baseGy + 3, wz, archBlock);

                if (Math.abs(depth) <= 1 && Math.abs(lat) <= 1) {
                    BlockState capState = (depth >= 0 && lat >= 0) ? logY : (random.nextBoolean() ? woodY : duff);
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, baseGy + 4, wz, capState);
                }
            }
        }

        // Short ancient broken 1x1x1 Amber-Pine Log stump stub crowning the root mound (dy = 5)
        TaigaMarginPineBerryMosaicFeature.safeSetBlock(level, centerChunk, cursor, ox, baseGy + 5, oz, logY);
        int backStubX = ox + backDir.getStepX();
        int backStubZ = oz + backDir.getStepZ();
        TaigaMarginPineBerryMosaicFeature.safeSetBlock(level, centerChunk, cursor, backStubX, baseGy + 5, backStubZ, woodY);

        // 4. Sprawling grounded outer root toes anchoring the mound into the forest floor
        int[][] outerToes = {{-3, -1}, {-3, 1}, {3, -1}, {3, 1}, {0, 3}};
        for (int[] toe : outerToes) {
            int tx = ox + sideDir.getStepX() * toe[0] + backDir.getStepX() * toe[1];
            int tz = oz + sideDir.getStepZ() * toe[0] + backDir.getStepZ() * toe[1];
            int tgy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, tx, baseGy, tz, 2, 2);
            if (tgy != Integer.MIN_VALUE && Math.abs(tgy - baseGy) <= 1) {
                BlockState axisRoot = (toe[0] != 0) ? woodSide : woodDepth;
                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, tx, tgy, tz, stone, duff, 4);
                TaigaMarginPineBerryMosaicFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, tx, tgy + 1, tz, axisRoot);
            }
        }

        // 5. Carpet the sheltered walk-in hollow floor with Silver Needle Carpet over Resinous Pine Duff
        for (int depth = -2; depth <= 1; depth++) {
            for (int lat = -1; lat <= 1; lat++) {
                if (depth == -2 && Math.abs(lat) == 1 && random.nextBoolean()) {
                    continue;
                }
                int cx = ox + backDir.getStepX() * depth + sideDir.getStepX() * lat;
                int cz = oz + backDir.getStepZ() * depth + sideDir.getStepZ() * lat;
                TaigaMarginPineBerryMosaicFeature.tryPlaceNeedleCarpet(
                        level, centerChunk, cursor, cx, baseGy + 1, cz, needleCarpet);
            }
        }

        return true;
    }
}
