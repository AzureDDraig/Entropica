package ddraig.net.entropica.worldgen.feature.biome30;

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
 * Biome #30 Natural Feature #1: Sun-Fused Vitreous Crag Spire ({@code mirage_peaks_vitreous_crag_spire}).
 * Jagged cold-alpine outcrop spire ({@code 7-12} blocks tall, {@code 3-5} radius base) of
 * {@code vitreous_stone}, {@code Diorite}, {@code Stone}, and {@code Calcite} with sun-fused
 * ribs and tips of {@code entropica:mirage_glass}, plus light {@code Snow} / {@code Snow Block}
 * dusting strictly at high crag elevations ({@code Y >= 162}).
 */
public class SunFusedVitreousCragSpireFeature extends Feature<NoneFeatureConfiguration> {

    public SunFusedVitreousCragSpireFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseY = MirageBlossomTaigaCushionFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 10);
        if (baseY == Integer.MIN_VALUE || baseY <= level.getMinY() + 8) {
            return false;
        }

        int height = 7 + random.nextInt(6);      // 7..12 blocks tall
        int baseRadius = 3 + random.nextInt(3);  // 3..5 block base radius
        if (baseY + height + 3 >= level.getMaxY() - 1) {
            return false;
        }

        if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx - baseRadius - 2, cz - baseRadius - 2)
                || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx + baseRadius + 2, cz + baseRadius + 2)) {
            return false;
        }

        // Verify surrounding mountainside isn't an unsupported sheer cliff drop
        int minRimY = baseY;
        int maxRimY = baseY;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int checkDist = Math.max(2, baseRadius - 1);
            int ry = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx + dir.getStepX() * checkDist, baseY, cz + dir.getStepZ() * checkDist, 5, 6);
            if (ry == Integer.MIN_VALUE) {
                return false;
            }
            minRimY = Math.min(minRimY, ry);
            maxRimY = Math.max(maxRimY, ry);
        }
        if (maxRimY - minRimY > 6) {
            return false;
        }

        BlockState vitreous = MirageBlossomTaigaCushionFeature.vitreousStone();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState mirageGlass = MirageBlossomTaigaCushionFeature.mirageGlass();
        BlockState snowBlock = Blocks.SNOW_BLOCK.defaultBlockState();

        // Slight windward lean & sun-facing fused rib azimuth
        double leanAngle = random.nextDouble() * Math.PI * 2.0D;
        double leanMag = 0.85D + random.nextDouble() * 0.95D;
        double leanDirX = Math.cos(leanAngle);
        double leanDirZ = Math.sin(leanAngle);
        double ribOffset = random.nextDouble() * Math.PI * 2.0D;

        int anchorY = minRimY;

        for (int dy = 0; dy <= height; dy++) {
            double progress = dy / (double) height;
            double centerShiftX = leanDirX * leanMag * Math.pow(progress, 1.25D);
            double centerShiftZ = leanDirZ * leanMag * Math.pow(progress, 1.25D);
            double layerRadius = baseRadius * Math.pow(1.0D - progress, 0.78D) + 0.42D;
            int scanBound = Mth.ceil(layerRadius + 2.0D);
            int worldY = anchorY + dy;

            for (int dx = -scanBound; dx <= scanBound; dx++) {
                for (int dz = -scanBound; dz <= scanBound; dz++) {
                    double lx = dx - centerShiftX;
                    double lz = dz - centerShiftZ;
                    double dist = Math.hypot(lx, lz);
                    double theta = Math.atan2(lz, lx);

                    // 3 jagged alpine crag ribs around the spire perimeter
                    double ribWave = 0.24D * Math.cos(3.0D * theta + ribOffset)
                            + 0.12D * Math.sin(5.0D * theta - ribOffset * 0.5D);
                    double effectiveRadius = layerRadius * (1.0D + ribWave);
                    if (dist > effectiveRadius) {
                        continue;
                    }

                    int wx = cx + dx;
                    int wz = cz + dz;
                    boolean outerRib = dist >= Math.max(0.55D, effectiveRadius - 0.65D)
                            && Math.cos(3.0D * theta + ribOffset) > 0.35D;
                    boolean nearApex = dy >= height - 2;

                    BlockState chosen;
                    if (nearApex) {
                        chosen = (dy == height || outerRib || random.nextFloat() < 0.65F)
                                ? mirageGlass
                                : vitreous;
                    } else if (outerRib && progress >= 0.42D) {
                        // Sun-fused Mirage Glass ribs climbing the upper spire ridges
                        chosen = random.nextFloat() < 0.72F ? mirageGlass : calcite;
                    } else if (dy == 0 && worldY >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y
                            && dist >= effectiveRadius - 0.75D && random.nextFloat() < 0.28F) {
                        chosen = snowBlock;
                    } else {
                        chosen = pickSpireRock(random, progress, vitreous, diorite, stone, calcite);
                    }

                    if (dy == 0) {
                        MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                                level, centerChunk, cursor, wx, worldY, wz, stone, chosen, 7);
                    } else {
                        MirageBlossomTaigaCushionFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, worldY, wz, chosen);
                        // Ensure sloping overhangs on leaned columns have solid support below at base
                        if (dy == 1) {
                            MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                                    level, centerChunk, cursor, wx, worldY - 1, wz, stone, diorite, 6);
                        }
                    }
                }
            }
        }

        // Crisp sun-fused Mirage Glass pinnacle needle 1 block above apex if headroom permits
        int tipX = cx + Mth.floor(leanDirX * leanMag);
        int tipZ = cz + Mth.floor(leanDirZ * leanMag);
        int tipY = anchorY + height + 1;
        if (tipY < level.getMaxY() - 1) {
            MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                    level, centerChunk, cursor, tipX, tipY, tipZ, mirageGlass);
        }

        // Light high-crag Snow dusting strictly at Y >= 162 on exposed rock shoulders (never on glass)
        for (int dx = -(baseRadius + 1); dx <= (baseRadius + 1); dx++) {
            for (int dz = -(baseRadius + 1); dz <= (baseRadius + 1); dz++) {
                if (random.nextFloat() >= 0.42F) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;
                for (int y = anchorY + height; y >= anchorY; y--) {
                    cursor.set(wx, y, wz);
                    BlockState st = level.getBlockState(cursor);
                    if (st.isAir()) {
                        continue;
                    }
                    if (MirageBlossomTaigaCushionFeature.isNaturalMiragePeakGround(st)) {
                        MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                                level, centerChunk, cursor, wx, y + 1, wz);
                    }
                    break;
                }
            }
        }

        return true;
    }

    private BlockState pickSpireRock(
            RandomSource random, double progress,
            BlockState vitreous, BlockState diorite, BlockState stone, BlockState calcite
    ) {
        float roll = random.nextFloat();
        if (progress > 0.55D) {
            if (roll < 0.46F) {
                return vitreous;
            }
            if (roll < 0.78F) {
                return calcite;
            }
            return diorite;
        }
        if (roll < 0.34F) {
            return vitreous;
        }
        if (roll < 0.60F) {
            return diorite;
        }
        if (roll < 0.82F) {
            return stone;
        }
        return calcite;
    }
}
