package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.block.trees.EchoFruitingLeavesHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Pine #2 (Option A — 1x1 Sapling &amp; Worldgen Feature):
 * Narrow Sentinel Spire-Pine ({@code 16-22} blocks tall) — tall candle-like cypress/black-spruce
 * spire with tight vertical needle tiers hugging a dark charcoal {@code barrow_pine_log} trunk.
 */
public class SentinelSpireBarrowPineFeature extends Feature<NoneFeatureConfiguration> {

    public SentinelSpireBarrowPineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var logOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "barrow_pine_log"));
        var leavesOpt = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", "barrow_pine_leaves"));
        if (logOpt.isEmpty() || leavesOpt.isEmpty()) {
            return false;
        }

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        ChunkPos center = new ChunkPos(origin);
        boolean isSaplingGrowth = level instanceof ServerLevel;

        int tx = origin.getX();
        int tz = origin.getZ();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int groundY = isSaplingGrowth
                ? origin.getY() - 1
                : PonderosaSpireAmberPineFeature.findSoilGroundY(level, center, cursor, tx, origin.getY(), tz);
        if (groundY == Integer.MIN_VALUE
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, 1, true)) {
            return false;
        }

        int height = 16 + random.nextInt(7);
        if (groundY + height + 4 >= level.getMaxY() - 1) {
            return false;
        }

        for (int dy = 1; dy <= height; dy++) {
            cursor.set(tx, groundY + dy, tz);
            if (!PonderosaSpireAmberPineFeature.isReplaceableForTree(level.getBlockState(cursor))) {
                return false;
            }
        }

        Block logBlock = logOpt.get();
        BlockState logY = logBlock.defaultBlockState().hasProperty(RotatedPillarBlock.AXIS)
                ? logBlock.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)
                : logBlock.defaultBlockState();
        BlockState leaves = leavesOpt.get().defaultBlockState();

        for (int dy = 0; dy <= height - 1; dy++) {
            if (PonderosaSpireAmberPineFeature.canWrite(level, center, tx, groundY + dy, tz)) {
                cursor.set(tx, groundY + dy, tz);
                level.setBlock(cursor, logY, 2);
            }
        }

        int crownStart = 3;
        for (int dy = crownStart; dy <= height; dy++) {
            double prog = (dy - crownStart) / (double) Math.max(1, height - crownStart);
            double envelope;
            if (prog < 0.22D) {
                envelope = 1.65D + prog * 2.2D;
            } else {
                envelope = 2.15D * (1.0D - Math.pow((prog - 0.22D) / 0.78D, 0.92D)) + 0.55D;
            }
            if ((dy % 4) == 0 && prog > 0.30D) {
                envelope *= 0.82D;
            }
            int bound = (int) Math.ceil(envelope);

            for (int dx = -bound; dx <= bound; dx++) {
                for (int dz = -bound; dz <= bound; dz++) {
                    if (dx == 0 && dz == 0 && dy <= height - 1) {
                        continue;
                    }
                    if (Math.hypot(dx, dz) <= envelope) {
                        placeLeaf(level, center, cursor, tx + dx, groundY + dy, tz + dz, leaves);
                    }
                }
            }
        }

        for (int sy = height; sy <= height + 3; sy++) {
            placeLeaf(level, center, cursor, tx, groundY + sy, tz, leaves);
        }

        EchoFruitingLeavesHelper.tryPlaceRareWorldgenEchoFruit(level, new BlockPos(tx, groundY + height / 2, tz), random, 40);
        return true;
    }

    static void placeLeaf(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                          int x, int y, int z, BlockState leaves) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            BlockState existing = level.getBlockState(cursor);
            if (PonderosaSpireAmberPineFeature.isReplaceableForTree(existing)) {
                level.setBlock(cursor, leaves, 2);
            }
        }
    }
}
