package ddraig.net.entropica.worldgen.carver;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.config.EntropicaConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.Function;

/**
 * Deterministic, lock-free multi-chunk alpine geomorphology solver for Entropica's two sharp-peak
 * landform carvers in Biome #35 ({@code 3.35 Aura Alpine}, {@code entropica:aura_alpine}) and
 * glaciated high-mountain ranges:
 * <ul>
 *   <li><b>{@code entropica:alpine_horn_arete} ({@link PeakMassifSpec})</b>: Models natural glaciated
 *       horns and knife-edge aretes formed where {@code 3} or {@code 4} asymmetric, domain-warped
 *       concave cirque faces meet along sinuous curved ribs with secondary rock gendarmes, catenary
 *       saddles, weathered crag roughness, and {@code C^2}-smooth outer aprons.</li>
 *   <li><b>{@code entropica:alpine_cirque_col} ({@link CirqueColSpec})</b>: Sculpts paired U-notched
 *       wind cols, semicircular hanging cirque bowls ({@code floorY ~ 114..132}, dropping below
 *       {@code Y <= 126} into the valley cloud sea), and narrow fluted avalanche couloirs while keeping
 *       strictly clear ({@code >= 28} blocks) of horn summits.</li>
 * </ul>
 */
public final class AlpinePeakLandformLocator {

    public static final int MASSIF_CELL_CHUNKS = 9; // 144x144 blocks
    public static final int COL_CELL_CHUNKS = 8;    // 128x128 blocks

    public static final float DEFAULT_MASSIF_PROBABILITY = 0.62F;
    public static final float DEFAULT_COL_PROBABILITY = 0.56F;

    public static final double MIN_COL_SUMMIT_CLEARANCE = 28.0D;
    private static final int DEFAULT_OVERWORLD_MAX_Y = 319;

    public static final Set<String> HORN_ARETE_BIOMES = Set.of(
            "aura_alpine"
    );

    public static final Set<String> CIRQUE_COL_BIOMES = Set.of(
            "aura_alpine"
    );

