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
 * Biome #40 Feature #7: Fallen Blight-Thorn Nurse-Log ({@code blighted_orchard_fallen_nurse_log}).
 * Horizontal felled {@code blight_thorn_log} resting on {@code blighted_bark_mulch} and sprouting
 * {@code blight_fungal_cap_block}s, {@code blight_fungal_shelf_cap}s, and {@code blight_blossom_bell}s.
 */
public class FallenBlightThornNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenBlightThornNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        ChunkPos center = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        boolean alongX = random.nextBoolean();
        int len = 5 + random.nextInt(3);
        int start = -(len / 2);
        int ox = origin.getX();
        int oz = origin.getZ();

        int anchorY = Biome40FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 8);
        if (anchorY == Integer.MIN_VALUE) {
            return false;
        }
        for (int i = start; i < start + len; i++) {
            int wx = ox + (alongX ? i : 0);
            int wz = oz + (alongX ? 0 : i);
            int gy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, wx, anchorY, wz, 2, 2);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - anchorY) > 1) {
                return false;
            }
        }

        BlockState logAxis = Biome40FeatureHelper.blightThornLog(alongX ? Direction.Axis.X : Direction.Axis.Z);
        BlockState strippedAxis = Biome40FeatureHelper.strippedBlightThornLog(alongX ? Direction.Axis.X : Direction.Axis.Z);
        BlockState mulch = Biome40FeatureHelper.blightedBarkMulch();
        BlockState fungalCap = Biome40FeatureHelper.blightFungalCapBlock();
        BlockState bell = Biome40FeatureHelper.blightBlossomBell();
        BlockState sootCap = Biome40FeatureHelper.sootVeilBlightCap();

        for (int i = start; i < start + len; i++) {
            if (i == start + 1 && random.nextInt(3) == 0) {
                continue; // natural rot gap
            }
            int wx = ox + (alongX ? i : 0);
            int wz = oz + (alongX ? 0 : i);
            int gy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, wx, anchorY, wz, 2, 2);
            Biome40FeatureHelper.safeSetBlock(level, center, cursor, wx, gy, wz, mulch);
            Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, gy + 1, wz, (i == start + len - 1) ? strippedAxis : logAxis);

            if (i == 0) {
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, gy + 2, wz, fungalCap);
            } else if (random.nextInt(3) == 0) {
                Biome40FeatureHelper.safeSetSoft(level, center, cursor, wx, gy + 2, wz, sootCap);
            }

            Direction side = alongX ? (random.nextBoolean() ? Direction.NORTH : Direction.SOUTH)
                    : (random.nextBoolean() ? Direction.WEST : Direction.EAST);
            if (random.nextBoolean()) {
                Biome40FeatureHelper.tryAttachShelfCap(level, center, cursor, wx, gy + 1, wz, side);
            } else {
                int sx = wx + side.getStepX();
                int sz = wz + side.getStepZ();
                int sgy = Biome40FeatureHelper.findGroundYNear(level, center, cursor, sx, gy, sz, 1, 2);
                if (sgy != Integer.MIN_VALUE) {
                    Biome40FeatureHelper.safeSetBlock(level, center, cursor, sx, sgy, sz, mulch);
                    Biome40FeatureHelper.safeSetSoft(level, center, cursor, sx, sgy + 1, sz, bell);
                }
            }
        }
        return true;
    }
}
