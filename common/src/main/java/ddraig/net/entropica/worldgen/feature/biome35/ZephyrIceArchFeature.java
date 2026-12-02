package ddraig.net.entropica.worldgen.feature.biome35;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #35 Feature #5: Natural Zephyr-Ice &amp; Calcite Arch ({@code aura_alpine_zephyr_ice_arch}).
 * Wind-sculpted full-cube arch of Zephyr Ice, Calcite, Diorite, and Aegis-Plated Stone abutments,
 * draped underneath with mixed-growth {@code zephyr_ribbon_vine_plant} + {@code zephyr_ribbon_vine} strands!
 */
public class ZephyrIceArchFeature extends Feature<NoneFeatureConfiguration> {

    public ZephyrIceArchFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int halfSpan = 4;
        if (!AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !AuraAlpineFeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int leftX = ox + (alongX ? -halfSpan : 0);
        int leftZ = oz + (alongX ? 0 : -halfSpan);
        int rightX = ox + (alongX ? halfSpan : 0);
        int rightZ = oz + (alongX ? 0 : halfSpan);

        int gyL = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, leftX, origin.getY(), leftZ, 5, 7);
        int gyR = AuraAlpineFeatureHelper.findGroundYNear(level, center, cursor, rightX, origin.getY(), rightZ, 5, 7);
        if (gyL == Integer.MIN_VALUE || gyR == Integer.MIN_VALUE || Math.abs(gyL - gyR) > 4) {
            return false;
        }

        int baseY = Math.min(gyL, gyR);
        if (baseY + 9 >= level.getMaxY() - 2) {
            return false;
        }

        BlockState zephyrIce = AuraAlpineFeatureHelper.zephyrIce();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState aegisStone = AuraAlpineFeatureHelper.aegisPlatedStone();

        int archH = 6;
        for (int s = -halfSpan; s <= halfSpan; s++) {
            double u = s / (double) halfSpan;
            int topDy = archH - (int) Math.round(u * u * 2.0D);
            int openTopDy = (Math.abs(s) <= 2) ? (archH - 2 - (Math.abs(s) == 2 ? 1 : 0)) : 0;

            for (int w = -1; w <= 1; w++) {
                if (Math.abs(w) == 1 && Math.abs(s) == 0 && random.nextBoolean()) {
                    continue;
                }
                int x = ox + (alongX ? s : w);
                int z = oz + (alongX ? w : s);

                if (Math.abs(s) >= 3) {
                    AuraAlpineFeatureHelper.fillFoundationDown(level, center, cursor, x, baseY, z, diorite, aegisStone, 5);
                }
                for (int dy = Math.max(1, openTopDy + 1); dy <= topDy; dy++) {
                    BlockState archBlock;
                    if (dy >= topDy - 1 && Math.abs(s) <= 2) {
                        archBlock = zephyrIce;
                    } else if (((dy + s) & 1) == 0) {
                        archBlock = calcite;
                    } else {
                        archBlock = (Math.abs(s) >= 3 && dy <= 2) ? aegisStone : zephyrIce;
                    }
                    AuraAlpineFeatureHelper.safeSetBlock(level, center, cursor, x, baseY + dy, z, archBlock);
                }

                // Drape mixed-growth Zephyr Ribbon-Vine strands from the arch soffit
                if (openTopDy >= 2 && (w == 0 || random.nextFloat() < 0.35F)) {
                    AuraAlpineFeatureHelper.tryHangZephyrRibbonVine(
                            level, center, cursor, random, x, baseY + openTopDy, z, 1 + random.nextInt(3));
                }
            }
        }
        return true;
    }
}
