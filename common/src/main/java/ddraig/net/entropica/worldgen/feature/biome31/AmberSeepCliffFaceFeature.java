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
 * Biome #31 Natural Feature #7: Amber-Seep Cliff Face
 * ({@code amber_pine_vale_amber_seep_cliff_face}).
 *
 * <p>Embeds vertical {@code 1x1x1} streaks of {@code entropica:amber_resin_block} and
 * {@code entropica:seeping_pine_pitch} framed by {@link Blocks#GRANITE}, {@link Blocks#ANDESITE},
 * and {@link Blocks#TUFF} into steep valley rock slopes — or raises a rugged {@code 1x1x1}
 * cliff-face escarpment where gentler slopes occur ({@code 0} stairs, {@code 0} slabs, {@code 0} bricks).</p>
 */
public class AmberSeepCliffFaceFeature extends Feature<NoneFeatureConfiguration> {

    public AmberSeepCliffFaceFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int oy = origin.getY();
        int oz = origin.getZ();

        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox - 6, oz - 6)
                || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox + 6, oz + 6)) {
            return false;
        }

        // First scan for an existing steep valley rock wall near origin
        if (tryEmbedIntoNaturalCliffWall(level, centerChunk, cursor, random, ox, oy, oz)) {
            return true;
        }

        // Fallback on gentler valley slopes: build a grounded 1x1x1 Granite/Andesite/Tuff cliff-face outcrop
        return buildRuggedSeepCliffOutcrop(level, centerChunk, cursor, random, ox, oy, oz);
    }

    private static boolean tryEmbedIntoNaturalCliffWall(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            RandomSource random, int ox, int oy, int oz
    ) {
        BlockState granite = Blocks.GRANITE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState amberResin = TaigaMarginPineBerryMosaicFeature.amberResinBlock();
        BlockState seepingPitch = TaigaMarginPineBerryMosaicFeature.seepingPinePitch();

        for (Direction intoWall : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            Direction side = intoWall.getClockWise();
            for (int fwd = -2; fwd <= 3; fwd++) {
                int baseWallX = ox + intoWall.getStepX() * fwd;
                int baseWallZ = oz + intoWall.getStepZ() * fwd;
                int airX = baseWallX - intoWall.getStepX();
                int airZ = baseWallZ - intoWall.getStepZ();

                int toeY = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, airX, oy, airZ, 5, 8);
                if (toeY == Integer.MIN_VALUE || toeY + 7 >= level.getMaxY() - 1) {
                    continue;
                }

                // Check if at least 4 vertical blocks of solid natural wall rise behind (airX, toeY + 1..4, airZ)
                int solidRise = 0;
                for (int dy = 1; dy <= 5; dy++) {
                    cursor.set(baseWallX, toeY + dy, baseWallZ);
                    if (TaigaMarginPineBerryMosaicFeature.isNaturalValeGround(level.getBlockState(cursor))) {
                        solidRise++;
                    }
                }
                if (solidRise < 4) {
                    continue;
                }

                int streaksPlaced = 0;
                for (int lat = -3; lat <= 3; lat++) {
                    int wx = baseWallX + side.getStepX() * lat;
                    int wz = baseWallZ + side.getStepZ() * lat;
                    int ax = airX + side.getStepX() * lat;
                    int az = airZ + side.getStepZ() * lat;
                    int streakH = 3 + random.nextInt(4); // 3..6 blocks tall

                    boolean isSeamCol = (lat == -1 || lat == 1 || (lat == 0 && random.nextBoolean()));
                    for (int dy = 0; dy <= streakH; dy++) {
                        cursor.set(wx, toeY + dy, wz);
                        if (!TaigaMarginPineBerryMosaicFeature.isNaturalValeGround(level.getBlockState(cursor))) {
                            continue;
                        }
                        BlockState frameRock = pickCliffRock(random, granite, andesite, tuff);
                        if (isSeamCol && dy >= 1 && dy <= streakH - 1) {
                            BlockState seepBlock = (dy == 1 || (dy == 2 && random.nextFloat() < 0.45F))
                                    ? seepingPitch
                                    : amberResin;
                            TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, wx, toeY + dy, wz, seepBlock);
                            streaksPlaced++;
                        } else {
                            TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                    level, centerChunk, cursor, wx, toeY + dy, wz, frameRock);
                        }
                    }

                    if (isSeamCol) {
                        int agy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                                level, centerChunk, cursor, ax, toeY, az, 2, 2);
                        if (agy != Integer.MIN_VALUE) {
                            TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                                    level, centerChunk, cursor, ax, agy, az,
                                    Blocks.STONE.defaultBlockState(), seepingPitch, 3);
                            TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(
                                    level, centerChunk, cursor, ax, agy + 1, az);
                        }
                    }
                }

                if (streaksPlaced >= 4) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean buildRuggedSeepCliffOutcrop(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            RandomSource random, int ox, int oy, int oz
    ) {
        int baseGy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox, oy, oz, 5, 8);
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6 || baseGy + 10 >= level.getMaxY() - 1) {
            return false;
        }

        Direction faceDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction backDir = faceDir.getOpposite();
        Direction sideDir = faceDir.getClockWise();

        // Check slope stability across the 7x4 escarpment footprint
        for (int lat = -3; lat <= 3; lat += 3) {
            int gy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    ox + sideDir.getStepX() * lat, baseGy, oz + sideDir.getStepZ() * lat, 3, 4);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 4) {
                return false;
            }
        }

        BlockState granite = Blocks.GRANITE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState duff = TaigaMarginPineBerryMosaicFeature.resinousPineDuff();
        BlockState amberResin = TaigaMarginPineBerryMosaicFeature.amberResinBlock();
        BlockState seepingPitch = TaigaMarginPineBerryMosaicFeature.seepingPinePitch();

        int crestHeight = 5 + random.nextInt(3); // 5..7 blocks tall sheer cliff face

        for (int lat = -3; lat <= 3; lat++) {
            int colMaxH = Math.max(3, crestHeight - (Math.abs(lat) == 3 ? 2 : (Math.abs(lat) == 2 ? 1 : 0)));
            boolean resinSeam = (lat == -1 || lat == 1);

            for (int depth = 0; depth <= 2; depth++) {
                int wx = ox + sideDir.getStepX() * lat + backDir.getStepX() * depth;
                int wz = oz + sideDir.getStepZ() * lat + backDir.getStepZ() * depth;
                int tierTop = (depth == 2) ? Math.max(2, colMaxH - 2) : colMaxH;

                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, baseGy, wz,
                        stone, pickCliffRock(random, granite, andesite, tuff), 5);

                for (int dy = 1; dy <= tierTop; dy++) {
                    BlockState blockState;
                    if (depth == 0 && resinSeam && dy <= colMaxH - 1) {
                        blockState = (dy == 1 || (dy == 2 && random.nextBoolean())) ? seepingPitch : amberResin;
                    } else {
                        blockState = pickCliffRock(random, granite, andesite, tuff);
                    }
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, baseGy + dy, wz, blockState);
                }
            }

            // Toe seep pocket right in front of the sheer cliff face
            int fx = ox + sideDir.getStepX() * lat + faceDir.getStepX();
            int fz = oz + sideDir.getStepZ() * lat + faceDir.getStepZ();
            int fgy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, fx, baseGy, fz, 2, 3);
            if (fgy != Integer.MIN_VALUE && Math.abs(fgy - baseGy) <= 2) {
                BlockState toeState = resinSeam ? seepingPitch : duff;
                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, fx, fgy, fz, stone, toeState, 4);
                TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(level, centerChunk, cursor, fx, fgy + 1, fz);
            }
        }

        return true;
    }

    private static BlockState pickCliffRock(
            RandomSource random, BlockState granite, BlockState andesite, BlockState tuff
    ) {
        float roll = random.nextFloat();
        if (roll < 0.40F) {
            return granite;
        }
        if (roll < 0.72F) {
            return tuff;
        }
        return andesite;
    }
}
