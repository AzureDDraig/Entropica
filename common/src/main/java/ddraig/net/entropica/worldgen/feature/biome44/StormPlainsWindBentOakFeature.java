package ddraig.net.entropica.worldgen.feature.biome44;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature;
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
 * Biome #44 Feature #1: Wind-Bent Prairie Oak ({@code storm_swept_plains_wind_bent_oak}).
 * Builds a solitary wind-swept dark-canopy Oak tree whose upper trunk leans 1-2 blocks
 * downwind (+X / +Z) with asymmetric wind-streamed leaf clusters and rare 1-in-18
 * hanging {@code entropica:materia_echo_fruit}.
 */
public class StormPlainsWindBentOakFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsWindBentOakFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - 8, oz - 8)
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + 8, oz + 8)) {
            return false;
        }

        int groundY = Biome44FeatureHelper.findStrictTreeGroundY(level, center, cursor, ox, origin.getY(), oz);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        BlockPos groundPos = new BlockPos(ox, groundY, oz);
        BlockState ground = level.getBlockState(groundPos);
        if (!PonderosaSpireAmberPineFeature.isNaturalSoilOnly(ground)
                || Biome44FeatureHelper.hasOverheadCanopyOrTrunkConflict(level, groundPos.above(), center, cursor)) {
            return false;
        }

        int height = 7 + random.nextInt(4); // 7..10 blocks tall
        if (groundY + height + 4 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dy = 1; dy <= height + 1; dy++) {
            cursor.set(ox, groundY + dy, oz);
            if (!Biome44FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        // Prevailing storm wind pushes upper boughs downwind toward +X and/or +Z
        boolean primaryEast = random.nextBoolean();
        Direction mainWind = primaryEast ? Direction.EAST : Direction.SOUTH;
        Direction crossWind = primaryEast ? Direction.SOUTH : Direction.EAST;
        int wxStep = mainWind.getStepX();
        int wzStep = mainWind.getStepZ();
        int cxStep = crossWind.getStepX();
        int czStep = crossWind.getStepZ();

        BlockState logY = Biome44FeatureHelper.oakLog(Direction.Axis.Y);
        BlockState logMain = Biome44FeatureHelper.oakLog(mainWind.getAxis());
        BlockState logCross = Biome44FeatureHelper.oakLog(crossWind.getAxis());
        BlockState leaves = Biome44FeatureHelper.oakLeaves();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();

        // Anchor soil under trunk base
        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, ox, groundY, oz, andesite, coarseDirt, 3);

        // Windward root brace hugging solid soil on the upwind (-X or -Z) side
        int braceX = ox - wxStep;
        int braceZ = oz - wzStep;
        int braceGroundY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, braceX, groundY, braceZ, 1, 2);
        if (braceGroundY != Integer.MIN_VALUE && Math.abs(braceGroundY - groundY) <= 1) {
            Biome44FeatureHelper.fillFoundationDown(
                    level, center, cursor, braceX, braceGroundY, braceZ, andesite, coarseDirt, 2);
            Biome44FeatureHelper.safeSetSoft(level, center, cursor, braceX, braceGroundY + 1, braceZ, logY);
        }

        // Connected wind-bent trunk leaning 1-2 blocks downwind (+X / +Z)
        int lean1Dy = Math.max(4, height / 2);
        int lean2Dy = (height >= 8) ? (lean1Dy + 2) : (height + 4);
        boolean diagonalSecondShift = (height >= 8) && random.nextBoolean();

        int curX = ox;
        int curZ = oz;
        for (int dy = 1; dy <= height; dy++) {
            if (dy == lean1Dy) {
                Biome44FeatureHelper.safeSetBlock(level, center, cursor, curX, groundY + dy, curZ, logMain);
                curX += wxStep;
                curZ += wzStep;
            } else if (dy == lean2Dy) {
                if (diagonalSecondShift) {
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, curX, groundY + dy, curZ, logCross);
                    curX += cxStep;
                    curZ += czStep;
                } else {
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, curX, groundY + dy, curZ, logMain);
                    curX += wxStep;
                    curZ += wzStep;
                }
            }
            Biome44FeatureHelper.safeSetBlock(level, center, cursor, curX, groundY + dy, curZ, logY);
        }

        int crownX = curX;
        int crownY = groundY + height;
        int crownZ = curZ;

        // Downwind-streaming primary bough extending 2-3 blocks downwind
        int boughReach = 2 + (height >= 9 ? 1 : 0);
        int boughY = crownY - 1;
        for (int s = 1; s <= boughReach; s++) {
            Biome44FeatureHelper.safeSetSoft(
                    level, center, cursor, crownX + wxStep * s, boughY, crownZ + wzStep * s, logMain);
        }

        // Secondary leeward diagonal shoulder bough
        int sideBoughY = crownY - 2;
        if (sideBoughY >= groundY + 5) {
            Biome44FeatureHelper.safeSetSoft(
                    level, center, cursor, crownX + cxStep, sideBoughY, crownZ + czStep, logCross);
            Biome44FeatureHelper.safeSetSoft(
                    level, center, cursor, crownX + cxStep + wxStep, sideBoughY, crownZ + czStep + wzStep, logMain);
        }

        // Asymmetric wind-streamed dark-oak-silhouette canopy (sheared upwind, elongated downwind)
        int minCanopyY = groundY + 4;
        for (int dy = -2; dy <= 2; dy++) {
            int ly = crownY + dy;
            if (ly < minCanopyY) {
                continue;
            }
            for (int along = -1; along <= boughReach + 2; along++) {
                double alongRadius = (along < 0) ? 1.35D : (boughReach + 1.85D);
                for (int across = -2; across <= 3; across++) {
                    double acrossCenter = 0.35D;
                    double acDelta = across - acrossCenter;
                    double norm = (along * along) / (alongRadius * alongRadius)
                            + (acDelta * acDelta) / 5.4D
                            + (dy * dy) / 4.8D;
                    if (norm <= 1.0D) {
                        if (along >= boughReach + 1 && Math.abs(across) >= 2 && random.nextBoolean()) {
                            continue;
                        }
                        if (dy == -2 && (along < 0 || norm > 0.72D)) {
                            continue;
                        }
                        int lx = crownX + wxStep * along + cxStep * across;
                        int lz = crownZ + wzStep * along + czStep * across;
                        Biome44FeatureHelper.safeSetLeaf(level, center, cursor, lx, ly, lz, leaves);
                    }
                }
            }
        }

        // Trailing downwind leaf streamer tuft off the primary bough tip
        int tipX = crownX + wxStep * (boughReach + 2);
        int tipZ = crownZ + wzStep * (boughReach + 2);
        if (boughY >= minCanopyY) {
            Biome44FeatureHelper.safeSetLeaf(level, center, cursor, tipX, boughY, tipZ, leaves);
            if (random.nextBoolean()) {
                Biome44FeatureHelper.safeSetLeaf(level, center, cursor, tipX + cxStep, boughY, tipZ + czStep, leaves);
            }
        }

        // Rare 1-in-18 hanging Materia-Echo Fruit beneath an open Oak canopy leaf
        Biome44FeatureHelper.tryPlaceRareEchoFruit(level, center, cursor, crownX + wxStep, crownY, crownZ + wzStep, random);
        return true;
    }
}
