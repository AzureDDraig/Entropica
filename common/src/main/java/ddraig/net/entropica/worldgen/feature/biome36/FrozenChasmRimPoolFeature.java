package ddraig.net.entropica.worldgen.feature.biome36;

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
 * Biome #36 Feature #5: Frozen Chasm Rim Pool ({@code cold_abyssal_chasm_frozen_chasm_rim_pool}).
 * Sculpts an ice-rimmed subterranean {@code Blocks.WATER} pool inside a {@code Blocks.BLUE_ICE},
 * {@code Blocks.PACKED_ICE}, and {@code deep_sea_slate} basin with submerged waterlogged
 * {@code hadal_bell_anemone}.
 */
public class FrozenChasmRimPoolFeature extends Feature<NoneFeatureConfiguration> {

    public FrozenChasmRimPoolFeature(Codec<NoneFeatureConfiguration> codec) {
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
        if (!Biome36FeatureHelper.isWithinWriteWindow(center, ox - 7, oz - 7)
                || !Biome36FeatureHelper.isWithinWriteWindow(center, ox + 7, oz + 7)) {
            return false;
        }

        int floorY = Biome36FeatureHelper.findCaveFloorYNear(level, center, cursor, ox, origin.getY(), oz);
        if (floorY == Integer.MIN_VALUE || floorY <= level.getMinY() + 6) {
            return false;
        }

        int rx = 3 + random.nextInt(2); // 3..4
        int rz = 3 + random.nextInt(2); // 3..4
        int poolDepth = 2 + random.nextInt(2); // 2..3

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int checkY = Biome36FeatureHelper.findCaveFloorDryOrWaterYNear(
                    level, center, cursor, ox + dir.getStepX() * rx, floorY, oz + dir.getStepZ() * rz, 3, 4);
            if (checkY == Integer.MIN_VALUE) {
                return false;
            }
            floorY = Math.min(floorY, checkY);
        }
        if (floorY <= level.getMinY() + 5) {
            return false;
        }

        BlockState slate = Biome36FeatureHelper.deepSeaSlate();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState moss = Biome36FeatureHelper.abyssalChasmMoss();

        // Build watertight rim & basin
        for (int dx = -rx - 1; dx <= rx + 1; dx++) {
            for (int dz = -rz - 1; dz <= rz + 1; dz++) {
                double norm = (dx * dx) / (double) ((rx + 0.5D) * (rx + 0.5D))
                        + (dz * dz) / (double) ((rz + 0.5D) * (rz + 0.5D));
                if (norm > 1.35D) {
                    continue;
                }

                int wx = ox + dx;
                int wz = oz + dz;

                if (norm >= 0.82D) {
                    // Ice-rimmed basin collar and watertight containment wall
                    BlockState rimBlock;
                    int roll = random.nextInt(6);
                    if (roll < 2) {
                        rimBlock = blueIce;
                    } else if (roll < 4) {
                        rimBlock = packedIce;
                    } else if (roll == 4) {
                        rimBlock = slate;
                    } else {
                        rimBlock = moss;
                    }
                    Biome36FeatureHelper.fillFoundationDown(level, center, cursor, wx, floorY, wz, slate, rimBlock, poolDepth + 2);
                    for (int d = 1; d <= poolDepth + 1; d++) {
                        Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY - d, wz, d == 1 && roll < 2 ? packedIce : slate);
                    }
                    if (norm >= 0.95D && norm <= 1.20D && random.nextInt(5) == 0) {
                        Biome36FeatureHelper.safeSetSoft(level, center, cursor, wx, floorY + 1, wz, random.nextBoolean() ? blueIce : packedIce);
                    }
                } else {
                    int localDepth = (norm < 0.36D) ? poolDepth : Math.max(1, poolDepth - 1);
                    // Clear low rubble at floorY + 1
                    cursor.set(wx, floorY + 1, wz);
                    if (Biome36FeatureHelper.isNaturalCaveGround(level.getBlockState(cursor))) {
                        Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY + 1, wz, Blocks.AIR.defaultBlockState());
                    }

                    // Solid deep-sea slate basin floor beneath water
                    Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY - localDepth - 1, wz, slate);
                    if (localDepth < poolDepth) {
                        for (int extra = localDepth + 2; extra <= poolDepth + 1; extra++) {
                            Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY - extra, wz, slate);
                        }
                    }

                    // Fill pool water (with occasional thin edge ice shelf block at surface)
                    for (int d = 0; d <= localDepth; d++) {
                        if (d == 0 && norm >= 0.62D && random.nextInt(4) == 0) {
                            Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY, wz,
                                    random.nextBoolean() ? blueIce : packedIce);
                        } else {
                            Biome36FeatureHelper.safeSetBlock(level, center, cursor, wx, floorY - d, wz, water);
                        }
                    }
                }
            }
        }

        // Deterministic center submerged hadal_bell_anemone + 2-3 scattered submerged anemones & lichen
        Biome36FeatureHelper.tryPlaceAnemoneDirect(level, center, cursor, ox, floorY - poolDepth, oz, true);
        for (int i = 0; i < 4; i++) {
            int ax = ox + random.nextInt(5) - 2;
            int az = oz + random.nextInt(5) - 2;
            for (int d = poolDepth; d >= 1; d--) {
                if (Biome36FeatureHelper.tryPlaceAnemoneDirect(level, center, cursor, ax, floorY - d, az, true)) {
                    break;
                }
            }
        }
        Biome36FeatureHelper.tryPlaceLichen(level, center, cursor, ox + 1, floorY - poolDepth, oz, Direction.DOWN);
        return true;
    }
}
