package ddraig.net.entropica.worldgen.feature.biome22;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Biome #22 Feature 3: {@code vaporous_alpine_weeping_willow_groves}
 * Crooked {@code 6..9}-block tall {@code Silver Pine Log} alpine weeping willows crowned with
 * {@code Frost-Willow Leaves} and cascading {@code Frost-Willow Vines} draping over warm sinter pools.
 */
public class AlpineWeepingWillowGroveFeature extends Feature<NoneFeatureConfiguration> {

    public AlpineWeepingWillowGroveFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 16) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int baseX = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int baseZ = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, baseX, rawOrigin.getY(), baseZ, 4, 5);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, baseX, groundY, baseZ, 7)) {
            return false;
        }

        Direction leanDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction sideDir = leanDir.getClockWise();
        int trunkHeight = 6 + random.nextInt(4); // 6..9 blocks tall
        int baseY = groundY + 1;

        // Verify canopy clearance
        for (int dy = 0; dy <= trunkHeight + 1; dy++) {
            int cx = baseX + (dy >= 3 ? leanDir.getStepX() : 0) + (dy >= 5 ? leanDir.getStepX() : 0);
            int cz = baseZ + (dy >= 3 ? leanDir.getStepZ() : 0) + (dy >= 5 ? leanDir.getStepZ() : 0);
            int rad = (dy >= trunkHeight - 2) ? 3 : 0;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (!Biome22FeatureHelper.canWrite(level, centerChunk, cx + dx, baseY + dy, cz + dz)) {
                        return false;
                    }
                    cursor.set(cx + dx, baseY + dy, cz + dz);
                    BlockState st = level.getBlockState(cursor);
                    if (!canTreeReplace(st)) {
                        return false;
                    }
                }
            }
        }

        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState springStone = Biome22FeatureHelper.steamingSpringStone();
        BlockState steamVent = Biome22FeatureHelper.steamVent();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Carve a cozy steaming hot-spring pocket on the leaning side if terrain is level enough
        int poolCenterX = baseX + leanDir.getStepX() * 3 + sideDir.getStepX();
        int poolCenterZ = baseZ + leanDir.getStepZ() * 3 + sideDir.getStepZ();
        int poolGround = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, poolCenterX, groundY, poolCenterZ, 3, 3);
        if (poolGround != Integer.MIN_VALUE && Math.abs(poolGround - groundY) <= 1) {
            Set<Long> poolWater = new HashSet<>();
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    int px = poolCenterX + dx;
                    int pz = poolCenterZ + dz;
                    if (Math.abs(px - baseX) <= 1 && Math.abs(pz - baseZ) <= 1) {
                        continue;
                    }
                    double d = Math.hypot(dx, dz);
                    if (d > 2.9D || !Biome22FeatureHelper.canWrite(level, centerChunk, px, poolGround + 1, pz)) {
                        continue;
                    }
                    Biome22FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, px, poolGround - 1, pz, sinter, tuff, 6);
                    if (d <= 1.85D) {
                        boolean isVent = (dx == 0 && dz == 0);
                        Biome22FeatureHelper.safeSetBlock(
                                level, centerChunk, cursor, px, poolGround - 1, pz, isVent ? steamVent : springStone);
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, px, poolGround, pz, water);
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, px, poolGround + 1, pz, air);
                        poolWater.add(BlockPos.asLong(px, poolGround, pz));
                    } else {
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, px, poolGround, pz, sinter);
                    }
                }
            }
            for (long packed : poolWater) {
                int wx = BlockPos.getX(packed);
                int wy = BlockPos.getY(packed);
                int wz = BlockPos.getZ(packed);
                for (Direction h : Direction.Plane.HORIZONTAL) {
                    int nx = wx + h.getStepX();
                    int nz = wz + h.getStepZ();
                    if (poolWater.contains(BlockPos.asLong(nx, wy, nz))) {
                        continue;
                    }
                    cursor.set(nx, wy, nz);
                    if (!Biome22FeatureHelper.isSolidAlpineGround(level.getBlockState(cursor))) {
                        Biome22FeatureHelper.fillNaturalFoundationDown(
                                level, centerChunk, cursor, nx, wy - 1, nz, sinter, tuff, 6);
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, nx, wy, nz, sinter);
                    }
                }
            }
        }

        // 2. Grounded crooked Silver Pine trunk (100% 6-connected at every bend!)
        BlockState logY = Biome22FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState logLean = Biome22FeatureHelper.silverPineLog(leanDir.getAxis());
        BlockState leaves = Biome22FeatureHelper.persistentFrostWillowLeaves();

        Biome22FeatureHelper.fillNaturalFoundationDown(
                level, centerChunk, cursor, baseX, groundY, baseZ, Blocks.COARSE_DIRT.defaultBlockState(), tuff, 6);

        for (Direction rootDir : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int rx = baseX + rootDir.getStepX();
            int rz = baseZ + rootDir.getStepZ();
            int ry = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, rx, groundY, rz, 2, 2);
            if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 1) {
                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, ry + 1, rz, logY);
                break;
            }
        }

        List<BlockPos> lowerNodes = new ArrayList<>();
        int curX = baseX;
        int curZ = baseZ;
        int bend1 = 3;
        int bend2 = Math.max(5, trunkHeight - 2);

        for (int h = 0; h < trunkHeight; h++) {
            int y = baseY + h;
            if (h == bend1 || h == bend2) {
                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, curX, y, curZ, logY);
                curX += leanDir.getStepX();
                curZ += leanDir.getStepZ();
                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, curX, y, curZ, logLean);
            } else {
                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, curX, y, curZ, logY);
            }
            if (h >= 1 && h <= 3) {
                lowerNodes.add(new BlockPos(curX, y, curZ));
            }
        }

        int topY = baseY + trunkHeight - 1;

        // Arching boughs
        for (Direction bDir : Direction.Plane.HORIZONTAL) {
            BlockState bLog = Biome22FeatureHelper.silverPineLog(bDir.getAxis());
            int bx1 = curX + bDir.getStepX();
            int bz1 = curZ + bDir.getStepZ();
            placeLeafOrLogIfClear(level, centerChunk, cursor, bx1, topY, bz1, bLog);
            if (bDir == leanDir || random.nextBoolean()) {
                placeLeafOrLogIfClear(level, centerChunk, cursor, bx1 + bDir.getStepX(), topY - 1, bz1 + bDir.getStepZ(), bLog);
            }
        }

        // 3. Rounded weeping canopy of Frost-Willow Leaves
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.hypot(dx, dz) <= 2.15D) {
                    placeLeafIfClear(level, centerChunk, cursor, curX + dx, topY + 1, curZ + dz, leaves);
                }
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double d = Math.hypot(dx, dz);
                if (d <= 3.15D) {
                    placeLeafIfClear(level, centerChunk, cursor, curX + dx, topY, curZ + dz, leaves);
                }
                if (d <= 2.35D) {
                    placeLeafIfClear(level, centerChunk, cursor, curX + dx, topY - 1, curZ + dz, leaves);
                }
            }
        }

        // 4. Cling Vapor-Weaver Lichen to lower trunk
        for (BlockPos node : lowerNodes) {
            Direction out = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            Biome22FeatureHelper.tryClingVaporLichen(
                    level, centerChunk, cursor,
                    node.getX() + out.getStepX(), node.getY(), node.getZ() + out.getStepZ(),
                    out.getOpposite());
        }

        // 5. Drape supported Frost-Willow Vines curtains around the outer canopy rim
        for (Direction outwardDir : Direction.Plane.HORIZONTAL) {
            Direction inwardDir = outwardDir.getOpposite();
            Direction latDir = outwardDir.getClockWise();
            for (int lat = -2; lat <= 2; lat++) {
                if (Math.abs(lat) == 2 && random.nextFloat() < 0.40F) {
                    continue;
                }
                int stepOut = (Math.abs(lat) == 2) ? 2 : 3;
                int vx = curX + outwardDir.getStepX() * stepOut + latDir.getStepX() * lat;
                int vz = curZ + outwardDir.getStepZ() * stepOut + latDir.getStepZ() * lat;
                if (Biome22FeatureHelper.canWrite(level, centerChunk, vx, topY - 1, vz)) {
                    cursor.set(vx, topY - 1, vz);
                    if (!level.getBlockState(cursor).isAir() && !level.getBlockState(cursor).is(Blocks.SNOW)) {
                        vx += outwardDir.getStepX();
                        vz += outwardDir.getStepZ();
                    }
                    int vineLen = (outwardDir == leanDir ? 3 : 2) + random.nextInt(2);
                    Biome22FeatureHelper.hangSupportedWillowVineCurtain(
                            level, centerChunk, cursor, vx, topY - 1, vz, inwardDir, vineLen);
                }
            }
        }

        // 6. Basal Alpine Mist-Bell & Mist-Veil Fern tufts
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();
        for (int i = 0; i < 4; i++) {
            int fx = baseX + random.nextInt(7) - 3;
            int fz = baseZ + random.nextInt(7) - 3;
            int fy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, groundY, fz, 2, 3);
            if (fy != Integer.MIN_VALUE) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i % 2 == 0) ? mistBell : fern);
            }
        }

        return true;
    }

    private static boolean canTreeReplace(BlockState state) {
        return state.isAir()
                || state.is(Blocks.SNOW)
                || Biome22FeatureHelper.safeIsTag(state, BlockTags.LEAVES)
                || Biome22FeatureHelper.safeIsTag(state, BlockTags.REPLACEABLE)
                || Biome22FeatureHelper.safeIsTag(state, BlockTags.FLOWERS);
    }

    private static void placeLeafOrLogIfClear(
            WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState state
    ) {
        if (!Biome22FeatureHelper.canWrite(level, chunk, x, y, z)) {
            return;
        }
        cursor.set(x, y, z);
        if (canTreeReplace(level.getBlockState(cursor))) {
            Biome22FeatureHelper.safeSetBlock(level, chunk, cursor, x, y, z, state);
        }
    }

    private static void placeLeafIfClear(
            WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos cursor,
            int x, int y, int z, BlockState leaves
    ) {
        if (!Biome22FeatureHelper.canWrite(level, chunk, x, y, z)) {
            return;
        }
        cursor.set(x, y, z);
        BlockState existing = level.getBlockState(cursor);
        if (existing.isAir() || existing.is(Blocks.SNOW)) {
            Biome22FeatureHelper.safeSetBlock(level, chunk, cursor, x, y, z, leaves);
        }
    }
}
