package ddraig.net.entropica.worldgen.biome;

import ddraig.net.entropica.config.EntropicaBiome;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * Declarative atmosphere, custom fog, shader/Sodium-compatible sky rendering,
 * wind-drifted ambient particle, and gameplay environmental profile for an {@link EntropicaBiome}.
 */
public final class BiomeAtmosphereProfile {
    private final EntropicaBiome biome;

    // --- Custom Fog Settings ---
    private final boolean customFogDistance;
    private final float fogStartBlocks;
    private final float fogEndBlocks;
    private final float fogBlendStrength;
    private final float lightHeldFogReliefBlocks;
    private final int dayFogTintRgb;    // -1 if unused
    private final int nightFogColorRgb; // -1 if unused

    // --- Custom Sky & Shader/Sodium-Compatible Phenomenon Settings ---
    private final int nightSkyColorRgb; // -1 if unused (prevents vanilla's 0.0 midnight black-out!)
    private final float daySkyBrightnessScale; // 1.0f normal, < 1.0f for Eclipse twilight biomes
    private final float starBrightnessBoost;   // 0.0f..0.85f extra star visibility
    private final SkyPhenomenonType skyPhenomenon;
    private final int phenomenonPrimaryRgb;
    private final int phenomenonSecondaryRgb;
    private final float phenomenonIntensity;

    // --- Declarative Celestial Eclipse & Clear-Sky Sun-Hiding Settings ---
    private final BiomeEclipseMode eclipseMode;
    private final int eclipseCoronaPrimaryRgb;
    private final int eclipseCoronaSecondaryRgb;
    private final int eclipseUmbralCoreRgb;
    private final float eclipseIntensity;
    private final BiomeSunMode sunMode;
    private final float sunHideStrength;
    private final boolean suppressSunriseSunsetGlare;
    private final boolean clearSkyClarityBoost;

    // --- Client Wind-Drifted Ambient Particles ---
    private final int ambientParticlesPerTick;
    private final int particleColorRgb;
    private final float particleScale;
    private final int particleLifetimeTicks;
    private final float particleWindVx;
    private final float particleWindVy;
    private final float particleWindVz;
    private final int waterSurfaceSteamColumnsPerTick;
    private final int waterSurfaceSteamColorRgb;

    // --- Low-Lying Volumetric Mist Strata ---
    private final boolean volumetricMist;
    private final int volumetricMistDayRgb;
    private final int volumetricMistNightRgb;
    private final float volumetricMistBaseOffset;
    private final float volumetricMistThickness;
    private final float volumetricMistDensity;
    private final boolean volumetricMistEmissive;
    private final float volumetricMistDriftSpeed;
    private final float volumetricMistMaxSurfaceY;

    // --- Overhead Volumetric Thunderclouds & Metal-Seeking Lightning ---
    private final boolean volumetricThunderclouds;
    private final int thundercloudDayRgb;
    private final int thundercloudNightRgb;
    private final int thundercloudFlashPrimaryRgb;
    private final int thundercloudFlashSecondaryRgb;
    private final float thundercloudElevationBlocks;
    private final float thundercloudThicknessBlocks;
    private final float thundercloudDensity;

    // --- Water-Surface Optical Reflections & Sub-Surface Parallax ---
    private final WaterOpticalMode waterOpticalMode;
    private final int waterPrimaryRgb;
    private final int waterSecondaryRgb;
    private final float waterOpticalIntensity;
    private final float waterParallaxDepthScale;

    // --- Gameplay Environmental Physics & Regional Effects ---
    private final float descentSpeedMultiplier; // 1.0f = vanilla, 1.15f = +15% Aegis fall speed
    private final int jumpBoostAmplifier;       // -1 = none, 0 = Jump Boost I
    private final int passiveRegenIntervalTicks; // 0 = none
    private final BiConsumer<ServerLevel, LivingEntity> customServerTick;

