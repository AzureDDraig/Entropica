package ddraig.net.entropica.worldgen.feature.biome47;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #47 Feature #3: Ground-Rooted Aureate Pear &amp; Amber-Oak Copse ({@code amber_glade_aureate_oak_copse}).
 */
public class AmberGladeAureateOakCopseFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeAureateOakCopseFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeAureateOakCopseFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int height = 5 + random.nextInt(2);
        int groundY = Biome46FeatureHelper.findStrictTreeGroundY(
                level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), height + 3);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        int ox = origin.getX();
        int oz = origin.getZ();
        boolean pear = random.nextBoolean();
        BlockState trunk = pear
                ? Biome47FeatureHelper.aureatePearLog(Direction.Axis.Y)
                : Biome47FeatureHelper.amberLog(Direction.Axis.Y);

        for (int dy = 1; dy <= height; dy++) {
            Biome47FeatureHelper.setBlockSafe(level, center, new BlockPos(ox, groundY + dy, oz), trunk);
        }
        int crownY = groundY + height - 1;
        for (int ly = 0; ly <= 2; ly++) {
            int rad = (ly == 2) ? 1 : 2;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) == rad && Math.abs(dz) == rad && random.nextBoolean()) {
                        continue;
                    }
                    BlockPos lp = new BlockPos(ox + dx, crownY + ly, oz + dz);
                    if (level.getBlockState(lp).isAir()) {
                        Biome47FeatureHelper.setBlockSafe(level, center, lp, Biome47FeatureHelper.copseCanopyLeaf(random));
                    }
                }
            }
        }
        return true;
    }
}
