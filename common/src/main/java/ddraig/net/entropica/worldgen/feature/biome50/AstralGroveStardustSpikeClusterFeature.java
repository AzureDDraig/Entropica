package ddraig.net.entropica.worldgen.feature.biome50;

import com.mojang.serialization.Codec;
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
 * Biome #50 Feature #8: Canonical {@code Light 5} {@code Stardust Crystal} Spikes
 * ({@code astral_grove_stardust_spike_cluster}).
 * <p>
 * Grows oblique crystal spires of {@code Stardust Crystal Block} &amp; directional
 * {@code Stardust Crystal Clusters} anchored in mossy {@code Astral Marble} &amp; {@code Astral Impactite}
 * root collars ({@code 0} floating blocks, {@code 0} {@code Astral Mirror} blocks).
 */
public class AstralGroveStardustSpikeClusterFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveStardustSpikeClusterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveStardustSpikeClusterFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        RandomSource random = context.random();

        int gy = Biome50FeatureHelper.findGroveGroundY(level, origin.getX(), origin.getZ());
        if (gy == Integer.MIN_VALUE) {
            return false;
        }
        BlockPos base = new BlockPos(origin.getX(), gy, origin.getZ());
        BlockState stardustBlock = Biome50FeatureHelper.stardustCrystalBlock();
        BlockState marble = Biome50FeatureHelper.astralMarble();
        BlockState impactite = Biome50FeatureHelper.astralImpactite();

        // Grounded Astral Marble & Impactite root collar
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 1 || random.nextBoolean()) {
                    BlockPos cp = base.offset(dx, 0, dz);
                    Biome50FeatureHelper.safeSetBlock(level, center, cp, random.nextInt(3) == 0 ? impactite : marble);
                    Biome50FeatureHelper.safeSetBlock(level, center, cp.below(), marble);
                }
            }
        }

        // Primary oblique Stardust Crystal spike (4..6 blocks tall) + 1..2 smaller companion shards
        int spikeCount = 2 + random.nextInt(2);
        for (int s = 0; s < spikeCount; s++) {
            int len = (s == 0) ? (4 + random.nextInt(3)) : (2 + random.nextInt(2));
            double ang = random.nextDouble() * Math.PI * 2.0D;
            double tilt = (s == 0) ? 0.28D : 0.48D;
            double dxStep = Math.cos(ang) * tilt;
            double dzStep = Math.sin(ang) * tilt;

            BlockPos lastBlock = base;
            for (int i = 1; i <= len; i++) {
                BlockPos sp = base.offset(
                        (int) Math.round(dxStep * i),
                        i,
                        (int) Math.round(dzStep * i));
                Biome50FeatureHelper.safeSetBlock(level, center, sp, stardustBlock);
                lastBlock = sp;
            }
            Biome50FeatureHelper.safeSetBlock(level, center, lastBlock.above(),
                    Biome50FeatureHelper.directionalCluster("stardust_crystal_cluster", Direction.UP));
            if (s == 0) {
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    if (random.nextInt(3) == 0 && level.getBlockState(lastBlock.relative(side)).isAir()) {
                        Biome50FeatureHelper.safeSetBlock(level, center, lastBlock.relative(side),
                                Biome50FeatureHelper.directionalCluster("stardust_crystal_cluster", side));
                    }
                }
            }
        }

        return true;
    }
}
