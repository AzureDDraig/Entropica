package ddraig.net.entropica.worldgen.feature.biome47;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #47 Feature #7: Walk-Under Overgrown Stone &amp; Amber-Wood Root Arch ({@code amber_glade_mossy_root_arch}).
 */
public class AmberGladeMossyRootArchFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeMossyRootArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeMossyRootArchFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        Direction dir = random.nextBoolean() ? Direction.EAST : Direction.SOUTH;
        int ax = origin.getX() - dir.getStepX() * 2;
        int az = origin.getZ() - dir.getStepZ() * 2;
        int bx = origin.getX() + dir.getStepX() * 2;
        int bz = origin.getZ() + dir.getStepZ() * 2;

        int gyA = Biome47FeatureHelper.findGroundY(level, center, cursor, ax, origin.getY(), az);
        int gyB = Biome47FeatureHelper.findGroundY(level, center, cursor, bx, origin.getY(), bz);
        if (gyA == Integer.MIN_VALUE || gyB == Integer.MIN_VALUE || Math.abs(gyA - gyB) > 1) {
            return false;
        }
        int topY = Math.max(gyA, gyB) + 3;
        for (int y = 1; y <= 2; y++) {
            Biome47FeatureHelper.setBlockSafe(level, center, new BlockPos(ax, gyA + y, az),
                    y == 1 ? Biome47FeatureHelper.overgrownStone() : Biome47FeatureHelper.amberLog(Direction.Axis.Y));
            Biome47FeatureHelper.setBlockSafe(level, center, new BlockPos(bx, gyB + y, bz),
                    y == 1 ? Biome47FeatureHelper.overgrownStone() : Biome47FeatureHelper.amberLog(Direction.Axis.Y));
        }
        for (int s = -1; s <= 1; s++) {
            BlockPos span = new BlockPos(origin.getX() + dir.getStepX() * s, topY, origin.getZ() + dir.getStepZ() * s);
            if (Biome46FeatureHelper.isDryReplaceable(level.getBlockState(span))) {
                Biome47FeatureHelper.setBlockSafe(level, center, span,
                        s == 0 ? Biome47FeatureHelper.vitaeMoss() : Biome47FeatureHelper.amberLog(dir.getAxis()));
            }
        }
        return true;
    }
}
