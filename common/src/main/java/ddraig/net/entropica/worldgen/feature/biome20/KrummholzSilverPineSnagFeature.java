package ddraig.net.entropica.worldgen.feature.biome20;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #20 Feature #10: {@code Windswept Krummholz Silver-Pine Snag} ({@code 4-7} blocks tall).
 *
 * <p>Places a gnarled, wind-sheared timberline {@code Silver Pine} conifer anchored onto a dry
 * rocky {@code Andesite}/{@code Tuff} outcrop, using clean unsplit concentric-ring log ends and
 * sparse {@code PERSISTENT = true} {@code Silver Pine Leaves}.</p>
 */
public class KrummholzSilverPineSnagFeature extends Feature<NoneFeatureConfiguration> {

    public KrummholzSilverPineSnagFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        for (int dy = 1; dy <= 7; dy++) {
            cursor.set(cx, groundY + dy, cz);
            if (!Biome20FeatureHelper.isAirOrReplaceableScreeCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        Direction leanDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int lx = leanDir.getStepX();
        int lz = leanDir.getStepZ();
        int trunkH = 3 + random.nextInt(3); // 3..5 base vertical trunk

        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState logY = Biome20FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState logLean = Biome20FeatureHelper.silverPineLog(leanDir.getAxis());
        BlockState leaves = Biome20FeatureHelper.persistentSilverPineLeaves();
        BlockState dustScrub = Biome20FeatureHelper.windBlownDustScrub();
        BlockState saxifrage = Biome20FeatureHelper.quartzSaxifrage();

        // 1. Grounded rocky root anchor
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 1) {
                    int rx = cx + dx;
                    int rz = cz + dz;
                    int rgy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, rx, groundY, rz, 2, 3);
                    if (rgy != Integer.MIN_VALUE) {
                        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, rgy, rz,
                                (((dx + dz) & 1) == 0) ? andesite : tuff);
                        if (dx != 0 || dz != 0) {
                            cursor.set(rx, rgy + 1, rz);
                            if (level.getBlockState(cursor).isAir() && random.nextBoolean()) {
                                Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, rgy + 1, rz, tuff);
                            }
                        }
                    }
                }
            }
        }

        // 2. Gnarled wind-sheared Silver Pine trunk + leaning limb
        for (int dy = 0; dy <= trunkH; dy++) {
            Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + dy, cz, logY);
        }
        int limb1X = cx + lx;
        int limb1Z = cz + lz;
        int limb2X = cx + lx * 2;
        int limb2Z = cz + lz * 2;
        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, limb1X, groundY + trunkH, limb1Z, logLean);
        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, limb2X, groundY + trunkH + 1, limb2Z, logY);

        // 3. Asymmetric wind-flagged persistent foliage pad (0 floating leaves!)
        int[][] leafOffsets = {
                {0, trunkH + 1, 0},
                {lx, trunkH + 1, lz},
                {lx, trunkH + 2, lz},
                {lx - lz, trunkH + 1, lz + lx},
                {lx + lz, trunkH + 1, lz - lx},
                {lx * 2, trunkH + 2, lz * 2},
                {lx * 2 - lz, trunkH + 1, lz * 2 + lx},
                {lx * 2 + lz, trunkH + 1, lz * 2 - lx},
                {lx * 3, trunkH + 1, lz * 3}
        };
        for (int[] off : leafOffsets) {
            int fx = cx + off[0];
            int fy = groundY + off[1];
            int fz = cz + off[2];
            cursor.set(fx, fy, fz);
            if (Biome20FeatureHelper.canWrite(level, centerChunk, fx, fy, fz) && level.getBlockState(cursor).isAir()) {
                Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, fx, fy, fz, leaves);
            }
        }

        int flX = cx - lx * 2;
        int flZ = cz - lz * 2;
        int flGy = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, flX, groundY, flZ, 2, 3);
        if (flGy != Integer.MIN_VALUE) {
            Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor, flX, flGy + 1, flZ,
                    random.nextBoolean() ? dustScrub : saxifrage);
        }

        return true;
    }
}
