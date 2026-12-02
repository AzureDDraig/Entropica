package ddraig.net.entropica.worldgen.feature.biome28;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #28 Natural Feature #4: Fallen Fulgurite and Silver-Pine ({@code storm_swept_ridges_fallen_pine}).
 * Wind-toppled strictly horizontal ({@code RotatedPillarBlock.AXIS} = {@code Axis.X} or {@code Axis.Z},
 * {@code 5-8} blocks long, grounded along slope within {@code +-1} Y step) {@code Fulgurite Pine Log}
 * or {@code Silver-Pine Log} trunk with a ragged root-ball of {@code Coarse Dirt}/{@code Andesite}
 * and sparse {@code Fulgurite Bramble} and {@code Cryo-Static Shrub}.
 */
public class FallenFulguriteAndSilverPineFeature extends Feature<NoneFeatureConfiguration> {

    public FallenFulguriteAndSilverPineFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int startGroundY = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox, origin.getY(), oz, 6, 8);
        if (startGroundY == Integer.MIN_VALUE || startGroundY > 210) {
            return false;
        }

        int targetLen = 5 + random.nextInt(4); // 5..8 blocks long
        Direction bestDir = null;
        int bestLen = 0;

        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int valid = measureGroundedSlopeRun(level, centerChunk, cursor, ox, startGroundY, oz, candidate, targetLen);
            if (valid > bestLen) {
                bestLen = valid;
                bestDir = candidate;
            }
        }

        if (bestDir == null || bestLen < 5) {
            return false;
        }

        // Strictly horizontal log axis (Axis.X or Axis.Z, never Axis.Y!)
        Direction.Axis horizAxis = (bestDir.getAxis() == Direction.Axis.Z) ? Direction.Axis.Z : Direction.Axis.X;
        boolean fulguriteTrunk = random.nextFloat() < 0.55F;
        BlockState horizontalTrunk = fulguriteTrunk
                ? StormRidgeFloraMosaicFeature.fulguritePineLogHorizontal(horizAxis)
                : StormRidgeFloraMosaicFeature.silverPineLogHorizontal(horizAxis);
        if (horizontalTrunk.hasProperty(RotatedPillarBlock.AXIS)) {
            horizontalTrunk = horizontalTrunk.setValue(RotatedPillarBlock.AXIS, horizAxis);
        }

        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState fulguriteBramble = StormRidgeFloraMosaicFeature.fulguriteBramble();
        BlockState cryoShrub = StormRidgeFloraMosaicFeature.cryoStaticShrub();

        Direction rootBack = bestDir.getOpposite();
        Direction sideLeft = bestDir.getCounterClockWise();
        Direction sideRight = bestDir.getClockWise();

        // Grounded ragged root-ball of Coarse Dirt & Andesite at the windward uprooted base
        for (int rb = 0; rb <= 1; rb++) {
            for (int rs = -1; rs <= 1; rs++) {
                if (rb == 1 && Math.abs(rs) == 1 && random.nextBoolean()) {
                    continue;
                }
                int rx = ox + rootBack.getStepX() * rb + sideLeft.getStepX() * rs;
                int rz = oz + rootBack.getStepZ() * rb + sideLeft.getStepZ() * rs;
                if (rb == 0 && rs == 0) {
                    continue;
                }
                int rgy = StormRidgeFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, rx, startGroundY, rz, 2, 3);
                if (rgy == Integer.MIN_VALUE || Math.abs(rgy - startGroundY) > 2) {
                    continue;
                }
                BlockState rootMat = random.nextFloat() < 0.60F ? coarseDirt : andesite;
                StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, rx, rgy + 1, rz, stone, rootMat, 4);
                if (rb == 1 && rs == 0 && random.nextFloat() < 0.65F) {
                    StormRidgeFloraMosaicFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, rx, rgy + 2, rz, coarseDirt);
                }
            }
        }

        // Lay the 5..8 block horizontal trunk cleanly along the terrain within +-1 Y step per block
        int prevGroundY = startGroundY;
        int placedLogs = 0;
        for (int i = 0; i < bestLen; i++) {
            int lx = ox + bestDir.getStepX() * i;
            int lz = oz + bestDir.getStepZ() * i;
            int gy = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, lx, prevGroundY, lz, 1, 1);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - prevGroundY) > 1) {
                break;
            }
            prevGroundY = gy;
            int logY = gy + 1;

            // Reinforce solid natural bed directly beneath every log segment so zero segments ever float
            BlockState bedCap = (i <= 1 && random.nextFloat() < 0.50F)
                    ? coarseDirt
                    : level.getBlockState(new BlockPos(lx, gy, lz));
            if (!StormRidgeFloraMosaicFeature.isNaturalRidgeGround(bedCap)) {
                bedCap = andesite;
            }
            StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, lx, gy, lz, stone, bedCap, 4);

            StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, lx, logY, lz, horizontalTrunk);
            placedLogs++;

            // Sparse Fulgurite Bramble & Cryo-Static Shrub hunkered beside the fallen trunk
            if (random.nextFloat() < 0.42F) {
                Direction flank = random.nextBoolean() ? sideLeft : sideRight;
                int fx = lx + flank.getStepX();
                int fz = lz + flank.getStepZ();
                int fgy = StormRidgeFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, fx, gy, fz, 1, 2);
                if (fgy != Integer.MIN_VALUE && Math.abs(fgy - gy) <= 1) {
                    BlockState shrub = random.nextBoolean() ? fulguriteBramble : cryoShrub;
                    StormRidgeFloraMosaicFeature.tryPlaceSingleRidgeFlora(
                            level, centerChunk, cursor, random, fx, fgy + 1, fz, shrub, true);
                }
            }
        }

        return placedLogs >= 5;
    }

    private int measureGroundedSlopeRun(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            int ox, int startGroundY, int oz, Direction dir, int maxLen
    ) {
        int prevY = startGroundY;
        int len = 0;
        for (int i = 0; i < maxLen; i++) {
            int lx = ox + dir.getStepX() * i;
            int lz = oz + dir.getStepZ() * i;
            int gy = StormRidgeFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, lx, prevY, lz, 1, 1);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - prevY) > 1) {
                break;
            }
            cursor.set(lx, gy + 1, lz);
            if (!StormRidgeFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                break;
            }
            prevY = gy;
            len++;
        }
        return len;
    }
}
