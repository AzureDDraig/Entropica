package ddraig.net.entropica.client.worldgen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ddraig.net.entropica.config.EntropicaConfig;
import ddraig.net.entropica.worldgen.biome.BiomeAtmosphereProfile;
import ddraig.net.entropica.worldgen.biome.BiomeTransitionMath;
import ddraig.net.entropica.worldgen.biome.EntropicaBiomeAtmospheres;
import ddraig.net.entropica.worldgen.biome.LightningPeakStormField;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.lang.ref.WeakReference;

/**
 * Volumetric Thunderclouds v2 &amp; Synchronized Ground-Zap Lightning Renderer for {@code 3.24 Lightning Peak}.
 *
 * <p>Solves both spherical single-cell artifacts and short-range fog washout:</p>
 * <ul>
 *   <li><b>Connected Overhead Fog-2.0 Cloud-Bank Mesh (Zero Spheres)</b>: Uses a Dual-Ring world-snapped
 *       spatial quad grid ({@code 12m} Near/Mid mesh + {@code 24m} Far Horizon mesh) driven by
 *       {@link LightningPeakStormField#sampleCloudBankDensity(double, double, double)}. Clouds form wide,
 *       ragged, anisotropic storm ridges ({@code 4:1} to {@code 6:1} horizontal aspect) with flat dark
 *       condensation undersides ({@code #181D29}) and wind-sheared anvil overhangs separated by natural
 *       sky channels.</li>
 *   <li><b>{@code 384}-Block Fog-Exempt Distant Horizon Visibility</b>: Scans a {@code 33x33} ({@code 24m}
 *       step = {@code [-384..+384]} blocks) chunk-accelerated noise-biome sky grid and renders cloud strata
 *       &amp; 3D billowing side curtains through {@link BiomeRenderTypes#skyTexturedClouds(ResourceLocation)}
 *       ({@code writeDepth == false}, {@code cull == false}, no terrain {@code Fog} uniform) so brooding
 *       thunderheads crowning distant peaks remain bold and unmistakable from neighbouring biomes.</li>
 *   <li><b>Cloud-to-Cloud &amp; Synchronized {@code 5.5m}-Radius Cloud-to-Ground Strikes</b>: Jumps jagged
 *       bolts across sky channels between storm ridges and locks ground discharges onto
 *       {@link LightningPeakStormField#findSectorGroundTarget}, expanding a visible {@code 5.5m} ground-current
 *       shock ring on the exact tick the server zaps nearby players.</li>
 * </ul>
 */
public final class LightningPeakThundercloudRenderer {

    /** Maximum long-range horizon vista radius (in blocks) for overhead volumetric storm cloud banks. */
    public static final float MAX_CLOUD_VISTA_RADIUS = 384.0F;

    /** Priority score for a {@code Lightning Rod} or {@code Simurgh Wind Turbine}. */
    public static final int CONDUCTOR_PRIORITY_LIGHTNING_ROD =
            LightningPeakStormField.CONDUCTOR_PRIORITY_LIGHTNING_ROD;

    /** Priority score for an ungrounded player outdoors wearing Iron, Gold, or Chainmail armor. */
    public static final int CONDUCTOR_PRIORITY_UNGROUNDED_METAL_ARMOR =
            LightningPeakStormField.CONDUCTOR_PRIORITY_UNGROUNDED_METAL_ARMOR;

    /** Priority score for exposed raw copper bands, copper ore, metal blocks, or Aegis-Plated Stone. */
    public static final int CONDUCTOR_PRIORITY_COPPER_OR_METAL_SPIRE =
            LightningPeakStormField.CONDUCTOR_PRIORITY_COPPER_OR_METAL_SPIRE;

    /** Baseline fallback priority for bare rocky mountain peak ground when no metal conductor sits below. */
    public static final int CONDUCTOR_PRIORITY_ROCKY_PEAK_FALLBACK =
            LightningPeakStormField.CONDUCTOR_PRIORITY_ROCKY_PEAK_FALLBACK;

    private LightningPeakThundercloudRenderer() {}

    // =========================================================================
    // Pure Headless-Safe Conductor, Envelope & Cloud Math Helpers (Suite #34)
    // =========================================================================

    public static int scoreConductorBlock(BlockState state) {
        return LightningPeakStormField.scoreConductorBlock(state);
    }

    public static int getStrataCountForQuality(int qualityTier) {
        int q = Mth.clamp(qualityTier, 1, 3);
        return q == 1 ? 5 : (q == 2 ? 7 : 9);
    }

    public static int getCellCountForQuality(int qualityTier) {
        int q = Mth.clamp(qualityTier, 1, 3);
        return q == 1 ? 6 : (q == 2 ? 8 : 10);
    }

    /**
     * Long-range atmospheric horizon envelope keeping storm cloud banks at full {@code 1.0F} contrast
     * all the way out to {@code 70%} of {@code maxVistaRadius} ({@code ~268} blocks at {@code 384m})
     * before smoothly feathering to {@code 0.0F} at {@code maxVistaRadius}.
     */
    public static float computeDistantCloudEnvelope(float horizontalDist, float maxVistaRadius) {
        if (!Float.isFinite(horizontalDist) || !Float.isFinite(maxVistaRadius) || maxVistaRadius <= 16.0F) {
            return 0.0F;
        }
        if (horizontalDist >= maxVistaRadius) {
            return 0.0F;
        }
        float fadeStart = maxVistaRadius * 0.70F;
        if (horizontalDist <= fadeStart) {
            return 1.0F;
        }
        return 1.0F - BiomeTransitionMath.smoothstep(fadeStart, maxVistaRadius, horizontalDist);
    }

    public static float computeCloudInternalFlashStrength(float strikeProgress) {
        if (!Float.isFinite(strikeProgress) || strikeProgress <= 0.0F || strikeProgress >= 1.0F) {
            return 0.0F;
        }
        if (strikeProgress < 0.22F) {
            return 0.45F * BiomeTransitionMath.smoothstep(0.0F, 0.22F, strikeProgress);
        }
        if (strikeProgress < 0.32F) {
            return Mth.lerp((strikeProgress - 0.22F) / 0.10F, 0.45F, 1.0F);
        }
        return 1.0F - BiomeTransitionMath.smoothstep(0.32F, 1.0F, strikeProgress);
    }

    public static void renderThunderclouds(PoseStack poseStack, Matrix4f projOrModelView, Camera camera, float deltaTicks) {
        ClientImpl.render(poseStack, camera, deltaTicks);
    }

    // =========================================================================
    // Client-Only Zero-GC Connected Cloud-Bank Mesh & Lightning Batch Renderer
    // =========================================================================
    private static final class ClientImpl {
        private static final ResourceLocation WHITE_TEXTURE =
                ResourceLocation.withDefaultNamespace("textures/misc/white.png");
        private static final int FULL_LIGHT = 15728880;

        // 33x33 coarse sky biome & condensation-deck grid at 24m spacing -> [-384..+384] blocks (768x768m!)
        private static final int SKY_GRID_N = 33;
        private static final int SKY_GRID_STEP = 24;
        private static final float[] RAW_PRESENCE = new float[SKY_GRID_N * SKY_GRID_N];
        private static final float[] SMOOTH_PRESENCE = new float[SKY_GRID_N * SKY_GRID_N];
        private static final float[] RAW_BASE_Y = new float[SKY_GRID_N * SKY_GRID_N];
        private static final float[] SMOOTH_BASE_Y = new float[SKY_GRID_N * SKY_GRID_N];

        // Dual-LOD connected mesh dimensions:
        // Near/Mid mesh: 19x19 cells * 12m = [-108..+120] blocks (cross-fades across 88..108m)
        // Far Vista mesh: 33x33 cells * 24m = [-384..+408] blocks (active from 88m out to 384m!)
        private static final int NEAR_STEP = 12;
        private static final int NEAR_CELLS = 19;
        private static final int FAR_STEP = 24;
        private static final int FAR_CELLS = 33;
        private static final float CROSSFADE_START = 86.0F;
        private static final float CROSSFADE_END = 106.0F;

        private static final double[] ROT_COS = new double[9];
        private static final double[] ROT_SIN = new double[9];

