package ddraig.net.entropica.worldgen.feature.biome26;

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
 * Biome #26 Feature 5: {@code void_cracked_alpine_crystal_geode_cleft}
 * Cracked-open surface geode cleft built of {@code void_stone}, {@code void_crystal_block},
 * {@code void_crystal_cluster}, and {@code aegis_crystal_cluster}.
 */
public class SplitVoidCrystalGeodeFeature extends Feature<NoneFeatureConfiguration> {

    public SplitVoidCrystalGeodeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 54 || rawOrigin.getY() >= level.getMaxY() - 12) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 5);
        if (gy == Integer.MIN_VALUE
                || Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        Direction openDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockState voidStone = Biome26FeatureHelper.voidStone();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState crystalBlock = Biome26FeatureHelper.voidCrystalBlock();
        BlockState air = Blocks.AIR.defaultBlockState();

        double outerR = 3.3D + random.nextDouble() * 0.5D;
        double crystalR = outerR - 0.95D;
        double hollowR = crystalR - 0.95D;
        int centerY = gy + 1;

        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -3; dy <= 4; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    double dist = Math.sqrt(dx * dx + (dy * 0.92D) * (dy * 0.92D) + dz * dz);
                    if (dist > outerR) {
                        continue;
                    }
                    int wx = cx + dx;
                    int wy = centerY + dy;
                    int wz = cz + dz;

                    // Wedge cleft opening toward sky and openDir
                    double frontDot = dx * openDir.getStepX() + dz * openDir.getStepZ();
                    boolean inSplitWedge = (dy >= 1 && Math.abs(dx * openDir.getStepZ() - dz * openDir.getStepX()) <= 1.2D)
                            || (frontDot >= 1.1D && dy >= 0);

                    if (inSplitWedge || dist <= hollowR) {
                        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, air);
                    } else if (dist <= crystalR) {
                        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, crystalBlock);
                    } else {
                        BlockState shell = ((dx + dy + dz) & 1) == 0 ? voidStone : deepslate;
                        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, shell);
                    }
                }
            }
        }

        // Line exposed inner crystal walls with directional Void & Aegis crystal clusters
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    int wx = cx + dx;
                    int wy = centerY + dy;
                    int wz = cz + dz;
                    if (!Biome26FeatureHelper.isWithinWriteWindow(centerChunk, wx, wz)) {
                        continue;
                    }
                    cursor.set(wx, wy, wz);
                    if (!level.getBlockState(cursor).is(crystalBlock.getBlock())) {
                        continue;
                    }
                    for (Direction dir : Direction.values()) {
                        if (random.nextFloat() < 0.38F) {
                            boolean useAegis = random.nextInt(3) == 0;
                            Biome26FeatureHelper.tryPlaceCrystalCluster(
                                    level, centerChunk, cursor,
                                    wx + dir.getStepX(), wy + dir.getStepY(), wz + dir.getStepZ(),
                                    dir, useAegis);
                        }
                    }
                }
            }
        }

        return true;
    }
}
