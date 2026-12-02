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
 * Biome #21 Feature #4: {@code Shadowed Eclipse Moss & Aegis-Spire Grotto Ledge}.
 *
 * <p>Builds a recessed basalt amphitheater wall alcove deeply anchored into local mountain rock,
 * pairing silent {@code entropica:shadowed_eclipse_moss} carpets and {@code Blue Frozen Moss} cushions
 * with glowing {@code entropica:aegis_spire_orchid}s ({@code 4}-block {@code Resistance I} sanctuary oasis),
 * {@code Penumbra Bellwort}, and Void Quartz veins.</p>
 */
public class ShadedRidgeEclipseGrottoLedgeFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeEclipseGrottoLedgeFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int centerY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 5, 6);
        if (centerY == Integer.MIN_VALUE || centerY + 10 >= level.getMaxY()) {
            return false;
        }

        int rot = random.nextInt(4);
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState basaltCol = Biome21FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState chisEclipse = Biome21FeatureHelper.chiseledEclipseBasalt();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState buddingVoidQuartz = Biome21FeatureHelper.buddingVoidQuartz();
        BlockState blueMoss = Biome21FeatureHelper.blueFrozenMoss();
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();
        BlockState orchid = Biome21FeatureHelper.aegisSpireOrchid();
        BlockState bellwort = Biome21FeatureHelper.penumbraBellwort();

        for (int lx = -4; lx <= 4; lx++) {
            for (int lz = -4; lz <= 4; lz++) {
                double r = Math.hypot(lx, lz);
                if (r > 4.6D) {
                    continue;
                }
                int dx = rotateX(lx, lz, rot);
                int dz = rotateZ(lx, lz, rot);
                int wx = cx + dx;
                int wz = cz + dz;

                // Ground every column of the grotto into solid rock
                Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, centerY - 2, wz, deepslate, basalt, 10);
                Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, centerY - 1, wz, deepslate);

                boolean isBackAmphitheater = (lx <= -2 || lz <= -2);
                if (isBackAmphitheater) {
                    int wh = (lx <= -3 || lz <= -3) ? 6 : 4;
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, centerY, wz, basaltCol);
                    for (int dy = 1; dy <= wh; dy++) {
                        BlockState wallBlk;
                        if (dy == 2 && lx == -2 && lz == 0) {
                            wallBlk = buddingVoidQuartz;
                        } else if (dy == 2 && Math.floorMod(lx + lz, 3) == 0) {
                            wallBlk = voidQuartz;
                        } else if (((lx + lz) & 1) == 0) {
                            wallBlk = basaltCol;
                        } else {
                            wallBlk = (dy == wh) ? chisEclipse : deepslate;
                        }
                        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, centerY + dy, wz, wallBlk);
                    }
                    if (wh == 4 && ((lx == -2 && lz == 0) || (lx == 0 && lz == -2))) {
                        int stage = (lx == -2) ? 4 : 3;
                        Biome21FeatureHelper.tryPlaceCrystalOnFace(
                                level, centerChunk, cursor, wx, centerY + wh, wz, Direction.UP, stage);
                    }
                } else if (r <= 3.9D) {
                    BlockState floor = (((lx + lz) & 1) == 0) ? blueMoss
                            : ((lx == 1 && lz == 1) ? voidQuartz : basaltCol);
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, centerY, wz, floor);
                    for (int dy = 1; dy <= 4; dy++) {
                        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, centerY + dy, wz, air);
                    }

                    // Sanctuary Aegis-Spire Orchids, Penumbra Bellwort & Shadowed Eclipse Moss carpet
                    if ((lx == 0 && lz == 0) || (lx == 2 && lz == 0) || (lx == 0 && lz == 2) || (lx == -1 && lz == 2)) {
                        Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, wx, centerY + 1, wz, orchid);
                    } else if (lx == 2 && lz == 2) {
                        Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, wx, centerY + 1, wz, bellwort);
                    } else if (lx == 1 && lz == 1) {
                        Biome21FeatureHelper.tryPlaceCrystalOnFace(
                                level, centerChunk, cursor, wx, centerY, wz, Direction.UP, 2);
                    } else {
                        Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, wx, centerY + 1, wz, eclipseMoss);
                    }
                }
            }
        }

        // Sprout lateral Small Void Quartz Bud off the embedded amphitheater Budding Void Quartz heart
        int hx = cx + rotateX(-2, 0, rot);
        int hz = cz + rotateZ(-2, 0, rot);
        Direction inwardX = switch (rot) {
            case 0 -> Direction.EAST;
            case 1 -> Direction.SOUTH;
            case 2 -> Direction.WEST;
            default -> Direction.NORTH;
        };
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, hx, centerY + 2, hz, inwardX, 1);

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
