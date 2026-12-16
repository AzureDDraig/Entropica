package ddraig.net.entropica.worldgen.feature.biome40;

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
 * Biome #40 Feature #9: Blighted Bark Mulch &amp; Toadstool Hummock ({@code blighted_orchard_mulch_hummock}).
 * Gentle mound of {@code blighted_bark_mulch} crowned with a {@code blight_fungal_cap_block} orchard
 * mushroom (Row 3 Option C!) and {@code blight_blossom_bell}s.
 */
public class BlightedBarkMulchHummockFeature extends Feature<NoneFeatureConfiguration> {

    public BlightedBarkMulchHummockFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (gy == Integer.MIN_VALUE || gy + 7 >= level.getMaxY() - 2) {
            return false;
        }

        BlockState mulch = Biome40FeatureHelper.blightedBarkMulch();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState stem = Biome40FeatureHelper.strippedBlightThornLog(Direction.Axis.Y);
        BlockState cap = Biome40FeatureHelper.blightFungalCapBlock();
        BlockState bell = Biome40FeatureHelper.blightBlossomBell();
        BlockState sootCap = Biome40FeatureHelper.sootVeilBlightCap();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > 5) continue;
                int sgy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, gy, oz + dz, 2, 2);
                if (sgy == Integer.MIN_VALUE) continue;
                int topY = (d2 <= 1) ? gy + 1 : sgy;
                Biome40FeatureHelper.fillFoundationDown(level, center, cursor, ox + dx, topY, oz + dz, dirt, mulch, 3);
                if (d2 >= 2 && random.nextInt(3) == 0) {
                    Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox + dx, topY + 1, oz + dz, random.nextBoolean() ? bell : sootCap);
                }
            }
        }

        // Row 3 Option C Blight Fungal Cap toadstool cluster rising from the mulch mound
        int stemH = 2 + random.nextInt(2);
        for (int y = 2; y <= 1 + stemH; y++) {
            Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox, gy + y, oz, stem);
        }
        int capY = gy + 2 + stemH;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextBoolean()) {
                    continue;
                }
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox + dx, capY, oz + dz, cap);
            }
        }
        Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox, capY + 1, oz, cap);
        return true;
    }
}
