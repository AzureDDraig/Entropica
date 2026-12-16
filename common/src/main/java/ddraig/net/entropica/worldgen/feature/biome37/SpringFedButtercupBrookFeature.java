package ddraig.net.entropica.worldgen.feature.biome37;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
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
 * Biome #37 Feature #4: Spring-Fed Buttercup Brook ({@code mossy_meadow_spring_fed_buttercup_brook}).
 * Carves a meandering 7-11 block shallow clear {@code Blocks.WATER} rill recessed 1 block into a
 * watertight bed of {@code overgrown_stone}, {@code Blocks.CALCITE}, and {@code Blocks.GRAVEL},
 * accented with 1-3 sparse {@code auroral_buttercup} and {@code meadow_butter_bell} blooms along the bank.
 */
public class SpringFedButtercupBrookFeature extends Feature<NoneFeatureConfiguration> {

    public SpringFedButtercupBrookFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 8, oz - 8)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 8, oz + 8)) {
            return false;
        }

        int anchorY = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (anchorY == Integer.MIN_VALUE || anchorY <= level.getMinY() + 5) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int len = 7 + random.nextInt(5); // 7..11 blocks long
        int start = -(len / 2);

        List<long[]> waterCells = new ArrayList<>();
        Set<Long> waterSet = new HashSet<>();
        int lat = 0;
        for (int i = 0; i < len; i++) {
            int s = start + i;
            if (i > 0 && i < len - 1 && random.nextInt(3) == 0) {
                int nextLat = Mth.clamp(lat + (random.nextBoolean() ? 1 : -1), -1, 1);
                if (nextLat != lat) {
                    // Add orthogonal elbow cell so the channel connects cleanly without diagonal gaps
                    int elbowX = ox + (alongX ? s : lat);
                    int elbowZ = oz + (alongX ? lat : s);
                    long elbowKey = packXZ(elbowX, elbowZ);
                    if (waterSet.add(elbowKey)) {
                        waterCells.add(new long[]{elbowX, elbowZ});
                    }
                    lat = nextLat;
                }
            }
            int wx = ox + (alongX ? s : lat);
            int wz = oz + (alongX ? lat : s);
            long key = packXZ(wx, wz);
            if (waterSet.add(key)) {
                waterCells.add(new long[]{wx, wz});
            }
        }

        // Verify gentle meadow grade across both channel and bank collar so water stays 100% contained
        int waterY = anchorY;
        Set<Long> bankSet = new HashSet<>();
        List<int[]> bankCells = new ArrayList<>();
        for (long[] cell : waterCells) {
            int cx = (int) cell[0];
            int cz = (int) cell[1];
            int cy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, cx, anchorY, cz, 2, 3);
            if (cy == Integer.MIN_VALUE || Math.abs(cy - anchorY) > 2) {
                return false;
            }
            waterY = Math.min(waterY, cy);

            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    int bx = cx + dx;
                    int bz = cz + dz;
                    long bKey = packXZ(bx, bz);
                    if (!waterSet.contains(bKey) && bankSet.add(bKey)) {
                        int by = Biome37FeatureHelper.findGroundYNear(level, center, cursor, bx, anchorY, bz, 2, 3);
                        if (by == Integer.MIN_VALUE || Math.abs(by - anchorY) > 2) {
                            return false;
                        }
                        waterY = Math.min(waterY, by);
                        bankCells.add(new int[]{bx, bz});
                    }
                }
            }
        }

        if (waterY <= level.getMinY() + 4) {
            return false;
        }

        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // Build watertight stone/moss/calcite/gravel bank collar at waterY first
        List<int[]> mossyBanks = new ArrayList<>();
        for (int[] bank : bankCells) {
            int bx = bank[0];
            int bz = bank[1];
            int roll = random.nextInt(10);
            BlockState bankCap;
            if (roll < 4) {
                bankCap = overgrown;
                mossyBanks.add(bank);
            } else if (roll < 6) {
                bankCap = vitaeMoss;
                mossyBanks.add(bank);
            } else if (roll == 6) {
                bankCap = vanillaMoss;
                mossyBanks.add(bank);
            } else if (roll < 9) {
                bankCap = calcite;
            } else {
                bankCap = gravel;
            }
            Biome37FeatureHelper.fillFoundationDown(level, center, cursor, bx, waterY, bz, overgrown, bankCap, 3);
            cursor.set(bx, waterY + 1, bz);
            if (Biome37FeatureHelper.isNaturalMeadowGround(level.getBlockState(cursor))) {
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, bx, waterY + 1, bz, air);
            }
        }

        // Carve recessed 1-block-deep clear water rill over overgrown_stone, calcite, and gravel bed
        for (int idx = 0; idx < waterCells.size(); idx++) {
            long[] cell = waterCells.get(idx);
            int wx = (int) cell[0];
            int wz = (int) cell[1];

            BlockState bedMat = switch ((idx + random.nextInt(3)) % 3) {
                case 0 -> overgrown;
                case 1 -> calcite;
                default -> gravel;
            };
            Biome37FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY - 1, wz, overgrown, bedMat, 2);

            cursor.set(wx, waterY + 1, wz);
            if (!level.getBlockState(cursor).isAir()) {
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + 1, wz, air);
            }
            cursor.set(wx, waterY + 2, wz);
            if (Biome37FeatureHelper.isNaturalMeadowGround(level.getBlockState(cursor))) {
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + 2, wz, air);
            }

            Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY, wz, water);
        }

        // 1-3 sparse auroral_buttercup / meadow_butter_bell blooms along the mossy bank
        int targetBlooms = 1 + random.nextInt(3); // 1..3
        int bloomsPlaced = 0;
        if (!mossyBanks.isEmpty()) {
            int step = Math.max(1, mossyBanks.size() / (targetBlooms + 1));
            int startIdx = random.nextInt(mossyBanks.size());
            for (int k = 0; k < mossyBanks.size() && bloomsPlaced < targetBlooms; k++) {
                int[] b = mossyBanks.get((startIdx + k * step) % mossyBanks.size());
                String flowerId = ((bloomsPlaced & 1) == 0) ? "auroral_buttercup" : "meadow_butter_bell";
                if (Biome37FeatureHelper.tryPlaceMeadowFloraDirect(
                        level, center, cursor, random, b[0], waterY + 1, b[1], flowerId)) {
                    bloomsPlaced++;
                }
            }
        }

        return true;
    }

    private static long packXZ(int x, int z) {
        return (((long) x) << 32) ^ (z & 0xFFFFFFFFL);
    }
}
