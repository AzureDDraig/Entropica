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
 * Biome #22 Feature 6: {@code vaporous_alpine_steaming_tarn_basin}
 * Wide warm turquoise meadow tarn rimmed with {@code Geyser Sinter}, {@code Coarse Gravel},
 * {@code Mist-Veil Marshmallow}, {@code Mist-Veil Fern}, and {@code Alpine Mist-Bell}.
 */
public class SteamingTarnBasinFeature extends Feature<NoneFeatureConfiguration> {

    public SteamingTarnBasinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= 122 || rawOrigin.getY() >= level.getMaxY() - 10) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, cx, centerY, cz, 8)) {
            return false;
        }

        // Require a gentle meadow pocket so the tarn basin sits flush in natural terrain
        int hN = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, centerY, cz - 4, 3, 4);
        int hS = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, centerY, cz + 4, 3, 4);
        int hE = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + 4, centerY, cz, 3, 4);
        int hW = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx - 4, centerY, cz, 3, 4);
        if (hN == Integer.MIN_VALUE || hS == Integer.MIN_VALUE || hE == Integer.MIN_VALUE || hW == Integer.MIN_VALUE) {
            return false;
        }
        int minRim = Math.min(centerY, Math.min(Math.min(hN, hS), Math.min(hE, hW)));
        int maxRim = Math.max(centerY, Math.max(Math.max(hN, hS), Math.max(hE, hW)));
        if (maxRim - minRim > 3) {
            return false;
        }

        int waterY = minRim;
        double poolRadius = 3.1D + random.nextDouble() * 0.5D;
        double rimRadius = poolRadius + 1.35D;

        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState springStone = Biome22FeatureHelper.steamingSpringStone();
        BlockState steamVent = Biome22FeatureHelper.steamVent();
        BlockState coarseGravel = Biome22FeatureHelper.coarseGravel();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        Set<Long> waterCells = new HashSet<>();

        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double dist = Math.hypot(dx * 0.96D, dz * 1.04D)
                        + 0.25D * Math.sin(dx * 0.8D - dz * 0.7D);
                if (dist > rimRadius + 0.8D) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;
                if (!Biome22FeatureHelper.canWrite(level, centerChunk, wx, waterY + 2, wz)) {
                    continue;
                }

                Biome22FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, waterY - 2, wz, tuff, sinter, 8);

                if (dist <= poolRadius) {
                    boolean isVent = (dx == 0 && dz == 0) || (dx == -1 && dz == 1);
                    double bedWave = Math.sin(wx * 0.7D + wz * 0.6D);
                    BlockState bed = isVent ? steamVent : ((bedWave > 0.42D) ? coarseGravel : springStone);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - 1, wz, bed);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY, wz, water);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 1, wz, air);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 2, wz, air);
                    waterCells.add(BlockPos.asLong(wx, waterY, wz));
                } else if (dist <= rimRadius) {
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - 1, wz, springStone);
                    double rimWave = Math.sin(wx * 0.85D + wz * 0.7D);
                    BlockState shore = (rimWave > 0.50D) ? coarseGravel : ((rimWave < -0.48D) ? calcite : sinter);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY, wz, shore);
                    cursor.set(wx, waterY + 1, wz);
                    if (Biome22FeatureHelper.isSolidAlpineGround(level.getBlockState(cursor))) {
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 1, wz, air);
                    }
                } else {
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - 1, wz, tuff);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY, wz, moss);
                }
            }
        }

        // Guarantee full lateral containment around all tarn water cells
        for (long packed : waterCells) {
            int wx = BlockPos.getX(packed);
            int wy = BlockPos.getY(packed);
            int wz = BlockPos.getZ(packed);
            for (Direction h : Direction.Plane.HORIZONTAL) {
                int nx = wx + h.getStepX();
                int nz = wz + h.getStepZ();
                if (waterCells.contains(BlockPos.asLong(nx, wy, nz))) {
                    continue;
                }
                if (!Biome22FeatureHelper.canWrite(level, centerChunk, nx, wy, nz)) {
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, sinter);
                    break;
                }
                cursor.set(nx, wy, nz);
                if (!Biome22FeatureHelper.isSolidAlpineGround(level.getBlockState(cursor))) {
                    Biome22FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, nx, wy - 1, nz, sinter, tuff, 8);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, nx, wy, nz, sinter);
                }
            }
        }

        // Rim flora: Mist-Veil Marshmallow, Mist-Veil Fern, Alpine Mist-Bell & Vapor-Weaver Lichen
        BlockState marshmallow = Biome22FeatureHelper.mistVeilMarshmallow();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();

        for (int i = 0; i < 12; i++) {
            double ang = (i / 12.0D) * (Math.PI * 2.0D) + random.nextDouble() * 0.3D;
            double r = poolRadius + 0.55D + random.nextDouble() * 1.1D;
            int fx = (int) Math.round(cx + Math.cos(ang) * r);
            int fz = (int) Math.round(cz + Math.sin(ang) * r);
            int fy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, waterY + 1, fz, 2, 2);
            if (fy == Integer.MIN_VALUE) {
                continue;
            }
            if (i % 3 == 0) {
                // Ensure moss or soil under Mist-Veil Marshmallow if shore was pure mineral
                cursor.set(fx, fy, fz);
                if (!marshmallow.canSurvive(level, new BlockPos(fx, fy + 1, fz))) {
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, fx, fy, fz, moss);
                }
                Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, fx, fy + 1, fz, marshmallow);
            } else if (i % 3 == 1) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, fx, fy + 1, fz, fern);
            } else {
                Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, fx, fy + 1, fz, mistBell);
            }
        }

        return !waterCells.isEmpty();
    }
}
