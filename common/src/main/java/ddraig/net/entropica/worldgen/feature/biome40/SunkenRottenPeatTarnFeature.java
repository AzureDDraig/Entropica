package ddraig.net.entropica.worldgen.feature.biome40;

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
 * Biome #40 Feature #8: Sunken Rotten-Peat Tarn ({@code blighted_orchard_rotten_peat_tarn}).
 * Watertight 1-block-deep orchard spring pool rimmed by {@code rotten_peat}, {@code blighted_bark_mulch},
 * {@code Blocks.MUD}, and {@code Blocks.MOSSY_COBBLESTONE} (zero {@code necrotic_soil}, zero leaks!).
 */
public class SunkenRottenPeatTarnFeature extends Feature<NoneFeatureConfiguration> {

    public SunkenRottenPeatTarnFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome40FeatureHelper.isWithinWriteWindow(center, ox - 4, oz - 4)
                || !Biome40FeatureHelper.isWithinWriteWindow(center, ox + 4, oz + 4)) {
            return false;
        }

        int anchorY = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (anchorY == Integer.MIN_VALUE || anchorY <= level.getMinY() + 5 || anchorY >= level.getMaxY() - 5) {
            return false;
        }

        int waterY = anchorY;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int gy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, anchorY, oz + dz, 2, 3);
                if (gy == Integer.MIN_VALUE || Math.abs(gy - anchorY) > 2) {
                    return false;
                }
                waterY = Math.min(waterY, gy);
            }
        }
        if (waterY <= level.getMinY() + 5) {
            return false;
        }

        BlockState peat = Biome40FeatureHelper.rottenPeat();
        BlockState mulch = Biome40FeatureHelper.blightedBarkMulch();
        BlockState mud = Blocks.MUD.defaultBlockState();
        BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState bell = Biome40FeatureHelper.blightBlossomBell();
        BlockState sootCap = Biome40FeatureHelper.sootVeilBlightCap();

        // Pass 1: Build solid watertight collar at waterY around inner 3x3 (-1..+1) pool
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int wx = ox + dx;
                int wz = oz + dz;
                boolean innerPool = (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) && !(Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextBoolean());
                if (innerPool) {
                    Biome40FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 1, wz, random.nextBoolean() ? peat : mud);
                    Biome40FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY - 2, wz, dirt);
                    Biome40FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY, wz, water);
                    for (int cy = 1; cy <= 3; cy++) {
                        Biome40FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + cy, wz, air);
                    }
                } else {
                    BlockState rimMat = switch (random.nextInt(4)) {
                        case 0 -> peat;
                        case 1 -> mulch;
                        case 2 -> mud;
                        default -> mossyCobble;
                    };
                    Biome40FeatureHelper.fillFoundationDown(level, center, cursor, wx, waterY, wz, dirt, rimMat, 4);
                    for (int cy = 1; cy <= 2; cy++) {
                        Biome40FeatureHelper.safeSetBlock(level, center, cursor, wx, waterY + cy, wz, air);
                    }
                    if (rimMat != mossyCobble && random.nextInt(3) == 0) {
                        Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, waterY + 1, wz, random.nextBoolean() ? bell : sootCap);
                    }
                }
            }
        }
        return true;
    }
}
