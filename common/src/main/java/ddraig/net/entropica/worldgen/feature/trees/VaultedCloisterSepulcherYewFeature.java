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
 * Tree #3 Beyond Pines (Option D — Vaulted Cloister Twin-Yew, 1x1 Growth, strictly 1x1x1 full cubes):
 * Grows a 10–14 block Sepulcher Weeping-Yew whose sun-bleached bone-bark rootstock splits into two
 * outward-curving full-cube trunks framing an arched cloister opening beneath one wide, unified
 * vaulted canopy draped in hanging curtains of ruby-berry {@code sepulcher_yew_leaves}.
 */
public class VaultedCloisterSepulcherYewFeature extends Feature<NoneFeatureConfiguration> {

    public VaultedCloisterSepulcherYewFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.SEPULCHER_YEW_LOG.isBound()
                || !ModBlocks.SEPULCHER_YEW_WOOD.isBound()
                || !ModBlocks.SEPULCHER_YEW_LEAVES.isBound()) {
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
            int pad = 7;
            if (tx < center.getMinBlockX() - (16 - pad) || tx > center.getMaxBlockX() + (15 - pad)
                    || tz < center.getMinBlockZ() - (16 - pad) || tz > center.getMaxBlockZ() + (15 - pad)) {
                return false;
            }
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int groundY;
        if (isSaplingGrowth) {
            groundY = origin.getY() - 1;
        } else {
            groundY = PonderosaSpireAmberPineFeature.findGroundY(level, center, cursor, tx, origin.getY(), tz);
            if (groundY == Integer.MIN_VALUE) {
                return false;
            }
        }

        int height = 10 + random.nextInt(4); // 10..13
        if (groundY + height + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!isReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        boolean alongX = random.nextBoolean();
        int ax = alongX ? 1 : 0;
        int az = alongX ? 0 : 1;

        BlockState logY = ModBlocks.SEPULCHER_YEW_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState woodY = ModBlocks.SEPULCHER_YEW_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState leaves = ModBlocks.SEPULCHER_YEW_LEAVES.get().defaultBlockState();

        // 1. Shared Cloister Root Base bridging (-1 .. +1) along the arch axis (exact Option D silhouette!)
        for (int s = -2; s <= 2; s++) {
            setBlockSafe(level, center, cursor, tx + ax * s, groundY + 1, tz + az * s, woodY);
            setBlockSafe(level, center, cursor, tx + ax * s, groundY, tz + az * s, woodY);
            setBlockSafe(level, center, cursor, tx + ax * s, groundY - 1, tz + az * s, woodY);
        }

        // 2. Twin Outward-Curving Full-Cube Pillar Trunks framing a hollow vaulted archway!
        int canopyBaseY = groundY + height - 2;
        for (int side : new int[]{-1, 1}) {
            // Lower straight stem at offset 1*side (y+1 .. y+4)
            for (int y = groundY + 1; y <= groundY + 4; y++) {
                setBlockSafe(level, center, cursor, tx + ax * side, y, tz + az * side, logY);
            }
            // Full-cube step out to offset 2*side (y+4 .. y+6)
            setBlockSafe(level, center, cursor, tx + ax * (2 * side), groundY + 4, tz + az * (2 * side), woodY);
            for (int y = groundY + 5; y <= canopyBaseY - 2; y++) {
                setBlockSafe(level, center, cursor, tx + ax * (2 * side), y, tz + az * (2 * side), woodY);
            }
            // Full-cube step out to offset 3*side rising into the outer vault shoulders
            setBlockSafe(level, center, cursor, tx + ax * (3 * side), canopyBaseY - 2, tz + az * (3 * side), woodY);
            for (int y = canopyBaseY - 1; y <= canopyBaseY + 1; y++) {
                setBlockSafe(level, center, cursor, tx + ax * (3 * side), y, tz + az * (3 * side), logY);
            }
            // Upper vault arch ribs curving back inward under the canopy roof
            setBlockSafe(level, center, cursor, tx + ax * (2 * side), canopyBaseY + 1, tz + az * (2 * side), woodY);
            setBlockSafe(level, center, cursor, tx + ax * side, canopyBaseY + 1, tz + az * side, woodY);
        }
        setBlockSafe(level, center, cursor, tx, canopyBaseY + 1, tz, woodY);

        // 3. Unified Oval Vaulted Canopy + Long Hanging Weeping-Yew Leaf Curtains!
        int radMajor = 5;
        int radMinor = 3;
        for (int da = -radMajor; da <= radMajor; da++) {
            for (int db = -radMinor; db <= radMinor; db++) {
                int wx = tx + (alongX ? da : db);
                int wz = tz + (alongX ? db : da);
                double norm = (da * da) / (double) (radMajor * radMajor + 1) + (db * db) / (double) (radMinor * radMinor + 1);
                if (norm <= 1.0D) {
                    setLeafSafe(level, center, cursor, wx, canopyBaseY, wz, leaves);
                    if (norm <= 0.78D) {
                        setLeafSafe(level, center, cursor, wx, canopyBaseY + 1, wz, leaves);
                    }
                    if (norm <= 0.45D) {
                        setLeafSafe(level, center, cursor, wx, canopyBaseY + 2, wz, leaves);
                    }
                    // Perimeter weeping curtains + central vault pendant!
                    boolean outerCurtain = norm >= 0.68D && ((Math.abs(da) + Math.abs(db)) % 2 == 0 || Math.abs(da) >= radMajor - 1);
                    boolean centerPendant = Math.abs(da) <= 1 && Math.abs(db) <= 1 && (da == 0 || db == 0);
                    if (outerCurtain) {
                        int drop = 2 + random.nextInt(4); // 2..5 blocks hanging down!
                        for (int d = 1; d <= drop; d++) {
                            setLeafSafe(level, center, cursor, wx, canopyBaseY - d, wz, leaves);
                        }
                    } else if (centerPendant) {
                        int drop = 1 + random.nextInt(3);
                        for (int d = 1; d <= drop; d++) {
                            setLeafSafe(level, center, cursor, wx, canopyBaseY - d, wz, leaves);
                        }
                    }
                }
            }
        }

        return true;
    }

    static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.SEPULCHER_YEW_SAPLING.isBound() && state.is(ModBlocks.SEPULCHER_YEW_SAPLING.get()));
    }

    static void setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                             int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, 2);
        }
    }

    static void setLeafSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                            int x, int y, int z, BlockState leaves) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            if (isReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, leaves, 2);
            }
        }
    }
}
