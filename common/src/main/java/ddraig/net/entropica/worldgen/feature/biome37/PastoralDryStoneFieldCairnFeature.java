package ddraig.net.entropica.worldgen.feature.biome37;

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
 * Biome #37 Feature #11: Pastoral Dry-Stone Field Cairn ({@code mossy_meadow_pastoral_dry_stone_field_cairn}).
 * Stacks a simple weathered shepherd waymarker cairn (height 3-4, 100% full cubes of {@code overgrown_stone},
 * {@code Blocks.MOSSY_COBBLESTONE}, {@code Blocks.TUFF}, and {@code Blocks.CALCITE}) topped with {@code vitae_moss}.
 */
public class PastoralDryStoneFieldCairnFeature extends Feature<NoneFeatureConfiguration> {

    public PastoralDryStoneFieldCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 3, oz - 3)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 3, oz + 3)) {
            return false;
        }

        int baseY = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        int stackH = 3 + random.nextInt(2); // 3..4 blocks tall above ground
        for (int dy = 1; dy <= stackH; dy++) {
            cursor.set(ox, baseY + dy, oz);
            if (!Biome37FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();

        // Grounded dry-stone plinth collar
        Biome37FeatureHelper.fillFoundationDown(level, center, cursor, ox, baseY, oz, overgrown, overgrown, 3);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int bx = ox + dir.getStepX();
            int bz = oz + dir.getStepZ();
            int by = Biome37FeatureHelper.findGroundYNear(level, center, cursor, bx, baseY, bz, 1, 2);
            if (by != Integer.MIN_VALUE && Math.abs(by - baseY) <= 1) {
                BlockState collar = ((dir.get2DDataValue() & 1) == 0) ? overgrown : mossyCobble;
                Biome37FeatureHelper.fillFoundationDown(level, center, cursor, bx, by, bz, overgrown, collar, 3);
            }
        }

        // Lower buttress boulders at baseY + 1
        Biome37FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + 1, oz, mossyCobble);
        Direction braceA = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction braceB = braceA.getClockWise();
        Biome37FeatureHelper.safeSetSoft(level, center, cursor,
                ox + braceA.getStepX(), baseY + 1, oz + braceA.getStepZ(), overgrown);
        Biome37FeatureHelper.safeSetSoft(level, center, cursor,
                ox + braceB.getStepX(), baseY + 1, oz + braceB.getStepZ(), tuff);
        if (random.nextBoolean()) {
            Direction braceC = braceA.getOpposite();
            Biome37FeatureHelper.safeSetSoft(level, center, cursor,
                    ox + braceC.getStepX(), baseY + 1, oz + braceC.getStepZ(), overgrown);
        }

        // Mid dry-stone shaft with a pale calcite waymarker stone
        if (stackH == 3) {
            Biome37FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + 2, oz, calcite);
        } else {
            Biome37FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + 2, oz, tuff);
            Biome37FeatureHelper.safeSetSoft(level, center, cursor,
                    ox + braceA.getStepX(), baseY + 2, oz + braceA.getStepZ(), overgrown);
            Biome37FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + 3, oz, calcite);
        }

        // Vitae-moss cap stone crowning the shepherd cairn
        Biome37FeatureHelper.safeSetBlock(level, center, cursor, ox, baseY + stackH, oz, vitaeMoss);

        // Optional sparse clover or butter-bell beside the cairn toe
        Direction floraDir = braceB.getOpposite();
        int fx = ox + floraDir.getStepX();
        int fz = oz + floraDir.getStepZ();
        int fy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, fx, baseY, fz, 1, 2);
        if (fy != Integer.MIN_VALUE) {
            Biome37FeatureHelper.tryPlaceMeadowFlora(level, center, cursor, random, fx, fy + 1, fz,
                    random.nextBoolean() ? "sun_dew_clover" : "meadow_butter_bell");
        }

        return true;
    }
}
