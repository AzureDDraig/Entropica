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
 * Biome #38 Feature #6: Hollow Fallen Cypress Nurse Log ({@code whispering_grove_hollow_fallen_cypress_nurse_log}).
 * Lays a sideways X- or Z-axis fallen {@code abyssal_spore_cypress_log} (length 5-7) resting on the
 * forest floor, draped on top with {@code whispering_moss} cubes and accented along its sides with
 * horizontally oriented {@code spore_fungal_shelf_cap} brackets and {@code abyssal_lichen}.
 */
public class HollowFallenCypressNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public HollowFallenCypressNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome38FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome38FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int baseY = Biome38FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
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
            int fy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, lx, baseY, lz, 2, 3);
            if (fy == Integer.MIN_VALUE || Math.abs(fy - baseY) > 2) {
                return false;
            }
            cursor.set(lx, baseY + 1, lz);
            if (!Biome38FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState cypressLog = Biome38FeatureHelper.abyssalSporeCypressLog(axis);
        BlockState cypressWood = Biome38FeatureHelper.abyssalSporeCypressWood(axis);
        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();

        // Cushion bed + sideways fallen abyssal_spore_cypress_log trunk
        int topMossCount = 0;
        for (int i = 0; i < len; i++) {
            int s = start + i;
            int lx = ox + (alongX ? s : 0);
            int lz = oz + (alongX ? 0 : s);

            BlockState bedCap = (i % 2 == 0) ? whisperMoss : rootStone;
            Biome38FeatureHelper.fillFoundationDown(level, center, cursor, lx, baseY, lz, rootStone, bedCap, 3);

            BlockState seg = (i == 0) ? cypressWood : cypressLog;
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, lx, baseY + 1, lz, seg);

            // Drape whispering_moss cubes along the top spine of the nurse log
            if (i == 1 || i == len / 2 || (i > 0 && i < len - 1 && random.nextInt(3) == 0)) {
                Biome38FeatureHelper.safeSetSoft(level, center, cursor, lx, baseY + 2, lz, whisperMoss);
                topMossCount++;
            }

            // Soft mossy root apron along the grounded sides
            for (int side = -1; side <= 1; side += 2) {
                if (random.nextInt(3) == 0) {
                    int mx = lx + (alongX ? 0 : side);
                    int mz = lz + (alongX ? side : 0);
                    int my = Biome38FeatureHelper.findGroundYNear(level, center, cursor, mx, baseY, mz, 1, 2);
                    if (my != Integer.MIN_VALUE && Math.abs(my - baseY) <= 1) {
                        Biome38FeatureHelper.fillFoundationDown(level, center, cursor, mx, my, mz,
                                rootStone, random.nextBoolean() ? whisperMoss : vanillaMoss, 2);
                    }
                }
            }
        }
        if (topMossCount == 0) {
            Biome38FeatureHelper.safeSetSoft(level, center, cursor, ox, baseY + 2, oz, whisperMoss);
        }

        // Accent horizontal sides with spore_fungal_shelf_cap brackets and abyssal_lichen
        Direction sideA = alongX ? Direction.NORTH : Direction.WEST;
        Direction sideB = alongX ? Direction.SOUTH : Direction.EAST;
        Direction[] sides = {sideA, sideB};

        int shelvesPlaced = 0;
        int lichenPlaced = 0;
        for (int i = 1; i < len - 1; i++) {
            int s = start + i;
            int lx = ox + (alongX ? s : 0);
            int lz = oz + (alongX ? 0 : s);

            Direction primarySide = sides[(i + random.nextInt(2)) & 1];
            Direction oppositeSide = (primarySide == sideA) ? sideB : sideA;

            int sx = lx + primarySide.getStepX();
            int sz = lz + primarySide.getStepZ();
            cursor.set(sx, baseY + 1, sz);
            if (shelvesPlaced < 3 && level.getBlockState(cursor).isAir()) {
                Biome38FeatureHelper.safeSetBlock(level, center, cursor, sx, baseY + 1, sz,
                        Biome38FeatureHelper.sporeFungalShelfCap(primarySide));
                shelvesPlaced++;
            }

            if (lichenPlaced < 2 && (i == 1 || random.nextBoolean())) {
                int ax = lx + oppositeSide.getStepX();
                int az = lz + oppositeSide.getStepZ();
                if (Biome38FeatureHelper.tryPlaceAbyssalLichenDirect(
                        level, center, cursor, ax, baseY + 1, az, oppositeSide.getOpposite())) {
                    lichenPlaced++;
                }
            }
        }
        if (shelvesPlaced == 0) {
            for (Direction d : sides) {
                int sx = ox + d.getStepX();
                int sz = oz + d.getStepZ();
                cursor.set(sx, baseY + 1, sz);
                if (level.getBlockState(cursor).isAir()) {
                    Biome38FeatureHelper.safeSetBlock(level, center, cursor, sx, baseY + 1, sz,
                            Biome38FeatureHelper.sporeFungalShelfCap(d));
                    break;
                }
            }
        }

        // Sparse hush_bell_lily or abyssal_lantern_cap_mushroom beside the nurse log
        int fx = ox + sideA.getStepX();
        int fz = oz + sideA.getStepZ();
        int fy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, fx, baseY, fz, 1, 2);
        if (fy != Integer.MIN_VALUE) {
            Biome38FeatureHelper.tryPlaceGroveFlora(level, center, cursor, random, fx, fy + 1, fz,
                    random.nextBoolean() ? "abyssal_lantern_cap_mushroom" : "hush_bell_lily");
        }

        return true;
    }
}
