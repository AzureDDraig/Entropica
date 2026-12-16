package ddraig.net.entropica.worldgen.feature.biome44;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature;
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
 * Biome #44 Feature #2: Zephyr-Ash Prairie Copse ({@code storm_swept_plains_zephyr_ash_copse}).
 * Places 1-2 well-spaced (>= 5 blocks apart) wind-streaming {@code zephyr_ash_log} and
 * {@code zephyr_ash_leaves} windbreak trees on strict natural soil with rare 1-in-18
 * hanging {@code entropica:materia_echo_fruit}.
 */
public class StormPlainsZephyrAshCopseFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsZephyrAshCopseFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - 10, oz - 10)
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + 10, oz + 10)) {
            return false;
        }

        int groundY1 = Biome44FeatureHelper.findStrictTreeGroundY(level, center, cursor, ox, origin.getY(), oz);
        if (groundY1 == Integer.MIN_VALUE) {
            return false;
        }

        Direction leeDir = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        int height1 = 8 + random.nextInt(4); // 8..11 blocks tall
        if (!placeWindStreamingZephyrAsh(level, center, cursor, random, ox, groundY1, oz, height1, leeDir)) {
            return false;
        }

        // Optional 2nd windbreak tree strictly >= 5 blocks apart (5-6 blocks crosswind + 1-2 blocks offset)
        if (random.nextBoolean()) {
            Direction cross = leeDir.getClockWise();
            int crossDist = 5 + random.nextInt(2); // 5..6
            int leeShift = random.nextBoolean() ? 1 : -1;
            int tx2 = ox + cross.getStepX() * crossDist + leeDir.getStepX() * leeShift;
            int tz2 = oz + cross.getStepZ() * crossDist + leeDir.getStepZ() * leeShift;
            int dx = tx2 - ox;
            int dz = tz2 - oz;

            if (dx * dx + dz * dz >= 25
                    && Biome44FeatureHelper.isWithinWriteWindow(center, tx2 - 6, tz2 - 6)
                    && Biome44FeatureHelper.isWithinWriteWindow(center, tx2 + 6, tz2 + 6)) {
                int groundY2 = Biome44FeatureHelper.findStrictTreeGroundY(level, center, cursor, tx2, groundY1, tz2);
                if (groundY2 != Integer.MIN_VALUE && Math.abs(groundY2 - groundY1) <= 3) {
                    int height2 = 7 + random.nextInt(3); // 7..9 blocks tall
                    placeWindStreamingZephyrAsh(level, center, cursor, random, tx2, groundY2, tz2, height2, leeDir);
                }
            }
        }

        return true;
    }

    private static boolean placeWindStreamingZephyrAsh(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            RandomSource random, int tx, int groundY, int tz, int height, Direction leeDir
    ) {
        if (groundY + height + 3 >= level.getMaxY() - 2) {
            return false;
        }
        BlockPos groundPos = new BlockPos(tx, groundY, tz);
        BlockState ground = level.getBlockState(groundPos);
        if (!PonderosaSpireAmberPineFeature.isNaturalSoilOnly(ground)
                || Biome44FeatureHelper.hasOverheadCanopyOrTrunkConflict(level, groundPos.above(), center, cursor)) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!Biome44FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState logY = Biome44FeatureHelper.zephyrAshLog(Direction.Axis.Y);
        BlockState logLee = Biome44FeatureHelper.zephyrAshLog(leeDir.getAxis());
        BlockState leaves = Biome44FeatureHelper.zephyrAshLeaves();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();

        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, tx, groundY, tz, andesite, coarseDirt, 3);

        int lx = leeDir.getStepX();
        int lz = leeDir.getStepZ();
        Direction crossDir = leeDir.getClockWise();
        int cx = crossDir.getStepX();
        int cz = crossDir.getStepZ();

        // Windward root anchor on grounded prairie soil
        int rootX = tx - lx;
        int rootZ = tz - lz;
        int rootGy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, rootX, groundY, rootZ, 1, 2);
        if (rootGy != Integer.MIN_VALUE && Math.abs(rootGy - groundY) <= 1) {
            Biome44FeatureHelper.fillFoundationDown(level, center, cursor, rootX, rootGy, rootZ, andesite, coarseDirt, 2);
            Biome44FeatureHelper.safeSetSoft(level, center, cursor, rootX, rootGy + 1, rootZ, logY);
        }

        // Slender wind-streaming trunk leaning 1-2 blocks downwind
        int lean1 = Math.max(4, height / 2);
        int lean2 = (height >= 10) ? (lean1 + 3) : (height + 4);
        int shift = 0;
        for (int dy = 1; dy <= height; dy++) {
            if (dy == lean1 || dy == lean2) {
                Biome44FeatureHelper.safeSetBlock(
                        level, center, cursor, tx + lx * shift, groundY + dy, tz + lz * shift, logLee);
                shift++;
            }
            Biome44FeatureHelper.safeSetBlock(
                    level, center, cursor, tx + lx * shift, groundY + dy, tz + lz * shift, logY);
        }

        int crownX = tx + lx * shift;
        int crownY = groundY + height;
        int crownZ = tz + lz * shift;

        // Leeward-streaming bough arm (>= 5 blocks above ground for wide open sightlines)
        int boughY = groundY + Math.max(5, height - 2);
        int boughShift = (boughY - groundY >= lean2) ? 2 : ((boughY - groundY >= lean1) ? 1 : 0);
        int boughBaseX = tx + lx * boughShift;
        int boughBaseZ = tz + lz * boughShift;
        for (int s = 1; s <= 2; s++) {
            Biome44FeatureHelper.safeSetSoft(
                    level, center, cursor, boughBaseX + lx * s, boughY, boughBaseZ + lz * s, logLee);
        }

        // Feathery wind-streamed Zephyr-Ash foliage plume
        int minLeafY = groundY + 5;
        for (int dy = -2; dy <= 2; dy++) {
            int ly = crownY + dy;
            if (ly < minLeafY) {
                continue;
            }
            for (int s = -1; s <= 3; s++) {
                double sScale = (s < 0) ? 1.4D : 3.3D;
                for (int w = -2; w <= 2; w++) {
                    double norm = (s * s) / (sScale * sScale) + (w * w) / 3.8D + (dy * dy) / 4.5D;
                    if (norm <= 1.0D) {
                        if (s == 3 && Math.abs(w) == 2) {
                            continue;
                        }
                        if (dy == -2 && norm > 0.72D) {
                            continue;
                        }
                        Biome44FeatureHelper.safeSetLeaf(
                                level, center, cursor, crownX + lx * s + cx * w, ly, crownZ + lz * s + cz * w, leaves);
                    }
                }
            }
        }

        // Lower leeward pennant tuft off the bough tip
        if (boughY >= minLeafY) {
            int tipX = boughBaseX + lx * 3;
            int tipZ = boughBaseZ + lz * 3;
            Biome44FeatureHelper.safeSetLeaf(level, center, cursor, tipX, boughY, tipZ, leaves);
            Biome44FeatureHelper.safeSetLeaf(level, center, cursor, tipX - lx, boughY + 1, tipZ - lz, leaves);
        }

        // Rare 1-in-18 hanging Materia-Echo Fruit under Zephyr-Ash leaves
        Biome44FeatureHelper.tryPlaceRareEchoFruit(level, center, cursor, crownX + lx, crownY, crownZ + lz, random);
        return true;
    }
}
