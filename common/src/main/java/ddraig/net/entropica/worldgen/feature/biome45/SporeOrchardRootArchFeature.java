package ddraig.net.entropica.worldgen.feature.biome45;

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
 * Biome #45 Feature #11: Exposed Spore-Wood Root Arch ({@code spore_orchard_root_arch}).
 *
 * <p>Exposed curving {@code entropica:spore_wood} surface root rib ({@code 5}-block span,
 * {@code 2} blocks full arch clearance over a {@code mycelial_taiga_loam} &amp;
 * {@code yellow_spore_pod} hollow, {@code 0} stairs, {@code 0} fences).
 */
public class SporeOrchardRootArchFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardRootArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardRootArchFeature() {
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
        if (!Biome45FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome45FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int baseY = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (baseY == Integer.MIN_VALUE || baseY + 5 >= level.getMaxY() - 2) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis spanAxis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        Direction stepDir = alongX ? Direction.EAST : Direction.SOUTH;
        Direction flankDir = alongX ? Direction.NORTH : Direction.WEST;

        // Verify all 5 span columns sit on natural orchard terrain within +/- 1 block of baseY
        int[] colGroundY = new int[5];
        for (int t = -2; t <= 2; t++) {
            int px = ox + stepDir.getStepX() * t;
            int pz = oz + stepDir.getStepZ() * t;
            int gy = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, px, baseY, pz, 1, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 1) {
                return false;
            }
            for (int dy = 1; dy <= 3; dy++) {
                cursor.set(px, baseY + dy, pz);
                if (!Biome45FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                    return false;
                }
            }
            colGroundY[t + 2] = gy;
        }

        BlockState woodY = Biome45FeatureHelper.sporeWood(Direction.Axis.Y);
        BlockState woodSpan = Biome45FeatureHelper.sporeWood(spanAxis);
        BlockState loam = Biome45FeatureHelper.mycelialTaigaLoam();
        BlockState vitaeMoss = Biome45FeatureHelper.vitaeMoss();
        BlockState overgrown = Biome45FeatureHelper.overgrownStone();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Pave the 3-block inner hollow floor (t = -1..1) with mycelial_taiga_loam & ensure 2-block arch clearance
        for (int t = -1; t <= 1; t++) {
            int hx = ox + stepDir.getStepX() * t;
            int hz = oz + stepDir.getStepZ() * t;
            Biome45FeatureHelper.fillFoundationDown(level, center, cursor, hx, baseY, hz, overgrown, loam, 3);
            Biome45FeatureHelper.safeSetBlock(level, center, cursor, hx, baseY + 1, hz, air);
            Biome45FeatureHelper.safeSetBlock(level, center, cursor, hx, baseY + 2, hz, air);

            for (int s = -1; s <= 1; s += 2) {
                int sx = hx + flankDir.getStepX() * s;
                int sz = hz + flankDir.getStepZ() * s;
                int sgy = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, sx, baseY, sz, 1, 1);
                if (sgy != Integer.MIN_VALUE && Math.abs(sgy - baseY) <= 1) {
                    BlockState borderSoil = (t == 0) ? loam : vitaeMoss;
                    Biome45FeatureHelper.fillFoundationDown(level, center, cursor, sx, sgy, sz, overgrown, borderSoil, 2);
                }
            }
        }

        // 2. Build 5-block curving spore_wood surface root rib (pillars at t = -2, +2; arch span at baseY + 3)
        int leftX = ox - stepDir.getStepX() * 2;
        int leftZ = oz - stepDir.getStepZ() * 2;
        int rightX = ox + stepDir.getStepX() * 2;
        int rightZ = oz + stepDir.getStepZ() * 2;

        Biome45FeatureHelper.fillFoundationDown(level, center, cursor, leftX, colGroundY[0], leftZ, overgrown, woodY, 2);
        for (int y = colGroundY[0] + 1; y <= baseY + 2; y++) {
            Biome45FeatureHelper.safeSetBlock(level, center, cursor, leftX, y, leftZ, woodY);
        }

        Biome45FeatureHelper.fillFoundationDown(level, center, cursor, rightX, colGroundY[4], rightZ, overgrown, woodY, 2);
        for (int y = colGroundY[4] + 1; y <= baseY + 2; y++) {
            Biome45FeatureHelper.safeSetBlock(level, center, cursor, rightX, y, rightZ, woodY);
        }

        // Continuous 3-block horizontal arch crown at baseY + 3 (leaving baseY + 1 and baseY + 2 open = 2 blocks clearance!)
        for (int t = -1; t <= 1; t++) {
            int ax = ox + stepDir.getStepX() * t;
            int az = oz + stepDir.getStepZ() * t;
            Biome45FeatureHelper.safeSetBlock(level, center, cursor, ax, baseY + 3, az, woodSpan);
        }
        if (random.nextBoolean()) {
            Biome45FeatureHelper.safeSetSoft(level, center, cursor, ox, baseY + 4, oz, Blocks.MOSS_CARPET.defaultBlockState());
        }

        // Optional fungal shelf bracket mounted onto one outer root pillar
        Biome45FeatureHelper.tryMountFungalShelf(level, center, cursor, leftX, baseY + 1, leftZ, flankDir);

        // 3. Nestle 1-2 yellow_spore_pod blooms inside the sheltered mycelial_taiga_loam hollow
        Biome45FeatureHelper.tryPlaceOrchardFlora(
                level, center, cursor, ox, baseY + 1, oz, Biome45FeatureHelper.yellowSporePod());
        if (random.nextBoolean()) {
            int sideT = random.nextBoolean() ? -1 : 1;
            Biome45FeatureHelper.tryPlaceOrchardFlora(
                    level, center, cursor,
                    ox + stepDir.getStepX() * sideT, baseY + 1, oz + stepDir.getStepZ() * sideT,
                    Biome45FeatureHelper.yellowSporePod());
        }

        return true;
    }
}
