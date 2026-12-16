package ddraig.net.entropica.worldgen.feature.biome44;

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
 * Biome #44 Feature #9: Overgrown Boulder Knoll ({@code storm_swept_plains_boulder_knoll}).
 * Places a moss-draped {@code overgrown_stone} and {@link Blocks#ANDESITE} prairie erratic
 * boulder resting on a gentle knoll skirt with 1-2 {@code static_spear_grass} tufts on
 * the leeward side.
 */
public class StormPlainsOvergrownBoulderKnollFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsOvergrownBoulderKnollFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int baseY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 5 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int gy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox + dx, baseY, oz + dz, 2, 2);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                    return false;
                }
            }
        }

        Direction leeward = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        Direction cross = leeward.getClockWise();
        int lx = leeward.getStepX();
        int lz = leeward.getStepZ();
        int cx = cross.getStepX();
        int cz = cross.getStepZ();

        BlockState overgrown = Biome44FeatureHelper.overgrownStone();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();

        int boulderPeakH = 2 + random.nextInt(2); // 2..3 blocks above ground

        // Knoll skirt and erratic boulder mass
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 5) {
                    continue;
                }
                int wx = ox + dx;
                int wz = oz + dz;
                int gy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, wx, baseY, wz, 2, 2);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }

                if (distSq == 0) {
                    Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, andesite, andesite, 3);
                    for (int dy = 1; dy <= boulderPeakH; dy++) {
                        BlockState st = (dy == boulderPeakH) ? overgrown : andesite;
                        Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, gy + dy, wz, st);
                    }
                } else if (distSq == 1) {
                    boolean leeSide = (dx == lx && dz == lz);
                    int shoulderH = leeSide ? 1 : Math.max(1, boulderPeakH - 1);
                    Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, andesite, andesite, 3);
                    for (int dy = 1; dy <= shoulderH; dy++) {
                        BlockState st = (dy == shoulderH)
                                ? (random.nextInt(4) == 0 ? andesite : overgrown)
                                : (random.nextInt(3) == 0 ? mossyCobble : andesite);
                        Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, gy + dy, wz, st);
                    }
                } else if (distSq == 2 && random.nextBoolean()) {
                    // Asymmetric boulder flank lobe
                    Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, andesite, coarseDirt, 2);
                    BlockState flankTop = random.nextBoolean() ? overgrown : andesite;
                    Biome44FeatureHelper.safeSetSoft(level, center, cursor, wx, gy + 1, wz, flankTop);
                } else {
                    // Grounded prairie knoll skirt
                    BlockState skirt = (random.nextInt(3) == 0) ? coarseDirt : overgrown;
                    Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, andesite, skirt, 2);
                }
            }
        }

        // Place 1-2 Static Spear-Grass tufts on the sheltered leeward side of the boulder
        List<int[]> leewardCandidates = new ArrayList<>();
        leewardCandidates.add(new int[]{ox + lx * 2, oz + lz * 2});
        leewardCandidates.add(new int[]{ox + lx * 2 + cx, oz + lz * 2 + cz});
        leewardCandidates.add(new int[]{ox + lx * 2 - cx, oz + lz * 2 - cz});
        leewardCandidates.add(new int[]{ox + lx + cx, oz + lz + cz});

        int targetTufts = 1 + random.nextInt(2); // 1..2
        int placedTufts = 0;
        for (int[] spot : leewardCandidates) {
            if (placedTufts >= targetTufts) {
                break;
            }
            int sgy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, spot[0], baseY, spot[1], 2, 2);
            if (sgy != Integer.MIN_VALUE && Math.abs(sgy - baseY) <= 2) {
                if (Biome44FeatureHelper.tryPlaceStaticSpearGrass(level, center, cursor, spot[0], sgy + 1, spot[1])) {
                    placedTufts++;
                }
            }
        }

        return true;
    }
}
