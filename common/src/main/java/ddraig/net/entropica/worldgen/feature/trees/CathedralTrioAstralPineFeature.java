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
 * Pine #4 (Option C — 2x2 Mega Sapling &amp; Worldgen Feature):
 * Cathedral Cluster Trio-Fir ({@code 20-26} blocks tall) — sturdy {@code 2x2} root collar rising
 * into a towering central star-fir spire closely flanked by two shorter side-shoot spires.
 */
public class CathedralTrioAstralPineFeature extends Feature<NoneFeatureConfiguration> {

    public CathedralTrioAstralPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.ASTRAL_PINE_LOG.isBound()
                || !ModBlocks.ASTRAL_PINE_WOOD.isBound()
                || !ModBlocks.ASTRAL_PINE_LEAVES.isBound()) {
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
            if (tx < center.getMinBlockX() - 7 || tx > center.getMaxBlockX() + 6
                    || tz < center.getMinBlockZ() - 7 || tz > center.getMaxBlockZ() + 6) {
                return false;
            }
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int groundY;
        if (isSaplingGrowth) {
            groundY = origin.getY() - 1;
        } else {
            int g00 = PonderosaSpireAmberPineFeature.findGroundY(level, center, cursor, tx, origin.getY(), tz);
            int g10 = PonderosaSpireAmberPineFeature.findGroundY(level, center, cursor, tx + 1, origin.getY(), tz);
            int g01 = PonderosaSpireAmberPineFeature.findGroundY(level, center, cursor, tx, origin.getY(), tz + 1);
            int g11 = PonderosaSpireAmberPineFeature.findGroundY(level, center, cursor, tx + 1, origin.getY(), tz + 1);
            if (g00 == Integer.MIN_VALUE || g10 == Integer.MIN_VALUE || g01 == Integer.MIN_VALUE || g11 == Integer.MIN_VALUE) {
                return false;
            }
            int minG = Math.min(Math.min(g00, g10), Math.min(g01, g11));
            int maxG = Math.max(Math.max(g00, g10), Math.max(g01, g11));
            if (maxG - minG > 3) {
                return false;
            }
            groundY = minG;
        }

        int mainHeight = 20 + random.nextInt(6); // 20..25
        int sideHeightA = 12 + random.nextInt(4); // 12..15
        int sideHeightB = 10 + random.nextInt(4); // 10..13
        if (groundY + mainHeight + 5 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= mainHeight; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!ChandelierCrownAstralPineFeature.isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState logY = ModBlocks.ASTRAL_PINE_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.ASTRAL_PINE_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.ASTRAL_PINE_LEAVES.get().defaultBlockState();

        // 1. Sturdy grounded 2x2 root collar (-2 .. 3) + basal buttresses
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = -2; dy <= 3; dy++) {
                    ChandelierCrownAstralPineFeature.setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, logY);
                }
            }
        }

        // 2. Central main cathedral spire (rising from tx, tz up to mainHeight)
        buildNeedleSpire(level, center, cursor, tx, groundY, tz, 4, mainHeight, 2.75D, logY, leaves);

        // 3. Two flanking shorter side-shoot spires rising from opposite sides of the root collar!
        boolean alongX = random.nextBoolean();
        int s1x = alongX ? tx - 2 : tx;
        int s1z = alongX ? tz : tz - 2;
        int s2x = alongX ? tx + 3 : tx + 1;
        int s2z = alongX ? tz + 1 : tz + 3;

        // Anchor side-shoot root pedestals into the ground so nothing ever floats
        for (int dy = -2; dy <= 2; dy++) {
            ChandelierCrownAstralPineFeature.setBlockSafe(level, center, cursor, alongX ? tx - 1 : tx, groundY + dy, alongX ? tz : tz - 1, woodY);
            ChandelierCrownAstralPineFeature.setBlockSafe(level, center, cursor, s1x, groundY + dy, s1z, woodY);
            ChandelierCrownAstralPineFeature.setBlockSafe(level, center, cursor, alongX ? tx + 2 : tx + 1, groundY + dy, alongX ? tz + 1 : tz + 2, woodY);
            ChandelierCrownAstralPineFeature.setBlockSafe(level, center, cursor, s2x, groundY + dy, s2z, woodY);
        }

        buildNeedleSpire(level, center, cursor, s1x, groundY, s1z, 3, sideHeightA, 1.95D, logY, leaves);
        buildNeedleSpire(level, center, cursor, s2x, groundY, s2z, 3, sideHeightB, 1.85D, logY, leaves);

        return true;
    }

    private static void buildNeedleSpire(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         int sx, int groundY, int sz, int crownStart, int topDy, double baseRad,
                                         BlockState logY, BlockState leaves) {
        for (int dy = 1; dy <= topDy - 1; dy++) {
            ChandelierCrownAstralPineFeature.setBlockSafe(level, center, cursor, sx, groundY + dy, sz, logY);
        }
        for (int dy = crownStart; dy <= topDy; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, topDy - crownStart);
            double whorlMod = ((dy - crownStart) % 2 == 1) ? 0.72D : 1.0D;
            double rad = (baseRad * (1.0D - Math.pow(prog, 0.90D)) + 0.55D) * whorlMod;
            int bound = (int) Math.ceil(rad);
            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    if (dx == 0 && dz == 0 && dy <= topDy - 1) {
                        continue;
                    }
                    if (Math.hypot(dx, dz) <= rad) {
                        ChandelierCrownAstralPineFeature.setLeafSafe(level, center, cursor, sx + dx, groundY + dy, sz + dz, leaves);
                    }
                }
            }
        }
        for (int tip = 1; tip <= 3; tip++) {
            ChandelierCrownAstralPineFeature.setLeafSafe(level, center, cursor, sx, groundY + topDy + tip, sz, leaves);
        }
    }
}
