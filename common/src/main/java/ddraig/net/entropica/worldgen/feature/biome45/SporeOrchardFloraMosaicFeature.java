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
 * Biome #45 Feature #12: Spore Orchard Flora Mosaic ({@code spore_orchard_flora_mosaic}).
 *
 * <p>Sparse, open, walkable ({@code ~1/6} ground density, {@code 5-9} plants across an {@code 11x11}
 * patch with minimum {@code 2}-block spacing) mix of existing Spore flora:
 * {@code spore_burst_puffball}, {@code yellow_spore_pod}, {@code verdant_parasol_mushroom},
 * {@code brown_mushroom}, {@code red_mushroom}, {@code short_grass}, {@code fern}, and rare
 * ({@code 1-in-12}) {@code spore_cannon_puffball}.
 */
public class SporeOrchardFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardFloraMosaicFeature() {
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
        int baseY = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }

        int targetPlants = 5 + random.nextInt(5); // 5..9 plants across 11x11 patch (-5..5)
        List<BlockPos> placedPositions = new ArrayList<>(targetPlants);
        boolean placedCannon = false;

        for (int attempt = 0; attempt < 42 && placedPositions.size() < targetPlants; attempt++) {
            int dx = random.nextInt(11) - 5; // -5..5 (11x11)
            int dz = random.nextInt(11) - 5;
            int px = ox + dx;
            int pz = oz + dz;

            if (!Biome45FeatureHelper.isWithinWriteWindow(center, px, pz)) {
                continue;
            }
            if (!respectsTwoBlockSpacing(placedPositions, px, pz)) {
                continue;
            }

            int gy = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, px, baseY, pz, 3, 4);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            boolean spawnRareCannon = !placedCannon && random.nextInt(12) == 0;
            BlockState plant = spawnRareCannon
                    ? Biome45FeatureHelper.sporeCannonPuffball()
                    : pickMosaicFlora(random);

            if (Biome45FeatureHelper.tryPlaceOrchardFlora(level, center, cursor, px, gy + 1, pz, plant)) {
                placedPositions.add(new BlockPos(px, gy + 1, pz));
                if (spawnRareCannon) {
                    placedCannon = true;
                }
            }
        }

        // Deterministic grid fallback if random probes hit obstacles so headless tests always place >= 1 plant
        if (placedPositions.isEmpty()) {
            int[][] fallbackOffsets = {{0, 0}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}};
            for (int[] off : fallbackOffsets) {
                int px = ox + off[0];
                int pz = oz + off[1];
                if (!Biome45FeatureHelper.isWithinWriteWindow(center, px, pz)
                        || !respectsTwoBlockSpacing(placedPositions, px, pz)) {
                    continue;
                }
                int gy = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, px, baseY, pz, 3, 4);
                if (gy != Integer.MIN_VALUE && Biome45FeatureHelper.tryPlaceOrchardFlora(
                        level, center, cursor, px, gy + 1, pz, pickMosaicFlora(random))) {
                    placedPositions.add(new BlockPos(px, gy + 1, pz));
                }
            }
        }

        return !placedPositions.isEmpty();
    }

    private static boolean respectsTwoBlockSpacing(List<BlockPos> placed, int px, int pz) {
        for (BlockPos existing : placed) {
            int ddx = px - existing.getX();
            int ddz = pz - existing.getZ();
            if (ddx * ddx + ddz * ddz < 4) {
                return false;
            }
        }
        return true;
    }

    private static BlockState pickMosaicFlora(RandomSource random) {
        return switch (random.nextInt(10)) {
            case 0, 1 -> Biome45FeatureHelper.sporeBurstPuffball();
            case 2, 3 -> Biome45FeatureHelper.yellowSporePod();
            case 4, 5 -> Biome45FeatureHelper.verdantParasolMushroom();
            case 6 -> Blocks.BROWN_MUSHROOM.defaultBlockState();
            case 7 -> Blocks.RED_MUSHROOM.defaultBlockState();
            case 8 -> Blocks.SHORT_GRASS.defaultBlockState();
            default -> Blocks.FERN.defaultBlockState();
        };
    }
}
