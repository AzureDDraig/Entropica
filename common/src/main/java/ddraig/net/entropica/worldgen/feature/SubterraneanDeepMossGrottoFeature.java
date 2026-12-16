package ddraig.net.entropica.worldgen.feature;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.block.biome37.DeepMossType;
import ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Rare Subterranean Deep-Moss &amp; Overgrown Mushroom Grotto ({@code entropica:subterranean_deep_moss_grotto}):
 * <ul>
 *   <li>Spawns rarely inside enclosed dry underground Overworld caverns ({@code Y = -54 .. 18}) that have
 *       a solid natural rock roof overhead and at least {@code 7} blocks of vertical cave headroom.</li>
 *   <li>Selects <b>one cohesive {@link DeepMossType} strain</b> per grotto ({@code 1} of the {@code 5}
 *       matte Deep Moss colors or {@code 1} of the {@code 5} vibrant Glowing Deep Moss variants in
 *       Deepslate caves, or classic verdant {@link DeepMossType#NORMAL} overgrowth in upper Stone caves).</li>
 *   <li>Transforms an organic {@code 5-8} block radius patch of cave floor into {@code Overgrown Deepslate}
 *       (and bordering {@code Overgrown Stone / Granite / Diorite / Calcite}) interspersed with matching
 *       {@code Deep Moss Blocks}, {@code 1-3} sculpted color-matched <b>Deep-Moss Mushroom Trees</b>, and
 *       matching small cave mushrooms.</li>
 * </ul>
 */
public class SubterraneanDeepMossGrottoFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[][] ANCHOR_SEARCH_OFFSETS = {
            {0, 0}, {3, 0}, {-3, 0}, {0, 3}, {0, -3}, {3, 3}, {-3, 3}, {3, -3}, {-3, -3}
    };

    public SubterraneanDeepMossGrottoFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!DeepMossMushroomTreeHelper.isWithinWriteWindow(center, ox - 9, oz - 9)
                || !DeepMossMushroomTreeHelper.isWithinWriteWindow(center, ox + 9, oz + 9)) {
            return false;
        }

        // 1. Locate an enclosed underground cave floor near origin with >= 7 blocks of dry headroom and a solid rock ceiling
        int anchorX = ox;
        int anchorY = Integer.MIN_VALUE;
        int anchorZ = oz;
        int anchorClearance = 0;

        for (int[] off : ANCHOR_SEARCH_OFFSETS) {
            int sx = ox + off[0];
            int sz = oz + off[1];
            int fy = findEnclosedCaveFloorY(level, center, cursor, sx, origin.getY(), sz, 12, 16);
            if (fy == Integer.MIN_VALUE) {
                continue;
            }
            int clearance = measureEnclosedCaveClearance(level, cursor, sx, fy, sz, 44);
            if (clearance >= 7 && clearance > anchorClearance) {
                anchorX = sx;
                anchorY = fy;
                anchorZ = sz;
                anchorClearance = clearance;
                if (clearance >= 12) {
                    break;
                }
            }
        }

        if (anchorY == Integer.MIN_VALUE || anchorClearance < 7) {
            return false;
        }

        // 2. Pick ONE cohesive moss & mushroom color strain for this entire underground grotto!
        cursor.set(anchorX, anchorY, anchorZ);
        BlockState centerFloor = level.getBlockState(cursor);
        DeepMossType chosenStrain = selectGrottoStrain(random, anchorY, centerFloor);

        // 3. Paint an organic Overgrown cave-floor patch & gather valid mushroom tree spots
        int baseRadius = 5 + random.nextInt(4); // 5..8
        double phase1 = random.nextDouble() * (Math.PI * 2.0D);
        double phase2 = random.nextDouble() * (Math.PI * 2.0D);

        Block overgrownDeepslateBlock = DeepMossMushroomTreeHelper.resolveModBlock("overgrown_deepslate", Blocks.DEEPSLATE);
        BlockState overgrownDeepslateState = overgrownDeepslateBlock.defaultBlockState().hasProperty(OvergrownDeepslateBlock.MOSS_TYPE)
                ? overgrownDeepslateBlock.defaultBlockState().setValue(OvergrownDeepslateBlock.MOSS_TYPE, chosenStrain)
                : overgrownDeepslateBlock.defaultBlockState();
        BlockState mossBlockState = chosenStrain.resolveMossBlock().defaultBlockState();
        BlockState overgrownStoneState = DeepMossMushroomTreeHelper.resolveModBlock("overgrown_stone", Blocks.MOSS_BLOCK).defaultBlockState();
        BlockState overgrownGraniteState = DeepMossMushroomTreeHelper.resolveModBlock("overgrown_granite", overgrownStoneState.getBlock()).defaultBlockState();
        BlockState overgrownDioriteState = DeepMossMushroomTreeHelper.resolveModBlock("overgrown_diorite", overgrownStoneState.getBlock()).defaultBlockState();
        BlockState overgrownCalciteState = DeepMossMushroomTreeHelper.resolveModBlock("overgrown_calcite", overgrownStoneState.getBlock()).defaultBlockState();

        List<CaveColumn> treeCandidates = new ArrayList<>();
        List<BlockPos> floraFloorSpots = new ArrayList<>();
        int overgrownPlacedCount = 0;

        for (int dx = -baseRadius; dx <= baseRadius; dx++) {
            for (int dz = -baseRadius; dz <= baseRadius; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                double theta = Math.atan2(dz, dx);
                double rEff = baseRadius * (0.82D + 0.12D * Math.cos(2.0D * theta + phase1) + 0.09D * Math.sin(3.0D * theta + phase2));
                if (dist > rEff) {
                    continue;
                }

                int fx = anchorX + dx;
                int fz = anchorZ + dz;
                if (!DeepMossMushroomTreeHelper.isWithinWriteWindow(center, fx, fz)) {
                    continue;
                }

                int fy = findEnclosedCaveFloorY(level, center, cursor, fx, anchorY, fz, 4, 4);
                if (fy == Integer.MIN_VALUE || Math.abs(fy - anchorY) > 4) {
                    continue;
                }

                int colClearance = measureEnclosedCaveClearance(level, cursor, fx, fy, fz, 44);
                if (colClearance < 2) {
                    continue;
                }

                cursor.set(fx, fy, fz);
                BlockState floorRock = level.getBlockState(cursor);
                double distRatio = dist / Math.max(1.0D, rEff);

                BlockState replacement = chooseOvergrownReplacement(
                        random, floorRock, distRatio, chosenStrain,
                        overgrownDeepslateState, mossBlockState,
                        overgrownStoneState, overgrownGraniteState, overgrownDioriteState, overgrownCalciteState
                );
                if (replacement == null) {
                    continue;
                }

                cursor.set(fx, fy, fz);
                level.setBlock(cursor, replacement, DeepMossMushroomTreeHelper.UPDATE_WORLDGEN);
                overgrownPlacedCount++;
                floraFloorSpots.add(new BlockPos(fx, fy, fz));

                if (colClearance >= 7 && distRatio <= 0.78D) {
                    treeCandidates.add(new CaveColumn(fx, fy, fz, colClearance, dist));
                }
            }
        }

        if (overgrownPlacedCount < 6) {
            return false;
        }

        // 4. Grow 1-3 color-matched Deep-Moss Mushroom Trees right out of the overgrown grotto!
        treeCandidates.sort((a, b) -> {
            int scoreA = Math.min(a.clearance, 15) * 3 - (int) Math.round(a.distFromAnchor * 2.0D);
            int scoreB = Math.min(b.clearance, 15) * 3 - (int) Math.round(b.distFromAnchor * 2.0D);
            return Integer.compare(scoreB, scoreA);
        });

        int targetTrees = 1 + (baseRadius >= 6 ? 1 : 0) + (baseRadius >= 8 && random.nextBoolean() ? 1 : 0);
        List<BlockPos> placedTrunks = new ArrayList<>();

        // Always try the primary anchor column first so at least 1 centerpiece mushroom tree grows
        if (DeepMossMushroomTreeHelper.placeCaveMushroomTree(
                level, center, cursor, random, anchorX, anchorY, anchorZ, anchorClearance, chosenStrain)) {
            placedTrunks.add(new BlockPos(anchorX, anchorY, anchorZ));
        }

        for (CaveColumn col : treeCandidates) {
            if (placedTrunks.size() >= targetTrees) {
                break;
            }
            boolean tooClose = false;
            for (BlockPos existing : placedTrunks) {
                int ddx = col.x - existing.getX();
                int ddz = col.z - existing.getZ();
                if (ddx * ddx + ddz * ddz < 20) { // >= 4.5 blocks apart
                    tooClose = true;
                    break;
                }
            }
            if (tooClose) {
                continue;
            }
            if (DeepMossMushroomTreeHelper.placeCaveMushroomTree(
                    level, center, cursor, random, col.x, col.y, col.z, col.clearance, chosenStrain)) {
                placedTrunks.add(new BlockPos(col.x, col.y, col.z));
            }
        }

        if (placedTrunks.isEmpty()) {
            return false;
        }

        // 5. Garnish the mossy cave floor with 3-7 matching small Deep-Moss Mushroom sprouts
        BlockState smallMushroom = DeepMossMushroomTreeHelper.smallMushroomState(chosenStrain);
        int targetSprouts = 3 + random.nextInt(5);
        int sproutsPlaced = 0;
        for (int attempt = 0; attempt < floraFloorSpots.size() && sproutsPlaced < targetSprouts; attempt++) {
            BlockPos floorPos = floraFloorSpots.get(random.nextInt(floraFloorSpots.size()));
            BlockPos abovePos = floorPos.above();
            cursor.set(abovePos);
            if (!level.getBlockState(cursor).isAir()) {
                continue;
            }
            cursor.set(floorPos);
            BlockState groundNow = level.getBlockState(cursor);
            if (!DeepMossMushroomTreeHelper.isSolidNaturalRockOrSoil(groundNow)) {
                continue;
            }
            cursor.set(abovePos);
            level.setBlock(cursor, smallMushroom, DeepMossMushroomTreeHelper.UPDATE_WORLDGEN);
            sproutsPlaced++;
        }

        return true;
    }

    public static DeepMossType selectGrottoStrain(RandomSource random, int caveFloorY, BlockState floorRock) {
        boolean isDeepslateLayer = caveFloorY <= 6
                || floorRock.is(Blocks.DEEPSLATE)
                || floorRock.is(Blocks.COBBLED_DEEPSLATE)
                || floorRock.is(Blocks.TUFF);
        if (!isDeepslateLayer && random.nextInt(100) < 65) {
            return DeepMossType.NORMAL;
        }
        // Equal 50/50 split across the 5 matte Deep Moss colors and 5 vibrant Glowing Deep Moss variants
        if (random.nextBoolean()) {
            DeepMossType[] colors = DeepMossType.colorVariants();
            return colors[random.nextInt(colors.length)];
        } else {
            DeepMossType[] glowing = DeepMossType.glowingVariants();
            return glowing[random.nextInt(glowing.length)];
        }
    }

    private static BlockState chooseOvergrownReplacement(
            RandomSource random,
            BlockState floorRock,
            double distRatio,
            DeepMossType chosenStrain,
            BlockState overgrownDeepslateState,
            BlockState mossBlockState,
            BlockState overgrownStoneState,
            BlockState overgrownGraniteState,
            BlockState overgrownDioriteState,
            BlockState overgrownCalciteState
    ) {
        if (!isConvertibleCaveRock(floorRock)) {
            return null;
        }
        // Soft Deep Moss cushions interspersed in the inner 70% of the grotto
        if (distRatio <= 0.70D && random.nextInt(100) < 16) {
            return mossBlockState;
        }
        if (floorRock.is(Blocks.DEEPSLATE) || floorRock.is(Blocks.COBBLED_DEEPSLATE) || floorRock.is(Blocks.TUFF)) {
            return overgrownDeepslateState;
        }
        if (chosenStrain != DeepMossType.NORMAL) {
            return distRatio <= 0.85D ? overgrownDeepslateState : null;
        }
        if (floorRock.is(Blocks.GRANITE)) {
            return overgrownGraniteState;
        }
        if (floorRock.is(Blocks.DIORITE)) {
            return overgrownDioriteState;
        }
        if (floorRock.is(Blocks.CALCITE)) {
            return overgrownCalciteState;
        }
        return overgrownStoneState;
    }

    private static boolean isConvertibleCaveRock(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        return state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.STONE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.CALCITE)
                || state.is(Blocks.DRIPSTONE_BLOCK)
                || state.is(Blocks.GRAVEL);
    }

    private static int findEnclosedCaveFloorY(WorldGenLevel level, ChunkPos center,
                                              BlockPos.MutableBlockPos cursor,
                                              int x, int startY, int z,
                                              int upSearch, int downSearch) {
        if (!DeepMossMushroomTreeHelper.isWithinWriteWindow(center, x, z)) {
            return Integer.MIN_VALUE;
        }
        int clampedAnchor = Mth.clamp(startY, level.getMinY() + 6, 24);
        int top = Math.min(24, clampedAnchor + upSearch);
        int bot = Math.max(level.getMinY() + 3, clampedAnchor - downSearch);

        for (int y = top; y >= bot; y--) {
            cursor.set(x, y, z);
            BlockState floor = level.getBlockState(cursor);
            if (!isConvertibleCaveRock(floor)) {
                continue;
            }
            cursor.set(x, y + 1, z);
            BlockState above = level.getBlockState(cursor);
            if (!DeepMossMushroomTreeHelper.isDryReplaceable(above)) {
                continue;
            }
            if (level.canSeeSky(cursor)) {
                continue;
            }
            return y;
        }
        return Integer.MIN_VALUE;
    }

    /**
     * Measures vertical dry cave air clearance above {@code (x, groundY, z)} AND verifies that a real
     * solid natural rock ceiling exists overhead (returning {@code 0} if the column opens to the sky or
     * fails to hit an enclosed rock roof within {@code maxRoofScan} blocks).
     */
    private static int measureEnclosedCaveClearance(WorldGenLevel level, BlockPos.MutableBlockPos cursor,
                                                    int x, int groundY, int z, int maxRoofScan) {
        int clear = 0;
        boolean hitRockCeiling = false;
        for (int dy = 1; dy <= maxRoofScan; dy++) {
            int y = groundY + dy;
            if (y >= level.getMaxY() - 2) {
                return 0;
            }
            cursor.set(x, y, z);
            if (level.canSeeSky(cursor)) {
                return 0;
            }
            BlockState st = level.getBlockState(cursor);
            if (DeepMossMushroomTreeHelper.isDryReplaceable(st)) {
                clear++;
            } else {
                hitRockCeiling = DeepMossMushroomTreeHelper.isSolidNaturalRockOrSoil(st);
                break;
            }
        }
        return hitRockCeiling ? clear : 0;
    }

    private record CaveColumn(int x, int y, int z, int clearance, double distFromAnchor) {
    }
}
