package ddraig.net.entropica.worldgen.feature.biome23;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #23 Feature 8: {@code boreal_heath_fallen_nurse_log}
 * Grounded fallen mossy {@code Spruce Log} and {@code Stripped Spruce Log} colonized along
 * its flanks by glowing {@code Blight Fungal Shelf Caps}, {@code Barrow Moss Carpet},
 * {@code Soot-Veil Blight-Caps}, and {@code Boreal Heather}.
 */
public class FallenBlightShelfNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenBlightShelfNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 7) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerGy == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, centerGy, cz, 8)) {
            return false;
        }

        Direction logDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction flankDir = logDir.getClockWise();
        Direction.Axis axis = logDir.getAxis();

        int halfLen = 2 + random.nextInt(2); // 5 to 7 blocks long
        for (int t = -halfLen; t <= halfLen; t++) {
            int lx = cx + logDir.getStepX() * t;
            int lz = cz + logDir.getStepZ() * t;
            int gy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, lx, centerGy, lz, 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - centerGy) > 1) {
                return false;
            }
        }

        BlockState spruceLog = Biome23FeatureHelper.spruceLog(axis);
        BlockState strippedLog = Biome23FeatureHelper.strippedSpruceLog(axis);
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState barrowMoss = Biome23FeatureHelper.barrowMoss();
        BlockState mossCarpet = Biome23FeatureHelper.barrowMossCarpet();
        BlockState graveMoss = Biome23FeatureHelper.graveMoss();
        BlockState sootCap = Biome23FeatureHelper.sootVeilBlightCap();
        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState root = Biome23FeatureHelper.spruceWood(flankDir.getAxis());

        // 1. Place grounded fallen Spruce nurse log along terrain contour
        for (int t = -halfLen; t <= halfLen; t++) {
            int lx = cx + logDir.getStepX() * t;
            int lz = cz + logDir.getStepZ() * t;
            Biome23FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, lx, centerGy, lz, rottenPeat, barrowMoss, 4);
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, centerGy, lz,
                    (t % 2 == 0) ? rottenPeat : barrowMoss);

            int logY = centerGy + 1;
            BlockState seg = (t == 0 || (t == halfLen - 1 && random.nextBoolean())) ? strippedLog : spruceLog;
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, logY, lz, seg);

            // Mossy top carpet
            if (random.nextFloat() < 0.55F) {
                Biome23FeatureHelper.tryPlaceHeathFlora(
                        level, centerChunk, cursor, lx, logY + 1, lz,
                        random.nextBoolean() ? mossCarpet : graveMoss);
            }

            // Colonizing Blight Fungal Shelf Caps on both horizontal flanks
            if (Math.abs(t) <= halfLen - 1) {
                if (random.nextFloat() < 0.50F) {
                    Biome23FeatureHelper.tryAttachBlightShelf(level, centerChunk, cursor, lx, logY, lz, flankDir);
                } else if (random.nextFloat() < 0.45F) {
                    Biome23FeatureHelper.tryAttachBlightShelf(
                            level, centerChunk, cursor, lx, logY, lz, flankDir.getOpposite());
                }
            }
        }

        // 2. Root-ball flare at base end (-halfLen) + flanking Soot-Veil Blight-Caps & Heather
        int rootX = cx - logDir.getStepX() * halfLen + flankDir.getStepX();
        int rootZ = cz - logDir.getStepZ() * halfLen + flankDir.getStepZ();
        int rootGy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, rootX, centerGy, rootZ, 2, 2);
        if (rootGy != Integer.MIN_VALUE && Math.abs(rootGy - centerGy) <= 1) {
            Biome23FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, rootX, rootGy, rootZ, rottenPeat, barrowMoss, 4);
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, rootX, rootGy + 1, rootZ, root);
        }

        for (int i = 0; i < 4; i++) {
            int t = random.nextInt(halfLen * 2 + 1) - halfLen;
            Direction side = random.nextBoolean() ? flankDir : flankDir.getOpposite();
            int fx = cx + logDir.getStepX() * t + side.getStepX() * (1 + random.nextInt(2));
            int fz = cz + logDir.getStepZ() * t + side.getStepZ() * (1 + random.nextInt(2));
            int fy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, centerGy, fz, 2, 2);
            if (fy != Integer.MIN_VALUE) {
                Biome23FeatureHelper.tryPlaceHeathFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i % 2 == 0) ? sootCap : heather);
            }
        }

        return true;
    }
}
