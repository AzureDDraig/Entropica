package ddraig.net.entropica.worldgen.feature.biome35;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #35 Feature #6: Alpine Updraft Wind Vent ({@code aura_alpine_updraft_wind_vent}).
 * Natural Calcite, Diorite, Aegis-Plated Stone, and Zephyr Ice wind-chimney ring housing an active
 * full-cube {@code entropica:zephyr_updraft_grate} thermal shaft, rimmed with Aura-Drift Sedge and Wind-Bells.
 */
public class UpdraftWindVentFeature extends Feature<NoneFeatureConfiguration> {

    public UpdraftWindVentFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, cx - 5, cz - 5)
                || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, cx + 5, cz + 5)) {
            return false;
        }

        int groundY = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, cx, origin.getY(), cz, 4, 6);
        if (groundY == Integer.MIN_VALUE || groundY + 16 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dy = 1; dy <= 12; dy++) {
            cursor.set(cx, groundY + dy, cz);
            if (!AuraAlpineFeatureHelper.isPassThrough(level.getBlockState(cursor))) {
                return false;
            }
        }

        for (int[] off : new int[][]{{-2, 0}, {2, 0}, {0, -2}, {0, 2}}) {
            int fy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, cx + off[0], groundY, cz + off[1], 3, 4);
            if (fy == Integer.MIN_VALUE || Math.abs(fy - groundY) > 3) {
                return false;
            }
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState aegisStone = AuraAlpineFeatureHelper.aegisPlatedStone();
        BlockState zephyrIce = AuraAlpineFeatureHelper.zephyrIce();
        BlockState updraftGrate = AuraAlpineFeatureHelper.zephyrUpdraftGrate();

        int placed = 0;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r > 3.35D) continue;
                int wx = cx + dx;
                int wz = cz + dz;

                BlockState baseCap = (r <= 2.2D) ? aegisStone : (((dx + dz) & 1) == 0 ? calcite : diorite);
                AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, wx, groundY, wz, diorite, baseCap, 4);
                placed++;

                if (dx == 0 && dz == 0) {
                    AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, wx, groundY + 1, wz, updraftGrate);
                    if (level.getBlockTicks() != null) {
                        level.scheduleTick(new BlockPos(wx, groundY + 1, wz), updraftGrate.getBlock(), 2);
                    }
                    for (int dy = 2; dy <= 6; dy++) {
                        AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, wx, groundY + dy, wz, air);
                    }
                    placed++;
                } else if (r >= 1.0D && r <= 2.4D) {
                    BlockState collar = (((dx + dz) & 1) == 0) ? calcite : zephyrIce;
                    AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, wx, groundY + 1, wz, collar);
                    if (r <= 1.6D && random.nextBoolean()) {
                        AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, wx, groundY + 2, wz, zephyrIce);
                    }
                    placed++;
                }
            }
        }

        AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, cx + 3, groundY + 1, cz, "aura_drift_sedge");
        AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, cx - 3, groundY + 1, cz, "zephyr_glass_grass");
        AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, cx, groundY + 1, cz + 3, "aura_wind_bell");
        if (random.nextBoolean()) {
            AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, cx, groundY + 1, cz - 3, "alpine_edelweiss");
        }
        return placed >= 12;
    }
}
