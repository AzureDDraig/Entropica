package ddraig.net.entropica.worldgen.feature.biome30;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.block.EntropicaFloraGroundHelper;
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

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #30 Natural Feature #3: Wind-Bent Krummholz Silver-Pine ({@code mirage_peaks_krummholz_silver_pine}).
 * Placed along sheltered lower cols ({@code Y <= 154}): wind-sculpted alpine {@code Silver-Pine}
 * ({@code silver_pine_log} + leeward-swept {@code silver_pine_leaves} canopy providing genuine
 * overhead leaf shade) rooted into {@code Podzol} &amp; {@code Coarse Dirt} with
 * {@code silver_needle_carpet}, {@code silver_wintergreen}, and {@code fern}.
 */
public class WindBentKrummholzSilverPineFeature extends Feature<NoneFeatureConfiguration> {

    private static final int MAX_KRUMMHOLZ_COL_Y = 154;

    public WindBentKrummholzSilverPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int tx = origin.getX();
        int tz = origin.getZ();
        int groundY = MirageBlossomTaigaCushionFeature.findGroundYNear(
                level, centerChunk, cursor, tx, origin.getY(), tz, 5, 8);
        if (groundY == Integer.MIN_VALUE
                || groundY > MAX_KRUMMHOLZ_COL_Y
                || groundY <= level.getMinY() + 8) {
            return false;
        }

        cursor.set(tx, groundY, tz);
        BlockState groundState = level.getBlockState(cursor);
        if (EntropicaFloraGroundHelper.isIceOrSnowLayer(groundState)) {
            return false;
        }

        int trunkHeight = 6 + random.nextInt(4); // 6..9 blocks tall wind-bent conifer
        if (groundY + trunkHeight + 3 >= level.getMaxY() - 1) {
            return false;
        }

