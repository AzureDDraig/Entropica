package ddraig.net.entropica.worldgen.feature.biome25;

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
 * Biome #25 Feature 6: {@code frost_tomb_barrow_fallen_silver_pine}
 * Sideways-grounded fallen {@code Silver-Pine} / {@code Spruce} nurse log ({@code Axis.X} or {@code Axis.Z}
 * ONLY — strictly {@code 0} vertical {@code Axis.Y} log blocks!) colonized by {@code Barrow Moss Carpet}
 * and {@code Barrow Fungal Shelf-Caps}.
 */
public class SidewaysFallenBarrowPineFeature extends Feature<NoneFeatureConfiguration> {

    public SidewaysFallenBarrowPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 60 || rawOrigin.getY() >= level.getMaxY() - 6) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerGy == Integer.MIN_VALUE
                || Biome25FeatureHelper.isNearCatacombsStructure(level, centerChunk, cursor, cx, centerGy, cz, 8)) {
            return false;
        }

        Direction logDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction flankDir = logDir.getClockWise();
        Direction.Axis horizAxis = logDir.getAxis(); // strictly Axis.X or Axis.Z!

        int halfLen = 2 + random.nextInt(2); // 5..7 blocks long
        for (int t = -halfLen; t <= halfLen; t++) {
            int lx = cx + logDir.getStepX() * t;
            int lz = cz + logDir.getStepZ() * t;
            int gy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, lx, centerGy, lz, 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - centerGy) > 1) {
                return false;
            }
        }

        BlockState silverHoriz = Biome25FeatureHelper.silverPineLog(horizAxis);
        BlockState strippedHoriz = Biome25FeatureHelper.strippedSilverPineLog(horizAxis);
        BlockState sidewaysRoot = Biome25FeatureHelper.silverPineWood(flankDir.getAxis());
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState necrotic = Biome25FeatureHelper.necroticSoil();
        BlockState mossCarpet = Biome25FeatureHelper.barrowMossCarpet();

        for (int t = -halfLen; t <= halfLen; t++) {
            int lx = cx + logDir.getStepX() * t;
            int lz = cz + logDir.getStepZ() * t;
            Biome25FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, lx, centerGy, lz, Blocks.COARSE_DIRT.defaultBlockState(),
                    (t == -halfLen) ? necrotic : podzol, 3);

            int logY = centerGy + 1;
            BlockState seg = (t == 0 && random.nextBoolean()) ? strippedHoriz : silverHoriz;
            Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, logY, lz, seg);
            if (random.nextFloat() < 0.45F) {
                Biome25FeatureHelper.safeSetAirOrLeaves(level, centerChunk, cursor, lx, logY + 1, lz, mossCarpet);
            }
            if (Math.abs(t) <= halfLen - 1) {
                Direction side = random.nextBoolean() ? flankDir : flankDir.getOpposite();
                if (random.nextFloat() < 0.55F) {
                    Biome25FeatureHelper.tryAttachBarrowShelf(level, centerChunk, cursor, lx, logY, lz, side);
                }
            }
        }

        int rx = cx - logDir.getStepX() * halfLen + flankDir.getStepX();
        int rz = cz - logDir.getStepZ() * halfLen + flankDir.getStepZ();
        int rGy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, rx, centerGy, rz, 2, 2);
        if (rGy != Integer.MIN_VALUE && Math.abs(rGy - centerGy) <= 1) {
            Biome25FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, rx, rGy, rz, Blocks.COARSE_DIRT.defaultBlockState(), podzol, 3);
            Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, rGy + 1, rz, sidewaysRoot);
        }
        return true;
    }
}
