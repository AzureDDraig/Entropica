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
 * Biome #48 ({@code 4.48 Dust-Silt Heath}) Barren-Heath Natural Feature: {@code dust_silt_heath_scoured_rock_tor}.
 */
public class DustSiltHeathScouredRockTorFeature extends Feature<NoneFeatureConfiguration> {

    public DustSiltHeathScouredRockTorFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public DustSiltHeathScouredRockTorFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome48FeatureHelper.findGroundY(level, center, cursor, origin.getX(), origin.getY(), origin.getZ());
        if (gy == Integer.MIN_VALUE) return false;
        boolean placed = false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextBoolean()) continue;
                int h = (dx == 0 && dz == 0) ? 2 : 1;
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int lgy = Biome48FeatureHelper.findGroundY(level, center, cursor, x, gy + 1, z);
                if (lgy == Integer.MIN_VALUE) continue;
                placed |= Biome48FeatureHelper.setBlockSafe(level, center, new BlockPos(x, lgy, z), Blocks.STONE.defaultBlockState());
                for (int dy = 1; dy <= h; dy++) {
                    BlockState st = (dy == h && random.nextInt(3) == 0)
                            ? Biome48FeatureHelper.overgrownStone()
                            : (random.nextInt(4) == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.STONE.defaultBlockState());
                    placed |= Biome48FeatureHelper.setBlockSafe(level, center, new BlockPos(x, lgy + dy, z), st);
                }
            }
        }
        return placed;
    
    }
}
