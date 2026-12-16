package ddraig.net.entropica.worldgen.feature.biome37;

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
 * Biome #37 Feature #8: Pollen-Breeze Bee-Tree Knoll ({@code mossy_meadow_pollen_breeze_bee_tree_knoll}).
 * Raises a gentle {@code overgrown_stone} and {@code vitae_moss} knoll (height 1-2) crowned by a
 * solitary gnarly mossy Oak (100% full log and wood cubes) bearing a {@code Blocks.BEE_NEST} and
 * 2-3 sparse {@code auroral_buttercup} and {@code sun_dew_clover} blooms below.
 */
public class PollenBreezeBeeTreeKnollFeature extends Feature<NoneFeatureConfiguration> {

    public PollenBreezeBeeTreeKnollFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 7, oz - 7)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 7, oz + 7)) {
            return false;
        }

        int baseY = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 15 >= level.getMaxY() - 2) {
            return false;
        }

        int knollH = 1 + random.nextInt(2); // 1..2
        int knollTopY = baseY + knollH;
        int trunkH = 7 + random.nextInt(3); // 7..9 above knollTopY

        for (int dy = 1; dy <= knollH + trunkH + 1; dy++) {
            cursor.set(ox, baseY + dy, oz);
            if (!Biome37FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState oakLogY = Biome37FeatureHelper.oakLog(Direction.Axis.Y);
        BlockState oakWoodY = Biome37FeatureHelper.oakWood(Direction.Axis.Y);
        BlockState oakWoodX = Biome37FeatureHelper.oakWood(Direction.Axis.X);
        BlockState oakWoodZ = Biome37FeatureHelper.oakWood(Direction.Axis.Z);
        BlockState oakLeaves = Biome37FeatureHelper.oakLeaves();

        // Build gentle overgrown_stone & vitae_moss knoll (radius 3, height 1-2)
        List<int[]> skirtSpots = new ArrayList<>();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > 10) {
                    continue;
                }
                int wx = ox + dx;
                int wz = oz + dz;
                int gy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, wx, baseY, wz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                    continue;
                }

                int colTopY;
                if (distSq <= 2) {
                    colTopY = baseY + knollH;
                } else if (distSq <= 6) {
                    colTopY = baseY + 1;
                } else {
                    colTopY = gy;
                }

                Biome37FeatureHelper.fillFoundationDown(level, center, cursor, wx, gy, wz, overgrown, overgrown, 3);
                for (int y = gy + 1; y < colTopY; y++) {
                    Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, y, wz, overgrown);
                }

                BlockState cap = switch (random.nextInt(6)) {
                    case 0, 1, 2 -> vitaeMoss;
                    case 3 -> overgrown;
                    case 4 -> vanillaMoss;
                    default -> grassBlock;
                };
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, colTopY, wz, cap);

                if (distSq >= 3 && distSq <= 9) {
                    skirtSpots.add(new int[]{wx, colTopY, wz});
                }
            }
        }

        // Gnarly mossy Oak trunk & root flares (100% full cubes)
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextBoolean()) {
                Biome37FeatureHelper.safeSetSoft(level, center, cursor,
                        ox + dir.getStepX(), knollTopY + 1, oz + dir.getStepZ(),
                        random.nextBoolean() ? oakWoodY : vitaeMoss);
            }
        }

        for (int dy = 0; dy <= trunkH - 1; dy++) {
            Biome37FeatureHelper.safeSetBlock(level, center, cursor, ox, knollTopY + dy, oz,
                    dy == trunkH - 1 ? oakWoodY : oakLogY);
        }

        // Spreading horizontal boughs starting >= 4 blocks above knollTopY
        int boughY = knollTopY + 4;
        Direction beeDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int sx = dir.getStepX();
            int sz = dir.getStepZ();
            BlockState limb = (dir.getAxis() == Direction.Axis.X) ? oakWoodX : oakWoodZ;
            int yArm = (dir == beeDir) ? boughY : (boughY + (dir.get2DDataValue() & 1));
            int reach = (dir == beeDir) ? 2 : (1 + random.nextInt(2));

            for (int r = 1; r <= reach; r++) {
                int bx = ox + sx * r;
                int bz = oz + sz * r;
                if (!Biome37FeatureHelper.isBoughClearOfSlope(level, cursor, bx, yArm, bz)) {
                    break;
                }
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, bx, yArm, bz, r == reach ? oakWoodY : limb);
            }
        }

        // Lush mossy Oak crown
        int crownY = knollTopY + trunkH - 1;
        for (int dy = -2; dy <= 2; dy++) {
            int ly = crownY + dy;
            if (ly < boughY) {
                continue;
            }
            double rad = switch (dy) {
                case -2 -> 2.8D;
                case -1 -> 3.4D;
                case 0 -> 3.1D;
                case 1 -> 2.3D;
                default -> 1.4D;
            };
            int b = (int) Math.ceil(rad);
            for (int dx = -b; dx <= b; dx++) {
                for (int dz = -b; dz <= b; dz++) {
                    if (dx * dx + dz * dz <= rad * rad) {
                        Biome37FeatureHelper.safeSetLeaf(level, center, cursor, ox + dx, ly, oz + dz, oakLeaves);
                    }
                }
            }
        }

        // Guaranteed Blocks.BEE_NEST hung beneath beeDir bough at boughY - 1
        int nestX = ox + beeDir.getStepX();
        int nestZ = oz + beeDir.getStepZ();
        int nestY = boughY - 1;
        Biome37FeatureHelper.safeSetBlock(level, center, cursor, nestX, boughY, nestZ,
                beeDir.getAxis() == Direction.Axis.X ? oakWoodX : oakWoodZ);
        Biome37FeatureHelper.safeSetBlock(level, center, cursor, nestX, nestY, nestZ,
                Biome37FeatureHelper.beeNest(beeDir));

        // 1-2 short moss_curtain_vine strands at outer rim
        Direction oppDir = beeDir.getOpposite();
        Biome37FeatureHelper.hangMossCurtainVineDirect(level, center, cursor, random,
                ox + oppDir.getStepX() * 2, crownY - 2, oz + oppDir.getStepZ() * 2, 2);

        // 2-3 sparse auroral_buttercup / sun_dew_clover blooms below on the knoll skirt
        int targetFlowers = 2 + random.nextInt(2); // 2..3
        int flowersPlaced = 0;
        if (!skirtSpots.isEmpty()) {
            int startIdx = random.nextInt(skirtSpots.size());
            int step = Math.max(1, skirtSpots.size() / (targetFlowers + 1));
            for (int k = 0; k < skirtSpots.size() && flowersPlaced < targetFlowers; k++) {
                int[] spot = skirtSpots.get((startIdx + k * step) % skirtSpots.size());
                String floraId = ((flowersPlaced & 1) == 0) ? "auroral_buttercup" : "sun_dew_clover";
                if (Biome37FeatureHelper.tryPlaceMeadowFloraDirect(
                        level, center, cursor, random, spot[0], spot[1] + 1, spot[2], floraId)) {
                    flowersPlaced++;
                }
            }
        }

        return true;
    }
}
