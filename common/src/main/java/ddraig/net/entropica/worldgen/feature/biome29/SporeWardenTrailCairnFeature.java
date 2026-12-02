package ddraig.net.entropica.worldgen.feature.biome29;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.util.FenceConnectionHelper;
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
 * Biome #29 Natural Feature #9: Spore-Warden Trail Cairn ({@code spore_wood_alpine_lantern_cairn}).
 * Rough dry-stacked {@code Cobblestone}, {@code Mossy Cobblestone}, and {@code Tuff} mountain waymarker
 * cairn (strictly {@code 0} bricks) beside a {@code 4}-tall {@code Silver-Pine Fence} post with a
 * horizontal {@code Silver-Pine Fence} arm hanging a {@code Spore-Warden Lantern} ({@code HANGING = true}),
 * invoking {@link FenceConnectionHelper#connectFencesAround} so the vertical post, cairn stone, and
 * horizontal lantern arm connect seamlessly.
 */
public class SporeWardenTrailCairnFeature extends Feature<NoneFeatureConfiguration> {

    public SporeWardenTrailCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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

        // Keep gy within [origin.y - 6, origin.y + 3] so gy + 1..4 lies strictly inside ry = 8 of origin!
        int gy = SporePodTaigaFloraMosaicFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 3, 6);
        if (gy == Integer.MIN_VALUE || gy + 6 >= level.getMaxY() - 1) {
            return false;
        }

        if (!SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx - 3, cz - 3)
                || !SporePodTaigaFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx + 3, cz + 3)) {
            return false;
        }

        Direction chosenArmDir = null;
        for (Direction candidateArm : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            Direction candidateCairn = candidateArm.getOpposite();
            int cairnX = cx + candidateCairn.getStepX();
            int cairnZ = cz + candidateCairn.getStepZ();
            int armX = cx + candidateArm.getStepX();
            int armZ = cz + candidateArm.getStepZ();

            int cairnGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, cairnX, gy, cairnZ, 1, 2);
            int armGy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, armX, gy, armZ, 2, 3);
            if (cairnGy == Integer.MIN_VALUE || Math.abs(cairnGy - gy) > 1 || armGy == Integer.MIN_VALUE) {
                continue;
            }

            boolean clear = true;
            for (int dy = 1; dy <= 5; dy++) {
                cursor.set(cx, gy + dy, cz);
                if (!SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                    clear = false;
                    break;
                }
                cursor.set(armX, gy + dy, armZ);
                if (!SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                    clear = false;
                    break;
                }
                cursor.set(cairnX, gy + dy, cairnZ);
                if (!SporePodTaigaFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                    clear = false;
                    break;
                }
            }
            if (clear) {
                chosenArmDir = candidateArm;
                break;
            }
        }

        if (chosenArmDir == null) {
            return false;
        }

        Direction cairnDir = chosenArmDir.getOpposite();
        Direction sideLeft = chosenArmDir.getCounterClockWise();
        Direction sideRight = chosenArmDir.getClockWise();

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState cobblestone = Blocks.COBBLESTONE.defaultBlockState();
        BlockState mossyCobblestone = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState loam = SporePodTaigaFloraMosaicFeature.mycelialTaigaLoam();
        BlockState fence = SporePodTaigaFloraMosaicFeature.silverPineFence();
        BlockState hangingLantern = SporePodTaigaFloraMosaicFeature.sporeWardenLanternHanging();
        BlockState mossCarpet = SporePodTaigaFloraMosaicFeature.frozenSporeMossCarpet();

        // 1. Grounded foundation under the Silver-Pine Fence post
        SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, gy, cz, stone, tuff, 4);

        // 2. Rough dry-stacked Cobblestone, Mossy Cobblestone & Tuff cairn right beside the post (0 bricks!)
        int cairnX = cx + cairnDir.getStepX();
        int cairnZ = cz + cairnDir.getStepZ();
        SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, cairnX, gy, cairnZ, stone, mossyCobblestone, 4);

        int cairnHeight = 2 + random.nextInt(2); // 2..3 blocks tall adjacent to the 4-tall fence post
        for (int h = 1; h <= cairnHeight; h++) {
            BlockState cairnRock = (h == cairnHeight)
                    ? tuff
                    : pickCairnStone(random, cobblestone, mossyCobblestone, tuff);
            SporePodTaigaFloraMosaicFeature.safeSetBlock(
                    level, centerChunk, cursor, cairnX, gy + h, cairnZ, cairnRock);
        }
        if (random.nextFloat() < 0.60F) {
            SporePodTaigaFloraMosaicFeature.tryPlaceCarpetNoIce(
                    level, centerChunk, cursor, cairnX, gy + cairnHeight + 1, cairnZ, mossCarpet);
        }

        // Low dry-laid buttress stones flanking the cairn base (kept clear of the hanging lantern side!)
        for (Direction buttressDir : new Direction[]{cairnDir, sideLeft, sideRight}) {
            if (random.nextFloat() < 0.72F) {
                int bx = cairnX + buttressDir.getStepX();
                int bz = cairnZ + buttressDir.getStepZ();
                int bgy = SporePodTaigaFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, bx, gy, bz, 1, 2);
                if (bgy != Integer.MIN_VALUE && Math.abs(bgy - gy) <= 1) {
                    BlockState baseRock = pickCairnStone(random, cobblestone, mossyCobblestone, tuff);
                    SporePodTaigaFloraMosaicFeature.fillNaturalFoundationDown(
                            level, centerChunk, cursor, bx, bgy, bz, stone, loam, 4);
                    SporePodTaigaFloraMosaicFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, bx, bgy + 1, bz, baseRock);
                }
            }
        }

        // 3. 4-tall vertical Silver-Pine Fence post + horizontal Silver-Pine Fence lantern arm
        for (int h = 1; h <= 4; h++) {
            SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, cx, gy + h, cz, fence);
        }

        int armX = cx + chosenArmDir.getStepX();
        int armZ = cz + chosenArmDir.getStepZ();
        SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, armX, gy + 4, armZ, fence);

        // 4. Hanging Spore-Warden Lantern (HANGING = true) directly beneath the horizontal fence arm
        int lanternY = gy + 3;
        SporePodTaigaFloraMosaicFeature.safeSetBlock(level, centerChunk, cursor, armX, lanternY, armZ, hangingLantern);
        BlockPos lanternPos = new BlockPos(armX, lanternY, armZ);
        if (level.getBlockState(lanternPos).is(hangingLantern.getBlock())) {
            level.scheduleTick(lanternPos, hangingLantern.getBlock(), 20);
        }

        // 5. Connect vertical fence post, adjacent cairn stones, and horizontal fence arm cleanly!
        FenceConnectionHelper.connectFencesAround(level, origin, 4, 8, 4);

        return true;
    }

    private BlockState pickCairnStone(
            RandomSource random, BlockState cobblestone, BlockState mossyCobblestone, BlockState tuff
    ) {
        float roll = random.nextFloat();
        if (roll < 0.36F) {
            return cobblestone;
        }
        return roll < 0.72F ? mossyCobblestone : tuff;
    }
}
