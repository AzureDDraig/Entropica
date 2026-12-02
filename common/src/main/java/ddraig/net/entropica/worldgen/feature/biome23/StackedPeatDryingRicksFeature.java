package ddraig.net.entropica.worldgen.feature.biome23;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #23 Feature 3: {@code boreal_heath_peat_drying_stacks}
 * Traditional boreal moorland fuel rickles — stacked rows of freshly cut {@code Rotten Peat}
 * curing atop {@code Coarse Dirt} work-pads and {@code Spruce Trapdoor} drying slats,
 * anchored by {@code Spruce Fence} end-stakes and {@code Boreal Heather} tufts.
 */
public class StackedPeatDryingRicksFeature extends Feature<NoneFeatureConfiguration> {

    public StackedPeatDryingRicksFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 8) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, groundY, cz, 9)) {
            return false;
        }

        Direction rowDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction sideDir = rowDir.getClockWise();

        for (int u = -2; u <= 2; u++) {
            for (int w = -2; w <= 2; w++) {
                int wx = cx + rowDir.getStepX() * u + sideDir.getStepX() * w;
                int wz = cz + rowDir.getStepZ() * u + sideDir.getStepZ() * w;
                int gy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, groundY, wz, 2, 2);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - groundY) > 1) {
                    return false;
                }
            }
        }

        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState fence = Biome23FeatureHelper.spruceFence();
        BlockState slatCap = Biome23FeatureHelper.spruceTrapdoor(rowDir, Half.BOTTOM, false);
        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState mossCarpet = Biome23FeatureHelper.barrowMossCarpet();

        // 1. Trampled Coarse Dirt & Podzol drying pad
        for (int u = -2; u <= 2; u++) {
            for (int w = -2; w <= 2; w++) {
                if (Math.abs(u) == 2 && Math.abs(w) == 2) {
                    continue;
                }
                int wx = cx + rowDir.getStepX() * u + sideDir.getStepX() * w;
                int wz = cz + rowDir.getStepZ() * u + sideDir.getStepZ() * w;
                Biome23FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, groundY, wz, coarseDirt, podzol, 5);
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY, wz,
                        ((u + w) % 2 == 0) ? coarseDirt : podzol);
            }
        }

        // 2. Twin parallel Rotten Peat drying rows (w = -1 and w = +1) with Spruce Trapdoor weather slats
        for (int w : new int[]{-1, 1}) {
            int stakeStartX = cx + rowDir.getStepX() * -2 + sideDir.getStepX() * w;
            int stakeStartZ = cz + rowDir.getStepZ() * -2 + sideDir.getStepZ() * w;
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, stakeStartX, groundY + 1, stakeStartZ, fence);
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, stakeStartX, groundY + 2, stakeStartZ, fence);

            for (int u = -1; u <= 1; u++) {
                int rx = cx + rowDir.getStepX() * u + sideDir.getStepX() * w;
                int rz = cz + rowDir.getStepZ() * u + sideDir.getStepZ() * w;
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, groundY + 1, rz, rottenPeat);
                if (u == 0 || (w == -1 && u == -1) || (w == 1 && u == 1)) {
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, groundY + 2, rz, rottenPeat);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, groundY + 3, rz, slatCap);
                } else {
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, groundY + 2, rz, slatCap);
                }
            }

            int stakeEndX = cx + rowDir.getStepX() * 2 + sideDir.getStepX() * w;
            int stakeEndZ = cz + rowDir.getStepZ() * 2 + sideDir.getStepZ() * w;
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, stakeEndX, groundY + 1, stakeEndZ, fence);
        }

        // 3. Scattered Boreal Heather & Barrow Moss Carpet around the drying pad
        for (int i = 0; i < 4; i++) {
            int fx = cx + random.nextInt(7) - 3;
            int fz = cz + random.nextInt(7) - 3;
            int fy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, groundY, fz, 2, 2);
            if (fy != Integer.MIN_VALUE) {
                Biome23FeatureHelper.tryPlaceHeathFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i % 2 == 0) ? heather : mossCarpet);
            }
        }

        return true;
    }
}
