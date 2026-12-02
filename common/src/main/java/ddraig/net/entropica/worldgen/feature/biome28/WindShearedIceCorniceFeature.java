package ddraig.net.entropica.worldgen.feature.biome28;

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

/**
 * Biome #28 Natural Feature #1: Wind-Sheared Ice Cornice ({@code storm_swept_ridges_ice_cornice}).
 * Horizontal gale-sculpted {@code Packed Ice}, {@code Blue Ice}, and {@code Zephyr Ice} fins
 * projecting {@code 3-6} blocks downwind from steep stone ridge crests ({@code Y >= 122}).
 */
public class WindShearedIceCorniceFeature extends Feature<NoneFeatureConfiguration> {

    public WindShearedIceCorniceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int crestY = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 8);
        if (crestY == Integer.MIN_VALUE || crestY < 122) {
            return false;
        }

        Direction downwindDir = null;
        for (Direction candidate : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            Direction windward = candidate.getOpposite();
            int backGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx + windward.getStepX() * 2, crestY, cz + windward.getStepZ() * 2, 4, 4);
            if (backGy == Integer.MIN_VALUE) {
                continue;
            }
            int dropGy = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor,
                    cx + candidate.getStepX() * 3, crestY, cz + candidate.getStepZ() * 3, 2, 10);
            if (dropGy == Integer.MIN_VALUE || dropGy <= crestY - 2) {
                downwindDir = candidate;
                break;
            }
        }
        if (downwindDir == null) {
            return false;
        }

        Direction sideDir = downwindDir.getClockWise();
        int maxProjection = 3 + random.nextInt(4); // 3..6 blocks downwind

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState zephyrIce = StormRidgeFloraMosaicFeature.zephyrIce();
        BlockState fulguriteIce = StormRidgeFloraMosaicFeature.fulguriteIce();

        int placed = 0;
        for (int w = -2; w <= 2; w++) {
            int colX = cx + sideDir.getStepX() * w;
            int colZ = cz + sideDir.getStepZ() * w;
            int colCrestY = StormRidgeFloraMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, colX, crestY, colZ, 3, 3);
            if (colCrestY == Integer.MIN_VALUE) {
                continue;
            }

            // Weld solid windward root (-2..0) deeply into the stone ridge crest so the cornice never floats
            for (int u = -2; u <= 0; u++) {
                int rx = colX + downwindDir.getStepX() * u;
                int rz = colZ + downwindDir.getStepZ() * u;
                int rgy = StormRidgeFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, rx, colCrestY, rz, 3, 4);
                int anchorTopY = (rgy == Integer.MIN_VALUE) ? colCrestY : Math.max(rgy, colCrestY);
                BlockState deepRock = (u == -2) ? stone : andesite;
                BlockState rootCap = (u == 0) ? packedIce : (random.nextFloat() < 0.45F ? snow : packedIce);
                StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, rx, anchorTopY, rz, deepRock, rootCap, 6);
                StormRidgeFloraMosaicFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, rx, anchorTopY + 1, rz,
                        (u == 0) ? blueIce : packedIce);
                placed++;
            }

            // Horizontal gale-sculpted ice fin projecting 3..6 blocks downwind from the anchored crest
            int finLen = Math.max(3, maxProjection - (Math.abs(w) == 2 ? 1 : 0));
            for (int u = 1; u <= finLen; u++) {
                int fx = colX + downwindDir.getStepX() * u;
                int fz = colZ + downwindDir.getStepZ() * u;
                int finY = colCrestY + (u <= 2 ? 1 : 0);

                BlockState tipState;
                if (u >= finLen - 1) {
                    tipState = zephyrIce;
                } else if (u == 1 && random.nextFloat() < 0.25F) {
                    tipState = fulguriteIce;
                } else {
                    tipState = (random.nextFloat() < 0.55F) ? blueIce : (random.nextBoolean() ? zephyrIce : packedIce);
                }

                if (StormRidgeFloraMosaicFeature.safeSetAirOrCover(level, centerChunk, cursor, fx, finY, fz, tipState)) {
                    placed++;
                }
                // Thicker root underside at u = 1..2 tying smoothly back into the ridge face
                if (u <= 2 && Math.abs(w) <= 1) {
                    BlockState underIce = (u == 1) ? packedIce : blueIce;
                    StormRidgeFloraMosaicFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, fx, finY - 1, fz, underIce);
                }
            }
        }

        return placed >= 10;
    }
}
