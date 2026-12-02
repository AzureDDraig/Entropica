package ddraig.net.entropica.worldgen.feature.biome21;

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
 * Biome #21 Feature #11: {@code Fractured Basalt-Prism Erratic} ({@code 4-6} blocks wide).
 *
 * <p>Places a fallen hexagonal {@code entropica:basalt_column} &amp; {@code Chiseled Eclipse Basalt}
 * boulder deeply embedded into local ridge rock (zero floating undersides), split open at its heart to
 * expose {@code Void Quartz Block}, {@code Budding Void Quartz}, {@code Aegis Quartz Block}, and
 * directional Void Quartz buds/clusters.</p>
 */
public class ShadedRidgeBasaltPrismErraticFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeBasaltPrismErraticFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 5, 6);
        if (gy == Integer.MIN_VALUE || gy + 7 >= level.getMaxY()) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis prismAxis = alongX ? Direction.Axis.X : Direction.Axis.Z;

        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState basaltPrism = Biome21FeatureHelper.basaltColumn(prismAxis);
        BlockState chisEclipse = Biome21FeatureHelper.chiseledEclipseBasalt();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();
        BlockState buddingVoidQuartz = Biome21FeatureHelper.buddingVoidQuartz();
        BlockState aegisQuartz = Biome21FeatureHelper.aegisQuartzBlock();
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();
        BlockState blueCarpet = Biome21FeatureHelper.blueFrozenMossCarpet();

        for (int u = -3; u <= 3; u++) {
            for (int w = -2; w <= 2; w++) {
                int wx = alongX ? (cx + u) : (cx + w);
                int wz = alongX ? (cz + w) : (cz + u);

                boolean placedColumn = false;
                for (int dy = 0; dy <= 3; dy++) {
                    double d = Math.abs(w + 0.25D * u) / 1.85D
                            + Math.abs(dy - (1.2D + 0.20D * u)) / 1.75D
                            + Math.abs(u) / 3.4D;
                    if (d <= 1.22D) {
                        if (!placedColumn) {
                            // Root erratic column down into solid ground so zero edge blocks ever float
                            Biome21FeatureHelper.fillFoundationDown(
                                    level, centerChunk, cursor, wx, gy + dy - 1, wz, deepslate, basalt, 8);
                            placedColumn = true;
                        }
                        BlockState blk;
                        if (u == 0 && w == 0 && dy == 2) {
                            blk = buddingVoidQuartz;
                        } else if (Math.abs(u) <= 1 && dy >= 2 && Math.abs(w) <= 1) {
                            blk = (((u + w) & 1) == 0) ? voidQuartz : aegisQuartz;
                        } else if (Math.floorMod(u + dy + w, 4) == 0) {
                            blk = chisEclipse;
                        } else {
                            blk = basaltPrism;
                        }
                        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy + dy, wz, blk);
                    }
                }
            }
        }

        // Sprout Void Quartz Cluster & Medium/Small buds from the split geode core
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor, cx, gy + 3, cz, Direction.UP, 4);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor,
                alongX ? (cx + 1) : cx, gy + 3, alongX ? cz : (cz + 1), Direction.UP, 3);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor,
                cx, gy + 2, cz, alongX ? Direction.SOUTH : Direction.EAST, 2);

        int mgy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx - 2, gy, cz + 2, 3, 4);
        if (mgy != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, cx - 2, mgy + 1, cz + 2, eclipseMoss);
        }
        int cgy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + 2, gy, cz + 2, 3, 4);
        if (cgy != Integer.MIN_VALUE) {
            Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, cx + 2, cgy + 1, cz + 2, blueCarpet);
        }

        return true;
    }
}
