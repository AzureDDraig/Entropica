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
 * Biome #35 Feature #7: Stepped Aegis &amp; Bismuth Outcrop ({@code aura_alpine_aegis_bismuth_outcrop}).
 * Hopper-crystal-stepped full-cube outcrop of Aegis-Plated Stone, Calcite, Diorite, Aegis Quartz,
 * Aegis Crystal, and iridescent Bismuth Ore veins crowned with crystal clusters.
 */
public class AegisBismuthOutcropFeature extends Feature<NoneFeatureConfiguration> {

    public AegisBismuthOutcropFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        int baseGy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseGy == Integer.MIN_VALUE || baseGy + 8 >= level.getMaxY() - 2) {
            return false;
        }

        BlockState aegisStone = AuraAlpineFeatureHelper.aegisPlatedStone();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState aegisQuartz = AuraAlpineFeatureHelper.aegisQuartzBlock();
        BlockState aegisCrystal = AuraAlpineFeatureHelper.aegisCrystalBlock();
        BlockState bismuthOre = AuraAlpineFeatureHelper.bismuthOre();
        BlockState bismuthBlock = AuraAlpineFeatureHelper.bismuthBlock();

        int placed = 0;
        // Stepped hopper-crystal terrace geometry (outer rim higher on corners, crystalline heart in center)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int cheb = Math.max(Math.abs(dx), Math.abs(dz));
                if (cheb == 3 && Math.abs(dx) == 3 && Math.abs(dz) == 3) {
                    continue;
                }
                int x = ox + dx;
                int z = oz + dz;
                int gy = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 4) {
                    continue;
                }

                int stepTop = switch (cheb) {
                    case 0 -> 3 + random.nextInt(2);
                    case 1 -> 2 + (((dx + dz) & 1) == 0 ? 1 : 0);
                    case 2 -> 1 + (Math.abs(dx) == Math.abs(dz) ? 1 : 0);
                    default -> 1;
                };

                AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, x, gy, z, diorite, aegisStone, 4);
                for (int dy = 1; dy <= stepTop; dy++) {
                    BlockState st;
                    if (cheb == 0 && dy == 1 && random.nextInt(4) == 0) {
                        st = bismuthBlock;
                    } else if (dy == stepTop && cheb <= 1) {
                        st = (cheb == 0) ? aegisQuartz : (random.nextBoolean() ? bismuthOre : aegisCrystal);
                    } else if (((dx * 3 + dz + dy) & 3) == 0) {
                        st = bismuthOre;
                    } else if (((dx + dz + dy) & 1) == 0) {
                        st = aegisStone;
                    } else {
                        st = calcite;
                    }
                    AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, baseGy + dy, z, st);
                    placed++;
                }

                if (cheb <= 1 && random.nextFloat() < 0.55F) {
                    BlockState cluster = random.nextBoolean()
                            ? AuraAlpineFeatureHelper.aegisQuartzCluster(Direction.UP)
                            : AuraAlpineFeatureHelper.aegisCrystalCluster(Direction.UP);
                    cursor.set(x, baseGy + stepTop + 1, z);
                    if (level.getBlockState(cursor).isAir()) {
                        AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, baseGy + stepTop + 1, z, cluster);
                    }
                }
            }
        }

        AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, ox + 3, baseGy + 2, oz, "aegis_spire_orchid");
        AuraAlpineFeatureHelper.tryPlaceFlora(level, center, cursor, ox - 3, baseGy + 2, oz, "alpine_edelweiss");
        return placed >= 10;
    }
}
