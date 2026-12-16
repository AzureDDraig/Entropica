package ddraig.net.entropica.registry;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.entity.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.architectury.registry.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Entropica.MODID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<MateriaFurnaceBlockEntity>> MATERIA_FURNACE_BE =
            BLOCK_ENTITIES.register("materia_furnace", () ->
                    BlockEntityHelper.create(MateriaFurnaceBlockEntity::new, ModBlocks.MATERIA_FURNACE.get()));

    public static final RegistrySupplier<BlockEntityType<EntropicCoreBlockEntity>> ENTROPIC_CORE_BE =
            BLOCK_ENTITIES.register("entropic_core", () ->
                    BlockEntityHelper.create(EntropicCoreBlockEntity::new, ModBlocks.ENTROPIC_CORE.get()));

    public static final RegistrySupplier<BlockEntityType<EssenceReceptacleBlockEntity>> ESSENCE_RECEPTACLE_BE =
            BLOCK_ENTITIES.register("essence_receptacle", () ->
                    BlockEntityHelper.create(EssenceReceptacleBlockEntity::new, ModBlocks.ESSENCE_RECEPTACLE.get()));

    public static final RegistrySupplier<BlockEntityType<OrbisCellBlockEntity>> ORBIS_CELL_BE =
            BLOCK_ENTITIES.register("orbis_cell", () ->
                    BlockEntityHelper.create(OrbisCellBlockEntity::new, ModBlocks.ORBIS_CELL.get()));

    public static final RegistrySupplier<BlockEntityType<CatalystReceptacleBlockEntity>> CATALYST_RECEPTACLE_BE =
            BLOCK_ENTITIES.register("catalyst_receptacle", () ->
                    BlockEntityHelper.create(CatalystReceptacleBlockEntity::new, ModBlocks.CATALYST_RECEPTACLE.get()));

    public static final RegistrySupplier<BlockEntityType<MateriaReadoutBlockEntity>> MANA_READOUT_BE =
            BLOCK_ENTITIES.register("materia_readout", () ->
                    BlockEntityHelper.create(MateriaReadoutBlockEntity::new, ModBlocks.VIS_READOUT.get()));

    public static final RegistrySupplier<BlockEntityType<EssenceReadoutBlockEntity>> ESSENCE_READOUT_BE =
            BLOCK_ENTITIES.register("raw_materia_readout", () ->
                    BlockEntityHelper.create(EssenceReadoutBlockEntity::new, ModBlocks.ESSENCE_READOUT.get()));

    public static final RegistrySupplier<BlockEntityType<MateriaPlumeBlockEntity>> MATERIA_PLUME_BE =
            BLOCK_ENTITIES.register("materia_plume", () ->
                    BlockEntityHelper.create(MateriaPlumeBlockEntity::new, ModBlocks.MATERIA_PLUME.get()));

    public static final RegistrySupplier<BlockEntityType<MateriaFilterBlockEntity>> MATERIA_FILTER_BE =
            BLOCK_ENTITIES.register("materia_filter", () ->
                    BlockEntityHelper.create(MateriaFilterBlockEntity::new, ModBlocks.MATERIA_FILTER.get()));

    public static final RegistrySupplier<BlockEntityType<DecompressionCouplerBlockEntity>> DECOMPRESSION_COUPLER_BE =
            BLOCK_ENTITIES.register("decompression_coupler", () ->
                    BlockEntityHelper.create(DecompressionCouplerBlockEntity::new, ModBlocks.DECOMPRESSION_COUPLING.get()));

    // --- Gravity Manipulation Block Entities ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.GravitationalAnchorBlockEntity>> GRAVITATIONAL_ANCHOR_BE =
            BLOCK_ENTITIES.register("gravitational_anchor", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.GravitationalAnchorBlockEntity::new, ModBlocks.GRAVITATIONAL_ANCHOR.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.GravLiftProjectorBlockEntity>> GRAV_LIFT_PROJECTOR_BE =
            BLOCK_ENTITIES.register("grav_lift_projector", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.GravLiftProjectorBlockEntity::new, ModBlocks.GRAV_LIFT_PROJECTOR.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.TidalPulseResonatorBlockEntity>> TIDAL_PULSE_RESONATOR_BE =
            BLOCK_ENTITIES.register("tidal_pulse_resonator", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.TidalPulseResonatorBlockEntity::new, ModBlocks.TIDAL_PULSE_RESONATOR.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.GravityCenterBlockEntity>> GRAVITY_CENTER_BE =
            BLOCK_ENTITIES.register("gravity_center", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.GravityCenterBlockEntity::new, ModBlocks.GRAVITY_CENTER.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.CreativeGravityCenterBlockEntity>> CREATIVE_GRAVITY_CENTER_BE =
            BLOCK_ENTITIES.register("creative_gravity_center", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.CreativeGravityCenterBlockEntity::new, ModBlocks.CREATIVE_GRAVITY_CENTER.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.GravitonBouncepadBlockEntity>> GRAVITON_BOUNCEPAD_BE =
            BLOCK_ENTITIES.register("graviton_bouncepad", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.GravitonBouncepadBlockEntity::new, ModBlocks.GRAVITON_BOUNCEPAD.get()));

    // --- Vapor Pneumatic Network ---

    public static final RegistrySupplier<BlockEntityType<VaporPneumaticValveBlockEntity>> VAPOR_PNEUMATIC_VALVE_BE =
            BLOCK_ENTITIES.register("vapor_pneumatic_valve", () ->
                    BlockEntityHelper.create(VaporPneumaticValveBlockEntity::new, ModBlocks.VAPOR_PNEUMATIC_VALVE.get()));

    public static final RegistrySupplier<BlockEntityType<VaporPneumaticOneWayValveBlockEntity>> VAPOR_PNEUMATIC_ONE_WAY_VALVE_BE =
            BLOCK_ENTITIES.register("vapor_pneumatic_one_way_valve", () ->
                    BlockEntityHelper.create(VaporPneumaticOneWayValveBlockEntity::new, ModBlocks.VAPOR_PNEUMATIC_ONE_WAY_VALVE.get()));

    public static final RegistrySupplier<BlockEntityType<VaporPneumaticDiverterBlockEntity>> VAPOR_PNEUMATIC_DIVERTER_BE =
            BLOCK_ENTITIES.register("vapor_pneumatic_diverter", () ->
                    BlockEntityHelper.create(VaporPneumaticDiverterBlockEntity::new, ModBlocks.VAPOR_PNEUMATIC_DIVERTER.get()));

    public static final RegistrySupplier<BlockEntityType<CreativeMateriaGeneratorBlockEntity>> CREATIVE_MATERIA_GENERATOR_BE =
            BLOCK_ENTITIES.register("creative_materia_generator", () ->
                    BlockEntityHelper.create(CreativeMateriaGeneratorBlockEntity::new, ModBlocks.CREATIVE_MATERIA_GENERATOR.get()));

    public static final RegistrySupplier<BlockEntityType<MateriaPumpBlockEntity>> MATERIA_PUMP_BE =
            BLOCK_ENTITIES.register("materia_pump", () ->
                    BlockEntityHelper.create(MateriaPumpBlockEntity::new, ModBlocks.MATERIA_PUMP.get()));

    // --- VAPOR PNEUMATIC PIPES (T2/T3 — Mfum/Msub) ---
    // All 10 tiers share one BE class; instance type is resolved via registry path at runtime
    public static final RegistrySupplier<BlockEntityType<VaporPneumaticPipeBlockEntity>> VAPOR_PNEUMATIC_PIPE_BE =
            BLOCK_ENTITIES.register("vapor_pneumatic_pipe", () ->
                    BlockEntityHelper.create(VaporPneumaticPipeBlockEntity::new,
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_COPPER.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_IRON.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_GOLD.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_ARCANITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_DIAMOND.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_VISCANITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_RESONITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_ARCANITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_VISCANITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_RESONITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_CAPUTITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_CAPUTITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_SANGUINITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_SANGUINITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_MERCURITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_MERCURITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_EUCLIDITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_EUCLIDITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_ATHANORITE.get(),
                            ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_ATHANORITE.get()
                    ));

    // --- HYDRAULIC PIPELINE (T4 — Mliq) ---
    public static final RegistrySupplier<BlockEntityType<HydraulicPipelineBlockEntity>> HYDRAULIC_PIPELINE_BE =
            BLOCK_ENTITIES.register("hydraulic_pipeline", () ->
                    BlockEntityHelper.create(HydraulicPipelineBlockEntity::new,
                            ModBlocks.HYDRAULIC_PIPELINE_IRON.get(),
                            ModBlocks.HYDRAULIC_PIPELINE_ARCANITE.get(),
                            ModBlocks.HYDRAULIC_PIPELINE_VISCANITE.get(),
                            ModBlocks.HYDRAULIC_PIPELINE_RESONITE.get(),
                            ModBlocks.HYDRAULIC_PIPELINE_CHARGED_ARCANITE.get(),
                            ModBlocks.HYDRAULIC_PIPELINE_CHARGED_VISCANITE.get(),
                            ModBlocks.HYDRAULIC_PIPELINE_CHARGED_RESONITE.get()
                    ));

    // --- VOLTAIC CONDUIT (T5 — Mvol) ---
    public static final RegistrySupplier<BlockEntityType<VoltaicConduitBlockEntity>> VOLTAIC_CONDUIT_BE =
            BLOCK_ENTITIES.register("voltaic_conduit", () ->
                    BlockEntityHelper.create(VoltaicConduitBlockEntity::new,
                            ModBlocks.VOLTAIC_CONDUIT_ARCANITE.get(),
                            ModBlocks.VOLTAIC_CONDUIT_VISCANITE.get(),
                            ModBlocks.VOLTAIC_CONDUIT_RESONITE.get(),
                            ModBlocks.VOLTAIC_CONDUIT_CHARGED_ARCANITE.get(),
                            ModBlocks.VOLTAIC_CONDUIT_CHARGED_VISCANITE.get(),
                            ModBlocks.VOLTAIC_CONDUIT_CHARGED_RESONITE.get()
                    ));

    // --- T6: VISCOUS AGITATOR (Mcoa) ---
    public static final RegistrySupplier<BlockEntityType<ViscousAgitatorBlockEntity>> VISCOUS_AGITATOR_BE =
            BLOCK_ENTITIES.register("viscous_agitator", () ->
                    BlockEntityHelper.create(ViscousAgitatorBlockEntity::new,
                            ModBlocks.VISCOUS_AGITATOR_CAPUTITE.get(),
                            ModBlocks.VISCOUS_AGITATOR_CHARGED_CAPUTITE.get()
                    ));

    // --- T7: SANGUINE CONDUIT (Mich) ---
    public static final RegistrySupplier<BlockEntityType<SanguineConduitBlockEntity>> SANGUINE_CONDUIT_BE =
            BLOCK_ENTITIES.register("sanguine_conduit", () ->
                    BlockEntityHelper.create(SanguineConduitBlockEntity::new,
                            ModBlocks.SANGUINE_CONDUIT_SANGUINITE.get(),
                            ModBlocks.SANGUINE_CONDUIT_CHARGED_SANGUINITE.get()
                    ));

    // --- T8: EQUILIBRIUM CONDUIT (Mtra) ---
    public static final RegistrySupplier<BlockEntityType<EquilibriumConduitBlockEntity>> EQUILIBRIUM_CONDUIT_BE =
            BLOCK_ENTITIES.register("equilibrium_conduit", () ->
                    BlockEntityHelper.create(EquilibriumConduitBlockEntity::new,
                            ModBlocks.EQUILIBRIUM_CONDUIT_MERCURITE.get(),
                            ModBlocks.EQUILIBRIUM_CONDUIT_CHARGED_MERCURITE.get()
                    ));

    // --- T9: PRISTINE CONDUIT (Mper) ---
    public static final RegistrySupplier<BlockEntityType<PristineConduitBlockEntity>> PRISTINE_CONDUIT_BE =
            BLOCK_ENTITIES.register("pristine_conduit", () ->
                    BlockEntityHelper.create(PristineConduitBlockEntity::new,
                            ModBlocks.PRISTINE_CONDUIT_EUCLIDITE.get(),
                            ModBlocks.PRISTINE_CONDUIT_CHARGED_EUCLIDITE.get()
                    ));

    // --- T10: ATHANOR CONDUIT (Mlim) ---
    public static final RegistrySupplier<BlockEntityType<AthanorConduitBlockEntity>> ATHANOR_CONDUIT_BE =
            BLOCK_ENTITIES.register("athanor_conduit", () ->
                    BlockEntityHelper.create(AthanorConduitBlockEntity::new,
                            ModBlocks.ATHANOR_CONDUIT_ATHANORITE.get(),
                            ModBlocks.ATHANOR_CONDUIT_CHARGED_ATHANORITE.get()
                    ));

    // --- ADVANCED ORBIS CELLS ---
    public static final RegistrySupplier<BlockEntityType<SublimatedOrbisCellBlockEntity>> SUBLIMATED_ORBIS_CELL_BE =
            BLOCK_ENTITIES.register("sublimated_orbis_cell", () ->
                    BlockEntityHelper.create(SublimatedOrbisCellBlockEntity::new, ModBlocks.SUBLIMATED_ORBIS_CELL.get()));

    public static final RegistrySupplier<BlockEntityType<PneumaticCalixBlockEntity>> PNEUMATIC_CALIX_BE =
            BLOCK_ENTITIES.register("pneumatic_calix", () ->
                    BlockEntityHelper.create(PneumaticCalixBlockEntity::new, ModBlocks.PNEUMATIC_CALIX.get()));

    public static final RegistrySupplier<BlockEntityType<VoltaicCalixBlockEntity>> VOLTAIC_CALIX_BE =
            BLOCK_ENTITIES.register("voltaic_calix", () ->
                    BlockEntityHelper.create(VoltaicCalixBlockEntity::new, ModBlocks.VOLTAIC_CALIX.get()));

    public static final RegistrySupplier<BlockEntityType<MatrixCalixBlockEntity>> MATRIX_CALIX_BE =
            BLOCK_ENTITIES.register("matrix_calix", () ->
                    BlockEntityHelper.create(MatrixCalixBlockEntity::new, ModBlocks.MATRIX_CALIX.get()));

    public static final RegistrySupplier<BlockEntityType<ThecaCellBlockEntity>> THECA_CELL_BE =
            BLOCK_ENTITIES.register("theca_cell", () ->
                    BlockEntityHelper.create(ThecaCellBlockEntity::new, ModBlocks.THECA_CELL.get()));

    public static final RegistrySupplier<BlockEntityType<VasCellBlockEntity>> VAS_CELL_BE =
            BLOCK_ENTITIES.register("vas_cell", () ->
                    BlockEntityHelper.create(VasCellBlockEntity::new, ModBlocks.VAS_CELL.get()));

    public static final RegistrySupplier<BlockEntityType<MonadCoreBlockEntity>> MONAD_CORE_BE =
            BLOCK_ENTITIES.register("monad_core", () ->
                    BlockEntityHelper.create(MonadCoreBlockEntity::new, ModBlocks.MONAD_CORE.get()));

    public static final RegistrySupplier<BlockEntityType<AthanorCoreBlockEntity>> ATHANOR_CORE_BE =
            BLOCK_ENTITIES.register("athanor_core", () ->
                    BlockEntityHelper.create(AthanorCoreBlockEntity::new, ModBlocks.ATHANOR_CORE.get()));

    public static final RegistrySupplier<BlockEntityType<CreativeParticleGeneratorBlockEntity>> CREATIVE_PARTICLE_GENERATOR_BE =
            BLOCK_ENTITIES.register("creative_particle_generator", () ->
                    BlockEntityHelper.create(CreativeParticleGeneratorBlockEntity::new, ModBlocks.CREATIVE_PARTICLE_GENERATOR.get()));

    public static final RegistrySupplier<BlockEntityType<VaporPneumaticInputPortBlockEntity>> VAPOR_PNEUMATIC_INPUT_PORT_BE =
            BLOCK_ENTITIES.register("vapor_pneumatic_input_port", () ->
                    BlockEntityHelper.create(VaporPneumaticInputPortBlockEntity::new, ModBlocks.VAPOR_PNEUMATIC_INPUT_PORT.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.RubberLogBlockEntity>> RUBBER_LOG_BE =
            BLOCK_ENTITIES.register("rubber_log", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.RubberLogBlockEntity::new, ModBlocks.RUBBER_LOG.get()));

    // --- MATERIA FUME PRESSURE VESSEL ---
    public static final RegistrySupplier<BlockEntityType<MateriaVesselControllerBlockEntity>> MATERIA_VESSEL_CONTROLLER_BE =
            BLOCK_ENTITIES.register("materia_vessel_controller", () ->
                    BlockEntityHelper.create(MateriaVesselControllerBlockEntity::new, ModBlocks.MATERIA_VESSEL_CONTROLLER.get()));

    public static final RegistrySupplier<BlockEntityType<MateriaVesselPortBlockEntity>> MATERIA_VESSEL_PORT_BE =
            BLOCK_ENTITIES.register("materia_vessel_port", () ->
                    BlockEntityHelper.create(MateriaVesselPortBlockEntity::new, ModBlocks.MATERIA_VESSEL_PORT.get()));

    // --- Runic Scribing & Research Block Entities ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.ScribedChalkBlockEntity>> SCRIBED_CHALK_BE =
            BLOCK_ENTITIES.register("scribed_chalk", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.ScribedChalkBlockEntity::new, ModBlocks.SCRIBED_CHALK.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.ScribingControllerBlockEntity>> SCRIBING_CONTROLLER_BE =
            BLOCK_ENTITIES.register("scribing_controller", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.ScribingControllerBlockEntity::new, ModBlocks.SCRIBING_CONTROLLER.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.ViscanitePistonPressBlockEntity>> VISCANITE_PISTON_PRESS_BE =
            BLOCK_ENTITIES.register("viscanite_piston_press", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.ViscanitePistonPressBlockEntity::new, ModBlocks.VISCANITE_PISTON_PRESS.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.DraftingTableBlockEntity>> DRAFTING_TABLE_BE =
            BLOCK_ENTITIES.register("drafting_table", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.DraftingTableBlockEntity::new, ModBlocks.DRAFTING_TABLE.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.ResearchBenchBlockEntity>> RESEARCH_BENCH_BE =
            BLOCK_ENTITIES.register("research_bench", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.ResearchBenchBlockEntity::new, ModBlocks.RESEARCH_BENCH.get()));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.EssenceRepulsionWardBlockEntity>> ESSENCE_REPULSION_WARD_BE =
            BLOCK_ENTITIES.register("essence_repulsion_ward", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.EssenceRepulsionWardBlockEntity::new, ModBlocks.ESSENCE_REPULSION_WARD.get()));

    // --- Glass tiers grouped into single Block Entity ---
    public static final RegistrySupplier<BlockEntityType<MateriaEnrichedGlassBlockEntity>> MATERIA_ENRICHED_GLASS_BE =
            BLOCK_ENTITIES.register("materia_enriched_glass", () ->
                    BlockEntityHelper.create(MateriaEnrichedGlassBlockEntity::new,
                            ModBlocks.ESSENCE_ENRICHED_GLASS.get(),
                            ModBlocks.MATERIA_FUMUS_STRENGTHENED_GLASS.get(),
                            ModBlocks.MATERIA_LIQUIDA_ENRICHED_GLASS.get(),
                            ModBlocks.FRAGMENT_LATTICE_GLASS.get()
                    ));

    // --- MATERIA FUME PRESSURE CHAMBER ---
    public static final RegistrySupplier<BlockEntityType<MateriaPressureChamberControllerBlockEntity>> MATERIA_PRESSURE_CHAMBER_CONTROLLER_BE =
            BLOCK_ENTITIES.register("materia_pressure_chamber_controller", () ->
                    BlockEntityHelper.create(MateriaPressureChamberControllerBlockEntity::new, ModBlocks.MATERIA_PRESSURE_CHAMBER_CONTROLLER.get()));

    public static final RegistrySupplier<BlockEntityType<EnrichmentTableBlockEntity>> ENRICHMENT_TABLE_BE =
            BLOCK_ENTITIES.register("enrichment_table", () ->
                    BlockEntityHelper.create(EnrichmentTableBlockEntity::new, ModBlocks.ENRICHMENT_TABLE.get()));

    // --- AETHERIC SYNTHESIZER & AUTOMATOR ---
    public static final RegistrySupplier<BlockEntityType<AethericSynthesizerBlockEntity>> AETHERIC_SYNTHESIZER_BE =
            BLOCK_ENTITIES.register("aetheric_synthesizer", () ->
                    BlockEntityHelper.create(AethericSynthesizerBlockEntity::new, ModBlocks.AETHERIC_SYNTHESIZER.get()));

    public static final RegistrySupplier<BlockEntityType<AethericAutomatorBlockEntity>> AETHERIC_AUTOMATOR_BE =
            BLOCK_ENTITIES.register("aetheric_automator", () ->
                    BlockEntityHelper.create(AethericAutomatorBlockEntity::new, ModBlocks.AETHERIC_AUTOMATOR.get()));

    // --- EIDOLIC LATHE MULTIBLOCK ---
    public static final RegistrySupplier<BlockEntityType<EidolicLatheBlockEntity>> EIDOLIC_FOCAL_PEDESTAL_BE =
            BLOCK_ENTITIES.register("eidolic_focal_pedestal", () ->
                    BlockEntityHelper.create(EidolicLatheBlockEntity::new, ModBlocks.EIDOLIC_FOCAL_PEDESTAL.get()));

    public static final RegistrySupplier<BlockEntityType<AttunementPedestalBlockEntity>> ATTUNEMENT_PEDESTAL_BE =
            BLOCK_ENTITIES.register("attunement_pedestal", () ->
                    BlockEntityHelper.create(AttunementPedestalBlockEntity::new, ModBlocks.ATTUNEMENT_PEDESTAL.get()));

    // --- DILUTED ESSENCE FLUID ---
    public static final RegistrySupplier<BlockEntityType<DilutedEssenceFluidBlockEntity>> DILUTED_ESSENCE_FLUID_BE =
            BLOCK_ENTITIES.register("diluted_essence_fluid", () ->
                    BlockEntityHelper.create(DilutedEssenceFluidBlockEntity::new, ModBlocks.DILUTED_ESSENCE_FLUID_BLOCK.get()));

    // --- VOID RIFTS ---
    public static final RegistrySupplier<BlockEntityType<VoidRiftBlockEntity>> VOID_RIFT_BE =
            BLOCK_ENTITIES.register("void_rift", () ->
                    BlockEntityHelper.create(VoidRiftBlockEntity::new, ModBlocks.VOID_RIFT.get()));

    // --- CRUCIBLE & RITUAL BOWLS ---
    public static final RegistrySupplier<BlockEntityType<CrucibleBlockEntity>> CRUCIBLE_BE =
            BLOCK_ENTITIES.register("crucible", () ->
                    BlockEntityHelper.create(CrucibleBlockEntity::new, ModBlocks.CRUCIBLE.get()));

    public static final RegistrySupplier<BlockEntityType<RitualBowlBlockEntity>> RITUAL_BOWL_BE =
            BLOCK_ENTITIES.register("ritual_bowl", () ->
                    BlockEntityHelper.create(RitualBowlBlockEntity::new,
                            ModBlocks.MARBLE_RITUAL_BOWL.get(),
                            ModBlocks.BASALT_RITUAL_BOWL.get(),
                            ModBlocks.GRANITE_RITUAL_BOWL.get()
                    ));

    // --- MATERIA BLESSING ---
    public static final RegistrySupplier<BlockEntityType<MateriaBlessingBlockEntity>> MATERIA_BLESSING_BE =
            BLOCK_ENTITIES.register("materia_blessing", () ->
                    BlockEntityHelper.create(MateriaBlessingBlockEntity::new,
                            ModBlocks.MATERIA_BLESSING.get(),
                            ModBlocks.GREATER_MATERIA_BLESSING.get()));

    // --- WOODEN CHESTS ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.ModChestBlockEntity>> MOD_CHEST =
            BLOCK_ENTITIES.register("mod_chest", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.ModChestBlockEntity::new,
                            ModBlocks.PYRE_ASH_CEDAR_CHEST.get(),
                            ModBlocks.ABYSSAL_SPORE_CYPRESS_CHEST.get(),
                            ModBlocks.STARLIGHT_AETHER_BIRCH_CHEST.get(),
                            ModBlocks.BLOOD_ROOT_IRON_OAK_CHEST.get(),
                            ModBlocks.ASTRAL_VEIL_WILLOW_CHEST.get(),
                            ModBlocks.VOID_BLIGHT_MANGROVE_CHEST.get(),
                            ModBlocks.AMBER_CHEST.get(),
                            ModBlocks.RUBBER_CHEST.get(),
                            ModBlocks.SILVER_PINE_CHEST.get(),
                            ModBlocks.MATERIA_ECHO_CHEST.get(),
                            ModBlocks.AMBER_PINE_CHEST.get(),
                            ModBlocks.BARROW_PINE_CHEST.get(),
                            ModBlocks.BRISTLECONE_PINE_CHEST.get(),
                            ModBlocks.ASTRAL_PINE_CHEST.get(),
                            ModBlocks.SANGUINE_PINE_CHEST.get(),
                            ModBlocks.AUREATE_PEAR_CHEST.get(),
                            ModBlocks.BLIGHT_THORN_CHEST.get(),
                            ModBlocks.SEPULCHER_YEW_CHEST.get(),
                            ModBlocks.AURORAL_MAPLE_CHEST.get(),
                            ModBlocks.ECLIPSE_EBONY_CHEST.get(),
                            ModBlocks.ZEPHYR_ASH_CHEST.get(),
                            ModBlocks.LAGOON_BANYAN_CHEST.get(),
                            ModBlocks.OASIS_PALM_CHEST.get(),
                            ModBlocks.CANYON_MESQUITE_CHEST.get(),
                            ModBlocks.SOULFIRE_ASH_CHEST.get(),
                            ModBlocks.ASTRAL_WOOD_CHEST.get(),
                            ModBlocks.CONSTELLATION_WOOD_CHEST.get()
                    ));

    // --- WOODEN BARRELS ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.ModBarrelBlockEntity>> MOD_BARREL =
            BLOCK_ENTITIES.register("mod_barrel", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.ModBarrelBlockEntity::new,
                            ModBlocks.VITAE_BARREL.get(),
                            ModBlocks.PYRE_ASH_CEDAR_BARREL.get(),
                            ModBlocks.ABYSSAL_SPORE_CYPRESS_BARREL.get(),
                            ModBlocks.STARLIGHT_AETHER_BIRCH_BARREL.get(),
                            ModBlocks.BLOOD_ROOT_IRON_OAK_BARREL.get(),
                            ModBlocks.ASTRAL_VEIL_WILLOW_BARREL.get(),
                            ModBlocks.VOID_BLIGHT_MANGROVE_BARREL.get(),
                            ModBlocks.AMBER_BARREL.get(),
                            ModBlocks.RUBBER_BARREL.get(),
                            ModBlocks.SILVER_PINE_BARREL.get(),
                            ModBlocks.MATERIA_ECHO_BARREL.get(),
                            ModBlocks.AMBER_PINE_BARREL.get(),
                            ModBlocks.BARROW_PINE_BARREL.get(),
                            ModBlocks.BRISTLECONE_PINE_BARREL.get(),
                            ModBlocks.ASTRAL_PINE_BARREL.get(),
                            ModBlocks.SANGUINE_PINE_BARREL.get(),
                            ModBlocks.AUREATE_PEAR_BARREL.get(),
                            ModBlocks.BLIGHT_THORN_BARREL.get(),
                            ModBlocks.SEPULCHER_YEW_BARREL.get(),
                            ModBlocks.AURORAL_MAPLE_BARREL.get(),
                            ModBlocks.ECLIPSE_EBONY_BARREL.get(),
                            ModBlocks.ZEPHYR_ASH_BARREL.get(),
                            ModBlocks.LAGOON_BANYAN_BARREL.get(),
                            ModBlocks.OASIS_PALM_BARREL.get(),
                            ModBlocks.CANYON_MESQUITE_BARREL.get(),
                            ModBlocks.SOULFIRE_ASH_BARREL.get(),
                            ModBlocks.ASTRAL_WOOD_BARREL.get(),
                            ModBlocks.CONSTELLATION_WOOD_BARREL.get()
                    ));

    // --- ASTRONOMY WORKSTATIONS ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.StationaryBrassTelescopeBlockEntity>> STATIONARY_BRASS_TELESCOPE_BE =
            BLOCK_ENTITIES.register("stationary_brass_telescope", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.StationaryBrassTelescopeBlockEntity::new,
                            ModBlocks.STATIONARY_BRASS_TELESCOPE.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.RefractiveAstralLensBlockEntity>> REFRACTIVE_ASTRAL_LENS_BE =
            BLOCK_ENTITIES.register("refractive_astral_lens", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.RefractiveAstralLensBlockEntity::new,
                            ModBlocks.REFRACTIVE_ASTRAL_LENS.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.SecondaryAstralLensBlockEntity>> SECONDARY_ASTRAL_LENS_BE =
            BLOCK_ENTITIES.register("secondary_astral_lens", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.SecondaryAstralLensBlockEntity::new,
                            ModBlocks.SECONDARY_ASTRAL_LENS.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.BeamSplitterPrismBlockEntity>> BEAM_SPLITTER_PRISM_BE =
            BLOCK_ENTITIES.register("beam_splitter_prism", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.BeamSplitterPrismBlockEntity::new,
                            ModBlocks.BEAM_SPLITTER_PRISM.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.AstralCollectorBlockEntity>> ASTRAL_COLLECTOR_BE =
            BLOCK_ENTITIES.register("astral_collector", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.AstralCollectorBlockEntity::new,
                            ModBlocks.ASTRAL_COLLECTOR.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.AstralInfusionPedestalBlockEntity>> ASTRAL_INFUSION_PEDESTAL_BE =
            BLOCK_ENTITIES.register("astral_infusion_pedestal", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.AstralInfusionPedestalBlockEntity::new,
                            ModBlocks.ASTRAL_INFUSION_PEDESTAL.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.OpticalTransmitterPortBlockEntity>> OPTICAL_TRANSMITTER_PORT_BE =
            BLOCK_ENTITIES.register("optical_transmitter_port", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.OpticalTransmitterPortBlockEntity::new,
                            ModBlocks.OPTICAL_TRANSMITTER_PORT.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.OpticalReceiverPortBlockEntity>> OPTICAL_RECEIVER_PORT_BE =
            BLOCK_ENTITIES.register("optical_receiver_port", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.OpticalReceiverPortBlockEntity::new,
                            ModBlocks.OPTICAL_RECEIVER_PORT.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.OpticalBoosterAmplifierBlockEntity>> OPTICAL_BOOSTER_AMPLIFIER_BE =
            BLOCK_ENTITIES.register("optical_booster_amplifier", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.OpticalBoosterAmplifierBlockEntity::new,
                            ModBlocks.OPTICAL_BOOSTER_AMPLIFIER.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.OpticReceiverBlockEntity>> OPTIC_RECEIVER_BE =
            BLOCK_ENTITIES.register("optic_receiver", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.OpticReceiverBlockEntity::new,
                            ModBlocks.OPTIC_RECEIVER.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.OpticTransmitterBlockEntity>> OPTIC_TRANSMITTER_BE =
            BLOCK_ENTITIES.register("optic_transmitter", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.OpticTransmitterBlockEntity::new,
                            ModBlocks.OPTIC_TRANSMITTER.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.CagedOpticBulbBlockEntity>> CAGED_OPTIC_BULB_BE =
            BLOCK_ENTITIES.register("caged_optic_bulb", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.CagedOpticBulbBlockEntity::new,
                            ModBlocks.CAGED_OPTIC_BULB.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.LampPostBlockEntity>> LAMP_POST_BE =
            BLOCK_ENTITIES.register("lamp_post", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.LampPostBlockEntity::new,
                            ModBlocks.IRON_LAMP_POST.get(),
                            ModBlocks.BRASS_LAMP_POST.get(),
                            ModBlocks.STEEL_LAMP_POST.get(),
                            ModBlocks.GLASS_LAMP_POST.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.AstralMirrorBlockEntity>> ASTRAL_MIRROR_BE =
            BLOCK_ENTITIES.register("astral_mirror_block", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.AstralMirrorBlockEntity::new,
                            ModBlocks.ASTRAL_MIRROR_BLOCK.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.MateriaFluxDistributorBlockEntity>> MATERIA_FLUX_DISTRIBUTOR_BE =
            BLOCK_ENTITIES.register("materia_flux_distributor", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.MateriaFluxDistributorBlockEntity::new,
                            ModBlocks.MATERIA_FLUX_DISTRIBUTOR.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.AstralAltarCoreBlockEntity>> ASTRAL_ALTAR_CORE_BE =
            BLOCK_ENTITIES.register("astral_altar_core", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.AstralAltarCoreBlockEntity::new,
                            ModBlocks.ASTRAL_ALTAR_CORE.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.CelestialArmillaryControllerBlockEntity>> CELESTIAL_ARMILLARY_CONTROLLER_BE =
            BLOCK_ENTITIES.register("celestial_armillary_controller", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.CelestialArmillaryControllerBlockEntity::new,
                            ModBlocks.CELESTIAL_ARMILLARY_CONTROLLER.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.CelestialBeaconControllerBlockEntity>> CELESTIAL_BEACON_CONTROLLER_BE =
            BLOCK_ENTITIES.register("celestial_beacon_controller", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.CelestialBeaconControllerBlockEntity::new,
                            ModBlocks.CELESTIAL_BEACON_CONTROLLER.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.PureOpticFiberBlockEntity>> PURE_OPTIC_FIBER_BE =
            BLOCK_ENTITIES.register("pure_optic_fiber", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.PureOpticFiberBlockEntity::new,
                            ModBlocks.PURE_OPTIC_FIBER.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.ResonanceStarlightFountainBlockEntity>> RESONANCE_STARLIGHT_FOUNTAIN_BE =
            BLOCK_ENTITIES.register("resonance_starlight_fountain", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.ResonanceStarlightFountainBlockEntity::new,
                            ModBlocks.RESONANCE_STARLIGHT_FOUNTAIN.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.LuminousTrellisArborBlockEntity>> LUMINOUS_TRELLIS_ARBOR_BE =
            BLOCK_ENTITIES.register("luminous_trellis_arbor", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.LuminousTrellisArborBlockEntity::new,
                            ModBlocks.LUMINOUS_TRELLIS_ARBOR.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.AttunedDisplayVitrineBlockEntity>> ATTUNED_DISPLAY_VITRINE_BE =
            BLOCK_ENTITIES.register("attuned_display_vitrine", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.AttunedDisplayVitrineBlockEntity::new,
                            ModBlocks.ATTUNED_DISPLAY_VITRINE.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.CelestialGrandfatherClockBlockEntity>> CELESTIAL_GRANDFATHER_CLOCK_BE =
            BLOCK_ENTITIES.register("celestial_grandfather_clock", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.CelestialGrandfatherClockBlockEntity::new,
                            ModBlocks.CELESTIAL_GRANDFATHER_CLOCK.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.IlluminatedBalustradeBlockEntity>> ILLUMINATED_BALUSTRADE_BE =
            BLOCK_ENTITIES.register("illuminated_balustrade", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.IlluminatedBalustradeBlockEntity::new,
                            ModBlocks.ILLUMINATED_BALUSTRADE.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.AstralCrystalBlockEntity>> ASTRAL_CRYSTAL_BE =
            BLOCK_ENTITIES.register("astral_crystal", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.AstralCrystalBlockEntity::new,
                            ModBlocks.SMALL_ASTRAL_CRYSTAL_BUD.get(),
                            ModBlocks.MEDIUM_ASTRAL_CRYSTAL_BUD.get(),
                            ModBlocks.LARGE_ASTRAL_CRYSTAL_BUD.get(),
                            ModBlocks.ASTRAL_CRYSTAL_CLUSTER.get()
                    ));

    // --- SPELLCRAFTING WORKSTATIONS & AUTOCAST PEDESTALS ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.ArcaneScribingTableBlockEntity>> ARCANE_SCRIBING_TABLE_BE =
            BLOCK_ENTITIES.register("arcane_scribing_table", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.ArcaneScribingTableBlockEntity::new,
                            ModBlocks.ARCANE_SCRIBING_TABLE.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.RunicAnvilBlockEntity>> RUNIC_ANVIL_BE =
            BLOCK_ENTITIES.register("runic_anvil", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.RunicAnvilBlockEntity::new,
                            ModBlocks.RUNIC_ANVIL.get()
                    ));

    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.AutocastPedestalBlockEntity>> AUTOCAST_PEDESTAL_BE =
            BLOCK_ENTITIES.register("autocast_pedestal", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.AutocastPedestalBlockEntity::new,
                            ModBlocks.AUTOCAST_PEDESTAL_STONE.get(),
                            ModBlocks.AUTOCAST_PEDESTAL_MARBLE.get(),
                            ModBlocks.AUTOCAST_PEDESTAL_QUARTZ.get(),
                            ModBlocks.AUTOCAST_PEDESTAL_ASTRAL_SLATE.get()
                    ));

    // --- BIOME 42: HORIZON PHASE-WAYSTONE (4-NODE LINKED SANCTUARY PEDESTAL) ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.HorizonPhaseWaystoneBlockEntity>> HORIZON_PHASE_WAYSTONE_BE =
            BLOCK_ENTITIES.register("horizon_phase_waystone", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.HorizonPhaseWaystoneBlockEntity::new,
                            ModBlocks.HORIZON_PHASE_WAYSTONE.get()
                    ));

    // --- BIOME 43: MATERIA-POWERED 3D VITAE CORE SANCTUARY ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.VitaeCoreBlockEntity>> VITAE_CORE_BE =
            BLOCK_ENTITIES.register("vitae_core", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.VitaeCoreBlockEntity::new,
                            ModBlocks.VITAE_CORE.get()
                    ));

    // --- BIOME 44: STORM CAPACITOR STORM-MATERIA ACCUMULATOR ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.StormCapacitorBlockEntity>> STORM_CAPACITOR_BE =
            BLOCK_ENTITIES.register("storm_capacitor", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.StormCapacitorBlockEntity::new,
                            ModBlocks.STORM_CAPACITOR.get()
                    ));

    // --- BIOME 46: MIRAGE SUN-CATCHER MIRAGE-MATERIA CONDENSER ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.MirageSunCatcherBlockEntity>> MIRAGE_SUN_CATCHER_BE =
            BLOCK_ENTITIES.register("mirage_sun_catcher", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.MirageSunCatcherBlockEntity::new,
                            ModBlocks.MIRAGE_SUN_CATCHER.get()
                    ));

    // --- BIOME 47: AMBER SAP-CONDENSER OVERGROWTH-LOCKED OASIS-MATERIA CONDENSER ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.AmberSapCondenserBlockEntity>> AMBER_SAP_CONDENSER_BE =
            BLOCK_ENTITIES.register("amber_sap_condenser", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.AmberSapCondenserBlockEntity::new,
                            ModBlocks.AMBER_SAP_CONDENSER.get()
                    ));

    // --- BIOME 49: SANGUINE SAP-PRESS BLOOD-LOCKED BLOOD-MATERIA PRESS ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.SanguineSapPressBlockEntity>> SANGUINE_SAP_PRESS_BE =
            BLOCK_ENTITIES.register("sanguine_sap_press", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.SanguineSapPressBlockEntity::new,
                            ModBlocks.SANGUINE_SAP_PRESS.get()
                    ));

    // --- BIOME 50: STAR-DEW CONDENSER ASTRAL-LOCKED ASTRAL-MATERIA CONDENSER ---
    public static final RegistrySupplier<BlockEntityType<ddraig.net.entropica.block.entity.StarDewCondenserBlockEntity>> STAR_DEW_CONDENSER_BE =
            BLOCK_ENTITIES.register("star_dew_condenser", () ->
                    BlockEntityHelper.create(ddraig.net.entropica.block.entity.StarDewCondenserBlockEntity::new,
                            ModBlocks.STAR_DEW_CONDENSER.get()
                    ));
}
