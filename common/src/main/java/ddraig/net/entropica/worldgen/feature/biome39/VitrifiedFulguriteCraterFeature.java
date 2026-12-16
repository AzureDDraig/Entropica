package ddraig.net.entropica.worldgen.feature.biome39;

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

import java.util.ArrayList;
import java.util.List;

/**
 * Biome #39 Feature #3: Vitrified Fulgurite Crater ({@code static_steppe_vitrified_fulgurite_crater}).
 * Carves a shallow 1-block recessed radial lightning-strike impact scar ({@code r = 2..3}) of
 * {@code shattered_fulgurite}, {@code fulgurite_gravel_glass}, {@code fulgurite_block},
 * {@code charged_fulgurite} (1 center core), {@code Blocks.BASALT}, and {@code Blocks.COARSE_DIRT},
 * rimmed with 1-2 {@code lodestone_lichen_mat}s.
 */
public class VitrifiedFulguriteCraterFeature extends Feature<NoneFeatureConfiguration> {

    public VitrifiedFulguriteCraterFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int radius = 2 + random.nextInt(2); // r = 2..3
        if (!Biome39FeatureHelper.isWithinWriteWindow(center, ox - (radius + 2), oz - (radius + 2))
                || !Biome39FeatureHelper.isWithinWriteWindow(center, ox + (radius + 2), oz + (radius + 2))) {
            return false;
        }

        int surfaceY = Biome39FeatureHelper.findGroundYNear(level, center, cursor, ox, origin.getY(), oz, 4, 6);
        if (surfaceY == Integer.MIN_VALUE || surfaceY <= level.getMinY() + 5 || surfaceY >= level.getMaxY() - 5) {
            return false;
        }

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int checkY = Biome39FeatureHelper.findGroundYNear(
                    level, center, cursor, ox + dir.getStepX() * radius, surfaceY, oz + dir.getStepZ() * radius, 2, 3);
            if (checkY == Integer.MIN_VALUE || Math.abs(checkY - surfaceY) > 2) {
                return false;
            }
            surfaceY = Math.min(surfaceY, checkY);
        }

        BlockState chargedCore = Biome39FeatureHelper.chargedFulgurite();
        BlockState fulguriteSolid = Biome39FeatureHelper.fulguriteBlock();
        BlockState shattered = Biome39FeatureHelper.shatteredFulgurite();
        BlockState gravelGlass = Biome39FeatureHelper.fulguriteGravelGlass();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        int floorY = surfaceY - 1;
        int bowlDistSqMax = (radius == 2) ? 2 : 5;
        int rimDistSqMax = radius * radius + 1;

        List<int[]> rimSpots = new ArrayList<>();
        boolean placedShattered = false;
        boolean placedGravelGlass = false;
        boolean placedFulguriteBlock = false;
        boolean placedBasalt = false;
        boolean placedCoarseDirt = false;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > rimDistSqMax) {
                    continue;
                }
                int wx = ox + dx;
                int wz = oz + dz;

                if (dx == 0 && dz == 0) {
                    // Single 1-block charged_fulgurite strike core at the recessed bowl center
                    Biome39FeatureHelper.fillFoundationDown(level, center, cursor, wx, floorY, wz, basalt, chargedCore, 3);
                    for (int clearDy = 0; clearDy <= 2; clearDy++) {
                        Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, surfaceY + clearDy, wz, air);
                    }
                } else if (distSq <= bowlDistSqMax) {
                    // Shallow 1-block recessed vitrified bowl around center core
                    BlockState bowlState;
                    if (!placedFulguriteBlock) {
                        bowlState = fulguriteSolid;
                        placedFulguriteBlock = true;
                    } else if (!placedShattered) {
                        bowlState = shattered;
                        placedShattered = true;
                    } else if (!placedGravelGlass) {
                        bowlState = gravelGlass;
                        placedGravelGlass = true;
                    } else {
                        int pick = random.nextInt(4);
                        bowlState = switch (pick) {
                            case 0 -> fulguriteSolid;
                            case 1 -> shattered;
                            case 2 -> gravelGlass;
                            default -> basalt;
                        };
                        if (bowlState == basalt) {
                            placedBasalt = true;
                        }
                    }
                    Biome39FeatureHelper.fillFoundationDown(level, center, cursor, wx, floorY, wz, basalt, bowlState, 3);
                    for (int clearDy = 0; clearDy <= 2; clearDy++) {
                        Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, surfaceY + clearDy, wz, air);
                    }
                } else {
                    // Scorched radial lightning-ray rim at surfaceY
                    boolean onRay = (dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz));
                    BlockState rimState;
                    if (!placedBasalt) {
                        rimState = basalt;
                        placedBasalt = true;
                    } else if (!placedCoarseDirt) {
                        rimState = coarseDirt;
                        placedCoarseDirt = true;
                    } else if (onRay) {
                        rimState = switch (random.nextInt(3)) {
                            case 0 -> shattered;
                            case 1 -> gravelGlass;
                            default -> basalt;
                        };
                    } else {
                        rimState = switch (random.nextInt(3)) {
                            case 0 -> coarseDirt;
                            case 1 -> gravelGlass;
                            default -> basalt;
                        };
                    }
                    Biome39FeatureHelper.fillFoundationDown(level, center, cursor, wx, surfaceY, wz, basalt, rimState, 3);
                    cursor.set(wx, surfaceY + 1, wz);
                    if (!level.getBlockState(cursor).isAir()) {
                        Biome39FeatureHelper.safeSetBlock(level, center, cursor, wx, surfaceY + 1, wz, air);
                    }
                    rimSpots.add(new int[]{wx, surfaceY + 1, wz});
                }
            }
        }

        // Rim with 1-2 lodestone_lichen_mat rosettes
        int targetLichen = 1 + random.nextInt(2);
        int placedLichen = 0;
        if (!rimSpots.isEmpty()) {
            int start = random.nextInt(rimSpots.size());
            int step = Math.max(1, rimSpots.size() / (targetLichen + 1));
            for (int i = 0; i < rimSpots.size() && placedLichen < targetLichen; i++) {
                int[] spot = rimSpots.get((start + i * step) % rimSpots.size());
                if (Biome39FeatureHelper.tryPlaceLodestoneLichenMatDirect(
                        level, center, cursor, spot[0], spot[1], spot[2])) {
                    placedLichen++;
                }
            }
        }

        return true;
    }
}
