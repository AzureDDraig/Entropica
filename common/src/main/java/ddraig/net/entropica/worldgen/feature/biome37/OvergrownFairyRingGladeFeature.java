package ddraig.net.entropica.worldgen.feature.biome37;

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
 * Biome #37 Feature #6: Overgrown Fairy-Ring Glade ({@code mossy_meadow_overgrown_fairy_ring_glade}).
 * Forms a circular radius 3-4 fairy ring of alternating {@code verdant_parasol_mushroom} and
 * {@code vitae_orchid} encircling a central {@code vitae_moss} cushion and glowing {@code shimmerpetal} heart.
 */
public class OvergrownFairyRingGladeFeature extends Feature<NoneFeatureConfiguration> {

    public OvergrownFairyRingGladeFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int centerY = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        int ringRadius = 3 + random.nextInt(2); // 3..4

        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();

        // Central vitae_moss cushion
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 4) {
                    continue;
                }
                int cy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, centerY, oz + dz, 2, 3);
                if (cy != Integer.MIN_VALUE && Math.abs(cy - centerY) <= 2) {
                    BlockState cushion = (distSq <= 1 || random.nextInt(3) != 0) ? vitaeMoss : vanillaMoss;
                    Biome37FeatureHelper.fillFoundationDown(level, center, cursor, ox + dx, cy, oz + dz, overgrown, cushion, 2);
                }
            }
        }

        // Luminous shimmerpetal heart at the center of the glade
        Biome37FeatureHelper.safeSetBlock(level, center, cursor, ox, centerY, oz, vitaeMoss);
        Biome37FeatureHelper.tryPlaceMeadowFloraDirect(level, center, cursor, random, ox, centerY + 1, oz, "shimmerpetal");

        // Circular fairy ring (alternating verdant_parasol_mushroom and vitae_orchid)
        int pointCount = (ringRadius == 3) ? 8 : 10;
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
            int ry = Biome37FeatureHelper.findGroundYNear(level, center, cursor, wx, centerY, wz, 2, 3);
            if (ry == Integer.MIN_VALUE || Math.abs(ry - centerY) > 2) {
                continue;
            }

            BlockState ringPad = (k % 3 == 0) ? overgrown : vitaeMoss;
            Biome37FeatureHelper.fillFoundationDown(level, center, cursor, wx, ry, wz, overgrown, ringPad, 2);

            String ringSpecies = ((ringPlaced & 1) == 0) ? "verdant_parasol_mushroom" : "vitae_orchid";
            if (Biome37FeatureHelper.tryPlaceMeadowFloraDirect(level, center, cursor, random, wx, ry + 1, wz, ringSpecies)) {
                ringPlaced++;
            }
        }

        return ringPlaced > 0;
    }
}
