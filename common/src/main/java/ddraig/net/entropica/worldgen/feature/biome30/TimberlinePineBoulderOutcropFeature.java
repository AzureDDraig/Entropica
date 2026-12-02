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
 * Biome #30 Natural Feature #6: Timberline Pine Boulder Outcrop ({@code mirage_peaks_timberline_pine_outcrop}).
 * Placed at or below timberline ({@code Y <= 156}): rugged {@code Andesite} &amp; {@code Diorite}
 * boulder cluster embraced by gnarled {@code silver_pine_log} roots and low {@code silver_pine_leaves}
 * / {@code spruce_leaves} boughs, surrounded by {@code Coarse Dirt}, {@code Podzol}, {@code fern},
 * and {@code silver_wintergreen}.
 */
public class TimberlinePineBoulderOutcropFeature extends Feature<NoneFeatureConfiguration> {

    private static final int MAX_TIMBERLINE_OUTCROP_Y = 156;

    public TimberlinePineBoulderOutcropFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 5, 8);
        if (baseGy == Integer.MIN_VALUE
                || baseGy > MAX_TIMBERLINE_OUTCROP_Y
                || baseGy <= level.getMinY() + 8
                || baseGy + 9 >= level.getMaxY() - 1) {
            return false;
        }

        if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx - 5, cz - 5)
                || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx + 5, cz + 5)) {
            return false;
        }

        cursor.set(cx, baseGy, cz);
        if (EntropicaFloraGroundHelper.isAnyIce(level.getBlockState(cursor))) {
            return false;
        }

        Direction rootDir = null;
        int rootGy = Integer.MIN_VALUE;
        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int rgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx + candidate.getStepX() * 2, baseGy, cz + candidate.getStepZ() * 2, 3, 3);
            if (rgy != Integer.MIN_VALUE && Math.abs(rgy - baseGy) <= 2) {
                rootDir = candidate;
                rootGy = rgy;
                break;
            }
        }
        if (rootDir == null) {
            return false;
        }

        Direction sideDir = rootDir.getClockWise();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();

        BlockState silverLogY = MirageBlossomTaigaCushionFeature.silverPineLog(Direction.Axis.Y);
        BlockState silverLogRoot = MirageBlossomTaigaCushionFeature.silverPineLog(rootDir.getAxis());
        BlockState silverWoodSide = MirageBlossomTaigaCushionFeature.silverPineWood(sideDir.getAxis());
        BlockState spruceLogY = MirageBlossomTaigaCushionFeature.spruceLog(Direction.Axis.Y);
        BlockState silverLeaves = MirageBlossomTaigaCushionFeature.silverPineLeavesDecayable(1);
        BlockState spruceLeaves = MirageBlossomTaigaCushionFeature.spruceLeavesDecayable(1);

        BlockState fern = Blocks.FERN.defaultBlockState();
        BlockState wintergreen = MirageBlossomTaigaCushionFeature.silverWintergreen(true);
        BlockState needleCarpet = MirageBlossomTaigaCushionFeature.silverNeedleCarpet();

        // 1. Lay Coarse Dirt & Podzol timberline soil apron around the outcrop
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 11) {
                    continue;
                }
                int sx = cx + dx;
                int sz = cz + dz;
                int sgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                        level, centerChunk, cursor, sx, baseGy, sz, 2, 3);
                if (sgy == Integer.MIN_VALUE || Math.abs(sgy - baseGy) > 3) {
                    continue;
                }
                BlockState soil = random.nextFloat() < 0.56F ? podzol : coarseDirt;
                MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, sx, sgy, sz, stone, soil, 4);
            }
        }

        // 2. Construct rugged Andesite & Diorite main boulder + companion shoulder boulder
        int boulderHeight = 2 + random.nextInt(2); // 2..3 blocks above ground
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextFloat() < 0.35F) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                int bgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                        level, centerChunk, cursor, bx, baseGy, bz, 2, 3);
                if (bgy == Integer.MIN_VALUE) {
                    continue;
                }
                int colTop = baseGy + ((dx == 0 && dz == 0) ? boulderHeight : Math.max(1, boulderHeight - 1));
                MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, bgy, bz, stone, andesite, 6);
                for (int y = bgy + 1; y <= colTop; y++) {
                    BlockState rock = pickBoulderRock(random, y == bgy + 1, andesite, diorite, mossyCobble);
                    MirageBlossomTaigaCushionFeature.safeSetBlock(level, centerChunk, cursor, bx, y, bz, rock);
                }
            }
        }

        // Secondary satellite boulder offset to one side
        int satX = cx - rootDir.getStepX() + sideDir.getStepX();
        int satZ = cz - rootDir.getStepZ() + sideDir.getStepZ();
        int satGy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                level, centerChunk, cursor, satX, baseGy, satZ, 2, 2);
        if (satGy != Integer.MIN_VALUE) {
            MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, satX, satGy, satZ, stone, diorite, 5);
            MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                    level, centerChunk, cursor, satX, satGy + 1, satZ, random.nextBoolean() ? diorite : andesite);
        }

        // 3. Clambering gnarled Silver-Pine logs/roots embracing the boulder + stunted conifer crown
        List<BlockPos> placedLogs = new ArrayList<>();
        List<BlockPos> placedLeaves = new ArrayList<>();

        int trunkBaseX = cx + rootDir.getStepX() * 2;
        int trunkBaseZ = cz + rootDir.getStepZ() * 2;
        MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, trunkBaseX, rootGy, trunkBaseZ, stone, podzol, 5);

        // Root arm gripping directly over the boulder flank
        int gripX = cx + rootDir.getStepX();
        int gripZ = cz + rootDir.getStepZ();
        int gripY = Math.max(rootGy + 1, baseGy + 1);
        MirageBlossomTaigaCushionFeature.safeSetBlock(level, centerChunk, cursor, gripX, gripY, gripZ, silverLogRoot);
        placedLogs.add(new BlockPos(gripX, gripY, gripZ));

        // Lateral root hugging side of boulder
        int hugX = gripX - sideDir.getStepX();
        int hugZ = gripZ - sideDir.getStepZ();
        if (MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                level, centerChunk, cursor, hugX, gripY, hugZ, silverWoodSide)) {
            placedLogs.add(new BlockPos(hugX, gripY, hugZ));
        }

        int pineHeight = 4 + random.nextInt(3); // 4..6 blocks tall timberline pine
        boolean mixSpruce = random.nextFloat() < 0.35F;
        BlockState mainTrunkLog = mixSpruce ? spruceLogY : silverLogY;

        for (int dy = 1; dy <= pineHeight; dy++) {
            int py = rootGy + dy;
            MirageBlossomTaigaCushionFeature.safeSetBlock(
                    level, centerChunk, cursor, trunkBaseX, py, trunkBaseZ,
                    dy == 1 ? silverLogY : mainTrunkLog);
            placedLogs.add(new BlockPos(trunkBaseX, py, trunkBaseZ));
        }

        // Low windswept Silver-Pine & Spruce leaf boughs draping across the boulder shoulder
        for (int dy = 2; dy <= pineHeight + 1; dy++) {
            int rad = (dy <= pineHeight - 1) ? 2 : 1;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    if (dy == pineHeight + 1 && (Math.abs(dx) + Math.abs(dz) > 1)) {
                        continue;
                    }
                    int lx = trunkBaseX + dx;
                    int ly = rootGy + dy;
                    int lz = trunkBaseZ + dz;
                    BlockState leafChoice = (mixSpruce && random.nextFloat() < 0.40F) ? spruceLeaves : silverLeaves;
                    if (MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, lx, ly, lz, leafChoice)) {
                        placedLeaves.add(new BlockPos(lx, ly, lz));
                    }
                }
            }
        }

        // Extra low krummholz tuft right above the root-gripped boulder crest
        int crestY = baseGy + boulderHeight + 1;
        if (MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                level, centerChunk, cursor, gripX, gripY + 1, gripZ, silverLeaves)) {
            placedLeaves.add(new BlockPos(gripX, gripY + 1, gripZ));
        }
        if (Math.abs(crestY - (gripY + 1)) <= 1
                && MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, cx, crestY, cz, silverLeaves)) {
            placedLeaves.add(new BlockPos(cx, crestY, cz));
        }

        // Refresh exact PERSISTENT=false & DISTANCE (1..6) from placed logs
        MirageBlossomTaigaCushionFeature.refreshDecayableLeafDistances(
                level, centerChunk, placedLogs, placedLeaves);

        // 4. Surround boulder & roots with Fern, Silver Wintergreen, and Silver Needle Carpet
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 11) {
                    continue;
                }
                int fx = cx + dx;
                int fz = cz + dz;
                int fgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                        level, centerChunk, cursor, fx, baseGy, fz, 2, 3);
                if (fgy == Integer.MIN_VALUE) {
                    continue;
                }
                float roll = random.nextFloat();
                if (roll < 0.24F) {
                    MirageBlossomTaigaCushionFeature.tryPlaceAlpineFlora(
                            level, centerChunk, cursor, random, fx, fgy + 1, fz, fern, false);
                } else if (roll < 0.44F) {
                    MirageBlossomTaigaCushionFeature.tryPlaceAlpineFlora(
                            level, centerChunk, cursor, random, fx, fgy + 1, fz, wintergreen, false);
                } else if (roll < 0.66F) {
                    MirageBlossomTaigaCushionFeature.tryPlaceNeedleCarpet(
                            level, centerChunk, cursor, fx, fgy + 1, fz, needleCarpet);
                }
            }
        }

        return !placedLogs.isEmpty() && !placedLeaves.isEmpty();
    }

    private BlockState pickBoulderRock(
            RandomSource random, boolean basalCourse,
            BlockState andesite, BlockState diorite, BlockState mossyCobble
    ) {
        float roll = random.nextFloat();
        if (basalCourse && roll < 0.22F) {
            return mossyCobble;
        }
        return roll < 0.56F ? andesite : diorite;
    }
}
