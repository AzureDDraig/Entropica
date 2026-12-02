package ddraig.net.entropica.worldgen.feature.biome27;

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
 * Biome #27 Natural Feature #5: Wind-Bowed Crag Pine ({@code luminous_crags_wind_bowed_crag_pine}).
 * Sheltered high-shelf {@code Silver-Pine} and {@code Glazed Amber} crag bonsai trees bowed by
 * mountain pass winds, rooted into natural moss &amp; calcite pockets and dusted with {@code Golden Lichen}.
 */
public class WindBowedCragPineFeature extends Feature<NoneFeatureConfiguration> {

    public WindBowedCragPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        int gy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, ox, origin.getY(), oz, 6, 8);
        if (gy == Integer.MIN_VALUE || gy > 192) {
            return false;
        }

        // Check vertical headroom for trunk
        for (int checkY = 1; checkY <= 6; checkY++) {
            cursor.set(ox, gy + checkY, oz);
            if (!Biome27FeatureHelper.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        boolean amberVariant = random.nextFloat() < 0.40F;
        Direction windDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction sideDir = windDir.getClockWise();

        BlockState vLog = amberVariant
                ? Biome27FeatureHelper.amberLog(Direction.Axis.Y)
                : Biome27FeatureHelper.silverPineLogVertical();
        BlockState hLog = amberVariant
                ? Biome27FeatureHelper.amberLog(windDir.getAxis())
                : Biome27FeatureHelper.silverPineLogHorizontal(windDir.getAxis());
        BlockState rootWood = amberVariant
                ? Biome27FeatureHelper.amberWood(Direction.Axis.Y)
                : Biome27FeatureHelper.silverPineWood(Direction.Axis.Y);
        BlockState leaves = amberVariant
                ? Biome27FeatureHelper.glazedAmberLeaves()
                : Biome27FeatureHelper.silverPineLeaves();

        // Anchor natural root pocket directly under trunk & windward root flare
        Biome27FeatureHelper.fillNaturalFoundationDown(
                level, centerChunk, cursor, ox, gy, oz,
                Blocks.CALCITE.defaultBlockState(), Blocks.MOSS_BLOCK.defaultBlockState(), 4);

        Direction windward = windDir.getOpposite();
        int rootGy = Biome27FeatureHelper.findGroundYNear(
                level, centerChunk, cursor, ox + windward.getStepX(), gy, oz + windward.getStepZ(), 2, 3);
        if (rootGy != Integer.MIN_VALUE) {
            Biome27FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, ox + windward.getStepX(), rootGy, oz + windward.getStepZ(),
                    Blocks.CALCITE.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState(), 3);
            Biome27FeatureHelper.safeSetAirOrCover(
                    level, centerChunk, cursor, ox + windward.getStepX(), rootGy + 1, oz + windward.getStepZ(), rootWood);
        }

        // Bowed mountain trunk (height 5..8, leaning 2..3 blocks in windDir)
        int height = 5 + random.nextInt(4);
        int tx = ox;
        int tz = oz;
        for (int h = 1; h <= height; h++) {
            if (h == 3 || h == 5 || (h == 7 && random.nextBoolean())) {
                // Bridge elbow before stepping sideways so trunk is 100% connected
                Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, tx, gy + h, tz, rootWood);
                tx += windDir.getStepX();
                tz += windDir.getStepZ();
                Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, tx, gy + h, tz, hLog);
            } else {
                Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, tx, gy + h, tz, vLog);
            }

            // Cling Golden Lichen on trunk face
            if (h <= 4 && random.nextFloat() < 0.55F) {
                Direction lichenDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                Biome27FeatureHelper.tryAttachLichen(
                        level, centerChunk, cursor,
                        tx + lichenDir.getStepX(), gy + h, tz + lichenDir.getStepZ(),
                        lichenDir.getOpposite(), true);
            }

            // Layered wind-swept bonsai foliage pads along upper half
            if (h >= 3 && (h % 2 == 1 || h == height)) {
                int padRadius = (h == height) ? 2 : 2;
                placeWindSweptCanopyPad(level, centerChunk, cursor, random, tx, gy + h, tz, windDir, sideDir, padRadius, leaves);
            }
        }

        // Crown cap
        Biome27FeatureHelper.safeSetAirOrCover(level, centerChunk, cursor, tx, gy + height + 1, tz, leaves);
        Biome27FeatureHelper.safeSetAirOrCover(level, centerChunk, cursor,
                tx + windDir.getStepX(), gy + height + 1, tz + windDir.getStepZ(), leaves);

        return true;
    }

    private void placeWindSweptCanopyPad(
            WorldGenLevel level, ChunkPos centerChunk, BlockPos.MutableBlockPos cursor,
            RandomSource random, int cx, int cy, int cz,
            Direction windDir, Direction sideDir, int radius, BlockState leaves
    ) {
        for (int w = -1; w <= radius + 1; w++) {
            for (int s = -radius; s <= radius; s++) {
                double norm = (w * w) / (double) ((radius + 1) * (radius + 1))
                        + (s * s) / (double) ((radius + 0.4D) * (radius + 0.4D));
                if (norm > 1.0D) {
                    continue;
                }
                int lx = cx + windDir.getStepX() * w + sideDir.getStepX() * s;
                int lz = cz + windDir.getStepZ() * w + sideDir.getStepZ() * s;
                Biome27FeatureHelper.safeSetAirOrCover(level, centerChunk, cursor, lx, cy, lz, leaves);
                if (Math.abs(s) <= 1 && w >= 0 && w <= radius && random.nextFloat() < 0.55F) {
                    Biome27FeatureHelper.safeSetAirOrCover(level, centerChunk, cursor, lx, cy + 1, lz, leaves);
                }
            }
        }
    }
}
