package ddraig.net.entropica.worldgen.feature.biome28;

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
 * Biome #28 Natural Feature #9: Gyro-Arc Lantern Trail Cairn ({@code storm_swept_ridges_lantern_cairn}).
 * Rough dry-stacked {@code Cobblestone}, {@code Andesite}, and {@code Tuff} mountain trail cairn
 * crafted strictly from natural rough rock and topped with a standing {@code entropica:storm_ridge_lantern}
 * ({@code HANGING = false}).
 */
public class GyroArcLanternTrailCairnFeature extends Feature<NoneFeatureConfiguration> {

    public GyroArcLanternTrailCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int gy = StormRidgeFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 6, 8);
        if (gy == Integer.MIN_VALUE || gy < 96) {
            return false;
        }

        // Confirm clear open sky/headroom above the cairn site
        for (int dy = 1; dy <= 5; dy++) {
            cursor.set(cx, gy + dy, cz);
            if (!StormRidgeFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState cobblestone = Blocks.COBBLESTONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState standingLantern = StormRidgeFloraMosaicFeature.stormRidgeLanternStanding();

        // Grounded rough stone base (center + cardinal dry-laid buttress boulders)
        StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, gy, cz, andesite, cobblestone, 4);

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.80F) {
                int bx = cx + dir.getStepX();
                int bz = cz + dir.getStepZ();
                int bgy = StormRidgeFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, bx, gy, bz, 2, 3);
                if (bgy != Integer.MIN_VALUE && Math.abs(bgy - gy) <= 1) {
                    BlockState baseRock = pickCairnStone(random, cobblestone, andesite, tuff);
                    StormRidgeFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, bx, bgy, bz, andesite, baseRock, 4);
                    if (bgy == gy - 1 || random.nextFloat() < 0.55F) {
                        StormRidgeFloraMosaicFeature.safeSetAirOrCover(
                                level, centerChunk, cursor, bx, gy + 1, bz,
                                pickCairnStone(random, cobblestone, andesite, tuff));
                    }
                }
            }
        }

        // Dry-stacked tapered cairn shaft (2..3 blocks tall)
        int stackHeight = 2 + random.nextInt(2);
        for (int h = 1; h <= stackHeight; h++) {
            BlockState shaftStone = (h == stackHeight)
                    ? (random.nextBoolean() ? andesite : tuff)
                    : pickCairnStone(random, cobblestone, andesite, tuff);
            StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, cx, gy + h, cz, shaftStone);
        }

        // Standing Storm Ridge Lantern (HANGING = false) seated solidly on top of the cairn
        int lanternY = gy + stackHeight + 1;
        StormRidgeFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, cx, lanternY, cz, standingLantern);
        BlockPos lanternPos = new BlockPos(cx, lanternY, cz);
        if (level.getBlockState(lanternPos).is(standingLantern.getBlock())) {
            level.scheduleTick(lanternPos, standingLantern.getBlock(), 20);
        }

        return true;
    }

    private BlockState pickCairnStone(
            RandomSource random, BlockState cobblestone, BlockState andesite, BlockState tuff
    ) {
        float roll = random.nextFloat();
        if (roll < 0.40F) {
            return cobblestone;
        }
        return roll < 0.72F ? andesite : tuff;
    }
}
