package ddraig.net.entropica.worldgen.feature.biome44;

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

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #44 Feature #7: Updraft Bluff Vent ({@code storm_swept_plains_updraft_vent}).
 * Sculpts a natural {@link Blocks#ANDESITE} and {@code wind_sheared_fulgurite} wind-vent
 * pocket cradling 1 central {@code entropica:zephyr_updraft_grate} flush with the bluff top
 * plus 1-2 {@code zephyr_glass_grass} tufts on the grassy bluff rim.
 */
public class StormPlainsUpdraftBluffVentFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsUpdraftBluffVentFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int baseY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 10 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int gy = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox + dx, baseY, oz + dz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                    return false;
                }
            }
        }

        int bluffTopY = baseY + 1 + random.nextInt(2); // 1..2 blocks high bluff top
        for (int dy = 1; dy <= 7; dy++) {
            cursor.set(ox, bluffTopY + dy, oz);
            if (!Biome44FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState windSheared = Biome44FeatureHelper.windShearedFulgurite();
        BlockState overgrown = Biome44FeatureHelper.overgrownStone();
        BlockState grate = Biome44FeatureHelper.zephyrUpdraftGrate();
        BlockState air = Blocks.AIR.defaultBlockState();

        List<int[]> grassShoulderSpots = new ArrayList<>();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 5) {
                    continue;
                }
                int wx = ox + dx;
                int wz = oz + dz;

                if (dx == 0 && dz == 0) {
                    // Ducted wind-sheared fulgurite throat beneath 1 central Zephyr Updraft Grate flush with bluffTopY
                    Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, bluffTopY - 1, wz, andesite, windSheared, 4);
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, bluffTopY, wz, grate);
                    for (int clearDy = 1; clearDy <= 5; clearDy++) {
                        Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, bluffTopY + clearDy, wz, air);
                    }
                } else if (distSq == 1) {
                    // Inner cardinal bluff lip around the central grate: Andesite & Wind-Sheared Fulgurite flush with bluffTopY
                    BlockState collarTop = (dx == 0 ? random.nextBoolean() : (dx + dz) != 0) ? windSheared : andesite;
                    Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, bluffTopY, wz, andesite, andesite, 4);
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, bluffTopY, wz, collarTop);
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, bluffTopY + 1, wz, air);
                } else {
                    // Outer bluff shoulder stepping down 1 block with overgrown_stone turf pockets for Zephyr-Glass Grass
                    int shoulderY = bluffTopY - 1;
                    boolean grassyShoulder = (distSq == 2) || random.nextBoolean();
                    BlockState cap = grassyShoulder ? overgrown : andesite;
                    Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, shoulderY, wz, andesite, cap, 3);
                    Biome44FeatureHelper.safeSetBlock(level, center, cursor, wx, shoulderY + 1, wz, air);
                    if (grassyShoulder) {
                        grassShoulderSpots.add(new int[]{wx, shoulderY + 1, wz});
                    }
                }
            }
        }

        // Guarantee at least 2 wind-sheared fulgurite blocks on the cardinal lip
        Biome44FeatureHelper.safeSetBlock(level, center, cursor, ox + 1, bluffTopY, oz, windSheared);
        Biome44FeatureHelper.safeSetBlock(level, center, cursor, ox, bluffTopY, oz - 1, andesite);

        // Place 1-2 Zephyr-Glass Grass tufts around the bluff vent shoulders
        int targetTufts = 1 + random.nextInt(2); // 1..2
        int placedTufts = 0;
        if (!grassShoulderSpots.isEmpty()) {
            int start = random.nextInt(grassShoulderSpots.size());
            int step = Math.max(1, grassShoulderSpots.size() / (targetTufts + 1));
            for (int i = 0; i < grassShoulderSpots.size() && placedTufts < targetTufts; i++) {
                int[] spot = grassShoulderSpots.get((start + i * step) % grassShoulderSpots.size());
                if (Biome44FeatureHelper.tryPlaceZephyrGlassGrass(level, center, cursor, spot[0], spot[1], spot[2])) {
                    placedTufts++;
                }
            }
        }

        return true;
    }
}
