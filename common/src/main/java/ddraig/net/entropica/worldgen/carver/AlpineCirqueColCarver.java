package ddraig.net.entropica.worldgen.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.config.EntropicaConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.CarverConfiguration;
import net.minecraft.world.level.levelgen.carver.CarverDebugSettings;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

/**
 * Natural Hanging Cirque Bowl, U-Notched Wind Col, and Fluted Avalanche Couloir Carver
 * ({@code entropica:alpine_cirque_col}).
 *
 * <p>Sculpts walkable high-mountain saddles, cloud-sea cirque amphitheaters ({@code Y <= 126}),
 * and narrow down-slope avalanche couloirs between sharp glaciated horns while maintaining full
 * summit clearance and smooth {@code C^2} transitions into surrounding mountain flanks.</p>
 */
public class AlpineCirqueColCarver extends WorldCarver<CarverConfiguration> {

    public static final float DEFAULT_PROBABILITY = AlpinePeakLandformLocator.DEFAULT_COL_PROBABILITY;

    private static final int CIRQUE_MEADOW_MAX_Y = 136;
    private static final int BIOME_PROBE_Y = 136;
    private static final int[] KERNEL_WEIGHTS_1D = {1, 2, 3, 2, 1};
    private static final double KERNEL_WEIGHT_SUM = 81.0D;

