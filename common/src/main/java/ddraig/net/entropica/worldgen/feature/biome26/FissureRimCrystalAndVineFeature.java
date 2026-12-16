package ddraig.net.entropica.worldgen.feature.biome26;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Biome #26 Feature 1: {@code void_cracked_alpine_fissure_rim_dressing}
 * Dresses carved Void fissure walls, cliff overhangs, and fractured rims with directional
 * {@code void_crystal_cluster} prisms, hanging {@code void_weaver_vine} strands,
 * {@code zephyr_glass_grass}, and {@code null_field_bramble}.
 */
public class FissureRimCrystalAndVineFeature extends Feature<NoneFeatureConfiguration> {

    public FissureRimCrystalAndVineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() <= level.getMinY() + 8 || rawOrigin.getY() >= level.getMaxY() - 8) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        if (Biome26FeatureHelper.isNearVaultStructure(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 8)) {
            return false;
        }

        BlockState voidStone = Biome26FeatureHelper.voidStone();
        BlockState fissured = Biome26FeatureHelper.fissuredVoidRock();
        BlockState turf = Biome26FeatureHelper.voidSandTurf();
        BlockState zephyrGrass = Biome26FeatureHelper.zephyrGlassGrass();
        BlockState nullBramble = Biome26FeatureHelper.nullFieldBramble();

        int placedCount = 0;

        // 1. Scan 9x9 area around origin for fissure cliff edges, overhangs, and vertical chasm walls
        int scanTopY = Math.min(level.getMaxY() - 4, rawOrigin.getY() + 6);
        int scanBottomY = Math.max(level.getMinY() + 6, rawOrigin.getY() - 44);

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int x = cx + dx;
                int z = cz + dz;
                if (!Biome26FeatureHelper.isWithinWriteWindow(centerChunk, x, z)) {
                    continue;
                }

                // Rim flora along solid upper edges bordering steeper drops
                int gy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, x, rawOrigin.getY(), z, 5, 8);
                if (gy != Integer.MIN_VALUE && random.nextFloat() < 0.14F) {
                    boolean nearDrop = false;
                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        int nGy = Biome26FeatureHelper.findGroundYNear(
                                level, centerChunk, cursor, x + dir.getStepX() * 2, gy, z + dir.getStepZ() * 2, 2, 6);
                        if (nGy == Integer.MIN_VALUE || gy - nGy >= 3) {
                            nearDrop = true;
                            break;
                        }
                    }
                    if (nearDrop || (Math.abs(dx) + Math.abs(dz) <= 3 && random.nextFloat() < 0.35F)) {
                        BlockState rimCap = random.nextInt(5) == 0 ? turf : (random.nextInt(5) == 0 ? fissured : voidStone);
                        Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, x, gy, z, rimCap);
                        BlockState flora = random.nextInt(3) == 0 ? nullBramble : zephyrGrass;
                        if (Biome26FeatureHelper.tryPlaceRiftFlora(level, centerChunk, cursor, x, gy + 1, z, flora, true)) {
                            placedCount++;
                        }
                    }
                }

                // Dress chasm overhangs & vertical walls with void_weaver_vine and void_crystal_cluster
                if (((dx + dz) & 1) != 0) {
                    continue;
                }
                for (int y = scanTopY; y >= scanBottomY; y -= 2) {
                    cursor.set(x, y, z);
                    BlockState solidCheck = level.getBlockState(cursor);
                    if (!Biome26FeatureHelper.isNaturalAlpineGround(solidCheck)) {
                        continue;
                    }

                    // Underside overhang -> hang void_weaver_vine or downward void_crystal_cluster
                    cursor.set(x, y - 1, z);
                    if (level.getBlockState(cursor).isAir()) {
                        if (random.nextFloat() < 0.50F) {
                            int len = 2 + random.nextInt(5);
                            if (Biome26FeatureHelper.placeHangingVineStrand(
                                    level, centerChunk, cursor, x, y - 1, z, len, null) > 0) {
                                placedCount++;
                            }
                        } else if (random.nextFloat() < 0.45F) {
                            if (Biome26FeatureHelper.tryPlaceCrystalCluster(
                                    level, centerChunk, cursor, x, y - 1, z, Direction.DOWN, false)) {
                                placedCount++;
                            }
                        }
                    }

                    // Side chasm wall -> horizontal void_crystal_cluster or draped wall vine
                    if (random.nextFloat() < 0.28F) {
                        Direction outDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                        int wx = x + outDir.getStepX();
                        int wz = z + outDir.getStepZ();
                        cursor.set(wx, y, wz);
                        if (level.getBlockState(cursor).isAir()) {
                            cursor.set(wx, y - 2, wz);
                            if (level.getBlockState(cursor).isAir()) {
                                if (random.nextBoolean()) {
                                    if (Biome26FeatureHelper.tryPlaceCrystalCluster(
                                            level, centerChunk, cursor, wx, y, wz, outDir, false)) {
                                        placedCount++;
                                    }
                                } else if (Biome26FeatureHelper.placeHangingVineStrand(
                                        level, centerChunk, cursor, wx, y, wz, 2 + random.nextInt(4), outDir.getOpposite()) > 0) {
                                    placedCount++;
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fallback natural fractured rim outcrop on flat ridges so every valid alpine placement leaves crystal + vine detail
        if (placedCount == 0) {
            int baseGy = Biome26FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 4, 5);
            if (baseGy == Integer.MIN_VALUE) {
                return false;
            }
            Direction lipDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            for (int dy = 0; dy <= 3; dy++) {
                Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx, baseGy + dy, cz,
                        dy == 3 ? fissured : voidStone);
            }
            int bx = cx + lipDir.getStepX();
            int bz = cz + lipDir.getStepZ();
            Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, bx, baseGy + 3, bz, voidStone);
            Biome26FeatureHelper.placeHangingVineStrandDirect(level, centerChunk, cursor, bx, baseGy + 2, bz, 2, lipDir.getOpposite());
            Biome26FeatureHelper.tryPlaceCrystalCluster(level, centerChunk, cursor, cx, baseGy + 4, cz, Direction.UP, false);
            Biome26FeatureHelper.safeSetBlock(level, centerChunk, cursor, cx - lipDir.getStepX(), baseGy, cz - lipDir.getStepZ(), turf);
            Biome26FeatureHelper.tryPlaceRiftFloraDirect(
                    level, centerChunk, cursor, cx - lipDir.getStepX(), baseGy + 1, cz - lipDir.getStepZ(), zephyrGrass, true);
            return true;
        }

        return true;
    }
}
