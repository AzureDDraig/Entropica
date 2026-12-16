package ddraig.net.entropica.worldgen.feature.biome19;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #19 Feature #10b: {@code Boreal Understory Flora Patch}.
 *
 * <p>Scatters {@code entropica:silver_wintergreen}, {@code Mist-Veil Fern}, {@code Rimebloom},
 * rare {@code Auroral Buttercup}, vanilla {@code Fern} / {@code Large Fern}, and mature
 * {@code Sweet Berry Bushes} across mossy boreal clearings and pool rims.</p>
 */
public class SilverPineTaigaFloraPatchFeature extends Feature<NoneFeatureConfiguration> {

    public SilverPineTaigaFloraPatchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int placed = 0;
        for (int i = 0; i < 6; i++) {
            int dx = random.nextInt(11) - 5;
            int dz = random.nextInt(11) - 5;
            int wx = rawOrigin.getX() + dx;
            int wz = rawOrigin.getZ() + dz;

            int gy = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, rawOrigin.getY(), wz, 2, 3);
            if (gy == Integer.MIN_VALUE || !Biome19FeatureHelper.canWrite(level, centerChunk, wx, gy + 2, wz)) {
                continue;
            }

            cursor.set(wx, gy + 1, wz);
            BlockState atPos = level.getBlockState(cursor);
            if (!atPos.isAir() && !atPos.is(Blocks.SNOW)) {
                continue;
            }

            float roll = random.nextFloat();
            if (roll < 0.30F) {
                Biome19FeatureHelper.tryPlaceFloraDirect(
                        level, centerChunk, cursor, wx, gy + 1, wz,
                        Biome19FeatureHelper.SILVER_WINTERGREEN_ID, Blocks.SWEET_BERRY_BUSH);
                placed++;
            } else if (roll < 0.52F) {
                BlockState fern = Blocks.FERN.defaultBlockState();
                if (fern.canSurvive(level, cursor)) {
                    level.setBlock(cursor, fern, Block.UPDATE_CLIENTS);
                    placed++;
                }
            } else if (roll < 0.68F) {
                Biome19FeatureHelper.tryPlaceFloraDirect(
                        level, centerChunk, cursor, wx, gy + 1, wz,
                        Biome19FeatureHelper.MIST_VEIL_FERN_ID, Blocks.FERN);
                placed++;
            } else if (roll < 0.80F) {
                Biome19FeatureHelper.tryPlaceFloraDirect(
                        level, centerChunk, cursor, wx, gy + 1, wz,
                        Biome19FeatureHelper.RIMEBLOOM_ID, Blocks.FERN);
                placed++;
            } else if (roll < 0.88F) {
                BlockPos basePos = new BlockPos(wx, gy + 1, wz);
                if (level.getBlockState(basePos.above()).isAir()
                        && Blocks.LARGE_FERN.defaultBlockState().canSurvive(level, basePos)) {
                    DoublePlantBlock.placeAt(level, Blocks.LARGE_FERN.defaultBlockState(), basePos, Block.UPDATE_CLIENTS);
                    placed++;
                }
            } else if (roll < 0.95F) {
                BlockState berry = Blocks.SWEET_BERRY_BUSH.defaultBlockState()
                        .setValue(SweetBerryBushBlock.AGE, 2 + random.nextInt(2));
                if (berry.canSurvive(level, cursor)) {
                    level.setBlock(cursor, berry, Block.UPDATE_CLIENTS);
                    placed++;
                }
            } else {
                ResourceLocation buttercup = Biome19FeatureHelper.AURORAL_BUTTERCUP_ID;
                Biome19FeatureHelper.tryPlaceFlora(level, centerChunk, cursor, wx, gy + 1, wz, buttercup, Blocks.DANDELION);
                placed++;
            }
        }

        return placed > 0;
    }
}