        if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, tx - 5, tz - 5)
                || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, tx + 5, tz + 5)) {
            return false;
        }

        Direction windDir = null;
        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int leeGy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    tx + candidate.getStepX() * 2, groundY, tz + candidate.getStepZ() * 2, 3, 3);
            if (leeGy != Integer.MIN_VALUE && Math.abs(leeGy - groundY) <= 2) {
                windDir = candidate;
                break;
            }
        }
        if (windDir == null) {
            return false;
        }

        // Check vertical trunk & bough clearance
        for (int dy = 1; dy <= trunkHeight + 1; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!MirageBlossomTaigaCushionFeature.isCanopyOrCoverPassThrough(level.getBlockState(cursor))) {
                return false;
            }
        }

        Direction sideDir = windDir.getClockWise();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState logVert = MirageBlossomTaigaCushionFeature.silverPineLog(Direction.Axis.Y);
        BlockState logWind = MirageBlossomTaigaCushionFeature.silverPineLog(windDir.getAxis());
        BlockState logSide = MirageBlossomTaigaCushionFeature.silverPineLog(sideDir.getAxis());
        BlockState rootWood = MirageBlossomTaigaCushionFeature.silverPineWood(Direction.Axis.Y);
        BlockState leavesInit = MirageBlossomTaigaCushionFeature.silverPineLeavesDecayable(1);
        BlockState needleCarpet = MirageBlossomTaigaCushionFeature.silverNeedleCarpet();
        BlockState wintergreen = MirageBlossomTaigaCushionFeature.silverWintergreen(true);
        BlockState fern = Blocks.FERN.defaultBlockState();

        List<BlockPos> placedLogs = new ArrayList<>();
        List<BlockPos> placedLeaves = new ArrayList<>();

        // 1. Lay Podzol & Coarse Dirt root mat around trunk & leeward shade drip-zone
        for (int u = -2; u <= 3; u++) {
            for (int v = -2; v <= 2; v++) {
                if (u * u + v * v > 10) {
                    continue;
                }
                int sx = tx + windDir.getStepX() * u + sideDir.getStepX() * v;
                int sz = tz + windDir.getStepZ() * u + sideDir.getStepZ() * v;
                int sgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                        level, centerChunk, cursor, sx, groundY, sz, 2, 3);
                if (sgy == Integer.MIN_VALUE || Math.abs(sgy - groundY) > 2) {
                    continue;
                }
                BlockState soil = random.nextFloat() < 0.68F ? podzol : coarseDirt;
                MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, sx, sgy, sz, stone, soil, 4);
            }
        }

        // Ensure solid Podzol directly under trunk + windward buttress root flare
        MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, tx, groundY, tz, stone, podzol, 5);
        int windwardRootX = tx - windDir.getStepX();
        int windwardRootZ = tz - windDir.getStepZ();
        int wrGy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                level, centerChunk, cursor, windwardRootX, groundY, windwardRootZ, 1, 2);
        if (wrGy != Integer.MIN_VALUE && Math.abs(wrGy - groundY) <= 1) {
            MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, windwardRootX, wrGy, windwardRootZ, stone, coarseDirt, 4);
            if (MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                    level, centerChunk, cursor, windwardRootX, wrGy + 1, windwardRootZ, rootWood)) {
                placedLogs.add(new BlockPos(windwardRootX, wrGy + 1, windwardRootZ));
            }
        }

        // 2. Build wind-bent Silver-Pine trunk & leeward-swept shade bough skeleton
        // Keep 2..3 blocks of walkable headroom under the lowest bough (boughStartDy >= 3)
        int bend1Dy = Math.max(3, trunkHeight / 2);
        int bend2Dy = Math.max(bend1Dy + 2, trunkHeight - 1);
        int curX = tx;
        int curZ = tz;

        for (int dy = 1; dy <= trunkHeight; dy++) {
            int wy = groundY + dy;
            if (dy == bend1Dy || dy == bend2Dy) {
                placeLog(level, centerChunk, cursor, curX, wy, curZ, logVert, placedLogs);
                curX += windDir.getStepX();
                curZ += windDir.getStepZ();
                placeLog(level, centerChunk, cursor, curX, wy, curZ, logWind, placedLogs);
            } else {
                placeLog(level, centerChunk, cursor, curX, wy, curZ, logVert, placedLogs);
            }

            // Add lateral & leeward branch arms so the wide shade canopy stays tightly log-supported
            if (dy == bend1Dy || dy == bend1Dy + 2) {
                int armLeeX = curX + windDir.getStepX();
                int armLeeZ = curZ + windDir.getStepZ();
                placeLogAirOnly(level, centerChunk, cursor, armLeeX, wy, armLeeZ, logWind, placedLogs);

                for (int side : new int[]{-1, 1}) {
                    int sx = curX + sideDir.getStepX() * side;
                    int sz = curZ + sideDir.getStepZ() * side;
                    placeLogAirOnly(level, centerChunk, cursor, sx, wy, sz, logSide, placedLogs);
                }
            }
        }

        // 3. Layer asymmetric flag-krummholz Silver-Pine Leaves canopy (solid overhead shade deck!)
        int canopyBaseDy = Math.max(3, bend1Dy);
        for (int dy = canopyBaseDy; dy <= trunkHeight + 1; dy++) {
            double prog = (dy - canopyBaseDy) / (double) Math.max(1, (trunkHeight + 1) - canopyBaseDy);
            int spineShift = (dy >= bend2Dy) ? 2 : ((dy >= bend1Dy) ? 1 : 0);
            int centerLeafX = tx + windDir.getStepX() * spineShift;
            int centerLeafZ = tz + windDir.getStepZ() * spineShift;

            int minU = (prog < 0.65D) ? -1 : 0;
            int maxU = (prog < 0.45D) ? 2 : ((prog < 0.85D) ? 2 : 1);
            int maxV = (prog < 0.55D) ? 2 : 1;

            for (int u = minU; u <= maxU; u++) {
                for (int v = -maxV; v <= maxV; v++) {
                    // Taper outer corners into a natural wind-streamlined conifer silhouette
                    if (Math.abs(v) == maxV && (u == minU || u == maxU)) {
                        continue;
                    }
                    int lx = centerLeafX + windDir.getStepX() * u + sideDir.getStepX() * v;
                    int ly = groundY + dy;
                    int lz = centerLeafZ + windDir.getStepZ() * u + sideDir.getStepZ() * v;
                    if (MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, lx, ly, lz, leavesInit)) {
                        placedLeaves.add(new BlockPos(lx, ly, lz));
                    }
                }
            }
        }

        // Leeward leader tip
        int apexX = curX;
        int apexZ = curZ;
        if (MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                level, centerChunk, cursor, apexX, groundY + trunkHeight + 2, apexZ, leavesInit)) {
            placedLeaves.add(new BlockPos(apexX, groundY + trunkHeight + 2, apexZ));
        }

        // 4. Compute exact PERSISTENT=false & BFS DISTANCE (1..6) from placed logs
        MirageBlossomTaigaCushionFeature.refreshDecayableLeafDistances(
                level, centerChunk, placedLogs, placedLeaves);

        // 5. Dress the sheltered Podzol & Coarse Dirt root mat with Silver Needle Carpet,
        // Silver Wintergreen, and Fern
        for (int u = -2; u <= 3; u++) {
            for (int v = -2; v <= 2; v++) {
                if ((u == 0 && v == 0) || u * u + v * v > 9) {
                    continue;
                }
                int fx = tx + windDir.getStepX() * u + sideDir.getStepX() * v;
                int fz = tz + windDir.getStepZ() * u + sideDir.getStepZ() * v;
                int fgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                        level, centerChunk, cursor, fx, groundY, fz, 2, 2);
                if (fgy == Integer.MIN_VALUE) {
                    continue;
                }
                float roll = random.nextFloat();
                if (roll < 0.36F) {
                    MirageBlossomTaigaCushionFeature.tryPlaceNeedleCarpet(
                            level, centerChunk, cursor, fx, fgy + 1, fz, needleCarpet);
                } else if (roll < 0.54F) {
                    MirageBlossomTaigaCushionFeature.tryPlaceAlpineFlora(
                            level, centerChunk, cursor, random, fx, fgy + 1, fz, wintergreen, false);
                } else if (roll < 0.70F) {
                    MirageBlossomTaigaCushionFeature.tryPlaceAlpineFlora(
                            level, centerChunk, cursor, random, fx, fgy + 1, fz, fern, false);
                }
            }
        }

        return !placedLogs.isEmpty() && !placedLeaves.isEmpty();
    }

    private void placeLog(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState logState, List<BlockPos> placedLogs
    ) {
        MirageBlossomTaigaCushionFeature.safeSetBlock(level, centerChunk, cursor, x, y, z, logState);
        placedLogs.add(new BlockPos(x, y, z));
    }

    private void placeLogAirOnly(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState logState, List<BlockPos> placedLogs
    ) {
        if (MirageBlossomTaigaCushionFeature.safeSetAirOrCover(level, centerChunk, cursor, x, y, z, logState)) {
            placedLogs.add(new BlockPos(x, y, z));
        }
    }
}
