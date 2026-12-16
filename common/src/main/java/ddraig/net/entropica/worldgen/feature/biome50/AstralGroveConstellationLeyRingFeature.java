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
 * Biome #50 Feature #10 (SF5): Grounded Constellation Ley-Line Ring ({@code astral_grove_constellation_ley_ring}).
 * <p>
 * Traces a sunken meadow constellation ring of {@code Auroral Feather-Moss} and {@code Runed Astral Marble}
 * directly into the natural ground surface ({@code 0} floating blocks, {@code 0} {@code Astral Mirror} blocks!),
 * connecting {@code 5–7} glowing {@code Stardust Crystal} star-vertex nodes!
 */
public class AstralGroveConstellationLeyRingFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveConstellationLeyRingFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveConstellationLeyRingFeature() {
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

        int nodeCount = 5 + random.nextInt(3); // 5..7 star vertices
        double radius = 4.2D + random.nextDouble() * 1.4D;
        double rot = random.nextDouble() * Math.PI * 2.0D;

        int[][] nodes = new int[nodeCount][3];
        for (int i = 0; i < nodeCount; i++) {
            double ang = rot + (i / (double) nodeCount) * Math.PI * 2.0D;
            double rJitter = radius * (0.86D + random.nextDouble() * 0.26D);
            int nx = origin.getX() + (int) Math.round(Math.cos(ang) * rJitter);
            int nz = origin.getZ() + (int) Math.round(Math.sin(ang) * rJitter);
            int ngy = Biome50FeatureHelper.findGroveGroundY(level, nx, nz);
            if (ngy == Integer.MIN_VALUE || Math.abs(ngy - centerGy) > 3) {
                return false;
            }
            nodes[i] = new int[]{nx, ngy, nz};
        }

        BlockState auroralMoss = Biome50FeatureHelper.auroralFeatherMoss();
        BlockState runedMarble = Biome50FeatureHelper.runedAstralMarble();

        // 1. Trace grounded Auroral Feather-Moss & Runed Astral Marble ley-lines along the exact ground contour between vertices
        for (int i = 0; i < nodeCount; i++) {
            int[] a = nodes[i];
            int[] b = nodes[(i + 1) % nodeCount];
            int steps = Math.max(Math.abs(b[0] - a[0]), Math.abs(b[2] - a[2]));
            for (int s = 0; s <= steps; s++) {
                double t = steps == 0 ? 0.0D : (s / (double) steps);
                int lx = (int) Math.round(a[0] + (b[0] - a[0]) * t);
                int lz = (int) Math.round(a[2] + (b[2] - a[2]) * t);
                int lgy = Biome50FeatureHelper.findGroveGroundY(level, lx, lz);
                if (lgy != Integer.MIN_VALUE) {
                    BlockPos surf = new BlockPos(lx, lgy, lz);
                    BlockState pathBlock = (s % 4 == 0) ? runedMarble : auroralMoss;
                    Biome50FeatureHelper.safeSetBlock(level, center, surf, pathBlock);
                }
            }
        }

        // 2. Place grounded Stardust Crystal vertex nodes directly on top of each Runed Astral Marble anchor!
        for (int[] node : nodes) {
            BlockPos anchor = new BlockPos(node[0], node[1], node[2]);
            Biome50FeatureHelper.safeSetBlock(level, center, anchor, runedMarble);
            Biome50FeatureHelper.safeSetBlock(level, center, anchor.below(), Biome50FeatureHelper.astralMarble());
            if (level.getBlockState(anchor.above()).isAir()) {
                Biome50FeatureHelper.safeSetBlock(level, center, anchor.above(),
                        Biome50FeatureHelper.directionalCluster("stardust_crystal_cluster", Direction.UP));
            }
        }

        return true;
    }
}
