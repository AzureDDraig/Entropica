package ddraig.net.entropica.registry;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.worldgen.structure.AegisShieldingMonolithPiece;
import ddraig.net.entropica.worldgen.structure.AegisShieldingMonolithStructure;
import ddraig.net.entropica.worldgen.structure.AmberWillowBathhousePiece;
import ddraig.net.entropica.worldgen.structure.AmberWillowBathhouseStructure;
import ddraig.net.entropica.worldgen.structure.AuroralVaporObservatoryPiece;
import ddraig.net.entropica.worldgen.structure.AuroralVaporObservatoryStructure;
import ddraig.net.entropica.worldgen.structure.AuroralWellspringPiece;
import ddraig.net.entropica.worldgen.structure.AuroralWellspringStructure;
import ddraig.net.entropica.worldgen.structure.CloudCrestAuraPavilionPiece;
import ddraig.net.entropica.worldgen.structure.CloudCrestAuraPavilionStructure;
import ddraig.net.entropica.worldgen.structure.CrimsonTideSanctumPiece;
import ddraig.net.entropica.worldgen.structure.CrimsonTideSanctumStructure;
import ddraig.net.entropica.worldgen.structure.EclipseFjordSanctumPiece;
import ddraig.net.entropica.worldgen.structure.EclipseFjordSanctumStructure;
import ddraig.net.entropica.worldgen.structure.FataMorganaSanctuaryPiece;
import ddraig.net.entropica.worldgen.structure.FataMorganaSanctuaryStructure;
import ddraig.net.entropica.worldgen.structure.FrostTombPiece;
import ddraig.net.entropica.worldgen.structure.FrostTombStructure;
import ddraig.net.entropica.worldgen.structure.FrostVeiledRunicSpirePiece;
import ddraig.net.entropica.worldgen.structure.FrostVeiledRunicSpireStructure;
import ddraig.net.entropica.worldgen.structure.FulguriteCryoRelayPiece;
import ddraig.net.entropica.worldgen.structure.FulguriteCryoRelayStructure;
import ddraig.net.entropica.worldgen.structure.GeothermalVaporousGrottoPiece;
import ddraig.net.entropica.worldgen.structure.GeothermalVaporousGrottoStructure;
import ddraig.net.entropica.worldgen.structure.GlazedMycelialConservatoryPiece;
import ddraig.net.entropica.worldgen.structure.GlazedMycelialConservatoryStructure;
import ddraig.net.entropica.worldgen.structure.IceboundBlightWreckPiece;
import ddraig.net.entropica.worldgen.structure.IceboundBlightWreckStructure;
import ddraig.net.entropica.worldgen.structure.NullFringeRiftBastionPiece;
import ddraig.net.entropica.worldgen.structure.NullFringeRiftBastionStructure;
import ddraig.net.entropica.worldgen.structure.RadiantSpringPavilionPiece;
import ddraig.net.entropica.worldgen.structure.RadiantSpringPavilionStructure;
import ddraig.net.entropica.worldgen.structure.SiltBoundBergWatchPylonPiece;
import ddraig.net.entropica.worldgen.structure.SiltBoundBergWatchPylonStructure;
import ddraig.net.entropica.worldgen.structure.StardustSkerryOrreryPiece;
import ddraig.net.entropica.worldgen.structure.StardustSkerryOrreryStructure;
import ddraig.net.entropica.worldgen.structure.biome19.SilverPineRangerLodgePiece;
import ddraig.net.entropica.worldgen.structure.biome19.SilverPineRangerLodgeStructure;
import ddraig.net.entropica.worldgen.structure.biome20.AegisScreeRedoubtPiece;
import ddraig.net.entropica.worldgen.structure.biome20.AegisScreeRedoubtStructure;
import ddraig.net.entropica.worldgen.structure.biome21.EclipseRidgeBastionPiece;
import ddraig.net.entropica.worldgen.structure.biome21.EclipseRidgeBastionStructure;
import ddraig.net.entropica.worldgen.structure.biome22.VaporVeilPavilionPiece;
import ddraig.net.entropica.worldgen.structure.biome22.VaporVeilPavilionStructure;
import ddraig.net.entropica.worldgen.structure.biome23.BorealPeatShielingPiece;
import ddraig.net.entropica.worldgen.structure.biome23.BorealPeatShielingStructure;
import ddraig.net.entropica.worldgen.structure.biome24.GalvanicFaradayRelayPiece;
import ddraig.net.entropica.worldgen.structure.biome24.GalvanicFaradayRelayStructure;
import ddraig.net.entropica.worldgen.structure.biome25.FrostBarrowCatacombsPiece;
import ddraig.net.entropica.worldgen.structure.biome25.FrostBarrowCatacombsStructure;
import ddraig.net.entropica.worldgen.structure.biome26.VoidRiftVaultsPiece;
import ddraig.net.entropica.worldgen.structure.biome26.VoidRiftVaultsStructure;
import ddraig.net.entropica.worldgen.structure.biome27.CliffsideAureateMonasteryPiece;
import ddraig.net.entropica.worldgen.structure.biome27.CliffsideAureateMonasteryStructure;
import ddraig.net.entropica.worldgen.structure.biome27.GildedAegisSolariumPiece;
import ddraig.net.entropica.worldgen.structure.biome27.GildedAegisSolariumStructure;
import ddraig.net.entropica.worldgen.structure.biome27.GoldenBastionVaultsPiece;
import ddraig.net.entropica.worldgen.structure.biome27.GoldenBastionVaultsStructure;
import ddraig.net.entropica.worldgen.structure.biome27.SunWellMegalithRingPiece;
import ddraig.net.entropica.worldgen.structure.biome27.SunWellMegalithRingStructure;
import ddraig.net.entropica.worldgen.structure.biome28.CantileveredGaleWatchAeriePiece;
import ddraig.net.entropica.worldgen.structure.biome28.CantileveredGaleWatchAerieStructure;
import ddraig.net.entropica.worldgen.structure.biome28.FulguriteConductorRingPiece;
import ddraig.net.entropica.worldgen.structure.biome28.FulguriteConductorRingStructure;
import ddraig.net.entropica.worldgen.structure.biome28.FulguriteLightningCisternPiece;
import ddraig.net.entropica.worldgen.structure.biome28.FulguriteLightningCisternStructure;
import ddraig.net.entropica.worldgen.structure.biome28.StormCrestWindbreakBastionPiece;
import ddraig.net.entropica.worldgen.structure.biome28.StormCrestWindbreakBastionStructure;
import ddraig.net.entropica.worldgen.structure.biome29.CliffsideCanopySporeWalkPiece;
import ddraig.net.entropica.worldgen.structure.biome29.CliffsideCanopySporeWalkStructure;
import ddraig.net.entropica.worldgen.structure.biome29.HollowGlazeCapSanctuaryPiece;
import ddraig.net.entropica.worldgen.structure.biome29.HollowGlazeCapSanctuaryStructure;
import ddraig.net.entropica.worldgen.structure.biome29.MycologistTimberLonghousePiece;
import ddraig.net.entropica.worldgen.structure.biome29.MycologistTimberLonghouseStructure;
import ddraig.net.entropica.worldgen.structure.biome29.SunkenMycelialRootCellarPiece;
import ddraig.net.entropica.worldgen.structure.biome29.SunkenMycelialRootCellarStructure;
import ddraig.net.entropica.worldgen.structure.biome30.SummitHeliostatLookoutPiece;
import ddraig.net.entropica.worldgen.structure.biome30.SummitHeliostatLookoutStructure;
import ddraig.net.entropica.worldgen.structure.biome30.SunkenQuartzVaultPiece;
import ddraig.net.entropica.worldgen.structure.biome30.SunkenQuartzVaultStructure;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.storage.loot.LootTable;

