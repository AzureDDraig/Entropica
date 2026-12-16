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
 * Biome #37 Feature #7: Moss-Hollow Fallen Nurse Log ({@code mossy_meadow_moss_hollow_fallen_nurse_log}).
 * Lays a sideways X- or Z-axis fallen {@code Blocks.OAK_LOG} or {@code materia_echo_log} (length 5-7)
 * resting on the meadow floor, draped on top with {@code vitae_moss} cubes and lined along its sides
 * with horizontally oriented {@code spore_fungal_shelf_cap} brackets.
 */
public class MossHollowFallenNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public MossHollowFallenNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int baseY = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 4 >= level.getMaxY() - 2) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis axis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        int len = 5 + random.nextInt(3); // 5..7 blocks long
        int start = -(len / 2);

        for (int i = 0; i < len; i++) {
            int s = start + i;
            int lx = ox + (alongX ? s : 0);
            int lz = oz + (alongX ? 0 : s);
            int fy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, lx, baseY, lz, 2, 3);
            if (fy == Integer.MIN_VALUE || Math.abs(fy - baseY) > 2) {
                return false;
            }
            cursor.set(lx, baseY + 1, lz);
            if (!Biome37FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        boolean useEcho = random.nextBoolean();
        BlockState logState = useEcho
                ? Biome37FeatureHelper.materiaEchoLog(axis)
                : Biome37FeatureHelper.oakLog(axis);
        BlockState woodEndState = useEcho
                ? Biome37FeatureHelper.materiaEchoWood(axis)
                : Biome37FeatureHelper.oakWood(axis);
        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();

        // Cushion bed + sideways fallen nurse trunk
        int topMossCount = 0;
        for (int i = 0; i < len; i++) {
            int s = start + i;
            int lx = ox + (alongX ? s : 0);
            int lz = oz + (alongX ? 0 : s);

            BlockState bedCap = (i % 2 == 0) ? vitaeMoss : overgrown;
            Biome37FeatureHelper.fillFoundationDown(level, center, cursor, lx, baseY, lz, overgrown, bedCap, 3);

            BlockState seg = (i == 0) ? woodEndState : logState;
            Biome37FeatureHelper.safeSetBlock(level, center, cursor, lx, baseY + 1, lz, seg);

            // Drape vitae_moss cubes along the top spine of the nurse log
            if (i == 1 || i == len / 2 || (i > 0 && i < len - 1 && random.nextInt(3) == 0)) {
                Biome37FeatureHelper.safeSetSoft(level, center, cursor, lx, baseY + 2, lz, vitaeMoss);
                topMossCount++;
            }

            // Soft moss apron along the grounded sides
            for (int side = -1; side <= 1; side += 2) {
                if (random.nextInt(3) == 0) {
                    int mx = lx + (alongX ? 0 : side);
                    int mz = lz + (alongX ? side : 0);
                    int my = Biome37FeatureHelper.findGroundYNear(level, center, cursor, mx, baseY, mz, 1, 2);
                    if (my != Integer.MIN_VALUE && Math.abs(my - baseY) <= 1) {
                        Biome37FeatureHelper.fillFoundationDown(level, center, cursor, mx, my, mz,
                                overgrown, random.nextBoolean() ? vitaeMoss : vanillaMoss, 2);
                    }
                }
            }
        }
        if (topMossCount == 0) {
            Biome37FeatureHelper.safeSetSoft(level, center, cursor, ox, baseY + 2, oz, vitaeMoss);
        }

        // Attach spore_fungal_shelf_cap brackets along the horizontal sides facing outward from the log
        Direction sideA = alongX ? Direction.NORTH : Direction.WEST;
        Direction sideB = alongX ? Direction.SOUTH : Direction.EAST;
        Direction[] sides = {sideA, sideB};

        int shelvesPlaced = 0;
        int targetShelves = 2 + random.nextInt(3); // 2..4 brackets
        for (int i = 1; i < len - 1 && shelvesPlaced < targetShelves; i++) {
            int s = start + i;
            int lx = ox + (alongX ? s : 0);
            int lz = oz + (alongX ? 0 : s);
            Direction chosenSide = sides[(i + random.nextInt(2)) & 1];
            int sx = lx + chosenSide.getStepX();
            int sz = lz + chosenSide.getStepZ();
            cursor.set(sx, baseY + 1, sz);
            if (level.getBlockState(cursor).isAir()) {
                Biome37FeatureHelper.safeSetBlock(level, center, cursor, sx, baseY + 1, sz,
                        Biome37FeatureHelper.sporeFungalShelfCap(chosenSide));
                shelvesPlaced++;
            }
        }
        if (shelvesPlaced == 0) {
            for (Direction d : sides) {
                int sx = ox + d.getStepX();
                int sz = oz + d.getStepZ();
                cursor.set(sx, baseY + 1, sz);
                if (level.getBlockState(cursor).isAir()) {
                    Biome37FeatureHelper.safeSetBlock(level, center, cursor, sx, baseY + 1, sz,
                            Biome37FeatureHelper.sporeFungalShelfCap(d));
                    break;
                }
            }
        }

        // Sparse clover or mushroom sprout beside the mossy trunk
        int fx = ox + sideA.getStepX();
        int fz = oz + sideA.getStepZ();
        int fy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, fx, baseY, fz, 1, 2);
        if (fy != Integer.MIN_VALUE) {
            Biome37FeatureHelper.tryPlaceMeadowFlora(level, center, cursor, random, fx, fy + 1, fz,
                    random.nextBoolean() ? "verdant_parasol_mushroom" : "sun_dew_clover");
        }

        return true;
    }
}
