package ddraig.net.entropica.client.renderer;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.client.worldgen.ShaderModCompatBridge;
import ddraig.net.entropica.mixin.RenderPipelinesAccessor;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

/**
 * Shared no-depth-write {@link RenderType} factories, additive glow {@link RenderPipeline},
 * texture constants, and pure headless-safe Materia atlas resolvers for Entropica's 24-texture
 * Spellcrafting VFX, volumetric Blink fog, overhead Skyfall rifts, and arcane filigree suite.
 *
 * <p>All spell energy, rune-seal, filigree, projectile, summon, and volumetric Blink fog passes
 * enforce {@code writeDepth == false}, {@code cull == false}, and {@link DefaultVertexFormat#NEW_ENTITY},
 * routing into {@code LevelRenderer.getTranslucentTarget()} whenever vanilla <i>Fabulous!</i>
 * compositing is active and delegating additive passes cleanly to emissive alpha when an external
 * Iris/Oculus shaderpack is active via {@link ShaderModCompatBridge#isShaderPackActive()}.</p>
 */
public final class SpellVfxRenderTypes {

    // --- 1. 24 Dedicated Spell VFX Texture Locations ---
    public static final ResourceLocation BEAM_STREAK_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_beam_streak.png");
    public static final ResourceLocation PILLAR_CORE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_pillar_core.png");
    public static final ResourceLocation VOLTAIC_CORE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_voltaic_core.png");
    public static final ResourceLocation CHAIN_TETHERS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_chain_tethers.png");
    public static final ResourceLocation SLASH_CRESCENT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_slash_crescent.png");
    public static final ResourceLocation SLASH_PLANAR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_slash_planar.png");
    public static final ResourceLocation ARCANE_RUNE_RING_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_arcane_rune_ring.png");
    public static final ResourceLocation RITUAL_INNER_SIGIL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_ritual_inner_sigil.png");
    public static final ResourceLocation SHOCKWAVE_RING_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_shockwave_ring.png");
    public static final ResourceLocation IMPACT_RIFT_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_impact_rift.png");
    public static final ResourceLocation VORTEX_PLUME_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_vortex_plume.png");
    public static final ResourceLocation ELEMENTAL_WISPS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_elemental_wisps.png");
    public static final ResourceLocation WARD_HEX_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_ward_hex.png");
    public static final ResourceLocation WARD_FLARE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_ward_flare.png");
    public static final ResourceLocation RIBBON_TRAIL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_ribbon_trail.png");
    public static final ResourceLocation RIBBON_VARIANTS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_ribbon_variants.png");
    public static final ResourceLocation BLINK_CLOUD_PUFF_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_blink_cloud_puff.png");
    public static final ResourceLocation BLINK_MIST_WAKE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_blink_mist_wake.png");
    public static final ResourceLocation SKYFALL_RIFTS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_skyfall_rifts.png");
    public static final ResourceLocation SKYFALL_RIM_CURTAIN_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_skyfall_rim_curtain.png");
    public static final ResourceLocation CAST_CIRCLE_ATLAS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_cast_circle_atlas.png");
    public static final ResourceLocation FILIGREE_CROWN_BAND_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_filigree_crown_band.png");
    public static final ResourceLocation FILIGREE_CORNER_SCROLLS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_filigree_corner_scrolls.png");
    public static final ResourceLocation ARCANE_SPARK_FLAIR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("entropica", "textures/vfx/spell_arcane_spark_flair.png");