    private BiomeAtmosphereProfile(Builder b) {
        this.biome = b.biome;
        this.customFogDistance = b.customFogDistance;
        this.fogStartBlocks = b.fogStartBlocks;
        this.fogEndBlocks = b.fogEndBlocks;
        this.fogBlendStrength = b.fogBlendStrength;
        this.lightHeldFogReliefBlocks = b.lightHeldFogReliefBlocks;
        this.dayFogTintRgb = b.dayFogTintRgb;
        this.nightFogColorRgb = b.nightFogColorRgb;

        this.nightSkyColorRgb = b.nightSkyColorRgb;
        this.daySkyBrightnessScale = b.daySkyBrightnessScale;
        this.starBrightnessBoost = b.starBrightnessBoost;
        this.skyPhenomenon = b.skyPhenomenon;
        this.phenomenonPrimaryRgb = b.phenomenonPrimaryRgb;
        this.phenomenonSecondaryRgb = b.phenomenonSecondaryRgb;
        this.phenomenonIntensity = b.phenomenonIntensity;

        if (b.eclipseMode != BiomeEclipseMode.NONE && b.eclipseIntensity > 0.0F) {
            this.eclipseMode = b.eclipseMode;
            this.eclipseCoronaPrimaryRgb = b.eclipseCoronaPrimaryRgb;
            this.eclipseCoronaSecondaryRgb = b.eclipseCoronaSecondaryRgb;
            this.eclipseUmbralCoreRgb = b.eclipseUmbralCoreRgb;
            this.eclipseIntensity = b.eclipseIntensity;
        } else if (b.skyPhenomenon == SkyPhenomenonType.ECLIPSE_CORONA && b.phenomenonIntensity > 0.0F) {
            // Automatic seamless upgrade for legacy ECLIPSE_CORONA profiles without double-drawing
            this.eclipseMode = BiomeEclipseMode.ZENITH_RITUAL_CORONA;
            this.eclipseCoronaPrimaryRgb = b.phenomenonPrimaryRgb;
            this.eclipseCoronaSecondaryRgb = b.phenomenonSecondaryRgb;
            this.eclipseUmbralCoreRgb = 0x090A14;
            this.eclipseIntensity = b.phenomenonIntensity;
        } else {
            this.eclipseMode = BiomeEclipseMode.NONE;
            this.eclipseCoronaPrimaryRgb = b.eclipseCoronaPrimaryRgb;
            this.eclipseCoronaSecondaryRgb = b.eclipseCoronaSecondaryRgb;
            this.eclipseUmbralCoreRgb = b.eclipseUmbralCoreRgb;
            this.eclipseIntensity = 0.0F;
        }

        this.sunMode = b.sunMode;
        this.sunHideStrength = b.sunMode == BiomeSunMode.NORMAL ? 0.0F : b.sunHideStrength;
        this.suppressSunriseSunsetGlare = b.sunMode != BiomeSunMode.NORMAL && b.suppressSunriseSunsetGlare;
        this.clearSkyClarityBoost = b.clearSkyClarityBoost;

        this.ambientParticlesPerTick = b.ambientParticlesPerTick;
        this.particleColorRgb = b.particleColorRgb;
        this.particleScale = b.particleScale;
        this.particleLifetimeTicks = b.particleLifetimeTicks;
        this.particleWindVx = b.particleWindVx;
        this.particleWindVy = b.particleWindVy;
        this.particleWindVz = b.particleWindVz;
        this.waterSurfaceSteamColumnsPerTick = b.waterSurfaceSteamColumnsPerTick;
        this.waterSurfaceSteamColorRgb = b.waterSurfaceSteamColorRgb;

        this.volumetricMist = b.volumetricMist;
        this.volumetricMistDayRgb = b.volumetricMistDayRgb;
        this.volumetricMistNightRgb = b.volumetricMistNightRgb;
        this.volumetricMistBaseOffset = b.volumetricMistBaseOffset;
        this.volumetricMistThickness = b.volumetricMistThickness;
        this.volumetricMistDensity = b.volumetricMistDensity;
        this.volumetricMistEmissive = b.volumetricMistEmissive;
        this.volumetricMistDriftSpeed = b.volumetricMistDriftSpeed;
        this.volumetricMistMaxSurfaceY = b.volumetricMistMaxSurfaceY;

        this.volumetricThunderclouds = b.volumetricThunderclouds;
        this.thundercloudDayRgb = b.thundercloudDayRgb;
        this.thundercloudNightRgb = b.thundercloudNightRgb;
        this.thundercloudFlashPrimaryRgb = b.thundercloudFlashPrimaryRgb;
        this.thundercloudFlashSecondaryRgb = b.thundercloudFlashSecondaryRgb;
        this.thundercloudElevationBlocks = b.thundercloudElevationBlocks;
        this.thundercloudThicknessBlocks = b.thundercloudThicknessBlocks;
        this.thundercloudDensity = b.thundercloudDensity;

        this.waterOpticalMode = b.waterOpticalMode;
        this.waterPrimaryRgb = b.waterPrimaryRgb;
        this.waterSecondaryRgb = b.waterSecondaryRgb;
        this.waterOpticalIntensity = b.waterOpticalIntensity;
        this.waterParallaxDepthScale = b.waterParallaxDepthScale;

        this.descentSpeedMultiplier = b.descentSpeedMultiplier;
        this.jumpBoostAmplifier = b.jumpBoostAmplifier;
        this.passiveRegenIntervalTicks = b.passiveRegenIntervalTicks;
        this.customServerTick = b.customServerTick;
    }

