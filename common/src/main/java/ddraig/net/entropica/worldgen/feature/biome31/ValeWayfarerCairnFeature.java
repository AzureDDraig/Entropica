package ddraig.net.entropica.worldgen.feature.biome31;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * Biome #31 Natural Feature #9: Vale Wayfarer Cairn
 * ({@code amber_pine_vale_wayfarer_cairn}).
 *
 * <p>Stacked {@code 1x1x1} full-cube {@link Blocks#COBBLESTONE} &amp; {@link Blocks#MOSSY_COBBLESTONE}
 * waymarker ({@code 3x3} base tapering to {@code 1x1}, {@code 0} bricks, {@code 0} stairs, {@code 0} slabs)
 * topped with a single {@code entropica:amber_pine_fence} post and {@code entropica:amber_torch}
 * to mark nearby {@code entropica:seeping_pine_pitch} pools.</p>
 */
public class ValeWayfarerCairnFeature extends Feature<NoneFeatureConfiguration> {

    public ValeWayfarerCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int gy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 4, 6);
        if (gy == Integer.MIN_VALUE || gy <= level.getMinY() + 6 || gy + 8 >= level.getMaxY() - 1) {
            return false;
        }

        if (!TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, cx - 5, cz - 5)
                || !TaigaMarginPineBerryMosaicFeature.isWithinWriteWindow(centerChunk, cx + 5, cz + 5)) {
            return false;
        }

        // Verify level trail footing across the 3x3 cairn base
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int ngy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, cx + dx, gy, cz + dz, 2, 2);
                if (ngy == Integer.MIN_VALUE || Math.abs(ngy - gy) > 1) {
                    return false;
                }
            }
        }

        int cairnBodyHeight = 2 + random.nextInt(2); // 2..3 full stone courses above ground before fence + torch
        for (int dy = 1; dy <= cairnBodyHeight + 3; dy++) {
            cursor.set(cx, gy + dy, cz);
            if (!TaigaMarginPineBerryMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState duff = TaigaMarginPineBerryMosaicFeature.resinousPineDuff();
        BlockState pitch = TaigaMarginPineBerryMosaicFeature.seepingPinePitch();
        BlockState fencePost = TaigaMarginPineBerryMosaicFeature.amberPineFencePost();
        BlockState amberTorch = TaigaMarginPineBerryMosaicFeature.amberTorch();

        // 1. Grounded 3x3 full-cube Cobblestone & Mossy Cobblestone plinth + cardinal shoulder stones
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int bx = cx + dx;
                int bz = cz + dz;
                BlockState baseStone = random.nextFloat() < 0.55F ? mossyCobble : cobble;
                TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, gy, bz, stone, baseStone, 5);
                TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(level, centerChunk, cursor, bx, gy + 1, bz);

                // Tapered shoulder stones on cardinal sides (3x3 plinth -> cardinal cross at gy + 1 -> 1x1 spire)
                boolean isCardinal = (Math.abs(dx) + Math.abs(dz) == 1);
                if (isCardinal && (cairnBodyHeight >= 3 || random.nextFloat() < 0.75F)) {
                    BlockState shoulder = random.nextFloat() < 0.60F ? mossyCobble : cobble;
                    TaigaMarginPineBerryMosaicFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, bx, gy + 1, bz, shoulder);
                }
            }
        }

        // 2. Central 1x1x1 stone column tapering upward
        for (int h = 1; h <= cairnBodyHeight; h++) {
            BlockState shaftStone = (h == 1 && random.nextFloat() < 0.65F)
                    ? mossyCobble
                    : (random.nextFloat() < 0.65F ? cobble : mossyCobble);
            TaigaMarginPineBerryMosaicFeature.safeSetBlock(
                    level, centerChunk, cursor, cx, gy + h, cz, shaftStone);
        }

        // 3. Single upright Amber-Pine Fence post + glowing Amber Torch crowning the apex
        int fenceY = gy + cairnBodyHeight + 1;
        int torchY = fenceY + 1;
        TaigaMarginPineBerryMosaicFeature.safeSetBlock(level, centerChunk, cursor, cx, fenceY, cz, fencePost);
        BlockPos torchPos = new BlockPos(cx, torchY, cz);
        if (TaigaMarginPineBerryMosaicFeature.safeCanSurvive(amberTorch, level, torchPos)) {
            level.setBlock(torchPos, amberTorch, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        } else {
            TaigaMarginPineBerryMosaicFeature.safeSetBlock(level, centerChunk, cursor, cx, torchY, cz, amberTorch);
        }

        // 4. Nearby flush Seeping Pine-Pitch pool & Resinous Pine Duff margin that the cairn warns travelers about
        int pitchPatches = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            if (pitchPatches >= 2) {
                break;
            }
            int px = cx + dir.getStepX() * 3;
            int pz = cz + dir.getStepZ() * 3;
            int pgy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                    level, centerChunk, cursor, px, gy, pz, 2, 2);
            if (pgy == Integer.MIN_VALUE || !isFlushPitchPocket(level, cursor, px, pgy, pz)) {
                continue;
            }

            TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, px, pgy, pz, stone, pitch, 3);
            TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(level, centerChunk, cursor, px, pgy + 1, pz);

            for (Direction rimDir : Direction.Plane.HORIZONTAL) {
                int rx = px + rimDir.getStepX();
                int rz = pz + rimDir.getStepZ();
                if (Math.abs(rx - cx) <= 1 && Math.abs(rz - cz) <= 1) {
                    continue;
                }
                int rgy = TaigaMarginPineBerryMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, rx, pgy, rz, 1, 1);
                if (rgy == pgy && random.nextFloat() < 0.65F) {
                    BlockState rimCap = (rimDir == dir.getClockWise() && isFlushPitchPocket(level, cursor, rx, rgy, rz))
                            ? pitch
                            : duff;
                    TaigaMarginPineBerryMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, rx, rgy, rz, stone, rimCap, 3);
                    TaigaMarginPineBerryMosaicFeature.clearWarmSnowAt(level, centerChunk, cursor, rx, rgy + 1, rz);
                }
            }
            pitchPatches++;
        }

        return true;
    }

    private static boolean isFlushPitchPocket(WorldGenLevel level, BlockPos.MutableBlockPos cursor, int x, int y, int z) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            cursor.set(x + dir.getStepX(), y, z + dir.getStepZ());
            BlockState adj = level.getBlockState(cursor);
            if (!adj.getFluidState().isEmpty() || !TaigaMarginPineBerryMosaicFeature.isNaturalValeGround(adj)) {
                return false;
            }
        }
        return true;
    }
}