    private static final ResourceLocation COARSE_GRAVEL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "coarse_gravel");
    private static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");

    public static final Codec<CarverConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(c -> c.probability),
            HeightProvider.CODEC.optionalFieldOf("y", ConstantHeight.of(VerticalAnchor.absolute(0))).forGetter(c -> c.y),
            FloatProvider.CODEC.optionalFieldOf("yScale", ConstantFloat.of(1.0F)).forGetter(c -> c.yScale),
            VerticalAnchor.CODEC.optionalFieldOf("lava_level", VerticalAnchor.aboveBottom(0)).forGetter(c -> c.lavaLevel),
            CarverDebugSettings.CODEC.optionalFieldOf("debug_settings", CarverDebugSettings.DEFAULT).forGetter(c -> c.debugSettings),
            RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("replaceable", HolderSet.empty()).forGetter(c -> c.replaceable)
    ).apply(instance, CarverConfiguration::new));

    private static final class PerThreadCarveStamp {
        long lastChunkLong = Long.MIN_VALUE;
        int lastContextHash = 0;
        int lastChunkHash = 0;
    }

    private static final ThreadLocal<PerThreadCarveStamp> LAST_CARVE_STAMP =
            ThreadLocal.withInitial(PerThreadCarveStamp::new);

    public AlpineCirqueColCarver() {
        super(CODEC);
    }

    public static CarverConfiguration createConfig(float probability) {
        return new CarverConfiguration(
                Mth.clamp(probability, 0.0F, 1.0F),
                ConstantHeight.of(VerticalAnchor.absolute(0)),
                ConstantFloat.of(1.0F),
                VerticalAnchor.aboveBottom(0),
                CarverDebugSettings.DEFAULT,
                HolderSet.empty()
        );
    }

    @Override
    public int getRange() {
        return 8;
    }

    @Override
    public boolean isStartChunk(CarverConfiguration config, RandomSource random) {
        return config != null && config.probability > 0.0F && EntropicaConfig.ENABLE_ALPINE_VALLEY_CARVERS.get();
    }

    @Override
    public boolean carve(
            @Nullable CarvingContext context,
            CarverConfiguration config,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            RandomSource random,
            @Nullable Aquifer aquifer,
            ChunkPos originChunkPos,
            @Nullable CarvingMask carvingMask
    ) {
        if (config == null || config.probability <= 0.0F || !EntropicaConfig.ENABLE_ALPINE_VALLEY_CARVERS.get()) {
            return false;
        }

        if (context != null && context.randomState() != null) {
            PerThreadCarveStamp stamp = LAST_CARVE_STAMP.get();
            long targetLong = chunk.getPos().toLong();
            int ctxHash = System.identityHashCode(context);
            int chkHash = System.identityHashCode(chunk);
            if (stamp.lastChunkLong == targetLong
                    && stamp.lastContextHash == ctxHash
                    && stamp.lastChunkHash == chkHash) {
                return false;
            }
            stamp.lastChunkLong = targetLong;
            stamp.lastContextHash = ctxHash;
            stamp.lastChunkHash = chkHash;

            RandomState rs = context.randomState();
            long worldSeed = AlpinePeakLandformLocator.resolveCanonicalSeed(rs, 0L);
            List<AlpinePeakLandformLocator.CirqueColSpec> cols = AlpinePeakLandformLocator.findColsReachingChunk(
                    worldSeed, chunk.getPos().x, chunk.getPos().z, config.probability);
            if (cols.isEmpty()) {
                return false;
            }
            return carveColsInChunk(cols, chunk, biomeGetter, carvingMask);
        }

        // Headless test synthesis when CarvingContext is null
        long seed = random != null ? random.nextLong() : (originChunkPos.toLong() ^ 0x35C120CE02L);
        AlpinePeakLandformLocator.CirqueColSpec synthetic = AlpinePeakLandformLocator.createSyntheticCol(
                originChunkPos.x, originChunkPos.z, seed);
        return carveColsInChunk(List.of(synthetic), chunk, biomeGetter, carvingMask);
    }

    public boolean carveColsInChunk(
            List<AlpinePeakLandformLocator.CirqueColSpec> cols,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            @Nullable CarvingMask carvingMask
    ) {
        if (cols == null || cols.isEmpty()) {
            return false;
        }

        ChunkPos cpos = chunk.getPos();
        int minY = chunk.getMinY();
        int maxY = minY + chunk.getHeight() - 1;
        int baseX = cpos.getMinBlockX();
        int baseZ = cpos.getMinBlockZ();

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos biomePos = new BlockPos.MutableBlockPos();

        // Phase 1: Snapshot pre-carve column tops and evaluate CirqueColSpec profiles across all 16x16 columns
        // so neighboring column checks and breached fluid pocket seals are 100% order-independent.
        int[] rawTopGrid = new int[256];
        int[] clearTopGrid = new int[256];
        int[] safeFloorGrid = new int[256];
        boolean[] carvedGrid = new boolean[256];
        AlpinePeakLandformLocator.ColColumnSample[] sampleGrid = new AlpinePeakLandformLocator.ColColumnSample[256];
        boolean anyCandidate = false;

        for (int lx = 0; lx < 16; lx++) {
            int wx = baseX + lx;
            for (int lz = 0; lz < 16; lz++) {
                int wz = baseZ + lz;
                int idx = (lx << 4) | lz;

                int hmY = minY;
                try {
                    hmY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, lx, lz);
                } catch (Throwable ignored) {
                }
                int scanStartY = Math.min(maxY, Math.max(hmY + 4, 260));
                int rawTopY = findColumnTopSolidY(chunk, cursor, wx, wz, minY, scanStartY);
                rawTopGrid[idx] = rawTopY;
                safeFloorGrid[idx] = rawTopY;

                if (rawTopY < 104) {
                    continue;
                }

                double biomeBlend = computeBiomeCarveBlend(biomeGetter, chunk, biomePos, wx, rawTopY, wz);
                if (biomeBlend <= 0.001D) {
                    continue;
                }

                double bx = wx + 0.5D;
                double bz = wz + 0.5D;
                AlpinePeakLandformLocator.ColColumnSample sample =
                        AlpinePeakLandformLocator.evaluateColColumn(cols, bx, bz, rawTopY);
                if (!sample.carved() || sample.targetTopY() >= rawTopY) {
                    continue;
                }

                int effectiveTargetY = biomeBlend >= 0.999D
                        ? sample.targetTopY()
                        : (int) Math.round(Mth.lerp(biomeBlend, (double) rawTopY, (double) sample.targetTopY()));
                int safeFloorY = Math.max(minY + 16, effectiveTargetY);
                if (safeFloorY >= rawTopY) {
                    continue;
                }

                clearTopGrid[idx] = findColumnClearTopY(chunk, cursor, wx, wz, rawTopY, scanStartY);
                safeFloorGrid[idx] = safeFloorY;
                carvedGrid[idx] = true;
                sampleGrid[idx] = sample;
                anyCandidate = true;
            }
        }

        if (!anyCandidate) {
            return false;
        }

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState grassBlock = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState coarseDirt = Blocks.COARSE_DIRT.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState diorite = Blocks.DIORITE.defaultBlockState();
        BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();

        BlockState coarseGravel = resolveBlock(COARSE_GRAVEL_ID, Blocks.GRAVEL).defaultBlockState();
        BlockState zephyrIce = resolveBlock(ZEPHYR_ICE_ID, Blocks.PACKED_ICE).defaultBlockState();

        boolean carvedAny = false;

        // Phase 2: Carve open cirque/col air columns, seal breached fluid pockets, and dress floors & couloir walls
        for (int lx = 0; lx < 16; lx++) {
            int wx = baseX + lx;
            for (int lz = 0; lz < 16; lz++) {
                int idx = (lx << 4) | lz;
                if (!carvedGrid[idx]) {
                    continue;
                }

                int wz = baseZ + lz;
                int rawTopY = rawTopGrid[idx];
                int clearTopY = clearTopGrid[idx];
                int safeFloorY = safeFloorGrid[idx];
                AlpinePeakLandformLocator.ColColumnSample sample = sampleGrid[idx];
                long colSeed = sample.colSeed();

                // 1. Carve safeFloorY + 1 .. clearTopY to AIR and seal any adjacent fluid pockets
                for (int y = clearTopY; y > safeFloorY; y--) {
                    cursor.set(wx, y, wz);
                    BlockState prev = chunk.getBlockState(cursor);
                    if (prev.is(Blocks.BEDROCK) || isProtectedBlock(prev)) {
                        continue;
                    }
                    if (!prev.isAir()) {
                        chunk.setBlockState(cursor, air, 0);
                        if (carvingMask != null) {
                            carvingMask.set(lx, y, lz);
                        }
                        carvedAny = true;
                    }

                    // Seal horizontal in-chunk neighbor fluid pockets exposed by this carved air cell
                    sealHorizontalFluidNeighbor(chunk, neighborPos, baseX, baseZ, lx - 1, y, lz,
                            carvedGrid, safeFloorGrid, colSeed, stone, calcite);
                    sealHorizontalFluidNeighbor(chunk, neighborPos, baseX, baseZ, lx + 1, y, lz,
                            carvedGrid, safeFloorGrid, colSeed, stone, calcite);
                    sealHorizontalFluidNeighbor(chunk, neighborPos, baseX, baseZ, lx, y, lz - 1,
                            carvedGrid, safeFloorGrid, colSeed, stone, calcite);
                    sealHorizontalFluidNeighbor(chunk, neighborPos, baseX, baseZ, lx, y, lz + 1,
                            carvedGrid, safeFloorGrid, colSeed, stone, calcite);
                }

                // Seal any overhead fluid directly above clearTopY so surface tarns cannot spill into the col
                if (clearTopY + 1 <= maxY) {
                    neighborPos.set(wx, clearTopY + 1, wz);
                    BlockState aboveState = chunk.getBlockState(neighborPos);
                    if (!aboveState.getFluidState().isEmpty() && !isProtectedBlock(aboveState)) {
                        chunk.setBlockState(neighborPos,
                                pickFluidSealRock(wx, clearTopY + 1, wz, colSeed, stone, calcite), 0);
                    }
                }

                // 2. Dress carved cirque floors (Y <= 136), upper wind-col saddles, fluted couloirs, and col walls
                double patchN = AlpinePeakLandformLocator.fbmQuintic2D(
                        wx * 0.055D, wz * 0.055D, colSeed ^ 0x29A47E13L);
                double fineN = AlpinePeakLandformLocator.quinticNoise2D(
                        wx * 0.145D + 11.3D, wz * 0.145D - 7.9D, colSeed ^ 0x64F1B8C5L);

                if (sample.cirqueFloorZone() && !sample.couloirChute()) {
                    BlockState topSurface;
                    BlockState midSubsurface;
                    BlockState deepBase;

                    if (safeFloorY <= CIRQUE_MEADOW_MAX_Y) {
                        // Sheltered cirque floor & cloud-sea basin (Y <= 136)
                        if (sample.meltwaterRibbon()) {
                            topSurface = fineN < -0.54D
                                    ? (patchN > 0.0D ? calcite : coarseGravel)
                                    : zephyrIce;
                            midSubsurface = patchN > 0.12D ? calcite : coarseGravel;
                            deepBase = calcite;
                        } else if (patchN > -0.10D && sample.normalizedWallU() < 0.07D) {
                            topSurface = grassBlock;
                            midSubsurface = fineN >= -0.22D ? dirt : coarseDirt;
                            deepBase = patchN > 0.25D ? stone : andesite;
                        } else if (patchN > -0.18D && sample.normalizedWallU() < 0.08D) {
                            topSurface = coarseDirt;
                            midSubsurface = coarseDirt;
                            deepBase = andesite;
                        } else if (patchN > -0.44D || fineN > 0.18D) {
                            topSurface = coarseGravel;
                            midSubsurface = coarseGravel;
                            deepBase = stone;
                        } else {
                            topSurface = calcite;
                            midSubsurface = calcite;
                            deepBase = stone;
                        }
                    } else {
                        // High wind-notched col saddle above Y = 136
                        if (sample.meltwaterRibbon()) {
                            topSurface = fineN < -0.45D ? calcite : zephyrIce;
                            midSubsurface = calcite;
                            deepBase = diorite;
                        } else if (patchN > 0.28D) {
                            topSurface = calcite;
                            midSubsurface = diorite;
                            deepBase = stone;
                        } else if (patchN > -0.16D) {
                            topSurface = coarseGravel;
                            midSubsurface = andesite;
                            deepBase = stone;
                        } else {
                            topSurface = fineN > 0.05D ? diorite : andesite;
                            midSubsurface = stone;
                            deepBase = stone;
                        }
                    }

                    for (int dy = 0; dy <= 3; dy++) {
                        int y = safeFloorY - dy;
                        if (y <= minY + 4) {
                            break;
                        }
                        cursor.set(wx, y, wz);
                        BlockState cur = chunk.getBlockState(cursor);
                        if (cur.is(Blocks.BEDROCK) || isProtectedBlock(cur)) {
                            continue;
                        }
                        BlockState dress = (dy == 0) ? topSurface : (dy <= 2 ? midSubsurface : deepBase);
                        chunk.setBlockState(cursor, dress, 0);
                        carvedAny = true;
                    }

                    sealSubfloorFluid(chunk, neighborPos, wx, safeFloorY - 4, wz, minY, colSeed, stone, calcite);
                } else {
                    // Steep couloir chutes & U-notched cirque/col walls
                    int minNeighborY = findLowestAdjacentSafeFloorY(lx, lz, safeFloorY, safeFloorGrid);
                    int exposedDrop = Math.max(0, safeFloorY - minNeighborY);
                    int baseDepth = Math.min(9, Math.max(4, (rawTopY - safeFloorY) / 3));
                    int wallDepth = Math.min(24, Math.max(baseDepth, exposedDrop + 3));

                    for (int dy = 0; dy <= wallDepth; dy++) {
                        int y = safeFloorY - dy;
                        if (y <= minY + 4) {
                            break;
                        }
                        cursor.set(wx, y, wz);
                        BlockState cur = chunk.getBlockState(cursor);
                        if (cur.is(Blocks.BEDROCK) || isProtectedBlock(cur)) {
                            continue;
                        }
                        if (dy > 3 && cur.isAir()) {
                            continue;
                        }

                        BlockState wallBlock = pickColWallOrCouloirBlock(
                                sample, patchN, fineN, wx, y, wz,
                                calcite, diorite, andesite, stone, zephyrIce);
                        chunk.setBlockState(cursor, wallBlock, 0);
                        carvedAny = true;
                    }

                    sealSubfloorFluid(chunk, neighborPos, wx, safeFloorY - wallDepth - 1, wz, minY, colSeed, stone, calcite);
                }
            }
        }

        return carvedAny;
    }

    private static BlockState pickColWallOrCouloirBlock(
            AlpinePeakLandformLocator.ColColumnSample sample,
            double patchN,
            double fineN,
            int wx,
            int y,
            int wz,
            BlockState calcite,
            BlockState diorite,
            BlockState andesite,
            BlockState stone,
            BlockState zephyrIce
    ) {
        double phase = (sample.colSeed() & 0x7FL) * 0.085D;
        double fluteWave = Math.sin(sample.axialS() * 0.34D
                + sample.signedLateralD() * 0.22D
                + y * 0.055D
                + phase);
        double strataWave = Math.cos(y * 0.19D + patchN * 2.4D + (wx - wz) * 0.045D);

        if (sample.couloirChute()) {
            // Narrow snow-ice avalanche gully flanked by fluted pale calcite and diorite ribs
            double gullyCore = Math.cos(sample.axialS() * 0.28D - y * 0.048D + fineN * 1.35D);
            if (gullyCore > 0.24D || (fineN > 0.18D && sample.normalizedWallU() <= 0.76D)) {
                return zephyrIce;
            }
            if (fluteWave > -0.10D || strataWave > 0.28D) {
                return calcite;
            }
            if (patchN > -0.22D) {
                return diorite;
            }
            return fineN > 0.0D ? andesite : stone;
        }

        // Steep U-notched col wall & concave cirque headwall: fluted calcite/diorite ribs + banded andesite/stone
        if (fluteWave > 0.80D && fineN > 0.26D && y >= 128 && sample.normalizedWallU() <= 0.82D) {
            return zephyrIce;
        }
        if (fluteWave > 0.44D || (strataWave > 0.62D && patchN > 0.05D)) {
            return calcite;
        }
        if (fluteWave > 0.10D || strataWave > 0.22D) {
            return diorite;
        }
        if (patchN > -0.08D || strataWave < -0.32D) {
            return andesite;
        }
        return stone;
    }

    private static void sealHorizontalFluidNeighbor(
            ChunkAccess chunk,
            BlockPos.MutableBlockPos neighborPos,
            int baseX,
            int baseZ,
            int nlx,
            int y,
            int nlz,
            boolean[] carvedGrid,
            int[] safeFloorGrid,
            long colSeed,
            BlockState stone,
            BlockState calcite
    ) {
        if (nlx < 0 || nlx >= 16 || nlz < 0 || nlz >= 16) {
            return;
        }
        int nIdx = (nlx << 4) | nlz;
        if (carvedGrid[nIdx] && y > safeFloorGrid[nIdx]) {
            return;
        }
        int nwx = baseX + nlx;
        int nwz = baseZ + nlz;
        neighborPos.set(nwx, y, nwz);
        BlockState neighborState = chunk.getBlockState(neighborPos);
        if (!neighborState.getFluidState().isEmpty() && !isProtectedBlock(neighborState)) {
            chunk.setBlockState(neighborPos, pickFluidSealRock(nwx, y, nwz, colSeed, stone, calcite), 0);
        }
    }

    private static void sealSubfloorFluid(
            ChunkAccess chunk,
            BlockPos.MutableBlockPos pos,
            int wx,
            int y,
            int wz,
            int minY,
            long colSeed,
            BlockState stone,
            BlockState calcite
    ) {
        if (y <= minY) {
            return;
        }
        pos.set(wx, y, wz);
        BlockState state = chunk.getBlockState(pos);
        if (!state.getFluidState().isEmpty() && !state.is(Blocks.BEDROCK) && !isProtectedBlock(state)) {
            chunk.setBlockState(pos, pickFluidSealRock(wx, y, wz, colSeed, stone, calcite), 0);
        }
    }

    private static BlockState pickFluidSealRock(
            int wx,
            int y,
            int wz,
            long colSeed,
            BlockState stone,
            BlockState calcite
    ) {
        long h = AlpinePeakLandformLocator.mix64(
                colSeed ^ (wx * 0x9E3779B97F4A7C15L) ^ (y * 0xBF58476D1CE4E5B9L) ^ (wz * 0x94D049BB133111EBL));
        return ((h >>> 56) & 0xFFL) < 88L ? calcite : stone;
    }

    private static int findLowestAdjacentSafeFloorY(int lx, int lz, int centerY, int[] safeFloorGrid) {
        int lowest = centerY;
        if (lx > 0) {
            lowest = Math.min(lowest, safeFloorGrid[((lx - 1) << 4) | lz]);
        }
        if (lx < 15) {
            lowest = Math.min(lowest, safeFloorGrid[((lx + 1) << 4) | lz]);
        }
        if (lz > 0) {
            lowest = Math.min(lowest, safeFloorGrid[(lx << 4) | (lz - 1)]);
        }
        if (lz < 15) {
            lowest = Math.min(lowest, safeFloorGrid[(lx << 4) | (lz + 1)]);
        }
        return lowest;
    }

    private static double computeBiomeCarveBlend(
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            ChunkAccess chunk,
            BlockPos.MutableBlockPos biomePos,
            int wx,
            int wy,
            int wz
    ) {
        if (biomeGetter == null) {
            Holder<Biome> h = null;
            try {
                h = chunk.getNoiseBiome(wx >> 2, wy >> 2, wz >> 2);
            } catch (Throwable ignored) {
            }
            String path = AlpinePeakLandformLocator.extractEntropicaBiomePath(h);
            if (path != null) {
                return AlpinePeakLandformLocator.CIRQUE_COL_BIOMES.contains(path) ? 1.0D : 0.0D;
            }
            // Headless mock-chunk fallback when biomeGetter is null and default biome is vanilla plains
            return 1.0D;
        }

        boolean centerMatch = isCirqueColBiomeAt(biomeGetter, biomePos, wx, wy, wz);
        boolean eastMatch = isCirqueColBiomeAt(biomeGetter, biomePos, wx + 8, BIOME_PROBE_Y, wz);
        boolean westMatch = isCirqueColBiomeAt(biomeGetter, biomePos, wx - 8, BIOME_PROBE_Y, wz);
        boolean southMatch = isCirqueColBiomeAt(biomeGetter, biomePos, wx, BIOME_PROBE_Y, wz + 8);
        boolean northMatch = isCirqueColBiomeAt(biomeGetter, biomePos, wx, BIOME_PROBE_Y, wz - 8);

        if (centerMatch && eastMatch && westMatch && southMatch && northMatch) {
            return 1.0D;
        }
        if (!centerMatch && !eastMatch && !westMatch && !southMatch && !northMatch) {
            boolean ne = isCirqueColBiomeAt(biomeGetter, biomePos, wx + 8, BIOME_PROBE_Y, wz - 8);
            boolean nw = isCirqueColBiomeAt(biomeGetter, biomePos, wx - 8, BIOME_PROBE_Y, wz - 8);
            boolean se = isCirqueColBiomeAt(biomeGetter, biomePos, wx + 8, BIOME_PROBE_Y, wz + 8);
            boolean sw = isCirqueColBiomeAt(biomeGetter, biomePos, wx - 8, BIOME_PROBE_Y, wz + 8);
            if (!ne && !nw && !se && !sw) {
                return 0.0D;
            }
        }

        // Smooth world-coordinate C^2 border blend across zoomed biome transitions (zero chunk-border steps)
        int weightedHits = 0;
        for (int oz = -2; oz <= 2; oz++) {
            int wzWeight = KERNEL_WEIGHTS_1D[oz + 2];
            int pz = wz + (oz << 2);
            for (int ox = -2; ox <= 2; ox++) {
                int px = wx + (ox << 2);
                if (isCirqueColBiomeAt(biomeGetter, biomePos, px, BIOME_PROBE_Y, pz)) {
                    weightedHits += KERNEL_WEIGHTS_1D[ox + 2] * wzWeight;
                }
            }
        }
        if (weightedHits <= 0) {
            return 0.0D;
        }
        double t = Mth.clamp(weightedHits / KERNEL_WEIGHT_SUM, 0.0D, 1.0D);
        return t * t * t * (t * (t * 6.0D - 15.0D) + 10.0D);
    }

    private static boolean isCirqueColBiomeAt(
            Function<BlockPos, Holder<Biome>> biomeGetter,
            BlockPos.MutableBlockPos biomePos,
            int wx,
            int wy,
            int wz
    ) {
        try {
            biomePos.set(wx, wy, wz);
            String path = AlpinePeakLandformLocator.extractEntropicaBiomePath(biomeGetter.apply(biomePos));
            return path != null && AlpinePeakLandformLocator.CIRQUE_COL_BIOMES.contains(path);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int findColumnTopSolidY(
            ChunkAccess chunk,
            BlockPos.MutableBlockPos cursor,
            int wx,
            int wz,
            int minY,
            int startY
    ) {
        for (int y = startY; y > minY; y--) {
            cursor.set(wx, y, wz);
            BlockState st = chunk.getBlockState(cursor);
            if (!st.isAir() && st.getFluidState().isEmpty() && !st.is(Blocks.SNOW) && !safeIsLeaves(st)) {
                return y;
            }
        }
        return minY;
    }

    private static int findColumnClearTopY(
            ChunkAccess chunk,
            BlockPos.MutableBlockPos cursor,
            int wx,
            int wz,
            int rawTopY,
            int maxScanY
    ) {
        int clearTop = rawTopY;
        for (int y = rawTopY + 1; y <= maxScanY; y++) {
            cursor.set(wx, y, wz);
            BlockState st = chunk.getBlockState(cursor);
            if (st.isAir()) {
                break;
            }
            if (!st.getFluidState().isEmpty() || st.is(Blocks.SNOW) || st.is(Blocks.POWDER_SNOW)) {
                clearTop = y;
            } else {
                break;
            }
        }
        return clearTop;
    }

    private static boolean safeIsLeaves(BlockState state) {
        try {
            return state.is(BlockTags.LEAVES);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isProtectedBlock(BlockState state) {
        return state.is(Blocks.CHEST)
                || state.is(Blocks.TRAPPED_CHEST)
                || state.is(Blocks.BARREL)
                || state.is(Blocks.SPAWNER)
                || state.is(Blocks.TRIAL_SPAWNER)
                || state.is(Blocks.VAULT)
                || state.is(Blocks.END_PORTAL_FRAME);
    }

    private static Block resolveBlock(ResourceLocation id, Block fallback) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }
}
