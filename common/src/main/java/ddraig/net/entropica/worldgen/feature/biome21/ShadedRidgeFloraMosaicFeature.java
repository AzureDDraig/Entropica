package ddraig.net.entropica.worldgen.feature.biome21;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #21 Feature #12: {@code Penumbra Bellwort, Eclipse Moss & Blue-Moss Mosaic}.
 *
 * <p>Scatters grounded high-ledge botanical colonies of {@code entropica:penumbra_bellwort},
 * {@code entropica:shadowed_eclipse_moss}, {@code entropica:blue_frozen_moss},
 * {@code entropica:blue_frozen_moss_carpet}, and {@code entropica:aegis_spire_orchid} around
 * miniature {@code Void Quartz} crystal micro-ledges across basalt and deepslate ridges.</p>
 */
public class ShadedRidgeFloraMosaicFeature extends Feature<NoneFeatureConfiguration> {

    public ShadedRidgeFloraMosaicFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int centerY = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        BlockState bellwort = Biome21FeatureHelper.penumbraBellwort();
        BlockState eclipseMoss = Biome21FeatureHelper.shadowedEclipseMoss();
        BlockState blueMoss = Biome21FeatureHelper.blueFrozenMoss();
        BlockState blueCarpet = Biome21FeatureHelper.blueFrozenMossCarpet();
        BlockState orchid = Biome21FeatureHelper.aegisSpireOrchid();
        BlockState voidQuartz = Biome21FeatureHelper.voidQuartzBlock();

        int placed = 0;

        // Center Void Quartz & Blue Frozen Moss micro-outcrop
        Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, centerY, cz, voidQuartz);
        Biome21FeatureHelper.tryPlaceCrystalOnFace(level, centerChunk, cursor,
                cx, centerY, cz, Direction.UP, 2 + random.nextInt(3));
        placed++;

        for (int i = 0; i < 6; i++) {
            int dx = random.nextInt(9) - 4;
            int dz = random.nextInt(9) - 4;
            if (dx == 0 && dz == 0) {
                continue;
            }
            int wx = cx + dx;
            int wz = cz + dz;
            int gy = Biome21FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerY, wz, 3, 4);
            if (gy == Integer.MIN_VALUE) {
                continue;
            }

            int roll = random.nextInt(10);
            if (roll <= 2) {
                Biome21FeatureHelper.tryPlaceRidgeFloraDirect(level, centerChunk, cursor, wx, gy + 1, wz, bellwort);
                placed++;
            } else if (roll <= 5) {
                Biome21FeatureHelper.tryPlaceRidgeFloraDirect(level, centerChunk, cursor, wx, gy + 1, wz, eclipseMoss);
                placed++;
            } else if (roll <= 7) {
                Biome21FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, gy, wz, blueMoss);
                if (random.nextBoolean()) {
                    Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, wx, gy + 1, wz, blueCarpet);
                }
                placed++;
            } else {
                Biome21FeatureHelper.tryPlaceRidgeFlora(level, centerChunk, cursor, wx, gy + 1, wz, orchid);
                placed++;
            }
        }

        return placed >= 1;
    }
}
