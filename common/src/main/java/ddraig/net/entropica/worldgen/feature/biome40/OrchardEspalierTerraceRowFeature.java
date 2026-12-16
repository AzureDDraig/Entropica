package ddraig.net.entropica.worldgen.feature.biome40;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #40 Feature #5: Orchard Espalier Terrace Row ({@code blighted_orchard_espalier_row}).
 * Pure-cube rural espalier trellis of {@code Mossy Cobblestone} &amp; {@code Tuff} fieldstone end-piers
 * and trained {@code blight_thorn_log} / {@code blight_thorn_leaves} cordons over {@code blighted_bark_mulch}.
 */
public class OrchardEspalierTerraceRowFeature extends Feature<NoneFeatureConfiguration> {

    public OrchardEspalierTerraceRowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        boolean alongX = random.nextBoolean();
        int halfLen = 3;
        int ox = origin.getX();
        int oz = origin.getZ();

        int anchorY = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 8);
        if (anchorY == Integer.MIN_VALUE) {
            return false;
        }

        int[] gyTrack = new int[halfLen * 2 + 1];
        for (int i = -halfLen; i <= halfLen; i++) {
            int wx = ox + (alongX ? i : 0);
            int wz = oz + (alongX ? 0 : i);
            int gy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, wx, anchorY, wz, 2, 3);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - anchorY) > 1) {
                return false;
            }
            gyTrack[i + halfLen] = gy;
        }

        BlockState mulch = Biome40FeatureHelper.blightedBarkMulch();
        BlockState mossyStone = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState tuffStone = Blocks.TUFF.defaultBlockState();
        BlockState logY = Biome40FeatureHelper.blightThornLog(Direction.Axis.Y);
        BlockState beam = Biome40FeatureHelper.strippedBlightThornLog(alongX ? Direction.Axis.X : Direction.Axis.Z);
        BlockState leaves = Biome40FeatureHelper.blightThornLeaves();
        BlockState bell = Biome40FeatureHelper.blightBlossomBell();

        for (int i = -halfLen; i <= halfLen; i++) {
            int wx = ox + (alongX ? i : 0);
            int wz = oz + (alongX ? 0 : i);
            int gy = gyTrack[i + halfLen];

            for (int wOff = -1; wOff <= 1; wOff++) {
                int mx = wx + (alongX ? 0 : wOff);
                int mz = wz + (alongX ? wOff : 0);
                int mgy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, mx, gy, mz, 1, 2);
                if (mgy != Integer.MIN_VALUE) {
                    Biome40FeatureHelper.safeSetBlock(level, center, cursor, mx, mgy, mz, mulch);
                    if (wOff != 0 && random.nextInt(5) == 0) {
                        Biome40FeatureHelper.safeSetSoft(level, center, cursor, mx, mgy + 1, mz, bell);
                    }
                }
            }

            if (Math.abs(i) == halfLen) {
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, anchorY + 1, wz, mossyStone);
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, anchorY + 2, wz, tuffStone);
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, anchorY + 3, wz, logY);
            } else if (i == 0) {
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, anchorY + 1, wz, logY);
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, anchorY + 2, wz, logY);
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, anchorY + 3, wz, leaves);
            } else {
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, anchorY + 2, wz, beam);
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, anchorY + 3, wz, leaves);
            }
        }
        return true;
    }
}
