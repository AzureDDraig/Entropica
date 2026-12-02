package ddraig.net.entropica.worldgen.feature.biome29;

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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Biome #29 Natural Feature #2: Ice-Edge Spore-Wood Grove ({@code spore_wood_alpine_ice_edge_grove}).
 * {@code 2-3} crooked leaning {@code Spore-Wood Log} &amp; {@code Spore-Wood} trees ({@code 6-9} blocks tall)
 * with rounded {@code Frozen Spore Leaves} canopies and hanging {@code Golden Pine-Beard} strands poised
 * over a small grounded rim of {@code Spore-Glazed Ice}, {@code Frozen Spore Moss}, and {@code Yellow Spore Pod}s.
 */
public class IceEdgeSporeWoodGroveFeature extends Feature<NoneFeatureConfiguration> {

    public IceEdgeSporeWoodGroveFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx - 7, cz - 7)
                || !SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx + 7, cz + 7)) {
            return false;
        }

        int centerGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 5, 10);
        if (centerGy == Integer.MIN_VALUE || centerGy + 13 >= level.getMaxY() - 1) {
            return false;
        }

        // Verify gentle terrain contour across the grove footprint before modifying ground
        int minGy = centerGy;
        int maxGy = centerGy;
        for (int dx = -3; dx <= 3; dx += 3) {
            for (int dz = -3; dz <= 3; dz += 3) {
                int gy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, cx + dx, centerGy, cz + dz, 3, 4);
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

        int targetTrees = 2 + random.nextInt(2); // 2..3 crooked Spore-Wood trees
        List<BlockPos> treeBases = new ArrayList<>();
        double baseAngle = random.nextDouble() * Math.PI * 2.0D;

        for (int idx = 0; idx < 6 && treeBases.size() < targetTrees; idx++) {
            double ang = baseAngle + idx * (Math.PI * 2.0D / Math.max(3, targetTrees + (idx >= 3 ? 3 : 0)));
            double dist = 2.3D + random.nextDouble() * 1.1D;
            int tx = cx + (int) Math.round(Math.cos(ang) * dist);
            int tz = cz + (int) Math.round(Math.sin(ang) * dist);

            boolean tooClose = false;
            for (BlockPos existing : treeBases) {
                if (existing.distManhattan(new BlockPos(tx, centerGy, tz)) < 3) {
                    tooClose = true;
                    break;
                }
            }
            if (tooClose) {
                continue;
            }

            int tgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, tx, centerGy, tz, 3, 3);
            if (tgy == Integer.MIN_VALUE || Math.abs(tgy - centerGy) > 2) {
                continue;
            }
            if (hasTreeHeadroom(level, cursor, tx, tgy + 1, tz, 9)) {
                treeBases.add(new BlockPos(tx, tgy, tz));
            }
        }

        if (treeBases.size() < 2) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState sporeGlazedIce = SporePodTaigaFloraMosaicFeature.sporeGlazedIce();
        BlockState frozenSporeMoss = SporePodTaigaFloraMosaicFeature.frozenSporeMoss();
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();
        BlockState mossCarpet = SporePodTaigaFloraMosaicFeature.frozenSporeMossCarpet();

        // 1. Grounded center rim of Spore-Glazed Ice encircled by Frozen Spore Moss & Mycelial Taiga Loam
        List<BlockPos> mossCollar = new ArrayList<>();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double norm = Math.hypot(dx, dz);
                if (norm > 4.15D) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                int gy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, x, centerGy, z, 3, 3);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }

                boolean isTreeRootCell = false;
                for (BlockPos tb : treeBases) {
                    if (Math.abs(tb.getX() - x) <= 0 && Math.abs(tb.getZ() - z) <= 0) {
                        isTreeRootCell = true;
                        break;
                    }
                }

                if (!isTreeRootCell && norm <= 1.75D) {
                    SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, gy, z, stone, sporeGlazedIce, 4);
                } else {
                    BlockState collarCap = (norm <= 3.0D || random.nextFloat() < 0.65F) ? frozenSporeMoss : loam;
                    SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, gy, z, stone, collarCap, 4);
                    mossCollar.add(new BlockPos(x, gy, z));
                }
            }
        }

        // 2. Grow 2..3 crooked leaning Spore-Wood trees (6..9 blocks tall) leaning toward/over the ice rim
        int treesBuilt = 0;
        for (BlockPos treeGround : treeBases) {
            int trunkHeight = 6 + random.nextInt(4); // 6..9 blocks tall
            Direction leanDir = directionTowardCenter(treeGround.getX(), treeGround.getZ(), cx, cz, random);
            if (growLeaningSporeWoodTree(level, centerChunk, cursor, random,
                    treeGround.getX(), treeGround.getY() + 1, treeGround.getZ(), trunkHeight, leanDir)) {
                treesBuilt++;
            }
        }

        // 3. Scatter Yellow Spore Pods & Frozen Spore Moss Carpet along the mossy ice-edge collar (never on bare ice)
        if (!mossCollar.isEmpty()) {
            Collections.shuffle(mossCollar, new java.util.Random(random.nextLong()));
            int podsTarget = 3 + random.nextInt(4); // 3..6 pods
            int podsPlaced = 0;
            for (BlockPos pos : mossCollar) {
                if (podsPlaced < podsTarget && random.nextFloat() < 0.55F) {
                    if (SporePodTaigaFloraMosaicFeature.tryPlaceSingleTaigaFlora(
                            level, centerChunk, cursor, random,
                            pos.getX(), pos.getY() + 1, pos.getZ(),
                            SporePodTaigaFloraMosaicFeature.yellowSporePod(random), false)) {
                        podsPlaced++;
                    }
                } else if (random.nextFloat() < 0.32F) {
                    SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                            level, centerChunk, cursor, pos.getX(), pos.getY() + 1, pos.getZ(), mossCarpet);
                }
            }
        }

        return treesBuilt >= 2;
    }

    private boolean hasTreeHeadroom(
            WorldGenLevel level, BlockPos.MutableBlockPos cursor, int bx, int baseY, int bz, int maxH
    ) {
        for (int dy = 0; dy <= maxH; dy++) {
            cursor.set(bx, baseY + dy, bz);
            if (!SporePodTaigaFloraMosaicFeature.isCanopyOrFoliagePassThrough(level.getBlockState(cursor))) {
                return false;
            }
        }
        return true;
    }

    private Direction directionTowardCenter(int tx, int tz, int cx, int cz, RandomSource random) {
        int dx = cx - tx;
        int dz = cz - tz;
        if (Math.abs(dx) > Math.abs(dz)) {
            return dx > 0 ? Direction.EAST : Direction.WEST;
        }
        if (Math.abs(dz) > 0) {
            return dz > 0 ? Direction.SOUTH : Direction.NORTH;
        }
        return Direction.Plane.HORIZONTAL.getRandomDirection(random);
    }

    private boolean growLeaningSporeWoodTree(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor, RandomSource random,
            int baseX, int baseY, int baseZ, int trunkHeight, Direction leanDir
    ) {
        BlockState allBarkWood = SporePodTaigaFloraMosaicFeature.sporeWood(Direction.Axis.Y);
        BlockState verticalLog = SporePodTaigaFloraMosaicFeature.sporeWoodLog(Direction.Axis.Y);
        BlockState leaves = SporePodTaigaFloraMosaicFeature.frozenSporeLeavesPersistent();
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();

        // Ensure solid soil beneath the root core
        SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, baseX, baseY - 1, baseZ, Blocks.STONE.defaultBlockState(), loam, 4);

        // Flared all-bark Spore-Wood root buttresses
        for (Direction rootDir : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            if (random.nextFloat() < 0.65F) {
                int rx = baseX + rootDir.getStepX();
                int rz = baseZ + rootDir.getStepZ();
                int rgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, rx, baseY - 1, rz, 1, 2);
                if (rgy != Integer.MIN_VALUE && Math.abs(rgy - (baseY - 1)) <= 1) {
                    SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(level, centerChunk, cursor, rx, rgy + 1, rz, allBarkWood);
                }
            }
        }

        // Crooked leaning Spore-Wood trunk
        int bendStart = Math.max(2, trunkHeight / 2);
        int crownX = baseX;
        int crownZ = baseZ;
        List<BlockPos> trunkNodes = new ArrayList<>();

        for (int h = 0; h < trunkHeight; h++) {
            if (h == bendStart) {
                SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, crownX, baseY + h, crownZ, allBarkWood);
                crownX += leanDir.getStepX();
                crownZ += leanDir.getStepZ();
            }
            BlockState seg = (h == 0 || h == bendStart) ? allBarkWood : verticalLog;
            SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, crownX, baseY + h, crownZ, seg);
            if (h >= 1 && h <= trunkHeight - 2) {
                trunkNodes.add(new BlockPos(crownX, baseY + h, crownZ));
            }
        }

        int topY = baseY + trunkHeight - 1;

        // 1..2 crooked upper Spore-Wood limbs
        int limbCount = 1 + random.nextInt(2);
        List<Direction> limbDirs = Direction.Plane.HORIZONTAL.shuffledCopy(random);
        for (int i = 0; i < limbCount && i < limbDirs.size(); i++) {
            Direction lDir = limbDirs.get(i);
            int ly = topY - 1 - (i % 2);
            int lx = crownX + lDir.getStepX();
            int lz = crownZ + lDir.getStepZ();
            SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(
                    level, centerChunk, cursor, lx, ly, lz,
                    SporePodTaigaFloraMosaicFeature.sporeWoodLog(lDir.getAxis()));
        }

        // Rounded Frozen Spore Leaves dome canopy
        List<BlockPos> rimLeaves = new ArrayList<>();
        int lowerRad = (trunkHeight >= 8) ? 3 : 2;
        for (int dx = -lowerRad; dx <= lowerRad; dx++) {
            for (int dz = -lowerRad; dz <= lowerRad; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist <= lowerRad + 0.25D) {
                    if (dist > lowerRad - 0.30D && random.nextFloat() < 0.30F) {
                        continue;
                    }
                    int lx = crownX + dx;
                    int lz = crownZ + dz;
                    if (SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, lx, topY - 1, lz, leaves) && dist >= 1.5D) {
                        rimLeaves.add(new BlockPos(lx, topY - 1, lz));
                    }
                }
            }
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 && Math.abs(dz) == 2 && random.nextFloat() < 0.65F) {
                    continue;
                }
                SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, crownX + dx, topY, crownZ + dz, leaves);
            }
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextFloat() < 0.35F) {
                    continue;
                }
                SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, crownX + dx, topY + 1, crownZ + dz, leaves);
                if (random.nextFloat() < 0.30F) {
                    SporePodTaigaFloraMosaicFeature.tryDustWithSnow(
                            level, centerChunk, cursor, crownX + dx, topY + 2, crownZ + dz);
                }
            }
        }

        // Optional Spore Fungal Shelf Cap on trunk
        if (!trunkNodes.isEmpty() && random.nextFloat() < 0.70F) {
            BlockPos node = trunkNodes.get(random.nextInt(trunkNodes.size()));
            for (Direction out : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
                int sx = node.getX() + out.getStepX();
                int sz = node.getZ() + out.getStepZ();
                cursor.set(sx, node.getY(), sz);
                if (level.getBlockState(cursor).isAir()) {
                    BlockState shelf = SporePodTaigaFloraMosaicFeature.sporeFungalShelfFacing(out);
                    BlockPos shelfPos = new BlockPos(sx, node.getY(), sz);
                    if (SporePodTaigaFloraMosaicFeature.safeCanSurvive(shelf, level, shelfPos)) {
                        SporePodTaigaFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, sx, node.getY(), sz, shelf);
                    }
                    break;
                }
            }
        }

        // Hanging Golden Pine-Beard strands beneath the rounded canopy edge
        if (!rimLeaves.isEmpty()) {
            Collections.shuffle(rimLeaves, new java.util.Random(random.nextLong()));
            int beardTarget = 2 + random.nextInt(2); // 2..3 strands per tree
            int placed = 0;
            for (BlockPos leaf : rimLeaves) {
                if (placed >= beardTarget) {
                    break;
                }
                int len = 1 + random.nextInt(3);
                if (SporePodTaigaFloraMosaicFeature.placeHangingPineBeardStrand(
                        level, centerChunk, cursor, leaf.getX(), leaf.getY() - 1, leaf.getZ(), len) > 0) {
                    placed++;
                }
            }
        }

        return true;
    }
}
