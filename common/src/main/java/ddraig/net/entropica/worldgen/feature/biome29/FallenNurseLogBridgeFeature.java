package ddraig.net.entropica.worldgen.feature.biome29;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #29 Natural Feature #5: Fallen Nurse-Log Bridge ({@code spore_wood_alpine_nurse_log_bridge}).
 * Grounded strictly horizontal ({@code Axis.X} or {@code Axis.Z}, {@code 6-10} blocks long) fallen
 * {@code Silver-Pine Log} or {@code Spore-Wood Log} trunk resting solidly on terrain or shallow gully
 * banks ({@code 0} floating ends), topped with {@code Frozen Spore Moss Carpet}, {@code Yellow Spore Pod}s,
 * {@code Brown Mushroom}s, and side {@code Golden Spore Polypore Slab} brackets.
 */
public class FallenNurseLogBridgeFeature extends Feature<NoneFeatureConfiguration> {

    public FallenNurseLogBridgeFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int startGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox, origin.getY(), oz, 5, 10);
        if (startGy == Integer.MIN_VALUE || startGy > 215) {
            return false;
        }

        int desiredMaxLen = 6 + random.nextInt(5); // 6..10 blocks long
        Direction chosenDir = null;
        int chosenLen = 0;
        boolean gullySpan = false;
        int[] profileGy = null;

        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            for (int tryLen = desiredMaxLen; tryLen >= 6; tryLen--) {
                int[] spanGy = evaluateGullyBridgeSpan(level, centerChunk, cursor, ox, startGy, oz, candidate, tryLen);
                if (spanGy != null) {
                    chosenDir = candidate;
                    chosenLen = tryLen;
                    gullySpan = true;
                    profileGy = spanGy;
                    break;
                }
            }
            if (chosenDir != null) {
                break;
            }
        }

        if (chosenDir == null) {
            for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
                int[] slopeGy = evaluateGroundedContourRun(level, centerChunk, cursor, ox, startGy, oz, candidate, desiredMaxLen);
                if (slopeGy != null && slopeGy.length > chosenLen) {
                    chosenDir = candidate;
                    chosenLen = slopeGy.length;
                    gullySpan = false;
                    profileGy = slopeGy;
                }
            }
        }

        if (chosenDir == null || chosenLen < 6 || profileGy == null) {
            return false;
        }

        // Strictly horizontal trunk orientation (Axis.X or Axis.Z, never Axis.Y!)
        Direction.Axis horizAxis = (chosenDir.getAxis() == Direction.Axis.Z) ? Direction.Axis.Z : Direction.Axis.X;
        boolean silverPine = random.nextFloat() < 0.55F;
        BlockState horizontalLog = silverPine
                ? SporePodTaigaFloraMosaicFeature.silverPineLog(horizAxis)
                : SporePodTaigaFloraMosaicFeature.sporeWoodLog(horizAxis);
        if (horizontalLog.hasProperty(RotatedPillarBlock.AXIS)) {
            horizontalLog = horizontalLog.setValue(RotatedPillarBlock.AXIS, horizAxis);
        }
        BlockState rootBark = silverPine
                ? SporePodTaigaFloraMosaicFeature.silverPineWood(horizAxis)
                : SporePodTaigaFloraMosaicFeature.sporeWood(horizAxis);

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();
        BlockState sporeMoss = SporePodTaigaFloraMosaicFeature.frozenSporeMoss();
        BlockState mossCarpet = SporePodTaigaFloraMosaicFeature.frozenSporeMossCarpet();
        BlockState brownMushroom = Blocks.BROWN_MUSHROOM.defaultBlockState();
        BlockState polyporeTop = SporePodTaigaFloraMosaicFeature.goldenSporePolyporeSlab(SlabType.TOP);
        BlockState polyporeBot = SporePodTaigaFloraMosaicFeature.goldenSporePolyporeSlab(SlabType.BOTTOM);

        Direction rootBack = chosenDir.getOpposite();
        Direction sideLeft = chosenDir.getCounterClockWise();
        Direction sideRight = chosenDir.getClockWise();

        int bridgeLevelY = Math.max(profileGy[0], profileGy[chosenLen - 1]) + 1;

        // Grounded uprooted root-ball cushion at the base end (i == 0)
        for (int rs = -1; rs <= 1; rs++) {
            int rx = ox + rootBack.getStepX() + sideLeft.getStepX() * rs;
            int rz = oz + rootBack.getStepZ() + sideLeft.getStepZ() * rs;
            int rgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, rx, profileGy[0], rz, 2, 2);
            if (rgy != Integer.MIN_VALUE && Math.abs(rgy - profileGy[0]) <= 1) {
                BlockState mat = (rs == 0) ? rootBark : (random.nextBoolean() ? loam : coarseDirt);
                SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, rx, rgy + 1, rz, stone, mat, 4);
            }
        }

        int placedLogs = 0;
        for (int i = 0; i < chosenLen; i++) {
            int lx = ox + chosenDir.getStepX() * i;
            int lz = oz + chosenDir.getStepZ() * i;
            int logY = gullySpan ? bridgeLevelY : (profileGy[i] + 1);

            // Guarantee BOTH ends (and every grounded contour segment) rest solidly on terrain with 0 floating ends!
            boolean mustAnchorBed = !gullySpan || i == 0 || i == chosenLen - 1 || profileGy[i] >= logY - 1;
            if (mustAnchorBed) {
                BlockState bedCap = (i == 0 || i == chosenLen - 1)
                        ? (random.nextBoolean() ? loam : sporeMoss)
                        : level.getBlockState(new BlockPos(lx, logY - 1, lz));
                if (!SporePodTaigaFloraMosaicFeature.isNaturalAlpineGround(bedCap)) {
                    bedCap = loam;
                }
                SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, lx, logY - 1, lz, stone, bedCap, 5);
            }

            SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, lx, logY, lz, horizontalLog);
            placedLogs++;

            // Nurse-log crown flora: Frozen Spore Moss Carpet, Yellow Spore Pods & Brown Mushrooms
            BlockPos topPos = new BlockPos(lx, logY + 1, lz);
            cursor.set(lx, logY + 1, lz);
            if (SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, lx, lz)
                    && SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))
                    && level.getBlockState(cursor).getFluidState().isEmpty()) {
                float topRoll = random.nextFloat();
                BlockState pod = SporePodTaigaFloraMosaicFeature.yellowSporePod(random);
                if (topRoll < 0.24F && SporePodTaigaFloraMosaicFeature.safeCanSurvive(pod, level, topPos)) {
                    level.setBlock(topPos, pod, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                } else if (topRoll < 0.44F && SporePodTaigaFloraMosaicFeature.safeCanSurvive(brownMushroom, level, topPos)) {
                    level.setBlock(topPos, brownMushroom, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                } else if (topRoll < 0.84F && SporePodTaigaFloraMosaicFeature.safeCanSurvive(mossCarpet, level, topPos)) {
                    level.setBlock(topPos, mossCarpet, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }

            // Side Golden Spore Polypore Slab brackets + mossy flank Yellow Spore Pods
            for (Direction flank : new Direction[]{sideLeft, sideRight}) {
                int sx = lx + flank.getStepX();
                int sz = lz + flank.getStepZ();
                if (!SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, sx, sz)) {
                    continue;
                }
                cursor.set(sx, logY, sz);
                if (level.getBlockState(cursor).isAir() && random.nextFloat() < 0.34F) {
                    BlockState bracket = random.nextFloat() < 0.65F ? polyporeTop : polyporeBot;
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, sx, logY, sz, bracket);
                } else if (random.nextFloat() < 0.25F) {
                    int fgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, sx, logY - 1, sz, 1, 2);
                    if (fgy != Integer.MIN_VALUE && Math.abs(fgy - (logY - 1)) <= 1) {
                        SporePodTaigaFloraMosaicFeature.tryPlaceSingleTaigaFlora(
                                level, centerChunk, cursor, random, sx, fgy + 1, sz,
                                SporePodTaigaFloraMosaicFeature.yellowSporePod(random), true);
                    }
                }
            }
        }

        return placedLogs >= 6;
    }

    private int[] evaluateGullyBridgeSpan(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int ox, int startGy, int oz, Direction dir, int len
    ) {
        int endX = ox + dir.getStepX() * (len - 1);
        int endZ = oz + dir.getStepZ() * (len - 1);
        int endGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, endX, startGy, endZ, 1, 1);
        if (endGy == Integer.MIN_VALUE || Math.abs(endGy - startGy) > 1) {
            return null;
        }

        int bridgeY = Math.max(startGy, endGy) + 1;
        int[] heights = new int[len];
        boolean hasDip = false;

        for (int i = 0; i < len; i++) {
            int lx = ox + dir.getStepX() * i;
            int lz = oz + dir.getStepZ() * i;
            int gy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, lx, bridgeY - 1, lz, 1, 3);
            if (gy == Integer.MIN_VALUE || gy > bridgeY - 1 || bridgeY - 1 - gy > 2) {
                return null;
            }
            cursor.set(lx, bridgeY, lz);
            if (!SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                return null;
            }
            if (gy < bridgeY - 1) {
                hasDip = true;
            }
            heights[i] = gy;
        }
        return hasDip ? heights : null;
    }

    private int[] evaluateGroundedContourRun(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int ox, int startGy, int oz, Direction dir, int maxLen
    ) {
        int[] temp = new int[maxLen];
        int prevY = startGy;
        int count = 0;
        for (int i = 0; i < maxLen; i++) {
            int lx = ox + dir.getStepX() * i;
            int lz = oz + dir.getStepZ() * i;
            int gy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, lx, prevY, lz, 1, 1);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - prevY) > 1) {
                break;
            }
            cursor.set(lx, gy + 1, lz);
            if (!SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                break;
            }
            prevY = gy;
            temp[count++] = gy;
        }
        if (count < 6) {
            return null;
        }
        int[] out = new int[count];
        System.arraycopy(temp, 0, out, 0, count);
        return out;
    }
}
