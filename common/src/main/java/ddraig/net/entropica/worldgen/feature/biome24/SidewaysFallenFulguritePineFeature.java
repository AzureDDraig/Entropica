package ddraig.net.entropica.worldgen.feature.biome24;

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
 * Biome #24 Feature 6: {@code lightning_peak_fallen_fulgurite_pine}
 * Sideways-grounded fallen {@code Fulgurite Pine Log} ({@code Axis.X} or {@code Axis.Z} ONLY,
 * strictly {@code 0} vertical {@code Axis.Y} logs!) struck down onto dry {@code Coarse Gravel}
 * and {@code Fulgurite Block}, with horizontal {@code Spruce Wood} root flare and glowing
 * {@code Static Fungal Shelf-Caps} along its flanks.
 */
public class SidewaysFallenFulguritePineFeature extends Feature<NoneFeatureConfiguration> {

    public SidewaysFallenFulguritePineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 64 || rawOrigin.getY() >= level.getMaxY() - 7) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (centerGy == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, centerGy, cz, 8)) {
            return false;
        }

        Direction logDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction flankDir = logDir.getClockWise();
        Direction.Axis horizAxis = logDir.getAxis(); // strictly Axis.X or Axis.Z!

        int halfLen = 2 + random.nextInt(2); // 5 to 7 blocks long
        for (int t = -halfLen; t <= halfLen; t++) {
            int lx = cx + logDir.getStepX() * t;
            int lz = cz + logDir.getStepZ() * t;
            int gy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, lx, centerGy, lz, 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - centerGy) > 1) {
                return false;
            }
        }

        BlockState fulguritePineHoriz = Biome24FeatureHelper.fulguritePineLog(horizAxis);
        BlockState strippedSpruceHoriz = Biome24FeatureHelper.strippedSpruceLog(horizAxis);
        BlockState sidewaysRoot = Biome24FeatureHelper.spruceWood(flankDir.getAxis());
        BlockState fulgurite = Biome24FeatureHelper.fulguriteBlock();
        BlockState coarseGravel = Biome24FeatureHelper.coarseGravel();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState bramble = Biome24FeatureHelper.shieldingBramble();
        BlockState spearGrass = Biome24FeatureHelper.staticSpearGrass();

        for (int t = -halfLen; t <= halfLen; t++) {
            int lx = cx + logDir.getStepX() * t;
            int lz = cz + logDir.getStepZ() * t;
            Biome24FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, lx, centerGy, lz, tuff, coarseGravel, 4);
            Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, centerGy, lz,
                    (t == -halfLen) ? fulgurite : coarseGravel);

            int logY = centerGy + 1;
            BlockState seg = (t == 1 && random.nextBoolean()) ? strippedSpruceHoriz : fulguritePineHoriz;
            Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, logY, lz, seg);

            // Colonizing Static Fungal Shelf-Caps on horizontal flanks
            if (Math.abs(t) <= halfLen - 1) {
                if (random.nextFloat() < 0.55F) {
                    Biome24FeatureHelper.tryAttachStaticShelf(level, centerChunk, cursor, lx, logY, lz, flankDir);
                } else if (random.nextFloat() < 0.45F) {
                    Biome24FeatureHelper.tryAttachStaticShelf(
                            level, centerChunk, cursor, lx, logY, lz, flankDir.getOpposite());
                }
            }
        }

        // Sideways root flare at struck base end (-halfLen)
        int rootX = cx - logDir.getStepX() * halfLen + flankDir.getStepX();
        int rootZ = cz - logDir.getStepZ() * halfLen + flankDir.getStepZ();
        int rootGy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, rootX, centerGy, rootZ, 2, 2);
        if (rootGy != Integer.MIN_VALUE && Math.abs(rootGy - centerGy) <= 1) {
            Biome24FeatureHelper.fillNaturalFoundationDown(
                    level, centerChunk, cursor, rootX, rootGy, rootZ, tuff, coarseGravel, 4);
            Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, rootX, rootGy + 1, rootZ, sidewaysRoot);
        }

        // Flanking dry conductive flora
        for (int i = 0; i < 3; i++) {
            int t = random.nextInt(halfLen * 2 + 1) - halfLen;
            Direction side = random.nextBoolean() ? flankDir : flankDir.getOpposite();
            int fx = cx + logDir.getStepX() * t + side.getStepX();
            int fz = cz + logDir.getStepZ() * t + side.getStepZ();
            int fy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, centerGy, fz, 2, 2);
            if (fy != Integer.MIN_VALUE) {
                Biome24FeatureHelper.tryPlacePeakFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i == 0) ? bramble : spearGrass);
            }
        }
        return true;
    }
}
