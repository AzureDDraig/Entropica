package ddraig.net.entropica.worldgen.feature.biome38;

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

import java.util.HashSet;
import java.util.Set;

/**
 * Biome #38 Feature #9: Lantern-Cap Fairy-Ring Glade ({@code whispering_grove_lantern_cap_fairy_ring_glade}).
 * Forms a circular radius 3-4 fairy ring of alternating {@code abyssal_lantern_cap_mushroom},
 * {@code verdant_parasol_mushroom}, and {@code hush_bell_lily} encircling a central
 * {@code whispering_moss} cushion.
 */
public class LanternCapFairyRingGladeFeature extends Feature<NoneFeatureConfiguration> {

    private static final String[] RING_SPECIES = {
            "abyssal_lantern_cap_mushroom",
            "verdant_parasol_mushroom",
            "hush_bell_lily"
    };

    public LanternCapFairyRingGladeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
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
        if (!Biome38FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome38FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int centerY = Biome38FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        int ringRadius = 3 + random.nextInt(2); // 3..4

        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();

        // Central whispering_moss cushion
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 4) {
                    continue;
                }
                int cy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, centerY, oz + dz, 2, 3);
                if (cy != Integer.MIN_VALUE && Math.abs(cy - centerY) <= 2) {
                    BlockState cushion = (distSq <= 1 || random.nextInt(3) != 0) ? whisperMoss : vanillaMoss;
                    Biome38FeatureHelper.fillFoundationDown(level, center, cursor, ox + dx, cy, oz + dz, rootStone, cushion, 2);
                }
            }
        }

        // Central whispering_moss heart with a single hush_bell_lily bloom
        Biome38FeatureHelper.safeSetBlock(level, center, cursor, ox, centerY, oz, whisperMoss);
        Biome38FeatureHelper.tryPlaceGroveFloraDirect(level, center, cursor, random, ox, centerY + 1, oz, "hush_bell_lily");

        // Circular radius 3-4 fairy ring alternating the three signature grove flora
        int pointCount = (ringRadius == 3) ? 9 : 12;
        double phase = random.nextDouble() * Math.PI * 2.0D;
        Set<Long> visitedRing = new HashSet<>();
        int ringPlaced = 0;

        for (int k = 0; k < pointCount; k++) {
            double angle = phase + (2.0D * Math.PI * k) / pointCount;
            int rx = (int) Math.round(Math.cos(angle) * ringRadius);
            int rz = (int) Math.round(Math.sin(angle) * ringRadius);
            long key = (((long) rx) << 32) ^ (rz & 0xFFFFFFFFL);
            if (!visitedRing.add(key)) {
                continue;
            }

            int wx = ox + rx;
            int wz = oz + rz;
            int ry = Biome38FeatureHelper.findGroundYNear(level, center, cursor, wx, centerY, wz, 2, 3);
            if (ry == Integer.MIN_VALUE || Math.abs(ry - centerY) > 2) {
                continue;
            }

            BlockState ringPad = (k % 3 == 0) ? rootStone : whisperMoss;
            Biome38FeatureHelper.fillFoundationDown(level, center, cursor, wx, ry, wz, rootStone, ringPad, 2);

            String species = RING_SPECIES[ringPlaced % RING_SPECIES.length];
            if (Biome38FeatureHelper.tryPlaceGroveFloraDirect(level, center, cursor, random, wx, ry + 1, wz, species)) {
                ringPlaced++;
            }
        }

        return ringPlaced > 0;
    }
}
