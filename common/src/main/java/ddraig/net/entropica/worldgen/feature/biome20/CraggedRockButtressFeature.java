package ddraig.net.entropica.worldgen.feature.biome20;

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
 * Biome #20 Feature #4: {@code Fractured Crag Buttress & Scree Chute} ({@code 10-16} blocks tall).
 *
 * <p>Generates a grounded, shattered {@code Andesite}, {@code Tuff}, {@code Stone}, {@code Calcite},
 * and {@code Basalt Column} mountain-toe cliff buttress split by a steep gravel couloir equipped
 * with a {@code Silver Pine Fence} piton cross-arm and climbable {@code Tough Fiber Rope}.</p>
 */
public class CraggedRockButtressFeature extends Feature<NoneFeatureConfiguration> {

    public CraggedRockButtressFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();
        ChunkPos centerChunk = new ChunkPos(rawOrigin);

        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int centerY = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 6, 8);
        if (centerY == Integer.MIN_VALUE) {
            return false;
        }

        // Orient buttress toward downhill direction (or random cardinal if gentle)
        Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int fx = front.getStepX();
        int fz = front.getStepZ();
        int rx = -fz;
        int rz = fx;

        int peakH = 10 + random.nextInt(6);
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState basaltCol = Biome20FeatureHelper.basaltColumn(Direction.Axis.Y);
        BlockState coarseGravel = Biome20FeatureHelper.coarseGravel();
        BlockState screeSlab = Biome20FeatureHelper.looseScreeSlab(SlabType.BOTTOM);
        BlockState fence = Biome20FeatureHelper.silverPineFence();
        BlockState rope = Biome20FeatureHelper.toughFiberRope();
        BlockState bramble = Biome20FeatureHelper.shieldingBramble();

        for (int u = -4; u <= 3; u++) {       // back (-4) to front (+3)
            for (int v = -4; v <= 4; v++) {   // lateral width
                int wx = cx + u * fx + v * rx;
                int wz = cz + u * fz + v * rz;
                int localGround = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, centerY, wz, 8, 10);
                if (localGround == Integer.MIN_VALUE) {
                    continue;
                }

                boolean isChute = (v == 0 || v == -1) && u >= -1;
                if (isChute) {
                    int chuteRise = Math.max(1, 5 - (u + 1) * 2);
                    Biome20FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, localGround, wz, tuff, stone, 6);
                    for (int dy = 0; dy <= chuteRise; dy++) {
                        BlockState st = (dy == chuteRise) ? coarseGravel : tuff;
                        Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, centerY + dy, wz, st);
                    }
                    Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, wx, centerY + chuteRise + 1, wz, screeSlab);
                } else {
                    double distBack = Math.hypot((u + 2.4D) / 3.9D, v / 4.0D);
                    if (distBack > 1.15D) {
                        continue;
                    }
                    int colH = Math.max(2, (int) Math.round(peakH * (1.18D - distBack)));
                    int startY = Math.min(localGround, centerY - 2);
                    Biome20FeatureHelper.fillFoundationDown(level, centerChunk, cursor, wx, startY - 1, wz, stone, tuff, 8);
                    for (int y = startY; y <= centerY + colH; y++) {
                        int dy = y - centerY;
                        BlockState chosen;
                        if (Math.floorMod(u + v, 4) == 0 && dy >= 3) {
                            chosen = basaltCol;
                        } else if (Math.floorMod(dy + v, 5) == 0) {
                            chosen = calcite;
                        } else if (((u + dy) & 1) == 0) {
                            chosen = andesite;
                        } else {
                            chosen = ((v + dy) % 3 == 0) ? stone : tuff;
                        }
                        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, y, wz, chosen);
                    }
                }
            }
        }

        // Piton pillar at (u=-1, v=-1), fence cross-arms at (u=0..1, v=-1), and top-down climbable Tough Fiber Rope!
        int pitonH = Math.min(peakH - 2, 8);
        int px0 = cx - fx - rx;
        int pz0 = cz - fz - rz;
        for (int dy = 0; dy <= pitonH; dy++) {
            Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, px0, centerY + dy, pz0, tuff);
        }
        int arm1X = cx - rx;
        int arm1Z = cz - rz;
        int arm2X = cx + fx - rx;
        int arm2Z = cz + fz - rz;
        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, arm1X, centerY + pitonH, arm1Z, fence);
        Biome20FeatureHelper.safeSetBlock(level, centerChunk, cursor, arm2X, centerY + pitonH, arm2Z, fence);

        for (int ry = centerY + pitonH - 1; ry >= centerY + 2; ry--) {
            cursor.set(arm2X, ry, arm2Z);
            if (Biome20FeatureHelper.canWrite(level, centerChunk, arm2X, ry, arm2Z)
                    && Biome20FeatureHelper.isAirOrReplaceableScreeCover(level.getBlockState(cursor))) {
                Biome20FeatureHelper.safeSetNoShapeUpdate(level, centerChunk, cursor, arm2X, ry, arm2Z, rope);
            } else {
                break;
            }
        }

        int bx = cx + 2 * fx + 2 * rx;
        int bz = cz + 2 * fz + 2 * rz;
        int bGround = Biome20FeatureHelper.findGroundYNear(level, centerChunk, cursor, bx, centerY, bz, 4, 4);
        if (bGround != Integer.MIN_VALUE) {
            Biome20FeatureHelper.tryPlaceScreeFlora(level, centerChunk, cursor, bx, bGround + 1, bz, bramble);
        }

        return true;
    }
}
