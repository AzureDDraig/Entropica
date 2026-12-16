package ddraig.net.entropica.worldgen.feature.biome45;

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

import java.util.HashSet;
import java.util.Set;

/**
 * Biome #45 Feature #6: Fungal Mud-Sow Wallow ({@code spore_orchard_mud_sow_wallow}).
 *
 * <p>Gently recessed watertight {@code 5x5} to {@code 6x6} shallow {@code Mud} +
 * {@code mycelial_taiga_loam} + {@code vitae_moss} orchard wallow with {@code 2-4} clear
 * {@link Blocks#WATER} puddle cells (fully collared by {@code Mud}, {@code mycelial_taiga_loam},
 * and {@code overgrown_stone} at {@code >= waterY} so zero water ever leaks) and {@code 1-3}
 * {@code red_mushroom} / {@code spore_burst_puffball} accents.
 */
public class SporeOrchardMudSowWallowFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardMudSowWallowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardMudSowWallowFeature() {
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
        boolean sixBySix = random.nextBoolean();
        int minOff = -2;
        int maxOff = sixBySix ? 3 : 2; // 5x5 (-2..2) or 6x6 (-2..3)

        if (!Biome45FeatureHelper.isWithinWriteWindow(center, ox + minOff - 1, oz + minOff - 1)
                || !Biome45FeatureHelper.isWithinWriteWindow(center, ox + maxOff + 1, oz + maxOff + 1)) {
            return false;
        }

        int refGroundY = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (refGroundY == Integer.MIN_VALUE || refGroundY <= level.getMinY() + 5) {
            return false;
        }

        int span = (maxOff - minOff + 3);
        int[][] groundGrid = new int[span][span];
        int minGroundY = Integer.MAX_VALUE;
        int maxGroundY = Integer.MIN_VALUE;

        for (int dx = minOff - 1; dx <= maxOff + 1; dx++) {
            for (int dz = minOff - 1; dz <= maxOff + 1; dz++) {
                int gy = Biome45FeatureHelper.findOrchardGroundYNear(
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

        // Only place wallows in gentle orchard hollows where relief across footprint is <= 2 blocks
        if (maxGroundY - minGroundY > 2) {
            return false;
        }

        int waterY = minGroundY;

        // Choose 2-4 connected central puddle cells strictly inside (-1..1, -1..1) so all 8 neighbors lie inside minOff..maxOff
        int puddleTarget = 2 + random.nextInt(3); // 2..4
        Set<Long> waterCells = new HashSet<>(4);
        waterCells.add(packLocal(0, 0));
        if (random.nextBoolean()) {
            waterCells.add(packLocal(1, 0));
            if (puddleTarget >= 3) {
                waterCells.add(packLocal(0, 1));
            }
            if (puddleTarget >= 4) {
                waterCells.add(sixBySix ? packLocal(1, 1) : packLocal(-1, 0));
            }
        } else {
            waterCells.add(packLocal(0, 1));
            if (puddleTarget >= 3) {
                waterCells.add(packLocal(-1, 0));
            }
            if (puddleTarget >= 4) {
                waterCells.add(sixBySix ? packLocal(1, 1) : packLocal(1, 0));
            }
        }

        BlockState mud = Blocks.MUD.defaultBlockState();
        BlockState clay = Blocks.CLAY.defaultBlockState();
        BlockState loam = Biome45FeatureHelper.mycelialTaigaLoam();
        BlockState vitaeMoss = Biome45FeatureHelper.vitaeMoss();
        BlockState overgrown = Biome45FeatureHelper.overgrownStone();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        double centerShift = sixBySix ? 0.5D : 0.0D;
        double maxRadSq = sixBySix ? 8.2D : 6.2D;

        // 1. Place recessed water puddle cells backed by clay/mud seal bed
        for (int dx = minOff; dx <= maxOff; dx++) {
            for (int dz = minOff; dz <= maxOff; dz++) {
                if (!waterCells.contains(packLocal(dx, dz))) {
                    continue;
                }
                int wx = ox + dx;
                int wz = oz + dz;
                int localG = groundGrid[dx - (minOff - 1)][dz - (minOff - 1)];

                Biome45FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 2, wz, clay);
                Biome45FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 1, wz, mud);
                Biome45FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY, wz, water);
                int clearTop = Math.max(waterY + 2, localG + 1);
                for (int cy = waterY + 1; cy <= clearTop; cy++) {
                    cursor.set(wx, cy, wz);
                    if (!Biome45FeatureHelper.isCanopyOrTrunkBlock(level.getBlockState(cursor))) {
                        Biome45FeatureHelper.safeSetBlock(level, center, cursor, wx, cy, wz, air);
                    }
                }
            }
        }

