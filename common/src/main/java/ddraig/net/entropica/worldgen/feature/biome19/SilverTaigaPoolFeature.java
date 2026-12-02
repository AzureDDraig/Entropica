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
 * Biome #19 Feature #4 (Official {@code 3.19} Spec Feature):
 * {@code Clear Silver Taiga Pool} ({@code 8-14} block unfrozen spring basin).
 *
 * <p>Carves a gentle organic spring pool flush into flat boreal valley floors, lines its bed and
 * rim with reused {@code entropica:vitae_spring_stone} so water stays 100% ice-free even at
 * {@code -0.25} snowfall temperature, and rims the shoreline with {@code Snow Block},
 * {@code Moss Block}, {@code Blue Frozen Moss}, and {@code Mist-Veil Ferns}.</p>
 */
public class SilverTaigaPoolFeature extends Feature<NoneFeatureConfiguration> {

    public SilverTaigaPoolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGroundY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerGroundY == Integer.MIN_VALUE || centerGroundY <= level.getSeaLevel() - 2) {
            return false;
        }

        double rx = 3.8D + random.nextDouble() * 2.0D; // radius 3.8..5.8 -> 8..12+ block pool
        double rz = 3.4D + random.nextDouble() * 2.0D;
        int rimRadiusX = (int) Math.ceil(rx + 1.8D);
        int rimRadiusZ = (int) Math.ceil(rz + 1.8D);

        // Verify the entire pool rim rests on solid level valley ground (max +/-1 block slope so water never spills!)
        int minRimY = centerGroundY;
        int maxRimY = centerGroundY;
        for (int dx = -rimRadiusX; dx <= rimRadiusX; dx += 2) {
            for (int dz = -rimRadiusZ; dz <= rimRadiusZ; dz += 2) {
                double norm = Math.hypot(dx / (rx + 1.4D), dz / (rz + 1.4D));
                if (norm > 1.05D) {
                    continue;
                }
                int gy = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + dx, centerGroundY + 1, cz + dz, 2, 2);
                if (gy == Integer.MIN_VALUE) {
                    return false;
                }
                minRimY = Math.min(minRimY, gy);
                maxRimY = Math.max(maxRimY, gy);
            }
        }
        if (maxRimY - minRimY > 2) {
            return false;
        }

        int waterY = minRimY;
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState springStone = Biome19FeatureHelper.vitaeSpringStone();
        BlockState coarseGravel = Biome19FeatureHelper.coarseGravel();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState blueMoss = Biome19FeatureHelper.blueFrozenMoss();
        BlockState snowBlock = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        double phase = random.nextDouble() * Math.PI * 2.0D;

        for (int dx = -rimRadiusX; dx <= rimRadiusX; dx++) {
            for (int dz = -rimRadiusZ; dz <= rimRadiusZ; dz++) {
                double ang = Math.atan2(dz, dx);
                double wobble = 1.0D + 0.14D * Math.sin(ang * 3.0D + phase);
                double norm = Math.hypot(dx / rx, dz / rz) / wobble;

                int wx = cx + dx;
                int wz = cz + dz;

                if (norm <= 1.0D) {
                    int depth = (norm < 0.55D) ? 2 : 1;
                    // Clear vegetation/snow above water surface
                    for (int clearY = waterY + 1; clearY <= waterY + 3; clearY++) {
                        cursor.set(wx, clearY, wz);
                        if (Biome19FeatureHelper.canWrite(level, centerChunk, wx, clearY, wz)
                                && Biome19FeatureHelper.isAirOrSoftGroundCover(level.getBlockState(cursor))) {
                            level.setBlock(cursor, air, 2);
                        }
                    }
                    // Seal sub-bed & place reused Vitae Spring-Stone (prevents freeze_top_layer ice!)
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - depth - 1, wz, tuff);
                    BlockState bed = ((dx + dz) % 3 != 0 || norm > 0.65D) ? springStone : coarseGravel;
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - depth, wz, bed);
                    for (int wy = waterY - depth + 1; wy <= waterY; wy++) {
                        Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, water);
                    }
                } else if (norm <= 1.34D) {
                    // Watertight snow, moss, Blue Frozen Moss & Vitae Spring-Stone shoreline collar
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - 2, wz, tuff);
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - 1, wz, springStone);
                    BlockState rimState;
                    int sel = Math.floorMod(dx * 3 + dz * 5, 6);
                    if (sel == 0) {
                        rimState = springStone;
                    } else if (sel == 1 || sel == 2) {
                        rimState = snowBlock;
                    } else if (sel == 3) {
                        rimState = blueMoss;
                    } else {
                        rimState = moss;
                    }
                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY, wz, rimState);
                    cursor.set(wx, waterY + 1, wz);
                    if (Biome19FeatureHelper.canWrite(level, centerChunk, wx, waterY + 1, wz)
                            && level.getBlockState(cursor).isAir()
                            && random.nextFloat() < 0.22F) {
                        Biome19FeatureHelper.tryPlaceFlora(
                                level, centerChunk, cursor, wx, waterY + 1, wz,
                                (random.nextBoolean() ? Biome19FeatureHelper.MIST_VEIL_FERN_ID : Biome19FeatureHelper.RIMEBLOOM_ID),
                                Blocks.FERN);
                    }
                }
            }
        }

        return true;
    }
}
