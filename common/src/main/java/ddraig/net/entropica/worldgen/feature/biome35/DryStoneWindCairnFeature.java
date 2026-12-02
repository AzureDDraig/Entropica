package ddraig.net.entropica.worldgen.feature.biome35;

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

/**
 * Biome #35 Feature #11: Dry-Stone Alpine Wind Cairn ({@code aura_alpine_dry_stone_wind_cairn}).
 * Unmortared mountaineer trail cairn of full-cube Calcite, Diorite, Andesite, Aegis-Plated Stone,
 * and Zephyr Ice crowned with a glowing Aegis Quartz capstone (0 fences, 0 walls, 0 lanterns!).
 */
public class DryStoneWindCairnFeature extends Feature<NoneFeatureConfiguration> {

    public DryStoneWindCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseGy == Integer.MIN_VALUE || baseGy + 8 >= level.getMaxY() - 2) {
            return false;
        }
        if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox - 3, oz - 3)
                || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox + 3, oz + 3)) {
            return false;
        }

        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState aegisStone = AuraAlpineFeatureHelper.aegisPlatedStone();
        BlockState zephyrIce = AuraAlpineFeatureHelper.zephyrIce();
        BlockState aegisQuartz = AuraAlpineFeatureHelper.aegisQuartzBlock();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextBoolean()) {
                    continue;
                }
                int x = ox + dx;
                int z = oz + dz;
                int gy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 2, 3);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }
                AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, x, gy, z, andesite, coarseDirt, 3);
                BlockState apron = (dx == 0 && dz == 0) ? aegisStone
                        : (((dx + dz) & 1) == 0 ? calcite : diorite);
                AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, baseGy + 1, z, apron);
            }
        }

        int h = 4 + random.nextInt(2);
        AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + 2, oz, calcite);
        AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + 3, oz, aegisStone);
        if (h >= 5) {
            AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + 4, oz, zephyrIce);
        }
        AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + h, oz, aegisQuartz);
        AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + h + 1, oz,
                AuraAlpineFeatureHelper.aegisQuartzCluster(Direction.UP));

        AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, ox + 2, baseGy + 1, oz, "alpine_edelweiss");
        AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, ox - 2, baseGy + 1, oz, "aura_wind_bell");
        return true;
    }
}
