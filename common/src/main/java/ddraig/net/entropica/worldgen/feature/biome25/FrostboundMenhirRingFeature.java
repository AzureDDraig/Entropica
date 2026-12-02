package ddraig.net.entropica.worldgen.feature.biome25;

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
 * Biome #25 Feature 4: {@code frost_tomb_barrow_standing_menhir_ring}
 * Ancient circle of rough {@code Cobbled Deepslate}, {@code Tuff}, &amp; {@code Basalt Column}
 * standing stones crusted with {@code Packed Ice} around a central {@code Runed Brazier}.
 */
public class FrostboundMenhirRingFeature extends Feature<NoneFeatureConfiguration> {

    public FrostboundMenhirRingFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 60 || rawOrigin.getY() >= level.getMaxY() - 10) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 2, 3);
        if (gy == Integer.MIN_VALUE || Biome25FeatureHelper.isNearCatacombsStructure(level, centerChunk, cursor, cx, gy, cz, 10)) {
            return false;
        }

        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState basaltY = Biome25FeatureHelper.basaltColumn(Direction.Axis.Y);

        Biome25FeatureHelper.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, gy, cz, tuff, Biome25FeatureHelper.aegisPlatedStone(), 3);
        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 1, cz,
                Biome25FeatureHelper.runedBrazier(random.nextFloat() < 0.65F));

        int stones = 6;
        double radius = 3.6D;
        for (int i = 0; i < stones; i++) {
            double ang = (Math.PI * 2.0D * i) / stones + 0.18D;
            int sx = cx + (int) Math.round(Math.cos(ang) * radius);
            int sz = cz + (int) Math.round(Math.sin(ang) * radius);
            int sGy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, sx, gy, sz, 2, 3);
            if (sGy == Integer.MIN_VALUE || Math.abs(sGy - gy) > 2) {
                continue;
            }
            Biome25FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, sx, sGy, sz, tuff, cobbledDeep, 3);
            int h = 2 + random.nextInt(3); // 2..4 blocks tall (some broken/tilted)
            for (int dy = 1; dy <= h; dy++) {
                BlockState blk = (dy == h && random.nextBoolean()) ? packedIce : ((dy == 2) ? basaltY : cobbledDeep);
                Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, sx, sGy + dy, sz, blk);
            }
        }
        return true;
    }
}
