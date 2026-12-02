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
 * Biome #25 Feature 1: {@code frost_tomb_barrow_silver_pine_spire}
 * Towering frosted {@code Silver-Pine} &amp; {@code Spruce} conifers with buttressed root collars,
 * tiered boreal needle whorls, and {@code Barrow Fungal Shelf-Caps} along shaded lower trunks.
 */
public class ToweringFrostSilverPineFeature extends Feature<NoneFeatureConfiguration> {

    public ToweringFrostSilverPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 60 || rawOrigin.getY() >= level.getMaxY() - 22) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 4, centerChunk.getMaxBlockX() - 4);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 4, centerChunk.getMaxBlockZ() - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int gy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (gy == Integer.MIN_VALUE || Biome25FeatureHelper.isNearCatacombsStructure(level, centerChunk, cursor, cx, gy, cz, 8)) {
            return false;
        }

        boolean silverVariant = random.nextFloat() < 0.72F;
        BlockState logY = silverVariant
                ? Biome25FeatureHelper.silverPineLog(Direction.Axis.Y)
                : Biome25FeatureHelper.spruceLog(Direction.Axis.Y);
        BlockState leaves = silverVariant
                ? Biome25FeatureHelper.silverPineLeaves()
                : Biome25FeatureHelper.spruceLeaves();
        BlockState podzol = Blocks.PODZOL.defaultBlockState();
        BlockState needleCarpet = Biome25FeatureHelper.silverNeedleCarpet();

        int height = 11 + random.nextInt(7); // 11..17 blocks tall
        Biome25FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, cx, gy, cz,
                Blocks.COARSE_DIRT.defaultBlockState(), podzol, 3);

        // Buttressed root spurs
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.65F) {
                int rx = cx + dir.getStepX();
                int rz = cz + dir.getStepZ();
                int rGy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, rx, gy, rz, 2, 2);
                if (rGy != Integer.MIN_VALUE && Math.abs(rGy - gy) <= 1) {
                    BlockState rootWood = silverVariant
                            ? Biome25FeatureHelper.silverPineWood(dir.getAxis())
                            : Biome25FeatureHelper.spruceWood(dir.getAxis());
                    Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, rx, rGy + 1, rz, rootWood);
                }
            }
        }

        for (int dy = 1; dy <= height; dy++) {
            Biome25FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + dy, cz, logY);
            if (dy >= 2 && dy <= 5 && random.nextFloat() < 0.35F) {
                Biome25FeatureHelper.tryAttachBarrowShelf(
                        level, centerChunk, cursor, cx, gy + dy, cz, Direction.Plane.HORIZONTAL.getRandomDirection(random));
            }
        }

        // Conical boreal needle whorls starting at ~35% height
        int crownStart = Math.max(4, height / 3);
        for (int dy = crownStart; dy <= height + 1; dy++) {
            float progress = (dy - crownStart) / (float) Math.max(1, (height + 1 - crownStart));
            int radius = (dy == height + 1) ? 0 : (((dy - crownStart) % 2 == 0)
                    ? Math.max(1, Math.round(3.0F * (1.0F - progress * 0.72F)))
                    : Math.max(1, Math.round(1.9F * (1.0F - progress * 0.65F))));
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx == 0 && dz == 0 && dy <= height) {
                        continue;
                    }
                    double dist = Math.hypot(dx, dz);
                    if (dist <= radius + 0.35D) {
                        Biome25FeatureHelper.safeSetAirOrLeaves(level, centerChunk, cursor, cx + dx, gy + dy, cz + dz, leaves);
                        if (dist >= radius - 0.3D && random.nextFloat() < 0.22F) {
                            Biome25FeatureHelper.safeSetAirOrLeaves(
                                    level, centerChunk, cursor, cx + dx, gy + dy + 1, cz + dz, Blocks.SNOW.defaultBlockState());
                        }
                    }
                }
            }
        }
        Biome25FeatureHelper.safeSetAirOrLeaves(level, centerChunk, cursor, cx, gy + height + 2, cz, leaves);

        // Needle litter ring at base
        for (int i = 0; i < 5; i++) {
            int nx = cx + random.nextInt(5) - 2;
            int nz = cz + random.nextInt(5) - 2;
            int nGy = Biome25FeatureHelper.findGroundYNear(level, centerChunk, cursor, nx, gy, nz, 1, 2);
            if (nGy != Integer.MIN_VALUE) {
                Biome25FeatureHelper.tryPlaceBarrowFlora(level, centerChunk, cursor, nx, nGy + 1, nz, needleCarpet);
            }
        }
        return true;
    }
}
