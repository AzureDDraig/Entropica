package ddraig.net.entropica.worldgen.feature.biome38;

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

/**
 * Biome #38 Feature #2: Lantern-Cap &amp; Parasol Duo ({@code whispering_grove_lantern_cap_parasol_duo}).
 * Pairs a towering sea-green {@code abyssal_lantern_cap_stem}, {@code abyssal_lantern_cap_block}, and
 * {@code abyssal_lantern_cap_gill_block} giant mushroom beside a 2-or-3-tier {@code verdant_parasol_stem},
 * {@code verdant_parasol_cap_block}, and {@code verdant_parasol_gill_block} giant mushroom.
 */
public class LanternCapParasolDuoFeature extends Feature<NoneFeatureConfiguration> {

    public LanternCapParasolDuoFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome38FeatureHelper.isWithinWriteWindow(center, ox - 10, oz - 10)
                || !Biome38FeatureHelper.isWithinWriteWindow(center, ox + 10, oz + 10)) {
            return false;
        }

        int gyLantern = Biome38FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (gyLantern == Integer.MIN_VALUE || gyLantern + 16 >= level.getMaxY() - 2) {
            return false;
        }

        Direction pairDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int px = ox;
        int pz = oz;
        int gyParasol = Integer.MIN_VALUE;

        for (int attempt = 0; attempt < 4; attempt++) {
            Direction dir = switch (attempt) {
                case 0 -> pairDir;
                case 1 -> pairDir.getClockWise();
                case 2 -> pairDir.getOpposite();
                default -> pairDir.getCounterClockWise();
            };
            Direction side = dir.getClockWise();
            int dist = 5 + (attempt == 0 ? random.nextInt(2) : 0);
            int lat = (attempt == 0) ? (random.nextInt(3) - 1) : 0;
            int candX = ox + dir.getStepX() * dist + side.getStepX() * lat;
            int candZ = oz + dir.getStepZ() * dist + side.getStepZ() * lat;
            int candY = Biome38FeatureHelper.findGroundYNear(level, center, cursor, candX, gyLantern, candZ, 3, 4);
            if (candY != Integer.MIN_VALUE && Math.abs(candY - gyLantern) <= 2 && candY + 16 < level.getMaxY() - 2) {
                if (hasColumnClearance(level, cursor, candX, candY, candZ, 14)) {
                    px = candX;
                    pz = candZ;
                    gyParasol = candY;
                    break;
                }
            }
        }

        if (gyParasol == Integer.MIN_VALUE) {
            return false;
        }

        int lanternHeight = 10 + random.nextInt(3); // 10..12
        if (!hasColumnClearance(level, cursor, ox, gyLantern, oz, lanternHeight + 2)) {
            return false;
        }

        boolean threeTier = random.nextBoolean();
        int parasolHeight = threeTier ? (11 + random.nextInt(3)) : (9 + random.nextInt(2));
        if (!hasColumnClearance(level, cursor, px, gyParasol, pz, parasolHeight + 2)) {
            return false;
        }

        placeAbyssalLanternCapTower(level, center, cursor, random, ox, gyLantern, oz, lanternHeight);
        placeVerdantParasolTower(level, center, cursor, random, px, gyParasol, pz, parasolHeight, threeTier);

        // Shared mossy fungal floor cushion linking the paired giants
        int midX = (ox + px) / 2;
        int midZ = (oz + pz) / 2;
        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int my = Biome38FeatureHelper.findGroundYNear(level, center, cursor, midX + dx, gyLantern, midZ + dz, 2, 2);
                if (my != Integer.MIN_VALUE && Math.abs(my - gyLantern) <= 2) {
                    Biome38FeatureHelper.fillFoundationDown(level, center, cursor, midX + dx, my, midZ + dz,
                            rootStone, whisperMoss, 2);
                    Biome38FeatureHelper.tryPlaceGroveFlora(level, center, cursor, random, midX + dx, my + 1, midZ + dz,
                            random.nextBoolean() ? "abyssal_lantern_cap_mushroom" : "verdant_parasol_mushroom");
                }
            }
        }

        return true;
    }

    private static boolean hasColumnClearance(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                              int x, int groundY, int z, int checkHeight) {
        for (int dy = 1; dy <= checkHeight; dy++) {
            cursor.set(x, groundY + dy, z);
            if (!Biome38FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }
        return true;
    }

    private static void placeAbyssalLanternCapTower(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                    RandomSource random, int tx, int groundY, int tz, int height) {
        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();
        BlockState stemY = Biome38FeatureHelper.abyssalLanternCapStem(Direction.Axis.Y);
        BlockState cap = Biome38FeatureHelper.abyssalLanternCapBlock();
        BlockState gill = Biome38FeatureHelper.abyssalLanternCapGillBlock();

        // Mossy root-stone fungal collar
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5) {
                    continue;
                }
                int ry = Biome38FeatureHelper.findGroundYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState topMat = (dx == 0 && dz == 0) ? rootStone : whisperMoss;
                    Biome38FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, rootStone, topMat, 3);
                }
            }
        }

        // Flared stem root toes at groundY + 1
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextInt(3) != 0) {
                Biome38FeatureHelper.safeSetSoft(level, center, cursor,
                        tx + dir.getStepX(), groundY + 1, tz + dir.getStepZ(), stemY);
            }
        }

        // Towering sea-green stem
        for (int dy = 0; dy < height; dy++) {
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, tx, groundY + dy, tz, stemY);
        }

        int bellRimY = groundY + height - 2;

        // Luminous under-bell gill ribs (bellRimY - 1)
        int[][] gillDrops = {
                {-2, 0}, {2, 0}, {0, -2}, {0, 2},
                {-1, -1}, {1, -1}, {-1, 1}, {1, 1},
                {-1, 0}, {1, 0}, {0, -1}, {0, 1}
        };
        for (int[] off : gillDrops) {
            if (Biome38FeatureHelper.isBoughClearOfSlope(level, cursor, tx + off[0], bellRimY - 1, tz + off[1])) {
                Biome38FeatureHelper.safeSetSoft(level, center, cursor, tx + off[0], bellRimY - 1, tz + off[1], gill);
            }
        }

        // Sea-green bell skirt & inner gill ring (bellRimY)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                int absX = Math.abs(dx);
                int absZ = Math.abs(dz);
                if (absX == 3 && absZ == 3) {
                    continue;
                }
                boolean outerRing = absX == 3 || absZ == 3 || (absX == 2 && absZ == 2);
                if (Biome38FeatureHelper.isBoughClearOfSlope(level, cursor, tx + dx, bellRimY, tz + dz)) {
                    Biome38FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, bellRimY, tz + dz, outerRing ? cap : gill);
                }
            }
        }

        // Rounded upper bell dome (bellRimY + 1 .. bellRimY + 3)
        for (int layer = 1; layer <= 2; layer++) {
            int y = bellRimY + layer;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0 && layer == 1) {
                        continue;
                    }
                    int absX = Math.abs(dx);
                    int absZ = Math.abs(dz);
                    if (layer == 2 && absX == 2 && absZ == 2) {
                        continue;
                    }
                    boolean outer = absX == 2 || absZ == 2 || layer == 2;
                    Biome38FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, y, tz + dz, outer ? cap : gill);
                }
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 1) {
                    Biome38FeatureHelper.safeSetBlock(level, center, cursor, tx + dx, bellRimY + 3, tz + dz, cap);
                }
            }
        }
    }

    private static void placeVerdantParasolTower(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                                 RandomSource random, int tx, int groundY, int tz,
                                                 int totalHeight, boolean threeTier) {
        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState stemY = Biome38FeatureHelper.verdantParasolStem(Direction.Axis.Y);
        BlockState cap = Biome38FeatureHelper.verdantParasolCapBlock();
        BlockState gill = Biome38FeatureHelper.verdantParasolGillBlock();

        // Mossy fungal base collar
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5) {
                    continue;
                }
                int ry = Biome38FeatureHelper.findGroundYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState topMat = (dx == 0 && dz == 0)
                            ? rootStone
                            : (random.nextInt(3) == 0 ? vanillaMoss : whisperMoss);
                    Biome38FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, rootStone, topMat, 3);
                }
            }
        }

        // Flared stem toes at groundY + 1
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextInt(3) != 0) {
                Biome38FeatureHelper.safeSetSoft(level, center, cursor,
                        tx + dir.getStepX(), groundY + 1, tz + dir.getStepZ(), stemY);
            }
        }

        // Central parasol stem
        for (int dy = 0; dy < totalHeight; dy++) {
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, tx, groundY + dy, tz, stemY);
        }

        // 2-or-3-tier stacked viridian umbrella decks (>= 4 clear headroom below tier 1)
        if (threeTier) {
            int tier1Y = groundY + 5;
            int tier2Y = groundY + Math.max(8, totalHeight - 3);
            int tier3Y = groundY + totalHeight;
            placeParasolDeck(level, center, cursor, tx, tier1Y, tz, 3, false, cap, gill);
            placeParasolDeck(level, center, cursor, tx, tier2Y, tz, 3, false, cap, gill);
            placeParasolDeck(level, center, cursor, tx, tier3Y, tz, 2, true, cap, gill);
        } else {
            int tier1Y = groundY + 5;
            int tier2Y = groundY + totalHeight;
            placeParasolDeck(level, center, cursor, tx, tier1Y, tz, 3, false, cap, gill);
            placeParasolDeck(level, center, cursor, tx, tier2Y, tz, 2, true, cap, gill);
        }
    }

    private static void placeParasolDeck(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         int cx, int rimY, int cz, int radius, boolean isApex,
                                         BlockState cap, BlockState gill) {
        double outerSq = (radius + 0.25D) * (radius + 0.25D);
        double innerDomeSq = Math.max(1.5D, (radius - 0.85D) * (radius - 0.85D));
        double gillMaxSq = Math.max(1.5D, (radius - 0.65D) * (radius - 0.65D));

        // Upper central dome cushion (rimY + 1)
        for (int dx = -radius + 1; dx <= radius - 1; dx++) {
            for (int dz = -radius + 1; dz <= radius - 1; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq <= innerDomeSq) {
                    if (!isApex && dx == 0 && dz == 0) {
                        continue;
                    }
                    Biome38FeatureHelper.safeSetSoft(level, center, cursor, cx + dx, rimY + 1, cz + dz, cap);
                }
            }
        }

        // Main umbrella rim skirt (rimY)
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > outerSq) {
                    continue;
                }
                if (dx == 0 && dz == 0) {
                    if (isApex) {
                        Biome38FeatureHelper.safeSetBlock(level, center, cursor, cx, rimY, cz, cap);
                    }
                    continue;
                }
                boolean outerSkirt = distSq > innerDomeSq * 0.65D;
                BlockState deckBlock = outerSkirt ? cap : gill;
                if (Biome38FeatureHelper.isBoughClearOfSlope(level, cursor, cx + dx, rimY, cz + dz)) {
                    Biome38FeatureHelper.safeSetSoft(level, center, cursor, cx + dx, rimY, cz + dz, deckBlock);
                }
            }
        }

        // Glowing gill ribs tucked underneath the umbrella rim (rimY - 1)
        for (int dx = -radius + 1; dx <= radius - 1; dx++) {
            for (int dz = -radius + 1; dz <= radius - 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                double distSq = dx * dx + dz * dz;
                boolean radialRib = (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz));
                if (distSq <= gillMaxSq && (distSq <= 2.2D || radialRib)) {
                    if (Biome38FeatureHelper.isBoughClearOfSlope(level, cursor, cx + dx, rimY - 1, cz + dz)) {
                        Biome38FeatureHelper.safeSetSoft(level, center, cursor, cx + dx, rimY - 1, cz + dz, gill);
                    }
                }
            }
        }
    }
}
