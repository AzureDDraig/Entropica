package ddraig.net.entropica.worldgen.feature.biome23;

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
 * Biome #23 Feature 9: {@code boreal_heath_badger_peat_burrow}
 * Grounded earthen {@code Boreal Mire-Badger} sett mound built from {@code Rotten Peat} and
 * withered-tinted {@code Grass Block} over a {@code Spruce Log} and {@code Spruce Wood}
 * burrow lintel, fronted by a freshly dug {@code Coarse Dirt} spoil apron.
 */
public class MireBadgerPeatBurrowFeature extends Feature<NoneFeatureConfiguration> {

    public MireBadgerPeatBurrowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 9) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, groundY, cz, 10)) {
            return false;
        }

        Direction frontDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction sideDir = frontDir.getClockWise();

        for (int u = -3; u <= 3; u += 2) {
            for (int w = -2; w <= 2; w += 2) {
                int wx = cx + frontDir.getStepX() * u + sideDir.getStepX() * w;
                int wz = cz + frontDir.getStepZ() * u + sideDir.getStepZ() * w;
                int gy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, groundY, wz, 2, 2);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - groundY) > 2) {
                    return false;
                }
            }
        }

        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState barrowMoss = Biome23FeatureHelper.barrowMoss();
        BlockState spruceBeam = Biome23FeatureHelper.spruceLog(sideDir.getAxis());
        BlockState root = Biome23FeatureHelper.spruceWood(sideDir.getAxis());
        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState sootCap = Biome23FeatureHelper.sootVeilBlightCap();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Earthen Rotten Peat & Grass Block sett mound (u = -3..+1, w = -2..+2)
        for (int u = -3; u <= 1; u++) {
            for (int w = -2; w <= 2; w++) {
                double d2 = (u + 1.0D) * (u + 1.0D) + w * w;
                if (d2 > 6.5D) {
                    continue;
                }
                int wx = cx + frontDir.getStepX() * u + sideDir.getStepX() * w;
                int wz = cz + frontDir.getStepZ() * u + sideDir.getStepZ() * w;
                Biome23FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, groundY, wz, rottenPeat, coarseDirt, 5);
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY, wz, rottenPeat);

                boolean isTunnelMouth = (u >= -1 && (w == 0 || w == 1));
                if (!isTunnelMouth) {
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + 1, wz, rottenPeat);
                    BlockState roofCap = (u < 0) ? grassBlock : rottenPeat;
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + 2, wz, roofCap);
                    if (d2 <= 2.5D) {
                        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + 3, wz,
                                (w == 0) ? barrowMoss : grassBlock);
                        Biome23FeatureHelper.tryPlaceHeathFlora(
                                level, centerChunk, cursor, wx, groundY + 4, wz, heather);
                    }
                } else {
                    // Clear dark burrow chamber entrance
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + 1, wz, air);
                }
            }
        }

        // 2. Spruce Log & Spruce Wood arch lintel over the burrow mouth (u = 0..1, w = 0..1, dy = 2)
        int arch0X = cx + sideDir.getStepX() * 0;
        int arch0Z = cz + sideDir.getStepZ() * 0;
        int arch1X = cx + sideDir.getStepX() * 1;
        int arch1Z = cz + sideDir.getStepZ() * 1;
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, arch0X, groundY + 2, arch0Z, spruceBeam);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, arch1X, groundY + 2, arch1Z, root);

        int inner0X = cx - frontDir.getStepX();
        int inner0Z = cz - frontDir.getStepZ();
        int inner1X = inner0X + sideDir.getStepX();
        int inner1Z = inner0Z + sideDir.getStepZ();
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, inner0X, groundY + 2, inner0Z, rottenPeat);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, inner1X, groundY + 2, inner1Z, rottenPeat);

        // 3. Freshly excavated Coarse Dirt & Rotten Peat spoil fan outside the entrance (u = 2..3)
        for (int u = 2; u <= 3; u++) {
            for (int w = -1; w <= 2; w++) {
                if (u == 3 && (w == -1 || w == 2)) {
                    continue;
                }
                int sx = cx + frontDir.getStepX() * u + sideDir.getStepX() * w;
                int sz = cz + frontDir.getStepZ() * u + sideDir.getStepZ() * w;
                int sy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, sx, groundY, sz, 2, 2);
                if (sy != Integer.MIN_VALUE) {
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, sx, sy, sz,
                            ((u + w) % 2 == 0) ? coarseDirt : rottenPeat);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, sx, sy + 1, sz, air);
                    if (w == 2 && u == 2) {
                        Biome23FeatureHelper.tryPlaceHeathFlora(level, centerChunk, cursor, sx, sy + 1, sz, sootCap);
                    }
                }
            }
        }

        return true;
    }
}
