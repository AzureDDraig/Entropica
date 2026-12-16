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
 * Biome #46 Feature #8: Natural Glowberry Stone Arch ({@code shimmering_glade_glowberry_arch}).
 *
 * <p>Natural curving {@code entropica:overgrown_stone} &amp; {@code entropica:overgrown_aureate_calcite}
 * stone arch ({@code 5}-block span, {@code 3}-block vertical clearance {@code baseY + 1 .. baseY + 3},
 * {@code 0} bricks, {@code 0} stairs, {@code 0} fences) hung underneath with {@code 2-3} glowing
 * vanilla Glowberry Vines ({@link Blocks#CAVE_VINES_PLANT} / {@link Blocks#CAVE_VINES}) over a
 * {@code entropica:vitae_moss} &amp; {@code entropica:sun_dew_prism_lily} hollow.
 */
public class ShimmeringGladeGlowberryArchFeature extends Feature<NoneFeatureConfiguration> {

    public ShimmeringGladeGlowberryArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public ShimmeringGladeGlowberryArchFeature() {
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
        if (!Biome46FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome46FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int baseY = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (baseY == Integer.MIN_VALUE || baseY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction stepDir = alongX ? Direction.EAST : Direction.SOUTH;
        Direction flankDir = alongX ? Direction.NORTH : Direction.WEST;

        // Verify all 5 span columns sit on natural glade terrain within +/- 1 block of baseY and have clear air above
        int[] colGroundY = new int[5];
        for (int t = -2; t <= 2; t++) {
            int px = ox + stepDir.getStepX() * t;
            int pz = oz + stepDir.getStepZ() * t;
            int gy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, px, baseY, pz, 1, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 1) {
                return false;
            }
            for (int dy = 1; dy <= 4; dy++) {
                cursor.set(px, baseY + dy, pz);
                if (!Biome46FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                    return false;
                }
            }
            colGroundY[t + 2] = gy;
        }

        BlockState overgrown = Biome46FeatureHelper.overgrownStone();
        BlockState overgrownSlab = Biome46FeatureHelper.overgrownStoneSlab();
        BlockState aureateCalcite = Biome46FeatureHelper.overgrownAureateCalcite();
        BlockState aureateCalciteSlab = Biome46FeatureHelper.overgrownAureateCalciteSlab();
        BlockState vitaeMoss = Biome46FeatureHelper.vitaeMoss();
        BlockState stoneCore = Blocks.STONE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Pave the 3-block inner hollow floor (t = -1..1) with vitae_moss & ensure full 3-block clearance (baseY+1..baseY+3)
        for (int t = -1; t <= 1; t++) {
            int hx = ox + stepDir.getStepX() * t;
            int hz = oz + stepDir.getStepZ() * t;
            Biome46FeatureHelper.fillFoundationDown(level, center, cursor, hx, baseY, hz, overgrown, vitaeMoss, 3);
            for (int cy = 1; cy <= 3; cy++) {
                Biome46FeatureHelper.safeSetBlock(level, center, cursor, hx, baseY + cy, hz, air);
            }

            for (int s = -1; s <= 1; s += 2) {
                int sx = hx + flankDir.getStepX() * s;
                int sz = hz + flankDir.getStepZ() * s;
                int sgy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, sx, baseY, sz, 1, 1);
                if (sgy != Integer.MIN_VALUE && Math.abs(sgy - baseY) <= 1) {
                    BlockState borderCap = (t == 0) ? vitaeMoss : aureateCalcite;
                    Biome46FeatureHelper.fillFoundationDown(level, center, cursor, sx, sgy, sz, overgrown, borderCap, 2);
                }
            }
        }

        // 2. Build 5-block natural curving overgrown_stone & overgrown_aureate_calcite arch:
        //    Pillars at t = -2 and t = +2 (rising to baseY + 3) + 2-wide natural arch crown across t = -1..1 at baseY + 4
        for (int side = -1; side <= 1; side += 2) {
            int t = side * 2;
            int px = ox + stepDir.getStepX() * t;
            int pz = oz + stepDir.getStepZ() * t;
            int pGround = colGroundY[t + 2];

            Biome46FeatureHelper.fillFoundationDown(level, center, cursor, px, pGround, pz, stoneCore, overgrown, 3);
            for (int y = pGround + 1; y <= baseY + 3; y++) {
                BlockState pillarMat = (y == baseY + 2) ? aureateCalcite : overgrown;
                Biome46FeatureHelper.safeSetBlock(level, center, cursor, px, y, pz, pillarMat);
            }

            // Natural grounded flank buttress toe beside each pillar base (pure full cubes + bottom slab)
            int bx = px + flankDir.getStepX();
            int bz = pz + flankDir.getStepZ();
            int bgy = Biome46FeatureHelper.findGladeGroundYNear(level, center, cursor, bx, baseY, bz, 1, 2);
            if (bgy != Integer.MIN_VALUE && Math.abs(bgy - baseY) <= 1) {
                Biome46FeatureHelper.fillFoundationDown(level, center, cursor, bx, bgy, bz, stoneCore, aureateCalcite, 3);
                Biome46FeatureHelper.safeSetSoft(level, center, cursor, bx, bgy + 1, bz, overgrown);
                Biome46FeatureHelper.safeSetSoft(level, center, cursor, bx, bgy + 2, bz, overgrownSlab);
            }

            // Gentle outer shoulder step at t = +/-2, baseY + 4
            Biome46FeatureHelper.safeSetSoft(level, center, cursor, px, baseY + 4, pz,
                    side < 0 ? overgrownSlab : aureateCalciteSlab);
        }

        // Arch soffit & crown at baseY + 4 (spanning t = -1, 0, +1 plus 1-block flank soffit for natural depth)
        for (int t = -1; t <= 1; t++) {
            int ax = ox + stepDir.getStepX() * t;
            int az = oz + stepDir.getStepZ() * t;
            BlockState crownMat = (t == 0) ? aureateCalcite : overgrown;
            Biome46FeatureHelper.safeSetBlock(level, center, cursor, ax, baseY + 4, az, crownMat);

            int fx = ax + flankDir.getStepX();
            int fz = az + flankDir.getStepZ();
            // Clear below flank soffit so it forms a wider vaulted natural arch brow
            for (int cy = 1; cy <= 3; cy++) {
                cursor.set(fx, baseY + cy, fz);
                if (Biome46FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                    Biome46FeatureHelper.safeSetBlock(level, center, cursor, fx, baseY + cy, fz, air);
                }
            }
            Biome46FeatureHelper.safeSetSoft(level, center, cursor, fx, baseY + 4, fz,
                    t == 0 ? overgrown : aureateCalcite);
        }
        Biome46FeatureHelper.safeSetSoft(level, center, cursor, ox, baseY + 5, oz, aureateCalciteSlab);

        // 3. Hang 2-3 glowing vanilla Glowberry Vines (1-2 blocks long) strictly beneath the solid baseY + 4 arch soffit
        int[][] soffitAnchors = {
                {ox - stepDir.getStepX(), oz - stepDir.getStepZ()},
                {ox + stepDir.getStepX(), oz + stepDir.getStepZ()},
                {ox + flankDir.getStepX(), oz + flankDir.getStepZ()},
                {ox, oz}
        };
        int targetVines = 2 + random.nextInt(2); // 2..3
        int placedVines = 0;
        for (int i = 0; i < soffitAnchors.length && placedVines < targetVines; i++) {
            int vx = soffitAnchors[i][0];
            int vz = soffitAnchors[i][1];
            int strandLen = (vx == ox && vz == oz) ? 1 : (1 + random.nextInt(2)); // 1..2 blocks
            boolean forceGlow = (placedVines < 2) || random.nextFloat() < 0.45F;
            if (Biome46FeatureHelper.tryHangGlowberryStrand(
                    level, center, cursor, random, vx, baseY + 4, vz, strandLen, forceGlow)) {
                placedVines++;
            }
        }

        // 4. Bloom 1-2 Sun-Dew Prism-Lilies on the sheltered vitae_moss hollow floor
        Biome46FeatureHelper.tryPlaceGladeFlora(
                level, center, cursor, ox, baseY + 1, oz, Biome46FeatureHelper.sunDewPrismLily());
        if (random.nextBoolean()) {
            int sideT = random.nextBoolean() ? -1 : 1;
            Biome46FeatureHelper.tryPlaceGladeFlora(
                    level, center, cursor,
                    ox + stepDir.getStepX() * sideT + flankDir.getStepX(),
                    baseY + 1,
                    oz + stepDir.getStepZ() * sideT + flankDir.getStepZ(),
                    Biome46FeatureHelper.sunDewPrismLily());
        }

        return true;
    }
}
