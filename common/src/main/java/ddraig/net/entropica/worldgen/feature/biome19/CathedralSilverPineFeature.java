package ddraig.net.entropica.worldgen.feature.biome19;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #19 Feature #1 &amp; {@code 2x2} Mega {@code TreeGrower} Feature:
 * {@code Cathedral Old-Growth Silver Pine} ({@code 22-28} blocks tall).
 *
 * <p>Builds a colossal {@code 2x2} {@code silver_pine_log} trunk anchored into boreal soil with
 * flared {@code silver_pine_wood} root buttresses, sweeping lobed whorls of persistent
 * {@code silver_pine_leaves}, snow-dusted upper boughs, and a basal ring of pure pine-needles
 * {@code silver_needle_carpet}.</p>
 */
public class CathedralSilverPineFeature extends Feature<NoneFeatureConfiguration> {

    public CathedralSilverPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        boolean isSaplingGrowth = level instanceof ServerLevel;
        int tx = rawOrigin.getX();
        int tz = rawOrigin.getZ();

        if (!isSaplingGrowth) {
            // Keep worldgen 2x2 canopy radius (~6) safely inside the 3x3 chunk write window
            int minX = centerChunk.getMinBlockX() - 8;
            int maxX = centerChunk.getMaxBlockX() + 7;
            int minZ = centerChunk.getMinBlockZ() - 8;
            int maxZ = centerChunk.getMaxBlockZ() + 7;
            if (tx < minX || tx > maxX || tz < minZ || tz > maxZ) {
                return false;
            }
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int g00 = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, tx, rawOrigin.getY(), tz, 3, 4);
        int g10 = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, tx + 1, rawOrigin.getY(), tz, 3, 4);
        int g01 = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, tx, rawOrigin.getY(), tz + 1, 3, 4);
        int g11 = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, tx + 1, rawOrigin.getY(), tz + 1, 3, 4);

        if (g00 == Integer.MIN_VALUE || g10 == Integer.MIN_VALUE || g01 == Integer.MIN_VALUE || g11 == Integer.MIN_VALUE) {
            return false;
        }

        int minG = Math.min(Math.min(g00, g10), Math.min(g01, g11));
        int maxG = Math.max(Math.max(g00, g10), Math.max(g01, g11));
        if (!isSaplingGrowth && (maxG - minG > 3)) {
            return false;
        }

        int groundY = isSaplingGrowth ? rawOrigin.getY() - 1 : minG;
        int height = 22 + random.nextInt(7); // 22..28 blocks tall!
        if (groundY + height + 4 >= level.getMaxY() - 1) {
            return false;
        }

        // Check vertical trunk clearance
        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!Biome19FeatureHelper.isAirSnowOrReplaceableFoliage(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState logY = Biome19FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState woodY = Biome19FeatureHelper.silverPineWood(Direction.Axis.Y);
        BlockState leaves = Biome19FeatureHelper.persistentSilverPineLeaves();
        BlockState needleCarpet = Biome19FeatureHelper.silverNeedleCarpet();
        BlockState mossBlock = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState snowDust = Biome19FeatureHelper.snowLayers(1);

        // 1. Grounded 2x2 core trunk (-2..height-1) so steep slopes never expose floating roots
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = -2; dy <= height - 1; dy++) {
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, tx + dx, groundY + dy, tz + dz, logY);
                }
            }
        }

        // 2. Flared old-growth root buttresses anchored 2 blocks into soil
        int[][] buttresses = {
                {-1, 0, 3}, {2, 1, 3}, {0, -1, 3}, {1, 2, 3},
                {-1, 1, 2}, {2, 0, 2}, {1, -1, 2}, {0, 2, 2}
        };
        for (int[] b : buttresses) {
            int bx = tx + b[0];
            int bz = tz + b[1];
            int bh = b[2] - random.nextInt(2);
            for (int dy = -2; dy <= bh; dy++) {
                if (dy <= 0 || random.nextFloat() < 0.85F) {
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, groundY + dy, bz, woodY);
                }
            }
        }

        // 3. Sweeping lobed whorls of metallic Silver Pine Leaves + snow-dusted upper boughs
        int crownStart = Math.max(6, (int) (height * 0.28F));
        for (int dy = crownStart; dy <= height + 1; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, (height + 1 - crownStart));
            double whorlScale = ((dy - crownStart) % 3 == 2) ? 0.58D : 1.0D;
            double maxRad = (5.2D * (1.0D - Math.pow(prog, 0.88D)) + 0.65D) * whorlScale;
            int bound = (int) Math.ceil(maxRad) + 1;

            for (int dx = -bound; dx <= bound + 1; dx++) {
                for (int dz = -bound; dz <= bound + 1; dz++) {
                    if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1 && dy <= height - 1) {
                        continue;
                    }
                    double dist = Math.hypot(dx - 0.5D, dz - 0.5D);
                    double ang = Math.atan2(dz - 0.5D, dx - 0.5D);
                    double lobe = 1.0D + 0.14D * Math.cos(ang * 6.0D + dy * 1.1D);
                    if (dist <= maxRad * lobe) {
                        int lx = tx + dx;
                        int ly = groundY + dy;
                        int lz = tz + dz;
                        Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, lx, ly, lz, leaves);
                        if (!isSaplingGrowth && dist > maxRad * 0.66D && ((dx + dz + dy) & 3) == 0) {
                            cursor.set(lx, ly + 1, lz);
                            if (Biome19FeatureHelper.canWrite(level, centerChunk, lx, ly + 1, lz)
                                    && level.getBlockState(cursor).isAir()
                                    && snowDust.canSurvive(level, cursor)) {
                                level.setBlock(cursor, snowDust, 2);
                            }
                        }
                    }
                }
            }
        }

        // Tall conifer leader spire
        for (int sy = height; sy <= height + 2; sy++) {
            Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, tx, groundY + sy, tz, leaves);
            if (sy <= height + 1) {
                Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, tx + 1, groundY + sy, tz, leaves);
            }
        }

        // 4. Basal Silver Needle Carpet & Moss ring (worldgen)
        if (!isSaplingGrowth) {
            for (int dx = -4; dx <= 5; dx++) {
                for (int dz = -4; dz <= 5; dz++) {
                    double r = Math.hypot(dx - 0.5D, dz - 0.5D);
                    if (r < 1.3D || r > 4.3D) {
                        continue;
                    }
                    int gx = tx + dx;
                    int gz = tz + dz;
                    int gy = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, gx, groundY + 1, gz, 2, 3);
                    if (gy == Integer.MIN_VALUE) {
                        continue;
                    }
                    if (r <= 2.8D && random.nextFloat() < 0.55F) {
                        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, gx, gy, gz, mossBlock);
                    }
                    if (random.nextFloat() < 0.72F) {
                        Biome19FeatureHelper.tryPlaceCarpetOrSnow(level, centerChunk, cursor, gx, gy, gz, needleCarpet);
                    }
                }
            }
        }

        return true;
    }
}
