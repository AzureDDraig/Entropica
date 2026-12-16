package ddraig.net.entropica.worldgen.feature.biome46;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Biome #46 Feature #4: Fata-Morgana Mirror Basin ({@code shimmering_glade_mirror_basin}).
 *
 * <p>Watertight {@code 5x5} to {@code 7x7} shallow crystal-clear {@link Blocks#WATER}
 * Fata-Morgana mirror pool collared seamlessly at {@code >= waterY} by {@code entropica:glass_sand},
 * {@code entropica:overgrown_aureate_calcite}, and {@code entropica:vitae_moss} (anchored over
 * solid {@code vitreous_stone} / {@code overgrown_stone} foundations so zero water ever leaks
 * and zero {@code glass_sand} ever collapses), rimmed with {@code 2-4}
 * {@code shimmering_mirage_blossom} and {@code sun_dew_prism_lily} blooms.
 */
public class ShimmeringGladeMirrorBasinFeature extends Feature<NoneFeatureConfiguration> {

    public ShimmeringGladeMirrorBasinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeMirrorBasinFeature() {
        super(NoneFeatureConfiguration.CODEC);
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

        int sizeRoll = random.nextInt(3); // 0 -> 5x5 (-2..2), 1 -> 6x6 (-2..3), 2 -> 7x7 (-3..3)
        int minOff = (sizeRoll == 2) ? -3 : -2;
        int maxOff = (sizeRoll == 0) ? 2 : 3;

        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox + minOff - 1, oz + minOff - 1)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + maxOff + 1, oz + maxOff + 1)) {
            return false;
        }

        int refGroundY = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (refGroundY == Integer.MIN_VALUE || refGroundY <= level.getMinY() + 5) {
            return false;
        }

        int span = (maxOff - minOff + 3);
        int[][] groundGrid = new int[span][span];
        int minGroundY = Integer.MAX_VALUE;
        int maxGroundY = Integer.MIN_VALUE;

        for (int dx = minOff - 1; dx <= maxOff + 1; dx++) {
            for (int dz = minOff - 1; dz <= maxOff + 1; dz++) {
                int gy = Biome46FeatureHelper.findGladeGroundYNear(
                        level, center, cursor, ox + dx, refGroundY, oz + dz, 2, 2);
                if (gy == Integer.MIN_VALUE) {
                    return false;
                }
                groundGrid[dx - (minOff - 1)][dz - (minOff - 1)] = gy;
                if (gy < minGroundY) {
                    minGroundY = gy;
                }
                if (gy > maxGroundY) {
                    maxGroundY = gy;
                }
            }
        }

        // Only place mirror basins in gentle glade hollows where relief across footprint is <= 2 blocks
        if (maxGroundY - minGroundY > 2) {
            return false;
        }

        int waterY = minGroundY;
        double centerShift = (sizeRoll == 1) ? 0.5D : 0.0D;
        double waterRadSq = switch (sizeRoll) {
            case 0 -> 2.15D; // rounded 3x3 mirror sheet inside 5x5 collar
            case 1 -> 3.35D; // rounded 4x4 mirror sheet inside 6x6 collar
            default -> 4.65D; // rounded 5x5 mirror sheet inside 7x7 collar
        };
        double collarRadSq = switch (sizeRoll) {
            case 0 -> 6.4D;
            case 1 -> 8.8D;
            default -> 11.6D;
        };

        // Strictly keep water cells at least 1 block inside minOff..maxOff so all 8 neighbors are collared inside minOff..maxOff
        Set<Long> waterCells = new HashSet<>(16);
        for (int dx = minOff + 1; dx <= maxOff - 1; dx++) {
            for (int dz = minOff + 1; dz <= maxOff - 1; dz++) {
                double dSq = Math.pow(dx - centerShift, 2) + Math.pow(dz - centerShift, 2);
                if (dSq <= waterRadSq) {
                    waterCells.add(packLocal(dx, dz));
                }
            }
        }
        if (waterCells.isEmpty()) {
            waterCells.add(packLocal(0, 0));
        }

        BlockState glassSand = Biome46FeatureHelper.glassSand();
        BlockState vitreous = Biome46FeatureHelper.vitreousStone();
        BlockState aureateCalcite = Biome46FeatureHelper.overgrownAureateCalcite();
        BlockState vitaeMoss = Biome46FeatureHelper.vitaeMoss();
        BlockState overgrown = Biome46FeatureHelper.overgrownStone();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Carve crystal-clear shallow mirror water sheet over non-collapsing vitreous_stone & glass_sand bed
        for (int dx = minOff; dx <= maxOff; dx++) {
            for (int dz = minOff; dz <= maxOff; dz++) {
                if (!waterCells.contains(packLocal(dx, dz))) {
                    continue;
                }
                int wx = ox + dx;
                int wz = oz + dz;
                int localG = groundGrid[dx - (minOff - 1)][dz - (minOff - 1)];

                BlockState bedSurface = (random.nextInt(3) == 0) ? vitreous : glassSand;
                Biome46FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 2, wz, vitreous);
                Biome46FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY - 1, wz, vitreous, bedSurface, 2);
                Biome46FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY, wz, water);

                int clearTop = Math.max(waterY + 2, localG + 1);
                for (int cy = waterY + 1; cy <= clearTop; cy++) {
                    cursor.set(wx, cy, wz);
                    if (!Biome46FeatureHelper.isCanopyOrTrunkBlock(level.getBlockState(cursor))) {
                        Biome46FeatureHelper.safeSetBlock(level, center, cursor, wx, cy, wz, air);
                    }
                }
            }
        }

        if (random.nextBoolean()) {
            Biome46FeatureHelper.safeSetBlock(level, center, cursor, ox, waterY + 1, oz, Blocks.LILY_PAD.defaultBlockState());
        }

        // 2. Place seamless watertight glass_sand, overgrown_aureate_calcite & vitae_moss collar at >= waterY
        List<BlockPos> rimFloraSpots = new ArrayList<>(20);
        for (int dx = minOff; dx <= maxOff; dx++) {
            for (int dz = minOff; dz <= maxOff; dz++) {
                if (waterCells.contains(packLocal(dx, dz))) {
                    continue;
                }
                boolean bordersWater = false;
                for (int nx = -1; nx <= 1 && !bordersWater; nx++) {
                    for (int nz = -1; nz <= 1; nz++) {
                        if (waterCells.contains(packLocal(dx + nx, dz + nz))) {
                            bordersWater = true;
                            break;
                        }
                    }
                }

                double distSq = Math.pow(dx - centerShift, 2) + Math.pow(dz - centerShift, 2);
                if (!bordersWater && distSq > collarRadSq) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;
                int localG = groundGrid[dx - (minOff - 1)][dz - (minOff - 1)];
                int collarY = bordersWater ? waterY : Math.max(localG, waterY);

                BlockState rimCap;
                if (bordersWater) {
                    int roll = random.nextInt(10);
                    if (roll < 4) {
                        rimCap = glassSand;
                    } else if (roll < 7) {
                        rimCap = aureateCalcite;
                    } else {
                        rimCap = vitaeMoss;
                    }
                } else {
                    rimCap = random.nextBoolean() ? vitaeMoss : aureateCalcite;
                }

                for (int fy = waterY - 2; fy < collarY; fy++) {
                    Biome46FeatureHelper.safeSetBlock(level, center, cursor, wx, fy, wz,
                            fy == waterY - 2 ? overgrown : vitreous);
                }
                Biome46FeatureHelper.fillFoundationDown(level, center, cursor, wx, collarY, wz, vitreous, rimCap, 2);

                for (int cy = collarY + 1; cy <= localG + 1; cy++) {
                    cursor.set(wx, cy, wz);
                    BlockState above = level.getBlockState(cursor);
                    if (!above.isAir() && !Biome46FeatureHelper.isCanopyOrTrunkBlock(above)) {
                        Biome46FeatureHelper.safeSetBlock(level, center, cursor, wx, cy, wz, air);
                    }
                }

                rimFloraSpots.add(new BlockPos(wx, collarY + 1, wz));
            }
        }

        // Guard outer 1-block perimeter immediately outside minOff..maxOff so terrain never dips below waterY
        for (int dx = minOff - 1; dx <= maxOff + 1; dx++) {
            for (int dz = minOff - 1; dz <= maxOff + 1; dz++) {
                if (dx >= minOff && dx <= maxOff && dz >= minOff && dz <= maxOff) {
                    continue;
                }
                int localG = groundGrid[dx - (minOff - 1)][dz - (minOff - 1)];
                if (localG < waterY) {
                    Biome46FeatureHelper.fillFoundationDown(
                            level, center, cursor, ox + dx, waterY, oz + dz, overgrown, vitaeMoss, 3);
                }
            }
        }

        // 3. Rim the mirror basin with 2-4 shimmering_mirage_blossom and sun_dew_prism_lily blooms
        if (!rimFloraSpots.isEmpty()) {
            int targetBlooms = 2 + random.nextInt(3); // 2..4
            int placedBlooms = 0;
            int startIdx = random.nextInt(rimFloraSpots.size());
            for (int i = 0; i < rimFloraSpots.size() && placedBlooms < targetBlooms; i++) {
                BlockPos spot = rimFloraSpots.get((startIdx + i * 3) % rimFloraSpots.size());
                BlockState bloom = ((placedBlooms & 1) == 0)
                        ? Biome46FeatureHelper.sunDewPrismLily()
                        : Biome46FeatureHelper.shimmeringMirageBlossom();
                if (Biome46FeatureHelper.tryPlaceGladeFlora(
                        level, center, cursor, spot.getX(), spot.getY(), spot.getZ(), bloom)) {
                    placedBlooms++;
                }
            }
        }

        return true;
    }

    private static long packLocal(int dx, int dz) {
        return (((long) dx) << 32) ^ (dz & 0xFFFFFFFFL);
    }
}
