package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Mushroom #1 (Option B — Grand Woodland Umbrella Verdant Canopy-Parasol, 2x2 Stem):
 * Grows a sturdy 14–18 block tall 2x2 pale sage-chitin trunk flanked by fluted hyphae
 * buttress fins, flaring at the summit into one wide, domed viridian umbrella canopy
 * with inner spongy pore flesh and glowing seafoam-mint gills lining the broad underside.
 */
public class GrandUmbrellaVerdantParasolFeature extends Feature<NoneFeatureConfiguration> {

    public GrandUmbrellaVerdantParasolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.VERDANT_PARASOL_STEM.isBound()
                || !ModBlocks.VERDANT_PARASOL_HYPHAE.isBound()
                || !ModBlocks.VERDANT_PARASOL_CAP_BLOCK.isBound()
                || !ModBlocks.VERDANT_PARASOL_PORE_BLOCK.isBound()
                || !ModBlocks.VERDANT_PARASOL_GILL_BLOCK.isBound()) {
            return false;
        }

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        ChunkPos center = new ChunkPos(origin);
        boolean isSaplingGrowth = level instanceof ServerLevel;

        int tx = origin.getX();
        int tz = origin.getZ();

        if (!isSaplingGrowth) {
            int pad = 8;
            if (tx < center.getMinBlockX() - (16 - pad) || tx > center.getMaxBlockX() + (15 - pad)
                    || tz < center.getMinBlockZ() - (16 - pad) || tz > center.getMaxBlockZ() + (15 - pad)) {
                return false;
            }
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int groundY = isSaplingGrowth
                ? origin.getY() - 1
                : PonderosaSpireAmberPineFeature.findSoilGroundY(level, center, cursor, tx, origin.getY(), tz);
        if (groundY == Integer.MIN_VALUE
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, 2, true)) {
            return false;
        }

        int height = 14 + random.nextInt(5); // 14..18
        if (groundY + height + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!PagodaVerdantParasolFeature.isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState stemY = ModBlocks.VERDANT_PARASOL_STEM.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState hyphaeY = ModBlocks.VERDANT_PARASOL_HYPHAE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState cap = ModBlocks.VERDANT_PARASOL_CAP_BLOCK.get().defaultBlockState();
        BlockState pore = ModBlocks.VERDANT_PARASOL_PORE_BLOCK.get().defaultBlockState();
        BlockState gill = ModBlocks.VERDANT_PARASOL_GILL_BLOCK.get().defaultBlockState();

        // 1. Sturdy 2x2 Fungal Trunk + Tall Fluted Buttress Fins (exact Option B silhouette!)
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = -2; dy <= height; dy++) {
                    PagodaVerdantParasolFeature.setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, stemY);
                }
            }
        }

        // Four fluted vertical hyphae fins rising 4–5 blocks up the 4 faces of the 2x2 stalk
        int[][] finOffsets = {
                {-1, 0}, {-1, 1},
                {2, 0}, {2, 1},
                {0, -1}, {1, -1},
                {0, 2}, {1, 2}
        };
        for (int i = 0; i < finOffsets.length; i++) {
            int fx = tx + finOffsets[i][0];
            int fz = tz + finOffsets[i][1];
            int finH = (i % 2 == 0) ? (4 + random.nextInt(2)) : (2 + random.nextInt(2));
            for (int dy = -1; dy <= finH; dy++) {
                PagodaVerdantParasolFeature.setBlockSafe(level, center, cursor, fx, groundY + dy, fz, hyphaeY);
            }
        }

        // 2. Grand Domed Woodland Umbrella Canopy centered around (tx + 0.5, tz + 0.5)
        int capBaseY = groundY + height;

        // Layer y - 1: Broad Glowing Gill Ring tucked underneath the umbrella eaves
        for (int dx = -4; dx <= 5; dx++) {
            for (int dz = -4; dz <= 5; dz++) {
                if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) {
                    continue; // 2x2 central stem
                }
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 18.5D) {
                    PagodaVerdantParasolFeature.setSoftSafe(level, center, cursor, tx + dx, capBaseY - 1, tz + dz, gill);
                }
            }
        }

        // Layer y: Wide Overhanging Umbrella Rim (outer viridian cap skirt + inner spongy pore cushion)
        for (int dx = -5; dx <= 6; dx++) {
            for (int dz = -5; dz <= 6; dz++) {
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 29.5D) {
                    boolean outerSkirt = distSq >= 17.5D;
                    PagodaVerdantParasolFeature.setSoftSafe(level, center, cursor, tx + dx, capBaseY, tz + dz, outerSkirt ? cap : pore);
                }
            }
        }

        // Layer y + 1: Full Main Umbrella Deck (viridian spotted cap skin outside, spongy pore core inside)
        for (int dx = -5; dx <= 6; dx++) {
            for (int dz = -5; dz <= 6; dz++) {
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 26.5D) {
                    boolean outer = distSq >= 11.5D;
                    PagodaVerdantParasolFeature.setSoftSafe(level, center, cursor, tx + dx, capBaseY + 1, tz + dz, outer ? cap : pore);
                }
            }
        }

        // Layer y + 2: Stepped Upper Dome
        for (int dx = -3; dx <= 4; dx++) {
            for (int dz = -3; dz <= 4; dz++) {
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 13.5D) {
                    PagodaVerdantParasolFeature.setSoftSafe(level, center, cursor, tx + dx, capBaseY + 2, tz + dz, cap);
                }
            }
        }

        // Layer y + 3: Gentle Flat-Topped Parasol Crest
        for (int dx = -1; dx <= 2; dx++) {
            for (int dz = -1; dz <= 2; dz++) {
                if ((dx == -1 || dx == 2) && (dz == -1 || dz == 2)) {
                    continue;
                }
                PagodaVerdantParasolFeature.setSoftSafe(level, center, cursor, tx + dx, capBaseY + 3, tz + dz, cap);
            }
        }

        return true;
    }
}