    public EntropicaBiome getBiome() { return biome; }
    public boolean hasCustomFogDistance() { return customFogDistance; }
    public float getFogStartBlocks() { return fogStartBlocks; }
    public float getFogEndBlocks() { return fogEndBlocks; }
    public float getFogBlendStrength() { return fogBlendStrength; }
    public float getLightHeldFogReliefBlocks() { return lightHeldFogReliefBlocks; }
    public int getDayFogTintRgb() { return dayFogTintRgb; }
    public int getNightFogColorRgb() { return nightFogColorRgb; }

    public int getNightSkyColorRgb() { return nightSkyColorRgb; }
    public float getDaySkyBrightnessScale() { return daySkyBrightnessScale; }
    public float getStarBrightnessBoost() { return starBrightnessBoost; }
    public SkyPhenomenonType getSkyPhenomenon() { return skyPhenomenon; }
    public int getPhenomenonPrimaryRgb() { return phenomenonPrimaryRgb; }
    public int getPhenomenonSecondaryRgb() { return phenomenonSecondaryRgb; }
    public float getPhenomenonIntensity() { return phenomenonIntensity; }

    public BiomeEclipseMode getEclipseMode() { return eclipseMode; }
    public boolean hasEclipseEffect() { return eclipseMode != BiomeEclipseMode.NONE && eclipseIntensity > 0.0F; }
    public int getEclipseCoronaPrimaryRgb() { return eclipseCoronaPrimaryRgb; }
    public int getEclipseCoronaSecondaryRgb() { return eclipseCoronaSecondaryRgb; }
    public int getEclipseUmbralCoreRgb() { return eclipseUmbralCoreRgb; }
    public float getEclipseIntensity() { return eclipseIntensity; }

    public BiomeSunMode getSunMode() { return sunMode; }
    public boolean hasCustomSunVisibility() { return sunMode != BiomeSunMode.NORMAL && sunHideStrength > 0.0F; }
    public float getSunHideStrength() { return sunHideStrength; }
    public boolean isSuppressSunriseSunsetGlare() { return suppressSunriseSunsetGlare; }
    public boolean isClearSkyClarityBoost() { return clearSkyClarityBoost; }

    public int getAmbientParticlesPerTick() { return ambientParticlesPerTick; }
    public int getParticleColorRgb() { return particleColorRgb; }
    public float getParticleScale() { return particleScale; }
    public int getParticleLifetimeTicks() { return particleLifetimeTicks; }
    public float getParticleWindVx() { return particleWindVx; }
    public float getParticleWindVy() { return particleWindVy; }
    public float getParticleWindVz() { return particleWindVz; }
    public int getWaterSurfaceSteamColumnsPerTick() { return waterSurfaceSteamColumnsPerTick; }
    public int getWaterSurfaceSteamColorRgb() { return waterSurfaceSteamColorRgb; }

    public boolean hasVolumetricMist() { return volumetricMist; }
    public int getVolumetricMistDayRgb() { return volumetricMistDayRgb; }
    public int getVolumetricMistNightRgb() { return volumetricMistNightRgb; }
    public float getVolumetricMistBaseOffset() { return volumetricMistBaseOffset; }
    public float getVolumetricMistThickness() { return volumetricMistThickness; }
    public float getVolumetricMistDensity() { return volumetricMistDensity; }
    public boolean isVolumetricMistEmissive() { return volumetricMistEmissive; }
    public float getVolumetricMistDriftSpeed() { return volumetricMistDriftSpeed; }
    public float getVolumetricMistMaxSurfaceY() { return volumetricMistMaxSurfaceY; }

