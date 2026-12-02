package ddraig.net.entropica.worldgen.feature.biome30;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #30 Natural Feature #9: Granite Overhang Shade Bivouac ({@code mirage_peaks_granite_shade_bivouac}).
 * Natural {@code Diorite}, {@code Stone}, and {@code mirage_strata_stone} cantilevered rock overhang
 * ({@code 4-6} blocks wide, {@code 3} blocks deep) projecting over a dry {@code Podzol} &amp;
 * {@code silver_needle_carpet} hollow so travelers can duck underneath out of high-altitude sky glare.
 */
public class GraniteOverhangShadeBivouacFeature extends Feature<NoneFeatureConfiguration> {

    public GraniteOverhangShadeBivouacFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int floorY = MirageBlossomTaigaCushionFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 5, 8);
        if (floorY == Integer.MIN_VALUE || floorY <= level.getMinY() + 8 || floorY + 8 >= level.getMaxY() - 1) {
            return false;
        }

        int width = 4 + random.nextInt(3); // 4..6 blocks wide
        int uMin = -(width / 2);
        int uMax = uMin + width - 1;

        if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx - 5, cz - 5)
                || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx + 5, cz + 5)) {
            return false;
        }

        Direction frontDir = null;
        int frontGy = Integer.MIN_VALUE;
        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            Direction backDir = candidate.getOpposite();
            int bGy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx + backDir.getStepX() * 2, floorY, cz + backDir.getStepZ() * 2, 5, 3);
            int fGy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx + candidate.getStepX() * 2, floorY, cz + candidate.getStepZ() * 2, 3, 4);
            if (bGy != Integer.MIN_VALUE
                    && fGy != Integer.MIN_VALUE
                    && bGy >= floorY - 1
                    && Math.abs(fGy - floorY) <= 2) {
                frontDir = candidate;
                frontGy = fGy;
                break;
            }
        }
        if (frontDir == null) {
            return false;
        }

        Direction rightDir = frontDir.getClockWise();

        // Check side ground continuity across width
        for (int u = uMin; u <= uMax; u++) {
            int sx = toWorldX(cx, rightDir, frontDir, u, 0);
            int sz = toWorldZ(cz, rightDir, frontDir, u, 0);
            int sgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor, sx, floorY, sz, 4, 4);
            if (sgy == Integer.MIN_VALUE || Math.abs(sgy - floorY) > 3) {
                return false;
            }
        }

        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState strataStone = MirageBlossomTaigaCushionFeature.mirageStrataStone();
        BlockState strataSlabBot = MirageBlossomTaigaCushionFeature.mirageStrataSlab(SlabType.BOTTOM);
        BlockState strataSlabTop = MirageBlossomTaigaCushionFeature.mirageStrataSlab(SlabType.TOP);
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState needleCarpet = MirageBlossomTaigaCushionFeature.silverNeedleCarpet();
        BlockState wintergreen = MirageBlossomTaigaCushionFeature.silverWintergreen(true);
        BlockState fern = Blocks.FERN.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Solid rear mountain anchor wall (v = -2..-1 across width + cheek flanks) rooted 7 blocks deep
        for (int u = uMin - 1; u <= uMax + 1; u++) {
            for (int v = -2; v <= -1; v++) {
                if ((u == uMin - 1 || u == uMax + 1) && v == -2 && random.nextFloat() < 0.35F) {
                    continue;
                }
                int bx = toWorldX(cx, rightDir, frontDir, u, v);
                int bz = toWorldZ(cz, rightDir, frontDir, u, v);
                MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, floorY, bz, stone, diorite, 7);
                int wallTop = (v == -2) ? floorY + 4 : floorY + 3;
                for (int y = floorY + 1; y <= wallTop; y++) {
                    BlockState wallRock = pickOverhangRock(random, y - floorY, diorite, stone, strataStone);
                    MirageBlossomTaigaCushionFeature.safeSetBlock(level, centerChunk, cursor, bx, y, bz, wallRock);
                }
            }
        }

        // Tapered side cheek buttresses (u = uMin - 1 and u = uMax + 1, v = 0..1) anchoring the cantilever
        for (int sideU : new int[]{uMin - 1, uMax + 1}) {
            for (int v = 0; v <= 1; v++) {
                int sx = toWorldX(cx, rightDir, frontDir, sideU, v);
                int sz = toWorldZ(cz, rightDir, frontDir, sideU, v);
                MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, sx, floorY, sz, stone, stone, 6);
                int cheekHeight = (v == 0) ? 3 : 2;
                for (int h = 1; h <= cheekHeight; h++) {
                    BlockState cheekRock = pickOverhangRock(random, h, diorite, stone, strataStone);
                    MirageBlossomTaigaCushionFeature.safeSetBlock(
                            level, centerChunk, cursor, sx, floorY + h, sz, cheekRock);
                }
                if (v == 1) {
                    MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, sx, floorY + 3, sz, strataSlabTop);
                }
            }
        }

        // 2. Sheltered 3-deep bivouac hollow floor (u = uMin..uMax, v = 0..2) with clear 2-high headroom
        for (int u = uMin; u <= uMax; u++) {
            for (int v = 0; v <= 2; v++) {
                int hx = toWorldX(cx, rightDir, frontDir, u, v);
                int hz = toWorldZ(cz, rightDir, frontDir, u, v);
                BlockState floorSoil = (v <= 1 || random.nextFloat() < 0.72F) ? podzol : coarseDirt;
                MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, hx, floorY, hz, stone, floorSoil, 6);
                for (int clearH = 1; clearH <= 2; clearH++) {
                    MirageBlossomTaigaCushionFeature.safeSetBlock(
                            level, centerChunk, cursor, hx, floorY + clearH, hz, air);
                }
            }
        }

        // Clear accessible front step outside the overhang dripline (v = 3)
        int stepBaseY = Math.min(floorY, frontGy);
        for (int u = uMin; u <= uMax; u++) {
            int ex = toWorldX(cx, rightDir, frontDir, u, 3);
            int ez = toWorldZ(cz, rightDir, frontDir, u, 3);
            MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, ex, stepBaseY, ez, stone, coarseDirt, 5);
            for (int clearH = 1; clearH <= 3; clearH++) {
                cursor.set(ex, floorY + clearH, ez);
                BlockState existing = level.getBlockState(cursor);
                if (MirageBlossomTaigaCushionFeature.isNaturalMiragePeakGround(existing)
                        || MirageBlossomTaigaCushionFeature.isReplaceableAirOrCover(existing)) {
                    MirageBlossomTaigaCushionFeature.safeSetBlock(
                            level, centerChunk, cursor, ex, floorY + clearH, ez, air);
                }
            }
        }

        // 3. Cantilevered 3-block-deep solid rock overhang ceiling (v = 0..2 at floorY + 3, thicker spine at floorY + 4)
        for (int u = uMin; u <= uMax; u++) {
            for (int v = 0; v <= 2; v++) {
                int rx = toWorldX(cx, rightDir, frontDir, u, v);
                int rz = toWorldZ(cz, rightDir, frontDir, u, v);

                // Every cell of the width x 3 hollow ceiling gets a full opaque block for 100% sky-glare shade!
                BlockState ceilingRock = pickOverhangRock(random, 3 + v, diorite, stone, strataStone);
                MirageBlossomTaigaCushionFeature.safeSetBlock(
                        level, centerChunk, cursor, rx, floorY + 3, rz, ceilingRock);

                if (v <= 1) {
                    // Thicker cantilevered structural rock slab back toward cliff root
                    if (v == 0 || (u > uMin && u < uMax)) {
                        BlockState capRock = pickOverhangRock(random, 4, diorite, stone, strataStone);
                        MirageBlossomTaigaCushionFeature.safeSetBlock(
                                level, centerChunk, cursor, rx, floorY + 4, rz, capRock);
                        if (floorY + 5 >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y
                                && random.nextFloat() < 0.40F) {
                            MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                                    level, centerChunk, cursor, rx, floorY + 5, rz);
                        }
                    } else {
                        MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                                level, centerChunk, cursor, rx, floorY + 4, rz, strataSlabBot);
                    }
                } else {
                    // Stepped Mirage Strata Slab brow along the outer lip (v == 2, floorY + 4)
                    if (random.nextFloat() < 0.65F) {
                        MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                                level, centerChunk, cursor, rx, floorY + 4, rz, strataSlabBot);
                    } else if (floorY + 4 >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y
                            && random.nextFloat() < 0.35F) {
                        MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                                level, centerChunk, cursor, rx, floorY + 4, rz);
                    }
                }
            }
        }

        // 4. Cushion the shaded bivouac floor with Silver Needle Carpet + dripline Wintergreen / Fern
        for (int u = uMin; u <= uMax; u++) {
            for (int v = 0; v <= 2; v++) {
                int fx = toWorldX(cx, rightDir, frontDir, u, v);
                int fz = toWorldZ(cz, rightDir, frontDir, u, v);
                if (v <= 1) {
                    if (random.nextFloat() < 0.78F) {
                        MirageBlossomTaigaCushionFeature.tryPlaceNeedleCarpet(
                                level, centerChunk, cursor, fx, floorY + 1, fz, needleCarpet);
                    }
                } else {
                    float roll = random.nextFloat();
                    if (roll < 0.25F) {
                        MirageBlossomTaigaCushionFeature.tryPlaceAlpineFlora(
                                level, centerChunk, cursor, random, fx, floorY + 1, fz, wintergreen, false);
                    } else if (roll < 0.42F) {
                        MirageBlossomTaigaCushionFeature.tryPlaceAlpineFlora(
                                level, centerChunk, cursor, random, fx, floorY + 1, fz, fern, false);
                    } else if (roll < 0.72F) {
                        MirageBlossomTaigaCushionFeature.tryPlaceNeedleCarpet(
                                level, centerChunk, cursor, fx, floorY + 1, fz, needleCarpet);
                    }
                }
            }
        }

        return true;
    }

    private int toWorldX(int cx, Direction rightDir, Direction frontDir, int u, int v) {
        return cx + rightDir.getStepX() * u + frontDir.getStepX() * v;
    }

    private int toWorldZ(int cz, Direction rightDir, Direction frontDir, int u, int v) {
        return cz + rightDir.getStepZ() * u + frontDir.getStepZ() * v;
    }

    private BlockState pickOverhangRock(
            RandomSource random, int layerHint,
            BlockState diorite, BlockState stone, BlockState strataStone
    ) {
        if (layerHint % 2 == 1 && random.nextFloat() < 0.46F) {
            return strataStone;
        }
        return random.nextFloat() < 0.56F ? diorite : stone;
    }
}
