package ddraig.net.entropica.worldgen.feature.biome47;

import com.mojang.serialization.Codec;
import ddraig.net.entropica.worldgen.feature.biome46.Biome46FeatureHelper;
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
 * Biome #47 Feature #2: Ground-Rooted Ancient Amber-Wood Oak ({@code amber_glade_weeping_amber_oak}).
 * Strictly ground-rooted with full 7x7 overhead anti-stacking clearance scan so trees NEVER stack on other trees.
 */
public class AmberGladeWeepingAmberOakFeature extends Feature<NoneFeatureConfiguration> {

    public AmberGladeWeepingAmberOakFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public AmberGladeWeepingAmberOakFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int trunkHeight = 6 + random.nextInt(3);
        int groundY = Biome46FeatureHelper.findStrictTreeGroundY(
                level, center, cursor, origin.getX(), origin.getY(), origin.getZ(), trunkHeight + 4);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        int ox = origin.getX();
        int oz = origin.getZ();

        // Main vertical Amber-Wood trunk
        for (int dy = 1; dy <= trunkHeight; dy++) {
            BlockPos tp = new BlockPos(ox, groundY + dy, oz);
            Biome47FeatureHelper.setBlockSafe(level, center, tp, Biome47FeatureHelper.amberLog(Direction.Axis.Y));
            if (dy >= 2 && dy <= trunkHeight - 1 && random.nextInt(3) == 0) {
                Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                Biome47FeatureHelper.tryAttachGoldenLichen(level, center, tp, side);
            }
        }

        // Ground-hugging mossy root buttresses (only where directly supported by solid ground)
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextInt(100) < 70) {
                int rx = ox + dir.getStepX();
                int rz = oz + dir.getStepZ();
                int rgY = Biome47FeatureHelper.findGroundY(level, center, cursor, rx, groundY, rz);
                if (rgY != Integer.MIN_VALUE && Math.abs(rgY - groundY) <= 1) {
                    Biome47FeatureHelper.setBlockSafe(level, center, new BlockPos(rx, rgY + 1, rz),
                            random.nextInt(3) == 0 ? Biome47FeatureHelper.vitaeMossSlab() : Biome47FeatureHelper.amberLog(Direction.Axis.Y));
                }
            }
        }

        // Broad spreading oak boughs & warm honey-amber canopy
        int crownBaseY = groundY + trunkHeight - 1;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos bough1 = new BlockPos(ox + dir.getStepX(), crownBaseY, oz + dir.getStepZ());
            BlockPos bough2 = new BlockPos(ox + dir.getStepX() * 2, crownBaseY + 1, oz + dir.getStepZ() * 2);
            Direction.Axis axis = dir.getAxis();
            if (Biome46FeatureHelper.isDryReplaceable(level.getBlockState(bough1))) {
                Biome47FeatureHelper.setBlockSafe(level, center, bough1, Biome47FeatureHelper.amberLog(axis));
            }
            if (Biome46FeatureHelper.isDryReplaceable(level.getBlockState(bough2))) {
                Biome47FeatureHelper.setBlockSafe(level, center, bough2, Biome47FeatureHelper.amberLog(axis));
            }
        }

        for (int ly = 0; ly <= 3; ly++) {
            int radius = (ly == 1) ? 3 : (ly == 3 ? 1 : 2);
            int cy = crownBaseY + ly;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius && (ly == 3 || random.nextBoolean())) {
                        continue;
                    }
                    BlockPos lp = new BlockPos(ox + dx, cy, oz + dz);
                    BlockState existing = level.getBlockState(lp);
                    if (existing.isAir() || Biome46FeatureHelper.isDryReplaceable(existing)) {
                        Biome47FeatureHelper.setBlockSafe(level, center, lp, Biome47FeatureHelper.amberCanopyLeaf(random));
                    }
                }
            }
        }
        return true;
    }
}
