package ddraig.net.entropica.worldgen.feature.biome26;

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
 * Biome #26 Feature 11: {@code void_cracked_alpine_waymarker_cairn}
 * Weathered Rift-Warden alpine pass waymarker cairn constructed from {@code aegis_plated_stone},
 * {@code Cobbled Deepslate Wall}, and an {@code eclipse_ridge_lantern} — strictly zero cut masonry!
 */
public class RiftWardenWaymarkerCairnFeature extends Feature<NoneFeatureConfiguration> {

    public RiftWardenWaymarkerCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 10) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (gy == Integer.MIN_VALUE
                || Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        Direction armDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int armX = cx + armDir.getStepX();
        int armZ = cz + armDir.getStepZ();
        cursor.set(armX, gy + 3, armZ);
        if (!Biome26FeatureHelper.isReplaceableAirOrCover(level.getBlockState(cursor))) {
            return false;
        }

        BlockState aegisStone = Biome26FeatureHelper.aegisPlatedStone();
        BlockState voidStone = Biome26FeatureHelper.voidStone();
        BlockState cobbledDeep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState cobbledWall = Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState();
        BlockState hangingLantern = Biome26FeatureHelper.eclipseRidgeLantern(true);

        // Dry-stacked rough stone base cairn
        Biome26FeatureHelper.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, gy, cz, cobbledDeep, aegisStone, 4);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.70F) {
                int sx = cx + d.getStepX();
                int sz = cz + d.getStepZ();
                int sGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, sx, gy, sz, 1, 2);
                if (sGy != Integer.MIN_VALUE) {
                    Biome26FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, sx, sGy, sz, cobbledDeep, voidStone, 3);
                    if (d == armDir.getOpposite()) {
                        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, sx, sGy + 1, sz, aegisStone);
                    }
                }
            }
        }

        // Plinth + Cobbled Deepslate Wall mast + cantilevered arm + hanging Eclipse Ridge Lantern
        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 1, cz, aegisStone);
        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 2, cz, cobbledWall);
        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 3, cz, cobbledWall);
        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + 4, cz, aegisStone);
        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, armX, gy + 4, armZ, cobbledWall);
        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, armX, gy + 3, armZ, hangingLantern);

        return true;
    }
}