        // Active flashing flash-centers per frame (up to 32 active cloud-to-cloud or ground strikes for Biome 44 supercells)
        private static final int MAX_ACTIVE_FLASHES = 32;
        private static final float[] FLASH_WX = new float[MAX_ACTIVE_FLASHES];
        private static final float[] FLASH_WZ = new float[MAX_ACTIVE_FLASHES];
        private static final float[] FLASH_STRENGTH = new float[MAX_ACTIVE_FLASHES];
        private static final boolean[] FLASH_AMBER = new boolean[MAX_ACTIVE_FLASHES];
        private static int activeFlashCount = 0;

        private static final BlockPos.MutableBlockPos SAMPLE_POS = new BlockPos.MutableBlockPos();
        private static WeakReference<Level> cachedLevelRef = null;
        private static long lastSkyGridTick = Long.MIN_VALUE;
        private static double skyOriginX = Double.NaN;
        private static double skyOriginZ = Double.NaN;
        private static BiomeAtmosphereProfile activeProfile = null;
        private static boolean activeSupercellPlains = false;
        private static float maxPresenceInGrid = 0.0F;

        static {
            float[] angles = { 0.00F, 1.12F, 2.35F, 3.68F, 4.91F, 0.58F, 1.84F, 3.09F, 4.33F };
            for (int i = 0; i < angles.length; i++) {
                ROT_COS[i] = Math.cos(angles[i]);
                ROT_SIN[i] = Math.sin(angles[i]);
            }
        }

        private static void render(PoseStack poseStack, Camera camera, float deltaTicks) {
            if (!EntropicaConfig.safeGetEnableBiomeVolumetricFog()) {
                return;
            }
            float mistMult = EntropicaConfig.safeGetBiomeVolumetricMistThicknessMultiplier();
            if (mistMult <= 0.01F) {
                return;
            }

            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.level == null || mc.player == null || poseStack == null) {
                return;
            }
            ClientLevel level = mc.level;
            Vec3 camPos = (camera != null && camera.isInitialized())
                    ? camera.getPosition()
                    : mc.player.getEyePosition(1.0F);
            double camX = camPos.x;
            double camY = camPos.y;
            double camZ = camPos.z;

            long gameTime = level.getGameTime();
            refreshSkyVistaGridIfNeeded(level, camX, camY, camZ, gameTime);
            BiomeAtmosphereProfile profile = activeProfile;
            if (profile == null || maxPresenceInGrid <= 0.02F) {
                return;
            }

            float partialTick = mc.getDeltaTracker() != null
                    ? Mth.clamp(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), 0.0F, 1.0F)
                    : Mth.clamp(deltaTicks, 0.0F, 1.0F);
            double worldTicks = gameTime + (double) partialTick;

            int quality = EntropicaConfig.safeGetBiomeVolumetricFogQuality();
            int nearStrata = getStrataCountForQuality(quality);
            int farStrata = 5;
            // Honour client render distance while guaranteeing long-range peak visibility up to 384 blocks!
            int renderChunks = mc.options != null ? Math.max(8, mc.options.getEffectiveRenderDistance()) : 16;
            float maxVista = Mth.clamp(renderChunks * 16.0F + 48.0F, 192.0F, MAX_CLOUD_VISTA_RADIUS);

            float shaderScale = ShaderModCompatBridge.getVolumetricMistShaderScale();
            float densityScale = profile.getThundercloudDensity() * shaderScale * Mth.clamp(mistMult, 0.65F, 1.50F)
                    * (activeSupercellPlains ? 1.18F : 1.0F);
            float cloudThickness = Math.max(16.0F, profile.getThundercloudThicknessBlocks()) * Mth.clamp(mistMult, 0.75F, 1.45F);

            boolean lightningEnabled = EntropicaConfig.safeGetEnableBiomeCloudLightning();
            float lightningMult = EntropicaConfig.safeGetBiomeCloudLightningMultiplier()
                    * ShaderModCompatBridge.getCloudLightningShaderScale();

            // Gather active lightning flashes across surrounding 48x48 storm sectors so internal cloud glow matches bolts!
            collectActiveSectorFlashes(level, camX, camZ, gameTime, partialTick, maxVista, lightningEnabled, lightningMult);

            float timeOfDay = level.getTimeOfDay(partialTick);
            float dayBright = Mth.clamp(Mth.cos(timeOfDay * ((float) Math.PI * 2.0F)) * 2.0F + 0.5F, 0.0F, 1.0F);

            int dayRgb = profile.getThundercloudDayRgb();
            int nightRgb = profile.getThundercloudNightRgb();
            float baseR = Mth.lerp(dayBright, ((nightRgb >> 16) & 0xFF) / 255.0F, ((dayRgb >> 16) & 0xFF) / 255.0F);
            float baseG = Mth.lerp(dayBright, ((nightRgb >> 8) & 0xFF) / 255.0F, ((dayRgb >> 8) & 0xFF) / 255.0F);
            float baseB = Mth.lerp(dayBright, (nightRgb & 0xFF) / 255.0F, (dayRgb & 0xFF) / 255.0F);

            int primRgb = profile.getThundercloudFlashPrimaryRgb();
            int secRgb = profile.getThundercloudFlashSecondaryRgb();
            float pr = ((primRgb >> 16) & 0xFF) / 255.0F;
            float pg = ((primRgb >> 8) & 0xFF) / 255.0F;
            float pb = (primRgb & 0xFF) / 255.0F;
            float sr = ((secRgb >> 16) & 0xFF) / 255.0F;
            float sg = ((secRgb >> 8) & 0xFF) / 255.0F;
            float sb = (secRgb & 0xFF) / 255.0F;

            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
            int overlay = OverlayTexture.NO_OVERLAY;
            boolean shaderActive = ShaderModCompatBridge.isShaderPackActive();
            RenderType cloudNoiseType = BiomeRenderTypes.skyTexturedClouds(BiomeVolumetricFogRenderer.MIST_NOISE_TEXTURE);
            RenderType cloudCurtainType = BiomeRenderTypes.skyTexturedClouds(BiomeVolumetricFogRenderer.MIST_CURTAIN_TEXTURE);

            poseStack.pushPose();
            Matrix4f mat = poseStack.last().pose();

            // -----------------------------------------------------------------
            // BATCH 1: Connected Flat-Base / Sheared-Anvil Cloud Strata (Near 12m + Far 24m)
            // -----------------------------------------------------------------
            VertexConsumer strataVc = bufferSource.getBuffer(cloudNoiseType);
            // Draw Far Horizon Ring first (86m .. maxVista), then Near Ring (0 .. 106m) back-to-front
            emitConnectedGridStrata(
                    mat, strataVc, overlay, shaderActive, camX, camY, camZ,
                    FAR_STEP, FAR_CELLS, farStrata, true, maxVista,
                    worldTicks, cloudThickness, densityScale,
                    baseR, baseG, baseB, pr, pg, pb, sr, sg, sb);
            emitConnectedGridStrata(
                    mat, strataVc, overlay, shaderActive, camX, camY, camZ,
                    NEAR_STEP, NEAR_CELLS, nearStrata, false, maxVista,
                    worldTicks, cloudThickness, densityScale,
                    baseR, baseG, baseB, pr, pg, pb, sr, sg, sb);
            bufferSource.endBatch(cloudNoiseType);

            // -----------------------------------------------------------------
            // BATCH 2: 3D Billowing Cloud-Bank Curtains (Strong Side Profile up to 384m!)
            // -----------------------------------------------------------------
            VertexConsumer curtainVc = bufferSource.getBuffer(cloudCurtainType);
            emitCloudBankCurtains(
                    mat, curtainVc, overlay, shaderActive, camX, camY, camZ,
                    FAR_STEP, FAR_CELLS, true, maxVista,
                    worldTicks, cloudThickness, densityScale,
                    baseR, baseG, baseB, pr, pg, pb, sr, sg, sb);
            emitCloudBankCurtains(
                    mat, curtainVc, overlay, shaderActive, camX, camY, camZ,
                    NEAR_STEP, NEAR_CELLS, false, maxVista,
                    worldTicks, cloudThickness, densityScale,
                    baseR, baseG, baseB, pr, pg, pb, sr, sg, sb);
            bufferSource.endBatch(cloudCurtainType);

