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

/**
 * Biome #22 Feature 10: {@code vaporous_alpine_silver_pine_copse}
 * Sheltered mist-wreathed {@code Silver Pine} stand ({@code 11..15}h primary + companion young pine)
 * rooted in {@code Blue Frozen Moss} basal rings with low grounded {@code Cloud-Bank Cushion} mist drifts.
 */
public class MistWreathedSilverPineCopseFeature extends Feature<NoneFeatureConfiguration> {

    public MistWreathedSilverPineCopseFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 20) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, cx, groundY, cz, 8)) {
            return false;
        }

        int mainHeight = 11 + random.nextInt(5); // 11..15 blocks tall
        if (!checkTrunkClearance(level, centerChunk, cursor, cx, groundY + 1, cz, mainHeight)) {
            return false;
        }

        BlockState logY = Biome22FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState leaves = Biome22FeatureHelper.persistentSilverPineLeaves();
        BlockState blueMoss = Biome22FeatureHelper.blueFrozenMoss();
        BlockState blueMossCarpet = Biome22FeatureHelper.blueFrozenMossCarpet();
        BlockState cloudBank = Biome22FeatureHelper.cloudBankBlock();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();

        // 1. Blue Frozen Moss basal ring around primary Silver Pine
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.hypot(dx, dz) > 2.4D) {
                    continue;
                }
                int gy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + dx, groundY, cz + dz, 2, 2);
                if (gy != Integer.MIN_VALUE) {
                    Biome22FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, cx + dx, gy - 1, cz + dz, blueMoss, tuff, 6);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, gy, cz + dz, blueMoss);
                }
            }
        }

        // 2. Build primary conical alpine Silver Pine
        growConicalSilverPine(level, centerChunk, cursor, cx, groundY + 1, cz, mainHeight, logY, leaves);

        // 3. Optional companion young Silver Pine (7..9 blocks tall) 3..4 blocks away
        Direction compDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction sideDir = compDir.getClockWise();
        int compX = cx + compDir.getStepX() * 3 + sideDir.getStepX();
        int compZ = cz + compDir.getStepZ() * 3 + sideDir.getStepZ();
        int compGround = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, compX, groundY, compZ, 3, 3);
        if (compGround != Integer.MIN_VALUE) {
            int youngH = 7 + random.nextInt(3);
            if (checkTrunkClearance(level, centerChunk, cursor, compX, compGround + 1, compZ, youngH)) {
                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, compX, compGround, compZ, blueMoss);
                growConicalSilverPine(level, centerChunk, cursor, compX, compGround + 1, compZ, youngH, logY, leaves);
            }
        }

        // 4. Grounded Cloud-Bank Cushion mist drift & alpine flora at copse base
        Direction driftDir = compDir.getOpposite();
        for (int s = -1; s <= 1; s++) {
            int mx = cx + driftDir.getStepX() * 2 + sideDir.getStepX() * s;
            int mz = cz + driftDir.getStepZ() * 2 + sideDir.getStepZ() * s;
            int my = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, mx, groundY, mz, 2, 2);
            if (my != Integer.MIN_VALUE && Math.abs(my - groundY) <= 1) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, mx, my + 1, mz,
                        (s == 0) ? cloudBank : blueMossCarpet);
                if (s == 0 && Biome22FeatureHelper.canWrite(level, centerChunk, mx, my + 1, mz)) {
                    cursor.set(mx, my + 1, mz);
                    if (level.getBlockState(cursor).isAir() || level.getBlockState(cursor).is(Blocks.SNOW)) {
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, mx, my + 1, mz, cloudBank);
                    }
                }
            }
        }

        for (int i = 0; i < 5; i++) {
            int fx = cx + random.nextInt(9) - 4;
            int fz = cz + random.nextInt(9) - 4;
            int fy = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, groundY, fz, 2, 3);
            if (fy != Integer.MIN_VALUE) {
                Biome22FeatureHelper.tryPlaceAlpineFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i % 2 == 0) ? mistBell : fern);
            }
        }

        return true;
    }

    private static boolean checkTrunkClearance(
            WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos cursor,
            int x, int baseY, int z, int height
    ) {
        for (int dy = 0; dy <= height + 1; dy++) {
            int rad = (dy >= 3) ? 2 : 0;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (!Biome22FeatureHelper.canWrite(level, chunk, x + dx, baseY + dy, z + dz)) {
                        return false;
                    }
                    cursor.set(x + dx, baseY + dy, z + dz);
                    BlockState st = level.getBlockState(cursor);
                    if (!st.isAir()
                            && !st.is(Blocks.SNOW)
                            && !Biome22FeatureHelper.safeIsTag(st, BlockTags.LEAVES)
                            && !Biome22FeatureHelper.safeIsTag(st, BlockTags.REPLACEABLE)
                            && !Biome22FeatureHelper.safeIsTag(st, BlockTags.FLOWERS)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static void growConicalSilverPine(
            WorldGenLevel level, ChunkPos chunk, BlockPos.MutableBlockPos cursor,
            int x, int baseY, int z, int height, BlockState logY, BlockState leaves
    ) {
        for (int h = 0; h < height; h++) {
            Biome22FeatureHelper.safeSetBlock(level, chunk, cursor, x, baseY + h, z, logY);
        }

        int crownStart = Math.max(3, height / 3);
        for (int h = crownStart; h <= height; h++) {
            double progress = (double) (h - crownStart) / Math.max(1.0D, (double) (height - crownStart));
            double baseRad = (1.0D - progress * 0.72D) * (height >= 11 ? 2.45D : 1.85D);
            double tierRad = ((h % 2) == 0) ? baseRad : Math.max(0.85D, baseRad - 0.55D);
            int rInt = (int) Math.ceil(tierRad);
            for (int dx = -rInt; dx <= rInt; dx++) {
                for (int dz = -rInt; dz <= rInt; dz++) {
                    if (dx == 0 && dz == 0 && h < height) {
                        continue;
                    }
                    if (Math.hypot(dx, dz) <= tierRad) {
                        int lx = x + dx;
                        int ly = baseY + h;
                        int lz = z + dz;
                        if (Biome22FeatureHelper.canWrite(level, chunk, lx, ly, lz)) {
                            cursor.set(lx, ly, lz);
                            BlockState cur = level.getBlockState(cursor);
                            if (cur.isAir() || cur.is(Blocks.SNOW)) {
                                Biome22FeatureHelper.safeSetBlock(level, chunk, cursor, lx, ly, lz, leaves);
                            }
                        }
                    }
                }
            }
        }
        Biome22FeatureHelper.safeSetBlock(level, chunk, cursor, x, baseY + height, z, leaves);
    }
}
