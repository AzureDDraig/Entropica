package ddraig.net.entropica.worldgen.feature.biome27;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #27 Natural Feature #9: Luminous Pagoda Trail Cairn ({@code luminous_crags_pagoda_trail_cairn}).
 * Stacked rough {@code Calcite}, {@code Tuff}, and {@code Aureate Calcite} mountain pass waymarker
 * cairns topped with a standing {@code Luminous Crag Lantern} — strictly 0 bricks!
 */
public class LuminousPagodaTrailCairnFeature extends Feature<NoneFeatureConfiguration> {

    public LuminousPagodaTrailCairnFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos centerChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int cx = origin.getX();
        int cz = origin.getZ();
        int gy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, origin.getY(), cz, 6, 8);
        if (gy == Integer.MIN_VALUE || gy < 92) {
            return false;
        }

        // Ensure clear headroom above the cairn
        for (int dy = 1; dy <= 5; dy++) {
            cursor.set(cx, gy + dy, cz);
            if (!Biome27FeatureHelper.isReplaceableAirOrCover(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState tuff = Blocks.TUFF.defaultBlockState();
        BlockState aureate = Biome27FeatureHelper.aureateCalcite();
        BlockState lantern = Biome27FeatureHelper.luminousCragLantern(false);

        // Grounded rough Tuff & Calcite base stones (cardinal cross, 0 bricks!)
        Biome27FeatureHelper.fillNaturalFoundationDown(level, centerChunk, cursor, cx, gy, cz, tuff, calcite, 4);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextFloat() < 0.78F) {
                int bx = cx + dir.getStepX();
                int bz = cz + dir.getStepZ();
                int bgy = Biome27FeatureHelper.findGroundYNear(level, centerChunk, cursor, bx, gy, bz, 2, 3);
                if (bgy != Integer.MIN_VALUE && Math.abs(bgy - gy) <= 1) {
                    BlockState baseStone = random.nextBoolean() ? tuff : calcite;
                    Biome27FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, bx, bgy, bz, tuff, baseStone, 3);
                    if (bgy == gy - 1 || random.nextFloat() < 0.55F) {
                        Biome27FeatureHelper.safeSetAirOrCover(
                                level, centerChunk, cursor, bx, gy + 1, bz, random.nextBoolean() ? tuff : calcite);
                    }
                }
            }
        }

        // Stacked rough cairn shaft (2..3 blocks high)
        int stackHeight = 2 + random.nextInt(2);
        for (int h = 1; h <= stackHeight; h++) {
            BlockState stone = (h == stackHeight)
                    ? (random.nextBoolean() ? aureate : calcite)
                    : (h == 1 ? tuff : calcite);
            Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, gy + h, cz, stone);

            if (h == 1 && random.nextFloat() < 0.50F) {
                Direction lichenDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                Biome27FeatureHelper.tryAttachLichen(
                        level, centerChunk, cursor,
                        cx + lichenDir.getStepX(), gy + h, cz + lichenDir.getStepZ(),
                        lichenDir.getOpposite(), true);
            }
        }

        // Standing Luminous Crag Lantern crowning the rough stone cairn + kickstart sanctuary pulse!
        int lanternY = gy + stackHeight + 1;
        Biome27FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, lanternY, cz, lantern);
        BlockPos lanternPos = new BlockPos(cx, lanternY, cz);
        if (level.getBlockState(lanternPos).is(lantern.getBlock())) {
            level.scheduleTick(lanternPos, lantern.getBlock(), 40);
        }

        return true;
    }
}
