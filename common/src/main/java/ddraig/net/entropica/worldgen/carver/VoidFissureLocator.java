package ddraig.net.entropica.worldgen.carver;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.config.EntropicaConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReferenceArray;

/**
 * Deterministic biome-centered &amp; ridge-aligned tectonic fault locator shared by both
 * {@link VoidBedrockFissureCarver} and {@code VoidRiftVaultsStructure} for Biome #26
 * ({@code 3.26 Void-Cracked Alpine}).
 *
 * <p>Evaluates one {@code 8x8} chunk cell ({@code 128x128} blocks) per massif sector. When a live
 * {@link Climate.Sampler} is available, locates the interior centroid of the connected
 * {@code Void-Cracked Alpine} massif, aligns the fissure strike along the biome's 2D principal ridge
 * axis (PCA), and centers the chasm symmetrically between opposing biome borders so fissures carve
 * right down the heart of the mountain rather than clipping its outer edge.</p>
 */
public final class VoidFissureLocator {

    public static final int CELL_SIZE_CHUNKS = 8;
    public static final float DEFAULT_BASE_PROBABILITY = 0.35F;

    // Quantized Climate.TargetPoint bounds (1.0F == 10_000L) matching EntropicaBiomePlacements.VOID_CRACKED_ALPINE:
    // T in [-0.44, -0.15], H in [-1.00, -0.36], C in [0.44, 1.00], E in [-1.00, -0.38], |W| in [0.39, 1.00]
    private static final long MIN_TEMP_Q = -4400L;
    private static final long MAX_TEMP_Q = -1500L;
    private static final long MAX_HUMIDITY_Q = -3600L;
    private static final long MIN_CONT_Q = 4400L;
    private static final long MAX_EROSION_Q = -3800L;
    private static final long MIN_ABS_WEIRDNESS_Q = 3900L;

    private static final ResourceLocation SEED_ANCHOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_bedrock_fissure_seed_anchor");

    private static final int CELL_CACHE_MASK = 511;
    private static final AtomicReferenceArray<CellCacheEntry> CELL_CACHE =
            new AtomicReferenceArray<>(CELL_CACHE_MASK + 1);

    private record CellCacheEntry(
            long worldSeed,
            int samplerIdentity,
            int cellX,
            int cellZ,
            @Nullable FissureSpec candidate
    ) {
    }

    private VoidFissureLocator() {
    }

    public record FissureSpec(
            int originChunkX,
            int originChunkZ,
            double centerX,
            double centerZ,
            float yawRad,
            double halfLength,
            double rimHalfWidth,
            double bottomHalfWidth,
            long fissureSeed
    ) {
        /**
         * Axial signed coordinate along the fissure's primary strike vector {@code (cos(yaw), sin(yaw))}.
         */
        public double axialCoordinate(double blockX, double blockZ) {
            double dx = blockX - this.centerX;
            double dz = blockZ - this.centerZ;
            return dx * Math.cos(this.yawRad) + dz * Math.sin(this.yawRad);
        }

        /**
         * Subtle jagged tectonic fault bend perpendicular to the primary strike vector.
         * Guaranteed to evaluate to {@code 0.0D} at {@code s == 0.0D} so {@code (centerX, centerZ)}
         * lies dead-center on the carved fissure throat.
         */
        public double spineLateralBend(double s) {
            double freq1 = 0.052D + ((this.fissureSeed & 0xFFL) / 255.0D) * 0.022D;
            double freq2 = 0.135D + (((this.fissureSeed >>> 8) & 0xFFL) / 255.0D) * 0.035D;
            return Math.sin(s * freq1) * 2.15D + Math.sin(s * freq2) * 0.85D;
        }

        /**
         * Signed perpendicular offset from the undulating fault spine at axial coordinate {@code s}.
         */
        public double signedLateralDistance(double blockX, double blockZ, double s) {
            double dx = blockX - this.centerX;
            double dz = blockZ - this.centerZ;
            double rawNormal = -dx * Math.sin(this.yawRad) + dz * Math.cos(this.yawRad);
            return rawNormal - spineLateralBend(s);
        }

        /**
         * Closest point on the primary fissure segment within {@code [-maxAxialFraction * halfLength, +maxAxialFraction * halfLength]}.
         */
        public double[] projectClampedPoint(double blockX, double blockZ, double maxAxialFraction) {
            double s = axialCoordinate(blockX, blockZ);
            double limit = this.halfLength * Mth.clamp(maxAxialFraction, 0.0D, 1.0D);
            double clampedS = Mth.clamp(s, -limit, limit);
            double bend = spineLateralBend(clampedS);
            double cos = Math.cos(this.yawRad);
            double sin = Math.sin(this.yawRad);
            double px = this.centerX + clampedS * cos - bend * sin;
            double pz = this.centerZ + clampedS * sin + bend * cos;
            return new double[]{px, pz};
        }

        /**
         * Minimum horizontal distance from {@code (blockX, blockZ)} to this fissure's active segment.
         */
        public double distanceToSegment(double blockX, double blockZ) {
            double[] pt = projectClampedPoint(blockX, blockZ, 1.0D);
            return Math.hypot(blockX - pt[0], blockZ - pt[1]);
        }
    }

