package ddraig.net.entropica.worldgen.feature.biome26;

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
 * Biome #26 Feature 4: {@code void_cracked_alpine_obsidian_dyke}
 * Diagonal volcanic-void geological fault rib built of {@code Obsidian}, {@code Crying Obsidian},
 * and {@code fissured_void_rock} slicing out of the alpine mountainside.
 */
public class DiagonalObsidianFaultDykeFeature extends Feature<NoneFeatureConfiguration> {

    public DiagonalObsidianFaultDykeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 54 || rawOrigin.getY() >= level.getMaxY() - 12) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 6);
        if (centerGy == Integer.MIN_VALUE
                || Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, centerGy, cz, 8)) {
            return false;
        }

        double angle = random.nextDouble() * Math.PI;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        int halfLen = 4 + random.nextInt(3); // 9..13 blocks total length
        int peakCrest = 3 + random.nextInt(3); // 3..5 blocks tall at center
        int tiltSign = random.nextBoolean() ? 1 : -1;

        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        BlockState cryingObsidian = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        BlockState fissured = Biome26FeatureHelper.fissuredVoidRock();
        BlockState voidStone = Biome26FeatureHelper.voidStone();

        int placedCols = 0;
        for (int s = -halfLen; s <= halfLen; s++) {
            double u = Math.abs((double) s / (double) halfLen);
            int ridgeH = Math.max(1, (int) Math.round((1.0D - u * u) * peakCrest));
            int rx = Mth.floor(cx + s * cos);
            int rz = Mth.floor(cz + s * sin);

            int localGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, rx, centerGy, rz, 4, 5);
            if (localGy == Integer.MIN_VALUE) {
                continue;
            }

            placedCols++;
            Biome26FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, rx, localGy, rz, voidStone, obsidian, 4);

            for (int dy = 1; dy <= ridgeH; dy++) {
                // Canted diagonal lean perpendicular to strike
                int cantShift = (dy >= 3) ? tiltSign : 0;
                int wx = Mth.floor(rx - sin * cantShift * 0.7D);
                int wz = Mth.floor(rz + cos * cantShift * 0.7D);

                int roll = Math.floorMod(wx * 23 + dy * 17 + wz * 11, 10);
                BlockState state = (roll < 5) ? obsidian : ((roll < 8) ? fissured : cryingObsidian);
                Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, localGy + dy, wz, state);

                if (dy == 1 && Math.abs(s) <= halfLen - 2) {
                    int flankX = Mth.floor(rx + sin);
                    int flankZ = Mth.floor(rz - cos);
                    int fGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, flankX, localGy, flankZ, 2, 3);
                    if (fGy != Integer.MIN_VALUE) {
                        Biome26FeatureHelper.fillNaturalFoundationDown(
                                level, centerChunk, cursor, flankX, fGy, flankZ, voidStone, fissured, 2);
                    }
                }
            }
        }

        return placedCols >= 4;
    }
}
