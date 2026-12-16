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
 * Biome #40 Feature #6: Hollow Blight-Thorn Stump ({@code blighted_orchard_hollow_stump}).
 * Ancient 3x3 hollowed orchard tree stump filled with {@code rotten_peat}, {@code soot_veil_blight_cap},
 * and {@code blight_fungal_shelf_cap} brackets over a {@code blighted_bark_mulch} apron.
 */
public class HollowBlightThornStumpFeature extends Feature<NoneFeatureConfiguration> {

    public HollowBlightThornStumpFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int gy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 8);
        if (gy == Integer.MIN_VALUE) {
            return false;
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int sy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox + dx, gy, oz + dz, 2, 2);
                if (sy == Integer.MIN_VALUE || Math.abs(sy - gy) > 1) {
                    return false;
                }
            }
        }

        BlockState logY = Biome40FeatureHelper.blightThornLog(Direction.Axis.Y);
        BlockState woodY = Biome40FeatureHelper.blightThornWood(Direction.Axis.Y);
        BlockState peat = Biome40FeatureHelper.rottenPeat();
        BlockState mulch = Biome40FeatureHelper.blightedBarkMulch();
        BlockState blightCap = Biome40FeatureHelper.sootVeilBlightCap();
        BlockState fungalBlock = Biome40FeatureHelper.blightFungalCapBlock();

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

        Biome40FeatureHelper.safeSetBlock(level, center, cursor, ox, gy, oz, peat);
        Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox, gy + 1, oz, peat);
        Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox, gy + 2, oz, blightCap);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                int h = (Math.abs(dx) + Math.abs(dz) == 1) ? (2 + random.nextInt(2)) : (1 + random.nextInt(2));
                for (int y = 1; y <= h; y++) {
                    Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox + dx, gy + y, oz + dz, y == h ? woodY : logY);
                }
                if (h >= 2 && random.nextInt(5) == 0) {
                    Biome40FeatureHelper.safeSetSoft(level, center, cursor, ox + dx, gy + h + 1, oz + dz, fungalBlock);
                }
            }
        }

        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (random.nextBoolean()) {
                Biome40FeatureHelper.tryAttachShelfCap(level, center, cursor, ox + d.getStepX(), gy + 1, oz + d.getStepZ(), d);
            }
        }
        return true;
    }
}
