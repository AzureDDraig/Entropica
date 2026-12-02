package ddraig.net.entropica.worldgen.feature.biome19;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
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
 * Biome #19 Feature #5: {@code Stepped Boreal Spring Rill} ({@code 10-16} block meltwater brook).
 *
 * <p>Traces a gentle shallow spring channel down smooth boreal hillsides over reused
 * {@code entropica:vitae_spring_stone} and {@code entropica:coarse_gravel} between snow-and-moss
 * banks.</p>
 */
public class BorealSpringRillFeature extends Feature<NoneFeatureConfiguration> {

    public BorealSpringRillFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int startX = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int startZ = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int startY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, startX, rawOrigin.getY(), startZ, 3, 4);
        if (startY == Integer.MIN_VALUE || startY <= level.getSeaLevel()) {
            return false;
        }

        double angle = random.nextDouble() * Math.PI * 2.0D;
        double dirX = Math.cos(angle);
        double dirZ = Math.sin(angle);
        double perpX = -dirZ;
        double perpZ = dirX;

        int length = 10 + random.nextInt(6); // 10..15 steps
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState springStone = Biome19FeatureHelper.vitaeSpringStone();
        BlockState coarseGravel = Biome19FeatureHelper.coarseGravel();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState blueMoss = Biome19FeatureHelper.blueFrozenMoss();
        BlockState snowBlock = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        int prevY = startY;
        int placedSegments = 0;

        for (int s = 0; s < length; s++) {
            double meander = 1.2D * Math.sin(s * 0.55D);
            int cx = (int) Math.round(startX + dirX * s + perpX * meander);
            int cz = (int) Math.round(startZ + dirZ * s + perpZ * meander);

            int gy = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, prevY + 1, cz, 1, 2);
            if (gy == Integer.MIN_VALUE || gy > prevY || prevY - gy > 1) {
                break;
            }
            prevY = gy;

            // Check 1-block bank containment on all 4 sides so water stays neatly cradled in its rill channel
            boolean contained = true;
            for (int[] off : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) {
                int by = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + off[0], gy + 1, cz + off[1], 2, 2);
                if (by == Integer.MIN_VALUE || by < gy) {
                    contained = false;
                    break;
                }
            }
            if (!contained) {
                break;
            }

            // Place Vitae Spring-Stone bed + water channel + mossy/snowy banks
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int wx = cx + dx;
                    int wz = cz + dz;
                    if (dx == 0 && dz == 0) {
                        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy - 1, wz,
                                (s % 3 == 2) ? coarseGravel : springStone);
                        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy, wz, water);
                        cursor.set(wx, gy + 1, wz);
                        if (Biome19FeatureHelper.canWrite(level, centerChunk, wx, gy + 1, wz)
                                && Biome19FeatureHelper.isAirOrSoftGroundCover(level.getBlockState(cursor))) {
                            level.setBlock(cursor, air, 2);
                        }
                    } else {
                        BlockState bank = ((wx + wz) % 3 == 0) ? blueMoss : (((wx + s) % 2 == 0) ? moss : snowBlock);
                        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy - 1, wz, springStone);
                        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy, wz, bank);
                    }
                }
            }
            placedSegments++;
        }

        return placedSegments >= 4;
    }
}
