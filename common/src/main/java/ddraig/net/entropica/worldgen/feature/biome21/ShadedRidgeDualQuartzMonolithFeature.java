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
 * Biome #21 Feature #2: {@code Geometric Dual-Quartz Monolith Tooth} ({@code 8-16} blocks tall).
 *
 * <p>Builds a tilted dark {@code Deepslate} &amp; {@code entropica:void_quartz_block} prism ribbed with
 * {@code entropica:aegis_quartz_block} seams and internal {@code entropica:budding_void_quartz} hearts,
 * maintaining full 6-connected overlap at every step and rooting deeply into ridge stone (zero floating blocks).
 * Sprouts all 4 stages of Void Quartz growth alongside {@code Aegis Quartz Clusters}.</p>
 */
public class ShadedRidgeDualQuartzMonolithFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeDualQuartzMonolithFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int centerGroundY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 6, 8);
        if (centerGroundY == Integer.MIN_VALUE || centerGroundY + 18 >= level.getMaxY()) {
            return false;
        }

        int toothH = 8 + random.nextInt(8); // 8..15 blocks tall
        int leanSignX = random.nextBoolean() ? 1 : -1;
        int leanSignZ = random.nextBoolean() ? -1 : 1;

        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState buddingVoidQuartz = Biome21FeatureHelper.buddingVoidQuartz();
        BlockState aegisQuartz = Biome21FeatureHelper.aegisQuartzBlock();
        BlockState aegisClusterUp = Biome21FeatureHelper.aegisQuartzCluster(Direction.UP);
        BlockState bellwort = Biome21FeatureHelper.penumbraBellwort();
        BlockState orchid = Biome21FeatureHelper.aegisSpireOrchid();

        // 1. Root every base footprint column deeply into ridge bedrock so leaning steps never overhang air
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > 3) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;
                int gy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerGroundY, wz, 5, 7);
                int rootTop = (gy == Integer.MIN_VALUE) ? centerGroundY : Math.max(gy, centerGroundY);
                Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, rootTop, wz, deepslate, basalt, 10);
            }
        }

        // 2. Stepped 6-connected tilted prism tooth with embedded Budding Void Quartz hearts & Aegis Quartz seams
        int tipX = cx;
        int tipY = centerGroundY + toothH;
        int tipZ = cz;
        int midHeartX = cx;
        int midHeartY = centerGroundY + Math.max(4, toothH / 2);
        int midHeartZ = cz;

        for (int dy = 1; dy <= toothH; dy++) {
            int shiftX = (dy / 4) * leanSignX;
            int shiftZ = (dy / 5) * leanSignZ;
            int span = (dy <= toothH * 0.45) ? 2 : ((dy <= toothH * 0.80) ? 1 : 0);

            for (int dx = -span; dx <= span; dx++) {
                for (int dz = -span; dz <= span; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > span + 1) {
                        continue;
                    }
                    int wx = cx + dx + shiftX;
                    int wz = cz + dz + shiftZ;
                    int wy = centerGroundY + dy;

                    // Ensure base of any shifted lower block is grounded cleanly
                    if (dy <= 4) {
                        Biome21FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, wy - 1, wz, deepslate, basalt, 8);
                    }

                    BlockState blk;
                    if (dx == 0 && dz == 0 && (dy == toothH - 1 || dy == Math.max(3, toothH / 2))) {
                        blk = buddingVoidQuartz;
                        if (dy == Math.max(3, toothH / 2)) {
                            midHeartX = wx;
                            midHeartY = wy;
                            midHeartZ = wz;
                        }
                    } else if (dy >= toothH - 1) {
                        blk = (((dy + dx) & 1) == 0) ? voidQuartz : aegisQuartz;
                    } else if (Math.floorMod(wx - wz + dy, 3) == 0) {
                        blk = aegisQuartz;
                    } else if (((wx + dy) & 1) == 0) {
                        blk = voidQuartz;
                    } else {
                        blk = deepslate;
                    }
                    Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, blk);

                    if (dy == toothH && dx == 0 && dz == 0) {
                        tipX = wx;
                        tipY = wy;
                        tipZ = wz;
                    }
                }
            }
        }

        // 3. Crown tip + directional 4-stage Void Quartz buds & Aegis Quartz Clusters along prism ribs
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, tipX, tipY, tipZ, Direction.UP, 4);
        Direction leanDirX = leanSignX > 0 ? Direction.EAST : Direction.WEST;
        Direction backDirX = leanDirX.getOpposite();
        Direction sideDirZ = leanSignZ > 0 ? Direction.SOUTH : Direction.NORTH;

        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, tipX, tipY - 1, tipZ, leanDirX, 3);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, tipX, tipY - 1, tipZ, sideDirZ, 2);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, midHeartX, midHeartY, midHeartZ, backDirX, 1);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, midHeartX, midHeartY + 1, midHeartZ, Direction.UP, 2);

        // Secondary Aegis Quartz Cluster accent on shoulder step
        int shDy = Math.max(4, toothH - 3);
        int shX = cx + (shDy / 4) * leanSignX + leanSignX;
        int shZ = cz + (shDy / 5) * leanSignZ;
        int shY = centerGroundY + shDy;
        cursor.set(shX, shY, shZ);
        if (Biome21FeatureHelper.canWrite(level, centerChunk, shX, shY + 1, shZ)
                && level.getBlockState(cursor).isFaceSturdy(level, cursor, Direction.UP)) {
            cursor.set(shX, shY + 1, shZ);
            if (level.getBlockState(cursor).isAir()) {
                Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, shX, shY + 1, shZ, aegisClusterUp);
            }
        }

        // Base cliff flora
        int fgY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + 2, centerGroundY, cz + 2, 4, 4);
        if (fgY != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, cx + 2, fgY + 1, cz + 2, bellwort);
        }
        int ogY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx - 2, centerGroundY, cz + 2, 4, 4);
        if (ogY != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, cx - 2, ogY + 1, cz + 2, orchid);
        }

        return true;
    }
}
