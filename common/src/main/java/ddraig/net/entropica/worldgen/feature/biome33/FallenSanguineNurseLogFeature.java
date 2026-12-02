package ddraig.net.entropica.worldgen.feature.biome33;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #33 Feature #8: Fallen Iron-Bark Sanguine Nurse-Log ({@code blood_stone_ridges_fallen_nurse_log}).
 * Horizontal Sanguine Red-Pine full-cube log on Crimson Ridge-Moss sprouting Sanguine Fungal Shelf-Caps &amp; flora.
 */
public class FallenSanguineNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenSanguineNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int baseGy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (baseGy == Integer.MIN_VALUE) {
            return false;
        }
        if (!BloodStoneFeatureHelper.isWithinWriteWindow(center, ox - 5, oz - 5)
                || !BloodStoneFeatureHelper.isWithinWriteWindow(center, ox + 5, oz + 5)) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        int halfLen = 2 + random.nextInt(2); // 5..7 blocks long
        BlockState sStone = BloodStoneFeatureHelper.sanguineStone();
        BlockState moss = BloodStoneFeatureHelper.crimsonRidgeMoss();
        BlockState log = BloodStoneFeatureHelper.sanguinePineLog(alongX ? Direction.Axis.X : Direction.Axis.Z);
        BlockState shelfBase = BloodStoneFeatureHelper.resolveBlock("sanguine_fungal_shelf_cap", Blocks.AIR).defaultBlockState();

        for (int s = -halfLen; s <= halfLen; s++) {
            int x = ox + (alongX ? s : 0);
            int z = oz + (alongX ? 0 : s);
            int gy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, x, baseGy, z, 2, 3);
            if (gy == Integer.MIN_VALUE || Math.abs(gy - baseGy) > 2) continue;

            BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, x, baseY(baseGy, gy), z, sStone, moss, 3);
            int logY = baseY(baseGy, gy) + 1;
            BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, x, logY, z, log);

            // Side moss + Sanguine Fungal Shelf-Caps & ferns
            for (int side : new int[]{-1, 1}) {
                int sx = x + (alongX ? 0 : side);
                int sz = z + (alongX ? side : 0);
                int sgy = BloodStoneFeatureHelper.findGroundYNear(level, center, cursor, sx, baseGy, sz, 2, 3);
                if (sgy != Integer.MIN_VALUE) {
                    BloodStoneFeatureHelper.fillFoundationDown(level, center, cursor, sx, sgy, sz, sStone, moss, 3);
                }
                if (!shelfBase.isAir() && sgy != Integer.MIN_VALUE && sgy < logY && random.nextFloat() < 0.35F) {
                    Direction facing = alongX ? (side > 0 ? Direction.SOUTH : Direction.NORTH)
                            : (side > 0 ? Direction.EAST : Direction.WEST);
                    BlockState sh = shelfBase.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                            ? shelfBase.setValue(BlockStateProperties.HORIZONTAL_FACING, facing)
                            : shelfBase;
                    cursor.set(sx, logY, sz);
                    if (level.getBlockState(cursor).isAir()) {
                        BloodStoneFeatureHelper.safeSetBlock(level, center, cursor, sx, logY, sz, sh);
                    }
                } else if (sgy != Integer.MIN_VALUE && random.nextFloat() < 0.45F) {
                    BloodStoneFeatureHelper.tryPlaceFlora(level, center, cursor, sx, sgy + 1, sz,
                            random.nextBoolean() ? "crimson_vein_fern" : "blood_root_succulent");
                }
            }
        }
        return true;
    }

    private static int baseY(int baseGy, int gy) {
        return Math.min(baseGy + 1, Math.max(baseGy - 1, gy));
    }
}
