package ddraig.net.entropica.worldgen.biome;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.block.CryoStaticShrubBlock;
import ddraig.net.entropica.block.biome7.BiomassCapacitorBlock;
import ddraig.net.entropica.block.biome15.WindBaffleLanternBlock;
import ddraig.net.entropica.config.EntropicaBiome;
import ddraig.net.entropica.entity.cryo_stalker.CryoStalkerEntity;
import ddraig.net.entropica.entity.grot.GrotEntity;
import ddraig.net.entropica.item.biome3.CryoInsulatedArmorItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central registry mapping {@link EntropicaBiome}s to their custom fog, shader/Sodium-compatible
 * sky phenomena, wind-drifted ambient particles, and environmental physics/hazards.
 */
public final class EntropicaBiomeAtmospheres {
    private static final Map<EntropicaBiome, BiomeAtmosphereProfile> BY_BIOME = new EnumMap<>(EntropicaBiome.class);
    private static final Map<String, BiomeAtmosphereProfile> BY_PATH = new HashMap<>();
    private static final Map<UUID, Integer> STATIC_CHARGE_SECONDS = new ConcurrentHashMap<>();
    private static boolean initialized = false;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private static final ResourceLocation ROTTEN_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "rotten_ice");
    private static final ResourceLocation CRYO_HELMET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cryo_insulated_helmet");
    private static final ResourceLocation CRYO_CHESTPLATE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cryo_insulated_chestplate");
    private static final ResourceLocation CRYO_LEGGINGS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cryo_insulated_leggings");
    private static final ResourceLocation CRYO_BOOTS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cryo_insulated_boots");
    private static final ResourceLocation SILENT_STRIDERS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silent_striders");
    private static final ResourceLocation STEAM_VENT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "steam_vent");
    private static final ResourceLocation STEAMING_SPRING_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "steaming_spring_stone");
    private static final ResourceLocation GROUNDING_COIL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "grounding_coil");
    private static final ResourceLocation GALVANIC_SURGE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "galvanic_surge");
    private static final ResourceLocation STATIC_CONDUCTIVE_MAT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "static_conductive_mat");
    private static final ResourceLocation VOID_SAND_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_sand");
    private static final ResourceLocation VOID_SAND_TURF_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "void_sand_turf");
    private static final ResourceLocation QILIN_PRISM_CIRCLET_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "qilin_prism_circlet");
    private static final ResourceLocation RADIANT_SNOW_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "radiant_snow_block");
    private static final ResourceLocation SILVER_PINE_PLANKS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_planks");
    private static final ResourceLocation ZEPHYR_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_ice");
    private static final ResourceLocation FULGURITE_ICE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_ice");
    private static final ResourceLocation FULGURITE_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_block");
    private static final ResourceLocation DOUBLE_VISION_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "double_vision");
    private static final ResourceLocation OASIS_RENEWAL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "oasis_renewal");
    private static final ResourceLocation ZEPHYR_WEIGHT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_weight");
    private static final ResourceLocation MIRAGE_VEIL_GOGGLES_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mirage_veil_goggles");
    private static final ResourceLocation SPORE_FILTER_MASK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "spore_filter_mask");
    private static final ResourceLocation WIND_BAFFLE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "wind_baffle_lantern");
    private static final ResourceLocation AURA_CREST_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aura_crest");
    private static final ResourceLocation CLOUD_STEP_CRAMPONS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cloud_step_crampons");
    private static final ResourceLocation CLOUD_PLUME_JACKALOPE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "cloud_plume_jackalope");
    private static final ResourceLocation VITAE_SPRING_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vitae_spring_stone");
    private static final ResourceLocation SILVER_PINE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "silver_pine_lantern");
    private static final ResourceLocation ECLIPSE_RIDGE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "eclipse_ridge_lantern");
    private static final ResourceLocation UMBRAL_AEGIS_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "umbral_aegis");
    private static final ResourceLocation GEYSER_SINTER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "geyser_sinter");
    private static final ResourceLocation GEYSER_SPOUT_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "geyser_spout");
    private static final ResourceLocation ALPINE_VAPOR_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "alpine_vapor_lantern");
    private static final ResourceLocation VAPOR_VEIL_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "vapor_veil");
    private static final ResourceLocation PEAT_WARD_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "peat_ward_lantern");
    private static final ResourceLocation MIRE_WARD_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "mire_ward");
    private static final ResourceLocation NECROTIC_SLIME_PATCH_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "necrotic_slime_patch");
    private static final ResourceLocation NECROTIC_SLIME_BLOCK_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "necrotic_slime_block");
    private static final ResourceLocation BOREAL_MIRE_BADGER_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "boreal_mire_badger");
    private static final ResourceLocation AEGIS_SCREE_LANTERN_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_scree_lantern");
    private static final ResourceLocation AEGIS_PLATED_STONE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "aegis_plated_stone");
    private static final ResourceLocation BASTION_POISE_ID =
            ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "bastion_poise");

    private EntropicaBiomeAtmospheres() {}

    public static synchronized void registerAll() {
        if (initialized) {
            return;
        }
        initialized = true;

        // =========================================================================
        // BIOME #1 — 2.1 Blue-Glacier Shelf (Glacial + Aegis)
        // - Pale indigo sky (#3F4E8F) with subtle polar night glow (#1E2952)
        // - Thick pale-blue coastal haze (#B8D4EE)
        // - Crystalline polar ice-halo (parhelion) sky phenomenon
        // - Pale-blue snow particles drifting horizontally in cold coastal air
        // - Aegis Heavy Gravity: +15% faster descent velocity (normal fall damage)
        // =========================================================================
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.BLUE_GLACIER_SHELF)
                .fogDistance(12.0F, 96.0F, 0.75F)
                .fogColors(0xB8D4EE, 0x263B5E)
                .nightSkyColor(0x1E2952)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0xBCE3FF, 0x7DD3FC, 0.65F)
                .driftingParticles(3, 0xCFEAFE, 0.55F, 75, 0.085F, -0.022F, 0.035F)
                .descentSpeedMultiplier(1.15F)
                .build());

        // =========================================================================
        // Representative Archetypes Pre-Wired for Upcoming Biomes:
        // =========================================================================

        // 2.2 Auroral Skerries — 12-block dense steam fog (lights extend visibility!) + #0E6A3B emerald night aurora sky
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.AURORAL_SKERRIES)
                .fogDistance(2.0F, 14.0F, 0.92F)
                .lightHeldFogRelief(18.0F)
                .fogColors(0xCBE7E5, 0x164E3B)
                .nightSkyColor(0x0E6A3B)
                .starBrightnessBoost(0.25F)
                .skyPhenomenon(SkyPhenomenonType.AURORA_CURTAINS, 0x10B981, 0x38BDF8, 0.85F)
                .sunVisibility(BiomeSunMode.FADE_OUT_CLEAR_SKY, 0.75F, true, false)
                .driftingParticles(3, 0xE6F7F5, 0.95F, 65, 0.01F, 0.045F, 0.01F)
                .waterSurfaceSteam(7, 0xECFDFB)
                .volumetricMist(0xCBE7E5, 0x10B981, 0.12F, 5.5F, 0.62F, true, 0.85F)
                .waterOptics(WaterOpticalMode.AURORA_RIBBON_REFLECTION, 0x10B981, 0x38BDF8, 0.88F, 1.0F)
                .build());

        // 2.3 Frost-Bite Floes — Foul green rot mist + olive atmosphere + blight-ice halo + swamp-water hypothermia & rotten-ice poison
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.FROST_BITE_FLOES)
                .fogDistance(6.0F, 44.0F, 0.86F)
                .fogColors(0x5F7338, 0x242E16)
                .daySkyBrightnessScale(0.84F)
                .nightSkyColor(0x2A3318)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0x94B84D, 0x4D7C3F, 0.45F)
                .driftingParticles(3, 0x2B361E, 0.72F, 65, 0.032F, -0.016F, 0.022F)
                .volumetricMist(0x6C8240, 0x2F3E1D, 0.08F, 4.0F, 0.54F, false, 0.65F)
                .customServerTick(EntropicaBiomeAtmospheres::tickFrostBiteFloesHazard)
                .build());

        // 2.4 Crystalline Pack-Ice — Peaceful snowfield haze + violet night sky (#4E2A7A) + shimmering crystalline ice halo + prism glints
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.CRYSTALLINE_PACK_ICE)
                .fogDistance(16.0F, 128.0F, 0.60F)
                .fogColors(0xDCE4F7, 0x2E1A4A)
                .nightSkyColor(0x4E2A7A)
                .starBrightnessBoost(0.35F)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0xC084FC, 0x67E8F9, 0.75F)
                .driftingParticles(2, 0xE9D5FF, 0.50F, 75, 0.012F, -0.014F, 0.012F)
                .build());

        // 2.5 Silent Fjord — Deep eclipsed twilight canopy + cold grey fog over dark water + Total Solar Eclipse + Deep Shadows
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.SILENT_FJORD)
                .fogDistance(10.0F, 68.0F, 0.85F)
                .fogColors(0x3E4452, 0x0F111A)
                .daySkyBrightnessScale(0.42F)
                .nightSkyColor(0x1B0E3A)
                .starBrightnessBoost(0.45F)
                .skyPhenomenon(SkyPhenomenonType.ECLIPSE_CORONA, 0x6366F1, 0xBAE6FD, 0.78F)
                .eclipseEffect(BiomeEclipseMode.TOTAL_SOLAR_ECLIPSE, 0x6366F1, 0xBAE6FD, 0x090A14, 0.85F)
                .sunVisibility(BiomeSunMode.ECLIPSE_OCCLUDED, 0.92F, true, true)
                .driftingParticles(3, 0xCBD5E1, 0.55F, 85, 0.004F, -0.018F, 0.004F)
                .volumetricMist(0x475063, 0x1E1B3A, 0.15F, 4.8F, 0.48F, false, 0.45F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x6366F1, 0xBAE6FD, 0.76F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickSilentFjordDeepShadows)
                .build());

        // 2.6 Steaming Skerries — Dense warm rose-mist steam haze + rising steam plumes + warm shallow pool thaw
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.STEAMING_SKERRIES)
                .fogDistance(4.0F, 26.0F, 0.88F)
                .lightHeldFogRelief(14.0F)
                .fogColors(0xDEC2C6, 0x3D262C)
                .nightSkyColor(0x3A2028)
                .driftingParticles(4, 0xF8FAFC, 0.92F, 65, 0.008F, 0.042F, 0.008F)
                .waterSurfaceSteam(8, 0xFFF7ED)
                .volumetricMist(0xE8D2D6, 0x52343C, 0.10F, 5.8F, 0.64F, false, 1.15F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0xF5D0FE, 0xFDE68A, 0.72F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickSteamingSkerriesWarmth)
                .build());

        // 2.7 Static Ice-Plains — Charged grey-yellow / slate-blue fog + multi-deck inter-cloud lightning arcs + blue static sparks + metal-armor static buildup
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.STATIC_ICE_PLAINS)
                .fogDistance(16.0F, 112.0F, 0.68F)
                .fogColors(0x8A8870, 0x222634)
                .nightSkyColor(0x252838)
                .skyPhenomenon(SkyPhenomenonType.CLOUD_LIGHTNING_ARCS, 0x38BDF8, 0xFDE047, 0.82F)
                .driftingParticles(4, 0x38BDF8, 0.75F, 55, 0.045F, 0.012F, 0.035F)
                .customServerTick(EntropicaBiomeAtmospheres::tickStaticIcePlainsHazard)
                .build());

        // 2.8 Barrow-Mound Tundra — Cold rolling grey-violet barrow mist + penumbral twilight eclipse + overcast purple sky (#3C2B4C day, #1F162B night) + Necrotic Cold undead empowerment
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.BARROW_MOUND_TUNDRA)
                .fogDistance(8.0F, 64.0F, 0.84F)
                .lightHeldFogRelief(10.0F)
                .fogColors(0x5B4B6E, 0x1E162B)
                .daySkyBrightnessScale(0.76F)
                .nightSkyColor(0x1F162B)
                .eclipseEffect(BiomeEclipseMode.PENUMBRAL_TWILIGHT_ECLIPSE, 0x7C3AED, 0xC4B5FD, 0x161124, 0.68F)
                .sunVisibility(BiomeSunMode.FADE_OUT_CLEAR_SKY, 0.80F, true, false)
                .driftingParticles(3, 0xA78BFA, 0.65F, 75, 0.018F, -0.010F, 0.014F)
                .volumetricMist(0x6D5B82, 0x2A1F3D, 0.05F, 3.4F, 0.56F, false, 0.55F)
                .customServerTick(EntropicaBiomeAtmospheres::tickBarrowMoundTundraHazard)
                .build());

        // 2.9 Null-Fringe Bay — Deep indigo-violet sky (#150E26), Annular Ring Eclipse + Void Rift sky fractures, weak shoreline gravity
        //     (Jump Boost I + 0.80x gentle descent), drifting violet motes, and outward-expanding purple void rings over the bay
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.NULL_FRINGE_BAY)
                .fogDistance(10.0F, 80.0F, 0.80F)
                .lightHeldFogRelief(12.0F)
                .fogColors(0x3B235A, 0x150E26)
                .daySkyBrightnessScale(0.68F)
                .nightSkyColor(0x150E26)
                .starBrightnessBoost(0.45F)
                .skyPhenomenon(SkyPhenomenonType.VOID_RIFT_FRACTURES, 0x9333EA, 0x38BDF8, 0.85F)
                .eclipseEffect(BiomeEclipseMode.ANNULAR_RING_ECLIPSE, 0x9333EA, 0x38BDF8, 0x0B0718, 0.88F)
                .sunVisibility(BiomeSunMode.ECLIPSE_OCCLUDED, 0.90F, true, true)
                .driftingParticles(3, 0xC084FC, 0.65F, 80, 0.012F, 0.022F, 0.012F)
                .volumetricMist(0x5B358C, 0x7E22CE, 0.12F, 3.8F, 0.44F, true, 0.75F)
                .waterOptics(WaterOpticalMode.STARLIGHT_PARALLAX, 0x9333EA, 0x38BDF8, 0.92F, 1.18F)
                .jumpBoost(0)
                .descentSpeedMultiplier(0.80F)
                .customServerTick(EntropicaBiomeAtmospheres::tickNullFringeBayAnomaly)
                .build());

        // 2.10 Radiant Glaze-Plains — Warm golden-amber sky (#A67E44), golden mist fog (#FDE68A),
        //      champagne-gold & rose-vitae aurora ribbons, floating golden dust motes, & Sanctuary Warmth
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.RADIANT_GLAZE_PLAINS)
                .fogDistance(18.0F, 136.0F, 0.65F)
                .fogColors(0xFDE68A, 0x4A371C)
                .nightSkyColor(0x4A371C)
                .starBrightnessBoost(0.32F)
                .skyPhenomenon(SkyPhenomenonType.AURORA_CURTAINS, 0xFDE68A, 0xFF6B9D, 0.82F)
                .driftingParticles(3, 0xFACC48, 0.62F, 80, 0.008F, 0.014F, 0.008F)
                .waterSurfaceSteam(4, 0xFEF3C7)
                .volumetricMist(0xFEF08A, 0x78552B, 0.15F, 3.6F, 0.36F, true, 0.60F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0xFDE68A, 0xFF6B9D, 0.82F, 1.0F)
                .passiveSanctuaryRegen(120)
                .customServerTick(EntropicaBiomeAtmospheres::tickRadiantGlazePlainsSanctuary)
                .build());

        // 2.11 Storm-Swept Icebergs — Dark slate-storm sky (#2D3238), multi-deck inter-cloud lightning arcs,
        //      horizontal wind-driven spray, night observatory deck clarity, and storm peak fulgurite strikes
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.STORM_SWEPT_ICEBERGS)
                .fogDistance(14.0F, 96.0F, 0.74F)
                .lightHeldFogRelief(10.0F)
                .fogColors(0x2D3238, 0x14181F)
                .daySkyBrightnessScale(0.74F)
                .nightSkyColor(0x14181F)
                .starBrightnessBoost(0.35F)
                .skyPhenomenon(SkyPhenomenonType.CLOUD_LIGHTNING_ARCS, 0x38BDF8, 0xF8FAFC, 0.88F)
                .driftingParticles(5, 0xF1F5F9, 0.80F, 60, 0.085F, 0.006F, 0.045F)
                .customServerTick(EntropicaBiomeAtmospheres::tickStormSweptIcebergs)
                .build());

        // 2.12 Spore-Glazed Pack — Pale yellow-green sky (#6B7C50), dense yellow-chartreuse spore mist fog (#7A8A5A),
        //      dark mossy-teal bay water (#355C52 / #1E3832), glacial spore-halo, and drifting golden-green spore motes
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.SPORE_GLAZED_PACK)
                .fogDistance(8.0F, 64.0F, 0.84F)
                .lightHeldFogRelief(12.0F)
                .fogColors(0x7A8A5A, 0x263119)
                .daySkyBrightnessScale(0.90F)
                .nightSkyColor(0x243018)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0xB8D860, 0x7ED4BC, 0.55F)
                .driftingParticles(4, 0xBCE258, 0.68F, 75, 0.014F, -0.008F, 0.012F)
                .volumetricMist(0xA3BE5A, 0x3F5224, 0.10F, 4.4F, 0.52F, false, 0.60F)
                .build());

        // 2.13 Mirage Glacier — White-hot orange sky (#A8592E), dry golden dust-haze fog (0xD49B54 day / 0x3E2416 night),
        //      close heat-distortion fog distance, Mirage Heat Shimmer ribbons, shimmering rising heat motes (0xFDBA74),
        //      and midday sun heat-mirage Double Vision shimmer
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.MIRAGE_GLACIER)
                .fogDistance(8.0F, 48.0F, 0.84F)
                .fogColors(0xD49B54, 0x3E2416)
                .nightSkyColor(0x3E2416)
                .starBrightnessBoost(0.30F)
                .skyPhenomenon(SkyPhenomenonType.MIRAGE_HEAT_SHIMMER, 0xFDBA74, 0xFB923C, 0.78F)
                .driftingParticles(4, 0xFDBA74, 0.65F, 70, 0.012F, 0.028F, 0.010F)
                .waterOptics(WaterOpticalMode.MIRAGE_SHIMMER_REFLECTION, 0xFDBA74, 0xFB923C, 0.84F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickMirageGlacierHeatGlare)
                .build());

        // 2.14 Oasis Floes — Warm humid mist (16..96 clear thin mist, 0xE8C69A day / 0x4A3320 night),
        //      0x4A3320 warm night sky glow, 3 gentle rising water-vapor plumes above warm Amber Springs,
        //      warm golden resin particles (0xFBBF24), and peaceful thermal sanctuary thawing & wading Regeneration!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.OASIS_FLOES)
                .fogDistance(16.0F, 96.0F, 0.68F)
                .fogColors(0xE8C69A, 0x4A3320)
                .nightSkyColor(0x4A3320)
                .starBrightnessBoost(0.28F)
                .driftingParticles(3, 0xFBBF24, 0.62F, 75, 0.008F, 0.012F, 0.008F)
                .waterSurfaceSteam(3, 0xFFF7ED)
                .volumetricMist(0xF3D9B5, 0x6B4A2E, 0.12F, 4.2F, 0.44F, false, 0.70F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0xFDE68A, 0xFBBF24, 0.75F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickOasisFloesSanctuary)
                .build());

        // 2.15 Dust-Crusted Bergs — Dry dust haze (0x9E8872 day / 0x2E2824 night), 0x3A2E26 dusty night sky,
        //      dusty Glacial Ice Halo, constantly drifting/falling grey dust particles, and blowing-sand visibility hazard
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.DUST_CRUSTED_BERGS)
                .fogDistance(8.0F, 62.0F, 0.86F)
                .lightHeldFogRelief(14.0F)
                .fogColors(0x9E8872, 0x2E2824)
                .nightSkyColor(0x3A2E26)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0xC5CBD4, 0xD6B48A, 0.55F)
                .driftingParticles(5, 0x9CA3AF, 0.78F, 65, 0.095F, -0.025F, 0.045F)
                .customServerTick(EntropicaBiomeAtmospheres::tickDustCrustedBergsHazard)
                .build());

        // 2.16 Blood-Ice Shallows — Crimson twilight sky (#6A242B), warm iron-rose mist fog (#8C353D day / #3A0C14 night),
        //      blood-wine water (#5E1722) & deep garnet water fog (#3A0C14), crimson Glacial Ice Halo,
        //      gentle rising crimson mist/spore ambient particles, and benign coastal atmosphere (ZERO passive hazard)
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.BLOOD_ICE_SHALLOWS)
                .fogDistance(12.0F, 84.0F, 0.78F)
                .lightHeldFogRelief(12.0F)
                .fogColors(0x8C353D, 0x3A0C14)
                .daySkyBrightnessScale(0.86F)
                .nightSkyColor(0x6A242B)
                .starBrightnessBoost(0.24F)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0xE11D48, 0xFDA4AF, 0.58F)
                .sunVisibility(BiomeSunMode.SOFT_HAZE_DIM, 0.65F, false, true)
                .driftingParticles(3, 0xC83E4D, 0.65F, 75, 0.006F, 0.018F, 0.006F)
                .waterSurfaceSteam(3, 0x9E2A38)
                .volumetricMist(0xA83E48, 0x5E1722, 0.10F, 4.2F, 0.50F, false, 0.65F)
                .waterOptics(WaterOpticalMode.CRIMSON_TIDE_GLINT, 0xE11D48, 0xFDA4AF, 0.86F, 1.0F)
                .build());

        // 2.17 Astral Skerries — Deep starlight night sky (#1C1A38), Astral Stardust Veil,
        //      thin glowing purple volumetric mist hovering over water/ice, and living Starlight-Sky Parallax water
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.ASTRAL_SKERRIES)
                .fogDistance(12.0F, 76.0F, 0.50F)
                .fogColors(0x4A3878, 0x2A1B4E)
                .nightSkyColor(0x1C1A38)
                .starBrightnessBoost(0.78F)
                .skyPhenomenon(SkyPhenomenonType.ASTRAL_STARDUST_VEIL, 0x9333EA, 0x7DD3FC, 0.85F)
                .driftingParticles(10, 0xA855F7, 0.65F, 80, 0.008F, -0.006F, 0.008F)
                .volumetricMist(0x7E57C2, 0x9333EA, 0.16F, 4.0F, 0.38F, true, 1.0F)
                .waterOptics(WaterOpticalMode.STARLIGHT_PARALLAX, 0xA855F7, 0x7DD3FC, 0.96F, 1.18F)
                .build());

        // 2.18 Aura-Glazed Peak — Crisp high-altitude sky clarity, rose-aura & glacial sky ribbons,
        //      valley-clamped mountain-waist cloud sea below Y=126, buoyant Aura updrafts (Jump Boost I),
        //      and high-summit windchill / thin-air Mining Fatigue hazard above Y=132/148!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.AURA_GLAZED_PEAK)
                .customFog(42.0F, 168.0F, 0.55F, 14.0F, 0xF8FAFC, 0x1E2F4D)
                .nightSkyColor(0x162642)
                .starBrightnessBoost(0.55F)
                .skyPhenomenon(SkyPhenomenonType.AURORA_CURTAINS, 0xF48FB1, 0x7DD3FC, 0.68F)
                .sunVisibility(BiomeSunMode.FADE_OUT_CLEAR_SKY, 0.55F, false, true)
                .ambientParticles(16, 0xF8FAFC, 0.72F, 52, 0.085F, 0.002F, 0.035F)
                .volumetricMist(0xF8FAFC, 0x94A3B8, -0.15F, 5.5F, 0.88F, false, 0.85F)
                .volumetricMistMaxSurfaceY(126.0F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x7DD3FC, 0xF48FB1, 0.62F, 1.25F)
                .jumpBoost(0)
                .customServerTick(EntropicaBiomeAtmospheres::tickAuraGlazedPeakHazard)
                .build());

        // 3.19 Silver-Pine Taiga — Zone 2 Opener! Custom soft icy green-blue sky (#4E6C7D),
        //      warm-grey ground mist (#B8B5AD / 0xC7C3BA) curling between giant Silver Pine trunks,
        //      falling metallic silver-green pine-needle motes (0xA8C8BE), subtle Glacial Ice Halo,
        //      Fresnel sky/canopy reflection on unfrozen Silver Taiga Pools (#2B7A78), and benign
        //      spring-water / Vitae Spring-Stone thawing sanctuary flow (zero environmental hazard!).
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.SILVER_PINE_TAIGA)
                .customFog(16.0F, 104.0F, 0.70F, 12.0F, 0xB8B5AD, 0x2A3136)
                .nightSkyColor(0x1B2D36)
                .starBrightnessBoost(0.24F)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0xB8E2DC, 0xCFEAFE, 0.42F)
                .driftingParticles(5, 0xA8C8BE, 0.70F, 78, 0.012F, -0.019F, 0.009F)
                .volumetricMist(0xC7C3BA, 0x3A464D, 0.08F, 4.2F, 0.48F, false, 0.62F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x7DD3FC, 0x99F6E4, 0.74F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickSilverPineTaigaSanctuary)
                .build());

        // 3.20 Cragged Scree — Dusty grey-indigo mountain sky (#3A3D4C), dry dusty quartz-slate
        //      talus haze (#9E9A93 day / #252733 night), crisp quartz-dust & cyan Aegis 22° parhelion halo,
        //      wind-skittered silica/pebble dust drifting down 45° scree slopes (0xC8C2B8), subtle low
        //      rock-dust veil (0xB5B0A6), Fresnel mineral-slate runoff reflection, and zero passive hazard!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.CRAGGED_SCREE)
                .customFog(20.0F, 118.0F, 0.66F, 12.0F, 0x9E9A93, 0x252733)
                .nightSkyColor(0x181B26)
                .starBrightnessBoost(0.38F)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0xCBD5E1, 0x67E8F9, 0.48F)
                .driftingParticles(4, 0xC8C2B8, 0.68F, 70, 0.048F, -0.022F, 0.024F)
                .volumetricMist(0xB5B0A6, 0x3A3D4C, 0.06F, 3.2F, 0.38F, false, 0.52F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x94A3B8, 0x67E8F9, 0.68F, 1.0F)
                .build());

        // 3.21 Shaded Ridge — Tall dark stone & hexagonal basalt mountain chains under a permanent dark purple
        //      sky (#271B3A), violet-and-cyan Total Solar Eclipse, smooth clear-sky sun fade, crawling dark grey
        //      ledge mist (#4A4B57 / #181624), ink-slate tarn reflections, and Eclipse Ridge Gloom (ZERO passive
        //      player hazard; shaded cliff pockets suppress undead sun-fire outside 16m Eclipse Ridge Lantern zones!).
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.SHADED_RIDGE)
                .customFog(14.0F, 92.0F, 0.78F, 14.0F, 0x4A4B57, 0x181624)
                .daySkyBrightnessScale(0.46F)
                .nightSkyColor(0x120B1E)
                .starBrightnessBoost(0.48F)
                .eclipseEffect(BiomeEclipseMode.TOTAL_SOLAR_ECLIPSE, 0x7C3AED, 0x67E8F9, 0x0B0719, 0.88F)
                .sunVisibility(BiomeSunMode.FADE_OUT_CLEAR_SKY, 0.96F, true, true)
                .driftingParticles(4, 0xC4B5FD, 0.58F, 80, 0.014F, -0.012F, 0.010F)
                .volumetricMist(0x525463, 0x271B3A, 0.08F, 4.6F, 0.50F, false, 0.55F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x8B5CF6, 0x67E8F9, 0.80F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickShadedRidgeEclipseGloom)
                .build());

        // 3.22 Vaporous Alpine — Flagship Volumetric Fog 2.0 Showcase! Elevated geothermal mountain meadows
        //      under a warm rose-amber sky (#A6897D day / #362832 plum-rose night), dense 6.8m billowing sea
        //      of warm rose-cream mist (0xF2E4DE / 0x4E3D47) visible up to 192m from neighboring ridges,
        //      soft peach-aqua 22° Glacial Ice Halo, vapor-diffused solar disc (SOFT_HAZE_DIM), opaline
        //      turquoise hot-spring Fresnel water reflections + steam plumes, and Benign Geothermal Sanctuary
        //      (ZERO passive player damage; warm spring pools grant soothing Regeneration I and rapidly thaw freeze!).
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.VAPOROUS_ALPINE)
                .customFog(10.0F, 78.0F, 0.80F, 16.0F, 0xE6D5CE, 0x3D2E36)
                .nightSkyColor(0x362832)
                .starBrightnessBoost(0.26F)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0xFFD6C2, 0x99F6E4, 0.62F)
                .sunVisibility(BiomeSunMode.SOFT_HAZE_DIM, 0.58F, false, false)
                .driftingParticles(5, 0xFFF7F2, 0.85F, 72, 0.014F, 0.036F, 0.012F)
                .waterSurfaceSteam(7, 0xFFF5EE)
                .volumetricMist(0xF2E4DE, 0x4E3D47, 0.06F, 6.8F, 0.82F, false, 0.95F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0xFFD6C9, 0x67E8F9, 0.80F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickVaporousAlpineSanctuary)
                .build());

        // 3.23 Boreal Heath — Cold decaying moorland & peat hags under a pale yellow-green sky (#6E7D5B day /
        //      0x1E261A night), dense cold-green rot mist Volumetric Fog 2.0 (0x889974 day / 0x283322 night, 5.2m),
        //      soft haze-dimmed solar disc (SOFT_HAZE_DIM, 0.52F), murky #3A4F37 blight-pool Fresnel reflections,
        //      drifting chartreuse-olive spore motes, and Mire-Ward / Blight-Mud environmental tick.
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.BOREAL_HEATH)
                .customFog(8.0F, 74.0F, 0.82F, 16.0F, 0x7E8F6B, 0x222B1E)
                .nightSkyColor(0x1E261A)
                .sunVisibility(BiomeSunMode.SOFT_HAZE_DIM, 0.52F, false, false)
                .driftingParticles(4, 0xB5CC8E, 0.75F, 64, 0.012F, 0.018F, 0.012F)
                .volumetricMist(0x889974, 0x283322, 0.05F, 5.2F, 0.76F, false, 0.88F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x9EB37E, 0x4D6644, 0.65F, 0.85F)
                .customServerTick(EntropicaBiomeAtmospheres::tickBorealHeathMireAndWard)
                .build());

        // 3.24 Lightning Peak — Jagged dry grey stone & raw-copper-banded spires rising above Y=140 under a
        //      stormy grey-yellow sky (#5E5A44 day / 0x1F2229 night), 384m fog-exempt Volumetric Thunderclouds v2
        //      (connected flat-base / wind-sheared anvil storm banks) with Cloud-to-Cloud & 5.5m-Radius Ground-Zap
        //      Lightning (0x38BDF8 cyan-blue & 0xFDE047 amber), jumping blue static sparks across raw copper bands,
        //      and 30s metal-armor Static Charge buildup grounded by Grounding Coils, Lightning Rods, Mats, & Lanterns.
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.LIGHTNING_PEAK)
                .customFog(18.0F, 124.0F, 0.68F, 14.0F, 0x78755E, 0x222630)
                .daySkyBrightnessScale(0.82F)
                .nightSkyColor(0x1F2229)
                .starBrightnessBoost(0.30F)
                .skyPhenomenon(SkyPhenomenonType.CLOUD_LIGHTNING_ARCS, 0x38BDF8, 0xFDE047, 0.88F)
                .volumetricThunderclouds(0x464B56, 0x161B26, 0x38BDF8, 0xFDE047, 28.0F, 18.0F, 0.94F)
                .driftingParticles(5, 0x38BDF8, 0.82F, 56, 0.052F, 0.016F, 0.038F)
                .volumetricMist(0x8B8870, 0x262B38, 0.05F, 2.8F, 0.36F, false, 0.55F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x38BDF8, 0x5EEAD4, 0.76F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickLightningPeakStaticAndSparks)
                .build());

        // 3.25 Frost-Tomb Barrow — Overcast purple sky (#362B4A), cold grey ground fog (#6E737D day / #1E1B2B night),
        //      crawling grey barrow mist between Silver-Pines and stone dolmens, falling ash-frost motes (0xCBD5E1),
        //      and Necrotic Cold (empowers Undead & Barrow Hounds with Strength I + Resistance I and suppresses
        //      daytime undead sun-fire outside 14m Crypt-Siphon / Silver-Pine Lantern ward zones; ZERO passive player HP drain!).
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.FROST_TOMB_BARROW)
                .customFog(12.0F, 88.0F, 0.80F, 14.0F, 0x6E737D, 0x1E1B2B)
                .daySkyBrightnessScale(0.68F)
                .nightSkyColor(0x1A1426)
                .starBrightnessBoost(0.28F)
                .sunVisibility(BiomeSunMode.SOFT_HAZE_DIM, 0.74F, false, true)
                .driftingParticles(4, 0xCBD5E1, 0.66F, 78, 0.012F, -0.014F, 0.010F)
                .volumetricMist(0x7C828E, 0x2A2638, 0.10F, 4.6F, 0.56F, false, 0.68F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x94A3B8, 0xA78BFA, 0.72F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickFrostTombBarrowNecroticCold)
                .build());

        // 26. 3.26 Void-Cracked Alpine — deep indigo-violet night sky (#1B143A), purple void fissure mist,
        //     high star brightness, drifting purple rift motes, 3D volumetric cloud-puff plumes boiling out of
        //     fissures, expanding purple void particle rings, and Gravity Anomaly (Jump Boost I near rifts + gentle
        //     non-sneaking Slow Falling updraft inside deep fissures!).
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.VOID_CRACKED_ALPINE)
                .customFog(16.0F, 96.0F, 0.82F, 18.0F, 0x3B2362, 0x1B143A)
                .daySkyBrightnessScale(0.62F)
                .nightSkyColor(0x1B143A)
                .starBrightnessBoost(0.65F)
                .sunVisibility(BiomeSunMode.SOFT_HAZE_DIM, 0.72F, false, true)
                .driftingParticles(5, 0xC084FC, 0.78F, 72, 0.014F, 0.022F, 0.014F)
                .volumetricMist(0x7E3AF2, 0x2E1065, 0.10F, 3.8F, 0.36F, false, 0.68F)
                .waterOptics(WaterOpticalMode.STARLIGHT_PARALLAX, 0xA855F7, 0x38BDF8, 0.80F, 1.15F)
                .customServerTick(EntropicaBiomeAtmospheres::tickVoidCrackedAlpineGravityAnomaly)
                .build());

        // 27. 3.27 Luminous Crags — Soft pale-gold sky (#A6945F), warm golden haze fog (#DEC98A day / #3E331E night),
        //     warm golden volumetric mist drifting through mountain passes, rising golden Vitae dust motes (dy = +0.018F),
        //     warm golden-sapphire water optics & surface steam, and passive mountain sanctuary regeneration (90t).
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.LUMINOUS_CRAGS)
                .customFog(20.0F, 132.0F, 0.66F, 14.0F, 0xDEC98A, 0x3E331E)
                .nightSkyColor(0x3A2E1A)
                .starBrightnessBoost(0.35F)
                .skyPhenomenon(SkyPhenomenonType.AURORA_CURTAINS, 0xFDE047, 0x60A5FA, 0.74F)
                .driftingParticles(4, 0xFDE047, 0.66F, 78, 0.008F, 0.018F, 0.008F)
                .waterSurfaceSteam(4, 0xFEF3C7)
                .volumetricMist(0xF5DF9E, 0x5C4827, 0.10F, 4.8F, 0.48F, true, 0.72F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0xFACC48, 0x3B82F6, 0.80F, 1.0F)
                .passiveSanctuaryRegen(90)
                .customServerTick(EntropicaBiomeAtmospheres::tickLuminousCragsSanctuary)
                .build());

        // 28. 3.28 Storm-Swept Ridges — Deep storm-grey sky (#2D3238 day / #161B24 night), 384m Volumetric Storm
        //     Cloud Banks with synchronized ridge lightning strikes that charge struck ridge ice & Fulgurite into
        //     glowing Charged Fulgurite (Redstone 8), racing horizontal white gale particles, altitude-thinned
        //     storm-grey fog, and High-Altitude Gale Push calmed within 14m of Storm-Ridge Lanterns or negated by
        //     Gale-Anchor Crampons & Potions/Draughts of Tempest Ward!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.STORM_SWEPT_RIDGES)
                .customFog(16.0F, 112.0F, 0.74F, 16.0F, 0x6E7885, 0x1C222D)
                .daySkyBrightnessScale(0.74F)
                .nightSkyColor(0x161B24)
                .starBrightnessBoost(0.28F)
                .skyPhenomenon(SkyPhenomenonType.CLOUD_LIGHTNING_ARCS, 0x4CC6F8, 0xBAE6FD, 0.90F)
                .volumetricThunderclouds(0x3B424E, 0x151A24, 0x4CC6F8, 0xBAE6FD, 26.0F, 18.0F, 0.96F)
                .driftingParticles(7, 0xF1F5F9, 0.78F, 48, 0.115F, 0.004F, 0.052F)
                .volumetricMist(0x7D8896, 0x202736, 0.08F, 4.2F, 0.52F, false, 0.68F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x4CC6F8, 0x93C5FD, 0.78F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickStormSweptRidgesGaleAndStrikes)
                .build());

        // 29. 3.29 Spore-Wood Alpine — Pale yellow-green sky (#6B7C52), thick rolling golden-yellow spore mist
        //     (#D8C95A day / #3D4220 night) relieved near Spore-Warden Lanterns, drifting yellow spore particles
        //     shed by Spore-Wood canopies & puffballs, and Spore + Taiga stream reflections (0 Rime!).
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.SPORE_WOOD_ALPINE)
                .customFog(12.0F, 92.0F, 0.78F, 18.0F, 0xD8C95A, 0x3D4220)
                .nightSkyColor(0x28301C)
                .starBrightnessBoost(0.22F)
                .driftingParticles(6, 0xFACC38, 0.72F, 64, 0.014F, -0.006F, 0.012F)
                .volumetricMist(0xE2CF62, 0x484C24, 0.13F, 5.2F, 0.62F, true, 0.80F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0xD8C95A, 0x2E6C30, 0.76F, 1.0F)
                .build());

        // 30. 3.30 Mirage Peaks — Crisp cold-alpine sky warming into golden-peach temperature-inversion haze
        //     (#DECBA8 day / #1E2E3A night), Fata-Morgana shimmer ribbons, glinting silica motes, and high-altitude
        //     sun/silica Double Vision glare above Y >= 138 (cleared by Silver-Pine/Spruce canopy shade or Mirage Glass skylights!).
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.MIRAGE_CRAGS)
                .fogDistance(16.0F, 108.0F, 0.74F)
                .fogColors(0xDECBA8, 0x1E2E3A)
                .nightSkyColor(0x1E2E3A)
                .starBrightnessBoost(0.32F)
                .skyPhenomenon(SkyPhenomenonType.MIRAGE_HEAT_SHIMMER, 0x7DD3FC, 0xFDE68A, 0.72F)
                .driftingParticles(3, 0xBAE6FD, 0.58F, 72, 0.010F, 0.014F, 0.010F)
                .waterOptics(WaterOpticalMode.MIRAGE_SHIMMER_REFLECTION, 0x7DD3FC, 0xFDE68A, 0.82F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickMiragePeaksAlpineGlare)
                .build());

        // 31. 3.31 Amber Pine-Vale — Sheltered U-shaped Oasis + Taiga boreal sanctuary vales:
        //     warm honey-tinted valley mist (#E8C882 day / #2C2218 night), drifting golden pine-pollen & resin motes,
        //     and crystal-clear warm mineral-spring water reflections beneath towering Amber-Resin Pines!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.AMBER_PINE_VALE)
                .customFog(18.0F, 112.0F, 0.76F, 16.0F, 0xE8C882, 0x2C2218)
                .nightSkyColor(0x1E262E)
                .starBrightnessBoost(0.24F)
                .driftingParticles(5, 0xFBBF24, 0.68F, 64, 0.010F, -0.004F, 0.010F)
                .volumetricMist(0xE8C882, 0x3A2B1C, 0.10F, 4.6F, 0.56F, true, 0.74F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x2DD4BF, 0xFBBF24, 0.80F, 1.0F)
                .build());

        // 32. 3.32 Dust-Scoured Alpine — High dry rain-shadow Dust + Aegis mountain plateaus & yardang saddles:
        //     dusty ochre-gold haze (#A99D8C day / #26221E night), wind-skittered grey-buff mineral silt motes,
        //     subtle cyan-gold Aegis dust halo, and Aegis gravity steadiness!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.DUST_SCOURED_ALPINE)
                .customFog(16.0F, 98.0F, 0.80F, 18.0F, 0xA99D8C, 0x26221E)
                .nightSkyColor(0x1E2228)
                .starBrightnessBoost(0.26F)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0xD6C29F, 0x7CE0EA, 0.64F)
                .driftingParticles(6, 0xB8AA96, 0.66F, 68, 0.032F, 0.004F, 0.014F)
                .volumetricMist(0xB8AA96, 0x332D26, 0.09F, 3.8F, 0.52F, true, 0.68F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x5E8898, 0xC8B89A, 0.74F, 1.0F)
                .build());

        // 33. 3.33 Blood-Stone Ridges — Steep quartz-striped Sanguine Stone & Red Terracotta mountain ridges:
        //     dark reddish-gold sky (#6A242E), warm crimson ridge mist (#842A36 day / #281015 night),
        //     upward-drifting crimson mineral dust motes (+0.016F vy!), and deep wine-crimson tarn reflections!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.BLOOD_STONE_RIDGES)
                .customFog(16.0F, 104.0F, 0.78F, 16.0F, 0x842A36, 0x281015)
                .nightSkyColor(0x260E14)
                .starBrightnessBoost(0.24F)
                .driftingParticles(6, 0xC82337, 0.68F, 64, 0.006F, 0.016F, 0.006F)
                .volumetricMist(0x842A36, 0x2E1118, 0.10F, 4.2F, 0.54F, true, 0.70F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x5E141E, 0xC82337, 0.78F, 1.0F)
                .build());

        // 34. 3.34 Astral Valleys — Peaceful starlit U-shaped Astral + Taiga subalpine valleys:
        //     deep starlight-blue sky (#1C1A4A), soft blue-purple valley mist (#574F8E day / #1C1A4A night),
        //     bright starfield (+0.70F), drifting purple stardust motes, and starlit parallax creek reflections!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.ASTRAL_VALLEYS)
                .customFog(18.0F, 118.0F, 0.76F, 16.0F, 0x574F8E, 0x1C1A4A)
                .daySkyBrightnessScale(0.72F)
                .nightSkyColor(0x1C1A4A)
                .starBrightnessBoost(0.70F)
                .driftingParticles(5, 0xA855F7, 0.72F, 68, 0.008F, -0.005F, 0.008F)
                .volumetricMist(0x6B5FB5, 0x241E58, 0.11F, 4.6F, 0.56F, true, 0.74F)
                .waterOptics(WaterOpticalMode.STARLIGHT_PARALLAX, 0x7C6FF6, 0x38BDF8, 0.84F, 1.15F)
                .build());

        // 35. 3.35 Aura Alpine — High wind-ringed Aura + Aegis mountain chains:
        //     deep sky-blue zenith (#44649A), thin crisp high-altitude mist (#D9EAFA day / #1A2C48 night),
        //     white valley cloud sea pooling strictly <= Y=126, horizontal white wind currents drifting
        //     across cliffs, buoyant Jump Boost I on Zephyr Peaks (Y >= 145), and mild high-elevation
        //     thin-air Slowness I at Y >= 168 (warded by shelter/lanterns, mountaineer gear, or Aura/Bastion buffs).
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.AURA_ALPINE)
                .customFog(38.0F, 164.0F, 0.56F, 14.0F, 0xD9EAFA, 0x1A2C48)
                .nightSkyColor(0x182844)
                .starBrightnessBoost(0.50F)
                .skyPhenomenon(SkyPhenomenonType.GLACIAL_ICE_HALO, 0xE0F2FE, 0x67E8F9, 0.58F)
                .sunVisibility(BiomeSunMode.FADE_OUT_CLEAR_SKY, 0.48F, false, true)
                .ambientParticles(15, 0xF8FAFC, 0.70F, 54, 0.088F, 0.002F, 0.036F)
                .volumetricMist(0xF8FAFC, 0x94A3B8, -0.12F, 5.6F, 0.86F, false, 0.84F)
                .volumetricMistMaxSurfaceY(126.0F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x7DD3FC, 0x67E8F9, 0.68F, 1.20F)
                .customServerTick(EntropicaBiomeAtmospheres::tickAuraAlpineZephyrPeaksAndThinAir)
                .build());

        // 36. 3.36 Cold Abyssal Chasm — Subterranean Overworld Caves (Abyss + Taiga Materia):
        //     pitch-black cave ceiling (#000000), dense abyssal midnight-navy haze (#080E28),
        //     slow ceiling-dripping frost/water motes, deep ocean-indigo chasm water reflections,
        //     and Heavy-Water pressure slowdown when swimming unprotected in deep chasm pools!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.COLD_ABYSSAL_CHASM)
                .customFog(6.0F, 68.0F, 0.88F, 20.0F, 0x080E28, 0x080E28)
                .daySkyBrightnessScale(0.05F)
                .nightSkyColor(0x000000)
                .driftingParticles(6, 0x72F4D6, 0.58F, 48, 0.003F, -0.014F, 0.003F)
                .volumetricMist(0x0B2242, 0x050B1C, 0.14F, 4.4F, 0.64F, true, 0.76F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x0B2242, 0x40C6CE, 0.86F, 1.10F)
                .customServerTick(EntropicaBiomeAtmospheres::tickColdAbyssalChasmHeavyWater)
                .build());

        // 37. 4.37 Mossy Meadow — Peaceful opening biome of Climatic Zone 3 (Overgrowth + Vitae Materia, 0 hazards):
        //     soft sunlit sky (#8DB1E0), warm golden-pollen valley mist (#F2D888 day / #1E3224 night),
        //     crystal spring-fed water (#2E9EB8), floating golden pollen motes, and sunlit Vitae Moss
        //     Poison/Wither recovery blessing!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.MOSSY_MEADOW)
                .customFog(28.0F, 152.0F, 0.48F, 14.0F, 0xF2D888, 0x1E3224)
                .nightSkyColor(0x16261E)
                .starBrightnessBoost(0.28F)
                .driftingParticles(4, 0xF6DE78, 0.56F, 56, 0.006F, 0.004F, 0.006F)
                .volumetricMist(0xF6E4A2, 0x264430, 0.06F, 3.8F, 0.42F, true, 0.62F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x2E9EB8, 0x52C8BA, 0.72F, 1.16F)
                .customServerTick(EntropicaBiomeAtmospheres::tickMossyMeadowSunlitSanctuary)
                .build());

        // 38. 4.38 Whispering Grove — Hushed old-growth temperate woodland (Abyss + Overgrowth Materia):
        //     sea-slate teal sky (#355B68), cool seafoam-indigo woodland mist (#5B8A8E day / #0F242C night),
        //     deep reflective indigo-teal mirror pools (#164E63), drifting cyan-emerald hush motes,
        //     0 land hazards, and mild nighttime pool Undertow chill (warded by Whispering Hush, Ballast-Greaves, or Depth Strider)!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.WHISPERING_GROVE)
                .customFog(16.0F, 118.0F, 0.68F, 16.0F, 0x5B8A8E, 0x0F242C)
                .daySkyBrightnessScale(0.84F)
                .nightSkyColor(0x0D1E26)
                .starBrightnessBoost(0.34F)
                .driftingParticles(5, 0x5CE6DA, 0.58F, 52, 0.005F, 0.003F, 0.005F)
                .volumetricMist(0x6BA4A8, 0x122C36, 0.10F, 4.4F, 0.56F, true, 0.72F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x164E63, 0x38BDF8, 0.82F, 1.14F)
                .customServerTick(EntropicaBiomeAtmospheres::tickWhisperingGroveHushAndPools)
                .build());

        // 39. 4.39 Static Steppe — Hyper-active electrified steppe plains (Lightning + Overgrowth Materia):
        //     ionized olive-slate storm sky (#686E5C), dry chartreuse static haze (#DCD89A day / #1C241E night),
        //     volumetric storm cloud decks firing ~4x-6x more frequent ground lightning strikes than 3.24 Lightning Peak,
        //     fusing sand & gravel into Fulgurite Gravel-Glass & Shattered Fulgurite, plus metal-armor static buildup
        //     grounded by Grounding Coil / Static Conductive Mat!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.STATIC_STEPPE)
                .customFog(20.0F, 134.0F, 0.58F, 15.0F, 0xDCD89A, 0x1C241E)
                .daySkyBrightnessScale(0.86F)
                .nightSkyColor(0x141C1A)
                .starBrightnessBoost(0.26F)
                .driftingParticles(6, 0x62ECFA, 0.54F, 36, 0.009F, 0.004F, 0.009F)
                .volumetricMist(0xDCD89A, 0x1C2824, 0.07F, 3.6F, 0.46F, true, 0.64F)
                .volumetricThunderclouds(0x525848, 0x1E241C, 0x4CE8F8, 0xFFE600, 30.0F, 18.0F, 0.96F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x2C6E78, 0x52DCE8, 0.76F, 1.15F)
                .customServerTick(EntropicaBiomeAtmospheres::tickStaticSteppeHyperLightning)
                .build());

        // 4.40 Blighted Orchard — Inland temperate cankered orchard hills under a muted sage-olive sky
        //      (0x8B9F8E day / 0x1E261C night), drifting cider-sage orchard mist (0xB4C19A / 0x243020),
        //      soft haze-dimmed autumn sun, drifting emerald-ochre Blight spore & blossom motes, and
        //      murky sage-emerald rill reflections.
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.BLIGHTED_ORCHARD)
                .customFog(14.0F, 98.0F, 0.68F, 14.0F, 0xB4C19A, 0x243020)
                .daySkyBrightnessScale(0.84F)
                .nightSkyColor(0x1E261C)
                .starBrightnessBoost(0.22F)
                .sunVisibility(BiomeSunMode.SOFT_HAZE_DIM, 0.56F, false, false)
                .driftingParticles(5, 0x74C868, 0.68F, 62, 0.010F, -0.014F, 0.010F)
                .volumetricMist(0xAAB88E, 0x283624, 0.06F, 4.2F, 0.56F, false, 0.72F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x3F6B48, 0x74C868, 0.70F, 1.0F)
                .build());

        // 4.41 Barrow Heath — Rolling temperate megalithic moorlands under a misty slate-sage sky
        //      (0x6D7F78 day / 0x17201E night), low-clinging heather & barrow moorland fog (0x9EAE9E / 0x1E2926),
        //      soft overcast moorland sun, drifting spectral sage-plum heath motes, and dark moorland rill reflections.
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.BARROW_HEATH)
                .customFog(12.0F, 92.0F, 0.72F, 14.0F, 0x9EAE9E, 0x1E2926)
                .daySkyBrightnessScale(0.80F)
                .nightSkyColor(0x17201E)
                .starBrightnessBoost(0.26F)
                .sunVisibility(BiomeSunMode.SOFT_HAZE_DIM, 0.50F, false, false)
                .driftingParticles(5, 0x76E8A2, 0.66F, 64, 0.009F, 0.008F, 0.009F)
                .volumetricMist(0x98A89A, 0x202C28, 0.07F, 4.6F, 0.62F, false, 0.76F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x2F5E58, 0x76E8A2, 0.72F, 1.0F)
                .build());

        // 4.42 Void-Touched Grasslands — Sunlit-yet-otherworldly temperate clover prairies with
        //      circular 12-21m Void-Stone sinkholes and hovering natural terrain megaspires (Null-U + Overgrowth Materia):
        //      luminous lavender-sage horizon mist (0xB8AEEC day / 0x1A162E night), boosted starlight glints,
        //      and drifting violet-emerald phase motes!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.VOID_TOUCHED_GRASSLANDS)
                .customFog(22.0F, 138.0F, 0.56F, 15.0F, 0xB8AEEC, 0x1A162E)
                .daySkyBrightnessScale(0.92F)
                .nightSkyColor(0x141026)
                .starBrightnessBoost(0.42F)
                .driftingParticles(5, 0xB672FF, 0.62F, 52, 0.008F, 0.016F, 0.008F)
                .volumetricMist(0xAEA4E4, 0x1E1834, 0.05F, 4.0F, 0.44F, false, 0.62F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x34245C, 0x62D896, 0.78F, 1.08F)
                .build());

        // 4.43 Radiant Fields — Sun-drenched golden blossom-pear & travertine spring meadows
        //      (Vitae + Overgrowth Materia): warm champagne-gold horizon mist (0xF5E4B8 day / 0x262018 night),
        //      drifting golden pollen motes, luminous spring-clear water reflections, and gentle sunlit comfort!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.RADIANT_FIELDS)
                .customFog(28.0F, 152.0F, 0.52F, 16.0F, 0xF5E4B8, 0x262018)
                .daySkyBrightnessScale(1.06F)
                .nightSkyColor(0x1C1814)
                .starBrightnessBoost(0.24F)
                .driftingParticles(5, 0xFFE066, 0.60F, 48, 0.008F, 0.014F, 0.008F)
                .volumetricMist(0xF0DC9E, 0x2A2218, 0.05F, 4.2F, 0.45F, false, 0.65F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x39B1DC, 0xFFE680, 0.76F, 1.05F)
                .build());

        // 4.44 Storm-Swept Plains — Supercell squall prairies (Storm + Overgrowth Materia):
        //      brooding slate-black thunderhead canopy (0x232933 day / 0x0B0F17 night, 32m thick, 1.00F max density),
        //      relentless cyan-white inter-cloud sheet lightning & synchronized supercell ground skybolts,
        //      fast horizontal wind-whipped rain/gale streaks, and Zephyr Gale Obelisk blowout-trap & capacitor charging!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.STORM_SWEPT_PLAINS)
                .customFog(16.0F, 114.0F, 0.74F, 15.0F, 0x4A535E, 0x121720)
                .daySkyBrightnessScale(0.66F)
                .nightSkyColor(0x0E131B)
                .starBrightnessBoost(0.20F)
                .sunVisibility(BiomeSunMode.SOFT_HAZE_DIM, 0.82F, true, false)
                .skyPhenomenon(SkyPhenomenonType.CLOUD_LIGHTNING_ARCS, 0x4CE4FF, 0xE6FAFF, 1.00F)
                .volumetricThunderclouds(0x232933, 0x0B0F17, 0x4CE4FF, 0xFFFFFF, 34.0F, 32.0F, 1.00F)
                .driftingParticles(9, 0xE2EEF8, 0.82F, 42, 0.135F, -0.008F, 0.062F)
                .volumetricMist(0x55606E, 0x161D28, 0.06F, 3.6F, 0.48F, false, 0.66F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x2B4C65, 0x52E0FF, 0.82F, 1.08F)
                .customServerTick(EntropicaBiomeAtmospheres::tickStormSweptPlainsSupercell)
                .build());

        // 4.45 Spore Orchard — Rolling humid orchard valleys of gnarled Spore-Wood oaks & towering
        //      Verdant Canopy-Parasol giant mushrooms (60% Spore + 40% Overgrowth Materia):
        //      pale yellow-green sky (#6B7C54 day / #1E2814 night), warm golden-chartreuse spore haze
        //      (0x8EA454 day / 0x243016 night), buoyant drifting golden-green spore motes (0xD4E86A),
        //      and mossy-emerald brook reflections!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.SPORE_ORCHARD)
                .customFog(18.0F, 124.0F, 0.66F, 14.0F, 0x8EA454, 0x243016)
                .daySkyBrightnessScale(0.92F)
                .nightSkyColor(0x1E2814)
                .starBrightnessBoost(0.22F)
                .sunVisibility(BiomeSunMode.SOFT_HAZE_DIM, 0.36F, false, false)
                .driftingParticles(6, 0xD4E86A, 0.68F, 56, 0.010F, 0.008F, 0.010F)
                .volumetricMist(0xB4CC5E, 0x2C3A1B, 0.07F, 4.2F, 0.50F, true, 0.68F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x3B6E5C, 0xD4E86A, 0.78F, 1.04F)
                .build());

        // 4.46 Shimmering Glade — Sun-dappled golden birch & Fata-Morgana brook glades
        //      (60% Mirage + 40% Overgrowth Materia): warm golden-orange haze (0xE8C27A day / 0x36281A night),
        //      warm amber-indigo night sky (0x2E2216), prismatic Mirage sky shimmer (0xFDE68A gold + 0x67E8F9 mirage-cyan),
        //      crystal-clear mirage water reflections (0x3BA6B8 / 0x1D5663), drifting golden-pearlescent sparkles,
        //      plus dedicated ground-turf & birch-canopy shimmer particles in BiomeAtmosphereClientManager!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.SHIMMERING_GLADE)
                .customFog(20.0F, 134.0F, 0.62F, 15.0F, 0xE8C27A, 0x36281A)
                .daySkyBrightnessScale(1.03F)
                .nightSkyColor(0x2E2216)
                .starBrightnessBoost(0.30F)
                .skyPhenomenon(SkyPhenomenonType.MIRAGE_HEAT_SHIMMER, 0xFDE68A, 0x67E8F9, 0.76F)
                .driftingParticles(6, 0xFDE68A, 0.62F, 58, 0.009F, 0.012F, 0.009F)
                .volumetricMist(0xF3D999, 0x36281A, 0.05F, 3.8F, 0.44F, true, 0.64F)
                .waterOptics(WaterOpticalMode.MIRAGE_SHIMMER_REFLECTION, 0x3BA6B8, 0x1D5663, 0.84F, 1.06F)
                .build());

        // 47. 4.47 Amber Glade — Warm honey-orange sky (#C28246 day / #2A1F16 night), soft golden-cream
        //     root-level ground fog (#E8C69A day / #38281A night), floating orange amber resin particles (0xF59E0B),
        //     steaming unfrozen clear-water Amber Springs (0xFFF3D1 steam + 0x26B0B8/0xF59E0B warm reflections),
        //     and soothing slow health regeneration when resting in warm spring pools!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.AMBER_GLADE)
                .customFog(18.0F, 124.0F, 0.72F, 16.0F, 0xE8C69A, 0x38281A)
                .nightSkyColor(0x2A1F16)
                .starBrightnessBoost(0.26F)
                .driftingParticles(5, 0xF59E0B, 0.66F, 64, 0.008F, -0.005F, 0.008F)
                .waterSurfaceSteam(5, 0xFFF3D1)
                .volumetricMist(0xEFC888, 0x3A2818, 0.08F, 3.2F, 0.48F, true, 0.68F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x26B0B8, 0xF59E0B, 0.82F, 1.0F)
                .customServerTick(EntropicaBiomeAtmospheres::tickAmberGladeWarmSprings)
                .build());

        // 48. 4.48 Dust-Silt Heath — Barren wind-scoured Dust (60%) + Overgrowth (40%) temperate heath:
        //     dusty brown-yellow sky (#8E8268 day / #242019 night), dry dust haze reducing long-range
        //     visibility to ~20 blocks (#B8AB8E day / #2A261F night), and horizontal wind-blown sand/silt!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.DUST_SILT_HEATH)
                .customFog(4.0F, 20.0F, 0.90F, 12.0F, 0xB8AB8E, 0x2A261F)
                .nightSkyColor(0x242019)
                .starBrightnessBoost(0.14F)
                .driftingParticles(8, 0xB5A88F, 0.62F, 58, 0.046F, 0.002F, 0.014F)
                .volumetricMist(0xB8AB8E, 0x2F2B23, 0.11F, 3.6F, 0.56F, true, 0.72F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0x728066, 0xB8AB8E, 0.70F, 1.0F)
                .build());

        // 4.49 Crimson Orchard — Dark crimson-red dusk sky (#5A1E24 day / #1F090C night), warm scarlet valley mist
        //      (0xA43D45 day / 0x2B0E12 night), harmless deep-red Sanguine Well water reflections, and upward-drifting
        //      crimson dust motes gently rising from the fleshy Sinew-Blade Turf orchard floor
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.CRIMSON_ORCHARD)
                .fogDistance(12.0F, 92.0F, 0.72F)
                .lightHeldFogRelief(10.0F)
                .fogColors(0xA43D45, 0x2B0E12)
                .daySkyBrightnessScale(0.88F)
                .nightSkyColor(0x1F090C)
                .starBrightnessBoost(0.24F)
                .driftingParticles(4, 0xDC2626, 0.68F, 78, 0.008F, 0.022F, 0.008F)
                .volumetricMist(0xB93842, 0x3B1016, 0.09F, 4.2F, 0.46F, false, 0.55F)
                .waterOptics(WaterOpticalMode.FRESNEL_SKY_REFLECTION, 0xDC2626, 0xFCA5A5, 0.78F, 1.0F)
                .build());

        // 4.50 Astral Grove — Deep twilight-indigo night sky (#181C3F), Astral Stardust Veil,
        //      glowing blue-indigo canopy mist (#3C5E98 / #243464), drifting purple stardust motes (#A855F7),
        //      and living 3-plane 3D Starlight-Sky Parallax rivers & pools!
        register(BiomeAtmosphereProfile.builder(EntropicaBiome.ASTRAL_GROVE)
                .fogDistance(14.0F, 88.0F, 0.62F)
                .lightHeldFogRelief(10.0F)
                .fogColors(0x3C5E98, 0x1E2654)
                .daySkyBrightnessScale(0.84F)
                .nightSkyColor(0x181C3F)
                .starBrightnessBoost(0.78F)
                .skyPhenomenon(SkyPhenomenonType.ASTRAL_STARDUST_VEIL, 0x9333EA, 0x67E8F9, 0.86F)
                .driftingParticles(8, 0xA855F7, 0.65F, 80, 0.008F, -0.006F, 0.008F)
                .volumetricMist(0x3C5E98, 0x243464, 0.12F, 4.4F, 0.42F, true, 0.82F)
                .waterOptics(WaterOpticalMode.STARLIGHT_PARALLAX, 0x8B5CF6, 0x67E8F9, 0.96F, 1.22F)
                .build());
    }

    public static synchronized void register(BiomeAtmosphereProfile profile) {
        BY_BIOME.put(profile.getBiome(), profile);
        BY_PATH.put(profile.getBiome().getId(), profile);
    }

    public static BiomeAtmosphereProfile get(EntropicaBiome biome) {
        registerAll();
        return BY_BIOME.get(biome);
    }

    public static BiomeAtmosphereProfile getForHolder(Holder<Biome> holder) {
        if (holder == null) {
            return null;
        }
        registerAll();
        Optional<ResourceKey<Biome>> keyOpt = holder.unwrapKey();
        if (keyOpt.isEmpty()) {
            return null;
        }
        ResourceKey<Biome> key = keyOpt.get();
        if (!Entropica.MODID.equals(key.location().getNamespace())) {
            return null;
        }
        return BY_PATH.get(key.location().getPath());
    }

    public static Map<EntropicaBiome, BiomeAtmosphereProfile> allProfiles() {
        registerAll();
        return Collections.unmodifiableMap(BY_BIOME);
    }

    private static void tickFrostBiteFloesHazard(ServerLevel level, LivingEntity entity) {
        if (entity == null || !entity.isAlive() || entity.tickCount % 20 != 0) {
            return;
        }

        if (entity instanceof Player player) {
            if (player.isCreative() || player.isSpectator()) {
                return;
            }
        } else {
            if (entity instanceof CryoStalkerEntity || entity instanceof GrotEntity) {
                return;
            }
            if (entity.getType().is(EntityTypeTags.UNDEAD)
                    || entity.getType().is(EntityTypeTags.AQUATIC)
                    || entity.getType().is(EntityTypeTags.CAN_BREATHE_UNDER_WATER)
                    || entity instanceof WaterAnimal) {
                return;
            }
        }

        boolean cryoProtected = hasCryoBoots(entity) || hasFullCryoInsulation(entity) || hasRadiantFreezeImmunity(entity);
        if (cryoProtected) {
            return;
        }

        // 1. Swamp-Water Hypothermia
        if (entity.isInWater()) {
            entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 55, 0, true, true, true));
            if (entity.canFreeze()) {
                int maxFrozen = entity.getTicksRequiredToFreeze() + 40;
                entity.setTicksFrozen(Math.min(maxFrozen, entity.getTicksFrozen() + 25));
            }
            level.sendParticles(ParticleTypes.ASH,
                    entity.getX(), entity.getY() + 0.45D, entity.getZ(),
                    4, 0.28D, 0.18D, 0.28D, 0.01D);
            level.sendParticles(ParticleTypes.SQUID_INK,
                    entity.getX(), entity.getY() + 0.25D, entity.getZ(),
                    2, 0.22D, 0.12D, 0.22D, 0.005D);
        }

        // 2. Rotten Ice Poison
        BlockPos onPos = entity.getOnPos();
        if (isRottenIce(level.getBlockState(onPos))
                || (entity.onGround() && isRottenIce(level.getBlockState(entity.blockPosition().below())))) {
            entity.addEffect(new MobEffectInstance(MobEffects.POISON, 65, 0, true, true, true));
        }
    }

    private static boolean isRottenIce(BlockState state) {
        Optional<Block> rottenIceOpt = BuiltInRegistries.BLOCK.getOptional(ROTTEN_ICE_ID);
        return rottenIceOpt.isPresent() && state.is(rottenIceOpt.get());
    }

    private static boolean hasCryoBoots(LivingEntity entity) {
        return matchesItemSlot(entity, EquipmentSlot.FEET, CRYO_BOOTS_ID);
    }

    private static boolean hasFullCryoInsulation(LivingEntity entity) {
        return matchesItemSlot(entity, EquipmentSlot.HEAD, CRYO_HELMET_ID)
                && matchesItemSlot(entity, EquipmentSlot.CHEST, CRYO_CHESTPLATE_ID)
                && matchesItemSlot(entity, EquipmentSlot.LEGS, CRYO_LEGGINGS_ID)
                && matchesItemSlot(entity, EquipmentSlot.FEET, CRYO_BOOTS_ID);
    }

    private static boolean matchesItemSlot(LivingEntity entity, EquipmentSlot slot, ResourceLocation itemId) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (stack.isEmpty()) {
            return false;
        }
        Optional<Item> opt = BuiltInRegistries.ITEM.getOptional(itemId);
        return opt.isPresent() && stack.is(opt.get());
    }

    public static void tickSilentFjordDeepShadows(ServerLevel level, LivingEntity entity) {
        if (level == null || !(entity instanceof Player player) || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if ((level.getGameTime() + player.getId()) % 20L != 0L) {
            return;
        }

        // 1. Monster Deep-Shadow Breeding/Empowerment within 24 blocks of player
        AABB searchBox = player.getBoundingBox().inflate(24.0D);
        double maxDistSqr = 24.0D * 24.0D;
        ResourceKey<Biome> silentFjordKey = EntropicaBiome.SILENT_FJORD.resourceKey();

        for (Monster monster : level.getEntitiesOfClass(Monster.class, searchBox, LivingEntity::isAlive)) {
            if (monster.distanceToSqr(player) > maxDistSqr) {
                continue;
            }
            BlockPos monsterPos = monster.blockPosition();
            if (!level.getBiome(monsterPos).is(silentFjordKey)) {
                continue;
            }
            if (level.getBrightness(LightLayer.BLOCK, monsterPos) <= 5) {
                monster.addEffect(new MobEffectInstance(MobEffects.SPEED, 50, 0, true, false));
                if (monster.isOnFire() && level.isBrightOutside() && !monster.isInLava()) {
                    monster.clearFire();
                }
            }
        }

        // 2. Player Cliff-Shadow Chill (survival/adventure players in deep shadow without light or protective footwear)
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        BlockPos playerPos = player.blockPosition();
        if (level.getBrightness(LightLayer.BLOCK, playerPos) <= 2
                && level.getMaxLocalRawBrightness(playerPos) <= 6
                && !isHoldingFjordLightItem(player)
                && !hasFjordFootwearProtection(player)
                && !hasRadiantFreezeImmunity(player)) {
            int maxFrozen = player.getTicksRequiredToFreeze() + 20;
            player.setTicksFrozen(Math.min(maxFrozen, player.getTicksFrozen() + 12));
        }
    }

    private static boolean isHoldingFjordLightItem(Player player) {
        return isLightEmittingStack(player.getMainHandItem()) || isLightEmittingStack(player.getOffhandItem());
    }

    private static boolean isLightEmittingStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock().defaultBlockState().getLightEmission() > 6) {
            return true;
        }
        return stack.is(Items.TORCH)
                || stack.is(Items.SOUL_TORCH)
                || stack.is(Items.REDSTONE_TORCH)
                || stack.is(Items.LANTERN)
                || stack.is(Items.SOUL_LANTERN)
                || stack.is(Items.LAVA_BUCKET)
                || stack.is(Items.GLOWSTONE_DUST)
                || stack.is(Items.BLAZE_ROD);
    }

    private static boolean hasFjordFootwearProtection(Player player) {
        ItemStack feetStack = player.getItemBySlot(EquipmentSlot.FEET);
        if (feetStack.isEmpty()) {
            return false;
        }
        ResourceLocation feetKey = BuiltInRegistries.ITEM.getKey(feetStack.getItem());
        return SILENT_STRIDERS_ID.equals(feetKey) || CRYO_BOOTS_ID.equals(feetKey);
    }

    private static void tickSteamingSkerriesWarmth(ServerLevel level, LivingEntity entity) {
        if (level == null || !(entity instanceof Player player) || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if ((level.getGameTime() + player.getId()) % 10L != 0L) {
            return;
        }
        int frozen = player.getTicksFrozen();
        if (frozen <= 0) {
            return;
        }

        boolean inWarmShallowPool = player.isInWater() && player.getY() >= 57.0D && player.getY() <= 70.0D;
        boolean nearGeothermalHeat = inWarmShallowPool || isNearSteamingHeatBlock(level, player.blockPosition());
        if (nearGeothermalHeat) {
            player.setTicksFrozen(Math.max(0, frozen - 30));
            level.sendParticles(ParticleTypes.CLOUD,
                    player.getX(), player.getY() + 0.5D, player.getZ(),
                    2, 0.25D, 0.15D, 0.25D, 0.01D);
        }
    }

    private static boolean isNearSteamingHeatBlock(ServerLevel level, BlockPos center) {
        Optional<Block> steamVentOpt = BuiltInRegistries.BLOCK.getOptional(STEAM_VENT_ID);
        Optional<Block> springStoneOpt = BuiltInRegistries.BLOCK.getOptional(STEAMING_SPRING_STONE_ID);
        if (steamVentOpt.isEmpty() && springStoneOpt.isEmpty()) {
            return false;
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 1; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (steamVentOpt.isPresent() && state.is(steamVentOpt.get())) {
                        return true;
                    }
                    if (springStoneOpt.isPresent() && state.is(springStoneOpt.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static void tickStaticIcePlainsHazard(ServerLevel level, LivingEntity entity) {
        if (level == null || !(entity instanceof Player player) || !player.isAlive()
                || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (entity.tickCount % 20 != 0) {
            return;
        }

        UUID playerId = player.getUUID();
        boolean wearingMetal = isWearingConductiveMetalArmor(player);
        boolean movingHorizontally = player.getDeltaMovement().horizontalDistanceSqr() > 0.0025D
                || player.getKnownMovement().horizontalDistanceSqr() > 0.0025D
                || player.isSprinting();

        // Exemption 1: Grounding Coil anywhere in inventory or offhand (charges "StoredStatic": true when moving in metal armor!)
        boolean hasGroundingCoil = checkAndChargeGroundingCoil(player, wearingMetal && movingHorizontally);

        // Exemption 2: Galvanic Surge effect, insulated footwear (cryo_insulated_boots or leather_boots), or standing on/above static_conductive_mat
        boolean groundedByGearOrFloor = hasGroundingCoil
                || hasGalvanicSurgeEffect(player)
                || hasStaticInsulatedBoots(player)
                || isStandingOnStaticConductiveMat(level, player);

        if (!wearingMetal || !movingHorizontally || groundedByGearOrFloor) {
            decayStaticCharge(playerId);
            return;
        }

        int currentSeconds = STATIC_CHARGE_SECONDS.getOrDefault(playerId, 0);
        int nextSeconds = currentSeconds + 1;
        if (nextSeconds >= 30) {
            STATIC_CHARGE_SECONDS.remove(playerId);
            player.hurtServer(level, level.damageSources().lightningBolt(), 2.0F);
            level.playSound(null, player.blockPosition(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 0.55F, 1.35F);
            level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.25F, 1.65F);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    player.getX(), player.getY() + 0.9D, player.getZ(),
                    18, 0.35D, 0.45D, 0.35D, 0.08D);
        } else {
            STATIC_CHARGE_SECONDS.put(playerId, nextSeconds);
            if (nextSeconds >= 25) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        player.getX(), player.getY() + 0.2D, player.getZ(),
                        3, 0.22D, 0.15D, 0.22D, 0.03D);
            }
        }
    }

    public static int getStaticChargeSeconds(UUID playerId) {
        return playerId == null ? 0 : STATIC_CHARGE_SECONDS.getOrDefault(playerId, 0);
    }

    private static void decayStaticCharge(UUID playerId) {
        Integer cur = STATIC_CHARGE_SECONDS.get(playerId);
        if (cur == null || cur <= 1) {
            STATIC_CHARGE_SECONDS.remove(playerId);
        } else {
            STATIC_CHARGE_SECONDS.put(playerId, cur - 1);
        }
    }

    private static boolean isWearingConductiveMetalArmor(Player player) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
            String path = key.getPath();
            if (path.startsWith("iron_") || path.startsWith("golden_") || path.startsWith("chainmail_")) {
                return true;
            }
        }
        return false;
    }

    private static boolean checkAndChargeGroundingCoil(Player player, boolean chargeIfUncharged) {
        boolean foundCoil = false;
        boolean chargedThisTick = false;

        ItemStack offhand = player.getOffhandItem();
        if (isGroundingCoilStack(offhand)) {
            foundCoil = true;
            if (chargeIfUncharged && tryStoreStaticInCoil(offhand)) {
                chargedThisTick = true;
            }
        }

        var inv = player.getInventory();
        int size = inv.getContainerSize();
        for (int i = 0; i < size; i++) {
            ItemStack stack = inv.getItem(i);
            if (isGroundingCoilStack(stack)) {
                foundCoil = true;
                if (chargeIfUncharged && !chargedThisTick && tryStoreStaticInCoil(stack)) {
                    chargedThisTick = true;
                }
            }
        }
        return foundCoil;
    }

    private static boolean isGroundingCoilStack(ItemStack stack) {
        return !stack.isEmpty() && GROUNDING_COIL_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static boolean tryStoreStaticInCoil(ItemStack coilStack) {
        CustomData customData = coilStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = customData.copyTag();
        if (tag.getBoolean("StoredStatic").orElse(false)) {
            return false;
        }
        tag.putBoolean("StoredStatic", true);
        coilStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return true;
    }

    private static boolean hasGalvanicSurgeEffect(Player player) {
        Optional<MobEffect> surgeOpt = BuiltInRegistries.MOB_EFFECT.getOptional(GALVANIC_SURGE_ID);
        return surgeOpt.isPresent() && player.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(surgeOpt.get()));
    }

    private static boolean hasStaticInsulatedBoots(Player player) {
        ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);
        if (feet.isEmpty()) {
            return false;
        }
        if (feet.is(Items.LEATHER_BOOTS)) {
            return true;
        }
        return CRYO_BOOTS_ID.equals(BuiltInRegistries.ITEM.getKey(feet.getItem()));
    }

    private static boolean isStandingOnStaticConductiveMat(ServerLevel level, Player player) {
        Optional<Block> matOpt = BuiltInRegistries.BLOCK.getOptional(STATIC_CONDUCTIVE_MAT_ID);
        if (matOpt.isEmpty()) {
            return false;
        }
        Block matBlock = matOpt.get();
        BlockPos feetPos = player.blockPosition();
        return level.getBlockState(feetPos).is(matBlock)
                || level.getBlockState(player.getOnPos()).is(matBlock)
                || level.getBlockState(feetPos.below()).is(matBlock)
                || level.getBlockState(feetPos.below(2)).is(matBlock);
    }

    public static void tickBarrowMoundTundraHazard(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive()) {
            return;
        }
        if ((level.getGameTime() + entity.getId()) % 20L != 0L) {
            return;
        }

        ResourceKey<Biome> barrowTundraKey = EntropicaBiome.BARROW_MOUND_TUNDRA.resourceKey();

        // 1. Direct Necrotic Cold Undead Empowerment (Strength I + overcast purple tundra sun-shade)
        if (entity.getType().is(EntityTypeTags.UNDEAD)) {
            entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 55, 0, true, false));
            if (entity.isOnFire() && level.isBrightOutside() && !entity.isInLava()
                    && level.getBiome(entity.blockPosition()).is(barrowTundraKey)) {
                entity.clearFire();
            }
            return;
        }

        // 2. Player-centered Undead Empowerment scan within 24 blocks so nearby Undead are empowered immediately
        if (entity instanceof Player player && !player.isSpectator()) {
            AABB searchBox = player.getBoundingBox().inflate(24.0D);
            double maxDistSqr = 24.0D * 24.0D;
            for (Monster monster : level.getEntitiesOfClass(Monster.class, searchBox,
                    m -> m.isAlive() && m.getType().is(EntityTypeTags.UNDEAD))) {
                if (monster.distanceToSqr(player) > maxDistSqr) {
                    continue;
                }
                if (!level.getBiome(monster.blockPosition()).is(barrowTundraKey)) {
                    continue;
                }
                monster.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 55, 0, true, false));
                if (monster.isOnFire() && level.isBrightOutside() && !monster.isInLava()) {
                    monster.clearFire();
                }
            }
        }
    }

    public static void tickNullFringeBayAnomaly(ServerLevel level, LivingEntity entity) {
        if (level == null || !(entity instanceof Player player) || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if ((level.getGameTime() + player.getId()) % 60L != 0L) {
            return;
        }

        Optional<Block> voidSandOpt = BuiltInRegistries.BLOCK.getOptional(VOID_SAND_ID);
        Optional<Block> voidSandTurfOpt = BuiltInRegistries.BLOCK.getOptional(VOID_SAND_TURF_ID);
        RandomSource random = level.getRandom();
        BlockPos playerPos = player.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int attempt = 0; attempt < 4; attempt++) {
            int dx = random.nextInt(25) - 12;
            int dz = random.nextInt(25) - 12;
            if (dx * dx + dz * dz > 144) {
                continue;
            }
            int tx = playerPos.getX() + dx;
            int tz = playerPos.getZ() + dz;
            if (!level.hasChunk(tx >> 4, tz >> 4)) {
                continue;
            }

            int foundSurfaceY = Integer.MIN_VALUE;
            int maxScanY = Math.min(level.getMaxY() - 2, playerPos.getY() + 5);
            int minScanY = Math.max(level.getMinY() + 1, playerPos.getY() - 9);
            for (int sy = maxScanY; sy >= minScanY; sy--) {
                cursor.set(tx, sy, tz);
                BlockState state = level.getBlockState(cursor);
                if (isNullBayRingSurface(state, voidSandOpt, voidSandTurfOpt)) {
                    BlockState above = level.getBlockState(cursor.above());
                    if (above.isAir() || above.is(Blocks.SNOW) || above.canBeReplaced() && above.getFluidState().isEmpty()) {
                        foundSurfaceY = sy;
                        break;
                    }
                }
            }

            if (foundSurfaceY == Integer.MIN_VALUE) {
                int hmY = level.getHeight(Heightmap.Types.WORLD_SURFACE, tx, tz) - 1;
                if (hmY > level.getMinY()) {
                    cursor.set(tx, hmY, tz);
                    BlockState hmState = level.getBlockState(cursor);
                    if (isNullBayRingSurface(hmState, voidSandOpt, voidSandTurfOpt)) {
                        foundSurfaceY = hmY;
                    }
                }
            }

            if (foundSurfaceY != Integer.MIN_VALUE) {
                double centerX = tx + 0.5D;
                double ringY = foundSurfaceY + 1.08D;
                double centerZ = tz + 0.5D;
                double radius = 2.2D;

                for (int i = 0; i < 12; i++) {
                    double angle = (Math.PI * 2.0D * i) / 12.0D;
                    double cos = Math.cos(angle);
                    double sin = Math.sin(angle);
                    double px = centerX + cos * radius;
                    double pz = centerZ + sin * radius;
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, px, ringY, pz, 0, cos, 0.08D, sin, 0.06D);
                    level.sendParticles(ParticleTypes.PORTAL, px, ringY, pz, 1, 0.12D, 0.04D, 0.12D, 0.05D);
                }
                break;
            }
        }
    }

    private static boolean isNullBayRingSurface(
            BlockState state,
            Optional<Block> voidSandOpt,
            Optional<Block> voidSandTurfOpt
    ) {
        if (state.is(Blocks.WATER) || state.getFluidState().getType() == Fluids.WATER) {
            return true;
        }
        if (voidSandOpt.isPresent() && state.is(voidSandOpt.get())) {
            return true;
        }
        return voidSandTurfOpt.isPresent() && state.is(voidSandTurfOpt.get());
    }

    /**
     * Sanctuary tick for {@code 2.10 Radiant Glaze-Plains}: zero cold/freezing hazard (passively thaws
     * frozen entities to {@code 0}) and grants gentle sanctuary warmth every {@code 120} ticks for
     * non-starving injured players.
     */
    public static void tickRadiantGlazePlainsSanctuary(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        if (entity instanceof Player player) {
            if ((level.getGameTime() + player.getId()) % 120L == 0L
                    && player.getFoodData().getFoodLevel() > 0
                    && player.getHealth() < player.getMaxHealth()) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false, true));
            }
        }
    }

    /**
     * Returns {@code true} if the entity is inside {@code Radiant Glaze-Plains}, wearing
     * {@code entropica:qilin_prism_circlet}, or standing on {@code entropica:radiant_snow_block}.
     */
    public static boolean hasRadiantFreezeImmunity(LivingEntity entity) {
        if (entity == null || !entity.isAlive()) {
            return false;
        }
        if (matchesItemSlot(entity, EquipmentSlot.HEAD, QILIN_PRISM_CIRCLET_ID)) {
            return true;
        }
        var level = entity.level();
        BlockPos feetPos = entity.blockPosition();
        if (level.getBiome(feetPos).is(EntropicaBiome.RADIANT_GLAZE_PLAINS.resourceKey())
                || level.getBiome(feetPos).is(EntropicaBiome.OASIS_FLOES.resourceKey())) {
            return true;
        }
        Optional<MobEffect> oasisRenewalOpt = BuiltInRegistries.MOB_EFFECT.getOptional(OASIS_RENEWAL_ID);
        if (oasisRenewalOpt.isPresent()
                && entity.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(oasisRenewalOpt.get()))) {
            return true;
        }
        Optional<Block> radiantSnowOpt = BuiltInRegistries.BLOCK.getOptional(RADIANT_SNOW_BLOCK_ID);
        if (radiantSnowOpt.isPresent()) {
            Block radiantSnow = radiantSnowOpt.get();
            return level.getBlockState(feetPos).is(radiantSnow)
                    || level.getBlockState(entity.getOnPos()).is(radiantSnow)
                    || level.getBlockState(feetPos.below()).is(radiantSnow);
        }
        return false;
    }

    /**
     * Atmosphere tick for {@code 2.11 Storm-Swept Icebergs}:
     * <ul>
     *   <li><b>Night Observatory Deck Clarity</b>: at night when {@code Y >= 74} and standing on/near
     *       {@code silver_pine_planks} or {@code zephyr_ice}, grants ambient {@code Night Vision}
     *       ({@code 280} ticks) and {@code Slow Falling} ({@code 100} ticks).</li>
     *   <li><b>Storm Peak Lightning &amp; Fulgurite Charging</b>: during thunderstorms, occasionally
     *       strikes exposed iceberg summits ({@code Y >= 68}) {@code 18..44} blocks from the player,
     *       converting {@code 1-4} nearby ice blocks into {@code entropica:fulgurite_ice} and stone
     *       or gravel blocks into {@code entropica:fulgurite_block}.</li>
     * </ul>
     */
    public static void tickStormSweptIcebergs(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.tickCount % 20 != 0) {
            return;
        }
        if (!(entity instanceof Player player) || player.isSpectator()) {
            return;
        }

        // 1. Night Observatory Deck Clarity
        if (!level.isBrightOutside() && player.getY() >= 74.0D && isStandingNearObservatoryDeckOrZephyrIce(level, player)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 280, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, true, false, true));
        }

        // 2. Storm Peak Lightning & Fulgurite Charging
        if (level.isThundering() && level.random.nextInt(14) == 0) {
            RandomSource random = level.random;
            double angle = random.nextDouble() * (Math.PI * 2.0D);
            double dist = 18.0D + random.nextDouble() * 26.0D; // 18..44 blocks from player
            int sx = player.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
            int sz = player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
            if (!level.hasChunk(sx >> 4, sz >> 4)) {
                return;
            }

            int strikeY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, sx, sz);
            BlockPos strikePos = new BlockPos(sx, strikeY, sz);
            if (strikePos.getY() >= 68) {
                LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
                bolt.setPos(strikePos.getX() + 0.5D, strikePos.getY(), strikePos.getZ() + 0.5D);
                level.addFreshEntity(bolt);

                Optional<Block> fulguriteIceOpt = BuiltInRegistries.BLOCK.getOptional(FULGURITE_ICE_ID);
                Optional<Block> fulguriteBlockOpt = BuiltInRegistries.BLOCK.getOptional(FULGURITE_BLOCK_ID);
                if (fulguriteIceOpt.isPresent() || fulguriteBlockOpt.isPresent()) {
                    int targetConversions = 1 + random.nextInt(4); // 1..4 blocks
                    int converted = 0;
                    BlockPos impactCenter = strikePos.below();
                    BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

                    for (int attempt = 0; attempt < 16 && converted < targetConversions; attempt++) {
                        int ox = (attempt == 0) ? 0 : (random.nextInt(5) - 2);
                        int oy = (attempt == 0) ? 0 : (random.nextInt(3) - 1);
                        int oz = (attempt == 0) ? 0 : (random.nextInt(5) - 2);
                        cursor.set(impactCenter.getX() + ox, impactCenter.getY() + oy, impactCenter.getZ() + oz);
                        if (!level.isLoaded(cursor)) {
                            continue;
                        }
                        BlockState curState = level.getBlockState(cursor);
                        if (fulguriteIceOpt.isPresent()
                                && (curState.is(Blocks.ICE) || curState.is(Blocks.PACKED_ICE) || curState.is(Blocks.BLUE_ICE))) {
                            level.setBlock(cursor, fulguriteIceOpt.get().defaultBlockState(), 3);
                            converted++;
                        } else if (fulguriteBlockOpt.isPresent()
                                && (curState.is(Blocks.GRAVEL) || curState.is(Blocks.STONE) || curState.is(Blocks.COBBLESTONE))) {
                            level.setBlock(cursor, fulguriteBlockOpt.get().defaultBlockState(), 3);
                            converted++;
                        }
                    }
                }
            }
        }
    }

    private static boolean isStandingNearObservatoryDeckOrZephyrIce(ServerLevel level, Player player) {
        Optional<Block> planksOpt = BuiltInRegistries.BLOCK.getOptional(SILVER_PINE_PLANKS_ID);
        Optional<Block> zephyrIceOpt = BuiltInRegistries.BLOCK.getOptional(ZEPHYR_ICE_ID);
        if (planksOpt.isEmpty() && zephyrIceOpt.isEmpty()) {
            return false;
        }
        BlockPos feet = player.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -2; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    cursor.set(feet.getX() + dx, feet.getY() + dy, feet.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (planksOpt.isPresent() && state.is(planksOpt.get())) {
                        return true;
                    }
                    if (zephyrIceOpt.isPresent() && state.is(zephyrIceOpt.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Atmosphere tick for {@code 2.13 Mirage Glacier}: exposed players under open midday glare
     * without {@code entropica:mirage_veil_goggles} or a nearby {@code entropica:mirage_prism_lantern}
     * occasionally (every {@code 300} ticks in bright sun) catch a brief {@code 5s} ({@code 100} ticks)
     * {@code entropica:double_vision} heat-mirage shimmer.
     */
    public static void tickMirageGlacierHeatGlare(ServerLevel level, LivingEntity entity) {
        if (level == null || !(entity instanceof Player player) || !player.isAlive()
                || player.isCreative() || player.isSpectator()) {
            return;
        }
        if ((level.getGameTime() + player.getId()) % 300L != 0L) {
            return;
        }
        if (!level.isBrightOutside() || level.isRaining() || level.isThundering()) {
            return;
        }
        long dayTime = level.getDayTime() % 24000L;
        if (dayTime < 1000L || dayTime > 11000L) {
            return;
        }

        BlockPos eyePos = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
        if (!level.canSeeSky(eyePos)) {
            return;
        }
        if (EntropicaBiomeEnvironmentHandler.isWearingMirageVeilGoggles(player)) {
            return;
        }
        Optional<MobEffect> doubleVisionOpt = BuiltInRegistries.MOB_EFFECT.getOptional(DOUBLE_VISION_ID);
        if (doubleVisionOpt.isEmpty()) {
            return;
        }
        if (EntropicaBiomeEnvironmentHandler.isNearMiragePrismLantern(level, eyePos, 12)) {
            return;
        }

        player.addEffect(new MobEffectInstance(
                BuiltInRegistries.MOB_EFFECT.wrapAsHolder(doubleVisionOpt.get()),
                100,
                0,
                true,
                true,
                true
        ));
    }

    /**
     * Peaceful thermal sanctuary tick for {@code 2.14 Oasis Floes}: clears {@code TicksFrozen}
     * ({@code setTicksFrozen(0)}) on players/entities in the biome and grants {@code 100t}
     * {@link MobEffects#REGENERATION} (every {@code 200} ticks) when wading in warm spring water.
     */
    public static void tickOasisFloesSanctuary(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        if (entity instanceof Player player) {
            if (player.isInWater() && (level.getGameTime() + player.getId()) % 200L == 0L) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
            }
        }
    }

    /**
     * Blowing-sand visibility hazard for {@code 2.15 Dust-Crusted Bergs}:
     * every {@code 120} ticks outdoors, non-creative/non-spectator players without
     * {@code entropica:zephyr_weight}, protective headgear ({@code mirage_veil_goggles} or
     * {@code spore_filter_mask}), sneaking posture, or a nearby {@code wind_baffle_lantern}
     * ({@code 20} blocks) can be caught in swirling grey-silt gusts ({@code 50t} Blindness + ash spray).
     */
    public static void tickDustCrustedBergsHazard(ServerLevel level, LivingEntity entity) {
        if (level == null || !(entity instanceof Player player) || !player.isAlive()
                || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (entity.tickCount % 120 != 0) {
            return;
        }
        if (player.isShiftKeyDown()) {
            return;
        }
        BlockPos feetPos = entity.blockPosition();
        if (!level.canSeeSky(feetPos.above())) {
            return;
        }

        // Protective status effect & eyewear/mask checks
        Optional<MobEffect> zephyrWeightOpt = BuiltInRegistries.MOB_EFFECT.getOptional(ZEPHYR_WEIGHT_ID);
        if (zephyrWeightOpt.isPresent()
                && player.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(zephyrWeightOpt.get()))) {
            return;
        }
        if (matchesItemSlot(player, EquipmentSlot.HEAD, MIRAGE_VEIL_GOGGLES_ID)
                || matchesItemSlot(player, EquipmentSlot.HEAD, SPORE_FILTER_MASK_ID)) {
            return;
        }

        boolean activeWeather = level.isRaining() || level.isThundering();
        boolean polarDustGust = (player.isSprinting() || player.getY() > 66.0D) && level.random.nextInt(3) == 0;
        if (!activeWeather && !polarDustGust) {
            return;
        }

        if (isNearWindBaffleLantern(level, feetPos, 20)) {
            return;
        }

        double eyeY = player.getEyeY();
        level.sendParticles(
                ParticleTypes.ASH,
                player.getX(),
                eyeY,
                player.getZ(),
                24,
                0.65D,
                0.35D,
                0.65D,
                0.04D
        );
        level.playSound(
                null,
                feetPos,
                SoundEvents.BREEZE_IDLE_AIR,
                SoundSource.WEATHER,
                0.32F,
                0.85F + level.random.nextFloat() * 0.25F
        );
        level.playSound(
                null,
                feetPos,
                SoundEvents.SAND_STEP,
                SoundSource.WEATHER,
                0.28F,
                1.25F + level.random.nextFloat() * 0.20F
        );
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, true, true, true));
    }

    private static boolean isNearWindBaffleLantern(ServerLevel level, BlockPos center, int radius) {
        Optional<Block> lanternOpt = BuiltInRegistries.BLOCK.getOptional(WIND_BAFFLE_LANTERN_ID);
        if (lanternOpt.isEmpty()) {
            return false;
        }
        Block lanternBlock = lanternOpt.get();
        int radiusSqr = radius * radius;
        int minY = Math.max(level.getMinY(), center.getY() - 12);
        int maxY = Math.min(level.getMaxY() - 1, center.getY() + 16);
        int minChunkX = (center.getX() - radius) >> 4;
        int maxChunkX = (center.getX() + radius) >> 4;
        int minChunkZ = (center.getZ() - radius) >> 4;
        int maxChunkZ = (center.getZ() + radius) >> 4;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                int startX = Math.max(center.getX() - radius, cx << 4);
                int endX = Math.min(center.getX() + radius, (cx << 4) + 15);
                int startZ = Math.max(center.getZ() - radius, cz << 4);
                int endZ = Math.min(center.getZ() + radius, (cz << 4) + 15);

                for (int x = startX; x <= endX; x++) {
                    int dx = x - center.getX();
                    for (int z = startZ; z <= endZ; z++) {
                        int dz = z - center.getZ();
                        int horizSqr = dx * dx + dz * dz;
                        if (horizSqr > radiusSqr) {
                            continue;
                        }
                        for (int y = minY; y <= maxY; y++) {
                            int dy = y - center.getY();
                            if (horizSqr + dy * dy > radiusSqr) {
                                continue;
                            }
                            cursor.set(x, y, z);
                            if (level.getBlockState(cursor).is(lanternBlock)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * High-altitude summit windchill and thin-air hazard for {@code 2.18 Aura-Glazed Peak}:
     * every {@code 20} ticks, unprotected sky-exposed climbers at {@code Y >= 132} accumulate
     * {@code +14} freeze ticks, and at {@code Y >= 148} suffer brief {@code Mining Fatigue I}
     * ({@code 80} ticks, ambient) unless protected by {@code entropica:aura_crest},
     * {@code entropica:zephyr_weight}, {@code entropica:cloud_step_crampons}, Cryo-Insulated Armor,
     * Radiant freeze immunity, or a nearby {@code entropica:wind_baffle_lantern}.
     */
    public static void tickAuraGlazedPeakHazard(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.tickCount % 20 != 0) {
            return;
        }
        if (entity.getY() < 132.0D) {
            return;
        }
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        if (!entity.canFreeze()) {
            return;
        }
        ResourceLocation entityKey = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (CLOUD_PLUME_JACKALOPE_ID.equals(entityKey)) {
            return;
        }
        BlockPos pos = entity.blockPosition();
        if (!level.canSeeSky(pos)) {
            return;
        }
        if (isProtectedSummitClimber(level, entity, pos)) {
            return;
        }

        entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() + 20, entity.getTicksFrozen() + 14));
        if (entity.getY() >= 148.0D) {
            entity.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 80, 0, true, false, true));
        }
    }

    private static boolean isProtectedSummitClimber(ServerLevel level, LivingEntity entity, BlockPos pos) {
        if (hasRegisteredEffect(entity, AURA_CREST_ID) || hasRegisteredEffect(entity, ZEPHYR_WEIGHT_ID)) {
            return true;
        }
        if (matchesItemSlot(entity, EquipmentSlot.FEET, CLOUD_STEP_CRAMPONS_ID)) {
            return true;
        }
        if (CryoInsulatedArmorItem.hasAnyCryoInsulation(entity)
                || matchesItemSlot(entity, EquipmentSlot.HEAD, CRYO_HELMET_ID)
                || matchesItemSlot(entity, EquipmentSlot.CHEST, CRYO_CHESTPLATE_ID)
                || matchesItemSlot(entity, EquipmentSlot.LEGS, CRYO_LEGGINGS_ID)
                || matchesItemSlot(entity, EquipmentSlot.FEET, CRYO_BOOTS_ID)) {
            return true;
        }
        if (hasRadiantFreezeImmunity(entity)) {
            return true;
        }
        return WindBaffleLanternBlock.isNearWindBaffleLantern(level, pos, WindBaffleLanternBlock.BAFFLE_RADIUS)
                || isNearWindBaffleLantern(level, pos, WindBaffleLanternBlock.BAFFLE_RADIUS);
    }

    private static boolean hasRegisteredEffect(LivingEntity entity, ResourceLocation effectId) {
        Optional<MobEffect> opt = BuiltInRegistries.MOB_EFFECT.getOptional(effectId);
        return opt.isPresent() && entity.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(opt.get()));
    }

    /**
     * Benign sanctuary tick for {@code 3.19 Silver-Pine Taiga} (zero environmental hazard):
     * standing in or within {@code 2} blocks of unfrozen {@code Silver Taiga Pool} water,
     * {@code entropica:vitae_spring_stone}, or {@code entropica:silver_pine_lantern} gently clears
     * lingering {@code TicksFrozen} ({@code -25} ticks/sec) so travelers descending from Polar Zone 1 thaw out.
     */
    public static void tickSilverPineTaigaSanctuary(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        if ((level.getGameTime() + entity.getId()) % 20L != 0L) {
            return;
        }
        int frozen = entity.getTicksFrozen();
        if (frozen <= 0) {
            return;
        }

        if (entity.isInWater() || isNearSilverTaigaSanctuarySource(level, entity.blockPosition())) {
            entity.setTicksFrozen(Math.max(0, frozen - 25));
        }
    }

    private static boolean isNearSilverTaigaSanctuarySource(ServerLevel level, BlockPos center) {
        Optional<Block> springStoneOpt = BuiltInRegistries.BLOCK.getOptional(VITAE_SPRING_STONE_ID);
        Optional<Block> lanternOpt = BuiltInRegistries.BLOCK.getOptional(SILVER_PINE_LANTERN_ID);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level.hasChunk(cursor.getX() >> 4, cursor.getZ() >> 4)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(cursor);
                    if (state.is(Blocks.WATER) || state.getFluidState().getType() == Fluids.WATER) {
                        return true;
                    }
                    if (springStoneOpt.isPresent() && state.is(springStoneOpt.get())) {
                        return true;
                    }
                    if (lanternOpt.isPresent() && state.is(lanternOpt.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Authentic Eclipse Ridge Gloom tick for {@code 3.21 Shaded Ridge}:
     * <ul>
     *   <li><b>ZERO passive freeze, HP, or hunger damage to players!</b></li>
     *   <li>In shaded cliff pockets ({@code blockLight <= 5}), extinguishes daytime undead sun-fire
     *       ({@code monster.clearFire()}) when the monster is not within {@code 16} blocks of
     *       {@code entropica:eclipse_ridge_lantern}.</li>
     *   <li>Players standing within {@code 16} blocks of {@code entropica:eclipse_ridge_lantern}
     *       have {@code Blindness} / {@code Darkness} cleared and receive ambient {@code entropica:umbral_aegis}.</li>
     * </ul>
     */
    public static void tickShadedRidgeEclipseGloom(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive()) {
            return;
        }

        // 1. Direct Monster shaded-cliff daylight fire suppression (outside 16m Eclipse Ridge Lantern zones)
        if (entity instanceof Monster monster) {
            if (monster.isOnFire() && level.isBrightOutside() && !monster.isInLava()) {
                BlockPos monsterPos = monster.blockPosition();
                if (level.getBrightness(LightLayer.BLOCK, monsterPos) <= 5
                        && !isNearEclipseRidgeLantern(level, monsterPos, 16)) {
                    monster.clearFire();
                }
            }
            return;
        }

        // 2. Player-centered scan & lantern sanctuary warding (strictly 0 passive player damage/freeze!)
        if (entity instanceof Player player && !player.isSpectator()) {
            if ((level.getGameTime() + player.getId()) % 20L != 0L) {
                return;
            }

            ResourceKey<Biome> shadedRidgeKey = EntropicaBiome.SHADED_RIDGE.resourceKey();
            AABB searchBox = player.getBoundingBox().inflate(24.0D);
            double maxDistSqr = 24.0D * 24.0D;

            for (Monster monster : level.getEntitiesOfClass(Monster.class, searchBox, LivingEntity::isAlive)) {
                if (monster.distanceToSqr(player) > maxDistSqr) {
                    continue;
                }
                if (!monster.isOnFire() || !level.isBrightOutside() || monster.isInLava()) {
                    continue;
                }
                BlockPos monsterPos = monster.blockPosition();
                if (!level.getBiome(monsterPos).is(shadedRidgeKey)) {
                    continue;
                }
                if (level.getBrightness(LightLayer.BLOCK, monsterPos) <= 5
                        && !isNearEclipseRidgeLantern(level, monsterPos, 16)) {
                    monster.clearFire();
                }
            }

            BlockPos playerPos = player.blockPosition();
            if (isNearEclipseRidgeLantern(level, playerPos, 16)) {
                player.removeEffect(MobEffects.BLINDNESS);
                player.removeEffect(MobEffects.DARKNESS);
                Optional<MobEffect> umbralAegisOpt = BuiltInRegistries.MOB_EFFECT.getOptional(UMBRAL_AEGIS_ID);
                if (umbralAegisOpt.isPresent()) {
                    player.addEffect(new MobEffectInstance(
                            BuiltInRegistries.MOB_EFFECT.wrapAsHolder(umbralAegisOpt.get()),
                            120,
                            0,
                            true,
                            false,
                            true
                    ));
                }
            }
        }
    }

    public static boolean isNearEclipseRidgeLantern(ServerLevel level, BlockPos center, int radius) {
        Optional<Block> lanternOpt = BuiltInRegistries.BLOCK.getOptional(ECLIPSE_RIDGE_LANTERN_ID);
        if (lanternOpt.isEmpty()) {
            return false;
        }
        Block lanternBlock = lanternOpt.get();
        int radiusSqr = radius * radius;
        int minY = Math.max(level.getMinY(), center.getY() - 12);
        int maxY = Math.min(level.getMaxY() - 1, center.getY() + 16);
        int minChunkX = (center.getX() - radius) >> 4;
        int maxChunkX = (center.getX() + radius) >> 4;
        int minChunkZ = (center.getZ() - radius) >> 4;
        int maxChunkZ = (center.getZ() + radius) >> 4;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                int startX = Math.max(center.getX() - radius, cx << 4);
                int endX = Math.min(center.getX() + radius, (cx << 4) + 15);
                int startZ = Math.max(center.getZ() - radius, cz << 4);
                int endZ = Math.min(center.getZ() + radius, (cz << 4) + 15);

                for (int x = startX; x <= endX; x++) {
                    int dx = x - center.getX();
                    for (int z = startZ; z <= endZ; z++) {
                        int dz = z - center.getZ();
                        int horizSqr = dx * dx + dz * dz;
                        if (horizSqr > radiusSqr) {
                            continue;
                        }
                        for (int y = minY; y <= maxY; y++) {
                            int dy = y - center.getY();
                            if (horizSqr + dy * dy > radiusSqr) {
                                continue;
                            }
                            cursor.set(x, y, z);
                            if (level.getBlockState(cursor).is(lanternBlock)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Benign Geothermal Sanctuary tick for {@code 3.22 Vaporous Alpine} (ZERO passive player damage!):
     * <ul>
     *   <li>Wading in warm hot-spring water rapidly clears {@code TicksFrozen} ({@code -35/s}), clears
     *       cold {@code SLOWNESS}, and grants soothing {@code Regeneration I} ({@code 80} ticks) to players.</li>
     *   <li>Standing within {@code 3} blocks of {@code entropica:steam_vent}, {@code entropica:steaming_spring_stone},
     *       {@code entropica:geyser_sinter}, or {@code entropica:geyser_spout} rapidly clears {@code TicksFrozen}.</li>
     *   <li>Standing within {@code 18} blocks of {@code entropica:alpine_vapor_lantern} clears {@code TicksFrozen},
     *       {@code Blindness}, and {@code Darkness}, and grants ambient {@code entropica:vapor_veil}.</li>
     * </ul>
     */
    public static void tickVaporousAlpineSanctuary(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        if ((level.getGameTime() + entity.getId()) % 20L != 0L) {
            return;
        }

        BlockPos pos = entity.blockPosition();
        boolean inWarmPool = entity.isInWater();

        if (inWarmPool) {
            if (entity.getTicksFrozen() > 0) {
                entity.setTicksFrozen(Math.max(0, entity.getTicksFrozen() - 35));
            }
            if (entity instanceof Player player && !player.isSpectator()) {
                player.removeEffect(MobEffects.SLOWNESS);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false, true));
                level.sendParticles(ParticleTypes.CLOUD,
                        player.getX(), player.getY() + 0.5D, player.getZ(),
                        2, 0.25D, 0.12D, 0.25D, 0.008D);
            }
        } else if (entity.getTicksFrozen() > 0 && isNearVaporousAlpineGeothermalSource(level, pos)) {
            entity.setTicksFrozen(Math.max(0, entity.getTicksFrozen() - 35));
        }

        if (isNearAlpineVaporLantern(level, pos, 18)) {
            if (entity.getTicksFrozen() > 0) {
                entity.setTicksFrozen(0);
            }
            if (entity instanceof Player player && !player.isSpectator()) {
                player.removeEffect(MobEffects.BLINDNESS);
                player.removeEffect(MobEffects.DARKNESS);
                Optional<MobEffect> vaporVeilOpt = BuiltInRegistries.MOB_EFFECT.getOptional(VAPOR_VEIL_ID);
                if (vaporVeilOpt.isPresent()) {
                    player.addEffect(new MobEffectInstance(
                            BuiltInRegistries.MOB_EFFECT.wrapAsHolder(vaporVeilOpt.get()),
                            120,
                            0,
                            true,
                            false,
                            true
                    ));
                }
            }
        }
    }

    public static boolean isNearVaporousAlpineGeothermalSource(ServerLevel level, BlockPos center) {
        Optional<Block> steamVentOpt = BuiltInRegistries.BLOCK.getOptional(STEAM_VENT_ID);
        Optional<Block> springStoneOpt = BuiltInRegistries.BLOCK.getOptional(STEAMING_SPRING_STONE_ID);
        Optional<Block> sinterOpt = BuiltInRegistries.BLOCK.getOptional(GEYSER_SINTER_ID);
        Optional<Block> spoutOpt = BuiltInRegistries.BLOCK.getOptional(GEYSER_SPOUT_ID);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level.hasChunk(cursor.getX() >> 4, cursor.getZ() >> 4)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(cursor);
                    if (state.is(Blocks.WATER) || state.getFluidState().getType() == Fluids.WATER) {
                        return true;
                    }
                    if (steamVentOpt.isPresent() && state.is(steamVentOpt.get())) {
                        return true;
                    }
                    if (springStoneOpt.isPresent() && state.is(springStoneOpt.get())) {
                        return true;
                    }
                    if (sinterOpt.isPresent() && state.is(sinterOpt.get())) {
                        return true;
                    }
                    if (spoutOpt.isPresent() && state.is(spoutOpt.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean isNearAlpineVaporLantern(ServerLevel level, BlockPos center, int radius) {
        Optional<Block> lanternOpt = BuiltInRegistries.BLOCK.getOptional(ALPINE_VAPOR_LANTERN_ID);
        if (lanternOpt.isEmpty()) {
            return false;
        }
        Block lanternBlock = lanternOpt.get();
        int radiusSqr = radius * radius;
        int minY = Math.max(level.getMinY(), center.getY() - 12);
        int maxY = Math.min(level.getMaxY() - 1, center.getY() + 16);
        int minChunkX = (center.getX() - radius) >> 4;
        int maxChunkX = (center.getX() + radius) >> 4;
        int minChunkZ = (center.getZ() - radius) >> 4;
        int maxChunkZ = (center.getZ() + radius) >> 4;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                int startX = Math.max(center.getX() - radius, cx << 4);
                int endX = Math.min(center.getX() + radius, (cx << 4) + 15);
                int startZ = Math.max(center.getZ() - radius, cz << 4);
                int endZ = Math.min(center.getZ() + radius, (cz << 4) + 15);

                for (int x = startX; x <= endX; x++) {
                    int dx = x - center.getX();
                    for (int z = startZ; z <= endZ; z++) {
                        int dz = z - center.getZ();
                        int horizSqr = dx * dx + dz * dz;
                        if (horizSqr > radiusSqr) {
                            continue;
                        }
                        for (int y = minY; y <= maxY; y++) {
                            int dy = y - center.getY();
                            if (horizSqr + dy * dy > radiusSqr) {
                                continue;
                            }
                            cursor.set(x, y, z);
                            if (level.getBlockState(cursor).is(lanternBlock)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Mire-Ward &amp; Blight-Mud environmental tick for {@code 3.23 Boreal Heath}:
     * <ul>
     *   <li>Standing within {@code 16} blocks of {@code entropica:peat_ward_lantern} cleanses
     *       {@code Poison}, {@code Wither}, and {@code Slowness} and grants {@code entropica:mire_ward}.</li>
     *   <li>Walking directly on {@code Mud} adjacent to {@code Necrotic Slime} or murky blight water
     *       (when not sneaking, not wearing boots/insulation, not near a {@code Peat-Ward Lantern},
     *       and without {@code MIRE_WARD}) applies brief {@code Poison I} ({@code 50} ticks).</li>
     * </ul>
     */
    public static void tickBorealHeathMireAndWard(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        if ((level.getGameTime() + entity.getId()) % 20L != 0L) {
            return;
        }

        BlockPos pos = entity.blockPosition();
        Optional<MobEffect> mireWardOpt = BuiltInRegistries.MOB_EFFECT.getOptional(MIRE_WARD_ID);

        // 1. Peat-Ward Lantern 16m Sanctuary Cleansing & Mire-Ward Blessing
        if (isNearPeatWardLantern(level, pos, 16)) {
            if (entity instanceof Player player && !player.isSpectator()) {
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.WITHER);
                player.removeEffect(MobEffects.SLOWNESS);
                if (mireWardOpt.isPresent()) {
                    player.addEffect(new MobEffectInstance(
                            BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mireWardOpt.get()),
                            120,
                            0,
                            true,
                            false,
                            true
                    ));
                }
            }
            return;
        }

        // 2. Barefoot Blight-Pool Mud Margin Hazard (Poison I 50t when walking unguarded on bog-margin Mud)
        if (entity instanceof Player player) {
            if (player.isCreative() || player.isSpectator()) {
                return;
            }
        } else {
            if (entity instanceof GrotEntity || entity instanceof CryoStalkerEntity) {
                return;
            }
            if (entity.getType().is(EntityTypeTags.UNDEAD)
                    || entity.getType().is(EntityTypeTags.AQUATIC)
                    || entity.getType().is(EntityTypeTags.CAN_BREATHE_UNDER_WATER)
                    || entity instanceof WaterAnimal) {
                return;
            }
            ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            if (BOREAL_MIRE_BADGER_ID.equals(entityId)) {
                return;
            }
        }

        if (entity.isSteppingCarefully()) {
            return;
        }
        if (!entity.getItemBySlot(EquipmentSlot.FEET).isEmpty()
                || CryoInsulatedArmorItem.hasAnyCryoInsulation(entity)
                || hasFullCryoInsulation(entity)) {
            return;
        }
        if (mireWardOpt.isPresent() && entity.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(mireWardOpt.get()))) {
            return;
        }

        BlockPos mudPos = null;
        BlockPos onPos = entity.getOnPos();
        if (level.getBlockState(onPos).is(Blocks.MUD)) {
            mudPos = onPos;
        } else if (entity.onGround() && level.getBlockState(pos.below()).is(Blocks.MUD)) {
            mudPos = pos.below();
        }

        if (mudPos != null && isMudAdjacentToBlightSlimeOrWater(level, mudPos)) {
            entity.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 0, true, true, true));
        }
    }

    public static boolean isMudAdjacentToBlightSlimeOrWater(ServerLevel level, BlockPos mudPos) {
        Optional<Block> slimePatchOpt = BuiltInRegistries.BLOCK.getOptional(NECROTIC_SLIME_PATCH_ID);
        Optional<Block> slimeBlockOpt = BuiltInRegistries.BLOCK.getOptional(NECROTIC_SLIME_BLOCK_ID);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    cursor.set(mudPos.getX() + dx, mudPos.getY() + dy, mudPos.getZ() + dz);
                    if (!level.hasChunk(cursor.getX() >> 4, cursor.getZ() >> 4)) {
                        continue;
                    }
                    BlockState neighbor = level.getBlockState(cursor);
                    if (neighbor.is(Blocks.WATER) || neighbor.getFluidState().getType() == Fluids.WATER) {
                        return true;
                    }
                    if (slimePatchOpt.isPresent() && neighbor.is(slimePatchOpt.get())) {
                        return true;
                    }
                    if (slimeBlockOpt.isPresent() && neighbor.is(slimeBlockOpt.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean isNearPeatWardLantern(ServerLevel level, BlockPos center, int radius) {
        Optional<Block> lanternOpt = BuiltInRegistries.BLOCK.getOptional(PEAT_WARD_LANTERN_ID);
        if (lanternOpt.isEmpty()) {
            return false;
        }
        Block lanternBlock = lanternOpt.get();
        int radiusSqr = radius * radius;
        int minY = Math.max(level.getMinY(), center.getY() - 12);
        int maxY = Math.min(level.getMaxY() - 1, center.getY() + 16);
        int minChunkX = (center.getX() - radius) >> 4;
        int maxChunkX = (center.getX() + radius) >> 4;
        int minChunkZ = (center.getZ() - radius) >> 4;
        int maxChunkZ = (center.getZ() + radius) >> 4;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                int startX = Math.max(center.getX() - radius, cx << 4);
                int endX = Math.min(center.getX() + radius, (cx << 4) + 15);
                int startZ = Math.max(center.getZ() - radius, cz << 4);
                int endZ = Math.min(center.getZ() + radius, (cz << 4) + 15);

                for (int x = startX; x <= endX; x++) {
                    int dx = x - center.getX();
                    for (int z = startZ; z <= endZ; z++) {
                        int dz = z - center.getZ();
                        int horizSqr = dx * dx + dz * dz;
                        if (horizSqr > radiusSqr) {
                            continue;
                        }
                        for (int y = minY; y <= maxY; y++) {
                            int dy = y - center.getY();
                            if (horizSqr + dy * dy > radiusSqr) {
                                continue;
                            }
                            cursor.set(x, y, z);
                            if (level.getBlockState(cursor).is(lanternBlock)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    private static final Map<Long, Long> DISPATCHED_SECTOR_STRIKE_TICKS = new ConcurrentHashMap<>();

    /**
     * Environmental tick for {@code 3.24 Lightning Peak}:
     * <ul>
     *   <li>Less-icy dry storm summit: clears lingering freeze ticks on living entities.</li>
     *   <li>Synchronized {@code 48x48} sector Cloud-to-Ground lightning discharges: fires on the exact return-stroke
     *       tick rendered by {@code LightningPeakThundercloudRenderer} and zaps players within a
     *       {@link LightningPeakStormField#GROUND_STRIKE_ZAP_RADIUS} ({@code 5.5}-block) ground-current splash radius
     *       with {@code DamageSources.lightningBolt()} (triggering {@code Grounding Coil} absorption/charging,
     *       {@code Biomass Capacitor} charging, and {@code Cryo-Static Shrub} propagation).</li>
     *   <li>Metal-armor {@code Static Charge} buildup: running/moving horizontally in iron, gold, or chainmail
     *       armor for {@code 30} continuous seconds discharges a {@code 1}-heart ({@code 2.0F}) static shock.</li>
     * </ul>
     */
    public static void tickLightningPeakStaticAndSparks(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive()) {
            return;
        }
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
        if (!(entity instanceof Player player) || player.isSpectator()) {
            return;
        }

        // 1. Check synchronized 48x48 storm-sector ground strikes every tick (nanosecond integer check,
        //    scanning blocks ONLY on the exact return-stroke impact tick!).
        tickSynchronizedPeakGroundStrikes(level, player);

        if ((level.getGameTime() + player.getId()) % 20L != 0L) {
            return;
        }

        // 2. Ambient blue static sparks across nearby raw copper bands, fulgurite, and lightning rods
        emitAmbientCopperSpireSparks(level, player.blockPosition());

        if (player.isCreative()) {
            return;
        }

        // 3. Metal-armor 30-second Static Charge buildup & Faraday grounding checks
        UUID playerId = player.getUUID();
        boolean wearingMetal = isWearingConductiveMetalArmor(player);
        boolean movingHorizontally = player.getDeltaMovement().horizontalDistanceSqr() > 0.0025D
                || player.getKnownMovement().horizontalDistanceSqr() > 0.0025D
                || player.isSprinting();

        boolean hasGroundingCoil = checkAndChargeGroundingCoil(player, wearingMetal && movingHorizontally);
        boolean grounded = hasGroundingCoil
                || player.isShiftKeyDown()
                || hasGalvanicSurgeEffect(player)
                || hasBastionPoiseEffect(player)
                || hasStaticInsulatedBoots(player)
                || isStandingOnStaticConductiveMat(level, player)
                || isNearLightningRodOrAegisLantern(level, player.blockPosition(), 16);

        if (!wearingMetal || !movingHorizontally || grounded) {
            decayStaticCharge(playerId);
            return;
        }

        int currentSeconds = STATIC_CHARGE_SECONDS.getOrDefault(playerId, 0);
        int nextSeconds = currentSeconds + 1;
        if (nextSeconds >= 30) {
            STATIC_CHARGE_SECONDS.remove(playerId);
            player.hurtServer(level, level.damageSources().lightningBolt(), 2.0F);
            level.playSound(null, player.blockPosition(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 0.55F, 1.35F);
            level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.28F, 1.65F);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    player.getX(), player.getY() + 0.9D, player.getZ(),
                    20, 0.38D, 0.48D, 0.38D, 0.09D);
        } else {
            STATIC_CHARGE_SECONDS.put(playerId, nextSeconds);
            if (nextSeconds >= 24) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        player.getX(), player.getY() + 0.25D, player.getZ(),
                        4, 0.24D, 0.18D, 0.24D, 0.04D);
            }
        }
    }

    private static boolean hasBastionPoiseEffect(Player player) {
        Optional<MobEffect> poiseOpt = BuiltInRegistries.MOB_EFFECT.getOptional(BASTION_POISE_ID);
        return poiseOpt.isPresent() && player.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(poiseOpt.get()));
    }

    private static void emitAmbientCopperSpireSparks(ServerLevel level, BlockPos center) {
        RandomSource random = level.random;
        Optional<Block> fulguriteOpt = BuiltInRegistries.BLOCK.getOptional(FULGURITE_BLOCK_ID);
        Optional<Block> aegisStoneOpt = BuiltInRegistries.BLOCK.getOptional(AEGIS_PLATED_STONE_ID);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int attempt = 0; attempt < 3; attempt++) {
            int x = center.getX() + random.nextInt(25) - 12;
            int z = center.getZ() + random.nextInt(25) - 12;
            if (!level.hasChunk(x >> 4, z >> 4)) {
                continue;
            }
            int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
            if (topY <= level.getMinY()) {
                continue;
            }
            cursor.set(x, topY, z);
            BlockState state = level.getBlockState(cursor);
            boolean conductive = state.is(Blocks.COPPER_ORE)
                    || state.is(Blocks.DEEPSLATE_COPPER_ORE)
                    || state.is(Blocks.RAW_COPPER_BLOCK)
                    || state.is(Blocks.LIGHTNING_ROD)
                    || (fulguriteOpt.isPresent() && state.is(fulguriteOpt.get()))
                    || (aegisStoneOpt.isPresent() && state.is(aegisStoneOpt.get()));
            if (conductive) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        x + 0.5D, topY + 1.15D, z + 0.5D,
                        5, 0.35D, 0.45D, 0.35D, 0.06D);
                break;
            }
        }
    }

    /**
     * Evaluates the player's {@code 3x3} surrounding {@code 48x48} storm sectors on the exact return-stroke
     * tick ({@link LightningPeakStormField#RETURN_STROKE_IMPACT_TICK}), discharging a {@code 5.5}-block
     * ground-current shockwave around the struck conductor/ground block so nearby players count as being
     * zapped by the lightning strike.
     */
    private static void tickSynchronizedPeakGroundStrikes(ServerLevel level, Player anchorPlayer) {
        long gameTime = level.getGameTime();
        boolean thundering = level.isThundering();
        int pSecX = Math.floorDiv(anchorPlayer.getBlockX(), LightningPeakStormField.STORM_SECTOR_SIZE);
        int pSecZ = Math.floorDiv(anchorPlayer.getBlockZ(), LightningPeakStormField.STORM_SECTOR_SIZE);

        if (DISPATCHED_SECTOR_STRIKE_TICKS.size() > 256) {
            DISPATCHED_SECTOR_STRIKE_TICKS.clear();
        }

        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                int secX = pSecX + dx;
                int secZ = pSecZ + dz;
                long period = LightningPeakStormField.getSectorPeriodTicks(secX, secZ, thundering);
                long phase = LightningPeakStormField.getSectorPhaseTicks(secX, secZ, period);
                long shifted = gameTime + phase;
                long cycTick = Math.floorMod(shifted, period);
                if (cycTick != LightningPeakStormField.RETURN_STROKE_IMPACT_TICK) {
                    continue;
                }
                long strikeIdx = Math.floorDiv(shifted, period);
                if (((strikeIdx + secX + secZ) & 1L) != 0L) {
                    continue;
                }
                long sectorKey = (((long) secX) << 32) ^ (secZ & 0xFFFFFFFFL);
                Long prevTick = DISPATCHED_SECTOR_STRIKE_TICKS.put(sectorKey, gameTime);
                if (prevTick != null && prevTick == gameTime) {
                    continue;
                }

                BlockPos hitPos = LightningPeakStormField.findSectorGroundTarget(level, secX, secZ, strikeIdx, level.players());
                if (hitPos != null) {
                    applyGroundStrikeImpactAndZapRadius(level, hitPos);
                }
            }
        }
    }

    private static void applyGroundStrikeImpactAndZapRadius(ServerLevel level, BlockPos hitPos) {
        double tx = hitPos.getX() + 0.5D;
        double ty = hitPos.getY() + 1.0D;
        double tz = hitPos.getZ() + 0.5D;
        double radius = LightningPeakStormField.GROUND_STRIKE_ZAP_RADIUS;

        // 1. Vertical bolt spark column + 5.5m ground-current spark ring
        for (int dy = 1; dy <= 12; dy += 2) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, tx, hitPos.getY() + dy, tz, 6, 0.25D, 0.85D, 0.25D, 0.08D);
        }
        for (int i = 0; i < 16; i++) {
            double ang = i * (Math.PI * 2.0D / 16.0D);
            double rx = tx + Math.cos(ang) * (radius * 0.82D);
            double rz = tz + Math.sin(ang) * (radius * 0.82D);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, rx, ty + 0.15D, rz, 3, 0.22D, 0.15D, 0.22D, 0.05D);
        }
        level.playSound(null, hitPos, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 0.65F, 1.15F);
        level.playSound(null, hitPos, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.WEATHER, 0.45F, 1.30F);

        // 2. Charge nearby Biomass & Storm Capacitors, propagate Cryo-Static Shrubs, & occasionally fuse Gravel -> Fulgurite!
        CryoStaticShrubBlock.spreadOnLightning(level, hitPos.above());
        for (BlockPos check : BlockPos.betweenClosed(hitPos.offset(-2, -1, -2), hitPos.offset(2, 2, 2))) {
            BlockState st = level.getBlockState(check);
            if (st.getBlock() instanceof BiomassCapacitorBlock) {
                BiomassCapacitorBlock.chargeFromLightning(level, check, st);
            }
        }
        ddraig.net.entropica.block.entity.StormCapacitorBlockEntity.chargeNearbyCapacitorsFromLightning(level, hitPos, 3);
        Optional<Block> fulguriteOpt = BuiltInRegistries.BLOCK.getOptional(FULGURITE_BLOCK_ID);
        BlockState hitState = level.getBlockState(hitPos);
        if (level.getBiome(hitPos).is(EntropicaBiome.STORM_SWEPT_RIDGES.resourceKey())
                || ddraig.net.entropica.block.biome28.WindShearedFulguriteBlock.isConvertibleByLightning(hitState)) {
            ddraig.net.entropica.block.biome28.WindShearedFulguriteBlock.tryChargeBlockFromLightning(level, hitPos);
        } else if (fulguriteOpt.isPresent() && !hitState.is(Blocks.LIGHTNING_ROD) && level.random.nextInt(5) == 0) {
            BlockPos sidePos = hitPos.offset(level.random.nextInt(3) - 1, 0, level.random.nextInt(3) - 1);
            BlockState sideState = level.getBlockState(sidePos);
            if (sideState.is(Blocks.GRAVEL) || sideState.is(Blocks.COBBLESTONE)) {
                level.setBlock(sidePos, fulguriteOpt.get().defaultBlockState(), 3);
            }
        }

        // 3. Ground-Strike Splash Radius: zap players (and lightning-reactive peak fauna) within 5.5 blocks!
        AABB splashBox = new AABB(
                tx - radius, ty - LightningPeakStormField.GROUND_STRIKE_VERTICAL_RANGE, tz - radius,
                tx + radius, ty + LightningPeakStormField.GROUND_STRIKE_VERTICAL_RANGE, tz + radius);

        LightningBolt visualBolt = null;
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, splashBox)) {
            if (!living.isAlive() || !LightningPeakStormField.isWithinGroundStrikeZapRadius(
                    tx, ty, tz, living.getX(), living.getY(), living.getZ())) {
                continue;
            }
            if (living instanceof Player p) {
                if (p.isCreative() || p.isSpectator()) {
                    continue;
                }
                // Gale-Anchor Crampons absorb nearby lightning strikes into Speed II + Absorption II!
                if (ddraig.net.entropica.item.biome28.GaleAnchorCramponsItem.hasGaleAnchorCrampons(p)) {
                    STATIC_CHARGE_SECONDS.remove(p.getUUID());
                    ddraig.net.entropica.item.biome28.GaleAnchorCramponsItem.onAbsorbNearbyLightning(p);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            p.getX(), p.getY() + 0.4D, p.getZ(),
                            16, 0.35D, 0.30D, 0.35D, 0.08D);
                    continue;
                }
                // Storm-Ridge Lanterns ground lightning shocks within 14m; indoor Lightning Rods / Aegis Lanterns also shelter
                if (ddraig.net.entropica.block.biome28.StormRidgeLanternBlock.isWithinActiveLantern(level, p.blockPosition(), 14.0D)) {
                    STATIC_CHARGE_SECONDS.remove(p.getUUID());
                    continue;
                }
                if (!level.canSeeSky(p.blockPosition().above()) && isNearLightningRodOrAegisLantern(level, p.blockPosition(), 12)) {
                    continue;
                }
                double hDist = Math.hypot(p.getX() - tx, p.getZ() - tz);
                float zapDamage = (hDist <= 2.2D) ? 5.0F : 3.0F;
                if (ddraig.net.entropica.effect.TempestWardEffect.hasTempestWard(p)) {
                    zapDamage *= 0.5F;
                }
                STATIC_CHARGE_SECONDS.remove(p.getUUID());
                p.hurtServer(level, level.damageSources().lightningBolt(), zapDamage);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        p.getX(), p.getY() + 0.9D, p.getZ(),
                        22, 0.40D, 0.50D, 0.40D, 0.10D);
            } else {
                String typePath = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType()).getPath();
                if ("cryo_static_hedgehog".equals(typePath)
                        || "zephyr_simurgh".equals(typePath)
                        || "storm_charged_dragonfly".equals(typePath)) {
                    if (visualBolt == null) {
                        visualBolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
                        visualBolt.setPos(tx, ty, tz);
                        visualBolt.setVisualOnly(true);
                    }
                    living.thunderHit(level, visualBolt);
                }
            }
        }
    }

    public static boolean isNearLightningRodOrAegisLantern(ServerLevel level, BlockPos center, int radius) {
        Optional<Block> lanternOpt = BuiltInRegistries.BLOCK.getOptional(AEGIS_SCREE_LANTERN_ID);
        int radiusSqr = radius * radius;
        int minY = Math.max(level.getMinY(), center.getY() - 12);
        int maxY = Math.min(level.getMaxY() - 1, center.getY() + 18);
        int minChunkX = (center.getX() - radius) >> 4;
        int maxChunkX = (center.getX() + radius) >> 4;
        int minChunkZ = (center.getZ() - radius) >> 4;
        int maxChunkZ = (center.getZ() + radius) >> 4;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                int startX = Math.max(center.getX() - radius, cx << 4);
                int endX = Math.min(center.getX() + radius, (cx << 4) + 15);
                int startZ = Math.max(center.getZ() - radius, cz << 4);
                int endZ = Math.min(center.getZ() + radius, (cz << 4) + 15);

                for (int x = startX; x <= endX; x++) {
                    int dx = x - center.getX();
                    for (int z = startZ; z <= endZ; z++) {
                        int dz = z - center.getZ();
                        int horizSqr = dx * dx + dz * dz;
                        if (horizSqr > radiusSqr) {
                            continue;
                        }
                        for (int y = minY; y <= maxY; y++) {
                            int dy = y - center.getY();
                            if (horizSqr + dy * dy > radiusSqr) {
                                continue;
                            }
                            cursor.set(x, y, z);
                            BlockState state = level.getBlockState(cursor);
                            if (state.is(Blocks.LIGHTNING_ROD)
                                    || (lanternOpt.isPresent() && state.is(lanternOpt.get()))) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * {@code Necrotic Cold} environmental tick for {@code 3.25 Frost-Tomb Barrow}:
     * <ul>
     *   <li><b>Zero annoying passive player HP/freeze drain</b> (players near {@code Crypt-Siphon Lanterns}
     *       or {@code Silver-Pine Lanterns} even thaw lingering freeze buildup).</li>
     *   <li>Empowers Undead &amp; {@code Barrow Hounds} inside {@code Frost-Tomb Barrow} with {@code Strength I}
     *       + {@code Resistance I} ({@code 55t}) and suppresses daytime undead sun-fire under the overcast
     *       purple sky — unless within {@code 14} blocks of a {@code Crypt-Siphon Lantern} or {@code Silver-Pine Lantern}!</li>
     * </ul>
     */
    public static void tickFrostTombBarrowNecroticCold(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive()) {
            return;
        }
        if ((level.getGameTime() + entity.getId()) % 20L != 0L) {
            return;
        }

        ResourceKey<Biome> frostTombBarrowKey = EntropicaBiome.FROST_TOMB_BARROW.resourceKey();
        ResourceLocation cryptSiphonLanternId = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "crypt_siphon_lantern");

        boolean isTombUndeadOrHound = entity.getType().is(EntityTypeTags.UNDEAD)
                || "barrow_hound".equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath());

        if (isTombUndeadOrHound) {
            BlockPos pos = entity.blockPosition();
            if (!isNearCryptOrSilverLantern(level, pos, 14, cryptSiphonLanternId)) {
                entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 55, 0, true, false));
                entity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 55, 0, true, false));
                if (entity.isOnFire() && level.isBrightOutside() && !entity.isInLava()
                        && level.getBiome(pos).is(frostTombBarrowKey)) {
                    entity.clearFire();
                }
            }
            return;
        }

        if (entity instanceof Player player && !player.isSpectator()) {
            BlockPos playerPos = player.blockPosition();
            if (player.getTicksFrozen() > 0 && isNearCryptOrSilverLantern(level, playerPos, 14, cryptSiphonLanternId)) {
                player.setTicksFrozen(Math.max(0, player.getTicksFrozen() - 30));
            }
            AABB searchBox = player.getBoundingBox().inflate(24.0D);
            double maxDistSqr = 24.0D * 24.0D;
            for (Monster monster : level.getEntitiesOfClass(Monster.class, searchBox,
                    m -> m.isAlive() && (m.getType().is(EntityTypeTags.UNDEAD)
                            || "barrow_hound".equals(BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath())))) {
                if (monster.distanceToSqr(player) > maxDistSqr) {
                    continue;
                }
                BlockPos mPos = monster.blockPosition();
                if (!level.getBiome(mPos).is(frostTombBarrowKey)) {
                    continue;
                }
                if (isNearCryptOrSilverLantern(level, mPos, 14, cryptSiphonLanternId)) {
                    continue;
                }
                monster.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 55, 0, true, false));
                monster.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 55, 0, true, false));
                if (monster.isOnFire() && level.isBrightOutside() && !monster.isInLava()) {
                    monster.clearFire();
                }
            }
        }
    }

    public static boolean isNearCryptOrSilverLantern(ServerLevel level, BlockPos center, int radius, ResourceLocation cryptLanternId) {
        Optional<Block> cryptOpt = BuiltInRegistries.BLOCK.getOptional(cryptLanternId);
        Optional<Block> silverOpt = BuiltInRegistries.BLOCK.getOptional(SILVER_PINE_LANTERN_ID);
        if (cryptOpt.isEmpty() && silverOpt.isEmpty()) {
            return false;
        }
        int radiusSqr = radius * radius;
        int minY = Math.max(level.getMinY(), center.getY() - 10);
        int maxY = Math.min(level.getMaxY() - 1, center.getY() + 14);
        int minChunkX = (center.getX() - radius) >> 4;
        int maxChunkX = (center.getX() + radius) >> 4;
        int minChunkZ = (center.getZ() - radius) >> 4;
        int maxChunkZ = (center.getZ() + radius) >> 4;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                int startX = Math.max(center.getX() - radius, cx << 4);
                int endX = Math.min(center.getX() + radius, (cx << 4) + 15);
                int startZ = Math.max(center.getZ() - radius, cz << 4);
                int endZ = Math.min(center.getZ() + radius, (cz << 4) + 15);

                for (int x = startX; x <= endX; x++) {
                    int dx = x - center.getX();
                    for (int z = startZ; z <= endZ; z++) {
                        int dz = z - center.getZ();
                        int horizSqr = dx * dx + dz * dz;
                        if (horizSqr > radiusSqr) {
                            continue;
                        }
                        for (int y = minY; y <= maxY; y++) {
                            int dy = y - center.getY();
                            if (horizSqr + dy * dy > radiusSqr) {
                                continue;
                            }
                            cursor.set(x, y, z);
                            BlockState state = level.getBlockState(cursor);
                            if ((cryptOpt.isPresent() && state.is(cryptOpt.get()))
                                    || (silverOpt.isPresent() && state.is(silverOpt.get()))) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Biome #26 ({@code 3.26 Void-Cracked Alpine}) — Gravity Anomaly &amp; Expanding Void Fissure Rings:
     * <ul>
     *   <li>Grants {@code Jump Boost I} ({@code 65t}) inside {@code Void-Cracked Alpine} near rifts,
     *       void-stone strata, or deep fissure air columns (canonical {@code Entropica - Biomes.md} line 932!).</li>
     *   <li>When falling rapidly inside a deep fissure ({@code dy < -0.55} and open drop below) without holding
     *       Sneak, catches the explorer in a brief {@code Slow Falling} ({@code 35t}) rift updraft so plunging
     *       toward {@code Y = 0} Vault ledges or the {@code -64} breached Bedrock jaws is thrilling and controllable!</li>
     *   <li>Periodically emits expanding horizontal purple void particle rings from exposed fissure rock.</li>
     * </ul>
     */
    public static void tickVoidCrackedAlpineGravityAnomaly(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        long tick = level.getGameTime() + entity.getId();

        // Fast-fall rift updraft catch checked every 5 ticks for smooth responsiveness
        if (entity instanceof Player player && tick % 5L == 0L && !player.onGround() && !player.isShiftKeyDown()
                && player.getDeltaMovement().y < -0.52D && player.fallDistance > 6.0F) {
            BlockPos pos = player.blockPosition();
            if (level.getBiome(pos).is(EntropicaBiome.VOID_CRACKED_ALPINE.resourceKey())
                    && level.getBlockState(pos.below(3)).isAir()) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 35, 0, true, false, true));
            }
        }

        if (tick % 20L != 0L) {
            return;
        }

        BlockPos pos = entity.blockPosition();
        if (!level.getBiome(pos).is(EntropicaBiome.VOID_CRACKED_ALPINE.resourceKey())) {
            return;
        }

        // Weak-gravity anomaly: Jump Boost I throughout Void-Cracked Alpine rifts & peaks
        if (entity instanceof Player) {
            entity.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 65, 0, true, false, true));
        }

        // Expanding purple void particle rings & upward-streaming fissure outpour wisps
        if (entity instanceof Player player) {
            RandomSource rng = level.getRandom();
            int minY = level.getMinY();
            for (int p = 0; p < 4; p++) {
                int cx = pos.getX() + rng.nextInt(49) - 24;
                int cz = pos.getZ() + rng.nextInt(49) - 24;
                if (!level.hasChunk(cx >> 4, cz >> 4)) {
                    continue;
                }
                int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
                if (sy <= minY + 4 || player.getY() - sy >= 14.0D) {
                    double baseSpawnY = Math.max(minY + 2.0D, player.getY() - 10.0D + rng.nextDouble() * 14.0D);
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                            cx + 0.5D, baseSpawnY, cz + 0.5D,
                            3, 1.4D, 2.2D, 1.4D, 0.08D);
                    level.sendParticles(ParticleTypes.WITCH,
                            cx + 0.5D, baseSpawnY + 2.0D, cz + 0.5D,
                            2, 1.6D, 1.5D, 1.6D, 0.04D);
                }
            }

            if (tick % 40L == 0L) {
                int rx = pos.getX() + rng.nextInt(17) - 8;
                int rz = pos.getZ() + rng.nextInt(17) - 8;
                if (level.hasChunk(rx >> 4, rz >> 4)) {
                    double ringY = Math.max(minY + 1.5D, player.getY() - 2.0D + rng.nextDouble() * 4.0D);
                    BlockPos probe = BlockPos.containing(rx + 0.5D, ringY, rz + 0.5D);
                    if (level.getBlockState(probe).isAir()) {
                        double radius = 1.8D + rng.nextDouble() * 1.6D;
                        for (int i = 0; i < 12; i++) {
                            double ang = (Math.PI * 2.0D * i) / 12.0D;
                            double cx = rx + 0.5D + Math.cos(ang) * radius;
                            double cz = rz + 0.5D + Math.sin(ang) * radius;
                            level.sendParticles(ParticleTypes.REVERSE_PORTAL, cx, ringY, cz, 0,
                                    Math.cos(ang) * 0.08D, 0.06D, Math.sin(ang) * 0.08D, 0.05D);
                            level.sendParticles(ParticleTypes.PORTAL, cx, ringY, cz, 1, 0.08D, 0.03D, 0.08D, 0.03D);
                        }
                    }
                }
            }
        }
    }

    /**
     * Biome #27 (3.27 Luminous Crags) — Mountain Vitae Sanctuary Warmth:
     * Gently thaws {@code ticksFrozen} for living beings in Luminous Crags (instantly in warm
     * steaming mountain spring pools or on Aureate Calcite / Vitae Spring Stone) and grants
     * brief Regeneration I when bathing in high-altitude Vitae spring pools.
     */
    public static void tickLuminousCragsSanctuary(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        long tick = level.getGameTime() + entity.getId();
        if (tick % 20L != 0L) {
            return;
        }
        BlockPos pos = entity.blockPosition();
        if (!level.getBiome(pos).is(EntropicaBiome.LUMINOUS_CRAGS.resourceKey())) {
            return;
        }

        if (entity.getTicksFrozen() > 0) {
            if (entity.isInWater()) {
                entity.setTicksFrozen(0);
            } else {
                entity.setTicksFrozen(Math.max(0, entity.getTicksFrozen() - 35));
            }
        }

        if (entity instanceof Player player && player.isInWater() && !player.hasEffect(MobEffects.REGENERATION)) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false, true));
        }
    }

    /**
     * Biome #47 ({@code 4.47 Amber Glade}) — Warm Unfrozen Amber Springs:
     * Resting in the clear warm spring pools of Amber Glade clears {@code ticksFrozen} and provides
     * gentle slow health regeneration ({@link MobEffects#REGENERATION} I).
     */
    public static void tickAmberGladeWarmSprings(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        long tick = level.getGameTime() + entity.getId();
        if (tick % 20L != 0L) {
            return;
        }
        BlockPos pos = entity.blockPosition();
        if (!level.getBiome(pos).is(EntropicaBiome.AMBER_GLADE.resourceKey())) {
            return;
        }
        if (entity.getTicksFrozen() > 0) {
            if (entity.isInWater()) {
                entity.setTicksFrozen(0);
            } else {
                entity.setTicksFrozen(Math.max(0, entity.getTicksFrozen() - 30));
            }
        }
        if (entity.isInWater() && !entity.hasEffect(MobEffects.REGENERATION)) {
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
        }
    }

    /**
     * Biome #28 ({@code 3.28 Storm-Swept Ridges}) — Synchronized Storm-Cloud Lightning Strikes &amp; High-Altitude Gale Push:
     * <ul>
     *   <li>Dispatches synchronized 3D volumetric storm-cloud ground strikes that charge struck ridge ice and
     *       Fulgurite into glowing {@code Charged Fulgurite} ({@code Redstone 8}).</li>
     *   <li>Applies a brisk lateral gale gust on exposed high ridges ({@code Y >= 120}, open sky), calmed within
     *       {@code 14m} of {@code Storm-Ridge Lanterns} and negated by {@code Gale-Anchor Crampons},
     *       {@code Tempest Ward}, or sneaking.</li>
     * </ul>
     */
    public static void tickStormSweptRidgesGaleAndStrikes(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        if (entity instanceof Player player) {
            tickSynchronizedPeakGroundStrikes(level, player);
        }

        long tick = level.getGameTime() + entity.getId();
        if (tick % 10L != 0L) {
            return;
        }
        BlockPos pos = entity.blockPosition();
        if (!level.getBiome(pos).is(EntropicaBiome.STORM_SWEPT_RIDGES.resourceKey())) {
            return;
        }

        if (entity instanceof Player player) {
            if (player.isCreative() || player.getAbilities().flying || player.isShiftKeyDown()) {
                return;
            }
            if (ddraig.net.entropica.item.biome28.GaleAnchorCramponsItem.hasGaleAnchorCrampons(player)
                    || ddraig.net.entropica.effect.TempestWardEffect.hasTempestWard(player)
                    || ddraig.net.entropica.block.biome28.StormRidgeLanternBlock.isWithinActiveLantern(level, pos, 14.0D)) {
                return;
            }
            if (pos.getY() >= 120 && level.canSeeSky(pos.above())) {
                double gustStrength = level.isThundering() ? 0.055D : 0.036D;
                var dm = player.getDeltaMovement();
                player.setDeltaMovement(dm.x + gustStrength * 0.894D, dm.y, dm.z + gustStrength * 0.447D);
                player.hurtMarked = true;
                if (tick % 20L == 0L) {
                    level.sendParticles(ParticleTypes.CLOUD,
                            player.getX() - 1.5D, player.getY() + 0.8D, player.getZ() - 0.7D,
                            2, 0.6D, 0.3D, 0.6D, 0.06D);
                }
            }
        }
    }

    /**
     * Returns {@code true} if {@code eyePos} is sheltered from peak glare by solid sky cover,
     * overhead {@code Silver-Pine} / {@code Spruce} conifer canopy leaves (within {@code 14} blocks),
     * or an overhead {@code entropica:mirage_glass} skylight (within {@code 12} blocks).
     */
    public static boolean isUnderMiragePeaksGlareShade(ServerLevel level, BlockPos eyePos) {
        if (level == null || eyePos == null) {
            return false;
        }
        if (!level.canSeeSky(eyePos)) {
            return true;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = 1; dy <= 14; dy++) {
            cursor.set(eyePos.getX(), eyePos.getY() + dy, eyePos.getZ());
            BlockState above = level.getBlockState(cursor);
            if (above.isAir()) {
                continue;
            }
            if (above.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock) {
                return true;
            }
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(above.getBlock());
            if (key != null) {
                String path = key.getPath();
                if (dy <= 12 && path.startsWith("mirage_glass")) {
                    return true;
                }
                if (path.endsWith("_leaves")) {
                    return true;
                }
            }
            if (!above.propagatesSkylightDown()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Biome #30 ({@code 3.30 Mirage Peaks}) cold temperature-inversion &amp; high-altitude silica glare:
     * <ul>
     *   <li>Stepping beneath {@code Silver-Pine} / {@code Spruce} tree canopy shade, cliff overhangs,
     *       or overhead {@code entropica:mirage_glass} skylights immediately clears active {@code Double Vision}
     *       (no outdoor lanterns needed!).</li>
     *   <li>Above the conifer treeline ({@code Y >= 138}) in bright open daylight ({@code skyLight >= 13}),
     *       unprotected players catch {@code 7s} ({@code 140t}) of {@code entropica:double_vision} ({@code 0} HP drain).</li>
     * </ul>
     */
    public static void tickMiragePeaksAlpineGlare(ServerLevel level, LivingEntity entity) {
        if (level == null || !(entity instanceof Player player) || !player.isAlive()
                || player.isCreative() || player.isSpectator()) {
            return;
        }
        long tick = level.getGameTime() + player.getId();
        if (tick % 20L != 0L) {
            return;
        }

        BlockPos eyePos = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
        boolean hasGogglesOrSight = EntropicaBiomeEnvironmentHandler.isWearingMirageVeilGoggles(player)
                || ddraig.net.entropica.effect.PolarizedSightEffect.hasPolarizedSight(player);
        boolean inShade = isUnderMiragePeaksGlareShade(level, eyePos)
                || EntropicaBiomeEnvironmentHandler.isNearMiragePrismLantern(level, eyePos, 10);

        if (hasGogglesOrSight || inShade) {
            ddraig.net.entropica.effect.DoubleVisionEffect.removeDoubleVision(player);
            return;
        }

        if (tick % 160L != 0L) {
            return;
        }
        if (player.getY() < 138.0D || !level.isBrightOutside() || level.isRaining() || level.isThundering()) {
            return;
        }
        long dayTime = level.getDayTime() % 24000L;
        if (dayTime < 800L || dayTime > 11400L) {
            return;
        }
        if (level.getBrightness(net.minecraft.world.level.LightLayer.SKY, eyePos) < 13) {
            return;
        }

        Optional<MobEffect> doubleVisionOpt = BuiltInRegistries.MOB_EFFECT.getOptional(DOUBLE_VISION_ID);
        if (doubleVisionOpt.isPresent()) {
            Holder<MobEffect> dvHolder = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(doubleVisionOpt.get());
            player.addEffect(new MobEffectInstance(dvHolder, 140, 0, true, false, true));
        }
    }

    /**
     * Biome #35 ({@code 3.35 Aura Alpine}) — Zephyr Peaks Weak Gravity &amp; High-Elevation Thin Air:
     * <ul>
     *   <li><b>Zephyr Peaks ({@code Y >= 145})</b>: Buoyant Aura updrafts grant {@code Jump Boost I} ({@code 65t})
     *       and emit subtle horizontal wind-ring cloud swirls around peak crests.</li>
     *   <li><b>High-Elevation Thin Air ({@code Y >= 168})</b>: Sky-exposed climbers experience mild {@code Slowness I}
     *       ({@code 65t}, {@code 0} HP drain) unless sheltered indoors, within {@code 18} blocks of a
     *       {@code Wind-Baffle Lantern} or {@code Aegis Scree Lantern}, wearing mountaineer boots/gear,
     *       or protected by {@code Aura Crest}, {@code Zephyr Weight}, or {@code Bastion Poise}.</li>
     * </ul>
     */
    public static void tickAuraAlpineZephyrPeaksAndThinAir(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        long tick = level.getGameTime() + entity.getId();
        if (tick % 20L != 0L) {
            return;
        }
        if (entity.getY() < EntropicaBiomeEnvironmentHandler.AURA_ALPINE_ZEPHYR_PEAK_MIN_Y) {
            return;
        }
        BlockPos pos = entity.blockPosition();
        if (!level.getBiome(pos).is(EntropicaBiome.AURA_ALPINE.resourceKey())) {
            return;
        }

        // 1. Zephyr Peaks (Y >= 145): buoyant low-gravity Jump Boost I
        if (entity instanceof Player player) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 65, 0, true, false, true));

            if (tick % 40L == 0L) {
                double ringY = player.getY() + 0.9D;
                double radius = 2.4D;
                int step = (int) ((level.getGameTime() / 20L) & 7L);
                for (int i = 0; i < 6; i++) {
                    double ang = ((Math.PI * 2.0D) * i) / 6.0D + step * 0.35D;
                    double rx = player.getX() + Math.cos(ang) * radius;
                    double rz = player.getZ() + Math.sin(ang) * radius;
                    level.sendParticles(ParticleTypes.CLOUD, rx, ringY, rz, 0,
                            -Math.sin(ang) * 0.08D, 0.005D, Math.cos(ang) * 0.08D, 1.0D);
                }
            }

            if (player.isCreative()) {
                return;
            }

            // 2. Mild Y >= 168 high-elevation thin-air Slowness I (warded by shelter, lanterns, gear, or Aura/Aegis buffs)
            if (player.getY() >= EntropicaBiomeEnvironmentHandler.AURA_ALPINE_THIN_AIR_MIN_Y) {
                if (!isWardedAgainstAuraAlpineThinAir(level, player, pos)) {
                    player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 65, 0, true, false, true));
                }
            }
        }
    }

    public static boolean isWardedAgainstAuraAlpineThinAir(ServerLevel level, LivingEntity entity, BlockPos pos) {
        if (!level.canSeeSky(pos) || !level.canSeeSky(pos.above())) {
            return true;
        }
        if (hasRegisteredEffect(entity, AURA_CREST_ID)
                || hasRegisteredEffect(entity, ZEPHYR_WEIGHT_ID)
                || hasRegisteredEffect(entity, BASTION_POISE_ID)) {
            return true;
        }
        if (entity instanceof Player p && ddraig.net.entropica.item.biome28.GaleAnchorCramponsItem.hasGaleAnchorCrampons(p)) {
            return true;
        }
        if (matchesItemSlot(entity, EquipmentSlot.FEET, CLOUD_STEP_CRAMPONS_ID)
                || CryoInsulatedArmorItem.hasAnyCryoInsulation(entity)
                || matchesItemSlot(entity, EquipmentSlot.FEET, CRYO_BOOTS_ID)) {
            return true;
        }
        ItemStack feet = entity.getItemBySlot(EquipmentSlot.FEET);
        if (!feet.isEmpty()) {
            String feetPath = BuiltInRegistries.ITEM.getKey(feet.getItem()).getPath();
            if ("star_strider_boots".equals(feetPath)
                    || "resin_tread_ranger_boots".equals(feetPath)
                    || "mirage_step_ranger_boots".equals(feetPath)) {
                return true;
            }
        }
        if (WindBaffleLanternBlock.isNearWindBaffleLantern(level, pos, 18)
                || isNearWindBaffleLantern(level, pos, 18)
                || isNearLightningRodOrAegisLantern(level, pos, 18)) {
            return true;
        }
        return false;
    }

    /**
     * Biome #36 (3.36 Cold Abyssal Chasm) Heavy-Water Pressure Flow:
     * Swimming in deep chasm water applies mild Heavy-Water pressure ({@code Slowness I} + gentle
     * downward pull) unless warded by {@code Abyssal Ballast-Greaves}, {@code Hadal Buoyancy},
     * {@code Conduit Power}, {@code Water Breathing}, or high {@code water_movement_efficiency}.
     */
    public static void tickColdAbyssalChasmHeavyWater(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        if (entity instanceof Player p && p.isCreative()) {
            return;
        }
        if (!(entity instanceof Player) && (entity instanceof GrotEntity
                || entity instanceof CryoStalkerEntity
                || entity instanceof WaterAnimal
                || entity.getType().is(EntityTypeTags.AQUATIC)
                || entity.getType().is(EntityTypeTags.CAN_BREATHE_UNDER_WATER)
                || entity.getType().is(EntityTypeTags.UNDEAD))) {
            return;
        }
        if (!entity.isInWater()) {
            return;
        }
        BlockPos pos = entity.blockPosition();
        if (!level.getBiome(pos).is(EntropicaBiome.COLD_ABYSSAL_CHASM.resourceKey())) {
            return;
        }
        if (isWardedAgainstHeavyWater(entity)) {
            return;
        }
        long tick = level.getGameTime() + entity.getId();
        if (tick % 20L == 0L) {
            entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 55, 0, true, false, true));
        }
        if (entity.isUnderWater()) {
            net.minecraft.world.phys.Vec3 dm = entity.getDeltaMovement();
            if (dm.y > -0.06D) {
                entity.setDeltaMovement(dm.x * 0.94D, dm.y - 0.012D, dm.z * 0.94D);
            }
        }
    }

    public static boolean isWardedAgainstHeavyWater(LivingEntity entity) {
        if (entity == null) {
            return true;
        }
        if (ddraig.net.entropica.item.biome36.AbyssalBallastBootsItem.hasAbyssalBallastBoots(entity)
                || ddraig.net.entropica.effect.HadalBuoyancyEffect.hasHadalBuoyancy(entity)
                || entity.hasEffect(MobEffects.CONDUIT_POWER)
                || entity.hasEffect(MobEffects.WATER_BREATHING)) {
            return true;
        }
        var waterEffHolder = BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.withDefaultNamespace("water_movement_efficiency"));
        if (waterEffHolder.isPresent() && entity.getAttributeValue(waterEffHolder.get()) >= 0.45D) {
            return true;
        }
        return false;
    }

    /**
     * Biome #37 (4.37 Mossy Meadow) Sunlit Vitae Sanctuary:
     * Zero passive hazards! Standing on sunlit {@code vitae_moss} or {@code overgrown_stone}
     * accelerates natural recovery from {@code Poison} and {@code Wither}.
     */
    public static void tickMossyMeadowSunlitSanctuary(ServerLevel level, LivingEntity entity) {
        if (level == null || !(entity instanceof Player player) || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if ((level.getGameTime() + player.getId()) % 40L != 0L) {
            return;
        }
        if (!level.isBrightOutside() || !level.canSeeSky(player.blockPosition())) {
            return;
        }
        BlockState below = level.getBlockState(player.getOnPos());
        String belowPath = BuiltInRegistries.BLOCK.getKey(below.getBlock()).getPath();
        if (!"vitae_moss".equals(belowPath) && !"overgrown_stone".equals(belowPath)) {
            return;
        }
        for (var negEffect : java.util.List.of(MobEffects.POISON, MobEffects.WITHER)) {
            MobEffectInstance inst = player.getEffect(negEffect);
            if (inst != null && inst.getDuration() > 0) {
                player.removeEffect(negEffect);
                int reduced = inst.getDuration() - 40;
                if (reduced > 0) {
                    player.addEffect(new MobEffectInstance(negEffect, reduced, inst.getAmplifier(),
                            inst.isAmbient(), inst.isVisible(), inst.showIcon()));
                }
            }
        }
    }

    /**
     * Biome #38 (4.38 Whispering Grove) Hushed Woodland &amp; Nighttime Pool Undertow:
     * Zero land hazards! Diving in deep shaded grove pools at night applies mild Undertow chill
     * ({@code Slowness I}) unless warded by {@code Whispering Hush}, {@code Abyssal Ballast-Greaves},
     * {@code Hadal Buoyancy}, {@code Conduit Power}, {@code Water Breathing}, or {@code Depth Strider}.
     */
    public static void tickWhisperingGroveHushAndPools(ServerLevel level, LivingEntity entity) {
        if (level == null || !(entity instanceof Player player) || !player.isAlive() || player.isCreative() || player.isSpectator()) {
            return;
        }
        if ((level.getGameTime() + player.getId()) % 20L != 0L) {
            return;
        }
        if (!player.isInWater() || !player.isUnderWater() || level.isBrightOutside()) {
            return;
        }
        if (!level.getBiome(player.blockPosition()).is(EntropicaBiome.WHISPERING_GROVE.resourceKey())) {
            return;
        }
        if (ddraig.net.entropica.effect.WhisperingHushEffect.hasWhisperingHush(player) || isWardedAgainstHeavyWater(player)) {
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 0, true, false, true));
    }

    /**
     * Biome #39 ({@code 4.39 Static Steppe}) Hyper-Active Steppe Skybolts &amp; Static Buildup:
     * <ul>
     *   <li>Reuses metal-armor Static Charge buildup ({@link #tickStaticIcePlainsHazard}) countered by
     *       {@code entropica:grounding_coil}, {@code entropica:static_conductive_mat}, insulated boots,
     *       or standing still ({@code 0} ampoule / {@code 0} tuning-rod bloat).</li>
     *   <li>Evaluates synchronized {@code 48x48} sector ground strikes at {@code ~4x-6x} higher cadence
     *       than {@code 3.24 Lightning Peak} ({@code hyperActiveSteppe = true}, {@code 100%} ground-cycle pass),
     *       plus spawns frequent live {@link LightningBolt} skybolts across open steppe plains ({@code 16..42}m
     *       from players) that fuse {@code magnetic_iron_sand}, {@code sand}, {@code gravel}, and {@code stone}
     *       into {@code fulgurite_gravel_glass} and {@code shattered_fulgurite}!</li>
     * </ul>
     */
    public static void tickStaticSteppeHyperLightning(ServerLevel level, LivingEntity entity) {
        if (level == null || !(entity instanceof Player player) || !player.isAlive() || player.isSpectator()) {
            return;
        }
        tickStaticIcePlainsHazard(level, player);

        // 1. Every tick: evaluate synchronized hyper-active 48x48 steppe storm sector strikes!
        long gameTime = level.getGameTime();
        boolean thundering = level.isThundering();
        int pSecX = Math.floorDiv(player.getBlockX(), LightningPeakStormField.STORM_SECTOR_SIZE);
        int pSecZ = Math.floorDiv(player.getBlockZ(), LightningPeakStormField.STORM_SECTOR_SIZE);

        if (DISPATCHED_SECTOR_STRIKE_TICKS.size() > 256) {
            DISPATCHED_SECTOR_STRIKE_TICKS.clear();
        }

        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                int secX = pSecX + dx;
                int secZ = pSecZ + dz;
                long period = LightningPeakStormField.getSectorPeriodTicks(secX, secZ, thundering, true);
                long phase = LightningPeakStormField.getSectorPhaseTicks(secX, secZ, period);
                long shifted = gameTime + phase;
                if (Math.floorMod(shifted, period) != LightningPeakStormField.RETURN_STROKE_IMPACT_TICK) {
                    continue;
                }
                long strikeIdx = Math.floorDiv(shifted, period);
                long sectorKey = (((long) secX) << 32) ^ (secZ & 0xFFFFFFFFL);
                Long prevTick = DISPATCHED_SECTOR_STRIKE_TICKS.put(sectorKey, gameTime);
                if (prevTick != null && prevTick == gameTime) {
                    continue;
                }
                BlockPos hitPos = LightningPeakStormField.findSectorGroundTarget(level, secX, secZ, strikeIdx, level.players());
                if (hitPos != null) {
                    applyGroundStrikeImpactAndZapRadius(level, hitPos);
                    fuseSteppeSurfaceIntoFulgurite(level, hitPos);
                }
            }
        }

        // 2. Frequent open-prairie skybolt strikes (every ~4-8s on average — vastly more active than Static/Lightning Peaks!)
        if ((gameTime + player.getId()) % 20L == 0L && level.random.nextInt(thundering ? 3 : 6) == 0) {
            RandomSource random = level.random;
            double angle = random.nextDouble() * (Math.PI * 2.0D);
            double dist = 16.0D + random.nextDouble() * 26.0D;
            int sx = player.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
            int sz = player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
            if (!level.hasChunk(sx >> 4, sz >> 4)) {
                return;
            }
            int strikeY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, sx, sz);
            BlockPos strikePos = new BlockPos(sx, strikeY, sz);
            if (level.getBiome(strikePos).is(EntropicaBiome.STATIC_STEPPE.resourceKey())) {
                LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
                bolt.setPos(strikePos.getX() + 0.5D, strikePos.getY(), strikePos.getZ() + 0.5D);
                bolt.setVisualOnly(false);
                level.addFreshEntity(bolt);
                fuseSteppeSurfaceIntoFulgurite(level, strikePos.below());
            }
        }
    }

    public static int fuseSteppeSurfaceIntoFulgurite(ServerLevel level, BlockPos impactCenter) {
        if (level == null || impactCenter == null) {
            return 0;
        }
        ResourceLocation gravelGlassId = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_gravel_glass");
        ResourceLocation shatteredId = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "shattered_fulgurite");
        ResourceLocation ironSandId = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "magnetic_iron_sand");

        Optional<Block> gravelGlassOpt = BuiltInRegistries.BLOCK.getOptional(gravelGlassId);
        Optional<Block> shatteredOpt = BuiltInRegistries.BLOCK.getOptional(shatteredId);
        if (gravelGlassOpt.isEmpty() && shatteredOpt.isEmpty()) {
            return 0;
        }

        int converted = 0;
        int target = 1 + level.random.nextInt(3);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < 12 && converted < target; attempt++) {
            int ox = (attempt == 0) ? 0 : (level.random.nextInt(3) - 1);
            int oz = (attempt == 0) ? 0 : (level.random.nextInt(3) - 1);
            cursor.set(impactCenter.getX() + ox, impactCenter.getY(), impactCenter.getZ() + oz);
            if (!level.isLoaded(cursor)) {
                continue;
            }
            BlockState st = level.getBlockState(cursor);
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(st.getBlock());
            if (gravelGlassOpt.isPresent()
                    && (st.is(Blocks.GRAVEL) || st.is(Blocks.SAND) || ironSandId.equals(key))) {
                level.setBlock(cursor, gravelGlassOpt.get().defaultBlockState(), 3);
                converted++;
            } else if (shatteredOpt.isPresent()
                    && (st.is(Blocks.STONE) || st.is(Blocks.COARSE_DIRT) || FULGURITE_BLOCK_ID.equals(key))) {
                level.setBlock(cursor, shatteredOpt.get().defaultBlockState(), 3);
                converted++;
            }
        }
        return converted;
    }

    private static final Map<UUID, Long> HURRICANE_TRAP_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_PLAYER_DIRECT_SKYBOLT_TICK = new ConcurrentHashMap<>();

    /**
     * Biome #44 ({@code 4.44 Storm-Swept Plains}) — Relentless Supercell Thunderheads, Cranked-Up Skybolts,
     * Storm Capacitor Charging &amp; Structure 11 {@code Zephyr Gale Obelisk} Hurricane Blowout Trap:
     * <ul>
     *   <li><b>Hurricane Blowout Trap</b>: Stepping onto a Gold Pressure Plate ({@code Heavy Weighted Pressure Plate})
     *       mounted over {@code Polished Andesite}, {@code Stone Bricks}, or {@code Wind-Sheared Fulgurite} blasts
     *       the intruder horizontally outward ({@code 1.65D}) away from the central {@code Zephyr Updraft Grate} shaft!</li>
     *   <li><b>Synchronized Supercell {@code 48x48} Sector Ground Strikes</b>: Evaluates {@code supercellPlains = true}
     *       ({@code 14..25t} in thunder, {@code 20..31t} otherwise — {@code ~8x} faster than {@code Lightning Peak}!)
     *       with {@code 100%} ground-cycle eligibility, charging nearby {@code Storm Capacitor} blocks and carried
     *       {@code Storm Capacitor} items while vitrifying gravel scars.</li>
     *   <li><b>Frequent Live {@link LightningBolt} Skybolts</b>: Fires real world lightning bolts roughly every
     *       {@code 1.0..2.5s} across open prairie around explorers (preferentially snapping to {@code Lightning Rods}
     *       and placed {@code Storm Capacitors}, or occasionally striking an ungrounded outdoor explorer carrying
     *       a {@code Storm Capacitor} to trigger its {@code +100} Storm Materia surge &amp; {@code 50%} damage ward!).</li>
     * </ul>
     */
    public static void tickStormSweptPlainsSupercell(ServerLevel level, LivingEntity entity) {
        if (level == null || entity == null || !entity.isAlive() || entity.isSpectator()) {
            return;
        }
        long gameTime = level.getGameTime();

        // 1. Structure 11 (Zephyr Gale Obelisk) Gold Pressure Plate Hurricane Blowout Trap
        if ((gameTime + entity.getId()) % 2L == 0L) {
            triggerHurricaneBlowoutTrapIfStepped(level, entity, gameTime);
        }

        if (!(entity instanceof Player player)) {
            return;
        }

        // 2. Every tick: evaluate synchronized supercell 48x48 sector ground strikes (~8x faster than Lightning Peak!)
        boolean thundering = level.isThundering();
        boolean raining = level.isRaining();
        int pSecX = Math.floorDiv(player.getBlockX(), LightningPeakStormField.STORM_SECTOR_SIZE);
        int pSecZ = Math.floorDiv(player.getBlockZ(), LightningPeakStormField.STORM_SECTOR_SIZE);

        if (DISPATCHED_SECTOR_STRIKE_TICKS.size() > 256) {
            DISPATCHED_SECTOR_STRIKE_TICKS.clear();
        }

        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                int secX = pSecX + dx;
                int secZ = pSecZ + dz;
                long period = LightningPeakStormField.getSectorPeriodTicks(secX, secZ, thundering, false, true);
                long phase = LightningPeakStormField.getSectorPhaseTicks(secX, secZ, period);
                long shifted = gameTime + phase;
                if (Math.floorMod(shifted, period) != LightningPeakStormField.RETURN_STROKE_IMPACT_TICK) {
                    continue;
                }
                long strikeIdx = Math.floorDiv(shifted, period);
                long sectorKey = (((long) secX) << 32) ^ (secZ & 0xFFFFFFFFL) ^ 0x4400000000000000L;
                Long prevTick = DISPATCHED_SECTOR_STRIKE_TICKS.put(sectorKey, gameTime);
                if (prevTick != null && prevTick == gameTime) {
                    continue;
                }
                BlockPos hitPos = LightningPeakStormField.findSectorGroundTarget(level, secX, secZ, strikeIdx, level.players());
                if (hitPos != null) {
                    applyGroundStrikeImpactAndZapRadius(level, hitPos);
                    fuseStormPlainsSurfaceIntoFulgurite(level, hitPos);
                }
            }
        }

        // 3. Cranked-up live LightningBolt skybolts across Storm-Swept Plains!
        long cadence = thundering ? 10L : (raining ? 14L : 20L);
        int chanceDenom = thundering ? 2 : (raining ? 2 : 3);
        if ((gameTime + player.getId()) % cadence == 0L && level.random.nextInt(chanceDenom) == 0) {
            RandomSource random = level.random;

            // 20% chance to strike an ungrounded outdoor survival player carrying a Storm Capacitor (or metal armor)
            // so players can actively harvest direct lightning strikes into carried Storm Capacitors!
            boolean canTargetPlayer = !player.isCreative()
                    && !player.isShiftKeyDown()
                    && level.canSeeSky(player.blockPosition().above())
                    && level.getBiome(player.blockPosition()).is(EntropicaBiome.STORM_SWEPT_PLAINS.resourceKey())
                    && (LightningPeakStormField.isCarryingStormCapacitor(player)
                            || LightningPeakStormField.isWearingConductiveArmorWithoutCoil(player))
                    && !isNearLightningRodOrStormCapacitor(level, player.blockPosition(), 14)
                    && (gameTime - LAST_PLAYER_DIRECT_SKYBOLT_TICK.getOrDefault(player.getUUID(), -999L)) >= 160L;

            BlockPos strikePos = null;
            if (canTargetPlayer && random.nextInt(5) == 0) {
                LAST_PLAYER_DIRECT_SKYBOLT_TICK.put(player.getUUID(), gameTime);
                strikePos = player.blockPosition();
            } else {
                double angle = random.nextDouble() * (Math.PI * 2.0D);
                double dist = 10.0D + random.nextDouble() * 32.0D;
                int sx = player.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
                int sz = player.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
                if (!level.hasChunk(sx >> 4, sz >> 4)) {
                    return;
                }
                int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING, sx, sz);
                BlockPos candidate = new BlockPos(sx, sy, sz);
                if (level.getBiome(candidate).is(EntropicaBiome.STORM_SWEPT_PLAINS.resourceKey())) {
                    BlockPos attractor = findNearbyRodOrCapacitor(level, candidate, 12);
                    strikePos = (attractor != null) ? attractor.above() : candidate;
                }
            }

            if (strikePos != null) {
                LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
                bolt.setPos(strikePos.getX() + 0.5D, strikePos.getY(), strikePos.getZ() + 0.5D);
                bolt.setVisualOnly(false);
                level.addFreshEntity(bolt);
                fuseStormPlainsSurfaceIntoFulgurite(level, strikePos.below());
            }
        }
    }

    public static boolean triggerHurricaneBlowoutTrapIfStepped(ServerLevel level, LivingEntity entity, long gameTime) {
        if (entity instanceof Player p && (p.isSpectator() || p.getAbilities().flying)) {
            return false;
        }
        BlockPos feetPos = entity.blockPosition();
        BlockState atFeet = level.getBlockState(feetPos);
        if (!atFeet.is(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE)) {
            return false;
        }
        BlockState underPlate = level.getBlockState(feetPos.below());
        String underPath = BuiltInRegistries.BLOCK.getKey(underPlate.getBlock()).getPath();
        boolean obeliskMasonry = underPlate.is(Blocks.POLISHED_ANDESITE)
                || underPlate.is(Blocks.STONE_BRICKS)
                || underPlate.is(Blocks.CHISELED_STONE_BRICKS)
                || "wind_sheared_fulgurite".equals(underPath)
                || "fulgurite_block".equals(underPath);
        if (!obeliskMasonry) {
            return false;
        }
        Long cooldownUntil = HURRICANE_TRAP_COOLDOWN_UNTIL.get(entity.getUUID());
        if (cooldownUntil != null && gameTime < cooldownUntil) {
            return false;
        }
        if (HURRICANE_TRAP_COOLDOWN_UNTIL.size() > 256) {
            HURRICANE_TRAP_COOLDOWN_UNTIL.clear();
        }
        HURRICANE_TRAP_COOLDOWN_UNTIL.put(entity.getUUID(), gameTime + 18L);

        // Push horizontally outward away from the nearest Zephyr Updraft Grate shaft (or backward along look vector)
        double pushDx = -entity.getLookAngle().x;
        double pushDz = -entity.getLookAngle().z;
        ResourceLocation grateId = ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "zephyr_updraft_grate");
        Optional<Block> grateOpt = BuiltInRegistries.BLOCK.getOptional(grateId);
        if (grateOpt.isPresent()) {
            Block grate = grateOpt.get();
            double sumX = 0.0D, sumZ = 0.0D;
            int hits = 0;
            for (BlockPos scan : BlockPos.betweenClosed(feetPos.offset(-5, -2, -5), feetPos.offset(5, 1, 5))) {
                if (level.getBlockState(scan).is(grate)) {
                    sumX += scan.getX() + 0.5D;
                    sumZ += scan.getZ() + 0.5D;
                    hits++;
                }
            }
            if (hits > 0) {
                pushDx = entity.getX() - (sumX / hits);
                pushDz = entity.getZ() - (sumZ / hits);
            }
        }
        double norm = Math.hypot(pushDx, pushDz);
        if (norm < 1.0E-3D) {
            pushDx = 1.0D;
            pushDz = 0.0D;
        } else {
            pushDx /= norm;
            pushDz /= norm;
        }

        entity.setDeltaMovement(pushDx * 1.65D, 0.44D, pushDz * 1.65D);
        entity.hurtMarked = true;
        entity.fallDistance = 0.0F;
        level.playSound(null, feetPos, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.BLOCKS, 1.05F, 1.05F);
        level.sendParticles(ParticleTypes.GUST_EMITTER_SMALL,
                feetPos.getX() + 0.5D, feetPos.getY() + 0.5D, feetPos.getZ() + 0.5D,
                2, 0.25D, 0.15D, 0.25D, 0.02D);
        level.sendParticles(ParticleTypes.CLOUD,
                feetPos.getX() + 0.5D, feetPos.getY() + 0.6D, feetPos.getZ() + 0.5D,
                14, 0.45D, 0.25D, 0.45D, 0.14D);
        return true;
    }

    private static boolean isNearLightningRodOrStormCapacitor(ServerLevel level, BlockPos center, int radius) {
        return findNearbyRodOrCapacitor(level, center, radius) != null;
    }

    private static BlockPos findNearbyRodOrCapacitor(ServerLevel level, BlockPos center, int radius) {
        Optional<Block> capOpt = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "storm_capacitor"));
        int r2 = radius * radius;
        int minY = Math.max(level.getMinY(), center.getY() - 8);
        int maxY = Math.min(level.getMaxY() - 1, center.getY() + 20);
        BlockPos best = null;
        int bestY = Integer.MIN_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            int cx = center.getX() + dx;
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > r2) {
                    continue;
                }
                int cz = center.getZ() + dz;
                if (!level.hasChunk(cx >> 4, cz >> 4)) {
                    continue;
                }
                for (int y = maxY; y >= minY; y--) {
                    cursor.set(cx, y, cz);
                    BlockState st = level.getBlockState(cursor);
                    if (st.is(Blocks.LIGHTNING_ROD) || (capOpt.isPresent() && st.is(capOpt.get()))) {
                        if (y > bestY) {
                            bestY = y;
                            best = cursor.immutable();
                        }
                        break;
                    }
                }
            }
        }
        return best;
    }

    public static int fuseStormPlainsSurfaceIntoFulgurite(ServerLevel level, BlockPos impactCenter) {
        if (level == null || impactCenter == null) {
            return 0;
        }
        Optional<Block> gravelGlassOpt = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "fulgurite_gravel_glass"));
        Optional<Block> chargedOpt = BuiltInRegistries.BLOCK.getOptional(
                ResourceLocation.fromNamespaceAndPath(Entropica.MODID, "charged_fulgurite"));
        if (gravelGlassOpt.isEmpty() && chargedOpt.isEmpty()) {
            return 0;
        }

        int converted = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < 6 && converted < 2; attempt++) {
            int ox = (attempt == 0) ? 0 : (level.random.nextInt(3) - 1);
            int oz = (attempt == 0) ? 0 : (level.random.nextInt(3) - 1);
            cursor.set(impactCenter.getX() + ox, impactCenter.getY(), impactCenter.getZ() + oz);
            if (!level.isLoaded(cursor)) {
                continue;
            }
            BlockState st = level.getBlockState(cursor);
            String path = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
            if (gravelGlassOpt.isPresent() && (st.is(Blocks.GRAVEL) || st.is(Blocks.SAND))) {
                level.setBlock(cursor, gravelGlassOpt.get().defaultBlockState(), 3);
                converted++;
            } else if (chargedOpt.isPresent()
                    && ("wind_sheared_fulgurite".equals(path) || "fulgurite_block".equals(path))) {
                level.setBlock(cursor, chargedOpt.get().defaultBlockState(), 3);
                converted++;
            }
        }
        return converted;
    }
}
