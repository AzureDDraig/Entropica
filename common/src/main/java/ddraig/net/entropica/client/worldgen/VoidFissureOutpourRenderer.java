package ddraig.net.entropica.client.worldgen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.config.EntropicaConfig;
import ddraig.net.entropica.worldgen.biome.BiomeTransitionMath;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.lang.ref.WeakReference;
import java.util.Arrays;

/**
 * True 3D Volumetric Cloud-Puff Fissure Outpour Renderer for {@code 3.26 Void-Cracked Alpine}.
 *
 * <p>Replaces flat connected heightfield strata sheets and vertical ribbon curtains with a globally
 * 3D back-to-front sorted field of overlapping, multi-lobed Perlin-Worley 3D cloud-puff volumes
 * ({@link #VOID_FISSURE_CLOUD_PUFF_TEXTURE}) rendered in a single batched no-depth-write pass via
 * {@link BiomeRenderTypes#translucentAtmosphere(ResourceLocation)}:</p>
 * <ol>
 *   <li><b>Bilateral Opposing-Rim Chasm Detection</b>: Distinguishes true two-sided carved Void-Bedrock
 *       Fissures from one-sided steep alpine slopes ({@link #evaluateBilateralChasmDrop}) and anchors
 *       {@code rimY} strictly to the local {@code Void Stone} chasm lip ({@link #computeLocalChasmRimY}).</li>
 *   <li><b>Deep Abyssal Cauldron Volumes ({@code rimY - 28m .. rimY - 3m})</b>: Dense dark void-indigo
 *       and royal-violet 3D billows churning deep inside the chasm throat below the player's boots.</li>
 *   <li><b>Boiling Updraft Plume Columns ({@code rimY - 4.5m .. rimY + 23m})</b>: Rising, swirling,
 *       expanding 3D cumulus/nebula billows ({@code 3.4m -> 9.2m} radius) with world-space vertical
 *       self-shading, zero polygon creases, and zero flat sheet edges from any camera angle.</li>
 *   <li><b>Rolling {@code Void Stone} Rim-Spill Tendrils ({@code 0m .. 15m})</b>: Low billowing cloud
 *       puffs advecting outward over the upheaved {@code Void Stone} collar.</li>
 * </ol>
 */
public final class VoidFissureOutpourRenderer {

    public static final int CELL_STEP = 4;
    public static final int GRID_AXIS = 55; // 55 * 4m = [-108..+112]m around camera
    public static final float MAX_OUTPOUR_RADIUS = 104.0F;
    public static final float MIN_CHASM_DROP_BLOCKS = 16.0F;
    public static final float SPILL_SPREAD_CELLS = 3.8F; // ~15.2m outward spill across Void Stone collar

