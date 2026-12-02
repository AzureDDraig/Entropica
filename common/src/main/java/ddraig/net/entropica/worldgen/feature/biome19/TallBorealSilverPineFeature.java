package ddraig.net.entropica.worldgen.feature.biome19;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #19 Feature #2 &amp; {@code 1x1} {@code TreeGrower} Feature:
 * {@code Tall Boreal Silver Pine} ({@code 13-19} blocks tall).
 *
 * <p>Builds a slender spire-crowned {@code 1x1} {@code silver_pine_log} conifer with alternating
 * wide/narrow whorls of persistent {@code silver_pine_leaves} and a basal ring of pure pine-needles
 * {@code silver_needle_carpet}.</p>
 */
public class TallBorealSilverPineFeature extends Feature<NoneFeatureConfiguration> {

    public TallBorealSilverPineFeature(Codec<NoneFeatureConfiguration> codec) {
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

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int groundY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, tx, rawOrigin.getY(), tz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        int height = 13 + random.nextInt(7); // 13..19 blocks tall!
        if (groundY + height + 3 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!Biome19FeatureHelper.isAirSnowOrReplaceableFoliage(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState logY = Biome19FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState leaves = Biome19FeatureHelper.persistentSilverPineLeaves();
        BlockState needleCarpet = Biome19FeatureHelper.silverNeedleCarpet();
        BlockState snowDust = Biome19FeatureHelper.snowLayers(1);

        // 1. Vertical 1x1 Silver Pine trunk rooted 1 block into soil
        for (int dy = 0; dy <= height - 1; dy++) {
            Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, tx, groundY + dy, tz, logY);
        }

        // 2. Alternating boreal needle whorls
        int crownStart = Math.max(4, (int) (height * 0.28F));
        for (int dy = crownStart; dy <= height; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, (height - crownStart));
            double whorlScale = ((dy - crownStart) % 2 == 0) ? 1.0D : 0.64D;
            double maxRad = (3.25D * (1.0D - Math.pow(prog, 0.90D)) + 0.50D) * whorlScale;
            int bound = (int) Math.ceil(maxRad);

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    if (dx == 0 && dz == 0 && dy <= height - 1) {
                        continue;
                    }
                    double dist = Math.hypot(dx, dz);
                    if (dist <= maxRad) {
                        int lx = tx + dx;
                        int ly = groundY + dy;
                        int lz = tz + dz;
                        Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, lx, ly, lz, leaves);
                        if (!isSaplingGrowth && dist > maxRad * 0.64D && ((dx + dz + dy) & 3) == 0) {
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

        // Conifer leader spire tip
        Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, tx, groundY + height, tz, leaves);
        Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, tx, groundY + height + 1, tz, leaves);
        Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, tx, groundY + height + 2, tz, leaves);

        // 3. Basal Silver Needle Carpet scatter during worldgen
        if (!isSaplingGrowth) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    if (Math.hypot(dx, dz) <= 2.3D && random.nextFloat() < 0.65F) {
                        int gy = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, tx + dx, groundY + 1, tz + dz, 2, 2);
                        if (gy != Integer.MIN_VALUE) {
                            Biome19FeatureHelper.tryPlaceCarpetOrSnow(level, centerChunk, cursor, tx + dx, gy, tz + dz, needleCarpet);
                        }
                    }
                }
            }
        }

        return true;
    }
}
