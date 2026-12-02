package ddraig.net.entropica.worldgen.feature.biome18;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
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
 * Biome #18 Feature #11: {@code Summit Zephyr Thermal Updraft Vent}.
 *
 * <p>Sculpts a {@code Calcite}, {@code Mirage Ice}, {@code Zephyr Ice}, and {@code Blue Ice} summit
 * vent ring housing an active {@code entropica:zephyr_updraft_grate} glider launch chimney, rimmed
 * by {@code Aura-Drift Sedge} and {@code Zephyr-Glass Grass}.</p>
 */
public class ZephyrThermalVentFeature extends Feature<NoneFeatureConfiguration> {

    public ZephyrThermalVentFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 110 || rawOrigin.getY() >= level.getMaxY() - 18) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome18FeatureHelper.findHighestSolidCliffY(
                level, cursor, cx, rawOrigin.getY() + 4, rawOrigin.getY() - 5, cz);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        // Require clear open sky shaft (14 blocks) above the central Zephyr Updraft Grate
        for (int dy = 1; dy <= 14; dy++) {
            cursor.set(cx, groundY + dy, cz);
            if (!Biome18FeatureHelper.isAirOrSoftSnow(level.getBlockState(cursor))) {
                return false;
            }
        }

        // Verify perimeter support so the vent ring never floats over a cliff edge
        for (int[] off : new int[][]{{-2, 0}, {2, 0}, {0, -2}, {0, 2}}) {
            int fy = Biome18FeatureHelper.findHighestSolidCliffY(
                    level, cursor, cx + off[0], groundY + 3, groundY - 4, cz + off[1]);
            if (fy == Integer.MIN_VALUE) {
                return false;
            }
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();
        BlockState zephyrIce = Biome18FeatureHelper.zephyrIce();
        BlockState updraftGrate = Biome18FeatureHelper.zephyrUpdraftGrate();

        int placed = 0;

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double r = Math.hypot(dx, dz);
                if (r > 4.1D) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;

                // Anchor downward 3 blocks into solid summit terrain
                for (int dy = -3; dy <= 0; dy++) {
                    BlockState baseState = (dy == 0 && r > 3.1D)
                            ? (((dx + dz) & 1) == 0 ? snow : zephyrIce)
                            : blueIce;
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, groundY + dy, wz, baseState, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }

                if (dx == 0 && dz == 0) {
                    // Central Zephyr Updraft Grate + clear vertical wind shaft
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, groundY + 1, wz, updraftGrate, Block.UPDATE_CLIENTS)) {
                        level.scheduleTick(new BlockPos(wx, groundY + 1, wz), updraftGrate.getBlock(), 2);
                        placed++;
                    }
                    for (int dy = 2; dy <= 6; dy++) {
                        Biome18FeatureHelper.safeSetBlock(
                                level, rawOrigin, centerChunk, cursor, wx, groundY + dy, wz, air, Block.UPDATE_CLIENTS);
                    }
                } else if (r >= 1.2D && r <= 3.1D) {
                    BlockState ringState = (((dx + dz) & 1) == 0) ? calcite : mirageIce;
                    Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, groundY + 1, wz, ringState, Block.UPDATE_CLIENTS);
                    if (r >= 1.3D && r <= 2.15D) {
                        Biome18FeatureHelper.safeSetBlock(
                                level, rawOrigin, centerChunk, cursor, wx, groundY + 2, wz, zephyrIce, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }

        // Summit thermal rim flora
        Biome18FeatureHelper.tryPlaceFlora(
                level, rawOrigin, centerChunk, cursor,
                cx + 3, groundY + 1, cz - 2, Biome18FeatureHelper.AURA_DRIFT_SEDGE_ID);
        Biome18FeatureHelper.tryPlaceFlora(
                level, rawOrigin, centerChunk, cursor,
                cx - 3, groundY + 1, cz + 2, Biome18FeatureHelper.ZEPHYR_GLASS_GRASS_ID);
        if (random.nextBoolean()) {
            Biome18FeatureHelper.tryPlaceFlora(
                    level, rawOrigin, centerChunk, cursor,
                    cx - 2, groundY + 1, cz - 3, Biome18FeatureHelper.AURA_DRIFT_SEDGE_ID);
        }

        return placed >= 20;
    }
}
