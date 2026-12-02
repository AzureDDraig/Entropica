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
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #23 Feature 7: {@code boreal_heath_bog_root_hollow}
 * Grounded gnarled {@code Spruce Wood} and {@code Spruce Log} root-cage arching
 * over a damp {@code Mud} and seeping mire hollow colonized by {@code Soot-Veil Blight-Cap}.
 */
public class TangledBogRootHollowFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] LEG_OFFSETS = {
            {-2, -1}, {2, -1}, {-1, 2}, {1, 2}
    };

    public TangledBogRootHollowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 9) {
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

        for (int[] leg : LEG_OFFSETS) {
            int gy = Biome23FeatureHelper.findGroundYNear(
                    level, centerChunk, cursor, cx + leg[0], groundY, cz + leg[1], 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - groundY) > 1) {
                return false;
            }
        }

        BlockState mud = Blocks.MUD.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState root = Biome23FeatureHelper.spruceWood(Direction.Axis.Y);
        BlockState crownLog = Biome23FeatureHelper.spruceLog(Direction.Axis.Y);
        BlockState sootCap = Biome23FeatureHelper.sootVeilBlightCap();
        BlockState slimePatch = Biome23FeatureHelper.necroticSlimePatch();
        BlockState mossCarpet = Biome23FeatureHelper.barrowMossCarpet();

        // 1. Mud & Rotten Peat basin floor with single contained center mire puddle
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                    continue;
                }
                int wx = cx + dx;
                int wz = cz + dz;
                Biome23FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, groundY - 1, wz, rottenPeat, mud, 5);
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY - 1, wz, rottenPeat);
                if (dx == 0 && dz == 0) {
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY, wz, water);
                } else {
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY, wz,
                            ((dx + dz) % 2 == 0) ? mud : rottenPeat);
                }
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + 1, wz, air);
            }
        }

        // 2. Grounded 4-pillar Spruce Wood root legs + overarching root crown
        for (int[] leg : LEG_OFFSETS) {
            int lx = cx + leg[0];
            int lz = cz + leg[1];
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, groundY + 1, lz, root);
            Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, lx, groundY + 2, lz, root);
        }

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx + dx, groundY + 2, cz + dz, root);
            }
        }
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 3, cz - 1, root);
        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, groundY + 3, cz, crownLog);
        Biome23FeatureHelper.tryPlaceHeathFlora(level, centerChunk, cursor, cx, groundY + 4, cz, mossCarpet);

        // 3. Sheltered Soot-Veil Blight-Cap & Necrotic Slime Patch beneath the root arch
        Biome23FeatureHelper.tryPlaceHeathFlora(level, centerChunk, cursor, cx, groundY + 1, cz + 1, sootCap);
        Biome23FeatureHelper.tryPlaceHeathFlora(level, centerChunk, cursor, cx - 1, groundY + 1, cz,
                random.nextBoolean() ? sootCap : slimePatch);

        return true;
    }
}
