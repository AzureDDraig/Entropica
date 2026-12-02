package ddraig.net.entropica.worldgen.feature.biome30;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #30 Natural Feature #4: Banded Silica-Quartz Tor ({@code mirage_peaks_silica_quartz_tor}).
 * Layered cold-alpine rock tor ({@code 6-10} blocks tall) horizontally stratified in
 * {@code Stone}, {@code Calcite}, {@code mirage_strata_stone}, and {@code vitreous_stone},
 * sculpted with natural stepped ledges of {@code mirage_strata_slab}.
 */
public class BandedSilicaQuartzTorFeature extends Feature<NoneFeatureConfiguration> {

    public BandedSilicaQuartzTorFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseY = MirageBlossomTaigaCushionFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 10);
        if (baseY == Integer.MIN_VALUE || baseY <= level.getMinY() + 8) {
            return false;
        }

        int torHeight = 6 + random.nextInt(5); // 6..10 blocks tall
        if (baseY + torHeight + 3 >= level.getMaxY() - 1) {
            return false;
        }

        if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx - 5, cz - 5)
                || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx + 5, cz + 5)) {
            return false;
        }

        // Check slope stability around tor perimeter
        int minPerimeterY = baseY;
        int maxPerimeterY = baseY;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int py = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor, cx + dir.getStepX() * 3, baseY, cz + dir.getStepZ() * 3, 4, 5);
            if (py == Integer.MIN_VALUE) {
                return false;
            }
            minPerimeterY = Math.min(minPerimeterY, py);
            maxPerimeterY = Math.max(maxPerimeterY, py);
        }
        if (maxPerimeterY - minPerimeterY > 5) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState strataStone = MirageBlossomTaigaCushionFeature.mirageStrataStone();
        BlockState vitreous = MirageBlossomTaigaCushionFeature.vitreousStone();
        BlockState strataSlabBot = MirageBlossomTaigaCushionFeature.mirageStrataSlab(SlabType.BOTTOM);

        // Two or three block-jointed tor stacks coalescing at a shared stratified plinth
        int subStacks = 2 + random.nextInt(2);
        double[][] stacks = new double[subStacks][4]; // [offsetX, offsetZ, baseRad, stackHeight]
        stacks[0] = new double[]{0.0D, 0.0D, 2.7D + random.nextDouble() * 0.6D, torHeight};
        for (int s = 1; s < subStacks; s++) {
            double ang = (Math.PI * 2.0D * s / subStacks) + (random.nextDouble() - 0.5D) * 0.7D;
            double dist = 1.6D + random.nextDouble() * 0.9D;
            stacks[s] = new double[]{
                    Math.cos(ang) * dist,
                    Math.sin(ang) * dist,
                    1.85D + random.nextDouble() * 0.65D,
                    Math.max(4, torHeight - 1 - random.nextInt(3))
            };
        }

        int strataPhase = random.nextInt(6);
        int anchorY = minPerimeterY;
        int[][] topBlockY = new int[11][11];
        for (int i = 0; i < 11; i++) {
            for (int j = 0; j < 11; j++) {
                topBlockY[i][j] = Integer.MIN_VALUE;
            }
        }

        for (int dy = 0; dy < torHeight; dy++) {
            int wy = anchorY + dy;
            BlockState bandBlock = horizontalStratum(wy + strataPhase, stone, calcite, strataStone, vitreous);
            // Weathering notch every 3rd bedding plane creates characteristic alpine tor tabular joints
            double beddingNotch = (Math.floorMod(wy + strataPhase, 3) == 2 && dy > 0 && dy < torHeight - 1)
                    ? -0.26D
                    : 0.08D;

            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    boolean insideAny = false;
                    for (double[] st : stacks) {
                        if (dy >= st[3]) {
                            continue;
                        }
                        double localProg = dy / st[3];
                        // Stepped tabular taper rather than smooth needle
                        double steppedRad = st[2] * (1.0D - 0.42D * Math.floor(localProg * 3.0D) / 3.0D) + beddingNotch;
                        double chebMix = 0.65D * Math.hypot(dx - st[0], dz - st[1])
                                + 0.35D * Math.max(Math.abs(dx - st[0]), Math.abs(dz - st[1]));
                        if (chebMix <= steppedRad) {
                            insideAny = true;
                            break;
                        }
                    }

                    if (!insideAny) {
                        continue;
                    }

                    int wx = cx + dx;
                    int wz = cz + dz;
                    if (dy == 0) {
                        MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                                level, centerChunk, cursor, wx, wy, wz, stone, bandBlock, 7);
                    } else {
                        // Ensure no upper tabular overhang block floats disconnected above a deep recess
                        cursor.set(wx, wy - 1, wz);
                        if (level.getBlockState(cursor).isAir()) {
                            boolean adjacentSupport = false;
                            for (Direction horiz : Direction.Plane.HORIZONTAL) {
                                cursor.set(wx + horiz.getStepX(), wy - 1, wz + horiz.getStepZ());
                                if (!level.getBlockState(cursor).isAir()) {
                                    adjacentSupport = true;
                                    break;
                                }
                            }
                            if (!adjacentSupport) {
                                continue;
                            }
                        }
                        MirageBlossomTaigaCushionFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, wy, wz, bandBlock);
                    }
                    topBlockY[dx + 5][dz + 5] = wy;
                }
            }
        }

        // Dress stepped ledges with Mirage Strata Slabs (and high-crag snow strictly at Y >= 162)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int topY = topBlockY[dx + 5][dz + 5];
                if (topY == Integer.MIN_VALUE) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;

                boolean nextToHigherStep = false;
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    int nx = dx + 5 + dir.getStepX();
                    int nz = dz + 5 + dir.getStepZ();
                    if (nx >= 0 && nx < 11 && nz >= 0 && nz < 11 && topBlockY[nx][nz] >= topY + 1) {
                        nextToHigherStep = true;
                        break;
                    }
                }

                if (nextToHigherStep && random.nextFloat() < 0.62F) {
                    MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, wx, topY + 1, wz, strataSlabBot);
                } else if (topY + 1 >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y
                        && random.nextFloat() < 0.38F) {
                    MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                            level, centerChunk, cursor, wx, topY + 1, wz);
                }
            }
        }

        return true;
    }

    private BlockState horizontalStratum(
            int yIndex, BlockState stone, BlockState calcite, BlockState strataStone, BlockState vitreous
    ) {
        return switch (Math.floorMod(yIndex, 6)) {
            case 0 -> stone;
            case 1 -> strataStone;
            case 2 -> calcite;
            case 3 -> vitreous;
            case 4 -> strataStone;
            default -> calcite;
        };
    }
}
