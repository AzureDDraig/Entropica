package ddraig.net.entropica.worldgen.feature.biome30;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #30 Natural Feature #8: Unlit Ranger Sun-Cairn ({@code mirage_peaks_ranger_sun_cairn}).
 * Strictly unlit stacked dry-stone alpine trail cairn ({@code 3-4} blocks tall) built of
 * {@code Stone}, {@code Mossy Cobblestone}, and {@code mirage_strata_slab}, crowned at the apex
 * with a single upright {@code entropica:mirage_glass} sun-sighting prism block.
 */
public class UnlitRangerSunCairnFeature extends Feature<NoneFeatureConfiguration> {

    public UnlitRangerSunCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int gy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                level, centerChunk, cursor, cx, origin.getY(), cz, 4, 6);
        if (gy == Integer.MIN_VALUE || gy <= level.getMinY() + 6 || gy + 6 >= level.getMaxY() - 1) {
            return false;
        }

        if (!MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx - 2, cz - 2)
                || !MirageBlossomTaigaCushionFeature.isWithinWriteWindow(centerChunk, cx + 2, cz + 2)) {
            return false;
        }

        // Require relatively level ridge/col trail footing across the 3x3 plinth
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int ngy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor, cx + dir.getStepX(), gy, cz + dir.getStepZ(), 2, 2);
            if (ngy == Integer.MIN_VALUE || Math.abs(ngy - gy) > 1) {
                return false;
            }
        }

        // Verify clear skyward headroom for the 3..4 block stacked cairn
        int totalHeight = 3 + random.nextInt(2); // 3..4 blocks tall including top Mirage Glass prism
        for (int dy = 1; dy <= totalHeight + 1; dy++) {
            cursor.set(cx, gy + dy, cz);
            if (!MirageBlossomTaigaCushionFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState strataSlabBot = MirageBlossomTaigaCushionFeature.mirageStrataSlab(SlabType.BOTTOM);
        BlockState mirageGlass = MirageBlossomTaigaCushionFeature.mirageGlass();

        // 1. Anchor central cairn foundation solidly into the ridge
        MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, gy, cz, stone, mossyCobble, 5);

        // 2. Dry-stone stacked column (Stone & Mossy Cobblestone) up to totalHeight - 1
        for (int h = 1; h <= totalHeight - 1; h++) {
            BlockState courseRock;
            if (h == 1) {
                courseRock = random.nextFloat() < 0.65F ? mossyCobble : stone;
            } else {
                courseRock = random.nextFloat() < 0.68F ? stone : mossyCobble;
            }
            MirageBlossomTaigaCushionFeature.safeSetBlock(
                    level, centerChunk, cursor, cx, gy + h, cz, courseRock);
        }

        // 3. Single upright entropica:mirage_glass sun-sighting prism block crowning the cairn apex!
        MirageBlossomTaigaCushionFeature.safeSetBlock(
                level, centerChunk, cursor, cx, gy + totalHeight, cz, mirageGlass);

        // 4. Dry-laid flanking buttress stones & Mirage Strata Slab stepped collar around the base
        int cardinalButtresses = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            int bx = cx + dir.getStepX();
            int bz = cz + dir.getStepZ();
            int bgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                    level, centerChunk, cursor, bx, gy, bz, 1, 2);
            if (bgy == Integer.MIN_VALUE || Math.abs(bgy - gy) > 1) {
                continue;
            }

            BlockState footing = random.nextBoolean() ? stone : mossyCobble;
            MirageBlossomTaigaCushionFeature.fillNaturalFoundationDown(
                    level, centerChunk, cursor, bx, bgy, bz, stone, footing, 4);

            if (cardinalButtresses == 0 && totalHeight == 4) {
                // One dry-stacked shoulder stone stepped with a Mirage Strata Slab
                BlockState lowStone = random.nextBoolean() ? mossyCobble : stone;
                if (MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, bx, gy + 1, bz, lowStone)) {
                    MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                            level, centerChunk, cursor, bx, gy + 2, bz, strataSlabBot);
                }
            } else if (random.nextFloat() < 0.80F) {
                // Natural Mirage Strata Slab collar step around the cairn foot
                MirageBlossomTaigaCushionFeature.safeSetAirOrCover(
                        level, centerChunk, cursor, bx, bgy + 1, bz, strataSlabBot);
            }
            cardinalButtresses++;
        }

        // Optional high-crag snow dusting on adjacent bare rock at Y >= 162 (never covering the sun prism)
        if (gy + 1 >= MirageBlossomTaigaCushionFeature.HIGH_CRAG_SNOW_MIN_Y) {
            for (int dx = -1; dx <= 1; dx += 2) {
                for (int dz = -1; dz <= 1; dz += 2) {
                    if (random.nextBoolean()) {
                        int sx = cx + dx;
                        int sz = cz + dz;
                        int sgy = MirageBlossomTaigaCushionFeature.findGroundYNear(
                                level, centerChunk, cursor, sx, gy, sz, 1, 2);
                        if (sgy != Integer.MIN_VALUE) {
                            MirageBlossomTaigaCushionFeature.tryDustHighCragSnow(
                                    level, centerChunk, cursor, sx, sgy + 1, sz);
                        }
                    }
                }
            }
        }

        return true;
    }
}