    private static final ResourceLocation SEED_ANCHOR_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "alpine_peak_landform_seed_anchor");

    private static final int CACHE_MASK = 511;
    private static final AtomicReferenceArray<MassifCacheEntry> MASSIF_CACHE =
            new AtomicReferenceArray<>(CACHE_MASK + 1);
    private static final AtomicReferenceArray<ColCacheEntry> COL_CACHE =
            new AtomicReferenceArray<>(CACHE_MASK + 1);

    /** Sentinel returned when an entire chunk and its outer feather margin match the target alpine biome(s). */
    public static final double[][] FULL_BIOME_WEIGHT_SENTINEL = new double[0][0];
    private static final double[][] NO_BIOME_MATCH_SENTINEL = new double[0][0];
    private static final String NON_ENTROPICA_BIOME_SENTINEL = "";

    private static final int QUART_CACHE_MASK = 4095;
    private static final AtomicReferenceArray<QuartBiomeCacheEntry> QUART_BIOME_CACHE =
            new AtomicReferenceArray<>(QUART_CACHE_MASK + 1);

    private static final int FEATHER_CACHE_MASK = 511;
    private static final AtomicReferenceArray<FeatherGridCacheEntry> FEATHER_GRID_CACHE =
            new AtomicReferenceArray<>(FEATHER_CACHE_MASK + 1);

    // Precomputed 7x7 radial C^2 smoothstep kernel for zero-hypot border feather convolution
    private static final double[][] FEATHER_KERNEL_7X7 = new double[7][7];
    private static final double FEATHER_KERNEL_SUM;

    // 12 outer quart offsets around a 4x4 chunk for fast non-alpine early exit & interior full-weight shortcut
    private static final int[][] OUTER_NEAR_PROBE_OFFSETS = {
            {-1, 0}, {-1, 3}, {4, 0}, {4, 3},
            {0, -1}, {3, -1}, {0, 4}, {3, 4},
            {-2, -2}, {5, -2}, {-2, 5}, {5, 5}
    };
    private static final int[][] OUTER_FULL_PROBE_OFFSETS = {
            {-3, -3}, {1, -3}, {6, -3}, {-3, 1},
            {6, 1}, {-3, 6}, {2, 6}, {6, 6},
            {-2, 3}, {5, 3}, {3, -2}, {3, 5}
    };

    // 16 evenly spaced 2D unit gradient vectors for fast allocation-free quintic gradient noise
    private static final double[] GRAD_X = new double[16];
    private static final double[] GRAD_Z = new double[16];

    static {
        for (int i = 0; i < 16; i++) {
            double ang = (i * Math.PI * 2.0D) / 16.0D;
            GRAD_X[i] = Math.cos(ang);
            GRAD_Z[i] = Math.sin(ang);
        }
        double kSum = 0.0D;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double distNorm = Math.hypot(dx, dz) / 3.6D;
                if (distNorm < 1.0D) {
                    double c = Mth.clamp(distNorm, 0.0D, 1.0D);
                    double s = 1.0D - (c * c * (3.0D - 2.0D * c));
                    double w = s * s;
                    FEATHER_KERNEL_7X7[dx + 3][dz + 3] = w;
                    kSum += w;
                }
            }
        }
        FEATHER_KERNEL_SUM = kSum;
    }

    private record MassifCacheEntry(
            long worldSeed,
            int cellX,
            int cellZ,
            int probKey,
            @Nullable PeakMassifSpec spec
    ) {
    }

    private record ColCacheEntry(
            long worldSeed,
            int cellX,
            int cellZ,
            int probKey,
            @Nullable CirqueColSpec spec
    ) {
    }

    private record QuartBiomeCacheEntry(
            long worldSeed,
            int contextId,
            int qx,
            int qy,
            int qz,
            String entropicaPathOrEmpty
    ) {
    }

    private record FeatherGridCacheEntry(
            long worldSeed,
            int contextId,
            int chunkX,
            int chunkZ,
            int targetHash,
            int probeQuartY,
            double[][] grid
    ) {
    }

    private AlpinePeakLandformLocator() {
    }

    /**
     * Per-column geomorphology evaluation for {@link PeakMassifSpec}.
     */
    public record PeakColumnSample(
            int targetTopY,
            boolean modified,
            boolean crestZone,
            boolean steepCirqueFace,
            boolean gentleShoulder,
            double normalizedHeightU,
            long massifSeed
    ) {
        public static PeakColumnSample unmodified(int rawTopY) {
            return new PeakColumnSample(rawTopY, false, false, false, false, 0.0D, 0L);
        }
    }

    /**
     * Per-column geomorphology evaluation for {@link CirqueColSpec}.
     */
    public record ColColumnSample(
            int targetTopY,
            boolean carved,
            boolean cirqueFloorZone,
            boolean couloirChute,
            boolean meltwaterRibbon,
            double normalizedWallU,
            double axialS,
            double signedLateralD,
            long colSeed
    ) {
        public static ColColumnSample uncarved(int rawTopY) {
            return new ColColumnSample(rawTopY, false, false, false, false, 1.0D, 0.0D, 0.0D, 0L);
        }
    }

    /**
     * Natural Glaciated Horn &amp; Knife-Edge Arete Massif ({@code 9x9} chunk = {@code 144x144} block cell).
     *
     * <p>Combines a domain-warped sinuous primary arete spine ({@code halfLength ~ 46..68} blocks) carrying
     * {@code 1} prominent glacial horn apex ({@code peakGain ~ +30..+58} blocks) and {@code 1-2} secondary
     * rock gendarmes separated by catenary saddles, intersected at the summit by {@code 1} or {@code 2}
     * asymmetric curved spur ribs ({@code ribCount = 3} or {@code 4} total converging aretes) with
     * concave cirque headwall embayments hollowed between adjacent ribs.</p>
     */
    public record PeakMassifSpec(
            int originChunkX,
            int originChunkZ,
            double centerX,
            double centerZ,
            float primaryYawRad,
            double halfLength,
            double outerFlankRadius,
            double crestHalfWidth,
            double peakGain,
            int ribCount,
            int gendarmeCount,
            long massifSeed
    ) {
        public double summitAxialS() {
            double u = unitDouble(mix64(this.massifSeed ^ 0xA51C9E3779B97F4AL)) - 0.5D;
            return u * 7.6D;
        }

        public double summitX() {
            double s = summitAxialS();
            double bend = spineBend(s);
            return this.centerX + s * Math.cos(this.primaryYawRad) - bend * Math.sin(this.primaryYawRad);
        }

        public double summitZ() {
            double s = summitAxialS();
            double bend = spineBend(s);
            return this.centerZ + s * Math.sin(this.primaryYawRad) + bend * Math.cos(this.primaryYawRad);
        }

        public double axialS(double wx, double wz) {
            double dx = wx - this.centerX;
            double dz = wz - this.centerZ;
            return dx * Math.cos(this.primaryYawRad) + dz * Math.sin(this.primaryYawRad);
        }

        /**
         * Multi-frequency sinuous lateral bend anchored to {@code 0.0D} at {@code s == 0.0D}
         * while preserving asymmetric curvature and inflection along the ridge.
         */
        public double spineBend(double s) {
            double f1 = 0.029D + ((this.massifSeed & 0xFFL) / 255.0D) * 0.013D;
            double f2 = 0.067D + (((this.massifSeed >>> 8) & 0xFFL) / 255.0D) * 0.019D;
            double p1 = (((this.massifSeed >>> 16) & 0xFFL) / 255.0D) * (Math.PI * 2.0D);
            double p2 = (((this.massifSeed >>> 24) & 0xFFL) / 255.0D) * (Math.PI * 2.0D);
            double amp1 = 6.8D + (((this.massifSeed >>> 32) & 0xFFL) / 255.0D) * 4.4D;
            double amp2 = 2.1D + (((this.massifSeed >>> 40) & 0xFFL) / 255.0D) * 1.7D;
            return (Math.sin(s * f1 + p1) - Math.sin(p1)) * amp1
                    + (Math.sin(s * f2 + p2) - Math.sin(p2)) * amp2;
        }

        public double spineBendDerivative(double s) {
            double f1 = 0.029D + ((this.massifSeed & 0xFFL) / 255.0D) * 0.013D;
            double f2 = 0.067D + (((this.massifSeed >>> 8) & 0xFFL) / 255.0D) * 0.019D;
            double p1 = (((this.massifSeed >>> 16) & 0xFFL) / 255.0D) * (Math.PI * 2.0D);
            double p2 = (((this.massifSeed >>> 24) & 0xFFL) / 255.0D) * (Math.PI * 2.0D);
            double amp1 = 6.8D + (((this.massifSeed >>> 32) & 0xFFL) / 255.0D) * 4.4D;
            double amp2 = 2.1D + (((this.massifSeed >>> 40) & 0xFFL) / 255.0D) * 1.7D;
            return Math.cos(s * f1 + p1) * f1 * amp1
                    + Math.cos(s * f2 + p2) * f2 * amp2;
        }

        public double signedLateralD(double wx, double wz, double s) {
            double dx = wx - this.centerX;
            double dz = wz - this.centerZ;
            double rawN = -dx * Math.sin(this.primaryYawRad) + dz * Math.cos(this.primaryYawRad);
            return rawN - spineBend(s);
        }

        /**
         * Returns {@code true} on the shaded leeward cirque aspect where wind-rime cornices
         * overhang the knife-edge crest.
         */
        public boolean isLeewardCorniceSide(double wx, double wz) {
            int leeSign = ((this.massifSeed >>> 48) & 1L) == 0L ? 1 : -1;
            double s = Mth.clamp(axialS(wx, wz), -this.halfLength, this.halfLength);
            return signedLateralD(wx, wz, s) * leeSign >= -0.6D;
        }

        public boolean mayReachChunk(int chunkX, int chunkZ) {
            double mx = (chunkX << 4) + 8.0D;
            double mz = (chunkZ << 4) + 8.0D;
            double maxBound = this.halfLength + this.outerFlankRadius * 1.15D + 26.0D;
            double dx = mx - this.centerX;
            double dz = mz - this.centerZ;
            if (dx * dx + dz * dz > maxBound * maxBound) {
                return false;
            }
            double s = axialS(mx, mz);
            if (Math.abs(s) > this.halfLength + this.outerFlankRadius * 0.75D + 26.0D) {
                return false;
            }
            double cs = Mth.clamp(s, -this.halfLength, this.halfLength);
            double d = Math.abs(signedLateralD(mx, mz, cs));
            return d <= (this.outerFlankRadius * 1.38D + 28.0D);
        }

        public PeakColumnSample evaluatePeakColumn(double wx, double wz, int rawTopY) {
            return evaluatePeakColumn(wx, wz, rawTopY, DEFAULT_OVERWORLD_MAX_Y);
        }

        public PeakColumnSample evaluatePeakColumn(double wx, double wz, int rawTopY, int maxY) {
            if (rawTopY <= 92) {
                return PeakColumnSample.unmodified(rawTopY);
            }

            double dx0 = wx - this.centerX;
            double dz0 = wz - this.centerZ;
            double maxBound = this.halfLength + this.outerFlankRadius + 14.0D;
            double distSq0 = dx0 * dx0 + dz0 * dz0;
            if (distSq0 > maxBound * maxBound) {
                return PeakColumnSample.unmodified(rawTopY);
            }

            // Smooth C^2 base-elevation gate: full 1.0 when rawTopY >= 104, ramping seamlessly over 92..104
            double baseElevGate = rawTopY >= 104
                    ? 1.0D
                    : c2Smoothstep((rawTopY - 92.0D) / 12.0D);
            if (baseElevGate <= 0.001D) {
                return PeakColumnSample.unmodified(rawTopY);
            }

            // 2-octave 2D quintic gradient domain warp so crests and cirque facets never look straight or geometric
            double radFromCenter = Math.sqrt(distSq0);
            double warpAmp = 2.0D + 4.8D * smoothstep01(radFromCenter / 20.0D);
            double warpX = fbmQuintic2D(wx * 0.023D, wz * 0.023D, this.massifSeed ^ 0x3A5F19C751D3L);
            double warpZ = fbmQuintic2D(wx * 0.023D + 29.4D, wz * 0.023D - 17.8D, this.massifSeed ^ 0x7C91E2B384A1L);
            double wxw = wx + warpX * warpAmp;
            double wzw = wz + warpZ * warpAmp;

            double cosYaw = Math.cos(this.primaryYawRad);
            double sinYaw = Math.sin(this.primaryYawRad);
            double sf1 = 0.029D + ((this.massifSeed & 0xFFL) / 255.0D) * 0.013D;
            double sf2 = 0.067D + (((this.massifSeed >>> 8) & 0xFFL) / 255.0D) * 0.019D;
            double sp1 = (((this.massifSeed >>> 16) & 0xFFL) / 255.0D) * (Math.PI * 2.0D);
            double sp2 = (((this.massifSeed >>> 24) & 0xFFL) / 255.0D) * (Math.PI * 2.0D);
            double samp1 = 6.8D + (((this.massifSeed >>> 32) & 0xFFL) / 255.0D) * 4.4D;
            double samp2 = 2.1D + (((this.massifSeed >>> 40) & 0xFFL) / 255.0D) * 1.7D;
            double sinSp1 = Math.sin(sp1);
            double sinSp2 = Math.sin(sp2);

            // 2-step Newton closest-point projection onto the curved primary arete spine [-halfLength, +halfLength]
            double s = Mth.clamp((wxw - this.centerX) * cosYaw + (wzw - this.centerZ) * sinYaw,
                    -this.halfLength, this.halfLength);
            for (int iter = 0; iter < 2; iter++) {
                double bend = (Math.sin(s * sf1 + sp1) - sinSp1) * samp1 + (Math.sin(s * sf2 + sp2) - sinSp2) * samp2;
                double dBend = Math.cos(s * sf1 + sp1) * sf1 * samp1 + Math.cos(s * sf2 + sp2) * sf2 * samp2;
                double px = this.centerX + s * cosYaw - bend * sinYaw;
                double pz = this.centerZ + s * sinYaw + bend * cosYaw;
                double tx = cosYaw - dBend * sinYaw;
                double tz = sinYaw + dBend * cosYaw;
                double ex = wxw - px;
                double ez = wzw - pz;
                s = Mth.clamp(s + (ex * tx + ez * tz) / (tx * tx + tz * tz), -this.halfLength, this.halfLength);
            }

            double bendAtS = (Math.sin(s * sf1 + sp1) - sinSp1) * samp1 + (Math.sin(s * sf2 + sp2) - sinSp2) * samp2;
            double dBendAtS = Math.cos(s * sf1 + sp1) * sf1 * samp1 + Math.cos(s * sf2 + sp2) * sf2 * samp2;
            double spinePx = this.centerX + s * cosYaw - bendAtS * sinYaw;
            double spinePz = this.centerZ + s * sinYaw + bendAtS * cosYaw;
            double exPrimary = wxw - spinePx;
            double ezPrimary = wzw - spinePz;
            double dPrimary = Math.hypot(exPrimary, ezPrimary);

            // Unit normal to local curved spine tangent
            double tanNorm = Math.hypot(1.0D, dBendAtS);
            double tanX = (cosYaw - dBendAtS * sinYaw) / tanNorm;
            double tanZ = (sinYaw + dBendAtS * cosYaw) / tanNorm;
            double signedNormal = -exPrimary * tanZ + ezPrimary * tanX;

            int leeSign = ((this.massifSeed >>> 48) & 1L) == 0L ? 1 : -1;
            double leeBlend = smoothstep01((signedNormal * leeSign) / 8.0D + 0.5D);

            // Asymmetric flank reach: steeper & tighter on the glaciated leeward cirque wall, wider on windward apron
            double aspectFlankScale = Mth.lerp(leeBlend, 1.08D, 0.78D);
            double localFlankRadius = this.outerFlankRadius * aspectFlankScale;

            // Primary arete longitudinal crest height: main glacial horn + 1-2 gendarmes + catenary saddles
            double summitS = summitAxialS();
            double crestHeightNorm = evaluatePrimaryCrestFraction(s, summitS);

            // Widen summit crag slightly right at the main horn apex so summit tops are weathered 3-4.5m crags
            double hornDistScaled = (s - summitS) / 7.5D;
            double hornProximity = Math.exp(-(hornDistScaled * hornDistScaled));
            double effCrestHalf = this.crestHalfWidth + 0.55D * hornProximity;

            double primaryCross = evaluateConcaveHornCrossProfile(
                    dPrimary, effCrestHalf, localFlankRadius, Mth.lerp(leeBlend, 1.52D, 1.82D));
            double gainPrimary = this.peakGain * crestHeightNorm * primaryCross;

            double minActiveRibDist = crestHeightNorm > 0.08D ? dPrimary : 999.0D;

            // 1 or 2 asymmetric curved subsidiary arete spurs meeting at the summit horn (3 or 4 total ribs)
            double summitBend = (Math.sin(summitS * sf1 + sp1) - sinSp1) * samp1
                    + (Math.sin(summitS * sf2 + sp2) - sinSp2) * samp2;
            double summitSlope = Math.cos(summitS * sf1 + sp1) * sf1 * samp1
                    + Math.cos(summitS * sf2 + sp2) * sf2 * samp2;
            double sx0 = this.centerX + summitS * cosYaw - summitBend * sinYaw;
            double sz0 = this.centerZ + summitS * sinYaw + summitBend * cosYaw;
            double summitTangentYaw = this.primaryYawRad + Math.atan2(summitSlope, 1.0D);

            int spurCount = Mth.clamp(this.ribCount - 2, 1, 2);
            double gainSpurs = 0.0D;

            for (int k = 0; k < spurCount; k++) {
                long spurHash = mix64(this.massifSeed ^ (0x6C8E9CF570932BD5L * (k + 1)));
                int side = (k == 0) ? leeSign : -leeSign;
                double branchAngle = 1.16D + unitDouble(spurHash) * 0.78D; // ~66..111 deg oblique asymmetric branch
                double spurYaw = summitTangentYaw + side * branchAngle;
                double spurCos = Math.cos(spurYaw);
                double spurSin = Math.sin(spurYaw);

                double spurLen = (0.44D + unitDouble(mix64(spurHash ^ 0x101L)) * 0.18D) * this.outerFlankRadius;
                double spurFlankRad = (0.52D + unitDouble(mix64(spurHash ^ 0x202L)) * 0.14D) * this.outerFlankRadius;
                double bendFreq = 0.055D + unitDouble(mix64(spurHash ^ 0x303L)) * 0.025D;
                double bendAmp = (unitDouble(mix64(spurHash ^ 0x404L)) - 0.5D) * 8.4D;

                double rawT = (wxw - sx0) * spurCos + (wzw - sz0) * spurSin;
                double t = Mth.clamp(rawT, 0.0D, spurLen);
                double tRamp = smoothstep01(t / 10.0D);
                double sBend = Math.sin(t * bendFreq) * bendAmp * tRamp;

                double spx = sx0 + t * spurCos - sBend * spurSin;
                double spz = sz0 + t * spurSin + sBend * spurCos;
                double dSpur = Math.hypot(wxw - spx, wzw - spz);

                double tFrac = t / Math.max(1.0D, spurLen);
                // Spur crest tapers smoothly from 0.92 * peakGain at horn apex with optional shoulder gendarme
                double subCragScaled = (tFrac - 0.44D) / 0.17D;
                double spurSubCrag = 0.14D * Math.exp(-(subCragScaled * subCragScaled));
                double spurAxial = (0.92D * Math.pow(1.0D - tFrac, 1.18D) + spurSubCrag) * c2WindowFade(tFrac, 0.52D);

                if (spurAxial > 0.002D && dSpur < spurFlankRad) {
                    double spurCrestW = this.crestHalfWidth * 0.88D;
                    double spurCross = evaluateConcaveHornCrossProfile(dSpur, spurCrestW, spurFlankRad, 1.65D);
                    double gSpur = this.peakGain * spurAxial * spurCross;
                    gainSpurs = smoothMax(gainSpurs, gSpur, 4.2D);
                    if (spurAxial > 0.10D && dSpur < minActiveRibDist) {
                        minActiveRibDist = dSpur;
                    }
                }
            }

            double upwardGain = smoothMax(gainPrimary, gainSpurs, 5.2D);

            // Concave cirque headwall undercutting in the glaciated embayments between diverging arete ribs
            double cirqueUndercut = 0.0D;
            double distFromSummit = Math.hypot(wxw - sx0, wzw - sz0);
            double maxCirqueRad = this.outerFlankRadius * 0.84D;
            if (rawTopY >= 116 && minActiveRibDist > 7.2D && distFromSummit < maxCirqueRad) {
                double ribClearance = c2Smoothstep((minActiveRibDist - 7.2D) / 9.5D);
                double innerBowl = c2Smoothstep((distFromSummit - 9.0D) / 8.0D);
                double outerBowl = c2Falloff(distFromSummit / Math.max(1.0D, maxCirqueRad));
                double aspectFactor = 0.35D + 0.65D * leeBlend;
                double pocket = ribClearance * innerBowl * outerBowl * aspectFactor;
                if (pocket > 0.005D) {
                    double maxScoop = 5.5D + unitDouble(mix64(this.massifSeed ^ 0xC120E55AL)) * 6.5D;
                    double allowedDrop = Math.max(0.0D, rawTopY - 112.0D);
                    cirqueUndercut = Math.min(allowedDrop, maxScoop * pocket);
                }
            }

            if (upwardGain <= 0.05D && cirqueUndercut <= 0.05D) {
                return PeakColumnSample.unmodified(rawTopY);
            }

            // Suppress undercut wherever an upward rib dominates, blending smoothly across the cirque bergschrund
            double ribMask = smoothstep01(upwardGain / 7.5D);
            double netDelta = upwardGain - cirqueUndercut * (1.0D - ribMask);

            // Smooth multi-scale weathered crag micro-roughness (wavelength >= 9m so zero 1x1 needle pillars!)
            double cragCoarse = quinticNoise2D(wx * 0.115D, wz * 0.115D, this.massifSeed ^ 0x51C39A17L) * 1.55D;
            double cragFine = quinticNoise2D(wx * 0.225D, wz * 0.225D, this.massifSeed ^ 0x9E472B1DL) * 0.45D;
            double heightNormRaw = Mth.clamp(upwardGain / Math.max(1.0D, this.peakGain), 0.0D, 1.0D);
            double roughEnvelope = Mth.clamp(smoothstep01(Math.abs(netDelta) / 4.5D)
                    * (0.28D + 0.72D * smoothstep01(heightNormRaw / 0.45D)), 0.0D, 1.0D);

            double finalDelta = (netDelta + (cragCoarse + cragFine) * roughEnvelope) * baseElevGate;
            double rawTarget = rawTopY + finalDelta;

            // Soft natural alpine summit compression above Y=216 + strict safety clamp < maxY - 12
            if (rawTarget > 216.0D) {
                rawTarget = 216.0D + 16.0D * Math.tanh((rawTarget - 216.0D) / 16.0D);
            }
            int safeCeiling = Math.max(96, maxY - 13);
            int targetTopY = Mth.clamp((int) Math.round(rawTarget), 64, safeCeiling);

            if (targetTopY == rawTopY) {
                return PeakColumnSample.unmodified(rawTopY);
            }

            double normalizedHeightU = Mth.clamp(heightNormRaw * baseElevGate, 0.0D, 1.0D);
            boolean crestZone = targetTopY > rawTopY
                    && ((minActiveRibDist <= effCrestHalf + 1.35D && normalizedHeightU >= 0.30D)
                    || normalizedHeightU >= 0.82D);
            boolean steepCirqueFace = !crestZone
                    && (targetTopY < rawTopY || normalizedHeightU >= 0.22D);
            boolean gentleShoulder = !crestZone && !steepCirqueFace;

            return new PeakColumnSample(
                    targetTopY,
                    true,
                    crestZone,
                    steepCirqueFace,
                    gentleShoulder,
                    normalizedHeightU,
                    this.massifSeed
            );
        }

        private double evaluatePrimaryCrestFraction(double s, double summitS) {
            double absS = Math.abs(s);
            if (absS >= this.halfLength) {
                return 0.0D;
            }

            // C^2 axial end envelope vanishing smoothly with zero value, slope, and curvature at |s| = halfLength
            double axialEnv = c2WindowFade(absS / this.halfLength, 0.58D);
            if (axialEnv <= 0.0005D) {
                return 0.0D;
            }

            // 1. Main prominent glacial horn apex
            double hornHalfSpan = 13.5D + unitDouble(mix64(this.massifSeed ^ 0x1111L)) * 5.5D;
            double hornPeak = Math.exp(-Math.pow(Math.abs(s - summitS) / hornHalfSpan, 1.56D));

            // 2. Primary secondary gendarme on the longer arm + catenary saddle dip between horn and gendarme
            int armSign = summitS <= 0.0D ? 1 : -1;
            double armSpan = this.halfLength - Math.abs(summitS);
            double g1S = summitS + armSign * (0.46D + unitDouble(mix64(this.massifSeed ^ 0x2222L)) * 0.16D) * armSpan;
            double g1Amp = 0.58D + unitDouble(mix64(this.massifSeed ^ 0x3333L)) * 0.18D;
            double g1Width = 8.0D + unitDouble(mix64(this.massifSeed ^ 0x4444L)) * 4.2D;
            double g1Peak = g1Amp * Math.exp(-Math.pow(Math.abs(s - g1S) / g1Width, 1.62D));

            // Catenary saddle ridge backbone so the arete forms a continuous serrated knife-edge between crags
            double saddleBase = 0.36D + unitDouble(mix64(this.massifSeed ^ 0x5555L)) * 0.15D;
            double midS1 = 0.5D * (summitS + g1S);
            double halfGap1 = Math.max(4.0D, 0.5D * Math.abs(g1S - summitS));
            double sagCoord1 = Mth.clamp((s - midS1) / halfGap1, -1.2D, 1.2D);
            double catenarySpine = saddleBase + 0.11D * (sagCoord1 * sagCoord1);

            double combined = smoothMax(hornPeak, g1Peak, 0.12D);
            combined = smoothMax(combined, catenarySpine * 0.92D, 0.10D);

            // 3. Optional second gendarme on the opposing arm when gendarmeCount >= 2
            if (this.gendarmeCount >= 2) {
                double oppSpan = this.halfLength - Math.abs(summitS);
                double g2S = summitS - armSign * (0.44D + unitDouble(mix64(this.massifSeed ^ 0x6666L)) * 0.16D) * oppSpan;
                double g2Amp = 0.48D + unitDouble(mix64(this.massifSeed ^ 0x7777L)) * 0.18D;
                double g2Width = 7.5D + unitDouble(mix64(this.massifSeed ^ 0x8888L)) * 3.8D;
                double g2Peak = g2Amp * Math.exp(-Math.pow(Math.abs(s - g2S) / g2Width, 1.62D));
                combined = smoothMax(combined, g2Peak, 0.11D);
            }

            return Mth.clamp(combined * axialEnv, 0.0D, 1.05D);
        }

        /**
         * Sharp weathered crest ({@code 1.5..3.5} blocks total width) dropping off via steep concave
         * power-law / exponential flanks ({@code (1 - u)^p * exp(-0.82u)}) that {@code C^2}-smoothstep
         * seamlessly into raw terrain at {@code flankRadius}.
         */
        private static double evaluateConcaveHornCrossProfile(
                double dist,
                double crestHalfW,
                double flankRadius,
                double concavityPower
        ) {
            if (dist >= flankRadius) {
                return 0.0D;
            }
            if (dist <= crestHalfW) {
                double cw = dist / Math.max(0.5D, crestHalfW);
                // Rounded weathered knife-edge top (~3% crown drop across crestHalfW; never a 1px spike)
                return 1.0D - 0.032D * cw * cw;
            }
            double u = Mth.clamp((dist - crestHalfW) / Math.max(1.0D, flankRadius - crestHalfW), 0.0D, 1.0D);
            double crestEdgeVal = 0.968D;
            // Upward-concave power-law + exponential headwall (steepest near crest, sweeping into apron)
            double concaveFlank = Math.pow(1.0D - u, concavityPower) * Math.exp(-0.82D * u);
            // C^2 outer smoothstep squared window over u in [0.48 .. 1.0] -> 0 height, 0 slope, 0 curvature at u = 1
            double outerC2 = c2WindowFade(u, 0.48D);
            return crestEdgeVal * concaveFlank * outerC2;
        }
    }

    /**
     * Paired Natural Cirque-Col &amp; Fluted Couloir Landform ({@code 8x8} chunk = {@code 128x128} block cell).
     *
     * <p>Sculpts semicircular hanging cirque amphitheaters ({@code floorY ~ 114..132}, letting low passes
     * drop below {@code Y <= 126} into the valley cloud sea), organic U-notched wind cols, and narrow
     * fluted avalanche couloirs while maintaining {@code >= 28} blocks summit clearance from any
     * {@link PeakMassifSpec} horn apex.</p>
     */
    public record CirqueColSpec(
            int originChunkX,
            int originChunkZ,
            double centerX,
            double centerZ,
            float yawRad,
            double halfLength,
            double throatHalfWidth,
            double cirqueBowlRadius,
            double wallSpan,
            double floorY,
            double nearestSummitX,
            double nearestSummitZ,
            long colSeed
    ) {
        public CirqueColSpec(
                int originChunkX,
                int originChunkZ,
                double centerX,
                double centerZ,
                float yawRad,
                double halfLength,
                double throatHalfWidth,
                double cirqueBowlRadius,
                double wallSpan,
                double floorY,
                long colSeed
        ) {
            this(originChunkX, originChunkZ, centerX, centerZ, yawRad, halfLength,
                    throatHalfWidth, cirqueBowlRadius, wallSpan, floorY, Double.NaN, Double.NaN, colSeed);
        }

        public double axialS(double wx, double wz) {
            double dx = wx - this.centerX;
            double dz = wz - this.centerZ;
            return dx * Math.cos(this.yawRad) + dz * Math.sin(this.yawRad);
        }

        public double spineBend(double s) {
            double f1 = 0.033D + ((this.colSeed & 0xFFL) / 255.0D) * 0.014D;
            double f2 = 0.076D + (((this.colSeed >>> 8) & 0xFFL) / 255.0D) * 0.020D;
            double p1 = (((this.colSeed >>> 16) & 0xFFL) / 255.0D) * (Math.PI * 2.0D);
            return (Math.sin(s * f1 + p1) - Math.sin(p1)) * 5.8D + Math.sin(s * f2) * 1.8D;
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
            if (s < -this.halfLength - this.cirqueBowlRadius - this.wallSpan - 26.0D
                    || s > this.halfLength + 28.0D) {
                return false;
            }
            double cs = Mth.clamp(s, -this.halfLength, this.halfLength);
            double d = Math.abs(signedLateralD(mx, mz, cs));
            double maxHalf = Math.max(this.throatHalfWidth, this.cirqueBowlRadius) + this.wallSpan + 34.0D;
            return d <= maxHalf;
        }

        public ColColumnSample evaluateColColumn(double wx, double wz, int rawTopY) {
            if (rawTopY < 104) {
                return ColColumnSample.uncarved(rawTopY);
            }

            // Protect nearby PeakMassifSpec horn summit apexes with smooth C^2 transition
            double summitGuard = 1.0D;
            if (!Double.isNaN(this.nearestSummitX) && !Double.isNaN(this.nearestSummitZ)) {
                double distSummit = Math.hypot(wx - this.nearestSummitX, wz - this.nearestSummitZ);
                if (distSummit <= 18.0D) {
                    return ColColumnSample.uncarved(rawTopY);
                }
                if (distSummit < MIN_COL_SUMMIT_CLEARANCE) {
                    summitGuard = c2Smoothstep((distSummit - 18.0D) / (MIN_COL_SUMMIT_CLEARANCE - 18.0D));
                }
            }

            // Organic 2D quintic domain warp so cirque headwalls and col rims curve naturally
            double warpX = quinticNoise2D(wx * 0.031D, wz * 0.031D, this.colSeed ^ 0x41B79E13L) * 3.6D;
            double warpZ = quinticNoise2D(wx * 0.031D + 19.1D, wz * 0.031D - 23.7D, this.colSeed ^ 0x8D2C65F1L) * 3.6D;
            double wxw = wx + warpX;
            double wzw = wz + warpZ;

            double s = axialS(wxw, wzw);
            double cirqueCenterS = -this.halfLength * 0.34D;
            double headwallBackLimit = cirqueCenterS - (this.cirqueBowlRadius + this.wallSpan + 6.0D);
            double mouthLimit = this.halfLength;

            if (s <= headwallBackLimit || s >= mouthLimit) {
                return ColColumnSample.uncarved(rawTopY);
            }

            double clampedS = Mth.clamp(s, cirqueCenterS, mouthLimit);
            double signedD = signedLateralD(wxw, wzw, clampedS);
            double absD = Math.abs(signedD);

            // Smooth transition between wide semicircular hanging cirque bowl (s <= cirqueCenterS) and U-notched wind col (s > 0)
            double bowlBlend = 1.0D - smoothstep01((s - cirqueCenterS) / Math.max(8.0D, this.halfLength * 0.65D));
            double effFloorHalf = Mth.lerp(bowlBlend, this.throatHalfWidth, this.cirqueBowlRadius);
            double effWallSpan = this.wallSpan + 3.5D * bowlBlend;

            double effDist;
            double headwallAngle;
            if (s < cirqueCenterS) {
                double axialBack = cirqueCenterS - s;
                effDist = Math.hypot(axialBack, absD);
                headwallAngle = Math.atan2(signedD, -axialBack);
            } else {
                effDist = absD;
                headwallAngle = signedD >= 0.0D ? (Math.PI * 0.5D) : (-Math.PI * 0.5D);
            }

            if (effDist >= effFloorHalf + effWallSpan) {
                return ColColumnSample.uncarved(rawTopY);
            }

            // C^2 axial mouth feather over the outer end so cols open cleanly into valleys without steps
            double axialFeather = summitGuard;
            if (s > 0.0D) {
                axialFeather *= c2WindowFade(s / Math.max(1.0D, mouthLimit), 0.56D);
            }
            if (axialFeather <= 0.005D) {
                return ColColumnSample.uncarved(rawTopY);
            }

            // Gentle hanging cirque tarn basin + catenary U-col saddle floor
            double colRise = s > cirqueCenterS
                    ? 5.5D * Math.pow((s - cirqueCenterS) / Math.max(1.0D, mouthLimit - cirqueCenterS), 1.75D)
                    : 0.0D;
            double microFloor = quinticNoise2D(wx * 0.09D, wz * 0.09D, this.colSeed ^ 0x17A3L) * 0.65D;
            double localFloorBase = Math.max(102.0D, this.floorY + colRise + microFloor);

            // Sinuous central meltwater ribbon winding across the cirque & col floor
            double ribbonOffset = Math.sin(clampedS * 0.13D + ((this.colSeed >>> 24) & 0xFFL) * 0.025D) * 2.3D;
            double ribbonDist = Math.abs(signedD - ribbonOffset);

            double unfeatheredTarget;
            double wallU;
            boolean inFloor = false;
            boolean isCouloir = false;
            boolean isMeltwater = false;

            if (effDist <= effFloorHalf) {
                double rNorm = effDist / Math.max(1.0D, effFloorHalf);
                double uDish = 1.65D * (rNorm * rNorm);
                isMeltwater = ribbonDist <= 1.55D && s >= cirqueCenterS - 5.0D;
                double ribbonDip = isMeltwater ? -0.55D * (1.0D - (ribbonDist / 1.55D) * (ribbonDist / 1.55D)) : 0.0D;
                unfeatheredTarget = localFloorBase + uDish + ribbonDip;
                wallU = 0.0D;
                inFloor = true;
            } else {
                wallU = Mth.clamp((effDist - effFloorHalf) / Math.max(1.0D, effWallSpan), 0.0D, 1.0D);
                double floorEdge = localFloorBase + 1.65D;

                // Steep U-notched cirque/col wall with C^2 outer falloff: pullWeight = (1 - smoothstep(u))^2
                double carvePull = c2Falloff(Math.pow(wallU, 0.88D));
                double baseWallY = Mth.lerp(carvePull, (double) rawTopY, floorEdge);

                // Narrow fluted avalanche couloir chutes etched down the cirque headwall and steep col flanks
                double fluteCoord = (s < cirqueCenterS)
                        ? (headwallAngle * (effFloorHalf + 6.0D) * 0.42D)
                        : (clampedS * 0.38D + (signedD > 0.0D ? 0.0D : 11.3D));
                double downSlopeWarp = quinticNoise2D(wx * 0.075D, wz * 0.075D, this.colSeed ^ 0x55E9L) * 1.9D;
                double fluteWave = Math.sin(fluteCoord + downSlopeWarp + wallU * 1.15D);

                double couloirGroove = 0.0D;
                if (fluteWave > 0.54D && rawTopY > floorEdge + 6.0D) {
                    double chuteStrength = smoothstep01((fluteWave - 0.54D) / 0.46D);
                    // Bell envelope vanishing cleanly at both wallU = 0 (floor runout) and wallU = 1 (outer rim)
                    double wallBell = Math.sin(Math.PI * wallU);
                    wallBell = wallBell * wallBell;
                    couloirGroove = (2.6D + 2.8D * chuteStrength) * chuteStrength * wallBell;
                    isCouloir = chuteStrength >= 0.34D && wallU >= 0.08D && wallU <= 0.88D;
                }

                double cragStrata = quinticNoise2D(wx * 0.16D, wz * 0.16D, this.colSeed ^ 0x93C1L)
                        * 0.85D * c2Falloff(wallU);
                unfeatheredTarget = Math.max(localFloorBase + 0.8D, baseWallY - couloirGroove + cragStrata);
                inFloor = wallU < 0.10D && !isCouloir;
            }

            double finalTargetD = Mth.lerp(axialFeather, (double) rawTopY, unfeatheredTarget);
            int targetTopY = (int) Math.round(finalTargetD);
            if (targetTopY >= rawTopY - 1) {
                return ColColumnSample.uncarved(rawTopY);
            }

            return new ColColumnSample(
                    targetTopY,
                    true,
                    inFloor,
                    isCouloir,
                    isMeltwater && inFloor,
                    wallU,
                    s,
                    signedD,
                    this.colSeed
            );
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

    public static List<PeakMassifSpec> findMassifsReachingChunk(
            long worldSeed, int chunkX, int chunkZ, float probability
    ) {
        if (!EntropicaConfig.ENABLE_ALPINE_VALLEY_CARVERS.get() || probability <= 0.0F) {
            return List.of();
        }
        int baseCellX = Math.floorDiv(chunkX, MASSIF_CELL_CHUNKS);
        int baseCellZ = Math.floorDiv(chunkZ, MASSIF_CELL_CHUNKS);
        int probKey = Math.round(Mth.clamp(probability, 0.0F, 1.0F) * 1000.0F);
        List<PeakMassifSpec> hits = null;

        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                PeakMassifSpec spec = getOrCreateMassifInCell(
                        worldSeed, baseCellX + dx, baseCellZ + dz, probKey, probability);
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

    public static List<CirqueColSpec> findColsReachingChunk(
            long worldSeed, int chunkX, int chunkZ, float probability
    ) {
        if (!EntropicaConfig.ENABLE_ALPINE_VALLEY_CARVERS.get() || probability <= 0.0F) {
            return List.of();
        }
        int baseCellX = Math.floorDiv(chunkX, COL_CELL_CHUNKS);
        int baseCellZ = Math.floorDiv(chunkZ, COL_CELL_CHUNKS);
        int probKey = Math.round(Mth.clamp(probability, 0.0F, 1.0F) * 1000.0F);
        List<CirqueColSpec> hits = null;

        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                CirqueColSpec spec = getOrCreateColInCell(
                        worldSeed, baseCellX + dx, baseCellZ + dz, probKey, probability);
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

    /**
     * Evaluates a list of active {@link PeakMassifSpec}s at column {@code (wx, wz)}.
     */
    public static PeakColumnSample evaluatePeakColumn(
            List<PeakMassifSpec> massifs, double wx, double wz, int rawTopY
    ) {
        return evaluatePeakColumn(massifs, wx, wz, rawTopY, DEFAULT_OVERWORLD_MAX_Y);
    }

    /**
     * Evaluates a list of active {@link PeakMassifSpec}s at column {@code (wx, wz)} with explicit {@code maxY}.
     */
    public static PeakColumnSample evaluatePeakColumn(
            List<PeakMassifSpec> massifs, double wx, double wz, int rawTopY, int maxY
    ) {
        if (massifs == null || massifs.isEmpty()) {
            return PeakColumnSample.unmodified(rawTopY);
        }
        PeakColumnSample best = null;
        for (PeakMassifSpec spec : massifs) {
            PeakColumnSample candidate = spec.evaluatePeakColumn(wx, wz, rawTopY, maxY);
            if (!candidate.modified()) {
                continue;
            }
            if (best == null
                    || candidate.targetTopY() > best.targetTopY()
                    || (best.targetTopY() <= rawTopY && candidate.targetTopY() < best.targetTopY())) {
                best = candidate;
            }
        }
        return best != null ? best : PeakColumnSample.unmodified(rawTopY);
    }

    /**
     * Evaluates a list of active {@link CirqueColSpec}s at column {@code (wx, wz)}, selecting the deepest carve.
     */
    public static ColColumnSample evaluateColColumn(
            List<CirqueColSpec> cols, double wx, double wz, int rawTopY
    ) {
        if (cols == null || cols.isEmpty()) {
            return ColColumnSample.uncarved(rawTopY);
        }
        ColColumnSample best = null;
        int curTopY = rawTopY;
        for (CirqueColSpec spec : cols) {
            ColColumnSample candidate = spec.evaluateColColumn(wx, wz, curTopY);
            if (candidate.carved() && candidate.targetTopY() < curTopY) {
                curTopY = candidate.targetTopY();
                best = candidate;
            }
        }
        return best != null ? best : ColColumnSample.uncarved(rawTopY);
    }

    /**
     * Deterministic headless unit-test factory centered on {@code (originChunkX, originChunkZ)}.
     */
    public static PeakMassifSpec createSyntheticMassif(int originChunkX, int originChunkZ, long seed) {
        long mixed = mix64(seed ^ 0x35A1914E01L);
        double cx = originChunkX * 16.0D + 8.0D;
        double cz = originChunkZ * 16.0D + 8.0D;
        float yaw = nonGridAlignedYaw(unitDouble(mix64(mixed ^ 0x101L)));
        double halfLen = 56.0D;
        double flankRad = 46.0D;
        double crestHalf = 1.25D;
        double gain = 44.0D;
        int ribs = ((mixed & 1L) == 0L) ? 3 : 4;
        int gendarmes = (((mixed >>> 1) & 1L) == 0L) ? 2 : 1;
        return new PeakMassifSpec(
                originChunkX, originChunkZ, cx, cz, yaw, halfLen, flankRad, crestHalf, gain, ribs, gendarmes, mixed);
    }

    /**
     * Deterministic headless unit-test factory centered on {@code (originChunkX, originChunkZ)}
     * with a cloud-sea hanging cirque floor ({@code floorY = 120.0 <= 126}).
     */
    public static CirqueColSpec createSyntheticCol(int originChunkX, int originChunkZ, long seed) {
        long mixed = mix64(seed ^ 0x35C120CE02L);
        double cx = originChunkX * 16.0D + 8.0D;
        double cz = originChunkZ * 16.0D + 8.0D;
        float yaw = nonGridAlignedYaw(unitDouble(mix64(mixed ^ 0x202L)));
        return new CirqueColSpec(
                originChunkX, originChunkZ, cx, cz, yaw,
                46.0D, 8.0D, 15.5D, 17.0D, 120.0D, Double.NaN, Double.NaN, mixed);
    }

    /**
     * Returns the Euclidean horizontal distance from {@code (wx, wz)} to the nearest active
     * {@link PeakMassifSpec} summit horn, or {@link Double#POSITIVE_INFINITY} if none exist nearby.
     */
    public static double distanceToNearestMassifSummit(
            long worldSeed, double wx, double wz, float massifProbability
    ) {
        PeakMassifSpec nearest = findNearestMassifToPoint(worldSeed, wx, wz, massifProbability);
        if (nearest == null) {
            return Double.POSITIVE_INFINITY;
        }
        return Math.hypot(wx - nearest.summitX(), wz - nearest.summitZ());
    }

    @Nullable
    private static PeakMassifSpec findNearestMassifToPoint(
            long worldSeed, double wx, double wz, float massifProbability
    ) {
        if (massifProbability <= 0.0F) {
            return null;
        }
        int chunkX = Mth.floor(wx) >> 4;
        int chunkZ = Mth.floor(wz) >> 4;
        int baseCellX = Math.floorDiv(chunkX, MASSIF_CELL_CHUNKS);
        int baseCellZ = Math.floorDiv(chunkZ, MASSIF_CELL_CHUNKS);
        int probKey = Math.round(Mth.clamp(massifProbability, 0.0F, 1.0F) * 1000.0F);

        PeakMassifSpec best = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                PeakMassifSpec m = getOrCreateMassifInCell(
                        worldSeed, baseCellX + dx, baseCellZ + dz, probKey, massifProbability);
                if (m != null) {
                    double ddx = wx - m.summitX();
                    double ddz = wz - m.summitZ();
                    double d2 = ddx * ddx + ddz * ddz;
                    if (d2 < bestDistSq) {
                        bestDistSq = d2;
                        best = m;
                    }
                }
            }
        }
        return best;
    }

    @Nullable
    private static PeakMassifSpec getOrCreateMassifInCell(
            long worldSeed, int cellX, int cellZ, int probKey, float probability
    ) {
        int slot = ((cellX * 73856093) ^ (cellZ * 19349663) ^ (int) (worldSeed ^ (worldSeed >>> 32)) ^ probKey) & CACHE_MASK;
        MassifCacheEntry cached = MASSIF_CACHE.get(slot);
        if (cached != null && cached.worldSeed == worldSeed
                && cached.cellX == cellX && cached.cellZ == cellZ && cached.probKey == probKey) {
            return cached.spec;
        }

        long seed = mix64(worldSeed
                ^ (cellX * 0x9E3779B97F4A7C15L)
                ^ (cellZ * 0xBF58476D1CE4E5B9L)
                ^ 0x35A1914ECAFEL);
        double roll = unitDouble(seed);
        PeakMassifSpec spec = null;
        if (roll < probability) {
            int midChunkX = cellX * MASSIF_CELL_CHUNKS + (MASSIF_CELL_CHUNKS / 2);
            int midChunkZ = cellZ * MASSIF_CELL_CHUNKS + (MASSIF_CELL_CHUNKS / 2);
            double jitterX = (unitDouble(mix64(seed ^ 0x101L)) - 0.5D) * 58.0D;
            double jitterZ = (unitDouble(mix64(seed ^ 0x202L)) - 0.5D) * 58.0D;
            double cx = midChunkX * 16.0D + 8.0D + jitterX;
            double cz = midChunkZ * 16.0D + 8.0D + jitterZ;
            int originChunkX = Mth.floor(cx) >> 4;
            int originChunkZ = Mth.floor(cz) >> 4;

            float yaw = nonGridAlignedYaw(unitDouble(mix64(seed ^ 0x303L)));
            double halfLen = 46.0D + unitDouble(mix64(seed ^ 0x404L)) * 22.0D;          // 46..68 blocks
            double outerFlank = 38.0D + unitDouble(mix64(seed ^ 0x505L)) * 18.0D;       // 38..56 blocks
            double crestHalf = 0.75D + unitDouble(mix64(seed ^ 0x606L)) * 1.00D;        // 1.5..3.5 blocks full width
            double peakGain = 30.0D + unitDouble(mix64(seed ^ 0x707L)) * 28.0D;         // +30..+58 blocks
            int ribCount = unitDouble(mix64(seed ^ 0x808L)) < 0.54D ? 3 : 4;            // 3 or 4 cirque faces
            int gendarmeCount = unitDouble(mix64(seed ^ 0x909L)) < 0.45D ? 1 : 2;       // 1 or 2 sub-peaks

            spec = new PeakMassifSpec(
                    originChunkX, originChunkZ, cx, cz, yaw,
                    halfLen, outerFlank, crestHalf, peakGain, ribCount, gendarmeCount, seed);
        }

        MASSIF_CACHE.set(slot, new MassifCacheEntry(worldSeed, cellX, cellZ, probKey, spec));
        return spec;
    }

    @Nullable
    private static CirqueColSpec getOrCreateColInCell(
            long worldSeed, int cellX, int cellZ, int probKey, float probability
    ) {
        int slot = ((cellX * 83492791) ^ (cellZ * 297121507) ^ (int) (worldSeed ^ (worldSeed >>> 32)) ^ probKey) & CACHE_MASK;
        ColCacheEntry cached = COL_CACHE.get(slot);
        if (cached != null && cached.worldSeed == worldSeed
                && cached.cellX == cellX && cached.cellZ == cellZ && cached.probKey == probKey) {
            return cached.spec;
        }

        long seed = mix64(worldSeed
                ^ (cellX * 0x94D049BB133111EBL)
                ^ (cellZ * 0xD6E8FEB86659FD93L)
                ^ 0x35C01CE0BEEFL);
        double roll = unitDouble(seed);
        CirqueColSpec spec = null;
        if (roll < probability) {
            int midChunkX = cellX * COL_CELL_CHUNKS + (COL_CELL_CHUNKS / 2);
            int midChunkZ = cellZ * COL_CELL_CHUNKS + (COL_CELL_CHUNKS / 2);
            double jitterX = (unitDouble(mix64(seed ^ 0x111L)) - 0.5D) * 48.0D;
            double jitterZ = (unitDouble(mix64(seed ^ 0x222L)) - 0.5D) * 48.0D;
            double cx = midChunkX * 16.0D + 8.0D + jitterX;
            double cz = midChunkZ * 16.0D + 8.0D + jitterZ;
            float yaw = nonGridAlignedYaw(unitDouble(mix64(seed ^ 0x333L)));

            // Enforce >= 28-block clearance from the nearest PeakMassifSpec summit horn
            PeakMassifSpec nearestMassif = findNearestMassifToPoint(worldSeed, cx, cz, DEFAULT_MASSIF_PROBABILITY);
            if (nearestMassif != null) {
                double sx = nearestMassif.summitX();
                double sz = nearestMassif.summitZ();
                double vx = cx - sx;
                double vz = cz - sz;
                double dist = Math.hypot(vx, vz);
                if (dist < 32.5D) {
                    double ux;
                    double uz;
                    if (dist > 0.01D) {
                        ux = vx / dist;
                        uz = vz / dist;
                    } else {
                        ux = Math.cos(yaw);
                        uz = Math.sin(yaw);
                    }
                    cx = sx + ux * 34.5D;
                    cz = sz + uz * 34.5D;
                    nearestMassif = findNearestMassifToPoint(worldSeed, cx, cz, DEFAULT_MASSIF_PROBABILITY);
                }
            }

            double finalClearance = nearestMassif == null
                    ? Double.POSITIVE_INFINITY
                    : Math.hypot(cx - nearestMassif.summitX(), cz - nearestMassif.summitZ());

            if (finalClearance >= MIN_COL_SUMMIT_CLEARANCE) {
                int originChunkX = Mth.floor(cx) >> 4;
                int originChunkZ = Mth.floor(cz) >> 4;
                double halfLen = 38.0D + unitDouble(mix64(seed ^ 0x444L)) * 18.0D;       // 38..56 blocks
                double throatHalf = 6.5D + unitDouble(mix64(seed ^ 0x555L)) * 4.0D;      // 6.5..10.5 blocks
                double bowlRadius = 13.0D + unitDouble(mix64(seed ^ 0x666L)) * 6.5D;     // 13..19.5 blocks
                double wallSpan = 14.5D + unitDouble(mix64(seed ^ 0x777L)) * 7.5D;       // 14.5..22 blocks
                double floorY = 114.0D + unitDouble(mix64(seed ^ 0x888L)) * 18.0D;       // 114..132 (2/3 <= 126 cloud sea)

                double guardX = nearestMassif != null ? nearestMassif.summitX() : Double.NaN;
                double guardZ = nearestMassif != null ? nearestMassif.summitZ() : Double.NaN;

                spec = new CirqueColSpec(
                        originChunkX, originChunkZ, cx, cz, yaw,
                        halfLen, throatHalf, bowlRadius, wallSpan, floorY, guardX, guardZ, seed);
            }
        }

        COL_CACHE.set(slot, new ColCacheEntry(worldSeed, cellX, cellZ, probKey, spec));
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
     * Fast in-chunk pre-filter reading {@code chunk.getNoiseBiome} directly ({@code O(1)} section array reads,
     * zero noise evaluations) across the chunk's {@code 4x4} quarts at the given quart Y elevations.
     */
    public static boolean hasAnyChunkNoiseBiomeMatch(
            ChunkAccess chunk,
            Set<String> targetBiomes,
            int quartYPrimary,
            int quartYSecondary
    ) {
        ChunkPos cpos = chunk.getPos();
        int baseQuartX = cpos.getMinBlockX() >> 2;
        int baseQuartZ = cpos.getMinBlockZ() >> 2;
        try {
            for (int qx = 0; qx < 4; qx++) {
                int gqx = baseQuartX + qx;
                for (int qz = 0; qz < 4; qz++) {
                    int gqz = baseQuartZ + qz;
                    String p1 = extractEntropicaBiomePath(chunk.getNoiseBiome(gqx, quartYPrimary, gqz));
                    if (p1 != null && targetBiomes.contains(p1)) {
                        return true;
                    }
                    if (quartYSecondary != quartYPrimary) {
                        String p2 = extractEntropicaBiomePath(chunk.getNoiseBiome(gqx, quartYSecondary, gqz));
                        if (p2 != null && targetBiomes.contains(p2)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            return true;
        }
        return false;
    }

    /**
     * Lock-free global quart biome lookup for coordinates outside {@code chunk}. Queries {@code biomeGetter}
     * strictly with an immutable {@link BlockPos} on cache misses and caches the resolved Entropica biome path.
     */
    @Nullable
    public static String sampleCachedEntropicaBiomePath(
            long worldSeed,
            int contextId,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            int qx,
            int qy,
            int qz
    ) {
        if (biomeGetter == null) {
            return null;
        }
        int slot = ((qx * 73856093) ^ (qz * 19349663) ^ (qy * 83492791) ^ contextId) & QUART_CACHE_MASK;
        QuartBiomeCacheEntry cached = QUART_BIOME_CACHE.get(slot);
        if (cached != null
                && cached.worldSeed == worldSeed
                && cached.contextId == contextId
                && cached.qx == qx
                && cached.qy == qy
                && cached.qz == qz) {
            return NON_ENTROPICA_BIOME_SENTINEL.equals(cached.entropicaPathOrEmpty)
                    ? null
                    : cached.entropicaPathOrEmpty;
        }

        String resolved = null;
        try {
            Holder<Biome> holder = biomeGetter.apply(new BlockPos((qx << 2) + 2, (qy << 2) + 2, (qz << 2) + 2));
            resolved = extractEntropicaBiomePath(holder);
        } catch (Throwable ignored) {
        }

        QUART_BIOME_CACHE.set(slot, new QuartBiomeCacheEntry(
                worldSeed,
                contextId,
                qx,
                qy,
                qz,
                resolved != null ? resolved : NON_ENTROPICA_BIOME_SENTINEL
        ));
        return resolved;
    }

    /**
     * Builds (or retrieves from lock-free cache) a world-aligned {@code 6x6} quart-lattice feather table for
     * {@code chunk}. In live worldgen ({@code hasLiveChunkBiomes == true}), reads the chunk's own {@code 4x4}
     * {@code getNoiseBiome} array first ({@code ~120 ns}) to fast-reject distant non-alpine chunks and fast-accept
     * deep interior alpine chunks without evaluating full {@code 12x12} multi-noise neighborhoods.
     */
    @Nullable
    public static double[][] getOrBuildChunkBiomeFeatherGrid(
            long worldSeed,
            int contextId,
            ChunkAccess chunk,
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            boolean hasLiveChunkBiomes,
            Set<String> targetBiomes,
            int probeY
    ) {
        ChunkPos cpos = chunk.getPos();
        int baseX = cpos.getMinBlockX();
        int baseZ = cpos.getMinBlockZ();
        int baseQuartX = baseX >> 2;
        int baseQuartZ = baseZ >> 2;
        int probeQuartY = probeY >> 2;
        int targetHash = targetBiomes.hashCode();

        if (hasLiveChunkBiomes) {
            int fSlot = ((cpos.x * 73856093) ^ (cpos.z * 19349663) ^ contextId ^ targetHash ^ probeQuartY) & FEATHER_CACHE_MASK;
            FeatherGridCacheEntry fCached = FEATHER_GRID_CACHE.get(fSlot);
            if (fCached != null
                    && fCached.worldSeed == worldSeed
                    && fCached.contextId == contextId
                    && fCached.chunkX == cpos.x
                    && fCached.chunkZ == cpos.z
                    && fCached.targetHash == targetHash
                    && fCached.probeQuartY == probeQuartY) {
                return fCached.grid == NO_BIOME_MATCH_SENTINEL ? null : fCached.grid;
            }

            boolean[][] mask = new boolean[12][12];
            int inChunkMatches = 0;
            for (int qx = 0; qx < 4; qx++) {
                int gqx = baseQuartX + qx;
                for (int qz = 0; qz < 4; qz++) {
                    int gqz = baseQuartZ + qz;
                    String p = null;
                    try {
                        p = extractEntropicaBiomePath(chunk.getNoiseBiome(gqx, probeQuartY, gqz));
                    } catch (Throwable ignored) {
                    }
                    boolean m = (p != null && targetBiomes.contains(p));
                    mask[4 + qx][4 + qz] = m;
                    if (m) {
                        inChunkMatches++;
                    }
                }
            }

            // Fast Exit 1: 0 matching quarts inside chunk -> check 12 immediate outer perimeter quarts
            if (inChunkMatches == 0) {
                boolean nearHit = false;
                for (int i = 0; i < OUTER_NEAR_PROBE_OFFSETS.length; i++) {
                    int oqx = baseQuartX + OUTER_NEAR_PROBE_OFFSETS[i][0];
                    int oqz = baseQuartZ + OUTER_NEAR_PROBE_OFFSETS[i][1];
                    String op = sampleCachedEntropicaBiomePath(worldSeed, contextId, biomeGetter, oqx, probeQuartY, oqz);
                    if (op != null && targetBiomes.contains(op)) {
                        nearHit = true;
                        break;
                    }
                }
                if (!nearHit) {
                    FEATHER_GRID_CACHE.set(fSlot, new FeatherGridCacheEntry(
                            worldSeed, contextId, cpos.x, cpos.z, targetHash, probeQuartY, NO_BIOME_MATCH_SENTINEL));
                    return null;
                }
            } else if (inChunkMatches == 16) {
                // Fast Exit 2: all 16 in-chunk quarts match -> check 12 outer margin quarts for full interior weight
                boolean allOuterMatch = true;
                for (int i = 0; i < OUTER_FULL_PROBE_OFFSETS.length; i++) {
                    int oqx = baseQuartX + OUTER_FULL_PROBE_OFFSETS[i][0];
                    int oqz = baseQuartZ + OUTER_FULL_PROBE_OFFSETS[i][1];
                    String op = sampleCachedEntropicaBiomePath(worldSeed, contextId, biomeGetter, oqx, probeQuartY, oqz);
                    if (op == null || !targetBiomes.contains(op)) {
                        allOuterMatch = false;
                        break;
                    }
                }
                if (allOuterMatch) {
                    FEATHER_GRID_CACHE.set(fSlot, new FeatherGridCacheEntry(
                            worldSeed, contextId, cpos.x, cpos.z, targetHash, probeQuartY, FULL_BIOME_WEIGHT_SENTINEL));
                    return FULL_BIOME_WEIGHT_SENTINEL;
                }
            }

            boolean anyMatch = inChunkMatches > 0;
            boolean allMatch = inChunkMatches == 16;
            for (int gx = 0; gx < 12; gx++) {
                int gqx = baseQuartX + gx - 4;
                for (int gz = 0; gz < 12; gz++) {
                    if (gx >= 4 && gx <= 7 && gz >= 4 && gz <= 7) {
                        continue;
                    }
                    int gqz = baseQuartZ + gz - 4;
                    String p = sampleCachedEntropicaBiomePath(worldSeed, contextId, biomeGetter, gqx, probeQuartY, gqz);
                    boolean m = (p != null && targetBiomes.contains(p));
                    mask[gx][gz] = m;
                    if (m) {
                        anyMatch = true;
                    } else {
                        allMatch = false;
                    }
                }
            }

            if (!anyMatch) {
                FEATHER_GRID_CACHE.set(fSlot, new FeatherGridCacheEntry(
                        worldSeed, contextId, cpos.x, cpos.z, targetHash, probeQuartY, NO_BIOME_MATCH_SENTINEL));
                return null;
            }
            if (allMatch) {
                FEATHER_GRID_CACHE.set(fSlot, new FeatherGridCacheEntry(
                        worldSeed, contextId, cpos.x, cpos.z, targetHash, probeQuartY, FULL_BIOME_WEIGHT_SENTINEL));
                return FULL_BIOME_WEIGHT_SENTINEL;
            }

            double[][] smoothed = convolveFeatherMask(mask);
            FEATHER_GRID_CACHE.set(fSlot, new FeatherGridCacheEntry(
                    worldSeed, contextId, cpos.x, cpos.z, targetHash, probeQuartY, smoothed));
            return smoothed;
        }

        // Headless unit-test path (hasLiveChunkBiomes == false): never touch cross-test caches, never pass MutableBlockPos
        boolean[][] mask = new boolean[12][12];
        boolean anyMatch = false;
        boolean allMatch = true;
        for (int gx = 0; gx < 12; gx++) {
            int qx = baseQuartX + gx - 4;
            int sampleX = (qx << 2) + 2;
            for (int gz = 0; gz < 12; gz++) {
                int qz = baseQuartZ + gz - 4;
                int sampleZ = (qz << 2) + 2;
                boolean match = matchesTargetBiomeHeadless(biomeGetter, chunk, targetBiomes, sampleX, probeY, sampleZ);
                mask[gx][gz] = match;
                if (match) {
                    anyMatch = true;
                } else {
                    allMatch = false;
                }
            }
        }
        if (!anyMatch) {
            return null;
        }
        if (allMatch) {
            return FULL_BIOME_WEIGHT_SENTINEL;
        }
        return convolveFeatherMask(mask);
    }

    private static double[][] convolveFeatherMask(boolean[][] mask) {
        double[][] smoothed = new double[6][6];
        double invTotal = FEATHER_KERNEL_SUM > 0.0D ? (1.0D / FEATHER_KERNEL_SUM) : 0.0D;
        for (int ix = 0; ix < 6; ix++) {
            int centerGx = ix + 3;
            for (int iz = 0; iz < 6; iz++) {
                int centerGz = iz + 3;
                double weightedSum = 0.0D;
                for (int dx = -3; dx <= 3; dx++) {
                    double[] kRow = FEATHER_KERNEL_7X7[dx + 3];
                    boolean[] mRow = mask[centerGx + dx];
                    for (int dz = -3; dz <= 3; dz++) {
                        if (mRow[centerGz + dz]) {
                            weightedSum += kRow[dz + 3];
                        }
                    }
                }
                smoothed[ix][iz] = weightedSum * invTotal;
            }
        }
        return smoothed;
    }

    /**
     * Evaluates the world-aligned {@code C^2}-smooth feather weight in {@code [0, 1]} at chunk-local {@code (lx, lz)}.
     */
    public static double sampleBiomeFeatherWeight(double[][] cornerWeights, int lx, int lz) {
        double gx = (lx + 2) * 0.25D;
        double gz = (lz + 2) * 0.25D;
        int ix = Mth.clamp((int) gx, 0, 4);
        int iz = Mth.clamp((int) gz, 0, 4);
        double fx = smoothstep01(gx - ix);
        double fz = smoothstep01(gz - iz);

        double w0 = Mth.lerp(fx, cornerWeights[ix][iz], cornerWeights[ix + 1][iz]);
        double w1 = Mth.lerp(fx, cornerWeights[ix][iz + 1], cornerWeights[ix + 1][iz + 1]);
        return c2Smoothstep(Mth.lerp(fz, w0, w1));
    }

    private static boolean matchesTargetBiomeHeadless(
            @Nullable Function<BlockPos, Holder<Biome>> biomeGetter,
            ChunkAccess chunk,
            Set<String> targetBiomes,
            int wx,
            int wy,
            int wz
    ) {
        Holder<Biome> h = null;
        if (biomeGetter != null) {
            try {
                h = biomeGetter.apply(new BlockPos(wx, wy, wz));
            } catch (Throwable ignored) {
            }
        }
        if (h == null) {
            try {
                h = chunk.getNoiseBiome(wx >> 2, wy >> 2, wz >> 2);
            } catch (Throwable ignored) {
            }
        }
        String path = extractEntropicaBiomePath(h);
        if (path != null && targetBiomes.contains(path)) {
            return true;
        }
        return biomeGetter == null && path == null;
    }

    /**
     * Adjusts pre-carve {@code ChunkGenerator.getFirstOccupiedHeight} samples for active sharp-peak
     * horn and cirque-col landforms so surface structures see accurate post-carve elevations.
     */
    public static int adjustHeightForPeakAndColCarvers(
            @Nullable RandomState randomState,
            long fallbackSeed,
            @Nullable Holder<Biome> biomeHolder,
            int wx,
            int wz,
            int rawHeightOccupied
    ) {
        return adjustHeightForPeakAndColCarvers(
                randomState, fallbackSeed, biomeHolder, wx, wz, rawHeightOccupied, DEFAULT_OVERWORLD_MAX_Y);
    }

    public static int adjustHeightForPeakAndColCarvers(
            @Nullable RandomState randomState,
            long fallbackSeed,
            @Nullable Holder<Biome> biomeHolder,
            int wx,
            int wz,
            int rawHeightOccupied,
            int maxY
    ) {
        if (!EntropicaConfig.ENABLE_ALPINE_VALLEY_CARVERS.get() || rawHeightOccupied < 94) {
            return rawHeightOccupied;
        }
        String path = extractEntropicaBiomePath(biomeHolder);
        if (path == null) {
            return rawHeightOccupied;
        }
        boolean hasHorn = HORN_ARETE_BIOMES.contains(path);
        boolean hasCol = CIRQUE_COL_BIOMES.contains(path);
        if (!hasHorn && !hasCol) {
            return rawHeightOccupied;
        }

        long worldSeed = resolveCanonicalSeed(randomState, fallbackSeed);
        int topSolidY = rawHeightOccupied - 1;
        int chunkX = wx >> 4;
        int chunkZ = wz >> 4;
        double bx = wx + 0.5D;
        double bz = wz + 0.5D;

        if (hasHorn) {
            List<PeakMassifSpec> massifs = findMassifsReachingChunk(
                    worldSeed, chunkX, chunkZ, DEFAULT_MASSIF_PROBABILITY);
            PeakColumnSample ps = evaluatePeakColumn(massifs, bx, bz, topSolidY, maxY);
            if (ps.modified()) {
                topSolidY = ps.targetTopY();
            }
        }

        if (hasCol) {
            List<CirqueColSpec> cols = findColsReachingChunk(
                    worldSeed, chunkX, chunkZ, DEFAULT_COL_PROBABILITY);
            ColColumnSample cs = evaluateColColumn(cols, bx, bz, topSolidY);
            if (cs.carved() && cs.targetTopY() < topSolidY) {
                topSolidY = cs.targetTopY();
            }
        }

        return topSolidY + 1;
    }

    /**
     * Generates a natural non-cardinal strike angle in {@code [0, 2*PI)} gently nudged away from
     * exact cardinal {@code 0, PI/2, PI, 3*PI/2} axes so ridges never align with the block grid.
     */
    private static float nonGridAlignedYaw(double u01) {
        int quadrant = Mth.clamp((int) (u01 * 4.0D), 0, 3);
        double frac = (u01 * 4.0D) - quadrant;
        // Map frac into [0.16 * PI/2 .. 0.84 * PI/2] (~14.4..75.6 deg inside each quadrant)
        double inQuad = (0.16D + frac * 0.68D) * (Math.PI * 0.5D);
        return (float) (quadrant * (Math.PI * 0.5D) + inQuad);
    }

    private static double smoothstep01(double t) {
        double c = Mth.clamp(t, 0.0D, 1.0D);
        return c * c * (3.0D - 2.0D * c);
    }

    /**
     * Quintic {@code C^2} smoothstep {@code 6t^5 - 15t^4 + 10t^3} on {@code [0, 1]}.
     */
    private static double c2Smoothstep(double t) {
        double c = Mth.clamp(t, 0.0D, 1.0D);
        return c * c * c * (c * (c * 6.0D - 15.0D) + 10.0D);
    }

    /**
     * {@code C^2} smoothstep-squared falloff {@code (1 - u^2 * (3 - 2u))^2}:
     * equals {@code 1.0} at {@code u = 0} and vanishes with zero value, slope, and curvature at {@code u = 1}.
     */
    private static double c2Falloff(double u) {
        double s = 1.0D - smoothstep01(u);
        return s * s;
    }

    /**
     * Holds {@code 1.0} up to {@code fadeStart}, then applies {@link #c2Falloff(double)} over {@code [fadeStart, 1.0]}.
     */
    private static double c2WindowFade(double u, double fadeStart) {
        if (u <= fadeStart) {
            return 1.0D;
        }
        if (u >= 1.0D) {
            return 0.0D;
        }
        return c2Falloff((u - fadeStart) / Math.max(0.001D, 1.0D - fadeStart));
    }

    /**
     * {@code C^2}-continuous polynomial smooth maximum (zero residual outside {@code |a - b| < k}).
     */
    private static double smoothMax(double a, double b, double k) {
        if (k <= 0.0001D) {
            return Math.max(a, b);
        }
        double h = Math.max(k - Math.abs(a - b), 0.0D) / k;
        return Math.max(a, b) + h * h * h * k * (1.0D / 6.0D);
    }

    /**
     * 2-octave {@code C^2} quintic 2D gradient noise in {@code [-1, 1]}.
     */
    public static double fbmQuintic2D(double x, double z, long seed) {
        double n1 = quinticNoise2D(x, z, seed);
        double n2 = quinticNoise2D(x * 2.13D + 7.3D, z * 2.13D - 5.9D, seed ^ 0x9E3779B97F4A7C15L);
        return Mth.clamp(n1 * 0.68D + n2 * 0.32D, -1.0D, 1.0D);
    }

    /**
     * Single-octave {@code C^2} quintic 2D Perlin-style gradient noise in {@code [-1, 1]}.
     */
    public static double quinticNoise2D(double x, double z, long seed) {
        int ix = Mth.floor(x);
        int iz = Mth.floor(z);
        double fx = x - ix;
        double fz = z - iz;

        double u = fx * fx * fx * (fx * (fx * 6.0D - 15.0D) + 10.0D);
        double v = fz * fz * fz * (fz * (fz * 6.0D - 15.0D) + 10.0D);

        double n00 = gradDot(ix, iz, fx, fz, seed);
        double n10 = gradDot(ix + 1, iz, fx - 1.0D, fz, seed);
        double n01 = gradDot(ix, iz + 1, fx, fz - 1.0D, seed);
        double n11 = gradDot(ix + 1, iz + 1, fx - 1.0D, fz - 1.0D, seed);

        double nx0 = Mth.lerp(u, n00, n10);
        double nx1 = Mth.lerp(u, n01, n11);
        return Mth.clamp(Mth.lerp(v, nx0, nx1) * 1.4142D, -1.0D, 1.0D);
    }

    private static double gradDot(int gx, int gz, double dx, double dz, long seed) {
        long h = mix64(seed ^ (gx * 0x9E3779B97F4A7C15L) ^ (gz * 0xBF58476D1CE4E5B9L));
        int idx = (int) (h >>> 60) & 15;
        return GRAD_X[idx] * dx + GRAD_Z[idx] * dz;
    }

    public static long mix64(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    public static double unitDouble(long mixed) {
        return ((mixed >>> 11) * 0x1.0p-53D);
    }
}
