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
 * Biome #22 Feature 7: {@code vaporous_alpine_cloud_collar_shelf}
 * Grounded valley-rim {@code Calcite}, {@code Tuff}, and {@code Basalt Column} cliff brow
 * supporting a pillowy {@code Cloud-Bank Cushion} ({@code cloud_bank_block}) mist-shelf overhang.
 */
public class CloudCollarMistShelfFeature extends Feature<NoneFeatureConfiguration> {

    public CloudCollarMistShelfFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 78 || rawOrigin.getY() >= level.getMaxY() - 14) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        Biome22FeatureHelper.ValleyRimAnchor rim =
                Biome22FeatureHelper.findVerifiedValleyRimAnchor(level, rawOrigin, random, 3);

        int anchorX;
        int anchorY;
        int anchorZ;
        double ux;
        double uz;
        double nx;
        double nz;

        if (rim != null) {
            anchorX = rim.lipX();
            anchorY = rim.lipY();
            anchorZ = rim.lipZ();
            ux = rim.ux();
            uz = rim.uz();
            nx = rim.nx();
            nz = rim.nz();
        } else {
            // Fallback on elevated alpine shoulders (Y >= 96): grounded valley-rim rock buttress + attached cloud shelf
            if (rawOrigin.getY() < 96) {
                return false;
            }
            anchorX = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
            anchorZ = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
            anchorY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, anchorX, rawOrigin.getY(), anchorZ, 4, 5);
            if (anchorY == Integer.MIN_VALUE) {
                return false;
            }
            double ang = random.nextDouble() * (Math.PI * 2.0D);
            ux = Math.cos(ang);
            uz = Math.sin(ang);
            nx = -uz;
            nz = ux;
        }

        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, anchorX, anchorY, anchorZ, 8)) {
            return false;
        }

        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState basaltCol = Biome22FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState cloudBank = Biome22FeatureHelper.cloudBankBlock();
        BlockState blueMossCarpet = Biome22FeatureHelper.blueFrozenMossCarpet();
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();

        int shelfY = anchorY + 4;

        // 1. Grounded Calcite, Tuff & Basalt Column valley-rim rock spine (u = -3..0, w = -3..+3)
        for (int u = -3; u <= 0; u++) {
            for (int w = -3; w <= 3; w++) {
                if (Math.hypot(u, w) > 3.8D) {
                    continue;
                }
                int wx = (int) Math.round(anchorX + ux * u + nx * w);
                int wz = (int) Math.round(anchorZ + uz * u + nz * w);
                if (!Biome22FeatureHelper.canWrite(level, centerChunk, wx, shelfY + 2, wz)) {
                    continue;
                }
                Biome22FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, anchorY, wz, tuff, basaltCol, 12);

                int wallTop = (u <= -2 && Math.abs(w) <= 2) ? (shelfY + 1) : shelfY;
                for (int y = anchorY + 1; y <= wallTop; y++) {
                    BlockState blk;
                    if (y <= anchorY + 2) {
                        blk = (Math.sin(wx * 0.6D + wz * 0.6D) >= 0.0D) ? basaltCol : tuff;
                    } else {
                        blk = (Math.cos(wx * 0.7D - y * 0.4D) >= -0.1D) ? calcite : sinter;
                    }
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, y, wz, blk);
                }
            }
        }

        // 2. Attached 6-connected Cloud-Bank Cushion shelf cantilevering smoothly from the grounded rock spine (u = -2..+2)
        for (int u = -2; u <= 2; u++) {
            for (int w = -3; w <= 3; w++) {
                double ellip = (u / 2.6D) * (u / 2.6D) + (w / 3.2D) * (w / 3.2D);
                if (ellip > 1.0D) {
                    continue;
                }
                int wx = (int) Math.round(anchorX + ux * u + nx * w);
                int wz = (int) Math.round(anchorZ + uz * u + nz * w);
                if (!Biome22FeatureHelper.canWrite(level, centerChunk, wx, shelfY + 2, wz)) {
                    continue;
                }
                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, shelfY, wz, cloudBank);
                if (u <= 0 && ellip <= 0.68D) {
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, shelfY + 1, wz, cloudBank);
                    if (random.nextFloat() < 0.45F) {
                        Biome22FeatureHelper.tryPlaceAlpineFlora(
                                level, centerChunk, cursor, wx, shelfY + 2, wz, blueMossCarpet);
                    }
                }
            }
        }

        // 3. Sheltered flora beneath/beside the mist-shelf
        for (int i = 0; i < 4; i++) {
            int fx = anchorX + random.nextInt(7) - 3;
            int fz = anchorZ + random.nextInt(7) - 3;
            int fy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, anchorY + 1, fz, 3, 5);
            if (fy != Integer.MIN_VALUE) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i % 2 == 0) ? mistBell : fern);
            }
        }

        return true;
    }
}
