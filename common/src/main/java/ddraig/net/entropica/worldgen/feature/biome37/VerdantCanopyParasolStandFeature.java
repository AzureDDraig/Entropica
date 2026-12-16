package ddraig.net.entropica.worldgen.feature.biome37;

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
 * Biome #37 Feature #2: Verdant Canopy Parasol Stand ({@code mossy_meadow_verdant_canopy_parasol_stand}).
 * Grows a towering 12-15 block 3-tier {@code verdant_parasol_stem} giant mushroom with three stacked
 * viridian {@code verdant_parasol_cap_block} umbrella decks and glowing {@code verdant_parasol_gill_block}
 * undersides tucked beneath each rim.
 */
public class VerdantCanopyParasolStandFeature extends Feature<NoneFeatureConfiguration> {

    public VerdantCanopyParasolStandFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome37FeatureHelper.isWithinWriteWindow(center, ox - 7, oz - 7)
                || !Biome37FeatureHelper.isWithinWriteWindow(center, ox + 7, oz + 7)) {
            return false;
        }

        int groundY = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (groundY == Integer.MIN_VALUE) {
            return false;
        }

        int totalHeight = 12 + random.nextInt(4); // 12..15 block 3-tier giant mushroom
        if (groundY + totalHeight + 2 >= level.getMaxY() - 2) {
            return false;
        }

        for (int dy = 1; dy <= totalHeight + 1; dy++) {
            cursor.set(ox, groundY + dy, oz);
            if (!Biome37FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState overgrown = Biome37FeatureHelper.overgrownStone();
        BlockState vitaeMoss = Biome37FeatureHelper.vitaeMoss();
        BlockState vanillaMoss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState stemY = Biome37FeatureHelper.verdantParasolStem(Direction.Axis.Y);
        BlockState cap = Biome37FeatureHelper.verdantParasolCapBlock();
        BlockState gill = Biome37FeatureHelper.verdantParasolGillBlock();

        // Mossy fungal base collar
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5) {
                    continue;
                }
                int ry = Biome37FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, groundY, oz + dz, 2, 3);
                if (ry != Integer.MIN_VALUE && Math.abs(ry - groundY) <= 2) {
                    BlockState topMat = (dx == 0 && dz == 0)
                            ? overgrown
                            : (random.nextInt(3) == 0 ? vanillaMoss : vitaeMoss);
                    Biome37FeatureHelper.fillFoundationDown(level, center, cursor, ox + dx, ry, oz + dz, overgrown, topMat, 3);
                }
            }
        }

        // Flared stem buttress roots at groundY + 1
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (random.nextInt(3) != 0) {
                Biome37FeatureHelper.safeSetSoft(level, center, cursor,
                        ox + dir.getStepX(), groundY + 1, oz + dir.getStepZ(), stemY);
            }
        }

        // Towering central parasol stem (12-15 blocks tall)
        for (int dy = 0; dy < totalHeight; dy++) {
            Biome37FeatureHelper.safeSetBlock(level, center, cursor, ox, groundY + dy, oz, stemY);
        }

        // Three stacked viridian umbrella decks with glowing gill rings tucked underneath each rim
        int tier1Y = groundY + 5;
        int tier2Y = groundY + Math.max(8, totalHeight - 4);
        int tier3Y = groundY + totalHeight;

        placeParasolDeck(level, center, cursor, ox, tier1Y, oz, 4, false, cap, gill);
        placeParasolDeck(level, center, cursor, ox, tier2Y, oz, 3, false, cap, gill);
        placeParasolDeck(level, center, cursor, ox, tier3Y, oz, 2, true, cap, gill);

        // Sparse juvenile verdant_parasol_mushroom at base
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int fx = ox + dir.getStepX() * 2;
            int fz = oz + dir.getStepZ() * 2;
            int fy = Biome37FeatureHelper.findGroundYNear(level, center, cursor, fx, groundY, fz, 2, 2);
            if (fy != Integer.MIN_VALUE) {
                Biome37FeatureHelper.tryPlaceMeadowFlora(level, center, cursor, random, fx, fy + 1, fz,
                        "verdant_parasol_mushroom");
            }
        }

        return true;
    }

    private static void placeParasolDeck(WorldGenLevel level, ChunkPos center, BlockPos.MutableBlockPos cursor,
                                         int cx, int rimY, int cz, int radius, boolean isApex,
                                         BlockState cap, BlockState gill) {
        double outerSq = (radius + 0.25D) * (radius + 0.25D);
        double innerDomeSq = Math.max(1.5D, (radius - 0.85D) * (radius - 0.85D));
        double gillMaxSq = Math.max(1.5D, (radius - 0.65D) * (radius - 0.65D));

        // Upper central dome cushion (rimY + 1)
        for (int dx = -radius + 1; dx <= radius - 1; dx++) {
            for (int dz = -radius + 1; dz <= radius - 1; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq <= innerDomeSq) {
                    if (!isApex && dx == 0 && dz == 0) {
                        continue;
                    }
                    Biome37FeatureHelper.safeSetSoft(level, center, cursor, cx + dx, rimY + 1, cz + dz, cap);
                }
            }
        }

        // Main umbrella rim skirt (rimY)
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > outerSq) {
                    continue;
                }
                if (dx == 0 && dz == 0) {
                    if (isApex) {
                        Biome37FeatureHelper.safeSetBlock(level, center, cursor, cx, rimY, cz, cap);
                    }
                    continue;
                }
                boolean outerSkirt = distSq > innerDomeSq * 0.65D;
                BlockState deckBlock = outerSkirt ? cap : gill;
                if (Biome37FeatureHelper.isBoughClearOfSlope(level, cursor, cx + dx, rimY, cz + dz)) {
                    Biome37FeatureHelper.safeSetSoft(level, center, cursor, cx + dx, rimY, cz + dz, deckBlock);
                }
            }
        }

        // Glowing verdant_parasol_gill_block ribs tucked cleanly underneath the umbrella rim (rimY - 1)
        for (int dx = -radius + 1; dx <= radius - 1; dx++) {
            for (int dz = -radius + 1; dz <= radius - 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                double distSq = dx * dx + dz * dz;
                boolean radialRib = (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz));
                if (distSq <= gillMaxSq && (distSq <= 2.2D || radialRib)) {
                    if (Biome37FeatureHelper.isBoughClearOfSlope(level, cursor, cx + dx, rimY - 1, cz + dz)) {
                        Biome37FeatureHelper.safeSetSoft(level, center, cursor, cx + dx, rimY - 1, cz + dz, gill);
                    }
                }
            }
        }
    }
}
