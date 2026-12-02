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
 * Biome #27 Natural Feature #4: Warm Vitae Ledge Pool ({@code luminous_crags_warm_vitae_ledge_pool}).
 * Steaming non-freezing mountain travertine pools cradled on crag ledges, edged in
 * {@code Vitae Spring Stone}, {@code Aureate Calcite}, and {@code Calcite}, and blooming with
 * both {@code 1-tall} and {@code 2-tall} {@code Vitae Orchids}.
 */
public class WarmVitaeLedgePoolFeature extends Feature<NoneFeatureConfiguration> {

    public WarmVitaeLedgePoolFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int rimY = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, origin.getY(), cz, 6, 8);
        if (rimY == Integer.MIN_VALUE || rimY < 96) {
            return false;
        }

        int rx = 3 + random.nextInt(2); // 3..4
        int rz = 3 + random.nextInt(2); // 3..4

        // Verify surrounding terrain doesn't drop off into a sheer void cliff on all sides
        int minEdgeY = rimY;
        int maxEdgeY = rimY;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int ey = Biome27FeatureHelper.findGroundYNear(
                    level, centerChunk, cursor, cx + dir.getStepX() * rx, rimY, cz + dir.getStepZ() * rz, 4, 5);
            if (ey == Integer.MIN_VALUE) {
                return false;
            }
            minEdgeY = Math.min(minEdgeY, ey);
            maxEdgeY = Math.max(maxEdgeY, ey);
        }
        if (maxEdgeY - minEdgeY > 4) {
            return false;
        }
        int waterY = minEdgeY;

        BlockState springStone = Biome27FeatureHelper.vitaeSpringStone();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState shortVitae = Biome27FeatureHelper.vitaeOrchid();
        Block tallVitae = Biome27FeatureHelper.tallVitaeOrchidBlock();

        // Build solid travertine bowl & rim first so water is 100% sealed on every side and below
        for (int dx = -(rx + 1); dx <= (rx + 1); dx++) {
            for (int dz = -(rz + 1); dz <= (rz + 1); dz++) {
                double norm = (dx * dx) / (double) ((rx + 1) * (rx + 1))
                        + (dz * dz) / (double) ((rz + 1) * (rz + 1));
                if (norm > 1.05D) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                double innerNorm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);

                if (innerNorm <= 0.72D) {
                    // Warm glowing basin floor under water (Light 5 Aureate Calcite + Vitae Spring Stone prevents freezing!)
                    BlockState floor = random.nextFloat() < 0.58F ? springStone : aureate;
                    Biome27FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, waterY - 1, z, calcite, floor, 5);
                    Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, waterY, z, water);
                    for (int clearY = 1; clearY <= 3; clearY++) {
                        cursor.set(x, waterY + clearY, z);
                        if (!level.getBlockState(cursor).isAir()
                                && Biome27FeatureHelper.isNaturalCragGround(level.getBlockState(cursor))) {
                            Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor,
                                    x, waterY + clearY, z, Blocks.AIR.defaultBlockState());
                        }
                    }
                } else {
                    // Sealed travertine rim at waterY
                    BlockState rimBlock = random.nextFloat() < 0.42F ? springStone
                            : (random.nextFloat() < 0.75F ? aureate : calcite);
                    Biome27FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, waterY, z, calcite, rimBlock, 6);
                    for (int clearY = 1; clearY <= 2; clearY++) {
                        cursor.set(x, waterY + clearY, z);
                        if (Biome27FeatureHelper.isNaturalCragGround(level.getBlockState(cursor))) {
                            Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor,
                                    x, waterY + clearY, z, Blocks.AIR.defaultBlockState());
                        }
                    }

                    // Plant 1-tall & 2-tall Vitae Orchids and Golden Lichen along the warm pool rim
                    if (random.nextFloat() < 0.34F) {
                        if (random.nextFloat() < 0.38F) {
                            Biome27FeatureHelper.tryPlaceDoubleCragFlora(
                                    level, centerChunk, cursor, x, waterY + 1, z, tallVitae);
                        } else {
                            Biome27FeatureHelper.tryPlaceSingleCragFlora(
                                    level, centerChunk, cursor, x, waterY + 1, z, shortVitae, true);
                        }
                    } else if (random.nextFloat() < 0.25F) {
                        Biome27FeatureHelper.tryAttachLichen(
                                level, centerChunk, cursor, x, waterY + 1, z, Direction.DOWN, true);
                    }
                }
            }
        }
        return true;
    }
}
