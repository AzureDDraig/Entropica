package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.block.trees.EchoFruitingLeavesHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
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
        var logOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "sepulcher_yew_log"));
        var woodOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "sepulcher_yew_wood"));
        var leavesOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "sepulcher_yew_leaves"));
        if (logOpt.isEmpty() || woodOpt.isEmpty() || leavesOpt.isEmpty()) {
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
        int groundY = isSaplingGrowth
                ? origin.getY() - 1
                : PonderosaSpireAmberPineFeature.findSoilGroundY(level, center, cursor, tx, origin.getY(), tz);
        if (groundY == Integer.MIN_VALUE
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, 1, true)) {
            return false;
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

        Block logBlock = logOpt.get();
        Block woodBlock = woodOpt.get();
        BlockState logY = logBlock.defaultBlockState().hasProperty(RotatedPillarBlock.AXIS)
                ? logBlock.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)
                : logBlock.defaultBlockState();
        BlockState woodY = woodBlock.defaultBlockState().hasProperty(RotatedPillarBlock.AXIS)
                ? woodBlock.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)
                : woodBlock.defaultBlockState();
        BlockState leaves = leavesOpt.get().defaultBlockState();

        // 1. Shared Cloister Root Base bridging (-2 .. +2) along the arch axis
        for (int s = -2; s <= 2; s++) {
            setBlockSafe(level, center, cursor, tx + ax * s, groundY + 1, tz + az * s, woodY);
            setBlockSafe(level, center, cursor, tx + ax * s, groundY, tz + az * s, woodY);
            setBlockSafe(level, center, cursor, tx + ax * s, groundY - 1, tz + az * s, woodY);
        }

        // 2. Twin Outward-Curving Full-Cube Pillar Trunks framing a hollow vaulted archway
        int canopyBaseY = groundY + height - 2;
        for (int side : new int[]{-1, 1}) {
            for (int y = groundY + 1; y <= groundY + 4; y++) {
                setBlockSafe(level, center, cursor, tx + ax * side, y, tz + az * side, logY);
            }
            setBlockSafe(level, center, cursor, tx + ax * (2 * side), groundY + 4, tz + az * (2 * side), woodY);
            for (int y = groundY + 5; y <= canopyBaseY - 2; y++) {
                setBlockSafe(level, center, cursor, tx + ax * (2 * side), y, tz + az * (2 * side), woodY);
            }
            setBlockSafe(level, center, cursor, tx + ax * (3 * side), canopyBaseY - 2, tz + az * (3 * side), woodY);
            for (int y = canopyBaseY - 1; y <= canopyBaseY + 1; y++) {
                setBlockSafe(level, center, cursor, tx + ax * (3 * side), y, tz + az * (3 * side), logY);
            }
            setBlockSafe(level, center, cursor, tx + ax * (2 * side), canopyBaseY + 1, tz + az * (2 * side), woodY);
            setBlockSafe(level, center, cursor, tx + ax * side, canopyBaseY + 1, tz + az * side, woodY);
        }
        setBlockSafe(level, center, cursor, tx, canopyBaseY + 1, tz, woodY);

        // 3. Unified Oval Vaulted Canopy + Long Hanging Weeping-Yew Leaf Curtains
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
                    boolean outerCurtain = norm >= 0.68D && ((Math.abs(da) + Math.abs(db)) % 2 == 0 || Math.abs(da) >= radMajor - 1);
                    boolean centerPendant = Math.abs(da) <= 1 && Math.abs(db) <= 1 && (da == 0 || db == 0);
                    if (outerCurtain) {
                        int drop = 2 + random.nextInt(4);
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

        EchoFruitingLeavesHelper.tryPlaceRareWorldgenEchoFruit(level, new BlockPos(tx, canopyBaseY, tz), random, 36);
        return true;
    }

    static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state);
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
