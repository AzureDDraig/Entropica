package ddraig.net.entropica.worldgen.feature.biome34;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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
 * Biome #34 Feature #4: Streamside Astral-Veil Willow ({@code astral_valleys_veil_willow_creek}).
 * Weeping Astral-Veil Willow leaning beside a Starlit Taiga-Loam rill with glowing willow vines.
 */
public class StreamsideAstralVeilWillowFeature extends Feature<NoneFeatureConfiguration> {

    public StreamsideAstralVeilWillowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), 5, 6);
        if (gy == Integer.MIN_VALUE || gy + 12 >= level.getMaxY() - 2) {
            return false;
        }

        BlockState logY = AstralValleysFeatureHelper.astralVeilWillowLog(Direction.Axis.Y);
        BlockState leaves = AstralValleysFeatureHelper.astralVeilWillowLeaves();
        BlockState loam = AstralValleysFeatureHelper.starlitTaigaLoam();
        BlockState grass = AstralValleysFeatureHelper.starSparkleGrass();
        Block willowVine = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_veil_willow_vines")).orElse(null);

        // Trunk with gentle lean and clear walking height underneath
        AstralValleysFeatureHelper.fillFoundationDown(level, center, cursor, origin.getX(), gy, origin.getZ(), loam, logY, 4);
        int leanX = random.nextBoolean() ? 1 : -1;
        for (int y = 1; y <= 7; y++) {
            int lx = origin.getX() + (y >= 5 ? leanX : 0);
            AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, lx, gy + y, origin.getZ(), logY);
        }

        int cx = origin.getX() + leanX;
        int cy = gy + 7;
        int cz = origin.getZ();

        for (int dy = -1; dy <= 2; dy++) {
            int r = (dy == 2) ? 2 : 3;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz <= r * r + 1) {
                        AstralValleysFeatureHelper.safeSetLeaf(level, center, cursor, cx + dx, cy + dy, cz + dz, leaves);
                    }
                }
            }
        }

        // Weeping willow vines & Star-Dew Beard-Moss around rim (leaving >= 4 blocks clear ground headroom)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq >= 5 && distSq <= 10 && random.nextFloat() < 0.55F) {
                    int vx = cx + dx;
                    int vz = cz + dz;
                    if (willowVine != null && random.nextBoolean()) {
                        int vLen = 1 + random.nextInt(2);
                        BlockState vineState = willowVine.defaultBlockState();
                        for (int vy = 0; vy < vLen; vy++) {
                            int y = cy - 2 - vy;
                            if (AstralValleysFeatureHelper.isWithinWriteWindow(center, vx, vz) && y > level.getMinY() + 2) {
                                cursor.set(vx, y, vz);
                                if (level.getBlockState(cursor).isAir() && vineState.canSurvive(level, cursor)) {
                                    level.setBlock(cursor, vineState, 2);
                                } else {
                                    break;
                                }
                            }
                        }
                    } else {
                        AstralValleysFeatureHelper.tryHangBeardMossStrand(level, center, cursor, random, vx, cy - 2, vz, 1 + random.nextInt(2));
                    }
                }
            }
        }

        // Loam & Stardust Bell bank
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz <= 9) {
                    int sy = AstralValleysFeatureHelper.findGroundYNear(level, center, cursor, origin.getX() + dx, gy, origin.getZ() + dz, 2, 3);
                    if (sy != Integer.MIN_VALUE && (dx != 0 || dz != 0)) {
                        AstralValleysFeatureHelper.safeSetBlock(level, center, cursor, origin.getX() + dx, sy, origin.getZ() + dz,
                                random.nextInt(3) == 0 ? loam : grass);
                        if (random.nextInt(4) == 0) {
                            AstralValleysFeatureHelper.tryPlaceTallFlora(level, center, cursor, origin.getX() + dx, sy + 1, origin.getZ() + dz, "stardust_bell");
                        }
                    }
                }
            }
        }
        return true;
    }
}
