package ddraig.net.entropica.worldgen.feature.biome38;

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
 * Biome #38 Feature #3: Mirror-Spring Cenote ({@code whispering_grove_mirror_spring_cenote}).
 * Carves a watertight recessed crystal-clear {@code Blocks.WATER} woodland spring pool (radius 3,
 * depth 2) rimmed in {@code abyssal_root_stone}, {@code whispering_moss}, and {@code abyssal_lichen},
 * accented with sparse 1-tall and 2-tall {@code whisper_reed} clumps along the rim and shallow shelf.
 */
public class MirrorSpringCenoteFeature extends Feature<NoneFeatureConfiguration> {

    public MirrorSpringCenoteFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome38FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome38FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int anchorY = Biome38FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (anchorY == Integer.MIN_VALUE || anchorY <= level.getMinY() + 6) {
            return false;
        }

        int waterY = anchorY;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int checkY = Biome38FeatureHelper.findGroundYNear(
                    level, center, cursor, ox + dir.getStepX() * 3, anchorY, oz + dir.getStepZ() * 3, 2, 3);
            if (checkY == Integer.MIN_VALUE || Math.abs(checkY - anchorY) > 2) {
                return false;
            }
            waterY = Math.min(waterY, checkY);
        }
        if (waterY <= level.getMinY() + 6) {
            return false;
        }

        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState clay = Blocks.CLAY.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        List<int[]> rimSpots = new ArrayList<>();
        List<int[]> stoneRimSpots = new ArrayList<>();
        List<int[]> shallowShelfSpots = new ArrayList<>();

        // Sculpt watertight radius-3, depth-2 cenote spring and root-stone / moss collar
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 14) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;

                if (distSq <= 6) {
                    // Pool interior: 2 blocks deep in cenote core, 1 block deep on outer shelf
                    int localDepth = (distSq <= 3) ? 2 : 1;

                    for (int clearDy = 1; clearDy <= 3; clearDy++) {
                        cursor.set(wx, waterY + clearDy, wz);
                        if (!level.getBlockState(cursor).isAir()) {
                            Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + clearDy, wz, air);
                        }
                    }

                    BlockState floorMat = switch (random.nextInt(4)) {
                        case 0, 1 -> rootStone;
                        case 2 -> calcite;
                        default -> clay;
                    };
                    Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - localDepth, wz, floorMat);
                    Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - localDepth - 1, wz, rootStone);
                    if (localDepth == 1) {
                        Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 2, wz, rootStone);
                        shallowShelfSpots.add(new int[]{wx, wz});
                    }

                    for (int d = 0; d < localDepth; d++) {
                        Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - d, wz, water);
                    }
                } else {
                    // Watertight rim of abyssal_root_stone and whispering_moss sealing both water levels
                    boolean useStoneTop = (random.nextInt(10) < 6);
                    BlockState rimTop = useStoneTop ? rootStone : whisperMoss;

                    Biome38FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY, wz, rootStone, rimTop, 4);
                    Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 1, wz, rootStone);
                    Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 2, wz, rootStone);

                    cursor.set(wx, waterY + 1, wz);
                    if (Biome38FeatureHelper.isNaturalGroveGround(level.getBlockState(cursor))) {
                        Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + 1, wz, air);
                    }

                    if (distSq <= 11) {
                        rimSpots.add(new int[]{wx, wz});
                        if (useStoneTop) {
                            stoneRimSpots.add(new int[]{wx, wz});
                        }
                    }
                }
            }
        }

        // Sparse 1-tall and 2-tall whisper_reed clumps along the rim and shallow shelf
        int reedsPlaced = 0;
        int targetReeds = 2 + random.nextInt(3); // 2..4 sparse stalks
        if (!rimSpots.isEmpty()) {
            int startIdx = random.nextInt(rimSpots.size());
            int step = Math.max(1, rimSpots.size() / (targetReeds + 1));
            for (int k = 0; k < rimSpots.size() && reedsPlaced < targetReeds; k++) {
                int[] spot = rimSpots.get((startIdx + k * step) % rimSpots.size());
                boolean twoTall = ((reedsPlaced & 1) == 0);
                if (Biome38FeatureHelper.tryPlaceWhisperReedDirect(
                        level, center, cursor, spot[0], waterY + 1, spot[1], twoTall) > 0) {
                    reedsPlaced++;
                }
            }
        }
        if (!shallowShelfSpots.isEmpty() && random.nextBoolean()) {
            int[] shelf = shallowShelfSpots.get(random.nextInt(shallowShelfSpots.size()));
            Biome38FeatureHelper.tryPlaceWhisperReedDirect(level, center, cursor, shelf[0], waterY, shelf[1], true);
        }

        // Glowing abyssal_lichen patches clinging to damp abyssal_root_stone rim ledges
        int lichenPlaced = 0;
        int targetLichen = 2 + random.nextInt(2);
        for (int k = 0; k < stoneRimSpots.size() && lichenPlaced < targetLichen; k++) {
            int[] stSpot = stoneRimSpots.get((k * 3 + 1) % stoneRimSpots.size());
            if (Biome38FeatureHelper.tryPlaceAbyssalLichenDirect(
                    level, center, cursor, stSpot[0], waterY + 1, stSpot[1], Direction.DOWN)) {
                lichenPlaced++;
            }
        }

        return true;
    }
}
