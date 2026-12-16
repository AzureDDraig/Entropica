package ddraig.net.entropica.worldgen.feature.biome39;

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

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #39 Feature #4: Magnetic Iron-Sand Blowout ({@code static_steppe_magnetic_iron_sand_blowout}).
 * Sculpts a wind-scoured shallow crescent patch (5-7 blocks) of {@code magnetic_iron_sand} and
 * {@code Blocks.GRAVEL} strictly backed underneath by solid {@code steppe_turf_stone} and
 * {@code Blocks.STONE} so gravity sand never collapses into caves, edged with 1-3 sparse
 * {@code static_spear_grass}.
 */
public class MagneticIronSandBlowoutFeature extends Feature<NoneFeatureConfiguration> {

    public MagneticIronSandBlowoutFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome39FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome39FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int anchorY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (anchorY == Integer.MIN_VALUE || anchorY <= level.getMinY() + 6 || anchorY >= level.getMaxY() - 4) {
            return false;
        }

        Direction windDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction crossDir = windDir.getClockWise();
        int wxStep = windDir.getStepX();
        int wzStep = windDir.getStepZ();
        int cxStep = crossDir.getStepX();
        int czStep = crossDir.getStepZ();

        int span = 5 + random.nextInt(3); // 5..7 blocks across crescent arc
        int half = span / 2;

        BlockState ironSand = Biome39FeatureHelper.magneticIronSand();
        BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        List<int[]> edgeGrassCandidates = new ArrayList<>();
        int placedSandOrGravel = 0;

        for (int u = -half; u <= -half + span - 1; u++) {
            int absU = Math.abs(u);
            // Crescent belly curves leeward at outer horns
            int hornShift = (absU >= half - 1) ? 1 : 0;
            int width = (absU == 0 || (absU == 1 && span >= 6)) ? 2 : 1;

            for (int v = 0; v < width; v++) {
                int bx = ox + cxStep * u + wxStep * (hornShift + v);
                int bz = oz + czStep * u + wzStep * (hornShift + v);

                int gy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, bx, anchorY, bz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - anchorY) > 2) {
                    continue;
                }

                boolean isHornOrOuter = (absU == half || (v == width - 1 && absU >= 1 && random.nextInt(3) == 0));
                BlockState surfaceMat = isHornOrOuter ? gravel : ironSand;

                Biome39FeatureHelper.placeSupportedGravityBlock(level, center, cursor, bx, gy, bz, surfaceMat);
                cursor.set(bx, gy + 1, bz);
                if (!level.getBlockState(cursor).isAir()) {
                    Biome39FeatureHelper.safeSetBlock(level, center, cursor, bx, gy + 1, bz, air);
                }
                placedSandOrGravel++;

                if (isHornOrOuter) {
                    edgeGrassCandidates.add(new int[]{bx, gy + 1, bz});
                }
            }

            // Collect windward and leeward turf/gravel rim cells for sparse static_spear_grass
            int rimWindwardX = ox + cxStep * u + wxStep * (hornShift - 1);
            int rimWindwardZ = oz + czStep * u + wzStep * (hornShift - 1);
            int rwy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, rimWindwardX, anchorY, rimWindwardZ, 2, 2);
            if (rwy != Integer.MIN_VALUE && Math.abs(rwy - anchorY) <= 2) {
                if (absU == half - 1) {
                    Biome39FeatureHelper.placeSupportedGravityBlock(
                            level, center, cursor, rimWindwardX, rwy, rimWindwardZ, gravel);
                }
                edgeGrassCandidates.add(new int[]{rimWindwardX, rwy + 1, rimWindwardZ});
            }
        }

        if (placedSandOrGravel < 4) {
            return false;
        }

        // Edge with 1-3 sparse static_spear_grass tufts
        int targetGrass = 1 + random.nextInt(3); // 1..3 tufts
        int placedGrass = 0;
        if (!edgeGrassCandidates.isEmpty()) {
            int start = random.nextInt(edgeGrassCandidates.size());
            int step = Math.max(1, edgeGrassCandidates.size() / (targetGrass + 1));
            for (int i = 0; i < edgeGrassCandidates.size() && placedGrass < targetGrass; i++) {
                int[] spot = edgeGrassCandidates.get((start + i * step) % edgeGrassCandidates.size());
                if (Biome39FeatureHelper.tryPlaceStaticSpearGrassDirect(
                        level, center, cursor, spot[0], spot[1], spot[2])) {
                    placedGrass++;
                }
            }
        }

        return true;
    }
}
