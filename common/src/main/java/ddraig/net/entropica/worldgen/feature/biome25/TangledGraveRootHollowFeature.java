package ddraig.net.entropica.worldgen.feature.biome25;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * Biome #25 Feature 11: {@code frost_tomb_barrow_tangled_grave_root_hollow}
 * Gnarled {@code Silver-Pine} &amp; {@code Spruce} root arch spanning a frost-heaved hollow
 * of {@code Necrotic Soil}, {@code Crypt-Grave Roots}, and {@code Grave-Moss}.
 */
public class TangledGraveRootHollowFeature extends Feature<NoneFeatureConfiguration> {

    public TangledGraveRootHollowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 60 || rawOrigin.getY() >= level.getMaxY() - 8) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 2, 3);
        if (gy == Integer.MIN_VALUE || Biome25FeatureHelper.isNearCatacombsStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        Direction archDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockState necrotic = Biome25FeatureHelper.necroticSoil();
        BlockState rootWood = Biome25FeatureHelper.silverPineWood(archDir.getAxis());
        BlockState uprightWood = Biome25FeatureHelper.spruceWood(Direction.Axis.Y);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Biome25FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, cx + dx, gy, cz + dz, Blocks.COARSE_DIRT.defaultBlockState(), necrotic, 3);
            }
        }

        int ax1 = cx - archDir.getStepX() * 2;
        int az1 = cz - archDir.getStepZ() * 2;
        int ax2 = cx + archDir.getStepX() * 2;
        int az2 = cz + archDir.getStepZ() * 2;
        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, ax1, gy + 1, az1, uprightWood);
        Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, ax2, gy + 1, az2, uprightWood);
        for (int t = -1; t <= 1; t++) {
            Biome25FeatureHelper.safeSetBlock(
                    level, centerChunk, cursor, cx + archDir.getStepX() * t, gy + 2, cz + archDir.getStepZ() * t, rootWood);
        }

        Biome25FeatureHelper.tryPlaceBarrowFlora(
                level, centerChunk, cursor, cx, gy + 1, cz, Biome25FeatureHelper.cryptGraveRoot());
        Biome25FeatureHelper.tryPlaceBarrowFlora(
                level, centerChunk, cursor, cx + archDir.getClockWise().getStepX(), gy + 1,
                cz + archDir.getClockWise().getStepZ(), Biome25FeatureHelper.graveMoss());
        return true;
    }
}
