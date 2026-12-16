package ddraig.net.entropica.worldgen.feature.biome36;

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
 * Biome #36 Feature #9: Fallen Petrified Nurse Log ({@code cold_abyssal_chasm_fallen_petrified_nurse_log}).
 * Places a horizontal X- or Z-axis {@code Blocks.POLISHED_BASALT} and {@code barrow_pine_log} trunk
 * (5-7 blocks long) resting on an {@code abyssal_chasm_moss} bed with 1-2 {@code rime_cap_mushroom} sprouts.
 */
public class FallenPetrifiedNurseLogFeature extends Feature<NoneFeatureConfiguration> {

    public FallenPetrifiedNurseLogFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome36FeatureHelper.isWithinWriteWindow(center, ox - 6, oz - 6)
                || !Biome36FeatureHelper.isWithinWriteWindow(center, ox + 6, oz + 6)) {
            return false;
        }

        int baseFloorY = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, ox, origin.getY(), oz);
        if (baseFloorY == Integer.MIN_VALUE) {
            return false;
        }

        boolean alongX = random.nextBoolean();
        Direction.Axis axis = alongX ? Direction.Axis.X : Direction.Axis.Z;
        int len = 5 + random.nextInt(3); // 5..7 blocks long
        int start = -(len / 2);

        for (int i = 0; i < len; i++) {
            int s = start + i;
            int lx = ox + (alongX ? s : 0);
            int lz = oz + (alongX ? 0 : s);
            int fy = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, lx, baseFloorY, lz, 2, 3);
            if (fy == Integer.MIN_VALUE || Math.abs(fy - baseFloorY) > 2) {
                return false;
            }
            cursor.set(lx, baseFloorY + 1, lz);
            if (!Biome36FeatureHelper.isPassThroughDry(level.getBlockState(cursor))) {
                return false;
            }
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState chasmMoss = Biome36FeatureHelper.abyssalChasmMoss();
        BlockState barrowMoss = Biome36FeatureHelper.barrowMoss();
        BlockState polishedBasaltH = Biome36FeatureHelper.polishedBasalt(axis);
        BlockState barrowLogH = Biome36FeatureHelper.barrowPineLog(axis);

        int transitionIdx = 2 + random.nextInt(Math.max(2, len - 2));

        // Lay abyssal_chasm_moss bed beneath and beside the fallen nurse trunk, then set horizontal trunk
        for (int i = 0; i < len; i++) {
            int s = start + i;
            int lx = ox + (alongX ? s : 0);
            int lz = oz + (alongX ? 0 : s);

            Biome36FeatureHelper.fillFoundationDown(level, center, cursor, lx, baseFloorY, lz, slate, chasmMoss, 3);

            BlockState trunkSeg = (i < transitionIdx) ? polishedBasaltH : barrowLogH;
            Biome36FeatureHelper.safeSetBlock(level, center, cursor, lx, baseFloorY + 1, lz, trunkSeg);

            for (int side = -1; side <= 1; side += 2) {
                if (i == 1 || i == len - 2 || random.nextBoolean()) {
                    int mx = lx + (alongX ? 0 : side);
                    int mz = lz + (alongX ? side : 0);
                    int my = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, mx, baseFloorY, mz, 1, 2);
                    if (my != Integer.MIN_VALUE && Math.abs(my - baseFloorY) <= 1) {
                        BlockState mossCap = (i == 1 || i == len - 2) ? barrowMoss : chasmMoss;
                        Biome36FeatureHelper.fillFoundationDown(level, center, cursor, mx, my, mz, slate, mossCap, 2);
                    }
                }
            }
        }

        // Place 1-2 rime_cap_mushroom sprouts on the mossy nurse cushion hugging the fallen trunk
        int targetSprouts = 1 + random.nextInt(2); // 1..2
        int sproutsPlaced = 0;
        int[] candidateSteps = {start + 1, start + len - 2, start + len / 2};
        for (int s : candidateSteps) {
            if (sproutsPlaced >= targetSprouts) {
                break;
            }
            for (int side = -1; side <= 1; side += 2) {
                int sx = ox + (alongX ? s : side);
                int sz = oz + (alongX ? side : s);
                int sy = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, sx, baseFloorY, sz, 1, 2);
                if (sy != Integer.MIN_VALUE && Math.abs(sy - baseFloorY) <= 1) {
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, sx, sy, sz, barrowMoss);
                    if (Biome36FeatureHelper.tryPlaceCaveFloraDirect(level, center, cursor, sx, sy + 1, sz, "rime_cap_mushroom")) {
                        sproutsPlaced++;
                        break;
                    }
                }
            }
        }

        Biome36FeatureHelper.tryPlaceLichen(level, center, cursor,
                ox + (alongX ? start : 1), baseFloorY + 2, oz + (alongX ? 1 : start), Direction.DOWN);
        return true;
    }
}