    public static final List<ResourceLocation> ALL_SPELL_VFX_TEXTURES = List.of(
            BEAM_STREAK_TEXTURE,
            PILLAR_CORE_TEXTURE,
            VOLTAIC_CORE_TEXTURE,
            CHAIN_TETHERS_TEXTURE,
            SLASH_CRESCENT_TEXTURE,
            SLASH_PLANAR_TEXTURE,
            ARCANE_RUNE_RING_TEXTURE,
            RITUAL_INNER_SIGIL_TEXTURE,
            SHOCKWAVE_RING_TEXTURE,
            IMPACT_RIFT_TEXTURE,
            VORTEX_PLUME_TEXTURE,
            ELEMENTAL_WISPS_TEXTURE,
            WARD_HEX_TEXTURE,
            WARD_FLARE_TEXTURE,
            RIBBON_TRAIL_TEXTURE,
            RIBBON_VARIANTS_TEXTURE,
            BLINK_CLOUD_PUFF_TEXTURE,
            BLINK_MIST_WAKE_TEXTURE,
            SKYFALL_RIFTS_TEXTURE,
            SKYFALL_RIM_CURTAIN_TEXTURE,
            CAST_CIRCLE_ATLAS_TEXTURE,
            FILIGREE_CROWN_BAND_TEXTURE,
            FILIGREE_CORNER_SCROLLS_TEXTURE,
            ARCANE_SPARK_FLAIR_TEXTURE
    );

