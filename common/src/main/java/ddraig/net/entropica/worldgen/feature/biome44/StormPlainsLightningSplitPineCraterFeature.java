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
 * Biome #44 Feature #3: Lightning-Split Pine Crater ({@code storm_swept_plains_lightning_crater}).
 * Carves a shallow lightning-struck prairie crater of {@code fulgurite_gravel_glass},
 * {@code charged_fulgurite}, {@code fulgurite_block}, and supported {@link Blocks#GRAVEL},
 * optionally beside a lightning-split {@code fulgurite_pine_log} snag on strict natural soil.
 */
public class StormPlainsLightningSplitPineCraterFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsLightningSplitPineCraterFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int radius = 2 + random.nextInt(2); // 2..3
        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - (radius + 4), oz - (radius + 4))
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + (radius + 4), oz + (radius + 4))) {
            return false;
        }

        int surfaceY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (surfaceY == Integer.MIN_VALUE || surfaceY <= level.getMinY() + 5 || surfaceY >= level.getMaxY() - 10) {
            return false;
        }

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int checkY = Biome44FeatureHelper.findPrairieGroundYNear(
                    level, center, cursor, ox + dir.getStepX() * radius, surfaceY, oz + dir.getStepZ() * radius, 2, 3);
            if (checkY == Integer.MIN_VALUE || Math.abs(checkY - surfaceY) > 2) {
                return false;
            }
            surfaceY = Math.min(surfaceY, checkY);
        }

        BlockState charged = Biome44FeatureHelper.chargedFulgurite();
        BlockState gravelGlass = Biome44FeatureHelper.fulguriteGravelGlass();
        BlockState fulguriteSolid = Biome44FeatureHelper.fulguriteBlock();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        int floorY = surfaceY - 1;
        int bowlSq = (radius == 2) ? 2 : 5;
        int rimSq = radius * radius + 1;

        boolean placedGravelGlass = false;
        boolean placedGravel = false;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > rimSq) {
                    continue;
                }
                int wx = ox + dx;
                int wz = oz + dz;

                if (dx == 0 && dz == 0) {
                    // Central skybolt strike core of Charged Fulgurite
                    Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, floorY, wz, andesite, charged, 3);
                    for (int clearDy = 0; clearDy <= 2; clearDy++) {
                        Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, surfaceY + clearDy, wz, air);
                    }
                } else if (distSq <= bowlSq) {
                    if (!placedGravelGlass) {
                        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, floorY, wz, andesite, gravelGlass, 3);
                        placedGravelGlass = true;
                    } else if (!placedGravel) {
                        Biome44FeatureHelper.placeSupportedGravel(level, center, cursor, wx, floorY, wz);
                        placedGravel = true;
                    } else {
                        int roll = random.nextInt(5);
                        if (roll < 2) {
                            Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, floorY, wz, andesite, gravelGlass, 3);
                        } else if (roll < 4) {
                            Biome44FeatureHelper.placeSupportedGravel(level, center, cursor, wx, floorY, wz);
                        } else {
                            Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, floorY, wz, andesite, fulguriteSolid, 3);
                        }
                    }
                    for (int clearDy = 0; clearDy <= 2; clearDy++) {
                        Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, surfaceY + clearDy, wz, air);
                    }
                } else {
                    // Shallow scorched crater rim at surfaceY
                    boolean radialRay = (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz));
                    int roll = random.nextInt(4);
                    if (radialRay && roll < 2) {
                        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, surfaceY, wz, andesite, gravelGlass, 3);
                    } else if (roll == 2) {
                        Biome44FeatureHelper.placeSupportedGravel(level, center, cursor, wx, surfaceY, wz);
                    } else {
                        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, surfaceY, wz, andesite, coarseDirt, 3);
                    }
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, surfaceY + 1, wz, air);
                }
            }
        }

        // Optional split Fulgurite Pine snag beside the crater rim (strict natural soil + anti-stacking check!)
        if (random.nextInt(3) != 0) {
            Direction snagDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int sx = ox + snagDir.getStepX() * (radius + 1);
            int sz = oz + snagDir.getStepZ() * (radius + 1);
            tryPlaceSplitFulguritePineSnag(level, center, cursor, random, sx, surfaceY, sz, snagDir);
        }

        return true;
    }

    private static void tryPlaceSplitFulguritePineSnag(
            WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
            RandomSource random, int sx, int refY, int sz, Direction awayFromCrater
    ) {
        int snagGroundY = Biome44FeatureHelper.findStrictTreeGroundY(level, center, cursor, sx, refY, sz);
        if (snagGroundY == Integer.MIN_VALUE || Math.abs(snagGroundY - refY) > 2) {
            return;
        }
        BlockPos snagGroundPos = new BlockPos(sx, snagGroundY, sz);
        BlockState snagGround = level.getBlockState(snagGroundPos);
        if (!PonderosaSpireAmberPineFeature.isNaturalSoilOnly(snagGround)
                || Biome44FeatureHelper.hasOverheadCanopyOrTrunkConflict(level, snagGroundPos.above(), center, cursor)) {
            return;
        }

        int snagH = 5 + random.nextInt(3); // 5..7 blocks tall
        if (snagGroundY + snagH + 3 >= level.getMaxY() - 2) {
            return;
        }
        for (int dy = 1; dy <= snagH; dy++) {
            cursor.set(sx, snagGroundY + dy, sz);
            if (!Biome44FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return;
            }
        }

        BlockState pineY = Biome44FeatureHelper.fulguritePineLog(Direction.Axis.Y);
        BlockState pineOut = Biome44FeatureHelper.fulguritePineLog(awayFromCrater.getAxis());
        BlockState pineLeaves = Biome44FeatureHelper.fulguritePineLeaves();
        BlockState windSheared = Biome44FeatureHelper.windShearedFulgurite();

        int splitDy = 2 + random.nextInt(2);
        for (int dy = 1; dy <= splitDy; dy++) {
            Biome44FeatureHelper.safeSetBlock(level, center, cursor, sx, snagGroundY + dy, sz, pineY);
        }

        // Surviving outer pine fork with tattered conifer tuft
        int fx = sx + awayFromCrater.getStepX();
        int fz = sz + awayFromCrater.getStepZ();
        Biome44FeatureHelper.safeSetSoft(level, center, cursor, fx, snagGroundY + splitDy, fz, pineOut);
        for (int dy = splitDy + 1; dy <= snagH; dy++) {
            Biome44FeatureHelper.safeSetSoft(level, center, cursor, fx, snagGroundY + dy, fz, pineY);
        }

        int apexY = snagGroundY + snagH;
        Biome44FeatureHelper.safeSetLeaf(level, center, cursor, fx, apexY + 1, fz, pineLeaves);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            Biome44FeatureHelper.safeSetLeaf(
                    level, center, cursor, fx + d.getStepX(), apexY, fz + d.getStepZ(), pineLeaves);
            if (d != awayFromCrater.getOpposite() && random.nextBoolean()) {
                Biome44FeatureHelper.safeSetLeaf(
                        level, center, cursor, fx + d.getStepX(), apexY - 1, fz + d.getStepZ(), pineLeaves);
            }
        }

        // Shorter lightning-blasted inner stub fused with Wind-Sheared Fulgurite at its shattered tip
        Direction sideFork = awayFromCrater.getClockWise();
        int bx = sx + sideFork.getStepX();
        int bz = sz + sideFork.getStepZ();
        Biome44FeatureHelper.safeSetSoft(
                level, center, cursor, bx, snagGroundY + splitDy, bz,
                Biome44FeatureHelper.fulguritePineLog(sideFork.getAxis()));
        Biome44FeatureHelper.safeSetSoft(level, center, cursor, bx, snagGroundY + splitDy + 1, bz, pineY);
        Biome44FeatureHelper.safeSetSoft(level, center, cursor, bx, snagGroundY + splitDy + 2, bz, windSheared);
    }
}
