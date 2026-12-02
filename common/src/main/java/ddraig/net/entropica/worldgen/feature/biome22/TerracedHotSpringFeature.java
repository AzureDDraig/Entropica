package ddraig.net.entropica.worldgen.feature.biome22;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.HashSet;
import java.util.Set;

/**
 * Biome #22 Feature 1: {@code vaporous_alpine_terraced_hot_spring}
 * Multi-tier seamless {@code Geyser Sinter}, {@code Calcite}, and {@code Steaming Spring Stone}
 * turquoise geothermal pools cascading gently down meadow slopes with submerged {@code Steam Vents}.
 */
public class TerracedHotSpringFeature extends Feature<NoneFeatureConfiguration> {

    public TerracedHotSpringFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 12) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGroundY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (centerGroundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, cx, centerGroundY, cz, 8)) {
            return false;
        }

        // Determine natural downhill cascade vector across 4 cardinal/diagonal axes
        double angle = random.nextDouble() * (Math.PI * 2.0D);
        double dirX = Math.cos(angle);
        double dirZ = Math.sin(angle);

        int upX = (int) Math.round(cx - dirX * 2.4D);
        int upZ = (int) Math.round(cz - dirZ * 2.4D);
        int lowX = (int) Math.round(cx + dirX * 2.4D);
        int lowZ = (int) Math.round(cz + dirZ * 2.4D);

        int upGround = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, upX, centerGroundY + 2, upZ, 4, 6);
        int lowGround = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, lowX, centerGroundY, lowZ, 4, 6);
        if (upGround == Integer.MIN_VALUE || lowGround == Integer.MIN_VALUE) {
            return false;
        }
        if (Math.abs(upGround - lowGround) > 7) {
            return false;
        }
        if (lowGround > upGround) {
            dirX = -dirX;
            dirZ = -dirZ;
        }

        int baseWaterY = centerGroundY + 1;
        double[][] terraces = {
                {cx - dirX * 2.2D, cz - dirZ * 2.2D, baseWaterY + 2, 2.4D},
                {cx,               cz,               baseWaterY + 1, 2.6D},
                {cx + dirX * 2.2D, cz + dirZ * 2.2D, baseWaterY,     2.5D}
        };

        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState springStone = Biome22FeatureHelper.steamingSpringStone();
        BlockState steamVent = Biome22FeatureHelper.steamVent();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        Set<Long> waterPositions = new HashSet<>();

        // Pass 1: Build solid grounded Geyser Sinter & Calcite terrace rims from highest to lowest
        for (double[] tier : terraces) {
            double px = tier[0];
            double pz = tier[1];
            int waterY = (int) tier[2];
            double rad = tier[3];
            int minX = (int) Math.floor(px - rad - 1.5D);
            int maxX = (int) Math.ceil(px + rad + 1.5D);
            int minZ = (int) Math.floor(pz - rad - 1.5D);
            int maxZ = (int) Math.ceil(pz + rad + 1.5D);

            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    double wobble = 0.22D * Math.sin(x * 0.85D + z * 0.65D);
                    double dist = Math.hypot(x - px, z - pz) + wobble;
                    if (dist > rad + 1.05D) {
                        continue;
                    }
                    if (!Biome22FeatureHelper.canWrite(level, centerChunk, x, waterY + 2, z)) {
                        continue;
                    }

                    Biome22FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, waterY - 2, z, sinter, tuff, 10);

                    boolean isInterior = dist <= rad - 0.35D;
                    if (isInterior) {
                        boolean isVentCenter = (Math.abs(x - Math.round(px)) == 0 && Math.abs(z - Math.round(pz)) == 0);
                        Biome22FeatureHelper.safeSetBlock(
                                level, centerChunk, cursor, x, waterY - 1, z, isVentCenter ? steamVent : springStone);
                        long key = BlockPos.asLong(x, waterY, z);
                        waterPositions.add(key);
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, waterY, z, water);
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, waterY + 1, z, air);
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, waterY + 2, z, air);
                    } else {
                        for (int y = waterY - 1; y <= waterY; y++) {
                            long posKey = BlockPos.asLong(x, y, z);
                            if (waterPositions.contains(posKey)) {
                                continue;
                            }
                            double band = Math.sin(x * 0.5D - z * 0.45D + y * 0.3D);
                            BlockState rimBlk = (band > 0.55D) ? calcite : sinter;
                            Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, y, z, rimBlk);
                        }
                        if (!waterPositions.contains(BlockPos.asLong(x, waterY + 1, z))) {
                            cursor.set(x, waterY + 1, z);
                            if (Biome22FeatureHelper.isAirOrReplaceableAlpineCover(level.getBlockState(cursor))) {
                                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, waterY + 1, z, air);
                            }
                        }
                    }
                }
            }
        }

        // Pass 2: Guarantee 100% lateral water containment so zero water spills off slopes
        for (long packed : waterPositions) {
            int wx = BlockPos.getX(packed);
            int wy = BlockPos.getY(packed);
            int wz = BlockPos.getZ(packed);
            for (Direction horiz : Direction.Plane.HORIZONTAL) {
                int nx = wx + horiz.getStepX();
                int nz = wz + horiz.getStepZ();
                if (waterPositions.contains(BlockPos.asLong(nx, wy, nz))) {
                    continue;
                }
                if (!Biome22FeatureHelper.canWrite(level, centerChunk, nx, wy, nz)) {
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, sinter);
                    break;
                }
                cursor.set(nx, wy, nz);
                BlockState side = level.getBlockState(cursor);
                if (!side.is(Blocks.WATER) && !Biome22FeatureHelper.isSolidAlpineGround(side)) {
                    Biome22FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, nx, wy - 1, nz, sinter, tuff, 10);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, nx, wy, nz, sinter);
                }
            }
        }

        // Pass 3: Rim botanical accents (Alpine Mist-Bell, Mist-Veil Fern & Vapor-Weaver Lichen)
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();
        for (int i = 0; i < 8; i++) {
            int fx = cx + random.nextInt(9) - 4;
            int fz = cz + random.nextInt(9) - 4;
            int fy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, baseWaterY + 1, fz, 4, 4);
            if (fy == Integer.MIN_VALUE) {
                continue;
            }
            if (i < 3) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, fx, fy + 1, fz, mistBell);
            } else if (i < 6) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, fx, fy + 1, fz, fern);
            } else {
                Biome22FeatureHelper.tryClingVaporLichen(level, centerChunk, cursor, fx, fy + 1, fz, Direction.DOWN);
            }
        }

        return !waterPositions.isEmpty();
    }
}
