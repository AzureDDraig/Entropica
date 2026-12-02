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
 * Biome #23 Feature 2: {@code boreal_heath_blight_mud_pool}
 * Grounded murky {@code #3A4F37} blight pool lined in {@code Rotten Peat} and {@code Mud},
 * rimmed with {@code Mud}, {@code Necrotic Slime Block}, and {@code Necrotic Slime Patch}
 * bog margins plus {@code Boreal Heather} and {@code Soot-Veil Blight-Cap} tufts.
 */
public class MurkyBlightMudPoolFeature extends Feature<NoneFeatureConfiguration> {

    public MurkyBlightMudPoolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos rawOrigin = context.origin();
        RandomSource random = context.random();

        if (rawOrigin.getY() < 58 || rawOrigin.getY() >= level.getMaxY() - 8) {
            return false;
        }

        ChunkPos centerChunk = new ChunkPos(rawOrigin);
        int cx = Mth.clamp(rawOrigin.getX(), centerChunk.getMinBlockX() + 5, centerChunk.getMaxBlockX() - 5);
        int cz = Mth.clamp(rawOrigin.getZ(), centerChunk.getMinBlockZ() + 5, centerChunk.getMaxBlockZ() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        int poolY = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx, rawOrigin.getY(), cz, 3, 4);
        if (poolY == Integer.MIN_VALUE) {
            return false;
        }
        if (Biome23FeatureHelper.isNearShielingStructure(level, centerChunk, cursor, cx, poolY, cz, 10)) {
            return false;
        }

        // Verify gentle basin terrain across 4-block radius so pool never cuts into sheer cliffs
        int minRimY = poolY;
        int maxRimY = poolY;
        for (int dx = -4; dx <= 4; dx += 2) {
            for (int dz = -4; dz <= 4; dz += 2) {
                int gy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, cx + dx, poolY, cz + dz, 3, 3);
                if (gy == Integer.MIN_VALUE) {
                    return false;
                }
                minRimY = Math.min(minRimY, gy);
                maxRimY = Math.max(maxRimY, gy);
            }
        }
        if (maxRimY - minRimY > 2) {
            return false;
        }
        int waterY = minRimY;

        double rx = 2.6D + random.nextDouble() * 1.1D;
        double rz = 2.4D + random.nextDouble() * 1.1D;

        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState mud = Blocks.MUD.defaultBlockState();
        BlockState clay = Blocks.CLAY.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState rottenPeat = Biome23FeatureHelper.rottenPeat();
        BlockState slimeBlock = Biome23FeatureHelper.necroticSlimeBlock();
        BlockState slimePatch = Biome23FeatureHelper.necroticSlimePatch();
        BlockState barrowMoss = Biome23FeatureHelper.barrowMoss();
        BlockState heather = Biome23FeatureHelper.borealHeather();
        BlockState sootCap = Biome23FeatureHelper.sootVeilBlightCap();

        Set<Long> waterCells = new HashSet<>();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double norm = (dx * dx) / (rx * rx) + (dz * dz) / (rz * rz)
                        + 0.14D * Math.sin(dx * 1.3D + dz * 0.9D);
                int wx = cx + dx;
                int wz = cz + dz;
                if (!Biome23FeatureHelper.canWrite(level, centerChunk, wx, waterY, wz)) {
                    continue;
                }
                if (norm <= 0.62D && Math.abs(dx) <= 3 && Math.abs(dz) <= 3) {
                    waterCells.add(BlockPos.asLong(wx, waterY, wz));
                    Biome23FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, waterY - 1, wz, rottenPeat, clay, 5);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY - 1, wz,
                            ((dx + dz) % 2 == 0) ? mud : rottenPeat);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY, wz, water);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 1, wz, air);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 2, wz, air);
                } else if (norm <= 1.18D) {
                    Biome23FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, wx, waterY, wz, rottenPeat, mud, 5);
                    BlockState rimBlock = (random.nextInt(6) == 0) ? slimeBlock
                            : (random.nextInt(4) == 0 ? rottenPeat : mud);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY, wz, rimBlock);
                    Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, waterY + 1, wz, air);
                    if (rimBlock.is(Blocks.MUD) && random.nextFloat() < 0.42F) {
                        Biome23FeatureHelper.tryPlaceHeathFlora(
                                level, centerChunk, cursor, wx, waterY + 1, wz, slimePatch);
                    }
                } else if (norm <= 1.52D) {
                    int outerGy = Biome23FeatureHelper.findGroundYNear(level, centerChunk, cursor, wx, waterY, wz, 2, 2);
                    if (outerGy != Integer.MIN_VALUE) {
                        BlockState bank = (random.nextInt(3) == 0) ? barrowMoss
                                : (random.nextBoolean() ? rottenPeat : grassBlock);
                        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, wx, outerGy, wz, bank);
                        if (random.nextFloat() < 0.28F) {
                            Biome23FeatureHelper.tryPlaceHeathFlora(
                                    level, centerChunk, cursor, wx, outerGy + 1, wz,
                                    random.nextBoolean() ? heather : sootCap);
                        }
                    }
                }
            }
        }

        if (waterCells.isEmpty()) {
            return false;
        }

        // Strict lateral containment around every placed water block
        for (long packed : waterCells) {
            int wx = BlockPos.getX(packed);
            int wy = BlockPos.getY(packed);
            int wz = BlockPos.getZ(packed);
            for (Direction h : Direction.Plane.HORIZONTAL) {
                int nx = wx + h.getStepX();
                int nz = wz + h.getStepZ();
                if (!waterCells.contains(BlockPos.asLong(nx, wy, nz))) {
                    Biome23FeatureHelper.fillNaturalFoundationDown(
                            level, centerChunk, cursor, nx, wy, nz, mud, rottenPeat, 5);
                    cursor.set(nx, wy, nz);
                    if (!Biome23FeatureHelper.isSolidHeathGround(level.getBlockState(cursor))) {
                        Biome23FeatureHelper.safeSetBlock(level, centerChunk, cursor, nx, wy, nz, mud);
                    }
                }
            }
        }

        return true;
    }
}
