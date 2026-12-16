package ddraig.net.entropica.worldgen.feature.biome40;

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
 * Biome #40 Feature #3: Rare Echo-Bearing Blight-Thorn Orchard Tree ({@code blighted_orchard_echo_hawthorn}).
 * Builds a gnarled pruned {@code blight_thorn} orchard tree over a {@code blighted_bark_mulch} root ring
 * with 1 guaranteed hanging {@code materia_echo_fruit} beneath an open canopy bough.
 */
public class EchoBearingOrchardHawthornFeature extends Feature<NoneFeatureConfiguration> {

    public EchoBearingOrchardHawthornFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (Biome40FeatureHelper.isWithinWriteWindow(center, ox, oz) && origin.getY() > level.getMinY() + 2) {
            cursor.set(ox, origin.getY() - 1, oz);
            if (Biome40FeatureHelper.isLogOrStructure(level.getBlockState(cursor))) {
                return false;
            }
        }
        int gy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 3, 6);
        if (gy == Integer.MIN_VALUE || gy + 11 >= level.getMaxY() - 2) {
            return false;
        }
        cursor.set(ox, gy, oz);
        if (!Biome40FeatureHelper.isOrchardFloraSoil(level.getBlockState(cursor))
                || ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature
                        .hasWorldgenTreeConflictOverhead(level, center, cursor, ox, gy, oz)) {
            return false;
        }

        BlockState logY = Biome40FeatureHelper.blightThornLog(Direction.Axis.Y);
        BlockState woodY = Biome40FeatureHelper.blightThornWood(Direction.Axis.Y);
        BlockState leaves = Biome40FeatureHelper.blightThornLeaves();
        BlockState mulch = Biome40FeatureHelper.blightedBarkMulch();

        // Mulch basin under the pruned fruit tree
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz <= 5) {
                    int my = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, gy, oz + dz, 2, 2);
                    if (my != Integer.MIN_VALUE) {
                        Biome40FeatureHelper.safeSetBlock(level, center, cursor, ox + dx, my, oz + dz, mulch);
                    }
                }
            }
        }

        int trunkH = 5 + random.nextInt(2);
        for (int y = 1; y <= trunkH; y++) {
            Biome40FeatureHelper.safeSetBlock(level, center, cursor, ox, gy + y, oz, logY);
        }
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (random.nextBoolean()) {
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox + d.getStepX(), gy + 1, oz + d.getStepZ(), woodY);
            }
        }
        if (random.nextBoolean()) {
            Biome40FeatureHelper.tryAttachShelfCap(level, center, cursor, ox, gy + 2, oz, Direction.Plane.HORIZONTAL.getRandomDirection(random));
        }

        // Open orchard crown pads so hanging fruit has clear air underneath
        int crownY = gy + trunkH;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int bx = ox + d.getStepX() * 2;
            int bz = oz + d.getStepZ() * 2;
            Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox + d.getStepX(), crownY - 1, oz + d.getStepZ(), woodY);
            Biome40FeatureHelper.safeSetSoft(level, center, cursor, bx, crownY, bz, woodY);
            for (int lx = -1; lx <= 1; lx++) {
                for (int lz = -1; lz <= 1; lz++) {
                    Biome40FeatureHelper.safeSetSoft(level, center, cursor, bx + lx, crownY + 1, bz + lz, leaves);
                }
            }
        }
        for (int lx = -2; lx <= 2; lx++) {
            for (int lz = -2; lz <= 2; lz++) {
                if (Math.abs(lx) == 2 && Math.abs(lz) == 2) continue;
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox + lx, crownY + 1, oz + lz, leaves);
                if (Math.abs(lx) <= 1 && Math.abs(lz) <= 1) {
                    Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox + lx, crownY + 2, oz + lz, leaves);
                }
            }
        }

        // Guarantee 1 rare hanging Materia-Echo Fruit beneath an open outer bough
        BlockState echoFruit = Biome40FeatureHelper.echoFruitState(1 + random.nextInt(2));
        if (!echoFruit.isAir()) {
            Direction fruitDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            int fx = ox + fruitDir.getStepX() * 2;
            int fz = oz + fruitDir.getStepZ() * 2;
            cursor.set(fx, crownY + 1, fz);
            if (Biome40FeatureHelper.isLeaves(level.getBlockState(cursor))) {
                cursor.set(fx, crownY, fz);
                // Place on adjacent leaf underside where air is completely open
                int sideX = fx + fruitDir.getClockWise().getStepX();
                int sideZ = fz + fruitDir.getClockWise().getStepZ();
                cursor.set(sideX, crownY + 1, sideZ);
                if (Biome40FeatureHelper.isLeaves(level.getBlockState(cursor))) {
                    cursor.set(sideX, crownY, sideZ);
                    if (level.getBlockState(cursor).isAir()) {
                        Biome40FeatureHelper.safeSetBlock(level, center, cursor, sideX, crownY, sideZ, echoFruit);
                    }
                }
            }
        }
        return true;
    }
}