    /** Dedicated 256x256 2x2 Perlin-Worley multi-lobed cloud-puff atlas with 9px alpha=0 guard borders. */
    public static final ResourceLocation VOID_FISSURE_CLOUD_PUFF_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "textures/environment/void_fissure_cloud_puff.png");

    private static final ResourceKey<Biome> VOID_CRACKED_ALPINE_KEY = ResourceKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_cracked_alpine")
    );

    private static final int FULL_LIGHT = 15728880;
    private static final int TOTAL_NODES = GRID_AXIS * GRID_AXIS;
    private static final int MAX_PUFFS = 4096;

    // 4 opposing cross-fissure probe axis pairs: E/W, S/N, SE/NW, NE/SW
    private static final int[] PAIR_DX = { 1, 0, 1, 1 };
    private static final int[] PAIR_DZ = { 0, 1, 1, -1 };
    private static final int[] PAIR_MAX_STEPS = { 5, 5, 4, 4 };

    // Ciura gap sequence for fast zero-GC 3D back-to-front Shellsort
    private static final int[] SHELLSORT_GAPS = { 1750, 701, 301, 132, 57, 23, 10, 4, 1 };

    // Pre-allocated zero-GC terrain & fissure topology buffers
    private static final int[] RAW_SURF_Y = new int[TOTAL_NODES];
    private static final boolean[] RAW_IS_VCA = new boolean[TOTAL_NODES];
    private static final float[] RAW_RIM_Y = new float[TOTAL_NODES];
    private static final float[] NODE_RIM_Y = new float[TOTAL_NODES];
    private static final boolean[] NODE_IS_THROAT = new boolean[TOTAL_NODES];
    private static final float[] NODE_THROAT_STRENGTH = new float[TOTAL_NODES];
    private static final float[] NODE_INTERIOR_WEIGHT = new float[TOTAL_NODES];
    private static final float[] NODE_SPILL_WEIGHT = new float[TOTAL_NODES];
    private static final float[] NODE_SPILL_BASE_Y = new float[TOTAL_NODES];
    private static final float[] NODE_FLOW_X = new float[TOTAL_NODES];
    private static final float[] NODE_FLOW_Z = new float[TOTAL_NODES];

    // Pre-allocated zero-GC per-frame 3D volumetric puff buffer
    private static final float[] PUFF_RX = new float[MAX_PUFFS];
    private static final float[] PUFF_RY = new float[MAX_PUFFS];
    private static final float[] PUFF_RZ = new float[MAX_PUFFS];
    private static final float[] PUFF_RAD = new float[MAX_PUFFS];
    private static final float[] PUFF_SPIN = new float[MAX_PUFFS];
    private static final float[] PUFF_DIST_SQ = new float[MAX_PUFFS];
    private static final float[] PUFF_ALPHA = new float[MAX_PUFFS];
    private static final float[] PUFF_TOP_R = new float[MAX_PUFFS];
    private static final float[] PUFF_TOP_G = new float[MAX_PUFFS];
    private static final float[] PUFF_TOP_B = new float[MAX_PUFFS];
    private static final float[] PUFF_BOT_R = new float[MAX_PUFFS];
    private static final float[] PUFF_BOT_G = new float[MAX_PUFFS];
    private static final float[] PUFF_BOT_B = new float[MAX_PUFFS];
    private static final byte[] PUFF_ATLAS_FLAGS = new byte[MAX_PUFFS];
    private static final int[] PUFF_ORDER = new int[MAX_PUFFS];

    private static final BlockPos.MutableBlockPos SAMPLE_POS = new BlockPos.MutableBlockPos();
    private static final Vector3f CAM_RIGHT = new Vector3f();
    private static final Vector3f CAM_UP = new Vector3f();
    private static final Vector3f CAM_FWD = new Vector3f();

    private static WeakReference<ClientLevel> cachedLevelRef = null;
    private static long lastScanTick = Long.MIN_VALUE;
    private static double lastCamX = Double.NaN;
    private static double lastCamZ = Double.NaN;
    private static int gridOriginX = 0;
    private static int gridOriginZ = 0;
    private static boolean hasActiveOutpour = false;

    private VoidFissureOutpourRenderer() {}

    // =========================================================================
    // Pure Headless-Safe Deterministic Math Helpers (Verification Suites)
    // =========================================================================

    /**
     * Pure headless-safe helper computing the normalized fissure outpour spill intensity across
     * radial distance {@code distFromLipBlocks} up to {@code maxSpillBlocks}.
     */
    public static float computeOutpourSpillEnvelope(float distFromLipBlocks, float maxSpillBlocks) {
        if (!Float.isFinite(distFromLipBlocks) || !Float.isFinite(maxSpillBlocks) || maxSpillBlocks <= 0.5F) {
            return 0.0F;
        }
        if (distFromLipBlocks <= 0.0F) {
            return 1.0F;
        }
        if (distFromLipBlocks >= maxSpillBlocks) {
            return 0.0F;
        }
        return 1.0F - BiomeTransitionMath.smoothstep(0.0F, maxSpillBlocks, distFromLipBlocks);
    }

    /**
     * Evaluates the true two-sided chasm drop across an opposing ray pair {@code (+dir, -dir)}:
     * {@code max(0, min(maxPosDirY, maxNegDirY) - centerSurfY)}.
     *
     * <p>Returns {@code 0.0F} on any monotonic one-sided mountain slope (where downhill is {@code <= centerSurfY}),
     * preventing steep alpine ridges from falsely triggering fissure fog sheets while returning full chasm
     * depth inside genuine two-sided Void-Bedrock Fissures.</p>
     */
    public static float evaluateBilateralChasmDrop(int centerSurfY, int maxPosDirY, int maxNegDirY) {
        int bilateralLip = Math.min(maxPosDirY, maxNegDirY);
        return Math.max(0.0F, (float) (bilateralLip - centerSurfY));
    }

    /**
     * Computes the true local chasm mouth lip elevation from opposing rim heights {@code maxPosDirY}
     * and {@code maxNegDirY}, anchoring {@code rimY} tightly to the lower lip plus at most {@code 2.4m}
     * on tilted mountain ridges so fog pours out of the actual {@code Void Stone} mouth rather than floating
     * high in the sky toward distant peaks.
     */
    public static float computeLocalChasmRimY(int maxPosDirY, int maxNegDirY) {
        float lowLip = (float) Math.min(maxPosDirY, maxNegDirY);
        float highLip = (float) Math.max(maxPosDirY, maxNegDirY);
        return lowLip + 0.30F * Math.min(8.0F, highLip - lowLip);
    }

    /**
     * Smooth C2 lifecycle opacity curve across normalized updraft puff age {@code life01} in {@code [0, 1]}:
     * zero pop-in at birth ({@code 0.00 -> 0.14}), rich overlapping core body across {@code 0.14 -> 0.52},
     * and wispy C2 dissipation into the sky across {@code 0.52 -> 1.00}.
     */
    public static float computeUpdraftPuffLifecycleAlpha(float life01) {
        if (!Float.isFinite(life01) || life01 <= 0.0F || life01 >= 1.0F) {
            return 0.0F;
        }
        float fadeIn = BiomeTransitionMath.smootherstep(0.0F, 0.14F, life01);
        float fadeOut = 1.0F - BiomeTransitionMath.smootherstep(0.52F, 1.0F, life01);
        return BiomeTransitionMath.clamp01(fadeIn * fadeOut);
    }

    /**
     * Computes the expanding 3D radius (in blocks) of a rising fissure cloud puff at normalized age
     * {@code life01} ({@code [0, 1]}) and chasm centerline factor {@code interiorWeight} ({@code [0, 1]}).
     */
    public static float computeUpdraftPuffRadius(float life01, float interiorWeight) {
        float life = BiomeTransitionMath.clamp01(life01);
        float interior = BiomeTransitionMath.clamp01(interiorWeight);
        float throatRadius = Mth.lerp(interior, 3.10F, 4.10F);
        float crownRadius = Mth.lerp(interior, 6.80F, 9.40F);
        float expansion = 1.0F - (1.0F - life) * (1.0F - life) * 0.65F - (1.0F - life) * 0.35F;
        return Mth.lerp(BiomeTransitionMath.clamp01(expansion), throatRadius, crownRadius);
    }

    /**
     * Smooth 3D spherical eye-proximity fade ({@code 0.0F} inside {@code <= 0.55m}, ramping smoothly
     * to {@code 1.0F} at {@code 2.65m}) so players leaping into or floating up a Void-Bedrock Fissure
     * pass smoothly through parting 3D clouds with zero near-plane clipping pops.
     */
    public static float computeCameraProximityFade(float dist3D) {
        if (!Float.isFinite(dist3D) || dist3D <= 0.55F) {
            return 0.0F;
        }
        return BiomeTransitionMath.smoothstep(0.55F, 2.65F, dist3D);
    }

    // =========================================================================
    // Public World Render Entrypoint (AFTER_TRANSLUCENT)
    // =========================================================================

    public static void renderFissureOutpour(PoseStack poseStack, Matrix4f projOrModelView, Camera camera, float deltaTicks) {
        if (poseStack == null || camera == null) {
            return;
        }
        if (!EntropicaConfig.ENABLE_BIOME_CUSTOM_FOG.get() || !EntropicaConfig.ENABLE_BIOME_VOLUMETRIC_FOG.get()) {
            hasActiveOutpour = false;
            return;
        }
        float mistMult = EntropicaConfig.safeGetBiomeVolumetricMistThicknessMultiplier();
        if (mistMult <= 0.01F) {
            hasActiveOutpour = false;
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null || mc.player == null) {
            return;
        }
        float shaderScale = ShaderModCompatBridge.getVolumetricMistShaderScale();
        if (shaderScale <= 0.01F) {
            return;
        }

        ClientLevel level = mc.level;
        Vec3 camPos = camera.getPosition();
        double camX = camPos.x;
        double camY = camPos.y;
        double camZ = camPos.z;
        long gameTime = level.getGameTime();

        if (needsRefresh(level, gameTime, camX, camZ)) {
            rebuildFissureOutpourField(level, gameTime, camX, camZ);
        }
        if (!hasActiveOutpour) {
            return;
        }

        float partialTick = mc.getDeltaTracker() != null
                ? Mth.clamp(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), 0.0F, 1.0F)
                : Mth.clamp(deltaTicks, 0.0F, 1.0F);
        double animSeconds = (gameTime + (double) partialTick) * 0.05D;
        float timeOfDay = level.getTimeOfDay(partialTick);
        float dayBright = Mth.clamp(Mth.cos(timeOfDay * ((float) Math.PI * 2.0F)) * 2.0F + 0.5F, 0.0F, 1.0F);
        float nightFactor = 1.0F - dayBright;

        int quality = EntropicaConfig.safeGetBiomeVolumetricFogQuality();
        float scaleOp = shaderScale * Mth.clamp(mistMult, 0.55F, 1.55F);

        Quaternionf camRot = camera.rotation();
        camRot.transform(1.0F, 0.0F, 0.0F, CAM_RIGHT);
        camRot.transform(0.0F, 1.0F, 0.0F, CAM_UP);
        camRot.transform(0.0F, 0.0F, -1.0F, CAM_FWD);

        // 1. Gather all 3D volumetric puffs (Abyssal Cauldron + Boiling Updraft + Rim Spillover)
        int puffCount = collectVolumetricFissurePuffs(
                camX, camY, camZ, animSeconds, nightFactor, scaleOp, quality
        );
        if (puffCount <= 0) {
            return;
        }

        // 2. Sort strictly back-to-front in 3D camera space (zero-GC Shellsort)
        sortPuffsBackToFront(puffCount);

        // 3. Emit all sorted 3D puffs in a single batched draw call
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        RenderType puffRenderType = BiomeRenderTypes.translucentAtmosphere(VOID_FISSURE_CLOUD_PUFF_TEXTURE);
        VertexConsumer vc = bufferSource.getBuffer(puffRenderType);
        int overlay = OverlayTexture.NO_OVERLAY;

        poseStack.pushPose();
        Matrix4f mat = poseStack.last().pose();
        emitSortedVolumetricPuffs(mat, vc, overlay, puffCount);
        bufferSource.endBatch(puffRenderType);
        poseStack.popPose();
    }

    // =========================================================================
    // 3D Volumetric Cloud-Puff Synthesis (Zero Sheets, Zero Grid Seams)
    // =========================================================================

    private static int collectVolumetricFissurePuffs(
            double camX,
            double camY,
            double camZ,
            double animSeconds,
            float nightFactor,
            float scaleOp,
            int quality) {
        int clampedQuality = Mth.clamp(quality, 1, 3);
        int nearUpdraftPuffs = (clampedQuality == 1) ? 5 : (clampedQuality == 2 ? 7 : 9);
        int farUpdraftPuffs = (clampedQuality == 1) ? 3 : 4;
        int spillPuffsPerCell = (clampedQuality == 1) ? 2 : 3;
        float updraftCountNorm = 7.0F / (float) nearUpdraftPuffs;

        // Volumetric palette:
        //   Abyssal Core (#210948 day / #160534 night)
        //   Boiling Rift Violet (#7A2AE6 day / #5E1EC2 night)
        //   Ethereal Amethyst Crown (#BC78FF day / #8E4CE8 night)
        float abyssR = Mth.lerp(nightFactor, 0.16F, 0.10F);
        float abyssG = Mth.lerp(nightFactor, 0.05F, 0.03F);
        float abyssB = Mth.lerp(nightFactor, 0.34F, 0.24F);

        float midRiftR = Mth.lerp(nightFactor, 0.50F, 0.39F);
        float midRiftG = Mth.lerp(nightFactor, 0.18F, 0.12F);
        float midRiftB = Mth.lerp(nightFactor, 0.92F, 0.78F);

        float crownR = Mth.lerp(nightFactor, 0.76F, 0.58F);
        float crownG = Mth.lerp(nightFactor, 0.48F, 0.32F);
        float crownB = Mth.lerp(nightFactor, 1.00F, 0.92F);

        float camFwdX = CAM_FWD.x;
        float camFwdY = CAM_FWD.y;
        float camFwdZ = CAM_FWD.z;

        int count = 0;

        for (int gz = 1; gz < GRID_AXIS - 1 && count < MAX_PUFFS; gz++) {
            int worldCellZ = Math.floorDiv(gridOriginZ, CELL_STEP) + gz;
            double cellBaseWz = gridOriginZ + gz * CELL_STEP + 2.0D;
            int row = gz * GRID_AXIS;

            for (int gx = 1; gx < GRID_AXIS - 1 && count < MAX_PUFFS; gx++) {
                int idx = row + gx;
                int worldCellX = Math.floorDiv(gridOriginX, CELL_STEP) + gx;
                double cellBaseWx = gridOriginX + gx * CELL_STEP + 2.0D;

                float approxRx = (float) (cellBaseWx - camX);
                float approxRz = (float) (cellBaseWz - camZ);
                float hDist = Mth.sqrt(approxRx * approxRx + approxRz * approxRz);
                if (hDist >= MAX_OUTPOUR_RADIUS) {
                    continue;
                }

                float distEnv = computePuffVistaDistanceEnvelope(hDist, MAX_OUTPOUR_RADIUS);
                if (distEnv <= 0.01F) {
                    continue;
                }

                int cellHash = mixCellHash(worldCellX, worldCellZ);

                if (NODE_IS_THROAT[idx]) {
                    float throatStr = NODE_THROAT_STRENGTH[idx];
                    float interior = NODE_INTERIOR_WEIGHT[idx];
                    float rimY = NODE_RIM_Y[idx];

                    // Sub-cell world-locked emitter jitter (+-1.75m) eliminates any 4m grid alignment!
                    double emitJitterX = (((cellHash & 0xFF) / 255.0D) - 0.5D) * 3.5D;
                    double emitJitterZ = ((((cellHash >>> 8) & 0xFF) / 255.0D) - 0.5D) * 3.5D;
                    double emitWx = cellBaseWx + emitJitterX;
                    double emitWz = cellBaseWz + emitJitterZ;

                    // ---------------------------------------------------------
                    // ZONE 1: Deep Abyssal Cauldron Puffs (rimY - 27m .. rimY - 3m)
                    // ---------------------------------------------------------
                    if (hDist < 68.0F) {
                        float cauldronDistFade = 1.0F - BiomeTransitionMath.smoothstep(48.0F, 68.0F, hDist);
                        int cauldronPuffs = (clampedQuality == 1) ? 2 : 3;
                        for (int d = 0; d < cauldronPuffs && count < MAX_PUFFS; d++) {
                            int pSeed = mixCellHash(cellHash ^ (d * 0x9E3779B9), d + 17);
                            float phase = (pSeed & 0xFFF) / 4096.0F;
                            float cLife = positiveFract(phase + animSeconds * 0.055D);
                            float cEnv = BiomeTransitionMath.smootherstep(0.0F, 0.18F, cLife)
                                    * (1.0F - BiomeTransitionMath.smootherstep(0.72F, 1.0F, cLife));

                            double swirlAng = wrapAngleRadians(animSeconds * 0.32D + (pSeed & 0xFF) * 0.0246D);
                            float swirlAmp = 0.85F + 0.95F * interior;
                            float rx = (float) (emitWx + Math.cos(swirlAng) * swirlAmp - camX);
                            float wy = rimY - 27.0F + cLife * 24.5F;
                            float ry = (float) (wy - camY);
                            float rz = (float) (emitWz + Math.sin(swirlAng) * swirlAmp - camZ);

                            float rad = Mth.lerp(interior, 3.1F, 4.8F) * (0.88F + 0.24F * cLife);
                            if (rx * camFwdX + ry * camFwdY + rz * camFwdZ < -rad) {
                                continue;
                            }

                            float distSq = rx * rx + ry * ry + rz * rz;
                            float dist3D = Mth.sqrt(distSq);
                            float nearEye = computeCameraProximityFade(dist3D);
                            float alpha = Mth.clamp(
                                    0.34F * throatStr * cEnv * cauldronDistFade * distEnv * nearEye * scaleOp,
                                    0.0F, 0.56F);
                            if (alpha <= 0.006F) {
                                continue;
                            }

                            float depthLift = BiomeTransitionMath.smoothstep(0.15F, 0.95F, cLife);
                            float topR = Mth.lerp(depthLift, abyssR * 1.15F, midRiftR * 0.92F);
                            float topG = Mth.lerp(depthLift, abyssG * 1.15F, midRiftG * 0.92F);
                            float topB = Mth.lerp(depthLift, abyssB * 1.15F, midRiftB * 0.95F);
                            float botR = abyssR * 0.85F;
                            float botG = abyssG * 0.85F;
                            float botB = abyssB * 0.90F;

                            float spinDir = ((pSeed & 1) == 0) ? 1.0F : -1.0F;
                            float spin = wrapAngleRadians(((pSeed >>> 12) & 0xFF) * 0.0246D + animSeconds * 0.11D * spinDir);
                            appendPuff(count++, rx, ry, rz, rad, spin, distSq, alpha,
                                    topR, topG, topB, botR, botG, botB, pSeed);
                        }
                    }

                    // ---------------------------------------------------------
                    // ZONE 2: Boiling Updraft Plume Columns (rimY - 4.5m .. rimY + 23m)
                    // ---------------------------------------------------------
                    boolean farColumn = hDist >= 56.0F;
                    if (farColumn && ((worldCellX + worldCellZ) & 1) != 0) {
                        // Clean checkerboard stride beyond 56m compensated by wider, slightly denser vista billows
                        continue;
                    }
                    int updraftPuffs = farColumn ? farUpdraftPuffs : nearUpdraftPuffs;
                    float farBoost = farColumn ? 1.48F : updraftCountNorm;
                    float farRadScale = farColumn ? 1.24F : 1.0F;

                    // Organic slow rift-wave modulation so the top of the plume has natural towering crests & troughs!
                    float plumeCrestWave = 0.5F + 0.5F * Mth.sin(wrapAngleRadians(
                            emitWx * 0.055D + emitWz * 0.048D - animSeconds * 0.28D));
                    float maxPlumeRise = Mth.lerp(interior, 13.5F, 21.5F) + 4.5F * plumeCrestWave;
                    double riseRate = 0.082D + (((cellHash >>> 16) & 0x3F) / 63.0D) * 0.026D;

                    for (int p = 0; p < updraftPuffs && count < MAX_PUFFS; p++) {
                        int pSeed = mixCellHash(cellHash, p * 31 + 3);
                        double seedOffset = ((pSeed & 0x3FF) / 1024.0D) * (0.65D / updraftPuffs);
                        float life = positiveFract((double) p / updraftPuffs + seedOffset + animSeconds * riseRate);
                        float lifeAlpha = computeUpdraftPuffLifecycleAlpha(life);
                        if (lifeAlpha <= 0.008F) {
                            continue;
                        }

                        // Upward rise with gentle upper deceleration as billows mushroom outward
                        float riseCurve = life * (1.22F - 0.22F * life);
                        float wy = rimY - 4.5F + maxPlumeRise * riseCurve;

                        // 3D curl / turbulent lateral billowing expanding smoothly with altitude
                        float curlAmp = (0.65F + 3.45F * life * life) * (0.75F + 0.35F * interior);
                        double turbAngA = wrapAngleRadians(animSeconds * 0.44D + p * 2.094D + (pSeed & 0xFF) * 0.0246D);
                        double turbAngB = wrapAngleRadians(-animSeconds * 0.31D + p * 1.37D + ((pSeed >>> 8) & 0xFF) * 0.0246D);
                        double wx = emitWx + curlAmp * (0.68D * Math.cos(turbAngA) + 0.32D * Math.sin(turbAngB));
                        double wz = emitWz + curlAmp * (0.68D * Math.sin(turbAngA) + 0.32D * Math.cos(turbAngB));

                        float rx = (float) (wx - camX);
                        float ry = (float) (wy - camY);
                        float rz = (float) (wz - camZ);

                        float rad = computeUpdraftPuffRadius(life, interior) * farRadScale;
                        if (rx * camFwdX + ry * camFwdY + rz * camFwdZ < -rad) {
                            continue;
                        }

                        float distSq = rx * rx + ry * ry + rz * rz;
                        float dist3D = Mth.sqrt(distSq);
                        float nearEye = computeCameraProximityFade(dist3D);
                        float baseAlpha = 0.27F * farBoost * (0.72F + 0.28F * interior);
                        float alpha = Mth.clamp(
                                baseAlpha * throatStr * lifeAlpha * distEnv * nearEye * scaleOp,
                                0.0F, 0.48F);
                        if (alpha <= 0.005F) {
                            continue;
                        }

                        // 3D Volumetric Color Sculpting:
                        // Subtle per-puff nuance + altitude progression + top/bottom cloud self-shading
                        float hueVar = (((pSeed >>> 16) & 0xFF) / 255.0F - 0.5F) * 0.12F;
                        float midBlend = BiomeTransitionMath.smoothstep(0.05F, 0.48F, life);
                        float crownBlend = BiomeTransitionMath.smoothstep(0.42F, 0.94F, life);

                        float coreR = Mth.lerp(crownBlend, Mth.lerp(midBlend, abyssR * 1.35F, midRiftR), crownR) + hueVar * 0.45F;
                        float coreG = Mth.lerp(crownBlend, Mth.lerp(midBlend, abyssG * 1.35F, midRiftG), crownG) + hueVar * 0.25F;
                        float coreB = Mth.lerp(crownBlend, Mth.lerp(midBlend, abyssB * 1.25F, midRiftB), crownB);

                        // Upper cloud crest catches cool sky/starlight; lower belly carries deep volumetric indigo shadow
                        // (with warm rift-magenta underglow right inside the chasm mouth when life < 0.28!)
                        float mouthGlow = 1.0F - BiomeTransitionMath.smoothstep(0.04F, 0.30F, life);
                        float topR = coreR * 1.13F;
                        float topG = coreG * 1.15F;
                        float topB = Math.min(1.0F, coreB * 1.08F);

                        float shadowR = coreR * 0.72F;
                        float shadowG = coreG * 0.68F;
                        float shadowB = coreB * 0.80F;
                        float botR = Mth.lerp(mouthGlow * 0.55F, shadowR, midRiftR * 1.12F);
                        float botG = Mth.lerp(mouthGlow * 0.55F, shadowG, midRiftG * 0.95F);
                        float botB = Mth.lerp(mouthGlow * 0.55F, shadowB, 1.00F);

                        float spinDir = ((pSeed & 1) == 0) ? 1.0F : -1.0F;
                        float spin = wrapAngleRadians(((pSeed >>> 10) & 0xFF) * 0.0246D + (life * 1.35D + animSeconds * 0.09D) * spinDir);
                        appendPuff(count++, rx, ry, rz, rad, spin, distSq, alpha,
                                topR, topG, topB, botR, botG, botB, pSeed);
                    }
                } else {
                    // ---------------------------------------------------------
                    // ZONE 3: Rolling Rim-Spillover Cloud Tendrils (0m .. 15m over Void Stone Collar)
                    // ---------------------------------------------------------
                    float spill = NODE_SPILL_WEIGHT[idx];
                    if (spill <= 0.10F) {
                        continue;
                    }
                    if (hDist >= 64.0F && ((worldCellX + worldCellZ) & 1) != 0) {
                        continue;
                    }

                    float baseY = NODE_SPILL_BASE_Y[idx];
                    float flowX = NODE_FLOW_X[idx];
                    float flowZ = NODE_FLOW_Z[idx];
                    float farSpillBoost = (hDist >= 64.0F) ? 1.35F : 1.0F;

                    double subX = (((cellHash & 0xFF) / 255.0D) - 0.5D) * 3.4D;
                    double subZ = ((((cellHash >>> 8) & 0xFF) / 255.0D) - 0.5D) * 3.4D;

                    for (int s = 0; s < spillPuffsPerCell && count < MAX_PUFFS; s++) {
                        int sSeed = mixCellHash(cellHash ^ 0x5DEECE66, s * 43 + 11);
                        float sLife = positiveFract((double) s / spillPuffsPerCell
                                + ((sSeed & 0x3FF) / 1024.0D) * 0.35D
                                + animSeconds * 0.115D);
                        float sEnv = BiomeTransitionMath.smootherstep(0.0F, 0.20F, sLife)
                                * (1.0F - BiomeTransitionMath.smootherstep(0.58F, 1.0F, sLife));
                        if (sEnv <= 0.01F) {
                            continue;
                        }

                        // Advect puff radially outward across the Void Stone collar
                        float advect = sLife * 5.2F;
                        float rad = Mth.lerp(spill, 2.35F, 4.35F) * (0.86F + 0.32F * sLife);
                        double wx = cellBaseWx + subX + flowX * advect;
                        double wz = cellBaseWz + subZ + flowZ * advect;
                        // Float slightly above the Void Stone lip so the feathered cloud belly hugs rock without harsh cuts
                        float wy = baseY + rad * 0.42F + sLife * 1.35F;

                        float rx = (float) (wx - camX);
                        float ry = (float) (wy - camY);
                        float rz = (float) (wz - camZ);
                        if (rx * camFwdX + ry * camFwdY + rz * camFwdZ < -rad) {
                            continue;
                        }

                        float distSq = rx * rx + ry * ry + rz * rz;
                        float dist3D = Mth.sqrt(distSq);
                        float nearEye = computeCameraProximityFade(dist3D);
                        float alpha = Mth.clamp(
                                0.23F * farSpillBoost * spill * sEnv * distEnv * nearEye * scaleOp,
                                0.0F, 0.40F);
                        if (alpha <= 0.005F) {
                            continue;
                        }

                        float topR = Mth.lerp(0.55F, midRiftR, crownR) * 1.08F;
                        float topG = Mth.lerp(0.55F, midRiftG, crownG) * 1.08F;
                        float topB = Mth.lerp(0.55F, midRiftB, crownB);
                        float botR = Mth.lerp(0.35F, abyssR * 1.25F, midRiftR * 0.80F);
                        float botG = Mth.lerp(0.35F, abyssG * 1.25F, midRiftG * 0.80F);
                        float botB = Mth.lerp(0.35F, abyssB * 1.25F, midRiftB * 0.85F);

                        float spinDir = ((sSeed & 1) == 0) ? 1.0F : -1.0F;
                        float spin = wrapAngleRadians(((sSeed >>> 11) & 0xFF) * 0.0246D + animSeconds * 0.14D * spinDir);
                        appendPuff(count++, rx, ry, rz, rad, spin, distSq, alpha,
                                topR, topG, topB, botR, botG, botB, sSeed);
                    }
                }
            }
        }

        return count;
    }

    private static void appendPuff(
            int slot,
            float rx, float ry, float rz,
            float rad, float spin, float distSq, float alpha,
            float topR, float topG, float topB,
            float botR, float botG, float botB,
            int hashSeed) {
        PUFF_RX[slot] = rx;
        PUFF_RY[slot] = ry;
        PUFF_RZ[slot] = rz;
        PUFF_RAD[slot] = rad;
        PUFF_SPIN[slot] = spin;
        PUFF_DIST_SQ[slot] = distSq;
        PUFF_ALPHA[slot] = alpha;
        PUFF_TOP_R[slot] = topR;
        PUFF_TOP_G[slot] = topG;
        PUFF_TOP_B[slot] = topB;
        PUFF_BOT_R[slot] = botR;
        PUFF_BOT_G[slot] = botG;
        PUFF_BOT_B[slot] = botB;
        // Bits 0..1: quadrant (0..3), Bit 2: flipU, Bit 3: flipV
        PUFF_ATLAS_FLAGS[slot] = (byte) ((hashSeed >>> 4) & 0x0F);
        PUFF_ORDER[slot] = slot;
    }

    private static void sortPuffsBackToFront(int count) {
        for (int gap : SHELLSORT_GAPS) {
            if (gap >= count) {
                continue;
            }
            for (int i = gap; i < count; i++) {
                int keyOrd = PUFF_ORDER[i];
                float keyDist = PUFF_DIST_SQ[keyOrd];
                int j = i;
                while (j >= gap && PUFF_DIST_SQ[PUFF_ORDER[j - gap]] < keyDist) {
                    PUFF_ORDER[j] = PUFF_ORDER[j - gap];
                    j -= gap;
                }
                PUFF_ORDER[j] = keyOrd;
            }
        }
    }

    private static void emitSortedVolumetricPuffs(
            Matrix4f mat,
            VertexConsumer vc,
            int overlay,
            int count) {
        float camUpX = CAM_UP.x;
        float camUpY = CAM_UP.y;
        float camUpZ = CAM_UP.z;
        float camRightX = CAM_RIGHT.x;
        float camRightY = CAM_RIGHT.y;
        float camRightZ = CAM_RIGHT.z;

        for (int ord = 0; ord < count; ord++) {
            int i = PUFF_ORDER[ord];
            float rx = PUFF_RX[i];
            float ry = PUFF_RY[i];
            float rz = PUFF_RZ[i];
            float distSq = PUFF_DIST_SQ[i];
            if (distSq <= 0.30F) {
                continue;
            }

            float invDist = Mth.invSqrt(distSq);
            float fx = rx * invDist;
            float fy = ry * invDist;
            float fz = rz * invDist;

            // Spherical view-ray billboard basis: right = normalize(forward x camUp), up = right x forward.
            // Normal points strictly at camera eye (zero wide-FOV edge skew and zero zenith/nadir singularity!).
            float crx = fy * camUpZ - fz * camUpY;
            float cry = fz * camUpX - fx * camUpZ;
            float crz = fx * camUpY - fy * camUpX;
            float crLenSq = crx * crx + cry * cry + crz * crz;

            float baseRx, baseRy, baseRz;
            float baseUx, baseUy, baseUz;
            if (crLenSq > 1.0E-4F) {
                float invCr = Mth.invSqrt(crLenSq);
                baseRx = crx * invCr;
                baseRy = cry * invCr;
                baseRz = crz * invCr;
                baseUx = baseRy * fz - baseRz * fy;
                baseUy = baseRz * fx - baseRx * fz;
                baseUz = baseRx * fy - baseRy * fx;
            } else {
                baseRx = camRightX;
                baseRy = camRightY;
                baseRz = camRightZ;
                baseUx = camUpX;
                baseUy = camUpY;
                baseUz = camUpZ;
            }

            float rad = PUFF_RAD[i];
            float spin = PUFF_SPIN[i];
            float cosS = Mth.cos(spin) * rad;
            float sinS = Mth.sin(spin) * rad;

            // Proper rotation (det = +1) preserves exact Counter-Clockwise front-facing winding!
            float ux = cosS * baseRx + sinS * baseUx;
            float uy = cosS * baseRy + sinS * baseUy;
            float uz = cosS * baseRz + sinS * baseUz;

            float vx = -sinS * baseRx + cosS * baseUx;
            float vy = -sinS * baseRy + cosS * baseUy;
            float vz = -sinS * baseRz + cosS * baseUz;

            // 4 CCW billboard corners: BL (-u - v), BR (+u - v), TR (+u + v), TL (-u + v)
            float x0 = rx - ux - vx, y0 = ry - uy - vy, z0 = rz - uz - vz;
            float x1 = rx + ux - vx, y1 = ry + uy - vy, z1 = rz + uz - vz;
            float x2 = rx + ux + vx, y2 = ry + uy + vy, z2 = rz + uz + vz;
            float x3 = rx - ux + vx, y3 = ry - uy + vy, z3 = rz - uz + vz;

            // World-Y-anchored 3D volumetric shading across the 4 corners (stays locked in world space!)
            float invDiam = 0.5F / Math.max(0.25F, rad);
            float t0 = BiomeTransitionMath.clamp01(0.5F + (y0 - ry) * invDiam);
            float t1 = BiomeTransitionMath.clamp01(0.5F + (y1 - ry) * invDiam);
            float t2 = BiomeTransitionMath.clamp01(0.5F + (y2 - ry) * invDiam);
            float t3 = BiomeTransitionMath.clamp01(0.5F + (y3 - ry) * invDiam);

            float botR = PUFF_BOT_R[i], botG = PUFF_BOT_G[i], botB = PUFF_BOT_B[i];
            float topR = PUFF_TOP_R[i], topG = PUFF_TOP_G[i], topB = PUFF_TOP_B[i];
            float alpha = PUFF_ALPHA[i];

            int flags = PUFF_ATLAS_FLAGS[i] & 0x0F;
            int qx = flags & 1;
            int qy = (flags >>> 1) & 1;
            boolean flipU = (flags & 4) != 0;
            boolean flipV = (flags & 8) != 0;

            // Inset by 0.025 inside each 0.5x0.5 quadrant (on top of the 9px alpha=0 border in the PNG)
            float uMin = qx * 0.5F + 0.025F;
            float uMax = qx * 0.5F + 0.475F;
            float vMin = qy * 0.5F + 0.025F;
            float vMax = qy * 0.5F + 0.475F;

            float uL = flipU ? uMax : uMin;
            float uR = flipU ? uMin : uMax;
            float vB = flipV ? vMin : vMax;
            float vT = flipV ? vMax : vMin;

            addPuffVertex(mat, vc, overlay, x0, y0, z0,
                    Mth.lerp(t0, botR, topR), Mth.lerp(t0, botG, topG), Mth.lerp(t0, botB, topB), alpha, uL, vB);
            addPuffVertex(mat, vc, overlay, x1, y1, z1,
                    Mth.lerp(t1, botR, topR), Mth.lerp(t1, botG, topG), Mth.lerp(t1, botB, topB), alpha, uR, vB);
            addPuffVertex(mat, vc, overlay, x2, y2, z2,
                    Mth.lerp(t2, botR, topR), Mth.lerp(t2, botG, topG), Mth.lerp(t2, botB, topB), alpha, uR, vT);
            addPuffVertex(mat, vc, overlay, x3, y3, z3,
                    Mth.lerp(t3, botR, topR), Mth.lerp(t3, botG, topG), Mth.lerp(t3, botB, topB), alpha, uL, vT);
        }
    }

    private static float computePuffVistaDistanceEnvelope(float hDist, float maxRadius) {
        if (hDist >= maxRadius) {
            return 0.0F;
        }
        float fadeStart = maxRadius * 0.68F;
        if (hDist <= fadeStart) {
            return 1.0F;
        }
        return 1.0F - BiomeTransitionMath.smoothstep(fadeStart, maxRadius, hDist);
    }

    private static void addPuffVertex(
            Matrix4f mat, VertexConsumer vc, int overlay,
            float x, float y, float z,
            float r, float g, float b, float a,
            float u, float v) {
        vc.addVertex(mat, x, y, z)
                .setColor(
                        Mth.clamp(r, 0.0F, 1.0F),
                        Mth.clamp(g, 0.0F, 1.0F),
                        Mth.clamp(b, 0.0F, 1.0F),
                        Mth.clamp(a, 0.0F, 1.0F))
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(FULL_LIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
    }

    // =========================================================================
    // Bilateral Fissure Throat & Rim-Spill Spatial Field Scanner
    // =========================================================================

    private static boolean needsRefresh(ClientLevel level, long gameTime, double camX, double camZ) {
        ClientLevel prev = cachedLevelRef != null ? cachedLevelRef.get() : null;
        if (prev != level || !Double.isFinite(lastCamX)) {
            return true;
        }
        if (Math.abs(gameTime - lastScanTick) >= 4L) {
            return true;
        }
        double dx = camX - lastCamX;
        double dz = camZ - lastCamZ;
        return (dx * dx + dz * dz) >= 6.25D;
    }

    private static void rebuildFissureOutpourField(ClientLevel level, long gameTime, double camX, double camZ) {
        cachedLevelRef = new WeakReference<>(level);
        lastScanTick = gameTime;
        lastCamX = camX;
        lastCamZ = camZ;

        // Fast chunk-level skip (<0.01ms) when no surrounding chunk contains Void-Cracked Alpine
        int centerChunkX = Mth.floor(camX) >> 4;
        int centerChunkZ = Mth.floor(camZ) >> 4;
        boolean anyVcaChunk = false;
        outerChunkCheck:
        for (int dz = -7; dz <= 7; dz++) {
            for (int dx = -7; dx <= 7; dx++) {
                int cx = centerChunkX + dx;
                int cz = centerChunkZ + dz;
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                int bx = (cx << 4) + 8;
                int bz = (cz << 4) + 8;
                SAMPLE_POS.set(bx, 0, bz);
                if (isVoidCrackedAlpine(level.getBiome(SAMPLE_POS))) {
                    anyVcaChunk = true;
                    break outerChunkCheck;
                }
                int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                SAMPLE_POS.set(bx, Math.max(0, sy - 1), bz);
                if (isVoidCrackedAlpine(level.getBiome(SAMPLE_POS))) {
                    anyVcaChunk = true;
                    break outerChunkCheck;
                }
            }
        }
        if (!anyVcaChunk) {
            hasActiveOutpour = false;
            return;
        }

        int half = GRID_AXIS / 2;
        gridOriginX = (Mth.floor(camX / CELL_STEP) - half) * CELL_STEP;
        gridOriginZ = (Mth.floor(camZ / CELL_STEP) - half) * CELL_STEP;
        int minY = level.getMinY();

        Arrays.fill(NODE_IS_THROAT, false);
        Arrays.fill(NODE_THROAT_STRENGTH, 0.0F);
        Arrays.fill(NODE_INTERIOR_WEIGHT, 0.0F);
        Arrays.fill(NODE_SPILL_WEIGHT, 0.0F);
        Arrays.fill(NODE_FLOW_X, 0.0F);
        Arrays.fill(NODE_FLOW_Z, 0.0F);

        // 1. Sample surface height & Void-Cracked Alpine membership on the 4m grid
        for (int gz = 0; gz < GRID_AXIS; gz++) {
            int bz = gridOriginZ + gz * CELL_STEP;
            int row = gz * GRID_AXIS;
            for (int gx = 0; gx < GRID_AXIS; gx++) {
                int bx = gridOriginX + gx * CELL_STEP;
                int idx = row + gx;
                if (!level.hasChunk(bx >> 4, bz >> 4)) {
                    RAW_SURF_Y[idx] = Integer.MIN_VALUE;
                    RAW_IS_VCA[idx] = false;
                    continue;
                }
                int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                RAW_SURF_Y[idx] = sy;
                SAMPLE_POS.set(bx, 0, bz);
                boolean vca = isVoidCrackedAlpine(level.getBiome(SAMPLE_POS));
                if (!vca && sy > minY + 2) {
                    SAMPLE_POS.set(bx, sy - 1, bz);
                    vca = isVoidCrackedAlpine(level.getBiome(SAMPLE_POS));
                }
                if (!vca && sy <= minY + 4) {
                    SAMPLE_POS.set(bx, 120, bz);
                    vca = isVoidCrackedAlpine(level.getBiome(SAMPLE_POS));
                }
                RAW_IS_VCA[idx] = vca;
            }
        }

        // 2. Bilateral Opposing-Rim Chasm Detection:
        //    Requires BOTH sides of a cross-fissure ray pair to rise >= MIN_CHASM_DROP_BLOCKS above sy
        //    (eliminates false triggers on steep one-sided mountain slopes and anchors rimY to the true lip!)
        boolean anyThroatFound = false;
        for (int gz = 0; gz < GRID_AXIS; gz++) {
            int row = gz * GRID_AXIS;
            for (int gx = 0; gx < GRID_AXIS; gx++) {
                int idx = row + gx;
                int sy = RAW_SURF_Y[idx];
                if (sy == Integer.MIN_VALUE || !RAW_IS_VCA[idx]) {
                    RAW_RIM_Y[idx] = 140.0F;
                    NODE_RIM_Y[idx] = 140.0F;
                    continue;
                }

                float bestBilateralDrop = 0.0F;
                float bestLocalRimY = (float) sy;

                for (int p = 0; p < 4; p++) {
                    int stepDx = PAIR_DX[p];
                    int stepDz = PAIR_DZ[p];
                    int maxSteps = PAIR_MAX_STEPS[p];

                    int maxPos = sy;
                    int maxNeg = sy;
                    for (int s = 1; s <= maxSteps; s++) {
                        int px = gx + stepDx * s;
                        int pz = gz + stepDz * s;
                        if (px >= 0 && px < GRID_AXIS && pz >= 0 && pz < GRID_AXIS) {
                            int psy = RAW_SURF_Y[pz * GRID_AXIS + px];
                            if (psy > maxPos) {
                                maxPos = psy;
                            }
                        }
                        int nx = gx - stepDx * s;
                        int nz = gz - stepDz * s;
                        if (nx >= 0 && nx < GRID_AXIS && nz >= 0 && nz < GRID_AXIS) {
                            int nsy = RAW_SURF_Y[nz * GRID_AXIS + nx];
                            if (nsy > maxNeg) {
                                maxNeg = nsy;
                            }
                        }
                    }

                    float drop = evaluateBilateralChasmDrop(sy, maxPos, maxNeg);
                    if (drop > bestBilateralDrop) {
                        bestBilateralDrop = drop;
                        bestLocalRimY = computeLocalChasmRimY(maxPos, maxNeg);
                    }
                }

                boolean openVoidBreach = (sy <= minY + 4 && bestLocalRimY >= minY + 24.0F);
                if (openVoidBreach || bestBilateralDrop >= MIN_CHASM_DROP_BLOCKS) {
                    NODE_IS_THROAT[idx] = true;
                    NODE_THROAT_STRENGTH[idx] = openVoidBreach
                            ? 1.0F
                            : Mth.clamp((bestBilateralDrop - MIN_CHASM_DROP_BLOCKS) / 24.0F + 0.50F, 0.50F, 1.0F);
                    RAW_RIM_Y[idx] = bestLocalRimY;
                    NODE_RIM_Y[idx] = bestLocalRimY;
                    anyThroatFound = true;
                } else {
                    RAW_RIM_Y[idx] = (float) sy;
                    NODE_RIM_Y[idx] = (float) sy;
                }
            }
        }

        if (!anyThroatFound) {
            hasActiveOutpour = false;
            return;
        }

        // 3. Smooth NODE_RIM_Y across adjacent throat cells & evaluate chasm centerline interior weight
        for (int gz = 0; gz < GRID_AXIS; gz++) {
            int row = gz * GRID_AXIS;
            for (int gx = 0; gx < GRID_AXIS; gx++) {
                int idx = row + gx;
                if (!NODE_IS_THROAT[idx]) {
                    continue;
                }
                float rimSum = RAW_RIM_Y[idx] * 2.0F;
                float rimWeight = 2.0F;
                int throatNeighbors = 0;

                for (int dz = -1; dz <= 1; dz++) {
                    int nz = gz + dz;
                    if (nz < 0 || nz >= GRID_AXIS) continue;
                    int nRow = nz * GRID_AXIS;
                    for (int dx = -1; dx <= 1; dx++) {
                        if (dx == 0 && dz == 0) continue;
                        int nx = gx + dx;
                        if (nx < 0 || nx >= GRID_AXIS) continue;
                        int nIdx = nRow + nx;
                        if (NODE_IS_THROAT[nIdx]) {
                            throatNeighbors++;
                            rimSum += RAW_RIM_Y[nIdx];
                            rimWeight += 1.0F;
                        }
                    }
                }

                NODE_RIM_Y[idx] = rimSum / rimWeight;
                NODE_INTERIOR_WEIGHT[idx] = Mth.clamp(0.22F + 0.78F * (throatNeighbors / 7.0F), 0.22F, 1.0F);
            }
        }

        // 4. Propagate outward rim-spill cascade (up to 4 cells = ~15.2m over the Void Stone collar)
        int rad = 4;
        float maxSpillBlocks = SPILL_SPREAD_CELLS * CELL_STEP;
        for (int gz = 0; gz < GRID_AXIS; gz++) {
            int row = gz * GRID_AXIS;
            for (int gx = 0; gx < GRID_AXIS; gx++) {
                int idx = row + gx;
                int localSurfInt = RAW_SURF_Y[idx];
                if (localSurfInt == Integer.MIN_VALUE) {
                    continue;
                }
                if (NODE_IS_THROAT[idx]) {
                    NODE_SPILL_WEIGHT[idx] = NODE_THROAT_STRENGTH[idx];
                    NODE_SPILL_BASE_Y[idx] = NODE_RIM_Y[idx];
                    continue;
                }

                float bestDistBlocks = Float.MAX_VALUE;
                float bestThroatRimY = (float) localSurfInt;
                float bestThroatStr = 0.0F;
                float sumFlowX = 0.0F;
                float sumFlowZ = 0.0F;

                for (int dz = -rad; dz <= rad; dz++) {
                    int nz = gz + dz;
                    if (nz < 0 || nz >= GRID_AXIS) continue;
                    int nRow = nz * GRID_AXIS;
                    for (int dx = -rad; dx <= rad; dx++) {
                        int nx = gx + dx;
                        if (nx < 0 || nx >= GRID_AXIS) continue;
                        int nIdx = nRow + nx;
                        if (!NODE_IS_THROAT[nIdx]) continue;

                        float dBlocks = Mth.sqrt(dx * dx + dz * dz) * CELL_STEP;
                        if (dBlocks < maxSpillBlocks) {
                            float inv = 1.0F / Math.max(1.0F, dBlocks);
                            sumFlowX += (-dx) * inv;
                            sumFlowZ += (-dz) * inv;
                            if (dBlocks < bestDistBlocks) {
                                bestDistBlocks = dBlocks;
                                bestThroatRimY = NODE_RIM_Y[nIdx];
                                bestThroatStr = NODE_THROAT_STRENGTH[nIdx];
                            }
                        }
                    }
                }

                // Suppress spill onto tall cliff walls towering > 8m above the chasm lip
                if (bestDistBlocks < maxSpillBlocks && (localSurfInt - bestThroatRimY) <= 8.0F) {
                    float env = computeOutpourSpillEnvelope(bestDistBlocks, maxSpillBlocks);
                    NODE_SPILL_WEIGHT[idx] = env * bestThroatStr;
                    NODE_SPILL_BASE_Y[idx] = (float) localSurfInt;
                    float flowLen = Mth.sqrt(sumFlowX * sumFlowX + sumFlowZ * sumFlowZ);
                    if (flowLen > 0.001F) {
                        NODE_FLOW_X[idx] = sumFlowX / flowLen;
                        NODE_FLOW_Z[idx] = sumFlowZ / flowLen;
                    }
                }
            }
        }

        hasActiveOutpour = true;
    }

    private static boolean isVoidCrackedAlpine(Holder<Biome> holder) {
        if (holder == null) {
            return false;
        }
        if (holder.is(VOID_CRACKED_ALPINE_KEY)) {
            return true;
        }
        return holder.unwrapKey()
                .map(k -> "void_cracked_alpine".equals(k.location().getPath()))
                .orElse(false);
    }

    private static int mixCellHash(int a, int b) {
        int h = a * 0x27D4EB2D ^ b * 0x165667B1;
        h ^= (h >>> 15);
        h *= 0x85EBCA6B;
        h ^= (h >>> 13);
        return h;
    }

    private static float positiveFract(double value) {
        return (float) (value - Math.floor(value));
    }

    private static float wrapAngleRadians(double radians) {
        double twoPi = Math.PI * 2.0D;
        double wrapped = radians % twoPi;
        if (wrapped < 0.0D) {
            wrapped += twoPi;
        }
        return (float) wrapped;
    }
}
