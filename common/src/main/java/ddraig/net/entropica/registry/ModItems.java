package ddraig.net.entropica.registry;

import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.component.VisWeaponState;
import ddraig.net.entropica.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PlaceOnWaterBlockItem;

import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.architectury.registry.registries.DeferredRegister;

import java.util.List;

public class ModItems {
    

    public static class ItemsWrapper {
        private final DeferredRegister<Item> parent = DeferredRegister.create("entropica", Registries.ITEM);

        public void register() {
            parent.register();
        }

        public void register(Object ignoredBus) {
            parent.register();
        }

        public <T extends Item> RegistrySupplier<T> registerItem(String name, java.util.function.Function<Item.Properties, T> factory) {
            return parent.register(name, () -> factory.apply(itemProperties(name)));
        }

        public <T extends Item> RegistrySupplier<T> register(String name, java.util.function.Function<ResourceLocation, T> factory) {
            return parent.register(name, () -> factory.apply(ResourceLocation.fromNamespaceAndPath("entropica", name)));
        }

        public java.util.Collection<RegistrySupplier<Item>> getEntries() {
            java.util.List<RegistrySupplier<Item>> list = new java.util.ArrayList<>();
            parent.forEach(list::add);
            return list;
        }
    }

    private static Item.Properties itemProperties(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("entropica", name)));
    }

    public static final ItemsWrapper ITEMS = new ItemsWrapper();

    // --- Standalone Items ---
    public static final RegistrySupplier<Item> ARCANUM_FOCUS = ITEMS.registerItem("arcanum_focus", properties -> new CastingApparatusItem(properties, ddraig.net.entropica.spell.apparatus.ApparatusType.ARCANUM_FOCUS));
    public static final RegistrySupplier<Item> SPELL_WAND = ITEMS.registerItem("wand", properties -> new CastingApparatusItem(properties, ddraig.net.entropica.spell.apparatus.ApparatusType.WAND));
    public static final RegistrySupplier<Item> SPELL_STAFF = ITEMS.registerItem("staff", properties -> new CastingApparatusItem(properties, ddraig.net.entropica.spell.apparatus.ApparatusType.STAFF));
    public static final RegistrySupplier<Item> SPELL_GRIMOIRE = ITEMS.registerItem("grimoire", properties -> new CastingApparatusItem(properties, ddraig.net.entropica.spell.apparatus.ApparatusType.GRIMOIRE));
    public static final RegistrySupplier<Item> MATERIA_VALUE_DETECTOR = ITEMS.registerItem("materia_value_detector", Item::new);
    public static final RegistrySupplier<Item> EIDOLON_PATHMARKER = ITEMS.registerItem("eidolon_pathmarker", properties -> new EidolonPathmarkerItem(properties.stacksTo(1)));
    public static final RegistrySupplier<Item> ENTROPIC_CODEX = ITEMS.registerItem("entropic_codex", properties -> new EntropicCodexItem(properties.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistrySupplier<Item> SACRIFICIAL_KNIFE = ITEMS.registerItem("sacrificial_knife", properties -> new SacrificialKnifeItem(properties.stacksTo(1).durability(100)));

    // Veil Fox Items
    public static final RegistrySupplier<Item> VEIL_SHARD = ITEMS.registerItem("veil_shard", Item::new);

    public static final RegistrySupplier<Item> MATERIA_BLESSING_SHARD = ITEMS.registerItem("materia_blessing_shard", Item::new);
    public static final RegistrySupplier<Item> RAW_RUBBER = ITEMS.registerItem("raw_rubber", Item::new);
    public static final RegistrySupplier<Item> ACIDIC_SPORE_NECTAR = ITEMS.registerItem("acidic_spore_nectar", Item::new);

    // --- Aetheric Vision Equipment ---
    public static final RegistrySupplier<Item> AETHERIC_MONOCLE = ITEMS.registerItem("aetheric_monocle", properties -> new ddraig.net.entropica.item.AethericVisionItem(
            properties.stacksTo(1).equippable(net.minecraft.world.entity.EquipmentSlot.HEAD)
    ));

    public static final RegistrySupplier<Item> ARCANE_BRICK_PIECE = ITEMS.registerItem("arcane_brick_piece", Item::new);
    public static final RegistrySupplier<Item> ARCANE_CLAY = ITEMS.registerItem("arcane_clay", Item::new);

    // --- Empty Ampoules ---
    public static final RegistrySupplier<Item> SMALL_AMPOULE = ITEMS.registerItem("small_ampoule", Item::new);
    public static final RegistrySupplier<Item> MEDIUM_AMPOULE = ITEMS.registerItem("medium_ampoule", Item::new);
    public static final RegistrySupplier<Item> LARGE_AMPOULE = ITEMS.registerItem("large_ampoule", Item::new);

    // --- Weapons & Tools ---
    public static final RegistrySupplier<Item> ESSENCE_HARVESTING_BLADE = ITEMS.registerItem("essence_harvesting_blade", properties -> new EssenceHarvestingBladeItem(
            properties.sword(ToolMaterial.DIAMOND, 3.0F, -2.4F)
    ));

    public static final RegistrySupplier<Item> SOULBOUND_BLADE = ITEMS.registerItem("soulbound_blade", properties -> new Item(
            properties.sword(ToolMaterial.DIAMOND, 0, -2.4F)
                    .component(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build())
                    .component(ModDataComponents.VIS_WEAPON_STATE.get(), new VisWeaponState.Builder(EssenceType.SOULFIRE, 6.0F, 1).build())
    ));

    public static final RegistrySupplier<Item> OBLIVION_BLADE = ITEMS.registerItem("oblivion_blade", properties -> new Item(
            properties.sword(ToolMaterial.NETHERITE, 0, -2.4F)
                    .component(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build())
                    .component(ModDataComponents.VIS_WEAPON_STATE.get(), new VisWeaponState.Builder(EssenceType.OBLIVION, 8.5F, 2).build())
    ));

    public static final RegistrySupplier<Item> TIDAL_TRIDENT = ITEMS.registerItem("tidal_trident", properties -> new Item(
            properties.sword(ToolMaterial.DIAMOND, 0, -2.4F)
                    .component(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build())
                    .component(ModDataComponents.VIS_WEAPON_STATE.get(), new VisWeaponState.Builder(EssenceType.WATER, 7.0F, 1).build())
    ));

    public static final RegistrySupplier<Item> VOID_SWORD = ITEMS.registerItem("void_sword", properties -> new Item(
            properties.sword(ToolMaterial.DIAMOND, 0, -2.4F)
                    .component(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build())
                    .component(ModDataComponents.VIS_WEAPON_STATE.get(), new VisWeaponState.Builder(EssenceType.VOID, 8.5F, 2).build())
    ));

    public static final RegistrySupplier<Item> BASALT_PICKAXE = ITEMS.registerItem("basalt_pickaxe",
            props -> new Item(props.pickaxe(ToolMaterial.STONE, 1.0F, -2.8F).durability(220)));
    public static final RegistrySupplier<Item> WHISPERWOOD_WAND = ITEMS.registerItem("whisperwood_wand", Item::new);
    public static final RegistrySupplier<Item> SHIMMERING_FOCUS = ITEMS.registerItem("shimmering_focus",
            ddraig.net.entropica.item.biome13.ShimmeringFocusItem::new);

    // --- Crafting Components ---
    // Metals & Alloys
    public static final RegistrySupplier<Item> ARCANITE_INGOT = ITEMS.registerItem("arcanite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_ingot"));
    public static final RegistrySupplier<Item> VISCANITE_INGOT = ITEMS.registerItem("viscanite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_ingot"));
    public static final RegistrySupplier<Item> RESONITE_INGOT = ITEMS.registerItem("resonite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_ingot"));
    public static final RegistrySupplier<Item> EIDOLITE_INGOT = ITEMS.registerItem("eidolite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.eidolite_ingot"));

    public static final RegistrySupplier<Item> CHARGED_ARCANITE_INGOT = ITEMS.registerItem("charged_arcanite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_arcanite_ingot"));
    public static final RegistrySupplier<Item> CHARGED_VISCANITE_INGOT = ITEMS.registerItem("charged_viscanite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_viscanite_ingot"));
    public static final RegistrySupplier<Item> CHARGED_RESONITE_INGOT = ITEMS.registerItem("charged_resonite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_resonite_ingot"));
    public static final RegistrySupplier<Item> CHARGED_EIDOLITE_INGOT = ITEMS.registerItem("charged_eidolite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_eidolite_ingot"));

    // T6-T10 Metals & Alloys
    public static final RegistrySupplier<Item> CAPUTITE_INGOT = ITEMS.registerItem("caputite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.caputite_ingot"));
    public static final RegistrySupplier<Item> CHARGED_CAPUTITE_INGOT = ITEMS.registerItem("charged_caputite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_caputite_ingot"));

    public static final RegistrySupplier<Item> SANGUINITE_INGOT = ITEMS.registerItem("sanguinite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.sanguinite_ingot"));
    public static final RegistrySupplier<Item> CHARGED_SANGUINITE_INGOT = ITEMS.registerItem("charged_sanguinite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_sanguinite_ingot"));

    public static final RegistrySupplier<Item> MERCURITE_INGOT = ITEMS.registerItem("mercurite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.mercurite_ingot"));
    public static final RegistrySupplier<Item> CHARGED_MERCURITE_INGOT = ITEMS.registerItem("charged_mercurite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_mercurite_ingot"));

    public static final RegistrySupplier<Item> EUCLIDITE_INGOT = ITEMS.registerItem("euclidite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.euclidite_ingot"));
    public static final RegistrySupplier<Item> CHARGED_EUCLIDITE_INGOT = ITEMS.registerItem("charged_euclidite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_euclidite_ingot"));

    public static final RegistrySupplier<Item> ATHANORITE_INGOT = ITEMS.registerItem("athanorite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.athanorite_ingot"));
    public static final RegistrySupplier<Item> CHARGED_ATHANORITE_INGOT = ITEMS.registerItem("charged_athanorite_ingot", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_athanorite_ingot"));

    public static final RegistrySupplier<Item> ARCANITE_NUGGET = ITEMS.registerItem("arcanite_nugget", Item::new);
    public static final RegistrySupplier<Item> VISCANITE_NUGGET = ITEMS.registerItem("viscanite_nugget", Item::new);
    public static final RegistrySupplier<Item> RESONITE_NUGGET = ITEMS.registerItem("resonite_nugget", Item::new);
    public static final RegistrySupplier<Item> EIDOLITE_NUGGET = ITEMS.registerItem("eidolite_nugget", Item::new);

    public static final RegistrySupplier<Item> CHARGED_ARCANITE_NUGGET = ITEMS.registerItem("charged_arcanite_nugget", Item::new);
    public static final RegistrySupplier<Item> CHARGED_VISCANITE_NUGGET = ITEMS.registerItem("charged_viscanite_nugget", Item::new);
    public static final RegistrySupplier<Item> CHARGED_RESONITE_NUGGET = ITEMS.registerItem("charged_resonite_nugget", Item::new);
    public static final RegistrySupplier<Item> CHARGED_EIDOLITE_NUGGET = ITEMS.registerItem("charged_eidolite_nugget", Item::new);

    // Wires, Filaments & Spools
    public static final RegistrySupplier<Item> ARCANITE_WIRE = ITEMS.registerItem("arcanite_wire", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_wire"));
    public static final RegistrySupplier<Item> VISCANITE_WIRE = ITEMS.registerItem("viscanite_wire", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_wire"));
    public static final RegistrySupplier<Item> RESONITE_WIRE = ITEMS.registerItem("resonite_wire", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_wire"));
    public static final RegistrySupplier<Item> EIDOLITE_WIRE = ITEMS.registerItem("eidolite_wire", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.eidolite_wire"));

    public static final RegistrySupplier<Item> COATED_ARCANITE_WIRE = ITEMS.registerItem("coated_arcanite_wire", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.coated_arcanite_wire"));
    public static final RegistrySupplier<Item> COATED_VISCANITE_WIRE = ITEMS.registerItem("coated_viscanite_wire", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.coated_viscanite_wire"));
    public static final RegistrySupplier<Item> COATED_RESONITE_WIRE = ITEMS.registerItem("coated_resonite_wire", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.coated_resonite_wire"));
    public static final RegistrySupplier<Item> COATED_EIDOLITE_WIRE = ITEMS.registerItem("coated_eidolite_wire", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.coated_eidolite_wire"));

    public static final RegistrySupplier<Item> ARCANITE_FILAMENT = ITEMS.registerItem("arcanite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_filament"));
    public static final RegistrySupplier<Item> VISCANITE_FILAMENT = ITEMS.registerItem("viscanite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_filament"));
    public static final RegistrySupplier<Item> RESONITE_FILAMENT = ITEMS.registerItem("resonite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_filament"));
    public static final RegistrySupplier<Item> EIDOLITE_FILAMENT = ITEMS.registerItem("eidolite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.eidolite_filament"));

    public static final RegistrySupplier<Item> ARCANITE_SPOOL = ITEMS.registerItem("arcanite_spool", properties -> new SpoolItem(properties.stacksTo(1), "tooltip.entropica.arcanite_spool", ARCANITE_WIRE, ARCANITE_FILAMENT));
    public static final RegistrySupplier<Item> VISCANITE_SPOOL = ITEMS.registerItem("viscanite_spool", properties -> new SpoolItem(properties.stacksTo(1), "tooltip.entropica.viscanite_spool", VISCANITE_WIRE, VISCANITE_FILAMENT));
    public static final RegistrySupplier<Item> RESONITE_SPOOL = ITEMS.registerItem("resonite_spool", properties -> new SpoolItem(properties.stacksTo(1), "tooltip.entropica.resonite_spool", RESONITE_WIRE, RESONITE_FILAMENT));
    public static final RegistrySupplier<Item> EIDOLITE_SPOOL = ITEMS.registerItem("eidolite_spool", properties -> new SpoolItem(properties.stacksTo(1), "tooltip.entropica.eidolite_spool", EIDOLITE_WIRE, EIDOLITE_FILAMENT));

    public static final RegistrySupplier<Item> CHARGED_ARCANITE_FILAMENT = ITEMS.registerItem("charged_arcanite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_arcanite_filament"));
    public static final RegistrySupplier<Item> CHARGED_VISCANITE_FILAMENT = ITEMS.registerItem("charged_viscanite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_viscanite_filament"));
    public static final RegistrySupplier<Item> CHARGED_RESONITE_FILAMENT = ITEMS.registerItem("charged_resonite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_resonite_filament"));
    public static final RegistrySupplier<Item> CHARGED_EIDOLITE_FILAMENT = ITEMS.registerItem("charged_eidolite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_eidolite_filament"));
    public static final RegistrySupplier<Item> COATED_ARCANITE_FILAMENT = ITEMS.registerItem("coated_arcanite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.coated_arcanite_filament"));
    public static final RegistrySupplier<Item> COATED_VISCANITE_FILAMENT = ITEMS.registerItem("coated_viscanite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.coated_viscanite_filament"));
    public static final RegistrySupplier<Item> COATED_RESONITE_FILAMENT = ITEMS.registerItem("coated_resonite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.coated_resonite_filament"));
    public static final RegistrySupplier<Item> COATED_EIDOLITE_FILAMENT = ITEMS.registerItem("coated_eidolite_filament", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.coated_eidolite_filament"));

    // Mechanical Parts
    public static final RegistrySupplier<Item> ARCANITE_FRAME = ITEMS.registerItem("arcanite_frame", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.reinforced_arcanite_frame"));
    public static final RegistrySupplier<Item> VISCANITE_FRAME = ITEMS.registerItem("viscanite_frame", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_frame"));

    // Gearsets
    public static final RegistrySupplier<Item> ARCANITE_GEARSET = ITEMS.registerItem("arcanite_gearset", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_gearset"));
    public static final RegistrySupplier<Item> VISCANITE_GEARSET = ITEMS.registerItem("viscanite_gearset", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_gearset"));
    public static final RegistrySupplier<Item> RESONITE_GEARSET = ITEMS.registerItem("resonite_gearset", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_gearset"));

    // Large Gears
    public static final RegistrySupplier<Item> ARCANITE_LARGE_GEAR = ITEMS.registerItem("arcanite_large_gear", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_large_gear"));
    public static final RegistrySupplier<Item> VISCANITE_LARGE_GEAR = ITEMS.registerItem("viscanite_large_gear", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_large_gear"));
    public static final RegistrySupplier<Item> RESONITE_LARGE_GEAR = ITEMS.registerItem("resonite_large_gear", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_large_gear"));

    // Small Gears
    public static final RegistrySupplier<Item> ARCANITE_SMALL_GEAR = ITEMS.registerItem("arcanite_small_gear", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_small_gear"));
    public static final RegistrySupplier<Item> VISCANITE_SMALL_GEAR = ITEMS.registerItem("viscanite_small_gear", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_small_gear"));
    public static final RegistrySupplier<Item> RESONITE_SMALL_GEAR = ITEMS.registerItem("resonite_small_gear", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_small_gear"));

    // Plates & Pistons
    public static final RegistrySupplier<Item> ARCANITE_PLATE = ITEMS.registerItem("arcanite_plate", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_plate"));
    public static final RegistrySupplier<Item> VISCANITE_PLATE = ITEMS.registerItem("viscanite_plate", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_plate"));
    public static final RegistrySupplier<Item> RESONITE_PLATE = ITEMS.registerItem("resonite_plate", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_plate"));
    public static final RegistrySupplier<Item> RESONITE_PISTON = ITEMS.registerItem("resonite_piston", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_piston"));

    public static final RegistrySupplier<Item> BELLOWS_CRANK_ASSEMBLY = ITEMS.registerItem("bellows_crank_assembly", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.bellows_crank_assembly"));
    public static final RegistrySupplier<Item> ENTROPIC_HEAT_SINK = ITEMS.registerItem("entropic_heat_sink", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.entropic_heat_sink"));

    // Fluid & Gas Machine Components
    public static final RegistrySupplier<Item> ARCANITE_ICHOR_VALVE = ITEMS.registerItem("arcanite_ichor_valve", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_ichor_valve"));
    public static final RegistrySupplier<Item> VISCANITE_HYDRAULIC_VALVE = ITEMS.registerItem("viscanite_hydraulic_valve", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_hydraulic_valve"));
    public static final RegistrySupplier<Item> ARCANITE_FUME_VALVE = ITEMS.registerItem("arcanite_fume_valve", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_fume_valve"));
    public static final RegistrySupplier<Item> VISCANITE_VAPOR_VALVE = ITEMS.registerItem("viscanite_vapor_valve", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_vapor_valve"));
    public static final RegistrySupplier<Item> AETHERIC_FLOW_REGULATOR = ITEMS.registerItem("aetheric_flow_regulator", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.aetheric_flow_regulator"));
    public static final RegistrySupplier<Item> VOID_SEALED_O_RING = ITEMS.registerItem("void_sealed_o_ring", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.void_sealed_o_ring"));
    public static final RegistrySupplier<Item> FUME_CONDENSER_COIL = ITEMS.registerItem("fume_condenser_coil", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.fume_condenser_coil"));
    public static final RegistrySupplier<Item> ICHOR_EVAPORATOR_COIL = ITEMS.registerItem("ichor_evaporator_coil", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.ichor_evaporator_coil"));

    // Standard Weapon & Tool Cores
    public static final RegistrySupplier<Item> ARCANITE_WEAPON_CORE = ITEMS.registerItem("arcanite_weapon_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_weapon_core"));
    public static final RegistrySupplier<Item> CHARGED_ARCANITE_WEAPON_CORE = ITEMS.registerItem("charged_arcanite_weapon_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_arcanite_weapon_core"));
    public static final RegistrySupplier<Item> ANCIENT_ARCANITE_WEAPON_CORE = ITEMS.registerItem("ancient_arcanite_weapon_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.ancient_arcanite_weapon_core"));

    public static final RegistrySupplier<Item> VISCANITE_WEAPON_CORE = ITEMS.registerItem("viscanite_weapon_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_weapon_core"));
    public static final RegistrySupplier<Item> CHARGED_VISCANITE_WEAPON_CORE = ITEMS.registerItem("charged_viscanite_weapon_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_viscanite_weapon_core"));
    public static final RegistrySupplier<Item> ANCIENT_VISCANITE_WEAPON_CORE = ITEMS.registerItem("ancient_viscanite_weapon_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.ancient_viscanite_weapon_core"));

    public static final RegistrySupplier<Item> RESONITE_WEAPON_CORE = ITEMS.registerItem("resonite_weapon_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_weapon_core"));
    public static final RegistrySupplier<Item> CHARGED_RESONITE_WEAPON_CORE = ITEMS.registerItem("charged_resonite_weapon_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_resonite_weapon_core"));
    public static final RegistrySupplier<Item> ANCIENT_RESONITE_WEAPON_CORE = ITEMS.registerItem("ancient_resonite_weapon_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.ancient_resonite_weapon_core"));

    public static final RegistrySupplier<Item> ARCANITE_TOOL_CORE = ITEMS.registerItem("arcanite_tool_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.arcanite_tool_core"));
    public static final RegistrySupplier<Item> CHARGED_ARCANITE_TOOL_CORE = ITEMS.registerItem("charged_arcanite_tool_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_arcanite_tool_core"));
    public static final RegistrySupplier<Item> ANCIENT_ARCANITE_TOOL_CORE = ITEMS.registerItem("ancient_arcanite_tool_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.ancient_arcanite_tool_core"));

    public static final RegistrySupplier<Item> VISCANITE_TOOL_CORE = ITEMS.registerItem("viscanite_tool_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_tool_core"));
    public static final RegistrySupplier<Item> CHARGED_VISCANITE_TOOL_CORE = ITEMS.registerItem("charged_viscanite_tool_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_viscanite_tool_core"));
    public static final RegistrySupplier<Item> ANCIENT_VISCANITE_TOOL_CORE = ITEMS.registerItem("ancient_viscanite_tool_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.ancient_viscanite_tool_core"));

    public static final RegistrySupplier<Item> RESONITE_TOOL_CORE = ITEMS.registerItem("resonite_tool_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_tool_core"));
    public static final RegistrySupplier<Item> CHARGED_RESONITE_TOOL_CORE = ITEMS.registerItem("charged_resonite_tool_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_resonite_tool_core"));
    public static final RegistrySupplier<Item> ANCIENT_RESONITE_TOOL_CORE = ITEMS.registerItem("ancient_resonite_tool_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.ancient_resonite_tool_core"));

    // Eidolite Unified Cores (For Constructs/Weapons/Tools)
    public static final RegistrySupplier<Item> EIDOLITE_CORE = ITEMS.registerItem("eidolite_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.eidolite_core"));
    public static final RegistrySupplier<Item> CHARGED_EIDOLITE_CORE = ITEMS.registerItem("charged_eidolite_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.charged_eidolite_core"));
    public static final RegistrySupplier<Item> ANCIENT_EIDOLITE_CORE = ITEMS.registerItem("ancient_eidolite_core", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.ancient_eidolite_core"));

    public static final RegistrySupplier<Item> SOUL_BOUND_COMMUTATOR = ITEMS.registerItem("soul_bound_commutator", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.soul_bound_commutator"));
    public static final RegistrySupplier<Item> VISCANITE_STATOR = ITEMS.registerItem("viscanite_stator", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.viscanite_stator"));
    public static final RegistrySupplier<Item> RESONITE_STATOR = ITEMS.registerItem("resonite_stator", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_stator"));

    // Shape Concepts (Swords)
    public static final RegistrySupplier<Item> GLADIUS_SHAPE_CONCEPT = ITEMS.registerItem("gladius_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> LONGSWORD_SHAPE_CONCEPT = ITEMS.registerItem("longsword_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> SHORTSWORD_SHAPE_CONCEPT = ITEMS.registerItem("shortsword_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> AKRAFENA_SHAPE_CONCEPT = ITEMS.registerItem("akrafena_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));

    // Shape Concepts (Axes)
    public static final RegistrySupplier<Item> HAND_AXE_SHAPE_CONCEPT = ITEMS.registerItem("hand_axe_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> WAR_AXE_SHAPE_CONCEPT = ITEMS.registerItem("war_axe_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> POLE_AXE_SHAPE_CONCEPT = ITEMS.registerItem("pole_axe_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> HALBERD_SHAPE_CONCEPT = ITEMS.registerItem("halberd_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> BEARD_AXE_SHAPE_CONCEPT = ITEMS.registerItem("beard_axe_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));

    // Shape Concepts (Bows)
    public static final RegistrySupplier<Item> SHORTBOW_SHAPE_CONCEPT = ITEMS.registerItem("shortbow_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> LONGBOW_SHAPE_CONCEPT = ITEMS.registerItem("longbow_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> CROSSBOW_SHAPE_CONCEPT = ITEMS.registerItem("crossbow_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> REPEATER_SHAPE_CONCEPT = ITEMS.registerItem("repeater_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> WAR_BOW_SHAPE_CONCEPT = ITEMS.registerItem("war_bow_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));

    // Shape Concepts (Tools)
    public static final RegistrySupplier<Item> PICKAXE_SHAPE_CONCEPT = ITEMS.registerItem("pickaxe_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> SHOVEL_SHAPE_CONCEPT = ITEMS.registerItem("shovel_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> ADZE_SHAPE_CONCEPT = ITEMS.registerItem("adze_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> PAXEL_SHAPE_CONCEPT = ITEMS.registerItem("paxel_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));

    // Shape Concepts (Others)
    public static final RegistrySupplier<Item> SPEAR_SHAPE_CONCEPT = ITEMS.registerItem("spear_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> MACE_SHAPE_CONCEPT = ITEMS.registerItem("mace_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> MORNING_STAR_SHAPE_CONCEPT = ITEMS.registerItem("morning_star_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));
    public static final RegistrySupplier<Item> WARHAMMER_SHAPE_CONCEPT = ITEMS.registerItem("warhammer_shape_concept", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.shape_concept"));

    // Standalone Crafting Item
    public static final RegistrySupplier<Item> ORBIS_ACCEPTOR = ITEMS.registerItem("orbis_acceptor", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.orbis_acceptor"));
    public static final RegistrySupplier<Item> SPELL_GEM = ITEMS.registerItem("spell_gem", SpellgemItem::new);
    public static final RegistrySupplier<Item> BLANK_SPELLGEM = ITEMS.registerItem("blank_spellgem", SpellgemItem::new);
    public static final RegistrySupplier<Item> SPELL_PARCHMENT = ITEMS.registerItem("spell_parchment", SpellParchmentItem::new);
    public static final RegistrySupplier<Item> BLANK_PARCHMENT = ITEMS.registerItem("blank_parchment", Item::new);
    public static final RegistrySupplier<Item> SCRIBING_INK = ITEMS.registerItem("scribing_ink", Item::new);
    public static final RegistrySupplier<Item> SPELLGEM_SEED = ITEMS.registerItem("spellgem_seed", SpellgemSeedItem::new);

    // Optical & Arcane Internals
    public static final RegistrySupplier<Item> FOCAL_LENS_ASSEMBLY = ITEMS.registerItem("focal_lens_assembly", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.focal_lens_assembly"));
    public static final RegistrySupplier<Item> AETHERIC_LOGIC_GATE = ITEMS.registerItem("aetheric_logic_gate", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.aetheric_logic_gate"));
    public static final RegistrySupplier<Item> REFRACTION_GRID_MESH = ITEMS.registerItem("refraction_grid_mesh", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.refraction_grid_mesh"));
    public static final RegistrySupplier<Item> ICHOR_CAPILLARY_TUBE = ITEMS.registerItem("ichor_capillary_tube", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.ichor_capillary_tube"));
    public static final RegistrySupplier<Item> MATERIA_CAPACITOR_PLATE = ITEMS.registerItem("materia_capacitor_plate", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.materia_capacitor_plate"));
    public static final RegistrySupplier<Item> HARMONIC_FEEDBACK_LOOP = ITEMS.registerItem("harmonic_feedback_loop", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.harmonic_feedback_loop"));
    public static final RegistrySupplier<Item> AETHERIC_PITCH_PIPE = ITEMS.registerItem("aetheric_pitch_pipe", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.aetheric_pitch_pipe"));
    public static final RegistrySupplier<Item> FREQUENCY_SPLITTER_PRISM = ITEMS.registerItem("frequency_splitter_prism", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.frequency_splitter_prism"));
    public static final RegistrySupplier<Item> TUNING_FORK = ITEMS.registerItem("tuning_fork", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.tuning_fork"));
    public static final RegistrySupplier<Item> RESONITE_TUNING_FORK = ITEMS.registerItem("resonite_tuning_fork", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.resonite_tuning_fork"));

    // --- VOID LOGISTICS ---
    public static final RegistrySupplier<Item> VOID_RESONANT_TUNING_FORK = ITEMS.registerItem("void_resonant_tuning_fork", VoidResonantTuningForkItem::new);
    public static final RegistrySupplier<Item> TETHER_ANCHOR_PIN = ITEMS.registerItem("tether_anchor_pin", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.tether_anchor_pin"));

    // ==========================================
    // --- RUNES (ELDER FUTHARK) ---
    // ==========================================
    public static final RegistrySupplier<Item> RUNE_FEHU = ITEMS.registerItem("rune_fehu", p -> new RuneItem(p, "ᚠ", "Fehu", "Wealth / Filtering"));
    public static final RegistrySupplier<Item> RUNE_URUZ = ITEMS.registerItem("rune_uruz", p -> new RuneItem(p, "ᚢ", "Uruz", "Strength / Speed"));
    public static final RegistrySupplier<Item> RUNE_THURISAZ = ITEMS.registerItem("rune_thurisaz", p -> new RuneItem(p, "ᚦ", "Thurisaz", "Gateway / Tearing"));
    public static final RegistrySupplier<Item> RUNE_ANSUZ = ITEMS.registerItem("rune_ansuz", p -> new RuneItem(p, "ᚨ", "Ansuz", "Signals / Redstone"));
    public static final RegistrySupplier<Item> RUNE_RAIDO = ITEMS.registerItem("rune_raido", p -> new RuneItem(p, "ᚱ", "Raido", "Journey / Routing"));
    public static final RegistrySupplier<Item> RUNE_KENAZ = ITEMS.registerItem("rune_kenaz", p -> new RuneItem(p, "ᚲ", "Kenaz", "Torch / Vision"));
    public static final RegistrySupplier<Item> RUNE_GEBO = ITEMS.registerItem("rune_gebo", p -> new RuneItem(p, "ᚷ", "Gebo", "Gift / Exchange"));
    public static final RegistrySupplier<Item> RUNE_WUNJO = ITEMS.registerItem("rune_wunjo", p -> new RuneItem(p, "ᚹ", "Wunjo", "Joy / Output"));
    public static final RegistrySupplier<Item> RUNE_HAGALAZ = ITEMS.registerItem("rune_hagalaz", p -> new RuneItem(p, "ᚺ", "Hagalaz", "Hail / Destruction"));
    public static final RegistrySupplier<Item> RUNE_NAUTHIZ = ITEMS.registerItem("rune_nauthiz", p -> new RuneItem(p, "ᚾ", "Nauthiz", "Need / Demand"));
    public static final RegistrySupplier<Item> RUNE_ISA = ITEMS.registerItem("rune_isa", p -> new RuneItem(p, "ᛁ", "Isa", "Ice / Stasis"));
    public static final RegistrySupplier<Item> RUNE_JERA = ITEMS.registerItem("rune_jera", p -> new RuneItem(p, "ᛃ", "Jera", "Harvest / Extraction"));
    public static final RegistrySupplier<Item> RUNE_EIHWAZ = ITEMS.registerItem("rune_eihwaz", p -> new RuneItem(p, "ᛇ", "Eihwaz", "Yew / Connection"));
    public static final RegistrySupplier<Item> RUNE_PERTHRO = ITEMS.registerItem("rune_perthro", p -> new RuneItem(p, "ᛈ", "Perthro", "Secret / Filtering"));
    public static final RegistrySupplier<Item> RUNE_ALGIZ = ITEMS.registerItem("rune_algiz", p -> new RuneItem(p, "ᛉ", "Algiz", "Protection / Warding"));
    public static final RegistrySupplier<Item> RUNE_SOWILO = ITEMS.registerItem("rune_sowilo", p -> new RuneItem(p, "ᛊ", "Sowilo", "Sun / Energy"));
    public static final RegistrySupplier<Item> RUNE_TIWAZ = ITEMS.registerItem("rune_tiwaz", p -> new RuneItem(p, "ᛏ", "Tiwaz", "Justice / Balancing"));
    public static final RegistrySupplier<Item> RUNE_BERKANO = ITEMS.registerItem("rune_berkano", p -> new RuneItem(p, "ᛒ", "Berkano", "Growth / Farming"));
    public static final RegistrySupplier<Item> RUNE_EHWAZ = ITEMS.registerItem("rune_ehwaz", p -> new RuneItem(p, "ᛖ", "Ehwaz", "Horse / Transit"));
    public static final RegistrySupplier<Item> RUNE_MANNAZ = ITEMS.registerItem("rune_mannaz", p -> new RuneItem(p, "ᛗ", "Mannaz", "Humanity / Player"));
    public static final RegistrySupplier<Item> RUNE_LAGUZ = ITEMS.registerItem("rune_laguz", p -> new RuneItem(p, "ᛚ", "Laguz", "Water / Fluid"));
    public static final RegistrySupplier<Item> RUNE_INGWAZ = ITEMS.registerItem("rune_ingwaz", p -> new RuneItem(p, "ᛜ", "Ingwaz", "Seed / Storage"));
    public static final RegistrySupplier<Item> RUNE_DAGAZ = ITEMS.registerItem("rune_dagaz", p -> new RuneItem(p, "ᛞ", "Dagaz", "Dawn / Splitting"));
    public static final RegistrySupplier<Item> RUNE_OTHALA = ITEMS.registerItem("rune_othala", p -> new RuneItem(p, "ᛟ", "Othala", "Heritage / Zoning"));

    // ==========================================
    // DYNAMIC ESSENCE ORBS & ESSENCE AMPOULES
    // ==========================================
    public static final RegistrySupplier<EssenceItem> FRAGMENT_ESSENCE = ITEMS.registerItem("fragment_essence", properties -> new EssenceItem(properties.fireResistant(), 0));

    public static final RegistrySupplier<EssenceItem> WEAK_ESSENCE = ITEMS.registerItem("weak_essence", properties -> new EssenceItem(properties.fireResistant(), 1));
    public static final RegistrySupplier<EssenceItem> AVERAGE_ESSENCE = ITEMS.registerItem("average_essence", properties -> new EssenceItem(properties.fireResistant(), 2));
    public static final RegistrySupplier<EssenceItem> STRONG_ESSENCE = ITEMS.registerItem("strong_essence", properties -> new EssenceItem(properties.fireResistant(), 3));

    public static final RegistrySupplier<EssenceAmpouleItem> SMALL_ESSENCE_AMPOULE = ITEMS.registerItem("small_essence_ampoule", properties -> new EssenceAmpouleItem(properties, 1));
    public static final RegistrySupplier<EssenceAmpouleItem> MEDIUM_ESSENCE_AMPOULE = ITEMS.registerItem("medium_essence_ampoule", properties -> new EssenceAmpouleItem(properties, 2));
    public static final RegistrySupplier<EssenceAmpouleItem> LARGE_ESSENCE_AMPOULE = ITEMS.registerItem("large_essence_ampoule", properties -> new EssenceAmpouleItem(properties, 3));

    public static final RegistrySupplier<Item> PROPAGATION_LENS = ITEMS.registerItem("propagation_lens", properties -> new ddraig.net.entropica.item.PropagationLensItem(properties));
    public static final RegistrySupplier<Item> AETHERIC_LENS = ITEMS.registerItem("aetheric_lens", properties -> new ddraig.net.entropica.item.AethericLensItem(properties));
    public static final RegistrySupplier<Item> VITAE_LENS = ITEMS.registerItem("vitae_lens", properties -> new ddraig.net.entropica.item.VitaeLensItem(properties));
    public static final RegistrySupplier<Item> MATERIA_LENS = ITEMS.registerItem("materia_lens", properties -> new ddraig.net.entropica.item.MateriaLensItem(properties));
    public static final RegistrySupplier<Item> ARKANIST_MONOCLE = ITEMS.registerItem("arkanist_monocle", properties -> new ddraig.net.entropica.item.ArkanistMonocleItem(properties));
    public static final RegistrySupplier<Item> RUBBER_TAP = ITEMS.registerItem("rubber_tap", properties -> new ddraig.net.entropica.item.RubberTapItem(properties));

    // --- Gravity Manipulation Gear & Items ---
    public static final RegistrySupplier<Item> GRAVITON_SOLES = ITEMS.registerItem("graviton_soles", properties -> new ddraig.net.entropica.item.GravitonSolesItem(properties));
    public static final RegistrySupplier<Item> INERTIAL_ANCHOR_AMULET = ITEMS.registerItem("inertial_anchor_amulet", properties -> new ddraig.net.entropica.item.InertialAnchorAmuletItem(properties));
    public static final RegistrySupplier<Item> ARCANITE_RING_BAND = ITEMS.registerItem("arcanite_ring_band", properties -> new EntropicaComponentItem(properties.stacksTo(16), "tooltip.entropica.arcanite_ring_band"));
    public static final RegistrySupplier<Item> SPACE_RING = ITEMS.registerItem("space_ring", properties -> new ddraig.net.entropica.item.SpaceRingItem(properties));
    public static final RegistrySupplier<Item> GRAVITON_WAND = ITEMS.registerItem("graviton_wand", properties -> new ddraig.net.entropica.item.GravitonWandItem(properties));
    public static final RegistrySupplier<Item> SINGULARITY_GRENADE = ITEMS.registerItem("singularity_grenade", properties -> new ddraig.net.entropica.item.SingularityGrenadeItem(properties));
    public static final RegistrySupplier<Item> FIRMAMENT_WEAVER = ITEMS.registerItem("firmament_weaver", properties -> new ddraig.net.entropica.item.FirmamentWeaverItem(properties));

    // --- Block Items ---
    public static final RegistrySupplier<BlockItem> GRAVITATIONAL_ANCHOR_ITEM = ITEMS.registerItem("gravitational_anchor", properties -> new BlockItem(ModBlocks.GRAVITATIONAL_ANCHOR.get(), properties));
    public static final RegistrySupplier<BlockItem> GRAV_LIFT_PROJECTOR_ITEM = ITEMS.registerItem("grav_lift_projector", properties -> new BlockItem(ModBlocks.GRAV_LIFT_PROJECTOR.get(), properties));
    public static final RegistrySupplier<BlockItem> TIDAL_PULSE_RESONATOR_ITEM = ITEMS.registerItem("tidal_pulse_resonator", properties -> new BlockItem(ModBlocks.TIDAL_PULSE_RESONATOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GRAVITY_CENTER_ITEM = ITEMS.registerItem("gravity_center", properties -> new BlockItem(ModBlocks.GRAVITY_CENTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CREATIVE_GRAVITY_CENTER_ITEM = ITEMS.registerItem("creative_gravity_center", properties -> new BlockItem(ModBlocks.CREATIVE_GRAVITY_CENTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GRAVITON_BOUNCEPAD_ITEM = ITEMS.registerItem("graviton_bouncepad", properties -> new BlockItem(ModBlocks.GRAVITON_BOUNCEPAD.get(), properties));
    public static final RegistrySupplier<BlockItem> ENTROPIC_ORE_ITEM = ITEMS.registerItem("entropic_ore", properties -> new BlockItem(ModBlocks.ENTROPIC_ORE.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_BLESSING_ITEM = ITEMS.registerItem("materia_blessing", properties -> new BlockItem(ModBlocks.MATERIA_BLESSING.get(), properties));
    public static final RegistrySupplier<BlockItem> GREATER_MATERIA_BLESSING_ITEM = ITEMS.registerItem("greater_materia_blessing", properties -> new BlockItem(ModBlocks.GREATER_MATERIA_BLESSING.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_FURNACE_ITEM = ITEMS.registerItem("materia_furnace", properties -> new BlockItem(ModBlocks.MATERIA_FURNACE.get(), properties));
    public static final RegistrySupplier<BlockItem> ENTROPIC_AUTO_SMELTER_ITEM = ITEMS.registerItem("entropic_auto_smelter", properties -> new BlockItem(ModBlocks.ENTROPIC_AUTO_SMELTER.get(), properties));

    // Multiblock Components
    public static final RegistrySupplier<BlockItem> ENTROPIC_CORE_ITEM = ITEMS.registerItem("entropic_core", properties -> new BlockItem(ModBlocks.ENTROPIC_CORE.get(), properties));
    public static final RegistrySupplier<BlockItem> ARCANE_BRICK_ITEM = ITEMS.registerItem("arcane_brick", properties -> new BlockItem(ModBlocks.ARCANE_BRICK.get(), properties));
    public static final RegistrySupplier<BlockItem> ARCANITE_PLATING_ITEM = ITEMS.registerItem("arcanite_plating", properties -> new BlockItem(ModBlocks.ARCANITE_PLATING.get(), properties));
    public static final RegistrySupplier<BlockItem> ARCANE_CLAY_BLOCK_ITEM = ITEMS.registerItem("arcane_clay_block", properties -> new BlockItem(ModBlocks.ARCANE_CLAY_BLOCK.get(), properties));
    public static final RegistrySupplier<BlockItem> ARCANE_FORGE_BASE_ITEM = ITEMS.registerItem("arcane_forge_base", properties -> new BlockItem(ModBlocks.ARCANE_FORGE_BASE.get(), properties));

    public static final RegistrySupplier<BlockItem> MATERIA_PLUME_ITEM = ITEMS.registerItem("materia_plume", properties -> new BlockItem(ModBlocks.MATERIA_PLUME.get(), properties));
    public static final RegistrySupplier<BlockItem> ESSENCE_RECEPTACLE_ITEM = ITEMS.registerItem("essence_receptacle", properties -> new BlockItem(ModBlocks.ESSENCE_RECEPTACLE.get(), properties));
    public static final RegistrySupplier<BlockItem> FURNACE_HATCH_ITEM = ITEMS.registerItem("furnace_hatch", properties -> new BlockItem(ModBlocks.FURNACE_HATCH.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_READOUT_ITEM = ITEMS.registerItem("materia_readout", properties -> new BlockItem(ModBlocks.VIS_READOUT.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_EXHAUST_ITEM = ITEMS.registerItem("materia_exhaust", properties -> new BlockItem(ModBlocks.MATERIA_EXHAUST.get(), properties));
    public static final RegistrySupplier<BlockItem> ESSENCE_READOUT_ITEM = ITEMS.registerItem("raw_materia_readout", properties -> new BlockItem(ModBlocks.ESSENCE_READOUT.get(), properties));
    public static final RegistrySupplier<BlockItem> CATALYST_RECEPTACLE_ITEM = ITEMS.registerItem("catalyst_receptacle", properties -> new BlockItem(ModBlocks.CATALYST_RECEPTACLE.get(), properties));

    // --- Extraction Multiblock & Machines ---
    public static final RegistrySupplier<BlockItem> MATERIA_SIMPLE_MACHINE_BLOCK_ITEM = ITEMS.registerItem("materia_simple_machine_block", properties -> new BlockItem(ModBlocks.MATERIA_SIMPLE_MACHINE_BLOCK.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_COMPLEX_MACHINE_BLOCK_ITEM = ITEMS.registerItem("materia_complex_machine_block", properties -> new BlockItem(ModBlocks.MATERIA_COMPLEX_MACHINE_BLOCK.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_INPUT_PORT_ITEM = ITEMS.registerItem("vapor_pneumatic_input_port", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_INPUT_PORT.get(), properties));
    public static final RegistrySupplier<BlockItem> HYDRAULIC_INPUT_PORT_ITEM = ITEMS.registerItem("hydraulic_input_port", properties -> new BlockItem(ModBlocks.HYDRAULIC_INPUT_PORT.get(), properties));
    public static final RegistrySupplier<BlockItem> EXTRACTOR_OUTPUT_PORT_ITEM = ITEMS.registerItem("extractor_output_port", properties -> new BlockItem(ModBlocks.EXTRACTOR_OUTPUT_PORT.get(), properties));
    public static final RegistrySupplier<BlockItem> ESSENCE_NODE_IDENTIFIER_BLOCK_ITEM = ITEMS.registerItem("essence_node_identifier_block", properties -> new BlockItem(ModBlocks.ESSENCE_NODE_IDENTIFIER_BLOCK.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_EXTRACTION_APPARATUS_ITEM = ITEMS.registerItem("materia_extraction_apparatus", properties -> new BlockItem(ModBlocks.MATERIA_EXTRACTION_APPARATUS.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_EXTRACTOR_BASE_ITEM = ITEMS.registerItem("materia_extractor_base", properties -> new BlockItem(ModBlocks.MATERIA_EXTRACTOR_BASE.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_MOTOR_ITEM = ITEMS.registerItem("materia_motor", properties -> new BlockItem(ModBlocks.MATERIA_MOTOR.get(), properties));

    // --- Dynamic Weapon Forging Blocks ---
    public static final RegistrySupplier<BlockItem> EIDOLIC_FOCAL_PEDESTAL_ITEM = ITEMS.registerItem("eidolic_focal_pedestal", properties -> new BlockItem(ModBlocks.EIDOLIC_FOCAL_PEDESTAL.get(), properties));
    public static final RegistrySupplier<BlockItem> ATTUNEMENT_PEDESTAL_ITEM = ITEMS.registerItem("attunement_pedestal", properties -> new BlockItem(ModBlocks.ATTUNEMENT_PEDESTAL.get(), properties));
    public static final RegistrySupplier<BlockItem> MORPHIC_LOOM_ITEM = ITEMS.registerItem("morphic_loom", properties -> new BlockItem(ModBlocks.MORPHIC_LOOM.get(), properties));

    // ==========================================
    // DYNAMIC EIDOLIC WEAPONS & TOOLS
    // ==========================================

    public static final RegistrySupplier<Item> DYNAMIC_SWORD = ITEMS.register("dynamic_sword",
            name -> new DynamicVisWeaponItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_AXE = ITEMS.register("dynamic_axe",
            name -> new DynamicVisWeaponItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_PICKAXE = ITEMS.register("dynamic_pickaxe",
            name -> new DynamicVisWeaponItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_SHOVEL = ITEMS.register("dynamic_shovel",
            name -> new DynamicVisWeaponItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_ADZE = ITEMS.register("dynamic_adze",
            name -> new DynamicVisWeaponItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_PAXEL = ITEMS.register("dynamic_paxel",
            name -> new DynamicVisWeaponItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_SPEAR = ITEMS.register("dynamic_spear",
            name -> new DynamicVisWeaponItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_MACE = ITEMS.register("dynamic_mace",
            name -> new DynamicVisWeaponItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_MORNING_STAR = ITEMS.register("dynamic_morning_star",
            name -> new DynamicVisWeaponItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_WARHAMMER = ITEMS.register("dynamic_warhammer",
            name -> new DynamicVisWeaponItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_SHORTBOW = ITEMS.register("dynamic_shortbow",
            name -> new DynamicVisBowItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_LONGBOW = ITEMS.register("dynamic_longbow",
            name -> new DynamicVisBowItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_WAR_BOW = ITEMS.register("dynamic_war_bow",
            name -> new DynamicVisBowItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_CROSSBOW = ITEMS.register("dynamic_crossbow",
            name -> new DynamicVisCrossbowItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> DYNAMIC_REPEATER = ITEMS.register("dynamic_repeater",
            name -> new DynamicVisCrossbowItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, name))));

    public static final RegistrySupplier<Item> ORBIS_CELL_ITEM = ITEMS.registerItem("orbis_cell", properties -> new OrbisCellItem(ModBlocks.ORBIS_CELL.get(), properties));

    // Base Ampoules (Empty)
    public static final RegistrySupplier<Item> SMALL_AMPOULE_BASE = ITEMS.registerItem("small_ampoule_base", properties -> new Item(properties.stacksTo(64)));
    public static final RegistrySupplier<Item> MEDIUM_AMPOULE_BASE = ITEMS.registerItem("medium_ampoule_base", properties -> new Item(properties.stacksTo(64)));
    public static final RegistrySupplier<Item> LARGE_AMPOULE_BASE = ITEMS.registerItem("large_ampoule_base", properties -> new Item(properties.stacksTo(64)));

    // Materia Fume Ampoules (Filled) - RENAMED FROM MANA_AMPOULE
    public static final RegistrySupplier<VisFumeAmpouleItem> SMALL_MATERIA_FUMUS_AMPOULE = ITEMS.registerItem("small_materia_fumus_ampoule", properties -> new VisFumeAmpouleItem(properties.stacksTo(16), 4, SMALL_AMPOULE_BASE));
    public static final RegistrySupplier<VisFumeAmpouleItem> MEDIUM_MATERIA_FUMUS_AMPOULE = ITEMS.registerItem("medium_materia_fumus_ampoule", properties -> new VisFumeAmpouleItem(properties.stacksTo(16), 16, MEDIUM_AMPOULE_BASE));
    public static final RegistrySupplier<VisFumeAmpouleItem> LARGE_MATERIA_FUMUS_AMPOULE = ITEMS.registerItem("large_materia_fumus_ampoule", properties -> new VisFumeAmpouleItem(properties.stacksTo(16), 64, LARGE_AMPOULE_BASE));

    // Materia Fume Network Items
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_COPPER_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_copper", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_COPPER.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_VALVE_ITEM = ITEMS.registerItem("vapor_pneumatic_valve", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_VALVE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_ONE_WAY_VALVE_ITEM = ITEMS.registerItem("vapor_pneumatic_one_way_valve", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_ONE_WAY_VALVE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_DIVERTER_ITEM = ITEMS.registerItem("vapor_pneumatic_diverter", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_DIVERTER.get(), properties));
    public static final RegistrySupplier<BlockItem> CREATIVE_MATERIA_GENERATOR_ITEM = ITEMS.registerItem("creative_materia_generator", properties -> new BlockItem(ModBlocks.CREATIVE_MATERIA_GENERATOR.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_PUMP_ITEM = ITEMS.registerItem("materia_pump", properties -> new BlockItem(ModBlocks.MATERIA_PUMP.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_IRON_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_iron", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_IRON.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_GOLD_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_gold", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_GOLD.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_ARCANITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_arcanite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_ARCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_DIAMOND_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_diamond", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_DIAMOND.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_VISCANITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_viscanite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_VISCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_RESONITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_resonite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_RESONITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_CHARGED_ARCANITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_charged_arcanite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_ARCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_CHARGED_VISCANITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_charged_viscanite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_VISCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_CHARGED_RESONITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_charged_resonite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_RESONITE.get(), properties));

    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_CAPUTITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_caputite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_CAPUTITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_CHARGED_CAPUTITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_charged_caputite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_CAPUTITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_SANGUINITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_sanguinite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_SANGUINITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_CHARGED_SANGUINITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_charged_sanguinite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_SANGUINITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_MERCURITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_mercurite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_MERCURITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_CHARGED_MERCURITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_charged_mercurite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_MERCURITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_EUCLIDITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_euclidite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_EUCLIDITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_CHARGED_EUCLIDITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_charged_euclidite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_EUCLIDITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_ATHANORITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_athanorite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_ATHANORITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VAPOR_PNEUMATIC_PIPE_CHARGED_ATHANORITE_ITEM = ITEMS.registerItem("vapor_pneumatic_pipe_charged_athanorite", properties -> new BlockItem(ModBlocks.VAPOR_PNEUMATIC_PIPE_CHARGED_ATHANORITE.get(), properties));
    public static final RegistrySupplier<BlockItem> HYDRAULIC_PIPELINE_IRON_ITEM = ITEMS.registerItem("hydraulic_pipeline_iron", properties -> new BlockItem(ModBlocks.HYDRAULIC_PIPELINE_IRON.get(), properties));
    public static final RegistrySupplier<BlockItem> HYDRAULIC_PIPELINE_ARCANITE_ITEM = ITEMS.registerItem("hydraulic_pipeline_arcanite", properties -> new BlockItem(ModBlocks.HYDRAULIC_PIPELINE_ARCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> HYDRAULIC_PIPELINE_VISCANITE_ITEM = ITEMS.registerItem("hydraulic_pipeline_viscanite", properties -> new BlockItem(ModBlocks.HYDRAULIC_PIPELINE_VISCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> HYDRAULIC_PIPELINE_RESONITE_ITEM = ITEMS.registerItem("hydraulic_pipeline_resonite", properties -> new BlockItem(ModBlocks.HYDRAULIC_PIPELINE_RESONITE.get(), properties));
    public static final RegistrySupplier<BlockItem> HYDRAULIC_PIPELINE_CHARGED_ARCANITE_ITEM = ITEMS.registerItem("hydraulic_pipeline_charged_arcanite", properties -> new BlockItem(ModBlocks.HYDRAULIC_PIPELINE_CHARGED_ARCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> HYDRAULIC_PIPELINE_CHARGED_VISCANITE_ITEM = ITEMS.registerItem("hydraulic_pipeline_charged_viscanite", properties -> new BlockItem(ModBlocks.HYDRAULIC_PIPELINE_CHARGED_VISCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> HYDRAULIC_PIPELINE_CHARGED_RESONITE_ITEM = ITEMS.registerItem("hydraulic_pipeline_charged_resonite", properties -> new BlockItem(ModBlocks.HYDRAULIC_PIPELINE_CHARGED_RESONITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VOLTAIC_CONDUIT_ARCANITE_ITEM = ITEMS.registerItem("voltaic_conduit_arcanite", properties -> new BlockItem(ModBlocks.VOLTAIC_CONDUIT_ARCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VOLTAIC_CONDUIT_VISCANITE_ITEM = ITEMS.registerItem("voltaic_conduit_viscanite", properties -> new BlockItem(ModBlocks.VOLTAIC_CONDUIT_VISCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VOLTAIC_CONDUIT_RESONITE_ITEM = ITEMS.registerItem("voltaic_conduit_resonite", properties -> new BlockItem(ModBlocks.VOLTAIC_CONDUIT_RESONITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VOLTAIC_CONDUIT_CHARGED_ARCANITE_ITEM = ITEMS.registerItem("voltaic_conduit_charged_arcanite", properties -> new BlockItem(ModBlocks.VOLTAIC_CONDUIT_CHARGED_ARCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VOLTAIC_CONDUIT_CHARGED_VISCANITE_ITEM = ITEMS.registerItem("voltaic_conduit_charged_viscanite", properties -> new BlockItem(ModBlocks.VOLTAIC_CONDUIT_CHARGED_VISCANITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VOLTAIC_CONDUIT_CHARGED_RESONITE_ITEM = ITEMS.registerItem("voltaic_conduit_charged_resonite", properties -> new BlockItem(ModBlocks.VOLTAIC_CONDUIT_CHARGED_RESONITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VISCOUS_AGITATOR_CAPUTITE_ITEM = ITEMS.registerItem("viscous_agitator_caputite", properties -> new BlockItem(ModBlocks.VISCOUS_AGITATOR_CAPUTITE.get(), properties));
    public static final RegistrySupplier<BlockItem> VISCOUS_AGITATOR_CHARGED_CAPUTITE_ITEM = ITEMS.registerItem("viscous_agitator_charged_caputite", properties -> new BlockItem(ModBlocks.VISCOUS_AGITATOR_CHARGED_CAPUTITE.get(), properties));
    public static final RegistrySupplier<BlockItem> SANGUINE_CONDUIT_SANGUINITE_ITEM = ITEMS.registerItem("sanguine_conduit_sanguinite", properties -> new BlockItem(ModBlocks.SANGUINE_CONDUIT_SANGUINITE.get(), properties));
    public static final RegistrySupplier<BlockItem> SANGUINE_CONDUIT_CHARGED_SANGUINITE_ITEM = ITEMS.registerItem("sanguine_conduit_charged_sanguinite", properties -> new BlockItem(ModBlocks.SANGUINE_CONDUIT_CHARGED_SANGUINITE.get(), properties));
    public static final RegistrySupplier<BlockItem> EQUILIBRIUM_CONDUIT_MERCURITE_ITEM = ITEMS.registerItem("equilibrium_conduit_mercurite", properties -> new BlockItem(ModBlocks.EQUILIBRIUM_CONDUIT_MERCURITE.get(), properties));
    public static final RegistrySupplier<BlockItem> EQUILIBRIUM_CONDUIT_CHARGED_MERCURITE_ITEM = ITEMS.registerItem("equilibrium_conduit_charged_mercurite", properties -> new BlockItem(ModBlocks.EQUILIBRIUM_CONDUIT_CHARGED_MERCURITE.get(), properties));
    public static final RegistrySupplier<BlockItem> PRISTINE_CONDUIT_EUCLIDITE_ITEM = ITEMS.registerItem("pristine_conduit_euclidite", properties -> new BlockItem(ModBlocks.PRISTINE_CONDUIT_EUCLIDITE.get(), properties));
    public static final RegistrySupplier<BlockItem> PRISTINE_CONDUIT_CHARGED_EUCLIDITE_ITEM = ITEMS.registerItem("pristine_conduit_charged_euclidite", properties -> new BlockItem(ModBlocks.PRISTINE_CONDUIT_CHARGED_EUCLIDITE.get(), properties));
    public static final RegistrySupplier<BlockItem> ATHANOR_CONDUIT_ATHANORITE_ITEM = ITEMS.registerItem("athanor_conduit_athanorite", properties -> new BlockItem(ModBlocks.ATHANOR_CONDUIT_ATHANORITE.get(), properties));
    public static final RegistrySupplier<BlockItem> ATHANOR_CONDUIT_CHARGED_ATHANORITE_ITEM = ITEMS.registerItem("athanor_conduit_charged_athanorite", properties -> new BlockItem(ModBlocks.ATHANOR_CONDUIT_CHARGED_ATHANORITE.get(), properties));
    public static final RegistrySupplier<OrbisCellItem> SUBLIMATED_ORBIS_CELL_ITEM = ITEMS.registerItem("sublimated_orbis_cell", properties -> new OrbisCellItem(ModBlocks.SUBLIMATED_ORBIS_CELL.get(), properties));
    public static final RegistrySupplier<OrbisCellItem> PNEUMATIC_CALIX_ITEM = ITEMS.registerItem("pneumatic_calix", properties -> new OrbisCellItem(ModBlocks.PNEUMATIC_CALIX.get(), properties));
    public static final RegistrySupplier<OrbisCellItem> VOLTAIC_CALIX_ITEM = ITEMS.registerItem("voltaic_calix", properties -> new OrbisCellItem(ModBlocks.VOLTAIC_CALIX.get(), properties));
    public static final RegistrySupplier<OrbisCellItem> MATRIX_CALIX_ITEM = ITEMS.registerItem("matrix_calix", properties -> new OrbisCellItem(ModBlocks.MATRIX_CALIX.get(), properties));
    public static final RegistrySupplier<OrbisCellItem> THECA_CELL_ITEM = ITEMS.registerItem("theca_cell", properties -> new OrbisCellItem(ModBlocks.THECA_CELL.get(), properties));
    public static final RegistrySupplier<OrbisCellItem> VAS_CELL_ITEM = ITEMS.registerItem("vas_cell", properties -> new OrbisCellItem(ModBlocks.VAS_CELL.get(), properties));
    public static final RegistrySupplier<OrbisCellItem> MONAD_CORE_ITEM = ITEMS.registerItem("monad_core", properties -> new OrbisCellItem(ModBlocks.MONAD_CORE.get(), properties));
    public static final RegistrySupplier<OrbisCellItem> ATHANOR_CORE_ITEM = ITEMS.registerItem("athanor_core", properties -> new OrbisCellItem(ModBlocks.ATHANOR_CORE.get(), properties));
    public static final RegistrySupplier<BlockItem> DECOMPRESSION_COUPLING_ITEM = ITEMS.registerItem("decompression_coupling", properties -> new BlockItem(ModBlocks.DECOMPRESSION_COUPLING.get(), properties));

    public static final RegistrySupplier<BlockItem> CREATIVE_PARTICLE_GENERATOR_ITEM = ITEMS.registerItem("creative_particle_generator", properties -> new BlockItem(ModBlocks.CREATIVE_PARTICLE_GENERATOR.get(), properties));

    // ---  Materia Fume Pressure Vessel Items ---
    public static final RegistrySupplier<BlockItem> MATERIA_VESSEL_CONTROLLER_ITEM = ITEMS.registerItem("materia_vessel_controller", properties -> new BlockItem(ModBlocks.MATERIA_VESSEL_CONTROLLER.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_VESSEL_PORT_ITEM = ITEMS.registerItem("materia_vessel_port", properties -> new BlockItem(ModBlocks.MATERIA_VESSEL_PORT.get(), properties));
    public static final RegistrySupplier<BlockItem> ESSENCE_ENRICHED_GLASS_ITEM = ITEMS.registerItem("essence_enriched_glass", properties -> new BlockItem(AestheticGlassRegistry.ESSENCE_ENRICHED_GLASS.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_FUMUS_STRENGTHENED_GLASS_ITEM = ITEMS.registerItem("materia_fumus_strengthened_glass", properties -> new BlockItem(AestheticGlassRegistry.MATERIA_FUMUS_STRENGTHENED_GLASS.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_LIQUIDA_ENRICHED_GLASS_ITEM = ITEMS.registerItem("materia_liquida_enriched_glass", properties -> new BlockItem(AestheticGlassRegistry.MATERIA_LIQUIDA_ENRICHED_GLASS.get(), properties));
    public static final RegistrySupplier<BlockItem> FRAGMENT_LATTICE_GLASS_ITEM = ITEMS.registerItem("fragment_lattice_glass", properties -> new BlockItem(AestheticGlassRegistry.FRAGMENT_LATTICE_GLASS.get(), properties));

    // --- Materia Fume Pressure Chamber Items ---
    public static final RegistrySupplier<BlockItem> MATERIA_PRESSURE_CHAMBER_CONTROLLER_ITEM = ITEMS.registerItem("materia_pressure_chamber_controller", properties -> new BlockItem(ModBlocks.MATERIA_PRESSURE_CHAMBER_CONTROLLER.get(), properties));
    public static final RegistrySupplier<BlockItem> ENRICHMENT_TABLE_ITEM = ITEMS.registerItem("enrichment_table", properties -> new BlockItem(ModBlocks.ENRICHMENT_TABLE.get(), properties));

    // --- Void Rifts Item ---
    public static final RegistrySupplier<BlockItem> VOID_RIFT_ITEM = ITEMS.registerItem("void_rift", properties -> new BlockItem(ModBlocks.VOID_RIFT.get(), properties));

    
    // --- Astral-Veil Willow & Void-Blight Mangrove BlockItems ---
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_LOG_ITEM = ITEMS.registerItem("astral_veil_willow_log", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_ASTRAL_VEIL_WILLOW_LOG_ITEM = ITEMS.registerItem("stripped_astral_veil_willow_log", properties -> new BlockItem(ModBlocks.STRIPPED_ASTRAL_VEIL_WILLOW_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_PLANKS_ITEM = ITEMS.registerItem("astral_veil_willow_planks", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_LEAVES_ITEM = ITEMS.registerItem("astral_veil_willow_leaves", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_SAPLING_ITEM = ITEMS.registerItem("astral_veil_willow_sapling", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_SAPLING.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_VINES_ITEM = ITEMS.registerItem("astral_veil_willow_vines", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_VINES.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_LOG_ITEM = ITEMS.registerItem("void_blight_mangrove_log", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_VOID_BLIGHT_MANGROVE_LOG_ITEM = ITEMS.registerItem("stripped_void_blight_mangrove_log", properties -> new BlockItem(ModBlocks.STRIPPED_VOID_BLIGHT_MANGROVE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_PLANKS_ITEM = ITEMS.registerItem("void_blight_mangrove_planks", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_LEAVES_ITEM = ITEMS.registerItem("void_blight_mangrove_leaves", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_ROOT_ITEM = ITEMS.registerItem("void_blight_mangrove_root", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_ROOT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_SAPLING_ITEM = ITEMS.registerItem("void_blight_mangrove_sapling", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_SAPLING.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> VOID_BLIGHT_POD = ITEMS.registerItem("void_blight_pod", properties -> new Item(properties.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).build())));

    // --- Nether Flora BlockItems ---
    public static final RegistrySupplier<BlockItem> SPORE_CANNON_PUFFBALL_ITEM = ITEMS.registerItem("spore_cannon_puffball", properties -> new BlockItem(ModBlocks.SPORE_CANNON_PUFFBALL.get(), properties));
    public static final RegistrySupplier<BlockItem> PYRE_THORN_LAUNCHER_ITEM = ITEMS.registerItem("pyre_thorn_launcher", properties -> new BlockItem(ModBlocks.PYRE_THORN_LAUNCHER.get(), properties));
    public static final RegistrySupplier<BlockItem> SPORE_BEARING_PITCHER_PLUMP_ITEM = ITEMS.registerItem("spore_bearing_pitcher_plump", properties -> new BlockItem(ModBlocks.SPORE_BEARING_PITCHER_PLUMP.get(), properties));
    public static final RegistrySupplier<BlockItem> BLOOD_TENDRIL_BRAMBLE_ITEM = ITEMS.registerItem("blood_tendril_bramble", properties -> new BlockItem(ModBlocks.BLOOD_TENDRIL_BRAMBLE.get(), properties));
    public static final RegistrySupplier<BlockItem> SOOT_VEIL_BLIGHT_CAP_ITEM = ITEMS.registerItem("soot_veil_blight_cap", properties -> new BlockItem(ModBlocks.SOOT_VEIL_BLIGHT_CAP.get(), properties));
    public static final RegistrySupplier<BlockItem> MAGMA_GRIP_TENDRILS_ITEM = ITEMS.registerItem("magma_grip_tendrils", properties -> new BlockItem(ModBlocks.MAGMA_GRIP_TENDRILS.get(), properties));

    // --- Flora & Wood BlockItems ---
    public static final RegistrySupplier<BlockItem> RUBBER_LOG_ITEM = ITEMS.registerItem("rubber_log", properties -> new BlockItem(ModBlocks.RUBBER_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_WOOD_ITEM = ITEMS.registerItem("rubber_wood", properties -> new BlockItem(ModBlocks.RUBBER_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_RUBBER_LOG_ITEM = ITEMS.registerItem("stripped_rubber_log", properties -> new BlockItem(ModBlocks.STRIPPED_RUBBER_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_RUBBER_WOOD_ITEM = ITEMS.registerItem("stripped_rubber_wood", properties -> new BlockItem(ModBlocks.STRIPPED_RUBBER_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_PLANKS_ITEM = ITEMS.registerItem("rubber_planks", properties -> new BlockItem(ModBlocks.RUBBER_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_LEAVES_ITEM = ITEMS.registerItem("rubber_leaves", properties -> new BlockItem(ModBlocks.RUBBER_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_SAPLING_ITEM = ITEMS.registerItem("rubber_sapling", properties -> new BlockItem(ModBlocks.RUBBER_SAPLING.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SHIMMERPETAL_ITEM = ITEMS.registerItem("shimmerpetal", properties -> new BlockItem(ModBlocks.SHIMMERPETAL.get(), properties.useBlockDescriptionPrefix()));

    // --- Silver Pine Wood Set & Rimebloom Items ---
    public static final RegistrySupplier<BlockItem> SILVER_PINE_LOG_ITEM = ITEMS.registerItem("silver_pine_log", properties -> new BlockItem(ModBlocks.SILVER_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_WOOD_ITEM = ITEMS.registerItem("silver_pine_wood", properties -> new BlockItem(ModBlocks.SILVER_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_SILVER_PINE_LOG_ITEM = ITEMS.registerItem("stripped_silver_pine_log", properties -> new BlockItem(ModBlocks.STRIPPED_SILVER_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_SILVER_PINE_WOOD_ITEM = ITEMS.registerItem("stripped_silver_pine_wood", properties -> new BlockItem(ModBlocks.STRIPPED_SILVER_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_PLANKS_ITEM = ITEMS.registerItem("silver_pine_planks", properties -> new BlockItem(ModBlocks.SILVER_PINE_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_LEAVES_ITEM = ITEMS.registerItem("silver_pine_leaves", properties -> new BlockItem(ModBlocks.SILVER_PINE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_SAPLING_ITEM = ITEMS.registerItem("silver_pine_sapling", properties -> new BlockItem(ModBlocks.SILVER_PINE_SAPLING.get(), properties.useBlockDescriptionPrefix()));
    
    // --- Ores & Crystals BlockItems ---
    public static final RegistrySupplier<BlockItem> VORPALITE_ORE_ITEM = ITEMS.registerItem("vorpalite_ore", properties -> new BlockItem(ModBlocks.VORPALITE_ORE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SORROWSTONE_ORE_ITEM = ITEMS.registerItem("sorrowstone_ore", properties -> new BlockItem(ModBlocks.SORROWSTONE_ORE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> UMBRALITE_ORE_ITEM = ITEMS.registerItem("umbralite_ore", properties -> new BlockItem(ModBlocks.UMBRALITE_ORE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SMALL_AETERIUM_BUD_ITEM = ITEMS.registerItem("small_aeterium_bud", properties -> new BlockItem(ModBlocks.SMALL_AETERIUM_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MEDIUM_AETERIUM_BUD_ITEM = ITEMS.registerItem("medium_aeterium_bud", properties -> new BlockItem(ModBlocks.MEDIUM_AETERIUM_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LARGE_AETERIUM_BUD_ITEM = ITEMS.registerItem("large_aeterium_bud", properties -> new BlockItem(ModBlocks.LARGE_AETERIUM_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AETERIUM_CLUSTER_ITEM = ITEMS.registerItem("aeterium_cluster", properties -> new BlockItem(ModBlocks.AETERIUM_CLUSTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BUDDING_AETERIUM_ITEM = ITEMS.registerItem("budding_aeterium", properties -> new BlockItem(ModBlocks.BUDDING_AETERIUM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AETERIUM_CRYSTAL_BLOCK_ITEM = ITEMS.registerItem("aeterium_crystal_block", properties -> new BlockItem(ModBlocks.AETERIUM_CRYSTAL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SMALL_IGNISITE_BUD_ITEM = ITEMS.registerItem("small_ignisite_bud", properties -> new BlockItem(ModBlocks.SMALL_IGNISITE_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MEDIUM_IGNISITE_BUD_ITEM = ITEMS.registerItem("medium_ignisite_bud", properties -> new BlockItem(ModBlocks.MEDIUM_IGNISITE_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LARGE_IGNISITE_BUD_ITEM = ITEMS.registerItem("large_ignisite_bud", properties -> new BlockItem(ModBlocks.LARGE_IGNISITE_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> IGNISITE_CLUSTER_ITEM = ITEMS.registerItem("ignisite_cluster", properties -> new BlockItem(ModBlocks.IGNISITE_CLUSTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BUDDING_IGNISITE_ITEM = ITEMS.registerItem("budding_ignisite", properties -> new BlockItem(ModBlocks.BUDDING_IGNISITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> IGNISITE_CRYSTAL_BLOCK_ITEM = ITEMS.registerItem("ignisite_crystal_block", properties -> new BlockItem(ModBlocks.IGNISITE_CRYSTAL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SMALL_MORTISITE_BUD_ITEM = ITEMS.registerItem("small_mortisite_bud", properties -> new BlockItem(ModBlocks.SMALL_MORTISITE_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MEDIUM_MORTISITE_BUD_ITEM = ITEMS.registerItem("medium_mortisite_bud", properties -> new BlockItem(ModBlocks.MEDIUM_MORTISITE_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LARGE_MORTISITE_BUD_ITEM = ITEMS.registerItem("large_mortisite_bud", properties -> new BlockItem(ModBlocks.LARGE_MORTISITE_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MORTISITE_CLUSTER_ITEM = ITEMS.registerItem("mortisite_cluster", properties -> new BlockItem(ModBlocks.MORTISITE_CLUSTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BUDDING_MORTISITE_ITEM = ITEMS.registerItem("budding_mortisite", properties -> new BlockItem(ModBlocks.BUDDING_MORTISITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MORTISITE_CRYSTAL_BLOCK_ITEM = ITEMS.registerItem("mortisite_crystal_block", properties -> new BlockItem(ModBlocks.MORTISITE_CRYSTAL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ESSENCE_REPULSION_WARD_ITEM = ITEMS.registerItem("essence_repulsion_ward", properties -> new BlockItem(ModBlocks.ESSENCE_REPULSION_WARD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RIMEBLOOM_ITEM = ITEMS.registerItem("rimebloom", properties -> new BlockItem(ModBlocks.RIMEBLOOM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AEGIS_ROSE_ITEM = ITEMS.registerItem("aegis_rose", properties -> new BlockItem(ModBlocks.AEGIS_ROSE.get(), properties));
    public static final RegistrySupplier<BlockItem> AMBER_NECTAR_BLOSSOM_ITEM = ITEMS.registerItem("amber_nectar_blossom", properties -> new BlockItem(ModBlocks.AMBER_NECTAR_BLOSSOM.get(), properties));
    public static final RegistrySupplier<BlockItem> SOUL_FLAME_ORCHID_ITEM = ITEMS.registerItem("soul_flame_orchid", properties -> new BlockItem(ModBlocks.SOUL_FLAME_ORCHID.get(), properties));
    public static final RegistrySupplier<BlockItem> AURORAL_BUTTERCUP_ITEM = ITEMS.registerItem("auroral_buttercup", properties -> new BlockItem(ModBlocks.AURORAL_BUTTERCUP.get(), properties));
    public static final RegistrySupplier<BlockItem> STARDUST_BELL_ITEM = ITEMS.registerItem("stardust_bell", properties -> new BlockItem(ModBlocks.STARDUST_BELL.get(), properties));
    public static final RegistrySupplier<BlockItem> FULGURITE_SWAMP_BLOOM_ITEM = ITEMS.registerItem("fulgurite_swamp_bloom", properties -> new BlockItem(ModBlocks.FULGURITE_SWAMP_BLOOM.get(), properties));
    public static final RegistrySupplier<BlockItem> GALE_BLOOM_DANDELION_ITEM = ITEMS.registerItem("gale_bloom_dandelion", properties -> new BlockItem(ModBlocks.GALE_BLOOM_DANDELION.get(), properties));
    public static final RegistrySupplier<BlockItem> CRYO_STATIC_SHRUB_ITEM = ITEMS.registerItem("cryo_static_shrub", properties -> new BlockItem(ModBlocks.CRYO_STATIC_SHRUB.get(), properties));

    // --- Flora & Botanical Items ---
    public static final RegistrySupplier<Item> AEGIS_ROSE_PETALS = ITEMS.registerItem("aegis_rose_petals", Item::new);
    public static final RegistrySupplier<Item> AMBER_NECTAR_CUP = ITEMS.registerItem("amber_nectar_cup", Item::new);
    public static final RegistrySupplier<Item> AMBER_NECTAR = ITEMS.registerItem("amber_nectar", Item::new);
    public static final RegistrySupplier<Item> SOUL_FLAME_PETAL = ITEMS.registerItem("soul_flame_petal", Item::new);
    public static final RegistrySupplier<Item> SOULFIRE_NECTAR = ITEMS.registerItem("soulfire_nectar", Item::new);
    public static final RegistrySupplier<Item> AURORAL_PETAL = ITEMS.registerItem("auroral_petal", Item::new);
    public static final RegistrySupplier<Item> AURORAL_POLLEN = ITEMS.registerItem("auroral_pollen", Item::new);
    public static final RegistrySupplier<Item> STARDUST_BELL_PETAL = ITEMS.registerItem("stardust_bell_petal", Item::new);
    public static final RegistrySupplier<Item> STARDUST_NECTAR = ITEMS.registerItem("stardust_nectar", Item::new);
    public static final RegistrySupplier<Item> FULGURITE_PETAL = ITEMS.registerItem("fulgurite_petal", Item::new);
    public static final RegistrySupplier<Item> FULGURITE_STIGMA = ITEMS.registerItem("fulgurite_stigma", Item::new);
    public static final RegistrySupplier<Item> GALE_SPORE_PUFF = ITEMS.registerItem("gale_spore_puff", Item::new);
    public static final RegistrySupplier<Item> GALE_POPPED_SPORE = ITEMS.registerItem("gale_popped_spore", Item::new);
    public static final RegistrySupplier<Item> CRYO_STATIC_TWIG = ITEMS.registerItem("cryo_static_twig", Item::new);
    public static final RegistrySupplier<Item> CRYO_STATIC_LEAF = ITEMS.registerItem("cryo_static_leaf", Item::new);
    public static final RegistrySupplier<Item> CRYO_STATIC_ROOTLING = ITEMS.registerItem("cryo_static_rootling", Item::new);

    public static final RegistrySupplier<BlockItem> VITREOUS_CACTUS_ITEM = ITEMS.registerItem("vitreous_cactus", properties -> new BlockItem(ModBlocks.VITREOUS_CACTUS.get(), properties));
    public static final RegistrySupplier<Item> VITREOUS_NEEDLE = ITEMS.registerItem("vitreous_needle", Item::new);
    public static final RegistrySupplier<Item> VITREOUS_CACTUS_FLESH = ITEMS.registerItem("vitreous_cactus_flesh", Item::new);

    public static final RegistrySupplier<BlockItem> BARROW_MOSS_ITEM = ITEMS.registerItem("barrow_moss", properties -> new BlockItem(ModBlocks.BARROW_MOSS.get(), properties));
    public static final RegistrySupplier<BlockItem> BARROW_MOSS_CARPET_ITEM = ITEMS.registerItem("barrow_moss_carpet", properties -> new BlockItem(ModBlocks.BARROW_MOSS_CARPET.get(), properties));
    public static final RegistrySupplier<Item> BARROW_MOSS_FIBER = ITEMS.registerItem("barrow_moss_fiber", Item::new);

    public static final RegistrySupplier<BlockItem> ABYSSAL_WEEPROOT_ITEM = ITEMS.registerItem("abyssal_weeproot", properties -> new BlockItem(ModBlocks.ABYSSAL_WEEPROOT.get(), properties));
    public static final RegistrySupplier<Item> ABYSSAL_TENDRIL = ITEMS.registerItem("abyssal_tendril", Item::new);

    public static final RegistrySupplier<BlockItem> BLOOD_ROOT_SUCCULENT_ITEM = ITEMS.registerItem("blood_root_succulent", properties -> new BlockItem(ModBlocks.BLOOD_ROOT_SUCCULENT.get(), properties));
    public static final RegistrySupplier<Item> BLOOD_ROOT_PULP = ITEMS.registerItem("blood_root_pulp", Item::new);

    public static final RegistrySupplier<BlockItem> VITAE_ORCHID_ITEM = ITEMS.registerItem("vitae_orchid", properties -> new BlockItem(ModBlocks.VITAE_ORCHID.get(), properties));
    public static final RegistrySupplier<Item> VITAE_PETAL = ITEMS.registerItem("vitae_petal", Item::new);
    public static final RegistrySupplier<Item> VITAE_NECTAR = ITEMS.registerItem("vitae_nectar", Item::new);



    public static final RegistrySupplier<BlockItem> SPORE_BURST_PUFFBALL_ITEM = ITEMS.registerItem("spore_burst_puffball", properties -> new BlockItem(ModBlocks.SPORE_BURST_PUFFBALL.get(), properties));
    public static final RegistrySupplier<Item> SPORE_PUFF = ITEMS.registerItem("spore_puff", Item::new);

    public static final RegistrySupplier<BlockItem> FULGURITE_REED_ITEM = ITEMS.registerItem("fulgurite_reed", properties -> new BlockItem(ModBlocks.FULGURITE_REED.get(), properties));

    public static final RegistrySupplier<BlockItem> GALE_THISTLE_ITEM = ITEMS.registerItem("gale_thistle", properties -> new BlockItem(ModBlocks.GALE_THISTLE.get(), properties));
    public static final RegistrySupplier<Item> GALE_SEED = ITEMS.registerItem("gale_seed", Item::new);

    public static final RegistrySupplier<BlockItem> MIST_VEIL_MARSHMALLOW_ITEM = ITEMS.registerItem("mist_veil_marshmallow", properties -> new BlockItem(ModBlocks.MIST_VEIL_MARSHMALLOW.get(), properties));
    public static final RegistrySupplier<Item> MIST_VEIL_MARSHMALLOW_POD = ITEMS.registerItem("mist_veil_marshmallow_pod", properties -> new Item(properties.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).build())));

    public static final RegistrySupplier<BlockItem> AEGIS_SPIRE_ORCHID_ITEM = ITEMS.registerItem("aegis_spire_orchid", properties -> new BlockItem(ModBlocks.AEGIS_SPIRE_ORCHID.get(), properties));
    public static final RegistrySupplier<BlockItem> TALL_AEGIS_SPIRE_ORCHID_ITEM = ITEMS.registerItem("tall_aegis_spire_orchid", properties -> new BlockItem(ModBlocks.TALL_AEGIS_SPIRE_ORCHID.get(), properties));
    public static final RegistrySupplier<Item> AEGIS_SPIRE_PETAL = ITEMS.registerItem("aegis_spire_petal", Item::new);

    public static final RegistrySupplier<BlockItem> PYRE_SPROUT_ITEM = ITEMS.registerItem("pyre_sprout", properties -> new BlockItem(ModBlocks.PYRE_SPROUT.get(), properties));
    public static final RegistrySupplier<Item> PYRE_SPROUT_SEED = ITEMS.registerItem("pyre_sprout_seed", Item::new);
    public static final RegistrySupplier<Item> EMBER_PULP = ITEMS.registerItem("ember_pulp", Item::new);

    public static final RegistrySupplier<BlockItem> AURA_DRIFT_SEDGE_ITEM = ITEMS.registerItem("aura_drift_sedge", properties -> new BlockItem(ModBlocks.AURA_DRIFT_SEDGE.get(), properties));
    public static final RegistrySupplier<Item> AURA_DRIFT_FIBER = ITEMS.registerItem("aura_drift_fiber", Item::new);
    public static final RegistrySupplier<BlockItem> STATIC_SPEAR_GRASS_ITEM = ITEMS.registerItem("static_spear_grass", properties -> new BlockItem(ModBlocks.STATIC_SPEAR_GRASS.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<BlockItem> SPECTRAL_LANTERN_FLOWER_ITEM = ITEMS.registerItem("spectral_lantern_flower", properties -> new BlockItem(ModBlocks.SPECTRAL_LANTERN_FLOWER.get(), properties));
    public static final RegistrySupplier<Item> SPECTRAL_LANTERN_POD = ITEMS.registerItem("spectral_lantern_pod", Item::new);

    public static final RegistrySupplier<BlockItem> CINDER_SPORE_MUSHROOM_ITEM = ITEMS.registerItem("cinder_spore_mushroom", properties -> new BlockItem(ModBlocks.CINDER_SPORE_MUSHROOM.get(), properties));
    public static final RegistrySupplier<Item> CINDER_SPORE_CAP = ITEMS.registerItem("cinder_spore_cap", Item::new);

    public static final RegistrySupplier<BlockItem> NECROTIC_ROSE_OF_JERICHO_ITEM = ITEMS.registerItem("necrotic_rose_of_jericho", properties -> new BlockItem(ModBlocks.NECROTIC_ROSE_OF_JERICHO.get(), properties));
    public static final RegistrySupplier<Item> NECROTIC_ROSE_PETAL = ITEMS.registerItem("necrotic_rose_petal", Item::new);

    public static final RegistrySupplier<BlockItem> VOID_STALKER_ORCHID_ITEM = ITEMS.registerItem("void_stalker_orchid", properties -> new BlockItem(ModBlocks.VOID_STALKER_ORCHID.get(), properties));
    public static final RegistrySupplier<Item> VOID_STALKER_PETAL = ITEMS.registerItem("void_stalker_petal", Item::new);

    public static final RegistrySupplier<BlockItem> STARDUST_ALOE_ITEM = ITEMS.registerItem("stardust_aloe", properties -> new BlockItem(ModBlocks.STARDUST_ALOE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARDUST_ALOE_LEAF = ITEMS.registerItem("stardust_aloe_leaf", Item::new);

    public static final RegistrySupplier<BlockItem> SANGUINE_LILY_ITEM = ITEMS.registerItem("sanguine_lily", properties -> new BlockItem(ModBlocks.SANGUINE_LILY.get(), properties));
    public static final RegistrySupplier<Item> SANGUINE_LILY_PAD = ITEMS.registerItem("sanguine_lily_pad", Item::new);
    public static final RegistrySupplier<Item> AURORAL_LILY_PAD_ITEM = ITEMS.registerItem("auroral_lily_pad", properties -> new PlaceOnWaterBlockItem(ModBlocks.AURORAL_LILY_PAD.get(), properties));
    public static final RegistrySupplier<BlockItem> CINDER_GRIP_LICHEN_ITEM = ITEMS.registerItem("cinder_grip_lichen", properties -> new BlockItem(ModBlocks.CINDER_GRIP_LICHEN.get(), properties));
    public static final RegistrySupplier<Item> CINDER_LICHEN_FLAKES = ITEMS.registerItem("cinder_lichen_flakes", Item::new);
    public static final RegistrySupplier<BlockItem> SOOT_SHROUD_FUNGI_ITEM = ITEMS.registerItem("soot_shroud_fungi", properties -> new BlockItem(ModBlocks.SOOT_SHROUD_FUNGI.get(), properties));
    public static final RegistrySupplier<Item> SOOT_SHROUD_CAP = ITEMS.registerItem("soot_shroud_cap", Item::new);
        public static final RegistrySupplier<BlockItem> BARROW_FUNGAL_SHELF_CAP_ITEM = ITEMS.registerItem("barrow_fungal_shelf_cap", properties -> new BlockItem(ModBlocks.BARROW_FUNGAL_SHELF_CAP.get(), properties));
        public static final RegistrySupplier<Item> AMBER_NECTAR_BOTTLE = ITEMS.registerItem("amber_nectar_bottle", ddraig.net.entropica.item.biome14.AmberNectarBottleItem::new);
    public static final RegistrySupplier<Item> BARROW_FUNGAL_CAP = ITEMS.registerItem("barrow_fungal_cap", Item::new);
    public static final RegistrySupplier<BlockItem> SPORE_FUNGAL_SHELF_CAP_ITEM = ITEMS.registerItem("spore_fungal_shelf_cap", properties -> new BlockItem(ModBlocks.SPORE_FUNGAL_SHELF_CAP.get(), properties));
    public static final RegistrySupplier<Item> SPORE_FUNGAL_CAP = ITEMS.registerItem("spore_fungal_cap", Item::new);
    public static final RegistrySupplier<BlockItem> BLIGHT_FUNGAL_SHELF_CAP_ITEM = ITEMS.registerItem("blight_fungal_shelf_cap", properties -> new BlockItem(ModBlocks.BLIGHT_FUNGAL_SHELF_CAP.get(), properties));
    public static final RegistrySupplier<Item> BLIGHT_FUNGAL_CAP = ITEMS.registerItem("blight_fungal_cap", Item::new);
    public static final RegistrySupplier<BlockItem> FROST_FUNGAL_SHELF_CAP_ITEM = ITEMS.registerItem("frost_fungal_shelf_cap", properties -> new BlockItem(ModBlocks.FROST_FUNGAL_SHELF_CAP.get(), properties));
    public static final RegistrySupplier<Item> FROST_FUNGAL_CAP = ITEMS.registerItem("frost_fungal_cap", Item::new);
    public static final RegistrySupplier<BlockItem> CINDER_FUNGAL_SHELF_CAP_ITEM = ITEMS.registerItem("cinder_fungal_shelf_cap", properties -> new BlockItem(ModBlocks.CINDER_FUNGAL_SHELF_CAP.get(), properties));
    public static final RegistrySupplier<Item> CINDER_FUNGAL_CAP = ITEMS.registerItem("cinder_fungal_cap", Item::new);
    public static final RegistrySupplier<BlockItem> ASTRAL_FUNGAL_SHELF_CAP_ITEM = ITEMS.registerItem("astral_fungal_shelf_cap", properties -> new BlockItem(ModBlocks.ASTRAL_FUNGAL_SHELF_CAP.get(), properties));
    public static final RegistrySupplier<Item> ASTRAL_FUNGAL_CAP = ITEMS.registerItem("astral_fungal_cap", Item::new);
    public static final RegistrySupplier<BlockItem> DAWN_FUNGAL_SHELF_CAP_ITEM = ITEMS.registerItem("dawn_fungal_shelf_cap", properties -> new BlockItem(ModBlocks.DAWN_FUNGAL_SHELF_CAP.get(), properties));
    public static final RegistrySupplier<Item> DAWN_FUNGAL_CAP = ITEMS.registerItem("dawn_fungal_cap", Item::new);
    public static final RegistrySupplier<BlockItem> SANGUINE_FUNGAL_SHELF_CAP_ITEM = ITEMS.registerItem("sanguine_fungal_shelf_cap", properties -> new BlockItem(ModBlocks.SANGUINE_FUNGAL_SHELF_CAP.get(), properties));
    public static final RegistrySupplier<Item> SANGUINE_FUNGAL_CAP = ITEMS.registerItem("sanguine_fungal_cap", Item::new);
    public static final RegistrySupplier<BlockItem> STATIC_FUNGAL_SHELF_CAP_ITEM = ITEMS.registerItem("static_fungal_shelf_cap", properties -> new BlockItem(ModBlocks.STATIC_FUNGAL_SHELF_CAP.get(), properties));
    public static final RegistrySupplier<Item> STATIC_FUNGAL_CAP = ITEMS.registerItem("static_fungal_cap", Item::new);
    public static final RegistrySupplier<BlockItem> PYROCYST_ALGAE_ITEM = ITEMS.registerItem("pyrocyst_algae", properties -> new BlockItem(ModBlocks.PYROCYST_ALGAE.get(), properties));
public static final RegistrySupplier<Item> PYROCYST_VESICLE = ITEMS.registerItem("pyrocyst_vesicle", Item::new);





    public static final RegistrySupplier<BlockItem> TALL_SOUL_FLAME_ORCHID_ITEM = ITEMS.registerItem("tall_soul_flame_orchid", properties -> new BlockItem(ModBlocks.TALL_SOUL_FLAME_ORCHID.get(), properties));
    public static final RegistrySupplier<BlockItem> TALL_VITAE_ORCHID_ITEM = ITEMS.registerItem("tall_vitae_orchid", properties -> new BlockItem(ModBlocks.TALL_VITAE_ORCHID.get(), properties));
    public static final RegistrySupplier<BlockItem> TALL_VOID_STALKER_ORCHID_ITEM = ITEMS.registerItem("tall_void_stalker_orchid", properties -> new BlockItem(ModBlocks.TALL_VOID_STALKER_ORCHID.get(), properties));
    public static final RegistrySupplier<BlockItem> TALL_AEGIS_ROSE_ITEM = ITEMS.registerItem("tall_aegis_rose", properties -> new BlockItem(ModBlocks.TALL_AEGIS_ROSE.get(), properties));
    public static final RegistrySupplier<BlockItem> TALL_NECROTIC_ROSE_OF_JERICHO_ITEM = ITEMS.registerItem("tall_necrotic_rose_of_jericho", properties -> new BlockItem(ModBlocks.TALL_NECROTIC_ROSE_OF_JERICHO.get(), properties));

    // --- Amber-Wood Set Items ---
    public static final RegistrySupplier<BlockItem> AMBER_LOG_ITEM = ITEMS.registerItem("amber_log", properties -> new BlockItem(ModBlocks.AMBER_LOG.get(), properties));
    public static final RegistrySupplier<BlockItem> STRIPPED_AMBER_LOG_ITEM = ITEMS.registerItem("stripped_amber_log", properties -> new BlockItem(ModBlocks.STRIPPED_AMBER_LOG.get(), properties));
    public static final RegistrySupplier<BlockItem> AMBER_WOOD_ITEM = ITEMS.registerItem("amber_wood", properties -> new BlockItem(ModBlocks.AMBER_WOOD.get(), properties));
    public static final RegistrySupplier<BlockItem> STRIPPED_AMBER_WOOD_ITEM = ITEMS.registerItem("stripped_amber_wood", properties -> new BlockItem(ModBlocks.STRIPPED_AMBER_WOOD.get(), properties));
    public static final RegistrySupplier<BlockItem> AMBER_PLANKS_ITEM = ITEMS.registerItem("amber_planks", properties -> new BlockItem(ModBlocks.AMBER_PLANKS.get(), properties));
    public static final RegistrySupplier<BlockItem> AMBER_LEAVES_ITEM = ITEMS.registerItem("amber_leaves", properties -> new BlockItem(ModBlocks.AMBER_LEAVES.get(), properties));
    public static final RegistrySupplier<BlockItem> AMBER_SAPLING_ITEM = ITEMS.registerItem("amber_sapling", properties -> new BlockItem(ModBlocks.AMBER_SAPLING.get(), properties));
    public static final RegistrySupplier<Item> AMBER_CHUNK = ITEMS.registerItem("amber_chunk", Item::new);



    // Botanical Drops (Petals & Viscous Nectars - Spectral Dyes handled dynamically by SpectralDyeApi)
    public static final RegistrySupplier<Item> AEGIS_NECTAR = ITEMS.registerItem("aegis_nectar", Item::new);
    public static final RegistrySupplier<Item> NECROTIC_NECTAR = ITEMS.registerItem("necrotic_nectar", Item::new);
    public static final RegistrySupplier<Item> AEGIS_SPIRE_NECTAR = ITEMS.registerItem("aegis_spire_nectar", Item::new);
    public static final RegistrySupplier<Item> VOID_STALKER_NECTAR = ITEMS.registerItem("void_stalker_nectar", Item::new);
    public static final RegistrySupplier<Item> SANGUINE_PETAL = ITEMS.registerItem("sanguine_petal", Item::new);
    public static final RegistrySupplier<Item> SANGUINE_NECTAR = ITEMS.registerItem("sanguine_nectar", Item::new);
    public static final RegistrySupplier<Item> AURORAL_NECTAR = ITEMS.registerItem("auroral_nectar", Item::new);
    public static final RegistrySupplier<Item> AMBER_NECTAR_PETAL = ITEMS.registerItem("amber_nectar_petal", Item::new);
    public static final RegistrySupplier<Item> FULGURITE_NECTAR = ITEMS.registerItem("fulgurite_nectar", Item::new);
    public static final RegistrySupplier<Item> GALE_BLOOM_PETAL = ITEMS.registerItem("gale_bloom_petal", Item::new);
    public static final RegistrySupplier<Item> GALE_NECTAR = ITEMS.registerItem("gale_nectar", Item::new);














    // --- Dynamic Spectral Dye Category ---
    public static final java.util.Map<String, RegistrySupplier<Item>> SPECTRAL_DYES = registerSpectralDyes();

    private static java.util.Map<String, RegistrySupplier<Item>> registerSpectralDyes() {
        java.util.Map<String, RegistrySupplier<Item>> map = new java.util.LinkedHashMap<>();
        for (var dye : ddraig.net.entropica.api.SpectralDyeApi.getAllDyes().values()) {
            String itemId = "spectral_dye_" + dye.id();
            map.put(dye.id(), ITEMS.registerItem(itemId, properties -> new ddraig.net.entropica.item.SpectralDyeItem(properties, dye.id())));
        }
        return java.util.Collections.unmodifiableMap(map);
    }

    public static final RegistrySupplier<Item> SPECTRAL_DYE_SOULFIRE = SPECTRAL_DYES.get("soulfire");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_AEGIS = SPECTRAL_DYES.get("aegis");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_AMBER = SPECTRAL_DYES.get("amber");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_SHIMMER = SPECTRAL_DYES.get("shimmer");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_AURORAL = SPECTRAL_DYES.get("auroral");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_STARDUST = SPECTRAL_DYES.get("stardust");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_FULGURITE = SPECTRAL_DYES.get("fulgurite");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_GALE = SPECTRAL_DYES.get("gale");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_CRYO_STATIC = SPECTRAL_DYES.get("cryo_static");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_VITREOUS = SPECTRAL_DYES.get("vitreous");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_ABYSSAL = SPECTRAL_DYES.get("abyssal");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_VITAE = SPECTRAL_DYES.get("vitae");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_BARROW = SPECTRAL_DYES.get("barrow");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_SPORE = SPECTRAL_DYES.get("spore");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_BLIGHT = SPECTRAL_DYES.get("blight");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_FROST = SPECTRAL_DYES.get("frost");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_CINDER = SPECTRAL_DYES.get("cinder");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_ASTRAL = SPECTRAL_DYES.get("astral");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_DAWN = SPECTRAL_DYES.get("dawn");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_SANGUINE = SPECTRAL_DYES.get("sanguine");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_STATIC = SPECTRAL_DYES.get("static");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_SOOT = SPECTRAL_DYES.get("soot");
    public static final RegistrySupplier<Item> SPECTRAL_DYE_PYROCYST = SPECTRAL_DYES.get("pyrocyst");











    // --- Crucible & Ritual Bowls Items ---
    public static final RegistrySupplier<BlockItem> CRUCIBLE_ITEM = ITEMS.registerItem("crucible", properties -> new BlockItem(ModBlocks.CRUCIBLE.get(), properties));
    public static final RegistrySupplier<BlockItem> MARBLE_RITUAL_BOWL_ITEM = ITEMS.registerItem("marble_ritual_bowl", properties -> new BlockItem(ModBlocks.MARBLE_RITUAL_BOWL.get(), properties));
    public static final RegistrySupplier<BlockItem> BASALT_RITUAL_BOWL_ITEM = ITEMS.registerItem("basalt_ritual_bowl", properties -> new BlockItem(ModBlocks.BASALT_RITUAL_BOWL.get(), properties));
    public static final RegistrySupplier<BlockItem> GRANITE_RITUAL_BOWL_ITEM = ITEMS.registerItem("granite_ritual_bowl", properties -> new BlockItem(ModBlocks.GRANITE_RITUAL_BOWL.get(), properties));

    // --- RITUAL CHALK ---
    public static final RegistrySupplier<ddraig.net.entropica.item.ChalkItem> CHALK = ITEMS.registerItem("chalk", properties -> new ddraig.net.entropica.item.ChalkItem(properties.durability(32), 1, false));
    public static final RegistrySupplier<ddraig.net.entropica.item.ChalkItem> DULL_CHALK = ITEMS.registerItem("dull_chalk", properties -> new ddraig.net.entropica.item.ChalkItem(properties.durability(64), 1, false));
    public static final RegistrySupplier<ddraig.net.entropica.item.ChalkItem> CONDUCTIVE_CHALK = ITEMS.registerItem("conductive_chalk", properties -> new ddraig.net.entropica.item.ChalkItem(properties.durability(128), 2, false));
    public static final RegistrySupplier<ddraig.net.entropica.item.ChalkItem> RESONANT_CHALK = ITEMS.registerItem("resonant_chalk", properties -> new ddraig.net.entropica.item.ChalkItem(properties.durability(256), 3, false));
    public static final RegistrySupplier<ddraig.net.entropica.item.ChalkItem> EIDOLIC_CHALK = ITEMS.registerItem("eidolic_chalk", properties -> new ddraig.net.entropica.item.ChalkItem(properties.durability(512), 4, false));

    // --- ADVANCED CHALK (CIRCUITS) ---
    public static final RegistrySupplier<ddraig.net.entropica.item.ChalkItem> ADVANCED_CHALK = ITEMS.registerItem("advanced_chalk", properties -> new ddraig.net.entropica.item.ChalkItem(properties.durability(32), 1, true));
    public static final RegistrySupplier<ddraig.net.entropica.item.ChalkItem> ADVANCED_DULL_CHALK = ITEMS.registerItem("advanced_dull_chalk", properties -> new ddraig.net.entropica.item.ChalkItem(properties.durability(64), 1, true));
    public static final RegistrySupplier<ddraig.net.entropica.item.ChalkItem> ADVANCED_CONDUCTIVE_CHALK = ITEMS.registerItem("advanced_conductive_chalk", properties -> new ddraig.net.entropica.item.ChalkItem(properties.durability(128), 2, true));
    public static final RegistrySupplier<ddraig.net.entropica.item.ChalkItem> ADVANCED_RESONANT_CHALK = ITEMS.registerItem("advanced_resonant_chalk", properties -> new ddraig.net.entropica.item.ChalkItem(properties.durability(256), 3, true));
    public static final RegistrySupplier<ddraig.net.entropica.item.ChalkItem> ADVANCED_EIDOLIC_CHALK = ITEMS.registerItem("advanced_eidolic_chalk", properties -> new ddraig.net.entropica.item.ChalkItem(properties.durability(512), 4, true));


    public static final RegistrySupplier<ddraig.net.entropica.item.ArcaneStencilItem> ARCANE_STENCIL = ITEMS.registerItem("arcane_stencil", ddraig.net.entropica.item.ArcaneStencilItem::new);

    // --- SCRIBING ENGINE & RESEARCH MACHINE ITEMS ---
    public static final RegistrySupplier<net.minecraft.world.item.BlockItem> VISCANITE_SYNTHESIZER_ITEM = ITEMS.registerItem("viscanite_synthesizer", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.VISCANITE_SYNTHESIZER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<net.minecraft.world.item.BlockItem> SCRIBING_CONTROLLER_ITEM = ITEMS.registerItem("scribing_controller", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.SCRIBING_CONTROLLER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<net.minecraft.world.item.BlockItem> VISCANITE_PISTON_PRESS_ITEM = ITEMS.registerItem("viscanite_piston_press", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.VISCANITE_PISTON_PRESS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<net.minecraft.world.item.BlockItem> DRAFTING_TABLE_ITEM = ITEMS.registerItem("drafting_table", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.DRAFTING_TABLE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<net.minecraft.world.item.BlockItem> RESEARCH_BENCH_ITEM = ITEMS.registerItem("research_bench", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.RESEARCH_BENCH.get(), properties.useBlockDescriptionPrefix()));

    // --- CRAFTING INGREDIENTS ---
    public static final RegistrySupplier<Item> SPECTRAL_GLYPH_PLATE = ITEMS.registerItem("spectral_glyph_plate", Item::new);
    public static final RegistrySupplier<Item> VISCANITE_PISTON = ITEMS.registerItem("viscanite_piston", Item::new);
    public static final RegistrySupplier<Item> PRESSURE_GRADED_GASKET = ITEMS.registerItem("pressure_graded_gasket", Item::new);
    public static final RegistrySupplier<Item> BLANK_STONE = ITEMS.registerItem("blank_stone", Item::new);

    // --- FAUNA DROPS ---
    public static final RegistrySupplier<Item> GLACIAL_AEGIS_PLATE = ITEMS.registerItem("glacial_aegis_plate", Item::new);
    public static final RegistrySupplier<Item> PATINA_AEGIS_PLATE = ITEMS.registerItem("patina_aegis_plate", Item::new);
    public static final RegistrySupplier<Item> MOSSY_AEGIS_PLATE = ITEMS.registerItem("mossy_aegis_plate", Item::new);
    public static final RegistrySupplier<Item> LIVING_SPORES = ITEMS.registerItem("living_spores", Item::new);
    public static final RegistrySupplier<Item> RIME_ANTLER_FRAGMENT = ITEMS.registerItem("rime_antler_fragment", Item::new);
    public static final RegistrySupplier<Item> SHEPHERDS_FROST = ITEMS.registerItem("shepherds_frost", Item::new);
    public static final RegistrySupplier<Item> CRAWLER_SHELL_FRAGMENT = ITEMS.registerItem("crawler_shell_fragment", Item::new);
    public static final RegistrySupplier<Item> AURORAFOWL_FEATHER = ITEMS.registerItem("aurorafowl_feather", Item::new);
    public static final RegistrySupplier<Item> RAW_AURORAFOWL = ITEMS.registerItem("raw_aurorafowl", properties -> new Item(properties.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build())));
    public static final RegistrySupplier<Item> COOKED_AURORAFOWL = ITEMS.registerItem("cooked_aurorafowl", properties -> new Item(properties.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build())));
    public static final RegistrySupplier<Item> VAPOR_VENT_MEMBRANE = ITEMS.registerItem("vapor_vent_membrane", Item::new);
    public static final RegistrySupplier<Item> SULFUR_CLOD = ITEMS.registerItem("sulfur_clod", Item::new);
    public static final RegistrySupplier<Item> CRYO_CRYSTALLINE_FANG = ITEMS.registerItem("cryo_crystalline_fang", Item::new);
    public static final RegistrySupplier<Item> FROST_VEINED_HIDE = ITEMS.registerItem("frost_veined_hide", Item::new);

    // Others
    public static final RegistrySupplier<BlockItem> VIS_VITAE_ANCHOR_ITEM = ITEMS.registerItem("vis_vitae_anchor", properties -> new BlockItem(ModBlocks.VIS_VITAE_ANCHOR.get(), properties));
    public static final RegistrySupplier<BlockItem> VIS_VITAE_CONDENSER_ITEM = ITEMS.registerItem("vis_vitae_condenser", properties -> new BlockItem(ModBlocks.VIS_VITAE_CONDENSER.get(), properties));
    public static final RegistrySupplier<BlockItem> VIS_VITAE_VACUUM_ITEM = ITEMS.registerItem("vis_vitae_vacuum", properties -> new BlockItem(ModBlocks.VIS_VITAE_VACUUM.get(), properties));
    public static final RegistrySupplier<BlockItem> VITAE_BARREL_ITEM = ITEMS.registerItem("vitae_barrel", properties -> new BlockItem(ModBlocks.VITAE_BARREL.get(), properties));
    public static final RegistrySupplier<BlockItem> MATERIA_FILTER_ITEM = ITEMS.registerItem("materia_filter", properties -> new BlockItem(ModBlocks.MATERIA_FILTER.get(), properties));

    public static final RegistrySupplier<BlockItem> AETHERIC_SYNTHESIZER_ITEM = ITEMS.registerItem("aetheric_synthesizer", properties -> new BlockItem(ModBlocks.AETHERIC_SYNTHESIZER.get(), properties));
    public static final RegistrySupplier<BlockItem> AETHERIC_AUTOMATOR_ITEM = ITEMS.registerItem("aetheric_automator", properties -> new BlockItem(ModBlocks.AETHERIC_AUTOMATOR.get(), properties));
    public static final RegistrySupplier<BlockItem> SYNTHESIZER_USER_INTERFACE_ITEM = ITEMS.registerItem("synthesizer_user_interface", properties -> new BlockItem(ModBlocks.SYNTHESIZER_USER_INTERFACE.get(), properties));

    public static final RegistrySupplier<BlockItem> ARCANE_LOOM_ITEM = ITEMS.registerItem("arcane_loom", properties -> new BlockItem(ModBlocks.ARCANE_LOOM.get(), properties));
    public static final RegistrySupplier<BlockItem> ESSENCE_FORGE_ITEM = ITEMS.registerItem("essence_forge", properties -> new BlockItem(ModBlocks.ESSENCE_FORGE.get(), properties));
    public static final RegistrySupplier<BlockItem> ARCANE_ANVIL_ITEM = ITEMS.registerItem("arcane_anvil", properties -> new BlockItem(ModBlocks.ARCANE_ANVIL.get(), properties));

    // --- FAUNA SPAWN EGGS ---
    public static final RegistrySupplier<Item> GROT_SPAWN_EGG = ITEMS.registerItem("grot_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.GROT, properties));
    public static final RegistrySupplier<Item> VEIL_FOX_SPAWN_EGG = ITEMS.registerItem("veil_fox_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.VEIL_FOX, properties));
    public static final RegistrySupplier<Item> ASHEN_STALKER_SPAWN_EGG = ITEMS.registerItem("ashen_stalker_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.ASHEN_STALKER, properties));
    public static final RegistrySupplier<Item> SPORE_DRIFTER_SPAWN_EGG = ITEMS.registerItem("spore_drifter_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SPORE_DRIFTER, properties));
    public static final RegistrySupplier<Item> RIME_BACK_OVIS_SPAWN_EGG = ITEMS.registerItem("rime_back_ovis_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.RIME_BACK_OVIS, properties));
    public static final RegistrySupplier<Item> OVERGROWTH_OVIS_SPAWN_EGG = ITEMS.registerItem("overgrowth_ovis_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.OVERGROWTH_OVIS, properties));
    public static final RegistrySupplier<Item> PATINA_OVIS_SPAWN_EGG = ITEMS.registerItem("patina_ovis_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.PATINA_OVIS, properties));
    public static final RegistrySupplier<Item> RIME_SHEPHERD_SPAWN_EGG = ITEMS.registerItem("rime_shepherd_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.RIME_SHEPHERD, properties));
    public static final RegistrySupplier<Item> BLOOM_CRAWLER_SPAWN_EGG = ITEMS.registerItem("bloom_crawler_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.BLOOM_CRAWLER, properties));
    public static final RegistrySupplier<Item> AURORAFOWL_SPAWN_EGG = ITEMS.registerItem("aurorafowl_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.AURORAFOWL, properties));
    public static final RegistrySupplier<Item> GEYSER_WIGGLE_WORM_SPAWN_EGG = ITEMS.registerItem("geyser_wiggle_worm_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.GEYSER_WIGGLE_WORM, properties));
    public static final RegistrySupplier<Item> CRYO_STALKER_SPAWN_EGG = ITEMS.registerItem("cryo_stalker_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.CRYO_STALKER, properties));
    public static final RegistrySupplier<Item> GEMINI_GOAT_MAGE_SPAWN_EGG = ITEMS.registerItem("gemini_goat_mage_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.GEMINI_GOAT_MAGE, properties));
    public static final RegistrySupplier<Item> VOID_SEA_SERPENT_SPAWN_EGG = ITEMS.registerItem("void_sea_serpent_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.VOID_SEA_SERPENT, properties));
    public static final RegistrySupplier<Item> GLACIAL_HYDRA_SPAWN_EGG = ITEMS.registerItem("glacial_hydra_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.GLACIAL_HYDRA, properties));
    public static final RegistrySupplier<Item> LUMINOTH_SPAWN_EGG = ITEMS.registerItem("luminoth_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.LUMINOTH, properties));
    public static final RegistrySupplier<Item> AMBER_WEEPING_STAG_SPAWN_EGG = ITEMS.registerItem("amber_weeping_stag_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.AMBER_WEEPING_STAG, properties));
    public static final RegistrySupplier<Item> STORM_KITE_SPAWN_EGG = ITEMS.registerItem("storm_kite_spawn_egg", properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.STORM_KITE, properties));

    // --- FAUNA DROPS & REAGENTS ---
    public static final RegistrySupplier<Item> SERPENT_VOID_SCALE = ITEMS.registerItem("serpent_void_scale", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.serpent_void_scale"));
    public static final RegistrySupplier<Item> HYDRA_GLACIAL_HORN = ITEMS.registerItem("hydra_glacial_horn", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.hydra_glacial_horn"));
    public static final RegistrySupplier<Item> LUMINOTH_DUST = ITEMS.registerItem("luminoth_dust", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.luminoth_dust"));
    public static final RegistrySupplier<Item> WEEPING_AMBER_TEAR = ITEMS.registerItem("weeping_amber_tear", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.weeping_amber_tear"));
    public static final RegistrySupplier<Item> STORM_KITE_MEMBRANE = ITEMS.registerItem("storm_kite_membrane", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.storm_kite_membrane"));

    // --- CAPRINE ARTIFACTS & GEAR ---
    public static final RegistrySupplier<Item> GEMINI_FOCUS_HORN = ITEMS.registerItem("gemini_focus_horn", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.gemini_focus_horn"));
    public static final RegistrySupplier<Item> EQUINOX_VELVET_CLOTH = ITEMS.registerItem("equinox_velvet_cloth", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.equinox_velvet_cloth"));
    public static final RegistrySupplier<Item> EQUINOX_ESSENCE = ITEMS.registerItem("equinox_essence", properties -> new EntropicaComponentItem(properties, "tooltip.entropica.equinox_essence"));
    public static final RegistrySupplier<Item> GEMINI_SCEPTER = ITEMS.registerItem("gemini_scepter", properties -> new ddraig.net.entropica.item.GeminiScepterItem(properties));
    public static final RegistrySupplier<Item> EQUINOX_MAGE_HAT = ITEMS.registerItem("equinox_mage_hat", properties -> new ddraig.net.entropica.item.EquinoxMageArmorItem(net.minecraft.world.entity.EquipmentSlot.HEAD, properties));
    public static final RegistrySupplier<Item> EQUINOX_MAGE_ROBE = ITEMS.registerItem("equinox_mage_robe", properties -> new ddraig.net.entropica.item.EquinoxMageArmorItem(net.minecraft.world.entity.EquipmentSlot.CHEST, properties));

    // ==========================================
    // DATAGEN ITEM LIST
    // Any basic item added to this list will automatically have a flat model generated.
    // ==========================================
    public static final List<RegistrySupplier<? extends Item>> SIMPLE_ITEMS = List.of(
            MATERIA_VALUE_DETECTOR, ARCANE_BRICK_PIECE, ARCANE_CLAY, EIDOLON_PATHMARKER,
            VEIL_SHARD, CHALK, DULL_CHALK, CONDUCTIVE_CHALK, RESONANT_CHALK, EIDOLIC_CHALK,
            ADVANCED_CHALK, ADVANCED_DULL_CHALK, ADVANCED_CONDUCTIVE_CHALK, ADVANCED_RESONANT_CHALK, ADVANCED_EIDOLIC_CHALK,
            GLACIAL_AEGIS_PLATE, PATINA_AEGIS_PLATE, MOSSY_AEGIS_PLATE, LIVING_SPORES, RIME_ANTLER_FRAGMENT, SHEPHERDS_FROST, CRAWLER_SHELL_FRAGMENT,
            AURORAFOWL_FEATHER, RAW_AURORAFOWL, COOKED_AURORAFOWL, VAPOR_VENT_MEMBRANE, SULFUR_CLOD, CRYO_CRYSTALLINE_FANG, FROST_VEINED_HIDE,
            SERPENT_VOID_SCALE, HYDRA_GLACIAL_HORN, LUMINOTH_DUST, WEEPING_AMBER_TEAR, STORM_KITE_MEMBRANE,
            GEMINI_FOCUS_HORN, EQUINOX_VELVET_CLOTH, EQUINOX_ESSENCE,
            SMALL_AMPOULE, MEDIUM_AMPOULE, LARGE_AMPOULE, ESSENCE_HARVESTING_BLADE, SOULBOUND_BLADE,
            OBLIVION_BLADE, TIDAL_TRIDENT, VOID_SWORD, BASALT_PICKAXE, WHISPERWOOD_WAND, SHIMMERING_FOCUS,
            ARCANITE_INGOT, VISCANITE_INGOT, RESONITE_INGOT, EIDOLITE_INGOT, CHARGED_ARCANITE_INGOT, CHARGED_VISCANITE_INGOT, CHARGED_RESONITE_INGOT, CHARGED_EIDOLITE_INGOT,
            ARCANITE_RING_BAND, SPACE_RING,
            CAPUTITE_INGOT, CHARGED_CAPUTITE_INGOT, SANGUINITE_INGOT, CHARGED_SANGUINITE_INGOT, MERCURITE_INGOT, CHARGED_MERCURITE_INGOT, EUCLIDITE_INGOT, CHARGED_EUCLIDITE_INGOT, ATHANORITE_INGOT, CHARGED_ATHANORITE_INGOT,
            ARCANITE_NUGGET, VISCANITE_NUGGET, RESONITE_NUGGET, EIDOLITE_NUGGET, CHARGED_ARCANITE_NUGGET, CHARGED_VISCANITE_NUGGET, CHARGED_RESONITE_NUGGET, CHARGED_EIDOLITE_NUGGET,
            ARCANITE_WIRE, VISCANITE_WIRE, RESONITE_WIRE, EIDOLITE_WIRE, COATED_ARCANITE_WIRE, COATED_VISCANITE_WIRE, COATED_RESONITE_WIRE, COATED_EIDOLITE_WIRE, ARCANITE_SPOOL, VISCANITE_SPOOL, RESONITE_SPOOL, EIDOLITE_SPOOL,
            ARCANITE_FILAMENT, VISCANITE_FILAMENT, RESONITE_FILAMENT, EIDOLITE_FILAMENT, CHARGED_ARCANITE_FILAMENT, CHARGED_VISCANITE_FILAMENT, CHARGED_RESONITE_FILAMENT, CHARGED_EIDOLITE_FILAMENT, COATED_ARCANITE_FILAMENT, COATED_VISCANITE_FILAMENT, COATED_RESONITE_FILAMENT, COATED_EIDOLITE_FILAMENT,
            ARCANITE_FRAME, VISCANITE_FRAME, ARCANITE_GEARSET, VISCANITE_GEARSET, RESONITE_GEARSET,
            ARCANITE_LARGE_GEAR, VISCANITE_LARGE_GEAR, RESONITE_LARGE_GEAR, ARCANITE_SMALL_GEAR, VISCANITE_SMALL_GEAR, RESONITE_SMALL_GEAR,
            ARCANITE_PLATE, VISCANITE_PLATE, RESONITE_PLATE, VISCANITE_PISTON, RESONITE_PISTON,
            BELLOWS_CRANK_ASSEMBLY, PRESSURE_GRADED_GASKET, ENTROPIC_HEAT_SINK,
            ARCANITE_WEAPON_CORE, CHARGED_ARCANITE_WEAPON_CORE, ANCIENT_ARCANITE_WEAPON_CORE,
            VISCANITE_WEAPON_CORE, CHARGED_VISCANITE_WEAPON_CORE, ANCIENT_VISCANITE_WEAPON_CORE,
            RESONITE_WEAPON_CORE, CHARGED_RESONITE_WEAPON_CORE, ANCIENT_RESONITE_WEAPON_CORE,
            ARCANITE_TOOL_CORE, CHARGED_ARCANITE_TOOL_CORE, ANCIENT_ARCANITE_TOOL_CORE,
            VISCANITE_TOOL_CORE, CHARGED_VISCANITE_TOOL_CORE, ANCIENT_VISCANITE_TOOL_CORE,
            RESONITE_TOOL_CORE, CHARGED_RESONITE_TOOL_CORE, ANCIENT_RESONITE_TOOL_CORE,
            EIDOLITE_CORE, CHARGED_EIDOLITE_CORE, ANCIENT_EIDOLITE_CORE,
            SOUL_BOUND_COMMUTATOR, VISCANITE_STATOR, RESONITE_STATOR,
            GLADIUS_SHAPE_CONCEPT, LONGSWORD_SHAPE_CONCEPT, SHORTSWORD_SHAPE_CONCEPT, AKRAFENA_SHAPE_CONCEPT,
            HAND_AXE_SHAPE_CONCEPT, WAR_AXE_SHAPE_CONCEPT, POLE_AXE_SHAPE_CONCEPT, HALBERD_SHAPE_CONCEPT, BEARD_AXE_SHAPE_CONCEPT,
            SHORTBOW_SHAPE_CONCEPT, LONGBOW_SHAPE_CONCEPT, CROSSBOW_SHAPE_CONCEPT, REPEATER_SHAPE_CONCEPT, WAR_BOW_SHAPE_CONCEPT,
            PICKAXE_SHAPE_CONCEPT, SHOVEL_SHAPE_CONCEPT, ADZE_SHAPE_CONCEPT, PAXEL_SHAPE_CONCEPT,
            SPEAR_SHAPE_CONCEPT, MACE_SHAPE_CONCEPT, MORNING_STAR_SHAPE_CONCEPT, WARHAMMER_SHAPE_CONCEPT,
            ORBIS_ACCEPTOR, BLANK_PARCHMENT, SCRIBING_INK, SPELLGEM_SEED,
            FOCAL_LENS_ASSEMBLY, AETHERIC_LOGIC_GATE, REFRACTION_GRID_MESH, ICHOR_CAPILLARY_TUBE, MATERIA_CAPACITOR_PLATE, HARMONIC_FEEDBACK_LOOP, AETHERIC_PITCH_PIPE, FREQUENCY_SPLITTER_PRISM, TUNING_FORK, RESONITE_TUNING_FORK, VOID_RESONANT_TUNING_FORK, SPECTRAL_GLYPH_PLATE, TETHER_ANCHOR_PIN,
            ARCANITE_ICHOR_VALVE, VISCANITE_HYDRAULIC_VALVE, ARCANITE_FUME_VALVE, VISCANITE_VAPOR_VALVE, AETHERIC_FLOW_REGULATOR, VOID_SEALED_O_RING, FUME_CONDENSER_COIL, ICHOR_EVAPORATOR_COIL,
            MORPHIC_LOOM_ITEM, VOID_RIFT_ITEM,
            RUNE_FEHU, RUNE_URUZ, RUNE_THURISAZ, RUNE_ANSUZ, RUNE_RAIDO, RUNE_KENAZ, RUNE_GEBO, RUNE_WUNJO,
            RUNE_HAGALAZ, RUNE_NAUTHIZ, RUNE_ISA, RUNE_JERA, RUNE_EIHWAZ, RUNE_PERTHRO, RUNE_ALGIZ, RUNE_SOWILO,
            RUNE_TIWAZ, RUNE_BERKANO, RUNE_EHWAZ, RUNE_MANNAZ, RUNE_LAGUZ, RUNE_INGWAZ, RUNE_DAGAZ, RUNE_OTHALA
    );

    // --- 5 Wood Suite Expansion Items ---
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_WOOD_ITEM = ITEMS.registerItem("astral_veil_willow_wood", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_ASTRAL_VEIL_WILLOW_WOOD_ITEM = ITEMS.registerItem("stripped_astral_veil_willow_wood", properties -> new BlockItem(ModBlocks.STRIPPED_ASTRAL_VEIL_WILLOW_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_STAIRS_ITEM = ITEMS.registerItem("astral_veil_willow_stairs", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_SLAB_ITEM = ITEMS.registerItem("astral_veil_willow_slab", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_VERTICAL_SLAB_ITEM = ITEMS.registerItem("astral_veil_willow_vertical_slab", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_FENCE_ITEM = ITEMS.registerItem("astral_veil_willow_fence", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_FENCE_GATE_ITEM = ITEMS.registerItem("astral_veil_willow_fence_gate", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_BUTTON_ITEM = ITEMS.registerItem("astral_veil_willow_button", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_PRESSURE_PLATE_ITEM = ITEMS.registerItem("astral_veil_willow_pressure_plate", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_WOOD_ITEM = ITEMS.registerItem("void_blight_mangrove_wood", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_VOID_BLIGHT_MANGROVE_WOOD_ITEM = ITEMS.registerItem("stripped_void_blight_mangrove_wood", properties -> new BlockItem(ModBlocks.STRIPPED_VOID_BLIGHT_MANGROVE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_STAIRS_ITEM = ITEMS.registerItem("void_blight_mangrove_stairs", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_SLAB_ITEM = ITEMS.registerItem("void_blight_mangrove_slab", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_VERTICAL_SLAB_ITEM = ITEMS.registerItem("void_blight_mangrove_vertical_slab", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_FENCE_ITEM = ITEMS.registerItem("void_blight_mangrove_fence", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_FENCE_GATE_ITEM = ITEMS.registerItem("void_blight_mangrove_fence_gate", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_BUTTON_ITEM = ITEMS.registerItem("void_blight_mangrove_button", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_PRESSURE_PLATE_ITEM = ITEMS.registerItem("void_blight_mangrove_pressure_plate", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_STAIRS_ITEM = ITEMS.registerItem("rubber_stairs", properties -> new BlockItem(ModBlocks.RUBBER_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_SLAB_ITEM = ITEMS.registerItem("rubber_slab", properties -> new BlockItem(ModBlocks.RUBBER_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_VERTICAL_SLAB_ITEM = ITEMS.registerItem("rubber_vertical_slab", properties -> new BlockItem(ModBlocks.RUBBER_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_FENCE_ITEM = ITEMS.registerItem("rubber_fence", properties -> new BlockItem(ModBlocks.RUBBER_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_FENCE_GATE_ITEM = ITEMS.registerItem("rubber_fence_gate", properties -> new BlockItem(ModBlocks.RUBBER_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_BUTTON_ITEM = ITEMS.registerItem("rubber_button", properties -> new BlockItem(ModBlocks.RUBBER_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_PRESSURE_PLATE_ITEM = ITEMS.registerItem("rubber_pressure_plate", properties -> new BlockItem(ModBlocks.RUBBER_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_STAIRS_ITEM = ITEMS.registerItem("silver_pine_stairs", properties -> new BlockItem(ModBlocks.SILVER_PINE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_SLAB_ITEM = ITEMS.registerItem("silver_pine_slab", properties -> new BlockItem(ModBlocks.SILVER_PINE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_VERTICAL_SLAB_ITEM = ITEMS.registerItem("silver_pine_vertical_slab", properties -> new BlockItem(ModBlocks.SILVER_PINE_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_FENCE_ITEM = ITEMS.registerItem("silver_pine_fence", properties -> new BlockItem(ModBlocks.SILVER_PINE_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_FENCE_GATE_ITEM = ITEMS.registerItem("silver_pine_fence_gate", properties -> new BlockItem(ModBlocks.SILVER_PINE_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_BUTTON_ITEM = ITEMS.registerItem("silver_pine_button", properties -> new BlockItem(ModBlocks.SILVER_PINE_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_PRESSURE_PLATE_ITEM = ITEMS.registerItem("silver_pine_pressure_plate", properties -> new BlockItem(ModBlocks.SILVER_PINE_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_STAIRS_ITEM = ITEMS.registerItem("amber_stairs", properties -> new BlockItem(ModBlocks.AMBER_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_SLAB_ITEM = ITEMS.registerItem("amber_slab", properties -> new BlockItem(ModBlocks.AMBER_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_VERTICAL_SLAB_ITEM = ITEMS.registerItem("amber_vertical_slab", properties -> new BlockItem(ModBlocks.AMBER_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_FENCE_ITEM = ITEMS.registerItem("amber_fence", properties -> new BlockItem(ModBlocks.AMBER_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_FENCE_GATE_ITEM = ITEMS.registerItem("amber_fence_gate", properties -> new BlockItem(ModBlocks.AMBER_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_BUTTON_ITEM = ITEMS.registerItem("amber_button", properties -> new BlockItem(ModBlocks.AMBER_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PRESSURE_PLATE_ITEM = ITEMS.registerItem("amber_pressure_plate", properties -> new BlockItem(ModBlocks.AMBER_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));

    // --- 4 Tree Families BlockItems (56 Items) ---
    
    // --- Materia-Echo Tree Items ---
    public static final RegistrySupplier<Item> ECHO_FRUIT = ITEMS.registerItem("echo_fruit", properties -> new ddraig.net.entropica.item.EchoFruitItem(properties));
    public static final RegistrySupplier<Item> MATERIA_ECHO_BARK = ITEMS.registerItem("materia_echo_bark", Item::new);
    public static final RegistrySupplier<Item> MATERIA_ECHO_LOG = ITEMS.register("materia_echo_log", name -> new BlockItem(ModBlocks.MATERIA_ECHO_LOG.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STRIPPED_MATERIA_ECHO_LOG = ITEMS.register("stripped_materia_echo_log", name -> new BlockItem(ModBlocks.STRIPPED_MATERIA_ECHO_LOG.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_WOOD = ITEMS.register("materia_echo_wood", name -> new BlockItem(ModBlocks.MATERIA_ECHO_WOOD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STRIPPED_MATERIA_ECHO_WOOD = ITEMS.register("stripped_materia_echo_wood", name -> new BlockItem(ModBlocks.STRIPPED_MATERIA_ECHO_WOOD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_PLANKS = ITEMS.register("materia_echo_planks", name -> new BlockItem(ModBlocks.MATERIA_ECHO_PLANKS.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_LEAVES = ITEMS.register("materia_echo_leaves", name -> new BlockItem(ModBlocks.MATERIA_ECHO_LEAVES.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_SAPLING = ITEMS.register("materia_echo_sapling", name -> new BlockItem(ModBlocks.MATERIA_ECHO_SAPLING.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_STAIRS = ITEMS.register("materia_echo_stairs", name -> new BlockItem(ModBlocks.MATERIA_ECHO_STAIRS.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_SLAB = ITEMS.register("materia_echo_slab", name -> new BlockItem(ModBlocks.MATERIA_ECHO_SLAB.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_VERTICAL_SLAB = ITEMS.register("materia_echo_vertical_slab", name -> new BlockItem(ModBlocks.MATERIA_ECHO_VERTICAL_SLAB.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_FENCE = ITEMS.register("materia_echo_fence", name -> new BlockItem(ModBlocks.MATERIA_ECHO_FENCE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_FENCE_GATE = ITEMS.register("materia_echo_fence_gate", name -> new BlockItem(ModBlocks.MATERIA_ECHO_FENCE_GATE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_BUTTON = ITEMS.register("materia_echo_button", name -> new BlockItem(ModBlocks.MATERIA_ECHO_BUTTON.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_PRESSURE_PLATE = ITEMS.register("materia_echo_pressure_plate", name -> new BlockItem(ModBlocks.MATERIA_ECHO_PRESSURE_PLATE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));

    // --- Tree Stripping Items ---
    public static final RegistrySupplier<Item> CINDER_ASH_FLAKES = ITEMS.registerItem("cinder_ash_flakes", Item::new);
    public static final RegistrySupplier<Item> BIOLUMINESCENT_SPORE_POD = ITEMS.registerItem("bioluminescent_spore_pod", Item::new);
    public static final RegistrySupplier<Item> AETHERIC_BIRCH_BARK = ITEMS.registerItem("aetheric_birch_bark", Item::new);
    public static final RegistrySupplier<Item> STARLIGHT_FLAKES = ITEMS.registerItem("starlight_flakes", Item::new);
    public static final RegistrySupplier<Item> IRON_ROOT_SAP = ITEMS.registerItem("iron_root_sap", Item::new);
    public static final RegistrySupplier<Item> ASTRAL_WILLOW_FIBRE = ITEMS.registerItem("astral_willow_fibre", Item::new);
    public static final RegistrySupplier<Item> BLIGHTED_BARK_FLAKES = ITEMS.registerItem("blighted_bark_flakes", Item::new);

    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_LOG = ITEMS.register("pyre_ash_cedar_log", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_LOG.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STRIPPED_PYRE_ASH_CEDAR_LOG = ITEMS.register("stripped_pyre_ash_cedar_log", name -> new BlockItem(ModBlocks.STRIPPED_PYRE_ASH_CEDAR_LOG.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_WOOD = ITEMS.register("pyre_ash_cedar_wood", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_WOOD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STRIPPED_PYRE_ASH_CEDAR_WOOD = ITEMS.register("stripped_pyre_ash_cedar_wood", name -> new BlockItem(ModBlocks.STRIPPED_PYRE_ASH_CEDAR_WOOD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_PLANKS = ITEMS.register("pyre_ash_cedar_planks", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_PLANKS.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_LEAVES = ITEMS.register("pyre_ash_cedar_leaves", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_LEAVES.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_SAPLING = ITEMS.register("pyre_ash_cedar_sapling", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_SAPLING.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_STAIRS = ITEMS.register("pyre_ash_cedar_stairs", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_STAIRS.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_SLAB = ITEMS.register("pyre_ash_cedar_slab", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_SLAB.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_VERTICAL_SLAB = ITEMS.register("pyre_ash_cedar_vertical_slab", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_VERTICAL_SLAB.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_FENCE = ITEMS.register("pyre_ash_cedar_fence", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_FENCE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_FENCE_GATE = ITEMS.register("pyre_ash_cedar_fence_gate", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_FENCE_GATE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_BUTTON = ITEMS.register("pyre_ash_cedar_button", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_BUTTON.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_PRESSURE_PLATE = ITEMS.register("pyre_ash_cedar_pressure_plate", name -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_PRESSURE_PLATE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_LOG = ITEMS.register("abyssal_spore_cypress_log", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_LOG.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STRIPPED_ABYSSAL_SPORE_CYPRESS_LOG = ITEMS.register("stripped_abyssal_spore_cypress_log", name -> new BlockItem(ModBlocks.STRIPPED_ABYSSAL_SPORE_CYPRESS_LOG.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_WOOD = ITEMS.register("abyssal_spore_cypress_wood", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_WOOD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STRIPPED_ABYSSAL_SPORE_CYPRESS_WOOD = ITEMS.register("stripped_abyssal_spore_cypress_wood", name -> new BlockItem(ModBlocks.STRIPPED_ABYSSAL_SPORE_CYPRESS_WOOD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_PLANKS = ITEMS.register("abyssal_spore_cypress_planks", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_PLANKS.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_LEAVES = ITEMS.register("abyssal_spore_cypress_leaves", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_LEAVES.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_SAPLING = ITEMS.register("abyssal_spore_cypress_sapling", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_SAPLING.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_STAIRS = ITEMS.register("abyssal_spore_cypress_stairs", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_STAIRS.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_SLAB = ITEMS.register("abyssal_spore_cypress_slab", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_SLAB.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_VERTICAL_SLAB = ITEMS.register("abyssal_spore_cypress_vertical_slab", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_VERTICAL_SLAB.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_FENCE = ITEMS.register("abyssal_spore_cypress_fence", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_FENCE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_FENCE_GATE = ITEMS.register("abyssal_spore_cypress_fence_gate", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_FENCE_GATE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_BUTTON = ITEMS.register("abyssal_spore_cypress_button", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_BUTTON.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_PRESSURE_PLATE = ITEMS.register("abyssal_spore_cypress_pressure_plate", name -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_PRESSURE_PLATE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_LOG = ITEMS.register("starlight_aether_birch_log", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_LOG.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STRIPPED_STARLIGHT_AETHER_BIRCH_LOG = ITEMS.register("stripped_starlight_aether_birch_log", name -> new BlockItem(ModBlocks.STRIPPED_STARLIGHT_AETHER_BIRCH_LOG.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_WOOD = ITEMS.register("starlight_aether_birch_wood", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_WOOD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STRIPPED_STARLIGHT_AETHER_BIRCH_WOOD = ITEMS.register("stripped_starlight_aether_birch_wood", name -> new BlockItem(ModBlocks.STRIPPED_STARLIGHT_AETHER_BIRCH_WOOD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_PLANKS = ITEMS.register("starlight_aether_birch_planks", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_PLANKS.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_LEAVES = ITEMS.register("starlight_aether_birch_leaves", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_LEAVES.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_SAPLING = ITEMS.register("starlight_aether_birch_sapling", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_SAPLING.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_STAIRS = ITEMS.register("starlight_aether_birch_stairs", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_STAIRS.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_SLAB = ITEMS.register("starlight_aether_birch_slab", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_SLAB.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_VERTICAL_SLAB = ITEMS.register("starlight_aether_birch_vertical_slab", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_VERTICAL_SLAB.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_FENCE = ITEMS.register("starlight_aether_birch_fence", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_FENCE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_FENCE_GATE = ITEMS.register("starlight_aether_birch_fence_gate", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_FENCE_GATE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_BUTTON = ITEMS.register("starlight_aether_birch_button", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_BUTTON.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_PRESSURE_PLATE = ITEMS.register("starlight_aether_birch_pressure_plate", name -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_PRESSURE_PLATE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_LOG = ITEMS.register("blood_root_iron_oak_log", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_LOG.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STRIPPED_BLOOD_ROOT_IRON_OAK_LOG = ITEMS.register("stripped_blood_root_iron_oak_log", name -> new BlockItem(ModBlocks.STRIPPED_BLOOD_ROOT_IRON_OAK_LOG.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_WOOD = ITEMS.register("blood_root_iron_oak_wood", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_WOOD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STRIPPED_BLOOD_ROOT_IRON_OAK_WOOD = ITEMS.register("stripped_blood_root_iron_oak_wood", name -> new BlockItem(ModBlocks.STRIPPED_BLOOD_ROOT_IRON_OAK_WOOD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_PLANKS = ITEMS.register("blood_root_iron_oak_planks", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_PLANKS.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_LEAVES = ITEMS.register("blood_root_iron_oak_leaves", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_LEAVES.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_SAPLING = ITEMS.register("blood_root_iron_oak_sapling", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_SAPLING.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_STAIRS = ITEMS.register("blood_root_iron_oak_stairs", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_STAIRS.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_SLAB = ITEMS.register("blood_root_iron_oak_slab", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_SLAB.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_VERTICAL_SLAB = ITEMS.register("blood_root_iron_oak_vertical_slab", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_VERTICAL_SLAB.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_FENCE = ITEMS.register("blood_root_iron_oak_fence", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_FENCE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_FENCE_GATE = ITEMS.register("blood_root_iron_oak_fence_gate", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_FENCE_GATE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_BUTTON = ITEMS.register("blood_root_iron_oak_button", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_BUTTON.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_PRESSURE_PLATE = ITEMS.register("blood_root_iron_oak_pressure_plate", name -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_PRESSURE_PLATE.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, name)).useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_CHEST_ITEM = ITEMS.registerItem("pyre_ash_cedar_chest",
            props -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_CHEST.get(), props));

    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_CHEST_ITEM = ITEMS.registerItem("abyssal_spore_cypress_chest",
            props -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_CHEST.get(), props));

    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_CHEST_ITEM = ITEMS.registerItem("starlight_aether_birch_chest",
            props -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_CHEST.get(), props));

    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_CHEST_ITEM = ITEMS.registerItem("blood_root_iron_oak_chest",
            props -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_CHEST.get(), props));

    public static final RegistrySupplier<Item> ASTRAL_VEIL_WILLOW_CHEST_ITEM = ITEMS.registerItem("astral_veil_willow_chest",
            props -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_CHEST.get(), props));

    public static final RegistrySupplier<Item> VOID_BLIGHT_MANGROVE_CHEST_ITEM = ITEMS.registerItem("void_blight_mangrove_chest",
            props -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_CHEST.get(), props));

    public static final RegistrySupplier<Item> AMBER_CHEST_ITEM = ITEMS.registerItem("amber_chest",
            props -> new BlockItem(ModBlocks.AMBER_CHEST.get(), props));

    public static final RegistrySupplier<Item> RUBBER_CHEST_ITEM = ITEMS.registerItem("rubber_chest",
            props -> new BlockItem(ModBlocks.RUBBER_CHEST.get(), props));

    public static final RegistrySupplier<Item> SILVER_PINE_CHEST_ITEM = ITEMS.registerItem("silver_pine_chest",
            props -> new BlockItem(ModBlocks.SILVER_PINE_CHEST.get(), props.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> MATERIA_ECHO_CHEST_ITEM = ITEMS.registerItem("materia_echo_chest",
            props -> new BlockItem(ModBlocks.MATERIA_ECHO_CHEST.get(), props));

    // --- WOODEN BARRELS ---
    public static final RegistrySupplier<Item> PYRE_ASH_CEDAR_BARREL = ITEMS.registerItem("pyre_ash_cedar_barrel", props -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_BARREL.get(), props.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ABYSSAL_SPORE_CYPRESS_BARREL = ITEMS.registerItem("abyssal_spore_cypress_barrel", props -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_BARREL.get(), props.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_AETHER_BIRCH_BARREL = ITEMS.registerItem("starlight_aether_birch_barrel", props -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_BARREL.get(), props.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLOOD_ROOT_IRON_OAK_BARREL = ITEMS.registerItem("blood_root_iron_oak_barrel", props -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_BARREL.get(), props.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_VEIL_WILLOW_BARREL = ITEMS.registerItem("astral_veil_willow_barrel", props -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_BARREL.get(), props.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> VOID_BLIGHT_MANGROVE_BARREL = ITEMS.registerItem("void_blight_mangrove_barrel", props -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_BARREL.get(), props.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> AMBER_BARREL = ITEMS.registerItem("amber_barrel", props -> new BlockItem(ModBlocks.AMBER_BARREL.get(), props.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> RUBBER_BARREL = ITEMS.registerItem("rubber_barrel", props -> new BlockItem(ModBlocks.RUBBER_BARREL.get(), props.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> SILVER_PINE_BARREL = ITEMS.registerItem("silver_pine_barrel", props -> new BlockItem(ModBlocks.SILVER_PINE_BARREL.get(), props.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_ECHO_BARREL = ITEMS.registerItem("materia_echo_barrel", props -> new BlockItem(ModBlocks.MATERIA_ECHO_BARREL.get(), props.useBlockDescriptionPrefix()));


    // ==========================================
    // ASTRAL MATERIA & CELESTIAL SUITE ITEMS
    // ==========================================
    // BlockItems
    public static final RegistrySupplier<Item> ASTRAL_MARBLE_ITEM = ITEMS.registerItem("astral_marble", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_MARBLE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_MARBLE_BRICKS_ITEM = ITEMS.registerItem("astral_marble_bricks", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_MARBLE_BRICKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_MARBLE_SLAB_ITEM = ITEMS.registerItem("astral_marble_slab", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_MARBLE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_MARBLE_STAIRS_ITEM = ITEMS.registerItem("astral_marble_stairs", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_MARBLE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_MARBLE_WALL_ITEM = ITEMS.registerItem("astral_marble_wall", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_MARBLE_WALL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> SOOTY_MARBLE_ITEM = ITEMS.registerItem("sooty_marble", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.SOOTY_MARBLE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> RUNED_ASTRAL_MARBLE_ITEM = ITEMS.registerItem("runed_astral_marble", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.RUNED_ASTRAL_MARBLE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ENGRAVED_ASTRAL_SLATE_ITEM = ITEMS.registerItem("engraved_astral_slate", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ENGRAVED_ASTRAL_SLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> CHISELED_ASTRAL_MARBLE_ITEM = ITEMS.registerItem("chiseled_astral_marble", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.CHISELED_ASTRAL_MARBLE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_PILLAR_ITEM = ITEMS.registerItem("starlight_pillar", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.STARLIGHT_PILLAR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_MIRROR_BLOCK_ITEM = ITEMS.registerItem("astral_mirror_block", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_MIRROR_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_IMPACTITE_ITEM = ITEMS.registerItem("astral_impactite", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_IMPACTITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BUDDING_ASTRAL_IMPACTITE_ITEM = ITEMS.registerItem("budding_astral_impactite", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.BUDDING_ASTRAL_IMPACTITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> SMALL_ASTRAL_CRYSTAL_BUD_ITEM = ITEMS.registerItem("small_astral_crystal_bud", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.SMALL_ASTRAL_CRYSTAL_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MEDIUM_ASTRAL_CRYSTAL_BUD_ITEM = ITEMS.registerItem("medium_astral_crystal_bud", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.MEDIUM_ASTRAL_CRYSTAL_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> LARGE_ASTRAL_CRYSTAL_BUD_ITEM = ITEMS.registerItem("large_astral_crystal_bud", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.LARGE_ASTRAL_CRYSTAL_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_CRYSTAL_CLUSTER_ITEM = ITEMS.registerItem("astral_crystal_cluster", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_CRYSTAL_CLUSTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_CRYSTAL_BLOCK_ITEM = ITEMS.registerItem("astral_crystal_block", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_CRYSTAL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_ALTAR_CORE_ITEM = ITEMS.registerItem("astral_altar_core", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_ALTAR_CORE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> RESONANCE_PYLON_ITEM = ITEMS.registerItem("resonance_pylon", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.RESONANCE_PYLON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_PEDESTAL_ITEM = ITEMS.registerItem("astral_pedestal", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_PEDESTAL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> FOCAL_LENS_MOUNT_ITEM = ITEMS.registerItem("focal_lens_mount", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.FOCAL_LENS_MOUNT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_INFUSION_PEDESTAL_ITEM = ITEMS.registerItem("astral_infusion_pedestal", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_INFUSION_PEDESTAL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ASTRAL_COLLECTOR_ITEM = ITEMS.registerItem("astral_collector", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ASTRAL_COLLECTOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> CELESTIAL_BEACON_CONTROLLER_ITEM = ITEMS.registerItem("celestial_beacon_controller", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.CELESTIAL_BEACON_CONTROLLER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> DORMANT_CRYSTAL_RELIC_ITEM = ITEMS.registerItem("dormant_crystal_relic", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.DORMANT_CRYSTAL_RELIC.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STATIONARY_BRASS_TELESCOPE_ITEM = ITEMS.registerItem("stationary_brass_telescope", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.STATIONARY_BRASS_TELESCOPE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> CELESTIAL_ARMILLARY_CONTROLLER_ITEM = ITEMS.registerItem("celestial_armillary_controller", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.CELESTIAL_ARMILLARY_CONTROLLER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STONE_HOPPER_BASIN_ITEM = ITEMS.registerItem("stone_hopper_basin", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.STONE_HOPPER_BASIN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> REFRACTIVE_ASTRAL_LENS_ITEM = ITEMS.registerItem("refractive_astral_lens", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.REFRACTIVE_ASTRAL_LENS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> SECONDARY_ASTRAL_LENS_ITEM = ITEMS.registerItem("secondary_astral_lens", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.SECONDARY_ASTRAL_LENS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BEAM_SPLITTER_PRISM_ITEM = ITEMS.registerItem("beam_splitter_prism", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.BEAM_SPLITTER_PRISM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> PURE_OPTIC_FIBER_ITEM = ITEMS.registerItem("pure_optic_fiber", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.PURE_OPTIC_FIBER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> OPTICAL_TRANSMITTER_PORT_ITEM = ITEMS.registerItem("optical_transmitter_port", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.OPTICAL_TRANSMITTER_PORT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> OPTICAL_RECEIVER_PORT_ITEM = ITEMS.registerItem("optical_receiver_port", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.OPTICAL_RECEIVER_PORT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> OPTICAL_BOOSTER_AMPLIFIER_ITEM = ITEMS.registerItem("optical_booster_amplifier", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.OPTICAL_BOOSTER_AMPLIFIER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MATERIA_FLUX_DISTRIBUTOR_ITEM = ITEMS.registerItem("materia_flux_distributor", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.MATERIA_FLUX_DISTRIBUTOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> OPTIC_RECEIVER_ITEM = ITEMS.registerItem("optic_receiver", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.OPTIC_RECEIVER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> OPTIC_TRANSMITTER_ITEM = ITEMS.registerItem("optic_transmitter", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.OPTIC_TRANSMITTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> CAGED_OPTIC_BULB_ITEM = ITEMS.registerItem("caged_optic_bulb", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.CAGED_OPTIC_BULB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> IRON_LAMP_POST_ITEM = ITEMS.registerItem("iron_lamp_post", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.IRON_LAMP_POST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BRASS_LAMP_POST_ITEM = ITEMS.registerItem("brass_lamp_post", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.BRASS_LAMP_POST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STEEL_LAMP_POST_ITEM = ITEMS.registerItem("steel_lamp_post", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.STEEL_LAMP_POST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> GLASS_LAMP_POST_ITEM = ITEMS.registerItem("glass_lamp_post", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.GLASS_LAMP_POST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> RESONANCE_STARLIGHT_FOUNTAIN_ITEM = ITEMS.registerItem("resonance_starlight_fountain", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.RESONANCE_STARLIGHT_FOUNTAIN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> LUMINOUS_TRELLIS_ARBOR_ITEM = ITEMS.registerItem("luminous_trellis_arbor", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.LUMINOUS_TRELLIS_ARBOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ATTUNED_DISPLAY_VITRINE_ITEM = ITEMS.registerItem("attuned_display_vitrine", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ATTUNED_DISPLAY_VITRINE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> CELESTIAL_GRANDFATHER_CLOCK_ITEM = ITEMS.registerItem("celestial_grandfather_clock", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.CELESTIAL_GRANDFATHER_CLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ILLUMINATED_BALUSTRADE_ITEM = ITEMS.registerItem("illuminated_balustrade", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.ILLUMINATED_BALUSTRADE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> STARLIGHT_CARPET_ITEM = ITEMS.registerItem("starlight_carpet", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.STARLIGHT_CARPET.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> GLOWPEG_ITEM = ITEMS.registerItem("glowpeg", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.GLOWPEG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> SOUL_GLOWPEG_ITEM = ITEMS.registerItem("soul_glowpeg", properties -> new net.minecraft.world.item.BlockItem(ModBlocks.SOUL_GLOWPEG.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Instruments, Scribing & Baubles
    public static final RegistrySupplier<Item> LOOKING_GLASS = ITEMS.registerItem("looking_glass", properties -> new ddraig.net.entropica.item.LookingGlassItem(properties.stacksTo(1)));
    public static final RegistrySupplier<Item> ASTROLABE = ITEMS.registerItem("astrolabe", properties -> new ddraig.net.entropica.item.AstrolabeItem(properties.stacksTo(1)));
    public static final RegistrySupplier<Item> DRAFTING_COMPASS = ITEMS.registerItem("drafting_compass", properties -> new Item(properties.stacksTo(1)));
    public static final RegistrySupplier<Item> STAR_CHART_BLANK = ITEMS.registerItem("star_chart_blank", Item::new);
    public static final RegistrySupplier<Item> STAR_CHART_COMPLETED = ITEMS.registerItem("star_chart_completed", properties -> new ddraig.net.entropica.item.CompletedStarChartItem(properties));
    public static final RegistrySupplier<Item> ASTRAL_LINKING_WAND = ITEMS.registerItem("astral_linking_wand", properties -> new ddraig.net.entropica.item.AstralLinkingWandItem(properties.stacksTo(1)));
    public static final RegistrySupplier<Item> CELESTIAL_ATLAS = ITEMS.registerItem("celestial_atlas", properties -> new ddraig.net.entropica.item.CelestialAtlasItem(properties.stacksTo(1)));
    public static final RegistrySupplier<Item> MORTAR_AND_PESTLE = ITEMS.registerItem("mortar_and_pestle", properties -> new ddraig.net.entropica.item.MortarAndPestleItem(properties.stacksTo(1).durability(256)));

    // Materials, Crystals & Equipment
    public static final RegistrySupplier<Item> ASTRAL_CRYSTAL = ITEMS.registerItem("astral_crystal", properties -> new ddraig.net.entropica.item.AstralCrystalItem(properties.stacksTo(1)));
    public static final RegistrySupplier<Item> ASTRAL_CRYSTAL_SEED = ITEMS.registerItem("astral_crystal_seed", properties -> new ddraig.net.entropica.item.AstralCrystalSeedItem(properties.stacksTo(64)));
    public static final RegistrySupplier<Item> STARLIGHT_SILK = ITEMS.registerItem("starlight_silk", Item::new);
    public static final RegistrySupplier<Item> ASTRAL_CRYSTAL_THREAD = ITEMS.registerItem("astral_crystal_thread", Item::new);
    public static final RegistrySupplier<Item> STARLIGHT_CLOTH = ITEMS.registerItem("starlight_cloth", Item::new);
    public static final RegistrySupplier<Item> CRYSTAL_SWORD = ITEMS.registerItem("crystal_sword", properties -> new ddraig.net.entropica.item.CrystalToolItem(properties.sword(ToolMaterial.NETHERITE, 3.0F, -2.4F).durability(1250), ddraig.net.entropica.item.CrystalToolItem.ToolType.SWORD));
    public static final RegistrySupplier<Item> CRYSTAL_PICKAXE = ITEMS.registerItem("crystal_pickaxe", properties -> new ddraig.net.entropica.item.CrystalToolItem(properties.pickaxe(ToolMaterial.NETHERITE, 1.0F, -2.8F).durability(1250), ddraig.net.entropica.item.CrystalToolItem.ToolType.PICKAXE));
    public static final RegistrySupplier<Item> CRYSTAL_AXE = ITEMS.registerItem("crystal_axe", properties -> new ddraig.net.entropica.item.CrystalToolItem(properties.axe(ToolMaterial.NETHERITE, 5.0F, -3.0F).durability(1250), ddraig.net.entropica.item.CrystalToolItem.ToolType.AXE));
    public static final RegistrySupplier<Item> CRYSTAL_SHOVEL = ITEMS.registerItem("crystal_shovel", properties -> new ddraig.net.entropica.item.CrystalToolItem(properties.shovel(ToolMaterial.NETHERITE, 1.5F, -3.0F).durability(1250), ddraig.net.entropica.item.CrystalToolItem.ToolType.SHOVEL));
    public static final RegistrySupplier<Item> CRYSTAL_HOE = ITEMS.registerItem("crystal_hoe", properties -> new ddraig.net.entropica.item.CrystalToolItem(properties.hoe(ToolMaterial.NETHERITE, -4.0F, 0.0F).durability(1250), ddraig.net.entropica.item.CrystalToolItem.ToolType.HOE));

    public static final RegistrySupplier<Item> DRAINED_CRYSTAL_SWORD = ITEMS.registerItem("drained_crystal_sword", properties -> new ddraig.net.entropica.item.DrainedCrystalToolItem(properties.stacksTo(1), ddraig.net.entropica.item.DrainedCrystalToolItem.DrainedType.SWORD));
    public static final RegistrySupplier<Item> DRAINED_CRYSTAL_PICKAXE = ITEMS.registerItem("drained_crystal_pickaxe", properties -> new ddraig.net.entropica.item.DrainedCrystalToolItem(properties.stacksTo(1), ddraig.net.entropica.item.DrainedCrystalToolItem.DrainedType.PICKAXE));
    public static final RegistrySupplier<Item> DRAINED_CRYSTAL_AXE = ITEMS.registerItem("drained_crystal_axe", properties -> new ddraig.net.entropica.item.DrainedCrystalToolItem(properties.stacksTo(1), ddraig.net.entropica.item.DrainedCrystalToolItem.DrainedType.AXE));
    public static final RegistrySupplier<Item> DRAINED_CRYSTAL_SHOVEL = ITEMS.registerItem("drained_crystal_shovel", properties -> new ddraig.net.entropica.item.DrainedCrystalToolItem(properties.stacksTo(1), ddraig.net.entropica.item.DrainedCrystalToolItem.DrainedType.SHOVEL));
    public static final RegistrySupplier<Item> DRAINED_CRYSTAL_HOE = ITEMS.registerItem("drained_crystal_hoe", properties -> new ddraig.net.entropica.item.DrainedCrystalToolItem(properties.stacksTo(1), ddraig.net.entropica.item.DrainedCrystalToolItem.DrainedType.HOE));
    public static final RegistrySupplier<Item> DRAINED_CRYSTAL_TOOL = ITEMS.registerItem("drained_crystal_tool", properties -> new ddraig.net.entropica.item.DrainedCrystalToolItem(properties.stacksTo(1), ddraig.net.entropica.item.DrainedCrystalToolItem.DrainedType.GENERIC));
    public static final RegistrySupplier<Item> RESPLENDENT_PRISM = ITEMS.registerItem("resplendent_prism", properties -> new Item(properties.stacksTo(1)));
    public static final RegistrySupplier<Item> MANTLE_OF_THE_STARS = ITEMS.registerItem("mantle_of_the_stars", properties -> new Item(properties.stacksTo(1)));

    // Spellcrafting Workstation & Autocast Pedestal BlockItems
    public static final RegistrySupplier<BlockItem> ARCANE_SCRIBING_TABLE_ITEM = ITEMS.registerItem("arcane_scribing_table", properties -> new BlockItem(ModBlocks.ARCANE_SCRIBING_TABLE.get(), properties));
    public static final RegistrySupplier<BlockItem> RUNIC_ANVIL_ITEM = ITEMS.registerItem("runic_anvil", properties -> new BlockItem(ModBlocks.RUNIC_ANVIL.get(), properties));
    public static final RegistrySupplier<BlockItem> AUTOCAST_PEDESTAL_STONE_ITEM = ITEMS.registerItem("autocast_pedestal_stone", properties -> new BlockItem(ModBlocks.AUTOCAST_PEDESTAL_STONE.get(), properties));
    public static final RegistrySupplier<BlockItem> AUTOCAST_PEDESTAL_MARBLE_ITEM = ITEMS.registerItem("autocast_pedestal_marble", properties -> new BlockItem(ModBlocks.AUTOCAST_PEDESTAL_MARBLE.get(), properties));
    public static final RegistrySupplier<BlockItem> AUTOCAST_PEDESTAL_QUARTZ_ITEM = ITEMS.registerItem("autocast_pedestal_quartz", properties -> new BlockItem(ModBlocks.AUTOCAST_PEDESTAL_QUARTZ.get(), properties));
    public static final RegistrySupplier<BlockItem> AUTOCAST_PEDESTAL_ASTRAL_SLATE_ITEM = ITEMS.registerItem("autocast_pedestal_astral_slate", properties -> new BlockItem(ModBlocks.AUTOCAST_PEDESTAL_ASTRAL_SLATE.get(), properties));

    // Scholar's Journals (Celestial Lore Books Volumes I - XIII)
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL1 = ITEMS.registerItem("celestial_journal_vol1", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 1));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL2 = ITEMS.registerItem("celestial_journal_vol2", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 2));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL3 = ITEMS.registerItem("celestial_journal_vol3", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 3));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL4 = ITEMS.registerItem("celestial_journal_vol4", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 4));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL5 = ITEMS.registerItem("celestial_journal_vol5", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 5));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL6 = ITEMS.registerItem("celestial_journal_vol6", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 6));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL7 = ITEMS.registerItem("celestial_journal_vol7", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 7));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL8 = ITEMS.registerItem("celestial_journal_vol8", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 8));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL9 = ITEMS.registerItem("celestial_journal_vol9", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 9));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL10 = ITEMS.registerItem("celestial_journal_vol10", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 10));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL11 = ITEMS.registerItem("celestial_journal_vol11", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 11));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL12 = ITEMS.registerItem("celestial_journal_vol12", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 12));
    public static final RegistrySupplier<Item> CELESTIAL_JOURNAL_VOL13 = ITEMS.registerItem("celestial_journal_vol13", properties -> new ddraig.net.entropica.item.CelestialJournalItem(properties.stacksTo(1), 13));

    // ==========================================
    // BIOME 1: 2.1 BLUE-GLACIER SHELF & RUNIC SPIRE ITEMS
    // ==========================================
    // BlockItems
    public static final RegistrySupplier<BlockItem> AEGIS_CRYSTAL_BLOCK_ITEM = ITEMS.registerItem("aegis_crystal_block",
            properties -> new BlockItem(ModBlocks.AEGIS_CRYSTAL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AEGIS_CRYSTAL_BUD_ITEM = ITEMS.registerItem("aegis_crystal_bud",
            properties -> new BlockItem(ModBlocks.AEGIS_CRYSTAL_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AEGIS_CRYSTAL_CLUSTER_ITEM = ITEMS.registerItem("aegis_crystal_cluster",
            properties -> new BlockItem(ModBlocks.AEGIS_CRYSTAL_CLUSTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUNIC_BLUE_ICE_ITEM = ITEMS.registerItem("runic_blue_ice",
            properties -> new BlockItem(ModBlocks.RUNIC_BLUE_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUNED_BASALT_PILLAR_ITEM = ITEMS.registerItem("runed_basalt_pillar",
            properties -> new BlockItem(ModBlocks.RUNED_BASALT_PILLAR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLACIAL_HEART_ROOT_ITEM = ITEMS.registerItem("glacial_heart_root",
            properties -> new BlockItem(ModBlocks.GLACIAL_HEART_ROOT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SHIELDING_BRAMBLE_ITEM = ITEMS.registerItem("shielding_bramble",
            properties -> new BlockItem(ModBlocks.SHIELDING_BRAMBLE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> THORNED_WIRE_ITEM = ITEMS.registerItem("thorned_wire",
            properties -> new BlockItem(ModBlocks.THORNED_WIRE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLACIAL_BARRICADE_ITEM = ITEMS.registerItem("glacial_barricade",
            properties -> new BlockItem(ModBlocks.GLACIAL_BARRICADE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONDUCTIVE_AEGIS_PLATING_ITEM = ITEMS.registerItem("conductive_aegis_plating",
            properties -> new BlockItem(ModBlocks.CONDUCTIVE_AEGIS_PLATING.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLACIAL_ICE_MAKER_ITEM = ITEMS.registerItem("glacial_ice_maker",
            properties -> new BlockItem(ModBlocks.GLACIAL_ICE_MAKER.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 1 Items
    public static final RegistrySupplier<Item> AEGIS_CRYSTAL_SHARD = ITEMS.registerItem("aegis_crystal_shard", Item::new);
    public static final RegistrySupplier<Item> RIMEBLOOM_PETAL = ITEMS.registerItem("rimebloom_petal", Item::new);
    public static final RegistrySupplier<Item> RIMEBLOOM_DYE = ITEMS.registerItem("rimebloom_dye", Item::new);
    public static final RegistrySupplier<Item> SHIELDING_THORN_FIBER = ITEMS.registerItem("shielding_thorn_fiber", Item::new);
    public static final RegistrySupplier<Item> SPIKED_ARMOR_LINING = ITEMS.registerItem("spiked_armor_lining",
            ddraig.net.entropica.item.biome1.SpikedArmorLiningItem::new);
    public static final RegistrySupplier<Item> AEGIS_SHIELDING_LINING = ITEMS.registerItem("aegis_shielding_lining",
            ddraig.net.entropica.item.biome1.AegisShieldingLiningItem::new);
    public static final RegistrySupplier<Item> FROST_CORE_SHARD = ITEMS.registerItem("frost_core_shard", Item::new);
    public static final RegistrySupplier<Item> INSULATED_GLACIAL_WOOL = ITEMS.registerItem("insulated_glacial_wool", Item::new);
    public static final RegistrySupplier<Item> RAW_MAMMOT_MEAT = ITEMS.registerItem("raw_mammot_meat",
            properties -> new Item(properties.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.4f).build())));
    public static final RegistrySupplier<Item> COOKED_MAMMOT_MEAT = ITEMS.registerItem("cooked_mammot_meat",
            properties -> new Item(properties.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(9).saturationModifier(0.85f).build())));
    public static final RegistrySupplier<Item> THERMAL_INSULATED_BLANKET = ITEMS.registerItem("thermal_insulated_blanket",
            ddraig.net.entropica.item.biome1.ThermalInsulatedBlanketItem::new);
    public static final RegistrySupplier<Item> GLACIAL_FOCUS_LENS = ITEMS.registerItem("glacial_focus_lens",
            ddraig.net.entropica.item.biome1.GlacialFocusLensItem::new);
    public static final RegistrySupplier<Item> GLACIAL_FROST_CORE_SPAWN_EGG = ITEMS.registerItem("glacial_frost_core_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.GLACIAL_FROST_CORE, properties));
    public static final RegistrySupplier<Item> FROST_TUSK_MAMMOT_SPAWN_EGG = ITEMS.registerItem("frost_tusk_mammot_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.FROST_TUSK_MAMMOT, properties));

    // ==========================================
    // BIOME 2: 2.2 AURORAL SKERRIES & AURORAL WELLSPRING ITEMS
    // ==========================================
    // BlockItems (10)
    public static final RegistrySupplier<BlockItem> GLIMMER_ICE_ITEM = ITEMS.registerItem("glimmer_ice",
            properties -> new BlockItem(ModBlocks.GLIMMER_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> COARSE_GRAVEL_ITEM = ITEMS.registerItem("coarse_gravel",
            properties -> new BlockItem(ModBlocks.COARSE_GRAVEL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_FEATHER_MOSS_ITEM = ITEMS.registerItem("auroral_feather_moss",
            properties -> new BlockItem(ModBlocks.AURORAL_FEATHER_MOSS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MIST_VEIL_FERN_ITEM = ITEMS.registerItem("mist_veil_fern",
            properties -> new BlockItem(ModBlocks.MIST_VEIL_FERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_LANTERN_ITEM = ITEMS.registerItem("auroral_lantern",
            properties -> new BlockItem(ModBlocks.AURORAL_LANTERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> THERMAL_HEAT_LAMP_ITEM = ITEMS.registerItem("thermal_heat_lamp",
            properties -> new BlockItem(ModBlocks.THERMAL_HEAT_LAMP.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLOW_GEL_PATHING_ITEM = ITEMS.registerItem("glow_gel_pathing",
            properties -> new BlockItem(ModBlocks.GLOW_GEL_PATHING.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STATIC_REDSTONE_COUPLER_ITEM = ITEMS.registerItem("static_redstone_coupler",
            properties -> new BlockItem(ModBlocks.STATIC_REDSTONE_COUPLER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_LENS_BLOCK_ITEM = ITEMS.registerItem("auroral_lens_block",
            properties -> new BlockItem(ModBlocks.AURORAL_LENS_BLOCK.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 2 Items (10)
    public static final RegistrySupplier<Item> AURORA_DUST = ITEMS.registerItem("aurora_dust", Item::new);
    public static final RegistrySupplier<Item> GLOWING_AURORAL_FIBER = ITEMS.registerItem("glowing_auroral_fiber", Item::new);
    public static final RegistrySupplier<Item> MIST_VEIL_FROND = ITEMS.registerItem("mist_veil_frond", Item::new);
    public static final RegistrySupplier<Item> WARM_AURORA_PETAL = ITEMS.registerItem("warm_aurora_petal", Item::new);
    public static final RegistrySupplier<Item> CAMOUFLAGE_CLOAK = ITEMS.registerItem("camouflage_cloak",
            ddraig.net.entropica.item.biome2.CamouflageCloakItem::new);
    public static final RegistrySupplier<Item> AURORAL_GELATIN = ITEMS.registerItem("auroral_gelatin", Item::new);
    public static final RegistrySupplier<Item> CHARGED_GLOW_TENTACLE = ITEMS.registerItem("charged_glow_tentacle", Item::new);
    public static final RegistrySupplier<Item> AURORAL_WAND = ITEMS.registerItem("auroral_wand",
            ddraig.net.entropica.item.biome2.AuroralWandItem::new);
    public static final RegistrySupplier<Item> VAPOR_CONDENSATE_CRYSTALS = ITEMS.registerItem("vapor_condensate_crystals",
            properties -> new Item(properties.rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistrySupplier<Item> AURORA_JELLY_SPAWN_EGG = ITEMS.registerItem("aurora_jelly_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.AURORA_JELLY, properties));

    // ==========================================
    // BIOME 3: 2.3 FROST-BITE FLOES ITEMS
    // ==========================================
    // BlockItems (6)
    public static final RegistrySupplier<BlockItem> ROTTEN_ICE_ITEM = ITEMS.registerItem("rotten_ice",
            properties -> new BlockItem(ModBlocks.ROTTEN_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHTED_PACKED_ICE_ITEM = ITEMS.registerItem("blighted_packed_ice",
            properties -> new BlockItem(ModBlocks.BLIGHTED_PACKED_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> NECROTIC_SLIME_PATCH_ITEM = ITEMS.registerItem("necrotic_slime_patch",
            properties -> new BlockItem(ModBlocks.NECROTIC_SLIME_PATCH.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> NECROTIC_SLIME_BLOCK_ITEM = ITEMS.registerItem("necrotic_slime_block",
            properties -> new BlockItem(ModBlocks.NECROTIC_SLIME_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> FROZEN_SPRUCE_BRANCH_ITEM = ITEMS.registerItem("frozen_spruce_branch",
            properties -> new BlockItem(ModBlocks.FROZEN_SPRUCE_BRANCH.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CURED_FROST_HIDE_BLOCK_ITEM = ITEMS.registerItem("cured_frost_hide_block",
            properties -> new BlockItem(ModBlocks.CURED_FROST_HIDE_BLOCK.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 3 Items (10)
    public static final RegistrySupplier<Item> ROT_POWDER = ITEMS.registerItem("rot_powder", Item::new);
    public static final RegistrySupplier<Item> NECROTIC_SLIME = ITEMS.registerItem("necrotic_slime", Item::new);
    public static final RegistrySupplier<Item> NECROTIC_SLIME_BUCKET = ITEMS.registerItem("necrotic_slime_bucket",
            ddraig.net.entropica.item.biome3.NecroticSlimeBucketItem::new);
    public static final RegistrySupplier<Item> SEA_SALT_CRYSTALS = ITEMS.registerItem("sea_salt_crystals", Item::new);
    public static final RegistrySupplier<Item> CURED_FROST_VEINED_HIDE = ITEMS.registerItem("cured_frost_veined_hide", Item::new);
    public static final RegistrySupplier<Item> FROST_BITE_DAGGER = ITEMS.registerItem("frost_bite_dagger",
            properties -> new ddraig.net.entropica.item.biome3.FrostBiteDaggerItem(
                    properties.sword(ToolMaterial.DIAMOND, 2.0F, -1.8F)));
    public static final RegistrySupplier<Item> CRYO_INSULATED_HELMET = ITEMS.registerItem("cryo_insulated_helmet",
            properties -> new ddraig.net.entropica.item.biome3.CryoInsulatedArmorItem(
                    net.minecraft.world.entity.EquipmentSlot.HEAD, 330, 3.0D, 1.5D, properties));
    public static final RegistrySupplier<Item> CRYO_INSULATED_CHESTPLATE = ITEMS.registerItem("cryo_insulated_chestplate",
            properties -> new ddraig.net.entropica.item.biome3.CryoInsulatedArmorItem(
                    net.minecraft.world.entity.EquipmentSlot.CHEST, 480, 7.0D, 1.5D, properties));
    public static final RegistrySupplier<Item> CRYO_INSULATED_LEGGINGS = ITEMS.registerItem("cryo_insulated_leggings",
            properties -> new ddraig.net.entropica.item.biome3.CryoInsulatedArmorItem(
                    net.minecraft.world.entity.EquipmentSlot.LEGS, 450, 5.0D, 1.5D, properties));
    public static final RegistrySupplier<Item> CRYO_INSULATED_BOOTS = ITEMS.registerItem("cryo_insulated_boots",
            properties -> new ddraig.net.entropica.item.biome3.CryoInsulatedArmorItem(
                    net.minecraft.world.entity.EquipmentSlot.FEET, 390, 3.0D, 1.5D, properties));

    // ==========================================
    // BIOME 4: 2.4 CRYSTALLINE PACK-ICE & AEGIS SHIELDING MONOLITH ITEMS
    // ==========================================
    // BlockItems (6)
    public static final RegistrySupplier<BlockItem> AEGIS_QUARTZ_BLOCK_ITEM = ITEMS.registerItem("aegis_quartz_block",
            properties -> new BlockItem(ModBlocks.AEGIS_QUARTZ_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AEGIS_QUARTZ_CLUSTER_ITEM = ITEMS.registerItem("aegis_quartz_cluster",
            properties -> new BlockItem(ModBlocks.AEGIS_QUARTZ_CLUSTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BISMUTH_ORE_ITEM = ITEMS.registerItem("bismuth_ore",
            properties -> new BlockItem(ModBlocks.BISMUTH_ORE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BISMUTH_BLOCK_ITEM = ITEMS.registerItem("bismuth_block",
            properties -> new BlockItem(ModBlocks.BISMUTH_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AEGIS_PLATED_STONE_ITEM = ITEMS.registerItem("aegis_plated_stone",
            properties -> new BlockItem(ModBlocks.AEGIS_PLATED_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BISMUTH_KEY_PEDESTAL_ITEM = ITEMS.registerItem("bismuth_key_pedestal",
            properties -> new BlockItem(ModBlocks.BISMUTH_KEY_PEDESTAL.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 4 Items (5)
    public static final RegistrySupplier<Item> AEGIS_QUARTZ = ITEMS.registerItem("aegis_quartz", Item::new);
    public static final RegistrySupplier<Item> RAW_BISMUTH = ITEMS.registerItem("raw_bismuth", Item::new);
    public static final RegistrySupplier<Item> BISMUTH_INGOT = ITEMS.registerItem("bismuth_ingot", Item::new);
    public static final RegistrySupplier<Item> AEGIS_WARDING_EMBLEM = ITEMS.registerItem("aegis_warding_emblem",
            ddraig.net.entropica.item.biome4.AegisWardingEmblemItem::new);
    public static final RegistrySupplier<Item> AEGIS_SHIELDING_CHARM = ITEMS.registerItem("aegis_shielding_charm",
            ddraig.net.entropica.item.biome4.AegisShieldingCharmItem::new);

    // ==========================================
    // BIOME 5: 2.5 SILENT FJORD ITEMS
    // ==========================================
    // BlockItems (5)
    public static final RegistrySupplier<BlockItem> BASALT_COLUMN_ITEM = ITEMS.registerItem("basalt_column",
            properties -> new BlockItem(ModBlocks.BASALT_COLUMN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CHISELED_ECLIPSE_BASALT_ITEM = ITEMS.registerItem("chiseled_eclipse_basalt",
            properties -> new BlockItem(ModBlocks.CHISELED_ECLIPSE_BASALT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLUE_FROZEN_MOSS_ITEM = ITEMS.registerItem("blue_frozen_moss",
            properties -> new BlockItem(ModBlocks.BLUE_FROZEN_MOSS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLUE_FROZEN_MOSS_CARPET_ITEM = ITEMS.registerItem("blue_frozen_moss_carpet",
            properties -> new BlockItem(ModBlocks.BLUE_FROZEN_MOSS_CARPET.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SHADOWED_ECLIPSE_MOSS_ITEM = ITEMS.registerItem("shadowed_eclipse_moss",
            properties -> new BlockItem(ModBlocks.SHADOWED_ECLIPSE_MOSS.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 5 Items (+ BASALT_PICKAXE upgraded above)
    public static final RegistrySupplier<Item> FROZEN_MOSS_CLUMP = ITEMS.registerItem("frozen_moss_clump", Item::new);
    public static final RegistrySupplier<Item> CRYO_GRENADE = ITEMS.registerItem("cryo_grenade",
            ddraig.net.entropica.item.biome5.CryoGrenadeItem::new);
    public static final RegistrySupplier<Item> SILENT_STRIDERS = ITEMS.registerItem("silent_striders",
            ddraig.net.entropica.item.biome5.SilentStridersItem::new);

    // ==========================================
    // BIOME 6: 2.6 STEAMING SKERRIES & VAPOROUS GROTTO ITEMS
    // ==========================================
    // BlockItems (6)
    public static final RegistrySupplier<BlockItem> STEAMING_ICE_ITEM = ITEMS.registerItem("steaming_ice",
            properties -> new BlockItem(ModBlocks.STEAMING_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STEAMING_SPRING_STONE_ITEM = ITEMS.registerItem("steaming_spring_stone",
            properties -> new BlockItem(ModBlocks.STEAMING_SPRING_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VAPOR_WEAVER_LICHEN_ITEM = ITEMS.registerItem("vapor_weaver_lichen",
            properties -> new BlockItem(ModBlocks.VAPOR_WEAVER_LICHEN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STEAM_VENT_ITEM = ITEMS.registerItem("steam_vent",
            properties -> new BlockItem(ModBlocks.STEAM_VENT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VAPOR_LIFT_MAT_ITEM = ITEMS.registerItem("vapor_lift_mat",
            properties -> new BlockItem(ModBlocks.VAPOR_LIFT_MAT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VAPOR_CONDENSER_ITEM = ITEMS.registerItem("vapor_condenser",
            properties -> new BlockItem(ModBlocks.VAPOR_CONDENSER.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 6 Items (3 + spawn egg hook)
    public static final RegistrySupplier<Item> VAPOR_CONDENSER_SPORE = ITEMS.registerItem("vapor_condenser_spore", Item::new);
    public static final RegistrySupplier<Item> VAPOR_SHROUD_CLOAK = ITEMS.registerItem("vapor_shroud_cloak",
            ddraig.net.entropica.item.biome6.VaporShroudCloakItem::new);
    public static final RegistrySupplier<Item> POROUS_BASALT_SHELL = ITEMS.registerItem("porous_basalt_shell", Item::new);
    public static final RegistrySupplier<Item> VAPOR_BELLOWS_CRAB_SPAWN_EGG = ITEMS.registerItem("vapor_bellows_crab_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.VAPOR_BELLOWS_CRAB, properties));

    // ==========================================
    // BIOME 7: 2.7 STATIC ICE-PLAINS ITEMS
    // ==========================================
    // BlockItems (5)
    public static final RegistrySupplier<BlockItem> FULGURITE_ICE_ITEM = ITEMS.registerItem("fulgurite_ice",
            properties -> new BlockItem(ModBlocks.FULGURITE_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> FULGURITE_PINE_LOG_ITEM = ITEMS.registerItem("fulgurite_pine_log",
            properties -> new BlockItem(ModBlocks.FULGURITE_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> FULGURITE_PINE_LEAVES_ITEM = ITEMS.registerItem("fulgurite_pine_leaves",
            properties -> new BlockItem(ModBlocks.FULGURITE_PINE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STATIC_CONDUCTIVE_MAT_ITEM = ITEMS.registerItem("static_conductive_mat",
            properties -> new BlockItem(ModBlocks.STATIC_CONDUCTIVE_MAT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BIOMASS_CAPACITOR_ITEM = ITEMS.registerItem("biomass_capacitor",
            properties -> new BlockItem(ModBlocks.BIOMASS_CAPACITOR.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 7 Items (4)
    public static final RegistrySupplier<Item> STATIC_FROST_POWDER = ITEMS.registerItem("static_frost_powder", Item::new);
    public static final RegistrySupplier<Item> CHARGED_STATIC_NEEDLE = ITEMS.registerItem("charged_static_needle", Item::new);
    public static final RegistrySupplier<Item> STATIC_QUILL = ITEMS.registerItem("static_quill", Item::new);
    public static final RegistrySupplier<Item> GROUNDING_COIL = ITEMS.registerItem("grounding_coil",
            properties -> new ddraig.net.entropica.item.GroundingCoilItem(properties.stacksTo(1)));
    public static final RegistrySupplier<Item> CRYO_STATIC_HEDGEHOG_SPAWN_EGG = ITEMS.registerItem("cryo_static_hedgehog_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.CRYO_STATIC_HEDGEHOG, properties));

    // ==========================================
    // BIOME 8: 2.8 BARROW-MOUND TUNDRA ITEMS
    // ==========================================
    // BlockItems (10)
    public static final RegistrySupplier<BlockItem> NECROTIC_SOIL_ITEM = ITEMS.registerItem("necrotic_soil",
            properties -> new BlockItem(ModBlocks.NECROTIC_SOIL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_STONE_BRICKS_ITEM = ITEMS.registerItem("barrow_stone_bricks",
            properties -> new BlockItem(ModBlocks.BARROW_STONE_BRICKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CRACKED_BARROW_BRICKS_ITEM = ITEMS.registerItem("cracked_barrow_bricks",
            properties -> new BlockItem(ModBlocks.CRACKED_BARROW_BRICKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MOSSY_BARROW_BRICKS_ITEM = ITEMS.registerItem("mossy_barrow_bricks",
            properties -> new BlockItem(ModBlocks.MOSSY_BARROW_BRICKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GRAVE_MOSS_ITEM = ITEMS.registerItem("grave_moss",
            properties -> new BlockItem(ModBlocks.GRAVE_MOSS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CRYPT_GRAVE_ROOT_ITEM = ITEMS.registerItem("crypt_grave_root",
            properties -> new BlockItem(ModBlocks.CRYPT_GRAVE_ROOT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RIME_CAP_MUSHROOM_ITEM = ITEMS.registerItem("rime_cap_mushroom",
            properties -> new BlockItem(ModBlocks.RIME_CAP_MUSHROOM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUNED_BRAZIER_ITEM = ITEMS.registerItem("runed_brazier",
            properties -> new BlockItem(ModBlocks.RUNED_BRAZIER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CRYPT_SIPHON_LANTERN_ITEM = ITEMS.registerItem("crypt_siphon_lantern",
            properties -> new BlockItem(ModBlocks.CRYPT_SIPHON_LANTERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_SENTINEL_TOTEM_ITEM = ITEMS.registerItem("barrow_sentinel_totem",
            properties -> new BlockItem(ModBlocks.BARROW_SENTINEL_TOTEM.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 8 Items (6 + 2 Spawn Eggs)
    public static final RegistrySupplier<Item> RIME_CAP_SPORES = ITEMS.registerItem("rime_cap_spores",
            ddraig.net.entropica.item.biome8.RimeCapSporesItem::new);
    public static final RegistrySupplier<Item> CRYPT_GRAVE_FIBERS = ITEMS.registerItem("crypt_grave_fibers", Item::new);
    public static final RegistrySupplier<Item> BLEACHED_BONE_MEAL = ITEMS.registerItem("bleached_bone_meal",
            ddraig.net.entropica.item.biome8.BleachedBoneMealItem::new);
    public static final RegistrySupplier<Item> GRAVE_GLOW_FEATHER = ITEMS.registerItem("grave_glow_feather", Item::new);
    public static final RegistrySupplier<Item> BARROW_SKULL_PLATE = ITEMS.registerItem("barrow_skull_plate", Item::new);
    public static final RegistrySupplier<Item> BARROW_SLATE_GREAVES = ITEMS.registerItem("barrow_slate_greaves",
            ddraig.net.entropica.item.biome8.BarrowSlateGreavesItem::new);
    public static final RegistrySupplier<Item> BARROW_HOUND_SPAWN_EGG = ITEMS.registerItem("barrow_hound_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.BARROW_HOUND, properties));
    public static final RegistrySupplier<Item> BARROW_CRYPT_GLOW_OWL_SPAWN_EGG = ITEMS.registerItem("barrow_crypt_glow_owl_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.BARROW_CRYPT_GLOW_OWL, properties));

    // ==========================================
    // BIOME 9: 2.9 NULL-FRINGE BAY ITEMS
    // ==========================================
    // BlockItems (10)
    public static final RegistrySupplier<BlockItem> VOID_SAND_ITEM = ITEMS.registerItem("void_sand",
            properties -> new BlockItem(ModBlocks.VOID_SAND.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_SAND_TURF_ITEM = ITEMS.registerItem("void_sand_turf",
            properties -> new BlockItem(ModBlocks.VOID_SAND_TURF.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_STONE_ITEM = ITEMS.registerItem("void_stone",
            properties -> new BlockItem(ModBlocks.VOID_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OBSIDIAN_BRICKS_ITEM = ITEMS.registerItem("obsidian_bricks",
            properties -> new BlockItem(ModBlocks.OBSIDIAN_BRICKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_CRYSTAL_BLOCK_ITEM = ITEMS.registerItem("void_crystal_block",
            properties -> new BlockItem(ModBlocks.VOID_CRYSTAL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_CRYSTAL_BUD_ITEM = ITEMS.registerItem("void_crystal_bud",
            properties -> new BlockItem(ModBlocks.VOID_CRYSTAL_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_CRYSTAL_CLUSTER_ITEM = ITEMS.registerItem("void_crystal_cluster",
            properties -> new BlockItem(ModBlocks.VOID_CRYSTAL_CLUSTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> NULL_FRINGE_TUSSOCK_ITEM = ITEMS.registerItem("null_fringe_tussock",
            properties -> new BlockItem(ModBlocks.NULL_FRINGE_TUSSOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPATIAL_PHASE_ANCHOR_ITEM = ITEMS.registerItem("spatial_phase_anchor",
            properties -> new BlockItem(ModBlocks.SPATIAL_PHASE_ANCHOR.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 9 Items (7)
    public static final RegistrySupplier<Item> VOID_CRYSTAL_SHARD = ITEMS.registerItem("void_crystal_shard", Item::new);
    public static final RegistrySupplier<Item> VOID_FIBER = ITEMS.registerItem("void_fiber", Item::new);
    public static final RegistrySupplier<Item> VOID_WEAVE_FABRIC = ITEMS.registerItem("void_weave_fabric", Item::new);
    public static final RegistrySupplier<Item> PHASE_RECALL_STONE = ITEMS.registerItem("phase_recall_stone",
            ddraig.net.entropica.item.biome9.PhaseRecallStoneItem::new);
    public static final RegistrySupplier<Item> LEVIATHAN_RIFT_BELT = ITEMS.registerItem("leviathan_rift_belt",
            ddraig.net.entropica.item.biome9.LeviathanRiftBeltItem::new);
    public static final RegistrySupplier<Item> NULL_WEAVE_MANTLE = ITEMS.registerItem("null_weave_mantle",
            ddraig.net.entropica.item.biome9.NullWeaveMantleItem::new);
    public static final RegistrySupplier<Item> VOID_RIFT_SHADE_SPAWN_EGG = ITEMS.registerItem("void_rift_shade_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.VOID_RIFT_SHADE, properties));

    // ==========================================
    // BIOME 10: 2.10 SUN-GLAZED SANCTUARY ITEMS
    // ==========================================
    // BlockItems (7)
    public static final RegistrySupplier<BlockItem> RADIANT_SNOW_BLOCK_ITEM = ITEMS.registerItem("radiant_snow_block",
            properties -> new BlockItem(ModBlocks.RADIANT_SNOW_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RADIANT_GLAZE_ICE_ITEM = ITEMS.registerItem("radiant_glaze_ice",
            properties -> new BlockItem(ModBlocks.RADIANT_GLAZE_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLAZED_AMBER_LEAVES_ITEM = ITEMS.registerItem("glazed_amber_leaves",
            properties -> new BlockItem(ModBlocks.GLAZED_AMBER_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GOLDEN_LICHEN_ITEM = ITEMS.registerItem("golden_lichen",
            properties -> new BlockItem(ModBlocks.GOLDEN_LICHEN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VITAE_SPRING_STONE_ITEM = ITEMS.registerItem("vitae_spring_stone",
            properties -> new BlockItem(ModBlocks.VITAE_SPRING_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> QILIN_LIGHT_REFRACTOR_ITEM = ITEMS.registerItem("qilin_light_refractor",
            properties -> new BlockItem(ModBlocks.QILIN_LIGHT_REFRACTOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SUN_GLAZED_LANTERN_ITEM = ITEMS.registerItem("sun_glazed_lantern",
            properties -> new BlockItem(ModBlocks.SUN_GLAZED_LANTERN.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 10 Items (7)
    public static final RegistrySupplier<Item> RADIANT_SNOWBALL = ITEMS.registerItem("radiant_snowball",
            ddraig.net.entropica.item.biome10.RadiantSnowballItem::new);
    public static final RegistrySupplier<Item> JADE_QILIN_SCALE = ITEMS.registerItem("jade_qilin_scale", Item::new);
    public static final RegistrySupplier<Item> LIQUID_VITAE_RESIN = ITEMS.registerItem("liquid_vitae_resin",
            ddraig.net.entropica.item.biome10.LiquidVitaeResinItem::new);
    public static final RegistrySupplier<Item> VITAE_FERTILIZER = ITEMS.registerItem("vitae_fertilizer",
            ddraig.net.entropica.item.biome10.VitaeFertilizerItem::new);
    public static final RegistrySupplier<Item> QILIN_PRISM_CIRCLET = ITEMS.registerItem("qilin_prism_circlet",
            ddraig.net.entropica.item.biome10.QilinPrismCircletItem::new);
    public static final RegistrySupplier<Item> SUN_GLAZED_TALISMAN = ITEMS.registerItem("sun_glazed_talisman",
            ddraig.net.entropica.item.biome10.SunGlazedTalismanItem::new);
    public static final RegistrySupplier<Item> CRYSTALLINE_QILIN_SPAWN_EGG = ITEMS.registerItem("crystalline_qilin_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.CRYSTALLINE_QILIN, properties));

    // ==========================================
    // BIOME 11: 2.11 STORM-SWEPT ICEBERGS ITEMS
    // ==========================================
    // BlockItems (5)
    public static final RegistrySupplier<BlockItem> FULGURITE_BLOCK_ITEM = ITEMS.registerItem("fulgurite_block",
            properties -> new BlockItem(ModBlocks.FULGURITE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ICE_ITEM = ITEMS.registerItem("zephyr_ice",
            properties -> new ddraig.net.entropica.item.biome11.ZephyrIceBlockItem(ModBlocks.ZEPHYR_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_GLASS_GRASS_ITEM = ITEMS.registerItem("zephyr_glass_grass",
            properties -> new BlockItem(ModBlocks.ZEPHYR_GLASS_GRASS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_UPDRAFT_GRATE_ITEM = ITEMS.registerItem("zephyr_updraft_grate",
            properties -> new BlockItem(ModBlocks.ZEPHYR_UPDRAFT_GRATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SIMURGH_WIND_TURBINE_ITEM = ITEMS.registerItem("simurgh_wind_turbine",
            properties -> new BlockItem(ModBlocks.SIMURGH_WIND_TURBINE.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 11 Items (4)
    public static final RegistrySupplier<Item> ZEPHYR_GLASS_FIBER = ITEMS.registerItem("zephyr_glass_fiber", Item::new);
    public static final RegistrySupplier<Item> STORM_KITE_GLIDER = ITEMS.registerItem("storm_kite_glider",
            ddraig.net.entropica.item.biome11.StormKiteGliderItem::new);
    public static final RegistrySupplier<Item> CRYO_TEMPEST_HORN = ITEMS.registerItem("cryo_tempest_horn",
            ddraig.net.entropica.item.biome11.CryoTempestHornItem::new);
    public static final RegistrySupplier<Item> TEMPEST_BOTTLE = ITEMS.registerItem("tempest_bottle",
            ddraig.net.entropica.item.biome11.TempestBottleItem::new);

    // ==========================================
    // FAUNA BESTIARY EXPANSION ITEMS & SPAWN EGGS
    // ==========================================
    // Fauna 39: Sandstone Golem (Desert Elemental)
    public static final RegistrySupplier<Item> HARD_SANDSTONE_SHARD = ITEMS.registerItem("hard_sandstone_shard", Item::new);
    public static final RegistrySupplier<Item> SANDSTONE_GOLEM_SPAWN_EGG = ITEMS.registerItem("sandstone_golem_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SANDSTONE_GOLEM, properties));

    // Fauna 37: Peat-Mud Kelpie (Swamp Kelpie)
    public static final RegistrySupplier<Item> KELPIE_WATER_PELT = ITEMS.registerItem("kelpie_water_pelt", Item::new);
    public static final RegistrySupplier<Item> PEAT_MUD_KELPIE_SPAWN_EGG = ITEMS.registerItem("peat_mud_kelpie_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.PEAT_MUD_KELPIE, properties));

    // Fauna 40: Silt-Sphinx (Canyon Guardian)
    public static final RegistrySupplier<Item> SPHINX_SAND_STONE = ITEMS.registerItem("sphinx_sand_stone", Item::new);
    public static final RegistrySupplier<Item> SILT_SPHINX_SPAWN_EGG = ITEMS.registerItem("silt_sphinx_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SILT_SPHINX, properties));

    // Fauna 41: Zephyr-Simurgh (Wind Lord)
    public static final RegistrySupplier<Item> SIMURGH_FEATHER = ITEMS.registerItem("simurgh_feather", Item::new);
    public static final RegistrySupplier<Item> ZEPHYR_SIMURGH_SPAWN_EGG = ITEMS.registerItem("zephyr_simurgh_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.ZEPHYR_SIMURGH, properties));

    // Fauna 43: Mirage Fata-Sprite (Desert Sylph)
    public static final RegistrySupplier<Item> SHIMMERING_MIRAGE_AURA = ITEMS.registerItem("shimmering_mirage_aura", Item::new);
    public static final RegistrySupplier<Item> MIRAGE_FATA_SPRITE_SPAWN_EGG = ITEMS.registerItem("mirage_fata_sprite_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.MIRAGE_FATA_SPRITE, properties));

    // Fauna 44: Magma Cherufe (Lava Lizard)
    public static final RegistrySupplier<Item> CHERUFE_BASALT_CRUST = ITEMS.registerItem("cherufe_basalt_crust",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> MAGMA_CHERUFE_SPAWN_EGG = ITEMS.registerItem("magma_cherufe_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.MAGMA_CHERUFE, properties));

    // Fauna 45: Soulfire Phenex (Goetic Flyer)
    public static final RegistrySupplier<Item> PHENEX_EMBER_FEATHER = ITEMS.registerItem("phenex_ember_feather",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> SOULFIRE_PHENEX_SPAWN_EGG = ITEMS.registerItem("soulfire_phenex_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SOULFIRE_PHENEX, properties));

    // Fauna 46: Void Arachne (Nether Spinner)
    public static final RegistrySupplier<Item> VOID_WEB_SPINDLE = ITEMS.registerItem("void_web_spindle",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> VOID_ARACHNE_SPAWN_EGG = ITEMS.registerItem("void_arachne_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.VOID_ARACHNE, properties));

    // Fauna 47: Ash Barrow-Gnome (Underground Digger)
    public static final RegistrySupplier<Item> BARROW_RUNE_STONE = ITEMS.registerItem("barrow_rune_stone",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> ASH_BARROW_GNOME_SPAWN_EGG = ITEMS.registerItem("ash_barrow_gnome_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.ASH_BARROW_GNOME, properties));

    // Fauna 48: Orthrus Magma-Beast (Two-Headed Hound)
    public static final RegistrySupplier<Item> MAGMA_ORTHRUS_PELT = ITEMS.registerItem("magma_orthrus_pelt",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> ORTHRUS_MAGMA_BEAST_SPAWN_EGG = ITEMS.registerItem("orthrus_magma_beast_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.ORTHRUS_MAGMA_BEAST, properties));

    // Fauna 49: Ash-Cinder Wisp (Will-o'-Wisp)
    public static final RegistrySupplier<Item> CINDER_WISP_CORE = ITEMS.registerItem("cinder_wisp_core",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> ASH_CINDER_WISP_SPAWN_EGG = ITEMS.registerItem("ash_cinder_wisp_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.ASH_CINDER_WISP, properties));

    // Fauna 50: Soul-Sand Hydra (Multi-Headed Serpentine)
    public static final RegistrySupplier<Item> HYDRA_SOUL_GLAND = ITEMS.registerItem("hydra_soul_gland",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> SOUL_SAND_HYDRA_SPAWN_EGG = ITEMS.registerItem("soul_sand_hydra_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SOUL_SAND_HYDRA, properties));

    // Fauna 51: Void Shadow-Gargoyle (Rift Sentinel)
    public static final RegistrySupplier<Item> OBSIDIAN_GARGOYLE_WING = ITEMS.registerItem("obsidian_gargoyle_wing",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> VOID_SHADOW_GARGOYLE_SPAWN_EGG = ITEMS.registerItem("void_shadow_gargoyle_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.VOID_SHADOW_GARGOYLE, properties));

    // Fauna 52: Barrow Wight Golem (Crypt Sentinel)
    public static final RegistrySupplier<Item> RUNIC_CRYPT_STONE = ITEMS.registerItem("runic_crypt_stone",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> BARROW_WIGHT_GOLEM_SPAWN_EGG = ITEMS.registerItem("barrow_wight_golem_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.BARROW_WIGHT_GOLEM, properties));

    // Fauna 53: Obsidian Scorpioid (Lava Beast)
    public static final RegistrySupplier<Item> SCORPIOID_TAIL_SPIKE = ITEMS.registerItem("scorpioid_tail_spike",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> OBSIDIAN_SCORPIOID_SPAWN_EGG = ITEMS.registerItem("obsidian_scorpioid_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.OBSIDIAN_SCORPIOID, properties));

    // Fauna 54: Brimstone Wyvern (Lava Drake)
    public static final RegistrySupplier<Item> WYVERN_SCALE = ITEMS.registerItem("wyvern_scale",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> BRIMSTONE_WYVERN_SPAWN_EGG = ITEMS.registerItem("brimstone_wyvern_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.BRIMSTONE_WYVERN, properties));

    // Fauna 55: Obsidian Golem (Nether Sentinel)
    public static final RegistrySupplier<Item> OBSIDIAN_CORE = ITEMS.registerItem("obsidian_core",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> OBSIDIAN_GOLEM_SPAWN_EGG = ITEMS.registerItem("obsidian_golem_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.OBSIDIAN_GOLEM, properties));

    // Fauna 57: Soulfire Djinn (Desert Efreet)
    public static final RegistrySupplier<Item> BRASS_DJINN_COLLAR = ITEMS.registerItem("brass_djinn_collar",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> SOULFIRE_DJINN_SPAWN_EGG = ITEMS.registerItem("soulfire_djinn_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SOULFIRE_DJINN, properties));

    // Fauna 58: Brimstone Chimera (Lava Beast)
    public static final RegistrySupplier<Item> CHIMERA_VENOM_GLAND = ITEMS.registerItem("chimera_venom_gland",
            properties -> new Item(properties.fireResistant()));
    public static final RegistrySupplier<Item> BRIMSTONE_CHIMERA_SPAWN_EGG = ITEMS.registerItem("brimstone_chimera_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.BRIMSTONE_CHIMERA, properties));

    // Fauna 59: Obsidian Wendigo (Forest Fiend)
    public static final RegistrySupplier<Item> WENDIGO_SKULL_PLATE = ITEMS.registerItem("wendigo_skull_plate", Item::new);
    public static final RegistrySupplier<Item> OBSIDIAN_WENDIGO_SPAWN_EGG = ITEMS.registerItem("obsidian_wendigo_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.OBSIDIAN_WENDIGO, properties));

    // ==========================================
    // BIOME 12: 2.12 SPORE-GLAZED PACK ITEMS
    // ==========================================
    // BlockItems (13)
    public static final RegistrySupplier<BlockItem> FROZEN_SPORE_MOSS_ITEM = ITEMS.registerItem("frozen_spore_moss",
            properties -> new BlockItem(ModBlocks.FROZEN_SPORE_MOSS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> FROZEN_SPORE_MOSS_CARPET_ITEM = ITEMS.registerItem("frozen_spore_moss_carpet",
            properties -> new BlockItem(ModBlocks.FROZEN_SPORE_MOSS_CARPET.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPORE_GLAZED_ICE_ITEM = ITEMS.registerItem("spore_glazed_ice",
            properties -> new BlockItem(ModBlocks.SPORE_GLAZED_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPORE_WOOD_LOG_ITEM = ITEMS.registerItem("spore_wood_log",
            properties -> new BlockItem(ModBlocks.SPORE_WOOD_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPORE_WOOD_ITEM = ITEMS.registerItem("spore_wood",
            properties -> new BlockItem(ModBlocks.SPORE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPORE_WOOD_PLANKS_ITEM = ITEMS.registerItem("spore_wood_planks",
            properties -> new BlockItem(ModBlocks.SPORE_WOOD_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPORE_WOOD_STAIRS_ITEM = ITEMS.registerItem("spore_wood_stairs",
            properties -> new BlockItem(ModBlocks.SPORE_WOOD_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPORE_WOOD_SLAB_ITEM = ITEMS.registerItem("spore_wood_slab",
            properties -> new BlockItem(ModBlocks.SPORE_WOOD_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPORE_WOOD_FENCE_ITEM = ITEMS.registerItem("spore_wood_fence",
            properties -> new BlockItem(ModBlocks.SPORE_WOOD_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> FROZEN_SPORE_LEAVES_ITEM = ITEMS.registerItem("frozen_spore_leaves",
            properties -> new BlockItem(ModBlocks.FROZEN_SPORE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLAZE_CAP_MUSHROOM_BLOCK_ITEM = ITEMS.registerItem("glaze_cap_mushroom_block",
            properties -> new BlockItem(ModBlocks.GLAZE_CAP_MUSHROOM_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPORE_BELLOWS_ITEM = ITEMS.registerItem("spore_bellows",
            properties -> new BlockItem(ModBlocks.SPORE_BELLOWS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CRYO_SPORE_CENSER_ITEM = ITEMS.registerItem("cryo_spore_censer",
            properties -> new BlockItem(ModBlocks.CRYO_SPORE_CENSER.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 12 Items (5)
    public static final RegistrySupplier<Item> MYCELIAL_SPORE_CAP = ITEMS.registerItem("mycelial_spore_cap", Item::new);
    public static final RegistrySupplier<Item> SPORE_FILTER_MASK = ITEMS.registerItem("spore_filter_mask",
            ddraig.net.entropica.item.biome12.SporeFilterMaskItem::new);
    public static final RegistrySupplier<Item> CRYO_SPORE_POULTICE = ITEMS.registerItem("cryo_spore_poultice",
            ddraig.net.entropica.item.biome12.CryoSporePoulticeItem::new);
    public static final RegistrySupplier<Item> GLAZED_SPORE_BOMB = ITEMS.registerItem("glazed_spore_bomb",
            ddraig.net.entropica.item.biome12.GlazedSporeBombItem::new);
    public static final RegistrySupplier<Item> MYCELIAL_SPORE_WEAVER_SPAWN_EGG = ITEMS.registerItem("mycelial_spore_weaver_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.MYCELIAL_SPORE_WEAVER, properties));

    // ==========================================
    // BIOME 13: 2.13 MIRAGE GLACIER ITEMS
    // ==========================================
    // BlockItems (6)
    public static final RegistrySupplier<BlockItem> GLASS_SAND_ITEM = ITEMS.registerItem("glass_sand",
            properties -> new BlockItem(ModBlocks.GLASS_SAND.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLASS_SANDSTONE_ITEM = ITEMS.registerItem("glass_sandstone",
            properties -> new BlockItem(ModBlocks.GLASS_SANDSTONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLASS_SANDSTONE_STAIRS_ITEM = ITEMS.registerItem("glass_sandstone_stairs",
            properties -> new BlockItem(ModBlocks.GLASS_SANDSTONE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLASS_SANDSTONE_SLAB_ITEM = ITEMS.registerItem("glass_sandstone_slab",
            properties -> new BlockItem(ModBlocks.GLASS_SANDSTONE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MIRAGE_ICE_ITEM = ITEMS.registerItem("mirage_ice",
            properties -> new BlockItem(ModBlocks.MIRAGE_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MIRAGE_PRISM_LANTERN_ITEM = ITEMS.registerItem("mirage_prism_lantern",
            properties -> new BlockItem(ModBlocks.MIRAGE_PRISM_LANTERN.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 13 Items (4)
    public static final RegistrySupplier<Item> SILICA_GLASS_PLATE = ITEMS.registerItem("silica_glass_plate", Item::new);
    public static final RegistrySupplier<Item> MIRAGE_VEIL_GOGGLES = ITEMS.registerItem("mirage_veil_goggles",
            ddraig.net.entropica.item.biome13.MirageVeilGogglesItem::new);
    public static final RegistrySupplier<Item> MIRAGE_DECOY_PRISM = ITEMS.registerItem("mirage_decoy_prism",
            ddraig.net.entropica.item.biome13.MirageDecoyPrismItem::new);
    public static final RegistrySupplier<Item> SILICA_GLASS_SCARAB_SPAWN_EGG = ITEMS.registerItem("silica_glass_scarab_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SILICA_GLASS_SCARAB, properties));

    // ==========================================
    // BIOME 14: 2.14 OASIS FLOES ITEMS
    // ==========================================
    // BlockItems (5)
    public static final RegistrySupplier<BlockItem> FROST_WILLOW_LEAVES_ITEM = ITEMS.registerItem("frost_willow_leaves",
            properties -> new BlockItem(ModBlocks.FROST_WILLOW_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> FROST_WILLOW_VINES_ITEM = ITEMS.registerItem("frost_willow_vines",
            properties -> new BlockItem(ModBlocks.FROST_WILLOW_VINES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_RESIN_BLOCK_ITEM = ITEMS.registerItem("amber_resin_block",
            properties -> new BlockItem(ModBlocks.AMBER_RESIN_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_TORCH_ITEM = ITEMS.registerItem("amber_torch",
            properties -> new net.minecraft.world.item.StandingAndWallBlockItem(
                    ModBlocks.AMBER_TORCH.get(),
                    ModBlocks.WALL_AMBER_TORCH.get(),
                    net.minecraft.core.Direction.DOWN,
                    properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_DEW_BASIN_ITEM = ITEMS.registerItem("oasis_dew_basin",
            properties -> new BlockItem(ModBlocks.OASIS_DEW_BASIN.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 14 Items (4 new + upgraded AMBER_NECTAR_BOTTLE)
    public static final RegistrySupplier<Item> AMBER_ADHESIVE = ITEMS.registerItem("amber_adhesive",
            ddraig.net.entropica.item.biome14.AmberAdhesiveItem::new);
    public static final RegistrySupplier<Item> WATERPROOF_SALAMANDER_SKIN = ITEMS.registerItem("waterproof_salamander_skin", Item::new);
    public static final RegistrySupplier<Item> SALAMANDER_WADER_HOOD = ITEMS.registerItem("salamander_wader_hood",
            ddraig.net.entropica.item.biome14.SalamanderWaderHoodItem::new);
    public static final RegistrySupplier<Item> MUD_LURKER_SALAMANDER_SPAWN_EGG = ITEMS.registerItem("mud_lurker_salamander_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.MUD_LURKER_SALAMANDER, properties));

    // ==========================================
    // BIOME 15: 2.15 DUST-CRUSTED BERGS ITEMS
    // ==========================================
    // BlockItems (5)
    public static final RegistrySupplier<BlockItem> DUST_CRUSTED_ICE_ITEM = ITEMS.registerItem("dust_crusted_ice",
            properties -> new BlockItem(ModBlocks.DUST_CRUSTED_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GREY_SAND_ITEM = ITEMS.registerItem("grey_sand",
            properties -> new BlockItem(ModBlocks.GREY_SAND.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> WIND_BLOWN_DUST_SCRUB_ITEM = ITEMS.registerItem("wind_blown_dust_scrub",
            properties -> new BlockItem(ModBlocks.WIND_BLOWN_DUST_SCRUB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> TOUGH_FIBER_ROPE_ITEM = ITEMS.registerItem("tough_fiber_rope",
            properties -> new BlockItem(ModBlocks.TOUGH_FIBER_ROPE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> WIND_BAFFLE_LANTERN_ITEM = ITEMS.registerItem("wind_baffle_lantern",
            properties -> new BlockItem(ModBlocks.WIND_BAFFLE_LANTERN.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 15 Items (4)
    public static final RegistrySupplier<Item> DRY_FIBERS = ITEMS.registerItem("dry_fibers", Item::new);
    public static final RegistrySupplier<Item> DUST_CORE_SHARD = ITEMS.registerItem("dust_core_shard",
            ddraig.net.entropica.item.biome15.DustCoreShardItem::new);
    public static final RegistrySupplier<Item> COPPER_SILT_SIEVE = ITEMS.registerItem("copper_silt_sieve",
            ddraig.net.entropica.item.biome15.CopperSiltSieveItem::new);
    public static final RegistrySupplier<Item> DUST_DEVIL_AMPOULE = ITEMS.registerItem("dust_devil_ampoule",
            ddraig.net.entropica.item.biome15.DustDevilAmpouleItem::new);
    public static final RegistrySupplier<Item> DUST_CORE_GOLEM_SPAWN_EGG = ITEMS.registerItem("dust_core_golem_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.DUST_CORE_GOLEM, properties));

    // ==========================================
    // BIOME 16: 2.16 BLOOD-ICE SHALLOWS ITEMS
    // ==========================================
    // BlockItems (7)
    public static final RegistrySupplier<BlockItem> SANGUINE_ICE_ITEM = ITEMS.registerItem("sanguine_ice",
            properties -> new BlockItem(ModBlocks.SANGUINE_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RED_CLAY_SAND_ITEM = ITEMS.registerItem("red_clay_sand",
            properties -> new BlockItem(ModBlocks.RED_CLAY_SAND.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_CLAY_BRICKS_ITEM = ITEMS.registerItem("sanguine_clay_bricks",
            properties -> new BlockItem(ModBlocks.SANGUINE_CLAY_BRICKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_CLAY_BRICK_STAIRS_ITEM = ITEMS.registerItem("sanguine_clay_brick_stairs",
            properties -> new BlockItem(ModBlocks.SANGUINE_CLAY_BRICK_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_CLAY_BRICK_SLAB_ITEM = ITEMS.registerItem("sanguine_clay_brick_slab",
            properties -> new BlockItem(ModBlocks.SANGUINE_CLAY_BRICK_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RED_ALGAE_ITEM = ITEMS.registerItem("red_algae",
            properties -> new ddraig.net.entropica.item.biome16.RedAlgaeItem(ModBlocks.RED_ALGAE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CRIMSON_TIDE_LANTERN_ITEM = ITEMS.registerItem("crimson_tide_lantern",
            properties -> new BlockItem(ModBlocks.CRIMSON_TIDE_LANTERN.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 16 Items (4)
    public static final RegistrySupplier<Item> SANGUINE_DRAUGHT_AMPOULE = ITEMS.registerItem("sanguine_draught_ampoule",
            ddraig.net.entropica.item.biome16.SanguineDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> SANGUINE_ICE_LANCET = ITEMS.registerItem("sanguine_ice_lancet",
            ddraig.net.entropica.item.biome16.SanguineIceLancetItem::new);
    public static final RegistrySupplier<Item> SANGUINE_HEART_GEL = ITEMS.registerItem("sanguine_heart_gel", Item::new);
    public static final RegistrySupplier<Item> SANGUINE_SEA_ANGEL_SPAWN_EGG = ITEMS.registerItem("sanguine_sea_angel_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SANGUINE_SEA_ANGEL, properties));

    // ==========================================
    // BIOME 17: 2.17 ASTRAL SKERRIES ITEMS
    // ==========================================
    // BlockItems (5)
    public static final RegistrySupplier<BlockItem> STARLIGHT_ICE_ITEM = ITEMS.registerItem("starlight_ice",
            properties -> new BlockItem(ModBlocks.STARLIGHT_ICE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STARDUST_CRYSTAL_BLOCK_ITEM = ITEMS.registerItem("stardust_crystal_block",
            properties -> new BlockItem(ModBlocks.STARDUST_CRYSTAL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STARDUST_CRYSTAL_CLUSTER_ITEM = ITEMS.registerItem("stardust_crystal_cluster",
            properties -> new BlockItem(ModBlocks.STARDUST_CRYSTAL_CLUSTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RIME_STAR_TUSSOCK_ITEM = ITEMS.registerItem("rime_star_tussock",
            properties -> new BlockItem(ModBlocks.RIME_STAR_TUSSOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CELESTIAL_ORRERY_LANTERN_ITEM = ITEMS.registerItem("celestial_orrery_lantern",
            properties -> new BlockItem(ModBlocks.CELESTIAL_ORRERY_LANTERN.get(), properties.useBlockDescriptionPrefix()));

    // Standalone Biome 17 Items & Tools (5)
    public static final RegistrySupplier<Item> STARDUST_FRAGMENT = ITEMS.registerItem("stardust_fragment", Item::new);
    public static final RegistrySupplier<Item> STARLIGHT_DRAUGHT_AMPOULE = ITEMS.registerItem("starlight_draught_ampoule",
            ddraig.net.entropica.item.biome17.StarlightDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> STARLIGHT_TUNING_CHISEL = ITEMS.registerItem("starlight_tuning_chisel",
            ddraig.net.entropica.item.biome17.StarlightTuningChiselItem::new);
    public static final RegistrySupplier<Item> ASTRAL_NAUTILUS_NACRE = ITEMS.registerItem("astral_nautilus_nacre", Item::new);
    public static final RegistrySupplier<Item> ASTRAL_NAUTILUS_ARMOR = ITEMS.registerItem("astral_nautilus_armor",
            ddraig.net.entropica.item.biome17.AstralNautilusArmorItem::new);

    // Biome 17 Star-Fishing Catches & Delicacies (12)
    public static final RegistrySupplier<Item> NEBULA_DARTER = ITEMS.registerItem("nebula_darter",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.NEBULA_DARTER));
    public static final RegistrySupplier<Item> COOKED_NEBULA_DARTER = ITEMS.registerItem("cooked_nebula_darter",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.COOKED_NEBULA_DARTER));
    public static final RegistrySupplier<Item> STARWING_FLYING_FISH = ITEMS.registerItem("starwing_flying_fish",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.STARWING_FLYING_FISH));
    public static final RegistrySupplier<Item> COOKED_STARWING_FLYING_FISH = ITEMS.registerItem("cooked_starwing_flying_fish",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.COOKED_STARWING_FLYING_FISH));
    public static final RegistrySupplier<Item> STARFALL_RAY = ITEMS.registerItem("starfall_ray",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.STARFALL_RAY));
    public static final RegistrySupplier<Item> COOKED_STARFALL_RAY = ITEMS.registerItem("cooked_starfall_ray",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.COOKED_STARFALL_RAY));
    public static final RegistrySupplier<Item> COMET_RIBBONFISH = ITEMS.registerItem("comet_ribbonfish",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.COMET_RIBBONFISH));
    public static final RegistrySupplier<Item> COOKED_COMET_RIBBONFISH = ITEMS.registerItem("cooked_comet_ribbonfish",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.COOKED_COMET_RIBBONFISH));
    public static final RegistrySupplier<Item> ZENITH_MOONFISH = ITEMS.registerItem("zenith_moonfish",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.ZENITH_MOONFISH));
    public static final RegistrySupplier<Item> COOKED_ZENITH_MOONFISH = ITEMS.registerItem("cooked_zenith_moonfish",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.COOKED_ZENITH_MOONFISH));
    public static final RegistrySupplier<Item> SUPERNOVA_PUFFER = ITEMS.registerItem("supernova_puffer",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.SUPERNOVA_PUFFER));
    public static final RegistrySupplier<Item> ASTRAL_LANTERNFISH = ITEMS.registerItem("astral_lanternfish",
            properties -> new ddraig.net.entropica.item.biome17.AstralFishItem(
                    properties, ddraig.net.entropica.item.biome17.AstralFishItem.FishProfile.ASTRAL_LANTERNFISH));

    // Biome 17 Fauna Spawn Egg
    public static final RegistrySupplier<Item> STARLIGHT_NAUTILUS_SPAWN_EGG = ITEMS.registerItem("starlight_nautilus_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.STARLIGHT_NAUTILUS, properties));

    // ==========================================
    // BIOME 18: 2.18 AURA-GLAZED PEAK ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> CLOUD_BANK_BLOCK_ITEM = ITEMS.registerItem("cloud_bank_block",
            properties -> new BlockItem(ModBlocks.CLOUD_BANK_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> AURA_DRAUGHT_AMPOULE = ITEMS.registerItem("aura_draught_ampoule",
            ddraig.net.entropica.item.biome18.AuraDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> AURA_GLAZED_PINION = ITEMS.registerItem("aura_glazed_pinion", Item::new);
    public static final RegistrySupplier<Item> ZEPHYR_ALPENSTOCK = ITEMS.registerItem("zephyr_alpenstock",
            ddraig.net.entropica.item.biome18.ZephyrAlpenstockItem::new);
    public static final RegistrySupplier<Item> CLOUD_STEP_CRAMPONS = ITEMS.registerItem("cloud_step_crampons",
            ddraig.net.entropica.item.biome18.CloudStepCramponsItem::new);
    public static final RegistrySupplier<Item> CLOUD_PLUME_JACKALOPE_SPAWN_EGG = ITEMS.registerItem("cloud_plume_jackalope_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.CLOUD_PLUME_JACKALOPE, properties));

    // ==========================================
    // BIOME 19: 3.19 SILVER-PINE TAIGA ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> SILVER_NEEDLE_CARPET_ITEM = ITEMS.registerItem("silver_needle_carpet",
            properties -> new BlockItem(ModBlocks.SILVER_NEEDLE_CARPET.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_LANTERN_ITEM = ITEMS.registerItem("silver_pine_lantern",
            properties -> new BlockItem(ModBlocks.SILVER_PINE_LANTERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_WINTERGREEN_ITEM = ITEMS.registerItem("silver_wintergreen",
            properties -> new BlockItem(ModBlocks.SILVER_WINTERGREEN.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> SILVER_NEEDLES = ITEMS.registerItem("silver_needles", Item::new);
    public static final RegistrySupplier<Item> THICK_TUNDRA_FUR = ITEMS.registerItem("thick_tundra_fur", Item::new);
    public static final RegistrySupplier<Item> BOREAL_TIMBER_HATCHET = ITEMS.registerItem("boreal_timber_hatchet",
            ddraig.net.entropica.item.biome19.BorealTimberHatchetItem::new);
    public static final RegistrySupplier<Item> BOREAL_DRAUGHT_AMPOULE = ITEMS.registerItem("boreal_draught_ampoule",
            ddraig.net.entropica.item.biome19.BorealDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> ARCTIC_LYNX_SPAWN_EGG = ITEMS.registerItem("arctic_lynx_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.ARCTIC_LYNX, properties));

    // ==========================================
    // BIOME 20: 3.20 CRAGGED SCREE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> LOOSE_SCREE_SLAB_ITEM = ITEMS.registerItem("loose_scree_slab",
            properties -> new BlockItem(ModBlocks.LOOSE_SCREE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> QUARTZ_RUBBLE_ITEM = ITEMS.registerItem("quartz_rubble",
            properties -> new BlockItem(ModBlocks.QUARTZ_RUBBLE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AEGIS_SCREE_LANTERN_ITEM = ITEMS.registerItem("aegis_scree_lantern",
            properties -> new BlockItem(ModBlocks.AEGIS_SCREE_LANTERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> QUARTZ_SAXIFRAGE_ITEM = ITEMS.registerItem("quartz_saxifrage",
            properties -> new BlockItem(ModBlocks.QUARTZ_SAXIFRAGE.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> RUNIC_AEGIS_SHELL_SHARD = ITEMS.registerItem("runic_aegis_shell_shard", Item::new);
    public static final RegistrySupplier<Item> RUNIC_SCREE_MATTOCK = ITEMS.registerItem("runic_scree_mattock",
            ddraig.net.entropica.item.biome20.RunicScreeMattockItem::new);
    public static final RegistrySupplier<Item> BASTION_DRAUGHT_AMPOULE = ITEMS.registerItem("bastion_draught_ampoule",
            ddraig.net.entropica.item.biome20.BastionDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> AEGIS_TORTOISE_SPAWN_EGG = ITEMS.registerItem("aegis_tortoise_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.AEGIS_TORTOISE, properties));

    // ==========================================
    // BIOME 21: 3.21 SHADED RIDGE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> VOID_QUARTZ_BLOCK_ITEM = ITEMS.registerItem("void_quartz_block",
            properties -> new BlockItem(ModBlocks.VOID_QUARTZ_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BUDDING_VOID_QUARTZ_ITEM = ITEMS.registerItem("budding_void_quartz",
            properties -> new BlockItem(ModBlocks.BUDDING_VOID_QUARTZ.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SMALL_VOID_QUARTZ_BUD_ITEM = ITEMS.registerItem("small_void_quartz_bud",
            properties -> new BlockItem(ModBlocks.SMALL_VOID_QUARTZ_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MEDIUM_VOID_QUARTZ_BUD_ITEM = ITEMS.registerItem("medium_void_quartz_bud",
            properties -> new BlockItem(ModBlocks.MEDIUM_VOID_QUARTZ_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LARGE_VOID_QUARTZ_BUD_ITEM = ITEMS.registerItem("large_void_quartz_bud",
            properties -> new BlockItem(ModBlocks.LARGE_VOID_QUARTZ_BUD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_QUARTZ_CLUSTER_ITEM = ITEMS.registerItem("void_quartz_cluster",
            properties -> new BlockItem(ModBlocks.VOID_QUARTZ_CLUSTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_RIDGE_LANTERN_ITEM = ITEMS.registerItem("eclipse_ridge_lantern",
            properties -> new BlockItem(ModBlocks.ECLIPSE_RIDGE_LANTERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> PENUMBRA_BELLWORT_ITEM = ITEMS.registerItem("penumbra_bellwort",
            properties -> new BlockItem(ModBlocks.PENUMBRA_BELLWORT.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> PENUMBRA_DRAUGHT_AMPOULE = ITEMS.registerItem("penumbra_draught_ampoule",
            ddraig.net.entropica.item.biome21.PenumbraDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> ECLIPSE_IBEX_HORN = ITEMS.registerItem("eclipse_ibex_horn",
            ddraig.net.entropica.item.biome21.EclipseIbexHornItem::new);
    public static final RegistrySupplier<Item> ECLIPSE_CLIMBERS_PICK = ITEMS.registerItem("eclipse_climbers_pick",
            ddraig.net.entropica.item.biome21.EclipseClimbersPickItem::new);
    public static final RegistrySupplier<Item> ECLIPSE_IBEX_SPAWN_EGG = ITEMS.registerItem("eclipse_ibex_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.ECLIPSE_IBEX, properties));

    // ==========================================
    // BIOME 22: 3.22 VAPOROUS ALPINE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> GEYSER_SINTER_ITEM = ITEMS.registerItem("geyser_sinter",
            properties -> new BlockItem(ModBlocks.GEYSER_SINTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GEYSER_SPOUT_ITEM = ITEMS.registerItem("geyser_spout",
            properties -> new BlockItem(ModBlocks.GEYSER_SPOUT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ALPINE_VAPOR_LANTERN_ITEM = ITEMS.registerItem("alpine_vapor_lantern",
            properties -> new BlockItem(ModBlocks.ALPINE_VAPOR_LANTERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ALPINE_MIST_BELL_ITEM = ITEMS.registerItem("alpine_mist_bell",
            properties -> new BlockItem(ModBlocks.ALPINE_MIST_BELL.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> VAPOR_MIST_PELT = ITEMS.registerItem("vapor_mist_pelt",
            ddraig.net.entropica.item.biome22.VaporMistPeltItem::new);
    public static final RegistrySupplier<Item> VAPOR_DRAUGHT_AMPOULE = ITEMS.registerItem("vapor_draught_ampoule",
            ddraig.net.entropica.item.biome22.VaporDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> ARCANITE_GEYSER_BELLOWS = ITEMS.registerItem("arcanite_geyser_bellows",
            properties -> new ddraig.net.entropica.item.biome22.GeyserDraftBellowsItem(
                    properties, ddraig.net.entropica.item.biome22.GeyserDraftBellowsItem.BellowsTier.ARCANITE));
    public static final RegistrySupplier<Item> RESONITE_GEYSER_BELLOWS = ITEMS.registerItem("resonite_geyser_bellows",
            properties -> new ddraig.net.entropica.item.biome22.GeyserDraftBellowsItem(
                    properties, ddraig.net.entropica.item.biome22.GeyserDraftBellowsItem.BellowsTier.RESONITE));
    public static final RegistrySupplier<Item> VISCANITE_GEYSER_BELLOWS = ITEMS.registerItem("viscanite_geyser_bellows",
            properties -> new ddraig.net.entropica.item.biome22.GeyserDraftBellowsItem(
                    properties, ddraig.net.entropica.item.biome22.GeyserDraftBellowsItem.BellowsTier.VISCANITE));
    public static final RegistrySupplier<Item> VAPOR_MIST_WOLF_SPAWN_EGG = ITEMS.registerItem("vapor_mist_wolf_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.VAPOR_MIST_WOLF, properties));

    // ==========================================
    // BIOME 23: 3.23 BOREAL HEATH ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> ROTTEN_PEAT_ITEM = ITEMS.registerItem("rotten_peat",
            properties -> new BlockItem(ModBlocks.ROTTEN_PEAT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BOREAL_HEATHER_ITEM = ITEMS.registerItem("boreal_heather",
            properties -> new BlockItem(ModBlocks.BOREAL_HEATHER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> PEAT_WARD_LANTERN_ITEM = ITEMS.registerItem("peat_ward_lantern",
            properties -> new BlockItem(ModBlocks.PEAT_WARD_LANTERN.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> MIRE_WARD_DRAUGHT_AMPOULE = ITEMS.registerItem("mire_ward_draught_ampoule",
            ddraig.net.entropica.item.biome23.MireWardDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> BOREAL_MIRE_BADGER_SPAWN_EGG = ITEMS.registerItem("boreal_mire_badger_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.BOREAL_MIRE_BADGER, properties));

    // ==========================================
    // BIOME 25: 3.25 FROST-TOMB BARROW ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> FROST_BARROW_PILLAR_ITEM = ITEMS.registerItem("frost_barrow_pillar",
            properties -> new BlockItem(ModBlocks.FROST_BARROW_PILLAR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CHISELED_FROST_BARROW_STONE_ITEM = ITEMS.registerItem("chiseled_frost_barrow_stone",
            properties -> new BlockItem(ModBlocks.CHISELED_FROST_BARROW_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> FROST_BREATH_TRAP_ITEM = ITEMS.registerItem("frost_breath_trap",
            properties -> new BlockItem(ModBlocks.FROST_BREATH_TRAP.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_BURIAL_URN_ITEM = ITEMS.registerItem("barrow_burial_urn",
            properties -> new BlockItem(ModBlocks.BARROW_BURIAL_URN.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // BIOME 26: 3.26 VOID-CRACKED ALPINE ITEMS & GEAR
    // ==========================================
    public static final RegistrySupplier<BlockItem> VOID_STONE_PILLAR_ITEM = ITEMS.registerItem("void_stone_pillar",
            properties -> new BlockItem(ModBlocks.VOID_STONE_PILLAR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CHISELED_VOID_STONE_ITEM = ITEMS.registerItem("chiseled_void_stone",
            properties -> new BlockItem(ModBlocks.CHISELED_VOID_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_GRAVITY_TRAP_ITEM = ITEMS.registerItem("void_gravity_trap",
            properties -> new BlockItem(ModBlocks.VOID_GRAVITY_TRAP.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> FISSURED_VOID_ROCK_ITEM = ITEMS.registerItem("fissured_void_rock",
            properties -> new BlockItem(ModBlocks.FISSURED_VOID_ROCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_WEAVER_VINE_ITEM = ITEMS.registerItem("void_weaver_vine",
            properties -> new BlockItem(ModBlocks.VOID_WEAVER_VINE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> NULL_FIELD_BRAMBLE_ITEM = ITEMS.registerItem("null_field_bramble",
            properties -> new BlockItem(ModBlocks.NULL_FIELD_BRAMBLE.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> VOID_ROOT_CORD = ITEMS.registerItem("void_root_cord", Item::new);
    public static final RegistrySupplier<Item> VOID_WARPED_WINGS = ITEMS.registerItem("void_warped_wings",
            ddraig.net.entropica.item.biome26.VoidWarpedWingsItem::new);
    public static final RegistrySupplier<Item> RIFT_BOOTS = ITEMS.registerItem("rift_boots",
            ddraig.net.entropica.item.biome26.RiftStepBootsItem::new);
    public static final RegistrySupplier<Item> NULL_DRAUGHT_AMPOULE = ITEMS.registerItem("null_draught_ampoule",
            ddraig.net.entropica.item.biome26.NullDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> VOID_ROOT_MAW_LIZARD_SPAWN_EGG = ITEMS.registerItem("void_root_maw_lizard_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.VOID_ROOT_MAW_LIZARD, properties));

    // ==========================================
    // BIOME 27: 3.27 LUMINOUS CRAGS ITEMS & GEAR
    // ==========================================
    public static final RegistrySupplier<BlockItem> AUREATE_CALCITE_ITEM = ITEMS.registerItem("aureate_calcite",
            properties -> new BlockItem(ModBlocks.AUREATE_CALCITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_CALCITE_SLAB_ITEM = ITEMS.registerItem("aureate_calcite_slab",
            properties -> new BlockItem(ModBlocks.AUREATE_CALCITE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GOLD_VEINED_AEGIS_CRYSTAL_ITEM = ITEMS.registerItem("gold_veined_aegis_crystal",
            properties -> new BlockItem(ModBlocks.GOLD_VEINED_AEGIS_CRYSTAL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GOLD_VEINED_AEGIS_CLUSTER_ITEM = ITEMS.registerItem("gold_veined_aegis_cluster",
            properties -> new BlockItem(ModBlocks.GOLD_VEINED_AEGIS_CLUSTER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> KINTSUGI_SAPPHIRE_ORE_ITEM = ITEMS.registerItem("kintsugi_sapphire_ore",
            properties -> new BlockItem(ModBlocks.KINTSUGI_SAPPHIRE_ORE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> KINTSUGI_SAPPHIRE_BLOCK_ITEM = ITEMS.registerItem("kintsugi_sapphire_block",
            properties -> new BlockItem(ModBlocks.KINTSUGI_SAPPHIRE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LUMINOUS_CRAG_LANTERN_ITEM = ITEMS.registerItem("luminous_crag_lantern",
            properties -> new BlockItem(ModBlocks.LUMINOUS_CRAG_LANTERN.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> KINTSUGI_SAPPHIRE = ITEMS.registerItem("kintsugi_sapphire", Item::new);
    public static final RegistrySupplier<Item> GILDED_AEGIS_PLATE = ITEMS.registerItem("gilded_aegis_plate", Item::new);
    public static final RegistrySupplier<Item> HEART_ROOT_DRAUGHT_AMPOULE = ITEMS.registerItem("heart_root_draught_ampoule",
            ddraig.net.entropica.item.biome27.HeartRootDraughtAmpouleItem::new);

    public static final RegistrySupplier<Item> KINTSUGI_SAPPHIRE_SWORD = ITEMS.registerItem("kintsugi_sapphire_sword",
            properties -> new ddraig.net.entropica.item.biome27.KintsugiSapphireToolItem(
                    properties.sword(ddraig.net.entropica.item.biome27.KintsugiSapphireToolItem.MATERIAL, 3.0F, -2.4F)));
    public static final RegistrySupplier<Item> KINTSUGI_SAPPHIRE_PICKAXE = ITEMS.registerItem("kintsugi_sapphire_pickaxe",
            properties -> new ddraig.net.entropica.item.biome27.KintsugiSapphireToolItem(
                    properties.pickaxe(ddraig.net.entropica.item.biome27.KintsugiSapphireToolItem.MATERIAL, 1.0F, -2.8F)));
    public static final RegistrySupplier<Item> KINTSUGI_SAPPHIRE_AXE = ITEMS.registerItem("kintsugi_sapphire_axe",
            properties -> new ddraig.net.entropica.item.biome27.KintsugiSapphireToolItem(
                    properties.axe(ddraig.net.entropica.item.biome27.KintsugiSapphireToolItem.MATERIAL, 5.0F, -3.0F)));
    public static final RegistrySupplier<Item> KINTSUGI_SAPPHIRE_SHOVEL = ITEMS.registerItem("kintsugi_sapphire_shovel",
            properties -> new ddraig.net.entropica.item.biome27.KintsugiSapphireToolItem(
                    properties.shovel(ddraig.net.entropica.item.biome27.KintsugiSapphireToolItem.MATERIAL, 1.5F, -3.0F)));
    public static final RegistrySupplier<Item> KINTSUGI_SAPPHIRE_HOE = ITEMS.registerItem("kintsugi_sapphire_hoe",
            properties -> new ddraig.net.entropica.item.biome27.KintsugiSapphireToolItem(
                    properties.hoe(ddraig.net.entropica.item.biome27.KintsugiSapphireToolItem.MATERIAL, -3.0F, 0.0F)));

    public static final RegistrySupplier<Item> SUN_WARDED_BUCKLER = ITEMS.registerItem("sun_warded_buckler",
            ddraig.net.entropica.item.biome27.SunWardedBucklerItem::new);

    // ==========================================
    // BIOME 28: 3.28 STORM-SWEPT RIDGES ITEMS & GEAR
    // ==========================================
    public static final RegistrySupplier<BlockItem> WIND_SHEARED_FULGURITE_ITEM = ITEMS.registerItem("wind_sheared_fulgurite",
            properties -> new BlockItem(ModBlocks.WIND_SHEARED_FULGURITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CHARGED_FULGURITE_ITEM = ITEMS.registerItem("charged_fulgurite",
            properties -> new BlockItem(ModBlocks.CHARGED_FULGURITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STORM_RIDGE_LANTERN_ITEM = ITEMS.registerItem("storm_ridge_lantern",
            properties -> new BlockItem(ModBlocks.STORM_RIDGE_LANTERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> FULGURITE_BRAMBLE_ITEM = ITEMS.registerItem("fulgurite_bramble",
            properties -> new BlockItem(ModBlocks.FULGURITE_BRAMBLE.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> FULGURITE_SHARD = ITEMS.registerItem("fulgurite_shard", Item::new);
    public static final RegistrySupplier<Item> TEMPEST_WARD_DRAUGHT_AMPOULE = ITEMS.registerItem("tempest_ward_draught_ampoule",
            ddraig.net.entropica.item.biome28.TempestWardDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> GALE_ANCHOR_CRAMPONS = ITEMS.registerItem("gale_anchor_crampons",
            ddraig.net.entropica.item.biome28.GaleAnchorCramponsItem::new);
    public static final RegistrySupplier<Item> FULGURITE_STORM_MACE = ITEMS.registerItem("fulgurite_storm_mace",
            ddraig.net.entropica.item.biome28.FulguriteStormMaceItem::new);

    // ==========================================
    // BIOME 29: 3.29 SPORE-WOOD ALPINE ITEMS & GEAR
    // ==========================================
    public static final RegistrySupplier<BlockItem> MYCELIAL_TAIGA_LOAM_ITEM = ITEMS.registerItem("mycelial_taiga_loam",
            properties -> new BlockItem(ModBlocks.MYCELIAL_TAIGA_LOAM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GOLDEN_SPORE_POLYPORE_ITEM = ITEMS.registerItem("golden_spore_polypore",
            properties -> new BlockItem(ModBlocks.GOLDEN_SPORE_POLYPORE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GOLDEN_SPORE_POLYPORE_SLAB_ITEM = ITEMS.registerItem("golden_spore_polypore_slab",
            properties -> new BlockItem(ModBlocks.GOLDEN_SPORE_POLYPORE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPORE_WARDEN_LANTERN_ITEM = ITEMS.registerItem("spore_warden_lantern",
            properties -> new BlockItem(ModBlocks.SPORE_WARDEN_LANTERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> YELLOW_SPORE_POD_ITEM = ITEMS.registerItem("yellow_spore_pod",
            properties -> new BlockItem(ModBlocks.YELLOW_SPORE_POD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GOLDEN_PINE_BEARD_ITEM = ITEMS.registerItem("golden_pine_beard",
            properties -> new BlockItem(ModBlocks.GOLDEN_PINE_BEARD.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> GOLDEN_SPORE_SAC = ITEMS.registerItem("golden_spore_sac", Item::new);
    public static final RegistrySupplier<Item> SPORE_PINE_DRAUGHT_AMPOULE = ITEMS.registerItem("spore_pine_draught_ampoule",
            ddraig.net.entropica.item.biome29.SporePineDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> SPORE_STALKER_MOCCASINS = ITEMS.registerItem("spore_stalker_moccasins",
            ddraig.net.entropica.item.biome29.SporeStalkerMoccasinsItem::new);
    public static final RegistrySupplier<Item> MYCELIAL_SPORE_CROOK = ITEMS.registerItem("mycelial_spore_crook",
            ddraig.net.entropica.item.biome29.MycelialSporeCrookItem::new);

    // ==========================================
    // BIOME 30: 3.30 MIRAGE PEAKS ITEMS & GEAR (0 AEGIS, 0 SEDGE)
    // ==========================================
    public static final RegistrySupplier<BlockItem> VITREOUS_STONE_ITEM = ITEMS.registerItem("vitreous_stone",
            properties -> new BlockItem(ModBlocks.VITREOUS_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MIRAGE_STRATA_STONE_ITEM = ITEMS.registerItem("mirage_strata_stone",
            properties -> new BlockItem(ModBlocks.MIRAGE_STRATA_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MIRAGE_STRATA_SLAB_ITEM = ITEMS.registerItem("mirage_strata_slab",
            properties -> new BlockItem(ModBlocks.MIRAGE_STRATA_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SHIMMERING_MIRAGE_BLOSSOM_ITEM = ITEMS.registerItem("shimmering_mirage_blossom",
            properties -> new BlockItem(ModBlocks.SHIMMERING_MIRAGE_BLOSSOM.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> VITREOUS_GLASS_SHARD = ITEMS.registerItem("vitreous_glass_shard", Item::new);
    public static final RegistrySupplier<Item> MIRAGE_POLLEN = ITEMS.registerItem("mirage_pollen", Item::new);
    public static final RegistrySupplier<Item> MIRAGE_CLARITY_AMPOULE = ITEMS.registerItem("mirage_clarity_ampoule",
            ddraig.net.entropica.item.biome30.MirageClarityAmpouleItem::new);
    public static final RegistrySupplier<Item> MIRAGE_STEP_BOOTS = ITEMS.registerItem("mirage_step_boots",
            ddraig.net.entropica.item.biome30.MirageStepBootsItem::new);
    public static final RegistrySupplier<Item> REFRACTIVE_SUN_SPEAR = ITEMS.registerItem("refractive_sun_spear",
            ddraig.net.entropica.item.biome30.RefractiveSunSpearItem::new);

    // ==========================================
    // ARID SPELLCRAFT: PETRIFIED WOOD ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> PETRIFIED_LOG_ITEM = ITEMS.registerItem("petrified_log", properties -> new BlockItem(ModBlocks.PETRIFIED_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> PETRIFIED_WOOD_ITEM = ITEMS.registerItem("petrified_wood", properties -> new BlockItem(ModBlocks.PETRIFIED_WOOD.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #1/18: AMBER-RESIN PINE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> AMBER_PINE_LOG_ITEM = ITEMS.registerItem("amber_pine_log", properties -> new BlockItem(ModBlocks.AMBER_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_AMBER_PINE_LOG_ITEM = ITEMS.registerItem("stripped_amber_pine_log", properties -> new BlockItem(ModBlocks.STRIPPED_AMBER_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_WOOD_ITEM = ITEMS.registerItem("amber_pine_wood", properties -> new BlockItem(ModBlocks.AMBER_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_AMBER_PINE_WOOD_ITEM = ITEMS.registerItem("stripped_amber_pine_wood", properties -> new BlockItem(ModBlocks.STRIPPED_AMBER_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_PLANKS_ITEM = ITEMS.registerItem("amber_pine_planks", properties -> new BlockItem(ModBlocks.AMBER_PINE_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_STAIRS_ITEM = ITEMS.registerItem("amber_pine_stairs", properties -> new BlockItem(ModBlocks.AMBER_PINE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_SLAB_ITEM = ITEMS.registerItem("amber_pine_slab", properties -> new BlockItem(ModBlocks.AMBER_PINE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_VERTICAL_SLAB_ITEM = ITEMS.registerItem("amber_pine_vertical_slab", properties -> new BlockItem(ModBlocks.AMBER_PINE_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_FENCE_ITEM = ITEMS.registerItem("amber_pine_fence", properties -> new BlockItem(ModBlocks.AMBER_PINE_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_FENCE_GATE_ITEM = ITEMS.registerItem("amber_pine_fence_gate", properties -> new BlockItem(ModBlocks.AMBER_PINE_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_DOOR_ITEM = ITEMS.registerItem("amber_pine_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.AMBER_PINE_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_TRAPDOOR_ITEM = ITEMS.registerItem("amber_pine_trapdoor", properties -> new BlockItem(ModBlocks.AMBER_PINE_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_BUTTON_ITEM = ITEMS.registerItem("amber_pine_button", properties -> new BlockItem(ModBlocks.AMBER_PINE_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_PRESSURE_PLATE_ITEM = ITEMS.registerItem("amber_pine_pressure_plate", properties -> new BlockItem(ModBlocks.AMBER_PINE_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_CHEST_ITEM = ITEMS.registerItem("amber_pine_chest", properties -> new BlockItem(ModBlocks.AMBER_PINE_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_BARREL_ITEM = ITEMS.registerItem("amber_pine_barrel", properties -> new BlockItem(ModBlocks.AMBER_PINE_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_LEAVES_ITEM = ITEMS.registerItem("amber_pine_leaves", properties -> new BlockItem(ModBlocks.AMBER_PINE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_PINE_SAPLING_ITEM = ITEMS.registerItem("amber_pine_sapling", properties -> new BlockItem(ModBlocks.AMBER_PINE_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #2/18: BARROW BLACK-PINE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> BARROW_PINE_LOG_ITEM = ITEMS.registerItem("barrow_pine_log", properties -> new BlockItem(ModBlocks.BARROW_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_BARROW_PINE_LOG_ITEM = ITEMS.registerItem("stripped_barrow_pine_log", properties -> new BlockItem(ModBlocks.STRIPPED_BARROW_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_WOOD_ITEM = ITEMS.registerItem("barrow_pine_wood", properties -> new BlockItem(ModBlocks.BARROW_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_BARROW_PINE_WOOD_ITEM = ITEMS.registerItem("stripped_barrow_pine_wood", properties -> new BlockItem(ModBlocks.STRIPPED_BARROW_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_PLANKS_ITEM = ITEMS.registerItem("barrow_pine_planks", properties -> new BlockItem(ModBlocks.BARROW_PINE_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_STAIRS_ITEM = ITEMS.registerItem("barrow_pine_stairs", properties -> new BlockItem(ModBlocks.BARROW_PINE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_SLAB_ITEM = ITEMS.registerItem("barrow_pine_slab", properties -> new BlockItem(ModBlocks.BARROW_PINE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_VERTICAL_SLAB_ITEM = ITEMS.registerItem("barrow_pine_vertical_slab", properties -> new BlockItem(ModBlocks.BARROW_PINE_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_FENCE_ITEM = ITEMS.registerItem("barrow_pine_fence", properties -> new BlockItem(ModBlocks.BARROW_PINE_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_FENCE_GATE_ITEM = ITEMS.registerItem("barrow_pine_fence_gate", properties -> new BlockItem(ModBlocks.BARROW_PINE_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_DOOR_ITEM = ITEMS.registerItem("barrow_pine_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.BARROW_PINE_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_TRAPDOOR_ITEM = ITEMS.registerItem("barrow_pine_trapdoor", properties -> new BlockItem(ModBlocks.BARROW_PINE_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_BUTTON_ITEM = ITEMS.registerItem("barrow_pine_button", properties -> new BlockItem(ModBlocks.BARROW_PINE_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_PRESSURE_PLATE_ITEM = ITEMS.registerItem("barrow_pine_pressure_plate", properties -> new BlockItem(ModBlocks.BARROW_PINE_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_CHEST_ITEM = ITEMS.registerItem("barrow_pine_chest", properties -> new BlockItem(ModBlocks.BARROW_PINE_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_BARREL_ITEM = ITEMS.registerItem("barrow_pine_barrel", properties -> new BlockItem(ModBlocks.BARROW_PINE_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_LEAVES_ITEM = ITEMS.registerItem("barrow_pine_leaves", properties -> new BlockItem(ModBlocks.BARROW_PINE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BARROW_PINE_SAPLING_ITEM = ITEMS.registerItem("barrow_pine_sapling", properties -> new BlockItem(ModBlocks.BARROW_PINE_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #3/18: BRISTLECONE CRAG-PINE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_LOG_ITEM = ITEMS.registerItem("bristlecone_pine_log", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_BRISTLECONE_PINE_LOG_ITEM = ITEMS.registerItem("stripped_bristlecone_pine_log", properties -> new BlockItem(ModBlocks.STRIPPED_BRISTLECONE_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_WOOD_ITEM = ITEMS.registerItem("bristlecone_pine_wood", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_BRISTLECONE_PINE_WOOD_ITEM = ITEMS.registerItem("stripped_bristlecone_pine_wood", properties -> new BlockItem(ModBlocks.STRIPPED_BRISTLECONE_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_PLANKS_ITEM = ITEMS.registerItem("bristlecone_pine_planks", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_STAIRS_ITEM = ITEMS.registerItem("bristlecone_pine_stairs", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_SLAB_ITEM = ITEMS.registerItem("bristlecone_pine_slab", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_VERTICAL_SLAB_ITEM = ITEMS.registerItem("bristlecone_pine_vertical_slab", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_FENCE_ITEM = ITEMS.registerItem("bristlecone_pine_fence", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_FENCE_GATE_ITEM = ITEMS.registerItem("bristlecone_pine_fence_gate", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_DOOR_ITEM = ITEMS.registerItem("bristlecone_pine_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.BRISTLECONE_PINE_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_TRAPDOOR_ITEM = ITEMS.registerItem("bristlecone_pine_trapdoor", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_BUTTON_ITEM = ITEMS.registerItem("bristlecone_pine_button", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_PRESSURE_PLATE_ITEM = ITEMS.registerItem("bristlecone_pine_pressure_plate", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_CHEST_ITEM = ITEMS.registerItem("bristlecone_pine_chest", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_BARREL_ITEM = ITEMS.registerItem("bristlecone_pine_barrel", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_LEAVES_ITEM = ITEMS.registerItem("bristlecone_pine_leaves", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BRISTLECONE_PINE_SAPLING_ITEM = ITEMS.registerItem("bristlecone_pine_sapling", properties -> new BlockItem(ModBlocks.BRISTLECONE_PINE_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #4/18: ASTRAL STAR-PINE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_LOG_ITEM = ITEMS.registerItem("astral_pine_log", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_ASTRAL_PINE_LOG_ITEM = ITEMS.registerItem("stripped_astral_pine_log", properties -> new BlockItem(ModBlocks.STRIPPED_ASTRAL_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_WOOD_ITEM = ITEMS.registerItem("astral_pine_wood", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_ASTRAL_PINE_WOOD_ITEM = ITEMS.registerItem("stripped_astral_pine_wood", properties -> new BlockItem(ModBlocks.STRIPPED_ASTRAL_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_PLANKS_ITEM = ITEMS.registerItem("astral_pine_planks", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_STAIRS_ITEM = ITEMS.registerItem("astral_pine_stairs", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_SLAB_ITEM = ITEMS.registerItem("astral_pine_slab", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_VERTICAL_SLAB_ITEM = ITEMS.registerItem("astral_pine_vertical_slab", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_FENCE_ITEM = ITEMS.registerItem("astral_pine_fence", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_FENCE_GATE_ITEM = ITEMS.registerItem("astral_pine_fence_gate", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_DOOR_ITEM = ITEMS.registerItem("astral_pine_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.ASTRAL_PINE_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_TRAPDOOR_ITEM = ITEMS.registerItem("astral_pine_trapdoor", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_BUTTON_ITEM = ITEMS.registerItem("astral_pine_button", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_PRESSURE_PLATE_ITEM = ITEMS.registerItem("astral_pine_pressure_plate", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_CHEST_ITEM = ITEMS.registerItem("astral_pine_chest", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_BARREL_ITEM = ITEMS.registerItem("astral_pine_barrel", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_LEAVES_ITEM = ITEMS.registerItem("astral_pine_leaves", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_PINE_SAPLING_ITEM = ITEMS.registerItem("astral_pine_sapling", properties -> new BlockItem(ModBlocks.ASTRAL_PINE_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #5/18: SANGUINE RED-PINE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_LOG_ITEM = ITEMS.registerItem("sanguine_pine_log", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_SANGUINE_PINE_LOG_ITEM = ITEMS.registerItem("stripped_sanguine_pine_log", properties -> new BlockItem(ModBlocks.STRIPPED_SANGUINE_PINE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_WOOD_ITEM = ITEMS.registerItem("sanguine_pine_wood", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_SANGUINE_PINE_WOOD_ITEM = ITEMS.registerItem("stripped_sanguine_pine_wood", properties -> new BlockItem(ModBlocks.STRIPPED_SANGUINE_PINE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_PLANKS_ITEM = ITEMS.registerItem("sanguine_pine_planks", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_STAIRS_ITEM = ITEMS.registerItem("sanguine_pine_stairs", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_SLAB_ITEM = ITEMS.registerItem("sanguine_pine_slab", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_VERTICAL_SLAB_ITEM = ITEMS.registerItem("sanguine_pine_vertical_slab", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_FENCE_ITEM = ITEMS.registerItem("sanguine_pine_fence", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_FENCE_GATE_ITEM = ITEMS.registerItem("sanguine_pine_fence_gate", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_DOOR_ITEM = ITEMS.registerItem("sanguine_pine_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.SANGUINE_PINE_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_TRAPDOOR_ITEM = ITEMS.registerItem("sanguine_pine_trapdoor", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_BUTTON_ITEM = ITEMS.registerItem("sanguine_pine_button", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_PRESSURE_PLATE_ITEM = ITEMS.registerItem("sanguine_pine_pressure_plate", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_CHEST_ITEM = ITEMS.registerItem("sanguine_pine_chest", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_BARREL_ITEM = ITEMS.registerItem("sanguine_pine_barrel", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_LEAVES_ITEM = ITEMS.registerItem("sanguine_pine_leaves", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_PINE_SAPLING_ITEM = ITEMS.registerItem("sanguine_pine_sapling", properties -> new BlockItem(ModBlocks.SANGUINE_PINE_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #6/18: VERDANT CANOPY-PARASOL ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> VERDANT_PARASOL_STEM_ITEM = ITEMS.registerItem("verdant_parasol_stem", properties -> new BlockItem(ModBlocks.VERDANT_PARASOL_STEM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VERDANT_PARASOL_HYPHAE_ITEM = ITEMS.registerItem("verdant_parasol_hyphae", properties -> new BlockItem(ModBlocks.VERDANT_PARASOL_HYPHAE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VERDANT_PARASOL_CAP_BLOCK_ITEM = ITEMS.registerItem("verdant_parasol_cap_block", properties -> new BlockItem(ModBlocks.VERDANT_PARASOL_CAP_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VERDANT_PARASOL_PORE_BLOCK_ITEM = ITEMS.registerItem("verdant_parasol_pore_block", properties -> new BlockItem(ModBlocks.VERDANT_PARASOL_PORE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VERDANT_PARASOL_GILL_BLOCK_ITEM = ITEMS.registerItem("verdant_parasol_gill_block", properties -> new BlockItem(ModBlocks.VERDANT_PARASOL_GILL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VERDANT_PARASOL_MUSHROOM_ITEM = ITEMS.registerItem("verdant_parasol_mushroom", properties -> new BlockItem(ModBlocks.VERDANT_PARASOL_MUSHROOM.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #7/18: ABYSSAL LANTERN-CAP ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> ABYSSAL_LANTERN_CAP_STEM_ITEM = ITEMS.registerItem("abyssal_lantern_cap_stem", properties -> new BlockItem(ModBlocks.ABYSSAL_LANTERN_CAP_STEM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABYSSAL_LANTERN_CAP_HYPHAE_ITEM = ITEMS.registerItem("abyssal_lantern_cap_hyphae", properties -> new BlockItem(ModBlocks.ABYSSAL_LANTERN_CAP_HYPHAE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABYSSAL_LANTERN_CAP_BLOCK_ITEM = ITEMS.registerItem("abyssal_lantern_cap_block", properties -> new BlockItem(ModBlocks.ABYSSAL_LANTERN_CAP_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABYSSAL_LANTERN_CAP_PORE_BLOCK_ITEM = ITEMS.registerItem("abyssal_lantern_cap_pore_block", properties -> new BlockItem(ModBlocks.ABYSSAL_LANTERN_CAP_PORE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABYSSAL_LANTERN_CAP_GILL_BLOCK_ITEM = ITEMS.registerItem("abyssal_lantern_cap_gill_block", properties -> new BlockItem(ModBlocks.ABYSSAL_LANTERN_CAP_GILL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABYSSAL_LANTERN_CAP_MUSHROOM_ITEM = ITEMS.registerItem("abyssal_lantern_cap_mushroom", properties -> new BlockItem(ModBlocks.ABYSSAL_LANTERN_CAP_MUSHROOM.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #8/18: OCHRE DUNE-BOLETE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> OCHRE_BOLETE_STEM_ITEM = ITEMS.registerItem("ochre_bolete_stem", properties -> new BlockItem(ModBlocks.OCHRE_BOLETE_STEM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OCHRE_BOLETE_HYPHAE_ITEM = ITEMS.registerItem("ochre_bolete_hyphae", properties -> new BlockItem(ModBlocks.OCHRE_BOLETE_HYPHAE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OCHRE_BOLETE_CAP_BLOCK_ITEM = ITEMS.registerItem("ochre_bolete_cap_block", properties -> new BlockItem(ModBlocks.OCHRE_BOLETE_CAP_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OCHRE_BOLETE_PORE_BLOCK_ITEM = ITEMS.registerItem("ochre_bolete_pore_block", properties -> new BlockItem(ModBlocks.OCHRE_BOLETE_PORE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OCHRE_BOLETE_TUBE_BLOCK_ITEM = ITEMS.registerItem("ochre_bolete_tube_block", properties -> new BlockItem(ModBlocks.OCHRE_BOLETE_TUBE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OCHRE_BOLETE_MUSHROOM_ITEM = ITEMS.registerItem("ochre_bolete_mushroom", properties -> new BlockItem(ModBlocks.OCHRE_BOLETE_MUSHROOM.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #9/18: AUREATE BLOSSOM-PEAR ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_LOG_ITEM = ITEMS.registerItem("aureate_pear_log", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_AUREATE_PEAR_LOG_ITEM = ITEMS.registerItem("stripped_aureate_pear_log", properties -> new BlockItem(ModBlocks.STRIPPED_AUREATE_PEAR_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_WOOD_ITEM = ITEMS.registerItem("aureate_pear_wood", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_AUREATE_PEAR_WOOD_ITEM = ITEMS.registerItem("stripped_aureate_pear_wood", properties -> new BlockItem(ModBlocks.STRIPPED_AUREATE_PEAR_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_PLANKS_ITEM = ITEMS.registerItem("aureate_pear_planks", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_STAIRS_ITEM = ITEMS.registerItem("aureate_pear_stairs", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_SLAB_ITEM = ITEMS.registerItem("aureate_pear_slab", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_VERTICAL_SLAB_ITEM = ITEMS.registerItem("aureate_pear_vertical_slab", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_FENCE_ITEM = ITEMS.registerItem("aureate_pear_fence", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_FENCE_GATE_ITEM = ITEMS.registerItem("aureate_pear_fence_gate", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_DOOR_ITEM = ITEMS.registerItem("aureate_pear_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.AUREATE_PEAR_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_TRAPDOOR_ITEM = ITEMS.registerItem("aureate_pear_trapdoor", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_BUTTON_ITEM = ITEMS.registerItem("aureate_pear_button", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_PRESSURE_PLATE_ITEM = ITEMS.registerItem("aureate_pear_pressure_plate", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_CHEST_ITEM = ITEMS.registerItem("aureate_pear_chest", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_BARREL_ITEM = ITEMS.registerItem("aureate_pear_barrel", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_LEAVES_ITEM = ITEMS.registerItem("aureate_pear_leaves", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AUREATE_PEAR_SAPLING_ITEM = ITEMS.registerItem("aureate_pear_sapling", properties -> new BlockItem(ModBlocks.AUREATE_PEAR_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #10/18: BLIGHT-THORN HAWTHORN ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_LOG_ITEM = ITEMS.registerItem("blight_thorn_log", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_BLIGHT_THORN_LOG_ITEM = ITEMS.registerItem("stripped_blight_thorn_log", properties -> new BlockItem(ModBlocks.STRIPPED_BLIGHT_THORN_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_WOOD_ITEM = ITEMS.registerItem("blight_thorn_wood", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_BLIGHT_THORN_WOOD_ITEM = ITEMS.registerItem("stripped_blight_thorn_wood", properties -> new BlockItem(ModBlocks.STRIPPED_BLIGHT_THORN_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_PLANKS_ITEM = ITEMS.registerItem("blight_thorn_planks", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_STAIRS_ITEM = ITEMS.registerItem("blight_thorn_stairs", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_SLAB_ITEM = ITEMS.registerItem("blight_thorn_slab", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_VERTICAL_SLAB_ITEM = ITEMS.registerItem("blight_thorn_vertical_slab", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_FENCE_ITEM = ITEMS.registerItem("blight_thorn_fence", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_FENCE_GATE_ITEM = ITEMS.registerItem("blight_thorn_fence_gate", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_DOOR_ITEM = ITEMS.registerItem("blight_thorn_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.BLIGHT_THORN_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_TRAPDOOR_ITEM = ITEMS.registerItem("blight_thorn_trapdoor", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_BUTTON_ITEM = ITEMS.registerItem("blight_thorn_button", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_PRESSURE_PLATE_ITEM = ITEMS.registerItem("blight_thorn_pressure_plate", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_CHEST_ITEM = ITEMS.registerItem("blight_thorn_chest", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_BARREL_ITEM = ITEMS.registerItem("blight_thorn_barrel", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_LEAVES_ITEM = ITEMS.registerItem("blight_thorn_leaves", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_THORN_SAPLING_ITEM = ITEMS.registerItem("blight_thorn_sapling", properties -> new BlockItem(ModBlocks.BLIGHT_THORN_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #11/18: SEPULCHER WEEPING-YEW ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_LOG_ITEM = ITEMS.registerItem("sepulcher_yew_log", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_SEPULCHER_YEW_LOG_ITEM = ITEMS.registerItem("stripped_sepulcher_yew_log", properties -> new BlockItem(ModBlocks.STRIPPED_SEPULCHER_YEW_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_WOOD_ITEM = ITEMS.registerItem("sepulcher_yew_wood", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_SEPULCHER_YEW_WOOD_ITEM = ITEMS.registerItem("stripped_sepulcher_yew_wood", properties -> new BlockItem(ModBlocks.STRIPPED_SEPULCHER_YEW_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_PLANKS_ITEM = ITEMS.registerItem("sepulcher_yew_planks", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_STAIRS_ITEM = ITEMS.registerItem("sepulcher_yew_stairs", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_SLAB_ITEM = ITEMS.registerItem("sepulcher_yew_slab", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_VERTICAL_SLAB_ITEM = ITEMS.registerItem("sepulcher_yew_vertical_slab", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_FENCE_ITEM = ITEMS.registerItem("sepulcher_yew_fence", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_FENCE_GATE_ITEM = ITEMS.registerItem("sepulcher_yew_fence_gate", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_DOOR_ITEM = ITEMS.registerItem("sepulcher_yew_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.SEPULCHER_YEW_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_TRAPDOOR_ITEM = ITEMS.registerItem("sepulcher_yew_trapdoor", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_BUTTON_ITEM = ITEMS.registerItem("sepulcher_yew_button", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_PRESSURE_PLATE_ITEM = ITEMS.registerItem("sepulcher_yew_pressure_plate", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_CHEST_ITEM = ITEMS.registerItem("sepulcher_yew_chest", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_BARREL_ITEM = ITEMS.registerItem("sepulcher_yew_barrel", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_LEAVES_ITEM = ITEMS.registerItem("sepulcher_yew_leaves", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_YEW_SAPLING_ITEM = ITEMS.registerItem("sepulcher_yew_sapling", properties -> new BlockItem(ModBlocks.SEPULCHER_YEW_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #12/18: AURORAL PRISM-MAPLE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_LOG_ITEM = ITEMS.registerItem("auroral_maple_log", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_AURORAL_MAPLE_LOG_ITEM = ITEMS.registerItem("stripped_auroral_maple_log", properties -> new BlockItem(ModBlocks.STRIPPED_AURORAL_MAPLE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_WOOD_ITEM = ITEMS.registerItem("auroral_maple_wood", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_AURORAL_MAPLE_WOOD_ITEM = ITEMS.registerItem("stripped_auroral_maple_wood", properties -> new BlockItem(ModBlocks.STRIPPED_AURORAL_MAPLE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_PLANKS_ITEM = ITEMS.registerItem("auroral_maple_planks", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_STAIRS_ITEM = ITEMS.registerItem("auroral_maple_stairs", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_SLAB_ITEM = ITEMS.registerItem("auroral_maple_slab", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_VERTICAL_SLAB_ITEM = ITEMS.registerItem("auroral_maple_vertical_slab", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_FENCE_ITEM = ITEMS.registerItem("auroral_maple_fence", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_FENCE_GATE_ITEM = ITEMS.registerItem("auroral_maple_fence_gate", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_DOOR_ITEM = ITEMS.registerItem("auroral_maple_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.AURORAL_MAPLE_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_TRAPDOOR_ITEM = ITEMS.registerItem("auroral_maple_trapdoor", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_BUTTON_ITEM = ITEMS.registerItem("auroral_maple_button", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_PRESSURE_PLATE_ITEM = ITEMS.registerItem("auroral_maple_pressure_plate", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_CHEST_ITEM = ITEMS.registerItem("auroral_maple_chest", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_BARREL_ITEM = ITEMS.registerItem("auroral_maple_barrel", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_LEAVES_ITEM = ITEMS.registerItem("auroral_maple_leaves", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURORAL_MAPLE_SAPLING_ITEM = ITEMS.registerItem("auroral_maple_sapling", properties -> new BlockItem(ModBlocks.AURORAL_MAPLE_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #13/18: ECLIPSE EBONY ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_LOG_ITEM = ITEMS.registerItem("eclipse_ebony_log", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_ECLIPSE_EBONY_LOG_ITEM = ITEMS.registerItem("stripped_eclipse_ebony_log", properties -> new BlockItem(ModBlocks.STRIPPED_ECLIPSE_EBONY_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_WOOD_ITEM = ITEMS.registerItem("eclipse_ebony_wood", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_ECLIPSE_EBONY_WOOD_ITEM = ITEMS.registerItem("stripped_eclipse_ebony_wood", properties -> new BlockItem(ModBlocks.STRIPPED_ECLIPSE_EBONY_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_PLANKS_ITEM = ITEMS.registerItem("eclipse_ebony_planks", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_STAIRS_ITEM = ITEMS.registerItem("eclipse_ebony_stairs", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_SLAB_ITEM = ITEMS.registerItem("eclipse_ebony_slab", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_VERTICAL_SLAB_ITEM = ITEMS.registerItem("eclipse_ebony_vertical_slab", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_FENCE_ITEM = ITEMS.registerItem("eclipse_ebony_fence", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_FENCE_GATE_ITEM = ITEMS.registerItem("eclipse_ebony_fence_gate", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_DOOR_ITEM = ITEMS.registerItem("eclipse_ebony_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.ECLIPSE_EBONY_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_TRAPDOOR_ITEM = ITEMS.registerItem("eclipse_ebony_trapdoor", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_BUTTON_ITEM = ITEMS.registerItem("eclipse_ebony_button", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_PRESSURE_PLATE_ITEM = ITEMS.registerItem("eclipse_ebony_pressure_plate", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_CHEST_ITEM = ITEMS.registerItem("eclipse_ebony_chest", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_BARREL_ITEM = ITEMS.registerItem("eclipse_ebony_barrel", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_LEAVES_ITEM = ITEMS.registerItem("eclipse_ebony_leaves", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECLIPSE_EBONY_SAPLING_ITEM = ITEMS.registerItem("eclipse_ebony_sapling", properties -> new BlockItem(ModBlocks.ECLIPSE_EBONY_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #14/18: ZEPHYR WHISPER-ASH ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_LOG_ITEM = ITEMS.registerItem("zephyr_ash_log", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_ZEPHYR_ASH_LOG_ITEM = ITEMS.registerItem("stripped_zephyr_ash_log", properties -> new BlockItem(ModBlocks.STRIPPED_ZEPHYR_ASH_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_WOOD_ITEM = ITEMS.registerItem("zephyr_ash_wood", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_ZEPHYR_ASH_WOOD_ITEM = ITEMS.registerItem("stripped_zephyr_ash_wood", properties -> new BlockItem(ModBlocks.STRIPPED_ZEPHYR_ASH_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_PLANKS_ITEM = ITEMS.registerItem("zephyr_ash_planks", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_STAIRS_ITEM = ITEMS.registerItem("zephyr_ash_stairs", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_SLAB_ITEM = ITEMS.registerItem("zephyr_ash_slab", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_VERTICAL_SLAB_ITEM = ITEMS.registerItem("zephyr_ash_vertical_slab", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_FENCE_ITEM = ITEMS.registerItem("zephyr_ash_fence", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_FENCE_GATE_ITEM = ITEMS.registerItem("zephyr_ash_fence_gate", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_DOOR_ITEM = ITEMS.registerItem("zephyr_ash_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.ZEPHYR_ASH_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_TRAPDOOR_ITEM = ITEMS.registerItem("zephyr_ash_trapdoor", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_BUTTON_ITEM = ITEMS.registerItem("zephyr_ash_button", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_PRESSURE_PLATE_ITEM = ITEMS.registerItem("zephyr_ash_pressure_plate", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_CHEST_ITEM = ITEMS.registerItem("zephyr_ash_chest", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_BARREL_ITEM = ITEMS.registerItem("zephyr_ash_barrel", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_LEAVES_ITEM = ITEMS.registerItem("zephyr_ash_leaves", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_ASH_SAPLING_ITEM = ITEMS.registerItem("zephyr_ash_sapling", properties -> new BlockItem(ModBlocks.ZEPHYR_ASH_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #15/18: LAGOON BANYAN ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_LOG_ITEM = ITEMS.registerItem("lagoon_banyan_log", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_LAGOON_BANYAN_LOG_ITEM = ITEMS.registerItem("stripped_lagoon_banyan_log", properties -> new BlockItem(ModBlocks.STRIPPED_LAGOON_BANYAN_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_WOOD_ITEM = ITEMS.registerItem("lagoon_banyan_wood", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_LAGOON_BANYAN_WOOD_ITEM = ITEMS.registerItem("stripped_lagoon_banyan_wood", properties -> new BlockItem(ModBlocks.STRIPPED_LAGOON_BANYAN_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_PLANKS_ITEM = ITEMS.registerItem("lagoon_banyan_planks", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_STAIRS_ITEM = ITEMS.registerItem("lagoon_banyan_stairs", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_SLAB_ITEM = ITEMS.registerItem("lagoon_banyan_slab", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_VERTICAL_SLAB_ITEM = ITEMS.registerItem("lagoon_banyan_vertical_slab", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_FENCE_ITEM = ITEMS.registerItem("lagoon_banyan_fence", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_FENCE_GATE_ITEM = ITEMS.registerItem("lagoon_banyan_fence_gate", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_DOOR_ITEM = ITEMS.registerItem("lagoon_banyan_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.LAGOON_BANYAN_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_TRAPDOOR_ITEM = ITEMS.registerItem("lagoon_banyan_trapdoor", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_BUTTON_ITEM = ITEMS.registerItem("lagoon_banyan_button", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_PRESSURE_PLATE_ITEM = ITEMS.registerItem("lagoon_banyan_pressure_plate", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_CHEST_ITEM = ITEMS.registerItem("lagoon_banyan_chest", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_BARREL_ITEM = ITEMS.registerItem("lagoon_banyan_barrel", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_LEAVES_ITEM = ITEMS.registerItem("lagoon_banyan_leaves", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_BANYAN_SAPLING_ITEM = ITEMS.registerItem("lagoon_banyan_sapling", properties -> new BlockItem(ModBlocks.LAGOON_BANYAN_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #16/18: OASIS FAN-PALM ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> OASIS_PALM_LOG_ITEM = ITEMS.registerItem("oasis_palm_log", properties -> new BlockItem(ModBlocks.OASIS_PALM_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_OASIS_PALM_LOG_ITEM = ITEMS.registerItem("stripped_oasis_palm_log", properties -> new BlockItem(ModBlocks.STRIPPED_OASIS_PALM_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_WOOD_ITEM = ITEMS.registerItem("oasis_palm_wood", properties -> new BlockItem(ModBlocks.OASIS_PALM_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_OASIS_PALM_WOOD_ITEM = ITEMS.registerItem("stripped_oasis_palm_wood", properties -> new BlockItem(ModBlocks.STRIPPED_OASIS_PALM_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_PLANKS_ITEM = ITEMS.registerItem("oasis_palm_planks", properties -> new BlockItem(ModBlocks.OASIS_PALM_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_STAIRS_ITEM = ITEMS.registerItem("oasis_palm_stairs", properties -> new BlockItem(ModBlocks.OASIS_PALM_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_SLAB_ITEM = ITEMS.registerItem("oasis_palm_slab", properties -> new BlockItem(ModBlocks.OASIS_PALM_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_VERTICAL_SLAB_ITEM = ITEMS.registerItem("oasis_palm_vertical_slab", properties -> new BlockItem(ModBlocks.OASIS_PALM_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_FENCE_ITEM = ITEMS.registerItem("oasis_palm_fence", properties -> new BlockItem(ModBlocks.OASIS_PALM_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_FENCE_GATE_ITEM = ITEMS.registerItem("oasis_palm_fence_gate", properties -> new BlockItem(ModBlocks.OASIS_PALM_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_DOOR_ITEM = ITEMS.registerItem("oasis_palm_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.OASIS_PALM_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_TRAPDOOR_ITEM = ITEMS.registerItem("oasis_palm_trapdoor", properties -> new BlockItem(ModBlocks.OASIS_PALM_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_BUTTON_ITEM = ITEMS.registerItem("oasis_palm_button", properties -> new BlockItem(ModBlocks.OASIS_PALM_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_PRESSURE_PLATE_ITEM = ITEMS.registerItem("oasis_palm_pressure_plate", properties -> new BlockItem(ModBlocks.OASIS_PALM_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_CHEST_ITEM = ITEMS.registerItem("oasis_palm_chest", properties -> new BlockItem(ModBlocks.OASIS_PALM_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_BARREL_ITEM = ITEMS.registerItem("oasis_palm_barrel", properties -> new BlockItem(ModBlocks.OASIS_PALM_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_LEAVES_ITEM = ITEMS.registerItem("oasis_palm_leaves", properties -> new BlockItem(ModBlocks.OASIS_PALM_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OASIS_PALM_SAPLING_ITEM = ITEMS.registerItem("oasis_palm_sapling", properties -> new BlockItem(ModBlocks.OASIS_PALM_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #17/18: CANYON MESQUITE ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_LOG_ITEM = ITEMS.registerItem("canyon_mesquite_log", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_CANYON_MESQUITE_LOG_ITEM = ITEMS.registerItem("stripped_canyon_mesquite_log", properties -> new BlockItem(ModBlocks.STRIPPED_CANYON_MESQUITE_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_WOOD_ITEM = ITEMS.registerItem("canyon_mesquite_wood", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_CANYON_MESQUITE_WOOD_ITEM = ITEMS.registerItem("stripped_canyon_mesquite_wood", properties -> new BlockItem(ModBlocks.STRIPPED_CANYON_MESQUITE_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_PLANKS_ITEM = ITEMS.registerItem("canyon_mesquite_planks", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_STAIRS_ITEM = ITEMS.registerItem("canyon_mesquite_stairs", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_SLAB_ITEM = ITEMS.registerItem("canyon_mesquite_slab", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_VERTICAL_SLAB_ITEM = ITEMS.registerItem("canyon_mesquite_vertical_slab", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_FENCE_ITEM = ITEMS.registerItem("canyon_mesquite_fence", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_FENCE_GATE_ITEM = ITEMS.registerItem("canyon_mesquite_fence_gate", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_DOOR_ITEM = ITEMS.registerItem("canyon_mesquite_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.CANYON_MESQUITE_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_TRAPDOOR_ITEM = ITEMS.registerItem("canyon_mesquite_trapdoor", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_BUTTON_ITEM = ITEMS.registerItem("canyon_mesquite_button", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_PRESSURE_PLATE_ITEM = ITEMS.registerItem("canyon_mesquite_pressure_plate", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_CHEST_ITEM = ITEMS.registerItem("canyon_mesquite_chest", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_BARREL_ITEM = ITEMS.registerItem("canyon_mesquite_barrel", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_LEAVES_ITEM = ITEMS.registerItem("canyon_mesquite_leaves", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANYON_MESQUITE_SAPLING_ITEM = ITEMS.registerItem("canyon_mesquite_sapling", properties -> new BlockItem(ModBlocks.CANYON_MESQUITE_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // TREE & MUSHROOM EXPANSION #18/18: SOULFIRE CHAR-ASH ITEMS (FIREPROOF NETHER WOOD)
    // ==========================================
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_LOG_ITEM = ITEMS.registerItem("soulfire_ash_log", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_LOG.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_SOULFIRE_ASH_LOG_ITEM = ITEMS.registerItem("stripped_soulfire_ash_log", properties -> new BlockItem(ModBlocks.STRIPPED_SOULFIRE_ASH_LOG.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_WOOD_ITEM = ITEMS.registerItem("soulfire_ash_wood", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_WOOD.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_SOULFIRE_ASH_WOOD_ITEM = ITEMS.registerItem("stripped_soulfire_ash_wood", properties -> new BlockItem(ModBlocks.STRIPPED_SOULFIRE_ASH_WOOD.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_PLANKS_ITEM = ITEMS.registerItem("soulfire_ash_planks", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_PLANKS.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_STAIRS_ITEM = ITEMS.registerItem("soulfire_ash_stairs", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_STAIRS.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_SLAB_ITEM = ITEMS.registerItem("soulfire_ash_slab", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_SLAB.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_VERTICAL_SLAB_ITEM = ITEMS.registerItem("soulfire_ash_vertical_slab", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_VERTICAL_SLAB.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_FENCE_ITEM = ITEMS.registerItem("soulfire_ash_fence", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_FENCE.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_FENCE_GATE_ITEM = ITEMS.registerItem("soulfire_ash_fence_gate", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_FENCE_GATE.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_DOOR_ITEM = ITEMS.registerItem("soulfire_ash_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.SOULFIRE_ASH_DOOR.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_TRAPDOOR_ITEM = ITEMS.registerItem("soulfire_ash_trapdoor", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_TRAPDOOR.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_BUTTON_ITEM = ITEMS.registerItem("soulfire_ash_button", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_BUTTON.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_PRESSURE_PLATE_ITEM = ITEMS.registerItem("soulfire_ash_pressure_plate", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_PRESSURE_PLATE.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_CHEST_ITEM = ITEMS.registerItem("soulfire_ash_chest", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_CHEST.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_BARREL_ITEM = ITEMS.registerItem("soulfire_ash_barrel", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_BARREL.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_LEAVES_ITEM = ITEMS.registerItem("soulfire_ash_leaves", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_LEAVES.get(), properties.fireResistant().useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SOULFIRE_ASH_SAPLING_ITEM = ITEMS.registerItem("soulfire_ash_sapling", properties -> new BlockItem(ModBlocks.SOULFIRE_ASH_SAPLING.get(), properties.fireResistant().useBlockDescriptionPrefix()));

    // ==========================================
    // BIOME 31: 3.31 AMBER PINE-VALE ITEMS & GEAR (PURE OASIS + TAIGA)
    // ==========================================
    public static final RegistrySupplier<BlockItem> RESINOUS_PINE_DUFF_ITEM = ITEMS.registerItem("resinous_pine_duff",
            properties -> new BlockItem(ModBlocks.RESINOUS_PINE_DUFF.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEEPING_PINE_PITCH_ITEM = ITEMS.registerItem("seeping_pine_pitch",
            properties -> new BlockItem(ModBlocks.SEEPING_PINE_PITCH.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_SUNDEW_ITEM = ITEMS.registerItem("amber_sundew",
            properties -> new BlockItem(ModBlocks.AMBER_SUNDEW.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> FOSSILIZED_AMBER_INCLUSION = ITEMS.registerItem("fossilized_amber_inclusion",
            ddraig.net.entropica.item.biome31.FossilizedAmberInclusionItem::new);
    public static final RegistrySupplier<Item> PINE_ROSIN_BEAD = ITEMS.registerItem("pine_rosin_bead",
            ddraig.net.entropica.item.biome31.PineRosinBeadItem::new);
    public static final RegistrySupplier<Item> AMBER_VALE_DRAUGHT_AMPOULE = ITEMS.registerItem("amber_vale_draught_ampoule",
            ddraig.net.entropica.item.biome31.AmberValeDraughtAmpouleItem::new);
    public static final RegistrySupplier<Item> RESIN_TREAD_BOOTS = ITEMS.registerItem("resin_tread_boots",
            ddraig.net.entropica.item.biome31.ResinTreadBootsItem::new);
    public static final RegistrySupplier<Item> STICKY_PITCH_BOLA = ITEMS.registerItem("sticky_pitch_bola",
            ddraig.net.entropica.item.biome31.StickyPitchBolaItem::new);

    // ==========================================
    // BIOME 32: 3.32 DUST-SCOURED ALPINE ITEMS (PURE DUST + AEGIS, 0 BOOTS/POTIONS/DRAUGHT)
    // ==========================================
    public static final RegistrySupplier<BlockItem> WIND_SCOURED_LOESS_ITEM = ITEMS.registerItem("wind_scoured_loess",
            properties -> new BlockItem(ModBlocks.WIND_SCOURED_LOESS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABRASIVE_GRIT_DRIFT_ITEM = ITEMS.registerItem("abrasive_grit_drift",
            properties -> new BlockItem(ModBlocks.ABRASIVE_GRIT_DRIFT.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> SCOURED_GRIT_SHARD = ITEMS.registerItem("scoured_grit_shard",
            ddraig.net.entropica.item.biome32.ScouredGritShardItem::new);
    public static final RegistrySupplier<Item> SCOURING_GRIT_POT = ITEMS.registerItem("scouring_grit_pot",
            ddraig.net.entropica.item.biome32.ScouringGritPotItem::new);

    // ==========================================
    // BIOME 33: 3.33 BLOOD-STONE RIDGES & SHARED SANGUINE FLORA ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> SANGUINE_STONE_ITEM = ITEMS.registerItem("sanguine_stone",
            properties -> new BlockItem(ModBlocks.SANGUINE_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CRIMSON_RIDGE_MOSS_ITEM = ITEMS.registerItem("crimson_ridge_moss",
            properties -> new BlockItem(ModBlocks.CRIMSON_RIDGE_MOSS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> TALL_SANGUINE_LILY_ITEM = ITEMS.registerItem("tall_sanguine_lily",
            properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.TALL_SANGUINE_LILY.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_CHALICE_BLOOM_ITEM = ITEMS.registerItem("sanguine_chalice_bloom",
            properties -> new BlockItem(ModBlocks.SANGUINE_CHALICE_BLOOM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CRIMSON_VEIN_FERN_ITEM = ITEMS.registerItem("crimson_vein_fern",
            properties -> new BlockItem(ModBlocks.CRIMSON_VEIN_FERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_CLIFF_TENDRIL_ITEM = ITEMS.registerItem("sanguine_cliff_tendril",
            properties -> new BlockItem(ModBlocks.SANGUINE_CLIFF_TENDRIL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> HEMATITE_SPURGE_ITEM = ITEMS.registerItem("hematite_spurge",
            properties -> new BlockItem(ModBlocks.HEMATITE_SPURGE.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> SANGUINE_HEMATITE_SHARD = ITEMS.registerItem("sanguine_hematite_shard",
            ddraig.net.entropica.item.biome33.SanguineHematiteShardItem::new);
    public static final RegistrySupplier<Item> HEMATITE_RIDGE_SPIKE = ITEMS.registerItem("hematite_ridge_spike",
            ddraig.net.entropica.item.biome33.HematiteRidgeSpikeItem::new);

    // ==========================================
    // BIOME 34: 3.34 ASTRAL VALLEYS & SHARED ASTRAL/TAIGA FLORA ITEMS
    // ==========================================
    public static final RegistrySupplier<BlockItem> STAR_SPARKLE_GRASS_BLOCK_ITEM = ITEMS.registerItem("star_sparkle_grass_block",
            properties -> new BlockItem(ModBlocks.STAR_SPARKLE_GRASS_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STARLIT_TAIGA_LOAM_ITEM = ITEMS.registerItem("starlit_taiga_loam",
            properties -> new BlockItem(ModBlocks.STARLIT_TAIGA_LOAM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_LUPINE_ITEM = ITEMS.registerItem("astral_lupine",
            properties -> new BlockItem(ModBlocks.ASTRAL_LUPINE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_STAR_FERN_ITEM = ITEMS.registerItem("silver_star_fern",
            properties -> new BlockItem(ModBlocks.SILVER_STAR_FERN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STAR_DEW_BEARD_MOSS_ITEM = ITEMS.registerItem("star_dew_beard_moss",
            properties -> new BlockItem(ModBlocks.STAR_DEW_BEARD_MOSS.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> STAR_STRIDER_BOOTS = ITEMS.registerItem("star_strider_boots",
            ddraig.net.entropica.item.biome34.StarStriderBootsItem::new);
    public static final RegistrySupplier<Item> STARDUST_FLARE_DART = ITEMS.registerItem("stardust_flare_dart",
            ddraig.net.entropica.item.biome34.StardustFlareDartItem::new);

    // ==========================================
    // CLASSIC 10 WOOD SUITES COMPLETION: DOORS & TRAPDOORS
    // ==========================================
    public static final RegistrySupplier<BlockItem> RUBBER_DOOR_ITEM = ITEMS.registerItem("rubber_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.RUBBER_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RUBBER_TRAPDOOR_ITEM = ITEMS.registerItem("rubber_trapdoor", properties -> new BlockItem(ModBlocks.RUBBER_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_DOOR_ITEM = ITEMS.registerItem("astral_veil_willow_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_VEIL_WILLOW_TRAPDOOR_ITEM = ITEMS.registerItem("astral_veil_willow_trapdoor", properties -> new BlockItem(ModBlocks.ASTRAL_VEIL_WILLOW_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_DOOR_ITEM = ITEMS.registerItem("void_blight_mangrove_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VOID_BLIGHT_MANGROVE_TRAPDOOR_ITEM = ITEMS.registerItem("void_blight_mangrove_trapdoor", properties -> new BlockItem(ModBlocks.VOID_BLIGHT_MANGROVE_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_DOOR_ITEM = ITEMS.registerItem("silver_pine_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.SILVER_PINE_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SILVER_PINE_TRAPDOOR_ITEM = ITEMS.registerItem("silver_pine_trapdoor", properties -> new BlockItem(ModBlocks.SILVER_PINE_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_DOOR_ITEM = ITEMS.registerItem("amber_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.AMBER_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_TRAPDOOR_ITEM = ITEMS.registerItem("amber_trapdoor", properties -> new BlockItem(ModBlocks.AMBER_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> PYRE_ASH_CEDAR_DOOR_ITEM = ITEMS.registerItem("pyre_ash_cedar_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.PYRE_ASH_CEDAR_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> PYRE_ASH_CEDAR_TRAPDOOR_ITEM = ITEMS.registerItem("pyre_ash_cedar_trapdoor", properties -> new BlockItem(ModBlocks.PYRE_ASH_CEDAR_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABYSSAL_SPORE_CYPRESS_DOOR_ITEM = ITEMS.registerItem("abyssal_spore_cypress_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABYSSAL_SPORE_CYPRESS_TRAPDOOR_ITEM = ITEMS.registerItem("abyssal_spore_cypress_trapdoor", properties -> new BlockItem(ModBlocks.ABYSSAL_SPORE_CYPRESS_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STARLIGHT_AETHER_BIRCH_DOOR_ITEM = ITEMS.registerItem("starlight_aether_birch_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STARLIGHT_AETHER_BIRCH_TRAPDOOR_ITEM = ITEMS.registerItem("starlight_aether_birch_trapdoor", properties -> new BlockItem(ModBlocks.STARLIGHT_AETHER_BIRCH_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLOOD_ROOT_IRON_OAK_DOOR_ITEM = ITEMS.registerItem("blood_root_iron_oak_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLOOD_ROOT_IRON_OAK_TRAPDOOR_ITEM = ITEMS.registerItem("blood_root_iron_oak_trapdoor", properties -> new BlockItem(ModBlocks.BLOOD_ROOT_IRON_OAK_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MATERIA_ECHO_DOOR_ITEM = ITEMS.registerItem("materia_echo_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.MATERIA_ECHO_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MATERIA_ECHO_TRAPDOOR_ITEM = ITEMS.registerItem("materia_echo_trapdoor", properties -> new BlockItem(ModBlocks.MATERIA_ECHO_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // BIOME 35: 3.35 AURA ALPINE FLORA & ZEPHYR GALE-DISC (0 TURF, 0 BOOTS, 0 NEW AMPOULE)
    // ==========================================
    public static final RegistrySupplier<BlockItem> ALPINE_EDELWEISS_ITEM = ITEMS.registerItem("alpine_edelweiss",
            properties -> new BlockItem(ModBlocks.ALPINE_EDELWEISS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AURA_WIND_BELL_ITEM = ITEMS.registerItem("aura_wind_bell",
            properties -> new BlockItem(ModBlocks.AURA_WIND_BELL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ZEPHYR_RIBBON_VINE_ITEM = ITEMS.registerItem("zephyr_ribbon_vine",
            properties -> new BlockItem(ModBlocks.ZEPHYR_RIBBON_VINE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> ZEPHYR_GALE_DISC = ITEMS.registerItem("zephyr_gale_disc",
            ddraig.net.entropica.item.biome35.ZephyrGaleDiscItem::new);

    // ==========================================
    // BIOME 36: 3.36 COLD ABYSSAL CHASM BLOCKS, FLORA & DIVING GEAR (PURE ABYSS + TAIGA)
    // ==========================================
    public static final RegistrySupplier<BlockItem> ABYSSAL_CHASM_MOSS_ITEM = ITEMS.registerItem("abyssal_chasm_moss",
            properties -> new BlockItem(ModBlocks.ABYSSAL_CHASM_MOSS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_SEA_SLATE_ITEM = ITEMS.registerItem("deep_sea_slate",
            properties -> new BlockItem(ModBlocks.DEEP_SEA_SLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABYSSAL_LICHEN_ITEM = ITEMS.registerItem("abyssal_lichen",
            properties -> new BlockItem(ModBlocks.ABYSSAL_LICHEN.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> HADAL_BELL_ANEMONE_ITEM = ITEMS.registerItem("hadal_bell_anemone",
            properties -> new BlockItem(ModBlocks.HADAL_BELL_ANEMONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABYSS_RIME_TENDRIL_ITEM = ITEMS.registerItem("abyss_rime_tendril",
            properties -> new BlockItem(ModBlocks.ABYSS_RIME_TENDRIL.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> ABYSSAL_BALLAST_BOOTS = ITEMS.registerItem("abyssal_ballast_boots",
            ddraig.net.entropica.item.biome36.AbyssalBallastBootsItem::new);
    public static final RegistrySupplier<Item> HADAL_DEPTH_CHARGE = ITEMS.registerItem("hadal_depth_charge",
            ddraig.net.entropica.item.biome36.HadalDepthChargeItem::new);
    public static final RegistrySupplier<Item> ABYSSAL_DRAUGHT_AMPOULE = ITEMS.registerItem("abyssal_draught_ampoule",
            ddraig.net.entropica.item.biome36.AbyssalDraughtAmpouleItem::new);

    // ==========================================
    // BIOME 37: 4.37 MOSSY MEADOW BLOCKS, FLORA & AMPOULE (PURE OVERGROWTH + VITAE, 0 BOOTS, 0 PUFF-POD)
    // ==========================================
    public static final RegistrySupplier<BlockItem> VITAE_MOSS_ITEM = ITEMS.registerItem("vitae_moss",
            properties -> new BlockItem(ModBlocks.VITAE_MOSS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VITAE_MOSS_SLAB_ITEM = ITEMS.registerItem("vitae_moss_slab",
            properties -> new BlockItem(ModBlocks.VITAE_MOSS_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_STONE_ITEM = ITEMS.registerItem("overgrown_stone",
            properties -> new BlockItem(ModBlocks.OVERGROWN_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_STONE_SLAB_ITEM = ITEMS.registerItem("overgrown_stone_slab",
            properties -> new BlockItem(ModBlocks.OVERGROWN_STONE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_CALCITE_ITEM = ITEMS.registerItem("overgrown_calcite",
            properties -> new BlockItem(ModBlocks.OVERGROWN_CALCITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_CALCITE_SLAB_ITEM = ITEMS.registerItem("overgrown_calcite_slab",
            properties -> new BlockItem(ModBlocks.OVERGROWN_CALCITE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_DIORITE_ITEM = ITEMS.registerItem("overgrown_diorite",
            properties -> new BlockItem(ModBlocks.OVERGROWN_DIORITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_DIORITE_SLAB_ITEM = ITEMS.registerItem("overgrown_diorite_slab",
            properties -> new BlockItem(ModBlocks.OVERGROWN_DIORITE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_GRANITE_ITEM = ITEMS.registerItem("overgrown_granite",
            properties -> new BlockItem(ModBlocks.OVERGROWN_GRANITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_GRANITE_SLAB_ITEM = ITEMS.registerItem("overgrown_granite_slab",
            properties -> new BlockItem(ModBlocks.OVERGROWN_GRANITE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_DEEPSLATE_ITEM = ITEMS.registerItem("overgrown_deepslate",
            properties -> new ddraig.net.entropica.item.biome37.OvergrownDeepslateBlockItem(ModBlocks.OVERGROWN_DEEPSLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_DEEPSLATE_SLAB_ITEM = ITEMS.registerItem("overgrown_deepslate_slab",
            properties -> new ddraig.net.entropica.item.biome37.OvergrownDeepslateBlockItem(ModBlocks.OVERGROWN_DEEPSLATE_SLAB.get(), properties.useBlockDescriptionPrefix()));

    // Scraper Tool + 10 Deep Moss Scraps + 10 Deep Moss Blocks
    public static final RegistrySupplier<Item> SCRAPER = ITEMS.registerItem("scraper",
            properties -> new ddraig.net.entropica.item.biome37.ScraperItem(properties.durability(256)));

    public static final RegistrySupplier<Item> DEEP_MOSS_TEAL_SCRAP = ITEMS.registerItem("deep_moss_teal_scrap",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossScrapItem(ddraig.net.entropica.block.biome37.DeepMossType.TEAL, properties));
    public static final RegistrySupplier<Item> DEEP_MOSS_YELLOW_SCRAP = ITEMS.registerItem("deep_moss_yellow_scrap",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossScrapItem(ddraig.net.entropica.block.biome37.DeepMossType.YELLOW, properties));
    public static final RegistrySupplier<Item> DEEP_MOSS_RED_SCRAP = ITEMS.registerItem("deep_moss_red_scrap",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossScrapItem(ddraig.net.entropica.block.biome37.DeepMossType.RED, properties));
    public static final RegistrySupplier<Item> DEEP_MOSS_BLUE_SCRAP = ITEMS.registerItem("deep_moss_blue_scrap",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossScrapItem(ddraig.net.entropica.block.biome37.DeepMossType.BLUE, properties));
    public static final RegistrySupplier<Item> DEEP_MOSS_PURPLE_SCRAP = ITEMS.registerItem("deep_moss_purple_scrap",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossScrapItem(ddraig.net.entropica.block.biome37.DeepMossType.PURPLE, properties));
    public static final RegistrySupplier<Item> GLOWING_DEEP_MOSS_ORANGE_SCRAP = ITEMS.registerItem("glowing_deep_moss_orange_scrap",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossScrapItem(ddraig.net.entropica.block.biome37.DeepMossType.GLOWING_ORANGE, properties));
    public static final RegistrySupplier<Item> GLOWING_DEEP_MOSS_LIME_SCRAP = ITEMS.registerItem("glowing_deep_moss_lime_scrap",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossScrapItem(ddraig.net.entropica.block.biome37.DeepMossType.GLOWING_LIME, properties));
    public static final RegistrySupplier<Item> GLOWING_DEEP_MOSS_BLUE_SCRAP = ITEMS.registerItem("glowing_deep_moss_blue_scrap",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossScrapItem(ddraig.net.entropica.block.biome37.DeepMossType.GLOWING_BLUE, properties));
    public static final RegistrySupplier<Item> GLOWING_DEEP_MOSS_NEON_SCRAP = ITEMS.registerItem("glowing_deep_moss_neon_scrap",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossScrapItem(ddraig.net.entropica.block.biome37.DeepMossType.GLOWING_NEON, properties));
    public static final RegistrySupplier<Item> GLOWING_DEEP_MOSS_ARGON_SCRAP = ITEMS.registerItem("glowing_deep_moss_argon_scrap",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossScrapItem(ddraig.net.entropica.block.biome37.DeepMossType.GLOWING_ARGON, properties));

    public static final RegistrySupplier<BlockItem> DEEP_MOSS_TEAL_BLOCK_ITEM = ITEMS.registerItem("deep_moss_teal_block",
            properties -> new BlockItem(ModBlocks.DEEP_MOSS_TEAL_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_MOSS_YELLOW_BLOCK_ITEM = ITEMS.registerItem("deep_moss_yellow_block",
            properties -> new BlockItem(ModBlocks.DEEP_MOSS_YELLOW_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_MOSS_RED_BLOCK_ITEM = ITEMS.registerItem("deep_moss_red_block",
            properties -> new BlockItem(ModBlocks.DEEP_MOSS_RED_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_MOSS_BLUE_BLOCK_ITEM = ITEMS.registerItem("deep_moss_blue_block",
            properties -> new BlockItem(ModBlocks.DEEP_MOSS_BLUE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_MOSS_PURPLE_BLOCK_ITEM = ITEMS.registerItem("deep_moss_purple_block",
            properties -> new BlockItem(ModBlocks.DEEP_MOSS_PURPLE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLOWING_DEEP_MOSS_ORANGE_BLOCK_ITEM = ITEMS.registerItem("glowing_deep_moss_orange_block",
            properties -> new BlockItem(ModBlocks.GLOWING_DEEP_MOSS_ORANGE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLOWING_DEEP_MOSS_LIME_BLOCK_ITEM = ITEMS.registerItem("glowing_deep_moss_lime_block",
            properties -> new BlockItem(ModBlocks.GLOWING_DEEP_MOSS_LIME_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLOWING_DEEP_MOSS_BLUE_BLOCK_ITEM = ITEMS.registerItem("glowing_deep_moss_blue_block",
            properties -> new BlockItem(ModBlocks.GLOWING_DEEP_MOSS_BLUE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLOWING_DEEP_MOSS_NEON_BLOCK_ITEM = ITEMS.registerItem("glowing_deep_moss_neon_block",
            properties -> new BlockItem(ModBlocks.GLOWING_DEEP_MOSS_NEON_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GLOWING_DEEP_MOSS_ARGON_BLOCK_ITEM = ITEMS.registerItem("glowing_deep_moss_argon_block",
            properties -> new BlockItem(ModBlocks.GLOWING_DEEP_MOSS_ARGON_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_MOSS_MUSHROOM_STEM_ITEM = ITEMS.registerItem("deep_moss_mushroom_stem",
            properties -> new BlockItem(ModBlocks.DEEP_MOSS_MUSHROOM_STEM.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_MOSS_MUSHROOM_HYPHAE_ITEM = ITEMS.registerItem("deep_moss_mushroom_hyphae",
            properties -> new BlockItem(ModBlocks.DEEP_MOSS_MUSHROOM_HYPHAE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_MOSS_MUSHROOM_PORE_BLOCK_ITEM = ITEMS.registerItem("deep_moss_mushroom_pore_block",
            properties -> new BlockItem(ModBlocks.DEEP_MOSS_MUSHROOM_PORE_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_MOSS_MUSHROOM_CAP_BLOCK_ITEM = ITEMS.registerItem("deep_moss_mushroom_cap_block",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossMushroomBlockItem(
                    ModBlocks.DEEP_MOSS_MUSHROOM_CAP_BLOCK.get(), "block.entropica.deep_moss_mushroom_cap_block.named", properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_MOSS_MUSHROOM_GILL_BLOCK_ITEM = ITEMS.registerItem("deep_moss_mushroom_gill_block",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossMushroomBlockItem(
                    ModBlocks.DEEP_MOSS_MUSHROOM_GILL_BLOCK.get(), "block.entropica.deep_moss_mushroom_gill_block.named", properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> DEEP_MOSS_MUSHROOM_ITEM = ITEMS.registerItem("deep_moss_mushroom",
            properties -> new ddraig.net.entropica.item.biome37.DeepMossMushroomBlockItem(
                    ModBlocks.DEEP_MOSS_MUSHROOM.get(), "block.entropica.deep_moss_mushroom.named", properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SUN_DEW_CLOVER_ITEM = ITEMS.registerItem("sun_dew_clover",
            properties -> new BlockItem(ModBlocks.SUN_DEW_CLOVER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MEADOW_BUTTER_BELL_ITEM = ITEMS.registerItem("meadow_butter_bell",
            properties -> new BlockItem(ModBlocks.MEADOW_BUTTER_BELL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MOSS_CURTAIN_VINE_ITEM = ITEMS.registerItem("moss_curtain_vine",
            properties -> new BlockItem(ModBlocks.MOSS_CURTAIN_VINE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MEADOW_VITALITY_AMPOULE = ITEMS.registerItem("meadow_vitality_ampoule",
            ddraig.net.entropica.item.biome37.MeadowVitalityAmpouleItem::new);

    // ==========================================
    // BIOME 38: 4.38 WHISPERING GROVE BLOCKS, FUTURE-REUSE LAGOON BLOCKS, FLORA, 3D CHIME & AMPOULE
    // ==========================================
    public static final RegistrySupplier<BlockItem> WHISPERING_MOSS_ITEM = ITEMS.registerItem("whispering_moss",
            properties -> new BlockItem(ModBlocks.WHISPERING_MOSS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ABYSSAL_ROOT_STONE_ITEM = ITEMS.registerItem("abyssal_root_stone",
            properties -> new BlockItem(ModBlocks.ABYSSAL_ROOT_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_TURF_MOSS_ITEM = ITEMS.registerItem("lagoon_turf_moss",
            properties -> new BlockItem(ModBlocks.LAGOON_TURF_MOSS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_OVERGROWN_STONE_ITEM = ITEMS.registerItem("lagoon_overgrown_stone",
            properties -> new BlockItem(ModBlocks.LAGOON_OVERGROWN_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LAGOON_OVERGROWN_STONE_SLAB_ITEM = ITEMS.registerItem("lagoon_overgrown_stone_slab",
            properties -> new BlockItem(ModBlocks.LAGOON_OVERGROWN_STONE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> WHISPER_REED_ITEM = ITEMS.registerItem("whisper_reed",
            properties -> new BlockItem(ModBlocks.WHISPER_REED.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> HUSH_BELL_LILY_ITEM = ITEMS.registerItem("hush_bell_lily",
            properties -> new BlockItem(ModBlocks.HUSH_BELL_LILY.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CANOPY_WHISPER_TENDRIL_ITEM = ITEMS.registerItem("canopy_whisper_tendril",
            properties -> new BlockItem(ModBlocks.CANOPY_WHISPER_TENDRIL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ECHOING_HUSH_CHIME_ITEM = ITEMS.registerItem("echoing_hush_chime",
            properties -> new BlockItem(ModBlocks.ECHOING_HUSH_CHIME.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> WHISPERING_HUSH_AMPOULE = ITEMS.registerItem("whispering_hush_ampoule",
            ddraig.net.entropica.item.biome38.WhisperingHushAmpouleItem::new);

    // ==========================================
    // BIOME 39: 4.39 STATIC STEPPE BLOCKS & FLORA (0 AMPOULE, 0 TUNING-ROD — REUSES GROUNDING COIL)
    // ==========================================
    public static final RegistrySupplier<BlockItem> STEPPE_TURF_STONE_ITEM = ITEMS.registerItem("steppe_turf_stone",
            properties -> new BlockItem(ModBlocks.STEPPE_TURF_STONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MAGNETIC_IRON_SAND_ITEM = ITEMS.registerItem("magnetic_iron_sand",
            properties -> new BlockItem(ModBlocks.MAGNETIC_IRON_SAND.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SHATTERED_FULGURITE_ITEM = ITEMS.registerItem("shattered_fulgurite",
            properties -> new BlockItem(ModBlocks.SHATTERED_FULGURITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> FULGURITE_GRAVEL_GLASS_ITEM = ITEMS.registerItem("fulgurite_gravel_glass",
            properties -> new BlockItem(ModBlocks.FULGURITE_GRAVEL_GLASS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GALVANIC_FEATHER_GRASS_ITEM = ITEMS.registerItem("galvanic_feather_grass",
            properties -> new BlockItem(ModBlocks.GALVANIC_FEATHER_GRASS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SPARK_THISTLE_ITEM = ITEMS.registerItem("spark_thistle",
            properties -> new BlockItem(ModBlocks.SPARK_THISTLE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> LODESTONE_LICHEN_MAT_ITEM = ITEMS.registerItem("lodestone_lichen_mat",
            properties -> new BlockItem(ModBlocks.LODESTONE_LICHEN_MAT.get(), properties.useBlockDescriptionPrefix()));

    // ==========================================
    // BIOME 40: 4.40 BLIGHTED ORCHARD BLOCKS, FLORA & SPAWN EGGS
    // ==========================================
    public static final RegistrySupplier<BlockItem> BLIGHTED_BARK_MULCH_ITEM = ITEMS.registerItem("blighted_bark_mulch",
            properties -> new BlockItem(ModBlocks.BLIGHTED_BARK_MULCH.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_FUNGAL_CAP_BLOCK_ITEM = ITEMS.registerItem("blight_fungal_cap_block",
            properties -> new BlockItem(ModBlocks.BLIGHT_FUNGAL_CAP_BLOCK.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> BLIGHT_BLOSSOM_BELL_ITEM = ITEMS.registerItem("blight_blossom_bell",
            properties -> new BlockItem(ModBlocks.BLIGHT_BLOSSOM_BELL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BLIGHTED_GROUNDSKEEPER_SPAWN_EGG = ITEMS.registerItem("blighted_groundskeeper_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.BLIGHTED_GROUNDSKEEPER, properties));
    public static final RegistrySupplier<Item> ROTTING_OVIS_SPAWN_EGG = ITEMS.registerItem("rotting_ovis_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.ROTTING_OVIS, properties));

    // ==========================================
    // BIOME 41: 4.41 BARROW HEATH BLOCKS, FLORA, BOOTS, MIRE-WARD SISTER AMPOULE & 3D LYCH-BELL
    // ==========================================
    public static final RegistrySupplier<BlockItem> BARROW_HEATH_TURF_ITEM = ITEMS.registerItem("barrow_heath_turf",
            properties -> new BlockItem(ModBlocks.BARROW_HEATH_TURF.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CAIRN_BELL_HEATHER_ITEM = ITEMS.registerItem("cairn_bell_heather",
            properties -> new BlockItem(ModBlocks.CAIRN_BELL_HEATHER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SEPULCHER_LYCH_BELL_ITEM = ITEMS.registerItem("sepulcher_lych_bell",
            properties -> new BlockItem(ModBlocks.SEPULCHER_LYCH_BELL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> BARROW_TREAD_BOOTS = ITEMS.registerItem("barrow_tread_boots",
            ddraig.net.entropica.item.biome41.BarrowTreadBootsItem::new);
    public static final RegistrySupplier<Item> SEPULCHER_WARD_AMPOULE = ITEMS.registerItem("sepulcher_ward_ampoule",
            ddraig.net.entropica.item.biome41.SepulcherWardAmpouleItem::new);

    // ==========================================
    // BIOME 42: 4.42 VOID-TOUCHED GRASSLANDS TURF, FLORA, CROOK (90s BLINK), POD, AMPOULE & 3D WAYSTONE
    // ==========================================
    public static final RegistrySupplier<BlockItem> NULL_CLOVER_TURF_ITEM = ITEMS.registerItem("null_clover_turf",
            properties -> new BlockItem(ModBlocks.NULL_CLOVER_TURF.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> RIFT_PLUME_GRASS_ITEM = ITEMS.registerItem("rift_plume_grass",
            properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.RIFT_PLUME_GRASS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> PHASE_SNAP_BELLFLOWER_ITEM = ITEMS.registerItem("phase_snap_bellflower",
            properties -> new BlockItem(ModBlocks.PHASE_SNAP_BELLFLOWER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> HORIZON_PHASE_WAYSTONE_ITEM = ITEMS.registerItem("horizon_phase_waystone",
            properties -> new BlockItem(ModBlocks.HORIZON_PHASE_WAYSTONE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> RIFT_SHEPHERDS_CROOK = ITEMS.registerItem("rift_shepherds_crook",
            ddraig.net.entropica.item.biome42.RiftShepherdsCrookItem::new);
    public static final RegistrySupplier<Item> POCKET_GLADE_POD = ITEMS.registerItem("pocket_glade_pod",
            ddraig.net.entropica.item.biome42.PocketGladePodItem::new);
    public static final RegistrySupplier<Item> VOID_VERGE_AMPOULE = ITEMS.registerItem("void_verge_ampoule",
            ddraig.net.entropica.item.biome42.VoidVergeAmpouleItem::new);
    public static final RegistrySupplier<Item> RED_VOID_SHADE_SPAWN_EGG = ITEMS.registerItem("red_void_shade_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.RED_VOID_SHADE, properties));

    // ==========================================
    // BIOME 43: 4.43 RADIANT FIELDS GILDED TURF, 3D FLORA, SMALL/MEDIUM POLLEN AMPOULES, MATERIA THURIBLE, 3D VITAE CORE & SPAWN EGGS
    // ==========================================
    public static final RegistrySupplier<BlockItem> GILDED_VITAE_TURF_ITEM = ITEMS.registerItem("gilded_vitae_turf",
            properties -> new BlockItem(ModBlocks.GILDED_VITAE_TURF.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<BlockItem> OVERGROWN_AUREATE_CALCITE_ITEM = ITEMS.registerItem("overgrown_aureate_calcite",
            properties -> new BlockItem(ModBlocks.OVERGROWN_AUREATE_CALCITE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> OVERGROWN_AUREATE_CALCITE_SLAB_ITEM = ITEMS.registerItem("overgrown_aureate_calcite_slab",
            properties -> new BlockItem(ModBlocks.OVERGROWN_AUREATE_CALCITE_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> GOLDEN_POLLEN_GRASS_ITEM = ITEMS.registerItem("golden_pollen_grass",
            properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.GOLDEN_POLLEN_GRASS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SUN_CHALICE_LILY_ITEM = ITEMS.registerItem("sun_chalice_lily",
            properties -> new BlockItem(ModBlocks.SUN_CHALICE_LILY.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> VITAE_CORE_ITEM = ITEMS.registerItem("vitae_core",
            properties -> new BlockItem(ModBlocks.VITAE_CORE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> GOLDEN_POLLEN_AMPOULE = ITEMS.registerItem("golden_pollen_ampoule",
            ddraig.net.entropica.item.biome43.GoldenPollenAmpouleItem::new);
    public static final RegistrySupplier<Item> SUN_FONT_THURIBLE = ITEMS.registerItem("sun_font_thurible",
            ddraig.net.entropica.item.biome43.SunFontThuribleItem::new);
    public static final RegistrySupplier<Item> SOLAR_POLLEN_AMPOULE = ITEMS.registerItem("solar_pollen_ampoule",
            ddraig.net.entropica.item.biome43.SolarPollenAmpouleItem::new);
    public static final RegistrySupplier<Item> HELIO_PRISM_SENTINEL_SPAWN_EGG = ITEMS.registerItem("helio_prism_sentinel_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.HELIO_PRISM_SENTINEL, properties));
    public static final RegistrySupplier<Item> SUN_ROOT_WARDEN_SPAWN_EGG = ITEMS.registerItem("sun_root_warden_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SUN_ROOT_WARDEN, properties));

    // ==========================================
    // BIOME 44: 4.44 STORM-SWEPT PLAINS — STORM CAPACITOR, WIND-RUNNER FEATHER, FAUNA REAGENTS & SPAWN EGGS
    // ==========================================
    public static final RegistrySupplier<BlockItem> STORM_CAPACITOR_ITEM = ITEMS.registerItem("storm_capacitor",
            properties -> new ddraig.net.entropica.item.biome44.StormCapacitorBlockItem(
                    ModBlocks.STORM_CAPACITOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> WIND_RUNNER_FEATHER = ITEMS.registerItem("wind_runner_feather",
            ddraig.net.entropica.item.biome44.WindRunnerFeatherItem::new);
    public static final RegistrySupplier<Item> CHARGED_COPPER_SCUTE = ITEMS.registerItem("charged_copper_scute", Item::new);
    public static final RegistrySupplier<Item> ZEPHYR_FEATHER = ITEMS.registerItem("zephyr_feather", Item::new);
    public static final RegistrySupplier<Item> STORM_CHARGED_DRAGONFLY_SPAWN_EGG = ITEMS.registerItem("storm_charged_dragonfly_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.STORM_CHARGED_DRAGONFLY, properties));
    public static final RegistrySupplier<Item> AURORA_WINGED_ZEPHYR_SPAWN_EGG = ITEMS.registerItem("aurora_winged_zephyr_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.AURORA_WINGED_ZEPHYR, properties));

    // BIOME 45: 4.45 SPORE ORCHARD FAUNA DROPS & SPAWN EGGS
    public static final RegistrySupplier<Item> FUNGAL_MUD_PEAT = ITEMS.registerItem("fungal_mud_peat", Item::new);
    public static final RegistrySupplier<Item> DENSE_PEAT_FIBER = ITEMS.registerItem("dense_peat_fiber", Item::new);
    public static final RegistrySupplier<Item> FUNGAL_MUD_SOW_SPAWN_EGG = ITEMS.registerItem("fungal_mud_sow_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.FUNGAL_MUD_SOW, properties));
    public static final RegistrySupplier<Item> PEAT_COMPOST_BEAST_SPAWN_EGG = ITEMS.registerItem("peat_compost_beast_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.PEAT_COMPOST_BEAST, properties));

    // ==========================================
    // BIOME 46: 4.46 SHIMMERING GLADE — SUN-DEW PRISM-LILY, MIRAGE SUN-CATCHER, MOSS-GROWN PRISM RELIC, FAUNA DROPS & SPAWN EGGS
    // ==========================================
    public static final RegistrySupplier<BlockItem> SUN_DEW_PRISM_LILY_ITEM = ITEMS.registerItem("sun_dew_prism_lily",
            properties -> new BlockItem(ModBlocks.SUN_DEW_PRISM_LILY.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> MIRAGE_SUN_CATCHER_ITEM = ITEMS.registerItem("mirage_sun_catcher",
            properties -> new ddraig.net.entropica.item.biome46.MirageSunCatcherBlockItem(
                    ModBlocks.MIRAGE_SUN_CATCHER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MOSS_GROWN_RELIC = ITEMS.registerItem("moss_grown_relic",
            ddraig.net.entropica.item.biome46.MossGrownRelicItem::new);
    public static final RegistrySupplier<Item> SOFT_MOSS_FEATHER = ITEMS.registerItem("soft_moss_feather", Item::new);
    public static final RegistrySupplier<Item> BARK_CHAMELEON_SCALE = ITEMS.registerItem("bark_chameleon_scale", Item::new);
    public static final RegistrySupplier<Item> SYLVAN_BOAR_HIDE = ITEMS.registerItem("sylvan_boar_hide", Item::new);
    public static final RegistrySupplier<Item> MOSSY_LOG_OWL_SPAWN_EGG = ITEMS.registerItem("mossy_log_owl_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.MOSSY_LOG_OWL, properties));
    public static final RegistrySupplier<Item> MOSSY_BARK_CHAMELEON_SPAWN_EGG = ITEMS.registerItem("mossy_bark_chameleon_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.MOSSY_BARK_CHAMELEON, properties));
    public static final RegistrySupplier<Item> SYLVAN_BARK_BOAR_SPAWN_EGG = ITEMS.registerItem("sylvan_bark_boar_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SYLVAN_BARK_BOAR, properties));

    // ==========================================
    // BIOME 47: 4.47 AMBER GLADE — AMBER-TEAR ORCHID, AMBER SAP-CONDENSER, MOSS-WRAPPED AMBER-TEAR CHARM, FAUNA DROPS & SPAWN EGGS
    // ==========================================
    public static final RegistrySupplier<BlockItem> AMBER_TEAR_ORCHID_ITEM = ITEMS.registerItem("amber_tear_orchid",
            properties -> new BlockItem(ModBlocks.AMBER_TEAR_ORCHID.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> AMBER_SAP_CONDENSER_ITEM = ITEMS.registerItem("amber_sap_condenser",
            properties -> new ddraig.net.entropica.item.biome47.AmberSapCondenserBlockItem(
                    ModBlocks.AMBER_SAP_CONDENSER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> AMBER_TEAR_CHARM = ITEMS.registerItem("amber_tear_charm",
            ddraig.net.entropica.item.biome47.AmberTearCharmItem::new);
    public static final RegistrySupplier<Item> SYLVAN_THORN_FUR = ITEMS.registerItem("sylvan_thorn_fur", Item::new);
    public static final RegistrySupplier<Item> LICHEN_COATED_CLAW = ITEMS.registerItem("lichen_coated_claw", Item::new);
    public static final RegistrySupplier<Item> SYLVAN_BRAMBLE_FOX_SPAWN_EGG = ITEMS.registerItem("sylvan_bramble_fox_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SYLVAN_BRAMBLE_FOX, properties));
    public static final RegistrySupplier<Item> LICHEN_BACK_BADGER_SPAWN_EGG = ITEMS.registerItem("lichen_back_badger_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.LICHEN_BACK_BADGER, properties));

    // ==========================================
    // BIOME 48: 4.48 DUST-SILT HEATH — DUST-WOVEN HEATH TALISMAN (I1), FUSED SILICA PLATE & SILICA SCARAB SPAWN EGG (M2)
    // ==========================================
    public static final RegistrySupplier<Item> DUST_WOVEN_TALISMAN = ITEMS.registerItem("dust_woven_talisman",
            ddraig.net.entropica.item.biome48.DustWovenTalismanItem::new);
    public static final RegistrySupplier<Item> FUSED_SILICA_PLATE = ITEMS.registerItem("fused_silica_plate", Item::new);
    public static final RegistrySupplier<Item> SILICA_SCARAB_SPAWN_EGG = ITEMS.registerItem("silica_scarab_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.SILICA_SCARAB, properties));

    // ==========================================
    // BIOME 49: 4.49 CRIMSON ORCHARD — SINEW-BLADE TURF (+ SLAB), SANGUINE SAP-PRESS (I2), SANGUINE HEART-ROOT TALISMAN (I1), FAUNA DROPS & SPAWN EGGS
    // ==========================================
    public static final RegistrySupplier<BlockItem> SINEW_BLADE_TURF_ITEM = ITEMS.registerItem("sinew_blade_turf",
            properties -> new BlockItem(ModBlocks.SINEW_BLADE_TURF.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SINEW_BLADE_TURF_SLAB_ITEM = ITEMS.registerItem("sinew_blade_turf_slab",
            properties -> new BlockItem(ModBlocks.SINEW_BLADE_TURF_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> SANGUINE_SAP_PRESS_ITEM = ITEMS.registerItem("sanguine_sap_press",
            properties -> new ddraig.net.entropica.item.biome49.SanguineSapPressBlockItem(
                    ModBlocks.SANGUINE_SAP_PRESS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> SANGUINE_HEART_ROOT_TALISMAN = ITEMS.registerItem("sanguine_heart_root_talisman",
            ddraig.net.entropica.item.biome49.SanguineHeartRootTalismanItem::new);
    public static final RegistrySupplier<Item> NIGHTHAUNT_FUR = ITEMS.registerItem("nighthaunt_fur", Item::new);
    public static final RegistrySupplier<Item> IRONWOOD_HEART_CORE = ITEMS.registerItem("ironwood_heart_core", Item::new);
    public static final RegistrySupplier<Item> NIGHTHAUNT_FELINE_SPAWN_EGG = ITEMS.registerItem("nighthaunt_feline_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.NIGHTHAUNT_FELINE, properties));
    public static final RegistrySupplier<Item> MOSS_CORE_IRONROOT_GOLEM_SPAWN_EGG = ITEMS.registerItem("moss_core_ironroot_golem_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.MOSS_CORE_IRONROOT_GOLEM, properties));

    // ==========================================
    // BIOME 50: 4.50 ASTRAL GROVE — L1 ASTRAL WOOD (18 BLOCK ITEMS), L2 CONSTELLATION WOOD (18 BLOCK ITEMS),
    // LIQUID STARLIGHT BUCKET, STAR-MOSS ASTROLABE CHARM (I1), STAR-DEW CONDENSER (I2), FAUNA DROPS & SPAWN EGG (M1)
    // ==========================================
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_LOG_ITEM = ITEMS.registerItem("astral_wood_log", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_ASTRAL_WOOD_LOG_ITEM = ITEMS.registerItem("stripped_astral_wood_log", properties -> new BlockItem(ModBlocks.STRIPPED_ASTRAL_WOOD_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_WOOD_ITEM = ITEMS.registerItem("astral_wood_wood", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_ASTRAL_WOOD_WOOD_ITEM = ITEMS.registerItem("stripped_astral_wood_wood", properties -> new BlockItem(ModBlocks.STRIPPED_ASTRAL_WOOD_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_PLANKS_ITEM = ITEMS.registerItem("astral_wood_planks", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_STAIRS_ITEM = ITEMS.registerItem("astral_wood_stairs", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_SLAB_ITEM = ITEMS.registerItem("astral_wood_slab", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_VERTICAL_SLAB_ITEM = ITEMS.registerItem("astral_wood_vertical_slab", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_FENCE_ITEM = ITEMS.registerItem("astral_wood_fence", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_FENCE_GATE_ITEM = ITEMS.registerItem("astral_wood_fence_gate", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_DOOR_ITEM = ITEMS.registerItem("astral_wood_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.ASTRAL_WOOD_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_TRAPDOOR_ITEM = ITEMS.registerItem("astral_wood_trapdoor", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_BUTTON_ITEM = ITEMS.registerItem("astral_wood_button", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_PRESSURE_PLATE_ITEM = ITEMS.registerItem("astral_wood_pressure_plate", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_CHEST_ITEM = ITEMS.registerItem("astral_wood_chest", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_BARREL_ITEM = ITEMS.registerItem("astral_wood_barrel", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_LEAVES_ITEM = ITEMS.registerItem("astral_wood_leaves", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> ASTRAL_WOOD_SAPLING_ITEM = ITEMS.registerItem("astral_wood_sapling", properties -> new BlockItem(ModBlocks.ASTRAL_WOOD_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_LOG_ITEM = ITEMS.registerItem("constellation_wood_log", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_CONSTELLATION_WOOD_LOG_ITEM = ITEMS.registerItem("stripped_constellation_wood_log", properties -> new BlockItem(ModBlocks.STRIPPED_CONSTELLATION_WOOD_LOG.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_WOOD_ITEM = ITEMS.registerItem("constellation_wood_wood", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> STRIPPED_CONSTELLATION_WOOD_WOOD_ITEM = ITEMS.registerItem("stripped_constellation_wood_wood", properties -> new BlockItem(ModBlocks.STRIPPED_CONSTELLATION_WOOD_WOOD.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_PLANKS_ITEM = ITEMS.registerItem("constellation_wood_planks", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_PLANKS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_STAIRS_ITEM = ITEMS.registerItem("constellation_wood_stairs", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_STAIRS.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_SLAB_ITEM = ITEMS.registerItem("constellation_wood_slab", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_VERTICAL_SLAB_ITEM = ITEMS.registerItem("constellation_wood_vertical_slab", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_VERTICAL_SLAB.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_FENCE_ITEM = ITEMS.registerItem("constellation_wood_fence", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_FENCE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_FENCE_GATE_ITEM = ITEMS.registerItem("constellation_wood_fence_gate", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_FENCE_GATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_DOOR_ITEM = ITEMS.registerItem("constellation_wood_door", properties -> new net.minecraft.world.item.DoubleHighBlockItem(ModBlocks.CONSTELLATION_WOOD_DOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_TRAPDOOR_ITEM = ITEMS.registerItem("constellation_wood_trapdoor", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_TRAPDOOR.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_BUTTON_ITEM = ITEMS.registerItem("constellation_wood_button", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_BUTTON.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_PRESSURE_PLATE_ITEM = ITEMS.registerItem("constellation_wood_pressure_plate", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_PRESSURE_PLATE.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_CHEST_ITEM = ITEMS.registerItem("constellation_wood_chest", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_CHEST.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_BARREL_ITEM = ITEMS.registerItem("constellation_wood_barrel", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_BARREL.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_LEAVES_ITEM = ITEMS.registerItem("constellation_wood_leaves", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_LEAVES.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<BlockItem> CONSTELLATION_WOOD_SAPLING_ITEM = ITEMS.registerItem("constellation_wood_sapling", properties -> new BlockItem(ModBlocks.CONSTELLATION_WOOD_SAPLING.get(), properties.useBlockDescriptionPrefix()));

    public static final RegistrySupplier<Item> LIQUID_STARLIGHT_BUCKET = ITEMS.registerItem("liquid_starlight_bucket",
            properties -> new net.minecraft.world.item.BucketItem(
                    ModFluids.getLiquidStarlightSource(),
                    properties.craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));
    public static final RegistrySupplier<Item> STAR_MOSS_ASTROLABE_CHARM = ITEMS.registerItem("star_moss_astrolabe_charm",
            ddraig.net.entropica.item.biome50.StarMossAstrolabeCharmItem::new);
    public static final RegistrySupplier<BlockItem> STAR_DEW_CONDENSER_ITEM = ITEMS.registerItem("star_dew_condenser",
            properties -> new ddraig.net.entropica.item.biome50.StarDewCondenserBlockItem(
                    ModBlocks.STAR_DEW_CONDENSER.get(), properties.useBlockDescriptionPrefix()));
    public static final RegistrySupplier<Item> MIRAGE_DUST = ITEMS.registerItem("mirage_dust", Item::new);
    public static final RegistrySupplier<Item> STARDUST_WHISKERS = ITEMS.registerItem("stardust_whiskers", Item::new);
    public static final RegistrySupplier<Item> ASTRAL_MIRAGE_STALKER_SPAWN_EGG = ITEMS.registerItem("astral_mirage_stalker_spawn_egg",
            properties -> new ddraig.net.entropica.item.ModSpawnEggItem(ModEntityTypes.ASTRAL_MIRAGE_STALKER, properties));

    public static RegistrySupplier<Item> getCelestialJournal(int volume) {
        return switch (volume) {
            case 1 -> CELESTIAL_JOURNAL_VOL1;
            case 2 -> CELESTIAL_JOURNAL_VOL2;
            case 3 -> CELESTIAL_JOURNAL_VOL3;
            case 4 -> CELESTIAL_JOURNAL_VOL4;
            case 5 -> CELESTIAL_JOURNAL_VOL5;
            case 6 -> CELESTIAL_JOURNAL_VOL6;
            case 7 -> CELESTIAL_JOURNAL_VOL7;
            case 8 -> CELESTIAL_JOURNAL_VOL8;
            case 9 -> CELESTIAL_JOURNAL_VOL9;
            case 10 -> CELESTIAL_JOURNAL_VOL10;
            case 11 -> CELESTIAL_JOURNAL_VOL11;
            case 12 -> CELESTIAL_JOURNAL_VOL12;
            default -> CELESTIAL_JOURNAL_VOL13;
        };
    }

}
