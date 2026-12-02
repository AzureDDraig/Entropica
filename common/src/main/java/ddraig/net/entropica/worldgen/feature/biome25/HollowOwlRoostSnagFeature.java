package ddraig.net.entropica.worldgen.feature.biome25;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #25 Feature 7: {@code frost_tomb_barrow_dead_owl_roost_snag}
 * Bark-stripped dead {@code Silver-Pine} / {@code Spruce} snag with horizontal roosting limbs
 * favored by {@code Barrow Crypt-Glow Owls}.
 */
public class HollowOwlRoostSnagFeature extends Feature<NoneFeatureConfiguration> {

    public HollowOwlRoostSnagFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 60 || rawOrigin.getY() >= level.getMaxY() - 14) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (gy == Integer.MIN_VALUE || Biome25FeatureHelper.isNearCatacombsStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        BlockState logY = Biome25FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState strippedY = Biome25FeatureHelper.strippedSilverPineLog(Direction.Axis.Y);
        Biome25FeatureHelper.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, gy, cz, Blocks.COARSE_DIRT.defaultBlockState(), Biome25FeatureHelper.necroticSoil(), 3);

        int height = 6 + random.nextInt(4); // 6..9 blocks
        for (int dy = 1; dy <= height; dy++) {
            Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + dy, cz,
                    (dy >= height - 2) ? strippedY : logY);
            if (dy == 2 || dy == 4) {
                Biome25FeatureHelper.tryAttachBarrowShelf(
                        level, centerChunk, cursor, cx, gy + dy, cz, Direction.Plane.HORIZONTAL.getRandomDirection(random));
            }
        }

        Direction roostA = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction roostB = roostA.getOpposite();
        BlockState branchA = Biome25FeatureHelper.strippedSilverPineLog(roostA.getAxis());
        BlockState branchB = Biome25FeatureHelper.strippedSilverPineLog(roostB.getAxis());
        Biome25FeatureHelper.safeSetBlock(
                level, centerChunk, cursor, cx + roostA.getStepX(), gy + height - 1, cz + roostA.getStepZ(), branchA);
        Biome25FeatureHelper.safeSetBlock(
                level, centerChunk, cursor, cx + roostA.getStepX() * 2, gy + height - 1, cz + roostA.getStepZ() * 2, branchA);
        if (height >= 7) {
            Biome25FeatureHelper.safeSetBlock(
                    level, centerChunk, cursor, cx + roostB.getStepX(), gy + height - 3, cz + roostB.getStepZ(), branchB);
        }
        return true;
    }
}
