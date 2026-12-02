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
 * Biome #31 Natural Feature #5: Solidified Amber-Resin Outcrop
 * ({@code amber_pine_vale_amber_resin_outcrop}).
 *
 * <p>Natural {@code 1x1x1} {@link Blocks#GRANITE} &amp; {@link Blocks#TUFF} boulder
 * ({@code 4-6} blocks wide/tall, {@code 0} stairs, {@code 0} slabs, {@code 0} bricks)
 * oozing full-cube {@code entropica:amber_resin_block} and {@code entropica:seeping_pine_pitch}
 * pockets at its base and flanks.</p>
 */
public class SolidifiedAmberResinOutcropFeature extends Feature<NoneFeatureConfiguration> {

    public SolidifiedAmberResinOutcropFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6 || baseGy + 10 >= level.getMaxY() - 1) {
            return false;
        }

        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox - 5, oz - 5)
                || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox + 5, oz + 5)) {
            return false;
        }

        // Verify reasonable valley slope across the boulder base
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int ey = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, ox + dir.getStepX() * 2, baseGy, oz + dir.getStepZ() * 2, 3, 4);
            if (ey == Integer.MIN_VALUE || Math.abs(ey - baseGy) > 3) {
                return false;
            }
        }

        int widthX = 4 + random.nextInt(3);  // 4..6 blocks wide
        int widthZ = 4 + random.nextInt(3);  // 4..6 blocks deep
        int height = 4 + random.nextInt(3);  // 4..6 blocks tall

        double rx = widthX * 0.5D;
        double rz = widthZ * 0.5D;

        BlockState granite = Blocks.GRANITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState duff = TaigaMarginPineBerryMosaicFeature.resinousPineDuff();
        BlockState amberResin = TaigaMarginPineBerryMosaicFeature.amberResinBlock();
        BlockState seepingPitch = TaigaMarginPineBerryMosaicFeature.seepingPinePitch();

        Direction primarySeepDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction secondarySeepDir = primarySeepDir.getClockWise();

        // 1. Build grounded 1x1x1 Granite & Tuff boulder mass with embedded Amber-Resin seams
        int blocksPlaced = 0;
        int minDx = (int) -Math.ceil(rx);
        int maxDx = (int) Math.ceil(rx);
        int minDz = (int) -Math.ceil(rz);
        int maxDz = (int) Math.ceil(rz);

        for (int dx = minDx; dx <= maxDx; dx++) {
            for (int dz = minDz; dz <= maxDz; dz++) {
                double horizNorm = (dx * dx) / (rx * rx + 0.35D) + (dz * dz) / (rz * rz + 0.35D);
                if (horizNorm > 1.08D) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;

                // Ground the boulder core deeply so no corner ever hangs over a slope
                BlockState baseRock = random.nextFloat() < 0.56F ? granite : tuff;
                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, baseGy, wz, stone, baseRock, 5);

                int colTop = Math.max(1, (int) Math.round(height * (1.05D - horizNorm * 0.78D)));
                for (int dy = 1; dy <= colTop; dy++) {
                    double yNorm = dy / (double) (height + 0.5D);
                    double ellipsoid = horizNorm * 0.72D + yNorm * yNorm * 0.85D;
                    if (ellipsoid > 1.05D && dy > 1) {
                        continue;
                    }

                    boolean onSeepFlank = (dx * primarySeepDir.getStepX() + dz * primarySeepDir.getStepZ() >= 1)
                            || (dx * secondarySeepDir.getStepX() + dz * secondarySeepDir.getStepZ() >= 2);
                    boolean outerShell = horizNorm >= 0.42D || dy == colTop;

                    BlockState rockState;
                    if (outerShell && onSeepFlank && dy <= height - 1 && random.nextFloat() < 0.48F) {
                        rockState = (dy == 1 && random.nextFloat() < 0.45F) ? seepingPitch : amberResin;
                    } else {
                        rockState = ((dx + dy + dz) & 1) == 0
                                ? (random.nextFloat() < 0.75F ? granite : tuff)
                                : (random.nextFloat() < 0.65F ? tuff : granite);
                    }

                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, baseGy + dy, wz, rockState);
                    blocksPlaced++;
                }
            }
        }

        // 2. Oozing full-cube Amber-Resin bulges & Seeping Pine-Pitch pockets around the boulder toe
        for (Direction seepDir : new Direction[]{primarySeepDir, secondarySeepDir, primarySeepDir.getCounterClockWise()}) {
            int reach = (seepDir == primarySeepDir) ? (int) Math.ceil(rx) : (int) Math.max(1, Math.floor(rx));
            for (int lat = -1; lat <= 1; lat++) {
                Direction side = seepDir.getClockWise();
                int px = ox + seepDir.getStepX() * reach + side.getStepX() * lat;
                int pz = oz + seepDir.getStepZ() * reach + side.getStepZ() * lat;
                int pgy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, px, baseGy, pz, 2, 3);
                if (pgy == Integer.MIN_VALUE || Math.abs(pgy - baseGy) > 2) {
                    continue;
                }

                // Flush seeping pitch or resinous duff pocket at ground level
                boolean pitchPocket = (lat == 0 || random.nextFloat() < 0.55F)
                        && isFlushGroundPocket(level, cursor, px, pgy, pz);
                BlockState groundCap = pitchPocket ? seepingPitch : (random.nextBoolean() ? duff : podzol);
                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, px, pgy, pz, stone, groundCap, 4);
                TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(level, centerChunk, cursor, px, pgy + 1, pz);

                // Solidified full-cube amber_resin_block drip nodule hugging the boulder flank
                if (seepDir == primarySeepDir && lat == 0) {
                    int bx = ox + seepDir.getStepX() * Math.max(1, reach - 1);
                    int bz = oz + seepDir.getStepZ() * Math.max(1, reach - 1);
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, bx, pgy + 1, bz, amberResin);
                    if (height >= 5) {
                        TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, bx, pgy + 2, bz, amberResin);
                    }
                }
            }
        }

        return blocksPlaced >= 12;
    }

    private static boolean isFlushGroundPocket(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int y, int z) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            cursor.set(x + dir.getStepX(), y, z + dir.getStepZ());
            BlockState adj = level.getBlockState(cursor);
            if (!adj.getFluidState().isEmpty() || !TaigaMarginPineBerryMosaicFeature.isNaturalValeGround(adj)) {
                return false;
            }
        }
        return true;
    }
}
