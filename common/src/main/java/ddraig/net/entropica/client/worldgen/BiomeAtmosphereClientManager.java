package ddraig.net.entropica.client.worldgen;

import ddraig.net.entropica.client.particle.TimedTintableParticleOption;
import ddraig.net.entropica.config.EntropicaBiome;
import ddraig.net.entropica.config.EntropicaConfig;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModParticles;
import ddraig.net.entropica.worldgen.biome.BiomeAtmosphereProfile;
import ddraig.net.entropica.worldgen.biome.BiomeEclipseMode;
import ddraig.net.entropica.worldgen.biome.BiomeSunMode;
import ddraig.net.entropica.worldgen.biome.BiomeTransitionMath;
import ddraig.net.entropica.worldgen.biome.EntropicaBiomeAtmospheres;
import ddraig.net.entropica.worldgen.biome.SkyPhenomenonType;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.function.Supplier;

/**
 * Smooth client-side atmosphere state interpolator and wind-drifted ambient particle emitter.
 *
 * <p>Uses a continuous 2D 5x5 sub-block Gaussian spatial kernel ({@link BiomeTransitionMath}) paired
 * with frame-rate-independent exponential temporal smoothing and sub-tick interpolation so fog
 * distances, held-light fog relief, day/night fog &amp; sky colors, star brightness boosts, ambient
 * biome particles, and overhead sky phenomena transition seamlessly between vanilla/non-effect
 * biomes and custom Entropica biomes with zero staircase jumps or single-block pops, while remaining
 * 100% compatible with Sodium and Iris/Oculus shaderpacks.</p>
 */
public final class BiomeAtmosphereClientManager {
    // Exponential smoothing rates (per 20-TPS game tick)
    private static final float FOG_BLEND_SMOOTH_RATE = 0.12F;
    private static final float FOG_DIST_SMOOTH_RATE = 0.14F;
    private static final float LIGHT_RELIEF_SMOOTH_RATE = 0.16F;
    private static final float COLOR_SMOOTH_RATE = 0.14F;
    private static final float STAR_SMOOTH_RATE = 0.12F;
    private static final float PHENOMENON_IN_RATE = 0.10F;
    private static final float PHENOMENON_OUT_RATE = 0.11F;
    private static final float PHENOMENON_COLOR_RATE = 0.14F;
    private static final float ECLIPSE_IN_RATE = 0.09F;
    private static final float ECLIPSE_OUT_RATE = 0.10F;
    private static final float ECLIPSE_COLOR_RATE = 0.13F;
    private static final float SUN_HIDE_IN_RATE = 0.09F;
    private static final float SUN_HIDE_OUT_RATE = 0.10F;

    // Frame-delta channels for render hooks without an explicit DeltaTracker parameter
    private static final int CHANNEL_FOG_COLOR = 0;
    private static final int CHANNEL_SKY_COLOR = 1;
    private static final int CHANNEL_STAR_BOOST = 2;
    private static final long[] LAST_CHANNEL_NANOS = new long[3];

    // Active client level tracker (resets stale atmosphere state across dimension/world changes)
    private static WeakReference<ClientLevel> activeLevelRef = null;

    // Reusable zero-allocation 5x5 spatial neighborhood cache on the client thread
    private static final int[] SAMPLE_BX = new int[BiomeTransitionMath.KERNEL_SAMPLE_COUNT];
    private static final int[] SAMPLE_BZ = new int[BiomeTransitionMath.KERNEL_SAMPLE_COUNT];
    private static final float[] SAMPLE_WEIGHTS = new float[BiomeTransitionMath.KERNEL_SAMPLE_COUNT];
    private static final BiomeAtmosphereProfile[] SAMPLE_PROFILES = new BiomeAtmosphereProfile[BiomeTransitionMath.KERNEL_SAMPLE_COUNT];
    private static final BlockPos.MutableBlockPos MUTABLE_SAMPLE_POS = new BlockPos.MutableBlockPos();
    private static long cachedSampleGameTime = Long.MIN_VALUE;
    private static int cachedSampleY = Integer.MIN_VALUE;
    private static double cachedSampleX = Double.NaN;
    private static double cachedSampleZ = Double.NaN;

    // Reusable zero-allocation SkyPhenomenonType aggregation buffers
    private static final SkyPhenomenonType[] PHENOMENON_VALUES = SkyPhenomenonType.values();
    private static final float[] TYPE_WEIGHT = new float[PHENOMENON_VALUES.length];
    private static final float[] TYPE_INTENSITY_SUM = new float[PHENOMENON_VALUES.length];
    private static final float[] TYPE_PRIM_R = new float[PHENOMENON_VALUES.length];
    private static final float[] TYPE_PRIM_G = new float[PHENOMENON_VALUES.length];
    private static final float[] TYPE_PRIM_B = new float[PHENOMENON_VALUES.length];
    private static final float[] TYPE_SEC_R = new float[PHENOMENON_VALUES.length];
    private static final float[] TYPE_SEC_G = new float[PHENOMENON_VALUES.length];
    private static final float[] TYPE_SEC_B = new float[PHENOMENON_VALUES.length];

    // Reusable zero-allocation BiomeEclipseMode aggregation buffers
    private static final BiomeEclipseMode[] ECLIPSE_VALUES = BiomeEclipseMode.values();
    private static final float[] ECLIPSE_WEIGHT = new float[ECLIPSE_VALUES.length];
    private static final float[] ECLIPSE_INTENSITY_SUM = new float[ECLIPSE_VALUES.length];
    private static final float[] ECLIPSE_PRIM_R = new float[ECLIPSE_VALUES.length];
    private static final float[] ECLIPSE_PRIM_G = new float[ECLIPSE_VALUES.length];
    private static final float[] ECLIPSE_PRIM_B = new float[ECLIPSE_VALUES.length];
    private static final float[] ECLIPSE_SEC_R = new float[ECLIPSE_VALUES.length];
    private static final float[] ECLIPSE_SEC_G = new float[ECLIPSE_VALUES.length];
    private static final float[] ECLIPSE_SEC_B = new float[ECLIPSE_VALUES.length];
    private static final float[] ECLIPSE_UMB_R = new float[ECLIPSE_VALUES.length];
    private static final float[] ECLIPSE_UMB_G = new float[ECLIPSE_VALUES.length];
    private static final float[] ECLIPSE_UMB_B = new float[ECLIPSE_VALUES.length];

    // Smoothed Fog Distance & Held-Light Relief State
    private static float smoothFogBlend = 0.0F;
    private static float smoothFogStart = 0.0F;
    private static float smoothFogEnd = 256.0F;
    private static float smoothLightRelief = 0.0F;
    private static float smoothFogSkyClarity = 0.0F;

    // Smoothed Fog Color State
    private static float smoothFogColorWeight = 0.0F;
    private static float smoothFogColorR = 255.0F;
    private static float smoothFogColorG = 255.0F;
    private static float smoothFogColorB = 255.0F;

    // Smoothed Sky Color & Star Boost State
    private static float smoothDaySkyScale = 1.0F;
    private static float smoothNightSkyWeight = 0.0F;
    private static float smoothNightSkyR = 0.0F;
    private static float smoothNightSkyG = 0.0F;
    private static float smoothNightSkyB = 0.0F;
    private static float smoothStarBoost = 0.0F;

    // Smoothed Active Sky Phenomenon Slot (with sub-tick prev/curr alpha)
    private static SkyPhenomenonType activePhenomenon = SkyPhenomenonType.NONE;
    private static float prevPhenomenonAlpha = 0.0F;
    private static float smoothPhenomenonAlpha = 0.0F;
    private static float smoothPrimR = 1.0F, smoothPrimG = 1.0F, smoothPrimB = 1.0F;
    private static float smoothSecR = 1.0F, smoothSecG = 1.0F, smoothSecB = 1.0F;

    // Smoothed Fading-Out Sky Phenomenon Slot (for seamless cross-fades between two phenomenon types)
    private static SkyPhenomenonType fadingOutPhenomenon = SkyPhenomenonType.NONE;
    private static float prevFadeOutAlpha = 0.0F;
    private static float fadeOutPhenomenonAlpha = 0.0F;
    private static float fadeOutPrimR = 1.0F, fadeOutPrimG = 1.0F, fadeOutPrimB = 1.0F;
    private static float fadeOutSecR = 1.0F, fadeOutSecG = 1.0F, fadeOutSecB = 1.0F;

    // Smoothed Active Biome Eclipse Slot (with sub-tick prev/curr alpha & umbral RGB)
    private static BiomeEclipseMode activeEclipseMode = BiomeEclipseMode.NONE;
    private static float prevEclipseAlpha = 0.0F;
    private static float smoothEclipseAlpha = 0.0F;
    private static float smoothEclipsePrimR = 0.39F, smoothEclipsePrimG = 0.40F, smoothEclipsePrimB = 0.95F;
    private static float smoothEclipseSecR = 0.73F, smoothEclipseSecG = 0.90F, smoothEclipseSecB = 0.99F;
    private static float smoothEclipseUmbR = 0.035F, smoothEclipseUmbG = 0.024F, smoothEclipseUmbB = 0.071F;

    // Smoothed Fading-Out Biome Eclipse Slot (for seamless cross-fades between two eclipse modes)
    private static BiomeEclipseMode fadingOutEclipseMode = BiomeEclipseMode.NONE;
    private static float prevFadeOutEclipseAlpha = 0.0F;
    private static float fadeOutEclipseAlpha = 0.0F;
    private static float fadeOutEclipsePrimR = 0.39F, fadeOutEclipsePrimG = 0.40F, fadeOutEclipsePrimB = 0.95F;
    private static float fadeOutEclipseSecR = 0.73F, fadeOutEclipseSecG = 0.90F, fadeOutEclipseSecB = 0.99F;
    private static float fadeOutEclipseUmbR = 0.035F, fadeOutEclipseUmbG = 0.024F, fadeOutEclipseUmbB = 0.071F;

    // Smoothed Clear-Sky Sun-Hiding, Dawn/Dusk Glare Suppression & Clarity Boost State
    private static float prevSunHideFactor = 0.0F;
    private static float smoothSunHideFactor = 0.0F;
    private static float prevSunriseGlareSuppression = 0.0F;
    private static float smoothSunriseGlareSuppression = 0.0F;
    private static float smoothClearSkyClarity = 0.0F;

    private BiomeAtmosphereClientManager() {}

    // =========================================================================
    // Public Getters (Active & Fading-Out Sky Phenomenon State)
    // =========================================================================

    public static SkyPhenomenonType getActivePhenomenon() {
        return activePhenomenon;
    }

    public static float getSmoothPhenomenonAlpha() {
        return smoothPhenomenonAlpha;
    }

    public static float getRenderPhenomenonAlpha(float partialTick) {
        if (activePhenomenon == SkyPhenomenonType.NONE) {
            return 0.0F;
        }
        float pt = Mth.clamp(partialTick, 0.0F, 1.0F);
        return Mth.lerp(pt, prevPhenomenonAlpha, smoothPhenomenonAlpha);
    }

    public static float getPrimR() { return smoothPrimR; }
    public static float getPrimG() { return smoothPrimG; }
    public static float getPrimB() { return smoothPrimB; }
    public static float getSecR() { return smoothSecR; }
    public static float getSecG() { return smoothSecG; }
    public static float getSecB() { return smoothSecB; }

    public static SkyPhenomenonType getFadingOutPhenomenon() {
        return fadingOutPhenomenon;
    }

    public static float getFadingOutPhenomenonAlpha(float partialTick) {
        if (fadingOutPhenomenon == SkyPhenomenonType.NONE) {
            return 0.0F;
        }
        float pt = Mth.clamp(partialTick, 0.0F, 1.0F);
        return Mth.lerp(pt, prevFadeOutAlpha, fadeOutPhenomenonAlpha);
    }

    public static float getFadeOutPrimR() { return fadeOutPrimR; }
    public static float getFadeOutPrimG() { return fadeOutPrimG; }
    public static float getFadeOutPrimB() { return fadeOutPrimB; }
    public static float getFadeOutSecR() { return fadeOutSecR; }
    public static float getFadeOutSecG() { return fadeOutSecG; }
    public static float getFadeOutSecB() { return fadeOutSecB; }

    // =========================================================================
    // Public Getters (Active & Fading-Out Eclipse + Smooth Sun-Hiding State)
    // =========================================================================

    public static BiomeEclipseMode getActiveEclipseMode() {
        return activeEclipseMode;
    }

    public static float getSmoothEclipseAlpha() {
        return smoothEclipseAlpha;
    }

    public static float getRenderEclipseAlpha(float partialTick) {
        if (activeEclipseMode == BiomeEclipseMode.NONE || !EntropicaConfig.safeGetEnableBiomeEclipseEffects()) {
            return 0.0F;
        }
        float pt = Mth.clamp(partialTick, 0.0F, 1.0F);
        float raw = Mth.lerp(pt, prevEclipseAlpha, smoothEclipseAlpha);
        return computeScaledEclipseAlpha(raw, EntropicaConfig.safeGetBiomeEclipseEffectMultiplier());
    }

    public static float getEclipsePrimR() { return smoothEclipsePrimR; }
    public static float getEclipsePrimG() { return smoothEclipsePrimG; }
    public static float getEclipsePrimB() { return smoothEclipsePrimB; }
    public static float getEclipseSecR() { return smoothEclipseSecR; }
    public static float getEclipseSecG() { return smoothEclipseSecG; }
    public static float getEclipseSecB() { return smoothEclipseSecB; }
    public static float getEclipseUmbR() { return smoothEclipseUmbR; }
    public static float getEclipseUmbG() { return smoothEclipseUmbG; }
    public static float getEclipseUmbB() { return smoothEclipseUmbB; }

    public static BiomeEclipseMode getFadingOutEclipseMode() {
        return fadingOutEclipseMode;
    }

    public static float getFadingOutEclipseAlpha(float partialTick) {
        if (fadingOutEclipseMode == BiomeEclipseMode.NONE || !EntropicaConfig.safeGetEnableBiomeEclipseEffects()) {
            return 0.0F;
        }
        float pt = Mth.clamp(partialTick, 0.0F, 1.0F);
        float raw = Mth.lerp(pt, prevFadeOutEclipseAlpha, fadeOutEclipseAlpha);
        return computeScaledEclipseAlpha(raw, EntropicaConfig.safeGetBiomeEclipseEffectMultiplier());
    }

