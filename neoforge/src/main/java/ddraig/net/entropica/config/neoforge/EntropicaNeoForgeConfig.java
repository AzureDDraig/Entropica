package ddraig.net.entropica.config.neoforge;

import ddraig.net.entropica.config.EntropicaBiome;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.EnumMap;

public class EntropicaNeoForgeConfig {
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue MATERIA_PER_ESSENCE;
    public static final ModConfigSpec.IntValue MATERIA_FURNACE_MAX_MATERIA;
    public static final ModConfigSpec.IntValue MATERIA_FURNACE_MAX_ESSENCE;

    // Multiblock Configs
    public static final ModConfigSpec.IntValue ENTROPIC_CORE_MAX_MATERIA;
    public static final ModConfigSpec.IntValue RECEPTACLE_MAX_ESSENCE;
    public static final ModConfigSpec.IntValue CORE_PROCESS_TICK_RATE;
    public static final ModConfigSpec.BooleanValue ENABLE_CORE_OVERLOAD;
    public static final ModConfigSpec.BooleanValue REQUIRE_RESEARCH_TO_CRAFT;
    public static final ModConfigSpec.BooleanValue FANCY_MAGIC_CIRCLE_PROCESSING;
    // Astral Mirror Settings
    public static final ModConfigSpec.BooleanValue ENABLE_ASTRAL_MIRROR_SKY_REFLECTION;
    public static final ModConfigSpec.BooleanValue ENABLE_ASTRAL_MIRROR_PARALLAX_DEPTH;
    public static final ModConfigSpec.BooleanValue ENABLE_ASTRAL_MIRROR_3D_BILLBOARD_STARS;
    public static final ModConfigSpec.BooleanValue ENABLE_ASTRAL_MIRROR_LIQUID_REFRACTION;
    public static final ModConfigSpec.BooleanValue ENABLE_ASTRAL_MIRROR_NEBULAE;
    public static final ModConfigSpec.BooleanValue ENABLE_ASTRAL_MIRROR_CONSTELLATION_LINES;
    public static final ModConfigSpec.IntValue ASTRAL_COLLECTOR_TRANSFER_RATE;

    // Spellcrafting Settings
    public static final ModConfigSpec.IntValue SPELL_MUTATION_UNLOCK_MODE;
    public static final ModConfigSpec.BooleanValue ENABLE_SPELL_MUTATION_OP_JOIN_NOTICE;

    // Biome Generation Settings (Master Switch + Injector Controls + All 108 Biomes)
    public static final ModConfigSpec.BooleanValue ENABLE_ALL_BIOMES;
    public static final ModConfigSpec.IntValue TERRABLENDER_COMPAT_MODE;
    public static final ModConfigSpec.IntValue ENTROPICA_BIOME_REGION_WEIGHT;
    public static final ModConfigSpec.IntValue VANILLA_BIOME_PASSTHROUGH_WEIGHT;
    public static final ModConfigSpec.IntValue BIOME_REGION_SCALE;
    public static final ModConfigSpec.BooleanValue ENABLE_BIOME_CUSTOM_FOG;
    public static final ModConfigSpec.BooleanValue ENABLE_BIOME_CUSTOM_SKY;
    public static final ModConfigSpec.BooleanValue ENABLE_BIOME_ENVIRONMENTAL_EFFECTS;
    public static final ModConfigSpec.BooleanValue ENABLE_ENHANCED_BIOME_FOG_AND_WATER;
    public static final ModConfigSpec.BooleanValue ENABLE_BIOME_VOLUMETRIC_FOG;
    public static final ModConfigSpec.BooleanValue ENABLE_BIOME_WATER_EFFECTS;
    public static final ModConfigSpec.BooleanValue ENABLE_SHADERPACK_ADAPTIVE_ATTENUATION;
    public static final ModConfigSpec.IntValue BIOME_FOG_THICKNESS_PERCENT;
    public static final ModConfigSpec.IntValue BIOME_VOLUMETRIC_MIST_THICKNESS_PERCENT;
    public static final ModConfigSpec.IntValue BIOME_VOLUMETRIC_FOG_RENDER_DISTANCE_BLOCKS;
    public static final ModConfigSpec.IntValue BIOME_VOLUMETRIC_FOG_QUALITY;
    public static final ModConfigSpec.IntValue BIOME_WATER_EFFECT_INTENSITY_PERCENT;
    public static final ModConfigSpec.BooleanValue ENABLE_BIOME_CLOUD_LIGHTNING;
    public static final ModConfigSpec.BooleanValue ENABLE_BIOME_ECLIPSE_EFFECTS;
    public static final ModConfigSpec.BooleanValue ENABLE_BIOME_SUN_HIDING;
    public static final ModConfigSpec.IntValue BIOME_CLOUD_LIGHTNING_INTENSITY_PERCENT;
    public static final ModConfigSpec.IntValue BIOME_ECLIPSE_EFFECT_INTENSITY_PERCENT;
    public static final ModConfigSpec.IntValue BIOME_SUN_HIDE_STRENGTH_PERCENT;
    public static final ModConfigSpec.IntValue GEYSER_VOLUMETRIC_RENDER_LEVEL;
    public static final ModConfigSpec.BooleanValue ENABLE_VOID_FISSURE_CARVER;
    public static final ModConfigSpec.IntValue VOID_FISSURE_FREQUENCY_PERCENT;
    public static final ModConfigSpec.BooleanValue VOID_FISSURE_BREACH_BEDROCK;
    public static final EnumMap<EntropicaBiome, ModConfigSpec.BooleanValue> BIOME_TOGGLES = new EnumMap<>(EntropicaBiome.class);

    // Materia Vitae Network Configs
    public static final ModConfigSpec.IntValue ORBIS_CELL_MAX_MATERIA;

    // Materia Fume Network Configs
    public static final ModConfigSpec.IntValue COPPER_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue COPPER_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue IRON_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue IRON_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue DIAMOND_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue DIAMOND_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue ARCANITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue ARCANITE_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue RESONITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue RESONITE_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue VISCANITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue VISCANITE_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue CHARGED_ARCANITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue CHARGED_ARCANITE_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue CHARGED_VISCANITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue CHARGED_VISCANITE_PIPE_TRANSFER_RATE;
    public static ModConfigSpec.IntValue GOLD_PIPE_CAPACITY;
    public static ModConfigSpec.IntValue GOLD_PIPE_TRANSFER_RATE;
    public static ModConfigSpec.IntValue CHARGED_RESONITE_PIPE_CAPACITY;
    public static ModConfigSpec.IntValue CHARGED_RESONITE_PIPE_TRANSFER_RATE;