    /**
     * Resolves a deterministic 64-bit world seed shared identically between {@code CarvingContext.randomState()}
     * and {@code Structure.GenerationContext.randomState()}, falling back to {@code fallbackSeed} in headless tests.
     */
    public static long resolveCanonicalSeed(@Nullable RandomState randomState, long fallbackSeed) {
        if (randomState != null) {
            try {
                PositionalRandomFactory factory = randomState.getOrCreateRandomFactory(SEED_ANCHOR_ID);
                return factory.fromHashOf("void_fissure_canonical_world_seed").nextLong();
            } catch (Throwable ignored) {
            }
        }
        return fallbackSeed;
    }

    public static Optional<FissureSpec> isFissureOriginChunk(
            long worldSeed, int chunkX, int chunkZ, float baseProbability
    ) {
        return isFissureOriginChunk(worldSeed, null, chunkX, chunkZ, baseProbability);
    }

    /**
     * Evaluates whether {@code (chunkX, chunkZ)} is the deterministic fissure origin chunk for its {@code 8x8} cell,
     * honouring {@link EntropicaConfig#ENABLE_VOID_FISSURE_CARVER} and {@link EntropicaConfig#VOID_FISSURE_FREQUENCY_PERCENT}.
     */
    public static Optional<FissureSpec> isFissureOriginChunk(
            long worldSeed, @Nullable Climate.Sampler sampler, int chunkX, int chunkZ, float baseProbability
    ) {
        int cellX = Math.floorDiv(chunkX, CELL_SIZE_CHUNKS);
        int cellZ = Math.floorDiv(chunkZ, CELL_SIZE_CHUNKS);
        Optional<FissureSpec> cellOpt = computeActiveCellFissure(worldSeed, sampler, cellX, cellZ, baseProbability);
        if (cellOpt.isEmpty()) {
            return Optional.empty();
        }
        FissureSpec spec = cellOpt.get();
        if (spec.originChunkX() != chunkX || spec.originChunkZ() != chunkZ) {
            return Optional.empty();
        }
        return cellOpt;
    }

    public static Optional<FissureSpec> findNearestFissureForChunk(
            long worldSeed, int chunkX, int chunkZ, float baseProbability
    ) {
        return findNearestFissureForChunk(worldSeed, null, chunkX, chunkZ, baseProbability);
    }

