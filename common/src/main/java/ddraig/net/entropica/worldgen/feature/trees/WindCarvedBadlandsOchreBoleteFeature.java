package ddraig.net.entropica.worldgen.feature.trees;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Mushroom #3 (Option D — Wind-Carved Badlands Ochre Dune-Bolete):
 * Supports both {@code 1x1} ({@code 10-13} blocks) and {@code 2x2} Great Badlands ({@code 13-17} blocks)
 * growth: a stout clay-buff woody stalk anchored by stepped root buttresses, bearing two asymmetric
 * stepped side shelf-bolete cushions partway up the stalk and crowned by a thick, rounded golden-ochre
 * bolete cushion cap with olive-gold honeycomb sponge-tubes underneath.
 */
public class WindCarvedBadlandsOchreBoleteFeature extends Feature<NoneFeatureConfiguration> {

    private final boolean mega;

    public WindCarvedBadlandsOchreBoleteFeature(Codec<NoneFeatureConfiguration> codec, boolean mega) {
        super(codec);
        this.mega = mega;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        if (!ModBlocks.OCHRE_BOLETE_STEM.isBound()
                || !ModBlocks.OCHRE_BOLETE_HYPHAE.isBound()
                || !ModBlocks.OCHRE_BOLETE_CAP_BLOCK.isBound()
                || !ModBlocks.OCHRE_BOLETE_PORE_BLOCK.isBound()
                || !ModBlocks.OCHRE_BOLETE_TUBE_BLOCK.isBound()) {
            return false;
        }

        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        ChunkPos center = new ChunkPos(origin);
        boolean isSaplingGrowth = level instanceof ServerLevel;

        int tx = origin.getX();
        int tz = origin.getZ();

        if (!isSaplingGrowth) {
            int pad = this.mega ? 7 : 6;
            if (tx < center.getMinBlockX() - (16 - pad) || tx > center.getMaxBlockX() + (15 - pad)
                    || tz < center.getMinBlockZ() - (16 - pad) || tz > center.getMaxBlockZ() + (15 - pad)) {
                return false;
            }
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int groundY = isSaplingGrowth
                ? origin.getY() - 1
                : PonderosaSpireAmberPineFeature.findGroundY(level, center, cursor, tx, origin.getY(), tz);
        if (groundY == Integer.MIN_VALUE
                || !PonderosaSpireAmberPineFeature.verifyAndAnchorFootprintGround(level, center, cursor, tx, groundY, tz, this.mega ? 2 : 1, false)) {
            return false;
        }

        int height = this.mega ? (13 + random.nextInt(5)) : (10 + random.nextInt(4));
        if (groundY + height + 5 >= level.getMaxY() - 1) {
            return false;
        }

        int trunkSpan = this.mega ? 2 : 1;
        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx < trunkSpan; dx++) {
                for (int dz = 0; dz < trunkSpan; dz++) {
                    cursor.set(tx + dx, groundY + dy, tz + dz);
                    if (!isReplaceable(level.getBlockState(cursor))) {
                        return false;
                    }
                }
            }
        }

        BlockState stemY = ModBlocks.OCHRE_BOLETE_STEM.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState hyphaeY = ModBlocks.OCHRE_BOLETE_HYPHAE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState cap = ModBlocks.OCHRE_BOLETE_CAP_BLOCK.get().defaultBlockState();
        BlockState flesh = ModBlocks.OCHRE_BOLETE_PORE_BLOCK.get().defaultBlockState();
        BlockState tubes = ModBlocks.OCHRE_BOLETE_TUBE_BLOCK.get().defaultBlockState();

        // 1. Stout Stepped Buttressed Clay-Buff Stalk (exact Option D silhouette!)
        for (int dx = 0; dx < trunkSpan; dx++) {
            for (int dz = 0; dz < trunkSpan; dz++) {
                for (int dy = -2; dy <= height; dy++) {
                    setBlockSafe(level, center, cursor, tx + dx, groundY + dy, tz + dz, stemY);
                }
            }
        }

        Direction[] dirs = {Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH};
        for (Direction dir : dirs) {
            int bx = tx + (dir.getStepX() > 0 ? trunkSpan : dir.getStepX());
            int bz = tz + (dir.getStepZ() > 0 ? trunkSpan : dir.getStepZ());
            int buttressH = (this.mega ? 3 : 2) + random.nextInt(2);
            for (int dy = -1; dy <= buttressH; dy++) {
                setBlockSafe(level, center, cursor, bx, groundY + dy, bz, hyphaeY);
            }
            // Stepped outer desert root toe
            setSoftSafe(level, center, cursor, bx + dir.getStepX(), groundY + 1, bz + dir.getStepZ(), hyphaeY);
        }

        // 2. Two Asymmetric Stepped Side Shelf-Cushions Partway Up the Stalk!
        Direction shelfDir1 = dirs[random.nextInt(dirs.length)];
        Direction shelfDir2 = shelfDir1.getOpposite();
        if (random.nextBoolean()) {
            shelfDir2 = shelfDir1.getClockWise();
        }

        int shelf1Y = groundY + Math.max(4, (int) Math.round(height * 0.42D));
        int shelf2Y = groundY + Math.max(6, (int) Math.round(height * 0.62D));
        int shelfRad = this.mega ? 2 : 1;

        placeSideShelfBolete(level, center, cursor, tx, shelf1Y, tz, trunkSpan, shelfDir1, shelfRad, hyphaeY, cap, tubes);
        placeSideShelfBolete(level, center, cursor, tx, shelf2Y, tz, trunkSpan, shelfDir2, shelfRad, hyphaeY, cap, tubes);

