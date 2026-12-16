package ddraig.net.entropica.worldgen.feature.biome36;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #36 Feature #3: Subterranean Lantern-Cap Dome ({@code cold_abyssal_chasm_subterranean_lantern_cap_dome}).
 * Grows a 1x1 Bell-Lantern or 2x2 Grand Medusa-Dome giant subterranean mushroom using
 * {@code abyssal_lantern_cap_stem}, {@code abyssal_lantern_cap_hyphae}, {@code abyssal_lantern_cap_block},
 * {@code abyssal_lantern_cap_pore_block}, and glowing {@code abyssal_lantern_cap_gill_block} underneath.
 */
public class SubterraneanLanternCapDomeFeature extends Feature<NoneFeatureConfiguration> {

    public SubterraneanLanternCapDomeFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome36FeatureHelper.isWithinWriteWindow(center, ox - 8, oz - 8)
                || !Biome36FeatureHelper.isWithinWriteWindow(center, ox + 8, oz + 8)) {
            return false;
        }

        int groundY = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, ox, origin.getY(), oz);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        int clearance = Biome36FeatureHelper.measureVerticalClearance(level, cursor, ox, groundY, oz, 22);
        if (clearance < 9) {
            return false;
        }

        boolean medusa2x2 = clearance >= 15 && random.nextInt(3) == 0;
        boolean ok = medusa2x2
                ? placeMedusaDome(level, center, cursor, random, ox, groundY, oz, Math.min(13 + random.nextInt(4), clearance - 3))
                : placeBellDome(level, center, cursor, random, ox, groundY, oz, Math.min(9 + random.nextInt(4), clearance - 3));
        if (!ok) {
            return false;
        }

        for (int i = 0; i < 2; i++) {
            int fx = ox + random.nextInt(7) - 3;
            int fz = oz + random.nextInt(7) - 3;
            int fy = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, fx, groundY, fz, 2, 3);
            if (fy != Integer.MIN_VALUE) {
                Biome36FeatureHelper.safeSetBlock(level, center, cursor, fx, fy, fz, Biome36FeatureHelper.abyssalChasmMoss());
                Biome36FeatureHelper.tryPlaceCaveFlora(level, center, cursor, fx, fy + 1, fz,
                        i == 0 ? "abyssal_lantern_cap_mushroom" : "rime_cap_mushroom");
            }
        }
        return true;
    }

    private static boolean placeBellDome(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         RandomSource random, int tx, int groundY, int tz, int height) {
        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!Biome36FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState moss = Biome36FeatureHelper.abyssalChasmMoss();
        BlockState stemY = Biome36FeatureHelper.abyssalLanternCapStem(Direction.Axis.Y);
        BlockState hyphaeY = Biome36FeatureHelper.abyssalLanternCapHyphae(Direction.Axis.Y);
        BlockState cap = Biome36FeatureHelper.abyssalLanternCapBlock();
        BlockState pore = Biome36FeatureHelper.abyssalLanternCapPoreBlock();
        BlockState gill = Biome36FeatureHelper.abyssalLanternCapGillBlock();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 4) continue;
                int ry = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    Biome36FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, slate, moss, 3);
                }
            }
        }

        for (int dy = 0; dy <= height; dy++) {
            Biome36FeatureHelper.safeSetBlock(level, center, cursor, tx, groundY + dy, tz, stemY);
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rx = tx + dir.getStepX();
            int rz = tz + dir.getStepZ();
            Biome36FeatureHelper.fillFoundationDown(level, center, cursor, rx, groundY, rz, slate, hyphaeY, 2);
            Biome36FeatureHelper.safeSetSoft(level, center, cursor, rx, groundY + 1, rz, hyphaeY);
            if (random.nextBoolean()) {
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, rx, groundY + 2, rz, hyphaeY);
            }
        }

        int bellRimY = groundY + height - 2;
        int[][] gillDrops = {
                {-2, 0}, {2, 0}, {0, -2}, {0, 2},
                {-2, -2}, {2, -2}, {-2, 2}, {2, 2},
                {-1, 0}, {1, 0}, {0, -1}, {0, 1}
        };
        for (int[] off : gillDrops) {
            if (Biome36FeatureHelper.isClearOfCaveWall(level, cursor, tx + off[0], bellRimY - 1, tz + off[1])) {
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + off[0], bellRimY - 1, tz + off[1], gill);
            }
        }

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) continue;
                int absX = Math.abs(dx);
                int absZ = Math.abs(dz);
                if (absX == 3 && absZ == 3) continue;
                boolean outerRing = absX == 3 || absZ == 3 || (absX == 2 && absZ == 2);
                if (Biome36FeatureHelper.isClearOfCaveWall(level, cursor, tx + dx, bellRimY, tz + dz)) {
                    Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, bellRimY, tz + dz, outerRing ? cap : gill);
                }
            }
        }

        for (int layer = 1; layer <= 2; layer++) {
            int y = bellRimY + layer;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    int absX = Math.abs(dx);
                    int absZ = Math.abs(dz);
                    if (layer == 2 && absX == 2 && absZ == 2) continue;
                    boolean outer = absX == 2 || absZ == 2;
                    Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, y, tz + dz, outer ? cap : pore);
                }
            }
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 2) {
                    Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, bellRimY + 3, tz + dz, cap);
                }
            }
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1) continue;
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, bellRimY + 4, tz + dz, cap);
            }
        }
        return true;
    }

    private static boolean placeMedusaDome(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                           RandomSource random, int tx, int groundY, int tz, int height) {
        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!Biome36FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState moss = Biome36FeatureHelper.abyssalChasmMoss();
        BlockState stemY = Biome36FeatureHelper.abyssalLanternCapStem(Direction.Axis.Y);
        BlockState hyphaeY = Biome36FeatureHelper.abyssalLanternCapHyphae(Direction.Axis.Y);
        BlockState cap = Biome36FeatureHelper.abyssalLanternCapBlock();
        BlockState pore = Biome36FeatureHelper.abyssalLanternCapPoreBlock();
        BlockState gill = Biome36FeatureHelper.abyssalLanternCapGillBlock();

        for (int dx = -2; dx <= 3; dx++) {
            for (int dz = -2; dz <= 3; dz++) {
                double dSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (dSq > 6.5D) continue;
                int ry = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, tx + dx, groundY, tz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    Biome36FeatureHelper.fillFoundationDown(level, center, cursor, tx + dx, ry, tz + dz, slate, moss, 3);
                }
            }
        }

        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                for (int dy = 0; dy <= height; dy++) {
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, tx + dx, groundY + dy, tz + dz, stemY);
                }
            }
        }

        int[][] fins = {
                {-1, 0}, {-1, 1}, {2, 0}, {2, 1},
                {0, -1}, {1, -1}, {0, 2}, {1, 2}
        };
        for (int i = 0; i < fins.length; i++) {
            int fx = tx + fins[i][0];
            int fz = tz + fins[i][1];
            int fh = (i % 2 == 0) ? 3 : 2;
            Biome36FeatureHelper.fillFoundationDown(level, center, cursor, fx, groundY, fz, slate, hyphaeY, 2);
            for (int dy = 1; dy <= fh; dy++) {
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, fx, groundY + dy, fz, hyphaeY);
            }
        }

        int rimY = groundY + height - 2;
        for (int dx = -4; dx <= 5; dx++) {
            for (int dz = -4; dz <= 5; dz++) {
                if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) continue;
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                boolean innerCeiling = distSq <= 9.0D;
                boolean outerLobe = distSq >= 15.5D && distSq <= 21.0D && ((dx + dz) & 1) == 0;
                if ((innerCeiling || outerLobe) && Biome36FeatureHelper.isClearOfCaveWall(level, cursor, tx + dx, rimY - 1, tz + dz)) {
                    Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, rimY - 1, tz + dz, gill);
                }
            }
        }

        for (int dx = -5; dx <= 6; dx++) {
            for (int dz = -5; dz <= 6; dz++) {
                if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) continue;
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 27.0D && Biome36FeatureHelper.isClearOfCaveWall(level, cursor, tx + dx, rimY, tz + dz)) {
                    Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, rimY, tz + dz, distSq >= 14.5D ? cap : gill);
                }
            }
        }

        for (int dx = -4; dx <= 5; dx++) {
            for (int dz = -4; dz <= 5; dz++) {
                if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) continue;
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 20.5D) {
                    Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, rimY + 1, tz + dz, distSq >= 10.0D ? cap : pore);
                }
            }
        }

        for (int dx = -3; dx <= 4; dx++) {
            for (int dz = -3; dz <= 4; dz++) {
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 13.5D) {
                    Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, rimY + 2, tz + dz, distSq >= 5.5D ? cap : pore);
                }
            }
        }

        for (int dx = -2; dx <= 3; dx++) {
            for (int dz = -2; dz <= 3; dz++) {
                double distSq = Math.pow(dx - 0.5D, 2) + Math.pow(dz - 0.5D, 2);
                if (distSq <= 7.0D) {
                    Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, rimY + 3, tz + dz, cap);
                }
            }
        }

        for (int dx = -1; dx <= 2; dx++) {
            for (int dz = -1; dz <= 2; dz++) {
                if ((dx == -1 || dx == 2) && (dz == -1 || dz == 2)) continue;
                Biome36FeatureHelper.safeSetSoft(level, center, cursor, tx + dx, rimY + 4, tz + dz, cap);
            }
        }
        return true;
    }
}
