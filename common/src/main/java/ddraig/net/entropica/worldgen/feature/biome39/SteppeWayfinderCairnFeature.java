package ddraig.net.entropica.worldgen.feature.biome39;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #39 Feature #10: Steppe Wayfinder Cairn ({@code static_steppe_wayfinder_cairn}).
 * Stacks a pure-cube unworked dry-stone trail cairn consisting of a grounded 3x3 base of
 * {@code Blocks.BASALT} and {@code steppe_turf_stone}, a 2-block central column, and 1
 * {@code charged_fulgurite} or {@code shattered_fulgurite} cap cube on top.
 */
public class SteppeWayfinderCairnFeature extends Feature<NoneFeatureConfiguration> {

    public SteppeWayfinderCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome39FeatureHelper.isWithinWriteWindow(center, ox - 3, oz - 3)
                || !Biome39FeatureHelper.isWithinWriteWindow(center, ox + 3, oz + 3)) {
            return false;
        }

        int baseY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseY == Integer.MIN_VALUE || baseY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int gy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, baseY, oz + dz, 2, 2);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 1) {
                    return false;
                }
            }
        }
        for (int dy = 1; dy <= 4; dy++) {
            cursor.set(ox, baseY + dy, oz);
            if (!Biome39FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState turfStone = Biome39FeatureHelper.steppeTurfStone();
        BlockState stoneFill = Blocks.STONE.defaultBlockState();
        BlockState capCube = random.nextBoolean()
                ? Biome39FeatureHelper.chargedFulgurite()
                : Biome39FeatureHelper.shatteredFulgurite();

        // Grounded 3x3 dry-stone base of Blocks.BASALT and steppe_turf_stone
        int plinthY = baseY + 1;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int wx = ox + dx;
                int wz = oz + dz;
                Biome39FeatureHelper.fillFoundationDown(level, center, cursor, wx, baseY, wz, stoneFill, turfStone, 3);

                boolean isCenter = (dx == 0 && dz == 0);
                boolean isCardinal = (dx == 0 || dz == 0);
                BlockState baseCube = isCenter ? basalt
                        : (isCardinal ? (random.nextBoolean() ? basalt : turfStone)
                        : (random.nextInt(3) == 0 ? basalt : turfStone));
                Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, plinthY, wz, baseCube);
            }
        }

        // 2-block pure-cube central column above the 3x3 base
        Biome39FeatureHelper.safeSetBlock(level, center, cursor, ox, plinthY + 1, oz, basalt);
        Biome39FeatureHelper.safeSetBlock(level, center, cursor, ox, plinthY + 2, oz, basalt);

        // 1 charged_fulgurite or shattered_fulgurite cap cube on top
        Biome39FeatureHelper.safeSetBlock(level, center, cursor, ox, plinthY + 3, oz, capCube);

        return true;
    }
}
