package ddraig.net.entropica.worldgen.feature.biome36;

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
 * Biome #36 Feature #4: Bioluminescent Hadal Trench ({@code cold_abyssal_chasm_bioluminescent_hadal_trench}).
 * Carves a water-filled subterranean floor fissure (5-8 blocks deep, 3-5 blocks wide, 9-13 blocks long)
 * lined with {@code deep_sea_slate}, {@code Blocks.BLUE_ICE} rim shelves, {@code Blocks.WATER},
 * and submerged waterlogged {@code abyssal_lichen} and {@code hadal_bell_anemone}.
 */
public class BioluminescentHadalTrenchFeature extends Feature<NoneFeatureConfiguration> {

    public BioluminescentHadalTrenchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int ox = origin.getX();
        int oz = origin.getZ();
        if (!Biome36FeatureHelper.isWithinWriteWindow(center, ox - 9, oz - 9)
                || !Biome36FeatureHelper.isWithinWriteWindow(center, ox + 9, oz + 9)) {
            return false;
        }

        int floorY = Biome36FeatureHelper.findCaveFloorDryOrWaterYNear(level, center, cursor, ox, origin.getY(), oz, 14, 18);
        if (floorY == Integer.MIN_VALUE || floorY <= level.getMinY() + 10) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int length = 9 + random.nextInt(5);   // 9..13
        int maxWidth = 3 + random.nextInt(3); // 3..5
        int maxDepth = Math.min(5 + random.nextInt(4), floorY - (level.getMinY() + 3)); // 5..8
        if (maxDepth < 5) {
            return false;
        }

        int halfLen = length / 2;
        int endA = Biome36FeatureHelper.findCaveFloorDryOrWaterYNear(level, center, cursor,
                ox + (alongX ? -halfLen + 1 : 0), floorY, oz + (alongX ? 0 : -halfLen + 1), 4, 5);
        int endB = Biome36FeatureHelper.findCaveFloorDryOrWaterYNear(level, center, cursor,
                ox + (alongX ? halfLen - 1 : 0), floorY, oz + (alongX ? 0 : halfLen - 1), 4, 5);
        if (endA == Integer.MIN_VALUE || endB == Integer.MIN_VALUE) {
            return false;
        }
        floorY = Math.min(floorY, Math.min(endA, endB));
        if (floorY - maxDepth <= level.getMinY() + 2) {
            return false;
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState moss = Biome36FeatureHelper.abyssalChasmMoss();

        double halfSpan = Math.max(3.5D, length * 0.5D);
        double baseHalfW = Math.max(1.2D, maxWidth * 0.5D);

        // Pass 1: Build solid deep_sea_slate + blue_ice rim & full containment trough so water never leaks
        for (int s = -halfLen - 1; s <= (length - halfLen); s++) {
            double normS = s / halfSpan;
            double taper = Math.max(0.0D, 1.0D - normS * normS);
            int meander = (int) Math.round(Math.sin(s * 0.45D) * 0.75D);
            int halfW = Math.max(1, (int) Math.round(baseHalfW * Math.sqrt(Math.max(0.15D, taper))));
            int localDepth = Math.max(2, (int) Math.round(maxDepth * (0.45D + 0.55D * taper)));

            for (int w = -halfW - 1; w <= halfW + 1; w++) {
                int wx = alongX ? (ox + s) : (ox + w + meander);
                int wz = alongX ? (oz + w + meander) : (oz + s);
                boolean isOuterShell = Math.abs(s) > halfLen || Math.abs(w) > halfW;

                if (isOuterShell) {
                    BlockState rimTop = (Math.abs(w) == halfW + 1 && ((s + w) & 1) == 0)
                            ? blueIce
                            : (random.nextInt(4) == 0 ? packedIce : (random.nextInt(5) == 0 ? moss : slate));
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY, wz, rimTop);
                    for (int d = 1; d <= localDepth + 1; d++) {
                        Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY - d, wz, slate);
                    }
                } else {
                    // Clear 1 block of headspace above the water surface if soft/low rubble
                    cursor.set(wx, floorY + 1, wz);
                    if (Biome36FeatureHelper.isNaturalCaveGround(level.getBlockState(cursor))) {
                        Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY + 1, wz, Blocks.AIR.defaultBlockState());
                    }

                    // Floor seal at -localDepth - 1
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY - localDepth - 1, wz, slate);

                    // Fill water column from floorY down to floorY - localDepth, with occasional Blue Ice rim shelf at floorY
                    for (int d = 0; d <= localDepth; d++) {
                        if (d == 0 && Math.abs(w) == halfW && halfW >= 2 && random.nextInt(3) == 0) {
                            Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY, wz, blueIce);
                        } else if (d == localDepth && Math.abs(w) == halfW && localDepth >= 4 && random.nextBoolean()) {
                            // Stepped submerged slate wall ledge for anemones
                            Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY - d, wz, slate);
                        } else {
                            Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY - d, wz, water);
                        }
                    }
                }
            }
        }

        // Pass 2: Cling waterlogged abyssal_lichen to submerged trench walls & place hadal_bell_anemone on floor/ledges
        Direction wallNeg = alongX ? Direction.NORTH : Direction.WEST;
        Direction wallPos = alongX ? Direction.SOUTH : Direction.EAST;

        for (int s = -halfLen + 1; s <= halfLen - 1; s++) {
            double normS = s / halfSpan;
            double taper = Math.max(0.0D, 1.0D - normS * normS);
            int meander = (int) Math.round(Math.sin(s * 0.45D) * 0.75D);
            int halfW = Math.max(1, (int) Math.round(baseHalfW * Math.sqrt(Math.max(0.15D, taper))));
            int localDepth = Math.max(2, (int) Math.round(maxDepth * (0.45D + 0.55D * taper)));

            for (int w = -halfW; w <= halfW; w++) {
                int wx = alongX ? (ox + s) : (ox + w + meander);
                int wz = alongX ? (oz + w + meander) : (oz + s);

                // Floor / submerged shelf anemones
                for (int d = 1; d <= localDepth; d++) {
                    cursor.set(wx, floorY - d, wz);
                    if (!level.getBlockState(cursor).is(Blocks.WATER)) {
                        continue;
                    }
                    cursor.set(wx, floorY - d - 1, wz);
                    if (Biome36FeatureHelper.isNaturalCaveGround(level.getBlockState(cursor)) && random.nextInt(4) == 0) {
                        Biome36FeatureHelper.tryPlaceAnemoneDirect(level, center, cursor, wx, floorY - d, wz, true);
                        continue;
                    }
                    // Wall-clinging waterlogged abyssal_lichen
                    if (w == -halfW && d >= 1 && random.nextInt(3) == 0) {
                        Biome36FeatureHelper.tryPlaceLichenDirect(level, center, cursor, wx, floorY - d, wz, wallNeg, true);
                    } else if (w == halfW && d >= 1 && random.nextInt(3) == 0) {
                        Biome36FeatureHelper.tryPlaceLichenDirect(level, center, cursor, wx, floorY - d, wz, wallPos, true);
                    }
                }
            }
        }
        return true;
    }
}