    public boolean hasVolumetricThunderclouds() { return volumetricThunderclouds; }
    public int getThundercloudDayRgb() { return thundercloudDayRgb; }
    public int getThundercloudNightRgb() { return thundercloudNightRgb; }
    public int getThundercloudFlashPrimaryRgb() { return thundercloudFlashPrimaryRgb; }
    public int getThundercloudFlashSecondaryRgb() { return thundercloudFlashSecondaryRgb; }
    public float getThundercloudElevationBlocks() { return thundercloudElevationBlocks; }
    public float getThundercloudThicknessBlocks() { return thundercloudThicknessBlocks; }
    public float getThundercloudDensity() { return thundercloudDensity; }

    public WaterOpticalMode getWaterOpticalMode() { return waterOpticalMode; }
    public int getWaterPrimaryRgb() { return waterPrimaryRgb; }
    public int getWaterSecondaryRgb() { return waterSecondaryRgb; }
    public float getWaterOpticalIntensity() { return waterOpticalIntensity; }
    public float getWaterParallaxDepthScale() { return waterParallaxDepthScale; }

    public float getDescentSpeedMultiplier() { return descentSpeedMultiplier; }
    public int getJumpBoostAmplifier() { return jumpBoostAmplifier; }
    public int getPassiveRegenIntervalTicks() { return passiveRegenIntervalTicks; }
    public BiConsumer<ServerLevel, LivingEntity> getCustomServerTick() { return customServerTick; }

    public static Builder builder(EntropicaBiome biome) {
        return new Builder(biome);
    }

    public static final class Builder {
        private final EntropicaBiome biome;
        private boolean customFogDistance = false;
        private float fogStartBlocks = 0.0F;
        private float fogEndBlocks = 192.0F;
        private float fogBlendStrength = 1.0F;
        private float lightHeldFogReliefBlocks = 0.0F;
        private int dayFogTintRgb = -1;
        private int nightFogColorRgb = -1;

        private int nightSkyColorRgb = -1;
        private float daySkyBrightnessScale = 1.0F;
        private float starBrightnessBoost = 0.0F;
        private SkyPhenomenonType skyPhenomenon = SkyPhenomenonType.NONE;
        private int phenomenonPrimaryRgb = 0xFFFFFF;
        private int phenomenonSecondaryRgb = 0xA5F3FC;
        private float phenomenonIntensity = 0.65F;

        private BiomeEclipseMode eclipseMode = BiomeEclipseMode.NONE;
        private int eclipseCoronaPrimaryRgb = 0x6366F1;
        private int eclipseCoronaSecondaryRgb = 0xBAE6FD;
        private int eclipseUmbralCoreRgb = 0x090612;
        private float eclipseIntensity = 0.0F;
        private BiomeSunMode sunMode = BiomeSunMode.NORMAL;
        private float sunHideStrength = 0.0F;
        private boolean suppressSunriseSunsetGlare = false;
        private boolean clearSkyClarityBoost = false;

        private int ambientParticlesPerTick = 0;
        private int particleColorRgb = 0xDCF0FF;
        private float particleScale = 0.7F;
        private int particleLifetimeTicks = 60;
        private float particleWindVx = 0.0F;
        private float particleWindVy = -0.02F;
        private float particleWindVz = 0.0F;
        private int waterSurfaceSteamColumnsPerTick = 0;
        private int waterSurfaceSteamColorRgb = 0xECFDFB;

        private boolean volumetricMist = false;
        private int volumetricMistDayRgb = 0xFFFFFF;
        private int volumetricMistNightRgb = 0xFFFFFF;
        private float volumetricMistBaseOffset = 0.0F;
        private float volumetricMistThickness = 0.0F;
        private float volumetricMistDensity = 0.0F;
        private boolean volumetricMistEmissive = false;
        private float volumetricMistDriftSpeed = 1.0F;
        private float volumetricMistMaxSurfaceY = Float.MAX_VALUE;

        private boolean volumetricThunderclouds = false;
        private int thundercloudDayRgb = 0x3D414C;
        private int thundercloudNightRgb = 0x1D212B;
        private int thundercloudFlashPrimaryRgb = 0x38BDF8;
        private int thundercloudFlashSecondaryRgb = 0xFDE047;
        private float thundercloudElevationBlocks = 30.0F;
        private float thundercloudThicknessBlocks = 14.0F;
        private float thundercloudDensity = 0.0F;

        private WaterOpticalMode waterOpticalMode = WaterOpticalMode.NONE;
        private int waterPrimaryRgb = 0xFFFFFF;
        private int waterSecondaryRgb = 0xA5F3FC;
        private float waterOpticalIntensity = 0.0F;
        private float waterParallaxDepthScale = 1.0F;

