package ddraig.net.entropica.worldgen.feature.biome31;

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
import java.util.Collections;
import java.util.List;

/**
 * Biome #31 Natural Feature #1: Twin-Crown Old-Growth Amber Pine
 * ({@code amber_pine_vale_twin_crown_old_growth}).
 *
 * <p>Places a massive {@code 2x2} Twin-Crown Amber-Resin Pine ({@code amber_pine_log},
 * {@code amber_pine_wood}, {@code amber_pine_leaves}) surrounded by a {@code 4-6} block
 * collar of {@code entropica:resinous_pine_duff}, {@link Blocks#PODZOL}, and {@code 2-4}
 * small natural flush pools/patches of {@code entropica:seeping_pine_pitch}
 * (strictly {@code 0} stairs, {@code 0} slabs, {@code 0} bricks).</p>
 */
public class TwinCrownOldGrowthAmberPineFeature extends Feature<NoneFeatureConfiguration> {

    public TwinCrownOldGrowthAmberPineFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int collarRadius = 4 + random.nextInt(3); // 4..6 block duff & pitch collar

        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, tx - collarRadius - 2, tz - collarRadius - 2)
                || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, tx + collarRadius + 3, tz + collarRadius + 3)) {
            return false;
        }

        int g00 = TaigaMarginPineBerryMosaicFeature.findGroundYNear(level, centerChunk, cursor, tx, origin.getY(), tz, 5, 8);
        int g10 = TaigaMarginPineBerryMosaicFeature.findGroundYNear(level, centerChunk, cursor, tx + 1, origin.getY(), tz, 5, 8);
        int g01 = TaigaMarginPineBerryMosaicFeature.findGroundYNear(level, centerChunk, cursor, tx, origin.getY(), tz + 1, 5, 8);
        int g11 = TaigaMarginPineBerryMosaicFeature.findGroundYNear(level, centerChunk, cursor, tx + 1, origin.getY(), tz + 1, 5, 8);
        if (g00 == Integer.MIN_VALUE || g10 == Integer.MIN_VALUE || g01 == Integer.MIN_VALUE || g11 == Integer.MIN_VALUE) {
            return false;
        }

        int minG = Math.min(Math.min(g00, g10), Math.min(g01, g11));
        int maxG = Math.max(Math.max(g00, g10), Math.max(g01, g11));
        if (maxG - minG > 3) {
            return false;
        }
        int groundY = minG;

        int primaryHeight = 18 + random.nextInt(6); // 18..23 blocks tall
        int secondaryHeight = primaryHeight - 2 - random.nextInt(3);
        if (groundY <= level.getMinY() + 6 || groundY + primaryHeight + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= primaryHeight; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!TaigaMarginPineBerryMosaicFeature.isCanopyOrCoverPassThrough(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState duff = TaigaMarginPineBerryMosaicFeature.resinousPineDuff();
        BlockState pitch = TaigaMarginPineBerryMosaicFeature.seepingPinePitch();
        BlockState logY = TaigaMarginPineBerryMosaicFeature.amberPineLog(Direction.Axis.Y);
        BlockState woodY = TaigaMarginPineBerryMosaicFeature.amberPineWood(Direction.Axis.Y);
        BlockState leaves = TaigaMarginPineBerryMosaicFeature.amberPineLeavesDecayable(1);
        BlockState blossom = TaigaMarginPineBerryMosaicFeature.amberNectarBlossom();
        BlockState sundew = TaigaMarginPineBerryMosaicFeature.amberSundew();

        // 1. Lay the 4..6 block collar of Resinous Pine Duff & Podzol around the 2x2 trunk center
        List<BlockPos> pitchCandidates = new ArrayList<>();
        double centerOff = 0.5D;
        for (int dx = -collarRadius; dx <= collarRadius + 1; dx++) {
            for (int dz = -collarRadius; dz <= collarRadius + 1; dz++) {
                double dist = Math.hypot(dx - centerOff, dz - centerOff);
                if (dist > collarRadius + 0.35D) {
                    continue;
                }
                int x = tx + dx;
                int z = tz + dz;
                int gy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, x, groundY, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - groundY) > 4) {
                    continue;
                }
                cursor.set(x, gy, z);
                if (EntropicaFloraGroundHelper.isAnyIce(level.getBlockState(cursor))) {
                    continue;
                }

                BlockState collarSoil = (dist <= collarRadius * 0.68D || random.nextFloat() < 0.62F) ? duff : podzol;
                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, gy, z, stone, collarSoil, 4);
                TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(level, centerChunk, cursor, x, gy + 1, z);

                if (dist >= 2.0D && dist <= collarRadius - 1.1D) {
                    pitchCandidates.add(new BlockPos(x, gy, z));
                }
            }
        }

        // 2. Embed 1..2 small natural flush pools/patches of Seeping Pine Pitch inside the duff collar
        if (!pitchCandidates.isEmpty()) {
            Collections.shuffle(pitchCandidates, new java.util.Random(random.nextLong()));
            int targetPatches = 1 + random.nextInt(2); // 1..2 natural pitch patches
            int patchesPlaced = 0;
            List<BlockPos> chosenCenters = new ArrayList<>();

            for (BlockPos cand : pitchCandidates) {
                if (patchesPlaced >= targetPatches) {
                    break;
                }
                boolean tooClose = false;
                for (BlockPos prev : chosenCenters) {
                    if (cand.distSqr(prev) < 6.0D) {
                        tooClose = true;
                        break;
                    }
                }
                if (tooClose || !isFlushCollarPocket(level, cursor, cand.getX(), cand.getY(), cand.getZ())) {
                    continue;
                }

                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, cand.getX(), cand.getY(), cand.getZ(), stone, pitch, 3);
                TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(
                        level, centerChunk, cursor, cand.getX(), cand.getY() + 1, cand.getZ());

                // Expand 1..2 adjacent full-cube cells for organic 2..3 block pitch puddles
                int extraCells = random.nextInt(3);
                for (Direction dir : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
                    if (extraCells <= 0) {
                        break;
                    }
                    int nx = cand.getX() + dir.getStepX();
                    int nz = cand.getZ() + dir.getStepZ();
                    if (Math.hypot(nx - (tx + 0.5D), nz - (tz + 0.5D)) < 1.8D) {
                        continue;
                    }
                    if (isFlushCollarPocket(level, cursor, nx, cand.getY(), nz)) {
                        TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                                level, centerChunk, cursor, nx, cand.getY(), nz, stone, pitch, 3);
                        TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(
                                level, centerChunk, cursor, nx, cand.getY() + 1, nz);
                        extraCells--;
                    }
                }

                chosenCenters.add(cand);
                patchesPlaced++;
            }
        }

        // 3. Build grounded 2x2 lower trunk (-2..splitY) + pure 1x1x1 amber_pine_wood root buttresses
        List<BlockPos> placedLogs = new ArrayList<>();
        List<BlockPos> placedLeaves = new ArrayList<>();
        int splitY = 5 + random.nextInt(3); // 5..7 for high walkable clearance

        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = -2; dy <= splitY; dy++) {
                    int lx = tx + dx;
                    int ly = groundY + dy;
                    int lz = tz + dz;
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(level, centerChunk, cursor, lx, ly, lz, logY);
                    if (dy >= 0) {
                        placedLogs.add(new BlockPos(lx, ly, lz));
                    }
                }
            }
        }

        int[][] rootOffsets = {{-1, 0}, {2, 1}, {0, -1}, {1, 2}};
        for (int[] r : rootOffsets) {
            int rx = tx + r[0];
            int rz = tz + r[1];
            int rTop = random.nextBoolean() ? 1 : 2;
            TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, rx, groundY, rz, stone, woodY, 4);
            for (int dy = 1; dy <= rTop; dy++) {
                TaigaMarginPineBerryMosaicFeature.safeSetBlock(level, centerChunk, cursor, rx, groundY + dy, rz, woodY);
                placedLogs.add(new BlockPos(rx, groundY + dy, rz));
            }
        }

        // 4. Twin forked upper trunks diverging cleanly into two spire crowns
        boolean splitAlongX = random.nextBoolean();
        int aBaseX = tx + (splitAlongX ? 1 : 0);
        int aBaseZ = tz + (splitAlongX ? 0 : 1);
        int bBaseX = tx + (splitAlongX ? 0 : 1);
        int bBaseZ = tz + (splitAlongX ? 1 : 0);

        int aTopX = aBaseX + (splitAlongX ? 2 : 0);
        int aTopZ = aBaseZ + (splitAlongX ? 0 : 2);
        int bTopX = bBaseX - (splitAlongX ? 2 : 0);
        int bTopZ = bBaseZ - (splitAlongX ? 0 : 2);

        buildForkedCrown(
                level, centerChunk, cursor, aBaseX, aBaseZ, aTopX, aTopZ,
                groundY, splitY, primaryHeight, logY, woodY, leaves, placedLogs, placedLeaves);
        buildForkedCrown(
                level, centerChunk, cursor, bBaseX, bBaseZ, bTopX, bTopZ,
                groundY, splitY, secondaryHeight, logY, woodY, leaves, placedLogs, placedLeaves);

        TaigaMarginPineBerryMosaicFeature.refreshDecayableLeafDistances(level, centerChunk, placedLogs, placedLeaves);

        // 5. Light scatter of Amber Nectar Blossom & Amber Sundew on the warm resinous duff collar
        for (int i = 0; i < 6; i++) {
            int fx = tx + random.nextInt(collarRadius * 2 + 1) - collarRadius;
            int fz = tz + random.nextInt(collarRadius * 2 + 1) - collarRadius;
            int fgy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(level, centerChunk, cursor, fx, groundY, fz, 2, 3);
            if (fgy != Integer.MIN_VALUE) {
                cursor.set(fx, fgy, fz);
                if (!level.getBlockState(cursor).is(pitch.getBlock())) {
                    BlockState fl = random.nextBoolean() ? blossom : sundew;
                    TaigaMarginPineBerryMosaicFeature.tryPlaceValeFlora(
                            level, centerChunk, cursor, random, fx, fgy + 1, fz, fl, false);
                }
            }
        }

        return true;
    }

    private static void buildForkedCrown(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int baseX, int baseZ, int topX, int topZ,
            int groundY, int splitY, int topDy,
            BlockState logY, BlockState woodY, BlockState leaves,
            List<BlockPos> placedLogs, List<BlockPos> placedLeaves
    ) {
        for (int dy = splitY + 1; dy <= topDy - 1; dy++) {
            double stepT = Math.min(1.0D, (dy - splitY) / 3.0D);
            int cx = (int) Math.round(baseX + (topX - baseX) * stepT);
            int cz = (int) Math.round(baseZ + (topZ - baseZ) * stepT);
            BlockState trunkState = dy <= splitY + 2 ? woodY : logY;
            TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                    level, centerChunk, cursor, cx, groundY + dy, cz, trunkState);
            placedLogs.add(new BlockPos(cx, groundY + dy, cz));
        }

        int crownStart = splitY + 2;
        for (int dy = crownStart; dy <= topDy; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, topDy - crownStart);
            double whorlMod = ((dy - crownStart) % 3 == 2) ? 0.68D : 1.0D;
            double maxRad = (3.2D * (1.0D - Math.pow(prog, 0.85D)) + 0.6D) * whorlMod;
            int bound = (int) Math.ceil(maxRad);

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    if (dx == 0 && dz == 0 && dy <= topDy - 1) {
                        continue;
                    }
                    if (Math.hypot(dx, dz) <= maxRad) {
                        int lx = topX + dx;
                        int ly = groundY + dy;
                        int lz = topZ + dz;
                        if (placeTreeLeaf(level, centerChunk, cursor, lx, ly, lz, leaves)) {
                            placedLeaves.add(new BlockPos(lx, ly, lz));
                        }
                    }
                }
            }
        }

        for (int tip = 1; tip <= 2; tip++) {
            int ly = groundY + topDy + tip;
            if (placeTreeLeaf(level, centerChunk, cursor, topX, ly, topZ, leaves)) {
                placedLeaves.add(new BlockPos(topX, ly, topZ));
            }
        }
    }

    private static boolean placeTreeLeaf(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState leaves
    ) {
        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, x, z)
                || y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        if (existing.getFluidState().isEmpty()
                && TaigaMarginPineBerryMosaicFeature.isCanopyOrCoverPassThrough(existing)
                && !TaigaMarginPineBerryMosaicFeature.isLogBlock(existing)) {
            level.setBlock(cursor, leaves, 2);
            return true;
        }
        return false;
    }

    private static boolean isFlushCollarPocket(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int y, int z) {
        cursor.set(x, y + 1, z);
        if (!TaigaMarginPineBerryMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
            return false;
        }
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
