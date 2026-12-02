package ddraig.net.entropica.client.worldgen;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import ddraig.net.entropica.mixin.RenderPipelinesAccessor;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

/**
 * Shared no-depth-write {@link RenderType} helpers for Entropica's custom biome volumetric mist,
 * water-surface optics, overhead sky phenomena, and non-additive umbral eclipse occluders.
 *
 * <p>Guarantees {@code writeDepth == false} across Fast, Fancy, Fabulous!, Sodium/Embeddium, and
 * Iris/Oculus shader pipelines, and routes into {@code LevelRenderer.getTranslucentTarget()} when
 * vanilla <i>Fabulous!</i> transparency compositing ({@code transparency.fsh}) is active so custom
 * fog/mist/sky layers never overwrite {@code MainDepthSampler} or erase translucent blocks like ice,
 * stained glass, or water.</p>
 *
 * <p>For sky-dome phenomena (cloud-to-cloud lightning, solar/twilight eclipses, auroras, void rifts,
 * and stardust veils), {@link #skyPhenomenaEmissive(ResourceLocation)} and
 * {@link #translucentUmbralOccluder(ResourceLocation)} use {@link RenderType#debugStructureQuads()}
 * ({@link RenderPipelines#DEBUG_STRUCTURE_QUADS}: {@code core/position_color},
 * {@code writeDepth == false}, {@code LEQUAL_DEPTH_TEST}, {@code cull == false},
 * {@code BlendFunction.TRANSLUCENT}, and <b>no {@code Fog} uniform</b>) when no external shaderpack
 * is active, preventing {@code entity.fsh} terrain-fog washout in dense-fog biomes
 * ({@code fogEnd = 68..96}) with zero raw {@code RenderSystem} state mutations. When an Iris/Oculus
 * shaderpack is active, {@link #skyPhenomenaEmissive(ResourceLocation)} automatically delegates to
 * {@link #translucentAtmosphere(ResourceLocation)} so shaderpack emissive HDR bloom engages cleanly
 * alongside {@link ShaderModCompatBridge} attenuation.</p>
 */
