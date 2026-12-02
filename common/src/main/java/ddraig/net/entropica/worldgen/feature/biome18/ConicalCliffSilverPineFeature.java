package ddraig.net.entropica.worldgen.feature.biome18;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #18 Feature #8: {@code Narrow Conical Cliff-Ledge Silver Pine} ({@code 6-11} blocks tall).
 *
 * <p>Roots directly into solid ice, snow, stone, or calcite cliff ledges (strictly zero dirt/grass!),
 * builds a narrow tiered alpine conifer of {@code silver_pine_log} and persistent {@code silver_pine_leaves}
 * ({@code PERSISTENT = true}), and tucks leeward {@code Aura-Drift Sedge} and {@code Zephyr-Glass Grass}
 * around its base.</p>
 */
public class ConicalCliffSilverPineFeature extends Feature<NoneFeatureConfiguration> {

    public ConicalCliffSilverPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 96 || rawOrigin.getY() >= level.getMaxY() - 16) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int tx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 3, centerChunk.getMaxBlockX() - 3);
        int tz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 3, centerChunk.getMaxBlockZ() - 3);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome18FeatureHelper.findHighestSolidCliffY(
                level, cursor, tx, rawOrigin.getY() + 3, rawOrigin.getY() - 4, tz);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        int trunkHeight = 6 + random.nextInt(6); // 6..11 blocks tall!
        // Verify vertical clearance above ledge
        for (int dy = 1; dy <= trunkHeight + 2; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!Biome18FeatureHelper.isAirOrSoftSnow(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState log = Biome18FeatureHelper.silverPineLog(Direction.Axis.Y);
        BlockState leaves = Biome18FeatureHelper.persistentSilverPineLeaves();
        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState zephyrIce = Biome18FeatureHelper.zephyrIce();

        // 1. Ice/Calcite ledge root collar (ZERO grass/dirt!)
        Biome18FeatureHelper.safeSetBlock(level, rawOrigin, centerChunk, cursor, tx, groundY, tz, calcite, Block.UPDATE_CLIENTS);
        for (int[] adj : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            cursor.set(tx + adj[0], groundY, tz + adj[1]);
            if (Biome18FeatureHelper.isAirOrSoftSnow(level.getBlockState(cursor))) {
                cursor.set(tx + adj[0], groundY - 1, tz + adj[1]);
                if (Biome18FeatureHelper.isSolidCliffTerrain(level.getBlockState(cursor))) {
                    BlockState collar = (adj[0] > 0) ? snow : zephyrIce;
                    Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, tx + adj[0], groundY, tz + adj[1], collar, Block.UPDATE_CLIENTS);
                }
            }
        }

        // 2. Vertical Silver Pine trunk
        for (int dy = 1; dy <= trunkHeight; dy++) {
            Biome18FeatureHelper.safeSetBlock(
                    level, rawOrigin, centerChunk, cursor, tx, groundY + dy, tz, log, Block.UPDATE_CLIENTS);
        }

        // 3. Narrow tiered alpine conical Silver Pine whorls (PERSISTENT = true)
        for (int dy = 2; dy <= trunkHeight; dy++) {
            double frac = (dy - 2) / (double) Math.max(1, trunkHeight - 2);
            double baseRad = 2.15D * (1.0D - frac * 0.72D);
            // Alternating wider & narrower spruce tiers just like the approved Round 3 render!
            double tierRad = ((dy & 1) == 0) ? baseRad : Math.max(0.65D, baseRad - 0.45D);
            int bound = (int) Math.ceil(tierRad);

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    if (Math.hypot(dx, dz) <= tierRad) {
                        Biome18FeatureHelper.safeSetIfAir(
                                level, rawOrigin, centerChunk, cursor,
                                tx + dx, groundY + dy, tz + dz, leaves, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }

        // Conical leader spire tip above trunk
        Biome18FeatureHelper.safeSetIfAir(
                level, rawOrigin, centerChunk, cursor, tx, groundY + trunkHeight + 1, tz, leaves, Block.UPDATE_CLIENTS);
        if (trunkHeight >= 8) {
            Biome18FeatureHelper.safeSetIfAir(
                    level, rawOrigin, centerChunk, cursor, tx, groundY + trunkHeight + 2, tz, leaves, Block.UPDATE_CLIENTS);
        }

        // 4. Sheltered leeward Aura-Drift Sedge & Zephyr-Glass Grass
        Biome18FeatureHelper.tryPlaceFlora(
                level, rawOrigin, centerChunk, cursor,
                tx + 1, groundY + 1, tz, Biome18FeatureHelper.AURA_DRIFT_SEDGE_ID);
        Biome18FeatureHelper.tryPlaceFlora(
                level, rawOrigin, centerChunk, cursor,
                tx - 1, groundY + 1, tz, Biome18FeatureHelper.ZEPHYR_GLASS_GRASS_ID);

        return true;
    }
}
