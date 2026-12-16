package ddraig.net.entropica.worldgen.feature.biome44;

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
 * Biome #44 Feature #10: Storm-Washed Fulgurite Gravel Vein ({@code storm_swept_plains_fulgurite_gravel_bar}).
 * Deposits a surface or shallow underground storm-washed {@link Blocks#GRAVEL} and
 * {@code fulgurite_gravel_glass} lens/pocket with rare {@code charged_fulgurite} nodes.
 */
public class StormPlainsFulguriteGravelVeinFeature extends Feature<NoneFeatureConfiguration> {

    public StormPlainsFulguriteGravelVeinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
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
        int rx = 2 + random.nextInt(3); // 2..4
        int rz = 2 + random.nextInt(2); // 2..3
        if (random.nextBoolean()) {
            int tmp = rx;
            rx = rz;
            rz = tmp;
        }

        if (!Biome44FeatureHelper.isWithinWriteWindow(center, ox - rx - 1, oz - rz - 1)
                || !Biome44FeatureHelper.isWithinWriteWindow(center, ox + rx + 1, oz + rz + 1)) {
            return false;
        }

        int surfaceY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (surfaceY == Integer.MIN_VALUE || surfaceY <= level.getMinY() + 6 || surfaceY >= level.getMaxY() - 4) {
            return false;
        }

        // Either a surface storm-washed gravel bar dipping 2 blocks deep, or a shallow buried pocket 2-4 blocks underground
        boolean buriedPocket = random.nextInt(3) == 0;
        int depthOffset = buriedPocket ? (2 + random.nextInt(2)) : 0;

        BlockState gravelGlass = Biome44FeatureHelper.fulguriteGravelGlass();
        BlockState charged = Biome44FeatureHelper.chargedFulgurite();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();

        boolean spawnRareChargedNode = random.nextInt(3) == 0;
        boolean placedChargedNode = false;
        boolean placedGlass = false;
        int modified = 0;

        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                double norm = (dx * dx) / ((rx + 0.35D) * (rx + 0.35D))
                        + (dz * dz) / ((rz + 0.35D) * (rz + 0.35D));
                if (norm > 1.0D) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;
                int colSurfaceY = Biome44FeatureHelper.findPrairieGroundYNear(level, center, cursor, wx, surfaceY, wz, 2, 3);
                if (colSurfaceY == Integer.MIN_VALUE || Math.abs(colSurfaceY - surfaceY) > 2) {
                    continue;
                }

                int topLayerY = colSurfaceY - depthOffset;
                int thickness = (norm <= 0.45D) ? 2 : 1;

                for (int d = thickness - 1; d >= 0; d--) {
                    int targetY = topLayerY - d;
                    if (targetY <= level.getMinY() + 3) {
                        continue;
                    }
                    cursor.set(wx, targetY, wz);
                    BlockState existing = level.getBlockState(cursor);
                    if (!Biome44FeatureHelper.isPrairieGround(existing)) {
                        continue;
                    }

                    if (dx == 0 && dz == 0 && d == thickness - 1 && spawnRareChargedNode && !placedChargedNode) {
                        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, targetY, wz, andesite, charged, 2);
                        placedChargedNode = true;
                        modified++;
                    } else if (!placedGlass || (norm <= 0.55D && random.nextInt(5) < 2)) {
                        Biome44FeatureHelper.fillFoundationDown(level, center, cursor, wx, targetY, wz, andesite, gravelGlass, 2);
                        placedGlass = true;
                        modified++;
                    } else {
                        Biome44FeatureHelper.placeSupportedGravel(level, center, cursor, wx, targetY, wz);
                        modified++;
                    }
                }
            }
        }

        return modified > 0;
    }
}
