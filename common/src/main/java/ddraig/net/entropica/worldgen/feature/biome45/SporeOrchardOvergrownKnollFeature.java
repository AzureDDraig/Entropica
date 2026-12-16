package ddraig.net.entropica.worldgen.feature.biome45;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #45 Feature #8: Overgrown Orchard Knoll ({@code spore_orchard_overgrown_knoll}).
 *
 * <p>Rounded walkable orchard knoll sculpted strictly from pure-cube {@code overgrown_stone}
 * &amp; {@code vitae_moss} plus natural bottom-slab ledges of {@code overgrown_stone_slab}
 * and {@code vitae_moss_slab} ({@code 0} bricks, {@code 0} tiles, {@code 0} stairs, {@code 0} fences).
 */
public class SporeOrchardOvergrownKnollFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardOvergrownKnollFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardOvergrownKnollFeature() {
        super(NoneFeatureConfiguration.CODEC);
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
        if (!Biome45FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome45FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int baseY = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState stoneCore = Blocks.STONE.defaultBlockState();
        BlockState overgrown = Biome45FeatureHelper.overgrownStone();
        BlockState overgrownSlab = Biome45FeatureHelper.overgrownStoneSlab();
        BlockState vitaeMoss = Biome45FeatureHelper.vitaeMoss();
        BlockState vitaeMossSlab = Biome45FeatureHelper.vitaeMossSlab();

        double rx = 2.4D + random.nextDouble() * 0.8D; // 2.4 .. 3.2
        double rz = 2.4D + random.nextDouble() * 0.8D;
        int spanX = (int) Math.ceil(rx);
        int spanZ = (int) Math.ceil(rz);

        int placedBlocks = 0;

        for (int dx = -spanX; dx <= spanX; dx++) {
            for (int dz = -spanZ; dz <= spanZ; dz++) {
                double norm = (dx * dx) / (rx * rx) + (dz * dz) / (rz * rz);
                if (norm > 1.0D) {
                    continue;
                }
                int px = ox + dx;
                int pz = oz + dz;
                int localG = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, px, baseY, pz, 2, 3);
                if (localG == Integer.MIN_VALUE || Math.abs(localG - baseY) > 2) {
                    continue;
                }

                boolean mossyTint = random.nextInt(5) < 3;
                BlockState fullCap = mossyTint ? vitaeMoss : overgrown;
                BlockState slabLedge = mossyTint ? vitaeMossSlab : overgrownSlab;

                if (norm <= 0.30D) {
                    // Rounded central knoll crown: full cube at baseY + 1 with natural slab cap at baseY + 2
                    int topCubeY = Math.max(localG, baseY) + 1;
                    Biome45FeatureHelper.fillFoundationDown(level, center, cursor, px, topCubeY, pz, stoneCore, fullCap, 4);
                    if (dx == 0 && dz == 0 || random.nextInt(3) == 0) {
                        Biome45FeatureHelper.safeSetSoft(level, center, cursor, px, topCubeY + 1, pz, slabLedge);
                    }
                    placedBlocks++;
                } else if (norm <= 0.62D) {
                    // Mid shoulder: either full cube at localG + 1 or gentle half-slab step at localG + 1
                    if (norm <= 0.45D && random.nextBoolean()) {
                        Biome45FeatureHelper.fillFoundationDown(level, center, cursor, px, localG + 1, pz, stoneCore, fullCap, 3);
                    } else {
                        Biome45FeatureHelper.fillFoundationDown(level, center, cursor, px, localG, pz, stoneCore, fullCap, 3);
                        Biome45FeatureHelper.safeSetSoft(level, center, cursor, px, localG + 1, pz, slabLedge);
                    }
                    placedBlocks++;
                } else {
                    // Outer mossy rock skirt blending seamlessly into the orchard turf
                    Biome45FeatureHelper.fillFoundationDown(level, center, cursor, px, localG, pz, stoneCore, fullCap, 2);
                    if (norm <= 0.80D && random.nextInt(3) == 0) {
                        Biome45FeatureHelper.safeSetSoft(level, center, cursor, px, localG + 1, pz, slabLedge);
                    }
                    placedBlocks++;
                }
            }
        }

        return placedBlocks > 0;
    }
}
