package ddraig.net.entropica.worldgen.feature.biome49;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #49 Feature #12: Canonical Crimson Orchard Flora Scatter ({@code crimson_orchard_flora_scatter}).
 * Scatters {@code Sanguine Lilies} on calm water, {@code Red Algae} on {@code Sanguine Stone},
 * {@code Blood-Root Succulents} on {@code Red Clay Sand}, and {@code Sanguine Chalice-Blooms} &amp;
 * {@code Crimson Vein-Ferns} across {@code Sinew-Blade Turf}.
 */
public class CrimsonOrchardFloraScatterFeature extends Feature<NoneFeatureConfiguration> {

    public CrimsonOrchardFloraScatterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public CrimsonOrchardFloraScatterFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int placed = 0;
        for (int i = 0; i < 14; i++) {
            int wx = origin.getX() + random.nextInt(9) - 4;
            int wz = origin.getZ() + random.nextInt(9) - 4;
            if (!Biome46FeatureHelper.isWithinWriteWindow(center, wx, wz)) {
                continue;
            }
            for (int dy = 3; dy >= -4; dy--) {
                int wy = origin.getY() + dy;
                if (wy <= level.getMinY() + 2 || wy >= level.getMaxY() - 3) {
                    continue;
                }
                cursor.set(wx, wy, wz);
                BlockState below = level.getBlockState(cursor);
                BlockPos plantPos = new BlockPos(wx, wy + 1, wz);
                if (!level.getBlockState(plantPos).isAir()) {
                    continue;
                }

                // Floating Sanguine Lilies on calm water pools
                if (below.getFluidState().is(FluidTags.WATER)) {
                    BlockState lily = Biome49FeatureHelper.sanguineLily();
                    if (lily.canSurvive(level, plantPos) && Biome49FeatureHelper.setBlockSafe(level, center, plantPos, lily)) {
                        placed++;
                    }
                    break;
                }

                if (!Biome49FeatureHelper.isOrchardGroundOrStone(below)) {
                    continue;
                }
                String belowPath = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
                BlockState chosen;
                if ("sanguine_stone".equals(belowPath)) {
                    chosen = Biome49FeatureHelper.redAlgae(false);
                } else if ("red_clay_sand".equals(belowPath)) {
                    chosen = Biome49FeatureHelper.bloodRootSucculent();
                } else {
                    int roll = random.nextInt(10);
                    if (roll < 4) {
                        chosen = Biome49FeatureHelper.crimsonVeinFern();
                    } else if (roll < 7) {
                        chosen = Biome49FeatureHelper.sanguineChaliceBloom();
                    } else if (roll < 9) {
                        chosen = Biome49FeatureHelper.bloodRootSucculent();
                    } else {
                        chosen = Biome49FeatureHelper.bloodTendrilBramble(Direction.UP);
                    }
                }
                if (chosen.canSurvive(level, plantPos) && Biome49FeatureHelper.setBlockSafe(level, center, plantPos, chosen)) {
                    placed++;
                }
                break;
            }
        }
        return placed > 0;
    }
}
