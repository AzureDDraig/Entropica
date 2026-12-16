package ddraig.net.entropica.worldgen.structure.jigsaw;

import com.mojang.serialization.MapCodec;
import ddraig.net.entropica.Entropica;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Terrain-draping watertight Jigsaw brook processor ({@code entropica:watertight_brook}).
 *
 * <p>Operates on multi-segment {@code minecraft:jigsaw} brook templates whose local Y layers encode:
 * <ul>
 *   <li>{@code ly = 0}: Stream bed / deep bank foundation cube ({@code overgrown_stone},
 *       {@code abyssal_root_stone}, {@code vitae_spring_stone}, {@code calcite}, {@code gravel}, {@code clay}).</li>
 *   <li>{@code ly = 1}: Recessed water channel ({@code minecraft:water} or waterlogged {@code whisper_reed})
 *       or watertight mossy/stone bank collar.</li>
 *   <li>{@code ly = 2}: Surface air, floating {@code auroral_lily_pad}, upper waterlogged reed plume,
 *       or bankside wildflower/reed.</li>
 *   <li>{@code ly = 3}: Upper air or 2-block-tall bankside {@code whisper_reed[shape=upper]}.</li>
 * </ul>
 *
 * <p>Uses the chunk generator's deterministic noise floor ({@code OCEAN_FLOOR_WG}) so cross-chunk
 * Jigsaw seams align bit-for-bit regardless of chunk decoration order, and enforces
 * {@code W(x, z) = min_{dx,dz in -1..1} G(x+dx, z+dz)} with solid stone-and-moss banks built up to
 * {@code max(G(bx, bz), maxNeighborWaterY)} so water can never spill sideways down hillsides.</p>
 */
public class WatertightBrookProcessor extends StructureProcessor {

    public static final String ID = "watertight_brook";

    public static final WatertightBrookProcessor INSTANCE = new WatertightBrookProcessor();

    public static final MapCodec<WatertightBrookProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

    private static final StructureProcessorType<WatertightBrookProcessor> FALLBACK_TYPE = () -> CODEC;

    private static final class ColumnSpec {
        final int wx;
        final int wz;
        BlockState ly0;
        BlockState ly1;
        BlockState ly2;
        BlockState ly3;

        ColumnSpec(int wx, int wz) {
            this.wx = wx;
            this.wz = wz;
        }

        boolean isWaterChannel() {
            if (ly1 == null) {
                return false;
            }
            return ly1.is(Blocks.WATER) || ly1.getFluidState().is(Fluids.WATER);
        }
    }

    public WatertightBrookProcessor() {
    }

