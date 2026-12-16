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
 * Biome #39 Feature #6: Fulgurite Glass Spine Dike ({@code static_steppe_fulgurite_glass_spine}).
 * Raises a diagonal 5-7 block low jagged pure-cube dike (height 1-3) of
 * {@code wind_sheared_fulgurite}, {@code shattered_fulgurite}, {@code fulgurite_gravel_glass},
 * and {@code Blocks.COARSE_DIRT}.
 */
public class FulguriteGlassSpineDikeFeature extends Feature<NoneFeatureConfiguration> {

    public FulguriteGlassSpineDikeFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome39FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome39FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int anchorY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (anchorY == Integer.MIN_VALUE || anchorY + 6 >= level.getMaxY() - 2) {
            return false;
        }

        int dxStep = random.nextBoolean() ? 1 : -1;
        int dzStep = random.nextBoolean() ? 1 : -1;
        int len = 5 + random.nextInt(3); // 5..7 diagonal dike steps
        int startIdx = -(len / 2);
        int peakCrestH = 2 + random.nextInt(2); // 2..3 blocks high at central spine crest

        // Verify gentle steppe terrain along the diagonal spine
        for (int i = 0; i < len; i++) {
            int s = startIdx + i;
            int sx = ox + dxStep * s;
            int sz = oz + dzStep * s;
            int gy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, sx, anchorY, sz, 2, 3);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - anchorY) > 2) {
                return false;
            }
        }

        BlockState windSheared = Biome39FeatureHelper.windShearedFulgurite();
        BlockState shattered = Biome39FeatureHelper.shatteredFulgurite();
        BlockState gravelGlass = Biome39FeatureHelper.fulguriteGravelGlass();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState stoneFill = Blocks.STONE.defaultBlockState();

        for (int i = 0; i < len; i++) {
            int s = startIdx + i;
            int sx = ox + dxStep * s;
            int sz = oz + dzStep * s;
            int gy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, sx, anchorY, sz, 2, 3);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            boolean isEnd = (i == 0 || i == len - 1);
            boolean isCenter = (i == len / 2);
            int spineH = isEnd ? 1 : (isCenter ? peakCrestH : Math.max(1, peakCrestH - (i % 2)));

            // Grounded vitrified gravel-glass / coarse-dirt base under the diagonal spine
            BlockState baseCap = (i % 2 == 0) ? gravelGlass : coarseDirt;
            Biome39FeatureHelper.fillFoundationDown(level, center, cursor, sx, gy, sz, stoneFill, baseCap, 3);

            // Jagged pure-cube fulgurite spine column (height 1..3 above ground)
            for (int dy = 1; dy <= spineH; dy++) {
                BlockState crestState;
                if (dy == spineH && isEnd) {
                    crestState = gravelGlass;
                } else if ((i + dy) % 2 == 0) {
                    crestState = windSheared;
                } else {
                    crestState = shattered;
                }
                Biome39FeatureHelper.safeSetBlock(level, center, cursor, sx, gy + dy, sz, crestState);
            }

            // Orthogonal linking shoulder cube so diagonal steps form a continuous grounded dike
            if (i < len - 1) {
                int bridgeX = sx + dxStep;
                int bridgeZ = sz;
                int bgy = Biome39FeatureHelper.findGroundYNear(level, center, cursor, bridgeX, gy, bridgeZ, 2, 2);
                if (bgy != Integer.MIN_VALUE && Math.abs(bgy - gy) <= 1) {
                    BlockState shoulderGround = (i % 2 == 0) ? coarseDirt : gravelGlass;
                    Biome39FeatureHelper.fillFoundationDown(
                            level, center, cursor, bridgeX, bgy, bridgeZ, stoneFill, shoulderGround, 3);
                    if (!isEnd || i == 0) {
                        BlockState lowBridge = (i % 2 == 0) ? shattered : windSheared;
                        Biome39FeatureHelper.safeSetSoft(
                                level, center, cursor, bridgeX, bgy + 1, bridgeZ, lowBridge);
                    }
                }
            }
        }

        return true;
    }
}
