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
 * Biome #35 Feature #10: Shielding-Bramble Alpine Talus ({@code aura_alpine_shielding_bramble_talus}).
 * Full-cube scree apron of Andesite, Diorite, Calcite, Aegis-Plated Stone, Coarse Dirt, and Coarse Gravel
 * colonized by Shielding Bramble, Zephyr-Glass Grass, and Alpine Edelweiss (0 slabs!).
 */
public class ShieldingBrambleTalusFeature extends Feature<NoneFeatureConfiguration> {

    public ShieldingBrambleTalusFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 5, 7);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }
        int rad = 4;
        if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox - rad - 1, oz - rad - 1)
                || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox + rad + 1, oz + rad + 1)) {
            return false;
        }

        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState aegisStone = AuraAlpineFeatureHelper.aegisPlatedStone();
        BlockState gravel = AuraAlpineFeatureHelper.coarseGravel();

        int placed = 0;
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > rad + 0.25D) continue;
                int x = ox + dx;
                int z = oz + dz;
                int gy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 3, 5);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 5) {
                    continue;
                }

                BlockState cap = switch (random.nextInt(6)) {
                    case 0 -> aegisStone;
                    case 1 -> calcite;
                    case 2 -> diorite;
                    case 3 -> andesite;
                    case 4 -> coarseDirt;
                    default -> gravel;
                };
                int bump = (dist < 1.65D && cap != gravel && random.nextBoolean()) ? 1 : 0;
                AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, x, gy + bump, z, andesite, cap, 4);
                placed++;

                if (random.nextFloat() < 0.08F) {
                    String flora = switch (random.nextInt(4)) {
                        case 0, 1 -> "shielding_bramble";
                        case 2 -> "zephyr_glass_grass";
                        default -> "alpine_edelweiss";
                    };
                    AuraAlpineFeatureHelper.tryPlaceFloraDirect(level, center, cursor, x, gy + bump + 1, z, flora);
                }
            }
        }
        return placed >= 8;
    }
}
