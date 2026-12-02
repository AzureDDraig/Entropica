package ddraig.net.entropica.worldgen.feature.biome28;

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
 * Biome #28 Natural Feature #6: Natural Fulgurite Storm Arch ({@code storm_swept_ridges_storm_arch}).
 * Wind-hollowed natural {@code Tuff}, {@code Andesite}, {@code Wind-Sheared Fulgurite}, and
 * {@code Packed Ice} ridge arch ({@code span 7-10}, {@code height 5-7}) firmly rooted {@code 5}
 * blocks deep into solid terrain at both bases.
 */
public class NaturalFulguriteStormArchFeature extends Feature<NoneFeatureConfiguration> {

    public NaturalFulguriteStormArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos rawOrigin = context.origin();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        if (rawOrigin.getY() < 108 || rawOrigin.getY() >= level.getMaxY() - 16) {
            return false;
        }

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);

        Direction spanDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction thickDir = spanDir.getClockWise();
        int totalSpan = 7 + random.nextInt(4); // 7..10 block total span
        int archHeight = 5 + random.nextInt(3); // 5..7 blocks crown height

        int negReach = totalSpan / 2;
        int posReach = (totalSpan - 1) - negReach;

        int ax1 = cx - spanDir.getStepX() * negReach;
        int az1 = cz - spanDir.getStepZ() * negReach;
        int ax2 = cx + spanDir.getStepX() * posReach;
        int az2 = cz + spanDir.getStepZ() * posReach;

        int gy1 = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ax1, rawOrigin.getY(), az1, 6, 8);
        int gy2 = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, ax2, rawOrigin.getY(), az2, 6, 8);
        if (gy1 == Integer.MIN_VALUE || gy2 == Integer.MIN_VALUE || Math.abs(gy1 - gy2) > 5) {
            return false;
        }
        if (gy1 < 108 || gy2 < 108) {
            return false;
        }

        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState shearedFulgurite = StormRidgeFloraMosaicFeature.windShearedFulgurite();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();

        // Root both abutment piers firmly 5 blocks deep into solid ridge terrain
        int[] pierXs = new int[]{ax1, ax2};
        int[] pierZs = new int[]{az1, az2};
        int[] pierYs = new int[]{gy1, gy2};
        for (int p = 0; p < 2; p++) {
            int px = pierXs[p];
            int pz = pierZs[p];
            int baseGy = pierYs[p];
            for (int ds = -1; ds <= 1; ds++) {
                for (int dt = -1; dt <= 1; dt++) {
                    int fx = px + spanDir.getStepX() * ds + thickDir.getStepX() * dt;
                    int fz = pz + spanDir.getStepZ() * ds + thickDir.getStepZ() * dt;
                    for (int depth = 0; depth <= 5; depth++) {
                        BlockState rootRock = (depth <= 1 && random.nextFloat() < 0.35F)
                                ? shearedFulgurite
                                : (depth % 2 == 0 ? tuff : andesite);
                        StormRidgeFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, fx, baseGy - depth, fz, rootRock);
                    }
                    StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, fx, baseGy - 5, fz, andesite, tuff, 5);
                }
            }
        }

        // Sweep wind-hollowed parabolic storm arch rib across the 7..10 span
        int steps = totalSpan * 4;
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / (double) steps;
            double u = t * 2.0D - 1.0D;
            double baseLineY = Mth.lerp(t, gy1, gy2);
            double archCurveY = baseLineY + (1.0D - u * u) * archHeight;

            int wxCenter = Mth.floor(Mth.lerp(t, ax1, ax2));
            int wzCenter = Mth.floor(Mth.lerp(t, az1, az2));
            int wyCenter = Mth.floor(archCurveY);

            int halfThick = (Math.abs(u) > 0.62D) ? 1 : 0;
            int vertThick = (Math.abs(u) > 0.68D) ? 2 : 1;

            // Keep wind-scoured window open under the central arch span
            if (Math.abs(u) <= 0.48D) {
                int minClearY = Mth.floor(baseLineY) + 1;
                for (int clearY = minClearY; clearY < wyCenter; clearY++) {
                    cursor.set(wxCenter, clearY, wzCenter);
                    if (StormRidgeFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                        StormRidgeFloraMosaicFeature.safeSetBlock(
                                level, centerChunk, cursor, wxCenter, clearY, wzCenter, Blocks.AIR.defaultBlockState());
                    }
                }
            }

            for (int dt = -halfThick; dt <= halfThick; dt++) {
                int wx = wxCenter + thickDir.getStepX() * dt;
                int wz = wzCenter + thickDir.getStepZ() * dt;
                for (int dy = 0; dy <= vertThick; dy++) {
                    int wy = wyCenter + dy;
                    int roll = Math.floorMod(wx * 17 + wy * 31 + wz * 13, 10);
                    BlockState mat;
                    if (dy == 0 && Math.abs(u) <= 0.55D) {
                        mat = (roll < 6) ? shearedFulgurite : tuff;
                    } else if (dy == vertThick && roll >= 7) {
                        mat = packedIce;
                    } else if (roll < 3) {
                        mat = shearedFulgurite;
                    } else if (roll < 7) {
                        mat = tuff;
                    } else {
                        mat = andesite;
                    }
                    StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, mat);
                }
            }
        }

        return true;
    }
}
