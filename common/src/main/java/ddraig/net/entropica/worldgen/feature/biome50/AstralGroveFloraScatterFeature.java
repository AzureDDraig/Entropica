package ddraig.net.entropica.worldgen.feature.biome50;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #50 Feature #12 (Option 0 Flora Scatter): {@code astral_grove_flora_scatter}.
 * <p>
 * Scatters the locked {@code Option 0} existing Astral &amp; Overgrowth blooms across the
 * {@code Star-Sparkle Grass Block} and {@code Auroral Feather-Moss} floor:
 * {@code Stardust Bell}, {@code Astral Lupine}, {@code Silver-Star Fern}, and {@code Stardust Aloe}.
 */
public class AstralGroveFloraScatterFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveFloraScatterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveFloraScatterFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        RandomSource random = context.random();

        int placed = 0;
        int attempts = 14 + random.nextInt(8);
        for (int i = 0; i < attempts; i++) {
            int dx = random.nextInt(11) - 5;
            int dz = random.nextInt(11) - 5;
            int wx = origin.getX() + dx;
            int wz = origin.getZ() + dz;
            int gy = Biome50FeatureHelper.findGroveGroundY(level, wx, wz);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }
            BlockPos plantPos = new BlockPos(wx, gy + 1, wz);
            if (!level.getBlockState(plantPos).isAir()) {
                continue;
            }
            int roll = random.nextInt(100);
            BlockState plant = roll < 34
                    ? Biome50FeatureHelper.stardustBell()
                    : (roll < 64
                        ? Biome50FeatureHelper.astralLupine()
                        : (roll < 86 ? Biome50FeatureHelper.silverStarFern() : Biome50FeatureHelper.stardustAloe()));
            Biome50FeatureHelper.placePlantSafe(level, center, plantPos, plant);
            if (!level.getBlockState(plantPos).isAir()) {
                placed++;
            }
        }
        return placed > 0;
    }
}
