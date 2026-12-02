package ddraig.net.entropica.worldgen.feature.biome21;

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
 * Biome #21 Feature #9: {@code Eclipse Warden Waymarker Cairn}.
 *
 * <p>Builds a grounded {@code Chiseled Eclipse Basalt}, {@code Cobbled Deepslate}, {@code Aegis-Plated Stone},
 * and {@code Cobbled Deepslate Wall} plinth supporting a {@code Silver Pine Log} trail mast with a hanging
 * {@code entropica:eclipse_ridge_lantern} ({@code Light 15}, establishing a {@code 16m} daytime gloom-free
 * safe zone) and a top-supported climbable {@code entropica:tough_fiber_rope} line.</p>
 */
public class ShadedRidgeWardenWaymarkerCairnFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeWardenWaymarkerCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 3, centerChunk.getMaxBlockX() - 3);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 3, centerChunk.getMaxBlockZ() - 3);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 5, 6);
        if (gy == Integer.MIN_VALUE || gy + 10 >= level.getMaxY()) {
            return false;
        }

        Direction lanternDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction ropeDir = lanternDir.getClockWise();

        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState cobbledDeepslate = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState deepslateWall = Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState();
        BlockState chisEclipse = Biome21FeatureHelper.chiseledEclipseBasalt();
        BlockState aegisPlated = Biome21FeatureHelper.aegisPlatedStone();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState pineLog = Biome21FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState pineFence = Biome21FeatureHelper.silverPineFence();
        BlockState capSlab = Biome21FeatureHelper.cobbledDeepslateSlab(SlabType.BOTTOM);
        BlockState hangingLantern = Biome21FeatureHelper.eclipseRidgeLantern(true);
        BlockState rope = Biome21FeatureHelper.toughFiberRope();
        BlockState bellwort = Biome21FeatureHelper.penumbraBellwort();
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();

        // 1. Grounded cross-shaped cairn plinth
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 1) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;
                Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, gy, wz, deepslate, basalt, 8);
                BlockState plinth = (dx == 0 && dz == 0) ? chisEclipse : cobbledDeepslate;
                Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + 1, wz, plinth);
            }
        }

        // 2. Waymarker mast (gy + 2..8)
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 2, cz, aegisPlated);
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 3, cz, deepslateWall);
        for (int dy = 4; dy <= 7; dy++) {
            Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + dy, cz, pineLog);
        }
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 8, cz, capSlab);

        // 3. Primary arm: Hanging Eclipse Ridge Lantern (Light 15 gloom-free beacon)
        int arm1X = cx + lanternDir.getStepX();
        int arm1Z = cz + lanternDir.getStepZ();
        int arm2X = cx + lanternDir.getStepX() * 2;
        int arm2Z = cz + lanternDir.getStepZ() * 2;
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, arm1X, gy + 7, arm1Z, pineFence);
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, arm2X, gy + 7, arm2Z, pineFence);
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, arm2X, gy + 6, arm2Z, hangingLantern);
        if (Biome21FeatureHelper.canWrite(level, centerChunk, arm2X, gy + 6, arm2Z)) {
            level.scheduleTick(new BlockPos(arm2X, gy + 6, arm2Z), hangingLantern.getBlock(), 20);
        }

        // 4. Secondary arm: Top-supported climbable Tough Fiber Rope trail line
        int rArmX = cx + ropeDir.getStepX();
        int rArmZ = cz + ropeDir.getStepZ();
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, rArmX, gy + 7, rArmZ, pineFence);
        for (int ry = gy + 6; ry >= gy + 2; ry--) {
            Biome21FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, rArmX, ry, rArmZ, rope);
        }

        // Subtle Void Quartz cairn marker stone & flora at foot
        int mX = cx - lanternDir.getStepX();
        int mZ = cz - lanternDir.getStepZ();
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, mX, gy + 1, mZ, voidQuartz);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, mX, gy + 1, mZ, Direction.UP, 2);

        int fgy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + 2, gy, cz + 2, 3, 4);
        if (fgy != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, cx + 2, fgy + 1, cz + 2, bellwort);
        }
        int mgy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx - 2, gy, cz + 2, 3, 4);
        if (mgy != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, cx - 2, mgy + 1, cz + 2, eclipseMoss);
        }

        return true;
    }
}
