package ddraig.net.entropica.worldgen.feature.biome36;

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
 * Biome #36 Feature #10: Glacial Ice Bismuth Seam ({@code cold_abyssal_chasm_glacial_ice_bismuth_seam}).
 * Sculpts an exposed {@code Blocks.BLUE_ICE}, {@code Blocks.PACKED_ICE}, and {@code deep_sea_slate}
 * pressure pocket embedding 2-4 {@code bismuth_ore} and {@code Blocks.DEEPSLATE_DIAMOND_ORE} blocks.
 */
public class GlacialIceBismuthSeamFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] ORE_SLOTS = {
            {0, 2, 0},
            {1, 1, 0},
            {-1, 1, 1},
            {0, 1, -1}
    };

    public GlacialIceBismuthSeamFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome36FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome36FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int floorY = Biome36FeatureHelper.findCaveFloorDryOrWaterYNear(level, center, cursor, ox, origin.getY(), oz, 14, 18);
        if (floorY == Integer.MIN_VALUE || floorY + 5 >= level.getMaxY() - 2) {
            return false;
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState bismuthOre = Biome36FeatureHelper.bismuthOre();
        BlockState diamondOre = Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState();

        // Faceted glacial pressure pocket rooted into the cave floor and rising 2-3 blocks
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 5) continue;

                BlockState baseBlock = (distSq <= 1) ? blueIce : (distSq <= 3 ? packedIce : slate);
                Biome36FeatureHelper.fillFoundationDown(level, center, cursor, ox + dx, floorY, oz + dz, slate, baseBlock, 3);

                if (distSq <= 3) {
                    BlockState layer1 = (distSq <= 1) ? blueIce : (random.nextBoolean() ? packedIce : slate);
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox + dx, floorY + 1, oz + dz, layer1);
                }
                if (distSq <= 1 || (distSq == 2 && random.nextBoolean())) {
                    BlockState layer2 = (dx == 0 && dz == 0) ? blueIce : packedIce;
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox + dx, floorY + 2, oz + dz, layer2);
                }
            }
        }

        if (random.nextBoolean()) {
            Biome36FeatureHelper.safeSetSoft(level, center, cursor, ox, floorY + 3, oz, blueIce);
        }

        // Embed 2-4 exposed bismuth_ore / deepslate_diamond_ore blocks in the glacial-slate seam
        int oreCount = 2 + random.nextInt(3); // 2..4
        boolean includeDiamond = random.nextInt(3) == 0;
        for (int i = 0; i < oreCount; i++) {
            int[] slot = ORE_SLOTS[i];
            BlockState ore = (includeDiamond && i == oreCount - 1) ? diamondOre : bismuthOre;
            Biome36FeatureHelper.safeSetBlock(level, center, cursor,
                    ox + slot[0], floorY + slot[1], oz + slot[2], ore);
        }
        return true;
    }
}
