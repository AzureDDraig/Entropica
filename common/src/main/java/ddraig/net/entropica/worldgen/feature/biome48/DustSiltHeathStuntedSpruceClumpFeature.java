package ddraig.net.entropica.worldgen.feature.biome48;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_stunted_spruce_clump}.
 */
public class DustSiltHeathStuntedSpruceClumpFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathStuntedSpruceClumpFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathStuntedSpruceClumpFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int height = 3 + random.nextInt(2);
        int groundY = Biome46FeatureHelper.findStrictTreeGroundY(
                level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), height + 3);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        int ox = origin.getX();
        int oz = origin.getZ();
        for (int dy = 1; dy <= height; dy++) {
            int leanX = (dy == height) ? 1 : 0;
            Biome48FeatureHelper.setBlockSafe(level, center, new BlockPos(ox + leanX, groundY + dy, oz),
                    dy == 1 ? Biome48FeatureHelper.spruceLog(Direction.Axis.Y) : Biome48FeatureHelper.silverPineLog(Direction.Axis.Y));
        }
        // Wind-sheared asymmetric krummholz crown leaning east (+X)
        for (int ly = 2; ly <= height + 1; ly++) {
            int rad = (ly <= 3) ? 1 : 0;
            int lean = (ly >= height) ? 1 : 0;
            for (int dx = -rad; dx <= rad + 1; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) >= 1) continue;
                    BlockPos lp = new BlockPos(ox + lean + dx, groundY + ly, oz + dz);
                    if (Biome46FeatureHelper.isDryReplaceable(level.getBlockState(lp))) {
                        Biome48FeatureHelper.setBlockSafe(level, center, lp, Biome48FeatureHelper.heathConiferLeaves(random));
                    }
                }
            }
        }
        // Sparse Silver Needle Carpet on leeward side
        int ng = Biome48FeatureHelper.findGroundY(level, center, cursor, ox + 1, groundY + 1, oz);
        if (ng != Integer.MIN_VALUE) {
            Biome48FeatureHelper.tryPlaceHeathPlant(level, center, new BlockPos(ox + 1, ng + 1, oz), Biome48FeatureHelper.silverNeedleCarpet());
        }
        return true;
    
    }
}
