package ddraig.net.entropica.worldgen.feature.biome22;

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
 * Biome #22 Feature 4: {@code vaporous_alpine_fumarole_fissure}
 * Sunken {@code Basalt}, {@code Smooth Basalt}, {@code Basalt Column}, {@code Geyser Sinter}, and
 * {@code Steaming Spring Stone} meadow trench venting linear {@code Steam Vents}.
 */
public class SteamingFumaroleFissureFeature extends Feature<NoneFeatureConfiguration> {

    public SteamingFumaroleFissureFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 10) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, cx, centerY, cz, 8)) {
            return false;
        }

        double theta = random.nextDouble() * Math.PI;
        double tx = Math.cos(theta);
        double tz = Math.sin(theta);
        double nx = -tz;
        double nz = tx;

        int endA = Biome22FeatureHelper.findGroundYNear(
                level, centerChunk, cursor, (int) Math.round(cx - tx * 4.0D), centerY, (int) Math.round(cz - tz * 4.0D), 4, 5);
        int endB = Biome22FeatureHelper.findGroundYNear(
                level, centerChunk, cursor, (int) Math.round(cx + tx * 4.0D), centerY, (int) Math.round(cz + tz * 4.0D), 4, 5);
        if (endA == Integer.MIN_VALUE || endB == Integer.MIN_VALUE || Math.abs(endA - endB) > 5) {
            return false;
        }

        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState smoothBasalt = Blocks.SMOOTH_BASALT.defaultBlockState();
        BlockState basaltCol = Biome22FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState springStone = Biome22FeatureHelper.steamingSpringStone();
        BlockState steamVent = Biome22FeatureHelper.steamVent();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        double halfLen = 4.2D + random.nextDouble() * 1.2D;
        int placedVents = 0;

        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                double along = dx * tx + dz * tz;
                double across = dx * nx + dz * nz + 0.35D * Math.sin(along * 0.75D);
                double absAlong = Math.abs(along);
                double absAcross = Math.abs(across);

                if (absAlong > halfLen + 1.4D || absAcross > 2.7D) {
                    continue;
                }

                int wx = cx + dx;
                int wz = cz + dz;
                int localY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerY, wz, 3, 4);
                if (localY == Integer.MIN_VALUE) {
                    localY = centerY;
                }

                Biome22FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, localY - 2, wz, basalt, tuff, 8);

                if (absAcross <= 0.95D && absAlong <= halfLen) {
                    // Sunken geothermal trench floor with linear Steam Vents
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, localY - 2, wz, basalt);
                    boolean isVentSlot = (Math.abs(Math.round(along)) % 2 == 0) && absAcross <= 0.55D;
                    Biome22FeatureHelper.safeSetBlock(
                            level, centerChunk, cursor, wx, localY - 1, wz, isVentSlot ? steamVent : springStone);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, localY, wz, air);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, localY + 1, wz, air);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, localY + 2, wz, air);
                    if (isVentSlot) {
                        placedVents++;
                    }
                } else if (absAcross <= 1.85D && absAlong <= halfLen + 0.8D) {
                    // Basalt column & Geyser Sinter fumarole lip
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, localY - 1, wz, basalt);
                    BlockState rimBlock = (across < 0.0D) ? basaltCol : smoothBasalt;
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, localY, wz, rimBlock);
                    if (across < -0.25D && absAlong <= halfLen - 0.8D) {
                        BlockState crest = (Math.abs(along) <= 2.2D) ? sinter : basaltCol;
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, localY + 1, wz, crest);
                        Biome22FeatureHelper.tryClingVaporLichen(
                                level, centerChunk, cursor, wx, localY + 2, wz, Direction.DOWN);
                    } else {
                        Biome22FeatureHelper.tryClingVaporLichen(
                                level, centerChunk, cursor, wx, localY + 1, wz, Direction.DOWN);
                    }
                } else {
                    // Outer sinter shoulder blending into alpine moss
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, localY, wz, sinter);
                }
            }
        }

        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();
        for (int i = 0; i < 5; i++) {
            int fx = cx + random.nextInt(9) - 4;
            int fz = cz + random.nextInt(9) - 4;
            int fy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, centerY + 1, fz, 3, 3);
            if (fy != Integer.MIN_VALUE) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i % 2 == 0) ? mistBell : fern);
            }
        }

        return placedVents > 0;
    }
}
