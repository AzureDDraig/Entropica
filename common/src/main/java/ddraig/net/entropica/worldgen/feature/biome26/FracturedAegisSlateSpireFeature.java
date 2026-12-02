package ddraig.net.entropica.worldgen.feature.biome26;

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
 * Biome #26 Feature 2: {@code void_cracked_alpine_aegis_spire}
 * {@code 14–22} block split alpine spire composed of {@code Deepslate}, {@code aegis_plated_stone},
 * {@code void_stone}, and inward-facing {@code void_crystal_cluster}s along the central fracture cleft.
 */
public class FracturedAegisSlateSpireFeature extends Feature<NoneFeatureConfiguration> {

    public FracturedAegisSlateSpireFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 56 || rawOrigin.getY() >= level.getMaxY() - 26) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 6);
        if (gy == Integer.MIN_VALUE
                || Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, gy, cz, 10)) {
            return false;
        }

        int spireHeight = 14 + random.nextInt(9); // 14..22 blocks tall
        int secondaryHeight = spireHeight - (2 + random.nextInt(3));
        Direction splitDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction perpDir = splitDir.getClockWise();

        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState aegisStone = Biome26FeatureHelper.aegisPlatedStone();
        BlockState voidStone = Biome26FeatureHelper.voidStone();

        // Anchor foundation skirt into mountain slope
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz <= 10) {
                    int bGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + dx, gy, cz + dz, 3, 5);
                    if (bGy != Integer.MIN_VALUE) {
                        BlockState cap = ((dx + dz) & 1) == 0 ? voidStone : aegisStone;
                        Biome26FeatureHelper.fillNaturalFoundationDown(
                                level, centerChunk, cursor, cx + dx, bGy, cz + dz, cobbledDeep, cap, 5);
                    }
                }
            }
        }

        // Build twin split prongs separated along splitDir above h = 3
        for (int prong = -1; prong <= 1; prong += 2) {
            int maxH = (prong < 0) ? spireHeight : secondaryHeight;
            for (int h = 0; h < maxH; h++) {
                double progress = (double) h / (double) maxH;
                double spread = (h < 3) ? 0.8D : (1.15D + progress * 0.95D);
                double px = cx + splitDir.getStepX() * prong * spread;
                double pz = cz + splitDir.getStepZ() * prong * spread;
                double radius = Math.max(0.55D, (1.0D - progress) * 2.15D);

                int rCeil = Mth.ceil(radius + 0.5D);
                for (int ox = -rCeil; ox <= rCeil; ox++) {
                    for (int oz = -rCeil; oz <= rCeil; oz++) {
                        int wx = Mth.floor(px) + ox;
                        int wz = Mth.floor(pz) + oz;
                        double dist = Math.hypot((wx + 0.5D) - px, (wz + 0.5D) - pz);
                        if (dist > radius) {
                            continue;
                        }
                        // Keep the central fracture plane cleanly split above h = 3
                        double cleftProj = (wx - cx) * splitDir.getStepX() + (wz - cz) * splitDir.getStepZ();
                        if (h >= 3 && Math.abs(cleftProj) < 0.65D) {
                            continue;
                        }

                        int roll = Math.floorMod(wx * 19 + h * 31 + wz * 13, 10);
                        BlockState mat = (roll < 4) ? aegisStone : ((roll < 7) ? voidStone : deepslate);
                        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + 1 + h, wz, mat);
                    }
                }

                // Line the inner split cleft with void_crystal_cluster prisms
                if (h >= 4 && h <= maxH - 3 && (h % 3 == 1)) {
                    Direction inward = (prong < 0) ? splitDir : splitDir.getOpposite();
                    int cxPos = Mth.floor(px) + inward.getStepX();
                    int czPos = Mth.floor(pz) + inward.getStepZ();
                    Biome26FeatureHelper.tryPlaceCrystalCluster(
                            level, centerChunk, cursor, cxPos, gy + 1 + h, czPos, inward, false);
                }
            }

            // Crown tip crystal
            int tipX = Mth.floor(cx + splitDir.getStepX() * prong * 2.0D);
            int tipZ = Mth.floor(cz + splitDir.getStepZ() * prong * 2.0D);
            Biome26FeatureHelper.tryPlaceCrystalCluster(
                    level, centerChunk, cursor, tipX, gy + 1 + maxH, tipZ, Direction.UP, false);
        }

        // Flanking basal crystal cluster
        Biome26FeatureHelper.tryPlaceCrystalCluster(
                level, centerChunk, cursor,
                cx + perpDir.getStepX() * 2, gy + 2, cz + perpDir.getStepZ() * 2,
                perpDir, false);

        return true;
    }
}
