package ddraig.net.entropica.worldgen.feature.biome26;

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
 * Biome #26 Feature 12: {@code void_cracked_alpine_zephyr_flora_mosaic}
 * Natural high-altitude Void-fissure botanical mosaic scattering {@code zephyr_glass_grass},
 * {@code void_stalker_orchid}, {@code null_field_bramble}, {@code null_fringe_tussock}, and
 * {@code shielding_bramble} across {@code void_sand_turf}, {@code void_stone}, and {@code Deepslate}.
 */
public class ZephyrGlassFissureMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public ZephyrGlassFissureMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 52 || rawOrigin.getY() >= level.getMaxY() - 6) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (centerGy == Integer.MIN_VALUE
                || Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, centerGy, cz, 7)) {
            return false;
        }

        BlockState turf = Biome26FeatureHelper.voidSandTurf();
        BlockState voidStone = Biome26FeatureHelper.voidStone();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState zephyrGrass = Biome26FeatureHelper.zephyrGlassGrass();
        BlockState stalkerOrchid = Biome26FeatureHelper.voidStalkerOrchid();
        BlockState nullBramble = Biome26FeatureHelper.nullFieldBramble();
        BlockState nullTussock = Biome26FeatureHelper.nullFringeTussock();
        BlockState shieldBramble = Biome26FeatureHelper.shieldingBramble();

        int placedFlora = 0;
        int radius = 4 + random.nextInt(2); // 4..5

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > radius + 0.3D) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                int gy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, x, centerGy, z, 3, 4);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }

                // Enrich pockets of alpine turf & void stone
                if (dist <= 2.6D && random.nextFloat() < 0.65F) {
                    BlockState soil = random.nextInt(3) == 0 ? voidStone : turf;
                    Biome26FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, x, gy, z, cobbledDeep, soil, 2);
                }

                float density = (dx == 0 && dz == 0) ? 1.0F : (float) (0.16D * (1.0D - dist / (radius + 1.0D)));
                if (random.nextFloat() < density) {
                    int pick = random.nextInt(20);
                    BlockState flora;
                    if (pick < 7) {
                        flora = zephyrGrass;
                    } else if (pick < 11) {
                        flora = nullTussock;
                    } else if (pick < 15) {
                        flora = nullBramble;
                    } else if (pick < 18) {
                        flora = stalkerOrchid;
                    } else {
                        flora = shieldBramble;
                    }
                    if (Biome26FeatureHelper.tryPlaceRiftFloraDirect(level, centerChunk, cursor, x, gy + 1, z, flora, true)) {
                        placedFlora++;
                    }
                }
            }
        }

        return placedFlora >= 1;
    }
}
