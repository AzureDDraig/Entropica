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
 * Biome #50 Feature #4 (Tree C — {@code L2 Constellation Wood}): Helix-Core Constellation Tree
 * ({@code astral_grove_helix_constellation_tree}).
 * <p>
 * Strictly spawns on natural ground (never on leaves or other trees). Builds a luminous vertical
 * core of translucent seafoam {@code Stripped Constellation Wood} ({@code Light 6}) wrapped by a
 * double-helix spiral of moss-cradled dark {@code Constellation Wood} bark ribs, crowned by {@code 3}
 * layered cloud-tier discs of translucent seafoam-silver {@code Constellation Wood Leaves} ({@code Light 4}).
 */
public class AstralGroveHelixConstellationTreeFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveHelixConstellationTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveHelixConstellationTreeFeature() {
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
        BlockPos groundPos = new BlockPos(origin.getX(), gy, origin.getZ());
        int trunkH = 10 + random.nextInt(4); // 10..13
        if (!Biome50FeatureHelper.hasClearTreeSpace(level, groundPos, 3, trunkH + 3)) {
            return false;
        }

        BlockState glowingCore = Biome50FeatureHelper.strippedConstellationWoodLog(Direction.Axis.Y);
        BlockState helixBark = Biome50FeatureHelper.constellationWoodAllBark(Direction.Axis.Y);
        BlockState leaves = Biome50FeatureHelper.constellationWoodLeaves();
        BlockState beardMoss = Biome50FeatureHelper.starDewBeardMoss();

        // 1. Grounded mossy root flare
        Biome50FeatureHelper.safeSetBlock(level, center, groundPos, Biome50FeatureHelper.starlitLoam());
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                if (Math.abs(dx) + Math.abs(dz) == 1 || random.nextInt(3) == 0) {
                    int rx = groundPos.getX() + dx;
                    int rz = groundPos.getZ() + dz;
                    int rgy = Biome50FeatureHelper.findGroveGroundY(level, rx, rz);
                    int minY = (rgy == Integer.MIN_VALUE) ? gy - 1 : Math.max(gy - 3, rgy);
                    for (int y = minY; y <= gy + 1; y++) {
                        Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(rx, y, rz), helixBark);
                    }
                }
            }
        }

        // 2. Central glowing translucent seafoam Stripped Constellation Wood heartwood column
        for (int dy = 1; dy <= trunkH; dy++) {
            Biome50FeatureHelper.safeSetBlock(level, center, groundPos.above(dy), glowingCore);
        }

        // 3. Double-helix outer bark spiral wrapping around the glowing seafoam core (exposing windows of glowing core!)
        int[][] ring8 = {
                {1, 0}, {1, 1}, {0, 1}, {-1, 1},
                {-1, 0}, {-1, -1}, {0, -1}, {1, -1}
        };
        int phaseOffset = random.nextInt(8);
        for (int dy = 1; dy <= trunkH - 1; dy++) {
            int idxA = (dy + phaseOffset) & 7;
            int idxB = (idxA + 4) & 7;
            BlockPos posA = groundPos.offset(ring8[idxA][0], dy, ring8[idxA][1]);
            BlockPos posB = groundPos.offset(ring8[idxB][0], dy, ring8[idxB][1]);
            Biome50FeatureHelper.safeSetBlock(level, center, posA, helixBark);
            Biome50FeatureHelper.safeSetBlock(level, center, posB, helixBark);
        }

        // 4. Three stepped translucent seafoam Cloud-Tier Canopy Discs (Lower broad tier, Mid tier, Upper crown tier)
        int[] tierHeights = {trunkH - 4, trunkH - 1, trunkH + 2};
        double[] tierRadii = {4.3D, 3.4D, 2.4D};

        for (int t = 0; t < 3; t++) {
            int ty = gy + tierHeights[t];
            double rad = tierRadii[t];
            int ir = (int) Math.ceil(rad);

            // Supporting wood arms out into the lower & middle cloud discs
            if (t < 2) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    BlockState arm = Biome50FeatureHelper.constellationWoodLog(dir.getAxis());
                    Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(groundPos.getX(), ty, groundPos.getZ()).relative(dir, 1), arm);
                    Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(groundPos.getX(), ty, groundPos.getZ()).relative(dir, 2), arm);
                }
            }

            for (int dy = 0; dy <= 1; dy++) {
                double layerRad = dy == 0 ? rad : rad * 0.72D;
                for (int dx = -ir; dx <= ir; dx++) {
                    for (int dz = -ir; dz <= ir; dz++) {
                        double d = Math.hypot(dx, dz);
                        if (d <= layerRad) {
                            BlockPos lp = new BlockPos(groundPos.getX() + dx, ty + dy, groundPos.getZ() + dz);
                            if (level.getBlockState(lp).isAir()) {
                                Biome50FeatureHelper.safeSetBlock(level, center, lp, leaves);
                            }
                            if (dy == 0 && d >= layerRad - 0.85D && random.nextInt(5) == 0 && level.getBlockState(lp.below()).isAir()) {
                                Biome50FeatureHelper.safeSetBlock(level, center, lp.below(), beardMoss);
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}