    public static float getFadeOutEclipsePrimR() { return fadeOutEclipsePrimR; }
    public static float getFadeOutEclipsePrimG() { return fadeOutEclipsePrimG; }
    public static float getFadeOutEclipsePrimB() { return fadeOutEclipsePrimB; }
    public static float getFadeOutEclipseSecR() { return fadeOutEclipseSecR; }
    public static float getFadeOutEclipseSecG() { return fadeOutEclipseSecG; }
    public static float getFadeOutEclipseSecB() { return fadeOutEclipseSecB; }
    public static float getFadeOutEclipseUmbR() { return fadeOutEclipseUmbR; }
    public static float getFadeOutEclipseUmbG() { return fadeOutEclipseUmbG; }
    public static float getFadeOutEclipseUmbB() { return fadeOutEclipseUmbB; }

    public static float getSmoothSunHideFactor() {
        return smoothSunHideFactor;
    }

    public static float getRenderSunHideFactor(float partialTick) {
        float pt = Mth.clamp(partialTick, 0.0F, 1.0F);
        return Mth.lerp(pt, prevSunHideFactor, smoothSunHideFactor);
    }

    /**
     * Returns the sub-tick interpolated, slider-scaled, and shader-safe sun hide opacity
     * factor in {@code [0.0F, 1.0F]} ({@code 0.0F} = full vanilla sun, {@code 1.0F} = sun completely hidden).
     */
    public static float getEffectiveSunHideAlpha(float partialTick) {
        if (!EntropicaConfig.safeGetEnableBiomeSunHiding()) {
            return 0.0F;
        }
        float lerped = getRenderSunHideFactor(partialTick);
        if (lerped <= 0.001F) {
            return 0.0F;
        }
        float eased = Mth.lerp(0.35F, lerped, BiomeTransitionMath.smoothstep(lerped));
        return computeScaledSunHideAlpha(
                eased,
                EntropicaConfig.safeGetBiomeSunHideStrengthMultiplier(),
                ShaderModCompatBridge.getSunHideShaderScale()
        );
    }

    /**
     * Returns the sub-tick interpolated dawn/dusk horizon glare suppression factor in {@code [0.0F, 1.0F]}.
     */
    public static float getEffectiveSunriseGlareSuppression(float partialTick) {
        if (!EntropicaConfig.safeGetEnableBiomeSunHiding()) {
            return 0.0F;
        }
        float pt = Mth.clamp(partialTick, 0.0F, 1.0F);
        float lerped = Mth.lerp(pt, prevSunriseGlareSuppression, smoothSunriseGlareSuppression);
        if (lerped <= 0.001F) {
            return 0.0F;
        }
        float eased = Mth.lerp(0.35F, lerped, BiomeTransitionMath.smoothstep(lerped));
        return computeScaledSunHideAlpha(
                eased,
                EntropicaConfig.safeGetBiomeSunHideStrengthMultiplier(),
                ShaderModCompatBridge.getSunHideShaderScale()
        );
    }