        private float descentSpeedMultiplier = 1.0F;
        private int jumpBoostAmplifier = -1;
        private int passiveRegenIntervalTicks = 0;
        private BiConsumer<ServerLevel, LivingEntity> customServerTick = null;

        private Builder(EntropicaBiome biome) {
            this.biome = Objects.requireNonNull(biome, "biome");
        }

        public Builder fogDistance(float startBlocks, float endBlocks, float blendStrength) {
            this.customFogDistance = true;
            this.fogStartBlocks = startBlocks;
            this.fogEndBlocks = Math.max(startBlocks + 4.0F, endBlocks);
            this.fogBlendStrength = Math.max(0.0F, Math.min(1.0F, blendStrength));
            return this;
        }

        public Builder lightHeldFogRelief(float bonusBlocksWhenHoldingLight) {
            this.lightHeldFogReliefBlocks = Math.max(0.0F, bonusBlocksWhenHoldingLight);
            return this;
        }

        public Builder fogColors(int dayFogTintRgb, int nightFogColorRgb) {
            this.dayFogTintRgb = dayFogTintRgb;
            this.nightFogColorRgb = nightFogColorRgb;
            return this;
        }

        public Builder customFog(float startBlocks, float endBlocks, float blendStrength,
                                 float bonusBlocksWhenHoldingLight, int dayFogTintRgb, int nightFogColorRgb) {
            return this.fogDistance(startBlocks, endBlocks, blendStrength)
                    .lightHeldFogRelief(bonusBlocksWhenHoldingLight)
                    .fogColors(dayFogTintRgb, nightFogColorRgb);
        }

        public Builder nightSkyColor(int rgb) {
            this.nightSkyColorRgb = rgb & 0xFFFFFF;
            return this;
        }

        public Builder daySkyBrightnessScale(float scale) {
            this.daySkyBrightnessScale = Math.max(0.05F, Math.min(1.5F, scale));
            return this;
        }

        public Builder starBrightnessBoost(float boost) {
            this.starBrightnessBoost = Math.max(0.0F, Math.min(1.0F, boost));
            return this;
        }

        public Builder skyPhenomenon(SkyPhenomenonType type, int primaryRgb, int secondaryRgb, float intensity) {
            this.skyPhenomenon = Objects.requireNonNull(type, "type");
            this.phenomenonPrimaryRgb = primaryRgb & 0xFFFFFF;
            this.phenomenonSecondaryRgb = secondaryRgb & 0xFFFFFF;
            this.phenomenonIntensity = Math.max(0.0F, Math.min(1.0F, intensity));
            return this;
        }

        public Builder eclipseEffect(
                BiomeEclipseMode mode,
                int coronaPrimaryRgb,
                int coronaSecondaryRgb,
                int umbralCoreRgb,
                float intensity) {
            this.eclipseMode = Objects.requireNonNull(mode, "mode");
            this.eclipseCoronaPrimaryRgb = coronaPrimaryRgb & 0xFFFFFF;
            this.eclipseCoronaSecondaryRgb = coronaSecondaryRgb & 0xFFFFFF;
            this.eclipseUmbralCoreRgb = umbralCoreRgb & 0xFFFFFF;
            this.eclipseIntensity = mode == BiomeEclipseMode.NONE
                    ? 0.0F
                    : Math.max(0.0F, Math.min(1.0F, intensity));
            return this;
        }

        public Builder sunVisibility(
                BiomeSunMode mode,
                float sunHideStrength,
                boolean suppressSunriseSunsetGlare,
                boolean clearSkyClarityBoost) {
            this.sunMode = Objects.requireNonNull(mode, "mode");
            this.sunHideStrength = mode == BiomeSunMode.NORMAL
                    ? 0.0F
                    : Math.max(0.0F, Math.min(1.0F, sunHideStrength));
            this.suppressSunriseSunsetGlare = mode != BiomeSunMode.NORMAL && suppressSunriseSunsetGlare;
            this.clearSkyClarityBoost = clearSkyClarityBoost;
            return this;
        }

        public Builder driftingParticles(int countPerTick, int colorRgb, float scale, int lifetimeTicks,
                                         float windVx, float windVy, float windVz) {
            this.ambientParticlesPerTick = Math.max(0, countPerTick);
            this.particleColorRgb = colorRgb & 0xFFFFFF;
            this.particleScale = scale;
            this.particleLifetimeTicks = Math.max(10, lifetimeTicks);
            this.particleWindVx = windVx;
            this.particleWindVy = windVy;
            this.particleWindVz = windVz;
            return this;
        }

