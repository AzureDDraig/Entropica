package ddraig.net.entropica.client.worldgen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ddraig.net.entropica.config.EntropicaConfig;
import ddraig.net.entropica.worldgen.biome.BiomeAtmosphereProfile;
import ddraig.net.entropica.worldgen.biome.BiomeTransitionMath;
import ddraig.net.entropica.worldgen.biome.EntropicaBiomeAtmospheres;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

import java.lang.ref.WeakReference;
import java.util.Arrays;

/**
 * Volumetric Fog 2.0 — 100% TerraBlender, Sodium/Rubidium/Embeddium, and Iris/Oculus Shader-Compatible
 * Multi-LOD 3D Biome Volumetric Fog Bank &amp; Billowing Mist Renderer.
 *
 * <p>Solves both classic horizontal-slice artifacts ("3 wispy sheets") and short-range biome pop-in
 * ("only visible once inside the biome") via a zero-GC Dual-Ring World-Snapped Spatial Field:</p>
 * <ul>
 *     <li><b>Near/Mid Volumetric Grid ({@code 4m} cells, {@code 31x31} active cells = {@code [-60..+64]} blocks)</b>:
 *     Crisp terrain, fluid, canopy, and mountain-ledge conformity around the camera with {@code 5}, {@code 7},
 *     or {@code 9} counter-scrolling, rotated cloud-textured horizontal strata ({@link #MIST_NOISE_TEXTURE})
 *     paired with world-hashed orthogonal 3D billowing vertical mist curtains ({@link #MIST_CURTAIN_TEXTURE}).</li>
 *     <li><b>Far Biome-Vista Grid ({@code 8m} cells, {@code 51x51} active cells = {@code [-200..+208]} blocks,
 *     active out to {@code effectiveMaxRadius} in {@code [32..192]}, default {@code 136} blocks)</b>:
 *     Chunk-accelerated distant volumetric fog banks with seamless {@code 42..54m} partition-of-unity cross-fade
 *     and {@code 96..168m} vertical overlook range so players standing in neighbouring Plains, Forests, Oceans,
 *     or high alpine summits clearly see rolling mist blanketing distant biomes before entering them.</li>
 *     <li><b>Anti-Pancake Grazing Filter + 4-Border-Feathered 3D Curtains</b>:
 *     Horizontal strata smoothly fade out as sightlines approach edge-on ({@link #computeHorizontalGrazingFade}),
 *     handing off seamlessly to 2-segment alpha-feathered crossed vertical curtains whose top/bottom edges are
 *     C2-feathered in texture space and whose edge-on orientations vanish via {@link #computeVerticalCurtainAngleFade}.</li>
 * </ul>
 *
 * <p>Uses exclusively {@link BiomeRenderTypes#translucentAtmosphere(ResourceLocation)} ({@code writeDepth = false})
 * with CPU-evaluated sky/block lightmap shading, zero raw {@code RenderSystem} state mutations, zero custom core
 * shaders, and zero per-frame heap allocations.</p>
 */
public final class BiomeVolumetricFogRenderer {
    /** Legacy single-ring reference outer radius preserved for backward-compatible envelope unit tests. */
    public static final float MAX_MIST_RADIUS = 48.0F;

    /** Default Volumetric Fog 2.0 distant biome vista radius (in blocks). */
    public static final float DEFAULT_VISTA_MIST_RADIUS = 136.0F;

    /** Minimum configurable volumetric fog render distance (in blocks). */
    public static final float MIN_VISTA_MIST_RADIUS = 32.0F;

    /** Maximum configurable volumetric fog render distance (in blocks). */
    public static final float MAX_VISTA_MIST_RADIUS = 192.0F;

    /** Inner near-plane safety exclusion radius (in blocks) inside which mist alpha is strictly {@code 0.0F}. */
    public static final float NEAR_CLIP_SAFE_RADIUS = 3.0F;

    /** Horizontal distance (in blocks) where Near ({@code 4m}) and Far ({@code 8m}) LOD rings begin cross-fading. */
    public static final float NEAR_RING_CROSSFADE_START = 42.0F;

    /** Horizontal distance (in blocks) where Near ({@code 4m}) ring completes C1 fade-out into Far ({@code 8m}) ring. */
    public static final float NEAR_RING_CROSSFADE_END = 54.0F;

    /** Vertical delta (in blocks) where alpine/overlook vertical mist attenuation begins. */
    public static final float VERTICAL_FADE_START_BLOCKS = 96.0F;

    /** Vertical delta (in blocks) where alpine/overlook vertical mist attenuation reaches {@code 0.0F}. */
    public static final float VERTICAL_FADE_END_BLOCKS = 168.0F;

    /** Cell spacing (in blocks) of the Near/Mid high-conformity volumetric grid. */
    public static final int NEAR_CELL_SIZE = 4;

    /** Cell spacing (in blocks) of the Far Biome-Vista volumetric grid. */
    public static final int FAR_CELL_SIZE = 8;

    /** Number of horizontal cloud strata rendered in the Far Biome-Vista LOD ring. */
    public static final int FAR_VISTA_STRATA_COUNT = 4;

    /** Seamless {@code 256x256} toroidal FBM + Worley cloud-mist alpha/luminance noise texture. */
    public static final ResourceLocation MIST_NOISE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/environment/volumetric_mist_noise.png");

    /** U-seamless {@code 256x128} vertical mist curtain texture (C2-feathered to {@code alpha = 0} at {@code v = 0} and {@code v = 1}). */
    public static final ResourceLocation MIST_CURTAIN_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/environment/volumetric_mist_curtain.png");

    private static final float NEAR_PEAK_START_BLOCKS = 7.0F;
    private static final float LEGACY_FAR_FADE_START_BLOCKS = 28.0F;
    private static final float VISTA_PLATEAU_FRACTION = 0.72F;

    private static final int FULL_LIGHT = 15728880;

    // Quality-tiered normalized vertical strata heights inside [baseY .. baseY + scaledThickness]
    private static final float[] STRATA_QUALITY_1_FAST = {
            0.10F, 0.28F, 0.48F, 0.68F, 0.87F
    };
    private static final float[] STRATA_QUALITY_2_HIGH = {
            0.08F, 0.20F, 0.33F, 0.47F, 0.61F, 0.75F, 0.89F
    };
    private static final float[] STRATA_QUALITY_3_ULTRA = {
            0.06F, 0.16F, 0.27F, 0.38F, 0.50F, 0.62F, 0.73F, 0.84F, 0.93F
    };
    private static final float[] STRATA_FAR_VISTA = {
            0.16F, 0.39F, 0.63F, 0.86F
    };

    // Per-stratum world UV scales (~0.038..0.062 in Near ring, broader rolling banks in Far ring),
    // rotation cosines/sines, and counter-shearing drift directions across up to 9 strata
    private static final double[] NEAR_STRATUM_UV_SCALES = {
            0.038D, 0.045D, 0.052D, 0.041D, 0.057D, 0.048D, 0.062D, 0.044D, 0.055D
    };
    private static final double[] FAR_STRATUM_UV_SCALES = {
            0.028D, 0.035D, 0.042D, 0.049D
    };
    private static final float[] STRATUM_ROT_ANGLES = {
            0.00F, 1.14F, 2.39F, 3.72F, 4.96F, 0.61F, 1.87F, 3.12F, 4.38F
    };
    private static final double[] STRATUM_ROT_COS = new double[STRATUM_ROT_ANGLES.length];
    private static final double[] STRATUM_ROT_SIN = new double[STRATUM_ROT_ANGLES.length];
    private static final double[] STRATUM_DRIFT_U = {
            0.88D, -0.64D, 0.39D, -0.91D, 0.73D, -0.46D, 0.82D, -0.58D, 0.67D
    };
    private static final double[] STRATUM_DRIFT_V = {
            0.47D, 0.77D, -0.92D, -0.41D, 0.68D, 0.89D, -0.57D, 0.81D, -0.74D
    };

    static {
        for (int i = 0; i < STRATUM_ROT_ANGLES.length; i++) {
            STRATUM_ROT_COS[i] = Math.cos(STRATUM_ROT_ANGLES[i]);
            STRATUM_ROT_SIN[i] = Math.sin(STRATUM_ROT_ANGLES[i]);
        }
    }

    // Dual-ring world-snapped grid dimensions:
    // Near/Mid ring: 31x31 cells * 4m = [-60..+64] blocks (comfortably encloses 54m fade-out + 2.5m move tolerance)
    // Far Vista ring: 51x51 cells * 8m = [-200..+208] blocks (comfortably encloses 192m max radius + 2.5m move tolerance)
    private static final int NEAR_GRID_CELLS = 31;
    private static final int FAR_GRID_CELLS = 51;

    // Cache refresh thresholds: at most once every 4 ticks or >= 2.5 blocks camera movement
    private static final long CACHE_REFRESH_TICKS = 4L;
    private static final double CACHE_MOVE_THRESHOLD_SQ = 2.5D * 2.5D;

    // Minimum sky brightness required above surface (prevents indoor / underground cave rendering)
    private static final int MIN_SKY_LIGHT = 4;

    // Beer-Lambert calibrated opacities matched across Near (5/7/9 strata, 4m cells) & Far (4 strata, 8m cells)
    // so integrated vertical optical depth and horizontal ray extinction/meter match seamlessly across 42..54m
    private static final float NEAR_TRANSLUCENT_STRATUM_BASE_OPACITY = 0.25F; // Normalized by (7.0F / strataCount)
    private static final float NEAR_EMISSIVE_STRATUM_BASE_OPACITY = 0.22F;
    private static final float FAR_TRANSLUCENT_STRATUM_OPACITY = 0.41F;
    private static final float FAR_EMISSIVE_STRATUM_OPACITY = 0.36F;

    private static final float NEAR_TRANSLUCENT_CURTAIN_OPACITY = 0.22F;
    private static final float NEAR_EMISSIVE_CURTAIN_OPACITY = 0.19F;
    private static final float FAR_TRANSLUCENT_CURTAIN_OPACITY = 0.44F;
    private static final float FAR_EMISSIVE_CURTAIN_OPACITY = 0.38F;

    // Maximum corner baseY excursion from cell median before terrace clamping engages (prevents wall-climbing triangles)
    private static final float NEAR_LEDGE_MAX_EXCURSION = 1.65F;
    private static final float FAR_LEDGE_MAX_EXCURSION = 2.85F;

    // Separable 3x3 binomial Gaussian weights ([1, 2, 1; 2, 4, 2; 1, 2, 1] / 16)
    private static final float[] KERNEL_3X3 = {
            1.0F, 2.0F, 1.0F,
            2.0F, 4.0F, 2.0F,
            1.0F, 2.0F, 1.0F
    };

    // Pre-allocated Zero-GC Dual-Ring Spatial Grids (Client Render Thread Only)
    private static final MistRingGrid NEAR_RING = new MistRingGrid(NEAR_CELL_SIZE, NEAR_GRID_CELLS, false);
    private static final MistRingGrid FAR_RING = new MistRingGrid(FAR_CELL_SIZE, FAR_GRID_CELLS, true);

    // Pre-allocated Zero-GC 32x32 Chunk Mist Presence & 1-Chunk Halo Cache (covers 512x512 blocks around camera)
    private static final int CHUNK_CACHE_AXIS = 32;
    private static final int CHUNK_CACHE_COUNT = CHUNK_CACHE_AXIS * CHUNK_CACHE_AXIS;
    private static final byte[] CHUNK_MIST_STATE = new byte[CHUNK_CACHE_COUNT];
    private static final byte[] CHUNK_HALO_STATE = new byte[CHUNK_CACHE_COUNT];
    private static final int[] CHUNK_PROBE_OFFSETS = { 1, 8, 14 };
    private static int chunkCacheOriginX = 0;
    private static int chunkCacheOriginZ = 0;

    private static final BlockPos.MutableBlockPos MUTABLE_SAMPLE_POS = new BlockPos.MutableBlockPos();

    private static WeakReference<ClientLevel> cachedLevelRef = null;
    private static long lastCacheGameTime = Long.MIN_VALUE;
    private static double lastCacheCamX = Double.NaN;
    private static double lastCacheCamY = Double.NaN;
    private static double lastCacheCamZ = Double.NaN;
    private static float lastCachedEffectiveMaxRadius = -1.0F;

    private BiomeVolumetricFogRenderer() {}

    // =========================================================================
    // Pure Headless-Safe Deterministic Math Helpers (Suites 6, 25, & 31)
    // =========================================================================

    /**
     * Legacy single-ring radial distance envelope preserved for deterministic regression tests.
     *
     * <ul>
     *     <li>Strictly {@code 0.0F} inside {@code <= 3.0F} blocks so mist quads never clip the camera near plane.</li>
     *     <li>C1 Hermite ramp across {@code 3.0F .. 7.0F} blocks.</li>
     *     <li>Full {@code 1.0F} plateau across {@code 7.0F .. 28.0F} blocks (for {@code maxRadius = 48.0F}).</li>
     *     <li>C1 Hermite fade to {@code 0.0F} at {@code maxRadius}.</li>
     * </ul>
     */
    public static float computeMistDistanceEnvelope(float horizontalDist, float maxRadius) {
        if (!Float.isFinite(horizontalDist) || !Float.isFinite(maxRadius)) {
            return 0.0F;
        }
        if (maxRadius <= NEAR_CLIP_SAFE_RADIUS || horizontalDist <= NEAR_CLIP_SAFE_RADIUS || horizontalDist >= maxRadius) {
            return 0.0F;
        }

        float nearFull = Math.min(NEAR_PEAK_START_BLOCKS,
                NEAR_CLIP_SAFE_RADIUS + (maxRadius - NEAR_CLIP_SAFE_RADIUS) * 0.25F);
        float farStart = Math.max(nearFull,
                Math.min(LEGACY_FAR_FADE_START_BLOCKS, maxRadius - Math.max(4.0F, (maxRadius - nearFull) * 0.35F)));

        if (horizontalDist < nearFull) {
            return BiomeTransitionMath.smoothstep(NEAR_CLIP_SAFE_RADIUS, nearFull, horizontalDist);
        }
        if (horizontalDist <= farStart) {
            return 1.0F;
        }
        return 1.0F - BiomeTransitionMath.smoothstep(farStart, maxRadius, horizontalDist);
    }

