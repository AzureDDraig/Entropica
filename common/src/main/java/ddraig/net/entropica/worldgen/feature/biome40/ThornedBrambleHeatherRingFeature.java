package ddraig.net.entropica.worldgen.feature.biome40;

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
 * Biome #40 Feature #11: Thorned Bramble &amp; Heather Ring ({@code blighted_orchard_bramble_ring}).
 * Mossy boulder surrounded by {@code blighted_bark_mulch}, {@code blood_tendril_bramble},
 * {@code boreal_heather}, and {@code blight_blossom_bell}s.
 */
public class ThornedBrambleHeatherRingFeature extends Feature<NoneFeatureConfiguration> {

    public ThornedBrambleHeatherRingFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int gy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 8);
        if (gy == Integer.MIN_VALUE) {
            return false;
        }

        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState mulch = Biome40FeatureHelper.blightedBarkMulch();
        BlockState bramble = Biome40FeatureHelper.bloodTendrilBramble();
        BlockState heather = Biome40FeatureHelper.borealHeather();
        BlockState bell = Biome40FeatureHelper.blightBlossomBell();

        Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox, gy + 1, oz, mossyCobble);

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 < 2 || d2 > 9) {
                    continue;
                }
                int sgy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, gy, oz + dz, 2, 2);
                if (sgy == Integer.MIN_VALUE) {
                    continue;
                }
                if (random.nextBoolean()) {
                    Biome40FeatureHelper.safeSetBlock(level, center, cursor, ox + dx, sgy, oz + dz, mulch);
                }
                if (random.nextInt(3) != 0) {
                    BlockState flora = switch (random.nextInt(4)) {
                        case 0 -> bramble;
                        case 1 -> heather;
                        default -> bell;
                    };
                    Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox + dx, sgy + 1, oz + dz, flora);
                }
            }
        }
        return true;
    }
}
