package ddraig.net.entropica.worldgen.feature.biome24;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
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
 * Biome #24 Feature 4: {@code lightning_peak_oxidized_copper_dyke}
 * Exposed natural mountain ridge seam of banded {@code Block of Raw Copper}, {@code Copper Ore},
 * and {@code Deepslate Copper Ore} erupting through {@code Stone} and {@code Tuff}
 * (strictly zero solid smelted copper blocks, zero {@code cut_copper}, zero {@code copper_infused_stone}).
 */
public class OxidizedCopperDykeFeature extends Feature<NoneFeatureConfiguration> {

    public OxidizedCopperDykeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 66 || rawOrigin.getY() >= level.getMaxY() - 8) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 4);
        if (centerGy == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome24FeatureHelper.isNearRelayStructure(level, centerChunk, cursor, cx, centerGy, cz, 8)) {
            return false;
        }

        double angle = random.nextDouble() * Math.PI;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        int halfLen = 3 + random.nextInt(2); // 7..9 blocks long
        boolean highSummit = centerGy >= 140;

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState copperOre = Blocks.COPPER_ORE.defaultBlockState();
        BlockState deepslateCopper = Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState();
        BlockState rawCopper = Blocks.RAW_COPPER_BLOCK.defaultBlockState();

        int placed = 0;
        for (int s = -halfLen; s <= halfLen; s++) {
            int px = cx + (int) Math.round(cos * s);
            int pz = cz + (int) Math.round(sin * s);
            int gy = Biome24FeatureHelper.findGroundYNear(level, centerChunk, cursor, px, centerGy, pz, 3, 3);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }
            int crestH = (Math.abs(s) <= 1 ? 2 : 1) + (highSummit && Math.abs(s) == 0 ? 1 : 0);
            Biome24FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, px, gy, pz, stone, tuff, 4);

            for (int dy = 0; dy <= crestH; dy++) {
                BlockState state;
                if (dy == 1) {
                    state = rawCopper;
                } else {
                    state = random.nextBoolean() ? copperOre : deepslateCopper;
                }
                Biome24FeatureHelper.safeSetBlock(level, centerChunk, cursor, px, gy + dy, pz, state);
                placed++;
            }
        }
        return placed >= 6;
    }
}
