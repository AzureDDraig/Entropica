package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Pine #2 (Option B — 2x2 Mega Sapling &amp; Worldgen Feature):
 * Drooping Weeping-Bough Barrow Pine ({@code 19-25} blocks tall) — old-growth {@code 2x2}
 * {@code barrow_pine_log} conifer with flared {@code barrow_pine_wood} buttresses and heavy
 * downward-drooping tiered needle boughs skirting close to the ground.
 */
public class WeepingBoughBarrowPineFeature extends Feature<NoneFeatureConfiguration> {

    public WeepingBoughBarrowPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.BARROW_PINE_LOG.isBound()
                || !ModBlocks.BARROW_PINE_WOOD.isBound()
                || !ModBlocks.BARROW_PINE_LEAVES.isBound()) {
            return false;
        }

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        ChunkPos center = new ChunkPos(origin);
        boolean isSaplingGrowth = level instanceof ServerLevel;

        int tx = origin.getX();
        int tz = origin.getZ();

        if (!isSaplingGrowth) {
            int minX = center.getMinBlockX() - 8;
            int maxX = center.getMaxBlockX() + 7;
            int minZ = center.getMinBlockZ() - 8;
            int maxZ = center.getMaxBlockZ() + 7;
            if (tx < minX || tx > maxX || tz < minZ || tz > maxZ) {
                return false;
            }
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int groundY;
        if (isSaplingGrowth) {
            groundY = origin.getY() - 1;
            if (!PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, 2, true)) {
                return false;
            }
        } else {
            int g00 = PonderosaSpireAmberPineFeature.findSoilGroundY(level, center, cursor, tx, origin.getY(), tz);
            int g10 = PonderosaSpireAmberPineFeature.findSoilGroundY(level, center, cursor, tx + 1, origin.getY(), tz);
            int g01 = PonderosaSpireAmberPineFeature.findSoilGroundY(level, center, cursor, tx, origin.getY(), tz + 1);
            int g11 = PonderosaSpireAmberPineFeature.findSoilGroundY(level, center, cursor, tx + 1, origin.getY(), tz + 1);
            if (g00 == Integer.MIN_VALUE || g10 == Integer.MIN_VALUE || g01 == Integer.MIN_VALUE || g11 == Integer.MIN_VALUE) {
                return false;
            }
            int minG = Math.min(Math.min(g00, g10), Math.min(g01, g11));
            int maxG = Math.max(Math.max(g00, g10), Math.max(g01, g11));
            if (maxG - minG > 2) {
                return false;
            }
            groundY = minG;
        }

        int height = 19 + random.nextInt(7); // 19..25 blocks tall
        if (groundY + height + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    BlockState st = level.getBlockState(cursor);
                    if (!PonderosaSpireAmberPineFeature.isReplaceableForTree(st)
                            && !(ModBlocks.BARROW_PINE_SAPLING.isBound() && st.is(ModBlocks.BARROW_PINE_SAPLING.get()))) {
                        return false;
                    }
                }
            }
        }

        BlockState logY = ModBlocks.BARROW_PINE_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.BARROW_PINE_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.BARROW_PINE_LEAVES.get().defaultBlockState();

        // 1. Grounded 2x2 trunk (-2 .. height-1) + flared dark-bark buttresses at base
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = -2; dy <= height - 1; dy++) {
                    if (PonderosaSpireAmberPineFeature.canWrite(level, center, tx + dx, groundY + dy, tz + dz)) {
                        cursor.set(tx + dx, groundY + dy, tz + dz);
                        level.setBlock(cursor, logY, 2);
                    }
                }
            }
        }
        int[][] buttresses = {{-1, 0, 2}, {2, 1, 2}, {0, -1, 2}, {1, 2, 2}, {-1, 1, 1}, {2, 0, 1}, {1, -1, 1}, {0, 2, 1}};
        for (int[] b : buttresses) {
            int bh = b[2] - random.nextInt(2);
            for (int dy = -2; dy <= bh; dy++) {
                if (PonderosaSpireAmberPineFeature.canWrite(level, center, tx + b[0], groundY + dy, tz + b[1])) {
                    cursor.set(tx + b[0], groundY + dy, tz + b[1]);
                    level.setBlock(cursor, woodY, 2);
                }
            }
        }

        // 2. Tiered downward-drooping weeping boughs (every 3 blocks up, each whorl droops 1-2 blocks downward at outer tips!)
        int crownStart = 4;
        for (int tierY = crownStart; tierY <= height; tierY += 3) {
            double prog = (tierY - crownStart) / (double) Math.max(1, height - crownStart);
            double maxRad = 5.0D * (1.0D - Math.pow(prog, 0.85D)) + 0.9D;
            int bound = (int) Math.ceil(maxRad) + 1;

            for (int dx = -bound; dx <= bound + 1; dx++) {
                for (int dz = -bound; dz <= bound + 1; dz++) {
                    double dist = Math.hypot(dx - 0.5D, dz - 0.5D);
                    if (dist > maxRad) {
                        continue;
                    }
                    double ang = Math.atan2(dz - 0.5D, dx - 0.5D);
                    // 6 sweeping weeping bough lobes around the trunk
                    double lobe = 0.82D + 0.22D * Math.cos(ang * 6.0D + tierY * 0.9D);
                    if (dist > maxRad * lobe) {
                        continue;
                    }
                    // Outer tips droop downward by 1..2 blocks so boughs weep gracefully toward the ground
                    double radialFrac = dist / Math.max(1.0D, maxRad);
                    int droop = (radialFrac > 0.72D) ? 2 : ((radialFrac > 0.40D) ? 1 : 0);
                    int ly = Math.max(groundY + 2, groundY + tierY - droop);

                    SentinelSpireBarrowPineFeature.placeLeaf(level, center, cursor, tx + dx, ly, tz + dz, leaves);
                    if (radialFrac < 0.78D) {
                        SentinelSpireBarrowPineFeature.placeLeaf(level, center, cursor, tx + dx, ly + 1, tz + dz, leaves);
                    }
                }
            }
        }

        // 3. Pointed weeping spire leader tip
        for (int sy = height; sy <= height + 3; sy++) {
            SentinelSpireBarrowPineFeature.placeLeaf(level, center, cursor, tx, groundY + sy, tz, leaves);
            if (sy <= height + 1) {
                SentinelSpireBarrowPineFeature.placeLeaf(level, center, cursor, tx + 1, groundY + sy, tz, leaves);
                SentinelSpireBarrowPineFeature.placeLeaf(level, center, cursor, tx, groundY + sy, tz + 1, leaves);
            }
        }

        return true;
    }
}
