package ddraig.net.entropica.worldgen.feature.biome30;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #30 Natural Feature #2: Natural Alpine Mirage Arch ({@code mirage_peaks_alpine_mirage_arch}).
 * Wind-carved natural mountain arch ({@code 9-13} blocks span, {@code 5-7} blocks high) of
 * {@code Diorite}, {@code Calcite}, {@code Stone}, and {@code mirage_strata_stone} smoothed with
 * {@code mirage_strata_slab}, whose solid {@code 3}-wide opaque arch span casts genuine
 * sky-blocking glare-free shade across a rocky mountain pass.
 */
public class NaturalAlpineMirageArchFeature extends Feature<NoneFeatureConfiguration> {

    public NaturalAlpineMirageArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos rawOrigin = context.origin();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);

        int totalSpan = 9 + random.nextInt(5);  // 9..13 blocks total arch span
        int archHeight = 5 + random.nextInt(3); // 5..7 blocks crown height above abutments
        int negReach = totalSpan / 2;
        int posReach = (totalSpan - 1) - negReach;

        Direction spanDir = null;
        int gy1 = Integer.MIN_VALUE;
        int gy2 = Integer.MIN_VALUE;
        int midGy = Integer.MIN_VALUE;

        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int tx1 = cx - candidate.getStepX() * negReach;
            int tz1 = cz - candidate.getStepZ() * negReach;
            int tx2 = cx + candidate.getStepX() * posReach;
            int tz2 = cz + candidate.getStepZ() * posReach;

            if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, tx1 - 2, tz1 - 2)
                    || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, tx2 + 2, tz2 + 2)) {
                continue;
            }

            int cGy1 = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor, tx1, rawOrigin.getY(), tz1, 6, 8);
            int cGy2 = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor, tx2, rawOrigin.getY(), tz2, 6, 8);
            int cMid = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 6, 8);

            if (cGy1 != Integer.MIN_VALUE
                    && cGy2 != Integer.MIN_VALUE
                    && cMid != Integer.MIN_VALUE
                    && Math.abs(cGy1 - cGy2) <= 5
                    && cMid <= Math.max(cGy1, cGy2) + 1) {
                spanDir = candidate;
                gy1 = cGy1;
                gy2 = cGy2;
                midGy = cMid;
                break;
            }
        }

        if (spanDir == null || Math.max(gy1, gy2) + archHeight + 4 >= level.getMaxY() - 1) {
            return false;
        }

        Direction thickDir = spanDir.getClockWise();
        int ax1 = cx - spanDir.getStepX() * negReach;
        int az1 = cz - spanDir.getStepZ() * negReach;
        int ax2 = cx + spanDir.getStepX() * posReach;
        int az2 = cz + spanDir.getStepZ() * posReach;

        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState strataStone = MirageBlossomTaigaCushionFeature.mirageStrataStone();
        BlockState strataSlabBot = MirageBlossomTaigaCushionFeature.mirageStrataSlab(SlabType.BOTTOM);
        BlockState strataSlabTop = MirageBlossomTaigaCushionFeature.mirageStrataSlab(SlabType.TOP);
        BlockState coarseGravel = MirageBlossomTaigaCushionFeature.coarseGravel();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Anchor both abutment piers 6 blocks deep into the mountain pass walls
        int[] pierXs = new int[]{ax1, ax2};
        int[] pierZs = new int[]{az1, az2};
        int[] pierYs = new int[]{gy1, gy2};
        for (int p = 0; p < 2; p++) {
            for (int ds = -1; ds <= 1; ds++) {
                for (int dt = -1; dt <= 1; dt++) {
                    int fx = pierXs[p] + spanDir.getStepX() * ds + thickDir.getStepX() * dt;
                    int fz = pierZs[p] + spanDir.getStepZ() * ds + thickDir.getStepZ() * dt;
                    int baseGy = pierYs[p];
                    for (int depth = 0; depth <= 4; depth++) {
                        BlockState rootRock = pickStrataArchRock(fx, baseGy - depth, fz, diorite, calcite, stone, strataStone);
                        MirageBlossomTaigaCushionFeature.safeSetBlock(
                                level, centerChunk, cursor, fx, baseGy - depth, fz, rootRock);
                    }
                    MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, fx, baseGy - 4, fz, stone, diorite, 5);
                }
            }
        }

        // 2. Grade a walkable shaded rocky mountain pass beneath the central span
        int passFloorBase = Math.min(midGy, Math.min(gy1, gy2));
        for (int s = -(negReach - 2); s <= (posReach - 2); s++) {
            for (int dt = -1; dt <= 1; dt++) {
                int px = cx + spanDir.getStepX() * s + thickDir.getStepX() * dt;
                int pz = cz + spanDir.getStepZ() * s + thickDir.getStepZ() * dt;
                int pgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                        level, centerChunk, cursor, px, passFloorBase, pz, 3, 4);
                int targetFloorY = (pgy == Integer.MIN_VALUE)
                        ? passFloorBase
                        : Mth.clamp(pgy, passFloorBase - 1, passFloorBase + 1);
                BlockState passCap = random.nextFloat() < 0.35F
                        ? coarseGravel
                        : (random.nextBoolean() ? diorite : stone);
                MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, px, targetFloorY, pz, stone, passCap, 5);
            }
        }

        // 3. Sweep solid 3-wide sky-blocking parabolic arch span + Mirage Strata Slab curve smoothing
        int steps = totalSpan * 4;
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / (double) steps;
            double u = t * 2.0D - 1.0D; // -1..+1
            double baselineY = Mth.lerp(t, gy1, gy2);
            double archCurveY = baselineY + (1.0D - u * u) * archHeight;

            int wxCenter = Mth.floor(Mth.lerp(t, ax1, ax2));
            int wzCenter = Mth.floor(Mth.lerp(t, az1, az2));
            int soffitY = Mth.floor(archCurveY);
            double fracY = archCurveY - soffitY;

            // Keep 3-wide glare-free shaded pass open underneath the central arch window
            if (Math.abs(u) <= 0.56D) {
                for (int dt = -1; dt <= 1; dt++) {
                    int cxPass = wxCenter + thickDir.getStepX() * dt;
                    int czPass = wzCenter + thickDir.getStepZ() * dt;
                    int floorHere = MirageBlossomTaigaCushionFeature.findGroundYNear(
                            level, centerChunk, cursor, cxPass, passFloorBase, czPass, 2, 3);
                    int startClearY = (floorHere == Integer.MIN_VALUE ? passFloorBase : floorHere) + 1;
                    for (int clearY = startClearY; clearY < soffitY; clearY++) {
                        cursor.set(cxPass, clearY, czPass);
                        BlockState cur = level.getBlockState(cursor);
                        if (MirageBlossomTaigaCushionFeature.isNaturalMiragePeakGround(cur)
                                || MirageBlossomTaigaCushionFeature.isReplaceableAirOrCover(cur)) {
                            MirageBlossomTaigaCushionFeature.safeSetBlock(
                                    level, centerChunk, cursor, cxPass, clearY, czPass, air);
                        }
                    }
                }
            }

            int halfWidth = 1; // Continuous 3-block-wide solid arch span for true overhead shade
            int solidThickness = (Math.abs(u) > 0.66D) ? 2 : 1;

            for (int dt = -halfWidth; dt <= halfWidth; dt++) {
                // Slight natural wind-tapering on the outer upper corners near crown
                int wx = wxCenter + thickDir.getStepX() * dt;
                int wz = wzCenter + thickDir.getStepZ() * dt;

                // Connect lower haunches solidly down into the abutment piers
                if (Math.abs(u) > 0.72D) {
                    int pierBase = Mth.floor(baselineY);
                    for (int yFill = pierBase; yFill < soffitY; yFill++) {
                        BlockState haunchRock = pickStrataArchRock(wx, yFill, wz, diorite, calcite, stone, strataStone);
                        MirageBlossomTaigaCushionFeature.safeSetBlock(
                                level, centerChunk, cursor, wx, yFill, wz, haunchRock);
                    }
                }

                // Solid opaque arch body (guarantees 100% sky-blocking shade below)
                for (int dy = 0; dy <= solidThickness; dy++) {
                    if (Math.abs(dt) == 1 && dy == solidThickness && Math.abs(u) < 0.38D) {
                        // Step outer upper crown edge with Mirage Strata Slab while keeping lower full block opaque!
                        MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                                level, centerChunk, cursor, wx, soffitY + dy, wz, strataSlabBot);
                        continue;
                    }
                    int wy = soffitY + dy;
                    BlockState archRock = pickStrataArchRock(wx, wy, wz, diorite, calcite, stone, strataStone);
                    MirageBlossomTaigaCushionFeature.safeSetBlock(
                            level, centerChunk, cursor, wx, wy, wz, archRock);
                }

                // Extrados top smoothing with Mirage Strata Slab or high-crag snow (strictly Y >= 162)
                int topAboveY = soffitY + solidThickness + 1;
                if (dt == 0 && fracY >= 0.45D && Math.abs(u) >= 0.18D && Math.abs(u) <= 0.72D) {
                    MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, wx, topAboveY, wz, strataSlabBot);
                } else if (topAboveY >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y
                        && random.nextFloat() < 0.35F) {
                    MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                            level, centerChunk, cursor, wx, topAboveY, wz);
                }

                // Intrados haunch corbel smoothing using inverted Mirage Strata Slab (leaves center headroom tall)
                if (dt == 0 && Math.abs(u) >= 0.46D && Math.abs(u) <= 0.68D && fracY < 0.45D) {
                    if (soffitY - 1 >= passFloorBase + 3) {
                        MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                                level, centerChunk, cursor, wx, soffitY - 1, wz, strataSlabTop);
                    }
                }
            }
        }

        return true;
    }

    private BlockState pickStrataArchRock(
            int x, int y, int z,
            BlockState diorite, BlockState calcite, BlockState stone, BlockState strataStone
    ) {
        int band = Math.floorMod(y + ((x + z) >> 3), 5);
        return switch (band) {
            case 0 -> strataStone;
            case 1 -> calcite;
            case 2 -> diorite;
            case 3 -> strataStone;
            default -> stone;
        };
    }
}
