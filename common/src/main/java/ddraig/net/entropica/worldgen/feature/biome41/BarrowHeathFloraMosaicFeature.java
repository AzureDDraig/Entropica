package ddraig.net.entropica.worldgen.feature.biome41;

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

/**
 * Biome #41 Feature #12: {@code Cairn Bell-Heather Mosaic} ({@code entropica:barrow_heath_flora_mosaic}).
 * Sweeping moorland drifts of {@code Cairn Bell-Heather}, {@code Boreal Heather}, {@code Grave-Moss},
 * and {@code Fern} across {@code Barrow Heath Turf} and {@code Barrow Moss} (0 Asphodel, 0 Lichen).
 */
public class BarrowHeathFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public BarrowHeathFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int baseY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, cx, origin.getY(), cz, 6, 12);
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState cairnHeather = Biome41FeatureHelper.cairnBellHeather();
        BlockState borealHeather = Biome41FeatureHelper.borealHeather();
        BlockState graveMoss = Biome41FeatureHelper.graveMoss();
        BlockState fern = Blocks.FERN.defaultBlockState();
        BlockState shortGrass = Blocks.SHORT_GRASS.defaultBlockState();

        int placed = 0;
        for (int i = 0; i < 24; i++) {
            int dx = random.nextInt(9) - 4;
            int dz = random.nextInt(9) - 4;
            if (dx * dx + dz * dz > 20) continue;
            int x = cx + dx;
            int z = cz + dz;
            int gY = Biome41FeatureHelper.findGroundYNear(level, center, cursor, x, baseY, z, 3, 4);
            if (gY == Integer.MIN_VALUE) continue;

            cursor.set(x, gY, z);
            if (!Biome41FeatureHelper.isHeathFloraSoil(level.getBlockState(cursor))) {
                continue;
            }
            BlockPos above = new BlockPos(x, gY + 1, z);
            if (!level.getBlockState(above).isAir()) {
                continue;
            }

            int roll = random.nextInt(10);
            BlockState plant = roll < 5 ? cairnHeather
                    : (roll < 7 ? borealHeather
                    : (roll == 7 ? graveMoss
                    : (roll == 8 ? fern : shortGrass)));
            if (Biome41FeatureHelper.safeSetBlock(level, center, above, plant)) {
                placed++;
            }
        }
        return placed > 0;
    }
}