    /**
     * Scans the {@code 3x3} neighborhood of {@code 8x8} chunk cells around {@code (chunkX, chunkZ)} and returns
     * the nearest active {@link FissureSpec}.
     */
    public static Optional<FissureSpec> findNearestFissureForChunk(
            long worldSeed, @Nullable Climate.Sampler sampler, int chunkX, int chunkZ, float baseProbability
    ) {
        if (!EntropicaConfig.ENABLE_VOID_FISSURE_CARVER.get()
                || EntropicaConfig.VOID_FISSURE_FREQUENCY_PERCENT.get() <= 0
                || baseProbability <= 0.0F) {
            return Optional.empty();
        }

        int centerCellX = Math.floorDiv(chunkX, CELL_SIZE_CHUNKS);
        int centerCellZ = Math.floorDiv(chunkZ, CELL_SIZE_CHUNKS);
        double midX = chunkX * 16.0D + 8.0D;
        double midZ = chunkZ * 16.0D + 8.0D;

        FissureSpec best = null;
        double bestDist = Double.POSITIVE_INFINITY;

        for (int dcx = -1; dcx <= 1; dcx++) {
            for (int dcz = -1; dcz <= 1; dcz++) {
                Optional<FissureSpec> verified = computeActiveCellFissure(
                        worldSeed, sampler, centerCellX + dcx, centerCellZ + dcz, baseProbability);
                if (verified.isPresent()) {
                    FissureSpec spec = verified.get();
                    double dist = spec.distanceToSegment(midX, midZ);
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = spec;
                    }
                }
            }
        }
        return Optional.ofNullable(best);
    }

    public static List<FissureSpec> findFissuresReachingChunk(
            long worldSeed, int targetChunkX, int targetChunkZ, float baseProbability
    ) {
        return findFissuresReachingChunk(worldSeed, null, targetChunkX, targetChunkZ, baseProbability);
    }

    /**
     * Collects all active {@link FissureSpec}s in the surrounding cell neighborhood whose horizontal
     * envelope (including the wide {@code Void Stone} surface collar &amp; rounded end caps) can reach
     * {@code (targetChunkX, targetChunkZ)}.
     */
    public static List<FissureSpec> findFissuresReachingChunk(
            long worldSeed, @Nullable Climate.Sampler sampler, int targetChunkX, int targetChunkZ, float baseProbability
    ) {
        List<FissureSpec> result = new ArrayList<>(4);
        if (!EntropicaConfig.ENABLE_VOID_FISSURE_CARVER.get()
                || EntropicaConfig.VOID_FISSURE_FREQUENCY_PERCENT.get() <= 0
                || baseProbability <= 0.0F) {
            return result;
        }

        int centerCellX = Math.floorDiv(targetChunkX, CELL_SIZE_CHUNKS);
        int centerCellZ = Math.floorDiv(targetChunkZ, CELL_SIZE_CHUNKS);
        double midX = targetChunkX * 16.0D + 8.0D;
        double midZ = targetChunkZ * 16.0D + 8.0D;

        for (int dcx = -2; dcx <= 2; dcx++) {
            for (int dcz = -2; dcz <= 2; dcz++) {
                Optional<FissureSpec> verified = computeActiveCellFissure(
                        worldSeed, sampler, centerCellX + dcx, centerCellZ + dcz, baseProbability);
                if (verified.isPresent()) {
                    FissureSpec spec = verified.get();
                    if (Math.abs(spec.originChunkX() - targetChunkX) > 8
                            || Math.abs(spec.originChunkZ() - targetChunkZ) > 8) {
                        continue;
                    }
                    double maxReach = spec.rimHalfWidth() + 24.5D;
                    if (spec.distanceToSegment(midX, midZ) <= maxReach) {
                        result.add(spec);
                    }
                }
            }
        }
        return result;
    }

    private static Optional<FissureSpec> computeActiveCellFissure(
            long worldSeed, @Nullable Climate.Sampler sampler, int cellX, int cellZ, float baseProbability
    ) {
        if (!EntropicaConfig.ENABLE_VOID_FISSURE_CARVER.get()) {
            return Optional.empty();
        }
        int freqPct = EntropicaConfig.VOID_FISSURE_FREQUENCY_PERCENT.get();
        if (freqPct <= 0 || baseProbability <= 0.0F) {
            return Optional.empty();
        }

        FissureSpec candidate = (sampler != null)
                ? computeClimateCenteredCellCandidate(worldSeed, sampler, cellX, cellZ)
                : computeCellCandidateUnchecked(worldSeed, cellX, cellZ);
        if (candidate == null) {
            return Optional.empty();
        }

        float scaledProb = Mth.clamp(baseProbability * (freqPct / 100.0F), 0.0F, 1.0F);
        double cellSpawnChance = (scaledProb >= 1.0F)
                ? 1.0D
                : (1.0D - Math.pow(1.0D - scaledProb, 10.0D));

        double roll = unitDouble(mix64(candidate.fissureSeed() ^ 0x6A09E667F3BCC909L));
        if (roll >= cellSpawnChance) {
            return Optional.empty();
        }
        return Optional.of(candidate);
    }

    /**
     * Computes (and caches lock-free) the biome-centered, ridge-aligned {@link FissureSpec} for {@code (cellX, cellZ)}
     * using {@code sampler}, returning {@code null} when the cell contains no substantive {@code Void-Cracked Alpine}
     * interior or belongs merely to a thin outer edge of a neighboring cell's massif.
     */
    @Nullable
    private static FissureSpec computeClimateCenteredCellCandidate(
            long worldSeed, Climate.Sampler sampler, int cellX, int cellZ
    ) {
        int samplerId = System.identityHashCode(sampler);
        int slot = (int) (mix64(worldSeed ^ (cellX * 0x9E3779B97F4A7C15L) ^ (cellZ * 0xBF58476D1CE4E5B9L) ^ samplerId)
                & CELL_CACHE_MASK);
        CellCacheEntry cached = CELL_CACHE.get(slot);
        if (cached != null
                && cached.worldSeed == worldSeed
                && cached.samplerIdentity == samplerId
                && cached.cellX == cellX
                && cached.cellZ == cellZ) {
            return cached.candidate;
        }

        FissureSpec computed = buildClimateCenteredSpec(worldSeed, sampler, cellX, cellZ);
        CELL_CACHE.set(slot, new CellCacheEntry(worldSeed, samplerId, cellX, cellZ, computed));
        return computed;
    }

    @Nullable
    private static FissureSpec buildClimateCenteredSpec(
            long worldSeed, Climate.Sampler sampler, int cellX, int cellZ
    ) {
        FissureSpec base = computeCellCandidateUnchecked(worldSeed, cellX, cellZ);
        int cellMinChunkX = cellX * CELL_SIZE_CHUNKS;
        int cellMinChunkZ = cellZ * CELL_SIZE_CHUNKS;
        int cellMinBlockX = cellMinChunkX * 16;
        int cellMinBlockZ = cellMinChunkZ * 16;

        // 1. Scan all 8x8 chunk centers in this 128x128 cell to locate the deepest Void-Cracked Alpine interior point
        int inCellMatches = 0;
        double peakScore = 0.0D;
        int peakX = cellMinBlockX + 64;
        int peakZ = cellMinBlockZ + 64;
        int peakWeirdSign = 1;

        for (int iz = 0; iz < CELL_SIZE_CHUNKS; iz++) {
            int wz = cellMinBlockZ + iz * 16 + 8;
            for (int ix = 0; ix < CELL_SIZE_CHUNKS; ix++) {
                int wx = cellMinBlockX + ix * 16 + 8;
                Climate.TargetPoint tp = sampler.sample(wx >> 2, 0, wz >> 2);
                double score = evaluateVoidCrackedAlpineInteriorWeight(tp, 0);
                if (score > 0.0D) {
                    inCellMatches++;
                    if (score > peakScore) {
                        peakScore = score;
                        peakX = wx;
                        peakZ = wz;
                        peakWeirdSign = tp.weirdness() >= 0L ? 1 : -1;
                    }
                }
            }
        }

        if (inCellMatches == 0) {
            return null;
        }

        // 2. Sample a 13x13 window (12-block spacing = [-72..+72] blocks) around (peakX, peakZ) locked to the
        //    same Weirdness ridge sign so +W and -W ridges across a valley are never blended together!
        double sumW = 0.0D;
        double sumX = 0.0D;
        double sumZ = 0.0D;
        int windowCount = 0;
        final int gridRadius = 6;
        final int stepBlocks = 12;
        final int nSamples = (gridRadius * 2 + 1) * (gridRadius * 2 + 1);
        double[] sampleX = new double[nSamples];
        double[] sampleZ = new double[nSamples];
        double[] sampleW = new double[nSamples];

        for (int dz = -gridRadius; dz <= gridRadius; dz++) {
            int wz = peakZ + dz * stepBlocks;
            for (int dx = -gridRadius; dx <= gridRadius; dx++) {
                int wx = peakX + dx * stepBlocks;
                Climate.TargetPoint tp = sampler.sample(wx >> 2, 0, wz >> 2);
                double w = evaluateVoidCrackedAlpineInteriorWeight(tp, peakWeirdSign);
                if (w > 0.0D) {
                    sampleX[windowCount] = wx;
                    sampleZ[windowCount] = wz;
                    sampleW[windowCount] = w;
                    windowCount++;
                    sumW += w;
                    sumX += w * wx;
                    sumZ += w * wz;
                }
            }
        }

        if (windowCount < 3 || sumW <= 1.0e-5D) {
            return null;
        }

        double meanX = sumX / sumW;
        double meanZ = sumZ / sumW;

        // If this cell only grazes < 6 edge chunks of a massif whose true centroid sits inside a neighboring cell,
        // yield to that neighboring cell so the massif gets ONE dead-center fissure rather than an extra edge fragment.
        int centroidCellX = Math.floorDiv(Mth.floor(meanX), CELL_SIZE_CHUNKS * 16);
        int centroidCellZ = Math.floorDiv(Mth.floor(meanZ), CELL_SIZE_CHUNKS * 16);
        if ((centroidCellX != cellX || centroidCellZ != cellZ) && inCellMatches < 6) {
            Climate.TargetPoint centroidTp = sampler.sample(Mth.floor(meanX) >> 2, 0, Mth.floor(meanZ) >> 2);
            if (evaluateVoidCrackedAlpineInteriorWeight(centroidTp, peakWeirdSign) > 0.0D) {
                return null;
            }
        }

        // Clamp anchor within [cellMin + 16 .. cellMax - 16] and snap to nearest interior sample if needed
        double anchorX = Mth.clamp(meanX, cellMinBlockX + 16.0D, cellMinBlockX + CELL_SIZE_CHUNKS * 16.0D - 16.0D);
        double anchorZ = Mth.clamp(meanZ, cellMinBlockZ + 16.0D, cellMinBlockZ + CELL_SIZE_CHUNKS * 16.0D - 16.0D);
        Climate.TargetPoint anchorTp = sampler.sample(Mth.floor(anchorX) >> 2, 0, Mth.floor(anchorZ) >> 2);
        if (evaluateVoidCrackedAlpineInteriorWeight(anchorTp, peakWeirdSign) <= 0.0D) {
            double bestDistSq = Double.POSITIVE_INFINITY;
            for (int i = 0; i < windowCount; i++) {
                double sx = sampleX[i];
                double sz = sampleZ[i];
                if (sx < cellMinBlockX + 8.0D || sx > cellMinBlockX + CELL_SIZE_CHUNKS * 16.0D - 8.0D
                        || sz < cellMinBlockZ + 8.0D || sz > cellMinBlockZ + CELL_SIZE_CHUNKS * 16.0D - 8.0D) {
                    continue;
                }
                double dSq = (sx - anchorX) * (sx - anchorX) + (sz - anchorZ) * (sz - anchorZ);
                if (dSq < bestDistSq) {
                    bestDistSq = dSq;
                    anchorX = sx;
                    anchorZ = sz;
                }
            }
        }

        // 3. Compute 2D weighted covariance principal axis (ridge orientation)
        double covXX = 0.0D;
        double covZZ = 0.0D;
        double covXZ = 0.0D;
        for (int i = 0; i < windowCount; i++) {
            double w = sampleW[i];
            double dx = sampleX[i] - anchorX;
            double dz = sampleZ[i] - anchorZ;
            covXX += w * dx * dx;
            covZZ += w * dz * dz;
            covXZ += w * dx * dz;
        }

        double trace = covXX + covZZ;
        double anisotropy = (trace > 1.0D) ? (Math.hypot(2.0D * covXZ, covXX - covZZ) / trace) : 0.0D;
        float yawRad;
        if (anisotropy >= 0.08D) {
            double pcaYaw = 0.5D * Math.atan2(2.0D * covXZ, covXX - covZZ);
            double jitter = (unitDouble(mix64(base.fissureSeed() ^ 0x3C6EF372FE94F82BL)) - 0.5D) * 0.24D; // +/- ~7 deg
            yawRad = wrapHalfPiToPi((float) (pcaYaw + jitter));
        } else {
            yawRad = base.yawRad();
        }

        double ux = Math.cos(yawRad);
        double uz = Math.sin(yawRad);
        double nx = -uz;
        double nz = ux;

        // 4. Symmetric lateral & axial re-centering inside the biome boundaries!
        double dRight = rayMarchBiomeExtent(sampler, anchorX, anchorZ, nx, nz, peakWeirdSign, 4.0D, 48.0D);
        double dLeft = rayMarchBiomeExtent(sampler, anchorX, anchorZ, -nx, -nz, peakWeirdSign, 4.0D, 48.0D);
        double latShift = Mth.clamp(0.5D * (dRight - dLeft), -24.0D, 24.0D);
        double midX = anchorX + nx * latShift;
        double midZ = anchorZ + nz * latShift;

        double dFwd = rayMarchBiomeExtent(sampler, midX, midZ, ux, uz, peakWeirdSign, 6.0D, 78.0D);
        double dBack = rayMarchBiomeExtent(sampler, midX, midZ, -ux, -uz, peakWeirdSign, 6.0D, 78.0D);
        double totalAxialSpan = dFwd + dBack;
        if (totalAxialSpan < 38.0D || (dRight + dLeft) < 22.0D) {
            // Skip tiny stray noise slivers where a full tectonic chasm + Void Stone collar cannot fit cleanly
            return null;
        }

        double axialShift = Mth.clamp(0.5D * (dFwd - dBack), -28.0D, 28.0D);
        double centerX = midX + ux * axialShift;
        double centerZ = midZ + uz * axialShift;

        // Re-verify actual symmetric forward/backward clearance from final centered midpoint
        double finalFwd = rayMarchBiomeExtent(sampler, centerX, centerZ, ux, uz, peakWeirdSign, 6.0D, 78.0D);
        double finalBack = rayMarchBiomeExtent(sampler, centerX, centerZ, -ux, -uz, peakWeirdSign, 6.0D, 78.0D);
        double minArm = Math.min(finalFwd, finalBack);
        if (minArm < 20.0D) {
            return null;
        }

        // Leave a 9-block interior margin inside the biome beyond +/-halfLength so the 6-7.5 block Void Stone
        // end-collar wraps completely inside Void-Cracked Alpine without clipping into neighboring biomes!
        double maxSafeHalfLen = Math.max(22.0D, minArm - 9.0D);
        double desiredHalfLen = 46.0D + unitDouble(mix64(base.fissureSeed() ^ 0xA5A5A5A55A5A5A5AL)) * 16.0D; // 46..62
        double halfLength = Mth.clamp(Math.min(desiredHalfLen, maxSafeHalfLen), 22.0D, 62.0D);

        // Scale rim half-width proportionally on narrower alpine ridges while keeping flagship massifs bold (6.0..8.4)
        double lateralBudget = Math.max(12.0D, Math.min(dRight, dLeft) + Math.abs(latShift) * 0.5D);
        double desiredRimHalf = 6.0D + unitDouble(mix64(base.fissureSeed() ^ 0x517CC1B727220A95L)) * 2.4D;
        double rimHalfWidth = Mth.clamp(Math.min(desiredRimHalf, lateralBudget - 7.0D), 4.6D, 8.4D);
        double bottomHalfWidth = Mth.clamp(base.bottomHalfWidth(), 2.3D, Math.max(2.5D, rimHalfWidth * 0.48D));

        int originChunkX = Math.floorDiv(Mth.floor(centerX), 16);
        int originChunkZ = Math.floorDiv(Mth.floor(centerZ), 16);

        return new FissureSpec(
                originChunkX,
                originChunkZ,
                centerX,
                centerZ,
                yawRad,
                halfLength,
                rimHalfWidth,
                bottomHalfWidth,
                base.fissureSeed()
        );
    }

    private static double rayMarchBiomeExtent(
            Climate.Sampler sampler,
            double startX,
            double startZ,
            double dirX,
            double dirZ,
            int weirdSign,
            double step,
            double maxDist
    ) {
        double lastInside = 0.0D;
        for (double d = step; d <= maxDist; d += step) {
            int wx = Mth.floor(startX + dirX * d);
            int wz = Mth.floor(startZ + dirZ * d);
            Climate.TargetPoint tp = sampler.sample(wx >> 2, 0, wz >> 2);
            if (evaluateVoidCrackedAlpineInteriorWeight(tp, weirdSign) > 0.0D) {
                lastInside = d;
            } else {
                break;
            }
        }
        return lastInside;
    }

    /**
     * Returns {@code <= 0.0D} outside {@code Void-Cracked Alpine}; inside {@code Void-Cracked Alpine}, returns a
     * smooth interior centrality weight peaking deep inside the biome and along high alpine ridge crests.
     */
    private static double evaluateVoidCrackedAlpineInteriorWeight(Climate.TargetPoint tp, int requiredWeirdSign) {
        long t = tp.temperature();
        if (t < MIN_TEMP_Q || t > MAX_TEMP_Q) {
            return 0.0D;
        }
        long h = tp.humidity();
        if (h > MAX_HUMIDITY_Q) {
            return 0.0D;
        }
        long c = tp.continentalness();
        if (c < MIN_CONT_Q) {
            return 0.0D;
        }
        long e = tp.erosion();
        if (e > MAX_EROSION_Q) {
            return 0.0D;
        }
        long w = tp.weirdness();
        if (requiredWeirdSign > 0 && w < MIN_ABS_WEIRDNESS_Q) {
            return 0.0D;
        }
        if (requiredWeirdSign < 0 && w > -MIN_ABS_WEIRDNESS_Q) {
            return 0.0D;
        }
        long absW = Math.abs(w);
        if (absW < MIN_ABS_WEIRDNESS_Q) {
            return 0.0D;
        }

        // Normalized distance from each active inter-biome boundary (0 at boundary -> 1 deep inside):
        double mTemp = Math.min(t - MIN_TEMP_Q, MAX_TEMP_Q - t) / 1450.0D;
        double mHum = Math.min(1.0D, (MAX_HUMIDITY_Q - h) / 1800.0D);
        double mCont = Math.min(1.0D, (c - MIN_CONT_Q) / 1800.0D);
        double mEro = Math.min(1.0D, (MAX_EROSION_Q - e) / 1800.0D);
        double mWeird = Math.min(1.0D, (absW - MIN_ABS_WEIRDNESS_Q) / 1600.0D);

        double minMargin = Math.max(0.02D, Math.min(mTemp, Math.min(Math.min(mHum, mCont), Math.min(mEro, mWeird))));
        double crestBonus = 1.0D
                + 0.30D * Mth.clamp((absW - 4500.0D) / 3500.0D, 0.0D, 1.0D)
                + 0.25D * Mth.clamp((-4500.0D - e) / 3500.0D, 0.0D, 1.0D);
        return Math.pow(minMargin, 1.35D) * crestBonus;
    }

    private static float wrapHalfPiToPi(float rad) {
        double r = rad % Math.PI;
        if (r < 0.0D) {
            r += Math.PI;
        }
        return (float) r;
    }

    /**
     * Deterministic geometric spec for an {@code 8x8} cell prior to climate centering or probability gating.
     */
    public static FissureSpec computeCellCandidateUnchecked(long worldSeed, int cellX, int cellZ) {
        long s0 = mix64(worldSeed ^ (cellX * 0x9E3779B97F4A7C15L) ^ (cellZ * 0xBF58476D1CE4E5B9L) ^ 0x260326F155D0L);
        long s1 = mix64(s0 + 0x9E3779B97F4A7C15L);
        long s2 = mix64(s1 + 0x9E3779B97F4A7C15L);
        long s3 = mix64(s2 + 0x9E3779B97F4A7C15L);
        long s4 = mix64(s3 + 0x9E3779B97F4A7C15L);
        long s5 = mix64(s4 + 0x9E3779B97F4A7C15L);

        int localChunkX = Math.floorMod(s0, CELL_SIZE_CHUNKS);
        int localChunkZ = Math.floorMod(s0 >>> 16, CELL_SIZE_CHUNKS);
        int originChunkX = cellX * CELL_SIZE_CHUNKS + localChunkX;
        int originChunkZ = cellZ * CELL_SIZE_CHUNKS + localChunkZ;

        double centerX = originChunkX * 16.0D + 3.0D + unitDouble(s1) * 10.0D;
        double centerZ = originChunkZ * 16.0D + 3.0D + unitDouble(s2) * 10.0D;
        float yawRad = (float) (unitDouble(s3) * Math.PI);
        double halfLength = 46.0D + unitDouble(s4) * 16.0D; // 46.0..62.0 -> 92..124 total length
        double rimHalfWidth = 6.0D + unitDouble(mix64(s4 ^ 0x517CC1B727220A95L)) * 2.2D; // 6.0..8.2
        double bottomHalfWidth = 2.4D + unitDouble(s5) * 1.3D; // 2.4..3.7

        return new FissureSpec(
                originChunkX,
                originChunkZ,
                centerX,
                centerZ,
                yawRad,
                halfLength,
                rimHalfWidth,
                bottomHalfWidth,
                mix64(s5 ^ 0x94D049BB133111EBL)
        );
    }

    static long mix64(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    static double unitDouble(long mixed) {
        return ((mixed >>> 11) * 0x1.0p-53D);
    }
}
