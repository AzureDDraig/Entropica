package ddraig.net.entropica.worldgen.feature.biome35;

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
 * Biome #35 Feature #8: Meltwater Sky Tarn ({@code aura_alpine_meltwater_sky_tarn}).
 * Sealed alpine cirque basin of crystal-clear meltwater rimmed by full-cube Calcite, Aegis-Plated Stone,
 * Zephyr Ice melt shelves, and vanilla grass banks with Aura-Drift Sedge and Aura Wind-Bells.
 */
public class MeltwaterSkyTarnFeature extends Feature<NoneFeatureConfiguration> {

    public MeltwaterSkyTarnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int rad = 4;
        if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox - rad - 1, oz - rad - 1)
                || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox + rad + 1, oz + rad + 1)) {
            return false;
        }

        int minGy = Integer.MAX_VALUE;
        int maxGy = Integer.MIN_VALUE;
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                if (dx * dx + dz * dz > (rad + 1) * (rad + 1)) continue;
                int gy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, ox + dx, origin.getY(), oz + dz, 4, 5);
                if (gy == Integer.MIN_VALUE) {
                    return false;
                }
                minGy = Math.min(minGy, gy);
                maxGy = Math.max(maxGy, gy);
            }
        }
        if (maxGy - minGy > 3 || minGy <= level.getMinY() + 5) {
            return false;
        }

        int waterY = minGy;
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState aegisStone = AuraAlpineFeatureHelper.aegisPlatedStone();
        BlockState zephyrIce = AuraAlpineFeatureHelper.zephyrIce();
        BlockState gravel = AuraAlpineFeatureHelper.coarseGravel();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > rad + 0.35D) continue;
                int x = ox + dx;
                int z = oz + dz;

                if (dist <= rad - 1.35D) {
                    BlockState bed = (dist <= 1.5D) ? calcite : gravel;
                    AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, x, waterY - 1, z, diorite, bed, 4);
                    BlockState surfaceFluid = (dist >= rad - 1.85D && random.nextFloat() < 0.28F) ? zephyrIce : water;
                    AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, waterY, z, surfaceFluid);
                    AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, waterY + 1, z, air);
                    AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, waterY + 2, z, air);
                } else {
                    BlockState rim = switch (random.nextInt(4)) {
                        case 0 -> calcite;
                        case 1 -> aegisStone;
                        case 2 -> grass;
                        default -> zephyrIce;
                    };
                    BlockState sub = (rim == grass) ? dirt : diorite;
                    AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, x, waterY, z, sub, rim, 5);
                    AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, waterY + 1, z, air);
                    if (rim != zephyrIce && random.nextFloat() < 0.09F) {
                        String bankFlora = switch (random.nextInt(4)) {
                            case 0 -> "aura_drift_sedge";
                            case 1 -> "zephyr_glass_grass";
                            case 2 -> "aura_wind_bell";
                            default -> "alpine_edelweiss";
                        };
                        AuraAlpineFeatureHelper.tryPlaceFloraDirect(level, center, cursor, x, waterY + 1, z, bankFlora);
                    }
                }
            }
        }
        return true;
    }
}
