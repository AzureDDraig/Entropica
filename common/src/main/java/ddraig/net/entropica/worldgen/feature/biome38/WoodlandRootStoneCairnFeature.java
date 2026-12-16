package ddraig.net.entropica.worldgen.feature.biome38;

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
 * Biome #38 Feature #11: Woodland Root-Stone Cairn ({@code whispering_grove_woodland_root_stone_cairn}).
 * Stacks an unworked 3-4 block pure-cube forest waymarker of {@code abyssal_root_stone},
 * {@code Blocks.MOSSY_COBBLESTONE}, and {@code Blocks.TUFF} capped with {@code whispering_moss}.
 */
public class WoodlandRootStoneCairnFeature extends Feature<NoneFeatureConfiguration> {

    public WoodlandRootStoneCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome38FeatureHelper.isWithinWriteWindow(center, ox - 3, oz - 3)
                || !Biome38FeatureHelper.isWithinWriteWindow(center, ox + 3, oz + 3)) {
            return false;
        }

        int baseY = Biome38FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        int stackH = 3 + random.nextInt(2); // 3..4 blocks tall above ground
        for (int dy = 1; dy <= stackH; dy++) {
            cursor.set(ox, baseY + dy, oz);
            if (!Biome38FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState rootStone = Biome38FeatureHelper.abyssalRootStone();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState whisperMoss = Biome38FeatureHelper.whisperingMoss();

        // Grounded unworked root-stone plinth collar
        Biome38FeatureHelper.fillFoundationDown(level, center, cursor, ox, baseY, oz, rootStone, rootStone, 3);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int bx = ox + dir.getStepX();
            int bz = oz + dir.getStepZ();
            int by = Biome38FeatureHelper.findGroundYNear(level, center, cursor, bx, baseY, bz, 1, 2);
            if (by != Integer.MIN_VALUE && Math.abs(by - baseY) <= 1) {
                BlockState collar = ((dir.get2DDataValue() & 1) == 0) ? rootStone : mossyCobble;
                Biome38FeatureHelper.fillFoundationDown(level, center, cursor, bx, by, bz, rootStone, collar, 3);
            }
        }

        // Unworked boulder buttresses at baseY + 1
        Biome38FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + 1, oz, mossyCobble);
        Direction braceA = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction braceB = braceA.getClockWise();
        Biome38FeatureHelper.safeSetSoft(level, center, cursor,
                ox + braceA.getStepX(), baseY + 1, oz + braceA.getStepZ(), rootStone);
        Biome38FeatureHelper.safeSetSoft(level, center, cursor,
                ox + braceB.getStepX(), baseY + 1, oz + braceB.getStepZ(), tuff);
        if (random.nextBoolean()) {
            Direction braceC = braceA.getOpposite();
            Biome38FeatureHelper.safeSetSoft(level, center, cursor,
                    ox + braceC.getStepX(), baseY + 1, oz + braceC.getStepZ(), rootStone);
        }

        // Mid pure-cube waymarker shaft
        if (stackH == 3) {
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + 2, oz, tuff);
        } else {
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + 2, oz, rootStone);
            Biome38FeatureHelper.safeSetSoft(level, center, cursor,
                    ox + braceA.getStepX(), baseY + 2, oz + braceA.getStepZ(), mossyCobble);
            Biome38FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + 3, oz, tuff);
        }

        // Whispering-moss cap crowning the woodland cairn
        Biome38FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + stackH, oz, whisperMoss);

        // Optional sparse hush_bell_lily or sun_dew_clover at the cairn toe
        Direction floraDir = braceB.getOpposite();
        int fx = ox + floraDir.getStepX();
        int fz = oz + floraDir.getStepZ();
        int fy = Biome38FeatureHelper.findGroundYNear(level, center, cursor, fx, baseY, fz, 1, 2);
        if (fy != Integer.MIN_VALUE) {
            Biome38FeatureHelper.tryPlaceGroveFlora(level, center, cursor, random, fx, fy + 1, fz,
                    random.nextBoolean() ? "hush_bell_lily" : "sun_dew_clover");
        }

        return true;
    }
}
