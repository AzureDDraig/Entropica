package ddraig.net.entropica.worldgen.feature.biome46;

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
 * Biome #46 Feature #11: Sun-Dappled Mossy Glade Boulder ({@code shimmering_glade_mossy_boulder}).
 *
 * <p>Pure-cube {@code 3x3x3} {@link Blocks#STONE} + {@code entropica:overgrown_stone} +
 * {@code entropica:vitae_moss} sun-dappled erratic boulder ({@code 0} cobblestone, {@code 0} bricks,
 * {@code 0} tiles, {@code 0} stairs, {@code 0} fences).
 */
public class ShimmeringGladeMossyBoulderFeature extends Feature<NoneFeatureConfiguration> {

    public ShimmeringGladeMossyBoulderFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeMossyBoulderFeature() {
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
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox - 3, oz - 3)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + 3, oz + 3)) {
            return false;
        }

        int baseY = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (baseY == Integer.MIN_VALUE || baseY + 4 >= level.getMaxY() - 2) {
            return false;
        }

        // Verify surrounding 3x3 sits on reasonable glade terrain (no cliff drop > 2)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int gy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, ox + dx, baseY, oz + dz, 2, 2);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                    return false;
                }
            }
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState overgrown = Biome46FeatureHelper.overgrownStone();
        BlockState vitaeMoss = Biome46FeatureHelper.vitaeMoss();

        // Pure-cube 3x3x3 sun-dappled erratic boulder (dy = 0 embedded base, dy = 1 main waist, dy = 2 mossy crown)
        int omitCornerX = random.nextBoolean() ? 1 : -1;
        int omitCornerZ = random.nextBoolean() ? 1 : -1;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean isCorner = Math.abs(dx) == 1 && Math.abs(dz) == 1;
                if (isCorner && dx == omitCornerX && dz == omitCornerZ) {
                    continue; // natural erratic boulder asymmetry
                }

                int px = ox + dx;
                int pz = oz + dz;

                // Layer 0 (embedded base at baseY) + solid stone foundation downward
                BlockState baseMat = isCorner ? stone : overgrown;
                Biome46FeatureHelper.fillFoundationDown(level, center, cursor, px, baseY, pz, stone, baseMat, 3);

                // Layer 1 (main 3x3 boulder body at baseY + 1)
                BlockState midMat = (dx == 0 && dz == 0)
                        ? stone
                        : (random.nextInt(3) == 0 ? stone : overgrown);
                Biome46FeatureHelper.safeSetSoft(level, center, cursor, px, baseY + 1, pz, midMat);

                // Layer 2 (sun-dappled mossy crown at baseY + 2, skipping outer corners for rounded boulder silhouette)
                if (!isCorner || (dx == -omitCornerX && dz == -omitCornerZ && random.nextInt(3) == 0)) {
                    BlockState topMat = (dx == 0 && dz == 0 || random.nextBoolean()) ? vitaeMoss : overgrown;
                    Biome46FeatureHelper.safeSetSoft(level, center, cursor, px, baseY + 2, pz, topMat);
                }
            }
        }

        if (random.nextBoolean()) {
            Biome46FeatureHelper.tryPlaceGladeFlora(
                    level, center, cursor, ox, baseY + 3, oz, Biome46FeatureHelper.sunDewClover());
        }

        // Single sunlit glade bloom tucked beside the mossy boulder base
        Direction[] horiz = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        Direction bloomSide = horiz[random.nextInt(horiz.length)];
        int bx = ox + bloomSide.getStepX() * 2;
        int bz = oz + bloomSide.getStepZ() * 2;
        int bgy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, bx, baseY, bz, 1, 2);
        if (bgy != Integer.MIN_VALUE) {
            BlockState bloom = random.nextBoolean()
                    ? Biome46FeatureHelper.shimmerpetal()
                    : Biome46FeatureHelper.amberNectarBlossom();
            Biome46FeatureHelper.tryPlaceGladeFlora(level, center, cursor, bx, bgy + 1, bz, bloom);
        }

        return true;
    }
}
