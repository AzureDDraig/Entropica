package ddraig.net.entropica.worldgen.feature.biome23;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.HashSet;
import java.util.Set;

/**
 * Biome #23 Feature 4: {@code boreal_heath_sunken_peat_cutting}
 * Grounded terraced {@code Rotten Peat} hag &amp; turf-cutting bank stepping down into a
 * contained seeping bog trench of murky water, {@code Mud}, and {@code Necrotic Slime Patch}.
 */
public class SunkenPeatBogCuttingFeature extends Feature<NoneFeatureConfiguration> {

    public SunkenPeatBogCuttingFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 9) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int baseY = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (baseY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, baseY, cz, 10)) {
            return false;
        }

        Direction cutDir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction alongDir = cutDir.getClockWise();

        int minGy = baseY;
        int maxGy = baseY;
        for (int u = -3; u <= 3; u += 2) {
            for (int w = -3; w <= 3; w += 2) {
                int wx = cx + cutDir.getStepX() * u + alongDir.getStepX() * w;
                int wz = cz + cutDir.getStepZ() * u + alongDir.getStepZ() * w;
                int gy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, baseY, wz, 3, 3);
                if (gy == Integer.MIN_VALUE) {
                    return false;
                }
                minGy = Math.min(minGy, gy);
                maxGy = Math.max(maxGy, gy);
            }
        }
        if (maxGy - minGy > 2) {
            return false;
        }
        int trenchY = minGy;

        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState necroticSoil = Biome23FeatureHelper.necroticSoil();
        BlockState barrowMoss = Biome23FeatureHelper.barrowMoss();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState mud = Blocks.MUD.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState sootCap = Biome23FeatureHelper.sootVeilBlightCap();
        BlockState mossCarpet = Biome23FeatureHelper.barrowMossCarpet();
        BlockState slimePatch = Biome23FeatureHelper.necroticSlimePatch();

        Set<Long> waterCells = new HashSet<>();

        for (int u = -3; u <= 3; u++) {
            for (int w = -3; w <= 3; w++) {
                if (Math.abs(u) == 3 && Math.abs(w) == 3) {
                    continue;
                }
                int wx = cx + cutDir.getStepX() * u + alongDir.getStepX() * w;
                int wz = cz + cutDir.getStepZ() * u + alongDir.getStepZ() * w;
                if (!Biome23FeatureHelper.canWrite(level, centerChunk, wx, trenchY, wz)) {
                    continue;
                }
                Biome23FeatureHelper.fillNaturalFoundationDown(
                        level, centerChunk, cursor, wx, trenchY - 1, wz, rottenPeat, necroticSoil, 6);
                Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY - 1, wz, rottenPeat);

                if (u <= -1) {
                    // Upper uncut peat hag bank capped in withered Grass Block & Barrow Moss
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY, wz, rottenPeat);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY + 1, wz, rottenPeat);
                    BlockState cap = ((u + w) % 3 == 0) ? barrowMoss : grassBlock;
                    if (Math.abs(w) <= 2 && u <= -2) {
                        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY + 2, wz, cap);
                        if (random.nextFloat() < 0.35F) {
                            Biome23FeatureHelper.tryPlaceHeathFlora(
                                    level, centerChunk, cursor, wx, trenchY + 3, wz,
                                    random.nextBoolean() ? heather : mossCarpet);
                        }
                    } else {
                        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY + 1, wz,
                                (u == -1) ? rottenPeat : cap);
                    }
                } else if (u == 0) {
                    // Stepped mid-cut Rotten Peat bench
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY, wz, rottenPeat);
                    if (w <= -1) {
                        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY + 1, wz, rottenPeat);
                    } else {
                        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY + 1, wz, air);
                        if (random.nextFloat() < 0.35F) {
                            Biome23FeatureHelper.tryPlaceHeathFlora(
                                    level, centerChunk, cursor, wx, trenchY + 1, wz, sootCap);
                        }
                    }
                } else if (u <= 2 && Math.abs(w) <= 1) {
                    // Contained seeping bog water in the lower peat cutting
                    waterCells.add(BlockPos.asLong(wx, trenchY, wz));
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY, wz, water);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY + 1, wz, air);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY + 2, wz, air);
                } else {
                    // Mud & Rotten Peat containment rim around the cutting floor
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY, wz,
                            ((u + w) % 2 == 0) ? mud : rottenPeat);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, trenchY + 1, wz, air);
                    if (random.nextFloat() < 0.30F) {
                        Biome23FeatureHelper.tryPlaceHeathFlora(
                                level, centerChunk, cursor, wx, trenchY + 1, wz, slimePatch);
                    }
                }
            }
        }

        for (long packed : waterCells) {
            int wx = BlockPos.getX(packed);
            int wy = BlockPos.getY(packed);
            int wz = BlockPos.getZ(packed);
            for (Direction h : Direction.Plane.HORIZONTAL) {
                int nx = wx + h.getStepX();
                int nz = wz + h.getStepZ();
                if (!waterCells.contains(BlockPos.asLong(nx, wy, nz))) {
                    Biome23FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, nx, wy, nz, rottenPeat, mud, 5);
                    cursor.set(nx, wy, nz);
                    if (!Biome23FeatureHelper.isSolidHeathGround(level.getBlockState(cursor))) {
                        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, nx, wy, nz, rottenPeat);
                    }
                }
            }
        }

        return true;
    }
}
