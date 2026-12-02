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
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #21 Feature #5: {@code Columnar Basalt Organ-Pipe Palisade} ({@code 9-17} blocks tall).
 *
 * <p>Builds a stepped cliff-shoulder colonnade of hexagonal {@code entropica:basalt_column}s and glowing
 * {@code entropica:runed_basalt_pillar}s deeply rooted into local mountain rock, equipped with a
 * {@code Stripped Silver Pine} &amp; {@code Silver Pine Fence} mountaineer piton arm suspending a
 * continuous climbable {@code entropica:tough_fiber_rope} ascent line.</p>
 */
public class ShadedRidgeOrganPipePalisadeFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeOrganPipePalisadeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 6, 8);
        if (centerY == Integer.MIN_VALUE || centerY + 19 >= level.getMaxY()) {
            return false;
        }

        int extraH = random.nextInt(5); // crests 12..16 blocks tall (total 9..17h with base/crystal!)
        int rot = random.nextInt(4);

        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState runedPillar = Biome21FeatureHelper.runedBasaltPillar(Direction.Axis.Y);
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState smoothBasalt = Blocks.SMOOTH_BASALT.defaultBlockState();
        BlockState pineBeam = Biome21FeatureHelper.strippedSilverPineWood(
                (rot & 1) == 0 ? Direction.Axis.Z : Direction.Axis.X);
        BlockState pineFence = Biome21FeatureHelper.silverPineFence();
        BlockState rope = Biome21FeatureHelper.toughFiberRope();
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();
        BlockState bellwort = Biome21FeatureHelper.penumbraBellwort();

        int[][] organPipes = {
                {-3, -3, 11 + extraH}, {-2, -3, 12 + extraH}, {-1, -3, 10 + extraH}, {0, -3, 8 + extraH}, {1, -3, 6 + extraH},
                {-3, -2, 11 + extraH}, {-2, -2, 10 + extraH}, {-1, -2,  9 + extraH}, {0, -2, 7 + extraH}, {1, -2, 5 + extraH},
                {-3, -1,  9 + extraH}, {-2, -1,  8 + extraH}, {-1, -1,  7 + extraH}, {0, -1, 5 + extraH / 2},
                {-3,  0,  7 + extraH}, {-2,  0,  6 + extraH}, {-1,  0,  4 + extraH / 2},
                {-3,  1,  5 + extraH / 2}, {-2, 1, 3 + extraH / 2}
        };

        for (int[] pipe : organPipes) {
            int lx = pipe[0];
            int lz = pipe[1];
            int ph = pipe[2];
            int wx = cx + rotateX(lx, lz, rot);
            int wz = cz + rotateZ(lx, lz, rot);

            int localGy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerY, wz, 6, 8);
            int startY = (localGy == Integer.MIN_VALUE) ? (centerY - 3) : Math.min(localGy - 1, centerY - 1);
            int topY = centerY + ph;

            Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, startY - 1, wz, deepslate, smoothBasalt, 10);
            for (int y = startY; y <= topY; y++) {
                BlockState blk;
                if (lx == -2 && lz == -3 && y == topY) {
                    blk = voidQuartz;
                } else if (Math.floorMod(lx + lz, 3) == 0 && (y == topY - 1 || y == topY - 3)) {
                    blk = runedPillar;
                } else {
                    blk = basaltCol;
                }
                Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, y, wz, blk);
            }
        }

        // Crown highest organ pipe with Void Quartz Cluster + adjacent Large Bud
        int crestX = cx + rotateX(-2, -3, rot);
        int crestZ = cz + rotateZ(-2, -3, rot);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor,
                crestX, centerY + 12 + extraH, crestZ, Direction.UP, 4);
        int adjX = cx + rotateX(-3, -3, rot);
        int adjZ = cz + rotateZ(-3, -3, rot);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor,
                adjX, centerY + 11 + extraH, adjZ, Direction.UP, 3);

        // Projecting Silver Pine piton arm at dy = (9 + extraH) + top-supported Tough Fiber Rope climb at (0, 0)!
        int armY = centerY + 9 + extraH;
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor,
                cx + rotateX(-1, -1, rot), armY, cz + rotateZ(-1, -1, rot), pineBeam);
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor,
                cx + rotateX(-1, 0, rot), armY, cz + rotateZ(-1, 0, rot), pineFence);
        int ropeX = cx + rotateX(0, 0, rot);
        int ropeZ = cz + rotateZ(0, 0, rot);
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, ropeX, armY, ropeZ, pineFence);

        int footGy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, ropeX, centerY, ropeZ, 5, 7);
        int ropeBottomY = (footGy == Integer.MIN_VALUE) ? (centerY + 1) : (footGy + 1);
        if (footGy != Integer.MIN_VALUE) {
            Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, ropeX, footGy, ropeZ, deepslate, smoothBasalt, 8);
        }
        for (int ry = armY - 1; ry >= ropeBottomY; ry--) {
            Biome21FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, ropeX, ry, ropeZ, rope);
        }

        // Ledge flora at palisade foot
        int fx1 = cx + rotateX(1, 1, rot);
        int fz1 = cz + rotateZ(1, 1, rot);
        int fgy1 = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx1, centerY, fz1, 4, 5);
        if (fgy1 != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, fx1, fgy1 + 1, fz1, bellwort);
        }
        int fx2 = cx + rotateX(2, 1, rot);
        int fz2 = cz + rotateZ(2, 1, rot);
        int fgy2 = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx2, centerY, fz2, 4, 5);
        if (fgy2 != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, fx2, fgy2 + 1, fz2, eclipseMoss);
        }

        return true;
    }

    private static int rotateX(int x, int z, int rot) {
        return switch (rot & 3) {
            case 1 -> -z;
            case 2 -> -x;
            case 3 -> z;
            default -> x;
        };
    }

    private static int rotateZ(int x, int z, int rot) {
        return switch (rot & 3) {
            case 1 -> x;
            case 2 -> -z;
            case 3 -> -x;
            default -> z;
        };
    }
}
