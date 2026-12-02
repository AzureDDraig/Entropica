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
 * Biome #18 Feature #10: {@code Natural Mirage-Ice Sky Arch} ({@code 14-22} block span).
 *
 * <p>Bridges between two verified solid mountain terrain abutments with a sweeping {@code Mirage Ice},
 * {@code Zephyr Ice}, and {@code Blue Ice} arch draped with hanging {@code Glacial Heart-Root} curtains.</p>
 */
public class MirageIceSkyArchFeature extends Feature<NoneFeatureConfiguration> {

    public MirageIceSkyArchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 104 || rawOrigin.getY() >= level.getMaxY() - 18) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int span = 14 + random.nextInt(9);      // 14..22 block span (halfSpan = 7..11, safely within ±14 window!)
        int archHeight = 7 + random.nextInt(4); // 7..10 blocks rise above abutments
        double halfSpan = span * 0.5D;
        double baseAngle = random.nextDouble() * Math.PI;

        double chosenUx = 0.0D;
        double chosenUz = 0.0D;
        int ay = Integer.MIN_VALUE;
        int by = Integer.MIN_VALUE;

        for (int attempt = 0; attempt < 4; attempt++) {
            double theta = baseAngle + attempt * (Math.PI * 0.25D);
            double ux = Math.cos(theta);
            double uz = Math.sin(theta);

            int ax = cx - (int) Math.round(ux * halfSpan);
            int az = cz - (int) Math.round(uz * halfSpan);
            int bx = cx + (int) Math.round(ux * halfSpan);
            int bz = cz + (int) Math.round(uz * halfSpan);
            if (Math.abs(ax - rawOrigin.getX()) > 13 || Math.abs(az - rawOrigin.getZ()) > 13
                    || Math.abs(bx - rawOrigin.getX()) > 13 || Math.abs(bz - rawOrigin.getZ()) > 13) {
                continue;
            }

            int candAy = Biome18FeatureHelper.findHighestSolidCliffY(
                    level, cursor, ax, rawOrigin.getY() + 8, rawOrigin.getY() - 8, az);
            int candBy = Biome18FeatureHelper.findHighestSolidCliffY(
                    level, cursor, bx, rawOrigin.getY() + 8, rawOrigin.getY() - 8, bz);
            if (candAy != Integer.MIN_VALUE && candBy != Integer.MIN_VALUE && Math.abs(candAy - candBy) <= 7) {
                int midGround = Biome18FeatureHelper.findHighestSolidCliffY(
                        level, cursor, cx, Math.max(candAy, candBy) + archHeight, Math.min(candAy, candBy) - 16, cz);
                int crownY = (candAy + candBy) / 2 + archHeight;
                if (midGround == Integer.MIN_VALUE || midGround <= crownY - 4) {
                    chosenUx = ux;
                    chosenUz = uz;
                    ay = candAy;
                    by = candBy;
                    break;
                }
            }
        }

        if (ay == Integer.MIN_VALUE || by == Integer.MIN_VALUE) {
            return false;
        }

        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState mirageIce = Biome18FeatureHelper.mirageIce();
        BlockState zephyrIce = Biome18FeatureHelper.zephyrIce();

        double nx = -chosenUz;
        double nz = chosenUx;
        int steps = span * 3;
        int placed = 0;

        for (int s = 0; s <= steps; s++) {
            double frac = s / (double) steps;
            double t = frac * 2.0D - 1.0D; // -1..+1
            double absT = Math.abs(t);
            double u = t * halfSpan;

            double baseY = Mth.lerp(frac, ay, by);
            int centerArchY = (int) Math.round(baseY + archHeight * (1.0D - t * t));

            for (int w = -1; w <= 1; w++) {
                if (Math.abs(w) == 1 && absT < 0.25D) {
                    continue;
                }
                int wx = (int) Math.round(cx + chosenUx * u + nx * w);
                int wz = (int) Math.round(cz + chosenUz * u + nz * w);

                for (int dy = -1; dy <= 1; dy++) {
                    if (dy == 1 && w != 0) {
                        continue;
                    }
                    BlockState state;
                    if (dy == 1 && absT < 0.45D) {
                        state = snow;
                    } else if (absT < 0.45D) {
                        state = mirageIce;
                    } else if (absT < 0.78D) {
                        state = (((s + dy) & 1) == 0) ? zephyrIce : mirageIce;
                    } else {
                        state = blueIce;
                    }
                    if (Biome18FeatureHelper.safeSetBlock(
                            level, rawOrigin, centerChunk, cursor, wx, centerArchY + dy, wz, state, Block.UPDATE_CLIENTS)) {
                        placed++;
                    }
                }

                // Weld both abutment ends 6 blocks downward into solid mountain rock/ice
                if (absT >= 0.80D) {
                    for (int rootDy = 2; rootDy <= 7; rootDy++) {
                        int ry = centerArchY - rootDy;
                        cursor.set(wx, ry, wz);
                        if (!Biome18FeatureHelper.isSolidCliffTerrain(level.getBlockState(cursor))) {
                            BlockState abutmentState = (rootDy >= 5) ? calcite : blueIce;
                            Biome18FeatureHelper.safeSetBlock(
                                    level, rawOrigin, centerChunk, cursor, wx, ry, wz, abutmentState, Block.UPDATE_CLIENTS);
                        } else {
                            break;
                        }
                    }
                }
            }
        }

        // Hanging Glacial Heart-Root curtains beneath the central arch keystone
        int crownY = (ay + by) / 2 + archHeight;
        Biome18FeatureHelper.placeHeartRootCurtain(
                level, rawOrigin, centerChunk, cursor, cx, crownY - 2, cz, 3 + random.nextInt(4));

        return placed >= 24;
    }
}
