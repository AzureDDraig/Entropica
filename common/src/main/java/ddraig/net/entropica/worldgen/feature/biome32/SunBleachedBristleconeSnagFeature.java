package ddraig.net.entropica.worldgen.feature.biome32;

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
 * Biome #32 Natural Feature #8: Sun-Bleached Bristlecone Snag
 * ({@code dust_scoured_alpine_bleached_bristlecone_snag}).
 *
 * <p>Bare bark-stripped {@code stripped_bristlecone_pine_log} /
 * {@code stripped_bristlecone_pine_wood} dead upright snag ({@code 4-6} blocks tall) paired with
 * a nearby horizontal axis-aligned fallen driftwood log ({@code 4-7} blocks long) half-buried in
 * {@code entropica:grey_sand} and {@code entropica:wind_blown_dust_scrub}
 * ({@code 100%} full cubes + scrub; {@code 0} leaves, {@code 0} slabs, {@code 0} stairs).</p>
 */
public class SunBleachedBristleconeSnagFeature extends Feature<NoneFeatureConfiguration> {

    public SunBleachedBristleconeSnagFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox - 7, oz - 7)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox + 7, oz + 7)) {
            return false;
        }

        int snagGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (snagGy == Integer.MIN_VALUE || snagGy <= level.getMinY() + 6 || snagGy + 9 >= level.getMaxY() - 1) {
            return false;
        }

        int snagHeight = 4 + random.nextInt(3); // 4..6 blocks tall
        for (int dy = 1; dy <= snagHeight; dy++) {
            cursor.set(ox, snagGy + dy, oz);
            if (!DustScrubAegisFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        Direction[] dirs = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};
        Direction windDir = dirs[random.nextInt(dirs.length)];
        int wx = windDir.getStepX();
        int wz = windDir.getStepZ();
        int px = (wx == 0) ? 1 : 0;
        int pz = (wz == 0) ? 1 : 0;
        Direction.Axis windAxis = (wx != 0) ? Direction.Axis.X : Direction.Axis.Z;

        BlockState deepStone = Blocks.ANDESITE.defaultBlockState();
        BlockState loess = DustScrubAegisFloraMosaicFeature.windScouredLoess();
        BlockState greySand = DustScrubAegisFloraMosaicFeature.greySand();
        BlockState strippedLogY = DustScrubAegisFloraMosaicFeature.strippedBristleconePineLog(Direction.Axis.Y);
        BlockState strippedWoodY = DustScrubAegisFloraMosaicFeature.strippedBristleconePineWood(Direction.Axis.Y);
        BlockState strippedLogHoriz = DustScrubAegisFloraMosaicFeature.strippedBristleconePineLog(windAxis);
        BlockState strippedWoodHoriz = DustScrubAegisFloraMosaicFeature.strippedBristleconePineWood(windAxis);

        // 1. Bare bark-stripped upright dead snag (4..6 blocks tall) with sun-bleached root knuckle & stub arm
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int bgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, ox + dx, snagGy, oz + dz, 2, 2);
                if (bgy != Integer.MIN_VALUE) {
                    BlockState soil = random.nextBoolean() ? greySand : loess;
                    DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, ox + dx, bgy, oz + dz, deepStone, soil, 4);
                }
            }
        }

        DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, ox - wx, snagGy, oz - wz, deepStone, strippedWoodY, 3);
        DustScrubAegisFloraMosaicFeature.safeSetBlock(
                level, centerChunk, cursor, ox - wx, snagGy + 1, oz - wz, strippedWoodY);

        for (int dy = -1; dy <= snagHeight; dy++) {
            int lean = (dy >= snagHeight - 1 && snagHeight >= 5) ? 1 : 0;
            int sx = ox + wx * lean;
            int sz = oz + wz * lean;
            if (lean == 1 && dy == snagHeight - 1) {
                DustScrubAegisFloraMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, ox, snagGy + dy, oz, strippedWoodY);
            }
            BlockState state = (dy == snagHeight || dy == 1) ? strippedWoodY : strippedLogY;
            DustScrubAegisFloraMosaicFeature.safeSetBlock(
                    level, centerChunk, cursor, sx, snagGy + dy, sz, state);
        }

        // Dead wind-blasted lateral stub bough near top of snag
        int stubY = snagGy + Math.max(3, snagHeight - 1);
        DustScrubAegisFloraMosaicFeature.safeSetAirOrCover(
                level, centerChunk, cursor, ox + wx, stubY, oz + wz, strippedWoodHoriz);

        // 2. Nearby horizontal axis-aligned fallen driftwood log (4..7 blocks) half-buried in grey_sand & scrub
        int fallenLen = 4 + random.nextInt(4); // 4..7 blocks long
        int logBaseX = ox + px * 2 - wx;
        int logBaseZ = oz + pz * 2 - wz;

        int logRefGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, logBaseX, snagGy, logBaseZ, 3, 4);
        if (logRefGy == Integer.MIN_VALUE) {
            logRefGy = snagGy;
        }

        for (int step = 0; step < fallenLen; step++) {
            int lx = logBaseX + wx * step;
            int lz = logBaseZ + wz * step;
            int lgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, lx, logRefGy, lz, 2, 3);
            if (lgy == Integer.MIN_VALUE || Math.abs(lgy - snagGy) > 3) {
                continue;
            }

            // Half-buried profile: lower half of fallen log sits sunken flush at lgy while root/butt end rises to lgy + 1,
            // with grey_sand banked right alongside and partially drifting over one middle segment!
            boolean sunkenSegment = (step >= fallenLen / 2);
            int logY = sunkenSegment ? lgy : (lgy + 1);
            BlockState logState = (step == 0 || step == fallenLen - 1) ? strippedWoodHoriz : strippedLogHoriz;

            DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, lx, logY, lz, deepStone, logState, 4);

            // Bank grey_sand drifts along both flanks of the fallen trunk
            for (int side : new int[]{-1, 1}) {
                int sx = lx + px * side;
                int sz = lz + pz * side;
                int sgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, sx, lgy, sz, 2, 2);
                if (sgy == Integer.MIN_VALUE || Math.abs(sgy - lgy) > 2) {
                    continue;
                }
                int sandTop = (!sunkenSegment && side == 1 && step <= 2) ? (sgy + 1) : sgy;
                for (int y = sgy; y <= sandTop; y++) {
                    DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, sx, y, sz, deepStone, greySand, 4);
                }
                DustScrubAegisFloraMosaicFeature.clearSnowLayerAt(level, centerChunk, cursor, sx, sandTop + 1, sz);
                if (random.nextFloat() < 0.42F) {
                    DustScrubAegisFloraMosaicFeature.tryPlaceDustScrub(
                            level, centerChunk, cursor, sx, sandTop + 1, sz, true);
                }
            }

            // Drift a single full cube of grey_sand over one sunken segment so it looks genuinely half-buried
            if (sunkenSegment && step == fallenLen - 2) {
                DustScrubAegisFloraMosaicFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, lx, logY + 1, lz, greySand);
            }
        }

        // Ensure at least 2 wind_blown_dust_scrub plants anchor the grey_sand drift
        DustScrubAegisFloraMosaicFeature.tryPlaceDustScrub(
                level, centerChunk, cursor, ox + px, snagGy + 1, oz + pz, true);
        int tailScrubX = logBaseX + wx * (fallenLen - 1) - px;
        int tailScrubZ = logBaseZ + wz * (fallenLen - 1) - pz;
        int tailGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, tailScrubX, logRefGy, tailScrubZ, 2, 2);
        if (tailGy != Integer.MIN_VALUE) {
            DustScrubAegisFloraMosaicFeature.tryPlaceDustScrub(
                    level, centerChunk, cursor, tailScrubX, tailGy + 1, tailScrubZ, true);
        }

        return true;
    }
}
