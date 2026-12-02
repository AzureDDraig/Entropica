package ddraig.net.entropica.worldgen.feature.biome35;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #35 Feature #4: Valley Cloud-Sea Stepping Shelf ({@code aura_alpine_valley_cloud_shelf}).
 * Billowy {@code entropica:cloud_bank_block} waist collars and low-basin mist shelves strictly clamped
 * to {@code Y <= 126} so the cloud sea stays nestled below the sharp alpine peaks!
 */
public class ValleyCloudShelfFeature extends Feature<NoneFeatureConfiguration> {

    public static final int MAX_CLOUD_SHELF_Y = 126;
    private static final int[][] CARDINAL_DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    public ValleyCloudShelfFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() > MAX_CLOUD_SHELF_Y) {
            return false;
        }

        ChunkPos center = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), center.getMinBlockX() + 4, center.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), center.getMinBlockZ() + 4, center.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int y0 = Math.min(rawOrigin.getY(), MAX_CLOUD_SHELF_Y - 2);
        BlockState cloudBank = AuraAlpineFeatureHelper.cloudBankBlock();

        // 1. Prefer hugging an adjacent mountain cliff wall in the <= Y=126 cloud-sea band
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
                if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, sx, sz)) {
                    continue;
                }
                cursor.set(sx, y0, sz);
                boolean solidWall = AuraAlpineFeatureHelper.isNaturalAlpineGround(level.getBlockState(cursor));
                cursor.set(sx, y0 - 1, sz);
                boolean solidBelow = AuraAlpineFeatureHelper.isNaturalAlpineGround(level.getBlockState(cursor));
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

        int placed = 0;
        if (wallX != Integer.MIN_VALUE) {
            int latDx = -outDz;
            int latDz = outDx;
            int halfWidth = 3 + random.nextInt(2);
            int shelfOut = 4 + random.nextInt(2);
            for (int u = 0; u <= shelfOut; u++) {
                double reach = u / (double) shelfOut;
                double maxW = halfWidth * Math.sqrt(Math.max(0.15D, 1.0D - reach * reach * 0.65D));
                int wBound = (int) Math.ceil(maxW);
                for (int w = -wBound; w <= wBound; w++) {
                    if (Math.abs(w) > maxW) continue;
                    int wx = wallX + outDx * u + latDx * w;
                    int wz = wallZ + outDz * u + latDz * w;
                    if (placeCloudBlockClamped(level, center, cursor, wx, y0, wz, cloudBank)) {
                        placed++;
                    }
                    if (u <= shelfOut - 1 && (((u + w) & 1) == 0 || u <= 2)) {
                        if (placeCloudBlockClamped(level, center, cursor, wx, y0 + 1, wz, cloudBank)) {
                            placed++;
                        }
                    }
                }
            }
            return placed >= 8;
        }

        // 2. Low cirque / valley-floor cloud-sea shelf (strictly <= Y=126)
        int groundY = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, cx, y0, cz, 4, 14);
        if (groundY == Integer.MIN_VALUE || groundY > MAX_CLOUD_SHELF_Y - 2) {
            return false;
        }

        int shelfY = Math.min(MAX_CLOUD_SHELF_Y - 1, groundY + 2);
        int radX = 3 + random.nextInt(2);
        int radZ = 2 + random.nextInt(2);
        for (int dx = -radX; dx <= radX; dx++) {
            for (int dz = -radZ; dz <= radZ; dz++) {
                double norm = (dx * dx) / (double) ((radX + 0.5D) * (radX + 0.5D))
                        + (dz * dz) / (double) ((radZ + 0.5D) * (radZ + 0.5D));
                if (norm <= 1.0D) {
                    if (placeCloudBlockClamped(level, center, cursor, cx + dx, shelfY, cz + dz, cloudBank)) {
                        placed++;
                    }
                    if (norm <= 0.48D && shelfY + 1 <= MAX_CLOUD_SHELF_Y) {
                        if (placeCloudBlockClamped(level, center, cursor, cx + dx, shelfY + 1, cz + dz, cloudBank)) {
                            placed++;
                        }
                    }
                }
            }
        }
        return placed >= 8;
    }

    private static boolean placeCloudBlockClamped(WorldGenLevel level, ChunkPos center,
                                                  BlockPos.MutableBlockPos cursor,
                                                  int x, int y, int z, BlockState cloudState) {
        if (y > MAX_CLOUD_SHELF_Y || y <= level.getMinY() + 1 || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, x, z)) {
            return false;
        }
        cursor.set(x, y, z);
        BlockState cur = level.getBlockState(cursor);
        if (cur.isAir() && cur.getFluidState().isEmpty()) {
            level.setBlock(cursor, cloudState, 2);
            return true;
        }
        return false;
    }
}
