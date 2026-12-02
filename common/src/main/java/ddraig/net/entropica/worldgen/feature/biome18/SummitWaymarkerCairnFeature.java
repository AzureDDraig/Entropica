package ddraig.net.entropica.worldgen.feature.biome18;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #18 Feature #12: {@code Alpine Summit Waymarker Cairn, Wind-Baffle Sanctuary & Cliff Rope Pitch}.
 *
 * <p>Places a {@code Calcite} &amp; {@code Silver Pine Log} trail cairn crowned by a warm
 * {@code entropica:wind_baffle_lantern} safe zone and fluttering {@code entropica:aura_glass}
 * prayer pennants along a cliff brink, dropping a vertical {@code entropica:tough_fiber_rope}
 * climbing pitch down the adjacent sheer cliff face.</p>
 */
public class SummitWaymarkerCairnFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] CARDINAL_DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    public SummitWaymarkerCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 106 || rawOrigin.getY() >= level.getMaxY() - 10) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome18FeatureHelper.findHighestSolidCliffY(
                level, cursor, cx, rawOrigin.getY() + 4, rawOrigin.getY() - 4, cz);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        // Require clear sky/air above the cairn post
        for (int dy = 1; dy <= 5; dy++) {
            cursor.set(cx, groundY + dy, cz);
            if (!Biome18FeatureHelper.isAirOrSoftSnow(level.getBlockState(cursor))) {
                return false;
            }
        }

        // Scan 4 directions within 2..4 blocks to find an adjacent cliff drop (>= 6 blocks vertical drop) for the rope pitch!
        int dropDirX = 0;
        int dropDirZ = 0;
        int ropeStepOut = 0;
        int startDir = random.nextInt(4);

        outer:
        for (int i = 0; i < 4; i++) {
            int[] dir = CARDINAL_DIRS[(startDir + i) % 4];
            for (int step = 2; step <= 4; step++) {
                int rx = cx + dir[0] * step;
                int rz = cz + dir[1] * step;
                boolean clearDrop = true;
                for (int dy = 1; dy >= -6; dy--) {
                    cursor.set(rx, groundY + dy, rz);
                    BlockState st = level.getBlockState(cursor);
                    if (!st.getFluidState().isEmpty() || Biome18FeatureHelper.isSolidCliffTerrain(st)) {
                        clearDrop = false;
                        break;
                    }
                }
                if (clearDrop) {
                    dropDirX = dir[0];
                    dropDirZ = dir[1];
                    ropeStepOut = step;
                    break outer;
                }
            }
        }

        if (ropeStepOut == 0) {
            return false;
        }

        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();
        BlockState vertLog = Biome18FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState armLog = Biome18FeatureHelper.silverPineLog(dropDirX != 0 ? Direction.Axis.X : Direction.Axis.Z);
        BlockState auraGlass = Biome18FeatureHelper.auraGlass();
        BlockState lantern = Biome18FeatureHelper.windBaffleLantern();
        BlockState rope = Biome18FeatureHelper.toughFiberRope();

        // 1. Anchored 3x3 Calcite & Mirage Ice cairn plinth
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int wx = cx + dx;
                int wz = cz + dz;
                Biome18FeatureHelper.safeSetBlock(
                        level, rawOrigin, centerChunk, cursor, wx, groundY - 1, wz, blueIce, Block.UPDATE_CLIENTS);
                BlockState padState = ((dx == 0 && dz == 0) || ((dx + dz) & 1) == 0) ? calcite : mirageIce;
                Biome18FeatureHelper.safeSetBlock(
                        level, rawOrigin, centerChunk, cursor, wx, groundY, wz, padState, Block.UPDATE_CLIENTS);
            }
        }

        // 2. Central Calcite plinth + Silver Pine Log mast + Wind-Baffle Lantern beacon
        Biome18FeatureHelper.safeSetBlock(level, rawOrigin, centerChunk, cursor, cx, groundY + 1, cz, calcite, Block.UPDATE_CLIENTS);
        Biome18FeatureHelper.safeSetBlock(level, rawOrigin, centerChunk, cursor, cx, groundY + 2, cz, vertLog, Block.UPDATE_CLIENTS);
        Biome18FeatureHelper.safeSetBlock(level, rawOrigin, centerChunk, cursor, cx, groundY + 3, cz, vertLog, Block.UPDATE_CLIENTS);
        if (Biome18FeatureHelper.safeSetBlock(level, rawOrigin, centerChunk, cursor, cx, groundY + 4, cz, lantern, Block.UPDATE_CLIENTS)) {
            level.scheduleTick(new BlockPos(cx, groundY + 4, cz), lantern.getBlock(), 40);
        }

        // 3. Fluttering Aura Glass prayer pennants perpendicular to the cliff drop
        int penDx = -dropDirZ;
        int penDz = dropDirX;
        for (int s : new int[]{-2, -1, 1, 2}) {
            Biome18FeatureHelper.safeSetIfAir(
                    level, rawOrigin, centerChunk, cursor,
                    cx + penDx * s, groundY + 3, cz + penDz * s, auraGlass, Block.UPDATE_CLIENTS);
        }

        // 4. Cantilevered Silver Pine anchor beam out to cliff lip + vertical Tough-Fiber Rope pitch!
        for (int step = 1; step <= ropeStepOut; step++) {
            int bx = cx + dropDirX * step;
            int bz = cz + dropDirZ * step;
            Biome18FeatureHelper.safeSetBlock(
                    level, rawOrigin, centerChunk, cursor, bx, groundY + 2, bz, armLog, Block.UPDATE_CLIENTS);
        }

        int ropeX = cx + dropDirX * ropeStepOut;
        int ropeZ = cz + dropDirZ * ropeStepOut;
        int maxDrop = 16;
        for (int dy = 1; dy >= -maxDrop; dy--) {
            int ry = groundY + dy;
            if (ry <= level.getMinY() + 2) {
                break;
            }
            cursor.set(ropeX, ry, ropeZ);
            if (!level.getBlockState(cursor).isAir()) {
                break;
            }
            Biome18FeatureHelper.safeSetBlock(
                    level, rawOrigin, centerChunk, cursor, ropeX, ry, ropeZ, rope,
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }

        return true;
    }
}
