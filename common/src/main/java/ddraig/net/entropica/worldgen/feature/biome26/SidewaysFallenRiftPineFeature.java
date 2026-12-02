package ddraig.net.entropica.worldgen.feature.biome26;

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
 * Biome #26 Feature 9: {@code void_cracked_alpine_fallen_rift_pine}
 * Sideways-grounded fallen {@code silver_pine_log} ({@code Axis.X} or {@code Axis.Z} ONLY — strictly
 * {@code 0} vertical {@code Axis.Y} pillar blocks!) colonized by {@code zephyr_glass_grass}
 * and {@code void_stalker_orchid}.
 */
public class SidewaysFallenRiftPineFeature extends Feature<NoneFeatureConfiguration> {

    public SidewaysFallenRiftPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 52 || rawOrigin.getY() >= level.getMaxY() - 6) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerGy == Integer.MIN_VALUE
                || Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, centerGy, cz, 8)) {
            return false;
        }

        Direction logDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction flankDir = logDir.getClockWise();
        Direction.Axis horizAxis = logDir.getAxis(); // strictly Axis.X or Axis.Z!

        int halfLen = 2 + random.nextInt(2); // 5..7 blocks long
        for (int t = -halfLen; t <= halfLen; t++) {
            int lx = cx + logDir.getStepX() * t;
            int lz = cz + logDir.getStepZ() * t;
            int gy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, lx, centerGy, lz, 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - centerGy) > 1) {
                return false;
            }
        }

        BlockState silverHoriz = Biome26FeatureHelper.silverPineLog(horizAxis);
        BlockState strippedHoriz = Biome26FeatureHelper.strippedSilverPineLog(horizAxis);
        BlockState sidewaysRoot = Biome26FeatureHelper.silverPineWood(flankDir.getAxis());
        // Use strictly non-pillar ground states so 100% of RotatedPillarBlocks placed are horizontal Axis.X / Axis.Z
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState voidStone = Biome26FeatureHelper.voidStone();
        BlockState turf = Biome26FeatureHelper.voidSandTurf();
        BlockState zephyrGrass = Biome26FeatureHelper.zephyrGlassGrass();
        BlockState stalkerOrchid = Biome26FeatureHelper.voidStalkerOrchid();

        for (int t = -halfLen; t <= halfLen; t++) {
            int lx = cx + logDir.getStepX() * t;
            int lz = cz + logDir.getStepZ() * t;
            Biome26FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, lx, centerGy, lz, cobbledDeep,
                    (t == -halfLen) ? turf : voidStone, 3);

            int logY = centerGy + 1;
            BlockState seg = (t == 0 && random.nextBoolean()) ? strippedHoriz : silverHoriz;
            Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, logY, lz, seg);

            // Colonize adjacent ground beside the nurse log with zephyr_glass_grass & void_stalker_orchid
            for (Direction side : new Direction[]{flankDir, flankDir.getOpposite()}) {
                if (random.nextFloat() < 0.50F) {
                    int fx = lx + side.getStepX();
                    int fz = lz + side.getStepZ();
                    int fGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, centerGy, fz, 1, 2);
                    if (fGy != Integer.MIN_VALUE) {
                        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, fx, fGy, fz, turf);
                        BlockState flora = (random.nextInt(3) == 0) ? stalkerOrchid : zephyrGrass;
                        Biome26FeatureHelper.tryPlaceRiftFlora(level, centerChunk, cursor, fx, fGy + 1, fz, flora, true);
                    }
                }
            }
        }

        // Sideways root flare at uprooted end (strictly flankDir.getAxis() = horizontal!)
        int rx = cx - logDir.getStepX() * halfLen + flankDir.getStepX();
        int rz = cz - logDir.getStepZ() * halfLen + flankDir.getStepZ();
        int rGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, rx, centerGy, rz, 2, 2);
        if (rGy != Integer.MIN_VALUE && Math.abs(rGy - centerGy) <= 1) {
            Biome26FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, rx, rGy, rz, cobbledDeep, turf, 3);
            Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, rGy + 1, rz, sidewaysRoot);
        }

        return true;
    }
}
