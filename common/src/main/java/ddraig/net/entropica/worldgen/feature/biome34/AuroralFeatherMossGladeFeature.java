package ddraig.net.entropica.worldgen.feature.biome34;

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
 * Biome #34 Feature #5: Auroral Feather-Moss Glade ({@code astral_valleys_feather_moss_glade}).
 * Soft stepped cushions of Auroral Feather-Moss & Star-Sparkle Grass with Astral Lupines & Stardust Aloe.
 */
public class AuroralFeatherMossGladeFeature extends Feature<NoneFeatureConfiguration> {

    public AuroralFeatherMossGladeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), 4, 6);
        if (gy == Integer.MIN_VALUE) {
            return false;
        }

        BlockState moss = AstralValleysFeatureHelper.auroralFeatherMoss();
        BlockState grass = AstralValleysFeatureHelper.starSparkleGrass();
        BlockState loam = AstralValleysFeatureHelper.starlitTaigaLoam();

        int radius = 3 + random.nextInt(3);
        int placed = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz <= radius * radius + 1) {
                    int sy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX() + dx, gy, origin.getZ() + dz, 3, 4);
                    if (sy != Integer.MIN_VALUE) {
                        BlockState top = (random.nextFloat() < 0.65F) ? moss : grass;
                        AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, origin.getX() + dx, sy, origin.getZ() + dz, loam, top, 2);
                        placed++;
                        if (random.nextInt(10) == 0) {
                            String fl = switch (random.nextInt(3)) {
                                case 0 -> "astral_lupine";
                                case 1 -> "silver_star_fern";
                                default -> "stardust_aloe";
                            };
                            AstralValleysFeatureHelper.tryPlaceFloraDirect(level, center, cursor, origin.getX() + dx, sy + 1, origin.getZ() + dz, fl);
                        }
                    }
                }
            }
        }
        return placed > 0;
    }
}
