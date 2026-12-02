package ddraig.net.entropica.worldgen.feature.biome29;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #29 Natural Feature #10: Root-Hollow Forest Den ({@code spore_wood_alpine_root_hollow_den}).
 * Arched gnarled {@code Spore-Wood} &amp; {@code Silver-Pine Wood} root overhang sheltering a cozy
 * {@code 3x3} dry hollow floored in {@code Mycelial Taiga Loam} &amp; {@code Silver Needle Carpet}
 * with {@code 1-2} warm glowing {@code Yellow Spore Pod}s.
 */
public class RootHollowForestDenFeature extends Feature<NoneFeatureConfiguration> {

    public RootHollowForestDenFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int floorY = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 5, 10);
        if (floorY == Integer.MIN_VALUE || floorY + 7 >= level.getMaxY() - 1) {
            return false;
        }

        if (!SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx - 4, cz - 4)
                || !SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx + 4, cz + 4)) {
            return false;
        }

        // Verify gentle terrain contour across the 5x5 den footprint
        int minGy = floorY;
        int maxGy = floorY;
        for (int dx = -2; dx <= 2; dx += 2) {
            for (int dz = -2; dz <= 2; dz += 2) {
                int gy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, cx + dx, floorY, cz + dz, 3, 3);
                if (gy == Integer.MIN_VALUE) {
                    return false;
                }
                minGy = Math.min(minGy, gy);
                maxGy = Math.max(maxGy, gy);
            }
        }
        if (maxGy - minGy > 3) {
            return false;
        }

        Direction frontDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction rightDir = frontDir.getClockWise();

        // Check entrance clearance one step in front of the hollow doorway
        int doorOutX = cx + frontDir.getStepX() * 2;
        int doorOutZ = cz + frontDir.getStepZ() * 2;
        int doorGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, doorOutX, floorY, doorOutZ, 2, 2);
        if (doorGy == Integer.MIN_VALUE || doorGy > floorY + 1) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();
        BlockState sporeMoss = SporePodTaigaFloraMosaicFeature.frozenSporeMoss();
        BlockState mossCarpet = SporePodTaigaFloraMosaicFeature.frozenSporeMossCarpet();
        BlockState needleCarpet = SporePodTaigaFloraMosaicFeature.silverNeedleCarpet();
        BlockState polyporeTop = SporePodTaigaFloraMosaicFeature.goldenSporePolyporeSlab(SlabType.TOP);
        BlockState air = Blocks.AIR.defaultBlockState();

        BlockState sporeWoodY = SporePodTaigaFloraMosaicFeature.sporeWood(Direction.Axis.Y);
        BlockState sporeWoodCross = SporePodTaigaFloraMosaicFeature.sporeWood(rightDir.getAxis());
        BlockState silverWoodY = SporePodTaigaFloraMosaicFeature.silverPineWood(Direction.Axis.Y);
        BlockState silverWoodArch = SporePodTaigaFloraMosaicFeature.silverPineWood(frontDir.getAxis());

        // 1. Solid Mycelial Taiga Loam floor across the 3x3 interior + clear cozy 2-block-high dry air space
        for (int u = -1; u <= 1; u++) {
            for (int v = -1; v <= 1; v++) {
                int hx = toWorldX(cx, rightDir, frontDir, u, v);
                int hz = toWorldZ(cz, rightDir, frontDir, u, v);
                SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, hx, floorY, hz, stone, loam, 5);
                for (int clearH = 1; clearH <= 2; clearH++) {
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, hx, floorY + clearH, hz, air);
                }
            }
        }

        // Clear inviting front entryway (v == 2, u in -1..1)
        for (int u = -1; u <= 1; u++) {
            int ex = toWorldX(cx, rightDir, frontDir, u, 2);
            int ez = toWorldZ(cz, rightDir, frontDir, u, 2);
            int egy = Math.min(floorY, doorGy);
            SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, ex, egy, ez, stone, loam, 4);
            for (int clearH = 1; clearH <= 2; clearH++) {
                cursor.set(ex, floorY + clearH, ez);
                BlockState existing = level.getBlockState(cursor);
                if (SporePodTaigaFloraMosaicFeature.isNaturalAlpineGround(existing)
                        || SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(existing)) {
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, ex, floorY + clearH, ez, air);
                }
            }
        }

        // 2. Grounded gnarled root walls (left u=-2, right u=+2, back v=-2) & front root arch pillars (v=+2, u=+-2)
        for (int u = -2; u <= 2; u++) {
            for (int v = -2; v <= 2; v++) {
                if (Math.abs(u) <= 1 && Math.abs(v) <= 1) {
                    continue; // Interior 3x3 hollow
                }
                if (v == 2 && Math.abs(u) <= 1) {
                    continue; // Open front doorway
                }
                if (Math.abs(u) == 2 && Math.abs(v) == 2 && v == 2 && random.nextFloat() < 0.35F) {
                    continue; // Taper outer front root toes naturally
                }

                int wx = toWorldX(cx, rightDir, frontDir, u, v);
                int wz = toWorldZ(cz, rightDir, frontDir, u, v);
                BlockState underMat = (v == -2) ? coarseDirt : (random.nextBoolean() ? sporeMoss : loam);
                SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, floorY, wz, stone, underMat, 5);

                int wallH = (v == 2) ? 1 : ((Math.abs(u) == 2 && v == -2) ? 2 : 2);
                for (int h = 1; h <= wallH; h++) {
                    BlockState rootBlock = pickRootWood(random, h == 1, sporeWoodY, sporeWoodCross, silverWoodY, silverWoodArch);
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, wx, floorY + h, wz, rootBlock);
                }
            }
        }

        // 3. Arched gnarled root overhang roof (floorY + 3) + knotted root-stump crown (floorY + 4)
        for (int u = -2; u <= 2; u++) {
            for (int v = -2; v <= 1; v++) {
                if (Math.abs(u) == 2 && (v == 1 || v == -2)) {
                    continue; // Rounded roof silhouette
                }
                int rx = toWorldX(cx, rightDir, frontDir, u, v);
                int rz = toWorldZ(cz, rightDir, frontDir, u, v);
                BlockState archWood = (v == 1)
                        ? sporeWoodCross
                        : pickRootWood(random, false, sporeWoodY, sporeWoodCross, silverWoodY, silverWoodArch);
                SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, rx, floorY + 3, rz, archWood);

                // Cushion top of root roof with Frozen Spore Moss, Moss Carpet, or gnarled stump crown
                if (Math.abs(u) <= 1 && v <= 0) {
                    BlockState crown = (u == 0 && v == -1)
                            ? silverWoodY
                            : (random.nextFloat() < 0.65F ? sporeMoss : sporeWoodY);
                    SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, rx, floorY + 4, rz, crown);
                    if (random.nextFloat() < 0.55F) {
                        SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                                level, centerChunk, cursor, rx, floorY + 5, rz, mossCarpet);
                    }
                } else if (random.nextFloat() < 0.50F) {
                    SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                            level, centerChunk, cursor, rx, floorY + 4, rz, mossCarpet);
                }
            }
        }

        // Optional Polypore bracket framing the root-arch brow
        int browX = toWorldX(cx, rightDir, frontDir, random.nextBoolean() ? -1 : 1, 2);
        int browZ = toWorldZ(cz, rightDir, frontDir, random.nextBoolean() ? -1 : 1, 2);
        SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(
                level, centerChunk, cursor, browX, floorY + 3, browZ, polyporeTop);

        // 4. Furnish the cozy 3x3 dry hollow with 1..2 warm Yellow Spore Pods & Silver Needle Carpet
        int targetPods = 1 + random.nextInt(2); // 1..2 warm Yellow Spore Pods
        int podsPlaced = 0;
        int[][] podCorners = random.nextBoolean()
                ? new int[][]{{-1, -1}, {1, -1}, {0, -1}}
                : new int[][]{{1, -1}, {-1, -1}, {0, -1}};

        for (int[] pc : podCorners) {
            if (podsPlaced >= targetPods) {
                break;
            }
            int px = toWorldX(cx, rightDir, frontDir, pc[0], pc[1]);
            int pz = toWorldZ(cz, rightDir, frontDir, pc[0], pc[1]);
            BlockPos podPos = new BlockPos(px, floorY + 1, pz);
            BlockState podState = SporePodTaigaFloraMosaicFeature.yellowSporePod(random);
            if (SporePodTaigaFloraMosaicFeature.safeCanSurvive(podState, level, podPos)) {
                level.setBlock(podPos, podState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                podsPlaced++;
            }
        }

        for (int u = -1; u <= 1; u++) {
            for (int v = -1; v <= 1; v++) {
                int fx = toWorldX(cx, rightDir, frontDir, u, v);
                int fz = toWorldZ(cz, rightDir, frontDir, u, v);
                cursor.set(fx, floorY + 1, fz);
                if (level.getBlockState(cursor).isAir() && random.nextFloat() < 0.80F) {
                    SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                            level, centerChunk, cursor, fx, floorY + 1, fz, needleCarpet);
                }
            }
        }

        return true;
    }

    private int toWorldX(int cx, Direction rightDir, Direction frontDir, int u, int v) {
        return cx + rightDir.getStepX() * u + frontDir.getStepX() * v;
    }

    private int toWorldZ(int cz, Direction rightDir, Direction frontDir, int u, int v) {
        return cz + rightDir.getStepZ() * u + frontDir.getStepZ() * v;
    }

    private BlockState pickRootWood(
            RandomSource random, boolean verticalBias,
            BlockState sporeWoodY, BlockState sporeWoodCross, BlockState silverWoodY, BlockState silverWoodArch
    ) {
        float roll = random.nextFloat();
        if (verticalBias) {
            return roll < 0.55F ? sporeWoodY : silverWoodY;
        }
        if (roll < 0.34F) {
            return sporeWoodCross;
        }
        if (roll < 0.66F) {
            return silverWoodArch;
        }
        return roll < 0.84F ? sporeWoodY : silverWoodY;
    }
}
