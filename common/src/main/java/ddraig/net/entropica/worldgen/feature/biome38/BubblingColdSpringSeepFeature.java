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

/**
 * Biome #38 Feature #10: Bubbling Cold-Spring Seep ({@code whispering_grove_bubbling_cold_spring_seep}).
 * Builds a natural {@code Blocks.CALCITE}, {@code Blocks.TUFF}, and {@code abyssal_root_stone}
 * outcrop (height 2-3) trickling a cradled {@code Blocks.WATER} source cleanly into a watertight
 * 2x2 mossy basin.
 */
public class BubblingColdSpringSeepFeature extends Feature<NoneFeatureConfiguration> {

    public BubblingColdSpringSeepFeature(Codec<NoneFeatureConfiguration> codec) {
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
                int gy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, wx, anchorY, wz, 2, 3);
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

        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Build watertight 4x4 mossy rim enclosing the 2x2 water basin (s = 0..1, w = 0..1)
        for (int s = -1; s <= 2; s++) {
            for (int w = -1; w <= 2; w++) {
                int wx = ox + fx * s + sx * w;
                int wz = oz + fz * s + sz * w;
                boolean isPool = (s >= 0 && s <= 1 && w >= 0 && w <= 1);
                if (isPool) {
                    BlockState floorMat = ((s + w) % 2 == 0) ? calcite : rootStone;
                    Biome38FeatureHelper.fillFoundationDown(level, center, cursor, wx, basinY - 1, wz, rootStone, floorMat, 3);
                    for (int clearDy = 1; clearDy <= 3; clearDy++) {
                        cursor.set(wx, basinY + clearDy, wz);
                        if (!level.getBlockState(cursor).isAir()) {
                            Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, basinY + clearDy, wz, air);
                        }
                    }
                    Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, basinY, wz, water);
                } else {
                    BlockState rimMat = switch (random.nextInt(6)) {
                        case 0, 1 -> whisperMoss;
                        case 2 -> rootStone;
                        case 3 -> calcite;
                        case 4 -> tuff;
                        default -> vanillaMoss;
                    };
                    Biome38FeatureHelper.fillFoundationDown(level, center, cursor, wx, basinY, wz, rootStone, rimMat, 4);
                    cursor.set(wx, basinY + 1, wz);
                    if (Biome38FeatureHelper.isNaturalGroveGround(level.getBlockState(cursor))) {
                        Biome38FeatureHelper.safeSetBlock(level, center, cursor, wx, basinY + 1, wz, air);
                    }
                }
            }
        }

        // 2. Build natural calcite, tuff, and abyssal_root_stone outcrop ledge behind the basin (s = -2)
        for (int w = -1; w <= 2; w++) {
            int backX = ox + fx * (-2) + sx * w;
            int backZ = oz + fz * (-2) + sz * w;
            int colH = (w == 0 || w == 1) ? ledgeHeight : Math.max(2, ledgeHeight - 1);

            Biome38FeatureHelper.fillFoundationDown(level, center, cursor, backX, basinY, backZ, rootStone, rootStone, 4);
            for (int dy = 1; dy <= colH; dy++) {
                BlockState rock;
                if (dy == colH) {
                    rock = (w == 0 || random.nextBoolean()) ? whisperMoss : calcite;
                } else if (w == 0) {
                    rock = calcite;
                } else {
                    rock = random.nextBoolean() ? tuff : rootStone;
                }
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, backX, basinY + dy, backZ, rock);
            }
        }

        // Side cheeks at s = -1 cradling the spring source at (s = -1, w = 0, y = basinY + 1)
        int[][] cheeks = {{-1, -1}, {-1, 1}, {-1, 2}};
        for (int[] c : cheeks) {
            int cx = ox + fx * c[0] + sx * c[1];
            int cz = oz + fz * c[0] + sz * c[1];
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, cx, basinY, cz, rootStone);
            BlockState cheekBlock = (c[1] == 1) ? calcite : (random.nextBoolean() ? tuff : rootStone);
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, cx, basinY + 1, cz, cheekBlock);
            if (c[1] == -1 || (c[1] == 1 && ledgeHeight == 3)) {
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, cx, basinY + 2, cz, whisperMoss);
            }
        }

        // Spring lip and cradled Blocks.WATER source at (s = -1, w = 0, y = basinY + 1)
        int spoutX = ox + fx * (-1);
        int spoutZ = oz + fz * (-1);
        Biome38FeatureHelper.safeSetBlock(level, center, cursor, spoutX, basinY, spoutZ, calcite);
        Biome38FeatureHelper.safeSetBlock(level, center, cursor, spoutX, basinY + 1, spoutZ, water);
        cursor.set(spoutX, basinY + 2, spoutZ);
        if (!level.getBlockState(cursor).isAir()) {
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, spoutX, basinY + 2, spoutZ, air);
        }

        // Open outflow face at (s = 0, w = 0, y = basinY + 1) directly over the 2x2 basin
        Biome38FeatureHelper.safeSetBlock(level, center, cursor, ox, basinY + 1, oz, air);

        // Optional sparse hush_bell_lily or whisper_reed on front mossy rim
        int frontX = ox + fx * 2;
        int frontZ = oz + fz * 2;
        if (random.nextBoolean()) {
            Biome38FeatureHelper.tryPlaceWhisperReed(level, center, cursor, random,
                    frontX, basinY + 1, frontZ, random.nextBoolean());
        } else {
            Biome38FeatureHelper.tryPlaceGroveFlora(level, center, cursor, random,
                    frontX, basinY + 1, frontZ, "hush_bell_lily");
        }

        return true;
    }
}
