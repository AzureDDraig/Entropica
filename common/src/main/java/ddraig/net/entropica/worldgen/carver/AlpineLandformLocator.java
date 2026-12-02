package ddraig.net.entropica.worldgen.carver;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.config.EntropicaConfig;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReferenceArray;

/**
 * Shared deterministic multi-chunk spline landform solver for Entropica's two alpine terrain carvers:
 * <ul>
 *   <li><b>Carver 1 ({@code entropica:alpine_glacial_valley})</b>: Sweeping flat-floored U-shaped glacial
 *       valleys &amp; semicircular upper cirque amphitheaters framed by sheer peaks.</li>
 *   <li><b>Carver 2 ({@code entropica:storm_wind_pass})</b>: Deep wind-scoured mountain cols/saddles,
 *       steep couloir chutes, and flat cliff-shoulder overlook shelves slicing across high ridges.</li>
 * </ul>
 *
 * <p>Shared by both {@code WorldCarver}s during {@code ChunkStatus.CARVERS} and {@code StructureSiteFinder}
 * during {@code ChunkStatus.STRUCTURE_STARTS} so landmarks discover flat carved valley/pass pockets and
 * anchor flush onto the carved floor without floating.</p>
 */
public final class AlpineLandformLocator {

    public static final int VALLEY_CELL_CHUNKS = 9; // 144x144 blocks
    public static final int PASS_CELL_CHUNKS = 7;   // 112x112 blocks

    public static final float DEFAULT_VALLEY_PROBABILITY = 0.48F;
    public static final float DEFAULT_PASS_PROBABILITY = 0.52F;

    public static final Set<String> GLACIAL_VALLEY_BIOMES = Set.of(
            "storm_swept_ridges",
            "spore_wood_alpine",
            "mirage_crags",
            "amber_pine_vale",
            "astral_valleys",
            "aura_alpine",
            "luminous_crags",
            "void_cracked_alpine",
            "aura_glazed_peak",
            "silent_fjord"
    );

    public static final Set<String> STORM_PASS_BIOMES = Set.of(
            "storm_swept_ridges",
            "mirage_crags",
            "dust_scoured_alpine",
            "blood_stone_ridges",
            "aura_alpine",
            "lightning_peak",
            "shaded_ridge",
            "cragged_scree",
            "luminous_crags"
    );

