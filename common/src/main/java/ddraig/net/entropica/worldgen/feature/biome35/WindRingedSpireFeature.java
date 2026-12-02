package ddraig.net.entropica.worldgen.feature.biome35;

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
 * Biome #35 Feature #3: Wind-Ringed Calcite &amp; Aegis Spire ({@code aura_alpine_wind_ringed_spire}).
 * Tapered full-cube alpine crag needle of Calcite, Diorite, Andesite, and Aegis-Plated Stone ribs,
 * encircled mid-shaft by a natural halo of Zephyr Ice and Cloud-Bank mist puffs.
 */
public class WindRingedSpireFeature extends Feature<NoneFeatureConfiguration> {

    public WindRingedSpireFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int baseGy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseGy == Integer.MIN_VALUE || baseGy + 16 >= level.getMaxY() - 2) {
            return false;
        }

        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState aegisStone = AuraAlpineFeatureHelper.aegisPlatedStone();
        BlockState aegisQuartz = AuraAlpineFeatureHelper.aegisQuartzBlock();
        BlockState zephyrIce = AuraAlpineFeatureHelper.zephyrIce();
        BlockState cloudBank = AuraAlpineFeatureHelper.cloudBankBlock();

        int spireH = 10 + random.nextInt(4); // 10..13 blocks tall
        int placed = 0;

        // 1. Anchored tapered rock spire
        for (int dy = 0; dy <= spireH; dy++) {
            double frac = dy / (double) spireH;
            double maxR = (1.0D - frac) * 2.5D + 0.55D;
            int rBound = (int) Math.ceil(maxR);
            for (int dx = -rBound; dx <= rBound; dx++) {
                for (int dz = -rBound; dz <= rBound; dz++) {
                    double dist = Math.hypot(dx, dz);
                    if (dist > maxR) continue;
                    int x = ox + dx;
                    int z = oz + dz;
                    BlockState rock;
                    if (dy >= spireH - 1) {
                        rock = (dy == spireH) ? aegisQuartz : zephyrIce;
                    } else if (((dx + dz + dy) & 3) == 0) {
                        rock = aegisStone;
                    } else if ((dy % 3) == 0) {
                        rock = calcite;
                    } else {
                        rock = ((dx + dz) & 1) == 0 ? diorite : (dy < 3 ? stone : andesite);
                    }
                    if (dy == 0) {
                        AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, x, baseGy, z, stone, rock, 5);
                    } else {
                        AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, baseGy + dy, z, rock);
                    }
                    placed++;
                }
            }
        }

        // Crown crystal tip
        AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, ox, baseGy + spireH + 1, oz,
                AuraAlpineFeatureHelper.aegisQuartzCluster(Direction.UP));

        // 2. Orbiting mid-height Wind-Ring halo of Zephyr Ice and Cloud-Bank blocks
        int ringY = baseGy + Math.max(5, spireH / 2 + 1);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.65D && r <= 3.75D) {
                    int wx = ox + dx;
                    int wz = oz + dz;
                    int wy = ringY + (((dx + dz) & 1) == 0 ? 0 : 1);
                    if (AuraAlpineFeatureHelper.isWithinWriteWindow(center, wx, wz)) {
                        cursor.set(wx, wy, wz);
                        if (level.getBlockState(cursor).isAir()) {
                            BlockState ringBlock = (((dx * 3 + dz) & 3) == 0) ? zephyrIce : cloudBank;
                            AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, wx, wy, wz, ringBlock);
                            placed++;
                        }
                    }
                }
            }
        }

        return placed >= 20;
    }
}