public final class BiomeRenderTypes {
    private static final RenderStateShard.OutputStateShard FABULOUS_TRANSLUCENT_OUTPUT =
            new RenderStateShard.OutputStateShard("entropica_fabulous_translucent_target", () -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc != null && mc.levelRenderer != null) {
                    RenderTarget translucent = mc.levelRenderer.getTranslucentTarget();
                    if (translucent != null) {
                        return translucent;
                    }
                }
                return mc.getMainRenderTarget();
            });

    private static final Function<ResourceLocation, RenderType> FABULOUS_TRANSLUCENT_EMISSIVE =
            Util.memoize(texture -> {
                try {
                    RenderType.CompositeState state = RenderType.CompositeState.builder()
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, false))
                            .setLightmapState(RenderStateShard.LIGHTMAP)
                            .setOverlayState(RenderStateShard.OVERLAY)
                            .setOutputState(FABULOUS_TRANSLUCENT_OUTPUT)
                            .createCompositeState(false);
                    return RenderType.create(
                            "entropica_biome_translucent_atmosphere",
                            1536,
                            false,
                            false,
                            RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE,
                            state
                    );
                } catch (Throwable ignored) {
                    return RenderType.entityTranslucentEmissive(texture, false);
                }
            });

    private static final Function<ResourceLocation, RenderType> FABULOUS_UMBRAL_OCCLUDER = Util.memoize(texture -> {
        try {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                    .setOutputState(FABULOUS_TRANSLUCENT_OUTPUT)
                    .createCompositeState(false);
            return RenderType.create(
                    "entropica_biome_umbral_occluder_fabulous",
                    1536,
                    false,
                    true,
                    RenderPipelines.DEBUG_STRUCTURE_QUADS,
                    state
            );
        } catch (Throwable ignored) {
            return RenderType.debugStructureQuads();
        }
    });

    private static final RenderPipeline SKY_TEXTURED_CLOUDS_PIPELINE = RenderPipeline.builder()
            .withLocation(ResourceLocation.fromNamespaceAndPath("entropica", "pipeline/sky_textured_clouds"))
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withVertexShader("core/position_tex_color")
            .withFragmentShader("core/position_tex_color")
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
            .build();

    private static final Function<ResourceLocation, RenderType> SKY_TEXTURED_CLOUDS_STANDARD =
            Util.memoize(texture -> RenderType.create(
                    "entropica_sky_textured_clouds",
                    1536,
                    false,
                    false,
                    SKY_TEXTURED_CLOUDS_PIPELINE,
                    RenderType.CompositeState.builder()
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, false))
                            .createCompositeState(false)
            ));

    private static final Function<ResourceLocation, RenderType> SKY_TEXTURED_CLOUDS_FABULOUS =
            Util.memoize(texture -> RenderType.create(
                    "entropica_sky_textured_clouds_fabulous",
                    1536,
                    false,
                    false,
                    SKY_TEXTURED_CLOUDS_PIPELINE,
                    RenderType.CompositeState.builder()
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, false))
                            .setOutputState(FABULOUS_TRANSLUCENT_OUTPUT)
                            .createCompositeState(false)
            ));

    private static final Function<ResourceLocation, RenderType> FABULOUS_SKY_PHENOMENA_FOG_EXEMPT = Util.memoize(texture -> {
        try {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                    .setOutputState(FABULOUS_TRANSLUCENT_OUTPUT)
                    .createCompositeState(false);
            return RenderType.create(
                    "entropica_biome_sky_phenomena_fabulous",
                    1536,
                    false,
                    false,
                    RenderPipelines.DEBUG_STRUCTURE_QUADS,
                    state
            );
        } catch (Throwable ignored) {
            return RenderType.debugStructureQuads();
        }
    });

    private BiomeRenderTypes() {}

    /**
     * Returns the fog-exempt {@link RenderPipeline} for long-range 3D volumetric thunderclouds so
     * NeoForge ({@code RegisterRenderPipelinesEvent}) and Fabric ({@code RenderPipelines.register})
     * precompile and retain it across {@code ShaderManager} resource reloads.
     */
    public static RenderPipeline skyTexturedCloudsPipeline() {
        return SKY_TEXTURED_CLOUDS_PIPELINE;
    }

    /**
     * Registers custom biome sky/cloud {@link RenderPipeline}s into {@link RenderPipelines} so
     * {@code ShaderManager} compiles them during startup and every F3+T reload.
     */
    public static void registerPipelines() {
        try {
            RenderPipelinesAccessor.entropica$register(SKY_TEXTURED_CLOUDS_PIPELINE);
        } catch (Throwable ignored) {
            // Safe no-op in headless unit tests where Mixin is inactive
        }
    }

    /**
     * Returns a translucent emissive {@link RenderType} with {@code writeDepth = false} that is
     * safe for translucent blocks (ice, glass, water) in Fast, Fancy, Fabulous!, Sodium, and Iris.
     * Used for world-space volumetric mist and water-surface optics that participate in terrain fog.
     */
    public static RenderType translucentAtmosphere(ResourceLocation texture) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.levelRenderer != null && mc.levelRenderer.getTranslucentTarget() != null) {
            return FABULOUS_TRANSLUCENT_EMISSIVE.apply(texture);
        }
        return RenderType.entityTranslucentEmissive(texture, false);
    }

    /**
     * Returns a fog-exempt unlit translucent {@link RenderType} with {@code writeDepth = false} and
     * {@code LEQUAL} depth testing for overhead sky phenomena (cloud-to-cloud lightning, eclipse
     * coronas, auroras, void rifts, ice halos, and stardust veils).
     *
     * <p>In vanilla / Sodium / Fabulous! pipelines, uses {@link RenderType#debugStructureQuads()}
     * ({@link RenderPipelines#DEBUG_STRUCTURE_QUADS}, {@code core/position_color}, no {@code Fog}
     * uniform) so thick ground fog ({@code fogEnd = 68..96}) never washes out sky colors while
     * mountains and trees still depth-occlude the sky cleanly. When an Iris/Oculus shaderpack is
     * active, delegates to {@link #translucentAtmosphere(ResourceLocation)} so shaderpack emissive
     * HDR bloom engages properly.</p>
     */
    public static RenderType skyPhenomenaEmissive(ResourceLocation texture) {
        if (ShaderModCompatBridge.isShaderPackActive()) {
            return translucentAtmosphere(texture);
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.levelRenderer != null && mc.levelRenderer.getTranslucentTarget() != null) {
            return FABULOUS_SKY_PHENOMENA_FOG_EXEMPT.apply(texture);
        }
        return RenderType.debugStructureQuads();
    }

    /**
     * Returns a fog-exempt, double-sided ({@code cull == false}), standard-alpha (non-additive,
     * non-emissive) translucent {@link RenderType} with {@code writeDepth = false}
     * ({@link RenderType#debugStructureQuads()} / {@link RenderPipelines#DEBUG_STRUCTURE_QUADS})
     * so dark umbral eclipse cores ({@code #090612} / {@code #0B0719}) render genuinely dark
     * against bright daytime skies without terrain-fog grey washout, back-face culling, or HDR
     * bloom washout.
     */
    public static RenderType translucentUmbralOccluder(ResourceLocation texture) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.levelRenderer != null && mc.levelRenderer.getTranslucentTarget() != null) {
            return FABULOUS_UMBRAL_OCCLUDER.apply(texture);
        }
        return RenderType.debugStructureQuads();
    }

    /**
     * Returns a fog-exempt, textured, double-sided ({@code cull == false}) translucent {@link RenderType}
     * with {@code writeDepth == false} and {@code LEQUAL} depth testing for long-range 3D volumetric
     * thunderclouds ({@code 240..384m} visibility without {@code entity.fsh} terrain-fog washout).
     * When an Iris/Oculus shaderpack is active, delegates to {@link #translucentAtmosphere(ResourceLocation)}.
     */
    public static RenderType skyTexturedClouds(ResourceLocation texture) {
        if (ShaderModCompatBridge.isShaderPackActive()) {
            return translucentAtmosphere(texture);
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.levelRenderer != null && mc.levelRenderer.getTranslucentTarget() != null) {
            return SKY_TEXTURED_CLOUDS_FABULOUS.apply(texture);
        }
        return SKY_TEXTURED_CLOUDS_STANDARD.apply(texture);
    }

    /**
     * Pure headless-safe check confirming that the long-range textured thundercloud pipeline disables
     * depth writes, disables culling, and omits the terrain {@code Fog} UBO.
     */
    public static boolean isSkyTexturedCloudsFogExemptInVanilla() {
        return !SKY_TEXTURED_CLOUDS_PIPELINE.isWriteDepth()
                && !SKY_TEXTURED_CLOUDS_PIPELINE.isCull()
                && SKY_TEXTURED_CLOUDS_PIPELINE.getUniforms().stream()
                        .noneMatch(u -> u.name().contains("Fog"));
    }

    /**
     * Pure headless-safe check confirming that all underlying atmosphere, sky-phenomena, and
     * umbral eclipse {@link RenderPipelines} disable depth buffer writes ({@code writeDepth == false}).
     */
    public static boolean isDepthWriteDisabled() {
        return !RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE.isWriteDepth()
                && !RenderPipelines.DEBUG_STRUCTURE_QUADS.isWriteDepth()
                && !RenderPipelines.BEACON_BEAM_TRANSLUCENT.isWriteDepth()
                && !SKY_TEXTURED_CLOUDS_PIPELINE.isWriteDepth();
    }

    /**
     * Pure headless-safe check confirming that the umbral occluder pipeline disables depth writes.
     */
    public static boolean isUmbralOccluderDepthWriteDisabled() {
        return !RenderPipelines.DEBUG_STRUCTURE_QUADS.isWriteDepth();
    }

    /**
     * Pure headless-safe check confirming that the vanilla/Sodium sky-phenomena pipeline omits
     * the terrain {@code Fog} UBO (preventing {@code apply_fog} washout) and disables depth writes.
     */
    public static boolean isSkyPhenomenaFogExemptInVanilla() {
        return !RenderPipelines.DEBUG_STRUCTURE_QUADS.isWriteDepth()
                && RenderPipelines.DEBUG_STRUCTURE_QUADS.getUniforms().stream()
                        .noneMatch(u -> u.name().contains("Fog"));
    }
}