    // --- 2. Additive Glow RenderPipeline ---
    public static final RenderPipeline SPELL_ADDITIVE_GLOW_PIPELINE = RenderPipeline.builder()
            .withLocation(ResourceLocation.fromNamespaceAndPath("entropica", "pipeline/spell_additive_glow"))
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withUniform("Fog", UniformType.UNIFORM_BUFFER)
            .withUniform("Lighting", UniformType.UNIFORM_BUFFER)
            .withVertexShader("core/entity")
            .withFragmentShader("core/entity")
            .withSampler("Sampler0")
            .withShaderDefine("EMISSIVE")
            .withShaderDefine("NO_OVERLAY")
            .withShaderDefine("NO_CARDINAL_LIGHTING")
            .withBlend(BlendFunction.LIGHTNING)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS)
            .build();

    // --- 3. Fabulous! Output Target & Memoized RenderType Caches ---
    private static final RenderStateShard.OutputStateShard FABULOUS_TRANSLUCENT_OUTPUT =
            new RenderStateShard.OutputStateShard("entropica_spell_fabulous_translucent_target", () -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc != null && mc.levelRenderer != null) {
                    RenderTarget translucent = mc.levelRenderer.getTranslucentTarget();
                    if (translucent != null) {
                        return translucent;
                    }
                }
                return mc.getMainRenderTarget();
            });

    private static final Function<ResourceLocation, RenderType> SPELL_TRANSLUCENT_STANDARD =
            Util.memoize(texture -> {
                try {
                    RenderType.CompositeState state = RenderType.CompositeState.builder()
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, false))
                            .setLightmapState(RenderStateShard.LIGHTMAP)
                            .setOverlayState(RenderStateShard.OVERLAY)
                            .createCompositeState(false);
                    return RenderType.create(
                            "entropica_spell_translucent",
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

    private static final Function<ResourceLocation, RenderType> SPELL_TRANSLUCENT_FABULOUS =
            Util.memoize(texture -> {
                try {
                    RenderType.CompositeState state = RenderType.CompositeState.builder()
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, false))
                            .setLightmapState(RenderStateShard.LIGHTMAP)
                            .setOverlayState(RenderStateShard.OVERLAY)
                            .setOutputState(FABULOUS_TRANSLUCENT_OUTPUT)
                            .createCompositeState(false);
                    return RenderType.create(
                            "entropica_spell_translucent_fabulous",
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

    private static final Function<ResourceLocation, RenderType> SPELL_ADDITIVE_GLOW_STANDARD =
            Util.memoize(texture -> {
                try {
                    RenderType.CompositeState state = RenderType.CompositeState.builder()
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, false))
                            .setLightmapState(RenderStateShard.LIGHTMAP)
                            .setOverlayState(RenderStateShard.OVERLAY)
                            .createCompositeState(false);
                    return RenderType.create(
                            "entropica_spell_additive_glow",
                            1536,
                            false,
                            false,
                            SPELL_ADDITIVE_GLOW_PIPELINE,
                            state
                    );
                } catch (Throwable ignored) {
                    return SPELL_TRANSLUCENT_STANDARD.apply(texture);
                }
            });

    private static final Function<ResourceLocation, RenderType> SPELL_ADDITIVE_GLOW_FABULOUS =
            Util.memoize(texture -> {
                try {
                    RenderType.CompositeState state = RenderType.CompositeState.builder()
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, false))
                            .setLightmapState(RenderStateShard.LIGHTMAP)
                            .setOverlayState(RenderStateShard.OVERLAY)
                            .setOutputState(FABULOUS_TRANSLUCENT_OUTPUT)
                            .createCompositeState(false);
                    return RenderType.create(
                            "entropica_spell_additive_glow_fabulous",
                            1536,
                            false,
                            false,
                            SPELL_ADDITIVE_GLOW_PIPELINE,
                            state
                    );
                } catch (Throwable ignored) {
                    return SPELL_TRANSLUCENT_FABULOUS.apply(texture);
                }
            });

    private static final Function<ResourceLocation, RenderType> SPELL_VOLUMETRIC_FOG_STANDARD =
            Util.memoize(texture -> {
                try {
                    RenderType.CompositeState state = RenderType.CompositeState.builder()
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, true))
                            .setLightmapState(RenderStateShard.LIGHTMAP)
                            .setOverlayState(RenderStateShard.OVERLAY)
                            .createCompositeState(false);
                    return RenderType.create(
                            "entropica_spell_volumetric_fog",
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

    private static final Function<ResourceLocation, RenderType> SPELL_VOLUMETRIC_FOG_FABULOUS =
            Util.memoize(texture -> {
                try {
                    RenderType.CompositeState state = RenderType.CompositeState.builder()
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, true))
                            .setLightmapState(RenderStateShard.LIGHTMAP)
                            .setOverlayState(RenderStateShard.OVERLAY)
                            .setOutputState(FABULOUS_TRANSLUCENT_OUTPUT)
                            .createCompositeState(false);
                    return RenderType.create(
                            "entropica_spell_volumetric_fog_fabulous",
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

    private SpellVfxRenderTypes() {
    }

    /**
     * Returns the custom additive glow {@link RenderPipeline} ({@link BlendFunction#LIGHTNING},
     * {@code writeDepth = false}, {@code cull = false}, {@link DefaultVertexFormat#NEW_ENTITY})
     * for NeoForge and Fabric pipeline registration.
     */
    public static RenderPipeline spellAdditiveGlowPipeline() {
        return SPELL_ADDITIVE_GLOW_PIPELINE;
    }

    /**
     * Registers {@link #SPELL_ADDITIVE_GLOW_PIPELINE} into {@link RenderPipelines} so
     * {@code ShaderManager} compiles and retains it across startup and resource reloads.
     */
    public static void registerPipelines() {
        try {
            RenderPipelinesAccessor.entropica$register(SPELL_ADDITIVE_GLOW_PIPELINE);
        } catch (Throwable ignored) {
            // Safe no-op in headless unit tests where Mixin is inactive
        }
    }

    private static boolean isFabulousTranslucentTargetActive() {
        try {
            Minecraft mc = Minecraft.getInstance();
            return mc != null && mc.levelRenderer != null && mc.levelRenderer.getTranslucentTarget() != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Nearest-neighbor ({@code blur = false}) emissive alpha {@link RenderType} with
     * {@code writeDepth = false} for crisp pixel-art spell masks and dark/occluding Materia.
     */
    public static RenderType spellTranslucent(ResourceLocation texture) {
        if (isFabulousTranslucentTargetActive()) {
            return SPELL_TRANSLUCENT_FABULOUS.apply(texture);
        }
        return SPELL_TRANSLUCENT_STANDARD.apply(texture);
    }

    /**
     * Nearest-neighbor ({@code blur = false}) additive glow {@link RenderType} with
     * {@code writeDepth = false}. Automatically delegates to {@link #spellTranslucent(ResourceLocation)}
     * when an Iris/Oculus shaderpack is active so external HDR bloom handles luminance cleanly.
     */
    public static RenderType spellAdditiveGlow(ResourceLocation texture) {
        if (ShaderModCompatBridge.isShaderPackActive()) {
            return spellTranslucent(texture);
        }
        if (isFabulousTranslucentTargetActive()) {
            return SPELL_ADDITIVE_GLOW_FABULOUS.apply(texture);
        }
        return SPELL_ADDITIVE_GLOW_STANDARD.apply(texture);
    }

    /**
     * Returns {@code true} for dark/abyssal/occluding Materia types whose deep indigo, charcoal,
     * or pitch-black silhouettes must use standard alpha blending rather than additive light.
     */
    public static boolean usesDarkNonAdditiveBlend(@Nullable EssenceType essence) {
        if (essence == null) {
            return false;
        }
        return switch (essence) {
            case VOID, UMBRAL, NULL_U, OBLIVION, PENUMBRA, ECLIPSE,
                 CATACLYSM, ESCHATON, SINGULARITY, VACUUM, OBLIVIATE -> true;
            default -> false;
        };
    }

    /**
     * Selects {@link #spellTranslucent(ResourceLocation)} for dark non-additive Materia and
     * {@link #spellAdditiveGlow(ResourceLocation)} for luminous Materia.
     */
    public static RenderType spellEnergyForEssence(@Nullable EssenceType essence, ResourceLocation texture) {
        return usesDarkNonAdditiveBlend(essence) ? spellTranslucent(texture) : spellAdditiveGlow(texture);
    }

    /**
     * Bilinear-filtered ({@code blur = true}) emissive translucent {@link RenderType} with
     * {@code writeDepth = false} for smooth Perlin-Worley 3D Blink volumetric cloud puffs and mist wakes.
     */
    public static RenderType spellVolumetricFog(ResourceLocation texture) {
        if (isFabulousTranslucentTargetActive()) {
            return SPELL_VOLUMETRIC_FOG_FABULOUS.apply(texture);
        }
        return SPELL_VOLUMETRIC_FOG_STANDARD.apply(texture);
    }

    /**
     * Pure headless-safe check confirming that spell VFX pipelines disable depth writes and back-face culling.
     */
    public static boolean isDepthWriteDisabled() {
        return !SPELL_ADDITIVE_GLOW_PIPELINE.isWriteDepth()
                && !SPELL_ADDITIVE_GLOW_PIPELINE.isCull()
                && !RenderPipelines.ENTITY_TRANSLUCENT_EMISSIVE.isWriteDepth();
    }

    // --- 4. Pure Headless-Safe Atlas Index Resolvers ---

    /**
     * Resolves the {@code 0..7} horizontal strip row in {@link #CHAIN_TETHERS_TEXTURE} ({@code 64x256})
     * matching each Materia's Guide {@code Flow: Chains} 3D tether archetype.
     */
    public static int resolveChainTetherRow(@Nullable EssenceType essence) {
        if (essence == null) {
            return 1;
        }
        return switch (essence) {
            case LIGHTNING, STATIC, ASTRAL, VOLT -> 0;
            case REGULAR, AIR, AURA, STORM, DAWN, AETHER, TERMINUS, AUREOLE, ETHER, KINETIC -> 1;
            case WATER, OASIS, ABYSS, SPRING, GENESIS, VAPOR, FLOW, UMBRAL_WATER -> 2;
            case NATURE, OVERGROWTH, SPORE, BLIGHT, SYLVAN, EMPYREAN, GROWTH, PRIMAL -> 3;
            case NETHER, MAGMA, SOULFIRE, PYRE, OBLIVION, CATACLYSM, IGNIS, FERVOR, HEAT, RADIANT_FIRE -> 4;
            case RADIANT, NULL_R, AURORA, MIRAGE, CELESTIAL, PRISMATIC, APOTHEOSIS, PHOTON -> 5;
            case EARTH, ARID, DUST, AMBER, AEGIS, BARROW, TAIGA, FROZEN, GLACIAL, RIME, FROST, STASIS, DESOLATION -> 6;
            case UMBRAL, UNDEAD, VOID, VITAE, BLOOD, ECLIPSE, NULL_U, WRAITH, PENUMBRA, MIASMA, ENTROPIC, ESCHATON, ENTROPICA,
                 VESPER, SHADOW, SILENCE, OBLIVIATE, SINGULARITY -> 7;
            default -> 1;
        };
    }

    /**
     * Resolves the {@code 0..5} cell index ({@code col = cell % 3, row = cell / 3}) in
     * {@link #SKYFALL_RIFTS_TEXTURE} ({@code 192x128} {@code 3x2} atlas) for overhead Skyfall gates.
     */
    public static int resolveSkyfallRiftCell(@Nullable EssenceType essence) {
        if (essence == null) {
            return 4;
        }
        return switch (essence) {
            case AIR, WATER, ARID, LIGHTNING, STORM, DUST, OASIS, BLOOD, VAPOR, MIRAGE, STATIC,
                 FLOW, VOLT, KINETIC -> 0;
            case NATURE, OVERGROWTH, SPORE, VITAE, AMBER, SPRING, SYLVAN, MIASMA, GENESIS, EMPYREAN,
                 GROWTH, PRIMAL -> 1;
            case EARTH, NETHER, MAGMA, TAIGA, AEGIS, BARROW, PYRE, OBLIVION, CATACLYSM,
                 IGNIS, FERVOR, HEAT, DESOLATION, GRAVITY -> 2;
            case FROZEN, GLACIAL, ABYSS, AURORA, RIME, TERMINUS,
                 FROST, STASIS, UMBRAL_WATER -> 3;
            case REGULAR, RADIANT, UMBRAL, AURA, ECLIPSE, NULL_R, DAWN, AUREOLE, VESPER, PENUMBRA,
                 AETHER, CELESTIAL, PRISMATIC, APOTHEOSIS, RADIANT_FIRE, EQUINOX, PHOTON -> 4;
            case UNDEAD, VOID, BLIGHT, ASTRAL, SOULFIRE, NULL_U, WRAITH, ENTROPIC, ESCHATON, ENTROPICA,
                 SINGULARITY, OBLIVIATE, VACUUM, SHADOW, SILENCE, ECTO -> 5;
            default -> 4;
        };
    }

    /**
     * Resolves the {@code 0..3} horizontal strip row in {@link #RIBBON_VARIANTS_TEXTURE} ({@code 64x128})
     * for flying projectile trails ({@code 0} Arcane/Cosmic/Solar, {@code 1} Ember/Cinder,
     * {@code 2} Hydro/Frost/Sanguine, {@code 3} Sand/Spore/Leaf/Stone).
     */
    public static int resolveRibbonVariantRow(@Nullable EssenceType essence) {
        if (essence == null) {
            return 0;
        }
        return switch (essence) {
            case NETHER, MAGMA, SOULFIRE, PYRE, OBLIVION, CATACLYSM, IGNIS, FERVOR, HEAT, RADIANT_FIRE -> 1;
            case WATER, FROZEN, GLACIAL, RIME, TERMINUS, BLOOD, MIASMA, VAPOR, ABYSS, SPRING, GENESIS,
                 FLOW, FROST, STASIS, UMBRAL_WATER -> 2;
            case ARID, DUST, NATURE, OVERGROWTH, SPORE, EARTH, TAIGA, OASIS, AMBER, AEGIS, BARROW, SYLVAN,
                 GROWTH, PRIMAL, DESOLATION -> 3;
            default -> 0;
        };
    }

    /**
     * Resolves the {@code 0..3} quadrant ({@code qx = q & 1, qy = (q >>> 1) & 1}) in
     * {@link #BLINK_CLOUD_PUFF_TEXTURE} ({@code 256x256} {@code 2x2} volumetric puff atlas).
     */
    public static int resolveBlinkPuffQuadrant(@Nullable EssenceType essence) {
        if (essence == null) {
            return 0;
        }
        return switch (essence) {
            case VAPOR, WATER, OASIS, DAWN, AETHER, AIR, STORM, SPRING, GENESIS, FLOW -> 0;
            case ARID, DUST, FROZEN, GLACIAL, TAIGA, RIME, TERMINUS, MIRAGE, AURORA, EARTH,
                 AMBER, AEGIS, BARROW, FROST, STASIS, DESOLATION -> 1;
            case MIASMA, SPORE, WRAITH, UNDEAD, BLIGHT, NATURE, OVERGROWTH, VITAE, BLOOD,
                 SYLVAN, ECTO -> 2;
            case OBLIVION, NETHER, MAGMA, PYRE, CATACLYSM, SOULFIRE, IGNIS, FERVOR, HEAT, RADIANT_FIRE -> 3;
            default -> 0;
        };
    }
}
