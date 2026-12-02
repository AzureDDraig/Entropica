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
 * Biome #28 Natural Feature #7: Leeward Silver-Pine Krummholz ({@code storm_swept_ridges_leeward_krummholz}).
 * Protective {@code Andesite}/{@code Stone} windbreak boulder with {@code 2-3} low stunted wind-bent
 * {@code Silver-Pine} krummholz shrubs ({@code 2-4} blocks tall, {@code Silver-Pine Leaves} with
 * {@code persistent=true}) hunkered on its leeward side over {@code Podzol} and {@code Coarse Dirt}.
 */
public class LeewardSilverPineKrummholzFeature extends Feature<NoneFeatureConfiguration> {

    public LeewardSilverPineKrummholzFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int bx = origin.getX();
        int bz = origin.getZ();
        int boulderGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, bx, origin.getY(), bz, 6, 8);
        if (boulderGy == Integer.MIN_VALUE || boulderGy < 98 || boulderGy > 205) {
            return false;
        }

        Direction leewardDir = null;
        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int leeGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    bx + candidate.getStepX() * 3, boulderGy, bz + candidate.getStepZ() * 3, 3, 4);
            if (leeGy != Integer.MIN_VALUE && Math.abs(leeGy - boulderGy) <= 3) {
                leewardDir = candidate;
                break;
            }
        }
        if (leewardDir == null) {
            return false;
        }

        Direction sideDir = leewardDir.getClockWise();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState vLog = StormRidgeFloraMosaicFeature.silverPineLogVertical();
        BlockState hLog = StormRidgeFloraMosaicFeature.silverPineLogHorizontal(leewardDir.getAxis());
        BlockState persistentLeaves = StormRidgeFloraMosaicFeature.silverPineLeavesPersistent();
        BlockState cryoShrub = StormRidgeFloraMosaicFeature.cryoStaticShrub();

        // 1. Grounded Andesite/Stone windbreak boulder (height 2..4 above slope)
        int boulderPeak = 2 + random.nextInt(3);
        for (int u = -1; u <= 1; u++) {
            for (int v = -1; v <= 1; v++) {
                if (Math.abs(u) == 1 && Math.abs(v) == 1 && random.nextFloat() < 0.35F) {
                    continue;
                }
                int rx = bx + leewardDir.getStepX() * u + sideDir.getStepX() * v;
                int rz = bz + leewardDir.getStepZ() * u + sideDir.getStepZ() * v;
                int rgy = StormRidgeFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, rx, boulderGy, rz, 3, 4);
                if (rgy == Integer.MIN_VALUE) {
                    continue;
                }
                int colTop = rgy + ((u == 0 && v == 0) ? boulderPeak : Math.max(1, boulderPeak - 1));
                StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, rx, rgy, rz, stone, andesite, 5);
                for (int y = rgy + 1; y <= colTop; y++) {
                    BlockState rock = random.nextFloat() < 0.60F ? andesite : stone;
                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, rx, y, rz, rock);
                }
            }
        }

        // 2. Leeward Podzol & Coarse Dirt shelter apron
        for (int u = 2; u <= 5; u++) {
            for (int v = -2; v <= 2; v++) {
                if (Math.abs(v) == 2 && (u == 2 || u == 5)) {
                    continue;
                }
                int sx = bx + leewardDir.getStepX() * u + sideDir.getStepX() * v;
                int sz = bz + leewardDir.getStepZ() * u + sideDir.getStepZ() * v;
                int sgy = StormRidgeFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, sx, boulderGy, sz, 3, 4);
                if (sgy == Integer.MIN_VALUE || Math.abs(sgy - boulderGy) > 3) {
                    continue;
                }
                BlockState soil = random.nextFloat() < 0.62F ? podzol : coarseDirt;
                StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, sx, sgy, sz, stone, soil, 4);
            }
        }

        // 3. 2..3 low stunted wind-bent Silver-Pine krummholz shrubs (2..4 blocks tall)
        int targetShrubs = 2 + random.nextInt(2); // 2..3 shrubs
        int[][] candidateOffsets = new int[][]{
                {2, -1}, {3, 1}, {4, 0}, {2, 1}, {4, -1}
        };
        int placedShrubs = 0;

        for (int[] offset : candidateOffsets) {
            if (placedShrubs >= targetShrubs) {
                break;
            }
            int u = offset[0];
            int v = offset[1];
            int sx = bx + leewardDir.getStepX() * u + sideDir.getStepX() * v;
            int sz = bz + leewardDir.getStepZ() * u + sideDir.getStepZ() * v;
            int sgy = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, sx, boulderGy, sz, 3, 4);
            if (sgy == Integer.MIN_VALUE || Math.abs(sgy - boulderGy) > 3) {
                continue;
            }

            int shrubHeight = 2 + random.nextInt(3); // 2..4 blocks tall
            boolean headroomClear = true;
            for (int dy = 1; dy <= shrubHeight + 1; dy++) {
                cursor.set(sx, sgy + dy, sz);
                if (!StormRidgeFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                    headroomClear = false;
                    break;
                }
            }
            if (!headroomClear) {
                continue;
            }

            // Ensure Podzol or Coarse Dirt root directly beneath the shrub trunk
            BlockState rootSoil = random.nextBoolean() ? podzol : coarseDirt;
            StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, sx, sgy, sz, stone, rootSoil, 4);

            int tx = sx;
            int tz = sz;
            for (int h = 1; h <= shrubHeight; h++) {
                if (h == shrubHeight && shrubHeight >= 3) {
                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, tx, sgy + h, tz, vLog);
                    tx += leewardDir.getStepX();
                    tz += leewardDir.getStepZ();
                    StormRidgeFloraMosaicFeature.safeSetAirOrCover(level, centerChunk, cursor, tx, sgy + h, tz, hLog);
                } else {
                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, tx, sgy + h, tz, vLog);
                }

                if (h >= Math.max(1, shrubHeight - 1)) {
                    for (int lu = 0; lu <= 2; lu++) {
                        for (int lv = -1; lv <= 1; lv++) {
                            if (lu == 2 && Math.abs(lv) == 1) {
                                continue;
                            }
                            int lx = tx + leewardDir.getStepX() * lu + sideDir.getStepX() * lv;
                            int lz = tz + leewardDir.getStepZ() * lu + sideDir.getStepZ() * lv;
                            StormRidgeFloraMosaicFeature.safeSetAirOrCover(
                                    level, centerChunk, cursor, lx, sgy + h, lz, persistentLeaves);
                        }
                    }
                }
            }
            StormRidgeFloraMosaicFeature.safeSetAirOrCover(
                    level, centerChunk, cursor, tx, sgy + shrubHeight + 1, tz, persistentLeaves);
            StormRidgeFloraMosaicFeature.safeSetAirOrCover(
                    level, centerChunk, cursor,
                    tx + leewardDir.getStepX(), sgy + shrubHeight, tz + leewardDir.getStepZ(), persistentLeaves);
            placedShrubs++;
        }

        // Sparse Cryo-Static Shrub accent on the sheltered leeward soil
        int fx = bx + leewardDir.getStepX() * 2;
        int fz = bz + leewardDir.getStepZ() * 2;
        int fgy = StormRidgeFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, fx, boulderGy, fz, 2, 3);
        if (fgy != Integer.MIN_VALUE) {
            StormRidgeFloraMosaicFeature.tryPlaceSingleRidgeFlora(
                    level, centerChunk, cursor, random, fx, fgy + 1, fz, cryoShrub, true);
        }

        return placedShrubs >= 2;
    }
}
