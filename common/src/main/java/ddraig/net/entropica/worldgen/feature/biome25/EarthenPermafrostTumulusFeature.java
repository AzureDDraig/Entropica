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
 * Biome #25 Feature 3: {@code frost_tomb_barrow_earthen_tumulus_mound}
 * Rounded earthen &amp; permafrost burial mound ({@code Podzol}, {@code Barrow Moss}, {@code Coarse Dirt},
 * {@code Packed Ice}) ringed with rough {@code Cobbled Deepslate} kerbstones and crowned with a
 * {@code Basalt Column} &amp; {@code Aegis-Plated Stone} grave-marker menhir.
 */
public class EarthenPermafrostTumulusFeature extends Feature<NoneFeatureConfiguration> {

    public EarthenPermafrostTumulusFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 60 || rawOrigin.getY() >= level.getMaxY() - 12) {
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

        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState barrowMoss = Biome25FeatureHelper.barrowMoss();
        BlockState necroticSoil = Biome25FeatureHelper.necroticSoil();

        int rad = 3 + random.nextInt(2); // 3..4 radius
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > rad + 0.35D) {
                    continue;
                }
                int moundH = Math.max(0, (int) Math.round((1.0D - (dist / (rad + 0.5D))) * 3.2D));
                Biome25FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, cx + dx, gy, cz + dz, cobbledDeep, coarseDirt, 4);
                for (int dy = 1; dy <= moundH; dy++) {
                    boolean top = (dy == moundH);
                    BlockState blk;
                    if (!top) {
                        blk = (dy == 1 && dist <= 1.6D) ? packedIce : necroticSoil;
                    } else if (dist >= rad - 0.55D) {
                        blk = cobbledDeep; // kerbstone ring
                    } else {
                        int roll = Math.floorMod(dx * 7 + dz * 13 + random.nextInt(3), 5);
                        blk = (roll == 0) ? packedIce : ((roll == 1) ? barrowMoss : podzol);
                    }
                    Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, gy + dy, cz + dz, blk);
                }
            }
        }

        int apexY = gy + 3;
        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, apexY + 1, cz,
                Biome25FeatureHelper.basaltColumn(Direction.Axis.Y));
        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, apexY + 2, cz,
                Biome25FeatureHelper.aegisPlatedStone());
        Biome25FeatureHelper.tryPlaceBarrowFlora(level, centerChunk, cursor, cx + 1, apexY + 1, cz,
                Biome25FeatureHelper.necroticRoseOfJericho(true));
        return true;
    }
}
