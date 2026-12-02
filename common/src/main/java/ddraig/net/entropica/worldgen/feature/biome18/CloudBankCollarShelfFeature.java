package ddraig.net.entropica.worldgen.feature.biome18;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #18 Feature #9: {@code Cloud-Bank Waist Collar & Chasm Stepping-Shelves} ({@code Y = 112-130}).
 *
 * <p>Sculpts billowy {@code entropica:cloud_bank_block} waist collars and stepping-stone ledges
 * strictly anchored against real mountain cliff walls in the cloud-sea band ({@code Y = 112..130}).</p>
 */
public class CloudBankCollarShelfFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] CARDINAL_DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    public CloudBankCollarShelfFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        int y0 = rawOrigin.getY();
        if (y0 < 112 || y0 > 130) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        // Scan horizontally up to 6 blocks to find an adjacent solid cliff wall with open air beside it
        int wallX = Integer.MIN_VALUE;
        int wallZ = Integer.MIN_VALUE;
        int outDx = 0;
        int outDz = 0;

        int startDir = random.nextInt(4);
        outer:
        for (int i = 0; i < 4; i++) {
            int[] dir = CARDINAL_DIRS[(startDir + i) % 4];
            for (int step = 1; step <= 6; step++) {
                int sx = cx - dir[0] * step;
                int sz = cz - dir[1] * step;
                cursor.set(sx, y0, sz);
                boolean solidWall = Biome18FeatureHelper.isSolidCliffTerrain(level.getBlockState(cursor));
                cursor.set(sx, y0 - 1, sz);
                boolean solidBelow = Biome18FeatureHelper.isSolidCliffTerrain(level.getBlockState(cursor));
                cursor.set(sx + dir[0], y0, sz + dir[1]);
                boolean airOutward = level.getBlockState(cursor).isAir();
                if (solidWall && solidBelow && airOutward) {
                    wallX = sx;
                    wallZ = sz;
                    outDx = dir[0];
                    outDz = dir[1];
                    break outer;
                }
            }
        }

        if (wallX == Integer.MIN_VALUE) {
            return false;
        }

        BlockState cloudBank = Biome18FeatureHelper.cloudBankBlock();
        int latDx = -outDz;
        int latDz = outDx;

        int halfWidth = 3 + random.nextInt(3); // 7..11 blocks along cliff waist
        int shelfOut = 4 + random.nextInt(3);  // 4..6 blocks billowing out from cliff wall
        int placed = 0;

        // 1. Primary billowy Cloud-Bank Cushion collar hugging the cliff face
        for (int u = 0; u <= shelfOut; u++) {
            double reach = u / (double) shelfOut;
            double maxW = halfWidth * Math.sqrt(Math.max(0.1D, 1.0D - reach * reach * 0.65D));
            int wBound = (int) Math.ceil(maxW);
            for (int w = -wBound; w <= wBound; w++) {
                if (Math.abs(w) > maxW) {
                    continue;
                }
                int wx = wallX + outDx * u + latDx * w;
                int wz = wallZ + outDz * u + latDz * w;
                if (Biome18FeatureHelper.safeSetIfAir(
                        level, rawOrigin, centerChunk, cursor, wx, y0, wz, cloudBank, Block.UPDATE_CLIENTS)) {
                    placed++;
                }
                if (u <= shelfOut - 1 && (((u + w) & 1) == 0 || u <= 2)) {
                    if (Biome18FeatureHelper.safeSetIfAir(
                            level, rawOrigin, centerChunk, cursor, wx, y0 + 1, wz, cloudBank, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }
                if (u <= 2 && Math.abs(w) <= maxW - 1.0D) {
                    Biome18FeatureHelper.safeSetIfAir(
                            level, rawOrigin, centerChunk, cursor, wx, y0 - 1, wz, cloudBank, Block.UPDATE_CLIENTS);
                }
            }
        }

        // 2. Stepped secondary cloud puff shelf (+2 blocks up) for agile Jackalope & mountaineer leaps
        int puffCenterU = Math.min(shelfOut + 2, 6);
        int puffCenterW = random.nextBoolean() ? 2 : -2;
        for (int du = -1; du <= 1; du++) {
            for (int dw = -1; dw <= 1; dw++) {
                if (Math.abs(du) + Math.abs(dw) <= 2) {
                    int wx = wallX + outDx * (puffCenterU + du) + latDx * (puffCenterW + dw);
                    int wz = wallZ + outDz * (puffCenterU + du) + latDz * (puffCenterW + dw);
                    if (Biome18FeatureHelper.safeSetIfAir(
                            level, rawOrigin, centerChunk, cursor, wx, y0 + 2, wz, cloudBank, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }
            }
        }

        return placed >= 14;
    }
}