    /**
     * Volumetric Fog 2.0 unified radial distance envelope supporting distant biome vistas
     * ({@code effectiveMaxRadius} in {@code [32..192]}, default {@code 136} blocks).
     *
     * <ul>
     *     <li>Strictly {@code 0.0F} inside {@code <= 3.0F} blocks (camera near-plane safety).</li>
     *     <li>Smooth C1 Hermite ramp across {@code 3.0F .. 7.0F} blocks.</li>
     *     <li>Lush {@code 1.0F} plateau all the way out to {@code 0.72 * effectiveMaxRadius}
     *     ({@code ~97.9} blocks at default {@code 136m}).</li>
     *     <li>Smooth C1 Hermite fade to {@code 0.0F} at {@code effectiveMaxRadius}.</li>
     * </ul>
     */
    public static float computeVistaDistanceEnvelope(float horizontalDist, float effectiveMaxRadius) {
        if (!Float.isFinite(horizontalDist) || !Float.isFinite(effectiveMaxRadius)) {
            return 0.0F;
        }
        if (effectiveMaxRadius <= NEAR_CLIP_SAFE_RADIUS
                || horizontalDist <= NEAR_CLIP_SAFE_RADIUS
                || horizontalDist >= effectiveMaxRadius) {
            return 0.0F;
        }

        float nearFull = Math.min(NEAR_PEAK_START_BLOCKS,
                NEAR_CLIP_SAFE_RADIUS + (effectiveMaxRadius - NEAR_CLIP_SAFE_RADIUS) * 0.25F);
        float plateauEnd = Math.max(nearFull, effectiveMaxRadius * VISTA_PLATEAU_FRACTION);

        if (horizontalDist < nearFull) {
            return BiomeTransitionMath.smoothstep(NEAR_CLIP_SAFE_RADIUS, nearFull, horizontalDist);
        }
        if (horizontalDist <= plateauEnd) {
            return 1.0F;
        }
        return 1.0F - BiomeTransitionMath.smoothstep(plateauEnd, effectiveMaxRadius, horizontalDist);
    }

    /**
     * Evaluates the Near/Mid ({@code 4m} cell) ring radial envelope, holding full weight inside
     * {@code 42.0F} blocks and C1-fading cleanly to {@code 0.0F} across {@code 42.0F .. 54.0F} blocks.
     * Forms an exact partition of unity with {@link #computeFarVistaRingEnvelope(float, float)}.
     */
    public static float computeNearRingEnvelope(float horizontalDist, float effectiveMaxRadius) {
        if (!Float.isFinite(horizontalDist) || horizontalDist >= NEAR_RING_CROSSFADE_END) {
            return 0.0F;
        }
        float total = computeVistaDistanceEnvelope(horizontalDist, effectiveMaxRadius);
        if (total <= 0.0F) {
            return 0.0F;
        }
        float farBlend = BiomeTransitionMath.smoothstep(NEAR_RING_CROSSFADE_START, NEAR_RING_CROSSFADE_END, horizontalDist);
        return total * (1.0F - farBlend);
    }

    /**
     * Evaluates the Far Biome-Vista ({@code 8m} cell) ring radial envelope, strictly {@code 0.0F}
     * inside {@code <= 42.0F} blocks, C1-ramping in across {@code 42.0F .. 54.0F} blocks, holding
     * a {@code 1.0F} plateau out to {@code 0.72 * effectiveMaxRadius}, and C1-fading to {@code 0.0F}
     * at {@code effectiveMaxRadius}.
     */
    public static float computeFarVistaRingEnvelope(float horizontalDist, float effectiveMaxRadius) {
        if (!Float.isFinite(horizontalDist) || horizontalDist <= NEAR_RING_CROSSFADE_START) {
            return 0.0F;
        }
        float total = computeVistaDistanceEnvelope(horizontalDist, effectiveMaxRadius);
        if (total <= 0.0F) {
            return 0.0F;
        }
        float farBlend = BiomeTransitionMath.smoothstep(NEAR_RING_CROSSFADE_START, NEAR_RING_CROSSFADE_END, horizontalDist);
        return total * farBlend;
    }

    /**
     * Clamps the user-configured volumetric fog distance ({@code [32..192]}) against the client's
     * active chunk render distance ({@code effectiveRenderDistanceChunks * 16 - 4}) so the renderer
     * never probes unloaded chunks beyond the client view horizon.
     */
    public static float computeEffectiveVistaRadius(int configuredDistanceBlocks, int effectiveRenderDistanceChunks) {
        int clampedConfigured = Mth.clamp(configuredDistanceBlocks, (int) MIN_VISTA_MIST_RADIUS, (int) MAX_VISTA_MIST_RADIUS);
        int renderDistLimit = Math.max((int) MIN_VISTA_MIST_RADIUS, effectiveRenderDistanceChunks * 16 - 4);
        return (float) Math.min(clampedConfigured, renderDistLimit);
    }

    /**
     * Evaluates the vertical elevation delta attenuation ({@code 1.0F} inside {@code <= 96.0F} blocks,
     * C1-fading to {@code 0.0F} at {@code 168.0F} blocks) so alpine summits can look down onto misty valleys.
     */
    public static float computeVerticalDistanceFade(float verticalDist) {
        if (!Float.isFinite(verticalDist)) {
            return 0.0F;
        }
        float absVert = Math.abs(verticalDist);
        if (absVert <= VERTICAL_FADE_START_BLOCKS) {
            return 1.0F;
        }
        if (absVert >= VERTICAL_FADE_END_BLOCKS) {
            return 0.0F;
        }
        return 1.0F - BiomeTransitionMath.smoothstep(VERTICAL_FADE_START_BLOCKS, VERTICAL_FADE_END_BLOCKS, absVert);
    }

    /**
     * Anti-pancake grazing-angle filter ({@code smoothstep(0.015F, 0.16F, absSinElev)}) applied to
     * horizontal mist strata where {@code absSinElev = |stratumY - camY| / max(0.5F, dist3D)}.
     * Eliminates sharp edge-on horizontal lines when viewing mist layers near camera eye height.
     */
    public static float computeHorizontalGrazingFade(float absSinElev) {
        if (!Float.isFinite(absSinElev) || absSinElev <= 0.015F) {
            return 0.0F;
        }
        return BiomeTransitionMath.smoothstep(0.015F, 0.16F, absSinElev);
    }

    /**
     * Evaluates true 3D triangle-normal grazing &amp; non-planar twist attenuation for a sloped mist quad
     * of width {@code cellSize} centered at camera-relative {@code (rxMid, ryMid, rzMid)}.
     *
     * <p>When a player looks uphill along a tilted alpine slope, {@code |ryMid| / dist3D} can remain
     * large even while the sightline skims edge-on across one or both triangles of the tilted quad.
     * Measuring {@code |dot(viewRay, triNormal)|} across both split triangles plus diagonal twist
     * guarantees zero polygon creases or sheet facets on sloped mountain terrain while equaling
     * {@link #computeHorizontalGrazingFade} identically on flat ground.</p>
     */
    public static float computeSlopedQuadGrazingFade(
            float cellSize,
            float rxMid,
            float ryMid,
            float rzMid,
            float y00,
            float y10,
            float y11,
            float y01) {
        float dist3D = Math.max(0.5F, Mth.sqrt(rxMid * rxMid + ryMid * ryMid + rzMid * rzMid));
        float invCell = 1.0F / Math.max(1.0F, cellSize);

        // Triangle A (00, 01, 11) & Triangle B (00, 11, 10) upward normals: (-sx, 1, -sz)
        float sxA = (y11 - y01) * invCell;
        float szA = (y01 - y00) * invCell;
        float normA = Mth.sqrt(sxA * sxA + 1.0F + szA * szA);
        float absSinA = Math.abs(-rxMid * sxA + ryMid - rzMid * szA) / (dist3D * normA);

        float sxB = (y10 - y00) * invCell;
        float szB = (y11 - y10) * invCell;
        float normB = Mth.sqrt(sxB * sxB + 1.0F + szB * szB);
        float absSinB = Math.abs(-rxMid * sxB + ryMid - rzMid * szB) / (dist3D * normB);

        float grazing = computeHorizontalGrazingFade(Math.min(absSinA, absSinB));
        float twistNorm = Math.abs((y00 + y11) - (y10 + y01)) * invCell;
        float twistFade = 1.0F - BiomeTransitionMath.smoothstep(0.22F, 0.55F, twistNorm);
        return grazing * twistFade;
    }

    /**
     * Edge-on normal filter ({@code smoothstep(0.08F, 0.38F, absDotNormal)}) applied to each 3D
     * vertical billowing mist curtain so edge-on vertical ribbons vanish smoothly while their
     * orthogonal partner curtain carries full volumetric density across {@code 360°} camera rotation.
     */
    public static float computeVerticalCurtainAngleFade(float absDotNormal) {
        if (!Float.isFinite(absDotNormal) || absDotNormal <= 0.08F) {
            return 0.0F;
        }
        return BiomeTransitionMath.smoothstep(0.08F, 0.38F, absDotNormal);
    }

    /**
     * Returns the number of horizontal cloud strata rendered in the Near/Mid volumetric ring for
     * {@code quality} ({@code 1 = Fast -> 5}, {@code 2 = High -> 7}, {@code 3 = Ultra -> 9}).
     */
    public static int getStrataCountForQuality(int quality) {
        int clamped = Mth.clamp(quality, 1, 3);
        if (clamped == 1) {
            return STRATA_QUALITY_1_FAST.length;
        }
        if (clamped == 2) {
            return STRATA_QUALITY_2_HIGH.length;
        }
        return STRATA_QUALITY_3_ULTRA.length;
    }

    /**
     * Returns a defensive copy of the normalized vertical strata height fractions ({@code (0, 1)})
     * for {@code quality} ({@code 1 = Fast}, {@code 2 = High}, {@code 3 = Ultra}).
     */
    public static float[] getStrataFractionsForQuality(int quality) {
        float[] src = selectNearStrataArray(quality);
        return Arrays.copyOf(src, src.length);
    }

    /**
     * Returns a defensive copy of the normalized vertical strata height fractions ({@code (0, 1)})
     * used in the Far Biome-Vista LOD ring ({@code 4} strata).
     */
    public static float[] getFarVistaStrataFractions() {
        return Arrays.copyOf(STRATA_FAR_VISTA, STRATA_FAR_VISTA.length);
    }

    /**
     * Evaluates the vertical depth-shading RGB multiplier across {@code yFrac} in {@code [0, 1]}:
     * lower ground-hugging strata ({@code yFrac < 0.35}) take a rich atmospheric ground shadow
     * down to {@code 0.84x}, mid-layers sit around {@code 1.00x}, and upper billowing crests
     * ({@code yFrac > 0.65}) catch sky/moonlight up to {@code 1.10x}.
     */
    public static float computeStratumDepthTintScale(float yFrac) {
        if (!Float.isFinite(yFrac)) {
            return 1.0F;
        }
        float clamped = Mth.clamp(yFrac, 0.0F, 1.0F);
        float lowLift = BiomeTransitionMath.smoothstep(0.05F, 0.42F, clamped);
        float crestLift = BiomeTransitionMath.smoothstep(0.58F, 0.92F, clamped);
        return 0.84F + 0.16F * lowLift + 0.10F * crestLift;
    }

    /**
     * Evaluates the terrace/ledge slope conformity fade ({@code 1 - smoothstep(4.5F, 9.5F, heightSpanBlocks)})
     * normalized per {@code 4m} neighborhood so mountain shelves in Shaded Ridge and Aura-Glazed Peak
     * retain lush crawling mist while sheer vertical walls fade cleanly.
     */
    public static float computeCliffSlopeFade(float heightSpanBlocks) {
        if (!Float.isFinite(heightSpanBlocks)) {
            return 0.0F;
        }
        return 1.0F - BiomeTransitionMath.smoothstep(4.5F, 9.5F, Math.max(0.0F, heightSpanBlocks));
    }

    /**
     * Clamps a corner's {@code baseY} excursion within {@code +-maxExcursion} of {@code cellMedianBaseY}
     * so mist blankets stay flat on terraced mountain ledges without stretching vertical triangles up cliff walls.
     */
    public static float clampCornerLedgeBaseY(float cornerBaseY, float cellMedianBaseY, float maxExcursion) {
        if (!Float.isFinite(cornerBaseY) || !Float.isFinite(cellMedianBaseY)) {
            return 0.0F;
        }
        float safeExcursion = Math.max(0.1F, maxExcursion);
        return Mth.clamp(cornerBaseY, cellMedianBaseY - safeExcursion, cellMedianBaseY + safeExcursion);
    }

    /**
     * Evaluates the smooth C1 vertical bell-curve opacity across stacked mist strata {@code [0, 1]},
     * gently modulated by the local domain-warped {@code driftWave} in {@code [-1, 1]}.
     *
     * <p>Vanishes with zero value and zero derivative at both {@code 0.0F} (ground/water contact)
     * and {@code 1.0F} (upper mist crown), peaking smoothly at {@code 0.50F}.</p>
     */
    public static float computeVerticalStratumAlpha(float normalizedLayerHeight, float driftWave) {
        if (!Float.isFinite(normalizedLayerHeight) || normalizedLayerHeight <= 0.0F || normalizedLayerHeight >= 1.0F) {
            return 0.0F;
        }
        float wave = Float.isFinite(driftWave) ? Mth.clamp(driftWave, -1.0F, 1.0F) : 0.0F;
        float arch = 4.0F * normalizedLayerHeight * (1.0F - normalizedLayerHeight);
        float bell = BiomeTransitionMath.smoothstep(arch);
        float waveModulation = 0.84F + 0.16F * wave;
        return BiomeTransitionMath.clamp01(bell * waveModulation);
    }