        // 2. Place watertight mud, mycelial_taiga_loam, vitae_moss, and overgrown_stone collars at >= waterY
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
                if (!bordersWater && distSq > maxRadSq) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;
                int localG = groundGrid[dx - (minOff - 1)][dz - (minOff - 1)];
                int collarY = bordersWater ? waterY : Math.max(localG, waterY);
                if (collarY < waterY) {
                    collarY = waterY;
                }

                BlockState rimCap;
                if (bordersWater) {
                    int roll = random.nextInt(10);
                    if (roll < 6) {
                        rimCap = mud;
                    } else if (roll < 9) {
                        rimCap = loam;
                    } else {
                        rimCap = overgrown;
                    }
                } else {
                    rimCap = random.nextBoolean() ? vitaeMoss : loam;
                }

                for (int fy = waterY - 2; fy < collarY; fy++) {
                    Biome45FeatureHelper.safeSetBlock(level, center, cursor, wx, fy, wz,
                            fy == waterY - 2 ? overgrown : mud);
                }
                Biome45FeatureHelper.safeSetBlock(level, center, cursor, wx, collarY, wz, rimCap);

                for (int cy = collarY + 1; cy <= localG + 1; cy++) {
                    cursor.set(wx, cy, wz);
                    BlockState above = level.getBlockState(cursor);
                    if (!above.isAir() && !Biome45FeatureHelper.isCanopyOrTrunkBlock(above)) {
                        Biome45FeatureHelper.safeSetBlock(level, center, cursor, wx, cy, wz, air);
                    }
                }
            }
        }

        // Ensure outer 1-block perimeter immediately outside minOff..maxOff is also >= waterY if any water cell is within 1
        for (int dx = minOff - 1; dx <= maxOff + 1; dx++) {
            for (int dz = minOff - 1; dz <= maxOff + 1; dz++) {
                if (dx >= minOff && dx <= maxOff && dz >= minOff && dz <= maxOff) {
                    continue;
                }
                int localG = groundGrid[dx - (minOff - 1)][dz - (minOff - 1)];
                if (localG < waterY) {
                    Biome45FeatureHelper.fillFoundationDown(
                            level, center, cursor, ox + dx, waterY, oz + dz, overgrown, loam, 3);
                }
            }
        }

        // 3. 1-3 red_mushroom / spore_burst_puffball accents along the moist wallow rim
        int targetFlora = 1 + random.nextInt(3); // 1..3
        int placedFlora = 0;
        for (int attempt = 0; attempt < 20 && placedFlora < targetFlora; attempt++) {
            int dx = minOff + random.nextInt(maxOff - minOff + 1);
            int dz = minOff + random.nextInt(maxOff - minOff + 1);
            if (waterCells.contains(packLocal(dx, dz))) {
                continue;
            }
            int wx = ox + dx;
            int wz = oz + dz;
            int fy = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, wx, waterY, wz, 2, 1);
            if (fy != Integer.MIN_VALUE) {
                BlockState accent = random.nextBoolean()
                        ? Blocks.RED_MUSHROOM.defaultBlockState()
                        : Biome45FeatureHelper.sporeBurstPuffball();
                if (Biome45FeatureHelper.tryPlaceOrchardFlora(level, center, cursor, wx, fy + 1, wz, accent)) {
                    placedFlora++;
                }
            }
        }

        return true;
    }

    private static long packLocal(int dx, int dz) {
        return (((long) dx) << 32) ^ (dz & 0xFFFFFFFFL);
    }
}
