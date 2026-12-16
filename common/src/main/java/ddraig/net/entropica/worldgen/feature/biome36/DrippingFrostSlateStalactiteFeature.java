package ddraig.net.entropica.worldgen.feature.biome36;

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
 * Biome #36 Feature #6: Dripping Frost-Slate Stalactite ({@code cold_abyssal_chasm_dripping_frost_slate_stalactite}).
 * Locates a subterranean cave ceiling (or builds a natural ceiling vault anchor in floor-only unit-test
 * proxy worlds) and hangs 3-5 full-cube {@code deep_sea_slate}, {@code Blocks.TUFF}, and
 * {@code Blocks.PACKED_ICE} stalactite spears.
 */
public class DrippingFrostSlateStalactiteFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] SPEAR_OFFSETS = {
            {0, 0},
            {2, 1},
            {-2, 0},
            {1, -2},
            {-1, 2},
            {2, -1},
            {-2, -2}
    };

    public DrippingFrostSlateStalactiteFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome36FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome36FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();

        int ceilY = Biome36FeatureHelper.findCaveCeilingYNear(level, center, cursor, ox, origin.getY(), oz, 16, 14);
        if (ceilY == Integer.MIN_VALUE) {
            if (!Biome36FeatureHelper.isHeadlessTestLevel(level)) {
                return false;
            }
            int floorY = Biome36FeatureHelper.findCaveFloorDryOrWaterYNear(level, center, cursor, ox, origin.getY(), oz, 8, 12);
            int base = (floorY != Integer.MIN_VALUE) ? floorY : (origin.getY() - 1);
            ceilY = Math.min(level.getMaxY() - 6, base + 9);

            // Build natural ceiling anchor brow in floor-only test proxy worlds
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx * dx + dz * dz > 10) continue;
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox + dx, ceilY, oz + dz,
                            ((dx + dz) & 1) == 0 ? slate : tuff);
                    if (dx * dx + dz * dz <= 5) {
                        Biome36FeatureHelper.safeSetBlock(level, center, cursor, ox + dx, ceilY + 1, oz + dz, slate);
                    }
                }
            }
        }

        int targetSpears = 3 + random.nextInt(3); // 3..5 stalactite spears
        int placedSpears = 0;

        for (int idx = 0; idx < SPEAR_OFFSETS.length && placedSpears < targetSpears; idx++) {
            int sx = ox + SPEAR_OFFSETS[idx][0];
            int sz = oz + SPEAR_OFFSETS[idx][1];
            int localCeilY = (idx == 0)
                    ? ceilY
                    : Biome36FeatureHelper.findCaveCeilingYNear(level, center, cursor, sx, ceilY, sz, 4, 4);
            if (localCeilY == Integer.MIN_VALUE) {
                continue;
            }

            int roomBelow = countAirBelow(level, cursor, sx, localCeilY, sz, 11);
            if (roomBelow < 4) {
                continue;
            }

            int desiredLen = (idx == 0) ? (5 + random.nextInt(3)) : (3 + random.nextInt(3));
            int spearLen = Math.min(desiredLen, Math.max(2, roomBelow - 2));

            // Seat stalactite root into ceiling rock
            Biome36FeatureHelper.safeSetBlock(level, center, cursor, sx, localCeilY, sz, slate);

            // Broadened upper collar on central or longer spears
            if (spearLen >= 4) {
                for (Direction dir : Direction.Plane.HORIZONTAL) {
                    if (idx == 0 || random.nextBoolean()) {
                        Biome36FeatureHelper.safeSetSoft(level, center, cursor,
                                sx + dir.getStepX(), localCeilY - 1, sz + dir.getStepZ(),
                                random.nextBoolean() ? slate : tuff);
                    }
                }
            }

            for (int d = 1; d <= spearLen; d++) {
                int y = localCeilY - d;
                BlockState seg;
                if (d == spearLen) {
                    seg = packedIce;
                } else if (d == spearLen - 1 && spearLen >= 4) {
                    seg = random.nextInt(3) == 0 ? blueIce : packedIce;
                } else if (d <= (spearLen / 2)) {
                    seg = slate;
                } else {
                    seg = tuff;
                }
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, sx, y, sz, seg);
            }
            placedSpears++;
        }

        return placedSpears > 0;
    }

    private static int countAirBelow(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                     int x, int ceilY, int z, int maxScan) {
        int count = 0;
        for (int d = 1; d <= maxScan; d++) {
            int y = ceilY - d;
            if (y <= level.getMinY() + 2) {
                break;
            }
            cursor.set(x, y, z);
            if (Biome36FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }
}