    private static final ResourceLocation SEED_ANCHOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "alpine_landform_carver_seed_anchor");

    private static final int CACHE_MASK = 511;
    private static final AtomicReferenceArray<ValleyCacheEntry> VALLEY_CACHE =
            new AtomicReferenceArray<>(CACHE_MASK + 1);
    private static final AtomicReferenceArray<PassCacheEntry> PASS_CACHE =
            new AtomicReferenceArray<>(CACHE_MASK + 1);

    private record ValleyCacheEntry(long worldSeed, int cellX, int cellZ, int probKey, @Nullable ValleySpec spec) {}
    private record PassCacheEntry(long worldSeed, int cellX, int cellZ, int probKey, @Nullable WindPassSpec spec) {}

    private AlpineLandformLocator() {}

    public record CarveProfileSample(
            int targetTopY,
            boolean carved,
            boolean floorZone,
            boolean overlookShelf,
            double normalizedWallU,
            double axialS,
            double signedLateralD,
            long landformSeed
    ) {
        public static CarveProfileSample uncarved(int rawTopY) {
            return new CarveProfileSample(rawTopY, false, false, false, 1.0D, 0.0D, 0.0D, 0L);
        }
    }

    /**
     * Sweeping curved Glacial U-Valley with an upper Cirque Amphitheater bowl at {@code s ~ -halfLength}
     * and a gently sloping flat valley floor opening at {@code s ~ +halfLength}.
     */
    public record ValleySpec(
            int originChunkX,
            int originChunkZ,
            double centerX,
            double centerZ,
            float yawRad,
            double halfLength,
            double flatHalfWidth,
            double wallSpan,
            double headFloorY,
            double mouthDrop,
            long valleySeed
    ) {
        public double axialS(double wx, double wz) {
            double dx = wx - this.centerX;
            double dz = wz - this.centerZ;
            return dx * Math.cos(this.yawRad) + dz * Math.sin(this.yawRad);
        }

        public double spineBend(double s) {
            double f1 = 0.028D + ((this.valleySeed & 0xFFL) / 255.0D) * 0.012D;
            double f2 = 0.071D + (((this.valleySeed >>> 8) & 0xFFL) / 255.0D) * 0.018D;
            double p1 = ((this.valleySeed >>> 16) & 0xFFL) * 0.0246D;
            return Math.sin(s * f1 + p1) * 7.2D + Math.sin(s * f2) * 2.2D;
        }

        public double signedLateralD(double wx, double wz, double s) {
            double dx = wx - this.centerX;
            double dz = wz - this.centerZ;
            double rawN = -dx * Math.sin(this.yawRad) + dz * Math.cos(this.yawRad);
            return rawN - spineBend(s);
        }

        public boolean mayReachChunk(int chunkX, int chunkZ) {
            double mx = (chunkX << 4) + 8.0D;
            double mz = (chunkZ << 4) + 8.0D;
            double s = axialS(mx, mz);
            if (s < -this.halfLength - 34.0D || s > this.halfLength + 36.0D) {
                return false;
            }
            double cs = Mth.clamp(s, -this.halfLength, this.halfLength);
            double d = Math.abs(signedLateralD(mx, mz, cs));
            return d <= (this.flatHalfWidth + 5.0D + this.wallSpan + 20.0D);
        }

        public CarveProfileSample evaluateColumn(double wx, double wz, int rawTopY, boolean isFjord) {
            if (rawTopY < (isFjord ? 72 : 90)) {
                return CarveProfileSample.uncarved(rawTopY);
            }
            double s = axialS(wx, wz);
            double cirqueCenterS = -this.halfLength * 0.62D;
            double mouthEndS = this.halfLength + 18.0D;
            if (s > mouthEndS) {
                return CarveProfileSample.uncarved(rawTopY);
            }

            double clampedS = Mth.clamp(s, cirqueCenterS, this.halfLength);
            double signedD = signedLateralD(wx, wz, clampedS);
            double absD = Math.abs(signedD);

            // Cirque amphitheater bowl expansion near the upper headwall
            double cirqueFactor = 0.0D;
            if (s <= cirqueCenterS + 22.0D) {
                cirqueFactor = 1.0D - Mth.clamp((s - (cirqueCenterS - 4.0D)) / 26.0D, 0.0D, 1.0D);
            }
            double effFlatHalf = this.flatHalfWidth + 4.4D * cirqueFactor;
            double effWallSpan = this.wallSpan + 2.5D * cirqueFactor;

            double effDist;
            if (s < cirqueCenterS) {
                // Semicircular cirque amphitheater headwall behind cirqueCenterS
                double axialBack = cirqueCenterS - s;
                effDist = Math.hypot(axialBack, absD);
            } else {
                effDist = absD;
            }

            if (effDist >= effFlatHalf + effWallSpan) {
                return CarveProfileSample.uncarved(rawTopY);
            }

            // Smooth mouth feather over [halfLength * 0.72 .. mouthEndS] so valley opens naturally without a step
            double mouthFeather = 1.0D;
            double featherStart = this.halfLength * 0.72D;
            if (s > featherStart) {
                double mu = Mth.clamp((s - featherStart) / (mouthEndS - featherStart), 0.0D, 1.0D);
                mouthFeather = 1.0D - (mu * mu * (3.0D - 2.0D * mu));
            }
            if (mouthFeather <= 0.01D) {
                return CarveProfileSample.uncarved(rawTopY);
            }

            double longFrac = Mth.clamp((s + this.halfLength) / (2.0D * this.halfLength), 0.0D, 1.0D);
            double floorBase = this.headFloorY - this.mouthDrop * longFrac - (isFjord ? 18.0D : 0.0D);
            floorBase = Math.max(isFjord ? 68.0D : 86.0D, floorBase);

            // Subtle < 0.85m natural glacial outwash micro-ripple
            double ripple = Math.sin(wx * 0.085D + wz * 0.065D) * 0.45D
                    + Math.cos(wx * 0.041D - wz * 0.053D) * 0.35D;

            double unfeatheredTarget;
            double wallU;
            boolean inFloor;
            if (effDist <= effFlatHalf) {
                double rNorm = effDist / Math.max(1.0D, effFlatHalf);
                unfeatheredTarget = floorBase + ripple + 1.45D * (rNorm * rNorm);
                wallU = 0.0D;
                inFloor = true;
            } else {
                wallU = Mth.clamp((effDist - effFlatHalf) / Math.max(1.0D, effWallSpan), 0.0D, 1.0D);
                // Steep U-shaped glacial trough wall with smooth C1 rim transition into natural peak
                double u2 = wallU * wallU;
                double uCurve = Mth.clamp(u2 * (2.25D - 1.25D * wallU), 0.0D, 1.0D);
                double wallJitter = Math.sin(clampedS * 0.19D + wallU * 4.2D) * 0.9D * (1.0D - wallU);
                double floorEdge = floorBase + ripple + 1.45D;
                unfeatheredTarget = Mth.lerp(uCurve, floorEdge, (double) rawTopY) + wallJitter;
                inFloor = (wallU < 0.12D);
            }

            double finalTargetD = Mth.lerp(mouthFeather, (double) rawTopY, unfeatheredTarget);
            int targetY = (int) Math.round(finalTargetD);
            if (targetY >= rawTopY - 1) {
                return CarveProfileSample.uncarved(rawTopY);
            }
            return new CarveProfileSample(
                    targetY, true, inFloor, false, wallU, s, signedD, this.valleySeed);
        }
    }

    /**
     * Deep wind-scoured mountain saddle pass &amp; couloir gorge with a flat cliff-shoulder overlook shelf.
     */
    public record WindPassSpec(
            int originChunkX,
            int originChunkZ,
            double centerX,
            double centerZ,
            float yawRad,
            double halfLength,
            double throatHalfWidth,
            double wallSpan,
            double colFloorY,
            int overlookSign,
            long passSeed
    ) {
        public double axialS(double wx, double wz) {
            double dx = wx - this.centerX;
            double dz = wz - this.centerZ;
            return dx * Math.cos(this.yawRad) + dz * Math.sin(this.yawRad);
        }

        public double spineBend(double s) {
            double f1 = 0.036D + ((this.passSeed & 0xFFL) / 255.0D) * 0.015D;
            double p1 = ((this.passSeed >>> 8) & 0xFFL) * 0.0246D;
            return Math.sin(s * f1 + p1) * 4.6D + Math.cos(s * 0.085D) * 1.4D;
        }

        public double signedLateralD(double wx, double wz, double s) {
            double dx = wx - this.centerX;
            double dz = wz - this.centerZ;
            double rawN = -dx * Math.sin(this.yawRad) + dz * Math.cos(this.yawRad);
            return rawN - spineBend(s);
        }

        public boolean mayReachChunk(int chunkX, int chunkZ) {
            double mx = (chunkX << 4) + 8.0D;
            double mz = (chunkZ << 4) + 8.0D;
            double s = axialS(mx, mz);
            if (Math.abs(s) > this.halfLength + 26.0D) {
                return false;
            }
            double cs = Mth.clamp(s, -this.halfLength, this.halfLength);
            double d = Math.abs(signedLateralD(mx, mz, cs));
            return d <= (this.throatHalfWidth + this.wallSpan + 20.0D);
        }

        public CarveProfileSample evaluateColumn(double wx, double wz, int rawTopY) {
            if (rawTopY < 104) {
                return CarveProfileSample.uncarved(rawTopY);
            }
            double s = axialS(wx, wz);
            double absS = Math.abs(s);
            if (absS >= this.halfLength) {
                return CarveProfileSample.uncarved(rawTopY);
            }

            double signedD = signedLateralD(wx, wz, s);
            double absD = Math.abs(signedD);
            double maxHalf = this.throatHalfWidth + this.wallSpan;
            if (absD >= maxHalf) {
                return CarveProfileSample.uncarved(rawTopY);
            }

            // Axial end feather so couloirs merge naturally into mountain flanks
            double endFeather = 1.0D;
            double featherZone = this.halfLength * 0.68D;
            if (absS > featherZone) {
                double eu = Mth.clamp((absS - featherZone) / (this.halfLength - featherZone), 0.0D, 1.0D);
                endFeather = 1.0D - (eu * eu * (3.0D - 2.0D * eu));
            }
            if (endFeather <= 0.01D) {
                return CarveProfileSample.uncarved(rawTopY);
            }

            // Catenary saddle floor: lowest at the central col (s = 0), rising gently into couloirs
            double sNorm = absS / Math.max(1.0D, this.halfLength);
            double passFloor = Math.max(96.0D, this.colFloorY + 11.5D * (sNorm * sNorm));
            double micro = Math.sin(wx * 0.11D - wz * 0.09D) * 0.35D;

            double unfeatheredTarget;
            double wallU;
            boolean inFloor = false;
            boolean isOverlook = false;

            // Signature flat cliff-shoulder overlook ledge on one side of the central pass
            double sideCoord = signedD * this.overlookSign;
            double shelfInner = this.throatHalfWidth + 4.2D;
            double shelfOuter = this.throatHalfWidth + 11.6D;
            double shelfY = this.colFloorY + 14.5D;

            if (absD <= this.throatHalfWidth) {
                double dNorm = absD / Math.max(1.0D, this.throatHalfWidth);
                unfeatheredTarget = passFloor + micro + 1.15D * (dNorm * dNorm);
                wallU = 0.0D;
                inFloor = true;
            } else if (absS <= 15.0D && sideCoord >= shelfInner && sideCoord <= shelfOuter && rawTopY >= shelfY + 3.0D) {
                double sFade = 1.0D - Mth.clamp((absS - 11.0D) / 4.0D, 0.0D, 1.0D);
                if (sFade > 0.5D) {
                    unfeatheredTarget = shelfY + micro * 0.4D;
                    wallU = 0.35D;
                    inFloor = true;
                    isOverlook = true;
                } else {
                    wallU = Mth.clamp((absD - this.throatHalfWidth) / Math.max(1.0D, this.wallSpan), 0.0D, 1.0D);
                    double uCurve = Math.pow(wallU, 1.72D);
                    unfeatheredTarget = Mth.lerp(uCurve, passFloor + 1.15D, (double) rawTopY);
                }
            } else {
                wallU = Mth.clamp((absD - this.throatHalfWidth) / Math.max(1.0D, this.wallSpan), 0.0D, 1.0D);
                // Steep razor-cut gorge/couloir wall (u^1.72) rounding smoothly at rim
                double uCurve = Mth.clamp(Math.pow(wallU, 1.72D) * (1.35D - 0.35D * wallU), 0.0D, 1.0D);
                double cragRib = Math.sin(s * 0.27D + wallU * 5.0D) * 0.85D * (1.0D - wallU);
                unfeatheredTarget = Mth.lerp(uCurve, passFloor + 1.15D, (double) rawTopY) + cragRib;
            }

            double finalTargetD = Mth.lerp(endFeather, (double) rawTopY, unfeatheredTarget);
            int targetY = (int) Math.round(finalTargetD);
            if (targetY >= rawTopY - 2) {
                return CarveProfileSample.uncarved(rawTopY);
            }
            return new CarveProfileSample(
                    targetY, true, inFloor, isOverlook, wallU, s, signedD, this.passSeed);
        }
    }

    public static long resolveCanonicalSeed(@Nullable RandomState randomState, long fallbackSeed) {
        if (randomState != null) {
            try {
                PositionalRandomFactory factory = randomState.getOrCreateRandomFactory(SEED_ANCHOR_ID);
                return factory.at(0, 0, 0).nextLong();
            } catch (Throwable ignored) {
            }
        }
        return fallbackSeed;
    }

    public static List<ValleySpec> findValleysReachingChunk(
            long worldSeed, int chunkX, int chunkZ, float probability
    ) {
        if (!EntropicaConfig.ENABLE_ALPINE_VALLEY_CARVERS.get() || probability <= 0.0F) {
            return List.of();
        }
        int baseCellX = Math.floorDiv(chunkX, VALLEY_CELL_CHUNKS);
        int baseCellZ = Math.floorDiv(chunkZ, VALLEY_CELL_CHUNKS);
        int probKey = Math.round(Mth.clamp(probability, 0.0F, 1.0F) * 1000.0F);
        List<ValleySpec> hits = null;

        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                ValleySpec spec = getOrCreateValleyInCell(worldSeed, baseCellX + dx, baseCellZ + dz, probKey, probability);
                if (spec != null && spec.mayReachChunk(chunkX, chunkZ)) {
                    if (hits == null) {
                        hits = new ArrayList<>(3);
                    }
                    hits.add(spec);
                }
            }
        }
        return hits == null ? List.of() : hits;
    }

    public static List<WindPassSpec> findPassesReachingChunk(
            long worldSeed, int chunkX, int chunkZ, float probability
    ) {
        if (!EntropicaConfig.ENABLE_ALPINE_VALLEY_CARVERS.get() || probability <= 0.0F) {
            return List.of();
        }
        int baseCellX = Math.floorDiv(chunkX, PASS_CELL_CHUNKS);
        int baseCellZ = Math.floorDiv(chunkZ, PASS_CELL_CHUNKS);
        int probKey = Math.round(Mth.clamp(probability, 0.0F, 1.0F) * 1000.0F);
        List<WindPassSpec> hits = null;

        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                WindPassSpec spec = getOrCreatePassInCell(worldSeed, baseCellX + dx, baseCellZ + dz, probKey, probability);
                if (spec != null && spec.mayReachChunk(chunkX, chunkZ)) {
                    if (hits == null) {
                        hits = new ArrayList<>(3);
                    }
                    hits.add(spec);
                }
            }
        }
        return hits == null ? List.of() : hits;
    }

    @Nullable
    private static ValleySpec getOrCreateValleyInCell(
            long worldSeed, int cellX, int cellZ, int probKey, float probability
    ) {
        int slot = ((cellX * 73856093) ^ (cellZ * 19349663) ^ (int) worldSeed ^ probKey) & CACHE_MASK;
        ValleyCacheEntry cached = VALLEY_CACHE.get(slot);
        if (cached != null && cached.worldSeed == worldSeed
                && cached.cellX == cellX && cached.cellZ == cellZ && cached.probKey == probKey) {
            return cached.spec;
        }

        long seed = VoidFissureLocator.mix64(
                worldSeed ^ (cellX * 0x9E3779B97F4A7C15L) ^ (cellZ * 0xBF58476D1CE4E5B9L) ^ 0xA1914E01L);
        double roll = VoidFissureLocator.unitDouble(seed);
        ValleySpec spec = null;
        if (roll < probability) {
            int midChunkX = cellX * VALLEY_CELL_CHUNKS + (VALLEY_CELL_CHUNKS / 2);
            int midChunkZ = cellZ * VALLEY_CELL_CHUNKS + (VALLEY_CELL_CHUNKS / 2);
            double jitterX = (VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x101L)) - 0.5D) * 44.0D;
            double jitterZ = (VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x202L)) - 0.5D) * 44.0D;
            double cx = midChunkX * 16.0D + 8.0D + jitterX;
            double cz = midChunkZ * 16.0D + 8.0D + jitterZ;
            int originChunkX = Mth.floor(cx) >> 4;
            int originChunkZ = Mth.floor(cz) >> 4;

            float yaw = (float) (VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x303L)) * (Math.PI * 2.0D));
            double halfLen = 52.0D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x404L)) * 16.0D;
            double flatHalf = 9.5D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x505L)) * 4.5D;
            double wallSpan = 14.0D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x606L)) * 6.0D;
            double headFloorY = 114.0D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x707L)) * 14.0D;
            double mouthDrop = 14.0D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x808L)) * 8.0D;

            spec = new ValleySpec(originChunkX, originChunkZ, cx, cz, yaw, halfLen, flatHalf, wallSpan, headFloorY, mouthDrop, seed);
        }

        VALLEY_CACHE.set(slot, new ValleyCacheEntry(worldSeed, cellX, cellZ, probKey, spec));
        return spec;
    }

    @Nullable
    private static WindPassSpec getOrCreatePassInCell(
            long worldSeed, int cellX, int cellZ, int probKey, float probability
    ) {
        int slot = ((cellX * 83492791) ^ (cellZ * 297121507) ^ (int) worldSeed ^ probKey) & CACHE_MASK;
        PassCacheEntry cached = PASS_CACHE.get(slot);
        if (cached != null && cached.worldSeed == worldSeed
                && cached.cellX == cellX && cached.cellZ == cellZ && cached.probKey == probKey) {
            return cached.spec;
        }

        long seed = VoidFissureLocator.mix64(
                worldSeed ^ (cellX * 0x94D049BB133111EBL) ^ (cellZ * 0xD6E8FEB86659FD93L) ^ 0x57084FA5L);
        double roll = VoidFissureLocator.unitDouble(seed);
        WindPassSpec spec = null;
        if (roll < probability) {
            int midChunkX = cellX * PASS_CELL_CHUNKS + (PASS_CELL_CHUNKS / 2);
            int midChunkZ = cellZ * PASS_CELL_CHUNKS + (PASS_CELL_CHUNKS / 2);
            double jitterX = (VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x111L)) - 0.5D) * 32.0D;
            double jitterZ = (VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x222L)) - 0.5D) * 32.0D;
            double cx = midChunkX * 16.0D + 8.0D + jitterX;
            double cz = midChunkZ * 16.0D + 8.0D + jitterZ;
            int originChunkX = Mth.floor(cx) >> 4;
            int originChunkZ = Mth.floor(cz) >> 4;

            float yaw = (float) (VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x333L)) * Math.PI);
            double halfLen = 40.0D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x444L)) * 16.0D;
            double throatHalf = 4.6D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x555L)) * 2.6D;
            double wallSpan = 11.5D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x666L)) * 6.0D;
            double colFloorY = 108.0D + VoidFissureLocator.unitDouble(VoidFissureLocator.mix64(seed ^ 0x777L)) * 16.0D;
            int overlookSign = ((seed >>> 24) & 1L) == 0L ? 1 : -1;

            spec = new WindPassSpec(originChunkX, originChunkZ, cx, cz, yaw, halfLen, throatHalf, wallSpan, colFloorY, overlookSign, seed);
        }

        PASS_CACHE.set(slot, new PassCacheEntry(worldSeed, cellX, cellZ, probKey, spec));
        return spec;
    }

    @Nullable
    public static String extractEntropicaBiomePath(@Nullable Holder<Biome> holder) {
        if (holder == null) {
            return null;
        }
        Optional<ResourceKey<Biome>> keyOpt = holder.unwrapKey();
        if (keyOpt.isEmpty()) {
            return null;
        }
        ResourceLocation loc = keyOpt.get().location();
        return Entropica.MODID.equals(loc.getNamespace()) ? loc.getPath() : null;
    }

    /**
     * Protects active {@code Void-Cracked Alpine} bedrock fissures and their {@code Void Stone} collars
     * so glacial valley carving only sculpts the outer mountain flanks.
     */
    public static boolean isInsideProtectedVoidFissureZone(
            @Nullable RandomState randomState, long worldSeed, int wx, int wz
    ) {
        if (randomState == null || randomState.sampler() == null) {
            return false;
        }
        long fissureSeed = VoidFissureLocator.resolveCanonicalSeed(randomState, worldSeed);
        List<VoidFissureLocator.FissureSpec> fissures = VoidFissureLocator.findFissuresReachingChunk(
                fissureSeed, randomState.sampler(), wx >> 4, wz >> 4, VoidFissureLocator.DEFAULT_BASE_PROBABILITY);
        if (fissures.isEmpty()) {
            return false;
        }
        double bx = wx + 0.5D;
        double bz = wz + 0.5D;
        for (VoidFissureLocator.FissureSpec f : fissures) {
            if (f.distanceToSegment(bx, bz) <= f.rimHalfWidth() + 15.0D) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adjusts pre-carve {@code ChunkGenerator.getFirstOccupiedHeight} samples in {@code StructureSiteFinder}
     * so surface structures accurately see carved U-valley &amp; wind-pass elevations during {@code STRUCTURE_STARTS}.
     */
    public static int adjustHeightForActiveCarvers(
            @Nullable RandomState randomState,
            long fallbackSeed,
            @Nullable Holder<Biome> biomeHolder,
            int wx,
            int wz,
            int rawHeightOccupied
    ) {
        if (!EntropicaConfig.ENABLE_ALPINE_VALLEY_CARVERS.get() || rawHeightOccupied < 72) {
            return rawHeightOccupied;
        }
        String path = extractEntropicaBiomePath(biomeHolder);
        if (path == null) {
            return rawHeightOccupied;
        }
        rawHeightOccupied = AlpinePeakLandformLocator.adjustHeightForPeakAndColCarvers(
                randomState, fallbackSeed, biomeHolder, wx, wz, rawHeightOccupied);
        boolean hasValley = GLACIAL_VALLEY_BIOMES.contains(path);
        boolean hasPass = STORM_PASS_BIOMES.contains(path);
        if (!hasValley && !hasPass) {
            return rawHeightOccupied;
        }

        long worldSeed = resolveCanonicalSeed(randomState, fallbackSeed);
        int rawTopSolidY = rawHeightOccupied - 1;
        int carvedTopSolidY = rawTopSolidY;
        int chunkX = wx >> 4;
        int chunkZ = wz >> 4;
        double bx = wx + 0.5D;
        double bz = wz + 0.5D;

        if (hasValley && (!"void_cracked_alpine".equals(path)
                || !isInsideProtectedVoidFissureZone(randomState, worldSeed, wx, wz))) {
            boolean isFjord = "silent_fjord".equals(path);
            List<ValleySpec> valleys = findValleysReachingChunk(worldSeed, chunkX, chunkZ, DEFAULT_VALLEY_PROBABILITY);
            for (ValleySpec v : valleys) {
                CarveProfileSample s = v.evaluateColumn(bx, bz, carvedTopSolidY, isFjord);
                if (s.carved() && s.targetTopY() < carvedTopSolidY) {
                    carvedTopSolidY = s.targetTopY();
                }
            }
        }

        if (hasPass) {
            List<WindPassSpec> passes = findPassesReachingChunk(worldSeed, chunkX, chunkZ, DEFAULT_PASS_PROBABILITY);
            for (WindPassSpec p : passes) {
                CarveProfileSample s = p.evaluateColumn(bx, bz, carvedTopSolidY);
                if (s.carved() && s.targetTopY() < carvedTopSolidY) {
                    carvedTopSolidY = s.targetTopY();
                }
            }
        }

        return carvedTopSolidY + 1;
    }
}