        public Builder ambientParticles(int countPerTick, int colorRgb, float scale, int lifetimeTicks,
                                        float windVx, float windVy, float windVz) {
            return this.driftingParticles(countPerTick, colorRgb, scale, lifetimeTicks, windVx, windVy, windVz);
        }

        public Builder waterSurfaceSteam(int columnsPerTick, int steamColorRgb) {
            this.waterSurfaceSteamColumnsPerTick = Math.max(0, columnsPerTick);
            this.waterSurfaceSteamColorRgb = steamColorRgb & 0xFFFFFF;
            return this;
        }

        public Builder volumetricMist(int dayMistRgb, int nightMistRgb, float baseOffsetAboveSurface,
                                      float thicknessBlocks, float density, boolean emissiveGlow, float driftSpeed) {
            this.volumetricMist = density > 0.0F && thicknessBlocks > 0.0F;
            this.volumetricMistDayRgb = dayMistRgb & 0xFFFFFF;
            this.volumetricMistNightRgb = nightMistRgb & 0xFFFFFF;
            this.volumetricMistBaseOffset = baseOffsetAboveSurface;
            this.volumetricMistThickness = Math.max(0.25F, thicknessBlocks);
            this.volumetricMistDensity = Math.max(0.0F, Math.min(1.0F, density));
            this.volumetricMistEmissive = emissiveGlow;
            this.volumetricMistDriftSpeed = Math.max(0.0F, driftSpeed);
            return this;
        }

        public Builder volumetricMistMaxSurfaceY(float maxSurfaceY) {
            this.volumetricMistMaxSurfaceY = maxSurfaceY;
            return this;
        }

        public Builder volumetricThunderclouds(
                int dayCloudRgb,
                int nightCloudRgb,
                int flashPrimaryRgb,
                int flashSecondaryRgb,
                float elevationAboveSurfaceBlocks,
                float thicknessBlocks,
                float density) {
            this.volumetricThunderclouds = density > 0.0F && thicknessBlocks > 0.0F;
            this.thundercloudDayRgb = dayCloudRgb & 0xFFFFFF;
            this.thundercloudNightRgb = nightCloudRgb & 0xFFFFFF;
            this.thundercloudFlashPrimaryRgb = flashPrimaryRgb & 0xFFFFFF;
            this.thundercloudFlashSecondaryRgb = flashSecondaryRgb & 0xFFFFFF;
            this.thundercloudElevationBlocks = Math.max(12.0F, elevationAboveSurfaceBlocks);
            this.thundercloudThicknessBlocks = Math.max(4.0F, thicknessBlocks);
            this.thundercloudDensity = Math.max(0.0F, Math.min(1.0F, density));
            return this;
        }

        public Builder waterOptics(WaterOpticalMode mode, int primaryRgb, int secondaryRgb,
                                   float intensity, float parallaxDepthScale) {
            this.waterOpticalMode = Objects.requireNonNull(mode, "mode");
            this.waterPrimaryRgb = primaryRgb & 0xFFFFFF;
            this.waterSecondaryRgb = secondaryRgb & 0xFFFFFF;
            this.waterOpticalIntensity = mode == WaterOpticalMode.NONE
                    ? 0.0F
                    : Math.max(0.0F, Math.min(1.0F, intensity));
            this.waterParallaxDepthScale = Math.max(0.1F, Math.min(4.0F, parallaxDepthScale));
            return this;
        }

        public Builder descentSpeedMultiplier(float multiplier) {
            this.descentSpeedMultiplier = Math.max(0.1F, Math.min(3.0F, multiplier));
            return this;
        }

        public Builder jumpBoost(int amplifier) {
            this.jumpBoostAmplifier = amplifier;
            return this;
        }

        public Builder passiveSanctuaryRegen(int intervalTicks) {
            this.passiveRegenIntervalTicks = Math.max(0, intervalTicks);
            return this;
        }

        public Builder customServerTick(BiConsumer<ServerLevel, LivingEntity> tickAction) {
            this.customServerTick = tickAction;
            return this;
        }

        public BiomeAtmosphereProfile build() {
            return new BiomeAtmosphereProfile(this);
        }
    }
}