    public static final ModConfigSpec.IntValue CONDUIT_BASE_SAFE_CAPACITY;
    public static final ModConfigSpec.DoubleValue CHARGED_CONDUIT_CAPACITY_MULTIPLIER;
    public static final ModConfigSpec.IntValue CONDUIT_UNCHARGED_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue CONDUIT_CHARGED_TRANSFER_RATE;

    public static final ModConfigSpec.IntValue CAPUTITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue CAPUTITE_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue CHARGED_CAPUTITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue CHARGED_CAPUTITE_PIPE_TRANSFER_RATE;

    public static final ModConfigSpec.IntValue SANGUINITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue SANGUINITE_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue CHARGED_SANGUINITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue CHARGED_SANGUINITE_PIPE_TRANSFER_RATE;

    public static final ModConfigSpec.IntValue MERCURITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue MERCURITE_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue CHARGED_MERCURITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue CHARGED_MERCURITE_PIPE_TRANSFER_RATE;

    public static final ModConfigSpec.IntValue EUCLIDITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue EUCLIDITE_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue CHARGED_EUCLIDITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue CHARGED_EUCLIDITE_PIPE_TRANSFER_RATE;

    public static final ModConfigSpec.IntValue ATHANORITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue ATHANORITE_PIPE_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue CHARGED_ATHANORITE_PIPE_CAPACITY;
    public static final ModConfigSpec.IntValue CHARGED_ATHANORITE_PIPE_TRANSFER_RATE;

    public static final ModConfigSpec.IntValue MATERIA_FUMUS_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue MATERIA_FUMUS_TICK_RATE;
    public static final ModConfigSpec.IntValue VAPOR_PNEUMATIC_DIVERTER_CAPACITY;
    public static final ModConfigSpec.IntValue MATERIA_FUME_OVERPRESSURE_LIMIT;

    // Materia Fume Pressure Vessel Configs
    public static final ModConfigSpec.IntValue VESSEL_GLASS_BASE_CAPACITY;
    public static final ModConfigSpec.IntValue VESSEL_GLASS_STRENGTHENED_CAPACITY;
    public static final ModConfigSpec.IntValue VESSEL_GLASS_ICHOR_CAPACITY;
    public static final ModConfigSpec.IntValue VESSEL_GLASS_LATTICE_CAPACITY;
    public static final ModConfigSpec.DoubleValue VESSEL_CAPACITY_DECAY_MULTIPLIER;
    public static final ModConfigSpec.IntValue VESSEL_DECAY_STARTING_BLOCK;

    // Materia Fume Pressure Chamber Configs
    public static final ModConfigSpec.DoubleValue CHAMBER_PARTICLE_DENSITY;

    // Diluted Essence Configs
    public static final ModConfigSpec.IntValue DILUTED_ESSENCE_BATCH_LIMIT;
    public static final ModConfigSpec.IntValue DILUTED_ESSENCE_MAX_CHARGE;

    // Essence Node Configs
    public static final ModConfigSpec.BooleanValue NODE_LIFETIME_ENABLED;
    public static final ModConfigSpec.IntValue NODE_LIFETIME_TICKS;
    public static final ModConfigSpec.BooleanValue NODE_RESPAWN_ENABLED;
    public static final ModConfigSpec.IntValue NODE_MIN_CAPACITY;
    public static final ModConfigSpec.IntValue NODE_MAX_CAPACITY;
    public static final ModConfigSpec.BooleanValue NODE_INFINITE_CAPACITY;
    public static final ModConfigSpec.IntValue NODE_SPAWN_SPACING;
    public static final ModConfigSpec.IntValue NODE_MAX_PER_AREA;
    public static final ModConfigSpec.IntValue EXTRACTION_NODE_COOLDOWN;

    // Essence Repulsion Ward Configs
    public static final ModConfigSpec.IntValue WARD_CONSUMPTION_AMOUNT;
    public static final ModConfigSpec.IntValue WARD_CONSUMPTION_INTERVAL_SECONDS;
    public static final ModConfigSpec.DoubleValue WARD_CIRCLE_RADIUS_BASE;
    public static final ModConfigSpec.DoubleValue WARD_BLOCK_RADIUS;
    public static final ModConfigSpec.IntValue MAX_DELAY_TICKS;

