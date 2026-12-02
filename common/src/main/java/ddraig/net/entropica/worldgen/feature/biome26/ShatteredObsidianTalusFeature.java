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
 * Biome #26 Feature 8: {@code void_cracked_alpine_obsidian_talus}
 * Shattered alpine talus apron and rockslide debris composed of {@code coarse_gravel},
 * {@code Cobbled Deepslate}, {@code void_stone}, and {@code fissured_void_rock}.
 */
public class ShatteredObsidianTalusFeature extends Feature<NoneFeatureConfiguration> {

    public ShatteredObsidianTalusFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 54 || rawOrigin.getY() >= level.getMaxY() - 8) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (centerGy == Integer.MIN_VALUE
                || Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, centerGy, cz, 8)) {
            return false;
        }

        BlockState coarseGravel = Biome26FeatureHelper.coarseGravel();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState voidStone = Biome26FeatureHelper.voidStone();
        BlockState fissured = Biome26FeatureHelper.fissuredVoidRock();

        int radius = 4 + random.nextInt(2); // 4..5
        int placed = 0;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double dist = Math.hypot(dx, dz) + (random.nextDouble() - 0.5D) * 0.9D;
                if (dist > radius) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                int gy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, x, centerGy, z, 4, 5);
                if (gy == Integer.MIN_VALUE) {
                    continue;
                }

                int roll = random.nextInt(10);
                // Anchor coarse_gravel over solid stone so FallingBlock never collapses into caves
                BlockState cap = (roll < 3) ? coarseGravel
                        : ((roll < 6) ? cobbledDeep : ((roll < 8) ? voidStone : fissured));
                Biome26FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, x, gy, z, cobbledDeep, cap, 3);
                placed++;

                // Tumbled angular scree clasts near center of talus fan
                if (dist <= 2.4D && random.nextFloat() < 0.35F) {
                    BlockState clast = random.nextBoolean() ? voidStone : cobbledDeep;
                    Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, gy + 1, z, clast);
                    if (dist <= 1.2D && random.nextBoolean()) {
                        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, gy + 2, z, fissured);
                    }
                }
            }
        }

        return placed >= 8;
    }
}
