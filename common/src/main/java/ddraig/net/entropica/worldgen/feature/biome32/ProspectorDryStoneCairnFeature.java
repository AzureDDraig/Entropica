package ddraig.net.entropica.worldgen.feature.biome32;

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
 * Biome #32 Natural Feature #11: Prospector Dry-Stone Cairn
 * ({@code dust_scoured_alpine_prospector_cairn}).
 *
 * <p>Unmortared dry-stone waymarker ({@code 4-5} blocks tall on a {@code 3x3} rough
 * {@link Blocks#COBBLESTONE} / {@link Blocks#ANDESITE} base) tapering strictly in full
 * {@code 1x1x1} cubes ({@link Blocks#COBBLESTONE}, {@link Blocks#TUFF}, {@link Blocks#ANDESITE})
 * to a single glowing {@code entropica:aegis_quartz_block} capstone
 * (strictly {@code 0} bricks, {@code 0} fences, {@code 0} lanterns, {@code 0} torches,
 * {@code 0} slabs, {@code 0} stairs!).</p>
 */
public class ProspectorDryStoneCairnFeature extends Feature<NoneFeatureConfiguration> {

    public ProspectorDryStoneCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx - 4, cz - 4)
                || !DustScrubAegisFloraMosaicFeature.isWithinWriteWindow(centerChunk, cx + 4, cz + 4)) {
            return false;
        }

        int gy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, cx, origin.getY(), cz, 4, 6);
        if (gy == Integer.MIN_VALUE || gy <= level.getMinY() + 6 || gy + 8 >= level.getMaxY() - 1) {
            return false;
        }

        // Verify level alpine ridge footing across the 3x3 cairn base
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int ngy = DustScrubAegisFloraMosaicFeature.findGroundYNear(
                        level, centerChunk, cursor, cx + dx, gy, cz + dz, 2, 2);
                if (ngy == Integer.MIN_VALUE || Math.abs(ngy - gy) > 1) {
                    return false;
                }
            }
        }

        int cairnHeight = 4 + random.nextInt(2); // 4..5 blocks tall above gy (capped by aegis_quartz_block!)
        for (int dy = 1; dy <= cairnHeight + 1; dy++) {
            cursor.set(cx, gy + dy, cz);
            if (!DustScrubAegisFloraMosaicFeature.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState deepStone = Blocks.STONE.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState aegisQuartzCapstone = DustScrubAegisFloraMosaicFeature.aegisQuartzBlock();
        BlockState loess = DustScrubAegisFloraMosaicFeature.windScouredLoess();
        BlockState quartzRubble = DustScrubAegisFloraMosaicFeature.quartzRubble();

        // 1. Grounded 3x3 rough Cobblestone / Andesite base (seated at gy + visible 3x3 plinth at gy + 1)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int bx = cx + dx;
                int bz = cz + dz;
                BlockState foundationRock = random.nextBoolean() ? cobble : andesite;
                DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, gy, bz, deepStone, foundationRock, 5);
                DustScrubAegisFloraMosaicFeature.clearSnowLayerAt(level, centerChunk, cursor, bx, gy + 1, bz);

                boolean isCorner = (Math.abs(dx) == 1 && Math.abs(dz) == 1);
                // Keep all 4 cardinal shoulders + most corners at gy + 1 for a rugged unmortared 3x3 dry-stone base
                if (!isCorner || random.nextFloat() < 0.72F) {
                    BlockState plinthBlock = random.nextFloat() < 0.55F ? cobble : andesite;
                    DustScrubAegisFloraMosaicFeature.safeSetBlock(
                            level, centerChunk, cursor, bx, gy + 1, bz, plinthBlock);
                }
            }
        }

        // 2. Tapered cardinal shoulder course at gy + 2 (Cobblestone, Tuff, Andesite)
        DustScrubAegisFloraMosaicFeature.safeSetBlock(
                level, centerChunk, cursor, cx, gy + 2, cz, pickDryStone(random, cobble, tuff, andesite));
        for (Direction card : Direction.Plane.HORIZONTAL) {
            if (cairnHeight == 5 || random.nextFloat() < 0.80F) {
                DustScrubAegisFloraMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor,
                        cx + card.getStepX(), gy + 2, cz + card.getStepZ(),
                        pickDryStone(random, cobble, tuff, andesite));
            }
        }

        // 3. Central 1x1x1 dry-stone column tapering up to gy + cairnHeight - 1
        for (int dy = 3; dy <= cairnHeight - 1; dy++) {
            DustScrubAegisFloraMosaicFeature.safeSetBlock(
                    level, centerChunk, cursor, cx, gy + dy, cz,
                    pickDryStone(random, cobble, tuff, andesite));
            // On 5-tall cairns, tuck one asymmetric dry-stone buttress block at gy + 3
            if (cairnHeight == 5 && dy == 3) {
                Direction braceDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                DustScrubAegisFloraMosaicFeature.safeSetBlock(
                        level, centerChunk, cursor,
                        cx + braceDir.getStepX(), gy + 3, cz + braceDir.getStepZ(),
                        tuff);
            }
        }

        // 4. Single glowing entropica:aegis_quartz_block capstone crowning the apex at gy + cairnHeight
        DustScrubAegisFloraMosaicFeature.safeSetBlock(
                level, centerChunk, cursor, cx, gy + cairnHeight, cz, aegisQuartzCapstone);

        // 5. Subtle wind-scoured loess & quartz_rubble trail collar around the 3x3 base
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int mx = cx + dir.getStepX() * 2;
            int mz = cz + dir.getStepZ() * 2;
            int mgy = DustScrubAegisFloraMosaicFeature.findGroundYNear(level, centerChunk, cursor, mx, gy, mz, 1, 2);
            if (mgy != Integer.MIN_VALUE && Math.abs(mgy - gy) <= 1 && random.nextFloat() < 0.65F) {
                BlockState collar = random.nextFloat() < 0.40F ? quartzRubble : loess;
                DustScrubAegisFloraMosaicFeature.fillNaturalFoundationDown(
                        level, centerChunk, cursor, mx, mgy, mz, deepStone, collar, 4);
                if (random.nextFloat() < 0.30F) {
                    DustScrubAegisFloraMosaicFeature.tryPlaceSaxifrage(level, centerChunk, cursor, mx, mgy + 1, mz);
                }
            }
        }

        return true;
    }

    private static BlockState pickDryStone(
            RandomSource random, BlockState cobble, BlockState tuff, BlockState andesite
    ) {
        float r = random.nextFloat();
        if (r < 0.40F) {
            return cobble;
        }
        if (r < 0.72F) {
            return tuff;
        }
        return andesite;
    }
}