public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Entropica.MODID, Registries.STRUCTURE_TYPE);

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Entropica.MODID, Registries.STRUCTURE_PIECE);

    public static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSORS =
            DeferredRegister.create(Entropica.MODID, Registries.STRUCTURE_PROCESSOR);

    public static final ResourceKey<Structure> FROST_VEILED_GLACIAL_RUNIC_SPIRE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frost_veiled_glacial_runic_spire"));

    public static final ResourceKey<LootTable> STRUCTURE_1_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/structure_1"));

    public static final ResourceKey<LootTable> STRUCTURE_1_FJORD_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/structure_1_fjord"));

    public static final RegistrySupplier<StructureType<FrostVeiledRunicSpireStructure>> FROST_VEILED_GLACIAL_RUNIC_SPIRE =
            STRUCTURE_TYPES.register("frost_veiled_glacial_runic_spire",
                    () -> () -> FrostVeiledRunicSpireStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> FROST_VEILED_GLACIAL_RUNIC_SPIRE_PIECE =
            STRUCTURE_PIECES.register("frost_veiled_glacial_runic_spire_piece",
                    () -> FrostVeiledRunicSpirePiece::new);

    public static final ResourceKey<Structure> AEGIS_SHIELDING_MONOLITH_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_shielding_monolith"));

    public static final ResourceKey<LootTable> STRUCTURE_2_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/structure_2"));

    public static final RegistrySupplier<StructureType<AegisShieldingMonolithStructure>> AEGIS_SHIELDING_MONOLITH =
            STRUCTURE_TYPES.register("aegis_shielding_monolith",
                    () -> () -> AegisShieldingMonolithStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> AEGIS_SHIELDING_MONOLITH_PIECE =
            STRUCTURE_PIECES.register("aegis_shielding_monolith_piece",
                    () -> AegisShieldingMonolithPiece::new);

    public static final ResourceKey<Structure> AURORAL_WELLSPRING_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "auroral_wellspring"));

    public static final ResourceKey<LootTable> STRUCTURE_3_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/structure_3"));

    public static final RegistrySupplier<StructureType<AuroralWellspringStructure>> AURORAL_WELLSPRING =
            STRUCTURE_TYPES.register("auroral_wellspring",
                    () -> () -> AuroralWellspringStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> AURORAL_WELLSPRING_PIECE =
            STRUCTURE_PIECES.register("auroral_wellspring_piece",
                    () -> AuroralWellspringPiece::new);

    public static final ResourceKey<Structure> GEOTHERMAL_VAPOROUS_GROTTO_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "geothermal_vaporous_grotto"));

    public static final ResourceKey<LootTable> STRUCTURE_4_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/structure_4"));

    public static final RegistrySupplier<StructureType<GeothermalVaporousGrottoStructure>> GEOTHERMAL_VAPOROUS_GROTTO =
            STRUCTURE_TYPES.register("geothermal_vaporous_grotto",
                    () -> () -> GeothermalVaporousGrottoStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> GEOTHERMAL_VAPOROUS_GROTTO_PIECE =
            STRUCTURE_PIECES.register("geothermal_vaporous_grotto_piece",
                    () -> GeothermalVaporousGrottoPiece::new);

    public static final ResourceKey<Structure> ICEBOUND_BLIGHT_WRECK_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "icebound_blight_wreck"));

    public static final ResourceKey<LootTable> ICEBOUND_BLIGHT_WRECK_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/icebound_blight_wreck"));

    public static final RegistrySupplier<StructureType<IceboundBlightWreckStructure>> ICEBOUND_BLIGHT_WRECK =
            STRUCTURE_TYPES.register("icebound_blight_wreck",
                    () -> () -> IceboundBlightWreckStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> ICEBOUND_BLIGHT_WRECK_PIECE =
            STRUCTURE_PIECES.register("icebound_blight_wreck_piece",
                    () -> IceboundBlightWreckPiece::new);

    public static final ResourceKey<Structure> ECLIPSE_FJORD_SANCTUM_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_fjord_sanctum"));

    public static final ResourceKey<LootTable> ECLIPSE_FJORD_SANCTUM_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/eclipse_fjord_sanctum"));

    public static final RegistrySupplier<StructureType<EclipseFjordSanctumStructure>> ECLIPSE_FJORD_SANCTUM =
            STRUCTURE_TYPES.register("eclipse_fjord_sanctum",
                    () -> () -> EclipseFjordSanctumStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> ECLIPSE_FJORD_SANCTUM_PIECE =
            STRUCTURE_PIECES.register("eclipse_fjord_sanctum_piece",
                    () -> EclipseFjordSanctumPiece::new);

    public static final ResourceKey<Structure> FULGURITE_CRYO_RELAY_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_cryo_relay"));

    public static final ResourceKey<LootTable> FULGURITE_CRYO_RELAY_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/fulgurite_cryo_relay"));

    public static final RegistrySupplier<StructureType<FulguriteCryoRelayStructure>> FULGURITE_CRYO_RELAY =
            STRUCTURE_TYPES.register("fulgurite_cryo_relay",
                    () -> () -> FulguriteCryoRelayStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> FULGURITE_CRYO_RELAY_PIECE =
            STRUCTURE_PIECES.register("fulgurite_cryo_relay_piece",
                    () -> FulguriteCryoRelayPiece::new);

    public static final ResourceKey<Structure> FROST_TOMB_OF_THE_AEGIS_WARDENS_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frost_tomb_of_the_aegis_wardens"));

    public static final ResourceKey<LootTable> STRUCTURE_5_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/structure_5"));

    public static final RegistrySupplier<StructureType<FrostTombStructure>> FROST_TOMB_OF_THE_AEGIS_WARDENS =
            STRUCTURE_TYPES.register("frost_tomb_of_the_aegis_wardens",
                    () -> () -> FrostTombStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> FROST_TOMB_OF_THE_AEGIS_WARDENS_PIECE =
            STRUCTURE_PIECES.register("frost_tomb_of_the_aegis_wardens_piece",
                    () -> FrostTombPiece::new);

    public static final ResourceKey<Structure> NULL_FRINGE_RIFT_BASTION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "null_fringe_rift_bastion"));

    public static final ResourceKey<LootTable> NULL_FRINGE_RIFT_BASTION_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/null_fringe_rift_bastion"));

    public static final RegistrySupplier<StructureType<NullFringeRiftBastionStructure>> NULL_FRINGE_RIFT_BASTION =
            STRUCTURE_TYPES.register("null_fringe_rift_bastion",
                    () -> () -> NullFringeRiftBastionStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> NULL_FRINGE_RIFT_BASTION_PIECE =
            STRUCTURE_PIECES.register("null_fringe_rift_bastion_piece",
                    () -> NullFringeRiftBastionPiece::new);

    public static final ResourceKey<Structure> RADIANT_SPRING_PAVILION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "radiant_spring_pavilion"));

    public static final ResourceKey<LootTable> RADIANT_SPRING_PAVILION_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/radiant_spring_pavilion"));

    public static final RegistrySupplier<StructureType<RadiantSpringPavilionStructure>> RADIANT_SPRING_PAVILION =
            STRUCTURE_TYPES.register("radiant_spring_pavilion",
                    () -> () -> RadiantSpringPavilionStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> RADIANT_SPRING_PAVILION_PIECE =
            STRUCTURE_PIECES.register("radiant_spring_pavilion_piece",
                    () -> RadiantSpringPavilionPiece::new);

    public static final ResourceKey<Structure> AURORAL_VAPOR_OBSERVATORY_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "auroral_vapor_observatory"));

    public static final ResourceKey<LootTable> STRUCTURE_6_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/structure_6"));

    public static final RegistrySupplier<StructureType<AuroralVaporObservatoryStructure>> AURORAL_VAPOR_OBSERVATORY =
            STRUCTURE_TYPES.register("auroral_vapor_observatory",
                    () -> () -> AuroralVaporObservatoryStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> AURORAL_VAPOR_OBSERVATORY_PIECE =
            STRUCTURE_PIECES.register("auroral_vapor_observatory_piece",
                    () -> AuroralVaporObservatoryPiece::new);

    public static final ResourceKey<Structure> GLAZED_MYCELIAL_CONSERVATORY_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "glazed_mycelial_conservatory"));

    public static final ResourceKey<LootTable> GLAZED_MYCELIAL_CONSERVATORY_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/glazed_mycelial_conservatory"));

    public static final RegistrySupplier<StructureType<GlazedMycelialConservatoryStructure>> GLAZED_MYCELIAL_CONSERVATORY =
            STRUCTURE_TYPES.register("glazed_mycelial_conservatory",
                    () -> () -> GlazedMycelialConservatoryStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> GLAZED_MYCELIAL_CONSERVATORY_PIECE =
            STRUCTURE_PIECES.register("glazed_mycelial_conservatory_piece",
                    () -> GlazedMycelialConservatoryPiece::new);

    public static final ResourceKey<Structure> FATA_MORGANA_SANCTUARY_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fata_morgana_sanctuary"));

    public static final ResourceKey<LootTable> FATA_MORGANA_SANCTUARY_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/fata_morgana_sanctuary"));

    public static final RegistrySupplier<StructureType<FataMorganaSanctuaryStructure>> FATA_MORGANA_SANCTUARY =
            STRUCTURE_TYPES.register("fata_morgana_sanctuary",
                    () -> () -> FataMorganaSanctuaryStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> FATA_MORGANA_SANCTUARY_PIECE =
            STRUCTURE_PIECES.register("fata_morgana_sanctuary_piece",
                    () -> FataMorganaSanctuaryPiece::new);

    public static final ResourceKey<Structure> AMBER_WILLOW_BATHHOUSE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_willow_bathhouse"));

    public static final ResourceKey<LootTable> AMBER_WILLOW_BATHHOUSE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/amber_willow_bathhouse"));

    public static final RegistrySupplier<StructureType<AmberWillowBathhouseStructure>> AMBER_WILLOW_BATHHOUSE =
            STRUCTURE_TYPES.register("amber_willow_bathhouse",
                    () -> () -> AmberWillowBathhouseStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> AMBER_WILLOW_BATHHOUSE_PIECE =
            STRUCTURE_PIECES.register("amber_willow_bathhouse_piece",
                    () -> AmberWillowBathhousePiece::new);

    public static final ResourceKey<Structure> SILT_BOUND_BERG_WATCH_PYLON_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silt_bound_berg_watch_pylon"));

    public static final ResourceKey<LootTable> SILT_BOUND_BERG_WATCH_PYLON_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/silt_bound_berg_watch_pylon"));

    public static final RegistrySupplier<StructureType<SiltBoundBergWatchPylonStructure>> SILT_BOUND_BERG_WATCH_PYLON =
            STRUCTURE_TYPES.register("silt_bound_berg_watch_pylon",
                    () -> () -> SiltBoundBergWatchPylonStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SILT_BOUND_BERG_WATCH_PYLON_PIECE =
            STRUCTURE_PIECES.register("sbbwp",
                    () -> SiltBoundBergWatchPylonPiece::new);

    public static final ResourceKey<Structure> CRIMSON_TIDE_SANCTUM_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crimson_tide_sanctum"));

    public static final ResourceKey<LootTable> CRIMSON_TIDE_SANCTUM_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/crimson_tide_sanctum"));

    public static final RegistrySupplier<StructureType<CrimsonTideSanctumStructure>> CRIMSON_TIDE_SANCTUM =
            STRUCTURE_TYPES.register("crimson_tide_sanctum",
                    () -> () -> CrimsonTideSanctumStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> CRIMSON_TIDE_SANCTUM_PIECE =
            STRUCTURE_PIECES.register("crimson_tide_sanctum_piece",
                    () -> CrimsonTideSanctumPiece::new);

    public static final ResourceKey<Structure> STARDUST_SKERRY_ORRERY_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "stardust_skerry_orrery"));

    public static final ResourceKey<LootTable> STARDUST_SKERRY_ORRERY_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/stardust_skerry_orrery"));

    public static final RegistrySupplier<StructureType<StardustSkerryOrreryStructure>> STARDUST_SKERRY_ORRERY =
            STRUCTURE_TYPES.register("stardust_skerry_orrery",
                    () -> () -> StardustSkerryOrreryStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> STARDUST_SKERRY_ORRERY_PIECE =
            STRUCTURE_PIECES.register("stardust_skerry_orrery_piece",
                    () -> StardustSkerryOrreryPiece::new);

    public static final ResourceKey<Structure> CLOUD_CREST_AURA_PAVILION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cloud_crest_aura_pavilion"));

    public static final ResourceKey<LootTable> CLOUD_CREST_AURA_PAVILION_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/cloud_crest_aura_pavilion"));

    public static final RegistrySupplier<StructureType<CloudCrestAuraPavilionStructure>> CLOUD_CREST_AURA_PAVILION =
            STRUCTURE_TYPES.register("cloud_crest_aura_pavilion",
                    () -> () -> CloudCrestAuraPavilionStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> CLOUD_CREST_AURA_PAVILION_PIECE =
            STRUCTURE_PIECES.register("cloud_crest_aura_pavilion_piece",
                    () -> CloudCrestAuraPavilionPiece::new);

    public static final ResourceKey<Structure> SILVER_PINE_RANGER_LODGE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_ranger_lodge"));

    public static final ResourceKey<LootTable> SILVER_PINE_RANGER_LODGE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/silver_pine_ranger_lodge"));

    public static final RegistrySupplier<StructureType<SilverPineRangerLodgeStructure>> SILVER_PINE_RANGER_LODGE =
            STRUCTURE_TYPES.register("silver_pine_ranger_lodge",
                    () -> () -> SilverPineRangerLodgeStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SILVER_PINE_RANGER_LODGE_PIECE =
            STRUCTURE_PIECES.register("silver_pine_ranger_lodge_piece",
                    () -> SilverPineRangerLodgePiece::new);

    public static final ResourceKey<Structure> AEGIS_SCREE_REDOUBT_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_scree_redoubt"));

    public static final ResourceKey<LootTable> AEGIS_SCREE_REDOUBT_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/aegis_scree_redoubt"));

    public static final RegistrySupplier<StructureType<AegisScreeRedoubtStructure>> AEGIS_SCREE_REDOUBT =
            STRUCTURE_TYPES.register("aegis_scree_redoubt",
                    () -> () -> AegisScreeRedoubtStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> AEGIS_SCREE_REDOUBT_PIECE =
            STRUCTURE_PIECES.register("aegis_scree_redoubt_piece",
                    () -> AegisScreeRedoubtPiece::new);

    public static final ResourceKey<Structure> ECLIPSE_RIDGE_BASTION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_ridge_bastion"));

    public static final ResourceKey<LootTable> ECLIPSE_RIDGE_BASTION_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/eclipse_ridge_bastion"));

    public static final RegistrySupplier<StructureType<EclipseRidgeBastionStructure>> ECLIPSE_RIDGE_BASTION =
            STRUCTURE_TYPES.register("eclipse_ridge_bastion",
                    () -> () -> EclipseRidgeBastionStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> ECLIPSE_RIDGE_BASTION_PIECE =
            STRUCTURE_PIECES.register("eclipse_ridge_bastion_piece",
                    () -> EclipseRidgeBastionPiece::new);

    public static final ResourceKey<Structure> VAPOR_VEIL_PAVILION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_veil_pavilion"));

    public static final ResourceKey<LootTable> VAPOR_VEIL_PAVILION_CACHE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/vapor_veil_pavilion_cache"));

    public static final ResourceKey<LootTable> VAPOR_VEIL_PAVILION_CHEST_LOOT =
            VAPOR_VEIL_PAVILION_CACHE_CHEST_LOOT;

    public static final RegistrySupplier<StructureType<VaporVeilPavilionStructure>> VAPOR_VEIL_PAVILION =
            STRUCTURE_TYPES.register("vapor_veil_pavilion",
                    () -> () -> VaporVeilPavilionStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> VAPOR_VEIL_PAVILION_PIECE =
            STRUCTURE_PIECES.register("vapor_veil_pavilion_piece",
                    () -> VaporVeilPavilionPiece::new);

    public static final ResourceKey<Structure> BOREAL_PEAT_SHIELING_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_peat_shieling"));

    public static final ResourceKey<LootTable> BOREAL_PEAT_SHIELING_CACHE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/boreal_peat_shieling_cache"));

    public static final ResourceKey<LootTable> BOREAL_PEAT_SHIELING_CHEST_LOOT =
            BOREAL_PEAT_SHIELING_CACHE_CHEST_LOOT;

    public static final RegistrySupplier<StructureType<BorealPeatShielingStructure>> BOREAL_PEAT_SHIELING =
            STRUCTURE_TYPES.register("boreal_peat_shieling",
                    () -> () -> BorealPeatShielingStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> BOREAL_PEAT_SHIELING_PIECE =
            STRUCTURE_PIECES.register("boreal_peat_shieling_piece",
                    () -> BorealPeatShielingPiece::new);

    public static final ResourceKey<Structure> GALVANIC_FARADAY_RELAY_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "galvanic_faraday_relay"));

    public static final ResourceKey<LootTable> GALVANIC_FARADAY_RELAY_CACHE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/galvanic_faraday_relay_cache"));

    public static final ResourceKey<LootTable> GALVANIC_FARADAY_RELAY_CHEST_LOOT =
            GALVANIC_FARADAY_RELAY_CACHE_CHEST_LOOT;

    public static final RegistrySupplier<StructureType<GalvanicFaradayRelayStructure>> GALVANIC_FARADAY_RELAY =
            STRUCTURE_TYPES.register("galvanic_faraday_relay",
                    () -> () -> GalvanicFaradayRelayStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> GALVANIC_FARADAY_RELAY_PIECE =
            STRUCTURE_PIECES.register("galvanic_faraday_relay_piece",
                    () -> GalvanicFaradayRelayPiece::new);

    public static final ResourceKey<Structure> FROST_BARROW_CATACOMBS_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "frost_barrow_catacombs"));

    public static final ResourceKey<LootTable> FROST_BARROW_CATACOMBS_CRYPT_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/frost_barrow_catacombs_crypt"));

    public static final ResourceKey<LootTable> FROST_BARROW_CATACOMBS_SANCTUM_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/frost_barrow_catacombs_sanctum"));

    public static final RegistrySupplier<StructureType<FrostBarrowCatacombsStructure>> FROST_BARROW_CATACOMBS =
            STRUCTURE_TYPES.register("frost_barrow_catacombs",
                    () -> () -> FrostBarrowCatacombsStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> FROST_BARROW_CATACOMBS_PIECE =
            STRUCTURE_PIECES.register("frost_barrow_catacombs_piece",
                    () -> FrostBarrowCatacombsPiece::new);

    public static final ResourceKey<Structure> VOID_RIFT_VAULTS_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_rift_vaults"));

    public static final ResourceKey<LootTable> VOID_RIFT_VAULTS_CACHE_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/void_rift_vaults_cache"));

    public static final ResourceKey<LootTable> VOID_RIFT_VAULTS_SANCTUM_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/void_rift_vaults_sanctum"));

    public static final RegistrySupplier<StructureType<VoidRiftVaultsStructure>> VOID_RIFT_VAULTS =
            STRUCTURE_TYPES.register("void_rift_vaults",
                    () -> () -> VoidRiftVaultsStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> VOID_RIFT_VAULTS_PIECE =
            STRUCTURE_PIECES.register("void_rift_vaults_piece",
                    () -> VoidRiftVaultsPiece::new);

    public static final ResourceKey<Structure> GILDED_AEGIS_SOLARIUM_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "gilded_aegis_solarium"));

    public static final ResourceKey<LootTable> GILDED_AEGIS_SOLARIUM_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/gilded_aegis_solarium"));

    public static final RegistrySupplier<StructureType<GildedAegisSolariumStructure>> GILDED_AEGIS_SOLARIUM =
            STRUCTURE_TYPES.register("gilded_aegis_solarium",
                    () -> () -> GildedAegisSolariumStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> GILDED_AEGIS_SOLARIUM_PIECE =
            STRUCTURE_PIECES.register("gilded_aegis_solarium_piece",
                    () -> GildedAegisSolariumPiece::new);

    public static final ResourceKey<Structure> GOLDEN_BASTION_VAULTS_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "golden_bastion_vaults"));

    public static final ResourceKey<LootTable> GOLDEN_BASTION_CACHE_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/golden_bastion_cache"));

    public static final ResourceKey<LootTable> GOLDEN_BASTION_TREASURY_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/golden_bastion_treasury"));

    public static final RegistrySupplier<StructureType<GoldenBastionVaultsStructure>> GOLDEN_BASTION_VAULTS =
            STRUCTURE_TYPES.register("golden_bastion_vaults",
                    () -> () -> GoldenBastionVaultsStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> GOLDEN_BASTION_VAULTS_PIECE =
            STRUCTURE_PIECES.register("golden_bastion_vaults_piece",
                    () -> GoldenBastionVaultsPiece::new);

    public static final ResourceKey<Structure> CLIFFSIDE_AUREATE_MONASTERY_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cliffside_aureate_monastery"));

    public static final ResourceKey<LootTable> CLIFFSIDE_AUREATE_MONASTERY_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/cliffside_aureate_monastery"));

    public static final RegistrySupplier<StructureType<CliffsideAureateMonasteryStructure>> CLIFFSIDE_AUREATE_MONASTERY =
            STRUCTURE_TYPES.register("cliffside_aureate_monastery",
                    () -> () -> CliffsideAureateMonasteryStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> CLIFFSIDE_AUREATE_MONASTERY_PIECE =
            STRUCTURE_PIECES.register("cliffside_aureate_monastery_piece",
                    () -> CliffsideAureateMonasteryPiece::new);

    public static final ResourceKey<Structure> SUN_WELL_MEGALITH_RING_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sun_well_megalith_ring"));

    public static final ResourceKey<LootTable> SUN_WELL_MEGALITH_RING_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sun_well_megalith_ring"));

    public static final RegistrySupplier<StructureType<SunWellMegalithRingStructure>> SUN_WELL_MEGALITH_RING =
            STRUCTURE_TYPES.register("sun_well_megalith_ring",
                    () -> () -> SunWellMegalithRingStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SUN_WELL_MEGALITH_RING_PIECE =
            STRUCTURE_PIECES.register("sun_well_megalith_ring_piece",
                    () -> SunWellMegalithRingPiece::new);

    // ==========================================
    // BIOME 28: 3.28 STORM-SWEPT RIDGES (4 LANDMARK STRUCTURES)
    // ==========================================
    public static final ResourceKey<Structure> STORM_CREST_WINDBREAK_BASTION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_crest_windbreak_bastion"));

    public static final ResourceKey<LootTable> STORM_CREST_WINDBREAK_BASTION_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/storm_crest_windbreak_bastion"));

    public static final RegistrySupplier<StructureType<StormCrestWindbreakBastionStructure>> STORM_CREST_WINDBREAK_BASTION =
            STRUCTURE_TYPES.register("storm_crest_windbreak_bastion",
                    () -> () -> StormCrestWindbreakBastionStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> STORM_CREST_WINDBREAK_BASTION_PIECE =
            STRUCTURE_PIECES.register("storm_crest_windbreak_bastion_piece",
                    () -> StormCrestWindbreakBastionPiece::new);

    public static final ResourceKey<Structure> FULGURITE_LIGHTNING_CISTERN_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_lightning_cistern"));

    public static final ResourceKey<LootTable> FULGURITE_LIGHTNING_CISTERN_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/fulgurite_lightning_cistern"));

    public static final RegistrySupplier<StructureType<FulguriteLightningCisternStructure>> FULGURITE_LIGHTNING_CISTERN =
            STRUCTURE_TYPES.register("fulgurite_lightning_cistern",
                    () -> () -> FulguriteLightningCisternStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> FULGURITE_LIGHTNING_CISTERN_PIECE =
            STRUCTURE_PIECES.register("fulgurite_lightning_cistern_piece",
                    () -> FulguriteLightningCisternPiece::new);

    public static final ResourceKey<Structure> CANTILEVERED_GALE_WATCH_AERIE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cantilevered_gale_watch_aerie"));

    public static final ResourceKey<LootTable> CANTILEVERED_GALE_WATCH_AERIE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/cantilevered_gale_watch_aerie"));

    public static final RegistrySupplier<StructureType<CantileveredGaleWatchAerieStructure>> CANTILEVERED_GALE_WATCH_AERIE =
            STRUCTURE_TYPES.register("cantilevered_gale_watch_aerie",
                    () -> () -> CantileveredGaleWatchAerieStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> CANTILEVERED_GALE_WATCH_AERIE_PIECE =
            STRUCTURE_PIECES.register("cantilevered_gale_watch_aerie_piece",
                    () -> CantileveredGaleWatchAeriePiece::new);

    public static final ResourceKey<Structure> FULGURITE_CONDUCTOR_RING_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_conductor_ring"));

    public static final ResourceKey<LootTable> FULGURITE_CONDUCTOR_RING_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/fulgurite_conductor_ring"));

    public static final RegistrySupplier<StructureType<FulguriteConductorRingStructure>> FULGURITE_CONDUCTOR_RING =
            STRUCTURE_TYPES.register("fulgurite_conductor_ring",
                    () -> () -> FulguriteConductorRingStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> FULGURITE_CONDUCTOR_RING_PIECE =
            STRUCTURE_PIECES.register("fulgurite_conductor_ring_piece",
                    () -> FulguriteConductorRingPiece::new);

    // ==========================================
    // BIOME 29: 3.29 SPORE-WOOD ALPINE STRUCTURES
    // ==========================================
    public static final ResourceKey<Structure> MYCOLOGIST_TIMBER_LONGHOUSE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mycologist_timber_longhouse"));

    public static final ResourceKey<LootTable> MYCOLOGIST_TIMBER_LONGHOUSE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/mycologist_timber_longhouse"));

    public static final RegistrySupplier<StructureType<MycologistTimberLonghouseStructure>> MYCOLOGIST_TIMBER_LONGHOUSE =
            STRUCTURE_TYPES.register("mycologist_timber_longhouse",
                    () -> () -> MycologistTimberLonghouseStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> MYCOLOGIST_TIMBER_LONGHOUSE_PIECE =
            STRUCTURE_PIECES.register("mycologist_timber_longhouse_piece",
                    () -> MycologistTimberLonghousePiece::new);

    public static final ResourceKey<Structure> HOLLOW_GLAZE_CAP_SANCTUARY_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "hollow_glaze_cap_sanctuary"));

    public static final ResourceKey<LootTable> HOLLOW_GLAZE_CAP_SANCTUARY_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/hollow_glaze_cap_sanctuary"));

    public static final RegistrySupplier<StructureType<HollowGlazeCapSanctuaryStructure>> HOLLOW_GLAZE_CAP_SANCTUARY =
            STRUCTURE_TYPES.register("hollow_glaze_cap_sanctuary",
                    () -> () -> HollowGlazeCapSanctuaryStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> HOLLOW_GLAZE_CAP_SANCTUARY_PIECE =
            STRUCTURE_PIECES.register("hollow_glaze_cap_sanctuary_piece",
                    () -> HollowGlazeCapSanctuaryPiece::new);

    public static final ResourceKey<Structure> CLIFFSIDE_CANOPY_SPORE_WALK_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cliffside_canopy_spore_walk"));

    public static final ResourceKey<LootTable> CLIFFSIDE_CANOPY_SPORE_WALK_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/cliffside_canopy_spore_walk"));

    public static final RegistrySupplier<StructureType<CliffsideCanopySporeWalkStructure>> CLIFFSIDE_CANOPY_SPORE_WALK =
            STRUCTURE_TYPES.register("cliffside_canopy_spore_walk",
                    () -> () -> CliffsideCanopySporeWalkStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> CLIFFSIDE_CANOPY_SPORE_WALK_PIECE =
            STRUCTURE_PIECES.register("cliffside_canopy_spore_walk_piece",
                    () -> CliffsideCanopySporeWalkPiece::new);

    public static final ResourceKey<Structure> SUNKEN_MYCELIAL_ROOT_CELLAR_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_mycelial_root_cellar"));

    public static final ResourceKey<LootTable> SUNKEN_MYCELIAL_ROOT_CELLAR_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_mycelial_root_cellar"));

    public static final RegistrySupplier<StructureType<SunkenMycelialRootCellarStructure>> SUNKEN_MYCELIAL_ROOT_CELLAR =
            STRUCTURE_TYPES.register("sunken_mycelial_root_cellar",
                    () -> () -> SunkenMycelialRootCellarStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SUNKEN_MYCELIAL_ROOT_CELLAR_PIECE =
            STRUCTURE_PIECES.register("sunken_mycelial_root_cellar_piece",
                    () -> SunkenMycelialRootCellarPiece::new);

    public static final ResourceKey<Structure> SUMMIT_HELIOSTAT_LOOKOUT_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "summit_heliostat_lookout"));

    public static final ResourceKey<LootTable> SUMMIT_HELIOSTAT_LOOKOUT_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/summit_heliostat_lookout"));

    public static final RegistrySupplier<StructureType<SummitHeliostatLookoutStructure>> SUMMIT_HELIOSTAT_LOOKOUT =
            STRUCTURE_TYPES.register("summit_heliostat_lookout",
                    () -> () -> SummitHeliostatLookoutStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SUMMIT_HELIOSTAT_LOOKOUT_PIECE =
            STRUCTURE_PIECES.register("summit_heliostat_lookout_piece",
                    () -> SummitHeliostatLookoutPiece::new);

    public static final ResourceKey<Structure> SUNKEN_QUARTZ_VAULT_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_quartz_vault"));

    public static final ResourceKey<LootTable> SUNKEN_QUARTZ_VAULT_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_quartz_vault"));

    public static final RegistrySupplier<StructureType<SunkenQuartzVaultStructure>> SUNKEN_QUARTZ_VAULT =
            STRUCTURE_TYPES.register("sunken_quartz_vault",
                    () -> () -> SunkenQuartzVaultStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SUNKEN_QUARTZ_VAULT_PIECE =
            STRUCTURE_PIECES.register("sunken_quartz_vault_piece",
                    () -> SunkenQuartzVaultPiece::new);

    // ==========================================
    // BIOME 31: 3.31 AMBER PINE-VALE APPROVED STRUCTURES (B & D ONLY)
    // ==========================================
    public static final ResourceKey<Structure> WARM_AMBER_SPRING_BATHHOUSE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "warm_amber_spring_bathhouse"));

    public static final ResourceKey<LootTable> WARM_AMBER_SPRING_BATHHOUSE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/warm_amber_spring_bathhouse"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome31.WarmAmberSpringBathhouseStructure>> WARM_AMBER_SPRING_BATHHOUSE =
            STRUCTURE_TYPES.register("warm_amber_spring_bathhouse",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome31.WarmAmberSpringBathhouseStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> WARM_AMBER_SPRING_BATHHOUSE_PIECE =
            STRUCTURE_PIECES.register("warm_amber_spring_bathhouse_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome31.WarmAmberSpringBathhousePiece::new);

    public static final ResourceKey<Structure> SUNKEN_FOSSIL_AMBER_VAULT_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_fossil_amber_vault"));

    public static final ResourceKey<LootTable> SUNKEN_FOSSIL_AMBER_VAULT_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_fossil_amber_vault"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome31.SunkenFossilAmberVaultStructure>> SUNKEN_FOSSIL_AMBER_VAULT =
            STRUCTURE_TYPES.register("sunken_fossil_amber_vault",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome31.SunkenFossilAmberVaultStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SUNKEN_FOSSIL_AMBER_VAULT_PIECE =
            STRUCTURE_PIECES.register("sunken_fossil_amber_vault_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome31.SunkenFossilAmberVaultPiece::new);

    // ==========================================
    // BIOME 32: 3.32 DUST-SCOURED ALPINE APPROVED STRUCTURES (ALL 4: A, B, C, D)
    // ==========================================
    public static final ResourceKey<Structure> LEEWARD_BRISTLECONE_SHELTER_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "leeward_bristlecone_shelter"));

    public static final ResourceKey<LootTable> LEEWARD_BRISTLECONE_SHELTER_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/leeward_bristlecone_shelter"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome32.LeewardBristleconeShelterStructure>> LEEWARD_BRISTLECONE_SHELTER =
            STRUCTURE_TYPES.register("leeward_bristlecone_shelter",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome32.LeewardBristleconeShelterStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> LEEWARD_BRISTLECONE_SHELTER_PIECE =
            STRUCTURE_PIECES.register("leeward_bristlecone_shelter_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome32.LeewardBristleconeShelterPiece::new);

    public static final ResourceKey<Structure> AEGIS_WIND_VANE_CISTERN_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_wind_vane_cistern"));

    public static final ResourceKey<LootTable> AEGIS_WIND_VANE_CISTERN_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/aegis_wind_vane_cistern"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome32.AegisWindVaneCisternStructure>> AEGIS_WIND_VANE_CISTERN =
            STRUCTURE_TYPES.register("aegis_wind_vane_cistern",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome32.AegisWindVaneCisternStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> AEGIS_WIND_VANE_CISTERN_PIECE =
            STRUCTURE_PIECES.register("aegis_wind_vane_cistern_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome32.AegisWindVaneCisternPiece::new);

    public static final ResourceKey<Structure> SCOURED_YARDANG_WATCH_POST_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "scoured_yardang_watch_post"));

    public static final ResourceKey<LootTable> SCOURED_YARDANG_WATCH_POST_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/scoured_yardang_watch_post"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome32.ScouredYardangWatchPostStructure>> SCOURED_YARDANG_WATCH_POST =
            STRUCTURE_TYPES.register("scoured_yardang_watch_post",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome32.ScouredYardangWatchPostStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SCOURED_YARDANG_WATCH_POST_PIECE =
            STRUCTURE_PIECES.register("scoured_yardang_watch_post_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome32.ScouredYardangWatchPostPiece::new);

    public static final ResourceKey<Structure> SUNKEN_LOESS_BUNKER_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_loess_bunker"));

    public static final ResourceKey<LootTable> SUNKEN_LOESS_BUNKER_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_loess_bunker"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome32.SunkenLoessBunkerStructure>> SUNKEN_LOESS_BUNKER =
            STRUCTURE_TYPES.register("sunken_loess_bunker",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome32.SunkenLoessBunkerStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SUNKEN_LOESS_BUNKER_PIECE =
            STRUCTURE_PIECES.register("sunken_loess_bunker_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome32.SunkenLoessBunkerPiece::new);

    // ==========================================
    // BIOME 33: 3.33 BLOOD-STONE RIDGES (3 APPROVED STRUCTURES: A, B, D — C SKIPPED)
    // ==========================================
    public static final ResourceKey<Structure> SANGUINE_PINE_WATCH_LODGE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sanguine_pine_watch_lodge"));

    public static final ResourceKey<LootTable> SANGUINE_PINE_WATCH_LODGE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sanguine_pine_watch_lodge"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome33.SanguinePineWatchLodgeStructure>> SANGUINE_PINE_WATCH_LODGE =
            STRUCTURE_TYPES.register("sanguine_pine_watch_lodge",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome33.SanguinePineWatchLodgeStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SANGUINE_PINE_WATCH_LODGE_PIECE =
            STRUCTURE_PIECES.register("sanguine_pine_watch_lodge_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome33.SanguinePineWatchLodgePiece::new);

    public static final ResourceKey<Structure> QUARTZ_AEGIS_CISTERN_TERRACE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "quartz_aegis_cistern_terrace"));

    public static final ResourceKey<LootTable> QUARTZ_AEGIS_CISTERN_TERRACE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/quartz_aegis_cistern_terrace"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome33.QuartzAegisCisternTerraceStructure>> QUARTZ_AEGIS_CISTERN_TERRACE =
            STRUCTURE_TYPES.register("quartz_aegis_cistern_terrace",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome33.QuartzAegisCisternTerraceStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> QUARTZ_AEGIS_CISTERN_TERRACE_PIECE =
            STRUCTURE_PIECES.register("quartz_aegis_cistern_terrace_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome33.QuartzAegisCisternTerracePiece::new);

    public static final ResourceKey<Structure> SUNKEN_SANGUINE_RELIQUARY_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_sanguine_reliquary"));

    public static final ResourceKey<LootTable> SUNKEN_SANGUINE_RELIQUARY_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_sanguine_reliquary"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome33.SunkenSanguineReliquaryStructure>> SUNKEN_SANGUINE_RELIQUARY =
            STRUCTURE_TYPES.register("sunken_sanguine_reliquary",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome33.SunkenSanguineReliquaryStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SUNKEN_SANGUINE_RELIQUARY_PIECE =
            STRUCTURE_PIECES.register("sunken_sanguine_reliquary_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome33.SunkenSanguineReliquaryPiece::new);

    // ==========================================
    // BIOME 34: 3.34 ASTRAL VALLEYS (2 APPROVED STRUCTURES: A & C — B & D SKIPPED)
    // ==========================================
    public static final ResourceKey<Structure> ASTRAL_PINE_STARGAZER_CABIN_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_pine_stargazer_cabin"));

    public static final ResourceKey<LootTable> ASTRAL_PINE_STARGAZER_CABIN_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/astral_pine_stargazer_cabin"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome34.AstralPineStargazerCabinStructure>> ASTRAL_PINE_STARGAZER_CABIN =
            STRUCTURE_TYPES.register("astral_pine_stargazer_cabin",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome34.AstralPineStargazerCabinStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> ASTRAL_PINE_STARGAZER_CABIN_PIECE =
            STRUCTURE_PIECES.register("astral_pine_stargazer_cabin_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome34.AstralPineStargazerCabinPiece::new);

    public static final ResourceKey<Structure> CELESTIAL_TRANSIT_WATCH_TOWER_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "celestial_transit_watch_tower"));

    public static final ResourceKey<LootTable> CELESTIAL_TRANSIT_WATCH_TOWER_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/celestial_transit_watch_tower"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome34.CelestialTransitWatchTowerStructure>> CELESTIAL_TRANSIT_WATCH_TOWER =
            STRUCTURE_TYPES.register("celestial_transit_watch_tower",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome34.CelestialTransitWatchTowerStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> CELESTIAL_TRANSIT_WATCH_TOWER_PIECE =
            STRUCTURE_PIECES.register("celestial_transit_watch_tower_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome34.CelestialTransitWatchTowerPiece::new);

    // --- BIOME 35: 3.35 AURA ALPINE (STRUCTURE A ONLY — B, C & D OMITTED) ---
    public static final ResourceKey<Structure> ZEPHYR_ASH_WIND_RING_PAVILION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ash_wind_ring_pavilion"));

    public static final ResourceKey<LootTable> ZEPHYR_ASH_WIND_RING_PAVILION_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/zephyr_ash_wind_ring_pavilion"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome35.ZephyrAshWindRingPavilionStructure>> ZEPHYR_ASH_WIND_RING_PAVILION =
            STRUCTURE_TYPES.register("zephyr_ash_wind_ring_pavilion",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome35.ZephyrAshWindRingPavilionStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> ZEPHYR_ASH_WIND_RING_PAVILION_PIECE =
            STRUCTURE_PIECES.register("zephyr_ash_wind_ring_pavilion_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome35.ZephyrAshWindRingPavilionPiece::new);

    // --- BIOME 36: 3.36 COLD ABYSSAL CHASM (LANDMARKS A, C, D + EXPANDED A+B+C DUNGEON) ---
    public static final ResourceKey<Structure> BARROW_PINE_DIVING_BELL_LODGE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_pine_diving_bell_lodge"));

    public static final ResourceKey<LootTable> BARROW_PINE_DIVING_BELL_LODGE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/barrow_pine_diving_bell_lodge"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome36.BarrowPineDivingBellLodgeStructure>> BARROW_PINE_DIVING_BELL_LODGE =
            STRUCTURE_TYPES.register("barrow_pine_diving_bell_lodge",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome36.BarrowPineDivingBellLodgeStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> BARROW_PINE_DIVING_BELL_LODGE_PIECE =
            STRUCTURE_PIECES.register("barrow_pine_diving_bell_lodge_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome36.BarrowPineDivingBellLodgePiece::new);

    public static final ResourceKey<Structure> CHASM_SPANNING_WATCH_BRIDGE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chasm_spanning_watch_bridge"));

    public static final ResourceKey<LootTable> CHASM_SPANNING_WATCH_BRIDGE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/chasm_spanning_watch_bridge"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome36.ChasmSpanningWatchBridgeStructure>> CHASM_SPANNING_WATCH_BRIDGE =
            STRUCTURE_TYPES.register("chasm_spanning_watch_bridge",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome36.ChasmSpanningWatchBridgeStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> CHASM_SPANNING_WATCH_BRIDGE_PIECE =
            STRUCTURE_PIECES.register("chasm_spanning_watch_bridge_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome36.ChasmSpanningWatchBridgePiece::new);

    public static final ResourceKey<Structure> SUNKEN_PETRIFIED_MONOLITH_VAULT_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "sunken_petrified_monolith_vault"));

    public static final ResourceKey<LootTable> SUNKEN_PETRIFIED_MONOLITH_VAULT_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/sunken_petrified_monolith_vault"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome36.SunkenPetrifiedMonolithVaultStructure>> SUNKEN_PETRIFIED_MONOLITH_VAULT =
            STRUCTURE_TYPES.register("sunken_petrified_monolith_vault",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome36.SunkenPetrifiedMonolithVaultStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SUNKEN_PETRIFIED_MONOLITH_VAULT_PIECE =
            STRUCTURE_PIECES.register("sunken_petrified_monolith_vault_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome36.SunkenPetrifiedMonolithVaultPiece::new);

    public static final ResourceKey<Structure> HADAL_BATHYSPHERE_DUNGEON_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "hadal_bathysphere_dungeon"));

    public static final ResourceKey<LootTable> HADAL_BATHYSPHERE_DUNGEON_CACHE_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/hadal_bathysphere_dungeon_cache"));

    public static final ResourceKey<LootTable> HADAL_BATHYSPHERE_DUNGEON_SANCTUM_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/hadal_bathysphere_dungeon_sanctum"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome36.HadalBathysphereDungeonStructure>> HADAL_BATHYSPHERE_DUNGEON =
            STRUCTURE_TYPES.register("hadal_bathysphere_dungeon",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome36.HadalBathysphereDungeonStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> HADAL_BATHYSPHERE_DUNGEON_PIECE =
            STRUCTURE_PIECES.register("hadal_bathysphere_dungeon_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome36.HadalBathysphereDungeonPiece::new);

    // ==========================================
    // BIOME 37: 4.37 MOSSY MEADOW ALL 4 APPROVED PASTORAL LANDMARKS (0 OUTDOOR LANTERNS)
    // ==========================================
    public static final ResourceKey<Structure> MOSS_WEAVE_CANOPY_SHRINE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "moss_weave_canopy_shrine"));

    public static final ResourceKey<LootTable> MOSS_WEAVE_CANOPY_SHRINE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/moss_weave_canopy_shrine"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome37.MossWeaveCanopyShrineStructure>> MOSS_WEAVE_CANOPY_SHRINE =
            STRUCTURE_TYPES.register("moss_weave_canopy_shrine",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome37.MossWeaveCanopyShrineStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> MOSS_WEAVE_CANOPY_SHRINE_PIECE =
            STRUCTURE_PIECES.register("moss_weave_canopy_shrine_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome37.MossWeaveCanopyShrinePiece::new);

    public static final ResourceKey<Structure> MOSSY_MEADOW_SHEPHERD_COTE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mossy_meadow_shepherd_cote"));

    public static final ResourceKey<LootTable> MOSSY_MEADOW_SHEPHERD_COTE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/mossy_meadow_shepherd_cote"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome37.MossyMeadowShepherdCoteStructure>> MOSSY_MEADOW_SHEPHERD_COTE =
            STRUCTURE_TYPES.register("mossy_meadow_shepherd_cote",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome37.MossyMeadowShepherdCoteStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> MOSSY_MEADOW_SHEPHERD_COTE_PIECE =
            STRUCTURE_PIECES.register("mossy_meadow_shepherd_cote_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome37.MossyMeadowShepherdCotePiece::new);

    public static final ResourceKey<Structure> VITAE_MEADOW_SPRING_WELL_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_meadow_spring_well"));

    public static final ResourceKey<LootTable> VITAE_MEADOW_SPRING_WELL_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/vitae_meadow_spring_well"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome37.VitaeMeadowSpringWellStructure>> VITAE_MEADOW_SPRING_WELL =
            STRUCTURE_TYPES.register("vitae_meadow_spring_well",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome37.VitaeMeadowSpringWellStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> VITAE_MEADOW_SPRING_WELL_PIECE =
            STRUCTURE_PIECES.register("vitae_meadow_spring_well_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome37.VitaeMeadowSpringWellPiece::new);

    public static final ResourceKey<Structure> MOSSY_STANDING_STONE_RING_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mossy_standing_stone_ring"));

    public static final ResourceKey<LootTable> MOSSY_STANDING_STONE_RING_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/mossy_standing_stone_ring"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome37.MossyStandingStoneRingStructure>> MOSSY_STANDING_STONE_RING =
            STRUCTURE_TYPES.register("mossy_standing_stone_ring",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome37.MossyStandingStoneRingStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> MOSSY_STANDING_STONE_RING_PIECE =
            STRUCTURE_PIECES.register("mossy_standing_stone_ring_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome37.MossyStandingStoneRingPiece::new);

    // ==========================================
    // BIOME 38: 4.38 WHISPERING GROVE APPROVED LANDMARKS (B & C ONLY — 0 OUTDOOR LANTERNS)
    // ==========================================
    public static final ResourceKey<Structure> WHISPERING_CYPRESS_POOL_HOUSE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "whispering_cypress_pool_house"));

    public static final ResourceKey<LootTable> WHISPERING_CYPRESS_POOL_HOUSE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/whispering_cypress_pool_house"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome38.WhisperingCypressPoolHouseStructure>> WHISPERING_CYPRESS_POOL_HOUSE =
            STRUCTURE_TYPES.register("whispering_cypress_pool_house",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome38.WhisperingCypressPoolHouseStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> WHISPERING_CYPRESS_POOL_HOUSE_PIECE =
            STRUCTURE_PIECES.register("whispering_cypress_pool_house_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome38.WhisperingCypressPoolHousePiece::new);

    public static final ResourceKey<Structure> WHISPERING_MOSS_ARCH_BRIDGE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "whispering_moss_arch_bridge"));

    public static final ResourceKey<LootTable> WHISPERING_MOSS_ARCH_BRIDGE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/whispering_moss_arch_bridge"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome38.WhisperingMossArchBridgeStructure>> WHISPERING_MOSS_ARCH_BRIDGE =
            STRUCTURE_TYPES.register("whispering_moss_arch_bridge",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome38.WhisperingMossArchBridgeStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> WHISPERING_MOSS_ARCH_BRIDGE_PIECE =
            STRUCTURE_PIECES.register("whispering_moss_arch_bridge_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome38.WhisperingMossArchBridgePiece::new);

    // ==========================================
    // JIGSAW BROOK NETWORKS & WATERTIGHT TERRAIN PROCESSOR
    // ==========================================
    public static final RegistrySupplier<StructureProcessorType<ddraig.net.entropica.worldgen.structure.jigsaw.WatertightBrookProcessor>> WATERTIGHT_BROOK_PROCESSOR =
            STRUCTURE_PROCESSORS.register("watertight_brook",
                    () -> () -> ddraig.net.entropica.worldgen.structure.jigsaw.WatertightBrookProcessor.CODEC);

    public static final ResourceKey<Structure> MOSSY_MEADOW_BUTTERCUP_BROOK_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mossy_meadow_buttercup_brook"));

    public static final ResourceKey<Structure> WHISPERING_GROVE_HUSH_RILL_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "whispering_grove_hush_rill"));

    // ==========================================
    // BIOME 39: 4.39 STATIC STEPPE APPROVED LANDMARKS & GALVANIC BROOK (0 OUTDOOR LANTERNS)
    // ==========================================
    public static final ResourceKey<Structure> STATIC_STEPPE_GALVANIC_BROOK_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "static_steppe_galvanic_brook"));

    public static final ResourceKey<Structure> GALVANIC_STEPPE_TOWER_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "galvanic_steppe_tower"));

    public static final ResourceKey<LootTable> GALVANIC_STEPPE_TOWER_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/galvanic_steppe_tower"));

    public static final ResourceKey<Structure> STEPPE_NOMAD_YURT_CORRAL_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "steppe_nomad_yurt_corral"));

    public static final ResourceKey<LootTable> STEPPE_NOMAD_YURT_CORRAL_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/steppe_nomad_yurt_corral"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome39.SteppeNomadYurtCorralStructure>> STEPPE_NOMAD_YURT_CORRAL =
            STRUCTURE_TYPES.register("steppe_nomad_yurt_corral",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome39.SteppeNomadYurtCorralStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> STEPPE_NOMAD_YURT_CORRAL_PIECE =
            STRUCTURE_PIECES.register("steppe_nomad_yurt_corral_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome39.SteppeNomadYurtCorralPiece::new);

    public static final ResourceKey<Structure> FARADAY_SPRING_CISTERN_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "faraday_spring_cistern"));

    public static final ResourceKey<LootTable> FARADAY_SPRING_CISTERN_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/faraday_spring_cistern"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome39.FaradaySpringCisternStructure>> FARADAY_SPRING_CISTERN =
            STRUCTURE_TYPES.register("faraday_spring_cistern",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome39.FaradaySpringCisternStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> FARADAY_SPRING_CISTERN_PIECE =
            STRUCTURE_PIECES.register("faraday_spring_cistern_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome39.FaradaySpringCisternPiece::new);

    public static final ResourceKey<Structure> FULGURITE_KURGAN_RING_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_kurgan_ring"));

    public static final ResourceKey<LootTable> FULGURITE_KURGAN_RING_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/fulgurite_kurgan_ring"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome39.FulguriteKurganRingStructure>> FULGURITE_KURGAN_RING =
            STRUCTURE_TYPES.register("fulgurite_kurgan_ring",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome39.FulguriteKurganRingStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> FULGURITE_KURGAN_RING_PIECE =
            STRUCTURE_PIECES.register("fulgurite_kurgan_ring_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome39.FulguriteKurganRingPiece::new);

    // ==========================================
    // BIOME 40: 4.40 BLIGHTED ORCHARD STRUCTURES B, C, AND D (0 STRUCTURE A, 0 MATERIA-ECHO WOOD, 0 NECROTIC SOIL)
    // ==========================================
    public static final ResourceKey<Structure> BLIGHTED_ORCHARD_COTTAGE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blighted_orchard_cottage"));

    public static final ResourceKey<LootTable> BLIGHTED_ORCHARD_COTTAGE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/blighted_orchard_cottage"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome40.BlightedOrchardCottageStructure>> BLIGHTED_ORCHARD_COTTAGE =
            STRUCTURE_TYPES.register("blighted_orchard_cottage",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome40.BlightedOrchardCottageStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> BLIGHTED_ORCHARD_COTTAGE_PIECE =
            STRUCTURE_PIECES.register("blighted_orchard_cottage_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome40.BlightedOrchardCottagePiece::new);

    public static final ResourceKey<Structure> BLIGHTED_ORCHARD_GLASSHOUSE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blighted_orchard_glasshouse"));

    public static final ResourceKey<LootTable> BLIGHTED_ORCHARD_GLASSHOUSE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/blighted_orchard_glasshouse"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome40.BlightedOrchardGlasshouseStructure>> BLIGHTED_ORCHARD_GLASSHOUSE =
            STRUCTURE_TYPES.register("blighted_orchard_glasshouse",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome40.BlightedOrchardGlasshouseStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> BLIGHTED_ORCHARD_GLASSHOUSE_PIECE =
            STRUCTURE_PIECES.register("blighted_orchard_glasshouse_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome40.BlightedOrchardGlasshousePiece::new);

    public static final ResourceKey<Structure> BLIGHTED_ORCHARD_WELL_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "blighted_orchard_well"));

    public static final ResourceKey<LootTable> BLIGHTED_ORCHARD_WELL_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/blighted_orchard_well"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome40.BlightedOrchardWellStructure>> BLIGHTED_ORCHARD_WELL =
            STRUCTURE_TYPES.register("blighted_orchard_well",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome40.BlightedOrchardWellStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> BLIGHTED_ORCHARD_WELL_PIECE =
            STRUCTURE_PIECES.register("blighted_orchard_well_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome40.BlightedOrchardWellPiece::new);

    // ==========================================
    // BIOME 41: 4.41 BARROW HEATH STRUCTURES A (TWISTING JIGSAW LONG-BARROW) & C (DOLMEN RING) — 0 B/D, 0 CHECKERBOARDS
    // ==========================================
    public static final ResourceKey<Structure> BARROW_HEATH_LONG_BARROW_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_heath_long_barrow"));

    public static final ResourceKey<LootTable> BARROW_HEATH_LONG_BARROW_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/barrow_heath_long_barrow"));

    public static final ResourceKey<Structure> BARROW_HEATH_DOLMEN_RING_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "barrow_heath_dolmen_ring"));

    public static final ResourceKey<LootTable> BARROW_HEATH_DOLMEN_RING_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/barrow_heath_dolmen_ring"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome41.BarrowHeathDolmenRingStructure>> BARROW_HEATH_DOLMEN_RING =
            STRUCTURE_TYPES.register("barrow_heath_dolmen_ring",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome41.BarrowHeathDolmenRingStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> BARROW_HEATH_DOLMEN_RING_PIECE =
            STRUCTURE_PIECES.register("barrow_heath_dolmen_ring_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome41.BarrowHeathDolmenRingPiece::new);

    // ==========================================
    // BIOME 42: 4.42 VOID-TOUCHED GRASSLANDS STRUCTURES A (SUB-POOL TWISTING JIGSAW), B (SOD-ISLAND HOMESTEAD) & C (TWIN WAYSTATION)
    // ==========================================
    public static final ResourceKey<Structure> VOID_GRASSLANDS_NULL_OBSERVATORY_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_grasslands_null_observatory"));

    public static final ResourceKey<LootTable> VOID_GRASSLANDS_NULL_OBSERVATORY_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/void_grasslands_null_observatory"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome42.VoidGrasslandsNullObservatoryStructure>> VOID_GRASSLANDS_NULL_OBSERVATORY =
            STRUCTURE_TYPES.register("void_grasslands_null_observatory",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome42.VoidGrasslandsNullObservatoryStructure.CODEC);

    public static final ResourceKey<Structure> VOID_SOD_ISLAND_HOMESTEAD_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_sod_island_homestead"));

    public static final ResourceKey<LootTable> VOID_SOD_ISLAND_HOMESTEAD_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/void_sod_island_homestead"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome42.VoidSodIslandHomesteadStructure>> VOID_SOD_ISLAND_HOMESTEAD =
            STRUCTURE_TYPES.register("void_sod_island_homestead",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome42.VoidSodIslandHomesteadStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> VOID_SOD_ISLAND_HOMESTEAD_PIECE =
            STRUCTURE_PIECES.register("void_sod_island_homestead_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome42.VoidSodIslandHomesteadPiece::new);

    public static final ResourceKey<Structure> VOID_TWIN_PHASE_WAYSTATION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_twin_phase_waystation"));

    public static final ResourceKey<LootTable> VOID_TWIN_PHASE_WAYSTATION_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/void_twin_phase_waystation"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome42.VoidTwinPhaseWaystationStructure>> VOID_TWIN_PHASE_WAYSTATION =
            STRUCTURE_TYPES.register("void_twin_phase_waystation",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome42.VoidTwinPhaseWaystationStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> VOID_TWIN_PHASE_WAYSTATION_PIECE =
            STRUCTURE_PIECES.register("void_twin_phase_waystation_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome42.VoidTwinPhaseWaystationPiece::new);

    // ==========================================
    // BIOME 43: 4.43 RADIANT FIELDS STRUCTURES (RANDOMIZED DRY JIGSAW SUN-CISTERN + STRUCTURES B, C, D)
    // ==========================================
    public static final ResourceKey<Structure> RADIANT_FIELDS_SUN_CISTERN_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "radiant_fields_sun_cistern"));

    public static final ResourceKey<LootTable> RADIANT_FIELDS_SUN_CISTERN_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/radiant_fields_sun_cistern"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome43.RadiantSunCisternStructure>> RADIANT_FIELDS_SUN_CISTERN =
            STRUCTURE_TYPES.register("radiant_fields_sun_cistern",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome43.RadiantSunCisternStructure.CODEC);

    public static final ResourceKey<Structure> RADIANT_PEAR_PAVILION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "radiant_pear_pavilion"));

    public static final ResourceKey<LootTable> RADIANT_PEAR_PAVILION_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/radiant_pear_pavilion"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome43.RadiantPearPavilionStructure>> RADIANT_PEAR_PAVILION =
            STRUCTURE_TYPES.register("radiant_pear_pavilion",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome43.RadiantPearPavilionStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> RADIANT_PEAR_PAVILION_PIECE =
            STRUCTURE_PIECES.register("radiant_pear_pavilion_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome43.RadiantPearPavilionPiece::new);

    public static final ResourceKey<Structure> RADIANT_SUN_GEODE_FANE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "radiant_sun_geode_fane"));

    public static final ResourceKey<LootTable> RADIANT_SUN_GEODE_FANE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/radiant_sun_geode_fane"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome43.RadiantSunGeodeFaneStructure>> RADIANT_SUN_GEODE_FANE =
            STRUCTURE_TYPES.register("radiant_sun_geode_fane",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome43.RadiantSunGeodeFaneStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> RADIANT_SUN_GEODE_FANE_PIECE =
            STRUCTURE_PIECES.register("radiant_sun_geode_fane_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome43.RadiantSunGeodeFanePiece::new);

    public static final ResourceKey<Structure> RADIANT_WAYSIDE_SUN_WELL_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "radiant_wayside_sun_well"));

    public static final ResourceKey<LootTable> RADIANT_WAYSIDE_SUN_WELL_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/radiant_wayside_sun_well"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome43.RadiantWaysideSunWellStructure>> RADIANT_WAYSIDE_SUN_WELL =
            STRUCTURE_TYPES.register("radiant_wayside_sun_well",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome43.RadiantWaysideSunWellStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> RADIANT_WAYSIDE_SUN_WELL_PIECE =
            STRUCTURE_PIECES.register("radiant_wayside_sun_well_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome43.RadiantWaysideSunWellPiece::new);

    // ==========================================
    // BIOME 44: 4.44 STORM-SWEPT PLAINS STRUCTURES (CANONICAL STRUCTURE 11 ZEPHYR GALE OBELISK + STRUCTURES B & C)
    // ==========================================
    public static final ResourceKey<Structure> ZEPHYR_GALE_OBELISK_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_gale_obelisk"));

    public static final ResourceKey<LootTable> ZEPHYR_GALE_OBELISK_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/zephyr_gale_obelisk"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome44.ZephyrGaleObeliskStructure>> ZEPHYR_GALE_OBELISK =
            STRUCTURE_TYPES.register("zephyr_gale_obelisk",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome44.ZephyrGaleObeliskStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> ZEPHYR_GALE_OBELISK_PIECE =
            STRUCTURE_PIECES.register("zephyr_gale_obelisk_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome44.ZephyrGaleObeliskPiece::new);

    public static final ResourceKey<Structure> STORM_VANE_WEATHER_MILL_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_vane_weather_mill"));

    public static final ResourceKey<LootTable> STORM_VANE_WEATHER_MILL_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/storm_vane_weather_mill"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome44.StormVaneWeatherMillStructure>> STORM_VANE_WEATHER_MILL =
            STRUCTURE_TYPES.register("storm_vane_weather_mill",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome44.StormVaneWeatherMillStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> STORM_VANE_WEATHER_MILL_PIECE =
            STRUCTURE_PIECES.register("storm_vane_weather_mill_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome44.StormVaneWeatherMillPiece::new);

    public static final ResourceKey<Structure> STORM_PLAINS_WINDBREAK_CELLAR_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_plains_windbreak_cellar"));

    public static final ResourceKey<LootTable> STORM_PLAINS_WINDBREAK_CELLAR_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/storm_plains_windbreak_cellar"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome44.StormPlainsWindbreakCellarStructure>> STORM_PLAINS_WINDBREAK_CELLAR =
            STRUCTURE_TYPES.register("storm_plains_windbreak_cellar",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome44.StormPlainsWindbreakCellarStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> STORM_PLAINS_WINDBREAK_CELLAR_PIECE =
            STRUCTURE_PIECES.register("storm_plains_windbreak_cellar_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome44.StormPlainsWindbreakCellarPiece::new);

    // --- Biome #45: 4.45 Spore Orchard (Approved Structures B & C) ---
    public static final ResourceKey<Structure> SPORE_ORCHARD_PARASOL_STILL_HOUSE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_orchard_parasol_still_house"));

    public static final ResourceKey<LootTable> SPORE_ORCHARD_PARASOL_STILL_HOUSE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/spore_orchard_parasol_still_house"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome45.SporeOrchardParasolStillHouseStructure>> SPORE_ORCHARD_PARASOL_STILL_HOUSE =
            STRUCTURE_TYPES.register("spore_orchard_parasol_still_house",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome45.SporeOrchardParasolStillHouseStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SPORE_ORCHARD_PARASOL_STILL_HOUSE_PIECE =
            STRUCTURE_PIECES.register("spore_orchard_parasol_still_house_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome45.SporeOrchardParasolStillHousePiece::new);

    public static final ResourceKey<Structure> SPORE_ORCHARD_GIANT_STUMP_CELLAR_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_orchard_giant_stump_cellar"));

    public static final ResourceKey<LootTable> SPORE_ORCHARD_GIANT_STUMP_CELLAR_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/spore_orchard_giant_stump_cellar"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome45.SporeOrchardGiantStumpCellarStructure>> SPORE_ORCHARD_GIANT_STUMP_CELLAR =
            STRUCTURE_TYPES.register("spore_orchard_giant_stump_cellar",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome45.SporeOrchardGiantStumpCellarStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SPORE_ORCHARD_GIANT_STUMP_CELLAR_PIECE =
            STRUCTURE_PIECES.register("spore_orchard_giant_stump_cellar_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome45.SporeOrchardGiantStumpCellarPiece::new);

    // --- Biome #46: 4.46 Shimmering Glade (Approved Structures B+C Cellar & D) ---
    public static final ResourceKey<Structure> SHIMMERING_GLADE_GLASSBLOWER_PAVILION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shimmering_glade_glassblower_pavilion"));

    public static final ResourceKey<LootTable> SHIMMERING_GLADE_GLASSBLOWER_PAVILION_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/shimmering_glade_glassblower_pavilion"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome46.ShimmeringGladeGlassblowerPavilionStructure>> SHIMMERING_GLADE_GLASSBLOWER_PAVILION =
            STRUCTURE_TYPES.register("shimmering_glade_glassblower_pavilion",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome46.ShimmeringGladeGlassblowerPavilionStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SHIMMERING_GLADE_GLASSBLOWER_PAVILION_PIECE =
            STRUCTURE_PIECES.register("shimmering_glade_glassblower_pavilion_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome46.ShimmeringGladeGlassblowerPavilionPiece::new);

    public static final ResourceKey<Structure> SHIMMERING_GLADE_MIRROR_SPRING_WELL_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shimmering_glade_mirror_spring_well"));

    public static final ResourceKey<LootTable> SHIMMERING_GLADE_MIRROR_SPRING_WELL_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/shimmering_glade_mirror_spring_well"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome46.ShimmeringGladeMirrorSpringWellStructure>> SHIMMERING_GLADE_MIRROR_SPRING_WELL =
            STRUCTURE_TYPES.register("shimmering_glade_mirror_spring_well",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome46.ShimmeringGladeMirrorSpringWellStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> SHIMMERING_GLADE_MIRROR_SPRING_WELL_PIECE =
            STRUCTURE_PIECES.register("shimmering_glade_mirror_spring_well_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome46.ShimmeringGladeMirrorSpringWellPiece::new);

    // --- Biome #47: 4.47 Amber Glade (Approved Structures B & D Without Dew-Well) ---
    public static final ResourceKey<Structure> AMBER_GLADE_RESIN_TAPPER_PAVILION_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_glade_resin_tapper_pavilion"));

    public static final ResourceKey<LootTable> AMBER_GLADE_RESIN_TAPPER_PAVILION_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/amber_glade_resin_tapper_pavilion"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome47.AmberGladeResinTapperPavilionStructure>> AMBER_GLADE_RESIN_TAPPER_PAVILION =
            STRUCTURE_TYPES.register("amber_glade_resin_tapper_pavilion",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome47.AmberGladeResinTapperPavilionStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> AMBER_GLADE_RESIN_TAPPER_PAVILION_PIECE =
            STRUCTURE_PIECES.register("amber_glade_resin_tapper_pavilion_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome47.AmberGladeResinTapperPavilionPiece::new);

    public static final ResourceKey<Structure> AMBER_GLADE_WAYSIDE_FOOTBRIDGE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "amber_glade_wayside_footbridge"));

    public static final ResourceKey<LootTable> AMBER_GLADE_WAYSIDE_FOOTBRIDGE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/amber_glade_wayside_footbridge"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome47.AmberGladeWaysideFootbridgeStructure>> AMBER_GLADE_WAYSIDE_FOOTBRIDGE =
            STRUCTURE_TYPES.register("amber_glade_wayside_footbridge",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome47.AmberGladeWaysideFootbridgeStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> AMBER_GLADE_WAYSIDE_FOOTBRIDGE_PIECE =
            STRUCTURE_PIECES.register("amber_glade_wayside_footbridge_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome47.AmberGladeWaysideFootbridgePiece::new);

    // --- Biome #48: 4.48 Dust-Silt Heath (Approved Rare Landmark Structure D ONLY — Barren Land) ---
    public static final ResourceKey<Structure> DUST_SILT_HEATH_WIND_SHELTER_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "dust_silt_heath_wind_shelter"));

    public static final ResourceKey<LootTable> DUST_SILT_HEATH_WIND_SHELTER_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/dust_silt_heath_wind_shelter"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome48.DustSiltHeathWindShelterStructure>> DUST_SILT_HEATH_WIND_SHELTER =
            STRUCTURE_TYPES.register("dust_silt_heath_wind_shelter",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome48.DustSiltHeathWindShelterStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> DUST_SILT_HEATH_WIND_SHELTER_PIECE =
            STRUCTURE_PIECES.register("dust_silt_heath_wind_shelter_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome48.DustSiltHeathWindShelterPiece::new);

    // --- Biome #49: 4.49 Crimson Orchard (Approved Landmark Structure A ONLY — Crimson Cider & Sap-Press Lodge) ---
    public static final ResourceKey<Structure> CRIMSON_ORCHARD_SAP_PRESS_LODGE_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crimson_orchard_sap_press_lodge"));

    public static final ResourceKey<LootTable> CRIMSON_ORCHARD_SAP_PRESS_LODGE_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/crimson_orchard_sap_press_lodge"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome49.CrimsonOrchardSapPressLodgeStructure>> CRIMSON_ORCHARD_SAP_PRESS_LODGE =
            STRUCTURE_TYPES.register("crimson_orchard_sap_press_lodge",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome49.CrimsonOrchardSapPressLodgeStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> CRIMSON_ORCHARD_SAP_PRESS_LODGE_PIECE =
            STRUCTURE_PIECES.register("crimson_orchard_sap_press_lodge_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome49.CrimsonOrchardSapPressLodgePiece::new);

    // --- Biome #50: 4.50 Astral Grove (Approved Structures A & C ONLY — Astrolabe Rotunda & Geode Root-Sanctum) ---
    public static final ResourceKey<Structure> ASTRAL_GROVE_ASTROLABE_ROTUNDA_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_grove_astrolabe_rotunda"));

    public static final ResourceKey<LootTable> ASTRAL_GROVE_ASTROLABE_ROTUNDA_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/astral_grove_astrolabe_rotunda"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome50.AstralGroveAstrolabeRotundaStructure>> ASTRAL_GROVE_ASTROLABE_ROTUNDA =
            STRUCTURE_TYPES.register("astral_grove_astrolabe_rotunda",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome50.AstralGroveAstrolabeRotundaStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> ASTRAL_GROVE_ASTROLABE_ROTUNDA_PIECE =
            STRUCTURE_PIECES.register("astral_grove_astrolabe_rotunda_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome50.AstralGroveAstrolabeRotundaPiece::new);

    public static final ResourceKey<Structure> ASTRAL_GROVE_GEODE_ROOT_SANCTUM_KEY =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "astral_grove_geode_root_sanctum"));

    public static final ResourceKey<LootTable> ASTRAL_GROVE_GEODE_ROOT_SANCTUM_CHEST_LOOT =
            ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "chests/astral_grove_geode_root_sanctum"));

    public static final RegistrySupplier<StructureType<ddraig.net.entropica.worldgen.structure.biome50.AstralGroveGeodeRootSanctumStructure>> ASTRAL_GROVE_GEODE_ROOT_SANCTUM =
            STRUCTURE_TYPES.register("astral_grove_geode_root_sanctum",
                    () -> () -> ddraig.net.entropica.worldgen.structure.biome50.AstralGroveGeodeRootSanctumStructure.CODEC);

    public static final RegistrySupplier<StructurePieceType> ASTRAL_GROVE_GEODE_ROOT_SANCTUM_PIECE =
            STRUCTURE_PIECES.register("astral_grove_geode_root_sanctum_piece",
                    () -> ddraig.net.entropica.worldgen.structure.biome50.AstralGroveGeodeRootSanctumPiece::new);

    private ModStructures() {}

    public static void register() {
        STRUCTURE_TYPES.register();
        STRUCTURE_PIECES.register();
        STRUCTURE_PROCESSORS.register();
    }
}
