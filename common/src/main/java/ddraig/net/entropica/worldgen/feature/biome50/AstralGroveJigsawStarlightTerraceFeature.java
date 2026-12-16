package ddraig.net.entropica.worldgen.feature.biome50;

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
 * Biome #50 Feature #2 (Modular Jigsaw SF3): Center-Tallest Terraced {@code Liquid Starlight} Fountain-Mounds
 * ({@code astral_grove_jigsaw_starlight_terrace}).
 * <p>
 * Non-repeating Jigsaw-socketed assembly where {@code 1} of {@code 3} swappable <b>Center Apex Crown Basins</b>
 * ({@code y = +4}, tallest in the center!) connects via {@code 4} cardinal spillway sockets ({@code N, E, S, W})
 * to randomly selected swappable <b>Middle Travertine Terrace Pools</b> ({@code y = +2}, {@code 3} variants)
 * and <b>Outer Lower Catch-Pools</b> ({@code y = +0..1}, {@code 3} variants), cascading dense glowing
 * {@code Liquid Starlight} ({@code Light 10}, {@code STARLIGHT_PARALLAX}) radially outward from the tall center
 * into lower surrounding pools ({@code 0} {@code Astral Mirror} blocks!).
 */
public class AstralGroveJigsawStarlightTerraceFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveJigsawStarlightTerraceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveJigsawStarlightTerraceFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        RandomSource random = context.random();

        int baseY = Biome50FeatureHelper.findGroveGroundY(level, origin.getX(), origin.getZ());
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }

        // Verify gently level meadow floor across the 9-block radius footprint
        int minCornerY = baseY;
        int maxCornerY = baseY;
        for (int sx : new int[]{-8, 0, 8}) {
            for (int sz : new int[]{-8, 0, 8}) {
                int cy = Biome50FeatureHelper.findGroveGroundY(level, origin.getX() + sx, origin.getZ() + sz);
                if (cy == Integer.MIN_VALUE) {
                    return false;
                }
                minCornerY = Math.min(minCornerY, cy);
                maxCornerY = Math.max(maxCornerY, cy);
            }
        }
        if (maxCornerY - minCornerY > 4) {
            return false;
        }

        BlockPos hubBase = new BlockPos(origin.getX(), minCornerY, origin.getZ());
        BlockState liquidStarlight = Biome50FeatureHelper.liquidStarlightSource();

        // 1. Jigsaw Hub Piece: Swappable Center-Tallest Apex Crown Basin (y = +4, radius ~3.3)
        int crownVariant = random.nextInt(3); // 0 = Stardust Spire Crown, 1 = Twin-Arch Marble Crown, 2 = Runic Lotus Crown
        buildCenterApexCrownPiece(level, center, hubBase, crownVariant, liquidStarlight, random);

        // 2. 4 Cardinal Jigsaw Spillway Sockets (N, E, S, W): each socket independently rolls whether it opens
        //    into a Middle Terrace Piece (y = +2) + Lower Catch-Pool Piece (y = +1) or a mossy Marble Buttress Cap!
        Direction[] cardinals = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        int activeSpillways = 0;
        for (int i = 0; i < cardinals.length; i++) {
            Direction dir = cardinals[i];
            boolean openSpillway = (i < 2) || (activeSpillways < 2) || (random.nextInt(100) < 75);
            if (!openSpillway) {
                buildButtressCapSocket(level, center, hubBase, dir, random);
                continue;
            }
            activeSpillways++;
            int midVariant = random.nextInt(3);
            BlockPos midCenter = hubBase.relative(dir, 4);
            buildMiddleTerracePiece(level, center, midCenter, dir, midVariant, liquidStarlight, random);

            // Notch the Center Crown lip toward `dir` at y = +4 so Liquid Starlight spills directly into the y = +2 basin!
            BlockPos crownLip = hubBase.relative(dir, 3).above(4);
            Biome50FeatureHelper.safeSetBlock(level, center, crownLip, liquidStarlight);
            Biome50FeatureHelper.safeSetBlock(level, center, crownLip.above(), Blocks.AIR.defaultBlockState());

            // Socket outer Lower Catch-Pool Piece (y = +1, 75% straight or 25% dogleg turn for organic asymmetry!)
            Direction outDir = (random.nextInt(4) == 0) ? dir.getClockWise() : dir;
            int lowVariant = random.nextInt(3);
            BlockPos lowCenter = midCenter.relative(outDir, 3);
            buildLowerCatchPoolPiece(level, center, lowCenter, outDir, lowVariant, liquidStarlight, random);

            // Notch the Middle Terrace lip toward `outDir` at y = +2 so Liquid Starlight cascades into the y = +1 pool!
            BlockPos midLip = midCenter.relative(outDir, 2).above(2);
            Biome50FeatureHelper.safeSetBlock(level, center, midLip, liquidStarlight);
            Biome50FeatureHelper.safeSetBlock(level, center, midLip.above(), Blocks.AIR.defaultBlockState());
        }

        return true;
    }

    private static void buildCenterApexCrownPiece(WorldGenLevel level, ChunkPos center, BlockPos base,
                                                  int variant, BlockState liquidStarlight, RandomSource random) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 3.4D) {
                    continue;
                }
                // Solid Astral Marble travertine pedestal from y = -2 up to y = +3
                for (int dy = -2; dy <= 3; dy++) {
                    BlockState col = ((dx + dz + dy) % 5 == 0)
                            ? Biome50FeatureHelper.runedAstralMarble()
                            : Biome50FeatureHelper.astralMarble();
                    Biome50FeatureHelper.safeSetBlock(level, center, base.offset(dx, dy, dz), col);
                }
                // Clear canopy air above the apex pool
                for (int dy = 5; dy <= 8; dy++) {
                    Biome50FeatureHelper.safeSetBlock(level, center, base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
                // At y = +4: enclosed rim (2.1 < d <= 3.4) around the central Liquid Starlight pool (d <= 2.1)!
                BlockPos topPos = base.offset(dx, 4, dz);
                if (d <= 2.1D) {
                    Biome50FeatureHelper.safeSetBlock(level, center, topPos, liquidStarlight);
                } else {
                    BlockState rim = (random.nextInt(3) == 0)
                            ? Biome50FeatureHelper.auroralFeatherMoss()
                            : Biome50FeatureHelper.astralMarble();
                    Biome50FeatureHelper.safeSetBlock(level, center, topPos, rim);
                }
            }
        }

        // Swappable central fountainhead ornament at (0, +4..+6, 0)
        if (variant == 0) {
            Biome50FeatureHelper.safeSetBlock(level, center, base.above(4), Biome50FeatureHelper.stardustCrystalBlock());
            Biome50FeatureHelper.safeSetBlock(level, center, base.above(5), Biome50FeatureHelper.stardustCrystalBlock());
            Biome50FeatureHelper.safeSetBlock(level, center, base.above(6),
                    Biome50FeatureHelper.directionalCluster("stardust_crystal_cluster", Direction.UP));
        } else if (variant == 1) {
            Biome50FeatureHelper.safeSetBlock(level, center, base.above(4), Biome50FeatureHelper.runedAstralMarble());
            Biome50FeatureHelper.safeSetBlock(level, center, base.above(5), Biome50FeatureHelper.astralCrystalBlock());
            Biome50FeatureHelper.safeSetBlock(level, center, base.above(6),
                    Biome50FeatureHelper.directionalCluster("astral_crystal_cluster", Direction.UP));
        } else {
            Biome50FeatureHelper.safeSetBlock(level, center, base.above(4), Biome50FeatureHelper.runedAstralMarble());
            Biome50FeatureHelper.safeSetBlock(level, center, base.above(5),
                    Biome50FeatureHelper.directionalCluster("stardust_crystal_cluster", Direction.UP));
        }
    }

    private static void buildMiddleTerracePiece(WorldGenLevel level, ChunkPos center, BlockPos midBase,
                                                Direction dir, int variant, BlockState liquidStarlight, RandomSource random) {
        double rx = (variant == 1 && dir.getAxis() == Direction.Axis.Z) ? 2.8D : 2.4D;
        double rz = (variant == 1 && dir.getAxis() == Direction.Axis.X) ? 2.8D : 2.4D;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double norm = Math.hypot(dx / rx, dz / rz);
                if (norm > 1.05D) {
                    continue;
                }
                BlockPos colPos = midBase.offset(dx, 0, dz);
                // Do not overwrite the taller Center Crown wall
                if (level.getBlockState(colPos.above(3)).blocksMotion()) {
                    continue;
                }
                for (int dy = -2; dy <= 1; dy++) {
                    Biome50FeatureHelper.safeSetBlock(level, center, colPos.above(dy), Biome50FeatureHelper.astralMarble());
                }
                BlockPos poolLayer = colPos.above(2);
                if (norm <= 0.66D) {
                    Biome50FeatureHelper.safeSetBlock(level, center, poolLayer, liquidStarlight);
                    Biome50FeatureHelper.safeSetBlock(level, center, poolLayer.above(), Blocks.AIR.defaultBlockState());
                } else {
                    BlockState rim = (variant == 2 && (dx + dz) % 2 == 0)
                            ? Biome50FeatureHelper.auroralFeatherMoss()
                            : (random.nextInt(4) == 0 ? Biome50FeatureHelper.vitaeMoss() : Biome50FeatureHelper.astralMarble());
                    Biome50FeatureHelper.safeSetBlock(level, center, poolLayer, rim);
                    if (random.nextInt(6) == 0 && level.getBlockState(poolLayer.above()).isAir()) {
                        Biome50FeatureHelper.placePlantSafe(level, center, poolLayer.above(), Biome50FeatureHelper.stardustBell());
                    }
                }
            }
        }
    }

    private static void buildLowerCatchPoolPiece(WorldGenLevel level, ChunkPos center, BlockPos lowBase,
                                                 Direction outDir, int variant, BlockState liquidStarlight, RandomSource random) {
        double radius = variant == 0 ? 2.3D : (variant == 1 ? 2.6D : 2.1D);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > radius + 0.8D) {
                    continue;
                }
                BlockPos colPos = lowBase.offset(dx, 0, dz);
                if (level.getBlockState(colPos.above(2)).blocksMotion()) {
                    continue;
                }
                for (int dy = -2; dy <= 0; dy++) {
                    Biome50FeatureHelper.safeSetBlock(level, center, colPos.above(dy), Biome50FeatureHelper.astralMarble());
                }
                BlockPos catchLayer = colPos.above(1);
                if (d <= radius - 0.55D) {
                    Biome50FeatureHelper.safeSetBlock(level, center, catchLayer, liquidStarlight);
                    Biome50FeatureHelper.safeSetBlock(level, center, catchLayer.above(), Blocks.AIR.defaultBlockState());
                } else {
                    BlockState skirt = random.nextInt(3) == 0
                            ? Biome50FeatureHelper.astralMarble()
                            : (random.nextBoolean() ? Biome50FeatureHelper.auroralFeatherMoss() : Biome50FeatureHelper.vitaeMoss());
                    Biome50FeatureHelper.safeSetBlock(level, center, catchLayer, skirt);
                    if (variant == 2 && d > radius && random.nextInt(5) == 0) {
                        Biome50FeatureHelper.safeSetBlock(level, center, catchLayer.above(),
                                Biome50FeatureHelper.directionalCluster("stardust_crystal_cluster", Direction.UP));
                    } else if (random.nextInt(5) == 0) {
                        Biome50FeatureHelper.placePlantSafe(level, center, catchLayer.above(),
                                random.nextBoolean() ? Biome50FeatureHelper.stardustBell() : Biome50FeatureHelper.astralLupine());
                    }
                }
            }
        }
    }

    private static void buildButtressCapSocket(WorldGenLevel level, ChunkPos center, BlockPos hubBase,
                                               Direction dir, RandomSource random) {
        BlockPos buttress = hubBase.relative(dir, 4);
        for (int dy = -1; dy <= 2; dy++) {
            BlockState st = (dy == 2) ? Biome50FeatureHelper.auroralFeatherMoss() : Biome50FeatureHelper.astralMarble();
            Biome50FeatureHelper.safeSetBlock(level, center, buttress.above(dy), st);
        }
        if (random.nextBoolean()) {
            Biome50FeatureHelper.placePlantSafe(level, center, buttress.above(3), Biome50FeatureHelper.astralLupine());
        }
    }
}
