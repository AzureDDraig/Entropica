package ddraig.net.entropica.worldgen.feature.biome31;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #31 Natural Feature #4: Weeping Amber-Willow Creek
 * ({@code amber_pine_vale_weeping_amber_willow_creek}).
 *
 * <p>Builds a leaning {@code 1x1x1} full-cube {@code entropica:amber_log} +
 * {@code entropica:frost_willow_leaves} + hanging {@code entropica:frost_willow_vines}
 * willow beside a small warm {@link Blocks#WATER} + {@code entropica:vitae_spring_stone}
 * pool and bank ({@code 0} stairs, {@code 0} slabs, {@code 0} bricks).</p>
 */
public class WeepingAmberWillowCreekFeature extends Feature<NoneFeatureConfiguration> {

    public WeepingAmberWillowCreekFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6 || baseGy + 14 >= level.getMaxY() - 1) {
            return false;
        }

        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox - 8, oz - 8)
                || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox + 8, oz + 8)) {
            return false;
        }

        Direction creekDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int poolCenterX = ox + creekDir.getStepX() * 3;
        int poolCenterZ = oz + creekDir.getStepZ() * 3;
        int poolRx = 3;
        int poolRz = 3;

        // Verify gentle bank relief across the willow base + warm creek pool pocket
        int minRimY = baseGy;
        int maxRimY = baseGy;
        for (int dx = -poolRx - 1; dx <= poolRx + 1; dx += poolRx + 1) {
            for (int dz = -poolRz - 1; dz <= poolRz + 1; dz += poolRz + 1) {
                int gy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, poolCenterX + dx, baseGy, poolCenterZ + dz, 3, 4);
                if (gy == Integer.MIN_VALUE) {
                    return false;
                }
                minRimY = Math.min(minRimY, gy);
                maxRimY = Math.max(maxRimY, gy);
            }
        }
        if (maxRimY - minRimY > 3) {
            return false;
        }

        int waterY = minRimY;
        int trunkBaseX = ox;
        int trunkBaseZ = oz;
        int trunkGroundY = Math.max(waterY, Math.min(baseGy, waterY + 1));

        int trunkHeight = 6 + random.nextInt(3); // 6..8 blocks tall
        for (int dy = 1; dy <= trunkHeight + 2; dy++) {
            cursor.set(trunkBaseX, trunkGroundY + dy, trunkBaseZ);
            if (!TaigaMarginPineBerryMosaicFeature.isCanopyOrCoverPassThrough(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState duff = TaigaMarginPineBerryMosaicFeature.resinousPineDuff();
        BlockState springStone = TaigaMarginPineBerryMosaicFeature.vitaeSpringStone();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState lilyPad = TaigaMarginPineBerryMosaicFeature.auroralLilyPad();
        BlockState sundew = TaigaMarginPineBerryMosaicFeature.amberSundew();
        BlockState blossom = TaigaMarginPineBerryMosaicFeature.amberNectarBlossom();
        BlockState logY = TaigaMarginPineBerryMosaicFeature.amberLog(Direction.Axis.Y);
        BlockState willowLeaves = TaigaMarginPineBerryMosaicFeature.frostWillowLeavesPersistent();
        Block willowVines = TaigaMarginPineBerryMosaicFeature.frostWillowVinesBlock();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Carve watertight warm Vitae Spring-Stone creek pool right beside the willow bank
        boolean[][] isWater = new boolean[2 * poolRx + 1][2 * poolRz + 1];
        List<BlockPos> bankSpots = new ArrayList<>();
        for (int dx = -poolRx; dx <= poolRx; dx++) {
            for (int dz = -poolRz; dz <= poolRz; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > 3.15D) {
                    continue;
                }
                int wx = poolCenterX + dx;
                int wz = poolCenterZ + dz;
                if (wx == trunkBaseX && wz == trunkBaseZ) {
                    continue;
                }
                boolean interiorWater = Math.abs(dx) <= 1 && Math.abs(dz) <= 1
                        || (dist <= 1.85D && Math.abs(dx) < poolRx && Math.abs(dz) < poolRz);
                if (interiorWater) {
                    isWater[dx + poolRx][dz + poolRz] = true;
                    TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, waterY - 1, wz, stone, springStone, 5);
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, waterY, wz, springStone);
                } else {
                    BlockState bankMat = random.nextFloat() < 0.42F
                            ? duff
                            : (random.nextFloat() < 0.65F ? podzol : (random.nextBoolean() ? gravel : springStone));
                    TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, waterY, wz, stone, bankMat, 5);
                    bankSpots.add(new BlockPos(wx, waterY + 1, wz));
                }

                for (int clearH = 1; clearH <= 3; clearH++) {
                    cursor.set(wx, waterY + clearH, wz);
                    BlockState above = level.getBlockState(cursor);
                    if (!above.isAir()
                            && (TaigaMarginPineBerryMosaicFeature.isNaturalValeGround(above)
                            || TaigaMarginPineBerryMosaicFeature.isReplaceableAirOrCover(above))) {
                        TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, waterY + clearH, wz, air);
                    }
                }
            }
        }

        List<BlockPos> waterSurface = new ArrayList<>();
        for (int dx = -(poolRx - 1); dx <= (poolRx - 1); dx++) {
            for (int dz = -(poolRz - 1); dz <= (poolRz - 1); dz++) {
                if (!isWater[dx + poolRx][dz + poolRz]) {
                    continue;
                }
                int wx = poolCenterX + dx;
                int wz = poolCenterZ + dz;
                boolean sealed = true;
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    cursor.set(wx + dir.getStepX(), waterY, wz + dir.getStepZ());
                    BlockState adj = level.getBlockState(cursor);
                    if (!adj.is(Blocks.WATER)
                            && (!adj.getFluidState().isEmpty() || !TaigaMarginPineBerryMosaicFeature.isNaturalValeGround(adj))) {
                        sealed = false;
                        break;
                    }
                }
                if (sealed) {
                    TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, waterY, wz, water);
                    waterSurface.add(new BlockPos(wx, waterY + 1, wz));
                }
            }
        }

        // 2. Grounded leaning 1x1x1 Amber-Log willow leaning gracefully over the warm creek
        TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, trunkBaseX, trunkGroundY, trunkBaseZ, stone, duff, 5);
        for (Direction rootDir : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            if (rootDir == creekDir) {
                continue;
            }
            int rx = trunkBaseX + rootDir.getStepX();
            int rz = trunkBaseZ + rootDir.getStepZ();
            TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, rx, trunkGroundY, rz, stone, logY, 4);
            TaigaMarginPineBerryMosaicFeature.safeSetAirOrCover(
                    level, centerChunk, cursor, rx, trunkGroundY + 1, rz, logY);
            break;
        }

        int baseY = trunkGroundY + 1;
        int bendStart = Math.max(3, trunkHeight / 2);
        int crownX = trunkBaseX;
        int crownZ = trunkBaseZ;

        for (int h = 0; h < trunkHeight; h++) {
            if (h == bendStart) {
                TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor, crownX, baseY + h, crownZ, logY);
                crownX += creekDir.getStepX();
                crownZ += creekDir.getStepZ();
            }
            TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                    level, centerChunk, cursor, crownX, baseY + h, crownZ, logY);
        }

        int topY = baseY + trunkHeight - 1;

        // Arching full-cube horizontal amber_log boughs
        List<Direction> boughDirs = Direction.Plane.HORIZONTAL.shuffledCopy(random);
        int boughCount = 3 + random.nextInt(2);
        for (int i = 0; i < boughCount && i < boughDirs.size(); i++) {
            Direction bDir = boughDirs.get(i);
            int boughY = (i < 2) ? topY : (topY - 1);
            BlockState axisLog = TaigaMarginPineBerryMosaicFeature.amberLog(bDir.getAxis());
            for (int step = 1; step <= 2; step++) {
                int bx = crownX + bDir.getStepX() * step;
                int bz = crownZ + bDir.getStepZ() * step;
                TaigaMarginPineBerryMosaicFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, bx, boughY, bz, axisLog);
            }
        }

        // 3. Rounded weeping Frost-Willow Leaves dome (overhanging topY so vines have overhead & inward leaf support)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.hypot(dx, dz) <= 2.15D) {
                    TaigaMarginPineBerryMosaicFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, crownX + dx, topY + 1, crownZ + dz, willowLeaves);
                }
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist <= 3.15D) {
                    TaigaMarginPineBerryMosaicFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, crownX + dx, topY, crownZ + dz, willowLeaves);
                }
                if (dist <= 2.35D) {
                    TaigaMarginPineBerryMosaicFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, crownX + dx, topY - 1, crownZ + dz, willowLeaves);
                }
            }
        }

        // 4. Hang 2..4 block Frost-Willow Vine curtains around the outer weeping rim
        for (Direction outwardDir : Direction.Plane.HORIZONTAL) {
            Direction inwardDir = outwardDir.getOpposite();
            Direction sideDir = outwardDir.getClockWise();
            for (int lateral = -2; lateral <= 2; lateral++) {
                if (Math.abs(lateral) == 2 && random.nextFloat() < 0.40F) {
                    continue;
                }
                int stepOut = (Math.abs(lateral) == 2) ? 2 : 3;
                int vx = crownX + outwardDir.getStepX() * stepOut + sideDir.getStepX() * lateral;
                int vz = crownZ + outwardDir.getStepZ() * stepOut + sideDir.getStepZ() * lateral;
                BlockPos startVinePos = new BlockPos(vx, topY - 1, vz);
                if (!level.getBlockState(startVinePos).isAir() && !level.getBlockState(startVinePos).is(Blocks.SNOW)) {
                    startVinePos = startVinePos.relative(outwardDir);
                }
                TaigaMarginPineBerryMosaicFeature.hangSupportedWillowVineCurtain(
                        level, centerChunk, startVinePos, inwardDir, willowVines, 2 + random.nextInt(3));
            }
        }

        // 5. Float 1..2 Auroral Lily-Pads & bloom Amber Sundew / Nectar Blossom along the creek bank
        for (BlockPos pad : waterSurface) {
            if (random.nextFloat() < 0.35F
                    && level.getBlockState(pad).isAir()
                    && TaigaMarginPineBerryMosaicFeature.safeCanSurvive(lilyPad, level, pad)) {
                level.setBlock(pad, lilyPad, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                break;
            }
        }
        for (BlockPos bank : bankSpots) {
            if (random.nextFloat() < 0.35F) {
                BlockState fl = random.nextBoolean() ? sundew : blossom;
                TaigaMarginPineBerryMosaicFeature.tryPlaceValeFlora(
                        level, centerChunk, cursor, random, bank.getX(), bank.getY(), bank.getZ(), fl, true);
            }
        }

        return true;
    }
}
