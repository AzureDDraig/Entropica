package ddraig.net.entropica.worldgen.feature.biome45;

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
 * Biome #45 Feature #3: Verdant Canopy-Parasol Giant Mushroom ({@code spore_orchard_verdant_parasol}).
 *
 * <p>Ground-only towering {@code 7-11} block giant mushroom with {@code verdant_parasol_stem},
 * {@code verdant_parasol_hyphae} root collar, layered {@code 5x5} / {@code 7x7}
 * {@code verdant_parasol_cap_block} umbrella dome with {@code verdant_parasol_pore_block} rim
 * accents, glowing {@code Light 10} {@code verdant_parasol_gill_block} under-cap ring, and
 * {@code 2-4} hanging {@code moss_curtain_vine} strands.
 */
public class SporeOrchardVerdantParasolFeature extends Feature<NoneFeatureConfiguration> {

    public SporeOrchardVerdantParasolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public SporeOrchardVerdantParasolFeature() {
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
        if (!Biome45FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome45FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int height = 7 + random.nextInt(5); // 7..11 blocks tall
        int groundY = Biome45FeatureHelper.findStrictTreeGroundY(level, center, cursor, ox, origin.getY(), oz, height);
        if (groundY == Integer.MIN_VALUE || groundY + height + 4 >= level.getMaxY() - 2) {
            return false;
        }

        cursor.set(ox, groundY, oz);
        if (!Biome45FeatureHelper.isStrictTreeNaturalGround(level.getBlockState(cursor))
                || Biome45FeatureHelper.hasOverheadCanopyOrTrunkConflict(level, center, cursor, ox, groundY, oz, height)) {
            return false;
        }

        for (int dy = 1; dy <= height + 1; dy++) {
            cursor.set(ox, groundY + dy, oz);
            if (!Biome45FeatureHelper.isDryReplaceable(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState stemY = Biome45FeatureHelper.verdantParasolStem(Direction.Axis.Y);
        BlockState hyphaeY = Biome45FeatureHelper.verdantParasolHyphae(Direction.Axis.Y);
        BlockState cap = Biome45FeatureHelper.verdantParasolCapBlock();
        BlockState pore = Biome45FeatureHelper.verdantParasolPoreBlock();
        BlockState gill = Biome45FeatureHelper.verdantParasolGillBlock();
        BlockState loam = Biome45FeatureHelper.mycelialTaigaLoam();
        BlockState vitaeMoss = Biome45FeatureHelper.vitaeMoss();
        BlockState overgrown = Biome45FeatureHelper.overgrownStone();

        // Anchor soil under central stalk
        Biome45FeatureHelper.fillFoundationDown(level, center, cursor, ox, groundY, oz, overgrown, loam, 3);

        // Flared verdant_parasol_hyphae root collar on cardinal faces
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rx = ox + dir.getStepX();
            int rz = oz + dir.getStepZ();
            int ry = Biome45FeatureHelper.findOrchardGroundYNear(level, center, cursor, rx, groundY, rz, 1, 2);
            if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 1) {
                Biome45FeatureHelper.fillFoundationDown(
                        level, center, cursor, rx, ry, rz, overgrown, random.nextBoolean() ? loam : vitaeMoss, 2);
                int collarH = (dir.getAxis() == Direction.Axis.X) ? 2 : (1 + random.nextInt(2));
                for (int dy = 1; dy <= collarH; dy++) {
                    Biome45FeatureHelper.safeSetSoft(level, center, cursor, rx, ry + dy, rz, hyphaeY);
                }
            }
        }

        // Towering central verdant_parasol_stem
        for (int dy = 1; dy <= height - 1; dy++) {
            Biome45FeatureHelper.safeSetBlock(level, center, cursor, ox, groundY + dy, oz, stemY);
        }

        int rimY = groundY + height - 1;
        boolean grandSevenBySeven = height >= 9;
        int radius = grandSevenBySeven ? 3 : 2; // 7x7 (radius 3) or 5x5 (radius 2)

        // 1. Glowing Light-10 verdant_parasol_gill_block under-cap ring at rimY - 1
        int gillSpan = Math.max(1, radius - 1);
        for (int dx = -gillSpan; dx <= gillSpan; dx++) {
            for (int dz = -gillSpan; dz <= gillSpan; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                if (grandSevenBySeven && Math.abs(dx) == gillSpan && Math.abs(dz) == gillSpan) {
                    continue;
                }
                Biome45FeatureHelper.safeSetSoft(level, center, cursor, ox + dx, rimY - 1, oz + dz, gill);
            }
        }

        // 2. Main 5x5 or 7x7 umbrella skirt at rimY with verdant_parasol_pore_block rim accents
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                if (Math.abs(dx) == radius && Math.abs(dz) == radius) {
                    continue; // rounded corners
                }
                boolean onOuterEdge = Math.abs(dx) == radius || Math.abs(dz) == radius;
                boolean poreAccent = onOuterEdge && ((dx == 0 || dz == 0) ? random.nextInt(3) == 0 : random.nextInt(4) == 0);
                boolean innerPoreCushion = !onOuterEdge && grandSevenBySeven && (Math.abs(dx) + Math.abs(dz) == 1);
                BlockState block = (poreAccent || innerPoreCushion) ? pore : cap;
                Biome45FeatureHelper.safeSetSoft(level, center, cursor, ox + dx, rimY, oz + dz, block);
            }
        }

        // 3. Layered upper umbrella dome at rimY + 1 (and apex crown for 7x7 parasols at rimY + 2)
        int domeSpan = radius - 1;
        for (int dx = -domeSpan; dx <= domeSpan; dx++) {
            for (int dz = -domeSpan; dz <= domeSpan; dz++) {
                if (grandSevenBySeven && Math.abs(dx) == domeSpan && Math.abs(dz) == domeSpan) {
                    continue;
                }
                BlockState domeBlock = (grandSevenBySeven && dx == 0 && dz == 0) ? pore : cap;
                Biome45FeatureHelper.safeSetSoft(level, center, cursor, ox + dx, rimY + 1, oz + dz, domeBlock);
            }
        }
        if (grandSevenBySeven) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                        continue;
                    }
                    Biome45FeatureHelper.safeSetSoft(level, center, cursor, ox + dx, rimY + 2, oz + dz, cap);
                }
            }
        }

        // 4. 2-4 hanging moss_curtain_vine strands (1-2 blocks long) dripping beneath the umbrella rim
        int targetVines = 2 + random.nextInt(3); // 2..4
        int placedVines = 0;
        for (int attempt = 0; attempt < 24 && placedVines < targetVines; attempt++) {
            int dx = random.nextInt(radius * 2 + 1) - radius;
            int dz = random.nextInt(radius * 2 + 1) - radius;
            if ((Math.abs(dx) != radius && Math.abs(dz) != radius)
                    || (Math.abs(dx) == radius && Math.abs(dz) == radius)) {
                continue;
            }
            if (Biome45FeatureHelper.tryHangMossCurtainStrand(
                    level, center, cursor, random, ox + dx, rimY, oz + dz, 1 + random.nextInt(2))) {
                placedVines++;
            }
        }

        // Deterministic cardinal rim fallback if needed so >= 2 strands always drape cleanly
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (placedVines >= 2) {
                break;
            }
            if (Biome45FeatureHelper.tryHangMossCurtainStrand(
                    level, center, cursor, random,
                    ox + dir.getStepX() * radius, rimY, oz + dir.getStepZ() * radius,
                    1 + random.nextInt(2))) {
                placedVines++;
            }
        }

        return true;
    }
}