    /**
     * Safely resolves the current frame sub-tick {@code partialTick} in {@code [0.0F, 1.0F]}
     * for client Mixin hooks that do not carry an explicit {@code DeltaTracker} parameter.
     */
    public static float resolvePartialTick() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getDeltaTracker() != null) {
                return Mth.clamp(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false), 0.0F, 1.0F);
            }
        } catch (Throwable ignored) {
        }
        return 1.0F;
    }

    /**
     * Pure headless-safe helper mapping a {@link BiomeSunMode} and profile strength into
     * its target raw sun-hide factor on {@code [0.0F, 1.0F]}.
     */
    public static float evaluateProfileSunHideTarget(BiomeSunMode mode, float rawStrength) {
        if (mode == null || mode == BiomeSunMode.NORMAL || !Float.isFinite(rawStrength) || rawStrength <= 0.0F) {
            return 0.0F;
        }
        float s = Mth.clamp(rawStrength, 0.0F, 1.0F);
        return switch (mode) {
            case NORMAL -> 0.0F;
            case SOFT_HAZE_DIM -> Mth.clamp(s * 0.68F, 0.0F, 0.72F);
            case FADE_OUT_CLEAR_SKY, ECLIPSE_OCCLUDED -> s;
        };
    }

    /**
     * Pure headless-safe slider and shaderpack scaling curve for clear-sky sun hiding ({@code 0% .. 250%}).
     */
    public static float computeScaledSunHideAlpha(
            float rawSunHideFactor,
            float sunHideSliderMultiplier,
            float shaderScale) {
        if (!Float.isFinite(rawSunHideFactor) || !Float.isFinite(sunHideSliderMultiplier)
                || rawSunHideFactor <= 0.0F || sunHideSliderMultiplier <= 0.001F) {
            return 0.0F;
        }
        float raw = Mth.clamp(rawSunHideFactor, 0.0F, 1.0F);
        float mult = Mth.clamp(sunHideSliderMultiplier, 0.0F, 2.5F);
        float scaled;
        if (mult <= 1.0F) {
            scaled = raw * mult;
        } else {
            float boostT = (mult - 1.0F) / 1.5F;
            scaled = Mth.lerp(boostT, raw, Math.min(1.0F, raw * 1.40F + 0.15F));
        }
        float safeShader = Float.isFinite(shaderScale) ? Mth.clamp(shaderScale, 0.0F, 1.0F) : 1.0F;
        return Mth.clamp(scaled * safeShader, 0.0F, 1.0F);
    }

    /**
     * Pure headless-safe slider scaling curve for biome eclipse effects ({@code 0% .. 250%}).
     */
    public static float computeScaledEclipseAlpha(float rawAlpha, float eclipseSliderMultiplier) {
        if (!Float.isFinite(rawAlpha) || !Float.isFinite(eclipseSliderMultiplier)
                || rawAlpha <= 0.0F || eclipseSliderMultiplier <= 0.001F) {
            return 0.0F;
        }
        float raw = Mth.clamp(rawAlpha, 0.0F, 1.0F);
        float mult = Mth.clamp(eclipseSliderMultiplier, 0.0F, 2.5F);
        if (mult <= 1.0F) {
            return Mth.clamp(raw * mult, 0.0F, 1.0F);
        }
        float boostT = (mult - 1.0F) / 1.5F;
        return Mth.clamp(Mth.lerp(boostT, raw, Math.min(1.0F, raw * 1.45F + 0.12F)), 0.0F, 1.0F);
    }

    /**
     * Pure headless-safe slider scaling curve for inter-cloud lightning intensity ({@code 0% .. 250%}).
     */
    public static float computeScaledCloudLightningAlpha(float rawAlpha, float lightningSliderMultiplier) {
        if (!Float.isFinite(rawAlpha) || !Float.isFinite(lightningSliderMultiplier)
                || rawAlpha <= 0.0F || lightningSliderMultiplier <= 0.001F) {
            return 0.0F;
        }
        float raw = Mth.clamp(rawAlpha, 0.0F, 1.0F);
        float mult = Mth.clamp(lightningSliderMultiplier, 0.0F, 2.5F);
        if (mult <= 1.0F) {
            return Mth.clamp(raw * mult, 0.0F, 1.0F);
        }
        float boostT = (mult - 1.0F) / 1.5F;
        return Mth.clamp(Mth.lerp(boostT, raw, Math.min(1.0F, raw * 1.55F + 0.14F)), 0.0F, 1.0F);
    }

    /**
     * Pure headless-safe chroma clarity boost for clear-sky sun-veiled/eclipsed biomes,
     * counteracting washed-out grey haze while preserving exact sky hue.
     */
    public static int applyClearSkyClarityBoostRgb(int rgb, float clarityStrength, float rainLevel) {
        if (!Float.isFinite(clarityStrength) || clarityStrength <= 0.001F) {
            return rgb & 0xFFFFFF;
        }
        float c = Mth.clamp(clarityStrength, 0.0F, 1.0F);
        float rain = Float.isFinite(rainLevel) ? Mth.clamp(rainLevel, 0.0F, 1.0F) : 0.0F;
        float r = (rgb >> 16) & 0xFF;
        float g = (rgb >> 8) & 0xFF;
        float b = rgb & 0xFF;

        float lum = 0.2126F * r + 0.7152F * g + 0.0722F * b;
        float chromaBoost = 1.0F + c * (0.28F + 0.22F * rain);
        float hazeDeepen = 1.0F - c * (0.04F + 0.05F * rain);

        float nr = (lum * hazeDeepen) + (r - lum) * chromaBoost;
        float ng = (lum * hazeDeepen) + (g - lum) * chromaBoost;
        float nb = (lum * hazeDeepen) + (b - lum) * chromaBoost;

        int ir = Mth.clamp(Math.round(nr), 0, 255);
        int ig = Mth.clamp(Math.round(ng), 0, 255);
        int ib = Mth.clamp(Math.round(nb), 0, 255);
        return (ir << 16) | (ig << 8) | ib;
    }

    /**
     * Pure headless-safe helper that smoothly pushes {@code FogData.skyEnd} toward {@code >= 540.0F}
     * (beyond {@code SkyRenderer.topSkyBuffer}'s {@code 512.0F} dome radius) proportional to
     * {@code clearSkyClarityBoost}, keeping low ground/ledge fog lush along cliffs without smearing
     * grey {@code FogColor} halfway up custom purple/eclipse sky domes in {@code core/sky.fsh}.
     */
    public static float computeAdjustedSkyFogEnd(float baseSkyEnd, float clarityBlend) {
        if (!Float.isFinite(baseSkyEnd)) {
            return 540.0F;
        }
        if (!Float.isFinite(clarityBlend) || clarityBlend <= 0.001F) {
            return baseSkyEnd;
        }
        float c = Mth.clamp(clarityBlend, 0.0F, 1.0F);
        return Mth.lerp(c, baseSkyEnd, Math.max(baseSkyEnd, 540.0F));
    }

    // =========================================================================
    // Client Tick: Sky Phenomenon Cross-Fade & Per-Particle Biome Emission
    // =========================================================================

    /**
     * Client tick hook: updates spatial Gaussian sky phenomenon targets, dual-slot cross-fades,
     * sub-tick interpolation anchors, and per-particle biome ambient emission.
     */
    public static void tickClient(Minecraft mc) {
        if (mc.isPaused() || mc.level == null || mc.player == null || mc.gameRenderer == null) {
            return;
        }
        ClientLevel level = mc.level;
        ensureLevelConsistency(level);

        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 camPos = camera.getPosition();
        BlockPos center = camera.getBlockPosition();
        sampleNeighborhoodOnClientThread(level, camPos.x, center.getY(), camPos.z);

        // 1. Update smoothed sky phenomenon, eclipse, and sun-hiding targets & dual-slot cross-fades
        updateSkyPhenomenaTick(level, center);
        updateEclipseEffectsTick(level, center);
        updateSunVisibilityTick();

        // 2. Spawn Wind-Drifted Ambient Biome Particles, Water-Surface Steam Columns & Shimmering Glade Surface/Canopy Motes
        if (EntropicaConfig.ENABLE_BIOME_ENVIRONMENTAL_EFFECTS.get()) {
            spawnWindDriftedParticles(level, camPos);
            spawnWaterSurfaceSteamColumns(level, camPos);
            spawnShimmeringGladeSurfaceAndCanopyParticles(level, camPos);
            spawnAmberGladeSurfaceAndCanopyParticles(level, camPos);
            spawnDustSiltHeathHorizontalSandParticles(level, camPos);
        }
    }

    private static void updateSkyPhenomenaTick(ClientLevel level, BlockPos center) {
        prevPhenomenonAlpha = smoothPhenomenonAlpha;
        prevFadeOutAlpha = fadeOutPhenomenonAlpha;

        if (!EntropicaConfig.ENABLE_BIOME_CUSTOM_SKY.get()) {
            resetSkyPhenomena();
            return;
        }

        // Aggregate continuous 2D Gaussian weights across all SkyPhenomenonTypes in the 5x5 neighborhood
        Arrays.fill(TYPE_WEIGHT, 0.0F);
        Arrays.fill(TYPE_INTENSITY_SUM, 0.0F);
        Arrays.fill(TYPE_PRIM_R, 0.0F);
        Arrays.fill(TYPE_PRIM_G, 0.0F);
        Arrays.fill(TYPE_PRIM_B, 0.0F);
        Arrays.fill(TYPE_SEC_R, 0.0F);
        Arrays.fill(TYPE_SEC_G, 0.0F);
        Arrays.fill(TYPE_SEC_B, 0.0F);

        boolean cloudLightningEnabled = EntropicaConfig.safeGetEnableBiomeCloudLightning()
                && EntropicaConfig.safeGetBiomeCloudLightningMultiplier() > 0.001F;

        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            BiomeAtmosphereProfile p = SAMPLE_PROFILES[i];
            if (p == null) {
                continue;
            }
            SkyPhenomenonType type = p.getSkyPhenomenon();
            if (type == null || type == SkyPhenomenonType.NONE) {
                continue;
            }
            // Prevent double-drawing: ECLIPSE_CORONA is upgraded into the dedicated BiomeEclipseMode pipeline
            if (type == SkyPhenomenonType.ECLIPSE_CORONA && p.hasEclipseEffect()) {
                continue;
            }
            if (type == SkyPhenomenonType.CLOUD_LIGHTNING_ARCS && !cloudLightningEnabled) {
                continue;
            }
            float w = SAMPLE_WEIGHTS[i];
            if (w <= 0.0F) {
                continue;
            }
            int ord = type.ordinal();
            int pRgb = p.getPhenomenonPrimaryRgb();
            int sRgb = p.getPhenomenonSecondaryRgb();
            TYPE_WEIGHT[ord] += w;
            TYPE_INTENSITY_SUM[ord] += w * p.getPhenomenonIntensity();
            TYPE_PRIM_R[ord] += w * (((pRgb >> 16) & 0xFF) / 255.0F);
            TYPE_PRIM_G[ord] += w * (((pRgb >> 8) & 0xFF) / 255.0F);
            TYPE_PRIM_B[ord] += w * ((pRgb & 0xFF) / 255.0F);
            TYPE_SEC_R[ord] += w * (((sRgb >> 16) & 0xFF) / 255.0F);
            TYPE_SEC_G[ord] += w * (((sRgb >> 8) & 0xFF) / 255.0F);
            TYPE_SEC_B[ord] += w * ((sRgb & 0xFF) / 255.0F);
        }

        float skyExposure = level.getBrightness(LightLayer.SKY, center) / 15.0F;
        float exposureFactor = BiomeTransitionMath.smoothstep(0.15F, 0.70F, skyExposure);

        SkyPhenomenonType dominantType = SkyPhenomenonType.NONE;
        float dominantWeight = 0.0F;
        if (exposureFactor > 1.0e-4F) {
            for (int ord = 1; ord < PHENOMENON_VALUES.length; ord++) {
                if (TYPE_WEIGHT[ord] > dominantWeight) {
                    dominantWeight = TYPE_WEIGHT[ord];
                    dominantType = PHENOMENON_VALUES[ord];
                }
            }
        }

        if (dominantType != SkyPhenomenonType.NONE && dominantWeight > 1.0e-4F) {
            int domOrd = dominantType.ordinal();
            float invW = 1.0F / dominantWeight;
            float avgIntensity = TYPE_INTENSITY_SUM[domOrd] * invW;
            float targetAlpha = avgIntensity * BiomeTransitionMath.smootherstep(dominantWeight) * exposureFactor;
            float targetPR = TYPE_PRIM_R[domOrd] * invW;
            float targetPG = TYPE_PRIM_G[domOrd] * invW;
            float targetPB = TYPE_PRIM_B[domOrd] * invW;
            float targetSR = TYPE_SEC_R[domOrd] * invW;
            float targetSG = TYPE_SEC_G[domOrd] * invW;
            float targetSB = TYPE_SEC_B[domOrd] * invW;

            if (activePhenomenon == SkyPhenomenonType.NONE || (activePhenomenon != dominantType && smoothPhenomenonAlpha < 0.002F)) {
                // Entering from a non-phenomenon biome: initialize colors cleanly before ramping alpha from 0
                activePhenomenon = dominantType;
                prevPhenomenonAlpha = 0.0F;
                smoothPhenomenonAlpha = 0.0F;
                smoothPrimR = targetPR;
                smoothPrimG = targetPG;
                smoothPrimB = targetPB;
                smoothSecR = targetSR;
                smoothSecG = targetSG;
                smoothSecB = targetSB;
            } else if (activePhenomenon != dominantType) {
                // Seamless cross-fade between two distinct SkyPhenomenonTypes with zero blink gap
                if (fadingOutPhenomenon == dominantType) {
                    // Player stepped back into the outgoing biome mid-crossfade: swap slots seamlessly
                    swapActiveAndFadeOutSlots();
                } else {
                    // Move current active phenomenon into the fading-out slot and begin fading in the new type
                    fadingOutPhenomenon = activePhenomenon;
                    prevFadeOutAlpha = prevPhenomenonAlpha;
                    fadeOutPhenomenonAlpha = smoothPhenomenonAlpha;
                    fadeOutPrimR = smoothPrimR;
                    fadeOutPrimG = smoothPrimG;
                    fadeOutPrimB = smoothPrimB;
                    fadeOutSecR = smoothSecR;
                    fadeOutSecG = smoothSecG;
                    fadeOutSecB = smoothSecB;

                    activePhenomenon = dominantType;
                    prevPhenomenonAlpha = 0.0F;
                    smoothPhenomenonAlpha = 0.0F;
                    smoothPrimR = targetPR;
                    smoothPrimG = targetPG;
                    smoothPrimB = targetPB;
                    smoothSecR = targetSR;
                    smoothSecG = targetSG;
                    smoothSecB = targetSB;
                }
            }

            smoothPhenomenonAlpha = BiomeTransitionMath.expSmooth(smoothPhenomenonAlpha, targetAlpha, 1.0F, PHENOMENON_IN_RATE);
            smoothPrimR = BiomeTransitionMath.expSmooth(smoothPrimR, targetPR, 1.0F, PHENOMENON_COLOR_RATE);
            smoothPrimG = BiomeTransitionMath.expSmooth(smoothPrimG, targetPG, 1.0F, PHENOMENON_COLOR_RATE);
            smoothPrimB = BiomeTransitionMath.expSmooth(smoothPrimB, targetPB, 1.0F, PHENOMENON_COLOR_RATE);
            smoothSecR = BiomeTransitionMath.expSmooth(smoothSecR, targetSR, 1.0F, PHENOMENON_COLOR_RATE);
            smoothSecG = BiomeTransitionMath.expSmooth(smoothSecG, targetSG, 1.0F, PHENOMENON_COLOR_RATE);
            smoothSecB = BiomeTransitionMath.expSmooth(smoothSecB, targetSB, 1.0F, PHENOMENON_COLOR_RATE);
        } else {
            // Leaving into a non-phenomenon biome or underground: smoothly decay active alpha to 0
            smoothPhenomenonAlpha = BiomeTransitionMath.expSmooth(smoothPhenomenonAlpha, 0.0F, 1.0F, PHENOMENON_OUT_RATE);
            if (smoothPhenomenonAlpha < 0.002F && prevPhenomenonAlpha < 0.002F) {
                smoothPhenomenonAlpha = 0.0F;
                prevPhenomenonAlpha = 0.0F;
                activePhenomenon = SkyPhenomenonType.NONE;
            }
        }

        // Decay secondary fading-out phenomenon slot independently
        if (fadingOutPhenomenon != SkyPhenomenonType.NONE) {
            fadeOutPhenomenonAlpha = BiomeTransitionMath.expSmooth(fadeOutPhenomenonAlpha, 0.0F, 1.0F, PHENOMENON_OUT_RATE);
            if (fadeOutPhenomenonAlpha < 0.002F && prevFadeOutAlpha < 0.002F) {
                fadeOutPhenomenonAlpha = 0.0F;
                prevFadeOutAlpha = 0.0F;
                fadingOutPhenomenon = SkyPhenomenonType.NONE;
            }
        }
    }

    private static void swapActiveAndFadeOutSlots() {
        SkyPhenomenonType tmpType = activePhenomenon;
        activePhenomenon = fadingOutPhenomenon;
        fadingOutPhenomenon = tmpType;

        float tmpPrev = prevPhenomenonAlpha;
        prevPhenomenonAlpha = prevFadeOutAlpha;
        prevFadeOutAlpha = tmpPrev;

        float tmpAlpha = smoothPhenomenonAlpha;
        smoothPhenomenonAlpha = fadeOutPhenomenonAlpha;
        fadeOutPhenomenonAlpha = tmpAlpha;

        float tPR = smoothPrimR, tPG = smoothPrimG, tPB = smoothPrimB;
        smoothPrimR = fadeOutPrimR; smoothPrimG = fadeOutPrimG; smoothPrimB = fadeOutPrimB;
        fadeOutPrimR = tPR;         fadeOutPrimG = tPG;         fadeOutPrimB = tPB;

        float tSR = smoothSecR, tSG = smoothSecG, tSB = smoothSecB;
        smoothSecR = fadeOutSecR; smoothSecG = fadeOutSecG; smoothSecB = fadeOutSecB;
        fadeOutSecR = tSR;        fadeOutSecG = tSG;        fadeOutSecB = tSB;
    }

    private static void updateEclipseEffectsTick(ClientLevel level, BlockPos center) {
        prevEclipseAlpha = smoothEclipseAlpha;
        prevFadeOutEclipseAlpha = fadeOutEclipseAlpha;

        if (!EntropicaConfig.ENABLE_BIOME_CUSTOM_SKY.get()) {
            resetEclipseAndSunState();
            return;
        }

        boolean eclipseEnabled = EntropicaConfig.safeGetEnableBiomeEclipseEffects()
                && EntropicaConfig.safeGetBiomeEclipseEffectMultiplier() > 0.001F;

        Arrays.fill(ECLIPSE_WEIGHT, 0.0F);
        Arrays.fill(ECLIPSE_INTENSITY_SUM, 0.0F);
        Arrays.fill(ECLIPSE_PRIM_R, 0.0F);
        Arrays.fill(ECLIPSE_PRIM_G, 0.0F);
        Arrays.fill(ECLIPSE_PRIM_B, 0.0F);
        Arrays.fill(ECLIPSE_SEC_R, 0.0F);
        Arrays.fill(ECLIPSE_SEC_G, 0.0F);
        Arrays.fill(ECLIPSE_SEC_B, 0.0F);
        Arrays.fill(ECLIPSE_UMB_R, 0.0F);
        Arrays.fill(ECLIPSE_UMB_G, 0.0F);
        Arrays.fill(ECLIPSE_UMB_B, 0.0F);

        if (eclipseEnabled) {
            for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
                BiomeAtmosphereProfile p = SAMPLE_PROFILES[i];
                if (p == null || !p.hasEclipseEffect()) {
                    continue;
                }
                BiomeEclipseMode mode = p.getEclipseMode();
                float w = SAMPLE_WEIGHTS[i];
                if (w <= 0.0F) {
                    continue;
                }
                int ord = mode.ordinal();
                int pRgb = p.getEclipseCoronaPrimaryRgb();
                int sRgb = p.getEclipseCoronaSecondaryRgb();
                int uRgb = p.getEclipseUmbralCoreRgb();
                ECLIPSE_WEIGHT[ord] += w;
                ECLIPSE_INTENSITY_SUM[ord] += w * p.getEclipseIntensity();
                ECLIPSE_PRIM_R[ord] += w * (((pRgb >> 16) & 0xFF) / 255.0F);
                ECLIPSE_PRIM_G[ord] += w * (((pRgb >> 8) & 0xFF) / 255.0F);
                ECLIPSE_PRIM_B[ord] += w * ((pRgb & 0xFF) / 255.0F);
                ECLIPSE_SEC_R[ord] += w * (((sRgb >> 16) & 0xFF) / 255.0F);
                ECLIPSE_SEC_G[ord] += w * (((sRgb >> 8) & 0xFF) / 255.0F);
                ECLIPSE_SEC_B[ord] += w * ((sRgb & 0xFF) / 255.0F);
                ECLIPSE_UMB_R[ord] += w * (((uRgb >> 16) & 0xFF) / 255.0F);
                ECLIPSE_UMB_G[ord] += w * (((uRgb >> 8) & 0xFF) / 255.0F);
                ECLIPSE_UMB_B[ord] += w * ((uRgb & 0xFF) / 255.0F);
            }
        }

        float skyExposure = level.getBrightness(LightLayer.SKY, center) / 15.0F;
        float exposureFactor = BiomeTransitionMath.smoothstep(0.15F, 0.70F, skyExposure);

        BiomeEclipseMode dominantMode = BiomeEclipseMode.NONE;
        float dominantWeight = 0.0F;
        if (eclipseEnabled && exposureFactor > 1.0e-4F) {
            for (int ord = 1; ord < ECLIPSE_VALUES.length; ord++) {
                if (ECLIPSE_WEIGHT[ord] > dominantWeight) {
                    dominantWeight = ECLIPSE_WEIGHT[ord];
                    dominantMode = ECLIPSE_VALUES[ord];
                }
            }
        }

        if (dominantMode != BiomeEclipseMode.NONE && dominantWeight > 1.0e-4F) {
            int domOrd = dominantMode.ordinal();
            float invW = 1.0F / dominantWeight;
            float avgIntensity = ECLIPSE_INTENSITY_SUM[domOrd] * invW;
            float targetAlpha = avgIntensity * BiomeTransitionMath.smootherstep(dominantWeight) * exposureFactor;
            float targetPR = ECLIPSE_PRIM_R[domOrd] * invW;
            float targetPG = ECLIPSE_PRIM_G[domOrd] * invW;
            float targetPB = ECLIPSE_PRIM_B[domOrd] * invW;
            float targetSR = ECLIPSE_SEC_R[domOrd] * invW;
            float targetSG = ECLIPSE_SEC_G[domOrd] * invW;
            float targetSB = ECLIPSE_SEC_B[domOrd] * invW;
            float targetUR = ECLIPSE_UMB_R[domOrd] * invW;
            float targetUG = ECLIPSE_UMB_G[domOrd] * invW;
            float targetUB = ECLIPSE_UMB_B[domOrd] * invW;

            if (activeEclipseMode == BiomeEclipseMode.NONE
                    || (activeEclipseMode != dominantMode && smoothEclipseAlpha < 0.002F)) {
                activeEclipseMode = dominantMode;
                prevEclipseAlpha = 0.0F;
                smoothEclipseAlpha = 0.0F;
                smoothEclipsePrimR = targetPR;
                smoothEclipsePrimG = targetPG;
                smoothEclipsePrimB = targetPB;
                smoothEclipseSecR = targetSR;
                smoothEclipseSecG = targetSG;
                smoothEclipseSecB = targetSB;
                smoothEclipseUmbR = targetUR;
                smoothEclipseUmbG = targetUG;
                smoothEclipseUmbB = targetUB;
            } else if (activeEclipseMode != dominantMode) {
                if (fadingOutEclipseMode == dominantMode) {
                    swapActiveAndFadeOutEclipseSlots();
                } else {
                    fadingOutEclipseMode = activeEclipseMode;
                    prevFadeOutEclipseAlpha = prevEclipseAlpha;
                    fadeOutEclipseAlpha = smoothEclipseAlpha;
                    fadeOutEclipsePrimR = smoothEclipsePrimR;
                    fadeOutEclipsePrimG = smoothEclipsePrimG;
                    fadeOutEclipsePrimB = smoothEclipsePrimB;
                    fadeOutEclipseSecR = smoothEclipseSecR;
                    fadeOutEclipseSecG = smoothEclipseSecG;
                    fadeOutEclipseSecB = smoothEclipseSecB;
                    fadeOutEclipseUmbR = smoothEclipseUmbR;
                    fadeOutEclipseUmbG = smoothEclipseUmbG;
                    fadeOutEclipseUmbB = smoothEclipseUmbB;

                    activeEclipseMode = dominantMode;
                    prevEclipseAlpha = 0.0F;
                    smoothEclipseAlpha = 0.0F;
                    smoothEclipsePrimR = targetPR;
                    smoothEclipsePrimG = targetPG;
                    smoothEclipsePrimB = targetPB;
                    smoothEclipseSecR = targetSR;
                    smoothEclipseSecG = targetSG;
                    smoothEclipseSecB = targetSB;
                    smoothEclipseUmbR = targetUR;
                    smoothEclipseUmbG = targetUG;
                    smoothEclipseUmbB = targetUB;
                }
            }

            smoothEclipseAlpha = BiomeTransitionMath.expSmooth(smoothEclipseAlpha, targetAlpha, 1.0F, ECLIPSE_IN_RATE);
            smoothEclipsePrimR = BiomeTransitionMath.expSmooth(smoothEclipsePrimR, targetPR, 1.0F, ECLIPSE_COLOR_RATE);
            smoothEclipsePrimG = BiomeTransitionMath.expSmooth(smoothEclipsePrimG, targetPG, 1.0F, ECLIPSE_COLOR_RATE);
            smoothEclipsePrimB = BiomeTransitionMath.expSmooth(smoothEclipsePrimB, targetPB, 1.0F, ECLIPSE_COLOR_RATE);
            smoothEclipseSecR = BiomeTransitionMath.expSmooth(smoothEclipseSecR, targetSR, 1.0F, ECLIPSE_COLOR_RATE);
            smoothEclipseSecG = BiomeTransitionMath.expSmooth(smoothEclipseSecG, targetSG, 1.0F, ECLIPSE_COLOR_RATE);
            smoothEclipseSecB = BiomeTransitionMath.expSmooth(smoothEclipseSecB, targetSB, 1.0F, ECLIPSE_COLOR_RATE);
            smoothEclipseUmbR = BiomeTransitionMath.expSmooth(smoothEclipseUmbR, targetUR, 1.0F, ECLIPSE_COLOR_RATE);
            smoothEclipseUmbG = BiomeTransitionMath.expSmooth(smoothEclipseUmbG, targetUG, 1.0F, ECLIPSE_COLOR_RATE);
            smoothEclipseUmbB = BiomeTransitionMath.expSmooth(smoothEclipseUmbB, targetUB, 1.0F, ECLIPSE_COLOR_RATE);
        } else {
            smoothEclipseAlpha = BiomeTransitionMath.expSmooth(smoothEclipseAlpha, 0.0F, 1.0F, ECLIPSE_OUT_RATE);
            if (smoothEclipseAlpha < 0.002F && prevEclipseAlpha < 0.002F) {
                smoothEclipseAlpha = 0.0F;
                prevEclipseAlpha = 0.0F;
                activeEclipseMode = BiomeEclipseMode.NONE;
            }
        }

        if (fadingOutEclipseMode != BiomeEclipseMode.NONE) {
            fadeOutEclipseAlpha = BiomeTransitionMath.expSmooth(fadeOutEclipseAlpha, 0.0F, 1.0F, ECLIPSE_OUT_RATE);
            if (fadeOutEclipseAlpha < 0.002F && prevFadeOutEclipseAlpha < 0.002F) {
                fadeOutEclipseAlpha = 0.0F;
                prevFadeOutEclipseAlpha = 0.0F;
                fadingOutEclipseMode = BiomeEclipseMode.NONE;
            }
        }
    }

    private static void swapActiveAndFadeOutEclipseSlots() {
        BiomeEclipseMode tmpMode = activeEclipseMode;
        activeEclipseMode = fadingOutEclipseMode;
        fadingOutEclipseMode = tmpMode;

        float tmpPrev = prevEclipseAlpha;
        prevEclipseAlpha = prevFadeOutEclipseAlpha;
        prevFadeOutEclipseAlpha = tmpPrev;

        float tmpAlpha = smoothEclipseAlpha;
        smoothEclipseAlpha = fadeOutEclipseAlpha;
        fadeOutEclipseAlpha = tmpAlpha;

        float tPR = smoothEclipsePrimR, tPG = smoothEclipsePrimG, tPB = smoothEclipsePrimB;
        smoothEclipsePrimR = fadeOutEclipsePrimR; smoothEclipsePrimG = fadeOutEclipsePrimG; smoothEclipsePrimB = fadeOutEclipsePrimB;
        fadeOutEclipsePrimR = tPR;                fadeOutEclipsePrimG = tPG;                fadeOutEclipsePrimB = tPB;

        float tSR = smoothEclipseSecR, tSG = smoothEclipseSecG, tSB = smoothEclipseSecB;
        smoothEclipseSecR = fadeOutEclipseSecR; smoothEclipseSecG = fadeOutEclipseSecG; smoothEclipseSecB = fadeOutEclipseSecB;
        fadeOutEclipseSecR = tSR;               fadeOutEclipseSecG = tSG;               fadeOutEclipseSecB = tSB;

        float tUR = smoothEclipseUmbR, tUG = smoothEclipseUmbG, tUB = smoothEclipseUmbB;
        smoothEclipseUmbR = fadeOutEclipseUmbR; smoothEclipseUmbG = fadeOutEclipseUmbG; smoothEclipseUmbB = fadeOutEclipseUmbB;
        fadeOutEclipseUmbR = tUR;               fadeOutEclipseUmbG = tUG;               fadeOutEclipseUmbB = tUB;
    }

    private static void updateSunVisibilityTick() {
        prevSunHideFactor = smoothSunHideFactor;
        prevSunriseGlareSuppression = smoothSunriseGlareSuppression;

        if (!EntropicaConfig.ENABLE_BIOME_CUSTOM_SKY.get()
                || !EntropicaConfig.safeGetEnableBiomeSunHiding()
                || EntropicaConfig.safeGetBiomeSunHideStrengthMultiplier() <= 0.001F) {
            smoothSunHideFactor = BiomeTransitionMath.expSmooth(smoothSunHideFactor, 0.0F, 1.0F, SUN_HIDE_OUT_RATE);
            smoothSunriseGlareSuppression = BiomeTransitionMath.expSmooth(smoothSunriseGlareSuppression, 0.0F, 1.0F, SUN_HIDE_OUT_RATE);
            if (smoothSunHideFactor < 0.002F && prevSunHideFactor < 0.002F) {
                smoothSunHideFactor = 0.0F;
                prevSunHideFactor = 0.0F;
            }
            if (smoothSunriseGlareSuppression < 0.002F && prevSunriseGlareSuppression < 0.002F) {
                smoothSunriseGlareSuppression = 0.0F;
                prevSunriseGlareSuppression = 0.0F;
            }
            return;
        }

        float sunPresence = 0.0F;
        float weightedSunHide = 0.0F;
        float glarePresence = 0.0F;
        float weightedGlareSuppress = 0.0F;

        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            BiomeAtmosphereProfile p = SAMPLE_PROFILES[i];
            if (p == null || !p.hasCustomSunVisibility()) {
                continue;
            }
            float w = SAMPLE_WEIGHTS[i];
            if (w <= 0.0F) {
                continue;
            }
            float target = evaluateProfileSunHideTarget(p.getSunMode(), p.getSunHideStrength());
            if (target > 0.0F) {
                sunPresence += w;
                weightedSunHide += w * target;
                if (p.isSuppressSunriseSunsetGlare()) {
                    glarePresence += w;
                    weightedGlareSuppress += w * target;
                }
            }
        }

        float targetSunHide = 0.0F;
        if (sunPresence > 1.0e-4F) {
            float avgHide = weightedSunHide / sunPresence;
            targetSunHide = avgHide * BiomeTransitionMath.smootherstep(sunPresence);
        }

        float targetGlareSuppress = 0.0F;
        if (glarePresence > 1.0e-4F) {
            float avgGlare = weightedGlareSuppress / glarePresence;
            targetGlareSuppress = avgGlare * BiomeTransitionMath.smootherstep(glarePresence);
        }

        float sunRate = targetSunHide >= smoothSunHideFactor ? SUN_HIDE_IN_RATE : SUN_HIDE_OUT_RATE;
        smoothSunHideFactor = BiomeTransitionMath.expSmooth(smoothSunHideFactor, targetSunHide, 1.0F, sunRate);
        if (smoothSunHideFactor < 0.0015F && prevSunHideFactor < 0.0015F && targetSunHide <= 1.0e-5F) {
            smoothSunHideFactor = 0.0F;
            prevSunHideFactor = 0.0F;
        }

        float glareRate = targetGlareSuppress >= smoothSunriseGlareSuppression ? SUN_HIDE_IN_RATE : SUN_HIDE_OUT_RATE;
        smoothSunriseGlareSuppression = BiomeTransitionMath.expSmooth(smoothSunriseGlareSuppression, targetGlareSuppress, 1.0F, glareRate);
        if (smoothSunriseGlareSuppression < 0.0015F && prevSunriseGlareSuppression < 0.0015F && targetGlareSuppress <= 1.0e-5F) {
            smoothSunriseGlareSuppression = 0.0F;
            prevSunriseGlareSuppression = 0.0F;
        }
    }

    private static void spawnWindDriftedParticles(ClientLevel level, Vec3 camPos) {
        // Fast exit when no sample in the 5x5 neighborhood emits ambient particles
        int maxCandidateCount = 0;
        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            BiomeAtmosphereProfile p = SAMPLE_PROFILES[i];
            if (p != null && p.getAmbientParticlesPerTick() > maxCandidateCount) {
                maxCandidateCount = p.getAmbientParticlesPerTick();
            }
        }
        if (maxCandidateCount <= 0) {
            return;
        }

        RandomSource random = level.random;
        int camBlockX = Mth.floor(camPos.x);
        int camBlockZ = Mth.floor(camPos.z);
        if (level.hasChunk(camBlockX >> 4, camBlockZ >> 4)) {
            int surfY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, camBlockX, camBlockZ);
            float aboveGround = (float) (camPos.y - surfY);
            if (aboveGround >= 84.0F) {
                return;
            }
            if (aboveGround > 36.0F) {
                float keepFrac = 1.0F - BiomeTransitionMath.smoothstep(36.0F, 84.0F, aboveGround);
                maxCandidateCount = Math.max(0, Math.round(maxCandidateCount * keepFrac));
                if (maxCandidateCount <= 0) {
                    return;
                }
            }
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < maxCandidateCount; i++) {
            double px = camPos.x + (random.nextDouble() - 0.5D) * 28.0D;
            double py = camPos.y + (random.nextDouble() - 0.3D) * 16.0D;
            double pz = camPos.z + (random.nextDouble() - 0.5D) * 28.0D;
            pos.set(Mth.floor(px), Mth.floor(py), Mth.floor(pz));

            // Check the actual biome at the candidate particle's spawn position so particles naturally
            // appear ahead inside custom biomes and never leak into adjacent non-effect biomes
            BiomeAtmosphereProfile profile = EntropicaBiomeAtmospheres.getForHolder(level.getBiome(pos));
            if (profile == null || i >= profile.getAmbientParticlesPerTick()) {
                continue;
            }
            if (!level.getBlockState(pos).isAir()) {
                continue;
            }
            if (level.getBrightness(LightLayer.SKY, pos) < 4 && "Overworld".equals(profile.getBiome().getDimension())) {
                continue;
            }

            int rgb = profile.getParticleColorRgb();
            float r = ((rgb >> 16) & 0xFF) / 255.0F;
            float g = ((rgb >> 8) & 0xFF) / 255.0F;
            float b = (rgb & 0xFF) / 255.0F;
            float scale = profile.getParticleScale();
            int lifetime = profile.getParticleLifetimeTicks();
            float vx = profile.getParticleWindVx();
            float vy = profile.getParticleWindVy();
            float vz = profile.getParticleWindVz();

            double jitterVx = vx + (random.nextDouble() - 0.5D) * 0.015D;
            double jitterVy = vy + (random.nextDouble() - 0.5D) * 0.008D;
            double jitterVz = vz + (random.nextDouble() - 0.5D) * 0.015D;

            level.addParticle(
                    new TimedTintableParticleOption(
                            ModParticles.TINTABLE_MIST.get(),
                            r, g, b,
                            lifetime,
                            scale,
                            (float) (random.nextDouble() * Math.PI * 2.0),
                            0.015F,
                            TimedTintableParticleOption.MODE_NOISE,
                            vx, vy, vz
                    ),
                    px, py, pz,
                    jitterVx, jitterVy, jitterVz
            );
        }
    }

    /**
     * Emits genuine rising white steam columns directly from open water channels and
     * underwater bubble-column geothermal vents in steaming-water biomes (such as {@code 2.2 Auroral Skerries}),
     * without requiring any campfires or artificial smoke blocks in the world.
     */
    private static void spawnWaterSurfaceSteamColumns(ClientLevel level, Vec3 camPos) {
        int maxColumns = 0;
        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            BiomeAtmosphereProfile p = SAMPLE_PROFILES[i];
            if (p != null && p.getWaterSurfaceSteamColumnsPerTick() > maxColumns) {
                maxColumns = p.getWaterSurfaceSteamColumnsPerTick();
            }
        }
        // Even if the camera stands just outside the 5x5 kernel, probe occasional nearby water columns
        int candidateAttempts = Math.max(maxColumns, 2);

        RandomSource random = level.random;
        BlockPos.MutableBlockPos surfacePos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos abovePos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < candidateAttempts; i++) {
            double px = camPos.x + (random.nextDouble() - 0.5D) * 44.0D;
            double pz = camPos.z + (random.nextDouble() - 0.5D) * 44.0D;
            int bx = Mth.floor(px);
            int bz = Mth.floor(pz);
            if (!level.hasChunk(bx >> 4, bz >> 4)) {
                continue;
            }

            int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz) - 1;
            surfacePos.set(bx, topY, bz);
            BlockState surfaceState = level.getBlockState(surfacePos);
            boolean isBubbleVent = surfaceState.is(Blocks.BUBBLE_COLUMN);
            if (!isBubbleVent && !surfaceState.is(Blocks.WATER)) {
                continue;
            }

            abovePos.set(bx, topY + 1, bz);
            if (!level.getBlockState(abovePos).isAir()) {
                continue;
            }

            BiomeAtmosphereProfile profile = EntropicaBiomeAtmospheres.getForHolder(level.getBiome(abovePos));
            if (profile == null || i >= profile.getWaterSurfaceSteamColumnsPerTick()) {
                continue;
            }

            int rgb = profile.getWaterSurfaceSteamColorRgb();
            float r = ((rgb >> 16) & 0xFF) / 255.0F;
            float g = ((rgb >> 8) & 0xFF) / 255.0F;
            float b = (rgb & 0xFF) / 255.0F;

            double waterTopY = topY + 0.92D;
            int plumePuffs = isBubbleVent ? 3 : 1;
            for (int p = 0; p < plumePuffs; p++) {
                double sx = bx + 0.2D + random.nextDouble() * 0.6D;
                double sz = bz + 0.2D + random.nextDouble() * 0.6D;
                double sy = waterTopY + p * (0.45D + random.nextDouble() * 0.35D);
                float scale = isBubbleVent
                        ? (2.1F + random.nextFloat() * 1.1F)
                        : (1.55F + random.nextFloat() * 0.85F);
                int lifetime = isBubbleVent ? (95 + random.nextInt(40)) : (75 + random.nextInt(35));
                float vy = isBubbleVent
                        ? (0.068F + random.nextFloat() * 0.036F)
                        : (0.042F + random.nextFloat() * 0.026F);
                float vx = (random.nextFloat() - 0.5F) * 0.012F;
                float vz = (random.nextFloat() - 0.5F) * 0.012F;

                level.addParticle(
                        new TimedTintableParticleOption(
                                ModParticles.TINTABLE_MIST.get(),
                                r, g, b,
                                lifetime,
                                scale,
                                (float) (random.nextDouble() * Math.PI * 2.0),
                                0.010F,
                                TimedTintableParticleOption.MODE_NOISE,
                                vx, vy, vz
                        ),
                        sx, sy, sz,
                        vx, vy, vz
                );
            }

            if (isBubbleVent) {
                level.addParticle(
                        ParticleTypes.BUBBLE_POP,
                        bx + 0.25D + random.nextDouble() * 0.5D,
                        waterTopY + 0.04D,
                        bz + 0.25D + random.nextDouble() * 0.5D,
                        0.0D, 0.03D, 0.0D
                );
                level.addParticle(
                        ParticleTypes.CLOUD,
                        bx + 0.3D + random.nextDouble() * 0.4D,
                        waterTopY + 0.25D,
                        bz + 0.3D + random.nextDouble() * 0.4D,
                        (random.nextDouble() - 0.5D) * 0.01D,
                        0.065D + random.nextDouble() * 0.03D,
                        (random.nextDouble() - 0.5D) * 0.01D
                );
            } else if (random.nextInt(3) == 0) {
                level.addParticle(
                        ParticleTypes.CLOUD,
                        bx + 0.2D + random.nextDouble() * 0.6D,
                        waterTopY + 0.12D,
                        bz + 0.2D + random.nextDouble() * 0.6D,
                        (random.nextDouble() - 0.5D) * 0.008D,
                        0.038D + random.nextDouble() * 0.02D,
                        (random.nextDouble() - 0.5D) * 0.008D
                );
            }
        }
    }

    /**
     * Dedicated block-surface turf and birch/aureate-pear canopy shimmer emitter for
     * {@code 4.46 Shimmering Glade} ({@code entropica:shimmering_glade}).
     *
     * <p>Allows Row 1 {@code Option 0} golden-chartreuse {@link Blocks#GRASS_BLOCK} (plus interwoven
     * {@code glass_sand}, {@code vitae_moss}, {@code overgrown_stone}, and {@code overgrown_aureate_calcite})
     * and Row 2 {@code Option 0} golden {@link Blocks#BIRCH_LEAVES} / {@code aureate_pear_leaves} canopies
     * to visibly shimmer with rising golden-pearlescent grass glints ({@code 0.05..0.35} blocks above turf)
     * and slow downward-fluttering golden-cyan canopy motes within a {@code 16}-block radius.</p>
     */
    private static void spawnShimmeringGladeSurfaceAndCanopyParticles(ClientLevel level, Vec3 camPos) {
        ResourceKey<Biome> gladeKey = EntropicaBiome.SHIMMERING_GLADE.resourceKey();
        boolean nearShimmeringGlade = false;
        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            BiomeAtmosphereProfile p = SAMPLE_PROFILES[i];
            if (p != null && p.getBiome() == EntropicaBiome.SHIMMERING_GLADE) {
                nearShimmeringGlade = true;
                break;
            }
        }

        int camBlockX = Mth.floor(camPos.x);
        int camBlockY = Mth.floor(camPos.y);
        int camBlockZ = Mth.floor(camPos.z);
        BlockPos.MutableBlockPos probePos = new BlockPos.MutableBlockPos();
        if (!nearShimmeringGlade) {
            int[][] offsets = {{14, 0}, {-14, 0}, {0, 14}, {0, -14}};
            for (int[] off : offsets) {
                probePos.set(camBlockX + off[0], camBlockY, camBlockZ + off[1]);
                if (level.getBiome(probePos).is(gladeKey)) {
                    nearShimmeringGlade = true;
                    break;
                }
            }
            if (!nearShimmeringGlade) {
                return;
            }
        }

        RandomSource random = level.random;
        BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos adjPos = new BlockPos.MutableBlockPos();

        // 1. Ground-Turf Shimmer Sparkles (0.05..0.35 blocks above exposed grass & glade substrates)
        for (int i = 0; i < 10; i++) {
            double radius = 16.0D * Math.sqrt(random.nextDouble());
            double angle = random.nextDouble() * (Math.PI * 2.0D);
            int bx = Mth.floor(camPos.x + Math.cos(angle) * radius);
            int bz = Mth.floor(camPos.z + Math.sin(angle) * radius);
            if (!level.hasChunk(bx >> 4, bz >> 4)) {
                continue;
            }

            int turfY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
            checkPos.set(bx, turfY, bz);
            BlockState turfState = level.getBlockState(checkPos);
            if (!isShimmeringGladeTurf(turfState) || Math.abs(turfY - camPos.y) > 16.0D) {
                // Secondary local scan for turf beneath natural stone arches or leaning trunks
                int startY = camBlockY + random.nextInt(9) - 2;
                boolean found = false;
                for (int step = 0; step < 6; step++) {
                    int candidateY = startY - step;
                    checkPos.set(bx, candidateY, bz);
                    BlockState candidate = level.getBlockState(checkPos);
                    if (isShimmeringGladeTurf(candidate)) {
                        adjPos.set(bx, candidateY + 1, bz);
                        if (level.getBlockState(adjPos).isAir()) {
                            turfY = candidateY;
                            turfState = candidate;
                            found = true;
                            break;
                        }
                    }
                }
                if (!found) {
                    continue;
                }
            } else {
                adjPos.set(bx, turfY + 1, bz);
                if (!level.getBlockState(adjPos).isAir()) {
                    continue;
                }
            }

            checkPos.set(bx, turfY, bz);
            if (!level.getBiome(checkPos).is(gladeKey)) {
                continue;
            }

            VoxelShape shape = turfState.getShape(level, checkPos);
            double topFaceOffset = shape.isEmpty() ? 1.0D : Mth.clamp(shape.max(Direction.Axis.Y), 0.5D, 1.0D);
            double sx = bx + 0.12D + random.nextDouble() * 0.76D;
            double sy = turfY + topFaceOffset + 0.05D + random.nextDouble() * 0.30D;
            double sz = bz + 0.12D + random.nextDouble() * 0.76D;

            int rollPalette = random.nextInt(20);
            float r, g, b;
            if (rollPalette < 9) {
                // Warm champagne-gold (0xFDE68A)
                r = 0.992F; g = 0.902F; b = 0.541F;
            } else if (rollPalette < 15) {
                // Pearlescent sunlit cream-gold (0xFFF7D6)
                r = 1.000F; g = 0.969F; b = 0.839F;
            } else {
                // Prismatic Fata-Morgana mirage-cyan (0x67E8F9)
                r = 0.404F; g = 0.910F; b = 0.976F;
            }

            int kind = random.nextInt(20);
            if (kind < 16) {
                double vx = (random.nextDouble() - 0.5D) * 0.005D;
                double vy = 0.007D + random.nextDouble() * 0.011D;
                double vz = (random.nextDouble() - 0.5D) * 0.005D;
                level.addParticle(
                        new TimedTintableParticleOption(
                                ModParticles.TINTABLE_SPARKLE.get(),
                                r, g, b,
                                24 + random.nextInt(22),
                                0.36F + random.nextFloat() * 0.26F,
                                (float) (random.nextDouble() * Math.PI * 2.0D),
                                0.035F,
                                TimedTintableParticleOption.MODE_LINEAR,
                                0.0F, 0.0F, 0.0F
                        ),
                        sx, sy, sz,
                        vx, vy, vz
                );
            } else if (kind < 19) {
                level.addParticle(
                        ModParticles.SPECTRUM_SPARKLE.get(),
                        sx, sy, sz,
                        r, g, b
                );
            } else {
                level.addParticle(
                        ParticleTypes.END_ROD,
                        sx, sy, sz,
                        0.0D, 0.006D, 0.0D
                );
            }
        }

        // 2. Golden Birch & Aureate Pear Canopy Shimmer Motes (fluttering down from leaf boughs)
        for (int i = 0; i < 12; i++) {
            double radius = 16.0D * Math.sqrt(random.nextDouble());
            double angle = random.nextDouble() * (Math.PI * 2.0D);
            int bx = Mth.floor(camPos.x + Math.cos(angle) * radius);
            int bz = Mth.floor(camPos.z + Math.sin(angle) * radius);
            if (!level.hasChunk(bx >> 4, bz >> 4)) {
                continue;
            }

            int topMotionY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz) - 1;
            int groundNoLeavesY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
            int foundLeafY = Integer.MIN_VALUE;

            if (topMotionY > groundNoLeavesY && Math.abs(topMotionY - camPos.y) <= 20.0D) {
                int span = topMotionY - groundNoLeavesY;
                int startY = groundNoLeavesY + 1 + random.nextInt(span);
                for (int step = 0; step < 6; step++) {
                    int y = startY - step;
                    if (y <= groundNoLeavesY) {
                        break;
                    }
                    checkPos.set(bx, y, bz);
                    if (isShimmeringGladeCanopyLeaf(level.getBlockState(checkPos))) {
                        adjPos.set(bx, y - 1, bz);
                        if (level.getBlockState(adjPos).isAir()) {
                            foundLeafY = y;
                            break;
                        }
                    }
                }
            } else {
                int probeY = camBlockY + 2 + random.nextInt(10);
                checkPos.set(bx, probeY, bz);
                if (isShimmeringGladeCanopyLeaf(level.getBlockState(checkPos))) {
                    adjPos.set(bx, probeY - 1, bz);
                    if (level.getBlockState(adjPos).isAir()) {
                        foundLeafY = probeY;
                    }
                }
            }

            if (foundLeafY == Integer.MIN_VALUE) {
                continue;
            }
            checkPos.set(bx, foundLeafY, bz);
            if (!level.getBiome(checkPos).is(gladeKey)) {
                continue;
            }

            double sx = bx + 0.10D + random.nextDouble() * 0.80D;
            double sy = foundLeafY - 0.05D - random.nextDouble() * 0.15D;
            double sz = bz + 0.10D + random.nextDouble() * 0.80D;

            boolean cyanTint = random.nextInt(10) < 4;
            float r = cyanTint ? 0.404F : 0.992F;
            float g = cyanTint ? 0.910F : 0.875F;
            float b = cyanTint ? 0.976F : 0.435F;

            if (random.nextInt(10) < 7) {
                double vx = (random.nextDouble() - 0.5D) * 0.011D;
                double vy = -0.014D - random.nextDouble() * 0.014D;
                double vz = (random.nextDouble() - 0.5D) * 0.011D;
                level.addParticle(
                        new TimedTintableParticleOption(
                                ModParticles.TINTABLE_SPARKLE.get(),
                                r, g, b,
                                44 + random.nextInt(28),
                                0.42F + random.nextFloat() * 0.28F,
                                (float) (random.nextDouble() * Math.PI * 2.0D),
                                0.032F,
                                TimedTintableParticleOption.MODE_LINEAR,
                                0.0F, 0.0F, 0.0F
                        ),
                        sx, sy, sz,
                        vx, vy, vz
                );
            } else {
                double vx = (random.nextDouble() - 0.5D) * 0.015D;
                double vy = -0.017D - random.nextDouble() * 0.013D;
                double vz = (random.nextDouble() - 0.5D) * 0.015D;
                level.addParticle(
                        new TimedTintableParticleOption(
                                ModParticles.TINTABLE_LEAF.get(),
                                r, g, b,
                                54 + random.nextInt(30),
                                0.48F + random.nextFloat() * 0.24F,
                                (float) (random.nextDouble() * Math.PI * 2.0D),
                                0.045F,
                                TimedTintableParticleOption.MODE_LINEAR,
                                0.0F, 0.0F, 0.0F
                        ),
                        sx, sy, sz,
                        vx, vy, vz
                );
            }
        }
    }

    private static boolean isShimmeringGladeTurf(BlockState state) {
        if (state.is(Blocks.GRASS_BLOCK)) {
            return true;
        }
        return matchesModBlock(state, () -> ModBlocks.GLASS_SAND.get())
                || matchesModBlock(state, () -> ModBlocks.VITAE_MOSS.get())
                || matchesModBlock(state, () -> ModBlocks.VITAE_MOSS_SLAB.get())
                || matchesModBlock(state, () -> ModBlocks.OVERGROWN_STONE.get())
                || matchesModBlock(state, () -> ModBlocks.OVERGROWN_STONE_SLAB.get())
                || matchesModBlock(state, () -> ModBlocks.OVERGROWN_AUREATE_CALCITE.get())
                || matchesModBlock(state, () -> ModBlocks.OVERGROWN_AUREATE_CALCITE_SLAB.get());
    }

    private static boolean isShimmeringGladeCanopyLeaf(BlockState state) {
        if (state.is(Blocks.BIRCH_LEAVES)) {
            return true;
        }
        return matchesModBlock(state, () -> ModBlocks.AUREATE_PEAR_LEAVES.get());
    }

    /**
     * Dedicated ground-turf resin/spring-dew glint and Amber-Wood oak canopy resin-mote emitter
     * for {@code 4.47 Amber Glade} ({@code entropica:amber_glade}, Row 1 &amp; Row 2 {@code Option 0}).
     */
    private static void spawnAmberGladeSurfaceAndCanopyParticles(ClientLevel level, Vec3 camPos) {
        ResourceKey<Biome> gladeKey = EntropicaBiome.AMBER_GLADE.resourceKey();
        boolean nearAmberGlade = false;
        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            BiomeAtmosphereProfile p = SAMPLE_PROFILES[i];
            if (p != null && p.getBiome() == EntropicaBiome.AMBER_GLADE) {
                nearAmberGlade = true;
                break;
            }
        }

        int camBlockX = Mth.floor(camPos.x);
        int camBlockY = Mth.floor(camPos.y);
        int camBlockZ = Mth.floor(camPos.z);
        BlockPos.MutableBlockPos probePos = new BlockPos.MutableBlockPos();
        if (!nearAmberGlade) {
            int[][] offsets = {{14, 0}, {-14, 0}, {0, 14}, {0, -14}};
            for (int[] off : offsets) {
                probePos.set(camBlockX + off[0], camBlockY, camBlockZ + off[1]);
                if (level.getBiome(probePos).is(gladeKey)) {
                    nearAmberGlade = true;
                    break;
                }
            }
            if (!nearAmberGlade) {
                return;
            }
        }

        RandomSource random = level.random;
        BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos adjPos = new BlockPos.MutableBlockPos();

        // 1. Warm honey-amber resin & spring-dew motes drifting above emerald turf & Vitae Spring Stone
        for (int i = 0; i < 7; i++) {
            double radius = 16.0D * Math.sqrt(random.nextDouble());
            double angle = random.nextDouble() * (Math.PI * 2.0D);
            int bx = Mth.floor(camPos.x + Math.cos(angle) * radius);
            int bz = Mth.floor(camPos.z + Math.sin(angle) * radius);
            if (!level.hasChunk(bx >> 4, bz >> 4)) {
                continue;
            }
            int turfY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
            checkPos.set(bx, turfY, bz);
            BlockState turfState = level.getBlockState(checkPos);
            if (!isAmberGladeTurf(turfState) || Math.abs(turfY - camPos.y) > 16.0D) {
                continue;
            }
            adjPos.set(bx, turfY + 1, bz);
            if (!level.getBlockState(adjPos).isAir() || !level.getBiome(checkPos).is(gladeKey)) {
                continue;
            }

            double sx = bx + 0.14D + random.nextDouble() * 0.72D;
            double sy = turfY + 1.06D + random.nextDouble() * 0.32D;
            double sz = bz + 0.14D + random.nextDouble() * 0.72D;

            boolean dewTint = random.nextInt(10) < 3;
            float r = dewTint ? 0.56F : 0.96F;
            float g = dewTint ? 0.92F : 0.64F;
            float b = dewTint ? 0.78F : 0.14F;

            level.addParticle(
                    new TimedTintableParticleOption(
                            ModParticles.TINTABLE_SPARKLE.get(),
                            r, g, b,
                            28 + random.nextInt(22),
                            0.34F + random.nextFloat() * 0.22F,
                            (float) (random.nextDouble() * Math.PI * 2.0D),
                            0.028F,
                            TimedTintableParticleOption.MODE_LINEAR,
                            0.0F, 0.0F, 0.0F
                    ),
                    sx, sy, sz,
                    (random.nextDouble() - 0.5D) * 0.004D,
                    0.006D + random.nextDouble() * 0.009D,
                    (random.nextDouble() - 0.5D) * 0.004D
            );
        }

        // 2. Floating honey-orange resin & leaf motes beneath Amber-Wood, Aureate Pear & Oak canopies
        for (int i = 0; i < 9; i++) {
            double radius = 16.0D * Math.sqrt(random.nextDouble());
            double angle = random.nextDouble() * (Math.PI * 2.0D);
            int bx = Mth.floor(camPos.x + Math.cos(angle) * radius);
            int bz = Mth.floor(camPos.z + Math.sin(angle) * radius);
            if (!level.hasChunk(bx >> 4, bz >> 4)) {
                continue;
            }
            int topMotionY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz) - 1;
            int groundNoLeavesY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
            int foundLeafY = Integer.MIN_VALUE;
            if (topMotionY > groundNoLeavesY && Math.abs(topMotionY - camPos.y) <= 20.0D) {
                int span = topMotionY - groundNoLeavesY;
                int startY = groundNoLeavesY + 1 + random.nextInt(span);
                for (int step = 0; step < 6; step++) {
                    int y = startY - step;
                    if (y <= groundNoLeavesY) {
                        break;
                    }
                    checkPos.set(bx, y, bz);
                    if (isAmberGladeCanopyLeaf(level.getBlockState(checkPos))) {
                        adjPos.set(bx, y - 1, bz);
                        if (level.getBlockState(adjPos).isAir()) {
                            foundLeafY = y;
                            break;
                        }
                    }
                }
            }
            if (foundLeafY == Integer.MIN_VALUE) {
                continue;
            }
            checkPos.set(bx, foundLeafY, bz);
            if (!level.getBiome(checkPos).is(gladeKey)) {
                continue;
            }

            double sx = bx + 0.12D + random.nextDouble() * 0.76D;
            double sy = foundLeafY - 0.06D - random.nextDouble() * 0.14D;
            double sz = bz + 0.12D + random.nextDouble() * 0.76D;

            float r = 0.96F;
            float g = 0.58F + random.nextFloat() * 0.22F;
            float b = 0.11F + random.nextFloat() * 0.10F;

            level.addParticle(
                    new TimedTintableParticleOption(
                            random.nextInt(10) < 7 ? ModParticles.TINTABLE_SPARKLE.get() : ModParticles.TINTABLE_LEAF.get(),
                            r, g, b,
                            46 + random.nextInt(28),
                            0.40F + random.nextFloat() * 0.24F,
                            (float) (random.nextDouble() * Math.PI * 2.0D),
                            0.032F,
                            TimedTintableParticleOption.MODE_LINEAR,
                            0.0F, 0.0F, 0.0F
                    ),
                    sx, sy, sz,
                    (random.nextDouble() - 0.5D) * 0.010D,
                    -0.012D - random.nextDouble() * 0.012D,
                    (random.nextDouble() - 0.5D) * 0.010D
            );
        }
    }

    private static boolean isAmberGladeTurf(BlockState state) {
        if (state.is(Blocks.GRASS_BLOCK)) {
            return true;
        }
        return matchesModBlock(state, () -> ModBlocks.VITAE_SPRING_STONE.get())
                || matchesModBlock(state, () -> ModBlocks.VITAE_MOSS.get())
                || matchesModBlock(state, () -> ModBlocks.VITAE_MOSS_SLAB.get())
                || matchesModBlock(state, () -> ModBlocks.OVERGROWN_STONE.get())
                || matchesModBlock(state, () -> ModBlocks.OVERGROWN_STONE_SLAB.get())
                || matchesModBlock(state, () -> ModBlocks.OVERGROWN_AUREATE_CALCITE.get())
                || matchesModBlock(state, () -> ModBlocks.OVERGROWN_AUREATE_CALCITE_SLAB.get());
    }

    private static boolean isAmberGladeCanopyLeaf(BlockState state) {
        if (state.is(Blocks.OAK_LEAVES)) {
            return true;
        }
        return matchesModBlock(state, () -> ModBlocks.AMBER_LEAVES.get())
                || matchesModBlock(state, () -> ModBlocks.GLAZED_AMBER_LEAVES.get())
                || matchesModBlock(state, () -> ModBlocks.AUREATE_PEAR_LEAVES.get());
    }

    /**
     * Dedicated horizontal wind-blown fine sand &amp; grey-silt surface emitter for
     * {@code 4.48 Dust-Silt Heath} ({@code entropica:dust_silt_heath}, Row 1 &amp; Row 2 {@code Option 0}).
     */
    private static void spawnDustSiltHeathHorizontalSandParticles(ClientLevel level, Vec3 camPos) {
        ResourceKey<Biome> heathKey = EntropicaBiome.DUST_SILT_HEATH.resourceKey();
        boolean nearHeath = false;
        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            BiomeAtmosphereProfile p = SAMPLE_PROFILES[i];
            if (p != null && p.getBiome() == EntropicaBiome.DUST_SILT_HEATH) {
                nearHeath = true;
                break;
            }
        }

        int camBlockX = Mth.floor(camPos.x);
        int camBlockY = Mth.floor(camPos.y);
        int camBlockZ = Mth.floor(camPos.z);
        BlockPos.MutableBlockPos probePos = new BlockPos.MutableBlockPos();
        if (!nearHeath) {
            int[][] offsets = {{14, 0}, {-14, 0}, {0, 14}, {0, -14}};
            for (int[] off : offsets) {
                probePos.set(camBlockX + off[0], camBlockY, camBlockZ + off[1]);
                if (level.getBiome(probePos).is(heathKey)) {
                    nearHeath = true;
                    break;
                }
            }
            if (!nearHeath) {
                return;
            }
        }

        RandomSource random = level.random;
        BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos adjPos = new BlockPos.MutableBlockPos();

        // Horizontal fine sand & grey-silt grains blowing across dry mounds and pale olive turf
        for (int i = 0; i < 9; i++) {
            double radius = 17.0D * Math.sqrt(random.nextDouble());
            double angle = random.nextDouble() * (Math.PI * 2.0D);
            int bx = Mth.floor(camPos.x + Math.cos(angle) * radius);
            int bz = Mth.floor(camPos.z + Math.sin(angle) * radius);
            if (!level.hasChunk(bx >> 4, bz >> 4)) {
                continue;
            }
            int turfY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
            checkPos.set(bx, turfY, bz);
            BlockState ground = level.getBlockState(checkPos);
            if (!isDustSiltHeathSurface(ground) || Math.abs(turfY - camPos.y) > 16.0D) {
                continue;
            }
            adjPos.set(bx, turfY + 1, bz);
            if (!level.getBlockState(adjPos).isAir() || !level.getBiome(checkPos).is(heathKey)) {
                continue;
            }

            double sx = bx + random.nextDouble();
            double sy = turfY + 1.08D + random.nextDouble() * 0.72D;
            double sz = bz + random.nextDouble();

            boolean greySilt = random.nextInt(10) < 5;
            float r = greySilt ? 0.68F : 0.78F;
            float g = greySilt ? 0.66F : 0.72F;
            float b = greySilt ? 0.61F : 0.56F;

            level.addParticle(
                    new TimedTintableParticleOption(
                            ModParticles.TINTABLE_SPARKLE.get(),
                            r, g, b,
                            24 + random.nextInt(18),
                            0.28F + random.nextFloat() * 0.20F,
                            (float) (random.nextDouble() * Math.PI * 2.0D),
                            0.045F,
                            TimedTintableParticleOption.MODE_LINEAR,
                            0.0F, 0.0F, 0.0F
                    ),
                    sx, sy, sz,
                    0.075D + random.nextDouble() * 0.055D,
                    (random.nextDouble() - 0.45D) * 0.008D,
                    0.018D + (random.nextDouble() - 0.3D) * 0.022D
            );
        }
    }

    private static boolean isDustSiltHeathSurface(BlockState state) {
        if (state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.STONE)) {
            return true;
        }
        return matchesModBlock(state, () -> ModBlocks.GREY_SAND.get())
                || matchesModBlock(state, () -> ModBlocks.WIND_SCOURED_LOESS.get())
                || matchesModBlock(state, () -> ModBlocks.COARSE_GRAVEL.get())
                || matchesModBlock(state, () -> ModBlocks.OVERGROWN_STONE.get());
    }

    private static boolean hasChargedDustWovenTalisman(Entity cameraEntity) {
        if (!(cameraEntity instanceof net.minecraft.world.entity.player.Player player)) {
            return false;
        }
        net.minecraft.world.entity.player.Inventory inv = player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            if (isChargedDustWovenTalismanStack(inv.getItem(slot))) {
                return true;
            }
        }
        return isChargedDustWovenTalismanStack(player.getOffhandItem());
    }

    private static boolean isChargedDustWovenTalismanStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        net.minecraft.resources.ResourceLocation id =
                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id == null || !"entropica".equals(id.getNamespace()) || !"dust_woven_talisman".equals(id.getPath())) {
            return false;
        }
        net.minecraft.world.item.component.CustomData data = stack.getOrDefault(
                net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY);
        return data.copyTag().getInt("StoredMateria").orElse(0) >= 5;
    }

    private static boolean matchesModBlock(BlockState state, Supplier<Block> supplier) {
        try {
            Block b = supplier.get();
            return b != null && state.is(b);
        } catch (Throwable ignored) {
            return false;
        }
    }

    // =========================================================================
    // Pure Headless-Safe Fog Thickness Slider & Near-Translucent Clarity Math
    // =========================================================================

    /**
     * Scales biome fog blend strength by {@code fogThicknessMultiplier} ({@code 0.0F .. 2.5F}).
     * Returns {@code 0.0F} when the slider is set to {@code 0%} so vanilla fog is completely untouched.
     */
    public static float computeScaledFogBlend(float rawBlend, float fogThicknessMultiplier) {
        if (!Float.isFinite(rawBlend) || !Float.isFinite(fogThicknessMultiplier)
                || rawBlend <= 0.0F || fogThicknessMultiplier <= 0.001F) {
            return 0.0F;
        }
        float mult = Mth.clamp(fogThicknessMultiplier, 0.0F, 2.5F);
        if (mult <= 1.0F) {
            return Mth.clamp(rawBlend * mult, 0.0F, 1.0F);
        }
        float boostT = (mult - 1.0F) / 1.5F;
        return Mth.clamp(Mth.lerp(boostT * 0.65F, rawBlend, Math.min(1.0F, rawBlend * mult)), 0.0F, 1.0F);
    }

    /**
     * Computes fog start distance (in blocks) scaled by {@code fogThicknessMultiplier} ({@code 0.0F .. 2.5F}),
     * preserving a crisp near-camera clarity zone at {@code 100%} ({@code 1.0F}) so nearby translucent
     * blocks (Ice, Starlight Ice, Stained Glass) never wash out into flat fog color.
     */
    public static float computeScaledFogStart(
            float profileStart,
            float vanillaStart,
            float renderDistanceBlocks,
            float fogThicknessMultiplier) {
        float safeRenderDist = Float.isFinite(renderDistanceBlocks) ? Math.max(16.0F, renderDistanceBlocks) : 128.0F;
        float safeVanillaStart = Float.isFinite(vanillaStart) ? Math.max(0.0F, vanillaStart) : safeRenderDist * 0.75F;
        if (!Float.isFinite(profileStart) || !Float.isFinite(fogThicknessMultiplier) || fogThicknessMultiplier <= 0.001F) {
            return safeVanillaStart;
        }
        float mult = Mth.clamp(fogThicknessMultiplier, 0.001F, 2.5F);
        float clearNearStart = Math.max(profileStart + 2.5F, Math.min(7.5F, profileStart * 1.6F + 2.0F));
        if (mult < 1.0F) {
            float farAnchor = Math.max(clearNearStart + 4.0F, Math.max(safeVanillaStart, safeRenderDist * 0.72F));
            return Mth.lerp(1.0F - mult, clearNearStart, farAnchor);
        }
        if (mult > 1.0F) {
            return Math.max(1.0F, clearNearStart / mult);
        }
        return clearNearStart;
    }

    /**
     * Computes fog end distance (in blocks) scaled monotonically by {@code fogThicknessMultiplier}
     * ({@code 0.0F .. 2.5F}): thinner values push the fog wall toward render distance, while thicker
     * values pull the fog wall closer.
     */
    public static float computeScaledFogEnd(
            float scaledStart,
            float profileEnd,
            float renderDistanceBlocks,
            float fogThicknessMultiplier) {
        float safeRenderDist = Float.isFinite(renderDistanceBlocks) ? Math.max(16.0F, renderDistanceBlocks) : 128.0F;
        float safeStart = Float.isFinite(scaledStart) ? Math.max(0.0F, scaledStart) : 0.0F;
        if (!Float.isFinite(profileEnd) || !Float.isFinite(fogThicknessMultiplier) || fogThicknessMultiplier <= 0.001F) {
            return Math.max(safeStart + 4.0F, safeRenderDist);
        }
        float mult = Mth.clamp(fogThicknessMultiplier, 0.001F, 2.5F);
        float endAtOne = Math.min(safeRenderDist, Math.max(profileEnd, safeStart + 6.0F));
        if (mult < 1.0F) {
            float expanded = Mth.lerp(1.0F - mult, endAtOne, safeRenderDist);
            return Math.max(safeStart + 6.0F, Math.min(safeRenderDist, expanded));
        }
        if (mult > 1.0F) {
            float compressed = endAtOne / (0.35F + 0.65F * mult);
            return Math.max(safeStart + 4.0F, Math.min(safeRenderDist, compressed));
        }
        return endAtOne;
    }

    // =========================================================================
    // Render Hooks: Fog Distance, Fog Color, Sky Color & Star Brightness
    // =========================================================================

    /**
     * Smoothly adjusts 1.21.10 {@link FogData} start/end distances for biomes with custom fog density.
     */
    public static void applyCustomFogDistances(
            FogData fogData,
            Entity cameraEntity,
            BlockPos cameraBlockPos,
            ClientLevel level,
            float renderDistanceBlocks,
            float deltaTicks) {
        float fogThicknessMult = EntropicaConfig.safeGetBiomeFogThicknessMultiplier();
        if (!EntropicaConfig.ENABLE_BIOME_CUSTOM_FOG.get() || fogThicknessMult <= 0.001F
                || level == null || cameraBlockPos == null) {
            smoothFogBlend = 0.0F;
            smoothLightRelief = 0.0F;
            smoothFogSkyClarity = 0.0F;
            return;
        }
        ensureLevelConsistency(level);

        Vec3 camVec = resolveCameraPos(cameraEntity, cameraBlockPos);
        sampleNeighborhoodOnClientThread(level, camVec.x, cameraBlockPos.getY(), camVec.z);

        float rawFogPresence = 0.0F;
        float strengthWeighted = 0.0F;
        float customWeightSum = 0.0F;
        float weightedStart = 0.0F;
        float weightedBaseEnd = 0.0F;
        float weightedReliefCap = 0.0F;
        float clarityPresence = 0.0F;
        boolean customSkyEnabled = EntropicaConfig.ENABLE_BIOME_CUSTOM_SKY.get();
        boolean hasDustTalismanClarity = hasChargedDustWovenTalisman(cameraEntity);

        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            BiomeAtmosphereProfile p = SAMPLE_PROFILES[i];
            if (p == null) {
                continue;
            }
            float w = SAMPLE_WEIGHTS[i];
            if (w <= 0.0F) {
                continue;
            }
            if (customSkyEnabled && p.isClearSkyClarityBoost()) {
                clarityPresence += w;
            }
            if (p.hasCustomFogDistance()) {
                float strength = p.getFogBlendStrength();
                float cw = w * strength;
                float profileFogStart = p.getFogStartBlocks();
                float profileFogEnd = p.getFogEndBlocks();
                if (hasDustTalismanClarity && (p.getBiome() == EntropicaBiome.DUST_SILT_HEATH
                        || p.getBiome() == EntropicaBiome.DUST_SCOURED_ALPINE
                        || p.getBiome() == EntropicaBiome.DUST_CRUSTED_BERGS)) {
                    profileFogStart = Math.max(profileFogStart, 24.0F);
                    profileFogEnd = Math.max(profileFogEnd, 112.0F);
                }
                rawFogPresence += w;
                strengthWeighted += cw;
                customWeightSum += cw;
                weightedStart += cw * profileFogStart;
                weightedBaseEnd += cw * profileFogEnd;
                weightedReliefCap += cw * p.getLightHeldFogReliefBlocks();
            }
        }

        float baseStart = fogData.environmentalStart;
        float baseEnd = fogData.environmentalEnd;
        boolean holdingLight = isHoldingLightSource(cameraEntity);

        // Stale-state guard: seed smoothed start/end from live vanilla environmental fog before entering
        if (smoothFogBlend < 0.002F) {
            smoothFogStart = baseStart;
            smoothFogEnd = baseEnd;
            float initRelief = customWeightSum > 1.0e-5F ? (weightedReliefCap / customWeightSum) : 0.0F;
            smoothLightRelief = holdingLight ? initRelief : 0.0F;
        }

        Minecraft mc = Minecraft.getInstance();
        float dt = (mc != null && mc.isPaused()) ? 0.0F : Mth.clamp(deltaTicks, 0.0F, 4.0F);

        float avgStrength = rawFogPresence > 1.0e-5F ? (strengthWeighted / rawFogPresence) : 0.0F;
        float altitudeFogScale = 1.0F;
        if (level.hasChunk(cameraBlockPos.getX() >> 4, cameraBlockPos.getZ() >> 4)) {
            int surfY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, cameraBlockPos.getX(), cameraBlockPos.getZ());
            float aboveGround = (float) (camVec.y - surfY);
            if (aboveGround > 28.0F) {
                altitudeFogScale = 1.0F - BiomeTransitionMath.smoothstep(28.0F, 96.0F, aboveGround);
            }
        }
        float rawTargetBlend = BiomeTransitionMath.smootherstep(rawFogPresence) * avgStrength * altitudeFogScale;
        float targetBlend = computeScaledFogBlend(rawTargetBlend, fogThicknessMult);
        float blendDecay = BiomeTransitionMath.expDecayFactor(dt, FOG_BLEND_SMOOTH_RATE);
        smoothFogBlend = Mth.lerp(blendDecay, smoothFogBlend, targetBlend);

        float targetSkyClarity = BiomeTransitionMath.smootherstep(clarityPresence);
        smoothFogSkyClarity = Mth.lerp(blendDecay, smoothFogSkyClarity, targetSkyClarity);

        float avgReliefCap = customWeightSum > 1.0e-5F ? (weightedReliefCap / customWeightSum) : 0.0F;
        float targetLightRelief = holdingLight ? avgReliefCap : 0.0F;
        float reliefDecay = BiomeTransitionMath.expDecayFactor(dt, LIGHT_RELIEF_SMOOTH_RATE);
        smoothLightRelief = Mth.lerp(reliefDecay, smoothLightRelief, targetLightRelief);

        float distDecay = BiomeTransitionMath.expDecayFactor(dt, FOG_DIST_SMOOTH_RATE);
        if (customWeightSum > 1.0e-5F) {
            float rawProfileStart = weightedStart / customWeightSum;
            float rawProfileEnd = (weightedBaseEnd / customWeightSum) + smoothLightRelief;
            float avgStart = computeScaledFogStart(rawProfileStart, baseStart, renderDistanceBlocks, fogThicknessMult);
            float avgEnd = computeScaledFogEnd(avgStart, rawProfileEnd, renderDistanceBlocks, fogThicknessMult);
            smoothFogStart = Mth.lerp(distDecay, smoothFogStart, avgStart);
            smoothFogEnd = Mth.lerp(distDecay, smoothFogEnd, avgEnd);
        } else {
            smoothFogStart = Mth.lerp(distDecay, smoothFogStart, baseStart);
            smoothFogEnd = Mth.lerp(distDecay, smoothFogEnd, baseEnd);
        }

        if (smoothFogBlend > 0.001F) {
            fogData.environmentalStart = Mth.lerp(smoothFogBlend, baseStart, smoothFogStart);
            fogData.environmentalEnd = Mth.lerp(smoothFogBlend, baseEnd, smoothFogEnd);
        } else {
            smoothFogBlend = 0.0F;
        }

        if (smoothFogSkyClarity > 0.001F) {
            fogData.skyEnd = computeAdjustedSkyFogEnd(fogData.skyEnd, smoothFogSkyClarity);
        } else {
            smoothFogSkyClarity = 0.0F;
        }
    }

    /**
     * Smoothly tints atmospheric/dimension fog colors across day &amp; night for Entropica biomes.
     */
    public static int adjustFogBaseColor(ClientLevel level, Camera camera, float partialTick, int baseColorArgb) {
        float fogThicknessMult = EntropicaConfig.safeGetBiomeFogThicknessMultiplier();
        if (!EntropicaConfig.ENABLE_BIOME_CUSTOM_FOG.get() || fogThicknessMult <= 0.001F
                || level == null || camera == null) {
            smoothFogColorWeight = 0.0F;
            return baseColorArgb;
        }
        ensureLevelConsistency(level);

        Vec3 camPos = camera.getPosition();
        int sampleY = camera.getBlockPosition().getY();
        BiomeAtmosphereProfile[] profiles;
        float[] weights;
        if (isOnClientThread()) {
            sampleNeighborhoodOnClientThread(level, camPos.x, sampleY, camPos.z);
            profiles = SAMPLE_PROFILES;
            weights = SAMPLE_WEIGHTS;
        } else {
            NeighborhoodSnapshot snap = sampleNeighborhoodOffThread(level, camPos.x, sampleY, camPos.z);
            profiles = snap.profiles;
            weights = snap.weights;
        }

        float nightFactor = computeNightFactor(level, partialTick);
        float baseR = ARGB.red(baseColorArgb);
        float baseG = ARGB.green(baseColorArgb);
        float baseB = ARGB.blue(baseColorArgb);

        float colorPresence = 0.0F;
        float rWeighted = 0.0F, gWeighted = 0.0F, bWeighted = 0.0F;

        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            BiomeAtmosphereProfile p = profiles[i];
            if (p == null) {
                continue;
            }
            int dayRgb = p.getDayFogTintRgb();
            int nightRgb = p.getNightFogColorRgb();
            if (dayRgb < 0 && nightRgb < 0) {
                continue;
            }
            float w = weights[i];
            if (w <= 0.0F) {
                continue;
            }

            float dayR = dayRgb >= 0 ? ((dayRgb >> 16) & 0xFF) : baseR;
            float dayG = dayRgb >= 0 ? ((dayRgb >> 8) & 0xFF) : baseG;
            float dayB = dayRgb >= 0 ? (dayRgb & 0xFF) : baseB;

            float nightR = nightRgb >= 0 ? ((nightRgb >> 16) & 0xFF) : baseR;
            float nightG = nightRgb >= 0 ? ((nightRgb >> 8) & 0xFF) : baseG;
            float nightB = nightRgb >= 0 ? (nightRgb & 0xFF) : baseB;

            colorPresence += w;
            rWeighted += w * Mth.lerp(nightFactor, dayR, nightR);
            gWeighted += w * Mth.lerp(nightFactor, dayG, nightG);
            bWeighted += w * Mth.lerp(nightFactor, dayB, nightB);
        }

        float colorScale = fogThicknessMult <= 1.0F
                ? fogThicknessMult
                : Mth.lerp((fogThicknessMult - 1.0F) / 1.5F, 1.0F, 1.25F);
        float targetWeight = Mth.clamp(BiomeTransitionMath.smootherstep(colorPresence) * 0.75F * colorScale, 0.0F, 0.94F);
        if (!isOnClientThread()) {
            if (targetWeight <= 0.001F || colorPresence <= 1.0e-5F) {
                return baseColorArgb;
            }
            float invP = 1.0F / colorPresence;
            return ARGB.color(
                    ARGB.alpha(baseColorArgb),
                    Mth.clamp(Math.round(Mth.lerp(targetWeight, baseR, rWeighted * invP)), 0, 255),
                    Mth.clamp(Math.round(Mth.lerp(targetWeight, baseG, gWeighted * invP)), 0, 255),
                    Mth.clamp(Math.round(Mth.lerp(targetWeight, baseB, bWeighted * invP)), 0, 255)
            );
        }

        if (smoothFogColorWeight < 0.002F && colorPresence > 1.0e-5F) {
            float invP = 1.0F / colorPresence;
            smoothFogColorR = rWeighted * invP;
            smoothFogColorG = gWeighted * invP;
            smoothFogColorB = bWeighted * invP;
        }

        float dt = consumeChannelDeltaTicks(CHANNEL_FOG_COLOR);
        float decay = BiomeTransitionMath.expDecayFactor(dt, COLOR_SMOOTH_RATE);
        smoothFogColorWeight = Mth.lerp(decay, smoothFogColorWeight, targetWeight);

        if (colorPresence > 1.0e-5F) {
            float invP = 1.0F / colorPresence;
            smoothFogColorR = Mth.lerp(decay, smoothFogColorR, rWeighted * invP);
            smoothFogColorG = Mth.lerp(decay, smoothFogColorG, gWeighted * invP);
            smoothFogColorB = Mth.lerp(decay, smoothFogColorB, bWeighted * invP);
        }

        if (smoothFogColorWeight <= 0.001F) {
            smoothFogColorWeight = 0.0F;
            return baseColorArgb;
        }

        return ARGB.color(
                ARGB.alpha(baseColorArgb),
                Mth.clamp(Math.round(Mth.lerp(smoothFogColorWeight, baseR, smoothFogColorR)), 0, 255),
                Mth.clamp(Math.round(Mth.lerp(smoothFogColorWeight, baseG, smoothFogColorG)), 0, 255),
                Mth.clamp(Math.round(Mth.lerp(smoothFogColorWeight, baseB, smoothFogColorB)), 0, 255)
        );
    }

    /**
     * Smoothly applies luminous night-sky colors (preventing vanilla's 0.0 midnight black-out)
     * and daytime eclipse darkening in a 100% Sodium &amp; Iris shader-compatible manner.
     */
    public static int adjustSkyColor(ClientLevel level, Vec3 cameraPos, float partialTick, int baseSkyArgb) {
        if (!EntropicaConfig.ENABLE_BIOME_CUSTOM_SKY.get() || level == null || cameraPos == null) {
            smoothDaySkyScale = 1.0F;
            smoothNightSkyWeight = 0.0F;
            smoothClearSkyClarity = 0.0F;
            return baseSkyArgb;
        }
        ensureLevelConsistency(level);

        int sampleY = Mth.floor(cameraPos.y);
        BiomeAtmosphereProfile[] profiles;
        float[] weights;
        if (isOnClientThread()) {
            sampleNeighborhoodOnClientThread(level, cameraPos.x, sampleY, cameraPos.z);
            profiles = SAMPLE_PROFILES;
            weights = SAMPLE_WEIGHTS;
        } else {
            NeighborhoodSnapshot snap = sampleNeighborhoodOffThread(level, cameraPos.x, sampleY, cameraPos.z);
            profiles = snap.profiles;
            weights = snap.weights;
        }

        float nightFactor = computeNightFactor(level, partialTick);
        float rainLevel = level.getRainLevel(partialTick);
        float rainAttenuation = 1.0F - rainLevel * 0.65F;

        float dayScaleWeighted = 0.0F;
        float clarityPresence = 0.0F;
        float nightPresence = 0.0F;
        float nrWeighted = 0.0F, ngWeighted = 0.0F, nbWeighted = 0.0F;

        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            float w = weights[i];
            if (w <= 0.0F) {
                continue;
            }
            BiomeAtmosphereProfile p = profiles[i];
            if (p != null) {
                dayScaleWeighted += w * p.getDaySkyBrightnessScale();
                if (p.isClearSkyClarityBoost()) {
                    clarityPresence += w;
                }
                int nightRgb = p.getNightSkyColorRgb();
                if (nightRgb >= 0) {
                    nightPresence += w;
                    nrWeighted += w * ((nightRgb >> 16) & 0xFF);
                    ngWeighted += w * ((nightRgb >> 8) & 0xFF);
                    nbWeighted += w * (nightRgb & 0xFF);
                }
            } else {
                dayScaleWeighted += w; // Non-effect biome baseline day brightness scale = 1.0f
            }
        }

        float easedNightPresence = BiomeTransitionMath.smootherstep(nightPresence);
        float easedClarityPresence = BiomeTransitionMath.smootherstep(clarityPresence);
        float useDayScale;
        float useNightWeight;
        float useClarity;
        float useNightR, useNightG, useNightB;

        if (isOnClientThread()) {
            if (smoothNightSkyWeight < 0.002F && nightPresence > 1.0e-5F) {
                float invN = 1.0F / nightPresence;
                smoothNightSkyR = nrWeighted * invN;
                smoothNightSkyG = ngWeighted * invN;
                smoothNightSkyB = nbWeighted * invN;
            }

            float dt = consumeChannelDeltaTicks(CHANNEL_SKY_COLOR);
            float decay = BiomeTransitionMath.expDecayFactor(dt, COLOR_SMOOTH_RATE);
            smoothDaySkyScale = Mth.lerp(decay, smoothDaySkyScale, dayScaleWeighted);
            smoothNightSkyWeight = Mth.lerp(decay, smoothNightSkyWeight, easedNightPresence);
            smoothClearSkyClarity = Mth.lerp(decay, smoothClearSkyClarity, easedClarityPresence);

            if (nightPresence > 1.0e-5F) {
                float invN = 1.0F / nightPresence;
                smoothNightSkyR = Mth.lerp(decay, smoothNightSkyR, nrWeighted * invN);
                smoothNightSkyG = Mth.lerp(decay, smoothNightSkyG, ngWeighted * invN);
                smoothNightSkyB = Mth.lerp(decay, smoothNightSkyB, nbWeighted * invN);
            }
            if (smoothNightSkyWeight <= 0.001F) {
                smoothNightSkyWeight = 0.0F;
            }
            if (smoothClearSkyClarity <= 0.001F) {
                smoothClearSkyClarity = 0.0F;
            }

            useDayScale = smoothDaySkyScale;
            useNightWeight = smoothNightSkyWeight;
            useClarity = smoothClearSkyClarity;
            useNightR = smoothNightSkyR;
            useNightG = smoothNightSkyG;
            useNightB = smoothNightSkyB;
        } else {
            useDayScale = dayScaleWeighted;
            useNightWeight = easedNightPresence;
            useClarity = easedClarityPresence;
            float invN = nightPresence > 1.0e-5F ? (1.0F / nightPresence) : 0.0F;
            useNightR = nrWeighted * invN;
            useNightG = ngWeighted * invN;
            useNightB = nbWeighted * invN;
        }

        float skyR = ARGB.red(baseSkyArgb);
        float skyG = ARGB.green(baseSkyArgb);
        float skyB = ARGB.blue(baseSkyArgb);

        float effectiveDayScale = Mth.lerp(nightFactor, useDayScale, 1.0F);
        if (Math.abs(effectiveDayScale - 1.0F) > 0.002F) {
            skyR *= effectiveDayScale;
            skyG *= effectiveDayScale;
            skyB *= effectiveDayScale;
        }

        float finalNightBlend = useNightWeight * nightFactor * rainAttenuation;
        if (finalNightBlend > 0.001F) {
            skyR = Mth.lerp(finalNightBlend, skyR, useNightR);
            skyG = Mth.lerp(finalNightBlend, skyG, useNightG);
            skyB = Mth.lerp(finalNightBlend, skyB, useNightB);
        }

        int finalR = Mth.clamp(Math.round(skyR), 0, 255);
        int finalG = Mth.clamp(Math.round(skyG), 0, 255);
        int finalB = Mth.clamp(Math.round(skyB), 0, 255);

        if (useClarity > 0.002F) {
            int boostedRgb = applyClearSkyClarityBoostRgb((finalR << 16) | (finalG << 8) | finalB, useClarity, rainLevel);
            finalR = (boostedRgb >> 16) & 0xFF;
            finalG = (boostedRgb >> 8) & 0xFF;
            finalB = boostedRgb & 0xFF;
        }

        return ARGB.color(ARGB.alpha(baseSkyArgb), finalR, finalG, finalB);
    }

    /**
     * Smoothly blends custom star brightness boosts across biome boundaries using the continuous
     * 2D Gaussian kernel + frame-rate-independent temporal smoothing.
     */
    public static float adjustStarBrightness(ClientLevel level, float baseStarBrightness) {
        if (!EntropicaConfig.ENABLE_BIOME_CUSTOM_SKY.get() || level == null) {
            smoothStarBoost = 0.0F;
            return baseStarBrightness;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gameRenderer == null) {
            return baseStarBrightness;
        }
        ensureLevelConsistency(level);

        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 camPos = camera.getPosition();
        sampleNeighborhoodOnClientThread(level, camPos.x, camera.getBlockPosition().getY(), camPos.z);

        float targetBoost = 0.0F;
        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            BiomeAtmosphereProfile p = SAMPLE_PROFILES[i];
            if (p != null && p.getStarBrightnessBoost() > 0.0F) {
                targetBoost += SAMPLE_WEIGHTS[i] * p.getStarBrightnessBoost();
            }
        }

        float dt = consumeChannelDeltaTicks(CHANNEL_STAR_BOOST);
        smoothStarBoost = BiomeTransitionMath.expSmooth(smoothStarBoost, targetBoost, dt, STAR_SMOOTH_RATE);
        if (smoothStarBoost <= 0.001F && targetBoost <= 1.0e-5F) {
            smoothStarBoost = 0.0F;
            return baseStarBrightness;
        }
        return Mth.clamp(baseStarBrightness + smoothStarBoost, 0.0F, 1.0F);
    }

    // =========================================================================
    // Internal Spatial Cache, Frame Timing & State Helpers
    // =========================================================================

    private static Vec3 resolveCameraPos(Entity cameraEntity, BlockPos cameraBlockPos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.gameRenderer != null) {
            Camera cam = mc.gameRenderer.getMainCamera();
            if (cam != null && cam.isInitialized() && (cameraEntity == null || cam.getEntity() == cameraEntity)) {
                return cam.getPosition();
            }
        }
        return cameraEntity != null ? cameraEntity.position() : Vec3.atCenterOf(cameraBlockPos);
    }

    private static boolean isOnClientThread() {
        Minecraft mc = Minecraft.getInstance();
        return mc == null || mc.isSameThread();
    }

    private static void sampleNeighborhoodOnClientThread(ClientLevel level, double camX, int sampleY, double camZ) {
        long gameTime = level.getGameTime();
        if (gameTime == cachedSampleGameTime
                && sampleY == cachedSampleY
                && Math.abs(camX - cachedSampleX) < 1.0e-3D
                && Math.abs(camZ - cachedSampleZ) < 1.0e-3D) {
            return;
        }
        cachedSampleGameTime = gameTime;
        cachedSampleY = sampleY;
        cachedSampleX = camX;
        cachedSampleZ = camZ;

        BiomeTransitionMath.computeGaussianGrid5x5(camX, camZ, SAMPLE_BX, SAMPLE_BZ, SAMPLE_WEIGHTS);
        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            if (SAMPLE_WEIGHTS[i] > 0.0F) {
                MUTABLE_SAMPLE_POS.set(SAMPLE_BX[i], sampleY, SAMPLE_BZ[i]);
                SAMPLE_PROFILES[i] = EntropicaBiomeAtmospheres.getForHolder(level.getBiome(MUTABLE_SAMPLE_POS));
            } else {
                SAMPLE_PROFILES[i] = null;
            }
        }
    }

    private record NeighborhoodSnapshot(BiomeAtmosphereProfile[] profiles, float[] weights) {}

    private static NeighborhoodSnapshot sampleNeighborhoodOffThread(ClientLevel level, double camX, int sampleY, double camZ) {
        int[] bx = new int[BiomeTransitionMath.KERNEL_SAMPLE_COUNT];
        int[] bz = new int[BiomeTransitionMath.KERNEL_SAMPLE_COUNT];
        float[] weights = new float[BiomeTransitionMath.KERNEL_SAMPLE_COUNT];
        BiomeAtmosphereProfile[] profiles = new BiomeAtmosphereProfile[BiomeTransitionMath.KERNEL_SAMPLE_COUNT];
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();

        BiomeTransitionMath.computeGaussianGrid5x5(camX, camZ, bx, bz, weights);
        for (int i = 0; i < BiomeTransitionMath.KERNEL_SAMPLE_COUNT; i++) {
            if (weights[i] > 0.0F) {
                mpos.set(bx[i], sampleY, bz[i]);
                profiles[i] = EntropicaBiomeAtmospheres.getForHolder(level.getBiome(mpos));
            }
        }
        return new NeighborhoodSnapshot(profiles, weights);
    }

    private static float consumeChannelDeltaTicks(int channelIndex) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        if (mc != null && mc.isPaused()) {
            LAST_CHANNEL_NANOS[channelIndex] = now;
            return 0.0F;
        }
        long prev = LAST_CHANNEL_NANOS[channelIndex];
        LAST_CHANNEL_NANOS[channelIndex] = now;
        if (prev == 0L) {
            return 1.0F;
        }
        long elapsedNanos = now - prev;
        if (elapsedNanos <= 100_000L) {
            // Sub-0.1ms duplicate query within the same rendered frame (e.g. shader shadow/reflection pass)
            return 0.0F;
        }
        float deltaTicks = (float) (elapsedNanos * 1.0e-9D * 20.0D);
        return Mth.clamp(deltaTicks, 0.0F, 4.0F);
    }

    private static void ensureLevelConsistency(ClientLevel level) {
        ClientLevel prev = activeLevelRef != null ? activeLevelRef.get() : null;
        if (prev == level) {
            return;
        }
        activeLevelRef = new WeakReference<>(level);
        cachedSampleGameTime = Long.MIN_VALUE;
        cachedSampleY = Integer.MIN_VALUE;
        cachedSampleX = Double.NaN;
        cachedSampleZ = Double.NaN;
        Arrays.fill(SAMPLE_PROFILES, null);
        Arrays.fill(LAST_CHANNEL_NANOS, 0L);

        smoothFogBlend = 0.0F;
        smoothFogStart = 0.0F;
        smoothFogEnd = 256.0F;
        smoothLightRelief = 0.0F;
        smoothFogSkyClarity = 0.0F;

        smoothFogColorWeight = 0.0F;
        smoothDaySkyScale = 1.0F;
        smoothNightSkyWeight = 0.0F;
        smoothClearSkyClarity = 0.0F;
        smoothStarBoost = 0.0F;

        resetSkyPhenomena();
        resetEclipseAndSunState();
    }

    private static void resetSkyPhenomena() {
        activePhenomenon = SkyPhenomenonType.NONE;
        prevPhenomenonAlpha = 0.0F;
        smoothPhenomenonAlpha = 0.0F;
        fadingOutPhenomenon = SkyPhenomenonType.NONE;
        prevFadeOutAlpha = 0.0F;
        fadeOutPhenomenonAlpha = 0.0F;
    }

    private static void resetEclipseAndSunState() {
        activeEclipseMode = BiomeEclipseMode.NONE;
        prevEclipseAlpha = 0.0F;
        smoothEclipseAlpha = 0.0F;
        fadingOutEclipseMode = BiomeEclipseMode.NONE;
        prevFadeOutEclipseAlpha = 0.0F;
        fadeOutEclipseAlpha = 0.0F;
        prevSunHideFactor = 0.0F;
        smoothSunHideFactor = 0.0F;
        prevSunriseGlareSuppression = 0.0F;
        smoothSunriseGlareSuppression = 0.0F;
        smoothClearSkyClarity = 0.0F;
    }

    private static float computeNightFactor(ClientLevel level, float partialTick) {
        float timeOfDay = level.getTimeOfDay(partialTick);
        float dayBrightness = Mth.clamp(Mth.cos(timeOfDay * ((float) Math.PI * 2.0F)) * 2.0F + 0.5F, 0.0F, 1.0F);
        return 1.0F - dayBrightness;
    }

    private static boolean isHoldingLightSource(Entity entity) {
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }
        return isLightEmittingStack(living.getMainHandItem()) || isLightEmittingStack(living.getOffhandItem());
    }

    private static boolean isLightEmittingStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            return blockItem.getBlock().defaultBlockState().getLightEmission() >= 7;
        }
        return stack.is(Items.GLOWSTONE_DUST) || stack.is(Items.BLAZE_ROD) || stack.is(Items.LAVA_BUCKET);
    }
}
