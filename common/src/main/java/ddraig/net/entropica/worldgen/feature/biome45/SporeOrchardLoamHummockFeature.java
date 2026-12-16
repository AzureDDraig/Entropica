package ddraig.net.entropica.worldgen.feature.biome45;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #45 Feature #9: Mycelial Loam Hummock ({@code spore_orchard_loam_hummock}).
 *
 * <p>Rich {@code 4x4} to {@code 5x5} {@code mycelial_taiga_loam} &amp; {@code moss_block}
 * compost mound accented with {@code 1-2} {@code spore_burst_puffball} and {@code yellow_spore_pod}.
 */
public class SporeOrchardLoamHummockFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardLoamHummockFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardLoamHummockFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        boolean fiveByFive = random.nextBoolean();
        int minOff = fiveByFive ? -2 : -1;
        int maxOff = 2; // 5x5 (-2..2) or 4x4 (-1..2)

        if (!Biome45FeatureHelper.isWithinWriteWindow(center, ox + minOff - 1, oz + minOff - 1)
                || !Biome45FeatureHelper.isWithinWriteWindow(center, ox + maxOff + 1, oz + maxOff + 1)) {
            return false;
        }

        int baseY = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState loam = Biome45FeatureHelper.mycelialTaigaLoam();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState overgrown = Biome45FeatureHelper.overgrownStone();

        double centerShift = fiveByFive ? 0.0D : 0.5D;
        double outerRadSq = fiveByFive ? 5.6D : 3.6D;
        double moundCrestSq = fiveByFive ? 2.1D : 1.35D;

        List<BlockPos> topSpots = new ArrayList<>(16);

        for (int dx = minOff; dx <= maxOff; dx++) {
            for (int dz = minOff; dz <= maxOff; dz++) {
                double distSq = Math.pow(dx - centerShift, 2) + Math.pow(dz - centerShift, 2);
                if (distSq > outerRadSq) {
                    continue;
                }
                int px = ox + dx;
                int pz = oz + dz;
                int localG = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, px, baseY, pz, 2, 2);
                if (localG == Integer.MIN_VALUE || Math.abs(localG - baseY) > 2) {
                    continue;
                }

                BlockState topMat = (random.nextInt(5) < 3) ? loam : moss;
                if (distSq <= moundCrestSq) {
                    int crestY = Math.max(localG, baseY) + 1;
                    Biome45FeatureHelper.fillFoundationDown(level, center, cursor, px, crestY, pz, podzol, topMat, 3);
                    topSpots.add(new BlockPos(px, crestY + 1, pz));
                } else {
                    Biome45FeatureHelper.fillFoundationDown(level, center, cursor, px, localG, pz, overgrown, topMat, 2);
                    topSpots.add(new BlockPos(px, localG + 1, pz));
                }
            }
        }

        if (topSpots.isEmpty()) {
            return false;
        }

        // Accent with 1-2 spore_burst_puffball and 1-2 yellow_spore_pod
        int puffTarget = 1 + random.nextInt(2);
        int podTarget = 1 + random.nextInt(2);
        int puffsPlaced = 0;
        int podsPlaced = 0;

        int startIdx = random.nextInt(topSpots.size());
        for (int i = 0; i < topSpots.size() && (puffsPlaced < puffTarget || podsPlaced < podTarget); i++) {
            BlockPos spot = topSpots.get((startIdx + i * 3) % topSpots.size());
            if (puffsPlaced < puffTarget) {
                if (Biome45FeatureHelper.tryPlaceOrchardFlora(
                        level, center, cursor, spot.getX(), spot.getY(), spot.getZ(),
                        Biome45FeatureHelper.sporeBurstPuffball())) {
                    puffsPlaced++;
                    continue;
                }
            }
            if (podsPlaced < podTarget) {
                if (Biome45FeatureHelper.tryPlaceOrchardFlora(
                        level, center, cursor, spot.getX(), spot.getY(), spot.getZ(),
                        Biome45FeatureHelper.yellowSporePod())) {
                    podsPlaced++;
                }
            }
        }

        return true;
    }
}