    /**
     * Evaluates a continuous, large-coordinate-safe domain-warped sine/cosine drift wave in {@code [-1, 1]}
     * for world position {@code (worldX, worldZ)} and vertical stratum index {@code stratumIndex}.
     */
    public static float sampleDomainWarpedDriftWave(
            double worldX,
            double worldZ,
            double animTimeSeconds,
            float driftSpeed,
            int stratumIndex) {
        double safeSpeed = Float.isFinite(driftSpeed) ? Math.max(0.0D, driftSpeed) : 0.0D;
        double phaseTime = animTimeSeconds * (0.35D + safeSpeed * 1.15D);
        double layerPhase = stratumIndex * 1.93D;

        double warpX = worldX + 3.4D * Math.sin(wrapAngleRadians(worldZ * 0.075D + phaseTime * 0.42D + layerPhase));
        double warpZ = worldZ + 3.4D * Math.cos(wrapAngleRadians(worldX * 0.071D - phaseTime * 0.37D + layerPhase * 0.7D));

        float w1 = Mth.sin(wrapAngleRadians(warpX * 0.115D + warpZ * 0.085D - phaseTime * 0.85D + layerPhase));
        float w2 = Mth.cos(wrapAngleRadians(warpX * 0.062D - warpZ * 0.128D + phaseTime * 0.53D - layerPhase * 0.5D));
        float w3 = Mth.sin(wrapAngleRadians((warpX - warpZ) * 0.185D + phaseTime * 1.12D + stratumIndex * 1.1D));
        return Mth.clamp(w1 * 0.50F + w2 * 0.32F + w3 * 0.18F, -1.0F, 1.0F);
    }

    /**
     * Pure CPU sky/block lightmap luminance evaluator in {@code [0.18F, 1.0F]} so non-emissive biome
     * mist shades naturally across day, night, overhangs, and torches while rendering through a
     * no-depth-write {@link BiomeRenderTypes#translucentAtmosphere} pipeline (never {@code entityTranslucent}).
     */
    public static float computeNonEmissiveLightScale(int skyLight, int blockLight, float nightFactor) {
        float clampedSky = Mth.clamp(skyLight, 0, 15) / 15.0F;
        float clampedBlock = Mth.clamp(blockLight, 0, 15) / 15.0F;
        float nf = Float.isFinite(nightFactor) ? Mth.clamp(nightFactor, 0.0F, 1.0F) : 0.0F;

        float skyLuminance = clampedSky * Mth.lerp(nf, 1.0F, 0.68F);
        float blockLuminance = clampedBlock * 0.98F;
        float combined = Math.max(skyLuminance, blockLuminance) + 0.14F * Math.min(skyLuminance, blockLuminance);
        return Mth.clamp(0.18F + 0.82F * combined, 0.18F, 1.0F);
    }

    /**
     * Scales vertical mist blanket height smoothly by the user's {@code biomeVolumetricMistThicknessPercent}
     * multiplier ({@code 0.0F .. 2.5F}), returning exact {@code 1.0x} height at {@code 1.0F} ({@code 100%})
     * and {@code 0.0F} when disabled ({@code 0%}).
     */
    public static float computeScaledMistThickness(float baseThickness, float mistMultiplier) {
        if (!Float.isFinite(baseThickness) || !Float.isFinite(mistMultiplier) || baseThickness <= 0.0F || mistMultiplier <= 1.0E-4F) {
            return 0.0F;
        }
        float clampedMult = Mth.clamp(mistMultiplier, 0.0F, 2.5F);
        float heightScale = clampedMult <= 1.0F
                ? Mth.lerp(clampedMult, 0.55F, 1.0F)
                : Mth.lerp((clampedMult - 1.0F) / 1.5F, 1.0F, 1.45F);
        return Math.max(0.25F, baseThickness * heightScale);
    }

    // =========================================================================
    // Public World Render Entrypoint (AFTER_TRANSLUCENT)
    // =========================================================================

    /**
     * Renders Multi-LOD 3D volumetric biome fog banks in camera-centered world orientation.
     * Called during {@code AFTER_TRANSLUCENT} where {@code (0, 0, 0)} in {@code poseStack} is {@code camera.getPosition()}.
     */
    public static void renderVolumetricFog(PoseStack poseStack, Matrix4f projOrModelView, Camera camera, float deltaTicks) {
        if (poseStack == null || camera == null) {
            return;
        }
        if (!EntropicaConfig.ENABLE_BIOME_CUSTOM_FOG.get() || !EntropicaConfig.ENABLE_BIOME_VOLUMETRIC_FOG.get()) {
            invalidateCache();
            return;
        }

        float mistMultiplier = EntropicaConfig.safeGetBiomeVolumetricMistThicknessMultiplier();
        if (mistMultiplier <= 1.0E-4F) {
            invalidateCache();
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null || mc.player == null) {
            return;
        }

        float shaderScale = ShaderModCompatBridge.getVolumetricMistShaderScale();
        if (shaderScale <= 1.0E-4F) {
            return;
        }

        int configuredDist = EntropicaConfig.safeGetBiomeVolumetricFogRenderDistanceBlocks();
        int qualityTier = EntropicaConfig.safeGetBiomeVolumetricFogQuality();
        int effectiveChunks = mc.options != null ? mc.options.getEffectiveRenderDistance() : 12;
        float effectiveMaxRadius = computeEffectiveVistaRadius(configuredDist, effectiveChunks);

        ClientLevel level = mc.level;
        Vec3 camPos = camera.getPosition();
        double camX = camPos.x;
        double camY = camPos.y;
        double camZ = camPos.z;

        long gameTime = level.getGameTime();
        if (needsCacheRefresh(level, gameTime, camX, camY, camZ, effectiveMaxRadius)) {
            rebuildDualRingMistField(level, gameTime, camX, camY, camZ, effectiveMaxRadius);
        }

        boolean hasNear = NEAR_RING.hasAnyActiveCells;
        boolean hasFar = FAR_RING.hasAnyActiveCells && effectiveMaxRadius > NEAR_RING_CROSSFADE_START;
        if (!hasNear && !hasFar) {
            return;
        }

        float partialTick = mc.getDeltaTracker() != null
                ? Mth.clamp(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), 0.0F, 1.0F)
                : Mth.clamp(deltaTicks, 0.0F, 1.0F);

        float nightFactor = computeNightFactor(level, partialTick);
        double animTimeSeconds = (gameTime + (double) partialTick) * 0.05D;

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        int overlay = OverlayTexture.NO_OVERLAY;
        RenderType noiseType = BiomeRenderTypes.translucentAtmosphere(MIST_NOISE_TEXTURE);
        RenderType curtainType = BiomeRenderTypes.translucentAtmosphere(MIST_CURTAIN_TEXTURE);

        poseStack.pushPose();
        Matrix4f mat = poseStack.last().pose();

        // 1. Far Biome-Vista LOD Ring (8m cells, 42m .. effectiveMaxRadius) rendered first so distant
        //    fog banks always composite behind foreground Near/Mid mist in at most 2 batched draw calls.
        if (hasFar) {
            evaluateRingFrameCorners(FAR_RING, camX, camY, camZ, effectiveMaxRadius, nightFactor, shaderScale, mistMultiplier);

            VertexConsumer noiseVc = bufferSource.getBuffer(noiseType);
            renderHorizontalStrataPass(
                    FAR_RING, STRATA_FAR_VISTA, FAR_STRATUM_UV_SCALES,
                    FAR_TRANSLUCENT_STRATUM_OPACITY, FAR_EMISSIVE_STRATUM_OPACITY,
                    mat, noiseVc, camX, camY, camZ, animTimeSeconds, nightFactor, mistMultiplier, overlay);
            bufferSource.endBatch(noiseType);

            VertexConsumer curtainVc = bufferSource.getBuffer(curtainType);
            renderVerticalCurtainPass(
                    FAR_RING, qualityTier,
                    FAR_TRANSLUCENT_CURTAIN_OPACITY, FAR_EMISSIVE_CURTAIN_OPACITY,
                    mat, curtainVc, camX, camY, camZ, animTimeSeconds, nightFactor, mistMultiplier, overlay);
            bufferSource.endBatch(curtainType);
        }

        // 2. Near/Mid High-Conformity Volumetric Ring (4m cells, 3m .. 54m) rendered second in at most 2 draw calls.
        if (hasNear) {
            evaluateRingFrameCorners(NEAR_RING, camX, camY, camZ, effectiveMaxRadius, nightFactor, shaderScale, mistMultiplier);

            float[] nearStrata = selectNearStrataArray(qualityTier);
            float tierNorm = (float) STRATA_QUALITY_2_HIGH.length / (float) nearStrata.length;
            float nearTransOp = NEAR_TRANSLUCENT_STRATUM_BASE_OPACITY * tierNorm;
            float nearEmissOp = NEAR_EMISSIVE_STRATUM_BASE_OPACITY * tierNorm;

            VertexConsumer noiseVc = bufferSource.getBuffer(noiseType);
            renderHorizontalStrataPass(
                    NEAR_RING, nearStrata, NEAR_STRATUM_UV_SCALES,
                    nearTransOp, nearEmissOp,
                    mat, noiseVc, camX, camY, camZ, animTimeSeconds, nightFactor, mistMultiplier, overlay);
            bufferSource.endBatch(noiseType);

            VertexConsumer curtainVc = bufferSource.getBuffer(curtainType);
            renderVerticalCurtainPass(
                    NEAR_RING, qualityTier,
                    NEAR_TRANSLUCENT_CURTAIN_OPACITY, NEAR_EMISSIVE_CURTAIN_OPACITY,
                    mat, curtainVc, camX, camY, camZ, animTimeSeconds, nightFactor, mistMultiplier, overlay);
            bufferSource.endBatch(curtainType);
        }

