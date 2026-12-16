package ddraig.net.entropica.worldgen.feature.biome50;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #50 Feature #7 (Larger SF4): {@code 5x5} Arched Fallen Hollow Star-Core Nurse Log
 * ({@code astral_grove_giant_hollow_nurse_log}).
 * <p>
 * Builds a {@code 13–17}-block-long fallen ancient {@code L2 Constellation Wood} trunk with a full
 * {@code 3x3} walkable glowing interior tunnel lined with translucent seafoam {@code Stripped Constellation Wood}
 * heartwood ribs, natural skylight breaches, {@code Auroral Feather-Moss} &amp; {@code Vitae Moss} floor mats,
 * {@code Astral Fungal Shelf Caps} clinging to the outer bark, and hanging {@code Star-Dew Beard-Moss}.
 */
public class AstralGroveGiantHollowNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveGiantHollowNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveGiantHollowNurseLogFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        RandomSource random = context.random();

        int gy = Biome50FeatureHelper.findGroveGroundY(level, origin.getX(), origin.getZ());
        if (gy == Integer.MIN_VALUE) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis logAxis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        int halfLen = 6 + random.nextInt(3); // 6..8 -> 13..17 blocks long!

        // Check level ground along both ends so the fallen trunk rests solidly on the grove floor
        int minY = gy;
        int maxY = gy;
        for (int t : new int[]{-halfLen, 0, halfLen}) {
            int tx = origin.getX() + (alongX ? t : 0);
            int tz = origin.getZ() + (alongX ? 0 : t);
            int cy = Biome50FeatureHelper.findGroveGroundY(level, tx, tz);
            if (cy == Integer.MIN_VALUE) {
                return false;
            }
            minY = Math.min(minY, cy);
            maxY = Math.max(maxY, cy);
        }
        if (maxY - minY > 3) {
            return false;
        }

        BlockState bark = Biome50FeatureHelper.constellationWoodLog(logAxis);
        BlockState glowingRib = Biome50FeatureHelper.strippedConstellationWoodLog(logAxis);
        BlockState auroralMoss = Biome50FeatureHelper.auroralFeatherMoss();
        BlockState vitaeMoss = Biome50FeatureHelper.vitaeMoss();
        BlockState beardMoss = Biome50FeatureHelper.starDewBeardMoss();
        Block shelfBlock = Biome50FeatureHelper.resolveBlock("astral_fungal_shelf_cap", Blocks.AIR);

        int baseY = minY; // Floor at baseY, 3x3 walkable interior at dy = 1..3, arched crown roof at dy = 4 (5x5 cross-section!)

        for (int t = -halfLen; t <= halfLen; t++) {
            boolean isSkylight = (Math.abs(t) == 2 && random.nextInt(3) != 0);
            boolean isRibSlice = (Math.abs(t) % 2 == 0);

            for (int w = -2; w <= 2; w++) {
                int wx = origin.getX() + (alongX ? t : w);
                int wz = origin.getZ() + (alongX ? w : t);

                // Ground support underneath the 5-wide log belly so zero blocks float over dips
                for (int sy = baseY - 1; sy >= baseY - 3; sy--) {
                    BlockPos sup = new BlockPos(wx, sy, wz);
                    if (level.getBlockState(sup).blocksMotion()) {
                        break;
                    }
                    Biome50FeatureHelper.safeSetBlock(level, center, sup, Biome50FeatureHelper.starlitLoam());
                }

                for (int dy = 0; dy <= 4; dy++) {
                    // Round off the 4 outer corners of the 5x5 cross-section for a natural cylindrical trunk!
                    boolean outerCorner = (Math.abs(w) == 2 && (dy == 0 || dy == 4));
                    if (outerCorner) {
                        continue;
                    }

                    BlockPos pos = new BlockPos(wx, baseY + dy, wz);
                    boolean interior3x3 = (Math.abs(w) <= 1 && dy >= 1 && dy <= 3);

                    if (interior3x3) {
                        // Full 3x3 walkable interior tunnel!
                        Biome50FeatureHelper.safeSetBlock(level, center, pos, Blocks.AIR.defaultBlockState());
                        continue;
                    }

                    if (dy == 4 && Math.abs(w) <= 0 && isSkylight) {
                        // Natural skylight breach letting starlight stream into the hollow core!
                        Biome50FeatureHelper.safeSetBlock(level, center, pos, Blocks.AIR.defaultBlockState());
                        continue;
                    }

                    BlockState shellState;
                    if (dy == 0 && Math.abs(w) <= 1) {
                        // Walkable mossy heartwood floor inside the 3x3 tunnel
                        shellState = (random.nextInt(3) == 0) ? auroralMoss : (isRibSlice ? glowingRib : vitaeMoss);
                    } else if (isRibSlice && (Math.abs(w) == 1 || dy == 2)) {
                        // Exposed glowing translucent seafoam Stripped Constellation Wood heartwood arches!
                        shellState = glowingRib;
                    } else if (dy == 4 && random.nextInt(3) == 0) {
                        shellState = random.nextBoolean() ? auroralMoss : vitaeMoss;
                    } else {
                        shellState = bark;
                    }
                    Biome50FeatureHelper.safeSetBlock(level, center, pos, shellState);
                }
            }

            // Interior ceiling Star-Dew Beard-Moss & floor Stardust Bells + outer Astral Fungal Shelf Caps!
            int cx = origin.getX() + (alongX ? t : 0);
            int cz = origin.getZ() + (alongX ? 0 : t);
            BlockPos ceilingUnder = new BlockPos(cx, baseY + 3, cz);
            if (!isSkylight && random.nextInt(3) == 0 && level.getBlockState(ceilingUnder.above()).blocksMotion()) {
                Biome50FeatureHelper.safeSetBlock(level, center, ceilingUnder, beardMoss);
            }
            if (Math.abs(t) < halfLen - 1 && random.nextInt(4) == 0) {
                int flowerW = random.nextBoolean() ? -1 : 1;
                BlockPos floorPlant = new BlockPos(
                        origin.getX() + (alongX ? t : flowerW),
                        baseY + 1,
                        origin.getZ() + (alongX ? flowerW : t));
                Biome50FeatureHelper.placePlantSafe(level, center, floorPlant, Biome50FeatureHelper.stardustBell());
            }

            if (shelfBlock != Blocks.AIR && Math.abs(t) < halfLen && random.nextInt(3) == 0) {
                int sideSign = random.nextBoolean() ? 3 : -3;
                Direction outward = alongX
                        ? (sideSign > 0 ? Direction.SOUTH : Direction.NORTH)
                        : (sideSign > 0 ? Direction.EAST : Direction.WEST);
                BlockPos shelfPos = new BlockPos(
                        origin.getX() + (alongX ? t : sideSign),
                        baseY + 2,
                        origin.getZ() + (alongX ? sideSign : t));
                if (level.getBlockState(shelfPos).isAir()
                        && level.getBlockState(shelfPos.relative(outward.getOpposite())).blocksMotion()) {
                    BlockState shelfState = shelfBlock.defaultBlockState();
                    if (shelfState.hasProperty(HorizontalDirectionalBlock.FACING)) {
                        shelfState = shelfState.setValue(HorizontalDirectionalBlock.FACING, outward);
                    }
                    Biome50FeatureHelper.safeSetBlock(level, center, shelfPos, shelfState);
                }
            }
        }

        // Clear 3x3 entry/exit portals at both ends of the fallen log so players & owls can walk/fly straight through!
        for (int endT : new int[]{-halfLen - 1, halfLen + 1}) {
            for (int w = -1; w <= 1; w++) {
                for (int dy = 1; dy <= 3; dy++) {
                    BlockPos portal = new BlockPos(
                            origin.getX() + (alongX ? endT : w),
                            baseY + dy,
                            origin.getZ() + (alongX ? w : endT));
                    Biome50FeatureHelper.safeSetBlock(level, center, portal, Blocks.AIR.defaultBlockState());
                }
            }
        }

        return true;
    }
}
