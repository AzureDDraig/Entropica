package ddraig.net.entropica.worldgen.feature.biome19;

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
 * Biome #19 Feature #3: {@code Snow-Draped Young Silver-Pine Thicket} ({@code 6-10} blocks tall).
 *
 * <p>Places multi-age young pole-pines, natural {@code silver_pine_sapling} regeneration, and
 * {@code silver_wintergreen} shrubs across hillside gaps for dense boreal forest clumping.</p>
 */
public class YoungSilverPineThicketFeature extends Feature<NoneFeatureConfiguration> {

    public YoungSilverPineThicketFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        BlockState logY = Biome19FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState leaves = Biome19FeatureHelper.persistentSilverPineLeaves();

        int placedTrees = 0;
        int count = 2 + random.nextInt(2); // 2..3 young pole pines per thicket

        for (int i = 0; i < count; i++) {
            int ox = (i == 0) ? 0 : (random.nextInt(7) - 3);
            int oz = (i == 0) ? 0 : (random.nextInt(7) - 3);
            int tx = rawOrigin.getX() + ox;
            int tz = rawOrigin.getZ() + oz;

            int groundY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, tx, rawOrigin.getY(), tz, 3, 4);
            if (groundY == Integer.MIN_VALUE) {
                continue;
            }

            int h = 6 + random.nextInt(5); // 6..10 blocks tall
            boolean clear = true;
            for (int dy = 1; dy <= h; dy++) {
                cursor.set(tx, groundY + dy, tz);
                if (!Biome19FeatureHelper.isAirSnowOrReplaceableFoliage(level.getBlockState(cursor))) {
                    clear = false;
                    break;
                }
            }
            if (!clear) {
                continue;
            }

            for (int dy = 1; dy <= h - 1; dy++) {
                Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, tx, groundY + dy, tz, logY);
            }

            for (int dy = 2; dy <= h; dy++) {
                double rad = Math.max(0.65D, 2.15D * (1.0D - (dy - 2) / (double) Math.max(1, h - 1)));
                if ((dy & 1) == 1 && dy < h - 1) {
                    rad *= 0.75D;
                }
                int bound = (int) Math.ceil(rad);
                for (int dx = -bound; dx <= bound; dx++) {
                    for (int dz = -bound; dz <= bound; dz++) {
                        if (dx == 0 && dz == 0 && dy < h - 1) {
                            continue;
                        }
                        if (Math.hypot(dx, dz) <= rad) {
                            Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, tx + dx, groundY + dy, tz + dz, leaves);
                        }
                    }
                }
            }
            Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, tx, groundY + h, tz, leaves);
            Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, tx, groundY + h + 1, tz, leaves);
            placedTrees++;
        }

        if (placedTrees == 0) {
            return false;
        }

        // Scatter 1-2 natural Silver Pine Saplings & Hoarfrost Wintergreen around the thicket margin
        for (int s = 0; s < 3; s++) {
            int sx = rawOrigin.getX() + random.nextInt(7) - 3;
            int sz = rawOrigin.getZ() + random.nextInt(7) - 3;
            int gy = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, sx, rawOrigin.getY(), sz, 2, 3);
            if (gy != Integer.MIN_VALUE) {
                if (s < 2) {
                    Biome19FeatureHelper.tryPlaceFlora(
                            level, centerChunk, cursor, sx, gy + 1, sz,
                            Biome19FeatureHelper.SILVER_PINE_SAPLING_ID, Blocks.SPRUCE_SAPLING);
                } else {
                    Biome19FeatureHelper.tryPlaceFlora(
                            level, centerChunk, cursor, sx, gy + 1, sz,
                            Biome19FeatureHelper.SILVER_WINTERGREEN_ID, Blocks.SWEET_BERRY_BUSH);
                }
            }
        }

        return true;
    }
}
