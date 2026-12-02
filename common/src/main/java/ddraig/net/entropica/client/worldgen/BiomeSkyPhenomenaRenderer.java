package ddraig.net.entropica.client.worldgen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ddraig.net.entropica.config.EntropicaConfig;
import ddraig.net.entropica.worldgen.biome.BiomeEclipseMode;
import ddraig.net.entropica.worldgen.biome.BiomeTransitionMath;
import ddraig.net.entropica.worldgen.biome.SkyPhenomenonType;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * 100% Sodium, Embeddium, Rubidium, and Iris/Oculus Shader-Compatible Procedural Sky Phenomenon
 * &amp; Celestial Eclipse Renderer.
 *
 * <p>Uses standard {@link MultiBufferSource} batches with {@code writeDepth == false}
 * ({@link BiomeRenderTypes#translucentUmbralOccluder(ResourceLocation)} for dark non-additive
 * umbral eclipse discs and {@link BiomeRenderTypes#translucentAtmosphere(ResourceLocation)} for
 * coronal streamers, multi-deck inter-cloud lightning, auroras, ice halos, and void rifts) with
 * zero raw OpenGL state mutations and zero custom core GLSL shaders.</p>
 */
public final class BiomeSkyPhenomenaRenderer {
    private static final ResourceLocation WHITE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");
    private static final int FULL_LIGHT = 15728880;
    private static final int NO_OVERLAY = OverlayTexture.NO_OVERLAY;

    // Reusable 3-float scratch vector on the client render thread
    private static final float[] CELESTIAL_SUN_DIR = new float[3];

    private BiomeSkyPhenomenaRenderer() {}

    public static void renderSkyPhenomena(PoseStack poseStack, Matrix4f projOrModelView, Camera camera, float deltaTicks) {
        if (!EntropicaConfig.ENABLE_BIOME_CUSTOM_SKY.get()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null || mc.player == null) {
            return;
        }

        // Obtain true [0..1] sub-tick partialTick (callers pass getGameTimeDeltaTicks() as 4th arg)
        float partialTick = mc.getDeltaTracker() != null
                ? Mth.clamp(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), 0.0F, 1.0F)
                : Mth.clamp(deltaTicks, 0.0F, 1.0F);

        BiomeEclipseMode fadeOutEclipse = BiomeAtmosphereClientManager.getFadingOutEclipseMode();
        float fadeOutEclipseAlpha = BiomeAtmosphereClientManager.getFadingOutEclipseAlpha(partialTick);
        boolean renderFadeOutEclipse = fadeOutEclipse != null
                && fadeOutEclipse != BiomeEclipseMode.NONE
                && fadeOutEclipseAlpha > 0.005F;

        BiomeEclipseMode activeEclipse = BiomeAtmosphereClientManager.getActiveEclipseMode();
        float activeEclipseAlpha = BiomeAtmosphereClientManager.getRenderEclipseAlpha(partialTick);
        boolean renderActiveEclipse = activeEclipse != null
                && activeEclipse != BiomeEclipseMode.NONE
                && activeEclipseAlpha > 0.005F;

        SkyPhenomenonType fadeOutType = BiomeAtmosphereClientManager.getFadingOutPhenomenon();
        float fadeOutAlpha = BiomeAtmosphereClientManager.getFadingOutPhenomenonAlpha(partialTick);
        boolean renderFadeOutPhenom = fadeOutType != null
                && fadeOutType != SkyPhenomenonType.NONE
                && fadeOutAlpha > 0.005F;

        SkyPhenomenonType activeType = BiomeAtmosphereClientManager.getActivePhenomenon();
        float activeAlpha = BiomeAtmosphereClientManager.getRenderPhenomenonAlpha(partialTick);
        boolean renderActivePhenom = activeType != null
                && activeType != SkyPhenomenonType.NONE
                && activeAlpha > 0.005F;

        if (!renderFadeOutEclipse && !renderActiveEclipse && !renderFadeOutPhenom && !renderActivePhenom) {
            return;
        }

        double time = (mc.level.getGameTime() + (double) partialTick) * 0.035D;
        float timeOfDay = mc.level.getTimeOfDay(partialTick);
        double cloudWorldY = mc.level.dimensionType().cloudHeight().orElse(192);
        double cameraY = (camera != null && camera.isInitialized())
                ? camera.getPosition().y
                : mc.player.getEyePosition(partialTick).y;

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        poseStack.pushPose();
        // Centered on camera in world-orientation (translation 0,0,0 = camera eye position)
        Matrix4f mat = poseStack.last().pose();

        // ---------------------------------------------------------------------
        // PASS 1: Non-Additive Dark Umbral Occluder Disc (writeDepth == false)
        // Drawn first so dark #090612/#0B0719 umbral moon cores occlude bright
        // daytime skies cleanly before chromosphere & coronal plumes bloom over!
        // ---------------------------------------------------------------------
        if (renderFadeOutEclipse || renderActiveEclipse) {
            RenderType umbralType = BiomeRenderTypes.translucentUmbralOccluder(WHITE_TEXTURE);
            VertexConsumer umbralVc = bufferSource.getBuffer(umbralType);

            if (renderFadeOutEclipse) {
                renderEclipseUmbralLayer(
                        mat, umbralVc, fadeOutEclipse, timeOfDay, fadeOutEclipseAlpha,
                        BiomeAtmosphereClientManager.getFadeOutEclipseUmbR(),
                        BiomeAtmosphereClientManager.getFadeOutEclipseUmbG(),
                        BiomeAtmosphereClientManager.getFadeOutEclipseUmbB()
                );
            }
            if (renderActiveEclipse) {
                renderEclipseUmbralLayer(
                        mat, umbralVc, activeEclipse, timeOfDay, activeEclipseAlpha,
                        BiomeAtmosphereClientManager.getEclipseUmbR(),
                        BiomeAtmosphereClientManager.getEclipseUmbG(),
                        BiomeAtmosphereClientManager.getEclipseUmbB()
                );
            }
            bufferSource.endBatch(umbralType);
        }

        // ---------------------------------------------------------------------
        // PASS 2: Fog-Exempt Emissive Corona, Multi-Deck Cloud Lightning & Sky Phenomena
        // ---------------------------------------------------------------------
        RenderType emissiveType = BiomeRenderTypes.skyPhenomenaEmissive(WHITE_TEXTURE);
        VertexConsumer vc = bufferSource.getBuffer(emissiveType);
        float eclipseShaderScale = ShaderModCompatBridge.getEclipseShaderScale();

        if (renderFadeOutEclipse) {
            renderEclipseCoronaLayer(
                    mat, vc, fadeOutEclipse, time, timeOfDay, fadeOutEclipseAlpha, eclipseShaderScale,
                    BiomeAtmosphereClientManager.getFadeOutEclipsePrimR(),
                    BiomeAtmosphereClientManager.getFadeOutEclipsePrimG(),
                    BiomeAtmosphereClientManager.getFadeOutEclipsePrimB(),
                    BiomeAtmosphereClientManager.getFadeOutEclipseSecR(),
                    BiomeAtmosphereClientManager.getFadeOutEclipseSecG(),
                    BiomeAtmosphereClientManager.getFadeOutEclipseSecB()
            );
        }
        if (renderActiveEclipse) {
            renderEclipseCoronaLayer(
                    mat, vc, activeEclipse, time, timeOfDay, activeEclipseAlpha, eclipseShaderScale,
                    BiomeAtmosphereClientManager.getEclipsePrimR(),
                    BiomeAtmosphereClientManager.getEclipsePrimG(),
                    BiomeAtmosphereClientManager.getEclipsePrimB(),
                    BiomeAtmosphereClientManager.getEclipseSecR(),
                    BiomeAtmosphereClientManager.getEclipseSecG(),
                    BiomeAtmosphereClientManager.getEclipseSecB()
            );
        }

        if (renderFadeOutPhenom) {
            renderPhenomenonLayer(
                    mat, vc, fadeOutType, time, cloudWorldY, cameraY, fadeOutAlpha,
                    BiomeAtmosphereClientManager.getFadeOutPrimR(),
                    BiomeAtmosphereClientManager.getFadeOutPrimG(),
                    BiomeAtmosphereClientManager.getFadeOutPrimB(),
                    BiomeAtmosphereClientManager.getFadeOutSecR(),
                    BiomeAtmosphereClientManager.getFadeOutSecG(),
                    BiomeAtmosphereClientManager.getFadeOutSecB()
            );
        }
        if (renderActivePhenom) {
            renderPhenomenonLayer(
                    mat, vc, activeType, time, cloudWorldY, cameraY, activeAlpha,
                    BiomeAtmosphereClientManager.getPrimR(),
                    BiomeAtmosphereClientManager.getPrimG(),
                    BiomeAtmosphereClientManager.getPrimB(),
                    BiomeAtmosphereClientManager.getSecR(),
                    BiomeAtmosphereClientManager.getSecG(),
                    BiomeAtmosphereClientManager.getSecB()
            );
        }

        poseStack.popPose();
        bufferSource.endBatch(emissiveType);
    }

    // =========================================================================
    // Pure Headless-Safe Mathematical Helpers (Testable Without OpenGL)
    // =========================================================================

    /**
     * Smooth Hermite C1 easing {@code t^2 * (3 - 2t)} on {@code [0, 1]} so sky phenomena
     * ease softly out of invisible upper-atmosphere mist with zero pop-in slope discontinuity.
     */
    public static float hermiteEase(float alpha) {
        float t = Mth.clamp(alpha, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /**
     * Continuous vertical/radial emergence factor on {@code [0, 1]} that gently unfurls
     * sky curtains, halos, veils, and rifts as {@code alpha} rises from {@code 0.0 -> 1.0},
     * reaching near-full structural proportions across standard biome intensity levels ({@code 0.65+}).
     */
    public static float computeEmergenceFactor(float alpha) {
        float clamped = Mth.clamp(alpha, 0.0F, 1.0F);
        return 0.65F * hermiteEase(clamped / 0.65F) + 0.35F * hermiteEase(clamped);
    }

    /**
     * Computes the exact unit celestial Sun direction vector in camera-centered world space from
     * {@code timeOfDay} ({@code ClientLevel.getTimeOfDay(partialTick)}), matching vanilla
     * {@code SkyRenderer.renderSunMoonAndStars} ({@code Axis.YP.rotationDegrees(-90.0F)} followed
     * by {@code Axis.XP.rotationDegrees(timeOfDay * 360.0F)} applied to {@code (0, +1, 0)}):
     * <ul>
     *   <li>{@code timeOfDay = 0.75F} (Sunrise): {@code (+1, 0, 0)} due East</li>
     *   <li>{@code timeOfDay = 0.00F} (Noon): {@code (0, +1, 0)} straight overhead Zenith</li>
     *   <li>{@code timeOfDay = 0.25F} (Sunset): {@code (-1, 0, 0)} due West</li>
     *   <li>{@code timeOfDay = 0.50F} (Midnight): {@code (0, -1, 0)} Nadir (Moon at Zenith)</li>
     * </ul>
     */
    public static void computeCelestialSunDirection(float timeOfDay, float[] outDir3) {
        float theta = timeOfDay * ((float) Math.PI * 2.0F);
        outDir3[0] = -Mth.sin(theta);
        outDir3[1] = Mth.cos(theta);
        outDir3[2] = 0.0F;
    }

    /**
     * Computes the camera-relative vertical storm-anvil deck altitude for inter-cloud lightning,
     * anchoring dynamically to world cloud height ({@code cloudWorldY - cameraY}) while clamping
     * across 3 staggered anvil strata inside the visible sky dome {@code [52.0F .. 118.0F]} so
     * both sea-level ({@code Y = 64}) and high alpine summit ({@code Y = 160}) players see crisp
     * overhead and horizon-spanning storm banks.
     */
    public static float computeCloudDeckStratumY(double cloudWorldY, double cameraY, int stratumIndex, float emerge) {
        float relCloud = (float) (cloudWorldY - cameraY);
        float baseDeck = Mth.clamp(Math.max(58.0F, relCloud * 0.78F), 56.0F, 96.0F);
        float stratumOffset = Math.floorMod(stratumIndex, 3) * 7.5F;
        float lift = (1.0F - Mth.clamp(emerge, 0.0F, 1.0F)) * 6.0F;
        return Mth.clamp(baseDeck + stratumOffset + lift, 52.0F, 118.0F);
    }

    /**
     * Evaluates the normalized stepped-leader propagation front {@code u in [0.0F .. 1.0F]}
     * across a single cloud-to-cloud strike cycle ({@code strikeProgress in [0.0F .. 1.0F]}).
     * Advances from Source Cloud A ({@code 0.0}) to Destination Cloud B ({@code 1.0}) during
     * the first {@code 25%} of the strike and remains bridged ({@code 1.0}) thereafter.
     */
    public static float computeSteppedLeaderFront(float strikeProgress) {
        if (!Float.isFinite(strikeProgress) || strikeProgress <= 0.0F) {
            return 0.0F;
        }
        if (strikeProgress >= 0.25F) {
            return 1.0F;
        }
        float linear = strikeProgress / 0.25F;
        float stepped = (float) Math.floor(linear * 7.0F + 0.35F) / 7.0F;
        return Mth.clamp(0.78F * linear + 0.22F * Mth.clamp(stepped, 0.0F, 1.0F), 0.0F, 1.0F);
    }

    /**
     * Evaluates the return-stroke plasma brightness envelope on {@code [0.0F .. 1.0F]} across
     * {@code strikeProgress in [0.0F .. 1.0F]}: {@code 0.0F} during stepped-leader crawl
     * ({@code < 0.25F}), surging into a white-hot return stroke at {@code 0.25F} with a realistic
     * secondary dart-leader re-strike pulse around {@code 0.48F}, then decaying through dendritic
     * afterglow ({@code 0.58F -> 1.00F}).
     */
    public static float computeReturnStrokeEnvelope(float strikeProgress) {
        if (!Float.isFinite(strikeProgress) || strikeProgress < 0.25F || strikeProgress >= 1.0F) {
            return 0.0F;
        }
        float primaryAttack = BiomeTransitionMath.smoothstep(0.25F, 0.29F, strikeProgress);
        float primaryDecay = 1.0F - BiomeTransitionMath.smoothstep(0.31F, 0.72F, strikeProgress);
        float primary = primaryAttack * primaryDecay;

        // Secondary dart-leader re-strike pulse mid-channel
        float restrikeRise = BiomeTransitionMath.smoothstep(0.43F, 0.48F, strikeProgress);
        float restrikeFall = 1.0F - BiomeTransitionMath.smoothstep(0.49F, 0.88F, strikeProgress);
        float restrike = 0.62F * restrikeRise * restrikeFall;

        // Lingering ionized bead afterglow to end of strike window
        float tail = 0.24F * (1.0F - BiomeTransitionMath.smoothstep(0.65F, 1.0F, strikeProgress));
        return Mth.clamp(Math.max(primary, restrike) + tail, 0.0F, 1.0F);
    }

    // =========================================================================
    // Celestial-Tracked & Zenith Biome Eclipse Rendering
    // =========================================================================

    private static void renderEclipseUmbralLayer(
            Matrix4f mat, VertexConsumer umbralVc, BiomeEclipseMode mode,
            float timeOfDay, float rawAlpha,
            float ur, float ug, float ub) {
        float easedAlpha = hermiteEase(rawAlpha);
        if (easedAlpha <= 1.0E-4F) {
            return;
        }
        float emerge = computeEmergenceFactor(rawAlpha);

        if (mode == BiomeEclipseMode.ZENITH_RITUAL_CORONA) {
            float dist = 86.0F + (1.0F - emerge) * 6.0F;
            float coreR = 11.2F * Mth.lerp(emerge, 0.65F, 1.0F);
            emitUmbralDisc(mat, umbralVc,
                    0.0F, dist, 0.0F,
                    1.0F, 0.0F, 0.0F,
                    0.0F, 0.0F, 1.0F,
                    coreR, coreR + 2.2F,
                    ur, ug, ub, easedAlpha * 0.76F);
            return;
        }

        computeCelestialSunDirection(timeOfDay, CELESTIAL_SUN_DIR);
        float sunX = CELESTIAL_SUN_DIR[0];
        float sunY = CELESTIAL_SUN_DIR[1];
        float sunZ = CELESTIAL_SUN_DIR[2];

        // Orthonormal tangent basis orthogonal to sunDir:
        // tangentU = (0, 0, 1) [North-South], tangentV = (-cos(theta), -sin(theta), 0) [Celestial meridian]
        float theta = timeOfDay * ((float) Math.PI * 2.0F);
        float tanUX = 0.0F, tanUY = 0.0F, tanUZ = 1.0F;
        float tanVX = -Mth.cos(theta), tanVY = -Mth.sin(theta), tanVZ = 0.0F;

        float solarVis = BiomeTransitionMath.smoothstep(-0.16F, 0.06F, sunY);
        if (solarVis > 0.002F) {
            float skyDist = 96.0F;
            float cx = sunX * skyDist;
            float cy = sunY * skyDist;
            float cz = sunZ * skyDist;
            float scale = Mth.lerp(emerge, 0.68F, 1.0F);

            float coreRadius;
            float featherRadius;
            float discOpacity;

            switch (mode) {
                case ANNULAR_RING_ECLIPSE -> {
                    coreRadius = 7.7F * scale;
                    featherRadius = coreRadius + 1.15F * scale;
                    discOpacity = easedAlpha * solarVis * 0.94F;
                }
                case PENUMBRAL_TWILIGHT_ECLIPSE -> {
                    float offU = 3.3F * scale;
                    float offV = 1.7F * scale;
                    cx += tanUX * offU + tanVX * offV;
                    cy += tanUY * offU + tanVY * offV;
                    cz += tanUZ * offU + tanVZ * offV;
                    coreRadius = 8.8F * scale;
                    featherRadius = coreRadius + 1.95F * scale;
                    discOpacity = easedAlpha * solarVis * 0.82F;
                }
                default -> { // TOTAL_SOLAR_ECLIPSE
                    coreRadius = 9.8F * scale;
                    featherRadius = coreRadius + 1.35F * scale;
                    discOpacity = easedAlpha * solarVis * 0.96F;
                }
            }

            emitUmbralDisc(mat, umbralVc,
                    cx, cy, cz,
                    tanUX, tanUY, tanUZ,
                    tanVX, tanVY, tanVZ,
                    coreRadius, featherRadius,
                    ur, ug, ub, discOpacity);
        }
    }

    private static void emitUmbralDisc(
            Matrix4f mat, VertexConsumer vc,
            float cx, float cy, float cz,
            float ux, float uy, float uz,
            float vx, float vy, float vz,
            float innerR, float outerR,
            float r, float g, float b, float peakAlpha) {
        if (peakAlpha <= 0.002F) {
            return;
        }
        int segments = 40;
        float rimAlpha = peakAlpha * 0.92F;

        for (int i = 0; i < segments; i++) {
            float a0 = (float) (i * Math.PI * 2.0D / segments);
            float a1 = (float) ((i + 1) * Math.PI * 2.0D / segments);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);

            float dx0 = ux * c0 + vx * s0;
            float dy0 = uy * c0 + vy * s0;
            float dz0 = uz * c0 + vz * s0;

            float dx1 = ux * c1 + vx * s1;
            float dy1 = uy * c1 + vy * s1;
            float dz1 = uz * c1 + vz * s1;

            // Solid dark umbral interior wedge (degenerate quad center -> innerR)
            emitDoubleSidedQuad(mat, vc,
                    cx, cy, cz, r, g, b, peakAlpha,
                    cx, cy, cz, r, g, b, peakAlpha,
                    cx + dx1 * innerR, cy + dy1 * innerR, cz + dz1 * innerR, r, g, b, rimAlpha,
                    cx + dx0 * innerR, cy + dy0 * innerR, cz + dz0 * innerR, r, g, b, rimAlpha);

            // Silky outer umbral limb feather (innerR -> outerR fading cleanly to 0.0F)
            emitDoubleSidedQuad(mat, vc,
                    cx + dx0 * innerR, cy + dy0 * innerR, cz + dz0 * innerR, r, g, b, rimAlpha,
                    cx + dx1 * innerR, cy + dy1 * innerR, cz + dz1 * innerR, r, g, b, rimAlpha,
                    cx + dx1 * outerR, cy + dy1 * outerR, cz + dz1 * outerR, r, g, b, 0.0F,
                    cx + dx0 * outerR, cy + dy0 * outerR, cz + dz0 * outerR, r, g, b, 0.0F);
        }
    }

    private static void renderEclipseCoronaLayer(
            Matrix4f mat, VertexConsumer vc, BiomeEclipseMode mode,
            double time, float timeOfDay, float rawAlpha, float shaderScale,
            float pr, float pg, float pb, float sr, float sg, float sb) {
        float easedAlpha = hermiteEase(rawAlpha) * shaderScale;
        if (easedAlpha <= 1.0E-4F) {
            return;
        }
        float emerge = computeEmergenceFactor(rawAlpha);

        if (mode == BiomeEclipseMode.ZENITH_RITUAL_CORONA) {
            float dist = 85.8F + (1.0F - emerge) * 6.0F;
            emitCelestialCoronaGeometry(
                    mat, vc, mode, time,
                    0.0F, dist, 0.0F,
                    1.0F, 0.0F, 0.0F,
                    0.0F, 0.0F, 1.0F,
                    11.2F * Mth.lerp(emerge, 0.65F, 1.0F),
                    easedAlpha, emerge, false,
                    pr, pg, pb, sr, sg, sb
            );
            return;
        }

        computeCelestialSunDirection(timeOfDay, CELESTIAL_SUN_DIR);
        float sunX = CELESTIAL_SUN_DIR[0];
        float sunY = CELESTIAL_SUN_DIR[1];
        float sunZ = CELESTIAL_SUN_DIR[2];

        float theta = timeOfDay * ((float) Math.PI * 2.0F);
        float tanUX = 0.0F, tanUY = 0.0F, tanUZ = 1.0F;
        float tanVX = -Mth.cos(theta), tanVY = -Mth.sin(theta), tanVZ = 0.0F;

        // 1. Daytime Solar Eclipse Corona (locked onto the true celestial Sun path)
        float solarVis = BiomeTransitionMath.smoothstep(-0.16F, 0.06F, sunY);
        if (solarVis > 0.002F) {
            float skyDist = 95.6F;
            float scale = Mth.lerp(emerge, 0.68F, 1.0F);
            float baseLimbR = switch (mode) {
                case ANNULAR_RING_ECLIPSE -> 7.8F * scale;
                case PENUMBRAL_TWILIGHT_ECLIPSE -> 9.0F * scale;
                default -> 9.8F * scale;
            };
            emitCelestialCoronaGeometry(
                    mat, vc, mode, time,
                    sunX * skyDist, sunY * skyDist, sunZ * skyDist,
                    tanUX, tanUY, tanUZ,
                    tanVX, tanVY, tanVZ,
                    baseLimbR,
                    easedAlpha * solarVis, emerge, true,
                    pr, pg, pb, sr, sg, sb
            );
        }

        // 2. Nighttime Lunar Umbral Corona Handoff (subtle ethereal crown around the Moon at -sunDir)
        float lunarVis = BiomeTransitionMath.smoothstep(0.06F, 0.28F, -sunY) * 0.42F;
        if (lunarVis > 0.002F) {
            float lunarDist = 96.4F;
            float lunarLimbR = 9.4F * Mth.lerp(emerge, 0.72F, 1.0F);
            emitCelestialCoronaGeometry(
                    mat, vc, BiomeEclipseMode.ZENITH_RITUAL_CORONA, time,
                    -sunX * lunarDist, -sunY * lunarDist, -sunZ * lunarDist,
                    tanUX, tanUY, tanUZ,
                    -tanVX, -tanVY, -tanVZ,
                    lunarLimbR,
                    easedAlpha * lunarVis, emerge, false,
                    pr, pg, pb, sr, sg, sb
            );
        }
    }

    private static void emitCelestialCoronaGeometry(
            Matrix4f mat, VertexConsumer vc, BiomeEclipseMode mode, double time,
            float cx, float cy, float cz,
            float ux, float uy, float uz,
            float vx, float vy, float vz,
            float limbR, float alpha, float emerge, boolean allowBailysBeads,
            float pr, float pg, float pb, float sr, float sg, float sb) {
        int segments = 48;
        boolean isAnnular = (mode == BiomeEclipseMode.ANNULAR_RING_ECLIPSE);
        boolean isPenumbral = (mode == BiomeEclipseMode.PENUMBRAL_TWILIGHT_ECLIPSE);

        float innerFeatherR = Math.max(0.5F, limbR - (isAnnular ? 0.85F : 1.15F));
        float chromoOuterR = limbR + (isAnnular ? 2.45F : 1.35F);
        float kCoronaR = limbR + Mth.lerp(emerge, 4.5F, isAnnular ? 8.5F : 7.2F);
        float streamerBaseR = Mth.lerp(emerge, limbR + 8.0F, isPenumbral ? 22.0F : 27.5F);
        float streamerAmp = (isPenumbral ? 3.8F : 6.8F) * emerge;

        float whiteMixR = Mth.lerp(0.55F, sr, 1.0F);
        float whiteMixG = Mth.lerp(0.55F, sg, 1.0F);
        float whiteMixB = Mth.lerp(0.55F, sb, 1.0F);

        for (int i = 0; i < segments; i++) {
            float a0 = (float) (i * Math.PI * 2.0D / segments);
            float a1 = (float) ((i + 1) * Math.PI * 2.0D / segments);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);

            float dx0 = ux * c0 + vx * s0, dy0 = uy * c0 + vy * s0, dz0 = uz * c0 + vz * s0;
            float dx1 = ux * c1 + vx * s1, dy1 = uy * c1 + vy * s1, dz1 = uz * c1 + vz * s1;

            // Asymmetric crescent weighting for PENUMBRAL_TWILIGHT_ECLIPSE (brightest opposite umbral offset!)
            float asym0 = isPenumbral ? (0.42F + 0.58F * Mth.clamp(-0.78F * c0 - 0.42F * s0 + 0.35F, 0.0F, 1.25F)) : 1.0F;
            float asym1 = isPenumbral ? (0.42F + 0.58F * Mth.clamp(-0.78F * c1 - 0.42F * s1 + 0.35F, 0.0F, 1.25F)) : 1.0F;

            float chromoPeak = alpha * (isAnnular ? 0.88F : 0.72F);
            float ca0 = Mth.clamp(chromoPeak * asym0, 0.0F, 1.0F);
            float ca1 = Mth.clamp(chromoPeak * asym1, 0.0F, 1.0F);

            // 1. Inner limb feather into incandescent chromosphere / ring-of-fire annulus
            emitDoubleSidedQuad(mat, vc,
                    cx + dx0 * innerFeatherR, cy + dy0 * innerFeatherR, cz + dz0 * innerFeatherR, whiteMixR, whiteMixG, whiteMixB, 0.0F,
                    cx + dx1 * innerFeatherR, cy + dy1 * innerFeatherR, cz + dz1 * innerFeatherR, whiteMixR, whiteMixG, whiteMixB, 0.0F,
                    cx + dx1 * limbR, cy + dy1 * limbR, cz + dz1 * limbR, whiteMixR, whiteMixG, whiteMixB, ca1,
                    cx + dx0 * limbR, cy + dy0 * limbR, cz + dz0 * limbR, whiteMixR, whiteMixG, whiteMixB, ca0);

            float kAlpha0 = alpha * (isAnnular ? 0.56F : 0.48F) * asym0;
            float kAlpha1 = alpha * (isAnnular ? 0.56F : 0.48F) * asym1;
            emitDoubleSidedQuad(mat, vc,
                    cx + dx0 * limbR, cy + dy0 * limbR, cz + dz0 * limbR, whiteMixR, whiteMixG, whiteMixB, ca0,
                    cx + dx1 * limbR, cy + dy1 * limbR, cz + dz1 * limbR, whiteMixR, whiteMixG, whiteMixB, ca1,
                    cx + dx1 * chromoOuterR, cy + dy1 * chromoOuterR, cz + dz1 * chromoOuterR, sr, sg, sb, kAlpha1,
                    cx + dx0 * chromoOuterR, cy + dy0 * chromoOuterR, cz + dz0 * chromoOuterR, sr, sg, sb, kAlpha0);

            // 2. Silky inner K-corona glow skirt
            float midA0 = alpha * 0.30F * asym0 * (0.82F + 0.18F * Mth.sin((float) (a0 * 4.0F - time * 0.9D)));
            float midA1 = alpha * 0.30F * asym1 * (0.82F + 0.18F * Mth.sin((float) (a1 * 4.0F - time * 0.9D)));
            emitDoubleSidedQuad(mat, vc,
                    cx + dx0 * chromoOuterR, cy + dy0 * chromoOuterR, cz + dz0 * chromoOuterR, sr, sg, sb, kAlpha0,
                    cx + dx1 * chromoOuterR, cy + dy1 * chromoOuterR, cz + dz1 * chromoOuterR, sr, sg, sb, kAlpha1,
                    cx + dx1 * kCoronaR, cy + dy1 * kCoronaR, cz + dz1 * kCoronaR, pr, pg, pb, midA1,
                    cx + dx0 * kCoronaR, cy + dy0 * kCoronaR, cz + dz0 * kCoronaR, pr, pg, pb, midA0);

            // 3. Undulating multi-ray outer coronal helmet streamers
            float plume0 = 0.55F * Mth.sin((float) (a0 * 5.0F + time * 0.85D))
                    + 0.30F * Mth.cos((float) (a0 * 9.0F - time * 1.35D))
                    + 0.25F * Mth.cos(a0 * 2.0F);
            float plume1 = 0.55F * Mth.sin((float) (a1 * 5.0F + time * 0.85D))
                    + 0.30F * Mth.cos((float) (a1 * 9.0F - time * 1.35D))
                    + 0.25F * Mth.cos(a1 * 2.0F);
            float outR0 = Math.max(kCoronaR + 2.0F, streamerBaseR + streamerAmp * plume0);
            float outR1 = Math.max(kCoronaR + 2.0F, streamerBaseR + streamerAmp * plume1);

            emitDoubleSidedQuad(mat, vc,
                    cx + dx0 * kCoronaR, cy + dy0 * kCoronaR, cz + dz0 * kCoronaR, pr, pg, pb, midA0,
                    cx + dx1 * kCoronaR, cy + dy1 * kCoronaR, cz + dz1 * kCoronaR, pr, pg, pb, midA1,
                    cx + dx1 * outR1, cy + dy1 * outR1, cz + dz1 * outR1, pr, pg, pb, 0.0F,
                    cx + dx0 * outR0, cy + dy0 * outR0, cz + dz0 * outR0, pr, pg, pb, 0.0F);
        }

        // 4. Shimmering Baily's Beads & Diamond-Ring Glint along the umbral limb
        if (allowBailysBeads && !isPenumbral) {
            int beads = 6;
            for (int b = 0; b < beads; b++) {
                float beadAng = (float) (b * (Math.PI * 2.0D / beads) + 0.42D + 0.06D * Math.sin(time * 0.5D + b));
                float twinkle = 0.55F + 0.45F * Mth.sin((float) (time * 3.1D + b * 1.9D));
                boolean isDiamond = (b == 1);
                float beadAlpha = Mth.clamp(alpha * emerge * (isDiamond ? 0.90F : 0.54F) * twinkle, 0.0F, 1.0F);
                if (beadAlpha <= 0.01F) {
                    continue;
                }

                float cb = Mth.cos(beadAng), sbAng = Mth.sin(beadAng);
                float rdx = ux * cb + vx * sbAng, rdy = uy * cb + vy * sbAng, rdz = uz * cb + vz * sbAng;
                float tdx = -ux * sbAng + vx * cb, tdy = -uy * sbAng + vy * cb, tdz = -uz * sbAng + vz * cb;

                float bx = cx + rdx * (limbR + 0.25F);
                float by = cy + rdy * (limbR + 0.25F);
                float bz = cz + rdz * (limbR + 0.25F);

                float radialSpan = (isDiamond ? 4.8F : 1.9F) * emerge;
                float tangSpan = (isDiamond ? 2.6F : 1.25F) * emerge;

                // Primary diamond/bead flare
                emitDoubleSidedQuad(mat, vc,
                        bx + rdx * radialSpan, by + rdy * radialSpan, bz + rdz * radialSpan, 1.0F, 1.0F, 1.0F, 0.0F,
                        bx + tdx * tangSpan, by + tdy * tangSpan, bz + tdz * tangSpan, sr, sg, sb, beadAlpha * 0.45F,
                        bx - rdx * (radialSpan * 0.45F), by - rdy * (radialSpan * 0.45F), bz - rdz * (radialSpan * 0.45F), whiteMixR, whiteMixG, whiteMixB, beadAlpha,
                        bx - tdx * tangSpan, by - tdy * tangSpan, bz - tdz * tangSpan, sr, sg, sb, beadAlpha * 0.45F);

                if (isDiamond) {
                    // Crossed diffraction spike for the signature solar eclipse Diamond-Ring glint!
                    float spikeLen = 6.6F * emerge;
                    float spikeHalfW = 0.85F * emerge;
                    emitDoubleSidedQuad(mat, vc,
                            bx - tdx * spikeLen, by - tdy * spikeLen, bz - tdz * spikeLen, sr, sg, sb, 0.0F,
                            bx + rdx * spikeHalfW, by + rdy * spikeHalfW, bz + rdz * spikeHalfW, 1.0F, 1.0F, 1.0F, beadAlpha * 0.82F,
                            bx + tdx * spikeLen, by + tdy * spikeLen, bz + tdz * spikeLen, sr, sg, sb, 0.0F,
                            bx - rdx * spikeHalfW, by - rdy * spikeHalfW, bz - rdz * spikeHalfW, 1.0F, 1.0F, 1.0F, beadAlpha * 0.82F);
                }
            }
        }
    }

    // =========================================================================
    // Standard Procedural Sky Phenomenon Dispatch
    // =========================================================================

    private static void renderPhenomenonLayer(
            Matrix4f mat, VertexConsumer vc, SkyPhenomenonType type,
            double time, double cloudWorldY, double cameraY, float rawAlpha,
            float pr, float pg, float pb, float sr, float sg, float sb) {
        float easedAlpha = hermiteEase(rawAlpha);
        if (easedAlpha <= 1.0E-5F) {
            return;
        }
        float emerge = computeEmergenceFactor(rawAlpha);

        switch (type) {
            case GLACIAL_ICE_HALO -> renderGlacialIceHalo(mat, vc, time, easedAlpha, emerge, pr, pg, pb, sr, sg, sb);
            case AURORA_CURTAINS -> renderAuroraCurtains(mat, vc, time, easedAlpha, emerge, pr, pg, pb, sr, sg, sb);
            case ASTRAL_STARDUST_VEIL -> renderAstralStardustVeil(mat, vc, time, easedAlpha, emerge, pr, pg, pb, sr, sg, sb);
            case ECLIPSE_CORONA -> renderEclipseCorona(mat, vc, time, easedAlpha, emerge, pr, pg, pb, sr, sg, sb);
            case VOID_RIFT_FRACTURES -> renderVoidRiftFractures(mat, vc, time, easedAlpha, emerge, pr, pg, pb, sr, sg, sb);
            case MIRAGE_HEAT_SHIMMER -> renderMirageHeatShimmer(mat, vc, time, easedAlpha, emerge, pr, pg, pb, sr, sg, sb);
            case CLOUD_LIGHTNING_ARCS -> renderCloudLightningArcs(mat, vc, time, cloudWorldY, cameraY, easedAlpha, emerge, pr, pg, pb, sr, sg, sb);
            default -> {}
        }
    }

    /**
     * Crystalline polar parhelion ("sun-dog" / lunar ice halo) ring &amp; 4 cardinal prism glints
     * overhead for Biome 1 (Blue-Glacier Shelf) and Biome 4 (Crystalline Pack-Ice).
     */
    private static void renderGlacialIceHalo(
            Matrix4f mat, VertexConsumer vc, double time, float alpha, float emerge,
            float pr, float pg, float pb, float sr, float sg, float sb) {
        int segments = 48;
        float y = 78.0F + (1.0F - emerge) * 8.0F;
        float radialScale = Mth.lerp(emerge, 0.86F, 1.0F);
        float innerR = 38.0F * radialScale;
        float featherWidth = Mth.lerp(emerge, 7.5F, 4.5F) * radialScale;
        float outerR = innerR + featherWidth;
        float innerMistR = Math.max(0.0F, innerR - Mth.lerp(emerge, 4.0F, 1.8F) * radialScale);
        float ringAlpha = alpha * 0.28F;

        for (int i = 0; i < segments; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segments);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segments);
            float shimmer = 0.75F + 0.25F * Mth.sin((float) (time * 1.4D + a0 * 4.0F));
            float mix = 0.5F + 0.5F * Mth.cos(a0 * 2.0F);
            float r = Mth.lerp(mix, pr, sr);
            float g = Mth.lerp(mix, pg, sg);
            float b = Mth.lerp(mix, pb, sb);

            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            float crestA = ringAlpha * shimmer;

            emitDoubleSidedQuad(mat, vc,
                    c0 * innerMistR, y + 0.5F, s0 * innerMistR, r, g, b, 0.0F,
                    c1 * innerMistR, y + 0.5F, s1 * innerMistR, r, g, b, 0.0F,
                    c1 * innerR, y, s1 * innerR, r, g, b, crestA,
                    c0 * innerR, y, s0 * innerR, r, g, b, crestA);
            emitDoubleSidedQuad(mat, vc,
                    c0 * innerR, y, s0 * innerR, r, g, b, crestA,
                    c1 * innerR, y, s1 * innerR, r, g, b, crestA,
                    c1 * outerR, y + 1.5F, s1 * outerR, r, g, b, 0.0F,
                    c0 * outerR, y + 1.5F, s0 * outerR, r, g, b, 0.0F);
        }

        float glintR = 40.0F * radialScale;
        float glintHalfH = 4.5F * Mth.lerp(emerge, 0.45F, 1.0F);
        float glintHalfW = 3.2F * Mth.lerp(emerge, 0.45F, 1.0F);
        float coreR = Mth.lerp(emerge, pr, 1.0F);
        float coreG = Mth.lerp(emerge, pg, 1.0F);
        float coreB = Mth.lerp(emerge, pb, 1.0F);

        for (int k = 0; k < 4; k++) {
            float ang = (float) (k * Math.PI * 0.5D + time * 0.04D);
            float gx = Mth.cos(ang) * glintR;
            float gz = Mth.sin(ang) * glintR;
            float pulse = (0.65F + 0.35F * Mth.sin((float) (time * 2.2D + k))) * alpha * emerge * 0.48F;
            float tx = -Mth.sin(ang) * glintHalfW;
            float tz = Mth.cos(ang) * glintHalfW;

            emitDoubleSidedQuad(mat, vc,
                    gx, y + glintHalfH, gz, coreR, coreG, coreB, pulse,
                    gx + tx, y, gz + tz, pr, pg, pb, pulse * 0.55F,
                    gx, y - glintHalfH, gz, sr, sg, sb, pulse * 0.35F,
                    gx - tx, y, gz - tz, pr, pg, pb, pulse * 0.55F);
        }
    }

    /**
     * Undulating 3D polar northern-light curtains rippling smoothly across the upper sky dome.
     */
    private static void renderAuroraCurtains(
            Matrix4f mat, VertexConsumer vc, double time, float alpha, float emerge,
            float pr, float pg, float pb, float sr, float sg, float sb) {
        int ribbons = 3;
        int segments = 40;
        float altitudeLift = (1.0F - emerge) * 12.0F;
        float curtainHeight = 24.0F * Mth.lerp(emerge, 0.35F, 1.0F);
        float lowerFeather = 3.5F * Mth.lerp(emerge, 1.35F, 1.0F);
        float halfSpan = 115.0F * Mth.lerp(emerge, 0.72F, 1.0F);
        float waveScale = Mth.lerp(emerge, 0.65F, 1.0F);

        for (int band = 0; band < ribbons; band++) {
            float baseZOffset = (band - 1) * 34.0F * Mth.lerp(emerge, 0.85F, 1.0F);
            float baseY = 68.0F + band * 8.0F + altitudeLift;
            double phase = band * 2.1D;

            for (int i = 0; i < segments; i++) {
                float t0 = (i / (float) segments) * 2.0F - 1.0F;
                float t1 = ((i + 1) / (float) segments) * 2.0F - 1.0F;
                float edgeFade0 = 1.0F - t0 * t0;
                float edgeFade1 = 1.0F - t1 * t1;

                float x0 = t0 * halfSpan;
                float x1 = t1 * halfSpan;
                float z0 = baseZOffset + (Mth.sin((float) (t0 * 4.5F + time * 0.7D + phase)) * 16.0F
                        + Mth.cos((float) (t0 * 9.0F - time * 0.45D)) * 6.0F) * waveScale;
                float z1 = baseZOffset + (Mth.sin((float) (t1 * 4.5F + time * 0.7D + phase)) * 16.0F
                        + Mth.cos((float) (t1 * 9.0F - time * 0.45D)) * 6.0F) * waveScale;

                float a0 = alpha * 0.40F * edgeFade0 * (0.7F + 0.3F * Mth.sin((float) (t0 * 7.0F + time * 1.5D + phase)));
                float a1 = alpha * 0.40F * edgeFade1 * (0.7F + 0.3F * Mth.sin((float) (t1 * 7.0F + time * 1.5D + phase)));

                emitDoubleSidedQuad(mat, vc,
                        x0, baseY - lowerFeather, z0, pr, pg, pb, 0.0F,
                        x1, baseY - lowerFeather, z1, pr, pg, pb, 0.0F,
                        x1, baseY, z1, pr, pg, pb, a1,
                        x0, baseY, z0, pr, pg, pb, a0);
                emitDoubleSidedQuad(mat, vc,
                        x0, baseY, z0, pr, pg, pb, a0,
                        x1, baseY, z1, pr, pg, pb, a1,
                        x1, baseY + curtainHeight, z1, sr, sg, sb, 0.0F,
                        x0, baseY + curtainHeight, z0, sr, sg, sb, 0.0F);
            }
        }
    }

    /**
     * Celestial nebula arc &amp; twinkling starlight glints overhead for Astral biomes.
     */
    private static void renderAstralStardustVeil(
            Matrix4f mat, VertexConsumer vc, double time, float alpha, float emerge,
            float pr, float pg, float pb, float sr, float sg, float sb) {
        int segments = 36;
        float radius = 92.0F * Mth.lerp(emerge, 0.88F, 1.0F);
        float domeHeight = 76.0F + (1.0F - emerge) * 8.0F;
        float arcSpan = 2.4F * Mth.lerp(emerge, 0.58F, 1.0F);
        float halfWidth = 9.0F * Mth.lerp(emerge, 0.50F, 1.0F);
        float crestLift = 2.0F * emerge;
        float waveAmp = 22.0F * Mth.lerp(emerge, 0.70F, 1.0F);

        for (int i = 0; i < segments; i++) {
            float u0 = (i / (float) segments) - 0.5F;
            float u1 = ((i + 1) / (float) segments) - 0.5F;
            float ang0 = u0 * arcSpan;
            float ang1 = u1 * arcSpan;
            float fade0 = Mth.cos(u0 * (float) Math.PI);
            float fade1 = Mth.cos(u1 * (float) Math.PI);

            float x0 = Mth.sin(ang0) * radius;
            float y0 = Mth.cos(ang0) * domeHeight;
            float z0 = Mth.sin(ang0 * 2.0F + (float) (time * 0.2D)) * waveAmp;

            float x1 = Mth.sin(ang1) * radius;
            float y1 = Mth.cos(ang1) * domeHeight;
            float z1 = Mth.sin(ang1 * 2.0F + (float) (time * 0.2D)) * waveAmp;

            float spineA0 = alpha * 0.34F * fade0;
            float spineA1 = alpha * 0.34F * fade1;

            emitDoubleSidedQuad(mat, vc,
                    x0, y0, z0 - halfWidth, pr, pg, pb, 0.0F,
                    x1, y1, z1 - halfWidth, pr, pg, pb, 0.0F,
                    x1, y1 + crestLift, z1, sr, sg, sb, spineA1,
                    x0, y0 + crestLift, z0, sr, sg, sb, spineA0);
            emitDoubleSidedQuad(mat, vc,
                    x0, y0 + crestLift, z0, sr, sg, sb, spineA0,
                    x1, y1 + crestLift, z1, sr, sg, sb, spineA1,
                    x1, y1, z1 + halfWidth, pr, pg, pb, 0.0F,
                    x0, y0, z0 + halfWidth, pr, pg, pb, 0.0F);
        }
    }

    /**
     * Fallback high-zenith coronal eclipse halo (used only if a custom profile explicitly bypasses
     * {@link BiomeEclipseMode}).
     */
    private static void renderEclipseCorona(
            Matrix4f mat, VertexConsumer vc, double time, float alpha, float emerge,
            float pr, float pg, float pb, float sr, float sg, float sb) {
        if (!EntropicaConfig.safeGetEnableBiomeEclipseEffects()) {
            return;
        }
        float scaled = BiomeAtmosphereClientManager.computeScaledEclipseAlpha(
                alpha, EntropicaConfig.safeGetBiomeEclipseEffectMultiplier()
        ) * ShaderModCompatBridge.getEclipseShaderScale();
        if (scaled <= 1.0E-4F) {
            return;
        }
        int segments = 40;
        float y = 82.0F + (1.0F - emerge) * 7.0F;
        float radialScale = Mth.lerp(emerge, 0.68F, 1.0F);
        float innerR = 14.0F * radialScale;
        float innerMistR = Math.max(0.0F, innerR - 2.5F * radialScale);
        float outerR = Mth.lerp(emerge, innerR + 5.5F, 26.0F);
        float flareAmp = 4.5F * emerge;
        float coronaAlpha = scaled * 0.55F;

        for (int i = 0; i < segments; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segments);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segments);
            float flare0 = outerR + flareAmp * Mth.sin((float) (a0 * 7.0F + time * 1.2D));
            float flare1 = outerR + flareAmp * Mth.sin((float) (a1 * 7.0F + time * 1.2D));

            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);

            emitDoubleSidedQuad(mat, vc,
                    c0 * innerMistR, y + 0.3F, s0 * innerMistR, sr, sg, sb, 0.0F,
                    c1 * innerMistR, y + 0.3F, s1 * innerMistR, sr, sg, sb, 0.0F,
                    c1 * innerR, y, s1 * innerR, sr, sg, sb, coronaAlpha,
                    c0 * innerR, y, s0 * innerR, sr, sg, sb, coronaAlpha);
            emitDoubleSidedQuad(mat, vc,
                    c0 * innerR, y, s0 * innerR, sr, sg, sb, coronaAlpha,
                    c1 * innerR, y, s1 * innerR, sr, sg, sb, coronaAlpha,
                    c1 * flare1, y - 1.0F, s1 * flare1, pr, pg, pb, 0.0F,
                    c0 * flare0, y - 1.0F, s0 * flare0, pr, pg, pb, 0.0F);
        }
    }

    /**
     * Jagged high-altitude dimensional violet rift seams for Null-U / Void-Cracked biomes.
     */
    private static void renderVoidRiftFractures(
            Matrix4f mat, VertexConsumer vc, double time, float alpha, float emerge,
            float pr, float pg, float pb, float sr, float sg, float sb) {
        float altitudeLift = (1.0F - emerge) * 8.0F;
        float halfLen = 24.0F * Mth.lerp(emerge, 0.28F, 1.0F);
        float maxHalfWidth = 2.2F * Mth.lerp(emerge, 0.35F, 1.0F);
        float jagScale = Mth.lerp(emerge, 0.45F, 1.0F);

        for (int crack = 0; crack < 3; crack++) {
            float baseAng = (float) (crack * 2.09D + 0.4D);
            float cx = Mth.cos(baseAng) * 52.0F;
            float cz = Mth.sin(baseAng) * 52.0F;
            float dirX = -Mth.sin(baseAng);
            float dirZ = Mth.cos(baseAng);
            float pulse = (0.65F + 0.35F * Mth.sin((float) (time * 1.8D + crack * 1.7D))) * alpha * 0.48F;
            float y = 74.0F + crack * 4.0F + altitudeLift;

            int segs = 10;
            for (int s = 0; s < segs; s++) {
                float u0 = (s / (float) segs) * 2.0F - 1.0F;
                float u1 = ((s + 1) / (float) segs) * 2.0F - 1.0F;
                float w0 = (1.0F - u0 * u0) * maxHalfWidth;
                float w1 = (1.0F - u1 * u1) * maxHalfWidth;
                float jag0 = Mth.sin(s * 2.3F + crack) * 2.5F * jagScale;
                float jag1 = Mth.sin((s + 1) * 2.3F + crack) * 2.5F * jagScale;

                float x0 = cx + dirX * (u0 * halfLen) + dirZ * jag0;
                float z0 = cz + dirZ * (u0 * halfLen) - dirX * jag0;
                float x1 = cx + dirX * (u1 * halfLen) + dirZ * jag1;
                float z1 = cz + dirZ * (u1 * halfLen) - dirX * jag1;

                float tipFade0 = 1.0F - u0 * u0;
                float tipFade1 = 1.0F - u1 * u1;

                emitDoubleSidedQuad(mat, vc,
                        x0, y - w0, z0, pr, pg, pb, 0.0F,
                        x1, y - w1, z1, pr, pg, pb, 0.0F,
                        x1, y, z1, sr, sg, sb, pulse * tipFade1,
                        x0, y, z0, sr, sg, sb, pulse * tipFade0);
                emitDoubleSidedQuad(mat, vc,
                        x0, y, z0, sr, sg, sb, pulse * tipFade0,
                        x1, y, z1, sr, sg, sb, pulse * tipFade1,
                        x1, y + w1, z1, pr, pg, pb, 0.0F,
                        x0, y + w0, z0, pr, pg, pb, 0.0F);
            }
        }
    }

    /**
     * Shimmering warm horizon heat-haze ribbons for Mirage biomes.
     */
    private static void renderMirageHeatShimmer(
            Matrix4f mat, VertexConsumer vc, double time, float alpha, float emerge,
            float pr, float pg, float pb, float sr, float sg, float sb) {
        int segments = 48;
        float radius = 84.0F * Mth.lerp(emerge, 0.94F, 1.0F);
        float baseY = Mth.lerp(emerge, 3.5F, 6.0F);
        float waveAmp = 2.2F * Mth.lerp(emerge, 0.35F, 1.0F);
        float halfH = 3.8F * Mth.lerp(emerge, 0.45F, 1.0F);

        for (int i = 0; i < segments; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segments);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segments);
            float y0 = baseY + waveAmp * Mth.sin((float) (a0 * 8.0F + time * 2.4D));
            float y1 = baseY + waveAmp * Mth.sin((float) (a1 * 8.0F + time * 2.4D));
            float shimmer0 = alpha * 0.16F * (0.65F + 0.35F * Mth.cos((float) (a0 * 5.0F - time * 1.9D)));
            float shimmer1 = alpha * 0.16F * (0.65F + 0.35F * Mth.cos((float) (a1 * 5.0F - time * 1.9D)));

            float x0 = Mth.cos(a0) * radius, z0 = Mth.sin(a0) * radius;
            float x1 = Mth.cos(a1) * radius, z1 = Mth.sin(a1) * radius;

            emitDoubleSidedQuad(mat, vc,
                    x0, y0 - halfH, z0, sr, sg, sb, 0.0F,
                    x1, y1 - halfH, z1, sr, sg, sb, 0.0F,
                    x1, y1, z1, pr, pg, pb, shimmer1,
                    x0, y0, z0, pr, pg, pb, shimmer0);
            emitDoubleSidedQuad(mat, vc,
                    x0, y0, z0, pr, pg, pb, shimmer0,
                    x1, y1, z1, pr, pg, pb, shimmer1,
                    x1, y1 + halfH, z1, sr, sg, sb, 0.0F,
                    x0, y0 + halfH, z0, sr, sg, sb, 0.0F);
        }
    }

    // =========================================================================
    // Cloud-to-Cloud Lightning 2.0: Multi-Deck 3-Phase Inter-Cloud Discharges
    // =========================================================================

    /**
     * Multi-deck inter-cloud lightning renderer (Static Ice-Plains, Storm-Swept Icebergs,
     * Lightning Peak, Storm-Swept Ridges):
     * <ul>
     *   <li>Anchors 6 asynchronous storm cells across 3 staggered cloud-anvil strata dynamically
     *       relative to world cloud altitude ({@link #computeCloudDeckStratumY}).</li>
     *   <li>Renders distinct internal storm-cloud illumination pillows for both Source Anvil A
     *       (pre-glowing before arc launch) and Destination Anvil B (surging on arrival).</li>
     *   <li>Animates 3-phase discharge physics: propagating stepped leader ({@code 0 -> 25%}),
     *       triple-layered white-hot return stroke + sheet-flash ({@code 25 -> 58%}), and
     *       flickering 2nd/3rd-order dendritic branches + spider-lightning tendrils ({@code 58 -> 100%}).</li>
     * </ul>
     */
    private static void renderCloudLightningArcs(
            Matrix4f mat, VertexConsumer vc, double time, double cloudWorldY, double cameraY,
            float alpha, float emerge,
            float pr, float pg, float pb, float sr, float sg, float sb) {
        if (!EntropicaConfig.safeGetEnableBiomeCloudLightning()) {
            return;
        }
        float sliderMult = EntropicaConfig.safeGetBiomeCloudLightningMultiplier();
        if (sliderMult <= 0.001F) {
            return;
        }
        float effectiveAlpha = BiomeAtmosphereClientManager.computeScaledCloudLightningAlpha(alpha, sliderMult)
                * ShaderModCompatBridge.getCloudLightningShaderScale();
        if (effectiveAlpha <= 0.003F) {
            return;
        }

        float spanScale = Mth.lerp(emerge, 0.52F, 1.0F);
        float baseRibbonW = 1.45F * Mth.lerp(emerge, 0.45F, 1.0F);
        float jagScale = Mth.lerp(emerge, 0.55F, 1.0F);

        // Incandescent white-hot return-stroke core color & electric plasma sheath color
        float hotR = Mth.lerp(0.68F, sr, 1.0F);
        float hotG = Mth.lerp(0.68F, sg, 1.0F);
        float hotB = Mth.lerp(0.68F, sb, 1.0F);
        float sheathR = Mth.lerp(0.45F, pr, sr);
        float sheathG = Mth.lerp(0.45F, pg, sg);
        float sheathB = Mth.lerp(0.45F, pb, sb);

        int stormCells = 6;
        for (int cell = 0; cell < stormCells; cell++) {
            // Asynchronous period per storm cell; active discharge occupies ~44% of each cycle
            double cycleRate = 0.44D + cell * 0.073D;
            double cyclePos = time * cycleRate + cell * 1.618D;
            int strikeIndex = (int) Math.floor(cyclePos);
            float cycleFrac = (float) (cyclePos - strikeIndex);

            float activeWindow = 0.44F;
            if (cycleFrac >= activeWindow) {
                continue;
            }
            float strikeProgress = cycleFrac / activeWindow; // [0.0 .. 1.0]
            int boltSeed = strikeIndex * 131 + cell * 53 + 17;

            // Stagger across 3 cloud-anvil decks anchored to world cloud height
            int stratumA = cell % 3;
            int stratumB = (cell + 1 + (Math.abs(boltSeed) & 1)) % 3;
            float yA = computeCloudDeckStratumY(cloudWorldY, cameraY, stratumA, emerge);
            float yB = computeCloudDeckStratumY(cloudWorldY, cameraY, stratumB, emerge);

            // Distribute storm cells across both overhead zenith banks and dramatic mid-horizon banks
            float baseAzim = (float) (cell * (Math.PI * 2.0D / stormCells) + 0.31D + arcHashOffset(boltSeed, 1) * 0.42F);
            float radialBand = (cell % 2 == 0 ? 44.0F : 76.0F) + arcHashOffset(boltSeed, 2) * 10.0F;
            radialBand *= Mth.lerp(emerge, 0.86F, 1.0F);

            float midX = Mth.cos(baseAzim) * radialBand;
            float midZ = Mth.sin(baseAzim) * radialBand;

            // Inter-cloud chord angle (jumps tangentially & obliquely between Cloud Cell A and Cloud Cell B)
            float chordAng = baseAzim + ((float) Math.PI * 0.48F) + arcHashOffset(boltSeed, 3) * 0.58F;
            float dirX = Mth.cos(chordAng);
            float dirZ = Mth.sin(chordAng);
            float perpX = -dirZ;
            float perpZ = dirX;

            float halfSpan = (20.0F + (cell % 3) * 5.5F + Math.abs(arcHashOffset(boltSeed, 4)) * 5.0F) * spanScale;
            float ax = midX - dirX * halfSpan;
            float az = midZ - dirZ * halfSpan;
            float bx = midX + dirX * halfSpan;
            float bz = midZ + dirZ * halfSpan;

            float leaderFront = computeSteppedLeaderFront(strikeProgress);
            float returnEnv = computeReturnStrokeEnvelope(strikeProgress);
            float flicker = 0.72F + 0.28F * Mth.sin((float) (time * 24.0D + cell * 3.7D));

            // 1. Source Cloud A & Destination Cloud B Internal Anvil Illumination Pillows
            float preChargeA = BiomeTransitionMath.smoothstep(0.0F, 0.16F, strikeProgress)
                    * (1.0F - BiomeTransitionMath.smoothstep(0.55F, 0.96F, strikeProgress));
            float pillowAlphaA = effectiveAlpha * emerge * Mth.clamp(0.38F * preChargeA + 0.62F * returnEnv, 0.0F, 1.0F) * 0.34F;

            float arrivalB = BiomeTransitionMath.smoothstep(0.16F, 0.28F, strikeProgress)
                    * (1.0F - BiomeTransitionMath.smoothstep(0.62F, 1.0F, strikeProgress));
            float pillowAlphaB = effectiveAlpha * emerge * Mth.clamp(0.30F * arrivalB + 0.70F * returnEnv, 0.0F, 1.0F) * 0.36F;

            float anvilRadius = (15.5F + (cell % 2) * 3.5F) * spanScale;
            emitStormAnvilPillow(mat, vc, ax, yA + 0.9F, az, anvilRadius,
                    sheathR, sheathG, sheathB, pr, pg, pb, pillowAlphaA);
            emitStormAnvilPillow(mat, vc, bx, yB + 0.9F, bz, anvilRadius * 1.08F,
                    hotR, hotG, hotB, pr, pg, pb, pillowAlphaB);

            // Brief upper-sky sheet-flash bridging between Anvil A & Anvil B during peak return stroke
            if (returnEnv > 0.35F) {
                float sheetAlpha = effectiveAlpha * emerge * (returnEnv - 0.35F) * 0.20F * flicker;
                float sheetW = 14.0F * spanScale;
                float midY = 0.5F * (yA + yB) + 2.2F;
                emitDoubleSidedQuad(mat, vc,
                        ax, yA + 1.8F, az, pr, pg, pb, 0.0F,
                        midX + perpX * sheetW, midY, midZ + perpZ * sheetW, pr, pg, pb, 0.0F,
                        bx, yB + 1.8F, bz, sr, sg, sb, sheetAlpha * 0.65F,
                        midX, midY - 0.5F, midZ, sr, sg, sb, sheetAlpha);
                emitDoubleSidedQuad(mat, vc,
                        ax, yA + 1.8F, az, pr, pg, pb, 0.0F,
                        midX, midY - 0.5F, midZ, sr, sg, sb, sheetAlpha,
                        bx, yB + 1.8F, bz, sr, sg, sb, sheetAlpha * 0.65F,
                        midX - perpX * sheetW, midY, midZ - perpZ * sheetW, pr, pg, pb, 0.0F);
            }

            // 2. Main Inter-Cloud Trunk (Stepped Leader -> Triple-Layered Return Stroke)
            int segs = 14;
            float prevX = ax, prevY = yA, prevZ = az;

            for (int s = 1; s <= segs; s++) {
                float uPrev = (s - 1) / (float) segs;
                float uCur = s / (float) segs;

                float endPin = 4.0F * uCur * (1.0F - uCur); // 0 at cloud anchors A & B, 1 at mid-span
                float latJag = (s == segs) ? 0.0F
                        : arcHashOffset(boltSeed, s * 5 + 7) * 5.8F * jagScale * (0.30F + 0.70F * endPin);
                float vertJag = (s == segs) ? 0.0F
                        : arcHashOffset(boltSeed, s * 5 + 13) * 2.6F * jagScale * (0.35F + 0.65F * endPin);

                float curX = Mth.lerp(uCur, ax, bx) + perpX * latJag;
                float curZ = Mth.lerp(uCur, az, bz) + perpZ * latJag;
                float curY = Mth.lerp(uCur, yA, yB) + vertJag;

                if (uPrev < leaderFront) {
                    float segFrac = Mth.clamp((leaderFront - uPrev) / (uCur - uPrev), 0.0F, 1.0F);
                    float drawX = Mth.lerp(segFrac, prevX, curX);
                    float drawY = Mth.lerp(segFrac, prevY, curY);
                    float drawZ = Mth.lerp(segFrac, prevZ, curZ);
                    float uDraw = Mth.lerp(segFrac, uPrev, uCur);

                    float anchorTaper0 = 0.42F + 0.58F * Mth.sin(uPrev * (float) Math.PI);
                    float anchorTaper1 = 0.42F + 0.58F * Mth.sin(uDraw * (float) Math.PI);

                    if (strikeProgress < 0.25F) {
                        // Phase A: Propagating stepped leader filament + bright ionized leader tip
                        boolean isTipSeg = (segFrac < 0.999F || uCur >= leaderFront - 0.08F);
                        float leaderA0 = effectiveAlpha * emerge * 0.48F * anchorTaper0;
                        float leaderA1 = effectiveAlpha * emerge * (isTipSeg ? 0.86F : 0.52F) * anchorTaper1;
                        float lw0 = baseRibbonW * 0.52F;
                        float lw1 = baseRibbonW * (isTipSeg ? 0.78F : 0.52F);
                        emitArcRibbonSegment(mat, vc,
                                prevX, prevY, prevZ, lw0, leaderA0,
                                drawX, drawY, drawZ, lw1, leaderA1,
                                perpX, perpZ, hotR, hotG, hotB, pr, pg, pb);
                    } else {
                        // Phase B & C: Triple-layered Return Stroke (wide halo + plasma sheath + white-hot core)
                        float bead0 = 0.78F + 0.22F * Mth.sin((float) (time * 28.0D + s * 1.7F));
                        float bead1 = 0.78F + 0.22F * Mth.sin((float) (time * 28.0D + (s + 1) * 1.7F));
                        float strokeA0 = Mth.clamp(effectiveAlpha * emerge * returnEnv * flicker * anchorTaper0 * bead0 * 0.92F, 0.0F, 1.0F);
                        float strokeA1 = Mth.clamp(effectiveAlpha * emerge * returnEnv * flicker * anchorTaper1 * bead1 * 0.92F, 0.0F, 1.0F);

                        if (strokeA0 > 0.004F || strokeA1 > 0.004F) {
                            float w0 = baseRibbonW * (0.55F + 0.45F * anchorTaper0);
                            float w1 = baseRibbonW * (0.55F + 0.45F * anchorTaper1);

                            // Layer 1: Wide atmospheric plasma halo
                            emitArcRibbonSegment(mat, vc,
                                    prevX, prevY, prevZ, w0 * 2.75F, strokeA0 * 0.26F,
                                    drawX, drawY, drawZ, w1 * 2.75F, strokeA1 * 0.26F,
                                    perpX, perpZ, pr, pg, pb, pr, pg, pb);
                            // Layer 2: Vivid electric plasma sheath
                            emitArcRibbonSegment(mat, vc,
                                    prevX, prevY, prevZ, w0 * 1.28F, strokeA0 * 0.68F,
                                    drawX, drawY, drawZ, w1 * 1.28F, strokeA1 * 0.68F,
                                    perpX, perpZ, sheathR, sheathG, sheathB, pr, pg, pb);
                            // Layer 3: Narrow white-hot incandescent core
                            emitArcRibbonSegment(mat, vc,
                                    prevX, prevY, prevZ, w0 * 0.44F, strokeA0,
                                    drawX, drawY, drawZ, w1 * 0.44F, strokeA1,
                                    perpX, perpZ, hotR, hotG, hotB, sr, sg, sb);
                        }
                    }
                }

                // 3. Multi-Generation Dendritic Branches (2nd & 3rd order forks off s == 4, 7, 10)
                if ((s == 4 || s == 7 || s == 10) && leaderFront > uCur + 0.04F) {
                    float branchReach = Mth.clamp((leaderFront - uCur) / 0.28F, 0.0F, 1.0F);
                    float branchEnv = (strikeProgress < 0.25F)
                            ? (0.42F * branchReach)
                            : (returnEnv * (0.75F + 0.25F * Mth.sin((float) (time * 31.0D + s * 2.1D))));
                    float branchAlpha = effectiveAlpha * emerge * branchEnv * 0.72F;

                    if (branchAlpha > 0.006F) {
                        float side = ((s == 7) ? -1.0F : 1.0F) * (arcHashOffset(boltSeed, s * 11) >= 0.0F ? 1.0F : -1.0F);
                        emitDendriticBranch(
                                mat, vc, boltSeed + s * 29,
                                curX, curY, curZ,
                                dirX, dirZ, perpX, perpZ, side,
                                spanScale, jagScale, baseRibbonW * 0.62F,
                                branchReach, branchAlpha,
                                hotR, hotG, hotB, sheathR, sheathG, sheathB, pr, pg, pb
                        );
                    }
                }

                prevX = curX;
                prevY = curY;
                prevZ = curZ;
            }

            // 4. Intra-Cloud Spider-Lightning Tendrils Crawling Across Destination Anvil B
            if (strikeProgress >= 0.24F && returnEnv > 0.08F) {
                float spiderCrawl = BiomeTransitionMath.smoothstep(0.24F, 0.56F, strikeProgress);
                float spiderAlpha = effectiveAlpha * emerge * returnEnv * 0.54F * flicker;
                if (spiderAlpha > 0.006F) {
                    for (int sp = 0; sp < 3; sp++) {
                        float spAng = chordAng + (sp - 1) * 0.92F + arcHashOffset(boltSeed, 71 + sp) * 0.28F;
                        float sdx = Mth.cos(spAng), sdz = Mth.sin(spAng);
                        float spx = -sdz, spz = sdx;
                        float spLen = (9.5F + sp * 2.5F) * spanScale * spiderCrawl;
                        int spSegs = 4;
                        float sxPrev = bx, syPrev = yB, szPrev = bz;
                        for (int k = 1; k <= spSegs; k++) {
                            float kt = k / (float) spSegs;
                            float ktPrev = (k - 1) / (float) spSegs;
                            float sj = arcHashOffset(boltSeed + sp * 41, k * 9) * 1.8F * jagScale;
                            float sxCur = bx + sdx * (kt * spLen) + spx * sj;
                            float szCur = bz + sdz * (kt * spLen) + spz * sj;
                            float syCur = yB + 0.35F * kt + arcHashOffset(boltSeed + sp * 43, k * 7) * 0.65F * jagScale;

                            emitArcRibbonSegment(mat, vc,
                                    sxPrev, syPrev, szPrev, baseRibbonW * 0.42F * (1.0F - 0.55F * ktPrev), spiderAlpha * (1.0F - ktPrev),
                                    sxCur, syCur, szCur, baseRibbonW * 0.42F * (1.0F - 0.55F * kt), spiderAlpha * (1.0F - kt),
                                    spx, spz, hotR, hotG, hotB, pr, pg, pb);
                            sxPrev = sxCur;
                            syPrev = syCur;
                            szPrev = szCur;
                        }
                    }
                }
            }
        }
    }

    private static void emitStormAnvilPillow(
            Matrix4f mat, VertexConsumer vc,
            float cx, float cy, float cz, float outerR,
            float coreR, float coreG, float coreB,
            float edgeR, float edgeG, float edgeB,
            float peakAlpha) {
        if (peakAlpha <= 0.003F) {
            return;
        }
        int ringSegs = 12;
        float midR = outerR * 0.46F;
        float midAlpha = peakAlpha * 0.62F;

        for (int i = 0; i < ringSegs; i++) {
            float a0 = (float) (i * Math.PI * 2.0D / ringSegs);
            float a1 = (float) ((i + 1) * Math.PI * 2.0D / ringSegs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);

            // Inner ionized storm-anvil heart
            emitDoubleSidedQuad(mat, vc,
                    cx, cy - 0.35F, cz, coreR, coreG, coreB, peakAlpha,
                    cx, cy - 0.35F, cz, coreR, coreG, coreB, peakAlpha,
                    cx + c1 * midR, cy, cz + s1 * midR, edgeR, edgeG, edgeB, midAlpha,
                    cx + c0 * midR, cy, cz + s0 * midR, edgeR, edgeG, edgeB, midAlpha);

            // Wide diffuse anvil cloud-underside halo
            emitDoubleSidedQuad(mat, vc,
                    cx + c0 * midR, cy, cz + s0 * midR, edgeR, edgeG, edgeB, midAlpha,
                    cx + c1 * midR, cy, cz + s1 * midR, edgeR, edgeG, edgeB, midAlpha,
                    cx + c1 * outerR, cy + 0.85F, cz + s1 * outerR, edgeR, edgeG, edgeB, 0.0F,
                    cx + c0 * outerR, cy + 0.85F, cz + s0 * outerR, edgeR, edgeG, edgeB, 0.0F);
        }
    }

    private static void emitDendriticBranch(
            Matrix4f mat, VertexConsumer vc, int branchSeed,
            float rootX, float rootY, float rootZ,
            float dirX, float dirZ, float perpX, float perpZ, float sideSign,
            float spanScale, float jagScale, float rootWidth,
            float reach, float alpha,
            float hotR, float hotG, float hotB,
            float sheathR, float sheathG, float sheathB,
            float haloR, float haloG, float haloB) {
        float bDirX = dirX * 0.68F + perpX * (0.73F * sideSign);
        float bDirZ = dirZ * 0.68F + perpZ * (0.73F * sideSign);
        float bPerpX = -bDirZ;
        float bPerpZ = bDirX;

        float branchLen = (12.5F + Math.abs(arcHashOffset(branchSeed, 2)) * 5.0F) * spanScale * reach;
        int bSegs = 5;
        float bxPrev = rootX, byPrev = rootY, bzPrev = rootZ;

        for (int bs = 1; bs <= bSegs; bs++) {
            float btPrev = (bs - 1) / (float) bSegs;
            float bt = bs / (float) bSegs;
            float bJag = arcHashOffset(branchSeed, bs * 7 + 3) * 2.4F * jagScale;
            float bxCur = rootX + bDirX * (bt * branchLen) + bPerpX * bJag;
            float bzCur = rootZ + bDirZ * (bt * branchLen) + bPerpZ * bJag;
            float byCur = rootY - bt * 2.1F + arcHashOffset(branchSeed, bs * 11 + 5) * 0.95F * jagScale;

            float ba0 = alpha * (1.0F - btPrev * 0.88F);
            float ba1 = alpha * (1.0F - bt * 0.95F);
            float bw0 = rootWidth * (1.0F - btPrev * 0.62F);
            float bw1 = rootWidth * (1.0F - bt * 0.68F);

            emitArcRibbonSegment(mat, vc,
                    bxPrev, byPrev, bzPrev, bw0 * 1.65F, ba0 * 0.35F,
                    bxCur, byCur, bzCur, bw1 * 1.65F, ba1 * 0.35F,
                    bPerpX, bPerpZ, sheathR, sheathG, sheathB, haloR, haloG, haloB);
            emitArcRibbonSegment(mat, vc,
                    bxPrev, byPrev, bzPrev, bw0 * 0.58F, ba0,
                    bxCur, byCur, bzCur, bw1 * 0.58F, ba1,
                    bPerpX, bPerpZ, hotR, hotG, hotB, sheathR, sheathG, sheathB);

            // 3rd-order fine dendritic sub-twig splitting off bs == 3
            if (bs == 3 && reach > 0.55F) {
                float subSign = -sideSign;
                float sDirX = bDirX * 0.64F + bPerpX * (0.76F * subSign);
                float sDirZ = bDirZ * 0.64F + bPerpZ * (0.76F * subSign);
                float sPerpX = -sDirZ;
                float sPerpZ = sDirX;
                float subLen = 6.2F * spanScale * ((reach - 0.55F) / 0.45F);

                float txMid = bxCur + sDirX * (subLen * 0.5F) + sPerpX * (arcHashOffset(branchSeed, 31) * 1.1F * jagScale);
                float tzMid = bzCur + sDirZ * (subLen * 0.5F) + sPerpZ * (arcHashOffset(branchSeed, 31) * 1.1F * jagScale);
                float tyMid = byCur - 0.8F;

                float txEnd = bxCur + sDirX * subLen + sPerpX * (arcHashOffset(branchSeed, 37) * 1.4F * jagScale);
                float tzEnd = bzCur + sDirZ * subLen + sPerpZ * (arcHashOffset(branchSeed, 37) * 1.4F * jagScale);
                float tyEnd = byCur - 1.7F;

                float twigA = ba1 * 0.75F;
                float twigW = bw1 * 0.52F;
                emitArcRibbonSegment(mat, vc,
                        bxCur, byCur, bzCur, twigW, twigA,
                        txMid, tyMid, tzMid, twigW * 0.65F, twigA * 0.55F,
                        sPerpX, sPerpZ, hotR, hotG, hotB, haloR, haloG, haloB);
                emitArcRibbonSegment(mat, vc,
                        txMid, tyMid, tzMid, twigW * 0.65F, twigA * 0.55F,
                        txEnd, tyEnd, tzEnd, twigW * 0.30F, 0.0F,
                        sPerpX, sPerpZ, sheathR, sheathG, sheathB, haloR, haloG, haloB);
            }

            bxPrev = bxCur;
            byPrev = byCur;
            bzPrev = bzCur;
        }
    }

    private static void emitArcRibbonSegment(
            Matrix4f mat, VertexConsumer vc,
            float x0, float y0, float z0, float w0, float a0,
            float x1, float y1, float z1, float w1, float a1,
            float perpX, float perpZ,
            float cr, float cg, float cb,
            float er, float eg, float eb) {
        // Horizontal cloud-plane feathered ribbon (clearly visible looking straight up!)
        emitDoubleSidedQuad(mat, vc,
                x0 - perpX * w0, y0, z0 - perpZ * w0, er, eg, eb, 0.0F,
                x1 - perpX * w1, y1, z1 - perpZ * w1, er, eg, eb, 0.0F,
                x1, y1, z1, cr, cg, cb, a1,
                x0, y0, z0, cr, cg, cb, a0);
        emitDoubleSidedQuad(mat, vc,
                x0, y0, z0, cr, cg, cb, a0,
                x1, y1, z1, cr, cg, cb, a1,
                x1 + perpX * w1, y1, z1 + perpZ * w1, er, eg, eb, 0.0F,
                x0 + perpX * w0, y0, z0 + perpZ * w0, er, eg, eb, 0.0F);

        // Crossed vertical feather so oblique horizon angles also see full volumetric thickness
        float vw0 = w0 * 0.75F;
        float vw1 = w1 * 0.75F;
        emitDoubleSidedQuad(mat, vc,
                x0, y0 - vw0, z0, er, eg, eb, 0.0F,
                x1, y1 - vw1, z1, er, eg, eb, 0.0F,
                x1, y1, z1, cr, cg, cb, a1 * 0.85F,
                x0, y0, z0, cr, cg, cb, a0 * 0.85F);
        emitDoubleSidedQuad(mat, vc,
                x0, y0, z0, cr, cg, cb, a0 * 0.85F,
                x1, y1, z1, cr, cg, cb, a1 * 0.85F,
                x1, y1 + vw1, z1, er, eg, eb, 0.0F,
                x0, y0 + vw0, z0, er, eg, eb, 0.0F);
    }

    private static float arcHashOffset(int seed, int index) {
        int h = seed * 374761393 + index * 668265263;
        h = (h ^ (h >> 13)) * 1274126177;
        h = h ^ (h >> 16);
        return ((h & 0xFFFF) / 32767.5F) - 1.0F;
    }

    private static void emitDoubleSidedQuad(
            Matrix4f mat, VertexConsumer vc,
            float x0, float y0, float z0, float r0, float g0, float b0, float a0,
            float x1, float y1, float z1, float r1, float g1, float b1, float a1,
            float x2, float y2, float z2, float r2, float g2, float b2, float a2,
            float x3, float y3, float z3, float r3, float g3, float b3, float a3) {
        // Front face
        vertex(mat, vc, x0, y0, z0, r0, g0, b0, a0, 0.0F, 0.0F);
        vertex(mat, vc, x1, y1, z1, r1, g1, b1, a1, 1.0F, 0.0F);
        vertex(mat, vc, x2, y2, z2, r2, g2, b2, a2, 1.0F, 1.0F);
        vertex(mat, vc, x3, y3, z3, r3, g3, b3, a3, 0.0F, 1.0F);
        // Back face (visible looking upward from below)
        vertex(mat, vc, x3, y3, z3, r3, g3, b3, a3, 0.0F, 1.0F);
        vertex(mat, vc, x2, y2, z2, r2, g2, b2, a2, 1.0F, 1.0F);
        vertex(mat, vc, x1, y1, z1, r1, g1, b1, a1, 1.0F, 0.0F);
        vertex(mat, vc, x0, y0, z0, r0, g0, b0, a0, 0.0F, 0.0F);
    }

    private static void vertex(
            Matrix4f mat, VertexConsumer vc,
            float x, float y, float z,
            float r, float g, float b, float a,
            float u, float v) {
        vc.addVertex(mat, x, y, z)
                .setColor(Mth.clamp(r, 0.0F, 1.0F), Mth.clamp(g, 0.0F, 1.0F), Mth.clamp(b, 0.0F, 1.0F), Mth.clamp(a, 0.0F, 1.0F))
                .setUv(u, v)
                .setOverlay(NO_OVERLAY)
                .setLight(FULL_LIGHT)
                .setNormal(0.0F, -1.0F, 0.0F);
    }
}
