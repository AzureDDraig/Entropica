package ddraig.net.entropica.worldgen.feature.biome37;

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

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #37 Feature #9: Sunken Dew-Pond Lily Hollow ({@code mossy_meadow_sunken_dew_pond_lily_hollow}).
 * Carves a recessed clear {@code Blocks.WATER} spring pond (radius 3) rimmed in {@code overgrown_stone},
 * {@code Blocks.CALCITE}, and {@code Blocks.CLAY}, with 1-2 floating {@code auroral_lily_pad} blocks
 * resting on the water surface ({@code waterY + 1}).
 */
public class SunkenDewPondLilyHollowFeature extends Feature<NoneFeatureConfiguration> {

    public SunkenDewPondLilyHollowFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int anchorY = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (anchorY == Integer.MIN_VALUE || anchorY <= level.getMinY() + 5) {
            return false;
        }

        int waterY = anchorY;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int checkY = Biome37FeatureHelper.findGroundYNear(
                    level, center, cursor, ox + dir.getStepX() * 3, anchorY, oz + dir.getStepZ() * 3, 2, 3);
            if (checkY == Integer.MIN_VALUE || Math.abs(checkY - anchorY) > 2) {
                return false;
            }
            waterY = Math.min(waterY, checkY);
        }
        if (waterY <= level.getMinY() + 5) {
            return false;
        }

        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState clay = Blocks.CLAY.defaultBlockState();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        List<int[]> surfaceWaterSpots = new ArrayList<>();
        List<int[]> mossyRimSpots = new ArrayList<>();

        // Sculpt watertight radius-3 spring pond and rim
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 13) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;

                if (distSq <= 6) {
                    // Pond interior (2 blocks deep at center, 1 block deep on shelf)
                    int localDepth = (distSq <= 2) ? 2 : 1;

                    // Clear air above water surface
                    for (int clearDy = 1; clearDy <= 2; clearDy++) {
                        cursor.set(wx, waterY + clearDy, wz);
                        if (!level.getBlockState(cursor).isAir()) {
                            Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + clearDy, wz, air);
                        }
                    }

                    // Seal pond floor beneath water
                    BlockState bedMat = switch (random.nextInt(4)) {
                        case 0, 1 -> clay;
                        case 2 -> calcite;
                        default -> overgrown;
                    };
                    Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - localDepth, wz, bedMat);
                    if (localDepth == 1) {
                        Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 2, wz, overgrown);
                    } else {
                        Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 3, wz, overgrown);
                    }

                    // Fill clear spring water up to waterY
                    for (int d = 0; d < localDepth; d++) {
                        Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - d, wz, water);
                    }
                    surfaceWaterSpots.add(new int[]{wx, wz});
                } else {
                    // Watertight radius-3 rim of overgrown_stone, calcite, clay, and vitae_moss
                    int roll = random.nextInt(10);
                    BlockState rimMat;
                    if (roll < 4) {
                        rimMat = overgrown;
                        mossyRimSpots.add(new int[]{wx, wz});
                    } else if (roll < 6) {
                        rimMat = calcite;
                    } else if (roll < 8) {
                        rimMat = clay;
                    } else {
                        rimMat = vitaeMoss;
                        mossyRimSpots.add(new int[]{wx, wz});
                    }

                    Biome37FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY, wz, overgrown, rimMat, 4);
                    Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 1, wz,
                            roll < 6 ? overgrown : clay);

                    cursor.set(wx, waterY + 1, wz);
                    if (Biome37FeatureHelper.isNaturalMeadowGround(level.getBlockState(cursor))) {
                        Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + 1, wz, air);
                    }
                }
            }
        }

        // Float 1-2 auroral_lily_pad blocks directly on the water surface (waterY + 1)
        BlockState lilyPad = Biome37FeatureHelper.auroralLilyPad();
        int targetLilies = 1 + random.nextInt(2); // 1..2
        int liliesPlaced = 0;
        if (!surfaceWaterSpots.isEmpty()) {
            int startIdx = random.nextInt(surfaceWaterSpots.size());
            int step = Math.max(1, surfaceWaterSpots.size() / (targetLilies + 1));
            for (int k = 0; k < surfaceWaterSpots.size() && liliesPlaced < targetLilies; k++) {
                int[] spot = surfaceWaterSpots.get((startIdx + k * step) % surfaceWaterSpots.size());
                cursor.set(spot[0], waterY, spot[1]);
                boolean hasWaterBelow = level.getBlockState(cursor).is(Blocks.WATER);
                cursor.set(spot[0], waterY + 1, spot[1]);
                if (hasWaterBelow && level.getBlockState(cursor).isAir()) {
                    Biome37FeatureHelper.safeSetBlock(level, center, cursor, spot[0], waterY + 1, spot[1], lilyPad);
                    liliesPlaced++;
                }
            }
        }

        // Light sparse garnish on the mossy rim
        for (int[] rim : mossyRimSpots) {
            if (Biome37FeatureHelper.sparseGarnishPass(random) && random.nextBoolean()) {
                Biome37FeatureHelper.tryPlaceMeadowFloraDirect(level, center, cursor, random,
                        rim[0], waterY + 1, rim[1],
                        random.nextBoolean() ? "auroral_buttercup" : "vitae_orchid");
                break;
            }
        }

        return true;
    }
}
