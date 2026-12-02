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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Biome #32 Natural Feature #6: Exposed Aegis-Quartz Wind-Rib
 * ({@code dust_scoured_alpine_aegis_quartz_wind_rib}).
 *
 * <p>Diagonal bedrock dike ({@code 7-11} blocks long) of {@code entropica:aegis_plated_stone},
 * {@link Blocks#SMOOTH_QUARTZ}, and {@code entropica:aegis_quartz_block} studded on exposed faces
 * with properly oriented {@code entropica:aegis_quartz_cluster} crystals
 * ({@code FACING} set to the outward air face, {@code WATERLOGGED = false}; {@code 100%} full cubes + clusters).</p>
 */
public class ExposedAegisQuartzWindRibFeature extends Feature<NoneFeatureConfiguration> {

    private static final Direction[] CLUSTER_DIRECTIONS = {
            Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    };

    public ExposedAegisQuartzWindRibFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int ribLength = 7 + random.nextInt(5); // 7..11 blocks long along diagonal strike
        int halfLen = ribLength / 2;

        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox - halfLen - 3, oz - halfLen - 3)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, ox + halfLen + 3, oz + halfLen + 3)) {
            return false;
        }

        int baseGy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 5, 8);
        if (baseGy == Integer.MIN_VALUE || baseGy <= level.getMinY() + 6 || baseGy + 8 >= level.getMaxY() - 1) {
            return false;
        }

        int dxStep = random.nextBoolean() ? 1 : -1;
        int dzStep = random.nextBoolean() ? 1 : -1;

        BlockState deepStone = Blocks.STONE.defaultBlockState();
        BlockState aegisPlated = DustScrubAegisFloraMosaicFeature.aegisPlatedStone();
        BlockState smoothQuartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState aegisQuartz = DustScrubAegisFloraMosaicFeature.aegisQuartzBlock();
        BlockState loess = DustScrubAegisFloraMosaicFeature.windScouredLoess();
        BlockState quartzRubble = DustScrubAegisFloraMosaicFeature.quartzRubble();

        List<BlockPos> exposedSpineBlocks = new ArrayList<>();
        int placedColumns = 0;

        // 1. Build continuous diagonal bedrock dike (with orthogonal L-joins so full cubes share faces cleanly)
        for (int i = 0; i < ribLength; i++) {
            int rel = i - halfLen;
            int rx = ox + dxStep * rel;
            int rz = oz + dzStep * rel;

            double t = i / (double) Math.max(1, ribLength - 1);
            double archProfile = Math.sin(t * Math.PI);
            int ribHeight = 1 + (int) Math.round(archProfile * (2 + random.nextInt(2))); // 1 at ends, 3..4 at crest

            int gy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, rx, baseGy, rz, 3, 4);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 4) {
                continue;
            }

            // Primary spine column
            DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, rx, gy, rz, deepStone, aegisPlated, 5);
            for (int dy = 1; dy <= ribHeight; dy++) {
                BlockState veinState;
                if (dy == ribHeight) {
                    veinState = (i % 2 == 0 || random.nextFloat() < 0.55F) ? aegisQuartz : smoothQuartz;
                } else if (dy >= 2) {
                    veinState = random.nextFloat() < 0.50F ? smoothQuartz : aegisPlated;
                } else {
                    veinState = random.nextFloat() < 0.68F ? aegisPlated : smoothQuartz;
                }
                DustScrubAegisFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, rx, gy + dy, rz, veinState);
                exposedSpineBlocks.add(new BlockPos(rx, gy + dy, rz));
            }
            placedColumns++;

            // Orthogonal country-rock / vein shoulder bridging consecutive diagonal steps
            if (i < ribLength - 1) {
                int jx = rx + dxStep;
                int jz = rz;
                int jgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, jx, gy, jz, 2, 3);
                if (jgy != Integer.MIN_VALUE && Math.abs(jgy - baseGy) <= 4) {
                    int shoulderH = Math.max(1, ribHeight - 1);
                    DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, jx, jgy, jz, deepStone, aegisPlated, 5);
                    for (int dy = 1; dy <= shoulderH; dy++) {
                        BlockState shState = (dy == shoulderH && random.nextFloat() < 0.45F)
                                ? smoothQuartz
                                : aegisPlated;
                        DustScrubAegisFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, jx, jgy + dy, jz, shState);
                        exposedSpineBlocks.add(new BlockPos(jx, jgy + dy, jz));
                    }
                }
            }

            // Scoured loess & quartz_rubble contact border at base of dike
            for (int side : new int[]{-1, 1}) {
                int bx = rx - dzStep * side;
                int bz = rz + dxStep * side;
                int bgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, bx, gy, bz, 2, 2);
                if (bgy != Integer.MIN_VALUE && Math.abs(bgy - gy) <= 2 && random.nextFloat() < 0.55F) {
                    BlockState margin = random.nextFloat() < 0.40F ? quartzRubble : loess;
                    DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, bx, bgy, bz, deepStone, margin, 4);
                }
            }
        }

        if (placedColumns < 4 || exposedSpineBlocks.isEmpty()) {
            return false;
        }

        // 2. Stud exposed outward air faces with properly oriented aegis_quartz_cluster crystals
        Collections.shuffle(exposedSpineBlocks, new java.util.Random(random.nextLong()));
        int targetClusters = 5 + random.nextInt(5); // 5..9 clusters
        int placedClusters = 0;

        for (BlockPos hostPos : exposedSpineBlocks) {
            if (placedClusters >= targetClusters) {
                break;
            }
            for (Direction outward : CLUSTER_DIRECTIONS) {
                if (outward != Direction.UP && random.nextFloat() < 0.45F) {
                    continue;
                }
                int cx = hostPos.getX() + outward.getStepX();
                int cy = hostPos.getY() + outward.getStepY();
                int cz = hostPos.getZ() + outward.getStepZ();
                cursor.set(cx, cy, cz);
                if (!level.getBlockState(cursor).isAir()) {
                    continue;
                }
                if (DustScrubAegisFloraMosaicFeature.tryPlaceAegisQuartzCluster(
                        level, centerChunk, cursor, cx, cy, cz, outward)) {
                    placedClusters++;
                    break;
                }
            }
        }

        // Fallback guarantee of at least 1 upward cluster on the dike crest if side faces were crowded
        if (placedClusters == 0) {
            for (BlockPos hostPos : exposedSpineBlocks) {
                if (DustScrubAegisFloraMosaicFeature.tryPlaceAegisQuartzCluster(
                        level, centerChunk, cursor,
                        hostPos.getX(), hostPos.getY() + 1, hostPos.getZ(), Direction.UP)) {
                    placedClusters++;
                    break;
                }
            }
        }

        return placedClusters >= 1;
    }
}
