package ddraig.net.entropica.worldgen.feature.biome19;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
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
 * Biome #19 Feature #6: {@code Ice-Worn Glacial Erratic & Mineral Boulder} ({@code 5-8} blocks wide).
 *
 * <p>Embeds a smooth glacier-rounded boulder of {@code Tuff}, {@code Andesite}, {@code Mossy Cobblestone},
 * and rare {@code entropica:entropic_ore} {@code 2} blocks deep into hillside soil (zero floating blocks!),
 * capping its crown with {@code Blue Frozen Moss} and thin snow.</p>
 */
public class SilverTaigaGlacialErraticFeature extends Feature<NoneFeatureConfiguration> {

    public SilverTaigaGlacialErraticFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome19FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        double rx = 2.2D + random.nextDouble() * 1.4D;
        double rz = 2.0D + random.nextDouble() * 1.4D;
        int maxH = 3 + random.nextInt(2); // rises 3..4 blocks above soil, rooted 2 blocks below!

        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState blueMoss = Biome19FeatureHelper.blueFrozenMoss();
        BlockState entropicOre = Biome19FeatureHelper.entropicOre();
        BlockState snow = Biome19FeatureHelper.snowLayers(1 + random.nextInt(2));

        int boundX = (int) Math.ceil(rx) + 1;
        int boundZ = (int) Math.ceil(rz) + 1;

        for (int dx = -boundX; dx <= boundX; dx++) {
            for (int dz = -boundZ; dz <= boundZ; dz++) {
                for (int dy = -2; dy <= maxH; dy++) {
                    double taper = Math.max(0, dy) * 0.27D;
                    double norm = Math.hypot(dx / rx, dz / rz) + taper;
                    if (norm > 1.08D) {
                        continue;
                    }

                    int wx = cx + dx;
                    int wy = groundY + dy;
                    int wz = cz + dz;

                    BlockState chosen;
                    if (dy >= maxH - 1 && ((dx + dz) & 1) == 0) {
                        chosen = blueMoss;
                    } else if (dy <= 1 && random.nextFloat() < 0.08F) {
                        chosen = entropicOre;
                    } else if (Math.floorMod(dx * 3 + dy * 5 + dz, 4) == 0) {
                        chosen = mossyCobble;
                    } else if (((dx + dz) & 1) == 0) {
                        chosen = andesite;
                    } else {
                        chosen = tuff;
                    }

                    Biome19FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, wy, wz, chosen);

                    if (dy >= maxH - 1 && norm <= 0.85D && random.nextFloat() < 0.70F) {
                        cursor.set(wx, wy + 1, wz);
                        if (Biome19FeatureHelper.canWrite(level, centerChunk, wx, wy + 1, wz)
                                && level.getBlockState(cursor).isAir()
                                && snow.canSurvive(level, cursor)) {
                            level.setBlock(cursor, snow, 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}