    static {
        // --- BASE MATERIA FURNACE SETTINGS ---
        BUILDER.push("materia_furnace_settings");

        MATERIA_PER_ESSENCE = BUILDER.comment("The amount of Materia produced per 1 Essence consumed every 5 ticks. Min: 1, Max: 1000, Default: 8")
                .translation("entropica.configuration.materia_furnace_settings.materiaPerEssence")
                .defineInRange("materiaPerEssence", 8, 1, 1000);

        MATERIA_FURNACE_MAX_MATERIA = BUILDER.comment("Maximum materia storage capacity for the standalone Materia Furnace. Min: 1, Max: 2147483647, Default: 1024")
                .translation("entropica.configuration.materia_furnace_settings.materiaFurnaceMaxMateria")
                .defineInRange("materiaFurnaceMaxMateria", 1024, 1, Integer.MAX_VALUE);

        MATERIA_FURNACE_MAX_ESSENCE = BUILDER.comment("Maximum essence storage capacity for the standalone Materia Furnace. Capped at 32. Min: 1, Max: 32, Default: 32")
                .translation("entropica.configuration.materia_furnace_settings.materiaFurnaceMaxEssence")
                .defineInRange("materiaFurnaceMaxEssence", 32, 1, 32);

        BUILDER.pop();

        // --- ENTROPIC MATERIA FURNACE (MULTIBLOCK) SETTINGS ---
        BUILDER.push("entropic_materia_furnace_settings");

        ENTROPIC_CORE_MAX_MATERIA = BUILDER.comment("Maximum materia storage capacity for the Entropic Materia Furnace multiblock. Min: 1, Max: 2147483647, Default: 100000")
                .translation("entropica.configuration.entropic_materia_furnace_settings.entropicCoreMaxMateria")
                .defineInRange("entropicCoreMaxMateria", 100000, 1, Integer.MAX_VALUE);

        RECEPTACLE_MAX_ESSENCE = BUILDER.comment("The amount of essence storage capacity added per Essence Receptacle in the multiblock. Min: 1, Max: 2147483647, Default: 64")
                .translation("entropica.configuration.entropic_materia_furnace_settings.receptacleMaxEssence")
                .defineInRange("receptacleMaxEssence", 64, 1, Integer.MAX_VALUE);

        CORE_PROCESS_TICK_RATE = BUILDER.comment("How many ticks between each processing operation of the furnace (20 = 1 second, 5 = 1/4th second). Min: 1, Max: 200, Default: 5")
                .translation("entropica.configuration.entropic_materia_furnace_settings.coreProcessTickRate")
                .defineInRange("coreProcessTickRate", 5, 1, 200);

        ENABLE_CORE_OVERLOAD = BUILDER.comment("If true, the Entropic Core will eventually explode if left active while its Materia Buffer is 100% full. Default: true")
                .translation("entropica.configuration.entropic_materia_furnace_settings.enableCoreOverload")
                .define("enableCoreOverload", true);

        REQUIRE_RESEARCH_TO_CRAFT = BUILDER.comment("If true, players must unlock research in the Entropic Codex to craft associated items. Default: true")
                .translation("entropica.configuration.codex_settings.requireResearchToCraft")
                .define("requireResearchToCraft", true);

        FANCY_MAGIC_CIRCLE_PROCESSING = BUILDER.comment("If true, enables complex raising, growing, fading, and cascading smash animations during magic circle ritual processing. Default: true")
                .translation("entropica.configuration.entropic_materia_furnace_settings.fancyMagicCircleProcessing")
                .define("fancyMagicCircleProcessing", true);

        ENABLE_ASTRAL_MIRROR_SKY_REFLECTION = BUILDER.comment("If true, Astral Mirror Blocks render real-time sky, nebula, and constellation reflections. Default: true")
                .translation("entropica.configuration.astral_mirror_settings.enableAstralMirrorSkyReflection")
                .define("enableAstralMirrorSkyReflection", true);

        ENABLE_ASTRAL_MIRROR_PARALLAX_DEPTH = BUILDER.comment("If true, reflections render with 3D multi-layer parallax cosmic well depth (Option 1). Default: true")
                .translation("entropica.configuration.astral_mirror_settings.enableAstralMirrorParallaxDepth")
                .define("enableAstralMirrorParallaxDepth", true);

        ENABLE_ASTRAL_MIRROR_3D_BILLBOARD_STARS = BUILDER.comment("If true, reflected stars render as camera-facing 3D spherical billboarding orbs (Option 2). Default: true")
                .translation("entropica.configuration.astral_mirror_settings.enableAstralMirror3DBillboardStars")
                .define("enableAstralMirror3DBillboardStars", true);

        ENABLE_ASTRAL_MIRROR_LIQUID_REFRACTION = BUILDER.comment("If true, reflected starlight undergoes liquid ether fluid wave refraction and surface caustic ripples (Option 4). Default: true")
                .translation("entropica.configuration.astral_mirror_settings.enableAstralMirrorLiquidRefraction")
                .define("enableAstralMirrorLiquidRefraction", true);

        ENABLE_ASTRAL_MIRROR_NEBULAE = BUILDER.comment("If true, reflected cosmic nebulae clouds are rendered in the mirror pool. Default: true")
                .translation("entropica.configuration.astral_mirror_settings.enableAstralMirrorNebulae")
                .define("enableAstralMirrorNebulae", true);

        ENABLE_ASTRAL_MIRROR_CONSTELLATION_LINES = BUILDER.comment("If true, player-charted constellation connection lines are reflected in the mirror pool. Default: true")
                .translation("entropica.configuration.astral_mirror_settings.enableAstralMirrorConstellationLines")
                .define("enableAstralMirrorConstellationLines", true);

        BUILDER.pop();

        // --- MATERIA VITAE NETWORK SETTINGS ---
        BUILDER.push("vis_vitae_network_settings");

        ORBIS_CELL_MAX_MATERIA = BUILDER.comment("Maximum materia storage capacity for a single Orbis Cell. Min: 1, Max: 2147483647, Default: 10000")
                .translation("entropica.configuration.vis_vitae_network_settings.orbisCellMaxMateria")
                .defineInRange("orbisCellMaxMateria", 10000, 1, Integer.MAX_VALUE);

        BUILDER.pop();

        // --- MATERIA FUME NETWORK SETTINGS ---
        BUILDER.push("vis_fume_network_settings");

        COPPER_PIPE_CAPACITY = BUILDER.comment("Safe capacity (1.0 Pressure) for Copper Fume Pipes. Min: 1, Max: 2147483647, Default: 20").defineInRange("copperPipeCapacity", 20, 1, Integer.MAX_VALUE);
        COPPER_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Copper Fume Pipes. Min: 1, Max: 2147483647, Default: 5").defineInRange("copperPipeTransferRate", 5, 1, Integer.MAX_VALUE);

        IRON_PIPE_CAPACITY = BUILDER.comment("Safe capacity (1.0 Pressure) for Iron Fume Pipes. Min: 1, Max: 2147483647, Default: 40").defineInRange("ironPipeCapacity", 40, 1, Integer.MAX_VALUE);
        IRON_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Iron Fume Pipes. Min: 1, Max: 2147483647, Default: 10").defineInRange("ironPipeTransferRate", 10, 1, Integer.MAX_VALUE);

        DIAMOND_PIPE_CAPACITY = BUILDER.comment("Safe capacity (1.0 Pressure) for Diamond Fume Pipes. Min: 1, Max: 2147483647, Default: 250").defineInRange("diamondPipeCapacity", 250, 1, Integer.MAX_VALUE);
        DIAMOND_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Diamond Fume Pipes. Min: 1, Max: 2147483647, Default: 40").defineInRange("diamondPipeTransferRate", 40, 1, Integer.MAX_VALUE);

        ARCANITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity (1.0 Pressure) for Arcanite Fume Pipes. Min: 1, Max: 2147483647, Default: 100").defineInRange("arcanitePipeCapacity", 100, 1, Integer.MAX_VALUE);
        ARCANITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Arcanite Fume Pipes. Min: 1, Max: 2147483647, Default: 25").defineInRange("arcanitePipeTransferRate", 25, 1, Integer.MAX_VALUE);

        RESONITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity (1.0 Pressure) for Resonite Fume Pipes. Min: 1, Max: 2147483647, Default: 300").defineInRange("resonitePipeCapacity", 300, 1, Integer.MAX_VALUE);
        RESONITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Resonite Fume Pipes. Min: 1, Max: 2147483647, Default: 50").defineInRange("resonitePipeTransferRate", 50, 1, Integer.MAX_VALUE);

        VISCANITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity (1.0 Pressure) for Viscanite Fume Pipes. Min: 1, Max: 2147483647, Default: 300").defineInRange("viscanitePipeCapacity", 300, 1, Integer.MAX_VALUE);
        VISCANITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Viscanite Fume Pipes. Min: 1, Max: 2147483647, Default: 100").defineInRange("viscanitePipeTransferRate", 100, 1, Integer.MAX_VALUE);

        CHARGED_ARCANITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity (1.0 Pressure) for Charged Arcanite Fume Pipes. Min: 1, Max: 2147483647, Default: 200").defineInRange("chargedArcanitePipeCapacity", 200, 1, Integer.MAX_VALUE);
        CHARGED_ARCANITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Charged Arcanite Fume Pipes. Min: 1, Max: 2147483647, Default: 500").defineInRange("chargedArcanitePipeTransferRate", 500, 1, Integer.MAX_VALUE);

        CHARGED_VISCANITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity (1.0 Pressure) for Charged Viscanite Fume Pipes. Min: 1, Max: 2147483647, Default: 500").defineInRange("chargedViscanitePipeCapacity", 500, 1, Integer.MAX_VALUE);
        CHARGED_VISCANITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Charged Viscanite Fume Pipes. Min: 1, Max: 2147483647, Default: 1000").defineInRange("chargedViscanitePipeTransferRate", 1000, 1, Integer.MAX_VALUE);
        GOLD_PIPE_CAPACITY = BUILDER.comment("Capacity for Gold Vapor Pneumatic Pipe").defineInRange("goldPipeCapacity", 80, 1, Integer.MAX_VALUE);
        GOLD_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Gold Vapor Pneumatic Pipe").defineInRange("goldPipeTransferRate", 20, 1, Integer.MAX_VALUE);
        CHARGED_RESONITE_PIPE_CAPACITY = BUILDER.comment("Capacity for Charged Resonite Vapor Pneumatic Pipe").defineInRange("chargedResonitePipeCapacity", 500, 1, Integer.MAX_VALUE);
        CHARGED_RESONITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Charged Resonite Vapor Pneumatic Pipe").defineInRange("chargedResonitePipeTransferRate", 5000, 1, Integer.MAX_VALUE);

        CONDUIT_BASE_SAFE_CAPACITY = BUILDER.comment("Base safe capacity for all uncharged conduits (Hydraulic to Athanor). Min: 1, Default: 4000").defineInRange("conduitBaseSafeCapacity", 4000, 1, Integer.MAX_VALUE);
        CHARGED_CONDUIT_CAPACITY_MULTIPLIER = BUILDER.comment("Capacity multiplier for all charged conduits. Default: 1.25").defineInRange("chargedConduitCapacityMultiplier", 1.25, 0.01, 1000.0);
        CONDUIT_UNCHARGED_TRANSFER_RATE = BUILDER.comment("Base transfer rate for uncharged conduits. Default: 20").defineInRange("conduitUnchargedTransferRate", 20, 1, Integer.MAX_VALUE);
        CONDUIT_CHARGED_TRANSFER_RATE = BUILDER.comment("Base transfer rate for charged conduits. Default: 200").defineInRange("conduitChargedTransferRate", 200, 1, Integer.MAX_VALUE);

        CAPUTITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity for Caputite Fume Pipes. Default: 8000").defineInRange("caputitePipeCapacity", 8000, 1, Integer.MAX_VALUE);
        CAPUTITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Caputite Fume Pipes. Default: 40").defineInRange("caputitePipeTransferRate", 40, 1, Integer.MAX_VALUE);
        CHARGED_CAPUTITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity for Charged Caputite Fume Pipes. Default: 24000").defineInRange("chargedCaputitePipeCapacity", 24000, 1, Integer.MAX_VALUE);
        CHARGED_CAPUTITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Charged Caputite Fume Pipes. Default: 400").defineInRange("chargedCaputitePipeTransferRate", 400, 1, Integer.MAX_VALUE);

        SANGUINITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity for Sanguinite Fume Pipes. Default: 16000").defineInRange("sanguinitePipeCapacity", 16000, 1, Integer.MAX_VALUE);
        SANGUINITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Sanguinite Fume Pipes. Default: 80").defineInRange("sanguinitePipeTransferRate", 80, 1, Integer.MAX_VALUE);
        CHARGED_SANGUINITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity for Charged Sanguinite Fume Pipes. Default: 48000").defineInRange("chargedSanguinitePipeCapacity", 48000, 1, Integer.MAX_VALUE);
        CHARGED_SANGUINITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Charged Sanguinite Fume Pipes. Default: 800").defineInRange("chargedSanguinitePipeTransferRate", 800, 1, Integer.MAX_VALUE);

        MERCURITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity for Mercurite Fume Pipes. Default: 32000").defineInRange("mercuritePipeCapacity", 32000, 1, Integer.MAX_VALUE);
        MERCURITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Mercurite Fume Pipes. Default: 160").defineInRange("mercuritePipeTransferRate", 160, 1, Integer.MAX_VALUE);
        CHARGED_MERCURITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity for Charged Mercurite Fume Pipes. Default: 96000").defineInRange("chargedMercuritePipeCapacity", 96000, 1, Integer.MAX_VALUE);
        CHARGED_MERCURITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Charged Mercurite Fume Pipes. Default: 1600").defineInRange("chargedMercuritePipeTransferRate", 1600, 1, Integer.MAX_VALUE);

        EUCLIDITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity for Euclidite Fume Pipes. Default: 64000").defineInRange("eucliditePipeCapacity", 64000, 1, Integer.MAX_VALUE);
        EUCLIDITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Euclidite Fume Pipes. Default: 320").defineInRange("eucliditePipeTransferRate", 320, 1, Integer.MAX_VALUE);
        CHARGED_EUCLIDITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity for Charged Euclidite Fume Pipes. Default: 192000").defineInRange("chargedEucliditePipeCapacity", 192000, 1, Integer.MAX_VALUE);
        CHARGED_EUCLIDITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Charged Euclidite Fume Pipes. Default: 3200").defineInRange("chargedEucliditePipeTransferRate", 3200, 1, Integer.MAX_VALUE);

        ATHANORITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity for Athanorite Fume Pipes. Default: 128000").defineInRange("athanoritePipeCapacity", 128000, 1, Integer.MAX_VALUE);
        ATHANORITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Athanorite Fume Pipes. Default: 640").defineInRange("athanoritePipeTransferRate", 640, 1, Integer.MAX_VALUE);
        CHARGED_ATHANORITE_PIPE_CAPACITY = BUILDER.comment("Safe capacity for Charged Athanorite Fume Pipes. Default: 384000").defineInRange("chargedAthanoritePipeCapacity", 384000, 1, Integer.MAX_VALUE);
        CHARGED_ATHANORITE_PIPE_TRANSFER_RATE = BUILDER.comment("Transfer rate for Charged Athanorite Fume Pipes. Default: 6400").defineInRange("chargedAthanoritePipeTransferRate", 6400, 1, Integer.MAX_VALUE);

        MATERIA_FUMUS_TRANSFER_RATE = BUILDER.comment("Base transfer rate for generators and machines pushing Fumes into the network. Min: 1, Max: 2147483647, Default: 100")
                .translation("entropica.configuration.vis_fume_network_settings.transferRate")
                .defineInRange("materiaFumusTransferRate", 100, 1, Integer.MAX_VALUE);

        MATERIA_FUMUS_TICK_RATE = BUILDER.comment("How many ticks between each gas transfer operation in the pipe network. Min: 1, Max: 200, Default: 5")
                .translation("entropica.configuration.vis_fume_network_settings.tickRate")
                .defineInRange("materiaFumusTickRate", 5, 1, 200);

        VAPOR_PNEUMATIC_DIVERTER_CAPACITY = BUILDER.comment("Maximum amount of Materia Fumes a Diverter block can safely process. Min: 1, Max: 2147483647, Default: 2500")
                .translation("entropica.configuration.vis_fume_network_settings.diverterCapacity")
                .defineInRange("vaporPneumaticDiverterCapacity", 2500, 1, Integer.MAX_VALUE);

        MATERIA_FUME_OVERPRESSURE_LIMIT = BUILDER.comment("The amount of Fumes inside a Diverter that will cause it to break from overpressure. Min: 1, Max: 2147483647, Default: 2000")
                .translation("entropica.configuration.vis_fume_network_settings.overpressureLimit")
                .defineInRange("visFumeOverpressureLimit", 2000, 1, Integer.MAX_VALUE);

        BUILDER.pop();

        // --- MATERIA FUME PRESSURE VESSEL SETTINGS ---
        BUILDER.push("vis_fume_vessel_settings");

        VESSEL_GLASS_BASE_CAPACITY = BUILDER.comment("Capacity added by standard Base Essence Enriched Glass. Min: 1, Max: 2147483647, Default: 1000")
                .defineInRange("vesselGlassBaseCapacity", 1000, 1, Integer.MAX_VALUE);

        VESSEL_GLASS_STRENGTHENED_CAPACITY = BUILDER.comment("Capacity added by Materia Fume Strengthened Glass. Min: 1, Max: 2147483647, Default: 2500")
                .defineInRange("vesselGlassStrengthenedCapacity", 2500, 1, Integer.MAX_VALUE);

        VESSEL_GLASS_ICHOR_CAPACITY = BUILDER.comment("Capacity added by Materia Ichor Enriched Glass. Min: 1, Max: 2147483647, Default: 5000")
                .defineInRange("vesselGlassIchorCapacity", 5000, 1, Integer.MAX_VALUE);

        VESSEL_GLASS_LATTICE_CAPACITY = BUILDER.comment("Capacity added by Fragment Lattice Glass. Min: 1, Max: 2147483647, Default: 10000")
                .defineInRange("vesselGlassLatticeCapacity", 10000, 1, Integer.MAX_VALUE);

        VESSEL_CAPACITY_DECAY_MULTIPLIER = BUILDER.comment("The diminishing returns multiplier applied to each subsequent glass block. (0.95 = 5% loss per block). Min: 0.01, Max: 1.0, Default: 0.95")
                .defineInRange("vesselCapacityDecayMultiplier", 0.95, 0.01, 1.0);

        VESSEL_DECAY_STARTING_BLOCK = BUILDER.comment("The amount of glass blocks placed before the diminishing returns multiplier starts applying. (0 = applies immediately to the 2nd block placed). Min: 0, Max: 2147483647, Default: 0")
                .defineInRange("vesselDecayStartingBlock", 0, 0, Integer.MAX_VALUE);

        BUILDER.pop();

        // --- MATERIA FUME PRESSURE CHAMBER SETTINGS ---
        BUILDER.push("vis_fume_pressure_chamber_settings");

        CHAMBER_PARTICLE_DENSITY = BUILDER.comment("(COSMETIC) Multiplier for the amount of gas particles inside the Pressure Chamber. 0.0 turns them off. Min: 0.0, Max: 10.0, Default: 1.0")
                .translation("entropica.configuration.vis_fume_pressure_chamber_settings.chamberParticleDensity")
                .defineInRange("chamberParticleDensity", 1.0, 0.0, 10.0);

        BUILDER.pop();

        // --- NEW: DILUTED ESSENCE FLUID SETTINGS ---
        BUILDER.push("diluted_essence_fluid_settings");

        DILUTED_ESSENCE_BATCH_LIMIT = BUILDER.comment("The maximum number of items the Diluted Essence fluid can process at one time. Min: 1, Max: 16, Default: 4")
                .translation("entropica.configuration.diluted_essence_settings.batchLimit")
                .defineInRange("dilutedEssenceBatchLimit", 4, 1, 16);

        DILUTED_ESSENCE_MAX_CHARGE = BUILDER.comment("The maximum amount of charge a Diluted Essence fluid block can hold. Min: 1, Max: 128, Default: 32")
                .translation("entropica.configuration.diluted_essence_settings.maxCharge")
                .defineInRange("dilutedEssenceMaxCharge", 32, 1, 128);

        BUILDER.pop();

        // --- ESSENCE NODE SETTINGS ---
        BUILDER.push("essence_node_settings");

        NODE_LIFETIME_ENABLED = BUILDER.comment("Should natural Essence Nodes fizzle out after a certain amount of time? (Ritual/Artificial ones might bypass this based on your logic). Default: true")
                .translation("entropica.configuration.essence_node_settings.lifetimeEnabled")
                .define("nodeLifetimeEnabled", true);

        NODE_LIFETIME_TICKS = BUILDER.comment("How long (in ticks) should a natural Essence Node live before fizzling? Min: 20, Max: 2147483647, Default: 24000")
                .translation("entropica.configuration.essence_node_settings.lifetimeTicks")
                .defineInRange("nodeLifetimeTicks", 24000, 20, Integer.MAX_VALUE);

        NODE_RESPAWN_ENABLED = BUILDER.comment("Should a new Essence Node naturally spawn in the same chunk when an old one fizzles out? Default: true")
                .translation("entropica.configuration.essence_node_settings.respawnEnabled")
                .define("nodeRespawnEnabled", true);

        NODE_MIN_CAPACITY = BUILDER.comment("Minimum amount of essence a natural node can spawn with. Min: 1, Max: 2147483647, Default: 50")
                .translation("entropica.configuration.essence_node_settings.minCapacity")
                .defineInRange("nodeMinCapacity", 50, 1, Integer.MAX_VALUE);

        NODE_MAX_CAPACITY = BUILDER.comment("Maximum amount of essence a natural node can spawn with. Min: 1, Max: 2147483647, Default: 500")
                .translation("entropica.configuration.essence_node_settings.maxCapacity")
                .defineInRange("nodeMaxCapacity", 500, 1, Integer.MAX_VALUE);

        NODE_INFINITE_CAPACITY = BUILDER.comment("If true, Essence Nodes never run out of essence from extraction. Default: false")
                .translation("entropica.configuration.essence_node_settings.infiniteCapacity")
                .define("nodeInfiniteCapacity", false);

        NODE_SPAWN_SPACING = BUILDER.comment("Minimum chunk distance between naturally spawning nodes. Min: 1, Max: 100, Default: 6")
                .translation("entropica.configuration.essence_node_settings.spawnSpacing")
                .defineInRange("nodeSpawnSpacing", 6, 1, 100);

        NODE_MAX_PER_AREA = BUILDER.comment("Maximum number of nodes allowed in a 10x10 chunk area. Min: 1, Max: 100, Default: 10")
                .translation("entropica.configuration.essence_node_settings.maxPerArea")
                .defineInRange("nodeMaxPerArea", 10, 1, 100);

        EXTRACTION_NODE_COOLDOWN = BUILDER.comment("Default cooldown in ticks for Extraction Nodes when transferring essence. Min: 1, Max: 1000, Default: 40")
                .translation("entropica.configuration.essence_node_settings.extractionNodeCooldown")
                .defineInRange("extractionNodeCooldown", 40, 1, 1000);

        BUILDER.pop();

        // --- ESSENCE REPULSION WARD SETTINGS ---
        BUILDER.push("repulsion_ward_settings");

        WARD_CONSUMPTION_AMOUNT = BUILDER.comment("Amount of Fumus consumed per consumption tick. Min: 1, Default: 1")
                .defineInRange("wardConsumptionAmount", 1, 1, Integer.MAX_VALUE);

        WARD_CONSUMPTION_INTERVAL_SECONDS = BUILDER.comment("How many seconds between Fumus consumption operations. Min: 1, Default: 120")
                .defineInRange("wardConsumptionIntervalSeconds", 120, 1, Integer.MAX_VALUE);

        WARD_CIRCLE_RADIUS_BASE = BUILDER.comment("Base radius for magic circle wards (increases per circle tier). Min: 1.0, Default: 10.0")
                .defineInRange("wardCircleRadiusBase", 10.0, 1.0, 100.0);

        WARD_BLOCK_RADIUS = BUILDER.comment("Radius of the dedicated repulsion ward block. Min: 1.0, Default: 15.0")
                .defineInRange("wardBlockRadius", 15.0, 1.0, 100.0);

        MAX_DELAY_TICKS = BUILDER.comment("Maximum delay ticks allowed for a Delay Node. Min: 1, Max: 100, Default: 6")
                .defineInRange("maxDelayTicks", 6, 1, 100);

        ASTRAL_COLLECTOR_TRANSFER_RATE = BUILDER.comment("Materia collection rate for Astral Collector under focused beam (Materia per second). Min: 1, Max: 100, Default: 8")
                .defineInRange("astralCollectorTransferRate", 8, 1, 100);

        BUILDER.pop();

        BUILDER.push("spellcrafting_settings");
        SPELL_MUTATION_UNLOCK_MODE = BUILDER.comment("Controls how elemental Spell Mutations unlock (1 = PER_COMBO observation, 2 = AUTO_BY_NODE [Default], 3 = BY_FAMILY_TIER mastery). Min: 1, Max: 3, Default: 2").defineInRange("spellMutationUnlockMode", 2, 1, 3);
        ENABLE_SPELL_MUTATION_OP_JOIN_NOTICE = BUILDER.comment("If true, notifies OP players on their first join that Spell Mutation Unlock Mode defaults to Mode 2 (AUTO_BY_NODE) and can be changed here. Default: true").define("enableSpellMutationOpJoinNotice", true);
        BUILDER.pop();

        // --- BIOME GENERATION SETTINGS ---
        BUILDER.push("biome_settings");
        ENABLE_ALL_BIOMES = BUILDER.comment("Master switch: if false, disables natural world generation for all 108 Entropica biomes. Default: true")
                .translation("entropica.configuration.biome_settings.enableAllBiomes")
                .define("enableAllBiomes", true);

        TERRABLENDER_COMPAT_MODE = BUILDER.comment("Controls how Entropica's native multi-noise biome injector interacts when TerraBlender is installed (1 = COOPERATE: gives way to modded TerraBlender biomes while layering over vanilla terrain [Default], 2 = YIELD_TO_TERRABLENDER: yields biome placement completely when TerraBlender is installed, 3 = OVERLAY_ON_TOP: layers Entropica biomes on top of both vanilla and TerraBlender regions). Min: 1, Max: 3, Default: 1")
                .translation("entropica.configuration.biome_settings.terrablenderCompatMode")
                .defineInRange("terrablenderCompatMode", 1, 1, 3);

        ENTROPICA_BIOME_REGION_WEIGHT = BUILDER.comment("Relative regional weight for Entropica multi-noise biome regions vs pass-through terrain. Higher values make Entropica biomes appear more often. Min: 1, Max: 100, Default: 4")
                .translation("entropica.configuration.biome_settings.entropicaBiomeRegionWeight")
                .defineInRange("entropicaBiomeRegionWeight", 4, 1, 100);

        VANILLA_BIOME_PASSTHROUGH_WEIGHT = BUILDER.comment("Relative regional weight preserved for untouched vanilla / TerraBlender pass-through regions (0 = allow Entropica biomes in 100% of matching climate regions). Min: 0, Max: 100, Default: 10")
                .translation("entropica.configuration.biome_settings.vanillaBiomePassthroughWeight")
                .defineInRange("vanillaBiomePassthroughWeight", 10, 0, 100);

        BIOME_REGION_SCALE = BUILDER.comment("Controls the organic regional cell size for Entropica multi-noise biomes (2^scale quart-blocks; 6 = ~256-512 block warped regions). Min: 2, Max: 12, Default: 6")
                .translation("entropica.configuration.biome_settings.biomeRegionScale")
                .defineInRange("biomeRegionScale", 6, 2, 12);

        ENABLE_BIOME_CUSTOM_FOG = BUILDER.comment("If true, enables smooth custom fog visibility distances (coastal haze, steam fog, dust mist) and dynamic day/night fog tinting in Entropica biomes (Sodium & Iris shader compatible). Default: true")
                .translation("entropica.configuration.biome_settings.enableBiomeCustomFog")
                .define("enableBiomeCustomFog", true);

        ENABLE_BIOME_CUSTOM_SKY = BUILDER.comment("If true, enables Sodium & Iris shader-compatible dynamic night sky colors and high-altitude sky phenomena (Aurora curtains, Ice Halos, Astral veils, Eclipse coronas) in Entropica biomes. Default: true")
                .translation("entropica.configuration.biome_settings.enableBiomeCustomSky")
                .define("enableBiomeCustomSky", true);

        ENABLE_BIOME_ENVIRONMENTAL_EFFECTS = BUILDER.comment("If true, enables biome environmental physics, ambient drifting particles, and regional hazards/blessings (such as Aegis heavy gravity, Void low-gravity Jump Boost, and Sanctuary regeneration). Default: true")
                .translation("entropica.configuration.biome_settings.enableBiomeEnvironmentalEffects")
                .define("enableBiomeEnvironmentalEffects", true);

        ENABLE_ENHANCED_BIOME_FOG_AND_WATER = BUILDER.comment("Master visual toggle: if true, enables enhanced volumetric mist strata and water-surface reflections / sub-surface Starlight Parallax in Entropica biomes. Set to false to revert cleanly to classic distance fog and vanilla water while keeping standard biome sky/fog colors. Default: true")
                .translation("entropica.configuration.biome_settings.enable_enhanced_biome_fog_and_water")
                .define("enable_enhanced_biome_fog_and_water", true);

        ENABLE_BIOME_VOLUMETRIC_FOG = BUILDER.comment("If true (and enable_enhanced_biome_fog_and_water is true), enables low-lying undulating volumetric mist strata hovering over water channels, ice shelves, and barrow hollows in Entropica biomes (Sodium & Iris shader compatible). Default: true")
                .translation("entropica.configuration.biome_settings.enableBiomeVolumetricFog")
                .define("enableBiomeVolumetricFog", true);

        ENABLE_BIOME_WATER_EFFECTS = BUILDER.comment("If true (and enable_enhanced_biome_fog_and_water is true), enables custom biome water-surface optical reflections and 3D sub-surface Starlight Parallax effects (Sodium & Iris shader compatible). Default: true")
                .translation("entropica.configuration.biome_settings.enableBiomeWaterEffects")
                .define("enableBiomeWaterEffects", true);

        ENABLE_SHADERPACK_ADAPTIVE_ATTENUATION = BUILDER.comment("If true, automatically attenuates volumetric mist and water reflection/parallax alpha when an Iris or Oculus shaderpack is active so shader SSR water and HDR bloom never double-brighten. Default: true")
                .translation("entropica.configuration.biome_settings.enableShaderpackAdaptiveAttenuation")
                .define("enableShaderpackAdaptiveAttenuation", true);

        BIOME_FOG_THICKNESS_PERCENT = BUILDER.comment("Slider (0% - 250%) controlling how thick custom biome distance fog is. 0 = clear vanilla view distance, 100 = balanced default, 250 = extra-thick fog. Min: 0, Max: 250, Default: 100")
                .translation("entropica.configuration.biome_settings.biomeFogThicknessPercent")
                .defineInRange("biomeFogThicknessPercent", 100, 0, 250);

        BIOME_VOLUMETRIC_MIST_THICKNESS_PERCENT = BUILDER.comment("Slider (0% - 250%) controlling the opacity and height of low-lying rolling volumetric mist in Entropica biomes. 0 = off, 100 = balanced default, 250 = dense deep mist. Min: 0, Max: 250, Default: 100")
                .translation("entropica.configuration.biome_settings.biomeVolumetricMistThicknessPercent")
                .defineInRange("biomeVolumetricMistThicknessPercent", 100, 0, 250);

        BIOME_VOLUMETRIC_FOG_RENDER_DISTANCE_BLOCKS = BUILDER.comment("Slider (32 - 192 blocks) controlling the maximum horizontal distance at which volumetric biome fog banks render, allowing mist-shrouded biomes to be seen from afar before entering them. Min: 32, Max: 192, Default: 136")
                .translation("entropica.configuration.biome_settings.biomeVolumetricFogRenderDistanceBlocks")
                .defineInRange("biomeVolumetricFogRenderDistanceBlocks", 136, 32, 192);

        BIOME_VOLUMETRIC_FOG_QUALITY = BUILDER.comment("Slider (1 - 3) selecting the volumetric fog detail tier (1 = Fast, 2 = High Volumetric [Default], 3 = Ultra Volumetric). Min: 1, Max: 3, Default: 2")
                .translation("entropica.configuration.biome_settings.biomeVolumetricFogQuality")
                .defineInRange("biomeVolumetricFogQuality", 2, 1, 3);

        BIOME_WATER_EFFECT_INTENSITY_PERCENT = BUILDER.comment("Slider (0% - 250%) controlling the brightness and richness of custom biome water reflections and Astral starlight-sky water. 0 = off, 100 = balanced default, 250 = maximum vividness. Min: 0, Max: 250, Default: 100")
                .translation("entropica.configuration.biome_settings.biomeWaterEffectIntensityPercent")
                .defineInRange("biomeWaterEffectIntensityPercent", 100, 0, 250);

        ENABLE_BIOME_CLOUD_LIGHTNING = BUILDER.comment("If true (and enableBiomeCustomSky is true), enables multi-deck inter-cloud lightning discharges and storm-cloud illumination in storm/lightning Entropica biomes (Sodium & Iris shader compatible). Default: true")
                .translation("entropica.configuration.biome_settings.enableBiomeCloudLightning")
                .define("enableBiomeCloudLightning", true);

        ENABLE_BIOME_ECLIPSE_EFFECTS = BUILDER.comment("If true (and enableBiomeCustomSky is true), enables celestial-tracked solar/twilight eclipse umbral discs, Baily's beads, and coronal streamers in Eclipse Entropica biomes (Sodium & Iris shader compatible). Default: true")
                .translation("entropica.configuration.biome_settings.enableBiomeEclipseEffects")
                .define("enableBiomeEclipseEffects", true);

        ENABLE_BIOME_SUN_HIDING = BUILDER.comment("If true (and enableBiomeCustomSky is true), smoothly fades harsh vanilla sun glare and orange dawn/dusk horizon glare in sun-veiled or eclipsed Entropica biomes while keeping clear, cloud-free skies. Default: true")
                .translation("entropica.configuration.biome_settings.enableBiomeSunHiding")
                .define("enableBiomeSunHiding", true);

        BIOME_CLOUD_LIGHTNING_INTENSITY_PERCENT = BUILDER.comment("Slider (0% - 250%) controlling the brightness and glow strength of overhead cloud-to-cloud lightning arcs in Entropica biomes. 0 = off, 100 = balanced default, 250 = vivid supercell discharges. Min: 0, Max: 250, Default: 100")
                .translation("entropica.configuration.biome_settings.biomeCloudLightningIntensityPercent")
                .defineInRange("biomeCloudLightningIntensityPercent", 100, 0, 250);

        BIOME_ECLIPSE_EFFECT_INTENSITY_PERCENT = BUILDER.comment("Slider (0% - 250%) controlling the prominence and corona brightness of custom biome solar/twilight eclipses. 0 = off, 100 = balanced default, 250 = dramatic blazing corona. Min: 0, Max: 250, Default: 100")
                .translation("entropica.configuration.biome_settings.biomeEclipseEffectIntensityPercent")
                .defineInRange("biomeEclipseEffectIntensityPercent", 100, 0, 250);

        BIOME_SUN_HIDE_STRENGTH_PERCENT = BUILDER.comment("Slider (0% - 250%) scaling how strongly sun-veiled and eclipsed Entropica biomes fade raw sun glare in clear skies. 0 = vanilla sun always visible, 100 = biome default, 250 = rapid full sun occlusion. Min: 0, Max: 250, Default: 100")
                .translation("entropica.configuration.biome_settings.biomeSunHideStrengthPercent")
                .defineInRange("biomeSunHideStrengthPercent", 100, 0, 250);

        GEYSER_VOLUMETRIC_RENDER_LEVEL = BUILDER.comment("Slider (0 - 100) controlling geyser and fumarole steam/water rendering from Basic Particles Only (0) through Hybrid (1 - 69) to Full Volumetric Billowing Steam & Water Clouds (70 - 100). Min: 0, Max: 100, Default: 85")
                .translation("entropica.configuration.biome_settings.geyserVolumetricRenderLevel")
                .defineInRange("geyserVolumetricRenderLevel", 85, 0, 100);

        ENABLE_VOID_FISSURE_CARVER = BUILDER.comment("Master toggle for Entropica's custom Void-Cracked Alpine fissure carver (entropica:void_bedrock_fissure). Default: true")
                .translation("entropica.configuration.biome_settings.enableVoidFissureCarver")
                .define("enableVoidFissureCarver", true);

        VOID_FISSURE_FREQUENCY_PERCENT = BUILDER.comment("Percentage (0% - 250%) scaling how frequently deep Void Fissures carve through Void-Cracked Alpine peaks. 0 = disabled, 100 = default, 250 = dense rift networks. Min: 0, Max: 250, Default: 100")
                .translation("entropica.configuration.biome_settings.voidFissureFrequencyPercent")
                .defineInRange("voidFissureFrequencyPercent", 100, 0, 250);

        VOID_FISSURE_BREACH_BEDROCK = BUILDER.comment("When true, Void-Cracked Alpine fissures slice all the way through the world-bottom Bedrock layer (minY) into the open Void while keeping surrounding Flat/Vanilla Bedrock intact. When false, fissures stop at minY + 1. Default: true")
                .translation("entropica.configuration.biome_settings.voidFissureBreachBedrock")
                .define("voidFissureBreachBedrock", true);

        for (EntropicaBiome.ClimateZone zone : EntropicaBiome.ClimateZone.values()) {
            BUILDER.comment("Enable or disable natural generation for " + zone.getDisplayName())
                    .translation("entropica.configuration.biome_settings." + zone.getConfigKey())
                    .push(zone.getConfigKey());
            for (EntropicaBiome biome : EntropicaBiome.values()) {
                if (biome.getZone() == zone) {
                    ModConfigSpec.BooleanValue toggle = BUILDER.comment(biome.getConfigDescription())
                            .translation("entropica.configuration.biome_settings." + biome.getId())
                            .define(biome.getId(), true);
                    BIOME_TOGGLES.put(biome, toggle);
                }
            }
            BUILDER.pop();
        }
        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}