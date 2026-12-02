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

/**
 * Biome #22 Feature 2: {@code vaporous_alpine_erupting_geyser_mound}
 * Grounded {@code Geyser Sinter}, {@code Calcite}, {@code Tuff}, and {@code Smooth Basalt}
 * mineral cone with a {@code Steam Vent} core crowned with an unobstructed live {@code Geyser Spout}.
 */
public class EruptingGeyserMoundFeature extends Feature<NoneFeatureConfiguration> {

    public EruptingGeyserMoundFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 16) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, cx, groundY, cz, 8)) {
            return false;
        }

        int hN = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, groundY, cz - 3, 4, 6);
        int hS = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, groundY, cz + 3, 4, 6);
        int hE = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + 3, groundY, cz, 4, 6);
        int hW = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx - 3, groundY, cz, 4, 6);
        if (hN == Integer.MIN_VALUE || hS == Integer.MIN_VALUE || hE == Integer.MIN_VALUE || hW == Integer.MIN_VALUE) {
            return false;
        }
        int minRim = Math.min(Math.min(hN, hS), Math.min(hE, hW));
        int maxRim = Math.max(Math.max(hN, hS), Math.max(hE, hW));
        if (maxRim - minRim > 5) {
            return false;
        }

        int coneHeight = 3 + random.nextInt(2); // 3..4 blocks tall cone + spout on top
        double outerRadius = 3.5D + random.nextDouble() * 0.4D;

        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState smoothBasalt = Blocks.SMOOTH_BASALT.defaultBlockState();
        BlockState springStone = Biome22FeatureHelper.steamingSpringStone();
        BlockState steamVent = Biome22FeatureHelper.steamVent();
        BlockState spout = Biome22FeatureHelper.geyserSpout(false);
        BlockState air = Blocks.AIR.defaultBlockState();

        // Build natural mineral sinter & volcanic tuff/basalt cone with downward slope foundation
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double rad = Math.hypot(dx, dz) + 0.18D * Math.sin(dx * 0.9D - dz * 0.8D);
                if (rad > outerRadius) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;
                Biome22FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, groundY, wz, tuff, smoothBasalt, 8);

                double t = 1.0D - (rad / outerRadius);
                int colTop = Math.max(1, (int) Math.round(coneHeight * t + 0.45D));
                if (dx == 0 && dz == 0) {
                    colTop = coneHeight;
                }

                for (int dy = 1; dy <= colTop; dy++) {
                    BlockState block;
                    if (dy == 1 && rad >= outerRadius * 0.68D) {
                        double rimBand = Math.sin(wx * 0.6D + wz * 0.5D);
                        block = (rimBand >= 0.0D) ? tuff : smoothBasalt;
                    } else if (dy == 1 && rad <= 1.5D) {
                        block = springStone;
                    } else {
                        double mineralBand = Math.cos(wx * 0.7D - wz * 0.6D + dy * 0.5D);
                        block = (mineralBand > 0.52D) ? calcite : sinter;
                    }
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + dy, wz, block);
                }
            }
        }

        // Core geothermal conduit: Steam Vent -> Geyser Sinter throat -> Unobstructed Geyser Spout
        int spoutY = groundY + coneHeight + 1;
        if (coneHeight >= 2) {
            Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + coneHeight - 1, cz, steamVent);
        }
        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + coneHeight, cz, sinter);
        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, spoutY, cz, spout);

        BlockPos spoutPos = new BlockPos(cx, spoutY, cz);
        if (Biome22FeatureHelper.canWrite(level, centerChunk, cx, spoutY, cz)) {
            level.scheduleTick(spoutPos, spout.getBlock(), 20 + random.nextInt(80));
        }

        // Guarantee unobstructed vertical spray shaft above the Geyser Spout
        for (int clearY = spoutY + 1; clearY <= spoutY + 9; clearY++) {
            if (!Biome22FeatureHelper.canWrite(level, centerChunk, cx, clearY, cz)) {
                break;
            }
            cursor.set(cx, clearY, cz);
            if (Biome22FeatureHelper.isAirOrReplaceableAlpineCover(level.getBlockState(cursor))) {
                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, clearY, cz, air);
            }
        }

        // Cling Vapor-Weaver Lichen to warm sinter flanks + meadow perimeter Mist-Bells & Ferns
        for (Direction horiz : Direction.Plane.HORIZONTAL) {
            int lx = cx + horiz.getStepX();
            int lz = cz + horiz.getStepZ();
            int topSolid = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, lx, spoutY, lz, 2, 5);
            if (topSolid != Integer.MIN_VALUE && (lx != cx || lz != cz)) {
                Biome22FeatureHelper.tryClingVaporLichen(level, centerChunk, cursor, lx, topSolid + 1, lz, Direction.DOWN);
            }
        }

        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();
        for (int i = 0; i < 5; i++) {
            int fx = cx + random.nextInt(9) - 4;
            int fz = cz + random.nextInt(9) - 4;
            if (Math.abs(fx - cx) <= 1 && Math.abs(fz - cz) <= 1) {
                continue;
            }
            int fy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, groundY + 2, fz, 3, 4);
            if (fy != Integer.MIN_VALUE) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i % 2 == 0) ? mistBell : fern);
            }
        }

        return true;
    }
}