        // 3. Thick Plump Domed Bolete Cushion Cap at the Summit w/ Honeycomb Sponge-Tube Underside!
        int capBaseY = groundY + height;
        double centerOff = this.mega ? 0.5D : 0.0D;
        double mainRad = this.mega ? 4.3D : 3.3D;

        // Layer capBaseY - 1: Thick Olive-Gold Honeycomb Sponge-Tube Layer tucked underneath
        int bound = this.mega ? 5 : 4;
        for (int dx = -bound; dx <= bound + (this.mega ? 1 : 0); dx++) {
            for (int dz = -bound; dz <= bound + (this.mega ? 1 : 0); dz++) {
                if (dx >= 0 && dx < trunkSpan && dz >= 0 && dz < trunkSpan) {
                    continue;
                }
                double distSq = Math.pow(dx - centerOff, 2) + Math.pow(dz - centerOff, 2);
                if (distSq <= Math.pow(mainRad - 0.35D, 2)) {
                    setSoftSafe(level, center, cursor, tx + dx, capBaseY - 1, tz + dz, tubes);
                }
            }
        }

        // Layers capBaseY & capBaseY + 1: Plump Thick Bolete Cushion Sidewalls (2 blocks thick vertically!)
        for (int layer = 0; layer <= 1; layer++) {
            double rSq = Math.pow(mainRad - (layer == 1 ? 0.15D : 0.0D), 2);
            double innerSq = Math.pow(Math.max(1.2D, mainRad - 1.35D), 2);
            for (int dx = -bound; dx <= bound + (this.mega ? 1 : 0); dx++) {
                for (int dz = -bound; dz <= bound + (this.mega ? 1 : 0); dz++) {
                    double distSq = Math.pow(dx - centerOff, 2) + Math.pow(dz - centerOff, 2);
                    if (distSq <= rSq) {
                        setSoftSafe(level, center, cursor, tx + dx, capBaseY + layer, tz + dz, distSq >= innerSq ? cap : flesh);
                    }
                }
            }
        }

        // Layer capBaseY + 2: Stepped Rounded Upper Cushion Shoulder
        double shoulderSq = Math.pow(mainRad - 0.95D, 2);
        for (int dx = -bound; dx <= bound + (this.mega ? 1 : 0); dx++) {
            for (int dz = -bound; dz <= bound + (this.mega ? 1 : 0); dz++) {
                double distSq = Math.pow(dx - centerOff, 2) + Math.pow(dz - centerOff, 2);
                if (distSq <= shoulderSq) {
                    setSoftSafe(level, center, cursor, tx + dx, capBaseY + 2, tz + dz, cap);
                }
            }
        }

        // Layer capBaseY + 3: Crown Dome Top
        double crownSq = Math.pow(Math.max(1.3D, mainRad - 1.95D), 2);
        for (int dx = -bound; dx <= bound + (this.mega ? 1 : 0); dx++) {
            for (int dz = -bound; dz <= bound + (this.mega ? 1 : 0); dz++) {
                double distSq = Math.pow(dx - centerOff, 2) + Math.pow(dz - centerOff, 2);
                if (distSq <= crownSq) {
                    setSoftSafe(level, center, cursor, tx + dx, capBaseY + 3, tz + dz, cap);
                }
            }
        }

        return true;
    }

    private static void placeSideShelfBolete(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                             int tx, int y, int tz, int trunkSpan, Direction dir, int shelfRad,
                                             BlockState hyphae, BlockState cap, BlockState tubes) {
        int reach = shelfRad + 2;
        int sx = tx + (dir.getStepX() > 0 ? (trunkSpan - 1) : 0) + dir.getStepX() * reach;
        int sz = tz + (dir.getStepZ() > 0 ? (trunkSpan - 1) : 0) + dir.getStepZ() * reach;

        // Woody bracket support arm
        setBlockSafe(level, center, cursor,
                tx + (dir.getStepX() > 0 ? trunkSpan : dir.getStepX()), y - 1,
                tz + (dir.getStepZ() > 0 ? trunkSpan : dir.getStepZ()), hyphae);

        for (int dx = -shelfRad; dx <= shelfRad + 1; dx++) {
            for (int dz = -shelfRad; dz <= shelfRad + 1; dz++) {
                if ((dx == -shelfRad || dx == shelfRad + 1) && (dz == -shelfRad || dz == shelfRad + 1) && shelfRad >= 2) {
                    continue;
                }
                setSoftSafe(level, center, cursor, sx + dx, y, sz + dz, cap);
                if (dx >= -shelfRad + 1 && dx <= shelfRad && dz >= -shelfRad + 1 && dz <= shelfRad) {
                    setSoftSafe(level, center, cursor, sx + dx, y - 1, sz + dz, tubes);
                    setSoftSafe(level, center, cursor, sx + dx, y + 1, sz + dz, cap);
                }
            }
        }
    }

    private static boolean isReplaceable(BlockState state) {
        return PonderosaSpireAmberPineFeature.isReplaceableForTree(state)
                || (ModBlocks.OCHRE_BOLETE_MUSHROOM.isBound() && state.is(ModBlocks.OCHRE_BOLETE_MUSHROOM.get()));
    }

    private static void setBlockSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                     int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            level.setBlock(cursor, state, 2);
        }
    }

    private static void setSoftSafe(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                    int x, int y, int z, BlockState state) {
        if (PonderosaSpireAmberPineFeature.canWrite(level, center, x, y, z)) {
            cursor.set(x, y, z);
            if (isReplaceable(level.getBlockState(cursor))) {
                level.setBlock(cursor, state, 2);
            }
        }
    }
}
