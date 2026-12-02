package ddraig.net.entropica.worldgen.feature.biome23;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #23 Feature 5: {@code boreal_heath_mossy_moor_cairn}
 * Ancient moorland waymarker built exclusively from natural {@code Tuff}, {@code Cobblestone},
 * {@code Mossy Cobblestone}, {@code Tuff Wall}, {@code Cobblestone Wall}, and {@code Grave Moss}
 * (strictly zero cut-masonry variants).
 */
public class MossyTuffMoorCairnFeature extends Feature<NoneFeatureConfiguration> {

    public MossyTuffMoorCairnFeature(Codec<NoneFeatureConfiguration> codec) {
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

        int groundY = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, groundY, cz, 9)) {
            return false;
        }

        for (int dy = 1; dy <= 6; dy++) {
            cursor.set(cx, groundY + dy, cz);
            if (!Biome23FeatureHelper.isAirOrReplaceableHeathCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState mossySlab = Biome23FeatureHelper.mossyCobblestoneSlab(SlabType.BOTTOM);
        BlockState tuffWall = Biome23FeatureHelper.tuffWall();
        BlockState cobbleWall = Biome23FeatureHelper.cobblestoneWall();
        BlockState graveMoss = Biome23FeatureHelper.graveMoss();
        BlockState heather = Biome23FeatureHelper.borealHeather();

        // 1. Grounded 3x3 irregular Tuff & Mossy Cobblestone plinth
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) == 2 && random.nextBoolean()) {
                    continue;
                }
                int bx = cx + dx;
                int bz = cz + dz;
                int by = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, bx, groundY, bz, 2, 2);
                if (by == Integer.MIN_VALUE || Math.abs(by - groundY) > 2) {
                    continue;
                }
                Biome23FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, bx, groundY, bz, tuff, cobble, 6);
                BlockState baseStone = ((dx + dz) % 2 == 0) ? mossyCobble : tuff;
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, groundY + 1, bz, baseStone);
                if (Math.abs(dx) + Math.abs(dz) == 1 && random.nextFloat() < 0.45F) {
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, groundY + 2, bz,
                            random.nextBoolean() ? tuff : mossySlab);
                }
            }
        }

        // 2. Central tapered moor cairn stack (dy = 1..5)
        Biome23FeatureHelper.fillNaturalFoundationDown(
                level, centerChunk, cursor, cx, groundY, cz, tuff, mossyCobble, 6);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 1, cz, mossyCobble);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 2, cz, cobble);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 3, cz, mossyCobble);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 4, cz, tuffWall);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 5, cz, cobbleWall);

        // 3. Draping Grave Moss & Boreal Heather around cairn stones
        for (Direction card : Direction.Plane.HORIZONTAL) {
            int mx = cx + card.getStepX();
            int mz = cz + card.getStepZ();
            cursor.set(mx, groundY + 1, mz);
            if (Biome23FeatureHelper.isSolidHeathGround(level.getBlockState(cursor))) {
                Biome23FeatureHelper.tryPlaceHeathFlora(level, centerChunk, cursor, mx, groundY + 2, mz, graveMoss);
            }
        }

        for (int i = 0; i < 3; i++) {
            int fx = cx + random.nextInt(5) - 2;
            int fz = cz + random.nextInt(5) - 2;
            int fy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, fx, groundY, fz, 2, 2);
            if (fy != Integer.MIN_VALUE) {
                Biome23FeatureHelper.tryPlaceHeathFlora(
                        level, centerChunk, cursor, fx, fy + 1, fz, (i == 0) ? graveMoss : heather);
            }
        }

        return true;
    }
}
