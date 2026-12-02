package ddraig.net.entropica.worldgen.feature.biome35;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * Biome #35 Feature #2: Timberline Whisper-Ash Bristlecone ({@code aura_alpine_timberline_ash_bristlecone}).
 * Gnarled wind-sculpted timberline Zephyr Whisper-Ash clinging to Calcite and Aegis-Plated Stone crags,
 * with stripped sun-bleached deadwood ribs and slope-cleared canopy banners.
 */
public class TimberlineAshBristleconeFeature extends Feature<NoneFeatureConfiguration> {

    public TimberlineAshBristleconeFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int groundY = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (groundY == Integer.MIN_VALUE || groundY + 13 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dy = 1; dy <= 7; dy++) {
            cursor.set(ox, groundY + dy, oz);
            if (!AuraAlpineFeatureHelper.isPassThrough(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState aegisStone = AuraAlpineFeatureHelper.aegisPlatedStone();
        BlockState logY = AuraAlpineFeatureHelper.zephyrAshLog(Direction.Axis.Y);
        BlockState strippedY = AuraAlpineFeatureHelper.strippedZephyrAshLog(Direction.Axis.Y);
        BlockState woodY = AuraAlpineFeatureHelper.zephyrAshWood(Direction.Axis.Y);
        BlockState leaves = AuraAlpineFeatureHelper.zephyrAshLeaves();

        // Crag root grip of Calcite, Coarse Dirt, and Aegis-Plated Stone
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5) continue;
                int ry = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, ox + dx, groundY, oz + dz, 2, 4);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 3) {
                    BlockState cap = (Math.abs(dx) + Math.abs(dz) <= 1) ? calcite
                            : (random.nextBoolean() ? coarseDirt : aegisStone);
                    AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, ox + dx, ry, oz + dz, calcite, cap, 4);
                }
            }
        }

        Direction leeDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction crossDir = leeDir.getClockWise();
        int lx = leeDir.getStepX();
        int lz = leeDir.getStepZ();
        int cx = crossDir.getStepX();
        int cz = crossDir.getStepZ();

        // Gnarled root claws
        AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, ox - lx, groundY + 1, oz - lz, calcite, woodY, 3);
        AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, ox + cx, groundY, oz + cz, calcite, woodY, 3);

        int height = 7 + random.nextInt(3); // 7..9 blocks tall
        int tx = ox;
        int tz = oz;
        for (int dy = 0; dy <= height; dy++) {
            if (dy == 4 || dy == 6) {
                int nx = tx + lx;
                int nz = tz + lz;
                if (AuraAlpineFeatureHelper.isBoughClearOfSlope(level, cursor, nx, groundY + dy, nz)) {
                    AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, tx, groundY + dy, tz, woodY);
                    tx = nx;
                    tz = nz;
                }
            }
            BlockState st = (dy >= height - 1) ? strippedY : logY;
            AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, tx, groundY + dy, tz, st);
        }

        // Sun-bleached windward deadwood snag spike
        int snagX = ox - lx;
        int snagZ = oz - lz;
        int snagBaseY = groundY + 4;
        if (AuraAlpineFeatureHelper.isBoughClearOfSlope(level, cursor, snagX, snagBaseY + 1, snagZ)) {
            AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, snagX, snagBaseY, snagZ, strippedY);
            AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, snagX, snagBaseY + 1, snagZ, strippedY);
        }

        // High wind-flag foliage banner strictly clear of rising slopes (starting at dy >= 6)
        int bannerY = groundY + height;
        for (int dy = -1; dy <= 1; dy++) {
            for (int s = -1; s <= 3; s++) {
                for (int w = -2; w <= 2; w++) {
                    double norm = (s < 0 ? s * s * 0.9D : (s * s) / 6.5D) + (w * w) / 3.2D + (dy * dy) / 2.2D;
                    if (norm <= 1.0D) {
                        int fx = tx + lx * s + cx * w;
                        int fz = tz + lz * s + cz * w;
                        AuraAlpineFeatureHelper.safeSetLeaf(level, center, cursor, fx, bannerY + dy, fz, leaves);
                    }
                }
            }
        }

        AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, ox + cx, groundY + 1, oz + cz, "alpine_edelweiss");
        AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, ox - cx, groundY + 1, oz - cz, "aura_wind_bell");
        return true;
    }
}
