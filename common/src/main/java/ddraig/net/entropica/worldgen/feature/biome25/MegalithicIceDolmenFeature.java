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
 * Biome #25 Feature 2: {@code frost_tomb_barrow_dolmen_crypt_arch}
 * Prehistoric megalithic stone &amp; permafrost table-tomb (rough {@code Cobbled Deepslate},
 * {@code Tuff}, {@code Basalt Column}, &amp; {@code Packed Ice} capstone over {@code Necrotic Soil}
 * and {@code Crypt-Grave Roots} — strictly zero cut bricks!).
 */
public class MegalithicIceDolmenFeature extends Feature<NoneFeatureConfiguration> {

    public MegalithicIceDolmenFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 2, 3);
        if (gy == Integer.MIN_VALUE || Biome25FeatureHelper.isNearCatacombsStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState necroticSoil = Biome25FeatureHelper.necroticSoil();
        BlockState basaltY = Biome25FeatureHelper.basaltColumn(Direction.Axis.Y);

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.hypot(dx, dz) <= 2.5D) {
                    BlockState cap = (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? necroticSoil : cobbledDeep;
                    Biome25FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, cx + dx, gy, cz + dz, tuff, cap, 4);
                }
            }
        }

        // Three rough orthostat legs supporting a heavy megalithic stone & permafrost capstone
        int[][] legs = {{-2, -1}, {2, -1}, {0, 2}};
        for (int[] leg : legs) {
            for (int dy = 1; dy <= 3; dy++) {
                BlockState legBlk = (dy == 2) ? basaltY : cobbledDeep;
                Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + leg[0], gy + dy, cz + leg[1], legBlk);
            }
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.hypot(dx, dz) <= 2.3D) {
                    BlockState slab = ((dx + dz) % 3 == 0) ? packedIce : ((Math.abs(dx) == 2) ? tuff : cobbledDeep);
                    Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, gy + 4, cz + dz, slab);
                    if (Math.hypot(dx, dz) <= 1.2D) {
                        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, gy + 5, cz + dz,
                                (dx == 0 && dz == 0) ? packedIce : Biome25FeatureHelper.barrowMoss());
                    }
                }
            }
        }

        Biome25FeatureHelper.tryPlaceBarrowFlora(
                level, centerChunk, cursor, cx, gy + 1, cz, Biome25FeatureHelper.cryptGraveRoot());
        Biome25FeatureHelper.tryPlaceBarrowFlora(
                level, centerChunk, cursor, cx - 1, gy + 1, cz + 1, Biome25FeatureHelper.necroticRoseOfJericho(random.nextBoolean()));
        return true;
    }
}
