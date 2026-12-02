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
 * Biome #22 Feature 5: {@code vaporous_alpine_sinter_travertine_arch}
 * Grounded natural {@code Geyser Sinter}, {@code Calcite}, and {@code Tuff} mineral bridge
 * spanning a warm steaming spring rill with moss and {@code Alpine Mist-Bells} on its crest.
 */
public class SinterTravertineArchFeature extends Feature<NoneFeatureConfiguration> {

    public SinterTravertineArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 14) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, cx, centerY, cz, 8)) {
            return false;
        }

        boolean spanAlongX = random.nextBoolean();
        int pierOffset = 3;
        int p1x = spanAlongX ? (cx - pierOffset) : cx;
        int p1z = spanAlongX ? cz : (cz - pierOffset);
        int p2x = spanAlongX ? (cx + pierOffset) : cx;
        int p2z = spanAlongX ? cz : (cz + pierOffset);

        int y1 = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, p1x, centerY, p1z, 4, 5);
        int y2 = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, p2x, centerY, p2z, 4, 5);
        if (y1 == Integer.MIN_VALUE || y2 == Integer.MIN_VALUE || Math.abs(y1 - y2) > 4) {
            return false;
        }

        int baseY = Math.min(centerY, Math.min(y1, y2));

        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState springStone = Biome22FeatureHelper.steamingSpringStone();
        BlockState steamVent = Biome22FeatureHelper.steamVent();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Steaming turquoise spring rill flowing beneath the arch orthogonal to the span
        Set<Long> rillWater = new HashSet<>();
        for (int s = -2; s <= 2; s++) {
            for (int r = -3; r <= 3; r++) {
                int wx = spanAlongX ? (cx + s) : (cx + r);
                int wz = spanAlongX ? (cz + r) : (cz + s);
                if (!Biome22FeatureHelper.canWrite(level, centerChunk, wx, baseY + 2, wz)) {
                    continue;
                }
                Biome22FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, baseY - 1, wz, sinter, tuff, 8);
                if (Math.abs(s) <= 1 && Math.abs(r) <= 2) {
                    boolean isVent = (s == 0 && r == 0);
                    Biome22FeatureHelper.safeSetBlock(
                            level, centerChunk, cursor, wx, baseY - 1, wz, isVent ? steamVent : springStone);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, baseY, wz, water);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, baseY + 1, wz, air);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, baseY + 2, wz, air);
                    rillWater.add(BlockPos.asLong(wx, baseY, wz));
                } else {
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, baseY, wz, sinter);
                }
            }
        }

        // Seal rill water laterally
        for (long packed : rillWater) {
            int wx = BlockPos.getX(packed);
            int wy = BlockPos.getY(packed);
            int wz = BlockPos.getZ(packed);
            for (Direction h : Direction.Plane.HORIZONTAL) {
                int nx = wx + h.getStepX();
                int nz = wz + h.getStepZ();
                if (rillWater.contains(BlockPos.asLong(nx, wy, nz))) {
                    continue;
                }
                cursor.set(nx, wy, nz);
                if (!Biome22FeatureHelper.isSolidAlpineGround(level.getBlockState(cursor))) {
                    Biome22FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, nx, wy - 1, nz, sinter, tuff, 8);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, nx, wy, nz, sinter);
                }
            }
        }

        // 2. Grounded twin piers & continuous 6-connected travertine arch span (s = -4..+4, w = -1..+1)
        for (int s = -4; s <= 4; s++) {
            int absS = Math.abs(s);
            for (int w = -1; w <= 1; w++) {
                int wx = spanAlongX ? (cx + s) : (cx + w);
                int wz = spanAlongX ? (cz + w) : (cz + s);

                if (absS >= 3) {
                    Biome22FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, baseY, wz, tuff, sinter, 10);
                    int pierTop = (absS == 3) ? 5 : 3;
                    for (int dy = 1; dy <= pierTop; dy++) {
                        BlockState blk;
                        if (dy == 1) {
                            blk = tuff;
                        } else {
                            double band = Math.sin(wx * 0.7D + dy * 0.5D - wz * 0.6D);
                            blk = (band > 0.35D) ? calcite : sinter;
                        }
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, baseY + dy, wz, blk);
                    }
                } else {
                    int spanLo = (absS <= 1) ? 5 : 4;
                    int spanHi = (absS <= 1) ? 6 : 5;
                    if (w == 0 || absS == 2) {
                        for (int dy = spanLo; dy <= spanHi; dy++) {
                            double band = Math.cos(wx * 0.65D - dy * 0.5D + wz * 0.65D);
                            BlockState blk = (band > 0.30D) ? calcite : sinter;
                            Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, baseY + dy, wz, blk);
                        }
                    }
                }
            }
        }

        // 3. Crest flora & warm Vapor-Weaver Lichen
        Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, cx, baseY + 7, cz, mossCarpet);
        int crestSideX = spanAlongX ? (cx + 1) : cx;
        int crestSideZ = spanAlongX ? cz : (cz + 1);
        Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, crestSideX, baseY + 7, crestSideZ, mistBell);
        int crestOtherX = spanAlongX ? (cx - 1) : cx;
        int crestOtherZ = spanAlongX ? cz : (cz - 1);
        Biome22FeatureHelper.tryClingVaporLichen(level, centerChunk, cursor, crestOtherX, baseY + 7, crestOtherZ, Direction.DOWN);
        Biome22FeatureHelper.tryClingVaporLichen(level, centerChunk, cursor, cx, baseY + 4, cz, Direction.UP);

        for (int i = 0; i < 3; i++) {
            int fx = cx + random.nextInt(7) - 3;
            int fz = cz + random.nextInt(7) - 3;
            int fy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, baseY + 1, fz, 3, 3);
            if (fy != Integer.MIN_VALUE) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, fx, fy + 1, fz, fern);
            }
        }

        return true;
    }
}
