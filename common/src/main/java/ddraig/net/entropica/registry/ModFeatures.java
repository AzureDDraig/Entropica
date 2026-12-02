package ddraig.net.entropica.registry;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.feature.AegisCrystalFormationFeature;
import ddraig.net.entropica.worldgen.feature.AmberWeepingWillowFeature;
import ddraig.net.entropica.worldgen.feature.BarrowDeadSpruceFeature;
import ddraig.net.entropica.worldgen.feature.BlueGlacierIceShelfFeature;
import ddraig.net.entropica.worldgen.feature.DustTableIcebergFeature;
import ddraig.net.entropica.worldgen.feature.FjordBasaltColumnFeature;
import ddraig.net.entropica.worldgen.feature.FjordEclipseCairnFeature;
import ddraig.net.entropica.worldgen.feature.FloatingObsidianShardFeature;
import ddraig.net.entropica.worldgen.feature.FrozenDeadSpruceFeature;
import ddraig.net.entropica.worldgen.feature.FulguriteIceSheetFeature;
import ddraig.net.entropica.worldgen.feature.FulguritePineTreeFeature;
import ddraig.net.entropica.worldgen.feature.GiantGlazeCapMushroomFeature;
import ddraig.net.entropica.worldgen.feature.GlazedAmberOakFeature;
import ddraig.net.entropica.worldgen.feature.GlimmerIceShorelineFeature;
import ddraig.net.entropica.worldgen.feature.GlimmerIceSpireFeature;
import ddraig.net.entropica.worldgen.feature.MirageIceArchFeature;
import ddraig.net.entropica.worldgen.feature.NarrowStarlightIcePillarFeature;
import ddraig.net.entropica.worldgen.feature.OasisAmberSpringFeature;
import ddraig.net.entropica.worldgen.feature.RedAlgaeMarginFeature;
import ddraig.net.entropica.worldgen.feature.RottenIceFloeSheetFeature;
import ddraig.net.entropica.worldgen.feature.SanguineIceShelfFeature;
import ddraig.net.entropica.worldgen.feature.SkerriesSteamVentFeature;
import ddraig.net.entropica.worldgen.feature.SmallBarrowCairnFeature;
import ddraig.net.entropica.worldgen.feature.SporeGlazedFloeFeature;
import ddraig.net.entropica.worldgen.feature.SporeWoodTreeFeature;
import ddraig.net.entropica.worldgen.feature.StardustCrystalSpireFeature;
import ddraig.net.entropica.worldgen.feature.SteamingGeyserPoolFeature;
import ddraig.net.entropica.worldgen.feature.StormIcebergFeature;
import ddraig.net.entropica.worldgen.feature.VaporWeaverLichenPatchFeature;
import ddraig.net.entropica.worldgen.feature.VitaeSpringFeature;
import ddraig.net.entropica.worldgen.feature.VoidCrystalBeachPatchFeature;
import ddraig.net.entropica.worldgen.feature.WindBlownDustPatchFeature;
import ddraig.net.entropica.worldgen.feature.biome18.CantileveredIceProwFeature;
import ddraig.net.entropica.worldgen.feature.biome18.CloudBankCollarShelfFeature;
import ddraig.net.entropica.worldgen.feature.biome18.ConicalCliffSilverPineFeature;
import ddraig.net.entropica.worldgen.feature.biome18.FlutedBlueIceSeracCliffFeature;
import ddraig.net.entropica.worldgen.feature.biome18.GiantWindWaveCorniceFeature;
import ddraig.net.entropica.worldgen.feature.biome18.GrandGlacierBalconyFeature;
import ddraig.net.entropica.worldgen.feature.biome18.HangingGlacierIcefallFeature;
import ddraig.net.entropica.worldgen.feature.biome18.JaggedMatterhornSpireFeature;
import ddraig.net.entropica.worldgen.feature.biome18.MirageIceSkyArchFeature;
import ddraig.net.entropica.worldgen.feature.biome18.SummitWaymarkerCairnFeature;
import ddraig.net.entropica.worldgen.feature.biome18.UndercutIceBrowAlcoveFeature;
import ddraig.net.entropica.worldgen.feature.biome18.ZephyrThermalVentFeature;
import ddraig.net.entropica.worldgen.feature.biome19.BorealSpringRillFeature;
import ddraig.net.entropica.worldgen.feature.biome19.BorealWhalebackLedgeFeature;
import ddraig.net.entropica.worldgen.feature.biome19.CathedralSilverPineFeature;
import ddraig.net.entropica.worldgen.feature.biome19.FallenSilverPineNurseLogFeature;
import ddraig.net.entropica.worldgen.feature.biome19.SilverNeedleFloorPatchFeature;
import ddraig.net.entropica.worldgen.feature.biome19.SilverPineTaigaFloraPatchFeature;
import ddraig.net.entropica.worldgen.feature.biome19.SilverPineWaymarkerPostFeature;
import ddraig.net.entropica.worldgen.feature.biome19.SilverTaigaGlacialErraticFeature;
import ddraig.net.entropica.worldgen.feature.biome19.SilverTaigaPoolFeature;
import ddraig.net.entropica.worldgen.feature.biome19.TallBorealSilverPineFeature;
import ddraig.net.entropica.worldgen.feature.biome19.YoungSilverPineThicketFeature;
import ddraig.net.entropica.worldgen.feature.biome20.AngularTalusErraticFeature;
import ddraig.net.entropica.worldgen.feature.biome20.CraggedRockButtressFeature;
import ddraig.net.entropica.worldgen.feature.biome20.CraggedScreeFloraPatchFeature;
import ddraig.net.entropica.worldgen.feature.biome20.CraggedScreeSlideFeature;
import ddraig.net.entropica.worldgen.feature.biome20.DryTalusRunoffBasinFeature;
import ddraig.net.entropica.worldgen.feature.biome20.GeometricQuartzMonolithFeature;
import ddraig.net.entropica.worldgen.feature.biome20.KrummholzSilverPineSnagFeature;
import ddraig.net.entropica.worldgen.feature.biome20.QuartzRubbleTalusFanFeature;
import ddraig.net.entropica.worldgen.feature.biome20.ScreeWardenWaymarkerCairnFeature;
import ddraig.net.entropica.worldgen.feature.biome20.ShatteredScreeArchFeature;
import ddraig.net.entropica.worldgen.feature.biome20.ShieldingBrambleScreeWebFeature;
import ddraig.net.entropica.worldgen.feature.biome20.SteppedQuartzDikeLedgeFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeAlpineTarnBasinFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeBasaltCorniceOverhangFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeBasaltPrismErraticFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeBasaltQuartzSpireFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeDualQuartzMonolithFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeEclipseGrottoLedgeFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeFloraMosaicFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeNaturalArchFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeOrganPipePalisadeFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeQuartzVeinCouloirFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeWardenWaymarkerCairnFeature;
import ddraig.net.entropica.worldgen.feature.biome21.ShadedRidgeWindsweptSilverPineFeature;
import ddraig.net.entropica.worldgen.feature.biome22.AlpineVaporFloraMosaicFeature;
import ddraig.net.entropica.worldgen.feature.biome22.AlpineWeepingWillowGroveFeature;
import ddraig.net.entropica.worldgen.feature.biome22.CalciteTuffSinterErraticFeature;
import ddraig.net.entropica.worldgen.feature.biome22.CloudCollarMistShelfFeature;
import ddraig.net.entropica.worldgen.feature.biome22.EruptingGeyserMoundFeature;
import ddraig.net.entropica.worldgen.feature.biome22.GeothermalBasaltAlcoveFeature;
import ddraig.net.entropica.worldgen.feature.biome22.MistWreathedSilverPineCopseFeature;
import ddraig.net.entropica.worldgen.feature.biome22.SinterTravertineArchFeature;
import ddraig.net.entropica.worldgen.feature.biome22.SteamingFumaroleFissureFeature;
import ddraig.net.entropica.worldgen.feature.biome22.SteamingTarnBasinFeature;
import ddraig.net.entropica.worldgen.feature.biome22.TerracedHotSpringFeature;
import ddraig.net.entropica.worldgen.feature.biome22.VaporLanternTrailPostFeature;
import ddraig.net.entropica.worldgen.feature.biome23.BorealHeatherMossMosaicFeature;
import ddraig.net.entropica.worldgen.feature.biome23.FallenBlightShelfNurseLogFeature;
import ddraig.net.entropica.worldgen.feature.biome23.MireBadgerPeatBurrowFeature;
import ddraig.net.entropica.worldgen.feature.biome23.MossyTuffMoorCairnFeature;
import ddraig.net.entropica.worldgen.feature.biome23.MurkyBlightMudPoolFeature;
import ddraig.net.entropica.worldgen.feature.biome23.PeatWardLanternBogPostFeature;
import ddraig.net.entropica.worldgen.feature.biome23.StackedPeatDryingRicksFeature;
import ddraig.net.entropica.worldgen.feature.biome23.StuntedWindsweptSpruceSnagFeature;
import ddraig.net.entropica.worldgen.feature.biome23.SunkenPeatBogCuttingFeature;
import ddraig.net.entropica.worldgen.feature.biome23.TangledBogRootHollowFeature;
import ddraig.net.entropica.worldgen.feature.biome23.TwistedHollowSpruceStumpFeature;
import ddraig.net.entropica.worldgen.feature.biome23.WitheredHeathHummockFeature;
import ddraig.net.entropica.worldgen.feature.biome24.AegisPlatedMonolithFeature;
import ddraig.net.entropica.worldgen.feature.biome24.BranchedFulguriteTubeFeature;
import ddraig.net.entropica.worldgen.feature.biome24.ConductiveCragOverhangFeature;
import ddraig.net.entropica.worldgen.feature.biome24.ConductivePeakFloraMosaicFeature;
import ddraig.net.entropica.worldgen.feature.biome24.DryScreeQuartzTalusFeature;
import ddraig.net.entropica.worldgen.feature.biome24.FaradayWaymarkerCairnFeature;
import ddraig.net.entropica.worldgen.feature.biome24.JaggedCopperVeinSpireFeature;
import ddraig.net.entropica.worldgen.feature.biome24.OxidizedCopperDykeFeature;
import ddraig.net.entropica.worldgen.feature.biome24.SidewaysFallenFulguritePineFeature;
import ddraig.net.entropica.worldgen.feature.biome24.StuntedFulguritePineSnagFeature;
import ddraig.net.entropica.worldgen.feature.biome24.TwinStaticArcNeedlesFeature;
import ddraig.net.entropica.worldgen.feature.biome24.VitrifiedFulguriteCraterFeature;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Entropica.MODID, Registries.FEATURE);

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLUE_GLACIER_ICE_SHELF =
            FEATURES.register("blue_glacier_ice_shelf",
                    () -> new BlueGlacierIceShelfFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AEGIS_CRYSTAL_FORMATION =
            FEATURES.register("aegis_crystal_formation",
                    () -> new AegisCrystalFormationFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SKERRIES_STEAM_VENT =
            FEATURES.register("skerries_steam_vent",
                    () -> new SkerriesSteamVentFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GLIMMER_ICE_SHORELINE =
            FEATURES.register("glimmer_ice_shoreline",
                    () -> new GlimmerIceShorelineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ROTTEN_ICE_FLOE_SHEET =
            FEATURES.register("rotten_ice_floe_sheet",
                    () -> new RottenIceFloeSheetFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROZEN_DEAD_SPRUCE =
            FEATURES.register("frozen_dead_spruce",
                    () -> new FrozenDeadSpruceFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GLIMMER_ICE_SPIRE =
            FEATURES.register("glimmer_ice_spire",
                    () -> new GlimmerIceSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FJORD_BASALT_COLUMNS =
            FEATURES.register("fjord_basalt_columns",
                    () -> new FjordBasaltColumnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FJORD_ECLIPSE_CAIRN =
            FEATURES.register("fjord_eclipse_cairn",
                    () -> new FjordEclipseCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STEAMING_GEYSER_POOL =
            FEATURES.register("steaming_geyser_pool",
                    () -> new SteamingGeyserPoolFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> PATCH_VAPOR_WEAVER_LICHEN =
            FEATURES.register("patch_vapor_weaver_lichen",
                    () -> new VaporWeaverLichenPatchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FULGURITE_PINE_TREE =
            FEATURES.register("fulgurite_pine_tree",
                    () -> new FulguritePineTreeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FULGURITE_ICE_SHEET =
            FEATURES.register("fulgurite_ice_sheet",
                    () -> new FulguriteIceSheetFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SMALL_BARROW_CAIRN =
            FEATURES.register("small_barrow_cairn",
                    () -> new SmallBarrowCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BARROW_DEAD_SPRUCE =
            FEATURES.register("barrow_dead_spruce",
                    () -> new BarrowDeadSpruceFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FLOATING_OBSIDIAN_SHARD =
            FEATURES.register("floating_obsidian_shard",
                    () -> new FloatingObsidianShardFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRYSTAL_BEACH_PATCH =
            FEATURES.register("void_crystal_beach_patch",
                    () -> new VoidCrystalBeachPatchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VITAE_SPRING =
            FEATURES.register("vitae_spring",
                    () -> new VitaeSpringFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GLAZED_AMBER_OAK =
            FEATURES.register("glazed_amber_oak",
                    () -> new GlazedAmberOakFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_ICEBERG =
            FEATURES.register("storm_iceberg",
                    () -> new StormIcebergFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_TREE =
            FEATURES.register("spore_wood_tree",
                    () -> new SporeWoodTreeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GIANT_GLAZE_CAP_MUSHROOM =
            FEATURES.register("giant_glaze_cap_mushroom",
                    () -> new GiantGlazeCapMushroomFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_GLAZED_FLOE =
            FEATURES.register("spore_glazed_floe",
                    () -> new SporeGlazedFloeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_ICE_ARCH =
            FEATURES.register("mirage_ice_arch",
                    () -> new MirageIceArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> OASIS_AMBER_SPRING =
            FEATURES.register("oasis_amber_spring",
                    () -> new OasisAmberSpringFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_WEEPING_WILLOW =
            FEATURES.register("amber_weeping_willow",
                    () -> new AmberWeepingWillowFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_TABLE_ICEBERG =
            FEATURES.register("dust_table_iceberg",
                    () -> new DustTableIcebergFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> WIND_BLOWN_DUST_PATCH =
            FEATURES.register("wind_blown_dust_patch",
                    () -> new WindBlownDustPatchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SANGUINE_ICE_SHELF =
            FEATURES.register("sanguine_ice_shelf",
                    () -> new SanguineIceShelfFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> RED_ALGAE_MARGIN =
            FEATURES.register("red_algae_margin",
                    () -> new RedAlgaeMarginFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> NARROW_STARLIGHT_ICE_PILLAR =
            FEATURES.register("narrow_starlight_ice_pillar",
                    () -> new NarrowStarlightIcePillarFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STARDUST_CRYSTAL_SPIRE =
            FEATURES.register("stardust_crystal_spire",
                    () -> new StardustCrystalSpireFeature(NoneFeatureConfiguration.CODEC));

    // --- Biome #18: 2.18 Aura-Glazed Peak (12 Bespoke Cliff-Anchored & Summit Features) ---
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GRAND_GLACIER_BALCONY =
            FEATURES.register("grand_glacier_balcony",
                    () -> new GrandGlacierBalconyFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GIANT_WIND_WAVE_CORNICE =
            FEATURES.register("giant_wind_wave_cornice",
                    () -> new GiantWindWaveCorniceFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> UNDERCUT_ICE_BROW_ALCOVE =
            FEATURES.register("undercut_ice_brow_alcove",
                    () -> new UndercutIceBrowAlcoveFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> HANGING_GLACIER_ICEFALL =
            FEATURES.register("hanging_glacier_icefall",
                    () -> new HangingGlacierIcefallFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CANTILEVERED_ICE_PROW =
            FEATURES.register("cantilevered_ice_prow",
                    () -> new CantileveredIceProwFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FLUTED_BLUE_ICE_SERAC_CLIFF =
            FEATURES.register("fluted_blue_ice_serac_cliff",
                    () -> new FlutedBlueIceSeracCliffFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> JAGGED_MATTERHORN_SPIRE =
            FEATURES.register("jagged_matterhorn_spire",
                    () -> new JaggedMatterhornSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CONICAL_CLIFF_SILVER_PINE =
            FEATURES.register("conical_cliff_silver_pine",
                    () -> new ConicalCliffSilverPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CLOUD_BANK_COLLAR_SHELF =
            FEATURES.register("cloud_bank_collar_shelf",
                    () -> new CloudBankCollarShelfFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_ICE_SKY_ARCH =
            FEATURES.register("mirage_ice_sky_arch",
                    () -> new MirageIceSkyArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ZEPHYR_THERMAL_VENT =
            FEATURES.register("zephyr_thermal_vent",
                    () -> new ZephyrThermalVentFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SUMMIT_WAYMARKER_CAIRN =
            FEATURES.register("summit_waymarker_cairn",
                    () -> new SummitWaymarkerCairnFeature(NoneFeatureConfiguration.CODEC));

    // --- Biome #19: 3.19 Silver-Pine Taiga (Zone 2 Boreal Opener Features & TreeGrower Pines) ---
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CATHEDRAL_SILVER_PINE =
            FEATURES.register("cathedral_silver_pine",
                    () -> new CathedralSilverPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> TALL_BOREAL_SILVER_PINE =
            FEATURES.register("tall_boreal_silver_pine",
                    () -> new TallBorealSilverPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> YOUNG_SILVER_PINE_THICKET =
            FEATURES.register("young_silver_pine_thicket",
                    () -> new YoungSilverPineThicketFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SILVER_TAIGA_POOL =
            FEATURES.register("silver_taiga_pool",
                    () -> new SilverTaigaPoolFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_SPRING_RILL =
            FEATURES.register("boreal_spring_rill",
                    () -> new BorealSpringRillFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SILVER_TAIGA_GLACIAL_ERRATIC =
            FEATURES.register("silver_taiga_glacial_erratic",
                    () -> new SilverTaigaGlacialErraticFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_WHALEBACK_LEDGE =
            FEATURES.register("boreal_whaleback_ledge",
                    () -> new BorealWhalebackLedgeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FALLEN_SILVER_PINE_NURSE_LOG =
            FEATURES.register("fallen_silver_pine_nurse_log",
                    () -> new FallenSilverPineNurseLogFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SILVER_PINE_WAYMARKER_POST =
            FEATURES.register("silver_pine_waymarker_post",
                    () -> new SilverPineWaymarkerPostFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SILVER_NEEDLE_FLOOR_PATCH =
            FEATURES.register("silver_needle_floor_patch",
                    () -> new SilverNeedleFloorPatchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SILVER_PINE_TAIGA_FLORA_PATCH =
            FEATURES.register("silver_pine_taiga_flora_patch",
                    () -> new SilverPineTaigaFloraPatchFeature(NoneFeatureConfiguration.CODEC));

    // --- Biome #20: 3.20 Cragged Scree (12 Grounded Talus, Quartz Monolith & Bramble Features) ---
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CRAGGED_ROCK_BUTTRESS =
            FEATURES.register("cragged_rock_buttress",
                    () -> new CraggedRockButtressFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GEOMETRIC_QUARTZ_MONOLITH =
            FEATURES.register("geometric_quartz_monolith",
                    () -> new GeometricQuartzMonolithFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHATTERED_SCREE_ARCH =
            FEATURES.register("shattered_scree_arch",
                    () -> new ShatteredScreeArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ANGULAR_TALUS_ERRATIC =
            FEATURES.register("angular_talus_erratic",
                    () -> new AngularTalusErraticFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STEPPED_QUARTZ_DIKE_LEDGE =
            FEATURES.register("stepped_quartz_dike_ledge",
                    () -> new SteppedQuartzDikeLedgeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CRAGGED_SCREE_SLIDE =
            FEATURES.register("cragged_scree_slide",
                    () -> new CraggedScreeSlideFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> QUARTZ_RUBBLE_TALUS_FAN =
            FEATURES.register("quartz_rubble_talus_fan",
                    () -> new QuartzRubbleTalusFanFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DRY_TALUS_RUNOFF_BASIN =
            FEATURES.register("dry_talus_runoff_basin",
                    () -> new DryTalusRunoffBasinFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SCREE_WARDEN_WAYMARKER_CAIRN =
            FEATURES.register("scree_warden_waymarker_cairn",
                    () -> new ScreeWardenWaymarkerCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> KRUMMHOLZ_SILVER_PINE_SNAG =
            FEATURES.register("krummholz_silver_pine_snag",
                    () -> new KrummholzSilverPineSnagFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHIELDING_BRAMBLE_SCREE_WEB =
            FEATURES.register("shielding_bramble_scree_web",
                    () -> new ShieldingBrambleScreeWebFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CRAGGED_SCREE_FLORA_PATCH =
            FEATURES.register("cragged_scree_flora_patch",
                    () -> new CraggedScreeFloraPatchFeature(NoneFeatureConfiguration.CODEC));

    // --- Biome #21: 3.21 Shaded Ridge (12 Grounded Basalt Spire, Dual-Quartz, Overhang & Flora Features) ---
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_BASALT_QUARTZ_SPIRE =
            FEATURES.register("shaded_ridge_basalt_quartz_spire",
                    () -> new ShadedRidgeBasaltQuartzSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_DUAL_QUARTZ_MONOLITH =
            FEATURES.register("shaded_ridge_dual_quartz_monolith",
                    () -> new ShadedRidgeDualQuartzMonolithFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_BASALT_CORNICE_OVERHANG =
            FEATURES.register("shaded_ridge_basalt_cornice_overhang",
                    () -> new ShadedRidgeBasaltCorniceOverhangFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_ECLIPSE_GROTTO_LEDGE =
            FEATURES.register("shaded_ridge_eclipse_grotto_ledge",
                    () -> new ShadedRidgeEclipseGrottoLedgeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_ORGAN_PIPE_PALISADE =
            FEATURES.register("shaded_ridge_organ_pipe_palisade",
                    () -> new ShadedRidgeOrganPipePalisadeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_NATURAL_ARCH =
            FEATURES.register("shaded_ridge_natural_arch",
                    () -> new ShadedRidgeNaturalArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_ALPINE_TARN_BASIN =
            FEATURES.register("shaded_ridge_alpine_tarn_basin",
                    () -> new ShadedRidgeAlpineTarnBasinFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_QUARTZ_VEIN_COULOIR =
            FEATURES.register("shaded_ridge_quartz_vein_couloir",
                    () -> new ShadedRidgeQuartzVeinCouloirFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_WARDEN_WAYMARKER_CAIRN =
            FEATURES.register("shaded_ridge_warden_waymarker_cairn",
                    () -> new ShadedRidgeWardenWaymarkerCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_WINDSWEPT_SILVER_PINE =
            FEATURES.register("shaded_ridge_windswept_silver_pine",
                    () -> new ShadedRidgeWindsweptSilverPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_BASALT_PRISM_ERRATIC =
            FEATURES.register("shaded_ridge_basalt_prism_erratic",
                    () -> new ShadedRidgeBasaltPrismErraticFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SHADED_RIDGE_FLORA_MOSAIC =
            FEATURES.register("shaded_ridge_flora_mosaic",
                    () -> new ShadedRidgeFloraMosaicFeature(NoneFeatureConfiguration.CODEC));

    // --- Biome #22: 3.22 Vaporous Alpine (12 Grounded Natural Geothermal, Sinter, Willow & Flora Features) ---
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_TERRACED_HOT_SPRING =
            FEATURES.register("vaporous_alpine_terraced_hot_spring",
                    () -> new TerracedHotSpringFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_ERUPTING_GEYSER_MOUND =
            FEATURES.register("vaporous_alpine_erupting_geyser_mound",
                    () -> new EruptingGeyserMoundFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_WEEPING_WILLOW_GROVES =
            FEATURES.register("vaporous_alpine_weeping_willow_groves",
                    () -> new AlpineWeepingWillowGroveFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_FUMAROLE_FISSURE =
            FEATURES.register("vaporous_alpine_fumarole_fissure",
                    () -> new SteamingFumaroleFissureFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_SINTER_TRAVERTINE_ARCH =
            FEATURES.register("vaporous_alpine_sinter_travertine_arch",
                    () -> new SinterTravertineArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_STEAMING_TARN_BASIN =
            FEATURES.register("vaporous_alpine_steaming_tarn_basin",
                    () -> new SteamingTarnBasinFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_CLOUD_COLLAR_SHELF =
            FEATURES.register("vaporous_alpine_cloud_collar_shelf",
                    () -> new CloudCollarMistShelfFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_GEOTHERMAL_ALCOVE =
            FEATURES.register("vaporous_alpine_geothermal_alcove",
                    () -> new GeothermalBasaltAlcoveFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_CALCITE_TUFF_ERRATIC =
            FEATURES.register("vaporous_alpine_calcite_tuff_erratic",
                    () -> new CalciteTuffSinterErraticFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_SILVER_PINE_COPSE =
            FEATURES.register("vaporous_alpine_silver_pine_copse",
                    () -> new MistWreathedSilverPineCopseFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_TRAIL_LANTERN_POST =
            FEATURES.register("vaporous_alpine_trail_lantern_post",
                    () -> new VaporLanternTrailPostFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VAPOROUS_ALPINE_FLORA_MOSAIC =
            FEATURES.register("vaporous_alpine_flora_mosaic",
                    () -> new AlpineVaporFloraMosaicFeature(NoneFeatureConfiguration.CODEC));

    // --- Biome #23: 3.23 Boreal Heath (12 Grounded Natural Bog, Peat Hag, Stump & Flora Features) ---
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_HOLLOW_SPRUCE_STUMPS =
            FEATURES.register("boreal_heath_hollow_spruce_stumps",
                    () -> new TwistedHollowSpruceStumpFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_BLIGHT_MUD_POOL =
            FEATURES.register("boreal_heath_blight_mud_pool",
                    () -> new MurkyBlightMudPoolFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_PEAT_DRYING_STACKS =
            FEATURES.register("boreal_heath_peat_drying_stacks",
                    () -> new StackedPeatDryingRicksFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_SUNKEN_PEAT_CUTTING =
            FEATURES.register("boreal_heath_sunken_peat_cutting",
                    () -> new SunkenPeatBogCuttingFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_MOSSY_MOOR_CAIRN =
            FEATURES.register("boreal_heath_mossy_moor_cairn",
                    () -> new MossyTuffMoorCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_TURF_HUMMOCKS =
            FEATURES.register("boreal_heath_turf_hummocks",
                    () -> new WitheredHeathHummockFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_BOG_ROOT_HOLLOW =
            FEATURES.register("boreal_heath_bog_root_hollow",
                    () -> new TangledBogRootHollowFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_FALLEN_NURSE_LOG =
            FEATURES.register("boreal_heath_fallen_nurse_log",
                    () -> new FallenBlightShelfNurseLogFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_BADGER_PEAT_BURROW =
            FEATURES.register("boreal_heath_badger_peat_burrow",
                    () -> new MireBadgerPeatBurrowFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_STUNTED_SPRUCE_SNAG =
            FEATURES.register("boreal_heath_stunted_spruce_snag",
                    () -> new StuntedWindsweptSpruceSnagFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_WARD_LANTERN_POST =
            FEATURES.register("boreal_heath_ward_lantern_post",
                    () -> new PeatWardLanternBogPostFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BOREAL_HEATH_FLORA_MOSAIC =
            FEATURES.register("boreal_heath_flora_mosaic",
                    () -> new BorealHeatherMossMosaicFeature(NoneFeatureConfiguration.CODEC));

    // --- Biome #24: 3.24 Lightning Peak (12 Less-Icy Dry Copper Spire, Fulgurite & Conductive Flora Features) ---
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_COPPER_VEIN_SPIRE =
            FEATURES.register("lightning_peak_copper_vein_spire",
                    () -> new JaggedCopperVeinSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_FULGURITE_STRIKE_CRATER =
            FEATURES.register("lightning_peak_fulgurite_strike_crater",
                    () -> new VitrifiedFulguriteCraterFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_AEGIS_PLATED_MONOLITH =
            FEATURES.register("lightning_peak_aegis_plated_monolith",
                    () -> new AegisPlatedMonolithFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_OXIDIZED_COPPER_DYKE =
            FEATURES.register("lightning_peak_oxidized_copper_dyke",
                    () -> new OxidizedCopperDykeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_TWIN_ARC_NEEDLES =
            FEATURES.register("lightning_peak_twin_arc_needles",
                    () -> new TwinStaticArcNeedlesFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_FALLEN_FULGURITE_PINE =
            FEATURES.register("lightning_peak_fallen_fulgurite_pine",
                    () -> new SidewaysFallenFulguritePineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_SCREE_QUARTZ_TALUS =
            FEATURES.register("lightning_peak_scree_quartz_talus",
                    () -> new DryScreeQuartzTalusFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_FULGURITE_GLASS_TUBE =
            FEATURES.register("lightning_peak_fulgurite_glass_tube",
                    () -> new BranchedFulguriteTubeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_STUNTED_FULGURITE_SNAG =
            FEATURES.register("lightning_peak_stunted_fulgurite_snag",
                    () -> new StuntedFulguritePineSnagFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_OVERHANG_CRAG_LEDGE =
            FEATURES.register("lightning_peak_overhang_crag_ledge",
                    () -> new ConductiveCragOverhangFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_WAYMARKER_ROD_CAIRN =
            FEATURES.register("lightning_peak_waymarker_rod_cairn",
                    () -> new FaradayWaymarkerCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LIGHTNING_PEAK_CONDUCTIVE_FLORA_MOSAIC =
            FEATURES.register("lightning_peak_conductive_flora_mosaic",
                    () -> new ConductivePeakFloraMosaicFeature(NoneFeatureConfiguration.CODEC));

    // --- Biome #25: 3.25 Frost-Tomb Barrow (12 Zero-Brick Boreal Silver-Pine, Megalithic Dolmen & Jericho Features) ---
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_SILVER_PINE_SPIRE =
            FEATURES.register("frost_tomb_barrow_silver_pine_spire",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.ToweringFrostSilverPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_DOLMEN_CRYPT_ARCH =
            FEATURES.register("frost_tomb_barrow_dolmen_crypt_arch",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.MegalithicIceDolmenFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_EARTHEN_TUMULUS_MOUND =
            FEATURES.register("frost_tomb_barrow_earthen_tumulus_mound",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.EarthenPermafrostTumulusFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_STANDING_MENHIR_RING =
            FEATURES.register("frost_tomb_barrow_standing_menhir_ring",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.FrostboundMenhirRingFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_SUNKEN_ICE_CRYPT_PIT =
            FEATURES.register("frost_tomb_barrow_sunken_ice_crypt_pit",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.CollapsedPermafrostPitFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_FALLEN_SILVER_PINE =
            FEATURES.register("frost_tomb_barrow_fallen_silver_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.SidewaysFallenBarrowPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_DEAD_OWL_ROOST_SNAG =
            FEATURES.register("frost_tomb_barrow_dead_owl_roost_snag",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.HollowOwlRoostSnagFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_FROZEN_CRYPT_TARN =
            FEATURES.register("frost_tomb_barrow_frozen_crypt_tarn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.FrozenPermafrostTarnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_PERMAFROST_ICE_WEDGE =
            FEATURES.register("frost_tomb_barrow_permafrost_ice_wedge",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.JaggedPermafrostIceWedgeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_SIPHON_WAYMARKER_POST =
            FEATURES.register("frost_tomb_barrow_siphon_waymarker_post",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.BarrowWaymarkerCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_TANGLED_GRAVE_ROOT_HOLLOW =
            FEATURES.register("frost_tomb_barrow_tangled_grave_root_hollow",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.TangledGraveRootHollowFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FROST_TOMB_BARROW_JERICHO_FLORA_MOSAIC =
            FEATURES.register("frost_tomb_barrow_jericho_flora_mosaic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome25.FrostBarrowJerichoMosaicFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // BIOME 26: 3.26 VOID-CRACKED ALPINE (12 ZERO-BRICK SURFACE & CHASM FEATURES)
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_FISSURE_RIM_DRESSING =
            FEATURES.register("void_cracked_alpine_fissure_rim_dressing",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.FissureRimCrystalAndVineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_AEGIS_SPIRE =
            FEATURES.register("void_cracked_alpine_aegis_spire",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.FracturedAegisSlateSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_LEVITATING_ERRATIC =
            FEATURES.register("void_cracked_alpine_levitating_erratic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.GravityFloatBoulderFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_OBSIDIAN_DYKE =
            FEATURES.register("void_cracked_alpine_obsidian_dyke",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.DiagonalObsidianFaultDykeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_CRYSTAL_GEODE_CLEFT =
            FEATURES.register("void_cracked_alpine_crystal_geode_cleft",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.SplitVoidCrystalGeodeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_NATURAL_RIFT_ARCH =
            FEATURES.register("void_cracked_alpine_natural_rift_arch",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.NaturalObsidianRiftArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_TWIN_NULL_MONOLITHS =
            FEATURES.register("void_cracked_alpine_twin_null_monoliths",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.TwinNullBasaltMonolithsFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_OBSIDIAN_TALUS =
            FEATURES.register("void_cracked_alpine_obsidian_talus",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.ShatteredObsidianTalusFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_FALLEN_RIFT_PINE =
            FEATURES.register("void_cracked_alpine_fallen_rift_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.SidewaysFallenRiftPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_GARGOYLE_OVERHANG =
            FEATURES.register("void_cracked_alpine_gargoyle_overhang",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.GargoyleCragOverhangFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_WAYMARKER_CAIRN =
            FEATURES.register("void_cracked_alpine_waymarker_cairn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.RiftWardenWaymarkerCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_CRACKED_ALPINE_ZEPHYR_FLORA_MOSAIC =
            FEATURES.register("void_cracked_alpine_zephyr_flora_mosaic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome26.ZephyrGlassFissureMosaicFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // BIOME 27: 3.27 LUMINOUS CRAGS (12 BRICK-FREE NATURAL CRAG FEATURES)
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_GOLD_VEINED_AEGIS_OUTCROP =
            FEATURES.register("luminous_crags_gold_veined_aegis_outcrop",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.GoldVeinedAegisOutcropFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_BANDED_RAW_GOLD_STRATA =
            FEATURES.register("luminous_crags_banded_raw_gold_strata",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.BandedRawGoldStrataFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_AUREATE_CRAGSTONE_SPIRE =
            FEATURES.register("luminous_crags_aureate_cragstone_spire",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.AureateCragstoneSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_WARM_VITAE_LEDGE_POOL =
            FEATURES.register("luminous_crags_warm_vitae_ledge_pool",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.WarmVitaeLedgePoolFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_WIND_BOWED_CRAG_PINE =
            FEATURES.register("luminous_crags_wind_bowed_crag_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.WindBowedCragPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_SIDEWAYS_FALLEN_CRAG_PINE =
            FEATURES.register("luminous_crags_sideways_fallen_crag_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.SidewaysFallenCragPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_AEGIS_MEGALITH_ERRATIC =
            FEATURES.register("luminous_crags_aegis_megalith_erratic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.AegisMegalithErraticFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_GOLDEN_LICHEN_CLIFF_CURTAIN =
            FEATURES.register("luminous_crags_golden_lichen_cliff_curtain",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.GoldenLichenCliffCurtainFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_PAGODA_TRAIL_CAIRN =
            FEATURES.register("luminous_crags_pagoda_trail_cairn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.LuminousPagodaTrailCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_QILIN_SUN_BASKING_TERRACE =
            FEATURES.register("luminous_crags_qilin_sun_basking_terrace",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.QilinSunBaskingTerraceFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_SPLIT_GOLD_SAPPHIRE_GEODE =
            FEATURES.register("luminous_crags_split_gold_sapphire_geode",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.SplitGoldSapphireGeodeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> LUMINOUS_CRAGS_FLORA_MOSAIC =
            FEATURES.register("luminous_crags_flora_mosaic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome27.LuminousCragFloraMosaicFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // BIOME 28: 3.28 STORM-SWEPT RIDGES (12 BRICK-FREE NATURAL RIDGE FEATURES)
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_ICE_CORNICE =
            FEATURES.register("storm_swept_ridges_ice_cornice",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.WindShearedIceCorniceFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_LIGHTNING_CRATER =
            FEATURES.register("storm_swept_ridges_lightning_crater",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.FulguriteLightningCraterFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_AEGIS_BUTTRESS =
            FEATURES.register("storm_swept_ridges_aegis_buttress",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.AegisKnifeEdgeButtressFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_FALLEN_PINE =
            FEATURES.register("storm_swept_ridges_fallen_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.FallenFulguriteAndSilverPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_ICE_COULOIR =
            FEATURES.register("storm_swept_ridges_ice_couloir",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.ZephyrIceCouloirFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_STORM_ARCH =
            FEATURES.register("storm_swept_ridges_storm_arch",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.NaturalFulguriteStormArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_LEEWARD_KRUMMHOLZ =
            FEATURES.register("storm_swept_ridges_leeward_krummholz",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.LeewardSilverPineKrummholzFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_COPPER_FULGURITE_VEIN =
            FEATURES.register("storm_swept_ridges_copper_fulgurite_vein",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.RawCopperFulguriteVeinFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_LANTERN_CAIRN =
            FEATURES.register("storm_swept_ridges_lantern_cairn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.GyroArcLanternTrailCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_SIMURGH_OVERLOOK =
            FEATURES.register("storm_swept_ridges_simurgh_overlook",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.SimurghCliffEyrieOverlookFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_LEDGE_TARN =
            FEATURES.register("storm_swept_ridges_ledge_tarn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.FrozenStormWaterLedgeTarnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STORM_SWEPT_RIDGES_FLORA_MOSAIC =
            FEATURES.register("storm_swept_ridges_flora_mosaic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome28.StormRidgeFloraMosaicFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // BIOME 29: 3.29 SPORE-WOOD ALPINE FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_DRAPED_SILVER_PINE =
            FEATURES.register("spore_wood_alpine_draped_silver_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.SporeDrapedSilverPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_ICE_EDGE_GROVE =
            FEATURES.register("spore_wood_alpine_ice_edge_grove",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.IceEdgeSporeWoodGroveFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_GIANT_GLAZE_CAP =
            FEATURES.register("spore_wood_alpine_giant_glaze_cap",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.GiantFrozenGlazeCapFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_COLOSSAL_PUFFBALL =
            FEATURES.register("spore_wood_alpine_colossal_puffball",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.ColossalGoldenPuffballMoundFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_NURSE_LOG_BRIDGE =
            FEATURES.register("spore_wood_alpine_nurse_log_bridge",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.FallenNurseLogBridgeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_MELTWATER_TARN =
            FEATURES.register("spore_wood_alpine_meltwater_tarn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.SporeGlazedMeltwaterTarnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_POLYPORE_BUTTRESS =
            FEATURES.register("spore_wood_alpine_polypore_buttress",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.ShelfFungusCliffButtressFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_FAIRY_RING =
            FEATURES.register("spore_wood_alpine_fairy_ring",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.FairyRingPuffballClearingFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_LANTERN_CAIRN =
            FEATURES.register("spore_wood_alpine_lantern_cairn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.SporeWardenTrailCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_ROOT_HOLLOW_DEN =
            FEATURES.register("spore_wood_alpine_root_hollow_den",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.RootHollowForestDenFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_CASCADE_CREEK =
            FEATURES.register("spore_wood_alpine_cascade_creek",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.FrozenSporeCascadeCreekFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SPORE_WOOD_ALPINE_FLORA_MOSAIC =
            FEATURES.register("spore_wood_alpine_flora_mosaic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome29.SporePodTaigaFloraMosaicFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // BIOME 30: 3.30 MIRAGE PEAKS NATURAL FEATURES (12 — 0 AEGIS, 0 SEDGE, 0 LANTERNS)
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_VITREOUS_CRAG_SPIRE =
            FEATURES.register("mirage_peaks_vitreous_crag_spire",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.SunFusedVitreousCragSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_ALPINE_MIRAGE_ARCH =
            FEATURES.register("mirage_peaks_alpine_mirage_arch",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.NaturalAlpineMirageArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_KRUMMHOLZ_SILVER_PINE =
            FEATURES.register("mirage_peaks_krummholz_silver_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.WindBentKrummholzSilverPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_SILICA_QUARTZ_TOR =
            FEATURES.register("mirage_peaks_silica_quartz_tor",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.BandedSilicaQuartzTorFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_MIRROR_GLAZE_TARN =
            FEATURES.register("mirage_peaks_mirror_glaze_tarn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.MirrorGlazeAlpineTarnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_TIMBERLINE_PINE_OUTCROP =
            FEATURES.register("mirage_peaks_timberline_pine_outcrop",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.TimberlinePineBoulderOutcropFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_PRISM_RIDGE_FIN =
            FEATURES.register("mirage_peaks_prism_ridge_fin",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.PolarizedPrismRidgeFinFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_RANGER_SUN_CAIRN =
            FEATURES.register("mirage_peaks_ranger_sun_cairn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.UnlitRangerSunCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_GRANITE_SHADE_BIVOUAC =
            FEATURES.register("mirage_peaks_granite_shade_bivouac",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.GraniteOverhangShadeBivouacFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_SILICA_TALUS =
            FEATURES.register("mirage_peaks_silica_talus",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.FrostShatteredSilicaTalusFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_CALCITE_BENCH =
            FEATURES.register("mirage_peaks_calcite_bench",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.SunBleachedCalciteBenchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRAGE_PEAKS_BLOSSOM_CUSHION =
            FEATURES.register("mirage_peaks_blossom_cushion",
                    () -> new ddraig.net.entropica.worldgen.feature.biome30.MirageBlossomTaigaCushionFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #1/18: AMBER-RESIN PINE FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> PONDEROSA_AMBER_PINE =
            FEATURES.register("ponderosa_amber_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.PonderosaSpireAmberPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> TWIN_CROWN_AMBER_PINE =
            FEATURES.register("twin_crown_amber_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.TwinCrownValeAmberPineFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #2/18: BARROW BLACK-PINE FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> SENTINEL_BARROW_PINE =
            FEATURES.register("sentinel_barrow_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.SentinelSpireBarrowPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> WEEPING_BARROW_PINE =
            FEATURES.register("weeping_barrow_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.WeepingBoughBarrowPineFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #3/18: BRISTLECONE CRAG-PINE FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> WINDSWEPT_BANNER_BRISTLECONE_PINE =
            FEATURES.register("windswept_banner_bristlecone_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.WindsweptBannerBristleconePineFeature(NoneFeatureConfiguration.CODEC, false));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_BANNER_BRISTLECONE_PINE =
            FEATURES.register("great_banner_bristlecone_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.WindsweptBannerBristleconePineFeature(NoneFeatureConfiguration.CODEC, true));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #4/18: ASTRAL STAR-PINE FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CHANDELIER_ASTRAL_PINE =
            FEATURES.register("chandelier_astral_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.ChandelierCrownAstralPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CATHEDRAL_TRIO_ASTRAL_PINE =
            FEATURES.register("cathedral_trio_astral_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.CathedralTrioAstralPineFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #5/18: SANGUINE RED-PINE FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CRAGGY_SANGUINE_PINE =
            FEATURES.register("craggy_sanguine_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.CraggyBloodRidgeSanguinePineFeature(NoneFeatureConfiguration.CODEC, false));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_CRAGGY_SANGUINE_PINE =
            FEATURES.register("great_craggy_sanguine_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.CraggyBloodRidgeSanguinePineFeature(NoneFeatureConfiguration.CODEC, true));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #6/18: VERDANT CANOPY-PARASOL FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> PAGODA_VERDANT_PARASOL =
            FEATURES.register("pagoda_verdant_parasol",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.PagodaVerdantParasolFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GRAND_UMBRELLA_VERDANT_PARASOL =
            FEATURES.register("grand_umbrella_verdant_parasol",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.GrandUmbrellaVerdantParasolFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #7/18: ABYSSAL LANTERN-CAP FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BELL_ABYSSAL_LANTERN_CAP =
            FEATURES.register("bell_abyssal_lantern_cap",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.DeepBellAbyssalLanternCapFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MEDUSA_DOME_ABYSSAL_LANTERN_CAP =
            FEATURES.register("medusa_dome_abyssal_lantern_cap",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.MedusaDomeAbyssalLanternCapFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #8/18: OCHRE DUNE-BOLETE FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BADLANDS_OCHRE_BOLETE =
            FEATURES.register("badlands_ochre_bolete",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.WindCarvedBadlandsOchreBoleteFeature(NoneFeatureConfiguration.CODEC, false));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_BADLANDS_OCHRE_BOLETE =
            FEATURES.register("great_badlands_ochre_bolete",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.WindCarvedBadlandsOchreBoleteFeature(NoneFeatureConfiguration.CODEC, true));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #9/18: AUREATE BLOSSOM-PEAR FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GLADE_ARCH_AUREATE_PEAR =
            FEATURES.register("glade_arch_aureate_pear",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.TieredArchAureatePearFeature(NoneFeatureConfiguration.CODEC, false));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_ARCH_AUREATE_PEAR =
            FEATURES.register("great_arch_aureate_pear",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.TieredArchAureatePearFeature(NoneFeatureConfiguration.CODEC, true));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #10/18: BLIGHT-THORN HAWTHORN FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MIRE_THORN_BLIGHT_HAWTHORN =
            FEATURES.register("mire_thorn_blight_hawthorn",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.AncientMireThornHawthornFeature(NoneFeatureConfiguration.CODEC, false));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_MIRE_THORN_BLIGHT_HAWTHORN =
            FEATURES.register("great_mire_thorn_blight_hawthorn",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.AncientMireThornHawthornFeature(NoneFeatureConfiguration.CODEC, true));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #11/18: SEPULCHER WEEPING-YEW FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CLOISTER_TWIN_SEPULCHER_YEW =
            FEATURES.register("cloister_twin_sepulcher_yew",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.VaultedCloisterSepulcherYewFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CHURCHYARD_SEPULCHER_YEW =
            FEATURES.register("churchyard_sepulcher_yew",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.ChurchyardWeepingSepulcherYewFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #12/18: AURORAL PRISM-MAPLE FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FLAME_AURORAL_MAPLE =
            FEATURES.register("flame_auroral_maple",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.GrandFlameAuroralMapleFeature(NoneFeatureConfiguration.CODEC, false));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_FLAME_AURORAL_MAPLE =
            FEATURES.register("great_flame_auroral_maple",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.GrandFlameAuroralMapleFeature(NoneFeatureConfiguration.CODEC, true));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #13/18: ECLIPSE EBONY FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> FOREST_ECLIPSE_EBONY =
            FEATURES.register("forest_eclipse_ebony",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.StatelyForestEclipseEbonyFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> UMBRELLA_ECLIPSE_EBONY =
            FEATURES.register("umbrella_eclipse_ebony",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.RegalUmbrellaEclipseEbonyFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #14/18: ZEPHYR WHISPER-ASH FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> WIND_STREAMING_ZEPHYR_ASH =
            FEATURES.register("wind_streaming_zephyr_ash",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.WindStreamingZephyrAshFeature(NoneFeatureConfiguration.CODEC, false));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_WIND_STREAMING_ZEPHYR_ASH =
            FEATURES.register("great_wind_streaming_zephyr_ash",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.WindStreamingZephyrAshFeature(NoneFeatureConfiguration.CODEC, true));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #15/18: LAGOON BANYAN FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> WALK_THROUGH_LAGOON_BANYAN =
            FEATURES.register("walk_through_lagoon_banyan",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LagoonArchingBanyanFeature(NoneFeatureConfiguration.CODEC, false));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_WALK_THROUGH_LAGOON_BANYAN =
            FEATURES.register("great_walk_through_lagoon_banyan",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LagoonArchingBanyanFeature(NoneFeatureConfiguration.CODEC, true));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #16/18: OASIS FAN-PALM FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CURVED_OASIS_PALM =
            FEATURES.register("curved_oasis_palm",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.ClassicCurvedOasisPalmFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> TWIN_SPRING_OASIS_PALM =
            FEATURES.register("twin_spring_oasis_palm",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.TwinSpringOasisPalmFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ROYAL_DATE_OASIS_PALM =
            FEATURES.register("royal_date_oasis_palm",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.GrandRoyalOasisPalmFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #17/18: CANYON MESQUITE FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ARROYO_UMBRELLA_CANYON_MESQUITE =
            FEATURES.register("arroyo_umbrella_canyon_mesquite",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.ArroyoUmbrellaCanyonMesquiteFeature(NoneFeatureConfiguration.CODEC, false));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_ARROYO_UMBRELLA_CANYON_MESQUITE =
            FEATURES.register("great_arroyo_umbrella_canyon_mesquite",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.ArroyoUmbrellaCanyonMesquiteFeature(NoneFeatureConfiguration.CODEC, true));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #18/18: SOULFIRE CHAR-ASH FEATURES
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CANDELABRA_SOULFIRE_ASH =
            FEATURES.register("candelabra_soulfire_ash",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.CandelabraSoulfireAshFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> CALDERA_SOULFIRE_ASH =
            FEATURES.register("caldera_soulfire_ash",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.VolcanicCalderaSoulfireAshFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // BIOME 31: 3.31 AMBER PINE-VALE NATURAL FEATURES (12 PURE-CUBE VALLEY FEATURES)
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_TWIN_CROWN_GROVE =
            FEATURES.register("amber_pine_vale_twin_crown_grove",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.TwinCrownOldGrowthAmberPineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_PONDEROSA_STAND =
            FEATURES.register("amber_pine_vale_ponderosa_stand",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.PonderosaAmberPineStandFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_STEAMING_VITAE_TARN =
            FEATURES.register("amber_pine_vale_steaming_vitae_tarn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.SteamingVitaeMeltwaterTarnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_WEEPING_AMBER_WILLOW =
            FEATURES.register("amber_pine_vale_weeping_amber_willow",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.WeepingAmberWillowCreekFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_AMBER_RESIN_OUTCRP =
            FEATURES.register("amber_pine_vale_amber_resin_outcrop",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.SolidifiedAmberResinOutcropFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_FALLEN_NURSE_LOG =
            FEATURES.register("amber_pine_vale_fallen_nurse_log",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.FallenResinHollowNurseLogFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_AMBER_SEEP_CLIFF =
            FEATURES.register("amber_pine_vale_amber_seep_cliff",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.AmberSeepCliffFaceFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_WARM_CASCADE_BROOK =
            FEATURES.register("amber_pine_vale_warm_cascade_brook",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.WarmSpringCascadeBrookFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_WAYFARER_CAIRN =
            FEATURES.register("amber_pine_vale_wayfarer_cairn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.ValeWayfarerCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_NECTAR_SUNDEW_GLADE =
            FEATURES.register("amber_pine_vale_nectar_sundew_glade",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.SunlitNectarSundewGladeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_GNARLED_ROOT_DEN =
            FEATURES.register("amber_pine_vale_gnarled_root_den",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.GnarledAmberRootDenFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_PINE_VALE_TAIGA_BERRY_MOSAIC =
            FEATURES.register("amber_pine_vale_taiga_berry_mosaic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome31.TaigaMarginPineBerryMosaicFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // BIOME 32: 3.32 DUST-SCOURED ALPINE NATURAL FEATURES (12 PURE-CUBE ALPINE FEATURES)
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_GREAT_BRISTLECONE =
            FEATURES.register("dust_scoured_alpine_great_bristlecone",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.GreatBannerBristleconeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_BRISTLECONE_KRUMMHOLZ =
            FEATURES.register("dust_scoured_alpine_bristlecone_krummholz",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.WindsweptBristleconeKrummholzFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_AEGIS_YARDANG_FIN =
            FEATURES.register("dust_scoured_alpine_aegis_yardang_fin",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.FlutedAegisYardangFinFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_LOESS_GRIT_DRIFT =
            FEATURES.register("dust_scoured_alpine_loess_grit_drift",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.LeewardLoessGritDriftFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_HOODOO_PEDESTAL =
            FEATURES.register("dust_scoured_alpine_hoodoo_pedestal",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.MushroomCapHoodooPedestalFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_AEGIS_QUARTZ_RIB =
            FEATURES.register("dust_scoured_alpine_aegis_quartz_rib",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.ExposedAegisQuartzWindRibFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_TAFONI_ARCH =
            FEATURES.register("dust_scoured_alpine_tafoni_arch",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.WindHollowedTafoniArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_BRISTLECONE_SNAG =
            FEATURES.register("dust_scoured_alpine_bristlecone_snag",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.SunBleachedBristleconeSnagFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_MELT_SILT_BASIN =
            FEATURES.register("dust_scoured_alpine_melt_silt_basin",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.DryAlpineMeltSiltBasinFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_BRAMBLE_SCREE_APRON =
            FEATURES.register("dust_scoured_alpine_bramble_scree_apron",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.ShieldingBrambleScreeApronFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_DRY_STONE_CAIRN =
            FEATURES.register("dust_scoured_alpine_dry_stone_cairn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.ProspectorDryStoneCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUST_SCOURED_ALPINE_DUST_AEGIS_MOSAIC =
            FEATURES.register("dust_scoured_alpine_dust_aegis_mosaic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome32.DustScrubAegisFloraMosaicFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // BIOME 33: 3.33 BLOOD-STONE RIDGES (12 PURE-CUBE NATURAL FEATURES)
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_GREAT_SANGUINE_PINE =
            FEATURES.register("blood_stone_ridges_great_sanguine_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.GreatCraggySanguinePineFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_CLINGING_PINE_STAND =
            FEATURES.register("blood_stone_ridges_clinging_pine_stand",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.ClingingSanguinePineStandFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_QUARTZ_HOGBACK_FIN =
            FEATURES.register("blood_stone_ridges_quartz_hogback_fin",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.QuartzStripedHogbackFinFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_AEGIS_QUARTZ_DIKE =
            FEATURES.register("blood_stone_ridges_aegis_quartz_dike",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.AegisQuartzSanguineDikeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_CRIMSON_MOSS_LEDGE =
            FEATURES.register("blood_stone_ridges_crimson_moss_ledge",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.CrimsonMossAlgaeLedgeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_MELTWATER_TARN =
            FEATURES.register("blood_stone_ridges_meltwater_tarn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.SanguineMeltwaterTarnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_QUARTZ_ARCH =
            FEATURES.register("blood_stone_ridges_quartz_arch",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.BloodStoneQuartzArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_FALLEN_NURSE_LOG =
            FEATURES.register("blood_stone_ridges_fallen_nurse_log",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.FallenSanguineNurseLogFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_BRAMBLE_TALUS =
            FEATURES.register("blood_stone_ridges_bramble_talus",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.BloodTendrilBrambleTalusFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_CALCITE_SPIRE =
            FEATURES.register("blood_stone_ridges_calcite_spire",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.BandedCalciteHematiteSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_DRY_STONE_CAIRN =
            FEATURES.register("blood_stone_ridges_dry_stone_cairn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.RidgeWardenDryStoneCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_STONE_RIDGES_FLORA_MOSAIC =
            FEATURES.register("blood_stone_ridges_flora_mosaic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome33.BloodStoneFloraMosaicFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // BIOME 34: 3.34 ASTRAL VALLEYS (12 PURE-CUBE NATURAL FEATURES)
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_CATHEDRAL_STAR_PINE =
            FEATURES.register("astral_valleys_cathedral_star_pine",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.CathedralStarPineValleyFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_CHANDELIER_PINE_GROVE =
            FEATURES.register("astral_valleys_chandelier_pine_grove",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.ChandelierAstralPineGroveFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_STARDUST_SPIKE =
            FEATURES.register("astral_valleys_stardust_spike",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.CrystallineStardustSpikeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_VEIL_WILLOW_CREEK =
            FEATURES.register("astral_valleys_veil_willow_creek",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.StreamsideAstralVeilWillowFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_FEATHER_MOSS_GLADE =
            FEATURES.register("astral_valleys_feather_moss_glade",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.AuroralFeatherMossGladeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_MELTWATER_MIRROR_POOL =
            FEATURES.register("astral_valleys_meltwater_mirror_pool",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.StarlitMeltwaterMirrorPoolFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_FALLEN_NURSE_LOG =
            FEATURES.register("astral_valleys_fallen_nurse_log",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.FallenAstralPineNurseLogFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_IMPACTITE_POCKET =
            FEATURES.register("astral_valleys_impactite_pocket",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.MeteoriticImpactitePocketFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_ASTRAL_MARBLE_ARCH =
            FEATURES.register("astral_valleys_astral_marble_arch",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.NaturalAstralMarbleArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_MIXED_PINE_STAND =
            FEATURES.register("astral_valleys_mixed_pine_stand",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.MixedSilverAndAstralPineStandFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_WAYFARER_STARDUST_CAIRN =
            FEATURES.register("astral_valleys_wayfarer_stardust_cairn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.WayfarerStardustCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VALLEYS_FLORA_MOSAIC =
            FEATURES.register("astral_valleys_flora_mosaic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome34.AstralValleysFloraMosaicFeature(NoneFeatureConfiguration.CODEC));

    // ==========================================
    // CLASSIC 9 WOOD FAMILIES: 1X1 & 2X2 SAPLING TREE FEATURES (18 FEATURES)
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> RUBBER_TREE =
            FEATURES.register("rubber_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.RUBBER, false));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_RUBBER_TREE =
            FEATURES.register("great_rubber_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.RUBBER, true));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AMBER_TREE =
            FEATURES.register("amber_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.AMBER, false));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_AMBER_TREE =
            FEATURES.register("great_amber_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.AMBER, true));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ASTRAL_VEIL_WILLOW_TREE =
            FEATURES.register("astral_veil_willow_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.ASTRAL_VEIL_WILLOW, false));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_ASTRAL_VEIL_WILLOW_TREE =
            FEATURES.register("great_astral_veil_willow_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.ASTRAL_VEIL_WILLOW, true));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> VOID_BLIGHT_MANGROVE_TREE =
            FEATURES.register("void_blight_mangrove_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.VOID_BLIGHT_MANGROVE, false));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_VOID_BLIGHT_MANGROVE_TREE =
            FEATURES.register("great_void_blight_mangrove_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.VOID_BLIGHT_MANGROVE, true));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> PYRE_ASH_CEDAR_TREE =
            FEATURES.register("pyre_ash_cedar_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.PYRE_ASH_CEDAR, false));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_PYRE_ASH_CEDAR_TREE =
            FEATURES.register("great_pyre_ash_cedar_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.PYRE_ASH_CEDAR, true));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> ABYSSAL_SPORE_CYPRESS_TREE =
            FEATURES.register("abyssal_spore_cypress_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.ABYSSAL_SPORE_CYPRESS, false));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_ABYSSAL_SPORE_CYPRESS_TREE =
            FEATURES.register("great_abyssal_spore_cypress_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.ABYSSAL_SPORE_CYPRESS, true));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> STARLIGHT_AETHER_BIRCH_TREE =
            FEATURES.register("starlight_aether_birch_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.STARLIGHT_AETHER_BIRCH, false));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_STARLIGHT_AETHER_BIRCH_TREE =
            FEATURES.register("great_starlight_aether_birch_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.STARLIGHT_AETHER_BIRCH, true));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> BLOOD_ROOT_IRON_OAK_TREE =
            FEATURES.register("blood_root_iron_oak_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.BLOOD_ROOT_IRON_OAK, false));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_BLOOD_ROOT_IRON_OAK_TREE =
            FEATURES.register("great_blood_root_iron_oak_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.BLOOD_ROOT_IRON_OAK, true));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> MATERIA_ECHO_TREE =
            FEATURES.register("materia_echo_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.MATERIA_ECHO, false));
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GREAT_MATERIA_ECHO_TREE =
            FEATURES.register("great_materia_echo_tree",
                    () -> new ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature(NoneFeatureConfiguration.CODEC, ddraig.net.entropica.worldgen.feature.trees.LegacySpeciesTreeFeature.Species.MATERIA_ECHO, true));

    // ==========================================
    // BIOME 35: 3.35 AURA ALPINE (12 PURE-CUBE NATURAL FEATURES)
    // ==========================================
    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_ZEPHYR_ASH_STAND =
            FEATURES.register("aura_alpine_zephyr_ash_stand",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.ZephyrAshStandFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_TIMBERLINE_ASH_BRISTLECONE =
            FEATURES.register("aura_alpine_timberline_ash_bristlecone",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.TimberlineAshBristleconeFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_WIND_RINGED_SPIRE =
            FEATURES.register("aura_alpine_wind_ringed_spire",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.WindRingedSpireFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_VALLEY_CLOUD_SHELF =
            FEATURES.register("aura_alpine_valley_cloud_shelf",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.ValleyCloudShelfFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_ZEPHYR_ICE_ARCH =
            FEATURES.register("aura_alpine_zephyr_ice_arch",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.ZephyrIceArchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_UPDRAFT_WIND_VENT =
            FEATURES.register("aura_alpine_updraft_wind_vent",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.UpdraftWindVentFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_AEGIS_BISMUTH_OUTCROP =
            FEATURES.register("aura_alpine_aegis_bismuth_outcrop",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.AegisBismuthOutcropFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_MELTWATER_SKY_TARN =
            FEATURES.register("aura_alpine_meltwater_sky_tarn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.MeltwaterSkyTarnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_FALLEN_WHISPER_ASH =
            FEATURES.register("aura_alpine_fallen_whisper_ash",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.FallenWhisperAshFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_SHIELDING_BRAMBLE_TALUS =
            FEATURES.register("aura_alpine_shielding_bramble_talus",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.ShieldingBrambleTalusFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_DRY_STONE_WIND_CAIRN =
            FEATURES.register("aura_alpine_dry_stone_wind_cairn",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.DryStoneWindCairnFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> AURA_ALPINE_ZEPHYR_FLORA_MOSAIC =
            FEATURES.register("aura_alpine_zephyr_flora_mosaic",
                    () -> new ddraig.net.entropica.worldgen.feature.biome35.ZephyrFloraMosaicFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {}

    public static void register() {
        FEATURES.register();
    }
}
