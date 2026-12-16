package ddraig.net.entropica.worldgen.feature.biome31;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.block.EntropicaFloraGroundHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Biome #31 Natural Feature #10: Sunlit Nectar &amp; Sundew Glade
 * ({@code amber_pine_vale_sunlit_nectar_glade}).
 *
 * <p>Warm microclimate clearing ({@code 5-7} radius) of {@code entropica:resinous_pine_duff}
 * and {@link Blocks#PODZOL} blooming with {@code entropica:amber_nectar_blossom},
 * {@code entropica:amber_sundew}, and {@link net.minecraft.world.level.block.SweetBerryBushBlock}
 * ({@code AGE = 2..3}, {@code 0} stairs, {@code 0} slabs, {@code 0} bricks).</p>
 */
public class SunlitNectarSundewGladeFeature extends Feature<NoneFeatureConfiguration> {

    public SunlitNectarSundewGladeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int baseGy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ox, origin.getY(), oz, 6, 10);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }

        int radius = 5 + random.nextInt(3); // 5..7 warm glade radius
        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox - radius - 1, oz - radius - 1)
                || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, ox + radius + 1, oz + radius + 1)) {
            return false;
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState duff = TaigaMarginPineBerryMosaicFeature.resinousPineDuff();
        BlockState blossom = TaigaMarginPineBerryMosaicFeature.amberNectarBlossom();
        BlockState sundew = TaigaMarginPineBerryMosaicFeature.amberSundew();

        // Pass 1: Lay warm snow-free Resinous Pine Duff & Podzol clearing
        List<BlockPos> gladeCells = new ArrayList<>();
        double maxR2 = radius * radius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > maxR2) {
                    continue;
                }
                double falloff = 1.0D - (distSq / (maxR2 + 0.5D));
                if (distSq > (radius - 1.5D) * (radius - 1.5D) && random.nextDouble() > falloff * 0.90D + 0.18D) {
                    continue;
                }

                int x = ox + dx;
                int z = oz + dz;
                int gy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 4) {
                    continue;
                }
                cursor.set(x, gy, z);
                if (EntropicaFloraGroundHelper.isAnyIce(level.getBlockState(cursor))) {
                    continue;
                }

                BlockState soil = (distSq <= maxR2 * 0.52D || random.nextFloat() < 0.58F) ? duff : podzol;
                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, gy, z, stone, soil, 4);
                TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(level, centerChunk, cursor, x, gy + 1, z);
                gladeCells.add(new BlockPos(x, gy + 1, z));
            }
        }

        if (gladeCells.size() < 12) {
            return false;
        }

        // Pass 2: Bloom Amber Nectar Blossom, Amber Sundew, and ripe Sweet Berry Bushes (AGE = 2..3)
        Collections.shuffle(gladeCells, new java.util.Random(random.nextLong()));
        int targetBlooms = Math.min(gladeCells.size() / 4, 3 + random.nextInt(3));
        int placed = 0;

        for (BlockPos spot : gladeCells) {
            if (placed >= targetBlooms) {
                break;
            }
            double dSq = (spot.getX() - ox) * (spot.getX() - ox) + (spot.getZ() - oz) * (spot.getZ() - oz);
            boolean outerRing = dSq >= maxR2 * 0.45D;

            BlockState flora;
            float roll = random.nextFloat();
            if (outerRing && roll < 0.36F) {
                flora = TaigaMarginPineBerryMosaicFeature.sweetBerryBush(random);
            } else if (roll < 0.54F) {
                flora = blossom;
            } else if (roll < 0.90F) {
                flora = sundew;
            } else {
                flora = TaigaMarginPineBerryMosaicFeature.sweetBerryBush(random);
            }

            if (TaigaMarginPineBerryMosaicFeature.tryPlaceValeFloraDirect(
                    level, centerChunk, cursor, random, spot.getX(), spot.getY(), spot.getZ(), flora, true)) {
                placed++;
            }
        }

        return placed >= 1;
    }
}
