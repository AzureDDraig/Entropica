package ddraig.net.entropica.worldgen.biome;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.config.EntropicaBiome;
import ddraig.net.entropica.registry.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Central registration table for multi-noise climate rules and surface rules
 * across Entropica's 108 planned biomes.
 *
 * <p>Rules registered here automatically check both {@link EntropicaBiome#isEnabled()}
 * and live {@code Registry<Biome>} datapack presence before activating in a world,
 * so rules can be registered safely ahead of or alongside biome JSON creation.</p>
 */
public final class EntropicaBiomePlacements {
    public static final ResourceKey<Biome> BLUE_GLACIER_SHELF = key("blue_glacier_shelf");
    public static final ResourceKey<Biome> AURORAL_SKERRIES = key("auroral_skerries");
    public static final ResourceKey<Biome> FROST_BITE_FLOES = key("frost_bite_floes");
    public static final ResourceKey<Biome> CRYSTALLINE_PACK_ICE = key("crystalline_pack_ice");
    public static final ResourceKey<Biome> SILENT_FJORD = key("silent_fjord");
    public static final ResourceKey<Biome> STEAMING_SKERRIES = key("steaming_skerries");
    public static final ResourceKey<Biome> STATIC_ICE_PLAINS = key("static_ice_plains");
    public static final ResourceKey<Biome> BARROW_MOUND_TUNDRA = key("barrow_mound_tundra");
    public static final ResourceKey<Biome> NULL_FRINGE_BAY = key("null_fringe_bay");
    public static final ResourceKey<Biome> RADIANT_GLAZE_PLAINS = key("radiant_glaze_plains");
    public static final ResourceKey<Biome> STORM_SWEPT_ICEBERGS = key("storm_swept_icebergs");
    public static final ResourceKey<Biome> SPORE_GLAZED_PACK = key("spore_glazed_pack");
    public static final ResourceKey<Biome> MIRAGE_GLACIER = key("mirage_glacier");
    public static final ResourceKey<Biome> OASIS_FLOES = key("oasis_floes");
    public static final ResourceKey<Biome> DUST_CRUSTED_BERGS = key("dust_crusted_bergs");
    public static final ResourceKey<Biome> BLOOD_ICE_SHALLOWS = key("blood_ice_shallows");
    public static final ResourceKey<Biome> ASTRAL_SKERRIES = key("astral_skerries");
    public static final ResourceKey<Biome> AURA_GLAZED_PEAK = key("aura_glazed_peak");
    // --- Zone 2: Cold / Alpine / Boreal (Biomes 19-36) ---
    public static final ResourceKey<Biome> SILVER_PINE_TAIGA = key("silver_pine_taiga");
    public static final ResourceKey<Biome> CRAGGED_SCREE = key("cragged_scree");
    public static final ResourceKey<Biome> SHADED_RIDGE = key("shaded_ridge");
    public static final ResourceKey<Biome> VAPOROUS_ALPINE = key("vaporous_alpine");
    public static final ResourceKey<Biome> BOREAL_HEATH = key("boreal_heath");
    public static final ResourceKey<Biome> LIGHTNING_PEAK = key("lightning_peak");
    public static final ResourceKey<Biome> FROST_TOMB_BARROW = key("frost_tomb_barrow");
    public static final ResourceKey<Biome> VOID_CRACKED_ALPINE = key("void_cracked_alpine");
    public static final ResourceKey<Biome> LUMINOUS_CRAGS = key("luminous_crags");
    public static final ResourceKey<Biome> STORM_SWEPT_RIDGES = key("storm_swept_ridges");
    public static final ResourceKey<Biome> SPORE_WOOD_ALPINE = key("spore_wood_alpine");
    public static final ResourceKey<Biome> MIRAGE_CRAGS = key("mirage_crags");
    public static final ResourceKey<Biome> AMBER_PINE_VALE = key("amber_pine_vale");
    public static final ResourceKey<Biome> DUST_SCOURED_ALPINE = key("dust_scoured_alpine");
    public static final ResourceKey<Biome> BLOOD_STONE_RIDGES = key("blood_stone_ridges");
    public static final ResourceKey<Biome> ASTRAL_VALLEYS = key("astral_valleys");
    public static final ResourceKey<Biome> AURA_ALPINE = key("aura_alpine");
    public static final ResourceKey<Biome> COLD_ABYSSAL_CHASM = key("cold_abyssal_chasm");
    // --- Zone 3: Temperate / Plains / Forests (Biomes 37-58) ---
    public static final ResourceKey<Biome> MOSSY_MEADOW = key("mossy_meadow");
    public static final ResourceKey<Biome> WHISPERING_GROVE = key("whispering_grove");
    public static final ResourceKey<Biome> STATIC_STEPPE = key("static_steppe");
    public static final ResourceKey<Biome> BLIGHTED_ORCHARD = key("blighted_orchard");
    public static final ResourceKey<Biome> BARROW_HEATH = key("barrow_heath");
    public static final ResourceKey<Biome> VOID_TOUCHED_GRASSLANDS = key("void_touched_grasslands");
    public static final ResourceKey<Biome> RADIANT_FIELDS = key("radiant_fields");
    public static final ResourceKey<Biome> STORM_SWEPT_PLAINS = key("storm_swept_plains");
    public static final ResourceKey<Biome> SPORE_ORCHARD = key("spore_orchard");
    public static final ResourceKey<Biome> SHIMMERING_GLADE = key("shimmering_glade");
    public static final ResourceKey<Biome> AMBER_GLADE = key("amber_glade");
    public static final ResourceKey<Biome> DUST_SILT_HEATH = key("dust_silt_heath");
    public static final ResourceKey<Biome> CRIMSON_ORCHARD = key("crimson_orchard");
    public static final ResourceKey<Biome> ASTRAL_GROVE = key("astral_grove");

    public static final List<ResourceKey<Biome>> ALL_ENTROPICA_BIOMES = List.of(
            BLUE_GLACIER_SHELF,
            AURORAL_SKERRIES,
            FROST_BITE_FLOES,
            CRYSTALLINE_PACK_ICE,
            SILENT_FJORD,
            STEAMING_SKERRIES,
            STATIC_ICE_PLAINS,
            BARROW_MOUND_TUNDRA,
            NULL_FRINGE_BAY,
            RADIANT_GLAZE_PLAINS,
            STORM_SWEPT_ICEBERGS,
            SPORE_GLAZED_PACK,
            MIRAGE_GLACIER,
            OASIS_FLOES,
            DUST_CRUSTED_BERGS,
            BLOOD_ICE_SHALLOWS,
            ASTRAL_SKERRIES,
            AURA_GLAZED_PEAK,
            SILVER_PINE_TAIGA,
            CRAGGED_SCREE,
            SHADED_RIDGE,
            VAPOROUS_ALPINE,
            BOREAL_HEATH,
            LIGHTNING_PEAK,
            FROST_TOMB_BARROW,
            VOID_CRACKED_ALPINE,
            LUMINOUS_CRAGS,
            STORM_SWEPT_RIDGES,
            SPORE_WOOD_ALPINE,
            MIRAGE_CRAGS,
            AMBER_PINE_VALE,
            DUST_SCOURED_ALPINE,
            BLOOD_STONE_RIDGES,
            ASTRAL_VALLEYS,
            AURA_ALPINE,
            COLD_ABYSSAL_CHASM,
            MOSSY_MEADOW,
            WHISPERING_GROVE,
            STATIC_STEPPE,
            BLIGHTED_ORCHARD,
            BARROW_HEATH,
            VOID_TOUCHED_GRASSLANDS,
            RADIANT_FIELDS,
            STORM_SWEPT_PLAINS,
            SPORE_ORCHARD,
            SHIMMERING_GLADE,
            AMBER_GLADE,
            DUST_SILT_HEATH,
            CRIMSON_ORCHARD,
            ASTRAL_GROVE
    );

    private static final Map<EntropicaBiome, BiomePlacementRule> RULES = new EnumMap<>(EntropicaBiome.class);
    private static boolean initialized = false;

    private EntropicaBiomePlacements() {}

    private static ResourceKey<Biome> key(String path) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path));
    }

    public static synchronized void registerAll() {
        if (initialized) {
            return;
        }
        initialized = true;

        // =========================================================================
        // BIOME #1 — 2.1 Blue-Glacier Shelf (Overworld | Glacial + Aegis | Rare)
        // Spec: Very High coastal-shelf transition, Low Erosion (sheer vertical cliffs),
        //       High Weirdness (stepped ice terraces), Frozen/Icy temperature.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.BLUE_GLACIER_SHELF)
                .dimension(LevelStem.OVERWORLD)
                // Positive high-weirdness stepped coastal ice cliffs
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(EntropicaClimatePresets.CONT_COASTAL_SHELF)
                        .erosion(EntropicaClimatePresets.EROSION_SHEER_CLIFFS)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_POSITIVE)
                        .build())
                // Negative high-weirdness stepped coastal ice cliffs
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(EntropicaClimatePresets.CONT_COASTAL_SHELF)
                        .erosion(EntropicaClimatePresets.EROSION_SHEER_CLIFFS)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_NEGATIVE)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.ifTrue(
                                                    SurfaceRules.waterBlockCheck(-1, 0),
                                                    blueIce
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            blueIce
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.ifTrue(
                                                    SurfaceRules.yBlockCheck(VerticalAnchor.absolute(58), 0),
                                                    blueIce
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            packedIce
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #2 — 2.2 Auroral Skerries (Overworld | Aurora + Vapor | Uncommon)
        // Spec: Low coastal island clusters (-0.32..-0.08), High flat ice-worn islets (0.25..1.0),
        //       Medium fragmented coastline weirdness (+/-0.05..0.40), Polar/Icy temperature.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.AURORAL_SKERRIES)
                .dimension(LevelStem.OVERWORLD)
                // Positive medium-weirdness fragmented coastal archipelago islets
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.32F, -0.08F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_MID_POSITIVE)
                        .build())
                // Negative medium-weirdness fragmented coastal archipelago islets
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.32F, -0.08F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_MID_NEGATIVE)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel", () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));
                    SurfaceRules.RuleSource glimmerIce = SurfaceRules.state(
                            resolveRegisteredBlockState("glimmer_ice", () -> ModBlocks.GLIMMER_ICE.get(), Blocks.PACKED_ICE));
                    SurfaceRules.RuleSource basaltSubfloor = SurfaceRules.state(Blocks.BASALT.defaultBlockState());

                    SurfaceRules.ConditionSource aboveChannelBed = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(58), 0);
                    SurfaceRules.ConditionSource belowHighGround = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(69), 0));
                    SurfaceRules.ConditionSource shorelineBand = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(66), 0));

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.ifTrue(
                                    aboveChannelBed,
                                    SurfaceRules.ifTrue(
                                            belowHighGround,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.ON_FLOOR,
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(
                                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                                            SurfaceRules.ifTrue(
                                                                                    shorelineBand,
                                                                                    SurfaceRules.ifTrue(
                                                                                            SurfaceRules.noiseCondition(Noises.ICE, 0.35D, 1.0D),
                                                                                            glimmerIce
                                                                                    )
                                                                            )
                                                                    ),
                                                                    coarseGravel
                                                            )
                                                    ),
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.UNDER_FLOOR,
                                                            coarseGravel
                                                    ),
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                                            basaltSubfloor
                                                    )
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #3 — 2.3 Frost-Bite Floes (Overworld | Glacial + Blight | Rare)
        // Spec: Low coastal swamp/floe transition (-0.28..-0.06), Very High flat sea-level
        //       erosion (0.45..1.0), High blocky pack-ice weirdness (+/-0.40..1.0),
        //       Wet/Humid coastal swamp humidity (0.10..1.0), Polar/Icy temperature.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.FROST_BITE_FLOES)
                .dimension(LevelStem.OVERWORLD)
                // Positive high-weirdness blocky pack-ice floe sheets
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(0.10F, 1.0F)
                        .continentalness(-0.28F, -0.06F)
                        .erosion(EntropicaClimatePresets.EROSION_FLATS)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_POSITIVE)
                        .build())
                // Negative high-weirdness blocky pack-ice floe sheets
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(0.10F, 1.0F)
                        .continentalness(-0.28F, -0.06F)
                        .erosion(EntropicaClimatePresets.EROSION_FLATS)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_NEGATIVE)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource blightedPackedIce = SurfaceRules.state(
                            resolveBlock("blighted_packed_ice", Blocks.PACKED_ICE).defaultBlockState());
                    SurfaceRules.RuleSource rottenIce = SurfaceRules.state(
                            resolveBlock("rotten_ice", Blocks.ICE).defaultBlockState());
                    SurfaceRules.RuleSource mud = SurfaceRules.state(Blocks.MUD.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());

                    SurfaceRules.ConditionSource atOrAbove61 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(61), 0);
                    SurfaceRules.ConditionSource below67 = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(67), 0));
                    SurfaceRules.ConditionSource below61 = SurfaceRules.not(atOrAbove61);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            atOrAbove61,
                                            SurfaceRules.ifTrue(
                                                    below67,
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(
                                                                    SurfaceRules.ON_FLOOR,
                                                                    SurfaceRules.sequence(
                                                                            SurfaceRules.ifTrue(
                                                                                    SurfaceRules.noiseCondition(Noises.ICE, 0.25D, 1.0D),
                                                                                    rottenIce
                                                                            ),
                                                                            blightedPackedIce
                                                                    )
                                                            ),
                                                            SurfaceRules.ifTrue(
                                                                    SurfaceRules.UNDER_FLOOR,
                                                                    blightedPackedIce
                                                            )
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            below61,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.ON_FLOOR,
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(
                                                                            SurfaceRules.noiseCondition(Noises.ICE, 0.20D, 1.0D),
                                                                            clay
                                                                    ),
                                                                    mud
                                                            )
                                                    ),
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.UNDER_FLOOR,
                                                            mud
                                                    )
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #4 — 2.4 Crystalline Pack-Ice (Overworld | Aegis + Aurora | Rare)
        // Spec: High inland mountain valleys (0.09..0.88, strictly > 0.08 so 100% disjoint
        //       from Biomes 1, 2, and 3), Medium rolling snowfields (-0.35..0.15),
        //       High crystalline-spire weirdness (+/-0.40..1.0), Polar/Icy temperature.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.CRYSTALLINE_PACK_ICE)
                .dimension(LevelStem.OVERWORLD)
                // Positive high-weirdness inland crystalline snowfield valleys
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.09F, 0.88F)
                        .erosion(-0.35F, 0.15F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_POSITIVE)
                        .build())
                // Negative high-weirdness inland crystalline snowfield valleys
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.09F, 0.88F)
                        .erosion(-0.35F, 0.15F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_NEGATIVE)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.ConditionSource blueIceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.30D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.ifTrue(
                                                    SurfaceRules.waterBlockCheck(-1, 0),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(blueIceBand, blueIce),
                                                            snowBlock
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(blueIceBand, blueIce),
                                                    packedIce
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            packedIce
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #5 — 2.5 Silent Fjord (Overworld | Eclipse + Glacial | Rare)
        // Spec: Inland glacial fjord chasms (0.09..0.45, strictly > 0.08 so 100% disjoint
        //       from coastal Biomes 1–3), Sheer vertical basalt cliffs (-1.0..-0.375,
        //       100% disjoint from Biome 4's -0.35..0.15), High weirdness (+/-0.40..1.0),
        //       Polar/Icy temperature.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.SILENT_FJORD)
                .dimension(LevelStem.OVERWORLD)
                // Positive high-weirdness sheer basalt fjord cliffs
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.09F, 0.45F)
                        .erosion(EntropicaClimatePresets.EROSION_SHEER_CLIFFS)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_POSITIVE)
                        .build())
                // Negative high-weirdness sheer basalt fjord cliffs
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.09F, 0.45F)
                        .erosion(EntropicaClimatePresets.EROSION_SHEER_CLIFFS)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_NEGATIVE)
                        .build())
                .surfaceRule(() -> {
                    BlockState blueFrozenMoss = resolveBlock("blue_frozen_moss", Blocks.MOSS_BLOCK).defaultBlockState();
                    BlockState basaltColumn = resolveBlock("basalt_column", Blocks.BASALT).defaultBlockState();
                    BlockState basalt = Blocks.BASALT.defaultBlockState();
                    BlockState smoothBasalt = Blocks.SMOOTH_BASALT.defaultBlockState();
                    BlockState gravel = Blocks.GRAVEL.defaultBlockState();

                    SurfaceRules.RuleSource blueFrozenMossRule = SurfaceRules.state(blueFrozenMoss);
                    SurfaceRules.RuleSource basaltColumnRule = SurfaceRules.state(basaltColumn);
                    SurfaceRules.RuleSource basaltRule = SurfaceRules.state(basalt);
                    SurfaceRules.RuleSource smoothBasaltRule = SurfaceRules.state(smoothBasalt);
                    SurfaceRules.RuleSource gravelRule = SurfaceRules.state(gravel);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.noiseCondition(Noises.ICE, -0.18D, 0.18D),
                                                            basaltRule
                                                    ),
                                                    basaltColumnRule
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(
                                                                            SurfaceRules.noiseCondition(Noises.ICE, 0.22D, 1.0D),
                                                                            blueFrozenMossRule
                                                                    ),
                                                                    basaltRule
                                                            )
                                                    ),
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.noiseCondition(Noises.ICE, 0.15D, 1.0D),
                                                            gravelRule
                                                    ),
                                                    smoothBasaltRule
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            smoothBasaltRule
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            basaltRule
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #6 — 2.6 Steaming Skerries (Overworld | Vapor + Glacial | Uncommon)
        // Spec: Coastal shelves & shallow hot pools (-0.055..0.08, strictly > -0.06 so
        //       100% disjoint from Biomes 2 & 3, and < 0.09 so disjoint from Biomes 4 & 5),
        //       Flat ice-worn coastal shelves (0.25..1.0, disjoint from Biome 1's -1.0..-0.375),
        //       Medium skerry weirdness (+/-0.05..0.39, disjoint from +/-0.40..1.0),
        //       Polar/Icy temperature.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.STEAMING_SKERRIES)
                .dimension(LevelStem.OVERWORLD)
                // Positive medium-weirdness coastal steaming ice shelves & thermal pools
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.055F, 0.08F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(0.05F, 0.39F)
                        .build())
                // Negative medium-weirdness coastal steaming ice shelves & thermal pools
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.055F, 0.08F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.39F, -0.05F)
                        .build())
                .surfaceRule(() -> {
                    BlockState steamingIce = resolveBlock("steaming_ice", Blocks.BLUE_ICE).defaultBlockState();
                    BlockState steamingSpringStone = resolveBlock("steaming_spring_stone", Blocks.BASALT).defaultBlockState();
                    BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
                    BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
                    BlockState basalt = Blocks.BASALT.defaultBlockState();

                    SurfaceRules.RuleSource steamingIceRule = SurfaceRules.state(steamingIce);
                    SurfaceRules.RuleSource steamingSpringStoneRule = SurfaceRules.state(steamingSpringStone);
                    SurfaceRules.RuleSource blueIceRule = SurfaceRules.state(blueIce);
                    SurfaceRules.RuleSource packedIceRule = SurfaceRules.state(packedIce);
                    SurfaceRules.RuleSource basaltRule = SurfaceRules.state(basalt);

                    SurfaceRules.ConditionSource atOrAbove58 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(58), 0);
                    SurfaceRules.ConditionSource below69 = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(69), 0));
                    SurfaceRules.ConditionSource steamingIceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.20D, 1.0D);
                    SurfaceRules.ConditionSource thermalSpringBand = SurfaceRules.noiseCondition(Noises.ICE, -1.0D, -0.32D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            atOrAbove58,
                                            SurfaceRules.ifTrue(
                                                    below69,
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(
                                                                    SurfaceRules.ON_FLOOR,
                                                                    SurfaceRules.sequence(
                                                                            SurfaceRules.ifTrue(thermalSpringBand, steamingSpringStoneRule),
                                                                            SurfaceRules.ifTrue(steamingIceBand, steamingIceRule),
                                                                            blueIceRule
                                                                    )
                                                            ),
                                                            SurfaceRules.ifTrue(
                                                                    SurfaceRules.UNDER_FLOOR,
                                                                    packedIceRule
                                                            ),
                                                            SurfaceRules.ifTrue(
                                                                    SurfaceRules.DEEP_UNDER_FLOOR,
                                                                    basaltRule
                                                            )
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(atOrAbove58, blueIceRule),
                                                    basaltRule
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(atOrAbove58, packedIceRule),
                                                    basaltRule
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            basaltRule
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #7 — 2.7 Static Ice-Plains (Overworld | Lightning + Glacial | Uncommon)
        // Spec: Medium inland plains (0.09..0.65, strictly > 0.08 so 100% disjoint from
        //       coastal Biomes 1, 2, 3, and 6), High smooth wind-swept plains erosion
        //       (0.25..1.0, strictly > 0.15 so 100% disjoint from Biome 4's -0.35..0.15
        //       and Biome 5's -1.0..-0.375), Low uniform flat weirdness (-0.35..0.35,
        //       disjoint from +/-0.40..1.0), Polar/Icy temperature.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.STATIC_ICE_PLAINS)
                .dimension(LevelStem.OVERWORLD)
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.09F, 0.65F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.35F, 0.35F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource fulguriteIce = SurfaceRules.state(
                            resolveBlock("fulgurite_ice", Blocks.PACKED_ICE).defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.ConditionSource fulguriteIceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.32D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.ifTrue(
                                                    SurfaceRules.waterBlockCheck(-1, 0),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(fulguriteIceBand, fulguriteIce),
                                                            snowBlock
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            packedIce
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            packedIce
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #8 — 2.8 Barrow-Mound Tundra (Overworld | Barrow + Glacial | Rare)
        // Spec: Rolling inland barrow hills (0.09..0.75, strictly > 0.08 so 100% disjoint
        //       from coastal Biomes 1, 2, 3, and 6), Rolling tundra erosion (0.18..1.0,
        //       strictly > 0.15 so 100% disjoint from Biome 4's -0.35..0.15 and Biome 5's
        //       -1.0..-0.375), High mound weirdness (+/-0.40..1.0, strictly disjoint from
        //       Biome 7's -0.35..0.35), Polar/Icy temperature.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.BARROW_MOUND_TUNDRA)
                .dimension(LevelStem.OVERWORLD)
                // Positive high-weirdness rolling barrow hills
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.09F, 0.75F)
                        .erosion(0.18F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_POSITIVE)
                        .build())
                // Negative high-weirdness rolling barrow hills
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.09F, 0.75F)
                        .erosion(0.18F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_NEGATIVE)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource necroticSoil = SurfaceRules.state(
                            resolveBlock("necrotic_soil", Blocks.PODZOL).defaultBlockState());
                    SurfaceRules.RuleSource barrowMoss = SurfaceRules.state(
                            resolveBlock("barrow_moss", Blocks.MOSS_BLOCK).defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource deepslate = SurfaceRules.state(Blocks.DEEPSLATE.defaultBlockState());

                    SurfaceRules.ConditionSource necroticSurfaceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.18D, 1.0D);
                    SurfaceRules.ConditionSource barrowMossBand = SurfaceRules.noiseCondition(Noises.ICE, -1.0D, -0.52D);
                    SurfaceRules.ConditionSource necroticSubfloorBand = SurfaceRules.noiseCondition(Noises.ICE, 0.12D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.ifTrue(
                                                    SurfaceRules.waterBlockCheck(-1, 0),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(necroticSurfaceBand, necroticSoil),
                                                            SurfaceRules.ifTrue(barrowMossBand, barrowMoss),
                                                            snowBlock
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(necroticSubfloorBand, necroticSoil),
                                                    coarseDirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            deepslate
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #9 — 2.9 Null-Fringe Bay (Overworld | Null-U + Glacial | Legendary)
        // Spec: Coastal rift bays (-0.055..0.08, strictly > -0.06 so 100% disjoint
        //       from Biomes 2 & 3, and < 0.09 so disjoint from inland Biomes 4, 5, 7, 8),
        //       Smooth coastal bay erosion (0.25..1.0, strictly > -0.375 so disjoint from
        //       Biome 1), High rift weirdness (+/-0.40..1.0, strictly outside Biome 6's
        //       +/-0.05..0.39), Polar/Icy temperature.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.NULL_FRINGE_BAY)
                .dimension(LevelStem.OVERWORLD)
                // Positive high-weirdness coastal rift bays
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.055F, 0.08F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_POSITIVE)
                        .build())
                // Negative high-weirdness coastal rift bays
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.055F, 0.08F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_NEGATIVE)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource voidSand = SurfaceRules.state(
                            resolveBlock("void_sand", Blocks.SAND).defaultBlockState());
                    SurfaceRules.RuleSource voidSandTurf = SurfaceRules.state(
                            resolveBlock("void_sand_turf", Blocks.SNOW_BLOCK).defaultBlockState());
                    SurfaceRules.RuleSource voidStone = SurfaceRules.state(
                            resolveBlock("void_stone", Blocks.DEEPSLATE).defaultBlockState());
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());

                    SurfaceRules.ConditionSource atOrAbove66 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(66), 0);
                    SurfaceRules.ConditionSource below66 = SurfaceRules.not(atOrAbove66);
                    SurfaceRules.ConditionSource atOrAbove59 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(59), 0);
                    SurfaceRules.ConditionSource below59 = SurfaceRules.not(atOrAbove59);
                    SurfaceRules.ConditionSource atOrAbove64 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(64), 0);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    // Upper coastal shelf (Y >= 66)
                                    SurfaceRules.ifTrue(
                                            atOrAbove66,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.ON_FLOOR,
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(
                                                                            SurfaceRules.noiseCondition(Noises.ICE, 0.18D, 1.0D),
                                                                            blueIce
                                                                    ),
                                                                    SurfaceRules.ifTrue(
                                                                            SurfaceRules.noiseCondition(Noises.ICE, -0.25D, 0.18D),
                                                                            voidSandTurf
                                                                    ),
                                                                    snowBlock
                                                            )
                                                    ),
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.UNDER_FLOOR,
                                                            packedIce
                                                    ),
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                                            voidStone
                                                    )
                                            )
                                    ),
                                    // Shoreline & shallow bay (59 <= Y < 66)
                                    SurfaceRules.ifTrue(
                                            atOrAbove59,
                                            SurfaceRules.ifTrue(
                                                    below66,
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(
                                                                    SurfaceRules.ON_FLOOR,
                                                                    SurfaceRules.sequence(
                                                                            SurfaceRules.ifTrue(
                                                                                    SurfaceRules.waterBlockCheck(-1, 0),
                                                                                    SurfaceRules.ifTrue(
                                                                                            atOrAbove64,
                                                                                            SurfaceRules.sequence(
                                                                                                    SurfaceRules.ifTrue(
                                                                                                            SurfaceRules.noiseCondition(Noises.ICE, 0.25D, 1.0D),
                                                                                                            voidSandTurf
                                                                                                    ),
                                                                                                    voidSand
                                                                                            )
                                                                                    )
                                                                            ),
                                                                            voidSand
                                                                    )
                                                            ),
                                                            SurfaceRules.ifTrue(
                                                                    SurfaceRules.UNDER_FLOOR,
                                                                    voidSand
                                                            ),
                                                            SurfaceRules.ifTrue(
                                                                    SurfaceRules.DEEP_UNDER_FLOOR,
                                                                    voidStone
                                                            )
                                                    )
                                            )
                                    ),
                                    // Deep bay floor (Y < 59)
                                    SurfaceRules.ifTrue(
                                            below59,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, voidStone),
                                                    SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, voidStone),
                                                    SurfaceRules.ifTrue(SurfaceRules.DEEP_UNDER_FLOOR, voidStone)
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #10 — 2.10 Radiant Glaze-Plains (Overworld | Vitae + Aurora | Rare)
        // Spec: Sun-lit inland polar oasis plains, 100% 6D-disjoint from Biomes 1–9:
        //   - Slice 1: continentalness 0.09..0.65 (> 0.08 coastal Biomes 1,2,3,6,9),
        //              erosion 0.16..0.24 (> 0.15 Biomes 4,5 and < 0.25 Biome 7),
        //              weirdness -0.39..0.39 (strictly inside +/-0.40..1.0 of Biome 8).
        //   - Slice 2: continentalness 0.66..1.0 (> 0.65 Biome 7 and coastal Biomes 1,2,3,5,6,9),
        //              erosion 0.25..1.0 (> 0.15 Biome 4),
        //              weirdness -0.39..0.39 (strictly inside +/-0.40..1.0 of Biome 8).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.RADIANT_GLAZE_PLAINS)
                .dimension(LevelStem.OVERWORLD)
                // Slice 1: Gently rolling mid-inland sun-glazed polar plains
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.09F, 0.65F)
                        .erosion(0.16F, 0.24F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.39F, 0.39F)
                        .build())
                // Slice 2: Far-inland flat sun-glazed oasis plains
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.66F, 1.0F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.39F, 0.39F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource radiantSnow = SurfaceRules.state(
                            resolveBlock("radiant_snow_block", Blocks.SNOW_BLOCK).defaultBlockState());
                    SurfaceRules.RuleSource radiantGlazeIce = SurfaceRules.state(
                            resolveBlock("radiant_glaze_ice", Blocks.PACKED_ICE).defaultBlockState());
                    SurfaceRules.RuleSource vitaeSpringStone = SurfaceRules.state(
                            resolveBlock("vitae_spring_stone", Blocks.CALCITE).defaultBlockState());
                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());

                    SurfaceRules.ConditionSource glazeIceStreakBand = SurfaceRules.noiseCondition(Noises.ICE, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource oasisMeadowBand = SurfaceRules.noiseCondition(Noises.ICE, -0.22D, 0.34D);
                    SurfaceRules.ConditionSource springStoneVeinBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.48D, 1.0D);
                    SurfaceRules.ConditionSource deepSpringStoneBand = SurfaceRules.noiseCondition(Noises.ICE, 0.08D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(glazeIceStreakBand, radiantGlazeIce),
                                                                    SurfaceRules.ifTrue(springStoneVeinBand, vitaeSpringStone),
                                                                    SurfaceRules.ifTrue(oasisMeadowBand, grassBlock),
                                                                    radiantSnow
                                                            )
                                                    ),
                                                    // Submerged shallow lake/spring floors
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(deepSpringStoneBand, vitaeSpringStone),
                                                            calcite
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(oasisMeadowBand, dirt),
                                                    SurfaceRules.ifTrue(glazeIceStreakBand, vitaeSpringStone),
                                                    calcite
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(deepSpringStoneBand, vitaeSpringStone),
                                                    calcite
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #11 — 2.11 Storm-Swept Icebergs (Overworld | Storm + Glacial | Uncommon)
        // Spec: Deep polar ocean (-0.85..-0.36, strictly < -0.32 so 100% disjoint from
        //       all Biomes #1-#10!), open wind-scoured ocean erosion (0.25..1.0),
        //       weirdness (-0.39..0.39), Polar/Icy temperature.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.STORM_SWEPT_ICEBERGS)
                .dimension(LevelStem.OVERWORLD)
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.85F, -0.36F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.39F, 0.39F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource fulguriteIce = SurfaceRules.state(
                            resolveBlock("fulgurite_ice", Blocks.BLUE_ICE).defaultBlockState());
                    SurfaceRules.RuleSource zephyrIce = SurfaceRules.state(
                            resolveBlock("zephyr_ice", Blocks.PACKED_ICE).defaultBlockState());
                    SurfaceRules.RuleSource fulguriteBlock = SurfaceRules.state(
                            resolveBlock("fulgurite_block", Blocks.DEEPSLATE).defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());
                    SurfaceRules.RuleSource deepslate = SurfaceRules.state(Blocks.DEEPSLATE.defaultBlockState());

                    SurfaceRules.ConditionSource fulguriteStreakBand = SurfaceRules.noiseCondition(Noises.ICE, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource zephyrStreakBand = SurfaceRules.noiseCondition(Noises.ICE, 0.06D, 0.34D);
                    SurfaceRules.ConditionSource blueIceStreakBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.28D, 1.0D);
                    SurfaceRules.ConditionSource seabedFulguritePatch = SurfaceRules.noiseCondition(Noises.ICE, 0.32D, 1.0D);
                    SurfaceRules.ConditionSource seabedDeepslatePatch = SurfaceRules.noiseCondition(Noises.ICE, -1.0D, -0.25D);
                    SurfaceRules.ConditionSource atOrAbove62 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    // Above water: streaks of fulgurite_ice, zephyr_ice, blue_ice & snow_block
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(fulguriteStreakBand, fulguriteIce),
                                                                    SurfaceRules.ifTrue(zephyrStreakBand, zephyrIce),
                                                                    SurfaceRules.ifTrue(blueIceStreakBand, blueIce),
                                                                    snowBlock
                                                            )
                                                    ),
                                                    // Submerged ocean floor: fulgurite_block patches, deepslate & gravel
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(seabedFulguritePatch, fulguriteBlock),
                                                            SurfaceRules.ifTrue(seabedDeepslatePatch, deepslate),
                                                            gravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(atOrAbove62, packedIce),
                                                    gravel
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(atOrAbove62, blueIce),
                                                    deepslate
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #12 — 2.12 Spore-Glazed Pack (Overworld | Spore + Glacial | Uncommon)
        // Spec: Sheltered coastal bay borders & pack-ice mouths, 100% 6D-disjoint from Biomes #1-#11:
        //   - Slice 1: continentalness -0.35..0.08 (> -0.36 Biome #11 and < 0.09 Biomes #4,#5,#7,#8,#10),
        //              erosion -0.36..0.24 (> -0.375 Biome #1 and < 0.25 Biomes #2,#3,#6,#9),
        //              weirdness -0.39..0.39.
        //   - Slice 2: continentalness -0.35..0.08, erosion 0.25..1.0,
        //              weirdness -0.045..0.045 (strictly inside -0.05..0.05 so disjoint from Biomes #2,#6,#3,#9).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.SPORE_GLAZED_PACK)
                .dimension(LevelStem.OVERWORLD)
                // Slice 1: Sheltered Coastal Bay Valleys & Lagoon Margins
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.35F, 0.08F)
                        .erosion(-0.36F, 0.24F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.39F, 0.39F)
                        .build())
                // Slice 2: Flat Sea-Level Coastal Bay Channels & Pack-Ice Mouths
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.35F, 0.08F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.045F, 0.045F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource frozenSporeMoss = SurfaceRules.state(
                            resolveBlock("frozen_spore_moss", Blocks.MOSS_BLOCK).defaultBlockState());
                    SurfaceRules.RuleSource sporeGlazedIce = SurfaceRules.state(
                            resolveBlock("spore_glazed_ice", Blocks.PACKED_ICE).defaultBlockState());
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource mud = SurfaceRules.state(Blocks.MUD.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());

                    SurfaceRules.ConditionSource frozenSporeMossBand = SurfaceRules.noiseCondition(Noises.ICE, -0.18D, 0.38D);
                    SurfaceRules.ConditionSource sporeGlazedIceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.38D, 1.0D);
                    SurfaceRules.ConditionSource blueIceSurfaceBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.30D, 1.0D);

                    SurfaceRules.ConditionSource above61 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0);
                    SurfaceRules.ConditionSource atOrAbove59 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(59), 0);
                    SurfaceRules.ConditionSource bayGlazedIceShelfBand = SurfaceRules.noiseCondition(Noises.ICE, 0.42D, 1.0D);
                    SurfaceRules.ConditionSource bayClayBand = SurfaceRules.noiseCondition(Noises.ICE, 0.12D, 0.42D);
                    SurfaceRules.ConditionSource bayGravelBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.25D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    // Above water: alternating cushions of frozen_spore_moss, spore_glazed_ice, blue_ice & snow_block
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(sporeGlazedIceBand, sporeGlazedIce),
                                                                    SurfaceRules.ifTrue(frozenSporeMossBand, frozenSporeMoss),
                                                                    SurfaceRules.ifTrue(blueIceSurfaceBand, blueIce),
                                                                    snowBlock
                                                            )
                                                    ),
                                                    // Submerged shallow bay floor: mud, clay, gravel & occasional spore_glazed_ice shelves
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(atOrAbove59, SurfaceRules.ifTrue(bayGlazedIceShelfBand, sporeGlazedIce)),
                                                            SurfaceRules.ifTrue(bayClayBand, clay),
                                                            SurfaceRules.ifTrue(bayGravelBand, gravel),
                                                            mud
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            above61,
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(frozenSporeMossBand, coarseDirt),
                                                                    packedIce
                                                            )
                                                    ),
                                                    SurfaceRules.ifTrue(bayClayBand, clay),
                                                    mud
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(above61, packedIce),
                                                    gravel
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #13 — 2.13 Mirage Glacier (Overworld | Mirage + Glacial | Rare)
        // Spec: Inland U-shaped desert-glacier valleys & far-inland shelf pockets,
        //       100% 6D-disjoint from Biomes #1-#12:
        //   - Point 1: continentalness 0.09..1.0 (> 0.08 coastal Biomes #1,2,3,6,9,11,12),
        //              erosion -0.35..0.15 (> -0.375 Biome #5 and < 0.16 Biomes #7,8,10),
        //              weirdness -0.39..0.39 (strictly inside +/-0.40..1.0 of Biome #4).
        //   - Point 2: continentalness 0.89..1.0 (> 0.88 Biome #4 & > 0.75 Biomes #5,8),
        //              erosion -0.35..1.0, weirdness 0.40..1.0 (outside Biome #10's -0.39..0.39).
        //   - Point 3: continentalness 0.89..1.0, erosion -0.35..1.0, weirdness -1.0..-0.40.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.MIRAGE_GLACIER)
                .dimension(LevelStem.OVERWORLD)
                // Point 1: Inland Glacier-Carved U-Shaped Valleys
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.09F, 1.0F)
                        .erosion(-0.35F, 0.15F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.39F, 0.39F)
                        .build())
                // Point 2: +High Weirdness Deep Far-Inland Desert-Glacier Shelf Pockets
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.89F, 1.0F)
                        .erosion(-0.35F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(0.40F, 1.0F)
                        .build())
                // Point 3: -High Weirdness Deep Far-Inland Desert-Glacier Shelf Pockets
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.89F, 1.0F)
                        .erosion(-0.35F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-1.0F, -0.40F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource glassSand = SurfaceRules.state(
                            resolveBlock("glass_sand", Blocks.SAND).defaultBlockState());
                    SurfaceRules.RuleSource glassSandstone = SurfaceRules.state(
                            resolveBlock("glass_sandstone", Blocks.SANDSTONE).defaultBlockState());
                    SurfaceRules.RuleSource mirageIce = SurfaceRules.state(
                            resolveBlock("mirage_ice", Blocks.BLUE_ICE).defaultBlockState());
                    SurfaceRules.RuleSource redSand = SurfaceRules.state(Blocks.RED_SAND.defaultBlockState());
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());

                    SurfaceRules.ConditionSource outerDuneSurfaceBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.18D, 1.0D);
                    SurfaceRules.ConditionSource outerDuneIceBand = SurfaceRules.noiseCondition(Noises.ICE, -1.0D, -0.24D);
                    SurfaceRules.ConditionSource redSandAccentBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.58D, 1.0D);
                    SurfaceRules.ConditionSource mirageIceTroughBand = SurfaceRules.noiseCondition(Noises.ICE, 0.24D, 1.0D);
                    SurfaceRules.ConditionSource deepTroughBlueIceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.0D, 1.0D);

                    SurfaceRules.RuleSource duneTopSurface = SurfaceRules.sequence(
                            SurfaceRules.ifTrue(redSandAccentBand, redSand),
                            glassSand
                    );

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    // Steep valley walls or outer desert-glacier dune bands
                                                                    SurfaceRules.ifTrue(SurfaceRules.steep(), duneTopSurface),
                                                                    SurfaceRules.ifTrue(outerDuneSurfaceBand, duneTopSurface),
                                                                    SurfaceRules.ifTrue(outerDuneIceBand, duneTopSurface),
                                                                    // Central glacier trough: alternating mirage_ice & blue_ice
                                                                    SurfaceRules.ifTrue(mirageIceTroughBand, mirageIce),
                                                                    blueIce
                                                            )
                                                    ),
                                                    glassSandstone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(SurfaceRules.steep(), glassSandstone),
                                                    SurfaceRules.ifTrue(outerDuneSurfaceBand, glassSandstone),
                                                    SurfaceRules.ifTrue(outerDuneIceBand, glassSandstone),
                                                    packedIce
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(SurfaceRules.steep(), glassSandstone),
                                                    SurfaceRules.ifTrue(outerDuneSurfaceBand, glassSandstone),
                                                    SurfaceRules.ifTrue(outerDuneIceBand, glassSandstone),
                                                    SurfaceRules.ifTrue(deepTroughBlueIceBand, blueIce),
                                                    glassSandstone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            glassSandstone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #14 — 2.14 Oasis Floes (Overworld | Oasis + Glacial | Uncommon)
        // Spec: Sheltered warm-spring inland polar basin valleys & carved spring valleys,
        //       100% 6D-disjoint from ALL Biomes #1-#13:
        //   - Slice 1 (+High Weirdness Inland Basin Valleys):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness 0.76..0.88 (> 0.75 Biome #8
        //       & < 0.89 Biome #13), erosion 0.16..1.0 (> 0.15 Biomes #4,#5,#13),
        //       DEPTH_SURFACE_AND_FLOOR, weirdness 0.40..1.0 (outside Biome #10's -0.39..0.39).
        //   - Slice 2 (-High Weirdness Inland Basin Valleys):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness 0.76..0.88, erosion 0.16..1.0,
        //       DEPTH_SURFACE_AND_FLOOR, weirdness -1.0..-0.40.
        //   - Slice 3 (Mid-to-Far Inland Carved Spring Valleys):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness 0.66..1.0 (> 0.65 Biomes #7,#10-S1),
        //       erosion 0.16..0.24 (> 0.15 Biomes #4,#13-S1 & < 0.25 Biome #10-S2),
        //       DEPTH_SURFACE_AND_FLOOR, weirdness -0.39..0.39 (strictly inside +/-0.40..1.0 of Biomes #8,#13).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.OASIS_FLOES)
                .dimension(LevelStem.OVERWORLD)
                // Slice 1: +High Weirdness Inland Basin Valleys
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.76F, 0.88F)
                        .erosion(0.16F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(0.40F, 1.0F)
                        .build())
                // Slice 2: -High Weirdness Inland Basin Valleys
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.76F, 0.88F)
                        .erosion(0.16F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-1.0F, -0.40F)
                        .build())
                // Slice 3: Mid-to-Far Inland Carved Spring Valleys
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.66F, 1.0F)
                        .erosion(0.16F, 0.24F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.39F, 0.39F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource vitaeSpringStone = SurfaceRules.state(
                            resolveRegisteredBlockState("vitae_spring_stone", () -> ModBlocks.VITAE_SPRING_STONE.get(), Blocks.CALCITE));
                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());

                    SurfaceRules.ConditionSource centralSpringBasinBand = SurfaceRules.noiseCondition(Noises.ICE, 0.28D, 1.0D);
                    SurfaceRules.ConditionSource warmSpringMarginBand = SurfaceRules.noiseCondition(Noises.ICE, -0.24D, 0.28D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    // Central spring basin floor: vitae_spring_stone
                                                                    SurfaceRules.ifTrue(centralSpringBasinBand, vitaeSpringStone),
                                                                    // Warm spring margin bands (-0.24..0.28): soft green grass_block
                                                                    SurfaceRules.ifTrue(warmSpringMarginBand, grassBlock),
                                                                    // Outer snowy pine forest slopes: snow_block
                                                                    snowBlock
                                                            )
                                                    ),
                                                    // Submerged / underwater floors: vitae_spring_stone
                                                    vitaeSpringStone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(centralSpringBasinBand, vitaeSpringStone),
                                                    SurfaceRules.ifTrue(warmSpringMarginBand, dirt),
                                                    SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1, 0), dirt),
                                                    vitaeSpringStone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(centralSpringBasinBand, vitaeSpringStone),
                                                    packedIce
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #15 — 2.15 Dust-Crusted Bergs (Overworld | Dust + Glacial | Uncommon)
        // Spec: Dry wind-scoured coastal berg inlets & outer table-iceberg shelves,
        //       100% 6D-disjoint from ALL Biomes #1-#14:
        //   - Slice 1 (+High Weirdness Dry Wind-Scoured Coastal Berg Inlets):
        //       TEMP_ICY, humidity -1.0..0.09 (< 0.10 Biome #3), continentalness -0.35..-0.06
        //       (< -0.055 Biomes #6,#9 & > -0.36 Biome #11), erosion 0.25..1.0 (> 0.24 Biome #12-S1
        //       & > -0.375 Biome #1), DEPTH_SURFACE_AND_FLOOR, weirdness 0.41..1.0 (> 0.40 Biome #2
        //       & > 0.045 Biome #12-S2).
        //   - Slice 2 (-High Weirdness Dry Wind-Scoured Coastal Berg Inlets):
        //       TEMP_ICY, humidity -1.0..0.09, continentalness -0.35..-0.06, erosion 0.25..1.0,
        //       DEPTH_SURFACE_AND_FLOOR, weirdness -1.0..-0.41.
        //   - Slice 3 (+High Weirdness Outer Table-Iceberg Shelf):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness -0.85..-0.36 (< -0.35 Biomes #1-#10,#12-#14),
        //       erosion 0.25..1.0, DEPTH_SURFACE_AND_FLOOR, weirdness 0.41..1.0 (> 0.39 Biome #11).
        //   - Slice 4 (-High Weirdness Outer Table-Iceberg Shelf):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness -0.85..-0.36, erosion 0.25..1.0,
        //       DEPTH_SURFACE_AND_FLOOR, weirdness -1.0..-0.41 (< -0.39 Biome #11).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.DUST_CRUSTED_BERGS)
                .dimension(LevelStem.OVERWORLD)
                // Slice 1: +High Weirdness Dry Wind-Scoured Coastal Berg Inlets
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(-1.0F, 0.09F)
                        .continentalness(-0.35F, -0.06F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(0.41F, 1.0F)
                        .build())
                // Slice 2: -High Weirdness Dry Wind-Scoured Coastal Berg Inlets
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(-1.0F, 0.09F)
                        .continentalness(-0.35F, -0.06F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-1.0F, -0.41F)
                        .build())
                // Slice 3: +High Weirdness Outer Table-Iceberg Shelf
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.85F, -0.36F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(0.41F, 1.0F)
                        .build())
                // Slice 4: -High Weirdness Outer Table-Iceberg Shelf
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.85F, -0.36F)
                        .erosion(0.25F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-1.0F, -0.41F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource greySand = SurfaceRules.state(
                            resolveBlock("grey_sand", Blocks.SAND).defaultBlockState());
                    SurfaceRules.RuleSource dustCrustedIce = SurfaceRules.state(
                            resolveBlock("dust_crusted_ice", Blocks.PACKED_ICE).defaultBlockState());
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveBlock("coarse_gravel", Blocks.GRAVEL).defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());

                    SurfaceRules.ConditionSource dustCrustedIceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.42D, 1.0D);
                    SurfaceRules.ConditionSource greySandBand = SurfaceRules.noiseCondition(Noises.ICE, -0.22D, 0.42D);
                    SurfaceRules.ConditionSource coarseGravelScreeBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.38D, 1.0D);

                    SurfaceRules.ConditionSource seabedGreySandBand = SurfaceRules.noiseCondition(Noises.ICE, 0.18D, 1.0D);
                    SurfaceRules.ConditionSource seabedTuffBand = SurfaceRules.noiseCondition(Noises.ICE, -1.0D, -0.24D);
                    SurfaceRules.ConditionSource above61 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(62), 0);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    // Above water: barren windblown sheets of grey_sand, dust_crusted_ice & coarse_gravel
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(dustCrustedIceBand, dustCrustedIce),
                                                                    SurfaceRules.ifTrue(coarseGravelScreeBand, coarseGravel),
                                                                    SurfaceRules.ifTrue(greySandBand, greySand),
                                                                    dustCrustedIce
                                                            )
                                                    ),
                                                    // Submerged seabed: grey_sand, coarse_gravel & tuff
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(seabedGreySandBand, greySand),
                                                            SurfaceRules.ifTrue(seabedTuffBand, tuff),
                                                            coarseGravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            above61,
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(dustCrustedIceBand, dustCrustedIce),
                                                                    packedIce
                                                            )
                                                    ),
                                                    SurfaceRules.ifTrue(seabedTuffBand, tuff),
                                                    coarseGravel
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            above61,
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(dustCrustedIceBand, blueIce),
                                                                    packedIce
                                                            )
                                                    ),
                                                    tuff
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #16 — 2.16 Blood-Ice Shallows (Overworld | Blood + Glacial | Rare)
        // Spec: Stepped coastal bay ice margins, outer shallow bay mouths, and inner
        //       sheltered high-weirdness coastal coves, 100% 6D-disjoint from Biomes #1-#15:
        //   - Slices 1 & 2 (Stepped Coastal Bay Ice Margins):
        //       TEMP_ICY, humidity 0.10..1.0 (> 0.09 Biome #15), continentalness -0.35..-0.06
        //       (< -0.055 Biomes #6,#9 & > -0.36 Biome #11), erosion 0.25..0.44 (< 0.45 Biome #3
        //       & > 0.24 Biome #12-S1), DEPTH_SURFACE_AND_FLOOR, weirdness 0.41..1.0 / -1.0..-0.41
        //       (> 0.40 Biome #2 & > 0.045 Biome #12-S2).
        //   - Slices 3 & 4 (Outer Shallow Bay Mouths):
        //       TEMP_ICY, humidity 0.10..1.0, continentalness -0.35..-0.29 (< -0.28 Biome #3
        //       & > -0.36 Biome #11), erosion 0.45..1.0, DEPTH_SURFACE_AND_FLOOR,
        //       weirdness 0.41..1.0 / -1.0..-0.41.
        //   - Slices 5 & 6 (Inner Sheltered High-Weirdness Coastal Coves):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness -0.35..0.08 (< 0.09 Biomes
        //       #4,#5,#7,#8,#10,#13,#14 & > -0.36 Biome #11), erosion -0.36..0.24 (> -0.375
        //       Biome #1 & < 0.25 Biomes #2,#3,#6,#9,#15), DEPTH_SURFACE_AND_FLOOR,
        //       weirdness 0.41..1.0 / -1.0..-0.41 (> 0.39 Biome #12-S1).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.BLOOD_ICE_SHALLOWS)
                .dimension(LevelStem.OVERWORLD)
                // Slice 1: +High Weirdness Stepped Coastal Bay Ice Margins
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(0.10F, 1.0F)
                        .continentalness(-0.35F, -0.06F)
                        .erosion(0.25F, 0.44F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(0.41F, 1.0F)
                        .offset(0.0F)
                        .build())
                // Slice 2: -High Weirdness Stepped Coastal Bay Ice Margins
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(0.10F, 1.0F)
                        .continentalness(-0.35F, -0.06F)
                        .erosion(0.25F, 0.44F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-1.0F, -0.41F)
                        .offset(0.0F)
                        .build())
                // Slice 3: +High Weirdness Outer Shallow Bay Mouths
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(0.10F, 1.0F)
                        .continentalness(-0.35F, -0.29F)
                        .erosion(0.45F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(0.41F, 1.0F)
                        .offset(0.0F)
                        .build())
                // Slice 4: -High Weirdness Outer Shallow Bay Mouths
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(0.10F, 1.0F)
                        .continentalness(-0.35F, -0.29F)
                        .erosion(0.45F, 1.0F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-1.0F, -0.41F)
                        .offset(0.0F)
                        .build())
                // Slice 5: +High Weirdness Inner Sheltered Coastal Coves
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.35F, 0.08F)
                        .erosion(-0.36F, 0.24F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(0.41F, 1.0F)
                        .offset(0.0F)
                        .build())
                // Slice 6: -High Weirdness Inner Sheltered Coastal Coves
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.35F, 0.08F)
                        .erosion(-0.36F, 0.24F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-1.0F, -0.41F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource sanguineIce = SurfaceRules.state(
                            resolveRegisteredBlockState("sanguine_ice", () -> ModBlocks.SANGUINE_ICE.get(), Blocks.PACKED_ICE));
                    SurfaceRules.RuleSource redClaySand = SurfaceRules.state(
                            resolveRegisteredBlockState("red_clay_sand", () -> ModBlocks.RED_CLAY_SAND.get(), Blocks.RED_SAND));
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource deepslate = SurfaceRules.state(Blocks.DEEPSLATE.defaultBlockState());

                    // ~65% Sanguine Ice and ~35% Red Clay Sand on exposed coastal shelves above water
                    SurfaceRules.ConditionSource sanguineIceShelfBand = SurfaceRules.noiseCondition(Noises.ICE, -0.20D, 1.0D);
                    SurfaceRules.ConditionSource tuffFoundationBand = SurfaceRules.noiseCondition(Noises.ICE, 0.24D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    // Above water on exposed coastal shelves: ~65% Sanguine Ice, ~35% Red Clay Sand
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, tuff),
                                                                    SurfaceRules.ifTrue(sanguineIceShelfBand, sanguineIce),
                                                                    redClaySand
                                                            )
                                                    ),
                                                    // Underwater shallow bay floor: Red Clay Sand
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, tuff),
                                                            redClaySand
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, tuff),
                                                    redClaySand
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(tuffFoundationBand, tuff),
                                                    deepslate
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #17 — 2.17 Astral Skerries (Overworld | Astral + Glacial | Rare)
        // Spec: Barren starlight-ice & dark impactite rocky skerry island chains in
        //       deep/mid polar waters & sheer coastal spire channels, 100% 6D-disjoint
        //       from ALL Biomes #1-#16:
        //   - Slices 1 & 2 (Deep/Mid Polar Skerry Archipelago, +/-High Weirdness):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness -0.95..-0.36 (< -0.35
        //       Biomes #1-#10,#12-#14,#16), erosion -1.0..0.24 (< 0.25 Biomes #11,#15),
        //       DEPTH_SURFACE_AND_FLOOR, weirdness 0.40..1.0 / -1.0..-0.40.
        //   - Slice 3 (Mid-Weirdness Polar Skerry Archipelago):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness -0.95..-0.36 (< -0.35
        //       Biomes #1-#10,#12-#14,#16), erosion -0.55..0.24 (< 0.25 Biomes #11,#15),
        //       DEPTH_SURFACE_AND_FLOOR, weirdness -0.39..0.39 (disjoint from Slices 1 & 2).
        //   - Slices 4 & 5 (Coastal Spire Skerries, +/-High Weirdness):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness -0.35..-0.23 (< -0.22
        //       Biome #1 & > -0.36 Slices 1-3, Biomes #11,#15-S3/4), erosion -1.0..-0.38
        //       (< -0.36 Biomes #2,#3,#6,#9,#12,#15,#16), DEPTH_SURFACE_AND_FLOOR,
        //       weirdness 0.40..1.0 / -1.0..-0.40.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.ASTRAL_SKERRIES)
                .dimension(LevelStem.OVERWORLD)
                // Slice 1: +High Weirdness Deep/Mid Polar Skerry Archipelago
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.95F, -0.36F)
                        .erosion(-1.0F, 0.24F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_POSITIVE)
                        .offset(0.0F)
                        .build())
                // Slice 2: -High Weirdness Deep/Mid Polar Skerry Archipelago
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.95F, -0.36F)
                        .erosion(-1.0F, 0.24F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_NEGATIVE)
                        .offset(0.0F)
                        .build())
                // Slice 3: Mid-Weirdness Polar Skerry Archipelago
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.95F, -0.36F)
                        .erosion(-0.55F, 0.24F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.39F, 0.39F)
                        .offset(0.0F)
                        .build())
                // Slice 4: +High Weirdness Coastal Spire Skerries
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.35F, -0.23F)
                        .erosion(-1.0F, -0.38F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_POSITIVE)
                        .offset(0.0F)
                        .build())
                // Slice 5: -High Weirdness Coastal Spire Skerries
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(-0.35F, -0.23F)
                        .erosion(-1.0F, -0.38F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(EntropicaClimatePresets.WEIRDNESS_HIGH_NEGATIVE)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource starlightIce = SurfaceRules.state(
                            resolveRegisteredBlockState("starlight_ice", () -> ModBlocks.STARLIGHT_ICE.get(), Blocks.BLUE_ICE));
                    SurfaceRules.RuleSource astralImpactite = SurfaceRules.state(
                            resolveRegisteredBlockState("astral_impactite", () -> ModBlocks.ASTRAL_IMPACTITE.get(), Blocks.DEEPSLATE));
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel", () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource deepslate = SurfaceRules.state(Blocks.DEEPSLATE.defaultBlockState());

                    SurfaceRules.ConditionSource cliffStarlightStripe = SurfaceRules.noiseCondition(Noises.ICE, 0.16D, 1.0D);
                    SurfaceRules.ConditionSource starlightShelfBand = SurfaceRules.noiseCondition(Noises.ICE, -0.10D, 1.0D);
                    SurfaceRules.ConditionSource impactiteOutcropBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.18D, 1.0D);
                    SurfaceRules.ConditionSource coastalBlueIceBand = SurfaceRules.noiseCondition(Noises.ICE, -0.42D, -0.10D);
                    SurfaceRules.ConditionSource coastalCoarseGravelBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.24D, 0.18D);

                    SurfaceRules.ConditionSource reefBlueIceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.30D, 1.0D);
                    SurfaceRules.ConditionSource reefImpactiteBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.14D, 1.0D);
                    SurfaceRules.ConditionSource deepImpactiteBand = SurfaceRules.noiseCondition(Noises.ICE, 0.10D, 1.0D);
                    SurfaceRules.ConditionSource above60 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(60), 0);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    // Steep skerry cliffs: dark astral_impactite striped with glowing starlight_ice
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(cliffStarlightStripe, starlightIce),
                                                    astralImpactite
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    // Exposed barren skerry shelves above water (ZERO grass or dirt!)
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, astralImpactite),
                                                                    SurfaceRules.ifTrue(starlightShelfBand, starlightIce),
                                                                    SurfaceRules.ifTrue(impactiteOutcropBand, astralImpactite),
                                                                    SurfaceRules.ifTrue(coastalBlueIceBand, blueIce),
                                                                    SurfaceRules.ifTrue(coastalCoarseGravelBand, coarseGravel),
                                                                    stone
                                                            )
                                                    ),
                                                    // Underwater cosmic channel floor: coarse_gravel, astral_impactite & blue_ice reefs
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, astralImpactite),
                                                            SurfaceRules.ifTrue(reefBlueIceBand, blueIce),
                                                            SurfaceRules.ifTrue(reefImpactiteBand, astralImpactite),
                                                            coarseGravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, astralImpactite),
                                                    SurfaceRules.ifTrue(
                                                            above60,
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(starlightShelfBand, packedIce),
                                                                    astralImpactite
                                                            )
                                                    ),
                                                    SurfaceRules.ifTrue(reefImpactiteBand, astralImpactite),
                                                    packedIce
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(above60, packedIce),
                                                    SurfaceRules.ifTrue(deepImpactiteBand, astralImpactite),
                                                    deepslate
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #18 — 2.18 Aura-Glazed Peak (Overworld | Aura + Glacial | Rare)
        // Spec: Towering cloud-piercing far-inland polar alpine peaks & jagged horns,
        //       100% 6D-disjoint from ALL Biomes #1-#17:
        //   - Slice 1 (+High Weirdness Very-High-Continentalness Jagged Peaks):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness 0.46..1.0 (> 0.45 Biome #5
        //       & > 0.08 coastal Biomes #1-#3,#6,#9,#11,#12,#15-#17), erosion -1.0..-0.375
        //       (< -0.35 Biomes #4,#7,#8,#10,#13,#14), DEPTH_SURFACE_AND_FLOOR,
        //       weirdness 0.40..1.0.
        //   - Slice 2 (-High Weirdness Very-High-Continentalness Jagged Peaks):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness 0.46..1.0, erosion -1.0..-0.375,
        //       DEPTH_SURFACE_AND_FLOOR, weirdness -1.0..-0.40.
        //   - Slice 3 (Mid-Weirdness High-Summit Ridges):
        //       TEMP_ICY, FULL_RANGE humidity, continentalness 0.46..1.0, erosion -1.0..-0.55
        //       (< -0.35 Biomes #4,#7,#8,#10,#13,#14), DEPTH_SURFACE_AND_FLOOR,
        //       weirdness -0.39..0.39 (strictly disjoint from Slices 1 & 2).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.AURA_GLAZED_PEAK)
                .dimension(LevelStem.OVERWORLD)
                // Slice 1: +High Weirdness Very-High-Continentalness Jagged Peaks
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.46F, 1.0F)
                        .erosion(-1.0F, -0.375F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(0.40F, 1.0F)
                        .offset(0.0F)
                        .build())
                // Slice 2: -High Weirdness Very-High-Continentalness Jagged Peaks
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.46F, 1.0F)
                        .erosion(-1.0F, -0.375F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-1.0F, -0.40F)
                        .offset(0.0F)
                        .build())
                // Slice 3: Mid-Weirdness High-Summit Ridges
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(EntropicaClimatePresets.TEMP_ICY)
                        .humidity(EntropicaClimatePresets.FULL_RANGE)
                        .continentalness(0.46F, 1.0F)
                        .erosion(-1.0F, -0.55F)
                        .depth(EntropicaClimatePresets.DEPTH_SURFACE_AND_FLOOR)
                        .weirdness(-0.39F, 0.39F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    // Strictly ZERO grass or dirt blocks!
                    SurfaceRules.RuleSource mirageIce = SurfaceRules.state(
                            resolveBlock("mirage_ice", Blocks.BLUE_ICE).defaultBlockState());
                    SurfaceRules.RuleSource zephyrIce = SurfaceRules.state(
                            resolveBlock("zephyr_ice", Blocks.PACKED_ICE).defaultBlockState());
                    SurfaceRules.RuleSource cloudBank = SurfaceRules.state(
                            resolveBlock("cloud_bank_block", Blocks.SNOW_BLOCK).defaultBlockState());
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());

                    SurfaceRules.ConditionSource atOrAbove130 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(130), 0);
                    SurfaceRules.ConditionSource atOrAbove114 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(114), 0);
                    SurfaceRules.ConditionSource below128 = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(128), 0));

                    SurfaceRules.ConditionSource steepMirageBand = SurfaceRules.noiseCondition(Noises.ICE, 0.28D, 1.0D);
                    SurfaceRules.ConditionSource steepZephyrBand = SurfaceRules.noiseCondition(Noises.ICE, -0.10D, 0.28D);
                    SurfaceRules.ConditionSource steepCalciteBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.24D, 1.0D);

                    SurfaceRules.ConditionSource summitMirageBand = SurfaceRules.noiseCondition(Noises.ICE, 0.32D, 1.0D);
                    SurfaceRules.ConditionSource summitZephyrBand = SurfaceRules.noiseCondition(Noises.ICE, 0.04D, 0.32D);
                    SurfaceRules.ConditionSource summitCalciteBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.30D, 1.0D);

                    SurfaceRules.ConditionSource waistCloudPocketBand = SurfaceRules.noiseCondition(Noises.ICE, 0.22D, 1.0D);
                    SurfaceRules.ConditionSource waistCalciteBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.16D, 1.0D);
                    SurfaceRules.ConditionSource waistStoneBand = SurfaceRules.noiseCondition(Noises.ICE, -1.0D, -0.28D);

                    SurfaceRules.ConditionSource subBlueIceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.20D, 1.0D);
                    SurfaceRules.ConditionSource subCalciteBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.22D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    // Steep sheer mountain walls: noise-banded Mirage Ice, Zephyr Ice, Calcite & Blue Ice
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepMirageBand, mirageIce),
                                                    SurfaceRules.ifTrue(steepZephyrBand, zephyrIce),
                                                    SurfaceRules.ifTrue(steepCalciteBand, calcite),
                                                    blueIce
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    // High summit floor (Y >= 130): Snow Block, Mirage Ice, Zephyr Ice & Calcite
                                                    SurfaceRules.ifTrue(
                                                            atOrAbove130,
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, blueIce),
                                                                    SurfaceRules.ifTrue(summitMirageBand, mirageIce),
                                                                    SurfaceRules.ifTrue(summitZephyrBand, zephyrIce),
                                                                    SurfaceRules.ifTrue(summitCalciteBand, calcite),
                                                                    snowBlock
                                                            )
                                                    ),
                                                    // Mountain-waist cloud collar floor (Y = 114..127): Cloud-Bank Cushion pockets + Packed Ice, Calcite & Stone
                                                    SurfaceRules.ifTrue(
                                                            atOrAbove114,
                                                            SurfaceRules.ifTrue(
                                                                    below128,
                                                                    SurfaceRules.sequence(
                                                                            SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, blueIce),
                                                                            SurfaceRules.ifTrue(
                                                                                    SurfaceRules.waterBlockCheck(-1, 0),
                                                                                    SurfaceRules.ifTrue(waistCloudPocketBand, cloudBank)
                                                                            ),
                                                                            SurfaceRules.ifTrue(waistCalciteBand, calcite),
                                                                            SurfaceRules.ifTrue(waistStoneBand, stone),
                                                                            packedIce
                                                                    )
                                                            )
                                                    ),
                                                    // Transition & lower mountain slopes (Y < 114 or Y = 128..129): Packed Ice, Calcite & Stone
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, calcite),
                                                            SurfaceRules.ifTrue(waistCalciteBand, calcite),
                                                            SurfaceRules.ifTrue(waistStoneBand, stone),
                                                            packedIce
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(subBlueIceBand, blueIce),
                                                    SurfaceRules.ifTrue(subCalciteBand, calcite),
                                                    packedIce
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(subBlueIceBand, blueIce),
                                                    SurfaceRules.ifTrue(subCalciteBand, calcite),
                                                    packedIce
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #19 — 3.19 Silver-Pine Taiga (Overworld | Overgrowth + Glacial | Common)
        // Zone 2 Opener (Cold / Alpine / Boreal):
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F (TEMP_ICY), guaranteeing
        //     100% 6D disjointness from ALL 18 Zone 1 Polar Biomes (#1-#18)!
        //   - Medium continentalness [0.03F, 0.55F] & High erosion [0.25F, 1.00F] generate
        //     smooth, glacier-worn rolling hills and wide misty boreal valleys.
        //   - Surface mosaic of Moss Block, Coarse Dirt, Blue Frozen Moss, Podzol & Snow Block,
        //     with reused Vitae Spring-Stone lining submerged pool/river beds.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.SILVER_PINE_TAIGA)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/1
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-1.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource mossBlock = SurfaceRules.state(Blocks.MOSS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource podzol = SurfaceRules.state(Blocks.PODZOL.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource blueFrozenMoss = SurfaceRules.state(
                            resolveBlock("blue_frozen_moss", Blocks.MOSS_BLOCK).defaultBlockState());
                    SurfaceRules.RuleSource vitaeSpringStone = SurfaceRules.state(
                            resolveBlock("vitae_spring_stone", Blocks.TUFF).defaultBlockState());
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveBlock("coarse_gravel", Blocks.GRAVEL).defaultBlockState());

                    SurfaceRules.ConditionSource mossBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.22D, 1.0D);
                    SurfaceRules.ConditionSource coarseDirtBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.12D, 0.22D);
                    SurfaceRules.ConditionSource blueMossBand = SurfaceRules.noiseCondition(Noises.ICE, 0.28D, 1.0D);
                    SurfaceRules.ConditionSource podzolBand = SurfaceRules.noiseCondition(Noises.ICE, -0.28D, -0.05D);
                    SurfaceRules.ConditionSource submergedSpringBand = SurfaceRules.noiseCondition(Noises.ICE, 0.10D, 1.0D);
                    SurfaceRules.ConditionSource deepTuffBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.05D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    // Dry boreal forest floor mosaic above water
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(mossBand, mossBlock),
                                                                    SurfaceRules.ifTrue(coarseDirtBand, coarseDirt),
                                                                    SurfaceRules.ifTrue(blueMossBand, blueFrozenMoss),
                                                                    SurfaceRules.ifTrue(podzolBand, podzol),
                                                                    snowBlock
                                                            )
                                                    ),
                                                    // Submerged spring/stream beds: Vitae Spring-Stone & Coarse Gravel
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(submergedSpringBand, vitaeSpringStone),
                                                            coarseGravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(coarseDirtBand, coarseDirt),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(deepTuffBand, tuff),
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #20 — 3.20 Cragged Scree (Overworld | Arid + Aegis | Uncommon)
        // Zone 2 Dry Mountain-Base Talus & Quartz Monolith Slopes:
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F (TEMP_ICY), guaranteeing
        //     0.00% 6D overlap with all 18 Zone 1 Polar Biomes (#1-#18).
        //   - Dry humidity [-1.00F, -0.10F] (< 0.05F) AND medium talus erosion [-0.37F, 0.18F]
        //     (< 0.25F) guarantee double-disjointness (0.00% overlap) with #19 Silver-Pine Taiga.
        //   - Surface mosaic of Coarse Gravel, Gravel, Quartz Rubble, Coarse Dirt, Andesite,
        //     Cobblestone & Tuff across 45-degree slopes, with Calcite-veined stone crag faces.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.CRAGGED_SCREE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/1
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-1.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource andesite = SurfaceRules.state(Blocks.ANDESITE.defaultBlockState());
                    SurfaceRules.RuleSource cobblestone = SurfaceRules.state(Blocks.COBBLESTONE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveBlock("coarse_gravel", Blocks.GRAVEL).defaultBlockState());
                    SurfaceRules.RuleSource quartzRubble = SurfaceRules.state(
                            resolveBlock("quartz_rubble", Blocks.GRAVEL).defaultBlockState());

                    SurfaceRules.ConditionSource calciteVeinBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.38D, 1.0D);
                    SurfaceRules.ConditionSource steepAndesiteBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.15D, 1.0D);
                    SurfaceRules.ConditionSource steepTuffBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.20D, 0.15D);
                    SurfaceRules.ConditionSource coarseGravelBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.24D, 1.0D);
                    SurfaceRules.ConditionSource gravelBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.08D, 0.24D);
                    SurfaceRules.ConditionSource quartzRubbleBand = SurfaceRules.noiseCondition(Noises.ICE, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource coarseDirtBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.32D, -0.08D);
                    SurfaceRules.ConditionSource cobbleBand = SurfaceRules.noiseCondition(Noises.ICE, -0.28D, -0.06D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(calciteVeinBand, calcite),
                                                    SurfaceRules.ifTrue(steepAndesiteBand, andesite),
                                                    SurfaceRules.ifTrue(steepTuffBand, tuff),
                                                    stone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(quartzRubbleBand, quartzRubble),
                                                                    SurfaceRules.ifTrue(coarseGravelBand, coarseGravel),
                                                                    SurfaceRules.ifTrue(gravelBand, gravel),
                                                                    SurfaceRules.ifTrue(coarseDirtBand, coarseDirt),
                                                                    SurfaceRules.ifTrue(cobbleBand, cobblestone),
                                                                    andesite
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(quartzRubbleBand, quartzRubble),
                                                            coarseGravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(coarseGravelBand, coarseGravel),
                                                    SurfaceRules.ifTrue(gravelBand, gravel),
                                                    tuff
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepAndesiteBand, andesite),
                                                    SurfaceRules.ifTrue(steepTuffBand, tuff),
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #21 — 3.21 Shaded Ridge (Overworld | Eclipse + Aegis | Rare)
        // Zone 2 Tall Dark-Stone Mountain Chains & Basalt/Void-Quartz Spire Ridges:
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F (TEMP_ICY), guaranteeing
        //     0.000000% 6D overlap with all 18 Zone 1 Polar Biomes (#1-#18).
        //   - Sheer peak erosion [-1.00F, -0.38F] (< -0.37F of #20 & < 0.25F of #19) AND
        //     high weirdness [0.40F, 1.00F] / [-1.00F, -0.40F] (outside #19 [-0.39, 0.39]
        //     & #20 [-0.38, 0.38]) guarantee double-disjointness (0.000000% overlap) across
        //     all registered points of Biomes #1-#20.
        //   - Surface rules: steep() hexagonal Basalt Column & Basalt ribbed with Deepslate
        //     & Void Quartz Block; ON_FLOOR mosaic of Deepslate, Basalt, Smooth Basalt, Tuff,
        //     Blue Frozen Moss cushions, and Void Quartz Block outcrops.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.SHADED_RIDGE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(0.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-1.00F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource basaltColumn = SurfaceRules.state(
                            resolveRegisteredBlockState("basalt_column", () -> ModBlocks.BASALT_COLUMN.get(), Blocks.BASALT));
                    SurfaceRules.RuleSource voidQuartzBlock = SurfaceRules.state(
                            resolveRegisteredBlockState("void_quartz_block", () -> ModBlocks.VOID_QUARTZ_BLOCK.get(), Blocks.AMETHYST_BLOCK));
                    SurfaceRules.RuleSource blueFrozenMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("blue_frozen_moss", () -> ModBlocks.BLUE_FROZEN_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel", () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));
                    SurfaceRules.RuleSource basalt = SurfaceRules.state(Blocks.BASALT.defaultBlockState());
                    SurfaceRules.RuleSource smoothBasalt = SurfaceRules.state(Blocks.SMOOTH_BASALT.defaultBlockState());
                    SurfaceRules.RuleSource deepslate = SurfaceRules.state(Blocks.DEEPSLATE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());

                    SurfaceRules.ConditionSource steepQuartzVeinBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.42D, 1.0D);
                    SurfaceRules.ConditionSource steepDeepslateBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.18D, 1.0D);
                    SurfaceRules.ConditionSource steepBasaltBand = SurfaceRules.noiseCondition(Noises.ICE, -0.20D, 0.20D);

                    SurfaceRules.ConditionSource floorQuartzOutcropBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.40D, 1.0D);
                    SurfaceRules.ConditionSource floorBlueMossBand = SurfaceRules.noiseCondition(Noises.ICE, 0.28D, 1.0D);
                    SurfaceRules.ConditionSource floorBasaltBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.22D, 1.0D);
                    SurfaceRules.ConditionSource floorSmoothBasaltBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.10D, 0.22D);
                    SurfaceRules.ConditionSource floorTuffBand = SurfaceRules.noiseCondition(Noises.ICE, -0.30D, -0.06D);
                    SurfaceRules.ConditionSource tarnGravelBand = SurfaceRules.noiseCondition(Noises.ICE, 0.12D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepQuartzVeinBand, voidQuartzBlock),
                                                    SurfaceRules.ifTrue(steepDeepslateBand, deepslate),
                                                    SurfaceRules.ifTrue(steepBasaltBand, basalt),
                                                    basaltColumn
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(floorQuartzOutcropBand, voidQuartzBlock),
                                                                    SurfaceRules.ifTrue(floorBlueMossBand, blueFrozenMoss),
                                                                    SurfaceRules.ifTrue(floorBasaltBand, basalt),
                                                                    SurfaceRules.ifTrue(floorSmoothBasaltBand, smoothBasalt),
                                                                    SurfaceRules.ifTrue(floorTuffBand, tuff),
                                                                    deepslate
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(tarnGravelBand, coarseGravel),
                                                            smoothBasalt
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(floorSmoothBasaltBand, smoothBasalt),
                                                    SurfaceRules.ifTrue(floorTuffBand, tuff),
                                                    deepslate
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepBasaltBand, basalt),
                                                    deepslate
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #22 — 3.22 Vaporous Alpine (Overworld | Vapor + Aura | Uncommon)
        // Zone 2 Elevated Geothermal Mountain Meadows & Steaming Sinter Terraces:
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F (TEMP_ICY) -> 0.000000%
        //     overlap with all 18 Zone 1 Polar Biomes (#1-#18).
        //   - Weirdness [0.40F, 1.00F] / [-1.00F, -0.40F] is strictly outside #19 [-0.39, 0.39]
        //     & #20 [-0.38, 0.38]; Erosion [0.22F, 0.85F] is strictly above #21 [-1.00, -0.38]
        //     & #20 [-0.37, 0.18]; Humidity [0.10F, 1.00F] is humid geothermal vapor basins.
        //   - Smooth broadband noise surface rules (0 bricks, 0 tiles, 0 checkerboard):
        //     Moss Block, Geyser Sinter, Steaming Spring Stone, Calcite, Blue Frozen Moss,
        //     Coarse Dirt, and Snow Block at Y >= 122, with natural Tuff, Smooth Basalt, & Basalt
        //     on steep slopes and Steaming Spring Stone + Gravel in warm spring beds.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.VAPOROUS_ALPINE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(0.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-1.00F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource geyserSinter = SurfaceRules.state(
                            resolveRegisteredBlockState("geyser_sinter", () -> ModBlocks.GEYSER_SINTER.get(), Blocks.CALCITE));
                    SurfaceRules.RuleSource steamingSpringStone = SurfaceRules.state(
                            resolveRegisteredBlockState("steaming_spring_stone", () -> ModBlocks.STEAMING_SPRING_STONE.get(), Blocks.SMOOTH_BASALT));
                    SurfaceRules.RuleSource blueFrozenMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("blue_frozen_moss", () -> ModBlocks.BLUE_FROZEN_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource basaltColumn = SurfaceRules.state(
                            resolveRegisteredBlockState("basalt_column", () -> ModBlocks.BASALT_COLUMN.get(), Blocks.BASALT));
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel", () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));

                    SurfaceRules.RuleSource mossBlock = SurfaceRules.state(Blocks.MOSS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource smoothBasalt = SurfaceRules.state(Blocks.SMOOTH_BASALT.defaultBlockState());
                    SurfaceRules.RuleSource basalt = SurfaceRules.state(Blocks.BASALT.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());

                    SurfaceRules.ConditionSource highSnowLine = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(122), 0);

                    SurfaceRules.ConditionSource steepSmoothBasaltBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.18D, 1.0D);
                    SurfaceRules.ConditionSource steepBasaltBand22 = SurfaceRules.noiseCondition(Noises.ICE, 0.22D, 1.0D);
                    SurfaceRules.ConditionSource steepBasaltColBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.36D, 1.0D);

                    SurfaceRules.ConditionSource highCalciteBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource highBlueMossBand = SurfaceRules.noiseCondition(Noises.ICE, 0.26D, 1.0D);

                    SurfaceRules.ConditionSource sinterTerraceBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.32D, 1.0D);
                    SurfaceRules.ConditionSource springStoneBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.16D, 0.32D);
                    SurfaceRules.ConditionSource calciteMeadowBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.32D, 1.0D);
                    SurfaceRules.ConditionSource blueMossMeadowBand = SurfaceRules.noiseCondition(Noises.ICE, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource coarseDirtMeadowBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.34D, -0.14D);

                    SurfaceRules.ConditionSource warmBedSpringStoneBand = SurfaceRules.noiseCondition(Noises.ICE, 0.05D, 1.0D);
                    SurfaceRules.ConditionSource warmBedCoarseGravelBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.12D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    // Steep alpine valley walls: natural Smooth Basalt, Basalt, Basalt Column & Tuff
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepBasaltColBand, basaltColumn),
                                                    SurfaceRules.ifTrue(steepSmoothBasaltBand, smoothBasalt),
                                                    SurfaceRules.ifTrue(steepBasaltBand22, basalt),
                                                    tuff
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    // Dry alpine meadow surface mosaic above water
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    // High-elevation alpine snow caps (Y >= 122)
                                                                    SurfaceRules.ifTrue(
                                                                            highSnowLine,
                                                                            SurfaceRules.sequence(
                                                                                    SurfaceRules.ifTrue(sinterTerraceBand, geyserSinter),
                                                                                    SurfaceRules.ifTrue(highCalciteBand, calcite),
                                                                                    SurfaceRules.ifTrue(highBlueMossBand, blueFrozenMoss),
                                                                                    snowBlock
                                                                            )
                                                                    ),
                                                                    // Meadow mosaic below snowline (Y < 122)
                                                                    SurfaceRules.ifTrue(sinterTerraceBand, geyserSinter),
                                                                    SurfaceRules.ifTrue(springStoneBand, steamingSpringStone),
                                                                    SurfaceRules.ifTrue(calciteMeadowBand, calcite),
                                                                    SurfaceRules.ifTrue(blueMossMeadowBand, blueFrozenMoss),
                                                                    SurfaceRules.ifTrue(coarseDirtMeadowBand, coarseDirt),
                                                                    mossBlock
                                                            )
                                                    ),
                                                    // Submerged warm spring & tarn beds: Steaming Spring Stone, Coarse Gravel & Gravel
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(warmBedSpringStoneBand, steamingSpringStone),
                                                            SurfaceRules.ifTrue(warmBedCoarseGravelBand, coarseGravel),
                                                            gravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(sinterTerraceBand, geyserSinter),
                                                    SurfaceRules.ifTrue(calciteMeadowBand, calcite),
                                                    SurfaceRules.ifTrue(coarseDirtMeadowBand, coarseDirt),
                                                    tuff
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepSmoothBasaltBand, smoothBasalt),
                                                    SurfaceRules.ifTrue(steepBasaltBand22, basalt),
                                                    tuff
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #23 — 3.23 Boreal Heath (Overworld | Blight + Taiga | Uncommon)
        // Zone 2 Cold Decaying Moorland, Peat Hags & Murky Blight Pools:
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F (TEMP_ICY) -> 0.000000%
        //     overlap with all 18 Zone 1 Polar Biomes (#1-#18).
        //   - Continentalness [-0.08F, 0.36F] is strictly below #22 Vaporous Alpine [0.38, 0.88];
        //     Erosion [-0.36F, 0.20F] is strictly above #21 Shaded Ridge [-1.00, -0.38] & strictly
        //     below #22 [0.22, 0.85] & #19 [0.25, 1.00]; Weirdness [0.40F, 1.00F] / [-1.00F, -0.40F]
        //     is strictly outside #19 [-0.39, 0.39] & #20 [-0.38, 0.38].
        //   - Smooth broadband noise surface rules (0 masonry variants, 0 checkerboard):
        //     Grass Block (withered #7A7858 tint), Rotten Peat, Mud, Necrotic Soil, Barrow Moss,
        //     Podzol, and Coarse Dirt, with natural Tuff & Cobblestone on steep banks and
        //     Mud + Rotten Peat + Clay in blight-pool beds.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.BOREAL_HEATH)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(0.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-1.00F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource rottenPeat = SurfaceRules.state(
                            resolveBlock("rotten_peat", Blocks.PODZOL).defaultBlockState());
                    SurfaceRules.RuleSource necroticSoil = SurfaceRules.state(
                            resolveRegisteredBlockState("necrotic_soil", () -> ModBlocks.NECROTIC_SOIL.get(), Blocks.COARSE_DIRT));
                    SurfaceRules.RuleSource barrowMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("barrow_moss", () -> ModBlocks.BARROW_MOSS.get(), Blocks.MOSS_BLOCK));

                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource mud = SurfaceRules.state(Blocks.MUD.defaultBlockState());
                    SurfaceRules.RuleSource podzol = SurfaceRules.state(Blocks.PODZOL.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource cobblestone = SurfaceRules.state(Blocks.COBBLESTONE.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());

                    SurfaceRules.ConditionSource steepCobbleBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.16D, 1.0D);

                    SurfaceRules.ConditionSource peatHagBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.28D, 1.0D);
                    SurfaceRules.ConditionSource bogMudBand = SurfaceRules.noiseCondition(Noises.ICE, 0.32D, 1.0D);
                    SurfaceRules.ConditionSource necroticMoorBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.30D, 1.0D);
                    SurfaceRules.ConditionSource barrowMossBand = SurfaceRules.noiseCondition(Noises.ICE, -0.36D, -0.16D);
                    SurfaceRules.ConditionSource podzolMoorBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.26D, -0.06D);
                    SurfaceRules.ConditionSource coarseDirtMoorBand = SurfaceRules.noiseCondition(Noises.CALCITE, -0.34D, -0.14D);

                    SurfaceRules.ConditionSource poolMudBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.08D, 1.0D);
                    SurfaceRules.ConditionSource poolPeatBand = SurfaceRules.noiseCondition(Noises.ICE, -0.12D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    // Steep eroded peat-hag & gully banks: natural Cobblestone & Tuff
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepCobbleBand, cobblestone),
                                                    tuff
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    // Dry decaying boreal moorland mosaic above water
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(peatHagBand, rottenPeat),
                                                                    SurfaceRules.ifTrue(bogMudBand, mud),
                                                                    SurfaceRules.ifTrue(necroticMoorBand, necroticSoil),
                                                                    SurfaceRules.ifTrue(barrowMossBand, barrowMoss),
                                                                    SurfaceRules.ifTrue(podzolMoorBand, podzol),
                                                                    SurfaceRules.ifTrue(coarseDirtMoorBand, coarseDirt),
                                                                    grassBlock
                                                            )
                                                    ),
                                                    // Submerged murky blight-pool & mire beds: Mud, Rotten Peat & Clay
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(poolMudBand, mud),
                                                            SurfaceRules.ifTrue(poolPeatBand, rottenPeat),
                                                            clay
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(peatHagBand, rottenPeat),
                                                    SurfaceRules.ifTrue(bogMudBand, mud),
                                                    SurfaceRules.ifTrue(necroticMoorBand, necroticSoil),
                                                    coarseDirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepCobbleBand, cobblestone),
                                                    tuff
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #24 — 3.24 Lightning Peak (Overworld | Lightning + Aegis | Rare)
        // Spec: Very high inland mountain continentalness, sheer low erosion (jagged spires
        //       above Y=140), low uniform weirdness, dry storm-scoured stone & exposed copper
        //       veins (strictly ZERO ice/snow, ZERO cut copper, ZERO bricks, ZERO new blocks).
        //       100% 6D-disjoint from ALL Biomes #1-#23:
        //         - T = TEMP_COLD (-0.44..-0.15) -> strictly > -0.45 of Polar Zone 1 (#1-#18)
        //         - C = 0.65..1.00 (high inland mountain chains)
        //         - E = -1.00..-0.39 -> strictly < -0.37 (#20), < -0.36 (#23), < 0.22 (#22), < 0.25 (#19)
        //         - D = -0.10..0.18
        //         - W = -0.38..0.38 -> strictly inside (-0.40, 0.40) of #21, #22, #23
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.LIGHTNING_PEAK)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/1
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-1.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource andesite = SurfaceRules.state(Blocks.ANDESITE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource deepslate = SurfaceRules.state(Blocks.DEEPSLATE.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource copperOre = SurfaceRules.state(Blocks.COPPER_ORE.defaultBlockState());
                    SurfaceRules.RuleSource rawCopper = SurfaceRules.state(Blocks.RAW_COPPER_BLOCK.defaultBlockState());

                    SurfaceRules.RuleSource aegisPlatedStone = SurfaceRules.state(
                            resolveRegisteredBlockState("aegis_plated_stone",
                                    () -> ModBlocks.AEGIS_PLATED_STONE.get(), Blocks.ANDESITE));
                    SurfaceRules.RuleSource fulguriteBlock = SurfaceRules.state(
                            resolveRegisteredBlockState("fulgurite_block",
                                    () -> ModBlocks.FULGURITE_BLOCK.get(), Blocks.TUFF));
                    SurfaceRules.RuleSource quartzRubble = SurfaceRules.state(
                            resolveRegisteredBlockState("quartz_rubble",
                                    () -> ModBlocks.QUARTZ_RUBBLE.get(), Blocks.GRAVEL));
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel",
                                    () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));

                    SurfaceRules.ConditionSource aboveY136 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(136), 0);
                    SurfaceRules.ConditionSource aboveY162 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(162), 0);

                    // Crisp Stony-Peaks-style geological strata bands of Block of Raw Copper + Copper Ore
                    // (thin ribbon bands cutting through storm-grey rock — never coating the whole mountain top,
                    // and strictly ZERO solid smelted copper blocks / cut_copper!)
                    SurfaceRules.ConditionSource rawCopperRibbonLower = SurfaceRules.noiseCondition(Noises.CALCITE, -0.018D, 0.018D);
                    SurfaceRules.ConditionSource copperOreMarginLower = SurfaceRules.noiseCondition(Noises.CALCITE, -0.042D, 0.042D);
                    SurfaceRules.ConditionSource rawCopperRibbonUpper = SurfaceRules.noiseCondition(Noises.CALCITE, 0.380D, 0.415D);
                    SurfaceRules.ConditionSource copperOreMarginUpper = SurfaceRules.noiseCondition(Noises.CALCITE, 0.355D, 0.440D);
                    SurfaceRules.ConditionSource deepCopperOreSeam = SurfaceRules.noiseCondition(Noises.CALCITE, -0.032D, 0.032D);

                    // Storm-struck rock & talus mosaic bands (zero snow/ice!)
                    SurfaceRules.ConditionSource fulguriteScarBand = SurfaceRules.noiseCondition(Noises.RIDGE, 0.58D, 1.0D);
                    SurfaceRules.ConditionSource aegisPlateBand = SurfaceRules.noiseCondition(Noises.RIDGE, 0.32D, 0.58D);
                    SurfaceRules.ConditionSource quartzRubbleBand = SurfaceRules.noiseCondition(Noises.GRAVEL, 0.36D, 1.0D);
                    SurfaceRules.ConditionSource coarseGravelBand = SurfaceRules.noiseCondition(Noises.GRAVEL, 0.12D, 0.36D);
                    SurfaceRules.ConditionSource andesiteBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.08D, 0.42D);
                    SurfaceRules.ConditionSource tuffBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.34D, 0.08D);
                    SurfaceRules.ConditionSource deepslateSpireBand = SurfaceRules.noiseCondition(Noises.RIDGE, -1.0D, -0.45D);
                    SurfaceRules.ConditionSource lowerColDirtBand = SurfaceRules.noiseCondition(Noises.PATCH, 0.45D, 1.0D);

                    SurfaceRules.RuleSource bandedRawCopperStrata = SurfaceRules.sequence(
                            SurfaceRules.ifTrue(aboveY162, SurfaceRules.ifTrue(rawCopperRibbonUpper, rawCopper)),
                            SurfaceRules.ifTrue(aboveY162, SurfaceRules.ifTrue(copperOreMarginUpper, copperOre)),
                            SurfaceRules.ifTrue(aboveY136, SurfaceRules.ifTrue(rawCopperRibbonLower, rawCopper)),
                            SurfaceRules.ifTrue(copperOreMarginLower, copperOre)
                    );

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    // Sheer jagged grey stone & raw-copper-banded spire cliffs
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    bandedRawCopperStrata,
                                                    SurfaceRules.ifTrue(aegisPlateBand, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(deepslateSpireBand, deepslate),
                                                    SurfaceRules.ifTrue(andesiteBand, andesite),
                                                    SurfaceRules.ifTrue(tuffBand, tuff),
                                                    stone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    bandedRawCopperStrata,
                                                                    SurfaceRules.ifTrue(fulguriteScarBand, fulguriteBlock),
                                                                    SurfaceRules.ifTrue(aegisPlateBand, aegisPlatedStone),
                                                                    SurfaceRules.ifTrue(quartzRubbleBand, quartzRubble),
                                                                    SurfaceRules.ifTrue(coarseGravelBand, coarseGravel),
                                                                    SurfaceRules.ifTrue(deepslateSpireBand, deepslate),
                                                                    SurfaceRules.ifTrue(andesiteBand, andesite),
                                                                    SurfaceRules.ifTrue(tuffBand, tuff),
                                                                    SurfaceRules.ifTrue(lowerColDirtBand, coarseDirt),
                                                                    stone
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(coarseGravelBand, coarseGravel),
                                                            gravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    bandedRawCopperStrata,
                                                    SurfaceRules.ifTrue(aegisPlateBand, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(andesiteBand, andesite),
                                                    SurfaceRules.ifTrue(tuffBand, tuff),
                                                    stone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(deepCopperOreSeam, copperOre),
                                                    SurfaceRules.ifTrue(deepslateSpireBand, deepslate),
                                                    SurfaceRules.ifTrue(tuffBand, tuff),
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #25 — 3.25 Frost-Tomb Barrow (Overworld | Barrow + Taiga | Rare)
        // Spec: Cold boreal pine forest with ancient earthen & permafrost barrow hills:
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F of Polar Zone 1 (#1-#18)
        //   - Continentalness [0.38F, 0.86F] is strictly > 0.36F of #23 Boreal Heath
        //   - Erosion [-0.36F, 0.20F] is strictly > -0.38F (#21) / -0.39F (#24) and strictly < 0.22F (#22) / 0.25F (#19)
        //   - Weirdness [0.40F, 1.00F] / [-1.00F, -0.40F] is strictly outside [-0.39, 0.39] (#19, #20, #24)
        //   - Zero-brick natural surface mosaic of Podzol, Coarse Dirt, Packed Ice, Necrotic Soil,
        //     Barrow Moss, Cobbled Deepslate, Tuff & Snow Block drifts.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.FROST_TOMB_BARROW)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(0.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-1.00F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource necroticSoil = SurfaceRules.state(
                            resolveRegisteredBlockState("necrotic_soil", () -> ModBlocks.NECROTIC_SOIL.get(), Blocks.COARSE_DIRT));
                    SurfaceRules.RuleSource barrowMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("barrow_moss", () -> ModBlocks.BARROW_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel", () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));

                    SurfaceRules.RuleSource podzol = SurfaceRules.state(Blocks.PODZOL.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource cobbledDeepslate = SurfaceRules.state(Blocks.COBBLED_DEEPSLATE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());

                    SurfaceRules.ConditionSource permafrostIceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.30D, 1.0D);
                    SurfaceRules.ConditionSource snowDriftBand = SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.42D, 1.0D);
                    SurfaceRules.ConditionSource necroticPatchBand = SurfaceRules.noiseCondition(Noises.PATCH, 0.26D, 1.0D);
                    SurfaceRules.ConditionSource barrowMossBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.24D, 1.0D);
                    SurfaceRules.ConditionSource coarseDirtBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.34D, -0.06D);
                    SurfaceRules.ConditionSource stonyOutcropBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.38D, 1.0D);
                    SurfaceRules.ConditionSource steepIceVeinBand = SurfaceRules.noiseCondition(Noises.ICE, 0.24D, 1.0D);
                    SurfaceRules.ConditionSource steepTuffBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.10D, 1.0D);
                    SurfaceRules.ConditionSource tarnBedIceBand = SurfaceRules.noiseCondition(Noises.ICE, 0.18D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepIceVeinBand, packedIce),
                                                    SurfaceRules.ifTrue(steepTuffBand, tuff),
                                                    cobbledDeepslate
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(permafrostIceBand, packedIce),
                                                                    SurfaceRules.ifTrue(stonyOutcropBand, cobbledDeepslate),
                                                                    SurfaceRules.ifTrue(necroticPatchBand, necroticSoil),
                                                                    SurfaceRules.ifTrue(barrowMossBand, barrowMoss),
                                                                    SurfaceRules.ifTrue(snowDriftBand, snowBlock),
                                                                    SurfaceRules.ifTrue(coarseDirtBand, coarseDirt),
                                                                    podzol
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(tarnBedIceBand, packedIce),
                                                            SurfaceRules.ifTrue(barrowMossBand, coarseGravel),
                                                            gravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(permafrostIceBand, packedIce),
                                                    SurfaceRules.ifTrue(necroticPatchBand, necroticSoil),
                                                    coarseDirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepTuffBand, tuff),
                                                    cobbledDeepslate
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #26 — 3.26 Void-Cracked Alpine (Overworld | Null-U + Aegis | Legendary)
        // Spec: Very High Continentalness mountain chains split by deep Bedrock Void Fissures,
        //       Low Erosion (sheer fractured rifts), Very High Weirdness:
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F of Polar Zone 1 (#1-#18)
        //   - Continentalness [0.71F, 1.00F] is strictly > 0.70F of #21 Shaded Ridge & > 0.36F of #23
        //   - Erosion [-1.00F, -0.38F] is strictly < -0.37F (#20), < -0.36F (#23, #25), < 0.22F (#22), < 0.25F (#19)
        //   - Weirdness [0.55F, 1.00F] / [-1.00F, -0.55F] is strictly outside [-0.38, 0.38] of #24 Lightning Peak
        // =========================================================================
        // BIOME #26 — 3.26 Void-Cracked Alpine (Overworld | Null-U + Aegis | Legendary)
        // Spec: Expansive Arid-Cold Mountain Massifs split down their central spine by Void-Bedrock Fissures,
        //       Low Erosion (sheer fractured rifts), High Peak Weirdness:
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F of Polar Zone 1 (#1-#18)
        //   - Humidity [-1.00F, -0.36F] is strictly < -0.35F of #21 Shaded Ridge AND separated by a
        //     0.74-wide Humidity buffer from #27 Luminous Crags [0.38F, 1.00F] so they NEVER spawn side-by-side!
        //   - Continentalness [0.44F, 1.00F] & Weirdness [0.39F, 1.00F] / [-1.00F, -0.39F] (strictly outside
        //     [-0.38, 0.38] of #24 Lightning Peak) give each Void-Cracked Alpine massif a broad 180-340+ block
        //     mountain footprint so massive fissures sit squarely centered inside the biome!
        //   - Erosion [-1.00F, -0.38F] is strictly < -0.37F (#20), < -0.36F (#23, #25), < 0.22F (#22), < 0.25F (#19)
        //   - Full-column Depth [-0.45F, 2.60F] owns high spire tips (depth = -0.45), Y = 0 beneath tall Y = 240+
        //     mountain peaks (depth = 1.25..2.05) so vanilla's ChunkAccess.carverBiome (sampled at quartY = 0)
        //     ALWAYS fires VoidBedrockFissureCarver, and extends down to breached Bedrock at Y = -64 (depth = 2.50)!
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.VOID_CRACKED_ALPINE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(0.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-1.00F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource voidStone = SurfaceRules.state(
                            resolveRegisteredBlockState("void_stone", () -> ModBlocks.VOID_STONE.get(), Blocks.DEEPSLATE));
                    SurfaceRules.RuleSource fissuredVoidRock = SurfaceRules.state(
                            resolveBlock("fissured_void_rock", Blocks.CRYING_OBSIDIAN).defaultBlockState());
                    SurfaceRules.RuleSource aegisPlatedStone = SurfaceRules.state(
                            resolveRegisteredBlockState("aegis_plated_stone", () -> ModBlocks.AEGIS_PLATED_STONE.get(), Blocks.DEEPSLATE));
                    SurfaceRules.RuleSource basaltColumn = SurfaceRules.state(
                            resolveRegisteredBlockState("basalt_column", () -> ModBlocks.BASALT_COLUMN.get(), Blocks.BASALT));
                    SurfaceRules.RuleSource voidSandTurf = SurfaceRules.state(
                            resolveRegisteredBlockState("void_sand_turf", () -> ModBlocks.VOID_SAND_TURF.get(), Blocks.DEEPSLATE));
                    SurfaceRules.RuleSource voidQuartzBlock = SurfaceRules.state(
                            resolveRegisteredBlockState("void_quartz_block", () -> ModBlocks.VOID_QUARTZ_BLOCK.get(), Blocks.CALCITE));
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel", () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));

                    SurfaceRules.RuleSource deepslate = SurfaceRules.state(Blocks.DEEPSLATE.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource obsidian = SurfaceRules.state(Blocks.OBSIDIAN.defaultBlockState());
                    SurfaceRules.RuleSource cryingObsidian = SurfaceRules.state(Blocks.CRYING_OBSIDIAN.defaultBlockState());

                    SurfaceRules.ConditionSource fissuredFaultRibbon = SurfaceRules.noiseCondition(Noises.CALCITE, -0.022D, 0.022D);
                    SurfaceRules.ConditionSource cryingFaultEdge = SurfaceRules.noiseCondition(Noises.CALCITE, 0.022D, 0.036D);
                    SurfaceRules.ConditionSource obsidianVeinBand = SurfaceRules.noiseCondition(Noises.RIDGE, 0.56D, 1.0D);
                    SurfaceRules.ConditionSource aegisSlateBand = SurfaceRules.noiseCondition(Noises.RIDGE, 0.24D, 0.56D);
                    SurfaceRules.ConditionSource voidStoneBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.14D, 1.0D);
                    SurfaceRules.ConditionSource voidTurfRimBand = SurfaceRules.noiseCondition(Noises.PATCH, 0.38D, 1.0D);
                    SurfaceRules.ConditionSource voidQuartzOutcrop = SurfaceRules.noiseCondition(Noises.ICE, 0.44D, 1.0D);
                    SurfaceRules.ConditionSource basaltPrismBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.42D, -0.18D);
                    SurfaceRules.ConditionSource talusGravelBand = SurfaceRules.noiseCondition(Noises.GRAVEL, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource tuffBand26 = SurfaceRules.noiseCondition(Noises.ICE, -0.35D, -0.08D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(fissuredFaultRibbon, fissuredVoidRock),
                                                    SurfaceRules.ifTrue(cryingFaultEdge, cryingObsidian),
                                                    SurfaceRules.ifTrue(obsidianVeinBand, obsidian),
                                                    SurfaceRules.ifTrue(aegisSlateBand, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(voidStoneBand, voidStone),
                                                    SurfaceRules.ifTrue(basaltPrismBand, basaltColumn),
                                                    deepslate
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(fissuredFaultRibbon, fissuredVoidRock),
                                                                    SurfaceRules.ifTrue(cryingFaultEdge, cryingObsidian),
                                                                    SurfaceRules.ifTrue(obsidianVeinBand, obsidian),
                                                                    SurfaceRules.ifTrue(voidQuartzOutcrop, voidQuartzBlock),
                                                                    SurfaceRules.ifTrue(voidTurfRimBand, voidSandTurf),
                                                                    SurfaceRules.ifTrue(aegisSlateBand, aegisPlatedStone),
                                                                    SurfaceRules.ifTrue(voidStoneBand, voidStone),
                                                                    SurfaceRules.ifTrue(talusGravelBand, coarseGravel),
                                                                    SurfaceRules.ifTrue(tuffBand26, tuff),
                                                                    deepslate
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(voidStoneBand, voidStone),
                                                            coarseGravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(fissuredFaultRibbon, fissuredVoidRock),
                                                    SurfaceRules.ifTrue(aegisSlateBand, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(voidStoneBand, voidStone),
                                                    deepslate
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(obsidianVeinBand, obsidian),
                                                    SurfaceRules.ifTrue(tuffBand26, tuff),
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #27 — 3.27 Luminous Crags (Overworld | Vitae + Aegis | Rare)
        // Spec: Humid High Cold/Alpine Jagged Mountain Crags (Y = 140-235+) in Zone 2
        //       (T = -0.44..-0.15, H = 0.38..1.00, low erosion E = -1.00..-0.38, high peak weirdness),
        //       100% 6D-disjoint from Biomes #1-#26 and separated from #26 Void-Cracked Alpine
        //       ([-1.00..-0.40] Humidity) by a 0.78-wide regional Humidity buffer!
        //       100% brick-free & free-gold-free natural geological surface rules: Stone, Calcite,
        //       Aureate Calcite, Aegis-Plated Stone, Diorite, and Tuff (0 bricks, 0 gold_block,
        //       0 raw_gold_block, 0 surface gold_ore!).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.LUMINOUS_CRAGS)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(0.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-1.00F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource aureateCalcite = SurfaceRules.state(
                            resolveRegisteredBlockState("aureate_calcite", () -> ModBlocks.AUREATE_CALCITE.get(), Blocks.CALCITE));
                    SurfaceRules.RuleSource aegisPlatedStone = SurfaceRules.state(
                            resolveRegisteredBlockState("aegis_plated_stone", () -> ModBlocks.AEGIS_PLATED_STONE.get(), Blocks.STONE));
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());
                    SurfaceRules.RuleSource diorite = SurfaceRules.state(Blocks.DIORITE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());

                    SurfaceRules.ConditionSource highCrags132 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(132), 0);
                    SurfaceRules.ConditionSource summitCrags158 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(158), 0);

                    // Natural geological strata bands (0 bricks, 0 gold_block, 0 raw_gold_block, 0 surface gold_ore!)
                    SurfaceRules.ConditionSource aureateStrataRibbon = SurfaceRules.noiseCondition(Noises.CALCITE, 0.24D, 0.40D);
                    SurfaceRules.ConditionSource aureateSummitBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.16D, 1.0D);
                    SurfaceRules.ConditionSource calciteTerraceBand = SurfaceRules.noiseCondition(Noises.CALCITE, -0.10D, 0.24D);
                    SurfaceRules.ConditionSource aegisSlabBand = SurfaceRules.noiseCondition(Noises.ICE, 0.18D, 1.0D);
                    SurfaceRules.ConditionSource dioriteOutcropBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.26D, -0.04D);
                    SurfaceRules.ConditionSource tuffScreeBand = SurfaceRules.noiseCondition(Noises.PATCH, 0.24D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    // Sheer crag walls: banded Aureate Calcite, Calcite, Aegis-Plated Stone, Diorite, Tuff, and Stone
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            highCrags132,
                                                            SurfaceRules.ifTrue(aureateStrataRibbon, aureateCalcite)
                                                    ),
                                                    SurfaceRules.ifTrue(aureateSummitBand, aureateCalcite),
                                                    SurfaceRules.ifTrue(calciteTerraceBand, calcite),
                                                    SurfaceRules.ifTrue(aegisSlabBand, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(dioriteOutcropBand, diorite),
                                                    SurfaceRules.ifTrue(tuffScreeBand, tuff),
                                                    stone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(
                                                                            summitCrags158,
                                                                            SurfaceRules.sequence(
                                                                                    SurfaceRules.ifTrue(aureateStrataRibbon, aureateCalcite),
                                                                                    SurfaceRules.ifTrue(aureateSummitBand, aureateCalcite),
                                                                                    SurfaceRules.ifTrue(calciteTerraceBand, calcite),
                                                                                    SurfaceRules.ifTrue(aegisSlabBand, aegisPlatedStone),
                                                                                    SurfaceRules.ifTrue(dioriteOutcropBand, diorite),
                                                                                    stone
                                                                            )
                                                                    ),
                                                                    SurfaceRules.ifTrue(
                                                                            highCrags132,
                                                                            SurfaceRules.ifTrue(aureateStrataRibbon, aureateCalcite)
                                                                    ),
                                                                    SurfaceRules.ifTrue(aureateSummitBand, aureateCalcite),
                                                                    SurfaceRules.ifTrue(calciteTerraceBand, calcite),
                                                                    SurfaceRules.ifTrue(aegisSlabBand, aegisPlatedStone),
                                                                    SurfaceRules.ifTrue(dioriteOutcropBand, diorite),
                                                                    SurfaceRules.ifTrue(tuffScreeBand, tuff),
                                                                    stone
                                                            )
                                                    ),
                                                    // Mountain ledge pool basins: warm Aureate Calcite & Calcite
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(aureateSummitBand, aureateCalcite),
                                                            calcite
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            highCrags132,
                                                            SurfaceRules.ifTrue(aureateStrataRibbon, aureateCalcite)
                                                    ),
                                                    SurfaceRules.ifTrue(aureateSummitBand, aureateCalcite),
                                                    SurfaceRules.ifTrue(calciteTerraceBand, calcite),
                                                    SurfaceRules.ifTrue(aegisSlabBand, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(dioriteOutcropBand, diorite),
                                                    tuff
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(aegisSlabBand, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(dioriteOutcropBand, diorite),
                                                    SurfaceRules.ifTrue(tuffScreeBand, tuff),
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #28 — 3.28 Storm-Swept Ridges (Overworld | Storm + Aegis | Uncommon)
        // Spec: High Wind-Scoured Ice-Crowned Alpine Ridges & Storm Passes (Y > 120):
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F of Polar Zone 1 (#1-#18)
        //   - Slices 1 & 2 (Deep-Inland Peak Chains): C = [0.71, 1.00] (> 0.70 of #21),
        //     H = [-0.35, 0.37] (> -0.36 of #26, < 0.38 of #27), E = [-1.00, -0.38] (< -0.37 of #20),
        //     |W| = [0.39, 1.00] (> 0.38 of #24)
        //   - Slices 3 & 4 (Coastal-to-Mid-Inland High Storm Ridges): C = [0.22, 0.64] (< 0.65 of #24),
        //     H = [-0.35, 1.00] (> -0.36 of #26), E = [-1.00, -0.38], |W| = [0.12, 0.38] (< 0.39 of #26,
        //     < 0.40 of #21/#22/#23/#25, < 0.42 of #27)
        //   - 100% brick-free natural surface mosaic of Stone, Andesite, Tuff, Aegis-Plated Stone,
        //     Packed Ice, Blue Ice, Zephyr Ice, Snow Block, Fulgurite Block, Wind-Sheared Fulgurite,
        //     and Coarse Gravel.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.STORM_SWEPT_RIDGES)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(0.4001F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-1.00F, -0.4001F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 3/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(0.00F, 0.40F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 4/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-0.40F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource windShearedFulgurite = SurfaceRules.state(
                            resolveRegisteredBlockState("wind_sheared_fulgurite",
                                    () -> ModBlocks.WIND_SHEARED_FULGURITE.get(), Blocks.TUFF));
                    SurfaceRules.RuleSource chargedFulgurite = SurfaceRules.state(
                            resolveRegisteredBlockState("charged_fulgurite",
                                    () -> ModBlocks.CHARGED_FULGURITE.get(), Blocks.PACKED_ICE));
                    SurfaceRules.RuleSource fulguriteBlock = SurfaceRules.state(
                            resolveRegisteredBlockState("fulgurite_block",
                                    () -> ModBlocks.FULGURITE_BLOCK.get(), Blocks.TUFF));
                    SurfaceRules.RuleSource fulguriteIce = SurfaceRules.state(
                            resolveRegisteredBlockState("fulgurite_ice",
                                    () -> ModBlocks.FULGURITE_ICE.get(), Blocks.PACKED_ICE));
                    SurfaceRules.RuleSource zephyrIce = SurfaceRules.state(
                            resolveRegisteredBlockState("zephyr_ice",
                                    () -> ModBlocks.ZEPHYR_ICE.get(), Blocks.PACKED_ICE));
                    SurfaceRules.RuleSource aegisPlatedStone = SurfaceRules.state(
                            resolveRegisteredBlockState("aegis_plated_stone",
                                    () -> ModBlocks.AEGIS_PLATED_STONE.get(), Blocks.ANDESITE));
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel",
                                    () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));

                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource andesite = SurfaceRules.state(Blocks.ANDESITE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource deepslate = SurfaceRules.state(Blocks.DEEPSLATE.defaultBlockState());

                    SurfaceRules.ConditionSource aboveY138 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(138), 0);
                    SurfaceRules.ConditionSource summitY164 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(164), 0);

                    // Natural storm-ridge strata bands (0 bricks!)
                    SurfaceRules.ConditionSource chargedScarRibbon = SurfaceRules.noiseCondition(Noises.CALCITE, 0.018D, 0.028D);
                    SurfaceRules.ConditionSource windFulguriteRibbon = SurfaceRules.noiseCondition(Noises.RIDGE, 0.54D, 1.0D);
                    SurfaceRules.ConditionSource fulguriteScarBand = SurfaceRules.noiseCondition(Noises.CALCITE, -0.045D, 0.018D);
                    SurfaceRules.ConditionSource zephyrIceCrown = SurfaceRules.noiseCondition(Noises.ICE, 0.44D, 1.0D);
                    SurfaceRules.ConditionSource blueIceFinBand = SurfaceRules.noiseCondition(Noises.ICE, 0.24D, 0.44D);
                    SurfaceRules.ConditionSource packedIceCapBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.22D, 1.0D);
                    SurfaceRules.ConditionSource fulguriteIceBand = SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.48D, 1.0D);
                    SurfaceRules.ConditionSource aegisButtressBand = SurfaceRules.noiseCondition(Noises.RIDGE, 0.20D, 0.54D);
                    SurfaceRules.ConditionSource snowDriftBand28 = SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.16D, 0.48D);
                    SurfaceRules.ConditionSource andesiteBand28 = SurfaceRules.noiseCondition(Noises.SURFACE, -0.24D, 0.22D);
                    SurfaceRules.ConditionSource coarseGravelPassBand = SurfaceRules.noiseCondition(Noises.GRAVEL, 0.28D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    // Sheer wind-scoured cliffs: Aegis-Plated Stone, Wind-Sheared Fulgurite, Packed/Blue Ice & Andesite/Stone
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(aboveY138, SurfaceRules.ifTrue(chargedScarRibbon, chargedFulgurite)),
                                                    SurfaceRules.ifTrue(windFulguriteRibbon, windShearedFulgurite),
                                                    SurfaceRules.ifTrue(summitY164, SurfaceRules.ifTrue(blueIceFinBand, blueIce)),
                                                    SurfaceRules.ifTrue(aboveY138, SurfaceRules.ifTrue(zephyrIceCrown, zephyrIce)),
                                                    SurfaceRules.ifTrue(aegisButtressBand, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(andesiteBand28, andesite),
                                                    stone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    // High ice-crowned ridge summits (Y >= 164)
                                                                    SurfaceRules.ifTrue(
                                                                            summitY164,
                                                                            SurfaceRules.sequence(
                                                                                    SurfaceRules.ifTrue(chargedScarRibbon, chargedFulgurite),
                                                                                    SurfaceRules.ifTrue(windFulguriteRibbon, windShearedFulgurite),
                                                                                    SurfaceRules.ifTrue(zephyrIceCrown, zephyrIce),
                                                                                    SurfaceRules.ifTrue(blueIceFinBand, blueIce),
                                                                                    SurfaceRules.ifTrue(fulguriteIceBand, fulguriteIce),
                                                                                    SurfaceRules.ifTrue(packedIceCapBand, packedIce),
                                                                                    SurfaceRules.ifTrue(aegisButtressBand, aegisPlatedStone),
                                                                                    snowBlock
                                                                            )
                                                                    ),
                                                                    // Upper storm ridges (Y >= 138)
                                                                    SurfaceRules.ifTrue(
                                                                            aboveY138,
                                                                            SurfaceRules.sequence(
                                                                                    SurfaceRules.ifTrue(chargedScarRibbon, chargedFulgurite),
                                                                                    SurfaceRules.ifTrue(windFulguriteRibbon, windShearedFulgurite),
                                                                                    SurfaceRules.ifTrue(fulguriteScarBand, fulguriteBlock),
                                                                                    SurfaceRules.ifTrue(zephyrIceCrown, zephyrIce),
                                                                                    SurfaceRules.ifTrue(packedIceCapBand, packedIce),
                                                                                    SurfaceRules.ifTrue(snowDriftBand28, snowBlock),
                                                                                    SurfaceRules.ifTrue(aegisButtressBand, aegisPlatedStone),
                                                                                    andesite
                                                                            )
                                                                    ),
                                                                    // Lower ridge cols & valley shoulders
                                                                    SurfaceRules.ifTrue(windFulguriteRibbon, windShearedFulgurite),
                                                                    SurfaceRules.ifTrue(fulguriteScarBand, fulguriteBlock),
                                                                    SurfaceRules.ifTrue(aegisButtressBand, aegisPlatedStone),
                                                                    SurfaceRules.ifTrue(snowDriftBand28, snowBlock),
                                                                    SurfaceRules.ifTrue(coarseGravelPassBand, coarseGravel),
                                                                    SurfaceRules.ifTrue(andesiteBand28, andesite),
                                                                    tuff
                                                            )
                                                    ),
                                                    // Tarn & mountain basin beds
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(zephyrIceCrown, packedIce),
                                                            coarseGravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(windFulguriteRibbon, windShearedFulgurite),
                                                    SurfaceRules.ifTrue(summitY164, packedIce),
                                                    SurfaceRules.ifTrue(aegisButtressBand, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(andesiteBand28, andesite),
                                                    tuff
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(aegisButtressBand, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(andesiteBand28, andesite),
                                                    deepslate
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #29 — 3.29 Spore-Wood Alpine (Overworld | Spore + Taiga | Uncommon)
        // Spec: Cold Pine & Spore-Wood U-Shaped Valleys, Giant Mushrooms & Yellow Spore Mist (0 Rime!):
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F of Polar Zone 1 (#1-#18)
        //   - Slice 1 (Humid U-Valley Spore-Taiga): H = [-0.08, 1.00] (> -0.10 of #20),
        //     C = [0.12, 0.96], E = [-0.37, 0.20] (> -0.38 of #21/#24/#26/#27/#28, < 0.22 of #22,
        //     < 0.25 of #19), W = [-0.39, 0.39] (inside (-0.40, 0.40) of #23 & #25)
        //   - Slices 2 & 3 (Cool Conifer Spore-Wood Hills): H = [-1.00, -0.22] (< -0.20 of #25 & #23),
        //     C = [0.18, 0.94], E = [-0.37, 0.20], |W| = [0.40, 1.00] (> 0.38 of #20)
        //   - 100% brick-free & Rime-free natural surface mosaic of Mycelial Taiga-Loam, Podzol,
        //     Frozen Spore Moss, Spore-Glazed Ice, Coarse Dirt, Snow Block, Mossy Cobblestone, Tuff & Stone.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.SPORE_WOOD_ALPINE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/3
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(0.3501F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/3
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-1.00F, -0.3501F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 3/3
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-0.35F, 0.35F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource mycelialTaigaLoam = SurfaceRules.state(
                            resolveRegisteredBlockState("mycelial_taiga_loam",
                                    () -> ModBlocks.MYCELIAL_TAIGA_LOAM.get(), Blocks.PODZOL));
                    SurfaceRules.RuleSource frozenSporeMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("frozen_spore_moss",
                                    () -> ModBlocks.FROZEN_SPORE_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource sporeGlazedIce = SurfaceRules.state(
                            resolveRegisteredBlockState("spore_glazed_ice",
                                    () -> ModBlocks.SPORE_GLAZED_ICE.get(), Blocks.PACKED_ICE));
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel",
                                    () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));

                    SurfaceRules.RuleSource podzol = SurfaceRules.state(Blocks.PODZOL.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource andesite = SurfaceRules.state(Blocks.ANDESITE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource mossyCobble = SurfaceRules.state(Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());

                    SurfaceRules.ConditionSource highSnowShoulders = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(146), 0);
                    SurfaceRules.ConditionSource sporeMossBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.26D, 1.0D);
                    SurfaceRules.ConditionSource taigaLoamBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.14D, 1.0D);
                    SurfaceRules.ConditionSource sporeIceEdgeBand = SurfaceRules.noiseCondition(Noises.ICE, 0.46D, 1.0D);
                    SurfaceRules.ConditionSource snowDriftBand29 = SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource coarseDirtBand29 = SurfaceRules.noiseCondition(Noises.SURFACE, -0.36D, -0.14D);
                    SurfaceRules.ConditionSource mossyCliffBand29 = SurfaceRules.noiseCondition(Noises.CALCITE, 0.32D, 1.0D);
                    SurfaceRules.ConditionSource andesiteCliffBand29 = SurfaceRules.noiseCondition(Noises.SURFACE, 0.16D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(mossyCliffBand29, mossyCobble),
                                                    SurfaceRules.ifTrue(andesiteCliffBand29, andesite),
                                                    tuff
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(highSnowShoulders,
                                                                            SurfaceRules.sequence(
                                                                                    SurfaceRules.ifTrue(sporeMossBand, frozenSporeMoss),
                                                                                    SurfaceRules.ifTrue(taigaLoamBand, mycelialTaigaLoam),
                                                                                    snowBlock
                                                                            )),
                                                                    SurfaceRules.ifTrue(sporeMossBand, frozenSporeMoss),
                                                                    SurfaceRules.ifTrue(taigaLoamBand, mycelialTaigaLoam),
                                                                    SurfaceRules.ifTrue(sporeIceEdgeBand, sporeGlazedIce),
                                                                    SurfaceRules.ifTrue(snowDriftBand29, snowBlock),
                                                                    SurfaceRules.ifTrue(coarseDirtBand29, coarseDirt),
                                                                    podzol
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(sporeIceEdgeBand, sporeGlazedIce),
                                                            SurfaceRules.ifTrue(taigaLoamBand, coarseGravel),
                                                            gravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(taigaLoamBand, mycelialTaigaLoam),
                                                    coarseDirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(andesiteCliffBand29, andesite),
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #30 — 3.30 Mirage Peaks (Overworld | Mirage + Taiga | Rare)
        // Spec: Cold Alpine Silica-Calcite Crags, Taiga Conifer Cols & Temperature-Inversion Glare (0 Aegis, 0 Sedge!):
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F of Polar Zone 1 (#1-#18)
        //   - Erosion [-1.00F, -0.38F] is strictly < -0.37F (#20, #29), < -0.36F (#23, #25), < 0.22F (#22), < 0.25F (#19)
        //   - Humidity [-1.00F, -0.36F] is strictly < -0.35F (#21, #27, #28)
        //   - Slices 1 & 2 (+ / - High-Peak Weirdness Coastal-to-Mid-Inland Mirage Peaks):
        //     C = [0.18F, 0.43F] (< 0.44F of #26, < 0.65F of #24), |W| = [0.39F, 1.00F], D = [-2.50F, 1.95F]
        //   - Slice 3 (Mid-Weirdness High-Inland Mirage Ridges & Pine Cols):
        //     C = [0.22F, 0.64F] (< 0.65F of #24), W = [-0.38F, 0.38F] (< 0.39F of #26), D = [-2.50F, 1.95F]
        //   - 100% brick-free & Aegis-free natural surface mosaic of Stone, Diorite, Andesite, Calcite,
        //     Vitreous Crag-Stone, Mirage Taiga-Slate, Podzol, Coarse Dirt, Mossy Cobblestone, Coarse Gravel,
        //     and upper-crag Snow Block dusting strictly at Y >= 162.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.MIRAGE_CRAGS)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/3
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(0.3501F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/3
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-1.00F, -0.3501F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 3/3
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-0.35F, 0.35F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource vitreousStone = SurfaceRules.state(
                            resolveRegisteredBlockState("vitreous_stone",
                                    () -> ModBlocks.VITREOUS_STONE.get(), Blocks.CALCITE));
                    SurfaceRules.RuleSource mirageStrata = SurfaceRules.state(
                            resolveRegisteredBlockState("mirage_strata_stone",
                                    () -> ModBlocks.MIRAGE_STRATA_STONE.get(), Blocks.DIORITE));
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel",
                                    () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));

                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource diorite = SurfaceRules.state(Blocks.DIORITE.defaultBlockState());
                    SurfaceRules.RuleSource andesite = SurfaceRules.state(Blocks.ANDESITE.defaultBlockState());
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());
                    SurfaceRules.RuleSource podzol = SurfaceRules.state(Blocks.PODZOL.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource mossyCobble = SurfaceRules.state(Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());

                    SurfaceRules.ConditionSource upperSnowCrags = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(162), 0);
                    SurfaceRules.ConditionSource aboveTreeline = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(148), 0);
                    SurfaceRules.ConditionSource vitreousBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.28D, 1.0D);
                    SurfaceRules.ConditionSource calciteBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.08D, 0.28D);
                    SurfaceRules.ConditionSource strataBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.18D, 1.0D);
                    SurfaceRules.ConditionSource snowPatch30 = SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.32D, 1.0D);
                    SurfaceRules.ConditionSource podzolColBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.18D, 0.24D);
                    SurfaceRules.ConditionSource mossyBand30 = SurfaceRules.noiseCondition(Noises.ICE, 0.36D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(vitreousBand, vitreousStone),
                                                    SurfaceRules.ifTrue(calciteBand, calcite),
                                                    SurfaceRules.ifTrue(strataBand, mirageStrata),
                                                    diorite
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    // Upper high-altitude crags (>= Y 162): Vitreous rock, Calcite & light snow dusting
                                                                    SurfaceRules.ifTrue(upperSnowCrags,
                                                                            SurfaceRules.sequence(
                                                                                    SurfaceRules.ifTrue(vitreousBand, vitreousStone),
                                                                                    SurfaceRules.ifTrue(calciteBand, calcite),
                                                                                    SurfaceRules.ifTrue(snowPatch30, snowBlock),
                                                                                    SurfaceRules.ifTrue(strataBand, mirageStrata),
                                                                                    diorite
                                                                            )),
                                                                    // Mid-to-high alpine ledges (Y 148..161): Vitreous Stone, Mirage Taiga-Slate & Calcite
                                                                    SurfaceRules.ifTrue(aboveTreeline,
                                                                            SurfaceRules.sequence(
                                                                                    SurfaceRules.ifTrue(vitreousBand, vitreousStone),
                                                                                    SurfaceRules.ifTrue(strataBand, mirageStrata),
                                                                                    SurfaceRules.ifTrue(calciteBand, calcite),
                                                                                    diorite
                                                                            )),
                                                                    // Lower sheltered conifer cols (< Y 148): Podzol, Coarse Dirt, Mossy Cobble & Taiga-Slate
                                                                    SurfaceRules.ifTrue(vitreousBand, vitreousStone),
                                                                    SurfaceRules.ifTrue(podzolColBand, podzol),
                                                                    SurfaceRules.ifTrue(mossyBand30, mossyCobble),
                                                                    SurfaceRules.ifTrue(strataBand, mirageStrata),
                                                                    coarseDirt
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(calciteBand, calcite),
                                                            coarseGravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(strataBand, mirageStrata),
                                                    SurfaceRules.ifTrue(aboveTreeline, diorite),
                                                    coarseDirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(calciteBand, diorite),
                                                    SurfaceRules.ifTrue(mossyBand30, andesite),
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #31 — 3.31 Amber Pine-Vale (Overworld | Oasis + Taiga | Uncommon)
        // Spec: Sheltered U-Shaped Boreal Pine-Oasis Sanctuary Vales (0 bricks, 0 Rime, 0 Aegis, 0 sedge):
        //   - Temperature [-0.44F, -0.15F] is strictly > -0.45F of Polar Zone 1 (#1-#18)
        //   - Erosion [0.21F, 1.00F] is strictly > 0.20F (#20, #23, #25, #29) and > -0.38F (#21, #24, #26, #27, #28, #30)
        //   - Slice 1 (Mid-Weirdness Moderate-Humidity Boreal Pine-Vales):
        //     H = [-0.35F, 0.04F] (< 0.05F of #19, < 0.10F of #22), C = [0.08F, 0.92F], W = [-0.39F, 0.39F]
        //   - Slice 2 (Deep-Inland Humid Warm-Spring Pine-Vales):
        //     H = [0.05F, 0.85F], C = [0.56F, 0.95F] (> 0.55F of #19), W = [-0.39F, 0.39F] (< 0.40F of #22)
        //   - Slices 3 & 4 (+ / - Valley-Flank Weirdness Sheltered Pine-Vales):
        //     H = [-0.45F, 0.09F] (< 0.10F of #22), C = [0.12F, 0.88F], |W| = [0.40F, 1.00F] (> 0.39F of #19)
        //   - Surface mosaic: Resinous Pine-Duff, Podzol, Coarse Dirt, Vitae Spring Stone creek beds,
        //     Granite/Andesite/Tuff cliffs, and snow-dusted upper ridges strictly at Y >= 146.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.AMBER_PINE_VALE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(0.4001F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-1.00F, -0.4001F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 3/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(0.00F, 0.40F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 4/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-0.40F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource resinousDuff = SurfaceRules.state(
                            resolveBlock("resinous_pine_duff", Blocks.PODZOL).defaultBlockState());
                    SurfaceRules.RuleSource seepingPitch = SurfaceRules.state(
                            resolveBlock("seeping_pine_pitch", Blocks.GRANITE).defaultBlockState());
                    SurfaceRules.RuleSource vitaeSpringStone = SurfaceRules.state(
                            resolveBlock("vitae_spring_stone", Blocks.TUFF).defaultBlockState());

                    SurfaceRules.RuleSource podzol = SurfaceRules.state(Blocks.PODZOL.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource granite = SurfaceRules.state(Blocks.GRANITE.defaultBlockState());
                    SurfaceRules.RuleSource andesite = SurfaceRules.state(Blocks.ANDESITE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());

                    SurfaceRules.ConditionSource highRidgeSnow = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(146), 0);
                    SurfaceRules.ConditionSource duffBand31 = SurfaceRules.noiseCondition(Noises.SURFACE, 0.14D, 1.0D);
                    SurfaceRules.ConditionSource podzolBand31 = SurfaceRules.noiseCondition(Noises.SURFACE, -0.22D, 0.14D);
                    SurfaceRules.ConditionSource pitchSeepBand31 = SurfaceRules.noiseCondition(Noises.CALCITE, 0.56D, 1.0D);
                    SurfaceRules.ConditionSource vitaeBedBand31 = SurfaceRules.noiseCondition(Noises.ICE, 0.20D, 1.0D);
                    SurfaceRules.ConditionSource graniteCliffBand31 = SurfaceRules.noiseCondition(Noises.CALCITE, 0.12D, 0.56D);
                    SurfaceRules.ConditionSource snowPatch31 = SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.24D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(pitchSeepBand31, seepingPitch),
                                                    SurfaceRules.ifTrue(graniteCliffBand31, granite),
                                                    andesite
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(highRidgeSnow,
                                                                            SurfaceRules.sequence(
                                                                                    SurfaceRules.ifTrue(snowPatch31, snowBlock),
                                                                                    SurfaceRules.ifTrue(graniteCliffBand31, granite),
                                                                                    podzol
                                                                            )),
                                                                    SurfaceRules.ifTrue(pitchSeepBand31, seepingPitch),
                                                                    SurfaceRules.ifTrue(duffBand31, resinousDuff),
                                                                    SurfaceRules.ifTrue(podzolBand31, podzol),
                                                                    coarseDirt
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(vitaeBedBand31, vitaeSpringStone),
                                                            SurfaceRules.ifTrue(duffBand31, resinousDuff),
                                                            gravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(duffBand31, resinousDuff),
                                                    coarseDirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(graniteCliffBand31, granite),
                                                    tuff,
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #32 — 3.32 Dust-Scoured Alpine (Overworld | Dust + Aegis | Uncommon)
        // Spec: Very High continentalness mountain chains & dry wind-scoured saddles,
        //       Low erosion yardang fins & dry rain-shadow plateaus, Medium weirdness,
        //       strictly 0% 6D overlap across all 32 active biomes.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.DUST_SCOURED_ALPINE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(0.4001F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-1.00F, -0.4001F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 3/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(0.00F, 0.40F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 4/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-0.40F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource windScouredLoess = SurfaceRules.state(
                            resolveBlock("wind_scoured_loess", Blocks.COARSE_DIRT).defaultBlockState());
                    SurfaceRules.RuleSource abrasiveGritDrift = SurfaceRules.state(
                            resolveBlock("abrasive_grit_drift", Blocks.GRAVEL).defaultBlockState());
                    SurfaceRules.RuleSource greySand = SurfaceRules.state(
                            resolveBlock("grey_sand", Blocks.SAND).defaultBlockState());
                    SurfaceRules.RuleSource aegisPlatedStone = SurfaceRules.state(
                            resolveBlock("aegis_plated_stone", Blocks.ANDESITE).defaultBlockState());
                    SurfaceRules.RuleSource quartzRubble = SurfaceRules.state(
                            resolveBlock("quartz_rubble", Blocks.GRAVEL).defaultBlockState());

                    SurfaceRules.RuleSource andesite = SurfaceRules.state(Blocks.ANDESITE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());

                    SurfaceRules.ConditionSource gritPocketBand32 = SurfaceRules.noiseCondition(Noises.CALCITE, 0.54D, 1.0D);
                    SurfaceRules.ConditionSource greySandSheetBand32 = SurfaceRules.noiseCondition(Noises.SURFACE, 0.22D, 1.0D);
                    SurfaceRules.ConditionSource loessBand32 = SurfaceRules.noiseCondition(Noises.SURFACE, -0.26D, 0.22D);
                    SurfaceRules.ConditionSource aegisRibBand32 = SurfaceRules.noiseCondition(Noises.ICE, 0.38D, 1.0D);
                    SurfaceRules.ConditionSource calciteFinBand32 = SurfaceRules.noiseCondition(Noises.CALCITE, 0.16D, 0.54D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(aegisRibBand32, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(calciteFinBand32, calcite),
                                                    SurfaceRules.ifTrue(loessBand32, tuff),
                                                    andesite
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(gritPocketBand32, abrasiveGritDrift),
                                                                    SurfaceRules.ifTrue(aegisRibBand32, aegisPlatedStone),
                                                                    SurfaceRules.ifTrue(greySandSheetBand32, greySand),
                                                                    SurfaceRules.ifTrue(loessBand32, windScouredLoess),
                                                                    andesite
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(loessBand32, windScouredLoess),
                                                            SurfaceRules.ifTrue(calciteFinBand32, quartzRubble),
                                                            gravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(greySandSheetBand32, windScouredLoess),
                                                    SurfaceRules.ifTrue(loessBand32, windScouredLoess),
                                                    tuff
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(aegisRibBand32, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(calciteFinBand32, tuff),
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #33 — 3.33 Blood-Stone Ridges (Overworld | Blood + Aegis | Rare)
        // Spec: High continentalness inland mountain ridges, Low erosion steep cliffs,
        //       High weirdness crimson color transitions, Quartz-striped Red Terracotta
        //       & Sanguine Stone with Crimson Ridge-Moss & Red Clay Sand (0 passive hazard).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.BLOOD_STONE_RIDGES)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(0.4001F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-1.00F, -0.4001F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 3/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(0.00F, 0.40F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 4/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-0.40F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource sanguineStone = SurfaceRules.state(
                            resolveBlock("sanguine_stone", Blocks.RED_TERRACOTTA).defaultBlockState());
                    SurfaceRules.RuleSource crimsonRidgeMoss = SurfaceRules.state(
                            resolveBlock("crimson_ridge_moss", Blocks.MOSS_BLOCK).defaultBlockState());
                    SurfaceRules.RuleSource redClaySand = SurfaceRules.state(
                            resolveBlock("red_clay_sand", Blocks.RED_SAND).defaultBlockState());
                    SurfaceRules.RuleSource aegisPlatedStone = SurfaceRules.state(
                            resolveBlock("aegis_plated_stone", Blocks.TUFF).defaultBlockState());

                    SurfaceRules.RuleSource redTerracotta = SurfaceRules.state(Blocks.RED_TERRACOTTA.defaultBlockState());
                    SurfaceRules.RuleSource terracotta = SurfaceRules.state(Blocks.TERRACOTTA.defaultBlockState());
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());
                    SurfaceRules.RuleSource smoothQuartz = SurfaceRules.state(Blocks.SMOOTH_QUARTZ.defaultBlockState());

                    SurfaceRules.ConditionSource quartzStripeBand33 = SurfaceRules.noiseCondition(Noises.CALCITE, 0.14D, 0.30D);
                    SurfaceRules.ConditionSource calciteStripeBand33 = SurfaceRules.noiseCondition(Noises.CALCITE, -0.26D, -0.10D);
                    SurfaceRules.ConditionSource aegisRibBand33 = SurfaceRules.noiseCondition(Noises.ICE, 0.42D, 1.0D);
                    SurfaceRules.ConditionSource crimsonMossBand33 = SurfaceRules.noiseCondition(Noises.SURFACE, 0.10D, 0.62D);
                    SurfaceRules.ConditionSource redClayBand33 = SurfaceRules.noiseCondition(Noises.SURFACE, -0.34D, -0.10D);
                    SurfaceRules.ConditionSource sanguineJasperBand33 = SurfaceRules.noiseCondition(Noises.SURFACE, -1.0D, 0.10D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(quartzStripeBand33, smoothQuartz),
                                                    SurfaceRules.ifTrue(calciteStripeBand33, calcite),
                                                    SurfaceRules.ifTrue(aegisRibBand33, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(sanguineJasperBand33, sanguineStone),
                                                    redTerracotta
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(quartzStripeBand33, smoothQuartz),
                                                                    SurfaceRules.ifTrue(calciteStripeBand33, calcite),
                                                                    SurfaceRules.ifTrue(aegisRibBand33, aegisPlatedStone),
                                                                    SurfaceRules.ifTrue(crimsonMossBand33, crimsonRidgeMoss),
                                                                    SurfaceRules.ifTrue(redClayBand33, redClaySand),
                                                                    SurfaceRules.ifTrue(sanguineJasperBand33, sanguineStone),
                                                                    redTerracotta
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(calciteStripeBand33, calcite),
                                                            SurfaceRules.ifTrue(sanguineJasperBand33, sanguineStone),
                                                            redClaySand
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(quartzStripeBand33, calcite),
                                                    SurfaceRules.ifTrue(aegisRibBand33, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(sanguineJasperBand33, sanguineStone),
                                                    redTerracotta
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(aegisRibBand33, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(calciteStripeBand33, calcite),
                                                    SurfaceRules.ifTrue(sanguineJasperBand33, sanguineStone),
                                                    terracotta
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #34 — 3.34 Astral Valleys (Overworld | Astral + Taiga | Rare)
        // Spec: Medium continentalness inland subalpine valleys, High erosion smooth
        //       rolling U-valleys, High weirdness starlight transitions, Star-Sparkle
        //       Grass over Starlit Taiga-Loam & Auroral Feather-Moss (0 passive hazard).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.ASTRAL_VALLEYS)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(0.4001F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-1.00F, -0.4001F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 3/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(0.00F, 0.40F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 4/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-0.22F, 1.00F)
                        .depth(-2.50F, 0.35F)
                        .weirdness(-0.40F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource starSparkleGrass = SurfaceRules.state(
                            resolveBlock("star_sparkle_grass_block", Blocks.GRASS_BLOCK).defaultBlockState());
                    SurfaceRules.RuleSource starlitTaigaLoam = SurfaceRules.state(
                            resolveBlock("starlit_taiga_loam", Blocks.PODZOL).defaultBlockState());
                    SurfaceRules.RuleSource auroralFeatherMoss = SurfaceRules.state(
                            resolveBlock("auroral_feather_moss", Blocks.MOSS_BLOCK).defaultBlockState());
                    SurfaceRules.RuleSource astralMarble = SurfaceRules.state(
                            resolveBlock("astral_marble", Blocks.CALCITE).defaultBlockState());
                    SurfaceRules.RuleSource astralImpactite = SurfaceRules.state(
                            resolveBlock("astral_impactite", Blocks.DEEPSLATE).defaultBlockState());

                    SurfaceRules.RuleSource deepslate = SurfaceRules.state(Blocks.DEEPSLATE.defaultBlockState());

                    SurfaceRules.ConditionSource mossBand34 = SurfaceRules.noiseCondition(Noises.SURFACE, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource loamBand34 = SurfaceRules.noiseCondition(Noises.SURFACE, -0.46D, -0.24D);
                    SurfaceRules.ConditionSource marbleStreak34 = SurfaceRules.noiseCondition(Noises.CALCITE, 0.24D, 0.56D);
                    SurfaceRules.ConditionSource impactiteRib34 = SurfaceRules.noiseCondition(Noises.ICE, 0.44D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(marbleStreak34, astralMarble),
                                                    SurfaceRules.ifTrue(impactiteRib34, astralImpactite),
                                                    starlitTaigaLoam
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(impactiteRib34, astralImpactite),
                                                                    SurfaceRules.ifTrue(marbleStreak34, astralMarble),
                                                                    SurfaceRules.ifTrue(mossBand34, auroralFeatherMoss),
                                                                    SurfaceRules.ifTrue(loamBand34, starlitTaigaLoam),
                                                                    starSparkleGrass
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(marbleStreak34, astralMarble),
                                                            starlitTaigaLoam
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(marbleStreak34, astralMarble),
                                                    starlitTaigaLoam
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(marbleStreak34, astralMarble),
                                                    SurfaceRules.ifTrue(impactiteRib34, astralImpactite),
                                                    deepslate
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #35 — 3.35 Aura Alpine (Overworld | Aura + Aegis | Rare)
        // Spec: High continentalness mountain chains, Low erosion sharp glacial horns &
        //       knife-edge arêtes above valley cloud seas (<= Y=126), High peak weirdness.
        //       100% 6D-disjoint across all 35 biomes (0.000000% overlap):
        //         - Slices 1 & 2: T=[-0.44, -0.15], H=[0.38, 1.00], C=[0.14, 0.34],
        //           E=[-1.00, -0.38], D=[-2.50, 1.95], |W|=[0.40, 1.00]
        //         - Slices 3 & 4: T=[-0.44, -0.15], H=[-1.00, -0.22], C=[0.95, 1.00],
        //           E=[-0.37, -0.22], D=[-2.50, 1.95], |W|=[0.40, 1.00]
        //       Natural surface rules: vanilla Grass Block + Dirt / Coarse Dirt on gentler
        //       alpine benches, and Calcite, Diorite, Andesite, Stone, Aegis-Plated Stone,
        //       and high-summit Zephyr Ice / Snow Block on steep cliffs & high crests.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.AURA_ALPINE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(0.4001F, 1.00F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-1.00F, -0.4001F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 3/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(0.00F, 0.40F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 4/4
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, -0.2225F)
                        .depth(-2.50F, 2.65F)
                        .weirdness(-0.40F, -0.0001F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource aegisPlatedStone = SurfaceRules.state(
                            resolveBlock("aegis_plated_stone", Blocks.ANDESITE).defaultBlockState());
                    SurfaceRules.RuleSource zephyrIce = SurfaceRules.state(
                            resolveBlock("zephyr_ice", Blocks.PACKED_ICE).defaultBlockState());
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveBlock("coarse_gravel", Blocks.GRAVEL).defaultBlockState());

                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());
                    SurfaceRules.RuleSource diorite = SurfaceRules.state(Blocks.DIORITE.defaultBlockState());
                    SurfaceRules.RuleSource andesite = SurfaceRules.state(Blocks.ANDESITE.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource snowBlock = SurfaceRules.state(Blocks.SNOW_BLOCK.defaultBlockState());

                    SurfaceRules.ConditionSource upperCragY144 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(144), 0);
                    SurfaceRules.ConditionSource highSummitY160 = SurfaceRules.yBlockCheck(VerticalAnchor.absolute(160), 0);

                    SurfaceRules.ConditionSource calciteBand35 = SurfaceRules.noiseCondition(Noises.CALCITE, 0.16D, 1.0D);
                    SurfaceRules.ConditionSource dioriteBand35 = SurfaceRules.noiseCondition(Noises.SURFACE, 0.20D, 1.0D);
                    SurfaceRules.ConditionSource aegisVeinBand35 = SurfaceRules.noiseCondition(Noises.RIDGE, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource zephyrCorniceBand35 = SurfaceRules.noiseCondition(Noises.ICE, 0.38D, 1.0D);
                    SurfaceRules.ConditionSource snowDriftBand35 = SurfaceRules.noiseCondition(Noises.POWDER_SNOW, 0.26D, 1.0D);
                    SurfaceRules.ConditionSource coarseDirtBench35 = SurfaceRules.noiseCondition(Noises.SURFACE, -0.38D, -0.16D);
                    SurfaceRules.ConditionSource andesiteBand35 = SurfaceRules.noiseCondition(Noises.SURFACE, -0.16D, 0.20D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    // Steep glacial horn faces & knife-edge arêtes
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(highSummitY160, SurfaceRules.ifTrue(zephyrCorniceBand35, zephyrIce)),
                                                    SurfaceRules.ifTrue(calciteBand35, calcite),
                                                    SurfaceRules.ifTrue(aegisVeinBand35, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(dioriteBand35, diorite),
                                                    SurfaceRules.ifTrue(andesiteBand35, andesite),
                                                    stone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    // High windswept crests & horns (Y >= 160)
                                                                    SurfaceRules.ifTrue(
                                                                            highSummitY160,
                                                                            SurfaceRules.sequence(
                                                                                    SurfaceRules.ifTrue(zephyrCorniceBand35, zephyrIce),
                                                                                    SurfaceRules.ifTrue(calciteBand35, calcite),
                                                                                    SurfaceRules.ifTrue(aegisVeinBand35, aegisPlatedStone),
                                                                                    SurfaceRules.ifTrue(dioriteBand35, diorite),
                                                                                    snowBlock
                                                                            )
                                                                    ),
                                                                    // Upper timberline crags & shoulders (Y >= 144)
                                                                    SurfaceRules.ifTrue(
                                                                            upperCragY144,
                                                                            SurfaceRules.sequence(
                                                                                    SurfaceRules.ifTrue(zephyrCorniceBand35, zephyrIce),
                                                                                    SurfaceRules.ifTrue(snowDriftBand35, snowBlock),
                                                                                    SurfaceRules.ifTrue(calciteBand35, calcite),
                                                                                    SurfaceRules.ifTrue(aegisVeinBand35, aegisPlatedStone),
                                                                                    SurfaceRules.ifTrue(coarseDirtBench35, coarseDirt),
                                                                                    grassBlock
                                                                            )
                                                                    ),
                                                                    // Gentler alpine benches, cols & cirque meadows
                                                                    SurfaceRules.ifTrue(calciteBand35, calcite),
                                                                    SurfaceRules.ifTrue(aegisVeinBand35, aegisPlatedStone),
                                                                    SurfaceRules.ifTrue(coarseDirtBench35, coarseDirt),
                                                                    grassBlock
                                                            )
                                                    ),
                                                    // Submerged sky-tarn & meltwater beds
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(calciteBand35, calcite),
                                                            SurfaceRules.ifTrue(dioriteBand35, coarseGravel),
                                                            dirt
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(highSummitY160, calcite),
                                                    SurfaceRules.ifTrue(calciteBand35, calcite),
                                                    SurfaceRules.ifTrue(aegisVeinBand35, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(coarseDirtBench35, coarseDirt),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(aegisVeinBand35, aegisPlatedStone),
                                                    SurfaceRules.ifTrue(calciteBand35, diorite),
                                                    SurfaceRules.ifTrue(andesiteBand35, andesite),
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #36 — 3.36 Cold Abyssal Chasm (Overworld Caves | Abyss + Taiga | Rare)
        // Finale (18/18) of Climatic Zone 2 & Entropica's first Subterranean Cave Biome!
        // Strictly depth(0.42..1.25) underground beneath Polar & Cold Boreal regions
        // with 0.0% 6D multi-noise overlap against all 35 surface biomes.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.COLD_ABYSSAL_CHASM)
                .dimension(LevelStem.OVERWORLD)
                // Slice 1: +High-Weirdness Subterranean Chasms under Cold Coastal & Boreal Regions
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(-0.95F, 0.37F)
                        .erosion(-0.22F, 0.45F)
                        .depth(0.42F, 1.25F)
                        .weirdness(0.40F, 1.00F)
                        .offset(0.020F)
                        .build())
                // Slice 2: -High-Weirdness Subterranean Chasms under Cold Coastal & Boreal Regions
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.44F, -0.15F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(-0.95F, 0.37F)
                        .erosion(-0.22F, 0.45F)
                        .depth(0.42F, 1.25F)
                        .weirdness(-1.00F, -0.40F)
                        .offset(0.020F)
                        .build())
                // Slice 3: +High-Weirdness Subterranean Chasms under Polar Seas, Fjords & Glaciers
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-1.00F, -0.45F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(-0.95F, 0.85F)
                        .erosion(-0.37F, 0.45F)
                        .depth(0.42F, 1.25F)
                        .weirdness(0.40F, 1.00F)
                        .offset(0.020F)
                        .build())
                // Slice 4: -High-Weirdness Subterranean Chasms under Polar Seas, Fjords & Glaciers
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-1.00F, -0.45F)
                        .humidity(-1.00F, 1.00F)
                        .continentalness(-0.95F, 0.85F)
                        .erosion(-0.37F, 0.45F)
                        .depth(0.42F, 1.25F)
                        .weirdness(-1.00F, -0.40F)
                        .offset(0.020F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource abyssalMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("abyssal_chasm_moss", () -> ModBlocks.ABYSSAL_CHASM_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource deepSeaSlate = SurfaceRules.state(
                            resolveRegisteredBlockState("deep_sea_slate", () -> ModBlocks.DEEP_SEA_SLATE.get(), Blocks.DEEPSLATE));
                    SurfaceRules.RuleSource blueIce = SurfaceRules.state(Blocks.BLUE_ICE.defaultBlockState());
                    SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
                    SurfaceRules.RuleSource basalt = SurfaceRules.state(Blocks.BASALT.defaultBlockState());

                    SurfaceRules.ConditionSource iceShelfNoise = SurfaceRules.noiseCondition(Noises.ICE, 0.36D, 1.0D);
                    SurfaceRules.ConditionSource slatePatchNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.24D, 1.0D);
                    SurfaceRules.ConditionSource basaltBandNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.32D, 1.0D);
                    SurfaceRules.ConditionSource belowCaveRoofY36 = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(36), 0));

                    return SurfaceRules.ifTrue(
                            belowCaveRoofY36,
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(SurfaceRules.steep(), deepSeaSlate),
                                                                    SurfaceRules.ifTrue(iceShelfNoise, packedIce),
                                                                    SurfaceRules.ifTrue(slatePatchNoise, deepSeaSlate),
                                                                    abyssalMoss
                                                            )
                                                    ),
                                                    // Submerged trench floor & cold pools
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(iceShelfNoise, blueIce),
                                                            deepSeaSlate
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(iceShelfNoise, packedIce),
                                                    deepSeaSlate
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_CEILING,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(iceShelfNoise, packedIce),
                                                    SurfaceRules.ifTrue(basaltBandNoise, basalt),
                                                    deepSeaSlate
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_CEILING,
                                            deepSeaSlate
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #37 — 4.37 Mossy Meadow (Overworld | Overgrowth + Vitae | Common)
        // Opening biome (1/22) of Climatic Zone 3: Temperate / Plains / Forests!
        // Strictly temperature(-0.14..0.20) (> -0.15 of all 36 Polar & Cold biomes),
        // gentle rolling coastal-to-near-inland meadows (erosion 0.18..0.72),
        // 0.0% 6D multi-noise overlap against all 36 prior biomes!
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.MOSSY_MEADOW)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/1
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource vitaeMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("vitae_moss", () -> ModBlocks.VITAE_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource overgrownStone = SurfaceRules.state(
                            resolveRegisteredBlockState("overgrown_stone", () -> ModBlocks.OVERGROWN_STONE.get(), Blocks.STONE));
                    SurfaceRules.RuleSource mossBlock = SurfaceRules.state(Blocks.MOSS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());

                    SurfaceRules.ConditionSource vitaeMossHummockNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.24D, 1.0D);
                    SurfaceRules.ConditionSource overgrownStoneBenchNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.14D, 1.0D);
                    SurfaceRules.ConditionSource vanillaMossRibbonNoise = SurfaceRules.noiseCondition(Noises.SURFACE, -0.32D, -0.10D);
                    SurfaceRules.ConditionSource springCalciteNoise = SurfaceRules.noiseCondition(Noises.RIDGE, 0.42D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            overgrownStone
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(vitaeMossHummockNoise, vitaeMoss),
                                                                    SurfaceRules.ifTrue(overgrownStoneBenchNoise, overgrownStone),
                                                                    SurfaceRules.ifTrue(vanillaMossRibbonNoise, mossBlock),
                                                                    grassBlock
                                                            )
                                                    ),
                                                    // Clear spring-fed creek & dew-pond beds
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(springCalciteNoise, calcite),
                                                            clay
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(overgrownStoneBenchNoise, stone),
                                                    overgrownStone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            stone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #38 — 4.38 Whispering Grove (Overworld | Abyss + Overgrowth | Uncommon)
        // Biome 2/22 of Climatic Zone 3: Temperate / Plains / Forests!
        // Humid misty old-growth temperate woodland: temperature(-0.14..0.22),
        // humidity(0.34..0.86) (> 0.32 of Mossy Meadow!), 0.0% 6D overlap across all 38 biomes!
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.WHISPERING_GROVE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/1
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource whisperingMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("whispering_moss", () -> ModBlocks.WHISPERING_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource abyssalRootStone = SurfaceRules.state(
                            resolveRegisteredBlockState("abyssal_root_stone", () -> ModBlocks.ABYSSAL_ROOT_STONE.get(), Blocks.STONE));
                    SurfaceRules.RuleSource mossBlock = SurfaceRules.state(Blocks.MOSS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource tuff = SurfaceRules.state(Blocks.TUFF.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());
                    SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());

                    SurfaceRules.ConditionSource whisperingMossBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.16D, 1.0D);
                    SurfaceRules.ConditionSource rootStoneBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.08D, 1.0D);
                    SurfaceRules.ConditionSource mossRibbonBand = SurfaceRules.noiseCondition(Noises.SURFACE, -0.34D, -0.08D);
                    SurfaceRules.ConditionSource poolCalciteBand = SurfaceRules.noiseCondition(Noises.RIDGE, 0.38D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            abyssalRootStone
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(whisperingMossBand, whisperingMoss),
                                                                    SurfaceRules.ifTrue(rootStoneBand, abyssalRootStone),
                                                                    SurfaceRules.ifTrue(mossRibbonBand, mossBlock),
                                                                    grassBlock
                                                            )
                                                    ),
                                                    // Deep mirror-spring & stream beds
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(poolCalciteBand, calcite),
                                                            clay
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(rootStoneBand, tuff),
                                                    abyssalRootStone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            stone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #39 — 4.39 Static Steppe (Overworld | Lightning + Overgrowth | Uncommon)
        // Biome 3/22 of Climatic Zone 3: Temperate / Plains / Forests!
        // Semi-arid wind-swept continental steppe: temperature(-0.14..0.24) (> -0.15 of Polar/Cold),
        // humidity(-0.72..-0.12) (< -0.08 of Mossy Meadow & < 0.34 of Whispering Grove),
        // 0.0% 6D overlap across all 39 registered Overworld biomes!
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.STATIC_STEPPE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/1
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-1.00F, -0.20F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource steppeTurfStone = SurfaceRules.state(
                            resolveRegisteredBlockState("steppe_turf_stone", () -> ModBlocks.STEPPE_TURF_STONE.get(), Blocks.GRASS_BLOCK));
                    SurfaceRules.RuleSource magneticIronSand = SurfaceRules.state(
                            resolveRegisteredBlockState("magnetic_iron_sand", () -> ModBlocks.MAGNETIC_IRON_SAND.get(), Blocks.SAND));
                    SurfaceRules.RuleSource fulguriteGravelGlass = SurfaceRules.state(
                            resolveRegisteredBlockState("fulgurite_gravel_glass", () -> ModBlocks.FULGURITE_GRAVEL_GLASS.get(), Blocks.GRAVEL));
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());

                    SurfaceRules.ConditionSource ironSandBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.28D, 1.0D);
                    SurfaceRules.ConditionSource fusedGlassSeam = SurfaceRules.noiseCondition(Noises.CALCITE, 0.44D, 1.0D);
                    SurfaceRules.ConditionSource coarseDirtRibbon = SurfaceRules.noiseCondition(Noises.SURFACE, -0.42D, -0.22D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            steppeTurfStone
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(fusedGlassSeam, fulguriteGravelGlass),
                                                                    SurfaceRules.ifTrue(ironSandBand, magneticIronSand),
                                                                    SurfaceRules.ifTrue(coarseDirtRibbon, coarseDirt),
                                                                    steppeTurfStone
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(ironSandBand, magneticIronSand),
                                                            gravel
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            steppeTurfStone
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            stone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #40 — 4.40 Blighted Orchard (Overworld | Blight + Overgrowth | Rare)
        // Biome 4/22 of Climatic Zone 3: Temperate / Plains / Forests!
        // Inland temperate cankered orchard hills: temperature(-0.14..0.20) (> -0.15 of #1-#36),
        // humidity(-0.06..0.32) (> -0.12 of #39 Static Steppe & < 0.34 of #38 Whispering Grove),
        // continentalness(0.24..0.62) (> 0.22 of #37 Mossy Meadow) -> 0.0% 6D overlap across all 40 biomes!
        // Ground uses biome-tinted vanilla grass_block (#6E8544) over dirt with blighted_bark_mulch
        // and rotten_peat hollows (strictly 0 necrotic_soil!).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.BLIGHTED_ORCHARD)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/1
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());
                    SurfaceRules.RuleSource mud = SurfaceRules.state(Blocks.MUD.defaultBlockState());
                    SurfaceRules.RuleSource barkMulch = SurfaceRules.state(
                            resolveRegisteredBlockState("blighted_bark_mulch", () -> ModBlocks.BLIGHTED_BARK_MULCH.get(), Blocks.PODZOL));
                    SurfaceRules.RuleSource rottenPeat = SurfaceRules.state(
                            resolveRegisteredBlockState("rotten_peat", () -> ModBlocks.ROTTEN_PEAT.get(), Blocks.MUD));

                    SurfaceRules.ConditionSource mulchBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.30D, 1.0D);
                    SurfaceRules.ConditionSource peatHollowBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.48D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(peatHollowBand, rottenPeat),
                                                                    SurfaceRules.ifTrue(mulchBand, barkMulch),
                                                                    grassBlock
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(peatHollowBand, mud),
                                                            clay
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(peatHollowBand, rottenPeat),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            stone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #41 — 4.41 Barrow Heath (Overworld | Barrow + Overgrowth | Rare)
        // Biome 5/22 of Climatic Zone 3: Temperate / Plains / Forests!
        // Rolling temperate megalithic moorlands: temperature(-0.14..0.20) (> -0.15 of #1-#36),
        // humidity(-0.06..0.32) (> -0.12 of #39 Static Steppe & < 0.34 of #38 Whispering Grove),
        // continentalness(0.24..0.66) (> 0.22 of #37 Mossy Meadow), and weirdness(-0.48..-0.06)
        // (< 0.06 of #40 Blighted Orchard) -> 0.0% 6D overlap across all 41 biomes!
        // Ground uses Heather-Flecked Barrow Turf (barrow_heath_turf) with Barrow Moss drifts
        // and Rotten Peat hollows over dirt & stone.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.BARROW_HEATH)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/1
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource heathTurf = SurfaceRules.state(
                            resolveRegisteredBlockState("barrow_heath_turf", () -> ModBlocks.BARROW_HEATH_TURF.get(), Blocks.GRASS_BLOCK));
                    SurfaceRules.RuleSource barrowMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("barrow_moss", () -> ModBlocks.BARROW_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource rottenPeat = SurfaceRules.state(
                            resolveRegisteredBlockState("rotten_peat", () -> ModBlocks.ROTTEN_PEAT.get(), Blocks.MUD));
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());
                    SurfaceRules.RuleSource mud = SurfaceRules.state(Blocks.MUD.defaultBlockState());

                    SurfaceRules.ConditionSource mossBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.32D, 1.0D);
                    SurfaceRules.ConditionSource peatHollowBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.48D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(peatHollowBand, rottenPeat),
                                                                    SurfaceRules.ifTrue(mossBand, barrowMoss),
                                                                    heathTurf
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(peatHollowBand, mud),
                                                            clay
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(peatHollowBand, rottenPeat),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            stone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #42 — 4.42 Void-Touched Grasslands (Overworld | Null-U + Overgrowth | Rare)
        // Biome 6/22 of Climatic Zone 3: Temperate / Plains / Forests!
        // Rolling star-speckled prairies with 8-16m circular Void-Stone sinkholes & plucked
        // floating terrain spires: temperature(0.22..0.54) (> 0.20 of #40/#41 & > -0.15 of #1-#36),
        // humidity(-0.08..0.30) (> -0.12 of #39 Static Steppe & < 0.34 of #38 Whispering Grove),
        // continentalness(0.24..0.68) (> 0.22 of #37 Mossy Meadow) -> 0.0% 6D overlap across all 42 biomes!
        // Ground uses Singularity Clover-Turf (null_clover_turf, Row 1 Option C) with Moss cushions
        // and Void Stone rift-margin streaks over dirt & stone.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.VOID_TOUCHED_GRASSLANDS)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/1
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource cloverTurf = SurfaceRules.state(
                            resolveRegisteredBlockState("null_clover_turf", () -> ModBlocks.NULL_CLOVER_TURF.get(), Blocks.GRASS_BLOCK));
                    SurfaceRules.RuleSource voidStone = SurfaceRules.state(
                            resolveRegisteredBlockState("void_stone", () -> ModBlocks.VOID_STONE.get(), Blocks.DEEPSLATE));
                    SurfaceRules.RuleSource moss = SurfaceRules.state(Blocks.MOSS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());

                    SurfaceRules.ConditionSource mossBand = SurfaceRules.noiseCondition(Noises.SURFACE, 0.38D, 1.0D);
                    SurfaceRules.ConditionSource riftMarginBand = SurfaceRules.noiseCondition(Noises.CALCITE, 0.54D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(riftMarginBand, voidStone),
                                                                    SurfaceRules.ifTrue(mossBand, moss),
                                                                    cloverTurf
                                                            )
                                                    ),
                                                    clay
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(riftMarginBand, voidStone),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            stone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #43 — 4.43 Radiant Fields (Overworld | Vitae + Overgrowth | Rare)
        // Biome 7/22 of Climatic Zone 3: Temperate / Plains / Forests!
        // Sunlit golden blossom-pear & travertine spring meadows:
        // temperature(0.25..0.55) (> 0.24 of all Biomes #1-#41!) and
        // humidity(0.34..0.74) (> 0.30 of Biome #42 Void-Touched Grasslands!)
        // -> 0.0% 6D multi-noise overlap across all 43 registered Overworld biomes!
        // Ground uses Gilded Spring-Turf (gilded_vitae_turf, Row 1 Option C) rooted over
        // Aureate Calcite & Vitae Spring Stone (Row 2 Option 0 lean reuse) with Vitae Moss drifts.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.RADIANT_FIELDS)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/1
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource gildedTurf = SurfaceRules.state(
                            resolveRegisteredBlockState("gilded_vitae_turf", () -> ModBlocks.GILDED_VITAE_TURF.get(), Blocks.GRASS_BLOCK));
                    SurfaceRules.RuleSource vitaeMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("vitae_moss", () -> ModBlocks.VITAE_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource springStone = SurfaceRules.state(
                            resolveRegisteredBlockState("vitae_spring_stone", () -> ModBlocks.VITAE_SPRING_STONE.get(), Blocks.CALCITE));
                    SurfaceRules.RuleSource aureateCalcite = SurfaceRules.state(
                            resolveRegisteredBlockState("aureate_calcite", () -> ModBlocks.AUREATE_CALCITE.get(), Blocks.CALCITE));
                    SurfaceRules.RuleSource overgrownAureateCalcite = SurfaceRules.state(
                            resolveRegisteredBlockState("overgrown_aureate_calcite", () -> ModBlocks.OVERGROWN_AUREATE_CALCITE.get(), Blocks.GRASS_BLOCK));
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());

                    SurfaceRules.ConditionSource vitaeMossDrift = SurfaceRules.noiseCondition(Noises.SURFACE, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource overgrownCalciteBench = SurfaceRules.noiseCondition(Noises.CALCITE, 0.16D, 0.50D);
                    SurfaceRules.ConditionSource calciteTerrace = SurfaceRules.noiseCondition(Noises.CALCITE, 0.50D, 1.0D);
                    SurfaceRules.ConditionSource springBench = SurfaceRules.noiseCondition(Noises.RIDGE, 0.44D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            springStone
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(calciteTerrace, aureateCalcite),
                                                                    SurfaceRules.ifTrue(overgrownCalciteBench, overgrownAureateCalcite),
                                                                    SurfaceRules.ifTrue(vitaeMossDrift, vitaeMoss),
                                                                    gildedTurf
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(springBench, aureateCalcite),
                                                            clay
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(calciteTerrace, aureateCalcite),
                                                    springStone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            aureateCalcite
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #44 — 4.44 Storm-Swept Plains (Overworld | Storm + Overgrowth | Uncommon)
        // Biome 8/22 of Climatic Zone 3: Temperate / Plains / Forests!
        // Open wind-battered temperate squall prairies beneath supercell thunderclouds:
        // Point 1 (Coastal-to-Near-Inland Squall Plains): temperature(0.23..0.54) (> 0.22 of #37/#38/#40/#41),
        //         humidity(-0.08..0.32) (> -0.12 of #39 & < 0.34 of #43), continentalness(-0.14..0.22) (< 0.24 of #42).
        // Point 2 (Saturated Storm-Front Flatlands): temperature(-0.14..0.54) (> -0.15 of #1-#36),
        //         humidity(0.88..1.00) (> 0.86 of all Zone 3 biomes #37-#43!).
        // -> 0.0% 6D multi-noise overlap across all 44 registered Overworld biomes!
        // Ground uses Row 1 Option 0 storm-tinted vanilla grass_block (#4E7E58) over dirt with
        // Overgrown Stone bluff outcrops and Row 2 Option 0 vitrified Fulgurite Gravel-Glass strike scars.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.STORM_SWEPT_PLAINS)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 0.05F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(0.0501F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());
                    SurfaceRules.RuleSource overgrownStone = SurfaceRules.state(
                            resolveRegisteredBlockState("overgrown_stone", () -> ModBlocks.OVERGROWN_STONE.get(), Blocks.STONE));
                    SurfaceRules.RuleSource fulguriteGlass = SurfaceRules.state(
                            resolveRegisteredBlockState("fulgurite_gravel_glass", () -> ModBlocks.FULGURITE_GRAVEL_GLASS.get(), Blocks.GRAVEL));

                    SurfaceRules.ConditionSource overgrownOutcropNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.44D, 1.0D);
                    SurfaceRules.ConditionSource lightningScarNoise = SurfaceRules.noiseCondition(Noises.RIDGE, 0.64D, 1.0D);
                    SurfaceRules.ConditionSource creekGravelNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.12D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            overgrownStone
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(lightningScarNoise, fulguriteGlass),
                                                                    SurfaceRules.ifTrue(overgrownOutcropNoise, overgrownStone),
                                                                    grassBlock
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(lightningScarNoise, fulguriteGlass),
                                                            SurfaceRules.ifTrue(creekGravelNoise, gravel),
                                                            clay
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(overgrownOutcropNoise, stone),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            stone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #45 — 4.45 Spore Orchard (Overworld | Spore + Overgrowth | Uncommon)
        // Spec: Temperate Zone 3 (9 / 22), rolling U-shaped humid orchard valleys.
        //       Row 1 Option 0: Chartreuse-tinted vanilla Grass Block (#9BA83E) over Dirt,
        //       interwoven with existing Mycelial Taiga Loam, Vitae Moss, Muddy brook banks,
        //       and Overgrown Stone outcrops (0 new turf blocks).
        //       0.0% 6D overlap across all 45 active Overworld biomes.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.SPORE_ORCHARD)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 0.05F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(0.0501F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource mud = SurfaceRules.state(Blocks.MUD.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());
                    SurfaceRules.RuleSource mycelialLoam = SurfaceRules.state(
                            resolveRegisteredBlockState("mycelial_taiga_loam", () -> ModBlocks.MYCELIAL_TAIGA_LOAM.get(), Blocks.PODZOL));
                    SurfaceRules.RuleSource overgrownStone = SurfaceRules.state(
                            resolveRegisteredBlockState("overgrown_stone", () -> ModBlocks.OVERGROWN_STONE.get(), Blocks.STONE));
                    SurfaceRules.RuleSource vitaeMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("vitae_moss", () -> ModBlocks.VITAE_MOSS.get(), Blocks.MOSS_BLOCK));

                    SurfaceRules.ConditionSource mycelialLoamPatchNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.34D, 1.0D);
                    SurfaceRules.ConditionSource overgrownOutcropNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.46D, 1.0D);
                    SurfaceRules.ConditionSource mossCushionNoise = SurfaceRules.noiseCondition(Noises.PATCH, 0.56D, 1.0D);
                    SurfaceRules.ConditionSource creekMudNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.08D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            overgrownStone
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(overgrownOutcropNoise, overgrownStone),
                                                                    SurfaceRules.ifTrue(mossCushionNoise, vitaeMoss),
                                                                    SurfaceRules.ifTrue(mycelialLoamPatchNoise, mycelialLoam),
                                                                    grassBlock
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(creekMudNoise, mud),
                                                            SurfaceRules.ifTrue(overgrownOutcropNoise, gravel),
                                                            clay
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(overgrownOutcropNoise, stone),
                                                    SurfaceRules.ifTrue(mycelialLoamPatchNoise, mycelialLoam),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            stone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #46 — 4.46 Shimmering Glade (Overworld | Mirage + Overgrowth | Rare)
        // Spec: Temperate Zone 3 (10 / 22), sunlit golden-birch & Fata-Morgana brook glades.
        //       Slice 1 (Warm-Temperate Sun-Dappled Mirage Glades):
        //         T=(0.25..0.54) (> 0.24 of #37-#41 & #45#2), H=(-0.52..-0.10) (< -0.08 of #42-#45#1),
        //         C=(-0.06..0.52), E=(0.14..0.72), D=(-2.50..0.32), W=(0.06..0.44).
        //       Slice 2 (Cool-Temperate Prismatic Glade Clearings):
        //         T=(-0.14..0.21) (> -0.15 of #1-#36 & < 0.22 of #42-#45#1), H=(-0.06..0.32),
        //         C=(0.04..0.58), E=(0.12..0.68), D=(-2.50..0.32), W=(0.48..0.78) (> 0.46 of #37-#41).
        //       0.0% 6D multi-noise overlap across all 46 active Overworld biomes (0 self-overlap).
        //       Row 1 Option 0: Golden-chartreuse tinted vanilla Grass Block (#A8B84A) over Dirt,
        //       interwoven with Glass Sand (especially near water/brook margins), Overgrown Aureate
        //       Calcite, Overgrown Stone, and Vitae Moss, plus steep Overgrown/Vitreous Stone slopes.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.SHIMMERING_GLADE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 0.05F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(0.0501F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());
                    SurfaceRules.RuleSource glassSand = SurfaceRules.state(
                            resolveRegisteredBlockState("glass_sand", () -> ModBlocks.GLASS_SAND.get(), Blocks.SAND));
                    SurfaceRules.RuleSource overgrownAureateCalcite = SurfaceRules.state(
                            resolveRegisteredBlockState("overgrown_aureate_calcite", () -> ModBlocks.OVERGROWN_AUREATE_CALCITE.get(), Blocks.GRASS_BLOCK));
                    SurfaceRules.RuleSource overgrownStone = SurfaceRules.state(
                            resolveRegisteredBlockState("overgrown_stone", () -> ModBlocks.OVERGROWN_STONE.get(), Blocks.STONE));
                    SurfaceRules.RuleSource vitaeMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("vitae_moss", () -> ModBlocks.VITAE_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource vitreousStone = SurfaceRules.state(
                            resolveRegisteredBlockState("vitreous_stone", () -> ModBlocks.VITREOUS_STONE.get(), Blocks.STONE));

                    SurfaceRules.ConditionSource brookMarginElevation = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(65), 0));
                    SurfaceRules.ConditionSource brookGlassSandNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.06D, 1.0D);
                    SurfaceRules.ConditionSource gladeGlassSandLensNoise = SurfaceRules.noiseCondition(Noises.PATCH, 0.58D, 1.0D);
                    SurfaceRules.ConditionSource overgrownCalciteNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.36D, 0.62D);
                    SurfaceRules.ConditionSource overgrownStoneNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.62D, 1.0D);
                    SurfaceRules.ConditionSource steepVitreousNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.25D, 1.0D);
                    SurfaceRules.ConditionSource vitaeMossNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.36D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_CEILING,
                                            vitreousStone
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepVitreousNoise, vitreousStone),
                                                    overgrownStone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(
                                                                            brookMarginElevation,
                                                                            SurfaceRules.ifTrue(brookGlassSandNoise, glassSand)
                                                                    ),
                                                                    SurfaceRules.ifTrue(gladeGlassSandLensNoise, glassSand),
                                                                    SurfaceRules.ifTrue(overgrownStoneNoise, overgrownStone),
                                                                    SurfaceRules.ifTrue(overgrownCalciteNoise, overgrownAureateCalcite),
                                                                    SurfaceRules.ifTrue(vitaeMossNoise, vitaeMoss),
                                                                    grassBlock
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(brookGlassSandNoise, glassSand),
                                                            SurfaceRules.ifTrue(steepVitreousNoise, vitreousStone),
                                                            clay
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(gladeGlassSandLensNoise, vitreousStone),
                                                    SurfaceRules.ifTrue(
                                                            brookMarginElevation,
                                                            SurfaceRules.ifTrue(brookGlassSandNoise, vitreousStone)
                                                    ),
                                                    SurfaceRules.ifTrue(overgrownStoneNoise, stone),
                                                    SurfaceRules.ifTrue(overgrownCalciteNoise, vitreousStone),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(steepVitreousNoise, vitreousStone),
                                                    stone
                                            )
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #47 — 4.47 Amber Glade (Overworld | Oasis + Overgrowth | Uncommon)
        // Spec: Temperate Zone 3 (11 / 22), shallow sheltered resin-oak basins & winding warm creeks.
        //       Slice 1 (Warm-Temperate Sheltered Amber-Oak Basins):
        //         T=(0.25..0.54) (> 0.24 of #1-#41 & #45#2), H=(-0.52..-0.10) (< -0.08 of #42-#45#1),
        //         C=(-0.12..0.42), E=(0.24..0.84), D=(-2.50..0.32), W=(-0.44..-0.06) (< 0.06 of #46#1).
        //       Slice 2 (Warm-Temperate Winding Amber-Spring Creek Depressions):
        //         T=(0.25..0.54) (> 0.24 of #1-#41, #45#2 & #46#2), H=(0.12..0.74) (< 0.76 of #45#1 & < 0.88 of #44#2),
        //         C=(-0.12..0.38), E=(0.28..0.86), D=(-2.50..0.32), W=(0.45..0.82) (> 0.44 of #42-#46#1).
        //       0.0% 6D multi-noise overlap across all 47 active Overworld biomes (0 self-overlap).
        //       Row 1 Option 0: Deep woodland-emerald tinted vanilla Grass Block (#3E7E42) over Dirt,
        //       interwoven with Vitae Spring Stone warm pool ledges, Vitae Moss, Overgrown Stone,
        //       and Overgrown Aureate Calcite (0 new turf blocks).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.AMBER_GLADE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 0.05F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(0.0501F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource clay = SurfaceRules.state(Blocks.CLAY.defaultBlockState());
                    SurfaceRules.RuleSource vitaeSpringStone = SurfaceRules.state(
                            resolveRegisteredBlockState("vitae_spring_stone", () -> ModBlocks.VITAE_SPRING_STONE.get(), Blocks.CALCITE));
                    SurfaceRules.RuleSource vitaeMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("vitae_moss", () -> ModBlocks.VITAE_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource overgrownStone = SurfaceRules.state(
                            resolveRegisteredBlockState("overgrown_stone", () -> ModBlocks.OVERGROWN_STONE.get(), Blocks.STONE));
                    SurfaceRules.RuleSource overgrownAureateCalcite = SurfaceRules.state(
                            resolveRegisteredBlockState("overgrown_aureate_calcite", () -> ModBlocks.OVERGROWN_AUREATE_CALCITE.get(), Blocks.GRASS_BLOCK));

                    SurfaceRules.ConditionSource springMarginElevation = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(66), 0));
                    SurfaceRules.ConditionSource springStoneMarginNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.14D, 1.0D);
                    SurfaceRules.ConditionSource springStoneLensNoise = SurfaceRules.noiseCondition(Noises.PATCH, 0.62D, 1.0D);
                    SurfaceRules.ConditionSource vitaeMossNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.38D, 1.0D);
                    SurfaceRules.ConditionSource overgrownCalciteNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.42D, 0.66D);
                    SurfaceRules.ConditionSource overgrownStoneNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.66D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(springStoneMarginNoise, vitaeSpringStone),
                                                    overgrownStone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(
                                                                            springMarginElevation,
                                                                            SurfaceRules.ifTrue(springStoneMarginNoise, vitaeSpringStone)
                                                                    ),
                                                                    SurfaceRules.ifTrue(springStoneLensNoise, vitaeSpringStone),
                                                                    SurfaceRules.ifTrue(overgrownStoneNoise, overgrownStone),
                                                                    SurfaceRules.ifTrue(overgrownCalciteNoise, overgrownAureateCalcite),
                                                                    SurfaceRules.ifTrue(vitaeMossNoise, vitaeMoss),
                                                                    grassBlock
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(springStoneMarginNoise, vitaeSpringStone),
                                                            clay
                                                    )
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(springStoneLensNoise, vitaeSpringStone),
                                                    SurfaceRules.ifTrue(overgrownStoneNoise, stone),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            stone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // 48. Biome #48 — 4.48 Dust-Silt Heath (Overworld, Uncommon, Climatic Zone 3 — 12/22)
        //     Materia: 60% Dust + 40% Overgrowth.
        //     Row 1 & Row 2 Option 0 (Barren Wind-Scoured Heath): Pale olive-green tinted vanilla
        //     Grass Block (#8B945E), Coarse Dirt, Wind-Scoured Loess, solid-backed Grey Sand &
        //     Coarse Gravel silt pockets, and sparse weathered Overgrown Stone (0 new blocks).
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.DUST_SILT_HEATH)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-1.00F, -0.20F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 0.05F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-1.00F, -0.20F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(0.0501F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource grassBlock = SurfaceRules.state(Blocks.GRASS_BLOCK.defaultBlockState());
                    SurfaceRules.RuleSource coarseDirt = SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState());
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());
                    SurfaceRules.RuleSource stone = SurfaceRules.state(Blocks.STONE.defaultBlockState());
                    SurfaceRules.RuleSource gravel = SurfaceRules.state(Blocks.GRAVEL.defaultBlockState());
                    SurfaceRules.RuleSource windScouredLoess = SurfaceRules.state(
                            resolveRegisteredBlockState("wind_scoured_loess", () -> ModBlocks.WIND_SCOURED_LOESS.get(), Blocks.COARSE_DIRT));
                    SurfaceRules.RuleSource greySand = SurfaceRules.state(
                            resolveRegisteredBlockState("grey_sand", () -> ModBlocks.GREY_SAND.get(), Blocks.SAND));
                    SurfaceRules.RuleSource coarseGravel = SurfaceRules.state(
                            resolveRegisteredBlockState("coarse_gravel", () -> ModBlocks.COARSE_GRAVEL.get(), Blocks.GRAVEL));
                    SurfaceRules.RuleSource overgrownStone = SurfaceRules.state(
                            resolveRegisteredBlockState("overgrown_stone", () -> ModBlocks.OVERGROWN_STONE.get(), Blocks.STONE));

                    SurfaceRules.ConditionSource greySiltPocketNoise = SurfaceRules.noiseCondition(Noises.PATCH, 0.36D, 1.0D);
                    SurfaceRules.ConditionSource coarseGravelPocketNoise = SurfaceRules.noiseCondition(Noises.PATCH, 0.18D, 0.36D);
                    SurfaceRules.ConditionSource loessStreakNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.16D, 1.0D);
                    SurfaceRules.ConditionSource coarseDirtStripNoise = SurfaceRules.noiseCondition(Noises.SURFACE, -0.18D, 0.16D);
                    SurfaceRules.ConditionSource weatheredOvergrownNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.62D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(loessStreakNoise, windScouredLoess),
                                                    stone
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(greySiltPocketNoise, greySand),
                                                                    SurfaceRules.ifTrue(coarseGravelPocketNoise, coarseGravel),
                                                                    SurfaceRules.ifTrue(weatheredOvergrownNoise, overgrownStone),
                                                                    SurfaceRules.ifTrue(loessStreakNoise, windScouredLoess),
                                                                    SurfaceRules.ifTrue(coarseDirtStripNoise, coarseDirt),
                                                                    grassBlock
                                                            )
                                                    ),
                                                    gravel
                                            )
                                    ),
                                    // Strictly non-falling Wind-Scoured Loess / Stone support under surface Grey Sand & Gravel so cave ceilings never collapse!
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(greySiltPocketNoise, windScouredLoess),
                                                    SurfaceRules.ifTrue(coarseGravelPocketNoise, stone),
                                                    SurfaceRules.ifTrue(loessStreakNoise, windScouredLoess),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            stone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // 49. Biome #49 — 4.49 Crimson Orchard (Overworld, Rare, Climatic Zone 3 — 13/22)
        //     Materia: 60% Blood + 40% Overgrowth.
        //     Row 1 Option C-v3: Sinew-Blade Turf (+ Slab) over Dirt & Dark Oxblood Sanguine Stone,
        //     with solid-backed Red Clay Sand & Crimson Ridge Moss along deep winding river gorges.
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.CRIMSON_ORCHARD)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 0.05F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(0.0501F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource sinewBladeTurf = SurfaceRules.state(
                            resolveRegisteredBlockState("sinew_blade_turf", () -> ModBlocks.SINEW_BLADE_TURF.get(), Blocks.GRASS_BLOCK));
                    SurfaceRules.RuleSource sanguineStone = SurfaceRules.state(
                            resolveRegisteredBlockState("sanguine_stone", () -> ModBlocks.SANGUINE_STONE.get(), Blocks.STONE));
                    SurfaceRules.RuleSource redClaySand = SurfaceRules.state(
                            resolveRegisteredBlockState("red_clay_sand", () -> ModBlocks.RED_CLAY_SAND.get(), Blocks.RED_SAND));
                    SurfaceRules.RuleSource crimsonRidgeMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("crimson_ridge_moss", () -> ModBlocks.CRIMSON_RIDGE_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource dirt = SurfaceRules.state(Blocks.DIRT.defaultBlockState());

                    SurfaceRules.ConditionSource gorgeShoreBand = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(66), 0));
                    SurfaceRules.ConditionSource redClayPocketNoise = SurfaceRules.noiseCondition(Noises.PATCH, 0.28D, 1.0D);
                    SurfaceRules.ConditionSource sanguineRockOutcropNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.46D, 1.0D);
                    SurfaceRules.ConditionSource crimsonMossPatchNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.32D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            sanguineStone
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(
                                                                            gorgeShoreBand,
                                                                            SurfaceRules.ifTrue(redClayPocketNoise, redClaySand)
                                                                    ),
                                                                    SurfaceRules.ifTrue(sanguineRockOutcropNoise, sanguineStone),
                                                                    SurfaceRules.ifTrue(crimsonMossPatchNoise, crimsonRidgeMoss),
                                                                    sinewBladeTurf
                                                            )
                                                    ),
                                                    SurfaceRules.sequence(
                                                            SurfaceRules.ifTrue(redClayPocketNoise, redClaySand),
                                                            sanguineStone
                                                    )
                                            )
                                    ),
                                    // Non-falling Sanguine Stone / Dirt backing directly under surface Red Clay Sand & Sinew-Blade Turf!
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(gorgeShoreBand, sanguineStone),
                                                    SurfaceRules.ifTrue(sanguineRockOutcropNoise, sanguineStone),
                                                    dirt
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            sanguineStone
                                    )
                            )
                    );
                })
                .build());

        // =========================================================================
        // BIOME #50 — 4.50 Astral Grove (Overworld | Astral + Overgrowth | Rare)
        // Spec: Zone 3 Temperate / Plains / Forests (14/22) — Star-Sparkle Grass Block
        //       over Starlit Taiga-Loam interwoven with Auroral Feather-Moss, Vitae Moss,
        //       Overgrown Stone, and white Astral Marble strata (0 natural Astral Mirrors!).
        //       Includes a valley-crossing weirdness slice (-0.05..0.05) so natural Overworld
        //       rivers traverse Astral Grove while retaining STARLIGHT_PARALLAX water optics!
        // =========================================================================
        register(BiomePlacementRule.builder(EntropicaBiome.ASTRAL_GROVE)
                .dimension(LevelStem.OVERWORLD)
                // Full-sized regional climate envelope slice 1/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(-1.00F, 0.05F)
                        .offset(0.0F)
                        .build())
                // Full-sized regional climate envelope slice 2/2
                .addParameterPoint(EntropicaClimatePresets.builder()
                        .temperature(-0.14F, 0.55F)
                        .humidity(-0.1999F, 1.00F)
                        .continentalness(0.00F, 1.00F)
                        .erosion(-1.00F, 1.00F)
                        .depth(-2.50F, 0.32F)
                        .weirdness(0.0501F, 1.00F)
                        .offset(0.0F)
                        .build())
                .surfaceRule(() -> {
                    SurfaceRules.RuleSource starSparkleGrass = SurfaceRules.state(
                            resolveRegisteredBlockState("star_sparkle_grass_block", () -> ModBlocks.STAR_SPARKLE_GRASS_BLOCK.get(), Blocks.GRASS_BLOCK));
                    SurfaceRules.RuleSource starlitLoam = SurfaceRules.state(
                            resolveRegisteredBlockState("starlit_taiga_loam", () -> ModBlocks.STARLIT_TAIGA_LOAM.get(), Blocks.DIRT));
                    SurfaceRules.RuleSource auroralFeatherMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("auroral_feather_moss", () -> ModBlocks.AURORAL_FEATHER_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource vitaeMoss = SurfaceRules.state(
                            resolveRegisteredBlockState("vitae_moss", () -> ModBlocks.VITAE_MOSS.get(), Blocks.MOSS_BLOCK));
                    SurfaceRules.RuleSource overgrownStone = SurfaceRules.state(
                            resolveRegisteredBlockState("overgrown_stone", () -> ModBlocks.OVERGROWN_STONE.get(), Blocks.MOSSY_COBBLESTONE));
                    SurfaceRules.RuleSource astralMarble = SurfaceRules.state(
                            resolveRegisteredBlockState("astral_marble", () -> ModBlocks.ASTRAL_MARBLE.get(), Blocks.CALCITE));

                    SurfaceRules.ConditionSource auroralMossNoise = SurfaceRules.noiseCondition(Noises.SURFACE, 0.36D, 1.0D);
                    SurfaceRules.ConditionSource vitaeMossNoise = SurfaceRules.noiseCondition(Noises.PATCH, 0.42D, 1.0D);
                    SurfaceRules.ConditionSource overgrownOutcropNoise = SurfaceRules.noiseCondition(Noises.CALCITE, 0.48D, 1.0D);

                    return SurfaceRules.ifTrue(
                            SurfaceRules.abovePreliminarySurface(),
                            SurfaceRules.sequence(
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.steep(),
                                            astralMarble
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.ON_FLOOR,
                                            SurfaceRules.sequence(
                                                    SurfaceRules.ifTrue(
                                                            SurfaceRules.waterBlockCheck(-1, 0),
                                                            SurfaceRules.sequence(
                                                                    SurfaceRules.ifTrue(overgrownOutcropNoise, overgrownStone),
                                                                    SurfaceRules.ifTrue(auroralMossNoise, auroralFeatherMoss),
                                                                    SurfaceRules.ifTrue(vitaeMossNoise, vitaeMoss),
                                                                    starSparkleGrass
                                                            )
                                                    ),
                                                    astralMarble
                                            )
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.UNDER_FLOOR,
                                            starlitLoam
                                    ),
                                    SurfaceRules.ifTrue(
                                            SurfaceRules.DEEP_UNDER_FLOOR,
                                            astralMarble
                                    )
                            )
                    );
                })
                .build());
    }

    private static Block resolveBlock(String path, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path);
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(fallback);
    }

    private static BlockState resolveRegisteredBlockState(String path, Supplier<Block> modSupplier, Block fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, path);
        var regBlock = BuiltInRegistries.BLOCK.getOptional(id);
        if (regBlock.isPresent()) {
            return regBlock.get().defaultBlockState();
        }
        try {
            return modSupplier.get().defaultBlockState();
        } catch (Throwable ignored) {
            return fallback.defaultBlockState();
        }
    }

    public static synchronized void register(BiomePlacementRule rule) {
        RULES.put(rule.getBiome(), rule);
    }

    public static Map<EntropicaBiome, BiomePlacementRule> allRules() {
        registerAll();
        return Collections.unmodifiableMap(RULES);
    }

    public static List<BiomePlacementRule> rulesForDimension(ResourceKey<LevelStem> stemKey) {
        registerAll();
        List<BiomePlacementRule> list = new ArrayList<>();
        for (BiomePlacementRule rule : RULES.values()) {
            if (rule.getDimensionStem().equals(stemKey)) {
                list.add(rule);
            }
        }
        return list;
    }

    /**
     * Combines all biome-scoped surface rules for a given dimension stem.
     *
     * @param filterByConfig if true, includes only rules whose biome is currently enabled in EntropicaConfig.
     */
    public static SurfaceRules.RuleSource buildCombinedSurfaceRule(ResourceKey<LevelStem> stemKey, boolean filterByConfig) {
        registerAll();
        if (filterByConfig && !ddraig.net.entropica.config.EntropicaConfig.ENABLE_ALL_BIOMES.get()) {
            return null;
        }
        List<SurfaceRules.RuleSource> rules = new ArrayList<>();
        for (BiomePlacementRule rule : RULES.values()) {
            if (rule.getDimensionStem().equals(stemKey) && rule.getSurfaceRule() != null) {
                if (!filterByConfig || rule.getBiome().isEnabled()) {
                    rules.add(rule.getSurfaceRule());
                }
            }
        }
        if (rules.isEmpty()) {
            return null;
        }
        if (rules.size() == 1) {
            return rules.get(0);
        }
        return SurfaceRules.sequence(rules.toArray(new SurfaceRules.RuleSource[0]));
    }
}
