package ddraig.net.entropica.worldgen.feature.biome38;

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
 * Biome #38 Feature #5: Meandering Hush-Rill Brook ({@code whispering_grove_meandering_hush_rill_brook}).
 * Carves a watertight shallow meandering {@code Blocks.WATER} rill (length 7-11) recessed 1 block
 * into {@code abyssal_root_stone}, {@code Blocks.CALCITE}, and {@code Blocks.CLAY}, accented with
 * 1-2 floating {@code auroral_lily_pad} blocks and sparse {@code hush_bell_lily} and
 * {@code whisper_reed} along the mossy banks.
 */
public class MeanderingHushRillBrookFeature extends Feature<NoneFeatureConfiguration> {

    public MeanderingHushRillBrookFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome38FeatureHelper.isWithinWriteWindow(center, ox - 8, oz - 8)
                || !Biome38FeatureHelper.isWithinWriteWindow(center, ox + 8, oz + 8)) {
            return false;
        }

        int anchorY = Biome38FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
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

        // Verify gentle woodland grade across channel and surrounding bank collar so water stays contained
        int waterY = anchorY;
        Set<Long> bankSet = new HashSet<>();
        List<int[]> bankCells = new ArrayList<>();
        for (long[] cell : waterCells) {
            int cx = (int) cell[0];
            int cz = (int) cell[1];
            int cy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, cx, anchorY, cz, 2, 3);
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
                        int by = Biome38FeatureHelper.findGroundYNear(level, center, cursor, bx, anchorY, bz, 2, 3);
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

        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState clay = Blocks.CLAY.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // Build watertight root-stone / moss / calcite / clay bank collar at waterY first
        List<int[]> mossyBanks = new ArrayList<>();
        for (int[] bank : bankCells) {
            int bx = bank[0];
            int bz = bank[1];
            int roll = random.nextInt(10);
            BlockState bankCap;
            if (roll < 4) {
                bankCap = rootStone;
                mossyBanks.add(bank);
            } else if (roll < 7) {
                bankCap = whisperMoss;
                mossyBanks.add(bank);
            } else if (roll < 9) {
                bankCap = calcite;
            } else {
                bankCap = clay;
                mossyBanks.add(bank);
            }
            Biome38FeatureHelper.fillFoundationDown(level, center, cursor, bx, waterY, bz, rootStone, bankCap, 3);
            cursor.set(bx, waterY + 1, bz);
            if (Biome38FeatureHelper.isNaturalGroveGround(level.getBlockState(cursor))) {
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, bx, waterY + 1, bz, air);
            }
        }

        // Carve recessed 1-block-deep clear water rill over abyssal_root_stone, calcite, and clay bed
        for (int idx = 0; idx < waterCells.size(); idx++) {
            long[] cell = waterCells.get(idx);
            int wx = (int) cell[0];
            int wz = (int) cell[1];

            BlockState bedMat = switch ((idx + random.nextInt(3)) % 3) {
                case 0 -> rootStone;
                case 1 -> calcite;
                default -> clay;
            };
            Biome38FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY - 1, wz, rootStone, bedMat, 2);

            cursor.set(wx, waterY + 1, wz);
            if (!level.getBlockState(cursor).isAir()) {
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + 1, wz, air);
            }
            cursor.set(wx, waterY + 2, wz);
            if (Biome38FeatureHelper.isNaturalGroveGround(level.getBlockState(cursor))) {
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + 2, wz, air);
            }

            Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY, wz, water);
        }

        // Float 1-2 auroral_lily_pad blocks directly on the rill water surface (waterY + 1)
        BlockState lilyPad = Biome38FeatureHelper.auroralLilyPad();
        int targetPads = 1 + random.nextInt(2); // 1..2
        int padsPlaced = 0;
        if (!waterCells.isEmpty()) {
            int startIdx = random.nextInt(waterCells.size());
            int step = Math.max(1, waterCells.size() / (targetPads + 1));
            for (int k = 0; k < waterCells.size() && padsPlaced < targetPads; k++) {
                long[] spot = waterCells.get((startIdx + k * step) % waterCells.size());
                int lx = (int) spot[0];
                int lz = (int) spot[1];
                cursor.set(lx, waterY, lz);
                boolean hasWater = level.getBlockState(cursor).is(Blocks.WATER);
                cursor.set(lx, waterY + 1, lz);
                if (hasWater && level.getBlockState(cursor).isAir()) {
                    Biome38FeatureHelper.safeSetBlock(level, center, cursor, lx, waterY + 1, lz, lilyPad);
                    padsPlaced++;
                }
            }
        }

        // Sparse hush_bell_lily and 1-tall / 2-tall whisper_reed along the mossy bank
        int targetGarnish = 2 + random.nextInt(2); // 2..3 bank accents
        int garnishPlaced = 0;
        if (!mossyBanks.isEmpty()) {
            int step = Math.max(1, mossyBanks.size() / (targetGarnish + 1));
            int startIdx = random.nextInt(mossyBanks.size());
            for (int k = 0; k < mossyBanks.size() && garnishPlaced < targetGarnish; k++) {
                int[] b = mossyBanks.get((startIdx + k * step) % mossyBanks.size());
                if ((garnishPlaced & 1) == 0) {
                    if (Biome38FeatureHelper.tryPlaceWhisperReedDirect(
                            level, center, cursor, b[0], waterY + 1, b[1], random.nextBoolean()) > 0) {
                        garnishPlaced++;
                    }
                } else {
                    if (Biome38FeatureHelper.tryPlaceGroveFloraDirect(
                            level, center, cursor, random, b[0], waterY + 1, b[1], "hush_bell_lily")) {
                        garnishPlaced++;
                    }
                }
            }
        }

        return true;
    }

    private static long packXZ(int x, int z) {
        return (((long) x) << 32) ^ (z & 0xFFFFFFFFL);
    }
}
