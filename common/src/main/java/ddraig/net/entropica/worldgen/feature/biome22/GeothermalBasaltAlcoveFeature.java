package ddraig.net.entropica.worldgen.feature.biome22;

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
 * Biome #22 Feature 8: {@code vaporous_alpine_geothermal_alcove}
 * Grounded undercut {@code Basalt Column}, {@code Tuff}, and {@code Geyser Sinter} warm overhang
 * shelter housing a {@code Steam Vent} &amp; {@code Steaming Spring Stone} hearth draped in {@code Vapor-Weaver Lichen}.
 */
public class GeothermalBasaltAlcoveFeature extends Feature<NoneFeatureConfiguration> {

    public GeothermalBasaltAlcoveFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 68 || rawOrigin.getY() >= level.getMaxY() - 12) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 6, centerChunk.getMaxBlockX() - 6);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 6, centerChunk.getMaxBlockZ() - 6);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = Biome22FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome22FeatureHelper.isNearPavilionStructure(level, centerChunk, cursor, cx, groundY, cz, 8)) {
            return false;
        }

        Direction openDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction backDir = openDir.getOpposite();
        Direction sideDir = openDir.getClockWise();

        int backGround = Biome22FeatureHelper.findGroundYNear(
                level, centerChunk, cursor, cx + backDir.getStepX() * 3, groundY + 2, cz + backDir.getStepZ() * 3, 4, 5);
        int frontGround = Biome22FeatureHelper.findGroundYNear(
                level, centerChunk, cursor, cx + openDir.getStepX() * 2, groundY, cz + openDir.getStepZ() * 2, 4, 5);
        if (backGround == Integer.MIN_VALUE || frontGround == Integer.MIN_VALUE || Math.abs(backGround - frontGround) > 6) {
            return false;
        }

        BlockState basaltCol = Biome22FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState sinter = Biome22FeatureHelper.geyserSinter();
        BlockState springStone = Biome22FeatureHelper.steamingSpringStone();
        BlockState steamVent = Biome22FeatureHelper.steamVent();
        BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();
        BlockState mistBell = Biome22FeatureHelper.alpineMistBell();
        BlockState fern = Biome22FeatureHelper.mistVeilFern();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Warm geothermal hearth floor (u = -2..+2 along openDir, w = -2..+2 across sideDir)
        for (int u = -3; u <= 2; u++) {
            for (int w = -3; w <= 3; w++) {
                if (Math.hypot(u + 0.5D, w) > 3.6D) {
                    continue;
                }
                int wx = cx + openDir.getStepX() * u + sideDir.getStepX() * w;
                int wz = cz + openDir.getStepZ() * u + sideDir.getStepZ() * w;
                Biome22FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, groundY - 1, wz, basaltCol, tuff, 10);

                boolean isBackWall = (u <= -2) || (Math.abs(w) == 3 && u <= 0) || (Math.abs(w) == 2 && u <= -1);
                if (isBackWall) {
                    int wallH = (u <= -3 || Math.abs(w) == 3) ? 5 : 4;
                    for (int dy = 0; dy <= wallH; dy++) {
                        BlockState wallBlk = (Math.sin(wx * 0.65D + wz * 0.65D + dy * 0.3D) >= 0.0D) ? basaltCol : tuff;
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + dy, wz, wallBlk);
                    }
                } else {
                    boolean isCenterVent = (u == 0 && w == 0);
                    BlockState floorBlk = isCenterVent ? steamVent
                            : ((Math.cos(wx * 0.7D - wz * 0.7D) > 0.1D) ? springStone : sinter);
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY, wz, floorBlk);
                    for (int dy = 1; dy <= 3; dy++) {
                        Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + dy, wz, air);
                    }
                }
            }
        }

        // 2. Grounded projecting overhang brow at dy = 4..5 connected directly to the back wall
        for (int u = -2; u <= 1; u++) {
            for (int w = -2; w <= 2; w++) {
                if (Math.abs(w) == 2 && u >= 1) {
                    continue;
                }
                int wx = cx + openDir.getStepX() * u + sideDir.getStepX() * w;
                int wz = cz + openDir.getStepZ() * u + sideDir.getStepZ() * w;
                BlockState browBlk = (u <= -1) ? tuff : sinter;
                Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + 4, wz, browBlk);
                if (u <= 0 && Math.abs(w) <= 1) {
                    Biome22FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, groundY + 5, wz, tuff);
                    Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, wx, groundY + 6, wz, mossCarpet);
                } else {
                    Biome22FeatureHelper.tryPlaceAlpineFlora(level, centerChunk, cursor, wx, groundY + 5, wz, mossCarpet);
                }
                // Cling Vapor-Weaver Lichen to ceiling underside inside the warm alcove
                if (u >= -1 && Math.abs(w) <= 1) {
                    Biome22FeatureHelper.tryClingVaporLichen(level, centerChunk, cursor, wx, groundY + 3, wz, Direction.UP);
                }
            }
        }

        // 3. Floor Vapor-Weaver Lichen, Alpine Mist-Bell & Mist-Veil Fern around the warm shelter mouth
        for (int u = -1; u <= 2; u++) {
            for (int w = -2; w <= 2; w++) {
                if (u == 0 && w == 0) {
                    continue;
                }
                int wx = cx + openDir.getStepX() * u + sideDir.getStepX() * w;
                int wz = cz + openDir.getStepZ() * u + sideDir.getStepZ() * w;
                if (u <= 0 && Math.abs(w) <= 1) {
                    Biome22FeatureHelper.tryClingVaporLichen(level, centerChunk, cursor, wx, groundY + 1, wz, Direction.DOWN);
                } else if (u >= 1 && random.nextFloat() < 0.55F) {
                    Biome22FeatureHelper.tryPlaceAlpineFlora(
                            level, centerChunk, cursor, wx, groundY + 1, wz, random.nextBoolean() ? mistBell : fern);
                }
            }
        }

        return true;
    }
}
