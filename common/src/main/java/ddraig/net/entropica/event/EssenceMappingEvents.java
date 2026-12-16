package ddraig.net.entropica.event;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.api.ItemEssenceMap;
import ddraig.net.entropica.api.ItemEssenceMap.EssenceValue;
import ddraig.net.entropica.registry.ModItems;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class EssenceMappingEvents {
    public static void register() {
        LifecycleEvent.SETUP.register(() -> {
            registerBiome8Essences();
            registerBiome9Essences();
            registerBiome10Essences();
            registerBiome11Essences();
            registerBiome16Essences();
            registerBiome17Essences();
            registerBiome18Essences();
            registerBiome19Essences();
            registerBiome20Essences();
            registerBiome21Essences();
            registerBiome22Essences();
            registerBiome26Essences();
        });
        LifecycleEvent.SERVER_STARTED.register(server -> {
            registerBiome8Essences();
            registerBiome9Essences();
            registerBiome10Essences();
            registerBiome11Essences();
            registerBiome16Essences();
            registerBiome17Essences();
            registerBiome18Essences();
            registerBiome19Essences();
            registerBiome20Essences();
            registerBiome21Essences();
            registerBiome22Essences();
            registerBiome26Essences();
            ItemEssenceMap.buildEssenceGraph(server.getRecipeManager().getRecipes(), server.registryAccess());
        });
    }

    private static void registerIfBound(RegistrySupplier<? extends Item> supplier, EssenceValue... values) {
        if (supplier != null && supplier.isBound()) {
            ItemEssenceMap.register(supplier.get(), values);
        }
    }

    private static void registerByIdIfPresent(String itemId, EssenceValue... values) {
        BuiltInRegistries.ITEM
                .getOptional(ResourceLocation.fromNamespaceAndPath(Entropica.MODID, itemId))
                .ifPresent(item -> ItemEssenceMap.register(item, values));
    }

    /**
     * Registers Materia essence values (Barrow, Glacial, Aegis) for Biome #8 (2.8 Barrow-Mound Tundra)
     * blocks, flora, fauna reagents, armor, and relics.
     */
    public static void registerBiome8Essences() {
        // Natural Terrain, Masonry & Flora Blocks
        registerIfBound(ModItems.NECROTIC_SOIL_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f));
        registerIfBound(ModItems.BARROW_STONE_BRICKS_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.0f),
                new EssenceValue(EssenceType.AEGIS, 0.25f));
        registerIfBound(ModItems.CRACKED_BARROW_BRICKS_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.0f));
        registerIfBound(ModItems.MOSSY_BARROW_BRICKS_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 0.25f));
        registerIfBound(ModItems.GRAVE_MOSS_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.25f));
        registerIfBound(ModItems.CRYPT_GRAVE_ROOT_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f));
        registerIfBound(ModItems.RIME_CAP_MUSHROOM_ITEM,
                new EssenceValue(EssenceType.GLACIAL, 1.0f),
                new EssenceValue(EssenceType.BARROW, 1.0f));

        // Tomb Warding Architecture
        registerIfBound(ModItems.RUNED_BRAZIER_ITEM,
                new EssenceValue(EssenceType.BARROW, 3.0f),
                new EssenceValue(EssenceType.AEGIS, 1.5f));
        registerIfBound(ModItems.CRYPT_SIPHON_LANTERN_ITEM,
                new EssenceValue(EssenceType.BARROW, 3.0f),
                new EssenceValue(EssenceType.AEGIS, 2.0f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f));
        registerIfBound(ModItems.BARROW_SENTINEL_TOTEM_ITEM,
                new EssenceValue(EssenceType.BARROW, 4.0f),
                new EssenceValue(EssenceType.AEGIS, 2.5f));

        // Reagents, Fauna Drops & Armor
        registerIfBound(ModItems.RIME_CAP_SPORES,
                new EssenceValue(EssenceType.GLACIAL, 1.0f),
                new EssenceValue(EssenceType.BARROW, 0.75f));
        registerIfBound(ModItems.CRYPT_GRAVE_FIBERS,
                new EssenceValue(EssenceType.BARROW, 1.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.25f));
        registerIfBound(ModItems.BLEACHED_BONE_MEAL,
                new EssenceValue(EssenceType.BARROW, 0.75f),
                new EssenceValue(EssenceType.GLACIAL, 0.25f));
        registerIfBound(ModItems.GRAVE_GLOW_FEATHER,
                new EssenceValue(EssenceType.BARROW, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f),
                new EssenceValue(EssenceType.AEGIS, 0.5f));
        registerIfBound(ModItems.BARROW_SKULL_PLATE,
                new EssenceValue(EssenceType.BARROW, 2.5f),
                new EssenceValue(EssenceType.AEGIS, 1.5f));
        registerIfBound(ModItems.BARROW_SLATE_GREAVES,
                new EssenceValue(EssenceType.BARROW, 14.0f),
                new EssenceValue(EssenceType.AEGIS, 8.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.0f));
    }

    /**
     * Registers Materia essence values (Null-U, Void, Glacial) for Biome #9 (2.9 Null-Fringe Bay)
     * blocks, crystal formations, flora, fauna reagents, and spatial gear.
     */
    public static void registerBiome9Essences() {
        // Natural Terrain, Masonry & Crystal Blocks
        registerIfBound(ModItems.VOID_SAND_ITEM,
                new EssenceValue(EssenceType.VOID, 0.75f),
                new EssenceValue(EssenceType.NULL_U, 0.5f));
        registerIfBound(ModItems.VOID_SAND_TURF_ITEM,
                new EssenceValue(EssenceType.VOID, 1.0f),
                new EssenceValue(EssenceType.NULL_U, 0.75f),
                new EssenceValue(EssenceType.GLACIAL, 0.25f));
        registerIfBound(ModItems.VOID_STONE_ITEM,
                new EssenceValue(EssenceType.VOID, 1.0f),
                new EssenceValue(EssenceType.NULL_U, 0.5f));
        registerIfBound(ModItems.OBSIDIAN_BRICKS_ITEM,
                new EssenceValue(EssenceType.VOID, 2.0f),
                new EssenceValue(EssenceType.NULL_U, 1.0f));
        registerIfBound(ModItems.VOID_CRYSTAL_BLOCK_ITEM,
                new EssenceValue(EssenceType.NULL_U, 4.0f),
                new EssenceValue(EssenceType.VOID, 4.0f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f));
        registerIfBound(ModItems.VOID_CRYSTAL_BUD_ITEM,
                new EssenceValue(EssenceType.NULL_U, 1.0f),
                new EssenceValue(EssenceType.VOID, 1.0f));
        registerIfBound(ModItems.VOID_CRYSTAL_CLUSTER_ITEM,
                new EssenceValue(EssenceType.NULL_U, 3.0f),
                new EssenceValue(EssenceType.VOID, 3.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f));
        registerIfBound(ModItems.NULL_FRINGE_TUSSOCK_ITEM,
                new EssenceValue(EssenceType.VOID, 1.0f),
                new EssenceValue(EssenceType.NULL_U, 0.5f),
                new EssenceValue(EssenceType.GLACIAL, 0.25f));

        // Spatial Architecture
        registerIfBound(ModItems.SPATIAL_PHASE_ANCHOR_ITEM,
                new EssenceValue(EssenceType.NULL_U, 8.0f),
                new EssenceValue(EssenceType.VOID, 6.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.0f));

        // Reagents, Fauna Drops & Spatial Gear
        registerIfBound(ModItems.VOID_CRYSTAL_SHARD,
                new EssenceValue(EssenceType.NULL_U, 1.0f),
                new EssenceValue(EssenceType.VOID, 1.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.25f));
        registerIfBound(ModItems.VOID_FIBER,
                new EssenceValue(EssenceType.VOID, 0.75f),
                new EssenceValue(EssenceType.NULL_U, 0.5f));
        registerIfBound(ModItems.VOID_WEAVE_FABRIC,
                new EssenceValue(EssenceType.VOID, 3.0f),
                new EssenceValue(EssenceType.NULL_U, 2.0f));
        registerIfBound(ModItems.SERPENT_VOID_SCALE,
                new EssenceValue(EssenceType.VOID, 3.5f),
                new EssenceValue(EssenceType.NULL_U, 2.5f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f));
        registerIfBound(ModItems.PHASE_RECALL_STONE,
                new EssenceValue(EssenceType.NULL_U, 8.0f),
                new EssenceValue(EssenceType.VOID, 6.0f),
                new EssenceValue(EssenceType.GLACIAL, 1.5f));
        registerIfBound(ModItems.LEVIATHAN_RIFT_BELT,
                new EssenceValue(EssenceType.VOID, 12.0f),
                new EssenceValue(EssenceType.NULL_U, 10.0f),
                new EssenceValue(EssenceType.GLACIAL, 3.0f));
        registerIfBound(ModItems.NULL_WEAVE_MANTLE,
                new EssenceValue(EssenceType.VOID, 14.0f),
                new EssenceValue(EssenceType.NULL_U, 10.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.0f));
    }

    /**
     * Registers Materia essence values (Vitae, Radiant, Aurora, Glacial) for Biome #10
     * (2.10 Sun-Glazed Sanctuary) blocks, flora, fauna reagents, and sanctuary relics.
     */
    public static void registerBiome10Essences() {
        // Natural Terrain, Canopy & Spring Blocks
        registerIfBound(ModItems.RADIANT_SNOW_BLOCK_ITEM,
                new EssenceValue(EssenceType.RADIANT, 1.0f),
                new EssenceValue(EssenceType.VITAE, 0.5f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f));
        registerIfBound(ModItems.RADIANT_GLAZE_ICE_ITEM,
                new EssenceValue(EssenceType.RADIANT, 1.5f),
                new EssenceValue(EssenceType.AURORA, 1.0f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f));
        registerIfBound(ModItems.GLAZED_AMBER_LEAVES_ITEM,
                new EssenceValue(EssenceType.VITAE, 0.75f),
                new EssenceValue(EssenceType.AMBER, 0.75f),
                new EssenceValue(EssenceType.RADIANT, 0.5f));
        registerIfBound(ModItems.GOLDEN_LICHEN_ITEM,
                new EssenceValue(EssenceType.VITAE, 1.0f),
                new EssenceValue(EssenceType.RADIANT, 0.75f));
        registerIfBound(ModItems.VITAE_SPRING_STONE_ITEM,
                new EssenceValue(EssenceType.VITAE, 2.0f),
                new EssenceValue(EssenceType.RADIANT, 1.0f),
                new EssenceValue(EssenceType.AURORA, 0.5f));

        // Sanctuary Architecture
        registerIfBound(ModItems.QILIN_LIGHT_REFRACTOR_ITEM,
                new EssenceValue(EssenceType.RADIANT, 6.0f),
                new EssenceValue(EssenceType.VITAE, 4.0f),
                new EssenceValue(EssenceType.AURORA, 3.0f));
        registerIfBound(ModItems.SUN_GLAZED_LANTERN_ITEM,
                new EssenceValue(EssenceType.RADIANT, 3.0f),
                new EssenceValue(EssenceType.VITAE, 1.5f),
                new EssenceValue(EssenceType.AURORA, 1.0f));

        // Reagents, Fauna Drops & Sanctuary Relics
        registerIfBound(ModItems.RADIANT_SNOWBALL,
                new EssenceValue(EssenceType.RADIANT, 0.25f),
                new EssenceValue(EssenceType.VITAE, 0.125f),
                new EssenceValue(EssenceType.GLACIAL, 0.125f));
        registerIfBound(ModItems.JADE_QILIN_SCALE,
                new EssenceValue(EssenceType.VITAE, 3.5f),
                new EssenceValue(EssenceType.RADIANT, 3.0f),
                new EssenceValue(EssenceType.AURORA, 2.0f));
        registerIfBound(ModItems.LIQUID_VITAE_RESIN,
                new EssenceValue(EssenceType.VITAE, 4.0f),
                new EssenceValue(EssenceType.AMBER, 2.0f),
                new EssenceValue(EssenceType.RADIANT, 1.5f));
        registerIfBound(ModItems.VITAE_FERTILIZER,
                new EssenceValue(EssenceType.VITAE, 1.5f),
                new EssenceValue(EssenceType.RADIANT, 0.5f));
        registerIfBound(ModItems.QILIN_PRISM_CIRCLET,
                new EssenceValue(EssenceType.VITAE, 12.0f),
                new EssenceValue(EssenceType.RADIANT, 10.0f),
                new EssenceValue(EssenceType.AURORA, 6.0f));
        registerIfBound(ModItems.SUN_GLAZED_TALISMAN,
                new EssenceValue(EssenceType.VITAE, 12.0f),
                new EssenceValue(EssenceType.RADIANT, 10.0f),
                new EssenceValue(EssenceType.AURORA, 4.0f));
        registerIfBound(ModItems.WEEPING_AMBER_TEAR,
                new EssenceValue(EssenceType.VITAE, 2.0f),
                new EssenceValue(EssenceType.AMBER, 2.0f),
                new EssenceValue(EssenceType.RADIANT, 1.0f));
        registerIfBound(ModItems.LUMINOTH_DUST,
                new EssenceValue(EssenceType.RADIANT, 1.5f),
                new EssenceValue(EssenceType.AURORA, 1.5f));
        registerIfBound(ModItems.AURORAFOWL_FEATHER,
                new EssenceValue(EssenceType.AURORA, 1.5f),
                new EssenceValue(EssenceType.AIR, 0.5f));
        registerIfBound(ModItems.RAW_AURORAFOWL,
                new EssenceValue(EssenceType.VITAE, 0.75f),
                new EssenceValue(EssenceType.AURORA, 0.75f));
        registerIfBound(ModItems.COOKED_AURORAFOWL,
                new EssenceValue(EssenceType.VITAE, 1.25f),
                new EssenceValue(EssenceType.AURORA, 1.0f));

        // Fauna Bestiary Pass: Materia Mappings
        registerIfBound(ModItems.HARD_SANDSTONE_SHARD,
                new EssenceValue(EssenceType.DUST, 4.0f),
                new EssenceValue(EssenceType.EARTH, 2.5f),
                new EssenceValue(EssenceType.ARID, 2.0f));
        registerIfBound(ModItems.KELPIE_WATER_PELT,
                new EssenceValue(EssenceType.ABYSS, 4.0f),
                new EssenceValue(EssenceType.WATER, 2.5f),
                new EssenceValue(EssenceType.UMBRAL, 2.0f));
        registerIfBound(ModItems.SPHINX_SAND_STONE,
                new EssenceValue(EssenceType.BARROW, 4.5f),
                new EssenceValue(EssenceType.EARTH, 2.5f),
                new EssenceValue(EssenceType.ARID, 2.0f));
        registerIfBound(ModItems.SIMURGH_FEATHER,
                new EssenceValue(EssenceType.STORM, 4.5f),
                new EssenceValue(EssenceType.AIR, 2.5f),
                new EssenceValue(EssenceType.LIGHTNING, 2.0f));
        registerIfBound(ModItems.SHIMMERING_MIRAGE_AURA,
                new EssenceValue(EssenceType.MIRAGE, 4.5f),
                new EssenceValue(EssenceType.RADIANT, 2.5f),
                new EssenceValue(EssenceType.ARID, 2.0f));
    }

    /**
     * Registers Materia essence values (Storm, Glacial, Air, Lightning) for Biome #11
     * (2.11 Storm-Swept Icebergs) blocks, flora, fauna drops, and gale equipment.
     */
    public static void registerBiome11Essences() {
        registerIfBound(ModItems.FULGURITE_BLOCK_ITEM,
                new EssenceValue(EssenceType.STORM, 1.5f),
                new EssenceValue(EssenceType.LIGHTNING, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f));
        registerIfBound(ModItems.ZEPHYR_ICE_ITEM,
                new EssenceValue(EssenceType.STORM, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 1.5f),
                new EssenceValue(EssenceType.AIR, 1.0f));
        registerIfBound(ModItems.ZEPHYR_GLASS_GRASS_ITEM,
                new EssenceValue(EssenceType.STORM, 1.0f),
                new EssenceValue(EssenceType.AIR, 0.75f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f));
        registerIfBound(ModItems.ZEPHYR_UPDRAFT_GRATE_ITEM,
                new EssenceValue(EssenceType.STORM, 4.0f),
                new EssenceValue(EssenceType.AIR, 3.0f),
                new EssenceValue(EssenceType.GLACIAL, 1.5f));
        registerIfBound(ModItems.SIMURGH_WIND_TURBINE_ITEM,
                new EssenceValue(EssenceType.STORM, 8.0f),
                new EssenceValue(EssenceType.AIR, 5.0f),
                new EssenceValue(EssenceType.LIGHTNING, 3.0f));
        registerIfBound(ModItems.ZEPHYR_GLASS_FIBER,
                new EssenceValue(EssenceType.STORM, 1.0f),
                new EssenceValue(EssenceType.AIR, 0.75f),
                new EssenceValue(EssenceType.GLACIAL, 0.25f));
        registerIfBound(ModItems.STORM_KITE_MEMBRANE,
                new EssenceValue(EssenceType.STORM, 2.5f),
                new EssenceValue(EssenceType.AIR, 1.5f),
                new EssenceValue(EssenceType.LIGHTNING, 1.0f));
        registerIfBound(ModItems.HYDRA_GLACIAL_HORN,
                new EssenceValue(EssenceType.GLACIAL, 3.5f),
                new EssenceValue(EssenceType.STORM, 2.5f),
                new EssenceValue(EssenceType.FROZEN, 1.5f));
        registerIfBound(ModItems.STORM_KITE_GLIDER,
                new EssenceValue(EssenceType.STORM, 10.0f),
                new EssenceValue(EssenceType.AIR, 6.0f),
                new EssenceValue(EssenceType.LIGHTNING, 3.0f));
        registerIfBound(ModItems.CRYO_TEMPEST_HORN,
                new EssenceValue(EssenceType.GLACIAL, 8.0f),
                new EssenceValue(EssenceType.STORM, 6.0f),
                new EssenceValue(EssenceType.AIR, 3.0f));
        registerIfBound(ModItems.TEMPEST_BOTTLE,
                new EssenceValue(EssenceType.STORM, 2.5f),
                new EssenceValue(EssenceType.AIR, 2.0f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f));
    }

    /**
     * Registers Materia essence values (Blood, Glacial, Vitae) for Biome #16
     * (2.16 Blood-Ice Shallows) blocks, flora, fauna drops, and equipment.
     */
    public static void registerBiome16Essences() {
        registerIfBound(ModItems.SANGUINE_ICE_ITEM,
                new EssenceValue(EssenceType.BLOOD, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 1.5f));
        registerIfBound(ModItems.RED_CLAY_SAND_ITEM,
                new EssenceValue(EssenceType.BLOOD, 0.75f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f));
        registerIfBound(ModItems.SANGUINE_CLAY_BRICKS_ITEM,
                new EssenceValue(EssenceType.BLOOD, 0.75f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f));
        registerIfBound(ModItems.SANGUINE_CLAY_BRICK_STAIRS_ITEM,
                new EssenceValue(EssenceType.BLOOD, 0.75f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f));
        registerIfBound(ModItems.SANGUINE_CLAY_BRICK_SLAB_ITEM,
                new EssenceValue(EssenceType.BLOOD, 0.375f),
                new EssenceValue(EssenceType.GLACIAL, 0.25f));
        registerIfBound(ModItems.RED_ALGAE_ITEM,
                new EssenceValue(EssenceType.BLOOD, 1.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f),
                new EssenceValue(EssenceType.VITAE, 0.75f));
        registerIfBound(ModItems.CRIMSON_TIDE_LANTERN_ITEM,
                new EssenceValue(EssenceType.BLOOD, 6.0f),
                new EssenceValue(EssenceType.GLACIAL, 4.0f));
        registerIfBound(ModItems.SANGUINE_DRAUGHT_AMPOULE,
                new EssenceValue(EssenceType.BLOOD, 4.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.0f),
                new EssenceValue(EssenceType.VITAE, 2.5f));
        registerIfBound(ModItems.SANGUINE_ICE_LANCET,
                new EssenceValue(EssenceType.BLOOD, 6.0f),
                new EssenceValue(EssenceType.GLACIAL, 3.0f));
        registerIfBound(ModItems.SANGUINE_HEART_GEL,
                new EssenceValue(EssenceType.BLOOD, 4.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.5f));
    }

    /**
     * Registers Materia essence values (Astral, Glacial, Aurora) for Biome #17
     * (2.17 Astral Skerries) Starlight Nautilus, Star-Fish catches, and cosmic skerries items.
     */
    public static void registerBiome17Essences() {
        // Starlight Nautilus Mount, Nacre & Armor
        registerIfBound(ModItems.STARLIGHT_NAUTILUS_SPAWN_EGG,
                new EssenceValue(EssenceType.ASTRAL, 4.5f),
                new EssenceValue(EssenceType.GLACIAL, 3.0f),
                new EssenceValue(EssenceType.AURORA, 2.0f));
        registerIfBound(ModItems.ASTRAL_NAUTILUS_NACRE,
                new EssenceValue(EssenceType.ASTRAL, 4.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.5f),
                new EssenceValue(EssenceType.AURORA, 1.5f));
        registerIfBound(ModItems.ASTRAL_NAUTILUS_ARMOR,
                new EssenceValue(EssenceType.ASTRAL, 16.0f),
                new EssenceValue(EssenceType.GLACIAL, 10.0f),
                new EssenceValue(EssenceType.AURORA, 6.0f));
        registerIfBound(ModItems.STARDUST_FRAGMENT,
                new EssenceValue(EssenceType.ASTRAL, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 0.75f),
                new EssenceValue(EssenceType.AURORA, 0.5f));

        // 7 Biome-Exclusive Star-Fish Catches
        registerIfBound(ModItems.NEBULA_DARTER,
                new EssenceValue(EssenceType.ASTRAL, 1.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.75f));
        registerIfBound(ModItems.STARWING_FLYING_FISH,
                new EssenceValue(EssenceType.ASTRAL, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f),
                new EssenceValue(EssenceType.AURORA, 0.5f));
        registerIfBound(ModItems.COMET_RIBBONFISH,
                new EssenceValue(EssenceType.ASTRAL, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f),
                new EssenceValue(EssenceType.AURORA, 0.5f));
        registerIfBound(ModItems.STARFALL_RAY,
                new EssenceValue(EssenceType.ASTRAL, 2.0f),
                new EssenceValue(EssenceType.GLACIAL, 1.25f),
                new EssenceValue(EssenceType.AURORA, 0.75f));
        registerIfBound(ModItems.ZENITH_MOONFISH,
                new EssenceValue(EssenceType.ASTRAL, 2.25f),
                new EssenceValue(EssenceType.GLACIAL, 1.5f),
                new EssenceValue(EssenceType.AURORA, 0.75f));
        registerIfBound(ModItems.SUPERNOVA_PUFFER,
                new EssenceValue(EssenceType.ASTRAL, 3.0f),
                new EssenceValue(EssenceType.GLACIAL, 1.5f),
                new EssenceValue(EssenceType.AURORA, 1.25f));
        registerIfBound(ModItems.ASTRAL_LANTERNFISH,
                new EssenceValue(EssenceType.ASTRAL, 4.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.0f),
                new EssenceValue(EssenceType.AURORA, 2.0f));

        // Biome 17 Terrain, Crystal & Orrery Block Items
        registerByIdIfPresent("starlight_ice",
                new EssenceValue(EssenceType.ASTRAL, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 1.5f),
                new EssenceValue(EssenceType.AURORA, 0.5f));
        registerByIdIfPresent("astral_impactite",
                new EssenceValue(EssenceType.ASTRAL, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f));
        registerByIdIfPresent("stardust_crystal_block",
                new EssenceValue(EssenceType.ASTRAL, 6.0f),
                new EssenceValue(EssenceType.GLACIAL, 3.0f),
                new EssenceValue(EssenceType.AURORA, 2.0f));
        registerByIdIfPresent("stardust_crystal_cluster",
                new EssenceValue(EssenceType.ASTRAL, 3.5f),
                new EssenceValue(EssenceType.GLACIAL, 1.5f),
                new EssenceValue(EssenceType.AURORA, 1.0f));
        registerByIdIfPresent("rime_star_tussock",
                new EssenceValue(EssenceType.ASTRAL, 1.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.75f),
                new EssenceValue(EssenceType.AURORA, 0.5f));
        registerByIdIfPresent("celestial_orrery_lantern",
                new EssenceValue(EssenceType.ASTRAL, 6.0f),
                new EssenceValue(EssenceType.GLACIAL, 3.0f),
                new EssenceValue(EssenceType.AURORA, 2.5f));
    }

    /**
     * Registers Materia essence values (Aura, Glacial, Air) for Biome #18
     * (2.18 Aura-Glazed Peak) Cloud-Bank Cushion, mountaineer gear, and Cloud-Plume Jackalope items.
     */
    public static void registerBiome18Essences() {
        registerIfBound(ModItems.CLOUD_BANK_BLOCK_ITEM,
                new EssenceValue(EssenceType.AURA, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f),
                new EssenceValue(EssenceType.AIR, 1.5f));
        registerIfBound(ModItems.AURA_GLAZED_PINION,
                new EssenceValue(EssenceType.AURA, 3.0f),
                new EssenceValue(EssenceType.GLACIAL, 1.5f),
                new EssenceValue(EssenceType.AIR, 2.0f));
        registerIfBound(ModItems.AURA_DRAUGHT_AMPOULE,
                new EssenceValue(EssenceType.AURA, 4.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.0f),
                new EssenceValue(EssenceType.AIR, 2.5f));
        registerIfBound(ModItems.ZEPHYR_ALPENSTOCK,
                new EssenceValue(EssenceType.AURA, 5.0f),
                new EssenceValue(EssenceType.GLACIAL, 5.0f),
                new EssenceValue(EssenceType.AIR, 4.0f));
        registerIfBound(ModItems.CLOUD_STEP_CRAMPONS,
                new EssenceValue(EssenceType.AURA, 6.0f),
                new EssenceValue(EssenceType.GLACIAL, 4.0f),
                new EssenceValue(EssenceType.AIR, 5.0f));
        registerIfBound(ModItems.CLOUD_PLUME_JACKALOPE_SPAWN_EGG,
                new EssenceValue(EssenceType.AURA, 4.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.5f),
                new EssenceValue(EssenceType.AIR, 2.5f));
    }

    /**
     * Registers Materia essence values (Overgrowth, Glacial, Taiga) for Biome #19
     * (3.19 Silver-Pine Taiga) blocks, flora, forester gear, ampoule, and Arctic Lynx items.
     */
    public static void registerBiome19Essences() {
        registerIfBound(ModItems.SILVER_NEEDLE_CARPET_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.5f),
                new EssenceValue(EssenceType.TAIGA, 0.5f));
        registerIfBound(ModItems.SILVER_WINTERGREEN_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 0.75f),
                new EssenceValue(EssenceType.TAIGA, 0.5f));
        registerIfBound(ModItems.SILVER_PINE_LANTERN_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 4.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.5f),
                new EssenceValue(EssenceType.TAIGA, 2.0f));
        registerIfBound(ModItems.SILVER_NEEDLES,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.GLACIAL, 0.75f),
                new EssenceValue(EssenceType.TAIGA, 0.75f));
        registerIfBound(ModItems.THICK_TUNDRA_FUR,
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.5f),
                new EssenceValue(EssenceType.TAIGA, 1.5f));
        registerIfBound(ModItems.BOREAL_TIMBER_HATCHET,
                new EssenceValue(EssenceType.OVERGROWTH, 5.0f),
                new EssenceValue(EssenceType.GLACIAL, 3.5f),
                new EssenceValue(EssenceType.TAIGA, 3.5f));
        registerIfBound(ModItems.BOREAL_DRAUGHT_AMPOULE,
                new EssenceValue(EssenceType.OVERGROWTH, 4.0f),
                new EssenceValue(EssenceType.GLACIAL, 2.5f),
                new EssenceValue(EssenceType.TAIGA, 2.0f));
        registerIfBound(ModItems.ARCTIC_LYNX_SPAWN_EGG,
                new EssenceValue(EssenceType.OVERGROWTH, 3.5f),
                new EssenceValue(EssenceType.GLACIAL, 3.0f),
                new EssenceValue(EssenceType.TAIGA, 2.5f));
    }

    /**
     * Registers Materia essence values (Arid, Aegis, Dust) for Biome #20
     * (3.20 Cragged Scree) scree blocks, saxifrage, lantern, prospector gear, ampoule, and Aegis Tortoise items.
     */
    public static void registerBiome20Essences() {
        registerIfBound(ModItems.LOOSE_SCREE_SLAB_ITEM,
                new EssenceValue(EssenceType.ARID, 0.75f),
                new EssenceValue(EssenceType.DUST, 0.5f));
        registerIfBound(ModItems.QUARTZ_RUBBLE_ITEM,
                new EssenceValue(EssenceType.ARID, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.0f),
                new EssenceValue(EssenceType.DUST, 0.5f));
        registerIfBound(ModItems.QUARTZ_SAXIFRAGE_ITEM,
                new EssenceValue(EssenceType.ARID, 1.0f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));
        registerIfBound(ModItems.AEGIS_SCREE_LANTERN_ITEM,
                new EssenceValue(EssenceType.AEGIS, 4.5f),
                new EssenceValue(EssenceType.ARID, 2.5f),
                new EssenceValue(EssenceType.DUST, 1.0f));
        registerIfBound(ModItems.RUNIC_AEGIS_SHELL_SHARD,
                new EssenceValue(EssenceType.AEGIS, 4.0f),
                new EssenceValue(EssenceType.ARID, 1.5f),
                new EssenceValue(EssenceType.AURORA, 1.0f));
        registerIfBound(ModItems.RUNIC_SCREE_MATTOCK,
                new EssenceValue(EssenceType.AEGIS, 7.0f),
                new EssenceValue(EssenceType.ARID, 4.0f),
                new EssenceValue(EssenceType.DUST, 2.0f));
        registerIfBound(ModItems.BASTION_DRAUGHT_AMPOULE,
                new EssenceValue(EssenceType.AEGIS, 4.5f),
                new EssenceValue(EssenceType.ARID, 3.0f),
                new EssenceValue(EssenceType.DUST, 1.0f));
        registerIfBound(ModItems.AEGIS_TORTOISE_SPAWN_EGG,
                new EssenceValue(EssenceType.AEGIS, 5.0f),
                new EssenceValue(EssenceType.ARID, 2.5f),
                new EssenceValue(EssenceType.AURORA, 1.5f));
    }

    /**
     * Registers Materia essence values (Eclipse, Aegis, Umbral) for Biome #21
     * (3.21 Shaded Ridge) Void Quartz growth stages, bellwort, lantern, climber gear, ampoule, and Eclipse Crag-Ibex items.
     */
    public static void registerBiome21Essences() {
        registerIfBound(ModItems.VOID_QUARTZ_BLOCK_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 3.0f),
                new EssenceValue(EssenceType.AEGIS, 2.0f),
                new EssenceValue(EssenceType.UMBRAL, 0.75f));
        registerIfBound(ModItems.BUDDING_VOID_QUARTZ_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 4.5f),
                new EssenceValue(EssenceType.AEGIS, 3.0f),
                new EssenceValue(EssenceType.UMBRAL, 1.0f));
        registerIfBound(ModItems.SMALL_VOID_QUARTZ_BUD_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 0.75f),
                new EssenceValue(EssenceType.AEGIS, 0.5f));
        registerIfBound(ModItems.MEDIUM_VOID_QUARTZ_BUD_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 1.25f),
                new EssenceValue(EssenceType.AEGIS, 0.75f));
        registerIfBound(ModItems.LARGE_VOID_QUARTZ_BUD_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 2.0f),
                new EssenceValue(EssenceType.AEGIS, 1.25f),
                new EssenceValue(EssenceType.UMBRAL, 0.25f));
        registerIfBound(ModItems.VOID_QUARTZ_CLUSTER_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 3.0f),
                new EssenceValue(EssenceType.AEGIS, 2.0f),
                new EssenceValue(EssenceType.UMBRAL, 0.5f));
        registerIfBound(ModItems.PENUMBRA_BELLWORT_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 0.75f),
                new EssenceValue(EssenceType.UMBRAL, 0.25f));
        registerIfBound(ModItems.ECLIPSE_RIDGE_LANTERN_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 4.5f),
                new EssenceValue(EssenceType.AEGIS, 3.5f),
                new EssenceValue(EssenceType.UMBRAL, 1.0f));
        registerIfBound(ModItems.ECLIPSE_IBEX_HORN,
                new EssenceValue(EssenceType.ECLIPSE, 3.5f),
                new EssenceValue(EssenceType.AEGIS, 2.5f),
                new EssenceValue(EssenceType.UMBRAL, 0.75f));
        registerIfBound(ModItems.ECLIPSE_CLIMBERS_PICK,
                new EssenceValue(EssenceType.ECLIPSE, 6.5f),
                new EssenceValue(EssenceType.AEGIS, 5.0f),
                new EssenceValue(EssenceType.UMBRAL, 1.5f));
        registerIfBound(ModItems.PENUMBRA_DRAUGHT_AMPOULE,
                new EssenceValue(EssenceType.ECLIPSE, 4.5f),
                new EssenceValue(EssenceType.AEGIS, 3.0f),
                new EssenceValue(EssenceType.UMBRAL, 1.0f));
        registerIfBound(ModItems.ECLIPSE_IBEX_SPAWN_EGG,
                new EssenceValue(EssenceType.ECLIPSE, 4.5f),
                new EssenceValue(EssenceType.AEGIS, 3.0f),
                new EssenceValue(EssenceType.UMBRAL, 1.0f));
    }

    /**
     * Registers Materia essence values (Vapor, Aura, Glacial) for Biome #22
     * (3.22 Vaporous Alpine) Geyser Sinter, Geyser Spout, Alpine Vapor Lantern,
     * Alpine Mist-Bell, Vapor-Mist Pelt, Vapor Draught Ampoule, 3-tier Geyser-Draft Bellows,
     * and Vapor-Mist Wolf items.
     */
    public static void registerBiome22Essences() {
        registerIfBound(ModItems.GEYSER_SINTER_ITEM,
                new EssenceValue(EssenceType.VAPOR, 1.5f),
                new EssenceValue(EssenceType.AURA, 0.75f),
                new EssenceValue(EssenceType.EARTH, 0.5f));
        registerIfBound(ModItems.GEYSER_SPOUT_ITEM,
                new EssenceValue(EssenceType.VAPOR, 5.5f),
                new EssenceValue(EssenceType.AURA, 2.5f),
                new EssenceValue(EssenceType.WATER, 1.5f));
        registerIfBound(ModItems.ALPINE_VAPOR_LANTERN_ITEM,
                new EssenceValue(EssenceType.VAPOR, 4.5f),
                new EssenceValue(EssenceType.AURA, 3.5f),
                new EssenceValue(EssenceType.GLACIAL, 0.75f));
        registerIfBound(ModItems.ALPINE_MIST_BELL_ITEM,
                new EssenceValue(EssenceType.VAPOR, 1.25f),
                new EssenceValue(EssenceType.AURA, 1.25f));
        registerIfBound(ModItems.VAPOR_MIST_PELT,
                new EssenceValue(EssenceType.VAPOR, 3.5f),
                new EssenceValue(EssenceType.AURA, 2.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.75f));
        registerIfBound(ModItems.VAPOR_DRAUGHT_AMPOULE,
                new EssenceValue(EssenceType.VAPOR, 4.5f),
                new EssenceValue(EssenceType.AURA, 3.0f),
                new EssenceValue(EssenceType.GLACIAL, 0.75f));
        registerIfBound(ModItems.ARCANITE_GEYSER_BELLOWS,
                new EssenceValue(EssenceType.VAPOR, 6.0f),
                new EssenceValue(EssenceType.AURA, 3.5f));
        registerIfBound(ModItems.RESONITE_GEYSER_BELLOWS,
                new EssenceValue(EssenceType.VAPOR, 7.5f),
                new EssenceValue(EssenceType.AURA, 4.5f));
        registerIfBound(ModItems.VISCANITE_GEYSER_BELLOWS,
                new EssenceValue(EssenceType.VAPOR, 9.0f),
                new EssenceValue(EssenceType.AURA, 5.5f));
        registerIfBound(ModItems.VAPOR_MIST_WOLF_SPAWN_EGG,
                new EssenceValue(EssenceType.VAPOR, 4.5f),
                new EssenceValue(EssenceType.AURA, 3.0f),
                new EssenceValue(EssenceType.GLACIAL, 1.0f));
    }

    /**
     * Registers Materia essence values (Null-U, Aegis, Void) for Biome #26
     * (3.26 Void-Cracked Alpine) monolith blocks, chasm flora, Void-Root Cord,
     * Void-Warped Wings, Rift-Step Boots, Null-Draught Ampoule, and Maw-Lizard items.
     */
    public static void registerBiome26Essences() {
        registerIfBound(ModItems.VOID_STONE_PILLAR_ITEM,
                new EssenceValue(EssenceType.VOID, 2.0f),
                new EssenceValue(EssenceType.NULL_U, 1.5f));
        registerIfBound(ModItems.CHISELED_VOID_STONE_ITEM,
                new EssenceValue(EssenceType.VOID, 2.0f),
                new EssenceValue(EssenceType.NULL_U, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 0.5f));
        registerIfBound(ModItems.VOID_GRAVITY_TRAP_ITEM,
                new EssenceValue(EssenceType.NULL_U, 4.5f),
                new EssenceValue(EssenceType.VOID, 3.5f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));
        registerIfBound(ModItems.FISSURED_VOID_ROCK_ITEM,
                new EssenceValue(EssenceType.VOID, 2.5f),
                new EssenceValue(EssenceType.NULL_U, 2.0f));
        registerIfBound(ModItems.VOID_WEAVER_VINE_ITEM,
                new EssenceValue(EssenceType.VOID, 1.75f),
                new EssenceValue(EssenceType.NULL_U, 1.25f));
        registerIfBound(ModItems.NULL_FIELD_BRAMBLE_ITEM,
                new EssenceValue(EssenceType.NULL_U, 2.0f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));
        registerIfBound(ModItems.VOID_ROOT_CORD,
                new EssenceValue(EssenceType.VOID, 4.0f),
                new EssenceValue(EssenceType.NULL_U, 3.0f));
        registerIfBound(ModItems.VOID_WARPED_WINGS,
                new EssenceValue(EssenceType.VOID, 14.0f),
                new EssenceValue(EssenceType.NULL_U, 10.0f),
                new EssenceValue(EssenceType.AEGIS, 4.0f));
        registerIfBound(ModItems.RIFT_BOOTS,
                new EssenceValue(EssenceType.NULL_U, 9.0f),
                new EssenceValue(EssenceType.AEGIS, 7.0f),
                new EssenceValue(EssenceType.VOID, 5.0f));
        registerIfBound(ModItems.NULL_DRAUGHT_AMPOULE,
                new EssenceValue(EssenceType.NULL_U, 4.5f),
                new EssenceValue(EssenceType.VOID, 3.0f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));
        registerIfBound(ModItems.VOID_ROOT_MAW_LIZARD_SPAWN_EGG,
                new EssenceValue(EssenceType.VOID, 5.0f),
                new EssenceValue(EssenceType.NULL_U, 3.5f),
                new EssenceValue(EssenceType.AEGIS, 1.5f));

        // Pine #1: Amber-Resin Pine Wood Suite (Oasis + Taiga Materia)
        registerIfBound(ModItems.AMBER_PINE_LOG_ITEM,
                new EssenceValue(EssenceType.OASIS, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 2.0f));
        registerIfBound(ModItems.STRIPPED_AMBER_PINE_LOG_ITEM,
                new EssenceValue(EssenceType.OASIS, 1.75f),
                new EssenceValue(EssenceType.TAIGA, 1.75f));
        registerIfBound(ModItems.AMBER_PINE_WOOD_ITEM,
                new EssenceValue(EssenceType.OASIS, 2.5f),
                new EssenceValue(EssenceType.TAIGA, 2.5f));
        registerIfBound(ModItems.STRIPPED_AMBER_PINE_WOOD_ITEM,
                new EssenceValue(EssenceType.OASIS, 2.25f),
                new EssenceValue(EssenceType.TAIGA, 2.25f));
        registerIfBound(ModItems.AMBER_PINE_PLANKS_ITEM,
                new EssenceValue(EssenceType.OASIS, 0.5f),
                new EssenceValue(EssenceType.TAIGA, 0.5f));
        registerIfBound(ModItems.AMBER_PINE_LEAVES_ITEM,
                new EssenceValue(EssenceType.OASIS, 0.75f),
                new EssenceValue(EssenceType.TAIGA, 0.75f));
        registerIfBound(ModItems.AMBER_PINE_SAPLING_ITEM,
                new EssenceValue(EssenceType.OASIS, 1.5f),
                new EssenceValue(EssenceType.TAIGA, 1.5f));

        // Pine #2: Barrow Black-Pine Wood Suite (Barrow + Taiga Materia)
        registerIfBound(ModItems.BARROW_PINE_LOG_ITEM,
                new EssenceValue(EssenceType.BARROW, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 2.0f));
        registerIfBound(ModItems.STRIPPED_BARROW_PINE_LOG_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.75f),
                new EssenceValue(EssenceType.TAIGA, 1.75f));
        registerIfBound(ModItems.BARROW_PINE_WOOD_ITEM,
                new EssenceValue(EssenceType.BARROW, 2.5f),
                new EssenceValue(EssenceType.TAIGA, 2.5f));
        registerIfBound(ModItems.STRIPPED_BARROW_PINE_WOOD_ITEM,
                new EssenceValue(EssenceType.BARROW, 2.25f),
                new EssenceValue(EssenceType.TAIGA, 2.25f));
        registerIfBound(ModItems.BARROW_PINE_PLANKS_ITEM,
                new EssenceValue(EssenceType.BARROW, 0.5f),
                new EssenceValue(EssenceType.TAIGA, 0.5f));
        registerIfBound(ModItems.BARROW_PINE_LEAVES_ITEM,
                new EssenceValue(EssenceType.BARROW, 0.75f),
                new EssenceValue(EssenceType.TAIGA, 0.75f));
        registerIfBound(ModItems.BARROW_PINE_SAPLING_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.5f),
                new EssenceValue(EssenceType.TAIGA, 1.5f));

        // Pine #3: Bristlecone Crag-Pine Wood Suite (Arid + Aegis Materia)
        registerIfBound(ModItems.BRISTLECONE_PINE_LOG_ITEM,
                new EssenceValue(EssenceType.ARID, 2.0f),
                new EssenceValue(EssenceType.AEGIS, 2.0f));
        registerIfBound(ModItems.STRIPPED_BRISTLECONE_PINE_LOG_ITEM,
                new EssenceValue(EssenceType.ARID, 1.75f),
                new EssenceValue(EssenceType.AEGIS, 1.75f));
        registerIfBound(ModItems.BRISTLECONE_PINE_WOOD_ITEM,
                new EssenceValue(EssenceType.ARID, 2.5f),
                new EssenceValue(EssenceType.AEGIS, 2.5f));
        registerIfBound(ModItems.STRIPPED_BRISTLECONE_PINE_WOOD_ITEM,
                new EssenceValue(EssenceType.ARID, 2.25f),
                new EssenceValue(EssenceType.AEGIS, 2.25f));
        registerIfBound(ModItems.BRISTLECONE_PINE_PLANKS_ITEM,
                new EssenceValue(EssenceType.ARID, 0.5f),
                new EssenceValue(EssenceType.AEGIS, 0.5f));
        registerIfBound(ModItems.BRISTLECONE_PINE_LEAVES_ITEM,
                new EssenceValue(EssenceType.ARID, 0.75f),
                new EssenceValue(EssenceType.AEGIS, 0.75f));
        registerIfBound(ModItems.BRISTLECONE_PINE_SAPLING_ITEM,
                new EssenceValue(EssenceType.ARID, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.5f));

        // Pine #4: Astral Star-Pine Wood Suite (Astral + Taiga Materia)
        registerIfBound(ModItems.ASTRAL_PINE_LOG_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 2.0f));
        registerIfBound(ModItems.STRIPPED_ASTRAL_PINE_LOG_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 1.75f),
                new EssenceValue(EssenceType.TAIGA, 1.75f));
        registerIfBound(ModItems.ASTRAL_PINE_WOOD_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 2.5f),
                new EssenceValue(EssenceType.TAIGA, 2.5f));
        registerIfBound(ModItems.STRIPPED_ASTRAL_PINE_WOOD_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 2.25f),
                new EssenceValue(EssenceType.TAIGA, 2.25f));
        registerIfBound(ModItems.ASTRAL_PINE_PLANKS_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 0.5f),
                new EssenceValue(EssenceType.TAIGA, 0.5f));
        registerIfBound(ModItems.ASTRAL_PINE_LEAVES_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 0.75f),
                new EssenceValue(EssenceType.TAIGA, 0.75f));
        registerIfBound(ModItems.ASTRAL_PINE_SAPLING_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 1.5f),
                new EssenceValue(EssenceType.TAIGA, 1.5f));

        // Pine #5: Sanguine Red-Pine Wood Suite (Blood + Aegis Materia)
        registerIfBound(ModItems.SANGUINE_PINE_LOG_ITEM,
                new EssenceValue(EssenceType.BLOOD, 2.0f),
                new EssenceValue(EssenceType.AEGIS, 2.0f));
        registerIfBound(ModItems.STRIPPED_SANGUINE_PINE_LOG_ITEM,
                new EssenceValue(EssenceType.BLOOD, 1.75f),
                new EssenceValue(EssenceType.AEGIS, 1.75f));
        registerIfBound(ModItems.SANGUINE_PINE_WOOD_ITEM,
                new EssenceValue(EssenceType.BLOOD, 2.5f),
                new EssenceValue(EssenceType.AEGIS, 2.5f));
        registerIfBound(ModItems.STRIPPED_SANGUINE_PINE_WOOD_ITEM,
                new EssenceValue(EssenceType.BLOOD, 2.25f),
                new EssenceValue(EssenceType.AEGIS, 2.25f));
        registerIfBound(ModItems.SANGUINE_PINE_PLANKS_ITEM,
                new EssenceValue(EssenceType.BLOOD, 0.5f),
                new EssenceValue(EssenceType.AEGIS, 0.5f));
        registerIfBound(ModItems.SANGUINE_PINE_LEAVES_ITEM,
                new EssenceValue(EssenceType.BLOOD, 0.75f),
                new EssenceValue(EssenceType.AEGIS, 0.75f));
        registerIfBound(ModItems.SANGUINE_PINE_SAPLING_ITEM,
                new EssenceValue(EssenceType.BLOOD, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.5f));

        // Mushroom #1: Verdant Canopy-Parasol Giant Mushroom Suite (Spore + Overgrowth Materia)
        registerIfBound(ModItems.VERDANT_PARASOL_STEM_ITEM,
                new EssenceValue(EssenceType.SPORE, 2.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f));
        registerIfBound(ModItems.VERDANT_PARASOL_HYPHAE_ITEM,
                new EssenceValue(EssenceType.SPORE, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.5f));
        registerIfBound(ModItems.VERDANT_PARASOL_CAP_BLOCK_ITEM,
                new EssenceValue(EssenceType.SPORE, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.VERDANT_PARASOL_PORE_BLOCK_ITEM,
                new EssenceValue(EssenceType.SPORE, 1.25f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.25f));
        registerIfBound(ModItems.VERDANT_PARASOL_GILL_BLOCK_ITEM,
                new EssenceValue(EssenceType.SPORE, 2.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f));
        registerIfBound(ModItems.VERDANT_PARASOL_MUSHROOM_ITEM,
                new EssenceValue(EssenceType.SPORE, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));

        // Mushroom #2: Abyssal Lantern-Cap Giant Mushroom Suite (Spore + Abyss Materia)
        registerIfBound(ModItems.ABYSSAL_LANTERN_CAP_STEM_ITEM,
                new EssenceValue(EssenceType.SPORE, 2.0f),
                new EssenceValue(EssenceType.ABYSS, 2.0f));
        registerIfBound(ModItems.ABYSSAL_LANTERN_CAP_HYPHAE_ITEM,
                new EssenceValue(EssenceType.SPORE, 2.5f),
                new EssenceValue(EssenceType.ABYSS, 2.5f));
        registerIfBound(ModItems.ABYSSAL_LANTERN_CAP_BLOCK_ITEM,
                new EssenceValue(EssenceType.SPORE, 1.5f),
                new EssenceValue(EssenceType.ABYSS, 1.5f));
        registerIfBound(ModItems.ABYSSAL_LANTERN_CAP_PORE_BLOCK_ITEM,
                new EssenceValue(EssenceType.SPORE, 1.25f),
                new EssenceValue(EssenceType.ABYSS, 1.25f));
        registerIfBound(ModItems.ABYSSAL_LANTERN_CAP_GILL_BLOCK_ITEM,
                new EssenceValue(EssenceType.SPORE, 2.25f),
                new EssenceValue(EssenceType.ABYSS, 2.25f));
        registerIfBound(ModItems.ABYSSAL_LANTERN_CAP_MUSHROOM_ITEM,
                new EssenceValue(EssenceType.SPORE, 1.5f),
                new EssenceValue(EssenceType.ABYSS, 1.5f));

        // Mushroom #3: Ochre Dune-Bolete Giant Mushroom Suite (Spore + Arid Materia)
        registerIfBound(ModItems.OCHRE_BOLETE_STEM_ITEM,
                new EssenceValue(EssenceType.SPORE, 2.0f),
                new EssenceValue(EssenceType.ARID, 2.0f));
        registerIfBound(ModItems.OCHRE_BOLETE_HYPHAE_ITEM,
                new EssenceValue(EssenceType.SPORE, 2.5f),
                new EssenceValue(EssenceType.ARID, 2.5f));
        registerIfBound(ModItems.OCHRE_BOLETE_CAP_BLOCK_ITEM,
                new EssenceValue(EssenceType.SPORE, 1.5f),
                new EssenceValue(EssenceType.ARID, 1.5f));
        registerIfBound(ModItems.OCHRE_BOLETE_PORE_BLOCK_ITEM,
                new EssenceValue(EssenceType.SPORE, 1.25f),
                new EssenceValue(EssenceType.ARID, 1.25f));
        registerIfBound(ModItems.OCHRE_BOLETE_TUBE_BLOCK_ITEM,
                new EssenceValue(EssenceType.SPORE, 2.0f),
                new EssenceValue(EssenceType.ARID, 2.0f));
        registerIfBound(ModItems.OCHRE_BOLETE_MUSHROOM_ITEM,
                new EssenceValue(EssenceType.SPORE, 1.5f),
                new EssenceValue(EssenceType.ARID, 1.5f));

        // Tree #1 (Beyond Pines): Aureate Blossom-Pear Wood Suite (Radiant + Aegis Materia)
        registerIfBound(ModItems.AUREATE_PEAR_LOG_ITEM,
                new EssenceValue(EssenceType.RADIANT, 2.0f),
                new EssenceValue(EssenceType.AEGIS, 2.0f));
        registerIfBound(ModItems.STRIPPED_AUREATE_PEAR_LOG_ITEM,
                new EssenceValue(EssenceType.RADIANT, 1.75f),
                new EssenceValue(EssenceType.AEGIS, 1.75f));
        registerIfBound(ModItems.AUREATE_PEAR_WOOD_ITEM,
                new EssenceValue(EssenceType.RADIANT, 2.5f),
                new EssenceValue(EssenceType.AEGIS, 2.5f));
        registerIfBound(ModItems.STRIPPED_AUREATE_PEAR_WOOD_ITEM,
                new EssenceValue(EssenceType.RADIANT, 2.25f),
                new EssenceValue(EssenceType.AEGIS, 2.25f));
        registerIfBound(ModItems.AUREATE_PEAR_PLANKS_ITEM,
                new EssenceValue(EssenceType.RADIANT, 0.5f),
                new EssenceValue(EssenceType.AEGIS, 0.5f));
        registerIfBound(ModItems.AUREATE_PEAR_LEAVES_ITEM,
                new EssenceValue(EssenceType.RADIANT, 0.75f),
                new EssenceValue(EssenceType.AEGIS, 0.75f));
        registerIfBound(ModItems.AUREATE_PEAR_SAPLING_ITEM,
                new EssenceValue(EssenceType.RADIANT, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.5f));

        // Tree #2 (Beyond Pines): Blight-Thorn Hawthorn Wood Suite (Blight + Overgrowth Materia)
        registerIfBound(ModItems.BLIGHT_THORN_LOG_ITEM,
                new EssenceValue(EssenceType.BLIGHT, 2.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f));
        registerIfBound(ModItems.STRIPPED_BLIGHT_THORN_LOG_ITEM,
                new EssenceValue(EssenceType.BLIGHT, 1.75f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.75f));
        registerIfBound(ModItems.BLIGHT_THORN_WOOD_ITEM,
                new EssenceValue(EssenceType.BLIGHT, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.5f));
        registerIfBound(ModItems.STRIPPED_BLIGHT_THORN_WOOD_ITEM,
                new EssenceValue(EssenceType.BLIGHT, 2.25f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.25f));
        registerIfBound(ModItems.BLIGHT_THORN_PLANKS_ITEM,
                new EssenceValue(EssenceType.BLIGHT, 0.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 0.5f));
        registerIfBound(ModItems.BLIGHT_THORN_LEAVES_ITEM,
                new EssenceValue(EssenceType.BLIGHT, 0.75f),
                new EssenceValue(EssenceType.OVERGROWTH, 0.75f));
        registerIfBound(ModItems.BLIGHT_THORN_SAPLING_ITEM,
                new EssenceValue(EssenceType.BLIGHT, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));

        // Tree #3 (Beyond Pines): Sepulcher Weeping-Yew Wood Suite (Barrow + Nature Materia)
        registerIfBound(ModItems.SEPULCHER_YEW_LOG_ITEM,
                new EssenceValue(EssenceType.BARROW, 2.0f),
                new EssenceValue(EssenceType.NATURE, 2.0f));
        registerIfBound(ModItems.STRIPPED_SEPULCHER_YEW_LOG_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.75f),
                new EssenceValue(EssenceType.NATURE, 1.75f));
        registerIfBound(ModItems.SEPULCHER_YEW_WOOD_ITEM,
                new EssenceValue(EssenceType.BARROW, 2.5f),
                new EssenceValue(EssenceType.NATURE, 2.5f));
        registerIfBound(ModItems.STRIPPED_SEPULCHER_YEW_WOOD_ITEM,
                new EssenceValue(EssenceType.BARROW, 2.25f),
                new EssenceValue(EssenceType.NATURE, 2.25f));
        registerIfBound(ModItems.SEPULCHER_YEW_PLANKS_ITEM,
                new EssenceValue(EssenceType.BARROW, 0.5f),
                new EssenceValue(EssenceType.NATURE, 0.5f));
        registerIfBound(ModItems.SEPULCHER_YEW_LEAVES_ITEM,
                new EssenceValue(EssenceType.BARROW, 0.75f),
                new EssenceValue(EssenceType.NATURE, 0.75f));
        registerIfBound(ModItems.SEPULCHER_YEW_SAPLING_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.5f),
                new EssenceValue(EssenceType.NATURE, 1.5f));

        // Tree #4 (Beyond Pines): Auroral Prism-Maple Wood Suite (Aurora + Nature Materia)
        registerIfBound(ModItems.AURORAL_MAPLE_LOG_ITEM,
                new EssenceValue(EssenceType.AURORA, 2.0f),
                new EssenceValue(EssenceType.NATURE, 2.0f));
        registerIfBound(ModItems.STRIPPED_AURORAL_MAPLE_LOG_ITEM,
                new EssenceValue(EssenceType.AURORA, 1.75f),
                new EssenceValue(EssenceType.NATURE, 1.75f));
        registerIfBound(ModItems.AURORAL_MAPLE_WOOD_ITEM,
                new EssenceValue(EssenceType.AURORA, 2.5f),
                new EssenceValue(EssenceType.NATURE, 2.5f));
        registerIfBound(ModItems.STRIPPED_AURORAL_MAPLE_WOOD_ITEM,
                new EssenceValue(EssenceType.AURORA, 2.25f),
                new EssenceValue(EssenceType.NATURE, 2.25f));
        registerIfBound(ModItems.AURORAL_MAPLE_PLANKS_ITEM,
                new EssenceValue(EssenceType.AURORA, 0.5f),
                new EssenceValue(EssenceType.NATURE, 0.5f));
        registerIfBound(ModItems.AURORAL_MAPLE_LEAVES_ITEM,
                new EssenceValue(EssenceType.AURORA, 0.75f),
                new EssenceValue(EssenceType.NATURE, 0.75f));
        registerIfBound(ModItems.AURORAL_MAPLE_SAPLING_ITEM,
                new EssenceValue(EssenceType.AURORA, 1.5f),
                new EssenceValue(EssenceType.NATURE, 1.5f));

        // Tree #5 (Beyond Pines): Eclipse Ebony Wood Suite (Eclipse + Umbral Materia)
        registerIfBound(ModItems.ECLIPSE_EBONY_LOG_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 2.0f),
                new EssenceValue(EssenceType.UMBRAL, 2.0f));
        registerIfBound(ModItems.STRIPPED_ECLIPSE_EBONY_LOG_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 1.75f),
                new EssenceValue(EssenceType.UMBRAL, 1.75f));
        registerIfBound(ModItems.ECLIPSE_EBONY_WOOD_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 2.5f),
                new EssenceValue(EssenceType.UMBRAL, 2.5f));
        registerIfBound(ModItems.STRIPPED_ECLIPSE_EBONY_WOOD_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 2.25f),
                new EssenceValue(EssenceType.UMBRAL, 2.25f));
        registerIfBound(ModItems.ECLIPSE_EBONY_PLANKS_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 0.5f),
                new EssenceValue(EssenceType.UMBRAL, 0.5f));
        registerIfBound(ModItems.ECLIPSE_EBONY_LEAVES_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 0.75f),
                new EssenceValue(EssenceType.UMBRAL, 0.75f));
        registerIfBound(ModItems.ECLIPSE_EBONY_SAPLING_ITEM,
                new EssenceValue(EssenceType.ECLIPSE, 1.5f),
                new EssenceValue(EssenceType.UMBRAL, 1.5f));

        // Tree #6 (Beyond Pines): Zephyr Whisper-Ash Wood Suite (Air + Nature Materia)
        registerIfBound(ModItems.ZEPHYR_ASH_LOG_ITEM,
                new EssenceValue(EssenceType.AIR, 2.0f),
                new EssenceValue(EssenceType.NATURE, 2.0f));
        registerIfBound(ModItems.STRIPPED_ZEPHYR_ASH_LOG_ITEM,
                new EssenceValue(EssenceType.AIR, 1.75f),
                new EssenceValue(EssenceType.NATURE, 1.75f));
        registerIfBound(ModItems.ZEPHYR_ASH_WOOD_ITEM,
                new EssenceValue(EssenceType.AIR, 2.5f),
                new EssenceValue(EssenceType.NATURE, 2.5f));
        registerIfBound(ModItems.STRIPPED_ZEPHYR_ASH_WOOD_ITEM,
                new EssenceValue(EssenceType.AIR, 2.25f),
                new EssenceValue(EssenceType.NATURE, 2.25f));
        registerIfBound(ModItems.ZEPHYR_ASH_PLANKS_ITEM,
                new EssenceValue(EssenceType.AIR, 0.5f),
                new EssenceValue(EssenceType.NATURE, 0.5f));
        registerIfBound(ModItems.ZEPHYR_ASH_LEAVES_ITEM,
                new EssenceValue(EssenceType.AIR, 0.75f),
                new EssenceValue(EssenceType.NATURE, 0.75f));
        registerIfBound(ModItems.ZEPHYR_ASH_SAPLING_ITEM,
                new EssenceValue(EssenceType.AIR, 1.5f),
                new EssenceValue(EssenceType.NATURE, 1.5f));

        // Tree #7 (Beyond Pines): Lagoon Banyan Wood Suite (Overgrowth + Water Materia)
        registerIfBound(ModItems.LAGOON_BANYAN_LOG_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f),
                new EssenceValue(EssenceType.WATER, 2.0f));
        registerIfBound(ModItems.STRIPPED_LAGOON_BANYAN_LOG_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.75f),
                new EssenceValue(EssenceType.WATER, 1.75f));
        registerIfBound(ModItems.LAGOON_BANYAN_WOOD_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 2.5f),
                new EssenceValue(EssenceType.WATER, 2.5f));
        registerIfBound(ModItems.STRIPPED_LAGOON_BANYAN_WOOD_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 2.25f),
                new EssenceValue(EssenceType.WATER, 2.25f));
        registerIfBound(ModItems.LAGOON_BANYAN_PLANKS_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 0.5f),
                new EssenceValue(EssenceType.WATER, 0.5f));
        registerIfBound(ModItems.LAGOON_BANYAN_LEAVES_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 0.75f),
                new EssenceValue(EssenceType.WATER, 0.75f));
        registerIfBound(ModItems.LAGOON_BANYAN_SAPLING_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.WATER, 1.5f));

        // Tree #8 (Beyond Pines): Oasis Fan-Palm Wood Suite (Oasis + Arid Materia)
        registerIfBound(ModItems.OASIS_PALM_LOG_ITEM,
                new EssenceValue(EssenceType.OASIS, 2.0f),
                new EssenceValue(EssenceType.ARID, 2.0f));
        registerIfBound(ModItems.STRIPPED_OASIS_PALM_LOG_ITEM,
                new EssenceValue(EssenceType.OASIS, 1.75f),
                new EssenceValue(EssenceType.ARID, 1.75f));
        registerIfBound(ModItems.OASIS_PALM_WOOD_ITEM,
                new EssenceValue(EssenceType.OASIS, 2.5f),
                new EssenceValue(EssenceType.ARID, 2.5f));
        registerIfBound(ModItems.STRIPPED_OASIS_PALM_WOOD_ITEM,
                new EssenceValue(EssenceType.OASIS, 2.25f),
                new EssenceValue(EssenceType.ARID, 2.25f));
        registerIfBound(ModItems.OASIS_PALM_PLANKS_ITEM,
                new EssenceValue(EssenceType.OASIS, 0.5f),
                new EssenceValue(EssenceType.ARID, 0.5f));
        registerIfBound(ModItems.OASIS_PALM_LEAVES_ITEM,
                new EssenceValue(EssenceType.OASIS, 0.75f),
                new EssenceValue(EssenceType.ARID, 0.75f));
        registerIfBound(ModItems.OASIS_PALM_SAPLING_ITEM,
                new EssenceValue(EssenceType.OASIS, 1.5f),
                new EssenceValue(EssenceType.ARID, 1.5f));

        // Tree #9 (Beyond Pines): Canyon Mesquite Wood Suite (Arid + Dust Materia)
        registerIfBound(ModItems.CANYON_MESQUITE_LOG_ITEM,
                new EssenceValue(EssenceType.ARID, 2.0f),
                new EssenceValue(EssenceType.DUST, 2.0f));
        registerIfBound(ModItems.STRIPPED_CANYON_MESQUITE_LOG_ITEM,
                new EssenceValue(EssenceType.ARID, 1.75f),
                new EssenceValue(EssenceType.DUST, 1.75f));
        registerIfBound(ModItems.CANYON_MESQUITE_WOOD_ITEM,
                new EssenceValue(EssenceType.ARID, 2.5f),
                new EssenceValue(EssenceType.DUST, 2.5f));
        registerIfBound(ModItems.STRIPPED_CANYON_MESQUITE_WOOD_ITEM,
                new EssenceValue(EssenceType.ARID, 2.25f),
                new EssenceValue(EssenceType.DUST, 2.25f));
        registerIfBound(ModItems.CANYON_MESQUITE_PLANKS_ITEM,
                new EssenceValue(EssenceType.ARID, 0.5f),
                new EssenceValue(EssenceType.DUST, 0.5f));
        registerIfBound(ModItems.CANYON_MESQUITE_LEAVES_ITEM,
                new EssenceValue(EssenceType.ARID, 0.75f),
                new EssenceValue(EssenceType.DUST, 0.75f));
        registerIfBound(ModItems.CANYON_MESQUITE_SAPLING_ITEM,
                new EssenceValue(EssenceType.ARID, 1.5f),
                new EssenceValue(EssenceType.DUST, 1.5f));

        // Tree #10 (Beyond Pines, Final #18/18): Soulfire Char-Ash Wood Suite (Soulfire + Nether Materia)
        registerIfBound(ModItems.SOULFIRE_ASH_LOG_ITEM,
                new EssenceValue(EssenceType.SOULFIRE, 2.0f),
                new EssenceValue(EssenceType.NETHER, 2.0f));
        registerIfBound(ModItems.STRIPPED_SOULFIRE_ASH_LOG_ITEM,
                new EssenceValue(EssenceType.SOULFIRE, 1.75f),
                new EssenceValue(EssenceType.NETHER, 1.75f));
        registerIfBound(ModItems.SOULFIRE_ASH_WOOD_ITEM,
                new EssenceValue(EssenceType.SOULFIRE, 2.5f),
                new EssenceValue(EssenceType.NETHER, 2.5f));
        registerIfBound(ModItems.STRIPPED_SOULFIRE_ASH_WOOD_ITEM,
                new EssenceValue(EssenceType.SOULFIRE, 2.25f),
                new EssenceValue(EssenceType.NETHER, 2.25f));
        registerIfBound(ModItems.SOULFIRE_ASH_PLANKS_ITEM,
                new EssenceValue(EssenceType.SOULFIRE, 0.5f),
                new EssenceValue(EssenceType.NETHER, 0.5f));
        registerIfBound(ModItems.SOULFIRE_ASH_LEAVES_ITEM,
                new EssenceValue(EssenceType.SOULFIRE, 0.75f),
                new EssenceValue(EssenceType.NETHER, 0.75f));
        registerIfBound(ModItems.SOULFIRE_ASH_SAPLING_ITEM,
                new EssenceValue(EssenceType.SOULFIRE, 1.5f),
                new EssenceValue(EssenceType.NETHER, 1.5f));

        // Biome 31: 3.31 Amber Pine-Vale (Pure Oasis + Taiga Materia)
        registerIfBound(ModItems.RESINOUS_PINE_DUFF_ITEM,
                new EssenceValue(EssenceType.OASIS, 1.0f),
                new EssenceValue(EssenceType.TAIGA, 1.5f));
        registerIfBound(ModItems.SEEPING_PINE_PITCH_ITEM,
                new EssenceValue(EssenceType.OASIS, 2.5f),
                new EssenceValue(EssenceType.TAIGA, 1.5f));
        registerIfBound(ModItems.AMBER_SUNDEW_ITEM,
                new EssenceValue(EssenceType.OASIS, 2.5f),
                new EssenceValue(EssenceType.TAIGA, 1.5f));
        registerIfBound(ModItems.FOSSILIZED_AMBER_INCLUSION,
                new EssenceValue(EssenceType.OASIS, 3.0f),
                new EssenceValue(EssenceType.TAIGA, 2.0f));
        registerIfBound(ModItems.PINE_ROSIN_BEAD,
                new EssenceValue(EssenceType.OASIS, 1.5f),
                new EssenceValue(EssenceType.TAIGA, 1.5f));
        registerIfBound(ModItems.AMBER_VALE_DRAUGHT_AMPOULE,
                new EssenceValue(EssenceType.OASIS, 4.0f),
                new EssenceValue(EssenceType.TAIGA, 3.0f));
        registerIfBound(ModItems.RESIN_TREAD_BOOTS,
                new EssenceValue(EssenceType.OASIS, 6.0f),
                new EssenceValue(EssenceType.TAIGA, 6.0f));
        registerIfBound(ModItems.STICKY_PITCH_BOLA,
                new EssenceValue(EssenceType.OASIS, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 1.0f));

        // Biome 32: 3.32 Dust-Scoured Alpine (Pure Dust + Aegis Materia)
        registerIfBound(ModItems.WIND_SCOURED_LOESS_ITEM,
                new EssenceValue(EssenceType.DUST, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));
        registerIfBound(ModItems.ABRASIVE_GRIT_DRIFT_ITEM,
                new EssenceValue(EssenceType.DUST, 2.5f),
                new EssenceValue(EssenceType.AEGIS, 1.5f));
        registerIfBound(ModItems.SCOURED_GRIT_SHARD,
                new EssenceValue(EssenceType.DUST, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.5f));
        registerIfBound(ModItems.SCOURING_GRIT_POT,
                new EssenceValue(EssenceType.DUST, 2.0f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));

        // Biome 33: 3.33 Blood-Stone Ridges & Shared Sanguine Flora (Pure Blood + Aegis Materia)
        registerIfBound(ModItems.SANGUINE_STONE_ITEM,
                new EssenceValue(EssenceType.BLOOD, 2.5f),
                new EssenceValue(EssenceType.AEGIS, 1.5f));
        registerIfBound(ModItems.CRIMSON_RIDGE_MOSS_ITEM,
                new EssenceValue(EssenceType.BLOOD, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));
        registerIfBound(ModItems.TALL_SANGUINE_LILY_ITEM,
                new EssenceValue(EssenceType.BLOOD, 3.0f));
        registerIfBound(ModItems.SANGUINE_CHALICE_BLOOM_ITEM,
                new EssenceValue(EssenceType.BLOOD, 2.0f));
        registerIfBound(ModItems.CRIMSON_VEIN_FERN_ITEM,
                new EssenceValue(EssenceType.BLOOD, 1.5f));
        registerIfBound(ModItems.SANGUINE_CLIFF_TENDRIL_ITEM,
                new EssenceValue(EssenceType.BLOOD, 2.0f),
                new EssenceValue(EssenceType.AEGIS, 0.5f));
        registerIfBound(ModItems.HEMATITE_SPURGE_ITEM,
                new EssenceValue(EssenceType.BLOOD, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 0.5f));
        registerIfBound(ModItems.SANGUINE_HEMATITE_SHARD,
                new EssenceValue(EssenceType.BLOOD, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));
        registerIfBound(ModItems.HEMATITE_RIDGE_SPIKE,
                new EssenceValue(EssenceType.BLOOD, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));

        // Biome 34: 3.34 Astral Valleys & Shared Astral/Taiga Flora (Pure Astral + Taiga Materia)
        registerIfBound(ModItems.STAR_SPARKLE_GRASS_BLOCK_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 1.0f));
        registerIfBound(ModItems.STARLIT_TAIGA_LOAM_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 1.0f),
                new EssenceValue(EssenceType.TAIGA, 1.5f));
        registerIfBound(ModItems.ASTRAL_LUPINE_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 0.5f));
        registerIfBound(ModItems.SILVER_STAR_FERN_ITEM,
                new EssenceValue(EssenceType.TAIGA, 1.5f),
                new EssenceValue(EssenceType.ASTRAL, 1.0f));
        registerIfBound(ModItems.STAR_DEW_BEARD_MOSS_ITEM,
                new EssenceValue(EssenceType.ASTRAL, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 1.0f));
        registerIfBound(ModItems.STAR_STRIDER_BOOTS,
                new EssenceValue(EssenceType.ASTRAL, 6.0f),
                new EssenceValue(EssenceType.TAIGA, 4.0f));
        registerIfBound(ModItems.STARDUST_FLARE_DART,
                new EssenceValue(EssenceType.ASTRAL, 1.5f),
                new EssenceValue(EssenceType.TAIGA, 0.5f));

        registerIfBound(ModItems.ALPINE_EDELWEISS_ITEM,
                new EssenceValue(EssenceType.AURA, 2.0f),
                new EssenceValue(EssenceType.AEGIS, 0.5f));
        registerIfBound(ModItems.AURA_WIND_BELL_ITEM,
                new EssenceValue(EssenceType.AURA, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.5f));
        registerIfBound(ModItems.ZEPHYR_RIBBON_VINE_ITEM,
                new EssenceValue(EssenceType.AURA, 2.0f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));
        registerIfBound(ModItems.ZEPHYR_GALE_DISC,
                new EssenceValue(EssenceType.AURA, 1.5f),
                new EssenceValue(EssenceType.AEGIS, 1.0f));

        // Biome 36: 3.36 Cold Abyssal Chasm (Pure Abyss + Taiga Materia)
        registerIfBound(ModItems.ABYSSAL_CHASM_MOSS_ITEM,
                new EssenceValue(EssenceType.ABYSS, 1.5f),
                new EssenceValue(EssenceType.TAIGA, 1.5f));
        registerIfBound(ModItems.DEEP_SEA_SLATE_ITEM,
                new EssenceValue(EssenceType.ABYSS, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 1.0f));
        registerIfBound(ModItems.ABYSSAL_LICHEN_ITEM,
                new EssenceValue(EssenceType.ABYSS, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 0.5f));
        registerIfBound(ModItems.HADAL_BELL_ANEMONE_ITEM,
                new EssenceValue(EssenceType.ABYSS, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 1.0f));
        registerIfBound(ModItems.ABYSS_RIME_TENDRIL_ITEM,
                new EssenceValue(EssenceType.ABYSS, 1.5f),
                new EssenceValue(EssenceType.TAIGA, 1.0f));
        registerIfBound(ModItems.ABYSSAL_BALLAST_BOOTS,
                new EssenceValue(EssenceType.ABYSS, 6.0f),
                new EssenceValue(EssenceType.TAIGA, 4.0f));
        registerIfBound(ModItems.HADAL_DEPTH_CHARGE,
                new EssenceValue(EssenceType.ABYSS, 2.0f),
                new EssenceValue(EssenceType.TAIGA, 1.0f));
        registerIfBound(ModItems.ABYSSAL_DRAUGHT_AMPOULE,
                new EssenceValue(EssenceType.ABYSS, 4.5f),
                new EssenceValue(EssenceType.TAIGA, 3.0f));

        // Biome 37: 4.37 Mossy Meadow (Pure Overgrowth + Vitae Materia)
        registerIfBound(ModItems.VITAE_MOSS_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.VITAE, 1.5f));
        registerIfBound(ModItems.VITAE_MOSS_SLAB_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 0.75f),
                new EssenceValue(EssenceType.VITAE, 0.75f));
        registerIfBound(ModItems.OVERGROWN_STONE_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.VITAE, 1.0f));
        registerIfBound(ModItems.OVERGROWN_STONE_SLAB_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 0.75f),
                new EssenceValue(EssenceType.VITAE, 0.5f));
        registerIfBound(ModItems.OVERGROWN_CALCITE_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.VITAE, 1.0f));
        registerIfBound(ModItems.OVERGROWN_CALCITE_SLAB_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 0.75f),
                new EssenceValue(EssenceType.VITAE, 0.5f));
        registerIfBound(ModItems.OVERGROWN_DIORITE_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.VITAE, 1.0f));
        registerIfBound(ModItems.OVERGROWN_DIORITE_SLAB_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 0.75f),
                new EssenceValue(EssenceType.VITAE, 0.5f));
        registerIfBound(ModItems.OVERGROWN_GRANITE_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.VITAE, 1.0f));
        registerIfBound(ModItems.OVERGROWN_GRANITE_SLAB_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 0.75f),
                new EssenceValue(EssenceType.VITAE, 0.5f));
        registerIfBound(ModItems.OVERGROWN_DEEPSLATE_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.VITAE, 1.0f));
        registerIfBound(ModItems.OVERGROWN_DEEPSLATE_SLAB_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 0.75f),
                new EssenceValue(EssenceType.VITAE, 0.5f));
        registerIfBound(ModItems.SCRAPER,
                new EssenceValue(EssenceType.EARTH, 2.0f));
        for (var scrapSup : java.util.List.of(
                ModItems.DEEP_MOSS_TEAL_SCRAP, ModItems.DEEP_MOSS_YELLOW_SCRAP, ModItems.DEEP_MOSS_RED_SCRAP,
                ModItems.DEEP_MOSS_BLUE_SCRAP, ModItems.DEEP_MOSS_PURPLE_SCRAP)) {
            registerIfBound(scrapSup,
                    new EssenceValue(EssenceType.OVERGROWTH, 0.75f),
                    new EssenceValue(EssenceType.ABYSS, 0.5f));
        }
        for (var glowScrapSup : java.util.List.of(
                ModItems.GLOWING_DEEP_MOSS_ORANGE_SCRAP, ModItems.GLOWING_DEEP_MOSS_LIME_SCRAP, ModItems.GLOWING_DEEP_MOSS_BLUE_SCRAP,
                ModItems.GLOWING_DEEP_MOSS_NEON_SCRAP, ModItems.GLOWING_DEEP_MOSS_ARGON_SCRAP)) {
            registerIfBound(glowScrapSup,
                    new EssenceValue(EssenceType.OVERGROWTH, 1.0f),
                    new EssenceValue(EssenceType.VITAE, 0.75f),
                    new EssenceValue(EssenceType.ABYSS, 0.5f));
        }
        for (var blkSup : java.util.List.of(
                ModItems.DEEP_MOSS_TEAL_BLOCK_ITEM, ModItems.DEEP_MOSS_YELLOW_BLOCK_ITEM, ModItems.DEEP_MOSS_RED_BLOCK_ITEM,
                ModItems.DEEP_MOSS_BLUE_BLOCK_ITEM, ModItems.DEEP_MOSS_PURPLE_BLOCK_ITEM)) {
            registerIfBound(blkSup,
                    new EssenceValue(EssenceType.OVERGROWTH, 3.0f),
                    new EssenceValue(EssenceType.ABYSS, 2.0f));
        }
        for (var glowBlkSup : java.util.List.of(
                ModItems.GLOWING_DEEP_MOSS_ORANGE_BLOCK_ITEM, ModItems.GLOWING_DEEP_MOSS_LIME_BLOCK_ITEM, ModItems.GLOWING_DEEP_MOSS_BLUE_BLOCK_ITEM,
                ModItems.GLOWING_DEEP_MOSS_NEON_BLOCK_ITEM, ModItems.GLOWING_DEEP_MOSS_ARGON_BLOCK_ITEM)) {
            registerIfBound(glowBlkSup,
                    new EssenceValue(EssenceType.OVERGROWTH, 4.0f),
                    new EssenceValue(EssenceType.VITAE, 3.0f),
                    new EssenceValue(EssenceType.ABYSS, 2.0f));
        }
        registerIfBound(ModItems.AUREATE_CALCITE_SLAB_ITEM,
                new EssenceValue(EssenceType.VITAE, 0.75f),
                new EssenceValue(EssenceType.AEGIS, 0.5f));
        registerIfBound(ModItems.SUN_DEW_CLOVER_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.VITAE, 1.5f));
        registerIfBound(ModItems.MEADOW_BUTTER_BELL_ITEM,
                new EssenceValue(EssenceType.VITAE, 2.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f));
        registerIfBound(ModItems.MOSS_CURTAIN_VINE_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f),
                new EssenceValue(EssenceType.VITAE, 1.0f));
        registerIfBound(ModItems.MEADOW_VITALITY_AMPOULE,
                new EssenceValue(EssenceType.OVERGROWTH, 4.5f),
                new EssenceValue(EssenceType.VITAE, 4.5f));

        // Biome 38: 4.38 Whispering Grove (Pure Abyss + Overgrowth Materia)
        registerIfBound(ModItems.WHISPERING_MOSS_ITEM,
                new EssenceValue(EssenceType.ABYSS, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.ABYSSAL_ROOT_STONE_ITEM,
                new EssenceValue(EssenceType.ABYSS, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f));
        registerIfBound(ModItems.LAGOON_TURF_MOSS_ITEM,
                new EssenceValue(EssenceType.ABYSS, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.LAGOON_OVERGROWN_STONE_ITEM,
                new EssenceValue(EssenceType.ABYSS, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f));
        registerIfBound(ModItems.LAGOON_OVERGROWN_STONE_SLAB_ITEM,
                new EssenceValue(EssenceType.ABYSS, 0.75f),
                new EssenceValue(EssenceType.OVERGROWTH, 0.5f));
        registerIfBound(ModItems.WHISPER_REED_ITEM,
                new EssenceValue(EssenceType.ABYSS, 2.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f));
        registerIfBound(ModItems.HUSH_BELL_LILY_ITEM,
                new EssenceValue(EssenceType.ABYSS, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.CANOPY_WHISPER_TENDRIL_ITEM,
                new EssenceValue(EssenceType.ABYSS, 2.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f));
        registerIfBound(ModItems.ECHOING_HUSH_CHIME_ITEM,
                new EssenceValue(EssenceType.ABYSS, 3.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.5f));
        registerIfBound(ModItems.WHISPERING_HUSH_AMPOULE,
                new EssenceValue(EssenceType.ABYSS, 4.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 4.5f));

        // Biome 39 (4.39 Static Steppe): Pure Lightning + Overgrowth Materia
        registerIfBound(ModItems.STEPPE_TURF_STONE_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.LIGHTNING, 1.0f));
        registerIfBound(ModItems.MAGNETIC_IRON_SAND_ITEM,
                new EssenceValue(EssenceType.LIGHTNING, 1.5f),
                new EssenceValue(EssenceType.EARTH, 1.0f));
        registerIfBound(ModItems.SHATTERED_FULGURITE_ITEM,
                new EssenceValue(EssenceType.LIGHTNING, 2.5f));
        registerIfBound(ModItems.FULGURITE_GRAVEL_GLASS_ITEM,
                new EssenceValue(EssenceType.LIGHTNING, 2.0f));
        registerIfBound(ModItems.GALVANIC_FEATHER_GRASS_ITEM,
                new EssenceValue(EssenceType.LIGHTNING, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.SPARK_THISTLE_ITEM,
                new EssenceValue(EssenceType.LIGHTNING, 2.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.LODESTONE_LICHEN_MAT_ITEM,
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f),
                new EssenceValue(EssenceType.LIGHTNING, 1.0f));

        // Biome 40 (4.40 Blighted Orchard): Pure Blight + Overgrowth Materia
        registerIfBound(ModItems.BLIGHTED_BARK_FLAKES,
                new EssenceValue(EssenceType.BLIGHT, 1.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 0.5f));
        registerIfBound(ModItems.BLIGHT_FUNGAL_CAP,
                new EssenceValue(EssenceType.BLIGHT, 1.5f),
                new EssenceValue(EssenceType.SPORE, 0.5f));
        registerIfBound(ModItems.BLIGHTED_BARK_MULCH_ITEM,
                new EssenceValue(EssenceType.BLIGHT, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.BLIGHT_FUNGAL_CAP_BLOCK_ITEM,
                new EssenceValue(EssenceType.BLIGHT, 3.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.BLIGHT_BLOSSOM_BELL_ITEM,
                new EssenceValue(EssenceType.BLIGHT, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.BARROW_HEATH_TURF_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f));
        registerIfBound(ModItems.CAIRN_BELL_HEATHER_ITEM,
                new EssenceValue(EssenceType.BARROW, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.SEPULCHER_LYCH_BELL_ITEM,
                new EssenceValue(EssenceType.BARROW, 5.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.5f));
        registerIfBound(ModItems.BARROW_TREAD_BOOTS,
                new EssenceValue(EssenceType.BARROW, 6.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 4.0f));
        registerIfBound(ModItems.SEPULCHER_WARD_AMPOULE,
                new EssenceValue(EssenceType.BARROW, 4.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 3.0f));
        registerIfBound(ModItems.NULL_CLOVER_TURF_ITEM,
                new EssenceValue(EssenceType.NULL_U, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f));
        registerIfBound(ModItems.RIFT_PLUME_GRASS_ITEM,
                new EssenceValue(EssenceType.NULL_U, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.PHASE_SNAP_BELLFLOWER_ITEM,
                new EssenceValue(EssenceType.NULL_U, 2.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.HORIZON_PHASE_WAYSTONE_ITEM,
                new EssenceValue(EssenceType.NULL_U, 8.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 4.0f));
        registerIfBound(ModItems.RIFT_SHEPHERDS_CROOK,
                new EssenceValue(EssenceType.NULL_U, 6.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 4.0f));
        registerIfBound(ModItems.POCKET_GLADE_POD,
                new EssenceValue(EssenceType.NULL_U, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.5f));
        registerIfBound(ModItems.VOID_VERGE_AMPOULE,
                new EssenceValue(EssenceType.NULL_U, 4.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 3.0f));
        registerIfBound(ModItems.RED_VOID_SHADE_SPAWN_EGG,
                new EssenceValue(EssenceType.NULL_U, 6.0f),
                new EssenceValue(EssenceType.BLOOD, 4.0f));
        registerIfBound(ModItems.GILDED_VITAE_TURF_ITEM,
                new EssenceValue(EssenceType.VITAE, 2.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.OVERGROWN_AUREATE_CALCITE_ITEM,
                new EssenceValue(EssenceType.VITAE, 2.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.OVERGROWN_AUREATE_CALCITE_SLAB_ITEM,
                new EssenceValue(EssenceType.VITAE, 1.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 0.75f));
        registerIfBound(ModItems.GOLDEN_POLLEN_GRASS_ITEM,
                new EssenceValue(EssenceType.VITAE, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.SUN_CHALICE_LILY_ITEM,
                new EssenceValue(EssenceType.VITAE, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerIfBound(ModItems.VITAE_CORE_ITEM,
                new EssenceValue(EssenceType.VITAE, 8.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 4.0f));
        registerIfBound(ModItems.GOLDEN_POLLEN_AMPOULE,
                new EssenceValue(EssenceType.VITAE, 3.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f));
        registerIfBound(ModItems.SUN_FONT_THURIBLE,
                new EssenceValue(EssenceType.VITAE, 6.0f),
                new EssenceValue(EssenceType.RADIANT, 3.0f));
        registerIfBound(ModItems.SOLAR_POLLEN_AMPOULE,
                new EssenceValue(EssenceType.VITAE, 5.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 3.0f));
        registerIfBound(ModItems.HELIO_PRISM_SENTINEL_SPAWN_EGG,
                new EssenceValue(EssenceType.VITAE, 5.0f),
                new EssenceValue(EssenceType.RADIANT, 5.0f));
        registerIfBound(ModItems.SUN_ROOT_WARDEN_SPAWN_EGG,
                new EssenceValue(EssenceType.VITAE, 5.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 5.0f));

        // Biome 44: 4.44 Storm-Swept Plains (Storm + Overgrowth Materia)
        registerByIdIfPresent("storm_capacitor",
                new EssenceValue(EssenceType.STORM, 8.0f),
                new EssenceValue(EssenceType.LIGHTNING, 4.0f));
        registerByIdIfPresent("wind_runner_feather",
                new EssenceValue(EssenceType.STORM, 8.0f),
                new EssenceValue(EssenceType.AURA, 4.0f));
        registerByIdIfPresent("charged_copper_scute",
                new EssenceValue(EssenceType.STORM, 3.0f),
                new EssenceValue(EssenceType.LIGHTNING, 2.0f));
        registerByIdIfPresent("zephyr_feather",
                new EssenceValue(EssenceType.STORM, 3.0f),
                new EssenceValue(EssenceType.AURA, 2.0f));
        registerByIdIfPresent("storm_charged_dragonfly_spawn_egg",
                new EssenceValue(EssenceType.STORM, 5.0f),
                new EssenceValue(EssenceType.LIGHTNING, 3.0f));
        registerByIdIfPresent("aurora_winged_zephyr_spawn_egg",
                new EssenceValue(EssenceType.STORM, 5.0f),
                new EssenceValue(EssenceType.AURA, 4.0f));

        // Biome 45: 4.45 Spore Orchard (Spore + Overgrowth Materia)
        registerByIdIfPresent("fungal_mud_peat",
                new EssenceValue(EssenceType.SPORE, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f));
        registerByIdIfPresent("dense_peat_fiber",
                new EssenceValue(EssenceType.OVERGROWTH, 3.0f),
                new EssenceValue(EssenceType.SPORE, 2.0f));
        registerByIdIfPresent("fungal_mud_sow_spawn_egg",
                new EssenceValue(EssenceType.SPORE, 5.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 4.0f));
        registerByIdIfPresent("peat_compost_beast_spawn_egg",
                new EssenceValue(EssenceType.OVERGROWTH, 6.0f),
                new EssenceValue(EssenceType.SPORE, 5.0f));

        // Biome 46: 4.46 Shimmering Glade (Mirage + Overgrowth Materia, plus Mirage + Earth Materia on Mossy Bark-Chameleon)
        registerByIdIfPresent("sun_dew_prism_lily",
                new EssenceValue(EssenceType.MIRAGE, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerByIdIfPresent("mirage_sun_catcher",
                new EssenceValue(EssenceType.MIRAGE, 8.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 4.0f));
        registerByIdIfPresent("moss_grown_relic",
                new EssenceValue(EssenceType.MIRAGE, 8.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 6.0f));
        registerByIdIfPresent("soft_moss_feather",
                new EssenceValue(EssenceType.OVERGROWTH, 3.0f),
                new EssenceValue(EssenceType.MIRAGE, 1.5f));
        registerByIdIfPresent("bark_chameleon_scale",
                new EssenceValue(EssenceType.MIRAGE, 3.5f),
                new EssenceValue(EssenceType.EARTH, 3.5f));
        registerByIdIfPresent("sylvan_boar_hide",
                new EssenceValue(EssenceType.OVERGROWTH, 3.5f));
        registerByIdIfPresent("mossy_log_owl_spawn_egg",
                new EssenceValue(EssenceType.OVERGROWTH, 5.0f),
                new EssenceValue(EssenceType.MIRAGE, 3.0f));
        registerByIdIfPresent("mossy_bark_chameleon_spawn_egg",
                new EssenceValue(EssenceType.MIRAGE, 5.0f),
                new EssenceValue(EssenceType.EARTH, 5.0f));
        registerByIdIfPresent("sylvan_bark_boar_spawn_egg",
                new EssenceValue(EssenceType.OVERGROWTH, 6.0f));

        // Biome 47: 4.47 Amber Glade (Oasis + Overgrowth Materia)
        registerByIdIfPresent("amber_tear_orchid",
                new EssenceValue(EssenceType.OASIS, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerByIdIfPresent("amber_sap_condenser",
                new EssenceValue(EssenceType.OASIS, 8.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 6.0f));
        registerByIdIfPresent("amber_tear_charm",
                new EssenceValue(EssenceType.OASIS, 8.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 6.0f));
        registerByIdIfPresent("sylvan_thorn_fur",
                new EssenceValue(EssenceType.OVERGROWTH, 3.5f),
                new EssenceValue(EssenceType.OASIS, 1.5f));
        registerByIdIfPresent("lichen_coated_claw",
                new EssenceValue(EssenceType.OVERGROWTH, 3.5f),
                new EssenceValue(EssenceType.EARTH, 2.0f));
        registerByIdIfPresent("sylvan_bramble_fox_spawn_egg",
                new EssenceValue(EssenceType.OVERGROWTH, 5.0f),
                new EssenceValue(EssenceType.OASIS, 3.0f));
        registerByIdIfPresent("lichen_back_badger_spawn_egg",
                new EssenceValue(EssenceType.OVERGROWTH, 5.5f),
                new EssenceValue(EssenceType.EARTH, 2.5f));

        // Biome 48: 4.48 Dust-Silt Heath (Dust + Overgrowth Materia, plus Mirage + Dust on Silica Scarab)
        registerByIdIfPresent("dust_woven_talisman",
                new EssenceValue(EssenceType.DUST, 8.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 5.0f));
        registerByIdIfPresent("fused_silica_plate",
                new EssenceValue(EssenceType.MIRAGE, 3.5f),
                new EssenceValue(EssenceType.DUST, 2.5f));
        registerByIdIfPresent("silica_scarab_spawn_egg",
                new EssenceValue(EssenceType.MIRAGE, 4.5f),
                new EssenceValue(EssenceType.DUST, 3.5f));

        // Biome 49: 4.49 Crimson Orchard (Blood + Overgrowth Materia, plus Blood + Abyss on Nighthaunt Feline)
        registerByIdIfPresent("sinew_blade_turf",
                new EssenceValue(EssenceType.BLOOD, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f));
        registerByIdIfPresent("sinew_blade_turf_slab",
                new EssenceValue(EssenceType.BLOOD, 0.75f),
                new EssenceValue(EssenceType.OVERGROWTH, 0.5f));
        registerByIdIfPresent("sanguine_sap_press",
                new EssenceValue(EssenceType.BLOOD, 8.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 6.0f));
        registerByIdIfPresent("sanguine_heart_root_talisman",
                new EssenceValue(EssenceType.BLOOD, 8.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 6.0f));
        registerByIdIfPresent("nighthaunt_fur",
                new EssenceValue(EssenceType.BLOOD, 3.5f),
                new EssenceValue(EssenceType.ABYSS, 3.0f));
        registerByIdIfPresent("ironwood_heart_core",
                new EssenceValue(EssenceType.OVERGROWTH, 6.0f),
                new EssenceValue(EssenceType.BLOOD, 5.0f));
        registerByIdIfPresent("nighthaunt_feline_spawn_egg",
                new EssenceValue(EssenceType.BLOOD, 5.0f),
                new EssenceValue(EssenceType.ABYSS, 4.0f));
        registerByIdIfPresent("moss_core_ironroot_golem_spawn_egg",
                new EssenceValue(EssenceType.OVERGROWTH, 7.0f),
                new EssenceValue(EssenceType.BLOOD, 6.0f));

        // Biome 50: 4.50 Astral Grove (Astral + Overgrowth Materia, plus Astral + Mirage on Astral Mirage Stalker)
        registerByIdIfPresent("astral_wood_log",
                new EssenceValue(EssenceType.ASTRAL, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerByIdIfPresent("stripped_astral_wood_log",
                new EssenceValue(EssenceType.ASTRAL, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f));
        registerByIdIfPresent("astral_wood_planks",
                new EssenceValue(EssenceType.ASTRAL, 0.75f),
                new EssenceValue(EssenceType.OVERGROWTH, 0.5f));
        registerByIdIfPresent("astral_wood_leaves",
                new EssenceValue(EssenceType.ASTRAL, 1.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f));
        registerByIdIfPresent("astral_wood_sapling",
                new EssenceValue(EssenceType.ASTRAL, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerByIdIfPresent("constellation_wood_log",
                new EssenceValue(EssenceType.ASTRAL, 2.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 2.0f));
        registerByIdIfPresent("stripped_constellation_wood_log",
                new EssenceValue(EssenceType.ASTRAL, 3.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f));
        registerByIdIfPresent("constellation_wood_planks",
                new EssenceValue(EssenceType.ASTRAL, 0.75f),
                new EssenceValue(EssenceType.OVERGROWTH, 0.5f));
        registerByIdIfPresent("constellation_wood_leaves",
                new EssenceValue(EssenceType.ASTRAL, 1.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.0f));
        registerByIdIfPresent("constellation_wood_sapling",
                new EssenceValue(EssenceType.ASTRAL, 1.5f),
                new EssenceValue(EssenceType.OVERGROWTH, 1.5f));
        registerByIdIfPresent("liquid_starlight_bucket",
                new EssenceValue(EssenceType.ASTRAL, 12.0f),
                new EssenceValue(EssenceType.RADIANT, 3.0f));
        registerByIdIfPresent("star_moss_astrolabe_charm",
                new EssenceValue(EssenceType.ASTRAL, 8.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 6.0f));
        registerByIdIfPresent("star_dew_condenser",
                new EssenceValue(EssenceType.ASTRAL, 9.0f),
                new EssenceValue(EssenceType.OVERGROWTH, 6.0f));
        registerByIdIfPresent("mirage_dust",
                new EssenceValue(EssenceType.MIRAGE, 4.0f),
                new EssenceValue(EssenceType.ASTRAL, 3.0f));
        registerByIdIfPresent("stardust_whiskers",
                new EssenceValue(EssenceType.ASTRAL, 5.5f),
                new EssenceValue(EssenceType.MIRAGE, 4.5f));
        registerByIdIfPresent("astral_mirage_stalker_spawn_egg",
                new EssenceValue(EssenceType.ASTRAL, 6.0f),
                new EssenceValue(EssenceType.MIRAGE, 5.0f));
    }
}
