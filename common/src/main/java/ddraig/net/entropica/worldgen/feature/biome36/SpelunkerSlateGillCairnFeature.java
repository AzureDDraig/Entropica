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
 * Biome #36 Feature #11: Spelunker Slate-Gill Cairn ({@code cold_abyssal_chasm_spelunker_slate_gill_cairn}).
 * Stacks an uncarved full-cube {@code deep_sea_slate} and {@code Blocks.BLUE_ICE} subterranean trail
 * cairn (3-4 blocks tall) crowned with 1 glowing {@code abyssal_lantern_cap_gill_block}.
 */
public class SpelunkerSlateGillCairnFeature extends Feature<NoneFeatureConfiguration> {

    public SpelunkerSlateGillCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome36FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome36FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int floorY = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, ox, origin.getY(), oz);
        if (floorY == Integer.MIN_VALUE || floorY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        int height = 3 + random.nextInt(2); // 3..4 blocks tall
        for (int dy = 1; dy <= height; dy++) {
            cursor.set(ox, floorY + dy, oz);
            if (!Biome36FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState moss = Biome36FeatureHelper.abyssalChasmMoss();
        BlockState gillCrown = Biome36FeatureHelper.abyssalLanternCapGillBlock();

        // Anchor central plinth and asymmetric uncarved slate/blue-ice talus shoulders
        Biome36FeatureHelper.fillFoundationDown(level, center, cursor, ox, floorY, oz, slate, slate, 3);
        int shoulderCount = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sx = ox + dir.getStepX();
            int sz = oz + dir.getStepZ();
            int sy = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, sx, floorY, sz, 1, 2);
            if (sy != Integer.MIN_VALUE && Math.abs(sy - floorY) <= 1) {
                Biome36FeatureHelper.fillFoundationDown(level, center, cursor, sx, sy, sz, slate,
                        random.nextInt(3) == 0 ? moss : slate, 2);
                if (shoulderCount < 2 || random.nextBoolean()) {
                    Biome36FeatureHelper.safeSetSoft(level, center, cursor, sx, floorY + 1, sz,
                            shoulderCount == 1 ? blueIce : slate);
                    shoulderCount++;
                }
            }
        }

        // Stacked uncarved slate & blue-ice shaft (dy = 1 .. height - 1)
        for (int dy = 1; dy < height; dy++) {
            BlockState seg = (dy == height - 1) ? blueIce : slate;
            Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox, floorY + dy, oz, seg);
        }

        // Single glowing abyssal_lantern_cap_gill_block beacon crown (Light 13)
        Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox, floorY + height, oz, gillCrown);
        return true;
    }
}