            // -----------------------------------------------------------------
            // BATCH 3: Cloud-to-Cloud Arcs & Synchronized 5.5m-Radius Ground Bolts
            // -----------------------------------------------------------------
            if (lightningEnabled && lightningMult > 0.01F) {
                RenderType boltType = BiomeRenderTypes.skyPhenomenaEmissive(WHITE_TEXTURE);
                VertexConsumer boltVc = bufferSource.getBuffer(boltType);
                boolean emitted = emitSectorBoltsAndGroundRings(
                        level, mat, boltVc, overlay, shaderActive,
                        camX, camY, camZ, gameTime, partialTick, worldTicks,
                        maxVista, cloudThickness, Mth.clamp(lightningMult, 0.0F, 1.5F),
                        pr, pg, pb, sr, sg, sb);
                if (emitted) {
                    bufferSource.endBatch(boltType);
                }
            }

            poseStack.popPose();
        }

        private static void emitConnectedGridStrata(
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                boolean entityVertexFormat,
                double camX, double camY, double camZ,
                int cellStep, int gridCells, int strataCount,
                boolean farRing, float maxVista,
                double worldTicks, float cloudThickness, float densityScale,
                float baseR, float baseG, float baseB,
                float pr, float pg, float pb,
                float sr, float sg, float sb) {
            int half = gridCells / 2;
            double snapX = Math.floor(camX / cellStep) * cellStep;
            double snapZ = Math.floor(camZ / cellStep) * cellStep;

            float perLayerOpacity = (farRing ? 0.44F : 0.36F * (7.0F / strataCount)) * densityScale;
            if (perLayerOpacity <= 0.004F) {
                return;
            }

            // Render strata from top/furthest vertically toward camera plane for clean alpha compositing
            for (int s = 0; s < strataCount; s++) {
                float sFrac = strataCount <= 1 ? 0.5F : (float) s / (float) (strataCount - 1);
                // Wind-sheared anvil overhang: upper strata (sFrac > 0.50) shear downwind (+18m X, +8m Z),
                // creating genuine 5:1 cumulonimbus anvil shelves rather than symmetric stacks!
                float anvilCurve = sFrac > 0.48F ? Mth.square((sFrac - 0.48F) / 0.52F) : 0.0F;
                double shearX = anvilCurve * 18.0D;
                double shearZ = anvilCurve * 8.0D;
                // Flat condensation base (high density right at sFrac=0.05..0.35) + wide anvil shelf at top!
                float verticalProfile = sFrac < 0.14F
                        ? Mth.lerp(sFrac / 0.14F, 0.72F, 1.0F)
                        : (1.0F - 0.22F * sFrac + 0.18F * anvilCurve);

                // Dark brooding storm belly (#181D29 at sFrac=0) -> olive-slate anvil crown (sFrac=1)
                float shade = 0.42F + 0.72F * sFrac;
                double rotC = ROT_COS[s % ROT_COS.length];
                double rotS = ROT_SIN[s % ROT_SIN.length];
                double uvScale = (farRing ? 0.019D : 0.024D) + (s % 3) * 0.004D;
                double scrollU = (worldTicks * 0.0014D * ((s & 1) == 0 ? 1.0D : -0.75D)) % 1.0D;
                double scrollV = (worldTicks * 0.0010D + s * 0.17D) % 1.0D;

                for (int gz = 0; gz < gridCells - 1; gz++) {
                    double wz0 = snapZ + (gz - half) * cellStep;
                    double wz1 = wz0 + cellStep;
                    double midZ = 0.5D * (wz0 + wz1) + shearZ;

                    for (int gx = 0; gx < gridCells - 1; gx++) {
                        double wx0 = snapX + (gx - half) * cellStep;
                        double wx1 = wx0 + cellStep;
                        double midX = 0.5D * (wx0 + wx1) + shearX;

                        float dxMid = (float) (midX - camX);
                        float dzMid = (float) (midZ - camZ);
                        float hDist = Mth.sqrt(dxMid * dxMid + dzMid * dzMid);
                        if (farRing) {
                            if (hDist < CROSSFADE_START - cellStep || hDist > maxVista + cellStep) {
                                continue;
                            }
                        } else if (hDist > CROSSFADE_END + cellStep) {
                            continue;
                        }

                        // Evaluate exact shared corner weights so adjacent quads join with ZERO seams!
                        float w00 = evalCornerAlpha(wx0, wz0, shearX, shearZ, camX, camZ, farRing, maxVista, worldTicks, anvilCurve);
                        float w10 = evalCornerAlpha(wx1, wz0, shearX, shearZ, camX, camZ, farRing, maxVista, worldTicks, anvilCurve);
                        float w11 = evalCornerAlpha(wx1, wz1, shearX, shearZ, camX, camZ, farRing, maxVista, worldTicks, anvilCurve);
                        float w01 = evalCornerAlpha(wx0, wz1, shearX, shearZ, camX, camZ, farRing, maxVista, worldTicks, anvilCurve);
                        if (w00 <= 0.004F && w10 <= 0.004F && w11 <= 0.004F && w01 <= 0.004F) {
                            continue;
                        }

                        // Flat condensation deck altitude (slight natural turret swell only near sFrac=1!)
                        float y00 = evalStratumWorldY(wx0, wz0, sFrac, cloudThickness, (float) camY) - (float) camY;
                        float y10 = evalStratumWorldY(wx1, wz0, sFrac, cloudThickness, (float) camY) - (float) camY;
                        float y11 = evalStratumWorldY(wx1, wz1, sFrac, cloudThickness, (float) camY) - (float) camY;
                        float y01 = evalStratumWorldY(wx0, wz1, sFrac, cloudThickness, (float) camY) - (float) camY;

                        float avgY = 0.25F * (y00 + y10 + y11 + y01);
                        float grazing = hDist > 2.0F
                                ? Mth.clamp((Math.abs(avgY) / hDist) / 0.09F, 0.32F, 1.0F)
                                : 1.0F;
                        float layerScale = Mth.clamp(perLayerOpacity * verticalProfile * grazing, 0.0F, 0.88F);

                        float a00 = Mth.clamp(w00 * layerScale, 0.0F, 0.90F);
                        float a10 = Mth.clamp(w10 * layerScale, 0.0F, 0.90F);
                        float a11 = Mth.clamp(w11 * layerScale, 0.0F, 0.90F);
                        float a01 = Mth.clamp(w01 * layerScale, 0.0F, 0.90F);

                        // Sample internal lightning illumination at cell center
                        float flashAmt = sampleLocalFlash((float) midX, (float) midZ);
                        boolean useAmber = sampleLocalFlashAmber((float) midX, (float) midZ);
                        float fr = useAmber ? sr : pr;
                        float fg = useAmber ? sg : pg;
                        float fb = useAmber ? sb : pb;
                        float fCore = flashAmt * (1.0F - 0.45F * Math.abs(sFrac - 0.35F));

                        float cr = Mth.clamp(baseR * shade + fr * fCore * 0.92F, 0.0F, 1.0F);
                        float cg = Mth.clamp(baseG * shade + fg * fCore * 0.95F, 0.0F, 1.0F);
                        float cb = Mth.clamp(baseB * shade + fb * fCore * 0.98F, 0.0F, 1.0F);

                        float rx0 = (float) (wx0 + shearX - camX);
                        float rx1 = (float) (wx1 + shearX - camX);
                        float rz0 = (float) (wz0 + shearZ - camZ);
                        float rz1 = (float) (wz1 + shearZ - camZ);

                        float u00 = (float) ((wx0 * rotC - wz0 * rotS) * uvScale + scrollU);
                        float v00 = (float) ((wx0 * rotS + wz0 * rotC) * uvScale + scrollV);
                        float u10 = (float) ((wx1 * rotC - wz0 * rotS) * uvScale + scrollU);
                        float v10 = (float) ((wx1 * rotS + wz0 * rotC) * uvScale + scrollV);
                        float u11 = (float) ((wx1 * rotC - wz1 * rotS) * uvScale + scrollU);
                        float v11 = (float) ((wx1 * rotS + wz1 * rotC) * uvScale + scrollV);
                        float u01 = (float) ((wx0 * rotC - wz1 * rotS) * uvScale + scrollU);
                        float v01 = (float) ((wx0 * rotS + wz1 * rotC) * uvScale + scrollV);

                        cloudVertex(mat, vc, overlay, entityVertexFormat, rx0, y00, rz0, cr, cg, cb, a00, u00, v00);
                        cloudVertex(mat, vc, overlay, entityVertexFormat, rx1, y10, rz0, cr, cg, cb, a10, u10, v10);
                        cloudVertex(mat, vc, overlay, entityVertexFormat, rx1, y11, rz1, cr, cg, cb, a11, u11, v11);
                        cloudVertex(mat, vc, overlay, entityVertexFormat, rx0, y01, rz1, cr, cg, cb, a01, u01, v01);
                    }
                }
            }
        }

        private static void emitCloudBankCurtains(
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                boolean entityVertexFormat,
                double camX, double camY, double camZ,
                int cellStep, int gridCells,
                boolean farRing, float maxVista,
                double worldTicks, float cloudThickness, float densityScale,
                float baseR, float baseG, float baseB,
                float pr, float pg, float pb,
                float sr, float sg, float sb) {
            int half = gridCells / 2;
            double snapX = Math.floor(camX / cellStep) * cellStep;
            double snapZ = Math.floor(camZ / cellStep) * cellStep;
            float uScroll = (float) ((worldTicks * 0.0018D) % 1.0D);

            for (int gz = 0; gz < gridCells - 1; gz++) {
                double wz = snapZ + (gz - half + 0.5D) * cellStep;
                for (int gx = 0; gx < gridCells - 1; gx++) {
                    double wx = snapX + (gx - half + 0.5D) * cellStep;
                    float dx = (float) (wx - camX);
                    float dz = (float) (wz - camZ);
                    float hDist = Mth.sqrt(dx * dx + dz * dz);

                    if (farRing) {
                        if (hDist < CROSSFADE_START || hDist > maxVista) {
                            continue;
                        }
                    } else if (hDist > CROSSFADE_END || hDist < 4.0F) {
                        continue;
                    }

                    float w = evalCornerAlpha(wx, wz, 6.0D, 3.0D, camX, camZ, farRing, maxVista, worldTicks, 0.25F);
                    if (w <= 0.14F) {
                        continue;
                    }

                    float yBase = evalStratumWorldY(wx, wz, 0.0F, cloudThickness, (float) camY) - (float) camY;
                    float yTop = yBase + cloudThickness * (1.05F + 0.22F * w);
                    // Side-profile boost so when viewing peaks from 200..384m away, curtains form thick 3D cloud walls!
                    float sideBoost = hDist > 8.0F
                            ? Mth.lerp(Mth.clamp(Math.abs(yBase) / hDist, 0.0F, 1.0F), 1.15F, 0.55F)
                            : 0.55F;
                    float alpha = Mth.clamp((farRing ? 0.56F : 0.42F) * densityScale * w * sideBoost, 0.0F, 0.86F);
                    if (alpha <= 0.005F) {
                        continue;
                    }

                    float flashAmt = sampleLocalFlash((float) wx, (float) wz);
                    boolean useAmber = sampleLocalFlashAmber((float) wx, (float) wz);
                    float fr = useAmber ? sr : pr;
                    float fg = useAmber ? sg : pg;
                    float fb = useAmber ? sb : pb;

                    float topR = Mth.clamp(baseR * 1.12F + fr * flashAmt * 0.55F, 0.0F, 1.0F);
                    float topG = Mth.clamp(baseG * 1.12F + fg * flashAmt * 0.58F, 0.0F, 1.0F);
                    float topB = Mth.clamp(baseB * 1.12F + fb * flashAmt * 0.62F, 0.0F, 1.0F);
                    float botR = Mth.clamp(baseR * 0.45F + fr * flashAmt * 0.90F, 0.0F, 1.0F);
                    float botG = Mth.clamp(baseG * 0.45F + fg * flashAmt * 0.93F, 0.0F, 1.0F);
                    float botB = Mth.clamp(baseB * 0.45F + fb * flashAmt * 0.96F, 0.0F, 1.0F);

                    // Staggered elongated world-hashed curtain chords (2.2x cellStep wide along wind ridge!)
                    int cellHash = LightningPeakStormField.hashInt(((int) Math.floor(wx) * 73856093) ^ ((int) Math.floor(wz) * 19349663));
                    double ang = 0.42D + ((cellHash & 255) / 255.0D - 0.5D) * 0.95D;
                    float halfSpan = cellStep * 0.92F;
                    float dirX = (float) Math.cos(ang) * halfSpan;
                    float dirZ = (float) Math.sin(ang) * halfSpan;

                    // Segment 1 & 2 feathered to alpha = 0 at outer tips so curtains never show hard vertical edges!
                    emitCurtainQuad(mat, vc, overlay, entityVertexFormat,
                            dx - dirX, dz - dirZ, 0.0F, uScroll,
                            dx, dz, alpha, uScroll + 0.5F,
                            yBase, yTop, topR, topG, topB, botR, botG, botB);
                    emitCurtainQuad(mat, vc, overlay, entityVertexFormat,
                            dx, dz, alpha, uScroll + 0.5F,
                            dx + dirX, dz + dirZ, 0.0F, uScroll + 1.0F,
                            yBase, yTop, topR, topG, topB, botR, botG, botB);
                }
            }
        }

        private static float evalCornerAlpha(
                double wx, double wz, double shearX, double shearZ,
                double camX, double camZ,
                boolean farRing, float maxVista,
                double worldTicks, float anvilSpread) {
            float presence = sampleSkyPresence(wx, wz);
            if (presence <= 0.01F) {
                return 0.0F;
            }
            float dx = (float) (wx + shearX - camX);
            float dz = (float) (wz + shearZ - camZ);
            float hDist = Mth.sqrt(dx * dx + dz * dz);

            float ringWeight;
            if (farRing) {
                if (hDist <= CROSSFADE_START || hDist >= maxVista) {
                    return 0.0F;
                }
                float fadeIn = hDist < CROSSFADE_END
                        ? BiomeTransitionMath.smoothstep(CROSSFADE_START, CROSSFADE_END, hDist)
                        : 1.0F;
                ringWeight = fadeIn * computeDistantCloudEnvelope(hDist, maxVista);
            } else {
                if (hDist >= CROSSFADE_END) {
                    return 0.0F;
                }
                ringWeight = hDist > CROSSFADE_START
                        ? (1.0F - BiomeTransitionMath.smoothstep(CROSSFADE_START, CROSSFADE_END, hDist))
                        : 1.0F;
            }
            if (ringWeight <= 0.005F) {
                return 0.0F;
            }

            // Sample anisotropic storm-ridge FBM (widening slightly in upper anvil layer, and heavily thickened on Storm-Swept Plains!)
            float bank = LightningPeakStormField.sampleCloudBankDensity(wx, wz, worldTicks, activeSupercellPlains);
            if (anvilSpread > 0.02F) {
                float downwindBank = LightningPeakStormField.sampleCloudBankDensity(wx - 14.0D, wz - 6.0D, worldTicks, activeSupercellPlains);
                bank = Math.max(bank, downwindBank * (0.55F + 0.45F * anvilSpread));
            }
            return presence * ringWeight * bank;
        }

        private static float evalStratumWorldY(double wx, double wz, float sFrac, float thickness, float fallbackCamY) {
            float flatBase = sampleSkyBaseY(wx, wz, fallbackCamY + 26.0F);
            // Keep base strictly flat; allow subtle cumulonimbus turret undulation only near top (sFrac > 0.65)
            float topSwell = sFrac > 0.65F
                    ? (float) (Math.sin(wx * 0.035D + wz * 0.025D) * 3.2D * ((sFrac - 0.65F) / 0.35F))
                    : 0.0F;
            return flatBase + sFrac * thickness + topSwell;
        }

        private static void collectActiveSectorFlashes(
                ClientLevel level,
                double camX, double camZ,
                long gameTime, float partialTick,
                float maxVista, boolean lightningEnabled, float lightningMult) {
            activeFlashCount = 0;
            if (!lightningEnabled || lightningMult <= 0.01F) {
                return;
            }
            boolean thundering = level.isThundering();
            int camSecX = Math.floorDiv(Mth.floor(camX), LightningPeakStormField.STORM_SECTOR_SIZE);
            int camSecZ = Math.floorDiv(Mth.floor(camZ), LightningPeakStormField.STORM_SECTOR_SIZE);
            int secRad = Math.min(7, Mth.ceil(maxVista / LightningPeakStormField.STORM_SECTOR_SIZE));

            for (int dz = -secRad; dz <= secRad && activeFlashCount < MAX_ACTIVE_FLASHES; dz++) {
                for (int dx = -secRad; dx <= secRad && activeFlashCount < MAX_ACTIVE_FLASHES; dx++) {
                    int secX = camSecX + dx;
                    int secZ = camSecZ + dz;
                    float wx = secX * LightningPeakStormField.STORM_SECTOR_SIZE + 24.0F;
                    float wz = secZ * LightningPeakStormField.STORM_SECTOR_SIZE + 24.0F;
                    float presence = sampleSkyPresence(wx, wz);
                    if (presence <= 0.15F) {
                        continue;
                    }
                    boolean hyperSteppe = LightningPeakStormField.isHyperActiveSteppeAt(
                            level, Mth.floor(wx), level.getSeaLevel() + 16, Mth.floor(wz));
                    boolean supercell = LightningPeakStormField.isSupercellStormPlainsAt(
                            level, Mth.floor(wx), level.getSeaLevel() + 12, Mth.floor(wz))
                            || (activeSupercellPlains && presence > 0.50F);
                    long period = LightningPeakStormField.getSectorPeriodTicks(secX, secZ, thundering, hyperSteppe, supercell);
                    long phase = LightningPeakStormField.getSectorPhaseTicks(secX, secZ, period);
                    long shifted = gameTime + phase;
                    long cycTick = Math.floorMod(shifted, period);
                    if (cycTick >= LightningPeakStormField.STRIKE_WINDOW_TICKS) {
                        continue;
                    }
                    long strikeIdx = Math.floorDiv(shifted, period);
                    float prog = ((float) cycTick + partialTick) / (float) LightningPeakStormField.STRIKE_WINDOW_TICKS;
                    float str = computeCloudInternalFlashStrength(prog) * Mth.clamp(lightningMult, 0.0F, 1.5F);
                    if (str <= 0.02F) {
                        continue;
                    }
                    int seed = LightningPeakStormField.computeStrikeSeed(secX, secZ, strikeIdx);
                    int slot = activeFlashCount++;
                    FLASH_WX[slot] = wx;
                    FLASH_WZ[slot] = wz;
                    FLASH_STRENGTH[slot] = str;
                    FLASH_AMBER[slot] = (seed & 3) == 0;
                }
            }
        }

        private static float sampleLocalFlash(float wx, float wz) {
            float total = 0.0F;
            for (int i = 0; i < activeFlashCount; i++) {
                float dx = wx - FLASH_WX[i];
                float dz = wz - FLASH_WZ[i];
                float d2 = dx * dx + dz * dz;
                if (d2 < 52.0F * 52.0F) {
                    float falloff = 1.0F - (d2 / (52.0F * 52.0F));
                    total = Math.max(total, FLASH_STRENGTH[i] * falloff * falloff);
                }
            }
            return total;
        }

        private static boolean sampleLocalFlashAmber(float wx, float wz) {
            float bestD2 = Float.MAX_VALUE;
            boolean amber = false;
            for (int i = 0; i < activeFlashCount; i++) {
                float dx = wx - FLASH_WX[i];
                float dz = wz - FLASH_WZ[i];
                float d2 = dx * dx + dz * dz;
                if (d2 < bestD2) {
                    bestD2 = d2;
                    amber = FLASH_AMBER[i];
                }
            }
            return amber;
        }

        private static boolean emitSectorBoltsAndGroundRings(
                ClientLevel level,
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                boolean entityVertexFormat,
                double camX, double camY, double camZ,
                long gameTime, float partialTick, double worldTicks,
                float maxVista, float cloudThickness, float lightningScale,
                float pr, float pg, float pb,
                float sr, float sg, float sb) {
            boolean emitted = false;
            boolean thundering = level.isThundering();
            int camSecX = Math.floorDiv(Mth.floor(camX), LightningPeakStormField.STORM_SECTOR_SIZE);
            int camSecZ = Math.floorDiv(Mth.floor(camZ), LightningPeakStormField.STORM_SECTOR_SIZE);
            int secRad = Math.min(7, Mth.ceil(maxVista / LightningPeakStormField.STORM_SECTOR_SIZE));

            for (int dz = -secRad; dz <= secRad; dz++) {
                for (int dx = -secRad; dx <= secRad; dx++) {
                    int secX = camSecX + dx;
                    int secZ = camSecZ + dz;
                    float wx = secX * LightningPeakStormField.STORM_SECTOR_SIZE + 24.0F;
                    float wz = secZ * LightningPeakStormField.STORM_SECTOR_SIZE + 24.0F;
                    float hDist = Mth.sqrt((float) ((wx - camX) * (wx - camX) + (wz - camZ) * (wz - camZ)));
                    if (hDist >= maxVista) {
                        continue;
                    }
                    float presence = sampleSkyPresence(wx, wz);
                    if (presence <= 0.20F) {
                        continue;
                    }

                    boolean hyperSteppe = LightningPeakStormField.isHyperActiveSteppeAt(
                            level, Mth.floor(wx), level.getSeaLevel() + 16, Mth.floor(wz));
                    boolean supercell = LightningPeakStormField.isSupercellStormPlainsAt(
                            level, Mth.floor(wx), level.getSeaLevel() + 12, Mth.floor(wz))
                            || (activeSupercellPlains && presence > 0.50F);
                    long period = LightningPeakStormField.getSectorPeriodTicks(secX, secZ, thundering, hyperSteppe, supercell);
                    long phase = LightningPeakStormField.getSectorPhaseTicks(secX, secZ, period);
                    long shifted = gameTime + phase;
                    long cycTick = Math.floorMod(shifted, period);
                    if (cycTick >= LightningPeakStormField.STRIKE_WINDOW_TICKS) {
                        continue;
                    }
                    long strikeIdx = Math.floorDiv(shifted, period);
                    float prog = ((float) cycTick + partialTick) / (float) LightningPeakStormField.STRIKE_WINDOW_TICKS;
                    int seed = LightningPeakStormField.computeStrikeSeed(secX, secZ, strikeIdx);
                    boolean useAmber = (seed & 3) == 0;
                    float br = useAmber ? sr : pr;
                    float bg = useAmber ? sg : pg;
                    float bb = useAmber ? sb : pb;

                    float envAlpha = computeDistantCloudEnvelope(hDist, maxVista) * presence * lightningScale;
                    if (envAlpha <= 0.02F) {
                        continue;
                    }

                    // Storm-Swept Plains & Static Steppe discharge ground strikes on EVERY sector cycle!
                    boolean tryGround = (supercell || hyperSteppe || ((strikeIdx + secX + secZ) & 1L) == 0L)
                            && hDist < (supercell ? 236.0F : 192.0F);
                    BlockPos groundTarget = tryGround
                            ? LightningPeakStormField.findSectorGroundTarget(level, secX, secZ, strikeIdx, level.players())
                            : null;

                    float startWx = wx + (float) (LightningPeakStormField.hashSigned(seed + 5) * 10.0D);
                    float startWz = wz + (float) (LightningPeakStormField.hashSigned(seed + 13) * 10.0D);
                    float cloudBaseY = sampleSkyBaseY(startWx, startWz, (float) camY + 26.0F);

                    if (groundTarget != null) {
                        float sx = (float) (startWx - camX);
                        float sy = (float) (cloudBaseY + 2.0F - camY);
                        float sz = (float) (startWz - camZ);
                        float tx = (float) (groundTarget.getX() + 0.5D - camX);
                        float ty = (float) (groundTarget.getY() + 1.0D - camY);
                        float tz = (float) (groundTarget.getZ() + 0.5D - camZ);

                        if (sy - ty > 5.0F) {
                            emitJaggedBolt3D(mat, vc, overlay, entityVertexFormat, sx, sy, sz, tx, ty, tz, prog, envAlpha, seed, true, br, bg, bb);
                            // Render visible 5.5-block Ground-Current Zap Ring on return stroke!
                            if (prog >= 0.22F) {
                                emitGroundZapShockRing(mat, vc, overlay, entityVertexFormat, tx, ty + 0.12F, tz, prog, envAlpha, br, bg, bb);
                            }
                            emitted = true;
                        }
                        // On Storm-Swept Plains supercells, also ripple simultaneous spider/sheet lightning across the cloud belly!
                        if (supercell && (seed & 1) == 0) {
                            double jumpAng = LightningPeakStormField.hash01(seed + 53) * Math.PI * 2.0D;
                            float jumpDist = 48.0F + (float) (LightningPeakStormField.hash01(seed + 67) * 44.0D);
                            float endWx = startWx + (float) Math.cos(jumpAng) * jumpDist;
                            float endWz = startWz + (float) Math.sin(jumpAng) * jumpDist;
                            if (sampleSkyPresence(endWx, endWz) > 0.12F) {
                                float endBaseY = sampleSkyBaseY(endWx, endWz, cloudBaseY);
                                emitJaggedBolt3D(mat, vc, overlay, entityVertexFormat,
                                        sx, (float) (cloudBaseY + cloudThickness * 0.28F - camY), sz,
                                        (float) (endWx - camX), (float) (endBaseY + cloudThickness * 0.38F - camY), (float) (endWz - camZ),
                                        prog, envAlpha * 0.88F, seed ^ 0x3B9A, false, sr, sg, sb);
                                emitted = true;
                            }
                        }
                    } else {
                        // Cloud-to-Cloud arc jumping across the sky channel to a neighbouring storm bank (42..86m)!
                        double jumpAng = LightningPeakStormField.hash01(seed + 29) * Math.PI * 2.0D;
                        float jumpDist = 44.0F + (float) (LightningPeakStormField.hash01(seed + 41) * 40.0D);
                        float endWx = startWx + (float) Math.cos(jumpAng) * jumpDist;
                        float endWz = startWz + (float) Math.sin(jumpAng) * jumpDist;
                        if (sampleSkyPresence(endWx, endWz) > 0.12F) {
                            float endBaseY = sampleSkyBaseY(endWx, endWz, cloudBaseY);
                            float sx = (float) (startWx - camX);
                            float sy = (float) (cloudBaseY + cloudThickness * 0.36F - camY);
                            float sz = (float) (startWz - camZ);
                            float tx = (float) (endWx - camX);
                            float ty = (float) (endBaseY + cloudThickness * 0.42F - camY);
                            float tz = (float) (endWz - camZ);
                            emitJaggedBolt3D(mat, vc, overlay, entityVertexFormat, sx, sy, sz, tx, ty, tz, prog, envAlpha, seed, false, br, bg, bb);
                            emitted = true;
                        }
                    }
                }
            }
            return emitted;
        }

        private static void emitGroundZapShockRing(
                Matrix4f mat, VertexConsumer vc, int overlay, boolean entityVertexFormat,
                float tx, float ty, float tz,
                float strikeProgress, float baseAlpha,
                float pr, float pg, float pb) {
            float t = Mth.clamp((strikeProgress - 0.22F) / 0.78F, 0.0F, 1.0F);
            float ringRad = (float) LightningPeakStormField.GROUND_STRIKE_ZAP_RADIUS * Mth.lerp(Mth.sqrt(t), 0.25F, 1.0F);
            float alpha = baseAlpha * (1.0F - BiomeTransitionMath.smoothstep(0.15F, 1.0F, t)) * 0.85F;
            if (alpha <= 0.015F) {
                return;
            }
            int segs = 12;
            for (int i = 0; i < segs; i++) {
                double a0 = i * (Math.PI * 2.0D / segs);
                double a1 = (i + 1) * (Math.PI * 2.0D / segs);
                float x0 = tx + (float) Math.cos(a0) * ringRad;
                float z0 = tz + (float) Math.sin(a0) * ringRad;
                float x1 = tx + (float) Math.cos(a1) * ringRad;
                float z1 = tz + (float) Math.sin(a1) * ringRad;
                emitCrossedBoltSegment(mat, vc, overlay, entityVertexFormat, x0, ty, z0, x1, ty, z1, 0.20F,
                        Mth.lerp(0.55F, pr, 1.0F), Mth.lerp(0.55F, pg, 1.0F), Mth.lerp(0.55F, pb, 1.0F), alpha);
            }
        }

        private static void emitJaggedBolt3D(
                Matrix4f mat,
                VertexConsumer vc,
                int overlay,
                boolean entityVertexFormat,
                float ax, float ay, float az,
                float bx, float by, float bz,
                float strikeProgress,
                float baseAlpha,
                int boltSeed,
                boolean groundStrike,
                float pr, float pg, float pb) {
            float leaderFront = Mth.clamp(strikeProgress / 0.23F, 0.0F, 1.0F);
            float returnEnv = strikeProgress < 0.22F
                    ? 0.0F
                    : (1.0F - BiomeTransitionMath.smoothstep(0.26F, 1.0F, strikeProgress));

            float dx = bx - ax;
            float dy = by - ay;
            float dz = bz - az;
            float span = Mth.sqrt(dx * dx + dy * dy + dz * dz);
            if (span < 2.0F) {
                return;
            }

            float invH = 1.0F / Math.max(0.001F, Mth.sqrt(dx * dx + dz * dz));
            float perp1X = -dz * invH;
            float perp1Z = dx * invH;
            if (Math.abs(dx) < 0.05F && Math.abs(dz) < 0.05F) {
                perp1X = 1.0F;
                perp1Z = 0.0F;
            }

            int segs = groundStrike ? 16 : 14;
            float jagAmp = Mth.clamp(span * 0.068F, 1.4F, 5.2F);
            float prevX = ax, prevY = ay, prevZ = az;

            for (int s = 1; s <= segs; s++) {
                float uPrev = (s - 1) / (float) segs;
                float uCur = s / (float) segs;
                if (uPrev >= leaderFront) {
                    break;
                }

                float pin = 4.0F * uCur * (1.0F - uCur);
                float j1 = (s == segs) ? 0.0F : (float) (LightningPeakStormField.hashSigned(boltSeed + s * 13) * jagAmp * (0.25F + 0.75F * pin));
                float j2 = (s == segs) ? 0.0F : (float) (LightningPeakStormField.hashSigned(boltSeed + s * 29 + 7) * jagAmp * 0.55F * pin);

                float curX = Mth.lerp(uCur, ax, bx) + perp1X * j1;
                float curY = Mth.lerp(uCur, ay, by) + (groundStrike ? 0.0F : j2);
                float curZ = Mth.lerp(uCur, az, bz) + perp1Z * j1 + (groundStrike ? j2 : 0.0F);

                float segFrac = Mth.clamp((leaderFront - uPrev) / (uCur - uPrev), 0.0F, 1.0F);
                float ex = Mth.lerp(segFrac, prevX, curX);
                float ey = Mth.lerp(segFrac, prevY, curY);
                float ez = Mth.lerp(segFrac, prevZ, curZ);

                if (strikeProgress < 0.23F) {
                    float a = Mth.clamp(baseAlpha * 0.68F, 0.0F, 1.0F);
                    emitCrossedBoltSegment(mat, vc, overlay, entityVertexFormat, prevX, prevY, prevZ, ex, ey, ez, 0.32F, pr, pg, pb, a);
                } else {
                    float a = Mth.clamp(baseAlpha * returnEnv, 0.0F, 1.0F);
                    if (a > 0.01F) {
                        emitCrossedBoltSegment(mat, vc, overlay, entityVertexFormat, prevX, prevY, prevZ, ex, ey, ez, 1.15F, pr, pg, pb, a * 0.38F);
                        emitCrossedBoltSegment(mat, vc, overlay, entityVertexFormat, prevX, prevY, prevZ, ex, ey, ez, 0.34F,
                                Mth.lerp(0.78F, pr, 1.0F), Mth.lerp(0.78F, pg, 1.0F), Mth.lerp(0.78F, pb, 1.0F), a);
                    }
                }

                if ((s == 5 || s == 10) && leaderFront > uCur + 0.08F && returnEnv > 0.15F) {
                    float side = (s == 5) ? 1.0F : -1.0F;
                    float fx = curX + dx * 0.16F + perp1X * side * jagAmp * 1.4F;
                    float fy = curY + dy * 0.18F - (groundStrike ? 1.6F : 0.6F);
                    float fz = curZ + dz * 0.16F + perp1Z * side * jagAmp * 1.4F;
                    emitCrossedBoltSegment(mat, vc, overlay, entityVertexFormat, curX, curY, curZ, fx, fy, fz,
                            0.22F, pr, pg, pb, Mth.clamp(baseAlpha * returnEnv * 0.62F, 0.0F, 1.0F));
                }

                prevX = curX;
                prevY = curY;
                prevZ = curZ;
            }

            if (groundStrike && strikeProgress >= 0.22F && returnEnv > 0.12F) {
                float ca = Mth.clamp(baseAlpha * returnEnv * 0.90F, 0.0F, 1.0F);
                emitCrossedBoltSegment(mat, vc, overlay, entityVertexFormat, bx, by - 0.6F, bz, bx, by + 1.8F, bz, 1.55F, 1.0F, 1.0F, 1.0F, ca);
            }
        }

        private static final int[] UNLOADED_PROBE_YS = {72, 92, 152, 184, 212, 124};

        private static BiomeAtmosphereProfile probeStormColumnProfile(
                ClientLevel level, int wx, int wz, boolean hasChunk, int surfY, int minY, int maxY) {
            if (hasChunk) {
                int probeY1 = Mth.clamp(surfY - 1, minY + 2, maxY - 2);
                SAMPLE_POS.set(wx, probeY1, wz);
                BiomeAtmosphereProfile p = EntropicaBiomeAtmospheres.getForHolder(level.getBiome(SAMPLE_POS));
                if (p != null && p.hasVolumetricThunderclouds()) {
                    return p;
                }
                int probeY2 = Mth.clamp(surfY - 10, minY + 2, maxY - 2);
                SAMPLE_POS.set(wx, probeY2, wz);
                p = EntropicaBiomeAtmospheres.getForHolder(level.getBiome(SAMPLE_POS));
                if (p != null && p.hasVolumetricThunderclouds()) {
                    return p;
                }
            }
            for (int i = 0; i < UNLOADED_PROBE_YS.length; i++) {
                BiomeAtmosphereProfile p = EntropicaBiomeAtmospheres.getForHolder(
                        level.getNoiseBiome(wx >> 2, UNLOADED_PROBE_YS[i] >> 2, wz >> 2));
                if (p != null && p.hasVolumetricThunderclouds()) {
                    return p;
                }
            }
            return null;
        }

        private static void refreshSkyVistaGridIfNeeded(
                ClientLevel level, double camX, double camY, double camZ, long gameTime) {
            Level prevLevel = cachedLevelRef != null ? cachedLevelRef.get() : null;
            double moveSq = (camX - skyOriginX) * (camX - skyOriginX) + (camZ - skyOriginZ) * (camZ - skyOriginZ);
            if (prevLevel == level && Math.abs(gameTime - lastSkyGridTick) < 8L && moveSq < 64.0D) {
                return;
            }
            cachedLevelRef = new WeakReference<>(level);
            lastSkyGridTick = gameTime;
            skyOriginX = Math.floor(camX / SKY_GRID_STEP) * SKY_GRID_STEP;
            skyOriginZ = Math.floor(camZ / SKY_GRID_STEP) * SKY_GRID_STEP;

            int half = SKY_GRID_N / 2;
            int minY = level.getMinY();
            int maxY = level.getMaxY();
            BiomeAtmosphereProfile foundProfile = null;
            boolean foundSupercell = false;
            float peakPresence = 0.0F;
            float sumStormSurfY = 0.0F;
            int stormCellHits = 0;

            for (int gz = 0; gz < SKY_GRID_N; gz++) {
                int wz = (int) skyOriginZ + (gz - half) * SKY_GRID_STEP;
                for (int gx = 0; gx < SKY_GRID_N; gx++) {
                    int wx = (int) skyOriginX + (gx - half) * SKY_GRID_STEP;
                    int idx = gz * SKY_GRID_N + gx;

                    boolean hasChunk = level.hasChunk(wx >> 4, wz >> 4);
                    int surfYInt = hasChunk
                            ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz)
                            : 84;
                    float surfY = (float) surfYInt;

                    // Probe the real terrain surface biome so flying high above peaks (camY = 200+) or standing on
                    // lower plains / mountain cols ALWAYS detects storm clouds!
                    BiomeAtmosphereProfile p = probeStormColumnProfile(level, wx, wz, hasChunk, surfYInt, minY, maxY);

                    if (p != null && p.hasVolumetricThunderclouds()) {
                        boolean isPlainsSupercell = p.getBiome() == ddraig.net.entropica.config.EntropicaBiome.STORM_SWEPT_PLAINS
                                || p.getBiome() == ddraig.net.entropica.config.EntropicaBiome.STATIC_STEPPE;
                        if (p.getBiome() == ddraig.net.entropica.config.EntropicaBiome.STORM_SWEPT_PLAINS) {
                            foundSupercell = true;
                        }
                        RAW_PRESENCE[idx] = 1.0F;
                        foundProfile = p;
                        peakPresence = 1.0F;
                        float minFloorY = isPlainsSupercell ? 102.0F : 168.0F;
                        float deckY = Math.max(surfY + p.getThundercloudElevationBlocks(), minFloorY);
                        RAW_BASE_Y[idx] = deckY;
                        sumStormSurfY += deckY;
                        stormCellHits++;
                    } else {
                        RAW_PRESENCE[idx] = 0.0F;
                        RAW_BASE_Y[idx] = Float.NaN;
                    }
                }
            }

            // Extend storm anvil canopy 2 cells (48m) across unloaded chunk horizons bordering loaded Storm Peaks
            if (stormCellHits > 0) {
                for (int gz = 0; gz < SKY_GRID_N; gz++) {
                    int wz = (int) skyOriginZ + (gz - half) * SKY_GRID_STEP;
                    for (int gx = 0; gx < SKY_GRID_N; gx++) {
                        int wx = (int) skyOriginX + (gx - half) * SKY_GRID_STEP;
                        int idx = gz * SKY_GRID_N + gx;
                        if (RAW_PRESENCE[idx] > 0.0F || level.hasChunk(wx >> 4, wz >> 4)) {
                            continue;
                        }
                        float neighborBest = 0.0F;
                        for (int dz = -2; dz <= 2; dz++) {
                            int nz = gz + dz;
                            if (nz < 0 || nz >= SKY_GRID_N) continue;
                            for (int dx = -2; dx <= 2; dx++) {
                                int nx = gx + dx;
                                if (nx < 0 || nx >= SKY_GRID_N) continue;
                                if (RAW_PRESENCE[nz * SKY_GRID_N + nx] >= 0.99F) {
                                    float dist = Mth.sqrt(dx * dx + dz * dz);
                                    neighborBest = Math.max(neighborBest, Mth.clamp(1.15F - 0.35F * dist, 0.0F, 0.85F));
                                }
                            }
                        }
                        if (neighborBest > 0.0F) {
                            RAW_PRESENCE[idx] = neighborBest;
                        }
                    }
                }
            }

            float regionalDeckY = stormCellHits > 0 ? (sumStormSurfY / stormCellHits) : (float) (camY + 28.0D);
            for (int i = 0; i < RAW_BASE_Y.length; i++) {
                if (Float.isNaN(RAW_BASE_Y[i])) {
                    RAW_BASE_Y[i] = regionalDeckY;
                } else {
                    // Blend 70% toward the flat regional condensation level so cloud bases stay broad & flat, NEVER bumpy spheres!
                    RAW_BASE_Y[i] = Mth.lerp(0.70F, RAW_BASE_Y[i], regionalDeckY);
                }
            }

            // 3x3 smoothing pass for soft biome border feathering & level condensation bases
            for (int gz = 0; gz < SKY_GRID_N; gz++) {
                for (int gx = 0; gx < SKY_GRID_N; gx++) {
                    float pSum = 0.0F, ySum = 0.0F, wSum = 0.0F;
                    for (int dz = -1; dz <= 1; dz++) {
                        int nz = Mth.clamp(gz + dz, 0, SKY_GRID_N - 1);
                        for (int dx = -1; dx <= 1; dx++) {
                            int nx = Mth.clamp(gx + dx, 0, SKY_GRID_N - 1);
                            float w = (dx == 0 && dz == 0) ? 4.0F : ((dx == 0 || dz == 0) ? 2.0F : 1.0F);
                            int ni = nz * SKY_GRID_N + nx;
                            pSum += RAW_PRESENCE[ni] * w;
                            ySum += RAW_BASE_Y[ni] * w;
                            wSum += w;
                        }
                    }
                    int idx = gz * SKY_GRID_N + gx;
                    SMOOTH_PRESENCE[idx] = pSum / wSum;
                    SMOOTH_BASE_Y[idx] = ySum / wSum;
                }
            }

            activeProfile = foundProfile;
            activeSupercellPlains = foundSupercell;
            maxPresenceInGrid = peakPresence;
        }

        private static float sampleSkyPresence(double wx, double wz) {
            int half = SKY_GRID_N / 2;
            double fx = (wx - skyOriginX) / SKY_GRID_STEP + half;
            double fz = (wz - skyOriginZ) / SKY_GRID_STEP + half;
            if (fx < 0.0D || fx > SKY_GRID_N - 1.001D || fz < 0.0D || fz > SKY_GRID_N - 1.001D) {
                return 0.0F;
            }
            int x0 = Mth.clamp(Mth.floor(fx), 0, SKY_GRID_N - 2);
            int z0 = Mth.clamp(Mth.floor(fz), 0, SKY_GRID_N - 2);
            float tx = Mth.clamp((float) (fx - x0), 0.0F, 1.0F);
            float tz = Mth.clamp((float) (fz - z0), 0.0F, 1.0F);
            float p00 = SMOOTH_PRESENCE[z0 * SKY_GRID_N + x0];
            float p10 = SMOOTH_PRESENCE[z0 * SKY_GRID_N + x0 + 1];
            float p01 = SMOOTH_PRESENCE[(z0 + 1) * SKY_GRID_N + x0];
            float p11 = SMOOTH_PRESENCE[(z0 + 1) * SKY_GRID_N + x0 + 1];
            return Mth.lerp(tz, Mth.lerp(tx, p00, p10), Mth.lerp(tx, p01, p11));
        }

        private static float sampleSkyBaseY(double wx, double wz, float fallbackY) {
            int half = SKY_GRID_N / 2;
            double fx = (wx - skyOriginX) / SKY_GRID_STEP + half;
            double fz = (wz - skyOriginZ) / SKY_GRID_STEP + half;
            int x0 = Mth.clamp(Mth.floor(fx), 0, SKY_GRID_N - 2);
            int z0 = Mth.clamp(Mth.floor(fz), 0, SKY_GRID_N - 2);
            float tx = Mth.clamp((float) (fx - x0), 0.0F, 1.0F);
            float tz = Mth.clamp((float) (fz - z0), 0.0F, 1.0F);
            float s00 = SMOOTH_BASE_Y[z0 * SKY_GRID_N + x0];
            float s10 = SMOOTH_BASE_Y[z0 * SKY_GRID_N + x0 + 1];
            float s01 = SMOOTH_BASE_Y[(z0 + 1) * SKY_GRID_N + x0];
            float s11 = SMOOTH_BASE_Y[(z0 + 1) * SKY_GRID_N + x0 + 1];
            float val = Mth.lerp(tz, Mth.lerp(tx, s00, s10), Mth.lerp(tx, s01, s11));
            return Float.isFinite(val) ? val : fallbackY;
        }

        private static void emitCrossedBoltSegment(
                Matrix4f mat, VertexConsumer vc, int overlay, boolean entityVertexFormat,
                float x0, float y0, float z0,
                float x1, float y1, float z1,
                float halfW, float r, float g, float b, float a) {
            emitBoltQuad(mat, vc, overlay, entityVertexFormat,
                    x0 - halfW, y0, z0, x1 - halfW, y1, z1,
                    x1 + halfW, y1, z1, x0 + halfW, y0, z0, r, g, b, a);
            emitBoltQuad(mat, vc, overlay, entityVertexFormat,
                    x0, y0, z0 - halfW, x1, y1, z1 - halfW,
                    x1, y1, z1 + halfW, x0, y0, z0 + halfW, r, g, b, a);
        }

        private static void emitBoltQuad(
                Matrix4f mat, VertexConsumer vc, int overlay, boolean entityVertexFormat,
                float x0, float y0, float z0,
                float x1, float y1, float z1,
                float x2, float y2, float z2,
                float x3, float y3, float z3,
                float r, float g, float b, float a) {
            boltVertex(mat, vc, overlay, entityVertexFormat, x0, y0, z0, r, g, b, a, 0.0F, 0.0F);
            boltVertex(mat, vc, overlay, entityVertexFormat, x1, y1, z1, r, g, b, a, 1.0F, 0.0F);
            boltVertex(mat, vc, overlay, entityVertexFormat, x2, y2, z2, r, g, b, a, 1.0F, 1.0F);
            boltVertex(mat, vc, overlay, entityVertexFormat, x3, y3, z3, r, g, b, a, 0.0F, 1.0F);
        }

        private static void emitCurtainQuad(
                Matrix4f mat, VertexConsumer vc, int overlay, boolean entityVertexFormat,
                float xa, float za, float aa, float ua,
                float xb, float zb, float ab, float ub,
                float yBot, float yTop,
                float rTop, float gTop, float bTop,
                float rBot, float gBot, float bBot) {
            cloudVertex(mat, vc, overlay, entityVertexFormat, xa, yTop, za, rTop, gTop, bTop, aa, ua, 0.0F);
            cloudVertex(mat, vc, overlay, entityVertexFormat, xa, yBot, za, rBot, gBot, bBot, aa, ua, 1.0F);
            cloudVertex(mat, vc, overlay, entityVertexFormat, xb, yBot, zb, rBot, gBot, bBot, ab, ub, 1.0F);
            cloudVertex(mat, vc, overlay, entityVertexFormat, xb, yTop, zb, rTop, gTop, bTop, ab, ub, 0.0F);
        }

        private static void cloudVertex(
                Matrix4f mat, VertexConsumer vc, int overlay, boolean entityVertexFormat,
                float x, float y, float z,
                float r, float g, float b, float a,
                float u, float v) {
            float cr = Mth.clamp(r, 0.0F, 1.0F);
            float cg = Mth.clamp(g, 0.0F, 1.0F);
            float cb = Mth.clamp(b, 0.0F, 1.0F);
            float ca = Mth.clamp(a, 0.0F, 1.0F);
            if (entityVertexFormat) {
                vc.addVertex(mat, x, y, z)
                        .setColor(cr, cg, cb, ca)
                        .setUv(u, v)
                        .setOverlay(overlay)
                        .setLight(FULL_LIGHT)
                        .setNormal(0.0F, 1.0F, 0.0F);
            } else {
                // Exact DefaultVertexFormat.POSITION_TEX_COLOR order: Position -> UV0 -> Color
                vc.addVertex(mat, x, y, z)
                        .setUv(u, v)
                        .setColor(cr, cg, cb, ca);
            }
        }

        private static void boltVertex(
                Matrix4f mat, VertexConsumer vc, int overlay, boolean entityVertexFormat,
                float x, float y, float z,
                float r, float g, float b, float a,
                float u, float v) {
            float cr = Mth.clamp(r, 0.0F, 1.0F);
            float cg = Mth.clamp(g, 0.0F, 1.0F);
            float cb = Mth.clamp(b, 0.0F, 1.0F);
            float ca = Mth.clamp(a, 0.0F, 1.0F);
            if (entityVertexFormat) {
                vc.addVertex(mat, x, y, z)
                        .setColor(cr, cg, cb, ca)
                        .setUv(u, v)
                        .setOverlay(overlay)
                        .setLight(FULL_LIGHT)
                        .setNormal(0.0F, 1.0F, 0.0F);
            } else {
                // Exact DefaultVertexFormat.POSITION_COLOR order for DEBUG_STRUCTURE_QUADS: Position -> Color
                vc.addVertex(mat, x, y, z)
                        .setColor(cr, cg, cb, ca);
            }
        }
    }
}
