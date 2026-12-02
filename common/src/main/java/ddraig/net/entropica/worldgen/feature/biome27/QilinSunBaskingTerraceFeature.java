package ddraig.net.entropica.worldgen.feature.biome27;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #27 Natural Feature #10: Qilin Sun-Basking Terrace ({@code luminous_crags_qilin_sun_basking_terrace}).
 * Flat natural {@code Aureate Calcite} and {@code Calcite} sun ledges cradled on mountain slopes,
 * ringed with both {@code 1-tall} and {@code 2-tall} {@code Aegis Rose} and {@code Vitae Orchid} (0 bricks!).
 */
public class QilinSunBaskingTerraceFeature extends Feature<NoneFeatureConfiguration> {

    public QilinSunBaskingTerraceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int terraceY = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, origin.getY(), cz, 6, 8);
        if (terraceY == Integer.MIN_VALUE || terraceY < 104) {
            return false;
        }

        int rx = 3 + random.nextInt(2); // 3..4
        int rz = 3 + random.nextInt(2); // 3..4

        // Confirm at least 3 sides have nearby slope support so terrace sits naturally into the mountainside
        int supportedSides = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int ey = Biome27FeatureHelper.findGroundYNear(
                    level, centerChunk, cursor, cx + dir.getStepX() * rx, terraceY, cz + dir.getStepZ() * rz, 4, 6);
            if (ey != Integer.MIN_VALUE && Math.abs(ey - terraceY) <= 5) {
                supportedSides++;
            }
        }
        if (supportedSides < 3) {
            return false;
        }

        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState shortAegisRose = Biome27FeatureHelper.aegisRose();
        Block tallAegisRose = Biome27FeatureHelper.tallAegisRoseBlock();
        BlockState shortVitaeOrchid = Biome27FeatureHelper.vitaeOrchid();
        Block tallVitaeOrchid = Biome27FeatureHelper.tallVitaeOrchidBlock();

        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                double norm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                if (norm > 1.05D) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;

                boolean innerSunPad = norm <= 0.52D;
                BlockState cap = innerSunPad
                        ? (random.nextFloat() < 0.76F ? aureate : calcite)
                        : (random.nextFloat() < 0.45F ? aureate : calcite);
                Biome27FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, terraceY, z, diorite, cap, 7);

                // Clear gentle overhang rocks 1..3 blocks above the basking terrace
                for (int clearY = 1; clearY <= 3; clearY++) {
                    cursor.set(x, terraceY + clearY, z);
                    if (Biome27FeatureHelper.isNaturalCragGround(level.getBlockState(cursor))) {
                        Biome27FeatureHelper.safeSetBlock(
                                level, centerChunk, cursor, x, terraceY + clearY, z, Blocks.AIR.defaultBlockState());
                    }
                }

                // Ring outer rim with 1-tall & 2-tall Aegis Roses and Vitae Orchids while keeping center open for Qilins!
                if (norm > 0.56D && random.nextFloat() < 0.42F) {
                    float roll = random.nextFloat();
                    if (roll < 0.24F) {
                        Biome27FeatureHelper.tryPlaceDoubleCragFlora(
                                level, centerChunk, cursor, x, terraceY + 1, z, tallAegisRose);
                    } else if (roll < 0.48F) {
                        Biome27FeatureHelper.tryPlaceDoubleCragFlora(
                                level, centerChunk, cursor, x, terraceY + 1, z, tallVitaeOrchid);
                    } else if (roll < 0.74F) {
                        Biome27FeatureHelper.tryPlaceSingleCragFlora(
                                level, centerChunk, cursor, x, terraceY + 1, z, shortAegisRose, false);
                    } else {
                        Biome27FeatureHelper.tryPlaceSingleCragFlora(
                                level, centerChunk, cursor, x, terraceY + 1, z, shortVitaeOrchid, false);
                    }
                }
            }
        }

        return true;
    }
}
