package ddraig.net.entropica.worldgen.feature.biome36;

import com.mojang.serialization.Codec;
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
 * Biome #36 Feature #8: Cold-Seep Bubble Chimney ({@code cold_abyssal_chasm_cold_seep_bubble_chimney}).
 * Builds a natural full-cube {@code deep_sea_slate} and {@code Blocks.BASALT} floor chimney (3-5 blocks high)
 * around a central {@code Blocks.SOUL_SAND} or {@code Blocks.MAGMA_BLOCK} water-column throat for rising
 * or vortexing bubbles.
 */
public class ColdSeepBubbleChimneyFeature extends Feature<NoneFeatureConfiguration> {

    public ColdSeepBubbleChimneyFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (floorY == Integer.MIN_VALUE || floorY + 7 >= level.getMaxY() - 2) {
            return false;
        }

        int height = 3 + random.nextInt(3); // 3..5 blocks high
        for (int dy = 1; dy <= height + 1; dy++) {
            cursor.set(ox, floorY + dy, oz);
            if (!Biome36FeatureHelper.isPassThroughOrWater(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState basaltY = Biome36FeatureHelper.basalt(Direction.Axis.Y);
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState ventCore = (random.nextInt(3) == 0)
                ? Blocks.MAGMA_BLOCK.defaultBlockState()
                : Blocks.SOUL_SAND.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();

        // Solid cold-seep mound foundation around the vent base
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 5) continue;
                BlockState cap = (distSq >= 4 && random.nextInt(4) == 0) ? blueIce : slate;
                Biome36FeatureHelper.fillFoundationDown(level, center, cursor, ox + dx, floorY, oz + dz, slate, cap, 3);
                if (distSq >= 2 && distSq <= 4 && random.nextBoolean()) {
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox + dx, floorY + 1, oz + dz,
                            random.nextBoolean() ? slate : basaltY);
                }
            }
        }

        // Diagonal flank buttresses up to mid-chimney
        int[][] corners = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        for (int[] c : corners) {
            int buttressH = 1 + random.nextInt(Math.max(2, height - 1));
            for (int dy = 1; dy <= buttressH; dy++) {
                Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox + c[0], floorY + dy, oz + c[1],
                        dy == buttressH ? basaltY : slate);
            }
        }

        // 4 cardinal chimney walls sealing the central 1x1 water pipe all the way up to dy = height
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int wx = ox + dir.getStepX();
            int wz = oz + dir.getStepZ();
            for (int dy = 1; dy <= height; dy++) {
                BlockState stackBlock = (dy == height && random.nextBoolean()) ? basaltY
                        : (((dy + dir.get2DDataValue()) & 1) == 0 ? slate : basaltY);
                Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY + dy, wz, stackBlock);
            }
            if (random.nextBoolean()) {
                Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY + height + 1, wz, basaltY);
            }
        }

        // Central bubble-column core: SOUL_SAND / MAGMA_BLOCK at floorY with WATER column above
        Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox, floorY - 1, oz, slate);
        Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox, floorY, oz, ventCore);
        for (int dy = 1; dy <= height; dy++) {
            Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox, floorY + dy, oz, water);
        }

        // Subtle abyssal_lichen garnish on outer chimney flank
        Direction lichenDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Biome36FeatureHelper.tryPlaceLichen(level, center, cursor,
                ox + lichenDir.getStepX() * 2, floorY + 2, oz + lichenDir.getStepZ() * 2, lichenDir.getOpposite());
        return true;
    }
}
