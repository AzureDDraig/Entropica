package ddraig.net.entropica.worldgen.feature.biome50;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #50 Feature #3 (Tree B — {@code L1 Astral Wood}): Nebula Weeping Dome-Willow
 * ({@code astral_grove_nebula_dome_willow}).
 * <p>
 * Strictly spawns on natural ground (never on leaves or other trees), builds a buttressed
 * {@code L1 Astral Wood} star-sap indigo trunk and radiating collar boughs crowned by a wide
 * weeping dome of translucent silver-periwinkle {@code Astral Wood Leaves} ({@code Light 4}),
 * draped with {@code Star-Dew Beard-Moss} and {@code Astral-Veil Willow Vines}.
 */
public class AstralGroveNebulaDomeWillowFeature extends Feature<NoneFeatureConfiguration> {

    public AstralGroveNebulaDomeWillowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AstralGroveNebulaDomeWillowFeature() {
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
        BlockPos groundPos = new BlockPos(origin.getX(), gy, origin.getZ());
        int trunkH = 7 + random.nextInt(3); // 7..9
        if (!Biome50FeatureHelper.hasClearTreeSpace(level, groundPos, 3, trunkH + 3)) {
            return false;
        }

        BlockState logY = Biome50FeatureHelper.astralWoodLog(Direction.Axis.Y);
        BlockState barkY = Biome50FeatureHelper.astralWoodAllBark(Direction.Axis.Y);
        BlockState coreY = Biome50FeatureHelper.strippedAstralWoodLog(Direction.Axis.Y);
        BlockState leaves = Biome50FeatureHelper.astralWoodLeaves();

        // 1. Grounded root buttresses (sunken down to ground level so roots never dangle in midair!)
        Biome50FeatureHelper.safeSetBlock(level, center, groundPos, Biome50FeatureHelper.starlitLoam());
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos rootPos = groundPos.relative(dir);
            int rgy = Biome50FeatureHelper.findGroveGroundY(level, rootPos.getX(), rootPos.getZ());
            int minFill = (rgy == Integer.MIN_VALUE) ? gy - 1 : Math.max(gy - 3, rgy);
            for (int y = minFill; y <= gy + 1 + (random.nextInt(3) == 0 ? 1 : 0); y++) {
                Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(rootPos.getX(), y, rootPos.getZ()), barkY);
            }
            if (random.nextBoolean() && level.getBlockState(new BlockPos(rootPos.getX(), gy + 2, rootPos.getZ())).isAir()) {
                Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(rootPos.getX(), gy + 1, rootPos.getZ()),
                        Biome50FeatureHelper.auroralFeatherMoss());
            }
        }

        // 2. Central L1 Astral Wood trunk with glowing frosted periwinkle heartwood core crown
        for (int dy = 1; dy <= trunkH; dy++) {
            Biome50FeatureHelper.safeSetBlock(level, center, groundPos.above(dy), dy == trunkH ? coreY : logY);
        }

        // 3. Radiating horizontal & diagonal boughs supporting the wide weeping dome
        int boughY = gy + trunkH - 1;
        for (int i = 0; i < 6; i++) {
            double ang = (i / 6.0D) * Math.PI * 2.0D + (random.nextDouble() - 0.5D) * 0.25D;
            double cos = Math.cos(ang);
            double sin = Math.sin(ang);
            Direction.Axis axis = Math.abs(cos) >= Math.abs(sin) ? Direction.Axis.X : Direction.Axis.Z;
            BlockState branchState = Biome50FeatureHelper.astralWoodLog(axis);
            for (int step = 1; step <= 3; step++) {
                int bx = groundPos.getX() + (int) Math.round(cos * step);
                int bz = groundPos.getZ() + (int) Math.round(sin * step);
                int by = boughY + (step >= 2 ? 1 : 0);
                Biome50FeatureHelper.safeSetBlock(level, center, new BlockPos(bx, by, bz), branchState);
            }
        }

        // 4. Translucent Silver-Periwinkle Weeping Dome Canopy + Outer Curtain Tendrils
        int domeCenterY = gy + trunkH;
        double radX = 4.6D + random.nextDouble() * 0.6D;
        double radZ = 4.6D + random.nextDouble() * 0.6D;

        for (int dy = -1; dy <= 3; dy++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    double nx = dx / radX;
                    double ny = (dy - 0.4D) / 2.6D;
                    double nz = dz / radZ;
                    double ellipsoid = nx * nx + ny * ny + nz * nz;
                    // Hollow out lower interior under the dome slightly so the glowing boughs stay visible!
                    double horiz = Math.hypot(nx, nz);
                    if (ellipsoid <= 1.02D && !(dy <= 0 && horiz < 0.45D)) {
                        BlockPos leafPos = new BlockPos(groundPos.getX() + dx, domeCenterY + dy, groundPos.getZ() + dz);
                        if (level.getBlockState(leafPos).isAir()) {
                            Biome50FeatureHelper.safeSetBlock(level, center, leafPos, leaves);
                        }
                    }
                }
            }
        }

        // 5. Weeping outer leaf curtains + Star-Dew Beard-Moss & Astral-Veil Willow Vines
        BlockState beardMoss = Biome50FeatureHelper.starDewBeardMoss();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double horiz = Math.hypot(dx / radX, dz / radZ);
                if (horiz < 0.72D || horiz > 1.04D) {
                    continue;
                }
                BlockPos rimPos = new BlockPos(groundPos.getX() + dx, domeCenterY - 1, groundPos.getZ() + dz);
                if (!level.getBlockState(rimPos).is(leaves.getBlock())) {
                    continue;
                }
                int dropLen = 1 + random.nextInt(3); // 1..3 weeping leaf curtain blocks
                BlockPos lowest = rimPos;
                for (int d = 1; d <= dropLen; d++) {
                    BlockPos cur = rimPos.below(d);
                    if (!level.getBlockState(cur).isAir() || cur.getY() <= gy + 2) {
                        break;
                    }
                    Biome50FeatureHelper.safeSetBlock(level, center, cur, leaves);
                    lowest = cur;
                }
                if (random.nextInt(3) == 0 && level.getBlockState(lowest.below()).isAir() && lowest.getY() > gy + 2) {
                    Biome50FeatureHelper.safeSetBlock(level, center, lowest.below(), beardMoss);
                }
            }
        }

        return true;
    }
}
