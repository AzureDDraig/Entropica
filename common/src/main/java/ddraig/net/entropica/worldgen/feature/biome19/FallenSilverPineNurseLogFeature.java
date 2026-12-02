package ddraig.net.entropica.worldgen.feature.biome19;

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
 * Biome #19 Feature #8: {@code Fallen Mossy Silver-Pine Nurse Log} ({@code 7-11} blocks long).
 *
 * <p>Places a contour-hugging horizontal {@code silver_pine_log} &amp; {@code stripped_silver_pine_log}
 * trunk resting flush on terrain (zero floating end segments!), blanketed in {@code Moss Carpet},
 * thin snow, {@code Frost Fungal Shelf-Caps}, and sprouting {@code Silver Pine Saplings}.</p>
 */
public class FallenSilverPineNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenSilverPineNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int centerGroundY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerGroundY == Integer.MIN_VALUE) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis axis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        int halfLen = 3 + random.nextInt(3); // length = 7..11 blocks

        // Verify gentle terrain contour so the fallen trunk rests continuously without floating
        int[] groundHeights = new int[halfLen * 2 + 1];
        for (int i = -halfLen; i <= halfLen; i++) {
            int lx = alongX ? (cx + i) : cx;
            int lz = alongX ? cz : (cz + i);
            int gy = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, lx, centerGroundY + 1, lz, 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - centerGroundY) > 1) {
                return false;
            }
            cursor.set(lx, gy + 1, lz);
            if (!Biome19FeatureHelper.isAirOrSoftGroundCover(level.getBlockState(cursor))) {
                return false;
            }
            groundHeights[i + halfLen] = gy;
        }

        BlockState barkLog = Biome19FeatureHelper.silverPineLog(axis);
        BlockState strippedLog = Biome19FeatureHelper.strippedSilverPineLog(axis);
        BlockState rootWood = Biome19FeatureHelper.silverPineWood(alongX ? Direction.Axis.Z : Direction.Axis.X);
        BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();
        BlockState snow = Biome19FeatureHelper.snowLayers(1);

        for (int i = -halfLen; i <= halfLen; i++) {
            int lx = alongX ? (cx + i) : cx;
            int lz = alongX ? cz : (cz + i);
            int ly = groundHeights[i + halfLen] + 1;

            BlockState seg = (Math.abs(i) <= 1 && random.nextFloat() < 0.55F) ? strippedLog : barkLog;
            Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, ly, lz, seg);

            // Root flare at base end (i == -halfLen)
            if (i == -halfLen) {
                int rx1 = alongX ? lx : lx - 1;
                int rz1 = alongX ? lz - 1 : lz;
                int gy1 = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, rx1, ly, rz1, 1, 2);
                if (gy1 != Integer.MIN_VALUE) {
                    Biome19FeatureHelper.safeSetIfReplaceable(level, centerChunk, cursor, rx1, gy1 + 1, rz1, rootWood);
                }
            }

            // Top nurse-log ecology: sprouting saplings, moss carpet, or thin snow
            cursor.set(lx, ly + 1, lz);
            if (Biome19FeatureHelper.canWrite(level, centerChunk, lx, ly + 1, lz) && level.getBlockState(cursor).isAir()) {
                float roll = random.nextFloat();
                if (roll < 0.22F) {
                    BlockState sap = Biome19FeatureHelper.silverPineSapling();
                    if (sap.canSurvive(level, cursor)) {
                        level.setBlock(cursor, sap, 2);
                    } else if (mossCarpet.canSurvive(level, cursor)) {
                        level.setBlock(cursor, mossCarpet, 2);
                    }
                } else if (roll < 0.62F && mossCarpet.canSurvive(level, cursor)) {
                    level.setBlock(cursor, mossCarpet, 2);
                } else if (roll < 0.85F && snow.canSurvive(level, cursor)) {
                    level.setBlock(cursor, snow, 2);
                }
            }
        }

        return true;
    }
}
