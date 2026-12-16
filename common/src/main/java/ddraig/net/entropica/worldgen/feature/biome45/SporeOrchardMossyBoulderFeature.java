package ddraig.net.entropica.worldgen.feature.biome45;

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
 * Biome #45 Feature #10: Glacial Mossy Orchard Boulder ({@code spore_orchard_mossy_boulder}).
 *
 * <p>Pure-cube {@link Blocks#STONE} + {@code entropica:overgrown_stone} + {@code entropica:vitae_moss}
 * glacial orchard erratic boulder ({@code 3x3x3}) with {@code 1-2} {@code golden_spore_polypore}
 * shelf-fungus brackets clinging to its shady flank ({@code 0} cobblestone, {@code 0} bricks).
 */
public class SporeOrchardMossyBoulderFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardMossyBoulderFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardMossyBoulderFeature() {
        super(NoneFeatureConfiguration.CODEC);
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
        if (!Biome45FeatureHelper.isWithinWriteWindow(center, ox - 3, oz - 3)
                || !Biome45FeatureHelper.isWithinWriteWindow(center, ox + 3, oz + 3)) {
            return false;
        }

        int baseY = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 5);
        if (baseY == Integer.MIN_VALUE || baseY + 4 >= level.getMaxY() - 2) {
            return false;
        }

        // Verify surrounding 3x3 sits on reasonable orchard ground (no cliff drop > 2)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int gy = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, ox + dx, baseY, oz + dz, 2, 2);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - baseY) > 2) {
                    return false;
                }
            }
        }

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState overgrown = Biome45FeatureHelper.overgrownStone();
        BlockState vitaeMoss = Biome45FeatureHelper.vitaeMoss();
        BlockState polypore = Biome45FeatureHelper.goldenSporePolypore();

        // Pure-cube 3x3x3 erratic boulder (dy = 0 embedded base, dy = 1 full waist, dy = 2 rounded mossy crown)
        int omitCornerX = random.nextBoolean() ? 1 : -1;
        int omitCornerZ = random.nextBoolean() ? 1 : -1;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean isCorner = Math.abs(dx) == 1 && Math.abs(dz) == 1;
                if (isCorner && dx == omitCornerX && dz == omitCornerZ) {
                    continue; // natural glacial asymmetry
                }

                int px = ox + dx;
                int pz = oz + dz;

                // Layer 0 (embedded base at baseY) + stone foundation downward
                BlockState baseMat = isCorner ? stone : overgrown;
                Biome45FeatureHelper.fillFoundationDown(level, center, cursor, px, baseY, pz, stone, baseMat, 3);

                // Layer 1 (main 3x3 boulder body at baseY + 1)
                BlockState midMat = (dx == 0 && dz == 0)
                        ? stone
                        : (random.nextInt(3) == 0 ? stone : overgrown);
                Biome45FeatureHelper.safeSetSoft(level, center, cursor, px, baseY + 1, pz, midMat);

                // Layer 2 (weathered mossy crown at baseY + 2, skipping outer corners for rounded erratic profile)
                if (!isCorner || (dx == -omitCornerX && dz == -omitCornerZ && random.nextInt(3) == 0)) {
                    BlockState topMat = (dx == 0 && dz == 0 || random.nextBoolean()) ? vitaeMoss : overgrown;
                    Biome45FeatureHelper.safeSetSoft(level, center, cursor, px, baseY + 2, pz, topMat);
                }
            }
        }

        // 1-2 golden_spore_polypore brackets clinging to the shady north / west flank of the boulder
        Direction shadyFlank = random.nextBoolean() ? Direction.NORTH : Direction.WEST;
        Direction crossDir = (shadyFlank == Direction.NORTH) ? Direction.EAST : Direction.SOUTH;

        int targetBrackets = 1 + random.nextInt(2); // 1..2
        int placedBrackets = 0;

        int bx1 = ox + shadyFlank.getStepX() * 2;
        int bz1 = oz + shadyFlank.getStepZ() * 2;
        cursor.set(bx1, baseY + 1, bz1);
        if (Biome45FeatureHelper.isWithinWriteWindow(center, bx1, bz1)
                && Biome45FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
            Biome45FeatureHelper.safeSetBlock(level, center, cursor, bx1, baseY + 1, bz1, polypore);
            placedBrackets++;
        }

        if (placedBrackets < targetBrackets) {
            int lateral = random.nextBoolean() ? 1 : -1;
            int hostX = ox + shadyFlank.getStepX() + crossDir.getStepX() * lateral;
            int hostZ = oz + shadyFlank.getStepZ() + crossDir.getStepZ() * lateral;
            cursor.set(hostX, baseY + 1, hostZ);
            if (!level.getBlockState(cursor).isAir()) {
                int bx2 = hostX + shadyFlank.getStepX();
                int bz2 = hostZ + shadyFlank.getStepZ();
                cursor.set(bx2, baseY + 1, bz2);
                if (Biome45FeatureHelper.isWithinWriteWindow(center, bx2, bz2)
                        && Biome45FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                    Biome45FeatureHelper.safeSetBlock(level, center, cursor, bx2, baseY + 1, bz2, polypore);
                }
            }
        }

        return true;
    }
}
