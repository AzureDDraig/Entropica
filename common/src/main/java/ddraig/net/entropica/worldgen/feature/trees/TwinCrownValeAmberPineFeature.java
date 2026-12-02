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
 * Pine #1 (Option B — 2x2 Mega Sapling &amp; Worldgen Feature):
 * Full Twin-Crown Vale Pine ({@code 18-24} blocks tall) — sturdy {@code 2x2}
 * {@code amber_pine_log} base splitting above {@code splitY} into two distinct
 * offset twin spire crowns wrapped in dense {@code amber_pine_leaves}.
 */
public class TwinCrownValeAmberPineFeature extends Feature<NoneFeatureConfiguration> {

    public TwinCrownValeAmberPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.AMBER_PINE_LOG.isBound()
                || !ModBlocks.AMBER_PINE_WOOD.isBound()
                || !ModBlocks.AMBER_PINE_LEAVES.isBound()) {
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
            int minX = center.getMinBlockX() - 7;
            int maxX = center.getMaxBlockX() + 6;
            int minZ = center.getMinBlockZ() - 7;
            int maxZ = center.getMaxBlockZ() + 6;
            if (tx < minX || tx > maxX || tz < minZ || tz > maxZ) {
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

        int primaryHeight = 18 + random.nextInt(6); // 18..23
        int secondaryHeight = primaryHeight - 2 - random.nextInt(3); // 2..4 blocks shorter companion crown
        if (groundY + primaryHeight + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= primaryHeight; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!PonderosaSpireAmberPineFeature.isReplaceableForTree(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState logY = ModBlocks.AMBER_PINE_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.AMBER_PINE_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.AMBER_PINE_LEAVES.get().defaultBlockState();

        int splitY = 4 + random.nextInt(3); // sturdy 2x2 lower trunk up to dy=4..6

        // 1. Grounded 2x2 lower trunk (-2 .. splitY) + subtle basal root buttresses
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = -2; dy <= splitY; dy++) {
                    setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, logY);
                }
            }
        }
        int[][] roots = {{-1, 0}, {2, 1}, {0, -1}, {1, 2}};
        for (int[] r : roots) {
            for (int dy = -2; dy <= 1; dy++) {
                if (dy <= 0 || random.nextBoolean()) {
                    setBlockSafe(level, center, cursor, tx + r[0], groundY + dy, tz + r[1], woodY);
                }
            }
        }

        // 2. Twin forked upper trunks diverging cleanly by 2 blocks from the 2x2 fork
        boolean splitAlongX = random.nextBoolean();
        int aBaseX = tx + (splitAlongX ? 1 : 0);
        int aBaseZ = tz + (splitAlongX ? 0 : 1);
        int bBaseX = tx + (splitAlongX ? 0 : 1);
        int bBaseZ = tz + (splitAlongX ? 1 : 0);

        int aTopX = aBaseX + (splitAlongX ? 2 : 0);
        int aTopZ = aBaseZ + (splitAlongX ? 0 : 2);
        int bTopX = bBaseX - (splitAlongX ? 2 : 0);
        int bTopZ = bBaseZ - (splitAlongX ? 0 : 2);

        buildForkedCrown(level, center, cursor, aBaseX, aBaseZ, aTopX, aTopZ, groundY, splitY, primaryHeight, logY, woodY, leaves);
        buildForkedCrown(level, center, cursor, bBaseX, bBaseZ, bTopX, bTopZ, groundY, splitY, secondaryHeight, logY, woodY, leaves);

        return true;
    }

    private static void buildForkedCrown(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         int baseX, int baseZ, int topX, int topZ,
                                         int groundY, int splitY, int topDy,
                                         BlockState logY, BlockState woodY, BlockState leaves) {
        // Step outward over 3 vertical blocks right at the fork, then rise straight up as a twin spire
        for (int dy = splitY + 1; dy <= topDy - 1; dy++) {
            double stepT = Math.min(1.0D, (dy - splitY) / 3.0D);
            int cx = (int) Math.round(baseX + (topX - baseX) * stepT);
            int cz = (int) Math.round(baseZ + (topZ - baseZ) * stepT);
            setBlockSafe(level, center, cursor, cx, groundY + dy, cz, dy <= splitY + 2 ? woodY : logY);
        }

        int crownStart = splitY + 2;
        for (int dy = crownStart; dy <= topDy; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, topDy - crownStart);
            double whorlMod = ((dy - crownStart) % 3 == 2) ? 0.68D : 1.0D;
            double maxRad = (3.2D * (1.0D - Math.pow(prog, 0.85D)) + 0.6D) * whorlMod;
            int bound = (int) Math.ceil(maxRad);

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    if (dx == 0 && dz == 0 && dy <= topDy - 1) {
                        continue;
                    }
                    if (Math.hypot(dx, dz) <= maxRad) {
                        setLeafSafe(level, center, cursor, topX + dx, groundY + dy, topZ + dz, leaves);
                    }
                }
            }
        }

        // Spire tip
        setLeafSafe(level, center, cursor, topX, groundY + topDy + 1, topZ, leaves);
        setLeafSafe(level, center, cursor, topX, groundY + topDy + 2, topZ, leaves);
    }

    private static void setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                     int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, 2);
        }
    }

    private static void setLeafSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                    int x, int y, int z, BlockState leaves) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            if (PonderosaSpireAmberPineFeature.isReplaceableForTree(level.getBlockState(cursor))) {
                level.setBlock(cursor, leaves, 2);
            }
        }
    }
}
