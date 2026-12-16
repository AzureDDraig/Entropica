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

/**
 * Biome #37 Feature #10: Vitae Spring-Stone Seep ({@code mossy_meadow_vitae_spring_stone_seep}).
 * Builds a natural {@code vitae_spring_stone}, {@code Blocks.CALCITE}, and {@code overgrown_stone}
 * rock outcrop ledge (height 2-3) trickling a {@code Blocks.WATER} spring source cleanly into a
 * watertight 2x2 mossy basin.
 */
public class VitaeSpringStoneSeepFeature extends Feature<NoneFeatureConfiguration> {

    public VitaeSpringStoneSeepFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int anchorY = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (anchorY == Integer.MIN_VALUE || anchorY <= level.getMinY() + 5 || anchorY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        Direction flowDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction sideDir = flowDir.getClockWise();
        int fx = flowDir.getStepX();
        int fz = flowDir.getStepZ();
        int sx = sideDir.getStepX();
        int sz = sideDir.getStepZ();

        int basinY = anchorY;
        for (int s = -2; s <= 2; s++) {
            for (int w = -1; w <= 2; w++) {
                int wx = ox + fx * s + sx * w;
                int wz = oz + fz * s + sz * w;
                int gy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, wx, anchorY, wz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - anchorY) > 2) {
                    return false;
                }
                basinY = Math.min(basinY, gy);
            }
        }
        if (basinY <= level.getMinY() + 4) {
            return false;
        }

        int ledgeHeight = 2 + random.nextInt(2); // 2..3 blocks above basinY

        BlockState springStone = Biome37FeatureHelper.vitaeSpringStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Build watertight 4x4 mossy rim enclosing the 2x2 basin (s = 0..1, w = 0..1)
        for (int s = -1; s <= 2; s++) {
            for (int w = -1; w <= 2; w++) {
                int wx = ox + fx * s + sx * w;
                int wz = oz + fz * s + sz * w;
                boolean isPool = (s >= 0 && s <= 1 && w >= 0 && w <= 1);
                if (isPool) {
                    BlockState floorMat = ((s + w) % 2 == 0) ? springStone : calcite;
                    Biome37FeatureHelper.fillFoundationDown(level, center, cursor, wx, basinY - 1, wz, overgrown, floorMat, 3);
                    for (int clearDy = 1; clearDy <= 3; clearDy++) {
                        cursor.set(wx, basinY + clearDy, wz);
                        if (!level.getBlockState(cursor).isAir()) {
                            Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, basinY + clearDy, wz, air);
                        }
                    }
                    Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, basinY, wz, water);
                } else {
                    BlockState rimMat = switch (random.nextInt(5)) {
                        case 0, 1 -> vitaeMoss;
                        case 2 -> overgrown;
                        case 3 -> springStone;
                        default -> (random.nextBoolean() ? calcite : vanillaMoss);
                    };
                    Biome37FeatureHelper.fillFoundationDown(level, center, cursor, wx, basinY, wz, overgrown, rimMat, 4);
                    cursor.set(wx, basinY + 1, wz);
                    if (Biome37FeatureHelper.isNaturalMeadowGround(level.getBlockState(cursor))) {
                        Biome37FeatureHelper.safeSetBlock(level, center, cursor, wx, basinY + 1, wz, air);
                    }
                }
            }
        }

        // 2. Build natural rock outcrop ledge behind the basin (s = -2..-1, height 2..3)
        for (int w = -1; w <= 2; w++) {
            int backX = ox + fx * (-2) + sx * w;
            int backZ = oz + fz * (-2) + sz * w;
            int colH = (w == 0 || w == 1) ? ledgeHeight : Math.max(2, ledgeHeight - 1);

            Biome37FeatureHelper.fillFoundationDown(level, center, cursor, backX, basinY, backZ, overgrown, overgrown, 4);
            for (int dy = 1; dy <= colH; dy++) {
                BlockState rock;
                if (dy == colH) {
                    rock = (w == 0 || random.nextBoolean()) ? vitaeMoss : springStone;
                } else if (w == 0) {
                    rock = springStone;
                } else {
                    rock = random.nextBoolean() ? calcite : overgrown;
                }
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, backX, basinY + dy, backZ, rock);
            }
        }

        // Side cheeks at s = -1 cradling the spring source at (s = -1, w = 0, y = basinY + 1)
        int[][] cheeks = {{-1, -1}, {-1, 1}, {-1, 2}};
        for (int[] c : cheeks) {
            int cx = ox + fx * c[0] + sx * c[1];
            int cz = oz + fz * c[0] + sz * c[1];
            Biome37FeatureHelper.safeSetBlock(level, center, cursor, cx, basinY, cz, springStone);
            BlockState cheekBlock = (c[1] == 1) ? springStone : (random.nextBoolean() ? calcite : overgrown);
            Biome37FeatureHelper.safeSetBlock(level, center, cursor, cx, basinY + 1, cz, cheekBlock);
            if (c[1] == -1 || (c[1] == 1 && ledgeHeight == 3)) {
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, cx, basinY + 2, cz, vitaeMoss);
            }
        }

        // Place spring lip and cradled Blocks.WATER source at (s = -1, w = 0, y = basinY + 1)
        int spoutX = ox + fx * (-1);
        int spoutZ = oz + fz * (-1);
        Biome37FeatureHelper.safeSetBlock(level, center, cursor, spoutX, basinY, spoutZ, springStone);
        Biome37FeatureHelper.safeSetBlock(level, center, cursor, spoutX, basinY + 1, spoutZ, water);
        cursor.set(spoutX, basinY + 2, spoutZ);
        if (!level.getBlockState(cursor).isAir()) {
            Biome37FeatureHelper.safeSetBlock(level, center, cursor, spoutX, basinY + 2, spoutZ, air);
        }

        // Ensure open outflow face at (s = 0, w = 0, y = basinY + 1) directly over the 2x2 basin
        int dropX = ox;
        int dropZ = oz;
        Biome37FeatureHelper.safeSetBlock(level, center, cursor, dropX, basinY + 1, dropZ, air);

        // Optional sparse bloom along front mossy rim
        int frontX = ox + fx * 2;
        int frontZ = oz + fz * 2;
        Biome37FeatureHelper.tryPlaceMeadowFlora(level, center, cursor, random,
                frontX, basinY + 1, frontZ, random.nextBoolean() ? "auroral_buttercup" : "vitae_orchid");

        return true;
    }
}