    @Override
    public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(
            ServerLevelAccessor level,
            BlockPos offset,
            BlockPos pos,
            List<StructureTemplate.StructureBlockInfo> originalBlockInfos,
            List<StructureTemplate.StructureBlockInfo> processedBlockInfos,
            StructurePlaceSettings settings) {

        if (processedBlockInfos.isEmpty() || originalBlockInfos.size() != processedBlockInfos.size()) {
            return processedBlockInfos;
        }

        Map<Long, ColumnSpec> columns = new LinkedHashMap<>();
        BlockState defaultFoundation = Blocks.STONE.defaultBlockState();

        for (int i = 0; i < processedBlockInfos.size(); i++) {
            StructureTemplate.StructureBlockInfo orig = originalBlockInfos.get(i);
            StructureTemplate.StructureBlockInfo proc = processedBlockInfos.get(i);
            if (proc == null || orig == null) {
                continue;
            }
            int ly = orig.pos().getY();
            int wx = proc.pos().getX();
            int wz = proc.pos().getZ();
            BlockState st = proc.state();

            if (ly == 0 && st != null && !st.isAir() && !st.is(Blocks.WATER)) {
                defaultFoundation = st;
            }

            ColumnSpec col = columns.computeIfAbsent(packXZ(wx, wz), k -> new ColumnSpec(wx, wz));
            switch (ly) {
                case 0 -> col.ly0 = st;
                case 1 -> col.ly1 = st;
                case 2 -> col.ly2 = st;
                case 3 -> col.ly3 = st;
                default -> {
                }
            }
        }

        if (columns.isEmpty()) {
            return processedBlockInfos;
        }

        ServerLevel serverLevel = safeGetServerLevel(level);
        ChunkGenerator generator = serverLevel != null ? serverLevel.getChunkSource().getGenerator() : null;
        RandomState randomState = serverLevel != null ? serverLevel.getChunkSource().randomState() : null;
        int minWorldY = level.getMinY() + 6;
        int maxWorldY = level.getMaxY() - 4;

        Map<Long, Integer> groundCache = new HashMap<>();
        int submergedColumns = 0;
        for (ColumnSpec col : columns.values()) {
            int g = sampleSolidGroundY(level, generator, randomState, groundCache, col.wx, col.wz, minWorldY, maxWorldY);
            int surfAir = sampleSurfaceAirY(level, generator, randomState, col.wx, col.wz, g + 1);
            if (surfAir - (g + 1) >= 3) {
                submergedColumns++;
            }
        }
        // Do not carve dry brook banks inside pre-existing deep lakes or oceans
        if (submergedColumns * 2 > columns.size()) {
            return List.of();
        }

        // Compute deterministic recessed water elevation W(wx, wz) = min_{dx,dz in -1..1} G(wx+dx, wz+dz)
        Map<Long, Integer> waterYMap = new HashMap<>();
        int minWaterY = Integer.MAX_VALUE;
        for (ColumnSpec col : columns.values()) {
            if (!col.isWaterChannel()) {
                continue;
            }
            int wY = Integer.MAX_VALUE;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int ng = sampleSolidGroundY(level, generator, randomState, groundCache,
                            col.wx + dx, col.wz + dz, minWorldY, maxWorldY);
                    if (ng < wY) {
                        wY = ng;
                    }
                }
            }
            wY = Math.max(minWorldY, Math.min(maxWorldY - 4, wY));
            waterYMap.put(packXZ(col.wx, col.wz), wY);
            if (wY < minWaterY) {
                minWaterY = wY;
            }
        }

        BoundingBox clipBox = settings != null ? settings.getBoundingBox() : null;
        BlockState air = Blocks.AIR.defaultBlockState();
        Map<BlockPos, StructureTemplate.StructureBlockInfo> emitted = new LinkedHashMap<>();
        BlockPos.MutableBlockPos checkCursor = new BlockPos.MutableBlockPos();

        // 1. Emit watertight bed, water channel, calm-water lily pads / reeds, and overhead air clearance
        for (ColumnSpec col : columns.values()) {
            if (!col.isWaterChannel()) {
                continue;
            }
            long key = packXZ(col.wx, col.wz);
            int wY = waterYMap.get(key);
            int localG = sampleSolidGroundY(level, generator, randomState, groundCache,
                    col.wx, col.wz, minWorldY, maxWorldY);

            BlockState bedState = (col.ly0 != null && !col.ly0.isAir()) ? col.ly0 : defaultFoundation;
            for (int y = wY - 3; y <= wY - 1; y++) {
                putBlock(emitted, clipBox, col.wx, y, col.wz, bedState);
            }

            putBlock(emitted, clipBox, col.wx, wY, col.wz, col.ly1);

            boolean calmPoolSurface = true;
            int[][] cardinals = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] d : cardinals) {
                Integer nbW = waterYMap.get(packXZ(col.wx + d[0], col.wz + d[1]));
                if (nbW != null && nbW != wY) {
                    calmPoolSurface = false;
                    break;
                }
            }

            int clearStart = wY + 1;
            if (col.ly2 != null && !col.ly2.isAir()) {
                String ly2Path = BuiltInRegistries.BLOCK.getKey(col.ly2.getBlock()).getPath();
                boolean isLilyPad = ly2Path.contains("lily_pad");
                if (!isLilyPad || calmPoolSurface) {
                    putBlock(emitted, clipBox, col.wx, wY + 1, col.wz, col.ly2);
                    clearStart = wY + 2;
                }
            }
            if (col.ly3 != null && !col.ly3.isAir() && clearStart == wY + 2) {
                putBlock(emitted, clipBox, col.wx, wY + 2, col.wz, col.ly3);
                clearStart = wY + 3;
            }

            int clearTop = Math.min(maxWorldY, Math.max(wY + 3, localG + 2));
            for (int y = clearStart; y <= clearTop; y++) {
                if (canCarveToAir(level, clipBox, checkCursor, col.wx, y, col.wz)) {
                    putBlock(emitted, clipBox, col.wx, y, col.wz, air);
                }
            }
        }

        // 2. Emit solid stone-and-moss bank collars, stepping stones, and bankside flora
        for (ColumnSpec col : columns.values()) {
            if (col.isWaterChannel() || col.ly1 == null || col.ly1.isAir()) {
                continue;
            }
            int localG = sampleSolidGroundY(level, generator, randomState, groundCache,
                    col.wx, col.wz, minWorldY, maxWorldY);

            int maxAdjWaterY = Integer.MIN_VALUE;
            int minAdjWaterY = Integer.MAX_VALUE;
            int cardinalWaterCount = 0;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    Integer nbW = waterYMap.get(packXZ(col.wx + dx, col.wz + dz));
                    if (nbW != null) {
                        if (nbW > maxAdjWaterY) {
                            maxAdjWaterY = nbW;
                        }
                        if (nbW < minAdjWaterY) {
                            minAdjWaterY = nbW;
                        }
                        if (Math.abs(dx) + Math.abs(dz) == 1) {
                            cardinalWaterCount++;
                        }
                    }
                }
            }

            int bankTopY;
            if (cardinalWaterCount >= 3 && maxAdjWaterY != Integer.MIN_VALUE) {
                // Mid-stream stepping stone or boulder islet: sit flush with surrounding water surface
                bankTopY = maxAdjWaterY;
            } else if (maxAdjWaterY != Integer.MIN_VALUE) {
                // Immediate bank collar: guaranteed >= adjacent water AND flush with natural ground
                bankTopY = Math.max(localG, maxAdjWaterY);
            } else {
                bankTopY = localG;
            }
            bankTopY = Math.max(minWorldY, Math.min(maxWorldY - 4, bankTopY));

            int baseRefY = minAdjWaterY != Integer.MAX_VALUE
                    ? Math.min(bankTopY, minAdjWaterY)
                    : (minWaterY != Integer.MAX_VALUE ? Math.min(bankTopY, minWaterY) : bankTopY);
            int foundationBottom = Math.max(minWorldY - 3, baseRefY - 3);

            BlockState foundationState = (col.ly0 != null && !col.ly0.isAir()) ? col.ly0 : defaultFoundation;
            for (int y = foundationBottom; y < bankTopY; y++) {
                putBlock(emitted, clipBox, col.wx, y, col.wz, foundationState);
            }
            putBlock(emitted, clipBox, col.wx, bankTopY, col.wz, col.ly1);

            int clearStart = bankTopY + 1;
            if (col.ly2 != null && !col.ly2.isAir()) {
                putBlock(emitted, clipBox, col.wx, bankTopY + 1, col.wz, col.ly2);
                clearStart = bankTopY + 2;
                if (col.ly3 != null && !col.ly3.isAir()) {
                    putBlock(emitted, clipBox, col.wx, bankTopY + 2, col.wz, col.ly3);
                    clearStart = bankTopY + 3;
                }
            }

            int clearTop = Math.min(maxWorldY, Math.max(clearStart, localG + 1));
            for (int y = clearStart; y <= clearTop; y++) {
                if (canCarveToAir(level, clipBox, checkCursor, col.wx, y, col.wz)) {
                    putBlock(emitted, clipBox, col.wx, y, col.wz, air);
                }
            }
        }

        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(emitted.values());
        result.sort(Comparator.comparingInt(info -> info.pos().getY()));
        return result;
    }

    private static void putBlock(
            Map<BlockPos, StructureTemplate.StructureBlockInfo> emitted,
            BoundingBox clipBox,
            int x,
            int y,
            int z,
            BlockState state) {
        if (state == null) {
            return;
        }
        BlockPos p = new BlockPos(x, y, z);
        if (clipBox != null && !clipBox.isInside(p)) {
            return;
        }
        emitted.put(p, new StructureTemplate.StructureBlockInfo(p, state, null));
    }

    private static boolean canCarveToAir(
            ServerLevelAccessor level,
            BoundingBox clipBox,
            BlockPos.MutableBlockPos cursor,
            int x,
            int y,
            int z) {
        cursor.set(x, y, z);
        if (clipBox != null && !clipBox.isInside(cursor)) {
            return false;
        }
        try {
            BlockState existing = level.getBlockState(cursor);
            if (existing == null || existing.isAir()) {
                return true;
            }
            if (existing.getBlock() instanceof StairBlock
                    || existing.getBlock() instanceof SlabBlock
                    || existing.getBlock() instanceof FenceBlock
                    || existing.getBlock() instanceof ChestBlock) {
                return false;
            }
            String path = BuiltInRegistries.BLOCK.getKey(existing.getBlock()).getPath();
            if (path.contains("planks") || path.contains("log") || path.contains("wood")
                    || path.contains("chime") || path.contains("chest") || path.contains("lantern")) {
                return false;
            }
            try {
                if (existing.is(BlockTags.LOGS) || existing.is(BlockTags.PLANKS)) {
                    return false;
                }
            } catch (IllegalStateException ignored) {
            }
            return true;
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    private static ServerLevel safeGetServerLevel(ServerLevelAccessor level) {
        try {
            return level.getLevel();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static int sampleSolidGroundY(
            ServerLevelAccessor level,
            ChunkGenerator generator,
            RandomState randomState,
            Map<Long, Integer> cache,
            int x,
            int z,
            int minWorldY,
            int maxWorldY) {
        long key = packXZ(x, z);
        Integer cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        int solidY;
        if (generator != null && randomState != null) {
            solidY = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, randomState) - 1;
        } else {
            solidY = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
        }
        solidY = Math.max(minWorldY, Math.min(maxWorldY, solidY));
        cache.put(key, solidY);
        return solidY;
    }

    private static int sampleSurfaceAirY(
            ServerLevelAccessor level,
            ChunkGenerator generator,
            RandomState randomState,
            int x,
            int z,
            int fallbackAirY) {
        try {
            if (generator != null && randomState != null) {
                return generator.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, randomState);
            }
            return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
        } catch (RuntimeException ignored) {
            return fallbackAirY;
        }
    }

    private static long packXZ(int x, int z) {
        return (((long) x) << 32) ^ (z & 0xFFFFFFFFL);
    }

    @Override
    protected StructureProcessorType<?> getType() {
        Optional<StructureProcessorType<?>> reg = BuiltInRegistries.STRUCTURE_PROCESSOR
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, ID));
        return reg.isPresent() ? reg.get() : FALLBACK_TYPE;
    }
}