        poseStack.popPose();
    }

    private static float[] selectNearStrataArray(int qualityTier) {
        int clamped = Mth.clamp(qualityTier, 1, 3);
        if (clamped == 1) {
            return STRATA_QUALITY_1_FAST;
        }
        if (clamped == 2) {
            return STRATA_QUALITY_2_HIGH;
        }
        return STRATA_QUALITY_3_ULTRA;
    }

    // =========================================================================
    // Per-Frame Corner Evaluation & Multi-Strata + 3D Curtain Mesh Emission
    // =========================================================================

    private static void evaluateRingFrameCorners(
            MistRingGrid ring,
            double camX,
            double camY,
            double camZ,
            float effectiveMaxRadius,
            float nightFactor,
            float shaderScale,
            float mistMultiplier) {
        int cornerAxis = ring.cornerAxis;
        int cellSize = ring.cellSize;
        int originX = ring.gridOriginX;
        int originZ = ring.gridOriginZ;
        boolean isFar = ring.isFarRing;

        float[] cornerDensity = ring.cornerDensity;
        float[] cornerThickness = ring.cornerThickness;
        float[] cornerSurfaceY = ring.cornerSurfaceY;
        float[] cornerBaseOffset = ring.cornerBaseOffset;
        int[] cornerPackedLight = ring.cornerPackedLight;
        float[] cornerEmissiveFrac = ring.cornerEmissiveFrac;
        float[] cornerDayR = ring.cornerDayR;
        float[] cornerDayG = ring.cornerDayG;
        float[] cornerDayB = ring.cornerDayB;
        float[] cornerNightR = ring.cornerNightR;
        float[] cornerNightG = ring.cornerNightG;
        float[] cornerNightB = ring.cornerNightB;

        float[] frameEnv = ring.frameCornerEnv;
        float[] frameR = ring.frameCornerR;
        float[] frameG = ring.frameCornerG;
        float[] frameB = ring.frameCornerB;

        for (int vz = 0; vz < cornerAxis; vz++) {
            double wz = originZ + vz * cellSize;
            double dz = wz - camZ;
            int rowOffset = vz * cornerAxis;

            for (int vx = 0; vx < cornerAxis; vx++) {
                int cIdx = rowOffset + vx;
                float density = cornerDensity[cIdx];
                if (density <= 1.0E-4F) {
                    frameEnv[cIdx] = 0.0F;
                    continue;
                }

                double wx = originX + vx * cellSize;
                double dx = wx - camX;
                float horizDist = (float) Math.sqrt(dx * dx + dz * dz);
                float distEnv = isFar
                        ? computeFarVistaRingEnvelope(horizDist, effectiveMaxRadius)
                        : computeNearRingEnvelope(horizDist, effectiveMaxRadius);
                if (distEnv <= 1.0E-4F) {
                    frameEnv[cIdx] = 0.0F;
                    continue;
                }

                float scaledThick = computeScaledMistThickness(cornerThickness[cIdx], mistMultiplier);
                float midY = cornerSurfaceY[cIdx] + cornerBaseOffset[cIdx] + scaledThick * 0.5F;
                float vertFade = computeVerticalDistanceFade(midY - (float) camY);
                if (vertFade <= 1.0E-4F) {
                    frameEnv[cIdx] = 0.0F;
                    continue;
                }

                frameEnv[cIdx] = density * distEnv * vertFade * shaderScale * mistMultiplier;

                int packedLight = cornerPackedLight[cIdx];
                int blockLight = (packedLight >>> 4) & 0xF;
                int skyLight = (packedLight >>> 20) & 0xF;
                float emFrac = cornerEmissiveFrac[cIdx];
                float lightScale = Mth.lerp(emFrac, computeNonEmissiveLightScale(skyLight, blockLight, nightFactor), 1.0F);

                frameR[cIdx] = Mth.lerp(nightFactor, cornerDayR[cIdx], cornerNightR[cIdx]) * lightScale;
                frameG[cIdx] = Mth.lerp(nightFactor, cornerDayG[cIdx], cornerNightG[cIdx]) * lightScale;
                frameB[cIdx] = Mth.lerp(nightFactor, cornerDayB[cIdx], cornerNightB[cIdx]) * lightScale;
            }
        }
    }

    private static boolean renderHorizontalStrataPass(
            MistRingGrid ring,
            float[] strataFractions,
            double[] uvScales,
            float translucentOpacity,
            float emissiveOpacity,
            Matrix4f mat,
            VertexConsumer vc,
            double camX,
            double camY,
            double camZ,
            double animTimeSeconds,
            float nightFactor,
            float mistMultiplier,
            int overlay) {
        boolean anyVertexEmitted = false;
        int cellCount = ring.cellCount;
        int gridCells = ring.gridCells;
        int cornerAxis = ring.cornerAxis;
        int cellSize = ring.cellSize;
        int originX = ring.gridOriginX;
        int originZ = ring.gridOriginZ;
        int strataCount = strataFractions.length;
        float maxLedgeExcursion = ring.isFarRing ? FAR_LEDGE_MAX_EXCURSION : NEAR_LEDGE_MAX_EXCURSION;

        int[] backToFront = ring.backToFrontCells;
        boolean[] cellActive = ring.cellActive;
        float[] frameEnv = ring.frameCornerEnv;
        float[] frameR = ring.frameCornerR;
        float[] frameG = ring.frameCornerG;
        float[] frameB = ring.frameCornerB;

        for (int orderIdx = 0; orderIdx < cellCount; orderIdx++) {
            int cellIdx = backToFront[orderIdx];
            if (!cellActive[cellIdx]) {
                continue;
            }

            int cz = cellIdx / gridCells;
            int cx = cellIdx - cz * gridCells;

            int c00 = cz * cornerAxis + cx;
            int c10 = c00 + 1;
            int c01 = c00 + cornerAxis;
            int c11 = c01 + 1;

            float e00 = frameEnv[c00];
            float e10 = frameEnv[c10];
            float e11 = frameEnv[c11];
            float e01 = frameEnv[c01];

            if (e00 <= 1.0E-4F && e10 <= 1.0E-4F && e11 <= 1.0E-4F && e01 <= 1.0E-4F) {
                continue;
            }

            double wx0 = originX + cx * cellSize;
            double wx1 = wx0 + cellSize;
            double wz0 = originZ + cz * cellSize;
            double wz1 = wz0 + cellSize;

            float rx0 = (float) (wx0 - camX);
            float rx1 = (float) (wx1 - camX);
            float rz0 = (float) (wz0 - camZ);
            float rz1 = (float) (wz1 - camZ);

            float rawBaseY00 = resolveCornerBaseY(ring, c00, cellIdx);
            float rawBaseY10 = resolveCornerBaseY(ring, c10, cellIdx);
            float rawBaseY11 = resolveCornerBaseY(ring, c11, cellIdx);
            float rawBaseY01 = resolveCornerBaseY(ring, c01, cellIdx);

            float medianBaseY = ring.cellMedianBaseY[cellIdx];
            float baseY00 = clampCornerLedgeBaseY(rawBaseY00, medianBaseY, maxLedgeExcursion);
            float baseY10 = clampCornerLedgeBaseY(rawBaseY10, medianBaseY, maxLedgeExcursion);
            float baseY11 = clampCornerLedgeBaseY(rawBaseY11, medianBaseY, maxLedgeExcursion);
            float baseY01 = clampCornerLedgeBaseY(rawBaseY01, medianBaseY, maxLedgeExcursion);

            // Softly tuck alpha on any corner clamped either down from a rising cliff wall OR up over a chasm/drop-off
            float exc00 = Math.abs(rawBaseY00 - baseY00);
            if (exc00 > 0.80F) {
                e00 *= 1.0F - BiomeTransitionMath.smoothstep(0.80F, 2.80F, exc00);
            }
            float exc10 = Math.abs(rawBaseY10 - baseY10);
            if (exc10 > 0.80F) {
                e10 *= 1.0F - BiomeTransitionMath.smoothstep(0.80F, 2.80F, exc10);
            }
            float exc11 = Math.abs(rawBaseY11 - baseY11);
            if (exc11 > 0.80F) {
                e11 *= 1.0F - BiomeTransitionMath.smoothstep(0.80F, 2.80F, exc11);
            }
            float exc01 = Math.abs(rawBaseY01 - baseY01);
            if (exc01 > 0.80F) {
                e01 *= 1.0F - BiomeTransitionMath.smoothstep(0.80F, 2.80F, exc01);
            }

            float minFloorY00 = (rawBaseY00 - baseY00 > 0.15F) ? (baseY00 - 0.10F) : (resolveCornerSurfaceY(ring, c00, cellIdx) + 0.035F);
            float minFloorY10 = (rawBaseY10 - baseY10 > 0.15F) ? (baseY10 - 0.10F) : (resolveCornerSurfaceY(ring, c10, cellIdx) + 0.035F);
            float minFloorY11 = (rawBaseY11 - baseY11 > 0.15F) ? (baseY11 - 0.10F) : (resolveCornerSurfaceY(ring, c11, cellIdx) + 0.035F);
            float minFloorY01 = (rawBaseY01 - baseY01 > 0.15F) ? (baseY01 - 0.10F) : (resolveCornerSurfaceY(ring, c01, cellIdx) + 0.035F);

            float thick00 = computeScaledMistThickness(resolveCornerThickness(ring, c00, cellIdx), mistMultiplier);
            float thick10 = computeScaledMistThickness(resolveCornerThickness(ring, c10, cellIdx), mistMultiplier);
            float thick11 = computeScaledMistThickness(resolveCornerThickness(ring, c11, cellIdx), mistMultiplier);
            float thick01 = computeScaledMistThickness(resolveCornerThickness(ring, c01, cellIdx), mistMultiplier);

            float drift00 = resolveCornerDrift(ring, c00, cellIdx);
            float drift10 = resolveCornerDrift(ring, c10, cellIdx);
            float drift11 = resolveCornerDrift(ring, c11, cellIdx);
            float drift01 = resolveCornerDrift(ring, c01, cellIdx);
            float cellAvgDrift = 0.25F * (drift00 + drift10 + drift11 + drift01);

            float sheetOp00 = Mth.lerp(resolveCornerEmissive(ring, c00, cellIdx), translucentOpacity, emissiveOpacity);
            float sheetOp10 = Mth.lerp(resolveCornerEmissive(ring, c10, cellIdx), translucentOpacity, emissiveOpacity);
            float sheetOp11 = Mth.lerp(resolveCornerEmissive(ring, c11, cellIdx), translucentOpacity, emissiveOpacity);
            float sheetOp01 = Mth.lerp(resolveCornerEmissive(ring, c01, cellIdx), translucentOpacity, emissiveOpacity);

            float fallbackLightScale = resolveCellFallbackLightScale(ring, cellIdx, nightFactor);

            float r00 = resolveCornerR(ring, c00, cellIdx, nightFactor, fallbackLightScale, frameR[c00]);
            float g00 = resolveCornerG(ring, c00, cellIdx, nightFactor, fallbackLightScale, frameG[c00]);
            float b00 = resolveCornerB(ring, c00, cellIdx, nightFactor, fallbackLightScale, frameB[c00]);

            float r10 = resolveCornerR(ring, c10, cellIdx, nightFactor, fallbackLightScale, frameR[c10]);
            float g10 = resolveCornerG(ring, c10, cellIdx, nightFactor, fallbackLightScale, frameG[c10]);
            float b10 = resolveCornerB(ring, c10, cellIdx, nightFactor, fallbackLightScale, frameB[c10]);

            float r11 = resolveCornerR(ring, c11, cellIdx, nightFactor, fallbackLightScale, frameR[c11]);
            float g11 = resolveCornerG(ring, c11, cellIdx, nightFactor, fallbackLightScale, frameG[c11]);
            float b11 = resolveCornerB(ring, c11, cellIdx, nightFactor, fallbackLightScale, frameB[c11]);

            float r01 = resolveCornerR(ring, c01, cellIdx, nightFactor, fallbackLightScale, frameR[c01]);
            float g01 = resolveCornerG(ring, c01, cellIdx, nightFactor, fallbackLightScale, frameG[c01]);
            float b01 = resolveCornerB(ring, c01, cellIdx, nightFactor, fallbackLightScale, frameB[c01]);

            // Order vertical strata Back-to-Front relative to camera eye height
            float cellMidY = 0.25F * (baseY00 + baseY10 + baseY11 + baseY01)
                    + 0.125F * (thick00 + thick10 + thick11 + thick01);
            boolean cameraAboveMid = camY >= cellMidY;

            for (int step = 0; step < strataCount; step++) {
                int sIdx = cameraAboveMid ? step : (strataCount - 1 - step);
                float yFrac = strataFractions[sIdx];

                float w00 = sampleDomainWarpedDriftWave(wx0, wz0, animTimeSeconds, drift00, sIdx);
                float w10 = sampleDomainWarpedDriftWave(wx1, wz0, animTimeSeconds, drift10, sIdx);
                float w11 = sampleDomainWarpedDriftWave(wx1, wz1, animTimeSeconds, drift11, sIdx);
                float w01 = sampleDomainWarpedDriftWave(wx0, wz1, animTimeSeconds, drift01, sIdx);

                float ampFrac = Math.min(yFrac * 0.72F, 0.16F);
                float wy00 = Math.max(minFloorY00, baseY00 + thick00 * yFrac + w00 * Math.min(0.48F, thick00 * ampFrac));
                float wy10 = Math.max(minFloorY10, baseY10 + thick10 * yFrac + w10 * Math.min(0.48F, thick10 * ampFrac));
                float wy11 = Math.max(minFloorY11, baseY11 + thick11 * yFrac + w11 * Math.min(0.48F, thick11 * ampFrac));
                float wy01 = Math.max(minFloorY01, baseY01 + thick01 * yFrac + w01 * Math.min(0.48F, thick01 * ampFrac));

                float ry00 = (float) (wy00 - camY);
                float ry10 = (float) (wy10 - camY);
                float ry11 = (float) (wy11 - camY);
                float ry01 = (float) (wy01 - camY);

                // Shared-corner central-difference terrain normal grazing filter preserves 100% C0 shared-vertex
                // alpha continuity across adjacent cells while fading tilted uphill slope sheets at grazing angles!
                float gFade00 = evaluateCornerNormalGrazingFade(rx0, ry00, rz0, ring.cornerSlopeX[c00], ring.cornerSlopeZ[c00]);
                float gFade10 = evaluateCornerNormalGrazingFade(rx1, ry10, rz0, ring.cornerSlopeX[c10], ring.cornerSlopeZ[c10]);
                float gFade11 = evaluateCornerNormalGrazingFade(rx1, ry11, rz1, ring.cornerSlopeX[c11], ring.cornerSlopeZ[c11]);
                float gFade01 = evaluateCornerNormalGrazingFade(rx0, ry01, rz1, ring.cornerSlopeX[c01], ring.cornerSlopeZ[c01]);

                // Lower strata (yFrac < 0.35) carry slightly fuller ground-hugging body
                float lowBodyBoost = 1.0F + 0.18F * (1.0F - BiomeTransitionMath.smoothstep(0.08F, 0.38F, yFrac));

                float a00 = Math.min(0.86F, e00 * computeVerticalStratumAlpha(yFrac, w00) * sheetOp00 * lowBodyBoost * gFade00);
                float a10 = Math.min(0.86F, e10 * computeVerticalStratumAlpha(yFrac, w10) * sheetOp10 * lowBodyBoost * gFade10);
                float a11 = Math.min(0.86F, e11 * computeVerticalStratumAlpha(yFrac, w11) * sheetOp11 * lowBodyBoost * gFade11);
                float a01 = Math.min(0.86F, e01 * computeVerticalStratumAlpha(yFrac, w01) * sheetOp01 * lowBodyBoost * gFade01);

                if (a00 <= 1.0E-4F && a10 <= 1.0E-4F && a11 <= 1.0E-4F && a01 <= 1.0E-4F) {
                    continue;
                }

                // Rotated & counter-scrolling world-space UVs (wrapped per cell so precision stays crisp at +-30M blocks)
                int rotSlot = sIdx % STRATUM_ROT_ANGLES.length;
                double uvScale = uvScales[sIdx % uvScales.length];
                double cosA = STRATUM_ROT_COS[rotSlot];
                double sinA = STRATUM_ROT_SIN[rotSlot];
                double scrollSpeed = 0.011D + (double) cellAvgDrift * 0.024D;
                double driftU = animTimeSeconds * scrollSpeed * STRATUM_DRIFT_U[rotSlot]
                        + 0.14D * Math.sin(wrapAngleRadians(animTimeSeconds * 0.21D + sIdx * 1.37D));
                double driftV = animTimeSeconds * scrollSpeed * STRATUM_DRIFT_V[rotSlot]
                        + 0.14D * Math.cos(wrapAngleRadians(animTimeSeconds * 0.19D + sIdx * 2.11D));

                double rawU00 = (wx0 * cosA - wz0 * sinA) * uvScale + driftU;
                double rawV00 = (wx0 * sinA + wz0 * cosA) * uvScale + driftV;
                double baseIntU = Math.floor(rawU00);
                double baseIntV = Math.floor(rawV00);

                float u00 = (float) (rawU00 - baseIntU);
                float v00 = (float) (rawV00 - baseIntV);
                float u10 = (float) (((wx1 * cosA - wz0 * sinA) * uvScale + driftU) - baseIntU);
                float v10 = (float) (((wx1 * sinA + wz0 * cosA) * uvScale + driftV) - baseIntV);
                float u11 = (float) (((wx1 * cosA - wz1 * sinA) * uvScale + driftU) - baseIntU);
                float v11 = (float) (((wx1 * sinA + wz1 * cosA) * uvScale + driftV) - baseIntV);
                float u01 = (float) (((wx0 * cosA - wz1 * sinA) * uvScale + driftU) - baseIntU);
                float v01 = (float) (((wx0 * sinA + wz1 * cosA) * uvScale + driftV) - baseIntV);

                // Volumetric vertical depth shading (0.84x ground shadow -> 1.10x sky/moonlit crests) + subtle wave crest highlight
                float depthTint = computeStratumDepthTintScale(yFrac);
                float cBoost00 = depthTint * (1.0F + 0.05F * w00);
                float cBoost10 = depthTint * (1.0F + 0.05F * w10);
                float cBoost11 = depthTint * (1.0F + 0.05F * w11);
                float cBoost01 = depthTint * (1.0F + 0.05F * w01);

                boolean quadBelowCam = (ry00 + ry10 + ry11 + ry01) <= 0.0F;
                emitCameraFacingHorizontalSheet(
                        mat, vc, overlay, quadBelowCam,
                        rx0, ry00, rz0, r00 * cBoost00, g00 * cBoost00, b00 * cBoost00, a00, u00, v00,
                        rx0, ry01, rz1, r01 * cBoost01, g01 * cBoost01, b01 * cBoost01, a01, u01, v01,
                        rx1, ry11, rz1, r11 * cBoost11, g11 * cBoost11, b11 * cBoost11, a11, u11, v11,
                        rx1, ry10, rz0, r10 * cBoost10, g10 * cBoost10, b10 * cBoost10, a10, u10, v10
                );
                anyVertexEmitted = true;
            }
        }

        return anyVertexEmitted;
    }

    private static boolean renderVerticalCurtainPass(
            MistRingGrid ring,
            int qualityTier,
            float translucentCurtainOpacity,
            float emissiveCurtainOpacity,
            Matrix4f mat,
            VertexConsumer vc,
            double camX,
            double camY,
            double camZ,
            double animTimeSeconds,
            float nightFactor,
            float mistMultiplier,
            int overlay) {
        boolean anyVertexEmitted = false;
        int cellCount = ring.cellCount;
        int gridCells = ring.gridCells;
        int cornerAxis = ring.cornerAxis;
        int cellSize = ring.cellSize;
        int originX = ring.gridOriginX;
        int originZ = ring.gridOriginZ;
        int originCellX = Math.floorDiv(originX, cellSize);
        int originCellZ = Math.floorDiv(originZ, cellSize);
        float maxLedgeExcursion = ring.isFarRing ? FAR_LEDGE_MAX_EXCURSION : NEAR_LEDGE_MAX_EXCURSION;
        double uScale = ring.isFarRing ? 0.048D : 0.072D;
        float halfSpan = cellSize * 0.68F;
        float du = (float) (halfSpan * uScale);
        float alphaFloor = (qualityTier <= 1) ? 0.0035F : 0.0012F;

        int[] backToFront = ring.backToFrontCells;
        boolean[] cellActive = ring.cellActive;
        float[] frameEnv = ring.frameCornerEnv;
        float[] frameR = ring.frameCornerR;
        float[] frameG = ring.frameCornerG;
        float[] frameB = ring.frameCornerB;

        for (int orderIdx = 0; orderIdx < cellCount; orderIdx++) {
            int cellIdx = backToFront[orderIdx];
            if (!cellActive[cellIdx]) {
                continue;
            }

            int cz = cellIdx / gridCells;
            int cx = cellIdx - cz * gridCells;

            int c00 = cz * cornerAxis + cx;
            int c10 = c00 + 1;
            int c01 = c00 + cornerAxis;
            int c11 = c01 + 1;

            float e00 = frameEnv[c00];
            float e10 = frameEnv[c10];
            float e11 = frameEnv[c11];
            float e01 = frameEnv[c01];

            if (e00 <= 1.0E-4F && e10 <= 1.0E-4F && e11 <= 1.0E-4F && e01 <= 1.0E-4F) {
                continue;
            }

            // World-locked cell hash prevents any curtain rotation or jitter jump when grid re-centers
            int worldCellX = originCellX + cx;
            int worldCellZ = originCellZ + cz;
            int cellHash = mixCellHash(worldCellX, worldCellZ);

            float subU = 0.32F + (((cellHash) & 0xFF) / 255.0F) * 0.36F;
            float subV = 0.32F + (((cellHash >>> 8) & 0xFF) / 255.0F) * 0.36F;

            float cellEnv = bilerp(e00, e10, e01, e11, subU, subV);
            if (cellEnv <= alphaFloor) {
                continue;
            }

            double centerWX = originX + (cx + subU) * cellSize;
            double centerWZ = originZ + (cz + subV) * cellSize;
            float rx = (float) (centerWX - camX);
            float rz = (float) (centerWZ - camZ);
            float horizDist = (float) Math.sqrt(rx * rx + rz * rz);
            if (horizDist <= NEAR_CLIP_SAFE_RADIUS) {
                continue;
            }

            float medianBaseY = ring.cellMedianBaseY[cellIdx];
            float baseY00 = clampCornerLedgeBaseY(resolveCornerBaseY(ring, c00, cellIdx), medianBaseY, maxLedgeExcursion);
            float baseY10 = clampCornerLedgeBaseY(resolveCornerBaseY(ring, c10, cellIdx), medianBaseY, maxLedgeExcursion);
            float baseY11 = clampCornerLedgeBaseY(resolveCornerBaseY(ring, c11, cellIdx), medianBaseY, maxLedgeExcursion);
            float baseY01 = clampCornerLedgeBaseY(resolveCornerBaseY(ring, c01, cellIdx), medianBaseY, maxLedgeExcursion);
            float cellBaseY = bilerp(baseY00, baseY10, baseY01, baseY11, subU, subV);

            float thick00 = computeScaledMistThickness(resolveCornerThickness(ring, c00, cellIdx), mistMultiplier);
            float thick10 = computeScaledMistThickness(resolveCornerThickness(ring, c10, cellIdx), mistMultiplier);
            float thick11 = computeScaledMistThickness(resolveCornerThickness(ring, c11, cellIdx), mistMultiplier);
            float thick01 = computeScaledMistThickness(resolveCornerThickness(ring, c01, cellIdx), mistMultiplier);
            float cellThick = bilerp(thick00, thick10, thick01, thick11, subU, subV);

            float centerMidY = cellBaseY + cellThick * 0.54F;
            float ryMid = (float) (centerMidY - camY);
            float dist3D = (float) Math.sqrt(rx * rx + ryMid * ryMid + rz * rz);
            float absSinElev = Math.abs(ryMid) / Math.max(0.5F, dist3D);

            // Fade vertical curtains smoothly when looking steeply down from directly overhead (nadir -> strata take over)
            float nadirFade = 1.0F - BiomeTransitionMath.smoothstep(0.52F, 0.86F, absSinElev);
            if (nadirFade <= 1.0E-4F) {
                continue;
            }

            // Boost 3D curtains when standing inside mist or viewing horizontally across valleys/oceans (absSinElev < 0.45)
            float horizonBoost = 1.0F + 0.38F * (1.0F - BiomeTransitionMath.smoothstep(0.08F, 0.45F, absSinElev));

            float cellDrift = bilerp(
                    resolveCornerDrift(ring, c00, cellIdx),
                    resolveCornerDrift(ring, c10, cellIdx),
                    resolveCornerDrift(ring, c01, cellIdx),
                    resolveCornerDrift(ring, c11, cellIdx),
                    subU, subV);
            float cellEmissive = bilerp(
                    resolveCornerEmissive(ring, c00, cellIdx),
                    resolveCornerEmissive(ring, c10, cellIdx),
                    resolveCornerEmissive(ring, c01, cellIdx),
                    resolveCornerEmissive(ring, c11, cellIdx),
                    subU, subV);
            float baseCurtainOp = Mth.lerp(cellEmissive, translucentCurtainOpacity, emissiveCurtainOpacity);

            float fallbackLightScale = resolveCellFallbackLightScale(ring, cellIdx, nightFactor);
            float rMid = bilerp(
                    resolveCornerR(ring, c00, cellIdx, nightFactor, fallbackLightScale, frameR[c00]),
                    resolveCornerR(ring, c10, cellIdx, nightFactor, fallbackLightScale, frameR[c10]),
                    resolveCornerR(ring, c01, cellIdx, nightFactor, fallbackLightScale, frameR[c01]),
                    resolveCornerR(ring, c11, cellIdx, nightFactor, fallbackLightScale, frameR[c11]),
                    subU, subV);
            float gMid = bilerp(
                    resolveCornerG(ring, c00, cellIdx, nightFactor, fallbackLightScale, frameG[c00]),
                    resolveCornerG(ring, c10, cellIdx, nightFactor, fallbackLightScale, frameG[c10]),
                    resolveCornerG(ring, c01, cellIdx, nightFactor, fallbackLightScale, frameG[c01]),
                    resolveCornerG(ring, c11, cellIdx, nightFactor, fallbackLightScale, frameG[c11]),
                    subU, subV);
            float bMid = bilerp(
                    resolveCornerB(ring, c00, cellIdx, nightFactor, fallbackLightScale, frameB[c00]),
                    resolveCornerB(ring, c10, cellIdx, nightFactor, fallbackLightScale, frameB[c10]),
                    resolveCornerB(ring, c01, cellIdx, nightFactor, fallbackLightScale, frameB[c01]),
                    resolveCornerB(ring, c11, cellIdx, nightFactor, fallbackLightScale, frameB[c11]),
                    subU, subV);

            // Match vertical depth shading: 1.08x sunlit/moonlit upper crest -> 0.86x shadowed ground foot
            float rTop = rMid * 1.08F, gTop = gMid * 1.08F, bTop = bMid * 1.08F;
            float rBot = rMid * 0.86F, gBot = gMid * 0.86F, bBot = bMid * 0.86F;

            float baseTheta = (((cellHash >>> 16) & 0xFFFF) / 65535.0F) * (float) Math.PI;
            float baseTx = Mth.cos(baseTheta);
            float baseTz = Mth.sin(baseTheta);

            // Emit 2 crossed orthogonal billowing curtains per cell (seamless 360-degree yaw handoff)
            for (int cOrient = 0; cOrient < 2; cOrient++) {
                float tx = (cOrient == 0) ? baseTx : -baseTz;
                float tz = (cOrient == 0) ? baseTz : baseTx;
                float nx = -tz;
                float nz = tx;

                float absDotNormal = Math.min(1.0F, Math.abs(rx * nx + rz * nz) / horizDist);
                float angleFade = computeVerticalCurtainAngleFade(absDotNormal);
                if (angleFade <= 1.0E-4F) {
                    continue;
                }

                float wave = sampleDomainWarpedDriftWave(centerWX, centerWZ, animTimeSeconds, cellDrift, 4 + cOrient * 2);
                float waveMod = 0.88F + 0.12F * wave;
                float peakAlpha = Math.min(0.84F, cellEnv * baseCurtainOp * nadirFade * horizonBoost * angleFade * waveMod * 0.82F);
                if (peakAlpha <= alphaFloor) {
                    continue;
                }

                float yBotRel = (float) ((cellBaseY - 0.05F) - camY);
                float yTopRel = (float) ((cellBaseY + cellThick * 1.08F + wave * Math.min(0.42F, cellThick * 0.12F)) - camY);
                if (yTopRel <= yBotRel + 0.15F) {
                    continue;
                }

                double dirSign = (cOrient == 0) ? 1.0D : -1.0D;
                double rawUCenter = (centerWX * tx + centerWZ * tz) * uScale
                        + ((cellHash >>> (cOrient * 7)) & 0x3F) * 0.03125D
                        + animTimeSeconds * (0.016D + (double) cellDrift * 0.034D) * dirSign;
                float uMid = (float) (rawUCenter - Math.floor(rawUCenter));
                float uLeft = uMid - du;
                float uRight = uMid + du;

                float xLeft = rx - tx * halfSpan;
                float zLeft = rz - tz * halfSpan;
                float xRight = rx + tx * halfSpan;
                float zRight = rz + tz * halfSpan;

                // Emit farther half-wing first, nearer half-wing second; outer left & right alphas are strictly 0.0F
                // while v=0 (top) and v=1 (bottom) are C2-feathered to alpha=0 in volumetric_mist_curtain.png!
                float distSqLeft = xLeft * xLeft + zLeft * zLeft;
                float distSqRight = xRight * xRight + zRight * zRight;
                if (distSqLeft >= distSqRight) {
                    emitCameraFacingVerticalQuad(
                            mat, vc, overlay,
                            xLeft, zLeft, 0.0F, uLeft,
                            rx, rz, peakAlpha, uMid,
                            yBotRel, yTopRel, rTop, gTop, bTop, rBot, gBot, bBot);
                    emitCameraFacingVerticalQuad(
                            mat, vc, overlay,
                            rx, rz, peakAlpha, uMid,
                            xRight, zRight, 0.0F, uRight,
                            yBotRel, yTopRel, rTop, gTop, bTop, rBot, gBot, bBot);
                } else {
                    emitCameraFacingVerticalQuad(
                            mat, vc, overlay,
                            rx, rz, peakAlpha, uMid,
                            xRight, zRight, 0.0F, uRight,
                            yBotRel, yTopRel, rTop, gTop, bTop, rBot, gBot, bBot);
                    emitCameraFacingVerticalQuad(
                            mat, vc, overlay,
                            xLeft, zLeft, 0.0F, uLeft,
                            rx, rz, peakAlpha, uMid,
                            yBotRel, yTopRel, rTop, gTop, bTop, rBot, gBot, bBot);
                }
                anyVertexEmitted = true;
            }
        }

        return anyVertexEmitted;
    }

    private static float evaluateCornerNormalGrazingFade(float rx, float ry, float rz, float slopeX, float slopeZ) {
        float dist3D = Math.max(0.5F, Mth.sqrt(rx * rx + ry * ry + rz * rz));
        float absSinHoriz = Math.abs(ry) / dist3D;
        float normLen = Mth.sqrt(slopeX * slopeX + 1.0F + slopeZ * slopeZ);
        float absSinSloped = Math.abs(-rx * slopeX + ry - rz * slopeZ) / (dist3D * normLen);
        return computeHorizontalGrazingFade(Math.min(absSinHoriz, absSinSloped));
    }

    private static float bilerp(float v00, float v10, float v01, float v11, float u, float v) {
        float nx0 = Mth.lerp(u, v00, v10);
        float nx1 = Mth.lerp(u, v01, v11);
        return Mth.lerp(v, nx0, nx1);
    }

    private static int mixCellHash(int x, int z) {
        int h = x * 0x27D4EB2D ^ z * 0x165667B1;
        h ^= (h >>> 15);
        h *= 0x85EBCA6B;
        h ^= (h >>> 13);
        return h;
    }

    private static float resolveCornerEmissive(MistRingGrid ring, int cIdx, int cellIdx) {
        return ring.cornerDensity[cIdx] > 1.0E-4F ? ring.cornerEmissiveFrac[cIdx] : ring.cellFallbackEmissive[cellIdx];
    }

    private static float resolveCellFallbackLightScale(MistRingGrid ring, int cellIdx, float nightFactor) {
        int packed = ring.cellFallbackLight[cellIdx];
        int blockLight = (packed >>> 4) & 0xF;
        int skyLight = (packed >>> 20) & 0xF;
        return Mth.lerp(
                ring.cellFallbackEmissive[cellIdx],
                computeNonEmissiveLightScale(skyLight, blockLight, nightFactor),
                1.0F
        );
    }

    private static float resolveCornerSurfaceY(MistRingGrid ring, int cIdx, int cellIdx) {
        return ring.cornerDensity[cIdx] > 1.0E-4F ? ring.cornerSurfaceY[cIdx] : ring.cellFallbackSurfaceY[cellIdx];
    }

    private static float resolveCornerBaseY(MistRingGrid ring, int cIdx, int cellIdx) {
        return ring.cornerDensity[cIdx] > 1.0E-4F
                ? (ring.cornerSurfaceY[cIdx] + ring.cornerBaseOffset[cIdx])
                : ring.cellFallbackBaseY[cellIdx];
    }

    private static float resolveCornerThickness(MistRingGrid ring, int cIdx, int cellIdx) {
        return ring.cornerDensity[cIdx] > 1.0E-4F ? ring.cornerThickness[cIdx] : ring.cellFallbackThickness[cellIdx];
    }

    private static float resolveCornerDrift(MistRingGrid ring, int cIdx, int cellIdx) {
        return ring.cornerDensity[cIdx] > 1.0E-4F ? ring.cornerDriftSpeed[cIdx] : ring.cellFallbackDrift[cellIdx];
    }

    private static float resolveCornerR(MistRingGrid ring, int cIdx, int cellIdx, float nightFactor, float fallbackLightScale, float activeFrameR) {
        if (ring.cornerDensity[cIdx] > 1.0E-4F) {
            return activeFrameR;
        }
        return Mth.lerp(nightFactor, ring.cellFallbackDayR[cellIdx], ring.cellFallbackNightR[cellIdx]) * fallbackLightScale;
    }

    private static float resolveCornerG(MistRingGrid ring, int cIdx, int cellIdx, float nightFactor, float fallbackLightScale, float activeFrameG) {
        if (ring.cornerDensity[cIdx] > 1.0E-4F) {
            return activeFrameG;
        }
        return Mth.lerp(nightFactor, ring.cellFallbackDayG[cellIdx], ring.cellFallbackNightG[cellIdx]) * fallbackLightScale;
    }

    private static float resolveCornerB(MistRingGrid ring, int cIdx, int cellIdx, float nightFactor, float fallbackLightScale, float activeFrameB) {
        if (ring.cornerDensity[cIdx] > 1.0E-4F) {
            return activeFrameB;
        }
        return Mth.lerp(nightFactor, ring.cellFallbackDayB[cellIdx], ring.cellFallbackNightB[cellIdx]) * fallbackLightScale;
    }

    private static void emitCameraFacingHorizontalSheet(
            Matrix4f mat,
            VertexConsumer vc,
            int overlay,
            boolean cameraAbove,
            float x0, float y0, float z0, float r0, float g0, float b0, float a0, float u0, float v0,
            float x1, float y1, float z1, float r1, float g1, float b1, float a1, float u1, float v1,
            float x2, float y2, float z2, float r2, float g2, float b2, float a2, float u2, float v2,
            float x3, float y3, float z3, float r3, float g3, float b3, float a3, float u3, float v3) {
        if (cameraAbove) {
            vertex(mat, vc, overlay, x0, y0, z0, r0, g0, b0, a0, u0, v0, FULL_LIGHT);
            vertex(mat, vc, overlay, x1, y1, z1, r1, g1, b1, a1, u1, v1, FULL_LIGHT);
            vertex(mat, vc, overlay, x2, y2, z2, r2, g2, b2, a2, u2, v2, FULL_LIGHT);
            vertex(mat, vc, overlay, x3, y3, z3, r3, g3, b3, a3, u3, v3, FULL_LIGHT);
        } else {
            vertex(mat, vc, overlay, x0, y0, z0, r0, g0, b0, a0, u0, v0, FULL_LIGHT);
            vertex(mat, vc, overlay, x3, y3, z3, r3, g3, b3, a3, u3, v3, FULL_LIGHT);
            vertex(mat, vc, overlay, x2, y2, z2, r2, g2, b2, a2, u2, v2, FULL_LIGHT);
            vertex(mat, vc, overlay, x1, y1, z1, r1, g1, b1, a1, u1, v1, FULL_LIGHT);
        }
    }

    private static void emitCameraFacingVerticalQuad(
            Matrix4f mat,
            VertexConsumer vc,
            int overlay,
            float xa, float za, float aa, float ua,
            float xb, float zb, float ab, float ub,
            float yBot, float yTop,
            float rTop, float gTop, float bTop,
            float rBot, float gBot, float bBot) {
        float midX = 0.5F * (xa + xb);
        float midZ = 0.5F * (za + zb);
        float dx = xb - xa;
        float dz = zb - za;
        boolean ccwAtoB = (dz * midX - dx * midZ) >= 0.0F;
        if (ccwAtoB) {
            vertex(mat, vc, overlay, xa, yTop, za, rTop, gTop, bTop, aa, ua, 0.0F, FULL_LIGHT);
            vertex(mat, vc, overlay, xa, yBot, za, rBot, gBot, bBot, aa, ua, 1.0F, FULL_LIGHT);
            vertex(mat, vc, overlay, xb, yBot, zb, rBot, gBot, bBot, ab, ub, 1.0F, FULL_LIGHT);
            vertex(mat, vc, overlay, xb, yTop, zb, rTop, gTop, bTop, ab, ub, 0.0F, FULL_LIGHT);
        } else {
            vertex(mat, vc, overlay, xb, yTop, zb, rTop, gTop, bTop, ab, ub, 0.0F, FULL_LIGHT);
            vertex(mat, vc, overlay, xb, yBot, zb, rBot, gBot, bBot, ab, ub, 1.0F, FULL_LIGHT);
            vertex(mat, vc, overlay, xa, yBot, za, rBot, gBot, bBot, aa, ua, 1.0F, FULL_LIGHT);
            vertex(mat, vc, overlay, xa, yTop, za, rTop, gTop, bTop, aa, ua, 0.0F, FULL_LIGHT);
        }
    }

    private static void vertex(
            Matrix4f mat,
            VertexConsumer vc,
            int overlay,
            float x, float y, float z,
            float r, float g, float b, float a,
            float u, float v,
            int packedLight) {
        // Skyward normal (0, 1, 0) ensures uniform sky/sun illumination across all horizontal strata
        // and crossed vertical curtains under both vanilla and Iris/Oculus PBR shaderpacks.
        vc.addVertex(mat, x, y, z)
                .setColor(
                        Mth.clamp(r, 0.0F, 1.0F),
                        Mth.clamp(g, 0.0F, 1.0F),
                        Mth.clamp(b, 0.0F, 1.0F),
                        Mth.clamp(a, 0.0F, 1.0F))
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(packedLight)
                .setNormal(0.0F, 1.0F, 0.0F);
    }

    // =========================================================================
    // Dual-Ring Spatial Grid Rebuild & Chunk-Level Fast-Skip Cache
    // =========================================================================

    private static boolean needsCacheRefresh(
            ClientLevel level,
            long gameTime,
            double camX,
            double camY,
            double camZ,
            float effectiveMaxRadius) {
        ClientLevel prevLevel = cachedLevelRef != null ? cachedLevelRef.get() : null;
        if (prevLevel != level || !Double.isFinite(lastCacheCamX)) {
            return true;
        }
        if (Math.abs(effectiveMaxRadius - lastCachedEffectiveMaxRadius) > 0.5F) {
            return true;
        }
        if (Math.abs(gameTime - lastCacheGameTime) >= CACHE_REFRESH_TICKS) {
            return true;
        }
        double dx = camX - lastCacheCamX;
        double dy = camY - lastCacheCamY;
        double dz = camZ - lastCacheCamZ;
        return (dx * dx + dy * dy + dz * dz) >= CACHE_MOVE_THRESHOLD_SQ;
    }

    private static void invalidateCache() {
        NEAR_RING.hasAnyActiveCells = false;
        FAR_RING.hasAnyActiveCells = false;
        lastCacheGameTime = Long.MIN_VALUE;
        lastCacheCamX = Double.NaN;
        lastCachedEffectiveMaxRadius = -1.0F;
    }

    private static void rebuildDualRingMistField(
            ClientLevel level,
            long gameTime,
            double camX,
            double camY,
            double camZ,
            float effectiveMaxRadius) {
        cachedLevelRef = new WeakReference<>(level);
        lastCacheGameTime = gameTime;
        lastCacheCamX = camX;
        lastCacheCamY = camY;
        lastCacheCamZ = camZ;
        lastCachedEffectiveMaxRadius = effectiveMaxRadius;

        // Reset shared 32x32 chunk biome-presence & 1-chunk halo table
        chunkCacheOriginX = (Mth.floor(camX) >> 4) - (CHUNK_CACHE_AXIS / 2);
        chunkCacheOriginZ = (Mth.floor(camZ) >> 4) - (CHUNK_CACHE_AXIS / 2);
        Arrays.fill(CHUNK_MIST_STATE, (byte) 0);
        Arrays.fill(CHUNK_HALO_STATE, (byte) 0);

        float nearMaxSampleR = Math.min(NEAR_RING_CROSSFADE_END, effectiveMaxRadius) + 10.0F;
        rebuildRingGrid(level, NEAR_RING, camX, camZ, 0.0F, nearMaxSampleR * nearMaxSampleR);

        if (effectiveMaxRadius > NEAR_RING_CROSSFADE_START) {
            float farMinSampleR = Math.max(0.0F, NEAR_RING_CROSSFADE_START - 18.0F);
            float farMaxSampleR = effectiveMaxRadius + 18.0F;
            rebuildRingGrid(level, FAR_RING, camX, camZ, farMinSampleR * farMinSampleR, farMaxSampleR * farMaxSampleR);
        } else {
            FAR_RING.hasAnyActiveCells = false;
        }
    }

    private static void rebuildRingGrid(
            ClientLevel level,
            MistRingGrid ring,
            double camX,
            double camZ,
            float minSampleDistSq,
            float maxSampleDistSq) {
        int cellSize = ring.cellSize;
        int centerCellX = Mth.floor(camX / (double) cellSize);
        int centerCellZ = Mth.floor(camZ / (double) cellSize);
        int originX = (centerCellX - ring.halfCells) * cellSize;
        int originZ = (centerCellZ - ring.halfCells) * cellSize;
        ring.gridOriginX = originX;
        ring.gridOriginZ = originZ;

        // 1. Sample raw columns (accelerated by radial cull + 1-chunk mist-presence halo skip)
        int rawAxis = ring.rawAxis;
        boolean anyRawMist = false;
        for (int sz = 0; sz < rawAxis; sz++) {
            int bz = originZ + (sz - 1) * cellSize;
            double dz = bz - camZ;
            double dzSq = dz * dz;
            int rowOffset = sz * rawAxis;

            for (int sx = 0; sx < rawAxis; sx++) {
                int bx = originX + (sx - 1) * cellSize;
                double dx = bx - camX;
                double distSq = dx * dx + dzSq;
                int rawIdx = rowOffset + sx;

                if (distSq > maxSampleDistSq || (ring.isFarRing && distSq < minSampleDistSq)) {
                    ring.rawValid[rawIdx] = false;
                    ring.rawHasProfile[rawIdx] = false;
                    ring.rawDensity[rawIdx] = 0.0F;
                    continue;
                }

                if (!isChunkInMistHalo(level, bx >> 4, bz >> 4)) {
                    ring.rawValid[rawIdx] = false;
                    ring.rawHasProfile[rawIdx] = false;
                    ring.rawDensity[rawIdx] = 0.0F;
                    continue;
                }

                if (sampleRawColumn(level, ring, bx, bz, rawIdx)) {
                    anyRawMist = true;
                }
            }
        }

        if (!anyRawMist) {
            ring.hasAnyActiveCells = false;
            return;
        }

        // 2. Filter shared corner vertices across each corner's 3x3 binomial Gaussian neighborhood
        int cornerAxis = ring.cornerAxis;
        for (int vz = 0; vz < cornerAxis; vz++) {
            int rowOffset = vz * cornerAxis;
            for (int vx = 0; vx < cornerAxis; vx++) {
                synthesizeSharedCorner(ring, vx, vz, rowOffset + vx);
            }
        }

        // 2b. Precompute shared-corner central-difference terrain slope normals for C0-continuous uphill grazing fade
        for (int vz = 0; vz < cornerAxis; vz++) {
            int rowOffset = vz * cornerAxis;
            int zm = Math.max(0, vz - 1);
            int zp = Math.min(cornerAxis - 1, vz + 1);
            float invSpanZ = 1.0F / Math.max(1.0F, (float) ((zp - zm) * cellSize));
            for (int vx = 0; vx < cornerAxis; vx++) {
                int cIdx = rowOffset + vx;
                if (ring.cornerDensity[cIdx] <= 1.0E-4F) {
                    ring.cornerSlopeX[cIdx] = 0.0F;
                    ring.cornerSlopeZ[cIdx] = 0.0F;
                    continue;
                }
                float yCenter = ring.cornerSurfaceY[cIdx] + ring.cornerBaseOffset[cIdx];
                int xm = Math.max(0, vx - 1);
                int xp = Math.min(cornerAxis - 1, vx + 1);
                float invSpanX = 1.0F / Math.max(1.0F, (float) ((xp - xm) * cellSize));

                int cXm = rowOffset + xm;
                int cXp = rowOffset + xp;
                int cZm = zm * cornerAxis + vx;
                int cZp = zp * cornerAxis + vx;

                float yXm = ring.cornerDensity[cXm] > 1.0E-4F ? (ring.cornerSurfaceY[cXm] + ring.cornerBaseOffset[cXm]) : yCenter;
                float yXp = ring.cornerDensity[cXp] > 1.0E-4F ? (ring.cornerSurfaceY[cXp] + ring.cornerBaseOffset[cXp]) : yCenter;
                float yZm = ring.cornerDensity[cZm] > 1.0E-4F ? (ring.cornerSurfaceY[cZm] + ring.cornerBaseOffset[cZm]) : yCenter;
                float yZp = ring.cornerDensity[cZp] > 1.0E-4F ? (ring.cornerSurfaceY[cZp] + ring.cornerBaseOffset[cZp]) : yCenter;

                ring.cornerSlopeX[cIdx] = Mth.clamp((yXp - yXm) * invSpanX, -1.25F, 1.25F);
                ring.cornerSlopeZ[cIdx] = Mth.clamp((yZp - yZm) * invSpanZ, -1.25F, 1.25F);
            }
        }

        // 3. Flag active cells, compute fallback anchors for zero-alpha border corners, and compute 4-corner median baseY
        int gridCells = ring.gridCells;
        boolean foundAnyActive = false;

        for (int cz = 0; cz < gridCells; cz++) {
            int cellRow = cz * gridCells;
            for (int cx = 0; cx < gridCells; cx++) {
                int cellIdx = cellRow + cx;
                int c00 = cz * cornerAxis + cx;
                int c10 = c00 + 1;
                int c01 = c00 + cornerAxis;
                int c11 = c01 + 1;

                float weightSum = 0.0F;
                float surfYSum = 0.0F;
                float baseYSum = 0.0F;
                float thickSum = 0.0F;
                float dayRSum = 0.0F, dayGSum = 0.0F, dayBSum = 0.0F;
                float nightRSum = 0.0F, nightGSum = 0.0F, nightBSum = 0.0F;
                float driftSum = 0.0F;
                float emissiveSum = 0.0F;
                int bestLight = FULL_LIGHT;
                float bestLightWeight = -1.0F;

                for (int k = 0; k < 4; k++) {
                    int c = (k == 0) ? c00 : (k == 1) ? c10 : (k == 2) ? c11 : c01;
                    float w = ring.cornerDensity[c];
                    if (w > 1.0E-4F) {
                        weightSum += w;
                        surfYSum += w * ring.cornerSurfaceY[c];
                        baseYSum += w * (ring.cornerSurfaceY[c] + ring.cornerBaseOffset[c]);
                        thickSum += w * ring.cornerThickness[c];
                        dayRSum += w * ring.cornerDayR[c];
                        dayGSum += w * ring.cornerDayG[c];
                        dayBSum += w * ring.cornerDayB[c];
                        nightRSum += w * ring.cornerNightR[c];
                        nightGSum += w * ring.cornerNightG[c];
                        nightBSum += w * ring.cornerNightB[c];
                        driftSum += w * ring.cornerDriftSpeed[c];
                        emissiveSum += w * ring.cornerEmissiveFrac[c];
                        if (w > bestLightWeight) {
                            bestLightWeight = w;
                            bestLight = ring.cornerPackedLight[c];
                        }
                    }
                }

                if (weightSum <= 0.002F) {
                    ring.cellActive[cellIdx] = false;
                    continue;
                }

                float invW = 1.0F / weightSum;
                float fallbackBaseY = baseYSum * invW;
                ring.cellFallbackSurfaceY[cellIdx] = surfYSum * invW;
                ring.cellFallbackBaseY[cellIdx] = fallbackBaseY;
                ring.cellFallbackThickness[cellIdx] = thickSum * invW;
                ring.cellFallbackDayR[cellIdx] = dayRSum * invW;
                ring.cellFallbackDayG[cellIdx] = dayGSum * invW;
                ring.cellFallbackDayB[cellIdx] = dayBSum * invW;
                ring.cellFallbackNightR[cellIdx] = nightRSum * invW;
                ring.cellFallbackNightG[cellIdx] = nightGSum * invW;
                ring.cellFallbackNightB[cellIdx] = nightBSum * invW;
                ring.cellFallbackDrift[cellIdx] = driftSum * invW;
                ring.cellFallbackEmissive[cellIdx] = emissiveSum * invW;
                ring.cellFallbackLight[cellIdx] = bestLight;

                float y0 = ring.cornerDensity[c00] > 1.0E-4F ? (ring.cornerSurfaceY[c00] + ring.cornerBaseOffset[c00]) : fallbackBaseY;
                float y1 = ring.cornerDensity[c10] > 1.0E-4F ? (ring.cornerSurfaceY[c10] + ring.cornerBaseOffset[c10]) : fallbackBaseY;
                float y2 = ring.cornerDensity[c11] > 1.0E-4F ? (ring.cornerSurfaceY[c11] + ring.cornerBaseOffset[c11]) : fallbackBaseY;
                float y3 = ring.cornerDensity[c01] > 1.0E-4F ? (ring.cornerSurfaceY[c01] + ring.cornerBaseOffset[c01]) : fallbackBaseY;
                ring.cellMedianBaseY[cellIdx] = medianOfFour(y0, y1, y2, y3);

                ring.cellActive[cellIdx] = true;
                foundAnyActive = true;
            }
        }

        ring.hasAnyActiveCells = foundAnyActive;
    }

    /**
     * Returns {@code true} iff {@code (chunkX, chunkZ)} is currently loaded AND either contains a
     * volumetric-mist biome itself or borders an immediate {@code 3x3} neighbouring chunk that does.
     * Ensures 100% of pure non-mist regions skip column scanning in O(1) while preserving full {@code 3x3}
     * terrain/cliff context at biome borders.
     */
    private static boolean isChunkInMistHalo(ClientLevel level, int chunkX, int chunkZ) {
        int lx = chunkX - chunkCacheOriginX;
        int lz = chunkZ - chunkCacheOriginZ;
        boolean inTable = lx >= 0 && lx < CHUNK_CACHE_AXIS && lz >= 0 && lz < CHUNK_CACHE_AXIS;
        int idx = lz * CHUNK_CACHE_AXIS + lx;

        if (inTable) {
            byte cached = CHUNK_HALO_STATE[idx];
            if (cached != 0) {
                return cached > 0;
            }
        }

        byte selfState = getSingleChunkMistState(level, chunkX, chunkZ);
        if (selfState < 0) {
            if (inTable) {
                CHUNK_HALO_STATE[idx] = -1;
            }
            return false;
        }
        if (selfState == 2) {
            if (inTable) {
                CHUNK_HALO_STATE[idx] = 1;
            }
            return true;
        }

        for (int dcz = -1; dcz <= 1; dcz++) {
            for (int dcx = -1; dcx <= 1; dcx++) {
                if (dcx == 0 && dcz == 0) {
                    continue;
                }
                if (getSingleChunkMistState(level, chunkX + dcx, chunkZ + dcz) == 2) {
                    if (inTable) {
                        CHUNK_HALO_STATE[idx] = 1;
                    }
                    return true;
                }
            }
        }

        if (inTable) {
            CHUNK_HALO_STATE[idx] = -1;
        }
        return false;
    }

    /**
     * Returns {@code -1} if unloaded, {@code 1} if loaded without any volumetric-mist biome,
     * or {@code 2} if loaded and at least one of the {@code 3x3} sub-chunk lattice points resolves
     * a {@link BiomeAtmosphereProfile} with {@link BiomeAtmosphereProfile#hasVolumetricMist()}.
     */
    private static byte getSingleChunkMistState(ClientLevel level, int chunkX, int chunkZ) {
        int lx = chunkX - chunkCacheOriginX;
        int lz = chunkZ - chunkCacheOriginZ;
        boolean inTable = lx >= 0 && lx < CHUNK_CACHE_AXIS && lz >= 0 && lz < CHUNK_CACHE_AXIS;
        int idx = lz * CHUNK_CACHE_AXIS + lx;

        if (inTable) {
            byte cached = CHUNK_MIST_STATE[idx];
            if (cached != 0) {
                return cached;
            }
        }

        if (!level.hasChunk(chunkX, chunkZ)) {
            if (inTable) {
                CHUNK_MIST_STATE[idx] = -1;
            }
            return -1;
        }

        int baseBlockX = chunkX << 4;
        int baseBlockZ = chunkZ << 4;
        byte result = 1;

        outer:
        for (int pzIdx = 0; pzIdx < CHUNK_PROBE_OFFSETS.length; pzIdx++) {
            int bz = baseBlockZ + CHUNK_PROBE_OFFSETS[pzIdx];
            for (int pxIdx = 0; pxIdx < CHUNK_PROBE_OFFSETS.length; pxIdx++) {
                int bx = baseBlockX + CHUNK_PROBE_OFFSETS[pxIdx];
                int surfY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                MUTABLE_SAMPLE_POS.set(bx, surfY, bz);
                BiomeAtmosphereProfile profile = EntropicaBiomeAtmospheres.getForHolder(level.getBiome(MUTABLE_SAMPLE_POS));
                if (profile != null && profile.hasVolumetricMist()) {
                    result = 2;
                    break outer;
                }
            }
        }

        if (inTable) {
            CHUNK_MIST_STATE[idx] = result;
        }
        return result;
    }

    private static boolean sampleRawColumn(ClientLevel level, MistRingGrid ring, int bx, int bz, int rawIdx) {
        int worldSurface = level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz);
        int minY = level.getMinY();
        if (worldSurface <= minY) {
            ring.rawValid[rawIdx] = false;
            ring.rawHasProfile[rawIdx] = false;
            ring.rawDensity[rawIdx] = 0.0F;
            return false;
        }

        int topY = worldSurface - 1;
        boolean passedThroughCanopyLeaves = false;
        int maxCanopySkyLight = 0;

        if (ring.isFarRing) {
            // Fast O(1) canopy bypass for 8m Far-Vista columns using MOTION_BLOCKING_NO_LEAVES heightmap
            int noLeavesSurface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            if (noLeavesSurface > minY && noLeavesSurface < worldSurface) {
                passedThroughCanopyLeaves = (worldSurface - noLeavesSurface) >= 2;
                if (passedThroughCanopyLeaves) {
                    MUTABLE_SAMPLE_POS.set(bx, worldSurface, bz);
                    maxCanopySkyLight = level.getBrightness(LightLayer.SKY, MUTABLE_SAMPLE_POS);
                }
                topY = noLeavesSurface - 1;
                // Step up by 1 if snow layer sits directly atop no-leaves solid block
                MUTABLE_SAMPLE_POS.set(bx, topY + 1, bz);
                if (level.getBlockState(MUTABLE_SAMPLE_POS).is(Blocks.SNOW)) {
                    topY++;
                }
            }
        } else {
            int scanFloor = Math.max(minY, topY - 36);
            while (topY > scanFloor) {
                MUTABLE_SAMPLE_POS.set(bx, topY, bz);
                BlockState st = level.getBlockState(MUTABLE_SAMPLE_POS);
                if (!st.getFluidState().isEmpty()) {
                    break;
                }
                if (st.is(BlockTags.LEAVES)) {
                    passedThroughCanopyLeaves = true;
                    maxCanopySkyLight = Math.max(maxCanopySkyLight, level.getBrightness(LightLayer.SKY, MUTABLE_SAMPLE_POS.above()));
                    topY--;
                } else if (!st.blocksMotion() && !st.is(Blocks.SNOW)) {
                    topY--;
                } else {
                    break;
                }
            }
        }

        MUTABLE_SAMPLE_POS.set(bx, topY, bz);
        BlockState surfaceState = level.getBlockState(MUTABLE_SAMPLE_POS);
        FluidState fluidState = surfaceState.getFluidState();
        float surfaceY;
        if (!fluidState.isEmpty()) {
            float fluidHeight = fluidState.getHeight(level, MUTABLE_SAMPLE_POS);
            surfaceY = topY + (fluidHeight > 0.0F ? fluidHeight : 0.8888889F);
        } else if (ring.isFarRing) {
            surfaceY = topY + 1.0F;
        } else {
            VoxelShape collision = surfaceState.getCollisionShape(level, MUTABLE_SAMPLE_POS);
            double maxShapeY = collision.isEmpty() ? 1.0D : collision.max(Direction.Axis.Y);
            surfaceY = topY + (float) Mth.clamp(maxShapeY, 0.125D, 1.0D);
        }

        MUTABLE_SAMPLE_POS.set(bx, topY + 1, bz);
        BlockState aboveState = level.getBlockState(MUTABLE_SAMPLE_POS);
        if (aboveState.isSolidRender()) {
            ring.rawValid[rawIdx] = false;
            ring.rawHasProfile[rawIdx] = false;
            ring.rawDensity[rawIdx] = 0.0F;
            return false;
        }

        int skyLight = level.getBrightness(LightLayer.SKY, MUTABLE_SAMPLE_POS);
        if (passedThroughCanopyLeaves && maxCanopySkyLight >= MIN_SKY_LIGHT && skyLight < 6) {
            skyLight = Math.max(skyLight, Math.min(8, maxCanopySkyLight - 4));
        }
        int blockLight = level.getBrightness(LightLayer.BLOCK, MUTABLE_SAMPLE_POS);

        ring.rawValid[rawIdx] = true;
        ring.rawSurfaceY[rawIdx] = surfaceY;
        ring.rawSkyLight[rawIdx] = skyLight;
        ring.rawBlockLight[rawIdx] = blockLight;

        if (skyLight < MIN_SKY_LIGHT) {
            ring.rawHasProfile[rawIdx] = false;
            ring.rawDensity[rawIdx] = 0.0F;
            return false;
        }

        BiomeAtmosphereProfile profile = EntropicaBiomeAtmospheres.getForHolder(level.getBiome(MUTABLE_SAMPLE_POS));
        if (profile == null || !profile.hasVolumetricMist()) {
            ring.rawHasProfile[rawIdx] = false;
            ring.rawDensity[rawIdx] = 0.0F;
            return false;
        }

        float rawDensity = Mth.clamp(profile.getVolumetricMistDensity(), 0.0F, 1.0F);
        if (rawDensity <= 1.0E-4F) {
            ring.rawHasProfile[rawIdx] = false;
            ring.rawDensity[rawIdx] = 0.0F;
            return false;
        }

        float maxSurfY = profile.getVolumetricMistMaxSurfaceY();
        float altitudeMod = maxSurfY < 1.0E6F
                ? (1.0F - BiomeTransitionMath.smoothstep(maxSurfY - 6.0F, maxSurfY + 2.0F, surfaceY))
                : 1.0F;
        if (altitudeMod <= 1.0E-4F) {
            ring.rawHasProfile[rawIdx] = false;
            ring.rawDensity[rawIdx] = 0.0F;
            return false;
        }

        float skyExposure = BiomeTransitionMath.smoothstep(3.5F, 10.5F, (float) skyLight);
        boolean bareTranslucentSurface = fluidState.isEmpty() && !surfaceState.canOcclude();
        float surfaceMod = !fluidState.isEmpty() ? 1.06F : (bareTranslucentSurface ? 0.72F : 1.0F);
        float translucentLift = bareTranslucentSurface ? 0.10F : 0.0F;

        int dayRgb = profile.getVolumetricMistDayRgb();
        int nightRgb = profile.getVolumetricMistNightRgb();
        if (dayRgb < 0 && nightRgb < 0) {
            dayRgb = 0xDCE8F5;
            nightRgb = 0x263B5E;
        } else if (dayRgb < 0) {
            dayRgb = nightRgb;
        } else if (nightRgb < 0) {
            nightRgb = dayRgb;
        }

        ring.rawHasProfile[rawIdx] = true;
        ring.rawEmissive[rawIdx] = profile.isVolumetricMistEmissive();
        ring.rawDensity[rawIdx] = Math.min(1.0F, rawDensity * skyExposure * surfaceMod * altitudeMod);
        ring.rawDayR[rawIdx] = ((dayRgb >> 16) & 0xFF) / 255.0F;
        ring.rawDayG[rawIdx] = ((dayRgb >> 8) & 0xFF) / 255.0F;
        ring.rawDayB[rawIdx] = (dayRgb & 0xFF) / 255.0F;
        ring.rawNightR[rawIdx] = ((nightRgb >> 16) & 0xFF) / 255.0F;
        ring.rawNightG[rawIdx] = ((nightRgb >> 8) & 0xFF) / 255.0F;
        ring.rawNightB[rawIdx] = (nightRgb & 0xFF) / 255.0F;
        ring.rawBaseOffset[rawIdx] = profile.getVolumetricMistBaseOffset() + translucentLift;
        ring.rawThickness[rawIdx] = Math.max(0.40F, profile.getVolumetricMistThickness());
        ring.rawDriftSpeed[rawIdx] = Math.max(0.0F, profile.getVolumetricMistDriftSpeed());
        return true;
    }

    private static void synthesizeSharedCorner(MistRingGrid ring, int vx, int vz, int cornerIdx) {
        float validWeightSum = 0.0F;
        float surfaceYSum = 0.0F;
        float minSurfaceY = Float.POSITIVE_INFINITY;
        float maxSurfaceY = Float.NEGATIVE_INFINITY;
        float skyLightSum = 0.0F;
        float blockLightSum = 0.0F;

        float densityKernelSum = 0.0F;
        float mistWeightSum = 0.0F;
        float mistSurfaceYSum = 0.0F;
        float minMistSurfaceY = Float.POSITIVE_INFINITY;
        float maxMistSurfaceY = Float.NEGATIVE_INFINITY;
        float dayRSum = 0.0F, dayGSum = 0.0F, dayBSum = 0.0F;
        float nightRSum = 0.0F, nightGSum = 0.0F, nightBSum = 0.0F;
        float baseOffsetSum = 0.0F;
        float thicknessSum = 0.0F;
        float driftSpeedSum = 0.0F;
        float emissiveWeightSum = 0.0F;

        int rawAxis = ring.rawAxis;
        int kIdx = 0;
        for (int dz = -1; dz <= 1; dz++) {
            int sz = vz + 1 + dz;
            int rawRow = sz * rawAxis;
            for (int dx = -1; dx <= 1; dx++) {
                float kw = KERNEL_3X3[kIdx++];
                int rIdx = rawRow + (vx + 1 + dx);
                if (!ring.rawValid[rIdx]) {
                    continue;
                }

                validWeightSum += kw;
                float sy = ring.rawSurfaceY[rIdx];
                surfaceYSum += kw * sy;
                if (sy < minSurfaceY) minSurfaceY = sy;
                if (sy > maxSurfaceY) maxSurfaceY = sy;
                skyLightSum += kw * ring.rawSkyLight[rIdx];
                blockLightSum += kw * ring.rawBlockLight[rIdx];

                float dens = ring.rawDensity[rIdx];
                if (ring.rawHasProfile[rIdx] && dens > 1.0E-4F) {
                    float mw = kw * dens;
                    densityKernelSum += mw;
                    mistWeightSum += mw;
                    mistSurfaceYSum += mw * sy;
                    if (sy < minMistSurfaceY) minMistSurfaceY = sy;
                    if (sy > maxMistSurfaceY) maxMistSurfaceY = sy;
                    dayRSum += mw * ring.rawDayR[rIdx];
                    dayGSum += mw * ring.rawDayG[rIdx];
                    dayBSum += mw * ring.rawDayB[rIdx];
                    nightRSum += mw * ring.rawNightR[rIdx];
                    nightGSum += mw * ring.rawNightG[rIdx];
                    nightBSum += mw * ring.rawNightB[rIdx];
                    baseOffsetSum += mw * ring.rawBaseOffset[rIdx];
                    thicknessSum += mw * ring.rawThickness[rIdx];
                    driftSpeedSum += mw * ring.rawDriftSpeed[rIdx];
                    if (ring.rawEmissive[rIdx]) {
                        emissiveWeightSum += mw;
                    }
                }
            }
        }

        if (validWeightSum <= 0.0F || mistWeightSum <= 1.0E-5F) {
            ring.cornerDensity[cornerIdx] = 0.0F;
            return;
        }

        // Normalize terrain relief per 4m reference span so Near (4m) and Far (8m) rings agree on physical slope angle
        float rawSpan = (maxMistSurfaceY >= minMistSurfaceY)
                ? (0.65F * (maxMistSurfaceY - minMistSurfaceY) + 0.35F * (maxSurfaceY - minSurfaceY))
                : (maxSurfaceY - minSurfaceY);
        float normalizedHeightSpan = rawSpan * ((float) NEAR_CELL_SIZE / (float) ring.cellSize);
        float cliffFade = computeCliffSlopeFade(normalizedHeightSpan);
        float avgDensity = (densityKernelSum / 16.0F) * cliffFade;

        float invValid = 1.0F / validWeightSum;
        float invMist = 1.0F / mistWeightSum;
        int avgSky = Mth.clamp(Math.round(skyLightSum * invValid), 0, 15);
        int avgBlock = Mth.clamp(Math.round(blockLightSum * invValid), 0, 15);

        // Anchor corner surfaceY toward mist-bearing terrace/valley samples so an adjacent sheer wall tap doesn't pull mist uphill
        ring.cornerSurfaceY[cornerIdx] = 0.75F * (mistSurfaceYSum * invMist) + 0.25F * (surfaceYSum * invValid);
        ring.cornerDensity[cornerIdx] = avgDensity;
        ring.cornerDayR[cornerIdx] = dayRSum * invMist;
        ring.cornerDayG[cornerIdx] = dayGSum * invMist;
        ring.cornerDayB[cornerIdx] = dayBSum * invMist;
        ring.cornerNightR[cornerIdx] = nightRSum * invMist;
        ring.cornerNightG[cornerIdx] = nightGSum * invMist;
        ring.cornerNightB[cornerIdx] = nightBSum * invMist;
        ring.cornerBaseOffset[cornerIdx] = baseOffsetSum * invMist;
        ring.cornerThickness[cornerIdx] = thicknessSum * invMist;
        ring.cornerDriftSpeed[cornerIdx] = driftSpeedSum * invMist;
        ring.cornerEmissiveFrac[cornerIdx] = Mth.clamp(emissiveWeightSum * invMist, 0.0F, 1.0F);
        ring.cornerPackedLight[cornerIdx] = (avgBlock << 4) | (avgSky << 20);
    }

    // =========================================================================
    // Internal Pure Math & Zero-GC Ring Buffer Struct
    // =========================================================================

    private static float medianOfFour(float a, float b, float c, float d) {
        if (a > b) {
            float t = a;
            a = b;
            b = t;
        }
        if (c > d) {
            float t = c;
            c = d;
            d = t;
        }
        float lowMax = Math.max(a, c);
        float highMin = Math.min(b, d);
        return 0.5F * (lowMax + highMin);
    }

    private static float computeNightFactor(ClientLevel level, float partialTick) {
        float timeOfDay = level.getTimeOfDay(partialTick);
        float dayBrightness = Mth.clamp(Mth.cos(timeOfDay * ((float) Math.PI * 2.0F)) * 2.0F + 0.5F, 0.0F, 1.0F);
        return 1.0F - dayBrightness;
    }

    private static float wrapAngleRadians(double radians) {
        double twoPi = Math.PI * 2.0D;
        double wrapped = radians % twoPi;
        if (wrapped < 0.0D) {
            wrapped += twoPi;
        }
        return (float) wrapped;
    }

    private static int[] buildBackToFrontCellOrder(int gridCells, int halfCells) {
        int count = gridCells * gridCells;
        int[] indices = new int[count];
        int[] distSq = new int[count];
        for (int cz = 0; cz < gridCells; cz++) {
            int dz = cz - halfCells;
            for (int cx = 0; cx < gridCells; cx++) {
                int dx = cx - halfCells;
                int idx = cz * gridCells + cx;
                indices[idx] = idx;
                distSq[idx] = dx * dx + dz * dz;
            }
        }
        for (int i = 1; i < count; i++) {
            int keyIdx = indices[i];
            int keyDist = distSq[i];
            int j = i - 1;
            while (j >= 0 && distSq[j] < keyDist) {
                indices[j + 1] = indices[j];
                distSq[j + 1] = distSq[j];
                j--;
            }
            indices[j + 1] = keyIdx;
            distSq[j + 1] = keyDist;
        }
        return indices;
    }

    /**
     * Pre-allocated primitive spatial cache &amp; frame evaluation arrays for one world-snapped LOD ring.
     * Instantiated strictly twice at class load ({@link #NEAR_RING} and {@link #FAR_RING}) for zero runtime GC.
     */
    private static final class MistRingGrid {
        final int cellSize;
        final int gridCells;
        final int halfCells;
        final int cellCount;
        final int cornerAxis;
        final int cornerCount;
        final int rawAxis;
        final int rawCount;
        final boolean isFarRing;
        final int[] backToFrontCells;

        final boolean[] rawValid;
        final boolean[] rawHasProfile;
        final boolean[] rawEmissive;
        final float[] rawSurfaceY;
        final float[] rawDensity;
        final float[] rawDayR;
        final float[] rawDayG;
        final float[] rawDayB;
        final float[] rawNightR;
        final float[] rawNightG;
        final float[] rawNightB;
        final float[] rawBaseOffset;
        final float[] rawThickness;
        final float[] rawDriftSpeed;
        final int[] rawSkyLight;
        final int[] rawBlockLight;

        final float[] cornerSurfaceY;
        final float[] cornerDensity;
        final float[] cornerDayR;
        final float[] cornerDayG;
        final float[] cornerDayB;
        final float[] cornerNightR;
        final float[] cornerNightG;
        final float[] cornerNightB;
        final float[] cornerBaseOffset;
        final float[] cornerThickness;
        final float[] cornerDriftSpeed;
        final float[] cornerEmissiveFrac;
        final float[] cornerSlopeX;
        final float[] cornerSlopeZ;
        final int[] cornerPackedLight;

        final boolean[] cellActive;
        final float[] cellMedianBaseY;
        final float[] cellFallbackSurfaceY;
        final float[] cellFallbackBaseY;
        final float[] cellFallbackThickness;
        final float[] cellFallbackDayR;
        final float[] cellFallbackDayG;
        final float[] cellFallbackDayB;
        final float[] cellFallbackNightR;
        final float[] cellFallbackNightG;
        final float[] cellFallbackNightB;
        final float[] cellFallbackDrift;
        final float[] cellFallbackEmissive;
        final int[] cellFallbackLight;

        final float[] frameCornerR;
        final float[] frameCornerG;
        final float[] frameCornerB;
        final float[] frameCornerEnv;

        int gridOriginX;
        int gridOriginZ;
        boolean hasAnyActiveCells;

        MistRingGrid(int cellSize, int gridCells, boolean isFarRing) {
            this.cellSize = cellSize;
            this.gridCells = gridCells;
            this.halfCells = gridCells / 2;
            this.cellCount = gridCells * gridCells;
            this.cornerAxis = gridCells + 1;
            this.cornerCount = this.cornerAxis * this.cornerAxis;
            this.rawAxis = this.cornerAxis + 2;
            this.rawCount = this.rawAxis * this.rawAxis;
            this.isFarRing = isFarRing;
            this.backToFrontCells = buildBackToFrontCellOrder(gridCells, this.halfCells);

            this.rawValid = new boolean[this.rawCount];
            this.rawHasProfile = new boolean[this.rawCount];
            this.rawEmissive = new boolean[this.rawCount];
            this.rawSurfaceY = new float[this.rawCount];
            this.rawDensity = new float[this.rawCount];
            this.rawDayR = new float[this.rawCount];
            this.rawDayG = new float[this.rawCount];
            this.rawDayB = new float[this.rawCount];
            this.rawNightR = new float[this.rawCount];
            this.rawNightG = new float[this.rawCount];
            this.rawNightB = new float[this.rawCount];
            this.rawBaseOffset = new float[this.rawCount];
            this.rawThickness = new float[this.rawCount];
            this.rawDriftSpeed = new float[this.rawCount];
            this.rawSkyLight = new int[this.rawCount];
            this.rawBlockLight = new int[this.rawCount];

            this.cornerSurfaceY = new float[this.cornerCount];
            this.cornerDensity = new float[this.cornerCount];
            this.cornerDayR = new float[this.cornerCount];
            this.cornerDayG = new float[this.cornerCount];
            this.cornerDayB = new float[this.cornerCount];
            this.cornerNightR = new float[this.cornerCount];
            this.cornerNightG = new float[this.cornerCount];
            this.cornerNightB = new float[this.cornerCount];
            this.cornerBaseOffset = new float[this.cornerCount];
            this.cornerThickness = new float[this.cornerCount];
            this.cornerDriftSpeed = new float[this.cornerCount];
            this.cornerEmissiveFrac = new float[this.cornerCount];
            this.cornerSlopeX = new float[this.cornerCount];
            this.cornerSlopeZ = new float[this.cornerCount];
            this.cornerPackedLight = new int[this.cornerCount];

            this.cellActive = new boolean[this.cellCount];
            this.cellMedianBaseY = new float[this.cellCount];
            this.cellFallbackSurfaceY = new float[this.cellCount];
            this.cellFallbackBaseY = new float[this.cellCount];
            this.cellFallbackThickness = new float[this.cellCount];
            this.cellFallbackDayR = new float[this.cellCount];
            this.cellFallbackDayG = new float[this.cellCount];
            this.cellFallbackDayB = new float[this.cellCount];
            this.cellFallbackNightR = new float[this.cellCount];
            this.cellFallbackNightG = new float[this.cellCount];
            this.cellFallbackNightB = new float[this.cellCount];
            this.cellFallbackDrift = new float[this.cellCount];
            this.cellFallbackEmissive = new float[this.cellCount];
            this.cellFallbackLight = new int[this.cellCount];

            this.frameCornerR = new float[this.cornerCount];
            this.frameCornerG = new float[this.cornerCount];
            this.frameCornerB = new float[this.cornerCount];
            this.frameCornerEnv = new float[this.cornerCount];
        }
    }
}
