package ddraig.net.entropica.worldgen.feature.biome39;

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
import java.util.List;

/**
 * Biome #39 Feature #5: Lodestone Steppe Tor ({@code static_steppe_lodestone_tor}).
 * Builds a rugged pure-cube prairie boulder outcrop ({@code r = 2..3}, height {@code 2..4}) of
 * {@code steppe_turf_stone}, {@code Blocks.BASALT}, {@code Blocks.TUFF}, and 1-2
 * {@code Blocks.RAW_IRON_BLOCK} / {@code shattered_fulgurite} cubes crowned with 1-2
 * {@code lodestone_lichen_mat}s on top.
 */
public class LodestoneSteppeTorFeature extends Feature<NoneFeatureConfiguration> {

    public LodestoneSteppeTorFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int radius = 2 + random.nextInt(2); // r = 2..3
        if (!Biome39FeatureHelper.isWithinWriteWindow(center, ox - (radius + 2), oz - (radius + 2))
                || !Biome39FeatureHelper.isWithinWriteWindow(center, ox + (radius + 2), oz + (radius + 2))) {
            return false;
        }

        int baseY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        int peakH = 2 + random.nextInt(3); // height 2..4 above baseY
        if (baseY == Integer.MIN_VALUE || baseY + peakH + 3 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dy = 1; dy <= peakH + 1; dy++) {
            cursor.set(ox, baseY + dy, oz);
            if (!Biome39FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState turfStone = Biome39FeatureHelper.steppeTurfStone();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState rawIron = Blocks.RAW_IRON_BLOCK.defaultBlockState();
        BlockState shattered = Biome39FeatureHelper.shatteredFulgurite();

        Direction ridgeDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int rx = ridgeDir.getStepX();
        int rz = ridgeDir.getStepZ();

        int maxCoreNodes = 1 + random.nextInt(2); // 1..2 magnetic/shattered strike cubes
        int placedCoreNodes = 0;
        List<int[]> lichenTopCandidates = new ArrayList<>();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distSq = dx * dx + dz * dz;
                int maxDistSq = radius * radius + 1;
                if (distSq > maxDistSq) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;
                int gy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, wx, baseY, wz, 2, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 3) {
                    continue;
                }

                int colH;
                if (dx == 0 && dz == 0) {
                    colH = peakH;
                } else if (dx == rx && dz == rz) {
                    colH = Math.max(2, peakH - 1);
                } else if (distSq <= 2) {
                    colH = Math.max(1, peakH - 1 - random.nextInt(2));
                } else if (distSq <= radius * radius - 1) {
                    colH = 1 + (peakH >= 4 && random.nextInt(3) == 0 ? 1 : 0);
                } else {
                    if (random.nextInt(3) == 0) {
                        continue;
                    }
                    colH = 1;
                }

                // Grounded stone foundation so the tor never overhangs uneven prairie turf
                BlockState collarCap = (colH == 1 && distSq >= 4 && random.nextBoolean()) ? turfStone : tuff;
                Biome39FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, tuff, collarCap, 4);

                int topWorldY = baseY + colH;
                int startWorldY = Math.min(gy + 1, baseY + 1);
                boolean topAllowsLichen = true;

                for (int y = startWorldY; y <= topWorldY; y++) {
                    boolean isTop = (y == topWorldY);
                    BlockState blockChoice;
                    if (isTop && placedCoreNodes < maxCoreNodes
                            && ((dx == rx && dz == rz) || (dx == 0 && dz == 0 && maxCoreNodes == 2))) {
                        if (placedCoreNodes == 0) {
                            blockChoice = random.nextBoolean() ? rawIron : shattered;
                        } else {
                            blockChoice = shattered;
                        }
                        placedCoreNodes++;
                        if (blockChoice == rawIron) {
                            topAllowsLichen = false;
                        }
                    } else if (isTop && colH == 1 && random.nextInt(3) == 0) {
                        blockChoice = turfStone;
                    } else {
                        blockChoice = ((dx + dz + y) & 1) == 0 ? basalt : tuff;
                    }
                    Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, y, wz, blockChoice);
                }

                if (topAllowsLichen && colH >= 1) {
                    lichenTopCandidates.add(new int[]{wx, topWorldY + 1, wz, colH});
                }
            }
        }

        // Guarantee at least 1 raw_iron_block or shattered_fulgurite cube if ridge cell was skipped
        if (placedCoreNodes == 0) {
            BlockState core = random.nextBoolean() ? rawIron : shattered;
            Biome39FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + Math.max(1, peakH - 1), oz, core);
        }

        // Prioritize upper tor ledges & crest for 1-2 lodestone_lichen_mat rosettes
        lichenTopCandidates.sort((a, b) -> Integer.compare(b[3], a[3]));
        int targetLichen = 1 + random.nextInt(2);
        int placedLichen = 0;
        for (int[] cand : lichenTopCandidates) {
            if (placedLichen >= targetLichen) {
                break;
            }
            if (Biome39FeatureHelper.tryPlaceLodestoneLichenMatDirect(
                    level, center, cursor, cand[0], cand[1], cand[2])) {
                placedLichen++;
            }
        }

        return true;
    }
}
