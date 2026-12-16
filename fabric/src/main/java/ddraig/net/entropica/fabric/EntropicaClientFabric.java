package ddraig.net.entropica.fabric;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.block.entity.CreativeMateriaGeneratorBlockEntity;
import ddraig.net.entropica.block.entity.DilutedEssenceFluidBlockEntity;
import ddraig.net.entropica.block.entity.MateriaEnrichedGlassBlockEntity;
import ddraig.net.entropica.client.ModItemTintSources;
import ddraig.net.entropica.client.gui.BarrierConfigScreen;
import ddraig.net.entropica.client.gui.SynthesizerUserInterfaceScreen;
import ddraig.net.entropica.client.model.AshenStalkerModel;
import ddraig.net.entropica.client.model.GrotModel;
import ddraig.net.entropica.client.model.ModModelLayers;
import ddraig.net.entropica.client.model.VeilFoxModel;
import ddraig.net.entropica.client.renderer.*;
import ddraig.net.entropica.client.renderer.item.DynamicWeaponRenderer;
import ddraig.net.entropica.registry.ModBlockEntities;
import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModEntityTypes;
import ddraig.net.entropica.registry.ModItems;
import ddraig.net.entropica.registry.ModMenuTypes;
import ddraig.net.entropica.registry.ModParticles;
import ddraig.net.entropica.registry.fabric.LiquidStarlightFluidFabric;
import ddraig.net.entropica.registry.fabric.ModFluidsFabric;

import ddraig.net.entropica.client.particle.TimedTintableParticle;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.RenderType;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

