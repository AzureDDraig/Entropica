package ddraig.net.entropica.worldgen.feature.biome26;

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
 * Biome #26 Feature 10: {@code void_cracked_alpine_gargoyle_overhang}
 * Jutting cantilevered cliff brow built of {@code Deepslate}, {@code aegis_plated_stone}, and
 * {@code Obsidian}, draped beneath with hanging {@code void_weaver_vine} strands and {@code void_crystal_cluster}s.
 */
public class GargoyleCragOverhangFeature extends Feature<NoneFeatureConfiguration> {

    public GargoyleCragOverhangFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 56 || rawOrigin.getY() >= level.getMaxY() - 14) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 6);
        if (gy == Integer.MIN_VALUE
                || Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, gy, cz, 9)) {
            return false;
        }

        // Prefer jutting outward toward the steepest downward drop
        Direction jutDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int bestDrop = Integer.MIN_VALUE;
        for (Direction cand : Direction.Plane.HORIZONTAL) {
            int probeGy = Biome26FeatureHelper.findGroundYNear(
                    level, centerChunk, cursor, cx + cand.getStepX() * 4, gy, cz + cand.getStepZ() * 4, 2, 10);
            int drop = (probeGy == Integer.MIN_VALUE) ? 10 : (gy - probeGy);
            if (drop > bestDrop) {
                bestDrop = drop;
                jutDir = cand;
            }
        }
        Direction sideDir = jutDir.getClockWise();

        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState aegisStone = Biome26FeatureHelper.aegisPlatedStone();
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();

        int buttressH = 4 + random.nextInt(3); // 4..6 blocks above base
        int jutLen = 5 + random.nextInt(2); // 5..6 blocks cantilevered prow

        // 1. Heavy rear buttress anchored into crag
        for (int back = -1; back <= 1; back++) {
            for (int w = -2; w <= 2; w++) {
                if (Math.abs(back) + Math.abs(w) > 3) {
                    continue;
                }
                int bx = cx + jutDir.getStepX() * back + sideDir.getStepX() * w;
                int bz = cz + jutDir.getStepZ() * back + sideDir.getStepZ() * w;
                int bGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, bx, gy, bz, 3, 5);
                int anchorY = (bGy != Integer.MIN_VALUE) ? bGy : gy;
                Biome26FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, anchorY, bz, cobbledDeep, deepslate, 5);
                for (int dy = 1; dy <= buttressH; dy++) {
                    BlockState mat = ((dy + w) & 1) == 0 ? aegisStone : deepslate;
                    Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, gy + dy, bz, mat);
                }
            }
        }

        // 2. Cantilevered Gargoyle Crag Prow jutting outward along jutDir
        for (int f = 1; f <= jutLen; f++) {
            int halfWidth = (f <= 2) ? 2 : ((f <= jutLen - 1) ? 1 : 0);
            int prowRise = f / 3;
            int deckY = gy + buttressH + prowRise;
            int underThickness = Math.max(0, 2 - (f / 2));

            for (int w = -halfWidth; w <= halfWidth; w++) {
                int px = cx + jutDir.getStepX() * f + sideDir.getStepX() * w;
                int pz = cz + jutDir.getStepZ() * f + sideDir.getStepZ() * w;

                for (int t = 0; t <= underThickness; t++) {
                    int wy = deckY - t;
                    BlockState mat = (f == jutLen || (t == 0 && w == 0)) ? obsidian
                            : (((f + w + t) % 3 == 0) ? aegisStone : deepslate);
                    Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, px, wy, pz, mat);
                }

                // Hanging void_weaver_vine strands & downward void_crystal_cluster prisms under the brow
                int soffitBelowY = deckY - underThickness - 1;
                if (f >= 2 && random.nextFloat() < 0.55F) {
                    if (random.nextBoolean()) {
                        Biome26FeatureHelper.placeHangingVineStrand(
                                level, centerChunk, cursor, px, soffitBelowY, pz, 2 + random.nextInt(4), null);
                    } else {
                        Biome26FeatureHelper.tryPlaceCrystalCluster(
                                level, centerChunk, cursor, px, soffitBelowY, pz, Direction.DOWN, false);
                    }
                }
            }
        }

        return true;
    }
}
