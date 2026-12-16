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
 * Biome #50 Feature #11: Interwoven {@code Auroral Feather-Moss}, {@code Vitae Moss}, and
 * {@code Overgrown Stone} Glade Mats ({@code astral_grove_auroral_moss_mat}).
 * <p>
 * Weaves soft bioluminescent Overgrowth &amp; Astral moss carpets organically into the
 * {@code Star-Sparkle Grass Block} woodland floor ({@code 0} {@code Astral Mirror} blocks).
 */
public class AstralGroveAuroralMossMatFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveAuroralMossMatFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveAuroralMossMatFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        RandomSource random = context.random();

        int centerGy = Biome50FeatureHelper.findGroveGroundY(level, origin.getX(), origin.getZ());
        if (centerGy == Integer.MIN_VALUE) {
            return false;
        }

        double radX = 3.2D + random.nextDouble() * 2.2D;
        double radZ = 3.2D + random.nextDouble() * 2.2D;
        int maxR = (int) Math.ceil(Math.max(radX, radZ));
        int placed = 0;

        for (int dx = -maxR; dx <= maxR; dx++) {
            for (int dz = -maxR; dz <= maxR; dz++) {
                double norm = Math.hypot(dx / radX, dz / radZ);
                if (norm > 1.0D || (norm > 0.72D && random.nextInt(3) == 0)) {
                    continue;
                }
                int wx = origin.getX() + dx;
                int wz = origin.getZ() + dz;
                int gy = Biome50FeatureHelper.findGroveGroundY(level, wx, wz);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - centerGy) > 3) {
                    continue;
                }
                int roll = random.nextInt(100);
                BlockState turf = roll < 52
                        ? Biome50FeatureHelper.auroralFeatherMoss()
                        : (roll < 82 ? Biome50FeatureHelper.vitaeMoss() : Biome50FeatureHelper.overgrownStone());
                if (Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(wx, gy, wz), turf)) {
                    placed++;
                }
            }
        }

        return placed > 0;
    }
}