public class EntropicaClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ddraig.net.entropica.client.worldgen.BiomeRenderTypes.registerPipelines();
        ddraig.net.entropica.client.renderer.SpellVfxRenderTypes.registerPipelines();
        // --- 1. Block Entity Renderers ---
        BlockEntityRenderers.register(ModBlockEntities.MATERIA_FURNACE_BE.get(), MateriaFurnaceRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ENTROPIC_CORE_BE.get(), EntropicCoreRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ESSENCE_READOUT_BE.get(), EssenceReadoutRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.MANA_READOUT_BE.get(), MateriaReadoutRenderer::new);

        BlockEntityRenderers.register(ModBlockEntities.VAPOR_PNEUMATIC_PIPE_BE.get(), VaporPneumaticPipeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.VAPOR_PNEUMATIC_VALVE_BE.get(), VaporPneumaticPipeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.VAPOR_PNEUMATIC_ONE_WAY_VALVE_BE.get(), VaporPneumaticPipeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.VAPOR_PNEUMATIC_DIVERTER_BE.get(), VaporPneumaticPipeRenderer::new);

        BlockEntityRenderers.register(ModBlockEntities.HYDRAULIC_PIPELINE_BE.get(), VaporPneumaticPipeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.VOLTAIC_CONDUIT_BE.get(), VaporPneumaticPipeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.VISCOUS_AGITATOR_BE.get(), VaporPneumaticPipeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.SANGUINE_CONDUIT_BE.get(), VaporPneumaticPipeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.EQUILIBRIUM_CONDUIT_BE.get(), VaporPneumaticPipeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.PRISTINE_CONDUIT_BE.get(), VaporPneumaticPipeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ATHANOR_CONDUIT_BE.get(), VaporPneumaticPipeRenderer::new);

        BlockEntityRenderers.register(ModBlockEntities.MATERIA_VESSEL_CONTROLLER_BE.get(), MateriaVesselControllerRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.MATERIA_ENRICHED_GLASS_BE.get(), MateriaEnrichedGlassRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ENRICHMENT_TABLE_BE.get(), EnrichmentTableRenderer::new);

        BlockEntityRenderers.register(ModBlockEntities.AETHERIC_SYNTHESIZER_BE.get(), AethericSynthesizerRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.AETHERIC_AUTOMATOR_BE.get(), AethericAutomatorRenderer::new);

        BlockEntityRenderers.register(ModBlockEntities.EIDOLIC_FOCAL_PEDESTAL_BE.get(), EidolicFocalPedestalRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ATTUNEMENT_PEDESTAL_BE.get(), AttunementPedestalRenderer::new);

        BlockEntityRenderers.register(ModBlockEntities.CREATIVE_MATERIA_GENERATOR_BE.get(), CreativeMateriaGeneratorRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CREATIVE_PARTICLE_GENERATOR_BE.get(), CreativeParticleGeneratorRenderer::new);

        BlockEntityRenderers.register(ModBlockEntities.VOID_RIFT_BE.get(), VoidRiftRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CRUCIBLE_BE.get(), CrucibleRenderer::new);

        // --- NEW: Chalk & Scribing Engine ---
        BlockEntityRenderers.register(ModBlockEntities.SCRIBED_CHALK_BE.get(), ScribedChalkRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.SCRIBING_CONTROLLER_BE.get(), ScribingControllerRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.VISCANITE_PISTON_PRESS_BE.get(), ViscanitePistonPressRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.MATERIA_BLESSING_BE.get(), MateriaBlessingRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.RUBBER_LOG_BE.get(), ddraig.net.entropica.client.renderer.RubberLogBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.STATIONARY_BRASS_TELESCOPE_BE.get(), ddraig.net.entropica.client.renderer.StationaryBrassTelescopeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.REFRACTIVE_ASTRAL_LENS_BE.get(), ddraig.net.entropica.client.renderer.RefractiveAstralLensRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.SECONDARY_ASTRAL_LENS_BE.get(), ddraig.net.entropica.client.renderer.SecondaryAstralLensRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.BEAM_SPLITTER_PRISM_BE.get(), ddraig.net.entropica.client.renderer.BeamSplitterPrismRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ASTRAL_COLLECTOR_BE.get(), ddraig.net.entropica.client.renderer.AstralCollectorRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ASTRAL_INFUSION_PEDESTAL_BE.get(), ddraig.net.entropica.client.renderer.AstralInfusionPedestalRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.OPTICAL_RECEIVER_PORT_BE.get(), ddraig.net.entropica.client.renderer.OpticalReceiverPortRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ASTRAL_MIRROR_BE.get(), ddraig.net.entropica.client.renderer.AstralMirrorRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ASTRAL_ALTAR_CORE_BE.get(), ddraig.net.entropica.client.renderer.AstralAltarRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CELESTIAL_ARMILLARY_CONTROLLER_BE.get(), ddraig.net.entropica.client.renderer.CelestialArmillaryRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CELESTIAL_BEACON_CONTROLLER_BE.get(), ddraig.net.entropica.client.renderer.CelestialBeaconRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.OPTIC_TRANSMITTER_BE.get(), ddraig.net.entropica.client.renderer.OpticTransmitterRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CAGED_OPTIC_BULB_BE.get(), ddraig.net.entropica.client.renderer.CagedOpticBulbRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.LAMP_POST_BE.get(), ddraig.net.entropica.client.renderer.LampPostRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.PURE_OPTIC_FIBER_BE.get(), ddraig.net.entropica.client.renderer.PureOpticFiberRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.RESONANCE_STARLIGHT_FOUNTAIN_BE.get(), ddraig.net.entropica.client.renderer.ResonanceStarlightFountainRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ATTUNED_DISPLAY_VITRINE_BE.get(), ddraig.net.entropica.client.renderer.AttunedDisplayVitrineRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CELESTIAL_GRANDFATHER_CLOCK_BE.get(), ddraig.net.entropica.client.renderer.CelestialGrandfatherClockRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ILLUMINATED_BALUSTRADE_BE.get(), ddraig.net.entropica.client.renderer.IlluminatedBalustradeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ASTRAL_CRYSTAL_BE.get(), ddraig.net.entropica.client.renderer.AstralCrystalRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.GRAVITATIONAL_ANCHOR_BE.get(), ddraig.net.entropica.client.renderer.GravitationalAnchorRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.GRAV_LIFT_PROJECTOR_BE.get(), ddraig.net.entropica.client.renderer.GravLiftProjectorRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.TIDAL_PULSE_RESONATOR_BE.get(), ddraig.net.entropica.client.renderer.TidalPulseResonatorRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.GRAVITY_CENTER_BE.get(), ddraig.net.entropica.client.renderer.GravityCenterRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CREATIVE_GRAVITY_CENTER_BE.get(), ddraig.net.entropica.client.renderer.GravityCenterRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.GRAVITON_BOUNCEPAD_BE.get(), ddraig.net.entropica.client.renderer.GravitonBouncepadRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ARCANE_SCRIBING_TABLE_BE.get(), ddraig.net.entropica.client.renderer.SpellWorkstationBlockRenderer::createScribingTable);
        BlockEntityRenderers.register(ModBlockEntities.RUNIC_ANVIL_BE.get(), ddraig.net.entropica.client.renderer.SpellWorkstationBlockRenderer::createRunicAnvil);
        BlockEntityRenderers.register(ModBlockEntities.AUTOCAST_PEDESTAL_BE.get(), ddraig.net.entropica.client.renderer.SpellWorkstationBlockRenderer::createAutocastPedestal);
        BlockEntityRenderers.register(ModBlockEntities.HORIZON_PHASE_WAYSTONE_BE.get(), ddraig.net.entropica.client.renderer.HorizonPhaseWaystoneRenderer::new);

        // --- 2. Entity Renderers ---
        EntityRendererRegistry.register(ModEntityTypes.FORCEFIELD_BARRIER.get(), ddraig.net.entropica.client.renderer.forcefield.ForcefieldBarrierRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SINGULARITY_GRENADE.get(), ddraig.net.entropica.client.renderer.SingularityGrenadeRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ESSENCE_ORB.get(), EssenceOrbRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ESSENCE_NODE.get(), EssenceNodeRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.EIDOLIC_SHADOW.get(), EidolicShadowRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SPELL_EIDOLON.get(), SpellEidolonRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.GROT.get(), GrotRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.VEIL_FOX.get(), VeilFoxRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.VEIL_FOX_AFTERIMAGE.get(), VeilFoxAfterimageRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ASHEN_STALKER.get(), AshenStalkerRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SPORE_DRIFTER.get(), SporeDrifterRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SPORE_CLOUD.get(), SporeCloudRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.RIME_BACK_OVIS.get(), RimeBackOvisRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.OVERGROWTH_OVIS.get(), OvergrowthOvisRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ROTTING_OVIS.get(), ddraig.net.entropica.client.renderer.RottingOvisRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.BLIGHTED_GROUNDSKEEPER.get(), ddraig.net.entropica.client.renderer.blighted_groundskeeper.BlightedGroundskeeperRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.PATINA_OVIS.get(), PatinaOvisRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.RIME_SHEPHERD.get(), RimeShepherdRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.BLOOM_CRAWLER.get(), BloomCrawlerRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.AURORAFOWL.get(), AurorafowlRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.GEYSER_WIGGLE_WORM.get(), GeyserWiggleWormRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.CRYO_STALKER.get(), CryoStalkerRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.GEMINI_GOAT_MAGE.get(), ddraig.net.entropica.client.renderer.gemini_goat_mage.GeminiGoatMageRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.VOID_SEA_SERPENT.get(), ddraig.net.entropica.client.renderer.void_sea_serpent.VoidSeaSerpentRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.VOID_SEA_SERPENT_SEGMENT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.GLACIAL_HYDRA.get(), ddraig.net.entropica.client.renderer.glacial_hydra.GlacialHydraRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.LUMINOTH.get(), ddraig.net.entropica.client.renderer.luminoth.LuminothRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.AMBER_WEEPING_STAG.get(), ddraig.net.entropica.client.renderer.amber_weeping_stag.AmberWeepingStagRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.STORM_KITE.get(), ddraig.net.entropica.client.renderer.storm_kite.StormKiteRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.GLACIAL_FROST_CORE.get(), ddraig.net.entropica.client.renderer.frost_core.GlacialFrostCoreRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.FROST_TUSK_MAMMOT.get(), ddraig.net.entropica.client.renderer.mammot.FrostTuskMammotRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.AURORA_JELLY.get(), ddraig.net.entropica.client.renderer.aurora_jelly.AuroraJellyRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.VAPOR_BELLOWS_CRAB.get(), ddraig.net.entropica.client.renderer.vapor_bellows_crab.VaporBellowsCrabRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.CRYO_STATIC_HEDGEHOG.get(), ddraig.net.entropica.client.renderer.cryo_static_hedgehog.CryoStaticHedgehogRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.BARROW_HOUND.get(), ddraig.net.entropica.client.renderer.BarrowHoundRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.BARROW_CRYPT_GLOW_OWL.get(), ddraig.net.entropica.client.renderer.BarrowCryptGlowOwlRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.VOID_RIFT_SHADE.get(), ddraig.net.entropica.client.renderer.VoidRiftShadeRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.RED_VOID_SHADE.get(), ddraig.net.entropica.client.renderer.RedVoidShadeRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.CRYSTALLINE_QILIN.get(), ddraig.net.entropica.client.renderer.CrystallineQilinRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SANDSTONE_GOLEM.get(), ddraig.net.entropica.client.renderer.SandstoneGolemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.PEAT_MUD_KELPIE.get(), ddraig.net.entropica.client.renderer.PeatMudKelpieRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SILT_SPHINX.get(), ddraig.net.entropica.client.renderer.SiltSphinxRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ZEPHYR_SIMURGH.get(), ddraig.net.entropica.client.renderer.ZephyrSimurghRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.MIRAGE_FATA_SPRITE.get(), ddraig.net.entropica.client.renderer.MirageFataSpriteRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.MIRAGE_FATA_AFTERIMAGE.get(), ddraig.net.entropica.client.renderer.MirageFataSpriteRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.MAGMA_CHERUFE.get(), ddraig.net.entropica.client.renderer.MagmaCherufeRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SOULFIRE_PHENEX.get(), ddraig.net.entropica.client.renderer.SoulfirePhenexRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.VOID_ARACHNE.get(), ddraig.net.entropica.client.renderer.VoidArachneRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ASH_BARROW_GNOME.get(), ddraig.net.entropica.client.renderer.AshBarrowGnomeRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ORTHRUS_MAGMA_BEAST.get(), ddraig.net.entropica.client.renderer.OrthrusMagmaBeastRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ASH_CINDER_WISP.get(), ddraig.net.entropica.client.renderer.AshCinderWispRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SOUL_SAND_HYDRA.get(), ddraig.net.entropica.client.renderer.SoulSandHydraRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.VOID_SHADOW_GARGOYLE.get(), ddraig.net.entropica.client.renderer.VoidShadowGargoyleRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.BARROW_WIGHT_GOLEM.get(), ddraig.net.entropica.client.renderer.BarrowWightGolemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.HELIO_PRISM_SENTINEL.get(), ddraig.net.entropica.client.renderer.HelioPrismSentinelRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SUN_ROOT_WARDEN.get(), ddraig.net.entropica.client.renderer.SunRootWardenRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.OBSIDIAN_SCORPIOID.get(), ddraig.net.entropica.client.renderer.ObsidianScorpioidRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.BRIMSTONE_WYVERN.get(), ddraig.net.entropica.client.renderer.BrimstoneWyvernRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.OBSIDIAN_GOLEM.get(), ddraig.net.entropica.client.renderer.ObsidianGolemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SOULFIRE_DJINN.get(), ddraig.net.entropica.client.renderer.SoulfireDjinnRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.BRIMSTONE_CHIMERA.get(), ddraig.net.entropica.client.renderer.BrimstoneChimeraRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.OBSIDIAN_WENDIGO.get(), ddraig.net.entropica.client.renderer.ObsidianWendigoRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.RADIANT_FIRE_LANCE.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SPELL_PROJECTILE.get(), ddraig.net.entropica.client.renderer.SpellProjectileRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.UMBRAL_VORTEX.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SPORE_PROJECTILE.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.MAGMA_THORN.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.CRYO_GRENADE.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.RADIANT_SNOWBALL.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.MYCELIAL_SPORE_WEAVER.get(), ddraig.net.entropica.client.renderer.mycelial_spore_weaver.MycelialSporeWeaverRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.GLAZED_SPORE_BOMB.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SILICA_GLASS_SCARAB.get(), ddraig.net.entropica.client.renderer.silica_glass_scarab.SilicaGlassScarabRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.MIRAGE_DECOY_PRISM.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.REFRACTIVE_SUN_SPEAR.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.STICKY_PITCH_BOLA.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SCOURING_GRIT_POT.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.HEMATITE_RIDGE_SPIKE.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.STARDUST_FLARE_DART.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ZEPHYR_GALE_DISC.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.HADAL_DEPTH_CHARGE.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.POCKET_GLADE_POD.get(), ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.MUD_LURKER_SALAMANDER.get(), ddraig.net.entropica.client.renderer.mud_lurker_salamander.MudLurkerSalamanderRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.DUST_CORE_GOLEM.get(), ddraig.net.entropica.client.renderer.dust_core_golem.DustCoreGolemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SANGUINE_SEA_ANGEL.get(), ddraig.net.entropica.client.renderer.sanguine_sea_angel.SanguineSeaAngelRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.BLOOD_FROST_DART.get(), ddraig.net.entropica.client.renderer.projectile.BloodFrostDartRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.STARLIGHT_NAUTILUS.get(), ddraig.net.entropica.client.renderer.starlight_nautilus.StarlightNautilusRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.CLOUD_PLUME_JACKALOPE.get(), ddraig.net.entropica.client.renderer.cloud_plume_jackalope.CloudPlumeJackalopeRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ARCTIC_LYNX.get(), ddraig.net.entropica.client.renderer.arctic_lynx.ArcticLynxRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.AEGIS_TORTOISE.get(), ddraig.net.entropica.client.renderer.aegis_tortoise.AegisTortoiseRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ECLIPSE_IBEX.get(), ddraig.net.entropica.client.renderer.eclipse_ibex.EclipseIbexRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.VAPOR_MIST_WOLF.get(), ddraig.net.entropica.client.renderer.vapor_mist_wolf.VaporMistWolfRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.BOREAL_MIRE_BADGER.get(), ddraig.net.entropica.client.renderer.boreal_mire_badger.BorealMireBadgerRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.VOID_ROOT_MAW_LIZARD.get(), ddraig.net.entropica.client.renderer.void_root_maw_lizard.VoidRootMawLizardRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.STORM_CHARGED_DRAGONFLY.get(), ddraig.net.entropica.client.renderer.StormChargedDragonflyRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.AURORA_WINGED_ZEPHYR.get(), ddraig.net.entropica.client.renderer.AuroraWingedZephyrRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.FUNGAL_MUD_SOW.get(), ddraig.net.entropica.client.renderer.FungalMudSowRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.PEAT_COMPOST_BEAST.get(), ddraig.net.entropica.client.renderer.PeatCompostBeastRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.MOSSY_LOG_OWL.get(), ddraig.net.entropica.client.renderer.MossyLogOwlRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.MOSSY_BARK_CHAMELEON.get(), ddraig.net.entropica.client.renderer.MossyBarkChameleonRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SYLVAN_BARK_BOAR.get(), ddraig.net.entropica.client.renderer.SylvanBarkBoarRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SYLVAN_BRAMBLE_FOX.get(), ddraig.net.entropica.client.renderer.SylvanBrambleFoxRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.LICHEN_BACK_BADGER.get(), ddraig.net.entropica.client.renderer.LichenBackBadgerRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.SILICA_SCARAB.get(), ddraig.net.entropica.client.renderer.SilicaScarabRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.NIGHTHAUNT_FELINE.get(), ddraig.net.entropica.client.renderer.NighthauntFelineRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.MOSS_CORE_IRONROOT_GOLEM.get(), ddraig.net.entropica.client.renderer.MossCoreIronrootGolemRenderer::new);
        EntityRendererRegistry.register(ModEntityTypes.ASTRAL_MIRAGE_STALKER.get(), ddraig.net.entropica.client.renderer.AstralMirageStalkerRenderer::new);

        dev.architectury.registry.client.particle.ParticleProviderRegistry.register(
            ModParticles.SPECTRUM_SPARKLE.get(),
            ddraig.net.entropica.client.particle.SpectrumSparkleParticle.Provider::new
        );
        dev.architectury.registry.client.particle.ParticleProviderRegistry.register(
            ModParticles.GALE_SWIRL_PUFF.get(),
            ddraig.net.entropica.client.particle.GaleSwirlPuffParticle.Provider::new
        );
        dev.architectury.registry.client.particle.ParticleProviderRegistry.register(
            ModParticles.SHADOW_SLASH.get(),
            ddraig.net.entropica.client.particle.ShadowSlashParticle.Provider::new
        );



        dev.architectury.registry.client.particle.ParticleProviderRegistry.register(
            ModParticles.FUME_PARTICLE.get(),
            ddraig.net.entropica.client.particle.FumeParticle.Provider::new
        );
        for (var sup : ddraig.net.entropica.spell.vfx.SpellParticleHelper.getAllTintableParticles()) {
            dev.architectury.registry.client.particle.ParticleProviderRegistry.register(
                sup.get(),
                ddraig.net.entropica.client.particle.TimedTintableParticle.Provider::new
            );
        }
        for (var sup : ddraig.net.entropica.spell.vfx.SpellParticleHelper.getAllRuneParticles()) {
            dev.architectury.registry.client.particle.ParticleProviderRegistry.register(
                sup.get(),
                ddraig.net.entropica.client.particle.TimedTintableParticle.Provider::new
            );
        }

        // --- 3. Entity Layer Definitions ---
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(ModBlockEntities.MOD_CHEST.get(), ddraig.net.entropica.client.renderer.ModChestRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(EidolicShadowModel.LAYER_LOCATION, EidolicShadowModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ModModelLayers.GROT, GrotModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(VeilFoxModel.LAYER_LOCATION, VeilFoxModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AshenStalkerModel.LAYER_LOCATION, AshenStalkerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(RimeBackOvisModel.LAYER_LOCATION, RimeBackOvisModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(RimeShepherdModel.LAYER_LOCATION, RimeShepherdModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SporeDrifterModel.LAYER_LOCATION, SporeDrifterModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(BloomCrawlerModel.LAYER_LOCATION, BloomCrawlerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(AurorafowlModel.LAYER_LOCATION, AurorafowlModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(GeyserWiggleWormModel.LAYER_LOCATION, GeyserWiggleWormModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(CryoStalkerModel.LAYER_LOCATION, CryoStalkerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.gemini_goat_mage.GeminiGoatMageModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.gemini_goat_mage.GeminiGoatMageModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.void_sea_serpent.VoidSeaSerpentModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.void_sea_serpent.VoidSeaSerpentModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.glacial_hydra.GlacialHydraModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.glacial_hydra.GlacialHydraModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.luminoth.LuminothModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.luminoth.LuminothModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.amber_weeping_stag.AmberWeepingStagModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.amber_weeping_stag.AmberWeepingStagModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.storm_kite.StormKiteModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.storm_kite.StormKiteModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.frost_core.GlacialFrostCoreModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.frost_core.GlacialFrostCoreModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.mammot.FrostTuskMammotModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.mammot.FrostTuskMammotModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.aurora_jelly.AuroraJellyModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.aurora_jelly.AuroraJellyModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.vapor_bellows_crab.VaporBellowsCrabModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.vapor_bellows_crab.VaporBellowsCrabModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.cryo_static_hedgehog.CryoStaticHedgehogModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.cryo_static_hedgehog.CryoStaticHedgehogModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.BarrowHoundModel.MODEL_LOCATION, ddraig.net.entropica.client.model.BarrowHoundModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.BarrowCryptGlowOwlModel.MODEL_LOCATION, ddraig.net.entropica.client.model.BarrowCryptGlowOwlModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.VoidRiftShadeModel.MODEL_LOCATION, ddraig.net.entropica.client.model.VoidRiftShadeModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.CrystallineQilinModel.MODEL_LOCATION, ddraig.net.entropica.client.model.CrystallineQilinModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.SandstoneGolemModel.MODEL_LOCATION, ddraig.net.entropica.client.model.SandstoneGolemModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.PeatMudKelpieModel.MODEL_LOCATION, ddraig.net.entropica.client.model.PeatMudKelpieModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.SiltSphinxModel.MODEL_LOCATION, ddraig.net.entropica.client.model.SiltSphinxModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.ZephyrSimurghModel.MODEL_LOCATION, ddraig.net.entropica.client.model.ZephyrSimurghModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.MirageFataSpriteModel.MODEL_LOCATION, ddraig.net.entropica.client.model.MirageFataSpriteModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.MagmaCherufeModel.MODEL_LOCATION, ddraig.net.entropica.client.model.MagmaCherufeModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.SoulfirePhenexModel.MODEL_LOCATION, ddraig.net.entropica.client.model.SoulfirePhenexModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.VoidArachneModel.MODEL_LOCATION, ddraig.net.entropica.client.model.VoidArachneModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.AshBarrowGnomeModel.MODEL_LOCATION, ddraig.net.entropica.client.model.AshBarrowGnomeModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.OrthrusMagmaBeastModel.MODEL_LOCATION, ddraig.net.entropica.client.model.OrthrusMagmaBeastModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.AshCinderWispModel.MODEL_LOCATION, ddraig.net.entropica.client.model.AshCinderWispModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.SoulSandHydraModel.MODEL_LOCATION, ddraig.net.entropica.client.model.SoulSandHydraModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.VoidShadowGargoyleModel.MODEL_LOCATION, ddraig.net.entropica.client.model.VoidShadowGargoyleModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.BarrowWightGolemModel.MODEL_LOCATION, ddraig.net.entropica.client.model.BarrowWightGolemModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.ObsidianScorpioidModel.MODEL_LOCATION, ddraig.net.entropica.client.model.ObsidianScorpioidModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.BrimstoneWyvernModel.MODEL_LOCATION, ddraig.net.entropica.client.model.BrimstoneWyvernModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.ObsidianGolemModel.MODEL_LOCATION, ddraig.net.entropica.client.model.ObsidianGolemModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.SoulfireDjinnModel.MODEL_LOCATION, ddraig.net.entropica.client.model.SoulfireDjinnModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.BrimstoneChimeraModel.MODEL_LOCATION, ddraig.net.entropica.client.model.BrimstoneChimeraModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.ObsidianWendigoModel.MODEL_LOCATION, ddraig.net.entropica.client.model.ObsidianWendigoModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.mycelial_spore_weaver.MycelialSporeWeaverModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.mycelial_spore_weaver.MycelialSporeWeaverModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.silica_glass_scarab.SilicaGlassScarabModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.silica_glass_scarab.SilicaGlassScarabModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.mud_lurker_salamander.MudLurkerSalamanderModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.mud_lurker_salamander.MudLurkerSalamanderModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.dust_core_golem.DustCoreGolemModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.dust_core_golem.DustCoreGolemModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.sanguine_sea_angel.SanguineSeaAngelModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.sanguine_sea_angel.SanguineSeaAngelModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.starlight_nautilus.StarlightNautilusModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.starlight_nautilus.StarlightNautilusModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.starlight_nautilus.StarlightNautilusModel.BABY_LAYER_LOCATION, ddraig.net.entropica.client.renderer.starlight_nautilus.StarlightNautilusModel::createBabyBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.starlight_nautilus.StarlightNautilusModel.SADDLE_LAYER_LOCATION, ddraig.net.entropica.client.renderer.starlight_nautilus.StarlightNautilusModel::createSaddleLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.starlight_nautilus.StarlightNautilusModel.ARMOR_LAYER_LOCATION, ddraig.net.entropica.client.renderer.starlight_nautilus.StarlightNautilusModel::createArmorLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.cloud_plume_jackalope.CloudPlumeJackalopeModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.cloud_plume_jackalope.CloudPlumeJackalopeModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.arctic_lynx.ArcticLynxModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.arctic_lynx.ArcticLynxModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.aegis_tortoise.AegisTortoiseModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.aegis_tortoise.AegisTortoiseModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.eclipse_ibex.EclipseIbexModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.eclipse_ibex.EclipseIbexModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.vapor_mist_wolf.VaporMistWolfModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.vapor_mist_wolf.VaporMistWolfModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.boreal_mire_badger.BorealMireBadgerModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.boreal_mire_badger.BorealMireBadgerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.void_root_maw_lizard.VoidRootMawLizardModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.void_root_maw_lizard.VoidRootMawLizardModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.renderer.blighted_groundskeeper.BlightedGroundskeeperModel.LAYER_LOCATION, ddraig.net.entropica.client.renderer.blighted_groundskeeper.BlightedGroundskeeperModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.StormChargedDragonflyModel.LAYER_LOCATION, ddraig.net.entropica.client.model.StormChargedDragonflyModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.AuroraWingedZephyrModel.LAYER_LOCATION, ddraig.net.entropica.client.model.AuroraWingedZephyrModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.FungalMudSowModel.LAYER_LOCATION, ddraig.net.entropica.client.model.FungalMudSowModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.PeatCompostBeastModel.LAYER_LOCATION, ddraig.net.entropica.client.model.PeatCompostBeastModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.MossyLogOwlModel.LAYER_LOCATION, ddraig.net.entropica.client.model.MossyLogOwlModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.MossyBarkChameleonModel.LAYER_LOCATION, ddraig.net.entropica.client.model.MossyBarkChameleonModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.SylvanBarkBoarModel.LAYER_LOCATION, ddraig.net.entropica.client.model.SylvanBarkBoarModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.SylvanBrambleFoxModel.LAYER_LOCATION, ddraig.net.entropica.client.model.SylvanBrambleFoxModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.LichenBackBadgerModel.LAYER_LOCATION, ddraig.net.entropica.client.model.LichenBackBadgerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.SilicaScarabModel.LAYER_LOCATION, ddraig.net.entropica.client.model.SilicaScarabModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.NighthauntFelineModel.LAYER_LOCATION, ddraig.net.entropica.client.model.NighthauntFelineModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.MossCoreIronrootGolemModel.LAYER_LOCATION, ddraig.net.entropica.client.model.MossCoreIronrootGolemModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ddraig.net.entropica.client.model.AstralMirageStalkerModel.LAYER_LOCATION, ddraig.net.entropica.client.model.AstralMirageStalkerModel::createBodyLayer);
        ddraig.net.entropica.client.model.armor.EntropicaArmorModels.registerAll((loc, sup) -> EntityModelLayerRegistry.registerModelLayer(loc, sup::get));

        // --- 4. Menu Screens ---
        MenuScreens.register(ModMenuTypes.SYNTHESIZER_USER_INTERFACE_MENU.get(), SynthesizerUserInterfaceScreen::new);
        MenuScreens.register(ModMenuTypes.BARRIER_CONFIG_MENU.get(), BarrierConfigScreen::new);
        MenuScreens.register(ModMenuTypes.ARCANE_SCRIBING_TABLE_MENU.get(), ddraig.net.entropica.client.gui.ArcaneScribingTableScreen::new);
        MenuScreens.register(ModMenuTypes.AUTOCAST_PEDESTAL_MENU.get(), ddraig.net.entropica.client.gui.AutocastPedestalScreen::new);
        MenuScreens.register(ModMenuTypes.SPACE_RING_MENU.get(), ddraig.net.entropica.client.gui.SpaceRingScreen::new);

        // --- 5. Block Colors ---
        ColorProviderRegistry.BLOCK.register((state, level, pos, tintIndex) -> {
            if (tintIndex == 0 && pos != null) {
                net.minecraft.world.level.Level clientLevel = (level instanceof net.minecraft.world.level.Level world)
                        ? world
                        : net.minecraft.client.Minecraft.getInstance().level;
                if (clientLevel != null) {
                    return ddraig.net.entropica.block.MateriaEchoFruitBlock.getAspectForBiome(clientLevel, pos).getColorInt();
                }
            }
            return 0xFFFFFF;
        }, ModBlocks.MATERIA_ECHO_FRUIT.get());


        ColorProviderRegistry.BLOCK.register((state, level, pos, tintIndex) -> {
            if (tintIndex == 0) {
                return ddraig.net.entropica.client.AmbientEssenceTintRegistry.getAmbientEssenceColor(level, pos);
            }
            return 0xFFFFFF;
        }, ModBlocks.SHIMMERPETAL.get(), ModBlocks.POTTED_SHIMMERPETAL.get());

        ColorProviderRegistry.BLOCK.register((state, level, pos, tintIndex) -> {
            if (level != null && pos != null && tintIndex == 0) {
                if (level.getBlockEntity(pos) instanceof CreativeMateriaGeneratorBlockEntity generator) {
                    return generator.getCurrentType().getColorInt();
                }
            }
            return 0xFFFFFF;
        }, ModBlocks.CREATIVE_MATERIA_GENERATOR.get());

        ColorProviderRegistry.BLOCK.register((state, level, pos, tintIndex) -> {
            if (tintIndex == 0) {
                return ddraig.net.entropica.registry.AestheticGlassRegistry.getGlassColor(state.getBlock());
            }
            return 0xFFFFFF;
        }, ddraig.net.entropica.registry.AestheticGlassRegistry.ALL_GLASS_BLOCKS.stream().map(dev.architectury.registry.registries.RegistrySupplier::get).toArray(net.minecraft.world.level.block.Block[]::new));




        // --- 6. Custom Fluid Render Handler & Render Layer ---
        FluidRenderHandlerRegistry.INSTANCE.register(
            ModFluidsFabric.STILL,
            ModFluidsFabric.FLOWING,
            new FluidRenderHandler() {
                private final TextureAtlasSprite[] sprites = new TextureAtlasSprite[2];

                @Override
                public TextureAtlasSprite[] getFluidSprites(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos, FluidState state) {
                    if (sprites[0] == null) {
                        var atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(TextureAtlas.LOCATION_BLOCKS);
                        sprites[0] = atlas.getSprite(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "block/diluted_essence_still"));
                        sprites[1] = atlas.getSprite(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "block/diluted_essence_flow"));
                    }
                    return sprites;
                }

                @Override
                public int getFluidColor(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos, FluidState state) {
                    if (view != null && pos != null) {
                        if (view.getBlockEntity(pos) instanceof DilutedEssenceFluidBlockEntity be) {
                            return be.getTintColor();
                        }
                        for (int x = -1; x <= 1; x++) {
                            for (int y = 0; y <= 1; y++) {
                                for (int z = -1; z <= 1; z++) {
                                    if (view.getBlockEntity(pos.offset(x, y, z)) instanceof DilutedEssenceFluidBlockEntity be) {
                                        return be.getTintColor();
                                    }
                                }
                            }
                        }
                    }
                    return 0xFFB200FF;
                }
            }
        );

        BlockRenderLayerMap.INSTANCE.putFluids(
            net.minecraft.client.renderer.Sheets.translucentItemSheet(),
            ModFluidsFabric.STILL,
            ModFluidsFabric.FLOWING,
            LiquidStarlightFluidFabric.STILL,
            LiquidStarlightFluidFabric.FLOWING
        );

        FluidRenderHandlerRegistry.INSTANCE.register(
            LiquidStarlightFluidFabric.STILL,
            LiquidStarlightFluidFabric.FLOWING,
            new FluidRenderHandler() {
                private final TextureAtlasSprite[] sprites = new TextureAtlasSprite[2];

                @Override
                public TextureAtlasSprite[] getFluidSprites(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos, FluidState state) {
                    if (sprites[0] == null) {
                        var atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(TextureAtlas.LOCATION_BLOCKS);
                        sprites[0] = atlas.getSprite(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "block/liquid_starlight_still"));
                        sprites[1] = atlas.getSprite(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "block/liquid_starlight_flow"));
                    }
                    return sprites;
                }

                @Override
                public int getFluidColor(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos, FluidState state) {
                    return 0xFFFFFFFF;
                }
            }
        );

        BlockRenderLayerMap.INSTANCE.putBlocks(
            RenderType.translucentMovingBlock(),
            ModBlocks.GLASS_LAMP_POST.get(),
            ModBlocks.ATTUNED_DISPLAY_VITRINE.get(),
            ModBlocks.ILLUMINATED_BALUSTRADE.get(),
            ModBlocks.RUNIC_BLUE_ICE.get(),
            ModBlocks.GLACIAL_BARRICADE.get(),
            ModBlocks.GLIMMER_ICE.get(),
            ModBlocks.AURORAL_LENS_BLOCK.get(),
            ModBlocks.GLOW_GEL_PATHING.get(),
            ModBlocks.ROTTEN_ICE.get(),
            ModBlocks.NECROTIC_SLIME_BLOCK.get(),
            ModBlocks.STEAMING_ICE.get(),
            ModBlocks.FULGURITE_ICE.get(),
            ModBlocks.RADIANT_GLAZE_ICE.get(),
            ModBlocks.ZEPHYR_ICE.get(),
            ModBlocks.ASTRAL_WOOD_LOG.get(),
            ModBlocks.STRIPPED_ASTRAL_WOOD_LOG.get(),
            ModBlocks.ASTRAL_WOOD_WOOD.get(),
            ModBlocks.STRIPPED_ASTRAL_WOOD_WOOD.get(),
            ModBlocks.ASTRAL_WOOD_LEAVES.get(),
            ModBlocks.CONSTELLATION_WOOD_LOG.get(),
            ModBlocks.STRIPPED_CONSTELLATION_WOOD_LOG.get(),
            ModBlocks.CONSTELLATION_WOOD_WOOD.get(),
            ModBlocks.STRIPPED_CONSTELLATION_WOOD_WOOD.get(),
            ModBlocks.CONSTELLATION_WOOD_LEAVES.get()
        );

        BlockRenderLayerMap.INSTANCE.putBlocks(
            RenderType.translucentMovingBlock(),
            ddraig.net.entropica.registry.AestheticGlassRegistry.ALL_GLASS_BLOCKS.stream().map(dev.architectury.registry.registries.RegistrySupplier::get).toArray(net.minecraft.world.level.block.Block[]::new)
        );

        BlockRenderLayerMap.INSTANCE.putBlocks(
            RenderType.cutout(),
            ModBlocks.LUMINOUS_TRELLIS_ARBOR.get(),
            ModBlocks.PURE_OPTIC_FIBER.get(),
            ModBlocks.MATERIA_ECHO_LEAVES.get(),
            ModBlocks.MATERIA_ECHO_SAPLING.get(),
            ModBlocks.MATERIA_ECHO_FRUIT.get(),
            ModBlocks.PYRE_ASH_CEDAR_LEAVES.get(),
            ModBlocks.PYRE_ASH_CEDAR_SAPLING.get(),
            ModBlocks.ABYSSAL_SPORE_CYPRESS_LEAVES.get(),
            ModBlocks.ABYSSAL_SPORE_CYPRESS_SAPLING.get(),
            ModBlocks.STARLIGHT_AETHER_BIRCH_LEAVES.get(),
            ModBlocks.STARLIGHT_AETHER_BIRCH_SAPLING.get(),
            ModBlocks.BLOOD_ROOT_IRON_OAK_LEAVES.get(),
            ModBlocks.BLOOD_ROOT_IRON_OAK_SAPLING.get(),
            ModBlocks.AEGIS_ROSE.get(),
            ModBlocks.TALL_AEGIS_ROSE.get(),
            ModBlocks.NECROTIC_ROSE_OF_JERICHO.get(),
            ModBlocks.TALL_NECROTIC_ROSE_OF_JERICHO.get(),
            ModBlocks.SANGUINE_LILY.get(),
            ModBlocks.AURORAL_LILY_PAD.get(),
            ModBlocks.CINDER_GRIP_LICHEN.get(),
            ModBlocks.SPORE_CANNON_PUFFBALL.get(),
            ModBlocks.PYRE_THORN_LAUNCHER.get(),
            ModBlocks.SPORE_BEARING_PITCHER_PLUMP.get(),
            ModBlocks.BLOOD_TENDRIL_BRAMBLE.get(),
            ModBlocks.SOOT_VEIL_BLIGHT_CAP.get(),
            ModBlocks.MAGMA_GRIP_TENDRILS.get(),

            ModBlocks.SOOT_SHROUD_FUNGI.get(),
            ModBlocks.PYROCYST_ALGAE.get(),
            ModBlocks.BARROW_FUNGAL_SHELF_CAP.get(),
            ModBlocks.SPORE_FUNGAL_SHELF_CAP.get(),
            ModBlocks.BLIGHT_FUNGAL_SHELF_CAP.get(),
            ModBlocks.FROST_FUNGAL_SHELF_CAP.get(),
            ModBlocks.CINDER_FUNGAL_SHELF_CAP.get(),
            ModBlocks.ASTRAL_FUNGAL_SHELF_CAP.get(),
            ModBlocks.DAWN_FUNGAL_SHELF_CAP.get(),
            ModBlocks.SANGUINE_FUNGAL_SHELF_CAP.get(),
            ModBlocks.STATIC_FUNGAL_SHELF_CAP.get(),
            ModBlocks.AEGIS_SPIRE_ORCHID.get(),



            
            ModBlocks.SMALL_ASTRAL_CRYSTAL_BUD.get(),
            ModBlocks.MEDIUM_ASTRAL_CRYSTAL_BUD.get(),
            ModBlocks.LARGE_ASTRAL_CRYSTAL_BUD.get(),
            ModBlocks.ASTRAL_CRYSTAL_CLUSTER.get(),
            ModBlocks.REFRACTIVE_ASTRAL_LENS.get(),
            ModBlocks.ASTRAL_MIRROR_BLOCK.get(),
            ModBlocks.PURE_OPTIC_FIBER.get(),
            ModBlocks.ASTRAL_VEIL_WILLOW_LEAVES.get(),
            ModBlocks.ASTRAL_VEIL_WILLOW_SAPLING.get(),
            ModBlocks.ASTRAL_VEIL_WILLOW_VINES.get(),
            ModBlocks.VOID_BLIGHT_MANGROVE_LEAVES.get(),
            ModBlocks.VOID_BLIGHT_MANGROVE_SAPLING.get(),
            ModBlocks.VOID_BLIGHT_MANGROVE_ROOT.get(),
            ModBlocks.TALL_AEGIS_SPIRE_ORCHID.get(),

            ModBlocks.SOUL_FLAME_ORCHID.get(),
            ModBlocks.TALL_SOUL_FLAME_ORCHID.get(),
            ModBlocks.VITAE_ORCHID.get(),
            ModBlocks.TALL_VITAE_ORCHID.get(),
            ModBlocks.VOID_STALKER_ORCHID.get(),
            ModBlocks.TALL_VOID_STALKER_ORCHID.get(),
            ModBlocks.AURORAL_BUTTERCUP.get(),
            ModBlocks.STARDUST_BELL.get(),
            ModBlocks.FULGURITE_SWAMP_BLOOM.get(),
            ModBlocks.GALE_BLOOM_DANDELION.get(),
            ModBlocks.CRYO_STATIC_SHRUB.get(),
            ModBlocks.VITREOUS_CACTUS.get(),
            ModBlocks.BARROW_MOSS.get(),
            ModBlocks.BARROW_MOSS_CARPET.get(),
            ModBlocks.AMBER_NECTAR_BLOSSOM.get(),
            ModBlocks.RIMEBLOOM.get(),
            ModBlocks.SHIMMERPETAL.get(),
            ModBlocks.ABYSSAL_WEEPROOT.get(),
            ModBlocks.ABYSSAL_WEEPROOT_PLANT.get(),
            ModBlocks.BLOOD_ROOT_SUCCULENT.get(),
            ModBlocks.SPORE_BURST_PUFFBALL.get(),
            ModBlocks.FULGURITE_REED.get(),
            ModBlocks.GALE_THISTLE.get(),
            ModBlocks.MIST_VEIL_MARSHMALLOW.get(),
            ModBlocks.PYRE_SPROUT.get(),
            ModBlocks.AURA_DRIFT_SEDGE.get(),
            ModBlocks.STATIC_SPEAR_GRASS.get(),
            ModBlocks.POTTED_STATIC_SPEAR_GRASS.get(),
            ModBlocks.SPECTRAL_LANTERN_FLOWER.get(),
            ModBlocks.CINDER_SPORE_MUSHROOM.get(),
            ModBlocks.STARDUST_ALOE.get(),
            ModBlocks.AMBER_SAPLING.get(),
            ModBlocks.AMBER_LEAVES.get(),
            ModBlocks.RUBBER_SAPLING.get(),
            ModBlocks.RUBBER_LEAVES.get(),
            ModBlocks.SILVER_PINE_SAPLING.get(),
            ModBlocks.SILVER_PINE_LEAVES.get(),
            ModBlocks.SMALL_AETERIUM_BUD.get(),
            ModBlocks.MEDIUM_AETERIUM_BUD.get(),
            ModBlocks.LARGE_AETERIUM_BUD.get(),
            ModBlocks.AETERIUM_CLUSTER.get(),
            ModBlocks.SMALL_IGNISITE_BUD.get(),
            ModBlocks.MEDIUM_IGNISITE_BUD.get(),
            ModBlocks.LARGE_IGNISITE_BUD.get(),
            ModBlocks.IGNISITE_CLUSTER.get(),
            ModBlocks.SMALL_MORTISITE_BUD.get(),
            ModBlocks.MEDIUM_MORTISITE_BUD.get(),
            ModBlocks.LARGE_MORTISITE_BUD.get(),
            ModBlocks.MORTISITE_CLUSTER.get(),
            ModBlocks.TIDAL_PULSE_RESONATOR.get(),
            ModBlocks.AEGIS_CRYSTAL_BUD.get(),
            ModBlocks.AEGIS_CRYSTAL_CLUSTER.get(),
            ModBlocks.GLACIAL_HEART_ROOT.get(),
            ModBlocks.SHIELDING_BRAMBLE.get(),
            ModBlocks.THORNED_WIRE.get(),
            ModBlocks.AURORAL_FEATHER_MOSS.get(),
            ModBlocks.MIST_VEIL_FERN.get(),
            ModBlocks.POTTED_MIST_VEIL_FERN.get(),
            ModBlocks.AURORAL_LANTERN.get(),
            ModBlocks.AURORAL_MOTE_LIGHT.get(),
            ModBlocks.NECROTIC_SLIME_PATCH.get(),
            ModBlocks.FROZEN_SPRUCE_BRANCH.get(),
            ModBlocks.AEGIS_QUARTZ_CLUSTER.get(),
            ModBlocks.BISMUTH_KEY_PEDESTAL.get(),
            ModBlocks.BLUE_FROZEN_MOSS_CARPET.get(),
            ModBlocks.SHADOWED_ECLIPSE_MOSS.get(),
            ModBlocks.VAPOR_WEAVER_LICHEN.get(),
            ModBlocks.VAPOR_CONDENSER.get(),
            ModBlocks.VAPOR_LIFT_MAT.get(),
            ModBlocks.FULGURITE_PINE_LEAVES.get(),
            ModBlocks.STATIC_CONDUCTIVE_MAT.get(),
            ModBlocks.BIOMASS_CAPACITOR.get(),
            ModBlocks.GRAVE_MOSS.get(),
            ModBlocks.CRYPT_GRAVE_ROOT.get(),
            ModBlocks.RIME_CAP_MUSHROOM.get(),
            ModBlocks.POTTED_RIME_CAP_MUSHROOM.get(),
            ModBlocks.RUNED_BRAZIER.get(),
            ModBlocks.CRYPT_SIPHON_LANTERN.get(),
            ModBlocks.BARROW_SENTINEL_TOTEM.get(),
            ModBlocks.VOID_CRYSTAL_BUD.get(),
            ModBlocks.VOID_CRYSTAL_CLUSTER.get(),
            ModBlocks.NULL_FRINGE_TUSSOCK.get(),
            ModBlocks.POTTED_NULL_FRINGE_TUSSOCK.get(),
            ModBlocks.SPATIAL_PHASE_ANCHOR.get(),
            ModBlocks.GLAZED_AMBER_LEAVES.get(),
            ModBlocks.GOLDEN_LICHEN.get(),
            ModBlocks.QILIN_LIGHT_REFRACTOR.get(),
            ModBlocks.SUN_GLAZED_LANTERN.get(),
            ModBlocks.ZEPHYR_GLASS_GRASS.get(),
            ModBlocks.POTTED_ZEPHYR_GLASS_GRASS.get(),
            ModBlocks.ZEPHYR_UPDRAFT_GRATE.get(),
            ModBlocks.SIMURGH_WIND_TURBINE.get()
        );

        net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_glazed_ice"))
                .ifPresent(b -> BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucentMovingBlock(), b));
        for (String cutoutId : new String[]{
                "frozen_spore_leaves",
                "frozen_spore_moss_carpet",
                "spore_bellows",
                "cryo_spore_censer",
                "frozen_spore_sapling",
                "potted_frozen_spore_sapling"
        }) {
            net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, cutoutId))
                    .ifPresent(b -> BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), b));
        }

        // Biome 13 (2.13 Mirage Glacier) Translucent & Cutout Render Layers
        net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_ice"))
                .ifPresent(b -> BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucentMovingBlock(), b));
        for (String cutoutId : new String[]{
                "mirage_prism_lantern",
                "mirage_glass_grass",
                "potted_mirage_glass_grass",
                "solar_mirage_flora"
        }) {
            net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, cutoutId))
                    .ifPresent(b -> BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), b));
        }

        // Biome 14 (2.14 Oasis Floes) Translucent & Cutout Render Layers
        for (String translucentId : new String[]{
                "amber_resin_block",
                "oasis_dew_basin"
        }) {
            net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, translucentId))
                    .ifPresent(b -> BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucentMovingBlock(), b));
        }
        for (String cutoutId : new String[]{
                "frost_willow_leaves",
                "frost_willow_vines",
                "amber_torch",
                "wall_amber_torch"
        }) {
            net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, cutoutId))
                    .ifPresent(b -> BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), b));
        }

        // Biome 15 (2.15 Dust-Crusted Bergs) Cutout Render Layers
        for (String cutoutId : new String[]{
                "wind_blown_dust_scrub",
                "tough_fiber_rope",
                "wind_baffle_lantern"
        }) {
            net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, cutoutId))
                    .ifPresent(b -> BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), b));
        }

        // Biome 16 (2.16 Crimson Tide-Skerries) Translucent & Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.translucentMovingBlock(),
                ModBlocks.SANGUINE_ICE.get()
        );
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.RED_ALGAE.get(),
                ModBlocks.CRIMSON_TIDE_LANTERN.get()
        );

        // Biome 17 (2.17 Astral Skerries) Translucent & Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.translucentMovingBlock(),
                ModBlocks.STARLIGHT_ICE.get()
        );
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.STARDUST_CRYSTAL_CLUSTER.get(),
                ModBlocks.RIME_STAR_TUSSOCK.get(),
                ModBlocks.POTTED_RIME_STAR_TUSSOCK.get(),
                ModBlocks.CELESTIAL_ORRERY_LANTERN.get()
        );

        // Biome 18 (2.18 Aura-Glazed Peak) Translucent & Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.translucentMovingBlock(),
                ModBlocks.CLOUD_BANK_BLOCK.get()
        );
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.POTTED_AURA_DRIFT_SEDGE.get()
        );

        // Biome 19 (3.19 Silver-Pine Taiga) Cutout Render Layers (SILVER_PINE_LEAVES & SILVER_PINE_SAPLING registered above)
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.SILVER_NEEDLE_CARPET.get(),
                ModBlocks.POTTED_SILVER_PINE_SAPLING.get(),
                ModBlocks.SILVER_WINTERGREEN.get(),
                ModBlocks.POTTED_SILVER_WINTERGREEN.get(),
                ModBlocks.SILVER_PINE_LANTERN.get()
        );

        // Biome 20 (3.20 Cragged Scree) Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.QUARTZ_SAXIFRAGE.get(),
                ModBlocks.POTTED_QUARTZ_SAXIFRAGE.get(),
                ModBlocks.AEGIS_SCREE_LANTERN.get()
        );

        // Biome 21 (3.21 Shaded Ridge) Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.SMALL_VOID_QUARTZ_BUD.get(),
                ModBlocks.MEDIUM_VOID_QUARTZ_BUD.get(),
                ModBlocks.LARGE_VOID_QUARTZ_BUD.get(),
                ModBlocks.VOID_QUARTZ_CLUSTER.get(),
                ModBlocks.ECLIPSE_RIDGE_LANTERN.get(),
                ModBlocks.PENUMBRA_BELLWORT.get(),
                ModBlocks.POTTED_PENUMBRA_BELLWORT.get()
        );

        // Biome 22 (3.22 Vaporous Alpine) Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.ALPINE_VAPOR_LANTERN.get(),
                ModBlocks.ALPINE_MIST_BELL.get(),
                ModBlocks.POTTED_ALPINE_MIST_BELL.get()
        );

        // Biome 23 (3.23 Boreal Heath) Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.BOREAL_HEATHER.get(),
                ModBlocks.POTTED_BOREAL_HEATHER.get(),
                ModBlocks.PEAT_WARD_LANTERN.get()
        );

        // Biome 26 (3.26 Void-Cracked Alpine) Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.VOID_WEAVER_VINE.get(),
                ModBlocks.NULL_FIELD_BRAMBLE.get(),
                ModBlocks.POTTED_NULL_FIELD_BRAMBLE.get()
        );

        // Biome 27 (3.27 Luminous Crags) Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.GOLD_VEINED_AEGIS_CLUSTER.get(),
                ModBlocks.LUMINOUS_CRAG_LANTERN.get()
        );

        // Biome 28 (3.28 Storm-Swept Ridges) Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.STORM_RIDGE_LANTERN.get(),
                ModBlocks.FULGURITE_BRAMBLE.get(),
                ModBlocks.POTTED_FULGURITE_BRAMBLE.get()
        );

        // Biome 29 (3.29 Spore-Wood Alpine) Cutout Render Layers
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.SPORE_WARDEN_LANTERN.get(),
                ModBlocks.YELLOW_SPORE_POD.get(),
                ModBlocks.POTTED_YELLOW_SPORE_POD.get(),
                ModBlocks.GOLDEN_PINE_BEARD.get(),
                ModBlocks.SHIMMERING_MIRAGE_BLOSSOM.get(),
                ModBlocks.POTTED_SHIMMERING_MIRAGE_BLOSSOM.get(),
                ModBlocks.AMBER_SUNDEW.get(),
                ModBlocks.POTTED_AMBER_SUNDEW.get(),
                ModBlocks.TALL_SANGUINE_LILY.get(),
                ModBlocks.SANGUINE_CHALICE_BLOOM.get(),
                ModBlocks.POTTED_SANGUINE_CHALICE_BLOOM.get(),
                ModBlocks.CRIMSON_VEIN_FERN.get(),
                ModBlocks.POTTED_CRIMSON_VEIN_FERN.get(),
                ModBlocks.SANGUINE_CLIFF_TENDRIL.get(),
                ModBlocks.SANGUINE_CLIFF_TENDRIL_PLANT.get(),
                ModBlocks.HEMATITE_SPURGE.get(),
                ModBlocks.POTTED_HEMATITE_SPURGE.get(),
                ModBlocks.ASTRAL_LUPINE.get(),
                ModBlocks.POTTED_ASTRAL_LUPINE.get(),
                ModBlocks.SILVER_STAR_FERN.get(),
                ModBlocks.POTTED_SILVER_STAR_FERN.get(),
                ModBlocks.STAR_DEW_BEARD_MOSS.get(),
                ModBlocks.STAR_DEW_BEARD_MOSS_PLANT.get(),
                ModBlocks.ALPINE_EDELWEISS.get(),
                ModBlocks.POTTED_ALPINE_EDELWEISS.get(),
                ModBlocks.AURA_WIND_BELL.get(),
                ModBlocks.POTTED_AURA_WIND_BELL.get(),
                ModBlocks.ZEPHYR_RIBBON_VINE.get(),
                ModBlocks.ZEPHYR_RIBBON_VINE_PLANT.get(),
                ModBlocks.ABYSSAL_LICHEN.get(),
                ModBlocks.HADAL_BELL_ANEMONE.get(),
                ModBlocks.POTTED_HADAL_BELL_ANEMONE.get(),
                ModBlocks.ABYSS_RIME_TENDRIL.get(),
                ModBlocks.ABYSS_RIME_TENDRIL_PLANT.get(),
                ModBlocks.SUN_DEW_CLOVER.get(),
                ModBlocks.MEADOW_BUTTER_BELL.get(),
                ModBlocks.POTTED_MEADOW_BUTTER_BELL.get(),
                ModBlocks.MOSS_CURTAIN_VINE.get(),
                ModBlocks.MOSS_CURTAIN_VINE_PLANT.get(),
                ModBlocks.WHISPER_REED.get(),
                ModBlocks.HUSH_BELL_LILY.get(),
                ModBlocks.POTTED_HUSH_BELL_LILY.get(),
                ModBlocks.CANOPY_WHISPER_TENDRIL.get(),
                ModBlocks.CANOPY_WHISPER_TENDRIL_PLANT.get(),
                ModBlocks.ECHOING_HUSH_CHIME.get(),
                ModBlocks.GALVANIC_FEATHER_GRASS.get(),
                ModBlocks.SPARK_THISTLE.get(),
                ModBlocks.POTTED_SPARK_THISTLE.get(),
                ModBlocks.LODESTONE_LICHEN_MAT.get(),
                ModBlocks.BLIGHT_BLOSSOM_BELL.get(),
                ModBlocks.POTTED_BLIGHT_BLOSSOM_BELL.get(),
                ModBlocks.CAIRN_BELL_HEATHER.get(),
                ModBlocks.POTTED_CAIRN_BELL_HEATHER.get(),
                ModBlocks.SEPULCHER_LYCH_BELL.get(),
                ModBlocks.RIFT_PLUME_GRASS.get(),
                ModBlocks.PHASE_SNAP_BELLFLOWER.get(),
                ModBlocks.POTTED_PHASE_SNAP_BELLFLOWER.get(),
                ModBlocks.HORIZON_PHASE_WAYSTONE.get(),
                ModBlocks.GOLDEN_POLLEN_GRASS.get(),
                ModBlocks.SUN_CHALICE_LILY.get(),
                ModBlocks.POTTED_SUN_CHALICE_LILY.get(),
                ModBlocks.VITAE_CORE.get(),
                ModBlocks.SUN_DEW_PRISM_LILY.get(),
                ModBlocks.POTTED_SUN_DEW_PRISM_LILY.get(),
                ModBlocks.MIRAGE_SUN_CATCHER.get(),
                ModBlocks.AMBER_TEAR_ORCHID.get(),
                ModBlocks.POTTED_AMBER_TEAR_ORCHID.get(),
                ModBlocks.AMBER_SAP_CONDENSER.get(),
                ModBlocks.SANGUINE_SAP_PRESS.get(),
                ModBlocks.STAR_DEW_CONDENSER.get(),
                ModBlocks.ASTRAL_WOOD_SAPLING.get(),
                ModBlocks.POTTED_ASTRAL_WOOD_SAPLING.get(),
                ModBlocks.ASTRAL_WOOD_DOOR.get(),
                ModBlocks.ASTRAL_WOOD_TRAPDOOR.get(),
                ModBlocks.CONSTELLATION_WOOD_SAPLING.get(),
                ModBlocks.POTTED_CONSTELLATION_WOOD_SAPLING.get(),
                ModBlocks.CONSTELLATION_WOOD_DOOR.get(),
                ModBlocks.CONSTELLATION_WOOD_TRAPDOOR.get(),
                ModBlocks.POTTED_SHIMMERPETAL.get(),
                ModBlocks.POTTED_AEGIS_ROSE.get(),
                ModBlocks.POTTED_SOUL_FLAME_ORCHID.get(),
                ModBlocks.POTTED_AURORAL_BUTTERCUP.get(),
                ModBlocks.POTTED_GALE_BLOOM_DANDELION.get(),
                ModBlocks.POTTED_GALE_THISTLE.get(),
                ModBlocks.POTTED_MIST_VEIL_MARSHMALLOW.get(),
                ModBlocks.POTTED_PYRE_SPROUT.get(),
                ModBlocks.AMBER_PINE_LEAVES.get(),
                ModBlocks.AMBER_PINE_SAPLING.get(),
                ModBlocks.POTTED_AMBER_PINE_SAPLING.get(),
                ModBlocks.AMBER_PINE_DOOR.get(),
                ModBlocks.AMBER_PINE_TRAPDOOR.get(),
                ModBlocks.BARROW_PINE_LEAVES.get(),
                ModBlocks.BARROW_PINE_SAPLING.get(),
                ModBlocks.POTTED_BARROW_PINE_SAPLING.get(),
                ModBlocks.BARROW_PINE_DOOR.get(),
                ModBlocks.BARROW_PINE_TRAPDOOR.get(),
                ModBlocks.BRISTLECONE_PINE_LEAVES.get(),
                ModBlocks.BRISTLECONE_PINE_SAPLING.get(),
                ModBlocks.POTTED_BRISTLECONE_PINE_SAPLING.get(),
                ModBlocks.BRISTLECONE_PINE_DOOR.get(),
                ModBlocks.BRISTLECONE_PINE_TRAPDOOR.get(),
                ModBlocks.ASTRAL_PINE_LEAVES.get(),
                ModBlocks.ASTRAL_PINE_SAPLING.get(),
                ModBlocks.POTTED_ASTRAL_PINE_SAPLING.get(),
                ModBlocks.ASTRAL_PINE_DOOR.get(),
                ModBlocks.ASTRAL_PINE_TRAPDOOR.get(),
                ModBlocks.SANGUINE_PINE_LEAVES.get(),
                ModBlocks.SANGUINE_PINE_SAPLING.get(),
                ModBlocks.POTTED_SANGUINE_PINE_SAPLING.get(),
                ModBlocks.SANGUINE_PINE_DOOR.get(),
                ModBlocks.SANGUINE_PINE_TRAPDOOR.get(),
                ModBlocks.VERDANT_PARASOL_MUSHROOM.get(),
                ModBlocks.POTTED_VERDANT_PARASOL_MUSHROOM.get(),
                ModBlocks.ABYSSAL_LANTERN_CAP_MUSHROOM.get(),
                ModBlocks.POTTED_ABYSSAL_LANTERN_CAP_MUSHROOM.get(),
                ModBlocks.DEEP_MOSS_MUSHROOM.get(),
                ModBlocks.POTTED_DEEP_MOSS_MUSHROOM.get(),
                ModBlocks.OCHRE_BOLETE_MUSHROOM.get(),
                ModBlocks.POTTED_OCHRE_BOLETE_MUSHROOM.get(),
                ModBlocks.AUREATE_PEAR_LEAVES.get(),
                ModBlocks.AUREATE_PEAR_SAPLING.get(),
                ModBlocks.POTTED_AUREATE_PEAR_SAPLING.get(),
                ModBlocks.AUREATE_PEAR_DOOR.get(),
                ModBlocks.AUREATE_PEAR_TRAPDOOR.get(),
                ModBlocks.BLIGHT_THORN_LEAVES.get(),
                ModBlocks.BLIGHT_THORN_SAPLING.get(),
                ModBlocks.POTTED_BLIGHT_THORN_SAPLING.get(),
                ModBlocks.BLIGHT_THORN_DOOR.get(),
                ModBlocks.BLIGHT_THORN_TRAPDOOR.get(),
                ModBlocks.SEPULCHER_YEW_LEAVES.get(),
                ModBlocks.SEPULCHER_YEW_SAPLING.get(),
                ModBlocks.POTTED_SEPULCHER_YEW_SAPLING.get(),
                ModBlocks.SEPULCHER_YEW_DOOR.get(),
                ModBlocks.SEPULCHER_YEW_TRAPDOOR.get(),
                ModBlocks.AURORAL_MAPLE_LEAVES.get(),
                ModBlocks.AURORAL_MAPLE_SAPLING.get(),
                ModBlocks.POTTED_AURORAL_MAPLE_SAPLING.get(),
                ModBlocks.AURORAL_MAPLE_DOOR.get(),
                ModBlocks.AURORAL_MAPLE_TRAPDOOR.get(),
                ModBlocks.ECLIPSE_EBONY_LEAVES.get(),
                ModBlocks.ECLIPSE_EBONY_SAPLING.get(),
                ModBlocks.POTTED_ECLIPSE_EBONY_SAPLING.get(),
                ModBlocks.ECLIPSE_EBONY_DOOR.get(),
                ModBlocks.ECLIPSE_EBONY_TRAPDOOR.get(),
                ModBlocks.ZEPHYR_ASH_LEAVES.get(),
                ModBlocks.ZEPHYR_ASH_SAPLING.get(),
                ModBlocks.POTTED_ZEPHYR_ASH_SAPLING.get(),
                ModBlocks.ZEPHYR_ASH_DOOR.get(),
                ModBlocks.ZEPHYR_ASH_TRAPDOOR.get(),
                ModBlocks.LAGOON_BANYAN_LEAVES.get(),
                ModBlocks.LAGOON_BANYAN_SAPLING.get(),
                ModBlocks.POTTED_LAGOON_BANYAN_SAPLING.get(),
                ModBlocks.LAGOON_BANYAN_DOOR.get(),
                ModBlocks.LAGOON_BANYAN_TRAPDOOR.get(),
                ModBlocks.OASIS_PALM_LEAVES.get(),
                ModBlocks.OASIS_PALM_SAPLING.get(),
                ModBlocks.POTTED_OASIS_PALM_SAPLING.get(),
                ModBlocks.OASIS_PALM_DOOR.get(),
                ModBlocks.OASIS_PALM_TRAPDOOR.get(),
                ModBlocks.CANYON_MESQUITE_LEAVES.get(),
                ModBlocks.CANYON_MESQUITE_SAPLING.get(),
                ModBlocks.POTTED_CANYON_MESQUITE_SAPLING.get(),
                ModBlocks.CANYON_MESQUITE_DOOR.get(),
                ModBlocks.CANYON_MESQUITE_TRAPDOOR.get(),
                ModBlocks.SOULFIRE_ASH_LEAVES.get(),
                ModBlocks.SOULFIRE_ASH_SAPLING.get(),
                ModBlocks.POTTED_SOULFIRE_ASH_SAPLING.get(),
                ModBlocks.SOULFIRE_ASH_DOOR.get(),
                ModBlocks.SOULFIRE_ASH_TRAPDOOR.get(),
                ModBlocks.RUBBER_DOOR.get(),
                ModBlocks.RUBBER_TRAPDOOR.get(),
                ModBlocks.POTTED_RUBBER_SAPLING.get(),
                ModBlocks.ASTRAL_VEIL_WILLOW_DOOR.get(),
                ModBlocks.ASTRAL_VEIL_WILLOW_TRAPDOOR.get(),
                ModBlocks.POTTED_ASTRAL_VEIL_WILLOW_SAPLING.get(),
                ModBlocks.VOID_BLIGHT_MANGROVE_DOOR.get(),
                ModBlocks.VOID_BLIGHT_MANGROVE_TRAPDOOR.get(),
                ModBlocks.POTTED_VOID_BLIGHT_MANGROVE_SAPLING.get(),
                ModBlocks.SILVER_PINE_DOOR.get(),
                ModBlocks.SILVER_PINE_TRAPDOOR.get(),
                ModBlocks.AMBER_DOOR.get(),
                ModBlocks.AMBER_TRAPDOOR.get(),
                ModBlocks.POTTED_AMBER_SAPLING.get(),
                ModBlocks.PYRE_ASH_CEDAR_DOOR.get(),
                ModBlocks.PYRE_ASH_CEDAR_TRAPDOOR.get(),
                ModBlocks.POTTED_PYRE_ASH_CEDAR_SAPLING.get(),
                ModBlocks.ABYSSAL_SPORE_CYPRESS_DOOR.get(),
                ModBlocks.ABYSSAL_SPORE_CYPRESS_TRAPDOOR.get(),
                ModBlocks.POTTED_ABYSSAL_SPORE_CYPRESS_SAPLING.get(),
                ModBlocks.STARLIGHT_AETHER_BIRCH_DOOR.get(),
                ModBlocks.STARLIGHT_AETHER_BIRCH_TRAPDOOR.get(),
                ModBlocks.POTTED_STARLIGHT_AETHER_BIRCH_SAPLING.get(),
                ModBlocks.BLOOD_ROOT_IRON_OAK_DOOR.get(),
                ModBlocks.BLOOD_ROOT_IRON_OAK_TRAPDOOR.get(),
                ModBlocks.POTTED_BLOOD_ROOT_IRON_OAK_SAPLING.get(),
                ModBlocks.MATERIA_ECHO_DOOR.get(),
                ModBlocks.MATERIA_ECHO_TRAPDOOR.get(),
                ModBlocks.POTTED_MATERIA_ECHO_SAPLING.get()
        );


        BlockRenderLayerMap.INSTANCE.putBlocks(
            net.minecraft.client.renderer.Sheets.translucentItemSheet(),
            ModBlocks.CATALYST_RECEPTACLE.get(),
            ModBlocks.ESSENCE_RECEPTACLE.get(),
            ModBlocks.VAPOR_PNEUMATIC_PIPE_COPPER.get(),
            ModBlocks.VAPOR_PNEUMATIC_VALVE.get(),
            ModBlocks.VAPOR_PNEUMATIC_ONE_WAY_VALVE.get()
        );

        // --- 7. Item Tint Sources ---
        registerLoomTintSource(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "ampoule_tint"), ModItemTintSources.AmpouleTint.MAP_CODEC);
        registerLoomTintSource(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "generator_tint"), ModItemTintSources.GeneratorTint.MAP_CODEC);
        registerLoomTintSource(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fume_glass_tint"), ModItemTintSources.FumeGlassTint.MAP_CODEC);
        registerLoomTintSource(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "essence_tint"), ModItemTintSources.EssenceTint.MAP_CODEC);
        registerLoomTintSource(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shard_tint"), ModItemTintSources.ShardTint.MAP_CODEC);
        registerLoomTintSource(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aesthetic_glass_tint"), ModItemTintSources.AestheticGlassTint.MAP_CODEC);
        registerLoomTintSource(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spectral_dye_tint"), ModItemTintSources.SpectralDyeTint.MAP_CODEC);
        registerLoomTintSource(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "ambient_essence_tint"), ModItemTintSources.AmbientEssenceTint.MAP_CODEC);
        registerLoomTintSource(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "echo_fruit_tint"), ModItemTintSources.EchoFruitTint.MAP_CODEC);


        // --- 8. Special Model Renderer ---
        registerLoomSpecialModelRenderer(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "dynamic_weapon"), DynamicWeaponRenderer.Unbaked.MAP_CODEC);
        registerLoomSpecialModelRenderer(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_crystal"), ddraig.net.entropica.client.renderer.item.AstralCrystalSpecialRenderer.Unbaked.MAP_CODEC);
        registerLoomSpecialModelRenderer(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spell_custom_model"), ddraig.net.entropica.client.renderer.item.SpellCustomItemRenderer.Unbaked.MAP_CODEC);

        // --- 9. Custom Client Haze Shader Tick & Keybindings ---
        net.minecraft.client.KeyMapping openSpaceRingKey = net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
                new net.minecraft.client.KeyMapping(
                        "key.entropica.open_space_ring",
                        com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
                        org.lwjgl.glfw.GLFW.GLFW_KEY_R,
                        net.minecraft.client.KeyMapping.Category.MISC
                )
        );
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSpaceRingKey.consumeClick()) {
                if (client.player != null && client.screen == null) {
                    dev.architectury.networking.NetworkManager.sendToServer(
                            new ddraig.net.entropica.network.OpenSpaceRingPayload(java.util.Optional.empty()));
                }
            }
            ddraig.net.entropica.client.HazeShaderManager.clientTick(client);
            ddraig.net.entropica.client.ParalyzedParticleHandler.clientTick(client);
            ddraig.net.entropica.client.camera.GravityCameraHandler.clientTick(client);
            ddraig.net.entropica.client.gravity.GravitonSolesClientHandler.clientTick(client);
            ddraig.net.entropica.spell.vfx.SpellWorldVfxManager.tickClient(client.level != null);
            ddraig.net.entropica.spell.vfx.ArcaneWingsClientManager.tickClient(client.level != null);
            ddraig.net.entropica.client.worldgen.BiomeAtmosphereClientManager.tickClient(client);
        });

        // Register GUI Overlay HUD Renderer
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
            float partialTick = tickCounter.getGameTimeDeltaPartialTick(false);
            ddraig.net.entropica.client.HazeOverlayRenderer.render(guiGraphics, partialTick);
            ddraig.net.entropica.client.ParalyzedOverlayRenderer.render(guiGraphics, partialTick);
            ddraig.net.entropica.client.LensOverlayRenderer.render(guiGraphics, partialTick);
            ddraig.net.entropica.client.LookingGlassOverlayRenderer.render(guiGraphics, partialTick);
            ddraig.net.entropica.client.gui.OpticalInspectionHudOverlay.render(guiGraphics, partialTick);
            ddraig.net.entropica.client.gui.BarrierTelemetryHudOverlay.render(guiGraphics, partialTick);
            ddraig.net.entropica.client.renderer.GravityScreenShimmerRenderer.render(guiGraphics, partialTick);
            ddraig.net.entropica.client.renderer.GravitationalLensingScreenOverlay.render(guiGraphics, partialTick);
            ddraig.net.entropica.client.renderer.DoubleVisionClientRenderer.renderHudDoubleVision(guiGraphics, partialTick);
        });

        // Register Celestial Sky Renderer
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.END.register(context -> {
            ddraig.net.entropica.client.renderer.CelestialSkyRenderer.renderSky(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                context.tickCounter().getGameTimeDeltaPartialTick(false)
            );
        });

        // Register Astrolabe In-World Ghost Blueprint Renderer, Wand Guide Ray, and Firmament Hologram Preview
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(false);
            ddraig.net.entropica.client.renderer.AstrolabeGhostRenderer.renderGhost(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                partialTick
            );
            ddraig.net.entropica.client.renderer.AstralLinkingWandGuideRenderer.renderGuide(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                partialTick
            );
            ddraig.net.entropica.client.renderer.SpellWorldVfxRenderer.renderWorldVfx(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                partialTick
            );
            ddraig.net.entropica.client.worldgen.BiomeSkyPhenomenaRenderer.renderSkyPhenomena(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                partialTick
            );
            ddraig.net.entropica.client.worldgen.BiomeWaterSurfaceRenderer.renderWaterOptics(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                partialTick
            );
            ddraig.net.entropica.client.worldgen.BiomeVolumetricFogRenderer.renderVolumetricFog(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                partialTick
            );
            ddraig.net.entropica.client.worldgen.VoidFissureOutpourRenderer.renderFissureOutpour(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                partialTick
            );
            ddraig.net.entropica.client.worldgen.GeyserVolumetricPlumeRenderer.renderGeyserPlumes(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                partialTick
            );
            ddraig.net.entropica.client.worldgen.LightningPeakThundercloudRenderer.renderThunderclouds(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                partialTick
            );
            ddraig.net.entropica.client.renderer.forcefield.FirmamentHologramPreviewRenderer.renderPreview(
                context.matrixStack(),
                context.projectionMatrix(),
                context.camera(),
                partialTick
            );
            ddraig.net.entropica.client.renderer.DoubleVisionClientRenderer.renderWorldDoubleVision(
                context.matrixStack(),
                context.camera(),
                partialTick
            );
        });

        // Materia Yield Tooltip
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            ddraig.net.entropica.spell.SpellTooltipFormatter.appendEngravedEquipmentTooltip(stack, lines);
            if (!ddraig.net.entropica.client.LensOverlayRenderer.isMateriaVisionActive(mc.player)) return;
            if (stack.isEmpty()) return;

            java.util.List<ddraig.net.entropica.api.ItemEssenceMap.EssenceValue> values = ddraig.net.entropica.api.ItemEssenceMap.getEssenceFor(stack);
            if (values != null && !values.isEmpty()) {
                lines.add(net.minecraft.network.chat.Component.literal("§5Materia Yield:"));
                for (ddraig.net.entropica.api.ItemEssenceMap.EssenceValue val : values) {
                    String name = val.type().getColorCode() + val.type().getDisplayName();
                    lines.add(net.minecraft.network.chat.Component.literal(String.format("  §7- %.2f %s", val.amount(), name)));
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static void registerLoomTintSource(ResourceLocation id, MapCodec<? extends ItemTintSource> codec) {
        try {
            for (java.lang.reflect.Field field : net.minecraft.client.color.item.ItemTintSources.class.getDeclaredFields()) {
                if (field.getType().equals(net.minecraft.util.ExtraCodecs.LateBoundIdMapper.class)) {
                    field.setAccessible(true);
                    net.minecraft.util.ExtraCodecs.LateBoundIdMapper<ResourceLocation, MapCodec<? extends ItemTintSource>> mapper = 
                        (net.minecraft.util.ExtraCodecs.LateBoundIdMapper<ResourceLocation, MapCodec<? extends ItemTintSource>>) field.get(null);
                    mapper.put(id, codec);
                    return;
                }
            }
            Entropica.LOGGER.error("Failed to find ID_MAPPER field in ItemTintSources");
        } catch (Exception e) {
            Entropica.LOGGER.error("Failed to register item tint source via reflection", e);
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerLoomSpecialModelRenderer(ResourceLocation id, MapCodec<? extends net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked> codec) {
        try {
            for (java.lang.reflect.Field field : net.minecraft.client.renderer.special.SpecialModelRenderers.class.getDeclaredFields()) {
                if (field.getType().equals(net.minecraft.util.ExtraCodecs.LateBoundIdMapper.class)) {
                    field.setAccessible(true);
                    net.minecraft.util.ExtraCodecs.LateBoundIdMapper<ResourceLocation, MapCodec<? extends net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked>> mapper = 
                        (net.minecraft.util.ExtraCodecs.LateBoundIdMapper<ResourceLocation, MapCodec<? extends net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked>>) field.get(null);
                    mapper.put(id, codec);
                    return;
                }
            }
            Entropica.LOGGER.error("Failed to find ID_MAPPER field in SpecialModelRenderers");
        } catch (Exception e) {
            Entropica.LOGGER.error("Failed to register special model renderer via reflection", e);
        }
    }
}
