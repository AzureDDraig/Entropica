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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Biome #45 Feature #7: Mycelial Mushroom Fairy Ring ({@code spore_orchard_fairy_ring}).
 *
 * <p>{@code 5-7} block diameter natural mushroom fairy ring of {@code mycelial_taiga_loam} &amp;
 * {@code vitae_moss} soil patches crowned with {@code 5-8} alternating
 * {@code verdant_parasol_mushroom}, {@code yellow_spore_pod}, {@code spore_burst_puffball},
 * and {@code red_mushroom} around a mossy central {@code overgrown_stone} stone.
 */
public class SporeOrchardFairyRingFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardFairyRingFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardFairyRingFeature() {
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
        if (!Biome45FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome45FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int centerGroundY = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (centerGroundY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState overgrown = Biome45FeatureHelper.overgrownStone();
        BlockState loam = Biome45FeatureHelper.mycelialTaigaLoam();
        BlockState vitaeMoss = Biome45FeatureHelper.vitaeMoss();

        // Central mossy overgrown_stone stone nestled in a small vitae_moss & loam cushion
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextBoolean()) {
                    continue;
                }
                int gy = Biome45FeatureHelper.findOrchardGroundYNear(
                        level, center, cursor, ox + dx, centerGroundY, oz + dz, 1, 2);
                if (gy != Integer.MIN_VALUE && Math.abs(gy - centerGroundY) <= 1) {
                    BlockState soil = (dx == 0 && dz == 0) ? overgrown : (random.nextBoolean() ? vitaeMoss : loam);
                    Biome45FeatureHelper.fillFoundationDown(level, center, cursor, ox + dx, gy, oz + dz, overgrown, soil, 2);
                }
            }
        }
        Biome45FeatureHelper.safeSetSoft(level, center, cursor, ox, centerGroundY + 1, oz, overgrown);
        if (random.nextBoolean()) {
            Biome45FeatureHelper.safeSetSoft(
                    level, center, cursor, ox, centerGroundY + 2, oz, Blocks.MOSS_CARPET.defaultBlockState());
        }

        // 5-7 block diameter ring (radius 2.2 .. 3.1)
        double radius = 2.25D + random.nextDouble() * 0.85D;
        int ringSamples = 14;
        double startAngle = random.nextDouble() * Math.PI * 2.0D;

        List<BlockPos> validRingSpots = new ArrayList<>(12);
        Set<Long> visitedRingCols = new HashSet<>(16);

        for (int i = 0; i < ringSamples; i++) {
            double theta = startAngle + (Math.PI * 2.0D * i) / ringSamples;
            int rx = ox + (int) Math.round(Math.cos(theta) * radius);
            int rz = oz + (int) Math.round(Math.sin(theta) * radius);
            if (rx == ox && rz == oz) {
                continue;
            }
            long colKey = (((long) rx) << 32) ^ (rz & 0xFFFFFFFFL);
            if (!visitedRingCols.add(colKey)) {
                continue;
            }
            int gy = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, rx, centerGroundY, rz, 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - centerGroundY) > 2) {
                continue;
            }
            BlockState patchSoil = ((i & 1) == 0) ? loam : vitaeMoss;
            Biome45FeatureHelper.fillFoundationDown(level, center, cursor, rx, gy, rz, overgrown, patchSoil, 2);
            validRingSpots.add(new BlockPos(rx, gy + 1, rz));
        }

        if (validRingSpots.size() < 5) {
            return true;
        }

        // Crown ring with 5-8 alternating mushrooms and spore pods
        int targetCount = Math.min(validRingSpots.size(), 5 + random.nextInt(4)); // 5..8
        int placed = 0;
        for (int k = 0; k < targetCount; k++) {
            int idx = (k * validRingSpots.size()) / targetCount;
            BlockPos spot = validRingSpots.get(idx);
            BlockState mushroom = switch (k & 3) {
                case 0 -> Biome45FeatureHelper.verdantParasolMushroom();
                case 1 -> Biome45FeatureHelper.yellowSporePod();
                case 2 -> Biome45FeatureHelper.sporeBurstPuffball();
                default -> Blocks.RED_MUSHROOM.defaultBlockState();
            };
            if (Biome45FeatureHelper.tryPlaceOrchardFlora(
                    level, center, cursor, spot.getX(), spot.getY(), spot.getZ(), mushroom)) {
                placed++;
            }
        }

        // Top up to >= 5 ring mushrooms if any sampled cell had an obstruction
        for (int i = 0; i < validRingSpots.size() && placed < 5; i++) {
            BlockPos spot = validRingSpots.get(i);
            BlockState mushroom = ((i & 1) == 0)
                    ? Biome45FeatureHelper.verdantParasolMushroom()
                    : Biome45FeatureHelper.sporeBurstPuffball();
            if (Biome45FeatureHelper.tryPlaceOrchardFlora(
                    level, center, cursor, spot.getX(), spot.getY(), spot.getZ(), mushroom)) {
                placed++;
            }
        }

        return true;
    }
}
