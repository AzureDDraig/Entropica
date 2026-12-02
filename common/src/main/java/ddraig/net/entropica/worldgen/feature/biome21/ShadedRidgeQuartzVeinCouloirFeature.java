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
 * Biome #21 Feature #8: {@code Shattered Basalt & Quartz-Vein Couloir}.
 *
 * <p>Builds a grounded steep dark-stone &amp; {@code entropica:coarse_gravel} ascent gully flanked by
 * {@code Basalt Column} and {@code Chiseled Eclipse Basalt} ribs, bisected down its spine by an exposed
 * {@code Void Quartz Block}, {@code Budding Void Quartz}, and {@code Calcite} mineral vein sprouting
 * all 4 Void Quartz crystal growth stages ({@code Small}, {@code Medium}, {@code Large} buds &amp;
 * {@code Void Quartz Cluster}).</p>
 */
public class ShadedRidgeQuartzVeinCouloirFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeQuartzVeinCouloirFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 6, 8);
        if (centerY == Integer.MIN_VALUE || centerY + 12 >= level.getMaxY()) {
            return false;
        }

        int rot = random.nextInt(4);
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState smoothBasalt = Blocks.SMOOTH_BASALT.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState chisEclipse = Biome21FeatureHelper.chiseledEclipseBasalt();
        BlockState coarseGravel = Biome21FeatureHelper.coarseGravel();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState buddingVoidQuartz = Biome21FeatureHelper.buddingVoidQuartz();
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();
        BlockState bellwort = Biome21FeatureHelper.penumbraBellwort();

        for (int lx = -4; lx <= 4; lx++) {
            for (int lz = -4; lz <= 4; lz++) {
                if (Math.hypot(lx, lz) > 4.7D) {
                    continue;
                }
                int dx = rotateX(lx, lz, rot);
                int dz = rotateZ(lx, lz, rot);
                int wx = cx + dx;
                int wz = cz + dz;

                int localGy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerY, wz, 6, 8);
                int baseFloor = (localGy == Integer.MIN_VALUE) ? (centerY - 2) : Math.min(localGy - 1, centerY - 1);

                double diag = (-lx - lz) * 0.5D;
                int gullyDist = Math.abs(lx - lz);
                int stepRise = Mth.clamp((int) Math.round(2.5D + diag * 0.70D), 0, 5);
                int targetH = (gullyDist <= 2) ? stepRise : Math.min(7, stepRise + ((gullyDist == 3) ? 2 : 3));
                int topY = centerY + targetH;

                Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, baseFloor - 1, wz, deepslate, basalt, 10);
                for (int y = baseFloor; y <= topY; y++) {
                    BlockState blk;
                    if (y < topY) {
                        blk = (((lx + y) & 1) == 0) ? deepslate : basalt;
                    } else if (gullyDist <= 2) {
                        if (gullyDist == 0) {
                            if (lx == -2 || lx == 2) {
                                blk = buddingVoidQuartz;
                            } else if ((lx & 1) == 0) {
                                blk = voidQuartz;
                            } else {
                                blk = calcite;
                            }
                        } else if (gullyDist == 1 && Math.floorMod(lx + lz, 3) == 0) {
                            blk = voidQuartz;
                        } else {
                            blk = (((lx + lz) & 1) == 0) ? coarseGravel : smoothBasalt;
                        }
                    } else {
                        blk = (((lx + lz) & 1) == 0) ? basaltCol : chisEclipse;
                    }
                    Biome21FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, y, wz, blk);
                }

                // Clear ascent headroom above the couloir floor
                if (gullyDist <= 2) {
                    for (int cy = 1; cy <= 3; cy++) {
                        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, topY + cy, wz, air);
                    }
                }

                // Sprout all 4 stages of Void Quartz growth along the exposed couloir mineral vein!
                if (gullyDist == 0 && (lx == -3 || lx == -2 || lx == 0 || lx == 2)) {
                    int stage = (lx == -2) ? 4 : ((lx == 2) ? 3 : ((lx == 0) ? 2 : 1));
                    Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, wx, topY, wz, Direction.UP, stage);
                } else if (gullyDist == 2 && lx == 2 && lz == 0) {
                    Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, wx, topY + 1, wz, eclipseMoss);
                } else if (gullyDist == 2 && lx == 0 && lz == 2) {
                    Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, wx, topY + 1, wz, bellwort);
                }
            }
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
