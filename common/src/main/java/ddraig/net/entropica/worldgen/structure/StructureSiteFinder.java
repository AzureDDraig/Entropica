package ddraig.net.entropica.worldgen.structure;

import ddraig.net.entropica.worldgen.carver.AlpineLandformLocator;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Shared local-neighborhood site-search helper for Entropica {@link Structure}s.
 *
 * <p>Scans a deterministic 13-point spiral within {@code +-22} blocks of chunk center (keeping every piece
 * well inside vanilla's {@code 128}-block structure start limit), accounts for deterministic post-carve
 * elevations from {@link AlpineLandformLocator} (so structures discover flat carved U-valley &amp; wind-pass
 * floors and never float above carved terrain), verifies {@link Structure.GenerationContext#validBiome()},
 * and selects the flattest open pocket available.</p>
 */
public final class StructureSiteFinder {

    /** 13-point spiral within +-22 blocks for compact (<= 36x36) surface & coastal structures. */
    public static final int[][] SPIRAL_22 = {
            {0, 0},
            {-12, 0}, {12, 0}, {0, -12}, {0, 12},
            {-12, -12}, {12, -12}, {-12, 12}, {12, 12},
            {-22, 0}, {22, 0}, {0, -22}, {0, 22}
    };

    /** 9-point grid within +-16 blocks for large multi-room dungeons (keeping union <= 96 blocks from chunk center). */
    public static final int[][] SPIRAL_16 = {
            {0, 0},
            {-16, 0}, {16, 0}, {0, -16}, {0, 16},
            {-16, -16}, {16, -16}, {-16, 16}, {16, 16}
    };

    private StructureSiteFinder() {
    }

    public record SiteSample(
            int x,
            int z,
            int surfaceCenter,
            int floorCenter,
            int minSurface,
            int maxSurface,
            int minFloor,
            int maxFloor,
            int hNW,
            int hNE,
            int hSW,
            int hSE
    ) {
        public int surfaceRelief() {
            return this.maxSurface - this.minSurface;
        }

        public int floorRelief() {
            return this.maxFloor - this.minFloor;
        }
    }

    @Nullable
    public static Holder<Biome> sampleNoiseBiome(Structure.GenerationContext context, int blockX, int blockY, int blockZ) {
        try {
            ChunkGenerator gen = context.chunkGenerator();
            RandomState rs = context.randomState();
            if (gen == null || rs == null || rs.sampler() == null) {
                return null;
            }
            BiomeSource bs = gen.getBiomeSource();
            if (bs == null) {
                return null;
            }
            return bs.getNoiseBiome(
                    QuartPos.fromBlock(blockX),
                    QuartPos.fromBlock(blockY),
                    QuartPos.fromBlock(blockZ),
                    rs.sampler()
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Headless-safe biome validation matching vanilla {@code Structure.isValidBiome}.
     */
    public static boolean isValidStructureBiome(Structure.GenerationContext context, int blockX, int blockY, int blockZ) {
        try {
            Predicate<Holder<Biome>> validPred = context.validBiome();
            if (validPred == null) {
                return true;
            }
            Holder<Biome> biome = sampleNoiseBiome(context, blockX, blockY, blockZ);
            return biome == null || validPred.test(biome);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /**
     * Samples {@code ChunkGenerator.getFirstOccupiedHeight} and adjusts for deterministic {@link AlpineLandformLocator}
     * glacial U-valley and wind-scoured mountain pass carving so structures sit flush on post-carve terrain.
     */
    public static int samplePostCarveOccupiedHeight(
            Structure.GenerationContext context,
            int blockX,
            int blockZ,
            Heightmap.Types type
    ) {
        ChunkGenerator gen = context.chunkGenerator();
        LevelHeightAccessor heightAcc = context.heightAccessor();
        RandomState rs = context.randomState();
        int raw = gen.getFirstOccupiedHeight(blockX, blockZ, type, heightAcc, rs);
        Holder<Biome> biome = sampleNoiseBiome(context, blockX, raw, blockZ);
        return AlpineLandformLocator.adjustHeightForActiveCarvers(rs, context.seed(), biome, blockX, blockZ, raw);
    }

    /**
     * Searches the 13-point {@code +-22} neighborhood around {@code context.chunkPos()} for the flattest dry
     * inland/mountain site satisfying the given elevation, water-clearance, and slope bounds.
     */
    public static Optional<SiteSample> findBestDryLandSite(
            Structure.GenerationContext context,
            int radiusX,
            int radiusZ,
            int minSurfaceCenter,
            int maxSurfaceLimit,
            int minCornerFloor,
            int maxCenterWaterDepth,
            int maxCornerWaterDepth,
            int maxSurfaceRelief
    ) {
        ChunkPos chunkPos = context.chunkPos();
        int midX = chunkPos.getMiddleBlockX();
        int midZ = chunkPos.getMiddleBlockZ();

        SiteSample best = null;
        int bestScore = Integer.MAX_VALUE;

        for (int i = 0; i < SPIRAL_22.length; i++) {
            int cx = midX + SPIRAL_22[i][0];
            int cz = midZ + SPIRAL_22[i][1];

            int surfaceCenter = samplePostCarveOccupiedHeight(context, cx, cz, Heightmap.Types.WORLD_SURFACE_WG);
            if (surfaceCenter < minSurfaceCenter || surfaceCenter > maxSurfaceLimit) {
                continue;
            }
            int floorCenter = samplePostCarveOccupiedHeight(context, cx, cz, Heightmap.Types.OCEAN_FLOOR_WG);
            if (floorCenter < minCornerFloor || surfaceCenter - floorCenter > maxCenterWaterDepth) {
                continue;
            }
            if (!isValidStructureBiome(context, cx, surfaceCenter, cz)) {
                continue;
            }

            int hNW = samplePostCarveOccupiedHeight(context, cx - radiusX, cz - radiusZ, Heightmap.Types.WORLD_SURFACE_WG);
            int hNE = samplePostCarveOccupiedHeight(context, cx + radiusX, cz - radiusZ, Heightmap.Types.WORLD_SURFACE_WG);
            int hSW = samplePostCarveOccupiedHeight(context, cx - radiusX, cz + radiusZ, Heightmap.Types.WORLD_SURFACE_WG);
            int hSE = samplePostCarveOccupiedHeight(context, cx + radiusX, cz + radiusZ, Heightmap.Types.WORLD_SURFACE_WG);

            int fNW = samplePostCarveOccupiedHeight(context, cx - radiusX, cz - radiusZ, Heightmap.Types.OCEAN_FLOOR_WG);
            int fNE = samplePostCarveOccupiedHeight(context, cx + radiusX, cz - radiusZ, Heightmap.Types.OCEAN_FLOOR_WG);
            int fSW = samplePostCarveOccupiedHeight(context, cx - radiusX, cz + radiusZ, Heightmap.Types.OCEAN_FLOOR_WG);
            int fSE = samplePostCarveOccupiedHeight(context, cx + radiusX, cz + radiusZ, Heightmap.Types.OCEAN_FLOOR_WG);

            int minFloor = Math.min(floorCenter, Math.min(Math.min(fNW, fNE), Math.min(fSW, fSE)));
            if (minFloor < minCornerFloor) {
                continue;
            }
            if (hNW - fNW > maxCornerWaterDepth
                    || hNE - fNE > maxCornerWaterDepth
                    || hSW - fSW > maxCornerWaterDepth
                    || hSE - fSE > maxCornerWaterDepth) {
                continue;
            }

            int minSurface = Math.min(surfaceCenter, Math.min(Math.min(hNW, hNE), Math.min(hSW, hSE)));
            int maxSurface = Math.max(surfaceCenter, Math.max(Math.max(hNW, hNE), Math.max(hSW, hSE)));
            if (maxSurface > maxSurfaceLimit) {
                continue;
            }
            int relief = maxSurface - minSurface;
            if (relief > maxSurfaceRelief) {
                continue;
            }

            int maxFloor = Math.max(floorCenter, Math.max(Math.max(fNW, fNE), Math.max(fSW, fSE)));
            int score = relief * 4 + (i > 0 ? 1 : 0);
            if (score < bestScore) {
                bestScore = score;
                best = new SiteSample(
                        cx, cz, surfaceCenter, floorCenter,
                        minSurface, maxSurface, minFloor, maxFloor,
                        hNW, hNE, hSW, hSE);
                if (relief <= 3) {
                    break;
                }
            }
        }

        return Optional.ofNullable(best);
    }

    /**
     * Searches the 13-point {@code +-22} neighborhood around {@code context.chunkPos()} for coastal, bay, skerry,
     * or shallow-sea structure sites.
     */
    public static Optional<SiteSample> findBestCoastalOrMarineSite(
            Structure.GenerationContext context,
            int radiusX,
            int radiusZ,
            int minOceanFloor,
            int maxOceanFloor,
            int maxSurfaceLimit,
            int maxSurfaceRelief,
            int maxTotalSpan,
            int fixedAnchorOrZero
    ) {
        ChunkPos chunkPos = context.chunkPos();
        int midX = chunkPos.getMiddleBlockX();
        int midZ = chunkPos.getMiddleBlockZ();

        SiteSample best = null;
        int bestScore = Integer.MAX_VALUE;

        for (int i = 0; i < SPIRAL_22.length; i++) {
            int cx = midX + SPIRAL_22[i][0];
            int cz = midZ + SPIRAL_22[i][1];

            int surfaceCenter = samplePostCarveOccupiedHeight(context, cx, cz, Heightmap.Types.WORLD_SURFACE_WG);
            if (surfaceCenter > maxSurfaceLimit) {
                continue;
            }
            int floorCenter = samplePostCarveOccupiedHeight(context, cx, cz, Heightmap.Types.OCEAN_FLOOR_WG);
            if (floorCenter < minOceanFloor || floorCenter > maxOceanFloor) {
                continue;
            }
            int probeY = fixedAnchorOrZero > 0 ? fixedAnchorOrZero : surfaceCenter;
            if (!isValidStructureBiome(context, cx, probeY, cz)) {
                continue;
            }

            int hNW = samplePostCarveOccupiedHeight(context, cx - radiusX, cz - radiusZ, Heightmap.Types.WORLD_SURFACE_WG);
            int hNE = samplePostCarveOccupiedHeight(context, cx + radiusX, cz - radiusZ, Heightmap.Types.WORLD_SURFACE_WG);
            int hSW = samplePostCarveOccupiedHeight(context, cx - radiusX, cz + radiusZ, Heightmap.Types.WORLD_SURFACE_WG);
            int hSE = samplePostCarveOccupiedHeight(context, cx + radiusX, cz + radiusZ, Heightmap.Types.WORLD_SURFACE_WG);

            int fNW = samplePostCarveOccupiedHeight(context, cx - radiusX, cz - radiusZ, Heightmap.Types.OCEAN_FLOOR_WG);
            int fNE = samplePostCarveOccupiedHeight(context, cx + radiusX, cz - radiusZ, Heightmap.Types.OCEAN_FLOOR_WG);
            int fSW = samplePostCarveOccupiedHeight(context, cx - radiusX, cz + radiusZ, Heightmap.Types.OCEAN_FLOOR_WG);
            int fSE = samplePostCarveOccupiedHeight(context, cx + radiusX, cz + radiusZ, Heightmap.Types.OCEAN_FLOOR_WG);

            int minFloor = Math.min(floorCenter, Math.min(Math.min(fNW, fNE), Math.min(fSW, fSE)));
            int maxFloor = Math.max(floorCenter, Math.max(Math.max(fNW, fNE), Math.max(fSW, fSE)));
            if (minFloor < minOceanFloor || maxFloor > maxOceanFloor) {
                continue;
            }

            int minSurface = Math.min(surfaceCenter, Math.min(Math.min(hNW, hNE), Math.min(hSW, hSE)));
            int maxSurface = Math.max(surfaceCenter, Math.max(Math.max(hNW, hNE), Math.max(hSW, hSE)));
            if (maxSurface > maxSurfaceLimit) {
                continue;
            }
            int sRelief = maxSurface - minSurface;
            if (sRelief > maxSurfaceRelief || (maxSurface - minFloor) > maxTotalSpan) {
                continue;
            }

            int score = sRelief * 3 + (maxFloor - minFloor) + (i > 0 ? 1 : 0);
            if (score < bestScore) {
                bestScore = score;
                best = new SiteSample(
                        cx, cz, surfaceCenter, floorCenter,
                        minSurface, maxSurface, minFloor, maxFloor,
                        hNW, hNE, hSW, hSE);
                if (sRelief <= 2 && (maxFloor - minFloor) <= 4) {
                    break;
                }
            }
        }

        return Optional.ofNullable(best);
    }
}
