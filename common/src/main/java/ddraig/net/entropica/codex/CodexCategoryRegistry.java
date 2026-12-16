package ddraig.net.entropica.codex;

import ddraig.net.entropica.registry.ModBlocks;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class CodexCategoryRegistry {

    public static class CodexNode {
        public final String id;
        public final String title;
        public final String category;
        public final String summary;
        public final String content;
        public final String prerequisiteId;
        public final int requiredTier;
        public final ItemStack icon;
        public final float orbitRadius;
        public final float orbitSpeed;
        public float currentAngle;
        public final boolean isParentHub;

        public CodexNode(String id, String title, String category, String summary, String content,
                         String prerequisiteId, int requiredTier, ItemStack icon,
                         float orbitRadius, float orbitSpeed, float initialAngle, boolean isParentHub) {
            this.id = id;
            this.title = title;
            this.category = category;
            this.summary = summary;
            this.content = content;
            this.prerequisiteId = prerequisiteId;
            this.requiredTier = requiredTier;
            this.icon = icon;
            this.orbitRadius = orbitRadius;
            this.orbitSpeed = orbitSpeed;
            this.currentAngle = initialAngle;
            this.isParentHub = isParentHub;
        }
    }

    public static final List<CodexNode> ALL_NODES = new ArrayList<>();

    static {
        // --- 7 PARENT CATEGORY HUBS arranged in a 360-degree circle (R = 180) ---
        // Hub 1: GETTING STARTED (Top, -90 deg = 4.712 rad)
        float a_start = (float) (-Math.PI / 2.0);
        // Hub 2: ENVIRONMENT & NATURE (Top-Right, ~-25 deg = 5.85 rad)
        float a_env = (float) (-Math.PI * 0.15);
        // Hub 3: MAGIC (Bottom-Right, ~25 deg = 0.44 rad)
        float a_magic = (float) (Math.PI * 0.15);
        // Hub 4: MULTIBLOCKS (Bottom-Right/Center, ~75 deg = 1.31 rad)
        float a_multi = (float) (Math.PI * 0.42);
        // Hub 5: MACHINERY (Bottom-Left/Center, ~125 deg = 2.18 rad)
        float a_mach = (float) (Math.PI * 0.70);
        // Hub 6: MATERIA (Bottom-Left, ~165 deg = 2.88 rad)
        float a_mat = (float) (Math.PI * 0.92);
        // Hub 7: MATERIALS (Left, 180 deg = PI rad)
        float a_ing = (float) (Math.PI * 1.15);

        // ==========================================
        // 1. GETTING STARTED (Green Ring)
        // ==========================================
        ALL_NODES.add(new CodexNode(
                "hub_getting_started", "GETTING STARTED", "GETTING STARTED",
                "Introduction to the principles of Entropica, Materia extraction, and Runic Scribing.",
                "Overview & Description:\n" +
                "Welcome to Entropica. The world is alive with latent elemental Essences and pressure-driven Materia currents.\n\n" +
                "Origin & Obtaining:\n" +
                "Craft your first Arkanist Monocle using Glass Panes and a Rune of Ansuz, or assemble a Crucible to extract raw elemental essences.\n\n" +
                "Crafting Uses:\n" +
                "Unlocks early Crucible extractions, alloy metallurgy, and Runic Scribing engines.\n\n" +
                "Special Properties:\n" +
                "Observing the environment with an Arkanist Monocle reveals active Essence Nodes and atmospheric pressure lines.",
                null, 0, new ItemStack(Items.COMPASS),
                180f, 0.0f, a_start, true
        ));

        ALL_NODES.add(new CodexNode(
                "getting_started_primer", "Technomantic Primer", "GETTING STARTED",
                "Basic principles of Entropica.",
                "Overview & Description:\n" +
                "Technomantics merges physical thermodynamics with ancient Elder Futhark runic symbolism.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted using a standard Book and refined Viscanite dust at a crafting table.\n\n" +
                "Crafting Uses:\n" +
                "Serves as the foundational reference manual for all elemental transmutations.\n\n" +
                "Special Properties:\n" +
                "Resonates in the presence of latent elemental Essences, displaying ambient aura densities.",
                "hub_getting_started", 0, new ItemStack(Items.BOOK),
                260f, 0.0f, a_start, false
        ));

        // ==========================================
        // 2. MATERIALS (Orange Ring)
        // ==========================================
        ALL_NODES.add(new CodexNode(
                "hub_materials", "MATERIALS", "MATERIALS",
                "Ores, crystals, and fauna materials of Entropica.",
                "Overview & Description:\n" +
                "An overview of the rich mineral wealth, biological pelts, and crystal formations of Entropica.\n\n" +
                "Origin & Obtaining:\n" +
                "Extracted from mountain strata, geothermal crystal geodes, and indigenous fauna.\n\n" +
                "Crafting Uses:\n" +
                "Form the core components for Arcanite alloys, Viscanite conduits, and Grot insulation.",
                null, 0, new ItemStack(Items.IRON_PICKAXE),
                180f, 0.0f, a_ing, true
        ));

        ALL_NODES.add(new CodexNode(
                "materials_ores", "Ores & Metallurgy", "MATERIALS",
                "Arcanite, Resonite, and Viscanite ore metallurgy.",
                "Overview & Description:\n" +
                "Elemental ores embedded within subterranean stone strata, glowing faintly with latent energetic veins.\n\n" +
                "Origin & Obtaining:\n" +
                "Mined deep underground in mountain biomes and deepslate layers using any pickaxe.\n\n" +
                "Crafting & Synthesis:\n" +
                "Smelt raw Arcanite ore in a furnace, or combine Iron with Viscanite dust in a Crucible.\n\n" +
                "Crafting Uses:\n" +
                "Forged into Arcanite Plating, Vapor-Pneumatic Pipes, and heavy machine frames.\n\n" +
                "Special Properties:\n" +
                "High thermal resistance and exceptional Materia pressure flow conductivity.",
                "hub_materials", 0, new ItemStack(Items.RAW_IRON),
                280f, 0.0f, a_ing - 0.25f, false
        ));

        ALL_NODES.add(new CodexNode(
                "materials_crystals", "Crystals & Geodes", "MATERIALS",
                "Aeterium, Ignisite, Mortisite, and Viscanite crystal structures.",
                "Overview & Description:\n" +
                "Vibrant crystalline formations growing in geothermal veins. Viscanite shimmers with electric blue light, while Resonite vibrates with kinetic warmth.\n\n" +
                "Origin & Obtaining:\n" +
                "Found growing on Budding Crystal blocks inside deep geodes, or harvested from mineral clusters.\n\n" +
                "Crafting Uses:\n" +
                "Used to craft liquid conduits, Resonite Stators, Voltaic Conduits, and Shimmering Foci.\n\n" +
                "Special Properties:\n" +
                "Viscanite conducts liquid Materia without thermal decay; Resonite stabilizes high-torque machinery.",
                "hub_materials", 0, new ItemStack(Items.EMERALD),
                290f, 0.0f, a_ing, false
        ));

        ALL_NODES.add(new CodexNode(
                "materials_blessing_shard", "Materia Blessing Shard", "MATERIALS",
                "Resonant crystal fragments harvested from Materia Blessings.",
                "Overview & Description:\n" +
                "Radiant gem fragments chipped from larger Materia Blessing formations. They pulse with vibrant color depending on nearby energy sources.\n\n" +
                "Origin & Obtaining:\n" +
                "Obtained by shattering natural floating Materia Blessing crystals (yields 4-12 shards).\n\n" +
                "Crafting Uses:\n" +
                "Essential catalyst component used in Tier 2 Magic Circle rituals to synthesize Materia Blessing crystals.\n\n" +
                "Special Properties:\n" +
                "Dynamically shifts color to match the dominant Materia of nearby Essence Nodes, Entropic Cores, or regional biomes.",
                "materials_crystals", 1, new ItemStack(ModItems.MATERIA_BLESSING_SHARD.get()),
                370f, 0.0f, a_ing + 0.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "materials_fauna", "Fauna Materials", "MATERIALS",
                "Grot hides, Veil pelts, and Ovis wool.",
                "Overview & Description:\n" +
                "Tough pelts, dense hides, and wool harvested from indigenous fauna.\n\n" +
                "Origin & Obtaining:\n" +
                "Harvested from Grots, Veil Foxes, and Ovis wandering regional biomes.\n\n" +
                "Crafting Uses:\n" +
                "Provides essential thermal and pressure insulation for high-pressure conduits and armors.\n\n" +
                "Special Properties:\n" +
                "Resistant to high-pressure Materia gas leaks.",
                "hub_materials", 0, new ItemStack(Items.LEATHER),
                280f, 0.0f, a_ing + 0.05f, false
        ));

        ALL_NODES.add(new CodexNode(
                "materials_amber_chunk", "Amber Chunk", "MATERIALS",
                "Raw resin crystals harvested by stripping bark from Amber Logs or Amber Wood.",
                "Overview & Description:\n" +
                "Raw crystalline amber resin harvested from Amber-Wood trees.\n\n" +
                "Origin & Obtaining:\n" +
                "Drops in-world when stripping the bark off Amber Logs or Amber Wood using an Axe.\n\n" +
                "Crafting Uses:\n" +
                "Used in alchemical distils, wand foci, arcana book binding, and crystal alchemy.\n\n" +
                "Special Properties:\n" +
                "Contains concentrated golden resin essence.",
                "hub_materials", 0, new ItemStack(ModItems.AMBER_CHUNK.get()),
                300f, 0.0f, a_ing + 0.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "materials_petrified_wood", "Petrified Log & Petrified Wood", "MATERIALS",
                "Mineralized desert stone logs and six-sided bark pillars formed when Arid Materia petrifies unstrippable timber.",
                "Overview & Description:\n" +
                "Ancient timber completely mineralized into dense, non-flammable desert sandstone veined with warm taupe and quartz seams. Petrified Logs display concentric fossilized agate growth rings on their cut ends, while Petrified Wood wraps silicified stone bark around all six faces.\n\n" +
                "Origin & Obtaining:\n" +
                "Formed by scouring or transmuting unstrippable logs and bark wood—timber varieties that lack any stripped wood form—with Arid Materia using a Sandblast Blunderbuss Wave cone or channeled Petrofaction & Desiccation (barked logs strip normally once, and already-stripped logs remain untouched). Requires a Pickaxe to harvest intact.\n\n" +
                "Crafting Uses:\n" +
                "Arrange 4 Petrified Logs in a 2x2 grid to craft 3 six-sided Petrified Wood pillars for fireproof desert masonry, columns, and sanctum framing.\n\n" +
                "Special Properties:\n" +
                "Stone-hard and completely immune to fire spread, lava burning, and furnace combustion.",
                "hub_materials", 0, new ItemStack(ModBlocks.PETRIFIED_LOG.get()),
                300f, 0.0f, a_ing + 0.35f, false
        ));


        ALL_NODES.add(new CodexNode(
                "materials_glassworking", "Aesthetic Glassworking & Tinting", "MATERIALS",
                "Crystal-clear tinted glass in 10 architectural shapes with live Materia color shifting and cauldron washing.",
                "Overview & Description:\n" +
                "Intricately crafted architectural glass featuring crystal-clear centers with decorative frame bevels, grid lines, and glare highlights.\n\n" +
                "Origin & Obtaining:\n" +
                "Fabricated at a crafting table using Clear Base Glass and elemental dyes, or tinted using diluted Materia pools.\n\n" +
                "Crafting Uses:\n" +
                "Available in 10 shape variants including Full Blocks, Slabs, Vertical Slabs, Quarter Slabs, Stairs, Walls, Panes, Trapdoors, and Doors.\n\n" +
                "Special Properties:\n" +
                "100% transparent centers; can be washed back to Clear Base Glass by right-clicking onto Water Cauldrons.",
                "hub_materials", 0, new ItemStack(Items.GLASS),
                300f, 0.0f, a_ing - 0.35f, false
        ));

        // ==========================================
        // 3. MATERIA (Cyan Ring)
        // ==========================================
        ALL_NODES.add(new CodexNode(
                "hub_materia", "MATERIA", "MATERIA",
                "Essence Tiers T1-T6, logistics, and pressure conduits.",
                "Overview & Description:\n" +
                "Materia is the fundamental energetic fluid of Entropica, existing in liquid (Liquida) and gas (Fumus) states.\n\n" +
                "Origin & Obtaining:\n" +
                "Extracted via Crucibles, Materia Pumps, or distilled in Alchemical Stills.\n\n" +
                "Crafting Uses:\n" +
                "Powers technomantic machinery, magic circle rituals, and spellcrafting foci.",
                null, 0, new ItemStack(Items.BEACON),
                180f, 0.0f, a_mat, true
        ));

        ALL_NODES.add(new CodexNode(
                "materia_essences", "Essence Tiers & Ampoules", "MATERIA",
                "Categorization of T1-T6 Essences.",
                "Overview & Description:\n" +
                "Essences are categorized into 6 primary elemental tiers:\n" +
                "- T1: Vitae & Blood\n" +
                "- T2: Ignis, Aqua, Aer, Terra\n" +
                "- T3: Umbral & Void\n\n" +
                "Origin & Obtaining:\n" +
                "Distilled from flora, ores, and mob drops into glass Ampoules.\n\n" +
                "Crafting Uses:\n" +
                "Fed into Granite Ritual Bowls, Catalyst Receptacles, and spell wands.",
                "hub_materia", 1, new ItemStack(Items.BREWING_STAND),
                280f, 0.0f, a_mat - 0.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "materia_logistics", "Materia Logistics & Pressure", "MATERIA",
                "Pneumatic pipe dynamics and diverters.",
                "Overview & Description:\n" +
                "Conduits and valves for routing Materia Liquida and Fumus throughout factory networks.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted using Arcanite, Viscanite, Copper, and Iron ingots.\n\n" +
                "Crafting Uses:\n" +
                "Connects Materia Pumps, Furnaces, and Synthesizers into automated networks.\n\n" +
                "Special Properties:\n" +
                "Features pressure relief valves, one-way diverters, and pneumatic gates.",
                "hub_materia", 1, new ItemStack(Items.COPPER_INGOT),
                280f, 0.0f, a_mat + 0.15f, false
        ));

        // ==========================================
        // 4. MACHINERY (Red Ring)
        // ==========================================
        ALL_NODES.add(new CodexNode(
                "hub_machinery", "MACHINERY", "MACHINERY",
                "Lathe, Crucible, Scribing Controllers, and Vehicles.",
                "Overview & Description:\n" +
                "Industrial machinery designed to shape alloys, extract essences, and power technomantic devices.\n\n" +
                "Origin & Obtaining:\n" +
                "Assembled using Arcanite frames, gears, pistons, and stators.\n\n" +
                "Crafting Uses:\n" +
                "Produces precision components for advanced magic circles and multiblocks.",
                null, 0, new ItemStack(Items.ANVIL),
                180f, 0.0f, a_mach, true
        ));

        ALL_NODES.add(new CodexNode(
                "workstations_lathe", "Eidolic Lathe & Crucible", "MACHINERY",
                "Precision machinery for turning raw metals.",
                "Overview & Description:\n" +
                "The Eidolic Lathe precision-shapes Arcanite ingots into gears, stators, and fine filaments.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted using Anvils, Viscanite Gears, and Arcanite Plating.\n\n" +
                "Crafting Uses:\n" +
                "Turns raw metal ingots into precision technomantic components.",
                "hub_machinery", 1, new ItemStack(Items.ANVIL),
                280f, 0.0f, a_mach, false
        ));

        ALL_NODES.add(new CodexNode(
                "machinery_custom_wood_chests", "Elemental Wood Chests", "MACHINERY",
                "Color-coded wooden storage containers crafted from native Entropica wood species.",
                "Overview & Description:\n" +
                "Specially crafted wooden storage chests matching the distinct timber grain and color palette of Entropica's 10 native wood species.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted in a 3x3 crafting grid using 8 matching Planks of any specific wood type (Pyre-Ash Cedar, Abyssal Spore-Cypress, Starlight Aether-Birch, Blood-Root Iron-Oak, Astral-Veil Willow, Void-Blight Mangrove, Amber, Rubber, Silver Pine, or Materia-Echo).\n\n" +
                "Crafting Uses:\n" +
                "Provides 27 slots of item storage per single chest, and 54 slots when two matching chests are placed adjacent to form a Double Chest.\n\n" +
                "Special Properties:\n" +
                "Features unique colored iron latches and wood-grain staining matching each tree family.",
                "hub_machinery", 0, new ItemStack(ModBlocks.PYRE_ASH_CEDAR_CHEST.get()),
                310f, 0.0f, a_mach + 0.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "machinery_custom_wood_barrels", "Elemental Wood Barrels", "MACHINERY",
                "Compact storage barrels crafted from native Entropica wood species with distinct open/closed states.",
                "Overview & Description:\n" +
                "Sturdy wooden storage barrels crafted to match the unique timber grain, reinforcement hoops, and coloration of Entropica's 10 native wood species.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted in a crafting table using 6 Planks and 2 Slabs of any specific wood species (Pyre-Ash Cedar, Abyssal Spore-Cypress, Starlight Aether-Birch, Blood-Root Iron-Oak, Astral-Veil Willow, Void-Blight Mangrove, Amber, Rubber, Silver Pine, or Materia-Echo).\n\n" +
                "Crafting Uses:\n" +
                "Provides 27 slots of compact item storage that can be opened even when solid blocks are placed directly above it.\n\n" +
                "Special Properties:\n" +
                "Features directional placement in all 6 orientations and dynamic open/closed top textures with custom wood-grain banding.",
                "hub_machinery", 0, new ItemStack(ModBlocks.PYRE_ASH_CEDAR_BARREL.get()),
                310f, 0.0f, a_mach + 0.35f, false
        ));

        ALL_NODES.add(new CodexNode(
                "machinery_gravitational_anchor", "Gravitational Anchor", "MACHINERY",
                "Spatial field projector supporting Zero-G, Lunar, Inversion, Singularity, Repulsor, and Tidal modes.",
                "Overview & Description:\n" +
                "The Gravitational Anchor is a celestial field emitter encased in heavy brass plating. It manipulates local spacetime to establish customizable gravitational perimeters for research chambers and orbital habitats.\n\n" +
                "Origin & Obtaining:\n" +
                "Assembled using Arcanite Plating, Brass Ingots, and resonant Astral Crystals.\n\n" +
                "Operational Modes:\n" +
                "Right-clicking cycles between 6 distinct operational modes: Zero-G Chamber, Lunar Pavilion, Graviton Inversion, Singularity Well, Repulsor Dome, and Tidal Pulse.\n\n" +
                "Special Properties:\n" +
                "Displays floating holographic telemetry and can be toggled or locked using redstone signals.",
                "hub_machinery", 0, new ItemStack(ModItems.GRAVITATIONAL_ANCHOR_ITEM.get()),
                360f, 0.0f, a_mach - 0.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "machinery_gravity_center", "Gravity Center Core", "MACHINERY",
                "Omnidirectional point-gravity well powered by Materia Fumus via Vapor Pneumatic Pipes.",
                "Overview & Description:\n" +
                "An advanced celestial gravity core that exerts a true spherical point-gravity field. Entities in its orbit are drawn toward the center, allowing 360-degree walking around floating planetoids and asteroid habitats.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted by infusing a Gravitational Anchor with Astral Crystals and Arcanite Plating.\n\n" +
                "Fuel & Connections:\n" +
                "Connects directly to Vapor Pneumatic Pipes on all six faces, consuming 1 mB of Materia Fumus vapor every 2 seconds.\n\n" +
                "Planetary Inversion:\n" +
                "When travelers cross below the core's equator, their orientation smoothly inverts by 180 degrees, allowing seamless walking on the underside of celestial bodies.",
                "machinery_gravitational_anchor", 0, new ItemStack(ModItems.GRAVITY_CENTER_ITEM.get()),
                440f, 0.0f, a_mach - 0.22f, false
        ));

        ALL_NODES.add(new CodexNode(
                "machinery_tidal_pulse_resonator", "Tidal Pulse Resonator", "MACHINERY",
                "Cyclic celestial resonator pulsing rhythmic gravity tides.",
                "Overview & Description:\n" +
                "A standalone tuning resonator equipped with 4 vibrating brass prongs that project rhythmic gravitational waves across an area.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted with Brass Ingots, Astral Crystals, Arcanite Plating, and a Gravitational Anchor.\n\n" +
                "Respiration Cycle:\n" +
                "Operates on a continuous 4-second cycle: 3 seconds of gentle lunar float followed by a 1-second heavy downward gravity slam.\n\n" +
                "Redstone Control:\n" +
                "Can be toggled by hand or locked into pause using redstone wire signals.",
                "machinery_gravitational_anchor", 0, new ItemStack(ModItems.TIDAL_PULSE_RESONATOR_ITEM.get()),
                440f, 0.0f, a_mach - 0.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "machinery_graviton_soles", "Graviton Soles & Gear", "MACHINERY",
                "Pneumatic boots and Curios gear for 360-degree surface walking, wall climbing, and fall negation.",
                "Overview & Description:\n" +
                "Engineered footwear equipped with micro-graviton magnets that interface with block surfaces.\n\n" +
                "Wall Traversal:\n" +
                "Walking forward into a wall climbs up at 0.26 m/s, moving backward descends at 0.22 m/s, and crouching locks you in place with zero slipping.\n\n" +
                "Ceiling & Corner Wrapping:\n" +
                "Touching a ceiling inverts gravity with a smooth 180-degree camera roll. Crouching off block ledges smoothly wraps your footing around corners.\n\n" +
                "Curios Support:\n" +
                "Fits seamlessly in the Curios feet accessory slot, completely negating all kinetic fall damage.",
                "hub_machinery", 0, new ItemStack(ModItems.GRAVITON_SOLES.get()),
                360f, 0.0f, a_mach + 0.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "graviton_bouncepad", "Graviton Bouncepad", "MACHINERY",
                "Omnidirectional kinetic launch pad utilizing localized anti-gravity impulses with fall-damage immunity and redstone scaling.",
                "Overview & Description:\n" +
                "The Graviton Bouncepad is a compact technomantic kinetic propulsion machine encased in heavy Arcanite plating. When stepped upon by players, mobs, or propelled objects, it instantly neutralizes incoming kinetic energy and discharges an upward anti-gravitational shockwave.\n\n" +
                "Origin & Obtaining:\n" +
                "Assembled in a crafting table using a Heavy Weighted Pressure Plate, Slime Block, and Arcanite Ingots.\n\n" +
                "Kinetic Mechanics:\n" +
                "▪ Omnidirectional Mounting: Can be placed flush against floors, vertical walls, or suspended overhead from ceilings, adapting its launch orientation accordingly.\n" +
                "▪ Gravity-Relative Upward Launch: Reads local gravity (including inverted, lunar, or planetary gravity wells) and launches travelers in their relative upward direction.\n" +
                "▪ Redstone Strength Scaling: Connecting redstone dust scales the launch boost smoothly from signal 0 (base bounce) up to signal 15 (maximum high-speed launch).\n\n" +
                "Special Properties:\n" +
                "Grants complete kinetic fall damage immunity on landing, preventing injury regardless of launch velocity or fall height. Synergizes with Graviton Soles and Forcefield Barriers for advanced traversal courses.",
                "hub_machinery", 0, new ItemStack(ModBlocks.GRAVITON_BOUNCEPAD.get()),
                280f, 0.0f, a_mach - 0.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "machinery_geyser_draft_bellows", "Geyser-Draft Bellows & Geothermal Conduction", "MACHINERY",
                "Three-tier pleated Vapor-Mist Pelt steam bellows (Arcanite 384, Resonite 576, Viscanite 832) plus Geyser Spout & Sinter automation.",
                "Overview & Description:\n" +
                "Forged from Vapor-Mist Pelts, Geyser Sinter nozzles, and tiered technomantic alloys, Geyser-Draft Bellows harness pressurized Vapor and Aura Materia for vertical mountain mobility, crowd control, lava cooling, and intact botanical shearing.\n\n" +
                "Three Alloy Durability & Pressure Tiers:\n" +
                "▪ Arcanite Geyser-Draft Bellows (384 Durability, 1.00x Multiplier): Crafted from 2x Planks, 2x Vapor-Mist Pelt, 1x Iron Ingot, and 2x Arcanite Ingot.\n" +
                "▪ Resonite Geyser-Draft Bellows (576 Durability, 1.15x Multiplier): Crafted from 2x Planks, 2x Vapor-Mist Pelt, 1x Geyser Sinter, and 2x Resonite Ingot.\n" +
                "▪ Viscanite Geyser-Draft Bellows (832 Durability, 1.30x Multiplier): Master-grade bellows crafted from 2x Planks, 2x Vapor-Mist Pelt, 1x Viscanite Ingot, and 2x Copper Ingot.\n\n" +
                "Dual-Angle Steam Mechanics & Geothermal Automation:\n" +
                "▪ Portable Geyser Jump (Aim Down >= 48 deg + Right-Click): Discharges a warm updraft beneath your boots (scaled by alloy tier) with 4 seconds of Slow Falling (1.75s cooldown, 1 durability).\n" +
                "▪ Forward Steam Cone & Basalt Cooling (Aim Forward + Right-Click): Blasts a 6.5-block steam cone (scaled by alloy tier) that knocks back and blinds hostile monsters, clears fire and freeze on allies, and cools Lava blocks into Smooth Basalt (1.25s cooldown, 1 durability), while also harvesting lichens, ferns, vines, and blossoms intact like Shears.\n" +
                "▪ Geyser Spout & Geyser Sinter Conduction: Geyser Spouts output Comparator pressure signals (15 erupting / 4 simmering) and erupt continuously when Redstone-powered, while contiguous Geyser Sinter conducts geothermal steam horizontally up to 3 blocks to run Vapor Condensers.",
                "hub_machinery", 1, new ItemStack(ModItems.VISCANITE_GEYSER_BELLOWS.get()),
                340f, 0.0f, a_mach + 0.48f, false
        ));



        // ==========================================
        // 5. MULTIBLOCKS (Yellow Ring)
        // ==========================================
        ALL_NODES.add(new CodexNode(
                "hub_multiblocks", "MULTIBLOCKS", "MULTIBLOCKS",
                "Runic Scribing Engine 3x3x3, Focal Pedestal, and Fission Reactor.",
                "Overview & Description:\n" +
                "Large modular structures built in-world to handle high-tier transmutations.\n\n" +
                "Origin & Obtaining:\n" +
                "Assembled block-by-block using core blocks, plating, and structural bricks.",
                null, 0, new ItemStack(Items.CRAFTING_TABLE),
                180f, 0.0f, a_multi, true
        ));

        ALL_NODES.add(new CodexNode(
                "multiblock_scribing_engine", "Runic Scribing Engine (3x3x3)", "MULTIBLOCKS",
                "3x3x3 multiblock for stamping arcane runes.",
                "Overview & Description:\n" +
                "A heavy 3x3x3 multiblock anvil machine featuring a central stamping piston and runic conduits.\n\n" +
                "Origin & Obtaining:\n" +
                "Constructed in-world using a Viscanite Synthesizer base, Arcanite Plating, and Arcane Bricks.\n\n" +
                "Crafting Uses:\n" +
                "Stamps raw slate into Elder Futhark active runes (Fehu, Uruz, Gebo, Eihwaz, etc.).\n\n" +
                "Special Properties:\n" +
                "Requires pressure-driven Materia Fumus to actuate the stamping piston.",
                "hub_multiblocks", 2, new ItemStack(Items.CRAFTING_TABLE),
                280f, 0.0f, a_multi - 0.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "multiblock_fission_reactor", "Materia Fission Reactor", "MULTIBLOCKS",
                "High-tier reactor splitting compound Materia.",
                "Overview & Description:\n" +
                "An advanced containment reactor designed to split complex compound Essences back into base elements.\n\n" +
                "Origin & Obtaining:\n" +
                "Constructed using Orbis Cells, Arcanite Plating, and Heavy Valves.\n\n" +
                "Special Properties:\n" +
                "Generates high kinetic output while processing compound Materia.",
                "hub_multiblocks", 3, new ItemStack(Items.NETHER_STAR),
                280f, 0.0f, a_multi + 0.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "multiblock_grand_observatory", "Grand Circular Astral Observatory (7x7x6)", "MULTIBLOCKS",
                "Monumental astronomical dome with 5x5 mirror pool and 32x cosmic magnification.",
                "Overview & Description:\n" +
                "A monumental 7x7x6 architectural complex designed for deep-sky cosmic observation, singularity tracking, and large-scale starlight collection.\n\n" +
                "Origin & Obtaining:\n" +
                "Constructed from 25 Astral Mirror Blocks (5x5 pool), 20 Engraved Astral Slate, 16 Astral Marble Bricks, 8 Starlight Pillars, 8 Astral Marble Walls, 4 cardinal Refractive Astral Lenses, and 1 Celestial Armillary Controller.\n\n" +
                "Crafting Uses:\n" +
                "Unlocks the Celestial Armillary Controller (32x cosmic magnification) and feeds multiple high-tier optical conduits.\n\n" +
                "Special Properties:\n" +
                "Can be projected as a 3D translucent in-world ghost template using the Astrolabe.",
                "hub_multiblocks", 3, new ItemStack(ModBlocks.CELESTIAL_ARMILLARY_CONTROLLER.get()),
                360f, 0.0f, a_multi - 0.05f, false
        ));

        ALL_NODES.add(new CodexNode(
                "multiblock_modular_astral_altar", "Modular Astral Altar (7x7x7)", "MULTIBLOCKS",
                "Harmonic resonance ritual crafting grid for starlight transmutation.",
                "Overview & Description:\n" +
                "A 7x7x7 modular ritual platform designed for high-tier starlight item synthesis and constellation infusions.\n\n" +
                "Origin & Obtaining:\n" +
                "Constructed with 33 Astral Marble Bricks, 20 Engraved Astral Slate, 16 Resonance Pylons, 8 Attunement Pedestals, 1 Focal Lens Mount, and 1 central Astral Altar Core.\n\n" +
                "Crafting Uses:\n" +
                "Infuses Resplendent Prisms, Mantles of the Stars, and high-purity Astral Crystal Tools.\n\n" +
                "Special Properties:\n" +
                "Maintains persistent starlight focus during daylight hours if initialized under a clear night sky.",
                "hub_multiblocks", 2, new ItemStack(ModBlocks.ASTRAL_ALTAR_CORE.get()),
                360f, 0.0f, a_multi + 0.05f, false
        ));

        ALL_NODES.add(new CodexNode(
                "multiblock_astral_collection_altar", "Astral Collection Altar (5x5x3)", "MULTIBLOCKS",
                "Starlight Collector Plinth with socketed Astral Crystal and beam forwarding.",
                "Overview & Description:\n" +
                "A 5x5x3 celestial gathering plinth designed to capture cosmic starlight through an inscribed Astral Crystal and beam collimated energy into Altars or Lenses.\n\n" +
                "Origin & Obtaining:\n" +
                "Built from 8 Chiseled Astral Marble cornerstones, 8 Engraved Astral Slate border slabs, 9 Astral Mirror Blocks (3x3 pool), 1 central Starlight Pillar, and 1 Astral Collector on top.\n\n" +
                "Collector Cannibalization & Chaining:\n" +
                "Collection Altars can be linked directly into other Collection Altars. When chained, the downstream collector cannibalizes the upstream flux, compounding the starlight stream.\n\n" +
                "Special Properties:\n" +
                "Right-click with an Astral Crystal to socket. Use the Astral Linking Wand to configure target coordinates.",
                "multiblock_modular_astral_altar", 2, new ItemStack(ModBlocks.ASTRAL_COLLECTOR.get()),
                440f, 0.0f, a_multi + 0.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "multiblock_master_astral_altar", "Master Astral Altar Network (11x11x7)", "MULTIBLOCKS",
                "Monumental 11x11x7 ritual matrix with 12 pedestals, corner lens receivers, and multi-spectral cascade.",
                "Overview & Description:\n" +
                "The pinnacle of celestial architecture, the 11x11x7 Master Astral Altar integrates 4 tall corner collector towers with an overhead concave lens ring and focal apex.\n\n" +
                "Origin & Obtaining:\n" +
                "Constructed from 65 Astral Marble Bricks, 36 Engraved Astral Slate, 24 Starlight Pillars, 12 Attunement Pedestals, 4 Refractive Astral Lenses, 1 Focal Lens Mount, and 1 central Astral Altar Core.\n\n" +
                "Multi-Beam Spectral Cascade:\n" +
                "Receives multiple incoming starlight beams from surrounding Astral Collection Altars. Overhead apex focuses a prismatic spectrum of colored starlight rays onto the central crystal and pedestals.\n\n" +
                "Special Properties:\n" +
                "Accelerates crystal growth up to 10x and unlocks Master tier celestial transmutations.",
                "multiblock_modular_astral_altar", 3, new ItemStack(ModBlocks.ASTRAL_ALTAR_CORE.get()),
                440f, 0.0f, a_multi - 0.10f, false
        ));

        // ==========================================
        // 6. ENVIRONMENT & NATURE (Lime Green Ring)
        // ==========================================
        ALL_NODES.add(new CodexNode(
                "hub_environment", "ENVIRONMENT & NATURE", "ENVIRONMENT & NATURE",
                "Biomes, Flora, and Fauna of Entropica.",
                "Overview & Description:\n" +
                "Explore the natural ecosystems of Entropica, including floating crystal blessings, unique flora, and mob mutations.",
                null, 0, new ItemStack(Items.OAK_SAPLING),
                180f, 0.0f, a_env, true
        ));

        ALL_NODES.add(new CodexNode(
                "env_biomes", "Biomes & Environments", "ENVIRONMENT & NATURE",
                "Polar shelves, alpine ridges, steaming hot springs, and shadowy rifts.",
                "Overview & Description:\n" +
                "Regional biomes across the Overworld and Nether are steeped in distinct ambient Materia currents—shaping frozen shelves, alpine valleys, geothermal hot springs, misty moorlands, and volcanic depths.\n\n" +
                "Origin & Obtaining:\n" +
                "Explored naturally throughout the Overworld and Nether.\n\n" +
                "Atmosphere & Visual Settings:\n" +
                "Many regions feature rolling ground mist, aurora or eclipse skies, reflective waters, and billowing geyser steam plumes. If you ever want thicker or lighter fog, water reflections, sky phenomena, or individual biome toggles, you can adjust them any time in Entropica's Biome Settings menu.",
                "hub_environment", 0, new ItemStack(Items.GRASS_BLOCK),
                280f, 0.0f, a_env - 0.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_materia_blessing", "Materia Blessing Crystal", "ENVIRONMENT & NATURE",
                "Natural 2x2x3 floating crystal attunement phenomenon.",
                "Overview & Description:\n" +
                "A monolithic floating faceted crystal (2x2x3 structure) that hovers softly and bobs in mid-air, radiating soothing ambient light.\n\n" +
                "Origin & Obtaining:\n" +
                "Found naturally floating in ancient biomes, or synthesized via a Tier 2 Magic Circle.\n\n" +
                "Crafting & Synthesis:\n" +
                "▪ Standard (Eihwaz): 4x Materia Blessing Shards, Rune of Unity (Eihwaz), 200 Materia.\n" +
                "▪ Harmonic Discount (Gebo): 4x Materia Blessing Shards, Rune of Gift (Gebo), 180 Materia (10% off).\n\n" +
                "Crafting Uses:\n" +
                "Shatters into 3-5 Materia Blessing Shards when broken.\n\n" +
                "Special Properties:\n" +
                "▪ Attunes directly to the nearest Essence Node or Entropic Core within 64 blocks, reflecting its colors.\n" +
                "▪ Grants Night Vision & passive healing (+1 HP every 2 seconds) to players within 16 blocks.\n" +
                "▪ Automatically feeds nearby Granite Ritual Bowls with Weak Essence every 5 seconds (8-block range).",
                "env_biomes", 1, new ItemStack(ModBlocks.MATERIA_BLESSING.get()),
                360f, 0.0f, a_env - 0.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_greater_materia_blessing", "Greater Materia Blessing", "ENVIRONMENT & NATURE",
                "Grand 3x3x4 branching crystal cluster formation.",
                "Overview & Description:\n" +
                "A grand 3x3x4 crystal cluster featuring a towering central gem surrounded by branching satellite crystal spires.\n\n" +
                "Origin & Obtaining:\n" +
                "Rare natural formation in high-energy biomes, or synthesized via a Tier 2 Magic Circle.\n\n" +
                "Crafting & Synthesis:\n" +
                "▪ Standard (Eihwaz): 7x Materia Blessing Shards, Rune of Unity (Eihwaz), 400 Materia.\n" +
                "▪ Harmonic Discount (Gebo): 7x Materia Blessing Shards, Rune of Gift (Gebo), 360 Materia (10% off).\n\n" +
                "Crafting Uses:\n" +
                "Shatters into 6-8 Materia Blessing Shards when broken.\n\n" +
                "Special Properties:\n" +
                "▪ Grants Regeneration I & passive healing (+2 HP every 2 seconds) within 24 blocks.\n" +
                "▪ Rapidly feeds nearby Granite Ritual Bowls with Weak Essence every 3 seconds (12-block range).\n" +
                "▪ Emits Light Level 12.",
                "env_materia_blessing", 2, new ItemStack(ModBlocks.GREATER_MATERIA_BLESSING.get()),
                440f, 0.0f, a_env - 0.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_blue_glacier_shelf", "Blue-Glacier Shelf", "ENVIRONMENT & NATURE",
                "Sheer coastal blue-ice cliffs and overhanging shelves saturated with Glacial and Aegis Materia.",
                "Overview & Description:\n" +
                "Blue-Glacier Shelf forms towering coastal cliffs and horizontal terraces of compressed Blue Ice and Packed Ice rising from sea level up to high coastal bluffs under a pale indigo sky, thick coastal haze, horizontally drifting snow, and an overhead Glacial Ice Halo.\n\n" +
                "Environmental Hazards & Materia:\n" +
                "▪ Primary Glacial & Secondary Aegis Materia: Favors Glacial (60%), Aegis (30%), and Frozen (10%) Grots alongside Rime-Back Ovis, Glacial Frost-Cores, and Frost-Tusk Mammots.\n" +
                "▪ Ice Shelf Slipperiness & Aegis Heavy Gravity: Slick Blue Ice and Packed Ice terraces pair with a +15% faster downward fall speed inside the biome while keeping fall damage normal.\n\n" +
                "Native Resources & Landmarks:\n" +
                "Home to embedded Aegis Crystal veins, Rimebloom crevasse flowers, ceiling-hanging Glacial Heart-Roots, Shielding Brambles, and the rare Frost-Veiled Glacial Runic Spire.",
                "env_biomes", 1, new ItemStack(ModBlocks.AEGIS_CRYSTAL_CLUSTER.get()),
                360f, 0.0f, a_env - 0.22f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aegis_crystal", "Aegis Crystals & Linings", "ENVIRONMENT & NATURE",
                "Faceted light-blue crystals, defensive linings, shattering barricades, and projectile-sensing plating.",
                "Overview & Description:\n" +
                "Faceted light-blue Aegis Crystal Blocks sprout 2-stage Aegis Crystals—young Aegis Crystal Buds that mature over time into full Aegis Crystal Clusters—embedded inside the sheer ice cliffs of the Blue-Glacier Shelf and radiating protective Aegis Materia.\n\n" +
                "Origin & Obtaining:\n" +
                "Mine young Aegis Crystal Buds with an Iron Pickaxe or better for 1 Aegis Crystal Shard (or Silk Touch to replant on Aegis Crystal or Blue Ice), and harvest mature Aegis Crystal Clusters for 2-4 Aegis Crystal Shards (4 shards compact into an Aegis Crystal Block).\n\n" +
                "Crafting & Defensive Gear:\n" +
                "▪ Aegis Shielding Lining: Crafted from Glacial Aegis Plates, Aegis Crystal Shards, and Leather; grants passive Resistance I in your inventory or offhand and shields against Runic Spire hypothermia.\n" +
                "▪ Glacial Barricade: 3-charge ice bulwark crafted from Glacial Aegis Plates and Packed Ice that absorbs incoming projectiles and shatters on its third hit in a 3.5-block frost blast (4.0 cold damage + Slowness III).\n" +
                "▪ Conductive Aegis Plating: Forged from Patina Aegis Plates, Copper, and Redstone; emits a 1-second strength-15 redstone pulse whenever struck by a projectile.\n" +
                "▪ Runic Blue Ice & Runed Basalt Pillar: Architectural Spire blocks infused with Aegis Crystal Shards.",
                "env_biome_blue_glacier_shelf", 1, new ItemStack(ModItems.AEGIS_CRYSTAL_SHARD.get()),
                440f, 0.0f, a_env - 0.18f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spire_structure_1", "Frost-Veiled Glacial Runic Spire", "ENVIRONMENT & NATURE",
                "Rare 18x18x45 hexagonal Blue-Ice tower housing the Frost Scriptorium, waterfall Runic Vault, and Aegis Crystal apex.",
                "Overview & Description:\n" +
                "Rising 45 blocks above the Blue-Glacier Shelf, this tapering hexagonal tower of Blue Ice, Packed Ice flying buttresses, Runed Basalt Pillars, and Silver Pine scaffolding is crowned by a floating Aegis Crystal prism.\n\n" +
                "Chambers & Secrets:\n" +
                "▪ Upper Frost Scriptorium: Glowing Runic Blue Ice study lined with lecterns, ice benches, and a relic treasure chest.\n" +
                "▪ Sunken Waterfall Runic Vault: Hidden behind a ground-floor waterfall curtain, featuring Rimebloom-lined Blue Ice floors, a narrow safe Stone Brick walkway, and tripwire/pressure-plate dispensers loaded with Splash Potions of Freezing and Slowness.\n" +
                "▪ Spire Relics & Aegis Summit: Chests contain the rare Glacial Focus Lens alongside Rimebloom Petals, Glacial Heart-Roots, Packed Ice, and precious metals beneath the glowing Aegis Crystal summit.\n\n" +
                "Interior Hypothermia:\n" +
                "Unprotected explorers inside the Spire suffer 1 heart of freezing hypothermia every 5 seconds unless carrying Aegis or Cryo frost protection (Cryo-Insulated Armor, Aegis Shielding Lining, or Thermal Insulated Blanket).",
                "env_biome_blue_glacier_shelf", 2, new ItemStack(ModBlocks.AEGIS_CRYSTAL_BLOCK.get()),
                440f, 0.0f, a_env - 0.28f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_auroral_skerries", "Auroral Skerries", "ENVIRONMENT & NATURE",
                "Steaming polar archipelago of flat black-gravel islets, warm teal channels, Glimmer-Ice shores, and emerald auroras.",
                "Overview & Description:\n" +
                "Auroral Skerries scatters low, flat volcanic Coarse Gravel islets across warm teal geothermal channels bordered by glowing Glimmer-Ice shelves beneath shimmering emerald-green night auroras and rising white steam.\n\n" +
                "Environmental Hazards & Materia:\n" +
                "▪ Primary Aurora & Secondary Vapor Materia: Favors Aurora (55%), Vapor (35%), and Glacial (10%) Grots alongside drifting Aurora Jellies and roaming Frost-Tusk Mammots.\n" +
                "▪ Dense Steam Fog (12 Blocks): Thick geothermal steam cuts visibility down to roughly 12 blocks unless you hold a torch, lantern, or glowing Materia light source (+18 blocks of fog relief).\n\n" +
                "Native Resources & Landmarks:\n" +
                "Home to underwater bubbling steam vents, Glimmer-Ice shorelines, Auroral Feather-Moss carpets, Mist-Veil Ferns, ice-melting Auroral Lily-Pads, and the circular Auroral Wellspring sanctuary.",
                "env_biomes", 1, new ItemStack(ModBlocks.GLIMMER_ICE.get()),
                375f, 0.0f, a_env - 0.48f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_glimmer_ice", "Glimmer-Ice & Coarse Gravel", "ENVIRONMENT & NATURE",
                "Glowing shoreline aurora ice, shimmering Aurora Dust, Auroral Spectral Dye, and dark volcanic Coarse Gravel.",
                "Overview & Description:\n" +
                "Along the steaming water channels of the Auroral Skerries, Aurora Materia crystallizes into translucent Glimmer-Ice (Light Level 10) banded with gold, pink, and emerald light alongside flat islets of gravity-affected basalt-black Coarse Gravel.\n\n" +
                "Origin & Obtaining:\n" +
                "▪ Glimmer-Ice & Aurora Dust: Harvest Glimmer-Ice intact with Silk Touch, or break it normally to collect 2-3 shimmering Aurora Dust. Packed Ice surrounded by 4 Aurora Dust reforms Glimmer-Ice, and 1 Glimmer-Ice breaks down into 2 Aurora Dust.\n" +
                "▪ Coarse Gravel: Dug across skerries islets with a shovel, or mixed from 2 Gravel and 2 Basalt (yields 4 Coarse Gravel).\n\n" +
                "Crafting Uses:\n" +
                "Aurora Dust combines with Glow Ink Sacs or White Dye into 2x Auroral Spectral Dye, and powers the crafting of Auroral Wands and prismatic Auroral Lens Blocks.",
                "env_biome_auroral_skerries", 1, new ItemStack(ModItems.AURORA_DUST.get()),
                465f, 0.0f, a_env - 0.41f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_wellspring_structure_3", "Auroral Wellspring", "ENVIRONMENT & NATURE",
                "24x24x12 concentric quartz sanctuary with debuff-cleansing thermal waters, copper-domed arches, and prismatic Auroral Lens.",
                "Overview & Description:\n" +
                "Anchored in the Auroral Skerries, Radiant Glaze-Plains, and high sunlit basins of Luminous Crags, this 24x24x12 Smooth Quartz and Quartz Bricks sanctuary forms three concentric water rings—an outer cold channel moat, a Glimmer-Ice and Auroral Lily-Pad middle basin, and a warm bubbling inner thermal spring—crowned by four copper-domed quartz arches.\n\n" +
                "Sanctuary Blocks & Relics:\n" +
                "▪ Auroral Lens Block (Light Level 12): Prismatic crystal suspended above the warm inner thermal spring; chimes and projects an upward aurora beam when struck or right-clicked. Crafted from Aurora Dust, Amethyst/Glass, and rare Vapor Condensate Crystals.\n" +
                "▪ Glimmer-Ice Pedestals: Glowing Glimmer-Ice nodes border the radial quartz walkways around the inner pool.\n" +
                "▪ Sanctuary Chests: Yield Vapor Condensate Crystals, Auroral Spectral Dye, Glowing Auroral Fibers, Prismarine Crystals, and rare Hearts of the Sea.\n\n" +
                "Thermal Spring Blessing & Vapor Clouds:\n" +
                "Bathing in the unfrozen inner thermal pool washes away Slowness, Weakness, Poison, Mining Fatigue, and freezing chill, and stepping out grants Speed II and Jump Boost II for 30 seconds. Every 20 seconds, rising aurora-vapor clouds and arch dispensers bathe nearby visitors in Regeneration I and Invisibility I.",
                "env_biome_auroral_skerries", 2, new ItemStack(ModBlocks.AURORAL_LENS_BLOCK.get()),
                465f, 0.0f, a_env - 0.54f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_frost_bite_floes", "Frost-Bite Floes", "ENVIRONMENT & NATURE",
                "Rotting green pack-ice floes drifting at sea level on freezing murky swamp water beneath foul blight mist.",
                "Overview & Description:\n" +
                "Frost-Bite Floes scatters fractured, blocky sheets of Blighted Packed Ice and treacherous Rotten Ice floating at sea level over dark grey swamp water beneath a sickly yellow-green sky, olive night haze, and drifting black rot spores.\n\n" +
                "Environmental Hazards & Materia:\n" +
                "▪ Primary Glacial & Secondary Blight Materia: Favors Glacial (50%), Blight (40%), and Frozen (10%) Grots alongside camouflaged Cryo-Stalkers, Slimes, Bogged, Strays, and Drowned.\n" +
                "▪ Rotten Ice Collapse & Poison: Stepping onto Rotten Ice without sneaking or wearing Cryo-Insulated Boots inflicts Poison I and shatters the ice beneath your feet, plunging you into the freezing swamp below.\n" +
                "▪ Freezing Swamp-Water Hypothermia: Wading in the frigid bog water inflicts Slowness and steadily builds freezing frostbite unless protected by Cryo-Insulated Armor.\n\n" +
                "Native Resources & Flora:\n" +
                "Home to half-submerged Frozen Dead Spruce trunks with rime-coated Frozen Spruce Branches, scoopable Necrotic Slime crusts, Rot Powder, and stunted Frostbite Blossoms (Rimebloom) clinging to decaying floes.",
                "env_biomes", 1, new ItemStack(ModBlocks.BLIGHTED_PACKED_ICE.get()),
                395f, 0.0f, a_env - 0.66f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_rotten_ice_slime", "Rotten Ice & Necrotic Slime", "ENVIRONMENT & NATURE",
                "Collapsing blight-mottled floe ice, Rot Powder, Potions of Decay, scoopable Necrotic Slime crusts, and toxic slime blocks.",
                "Overview & Description:\n" +
                "Glacial ice sheets steeped in swamp Blight Materia decay into dense Blighted Packed Ice and brittle Rotten Ice coated in slick Necrotic Slime Patches and tangled Frozen Spruce Branches.\n\n" +
                "Origin & Obtaining:\n" +
                "▪ Rotten Ice & Rot Powder: Harvest Rotten Ice intact with Silk Touch, or break/collapse it for Rot Powder (2 Ice + 2 Rot Powder reforms 2 Rotten Ice; 4 Packed Ice + Rot Powder + Necrotic Slime crafts 4 Blighted Packed Ice).\n" +
                "▪ Necrotic Slime & Slime Buckets: Right-click a Necrotic Slime Patch with an empty Bucket to scoop a Necrotic Slime Bucket (which spreads a new patch onto ice or stone and returns the bucket), shear for the intact patch, or break for 1-2x Necrotic Slime.\n" +
                "▪ Frozen Spruce Branches: Snapped from half-frozen dead spruce trunks with Silk Touch or Shears (otherwise drops 1-2 Sticks).\n\n" +
                "Alchemy & Crafting Uses:\n" +
                "▪ Potion of Decay: Inflicts Poison I and Weakness I for 45 seconds across regular, splash, lingering, and tipped arrow variants.\n" +
                "▪ Necrotic Slime Block: Compacted from 9 Necrotic Slime (reversible into 9 slime, or 3 in a row for 6 patches); bounces falling entities like slime while poisoning and slowing uninsulated intruders.",
                "env_biome_frost_bite_floes", 1, new ItemStack(ModItems.NECROTIC_SLIME_BUCKET.get()),
                480f, 0.0f, a_env - 0.66f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_icebound_blight_wreck", "Icebound Blight-Wreck", "ENVIRONMENT & NATURE",
                "16x22x14 crushed expedition ship frozen into Blighted Packed Ice with Rotten Ice bilge traps, Glacial/Blight Essences, and early-game gear.",
                "Overview & Description:\n" +
                "Anchored at sea level across Frost-Bite Floes, this 16x22x14 canted wooden vessel lies crushed inside a jagged pressure ridge of Blighted Packed Ice and treacherous Rotten Ice beneath a snapped, rime-crusted mast and hanging Soul Lantern.\n\n" +
                "Hazards & Loot:\n" +
                "▪ Flooded Bilge & Stern Cabin: Watch your step in the Necrotic Slime-coated lower hold where Rotten Ice planks give way into freezing swamp water—tucked under the tilted bow sits a smuggler's Silver Pine Barrel, while dry Silver Pine steps climb to the Captain's Cabin chest.\n" +
                "▪ Biome Essences & Starter Gear: Chests reward Glacial and Blight Materia Essences & Ampoules, Cryo-Insulated Boots or Frost-Bite Daggers, Arcanite Ingots & Nuggets, Small Ampoules, Arcane Clay, and polar survival rations.",
                "env_biome_frost_bite_floes", 2, new ItemStack(ModItems.CRYO_INSULATED_BOOTS.get()),
                565f, 0.0f, a_env - 0.66f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_crystalline_pack_ice", "Crystalline Pack-Ice", "ENVIRONMENT & NATURE",
                "Peaceful inland polar snowfields of Blue Ice streaks and glowing Glimmer-Ice & Aegis Quartz spires beneath violet night skies.",
                "Overview & Description:\n" +
                "Crystalline Pack-Ice unfolds across rolling inland polar mountain valleys floored with Snow Blocks, Packed Ice, and exposed Blue Ice bands beneath a lavender-blue sky, violet night skies with brighter stars, and a violet-cyan Glacial Ice Halo.\n\n" +
                "Peaceful Sanctuary & Materia:\n" +
                "▪ Calm Sanctuary Climate: Unlike coastal blizzards or rotting swamp floes, Crystalline Pack-Ice is a peaceful sanctuary biome.\n" +
                "▪ Primary Aegis & Secondary Aurora Materia: Favors Aegis (55%), Aurora (35%), and Glacial (10%) Grots alongside Rime-Back Ovis, drifting Aurora Jellies, Rabbits, Foxes, and rare nocturnal Cryo-Stalkers.\n\n" +
                "Native Spires, Ores & Flora:\n" +
                "Dotted with 6-13 block spires of glowing Glimmer-Ice, Blue Ice, Aegis Quartz Blocks, and Aegis Quartz Clusters, rich underground veins of rainbow Bismuth Ore, snowfield Aegis-Spire Orchids (4-block Resistance I aura), Frostbite Blossoms (Rimebloom), and the rare Aegis Shielding Monolith.",
                "env_biomes", 1, new ItemStack(ModBlocks.AEGIS_QUARTZ_BLOCK.get()),
                415f, 0.0f, a_env - 0.80f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aegis_quartz_bismuth", "Aegis Quartz & Rainbow Bismuth", "ENVIRONMENT & NATURE",
                "Glowing spire-base Aegis Quartz crystals, rainbow hopper-crystal Bismuth metallurgy, and double-obsidian Aegis Plated Stone.",
                "Overview & Description:\n" +
                "Crystalline spires across Crystalline Pack-Ice concentrate Aegis Materia at their roots as luminous Aegis Quartz, while surrounding strata hold stepped rainbow veins of conductive Bismuth Ore.\n\n" +
                "Origin & Obtaining:\n" +
                "▪ Aegis Quartz & Clusters: Mine Aegis Quartz Clusters (Light Level 7) for 2-4x Aegis Quartz (Fortune-boosted; Silk Touch keeps the cluster). 4 Aegis Quartz compact into an Aegis Quartz Block (Light Level 6, reversible).\n" +
                "▪ Bismuth Metallurgy: Mine Bismuth Ore with an Iron Pickaxe+ for Raw Bismuth and smelt or blast into Bismuth Ingots (9 ingots compact into a Block of Bismuth).\n\n" +
                "Defensive Masonry:\n" +
                "▪ Aegis Plated Stone: Forged from 4 Stone Bricks, 4 Bismuth Ingots, and 1 Obsidian into seamless Aegis-glazed dark mountain slate washed with a subtle metallic Bismuth sheen, boasting double the hardness and blast resistance of Obsidian.",
                "env_biome_crystalline_pack_ice", 1, new ItemStack(ModItems.BISMUTH_INGOT.get()),
                500f, 0.0f, a_env - 0.75f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aegis_shielding_charm_core", "Aegis Shielding Charm & Iron Skin", "ENVIRONMENT & NATURE",
                "Fatal-blow lifesaving Aegis Shielding Charms, Aegis Warding Emblems, and Potions of Iron Skin.",
                "Overview & Description:\n" +
                "Combining snowfield Aegis-Spire Petals, Aegis Quartz, and conductive Bismuth unlocks personal lifesaving wards and heavy defensive alchemy.\n\n" +
                "Crafted Wards & Alchemy:\n" +
                "▪ Aegis Shielding Charm: Woven from 1 Aegis-Spire Petal, 2 Bismuth Ingots, 2 Aegis Quartz, and String. Carried in your inventory or offhand, it shatters to intercept a single fatal blow—restoring 2 hearts, cleansing harmful debuffs, and granting Absorption II and Resistance II.\n" +
                "▪ Potion of Iron Skin: Defensive Aegis brew granting Resistance II and Absorption I for 90 seconds across regular, splash, lingering, and tipped arrow variants.",
                "env_biome_crystalline_pack_ice", 1, new ItemStack(ModItems.AEGIS_SHIELDING_CHARM.get()),
                500f, 0.0f, a_env - 0.85f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_monolith_structure_2", "Aegis Shielding Monolith", "ENVIRONMENT & NATURE",
                "15x15x22 Obsidian & Bismuth sanctuary with 3 outer pylon towers, a floating Aegis Crystal octahedron, and a Bismuth-keyed vault.",
                "Overview & Description:\n" +
                "Anchored in the snowfields of Crystalline Pack-Ice, this 15x15x22 stepped triangular dais of Obsidian, Crying Obsidian, and Aegis Plated Stone supports three 12-block Bismuth-trimmed outer pylons beaming aurora-cyan sparks toward a floating Aegis Crystal octahedron.\n\n" +
                "Under-Dais Bismuth Vault:\n" +
                "Rear stairs lead into a Conductive Aegis Plating and copper maintenance room where slotting 1 Bismuth Ingot into the Bismuth Key Pedestal powers open the locked Iron Door to treasure chests holding the rare Aegis Warding Emblem (passive Resistance I).",
                "env_biome_crystalline_pack_ice", 2, new ItemStack(ModItems.AEGIS_WARDING_EMBLEM.get()),
                585f, 0.0f, a_env - 0.80f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_silent_fjord", "Silent Fjord", "ENVIRONMENT & NATURE",
                "Deep dark navy fjord inlets carved between sheer hexagonal Basalt Columns under a bruised violet Eclipse sky.",
                "Overview & Description:\n" +
                "Silent Fjord carves narrow, deep dark navy inlets between sheer vertical walls of hexagonal Basalt Columns rising high above the water beneath a bruised violet sky, dimmed eclipse twilight shadows, cold grey fog, silent snowfall, and an overhead Eclipse Corona.\n\n" +
                "Environmental Hazard (Deep Shadows) & Materia:\n" +
                "▪ Primary Eclipse & Secondary Glacial Materia: Favors Eclipse (55%), Glacial (35%), and Frozen (10%) Grots alongside Veil Foxes, camouflaged Cryo-Stalkers, Glow Squids, and shadow-prowling Strays and Drowned.\n" +
                "▪ Deep Shadows Cliff Gloom: Under the dimmed canopy and towering basalt walls (block light <= 5), hostile monsters gain Speed I and resist daylight sun-burn, while unlit travellers lingering in deep cliff shadows (block light <= 2) build creeping frostbite chill unless holding a light or wearing Silent Striders / Cryo-Insulated Boots.\n\n" +
                "Native Landmarks & Flora:\n" +
                "Home to hexagonal Basalt Column cliffs, Chiseled Eclipse Basalt cairns, cushioning Blue Frozen Moss, dark-crevice Shadowed Eclipse Moss, water-freezing Glacial Heart-Roots, and rare cliff-top Frost-Veiled Glacial Runic Spires.",
                "env_biomes", 1, new ItemStack(ModBlocks.BASALT_COLUMN.get()),
                435f, 0.0f, a_env - 0.94f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_basalt_columns_frozen_moss", "Basalt Columns & Blue Frozen Moss", "ENVIRONMENT & NATURE",
                "Hexagonal Basalt Columns, Chiseled Eclipse Basalt, Basalt Pickaxes, and cushioning Bone-Meal-spreadable Blue Frozen Moss.",
                "Overview & Description:\n" +
                "Towering organ-pipe cliffs of hexagonal volcanic Basalt Columns line the shores of Silent Fjord, blanketed in soft cushions of pale Blue Frozen Moss.\n\n" +
                "Masonry & Tools:\n" +
                "▪ Basalt Column & Chiseled Eclipse Basalt: Craft 4 Basalt Columns from 2 Basalt and 2 Smooth Basalt, and carve 4 Chiseled Eclipse Basalt (Light Level 3) around Shadowed Eclipse Moss or Amethyst.\n" +
                "▪ Basalt Pickaxe: Forged from 3 Basalt Columns and 2 Sticks for durable 220-use volcanic mining.\n\n" +
                "Blue Frozen Moss & Carpets:\n" +
                "▪ Cushioning & Silent: Both Blue Frozen Moss and Blue Frozen Moss Carpets (Light Level 2) dampen sculk/footstep vibrations and reduce fall damage by 40%.\n" +
                "▪ Propagation & Clumps: Bone Meal spreads Blue Frozen Moss across adjacent basalt and stone; breaking carpets without Shears yields Frozen Moss Clumps (craftable into Light Blue Dye or 2x2 back into Blue Frozen Moss).",
                "env_biome_silent_fjord", 1, new ItemStack(ModBlocks.BLUE_FROZEN_MOSS.get()),
                525f, 0.0f, a_env - 0.89f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_shadowed_eclipse_moss_striders", "Shadowed Eclipse Moss & Silent Striders", "ENVIRONMENT & NATURE",
                "Night-Vision Shadow Siphon moss carpets, footstep-silencing Silent Striders boots, and Potions of Eclipse Shroud.",
                "Overview & Description:\n" +
                "In dark basalt undercuts (light level <= 4) of Silent Fjord and high Shaded Ridge grottoes, charcoal-violet Shadowed Eclipse Moss creeps silently over basalt, Deepslate, Tuff, Blackstone, Chiseled Eclipse Basalt, Void Quartz Blocks, and Budding Void Quartz, breathing dark twilight motes.\n\n" +
                "Shadow Siphon & Harvesting:\n" +
                "▪ Standing on Shadowed Eclipse Moss silences all footsteps/vibrations and grants Night Vision while slowly draining hunger saturation. Harvest intact with Shears, Silk Touch, or an Eclipse Climber's Crag-Pick.\n\n" +
                "Eclipse Stealth Gear & Alchemy:\n" +
                "▪ Silent Striders: Stitched from Leather Boots, 4 Shadowed Eclipse Moss, and 2 Blue Frozen Moss Carpets (+2 Armor, +1 Toughness). Permanently dampens sculk/warden vibrations, cuts monster detection range by 35%, and wards off Fjord Shadow Chill.\n" +
                "▪ Potion of Eclipse Shroud: Grants Speed I and Night Vision for 3 minutes while halving hostile monster detection range (-50%).",
                "env_biome_silent_fjord", 1, new ItemStack(ModItems.SILENT_STRIDERS.get()),
                525f, 0.0f, a_env - 0.99f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_eclipse_fjord_sanctum", "Eclipse Fjord Watch-Sanctum", "ENVIRONMENT & NATURE",
                "15x17x16 cliffside Basalt Column & Chiseled Eclipse Basalt shrine with a trapped Shadow Crypt, Eclipse/Glacial Essences, and starter gear.",
                "Overview & Description:\n" +
                "Perched on dry basalt cliff terraces in Silent Fjord, this 15x17x16 Nordic-basalt shrine pairs twin 8-block hexagonal Basalt Column watch-obelisks and a vaulted Deepslate Brick nave with a glowing purple Chiseled Eclipse Basalt oculus and ritual altar.\n\n" +
                "Shadow Crypt & Biome Essence Loot:\n" +
                "▪ Sunken Shadow Crypt: An interior stair lined with footstep-silencing Shadowed Eclipse Moss descends into a dark crypt where a tripwire dispenser fires Blindness and Slowness potions ahead of the reliquary chest and Silver Pine Barrel.\n" +
                "▪ Biome Essences & Early-Game Rewards: Rewards Eclipse and Glacial Materia Essences & Ampoules, Silent Striders, Cryo-Grenades, Basalt Pickaxes, Arcanite Ingots & Nuggets, Small Ampoules, and explorer supplies.",
                "env_biome_silent_fjord", 2, new ItemStack(ModBlocks.CHISELED_ECLIPSE_BASALT.get()),
                610f, 0.0f, a_env - 0.94f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_steaming_skerries", "Steaming Skerries", "ENVIRONMENT & NATURE",
                "Flat Blue-Ice and Steaming-Ice coasts cut by shallow hot-spring geysers beneath a warm yellow-pink sky.",
                "Overview & Description:\n" +
                "Steaming Skerries stretches along polar shores where flat plates of Blue Ice, Packed Ice, and fractured Steaming Ice are interwoven with clear shallow hot-spring pools and bubbling Steam Vents beneath a warm yellow-pink sky and dense rising steam.\n\n" +
                "Atmosphere & Materia:\n" +
                "▪ Primary Vapor & Secondary Glacial Materia: Favors Vapor (60%), Glacial (30%), and Magma (10%) Grots alongside sideways-scuttling Vapor-Bellows Crabs and serpentine Geyser Wiggle-Worms.\n" +
                "▪ Steam Haze & Warm Pools: Thick warm steam reduces sight distance unless carrying a handheld light (+14 blocks relief), while wading in warm pools clears freezing chill.\n\n" +
                "Native Landmarks & Sanctuary:\n" +
                "Home to multi-face Vapor-Weaver Lichen, Mist-Veil Ferns, bubbling geyser pools, and the uncommon Blue-Ice-domed Geothermal Vaporous Grotto.",
                "env_biomes", 1, new ItemStack(ModBlocks.STEAMING_ICE.get()),
                455f, 0.0f, a_env - 1.12f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_vapor_weaver_lichen", "Vapor-Weaver Lichen & Dampening", "ENVIRONMENT & NATURE",
                "Multi-face steam-spreading lichen, knockback steam puffs, Steam Vents, and footstep-silencing Potions of Dampening.",
                "Overview & Description:\n" +
                "Vapor-Weaver Lichen (Light Level 2) clings as a thin multi-face mist-grey and frost-blue web across ice-shelf cracks and volcanic stone, dotted with glowing amber spore specks.\n\n" +
                "Growth & Steam Defense:\n" +
                "▪ Spreads across adjacent rock and ice faces over time when within 2 blocks of a Steam Vent, Steaming Spring Stone, or water.\n" +
                "▪ Right-clicking unleashes a pressurized cloud of hot steam (15s cooldown) that pushes nearby creatures back 2 blocks and blinds hostile monsters in front for 3 seconds.\n\n" +
                "Spores, Vents & Potions:\n" +
                "▪ Breaking without Shears drops 1 Vapor Condenser Spore—used with Cobblestone to craft natural Steam Vent blocks or brewed into Potions of Dampening to silence all player footsteps and vibrations.",
                "env_biome_steaming_skerries", 1, new ItemStack(ModItems.VAPOR_CONDENSER_SPORE.get()),
                545f, 0.0f, a_env - 1.07f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_vapor_bellows_crab_condenser", "Vapor-Bellows Crab & Condensers", "ENVIRONMENT & NATURE",
                "Thermal basalt-carapace crabs, Vapor Lift Mats, and water-producing 3D Thermal Vapor Condensers.",
                "Overview & Description:\n" +
                "Vapor-Bellows Crabs (48 HP) scuttle sideways beside hot springs, venting steam from their porous basalt chimneys. Standing on hot vents charges their shell for +50% damage reduction, while cold/freezing hits make them shed Porous Basalt Shells.\n\n" +
                "Pneumatic & Condenser Gear:\n" +
                "▪ Vapor Lift Mat: Crafted from Geyser Wiggle-Worm Vapor Vent Membranes; negates fall damage and lifts entities upward on a warm steam cushion.\n" +
                "▪ Thermal Vapor Condenser: Stepped 3D alembic vessel crafted from Vapor Condensate Crystals, a Porous Basalt Shell, Copper, and Glass. Placed beside steam blocks, it condenses rising vapor to fill adjacent Cauldrons (or empty Buckets) with clean water, and vents a fire-dousing, monster-blinding mist cloud on Redstone.",
                "env_biome_steaming_skerries", 1, new ItemStack(ModBlocks.VAPOR_CONDENSER.get()),
                545f, 0.0f, a_env - 1.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_grotto_structure_4", "Geothermal Vaporous Grotto", "ENVIRONMENT & NATURE",
                "Uncommon 20x20x18 Blue-Ice-domed thermal bath cavern with copper steam puzzle, Vapor Shroud Cloak, and 12m Steam Vent chimney.",
                "Overview & Description:\n" +
                "The Geothermal Vaporous Grotto (20x20x18) is a pressurized Deepslate Brick and Steaming Spring Stone bathhouse sealed beneath a translucent Blue Ice greenhouse dome, split by an Amber Wood bridge between two steaming thermal pools.\n\n" +
                "Steam Puzzle, Cloak & Chimney Updraft:\n" +
                "▪ Copper Steam Puzzle: Three copper-marked pressure plates guard the central vault—stepping on decoy plates triggers blinding/heated steam traps, while the oxidized copper path reaches the treasure chest holding the Vapor Shroud Cloak (silences footsteps and grants Invisibility while sneaking).\n" +
                "▪ Steam Vent Chimney: Stepping onto the rear Steam Vent shrine launches explorers up the 12-block chimney updraft shaft to an upper ice-ledge alcove.",
                "env_biome_steaming_skerries", 1, new ItemStack(ModItems.VAPOR_SHROUD_CLOAK.get()),
                545f, 0.0f, a_env - 1.23f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_static_ice_plains", "Static Ice-Plains", "ENVIRONMENT & NATURE",
                "Wind-swept polar snowfields veined with Fulgurite Ice, lightning-split pines, and crackling cloud lightning.",
                "Overview & Description:\n" +
                "Static Ice-Plains spans flat inland polar snowfields threaded with glowing Fulgurite Ice sheets where blue static sparks leap across the ground beneath a static-charged grey-yellow sky and intermittent cloud-to-cloud lightning arcs.\n\n" +
                "Static Charge Hazard & Materia:\n" +
                "▪ Primary Lightning & Secondary Glacial Materia: Favors Lightning (55%), Glacial (35%), and Aegis (10%) Grots alongside Cryo-Static Hedgehogs, Rime-Back Ovis, rare Patina Galvanic Ovis, and Glacial Frost-Cores.\n" +
                "▪ Metal-Armor Static Charge: Running for 30 seconds in Iron, Gold, or Chainmail armor builds static electricity and zaps you for 1 heart—unless you carry a Grounding Coil, step onto a Static-Conductive Mat, wear insulated/leather boots, or drink a Potion of Galvanic Surge.",
                "env_biomes", 1, new ItemStack(ModBlocks.FULGURITE_ICE.get()),
                495f, 0.0f, a_env - 1.38f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_fulgurite_ice_surge", "Fulgurite Ice, Pines & Galvanic Surge", "ENVIRONMENT & NATURE",
                "Redstone-emitting Fulgurite Ice, lightning-split Fulgurite Pines, Static Frost Powder, and Potions of Galvanic Surge.",
                "Overview & Description:\n" +
                "Sheets of translucent Fulgurite Ice (Light Level 4) output a steady Level 4 Redstone signal to adjacent wiring while arcing static sparks, and small clumps of bark-less Fulgurite Pine Logs and rime-dusted Fulgurite Pine Leaves dot the plains.\n\n" +
                "Powder & Brewing:\n" +
                "▪ Static Frost Powder: Dropped when breaking Fulgurite Ice without Silk Touch; used to re-form Fulgurite Ice and craft Biomass Capacitors and Grounding Coils.\n" +
                "▪ Potion of Galvanic Surge: Brewed from Static Frost Powder onto an Awkward Potion (extendable to 8m with Redstone); grants Speed I, Haste I, Static Charge shock immunity, and an electric-frost counter-shock when hit in melee.",
                "env_biome_static_ice_plains", 1, new ItemStack(ModItems.STATIC_FROST_POWDER.get()),
                590f, 0.0f, a_env - 1.31f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_hedgehog_capacitors", "Cryo-Static Hedgehog & Capacitors", "ENVIRONMENT & NATURE",
                "Spiky Cryo-Static Hedgehogs, Static-Conductive Mats, and adjustable-delay 3D Biomass Capacitors.",
                "Overview & Description:\n" +
                "Cryo-Static Hedgehogs (20 HP) skitter rapidly across snowfields and hide beneath Cryo-Static Shrubs. When bumped or hurt, they curl into a spiky static ball (+8 Armor, zapping attackers for 1.5 hearts plus freeze and Slowness II) and shed Static Quills.\n\n" +
                "Redstone & Grounding Crafts:\n" +
                "▪ Static-Conductive Mat: Thin ground pad woven from Static Quills, Copper, and Smooth Basalt; emits a Level 15 Redstone pulse underfoot while safely clearing metal-armor Static Charge.\n" +
                "▪ Biomass Capacitor: Stepped 3D Redstone battery & adjustable timer crafted from sheared Charged Static Needles, Copper, and Static Frost Powder; stores Redstone or lightning charge and fires a Level 15 pulse after 0.5s, 1s, 2s, or 4s (right-click to cycle).",
                "env_biome_static_ice_plains", 1, new ItemStack(ModBlocks.BIOMASS_CAPACITOR.get()),
                590f, 0.0f, a_env - 1.39f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_fulgurite_cryo_relay", "Fulgurite Cryo-Relay & Grounding Coil", "ENVIRONMENT & NATURE",
                "Uncommon 17x17x24 Faraday rotunda, 20m lightning spire, central Biomass Capacitor relay, and pocket Grounding Coil.",
                "Overview & Description:\n" +
                "Surrounded by a Fulgurite Ice moat and 4 copper/basalt Faraday coil pylons, this 17x17x24 sanctuary pairs an open-ribbed rotunda and 20-block storm needle with a trapped Underground Capacitor Vault.\n\n" +
                "Capacitor Relay & Relic:\n" +
                "▪ Storm-Needle Relay: An overhead inverted Lightning Rod channels atmospheric sparks down into the central Biomass Capacitor assembly flanked by Fulgurite Ice.\n" +
                "▪ Grounding Coil & Loot: Chests reward Lightning and Glacial Materia Essences & Ampoules, early-game starter supplies, and the Grounding Coil—a pocket relic that stops Static Charge shocks, cuts lightning damage by 50%, and unleashes stored static (+3 electric damage + Slowness II) on your next melee strike.",
                "env_biome_static_ice_plains", 1, new ItemStack(ModItems.GROUNDING_COIL.get()),
                590f, 0.0f, a_env - 1.47f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_barrow_mound_tundra", "Barrow-Mound Tundra", "ENVIRONMENT & NATURE",
                "Rolling snow and Necrotic Soil burial hills under bruised-purple skies, prowled by Barrow Hounds and Crypt-Glow Owls.",
                "Overview & Description:\n" +
                "Barrow-Mound Tundra spans rolling polar hills of Snow Blocks, crop-rejecting Necrotic Soil, and footstep-muffling Grave-Moss beneath an overcast purple sky, weathered burial cairns, and dead spruces.\n\n" +
                "Necrotic Cold & Regional Materia:\n" +
                "▪ Primary Barrow & Secondary Glacial Materia: Favors Barrow (55%), Glacial (35%), and Aegis (10%) Grots alongside Rime Shepherds, Barrow Hounds, and Barrow Crypt-Glow Owls.\n" +
                "▪ Necrotic Cold: Under the overcast barrow sky, Undead do not burn in daylight, gain passive Strength I, and chill living targets with brief Slowness on melee hits.",
                "env_biomes", 1, new ItemStack(ModBlocks.BARROW_STONE_BRICKS.get()),
                495f, 0.0f, a_env - 1.54f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_barrow_flora_ward", "Grave-Moss, Rime-Caps & Barrow Ward", "ENVIRONMENT & NATURE",
                "Stealthy Grave-Moss rugs, snaring Crypt-Grave Roots, freezing Rime-Cap Mushrooms, and Potions of Barrow Ward.",
                "Overview & Description:\n" +
                "Necrotic Soil blocks ordinary crops and saplings while allowing Barrow flora to thrive when fertilized with Bone Meal or Bleached Bone Meal:\n" +
                "▪ Grave-Moss: Thin moss carpet (Light Level 1) that muffles footsteps and halves monster detection range (-50%) while moving, but drains hunger if you stand still for over 5 seconds.\n" +
                "▪ Crypt-Grave Root: Skeletal floor roots that snare non-undead trespassers with Slowness IV and Wither I; chop with an Axe for Crypt-Grave Fibers and Bleached Bone Meal.\n" +
                "▪ Rime-Cap Mushroom: Glowing frost mushroom (Light Level 6) that bursts in a 3x3 freezing spore cloud if trampled; drops throwable Rime-Cap Spores that brew Potions of Barrow Ward (Wither immunity, Resistance I, and -15% Undead damage).",
                "env_biome_barrow_mound_tundra", 1, new ItemStack(ModItems.RIME_CAP_SPORES.get()),
                590f, 0.0f, a_env - 1.54f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_barrow_fauna_greaves", "Barrow Hounds, Glow-Owls & Greaves", "ENVIRONMENT & NATURE",
                "Pack-hunting Barrow Hounds, twilight Crypt-Glow Owls, Barrow-Slate Greaves, and tomb wards.",
                "Overview & Description:\n" +
                "▪ Barrow Hound (40 HP): Pack stalkers that gain +20% melee damage near unpurified Barrow masonry, howl to rally packmates, bite with Blindness, and drop Barrow Skull-Plates + 2-4x Average Barrow Essence—used to forge Barrow-Slate Greaves (root-snare & Grave-Moss immunity + -20% Undead damage) and Barrow Sentinel Totems (repels minor Undead within 12 blocks).\n" +
                "▪ Barrow Crypt-Glow Owl (30 HP): Silent neutral flyers gliding between dead spruces and cairns; drop 2-3x Average Barrow Essence and drop/shed Grave-Glow Feathers to craft Crypt-Siphon Lanterns (stops natural Undead spawns within 16 blocks).",
                "env_biome_barrow_mound_tundra", 1, new ItemStack(ModItems.BARROW_SLATE_GREAVES.get()),
                590f, 0.0f, a_env - 1.62f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_frost_tomb_wardens", "Frost-Tomb of the Aegis Wardens", "ENVIRONMENT & NATURE",
                "26x32x15 burial mound housing a Crypt-Siphon Lantern dais, corner Runed Braziers, and a hidden Warden's Vault.",
                "Overview & Description:\n" +
                "The Frost-Tomb of the Aegis Wardens conceals a 3-sarcophagus Antechamber, a Central Crypt illuminated by a Crypt-Siphon Lantern on a raised Barrow Stone dais, and a breakable Cracked Barrow Brick wall hiding the Warden's Vault.\n\n" +
                "Crypt Wards & Vault Loot:\n" +
                "▪ Runed Braziers & Crypt-Siphon Lantern: Lighting the corner Runed Braziers with Flint and Steel bathes the crypt in protective Aegis flame alongside the central Crypt-Siphon Lantern.\n" +
                "▪ Warden's Vault: Breaking through the Cracked Barrow Brick wall behind the central dais reveals sealed burial chests stocked with Barrow and Glacial Materia Essences, Barrow-Slate Greaves, and ancient tomb treasures.",
                "env_biome_barrow_mound_tundra", 1, new ItemStack(ModBlocks.CRYPT_SIPHON_LANTERN.get()),
                590f, 0.0f, a_env - 1.70f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_null_fringe_bay", "Null-Fringe Bay", "ENVIRONMENT & NATURE",
                "Legendary low-gravity polar coastline of dark purple Void Sand, floating obsidian shards, and Void Sea Serpents.",
                "Overview & Description:\n" +
                "Null-Fringe Bay is a legendary frozen coastline where Blue Ice shelves step down into dark purple Void Sand and frosted Void Sand Turf beaches bordering a deep indigo bay beneath overhead Void Rift Fractures, pulsing purple bay rings, and floating obsidian shards.\n\n" +
                "Low-Gravity Anomaly & Regional Materia:\n" +
                "▪ Primary Null-U & Secondary Glacial Materia: Favors Null-U (60%), Glacial (30%), and Void (10%) Grots alongside Void-Rift Shades and deep-water Void Sea Serpents.\n" +
                "▪ Weak Shoreline Gravity: Explorers naturally receive Jump Boost I and gentler 0.80x fall descent across the bay.",
                "env_biomes", 1, new ItemStack(ModBlocks.VOID_SAND.get()),
                495f, 0.0f, a_env - 1.72f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_crystals_buoyancy", "Void Sand, Crystals & Null-Buoyancy", "ENVIRONMENT & NATURE",
                "Void Glass smelting, 2-stage Void Crystals, Null-Fringe Tussocks, and Potions of Null-Buoyancy.",
                "Overview & Description:\n" +
                "▪ Void Sand & Void Glass: Gravity-falling dark purple Void Sand smelts directly into Void Glass and supports Void-Stalker Orchids and fall-cushioning Null-Fringe Tussocks (which drop Void Fiber for Void-Weave Fabric).\n" +
                "▪ Void Crystals & Brewing: Void Crystal Blocks sprout 2-stage Void Crystal Buds and Clusters mined for Void Crystal Shards—brewed onto an Awkward Potion to create Potions of Null-Buoyancy (Jump Boost II + Slow Falling).",
                "env_biome_null_fringe_bay", 1, new ItemStack(ModItems.VOID_CRYSTAL_SHARD.get()),
                590f, 0.0f, a_env - 1.78f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_rift_shade_spatial_gear", "Void-Rift Shades & Spatial Gear", "ENVIRONMENT & NATURE",
                "Void-Rift Shades, Spatial Phase Anchors, Phase Recall Stones, Leviathan Rift-Belts, and Null-Weave Mantles.",
                "Overview & Description:\n" +
                "▪ Void-Rift Shade (225 HP): Towering neutral Rift-Lurkers stalking the beaches and floating shards; blink through short rifts in combat, launch targets upward with clawed slashes, and drop Void Crystal Shards and 4-6x Strong Void Essence.\n" +
                "▪ Spatial Gear: Craft Spatial Phase Anchors and attune a Phase Recall Stone to warp safely back from up to 128 blocks away; forge Leviathan Rift-Belts from Serpent Void Scales for a 7-block forward Rift Dash, and stitch Null-Weave Mantles for automatic Slow Falling, -50% fall damage, and immunity to random teleportation traps.",
                "env_biome_null_fringe_bay", 1, new ItemStack(ModItems.PHASE_RECALL_STONE.get()),
                590f, 0.0f, a_env - 1.86f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_null_fringe_rift_bastion", "Null-Fringe Rift Bastion", "ENVIRONMENT & NATURE",
                "Legendary 24x24x26 bay bastion with a submerged Void Glass vault, floating spiral steps, and a summit Spatial Phase Anchor.",
                "Overview & Description:\n" +
                "Spanning the Void Sand shoreline out into the bay, the Null-Fringe Rift Bastion pairs a dry underwater Void Glass Reliquary Vault with 4 crystal-crowned obsidian pylons, low-gravity floating stepping stones, a floating central Void Crystal focus, and an apex Spatial Phase Anchor.\n\n" +
                "Summit Spatial Phase Anchor & Vault:\n" +
                "▪ Ascend the spiral floating Void Stone steps past the glowing central Void Crystal focus to attune a Phase Recall Stone at the summit Spatial Phase Anchor, or dive into the submerged Void Glass vault for Null-U and Void Materia treasures.",
                "env_biome_null_fringe_bay", 1, new ItemStack(ModBlocks.SPATIAL_PHASE_ANCHOR.get()),
                590f, 0.0f, a_env - 1.94f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_radiant_glaze_plains", "Radiant Glaze-Plains", "ENVIRONMENT & NATURE",
                "Rare warm-lit snow-glaze oasis with golden grass meadows, unfrozen Vitae Springs, and Crystalline Qilins.",
                "Overview & Description:\n" +
                "Radiant Glaze-Plains is a rare polar sanctuary oasis where glowing Radiant Snow Blocks, golden-tinted meadows, and translucent Radiant Glaze-Ice surround warm, unfrozen Vitae Springs beneath an amber sky and golden mist.\n\n" +
                "Sanctuary Warmth & Regional Materia:\n" +
                "▪ Primary Vitae & Secondary Aurora Materia: Favors Vitae (60%), Aurora (30%), and Glacial (10%) Grots alongside Crystalline Qilins, Amber Weeping Stags, Aurorafowl, and Luminoths.\n" +
                "▪ Soothing Warmth: Passively clears frostbite buildup and gently restores health over time.",
                "env_biomes", 1, new ItemStack(ModBlocks.RADIANT_SNOW_BLOCK.get()),
                495f, 0.0f, a_env - 2.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_radiant_springs_amber_oaks", "Vitae Springs, Glazed Oaks & Fertilizer", "ENVIRONMENT & NATURE",
                "Vitae Spring Stone, Glazed Amber Leaves, Golden Lichen, Vitae Fertilizer, and Potions of Radiant Vitality.",
                "Overview & Description:\n" +
                "▪ Vitae Springs & Glazed Oaks: Vitae Spring Stone keeps nearby water unfrozen and sparkling with golden bubbles, while Amber-Oak groves grow Glazed Amber Leaves and shearable Golden Lichen (blended with Bone Meal and Weeping Amber Tears into 3x3 crop-boosting Vitae Fertilizer).\n" +
                "▪ Liquid Vitae-Resin & Brewing: Right-click an adult Amber Weeping Stag with a Glass Bottle to siphon restorative Liquid Vitae-Resin—drinkable directly or brewed onto an Awkward Potion for Potions of Radiant Vitality (Regeneration + Health Boost).",
                "env_biome_radiant_glaze_plains", 1, new ItemStack(ModItems.LIQUID_VITAE_RESIN.get()),
                590f, 0.0f, a_env - 2.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_qilin_radiant_gear", "Crystalline Qilins & Prism Gear", "ENVIRONMENT & NATURE",
                "Crystalline Qilins, Jade Qilin Scales, Qilin Light-Refractors, Qilin Prism Circlets, and Sun-Glazed Talismans.",
                "Overview & Description:\n" +
                "▪ Crystalline Qilin (60 HP): Peaceful emerald-jade Glow Guardians that dazzle attackers with Light-Refraction Pulses (Blindness + Glowing), bless peaceful travellers with Regeneration, drop 2-4x Average Mirage Essence on defeat, and shed Jade Qilin Scales when offered Weeping Amber Tears or Golden Apples.\n" +
                "▪ Optical & Sanctuary Gear: Craft Qilin Light-Refractors (daylight Redstone 0–15 + monster-revealing pulse), Qilin Prism Circlets (freeze-immune sunlit mending headgear), and reusable Sun-Glazed Talismans (8-block cleansing, healing, and gear-mending pulse).",
                "env_biome_radiant_glaze_plains", 1, new ItemStack(ModItems.QILIN_PRISM_CIRCLET.get()),
                590f, 0.0f, a_env - 2.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_radiant_spring_pavilion", "Radiant Spring Pavilion", "ENVIRONMENT & NATURE",
                "Warm 22x22x18 fountain pavilion under a Radiant Glass dome with hidden underground reliquary chests.",
                "Overview & Description:\n" +
                "Crowning flat meadows across the Radiant Glaze-Plains, the Radiant Spring Pavilion frames a bubbling Smooth Quartz, Vitae Spring Stone, and Radiant Glaze-Ice fountain beneath 4 Golden Lichen-draped Amber Log columns and a Radiant Glass skylight dome.\n\n" +
                "Natural Fountain Blessing & Reliquary:\n" +
                "▪ Wading in the pavilion's warm spring water naturally clears Poison, Wither, Slowness, and frostbite while slowly mending worn gear durability, and a side stairwell leads down to two hidden reliquary chests.",
                "env_biome_radiant_glaze_plains", 1, new ItemStack(ModBlocks.QILIN_LIGHT_REFRACTOR.get()),
                590f, 0.0f, a_env - 2.18f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_storm_swept_icebergs", "Storm-Swept Icebergs", "ENVIRONMENT & NATURE",
                "Wind-carved deep-ocean icebergs, lightning-forged Fulgurite Ice & Fulgurite Blocks, Zephyr Ice bridges, and Zephyr-Glass Grass.",
                "Overview & Description:\n" +
                "Storm-Swept Icebergs rises out of deep navy polar seas beneath dark slate storm clouds, crackling overhead lightning arcs, and horizontal wind-driven spray. Towering, wind-sheared icebergs climb high above the waves with Blue Ice keels, Zephyr Ice overhangs, and snow-capped ledges.\n\n" +
                "Storm Lightning & Iceberg Materials:\n" +
                "▪ Primary Storm & Secondary Glacial Materia: Favors Storm (60%), Glacial (30%), and Aurora (10%) Grots.\n" +
                "▪ Storm Peak Strikes: Thunderstorms naturally strike high iceberg peaks, fusing ordinary ice into redstone-charged Fulgurite Ice and turning stone or gravel into dark glassy Fulgurite Blocks.\n" +
                "▪ Zephyr Ice & Zephyr-Glass Grass: Wind-infused Zephyr Ice gives travellers a brisk tailwind stride and freezes adjacent surface water into walkable ice bridges, while snow and Zephyr Ice ledges sprout translucent Zephyr-Glass Grass harvested for flexible Zephyr-Glass Fibers.",
                "env_biomes", 1, resolveBiome11Icon("zephyr_ice", ModBlocks.FULGURITE_ICE.isPresent() ? ModBlocks.FULGURITE_ICE.get().asItem() : Items.BLUE_ICE),
                495f, 0.0f, a_env - 2.34f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_vapor_observatory", "Auroral Vapor Observatory & Wind Tech", "ENVIRONMENT & NATURE",
                "22x22x32 iceberg dome observatory, Zephyr Updraft Grates, Simurgh Wind Turbines, gliders, horns, and Tempest Stride.",
                "Overview & Description:\n" +
                "Anchored atop iceberg crowns or floating Blue Ice keels, the Auroral Vapor Observatory (22x22x32) is an iceberg outpost featuring a Deepslate & Fulgurite engine room, a panoramic Silver Pine chart gallery with heated Auroral Lily-Pad planters, and a Cut-Copper & Zephyr-Ice dome housing a giant angled copper Sky-Telescope and apex Lightning Rod mast.\n\n" +
                "Wind Machinery, Relics & Alchemy:\n" +
                "▪ Zephyr Updraft Grate & Night Clarity: A central floor grate channels a vertical column of wind straight up the 3x3 shaft to the upper telescope deck, where clear night air high above sea level grants Night Vision and Slow Falling.\n" +
                "▪ Simurgh Wind Turbine: Corner-mounted copper wind rotors spin faster at high elevation and during storms to output clean Redstone power.\n" +
                "▪ Observatory Gear & Brewing: Chests and Zephyr-Glass Fiber / Simurgh Feather crafting unlock the Storm-Kite Glider, gale-blasting Cryo-Tempest Horn, dash-boosting Tempest in a Bottle, and Potions of Tempest Stride (wind speed, higher leaps, and cushioned landings).",
                "env_storm_swept_icebergs", 1, resolveBiome11Icon("storm_kite_glider", ModBlocks.AURORAL_LENS_BLOCK.isPresent() ? ModBlocks.AURORAL_LENS_BLOCK.get().asItem() : Items.SPYGLASS),
                590f, 0.0f, a_env - 2.28f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_tempest_iceberg_fauna", "Tempest Iceberg Apex Fauna", "ENVIRONMENT & NATURE",
                "Swooping electric Storm Kites, frost-breathing Glacial Hydras, and weather-heralding Zephyr Simurghs.",
                "Overview & Description:\n" +
                "Three powerful creatures rule the sky currents and frozen ledges of Storm-Swept Icebergs:\n" +
                "▪ Storm Kite (210 HP): High-altitude hostile sky-rays that circle in storm clouds before diving down at high speed—delivering an extra lightning jolt whenever rain or thunder rages.\n" +
                "▪ Glacial Hydra (480 HP): Armored ice-shelf apex predators that slowly mend their health while standing on ice or snow and unleash cones of freezing breath alongside frost-slowing bites.\n" +
                "▪ Zephyr Simurgh (105 HP): Neutral copper-plumed wind raptors perching on high iceberg ledges. They screech ahead of approaching storms to warn travellers, bless friendly visitors who offer Copper Ingots or Rabbit with Speed and Slow Falling, and shed prized Simurgh Feathers.",
                "env_storm_swept_icebergs", 1, new ItemStack(ModItems.SIMURGH_FEATHER.isPresent() ? ModItems.SIMURGH_FEATHER.get() : Items.FEATHER),
                590f, 0.0f, a_env - 2.40f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spore_glazed_pack", "Spore-Glazed Pack", "ENVIRONMENT & NATURE",
                "Sheltered polar bay pack-ice cushioned in Frozen Spore Moss, Spore-Glazed Ice, Giant Glaze-Cap Mushrooms, and Spore-Wood.",
                "Overview & Description:\n" +
                "Spore-Glazed Pack lines sheltered polar bays and coastal lagoon channels beneath a pale yellow-green sky and drifting golden spore mist. Thick pack-ice rafts of Blue Ice and glowing Spore-Glazed Ice carry spongy cushions of Frozen Spore Moss, crooked Spore-Wood trees, and towering Giant Frozen Mushrooms with pale mushroom-stem trunks and golden Frozen Glaze-Cap domes.\n\n" +
                "Spore & Glacial Materia Ecology:\n" +
                "▪ Primary Spore & Secondary Glacial Materia: Favors Spore (60%), Glacial (30%), and Overgrowth (10%) Grots.\n" +
                "▪ Frozen Spore Moss Hazard: Walking across Frozen Spore Moss without sneaking, wearing a Spore-Filter Mask, drinking Spore Clarity, or standing near a Cryo-Spore Censer stirs up a brief dizzying Nausea cloud.\n" +
                "▪ Spongy Spore-Wood & Mushroom Caps: Spore-Wood Logs craft into all-bark Spore-Wood or Spore-Wood Planks (stairs, slabs, fences, and 3 Sticks per 2 planks due to its soft fungal grain), while Frozen Glaze-Cap Blocks cushion 40% of fall damage.",
                "env_biomes", 1, resolveBiome11Icon("frozen_spore_moss", Items.MOSS_BLOCK),
                495f, 0.0f, a_env - 2.52f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_glazed_mycelial_conservatory", "Glazed Mycelial Conservatory & Spore Tech", "ENVIRONMENT & NATURE",
                "Spore-Wood & Spore-Glass botanical dome, Cryo-Spore Censers, Spore Bellows, Filter Masks, Poultices, and Spore Bombs.",
                "Overview & Description:\n" +
                "Anchored along pack-ice bays beside a Giant Frozen Mushroom, the Glazed Mycelial Conservatory (20x20x18) arches all-bark Spore-Wood ribs, Frozen Glaze-Cap panels, and green-tinted Spore Glass skylights over cultivated beds of Spore-Bearing Pitcher-Plumps and Spore-Burst Puffballs.\n\n" +
                "Air-Purifying Contraptions & Spore Alchemy:\n" +
                "▪ Cryo-Spore Censer: A copper and Spore Glass lantern (Light 13) that clears Nausea and Poison across a 12-block radius so bases and greenhouses stay clear-headed.\n" +
                "▪ Spore Bellows: Right-click or power with Redstone to puff a 5-block golden spore jet that boosts crop and moss growth while pushing back hostile monsters.\n" +
                "▪ Survival Gear & Brewing: Craft the Spore-Filter Mask (full Nausea immunity and halved Poison duration), Cryo-Spore Poultice (instant Poison/Nausea/frostbite cure + Regeneration II), throwable Glazed Spore-Pod Bombs, and Potions of Spore Clarity.",
                "env_spore_glazed_pack", 1, resolveBiome11Icon("cryo_spore_censer", Items.LANTERN),
                590f, 0.0f, a_env - 2.48f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mycelial_spore_weaver", "Mycelial Spore-Weaver & Bay Fauna", "ENVIRONMENT & NATURE",
                "Shearable 40 HP fungal-wood quadrupeds, buoyant 24 HP Spore Drifters, and mossy 60 HP Overgrowth Ovis.",
                "Overview & Description:\n" +
                "Three symbiotic Spore-attuned creatures inhabit the cushioned floes of the Spore-Glazed Pack:\n" +
                "▪ Mycelial Spore-Weaver (40 HP): Gentle gnarled root-bark quadrupeds crowned with a glowing golden mushroom cap. Use Shears to harvest 1-2 Mycelial Spore Caps (which regrow faster as they graze Frozen Spore Moss); if attacked, they puff a defensive Nausea and Slowness spore cloud.\n" +
                "▪ Spore Drifter (24 HP): Buoyant glowing fungal floaters that drift above the pack-ice, seeding mushrooms and Spore-Burst Puffballs onto moss and snow while dropping bottled Living Spores.\n" +
                "▪ Overgrowth Ovis (60 HP): Sturdy moss-plated wild sheep sheared for Mossy Aegis Plates used in Spore-Filter Masks.",
                "env_spore_glazed_pack", 1, resolveBiome11Icon("mycelial_spore_cap", Items.RED_MUSHROOM),
                590f, 0.0f, a_env - 2.58f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mirage_glacier", "Mirage Glacier", "ENVIRONMENT & NATURE",
                "Sun-baked desert-glacier arches of seamless Mirage Ice bordered by reddish Glass Sand dunes, Canyon-Strata Glass Sandstone, and Vitreous Cactus.",
                "Overview & Description:\n" +
                "Mirage Glacier forms a rare inland desert-glacier borderland beneath a burnt terracotta sky and shimmering amber dust haze. Sweeping arches of seamless Mirage Ice and Blue Ice rise out of reddish-amber Glass Sand dunes and layered Glass Sandstone cliffs dotted with crystal-needled Vitreous Cacti and glowing Shimmerpetals.\n\n" +
                "Mirage & Glacial Materia Hazards:\n" +
                "▪ Primary Mirage & Secondary Glacial Materia: Favors Mirage (60%), Glacial (30%), and Arid (10%) Grots.\n" +
                "▪ Phasic Mirage Ice & Immediate Suffocation: Mirage Ice smelts directly into Mirage Glass, toggles phase with Redstone, and phases open underfoot after a moment unless you sneak, wear Mirage-Veil Goggles, or drink Mirage Phasing. Getting your head trapped inside solid Mirage Ice deals immediate suffocation damage and triggers Double Vision!\n" +
                "▪ Double Vision & Midday Sun Glare: Unprotected explorers caught in Mirage Ice, Scarab solar flashes, or bright midday glacier glare suffer Double Vision—splitting crosshairs and ghosting nearby blocks and creatures into twin cyan and amber mirages until cured by Mirage-Veil Goggles or a Mirage Prism Lantern.",
                "env_biomes", 1, resolveBiome11Icon("mirage_ice", Items.BLUE_ICE),
                495f, 0.0f, a_env - 2.70f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_fata_morgana_sanctuary", "Fata Morgana Sanctuary & Mirage Optics", "ENVIRONMENT & NATURE",
                "Mirage Ice & Mirage Glass arch-sanctuary, Mirage Prism Lanterns, Mirage-Veil Goggles, Decoy Prisms, and Shimmering Focus.",
                "Overview & Description:\n" +
                "Bridging reddish Glass Sand dunes across a sunken mirror pool, the Fata Morgana Mirage Arch-Sanctuary (22x22x20) weaves seamless Mirage Ice, Mirage Glass, and Canyon-Strata Glass Sandstone into a soaring twin-ribbed arch.\n\n" +
                "Refractive Lanterns, Optical Gear & Brewing:\n" +
                "▪ Mirage Prism Lantern: A bronze and Glass Sandstone prism lantern (Light 15) that clears Double Vision, Blindness, and Darkness across 16 blocks while cloaking sneaking players within 8 blocks.\n" +
                "▪ Mirage-Veil Goggles: Polarized Silica Glass Plate headgear granting full immunity to Double Vision, Blindness, and Darkness, solid footing across Mirage Ice without sneaking, and outlines on nearby invisible creatures.\n" +
                "▪ Mirage Decoy Prism, Shimmering Focus & Potions: Craft throwable Mirage Decoy Prisms (using Vitreous Needles + Shimmering Mirage Aura) to spawn aggro-drawing Fata afterimages and dazzle foes with Double Vision, channel the upgraded Shimmering Focus to blink backward out of danger, or brew Shimmering Mirage Auras into Potions of Mirage Phasing.",
                "env_mirage_glacier", 1, resolveBiome11Icon("mirage_prism_lantern", Items.LANTERN),
                590f, 0.0f, a_env - 2.66f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_silica_glass_scarab", "Silica Glass-Scarab & Mirage Fata-Sprites", "ENVIRONMENT & NATURE",
                "30 HP solar-focusing Silica Glass-Scarabs that shed Silica Glass Plates alongside 24 HP mirror-twin Mirage Fata-Sprites.",
                "Overview & Description:\n" +
                "Two refractive Mirage-attuned creatures thrive along the sun-baked ice and silica dunes of the Mirage Glacier:\n" +
                "▪ Silica Glass-Scarab (30 HP, 6 Armor): Neutral desert-glacier beetles clad in clay-amber chitin and translucent quartz wing-panes. Feeding Glass Sand, Sand, Quartz, or Amethyst Shards coaxes them to peacefully shed a Silica Glass Plate; if attacked, they angle their quartz wing-panes to flash attackers with fire damage and Double Vision.\n" +
                "▪ Mirage Fata-Sprite (24 HP): Hovering sun-stone and neon-cyan sylphs that focus daytime sunbeams onto optical collectors, condense Shimmering Mirage Auras, and split off mirror afterimage twins when struck.",
                "env_mirage_glacier", 1, resolveBiome11Icon("silica_glass_plate", Items.QUARTZ),
                590f, 0.0f, a_env - 2.76f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_oasis_floes", "Oasis Floes", "ENVIRONMENT & NATURE",
                "Warm unfrozen Amber Springs lined in Vitae Spring Stone, nestled within snowy Silver Pine woods and Frost-Draped Amber-Willows.",
                "Overview & Description:\n" +
                "Oasis Floes carves warm-water thermal basins inside frozen Silver Pine valleys beneath a warm orange-yellow sky and clear humid mist. Steaming Amber Springs lined with Vitae Spring Stone and green grass margins stay completely ice-free year-round, shaded by resin-veined Amber-Wood weeping willows draped in Frost-Draped Willow Leaves and Frost-Draped Willow Vines.\n\n" +
                "Oasis & Glacial Materia Ecology:\n" +
                "▪ Primary Oasis & Secondary Glacial Materia: Favors Oasis (60%), Glacial (30%), and Vapor (10%) Grots.\n" +
                "▪ Peaceful Thermal Sanctuary: Wading in the warm Amber Springs clears freezing chill and gently restores health while Auroral Lily-Pads and Amber Nectar Blossoms flourish along the grass banks.\n" +
                "▪ Amber Resin, Torches & Adhesive: Stripping Amber-Wood Logs yields Amber Chunks to craft fall-cushioning Blocks of Amber Resin, snow-melting Amber Torches (Light 14), and sticky Amber Adhesive (used in Sticky Pistons, Leads, and waxing Copper).",
                "env_biomes", 1, resolveBiome11Icon("frost_willow_leaves", Items.OAK_LEAVES),
                495f, 0.0f, a_env - 2.88f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_willow_bathhouse", "Amber-Willow Bathhouse & Oasis Dew-Basin", "ENVIRONMENT & NATURE",
                "Amber-Wood & Oasis Glass thermal bathhouse, Oasis Dew-Basins, Bottled Amber Nectar, and Oasis Renewal.",
                "Overview & Description:\n" +
                "Nestled beside a weeping Amber-Willow, the Amber-Willow Thermal Bathhouse (22x22x18) shelters an unfrozen Vitae Spring Stone bath and Amber-Wood footbridge under Silver Pine eaves and an Oasis Glass skylight.\n\n" +
                "Thermal Basins, Nectar Ampoules & Gear:\n" +
                "▪ Oasis Dew-Basin: A Vitae Spring Stone, Amber-Wood, and Copper font (Light 12-14) that clears freezing chill, Poison, and Hunger across 10 blocks, keeps Farmland hydrated up to 6 blocks away in icy biomes, and steeps Amber Chunks + Glass Bottles into Bottled Amber Nectar.\n" +
                "▪ Bottled Amber Nectar & Oasis Renewal: Collected from Amber Nectar Blossoms or steeped in an Oasis Dew-Basin—drinkable for 4 hunger, frostbite relief, and 30s Absorption I, or brewed into Potions of Oasis Renewal.\n" +
                "▪ Salamander Wader Hood: Waterproof diving and thermal headgear granting +50% underwater breath duration and full polar-water chill immunity.",
                "env_oasis_floes", 1, resolveBiome11Icon("oasis_dew_basin", Items.CAULDRON),
                590f, 0.0f, a_env - 2.84f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mud_lurker_salamander", "Mud-Lurker Salamander & Oasis Fauna", "ENVIRONMENT & NATURE",
                "36 HP amphibious Mud-Lurker Salamanders (Overworld Thermal-Mud & Nether Magma variants), 96 HP Amber-Weeping Stags, and 48 HP Vapor-Bellows Crabs.",
                "Overview & Description:\n" +
                "Warm spring amphibians and resin-antlered grazers gather around the steaming basins of Oasis Floes:\n" +
                "▪ Mud-Lurker Salamander (36 HP, 4 Armor): Neutral armored amphibians in two regional variants—Overworld Thermal-Mud (basalt-pebble hide with burnt-orange geothermal dorsal plates, healing 1 HP/s in water or mud) and Nether Magma & Soul-Fire (fire-immune lava swimmers with cyan soul-fire dorsal plates). Offering Slimeballs, Kelp, Tropical Fish, Magma Cream, or Amber Chunks coaxes them to shed Waterproof Salamander Skin.\n" +
                "▪ Amber-Weeping Stag & Vapor-Bellows Crab: Crystalline-antlered stags (siphoned with a Glass Bottle for Liquid Vitae-Resin) and steam-venting crabs share the warm grass margins.",
                "env_oasis_floes", 1, resolveBiome11Icon("waterproof_salamander_skin", Items.SLIME_BALL),
                590f, 0.0f, a_env - 2.94f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_dust_crusted_bergs", "Dust-Crusted Bergs", "ENVIRONMENT & NATURE",
                "Flat-topped polar table-icebergs blanketed in weathered Grey Sand, Dust-Crusted Ice, and dry Wind-Blown Dust Scrub.",
                "Overview & Description:\n" +
                "Dust-Crusted Bergs forms dry, wind-scoured coastal table-icebergs beneath a dusty reddish-gold sky and drifting grey silt haze. Massive flat-topped ice islands built from Blue Ice, Packed Ice, and Dust-Crusted Ice sit covered in sheets of weathered Grey Sand and Coarse Gravel without trees, snow layers, or grass.\n\n" +
                "Dust & Glacial Materia Ecology:\n" +
                "▪ Primary Dust & Secondary Glacial Materia: Favors Dust (60%), Glacial (30%), and Arid (10%) Grots.\n" +
                "▪ Dust-Crusted Ice & Grey Sand: Breaking Dust-Crusted Ice without Silk Touch crumbles the rime into 1-2x Grey Sand. Grey Sand smelts straight into Dust Glass and sifts into nuggets, Quartz, and rare Dust-Core Shards with a Copper Silt Sieve.\n" +
                "▪ Wind-Blown Dust Scrub, Dry Fibers & Tough Fiber Rope: Stepping through dry scrub rustles loudly and puffs 3s of Blindness unless your eyes are shielded, while storm gusts can roll scrub downwind. Harvesting yields coal-grade Dry Fibers (80s furnace fuel) woven into diamond-plaited Tough Fiber Rope—a free-hanging climbable line that pays out downward up to 32 blocks when right-clicked with more rope.",
                "env_biomes", 1, resolveBiome11Icon("dust_crusted_ice", Items.PACKED_ICE),
                495f, 0.0f, a_env - 3.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_silt_bound_berg_watch_pylon", "Berg Watch-Pylon, Wind-Baffle Lantern & Sieve", "ENVIRONMENT & NATURE",
                "Table-berg shelter with cliff boarding ropes, brass-louvered Wind-Baffle Lanterns, Copper Silt Sieves, and Dust-Devil Ampoules.",
                "Overview & Description:\n" +
                "Perched atop a flat table-iceberg, the Silt-Bound Berg Watch-Pylon (20x20x22) combines exterior Tough Fiber Rope boarding lines down the sheer ice cliffs, an octagonal Mud Brick and Tuff Brick windbreak shelter with Dust Glass storm slits, a central rope shaft, and four Cut Copper wind-vane sails.\n\n" +
                "Storm Beacons, Prospecting & Ampoules:\n" +
                "▪ Wind-Baffle Lantern: A brass-louvered Copper, Tuff Brick, and Dust Glass beacon (Light 14) that clears dust Blindness and Darkness across 20 blocks while granting Zephyr Weight (-55% fall damage, +1 block jump boost, and dust-blindness immunity).\n" +
                "▪ Copper Silt Sieve: A clean riveted copper pan woven with Tough Fiber Rope (128 durability) that sifts Grey Sand, Sand, Red Sand, and Gravel into Flint, Clay, Iron/Gold/Copper nuggets, Quartz, Emeralds, and Dust-Core Shards.\n" +
                "▪ Dust-Devil Ampoule & Zephyr Weight: Corked Medium Ampoule holding a layered dust-gale vortex—uncork to ride an updraft with 8s of Zephyr Weight while knocking back and blinding nearby foes.",
                "env_dust_crusted_bergs", 1, resolveBiome11Icon("wind_baffle_lantern", Items.LANTERN),
                590f, 0.0f, a_env - 2.99f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_dust_core_golem", "Dust-Core Golem & Silt Sentinels", "ENVIRONMENT & NATURE",
                "60 HP hovering Dust-Core Golems (Polar Ash-Berg & Red Canyon variants) alongside rare Sandstone Golems.",
                "Overview & Description:\n" +
                "Elemental silt sentinels patrol the windswept plateaus of Dust-Crusted Bergs:\n" +
                "▪ Dust-Core Golem (60 HP): Neutral hovering redstone-silt cores orbited by 3 spinning stone shards in two regional variants—Polar Ash-Berg (frosted basalt-ash shards matching Grey Sand and Dust-Crusted Ice) and Red Canyon Silt (chiseled red sandstone shards). Provoking one triggers a 6.0-damage blinding dust blast; injured golems absorb nearby loose sand to heal (+6 HP), and hand-feeding sand at full health can coax them to compact and shed a Dust-Core Shard (which compacts 3x3 patches of loose sand into Sandstone or Tuff and brews Potions of Zephyr Weight).\n" +
                "▪ Sandstone Golem: Rare heavy 4-limbed sentinels occasionally share the widest sandy berg plateaus.",
                "env_dust_crusted_bergs", 1, resolveBiome11Icon("dust_core_shard", Items.REDSTONE),
                590f, 0.0f, a_env - 3.06f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blood_ice_shallows", "Blood-Ice Shallows", "ENVIRONMENT & NATURE",
                "Shallow crimson-glaze polar bays with Sanguine Ice floes, Red Clay Sand seabeds, edible Red Algae mats, and Sanguine Lilies.",
                "Overview & Description:\n" +
                "Blood-Ice Shallows forms sheltered polar coastal bays beneath a dark rose twilight sky and warm crimson sea mist without passive freezing chill. Translucent shelves of Sanguine Ice float across shallow iron-crimson waters carpeted in Red Clay Sand, Red Algae mats, and floating Sanguine Lilies.\n\n" +
                "Blood & Glacial Materia Ecology:\n" +
                "▪ Primary Blood & Secondary Glacial Materia: Favors Blood (60%), Glacial (30%), and Vitae (10%) Grots.\n" +
                "▪ Sanguine Ice & Red Clay Sand: Sanguine Ice glows faintly (Light 3), drifts crimson mist upward, and chimes softly when walked on while injured; breaking it without Silk Touch or a Sanguine Ice-Lancet melts it into water. Red Clay Sand lines the bay floor, packs 2x2 into Sanguine Clay Bricks (with Stairs & Slabs), and smelts directly into Blood Glass.\n" +
                "▪ Red Algae: Coastal crimson dulse mats thriving in water or on Sanguine Ice. Directly edible (3 hunger, halves active Poison & Wither durations, and grants 6s Regeneration I), substitutes for Slimeballs in Sticky Pistons, Leads, and Magma Cream, and crafts Red Dye.",
                "env_biomes", 1, resolveBiome11Icon("sanguine_ice", Items.PACKED_ICE),
                495f, 0.0f, a_env - 3.16f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_crimson_tide_sanctum", "Crimson Tide Sanctum, Tide Lantern & Ice-Lancet", "ENVIRONMENT & NATURE",
                "Half-submerged Blood Glass & Sanguine Clay Brick tide-sanctum with Crimson Tide Lanterns, Sanguine Ice-Lancets, and Sanguine Draught Ampoules.",
                "Overview & Description:\n" +
                "Anchored at sea level in Blood-Ice Shallows, the Crimson Tide Sanctum (20x20x18) opens four tide-archways into a sunken crimson basin blooming with Sanguine Lilies and Red Algae beneath a Blood Glass oculus dome.\n\n" +
                "Coastal Beacons, Blades & Ampoules:\n" +
                "▪ Crimson Tide Lantern: A Deepslate Tile, Cut Copper, and Blood Glass coastal beacon (Light 15, waterloggable) that clears polar chill, Weakness, and Mining Fatigue across 16 blocks while granting Regeneration I to explorers in water or on Sanguine Ice.\n" +
                "▪ Sanguine Ice-Lancet: A fast crimson harvesting blade (192 durability) that harvests all Ice blocks intact without needing Silk Touch, chills hit foes with Slowness I, and siphons 1.5 HP per melee strike.\n" +
                "▪ Sanguine Draught Ampoule & Sanguine Vigor: Uncorking restores 3 Hearts, clears Weakness & Wither, and grants 45s of Sanguine Vigor (+2 Max Hearts, freeze immunity, and melee life-steal).",
                "env_blood_ice_shallows", 1, resolveBiome11Icon("crimson_tide_lantern", Items.LANTERN),
                590f, 0.0f, a_env - 3.13f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_sanguine_sea_angel", "Sanguine Sea-Angel & Blood-Frost Darts", "ENVIRONMENT & NATURE",
                "36 HP hostile amphibious sea-angels that swim in bays, skim low over Sanguine Ice, spit Blood-Frost Darts, and drop Sanguine Heart-Gel.",
                "Overview & Description:\n" +
                "Shoals of predatory Sanguine Sea-Angels (36 HP, Polar Blood-Shallows & Abyssal Garnet variants) haunt the crimson bays:\n" +
                "▪ Amphibious Bay & Ice-Shelf Hunter: Translucent pteropods with a pulsing crimson heart visible inside their bell. They swim gracefully through bay water and skim low over Sanguine Ice shelves without ever beaching, chiming like glass when calm before splitting their head cowl open with a sharp snap and rhythmic heartbeat when hunting.\n" +
                "▪ Blood-Frost Darts & Siphon Lunge: Fires chilling Blood-Frost Darts at mid-range (4.0 damage + Slowness I + freeze buildup) and lunges headfirst up close to siphon 2.5 HP.\n" +
                "▪ Sanguine Heart-Gel: Dropped (1-2x) alongside Average Blood Essence; brews Potions of Sanguine Vigor and crafts Crimson Tide Lanterns, Sanguine Ice-Lancets, and Sanguine Draught Ampoules.",
                "env_blood_ice_shallows", 1, resolveBiome11Icon("sanguine_heart_gel", Items.MAGMA_CREAM),
                590f, 0.0f, a_env - 3.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_astral_skerries", "Astral Skerries", "ENVIRONMENT & NATURE",
                "Barren Starlight Ice & Astral Impactite island chains with 12-28 block ice needles, Stardust Spikes, and living starlight-sky waters.",
                "Overview & Description:\n" +
                "Astral Skerries forms rare polar island chains beneath a deep starlight-indigo sky, glowing purple mist, drifting stardust motes, and midnight starlight-sky channels filled with swirling cosmic nebulae, a Milky-Way dust band, constellation threads, shooting stars, and twinkling stars both day and night.\n\n" +
                "Astral, Glacial & Aurora Materia Ecology:\n" +
                "▪ Primary Astral & Secondary Glacial Materia: Favors Astral (60%), Glacial (30%), and Aurora (10%) Grots alongside Aurora Jellies, Luminoths, and night Glacial Frost-Cores.\n" +
                "▪ Tall Spires & Stardust Crystals: Slender 12-28 block Starlight Ice Pillars and 10-20 block Stardust Spikes (built of Stardust Crystal Blocks and directional Stardust Crystal Clusters) soar from rocky Astral Impactite shelves. Mining clusters yields 2-4 Stardust Fragments (Fortune scaling).\n" +
                "▪ Rime-Star Tussock: Frost-silver coastal sedge thriving directly on ice and stone; brushing through it eases frost buildup and puffs stardust that outlines invisible creatures.",
                "env_biomes", 1, resolveBiome11Icon("starlight_ice", Items.BLUE_ICE),
                505f, 0.0f, a_env - 3.34f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_stardust_skerry_orrery", "Stardust Skerry Orrery, Orrery Lantern & Tuning Chisel", "ENVIRONMENT & NATURE",
                "Astral Glass & Mirror observatory with Celestial Orrery Lanterns, Starlight Tuning Chisels, and Starlight Draught Ampoules.",
                "Overview & Description:\n" +
                "Rising from a Starlight Ice and Astral Impactite skerry ringed by natural Stardust Spikes, the Stardust Skerry Orrery (20x20x22) aligns a sunken Astral Mirror floor dish directly beneath an open sighting slit in its Astral Glass and Astral Marble dome.\n\n" +
                "Observatory Beacons, Tools & Tonics:\n" +
                "▪ Celestial Orrery Lantern: An Engraved Astral Slate and Astral Glass beacon (Light 15, standing or hanging, waterloggable) that clears Darkness and Blindness across 18 blocks, grants Starlight Grace, outlines invisible foes, and accelerates nearby budding Astral crystals at night.\n" +
                "▪ Starlight Tuning Chisel: A 256-durability Resonite-and-Stardust tool that self-repairs under night starlight, harvests crystal clusters for +1 bonus shard (or intact cluster while sneaking), cleanly harvests Starlight Ice, and chimes on Right-Click to ping nearby geodes and invisible creatures.\n" +
                "▪ Starlight Draught Ampoule & Starlight Grace: Restores 2 Hearts, clears Darkness, Blindness, Slowness, and frost buildup, and grants 60s of Starlight Grace (steady Night Vision, +0.5 step height, -60% fall damage, and +12% movement speed; also brewed from Awkward Potion + Stardust Fragment).",
                "env_astral_skerries", 1, resolveBiome11Icon("celestial_orrery_lantern", Items.LANTERN),
                600f, 0.0f, a_env - 3.30f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_starlight_nautilus", "Starlight Nautilus, Barding & Astral Star-Fishing", "ENVIRONMENT & NATURE",
                "36 HP tameable flying & swimming Nautilus mount fed by 7 biome-exclusive cosmic fish species, supporting Saddles and Mount Armors.",
                "Overview & Description:\n" +
                "Pods of peaceful Starlight Nautiluses (36 HP) glide through the starry air and swim icy channels on gentle starlight jets, clad in coiled Starlight spiral chambers and Engraved Astral Slate rims.\n\n" +
                "Biome-Only Star-Fishing, Saddle Flight & Barding:\n" +
                "▪ 7 Astral Skerries Star Fish: Fishing exclusively in Astral Skerries catches Nebula Darters, Starwing Flying-Fish, Starfall Rays, Comet Ribbonfish, Zenith Moonfish, Supernova Puffers, and rare nighttime Astral Lanternfish. Every raw fish tames, heals, breeds, or buffs the Starlight Nautilus (while 5 species cook into Starlight-infused meals).\n" +
                "▪ Saddle Flight & Star-Jet Dash: Equip a Saddle on a tamed Starlight Nautilus for full air flight and underwater swimming (with rider Water Breathing underwater and a chargeable Spacebar Star-Jet Dash).\n" +
                "▪ Mount Armors & Shears: Supports Leather, Copper, Iron, Gold, Diamond, and Netherite mount armors plus craftable Astral Slate Nautilus Armor (+12 Armor, +3.5 Toughness, +35% Knockback Resistance, and night shell regen). Right-click with Shears to remove armor first, then the saddle.",
                "env_astral_skerries", 1, resolveBiome11Icon("astral_nautilus_armor", Items.NAUTILUS_SHELL),
                600f, 0.0f, a_env - 3.38f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aura_glazed_peak", "Aura-Glazed Peak", "ENVIRONMENT & NATURE",
                "High-altitude Mirage-Ice & Blue-Ice spires piercing a sea of valley clouds, with large cliff overhangs, Heart-Root curtains, and Silver Pines.",
                "Overview & Description:\n" +
                "Aura-Glazed Peak rises as rare, jagged polar mountain summits piercing above a billowy sea of clouds into a clear deep-blue sky swept by horizontal white wind currents.\n\n" +
                "Aura & Glacial Materia Ecology:\n" +
                "▪ Primary Aura & Secondary Glacial Materia: Favors Aura (60%), Glacial (30%), and Air (10%) Grots alongside Cloud-Plume Jackalopes, Ovis, Aurorafowl, Aurora Jellies, and rare Zephyr Simurghs.\n" +
                "▪ Dramatic Overhangs, Spires & Cloud Sea: Sheer fluted Blue-Ice serac walls, jagged Calcite Matterhorn spires, natural Mirage-Ice sky arches, and massive cliff-welded ice overhangs jut high above the valley cloud sea, draped with 3-10 block hanging Glacial Heart-Root curtains and narrow conical Silver Pines.\n" +
                "▪ Cloud-Bank Cushion & Buoyant Zephyr Ice: Solidified Cloud-Bank Cushion shelves (Light 3) pool around the mountain waist, negating 100% of fall damage cleanly while letting sneaking climbers sink gently downward; Zephyr Ice floats upward when tossed in water and places directly onto water surfaces.",
                "env_biomes", 1, resolveBiome11Icon("cloud_bank_block", Items.SNOW_BLOCK),
                515f, 0.0f, a_env - 3.52f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cloud_crest_aura_pavilion", "Cloud-Crest Pavilion, Alpenstock & Crampons", "ENVIRONMENT & NATURE",
                "Summit glider pavilion with arrow-deflecting Wind-Baffle Lanterns, Zephyr-Claw Alpenstocks, Cloud-Step Crampons, and Aura Crest potions.",
                "Overview & Description:\n" +
                "Perched atop high Mirage-Ice summits ringed by Cloud-Bank Cushions and windswept Silver Pines, the Cloud-Crest Aura Pavilion (18x18x20) centers a 3x3 Zephyr Updraft Grate launch floor directly beneath an open roof oculus alongside rare Frost-Veiled Glacial Runic Spires.\n\n" +
                "Mountaineer Gear, Shelters & Potions:\n" +
                "▪ Wind-Baffle Lantern: Shelters climbers across 20 blocks from thin summit chill and Mining Fatigue while gently deflecting incoming hostile arrows and projectiles.\n" +
                "▪ Zephyr-Claw Alpenstock: Fast mountaineer ice-axe that carves Ice and stone intact without flooding cliffs; Right-Click against a nearby cliff wall to stop a fall in mid-air and vault upward.\n" +
                "▪ Cloud-Step Crampons: Spiked climbing boots granting crisp zero-slip footing while walking on ice, fast ice-skating speed while sprinting, freeze protection, and 1 mid-air Cloud Double-Jump.\n" +
                "▪ Aura Draught Ampoule & Potion of Aura Crest: Restores 2.5 Hearts, clears Mining Fatigue & frost buildup, and grants Aura Crest (+15% speed, higher jumps, cushioned landings, and summit chill immunity; brewed from Awkward Potion + Aura-Glazed Pinion in pearlescent bottles).",
                "env_aura_glazed_peak", 1, resolveBiome11Icon("zephyr_alpenstock", Items.IRON_PICKAXE),
                610f, 0.0f, a_env - 3.48f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cloud_plume_jackalope", "Cloud-Plume Jackalope & Aura-Glazed Pinions", "ENVIRONMENT & NATURE",
                "22 HP agile snow-hare & Mirage-glazed antlered mountaineer that bounds across chasms on cloud puffs and sheds Aura-Glazed Pinions when fed.",
                "Overview & Description:\n" +
                "Small herds of nimble Cloud-Plume Jackalopes (22 HP) bound effortlessly across icy Aura-Glazed Peak ledges with Arctic-hare charcoal-tipped ears, feathery cheek and tail plumes, and ivory-to-Mirage-Ice branched antlers.\n\n" +
                "Cloud-Puff Bounds & Peaceful Pinion Gifts:\n" +
                "▪ Sure-Footed Cliff Leaper: Never slips on ice, takes zero fall damage, stands upright on lookout to sniff the wind, and leaps across wide mountain chasms on soft cloud puffs.\n" +
                "▪ Feeding & Pinion Shedding: Tempted and bred with Aura-Drift Sedge, Golden Carrots, Carrots, or Dandelions. Feeding an adult Aura-Drift Sedge or a Golden Carrot makes it happily shake its coat, blessing the feeder with 30s of Aura Crest and peacefully shedding 1x Aura-Glazed Pinion.",
                "env_aura_glazed_peak", 1, resolveBiome11Icon("aura_glazed_pinion", Items.FEATHER),
                610f, 0.0f, a_env - 3.57f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_silver_pine_taiga", "Silver-Pine Taiga", "ENVIRONMENT & NATURE",
                "Snow-dusted ancient Silver-Pine valleys beneath an icy green-blue sky, warm grey ground mist, falling silver needles, and unfrozen Silver Taiga Pools.",
                "Overview & Description:\n" +
                "Silver-Pine Taiga is a peaceful cold woodland of towering 2x2 Cathedral Silver Pines and slender Boreal Silver Pines beneath a soft icy green-blue sky and rolling warm-grey ground mist.\n\n" +
                "Overgrowth, Glacial & Taiga Materia Ecology:\n" +
                "▪ Primary Overgrowth & Secondary Glacial Materia: Favors Overgrowth (60%), Glacial (30%), and Taiga (10%) Grots alongside Arctic Lynxes, Overgrowth Ovis, Aurorafowl, and rare Amber-Weeping Stags.\n" +
                "▪ Silver Taiga Pools & Boreal Forest Floor: Crystal-clear unfrozen Silver Taiga Pools and stepped spring rills stay completely ice-free over warm Vitae-Spring Stone beds, easing lingering freeze buildup for travelers descending from Polar peaks. Moss Blocks, Coarse Dirt, Podzol, Blue Frozen Moss, Hoarfrost Wintergreen, and thin Snow layers blanket the valley floor.\n" +
                "▪ Falling Silver Needles & Silver Needle Carpet: Metallic silver-green pine needles drift continuously from Silver Pine boughs; shearing leaves gathers Silver Needles to weave pure pine-needle Silver Needle Carpet layers (+10% walk speed, 35% fall cushion, muffled footsteps, and hostile spawn blocking).",
                "env_biomes", 1, resolveBiome11Icon("silver_needle_carpet", Items.MOSS_CARPET),
                525f, 0.0f, a_env - 3.72f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_silver_pine_ranger_lodge", "Silver-Pine Ranger Lodge, Warden Lantern & Timber-Hatchet", "ENVIRONMENT & NATURE",
                "Nordic timber lodge with unfrozen spring courtyard, Silver-Pine Warden Lanterns, Boreal Timber-Hatchets, and Boreal Vigor potions.",
                "Overview & Description:\n" +
                "Nestled in mossy valley clearings beside an unfrozen Silver Taiga Pool, the Silver-Pine Ranger Lodge (20x20x18) pairs Silver Pine timber framing, Taiga and Overgrowth Glass gables, a stone campfire hearth, a climbable Tough Fiber Rope mezzanine loft, and two forester supply chests.\n\n" +
                "Forester Lanterns, Tools & Boreal Vigor:\n" +
                "▪ Silver-Pine Warden Lantern: Framed in Silver Pine, cyan Arcanite, and Taiga Glass (Light 15, standing or hanging, waterloggable); projects a 16-block Boreal Shelter aura that clears Freezing and Slowness, gently speeds up nearby sapling/moss/wintergreen growth, and outlines prowling monsters within 12 blocks under dark canopies.\n" +
                "▪ Boreal Timber-Hatchet: Forged with a continuous cyan Arcanite cutting edge enclosing a glowing Materia resonance core; fells up to 12 connected trunk logs top-down (hold Sneak to chop 1 block cleanly), harvests Leaves and Silver Needles intact like Shears, and bursts 5s of Boreal Vigor when stripping bark or felling trees.\n" +
                "▪ Boreal Draught Ampoule & Potion of Boreal Vigor: Restores 2.5 Hearts, clears Freezing, Slowness, Mining Fatigue, and Poison, and grants Boreal Vigor (+15% speed, +20% chop/mine haste, solid Powder-Snow footing, and gentle woodland regeneration; brewed from Awkward Potion + Thick Tundra Fur or Silver Needles).",
                "env_silver_pine_taiga", 1, resolveBiome11Icon("boreal_timber_hatchet", Items.IRON_AXE),
                625f, 0.0f, a_env - 3.69f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_arctic_lynx", "Arctic Lynx & Thick Tundra Fur", "ENVIRONMENT & NATURE",
                "36 HP silent snowshoe-pawed boreal stalker that walks atop Powder Snow without sinking and peacefully sheds Thick Tundra Fur when brushed or fed.",
                "Overview & Description:\n" +
                "Calm, observant Arctic Lynxes (36 HP, Silver-Tuft Tundra Stalkers) prowl silently through Silver-Pine Taiga mist with wide snowshoe paws, flared snowy cheek ruffs, amber-jade feline eyes, jet-black ear tassels with white spots, and short black-tipped bobtails.\n\n" +
                "Powder-Snow Stride & Peaceful Fur Shedding:\n" +
                "▪ Boreal Adaptation: Walks effortlessly atop Powder Snow and deep snow layers without sinking or freezing, hunting wild rabbits on occasion and leaping 6 blocks only if provoked.\n" +
                "▪ Brushing, Feeding & Thick Tundra Fur: Tempted and bred with Raw Rabbit or Raw Aurorafowl (and fed Raw Salmon). Right-clicking a calm adult Lynx with a Brush or feeding it Raw Rabbit, Raw Salmon, or Raw Aurorafowl (60s cooldown) makes it happily groom and shake its winter ruff—blessing nearby players with 30s of Boreal Vigor and peacefully shedding 1x Thick Tundra Fur (used for Boreal Vigor potions, Boreal Timber-Hatchets, Boreal Draught Ampoules, Wool, Leather, and Bundles).",
                "env_silver_pine_taiga", 1, resolveBiome11Icon("thick_tundra_fur", Items.RABBIT_HIDE),
                625f, 0.0f, a_env - 3.81f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cragged_scree", "Cragged Scree", "ENVIRONMENT & NATURE",
                "Dry steep mountain-base gravel slides beneath a dusty grey-indigo sky, studded with geometric Quartz & Aegis monoliths and silver Shielding Bramble webs.",
                "Overview & Description:\n" +
                "Cragged Scree forms dry mountain-base talus slopes beneath a dusty grey-indigo sky, dry quartz-slate haze, and wind-skittered silica dust, free of snow or rain.\n\n" +
                "Arid, Aegis & Dust Materia Ecology:\n" +
                "▪ Primary Arid & Secondary Aegis Materia: Favors Arid (60%), Aegis (30%), and Dust (10%) Grots alongside monumental Aegis Tortoises, Rime-Back Ovis, Patina Ovis, Dust-Core Golems, and rare piedmont Frost-Tusk Mammots.\n" +
                "▪ Loose Gravel Slides & Shielding Bramble Webs: Steep slopes of Coarse Gravel, Gravel, Coarse Dirt, fragmented stone, and Loose Scree Slabs cascade down fractured Andesite and Tuff mountain bases. Stepping onto unreinforced Loose Scree Slabs triggers a gravel slide moments later unless you sneak, whereas crawling metallic silver Shielding Bramble veins lock adjacent scree slabs within 2 blocks into solid mountaineer footpaths.\n" +
                "▪ Geometric Quartz Monoliths & Quartz Rubble: Hexagonal Quartz Pillars and glowing Aegis Quartz spires jut from collars of mineral-rich Quartz Rubble—which drops Quartz and Aegis Quartz when mined, or sifts with a Copper Silt Sieve for richer crystal yields alongside hardy Quartz Rock-Saxifrage tufts.",
                "env_biomes", 1, resolveBiome11Icon("quartz_rubble", Items.GRAVEL),
                535f, 0.0f, a_env - 3.94f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aegis_scree_redoubt", "Aegis Scree Redoubt, Scree Lantern & Runic Mattock", "ENVIRONMENT & NATURE",
                "Mountain-pass watch-bastion with Aegis Scree Lanterns, Shield-Head Runic Scree Mattocks, and Bastion Poise potions.",
                "Overview & Description:\n" +
                "Commanding dry rocky passes beside a Geometric Quartz Monolith, the Aegis Scree Redoubt (20x20x19) pairs Tuff Bricks, Polished Andesite, and blast-resistant Aegis-Plated Stone with Aegis and Arid Glass embrasures, a Shielding Bramble scree parapet, a climbable Tough Fiber Rope watch-turret hoist, and two prospector supply chests.\n\n" +
                "Bastion Lanterns, Prospector Tools & Bastion Poise:\n" +
                "▪ Aegis Scree Lantern: Framed in Tuff Bricks, dark-gunmetal Viscanite, and cyan Arcanite warding rings around an Aegis Quartz core (Light 15, standing or hanging, waterloggable); stabilizes Loose Scree Slabs across 16 blocks, grants Bastion Poise, clears Slowness and Mining Fatigue, and outlines monsters on shadowy crags within 12 blocks.\n" +
                "▪ Runic Scree Mattock: Forged with a hexagonal Runic Aegis Shell shield-head, front scree-trenching adze, and faceted quartz hammer-poll; mines both Pickaxe and Shovel blocks at Diamond speed, yields bonus Quartz on Quartz Rubble and gravel, passively stabilizes Loose Scree Slabs, harvests Shielding Bramble intact, and raises a 1.5s Right-Click Runic Bastion Guard that deflects incoming projectiles with zero durability loss.\n" +
                "▪ Bastion Draught Ampoule & Potion of Bastion Poise: Restores 3 Hearts, clears Slowness, Mining Fatigue, Weakness, and Levitation, and grants Bastion Poise (+4 Armor, +50% Knockback Resistance, -25% projectile/explosion damage, +0.5 step height, Shielding Bramble immunity, and safe scree traversal; brewed from Awkward Potion + Runic Aegis Shell Shard).",
                "env_cragged_scree", 1, resolveBiome11Icon("runic_scree_mattock", Items.DIAMOND_PICKAXE),
                635f, 0.0f, a_env - 3.93f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aegis_tortoise", "Aegis Tortoise & Runic Aegis Shell Shards", "ENVIRONMENT & NATURE",
                "120 HP runic granite citadel tortoise that deflects arrows when retracted, unleashes seismic stomps, and peacefully yields Runic Aegis Shell Shards.",
                "Overview & Description:\n" +
                "Monumental Aegis Tortoises (120 HP, 10 Armor, Ancient Citadel Bastions) roam Cragged Scree slopes on four stout granite-pillar legs beneath a tiered octagonal stone carapace crowned with a miniature crenellated bastion shrine and levitating cyan Aegis Quartz beacon.\n\n" +
                "Impenetrable Shell Fortress & Peaceful Shard Harvest:\n" +
                "▪ Talus Mastery & Shell Retraction: Climbs steep scree slides effortlessly without collapsing Loose Scree Slabs or taking Shielding Bramble damage. If attacked, tucks completely into a grounded stone bunker (+24 bonus Armor Toughness for 30 total, -80% damage, and 100% arrow/projectile deflection) and slams the ground with a Seismic Stomp shockwave.\n" +
                "▪ Peaceful Scrape & Mineral Feeding: Tempted and bred with Quartz Rock-Saxifrage or Aegis-Spire Petals. Right-clicking an adult Tortoise with a Brush, Runic Scree Mattock, Pickaxe, or feeding it Quartz, Aegis Quartz, or Quartz Rock-Saxifrage (80s cooldown) peacefully yields 1-2x Runic Aegis Shell Shards with zero harm and blesses nearby players with 30s of Bastion Poise.",
                "env_cragged_scree", 1, resolveBiome11Icon("runic_aegis_shell_shard", Items.TURTLE_SCUTE),
                635f, 0.0f, a_env - 4.05f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_shaded_ridge", "Shaded Ridge", "ENVIRONMENT & NATURE",
                "High dark Deepslate & Basalt Column mountain chains under a permanent violet-cyan Total Solar Eclipse, studded with living 4-stage Void Quartz spires.",
                "Overview & Description:\n" +
                "Shaded Ridge forms high alpine mountain chains beneath a deep eclipse-violet sky, a glowing violet-and-cyan Total Solar Eclipse, dimmed twilight peaks, and crawling dark slate ledge mist (shaded crevices with block light <= 5 keep undead from burning in daytime unless within 16 blocks of an Eclipse Ridge Lantern).\n\n" +
                "Eclipse, Aegis & Umbral Materia Ecology:\n" +
                "▪ Primary Eclipse & Secondary Aegis Materia: Favors Eclipse (60%), Aegis (30%), and Umbral (10%) Grots alongside sure-footed Eclipse Crag-Ibexes, Rime-Back Ovis, Patina Ovis, Overgrowth Ovis, Veil Foxes, and Cryo-Static Hedgehogs.\n" +
                "▪ Void Quartz Masonry & 4-Stage Crystal Growth: Jagged Basalt-Quartz Spires, Dual-Quartz Monoliths, cliff-welded Basalt Cornices, Organ-Pipe Palisades, Natural Arches, and Quartz-Vein Couloirs embed chiming Void Quartz Blocks (Light 4, footstep-muffling) and living Budding Void Quartz hearts (Light 4) that sprout Small -> Medium -> Large Buds -> Void Quartz Clusters across all 6 faces (dropping Quartz, Void Crystal Shards, and Aegis Quartz).\n" +
                "▪ Penumbra Bellwort & Alpine Crag Flora: Bioluminescent Penumbra Bellwort (Light 3, crafting 2x Purple Dye), fall-cushioning Blue Frozen Moss tarn rims, Shadowed Eclipse Moss undercuts, and Resistance-granting Aegis-Spire Orchids cling directly to basalt, Deepslate, and Void Quartz.",
                "env_biomes", 1, resolveBiome11Icon("void_quartz_block", Items.QUARTZ_BLOCK),
                545f, 0.0f, a_env - 4.16f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_eclipse_ridge_bastion", "Eclipse Ridge Bastion, Ridge Lantern & Crag-Pick", "ENVIRONMENT & NATURE",
                "Octagonal basalt watch-sanctuary with Eclipse Ridge Lanterns, wall-belaying Eclipse Climber's Crag-Picks, and Umbral Aegis potions.",
                "Overview & Description:\n" +
                "Crowning sheer basalt overlooks in Shaded Ridge, the Eclipse Ridge Bastion (20x20x21) pairs Basalt Columns, Runed Basalt Pillars, Chiseled Eclipse Basalt, Deepslate Tiles, and Aegis-Plated Stone with Eclipse and Penumbra Glass lancet windows, twin Budding Void Quartz & Aegis Quartz spire buttresses, a sunken Shadowed Eclipse Moss stealth undercroft, a Tough Fiber Rope watch-belfry climb, and two ridge chests.\n\n" +
                "Ridge Beacons, Belaying Picks & Umbral Aegis:\n" +
                "▪ Eclipse Ridge Lantern: Framed in Chiseled Eclipse Basalt, Eidolite, Eclipse Glass, and an Eclipse Ibex Horn (Light 15, standing or hanging, waterloggable); grants Umbral Aegis and clears Blindness & Darkness across 16 blocks, cancels undead daytime shade-protection, and outlines monsters lurking in dark shadow (block light <= 5) within 14 blocks.\n" +
                "▪ Eclipse Climber's Crag-Pick: Diamond-tier pickaxe (520 durability, +25% mining speed in light <= 7) forged from an Eclipse Ibex Horn, Eidolite Ingot, Viscanite Ingot, Tough Fiber Rope, and Sticks. Harvests Void/Aegis Quartz buds/clusters and Shadowed Eclipse Moss intact, anchors/climbs/rappels sheer cliff walls passively while sneaking, and Right-Clicks (5s cooldown) to grapple up to 10m rock ledges with 4s of Umbral Aegis.\n" +
                "▪ Penumbra Draught Ampoule & Potion of Umbral Aegis: Restores 3 Hearts, clears Blindness, Darkness, and Slowness, and grants Umbral Aegis (+4 Armor / +6 Strong, -50% fall damage, Blindness/Darkness immunity, steady Night Vision, and -35%/-50% monster detection range; brewed from Awkward Potion + Eclipse Ibex Horn, extendable with Redstone or strengthened with Glowstone Dust).",
                "env_shaded_ridge", 1, resolveBiome11Icon("eclipse_climbers_pick", Items.DIAMOND_PICKAXE),
                645f, 0.0f, a_env - 4.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_eclipse_ibex", "Eclipse Crag-Ibex & Eclipse Ibex Horns", "ENVIRONMENT & NATURE",
                "44 HP corona-horned cliff sentinel that vaults sheer ledges, rams shadow-lurking monsters, and peacefully sheds Eclipse Ibex Horns when brushed or fed.",
                "Overview & Description:\n" +
                "Sure-footed Eclipse Crag-Ibexes (44 HP, 6 Armor) patrol sheer Shaded Ridge crags with dark basalt-slate coats, silver-frosted flanks, and twin swept scimitar horns rimmed in glowing violet-and-cyan eclipse corona light.\n\n" +
                "Cliff Vaults, Aegis Corona Ram & Peaceful Horn Shedding:\n" +
                "▪ Sheer Crag Mastery & Sentinel Ram: Takes zero fall damage on stone, basalt, Deepslate, moss, and quartz crags, ignores freezing/powder snow, and vaults 2-4 block rock ledges. Neutral toward travelers unless provoked, while proactively ramming hostile monsters lurking in dark shadow (block light <= 7, excluding Creepers) with heavy knockback, Slowness II, and 5s Glowing.\n" +
                "▪ Peaceful Brush & Flora Feeding: Tempted and bred with Penumbra Bellwort (and fed Aegis-Spire Petals/Orchids, Blue Frozen Moss, or Shadowed Eclipse Moss). Right-clicking a calm adult Ibex with a Brush or feeding it any of those alpine plants (60s cooldown) triggers a resonant corona ward bleat—shedding 1x Eclipse Ibex Horn peacefully and blessing the player with 30s of Umbral Aegis.",
                "env_shaded_ridge", 1, resolveBiome11Icon("eclipse_ibex_horn", Items.GOAT_HORN),
                645f, 0.0f, a_env - 4.27f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_vaporous_alpine", "Vaporous Alpine", "ENVIRONMENT & NATURE",
                "Warm terraced hot springs, erupting Geyser Spouts, cream-pearl Geyser Sinter basins, and misty alpine valleys.",
                "Overview & Description:\n" +
                "Vaporous Alpine forms warm geothermal mountain valleys beneath a soft periwinkle-mist sky, rose-pearl vapor haze, an ice-crystal solar halo, turquoise hot-spring pools, and deep rolling cloud banks, serving as a peaceful thermal sanctuary where wading in warm pools grants Regeneration I and rapidly thaws freeze buildup.\n\n" +
                "Vapor, Aura & Glacial Materia Ecology:\n" +
                "▪ Primary Vapor & Secondary Aura Materia: Favors Vapor (60%), Aura (30%), and Glacial (10%) Grots alongside pack-roaming Vapor-Mist Wolves, Vapor-Bellows Crabs, Cloud-Plume Jackalopes, Rime-Back & Overgrowth Ovis, Aurorafowl, and fumarole Geyser Wiggle Worms.\n" +
                "▪ Terraced Hot Springs, Geyser Sinter & Geyser Spouts: Natural geothermal formations sculpt stepped Geyser Sinter (Light 1, thaws freeze underfoot and conducts geothermal steam up to 3 blocks laterally to Vapor Condensers) and Calcite travertine pools around erupting Geyser Spouts (Light 3, 6s cycle or continuous with Redstone, launching travelers upward with 5s Slow Falling and zero burn while blasting hostile monsters with hot steam).\n" +
                "▪ Geyser Plumes & Thermal Flora: Geyser Spouts and Steam Vents send up turquoise water spray and billowing steam clouds ringed by dew-beaded Alpine Mist-Bells (Light 4, Pink Dye), crouch-camouflaging Mist-Veil Ferns (-50% mob detection), and Vapor-Weaver Lichen.",
                "env_biomes", 1, new ItemStack(ModBlocks.GEYSER_SPOUT.get()),
                555f, 0.0f, a_env - 4.38f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_vapor_veil_pavilion", "Vapor-Veil Thermal Pavilion & Alpine Vapor Lantern", "ENVIRONMENT & NATURE",
                "Timber-and-sinter alpine bathhouse with twin soaking pools, central Geyser Spout elevator, and mist-parting Alpine Vapor Lanterns.",
                "Overview & Description:\n" +
                "Terraced into warm Vaporous Alpine valleys on a natural Tuff, Basalt, Calcite, and Geyser Sinter foundation, the Vapor-Veil Thermal Pavilion (20x20x19) pairs Silver Pine and Amber-Wood joinery with Vapor, Aura, and Peach Glass skylights, twin Steam-Vent soaking pools feeding 2 active Vapor Condensers, an open central Geyser Spout updraft elevator framed by 3 Vapor Lift Mats, a continuous Tough Fiber Rope climb to the high mist-lookout loft, two supply chests, and a resident Vapor-Mist Wolf.\n\n" +
                "Sanctuary Lanterns, Bellows & Vapor Veil Tonics:\n" +
                "▪ Alpine Vapor Lantern: Forged from Iron Ingots, Iron Nuggets, Geyser Sinter, Vapor-Mist Pelt, and a Torch with wind-baffle louvers (Light 15, standing or hanging, waterloggable); every 2 seconds clears Blindness, Darkness, and freeze across 18 blocks, grants Vapor Veil across 12 blocks, and outlines hostile monsters with Glowing within 14 blocks.\n" +
                "▪ Three-Tier Geyser-Draft Bellows: Crafted in Arcanite (384 durability, 1.00x), Resonite (576, 1.15x), and Viscanite (832, 1.30x) tiers for portable downward geyser jumps, forward steam-cone crowd control & Lava-to-Smooth-Basalt cooling, and intact flora shearing.\n" +
                "▪ Vapor Draught Ampoule & Potion of Vapor Veil: Restores 3 Hearts, clears fire, freeze, Blindness, and Slowness, and wraps travelers in buoyant, mist-cloaking Vapor Veil.",
                "env_biome_vaporous_alpine", 1, new ItemStack(ModBlocks.ALPINE_VAPOR_LANTERN.get()),
                655f, 0.0f, a_env - 4.37f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_vapor_mist_wolf", "Vapor-Mist Wolf & Vapor-Mist Pelts", "ENVIRONMENT & NATURE",
                "Tameable 34 HP dorsal-chimney hot-spring wolf with Bone & Meat taming, ghostly mist camouflage, pack games, and mist chorus howling.",
                "Overview & Description:\n" +
                "Lithe, observant Vapor-Mist Wolves (34 HP, 4 Armor) roam Vaporous Alpine terraces in close-knit packs, distinguished by their mist-silver and slate coat, glowing turquoise eyes, and three sintered-basalt dorsal steam-chimneys pulsing along the spine.\n\n" +
                "Bone & Meat Taming, Companion Bond & Pelt Shedding:\n" +
                "▪ Bone & Meat Taming: Wild Vapor-Mist Wolves can be tamed with Bones or any raw or cooked Meat (crouching quietly nearby builds trust and speeds up taming). Once tamed, right-click to toggle sitting or following, sneak-right-click with an empty hand to pet them or retrieve carried items, or hand a deeply bonded wolf an item stack while sneaking to hold safely in its mist pouch.\n" +
                "▪ Hot-Spring Courser & Mist-Camouflage: Completely immune to hot floors, freezing, and fall damage. While calm in rain, water, geyser plumes, rolling ground mist, or playing Hide-and-Seek, its coat fades nearly invisible; if provoked or defending its owner, it unleashes a non-destructive Warm Geyser Vapor Puff (4.0 damage, knockback, and Blindness).\n" +
                "▪ Pack Games, Mist Chorus & Peaceful Pelt Care: Packs play Mist-Tag, Hide-and-Seek, Leapfrog, Crag King-of-the-Hill, Mirror Poses, and Bone Toss, nap beside sleeping owners, fetch thrown Sticks and Bones, bring alpine gifts, cleanse freeze and poison with warm steam shakes, and sing synchronized nocturnal howling choruses—learning nine mystical melodies plus seven rare secret easter-egg songs after hearing a playing Jukebox (or when given certain famous Name Tags). Brushing or feeding an adult Wolf an Alpine Mist-Bell or meat (60s cooldown) peacefully sheds 1x Vapor-Mist Pelt and grants 10s of Vapor Veil.",
                "env_biome_vaporous_alpine", 1, new ItemStack(ModItems.VAPOR_MIST_PELT.get()),
                655f, 0.0f, a_env - 4.49f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_boreal_heath", "Boreal Heath", "ENVIRONMENT & NATURE",
                "Rolling withered-sod moorlands, Rotten Peat hags, Necrotic Slime blight pools, and cold chartreuse rot-mist.",
                "Overview & Description:\n" +
                "Boreal Heath forms decaying northern moorlands beneath a pale yellow-green sky, cold green rolling rot-mist, withered grey-brown grass sod, and murky Blight Pools rimmed in Mud and Necrotic Slime.\n\n" +
                "Blight, Overgrowth & Barrow Materia Ecology:\n" +
                "▪ Primary Blight & Secondary Taiga Materia: Favors Blight (60%), Overgrowth (30%), and Barrow (10%) Grots alongside burrowing Boreal Mire-Badgers, Peat-Mud Kelpies, Mycelial Spore-Weavers, and nocturnal Barrow-Crypt Glow-Owls.\n" +
                "▪ Rotten Peat, Blight Pools & Necrotic Slime: Moorland hollows feature hollow Spruce stumps, stacked Rotten Peat drying ricks (smelts 12 items per block, cushions falls by 55%, and nourishes mushrooms & moss), and Mud-and-Necrotic-Slime blight pools that inflict Poison I and Slowness unless sneaking, insulated, or protected by Mire-Ward.\n" +
                "▪ Boreal Blight-Heather: Chartreuse-dusted moorland shrub (Light 3, Magenta Dye) that thrives on Rotten Peat, Mud, and Necrotic Soil, cares for Boreal Mire-Badgers, and brews Potions of Mire-Ward.",
                "env_biomes", 1, new ItemStack(ModBlocks.ROTTEN_PEAT.get()),
                555f, 0.0f, a_env - 4.62f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_boreal_peat_shieling", "Boreal Peat-Cutter's Shieling & Peat-Ward Lantern", "ENVIRONMENT & NATURE",
                "Timber-and-peat bog croft with raised boardwalks, peat-drying shed, stone hearth, and poison-cleansing Peat-Ward Lanterns.",
                "Overview & Description:\n" +
                "Grounded on a natural stone and Rotten Peat foundation, the Boreal Peat-Cutter's Shieling (20x20x18) spans a contained Mud-and-Necrotic-Slime blight pool via raised Spruce boardwalks, pairing a stacked peat-drying shed with a warm stone-hearth cabin, herbalist loft, 5 Peat-Ward Lanterns, 2 chests, and a resident Boreal Mire-Badger.\n\n" +
                "Peat-Ward Lantern Sanctuary:\n" +
                "Crafted from 4x Viscanite Nuggets, 2x Rotten Peat, 1x Boreal Blight-Heather, and 1x Torch (Light 15, standing or hanging, waterloggable). Every 2 seconds it clears Poison, Wither, and Slowness across 16 blocks, grants Mire-Ward across 12 blocks, and outlines lurking monsters with Glowing within 14 blocks.",
                "env_biome_boreal_heath", 1, new ItemStack(ModBlocks.PEAT_WARD_LANTERN.get()),
                655f, 0.0f, a_env - 4.61f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_boreal_mire_badger", "Boreal Mire-Badger & Bog Purification", "ENVIRONMENT & NATURE",
                "38 HP striped bog-badger with a Rotten-Peat & Blight-Cap mantle, heavy digging claws, and peaceful Mud-to-Rotten-Peat purification.",
                "Overview & Description:\n" +
                "Stocky, fearless Boreal Mire-Badgers (38 HP, 6 Armor) prowl Boreal Heath hummocks and peat burrows, sporting a striped black-and-cream mask, glowing chartreuse eyes, heavy digging foreclaws suited to steep bog hummocks, and a mossy Rotten-Peat and Soot-Veil Blight-Cap back mantle.\n\n" +
                "Bog Purification & Peaceful Care:\n" +
                "▪ Poison & Mire Immunity: Walks unhindered through Necrotic Slime and toxic bog mud.\n" +
                "▪ Brush & Boreal Blight-Heather Care: Right-clicking a calm adult Badger with a Brush or feeding it Boreal Blight-Heather, mushrooms, or Sweet Berries (60s cooldown) triggers an energetic peat-forage dig and spore shake—purifying nearby Mud or Necrotic Slime Patches into rich Rotten Peat, popping 1-2x Rotten Peat, and granting nearby players 15s of Mire-Ward.",
                "env_biome_boreal_heath", 1, new ItemStack(ModBlocks.BOREAL_HEATHER.get()),
                655f, 0.0f, a_env - 4.73f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_lightning_peak", "Lightning Peak", "ENVIRONMENT & NATURE",
                "Jagged dry stone spires, banded raw copper strata, sprawling storm cloud banks, and ground-zap lightning.",
                "Overview & Description:\n" +
                "Lightning Peak rises into jagged, windswept grey stone spires beneath a stormy yellow-grey sky where wide, flat-bottomed dark storm cloud banks and wind-sheared anvil thunderheads crown the summits—visible from far across neighbouring biomes as lightning jumps across the sky gaps between cloud banks and strikes down onto Lightning Rods, raw copper bands, and ungrounded metal armor without snow blankets or ice sheets.\n\n" +
                "Lightning & Aegis Materia Ecology:\n" +
                "▪ Banded Raw Copper Strata & Fulgurite Craters: Spires climbing above high mountain elevations break open with crisp geological bands of Block of Raw Copper and Copper Ore, Aegis-Plated Stone monoliths, fused Fulgurite glass craters, sideways lightning-felled Fulgurite Pines, and Shielding Bramble.\n" +
                "▪ Native Mountain Fauna: Home to copper-streaked Patina Ovis grazing exposed mineral seams (shearing yields Patina Aegis Plates), ridge-soaring Zephyr-Simurghs that screech before storms and shed Simurgh Feathers, Cryo-Static Hedgehogs, Storm Kites, mountain Goats, and Grots attuned to Lightning (60%), Aegis (30%), and Storm (10%) Materia.\n" +
                "▪ Ground-Strike Shock Radius & Static Grounding: Cloud-to-ground lightning blasts an electric shock ring across the ground around its impact point, zapping anyone standing too close (carrying a Grounding Coil halves incoming lightning shocks and stores the charge!). Sprinting or running in iron, gold, or chainmail armor for 30 continuous seconds also builds up Static Charge unless grounded by a Grounding Coil, insulated boots, sneaking, Potions of Galvanic Surge or Bastion Poise, Static Conductive Mats, or nearby Lightning Rods and Aegis Scree Lanterns.",
                "env_biomes", 1, new ItemStack(Items.LIGHTNING_ROD),
                555f, 0.0f, a_env - 4.86f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_galvanic_faraday_relay", "Galvanic Faraday Crag-Relay", "ENVIRONMENT & NATURE",
                "Raw-copper-ribbed Spruce mountain relay station protected by four corner Lightning Rod pylons, Fulgurite channels, and a Simurgh Wind Turbine.",
                "Overview & Description:\n" +
                "Anchored onto high rocky Lightning Peak saddles, the Galvanic Faraday Crag-Relay pairs a natural Stone, Andesite, Tuff, and Aegis-Plated Stone terrace laced with glowing Fulgurite grounding channels with four corner Lightning Rod pylons and a Spruce timber cabin spanned by Block of Raw Copper roof ribs.\n\n" +
                "Grounded Faraday Sanctuary & Supplies:\n" +
                "▪ Safe Static Grounding: Stepping onto the relay terrace or inside its Static Conductive Mat cabin clears lingering chill and grants Galvanic Surge so travelers in metal armor never build Static Charge.\n" +
                "▪ Relay Equipment & Paddock: Houses a Biomass Capacitor workbench, a rooftop Simurgh Wind Turbine mast, 5 Aegis Scree Lanterns, 2 supply chests stocked with Raw Copper, Copper Ingots, Grounding Coils, Patina Aegis Plates, and Simurgh Feathers, and a sheltered mineral paddock tending a resident Patina Ovis.",
                "env_biome_lightning_peak", 1, new ItemStack(ModBlocks.SIMURGH_WIND_TURBINE.get()),
                655f, 0.0f, a_env - 4.86f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_frost_tomb_barrow", "Frost-Tomb Barrow", "ENVIRONMENT & NATURE",
                "Cold pine forest of permafrost burial mounds, stone dolmens, Necrotic Rose-of-Jericho, and undead-empowering Necrotic Cold.",
                "Overview & Description:\n" +
                "Frost-Tomb Barrow unfolds across deep inland boreal hills beneath a brooding overcast purple sky and banks of cold grey ground mist curling between frosted Silver-Pines, earthen tumulus burial mounds, rough stone dolmens, and standing menhir circles.\n\n" +
                "Barrow & Taiga Materia Ecology:\n" +
                "▪ Permafrost Burial Grounds & Necrotic Flora: Floors blend Podzol, Coarse Dirt, Packed Ice, Necrotic Soil, and Barrow Moss carpeted with Necrotic Rose-of-Jericho, Rime-Cap Mushrooms, Grave-Moss, and Crypt-Grave Roots.\n" +
                "▪ Native Wildlife & Tomb Prowlers: Roosted by Barrow Crypt-Glow Owls on dead pine snags alongside Aegis Tortoises, Rime Shepherds, Barrow Hounds, Cryo-Stalkers, rare forest-stalking Obsidian Wendigos, and Grots attuned to Barrow (60%), Taiga (30%), and Glacial (10%) Materia.\n" +
                "▪ Necrotic Cold & Lantern Wards: The frigid tomb gloom empowers Undead and Barrow Hounds with Strength and Resistance while shielding daytime undead from sunlight fire—unless held at bay within 14 blocks of a Crypt-Siphon Lantern or Silver-Pine Warden Lantern.",
                "env_biomes", 1, new ItemStack(ModBlocks.NECROTIC_ROSE_OF_JERICHO.get()),
                555f, 0.0f, a_env - 5.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_frost_barrow_catacombs", "Grand Frost-Barrow Catacombs & Ancient Tomb Masonry", "ENVIRONMENT & NATURE",
                "Sprawling subterranean passage-grave catacombs guarded by eight monster spawners, Frost-Draft Trap Stones, Burial Urns, and a Barrow Wight Golem.",
                "Overview & Description:\n" +
                "Entered through a half-buried earthen tumulus mound and megalithic stone lintel archway, the Grand Frost-Barrow Catacombs plunge across three underground tiers and sixteen weathered burial chambers—spanning fluted pillar halls, a sunken permafrost chasm bridge, long East and West burial wings, a hidden cracked-wall tomb nook, twin vanguard guard crypts, and a sunken Blue-Ice sanctum.\n\n" +
                "Ancient Tomb Blocks & Delving Hazards:\n" +
                "▪ Ancient Barrow Pillar & Chiseled Barrow Stone: Eroded fluted columns and carved stone death-mask reliefs crafted or stonecut from Barrow Stone Bricks.\n" +
                "▪ Frost-Draft Trap Stone: Chiseled cross-slit flagstones hidden among Cracked Barrow Bricks; stepping on one (unless sneaking or wearing Barrow-Slate Greaves) or powering it with Redstone blasts a freezing air column that deals frost damage and Slowness.\n" +
                "▪ Ancient Barrow Burial Urn: Cord-impressed clay and ash funerary pots sealed with rough slate lids. Right-click to unseal gently for tomb grave-goods; sprinting through or smashing a sealed pot shatters it in a cloud of Wither tomb-ash.\n" +
                "▪ Sanctum Sentinel & Inner Burial Chamber: Eight hostile spawners (Strays, Skeletons, Barrow Hounds, Cryo-Stalkers, and Cave Spiders) lead down to a dormant Barrow Wight Golem standing watch directly before the open corbelled stone archway into the three-chest Inner Burial Chamber.",
                "env_biome_frost_tomb_barrow", 1, new ItemStack(ModBlocks.BARROW_BURIAL_URN.get()),
                655f, 0.0f, a_env - 5.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_void_cracked_alpine", "Void-Cracked Alpine", "ENVIRONMENT & NATURE",
                "Shattered mountain peaks cleaved down through Bedrock into the Void, lifted by low-gravity currents and purple chasm mist.",
                "Overview & Description:\n" +
                "Void-Cracked Alpine rises into broad dry peaks of Stone, Deepslate, Aegis-Plated Stone, Void Stone, Fissured Void-Rock, and Obsidian beneath a deep twilight-violet sky. Along the central spine of each mountain massif, a massive rift wrapped all the way around its rim, ends, and chasm walls in dark Void Stone tears straight down through Deepslate and Bedrock into the open Void below, pouring dense purple chasm fog up over the jagged Void Stone lips.\n\n" +
                "Null-U, Aegis & Void Materia Ecology:\n" +
                "▪ Low-Gravity Updrafts & Levitating Boulders: Upward spatial currents grant buoyant leaps across the crags and cushion sudden falls with brief Slow Falling bursts while boulders of stone and obsidian hang suspended above the rifts.\n" +
                "▪ Chasm Flora & Striated Rift-Schist: Fissured Void-Rock veins pulse faintly along chasm walls and yield Void Crystal Shards when mined, draped by long glowing Void-Weaver Vine curtains and bordered by Levitation-grounding Null-Field Brambles, Void-Stalker Orchids, Zephyr-Glass Grass, and Shielding Brambles.\n" +
                "▪ Native Mountain & Chasm Wildlife: Roamed by wall-climbing Void-Root Maw-Lizards, Eclipse Crag-Ibexes, Aegis Tortoises, Void Shadow-Gargoyles perched on obsidian spires, Void-Rift Shades, Void Arachnes, and Grots attuned to Null-U (60%), Aegis (30%), and Void (10%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.FISSURED_VOID_ROCK.get()),
                555f, 0.0f, a_env - 5.34f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_rift_vaults", "Abyssal Rift-Vaults & Monolith Stonework", "ENVIRONMENT & NATURE",
                "Ancient chasm vaults wedged deep inside carved mountain fissures around mid-depth, housing a Chained Levitating Pylon and an Obsidian Golem.",
                "Overview & Description:\n" +
                "Built directly into the walls of deep mountain fissures far below the summits, the Abyssal Rift-Vaults span sixteen interconnected stone chambers anchored around a Chained Levitating Pylon held aloft by four diagonal Crying Obsidian chains.\n\n" +
                "Ancient Vault Stonework & Hazards:\n" +
                "▪ Void Stone Pillar & Chiseled Void Stone: Braided megalithic knotwork columns and eroded gargoyle-ward stone reliefs crafted or stonecut from Void Stone.\n" +
                "▪ Void Gravity-Shear Trap: Concentric ring-grate floor stones that blast trespassers skyward with violent Levitation and spatial shear unless sneaking or protected by Rift-Step gear.\n" +
                "▪ Sanctum Sentinel & Hidden Cracked Wall: Eight monster spawners (Void Shadow-Gargoyles, Void-Rift Shades, Void Arachnes, Endermen, and Skeletons) and a cracked Fissured Void-Rock false wall lead to a towering Obsidian Golem standing watch before the open corbelled stone archway into the Inner Sanctum.",
                "env_biome_void_cracked_alpine", 1, new ItemStack(ModBlocks.VOID_STONE_PILLAR.get()),
                655f, 0.0f, a_env - 5.26f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_maw_lizard", "Void-Root Maw-Lizard & Chasm Flora", "ENVIRONMENT & NATURE",
                "Wall-climbing dark-bark chasm reptile with four flower-petal jaws, defensive rift-blinks, and peaceful Void-Root Cord shedding.",
                "Overview & Description:\n" +
                "Calm unless provoked, Void-Root Maw-Lizards (24 HP, 4 Armor) clamber effortlessly across sheer alpine chasm walls on root-tendril limbs, opening four split flower-petal jaws to reveal a glowing magenta Void maw.\n\n" +
                "Spatial Blink Defense & Peaceful Care:\n" +
                "▪ Rift-Jaw Snap & Damage Blink: If attacked, a Maw-Lizard snaps forward to blink its aggressor 3 blocks backward and slips away through a purple Void slit when struck.\n" +
                "▪ Peaceful Brush & Chasm Flora Harvest: Brushing a calm Maw-Lizard with a Brush or feeding it Null-Field Bramble, Void-Weaver Vine, Void-Stalker Orchid, or Chorus Fruit triggers a happy four-petal bloom—shedding 1x Void-Root Cord and granting Rift-Stride.\n" +
                "▪ Void-Weaver Vine & Null-Field Bramble: Climbable glowing purple vines cushion falls along deep fissure walls and brew Potions of Rift-Stride, while thorny Null-Field Brambles immediately ground active Levitation on contact.",
                "env_biome_void_cracked_alpine", 1, new ItemStack(ModItems.VOID_ROOT_CORD.get()),
                655f, 0.0f, a_env - 5.34f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_rift_gear", "Void-Warped Wings & Rift-Step Gear", "ENVIRONMENT & NATURE",
                "Armored Blink-Dash glider wings, trap-immune chasm double-step boots, Null-Draught Ampoules, and Potions of Rift-Stride.",
                "Overview & Description:\n" +
                "Materials gathered from Void-Root Maw-Lizards, Void Shadow-Gargoyles, Aegis Tortoises, and hanging Void-Weaver Vines forge specialized gear for crossing bottomless alpine rifts:\n\n" +
                "Chasm Traversal Equipment & Tonics:\n" +
                "▪ Void-Warped Wings: Armored Obsidian Gargoyle glider wings worn in the chest slot. Pressing Use while gliding triggers a 9-block forward Spatial Blink Dash across wide chasms.\n" +
                "▪ Rift-Step Boots: Aegis-shod rift boots granting full immunity to Void Gravity-Shear Traps, cushioned mountain landings, and one mid-air chasm double-step per jump.\n" +
                "▪ Null-Draught Ampoule & Potion of Rift-Stride: Clears involuntary Levitation and Slow Falling while granting boosted jump height, cushioned descent, and safe footing across Void Gravity-Shear Traps.",
                "env_biome_void_cracked_alpine", 1, new ItemStack(ModItems.VOID_WARPED_WINGS.get()),
                655f, 0.0f, a_env - 5.42f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_luminous_crags", "Luminous Crags", "ENVIRONMENT & NATURE",
                "Rare sun-warmed Vitae and Aegis Materia alpine crags threaded with Aureate Calcite strata, Gold-Veined Aegis Crystals, and mountaintop Kintsugi Sapphire veins.",
                "Overview & Description:\n" +
                "A Rare high-mountain sanctuary infused with Vitae and Aegis Materia, Luminous Crags rises into towering pale-gold peaks of Stone, Calcite, Aureate Calcite, Aegis-Plated Stone, Diorite, and Tuff—with only sparse buried Gold Ore deep inside the mountain rock—beneath a soft golden sky and drifting pass mist.\n\n" +
                "Vitae & Aegis Materia Sanctuary:\n" +
                "▪ Steaming Ledge Pools & Rising Vitae Motes: Warm mountain spring pools edged in Vitae Spring Stone and Aureate Calcite never freeze over, gently thawing chill and nourishing both one-block and tall Vitae Orchids and Aegis Roses.\n" +
                "▪ High-Summit Kintsugi Sapphire Veins: Above Y = 128, natural veins of Kintsugi Sapphire Ore gleam within the highest mountaintop crags alongside cleaved Gold-Veined Aegis Crystal geodes, rough trail cairns lit by Luminous Crag Lanterns, and sacred mountain landmarks including the Gilded Aegis Solarium, Vaults of the Golden Bastion, Cliffside Aureate Monastery, Sun-Well Megalith Ring, and [[Auroral Wellspring]].\n" +
                "▪ Native Crag Fauna: Home to Crystalline Qilins basking on sunlit calcite terraces, Gilded Aegis Ovis (sheared peacefully for Gilded Aegis Plates), Solar Amber-Weeping Stags, Aegis Tortoises, Aurora Jellies, Mountain Goats, and Grots attuned to Vitae (60%), Aegis (30%), and Aurora (10%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.AUREATE_CALCITE.get()),
                555f, 0.0f, a_env - 5.64f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_luminous_crags_crystals", "Gold-Veined Aegis & Luminous Lanterns", "ENVIRONMENT & NATURE",
                "Glowing Aureate Calcite, chiming Gold-Veined Aegis Crystals and Clusters, Gilded Aegis Plates, and Wither-cleansing Luminous Crag Lanterns.",
                "Overview & Description:\n" +
                "Warm Vitae and protective Aegis Materia fuse within the high crags to form glowing mineral veins and trail beacons:\n\n" +
                "Minerals & Sanctuary Beacons:\n" +
                "▪ Aureate Calcite & Slab: Sun-infused golden alpine calcite (Light 5) and matching Aureate Calcite Slabs (recraftable 2 -> 1 back into full Aureate Calcite) forming natural crag strata, glowing terrace curbs, and abbey retaining walls.\n" +
                "▪ Gold-Veined Aegis Crystal & Cluster: Chiming cobalt-and-gold crystal blocks and directional clusters (Light 11) jutting from sheer cliff faces and split alpine geodes.\n" +
                "▪ Gilded Aegis Ovis & Gilded Aegis Plate: Sun-gilded mountain Ovis grazing Luminous Crags peacefully shed Gilded Aegis Plates when sheared or after ramming crag stone.\n" +
                "▪ Luminous Crag Lantern: Standing or hanging pagoda lantern (Light 15) that periodically clears Wither and freezing chill while granting Luminous Bastion and Regeneration I within 7 blocks.",
                "env_biome_luminous_crags", 1, new ItemStack(ModBlocks.LUMINOUS_CRAG_LANTERN.get()),
                655f, 0.0f, a_env - 5.56f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_kintsugi_sapphire_gear", "Kintsugi Sapphire Gear & Sun-Warded Buckler", "ENVIRONMENT & NATURE",
                "Mountaintop Kintsugi Sapphire Ore, Block of Kintsugi Sapphire, self-mending 5-piece toolset, Sun-Warded Aegis Buckler, Heart-Root Draught, and Luminous Bastion potions.",
                "Overview & Description:\n" +
                "Obtained exclusively by mining or smelting high-altitude mountaintop Kintsugi Sapphire Ore veins above Y = 128—with no artificial crafting synthesis recipes—Kintsugi Sapphires channel restorative Vitae Materia seams through sturdy Aegis crystal and compact into radiant Blocks of Kintsugi Sapphire (Light 11):\n\n" +
                "Tools, Shields & Restoratives:\n" +
                "▪ Kintsugi Sapphire Toolset: Complete five-piece toolset (Kintsugi Sapphire Sword, Pickaxe, Axe, Shovel, and Hoe) whose golden seams slowly mend 1 durability every 8 seconds while in Luminous Crags, blessed with Luminous Bastion, or under open daylight.\n" +
                "▪ Sun-Warded Aegis Buckler: Gilded Kintsugi-and-Aegis mountain shield (Sun-Warded Buckler, 680 durability) forged from Gilded Aegis Plates, Kintsugi Sapphires, Gold Ingots, and an Iron Ingot; clears freezing chill and grants warm golden Absorption I while raised or right after blocking an attack.\n" +
                "▪ Heart-Root Draught Ampoule & Potions of Luminous Bastion: Heart-Root Draught Ampoules restore 6 Hearts, clear Wither, Poison, and freezing, and grant Absorption II, while Potions of Luminous Bastion (brewed from Awkward Potions and Kintsugi Sapphires) bolster Armor (+4/+6), Knockback Resistance, Wither and freeze cleansing, and steady healing.",
                "env_biome_luminous_crags", 1, new ItemStack(ModItems.SUN_WARDED_BUCKLER.get()),
                655f, 0.0f, a_env - 5.64f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_luminous_crags_sanctuaries", "Luminous Crags Sanctuaries & Sun-Well Rings", "ENVIRONMENT & NATURE",
                "Gilded Aegis Solarium, Vaults of the Golden Bastion, Cliffside Aureate Monastery, and Sun-Well Megalith Ring landmarks.",
                "Overview & Description:\n" +
                "Four ancient sanctuaries infused with Vitae and Aegis Materia—alongside rare [[Auroral Wellspring]] basins—crown the summits, cliff shelves, and subterranean hearts of Luminous Crags:\n\n" +
                "Sacred Mountain Landmarks:\n" +
                "▪ Gilded Aegis Solarium: Open-air arched Aureate Calcite summit colonnade framing a steaming Vitae Spring Stone basin, lush Aegis Rose and Vitae Orchid gardens, Luminous Crag Lantern pedestals, two sanctuary chests, and a resident Crystalline Qilin.\n" +
                "▪ Vaults of the Golden Bastion: Fourteen-chamber subterranean mountain bastion entered through a crystal-framed cliffside gallery, descending into a soaring fluted nave with golden water channels, two-tier lantern alcoves, Block of Kintsugi Sapphire geode galleries, four mountain spawners, and six treasure chests.\n" +
                "▪ Cliffside Aureate Monastery: Terraced slope abbey anchored on Aureate Calcite retaining walls with cantilevered Silver-Pine cliff walkways, hanging Luminous Crag Lanterns, Scriptorium, Apothecary, and Upper Sanctuary Chapel halls, three chests, and a resident Gilded Aegis Ovis.\n" +
                "▪ Sun-Well Megalith Ring: High-summit ring of nine towering weathered Aegis-Plated Stone and Aureate Calcite monoliths inlaid with raw gold and Gold-Veined Aegis Crystal seams and basal Block of Kintsugi Sapphire clusters around a steaming golden Sun-Well, with dual front staircases flanking a recessed stair descent into an underground Sun-Root Cellar with two chests and a peaceful Solar Amber-Weeping Stag or Gilded Aegis Ovis.",
                "env_biome_luminous_crags", 1, new ItemStack(ModBlocks.KINTSUGI_SAPPHIRE_BLOCK.get()),
                655f, 0.0f, a_env - 5.72f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_storm_swept_ridges", "Storm-Swept Ridges", "ENVIRONMENT & NATURE",
                "Uncommon high-altitude Storm and Aegis Materia mountain ridges carved by sweeping glacial U-valleys, wind-scoured passes, and lightning-fused Wind-Sheared Fulgurite.",
                "Overview & Description:\n" +
                "An Uncommon high-alpine range charged with Storm and Aegis Materia, Storm-Swept Ridges thrusts sharp Stone, Andesite, Tuff, Aegis-Plated Stone, Zephyr Ice, and Packed Ice crests into dark rolling storm cloud decks while broad U-shaped glacial valleys, semicircular cirque bowls, and wind-scoured mountain cols open clear travel passes below.\n\n" +
                "High-Ridge Gales & Lightning Glass:\n" +
                "▪ High-Altitude Gale & Calm Shelters: Above Y = 148, racing mountain gusts push exposed climbers sideways along narrow crests unless standing within 14 blocks of a Storm-Ridge Lantern, shod in Gale-Anchor Crampons, or warded by Tempest Ward.\n" +
                "▪ Living Lightning Glass: Natural ground lightning strikes fuse exposed ridge ice, Fulgurite Blocks, and Wind-Sheared Fulgurite directly into glowing Charged Fulgurite across scarred craters, storm arches, and couloirs.\n" +
                "▪ Native Ridge Fauna: Home to soaring Zephyr-Simurghs, copper-flecked Patina Ovis, Rime-Back Ovis, Storm Kites, Cryo-Static Hedgehogs, Mountain Goats, and Grots attuned to Storm (60%), Aegis (30%), and Glacial (10%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.WIND_SHEARED_FULGURITE.get()),
                555f, 0.0f, a_env - 5.94f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_storm_swept_fulgurite", "Fulgurite Glass & Gyro-Arc Lanterns", "ENVIRONMENT & NATURE",
                "Lightning-fused Wind-Sheared Fulgurite, high-output Charged Fulgurite, sparking Fulgurite Brambles, and gale-calming Storm-Ridge Lanterns.",
                "Overview & Description:\n" +
                "Relentless mountain lightning and screaming crosswinds fuse alpine silica and ridge ice into jagged glass tubes and glowing storm beacons:\n\n" +
                "Fulgurite Blocks, Flora & Trail Beacons:\n" +
                "▪ Wind-Sheared Fulgurite & Fulgurite Shards: Dark obsidian-toned lightning glass tubes (Light 3, Redstone signal 4) mined for Fulgurite Shards or charged straight into Charged Fulgurite when struck by lightning.\n" +
                "▪ Charged Fulgurite: Crackling cyan-white lightning glass (Light 10, Redstone signal 8) forged by natural storm strikes or crafted from Wind-Sheared Fulgurite, Fulgurite Shards, and Zephyr Ice.\n" +
                "▪ Fulgurite Bramble: Glassy storm-ridge shrub (Light 4, pulsing to Light 6 with a brief Redstone signal 5 when brushed) that pricks unwarded intruders unless sneaking or protected by Tempest Ward.\n" +
                "▪ Storm-Ridge Lantern: Standing or hanging gimbaled gyro-arc lantern (Light 15) that stills high-ridge gale winds across a 14-block shelter radius and grants Tempest Ward within 8 blocks.",
                "env_biome_storm_swept_ridges", 1, new ItemStack(ModBlocks.STORM_RIDGE_LANTERN.get()),
                655f, 0.0f, a_env - 5.86f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_storm_swept_gear", "Gale-Anchor Crampons & Fulgurite Storm-Mace", "ENVIRONMENT & NATURE",
                "Ice-gripping Gale-Anchor Crampons, plunging Fulgurite Storm-Mace, Tempest-Ward Draught Ampoules, and Potions of Tempest Ward.",
                "Overview & Description:\n" +
                "Fulgurite Shards, Charged Fulgurite, Patina Aegis Plates, and Zephyr-Simurgh Feathers equip mountaineers to hold fast on windswept ice ledges and turn plunging descents into thunderous shockwaves:\n\n" +
                "Storm-Ridge Gear & Tonics:\n" +
                "▪ Gale-Anchor Crampons: Aegis-spiked mountain boots granting steady traction across Packed Ice, Blue Ice, and Zephyr Ice, full immunity to high-ridge gale push and Fulgurite Bramble pricks, +40% Knockback Resistance, and softened mountain landings.\n" +
                "▪ Fulgurite Storm-Mace: Heavy Charged Fulgurite and Aegis flange mace that unleashes a crackling Storm-Aegis shockwave on falling plunge strikes (3+ block drop) and triggers a 1.5-second right-click Storm-Parry Updraft leap.\n" +
                "▪ Tempest-Ward Draught Ampoule & Potions of Tempest Ward: Instant corked mountain draughts and brewed potions (Awkward Potion + Fulgurite Shard) that clear Slowness and freezing chill while granting Gale-Push Immunity, Knockback Resistance, +20%/+30% movement speed, and softened fall impact.",
                "env_biome_storm_swept_ridges", 1, new ItemStack(ModItems.FULGURITE_STORM_MACE.get()),
                655f, 0.0f, a_env - 5.94f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_storm_swept_landmarks", "Storm-Swept Bastions, Cisterns & Conductor Rings", "ENVIRONMENT & NATURE",
                "Storm-Crest Windbreak Bastion, Fulgurite Lightning-Cistern, Cantilevered Gale-Watch Aerie, and Fulgurite Conductor Ring.",
                "Overview & Description:\n" +
                "Four weathered storm-warded stone and Silver-Pine landmarks stand along the carved cols, valley floors, cliff shoulders, and summit saddles of Storm-Swept Ridges:\n\n" +
                "High-Pass Shelters & Lightning Sanctuaries:\n" +
                "▪ Storm-Crest Windbreak Bastion: Wedge-prowed Aegis-Plated Stone and Silver-Pine pass refuge built to split ridge gales ahead of a sheltered leeward courtyard, bunkhouse, two supply chests, and a resident Patina Ovis.\n" +
                "▪ Fulgurite Lightning-Cistern: Sunken amphitheater basin ringed by twelve tall copper-tipped Fulgurite conductor pylons channeling sky strikes down glass conduits into a glowing Charged Fulgurite catch-pool with catwalk galleries and three chests.\n" +
                "▪ Cantilevered Gale-Watch Aerie: Steep-roofed Silver-Pine weather station anchored into a sheer stone cliff shoulder with braced timber trusses, wind-vane masts, hanging Storm-Ridge Lanterns, two chests, and a nesting Zephyr-Simurgh perch.\n" +
                "▪ Fulgurite Conductor Ring: High-ridge circle of nine tilted Wind-Sheared Fulgurite and Aegis-Plated Stone standing stones banded with Block of Raw Copper around a sunken Charged Fulgurite fulgurite well and a sheltered two-chest cellar.",
                "env_biome_storm_swept_ridges", 1, new ItemStack(ModBlocks.CHARGED_FULGURITE.get()),
                655f, 0.0f, a_env - 6.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_spore_wood_alpine", "Spore-Wood Alpine", "ENVIRONMENT & NATURE",
                "Uncommon U-shaped Spore and Taiga Materia conifer valleys filled with yellow spore mist, Spore-Wood groves, Giant Glaze-Cap mushrooms, and Yellow Spore-Puff Pods.",
                "Overview & Description:\n" +
                "An Uncommon mountain-valley forest infused strictly with Spore and Taiga Materia, Spore-Wood Alpine unfolds across wide U-shaped glacial valleys floored in Podzol, Mycelial Taiga-Loam, and Frozen Spore Moss beneath a pale yellow-green sky and thick rolling golden spore mist.\n\n" +
                "Yellow Spore Mist & Conifer Valleys:\n" +
                "▪ Spore-Moss & Yellow Spore-Puff Pods: Crooked Spore-Wood trees line Spore-Glazed Ice streams alongside towering Silver-Pines and Giant Glaze-Cap mushrooms, while Frozen Spore Moss and plump Yellow Spore-Puff Pods puff disorienting spore clouds when stepped on unless sneaking, protected by a Spore-Warden Lantern, or wearing Spore-Stalker Moccasins.\n" +
                "▪ Safe Mycelial Taiga-Loam Trails: Warm needle-duff Mycelial Taiga-Loam winds safely through the forest floor without triggering spore dizziness, softening falls and nourishing nearby mushrooms and saplings.\n" +
                "▪ Native Spore & Taiga Fauna: Home to Mycelial Spore-Weavers, drifting Spore Drifters, prowling Arctic Lynxes, Overgrowth Ovis, Amber-Weeping Stags, Foxes, Wolves, and Grots attuned strictly to Spore (60%) and Taiga (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.MYCELIAL_TAIGA_LOAM.get()),
                555f, 0.0f, a_env - 6.24f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spore_wood_alpine_blocks", "Golden Spore-Polypores, Pods & Warden Lanterns", "ENVIRONMENT & NATURE",
                "Mycelial Taiga-Loam, bouncy Golden Spore-Polypores and Slabs, Yellow Spore-Puff Pods, Golden Pine-Beard, and Spore-Warden Lanterns.",
                "Overview & Description:\n" +
                "Symbiotic Spore mycelium and hardy Taiga conifers weave springy shelf-fungi, reactive puffball pods, and mist-clearing trail beacons across the valley floor:\n\n" +
                "Fungal Blocks, Flora & Trail Beacons:\n" +
                "▪ Mycelial Taiga-Loam: Rich conifer needle-duff and golden spore nodules (Light 2) offering safe footing, softened falls, and steady woodland plant growth.\n" +
                "▪ Golden Spore-Polypore & Slab: Honeycomb-pored giant puffball and shelf-fungus blocks (Light 5) that cushion 65% of fall damage with a springy bounce and emit a brief Redstone signal 6 when bounced upon.\n" +
                "▪ Yellow Spore-Puff Pod & Golden Pine-Beard: Plump golden puffball pods (Light 4) that squish with a confusion spore cloud and Redstone signal 5 when stepped on before rebounding, paired with hanging Golden Pine-Beard canopy lichen (Light 3) that shrouds sneaking rangers in the mist.\n" +
                "▪ Spore-Warden Lantern: Standing or hanging polypore-baffled timber lantern (Light 15) that clears Nausea and Poison across 16 blocks, outlines lurking monsters within 12 blocks, and grants Mycelial Ward.",
                "env_biome_spore_wood_alpine", 1, new ItemStack(ModBlocks.SPORE_WARDEN_LANTERN.get()),
                655f, 0.0f, a_env - 6.16f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spore_wood_alpine_gear", "Spore-Stalker Moccasins & Mycelial Spore-Crook", "ENVIRONMENT & NATURE",
                "Golden Spore Sacs, quiet Spore-Stalker Moccasins, pod-lobbing Mycelial Spore-Crook, Spore-Pine Draughts, and Potions of Mycelial Ward.",
                "Overview & Description:\n" +
                "Golden Spore Sacs, Thick Tundra Fur, and Mossy Aegis Plates equip forest rangers and mycologists to move silently across reactive spore beds:\n\n" +
                "Woodland Ranger Gear & Tonics:\n" +
                "▪ Spore-Stalker Moccasins: Fur-cuffed Taiga-moss boots that step across Frozen Spore Moss, Yellow Spore-Puff Pods, and Powder Snow without triggering spore bursts or sinking, while boosting polypore bounces.\n" +
                "▪ Mycelial Spore-Crook: Carved Spore-Wood shepherd and mycologist crook that harvests mushroom blocks, polypores, pods, and beard lichen intact, sweeps dazzling spores in melee, and right-clicks to lob a bouncing Golden Puffball Pod up to 18 blocks.\n" +
                "▪ Spore-Pine Draught Ampoule & Potions of Mycelial Ward: Corked woodland draughts and brewed potions (Awkward Potion + Golden Spore Sac) that clear Nausea, Poison, and Blindness while granting +20%/+30% movement speed, cushioned landings, and monster-outlining sight through spore fog.",
                "env_biome_spore_wood_alpine", 1, new ItemStack(ModItems.MYCELIAL_SPORE_CROOK.get()),
                655f, 0.0f, a_env - 6.24f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spore_wood_alpine_landmarks", "Longhouses, Glaze-Cap Sanctuaries & Canopy Walks", "ENVIRONMENT & NATURE",
                "Mycologist's Timber Longhouse, Hollow Giant Glaze-Cap Sanctuary, Cliffside Canopy Spore-Walk, and Sunken Mycelial Root-Cellar.",
                "Overview & Description:\n" +
                "Four timber, stone, and giant-fungus sanctuaries shelter travellers exploring the misty valleys and conifer cliffs of Spore-Wood Alpine:\n\n" +
                "Valley Lodges & Fungal Sanctuaries:\n" +
                "▪ Mycologist's Timber Longhouse: Steep-gabled Silver-Pine and Spore-Wood valley lodge with connected porch railings, a puffball drying rack, raised Spore Bellows garden beds, a warm hearth loft, two chests, and a resident Mycelial Spore-Weaver.\n" +
                "▪ Hollow Giant Glaze-Cap Sanctuary: Three-story hollowed colossal mushroom and ancient Silver-Pine tower climbed inside by ladder or outside along straight half-slab shelf-fungus runs and square corner landings, housing three chests and drifting Spore Drifters.\n" +
                "▪ Cliffside Canopy Spore-Walk: Elevated wooden decks anchored around three ancient cliffside Silver-Pines and linked by straight slab-stepped plank bridges with connected fence guardrails, two chests, and a resident Arctic Lynx.\n" +
                "▪ Sunken Mycelial Root-Cellar: Mossy Tuff and Stone fairy-circle monolith ring with a straight slab staircase descending into a three-room underground Spore-Wood apothecary cellar with two chests and an Overgrowth Ovis grazing above.",
                "env_biome_spore_wood_alpine", 1, new ItemStack(ModBlocks.GOLDEN_SPORE_POLYPORE.get()),
                655f, 0.0f, a_env - 6.32f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_mirage_peaks", "Mirage Peaks", "ENVIRONMENT & NATURE",
                "Rare cold-alpine Mirage and Taiga Materia mountain peaks and conifer cols where bright summit glare triggers Double Vision unless sheltered beneath pines or Mirage Glass.",
                "Overview & Description:\n" +
                "A Rare mountain range infused strictly with Mirage and Taiga Materia, Mirage Peaks rises from sheltered Podzol and Silver-Pine cols into pale Calcite, Diorite, Vitreous Crag-Stone, and Mirage Taiga-Slate summits beneath a crisp ice-blue sky and warm golden horizon haze.\n\n" +
                "Mountain Glare & Natural Shade:\n" +
                "▪ High-Altitude Double Vision: Above the conifer treeline in bright open daylight—or when sprinting across sun-glazed Vitreous Crag-Stone or brushing Shimmering Mirage Blossoms—harsh snow-and-silica reflection causes Double Vision without draining health.\n" +
                "▪ Pine Canopy & Mirage Glass Relief: Stepping into the cool shade of Silver-Pines, Spruce trees, natural rock overhangs, or overhead Mirage Glass skylights immediately clears Double Vision without needing outdoor lanterns.\n" +
                "▪ Native Mirage & Taiga Wildlife: Home to Veil Foxes (calmed when fed Mirage Pollen), Mirage Fata-Sprites, Arctic Lynxes, Overgrowth Ovis, Amber-Weeping Stags, Silica Glass-Scarabs, Goats, Foxes, Wolves, and Grots attuned strictly to Mirage (60%) and Taiga (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.VITREOUS_STONE.get()),
                555f, 0.0f, a_env - 6.72f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mirage_peaks_blocks", "Vitreous Crag-Stone, Taiga-Slate & Mirage Blossoms", "ENVIRONMENT & NATURE",
                "Sun-fused Vitreous Crag-Stone, laminated Mirage Taiga-Slate and Slabs, Shimmering Mirage Blossoms, and glare-clearing Mirage Glass.",
                "Overview & Description:\n" +
                "Cold mountain calcite, pine-mossy shale, and Mirage Materia fuse into smooth silica stone and hardy alpine cushion flowers along the ridges:\n\n" +
                "Mountain Stones & Prism Flora:\n" +
                "▪ Vitreous Crag-Stone: Smooth pale calcite-granite laced with cyan and champagne silica veins. Mining without Silk Touch drops 2-4 Vitreous Glass Shards, smelting yields Mirage Glass, and sprinting across it unprotected in bright sun triggers brief Double Vision glare.\n" +
                "▪ Mirage Taiga-Slate & Slab: Cold boreal-alpine cliff rock banding white calcite, mountain shale, and green Taiga spruce-moss seams, paired with half-slabs for smooth stepped mountain paths.\n" +
                "▪ Shimmering Mirage Blossom: Four-petaled cold-alpine prism flower (Light 7, flower-pot friendly) that triggers 6s of Double Vision if brushed unprotected; Shears harvest the flower intact while hand-harvesting yields 1-3 Mirage Pollen.",
                "env_biome_mirage_peaks", 1, new ItemStack(ModBlocks.SHIMMERING_MIRAGE_BLOSSOM.get()),
                655f, 0.0f, a_env - 6.64f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mirage_peaks_gear", "Mirage-Step Boots, Sun-Spears & Polarized Sight", "ENVIRONMENT & NATURE",
                "Vitreous Glass Shards, Mirage Pollen, Potions of Polarized Sight, Mirage-Pine Draught Ampoules, Mirage-Step Ranger Boots, and disposable Refractive Sun-Spears.",
                "Overview & Description:\n" +
                "Mountain rangers combine Vitreous Glass Shards, Mirage Pollen, and Silver-Pine leather into practical cold-peak gear and glare remedies:\n\n" +
                "Reagents, Remedies & Ranger Gear:\n" +
                "▪ Vitreous Glass Shard & Mirage Pollen: Shards craft Mirage Glass, Ranger Boots, and Sun-Spears without desert sand; Mirage Pollen brews Potions of Polarized Sight and calms wild Veil Foxes.\n" +
                "▪ Potions of Polarized Sight & Mirage-Pine Draughts: Brewed potions block Double Vision and Blindness without taking off your combat helmet and outline invisible creatures or real Veil Foxes within 20 blocks (Splash Potions and Tipped Arrows strip invisibility and decoys off hit targets). Mirage-Pine Draught Ampoules drink quickly to clear glare, Blindness, Nausea, and Freeze while granting Polarized Sight and Speed I, at the cost of 3 hearts of instant shock damage.\n" +
                "▪ Mirage-Step Ranger Boots & Refractive Sun-Spears: Fur-cuffed boots walk atop Powder Snow without sinking, add smooth 1-block uphill step-up, and block underfoot crag and blossom glare. Disposable thrown Refractive Sun-Spears shatter on impact, dealing 2 damage (1 heart) and inflicting 30s of Double Vision.",
                "env_biome_mirage_peaks", 1, new ItemStack(ModItems.MIRAGE_STEP_BOOTS.get()),
                655f, 0.0f, a_env - 6.72f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mirage_peaks_landmarks", "Summit Heliostat Lookout & Sunken Quartz-Vault", "ENVIRONMENT & NATURE",
                "Two lantern-free mountain sanctuaries shaded naturally by Mirage Glass skylights, Silver-Pine timber framing, and half-slab stone steps.",
                "Overview & Description:\n" +
                "Two quiet mountain landmarks shelter travellers from peak glare using straight timber-and-stone framing, half-slab stairs, connected Silver-Pine fence railings, and overhead Mirage Glass skylights:\n\n" +
                "Mountain Sanctuaries:\n" +
                "▪ Summit Heliostat Lookout: Stepped Stone, Diorite, Mirage Taiga-Slate, and Silver-Pine lookout tower crowned with a wide Mirage Glass skylight gallery over an open central light shaft leading down into a sheltered study hall with two chests and a resident Mirage Fata-Sprite.\n" +
                "▪ Sunken Quartz-Vault & Pine Circle: Unlit surface ring of eight Vitreous Crag-Stone standing stones and four hardy Silver-Pines surrounding wide half-slab steps that descend into a subterranean optical cellar beneath a flush Mirage Glass skylight, housing three chests and a Mirage-attuned Veil Fox.",
                "env_biome_mirage_peaks", 1, new ItemStack(ModItems.REFRACTIVE_SUN_SPEAR.get()),
                655f, 0.0f, a_env - 6.80f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_amber_pine_vale", "Amber Pine-Vale", "ENVIRONMENT & NATURE",
                "Uncommon Oasis and Taiga Materia U-shaped pine valleys warmed by steaming mineral creeks beneath towering Amber-Resin Pines.",
                "Overview & Description:\n" +
                "Cradled between snow-dusted Granite, Andesite, and Tuff mountain walls, Amber Pine-Vale is an Uncommon boreal valley sanctuary infused strictly with Oasis and Taiga Materia. Warm Vitae Spring Stone creeks keep clear teal water thawed year-round beneath 1x1 Ponderosa and 2x2 Twin-Crown Amber-Resin Pines, leaning Amber-Wood creek willows, and Silver-Pines.\n\n" +
                "Golden Valley Mist & Sticky Pine-Pitch:\n" +
                "▪ Seeping Pine-Pitch: Around giant old-growth pine roots and cliff seeps, natural pools of sticky cognac-orange Seeping Pine-Pitch gum up unprotected boots (Slowness II and heavy jumps).\n" +
                "▪ Warmth & Ranger Counterplay: Sneaking carefully, wearing Resin-Tread Ranger Boots, drinking Potions of Resin Stride or Amber-Vale Draughts, or standing near warm Vitae Spring Stones, Amber Torches, or Oasis Dew-Basins prevents sticky pitch slowdown.\n" +
                "▪ Native Oasis & Taiga Wildlife: Home to Amber-Weeping Stags, Mud-Lurker Salamanders, Arctic Lynxes, Overgrowth Ovis, Boreal Mire-Badgers, Aurorafowl, Foxes, Wolves, Bees, and Grots attuned strictly to Oasis (60%) and Taiga (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.RESINOUS_PINE_DUFF.get()),
                720f, 0.0f, a_env - 1.98f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_pine_vale_blocks", "Resinous Pine-Duff, Seeping Pitch & Sundews", "ENVIRONMENT & NATURE",
                "Warm pebbled Resinous Pine-Duff, non-repeating cognac Seeping Pine-Pitch pools, and golden-dewed Amber Sundews.",
                "Overview & Description:\n" +
                "Warm mineral springs and ancient resin-weeping conifers enrich the valley floor with fertile pine earth, sticky tree pitch, and carnivorous dew rosettes:\n\n" +
                "Valley Earth, Pitch & Flora:\n" +
                "▪ Resinous Pine-Duff: Damp pebbled pine-needle earth that gently thaws freeze buildup underfoot, cushions 25% of fall damage, and boosts sapling, berry, and flower growth planted on top.\n" +
                "▪ Seeping Pine-Pitch: Rich cognac-orange pine resin (Light 3) that slows unprotected intruders, smelts into a Block of Amber Resin, and drops 1-3 Amber Chunks with a 25% bonus Fossilized Amber Inclusion when mined without Silk Touch.\n" +
                "▪ Amber Sundew: Golden-dewed rosette (Light 4, flower-pot friendly) that slows spiders and small pests walking through it while safely attracting pollinating Bees. Shears harvest the flower intact; breaking by hand drops 1-3 Pine-Rosin Beads.",
                "env_biome_amber_pine_vale", 1, new ItemStack(ModBlocks.AMBER_SUNDEW.get()),
                825f, 0.0f, a_env - 1.955f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_pine_vale_gear", "Resin-Tread Boots, Pitch Bolas & Resin Stride", "ENVIRONMENT & NATURE",
                "Fossilized Amber Inclusions, Pine-Rosin Beads, Potions of Resin Stride, Amber-Vale Draughts, Resin-Tread Ranger Boots, and Sticky Pitch Bolas.",
                "Overview & Description:\n" +
                "Valley rangers harvest Pine-Rosin Beads and Fossilized Amber Inclusions to brew non-stick tonics and stitch practical pine-leather gear:\n\n" +
                "Reagents, Remedies & Ranger Gear:\n" +
                "▪ Fossilized Amber Inclusion & Pine-Rosin Bead: Inclusions craft Ranger Boots and crushes into 2 Amber Chunks. Pine-Rosin Beads (from Amber Sundews or axe-stripping Amber-Resin Pine logs) wax Copper, craft Amber Adhesive without Slimeballs, and brew Potions of Resin Stride.\n" +
                "▪ Potions of Resin Stride & Amber-Vale Draughts: Brewed potions let you stride freely through Seeping Pine-Pitch, Honey, Cobwebs, Berry Bushes, and Powder Snow without giving up your combat boots. Fast-drinking Amber-Vale Draught Ampoules clear Freeze, Poison, and Slowness and grant Resin Stride and Regeneration I, at the cost of 12s of Hunger II sap burn.\n" +
                "▪ Resin-Tread Ranger Boots & Sticky Pitch Bolas: Grounded leather-and-pine boots walk atop Powder Snow, ignore sticky pitch, and cushion 35% of fall damage. Disposable thrown Sticky Pitch Bolas deal 2 damage (1 heart) and tangle legs with 6s of Slowness III.",
                "env_biome_amber_pine_vale", 1, new ItemStack(ModItems.RESIN_TREAD_BOOTS.get()),
                865f, 0.0f, a_env - 1.98f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_pine_vale_landmarks", "Warm Amber-Spring Bathhouse & Fossil-Amber Vault", "ENVIRONMENT & NATURE",
                "Two straight-framed Amber-Resin Pine valley sanctuaries lit by Oasis Glass skylights, Amber Torches, and warm mineral springs.",
                "Overview & Description:\n" +
                "Two sheltered valley landmarks offer warm rest stops along steaming creeks and mossy standing-stone clearings using straight 90-degree Amber-Resin Pine framing, half-slab steps, and connected wooden fence railings:\n\n" +
                "Valley Sanctuaries:\n" +
                "▪ Warm Amber-Spring Bathhouse & Bridge: Covered Amber-Resin Pine footbridge spanning a steaming Vitae Spring Stone creek, connected to a terraced warm-pool pavilion with an Oasis Dew-Basin, Oasis and Taiga Glass skylights, two chests, and peaceful Mud-Lurker Salamanders.\n" +
                "▪ Sunken Fossil-Amber Vault & Stone Glade: Surface circle of natural Mossy Cobblestone and Tuff standing stones surrounded by Amber-Resin Pines, with wide half-slab steps leading down into a three-room subterranean apothecary cellar beneath a flush Oasis Glass skylight.",
                "env_biome_amber_pine_vale", 1, new ItemStack(ModItems.STICKY_PITCH_BOLA.get()),
                825f, 0.0f, a_env - 2.005f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_dust_scoured_alpine", "Dust-Scoured Alpine", "ENVIRONMENT & NATURE",
                "Uncommon Dust and Aegis Materia dry rain-shadow mountain chains, yardang stone fins, and windswept Bristlecone Crag-Pines.",
                "Overview & Description:\n" +
                "High above the tree line where cold rain-shadow gales sweep across Andesite, Tuff, Calcite, and runic Aegis-Plated Stone ridges, Dust-Scoured Alpine is an Uncommon mountain biome infused strictly with Dust (60%) and Aegis (40%) Materia. Sun-bleached Bristlecone Crag-Pines anchor to wind-carved yardang fins while sheets of Grey Sand, Wind-Scoured Loess, and glinting Abrasive Grit-Drift collect in sheltered saddles.\n\n" +
                "Abrasive Grit-Drift & Mountain Counterplay:\n" +
                "▪ Abrasive Grit-Drift: Walking unprotected across loose ochre-slate grit kicks up sharp mineral dust that applies 5s of Armor Erosion I and 3s of Slowness I.\n" +
                "▪ Dust & Bastion Protection: Sneaking carefully, wearing Mirage-Veil Goggles or a Spore-Filter Mask, having Zephyr Weight or Bastion Poise, or standing near Wind-Baffle Lanterns, Aegis Scree Lanterns, or Shielding Bramble prevents grit erosion.\n" +
                "▪ Native Dust & Aegis Wildlife: Home to Dust-Core Golems, Aegis Tortoises, Patina Ovis, Goats, Rabbits, and Grots attuned strictly to Dust (60%) and Aegis (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.WIND_SCOURED_LOESS.get()),
                745f, 0.0f, a_env - 2.23f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_dust_scoured_alpine_blocks", "Wind-Scoured Loess & Abrasive Grit-Drift", "ENVIRONMENT & NATURE",
                "Non-repeating Pebbled Crag-Silt Loess, Coarse Ochre-Slate Grit drifts, Scoured Grit-Shards, and Scouring Grit-Pots.",
                "Overview & Description:\n" +
                "Relentless cold gales sort crushed mountain stone and Aegis flakes into compacted loess banks and loose razor-grit pockets:\n\n" +
                "Alpine Geology & Prospector Gear:\n" +
                "▪ Wind-Scoured Loess: Safe, compacted pebbled siltstone that cushions 25% of fall damage, eases mountain chill, supports Bristlecone Crag-Pines, and pans in a Copper Silt-Sieve for Scoured Grit-Shards, Quartz, Aegis Quartz, and Dust-Core Shards.\n" +
                "▪ Abrasive Grit-Drift & Scoured Grit-Shards: Loose ochre-slate grit (Light 2) that smelts into Dust Glass and drops 2-3 Scoured Grit-Shards when mined without Silk Touch. Four shards craft Dust Glass (or Aegis Glass with Quartz).\n" +
                "▪ Scouring Grit-Pot: Disposable thrown ceramic canister crafted in batches of 4 from Scoured Grit-Shards, Clay or Brick, and Dry Fibers. Shatters on impact for 2 damage (1 heart), 12s of Armor Erosion II (-10% Armor and Toughness), and 3s of Blindness.",
                "env_biome_dust_scoured_alpine", 1, new ItemStack(ModItems.SCOURED_GRIT_SHARD.get()),
                850f, 0.0f, a_env - 2.212f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_dust_scoured_alpine_landmarks", "Windbreak Shelters, Cisterns & Loess Bunkers", "ENVIRONMENT & NATURE",
                "Four wind-shielded Bristlecone Crag-Pine and Aegis-Plated Stone alpine landmarks lit through Dust and Aegis Glass skylights.",
                "Overview & Description:\n" +
                "Four weather-hardened mountain landmarks shelter travelers from dry alpine gales using straight 90-degree Bristlecone Crag-Pine and Aegis-Plated Stone framing, half-slab steps, connected wooden fences, and zero outdoor lanterns:\n\n" +
                "Four Alpine Landmarks:\n" +
                "▪ Leeward Bristlecone Windbreak Shelter & Aegis Wind-Vane Cistern: A sloped-roof mountaineer cabin tucked behind an Aegis-Plated Stone windbreak wall with Dust Glass skylights, alongside a sunken baffle-walled sifting court centered on an enclosed Aegis Glass mineral cistern.\n" +
                "▪ Scoured Yardang Watch-Post & Sunken Loess-Bunker: A square Tuff Brick and Bristlecone Pine watch-tower built directly into a natural Andesite and Calcite stone fin, plus an unlit surface circle of eight Aegis-Plated Stone and Smooth Quartz wind-pillars around a flush Aegis Glass skylight leading down into a three-room underground bunker.",
                "env_biome_dust_scoured_alpine", 1, new ItemStack(ModItems.SCOURING_GRIT_POT.get()),
                850f, 0.0f, a_env - 2.248f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_blood_stone_ridges", "Blood-Stone Ridges", "ENVIRONMENT & NATURE",
                "Rare Blood and Aegis Materia mountain ridges of quartz-striped Sanguine Stone, Crimson Ridge-Moss, and Sanguine Red-Pines.",
                "Overview & Description:\n" +
                "Carved into steep inland mountain spines beneath a dark reddish-gold sky and warm crimson mist, Blood-Stone Ridges is a Rare highland biome infused strictly with Blood (60%) and Aegis (40%) Materia. Cliffs of Red Terracotta and Sanguine Stone are boldly striped with Smooth Quartz, Calcite, and Aegis-Plated Stone ribs, while craggy Sanguine Red-Pines cling above deep wine-red mountain tarns with zero passive environmental hazards.\n\n" +
                "Highland Flora & Native Wildlife:\n" +
                "▪ Crimson Ridge Cover: Sheltered ledges are blanketed in Crimson Ridge-Moss, Red Clay Sand, Red Algae, Sanguine Chalice-Blooms, Crimson Vein-Ferns, Hematite Spurge, and mixed-growth Sanguine Cliff-Tendrils trailing beneath natural stone arches.\n" +
                "▪ Native Blood & Aegis Wildlife: Home to Aegis Tortoises, Patina Ovis, Goats, Wolves, Sanguine Sea-Angels in mountain tarns, and Grots attuned strictly to Blood (60%) and Aegis (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.SANGUINE_STONE.get()),
                745f, 0.0f, a_env - 2.44f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blood_stone_ridges_blocks", "Sanguine Stone, Ridge-Moss & Hematite Spikes", "ENVIRONMENT & NATURE",
                "Non-repeating Quartz-Veined Sanguine Stone, Crimson Ridge-Moss, Sanguine Hematite Shards, and thrown Hematite Ridge-Spikes.",
                "Overview & Description:\n" +
                "Ancient Blood and Aegis Materia currents crystallize iron-rich jasper and quartz veins throughout the high ridges:\n\n" +
                "Ridge Geology & Thrown Gear:\n" +
                "▪ Sanguine Stone & Sanguine Hematite Shards: Deep crimson jasper bedrock striped with quartz that drifts subtle red mineral motes upward (and pulses brighter when powered by Redstone or broken). Mining without Silk Touch drops 2-3 Sanguine Hematite Shards used to craft Sanguine Stone, Blood Glass, and Sanguine Clay Bricks—or soak Smooth Quartz and Red Terracotta in Blood-typed Diluted Essence Fluid to crystallize Sanguine Stone.\n" +
                "▪ Crimson Ridge-Moss: Soft carmine cushion-moss (Light 2) that softens falls by 35%, eases mountain chill, and spreads across Sanguine Stone and Red Terracotta with Bone Meal.\n" +
                "▪ Hematite Ridge-Spike: Disposable barbed throwing spike crafted in batches of 4 from Sanguine Hematite Shards, Quartz, and a Stick. Direct hits deal 2 damage (1 heart) and inflict 6s of Bleeding I.",
                "env_biome_blood_stone_ridges", 1, new ItemStack(ModItems.SANGUINE_HEMATITE_SHARD.get()),
                855f, 0.0f, a_env - 2.42f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blood_stone_ridges_landmarks", "Watch-Lodges, Blood Cisterns & Sunken Reliquaries", "ENVIRONMENT & NATURE",
                "Three Sanguine Red-Pine, Smooth Quartz, and Aegis-Plated Stone ridge landmarks including a Blood-typed Essence Fluid cistern.",
                "Overview & Description:\n" +
                "Three mountain landmarks stand along the crimson ridges using straight 90-degree Sanguine Red-Pine and Aegis-Plated Stone framing, half-slab steps, connected wooden fences, and zero outdoor lanterns:\n\n" +
                "Three Ridge Landmarks:\n" +
                "▪ Sanguine-Pine Ridge Watch-Lodge: A steep-gabled Sanguine Red-Pine and Sanguine Clay Brick lodge anchored on a Smooth Quartz and Aegis-Plated Stone plinth with cliffside timber decks and glowing Blood Glass roof skylights.\n" +
                "▪ Quartz-Striped Aegis Terrace & Cistern: A sunken banded stone courtyard with wine-red water runnels and an enclosed skylight pavilion housing a charged pool of Diluted Essence Fluid typed as Blood.\n" +
                "▪ Sunken Sanguine-Quartz Reliquary: An unlit surface ring of eight striped Smooth Quartz and Aegis-Plated Stone monolith pillars framing a flush Blood and Aegis Glass skylight above a three-room underground reliquary vault.",
                "env_biome_blood_stone_ridges", 1, new ItemStack(ModItems.HEMATITE_RIDGE_SPIKE.get()),
                855f, 0.0f, a_env - 2.46f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_astral_valleys", "Astral Valleys", "ENVIRONMENT & NATURE",
                "Rare Astral and Taiga Materia subalpine valleys of Star-Sparkle Grass, Stardust Spikes, and Astral Star-Pines.",
                "Overview & Description:\n" +
                "Cradled between smooth subalpine valley walls beneath a deep starlight-blue sky and soft violet mist, Astral Valleys is a Rare peaceful sanctuary infused strictly with Astral (60%) and Taiga (40%) Materia. Winding meltwater creeks mirror the stars beneath towering Astral Star-Pines, Silver-Pines, and weeping Astral-Veil Willows while crystalline Stardust Spikes rise out of Astral Impactite pockets with zero passive environmental hazards.\n\n" +
                "Valley Flora & Native Wildlife:\n" +
                "▪ Starlit Valley Cover: Floor meadows shimmer at night with Star-Sparkle Grass over Starlit Taiga-Loam and Auroral Feather-Moss, dotted with Astral Lupines, Silver-Star Ferns, Stardust Bells, Stardust Aloe, and hanging Star-Dew Beard-Moss.\n" +
                "▪ Native Astral & Taiga Wildlife: Home to prowling Astral Mirage Stalkers, floating Aurora Jellies, Mossy-Log Owls, chorus-singing Veil Foxes, Arctic Lynxes, Barrow Crypt-Glow Owls, Aurorafowl, and Grots attuned strictly to Astral (60%) and Taiga (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.STAR_SPARKLE_GRASS_BLOCK.get()),
                745f, 0.0f, a_env - 2.65f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_astral_valleys_blocks_gear", "Star-Sparkle Turf, Boots & Flare-Darts", "ENVIRONMENT & NATURE",
                "Star-Sparkle Grass, Starlit Taiga-Loam, Stardust-Crystal Star-Strider Boots, and thrown Stardust Flare-Darts.",
                "Overview & Description:\n" +
                "Starlight and boreal Materia enrich the valley soil and crystalline outcrops with practical travel and scouting gear:\n\n" +
                "Valley Terrain & Wayfarer Gear:\n" +
                "▪ Star-Sparkle Grass Block & Starlit Taiga-Loam: Midnight-indigo turf (Light 3) that sparkles brighter under night skies, softens falls by 25%, eases chill, and spreads onto neighboring Starlit Taiga-Loam (Light 1). Panning Starlit Taiga-Loam in a Copper Silt-Sieve sifts out Stardust Fragments.\n" +
                "▪ Star-Strider Boots: Faceted Stardust-Crystal greaves crafted from Stardust Fragments, Starlight Cloth, and Astral-Pine Planks. Grants smooth half-block slope step-assist, 40% fall padding, safe walking over Powder Snow, and quiet muffled footsteps.\n" +
                "▪ Stardust Flare-Dart: Disposable starlight crystal dart crafted in batches of 4 from a Stardust Fragment, Stardust Bell Petal, and Stick. Direct hits deal 2 damage (1 heart) and apply 10s of Glowing and 3s of Slowness I to light up targets in dark valleys or caves.",
                "env_biome_astral_valleys", 1, new ItemStack(ModItems.STAR_STRIDER_BOOTS.get()),
                855f, 0.0f, a_env - 2.63f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_astral_valleys_landmarks", "Stargazer Cabins & Transit Watch-Towers", "ENVIRONMENT & NATURE",
                "Cozy Astral-Pine Stargazer Cabins and tall Celestial Transit Watch-Towers lit strictly from indoors.",
                "Overview & Description:\n" +
                "Two stargazing landmarks shelter valley travelers using straight 90-degree Astral Star-Pine and Astral Marble framing, half-slab porch steps, connected wooden fences, and zero outdoor lanterns:\n\n" +
                "Two Valley Landmarks:\n" +
                "▪ Astral-Pine Stargazer Cabin: A gabled Astral Star-Pine and Astral Marble Brick cabin on a wraparound wooden porch with glowing Astral Glass roof skylights, indoor Celestial Orrery Lanterns, and stargazer supply chests.\n" +
                "▪ Celestial Transit Watch-Tower: A tall Astral Marble and Starlight Pillar survey tower with a mid-level wooden balcony, an interior ladder climb, and a sealed Astral and Taiga Glass observatory dome stocked with Starlight Draught Ampoules and Stardust Flare-Darts.",
                "env_biome_astral_valleys", 1, new ItemStack(ModItems.STARDUST_FLARE_DART.get()),
                855f, 0.0f, a_env - 2.67f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_aura_alpine", "Aura Alpine", "ENVIRONMENT & NATURE",
                "Rare Aura and Aegis Materia mountain horns, knife-edge ridges, cirque passes, and low valley cloud seas.",
                "Overview & Description:\n" +
                "Aura Alpine rises as tall, sharp mountain horns and curved rocky ridges piercing above a quiet white sea of valley clouds into a clear deep-blue sky swept by horizontal wind currents. Infused strictly with Aura (60%) and Aegis (40%) Materia, its lower meadows wear frosted-sage grass and soil beneath windswept Zephyr Whisper-Ash and Bristlecone Crag-Pine trees while upper cliffs expose pale Calcite, Diorite, Aegis-Plated Stone, and buoyant Zephyr Ice cornices.\n\n" +
                "Zephyr Peaks, Thin Air & Wildlife:\n" +
                "▪ Zephyr Peaks & High Thin Air: Climbing onto high peaks grants lighter gravity with Jump Boost I and drifting wind rings. Near the very highest summits in open sky, thin air slows unprotected climbers slightly unless sheltered indoors, standing near a Wind-Baffle or Aegis Scree Lantern, wearing mountaineer boots, or blessed with Aura Crest, Zephyr Weight, or Bastion Poise.\n" +
                "▪ Native Aura & Aegis Wildlife: Home to soaring Zephyr Simurghs, Aurora Jellies, Cloud-Plume Jackalopes, Aegis Tortoises, Rime-Back Ovis, Aurorafowl, mountain Goats, and Grots attuned strictly to Aura (60%) and Aegis (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.ALPINE_EDELWEISS.get()),
                745f, 0.0f, a_env - 2.82f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aura_alpine_gear", "Zephyr Gale-Disc", "ENVIRONMENT & NATURE",
                "Disposable thrown Aegis-Quartz and wind-fiber disc that knocks targets back on a gust and cushions falls.",
                "Overview & Description:\n" +
                "Mountaineers bind faceted Aegis Quartz with woven Zephyr Glass-Fiber and Aura-Drift Fiber to shape balanced throwing discs tuned to mountain updrafts:\n\n" +
                "Crafting & Wind-Gust Utility:\n" +
                "▪ Crafting Recipe: Combine 2 Aegis Quartz, 2 Zephyr Glass-Fiber, and 1 Aura-Drift Fiber at a Crafting Table to craft 4 Zephyr Gale-Discs (stacking up to 16).\n" +
                "▪ Gust Knockback & Slow Falling: Throwing a Zephyr Gale-Disc sends it flying straight through the air. Direct hits deal 2 damage (1 heart), push the target backward with a crisp upward wind gust, and grant 3 seconds of Slow Falling.",
                "env_biome_aura_alpine", 1, new ItemStack(ModItems.ZEPHYR_GALE_DISC.get()),
                855f, 0.0f, a_env - 2.80f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aura_alpine_pavilion", "Zephyr-Ash Wind-Ring Pavilion", "ENVIRONMENT & NATURE",
                "Uncommon Zephyr-Ash, Calcite, and Aegis-Plated Stone mountain pass shelter with an Aura Glass skylight.",
                "Overview & Description:\n" +
                "Set sparingly on sheltered mountain saddles and cirque shoulders, the Zephyr-Ash Wind-Ring Pavilion offers travelers a warm roofed rest stop out of the thin summit air:\n\n" +
                "Architecture & Supplies:\n" +
                "▪ Skylight Shelter: Built with straight 90-degree Zephyr Whisper-Ash timber, pale Calcite, and Aegis-Plated Stone, featuring half-slab steps, connected wooden porch railings, a bright central Aura and Aegis Glass cupola skylight, and indoor Wind-Baffle and Aegis Scree Lanterns.\n" +
                "▪ Mountaineer Chests: Two supply chests inside hold Aura Draught Ampoules, Bastion Draught Ampoules, Zephyr Gale-Discs, and Aegis Crystal Shards.",
                "env_biome_aura_alpine", 1, new ItemStack(ModBlocks.AURA_WIND_BELL.get()),
                855f, 0.0f, a_env - 2.84f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_cold_abyssal_chasm", "Cold Abyssal Chasm", "ENVIRONMENT & NATURE",
                "Rare subterranean Abyss and Taiga Materia cave halls of Deep-Sea Slate, Stone-Pines, and glowing trenches.",
                "Overview & Description:\n" +
                "Hidden deep beneath frozen seas and cold boreal mountains, Cold Abyssal Chasm opens into vast vaulted caverns of Midnight-Indigo Deep-Sea Slate, dark Abyssal Chasm-Moss terraces, and flooded bioluminescent trenches beneath a pitch-black ceiling dripping with water and frost. Attuned strictly to Abyss (60%) and Taiga (40%) Materia, its ledges support calcified Petrified Stone-Pines, dark Barrow Black-Pines, and towering Abyssal Lantern-Cap mushrooms whose sea-green gills illuminate the depths.\n\n" +
                "Bioluminescent Trenches, Heavy Water & Cave Wildlife:\n" +
                "▪ Heavy-Water Chasm Pressure: Swimming in deep chasm water slows unprotected swimmers and pulls gently downward unless wearing Abyssal Ballast-Greaves, swimming with Depth Strider or Conduit Power, or protected by an Abyssal Draught Ampoule.\n" +
                "▪ Native Cave Wildlife: Prowled by Cryo-Stalkers, Mud-Lurker Salamanders, Barrow Crypt-Glow Owls, Mycelial Spore-Weavers, Glow Squids, rare deep-trench Void Sea Serpents, and Grots attuned strictly to Abyss (60%) and Taiga (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.DEEP_SEA_SLATE.get()),
                745f, 0.0f, a_env - 2.99f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cold_abyssal_chasm_gear", "Deep-Sea Slate, Ballast-Greaves & Depth-Charges", "ENVIRONMENT & NATURE",
                "Abyssal Chasm-Moss, Deep-Sea Slate, Abyssal Ballast-Greaves, Hadal Depth-Charges, and Abyssal Draughts.",
                "Overview & Description:\n" +
                "Delvers exploring Cold Abyssal Chasm harvest dense Deep-Sea Slate and glowing chasm flora to forge pressure-proof diving equipment and tonics:\n\n" +
                "Terrain Blocks, Diving Gear & Ampoules:\n" +
                "▪ Abyssal Chasm-Moss & Deep-Sea Slate: Deep-Teal Chasm-Moss cushions 35% of cavern fall damage and eases cold-pool chill over seamless Midnight-Indigo Deep-Sea Slate.\n" +
                "▪ Abyssal Ballast-Greaves: Brass-riveted Deep-Sea Slate and Barrow-Pine diving boots that negate Heavy-Water pressure, boost cold-water swim stride by 50%, grip cavern ice shelves, and cut fall damage by 40%.\n" +
                "▪ Hadal Depth-Charge & Abyssal Draught Ampoule: Thrown Hadal Depth-Charges deal 2 damage and unleash a non-destructive water-shockwave pulse inflicting 5 seconds of Slowness II, while Abyssal Draught Ampoules grant 3 minutes of Hadal Buoyancy and Night Vision (with a brief 10-second Slowness I decompression heaviness if drunk in dry air).",
                "env_biome_cold_abyssal_chasm", 1, new ItemStack(ModItems.ABYSSAL_BALLAST_BOOTS.get()),
                855f, 0.0f, a_env - 2.97f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cold_abyssal_chasm_dungeon", "Chasm Landmarks & Hadal Bathysphere Citadel", "ENVIRONMENT & NATURE",
                "Diving Bell-Lodges, Chasm Watch-Bridges, Monolith Vaults, and the multi-story Hadal Bathysphere Citadel.",
                "Overview & Description:\n" +
                "Four subterranean structures anchor the Cold Abyssal Chasm with straight timber-and-slate framing, connected wooden railings, and indoor or Abyss Glass lighting:\n\n" +
                "Landmarks & Multi-Story Citadel:\n" +
                "▪ Diving Bell-Lodge, Watch-Bridge & Monolith Vault: Poolside Barrow-Pine Diving Bell-Lodges with indoor moon-pool hatches, Chasm-Spanning Watch-Bridges over glowing trenches, and Sunken Petrified Monolith Vaults beneath Abyss Glass skylights.\n" +
                "▪ Hadal Bathysphere & Root-Panopticon Citadel: An eighteen-room multi-story subterranean citadel built around and down the walls of a glowing chasm, fusing Blue Ice sluices, bubble-column airlocks, a live Abyss-Essence Cistern, and an Abyss Glass Bathysphere Dome directly into Petrified Stone-Pine root-vaulted spore halls and a covered chasm viaduct stacked atop multi-tier Abyss Glass Panopticon galleries, a vertical bubble-column diving-bell shaft, stone stairwells, a Leviathan Moon-Pool Arena, and the domed Grand Diving-Bell Sanctum.",
                "env_biome_cold_abyssal_chasm", 1, new ItemStack(ModItems.HADAL_DEPTH_CHARGE.get()),
                855f, 0.0f, a_env - 3.01f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_mossy_meadow", "Mossy Meadow", "ENVIRONMENT & NATURE",
                "Sunlit Overgrowth and Vitae Materia meadows carpeted in Viridian Clover Vitae Moss, Overgrown Stone, and clear spring brooks.",
                "Overview & Description:\n" +
                "Mossy Meadow opens Entropica's temperate plains and forest regions with gentle sunlit hills draped in woven Viridian Clover Vitae Moss, moss-mantled Overgrown Stone benches, ancient moss-rooted oaks, towering Verdant Canopy-Parasol mushrooms, and clear spring-fed brooks drifting with warm golden pollen motes. Attuned strictly to Overgrowth (60%) and Vitae (40%) Materia, the entire meadow is a peaceful sanctuary free of natural hazards.\n\n" +
                "Sunlit Vitae Sanctuary & Native Wildlife:\n" +
                "▪ Sunlit Vitae Sanctuary: Standing on sunlit Vitae Moss or Overgrown Stone helps travelers shake off lingering Poison and Wither faster while cushioning falls across the soft mossy hills.\n" +
                "▪ Native Meadow Wildlife: Grazed peacefully by Overgrowth Ovis, Bloom Crawlers, Amber-Weeping Stags, Cloud-Plume Jackalopes, buzzing Bees, Sheep, Rabbits, and Grots attuned strictly to Overgrowth (60%) and Vitae (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.VITAE_MOSS.get()),
                970f, 0.0f, a_env - 0.30f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mossy_meadow_blocks_ampoule", "Vitae Moss, Overgrown Stones & Vitality Ampoule", "ENVIRONMENT & NATURE",
                "Cushioning Viridian Clover Vitae Moss, Grass-style spreading Overgrown Stone/Calcite/Diorite/Granite/Deepslate (+ recraftable Slabs), and Meadow Vitality Ampoules.",
                "Overview & Description:\n" +
                "Herbalists and builders prize Mossy Meadow's lush mossy stonework and sun-warmed nectar tonics:\n\n" +
                "Blocks & Restorative Tonic:\n" +
                "▪ Vitae Moss & Overgrown Stones (+ Recraftable Slabs): Vitae Moss glows softly (Light 3), cushions 35% of fall damage, spreads with Bone Meal onto nearby bare stones, crafts Vitae Moss Slabs, and combines with Bone Meal into Vitae Fertilizer or drapes onto Stone, Calcite, Diorite, Granite, Deepslate, and Aureate Calcite to craft Overgrown Stone, Overgrown Calcite, Overgrown Diorite, Overgrown Granite, Overgrown Deepslate, and Overgrown Aureate Calcite. All Overgrown rocks cushion 20% of fall damage, spread naturally like Grass on Dirt (reverting to their own base stone only if smothered), and craft turf-fringed Half-Slabs that recraft (2 Slabs -> 1 Full Block) right back into full stone and overgrown blocks.\n" +
                "▪ Meadow Vitality Ampoule: Brewed from a Medium Ampoule, Vitae Nectar, Amber Nectar, Vitae Moss, and a Honeycomb. Drinking it purges Poison, Wither, and Hunger, grants 3 minutes of Meadow Vitality (continuous Poison and Wither protection plus gentle sunlit health and food recovery) and 15 seconds of Regeneration I, accompanied by a mild 8-second Slowness I honey drowsiness.",
                "env_biome_mossy_meadow", 1, new ItemStack(ModItems.MEADOW_VITALITY_AMPOULE.get()),
                1085f, 0.0f, a_env - 0.27f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_deep_moss_and_scraper", "Deep Moss Strains, Blocks & Scraper", "ENVIRONMENT & NATURE",
                "Ten subterranean Deep Moss colors and noble-gas glowing variants growing across Overgrown Deepslate, harvested with a Scraper into Deep Moss Scrap and Deep Moss Blocks.",
                "Overview & Description:\n" +
                "Inside rare subterranean Deep-Moss Grottos—or when cultivated across cave Deepslate—ten distinct cave-adapted Deep Moss strains flourish alongside Normal Overgrowth, all unified under Overgrown Deepslate with the active moss strain noted in its item lore. Each moss colony spreads strictly true to its own exact color across neighboring bare Deepslate:\n\n" +
                "Strains, Scraping & Cultivation:\n" +
                "▪ Five Matte Deep Moss Colors: Deep Moss Teal, Deep Moss Yellow, Deep Moss Red, Deep Moss Blue, and Deep Moss Purple form plush, velvety mineral-tinted moss carpets across cave ledges.\n" +
                "▪ Five Glowing Deep Moss Variants: Glowing Deep Moss Orange, Glowing Deep Moss Lime, Glowing Deep Moss Blue, Glowing Deep Moss Neon (crimson-scarlet noble-gas glow), and Glowing Deep Moss Argon (royal violet-purple noble-gas glow) emit a balanced Light 7 cave glow on Deepslate (Light 8 as full Deep Moss Blocks), drift colored spore motes, and continue spreading their own color across dim cavern Deepslate by their own glow.\n" +
                "▪ Scraper, Axe Scraping, Deep Moss Scrap & Deep Moss Blocks: Forged from an Iron Ingot, Flint, and a Stick, the dedicated Scraper peels two Deep Moss Scraps cleanly off Overgrown Deepslate while leaving bare Deepslate intact so neighboring colonies can regrow over it—and any standard Axe can also scrape one to two Deep Moss Scraps off Overgrown Deepslate in a pinch! Four Deep Moss Scraps weave into a plush Deep Moss Block (which cushions 35% of fall damage and uncrafts back into four Scraps), and right-clicking bare Deepslate with any Deep Moss Scrap directly plants that strain for selective cave farming and alchemical preparation.",
                "env_mossy_meadow_blocks_ampoule", 1, new ItemStack(ModItems.SCRAPER.get()),
                1200f, 0.0f, a_env - 0.27f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_deep_moss_mushroom_grottos", "Underground Deep-Moss Grottos & Mushroom Trees", "ENVIRONMENT & NATURE",
                "Rare subterranean Overgrown Deepslate cave pockets crowned by curved, bell-capped, and tiered Deep-Moss Mushroom Trees matching the exact color and glow of the moss.",
                "Overview & Description:\n" +
                "Deep beneath the Overworld in enclosed Deepslate and lower Stone caverns, rare subterranean oases bloom where Overgrown Deepslate and plush Deep Moss cushions carpet the cave floor alongside towering Deep-Moss Mushroom Trees whose caps, pleated under-gills, and floor sprouts match the exact color and bioluminescence of the moss colony below:\n\n" +
                "Cave Grottos, Fungal Architecture & Cultivation:\n" +
                "▪ Cohesive Underground Grottos: Each hidden grotto adopts a single moss colony—any of the five matte Deep Moss colors (Teal, Yellow, Red, Blue, Purple), any of the five Glowing Deep Moss variants (Orange, Lime, Blue, Neon, Argon), or classic verdant Overgrowth in upper Stone caverns—painting the surrounding Deepslate while growing one to three color-matched Mushroom Trees.\n" +
                "▪ Fluted Stems, Cushioned Caps & Glowing Gills: Every Deep-Moss Mushroom Tree rises on pale fluted Deep-Moss Mushroom Stems and all-bark Hyphae buttresses into curved cave parasols, deep bell-caps, or multi-tiered shelf canopies. Their velvety Mushroom Caps cushion 45% of fall damage (emitting Light 8 on glowing variants), while sheltered Mushroom Gills underneath glow softly at Light 10 on glowing variants and drift colored spore motes.\n" +
                "▪ Plantable Deep-Moss Mushrooms: Small matching Deep-Moss Mushrooms (Light 6 on glowing variants) sprout naturally across each grotto (and when Bone Meal is sprinkled over Overgrown Deepslate or Deep Moss Blocks), growing into full color-matched Deep-Moss Mushroom Trees when fertilized with Bone Meal.",
                "env_deep_moss_and_scraper", 1, new ItemStack(ModItems.DEEP_MOSS_MUSHROOM_ITEM.get()),
                1315f, 0.0f, a_env - 0.27f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mossy_meadow_landmarks", "Meadow Shrines, Shepherd Cotes & Jigsaw Brooks", "ENVIRONMENT & NATURE",
                "Moss-Weave Shrines, Shepherd Cotes, Vitae Spring-Wells, Standing-Stone Rings, and winding Jigsaw Buttercup Brooks.",
                "Overview & Description:\n" +
                "Four pastoral landmarks and multi-segment winding Jigsaw brooks shape the rolling hills of Mossy Meadow:\n\n" +
                "Pastoral Landmarks & Winding Brooks:\n" +
                "▪ Spring-Fed Buttercup Brook (Jigsaw Network): Multi-piece spring brooks that bubble up from Vitae Spring Stone headwater basins and wind, curve, branch at Y-forks, and cross stepping-stone fords across several chunks before pooling into lily dew-ponds and mossy seeps.\n" +
                "▪ Moss-Weave Canopy Shrine & Standing-Stone Ring: Square-arched Overgrown Stone colonnades cradling a live Vitae-Essence altar basin above a root-vaulted crypt, alongside eight-stone Overgrown Stone and Calcite waymarker rings centered around a Vitae Glass skylight over a sunken herbalist cellar.\n" +
                "▪ Shepherd's Moss-Roofed Cote & Sunlit Vitae Spring-Well: Living Vitae Moss cottages with fenced sheep paddocks and roofed two-beehive porches, paired with hipped moss-roofed spring gazebos sheltering crystal spring wells and under-well supply vaults.",
                "env_biome_mossy_meadow", 1, new ItemStack(ModBlocks.OVERGROWN_STONE.get()),
                1085f, 0.0f, a_env - 0.33f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_whispering_grove", "Whispering Grove", "ENVIRONMENT & NATURE",
                "Misty Abyss and Overgrowth Materia old-growth woodland of Spore-Cypress, Lagoon Banyans, and mirror springs.",
                "Overview & Description:\n" +
                "Whispering Grove unfolds as a hushed, misty temperate woodland where buttressed Abyssal Spore-Cypress and arching Lagoon Banyan trees form a tall walkable canopy over deep crystal-indigo mirror springs, mossy root arches, and glowing Abyssal Lantern-Cap and Verdant Canopy-Parasol mushrooms. Attuned strictly to Abyss (60%) and Overgrowth (40%) Materia, its mossy hills are completely safe on dry land while deep nighttime spring pools carry a gentle Undertow chill.\n\n" +
                "Pool Undertow & Native Wildlife:\n" +
                "▪ Nighttime Pool Undertow: Diving into deep shaded grove pools at night slows unprotected swimmers slightly unless protected by a Whispering Hush-Ampoule, Abyssal Ballast-Greaves, Depth Strider, Water Breathing, or Conduit Power.\n" +
                "▪ Native Grove Wildlife: Inhabited by Mud-Lurker Salamanders, chorus-singing Veil Foxes, Barrow Crypt-Glow Owls, Overgrowth Ovis, Bloom Crawlers, rare poolside Peat-Mud Kelpies, Frogs, Glow Squids, and Grots attuned strictly to Abyss (60%) and Overgrowth (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.WHISPERING_MOSS.get()),
                970f, 0.0f, a_env - 0.50f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_whispering_grove_blocks_chime", "Whispering Moss, 3D Hush-Chimes & Ampoule", "ENVIRONMENT & NATURE",
                "Whispering Moss, Abyssal Root-Stone, Lagoon Moss & Stone, 3D Echoing Hush-Chimes, and Whispering Hush-Ampoules.",
                "Overview & Description:\n" +
                "Woodland hermits gather sea-jade moss, hollow Whisper-Reeds, and Spore-Cypress timber to craft quiet stonework, musical wind-chimes, and pool-striding tonics:\n\n" +
                "Blocks, 3D Wind-Chimes & Tonic:\n" +
                "▪ Whispering Moss, Abyssal Root-Stone & Lagoon Stones: Sea-jade Whispering Moss (Light 3, 35% fall cushion) and Midnight-Lagoon Turf-Moss pair with stone-backed Abyssal Root-Stone, Lagoon Overgrown Stone, and Lagoon Overgrown Stone Slabs (20% fall cushion, spreading slowly onto bare Stone).\n" +
                "▪ Echoing Hush-Chime: A hanging three-dimensional Spore-Cypress and Whisper-Reed wind-chime (Light 6) that rings soft musical notes in the breeze and plays a clear chime chord whenever you walk through it, calming nearby angry wildlife and granting brief Whispering Hush.\n" +
                "▪ Whispering Hush-Ampoule: Brewed from a Medium Ampoule, Abyssal Tendril, Vitae Nectar, and Whispering Moss; grants 3 minutes of Whispering Hush and Water Breathing plus 90 seconds of Night Vision, with a brief 8-second Weakness I calm trance.",
                "env_biome_whispering_grove", 1, new ItemStack(ModItems.ECHOING_HUSH_CHIME_ITEM.get()),
                1085f, 0.0f, a_env - 0.47f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_whispering_grove_landmarks", "Pool-Houses, Acoustic Bridges & Jigsaw Hush-Rills", "ENVIRONMENT & NATURE",
                "Stilted Cypress Pool-Houses, Moss-Vaulted Acoustic Bridges, and multi-piece Jigsaw Hush-Rill Brooks.",
                "Overview & Description:\n" +
                "Two hushed woodland landmarks and winding multi-segment Jigsaw brooks thread beneath the old-growth banyan and cypress glades:\n\n" +
                "Woodland Landmarks & Winding Rills:\n" +
                "▪ Meandering Hush-Rill Brook (Jigsaw Network): Multi-piece woodland rills rising from cold Abyssal Root-Stone spring basins to meander, fork, braid around mossy mid-stream boulders, and pool among two-block Whisper-Reeds, Hush-Bell Lilies, and Auroral Lily-Pads across multiple chunks.\n" +
                "▪ Stilted Cypress Pool-House: A cozy Abyssal Spore-Cypress and mossy-stone hermit cottage raised on wooden pilings above a glowing spring pool, featuring a living Whispering Moss roof, connected wooden deck railings, hanging Echoing Hush-Chimes, an indoor moon-pool fishing hatch, and two supply chests.\n" +
                "▪ Moss-Vaulted Acoustic Bridge: A covered timber and mossy-stone footbridge spanning a clear woodland stream beneath a hipped Whispering Moss roof, with connected bridge railings, hanging wind-chimes, and a dry bankside root-vault holding two chests.",
                "env_biome_whispering_grove", 1, new ItemStack(ModBlocks.ABYSSAL_ROOT_STONE.get()),
                1085f, 0.0f, a_env - 0.53f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_static_steppe", "Static Steppe", "ENVIRONMENT & NATURE",
                "Electrified Lightning and Overgrowth Materia prairie plains with frequent skybolts, Fulgurite craters, and tall relay spires.",
                "Overview & Description:\n" +
                "Static Steppe stretches across wide, wind-swept continental grasslands carpeted in golden-chartreuse Steppe Turf-Stone and dark Magnetic Iron-Sand beneath crackling storm clouds. Attuned strictly to Lightning (60%) and Overgrowth (40%) Materia, its open skies discharge lightning bolts far more actively than mountain storm peaks—fusing struck sand, gravel, and stone into glowing Fulgurite Gravel-Glass and Shattered Fulgurite.\n\n" +
                "Storm Skybolts, Grounding & Native Wildlife:\n" +
                "▪ Hyper-Active Steppe Skybolts & Metal Static: Frequent skybolts strike tall conductors, Lodestone tors, and open sand blowouts across the plains. Walking in metal armor builds static charge over time unless grounded by carrying a Grounding Coil, standing on a Static Conductive Mat, or wearing insulated boots.\n" +
                "▪ Native Steppe Wildlife: Roamed by Patina Ovis, Overgrowth Ovis, soaring Storm-Kites, Cryo-Static Hedgehogs, Cloud-Plume Jackalopes, Bloom Crawlers, wild Horses, Donkeys, Rabbits, and Grots attuned strictly to Lightning (60%) and Overgrowth (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.STEPPE_TURF_STONE.get()),
                970f, 0.0f, a_env - 0.67f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_static_steppe_blocks", "Steppe Turf, Magnetic Sand & Fulgurite Glass", "ENVIRONMENT & NATURE",
                "Steppe Turf-Stone, Magnetic Iron-Sand, Shattered Fulgurite, and Fulgurite Gravel-Glass.",
                "Overview & Description:\n" +
                "Relentless prairie skybolts and iron-rich winds shape four signature ground and glass blocks across the Static Steppe while reusing existing Fulgurite Block, Charged Fulgurite, Wind-Sheared Fulgurite, Grounding Coils, and Static Conductive Mats:\n\n" +
                "Steppe Terrain & Fulgurite Suite:\n" +
                "▪ Steppe Turf-Stone: Golden-chartreuse prairie turf layered directly onto solid Stone (15% fall cushion, spreading slowly onto sunlit Stone and sprouting steppe grasses with Bone Meal).\n" +
                "▪ Magnetic Iron-Sand: Heavy dark magnetite sand that obeys gravity, smelts into Iron Nuggets, and gently pulls nearby loose metal drops toward its center.\n" +
                "▪ Shattered Fulgurite & Fulgurite Gravel-Glass: Lightning-cracked dark Shattered Fulgurite (Light 6, Redstone signal 6) and fused Fulgurite Gravel-Glass (Light 5, Redstone signal 4), formed naturally when skybolts strike steppe gravel, sand, and stone.",
                "env_biome_static_steppe", 1, new ItemStack(ModBlocks.SHATTERED_FULGURITE.get()),
                1085f, 0.0f, a_env - 0.64f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_static_steppe_landmarks", "86-Block Relay Spires, Basements & Galvanic Brooks", "ENVIRONMENT & NATURE",
                "12-story Jigsaw Relay Spires, Nomad Yurts, Faraday Spring Cisterns, Fulgurite Kurgans, and Jigsaw Galvanic Brooks.",
                "Overview & Description:\n" +
                "Towering pure-cube Jigsaw relay spires, three underground-cellared steppe landmarks, and winding multi-piece Jigsaw brooks cross the electrified plains:\n\n" +
                "Steppe Landmarks & Winding Brooks:\n" +
                "▪ Galvanic Steppe Relay Spire (86-Block 12-Story Jigsaw Tower): A towering pure-cube Basalt, Copper, Zephyr-Ash, and Lightning Glass spire rising from an underground Faraday vault through nine modular floors and two observation balcony rings up to a vaulted Astral Marble summit observatory and copper lightning-rod crown.\n" +
                "▪ Steppe Nomad Yurt, Faraday Spring Cistern & Fulgurite Kurgan Ring: Pure-cube surface landmarks paired with full underground basements—including a wool-and-turf yurt with a grounded corral and root cellar, a copper-roofed Lightning Diluted Essence Fluid spring viewed through an underground Lightning Glass tank wall, and an eight-monolith Fulgurite Kurgan skylight vault.\n" +
                "▪ Galvanic Steppe Brook (Jigsaw Network): Multi-piece watertight prairie streams winding across chunks between Steppe Turf-Stone, Magnetic Iron-Sand, Shattered Fulgurite, Fulgurite Gravel-Glass, and Spark-Thistles.",
                "env_biome_static_steppe", 1, new ItemStack(ModBlocks.FULGURITE_GRAVEL_GLASS.get()),
                1085f, 0.0f, a_env - 0.70f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_blighted_orchard", "Blighted Orchard", "ENVIRONMENT & NATURE",
                "Inland Blight and Overgrowth Materia hill orchards of gnarled Blight-Thorn trees, mulch rows, and caretaker cottages.",
                "Overview & Description:\n" +
                "Blighted Orchard spreads across quiet inland hills carpeted in olive-russet meadow grass, dark Blighted Bark Mulch beds, and damp Rotten Peat hollows beneath crooked Blight-Thorn trees. Attuned strictly to Blight (60%) and Overgrowth (40%) Materia, its misty rows glow softly with Blight Fungal Cap toadstools and golden Blight-Blossom Bells.\n\n" +
                "Orchard Caretakers & Wildlife:\n" +
                "▪ Blighted Groundskeepers: Hunched orchard caretakers in straw-bark sunhats who peacefully prune Blight-Thorn boughs unless attacked or provoked by unmasked travelers chopping orchard timber or plucking ripe Materia-Echo Fruit nearby.\n" +
                "▪ Native Orchard Fauna: Roamed by Rotting Back Ovis, Rotting Weeping Stags, Boreal Mire-Badgers, Bloom Crawlers, Veil Foxes, Spore Drifters, Mycelial Spore-Weavers, and Grots attuned strictly to Blight (60%) and Overgrowth (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.BLIGHTED_BARK_MULCH.get()),
                1010f, 0.0f, a_env - 0.74f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blighted_orchard_blocks", "Blighted Bark Mulch & Fungal Cap Blocks", "ENVIRONMENT & NATURE",
                "Composted Blighted Bark Mulch beds and softly glowing Blight Fungal Cap toadstool blocks.",
                "Overview & Description:\n" +
                "Two signature orchard blocks reuse existing Blighted Bark Flakes and Blight Fungal Caps across the terraced fruit rows:\n\n" +
                "Orchard Mulch & Fungal Caps:\n" +
                "▪ Blighted Bark Mulch: Dark fibrous bark-flake mulch crafted from four Blighted Bark Flakes (also stripped with an Axe from Blight-Thorn Logs and Wood). Cushions falls by 20% and sprouts Blight-Blossom Bells and Soot-Veil Blight-Caps when fed Bone Meal.\n" +
                "▪ Blight Fungal Cap Block: Spore-crusted sage-emerald mushroom cap block crafted from four Blight Fungal Caps, shedding gentle orchard light across mulch hummocks, nurse-logs, and cottage roofs.",
                "env_biome_blighted_orchard", 1, new ItemStack(ModBlocks.BLIGHT_FUNGAL_CAP_BLOCK.get()),
                1125f, 0.0f, a_env - 0.72f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blighted_orchard_landmarks", "Orchard Cottages, Glasshouses & Spring-Wells", "ENVIRONMENT & NATURE",
                "Modest Keeper's Cottages, Blighted Orchard Glasshouses, Mossy Spring-Wells, and winding Orchard Rills.",
                "Overview & Description:\n" +
                "Three modest rural orchard landmarks and winding spring-fed rills dot the Blighted Orchard hills:\n\n" +
                "Orchard Landmarks & Rills:\n" +
                "▪ Orchard Keeper's Cottage: A one-story Packed Mud, Mud Brick, and Blight-Thorn cottage with an adjacent fruiting espalier garden wall, Blight-Thorn storage chests, and a resident Blighted Groundskeeper.\n" +
                "▪ Blighted Orchard Glasshouse: A Tuff Brick and Blight-Thorn conservatory vaulted with Overgrowth Glass and Blight Glass over raised mulch grafting beds and a grafting composter.\n" +
                "▪ Mossy Orchard Spring-Well & Orchard Rill: Compact Mossy Stone Brick wellheads framing shallow Blight Diluted Essence springs alongside multi-piece watertight orchard rills.",
                "env_biome_blighted_orchard", 1, new ItemStack(ModBlocks.BLIGHT_THORN_LOG.get()),
                1125f, 0.0f, a_env - 0.77f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_barrow_heath", "Barrow Heath", "ENVIRONMENT & NATURE",
                "Misty Barrow and Overgrowth Materia moorlands of Heather-Flecked Barrow Turf, Sepulcher Weeping-Yews, standing stones, and twisting Long-Barrow tombs.",
                "Overview & Description:\n" +
                "Barrow Heath rolls across temperate inland moorlands blanketed in Heather-Flecked Barrow Turf, Barrow Moss drifts, and damp Rotten Peat hollows beneath ancient Sepulcher Weeping-Yews and sentinel Barrow Black-Pines. Attuned strictly to Barrow (60%) and Overgrowth (40%) Materia, its misty hills are dotted with Cairn Bell-Heather, round barrow mounds, standing menhirs, and clear moorland rills.\n\n" +
                "The Sepulcher Shroud & Native Wildlife:\n" +
                "▪ Sepulcher Shroud: Stepping inside the enclosed subterranean chambers of a Long-Barrow snuffs out ordinary Night Vision potions unless the explorer is protected by a Sepulcher Ward-Ampoule.\n" +
                "▪ Native Moorland Fauna: Roamed by Overgrowth Ovis, Barrow Crypt-Glow Owls, Boreal Mire-Badgers, Veil Foxes, prowling Barrow Hounds, ancient Barrow Wight Golems, and Grots attuned strictly to Barrow (60%) and Overgrowth (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.BARROW_HEATH_TURF.get()),
                1045f, 0.0f, a_env - 0.82f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_barrow_heath_landmarks", "Chambered Long-Barrow Labyrinth & Dolmen Rings", "ENVIRONMENT & NATURE",
                "Sprawling twisting subterranean Long-Barrow dungeons, Megalithic Cromlech Dolmen Rings, and moorland rills.",
                "Overview & Description:\n" +
                "Ancient megalithic monuments and winding spring-fed rills cross the Barrow Heath moorlands:\n\n" +
                "Tombs & Standing-Stone Circles:\n" +
                "▪ Chambered Long-Barrow Labyrinth: Beneath an earthen turf-and-megalith entrance mound, a descending passage opens into a sprawling, twisting underground labyrinth of dogleg turns, winding passages, multi-way ossuary junctions, sloping descent tunnels, a subterranean Barrow Diluted Essence chasm bridge, a domed Sepulcher Lych-Bell rotunda, scribe vaults, and a deep Wight-King's Sanctum.\n" +
                "▪ Megalithic Cromlech & Dolmen Ring: A surface circle of towering Deepslate and Tuff monoliths bridged by Barrow Stone Brick lintels around a Barrow Glass dolmen altar, Sepulcher Lych-Bell, sealed Barrow Burial Urn, and Sepulcher-Yew storage chests.\n" +
                "▪ Barrow Heath Moorland Rill: Multi-piece watertight moorland brooks meandering between mossy turf banks and Tuff stepping-stones.",
                "env_biome_barrow_heath", 1, new ItemStack(ModBlocks.SEPULCHER_YEW_LOG.get()),
                1160f, 0.0f, a_env - 0.80f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_barrow_heath_gear", "Barrow-Tread Boots & Sepulcher Lych-Bell", "ENVIRONMENT & NATURE",
                "Moss-cushioned Barrow-Tread Boots for quiet heath striding and resonant Sepulcher Lych-Bells that reveal and challenge nearby Undead.",
                "Overview & Description:\n" +
                "Crafted from Barrow Stone Bricks, Copper, Sepulcher-Yew timber, and Barrow Moss Fibers, two relics aid explorers delving into Barrow Heath's tombs:\n\n" +
                "Relics & Tomb Gear:\n" +
                "▪ Barrow-Tread Boots: Slate, bronze, and Barrow-Moss-cushioned boots designed to pair with Barrow-Slate Greaves. Grant +15% stride speed across heath turf, grass, moss, peat, and barrow masonry, reduce passive Undead and Barrow sentry detection range by 40%, and cushion falls by 35% (+3 safe fall blocks).\n" +
                "▪ Sepulcher Lych-Bell: A standing Sepulcher-Yew and bronze burial bell that sheds gentle spectral light. Right-clicking, brushing against, or powering the bell tolls a deep bronze chord that outlines all Undead, Barrow Hounds, and Barrow Wight Golems within 24 blocks in spectral light for 10 seconds while drawing them directly toward the bell-ringer!",
                "env_biome_barrow_heath", 1, new ItemStack(ModItems.BARROW_TREAD_BOOTS.get()),
                1160f, 0.0f, a_env - 0.85f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_void_touched_grasslands", "Void-Touched Grasslands", "ENVIRONMENT & NATURE",
                "Luminous Null-U and Overgrowth Materia prairies of Singularity Clover-Turf, circular Void sinkholes beneath floating terrain spires, and Waystone-linked dual dungeons.",
                "Overview & Description:\n" +
                "Void-Touched Grasslands roll across temperate highland prairies carpeted in starry Singularity Clover-Turf, two-block Rift-Plume Prairie Grass, and blinking Phase-Snap Bellflowers beneath Umbrella Eclipse-Ebony canopies, Astral-Veil Willows, and giant Verdant Canopy-Parasols. Attuned strictly to Null-U (60%) and Overgrowth (40%) Materia, the prairie enjoys gentle buoyancy and floating violet rift motes.\n\n" +
                "Round Void Pit Chasms, Towering Floating Crag Megaspires & Wildlife:\n" +
                "▪ Round Void Chasms & Floating Crag Megaspires: Circular 12–21 block Void-Stone-sheathed pit chasms plunge deep into the grasslands while towering 70–98 block multi-ribbed Stone, Andesite, and Tuff cliff megaspires float 11–16 blocks overhead in open air—complete with split crag pinnacles, regular Grass Block and Dirt cliff shelves, perched Eclipse-Ebony and Astral-Veil Willow trees, and jagged Void-Stone root fangs hanging over the chasm below.\n" +
                "▪ Native Prairie Fauna: Roamed by Overgrowth Ovis, Veil Foxes, Cloud-Plume Jackalopes, Bloom Crawlers, Void-Rift Shades (with 1 in 14 manifesting as cannibalistic Corrupted Red Void-Shades), Void-Root Maw-Lizards, and Grots attuned strictly to Null-U (60%) and Overgrowth (40%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.NULL_CLOVER_TURF.get()),
                1080f, 0.0f, a_env - 0.92f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_grasslands_dungeons_landmarks", "Multi-Floor Null-Vault, Deep Red-Void Wing & Homesteads", "ENVIRONMENT & NATURE",
                "Floating Sky Observatories over multi-story Sub-Pool Null-Vaults with a deep Waystone-only Red-Void wing, plus hovering shepherd homesteads.",
                "Overview & Description:\n" +
                "Spatial anomalies across Void-Touched Grasslands suspend pastoral ruins in mid-air while concealing a sprawling multi-floor Jigsaw dungeon beneath glowing Materia pools:\n\n" +
                "Multi-Floor Void-Dungeon & Prairie Landmarks:\n" +
                "▪ Rift-Root Observatory & Sub-Pool Null-Vault (Upper Multi-Floor Wing): Every observatory guarantees its surface pool entrance, active sky Waystone, two-story spiral stairwell, two-story Void-Rift Shade spawner balcony atrium, and standing Singularity Root-Heart Sanctum (housing a Void-Rift Shade guardian spawner and gated Waystone), surrounded by branching multi-floor corridors, L-turns, S-curves, stepped ramps, terraced Clover-Willow glades, a hovering sod chasm, a Null-Grafting study, and crystal geodes.\n" +
                "▪ Deep Red-Void Wing (Same Dungeon, Waystone-Only Multi-Floor Wing): Buried deep underground in solid Deepslate as a sealed lower wing of the same dungeon with zero tunnels to the surface—accessible only by reaching and activating the Root-Heart Sanctum's end Waystone to unseal the guaranteed deep arrival Waystone! Every dungeon guarantees its two-story obsidian spiral stairwell, two-story Red Void-Shade gallery arena, broken sky-bridge chasm, corrupted monolith spawner hall, and standing Crimson-Singularity Altar Sanctum.\n" +
                "▪ Levitating Sod-Island Homestead & Twin Phase-Arch Waystation: Hovering shepherd cottages and twin Void-Stone phase arches linked by Horizon Phase-Waystones.",
                "env_biome_void_touched_grasslands", 1, new ItemStack(ModBlocks.HORIZON_PHASE_WAYSTONE.get()),
                1205f, 0.0f, a_env - 0.89f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_corrupted_red_void_shade", "Corrupted Red Void-Shade", "ENVIRONMENT & NATURE",
                "Aggressive, cannibalistic crimson Rift-Lurkers with 1.5x health and damage that spawn 1-in-14 in the wild and rule the deep Red-Void floors.",
                "Overview & Description:\n" +
                "Forged from charred blood-obsidian and glowing ruby Materia, Corrupted Red Void-Shades boast 1.5x the vitality and striking power of standard Void-Rift Shades (337.5 HP and 12 melee damage). In addition to guarding the sealed deep Red-Void floors beneath Void-Touched Grasslands, 1 in every 14 wild Rift-Shades across Null-Fringe Bay, Void-Cracked Alpine, and Void-Touched Grasslands manifests as a Corrupted Red Void-Shade.\n\n" +
                "Cannibalistic Fury, Hostile Combat & Counterplay:\n" +
                "▪ Cannibalizes Normal Void-Rift Shades: Red Void-Shades actively hunt and devour normal Void-Rift Shades (never attacking fellow Red Void-Shades), siphoning vitality with every crimson claw strike and devouring slain Shades' rift cores for a large heal plus a burst of Strength and Speed.\n" +
                "▪ Aggressive on Sight: Immediately locks onto survival players within 28 blocks—ignoring Null-Weave Mantle truces—and ambushes targets with Dimensional Rift-Blinks and upward crimson claw-slashes.\n" +
                "▪ Spatial Anchor Counterplay & Drops: Fighting within 24 blocks of a Spatial Phase Anchor suppresses their rift-blinking; slain shades yield Ender Pearls, Void Crystal Shards, and 5–8x Strong Void Essence.",
                "env_void_grasslands_dungeons_landmarks", 1, new ItemStack(ModItems.RED_VOID_SHADE_SPAWN_EGG.get()),
                1325f, 0.0f, a_env - 0.89f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_grasslands_waystone_gear", "Horizon Phase-Waystone, Shepherd's Crook & Glade Pods", "ENVIRONMENT & NATURE",
                "Craftable and pick-up-able 4-node Horizon Phase-Waystones, 90s-blink Rift-Shepherd's Crooks, and mid-air Pocket-Glade Seed-Pods.",
                "Overview & Description:\n" +
                "Prairie shepherds harness gentle spatial folds to cross sinkholes, herd livestock across floating islands, and link bases or dungeon floors:\n\n" +
                "Spatial Tools & Waystone Networks:\n" +
                "▪ Horizon Phase-Waystone: An open-crown Void-Stone and moss pedestal cradling a counter-spinning Singularity cube and armillary rings. Can be crafted or mined and picked up freely; up to 4 activated Waystones within 144 blocks auto-link top-to-bottom (Sneak + Right-Click cycles stops; Right-Click blinks you and leashed animals, while deeper dungeon Waystones stay gated until physically reached and activated).\n" +
                "▪ Rift-Shepherd's Crook: Right-click a friendly animal or loose item drop within 18m to blink it safely beside you; Sneak + Right-Click blinks yourself 12m forward with 3s of Slow Falling (90-second cooldown).\n" +
                "▪ Pocket-Glade Seed-Pod: Thrown seed-pod that blooms a temporary 12-second 3x3 hovering moss pad in mid-air or over chasms before dissolving cleanly.",
                "env_biome_void_touched_grasslands", 1, new ItemStack(ModItems.RIFT_SHEPHERDS_CROOK.get()),
                1205f, 0.0f, a_env - 0.95f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_radiant_fields", "Radiant Fields", "ENVIRONMENT & NATURE",
                "Sun-drenched Vitae and Overgrowth Materia meadows of Gilded Spring-Turf, blossoming Aureate Pear orchards, spring brooks, and golden fauna.",
                "Overview & Description:\n" +
                "Radiant Fields unfold across warm, sunlit temperate meadows carpeted in Gilded Spring-Turf, Overgrown Aureate Calcite, Vitae Moss drifts, and terraced Aureate Calcite springs beneath arching Aureate Blossom-Pear trees. Saturated with Vitae (60%) and Overgrowth (40%) Materia, golden pollen motes drift gently across the pastures while spring-fed brooks wind between wildflower knolls.\n\n" +
                "Native Radiant & Meadow Wildlife:\n" +
                "▪ Solar Crystalline Qilin & Solar Amber-Weeping Stag: Crystalline Qilins born in Radiant Fields manifest a luminous pearl-quartz and burnished gold Solar coat alongside honey-gold Solar Amber-Weeping Stags drinking along the brooks.\n" +
                "▪ Pastoral Meadow Herds & Grots: Shared peacefully by Overgrowth Ovis, Cloud-Plume Jackalopes, Bloom Crawlers, busy Honeybees, and Grots attuned to Vitae (50%), Overgrowth (35%), and golden Radiant (15%) Materia.",
                "env_biomes", 1, new ItemStack(ModBlocks.GILDED_VITAE_TURF.get()),
                1120f, 0.0f, a_env - 0.99f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_radiant_fields_sun_cistern", "Resonant Vitae Font, Sun-Cistern & Meadow Shrines", "ENVIRONMENT & NATURE",
                "Randomized dry multi-floor Sun-Cistern vaults with clear bottom water sanctums, plus Pear-Keeper Apiaries, Sun-Geode Fanes, and Wayside Sun-Wells.",
                "Overview & Description:\n" +
                "Beneath open-air Resonant Vitae Font pavilions and Aureate Pear pergolas, spiral golden light-shafts descend into ancient subterranean Sun-Cisterns built from Vitae Spring-Stone, Smooth Quartz, and Aureate Pear timber.\n\n" +
                "Shifting Vault Architecture & Surface Landmarks:\n" +
                "▪ Resonant Vitae Font & Sun-Cistern: Every cistern rearranges its dry pillared galleries, elbow turns, rotundas, grand or helical staircases, guardian arenas, underground Pear conservatories, and scribe studies into a fresh layout—reserving clear spring water pools strictly for dead-end cistern alcoves and the monumental Heart of the Sun-Well reservoir at the bottom!\n" +
                "▪ Aureate Pear-Keeper's Apiary, Sun-Geode Fane & Wayside Sun-Well: Surface orchards and meadows host open-air beekeeping pavilions, half-dome Aureate Calcite shrines cradling charged Vitae Cores, and shaded traveler spring wells.",
                "env_biome_radiant_fields", 1, new ItemStack(ModBlocks.VITAE_CORE.get()),
                1245f, 0.0f, a_env - 0.97f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_radiant_fields_cistern_guardians", "Helio-Prism Sentinel & Sun-Scorched Root-Warden", "ENVIRONMENT & NATURE",
                "Hovering parabolic-mirror sentinels that focus three-second lock-on solar beams alongside slumbering mossy heartwood wardens.",
                "Overview & Description:\n" +
                "Two complementary guardians defend the dry colonnades and bottom water sanctums of the Sun-Cistern:\n\n" +
                "Guardian Behavior & Counterplay:\n" +
                "▪ Helio-Prism Sentinel: A hovering chiseled-quartz and bronze-gold astrolabe construct ringed by four beveled mirror shields. When it spots an intruder, it pitches all four mirrors upright into a parabolic solar dish—deflecting incoming arrows while charging a three-second lock-on beam that shifts from amber to blazing gold to white-hot! Ducking behind a cistern pillar breaks its sightline and cancels the shot.\n" +
                "▪ Sun-Scorched Root-Warden: A towering Aureate Pear heartwood and Vitae Spring-Stone sentinel cradling a glowing golden sun-heart inside its open ribcage. It slumbers hunched as an overgrown mossy idol until approached, then delivers heavy forearm slams that flush intruders out from behind pillar cover—and slowly drinks through its roots to heal whenever standing in a dead-end or bottom water pool!",
                "env_radiant_fields_sun_cistern", 1, new ItemStack(ModItems.HELIO_PRISM_SENTINEL_SPAWN_EGG.get()),
                1365f, 0.0f, a_env - 0.97f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_radiant_fields_materia_relics", "Vitae Core, Sun-Font Thurible & Pollen Ampoules", "ENVIRONMENT & NATURE",
                "Materia-powered Vitae Core sanctuaries, Vitae-fueled Sun-Font Thuribles, Small Golden Pollen Ampoules, and Solar Pollen-Draughts.",
                "Overview & Description:\n" +
                "Apothecaries and shrine-keepers of Radiant Fields bottle sunlit pollen and channel Vitae Materia into restorative sanctuary vessels:\n\n" +
                "Materia Vessels & Restorative Relics:\n" +
                "▪ Vitae Core: A pillared Aureate Calcite and bronze-gold sanctuary core strictly powered by Vitae or Overgrowth Materia—fed via Vapor Pneumatic Pipes, Hydraulic Liquid Materia Pipes, or hand-fueled with Vitae and Overgrowth Ampoules or Essences! While charged, it glows brightly and projects a six-block healing, toxin-cleansing, and sunlit armor-mending sanctuary aura, dimming when its reservoir empties.\n" +
                "▪ Sun-Font Thurible: A gilded censer storing up to 100 Vitae Materia (recharged from Vitae Ampoules, Vitae Essences, Pollen Ampoules, or a charged Vitae Core). Spending 10 Vitae Materia unleashes a six-block golden wave that purges toxins, grants Sun-Ward Absorption, outlines nearby foes, and mends worn gear in sunlight.\n" +
                "▪ Golden Pollen Ampoule & Solar Pollen-Draught Ampoule: Right-click Golden Pollen-Plume Grass or Aureate Pear Leaves with a Small Ampoule to bottle a Golden Pollen Ampoule (uncorked for a healing, crop-nourishing, bee-calming pollen cloud), or brew it with Sun-Chalice Lilies and Honey into a Solar Pollen-Draught Ampoule granting 60 seconds of Sun-Grace.",
                "env_biome_radiant_fields", 1, new ItemStack(ModItems.SUN_FONT_THURIBLE.get()),
                1245f, 0.0f, a_env - 1.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_storm_swept_plains", "Storm-Swept Plains", "ENVIRONMENT & NATURE",
                "Wind-battered temperate squall prairies beneath relentless supercell thunderclouds, charged with 60% Storm and 40% Overgrowth Materia.",
                "Overview & Description:\n" +
                "Storm-Swept Plains stretch across open, wind-worn green grasslands, Overgrown Stone bluffs, rain-swollen squall brooks, and vitrified Fulgurite Gravel-Glass scars beneath a low-hanging, 32-block-thick supercell thundercloud canopy. Saturated with Storm (60%) and Overgrowth (40%) Materia, overhead storm decks ripple continuously with cyan-white sheet lightning and frequent ground skybolts that fuse struck gravel into Fulgurite Gravel-Glass and Charged Fulgurite.\n\n" +
                "Natural Features & Prairie Flora:\n" +
                "▪ Wind-Bent Trees, Tarns & Updraft Vents: Wind-bent Oak and Zephyr-Ash copses, sideways wind-thrown logs, rain-filled squall tarns, and natural Zephyr Updraft Grate vents dot the open grasslands alongside FulguriteReed, Static Spear-Grass, Gale-Thistle, Gale-Bloom Dandelion, and Zephyr-Glass Grass.",
                "env_biomes", 1, new ItemStack(ModItems.STORM_CAPACITOR_ITEM.get()),
                1145f, 0.0f, a_env - 1.06f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_storm_swept_plains_obelisk", "Zephyr Gale Obelisk, Weather-Watch Mill & Storm-Cellar", "ENVIRONMENT & NATURE",
                "Eighteen-block Zephyr Gale Obelisks with central updraft shafts and Hurricane Blowout Traps, plus Weather-Watch Mills and Drover Storm-Cellars.",
                "Overview & Description:\n" +
                "Three storm-hardened landmarks rise across Storm-Swept Plains alongside winding Rain-Swollen Squall Brooks:\n\n" +
                "Landmark Mechanics & Exploration:\n" +
                "▪ Zephyr Gale Obelisk (Structure 11): A tapering 18-block Andesite, Overgrown Stone, and Charged Fulgurite monolith built around a hollow 3x3 Zephyr Updraft Grate lift shaft leading to a copper-rod Summit Sky-Chest Platform. Beware the Gold Pressure Plates guarding its four ground-level doorways—stepping onto one triggers a sudden horizontal Hurricane Blowout Trap that hurls intruders back out onto the plains!\n" +
                "▪ Storm-Vane Weather-Watch & Turbine Mill: A stone-and-Zephyr-Ash prairie watchtower crowned by a Simurgh Wind Turbine, copper Lightning Rod, four windmill sails, and an indoor Storm Capacitor bench.\n" +
                "▪ Leeward Drover's Storm-Cellar & Windbreak: An L-shaped stone windbreak and sod lean-to sheltering a dry underground storm cellar.",
                "env_biome_storm_swept_plains", 1, new ItemStack(ModBlocks.ZEPHYR_UPDRAFT_GRATE.get()),
                1270f, 0.0f, a_env - 1.04f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_storm_swept_plains_gear", "Storm Capacitor & Wind-Runner Feather", "ENVIRONMENT & NATURE",
                "Three-way Storm-Materia accumulator blocks that absorb player lightning strikes when carried, paired with Storm-fueled Wind-Runner Feathers.",
                "Overview & Description:\n" +
                "Wayfarers of Storm-Swept Plains harness supercell squalls directly into portable capacitors and tailwind plumes:\n\n" +
                "Three-Way Charging & Tailwind Mobility:\n" +
                "▪ Storm Capacitor: Stores up to 200 Storm Materia (emitting 0–15 Redstone power, dynamic cyan light, and connecting to Vapor and Liquid Materia Pipes while preserving its exact stored charge between item and placed block). Charges automatically in three ways: (1) passively while spending time in Storm-Swept Plains and Storm biomes, (2) faster outdoors during rain and thunderstorms, and (3) surging +100 Storm Materia whenever lightning strikes the block, an overhead Lightning Rod, or a player carrying the capacitor in their inventory—cutting incoming player lightning damage by 50%!\n" +
                "▪ Wind-Runner Feather: Recovered from Zephyr Gale Obelisk Sky-Chests or crafted from Zephyr Feathers and Charged Copper Scutes. Spends 10 Storm Materia (auto-siphoning from a carried Storm Capacitor when needed) to launch you forward on a tailwind burst (1.5x stronger in rain or thunderstorms) with Slow Falling, Speed II, and soft landing cushioning.",
                "env_biome_storm_swept_plains", 1, new ItemStack(ModItems.WIND_RUNNER_FEATHER.get()),
                1270f, 0.0f, a_env - 1.09f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_storm_swept_plains_fauna", "Storm-Charged Dragonfly & Aurora-Winged Zephyr", "ENVIRONMENT & NATURE",
                "Lightning-supercharged four-winged copper dragonflies and updraft-gliding aurora wind-lords native to Storm-Swept Plains.",
                "Overview & Description:\n" +
                "Two elemental flyers patrol the tarns, brooks, and thermal updrafts of Storm-Swept Plains alongside Zephyr-Simurghs, Storm-Kites, Patina & Overgrowth Ovis, Cloud-Plume Jackalopes, Horses, Bloom Crawlers, and Storm/Overgrowth Grots:\n\n" +
                "Behavior & Harvests:\n" +
                "▪ Storm-Charged Dragonfly: Hovers and darts over rain pools, Fulgurite Reeds, and Storm Capacitors with four translucent blue-quartz wing planes. Nearby lightning strikes supercharge its copper scutes for 60 seconds; drops Charged Copper Scutes.\n" +
                "▪ Aurora-Winged Zephyr: Soars effortlessly along Zephyr Updraft Grate wind columns on four multi-panel seafoam-cyan aurora wings. Peaceful unless provoked (defending itself with a strong wing-gust knockback), and can be gently sheared with Shears for a Zephyr Feather.",
                "env_storm_swept_plains_obelisk", 1, new ItemStack(ModItems.ZEPHYR_FEATHER.get()),
                1390f, 0.0f, a_env - 1.06f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_spore_orchard", "Spore Orchard", "ENVIRONMENT & NATURE",
                "Humid temperate orchard valleys of gnarled Spore-Wood oaks and towering Verdant Canopy-Parasol mushrooms, steeped in 60% Spore and 40% Overgrowth Materia.",
                "Overview & Description:\n" +
                "Spore Orchards form sheltered, humid valleys blanketed in golden-green grass, rich Mycelial Loam, Vitae Moss cushions, and Overgrown Stone outcrops beneath a pale yellow-green sky and drifting golden spore motes. Infused with Spore (60%) and Overgrowth (40%) Materia, gnarled Spore-Wood oaks and glowing Verdant Canopy-Parasol giant mushrooms tower over winding mycelial orchard brooks and muddy wallows.\n\n" +
                "Natural Features & Orchard Flora:\n" +
                "▪ Gnarled Spore-Wood Oaks, Canopy-Parasols & Brooks: Ground-rooted Spore-Wood oaks draped in Moss-Curtain Vines and climbable Spore Fungal Shelf-Caps grow alongside glowing Verdant Canopy-Parasol mushrooms, sideways nurse logs, mushroom fairy rings, muddy sow wallows, and meandering mycelial brooks lined with Spore-Burst Puffballs and Yellow Spore Pods.",
                "env_biomes", 1, new ItemStack(ModBlocks.VERDANT_PARASOL_MUSHROOM.get()),
                1165f, 0.0f, a_env - 1.13f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spore_orchard_landmarks", "Parasol Still-House & Giant-Stump Cellar", "ENVIRONMENT & NATURE",
                "Living mushroom-roofed orchard cottages and hollowed ancient Spore-Wood mushroom-curing cellars.",
                "Overview & Description:\n" +
                "Two rustic orchardist landmarks nestle among the clearings and brooks of the Spore Orchard:\n\n" +
                "Landmark Mechanics & Exploration:\n" +
                "▪ Orchardist's Parasol Still-House & Spore-Loft: A mossy stone and Spore-Wood cottage sheltered beneath the glowing gills of a living Verdant Canopy-Parasol mushroom cap, complete with a ground-floor brewing room, outdoor mushroom-drying racks, and a ladder up to a warm upper Spore-Loft.\n" +
                "▪ Hollow Giant-Stump Mushroom Cellar: The massive hollowed trunk of an ancient Spore-Wood tree ringed with outer shelf fungi, hiding a ladder down into a cool underground mushroom-curing cellar stocked with barrels, mycelial growing beds, and orchard supplies.",
                "env_biome_spore_orchard", 1, new ItemStack(ModBlocks.SPORE_WOOD_LOG.get()),
                1280f, 0.0f, a_env - 1.13f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spore_orchard_fauna", "Fungal Mud-Sows & Peat Compost-Beasts", "ENVIRONMENT & NATURE",
                "Mushroom-backed wild orchard pigs and gentle soil-enriching peat apes native to the Spore Orchard.",
                "Overview & Description:\n" +
                "Two peaceful fungal creatures forage across the Spore Orchard alongside Mycelial Spore-Weavers, floating Spore Drifters, Sylvan Amber-Weeping Stags, Boreal Mire-Badgers, Overgrowth Ovis, Mooshrooms, Bees, Bloom Crawlers, and Spore/Overgrowth Grots:\n\n" +
                "Behavior & Harvests:\n" +
                "▪ Fungal Mud-Sow: A stocky peat-soil wild pig wearing a mossy back cape crowned with three red-spotted mushrooms. Use Shears to harvest its back mushrooms and Fungal Mud-Peat harmlessly—it wallows in mud, loam, and mossy creek banks to regrow them, and defends itself with a poisonous headbutt if attacked.\n" +
                "▪ Peat Compost-Beast: A gentle peat-and-moss ape with glowing golden shelf mushrooms along its spine. It pats rich compost into bare dirt to enrich nearby soil and help surrounding plants grow, loves being fed mushrooms, and drops Dense Peat Fiber.",
                "env_spore_orchard_landmarks", 1, resolveBiome11Icon("fungal_mud_peat", Items.RED_MUSHROOM),
                1395f, 0.0f, a_env - 1.13f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_shimmering_glade", "Shimmering Glade", "ENVIRONMENT & NATURE",
                "Sun-dappled golden birch and Aureate Blossom-Pear clearings lined with sparkling Glass Sand brooks, steeped in 60% Mirage and 40% Overgrowth Materia.",
                "Overview & Description:\n" +
                "Shimmering Glades are warm, sunlit woodland clearings carpeted in golden-green grass, Vitae Moss cushions, Overgrown Aureate Calcite, Overgrown Stone, and sparkling Glass Sand lenses beneath warm golden haze and gentle mirage light shimmers. Infused with Mirage (60%) and Overgrowth (40%) Materia, fine golden-cyan sparkles rise off the grass while warm amber motes drift down from birch and Aureate Pear canopies.\n\n" +
                "Natural Features & Glade Flora:\n" +
                "▪ Golden Birches, Glowberry Arches & Mirror Brooks: Ground-rooted Birch and Aureate Blossom-Pear trees hung with glowing Glowberry Vines stand beside winding Glass Sand brooks, calm clear-water mirror basins, Vitreous Stone prism outcrops, fallen mossy birch logs, fairy blossom rings, and clusters of Sun-Dew Prism-Lilies, Shimmering Mirage Blossoms, Amber Nectar Blossoms, and Shimmerpetals.",
                "env_biomes", 1, new ItemStack(ModBlocks.SUN_DEW_PRISM_LILY.get()),
                1180f, 0.0f, a_env - 1.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_shimmering_glade_landmarks", "Glassblower's Pavilion & Mirror-Spring Well", "ENVIRONMENT & NATURE",
                "Sunlit glassblower cottages with subterranean Birch-Root Prism Cellars, paired with Wayside Mirror-Spring Wells.",
                "Overview & Description:\n" +
                "Two peaceful artisan landmarks rise among the brooks and clearings of the Shimmering Glade:\n\n" +
                "Landmark Mechanics & Exploration:\n" +
                "▪ Glade Glassblower's Pavilion & Birch-Root Prism Cellar: A sunlit Birch and Aureate Pear cottage topped with a vaulted Mirage Glass skylight roof, a glassblowing hearth, an Amber Nectar bottling counter, and a Mirage Sun-Catcher display. A flush 2x2 Mirage Glass floor window beams daylight straight down into a dry 6-block-deep underground Birch-Root & Prism Cellar hung with roots and Glowberry Vines.\n" +
                "▪ Fata-Morgana Mirror-Spring Well & Sun-Dial Arch: A mossy stone, calcite, and Aureate Pear archway spanning a calm 5x5 clear-water well lit from beneath a Mirage Glass floor, crowned at its top by an open Mirage Glass sun-dial ring.",
                "env_biome_shimmering_glade", 1, new ItemStack(ModBlocks.MIRAGE_SUN_CATCHER.get()),
                1295f, 0.0f, a_env - 1.18f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_shimmering_glade_gear", "Sun-Dew Prism-Lily, Mirage Sun-Catcher & Prism Relic", "ENVIRONMENT & NATURE",
                "Nectar-filling Sun-Dew Prism-Lilies, daylight Mirage-Materia condensers, and Mirage-powered Moss-Grown Prism Relics.",
                "Overview & Description:\n" +
                "Artisans of the Shimmering Glade gather condensed sunlight and Mirage Materia through prism lilies, open crystal condensers, and ancient mossy relics:\n\n" +
                "Flora, Condenser & Relic Mechanics:\n" +
                "▪ Sun-Dew Prism-Lily (Light 6): A sculpted golden-cream chalice lily cradling a suspended sun-dew prism droplet (also placeable in Flower Pots). Right-click a dew-filled lily with a Glass Bottle to bottle Amber Nectar while the flower naturally regrows its dew over time; breaking without Shears drops Mirage Pollen.\n" +
                "▪ Mirage Sun-Catcher: Stores up to 200 Mirage Materia across 5 glowing crystal stages (Light 2–12, 0–15 Redstone signal, full Vapor and Liquid Materia Pipe support, and full charge preservation when mined or carried). Condenses Mirage Materia automatically under open daytime sky—faster inside Shimmering Glade and near Mirage Lilies or Blossoms—and clears Double Vision on players within 12 blocks while charged.\n" +
                "▪ Moss-Grown Prism Relic: Found in Pavilion Prism Cellars and Mirror-Spring Wells. Spends 10 Mirage or Overgrowth Materia (auto-drawing from a carried Mirage Sun-Catcher or Essence) to clear Double Vision, Poison, Slowness, and Blindness, grant 8s of Mirage Phasing, Polarized Sight, and Regeneration I plus 5s of Invisibility, and leave behind a harmless shimmering leaf-and-light decoy.",
                "env_biome_shimmering_glade", 1, new ItemStack(ModItems.MOSS_GROWN_RELIC.get()),
                1295f, 0.0f, a_env - 1.23f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_shimmering_glade_fauna", "Mossy-Log Owl, Bark-Chameleon & Sylvan Bark-Boar", "ENVIRONMENT & NATURE",
                "Birch-camouflaged owls, translucent Earth-and-Mirage bark-chameleons, and sapling-backed woodland boars.",
                "Overview & Description:\n" +
                "Three camouflaged woodland creatures inhabit the Shimmering Glade alongside Mirage Fata-Sprites, Veil Foxes, Sylvan Amber-Weeping Stags, Cloud-Plume Jackalopes, Overgrowth Ovis, Luminoths, Bees, Bloom Crawlers, and Mirage/Overgrowth Grots:\n\n" +
                "Behavior & Harvests:\n" +
                "▪ Mossy-Log Owl: A peaceful tree-roosting owl disguised in Birch-Bark & Moss (or Oak-Bark & Moss in darker woods). Pushes attackers back harmlessly with a leafy wing-gust if startled, and can be gently sheared with Shears for Soft Moss-Feathers.\n" +
                "▪ Mossy Bark-Chameleon: A curious mossy-bark lizard with independently swiveling turret eyes, a quick-snapping red spiral tongue, and natural color shifting that blends with the ground underfoot. Turns glassy and translucent when perched still or startled, can be sheared for Bark-Chameleon Scales, and yields both Earth Materia and Mirage Materia.\n" +
                "▪ Sylvan Bark-Boar: A sturdy bark-armored wild boar carrying three small living saplings on its mossy back (which can be sheared off and regrown as it roots in grass and moss), dropping Sylvan Boar Hide.",
                "env_shimmering_glade_landmarks", 1, new ItemStack(ModItems.BARK_CHAMELEON_SCALE.get()),
                1410f, 0.0f, a_env - 1.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_amber_glade", "Amber Glade", "ENVIRONMENT & NATURE",
                "Sheltered ancient Amber-Wood oak hollows with warm healing clear-water springs, steeped in 60% Oasis and 40% Overgrowth Materia.",
                "Overview & Description:\n" +
                "Amber Glades are warm, sunken woodland hollows carpeted in deep woodland-emerald grass, Vitae Moss cushions, Vitae Spring Stone, Overgrown Stone, and Overgrown Aureate Calcite beneath golden root-level mist. Infused with Oasis (60%) and Overgrowth (40%) Materia, warm spring water gently thaws chill and grants Regeneration I to travelers who rest in its clear pools while golden resin motes drift down from ancient Amber-Wood and Aureate Pear trees.\n\n" +
                "Natural Features & Glade Flora:\n" +
                "▪ Weeping Amber Oaks, Warm Amber Brooks & Spring Pools: Ground-rooted ancient Amber-Wood oaks weeping Block of Amber Resin seams stand beside winding Vitae Spring Stone brooks, steaming thermal spring pools, travertine ledges, mossy root arches, nurse logs, resin-seep stumps, and blooms of Amber-Tear Orchids, Amber Nectar Blossoms, Mist-Veil Marshmallows, Meadow Butter-Bells, and Amber Sundews.",
                "env_biomes", 1, new ItemStack(ModBlocks.AMBER_TEAR_ORCHID.get()),
                1195f, 0.0f, a_env - 1.27f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_glade_landmarks", "Resin-Tapper's Pavilion & Wayside Footbridge", "ENVIRONMENT & NATURE",
                "Warm skylight Resin-Tapper cottages with eave beehives, paired with covered Amber-Wood spring footbridges.",
                "Overview & Description:\n" +
                "Two peaceful woodland landmarks shelter beside the warm brooks and tapped oaks of the Amber Glade:\n\n" +
                "Landmark Mechanics & Exploration:\n" +
                "▪ Glade Resin-Tapper's & Apiary Pavilion: A cozy Overgrown Stone, Vitae Spring Stone, and Amber-Wood cottage built beside a tapped Amber-Wood trunk with sap barrels and sheltered beehives. Topped by a vaulted Oasis Glass skylight roof and furnished indoors with a resin-boiling hearth, a potted Amber-Tear Orchid, an Amber Sap-Condenser, and warm indoor lantern light.\n" +
                "▪ Wayside Amber-Spring Footbridge: A covered Amber-Wood and Overgrown Stone timber arch-footbridge with a 2x2 Oasis Glass roof window spanning a clear-water Vitae Spring Stone brook lined with Mist-Veil Marshmallows and Amber-Tear Orchids.",
                "env_biome_amber_glade", 1, new ItemStack(ModBlocks.AMBER_SAP_CONDENSER.get()),
                1310f, 0.0f, a_env - 1.25f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_glade_gear", "Amber-Tear Orchid, Sap-Condenser & Amber-Tear Charm", "ENVIRONMENT & NATURE",
                "Resin-weeping Amber-Tear Orchids, Overgrowth-biome Amber Sap-Condensers, and Moss-Wrapped Amber-Tear Charms.",
                "Overview & Description:\n" +
                "Resin-tappers of the Amber Glade gather golden sap and Overgrowth-filtered Oasis Materia using slipper-orchids, bio-filter condensers, and moss-bound amber charms:\n\n" +
                "Flora, Condenser & Charm Mechanics:\n" +
                "▪ Amber-Tear Orchid (Light 6): A deep-emerald woodland orchid cradling a glowing golden resin teardrop (also placeable in Flower Pots). Right-click with a Glass Bottle for Bottled Amber Nectar or bare-handed for a Weeping Amber Tear while the flower naturally refills over time.\n" +
                "▪ Amber Sap-Condenser (Overgrowth-Biome Locked): A dark-slate, copper, Amber-Wood, and living Vitae Moss condenser drum storing up to 200 Oasis Materia across 5 glowing sight-glass levels (Light 0–12, 0–15 Redstone signal, Vapor & Liquid Materia Pipe support, and charge retention when mined). Its living Vitae Moss filter pads ONLY condense sap in biomes that have Overgrowth Materia in their biome list—going dormant in non-Overgrowth biomes—and grant gentle Regeneration I within 12 blocks while active.\n" +
                "▪ Moss-Wrapped Amber-Tear Charm: Stores up to 100 Oasis or Overgrowth Materia. Right-clicking spends 10 Materia to clear Poison, Wither, Slowness, and Freezing, grant 10s of Regeneration II and Absorption I, and pulse a 4.5-block golden-sap ring that slows nearby hostile monsters for 6s.",
                "env_biome_amber_glade", 1, new ItemStack(ModItems.AMBER_TEAR_CHARM.get()),
                1310f, 0.0f, a_env - 1.30f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_glade_fauna", "Sylvan Bramble-Fox & Lichen-Back Badger", "ENVIRONMENT & NATURE",
                "Nimble thorn-whipping birch-and-moss bramble-foxes and sturdy turf-foraging lichen-backed badgers.",
                "Overview & Description:\n" +
                "Two camouflaged woodland creatures roam the Amber Glade alongside Sylvan Amber-Weeping Stags, Cloud-Plume Jackalopes, Overgrowth Ovis, Bees, Foxes, sparse Bloom Crawlers, and Oasis/Overgrowth Grots:\n\n" +
                "Behavior & Harvests:\n" +
                "▪ Sylvan Bramble-Fox: A fast, neutral woodland fox disguised in Leafy-Moss or Birch-Thorn fur (28 HP). Has a 30% chance to dodge melee strikes with a quick back-leap, whips wooden tail-thorns when provoked, and can be peacefully sheared with Shears for Sylvan Thorn-Fur (also dropping Overgrowth Materia on death).\n" +
                "▪ Lichen-Back Badger: A sturdy, neutral stone-and-lichen forest digger (36 HP, 4 Armor) that roots through mossy glade turf for insects. Swipes with heavy front claws when provoked while kicking up moss and dirt that briefly slows attackers, dropping Lichen-Coated Claws and Overgrowth Materia.",
                "env_amber_glade_landmarks", 1, new ItemStack(ModItems.SYLVAN_THORN_FUR.get()),
                1425f, 0.0f, a_env - 1.27f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_dust_silt_heath", "Dust-Silt Heath", "ENVIRONMENT & NATURE",
                "Barren wind-scoured olive-grass plateaus and grey-silt blowouts shrouded in 20-block dry dust haze, steeped in 60% Dust and 40% Overgrowth Materia.",
                "Overview & Description:\n" +
                "Dust-Silt Heaths are bleak, wind-swept temperate uplands carpeted in pale olive-green grass, Coarse Dirt, Wind-Scoured Loess, and pockets of Grey Sand and Coarse Gravel beneath a dusty brown-yellow sky. Infused with Dust (60%) and Overgrowth (40%) Materia, fine sand and grey silt blow sideways across the barren mounds while thick dry dust haze cuts long-range sight down to roughly 20 blocks.\n\n" +
                "Barren Terrain & Hardy Heath Flora:\n" +
                "▪ Silt Blowouts, Stunted Spruce Clumps & Heath Scrub: Wide-open scoured plateaus feature Grey Sand blowout hollows, wind-carved loess yardangs, gravel pans, rock tors, rare wind-bent Silver-Pine and Spruce clumps, rattling Wind-Blown Dust Scrub, and wind-arched Aura-Drift Sedge.",
                "env_biomes", 1, new ItemStack(ModItems.DUST_WOVEN_TALISMAN.get()),
                1210f, 0.0f, a_env - 1.34f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_dust_silt_heath_shelter_and_talisman", "Wayside Wind-Shelter & Dust-Woven Talisman", "ENVIRONMENT & NATURE",
                "Rare leeward stone-and-pine wind-shelters and Dust-Materia talismans that part dry heath fog.",
                "Overview & Description:\n" +
                "Across the barren reaches of the Dust-Silt Heath, rare wayside stone shelters and copper-bound Dust-Core talismans protect travelers from blinding grit:\n\n" +
                "Landmark & Talisman Mechanics:\n" +
                "▪ Wayside Wind-Baffle Shelter & Milepost Cairn: A rare 3-walled leeward Overgrown Stone, Wind-Scoured Loess, and Silver-Pine traveler's wind-shelter opening away from the west sand-wind beside a Tough-Fiber-lashed stone milepost cairn.\n" +
                "▪ Dust-Woven Heath Talisman: Stores up to 100 Dust or Overgrowth Materia. Carrying it on your hotbar or offhand (>= 5 Materia) parts the 20-block dry heath dust fog for clear distance sight and clears Wind-Blown Dust Scrub blindness; right-clicking spends 10 Materia to unleash a 5-block Silt-Squall Gust that grants 8s of Speed I and Slow Falling while knocking back and blinding nearby hostile monsters.",
                "env_biome_dust_silt_heath", 1, new ItemStack(ModItems.DUST_WOVEN_TALISMAN.get()),
                1325f, 0.0f, a_env - 1.32f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_dust_silt_heath_fauna", "Silica Scarab & Barren Heath Wildlife", "ENVIRONMENT & NATURE",
                "Sun-basking fused-silica beetles alongside Dust-Core Golems, Lichen-Back Badgers, and Sylvan Bark-Boars.",
                "Overview & Description:\n" +
                "Hardy silt-adapted creatures roam the sparse plateaus of the Dust-Silt Heath alongside Cloud-Plume Jackalopes, Overgrowth Ovis, Rabbits, and Dust/Overgrowth Grots:\n\n" +
                "Behavior & Harvests:\n" +
                "▪ Silica Scarab: A peaceful 6-legged beetle in Golden Dune-Silt or Solar Amber & Dark Slate coats (20 HP) that scuttles across Grey Sand and loess pockets. Under sunny skies it pauses to hinge open its frosted fused-silica wing-cases like solar reflector mirrors, and drops Fused Silica Plates (craftable into Mirage Glass) along with Mirage and Dust Materia.\n" +
                "▪ Canonical Heath Foragers: Hovering Dust-Core Golems patrol silt blowouts, Lichen-Back Badgers burrow into dry sandy turf, and Sylvan Bark-Boars forage beneath rare stunted spruce clumps.",
                "env_dust_silt_heath_shelter_and_talisman", 1, new ItemStack(ModItems.FUSED_SILICA_PLATE.get()),
                1440f, 0.0f, a_env - 1.34f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_crimson_orchard", "Crimson Orchard", "ENVIRONMENT & NATURE",
                "Flesh-red Sinew-Blade Turf gorges, Dark Oxblood Sanguine Stone tendrils, and weeping Blood-Root Iron-Oak groves steeped in 60% Blood and 40% Overgrowth Materia.",
                "Overview & Description:\n" +
                "Crimson Orchards are eerie, mist-filled valley gorges carpeted in all-red fibrous Sinew-Blade Turf (plus recraftable Sinew-Blade Turf Slabs), Crimson Ridge Moss, Red Clay-Sand, and reworked Dark Oxblood Sanguine Stone beneath a crimson mist and red-tinted sky. Infused with Blood (60%) and Overgrowth (40%) Materia, harmless red-tinted clear-water brooks wind past weeping Blood-Root Iron-Oaks while crimson dust motes drift slowly upward from the floor.\n\n" +
                "Sanguine & Bone Tendril Carver & Orchard Flora:\n" +
                "▪ Curving Ground Tendrils & Crimson Flora: Sinuous 3D tendrils erupt directly from the gorge floor (~90% Dark Oxblood Sanguine Stone, ~5% directional Bone Blocks, and ~5% Crimson Nylium / Netherrack scars) alongside Great Weeping Blood-Root Iron-Oaks, Red Algae stone banks, Sanguine Lilies, Blood-Root Succulents, Sanguine Chalice-Blooms, Crimson Vein-Ferns, Blood-Tendril Brambles, and Sanguine Fungal Shelf-Caps.",
                "env_biomes", 1, new ItemStack(ModBlocks.SINEW_BLADE_TURF.get()),
                1225f, 0.0f, a_env - 1.41f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_crimson_orchard_landmarks", "Crimson Cider & Sap-Press Lodge", "ENVIRONMENT & NATURE",
                "Open-veranda Blood-Root Iron-Oak and Sanguine Clay Brick press-houses built beside red-water orchard tubs.",
                "Overview & Description:\n" +
                "Tucked along sheltered terraces of the Crimson Orchard stands the orchardists' timber-and-brick press lodge:\n\n" +
                "Landmark Mechanics & Exploration:\n" +
                "▪ Crimson Cider & Sap-Press Lodge: An open-veranda press-house crafted from Blood-Root Iron-Oak timber and Sanguine Clay Bricks atop a Dark Oxblood Sanguine Stone foundation ringed by Sinew-Blade Turf and Red Algae stone. Inside sits a pre-charged Sanguine Sap-Press, stacked Blood-Root Iron-Oak Barrels, a potted Sanguine Lily, warm indoor Crimson Tide Lantern light, and two supply chests beside an outdoor red-water sap tub.",
                "env_biome_crimson_orchard", 1, new ItemStack(ModBlocks.SANGUINE_SAP_PRESS.get()),
                1340f, 0.0f, a_env - 1.39f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_crimson_orchard_gear", "Sinew-Blade Turf, Sanguine Sap-Press & Heart-Root Talisman", "ENVIRONMENT & NATURE",
                "All-red flesh-like Sinew-Blade Turf, Blood-biome Sanguine Sap-Presses, and Sanguine Heart-Root Talismans.",
                "Overview & Description:\n" +
                "Orchardists of the Crimson Orchard cultivate fibrous crimson turf and press Blood Materia using living bio-strainer drums and root-bound hematite talismans:\n\n" +
                "Turf, Sap-Press & Talisman Mechanics:\n" +
                "▪ Sinew-Blade Turf & Slab: Fibrous oxblood-to-scarlet sinew turf over Dirt that spreads naturally to adjacent Dirt and supports recrafting 2 Sinew-Blade Turf Slabs back into 1 full Sinew-Blade Turf block.\n" +
                "▪ Sanguine Sap-Press (Blood-Biome Locked): A dark-slate, copper, Blood-Root Iron-Oak, and living Vitae Moss strainer press storing up to 200 Blood Materia across 5 glowing sight-glass levels (Light 0–12, 0–15 Redstone signal, Vapor & Liquid Materia Pipe support, Glass Bottle Sanguine Nectar tapping, and charge retention when mined). It ONLY presses crimson sap and radiates its 12-block Regeneration I aura in biomes with Blood Materia in their biome list—going dormant outside Blood biomes.\n" +
                "▪ Sanguine Heart-Root Talisman: Stores up to 100 Blood or Overgrowth Materia. Carrying it on your hotbar or offhand (>= 5 Materia) wards off sting and bleed damage from Blood-Root Succulents and Blood-Tendril Brambles; right-clicking spends 12 Materia to clear Blindness, Wither, Weakness, and Bleeding, grant 8s of Regeneration II and Strength I, and slow nearby hostile monsters for 4s.",
                "env_biome_crimson_orchard", 1, new ItemStack(ModItems.SANGUINE_HEART_ROOT_TALISMAN.get()),
                1340f, 0.0f, a_env - 1.44f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_crimson_orchard_fauna", "Nighthaunt Feline & Moss-Core Ironroot Golem", "ENVIRONMENT & NATURE",
                "Shadow-blinking neon-spotted gorge panthers and towering Crimson-Sap Ironroot Golem sentinels.",
                "Overview & Description:\n" +
                "Two formidable native creatures prowl and guard the Crimson Orchard alongside Sylvan Bramble-Foxes, crimson-camouflaged Mossy Bark-Chameleons, sparse Bloom Crawlers, and Blood/Overgrowth Grots:\n\n" +
                "Behavior & Harvests:\n" +
                "▪ Nighthaunt Feline: A hostile shadow-indigo panther dappled with glowing neon-purple spots and magenta eyes (48 HP, 8 Attack). Blinds prey for 2s on pounce strikes, shadow-blinks behind attackers in purple smoke when struck, and drops Nighthaunt Fur along with Blood and Abyss Materia.\n" +
                "▪ Moss-Core Ironroot Golem: A towering neutral orchard guardian woven from Blood-Root Iron-Oak roots and mossy stone around a pulsing crimson heart-core (150 HP, 12 Attack, 8 Armor), wearing its Crimson-Sap Iron-Oak coat in Blood biomes (or Emerald Moss-Core coat in green woods). Regenerates slowly on living turf or moss, slams the ground with a root-stomp when provoked, and drops an Ironwood Heart-Core plus Strong Overgrowth and Blood Materia.",
                "env_crimson_orchard_landmarks", 1, new ItemStack(ModItems.IRONWOOD_HEART_CORE.get()),
                1455f, 0.0f, a_env - 1.41f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_biome_astral_grove", "Astral Grove & Liquid Starlight", "ENVIRONMENT & NATURE",
                "Starlit Star-Sparkle Grass forests, translucent Astral & Constellation Wood canopies, Liquid Starlight terraces, and 3D Starlight Parallax rivers steeped in 60% Astral and 40% Overgrowth Materia.",
                "Overview & Description:\n" +
                "Astral Groves are enchanted starlit forests carpeted in Star-Sparkle Grass Block over Starlit Taiga-Loam, interwoven with Auroral Feather-Moss, Vitae Moss, Overgrown Stone, and sunken Astral Marble boulders beneath glowing blue-indigo mist and purple stardust motes. Infused with Astral (60%) and Overgrowth (40%) Materia, meandering Jigsaw rivers flow through the grove with a living 3-plane 3D Starlight-Sky Parallax cosmos visible beneath the water surface.\n\n" +
                "Liquid Starlight, Jigsaw Fountain-Mounds & Crash Canyons:\n" +
                "▪ Liquid Starlight & Terraced Springs: Modular Jigsaw travertine fountain-mounds rise tallest at their center crown basin and cascade dense, glowing Liquid Starlight (Light 10, bucketable, cushions 100% of fall damage, grants Starlight Grace & Night Vision, reveals cloaked stalkers, recharges the Star-Moss Astrolabe Charm, and crystallizes Lava into Astral Impactite or Astral Marble) down into lower surrounding catch-pools.\n" +
                "▪ Meteorite Crash Canyons & 5x5 Hollow Nurse Logs: Long 32-38m crash canyons gouge 11-14 blocks deep through white Astral Marble strata to a 5x5-7x7 Astral Impactite meteorite geode sphere cradling Astral Crystals and a chest of Stardust Fragments, while 5x5 fallen Constellation Wood nurse logs offer a full 3x3 walkable glowing seafoam heartwood tunnel.",
                "env_biomes", 1, new ItemStack(ModItems.LIQUID_STARLIGHT_BUCKET.get()),
                1225f, 0.0f, a_env - 1.48f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_astral_grove_landmarks", "Astrolabe Rotunda & Geode Root-Sanctum", "ENVIRONMENT & NATURE",
                "Open-oculus stargazing rotundas with a 3x3 Astral Mirror, Completed Star Charts, Celestial Journals, and sunken geode cellars.",
                "Overview & Description:\n" +
                "Ancient stargazers erected two tranquil observatories across the Astral Grove without disturbing its natural woodland:\n\n" +
                "Landmark Mechanics & Exploration:\n" +
                "▪ Star-Gazer's Astrolabe Rotunda: An octagonal Astral Marble and Astral Wood observatory housing an exact 3x3 connected Astral Mirror directly beneath an open sky oculus, a Stationary Brass Telescope, a charged Star-Dew Condenser, two Attuned Display Vitrines displaying Completed Star Charts with randomly chosen Constellations (which pin that constellation to the night sky when right-clicked!), and chests holding additional Completed Star Charts and random Scholar's Celestial Journals (Volumes I-XIII).\n" +
                "▪ Sunken Geode Root-Sanctum: A living Constellation Wood root arch above a 4-block ladder descending into an Astral Impactite and Stardust Crystal geode cellar equipped with a Liquid Starlight font, a Star-Dew Condenser, a vitrine-mounted Completed Star Chart, and supply chests.",
                "env_biome_astral_grove", 1, new ItemStack(ModBlocks.STAR_DEW_CONDENSER.get()),
                1340f, 0.0f, a_env - 1.46f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_astral_grove_gear", "Star-Dew Condenser & Astrolabe Charm", "ENVIRONMENT & NATURE",
                "Astral-biome-locked 0-200 Astral Materia condensers and stalker-revealing Star-Moss Astrolabe Charms.",
                "Overview & Description:\n" +
                "Artisans of the Astral Grove harness starlight and living Auroral Feather-Moss through two specialized devices:\n\n" +
                "Device & Charm Mechanics:\n" +
                "▪ Star-Dew Condenser: A carved Astral Marble, Astral Wood, and sunken Auroral Feather-Moss alembic strictly locked to condense dew ONLY in biomes with Astral Materia in their biome list. Stores 0-200 Astral Materia (Light 0 -> 14, 0-15 Redstone/comparator output, Vapor & Liquid Materia pipe ports), projects a 12-block Night-Sight Sanctuary Aura, bottles Stardust Nectar or Astral Essence Ampoules, and recharges the Star-Moss Astrolabe Charm.\n" +
                "▪ Star-Moss Astrolabe Charm: Stores 0-100 Astral/Overgrowth Materia. Passively outlines invisible or mist-cloaked stalkers within 14 blocks in glowing cyan and wards off Darkness while in the hotbar or offhand; Right-Click (-10 Materia) triggers a Starfall Canopy Pulse granting Night Vision, Slow Falling, and Jump Boost II while revealing nearby hostiles.",
                "env_biome_astral_grove", 1, new ItemStack(ModItems.STAR_MOSS_ASTROLABE_CHARM.get()),
                1340f, 0.0f, a_env - 1.50f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_astral_grove_fauna", "Astral Mirage Stalker & Starlit Grove Fauna", "ENVIRONMENT & NATURE",
                "80%-translucent twin-tailed stardust panthers alongside Astral Starlight Qilins and Astral Star-Moss Owls.",
                "Overview & Description:\n" +
                "Beneath the glowing silver-blue and seafoam canopies prowl and perch three signature starlit creatures alongside Veil Foxes, Aurorafowl, drifting Luminoth star-moths, sparse Bloom Crawlers, and 60% Astral / 40% Overgrowth Grots:\n\n" +
                "Behavior & Harvests:\n" +
                "▪ Astral Mirage Stalker: A sleek twin-tailed stardust panther apex predator (96 HP; 115 HP & Light 8 on rare 5% Nova Gold coats, alongside 75% Midnight Indigo and 20% Eclipse Black). Fades to 80% translucent in twilight mist and forest shade unless outlined by Liquid Starlight or a Star-Moss Astrolabe Charm, leaps 8 blocks in a silent star-pounce, whips its twin star-tipped tails in a stagger spin, and drops Mirage Dust, rare Stardust Whiskers, and Astral/Mirage Materia.\n" +
                "▪ Astral Starlight Qilin & Astral Star-Moss Owl: Native Astral Grove coat variants of the Crystalline Qilin (deep indigo-obsidian scales with cyan-violet constellation antlers) and Mossy-Log Owl (star-sap indigo bark plumage dusted with glowing Auroral Feather-Moss).",
                "env_astral_grove_landmarks", 1, new ItemStack(ModItems.STARDUST_WHISKERS.get()),
                1455f, 0.0f, a_env - 1.48f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_flora", "Elemental Flora & Trees", "ENVIRONMENT & NATURE",
                "Materia-attuned wildflowers, hanging roots, defensive brambles, fungal shelf-caps, and elemental timber.",
                "Overview & Description:\n" +
                "Across Entropica's six climatic zones, plant life adapts directly to regional Materia streams—producing luminous petals, reactive defensive thorns, alchemical nectars, and specialized timber.\n\n" +
                "Origin & Obtaining:\n" +
                "Harvested carefully with Shears or Glass Bottles across Overworld, Cave, and Nether biomes for Crucible Materia extraction, brewing, dyes, protective linings, and decorative Flower Pot displays.",
                "hub_environment", 0, new ItemStack(ModBlocks.RIMEBLOOM.get()),
                280f, 0.0f, a_env, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_glacial_heart_root", "Glacial Heart-Root & Cryo-Grenades", "ENVIRONMENT & NATURE",
                "Water-freezing hanging roots harvested carefully with Shears or Axes and crafted into throwable Cryo-Grenades.",
                "Overview & Description:\n" +
                "Dense, deep-blue hanging root tendrils saturated with pure Glacial Materia that cling beneath Blue-Glacier Shelf overhangs, Silent Fjord basalt cliffs, and Runic Spire archways—gradually freezing open surface water directly below into ice and chilling anything that brushes against them (Slowness IV + frostbite).\n\n" +
                "Harvesting Hazard & Drops:\n" +
                "▪ Shears, Silk Touch, or Axe: Safely harvests Glacial Heart-Roots (breaking bare-handed shatters the sub-zero tendrils for 3 hearts of freezing damage!).\n\n" +
                "Throwable Cryo-Grenades:\n" +
                "▪ Crafted from Glacial Heart-Root / Frost-Core reagents, Snowballs, Frozen Moss Clumps, and Gunpowder (yields 4x Cryo-Grenades). Right-click to hurl a cryo-sphere that freezes nearby surface water into Ice, douses flames, and blasts foes within 3.5 blocks with frost damage, Slowness III, and deep freeze buildup.",
                "env_flora", 0, new ItemStack(ModItems.CRYO_GRENADE.get()),
                420f, 0.0f, a_env + 0.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_shielding_bramble", "Shielding Bramble & Thorned Wire", "ENVIRONMENT & NATURE",
                "Blast-resistant metallic silver shelf vines sheared for Spiked Armor Linings and defensive Thorned Wire.",
                "Overview & Description:\n" +
                "A rigid, geometric silver bramble infused with Aegis Materia that crawls along exposed frozen coastal ledges, shrugging off explosions and pricking careless intruders.\n\n" +
                "Origin & Obtaining:\n" +
                "Grows naturally along Blue-Glacier Shelf edges (Light Level 1, high blast resistance). Harvest with Shears to collect 1-2 Shielding Thorn-Fibers.\n\n" +
                "Crafting Uses:\n" +
                "▪ Thorned Wire: Woven from 3 Shielding Thorn-Fibers and 2 Iron Nuggets into blast-resistant defensive wire coils that inflict Slowness II and 1.5 piercing damage on monsters moving through them.\n" +
                "▪ Spiked Armor Lining: Stitched from 4 Shielding Thorn-Fibers and Leather; deals automatic 2.0 thorns retaliation damage back to melee attackers while carried.",
                "env_flora", 1, new ItemStack(ModBlocks.SHIELDING_BRAMBLE.get()),
                420f, 0.0f, a_env - 0.04f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_auroral_feather_moss", "Auroral Feather-Moss & Auroral Lanterns", "ENVIRONMENT & NATURE",
                "Color-shifting bioluminescent moss carpets and Light Level 15 monster-warding Auroral Lanterns.",
                "Overview & Description:\n" +
                "Feathery bioluminescent moss carpets (Light Level 9) that drape Coarse Gravel islets and Glimmer-Ice banks across the Auroral Skerries, shimmering in emerald, magenta, and cyan Aurora Materia hues.\n\n" +
                "Origin & Obtaining:\n" +
                "Harvest intact with Shears, or break by hand to gather 1-2x Glowing Auroral Fibers.\n\n" +
                "Crafting Uses:\n" +
                "▪ Auroral Lantern (Light Level 15): Framed from 8 Iron Nuggets around a Glowing Auroral Fiber. Casts full aurora radiance (standing or hanging) and establishes a 16-block warding aura that blocks natural hostile monster spawns.",
                "env_flora", 1, new ItemStack(ModBlocks.AURORAL_FEATHER_MOSS.get()),
                495f, 0.0f, a_env - 0.14f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mist_veil_fern", "Mist-Veil Fern & Camouflage Cloak", "ENVIRONMENT & NATURE",
                "Silver-fronded geothermal ferns with warm peach hearts woven into stealth-granting Camouflage Cloaks.",
                "Overview & Description:\n" +
                "Translucent silver ferns (Light Level 4) with a warm glowing peach heart that flourish amid rising geothermal steam vents on Coarse Gravel, Basalt, and Glimmer-Ice.\n\n" +
                "Origin & Obtaining:\n" +
                "Harvest intact with Shears (also displayable in Flower Pots), or break normally for 1x Mist-Veil Frond.\n\n" +
                "Crafting Uses:\n" +
                "▪ Camouflage Cloak: Woven from 4 Mist-Veil Fronds, 2 Leather, and String. When worn on the chest or held in the offhand, it cuts hostile monster detection range in half (-50%) and wraps you in warm mist Invisibility while sneaking.",
                "env_flora", 1, new ItemStack(ModBlocks.MIST_VEIL_FERN.get()),
                475f, 0.0f, a_env + 0.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_auroral_lily_pad", "Auroral Lily-Pad & Thermal Heat Lamp", "ENVIRONMENT & NATURE",
                "Warm glowing water lilies that keep channels ice-free and fuel 10-block snow-melting Thermal Heat Lamps.",
                "Overview & Description:\n" +
                "Floating geothermal water lilies (Light Level 11) native to the steaming channels of the Auroral Skerries that gently warm the water beneath them, melting surface ice within a 3-block radius.\n\n" +
                "Origin & Obtaining:\n" +
                "Collect intact with Shears, or harvest without Shears for 1x Warm Aurora Petal.\n\n" +
                "Crafting Uses:\n" +
                "▪ Thermal Heat Lamp (Light Level 14): Built from Copper Ingots, Glass, Redstone, and a Warm Aurora Petal. Passively (and on right-click thermal pulses) melts snow layers and surface ice into water across a 10-block radius while clearing freezing chill on nearby players.",
                "env_flora", 1, new ItemStack(ModBlocks.AURORAL_LILY_PAD.get()),
                475f, 0.0f, a_env + 0.14f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spore_cannon", "Spore-Cannon Puffball", "ENVIRONMENT & NATURE",
                "Turret puffball launching toxic spore projectiles.",
                "Overview & Description:\n" +
                "A crimson-purple puffball stalk with a glowing crater orifice that targets non-Nether entities.\n\n" +
                "Special Properties:\n" +
                "Scans an 8-block radius and launches Toxic Spore Projectiles dealing 2.0 HP damage, Poison II, and Nausea.",
                "env_flora", 1, new ItemStack(ModBlocks.SPORE_CANNON_PUFFBALL.get()),
                370f, 0.0f, a_env + 0.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_pyre_thorn_launcher", "Pyre-Thorn Launcher", "ENVIRONMENT & NATURE",
                "Prickly magma stalk firing rapid ignited thorns.",
                "Overview & Description:\n" +
                "A lava-veined stalk topped with a magma pod that fires 3-round burst volleys of Ignited Magma Thorns.\n\n" +
                "Special Properties:\n" +
                "Scans a 10-block radius, dealing 1.5 HP piercing damage per thorn and setting targets on fire for 3s.",
                "env_flora", 1, new ItemStack(ModBlocks.PYRE_THORN_LAUNCHER.get()),
                370f, 0.0f, a_env + 0.25f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spore_pitcher_plump", "Spore-Bearing Pitcher-Plump", "ENVIRONMENT & NATURE",
                "Lime-green pitcher plant producing acidic spore nectar.",
                "Overview & Description:\n" +
                "Bulbous acidic pitcher plant that squirts acid fluid on contact, damaging armor durability and inflicting Poison II & Nausea.\n\n" +
                "Crafting & Harvesting:\n" +
                "Right-click with a Glass Bottle to harvest Acidic Spore Nectar.",
                "env_flora", 1, new ItemStack(ModBlocks.SPORE_BEARING_PITCHER_PLUMP.get()),
                370f, 0.0f, a_env + 0.35f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blood_tendril_bramble", "Blood-Tendril Bramble", "ENVIRONMENT & NATURE",
                "Sinister thorn vine cluster inflicting Sanguine Bleeding.",
                "Overview & Description:\n" +
                "Crimson-black thorn vine cluster that ensnares entities with Slowness III, deals 1.0 HP prick damage, and inflicts Sanguine Bleeding.",
                "env_flora", 1, new ItemStack(ModBlocks.BLOOD_TENDRIL_BRAMBLE.get()),
                370f, 0.0f, a_env + 0.45f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_soot_veil_blight_cap", "Soot-Veil Blight-Cap", "ENVIRONMENT & NATURE",
                "Volatile ash mushroom erupting in soot clouds.",
                "Overview & Description:\n" +
                "Glowing violet-purple ash mushroom that explodes into a 3-block soot spore cloud when touched or broken without Shears.",
                "env_flora", 1, new ItemStack(ModBlocks.SOOT_VEIL_BLIGHT_CAP.get()),
                370f, 0.0f, a_env - 0.25f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_magma_grip_tendrils", "Magma-Grip Tendrils", "ENVIRONMENT & NATURE",
                "Fiery-orange magma lichen trapping feet.",
                "Overview & Description:\n" +
                "Fiery magma lichen vines that trap feet with Slowness IV, ignite entities for 5s, and deal thermal fire damage.",
                "env_flora", 1, new ItemStack(ModBlocks.MAGMA_GRIP_TENDRILS.get()),
                370f, 0.0f, a_env - 0.35f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_rubber_tree", "Rubber Tree & Latex Taps", "ENVIRONMENT & NATURE",
                "Hevea Entropica trees and raw latex extractions.",
                "Overview & Description:\n" +
                "A dense hardwood tree featuring dark bark laced with vertical amber resin veins. Tapping the bark extracts milky Raw Rubber.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in forest and jungle biomes, or grown from Rubber Saplings.\n\n" +
                "Crafting Uses:\n" +
                "Raw Rubber is processed into thermal and pressure insulation for high-tier Materia conduits, pneumatic pipes, and gaskets.\n\n" +
                "Special Properties:\n" +
                "Rubber leaves feature a small chance to drop Rubber Saplings and Raw Rubber blobs when harvested.",
                "env_flora", 0, new ItemStack(ModBlocks.RUBBER_LOG.get()),
                370f, 0.0f, a_env - 0.05f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_shimmerpetal", "Shimmerpetal", "ENVIRONMENT & NATURE",
                "Bioluminescent crystalline flowers emitting ambient Materia light and dynamic essence tinting.",
                "Overview & Description:\n" +
                "A radiant 2-part crystalline lotus flower featuring a natural green stem and a glowing blossom head attuned to ambient Materia streams.\n\n" +
                "Origin & Obtaining:\n" +
                "Grows naturally near geothermal crystal geodes and lush forest glades, or harvested with shears.\n\n" +
                "Crafting Uses:\n" +
                "Extracted in Crucibles to produce Weak Viscanite Essence, or used in dye transmutations.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 10 and dynamically tints its crystalline blossom head according to the ambient Materia stream of the surrounding biome (both in the wild and when placed inside a Flower Pot).",
                "env_flora", 0, new ItemStack(ModBlocks.SHIMMERPETAL.get()),
                370f, 0.0f, a_env + 0.05f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_silver_pine", "Silver Pine Wood Set", "ENVIRONMENT & NATURE",
                "Boreal conifers with metallic silver-green needles, Silver Needle Carpets, and pale silver-grey timber.",
                "Overview & Description:\n" +
                "An ancient boreal conifer species featuring fissured silver-ash outer bark, clean unsplit concentric growth rings, and metallic silver-green pine needles that drift gently from overhead boughs.\n\n" +
                "Origin & Obtaining:\n" +
                "Grows naturally across Silver-Pine Taiga and cold alpine ridges. Planting 1x1 Silver Pine Saplings grows a Tall Boreal Silver Pine (13-19 blocks), while planting a 2x2 square grows a towering Cathedral Old-Growth Silver Pine (22-28 blocks).\n\n" +
                "Crafting Uses:\n" +
                "▪ Full 18-Block Wood Set: Crafts pale silver-grey planks, 6-sided bark wood, stripped logs/wood, stairs, slabs, vertical slabs, fences, gates, doors, trapdoors, buttons, pressure plates, chests, and barrels.\n" +
                "▪ Silver Needles & Silver Needle Carpet: Shearing Silver Pine Leaves yields Silver Needles (Sneak + Shears or Silk Touch collects intact leaf blocks), which weave into pure pine-needle Silver Needle Carpets and Silver-Pine Warden Lanterns.",
                "env_flora", 0, new ItemStack(ModBlocks.SILVER_PINE_LOG.get()),
                380f, 0.0f, a_env - 0.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_wood", "Amber-Wood Wood Set", "ENVIRONMENT & NATURE",
                "Resinous trees with glowing amber resin seams and honeyed orange planks.",
                "Overview & Description:\n" +
                "A warm arboreal species featuring dark chestnut bark coated in glowing golden amber resin seams.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Amber Glades and Amber Pine-Vales, or grown from 1x1 and 2x2 Amber Saplings.\n\n" +
                "Crafting Uses:\n" +
                "Crafted into a full 18-block wood suite (planks, wood, stripped logs/wood, stairs, slabs, vertical slabs, fences, gates, doors, trapdoors, buttons, pressure plates, chests, and barrels) plus redstone adhesive recipes.\n\n" +
                "Special Properties:\n" +
                "Logs emit warm glowing golden resin seams and yield Amber Chunks when stripped with an axe.",
                "env_flora", 0, new ItemStack(ModBlocks.AMBER_LOG.get()),
                380f, 0.0f, a_env - 0.05f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_pyre_ash_cedar", "Pyre-Ash Cedar Wood Set", "ENVIRONMENT & NATURE",
                "Volcanic tree species with charred dark spruce bark and glowing cinder-orange interior wood.",
                "Overview & Description:\n" +
                "A volcanic tree species native to basalt deltas and pyre slopes in Entropica. Its charred bark shelters a blazing cinder-orange interior that resists extreme heat.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in basalt deltas and volcanic pyre slopes, or grown from 1x1 and 2x2 Pyre-Ash Cedar Saplings on soil or volcanic stone.\n\n" +
                "Crafting Uses:\n" +
                "Yields a full 18-block fireproof wood suite including planks, timber frames, stairs, slabs, vertical slabs, fences, gates, doors, trapdoors, buttons, pressure plates, chests, and barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.PYRE_ASH_CEDAR_LOG.get()),
                390f, 0.0f, a_env - 0.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_abyssal_spore_cypress", "Abyssal Spore-Cypress Wood Set", "ENVIRONMENT & NATURE",
                "Subterranean fungal-tree species with dark indigo bark lined with bioluminescent cyan spore nodes.",
                "Overview & Description:\n" +
                "A subterranean fungal-tree species thriving in deep abyssal mycelial caverns. Its dark indigo bark is lined with bioluminescent cyan spore gills.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in abyssal mycelial caverns, or grown from 1x1 and 2x2 Abyssal Spore-Cypress Saplings.\n\n" +
                "Crafting Uses:\n" +
                "Yields a full 18-block bioluminescent cyan wood suite including planks, timber frames, stairs, slabs, vertical slabs, fences, gates, doors, trapdoors, buttons, pressure plates, chests, and barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.ABYSSAL_SPORE_CYPRESS_LOG.get()),
                390f, 0.0f, a_env - 0.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_starlight_aether_birch", "Starlight Aether-Birch Wood Set", "ENVIRONMENT & NATURE",
                "Ethereal celestial birch species with shimmering white-gold bark and dark golden-amber growth rings.",
                "Overview & Description:\n" +
                "An ethereal celestial birch species indigenous to high-altitude Veil glades. Its shimmering white-gold bark conducts ambient Materia streams.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Veil glades and starlight ridges, or grown from 1x1 and 2x2 Starlight Aether-Birch Saplings.\n\n" +
                "Crafting Uses:\n" +
                "Yields a full 18-block white-gold wood suite including planks, timber frames, stairs, slabs, vertical slabs, fences, gates, doors, trapdoors, buttons, pressure plates, chests, and barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.STARLIGHT_AETHER_BIRCH_LOG.get()),
                390f, 0.0f, a_env - 0.25f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blood_root_iron_oak", "Blood-Root Iron-Oak Wood Set", "ENVIRONMENT & NATURE",
                "Sinister iron-hard tree species growing in deadlands with crimson-black bark and ironwood heartwood.",
                "Overview & Description:\n" +
                "A sinister, iron-hard tree species growing in deadlands and blood-soaked soils. Its twisted crimson-black bark bleeds thick vital sap and forms ironwood timber frames.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in deadlands and blood-soaked soils, or grown from 1x1 and 2x2 Blood-Root Iron-Oak Saplings.\n\n" +
                "Crafting Uses:\n" +
                "Yields a full 18-block ironwood suite including planks, timber frames, stairs, slabs, vertical slabs, fences, gates, doors, trapdoors, buttons, pressure plates, chests, and barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.BLOOD_ROOT_IRON_OAK_LOG.get()),
                390f, 0.0f, a_env - 0.30f, false
        ));


        ALL_NODES.add(new CodexNode(
                "env_rimebloom", "Frostbite Blossom (Rimebloom)", "ENVIRONMENT & NATURE",
                "Crystalline 3-petaled ice tulip flowers pulsing ambient cold luminescence across glacial shelves and decaying floes.",
                "Overview & Description:\n" +
                "A rare glacial wildflower forming a 3-petaled ice tulip cup with a glowing central crystal core.\n\n" +
                "Origin & Obtaining:\n" +
                "Found growing in Blue-Glacier Shelf crevasses, Crystalline Pack-Ice, and as stunted clusters atop the decaying ice packs of Frost-Bite Floes. Harvest intact with Shears.\n\n" +
                "Crafting Uses:\n" +
                "Harvested without Shears for Rimebloom Petals—used to craft 2x Rimebloom Dye (convertible to Light Blue Dye), brew Potions of Frost Resistance, and extract Glacial Materia in Crucibles.\n\n" +
                "Special Properties:\n" +
                "Thrives directly on Blue Ice, Packed Ice, Ice, Snow Blocks, Rotten Ice, and Blighted Packed Ice; emits Light Level 3 and ambient frost mist particles that slow intruders.",
                "env_flora", 0, new ItemStack(ModBlocks.RIMEBLOOM.get()),
                380f, 0.0f, a_env + 0.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_soul_flame_orchid", "Soul-Flame Orchid", "ENVIRONMENT & NATURE",
                "Bone-white stem with flickering soulfire-blue petals emitting floating soul particles.",
                "Overview & Description:\n" +
                "A rare bioluminescent orchid with a pale bone-white stem and flickering soulfire-blue petals radiating ethereal heat.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Soulfire Basalt-Fjords and Grave-Stone Spires biomes.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Soul-Flame Petals and Soulfire Nectar to craft Soulfire Torches, spectral dyes, and fire/soul resistance potions.\n\n" +
                "Special Properties:\n" +
                "Emits ambient Light Level 9 and continuously spawns floating soulfire flame and soul particles.",
                "env_flora", 0, new ItemStack(ModBlocks.SOUL_FLAME_ORCHID.get()),
                380f, 0.0f, a_env + 0.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_auroral_buttercup", "Auroral Buttercup", "ENVIRONMENT & NATURE",
                "Color-shifting pastel violet/pink cup petals with a glowing radiant gold stamen.",
                "Overview & Description:\n" +
                "A rare tundra wildflower with color-shifting pastel violet and pink cup petals radiating gentle auroral luminescence.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Auroral Tundra, Shimmering Taiga, and Glacial Peaks biomes.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Auroral Petals and Auroral Pollen to craft Auroral Spectral Dye, levitation potions, and technomantic optics.\n\n" +
                "Special Properties:\n" +
                "Emits ambient Light Level 7 and spawns floating color-shifting pastel spectrum sparkles.",
                "env_flora", 0, new ItemStack(ModBlocks.AURORAL_BUTTERCUP.get()),
                380f, 0.0f, a_env + 0.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_stardust_bell", "Stardust Bell", "ENVIRONMENT & NATURE",
                "2-tall celestial luminescent wildflower with drooping star-shaped indigo petals emitting sparkling stardust.",
                "Overview & Description:\n" +
                "A rare 2-tall celestial wildflower with arched branches bearing drooping star-shaped indigo and cobalt bell petals surrounding glowing stardust gold cores.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Astral Ridges, Starfall Valleys, and Luminescent Highlands biomes.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Stardust Bell Petals and Stardust Nectar to craft Shimmering Spectral Dye, levitation potions, and high-tier Materia capacitors.\n\n" +
                "Special Properties:\n" +
                "Emits ambient Light Level 10 and continuously radiates floating celestial blue, gold, and white stardust sparkles from its upper bloom.",
                "env_flora", 0, new ItemStack(ModBlocks.STARDUST_BELL.get()),
                380f, 0.0f, a_env + 0.25f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_fulgurite_swamp_bloom", "Fulgurite Swamp-Bloom", "ENVIRONMENT & NATURE",
                "Electric underwater swamp flower planted strictly on mud, emitting cyan and gold sparks.",
                "Overview & Description:\n" +
                "A rare electric swamp bloom with starburst electric cyan petals surrounding a galvanic fulgurite stamen core.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns submerged underwater on Mud, Clay, or Mangrove Mud in Charge-Mire Swamps and Fulgurite Fens.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Fulgurite Petals and Fulgurite Stigmas to craft Glacial/Cyan Spectral Dyes, lightning resistance potions, and Materia galvanic conductors.\n\n" +
                "Special Properties:\n" +
                "Emits ambient Light Level 8 underwater and continuously radiates crackling electric cyan and gold sparks.",
                "env_flora", 0, new ItemStack(ModBlocks.FULGURITE_SWAMP_BLOOM.get()),
                380f, 0.0f, a_env + 0.30f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_gale_bloom_dandelion", "Gale-Bloom Dandelion", "ENVIRONMENT & NATURE",
                "Wind-infused fluffy dandelion emitting floating white spore puffballs and wind bursts on interaction.",
                "Overview & Description:\n" +
                "A wind-infused fluffy dandelion with serrated basal leaves and a radial white spore puffball head that sways with zephyr currents.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally on dirt, grass, clay, and mud in Gale-Windswept Crags and Zephyr Plains.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Gale Spore Puffs and Gale Popped Spores to craft levitation potions, zephyr catalysts, and wind-infused optics.\n\n" +

                "Special Properties:\n" +
                "Emits ambient Light Level 4 and continually releases floating white wind spores. Right-clicking triggers a wind burst sound and spore dispersal.",
                "env_flora", 0, new ItemStack(ModBlocks.GALE_BLOOM_DANDELION.get()),
                380f, 0.0f, a_env + 0.35f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cryo_static_shrub", "Cryo-Static Shrub", "ENVIRONMENT & NATURE",
                "Low charcoal-wood polar shrub covered in glowing cyan static-ice needles that shear for Charged Static Needles.",
                "Overview & Description:\n" +
                "A low, gnarled shrub of charcoal-black wood bristling with fine needles of glowing cyan static ice that crackle across wind-swept polar plains.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally on Snow, Packed Ice, Blue Ice, Fulgurite Ice, and copper-rich stone in Static Ice-Plains, and spreads onto nearby snow/ice when lightning strikes within 6 blocks.\n\n" +
                "Crafting Uses:\n" +
                "Sheared for 1-2 Charged Static Needles to build adjustable-delay Biomass Capacitors, or harvested for Cryo-Static Twigs and Leaves for Cryo-Static Spectral Dye.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 5 and static sparkles. Stepping inside inflicts chill, Slowness I, and a light 0.5-heart shock (unless grounded) while charging your next melee swing for +2 bonus lightning damage; breaking without Shears or Silk Touch discharges for 2 hearts of shock.",
                "env_flora", 0, new ItemStack(ModBlocks.CRYO_STATIC_SHRUB.get()),
                380f, 0.0f, a_env + 0.40f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_vitreous_cactus", "Vitreous Cactus", "ENVIRONMENT & NATURE",
                "A crystal-glass desert cactus with large cyan glass needles and puncture bleeding mechanics.",
                "Overview & Description:\n" +
                "A specialized desert succulent featuring a deep green ribbed body armed with prominent light cyan glass needles.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally on sand, red sand, terracotta, and desert gravel in Glass-Dune Wastes.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Vitreous Needles and Vitreous Cactus Flesh to craft Vitreous Spectral Dye, glass optic lenses, and Bleeding potion brews.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 6 and electric light cyan glass sparkles. Grows up to 5 blocks tall over time even next to solid blocks. Creatures brushing against it suffer puncture damage and 4 seconds of Bleeding.",


                "env_flora", 0, new ItemStack(ModBlocks.VITREOUS_CACTUS.get()),
                420f, 0.0f, a_env + 0.44f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_barrow_moss", "Barrow Moss", "ENVIRONMENT & NATURE",
                "Ancient glowing tomb moss carpet with Bone Meal spreading and Necrotic Immunity debuff cleansing.",
                "Overview & Description:\n" +
                "An ancient glowing rune moss block and carpet layer that thrives in dark barrows, catacombs, and ancient stone vaults.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally on stone, deepslate, cobblestone, and barrow rune-stones in Barrow Mounds.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Barrow Moss Fiber to craft Barrow Spectral Dye, Barrow Moss Carpets, and Necrotic Cleansing brews.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 7 and tomb emerald spores. Grants undead mobs Strength I & Speed I for 6s. Cleanses Wither, Poison, Weakness on living entities (1 damage trade-off) + 15s regen cooldown.",


                "env_flora", 0, new ItemStack(ModBlocks.BARROW_MOSS.get()),
                460f, 0.0f, a_env + 0.48f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_abyssal_weeproot", "Abyssal Weeproot", "ENVIRONMENT & NATURE",
                "Deep void hanging vine & climbable ladder with downward growth, Slow Falling void tether, and right-click harvesting.",
                "Overview & Description:\n" +
                "A deep void hanging root vine that grows downward from ceiling stone in subterranean chasms and void trenches.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally hanging from ceiling stone in Abyssal Trench biomes and deep void caverns.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Abyssal Tendrils to craft Abyssal Spectral Dye, Void Tether ropes, and Slow Falling brews.\n\n" +
                "Special Properties:\n" +
                "Functions as a vertical climbable vine. Emits Light Level 5 and dark cyan droplet particles. Grants Slow Falling to travelers climbing or falling through it and grows downward up to 26 blocks.",
                "env_flora", 0, new ItemStack(ModBlocks.ABYSSAL_WEEPROOT.get()),
                500f, 0.0f, a_env + 0.52f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blood_root_succulent", "Blood-Root Succulent", "ENVIRONMENT & NATURE",
                "Crimson desert succulent with red sand/terracotta placement, life-drain damage, undead regeneration, and pulp harvesting.",
                "Overview & Description:\n" +
                "A deep crimson desert succulent that thrives on arid red sand, terracotta, and crimson nylium in Sanguine Canyons.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Sanguine Canyons, Red Deserts, and Nether Crimson Forests.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Blood-Root Pulp to craft Sanguine Spectral Dye, Vampiric Elixirs, and Life-Drain catalysts.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 6 and bioluminescent crimson life sparkles. Inflicts 1 life-drain damage on living non-undead entities while nourishing undead mobs with Regeneration.",
                "env_flora", 0, new ItemStack(ModBlocks.BLOOD_ROOT_SUCCULENT.get()),
                540f, 0.0f, a_env + 0.56f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_vitae_orchid", "Vitae Orchid", "ENVIRONMENT & NATURE",
                "Tall, 2-block gold-veined white orchid providing Health Regeneration aura.",
                "Overview & Description:\n" +
                "A majestic 2-tall flower featuring a silky white blossom head with royal purple lips and radiant gold veining.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Vitality Meadows and Sunlit Glades.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Vitae Petals, Vitae Nectar, and Golden Vitae Amber Spectral Dye.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 8 and golden vitality sparkles. Grants Regeneration I to living non-undead entities.",
                "env_flora", 0, new ItemStack(ModBlocks.VITAE_ORCHID.get()),
                580f, 0.0f, a_env + 0.60f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spore_burst_puffball", "Spore-Burst Puffball", "ENVIRONMENT & NATURE",
                "Bulbous warty yellow-green fungus releasing Nausea I & Poison I spore clouds.",
                "Overview & Description:\n" +
                "A round cream puffball mushroom sitting on soil, covered in bioluminescent green cracks and a top spore pore.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Swamps, Mycelium Fields, and Peat Bogs.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Spore Puffs to craft toxic brewing reagents and spore catalysts.\n\n" +
                "Special Properties:\n" +
                "Explodes on step, right-click, or break, releasing a 6-second Nausea I & Poison I spore cloud.",
                "env_flora", 0, new ItemStack(ModBlocks.SPORE_BURST_PUFFBALL.get()),
                620f, 0.0f, a_env + 0.64f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_fulgurite_reed", "Fulgurite Reed", "ENVIRONMENT & NATURE",
                "Glassy copper-banded straight reed crackling with atmospheric electricity and Speed I aura.",
                "Overview & Description:\n" +
                "A straight vertical glassy reed banded in metallic copper rings, conducting electric currents along riverbanks.\n\n" +
                "Origin & Obtaining:\n" +
                "Grows naturally on riverbanks, glass sand, and mud in Fulgurite Swamps.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Fulgurite Stalks to craft electric catalysts and Speed potion brews.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 6 and electric cyan lightning sparks. Contact grants Speed I. Bonemealing at max height (3 blocks) overcharges the reed, shocking all entities within 4 blocks with 3s Paralyzed.",
                "env_flora", 0, new ItemStack(ModBlocks.FULGURITE_REED.get()),
                660f, 0.0f, a_env + 0.68f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_gale_thistle", "Gale-Thistle Bush", "ENVIRONMENT & NATURE",
                "Dense metallic silver spiky bush inflicting prick damage and emitting swirling wind particles.",
                "Overview & Description:\n" +
                "A spiky metallic silver bush with central golden seed heads that sways violently in high winds.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally on rocky cliffs and windswept plateaus.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Gale Seeds to craft wind catalysts and seed projectiles.\n\n" +
                "Special Properties:\n" +
                "Emits swirling wind particles and inflicts prick damage on collision.",
                "env_flora", 0, new ItemStack(ModBlocks.GALE_THISTLE.get()),
                700f, 0.0f, a_env + 0.72f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mist_veil_marshmallow", "Mist-Veil Marshmallow", "ENVIRONMENT & NATURE",
                "Soft bouncy marshmallow pods on water-floating teal leaves cleansing debuffs and restoring hunger.",
                "Overview & Description:\n" +
                "Fluffy white marshmallow pods growing on wide teal leaves that float on water, mud, and clay.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally floating on water, mud, and clay in Mist-Veil Marshes.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Mist-Veil Marshmallow Pods which restore hunger and cleanse status debuffs.\n\n" +
                "Special Properties:\n" +
                "Acts as a soft bouncy pad resetting fall distance.",
                "env_flora", 0, new ItemStack(ModBlocks.MIST_VEIL_MARSHMALLOW.get()),
                740f, 0.0f, a_env + 0.76f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aegis_spire_orchid", "Aegis-Spire Orchid", "ENVIRONMENT & NATURE",
                "Crystalline azure-and-silver orchid blooming on Crystalline Pack-Ice snowfields and granting a 4-block Resistance I aura.",
                "Overview & Description:\n" +
                "A crystalline orchid featuring layered azure petals with metallic silver rims, occurring in both standard and 2-block tall spires.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally across snowfields and ice in Crystalline Pack-Ice, as well as Shaded Ridge basalt/quartz grottoes, Crystal Crags, and Metallic Mountain Peaks.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Aegis-Spire Petals used to craft lifesaving Aegis Shielding Charms, brew Potions of Iron Skin, feed Eclipse Crag-Ibexes, and extract Aegis Materia.\n\n" +
                "Special Properties:\n" +
                "Thrives directly on Snow Blocks, Packed Ice, Blue Ice, Glimmer-Ice, Basalt, Basalt Columns, Chiseled Eclipse Basalt, Cobbled Deepslate, Aegis Quartz, Void Quartz Blocks, and Budding Void Quartz; emits Light Level 7 and grants a passive 4-block Resistance I aura to players and friendly creatures.",
                "env_flora", 0, new ItemStack(ModBlocks.AEGIS_SPIRE_ORCHID.get()),
                780f, 0.0f, a_env + 0.80f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_pyre_sprout", "Pyre-Sprout", "ENVIRONMENT & NATURE",
                "Glowing ember sprout with flickering fire petals; yields Pyre Nectar (Fire Resistance I).",
                "Overview & Description:\n" +
                "A fiery sprout growing on charred volcanic soil, basalt, and ash, flickering with orange sparks.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Basalt Deltas, Volcanic Ash, and Nether Rack.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Pyre Sprout Seeds & Ember Pulp; right-clicking with a Glass Bottle yields Pyre Nectar Potion.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 10 and fire sparks.",
                "env_flora", 0, new ItemStack(ModBlocks.PYRE_SPROUT.get()),
                820f, 0.0f, a_env + 0.84f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aura_drift_sedge", "Aura-Drift Sedge", "ENVIRONMENT & NATURE",
                "Luminescent pink-gold grass blades granting Jump Boost I & Speed I on contact.",
                "Overview & Description:\n" +
                "Tall glowing grass blades shimmering with pink and gold aura drift particles.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Radiant High Meadows and Ether Cliffs.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Aura-Drift Fiber used in Materia weaving and speed charms.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 8; entity contact grants Jump Boost I & Speed I.",
                "env_flora", 0, new ItemStack(ModBlocks.AURA_DRIFT_SEDGE.get()),
                860f, 0.0f, a_env + 0.88f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_spectral_lantern_flower", "Spectral Lantern-Flower", "ENVIRONMENT & NATURE",
                "Bell-shaped cyan soulfire lantern flower emitting Light Level 12 and repelling undead entities.",
                "Overview & Description:\n" +
                "A translucent bell-shaped lantern flower glowing with cyan soulfire inside.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Soul Sand Valleys and Whispering Ruins.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Spectral Lantern Pods used in soul protection brews.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 12; inflicts Slowness & Weakness on undead entities within 6 blocks.",
                "env_flora", 0, new ItemStack(ModBlocks.SPECTRAL_LANTERN_FLOWER.get()),
                900f, 0.0f, a_env + 0.92f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cinder_spore_mushroom", "Cinder-Spore Mushroom", "ENVIRONMENT & NATURE",
                "Log/wall-attached emerald fungal bracket releasing protective ash-spore clouds.",
                "Overview & Description:\n" +
                "A layered emerald fungal bracket mushroom with bioluminescent spore gills underneath.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally attached to log sides in Nether Warped Forests.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Cinder-Spore Caps used in fire-retardant brewing.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 6 and green spore particles.",
                "env_flora", 0, new ItemStack(ModBlocks.CINDER_SPORE_MUSHROOM.get()),
                940f, 0.0f, a_env + 0.96f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cinder_grip_lichen", "Cinder-Grip Lichen", "ENVIRONMENT & NATURE",
                "Volcanic ember-veined crust lichen providing speed boosts and thermal embers.",
                "Overview & Description:\n" +
                "A multi-directional crust lichen pulsing with volcanic orange ember veins.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally across basalt deltas, netherrack, and blackstone.\n\n" +
                "Crafting Uses:\n" +
                "Sheared for Cinder Lichen Flakes used in speed & fire resistance brews.\n\n" +
                "Special Properties:\n" +
                "Grants Speed I for 3s; burns bare feet for 0.5 fire damage.",
                "env_flora", 0, new ItemStack(ModItems.CINDER_GRIP_LICHEN_ITEM.get()),
                980f, 0.0f, a_env + 1.00f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_soot_shroud_fungi", "Soot-Shroud Fungi", "ENVIRONMENT & NATURE",
                "Jet-black parasol mushroom with glowing sulfur spots and ash cloud spores.",
                "Overview & Description:\n" +
                "A dark violet-grey parasol mushroom with glowing sulfur-yellow spots and ember gills.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally on netherrack, soul soil, and basalt.\n\n" +
                "Crafting Uses:\n" +
                "Sheared for Soot-Shroud Caps used as gunpowder substitute and brewing.\n\n" +
                "Special Properties:\n" +
                "Releases sulfuric ash clouds inflicting Nausea I and Blindness I.",
                "env_flora", 0, new ItemStack(ModBlocks.SOOT_SHROUD_FUNGI.get()),
                1020f, 0.0f, a_env + 1.04f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_pyrocyst_algae", "Pyrocyst Algae", "ENVIRONMENT & NATURE",
                "Fire-proof thermal carpet algae filled with bioluminescent fluid vesicles.",
                "Overview & Description:\n" +
                "A bioluminescent crimson thermal algae carpet studded with glowing fluid bladders.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns on magma blocks and nether stone near lava lakes.\n\n" +
                "Crafting Uses:\n" +
                "Right-click harvested for Pyrocyst Vesicles (5-min regrowth cooldown).\n\n" +
                "Special Properties:\n" +
                "100% fire-proof; extinguishes burning players & grants Fire Resistance I for 10s.",
                "env_flora", 0, new ItemStack(ModBlocks.PYROCYST_ALGAE.get()),
                1060f, 0.0f, a_env + 1.08f, false
        ));

        // 9 Fungal Shelf-Caps Nodes
        ALL_NODES.add(new CodexNode(
                "env_barrow_fungal_shelf_cap", "Barrow Fungal Shelf-Cap", "ENVIRONMENT & NATURE",
                "Tomb Emerald bracket mushroom extending from wall faces. Grants Resistance I on contact.",
                "Overview:\nTomb Emerald bracket shelf mushroom attached to wall faces.\n\nProperties:\nGrants Resistance I for 4s on contact. Sheared for Barrow Fungal Caps.",
                "env_flora", 0, new ItemStack(ModBlocks.BARROW_FUNGAL_SHELF_CAP.get()), 1080f, 0.0f, a_env + 1.12f, false
        ));
        ALL_NODES.add(new CodexNode(
                "env_spore_fungal_shelf_cap", "Spore Fungal Shelf-Cap", "ENVIRONMENT & NATURE",
                "Overgrowth spore-green shelf cap sprinkled with gold spore dust. Grants Regeneration I on contact.",
                "Overview:\nLush overgrowth spore-green bracket shelf mushroom.\n\nProperties:\nGrants Regeneration I for 4s on contact. Sheared for Spore Fungal Caps.",
                "env_flora", 0, new ItemStack(ModBlocks.SPORE_FUNGAL_SHELF_CAP.get()), 1100f, 0.0f, a_env + 1.16f, false
        ));
        ALL_NODES.add(new CodexNode(
                "env_blight_fungal_shelf_cap", "Blight Fungal Shelf-Cap", "ENVIRONMENT & NATURE",
                "Necrotic grey-green shelf cap with toxic green vein networks. Inflicts Nausea & Poison on contact.",
                "Overview:\nNecrotic grey-green bracket mushroom laced with toxic green veins.\n\nProperties:\nInflicts Nausea & Poison on contact. Sheared for Blight Fungal Caps.",
                "env_flora", 0, new ItemStack(ModBlocks.BLIGHT_FUNGAL_SHELF_CAP.get()), 1120f, 0.0f, a_env + 1.20f, false
        ));
        ALL_NODES.add(new CodexNode(
                "env_frost_fungal_shelf_cap", "Frost Fungal Shelf-Cap", "ENVIRONMENT & NATURE",
                "Glacial ice-blue bracket shelf emitting frost mist. Inflicts Slowness I on contact.",
                "Overview:\nGlacial ice-blue bracket shelf mushroom.\n\nProperties:\nInflicts Slowness I for 4s on contact. Sheared for Frost Fungal Caps.",
                "env_flora", 0, new ItemStack(ModBlocks.FROST_FUNGAL_SHELF_CAP.get()), 1140f, 0.0f, a_env + 1.24f, false
        ));
        ALL_NODES.add(new CodexNode(
                "env_cinder_fungal_shelf_cap", "Cinder Fungal Shelf-Cap", "ENVIRONMENT & NATURE",
                "Volcanic ember-orange bracket shelf. Extinguishes fire and grants Fire Resistance I on contact.",
                "Overview:\nVolcanic ember-orange bracket shelf mushroom.\n\nProperties:\nExtinguishes fire & grants Fire Resistance I for 6s. Sheared for Cinder Fungal Caps.",
                "env_flora", 0, new ItemStack(ModBlocks.CINDER_FUNGAL_SHELF_CAP.get()), 1160f, 0.0f, a_env + 1.28f, false
        ));
        ALL_NODES.add(new CodexNode(
                "env_astral_fungal_shelf_cap", "Astral Fungal Shelf-Cap", "ENVIRONMENT & NATURE",
                "Stardust indigo bracket shelf. Grants Jump Boost II on contact.",
                "Overview:\nStardust indigo-violet bracket shelf mushroom.\n\nProperties:\nGrants Jump Boost II for 4s on contact. Sheared for Astral Fungal Caps.",
                "env_flora", 0, new ItemStack(ModBlocks.ASTRAL_FUNGAL_SHELF_CAP.get()), 1180f, 0.0f, a_env + 1.32f, false
        ));
        ALL_NODES.add(new CodexNode(
                "env_dawn_fungal_shelf_cap", "Dawn Fungal Shelf-Cap", "ENVIRONMENT & NATURE",
                "Sunburst gold bracket shelf emitting Light Level 12. Cleanses debuffs on contact.",
                "Overview:\nSunburst gold bracket shelf mushroom emitting Light Level 12.\n\nProperties:\nCleanses debuffs & grants Glowing for 6s on contact. Sheared for Dawn Fungal Caps.",
                "env_flora", 0, new ItemStack(ModBlocks.DAWN_FUNGAL_SHELF_CAP.get()), 1200f, 0.0f, a_env + 1.36f, false
        ));
        ALL_NODES.add(new CodexNode(
                "env_sanguine_fungal_shelf_cap", "Sanguine Fungal Shelf-Cap", "ENVIRONMENT & NATURE",
                "Crimson blood bracket shelf. Drains 0.5 heart on contact but grants Strength I.",
                "Overview:\nDeep crimson red velvety bracket shelf mushroom.\n\nProperties:\nDrains 0.5 heart on contact but grants Strength I for 4s. Sheared for Sanguine Fungal Caps.",
                "env_flora", 0, new ItemStack(ModBlocks.SANGUINE_FUNGAL_SHELF_CAP.get()), 1220f, 0.0f, a_env + 1.40f, false
        ));
        ALL_NODES.add(new CodexNode(
                "env_static_fungal_shelf_cap", "Static Fungal Shelf-Cap", "ENVIRONMENT & NATURE",
                "Electric cyan bracket shelf emitting sparks. Delivers a 0.5 lightning zap and grants Speed II.",
                "Overview:\nElectric cyan bracket shelf mushroom emitting sparks.\n\nProperties:\nDelivers a 0.5 lightning zap & grants Speed II for 3s. Sheared for Static Fungal Caps.",
                "env_flora", 0, new ItemStack(ModBlocks.STATIC_FUNGAL_SHELF_CAP.get()), 1240f, 0.0f, a_env + 1.44f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_pine", "Amber-Resin Pine Wood Set", "ENVIRONMENT & NATURE",
                "Resinous highland and vale conifers with dark russet-umber bark, cognac-amber timber, and twin-crowned old-growth trees.",
                "Overview & Description:\n" +
                "Amber-Resin Pines are hardy resin-rich conifers bridging sheltered mountain valleys and warm sunlit glades. Their dark russet-umber bark hides deep cognac-amber heartwood, while dark evergreen needle boughs bud with warm amber resin.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Tall Tapered Ponderosa Spire (14-20 blocks) with an exposed lower trunk and neat conical needle tiers.\n" +
                "▪ Old-Growth Square (2x2): Grows a Full Twin-Crown Vale Pine (18-24 blocks) whose thick base splits high into two twin spire canopies.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts cognac-amber Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.AMBER_PINE_LOG.get()), 1260f, 0.0f, a_env + 1.48f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_barrow_pine", "Barrow Black-Pine Wood Set", "ENVIRONMENT & NATURE",
                "Solemn cold-heath and barrow-ridge conifers with charred-slate bark, deep ink-charcoal timber, and weeping spruce boughs.",
                "Overview & Description:\n" +
                "Barrow Black-Pines stand watch across windswept barrow ridges, shaded crags, and shadowed heaths. Their near-black slate bark yields dramatic deep ink-charcoal heartwood planks beneath midnight-spruce boughs.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Narrow Sentinel Spire-Pine (16-22 blocks) with candle-like needle tiers hugging the dark trunk.\n" +
                "▪ Old-Growth Square (2x2): Grows a Drooping Weeping-Bough Pine (19-25 blocks) with flared dark buttresses and heavy downward-swept needle skirts.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts ink-charcoal Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.BARROW_PINE_LOG.get()), 1280f, 0.0f, a_env + 1.52f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_bristlecone_pine", "Bristlecone Crag-Pine Wood Set", "ENVIRONMENT & NATURE",
                "Ancient wind-sculpted scree and canyon bristlecones with sun-bleached driftwood bark, warm buckskin-tan timber, and banner boughs.",
                "Overview & Description:\n" +
                "Bristlecone Crag-Pines cling stubbornly to dry scree ridges, dust-scoured peaks, and red-sand canyons for millennia. Their sun-bleached grey-tan bark shelters knotty warm buckskin-tan heartwood beneath dusty sage-green needle pads.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Windswept Banner-Bough Pine (10-14 blocks) whose leaning trunk streams horizontal sage-green needle boughs downwind.\n" +
                "▪ Old-Growth Square (2x2): Grows a Great Banner-Bough Bristlecone (14-18 blocks) with a thick anchored trunk and wide leeward foliage shelves.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts buckskin-tan Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.BRISTLECONE_PINE_LOG.get()), 1300f, 0.0f, a_env + 1.56f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_astral_pine", "Astral Star-Pine Wood Set", "ENVIRONMENT & NATURE",
                "Subalpine celestial conifers with deep midnight-indigo bark, dusk-periwinkle timber, and star-dusted pine boughs.",
                "Overview & Description:\n" +
                "Astral Star-Pines thrive in high starlit valleys, aura-swept ridges, and celestial groves. Their deep midnight-indigo bark encloses smooth dusk-periwinkle heartwood beneath softly glowing star-dusted needle boughs (Light Level 2).\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows an Upswept Crown-Chandelier Pine (15-20 blocks) whose straight lower trunk branches high into upward-curving candelabra boughs.\n" +
                "▪ Old-Growth Square (2x2): Grows a Cathedral Cluster Trio-Fir (20-25 blocks) rising as a central star-fir spire flanked closely by two companion side-spires.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts dusk-periwinkle Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.ASTRAL_PINE_LOG.get()), 1320f, 0.0f, a_env + 1.60f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_sanguine_pine", "Sanguine Red-Pine Wood Set", "ENVIRONMENT & NATURE",
                "Crag-clinging highland conifers with dark hematite-slate bark, deep wine-garnet heartwood, and crimson pine pads.",
                "Overview & Description:\n" +
                "Sanguine Red-Pines root deep into iron-rich blood-stone ridges, crimson orchards, and sanguine highlands. Their dark hematite-slate bark fissures with subtle rust-iron veins around dense wine-garnet heartwood and layered crimson-maroon needle pads.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Craggy Blood-Ridge Pine (11-15 blocks) with a curved highland trunk, exposed lower timber, and asymmetric flat foliage pads.\n" +
                "▪ Old-Growth Square (2x2): Grows a Great Craggy Blood-Ridge Pine (15-20 blocks) with heavy root anchors and broad tiered crimson bough shelves.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts deep garnet Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.SANGUINE_PINE_LOG.get()), 1340f, 0.0f, a_env + 1.64f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_astral_wood", "Astral Wood Set (Nebula Dome-Willow)", "ENVIRONMENT & NATURE",
                "Star-sap indigo bark, frosted periwinkle translucent heartwood (Light 4), and silver-blue weeping dome canopies.",
                "Overview & Description:\n" +
                "Native to the Astral Grove, Nebula Weeping Dome-Willows grow dark twilight-indigo bark laced with glowing semi-translucent star-sap fissures around a frosted periwinkle heartwood core and wide weeping domes of translucent silver-blue leaves (Light 4).\n\n" +
                "Full 18-Block Wood Set & Stripping:\n" +
                "▪ Stripping Logs or Wood with an Axe reveals glowing frosted Stripped Astral Wood (Light 4) and sheds Astral Willow Fibre, with seamless internal face culling across stacked translucent logs.\n" +
                "▪ Crafts Astral Wood Planks, Stairs, recraftable Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.ASTRAL_WOOD_LOG.get()), 1415f, 0.0f, a_env + 1.65f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_constellation_wood", "Constellation Wood Set (Helix-Core Tree)", "ENVIRONMENT & NATURE",
                "Moss-cradled helix bark spiraled around a glowing translucent seafoam heartwood core (Light 6) and cloud-tier canopies.",
                "Overview & Description:\n" +
                "Helix-Core Constellation Trees twine mossy dark walnut-slate bark in a double helix around an exposed central column of translucent seafoam-cyan Stripped Constellation Wood (Light 6), crowned by three floating cloud-tier discs of translucent seafoam leaves (Light 4) and fallen 5x5 hollow nurse logs.\n\n" +
                "Full 18-Block Wood Set & Stripping:\n" +
                "▪ Stripping Logs or Wood with an Axe reveals luminous seafoam Stripped Constellation Wood (Light 6) and sheds Astral Willow Fibre.\n" +
                "▪ Crafts Constellation Wood Planks, Stairs, recraftable Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.CONSTELLATION_WOOD_LOG.get()), 1415f, 0.0f, a_env + 1.69f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_verdant_parasol", "Verdant Canopy-Parasol Mushroom", "ENVIRONMENT & NATURE",
                "Towering woodland giant mushrooms with pale sage-chitin stalks, spotted viridian caps, and glowing seafoam-mint gills.",
                "Overview & Description:\n" +
                "Verdant Canopy-Parasols tower above mossy meadows, spore orchards, and spore-wood alpine slopes. Their pale sage-chitin stalks support cushioned, celadon-spotted viridian mushroom caps lined underneath with softly glowing seafoam-mint gills (Light Level 10).\n\n" +
                "Mushroom Growth & Silhouettes:\n" +
                "▪ Single Mushroom (1x1): Grows a 3-Tier Pagoda Parasol (13-17 blocks) with three stacked viridian umbrella decks and glowing gills beneath each rim.\n" +
                "▪ Old-Growth Square (2x2): Grows a Grand Woodland Umbrella (14-18 blocks) on a thick 2x2 fluted stalk crowned by a wide domed canopy.\n\n" +
                "Fungal Block Suite:\n" +
                "▪ Includes Stems, 6-sided Hyphae, fall-cushioning Cap Blocks, spongy inner Pore Blocks, glowing Gill Blocks, and plantable Mushrooms.",
                "env_flora", 0, new ItemStack(ModBlocks.VERDANT_PARASOL_CAP_BLOCK.get()), 1360f, 0.0f, a_env + 1.68f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_abyssal_lantern_cap", "Abyssal Lantern-Cap Mushroom", "ENVIRONMENT & NATURE",
                "Bioluminescent bayou and chasm giant mushrooms with obsidian-chitin stalks, slate-violet bell caps, and phosphor sea-green gills.",
                "Overview & Description:\n" +
                "Abyssal Lantern-Caps illuminate dark spore bayous, cold abyssal chasms, and deep trenches. Their fluted obsidian-chitin stalks lift twilight slate-violet bell caps (Light Level 4) speckled with sea-green bioluminescence and hung underneath with bright phosphor sea-green lantern gills (Light Level 13).\n\n" +
                "Mushroom Growth & Silhouettes:\n" +
                "▪ Single Mushroom (1x1): Grows a Deep Bell-Lantern (12-16 blocks) crowned by a rounded bell cap with glowing gill droplets peeking beneath the rim.\n" +
                "▪ Old-Growth Square (2x2): Grows a Grand Medusa-Dome (14-19 blocks) on a thick 2x2 fluted trunk with scalloped overhanging lobes.\n\n" +
                "Fungal Block Suite:\n" +
                "▪ Includes Fluted Stems, 6-sided Hyphae, fall-cushioning Bell-Cap Blocks, Jelly Pore Blocks, bright Lantern-Gill Blocks, and plantable Mushrooms.",
                "env_flora", 0, new ItemStack(ModBlocks.ABYSSAL_LANTERN_CAP_BLOCK.get()), 1380f, 0.0f, a_env + 1.72f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_ochre_bolete", "Ochre Dune-Bolete Mushroom", "ENVIRONMENT & NATURE",
                "Sun-baked desert and badlands giant boletes with clay-buff woody stalks, cracked golden-ochre caps, and olive-gold sponge tubes.",
                "Overview & Description:\n" +
                "Ochre Dune-Boletes weather scorching spore dunes, blighted sludge flats, and volcanic badlands. Their dense clay-buff woody stalks support plump, sun-cracked golden-ochre cushion caps lined underneath with olive-gold honeycomb sponge tubes (Light Level 5).\n\n" +
                "Mushroom Growth & Silhouettes:\n" +
                "▪ Single Mushroom (1x1): Grows a Wind-Carved Badlands Bolete (10-13 blocks) with stepped side shelf-cushions and a domed top cap.\n" +
                "▪ Old-Growth Square (2x2): Grows a Great Badlands Bolete (13-17 blocks) with heavy buttressed roots, wide side shelves, and a thick desert cushion crown.\n\n" +
                "Fungal Block Suite:\n" +
                "▪ Includes Woody Stems, 6-sided Hyphae, fall-cushioning Cap Blocks, firm Flesh Blocks, Honeycomb Sponge-Tube Blocks, and plantable Mushrooms.",
                "env_flora", 0, new ItemStack(ModBlocks.OCHRE_BOLETE_CAP_BLOCK.get()), 1400f, 0.0f, a_env + 1.76f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aureate_pear", "Aureate Blossom-Pear Wood Set", "ENVIRONMENT & NATURE",
                "Sunlit orchard and meadow flowering pear trees with toasted cinnamon bark, honey-butter planks, and nectar-gold blossom clouds.",
                "Overview & Description:\n" +
                "Aureate Blossom-Pears brighten radiant fields, aegis meadows, aegis orchards, and shimmering glades. Their smooth toasted-cinnamon lenticel bark encloses warm honey-butter pearwood beneath softly glowing clouds of sunlit nectar-gold blossoms (Light Level 2).\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Tiered Glade Arch-Pear (9-12 blocks) whose full-timber trunk splits cleanly into three sweeping bough arches crowned by airy blossom clouds.\n" +
                "▪ Old-Growth Square (2x2): Grows a Great Glade Arch-Pear (13-16 blocks) with buttressed base timber and four broad tiered clouds of golden blooms.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts honey-butter Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.AUREATE_PEAR_LOG.get()), 1420f, 0.0f, a_env + 1.80f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blight_thorn", "Blight-Thorn Hawthorn Wood Set", "ENVIRONMENT & NATURE",
                "Gnarled orchard and mire hawthorn trees with peat-umber bark, weathered khaki-hazel planks, and lichen-dusted olive leaves.",
                "Overview & Description:\n" +
                "Blight-Thorn Hawthorns twist across blighted orchards, sludge mires, and scrubby blighted dunes. Their gnarled peat-umber bark shelters knotty weathered khaki-hazel timber beneath flat-topped clouds of lichen-dusted olive hawthorn leaves.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows an Ancient Mire-Thorn Hawthorn (7-10 blocks) propped on arched root legs with crooked outward limbs.\n" +
                "▪ Old-Growth Square (2x2): Grows a Great Mire-Thorn Hawthorn (10-14 blocks) with sprawling root arches and wide flat-topped foliage pads.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts khaki-hazel Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.BLIGHT_THORN_LOG.get()), 1440f, 0.0f, a_env + 1.84f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_sepulcher_yew", "Sepulcher Weeping-Yew Wood Set", "ENVIRONMENT & NATURE",
                "Solemn churchyard and bayou yew trees with sun-bleached bone bark, warm antique-ivory planks, and trailing ruby-berry yew leaves.",
                "Overview & Description:\n" +
                "Sepulcher Weeping-Yews stand watch over barrow heaths, grave-moss bayous, tomb dunes, and grave-stone spires. Their fluted sun-bleached tomb-bone bark encloses warm antique-ivory heartwood beneath trailing curtains of dark yew leaves dotted with ruby yew berries.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Vaulted Cloister Twin-Yew (10-13 blocks) whose split bone-bark stems curve apart beneath one unified weeping canopy.\n" +
                "▪ Old-Growth Square (2x2): Grows an Ancient Churchyard Weeping-Yew (13-17 blocks) on a thick fluted 2x2 trunk draped in long hanging yew curtains.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts antique-ivory Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.SEPULCHER_YEW_LOG.get()), 1460f, 0.0f, a_env + 1.88f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_auroral_maple", "Auroral Prism-Maple Wood Set", "ENVIRONMENT & NATURE",
                "Graceful aurora-grove maple trees with pearlescent silver bark, soft blush-rosewood planks, and seafoam-and-coral maple crowns.",
                "Overview & Description:\n" +
                "Auroral Prism-Maples shimmer across auroral groves, shimmering glades, and aurora mangroves. Their smooth pearlescent silver-maple bark encloses soft blush-rosewood timber beneath flame-shaped crowns of seafoam-teal and warm coral maple leaves (Light Level 2).\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Flame Sugar-Maple (11-14 blocks) with stepped silver root flares and a sculpted oval aurora crown.\n" +
                "▪ Old-Growth Square (2x2): Grows a Grand Flame Sugar-Maple (15-19 blocks) rising on a stately 2x2 silver-maple trunk into a towering seafoam-coral canopy.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts blush-rosewood Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.AURORAL_MAPLE_LOG.get()), 1480f, 0.0f, a_env + 1.92f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_eclipse_ebony", "Eclipse Ebony Wood Set", "ENVIRONMENT & NATURE",
                "Regal shadowed-woods ebony trees with velvet-obsidian bark, sleek dark-espresso planks, and deep mulberry-plum canopies.",
                "Overview & Description:\n" +
                "Eclipse Ebonies rise across shadowed woods, eclipsed mangroves, eclipsed dunes, and eclipsed spires. Their dense velvet-obsidian bark encloses sleek dark-espresso hardwood beneath broad crowns of glossy deep mulberry-plum leaves.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Stately Forest Eclipse Ebony (12-15 blocks) with a straight ebony bole, full-timber upper bough collar, and dense oval hardwood crown.\n" +
                "▪ Old-Growth Square (2x2): Grows a Regal Umbrella Eclipse Ebony (13-17 blocks) on a buttressed 2x2 trunk supporting a wide stepped umbrella canopy.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts sleek dark-espresso Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.ECLIPSE_EBONY_LOG.get()), 1500f, 0.0f, a_env + 1.96f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_zephyr_ash", "Zephyr Whisper-Ash Wood Set", "ENVIRONMENT & NATURE",
                "Breezy grove and steppe ash trees with pale lichen-ash bark, warm blonde-ash planks, and sunlit meadow-green canopies.",
                "Overview & Description:\n" +
                "Zephyr Whisper-Ashes sway across whispering groves, windswept canopies, static steppes, and storm-swept plains. Their pale lichen-ash bark encloses warm creamy blonde-ash hardwood beneath wind-streaming clouds of sunlit meadow-green compound leaves.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Wind-Streaming Whisper-Ash (10-13 blocks) whose stepped full-timber trunk leans into the breeze beneath a trailing sunlit canopy.\n" +
                "▪ Old-Growth Square (2x2): Grows a Great Wind-Streaming Whisper-Ash (14-18 blocks) anchored by windward root braces with sweeping leeward bough plumes.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts warm blonde-ash Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.ZEPHYR_ASH_LOG.get()), 1520f, 0.0f, a_env + 2.00f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_lagoon_banyan", "Lagoon Banyan Wood Set", "ENVIRONMENT & NATURE",
                "Tropical bayou and lagoon banyan trees with bayou-moss bark, red-mahogany planks, and stilt-arched jade canopies.",
                "Overview & Description:\n" +
                "Lagoon Banyans straddle shallow waters across cypress jungles, steaming lagoons, thundering bayous, and luminous wetlands. Their fluted bayou-moss banyan bark encloses rich tropical red-mahogany heartwood beneath wide domes of glossy jade-emerald fig leaves.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Lagoon Arching Banyan (10-12 blocks) propped on four full-timber stilt-root arches you can walk right underneath.\n" +
                "▪ Old-Growth Square (2x2): Grows a Great Lagoon Arching Banyan (13-16 blocks) with tall boat-through stilt arches and a sprawling jade fig canopy.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts tropical red-mahogany Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.LAGOON_BANYAN_LOG.get()), 1540f, 0.0f, a_env + 2.04f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_oasis_palm", "Oasis Fan-Palm Wood Set", "ENVIRONMENT & NATURE",
                "Sun-soaked oasis and dune fan-palms with ringed sandy-tan trunks, warm rattan-gold planks, and arching green frond crowns.",
                "Overview & Description:\n" +
                "Oasis Fan-Palms shade desert springs across glassified steppes, luminous dunes, vapor dunes, overgrowth dunes, and amber mangroves. Their ringed sandy-tan fibrous trunks enclose speckled vascular palmwood that crafts into warm rattan-gold planks beneath radial bursts of sunlit oasis-green fan fronds.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows either a Classic Curved Oasis Palm (12-15 blocks) with an 8-ray arching frond star, or Twin-Oasis Spring Palms rising together from a shared root mound.\n" +
                "▪ Old-Growth Square (2x2): Grows a Grand Royal Date-Palm (14-18 blocks) on a stout ringed column trunk with a full-timber pedestal base and a 12-frond fountain crown.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts warm rattan-gold Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.OASIS_PALM_LOG.get()), 1560f, 0.0f, a_env + 2.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_canyon_mesquite", "Canyon Mesquite Wood Set", "ENVIRONMENT & NATURE",
                "Rugged desert-arroyo mesquite trees with weathered ironwood bark, deep russet-ironwood planks, and arroyo-lime shade pads.",
                "Overview & Description:\n" +
                "Canyon Mesquites anchor dry washes across red-sand arches, thundering dunes, dust-swept canyons, and aura dunes. Their weathered grey-taupe desert-ironwood bark and pale sapwood collar enclose dense deep russet-ironwood timber beneath spreading flat-topped pads of sunlit arroyo-lime leaflets.\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Spreading Arroyo Umbrella-Mesquite (9-12 blocks) whose gnarled trunk forks into three crooked limbs supporting wide desert shade pads.\n" +
                "▪ Old-Growth Square (2x2): Grows a Great Arroyo Umbrella-Mesquite (11-15 blocks) on a heavy desert-ironwood bole with four sprawling crooked bough shelves.\n\n" +
                "Full 18-Block Wood Set:\n" +
                "▪ Crafts deep russet-ironwood Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.CANYON_MESQUITE_LOG.get()), 1580f, 0.0f, a_env + 2.12f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_soulfire_ash", "Soulfire Char-Ash Wood Set", "ENVIRONMENT & NATURE",
                "Fireproof volcanic and Nether char-ash trees with obsidian-cinder bark, dark abyssal-petrol planks, and cobalt soul-pyre plumes.",
                "Overview & Description:\n" +
                "Soulfire Char-Ashes endure scorching heat across brimstone chimneys, soulfire basalt-fjords, blighted volcanic wastes, void-cracked Nether reaches, and radiant basalt-flats. Their cracked obsidian-cinder bark glows with vertical cobalt soulfire fissures and encloses fireproof dark abyssal-petrol timber beneath flickering plumes of azure-tipped soul-pyre leaves (Light Level 3).\n\n" +
                "Sapling Growth & Silhouettes:\n" +
                "▪ Single Sapling (1x1): Grows a Basalt-Fjord Candelabra Char-Ash (15-17 blocks) whose trunk splits into four upward candelabra arms and a central spire, crowned by five soulfire brazier plumes. Saplings root on both soil and volcanic Nether stone or Soul Sand.\n" +
                "▪ Old-Growth Square (2x2): Grows a Volcanic Caldera Ancient Char-Ash (16-19 blocks) on a buttressed 2x2 trunk with four sweeping caldera boughs and hanging soul-ember wisps.\n\n" +
                "Full 18-Block Fireproof Wood Set:\n" +
                "▪ Crafts non-flammable dark abyssal-petrol Planks, 6-sided Wood, Stripped Logs & Wood, Stairs, Slabs, Vertical Slabs, Fences, Fence Gates, Doors, Trapdoors, Buttons, Pressure Plates, Chests, and Barrels.",
                "env_flora", 0, new ItemStack(ModBlocks.SOULFIRE_ASH_LOG.get()), 1600f, 0.0f, a_env + 2.16f, false
        ));



        
        ALL_NODES.add(new CodexNode(
                "env_materia_echo_tree", "Materia-Echo Tree & Echo Fruit", "ENVIRONMENT & NATURE",
                "Ghostly ash-wood tree bearing climate-attuned Echo Fruits hanging beneath leaves.",
                "Overview & Description:\n" +
                "The Materia-Echo Tree is an ethereal pale ash-wood species that bears hanging Echo Fruits beneath its leaves.\n\n" +
                "Origin & Obtaining:\n" +
                "Grown from Materia-Echo Saplings—crafted by combining any Echo Fruit with any tree Sapling—or discovered when a wild Materia-Echo Fruit very rarely sprouts beneath the leaves of any Entropica tree species across the world.\n\n" +
                "Special Properties:\n" +
                "Hanging Echo Fruits ripen through 3 stages beneath a sage-green leaf cap, visibly tinting their berry flesh to match the local biome's primary Materia current. Crafting an Echo Fruit with any Sapling imbues it into a Materia-Echo Sapling. Consuming 2+ Echo Fruits within 60s causes Materia Toxicity.",
                "hub_environment", 2, new ItemStack(ModBlocks.MATERIA_ECHO_LOG.get()),
                300f, 0.0f, a_env - 0.55f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_astral_veil_willow", "Astral-Veil Willow Tree", "ENVIRONMENT & NATURE",
                "Mystical Nether wood species with starlight bark furrows, indigo foliage, and weeping tendril vines.",
                "Overview & Description:\n" +
                "The Astral-Veil Willow is a majestic Nether tree whose bark glows softly with Light Level 3 ambient Materia energy.\n\n" +
                "Origin & Obtaining:\n" +
                "Found in celestial Nether groves or cultivated from Astral-Veil Willow Saplings using Bone Meal.\n\n" +
                "Crafting Uses:\n" +
                "Yields Astral-Veil Willow Logs, Stripped Logs, Planks, Slabs, Stairs, Fences, and weeping Vines.",
                "hub_environment", 2, new ItemStack(ModBlocks.ASTRAL_VEIL_WILLOW_LOG.get()),
                300f, 0.0f, a_env - 0.45f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_blight_mangrove", "Void-Blight Mangrove Tree", "ENVIRONMENT & NATURE",
                "Abyssal Nether stilt wood species with void-magenta bark, stilt roots, and bioluminescent fruit pods.",
                "Overview & Description:\n" +
                "The Void-Blight Mangrove grows in deep Nether chasms, supported by stilt roots and producing hanging Void-Blight Pods.\n\n" +
                "Origin & Obtaining:\n" +
                "Harvested in abyssal Nether chasms or grown from Void-Blight Mangrove Saplings.\n\n" +
                "Crafting Uses:\n" +
                "Yields Void-Blight Mangrove Logs, Stripped Logs, Planks, Roots, and consumable Void-Blight Pods.",
                "hub_environment", 2, new ItemStack(ModBlocks.VOID_BLIGHT_MANGROVE_LOG.get()),
                300f, 0.0f, a_env - 0.50f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_necrotic_rose_of_jericho", "Necrotic Rose-of-Jericho", "ENVIRONMENT & NATURE",
                "Two-state dry root ball that unfurls into a decay-inflicting rose (Wither I).",
                "Overview & Description:\n" +
                "A two-state desert flower that remains a closed gray root ball until walked over, unfurling into a dark decay rose.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Tomb Dunes, Blighted Dunes, and Frost-Tomb Barrows.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Necrotic Rose Petals used in Decay Potion brewing.\n\n" +
                "Special Properties:\n" +
                "Unfurls on entity contact and inflicts Wither I.",
                "env_flora", 0, new ItemStack(ModBlocks.NECROTIC_ROSE_OF_JERICHO.get()),
                980f, 0.0f, a_env + 1.00f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_stalker_orchid", "Void-Stalker Orchid", "ENVIRONMENT & NATURE",
                "Black petals framing a rotating purple void orb with short-range entity teleportation.",
                "Overview & Description:\n" +
                "An alien orchid with three black petals surrounding a hovering purple void orb.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Void-Fringe Mangroves and Void Rift Caverns.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Void-Stalker Petals used in teleportation catalysts.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 6 and portal particles; entity contact teleports entities.",
                "env_flora", 0, new ItemStack(ModBlocks.VOID_STALKER_ORCHID.get()),
                1020f, 0.0f, a_env + 1.04f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_stardust_aloe", "Stardust Aloe", "ENVIRONMENT & NATURE",
                "Succulent rosette with glowing teal ridges emitting celestial stardust sparkles.",
                "Overview & Description:\n" +
                "A fleshy desert succulent featuring indigo leaves laced with glowing teal stardust ridges.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Astral Dunes and Red-Sand Arches.\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Stardust Aloe Leaves used in Stardust Gel extractions.\n\n" +
                "Special Properties:\n" +
                "Emits Light Level 6 and stardust sparkles.",
                "env_flora", 0, new ItemStack(ModBlocks.STARDUST_ALOE.get()),
                1060f, 0.0f, a_env + 1.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_sanguine_lily", "Sanguine Lily & Tall Sanguine Lily", "ENVIRONMENT & NATURE",
                "3D star-crowned crimson water lily that grows a two-block flowering stalk when matured or Bone Mealed.",
                "Overview & Description:\n" +
                "A notched dark-burgundy water-lily pad crowned with a five-pointed, white-tipped crimson star flower and glowing ruby core. When nourished with Bone Meal (or left to mature naturally on open water), it sends a two-block-tall Tall Sanguine Lily stalk rising straight out of its pad.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns naturally in Blood-Stone Ridges mountain tarns, Blood-Ice Shallows, Crimson Orchards, and Crimson Mangroves.\n\n" +
                "Harvesting & Properties:\n" +
                "▪ Shears harvest 1-2 Sanguine Lily Petals from Sanguine Lilies (or 3-4 petals from Tall Sanguine Lilies).\n" +
                "▪ Emits Light Level 5-6 and grants brief Regeneration I to injured travelers stepping across the pad.",
                "env_flora", 0, new ItemStack(ModBlocks.SANGUINE_LILY.get()),
                1100f, 0.0f, a_env + 1.12f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_shared_sanguine_flora", "Chalice-Blooms, Cliff-Tendrils & Vein-Ferns", "ENVIRONMENT & NATURE",
                "Shared Sanguine wildflowers, ruby-veined ferns, mixed-growth hanging cliff tendrils, and hardy Hematite Spurge.",
                "Overview & Description:\n" +
                "Four hardy Blood Materia plants thrive across Sanguine ridges, orchards, mangroves, and dunes without adding extra drop clutter:\n\n" +
                "Botanical Family:\n" +
                "▪ Sanguine Chalice-Bloom (Light 5): Nodding wine-crimson bell flower; Shears harvest 1-2 Sanguine Petals while clicking with a Glass Bottle collects Sanguine Nectar.\n" +
                "▪ Sanguine Cliff-Tendril (Light 0 / 6): Two-block climbable hanging vine with bare and glowing ruby dew-lit segments mixed naturally along each strand; right-clicking a dew-lit segment picks Sanguine Nectar.\n" +
                "▪ Crimson Vein-Fern & Hematite Spurge: Serrated ruby-veined highland fern and quartz-dusted metallic stonecrop rosette (Light 2) that spread with Bone Meal and yield Red Dye.",
                "env_flora", 0, new ItemStack(ModBlocks.SANGUINE_CHALICE_BLOOM.get()),
                1620f, 0.0f, a_env + 2.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_shared_astral_valleys_flora", "Astral Lupine, Star-Dew Moss & Silver-Star Fern", "ENVIRONMENT & NATURE",
                "Subalpine Astral Lupines, frosted Silver-Star Ferns, and mixed-growth hanging Star-Dew Beard-Moss.",
                "Overview & Description:\n" +
                "Three shared Astral and Taiga Materia plants flourish across subalpine starlit valleys and groves using existing Stardust petals and nectar without extra drop clutter:\n\n" +
                "Botanical Family:\n" +
                "▪ Astral Lupine (Light 6): Violet-and-cyan flower spike; Shears harvest 1-2 Stardust Bell Petals while clicking with a Glass Bottle collects Stardust Nectar.\n" +
                "▪ Star-Dew Beard-Moss (Light 2 / 7): Two-block climbable hanging moss with bare and glowing star-dew segments mixed naturally beneath Astral Star-Pines and marble arches; right-clicking a glowing segment picks Stardust Nectar.\n" +
                "▪ Silver-Star Fern (Light 2): Frosted periwinkle-and-teal pine understory fern with zero movement slowdown that spreads cleanly with Bone Meal.",
                "env_flora", 0, new ItemStack(ModBlocks.ASTRAL_LUPINE.get()),
                1620f, 0.0f, a_env + 2.34f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_static_spear_grass", "Static Spear-Grass", "ENVIRONMENT & NATURE",
                "Conductive alpine sedge native to Conductive Peaks & Storm-Wind Pass that sparks with Speed II.",
                "Overview & Description:\n" +
                "Stiff, arc-charged alpine sedge blades rooting directly into exposed mountain stone, fulgurite, copper veins, solid snow, and soil across Conductive Peaks and Storm-Wind Pass.\n\n" +
                "Origin & Harvesting:\n" +
                "▪ Shears or Silk Touch harvest the intact Static Spear-Grass block (which can also be placed in a Flower Pot); breaking wild tufts by hand drops a Charged Static Needle.\n\n" +
                "Special Properties:\n" +
                "▪ Emits Light Level 3 and crackling blue-cyan static sparks. Brushing through at full speed delivers a half-heart static prickle and a 3-second Speed II jolt, while sneaking or wearing insulated boots avoids the shock.",
                "env_flora", 0, new ItemStack(ModBlocks.STATIC_SPEAR_GRASS.get()),
                1620f, 0.0f, a_env + 2.48f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aura_alpine_flora", "Alpine Edelweiss, Wind-Bell & Ribbon-Vine", "ENVIRONMENT & NATURE",
                "Velvety Alpine Edelweiss, chiming Aura Wind-Bells, and glowing Zephyr Ribbon-Vines on high mountain cliffs.",
                "Overview & Description:\n" +
                "Three hardy Aura and Aegis Materia mountain plants cling to rocky ledges, snowbanks, and Zephyr Ice arches using existing nectars and petals without extra item clutter:\n\n" +
                "Botanical Family:\n" +
                "▪ Alpine Edelweiss (Light 4): Soft ivory star-flower rooted in mountain grass, snow, or bare rock; Shears collect the flower (or breaking by hand drops 1-2 Gale-Bloom Petals), while right-clicking with a Glass Bottle gathers Gale Nectar.\n" +
                "▪ Aura Wind-Bell (Light 6): Chiming crystal-blue bellflower on high crags; Shears collect the intact flower (or breaking drops 1-2 Aura-Drift Fibers), while a Glass Bottle harvests Aegis Spire Nectar with a soft chime.\n" +
                "▪ Zephyr Ribbon-Vine (Light 2 / 6): Two-block hanging alpine ribbon-vine draping beneath Zephyr Ice arches and Whisper-Ash boughs in mixed bare and pearl-lit segments; right-clicking a glowing segment picks Gale Nectar.",
                "env_flora", 0, new ItemStack(ModBlocks.ZEPHYR_RIBBON_VINE.get()),
                1620f, 0.0f, a_env + 2.62f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cold_abyssal_chasm_flora", "Abyssal Lichen, Bell-Anemone & Kelp Tendril", "ENVIRONMENT & NATURE",
                "Bioluminescent Abyssal Lichen, Hadal Bell-Anemones, and Frosted Abyss-Kelp Tendrils lighting deep cave pools.",
                "Overview & Description:\n" +
                "Three bioluminescent Abyss and Taiga Materia plants thrive both on damp subterranean rock and completely submerged inside cold chasm pools without introducing redundant harvest clutter:\n\n" +
                "Botanical Family:\n" +
                "▪ Abyssal Lichen (Light 8): Cyan-teal cave and trench lichen clinging to wet Deep-Sea Slate walls and submerged fissures; Shears harvest the lichen intact, while breaking by hand yields an Abyssal Tendril.\n" +
                "▪ Hadal Bell-Anemone (Light 7): Glowing cyan-and-frost anemone flower growing in cold cavern pools and along mossy rims; Shears collect the intact flower (or breaking drops Auroral Petals), and a Glass Bottle gathers Acidic Spore Nectar.\n" +
                "▪ Frosted Abyss-Kelp Tendril (Light 3 / 7): Two-block hanging cavern and underwater vine draping beneath slate arches and inside flooded trenches; right-clicking a glowing phosphor bladder picks an Abyssal Tendril.",
                "env_flora", 0, new ItemStack(ModBlocks.HADAL_BELL_ANEMONE.get()),
                1620f, 0.0f, a_env + 2.76f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mossy_meadow_flora", "Sun-Dew Clover, Butter-Bell & Moss-Curtain Vine", "ENVIRONMENT & NATURE",
                "Dew-sparkling Sun-Dew Clover mats, golden Meadow Butter-Bells, and hanging Moss-Curtain Vines.",
                "Overview & Description:\n" +
                "Three sunlit Overgrowth and Vitae Materia plants brighten temperate meadows, spring brooks, and mossy oak canopies while yielding familiar nectars and petals without extra item clutter:\n\n" +
                "Botanical Family:\n" +
                "▪ Sun-Dew Clover (Light 4): Low four-way clover carpet dotted with golden morning dew; Shears harvest the mat intact, while right-clicking with a Glass Bottle collects Vitae Nectar.\n" +
                "▪ Meadow Butter-Bell (Light 6): Nodding golden-cream bellflower blooming beside clear brooks and fairy rings; Shears collect the intact flower (or breaking by hand drops Vitae Petals), and a Glass Bottle gathers Amber Nectar.\n" +
                "▪ Moss-Curtain Vine (Light 2 / 6): Two-block hanging moss curtain draping beneath ancient oak boughs and giant parasol caps in mixed bare and golden-droplet segments; right-clicking a glowing droplet picks Vitae Nectar.",
                "env_flora", 0, new ItemStack(ModBlocks.MEADOW_BUTTER_BELL.get()),
                1620f, 0.0f, a_env + 2.90f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_whispering_grove_flora", "Whisper-Reed, Hush-Bell Lily & Whisper-Tendril", "ENVIRONMENT & NATURE",
                "Two-block waterloggable Whisper-Reeds, nodding Hush-Bell Lilies, and hanging Canopy Whisper-Tendrils.",
                "Overview & Description:\n" +
                "Three bioluminescent Abyss and Overgrowth Materia plants line misty woodland pools and high banyan canopies while yielding existing tendrils, petals, and nectars without extra item clutter:\n\n" +
                "Botanical Family:\n" +
                "▪ Whisper-Reed (Light 5): Segmented sea-jade stream and shallow-pool reed crowned with glowing cyan plumes that grows up to two blocks tall naturally or with Bone Meal; Shears collect the reed intact (or breaking drops an Abyssal Tendril), while a Glass Bottle gathers Acidic Spore Nectar.\n" +
                "▪ Hush-Bell Lily (Light 7): Nodding seafoam-cyan woodland bellflower; Shears collect the intact flower (or breaking drops an Auroral Petal), and a Glass Bottle gathers Vitae Nectar.\n" +
                "▪ Canopy Whisper-Tendril (Light 3 / 8): Two-block hanging banyan and cypress vine in mixed bare and glowing cyan hush-pearl segments; right-clicking a glowing pearl picks an Abyssal Tendril.",
                "env_flora", 0, new ItemStack(ModBlocks.WHISPER_REED.get()),
                1620f, 0.0f, a_env + 3.04f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_static_steppe_flora", "Galvanic Feather-Grass, Spark-Thistle & Lodestone Lichen", "ENVIRONMENT & NATURE",
                "Two-block Galvanic Feather-Grass, electric Spark-Thistles, and crustose Lodestone Lichen-Mats.",
                "Overview & Description:\n" +
                "Three resilient Lightning and Overgrowth Materia prairie plants thrive across wind-scoured Steppe Turf-Stone and Fulgurite outcrops while yielding existing Fulgurite Petals and Fulgurite Nectar without extra item clutter:\n\n" +
                "Botanical Family:\n" +
                "▪ Galvanic Feather-Grass (Light 4): Copper-bronze to electric-cyan prairie grass styled after tall grass in Static Spear-Grass colors that grows one or two blocks tall naturally and with Bone Meal; Shears collect intact (or breaking drops a Fulgurite Petal), while a Glass Bottle gathers Fulgurite Nectar.\n" +
                "▪ Spark-Thistle (Light 5): Prickly cyan-and-gold steppe thistle compatible with Flower Pots; Shears collect intact (or breaking drops a Fulgurite Petal), and a Glass Bottle gathers Fulgurite Nectar.\n" +
                "▪ Lodestone Lichen-Mat (Light 3): Low four-way golden-teal lichen rosette clinging to boulders, Fulgurite glass, and Steppe Turf-Stone; harvested intact with Shears and spread with Bone Meal.",
                "env_flora", 0, new ItemStack(ModBlocks.SPARK_THISTLE.get()),
                1620f, 0.0f, a_env + 3.18f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blighted_orchard_flora", "Blight-Blossom Bell", "ENVIRONMENT & NATURE",
                "Nodding golden-ochre and emerald orchard wildflower compatible with Flower Pots and yellow dye crafting.",
                "Overview & Description:\n" +
                "Blight-Blossom Bell is a nodding bell-shaped orchard wildflower native to the Blighted Orchard, thriving across olive-tinted grass, Blighted Bark Mulch beds, and Rotten Peat banks.\n\n" +
                "Harvest & Uses:\n" +
                "▪ Drops itself cleanly when broken or sheared, can be displayed in Flower Pots, and crafts into Yellow Dye or distills into Blight and Overgrowth Materia.",
                "env_flora", 0, new ItemStack(ModBlocks.BLIGHT_BLOSSOM_BELL.get()),
                1660f, 0.0f, a_env + 3.26f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_barrow_heath_flora", "Cairn Bell-Heather & Heather-Flecked Barrow Turf", "ENVIRONMENT & NATURE",
                "Dusty-plum moorland Cairn Bell-Heather shrubs and living Heather-Flecked Barrow Turf sod.",
                "Overview & Description:\n" +
                "Heather-Flecked Barrow Turf and Cairn Bell-Heather carpet the windy burial moors and barrow mounds of Barrow Heath.\n\n" +
                "Moorland Turf & Flora:\n" +
                "▪ Heather-Flecked Barrow Turf: Living moorland sod flecked with purple heather sprigs that spreads naturally onto adjacent sunlit Dirt and sprouts Cairn Bell-Heather, Boreal Heather, and ferns when fed Bone Meal.\n" +
                "▪ Cairn Bell-Heather: A dusty-plum bell-heather shrub that drops itself cleanly, fits in Flower Pots, crafts Magenta Dye, and brews Sepulcher Ward-Ampoules.",
                "env_flora", 0, new ItemStack(ModBlocks.CAIRN_BELL_HEATHER.get()),
                1700f, 0.0f, a_env + 3.34f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_touched_grasslands_flora", "Singularity Clover-Turf, Rift-Plume Grass & Phase-Snap Bellflower", "ENVIRONMENT & NATURE",
                "Star-flecked Singularity Clover-Turf, two-block Rift-Plume Prairie Grass, and blinking Phase-Snap Bellflowers.",
                "Overview & Description:\n" +
                "Living prairie sod and phase-touched wildflowers thrive across the floating spires and rolling pastures of Void-Touched Grasslands.\n\n" +
                "Prairie Turf & Flora:\n" +
                "▪ Singularity Clover-Turf: Deep emerald clover sod rooted into dark Void Stone with faint magenta star glints; cushions 25% of fall damage, spreads onto adjacent sunlit Void Stone or Dirt, and sprouts Rift-Plume Prairie Grass and Phase-Snap Bellflowers when fed Bone Meal.\n" +
                "▪ Rift-Plume Prairie Grass: Two-block luminous emerald-to-violet feather grass harvested intact with Shears or broken for Void Fiber.\n" +
                "▪ Phase-Snap Bellflower: Nodding violet bellflower that shyly blinks 1–2 blocks onto nearby turf if sprinted through, fits in Flower Pots, crafts Purple Dye, and brews Void-Verge Draught Ampoules.",
                "env_flora", 0, new ItemStack(ModBlocks.PHASE_SNAP_BELLFLOWER.get()),
                1740f, 0.0f, a_env + 3.40f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_radiant_fields_flora", "Gilded Spring-Turf, Overgrown Aureate Calcite & Sun-Chalice Lily", "ENVIRONMENT & NATURE",
                "Luminous Gilded Spring-Turf, Overgrown Aureate Calcite, pollen-bottling Golden Pollen-Plume Grass, and sculpted Sun-Chalice Lilies.",
                "Overview & Description:\n" +
                "Warm mineral springs and blossoming Aureate Pear groves nourish golden meadow sod, overgrown travertine ledges, and nectar-rich wildflowers across Radiant Fields.\n\n" +
                "Radiant Turf & Meadow Flora:\n" +
                "▪ Gilded Spring-Turf & Overgrown Aureate Calcite (+ Recraftable Slabs): Sunlit meadow sod and grass-draped Aureate Calcite blocks (plus turf-fringed Overgrown Aureate Calcite Slabs and Aureate Calcite Slabs, both recraftable 2 -> 1 back into their full blocks) that cushion 20% of fall impact, spread naturally across exposed Aureate Calcite, Stone, Calcite, Diorite, Granite, and Deepslate like Grass on Dirt, and sprout Sun-Chalice Lilies, Golden Pollen-Plume Grass, and Sun-Dew Clovers when fed Bone Meal.\n" +
                "▪ Golden Pollen-Plume Grass: Tall swaying chartreuse-to-gold meadow plumes that drift golden pollen motes in daylight; right-click with an empty Small Ampoule to bottle a Golden Pollen Ampoule, or harvest intact with Shears.\n" +
                "▪ Sun-Chalice Lily: Flared cream-and-gold chalice lily with an open golden rosette cup that fits in Flower Pots, crafts Yellow Dye, and brews Solar Pollen-Draught Ampoules.",
                "env_flora", 0, new ItemStack(ModBlocks.SUN_CHALICE_LILY.get()),
                1780f, 0.0f, a_env + 3.46f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_fauna", "Fauna & Mobs", "ENVIRONMENT & NATURE",
                "Grots, Veil Foxes, Aurorafowl, Cryo-Stalkers, and Ovis species.",
                "Overview & Description:\n" +
                "Indigenous creatures adapted to elemental atmospheric pressures and regional Materia currents.\n\n" +
                "Origin & Obtaining:\n" +
                "Found roaming native biomes or spawned using Fauna Spawn Eggs.",
                "hub_environment", 0, new ItemStack(Items.BONE),
                280f, 0.0f, a_env + 0.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aurorafowl", "Aurorafowl", "ENVIRONMENT & NATURE",
                "Ethereal sky-skimming avian with a 7-block biplane delta wingspan gliding along atmospheric Materia currents.",
                "Overview & Description:\n" +
                "The Aurorafowl is an ethereal wading avian native to Arctic peaks and Aurora Skies. Features biplane delta wings with radiant cyan-magenta membranes.\n\n" +
                "Behavior & Mechanics:\n" +
                "Effortlessly catches thermal updrafts, glides across fjords, and performs bipedal crane steps on ground. Can be sheared for Celestial Plumage.\n\n" +
                "Harvest & Drops:\n" +
                "Drops Aurorafowl Feathers, Raw Aurorafowl meat, and 2-3x Average Aurora Essence.",
                "env_fauna", 1, new ItemStack(ModItems.AURORAFOWL_FEATHER.get()),
                360f, 0.0f, a_env + 0.12f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_geyser_wiggle_worm", "Geyser Wiggle-Worm", "ENVIRONMENT & NATURE",
                "10-segment geothermal serpentine leviathan residing in magma pools and steaming basalt crevices.",
                "Overview & Description:\n" +
                "A massive volcanic worm with an incandescent magma collar ring and hinged lower jaw.\n\n" +
                "Behavior & Mechanics:\n" +
                "Swims through molten lava and vents pressurized high-temperature steam plumes that generate powerful physical updrafts.\n\n" +
                "Harvest & Drops:\n" +
                "Shearing or harvesting during venting yields Vapor Vent Membranes; drops Sulfur Clods and 2-4x Average Vapor Essence upon defeat.",
                "env_fauna", 1, new ItemStack(ModItems.VAPOR_VENT_MEMBRANE.get()),
                380f, 0.0f, a_env + 0.18f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cryo_stalker", "Cryo-Stalker", "ENVIRONMENT & NATURE",
                "Glacial apex predator with 90% snow/ice stealth, 8-block pounce leaps, rear tail-swipes, and bright-light/fire weakness.",
                "Overview & Description:\n" +
                "A digitigrade quadrupedal hunter native to Frost-Bite Floes and polar ice packs, sculpted with glassy black-ice armor and glowing cyan Glacial Materia veins.\n\n" +
                "Behavior, Stealth & Weaknesses:\n" +
                "▪ 90% Snow/Ice Camouflage: Turns ~90% translucent with silent footsteps (gliding over Rotten Ice without collapsing it) whenever stalking on or beside snow or ice in dim light (block light <= 10).\n" +
                "▪ Fire & Bright-Light Weakness: Igniting a Cryo-Stalker or luring it into bright torches/lanterns (block light > 10) instantly strips its stealth and inflicts a -30% movement speed penalty.\n" +
                "▪ 8-Block Pounce, Freezing Bite & Rear Tail-Swipe: Lunges up to 8 blocks to deliver a 4-second freezing hypothermia bite (dealing bonus frost damage to chilled targets), and whips attackers striking from behind with a knockback Rear Tail-Swipe.\n\n" +
                "Harvest & Drops:\n" +
                "Yields Cryo-Crystalline Fangs (for forging the Frost-Bite Dagger), Frost-Veined Hides (for curing into Cryo-Insulated Armor), and 1-2x Average Glacial Essence + 1-2x Average Vapor Essence.",
                "env_fauna", 1, new ItemStack(ModItems.CRYO_CRYSTALLINE_FANG.get()),
                400f, 0.0f, a_env + 0.24f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_cryo_stalker_gear", "Frost-Bite Dagger & Cryo-Insulated Armor", "ENVIRONMENT & NATURE",
                "Swift freezing fang dagger, Sea Salt hide curing, and 4-piece Cryo-Insulated expedition armor.",
                "Overview & Description:\n" +
                "Materials hunted from Cryo-Stalkers across Frost-Bite Floes can be preserved with Sea Salt Crystals and forged into fast frostbite weaponry and full-body polar hazard protection.\n\n" +
                "Hide Curing & Crafting Recipes:\n" +
                "▪ Sea Salt Crystals: Boiled from a Water Bucket in a furnace, cooked from Kelp on a campfire, or mixed from a Water Bucket (or Ice) and Kelp.\n" +
                "▪ Cured Frost-Veined Hide & Storage Block: Cure 1 Frost-Veined Hide with 2 Sea Salt Crystals (4 cured hides compact into a Cured Frost-Hide Block and unpack back into 4 hides).\n" +
                "▪ Frost-Bite Dagger: Forged diagonally from 2 Cryo-Crystalline Fangs, 1 Necrotic Slime, and 1 Stick. Strikes rapidly and inflicts deep freeze buildup, Slowness III (-45% speed), and Mining Fatigue II for 3 seconds.\n\n" +
                "4-Piece Cryo-Insulated Armor (Helmet, Chestplate, Leggings & Boots):\n" +
                "Crafted in standard armor patterns from Cured Frost-Veined Hide (+18 total Armor, +6.0 total Toughness). Wearing any piece clears freeze buildup (and wards off Runic Spire chill); Cryo-Insulated Boots walk safely across Rotten Ice without collapsing it; and the full 4-piece suit cleanses Frost-Bite Floes swamp-water Slowness and Rotten Ice Poison.",
                "env_cryo_stalker", 2, new ItemStack(ModItems.FROST_BITE_DAGGER.get()),
                555f, 0.0f, a_env + 0.22f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_ovis_species", "Ovis Species & Aegis Plates", "ENVIRONMENT & NATURE",
                "Mountain-climbing horned quadrupeds with frontal aegis bracing and ramming charges.",
                "Overview & Description:\n" +
                "Heavy alpine grazers featuring 14-segment spiral horns. Encompasses Rime-Back Ovis, Gilded Aegis Ovis, Overgrowth Ovis, and Patina Galvanic Ovis variants.\n\n" +
                "Behavior & Mechanics:\n" +
                "Climbs sheer scree cliffs, braces defensively against frontal damage (-80%), and sheds Aegis Plates when sheared or after charging into stone walls.\n\n" +
                "Harvest & Drops:\n" +
                "Spawns naturally across Blue-Glacier Shelves, Luminous Crags, and alpine ridges. Yields Glacial Aegis Plates, Gilded Aegis Plates, Patina Aegis Plates, or Mossy Aegis Plates alongside 1-2x Average Aegis Essence and regional Materia essences.",
                "env_fauna", 1, new ItemStack(ModItems.GLACIAL_AEGIS_PLATE.get()),
                420f, 0.0f, a_env + 0.30f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_sea_serpent", "Void Sea Serpent", "ENVIRONMENT & NATURE",
                "16-segment abyssal leviathan with a grand dorsal sail, pectoral fins, and sonic shockwave roars.",
                "Overview & Description:\n" +
                "An enormous 16-segment articulated sea serpent swimming through deep abyssal oceanic trenches and void-permeated depths.\n\n" +
                "Behavior & Mechanics:\n" +
                "Swims with a smooth, undulating motion, executes biting lunges that inflict Blindness and Slowness, and unleashes sonic void shockwaves that fling attackers away.\n\n" +
                "Harvest & Drops:\n" +
                "Drops Serpent Void Scales and 5-8x Strong Void Essence, utilized in crafting Void-attuned maritime armor and abyssal diving gear.",
                "env_fauna", 1, new ItemStack(ModItems.SERPENT_VOID_SCALE.get()),
                440f, 0.0f, a_env + 0.36f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_glacial_hydra", "Glacial Hydra", "ENVIRONMENT & NATURE",
                "Three-headed serpentine cryo-leviathan that breathes sub-zero frost and regenerates rapidly atop ice floes.",
                "Overview & Description:\n" +
                "A massive three-headed serpentine sea-and-ice hydra clad in pale mint-to-cyan chevron scales, translucent ribbed dorsal fins, scalloped head frills, crystalline dorsal spikes, and a sweeping caudal rudder fin.\n\n" +
                "Behavior & Mechanics:\n" +
                "An exceedingly rare, solitary apex encounter out on storm-swept icebergs (at most one hunting within a wide territory). Slithers across pack-ice shelves and swims swiftly between bergs, striking with synchronized triple-head ground lunges, venting wide-jawed cones of freezing breath from all three heads, and steadily regenerating health while resting upon ice or snow.\n\n" +
                "Harvest & Drops:\n" +
                "Drops Hydra Glacial Horns and 5-8x Strong Glacial Essence, essential for forging Cryo-infusion matrices and absolute-zero weaponry.",
                "env_fauna", 1, new ItemStack(ModItems.HYDRA_GLACIAL_HORN.get()),
                460f, 0.0f, a_env + 0.42f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_luminoth", "Luminoth", "ENVIRONMENT & NATURE",
                "Bioluminescent moth drawn to light sources, shedding shimmering solar dust and granting night vision.",
                "Overview & Description:\n" +
                "A gentle, winged moth with glowing luminescent wings that flutters gracefully through dusk forests and subterranean caverns.\n\n" +
                "Behavior & Mechanics:\n" +
                "Attracted to torches, lanterns, and Materia nodes. Emits soft floating motes and confers ambient Night Vision to nearby travelers.\n\n" +
                "Harvest & Drops:\n" +
                "Yields Luminoth Dust plus 1-2x Average Radiant Essence and 1x Average Aurora Essence.",
                "env_fauna", 1, new ItemStack(ModItems.LUMINOTH_DUST.get()),
                480f, 0.0f, a_env + 0.48f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_weeping_stag", "Amber Weeping Stag", "ENVIRONMENT & NATURE",
                "Majestic cervid with weeping antlers, existing in 4 regional variants (Amber, Frost, Solar, and Rotting).",
                "Overview & Description:\n" +
                "An ancient horned stag with elaborate multi-tined antlers that weep regional Materia dew or blighted sap.\n\n" +
                "Variants & Behavior:\n" +
                "▪ Amber: Native to temperate groves, weeps Liquid Vitae Resin.\n" +
                "▪ Frost: Native to sub-zero tundras, immune to freezing, weeps snow crystals.\n" +
                "▪ Solar: Native to hot savannas and sunlit peaks, weeps warm sparks.\n" +
                "▪ Rotting: Native to the Blighted Orchard and Blighted Sludge, sporting moss-cankered antlers and exposed ribs; siphoning with a Glass Bottle or Bucket yields Necrotic Slime, and provoked stags retaliate with venomous antler strikes.\n\n" +
                "Harvest & Drops:\n" +
                "Yields Weeping Amber Tears alongside Strong Vitae and Overgrowth Essence (or Necrotic Slime in Rotting orchard herds).",
                "env_fauna", 1, new ItemStack(ModItems.WEEPING_AMBER_TEAR.get()),
                500f, 0.0f, a_env + 0.54f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_blighted_groundskeeper", "Blighted Groundskeeper & Rotting Ovis", "ENVIRONMENT & NATURE",
                "Hunched orchard caretaker armed with a Pruning Billhook alongside spore-crusted Rotting Back Ovis.",
                "Overview & Description:\n" +
                "Two signature creatures tend and graze the terraced rows of the Blighted Orchard:\n\n" +
                "Orchard Caretakers & Rotting Herd:\n" +
                "▪ Blighted Groundskeeper: A 44 HP hunched undead caretaker wearing a mossy bark cloak, straw-bark sunhat with a glowing Blight Fungal Shelf-Cap, back harvest basket, and rusted Pruning Billhook. Peacefully prunes Blight-Thorn trees unless attacked or provoked by unmasked, non-sneaking travelers chopping Blight-Thorn wood or plucking Materia-Echo Fruit within 10 blocks. Offering Bone Meal or Blighted Bark Flakes calms an angry Groundskeeper.\n" +
                "▪ Rotting Back Ovis: A 56 HP Blight-cankered cousin of the Overgrowth Ovis bearing a shelf-fungus and bark saddle plate over exposed ribs; shearing yields Blight Fungal Caps and Blighted Bark Flakes.",
                "env_fauna", 1, new ItemStack(ModItems.BLIGHT_FUNGAL_CAP.get()),
                580f, 0.0f, a_env + 0.78f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_storm_kite", "Storm Kite", "ENVIRONMENT & NATURE",
                "Wide-winged aerial predator that rides thunderhead thermals and swoops down with static shock strikes.",
                "Overview & Description:\n" +
                "A majestic ray-like atmospheric predator possessing 6 segmented wing joints, cephalic fins, and an electric glowing underbelly.\n\n" +
                "Behavior & Mechanics:\n" +
                "Soars at high altitudes. Upon spotting prey, executes dramatic high-speed dive attacks. During thunderstorms, its attacks channel direct lightning discharges.\n\n" +
                "Harvest & Drops:\n" +
                "Drops Storm Kite Membranes and 4-6x Strong Storm Essence, utilized in crafting Aer-attuned gliding wings and galvanic capacitors.",
                "env_fauna", 1, new ItemStack(ModItems.STORM_KITE_MEMBRANE.get()),
                520f, 0.0f, a_env + 0.60f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_glacial_frost_core", "Glacial Frost-Core", "ENVIRONMENT & NATURE",
                "Hovering 40 HP crystalline diamond construct with 4 orbiting ice satellites and a 5-block Freezing Frost Aura.",
                "Overview & Description:\n" +
                "A silent, hovering elemental construct native to the Blue-Glacier Shelf, formed from a vertical rotating sapphire-cyan diamond core surrounded by 4 orbiting satellite ice cubes.\n\n" +
                "Behavior & Mechanics:\n" +
                "Glides ~2 blocks above frozen shelves, phases effortlessly through snow layers, and remains peaceful until provoked—unleashing a 5-block Freezing Frost Aura (Slowness II for 5s + 3.0 frost damage).\n\n" +
                "Harvest & Crafting Uses:\n" +
                "Periodically sheds Frost-Core Shards when undisturbed and drops 1x Frost-Core Shard, 1-2x Packed Ice, and 2-4x Average Glacial Essence upon defeat. Used to build the automated Glacial Ice-Maker (which turns water buckets or adjacent water sources into Packed Ice) and brew Potions of Freezing.",
                "env_fauna", 1, new ItemStack(ModItems.FROST_CORE_SHARD.get()),
                540f, 0.0f, a_env + 0.66f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_frost_tusk_mammot", "Frost-Tusk Mammot", "ENVIRONMENT & NATURE",
                "135 HP elephant-sized woolly glacial mammoth with sweeping blue-ice tusks, peaceful snow kneeling, bull-charges, and upward tusk tosses.",
                "Overview & Description:\n" +
                "A massive 135 HP snowy-cream-to-taupe woolly mammoth roaming the Blue-Glacier Shelf and the gravel islets of the Auroral Skerries, crowned with shaggy frost bangs, a 5-segment curled trunk, sturdy 3-toenail elephant feet, and twin sweeping glacier-blue ice tusks.\n\n" +
                "Behavior & Mechanics:\n" +
                "Plows aside snow layers ahead of its feet as it walks and periodically kneels onto its front knees to rest peacefully on the snow. Neutral unless provoked—waking up immediately to stampede-charge attackers with lowered tusks and deliver an upward-launching Tusk Sweep (10.0 damage + 4-block upward toss).\n\n" +
                "Shearing, Food & Gear:\n" +
                "▪ Shearing (1-day regrowth): Yields 1-2x Insulated Glacial Wool, woven with String into the Thermal Insulated Blanket (clears freezing buildup and protects against Runic Spire hypothermia).\n" +
                "▪ Defeat Drops: Yields 3-4x Raw Mammot Meat (Cooked Mammot Meat if slain by fire), 2-3x Insulated Glacial Wool, and 3-5x Strong Glacial Essence.",
                "env_fauna", 1, new ItemStack(ModItems.INSULATED_GLACIAL_WOOL.get()),
                560f, 0.0f, a_env + 0.72f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aurora_jelly", "Aurora Jelly, Glow-Gel & Auroral Wand", "ENVIRONMENT & NATURE",
                "40 HP buoyant magnetic glow-drifter that pulls nearby loot to Aegis-holding players and powers Glow-Gel, Auroral Wands, and Redstone Couplers.",
                "Overview & Description:\n" +
                "A passive 40 HP (20 hearts) translucent dome jellyfish native to the Auroral Skerries, Crystalline Pack-Ice, and Blood-Ice Shallows, modeled with a 4-tier neon-green, cyan, and indigo stepped bell dome housing twin spinning mint-emerald magnetic dipole cores, an inner oral manubrium, and 7 flowing two-segment tendrils.\n\n" +
                "Magnetism & Defense:\n" +
                "▪ Aegis Magnetism: Drifts gently toward players holding an Aegis-Spire Petal or Aegis Crystal Shard, fanning its tendrils in a magnetic halo to pull dropped items within 6 blocks smoothly toward the player.\n" +
                "▪ Bioluminescent Flash & Sting: Delivers a 2.0-damage electric tentacle sting if its tentacles are directly touched, and if hurt, releases a 3-second blinding flash before darting rapidly away.\n\n" +
                "Drops & Crafted Gear:\n" +
                "▪ Defeat Drops: Yields 1x Auroral Gelatin, 1-2x Charged Glow-Tentacles, 2-4x Average Aurora Essence, and 2x Average Aegis Essence (all scaling with Looting).\n" +
                "▪ Auroral Gelatin -> Glow-Gel Pathing: Bouncy bioluminescent path blocks compounded with Coarse Gravel that light up underfoot (Light Level 13) and grant a swift movement speed boost.\n" +
                "▪ Charged Glow-Tentacle -> Auroral Wand & Static Redstone Coupler: Crafts the ranged Auroral Wand (fires a 32-block cold aurora ray that places Light Level 14 Auroral Mote Lights in air or water without melting ice) and directional Static Redstone Coupler relays (collects side/back signals and outputs strength 15 forward).",
                "env_fauna", 1, new ItemStack(ModItems.CHARGED_GLOW_TENTACLE.get()),
                500f, 0.0f, a_env + 0.28f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_sandstone_golem", "Sandstone Golem", "ENVIRONMENT & NATURE",
                "135 HP hovering sandstone sentinel with Pale & Red Canyon variants, a 3-block blinding sandstorm slam, and magnetic sand-vortex self-repair.",
                "Overview & Description:\n" +
                "A faceless 135 HP (67.5 hearts, 8 Armor) desert sentinel powered by a fractured crimson redstone heart suspended inside an open sandstone chest archway, flanked by 4 magnetically orbiting hammer-arm and column-leg assemblies. Naturally adapts into Pale Desert Sandstone or Red Canyon Sandstone variants matching local sands and canyons.\n\n" +
                "Behavior, Combat & Sand-Vortex Repair:\n" +
                "▪ Neutral Ruin Guardian: Peaceful toward travelers unless provoked, while actively defending desert ruins against undead and raiders.\n" +
                "▪ Sandstorm Cyclone & Double-Hammer Slam: Spins its floating sandstone limbs in a blinding cyclone before slamming both war-hammers down for 10.0 damage and 3 seconds of Blindness across a 3-block radius.\n" +
                "▪ Magnetic Compass-Vortex Repair: When damaged near Sand or Sandstone—or when right-clicked with Sand or Sandstone by hand—unlocks all 4 floating limbs into an orbiting compass vortex to vacuum up loose sand, restore health, and attune its Pale or Red masonry.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Feeding Sand or Sandstone by hand coaxes the golem to shed a Hard Sandstone Shard on cooldown, and defeating one drops 1x Hard Sandstone Shard, 2-4x Sandstone blocks, and 3-5x Strong Dust Essence (Large Dust Materia piece; attuned to Dust, Earth, and Arid Materia).",
                "env_fauna", 1, new ItemStack(ModItems.HARD_SANDSTONE_SHARD.get()),
                580f, 0.0f, a_env + 0.78f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_peat_mud_kelpie", "Peat-Mud Kelpie", "ENVIRONMENT & NATURE",
                "40 HP amphibious swamp water-spirit with Peat-Mud & Mangrove variants, storm water-walking, and a blinding mud-splash tail slap.",
                "Overview & Description:\n" +
                "A passive 40 HP (20 hearts, 2 Armor) equine swamp water-spirit native to Deep Swamp Trenches and Mangrove Fens, appearing in two natural variants: Peat-Mud & Portal-Teal (slick peat hide, bog-kelp mane, glowing portal-teal hooves) and Mangrove Tannin & Wisp-Gold (reddish mangrove-bark hide, olive fen-reeds mane, glowing marsh-lantern amber hooves).\n\n" +
                "Behavior, Water-Walking & Defense:\n" +
                "▪ Channel Swimmer & Storm Water-Walker: Glides swiftly through deep swamp channels, trots smoothly over mud without sinking, and walks right atop water blocks during rain, storms, and mirage weather while trailing glowing spirit droplets.\n" +
                "▪ Mud-Splash Tail Slap: If startled or hurt, whips around to slap mud and water across a 3.5-block radius, inflicting 2 seconds of Blindness before darting away.\n\n" +
                "Marsh Offering & Materia Affinity:\n" +
                "Offering Kelp, Seagrass, Mangrove Propagules, or Lily Pads heals the Kelpie, grants 15 seconds of Water Breathing, and coaxes it to peacefully shed a Kelpie Water-Pelt on cooldown. Defeating one yields 1x Kelpie Water-Pelt, 0-2x Kelp, and 2-4x Average Abyss Essence (Medium Abyss Materia piece; attuned to Abyss, Water, and Umbral Materia).",
                "env_fauna", 1, new ItemStack(ModItems.KELPIE_WATER_PELT.get()),
                600f, 0.0f, a_env + 0.84f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_silt_sphinx", "Silt-Sphinx", "ENVIRONMENT & NATURE",
                "120 HP couchant stone sphinx monument with Gilded Pharaoh variant, ancient chest & rune-seal guardianship, and a blinding winged paw slam.",
                "Overview & Description:\n" +
                "A 120 HP (60 hearts, 8 Armor) living canyon sphinx native to Dusty Canyons and Petrified Wood ruins, built with a chiseled pharaoh face, royal nemes headdress, uraeus cobra crest, feathered stone wings, and lion limbs in two regional variants: Red Canyon Silt-Stone Monolith and Gilded Pharaoh Gold & Lapis.\n\n" +
                "Monument Lifecycle, Chest Chambers & Combat:\n" +
                "▪ Couchant Statue & Awakening: Reclines motionless as a petrified monument (-50% projectile damage) until disturbed—shuddering awake over 2.2 seconds to prowl on four stone lion legs, and reclining smoothly back into its monument pose once intruders leave.\n" +
                "▪ Ancient Chest & Rune Seal Rule: Guards nearby treasure chests, awakening immediately if an intruder opens a chest without solving local runes. Powering a local rune seal (lit Runed Brazier, Autocast Pedestal, Redstone Lamp, or powered Lectern / Chiseled Bookshelf / Chiseled Sandstone) keeps the Sphinx peacefully dormant while chests are opened.\n" +
                "▪ Winged Double-Paw Slam: Rears up, flares its feathered stone wings, and slams both front paws down for 8.0 damage plus 3 seconds of Blindness in a 3.5-block silt cloud.\n\n" +
                "Royal Tribute & Materia Affinity:\n" +
                "Offering a Gold Ingot or Lapis Lazuli to a rune-appeased dormant Silt-Sphinx gilds it into the Pharaoh variant and coaxes it to shed a Sphinx Sand-Stone on cooldown. Defeating one yields 1x Sphinx Sand-Stone, 1-2x Chiseled Sandstone, and 3-4x Strong Barrow Essence (Large Barrow Materia piece; attuned to Barrow, Earth, and Arid Materia).",
                "env_fauna", 1, new ItemStack(ModItems.SPHINX_SAND_STONE.get()),
                620f, 0.0f, a_env + 0.90f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_zephyr_simurgh", "Zephyr-Simurgh", "ENVIRONMENT & NATURE",
                "105 HP legendary sky-raptor with a full takeoff/soar/airbrake cycle, 6-block gale wing-clap shockwave, and thunderstorm-sentinel tailwind screech.",
                "Overview & Description:\n" +
                "A neutral 105 HP (52.5 hearts, 4 Armor) sky-raptor native to Silica Dunes and Windy Ridges, clad in layered sky-blue plumage, bronze armor plates, a 3-plume glowing copper crown crest, giant 3-jointed 10-blade feathered wings, and 3 trailing copper tail streamers. Completely immune to both fall damage and lightning strikes.\n\n" +
                "Flight Lifecycle, Gale Clap & Weather Sentinel:\n" +
                "▪ Ridge Launch & Thermal Soaring: Launches off rocky ridges with an updraft wing-thrust, rides high canyon thermals, flares its slotted wingtips in an eagle airbrake landing, and hops agilely on bronze talons when perched.\n" +
                "▪ 6-Block Gale-Force Windstorm Clap: If provoked on the ground or in mid-air, snaps both giant copper-tipped wings violently forward to deal 8.0 damage (+3.0 static shock in thunderstorms) and hurl attackers 6 blocks backward.\n" +
                "▪ Weather-Sentinel Sky-Screech: Calls out to the sky whenever rain or thunderstorms gather (or when offered Rabbit, Copper Ingots, or Phantom Membranes), granting nearby peaceful travelers 20s of Slow Falling + 15s of Speed I tailwind.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Sheds Simurgh Feathers during storms or when offered Rabbit/Copper/Membrane tribute on cooldown, and drops 1-2x Simurgh Feathers and 3-4x Strong Storm Essence (Large Storm Materia piece) upon defeat (attuned to Storm, Air, and Lightning Materia).",
                "env_fauna", 1, new ItemStack(ModItems.SIMURGH_FEATHER.get()),
                640f, 0.0f, a_env + 0.96f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_mirage_fata_sprite", "Mirage Fata-Sprite", "ENVIRONMENT & NATURE",
                "24 HP hovering sun-stone & neon-cyan desert sylph with duplicate mirror-afterimage twins, parabolic solar dish collector focusing, and mirage evaporation.",
                "Overview & Description:\n" +
                "A passive 24 HP (12 hearts) crystalline desert sylph native to Red Silt-Wastes and Void-Charged Flats, built from an incandescent sun-stone core (Light Level 12-15) recessed inside a 12-bar glowing neon-cyan prismatic mirage frame and orbited by 4 double-sided beveled quartz mirror shards.\n\n" +
                "Solar Dish Focusing & Mirror Afterimages:\n" +
                "▪ Parabolic Solar Reflector: Under bright daytime skies (or when offered Quartz, Amethyst Shards, Glass Panes, or Glowstone Dust), pitches its 4 mirror-shards 90° upright into a solar dish—focusing sunbeams directly onto nearby solar/optical collectors (such as Astral Collectors, Qilin Light-Refractors, and Daylight Detectors), highlighting nearby monsters with Glowing, and warming nearby peaceful travelers with 15s of Fire Resistance.\n" +
                "▪ Duplicate Mirror Afterimage: If struck, shears its neon-cyan mirage frame off its sun-stone core to spawn a duplicate Mirage Fata-Sprite afterimage twin (without the afterimage ability or drops) that mirrors the main sprite's flight, heading, and solar-dish poses to pull away hostile monster aggro before evaporating into shimmering motes.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Offering Quartz, Amethyst Shards, Glass Panes, or Glowstone Dust coaxes the Sprite to peacefully condense a Shimmering Mirage Aura on cooldown, and defeating one yields 1x Shimmering Mirage Aura, 0-2x Nether Quartz, and 2-3x Average Mirage Essence (Medium Mirage Materia piece; attuned to Mirage, Radiant, and Arid Materia).",
                "env_fauna", 1, new ItemStack(ModItems.SHIMMERING_MIRAGE_AURA.get()),
                660f, 0.0f, a_env + 1.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_magma_cherufe", "Magma Cherufe", "ENVIRONMENT & NATURE",
                "105 HP cliff-climbing volcanic basalt lizard with an 8-damage molten jaw clamp, igniting 5-segment tail whip, and lava regeneration.",
                "Overview & Description:\n" +
                "A hostile 105 HP (52.5 hearts, 8 Armor) reptilian lava beast native to Magma Caverns and Basalt Delves, clad in polygonal dark-basalt dorsal and flank plates, 6 glowing molten magma vents, a broad crocodilian skull with 11 jagged ivory fangs, 4 sprawling 3-clawed legs, and a heavy 5-segment basalt tail.\n\n" +
                "Cliff Scaling, Lava Bathing & Combat:\n" +
                "▪ Basalt Cliff Climber & Lava Regenerator: Crawls across volcanic rock and effortlessly climbs vertical basalt cliffs near lava rivers. Completely immune to fire and lava, regenerating 2 HP (1 heart) per second whenever submerged in lava.\n" +
                "▪ Molten Jaw Clamp & Tearing Shake: Coils back roaring wide and lunges forward to clamp prey in its interlocking fangs for 8.0 damage while briefly pinning them.\n" +
                "▪ Igniting Basalt Tail Whip: Spins to lash flanking or close-range foes across a sweeping arc with all 5 basalt tail segments, dealing 4.0 fire damage and igniting targets for 5 seconds.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Thermally shocking its hot armor with Snowballs, Splash Water Bottles, or Ice cracks loose a fire-resistant Cherufe Basalt Crust on cooldown, and defeating one yields 1x Cherufe Basalt Crust, 2-4x Basalt blocks, and 3-4x Strong Magma Essence (Large Magma Materia piece; attuned to Magma, Nether, and Earth Materia).",
                "env_fauna", 1, new ItemStack(ModItems.CHERUFE_BASALT_CRUST.get()),
                680f, 0.0f, a_env + 1.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_soulfire_phenex", "Soulfire Phenex", "ENVIRONMENT & NATURE",
                "44 HP skeletal bird-of-prey with a blazing hollow-ribcage soulfire wisp, 3-block Soul Wither breath cone, and soul-storm flight surge.",
                "Overview & Description:\n" +
                "A hostile 44 HP (22 hearts, 4 Armor) demonic skeletal bird-of-prey native to Soulfire Fjords and Ash Canyons, built from bleached ivory bone with twin V-crown horns, a hooked raptor beak, 3-jointed fanned bone wings, a 5-feather skeletal tail fan, and a see-through 360-degree hollow ribcage housing a blazing cyan-blue soulfire wisp.\n\n" +
                "Flight Lifecycle, Soulfire Breath & Storm Surge:\n" +
                "▪ Ledge Launch & Cavern Soaring: Hops agilely on skeletal talons when perched, launches off ledges in an explosive burst of blue flame, soars through cavern vaults trailing cyan-blue soulfire particles, and flares its bone wings and tail fan to airbrake onto perches.\n" +
                "▪ 3-Block Soulfire Breath Cone: Breathes blue soulfire in a 3-block cone either in a diving aerial swoop or a grounded predatory lunge, dealing 6.0 damage, igniting prey, and afflicting targets with Soul Wither.\n" +
                "▪ Soul Sand Storm Surge & Death Gutter-Out: Flies significantly faster during soul sand storms and in windy nether/soul/ash biomes. Upon defeat, its ribcage soulfire wisp flares brightly once and gutters out completely inside the collapsing bleached skeleton.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Offering Soul Sand, Soul Soil, Soul Torches, or Blaze Powder stokes its ribcage wisp to shed a fire-resistant Phenex Ember-Feather on cooldown, and defeating one drops 1-2x Phenex Ember-Feathers and 2-4x Average Soulfire Essence (Medium Soulfire Materia piece; attuned to Soulfire, Nether, and Undead Materia).",
                "env_fauna", 1, new ItemStack(ModItems.PHENEX_EMBER_FEATHER.get()),
                580f, 0.0f, a_env + 1.14f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_arachne", "Void Arachne", "ENVIRONMENT & NATURE",
                "40 HP wall-climbing Void spider-priestess with 3-second rooting silk nets, 6-damage venomous obsidian fangs, and portal-slit blink dodges.",
                "Overview & Description:\n" +
                "A hostile 40 HP (20 hearts, 4 Armor) mythological spider-humanoid weaver native to Rift Flats and Basalt Delves, uniting an 8-legged Nether-obsidian arachnid body and jointed front fangs with a midnight-indigo robed Void Priestess upper torso, flared wizard bell-sleeves, and six glowing magenta slit eyes.\n\n" +
                "Wall Skittering, Silk Nets & Portal Blinking:\n" +
                "▪ Wall Climber & Ruin Weaver: Skitters across cavern floors, climbs vertical walls effortlessly, ignores cobwebs, and nests near obsidian and Nether portal ruins while weaving Void silk between her hands.\n" +
                "▪ Rooting Void Silk Net & Fang Clamp: Hurls a taut Void silk net that snares prey in place for 3 seconds, then lunges or blinks in to clamp with her venomous obsidian fangs for 6.0 damage plus Poison.\n" +
                "▪ Dimensional Portal Blink: Compresses into a thin vertical portal slit and tears back open nearby to dodge incoming projectiles and counter-attacks, unless anchored by a nearby Spatial Phase Anchor.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Offering String, Ender Pearls, or Chorus Fruit barters for a fire-resistant Void Web Spindle on cooldown, and defeating one drops 1-3x Void Web Spindles and 2-4x Average Void Essence (Medium Void Materia piece; attuned to Void, Nether, and Umbral Materia).",
                "env_fauna", 1, new ItemStack(ModItems.VOID_WEB_SPINDLE.get()),
                600f, 0.0f, a_env + 1.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_ash_barrow_gnome", "Ash Barrow-Gnome", "ENVIRONMENT & NATURE",
                "30 HP squat slate canyon spirit with above-ground stone-hat cairn disguise, gravel-to-bone-dust grinding, and a 5-damage shovel-claw swipe.",
                "Overview & Description:\n" +
                "A neutral 30 HP (15 hearts, 6 Armor) squat humanoid slate spirit native to Ash Canyons and Skeleton Canyons, featuring a braided stone beard, heavy three-clawed excavator shovel pincers, a glowing purple Barrow Rune-Stone recessed into its back, and a wide ash-dusted tiered stone slab hat.\n\n" +
                "Cairn Disguise, Gravel Grinding & Defense:\n" +
                "▪ Stone-Hat Cairn Disguise: Waddles slowly across canyon floors and tucks its arms and legs beneath its wide stone hat like a slate gravel cairn (halving incoming damage while tucked), strictly staying above ground without burrowing into solid blocks.\n" +
                "▪ Gravel-to-Bone-Dust Grinding: Scoops up nearby Gravel or Coarse Gravel (or Gravel handed/tossed to it by travelers) and grinds it beneath its stone beard into 1-2x Bone Dust (Bleached Bone Meal).\n" +
                "▪ Excavator Shovel Swipe: If provoked, pops out of its cairn disguise and swipes with its heavy stone shovel-claw arm for 5.0 damage and strong knockback.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Feeding Gravel, Coarse Gravel, or Flint by hand coaxes the Gnome to grind out bone dust and shed a Barrow Rune-Stone on cooldown, while defeating one yields 1x Barrow Rune-Stone, 1-2x Gravel blocks, and 2-3x Average Barrow Essence (Medium Barrow Materia piece; attuned to Barrow, Earth, and Undead Materia).",
                "env_fauna", 1, new ItemStack(ModItems.BARROW_RUNE_STONE.get()),
                620f, 0.0f, a_env + 1.26f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_orthrus_magma_beast", "Orthrus Magma-Beast", "ENVIRONMENT & NATURE",
                "50 HP dire two-headed magma hound with bounding gallop charges, an 8-fire-damage double-bite pounce, Left-Right snap combos, and magma-block speed.",
                "Overview & Description:\n" +
                "A hostile 50 HP (25 hearts, 6 Armor) mount-scale two-headed magma hound native to Magma Caverns and Ash Canyons, built from volcanic charcoal-basalt split by a blazing X-shaped molten chest nexus and crowned with two diverging horned wolf skulls and a flame-shard brush tail.\n\n" +
                "Bounding Charge, Twin Jaws & Magma Speed:\n" +
                "▪ Trot, Bounding Gallop & Magma Surge: Trots across volcanic stone and breaks into a ferocious bounding gallop when charging prey. Completely immune to fire and lava, regenerating Speed II and health whenever treading on Magma Blocks or wading in lava.\n" +
                "▪ Igniting Double-Bite Leap & Snap Combo: Coils low and pounces forward to slam both horned jaws shut for 8.0 fire damage and 5s ignition, or lashes out in close quarters with an alternating Left-then-Right twin-jaw snap combo.\n" +
                "▪ Subterranean Twin Howl: Throws both heads skyward in a fiery subterranean howl that rallies nearby Orthrus packmates with bounding speed.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Offering Magma Cream or Cooked Meats appeases both heads briefly to shed a fireproof Magma Orthrus Pelt on cooldown, and defeating one drops 1-2x Magma Orthrus Pelts and 2-4x Average Magma Essence (Medium Magma Materia piece; attuned to Magma, Nether, and Earth Materia).",
                "env_fauna", 1, new ItemStack(ModItems.MAGMA_ORTHRUS_PELT.get()),
                640f, 0.0f, a_env + 1.32f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_ash_cinder_wisp", "Ash-Cinder Wisp", "ENVIRONMENT & NATURE",
                "20 HP passive magma-core Will-o'-Wisp orbited by charcoal flakes that dances around torches and lanterns and puffs 2s blinding ash when disturbed.",
                "Overview & Description:\n" +
                "A passive 20 HP (10 hearts) hovering Will-o'-Wisp native to Soulfire Fjords and Ash Canyons. Its cracked spherical magma core glows warmly at Light Level 13-15 while three striated charcoal-and-ember flakes and three diamond cinder sparks counter-orbit in midair.\n\n" +
                "Light Curiosity & Ash Puff Defense:\n" +
                "▪ Magma & Fissure Drift: Floats peacefully above magma pools, lava seams, and ash fissures, completely immune to fire, lava, and fall damage.\n" +
                "▪ Torch & Lantern Hover Dance: Curiously drawn to placed or handheld Torches, Lanterns, and Braziers, spiraling around them in a moth-like flutter dance.\n" +
                "▪ Disturbed Ash Puff Spray: Never deals damage, but if struck or rushed without a calming light, flings its charcoal flakes wide to puff a cloud of ash that blinds disturbers for 2 seconds while drifting away.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Stoking a wisp with Coal, Charcoal, or Blaze Powder heals its spark, clears Darkness/Blindness, grants brief Fire Resistance, and sheds a Cinder Wisp Core on cooldown, while defeating one drops 1x Cinder Wisp Core and 2-3x Average Magma Essence (Medium Magma Materia piece; attuned to Magma, Nether, and Radiant Materia).",
                "env_fauna", 1, new ItemStack(ModItems.CINDER_WISP_CORE.get()),
                660f, 0.0f, a_env + 1.38f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_soul_sand_hydra", "Soul-Sand Hydra", "ENVIRONMENT & NATURE",
                "105 HP three-headed soul-sand draconic Hydra with soul-sand submerge ambushes, cascading 10-damage Wither bites, sweeping soulfire breath, and 3-way spell volleys.",
                "Overview & Description:\n" +
                "A hostile 105 HP (52.5 hearts, 8 Armor) four-legged draconic Hydra native to Soulfire Fjords and Ash Canyons, sculpted from spiral-carved soul-sand blocks with a 6-segment barbed tail and three horned S-curved dragon heads glowing with cold blue soulfire.\n\n" +
                "Soul-Sand Ambush & Triple-Head Combat:\n" +
                "▪ Soul-Sand Submerge Ambush: Glides effortlessly across Soul Sand without slowing, crouching low into soft soul sand to hide before erupting upward in a blinding sand-and-soulfire lunge when prey approaches.\n" +
                "▪ Cascading Triple-Head Wither Bite: Snaps Left, Right, and Center jaws in rapid sequence for 3 + 3 + 4 = 10.0 total damage and Wither.\n" +
                "▪ Sweeping Soulfire Breath & Volley: Sweeps all three maws in a cold-blue soulfire breath cone or charges its throat glands to hurl a 3-way volley of Soulfire Orbs.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Sneaking to offer Soul Sand, Soul Soil, or a Ghast Tear to an unaggroed Hydra coaxes it to shed a Hydra Soul-Gland on cooldown, while defeating one drops 1x Hydra Soul-Gland, 1-3x Soul Sand, and 3-4x Strong Soulfire Essence (Large Soulfire Materia piece; attuned to Soulfire, Nether, and Undead Materia).",
                "env_fauna", 1, new ItemStack(ModItems.HYDRA_SOUL_GLAND.get()),
                680f, 0.0f, a_env + 1.44f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_void_shadow_gargoyle", "Void Shadow-Gargoyle", "ENVIRONMENT & NATURE",
                "40 HP crying-obsidian cathedral sentinel that perches on obsidian, dives rapidly, screeches for 4 shock damage, and blinks through purple Void slits.",
                "Overview & Description:\n" +
                "A hostile 40 HP (20 hearts, 8 Armor) cathedral-style Rift Sentinel native to Rift Flats and Basalt Delves, carved from crying obsidian veined with glowing portal-purple streaks and winged with neon-magenta scalloped bat membranes.\n\n" +
                "Obsidian Perching, Screech Dive & Void Blink:\n" +
                "▪ Obsidian Perch & Rapid Dive: Seeks out elevated Obsidian, Crying Obsidian, and Void Stone blocks to perch on with cloaked wings, launching into rapid diving flight when prey approaches.\n" +
                "▪ Shockwave Screech & Blink Behind: Unleashes a piercing 4.0-damage shock screech into a diving claw-and-talon swoop, then blinks directly behind its target.\n" +
                "▪ Damage Rift Blink: Whenever struck (outside a Spatial Phase Anchor field), spirals into a vertical purple Void portal slit and erupts from a new angle.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Sneaking to offer Crying Obsidian or an Ender Pearl to an unaggroed perched sentinel sheds an Obsidian Gargoyle Wing on cooldown, while defeating one drops 1x Obsidian Gargoyle Wing and 2-4x Average Void Essence (Medium Void Materia piece; attuned to Void, Earth, and Umbral Materia).",
                "env_fauna", 1, new ItemStack(ModItems.OBSIDIAN_GARGOYLE_WING.get()),
                580f, 0.0f, a_env + 1.50f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_barrow_wight_golem", "Barrow Wight Golem", "ENVIRONMENT & NATURE",
                "120 HP crypt-stone sentinel disguised as a compact stone block until approached within 5 blocks, wielding a 12-damage column slam and 10-damage soulfire burst.",
                "Overview & Description:\n" +
                "A hostile 120 HP (60 hearts, 10 Armor) Crypt Sentinel native to Soulfire Fjords and Ash Canyons, built from chiseled dark crypt-stone masonry wrapped in glowing blue lichen around an open chest vault housing a spinning cyan soul-stone core.\n\n" +
                "Crypt-Stone Block Disguise & Sentinel Strikes:\n" +
                "▪ 5-Block Crypt-Stone Block Ambush: Folds its head, legs, and runic column arms tightly inward to rest as a sealed crypt-stone block until an explorer enters its 5-block range, then roars awake.\n" +
                "▪ Crushing Double-Fist Column Slam: Swings both massive stone column fists overhead and smashes the ground for 12.0 damage and heavy knockback.\n" +
                "▪ Open-Chest Soulfire Shockwave: Compresses its spinning chest core and flings its arms wide to unleash a 10.0-damage radial soulfire shockwave.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Sneaking to offer Stone Bricks or Soul Sand to an unaggroed sentinel repairs its masonry and sheds a Runic Crypt Stone on cooldown, while defeating one drops 1x Runic Crypt Stone, 2-4x Stone Bricks, and 3-4x Strong Soulfire Essence (Large Soulfire Materia piece; attuned to Soulfire, Barrow, and Earth Materia).",
                "env_fauna", 1, new ItemStack(ModItems.RUNIC_CRYPT_STONE.get()),
                600f, 0.0f, a_env + 1.56f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_obsidian_scorpioid", "Obsidian Scorpioid", "ENVIRONMENT & NATURE",
                "60 HP basalt-climbing crying-obsidian scorpion with 6-damage pincer clamps, 4-fire-damage igniting magma tail stings, and full lava immunity.",
                "Overview & Description:\n" +
                "A hostile 60 HP (30 hearts, 10 Armor) Lava Beast native to Magma Caverns and Basalt Delves, built from chipped crying-obsidian plates veined with violet fissures, six columnar-basalt legs, massive serrated pincer claws, and an arched 6-segment molten magma stinger.\n\n" +
                "Basalt Wall Scaling, Pincer Clamp & Molten Sting:\n" +
                "▪ Basalt Climbing & Lava Immunity: Crawls in an alternating hexapod tripod gait, scales vertical basalt and obsidian cliffs effortlessly, and wades unharmed through lava pools.\n" +
                "▪ Serrated Pincer Clamp: Sweeps both pedipalps wide and slams its serrated pincer jaws shut for 6.0 damage, briefly clamping prey in place.\n" +
                "▪ Overhead Magma Tail Sting: Whips its 6-segment tail overhead like a spear to drive its white-hot magma stinger forward for 4.0 fire damage and 5s ignition.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Sneaking to offer Magma Cream or Crying Obsidian to an unaggroed Scorpioid sheds a Scorpioid Tail-Spike on cooldown, while defeating one drops 1x Scorpioid Tail-Spike and 2-4x Average Magma Essence (Medium Magma Materia piece; attuned to Magma, Void, and Nether Materia).",
                "env_fauna", 1, new ItemStack(ModItems.SCORPIOID_TAIL_SPIKE.get()),
                620f, 0.0f, a_env + 1.62f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_brimstone_wyvern", "Brimstone Wyvern", "ENVIRONMENT & NATURE",
                "135 HP lava-swimming and cavern-flying volcanic drake with an 8-damage bite, contact-exploding brimstone fireballs, and magma fire-recharging.",
                "Overview & Description:\n" +
                "A hostile 135 HP (67.5 hearts, 8 Armor) Lava Drake native to Magma Caverns and Ash Canyons, built from chiseled dark basalt scales crowned with glowing yellow brimstone dorsal crystals, blue-slate bat wings, digitigrade talons, and a 5-spike brimstone tail-paddle.\n\n" +
                "Lava Swimming, Cavern Flight & Magma Furnace:\n" +
                "▪ Lava Swimmer & Cavern Flyer: Glides swiftly through underground lava pools in a serpentine S-wave, stalks on digitigrade talons, and launches from ledges to patrol high cavern vaults.\n" +
                "▪ Magma Jaw Bite & Explosive Fireballs: Snaps its serrated jaws for 8.0 damage on land or in diving swoops, and hurls sulfur-yellow brimstone fireballs that explode on contact.\n" +
                "▪ Magma Fire Recharge: Completely immune to fire, lava, and fall damage. Swimming in lava or standing on Magma Blocks recharges its internal furnace, boosting its fire damage and fireball blast radius.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Sneaking to offer Magma Cream, Blaze Powder, or a Lava Bucket to an unaggroed Wyvern recharges its furnace and sheds a fireproof Wyvern Scale on cooldown, while defeating one drops 1x Wyvern Scale and 3-5x Strong Magma Essence (Large Magma Materia piece; attuned to Magma, Nether, and Air Materia).",
                "env_fauna", 1, new ItemStack(ModItems.WYVERN_SCALE.get()),
                640f, 0.0f, a_env + 1.68f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_obsidian_golem", "Obsidian Golem", "ENVIRONMENT & NATURE",
                "180 HP four-armed Nether sentinel colossus with a 15-damage quad-fist slam, 12-damage chest portal wave, and 4-arm projectile-deflecting shield wall.",
                "Overview & Description:\n" +
                "A hostile 180 HP (90 hearts, 12 Armor) four-armed Nether Sentinel native to Rift Flats and Basalt Delves, built from abyssal obsidian and stepped deepslate clamps veined with crying-violet fissures around a hollow obsidian chest cage housing a swirling purple Nether-portal singularity core.\n\n" +
                "Portal Ruin Guarding, Quad Slam & 4-Arm Shield Wall:\n" +
                "▪ Crushing Quad-Fist Column Slam: Raises all four heavy crying-obsidian arms overhead and smashes the ground for 15.0 damage and heavy knockback.\n" +
                "▪ Open-Chest Spatial Portal Wave: Compresses its chest singularity and flings all four arms into a wide X-spread to release a 12.0-damage radial spatial shockwave.\n" +
                "▪ 4-Arm Projectile Shield Wall: Snaps all four forearms across its hollow chest cage to completely block and ricochet incoming arrows and projectiles.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Sneaking to offer Crying Obsidian or Obsidian to an unaggroed sentinel mends its masonry and sheds a fireproof Obsidian Core on cooldown, while defeating one drops 1x Obsidian Core, 2-4x Obsidian blocks, and 4-6x Strong Void Essence (Large Void Materia piece; attuned to Void, Nether, and Earth Materia).",
                "env_fauna", 1, new ItemStack(ModItems.OBSIDIAN_CORE.get()),
                660f, 0.0f, a_env + 1.74f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_soulfire_djinn", "Soulfire Djinn", "ENVIRONMENT & NATURE",
                "50 HP hovering cobalt soulfire efreet with high-speed soulfire-wake gliding, cupped-palm Soul Wither fireballs, and non-solid fence/iron-bar phasing.",
                "Overview & Description:\n" +
                "A hostile 50 HP (25 hearts, 4 Armor) legless Desert Efreet native to Soulfire Fjords and Silica Dunes, built from cobalt-blue soulfire blocks bound in an 8-segment rune-etched antique brass locking collar and bronze wrist cuffs, trailing flickering soulfire flames cupped in both hands.\n\n" +
                "Aerial Desert Gliding, Cupped-Palm Fireballs & Bar Phasing:\n" +
                "▪ High-Speed Soulfire Glide: Hovers low over dunes and fjords or launches into a forward-pitched aerial glide, trailing blue soulfire embers.\n" +
                "▪ Cupped-Palm Soulfire Fireball: Cups both hands together in front of its chest to conjure a blazing soulfire orb, then thrusts both palms forward to hurl it for 6.0 damage plus Soul Wither.\n" +
                "▪ Non-Solid Block Phasing: Compresses its smoke-and-flame ribs and vortex tail laterally to slip straight through fences, iron bars, glass panes, grates, and walls, while solid blocks still bar its passage.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Sneaking to offer Soul Sand, Soul Soil, Gold Ingots, or Copper Ingots to an unaggroed Djinn calms its bindings and sheds a Brass Djinn Collar on cooldown, while defeating one drops 1x Brass Djinn Collar and 2-4x Average Soulfire Essence (Medium Soulfire Materia piece; attuned to Soulfire, Arid, and Nether Materia).",
                "env_fauna", 1, new ItemStack(ModItems.BRASS_DJINN_COLLAR.get()),
                680f, 0.0f, a_env + 1.80f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_brimstone_chimera", "Brimstone Chimera", "ENVIRONMENT & NATURE",
                "135 HP three-headed volcanic beast (lion, shoulder goat, and viper tail) with bounding gallops, 12-damage triple strikes, and twin-maw magma breath.",
                "Overview & Description:\n" +
                "A hostile 135 HP (67.5 hearts, 8 Armor) three-headed Lava Beast native to Magma Caverns and Ash Canyons, featuring a tawny-golden lion body with mahogany-russet mane, an ashy-slate basalt-horned goat head on its right shoulder, and an overhead 7-segment olive viper snake tail.\n\n" +
                "Bounding Gallop, Triple Strike & Twin-Maw Magma Breath:\n" +
                "▪ Fast Prowl & Bounding Gallop: Patrols near lava lakes in a feline prowl and charges prey in a bounding quadrupedal gallop.\n" +
                "▪ 12-Damage Triple-Head & Claw Assault: Rears up to slash with its foreclaws (4.0 damage) before its lion, goat, and overhead viper tail strike together (8.0 fire + necrotic venom damage, 12.0 total).\n" +
                "▪ Sweeping Magma-Ember Breath & Lava Recharge: Immune to fire and lava; wading in lava pools recharges its twin molten lion and goat maws so they sweep wide torrents of magma-ember fire (12.0 total damage).\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Sneaking to offer Magma Cream, Blaze Powder, or raw meat to an unaggroed Chimera sates all three heads and sheds a Chimera Venom-Gland on cooldown, while defeating one drops 1x Chimera Venom-Gland and 3-5x Strong Magma Essence (Large Magma Materia piece; attuned to Magma, Chimera, and Blight Materia).",
                "env_fauna", 1, new ItemStack(ModItems.CHIMERA_VENOM_GLAND.get()),
                580f, 0.0f, a_env + 1.86f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_obsidian_wendigo", "Obsidian Wendigo", "ENVIRONMENT & NATURE",
                "105 HP towering skeletal forest fiend that turns completely invisible below Light Level 4, climbs tree trunks, rakes for 8 damage, and freezes prey with Slowness V.",
                "Overview & Description:\n" +
                "A hostile 105 HP (52.5 hearts, 6 Armor) towering skeletal Forest Fiend native to Blighted Copse and Petrified Wood, crowned with a weathered bleached deer skull and wide-swept dark obsidian-indigo antlers etched with glowing void-purple and neon-magenta fear runes.\n\n" +
                "Shadow Invisibility, Trunk Climbing & Terror Howl:\n" +
                "▪ Shadow Stalking (< Light 4): Turns completely invisible whenever local light drops below Level 4, creeping in a hunched marionette stalk, bursting into a feral sprint, and scrambling hand-over-hand up tall tree trunks.\n" +
                "▪ 8-Damage Obsidian Claw Rake: Twists its spine to rip and cross-rake targets with its long skeletal bone claws for 8.0 damage.\n" +
                "▪ Bone-Chilling Terror Howl: Clutches its skull and arches backward in a convulsing howl that freezes nearby targets in terror with Slowness V for 2 seconds.\n\n" +
                "Harvest & Materia Affinity:\n" +
                "Sneaking to offer Bone, Bone Blocks, Rotten Flesh, or Obsidian to an unaggroed Wendigo sheds a Wendigo Skull-Plate on cooldown, while defeating one drops 1x Wendigo Skull-Plate and 3-4x Strong Barrow Essence (Large Barrow Materia piece; attuned to Barrow, Void, and Undead Materia).",
                "env_fauna", 1, new ItemStack(ModItems.WENDIGO_SKULL_PLATE.get()),
                600f, 0.0f, a_env + 1.92f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_grot", "Grot", "ENVIRONMENT & NATURE",
                "Living Materia slime creature with inherited genetics, tactical pack fusion, taming, and full-typing ranged spell bolts.",
                "Overview & Description:\n" +
                "Grots are adaptable Materia slime creatures found across nearly every biome in the world, naturally attuning their gelatinous bodies to local regional Materia currents.\n\n" +
                "Genetics, Taming & Pack Behavior:\n" +
                "▪ Inherited Traits: Each Grot carries natural Size, Scale, Strength, Materia potency, Speed, Intelligence, Friendliness, Purity, Fertility, Cohesiveness, and a Ranged Spell trait that can be passed down through breeding.\n" +
                "▪ Tactical Fusion & Pack Medics: Wounded or battling wild Grots of matching size can fuse together into a larger, stronger hybrid typing. Smart Nature, Overgrowth, Spore, Oasis, Vitae, Aura, Spring, Genesis, Celestial, Empyrean, and Apotheosis Grots also act as Combat Medics—healing injured packmates in melee or firing soothing restoration bolts from afar.\n" +
                "▪ Taming & Riding: Feeding a Grot matching Essence raises its Friendliness, eventually taming it and allowing friendly, intelligent Grots to be ridden.\n\n" +
                "Harvest & Drops:\n" +
                "Drops Weak, Average, or Strong Essence matching its Materia typing (scaled by Purity) along with Slimeballs from small Grots.",
                "env_fauna", 1, new ItemStack(Items.SLIME_BALL),
                620f, 0.0f, a_env + 1.98f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_grot_ranged_combat", "Grot Ranged Spell Effects", "ENVIRONMENT & NATURE",
                "Every Grot typing with the Ranged trait hurls custom 3D spell projectiles with elemental status effects and reactions.",
                "Overview & Description:\n" +
                "Whenever a Grot spawns or is bred with the Ranged trait, it casts sculpted, glowing pixel-art 3D spell projectiles with spinning filigree collars, elemental ribbon wakes, and rune bursts tailored to its exact Materia typing—mirroring Spellcrafting projectile signatures while scaling with the Grot's Size, Purity, Strength, and Materia stats.\n\n" +
                "Signature Typing Effects:\n" +
                "▪ Primordial & Elemental Typings: Air spirals deflect arrows and launch targets skyward; Water, Storm, Flow, and Oasis drench foes and douse flames; Nature, Overgrowth, and Growth snare targets in briar roots; Earth and Barrow shred armor with stone spikes and boulders; Frozen, Glacial, Taiga, and Rime build deep frostbite and glaze water; Nether, Magma, and Pyre hurl blazing meteors and unquenchable wildfire; Radiant, Dawn, Aureole, and Aurora reveal invisible foes and smite undead; Umbral, Vesper, and Shadow fire silent blinding darts; Undead, Blight, Soulfire, Wraith, and Miasma inflict Wither, Poison, or soul-leech; Void, Abyss, Null, and Singularity pull or blast targets with gravity spheres; Arid and Dust blind foes and erode armor; Lightning and Static stun and arc chain shocks across wet or grouped enemies.\n" +
                "▪ Vital, Catalyst, Secret & Higher Fusions: Vitae, Spring, and Genesis mend nearby packmates; Blood and Entropic siphon health with Bleeding; Amber encases targets in sticky resin; Mirage scrambles vision; Prismatic and Echo ricochet off walls and enemies; Radiant Fire, Umbral Water, and Equinox trigger steam-cavitation bursts; and Apex, Eschaton, Singularity, Resonance, and Conceptual Fragment Grots unleash their own specialized time, gravity, kinetic, and elemental spell bolts without damaging terrain.",
                "env_grot", 2, new ItemStack(ModItems.SPELL_GEM.get()),
                740f, 0.0f, a_env + 1.98f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_veil_fox", "Veil Fox", "ENVIRONMENT & NATURE",
                "Playful teleporting Void & Umbral fox with afterimage decoys, patient crouch-taming, pack games, and harmonic chorus singing.",
                "Overview & Description:\n" +
                "Veil Foxes (28 HP) are curious, intelligent Void- and Umbral-attuned foxes native to shadowy fjords, ridges, and Mirage pine glades. When startled, they dart across short distances in a shimmer of portal motes and leave fleeting illusory afterimages behind.\n\n" +
                "Patient Taming, Void Pocket & Pack Chorus:\n" +
                "▪ Progressive Crouch-Taming & Mirage Pollen: Feeding Mirage Pollen calms wild Veil Foxes, while crouching motionless nearby builds trust across five stages until they accept a Veil Shard or Essence to tame. Deeply bonded Veil Foxes can ride on their owner's shoulder (granting Resistance I), store an item stack inside their personal Void Pocket, fetch thrown toys and monster loot, alert against unseen monsters, and bring small gifts.\n" +
                "▪ Playful Pack Games & Harmonic Singing: Wild and friendly Veil Foxes play Blink-Tag, Hide-and-Seek, Essence Hot-Potato, Leapfrog, King-of-the-Hill, and Mirror Poses, curl up beside sleeping owners, cleanse debuffs from packmates, and gather at night to sing synchronized harmonic choruses—learning nine mystical melodies plus seven rare secret easter-egg songs once they hear a playing Jukebox (or when given certain famous Name Tags).",
                "env_fauna", 1, new ItemStack(ModItems.VEIL_SHARD.get()),
                640f, 0.0f, a_env + 2.04f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_aegis_rose", "Aegis Rose", "ENVIRONMENT & NATURE",
                "A crystalline blue sapphire rose with metallic silver thorns.",
                "Overview & Description:\n" +
                "A radiant rose with crystalline blue sapphire petals and sharp metallic silver thorns growing along its stem.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns in Aegis Meadows and Aegis Orchards. Emits a soft ambient luminescence (Light Level 6).\n\n" +
                "Crafting Uses:\n" +
                "Drops Aegis Rose Petals, used in crafting Aegis-Reinforced Plating, Iron Skin Potions, and protective wards.\n\n" +
                "Special Properties:\n" +
                "Protects nearby soil from corruption and radiates defensive Materia currents.",
                "hub_environment", 1, new ItemStack(ModItems.AEGIS_ROSE_PETALS.get()),
                320f, 0.0f, a_env - 0.10f, false
        ));

        ALL_NODES.add(new CodexNode(
                "env_amber_nectar_blossom", "Amber Nectar Blossom", "ENVIRONMENT & NATURE",
                "A warm golden cup flower seeping glowing amber nectar.",
                "Overview & Description:\n" +
                "An exotic chalice-shaped flower with warm sienna-amber petals that continuously pools and seeps glowing nectar.\n\n" +
                "Origin & Obtaining:\n" +
                "Spawns in Amber Groves and Golden Savannas. Emits ambient golden luminescence (Light Level 5).\n\n" +
                "Crafting Uses:\n" +
                "Harvested for Amber Nectar Cups and viscous Amber Nectar Dewdrops, used in crafting Amber Adhesive sticky seals and alchemical nourishment.\n\n" +
                "Special Properties:\n" +
                "Slowly regenerates glowing nectar dew drops over time.",
                "hub_environment", 1, new ItemStack(ModItems.AMBER_NECTAR_CUP.get()),
                320f, 0.0f, a_env + 0.10f, false
        ));

        // ==========================================
        // 7. MAGIC (Purple Ring)
        // ==========================================
        ALL_NODES.add(new CodexNode(
                "hub_magic", "MAGIC", "MAGIC",
                "Magic Circles, Magic Circuits, Spellcrafting, and Astral Signs.",
                "Overview & Description:\n" +
                "Master runic symbolism, chalk footprints, magic circle rituals, and active spellcrafting.\n\n" +
                "Origin & Obtaining:\n" +
                "Unlocked through Runic Scribing and Shimmering Focus crafting.",
                null, 0, new ItemStack(Items.ENCHANTED_BOOK),
                180f, 0.0f, a_magic, true
        ));

        ALL_NODES.add(new CodexNode(
                "magic_rituals", "Runic Rituals & Chalk", "MAGIC",
                "Chalk tiers and Elder Futhark runes.",
                "Overview & Description:\n" +
                "Magic Circles drawn on the ground using 4 Chalk Tiers combined with Elder Futhark active runes.\n\n" +
                "Origin & Obtaining:\n" +
                "Scribed on stone surfaces using Scribed Chalk and Rune Stones.\n\n" +
                "Crafting Uses:\n" +
                "Used for high-tier transmutations, Materia Blessing synthesis, and focus inscription.",
                "hub_magic", 1, new ItemStack(Items.REDSTONE),
                280f, 0.0f, a_magic - 0.25f, false
        ));

        ALL_NODES.add(new CodexNode(
                "magic_spellcrafting", "Spellcrafting", "MAGIC",
                "Wands, foci, and active spellcasting.",
                "Overview & Description:\n" +
                "Channel elemental Materia into active spells using Shimmering Foci.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted using Arcanite Rods, Viscanite Cores, and active Essences.",
                "hub_magic", 1, new ItemStack(Items.BLAZE_ROD),
                280f, 0.0f, a_magic - 0.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_third_hand", "Arkanist's Third Hand", "MAGIC",
                "Utility summon gathering dropped items.",
                "Overview & Description:\n" +
                "A hovering spectral phantom hand that floats alongside the spellcaster.\n\n" +
                "Origin & Obtaining:\n" +
                "Inscribed into a Shimmering Focus using a Tier 2 Magic Circle.\n\n" +
                "Special Properties:\n" +
                "Autonomously gathers dropped items within 16 blocks, prioritizing items matching your hotbar.",
                "magic_spellcrafting", 2, new ItemStack(Items.SPECTRAL_ARROW),
                380f, 0.0f, a_magic - 0.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_lucky_day", "Arkanist's Lucky Day", "MAGIC",
                "Temporary offhand Looting/Fortune enchant.",
                "Overview & Description:\n" +
                "Enchants held offhand weapons and tools with temporary Fortune and Looting.\n\n" +
                "Origin & Obtaining:\n" +
                "Inscribed into a Shimmering Focus using a Tier 2 Magic Circle.\n\n" +
                "Special Properties:\n" +
                "Provides Looting III and Fortune III for 30 uses before safely dissipating.",
                "magic_spellcrafting", 2, new ItemStack(Items.GOLDEN_PICKAXE),
                380f, 0.0f, a_magic, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_dagger", "Arkanist's Dagger", "MAGIC",
                "Autonomous spectral blade seeking mobs.",
                "Overview & Description:\n" +
                "A glowing ether blade that orbits the caster before darting toward hostiles.\n\n" +
                "Origin & Obtaining:\n" +
                "Inscribed into a Shimmering Focus using a Tier 2 Magic Circle.\n\n" +
                "Special Properties:\n" +
                "Autonomously targets hostile mobs within 16 blocks, dealing elemental damage matching its active Materia.",
                "magic_spellcrafting", 2, new ItemStack(Items.DIAMOND_SWORD),
                380f, 0.0f, a_magic + 0.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_modular_architecture", "Modular Spell Assembly", "MAGIC",
                "5-Ring Concentric Spell Circle, 9 Trigger Conditions, 9 Pure Flow Modifiers, Point-of-Contact Multi-Cast, Forms, and Dual-Verb Effects.",
                "Overview & Description:\n" +
                "Every custom incantation in Entropica combines an Intent Prefix (Combat, Utility, or Misc), an independent Cast Count from Single Cast (1x) up to Octuple Cast (8x), an Outer Rim Travel Distance stop (0m, 8m, 16m, 24m, 32m, 48m, 64m, 96m, or 128m), a Trigger Condition (9 triggers: On-Entity-Hit, On-Block-Collision, Timed Fuse, Delayed Launch, On-Proximity, On-Release, Corpse Bloom, Self, or Self-Timed), one of the 9 pure Flow Modifiers (Normal, Bifurcation, Trifurcation, Omnication Dome, Leaping Chain, Satellite Orbit, Accelerated Fast, Deliberate Slow, or Void-Warp Relay), and 1 to 8 Sub-Spell Slots each containing a Delivery Form (40% of slot fuel), a Primary Core Effect (40% of slot fuel), and an optional Dual-Verb Secondary Core Effect (+100% slot fuel).\n\n" +
                "Travel Distance, Trigger Logic, Travel Mutations & Point-of-Contact Multi-Cast:\n" +
                "▪ Outer Rim Travel Distance Circle (0m to 128m): Spins along the outermost astrolabe rim of the Arcane Scribing Table across 9 stops—0m (0.75x Materia cost, instant point-blank discharge), 8m (0.85x), 16m Standard (1.00x default), 24m (1.15x), 32m (1.30x), 48m (1.60x), 64m (1.95x), 96m (2.60x), and 128m Horizon Reach (3.40x). Governs projectile/carrier flight range, Beam reach, Blink/Position Swap distance, Void-Warp reach, and ranged Glyph/Skyfall/Summon placement without inflating AoE blast size (Shift + Right-Click resets to 16m).\n" +
                "▪ Trigger Logic Ring: Pairs freely with any Flow Modifier—including On-Entity-Hit (with a 75% potency splash fallback if a shot hits terrain), On-Block-Collision (100% power on floors/walls), Timed Fuse (0.5s-15.0s mid-air split or surface detonation), Delayed Launch (anchors a glowing launch seal right where you stand and aim, then fires your spell along that saved direction after a 0.5s-15.0s countdown even after you walk away), On-Proximity (3m sensor), On-Release (hold-and-release compression up to +15% power), Corpse Bloom (3s death-mark), Self, and Self-Timed (30s/60s/120s).\n" +
                "▪ Void-Warp Travel Mutation Gate: Selecting Void-Warp Relay on the Flow Ring requires Void Materia or a Materia created with Void (Astral, Null-R, Null-U, Wraith, Penumbra, Abyss, Oblivion, Entropic, Cataclysm, Eschaton, Entropica, or Singularity) infused into the Flow Ring with Mutation: ACTIVE.\n" +
                "▪ Point-of-Contact Multi-Cast (I-VIII) & 25%/75% Billing: Every payload launched by your Flow Modifier casts all 1 to 8 slotted spells right at that payload's hit spot. Dynamic triggers and relays pay 25% upfront and 75% on trigger, refunding the 25% deposit back into your Orbis Cell after 5 seconds if a shot misses completely.\n" +
                "▪ Held + Quick-Tap Beams, Held Stream Cones & Next-Hit Touch Priming: Beam spells channel continuously from your hand toward your crosshair while holding Right-Click (billing in Materia/second, ticking 5x/sec with clean multi-ray timers and a 3.0s Burst Finisher on Tier 1-2 beams or a 5.0s-only Cataclysmic Finisher on Tier 3-6 & Catalyst beams) OR fire a clean single ray if quick-tapped and released early; Cone spells support both Instant 60° Fan blasts and continuous Held Stream flamethrower/deluge channeling. Touch/Strike spells prime your weapon or hand for 30 seconds (sheathable for free via Sneak + Cast, reserving the +15% Spellblade potency bonus strictly for Engraved Weapons/Tools, and discharging cleanly on both mob and block hits with 50% sweeping cleave splash); Mobile and Sneak-Anchored Auras pulse 2x/sec across all 63 Materia suites (up to 4 concurrent Auras with +25% escalating fuel drain); and omni-surface Floor/Wall/Ceiling Glyphs support Single-Use or Repeating Sentry (3 pulses, 2s re-arm, 60% potency), Tier 5+ permanent duration, and 50% multi-Materia disarm refunds.",
                "magic_spellcrafting", 1, new ItemStack(ModItems.SPELL_PARCHMENT.get()),
                460f, 0.0f, a_magic - 0.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_multi_materia_mutations", "Multi-Materia & Signature Mutations", "MAGIC",
                "Per-part Materia assignment across all 63 Materia suites, full Defender Lineage Advantage, and independent Signature Mutation switches.",
                "Overview & Description:\n" +
                "Every individual part of a spell—Flow, Form, Primary Effect, and Secondary Effect—can be bound to any of the 63 registered Materia suites (Air through Entropica, Chimera, Caprine Secrets Radiant-Fire, Umbral-Water & Equinox, plus Aureole & Vesper) and has an independent Mutation ON/OFF switch.\n\n" +
                "Crafting, Advantage & Casting:\n" +
                "▪ Mutation ON: Activates that Materia type's unique Signature Mutation on that specific part—including unlocking Void-Warp Relay on the Flow Ring when Void or any Void-created Materia (Astral, Null-R, Null-U, Wraith, Penumbra, Abyss, Oblivion, Entropic, Cataclysm, Eschaton, Entropica, or Singularity) is infused, and sustaining persistent protective rings on Satellite Orbit.\n" +
                "▪ Mutation OFF: Keeps clean baseline behavior while still using that Materia type for visual color, combat advantage, and fuel cost.\n" +
                "▪ Full Defender Lineage Advantage: Combat Damage and Restoration evaluate the defender's full parent-tree Materia lineage (+0.5x per point uncapped vs mobs, +1 both ways on mutual volatile clashes, 4.0x Tier 5 Divine Override with Terminus weak to Undead, and Tier 6 0.0x standard-element immunity / 5.0x Mirror Clash & Entropica Singularity supremacy).\n" +
                "▪ Materia-Specific Lock: Binding specific Materia types grants a 15% fuel efficiency discount across the spell.",
                "spell_modular_architecture", 2, new ItemStack(ModItems.SPELL_GEM.get()),
                550f, 0.0f, a_magic - 0.06f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_primordial_base_mutations", "Primordial Base Spell Mutations", "MAGIC",
                "Signature Flow, Form, and Core Effect mutations for all 12 Primordial Base Materia types.",
                "Overview & Description:\n" +
                "Enabling a part's Mutation switch while bound to any of the 12 Primordial Base Materia types transforms how that specific spell part behaves without overriding other parts of the spell.\n\n" +
                "Primordial Twelve Lineup:\n" +
                "▪ Air, Water, Nature & Earth: Corkscrew-weaving 3D Turbulence Spirals (+1 vs Earth, -1 vs Void, deflecting incoming hostile projectiles), +35% Aerodynamic Slipstream Flows (excluding Deliberate Slow), +35% Zephyr Gale Orbits (2.5m wind-shear pulses) & 1.5s lingering Sonic Leap Chain vacuum bridges, 8-pierce Jetstream Propulsion wind tunnels & surface-grounded vertical jetpacks, spherical Gust Shields (+30% speed, 50% projectile DR & Air affinity), primary-target 8m Concussive Uppercuts, +20%-speed Slipstream Shields (0.8s sprint bowling for 28% Materia damage, mobile or Sneak-anchored), 1.5s/step-off circular 3m Geyser Mine Air Trampolines (launching all entity types 14m up while cushioning friendly landings), exact 60° Howling Gales (extinguishing fires/campfires/candles across the full cone & deflecting incoming physical projectiles), 9s-45s scaling 6m-11m Tornado Vortices, golden-buff wind-blade / 6m updraft-gust / 12m-taunt non-damaging-gust Zephyr Eidolons, departure Vacuum Implosion blinks (sucking foes, items & projectiles inward with 1.2s Slowness II), zero-drop cobweb/leaf-clearing & root/mud-drying Aeration & Dehydration, and immediate milk-proof -40% stamina/attack-speed Hypoxia Suffocation Hexes; arcing 3D Hydro-Cannon Slugs (+1 vs Nether & mutual +1 clash vs Arid, -1 vs Frozen & Nature, impact-only circular 3m splash with 30% Harm splash, knockback, fire douse & farmland hydration), +0.6 Slow Viscous Fluid Mass (vs burning or true Nether/Fire/Magma foes) & soaking Riptide Undertow Chains, cobweb/fire/weed-slicing 8-pierce High-Pressure Hydro-Cutters (2x horizontal & vertical knockback on pre-soaked/swimming foes), uncapped circular Tidal Novas (cooling source Lava -> Obsidian & flowing Lava/Magma -> Cobblestone + clearing surface flora), primary-target 1.0s-stunning Crashing Breakers (+50% combat bonus vs burning or true Nether/Fire foes), 100% fire/lava-immune & 40% all-explosion-dampening Oceanic Shrouds (mobile or Sneak-anchored), circular 3s Whirlpool Geysers, exact 60° 12m+ Deluge Torrents (deflecting incoming physical projectiles & hydrating/dousing the full cone), 8s-36s scaling 8m-16m Monsoon Cloudbursts (healing friendly aquatic creatures & drowning true Nether/Fire mobs), deep-azure tendril / soaking-orb + passive fire-soil-care / first-hit 3.5s-blinding-pop Aqueous Eidolons, 2m/3m-splashing open-water Fluid Dissolution steps, copper oxidation & wax cleaning & dirt/grass->clay / sponge / concrete / magma->cobble Aqueous Elutriation, and immediate fire-quenching milk-proof 2x-Lightning/3x-Frozen Waterlogged Drowning Hexes; spiked 3D Thorned Briar Seeds (+1 vs Water & Earth, -1 vs Nether, Frozen & Umbral, Nature-advantage puncture & non-boss 2.0s vine root), hard-5m Leaping-Chain-only Entangling Briar Chains, ally-safe 8-pierce crop-growing & ally-mending Verdant Growth Rays (zero friendly-fire harm/hex on injured allies & peaceful wildlife), circular 6m+ Bramble Bloom Explosions (flinging foes back first, rooting non-bosses for 1.5s after 0.4s & carpeting the full blast in briars), primary-target 8s-Poison-II Toughness-shredding & Undead-corroding Poison Ivy Slashes (light 2.5s Poison I cleave splash), walking-blooming +30% true-foliage-speed Sylvan Mantles (tall grass/flowers while walking, clear-sky sunlight regen, unprovoked wildlife calm & Nature affinity, mobile or Sneak-anchored), circular 4m+ 3D wooden root-cage Overgrowth Snares, exact 60° Toxic Pollen Cones (with active 4.5s Poison II + Nausea lingering clouds), 6s-30s scaling 6m-14m Spore Tempests, lush-green lunging-briar / 1.0s-root+Poison-I Thorn-Dart / 35%-thorns spore-bursting Sylvan Eidolons, Tier 1-10 canopy/log-phasing Tree-Stepping (boosted range near living foliage & 30s Flowering Azalea departure bush), living-Oak-Wood & 6-sapling Botanical Synthesis, and immediate 0-damage milk-proof 20%/35%/50%-Toughness-shredding Silencing Spore Hexes; terrain-hugging 3D Quake Spires (+1 vs Void, -1 vs Air, temporary 4s Pointed Dripstone spike & 2-2.5 armor shred), Slow-Flow-only +0.4 Dense Tectonic Mass (3.0+0.35*tier armor shred for 8s, with 1.0x unpenalized non-Slow Earth flows), metal-only Magnetite Tractor Beams (pulling metallic items, raw/metallic ores & metal-armored foes + Tier 2+ exposed ore mining), 12-pillar Stone Ring Rampart bunkers (around caster or downrange impact center pushing nearby mobs safely clear), pure Earth-converting primary-target Seismic Impacts (armor shred & knockdown), exact 0.50x-Void / 1.50x-Air +2-Toughness / 50%-KB-resist Earth Defensive Attunements (mobile or Sneak-anchored), circular underfoot-erupting 4-armor-shredding Tectonic Impalement Spikes, exact 60° 6m-push 1.5s-Blindness loose-dirt/sand/gravel-only Sand & Gravel Flurries, 6.0s-13.2s scaling circular Meteorite Shrapnel Barrages, fortified (+25% HP, +8 Armor, +2 Toughness) armor-shredding Tectonic Eidolons (melee-only taunt & death shrapnel exclusive to Decoy), Tier 1-10 wall-phasing Burrow Steps (+25% range boost through/onto stone & soil), 4-sand/gravel->1-sandstone & Mossy-Cobble/Cobbled-Deepslate/Red-Sand Lithic Compaction, and immediate 0-damage milk-proof 5/7.5/10-armor-shredding exact 2.0x-Earth Sundering Hexes.\n" +
                "▪ Frozen, Nether, Radiant & Umbral: Aerodynamic zero-drop 3D Glacial Ice-Shards (+1 vs Water, -1 vs Nether & Undead, 60% slow for 3s & Water->Packed Ice / Lava->Obsidian freeze), Slow-Flow-only +0.4 Permafrost Creep (vs Water & permanent Blue Ice water freezing), progressive-slow Absolute-Zero Cryo-Rays (3.0s dry / 1.0s-1.5s wet freeze-stasis, 1.0s boss stasis cap & walkable Ice/Obsidian bridges), circular 6m Frost Nova Bursts (exact 2.0s real temporary Ice block world encasement on grounded foes, exact 60% airborne slow & surface water/lava freeze), 1.5s real temporary Ice block world-encasing Flash-Freeze Stasis strikes, exact -30% attack-speed Glacial Spikes Retaliation wards (mobile or Sneak-anchored), temporary non-destructive 3x3x3 collapsing Glacial Pitfalls (exact 50% slow + frost chill, cleanly restoring original terrain blocks afterward), 10m Hoarfrost Flash-Freeze cones (freezing source & flowing Water/Lava into Packed/Blue Ice & Obsidian bridges + permanent natural-melting Snow layers & exact 50% slow), full-radius tier-scaled falling 3D Colossal Glacial Monolith spires (leaving permanent Blue/Packed/Regular Ice monuments), cyan-frost 3-hit-freezing Agent / exact-60%-slow icicle Sentry / destruction-only spherical-4m-shatter Decoy Glacial Eidolons, 3x3 water-freezing Frostwalker Stasis blinks (destruction-only shatter statue decoy), universal breakable-block Silk Touch & Permafrost Transmutes (1 Snow Block / 8 Snow layers / 4 Snowballs -> Packed Ice & Lava Bucket -> Obsidian + empty Bucket), and immediate 0-damage milk-proof exact-60%-slow sprint-locking +50%/+75%/+100%-blunt-shatter Permafrost Stasis Hexes; molten 3D Netherfire Comets (+1 vs Frozen, -1 vs Water, all-furnace-recipe item smelting, water/ice melting & ground/low-air temporary fire), Leaping-Chain-only 6s crossing-hostile Arcing Fire-Whip Chains, Orbis-Cell-only Nether Tendril Tethers (recharging Nether Materia fuel proportional strictly to actual damage dealt, zero player HP heal, lighting campfires/candles & melting water/ice), hostile-targeted circular 6m Hellfire Ring Shockwaves, weapon-synergy Cauterizing Cleave & Auto-Smelt strikes (6.0s unquenchable Netherfire on primary & cleave targets, cooking meat & pre-smelting held raw ores across full mob/player inventories strictly on kill), exact 0.50x-Frozen / 1.50x-Water lava-swimming Immolation Shrouds (100% fire/lava/magma immunity, 5s melee ignition & ice/snow melting, mobile or Sneak-anchored), contained non-spilling 4s 3x3 real-Lava Magma Puddle Traps (exact 65% slow, permanently solidifying into leg-trapping Obsidian), hostile-targeted recoiling Combustion Backdraft cones, 6.0s-13.2s tier-scaled circular Brimstone Meteor Rains (water vaporization & item auto-smelting), dashing-claw / ballistic magma-mortar / wicker-effigy Infernal Eidolons, 5s 3x3 departure-fire-pool & circular 3.5m arrival-blast Thermal Pop blinks, virtual Fortune I-IV ore-smelting & plank/log-charring Thermal Pyrolysis (sand->glass, clay->bricks, water steam & TNT priming), and immediate milk-proof underwater-burning regen-locking 30%/45%/60%-armor-melting Hellfire Sear Hexes (cleansed strictly via Water/Restoration magic or caster defeat); zero-pierce spherical-16m Homing Dawn Stars (+1 vs Undead, -1 vs Umbral, banking onto the lowest-HP Undead within a 16m sphere & detonating on first impact), Leaping-Chain-only 5s anti-stealth Prismatic Starlight Chains (stripping Invisibility & Umbral shrouds), Tier 1+ Blue-Ice-melting bloom-rendered Solar Thermal Lances (melting all Ice/Packed/Blue/Frosted Ice & Snow, igniting Phantoms, smiting Undead, dealing 65% Radiant heat to living hostiles & stripping Invisibility cleanly), circular 6m+ monster-blinding Supernova Flashbangs (full Undead smite, 55% living-hostile damage & 4s Blindness + Weakness on all hostile monsters), weapon-synergy +50%-Undead Holy Smite & Daylight Ignition strikes (7s radiant fire on primary & cleave Undead, disintegrating drops into Starlight Flakes strictly on killing blows), exact 0.50x-Undead / 1.50x-Umbral Enderman-calming Pacification Shrouds (pacifying neutral mobs & refreshing allies in Sneak-Anchored fields), circular 3.0s 12-beam Single/Repeating Sunburst Confinement Sigils (exact 3.0s Blindness, full Undead smite & 45% living-hostile damage), exact 60° Cleansing Mist Cones (ally heal, front friendly debuff cleanse, 55% caster self-heal/cleanse wash & Undead sear), tier-scaled 3D Celestial Quartz Daylight Megalith Pillars (2s drop with touchdown Blindness/Slowness, 3 circular Holy Shockwaves & permanent Celestial Quartz monuments), solar-gold Solar Seraph Eidolons (zero summon self-heal; flying light-arrow Agent, 7.5m-sphere projectile-reflecting Sentry & 45%-damage-absorbing circular-8m heal/cleanse-pulsing Decoy with zero death smite nova), foe-blinding 1-debuff Luminous Cleanse blinks, 2.5s channeled Holy Purification (Rotten Flesh -> Leather, Zombie Villager cure, curse removal, Soul Sand -> Sand, Netherrack -> Quartz Block, Mycelium/Podzol/Nylium -> Grass Block, Sculk -> Moss Block, Tinted -> Glass, Crying -> Obsidian, Poisonous Potato -> Potato, Spider Eye -> Glow Berries & Wither Rose -> Starlight Flakes), and immediate milk-proof 4/6/8-armor-melting Glowing regen-locking Sun-Scorched Smite Hexes (searing Undead & living hostiles, cleansed via Restoration/Shadow magic or caster defeat); silent zero-drop piercing 3D Shadow Snare Missiles (+1 vs Radiant, -1 vs Void, pinning non-bosses to the floor for 2.0s while slowing/anchoring bosses), Leaping-Chain-only silent invisible-thread Silent Shadow Chains (exact 25% damage echo across chained foes), -30%-all-attack-draining blinding/darkening/silencing Abyssal Shadow Lances (rigid or 45° tether), silent circular 6m+ Smoke Veil Shockwaves (4s Blindness & Darkness, wider 10m+ mob aggro wipe & 4s particle-free caster Invisibility), pure weapon-synergy Umbral Shroud Cloaking strikes (2.25s target Blindness, 2.0s caster Invisibility & active mob aggro drop), exact 0.50x-Radiant / 1.50x-Void completely silent Sculk/Warden-immune -60%-detection Shrouds of Silence & Stealth (3m enemy Blindness, mobile or Sneak-Anchored ally refresh, zero instant cast aggro wipe), circular 8m aggro-wiping Single/Repeating Void-Blind Mines (5.0s Blindness & Darkness, friendly summons excluded & Repeating Sentry 3-pulse re-arming), exact 60° -50%-speed Shadow Dart Fans, cave-adaptive tier-scaled 6.0s/16m -> 13.2s/23.2m Black Rains of Obfuscation (blinding/darkening foes, wiping storm aggro & stripping Glowing/reveal from allies inside), shadow-black Shadow Stalker Eidolons (silent ceiling-stalking Agent with zero spawn aggro-wipe or death blast, 16m-sphere hostile-monster spawn-suppressing Sentry sparing farm animals, and live-gear-copying aggro-holding Decoy), all-light zero-particle Shadow-Steps (+35%-50% dim-shadow <=9 range boost, 2.5s-4.75s Invisibility & 9m departure aggro drop), Transmute-only 2.5s channeled Nocturnal Darkening (stone/bricks->Blackstone, sand->Soul Soil, quartz->Smooth Basalt, glass->Tinted Glass, torches/lanterns/campfires->Soul variants, wood->Dark Oak, Dark Oak logs->1:1 Charcoal, wool/terracotta/candles->Black & glowstone/shroomlight/sea lantern->Crying Obsidian), and immediate 0-tick-damage milk-proof Sensory Void Hexes (Blindness, Darkness, Silence, Slowness II/III/IV & 16m Vulnerable Darkness Speed I + +25%/+35%/+50% monster attack damage across Levels I-III, cleansed via Restoration/Radiant magic or caster defeat).\n" +
                "▪ Undead & Void: Tombstone green-grey 3D Necrotic Bone-Shards & Skull Missiles (+1 vs Frozen, -1 vs Radiant, forcing Undead Materia conversion & shattering into 3m bone shrapnel + 4s Wither I on mobs, blocks, or max-range airbursts), Slow-Flow-only +0.4 Creeping Tomb-Dust grave fog (exact -50% movement speed across projectile wakes, non-projectile Slow casts & 3.0s 2.8m impact dust clouds), rigid or 45°-leash Siphon Life shadow tethers (3s Wither I, draining 25% of real damage dealt as HP + proportional Orbis Cell Undead Materia fuel), pure weapon-synergy 30%-lifesteal Vampiric Touch bone-claw strikes (3s Wither I & +1 hunger / +1.5 saturation full-HP overflow), tier-scaled circular 6.0m-17.0m Corpse Explosion / Bone Nova ribcage eruptions (4s Wither II & knockback), exact 0.50x-Frozen / 1.50x-Radiant undead-befriending Necrotic Shrouds (1 HP/s living-hostile drain across mobile halos & Sneak-Anchored ally sanctuaries with zero stray cast burst), genuinely silent/invisible Single/Repeating Corpse Bloom Mines (Wither II skull blast replacing slain non-boss mobs' standard organic drops with 3-5 Bone Meal strictly on direct mine kills while sparing rare gear), exact 60° 2.0s mob- & PvP-player-panicking Screaming Skull Swarms, cave-adaptive tier-scaled 6.0s-13.2s (12m+ area) shield-bypassing Spectral Soul Swarms (swooping 3D flying spectral skulls & bones sapping an exact 40% movement speed), tombstone green-grey Cryptguard Eidolons (health-siphoning Agent with zero death blast, living-seeking skull Ossuary Sentry & combat-destruction-only Bone-Nova Skeletal Decoy), 3s departure ribcage-rooting Grave-Phasing blinks (2.5s Wither I), Transmute-only 2.5s channeled Necrotic Fossilization (wood->Stone, foliage->Dead Bush, coral/giant mushrooms/mangrove roots->Bone Block, grass/podzol/mycelium/moss->Coarse Dirt, and 9 Bone Meal/seeds or 3 meat/flesh/crops->1 Bone Block), baseline-replacing hunger/saturation-to-HP Metabolic Transfusion (above 4 hunger), and immediate milk-proof regen-locking 30%/45%/60%-Toughness-shredding Cadaverous Wither-Blight Hexes (30s cap on all bosses, 5m death spread to non-allied living creatures & 32m dark-light Necrotic Resonance undead spawns); deep-cosmic-violet thin-obstacle-phasing 3D Singularity Rift Orbs (+1 vs Air, -1 vs Earth, forcing Void Materia conversion & collapsing into a 4m inward pull + 4s 20% armor shred on entities, thick walls, or max-range including wall-phasing carriers), wall-bypassing Void-Warp Phasing Flows (aim-cone micro-wormhole jumps across Void-Warp, Chain, Bifurcate, Trifurcate & Multi-Cast with 3.0s shield disable), single-ray or 45°-tractor-locking Gravitational Tractor Beams (reeling foes inward or holding them weightlessly suspended with full Void damage + 20% armor shred), tier-scaled circular 6.0m-17.0m Singularity Implosions (4s 25% gravity-crush armor shred), weapon-synergy 50%-armor-bypassing Spatial Destabilization Strikes (35% armor shred & 10s random spacetime teleports with zero damage-over-time), exact 0.50x-Air / 1.50x-Earth Zero-G Levitation Auras (full Weightlessness across mobile halos & Sneak-Anchored ally fields with zero stray cast burst), Single/Repeating 6m full-5.0s Null-Zone Silencing Mines (0 standalone damage unless Harm is slotted, friendly summons excluded), exact 60° positive-potion-buff-stripping Null-Matter Dispel Sprays (sparing non-potion golden Absorption shields, per-target bonus damage & 20% armor shred), cave-adaptive tier-scaled 6.0s-13.2s (12m+ area) Singularity Vortex Rifts (lifting foes skyward across all full Void pulses before dropping them for vertical fall damage), deep-cosmic-violet Void-Stalker Eidolons (zero spawn blast; phasing-claw Agent with zero death blast, 10m gravity-pulsing void-dart Rift Pylon Sentry & combat-destruction-only 5m micro-singularity Silhouette Decoy), persistent 5.0s two-way 3D Wormhole Transit portals, Transmute-only 2.5s channeled Abyssal Disintegration (dense organics->Crying Obsidian, planks->Obsidian, stone/cobble/deepslate->Void Stone, delicate flora->1 Void Crystal Shard, and 9 tiny flora/seeds or 4 logs/meat->1 Crying Obsidian, plus Void-lineage Direct-to-Inventory mining & Omni-Sponge bucket filling), Kinetic-only single centered non-destructive 3D black-hole Gravity Wells (zero pre-yank), and immediate 0-tick-damage milk-proof 10-20s rubber-banding Spacetime Anchoring Curses (+50%/+75%/+100% Void damage taken across Levels I-III, velocity-aware anti-teleport lock sparing Elytra/knockback, 30s boss cap, cleansed strictly via Restoration/Dispel magic or caster defeat—not Earth—& 32m Void-Stalker/Enderman Spacetime Rift Beacon pulls on players).\n" +
                "▪ Arid & Lightning: Bleached dune-sandstone 3D Dust Devil Missiles (symmetric +1 / 1.50x mutual volatile clash both ways with Water, launching struck mobs 3 blocks backward with a swirling sand trail, 0 standalone damage unless Harm is slotted & 0 fire dousing), Leaping-Chain-only 1.5s-blinding item-sweeping Sirocco Leaping Chains (collecting loose items along all jump paths including caster-to-first-target), single-ray channel-tight-blinding & full-reach fire-dousing Sirocco Sandstreams, tier-scaled circular 6.0m-17.0m Haboob Sandstorm Novas (3s hostile-only Blindness, fire dousing & full-radius drying of shallow water into Sandstone or Packed Mud), weapon-synergy Desiccating Mummification Strikes (4.0s Slowness II + Hunger on both direct & primed melee swings, cooking meat & dropping 1-2 Sand strictly once on direct strike kills), -50%-mob-detection every-tick arrow-deflecting Sandstorm Veils (1.50x incoming Water clash, forming temporary walkable Sandstone crusts over water across mobile halos & ally-protecting Sneak-Anchored fields with zero stray cast burst), Single/Repeating circular 4m living-only Desiccation Siphon Sigils (skipping Undead, 0 standalone damage unless Harm is slotted, draining player hunger & inflicting Weakness I + severe Slowness on living monsters), exact 60° grass-scouring Sandblast Blunderbuss Waves (2s Blindness, pushback, stripping barked logs once while leaving already-stripped logs untouched & mineralizing unstrippable logs into real Petrified Log / Petrified Wood), cave-adaptive tier-scaled 6.0s-13.2s (12m+ area) Haboob Sandstorm Downpours (exact 30% Slowness, Blindness & full-radius water drying + leaf-to-stick breaking), bleached-sandstone Dune-Dervish Eidolons (zero spawn Blindness; 3s-Hunger-I sandblade Agent with zero death blast, 2.25s-blinding knockback slug Obelisk Sentry & dust-whirling combat-destruction-only Heat Mirage Decoy), 4.0s distraction-only Mirage Steps (vanishing harmlessly on expiry & puffing non-damaging Blindness if broken), Transmute-only 2.5s channeled Petrofaction & Desiccation (mud->clay/packed mud, wet sponge->sponge, sand->sandstone, farmland/grass->dirt, clay/packed mud->terracotta, water evaporation, rotten flesh->leather, meat curing & unstrippable logs->Petrified Log / Petrified Wood), baseline-replacing strict-16-hunger +2-Toughness Mineral Cauterization (failing cleanly with 0 heal below 16 hunger in Survival), and immediate 0-tick-damage milk-proof 2.0x-fire regen-locking Desiccation Mummification Hexes (Hunger III, Slowness II/III/IV, 30s boss cap, cleansed strictly via Water/Restoration magic or caster defeat—never pure Frozen—& monster-only 25%/35%/50% armor-bypassing +30%/+45%/+60%-knockback Desiccated Fragility across Levels I-III); near-instant zero-drop electric-gold 3D Ball-Lightning Plasma Bolts (+1 vs Earth & symmetric +1 / 1.50x mutual volatile clash both ways with Water, -1 vs Void, +100% Conductive Overcharge on wet foes, exact 1.0s paralysis stun on direct hit, damage-only 3m sparks onto wet or truly metal-armored foes & 48-block water-pool electrification with zero battery charging), Leaping-Chain-only tier-scaled exponential Supercharged Forked Chains (1->2->4 and doubling further at higher tiers, +50% 18m jump reach whenever the source, destination, or arc path touches water, zero hop stun), single-ray channel-tight-staggering & full-reach multi-pool-conducting Continuous Tesla Arcs, tier-scaled circular 6.0m-17.0m Static EMP Novas (exact 1.5s movement lock & 1.0s level-15 redstone/component pulse that cleanly restores natural redstone signals afterward), weapon-synergy Overcharge Discharge Strikes (exact 1.0s stun + damage-only 3m sparks & hit-gated +45% 15s attack speed across both direct & primed swings with zero Haste stacking), sprint-only +30%-speed Static Shrouds (exact 0.50x Earth / 1.50x Void & Water defense, 0.5s stun-only melee retaliation & Living Lightning Rod 100% Orbis Cell Materia fuel absorption with zero extra healing across mobile halos & ally-buffing Sneak-Anchored sanctuaries), Single/Repeating 4-victim Harm-gated Tesla Arc Mines (always paralyzing the stepping foe first + up to 3 nearby foes within 4m for an exact 2.0s & powering redstone for 4.0s), full-volume rain/water-extended (+50% reach at full 100% potency) exact 60° Forked Arc Fans (exact 1.0s stun), cave-adaptive tier-scaled 10.0s-19.0s (12m-30m diameter) Thunderstorm Skyfall Bolt Barrages, electric-gold Volt-Spark Eidolons (0.5s-stunning spark-trail Agent with zero death EMP, stun-free rapid-homing Ball-Lightning Pylon Sentry with zero death EMP & every-tick tight-contact-shocking combat-destruction-only 4.5m-EMP Effigy Decoy), every-tick ally-safe damage-only line-shocking Thundersteps, Transmute-only 2.5s channeled Galvanic Electrolysis & Smelting (auto-smelting strictly metallic ores, raw metals & Ancient Debris, managing Copper oxidation/wax & fusing Sand/Red Sand into Fulgurite Blocks), Self-cast caster-launching & true-worn-metal-armor-flinging Magnetic Railguns, and immediate 0s-delay milk-proof exact -40% move/attack-speed shield-disabling Galvanic Overcharge Hexes (30s cap across all bosses, periodic enemy-ally shock sparks & cleansed strictly via Earth/Grounding magic, Restoration, or caster defeat—never pure Nature).",
                "spell_multi_materia_mutations", 3, new ItemStack(ModItems.SPELL_GRIMOIRE.get()),
                640f, 0.0f, a_magic - 0.04f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_elemental_fusion_mutations", "Elemental Fusion Spell Mutations", "MAGIC",
                "Signature Flow, Form, and Core Effect mutations for Magma, Storm, Glacial, Overgrowth, Dust, Spore, Taiga, and Oasis.",
                "Overview & Description:\n" +
                "Tier 1 Elemental Fusion Materia types blend two primordial streams into compound spell mutations when a part's Mutation switch is toggled ON.\n\n" +
                "Elemental Fusion Lineup:\n" +
                "▪ Magma (Earth + Nether): Arcing 3D Molten Magma Boulders (+1 vs Frozen & Nature, -1 vs Air & Water, 10% armor bypass, 1 armor shred; bursting on hit or mid-air expiry to ignite foes for 6s, smelt loose items, and place a temporary 1-block magma crust atop the ground below), split-only Pyroclastic Split Flows (erupting a 5s fire pop strictly at Bifurcation, Trifurcation & Omnication split points), 8-pierce full-reach Pyroclastic Lavastreams (igniting foes in unquenchable fire, melting snow/ice, vaporizing water, boring a 1x1 tunnel strictly through natural stone, dirt & ores, and smelting mined raw ores into ingots), tier-scaled 6m+ Caldera Shockwave Novas (knocking foes back, igniting them & turning random floor spots into 5s contained lava or magma crusts), weapon-synergy Volcanic Slag Cleaves (full-power 6s unquenchable fire, 4s 30% Toughness shred & slain-drop + floor-item smelting across direct & primed swings), +4-Armor +50%-knockback-resist fire/lava/hot-floor-immune Igneous Armor Mantles (-10% speed, uncapped 4m snow/ice melt & adjacent water-source steam across mobile halos & ally-buffing Sneak-Anchored sanctuaries), Single/Repeating 3s 8m-launching Volcanic Vent Geyser Traps (3x3 temporary contained lava/magma basin), exact 60° Pyroclastic Surges (melting snow/ice into water, quenching water into obsidian/cobblestone, pushing/burning foes & smelting loose items in the cone), cave-ready 6s tier-scaled 12m+ Volcanic Meteorite Bombardments (leaving natural surface fires, vaporizing water & smelting loose ground items), volcanic red-orange Magma-Brute Eidolons (ground-shaking Agent & taunt-only Effigy Decoy both detonating a 6m Caldera Nova strictly when destroyed in combat, plus ground-crusting Mortar Sentry), 16m line-of-sight Caldera Steps (4s 5-cell departure lava/magma pool & 4m arrival fire shockwave), Transmute-only 2.5s channeled Igneous Forging (forging raw ores into ingots, water into obsidian/magma & natural stone into magma blocks while Break mines normally), 12m-airborne 5s-igniting Volcanic Eruption Blasts, and milk-proof regen-locking underwater-burning Molten Slag Encasement Hexes (-3 flat Armor, -40% Toughness, -30% speed, 30s boss cap & cleansed strictly via pure Water magic, Restoration, or caster defeat).\n" +
                "▪ Storm (Air + Water): Zero-gravity 3D Squall Tempest Slugs (+1 vs Earth & Glacial, -1 vs Nature, 10% armor bypass, 1 armor shred; knocking foes 5m back, soaking them & snuffing normal fires on both direct hits and 2.2m terrain splashes), Leaping-Chain-only Squall-Leap Chains (+50% 18m spherical jump reach during rain or thunder, pulling chained foes together & drenching them), 8-pierce full-reach Gale-Cutter Torrent Beams (steadily shoving foes back, soaking targets, snuffing fires & propelling you upward strictly when aimed downward against ground within reach), tier-scaled 6m+ Tempest Nova Bursts (blasting foes 8m back, soaking & dousing both you and nearby creatures, and deflecting incoming hostile projectiles), weapon-synergy Squall Cleaves (hurling the main foe 6m back & 4m airborne with 50% cleave splash on nearby foes, plus parrying incoming arrows even when swinging a primed strike into open air), every-tick smooth glider Squall-Rider Shrouds (2.0x glide speed in rain/thunder, +20% or +40% rain/thunder ground speed, fall immunity & normal fire clearing across mobile halos & ally-buffing Sneak-Anchored sanctuaries), Single/Repeating 3s 4m ground-pinning Atmospheric Downburst Traps (soaking foes, snuffing fires & dealing trigger downburst damage), exact 60° full-reach Deluge Squall Cones (8m push, soaking, fire snuffing, cobweb washing & farmland hydration), cave-ready 8s 16m+ Tempest Monsoon Downpours (hydrating farmland & snuffing fires while pushing hostiles to the rim, grounding flyers & sparing farm animals and villagers), tempest-teal Tempest-Zephyr Eidolons (dashing squall Agent & cyclone Effigy Decoy both detonating a 6m Tempest Nova strictly when destroyed in combat, plus 6m fire-dousing & farmland-hydrating Spire Sentry), rift-free +40%-speed Squall-Steps (3.6m departure vacuum splash), Transmute-only 2.5s channeled Aero-Hydraulic Erosion (eroding dirt/soils -> mud -> clay -> gravel -> sand, sandstone -> sand, lava/magma -> obsidian & sponge -> wet sponge while Break mines normally), 14m Hurricane Force Pushes (exact 2x 28m push against wet or swimming foes), and milk-proof land-drowning Waterlogged Hypoxia Hexes (-40% attack speed, 2x incoming Lightning damage, 30s boss cap & cleansed strictly via Fire/Heat reactions, Restoration magic, or caster defeat).\n" +
                "▪ Glacial (Water + Frozen): Heavy 2-pierce 3D Glacial Ice-Lances (Strong vs Arid, Weak vs Nature & Undead with Nether neutralized under water dominance, 10% armor bypass, 1 armor shred; piercing through 2 foes to strike up to 3 in line with innate Glacial damage, an exact 60% slow for 3s & Packed/Blue Ice water flash-freezing), Slow-Flow-only Permafrost Creep wakes (applying the single +0.4 Slow Flow Materia Advantage bonus and permanently freezing water and ice into solid Blue Ice across projectile flights and non-projectile Slow spells), 8-pierce Absolute-Zero Cryo-Torrent Beams (freezing dry foes solid for 2s after 3s of contact—or 1s on wet/soaked foes—while snuffing fires, cooling lava into obsidian & building 3-wide Packed/Blue Ice bridges), tier-scaled 6m+ Hoarfrost Blizzard Shockwaves (inflicting 4s Blindness & an exact 80% slow strictly on hostiles while sparing villagers and farm animals, freezing surface water & snuffing fires), weapon-synergy Brittle Frost Strikes (5s -30% Toughness, -2 flat Armor & exact 60% slow on the main foe with 50% cleave splash on nearby foes across direct & primed swings), Frost-Walker Permafrost Cryo-Shrouds (full frostbite & Powder Snow immunity, normal fire clearing, and a 0.5s solid freeze stutter followed by an exact 40% slow on melee attackers across mobile halos & ally-buffing Sneak-Anchored sanctuaries), Single/Repeating trigger-opened 6s 3x3x2 Powder Snow Pitfall Traps (periodic pit frostbite & clean floor restoration), exact 60° Blizzard Shrapnel Fans (-30% Toughness, exact 1.5s solid ice knockdown, water freezing & fire snuffing), cave-ready 2s-telegraph Glacial Monolith Cataclysms (innate crush damage, 2s grounded freeze shockwave & permanent Blue Ice, Packed Ice, and solid Ice monuments across all tiers), pale cryo-blue Glacial-Bruiser Eidolons (Frosted-Ice-walking 3-hit solid-freezing Agent & 4m chilling-aura 60%-slowing icicle Pylon Sentry with zero death blasts, plus 40%-chilling Effigy Decoy shattering into a 4m Freeze-Nova strictly when destroyed in combat), rift-free gear-mirroring Ice Statue Blinks (Packed/Blue Ice water pads & a statue decoy that shatters strictly when struck), Transmute-only 2.5s channeled Cryo-Solidification & Silk Touch (turning water into Blue/Packed Ice, lava into obsidian, magma blocks into basalt, snow/mud into Packed Ice & harvesting fragile blocks, turf, sculk, bookshelves, ender chests & ores intact while Break mines normally), milk-proof Absolute-Zero Cryo-Hexes (-50% speed, -40% Toughness, immediate 2s solid ice encasement on any sprint or jump attempt including right after thawing, 30s boss cap & thawed strictly via Fire/Heat reactions, Restoration magic, or caster defeat), and allies-only 2s invulnerable Cryo-Cocoon Mending shells (blocking combat damage & rapidly healing friendly targets without healing hostile mobs or undead).\n" +
                "▪ Overgrowth (Nature + Earth): Earthen-thorned 3D Verdant Briar-Spike Seeds (+1 vs Water & Earth, -1 vs Nether, Frozen, Umbral & Air, +1 vs Void under earth dominance, 10% armor bypass, 1 armor shred; dealing innate Overgrowth damage and rooting foes in a 2.5s 3D bramble cage across both direct hits and 1.85m block splashes while spreading moss & tall grass), Leaping-Chain-only Entangling Briar Chains (tethering chained foes across a 5m briar leash, actively dragging pairs together toward their midpoint & rooting them for an exact 1.5s), 8-pierce Verdant Growth Tether Rays (dragging up to 8 foes in line toward you with an exact 60% speed cut while hydrating farmland & rapidly growing crops, saplings & flora), tier-scaled 6m+ Bramble Rampart Blooms (knocking hostiles back, rooting grounded hostiles for an exact 2.5s while sparing villagers and farm animals, raising 5s mossy stone & root rampart spires, and carpeting the blast in moss & wildflowers), weapon-synergy Botanical Ground Slams (1.4s knockdown & 2.25s floral briar root on the main foe with 50% cleave splash on nearby foes across direct & primed swings), 2s-stillness +8-Armor +85%-knockback-resist 1-HP/s Earth-Root Bastions (across mobile halos & ally-buffing Sneak-Anchored sanctuaries), disarmable Single/Repeating 4m+ 4s Strangler Briar Cage Mines (trapping foes inside a wooden root & stone cage with continuous Overgrowth strangling damage), exact 60° Bramble Flurry & Phyto-Waves (knockback, exact 1.5s briar root, moss carpeting & instant mature-crop harvesting and replanting), cave-ready 8s 16m+ Phyto-Canopy Downpours (maturing saplings into full trees & healing both friendly constructs and you and your allies), dense jungle-verdant Sylvan-Goliath Eidolons (4m-taunting briar-root-punching Agent & 6m crop-pulsing rooting-dart Root Totem Sentry with zero death snares, plus Floral Effigy Decoy detonating a 4m root-snare strictly when destroyed in combat), rift-free 24m+ forest-boosted Tree-Stepping blinks (phasing strictly through tree trunks, roots & leaves—never solid stone walls—while leaving a temporary 5s Flowering Azalea snare bush), Transmute-only 2.5s channeled Botanical Synthesis (turning stone/bricks, walls, slabs & stairs mossy, dirt/mud into podzol or moss, sand into dirt, dead bushes into saplings & maturing crops/flora while Break mines normally), milk-proof silencing -35%-Toughness Strangling Phyto-Bramble Hexes (grasping foot-brambles when moving, 30s boss cap & burned away strictly via Fire/Heat reactions, Restoration magic, or caster defeat), and allies-only 2x-sunlight Photosynthesis Mending (cleanly doubling both upfront healing and 8s of sap pulses under direct clear-sky sunlight without healing hostile mobs or undead).\n" +
                "▪ Dust (Air + Earth): 3D compacted Choking Dust-Pods (+1 vs Water, Void & Vapor, -1 vs Water & Void mutually volatile clash, 10% armor bypass, 2.5s Blindness, 2m torch/fire snuff & smooth-stone polishing), aggro-clearing torch-snuffing Abrasive Sandblaster Chains (1.5s Blindness), pushback stone-polishing Abrasive Sandblasting Jets, 6m 4s-Blinding aggro-wiping Whiteout Powder Novas, weapon-stacking 4s-silencing suffocating Choking Smother Strikes, -60%-mob-detection arrow-deflecting fire-clearing Obscuring Chalk Veils (3m torch snuff, mobile or anchored), disarmable Single/Repeating 2-deep 4s suffocating Choking Powder Pitfalls (restoring floor cleanly), 60° 3s-Blinding copper-scraping/wax-stripping/mud-drying/stone-polishing Abrasive Sandblasting Deluges, cave-ready 15s 14m aggro-wiping Whiteout Dust Storm Downpours, dashing Armor-Eroding / pressurized-slug pylon / 5m-Whiteout-Nova Dust-Stalker Eidolons, gear-mirroring zero-vibration Chalk-Steps, batch-discounted Sedimentary Abrasion & Polishing, milk-immune blinding silencing Armor-Eroding Choking Powder Smother Hexes, and 10m Pneumatic Dust-Blasts inflicting Armor Erosion (-5% Armor & Toughness per level up to Level 20 / -100%).\n" +
                "▪ Spore (Nature + Air): Zero-gravity 3D Aerodynamic Fungal Puffballs (+1 vs Water & Earth, -1 vs Nether, Frozen, Umbral & Void, 10% armor bypass, 3m Poison II + Nausea spore cloud & mushroom sprouting), toxic-shield spiraling & outward-flinging Drifting Spore-Pollen Orbit Flows, 3s-channeling Mycelial Inoculation Streams (Dirt/Grass -> Mycelium & accelerating small mushrooms into Huge Mushrooms), 6m wind-knockback 4s-Poison-II/Nausea Fungal Bloom Novas, weapon-stacking -40%-speed chain-infectious death-popping Mycelial Infestation Strikes, Poison/Nausea-immune +30%-Mycelium-speed retaliating Mycelial Spore-Cloud Mantles (mushroom trail underfoot, mobile or anchored), disarmable Single/Repeating 4s immobilizing & silencing Silencing Mycelium Webs, 60° 5s-Poison-II/Nausea crop-accelerating Billowing Windborne Spore Blasts, cave-ready 15s 14m Choking Fungal Fog Downpours (blinding & 50%-slowing non-arthropods while decaying organic drops into compost), crop-tending Spore-Tender / growth-pulsing Bio-Pollen Spire / calming & nauseating Mushroom Decoy Symbiotic Fungal Eidolons, 24m+ silent underground Hyphal Network Blinks, bidirectional Nether Spore Transmutations, milk-immune allegiance-confusing poison-coughing Hallucinatory Mycelial Hexes, and Absorption + Resistance chitinous Spore Carapace Restorations.\n" +
                "▪ Taiga (Nature + Frozen): Zero-drop 2-pierce 3D Hardened Frost-Resin Spikes (+1 vs Water & Nature, -1 vs Nether, Umbral & Undead, 10% armor bypass, pinning the 2nd pierced foe in sticky freezing sap for 3s), impact/max-range Permafrost Fork Splits, speed- & toughness-siphoning Glacial Amber Leeching Beams (leaving frozen resin trails), 6m knockback 4s-Slowness-III/Freezing Boreal Blizzard Novas (snow & sweet berry bushes), weapon-stacking +30%-speed 10s-Frost-Walker Heat-Siphon Conifer Touches, 50%-arrow-deflecting instant-fire-snuffing cold-biome-regenerating Winter Solstice Shrouds (mobile or anchored), disarmable Single/Repeating 4s-pinning Slowness-IV Frosted Conifer Briar Traps (sweet berry bushes & powder snow), 60° -60%-speed +50%-shatter-vulnerability Frozen Sap Splatter Cones, tier-scaled cave-safe 6s Falling Glacial Timber Cataclysms (3D falling/standing Spruce-Log & Packed/Blue-Ice conjured barricades that solidify into real blocks upon completion), leaping Boreal Stalker / +25%-attack-speed cold-resist Frost-Howler Spire / blinding Phantom Snow Stalker Eidolons, 14m+ decoy-bush Boreal Pine-Phasing Blinks, batch-discounted Boreal Timber & Podzol Transmutes (+ Silk Touch Break), milk-immune anti-sprint +50%-shatter Petrifying Frost-Sap Hexes, and Regeneration-II 30s-cold-immune Evergreen Resilience Restorations.\n" +
                "▪ Oasis (Nature + Arid): 20%-lifesteal 3D Miracle Desert Bloom Seeds (+1 vs Water, Earth & Dust, -1 vs Nether & Umbral, 10% armor bypass, converting sand into grass or moist farmland & blooming desert flowers), 3-blossom healing-pollen Succulent Bloom Splits, 15%-lifesteal soil-hydrating & crop/cactus/sugarcane-accelerating Subterranean Aquifer Streams, 6m 4-block-knockback ally-healing fire-snuffing Miracle Oasis Bloom Novas, dual-mode Desert Blessing Touches (2.5s hostile pacification or ally healing + debuff/hex purification), -20%-physical-damage thorn-retaliating Succulent Thorn Carapaces (mobile or anchored), disarmable Single/Repeating 8m-launching Aquifer Geyser Mines (hydrating farmland), 60° 4s-pacifying crop/cactus/sugarcane-accelerating Desert Greening Mists, tier-scaled cave-safe 12s 16m+ Miracle Desert Downpours (healing players/pets, harming hostiles & steadily turning sand into grass), 20%-ally-healing Oasis-Warden / hydrating Aquifer Spring Spire / 5m-pacifying Mirage Blossom Effigy Eidolons, 14m+ flower-decoy Mirage-Spring Blinks, batch-discounted Desert Greening Transmutes (Sand -> Grass/Farmland, Dead Bush -> Flowers, Coarse Dirt -> Podzol), milk-immune hunger-draining -35%-attack-speed sprint/jump-jolting Dehydrating Sunstroke Hexes, and purifying hunger-refilling Miracle Spring Mending Restorations.",
                "spell_primordial_base_mutations", 4, new ItemStack(ModItems.WEEPING_AMBER_TEAR.get()),
                730f, 0.0f, a_magic - 0.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_vital_fusion_mutations", "Vital Fusion Spell Mutations", "MAGIC",
                "Signature Flow, Form, and Core Effect mutations for Vitae, Blood, Aura, and Amber Materia.",
                "Overview & Description:\n" +
                "Vital Fusion Materia types channel living essence, hemomancy, spiritual breath, and prehistoric resin into specialized combat and support spell parts.\n\n" +
                "Vital Fusion Lineup:\n" +
                "▪ Vitae (Vital Fusion): Buff-siphoning 3D Spiraling Vitality Helices (+1 vs Undead, -1 vs Nether, Frozen & Umbral, 15% armor bypass), lowest-HP ally/hostile-seeking Cellular Mitosis Split Flows, 25%-lifesteal ally-cleansing & animal-breeding Cardiovascular Life-Tethers, 6m Speed-II / Jump-Boost-II (8s) Cellular Overcharge Blooms (dropping collectible healing life-essence orbs), ally-healing-on-hit Cellular Overcharge Strikes (5s), 2x-natural-regen -50%-exhaustion +20%-sprint Cellular Overdrive Shrouds (mobile or anchored), disarmable Single/Repeating -35%-speed death-healing Cellular Overcharge Mines (5s), 60° 35%-miss 3m-knockback ally-cleansing (+20% speed) Cellular Rejuvenation Sprays, tier-scaled cave-safe 12s 16m+ Font of Vitality Downpours (healing players/pets, clearing ailments every 2s & sprouting roses/orchids), caster-healing & Regen-pulsing Vitality Knight / 6m heartbeat-cleansing Cardiovascular Spire / 5m 6-heart Heart-Husk Effigy Eidolons, 14m+ 1s-stunning Cardiovascular Shock Blinks, Zombie-Villager-curing & Rotten-Flesh/Dead-Bush Vitality Synthesis Transmutes, and milk-immune regen-blocking -40%-attack-damage self-recoiling Hyper-Metabolic Arrhythmia Hexes.\n" +
                "▪ Blood (Vital Fusion): Zero-drop 2-pierce 30%-lifesteal 3D Sanguine Coagulation Needles (+1 vs Frozen, Nature & Spring [or Undead under Vitae dominance], -1 vs Radiant, Nether & Umbral, 15% armor bypass, inflicting 4s movement/attack Hemorrhage), 20%-lifesteal 2m-pulling Sanguine Capillary Chains, 35%-lifesteal -45%-speed Sanguine Exsanguination Tethers (leaving slowing blood puddles), 6m 3s-blinding arrow-melting Boiling Blood Mist Detonations (+2 Absorption hearts per enemy hit), weapon-stacking 40%-lifesteal 6s-Hemorrhage Vampiric Exsanguination Strikes (+2 hunger shanks & Speed II 5s on kill), +6-Armor / +2-Toughness Coagulated Crimson Carapaces (mobile or anchored, slowly consuming saturation), disarmable Single/Repeating 3.5s-rooting 30%-lifesteal Sanguine Spike Snares, 60° -25%-Armor-Toughness 3m-knockback 20%-lifesteal Sanguine Shrapnel Deluges, tier-scaled cave-safe 12s 16m+ Sanguine Deluge Downpours (stacking up to 50% Slowness, 15% lifesteal & +30% caster sprint speed on blood slicks), 25%-lifesteal Blood-Thrall Knight / twin-tether player-healing Exsanguination Pylon / 5m blinding +4-Absorption-heart Crimson Effigy Eidolons, 16m+ mob-shoving Sanguine Dash Blinks, Flesh Grafting Transmutes (Leather & Rotten Flesh -> Raw Porkchops), and milk-immune coagulation-blocking 3s-siphoning Sanguine Exsanguination Hexes (+100% 32m Scent of Hemorrhage predator spawn-lure).\n" +
                "▪ Aura (Vital Fusion): Zero-drop 2-pierce arrow-deflecting vortex-dragging 3D Spiritual Gale Lances (+1 vs Undead & Wraith [or Earth under Air dominance], -1 vs Umbral, Void & Nether, 15% armor bypass), 3m-airborne-launching 1.5s-silencing 15%-fuel-siphoning Pranic Slipstream Chains, 20%-fuel-siphoning hostile-repelling downward-jetpack Pranic Jetstream Tethers (granting allies Slow Falling & +30% speed), 6m inward-pulling 2s-silencing item-vacuuming Spiritual Vacuum Implosions, weapon-stacking 4s-silencing 30%-fuel-siphoning Chakra Disruptor Palms, -20%-Materia-fuel drowning/suffocation-immune saturation-regenerating Chakra Respiration Shrouds (mobile or anchored), disarmable Single/Repeating 5s-silencing -25%-attack-damage Chakra Disruption Glyphs, 60° 8m-knockback arrow/fireball-deflecting fire-snuffing 2.5s-silencing ally-cleansing (+25% speed) Pranic Gale Deluges, tier-scaled cave-safe 6s Spiritual Gale Barrages (3m updraft torpedo geysers launching foes 10m upward for heavy fall damage), glider-swift 20%-fuel-siphoning Zephyr-Monk / 8m -20%-fuel Slow-Falling Chakra Respiration Spire / 5m 3s-silencing vacuum Spirit-Vane Effigy Eidolons, 14m+ zero-vibration vacuum-pop Slow-Falling Pranic Slipstream Blinks, Aerated Purifying Transmutes (clearing potion clouds & cobwebs, drying sponges & purifying water/potions), and milk-immune silencing suffocation-ticking 2x-knockback Chakra Severance Hexes.\n" +
                "▪ Amber (Vital Fusion): 3m-rooting item-preserving 3D Amber Stasis Bubble Orbs (+1 vs Void & Barrow [or Undead under Vitae dominance], -1 vs Nether, Frozen & Umbral, 15% armor bypass, Silk Touch inheritance), +50%-duration 10%/s-escalating-slow (up to 50%) Resinite Viscous Linger Flows, 3s-contact -> 2.5s-Amber-Stasis fire/lava-item-guarding Silk-Touch Fossilizing Stasis Torrents, 6m 4m-knockback 3s-rooting (+20% ally speed / -40% hostile slow) flora-petrifying Amber Crystallization Novas, weapon-stacking -60%-speed -40%-attack-speed effigy-shattering Fossilizing Stasis Strikes, +8-Armor / +3-Toughness / 50%-KB-res zero-armor-wear Petrified Amber Bastion Mantles (mobile or anchored, 40% 3s melee slow splash), disarmable fire/lava/despawn-proof Amber Preservation Vault Glyphs, 60° 3m-knockback -60%-speed -30%-Toughness jump-locking Silk-Touch Molten Resin Deluges, tier-scaled cave-safe 10s blinding monument-encasing Prehistoric Resinite Monsoons, -50%-speed -30%-Toughness Amber-Clad Sentinel / 8m +4-Armor item-vault Resinite Stasis Spire / 5m 3s-rooting Petrified Amber Effigy Eidolons, 14m+ +4-Armor 10-HP-chrysalis Amber Chrysalis Blinks, Petrification & Fossilization Transmutes (logs -> Amber Wood, flora -> Amber Nectar Blossoms & Silk Touch fragile harvesting), and milk-immune -70%-speed sprint/jump-locking -40%-Toughness buff-purging Petrifying Amber Stasis Hexes.",
                "spell_elemental_fusion_mutations", 5, new ItemStack(ModItems.AMBER_NECTAR_CUP.get()),
                820f, 0.0f, a_magic - 0.01f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_ethereal_paradox_mutations", "Ethereal & Paradox Spell Mutations", "MAGIC",
                "Signature Flow, Form, and Core Effect mutations for Eclipse through Barrow, Aureole, Vesper, and Caprine Secrets (Radiant-Fire, Umbral-Water, Equinox).",
                "Overview & Description:\n" +
                "Ethereal & Paradox Fusion Materia types (Eclipse through Barrow plus Aureole & Vesper) and the Caprine Secret Fusions (Radiant-Fire, Umbral-Water & Equinox) combine opposing or celestial Materia streams into reality-bending spell parts whenever a part's Mutation switch is toggled ON.\n\n" +
                "Ethereal, Paradox & Caprine Secret Lineup:\n" +
                "▪ Eclipse (Ethereal & Paradox Fusion): Shield/cover-curving back-striking 2s-silencing 3D Penumbra Crescent Scythes (+1 vs Radiant & Nature [or Undead under Radiant dominance], -1 vs Void, 1-pierce, 20% Harm lifesteal, innate Auto-Smelt), 3-bolt obstacle-curving Coronal Flare Bifurcation Split Flows, 2m-aggro-clamping -1-armor/s (up to -4) Umbral Inversion Jets, 6m 4m-knockback 4s-Blindness/Glowing torch-snuffing aggro-resetting Total Eclipse Novas, weapon-stacking -40%-melee-damage (6s) buff-siphoning Umbral Siphon Palms, +6-Armor Blindness/Darkness-immune celestial-fire-retaliating Solar Corona Bastions (mobile or anchored), disarmable Single/Repeating 4m-black-hole 3s-rooting buff-purging 4s-blinding torch-snuffing Total Eclipse Singularity Mines, 60° 6m-knockback 4s-Blindness/Glowing -3-armor (6s) torch/campfire-snuffing Coronal Flare Deluges, tier-scaled cave-safe 10s buff- & armor-enchantment-stripping silencing Penumbral Shadow Monsoons, shield-piercing Eclipse-Knight / 8m blinding Black Sun Corona Spire / 5m pulling-blinding Penumbra Silhouette Effigy Eidolons, 16m mob-shoving celestial-fire Coronal Flare Dashes, +20%-darkness-yield Umbral Smelting Transmutes, and milk-immune Blindness/Glowing -3-armor mob-regen-locking Coronal Blind-Rot Hexes.\n" +
                "▪ Blight (Ethereal & Paradox Fusion): 2.5s-rooting death-contagious 3m-Poison-II-cloud 3D Contagious Necro-Spore Pods (+1 vs Frozen [or Water & Earth under Nature dominance], -1 vs Radiant, Nether, Frozen & Umbral), 1.5s-rooting -1-armor death-leaping (2 hostiles within 3s) Cadaverous Contagion Chains, inward-pulling -50%-speed 3s-Blight-Bloom (-3 armor & 20% channeled heal) Necrotic Bramble Tether Beams, 6m 2.5s-rooting 4s-Poison-II Wither-Rose-wilting Cadaverous Briar Novas, weapon-stacking 4s-Poison-II -40%-speed -2-armor corpse-snaring (3s) Necrotic Thorn Gouges, +6-Armor Poison/Hunger-immune undead-neutral 30%-thorns Cadaverous Briar-Carapaces (mobile or anchored), disarmable Single/Repeating 4m 3.5s-rooting -3-armor Wither-Rose-blooming Strangling Rot-Briar Snares, 60° 3m-knockback 4s-Poison-II -40%-speed -2-armor bark-decaying flora-wilting Virulent Necro-Spore Flurries, cave-safe 14m+ 10s Poison-II -50%-speed meat-rotting thorn-rooting Cadaverous Rot Tempests, Poison-II armor-shredding Blight-Revenant / 8m -30%-speed 2-pierce Necro-Briar Spire / 5m 3s-rooting Wither-Rose Cadaverous Effigy Eidolons, 14m+ 3s-rooting Poison-II Cadaverous Root-Steps, +25%-Bone-Meal-yield Necrotic Decomposition Transmutes, and milk-immune regen-blocking -40%-Toughness contagious Virulent Wither-Blight Hexes (Virulent Blood-Tasting monster empowerment).\n" +
                "▪ Astral (Ethereal & Paradox Fusion): Arcing 2-pierce 5m-airborne-launching 3s-redstone-powering 3D Celestial Comet Missiles (+1 vs Air, Earth & Water, -1 vs Void), wall-phasing micro-wormhole 1->2->4 forked 1s-stunning inward-pulling Supercharged Void-Warp Chains, mid-air lifting & pulling Pulsar Tractor Rays (3s contact -> 2s-stunning 4s-redstone Stellar Supernova Flash), 6m 8m-knockback 4m-airborne 3s-silencing Supernova Gravitational Waves, weapon-stacking 1s-stunning 2-arc 4m-zero-g-launching (+40% attack speed 10s) Cosmic Overcharge Strikes, high-jump Slow-Falling +30%-sprint Lightning/Void-fuel-absorbing Cosmic Starlight Shrouds (mobile or anchored, 0.5s melee stun + 3m knockback), disarmable Single/Repeating 4m 3m-airborne-suspending (3s) 5s-redstone Cosmic Vortex Singularity Mines, 60° 1s-stunning 4m-knockback buff-stripping 3s-redstone Pulsar Arc Sprays, cave-safe 14m+ 10s 0.5s-stunning zero-g-lifting & slamming Celestial Meteor-Storm Cataclysms, obstacle-phasing Astral-Phase Stalker / 8m pulling redstone-powering homing-orb Pulsar Singularity Spire / 5m EMP-imploding Cosmic Silhouette Effigy Eidolons, 18m Slow-Falling Astral Comet Dashes, Cosmic Disintegration Transmutes (cobble & dirt -> Astral Impactite void slag & Redstone Dust), and milk-immune -70%-speed sprint/jump-locking mob-colliding Gravitational Singularity Tether Hexes (Cosmic Meteoric Attraction).\n" +
                "▪ Soulfire (Ethereal & Paradox Fusion): Homing 3m-soulfire-burst 20%-lifesteal 5s-underwater-burning 3D Screaming Soul Skulls (+1 vs Frozen & Nature, -1 vs Water & Radiant, 15% Harm lifesteal), 4s-igniting 15%-lifesteal death-soulbursting (3s across all chained peers) Phantasmal Soul-Chains, 30%-armor/toughness-bypassing 20%-HP-&-fuel-siphoning Phantasmal Soul-Torch Jets (3s contact -> Soul-Sand/Bone-Meal-dissolving Soul Immolation Burst), 6m 4m-knockback 5s-underwater-soulfire 15%-lifesteal Sand->Soul-Sand Phantasmal Soul Novas, weapon-stacking 5s-underwater-soulfire 25%-lifesteal 3m-death-soulbursting Phantasmal Soul Cleaves, fire/lava-immune +40%-Soul-Speed Nether-mob-pacifying Phantasmal Soulfire Shrouds (mobile or anchored, 20% melee siphon), disarmable Single/Repeating 4m 6m-launching 6s-igniting 2.5s-landing-root 20%-lifesteal 3x3-Soul-Sand Soulflame Pyre Traps, 60° 4m-pushback shield-ignoring 6s-underwater-soulfire ice-melting Sand->Soul-Sand 15%-lifesteal Phantasmal Soul-Torch Waves, cave-safe 14m+ 10s 15%-lifesteal ice-melting Soul-Sand/Soil Phantasmal Soulfire Tempests, health-siphoning Soul-Harvester Revenant / 8m projectile-burning homing-skull Phantasmal Pyre Spire / 5m Soul-Nova Howling Soul Effigy Eidolons, 12m +30%-ally-speed-puddle (4s) Spectral Rift Blinks, Nether Ash Transmutes (stone -> Netherrack, basalt -> Magma Block & sand -> Soul Sand), and milk-immune hunger-draining Slowness-II/Weakness-II underwater-burning Phantasmal Soul-Burn Hexes (Soul-Flame Beacon +30% monster empowerment).\n" +
                "▪ Vapor (Ethereal & Paradox Fusion): 3m-blinding (3s) fire-dousing 4m-thermal-updraft 3D Scalding Steam-Burst Geyser Orbs (+1 vs Nether, Arid, Frozen & Lightning, -1 vs Earth & Lightning), 3-way arcing secondary-blinding Hydro-Steam Split Flows, blinding 3m-pushback packed-ice-melting downward-jetpack Scalding Steam Jetstreams (3s contact -> 6m-airborne Convective Hydro-Burst), 6m 8m-airborne 6m-knockback glass-shattering Scalding Pressure Blasts, weapon-stacking 40%-armor-bypassing fire-dousing steam-cloud-dissolving Superheated Hydro-Gouges, rain/water-invisible +30%-swim/sprint Mist-Walker Shrouds (mobile or anchored), disarmable Single/Repeating 3s-erupting 10m-launching 4s-blinding 4m-torch-snuffing Scalding Geyser Pitfall Traps, 60° 6m-pushback 4s-blinding torch/fire-snuffing packed-ice-melting caster-recoil Scalding Steam-Blast Deluges, cave-safe 14m+ 12s armor-shredding (-1 per 2s up to -6) farmland-hydrating Thermal Condensation Storms, steam-punching Boiler-Knight / 8m blinding-slowing Steam-Vent Obelisk / 5m blinding-splashing Condensation Effigy Eidolons, 16m invisible fog-trail Mist-Slip Blinks, Cloud Condensation Transmutes (air -> Water & mud -> Clay), and milk-immune -2-armor/3s (up to -10) -30%-speed +50%-Lightning-shock Scalding Dissolution Hexes.\n" +
                "▪ Null-R (Ethereal & Paradox Fusion): Wall-phasing 1-pierce slow-drifting 5m-inward-collapsing 1.5s-stunning 3s-silencing 3D White Hole Singularity Orbs (+1 vs Air & Undead, -1 vs Earth & Umbral), projectile-absorbing melee-lifting Singularity Orbit Flows, zero-g pulling Event Horizon Tractor Beams (3s contact -> buff-purging 4s-blinding Annihilation Flash), 6m 4m-inward-pull -> 6m-knockback 4s-blinding buff-stripping aggro-resetting White Hole Antimatter Novas, weapon-stacking 50%-armor-bypassing buff-purging 2s-blinding 3-warp-in-6s Event Horizon Palms, high-jump zero-g-glide Blindness/Darkness-immune level-15-light 50%-arrow-deflecting 4m-repel Event Horizon Bastions (mobile or anchored), disarmable Single/Repeating 4m 3m-airborne-suspending (3s) buff-stripping 4s-blinding White Hole Singularity Traps, 60° 6m-pushback 4s-blinding buff-stripping +50%-undead-smite level-15-light Blinding Antimatter Flare Cones, cave-safe 14m+ 10s 3m-zero-g-lifting buff-stripping undead-smiting & slamming White Hole Singularity Tempests, obstacle-phasing buff-purging undead-smiting White-Hole Paladin / 8m pulling-blinding piercing-lance Event Horizon Spire / 5m White-Hole-Nova Antimatter Effigy Eidolons, 16m mob-shoving aggro-dropping Antimatter Phase Dashes, Null-Slag Dissolution Transmutes (stone & gravel -> Astral Impactite void slag & Glowstone Dust), and milk-immune -2-armor/3s (up to -12) shield-disabling buff-suppressing Antimatter Annihilation Hexes.\n" +
                "▪ Null-U (Ethereal & Paradox Fusion): Wall-phasing 1-pierce slow-drifting 4m-black-hole-collapsing 3s-blinding aggro-wiping 3D Black Hole Singularity Orbs (+1 vs Air & Radiant, -1 vs Earth), arrow-absorbing melee-pulling Abyssal Singularity Orbit Flows, silencing -1-armor/s (up to -4) pulling Void-Umbral Disintegration Streams (3s contact -> 4.5m-inward-pulling 4s-blinding Event Horizon Implosion), completely silent 6m pull-then-blast 4s-blinding aggro-wiping Abyssal Gravity Shockwaves (granting 4s caster Invisibility & silence), weapon-stacking 50%-armor-bypassing 2.5s-shadow-rooting 3-warp-in-6s 25%-lifesteal Spacetime Oblivion Palms, zero-vibration Sculk/Warden-immune -70%-mob-detection high-jump zero-g-glide 50%-arrow-deflecting 3s-blind/silence-retaliating Abyssal Zero-Acoustic Veils (mobile or anchored), disarmable Single/Repeating 4m 3s-floor-pinning 4s-blinding aggro-wiping Shadow-Snare Singularity Mines, 60° 6m-pushback 4s-blinding aggro-wiping -3-armor (6s) torch/fire-snuffing Void-Umbral Disintegration Waves, cave-safe 14m+ 10s inward-pulling 3m-zero-g-lifting blinding & slamming Black Hole Oblivion Tempests, wall-phasing silent 50%-armor-piercing Void-Shadow Stalker / 8m silencing pulling-dart Oblivion Singularity Spire / 5m Abyssal-Gravity-Shockwave Abyssal Silhouette Effigy Eidolons, 16m silent departure-singularity Abyssal Event Horizon Blinks, Abyssal Dark Matter Transmutes (cobble, stone & ores -> Astral Impactite dark matter slag & Blackstone), and milk-immune Blindness/Silence -40%-speed regen-locking Sensory Blackout Hexes (cleansed by Radiant/Restoration magic or eating Mushroom Stew).\n" +
                "▪ Dawn (Ethereal & Paradox Fusion): Zero-g straight-flying 3-pierce slipstream-pushing 5s-Glowing undead-igniting 3D Solar Horizon Javelins (+1 vs Undead & Earth, -1 vs Umbral & Void), Slow-Falling arrow-deflecting melee-hurling Convective Horizon Orbit Flows, blinding staggering 20%-fuel-siphoning Pranic Solar Lances (3s contact -> 6m-knockback 4s-blinding Sunrise Flash), 6m 8m-knockback 3m-airborne 4s-Blindness/Glowing 2x-undead-smiting gas/cobweb-clearing Sunrise Horizon Novas, weapon-stacking 3m-frontal-sweep arrow-deflecting 4m-knockback (+30% sprint & attack speed 5s) Aero-Solar Cleaves, high-jump Slow-Falling Blindness/Darkness-immune 40%-arrow-deflecting 3m-gale/2s-blind-retaliating Dawn-Bringer Solar Shrouds (mobile or anchored), disarmable Single/Repeating dual-purpose Pranic Sunrise Wells (4-heart heal & debuff cleanse for allies OR 8m gale blast vs hostiles), 60° 5m-pushback 6s-undead-solar-fire 6s-Glowing Solar Flare Breaths, cave-safe 14m+ 10s 4m-airborne-launching undead-smiting Darkness/Blindness-stripping 1-HP/s-ally-healing Sunrise Daybreak Tempests, glider-fast blinding Dawn-Strider / 8m Slow-Falling-&-Speed piercing-javelin Sol-Zephyr Spire / 6m Sunrise-Horizon-Nova Daybreak Mirage Effigy Eidolons, 14m silent 1-debuff-cleansing +30%-sprint (5s) Solar Zephyr Blinks, Daybreak Awakening Transmutes (Zombie Villager -> Villager, blackstone/deepslate/dark-oak -> sandstone/terracotta/birch & Rotten Flesh -> Leather), and milk-immune Blindness/Glowing -3-armor undead-burning Solar Blind-Sear Hexes.\n" +
                "▪ Abyss (Ethereal & Paradox Fusion): 3m-vortex-imploding 3s-Blindness/Slowness-II fire-dousing 3D Abyssal Depth Charge Orbs (+1 vs Radiant, Nether & Nature, -1 vs Void & Frozen), fire-dousing melee-absorbing (-40% speed & knockback) Abyssal Maelstrom Orbit Flows, -60%-speed silencing Hydrostatic Trench Torrent Beams (3s contact -> 4m-inward-pulling -3-armor Benthic Implosion), silent 6m 6m-knockback 4s-Blindness/Slowness-III aggro-wiping target-drenching fire-extinguishing Benthic Inversion Shockwaves, weapon-stacking 5m-knockback 4s-land-drowning aggro-dropping Abyssal Drowning Cleaves, Water-Breathing +60%-swim Sculk/Warden-immune -60%-mob-detection ink-blinding Hadopelagic Trench Shrouds (mobile or anchored), disarmable Single/Repeating 4m 3.5s-pinning land-drowning blinding Benthic Maelstrom Pitfalls, 60° 6m-knockback 4s-Blindness/Slowness-II aggro-wiping drenching torch/fire-snuffing Abyssal Ink-Blast Deluges, 2s-telegraphed 3D-monolith 10m-tidal-wave black-water Crushing Trench Monoliths, tentacle-lashing Tentacled Kraken-Husk / 8m whirlpool Trench Spire / 5m silencing-ink-cloud Hadopelagic Effigy Eidolons, 14m zero-sound zero-particle liquid/shadow aggro-dropping Benthic Trench Slips, Hadopelagic Erosion & Darkening Transmutes (sand -> Clay, gravel -> Cobblestone, lava -> Crying Obsidian, Glowstone/Sea Lantern -> Dark Prismarine & smooth stone -> cracked bricks), and milk-immune land-drowning -40%-speed silencing 2x-Lightning Crushing Benthic Drowning Hexes (Hadopelagic Helplessness 2x aquatic monster damage & +50% swim speed).\n" +
                "▪ Aegis (Ethereal & Paradox Fusion): 5m-knockback 2.5s-rooting temporary-rampart-raising 3D Gilded Bastion Shield-Slugs (+1 vs Void & Undead, -1 vs Umbral, Air & Nature), +4-Armor arrow-deflecting melee-battering Gilded Bastion Orbit Flows, enemy-repelling -1-armor/s Citadel Bastion Tether Beams (ally link -> +8 Armor & 50% damage reduction), 6m 8m-knockback +50%-undead-smite spike-raising (+4 ally Armor & 50% KB resist) Gilded Bulwark Rampart Novas, weapon-stacking 6m-knockback 1.5s-stunning +50%-undead-smite -3-armor (+4 caster Armor 5s) Gilded Shield-Bash Strikes, +10-Armor +4-Toughness 75%-KB-resist Blindness/Darkness-immune -25%-physical-damage 40%-thorns Gilded Bastion Citadel Mantles (mobile or anchored, -10% speed), disarmable Single/Repeating 4m 4s-caging -4-armor projectile-blocking Citadel Rampart Vault Mines, 60° 6m-knockback 1s-stunning -3-armor +50%-undead-smite projectile-deflecting Gilded Granite Shrapnel Deluges, 2s-telegraphed 3D-megalith 14m-shockwave monument-raising Gilded Citadel Megalith Cataclysms, stunning armor-shredding Bulwark-Paladin / 8m +6-Armor Citadel Fortress Spire / 6m Bulwark-Rampart-Nova Gilded Granite Effigy Eidolons, 12m 15-HP-tower-shield-decoy (+6 Armor & 50% KB resist 4s) Bulwark Phalanx Steps, curse-cleansing Gilded Petrofaction Transmutes (cobble/deepslate -> Polished Granite/Calcite/Quartz, dirt/gravel -> Clay, Rotten Flesh/Bone -> Bone Block & flowers -> Aegis Rose), and milk-immune -40%-Toughness -40%-speed jump-locking +35%-blunt-damage Petrifying Citadel Sundering Hexes (Fractured Bastion +40% armor-ignoring mob strikes).\n" +
                "▪ Aurora (Ethereal & Paradox Fusion): Zero-drop straight-flying 3-pierce shard-refracting 2s-freezing 5s-Glowing 3D Prismatic Aurora Ribbon-Lances (+1 vs Undead, Nether, Earth & Nature, -1 vs Void), item-pulling fire-quenching Slowness-II Glacial Aurora Spiral Flows, Slowness-IV-stacking Glowing Borealis Prismatic Spectrum Rays (3s contact -> 1.5s-stunning Prismatic Flashbang Shatter), 6m 6m-knockback 2s-stasis-freezing 4s-Blindness/Glowing +50%-undead-smiting Borealis Prismatic Curtain Novas, weapon-stacking 1.5s-solid-freezing +50%-undead-smiting 6s-Glowing -2-armor-shattering Prismatic Aurora Polar Cleaves, +4-Armor Frost-Walker freeze/powder-snow-immune Blindness/Darkness-immune level-12-light Borealis Prismatic Veil Mantles (mobile or anchored, melee Blindness + 2s Frostbite retaliation), disarmable Single/Repeating projectile-reflecting 3s-ice-rooting Cryo-Refractive Mirror Traps, 60° 5m-knockback 2s-freezing 3s-Glowing/Blindness +50%-undead-smiting frosted-ice Borealis Prismatic Fan Deluges, 6s 5-meteor 3D-blue-ice-comet -2-armor Cryo-Solar Comet Barrages, ribbon-lance Borealis-Archon / 8m Frost-Walker & projectile-deflecting Prismatic Aurora Spire / 6m Borealis-Curtain-Nova Cryo-Prism Effigy Eidolons, 14m 2s-frozen-hologram Frost-Walker +30%-sprint (4s) Borealis Prism-Flash Steps, flow-free Polar Cryo-Refraction Transmutes (water -> Packed/Blue Ice, lava -> Obsidian/Crying Obsidian, glass -> Tinted Glass & flowers -> Auroral Buttercup), and milk-immune -50%-attack-speed -40%-speed Glowing frostbite Sub-Zero Polar Stasis Hexes.\n" +
                "▪ Mirage (Ethereal & Paradox Fusion): 2-decoy-splitting 3s-blinding 3s-traitor-scrambling shifting-sand 3D Shimmering Mirage Sand-Darts (+1 vs Water, Void, Blight & Undead, -1 vs Umbral & Nature), 25%-projectile-deflecting level-12-light melee-blinding Mirror Mirage Spiral Flows, 50%-damage-redirecting blinding Phantasm Mirage Tether Beams (3s contact -> 1.5s-stunning mob-taunting Sensory Overload Flash), 6m 6m-knockback 4s-Blindness/Nausea aggro-wiping 3-clone (5s) Shimmering Fata Morgana Shockwaves, weapon-stacking 3s-air-swinging 5s-friend-foe-inverting caster-hiding Phantasmal Paranoia & Traitor Strikes, 3m-displaced 50%-dodge phantom-double Spatial Displacement Glamour Shrouds (mobile or anchored), disarmable Single/Repeating 12m-mob-luring 3m-quicksand (3.5s) False Oasis Lure Glyphs, 60° 4s-Blindness/Nausea 3s-traitor-swinging Hallucinatory Mirage Shimmer Deluges, 10s 8m+ panic-dodging suffocating Mirage Sand-Storm Tempests, 2-afterimage paranoia-striking Mirage-Duelist / 12m illusion-luring Fata Morgana Obelisk / blinding-traitor-bursting Phantom Mirror Effigy Eidolons, 14m 3s-running-clone 2.5s-invisible Fata Morgana Displacement Steps, Hallucinatory Glazing Transmutes (stone/cobble -> Sandstone, deepslate -> Red Sand, lava -> Glass, terracotta -> Sand & Rotten Flesh -> dried jerky), and milk-immune 50%-miss -40%-Toughness swerving caster-hiding Delusional Phantasm Paranoia Hexes (Paranoid Guard-Fumble +35% mob crit & 40% shield fumble).\n" +
                "▪ Wraith (Ethereal & Paradox Fusion): Wall-phasing homing 2-pierce 3s-Wither/Slowness-II 2-heart-leeching 3D Spectral Wraith-Skull Missiles (+1 vs Air, Umbral, Aura & Frozen, -1 vs Radiant & Earth, 20% Harm lifesteal), +4-Armor 20%-physical-to-hunger Incorporeal Soul-Shield Flows, wall-phasing 1.5-heart/s-leeching -50%-speed Incorporeal Soul-Siphon Tether Beams (3s contact -> soul-husk-tearing 1.5s-stunning Soul Severance Detonation), 6m 3s-intangible-disarming -3-armor summon-healing Incorporeal Ghost-Storm Shockwaves, weapon-stacking shield/toughness-bypassing 2-heart-stealing -3-armor 1.5s-stunning Spectral Phasing Palm-Gouges, +8-Armor 100%-KB-immune 25%-magic-reflecting suffocation/wither-immune Sculk/Warden-silent Specter Ectoplasm Armors (mobile or anchored), disarmable Single/Repeating 4s-intangible-stasis life-siphoning Incorporeal Grave-Grip Pitfall Glyphs, 60° 6m-knockback shield-bypassing 3.5s-Blindness/Wither-II -3-armor 3s-silencing Banshee Wail Ectoplasm Deluges, 12m+ swirling 3D-skull Wither-II/Slowness-III Spectral Rift Skull-Vortex Cataclysms, wall-phasing siphoning Wraith-Stalker / 8m silencing -40%-speed Banshee Wail Obelisk / 6m Ghost-Storm-Nova Ectoplasmic Soul-Husk Effigy Eidolons, 12m silent aggro-dropping 2s-speed/intangible Grave-Slip Blinks, Ghostly Ash Transmutes (dirt/grass -> Soul Soil, leaves/foliage -> Cobweb, cobble -> Mossy Cobblestone & Bone Block -> Soul Sand), and milk-immune -50%-damage -40%-speed regen-locking life-transferring Incorporeal Soul-Hollowing Hexes.\n" +
                "▪ Barrow (Ethereal & Paradox Fusion): 6m-knockback 2.5s-mud-rooting burial-earth 3D Tombstone Ossuary Boulder-Slugs (+1 vs Frozen, Amber & Void, -1 vs Radiant, Air & Nature), -25%-physical bone-shrapnel Ossuary Bone-Shield Orbit Flows, downward-dragging -60%-speed -1-armor/s Barrow-Tomb Necrotic Tether Beams (3s contact -> 2s stone-sarcophagus Sepulchral Entombment), 6m Wither/Poison-II 5s-blinding undead/summon-healing (+4 caster Armor) Catacomb Miasma Eruptions, weapon-stacking 6m-knockback 1.5s-stunning 3s-Slowness-IV -3-armor (+3 caster Armor 5s) Barrow-Cairn Tombstone Slams, -40%-mob-detection 4m-Wither/Slowness poison/wither-immune Night-Vision Catacomb Miasma Shrouds (mobile or anchored), disarmable Single/Repeating -3-armor 6m-airborne-launching Cairn Collapse Mines, 60° 6m-knockback -3-armor 3.5s-Blindness/Slowness-III torch/fire-smothering coarse-dirt/gravel Ossuary Bone-Grit & Tomb-Dust Deluges, 6s 10m+ 6-megalith falling 3D -2-armor Megalithic Ossuary Cataclysm Downpours, shield-&-flail taunting/stunning Barrow Skeleton / 8m -40%-speed +4-summon-Armor Cairn Beacon / 5m bone-shrapnel Hollow Bone Effigy Eidolons, 14m taunting-burial-mound (+4 Armor & 50% KB resist 4s) Subterranean Crypt-Tunnel Steps, Megalithic Grave Transmutes (dirt/grass/mud -> Coarse Dirt/Mossy Cobblestone/Cracked Stone Bricks, Rotten Flesh/raw meat -> Bone Block, cobble -> Mossy Cobblestone & wood -> petrified wood), and milk-immune -40%-move/attack-speed jump-locking -40%-Toughness +35%-physical/blunt Petrifying Sepulchral Entombment Hexes (Catacomb Awakening +100% armored skeleton spawn-lure).\n" +
                "▪ Aureole & Vesper (Ethereal Atmospheric Fusions): Shimmering Aureole (Radiant + Air, +1 vs Undead, Earth & Void, -1 vs Umbral: stealth-revealing Luminous Halo Chakrams, arrow-deflecting Luminous Halo Orbit Flows, 3.0s-bursting Aureole Zenith Rays, ally-cleansing Solar Halo Sanctification Novas, Slow-Falling Crowned Halo Arc-Slashes & Aureole Nimbus Crowns, dual-purpose Sanctified Halo Ward-Sigils, Refractive Halo Gales, 10s Zenith Aureole Star-Rains, Aureole Halo-Vanguard / Celestial Crown Spire / Luminous Nimbus Effigy Eidolons, Halo Ascent Steps, 2.5s-channeled Sanctified Halo Transmutes & milk-immune Aureole Halo Brand Hexes) and whispering Vesper (Umbral + Air, +1 vs Radiant, Water & Earth, -1 vs Void: silent aggro-dropping Eventide Dusk Wind-Blades, footstep-cloaking Eventide Vesper Orbit & Whispering Dusk Chain Flows, 3.0s-pulsing Vesper Twilight Gale Tethers, Invisibility-granting Nocturne Whisper Shockwaves, Sculk-silent Eventide Zephyr-Scythes & Cloaks of the Evening Star, Vesper Hush-Wind Traps, Twilight Gale Shears, 10s Vespera Comet Dusk-Tempests, Eventide Vesper-Wraith / Nocturne Gale Obelisk / Dusk-Whisper Silhouette Eidolons, Eventide Whisper-Steps, 2.5s-channeled Eventide Dusk Weathering Transmutes & milk-immune Vesper Nocturne Silence Hexes).\n" +
                "▪ Radiant-Fire, Umbral-Water & Equinox (Caprine Secret Fusions): Purging Radiant-Fire (Radiant + Nether, +1 vs Undead, Frozen & Nature, -1 vs Umbral & Water: Radiant Fire Lances, Solar Prominence Jetstreams, Helios Corona Eruptions, -3-armor Caprine Sunfire Cleaves, Solar-Prominence Seraph / Helios Pyre Obelisk / Incandescent Corona Effigy Eidolons & 2.5x Steam-Cavitation shockwaves against drenched foes), pressurized Umbral-Water (Umbral + Water, +1 vs Radiant, Nature & Nether, -1 vs Void & Frozen: inward-pulling Umbral Water Vortex Orbs, +0.4 Slow Pressurized Cavitation Undertow Flows, Abyssal Cavitation Torrents, -3-armor Cavitation Undertow Cleaves, Cavitation Trench-Stalker / Umbral Undertow Spire / Submerged Shadow Effigy Eidolons & Abyssal Drench priming), and Apex Equinox (Radiant + Nether + Umbral + Water, +1 vs Undead, Frozen, Nature, Nether & Radiant, -1 vs Void & Umbral: twin-polarity Equinox Phase-Inversion Lance-Orbs, Gemini Duality Convergence Beams, Equinox Steam-Cavitation Novas, -4-armor Gemini Scepter Duality Cleaves, Gemini Equinox Archon / Phase-Inversion Crucible Spire / Twin-Polarity Mirage Effigy Eidolons & 2.5s-channeled Phase-Inversion Transmutes).",
                "spell_vital_fusion_mutations", 6, new ItemStack(Items.END_CRYSTAL),
                910f, 0.0f, a_magic + 0.00f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_trinity_and_catalyst_mutations", "Trinity & Catalyst Spell Mutations", "MAGIC",
                "Signature Flow, Form, and Core Effect mutations for Pyre through Oblivion and Chimera.",
                "Overview & Description:\n" +
                "Tier 3 Trinity Fusions and the failed-fusion Chimera Catalyst unleash high-tier sustained beams (5.0s detonation thresholds), 2.5-second held Right-Click channeled Transmutations, 18-second cataclysmic Skyfall storms, and 45-second refreshing Eidolon constructs (including Pyre at 70/85 HP).\n\n" +
                "Trinity & Catalyst Lineup:\n" +
                "▪ Pyre (Tier 3 Trinity Fusion): 3.5m-firestorm 5s-wildfire 5m-knockback ice/snow-vaporizing 3D Combustion Hearth Orbs (+1 vs Void, Frozen, Nature, Glacial & Rime, -1 vs Air), +3-Armor arrow-melting 4s-attacker-burning dart-launching Cremating Wildfire Orbit Flows, projectile-disintegrating -1-armor/1.5s Cremating Wildfire Jetstream Beams (3s contact -> 4.5m 1.5s-stunning 6s-igniting Cataclysmic Flashover), 6m+ 7m-knockback 6s-wildfire plant-charring (+25% caster melee 8s) Raging Wildfire Pyre Novas, weapon-stacking 6s-wildfire -3-armor 5m-knockback ember-arc Cremating Timber-Pyre Cleaves, +8-Armor +2-Toughness Fire/Lava/Freezing-immune ice-melting Pyre Hearth Hearthstone Shrouds (mobile or anchored, -10% speed), disarmable Single/Repeating 4m 4s-pitfall -3-armor jump-locking Cremation Pyre-Pitfall Glyphs, ice-melting -1-armor/2s meat-cooking sand->Glass Combustion Hearth Flame-Throwers, 10s 8m+ 8-meteor falling 3D -2-armor fiery-crater Cremating Pyre Cataclysm Downpours, 45s refreshing 70-HP wildfire-cleaving Pyre-Juggernaut / 85-HP 8m +4-summon-Armor Cremation Pyre Spire / 6m Wildfire-Nova Smoldering Hearth Effigy Eidolons, 14m 3s-burning-decoy Fire-Immune +30%-sprint (4s) Wildfire Flashover Steps, 2.5s-channeled Pyre Ash-Charcoal Transmutes (logs -> Coal Block +20% Charcoal, sand -> Glass, raw food -> cooked, dirt/grass -> Podzol/Rooted Dirt, cobble -> Smooth Stone/Magma Block & saplings/flowers -> Pyre-Ash Cedar/Pyre-Sprout), and milk-immune underwater-burning -40%-Toughness sprint/regen-locking ember-showering Unquenchable Wildfire Cremation Hexes.\n" +
                "▪ Penumbra (Tier 3 Trinity Fusion): Wall-phasing 3.5s-blinding 3m-pulling 3D Penumbral Twilight Eclipse-Bolts (+1 vs Air, Radiant, Nature, Celestial & Aegis [or Undead under Radiant dominance], -1 vs Earth, Void & Undead), 4-sphere +5-Armor +2-Toughness Blindness/Darkness-immune arrow-dissolving melee/spell-hit dart-launching Penumbral Corona-Umbra Binary Orbit Flows, Blindness/Darkness-oscillating Penumbral Event-Lensing Rays (5.0s contact -> 4m-pulling Penumbral Convergence Flash), 6m+ 6m-knockback 4s-Blindness/Glowing undead-smiting (+20% ally Twilight Shimmer dodge 6s) Twilight Corona Novas, weapon-stacking armor-bypassing 3s-blinding -35%-slow-wake (4s) Penumbral Eclipse Cleaves, +6-Armor +2-Toughness Blindness/Darkness-immune 25%-projectile-glancing 30%-attacker-dazzle Penumbral Corona Mantles (mobile or anchored), disarmable Single/Repeating 5m 4s-pulling Penumbral Twilight Trap Glyphs, 60° projectile-vaporizing 3m-knockback 25s-dazing Penumbral Corona-Twilight Fan Deluges, 18s+8s 12m+ 5m-pulling -5-armor 6s-blinding -60%-speed Penumbral Cataclysmic Eclipse Tempests, 45s refreshing 60-HP twin-scythe Penumbral Void-Bladewarden / 80-HP twin-lance +6-Armor +3-Toughness debuff-cleansing Twilight Corona Citadel / 10m 8s-silencing Volatile Eclipse Singularity Effigy Eidolons, 16m 2s-imploding-decoy +30%-sprint +25%-dodge (5s) Penumbral Horizon-Phase Steps, curse-purging Penumbral Eclipse Transmutes (Obsidian/Crying Obsidian <-> End Stone/Sculk, Glowstone <-> Sea Lantern/Shroomlight & Rotten Flesh -> Penumbra Essence), and milk-immune 50%-miss AI-crippling -35%-Toughness regen-locking Penumbral Contrast-Collapse Hexes.\n" +
                "▪ Rime (Tier 3 Trinity Fusion): 3-pierce 3s-rooting 3.5m-shattering (-50% speed 4s) 3D Hoarfrost Rime-Spike Javelins (+1 vs Earth, Nature, Magma & Overgrowth [plus Nether & Arid under Water dominance], -1 vs Void & Undead), 4-icicle +5-Armor +2-Toughness Freeze/Powder-Snow/Slowness-immune arrow-shattering -30%-attacker-chill melee/spell-hit 2s-rooting-dart Crystalline Hoarfrost Spiral Flows, Slowness-IV-stacking Glacial Absolute-Zero Jetstream Beams (5.0s contact -> 2.5s solid-freezing Deep Freeze Shatter), 6m+ 6m-knockback 3s-flash-freezing (+4 ally Armor & 50% fire resist 8s Hoarfrost Carapace) Flash-Freeze Rime Frost-Novas, weapon-stacking -3-armor 2.5s-solid-freezing 5m-knockback 2s-rooting-wake Permafrost Rime-Cleaves, +7-Armor +3-Toughness Freeze/Powder-Snow/Slowness/Fire-immune Packed-Ice-underfoot -35%-attack-speed Hoarfrost Glacial Aegis Mantles (mobile or anchored), disarmable Single/Repeating 4m 4s-chasm 3.5s-rooting -3-armor jump-locking Flash-Freeze Rime Pitfall Glyphs, 60° fire/torch-quenching water-freezing 3m-knockback Slowness-IV -50%-attack-speed 25s-dazing Sub-Zero Blizzarding Rime Cones, 18s+8s 12m+ 10-stalactite falling 3D -5-armor 6s-freezing -60%-speed Glacial Rime Cataclysmic Blizzards, 45s refreshing 65-HP 35%-armor-bypassing 2.5s-freezing Glacial Rime-Vanguard / 85-HP 16m-piercing 8m-root-pulsing +6-Armor +3-Toughness Fire/Freeze-immune Hoarfrost Glacial Citadel Spire / 10m 3.5s-freezing -4-armor Brittle Permafrost Effigy Eidolons, 18m packed/blue-ice Frost-Walker +30%-speed (6s) Permafrost Glacial Slides, Glacial Cryo-Crystallization Transmutes (water -> Packed/Blue Ice, lava -> Obsidian/Crying Obsidian, dirt/grass -> Permafrost, mud -> Clay, sand -> Quartz/Calcite & air vapor -> water/ice), and milk-immune enchantment-suppressing -30%-Toughness 0.5s/3s-stunning Sub-Zero Cryo-Numbness Hexes.\n" +
                "▪ Spring (Tier 3 Trinity Fusion): Ally-mending (3 hearts + Regen II 4s) / Undead-smiting (+50% damage & 3s root) 5m-knockback vernal-flora 3D Vernal Blossom Aquifer-Orbs (+1 vs Undead, Water, Earth, Soulfire & Blight [plus Nether & Arid under Water dominance], -1 vs Umbral), 4-droplet +5-Armor +2-Toughness Drowning/Poison/Wither-immune projectile-to-1-HP-mist melee-siphoning melee/spell-hit 2s-rooting/ally-healing Vernal Blossom-Aquifer Spiral Flows, 3-HP/s-siphoning Slowness-III / ally-cleansing (+30% attack speed) Photosynthetic Life-Tethers (5.0s contact -> 8m-knockback +4-Absorption-Hearts Vernal Bloom Supercharge), 6m+ 7m-knockback Undead-smiting crop-maturing (+20% speed, +3 Armor & Regen II 8s Vernal Vigor) Vernal Rebirth Blossom-Novas, weapon-stacking +50%-Undead-smite -3-Undead-armor 5m-knockback 2.5s-rooting/2-heart-healing Vernal Blossom-Cleaves (or ally Touch of Spring debuff cleanse + 3 Absorption Hearts), +6-Armor +2-Toughness Drowning/Poison/Wither/Fire-immune Water-Breathing +30%-swim 1-heart/3s-regen 5m-ally-healing/cleansing Vernal Fountainhead Mantles (mobile or anchored), disarmable Single/Repeating dual-purpose Bubbling Vernal Aquifer Well Glyphs (ally 5-heart heal + cleanse + Regen II 6s OR hostile 4m 4s Geyser Chasm -3 armor & Undead holy-water drowning), 60° ally-healing (1.5 hearts/s) 3m-knockback -50%-attack-speed 25s-dazing Vernal Rejuvenation Torrent Cones, 18s+8s 12m+ -5-armor Undead-smiting 1-heart/s-healing hunger-filling Regen-II/Resistance-I crop-maturing Vernal Miracle Downpours, 45s refreshing 65-HP 35%-armor-bypassing 2-heart-pollen-healing Vernal Bloom-Bladewarden / 85-HP 16m-piercing 8m-3-heart-healing/cleansing +6-Armor +3-Toughness Water-Breathing Aquifer Springwater Font Spire / 10m 8m-knockback -4-armor full-ally-restore Regen-III Blossoming Vernal Nectar Effigy Eidolons, 14m aggro-shedding 4s-Undead-undetectable Petal-Warp Blinks, Vernal Purification & Greening Transmutes (Netherrack/Soul Sand/Sculk -> Grass/Moss/Farmland, 6m Farmland hydration, Zombie Villager curing, Rotten Flesh -> Leather/Beef/Pork, crop maturation & fluid/potion purification), and milk-immune 1s/4s-stunning -50%-speed -40%-attack-speed -35%-Toughness Undead-smiting 1-heart-dew-orb-dropping Uncontrolled Vernal Overgrowth Hexes.\n" +
                "▪ Static (Tier 3 Trinity Fusion): 3m-in-flight-zapping armor-magnetizing 5m-EM-burst 5m-knockback -3-armor 3D Dielectric Ball-Lightning Mortars (+1 vs Earth, Water, Void, Glacial & Vapor, -1 vs Nature [plus Void under Air dominance]), 4-sphere double-helix +5-Armor +2-Toughness Lightning/Fall/Slowness-immune metallic-arrow-vaporizing 1s-attacker-paralyzing melee/spell-hit 2s-rooting 3-target-arcing Galvanic Tesla Orbit Flows, secondary-arcing -1-armor/1.5s item-magnetizing Dielectric Breakdown Arc-Stream Beams (5.0s contact -> 4.5m 3.0s-paralyzing Catastrophic Dielectric Flashover), 6m+ creeper-disabling aggro-clearing 2.5s-paralyzing Ground-Discharge EMP Shockwaves, weapon-stacking creeper-defusing 8m-knockback Dielectric Palm Overloads, +7-Armor +3-Toughness Lightning/Fall/Slowness/Kinetic/Thorns-immune +25%-sprint/attack-speed arrow-vaporizing 1.5s-paralyzing Dielectric Faraday Shrouds (mobile or anchored), disarmable Single/Repeating 8m 5-hostile-tethering -3-armor shared-shock Galvanic Arc-Snare Sigils, 60° arrow-melting 3m-knockback weapon-magnetizing -50%-attack-speed 25s-dazing High-Voltage Static Arc-Fan Deluges, 18s+8s 12m+ downward-pinning -5-armor 3s-paralyzing creeper-disabling -60%-speed sprint-shocking Galvanic Tesla Cataclysmic Tempests, 45s refreshing 65-HP twin-khopesh dash-striking 35%-armor-bypassing 2s-paralyzing Galvanic Arc-Vanguard / 85-HP 16m-lightning-beam 8m-EMP-pulsing +6-Armor +3-Toughness Lightning/Fall-immune Dielectric Tesla Citadel Spire / 10m 8m-knockback -4-armor 4s-paralyzing Volatile Dielectric Spark Effigy Eidolons, 14m silent aggro-shedding spark-trail Ionized Slipstream Steps, Dielectric Electrolysis & Vitrification Transmutes (raw iron/copper ores & items -> refined ingots +25% bonus yield, sand -> Glass/Tinted Glass, cobble/gravel -> Deepslate, machinery/battery recharging & water -> dry air), and milk-immune 3s-interrupting -50%-speed -40%-attack-speed -35%-Toughness 4m-secondary-arcing Galvanic Nerve-Spasm Hexes.\n" +
                "▪ Sylvan (Tier 3 Trinity Fusion): +50%-Undead-smiting 3s-rooting -3-armor 4s-briar-cluster (-50% speed) 3D Elderwood Sun-Bough Javelins (+1 vs Water, Earth, Undead, Barrow & Wraith [or Void, Undead, Barrow & Wraith under Earth dominance], -1 vs Nether & Air), 4-prism +20%-spell-damage +5-Armor +2-Toughness Poison/Wither-immune sunlight-Materia-regenerating 1.5s-attacker-rooting melee/spell-hit 2s-rooting-dart Photosynthetic Sun-Canopy Orbit Flows, 2m/s-pulling Undead-combusting 1-heart/s-ally-healing Canopy Solar-Root Tether Beams (5.0s contact -> 8m-knockback 3.0s-root-cage Primeval Arbor Overgrowth), 6m+ 7m-knockback Undead-smiting 3s-rooting crop-maturing (+6 Armor, +2 Toughness & KB resist 8s Ironwood Barkskin) Primeval Sylvan Canopy Novas, weapon-stacking +50%-Undead-smite -3-armor 6m-knockback 2.5s-rooting 2s-root/ally-Regen-I-arc Elderwood Canopy-Cleaves, +7-Armor +3-Toughness Poison/Wither/Blindness-immune 12-hit 50%-damage-to-Materia-fuel Primeval Photosynthetic Aegises (mobile or anchored), disarmable Single/Repeating 3m-proximity 5s-blinding airborne-launching -3-armor Canopy Solar-Mines, 60° ally-Poison/Wither-purging arbor-flame -50%-attack-speed 25s-dazing Canopy Solar-Flare Breaths, 16s+8s 10m+ 8-boulder falling 3D & 0.4s-seed airborne-launching -5-armor Undead-smiting -60%-speed Sun-Canopy Orbital Meteor Barrages, 45s refreshing 70-HP 35%-armor-bypassing 2.5s-rooting Ironwood Juggernaut / 85-HP 16m-boulder 8m-root-wave +6-Armor +3-Toughness KB-resistant Petrified Monolith Sentry / 35%-melee-reflecting 10m -4-armor 4s-root-cage Thorn-Bramble Effigy Eidolons, 16m upward/forward 6s-Slow-Falling/fall-immune aggro-shedding Canopy Solar-Glide Steps, Petrified Amber-Bark Fusion Transmutes (logs -> Amber-Wood, clay -> floral Terracotta, 6m crop/sapling maturation & Netherrack/Soul Sand -> Moss/Ferns), and milk-immune 1s/3.5s-stunning -60%-speed -40%-attack-speed -35%-Toughness +50%-Undead 1-heart-golden-acorn Petrifying Arbor-Root Entombment Hexes.\n" +
                "▪ Miasma (Tier 3 Trinity Fusion): Airborne-knocking -3-armor 4s-blinding-cloud 3D Putrid Swampland Gas-Pods (+1 vs Frozen, Earth, Oasis & Taiga [or Nether, Arid, Frozen, Oasis & Taiga under Water dominance], -1 vs Umbral, Radiant & Nether), 4-target 6m 60%-damage Slowness-II -25%-Toughness (5s) Virulent Contagion-Chain Flows, 1.5m/s-dragging 1-heart/1.5s-draining Decomposing Quagmire Siphon Rays (5.0s contact -> downward-dragging 4.0s-root Wither-II Swamp Quagmire Collapse), 6m+ 7m-knockback -3-armor aggro-resetting (10s Poison/Wither/Hunger Septic Immunity) Putrescent Swamp-Blight Novas, weapon-stacking -3-armor 6s-Poison-II 3m-sludge-puddle (2.5s root & +25% incoming damage) Septic Quagmire Palm-Gouges, +7-Armor +3-Toughness Poison/Wither/Hunger/Drowning-immune 35%-melee-reflecting (-2 attacker armor) water/mud-solidifying Putrescent Mire-Carapaces (mobile or anchored), disarmable Single/Repeating 8m-launching buff-purging +50%-fall-vulnerability (6s) Pressurized Septic Gas-Geysers, projectile-repelling 2-hunger-bar-draining 25s-dazing 3s-interrupting Choking Bog-Gas Fans, 18s+8s 12m+ 8-boulder falling 3D flat-knocking -5-armor -60%-speed poisoning Cataclysmic Miasmic Bog-Downpours, 45s refreshing 65-HP mud-ambushing 2-heart-siphoning 3s-blinding Septic Bog-Stalker / 80-HP 3s 6m airborne-launching -2-armor buff-purging Cadaverous Geyser Pylon / 12m-taunt 10m -3-armor 4s-blinding Decomposing Bog-Husk Eidolons, 14m enemy- & fence/bar-phasing 3s-coughing aggro-shedding Putrid Miasma Phase-Shifts, 2.5s-channeled Virulent Quagmire & Peat Fusion Transmutes (dirt/grass/mud -> 3x-mushroom/wart double-harvest Bog Peat, water -> Poison-II-bottling Algae Swamp Water & rotten flesh/spider eyes -> +25% slime balls & bone meal), and milk-immune -25%-Max-HP regen-locking -35%-Toughness 3.5s-bile-vomiting Virulent Septic Pestilence Hexes (+120% slime/witch/arthropod Pestilence Pheromone Trail).\n" +
                "▪ Genesis (Tier 3 Trinity Fusion): +50%-Undead/Oblivion/Wraith-smiting (-3 armor) 4m-amniotic-splash (3-heart Regen-II ally mend & 2s radiant-water foe root) 3D Primordial Dawn-Tear Globules (+1 vs Undead, Oblivion & Wraith [or Nether, Arid, Oblivion & Wraith under Water dominance], -1 vs Umbral), 4-lotus projectile-dissolving 1-heart/s +20%-speed ally-mending 5m-knockback 3s-blinding melee/spell-hit-dart Dawn-Tide Lotus Orbit Flows, Undead/Oblivion/Wraith-smiting 2-heart/s + saturation ally-healing Primordial Genesis Creation Rays (5.0s contact -> 8m-knockback -5-armor Cataclysmic Rebirth Pulse + 15s +6-Absorption-Heart Speed-II Aegis of the First Dawn), 6m+ 8m-knockback -3-armor debuff-curing (5s 1-heart/s +4-Armor +2-Toughness Aura of Inception) Dawn-Tide Rebirth Novas, weapon-stacking +50%-smite -3-armor 6m-knockback 3m-Amniotic-Waters-of-Origin (2-heart + Saturation ally mend / 2.5s root & +25% vulnerability) Primordial Inception Palm-Strikes, +7-Armor +3-Toughness Blindness/Darkness/Wither/Poison/Drowning-immune (+50% swim) 40%-damage-absorbing (Regen II + Genesis Materia fuel) 4m-knockback 3s-blinding Amniotic Genesis Shrouds (mobile or anchored), disarmable Single/Repeating dual-purpose Well of Creation & Cleansing Geysers (ally step -> 6-heart curse-curing +4-Absorption-Heart 30s Fountain of Inception; hostile step -> 10m-launching buff-purging -3-armor +50%-fall-vulnerability Cataclysmic Cleansing Geyser), debuff/curse-purging 2-heart/s + hunger ally-mending +50%-smiting (-1 armor/s up to -4) 25s-dazing -50%-speed Dawn-Tide Rejuvenation Deluges, 18s+8s 12m+ 8-boulder falling 3D flat-knocking -5-armor +1-heart/s-ally-healing -60%-speed Cataclysmic Waters of Creation Downpours, 45s refreshing 70-HP 35%-armor-bypassing 3s-blinding Solar-Hydro Templar / 80-HP 3-target 16m golden-water-beam (-2 armor/hit) +6-Armor +3-Toughness Dawn-Glory Spire / 14m-taunt 10m -4-armor 4s-blinding 6-heart-ally-healing Amniotic Water-Phantom Eidolons, 18m knock-aside 4s-blinding smiting aggro-shedding Dawn-Glory Solar Slipstreams, 2.5s-channeled Primordial Creation & Genesis Rebirth Fusion Transmutes (instant Zombie-Villager cure, Netherrack/Soul Sand/Basalt -> Grass/Clay/Flowering Azalea, Water -> debuff-curing 2x-crop Sacred Dawn Water & gear curse purge), and milk-immune -25%-Max-HP heal-blocking -35%-Toughness attack-staggering 1-heart/3.5s-true-damage opponent-spark-healing Hyper-Cellular Genesis Destabilization Hexes.\n" +
                "▪ Oblivion (Tier 3 Trinity Fusion): Underwater-burning 5m-shattering -3-armor 5s-Wither-II + Blindness 3D Stygian Hellfire Annihilation Skulls (+1 vs Radiant, Nature, Frozen, Genesis & Aura, -1 vs Water & Void), 4-target 6m 60%-damage 4s-ash-fire -30%-Toughness (5s) Entropic Ash-Chain Flows, projectile-vaporizing -1-armor/s 1.5-heart/s-draining Stygian Extinction Erasure Beams (5.0s contact -> 6m 8m-knockback -5-armor Wither-III + Darkness Extinction Flashover), 6m+ 8m-knockback -4-armor 5s-Blindness/Wither-II (5s projectile-vaporizing torch-snuffing -70%-detection 1-heart/s-draining Oblivion Void-Shroud) Stygian Extinction Novas, weapon-stacking -4-armor 4s-shield-disabling 6s-Stygian-Conflagration (1-heart/s burn + hunger drain + healing lock) Stygian Extinction Palm-Cleaves, +8-Armor +3-Toughness Fire/Lava/Wither/Blindness/Darkness-immune -15%-speed 40%-melee-reflecting (-2 attacker armor) lava/water-solidifying Stygian Extinction Armors (mobile or anchored), disarmable Single/Repeating 4m-suction -> 8m-launching buff-purging -4-armor +50%-fall-vulnerability (6s) Oblivion Singularity Mines, 60° projectile-vaporizing 1.5-hunger-draining -1-armor/s (up to -4) 25s-dazing Crematorium Shadow-Breath Cones, 18s+8s 12m+ 8-meteor falling 3D flat-knocking -5-armor -60%-speed Cataclysmic Stygian Meteor Downpours, 45s refreshing 75-HP 35%-armor-bypassing 6m-knockback 5s-stygian-fire Stygian Dread-Juggernaut / 85-HP 16m-skull-mortar 8m -1-armor/s 1-heart/s Extinction-Aura Pyre of Nonexistence Obelisk / 14m-taunt 35%-melee-reflecting 10m -4-armor 5s-Wither-II/Blindness Smoldering Wither-Effigy Eidolons, 16m phasing 4s-Wither-II/Blindness aggro-shedding Fire/Fall-immune (5s) Abyssal Hell-Rift Steps, 2.5s-channeled Stygian Desolation & Ash-Slag Smelting Transmutes (logs -> Coal Block +25% Charcoal, sand/dirt/grass -> Soul Sand/Soul Soil/Basalt, water -> Obsidian +25%, cobble/stone -> Blackstone/Magma Block & +30% furnace speed), and milk-immune -30%-Max-HP heal-blocking -40%-Toughness -35%-attack 1.5-heart/3.5s-underwater-hellfire Stygian Oblivion-Extinction Hexes (+120% Blaze/Phantom/Wither-Skeleton Stygian Extinction Scent).\n" +
                "▪ Chimera (Dynamic Base-4 Catalyst): Dynamic Air/Earth/Water/Nether roulette spells (+1 vs Undead, Blight, Soulfire & Blood, -1 vs Umbral), 5.0s Discordant Meltdown beams, 45s refreshing 75-HP Chimeric Juggernaut / 85-HP Chromatic Crucible Spire / Unstable Hybrid Effigy Eidolons, 2.5s-channeled Chimeric Catalytic Metamorphosis Transmutes, and milk-immune Discordant Chimeric Mutation Hexes.",
                "spell_ethereal_paradox_mutations", 7, new ItemStack(Items.NETHER_STAR),
                1000f, 0.0f, a_magic + 0.01f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_apex_and_prismatic_mutations", "Apex & Prismatic Spell Mutations", "MAGIC",
                "Signature Flow, Form, and Core Effect mutations for Aether, Entropic, Celestial, and Prismatic.",
                "Overview & Description:\n" +
                "Tier 4 Apex Fusions and the refined Prismatic Catalyst unlock 50% armor-bypassing strikes, 20-second cataclysmic Skyfalls, 2.5-second held Right-Click channeled area Transmutations, and 45-second refreshing 90-100 HP Eidolon Triads.\n\n" +
                "Apex & Prismatic Lineup:\n" +
                "▪ Aether (Tier 4 Apex Fusion): Gravity-immune wall-phasing 4-pierce 7m-detonating 4-homing-spike (-5 armor & 5s shield disable) 3D Apex Celestial Meteorites (+1 vs Earth, Nether, Void, Magma, Dust & Overgrowth, -1 vs Void, Nature, Frozen & Arid), 4-orb wall-phasing projectile-vaporizing homing-dart (-2 armor) Quintessential Quad-Harmonic Orbit Flows, wall-phasing -2-armor/s zero-g Quintessential Firmament Rays (5.0s contact -> 12m-knockback -6-armor buff-purging 5s-Levitation/Stun Cataclysmic Firmament Supernova), 10m+ 10m-airborne-launching -5-armor (12s +10-Armor +5-Toughness fall/drowning/suffocation-immune 3D-flight Transcendent Firmament Aegis) Quintessential Firmament Resonance Novas, weapon-stacking 50%-armor-bypassing -5-armor 5s-shield-disabling 6m-splash 10m-airborne 5m-vacuum-fissure Quintessential Firmament Sunders, +10-Armor +5-Toughness fall/drowning/suffocation-immune -80%-detection 4m-projectile-vaporizing 6m-anti-gravity 3D-flight Transcendent Firmament Quintessence Shrouds (mobile or anchored), disarmable Single/Repeating 4m-trigger -> 8m-pillar 12m-upward-launching -5-armor buff-purging 5s-Levitation/Weakness-III -> hyper-gravity ground-slam Quintessential Firmament Inversion Vortex Sigils, wall-penetrating -5-armor projectile-vaporizing 8m-launching 25s-dazing -50%-speed Quintessential Firmament Deluges, 20s+10s 14m+ 8-spire falling 3D flat-knocking -6-armor (-70% speed, zero-g & 1.5 hearts/s crushing) Cataclysmic Firmament Skyfalls, 45s refreshing 90-HP 50%-armor-bypassing -3-armor 8m-airborne Firmament Archon-Colossus / 100-HP 18m wall-phasing mortar (-2 armor) 10m -1-armor/s ally-cleansing Apex Firmament Spire of Equilibrium / 16m-taunt 40%-damage-reflecting 12m -5-armor 5s-suspending Harmonized Quintessence Effigy Eidolons, 20m wall-phasing 6m-departure-vacuum 8m-arrival-knockback (-3 armor) 8s-3D-flight/fall-immune aggro-shedding Firmament Ascension Steps, 2.5s-channeled Quintessential Firmament Genesis Transmutes (Stone/Deepslate/Netherrack/End Stone -> Calcite/Quartz/Amethyst/Gilded Blackstone, curse purge + 35% +1 enchant tier, mob drops -> +25% Aether Distillate + Amethyst Crystals & air -> Purified Aetheric Spring Water), and milk-immune -80%-crawl jump-locking -50%-Toughness 50%-weapon-recoil 1.5-heart/3s-crushing Apex Gravitational Collapse Hexes (+50% aerial/charge mob Positional Crushing Vulnerability).\n" +
                "▪ Entropic (Tier 4 Apex Fusion): Wall-phasing 6-pierce 50%-armor-bypassing 7m-Thermodynamic-Singularity-Well (-5 armor, 6s Wither III + Hemorrhage & 30% lifesteal) 3D Entropic Singularity Skull-Orbs (+1 vs Air, Radiant, Nature, Frozen, Celestial, Aegis & Aurora, -1 vs Earth, Void, Radiant, Nether & Umbral), 5-target 8m wall-phasing 70%-damage -3-armor heal-blocking health-siphoning Abyssal Sanguine-Void Chain Flows, wall-phasing -2-armor/s 1-heart/s-siphoning arrow-disintegrating Entropic Oblivion-Siphon Rays (5.0s contact -> 12m-knockback -6-armor buff-purging 5s-Blindness/Wither-III/Slowness-IV Apex Event Horizon Cataclysm), 10m+ vacuum-imploding -> 10m-blasting -5-armor (12s +10-Armor +5-Toughness Wither/Poison/Blindness-immune 40%-reflecting 25%-lifestealing Apex Entropic Shroud) Entropic Singularity Implosion Novas, weapon-stacking 50%-armor-bypassing -5-armor 5s-shield-disabling 35%-lifestealing 5s-rot-fissure (-60% speed & Wither II) Entropic Singularity Cleaves, 6m-torch-snuffing -80%-detection +10-Armor +5-Toughness Wither/Poison/Blindness/Darkness-immune 4m-arrow/trident-vaporizing 6m 1.5-heart/s-draining Abyssal Event Horizon Mantles (mobile or anchored), disarmable Single/Repeating 4m-trigger -> 8m-vacuum 12m-upward-launching -5-armor buff-purging 5s-Wither-III/Hemorrhage/Blindness -> ground-slam Entropic Singularity Collapse Sigils, wall-penetrating -5-armor wood-incinerating water-boiling 25s-Thermodynamic-Rot-Frenzy Entropic Oblivion-Flame Deluges, 20s+10s 14m+ 8-monolith falling 3D flat-knocking -6-armor (-70% speed, Wither III & 2.0 hearts/s life-drain) Cataclysmic Entropic Skyfalls, 45s refreshing 90-HP 50%-armor-bypassing -3-armor 35%-siphoning 8m-knockback Entropic Dread-Titan / 100-HP 18m wall-phasing singularity-mortar (-2 armor) 10m 1.5-heart/s -1-armor/s blinding Apex Event Horizon Monolith / 16m-taunt 40%-damage-reflecting 12m -5-armor 5s-Wither-III/Blindness Smoldering Void-Husk Effigy Eidolons, 20m wall-phasing 8m-departure-black-hole (-4 armor & 4s Blindness/Wither-II) 8s-invulnerable aggro-shedding Event Horizon Phase-Slips, 2.5s-channeled Apex Thermodynamic Dissolution & Corruption Transmutes (Stone/Cobble -> Blackstone/Deepslate/Crying Obsidian, Dirt/Grass -> Soul Sand/Sculk, plants -> Wither Roses, mob drops -> +25% Blood/Void Essence & damaged metal gear -> +35% ingots/nuggets + slag), and milk-immune -30%-Max-HP heal-blocking -50%-Toughness 1.5-heart/3s-leeching bone-spasm Apex Thermodynamic Decay & Exsanguination Hexes (32m +200% void-horror Apex Heat-Death Influx).\n" +
                "▪ Celestial (Tier 4 Apex Fusion): Wall-phasing shield-piercing 4-pierce 50%-armor-bypassing 3.5x-Undead/Demonic/Abyssal-smiting 6m-Holy-White-Hole-Singularity (-5 armor, 8s Blindness & party health siphon) 3D Holy Solar Singularity Darts (+1 vs Undead, Water, Earth, Oblivion, Wraith & Barrow, -1 vs Umbral & Void), 4-orb projectile-to-healing-starlight 50%-bypassing blinding-dart 4m 1-heart/3s-healing Holy White-Hole Star-Orbit Flows, wall-penetrating -2-armor/s blinding ally-healing fuel-refilling Holy Pranic Fusion Beams (5.0s contact -> -6-armor 12s-Blindness holy-vortex -> 10m-knockback Celestial-Lily-blooming Cataclysmic Supernova Collapse), 10m+ 8m-knockback projectile/necrotic-summon-vaporizing -5-armor (15s +10-Armor +5-Toughness Wither/Poison/Blindness-immune 40%-holy-retaliation Celestial Ascendance Shroud) Holy Supernova Dawn-Shockwaves, weapon-stacking 50%-armor-bypassing -5-armor 5s-shield-disabling 35%-party-health/fuel-leeching 6m-knockback Holy-Blindness/Brand Holy Supernova Cleaves, +10-Armor +5-Toughness Wither/Poison/Darkness/Blindness-immune -80%-detection 4m-projectile-to-healing-starlight white-hole-retaliating Holy Celestial Supernova Shrouds (mobile or anchored), disarmable Single/Repeating dual-purpose Holy White-Hole Sigils (ally step -> instant 10-heart heal + Regen III + cleanse; 4m hostile step -> 10m-vortex 12m-airborne-launch -5-armor 10s-Blindness -> ground slam), wall-penetrating ally-cleansing 12s-Regen-III 50%-armor-bypassing -5-armor 25s-Divine-Stupefaction Holy Dawn-Deluge Cones, 20s+10s 14m+ 8-spire falling 3D 3.5x-Undead/Abyssal -6-armor flat-knocking (10s inward-pulling holy-fire & ally health/hunger/fuel Consecrated White-Hole Singularity Zone) Cataclysmic Supernova Starfalls, 45s refreshing 100-HP 50%-armor-bypassing -3-armor undead-smiting 35%-party-healing 8m-knockback Celestial Seraph-Colossus / 100-HP 18m wall-phasing white-hole-mortar (-2 armor) 10m Genesis-Field (-2 armor/s & 6m healing/smiting waves) Apex White-Hole Dawn Spire / 16m-taunt 40%-holy-fire-reflecting 10m -6-armor 8s-Blindness full-party-healing Holy Genesis Effigy Eidolons, 20m wall-phasing aggro-shedding 6s-3D-flight/Slow-Falling Holy-Dawn-Decoy (6s Blindness + flashbang if struck) Celestial Supernova Ascendance Steps, 2.5s-channeled Celestial Genesis & Consecration Transmutes (max-discount Zombie Villager cure, Netherrack/Soul Sand/Sculk -> Calcite/White Terracotta/Flowering Azalea Moss, Rotten Flesh/Spider Eyes -> +25% Golden Carrots/Glistering Melons & curse purge into +1 divine blessing), and milk-immune 2x-Undead/Demonic/Abyssal holy-burn heal/buff-blocking 50%-fumble -40%-Toughness Divine Genesis Brand / Holy Supernova Overload Hexes.\n" +
                "▪ Prismatic (Refined Catalyst): Zero-drop 6-ricochet projectile-refracting -4-armor/bounce 3D Prismatic Oscillating Light-Discs (+1 vs Undead, Blight, Soulfire & Blood, -1 vs Umbral, blinding 5m rainbow nova + 5-heart wounded-party heal on final bounce), 4-lens projectile/magic-refracting (+20% ally attack speed 4m) seeking-rainbow-dart Kaleidoscope Orbit Flows, wall-phasing 3-way-splitting (1.5 hearts/s siphon & -2 armor/s) Bifurcated Rainbow Spectrum Rays (5.0s contact -> -5-armor 4.0s-paralyzing party-absorption-shielding Prismatic Meltdown), 10m+ hazard/cloud-purging -5-armor (8-heart party heal & cleanse) Rainbow Bloom Shockwaves, weapon-stacking 50%-armor-bypassing -5-armor 4s-disarming (-65% attack) 4s-Blindness 10s-Glowing Prismatic Crystalline Palm-Shatters, Fire/Lava/Drowning-immune Slow-Falling-gliding 5m-Undead/Blight-burning Chromatic Dispersion Auras (mobile or anchored), disarmable Single/Repeating 4m-trigger -> 5s stained-glass-encasement weapon-dropping -4-armor Refractive Prism-Vault Glyphs, wall-penetrating ally-cleansing (+30% speed 12s) projectile-deflecting -5-armor 25s-dazing Chromatic Prismatic Deluge Cones, 20s+10s 14m+ 8-spire foliage/glass-phasing falling 3D (permanently materializing Sea Lantern/Amethyst/Quartz/Calcite spires) -6-armor knocking-down Chromatic Star-Showers (10s +100%-ally-attack-speed Jump-Boost-III corrupt-burning Crystalline Resonance Field), 45s refreshing 100-HP flying piercing-javelin Prismatic Valkyrie / 100-HP 12m 100%-projectile/magic-reflecting Refractive Mirror Monolith / 16m-taunt 10m-blinding 15s-complete-party-invulnerability Sacrificial Solar Relic Eidolons, 18m wall-phasing aggro-shedding 2s-invisible flashbang-Prismatic-Mirror-Decoy Refractive Phase-Steps, 2.5s-channeled 8m fuel-free 1x-yield Prismatic Ore Metamorphosis Transmutes (instant ore->ingot smelting + 10% chance to transmute into a random ore up to Diamond), and milk-immune 50%-fumble -40%-Toughness buff-inverting 2x-Undead/Demonic/Blight/Blood-burning Refractive Dyschromia / Chromatic Overload Hexes.",
                "spell_trinity_and_catalyst_mutations", 8, new ItemStack(Items.AMETHYST_CLUSTER),
                1090f, 0.0f, a_magic + 0.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_eschaton_and_singularity_mutations", "Eschaton & Singularity Spells", "MAGIC",
                "Tier 5 Eschaton, Tier 6 Singularity, bottled Transmute Elixirs, and +5 enchantment elevation.",
                "Overview & Description:\n" +
                "The pinnacle of Spellcrafting across Empyrean, Cataclysm, and Terminus (Tier 5 Eschaton: 60% armor bypass, 24s Skyfalls, 60s / 110-120 HP Eidolons) and Eschaton, Apotheosis, and Entropica (Tier 6 Singularity: 75% armor bypass, 30s Skyfalls, 90s / 140-150 HP Eidolons).\n\n" +
                "Eschaton, Singularity & Bottled Elixirs:\n" +
                "▪ Empyrean (Tier 5 Eschaton Fusion): Wall-phasing 8-pierce 60%-armor-bypassing 8m-Siphoning-Solar-Root-Web (3.5s briar root, -6 armor & 35% damage->party absorption) 3D World-Tree Siphoning Seed-Pods (+1 vs Undead, Water, Earth, Nether, Void, Oblivion, Wraith, Barrow & Blight, -1 vs Umbral), 4-pod wall-phasing projectile/spell-vaporizing seeking-tendril (2.0s root, -3 armor & party absorption siphon) World-Tree Siphoning Root-Web Orbit Flows, wall-phasing -2-armor/s aerial-grounding party-health/saturation-siphoning Sustained Root-Lance Sunbeams (5.0s channel -> 12m-knockback -7-armor buff-purging 5.0s-root 10m-azalea-blooming 4-heart-ally-healing Canopy Cataclysm), 12m+ 10m-knockback +60%-Undead/Dark-smiting -6-armor 4.0s-rooting World-Tree Heartwood Bastion Novas (16s +12-Armor +6-Toughness Poison/Wither/Drowning/Hunger-immune party-absorption Aegis of the Infinite Life), weapon-stacking 60%-armor-bypassing -6-armor 6.0s-shield-disabling 4.0s-rooting 8m-tendril-siphoning Siphoning World-Tree Root-Cleaves, +12-Armor +6-Toughness Suffocation/Drowning/Poison/Wither/Hunger-immune -85%-detection 5m-arrow/trident-petal-vaporizing 6m 2.0-hearts/s-true-damage->party-absorption Living Titan Bark & Canopy Mantles (mobile or anchored), disarmable Single/Repeating dual-purpose World-Tree Siphoning Root-Vault Sigils (ally step -> 10-heart heal + curse cure + 45s +8-Absorption-Hearts; 5m hostile step -> 8m 5.0s golden-titan-root-cage -6-armor buff-purging 40%-health->golden-healing-dewdrops), wall-penetrating -6-armor projectile-vaporizing 3.0s-rooting 30s-dazing (-60% speed) Solar-Verdant Spore-Web Deluges, 24s+12s 16m+ 8-megalith falling 3D (permanently materializing Materia-Echo Heartwood, Moss, Flowering Azalea & Sacred Loam) -7-armor dark-smiting Cataclysmic World-Tree Canopy Skyfalls (12s -70%-speed 4s-periodic-root +2-hearts/s Saturation +6-Armor World-Tree Consecrated Soil), 60s refreshing 110-HP 60%-armor-bypassing -4-armor 3.0s-rooting 40%-absorption-siphoning Yggdrasil Arboreal Juggernaut / 120-HP 20m seeking-root-seed-mortar (-3 armor) 16m Sanctuary-Field (+8 Armor, +4 Toughness & 10-HP absorption) Heartwood Canopy Obelisk / 16s 16m-taunt 45%-melee-reflecting 14m true-damage (-6 armor, 5.0s root & 8-heart ally heal) Golden Willow Effigy Eidolons, 22m ceiling-phasing 6m-departure-root-blast (3.0s root) 10s-3D-flight/Slow-Falling ground-dewdrop aggro-shedding Solar Slipstream Ascents, 2.5s-channeled World-Tree Genesis & Vitality Consecration Transmutes (Stone/Deepslate/Netherrack -> Sacred World-Tree Heartwood/Flowering Azalea Moss/Sacred Loam, curse purge + 50% +1 enchant tier, max-discount Zombie Villager cure & 3m standing water -> bottled Dew of the World-Tree), and milk-immune 2x-Undead/Demonic/Abyssal true-holy-burn heal-blocking 50%-fumble -50%-Toughness Radiant Empyrean Brand Hexes (32m +120% Empyrean Starlight Beacon).\n" +
                "▪ Cataclysm (Tier 5 Eschaton Fusion): Ultra-high-velocity wall-penetrating 10-pierce 60%-armor-bypassing 3D Catastrophic Hellfire Railgun Slugs (+1 vs Air, Radiant, Nature, Frozen, Water, Celestial, Aegis, Aurora & Genesis, -1 vs Vitae, triggering a flat-knocking -35%-Toughness unquenchable-burn volcanic magma eruption on every entity penetrated), 4-core wall-phasing projectile-crushing seeking-railgun-spike (-40% Toughness & true fire) Singularity Orbit Flows, wall-phasing -2-armor/s arrow-disintegrating core-pulling Tectonic Magma Fissure Rays (5.0s channel -> 14m-knockback -7-armor buff-purging Cataclysmic Seismic Eruption & 12m -70%-speed underwater-burning molten caldera), 12m+ 12m-knockback -6-armor 6.0s-shield-disabling molten-obsidian-crack World-Breaker Seismic Novas, weapon-stacking 60%-armor-bypassing -6-armor 6.0s-shield-disabling 10m-inward-pulling (2.0 hearts/s) Tectonic Calamity Sunders, 6m-torch-snuffing +12-Armor +6-Toughness Fire/Lava/Wither/Blindness-immune -85%-detection 5m-arrow/trident-slag-vaporizing 6m 2.0-hearts/s-true-fire-gravity-well Mantles of the World-Breaker (mobile or anchored), disarmable Single/Repeating 5m-trigger -> 8m-caldera 14m-upward-launching -6-armor buff-purging 6.0s-Wither-III/Stygian-Conflagration -> violent ground-slam Abyssal Calamity Caldera Sigils, wall-penetrating -6-armor projectile-vaporizing wood-incinerating water-boiling 30s-Tectonic-Vertigo-Panic (-60% speed & blind terror) Cataclysmic Magma-Ash Deluges, 24s+12s 16m+ 8-meteorite falling 3D (permanently materializing Obsidian, Crying Obsidian, Blackstone & Magma Blocks) -7-armor flat-knocking Cataclysmic World-Breaker Skyfalls (12s -70%-speed Wither-III underwater-true-burning Stygian Magma Slag), 60s refreshing 110-HP wall-phasing 60%-armor-bypassing -4-armor 12m-jaw-pulling Stygian Magma-Void Serpent / 120-HP 20m wall-penetrating railgun-magma-spike (-3 armor) 16m Gravitational-Caldera-Field (-1 armor/s & 1.5 hearts/s burn) Volcanic Eruption Spire / 16s 16m-taunt 45%-melee-reflecting 14m true-damage (-6 armor & singularity pull) Molten Core Beacon Eidolons, 100%-silent 22m wall-phasing 6m-departure-micro-singularity (arrow-crushing, inward-pulling & 2.5s-stunning) 8.0s-Fire/Fall-immune aggro-shedding Gravitational Void-Warp Collapses, 2.5s-channeled 12m Tectonic Subduction & Magma Vitrification Transmutes (Stone/Deepslate/Cobble -> Obsidian/Crying Obsidian/Blackstone, raw/mineral ores -> +35% bonus yield + nuggets, Sand/Red Sand -> Glass & damaged equipment/tools/metal items -> raw Void Slag + base ingots), and milk-immune underwater-burning -70%-speed jump-locking -50%-Toughness 50%-weapon-recoil Abyssal World-Breaker Singularity Hexes (32m +150% Abyssal World-Breaker Beacon).\n" +
                "▪ Terminus (Tier 5 Eschaton Fusion): Wall-phasing 8-pierce 60%-armor-bypassing 8m-Zero-Point-Glacial-Stasis-Field (3.5s solid ice stasis, -6 armor & slippery Blue Ice ground flash-freeze) 3D Absolute-Zero Permafrost Lances (+1 vs Nether, Arid, Earth, Water, Magma, Pyre, Blight, Soulfire & Miasma, -1 vs Undead), 4-blade wall-phasing projectile-shattering seeking-ice-shard (-40% Toughness & -40% attack speed) Cryogenic Polar Vortex Orbit Flows, wall-phasing -2-armor/s aerial-grounding fire-dousing Sustained Cryogenic Vortex Rays (5.0s channel -> 12m-knockback -7-armor buff-purging 5.0s-solid-blue-ice Zero-Point Atmospheric Collapse), 12m+ 10m-knockback -6-armor water->Packed-Ice lava->Obsidian 4.0s-ice-encasing Absolute-Zero Cryo-Novas (16s +12-Armor +6-Toughness Freeze/Drowning/Fire-immune +40%-ice-speed Glacial Mantle of Terminus), weapon-stacking 60%-armor-bypassing -6-armor 6.0s-shield-disabling 4.0s-ice-encasing 8m-frost-nova (2.5s surrounding freeze) Absolute-Zero Glacier Cleaves, 6m-fire/torch-snuffing +12-Armor +6-Toughness Fire/Lava/Drowning/Freeze/Wither-immune -85%-detection 5m-arrow/trident-hail-shattering 50%-damage-absorbing 2.0s-melee-ice-encasing (-60% attack speed) Zero-Point Kinetic Stasis Shields (mobile or anchored), disarmable Single/Repeating 5m-trigger -> 8m-cryo-vortex 12m-gale-geyser apex-flash-freeze -> catastrophic crash-impact (-6 armor, buff purge & 4.0s blue-ice encasement) Permafrost Glacial Abyss Sigils, wall-penetrating -6-armor projectile-deflecting water->Packed-Ice 30s-Cryogenic-Molecular-Hypothermia (dazing foes & -60% speed) Cryogenic Blizzard Deluges, 24s+12s 16m+ 8-monolith falling 3D (permanently materializing Blue Ice, Packed Ice, Runic Blue Ice & Zephyr Ice) suspended-animation -7-armor Continuous Cryo-Stasis Hailstorms (12s mob-freezing +6-Armor Frost-Walker Absolute Zero Permafrost), 60s refreshing 110-HP wall-phasing 60%-armor-bypassing -4-armor 3.0s-ice-encasing Titanic Glacial Elemental / 120-HP 20m wall-penetrating cryogenic-lance (-3 armor) 16m Polar-Freeze-Field (-50% speed & continuous water freezing) Anchored Permafrost Elemental Spire / 16s 16m-taunt 45%-melee-reflecting 14m true-damage (-6 armor & 5.0s solid ice encasement) Unstable Cryogenic Elemental Effigy Eidolons, 22m wall-phasing 6m-departure-frost-nova (3.0s ice root) 10s-Frost-Walker/Fall-immune/+40%-ice-speed aggro-shedding Glacial Slipstream Flash-Slides, 2.5s-channeled 12m Zero-Point Crystallization & Permafrost Synthesis Transmutes (water/rainfall -> Blue Ice, lava -> Obsidian, stone/deepslate -> Permafrost/Packed Ice & 3m standing water -> bottled Glacial Frost Elixirs), and milk-immune true-frostbite -80%-speed -60%-attack-speed -50%-Toughness jump-disabling Absolute Zero Molecular Cessation Hexes (+40% monster crushing damage & melee Freezing Absolute Zero Vulnerability).\n" +
                "▪ Eschaton (Tier 6 Singularity Fusion): Ultra-dense wall-phasing 12-pierce 75%-armor-bypassing wake-dragging 10m-Omega-Event-Horizon (inward vacuum, loose-obstacle->fuel vaporization, -8 armor, true void collapse & raw Eschaton Materia droplets) 3D Black-Hole Railgun Darts (+1 vs all lower-tier elements, -1 vs Apotheosis), 4-core wall-phasing 100%-projectile->fuel-vaporizing seeking-mini-black-hole (-50% Toughness & true void damage) Event Horizon Orbit Flows, wall-phasing -3-armor/s block->fuel-vaporizing Dimensional Void-Fissure Beams (5.0s channel -> 16m-knockback -8-armor buff-purging Omega Event Horizon Implosion & 6.0s 14m inward gravitational tear), 16m+ 14m-flat-knockback -8-armor projectile->fuel Cosmic Event-Horizon Novas (20.0s +14-Armor +8-Toughness debuff/fall/void-immune 8m-vacuum Mantle of the Omega Singularity), weapon-stacking shield/wall-cleaving 75%-armor-bypassing -8-armor 8.0s-shield-disabling buff-severing 4.0s-stasis-locking 8m-arc-pulling Reality-Cleaving Scythes, 10m-light-snuffing +14-Armor +8-Toughness Fire/Lava/Drowning/Freeze/Wither/Debuff/Fall/Void-immune -90%-detection 6m-projectile->fuel 8m 3.0-hearts/s-true-damage Mantles of the Omega Singularity (mobile or anchored), disarmable Single/Repeating 6m-trigger -> 6.0s unbreakable-gravity-tether (-8 armor, buff purge & 12m projectile-into-victim magnet) Singularity Anchor Sigils, wall-penetrating -8-armor projectile->fuel non-bedrock-tunnel-carving 35.0s-Omega-Spacetime-Disorientation (dazing foes, -75% speed & helpless spinning) Accretion Singularity Torrents, 30s+15s 20m+ 8-singularity falling 3D (permanently materializing Crying Obsidian, Astral Impactite, Obsidian & Chiseled Eclipse Basalt) zero-g-stasis/flat-pulverizing -8-armor block->fuel Dimensional Inversion Starfalls (15s -80%-speed inward-dragging true-damage Collapsed Reality Slag), 90s refreshing 140-HP wall-phasing 75%-armor-bypassing -5-armor 14m-jaw/matter-pulling Event-Horizon Leviathan / 150-HP 24m wall-penetrating singularity-lance (-4 armor) 20m Gravitational-Accretion-Field (-1.5 armor/s & projectile/hostile pull) Accretion Disk Singularity Spire / 20s 20m-taunt 50%-damage-reflecting 20m reality-tear (block->fuel, massive true damage, -8 armor & singularity pull) Collapsing Micro-Nova Effigy Eidolons, 100%-silent 24m wall-phasing furthest-enemy-swapping (4.0s stasis bubble & buff purge) cloaked 4.0s-invulnerable aggro-shedding Spacetime Fold Slips, 2.5s-channeled 16m Dimensional Event Horizon Transmutation & Accretion Compression (non-bedrock->fuel, Stone/Deepslate/Netherrack -> Crying Obsidian/Blackstone/Void Slag, Cobble/Stone/Gravel -> condensed raw mineral blocks, mob drops -> pure Eschaton essence, curse purge + up to 2 enchants +2, and 4m standing water -> 50/50 bottled Gravitational Stasis Elixirs or Brewing-Stand Essence of the Omega Horizon), and milk-immune true-void-collapse -85%-speed jump/teleport-blocking -60%-Toughness 60%-weapon-recoil 6m-contagious Omega Event Horizon Dissolution Hexes (36m +200% Cosmic Reality Tear).\n" +
                "▪ Apotheosis (Tier 6 Singularity Fusion): Wall-phasing 10-hostile-bouncing 75%-armor-bypassing blinding party-absorption-siphoning 10m-White-Hole-Genesis-Nova (-8 armor, smites hostiles, radiant essence orbs & 100% full ally heal) 3D Seeking Crowns of Dawn (+1 vs all lower-tier elements, +2 smite vs dark/void/nether/undead, -1 vs Eschaton), 4-starcore wall-phasing 100%-projectile->radiant-essence/healing-dew seeking-holy-star-dart (-50% Toughness & true holy fire) White-Hole Star-Orbit Flows, wall-phasing -3-armor/s undead-smiting ally-healing Sustained Holy White-Hole Rays (5.0s channel -> 16m-knockback -8-armor buff-purging Cataclysmic Genesis Bloom & 14m flora-blooming 6-heart/Saturation sanctuary), 16m+ 14m-flat-knockback -8-armor 2x-Undead/Demonic/Void Supernova Genesis Novas (party debuff purge, 12-heart ally heal & 20.0s Mantle of the Alpha Singularity), weapon-stacking wall-cleaving 75%-armor-bypassing -8-armor 8.0s-shield-disabling dark-smiting 4.0s-starlight-briar-rooting 10m-golden-crown-siphoning Ascendant Solar Genesis Cleaves, Level-15-light +14-Armor +8-Toughness Fire/Lava/Drowning/Freeze/Wither/Blindness/Void-immune -90%-detection 6m-projectile->petal/radiant-droplet 3D-flight/Slow-Falling 8m (+3 hearts/s + Saturation for allies; 3.0 hearts/s true holy burn to dark/void/nether hostiles) Mantles of the Alpha Singularity (mobile or anchored), disarmable Single/Repeating 6m-trigger White-Hole Genesis Sanctuary Sigils (ally step -> full HP + curse cure + +12 Absorption hearts + 60.0s Regeneration IV; hostile step -> 12m 6.0s golden hard-light pillar cage, -8 armor, buff strip, dark smite & 50% total HP -> radiant essence orbs), wall-penetrating -8-armor blinding undead-igniting sand->Glass flower/crop-blooming netherrack->Moss wither-foliage-purging 35.0s-Divine-Reverence (dazing foes & -75% speed) Prismatic Solar Fans, 30s+15s 20m+ 8-megalith falling 3D (permanently materializing Quartz Pillar, Sea Lantern, Calcite & Moss) flat-knocking -8-armor dark-smiting Cataclysmic White-Hole Genesis Starfalls (15s 3.0s-periodic-root -80%-speed radiant-orb +3-hearts/s Saturation Regeneration-IV +8-Armor Consecrated Genesis Ground), 90s refreshing 140-HP 6-winged wall-phasing 75%-armor-bypassing -5-armor holy-fire 25%-ally-healing Celestial Seraph-Titan / 150-HP 24m wall-penetrating holy-supernova-lance (-4 armor) 20m Sanctuary-Field (+10 Armor, +6 Toughness & 15-HP absorption) White-Hole Dawn Obelisk / 20s 20m-taunt 50%-damage-reflecting 20m supernova (massive true holy damage, -8 armor, 12-heart ally heal & radiant essence) Radiant Ascendance Mirage Eidolons, 24m wall/ceiling-phasing 8m-departure-flashbang (6.0s Blindness + 3.0s golden briar root) 12.0s-3D-flight/Slow-Falling/Fall&Void-immune ground-dewdrop aggro-shedding Ascendant Solar Genesis Steps, 2.5s-channeled 16m Alpha Genesis Transmutation & Universal Consecration (Netherrack/Soul Sand/Sculk/Deepslate -> Calcite/Flowering Azalea Moss/Lush Loam/Amethyst/Quartz, brick repair, cursed blocks -> Radiant Raw Essence & droplets, curse purge + up to 2 enchants +2, max-discount Zombie Villager cure & 4m standing water -> 90s bottled Nectar of the Alpha Genesis), and milk-immune 2x-Undead/Demonic/Abyssal true-holy-burn heal-blocking 60%-fumble -60%-Toughness dark-magic-backfire 6m-contagious Divine Genesis Brand Hexes (+150% monster attack speed & 100% crit Blinding Overexposure).\n" +
                "▪ Entropica (Tier 6 Singularity Fusion): Wall-phasing 12-pierce 75%-armor-bypassing trajectory-pulling 10m-creation/dissolution-nova (-8 armor, knocks mobs flat & spawns collectible Essence Orbs) 3D Singularity Equilibrium Lances (+1 vs EVERYTHING including Eschaton & Apotheosis, 0 weaknesses), 4-core wall-phasing End-portal-parallax 100%-projectile->fuel seeking-balance-dart (-50% Toughness & true damage) Cosmic Parallax Singularity Orbit Flows, wall-phasing -3-armor/s beam-center-pulling Twin Helix Singularity Streams (5.0s channel -> 16m-knockback -8-armor buff-purging Singularity Annihilation Blast), 16m+ 16m-flat-knockback -8-armor Cosmic Equilibrium Novas (party debuff purge, 12-heart ally heal & 20.0s Mantle of Entropica), weapon-stacking wall-cleaving 75%-armor-bypassing -8-armor 8.0s-shield-disabling 50%-damage->party-absorption 8m-mini-vortex Blades of the Grand Paradox, +14-Armor +8-Toughness Fire/Lava/Drowning/Freeze/Wither/Blindness/Void-immune -90%-detection 3D-flight/Slow-Falling 6m-projectile->fuel 8m (3.0 hearts/s true damage to hostiles & +3 hearts/s ally heal) Mantles of Entropica (mobile or anchored), disarmable omni-surface Single/Repeating Singularity Horizon Mandalas (hostile trigger -> 8m 6.0s stasis cage, -8 armor, buff strip & projectile-into-target magnet; ally step -> full HP & hunger + curse cure + +12 Absorption hearts + 3D flight), wall-penetrating -8-armor water->Blue-Ice sand->Glass fire-extinguishing 5.0s-stunning 35.0s-Cosmic-Equilibrium-Stupor (dazing foes & -75% speed) Thermodynamic Heat-Death Waves, 30s+15s 20m+ crimson-void-red-parallax 8-lance/starcore falling 3D (permanently materializing Runed Astral Marble, Quartz Pillars, Calcite & Aeterium Crystal Blocks) -8-armor flat-knocking periodic-zero-g-stasis +3-hearts/s-ally-healing Cataclysmic Singularity Equilibrium Starfalls (15s -80%-speed party-Materia-fuel-regenerating Equilibrium Ground), 90s refreshing 140-HP wall-phasing 75%-armor-bypassing -5-armor 14m-aura-pulling alternating-void/radiant-orb Avatar of Entropica / 150-HP 24m wall-penetrating balance-ray (-4 armor) 20m Equilibrium-Field (2 hearts/s true damage & +2 hearts/s ally heal) Altar of the Horizon / 20s 20m-taunt 50%-damage-reflecting 20m reality-rupture (inward pull, 5.0s stun, -8 armor & massive true damage) Fractured Paradox Core Eidolons, 24m wall/ceiling-phasing 4.0s-departure-parallax-decoy (taunt/pull -> stasis nova) 12.0s-3D-flight/Slow-Falling 4.0s-invulnerable aggro-shedding Parallax Event-Horizon Folds, 2.5s-channeled 16m Grand Cosmic Equilibrium Transmutation (strictly no fluids/air; cobble/dirt/gravel -> collectible Essence Orbs, stone/deepslate/netherrack -> Iridescent Primordial Runestone/Calcite/Harmonic Crystal Blocks, curse purge & +5 permanent tiers to ALL worn & dropped enchantments), and milk-immune true-damage -85%-speed heal-blocking -60%-Toughness 60%-weapon-recoil 6m-contagious Grand Equilibrium Paradox Hexes (dual 36m +200% Spawn-Lure Beacon + +100% monster attack speed / +50% crit Cosmic Paradox Distortion).",
                "spell_apex_and_prismatic_mutations", 9, new ItemStack(Items.DRAGON_BREATH),
                1180f, 0.0f, a_magic + 0.03f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_eidolon_summon_triad", "Eidolon Summon Forms", "MAGIC",
                "Three separate Summon creation forms (Autonomous Agent, Anchored Sentry, Phantom Decoy — up to 8 concurrent at Tiers 8-10) across all 63 Materia suites.",
                "Overview & Description:\n" +
                "During spell creation, Autonomous Agent, Anchored Sentry, and Phantom Decoy are three separate Delivery Form choices—you pick one summon type per spell to manifest across all 63 registered Materia suites (including Caprine Secrets Radiant-Fire, Umbral-Water & Equinox plus Aureole & Vesper): Autonomous Agents (mobile companions up to 140 HP Avatar of Entropica, Event-Horizon Leviathan, Celestial Seraph-Titan, and flying Prismatic Valkyries), Anchored Sentries (stationary turrets & field spires up to 150 HP, including 16-block Umbral/Eclipse/Null-U/Penumbra dark-spawn blocking, Overgrowth/Spore/Oasis/Spring/Sylvan crop growth, Vitae heartbeat cleansing, Aura -20% spell fuel spires, Prismatic 12-block 100% projectile/magic reflect domes, and 20-block Singularity fields), or Phantom Decoys (taunt effigies with 4m-20m death bursts, including Prismatic's 15s party invulnerability burst). Concurrent active summons scale from 1 (Tier 1) up to 8 simultaneously at Tiers 8-10, and Tier 3-6 & Catalyst constructs (starting at Pyre at 70/85 HP) run automated 45s / 60s / 90s Lifecycle Refresh Engines.\n\n" +
                "15s Orbis Cell Upkeep & Field Controls:\n" +
                "▪ 15-Second Orbis Cell Upkeep & Auto-Heal: Initial casting covers the first 15 seconds; every 15 seconds thereafter, each active Eidolon drains Materia from your equipped Orbis Cell first -> inventory Orbis Cells at 25% cast cost when healthy (50%+ HP) or 100% full cast cost + 100% full HP restore when below 50% HP.\n" +
                "▪ Orbis Cell Healing: Sneak + Right-Click an owned Eidolon with a matching Orbis Cell to repair its health directly.\n" +
                "▪ Zero-Cost Safe Dismissal: Hold Sneak while casting a Summon spell to safely dismiss active Eidolons matching that spell's chosen summon type at 0 Materia cost.",
                "spell_primordial_base_mutations", 3, new ItemStack(Items.TOTEM_OF_UNDYING),
                730f, 0.0f, a_magic - 0.07f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_wards_hexes_and_verbs", "Wards, Hexes & Core Verbs", "MAGIC",
                "Shield gates, Milk-proof Level I-III boss-stacking hexes, kinetic modes, and conjured bridges.",
                "Overview & Description:\n" +
                "All 19 Core Effect verbs scale across Tiers 1-10 across Combat, Utility, and Miscellaneous disciplines.\n\n" +
                "Key Mechanics:\n" +
                "▪ Arcane Ward & Aegis Shells (1.5x Base Damage): Remains continuously visible as a shimmering 3D barrier dome with rotating runic hoops and orbiting hexagonal plates for its full active duration, flares brightly in opacity with directional impact ripples whenever it absorbs a hit, intercepts combat hits only, blocks all overflow damage on the hit that shatters the shield, and converts 25% of matching-element hits back into Materia fuel.\n" +
                "▪ Persistent Hexes (Milk-Proof & Boss Level I-III Stacking): Cannot be cleared by drinking Milk (which strips normal potion effects while preserving active Materia Hexes), last indefinitely on standard foes (stacking Levels I-III), stack from Level I up to Level III on Bosses during their 30-second curse window (stamping a 10-second per-Hex immunity window only after the 30s Hex ends or is cleansed), cleanly remove Max-HP cuts on overwrite/cleanse, spread strictly Level I on death only during the initial window or while actively channeled, dispel if the caster dies, and require dedicated Cleanse/Purify sub-runes or opposing Materia to cure.\n" +
                "▪ Harm, Kinetic, Grapple, Blink, Restoration & Conjure: Tier 4+ Harm pierces physical armor and ruptures overkill targets into Raw Essence; Kinetic supports Push, Pull, Launch, Slam, and rocket-jumps; Grapple reels foes or zip-lines the caster to walls and ledges; Blink steps instantly up to 16+ blocks along your crosshair (wall-phasing at Tier 4+ or Void infusion, snapping safely onto solid non-lava ground or refunding 100% Materia fuel if blocked, converting freefall into forward speed, staying silent by default, and right-click toggling between Self-Blink and Position Swap); Restoration heals allies/Eidolons or harms Undead via unified Defender Lineage Advantage; Conjure dials light (7-15) or forms 15s stepping bridges.",
                "spell_modular_architecture", 2, new ItemStack(Items.SHIELD),
                550f, 0.0f, a_magic - 0.01f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_arcane_flight_and_utility_verbs", "Arcane Flight, Materia Wings & Field Utility", "MAGIC",
                "Timed 3D flight with Materia-colored Arcane Wings, plus 2.5s Held Transmute, Break, Harvest, Logistics, Sonar, Atmosphere, Acoustic, Diagnostic, and Gravity.",
                "Overview & Description:\n" +
                "Utility and Miscellaneous Core Effects empower exploration, farming, weather control, sensory scanning, and true 3D aerial flight.\n\n" +
                "Arcane Flight & 3D Materia Wings:\n" +
                "▪ Casting Arcane Flight (in any Delivery Form or Flow) grants timed 3D flight (15s at Tier 1 up to 60s+ at Tier 10), an immediate upward wing-stroke launch, and a gentle Slow Falling cushion when flight ends.\n" +
                "▪ Articulated 3D glowing Arcane Wings unfurl from the caster's back, dynamically colored by whichever of the 63 Materia types powers the spell—including two-tone feather tips on dual-Materia spells and live shifting spectrums for Prismatic, Chimera, Aurora, and Entropica!\n\n" +
                "Field Utility & Sensory Verbs:\n" +
                "▪ Break, Harvest & Construct: Cleanly excavate stone/ores without misrouting into Transmute (never breaking chests/machines), harvest & replant crops/berries/wart/cane/melons, or place offhand/conjured blocks.\n" +
                "▪ 2.5s Held Transmute & Logistics: Hold Right-Click continuously for 2.5 seconds to transform placed world blocks or dropped item stacks (with Autocast Pedestals charging the 2.5s channel automatically in-zone and 30% bulk fuel discounts), vacuum nearby items & XP orbs, or route items between linked chests on Autocast Pedestals.\n" +
                "▪ Sonar, Diagnostic, Atmosphere, Acoustic & Gravity: Highlight nearby creatures & ping valuable ore veins, inspect exact entity HP/Wards or block crop/honey/redstone states, shift weather between Clear Skies, Rain, and Thunderstorms, emit sonic shockwaves or stealth hush veils, and deploy Lunar, Zero-G, Grav-Lift, Repulsor, or Singularity gravity domes.",
                "spell_wards_hexes_and_verbs", 3, new ItemStack(Items.ELYTRA),
                640f, 0.0f, a_magic - 0.005f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_gems_and_ritual_infusion", "Spellgems & Ritual Infusion", "MAGIC",
                "Reusable Spell Parchments, Tier 1-10 binding, and flawed ritual risks.",
                "Overview & Description:\n" +
                "Designs scribed onto a Spell Parchment act as reusable blueprints that are never consumed. Hold a Blank Spellgem in your off-hand and use the Parchment on a Scribing Controller, Arcane Anvil, or Ritual Bowl to infuse an Inscribed Spellgem at Potency Tiers 1 through 10.\n\n" +
                "Special Properties:\n" +
                "Ritual infusion draws 10x a single cast's Materia cost from placed Orbis Cells within 8 blocks. Under-supplying the circle still completes the gem, but permanently inflicts Unstable Casting (37.5%), a Crippled Spell Part (37.5%), or both flaws (25%).",
                "spell_modular_architecture", 2, new ItemStack(ModItems.BLANK_SPELLGEM.get()),
                550f, 0.0f, a_magic - 0.12f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_casting_apparatuses", "Casting Apparatuses & Socketing", "MAGIC",
                "Arcanum Focus, Wand, Staff, Grimoire, and safe vs. field gem swaps.",
                "Overview & Description:\n" +
                "Raw Spellgems cannot be cast bare-handed. Socket them into an Engraved Weapon (1 slot), Arcanum Focus (1 slot), Arcanist Wand (2 slots, off-hand capable), Arcanist Staff (4 slots, -20% channeled drain), or Spellweaver Grimoire (9 slots). Hold Sneak + Scroll Wheel to cycle active slots instantly.\n\n" +
                "Workstation vs. Field Socketing:\n" +
                "▪ Safe Workstation Swap (Sneak + Right-Click Runic Anvil, Arcane Anvil, or Scribing Table): 0s lockout and 0% backfire.\n" +
                "▪ Emergency Field Swap (Right-Click in inventory): Triggers a 60s lockout and a 45% backfire risk on the first cast (bypassed in Creative Mode).",
                "magic_spellcrafting", 1, new ItemStack(ModItems.ARCANUM_FOCUS.get()),
                460f, 0.0f, a_magic - 0.15f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_ten_stage_fuel_economy", "10-Stage Materia Spell Fueling", "MAGIC",
                "Multi-Materia Orbis Cell billing, fractional credits, and cross-tier rules.",
                "Overview & Description:\n" +
                "Spells draw exact per-part Materia costs from Orbis Cells, Ampoules, and Raw Essences in your inventory across all 10 Materia refinement stages (Raw Essence through Liminalia), storing leftover sub-unit fractions losslessly.\n\n" +
                "Cross-Tier Fueling:\n" +
                "▪ Higher-tier fuel powering a lower-tier spell: 0% penalty (exact conversion).\n" +
                "▪ Lower-tier fuel powering a higher-tier spell: +25% cost markup per tier jumped.",
                "spell_casting_apparatuses", 2, new ItemStack(ModBlocks.ORBIS_CELL.get()),
                550f, 0.0f, a_magic - 0.18f, false
        ));

        ALL_NODES.add(new CodexNode(
                "spell_circles_and_visuals", "Spell Circles, Skyfall Portals & Visuals", "MAGIC",
                "Glowing 3D filigree spellcasting circles, overhead Skyfall portals, billowing Blink clouds, and elemental wakes.",
                "Overview & Description:\n" +
                "Every cast, channeled stream, summoned construct, and flying bolt in Entropica manifests layered, glowing pixel-art Materia visuals tailored to its element—shining brightly for radiant, fiery, storm, and arcane streams while keeping Void, Umbral, Eclipse, and Oblivion magic crisp and shadowy.\n\n" +
                "Spellcasting Circles & Raised Filigree Crowns:\n" +
                "▪ Hand, Foot & Pedestal Seals: Casting or channeling any non-stealth spell blooms counter-rotating 3D spell circles—woven from astrolabe rings, star crests, spinning rune-script bands, curling scrollwork, raised 3D lace crowns, and orbiting spark glints—both in front of your wand, staff, focus, grimoire, or engraved blade and beneath your feet, as well as atop active Autocast Pedestals and summoned Eidolon constructs.\n" +
                "▪ Stealth Preservation: Silent stealth casts such as Umbral and Abyss suppress flash circles and fog so ambushes stay hidden.\n\n" +
                "Elemental Wakes, Skyfall Portals & Billowing Blink Clouds:\n" +
                "▪ Flowing Ribbons & Elemental Chains: Flying player and Grot spell bolts trail custom arcane, ember, frost-water, or sand-leaf ribbon wakes behind spinning filigree collars, while leaping chain spells link targets with jagged lightning forks, swirling wind, riptide currents, briar vines, wildfire whips, starlight beams, stone-sand threads, or shadow tethers.\n" +
                "▪ Overhead Skyfall Portals: Calling down a Skyfall storm or falling monument tears open a spinning overhead sky rift matched to your Materia family—storm eyes, canopy halos, infernal chasms, frost gates, solar-eclipse coronas, or cosmic void tears—trimmed with hanging energy curtains.\n" +
                "▪ Billowing 3D Blink Clouds: Teleporting with Blink or Phase-Step bursts into soft, rolling 3D clouds of warm steam, desert sand, marsh spore-mist, or smoldering ash with a lingering mist wake between departure and arrival.",
                "magic_spellcrafting", 1, new ItemStack(ModItems.SPELL_STAFF.get()),
                460f, 0.0f, a_magic - 0.20f, false
        ));

        ALL_NODES.add(new CodexNode(
                "magic_astral", "Astral Signs", "MAGIC",
                "Constellation alignments and celestial power.",
                "Overview & Description:\n" +
                "Aligning scribing engines with active celestial constellations.\n\n" +
                "Origin & Obtaining:\n" +
                "Observed through the Arkanist Monocle during clear night skies.",
                "hub_magic", 1, new ItemStack(Items.AMETHYST_SHARD),
                290f, 0.0f, a_magic + 0.08f, false
        ));

        
        // ==========================================
        // ASTRAL MATERIA SUB-BRANCH (Expanding magic_astral)
        // ==========================================
        ALL_NODES.add(new CodexNode(
                "astral_instruments_and_charts", "Looking Glass & Celestial Instruments", "MAGIC",
                "Celestial observation, constellation charting, and vertex alignment.",
                "Overview & Description:\n" +
                "The night sky is not empty void—it is a cosmic vault leaking pure Materia through ancient stellar tears. Using a Looking Glass and Blank Star Chart, arkanists map constellations across the 8 lunar phases.\n\n" +
                "Origin & Obtaining:\n" +
                "Craft a Looking Glass with Starlight Birch timber and Quartz Lenses. Hold a Blank Star Chart at night while looking at the stars to trace vertices.\n\n" +
                "Crafting Uses:\n" +
                "Completed Star Charts are placed into the Astral Altar Core and Celestial Armillary to focus constellation powers.\n\n" +
                "Special Properties:\n" +
                "Constellation stars gently snap your cursor into place when tracing lines.",
                "magic_astral", 1, new ItemStack(ModItems.LOOKING_GLASS.get()),
                390f, 0.0f, a_magic + 0.05f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_astrolabe_and_holograms", "Astrolabe & Holographic Projections", "MAGIC",
                "Precision astronomical navigation, 3-slot memory bank, and 3D in-world ghost blueprint projection.",
                "Overview & Description:\n" +
                "The Astrolabe is a precision handheld coordinate dial providing up to 8x magnification and fine 15° vernier degree markings for celestial tracking.\n\n" +
                "Origin & Obtaining:\n" +
                "Forged with Brass Ingots, Quartz Lenses, and a Resonite gear mechanism.\n\n" +
                "Multi-Slot Memory Bank & Horizon Waypoints:\n" +
                "▪ Shift + Right-Click in air: Cycles through 3 independent memory slots ([Slot 1..3]) with distance readouts in meters.\n" +
                "▪ Right-Click on ground: Anchors or clears the holographic blueprint at the target location.\n" +
                "▪ Right-Click in air: Opens the sky looking glass or cycles blueprint layer slices.\n" +
                "▪ Waypoint Beacon: Anchored blueprints project a 32m vertical starlight beacon pillar visible from afar across the horizon.\n\n" +
                "Special Properties:\n" +
                "Translucent ghost templates provide live color-coded validation (cyan = missing, green = correct, red = invalid).",
                "astral_instruments_and_charts", 1, new ItemStack(ModItems.ASTROLABE.get()),
                470f, 0.0f, a_magic + 0.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_celestial_atlas", "Celestial Atlas & Compendium", "MAGIC",
                "Grand astronomical compendium storing up to 24 discovered Star Charts with live sky monitoring.",
                "Overview & Description:\n" +
                "The Celestial Atlas is an illustrated astronomical tome that binds and stores completed Star Charts into a unified celestial compendium.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted by binding an Astrolabe with a Book and Gold Ingots.\n\n" +
                "Crafting & Utility:\n" +
                "▪ Shift + Right-Click: Automatically scans your inventory and absorbs all completed Star Charts into the atlas.\n" +
                "▪ Right-Click: Opens the dual-page interactive compendium browser showing all 24 constellations categorized across 4 Tiers.\n\n" +
                "Special Properties:\n" +
                "Displays full astrological lore, lunar phase visibility, base flux rates, and real-time horizon status (zenith altitude vs. minutes until rising).",
                "astral_instruments_and_charts", 2, new ItemStack(ModItems.CELESTIAL_ATLAS.get()),
                470f, 0.0f, a_magic + 0.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_pantheon_constellations", "The 50 Constellations of Entropica", "MAGIC",
                "Five tiers of celestial stars, spectral classes, calibrated inverse flux rates, and coordinate conflicts.",
                "Overview & Description:\n" +
                "Entropica's cosmos is organized into 50 distinct constellations across 5 celestial tiers (Fundamental, Advanced, Master, Mythic, Transcendent):\n" +
                "▪ Fundamental (T1 - 16 Stars): Vespa Aculeus (Air), Lucerna Radialis (Radiant), Serpens Veneni (Umbral), Arbor Vitae (Vitae), Scutum Aegis (Aegis), Athanor Ignis (Magma), Gladius Ignis (Pyre), Penna Aetheris (Aether), Falx Aetheria (Sky Scythe), Cervus Vitae (Sylvan Hart), Noctua Lucis (Luminous Owl), Aranea Tenebrae (Web of Night), Calcar Vulcanis (Forge Hearth), Arcus Sidereus (Starlight Bow), Taurus Petrae (Stone Bull), Iris Spectralis (Prismatic Veil).\n" +
                "▪ Advanced (T2 - 16 Stars): Mineralis Geodae (Earth), Glacies Crystalline (Glacial), Ulteria Viatoris (Aurora), Resina Succini (Amber), Sanguis Chalybis (Blood), Fulgur Tonitrus (Lightning), Horologium Chroni (Astral), Bootes Pastoralis (Sylvan), Felis Succina (Amber Lynx), Draco Pyrotis (Pyre Drake), Ceraunius Sagitta (Thunder Arrow), Serpens Glacialis (Rime Viper), Speculum Abyssi (Abyssal Mirror), Pallium Tenebrae (Shroud of Dusk), Anulus Aeternus (Gyroscopic Ring), Sol Invictus (Unconquered Sun).\n" +
                "▪ Master (T3 - 8 Stars): Vorago Blighti (Blight), Velum Umbraticum (Penumbra), Echo Primordialis (Entropic), Corona Solaris (Celestial), Charybdis Profunda (Abyssal Maelstrom), Terranox Primus (World Impactite), Vorator Stellarum (Star Devourer), Aetherion Aeternus (Celestial Weave).\n" +
                "▪ Mythic (T4 - 4 Stars): Leviathan (Abyss), Yggdrasil (Genesis), Ouroboros (Aether), Azathoth (Oblivion).\n" +
                "▪ Transcendent (T5 - 6 Stars): Astrape Primordialis, Aegis Ecliptica, Ignis Eschaton, Aether Aeternitas, Umbra Genesis, Nihil Coronatum.\n\n" +
                "Stargazing Pinning & Coordinate Conflicts:\n" +
                "Right-clicking a Completed Star Chart pins that constellation to the night sky for 10 minutes, enhancing star size (+80%) and radiant beam lines. Simultaneously attuning conflicting shared-coordinate constellations causes destructive harmonic rejection.",
                "magic_astral", 1, new ItemStack(ModItems.STAR_CHART_COMPLETED.get()),
                390f, 0.0f, a_magic + 0.12f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_materia_flux_distributor", "Materia-Flux Distributor & Wireless Charging", "MAGIC",
                "Subterranean pneumatic siphoning and wireless Materia-Flux distribution to Inscribed Crystals.",
                "Overview & Description:\n" +
                "The Materia-Flux Distributor wirelessly channels stored Materia Fumus into Inscribed Astral Crystals within a large spherical radius.\n\n" +
                "Origin & Obtaining:\n" +
                "Assembled using Astral Brass plates, an Attuned Quartz disc, and a pneumatic manifold port. Connects directly to Materia Fumus pipes.\n\n" +
                "Vertical Siphoning Physics:\n" +
                "When placed directly underneath an Astral Collector, the distributor automatically draws stored Materia downward into its internal buffer.\n\n" +
                "Tier Upgrades & Distribution Range:\n" +
                "▪ Tier 1: 32-block radius | 4,000 mb buffer | 10 Materia/s charging\n" +
                "▪ Tier 2: 64-block radius | 8,000 mb buffer | 25 Materia/s charging\n" +
                "▪ Tier 3: 96-block radius | 16,000 mb buffer | 60 Materia/s charging\n\n" +
                "Right-clicking the block with Astral Crystals or upgrade plates upgrades the tier up to Tier 3.",
                "astral_collector_materia_reservoir", 2, new ItemStack(ModBlocks.MATERIA_FLUX_DISTRIBUTOR.get()),
                720f, 0.0f, a_magic + 0.06f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_altar_and_observatory", "Astral Altar & Observatory Structure", "MAGIC",
                "Multiblock structures for channeling starlight into transmutations and advanced crafting.",
                "Overview & Description:\n" +
                "The Astral Observatory and Astral Altar are multiblock ritual structures designed to capture and focus cosmic energy.\n\n" +
                "Origin & Obtaining:\n" +
                "Constructed using Astral Marble, Chiseled Astral Marble, Sooty Marble, and an Altar Core.\n\n" +
                "Crafting Uses:\n" +
                "Enables high-tier essence infusions, celestial weapon crafting, and cosmic ritual channeling.\n\n" +
                "Special Properties:\n" +
                "Requires direct line-of-sight to the night sky; enhanced during full moons and solar alignments.",
                "astral_instruments_and_charts", 2, new ItemStack(ModBlocks.ASTRAL_ALTAR_CORE.get()),
                480f, 0.0f, a_magic + 0.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_mirror_reflection", "Astral Mirror & 6-Way Reflections", "MAGIC",
                "Connected multi-directional mercury mirrors with real-time celestial sky and constellation rendering.",
                "Overview & Description:\n" +
                "The Astral Mirror Block is a specialized planar reflective surface that mirrors the real-time diurnal firmament, nebulae, stars, and charted constellations.\n\n" +
                "Seamless Connected Mirrors:\n" +
                "Connects smoothly across all six directions—interior brass borders vanish automatically when mirror blocks are placed side by side horizontally or vertically.\n\n" +
                "Multi-Surface Sky Reflection:\n" +
                "Renders celestial starlight reflections across any exposed surface: horizontal floor pools, vertical mirror walls, ceilings, and concave parabolic observation dishes.\n\n" +
                "Interaction & Observatories:\n" +
                "Forms the central 5x5 starlight reflective basin for the Grand Astral Observatory. Right-clicking an active mirror pool beneath a valid Celestial Armillary opens the Sky Looking Glass directly.",
                "astral_altar_and_observatory", 2, new ItemStack(ModBlocks.ASTRAL_MIRROR_BLOCK.get()),
                560f, 0.0f, a_magic - 0.06f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_optics_and_logistics", "Pure Optic Conduits & Diagnostic Ping", "MAGIC",
                "Lossless optical transmission, 8-block quick-dyeing, sponge cleanse, and wand diagnostic ping.",
                "Overview & Description:\n" +
                "Pure Optic Fiber cables transmit concentrated starlight flux underground and through solid blocks with only 1% attenuation per 16 blocks.\n\n" +
                "Origin & Obtaining:\n" +
                "Drawn from high-purity fused quartz encased in a matte black rubber jacket with clear glass end tips.\n\n" +
                "Quick-Dyeing, Cleansing & Diagnostic Tracing:\n" +
                "▪ Sneak + Right-Click with Dye: Propagates color across up to 8 contiguous connected fibers in 1 click.\n" +
                "▪ Sponge / Water Cleanse: De-colors fibers back to universal white (up to 8 contiguous if sneaking).\n" +
                "▪ Linking Wand Ping: Right-clicking with the Astral Linking Wand traces the connected cable line, pulsing end-rod particles and displaying fiber, amplifier, and receiver counts in the actionbar.\n\n" +
                "Special Properties:\n" +
                "Adjacent fibers of different colors never cross-connect, allowing dense parallel cable bundles.",
                "astral_altar_and_observatory", 2, new ItemStack(ModBlocks.PURE_OPTIC_FIBER.get()),
                560f, 0.0f, a_magic + 0.04f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_optic_receiver_and_transmitter", "Wireless Optic Receiver & Transmitter", "MAGIC",
                "Straight-line wireless optical interfaces connecting open air starlight beams to pure optic fiber cable runs.",
                "Overview & Description:\n" +
                "The Optic Receiver and Optic Transmitter are modular silver pipe components that bridge aerial optical beams and physical optic fiber networks.\n\n" +
                "Optic Receiver:\n" +
                "Equipped with a directional quartz sensor aperture on its facing side, the Optic Receiver captures straight-line beams from Refractive Lenses, Secondary Lenses, or Transmitters, and injects the starlight stream into all connected Pure Optic Fiber cables.\n\n" +
                "Optic Transmitter:\n" +
                "Draws starlight from connected fiber runs and collimates it into a straight-line laser firing out of its nozzle up to 32 blocks forward. The beam hits pedestals, collectors, prisms, or receivers, while inflicting Materia toxicity on any entities in its path.\n\n" +
                "Pipe Connections:\n" +
                "Both units feature an all-around silver conduit casing that connects directly to Pure Optic Fiber cables.",
                "astral_optics_and_logistics", 2, new ItemStack(ModBlocks.OPTIC_TRANSMITTER.get()),
                600f, 0.0f, a_magic + 0.03f, false
        ));

        ALL_NODES.add(new CodexNode(
                "caged_optic_bulb", "Caged Optic Bulb", "MAGIC",
                "Directional filament lamp illuminated and tinted dynamically by active Materia flux through optic fibers.",
                "Overview & Description:\n" +
                "The Caged Optic Bulb is a compact, industrial caged lamp that connects directly to Pure Optic Fiber cable networks.\n\n" +
                "Dynamic Chromatic Illumination:\n" +
                "Whenever pulses of starlight or Materia flow through the fiber line, the caged bulb illuminates at maximum light level (15) and dynamically tints its inner filament and glowing envelope to the exact hue of the active Materia type.\n\n" +
                "Omnidirectional Mounting:\n" +
                "Can be attached to floors, ceilings, walls, or directly onto optic fiber cable runs to serve as an instant visual network activity monitor and decorative atmospheric lighting.",
                "astral_optics_and_logistics", 2, new ItemStack(ModBlocks.CAGED_OPTIC_BULB.get()),
                640f, 0.0f, a_magic + 0.05f, false
        ));

        ALL_NODES.add(new CodexNode(
                "glowpeg", "Glowpeg", "MAGIC",
                "Architectural fence-sized glowing rod providing pure, warm glowstone luminescence across floors, walls, and ceilings.",
                "Overview & Description:\n" +
                "The Glowpeg is an architectural light rod sized to match a fence post, capped with polished brass plates and filled with radiant, concentrated glowstone.\n\n" +
                "Crafting:\n" +
                "Fashioned from a central wooden stick flanked by 2 pinches of glowstone dust, yielding 1 Glowpeg.\n\n" +
                "Architectural Mounting:\n" +
                "Designed to stay strictly vertical across all placements for an authentic classical aesthetic:\n" +
                "▪ Floor: Stands upright atop blocks, pillars, and pedestals.\n" +
                "▪ Wall & Pillar: Mounts vertically against vertical surfaces with brass standoff brackets.\n" +
                "▪ Ceiling & Chains: Suspends vertically from ceilings, aligning seamlessly with hanging chains.\n\n" +
                "Luminescence:\n" +
                "Maintains a constant, rich warm-yellow glowstone illumination at Light Level 15, fully waterloggable.",
                "astral_optics_and_logistics", 2, new ItemStack(ModBlocks.GLOWPEG.get()),
                640f, 0.0f, a_magic + 0.055f, false
        ));

        ALL_NODES.add(new CodexNode(
                "soul_glowpeg", "Soul Glowpeg", "MAGIC",
                "Ethereal light blue soul fire variant of the architectural Glowpeg, casting calm azure light.",
                "Overview & Description:\n" +
                "The Soul Glowpeg combines the fence-sized architectural rod design of the Glowpeg with the supernatural radiance of soul fire.\n\n" +
                "Crafting & Transmutation:\n" +
                "▪ Crafted using Glowstone Dust, a wooden Stick, and Soul Sand or Soul Soil.\n" +
                "▪ Alternatively, any standard Glowpeg can be transmuted with a block of Soul Sand or Soul Soil in a crafting grid.\n\n" +
                "Supernatural Properties:\n" +
                "▪ Radiates a gentle, eerie cyan illumination at Light Level 10, preventing Piglin agitation.\n" +
                "▪ Emits soft soul flame particles when active.\n" +
                "▪ Retains strictly vertical alignment across floor, wall, and ceiling mounts.",
                "glowpeg", 2, new ItemStack(ModBlocks.SOUL_GLOWPEG.get()),
                660f, 0.0f, a_magic + 0.06f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_lamp_posts", "Lamp Posts & Street Illumination", "MAGIC",
                "Modular 1-to-3 block tall tapered lamp posts conducting starlight flux to cardinal arm bulbs.",
                "Overview & Description:\n" +
                "Lamp Posts provide elegant, architectural vertical starlight transmission and municipal illumination across 4 distinct material variants: Iron, Brass, Steel, and Essence Glass.\n\n" +
                "Concealed Baseplate:\n" +
                "Each lamp post base features a full-block bottom plate that covers underlying optic fiber conduits cleanly with no exposed gaps.\n\n" +
                "Dynamic Vertical Tapering:\n" +
                "Lamp posts adapt smoothly across 1, 2, or 3 blocks tall, tapering from a sturdy base pedestal up to a slender neck and crown.\n\n" +
                "Interactive Cardinal Arms & Bulbs:\n" +
                "▪ Right-click with an empty hand to toggle ornamental support arms extending North, East, South, or West.\n" +
                "▪ Right-click an arm with a Caged Optic Bulb to snap and hang the bulb directly from the arm bracket.\n" +
                "▪ Sneak right-click to safely detach bulbs or remove arms.\n\n" +
                "Integrated Flux Conduction:\n" +
                "Lamp posts conduct starlight flux from underground optic fiber cables straight up into all attached arm bulbs, brightly illuminating at light level 15 and dynamically tinting to the flowing Materia color.",
                "astral_optics_and_logistics", 2, new ItemStack(ModBlocks.IRON_LAMP_POST.get()),
                680f, 0.0f, a_magic + 0.07f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_flux_cosmetics", "Celestial Architecture & Wireless Flux Fixtures", "MAGIC",
                "Decorative and functional fixtures powered wirelessly by the Materia-Flux Distributor or directly via pure optic fiber.",
                "Overview & Description:\n" +
                "Beyond utilitarian conduits and municipal street lamps, celestial architects can craft ornate architectural fixtures that harness ambient Materia Flux wirelessly or via direct cable routing.\n\n" +
                "Resonance Starlight Fountain & Birdbath:\n" +
                "▪ Carved from Astral Marble with an internal Essence Glass basin.\n" +
                "▪ When powered, erupts with a bubbling starlight geyser and animated starlight pool surface.\n" +
                "▪ Emits a soothing celestial aura within 8 blocks that clears harmful status effects (Poison, Wither, Slowness, Weakness) and bestows gentle health regeneration.\n\n" +
                "Luminous Garden Arbor & Trellis Archways:\n" +
                "▪ Fine brass lattice work wrapped in star-blossomed wisteria vines.\n" +
                "▪ When powered, glows softly and bathes nearby crops, saplings, and herbs in astral photosynthetic light, accelerating their growth cycles.\n\n" +
                "Attuned Display Vitrine & Bell Jar:\n" +
                "▪ A velvet-cushioned brass plinth protected beneath a crystal glass dome.\n" +
                "▪ Right-click with any item to display it inside.\n" +
                "▪ When powered, projects a collimated vertical starlight spotlight beam that suspends the item mid-air in continuous, graceful rotation.\n\n" +
                "Celestial Grandfather Chronometer:\n" +
                "▪ Tall, ornate astronomical timepiece with swinging brass pendulum and dual celestial dials.\n" +
                "▪ The upper dial tracks diurnal solar and nocturnal stellar movements, while the lower dial tracks real-time lunar phases.\n" +
                "▪ When flux-powered, celestial constellations glow and a deep, resonant celestial bell chimes across the estate at the turn of every in-game hour.\n\n" +
                "Illuminated Balustrades & Glass Railings:\n" +
                "▪ Frosted starlight glass panes framed in polished metal balusters.\n" +
                "▪ Connects seamlessly into straight railings, corner posts, and junctions.\n" +
                "▪ Edge-lit with vibrant starlight tinting to the frequency of flowing Materia.\n\n" +
                "Wireless Flux Distribution:\n" +
                "All 5 fixtures possess internal resonant starlight receivers. They require no cables when placed within range (up to 16 blocks) of an active Materia-Flux Distributor, or they can be placed directly on Pure Optic Fiber cables.",
                "astral_lamp_posts", 2, new ItemStack(ModBlocks.RESONANCE_STARLIGHT_FOUNTAIN.get()),
                720f, 0.0f, a_magic + 0.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "starlight_cloth_and_carpets", "Starlight Cloth & Celestial Carpets", "MAGIC",
                "Frictionless celestial silk woven from starlight threads, enabling high-speed gliding transit runners.",
                "Overview & Description:\n" +
                "By weaving delicate Starlight Silk with reinforced Astral Crystal Thread, celestial artificers produce Starlight Cloth—a fabric imbued with the low-friction properties of deep astral space.\n\n" +
                "Starlight Cloth:\n" +
                "▪ A shimmering textile used in astral apparel, ritual sails, and celestial apparatus.\n" +
                "▪ Woven from Starlight Silk and Astral Crystal Thread.\n\n" +
                "Starlight Carpet:\n" +
                "▪ Crafted from 2 Starlight Cloth bolts, producing 3 decorative carpet tiles patterned with midnight constellations.\n" +
                "▪ Frictionless Glide: Features ultra-low surface friction (comparable to Blue Ice), allowing players and mobs to slide effortlessly across vast distances.\n" +
                "▪ Kinetic Acceleration: Walking or running along the carpet imparts a passive +35% movement speed boost, turning corridors into high-speed transit runways.\n" +
                "▪ Emits soft ambient starlight (Light Level 8) and leaves sparkling starlight footprints when traversed.\n\n" +
                "Reversible Weaving:\n" +
                "3 Starlight Carpets can be unraveled back into 2 Starlight Cloth bolts at a crafting table.",
                "astral_flux_cosmetics", 2, new ItemStack(ModBlocks.STARLIGHT_CARPET.get()),
                750f, 0.0f, a_magic + 0.085f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_optical_relays_and_hazards", "Optical Relays & Starlight Beams", "MAGIC",
                "Gimbaled refractive lenses, 4-way beam splitters, comparator signals, and beam contact hazards.",
                "Overview & Description:\n" +
                "Refractive Astral Lenses, Secondary Astral Lenses, and Beam Splitter Prisms direct, split, and relay collimated starlight beams across open air.\n\n" +
                "Origin & Obtaining:\n" +
                "Assembled using polished Starlight Quartz discs, brass friction gimbals, and Astral Marble plinths.\n\n" +
                "Automation & Beam Contact Hazards:\n" +
                "▪ Redstone Comparators: Output signal strength 15 when actively focusing or splitting starlight (receiver ports output 0..15 scaled to signal quality).\n" +
                "▪ Beam Sizzle & Sparks: Creatures stepping into active starlight beams trigger sizzling sparks and build up Materia Toxicity.\n\n" +
                "Special Properties:\n" +
                "Lenses feature full 3D friction gimbals with first-person alignment and wand auto-calibration.",
                "astral_optics_and_logistics", 2, new ItemStack(ModBlocks.REFRACTIVE_ASTRAL_LENS.get()),
                640f, 0.0f, a_magic + 0.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_beam_interconnection", "Starlight Beam Routing & Multiblock Networks", "MAGIC",
                "Inter-connecting multiblocks via collimated starlight beams, altar amplification, and collector cannibalization.",
                "Overview & Description:\n" +
                "Entropica's celestial architecture allows large-scale multiblock installations to connect wirelessly across space via focused starlight beams.\n\n" +
                "Multiblock-to-Multiblock Inter-Connection:\n" +
                "Astral Collection Altars automatically seek out or can be manually linked using the Astral Linking Wand to beam concentrated cosmic flux directly into Master Astral Altar corner receiver lenses.\n\n" +
                "Collector Cannibalization & Cascading:\n" +
                "Collection Altars can also target adjacent Collection Altars. When linked in sequence, the downstream altar cannibalizes the incoming starlight stream, compounding its power before beaming it forward.\n\n" +
                "Cycle Safety:\n" +
                "The optical network includes cycle detection algorithms that prevent closed loops or harmonic infinite feedback.",
                "astral_optical_relays_and_hazards", 2, new ItemStack(ModItems.ASTRAL_LINKING_WAND.get()),
                720f, 0.0f, a_magic + 0.04f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_secondary_lens", "Secondary Astral Lens & Gimbal Aiming", "MAGIC",
                "Terrestrial starlight beam redirection and real-time first-person in-world aiming calibration.",
                "Overview & Description:\n" +
                "The Secondary Astral Lens is a freestanding optical workstation designed for complex horizontal and vertical beam routing around obstacles and between base facilities.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted using Astral Brass ingots, an Astral Marble plinth, and a polished Starlight Quartz disc.\n\n" +
                "Aiming & Calibration:\n" +
                "Right-clicking the lens temporarily shifts player camera perspective directly to the lens gimbal head in first-person mode. Moving the mouse smoothly pans Azimuth (0°-360°) and tilts Pitch (-85° to +85°) with live distance and target HUD readouts.\n\n" +
                "Astral Linking Wand Auto-Alignment:\n" +
                "Shift-clicking a Secondary Lens with an Astral Linking Wand then clicking any target block automatically calculates the exact azimuth and pitch angles to lock the beam onto the destination.\n\n" +
                "Center-Terminating Beam Physics:\n" +
                "Primary and upstream lenses detect the Secondary Lens and terminate incoming beams cleanly at the central quartz disc, eliminating beam overshoot.",
                "astral_optical_relays_and_hazards", 3, new ItemStack(ModBlocks.SECONDARY_ASTRAL_LENS.get()),
                720f, 0.0f, a_magic + 0.01f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_calcite_transmutation", "Calcite Starlight Transmutation", "MAGIC",
                "Transmuting Calcite into Medium Essence Orbs via concentrated optical starlight beams.",
                "Overview & Description:\n" +
                "Direct continuous irradiation of Calcite using a focused starlight beam from a Refractive Astral Lens or Secondary Astral Lens triggers deep mineral transmutation.\n\n" +
                "In-World Transmutation Process:\n" +
                "Exposing a placed Calcite block or dropped Calcite item directly to a starlight beam for 5 seconds transfigures the calcite into a Medium Essence Orb.\n\n" +
                "Essence Attribution:\n" +
                "The resulting Medium Essence Orb inherits the exact elemental Materia essence of the locked celestial star, planet, comet, or supernova remnant (e.g. Vitae from Sylva, Singularity from Stellar Black Holes, Lightning from Pulsars).\n\n" +
                "Audio & Visual Resonance:\n" +
                "During charging, the calcite emanates enchanting starlight glyphs, erupting into a resonant amethyst chime and totem particle flash upon successful transfiguration.",
                "astral_optical_relays_and_hazards", 2, new ItemStack(Items.CALCITE),
                720f, 0.0f, a_magic + 0.05f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_beam_splitter_prism", "Beam Splitter Prism & Orthogonal Splitting", "MAGIC",
                "Incident-angle 90° dual orthogonal starlight splitting turntable.",
                "Overview & Description:\n" +
                "The Beam Splitter Prism divides an incoming collimated starlight beam into two orthogonal streams.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted from 1 Astral Crystal Block, 4 Astral Brass Ingots, and 4 Refractive Astral Lenses.\n\n" +
                "Splitting Physics:\n" +
                "Dynamically calculates the incoming beam incident angle from the source position. Projects two distinct output beams at exactly 90° left and 90° right relative to the incoming trajectory.\n\n" +
                "Special Properties:\n" +
                "Each split beam carries full starlight potency to downstream receivers, with independent entity collision and Materia Toxicity raycasting.",
                "astral_optical_relays_and_hazards", 3, new ItemStack(ModBlocks.BEAM_SPLITTER_PRISM.get()),
                720f, 0.0f, a_magic + 0.03f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_infusion_pedestal", "Astral Infusion Pedestal & Automation", "MAGIC",
                "Dry starlight transmutations, elemental flora swapping, hopper input, and downward auto-ejection.",
                "Overview & Description:\n" +
                "A solid marble plinth that focuses overhead starlight beams onto held items for dry transmutation rituals without liquid pools.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted from an Astral Pedestal, 1 Astral Crystal Block, and Gold Ingots.\n\n" +
                "Automated Factory Integration:\n" +
                "▪ Hopper & Pipe Input: Accepts input items via hoppers or pneumatic pipes into its 1-item container when empty and idle.\n" +
                "▪ Downward Auto-Ejection: Automatically pushes finished transmutation products into containers or hoppers directly beneath it.\n\n" +
                "Elemental Flora Swapping:\n" +
                "Irradiating standard vanilla flowers converts them into elemental variants based on the focused constellation:\n" +
                "▪ Ignis / Pyre / Athanor → Soul-Flame Orchid\n" +
                "▪ Vitae / Arbor / Sylvan → Vitae Orchid\n" +
                "▪ Scutum / Aegis → Aegis-Spire Orchid\n" +
                "▪ Serpens / Vorago / Abyss → Void-Stalker Orchid\n\n" +
                "Substrate Metamorphism:\n" +
                "Continuous irradiation transmutes the soil directly beneath into Sooty Marble, Engraved Astral Slate, or Astral Marble.",
                "astral_altar_and_observatory", 2, new ItemStack(ModBlocks.ASTRAL_INFUSION_PEDESTAL.get()),
                640f, 0.0f, a_magic - 0.02f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_collector_materia_reservoir", "Astral Collector & Condensation", "MAGIC",
                "Starlight condensation basin and single-essence Materia storage reservoir.",
                "Overview & Description:\n" +
                "The Astral Collector condenses concentrated starlight beam radiation into pure liquid Materia, holding up to 2,000 units of single-essence Materia in its internal reservoir.\n\n" +
                "Origin & Obtaining:\n" +
                "Sculpted from Astral Marble Bricks, Brass Trim, and an attuned Starlight Crystal receptor node.\n\n" +
                "Crafting Uses:\n" +
                "Accumulates Materia at 8 Materia/s (configurable) under concentrated optical starlight irradiation.\n\n" +
                "Special Properties:\n" +
                "Automatically purges previously stored Materia if an incompatible essence type is focused into the collector.",
                "astral_optics_and_logistics", 2, new ItemStack(ModBlocks.ASTRAL_COLLECTOR.get()),
                640f, 0.0f, a_magic + 0.06f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_crystals_and_impactite", "Astral Crystals & Impactite", "MAGIC",
                "Dual-stat growing crystals, self-repairing tools, and extraterrestrial impactites.",
                "Overview & Description:\n" +
                "Astral Crystals possess unique dual statistics: Size (1 to 5) and Purity (10% to 100%). Mined from rare deep-slate Celestial Geodes formed of shock-vitrified Astral Impactite.\n\n" +
                "Origin & Obtaining:\n" +
                "Budding Astral Impactite sprouts crystal clusters over time. Mined clusters drop raw Astral Crystals.\n\n" +
                "Crafting Uses:\n" +
                "Forges self-repairing Crystal Swords, Pickaxes, Axes, and Shovels that mend under the night sky.\n\n" +
                "Special Properties:\n" +
                "When broken, size-5 crystal tools enter a drained dormant state rather than vanishing, regaining full durability when bathed in starlight.",
                "astral_altar_and_observatory", 2, new ItemStack(ModItems.ASTRAL_CRYSTAL.get()),
                560f, 0.0f, a_magic + 0.12f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_celestial_beacons", "Celestial Beacons & Singularity Wards", "MAGIC",
                "Radial passive constellation fields, mob suppression, and forcefield domes.",
                "Overview & Description:\n" +
                "A 3x3x3 multiblock beacon topped with an attuned Astral Crystal projecting planetary-scale astrological fields.\n\n" +
                "Origin & Obtaining:\n" +
                "Built using Astral Marble, corner Resonance Pylons, a Celestial Beacon Controller, and tuned crystal apex.\n\n" +
                "Crafting Uses:\n" +
                "Projects Lucerna mob suppression (up to 128 blocks), Mineralis automatic stone transmutation, and Scutum forcefield domes.\n\n" +
                "Special Properties:\n" +
                "Beacon radius scales dynamically based on crystal Size: Radius = 32 + (Size - 1) * 24 blocks.",
                "astral_crystals_and_impactite", 3, new ItemStack(ModBlocks.CELESTIAL_BEACON_CONTROLLER.get()),
                640f, 0.0f, a_magic + 0.08f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_supernovae_and_remnants", "Stellar Supernovae & Metamorphosis", "MAGIC",
                "Core-collapse supernovae, Figure-8 bipolar nebulae, and exotic stellar remnants.",
                "Overview & Description:\n" +
                "Isolated stars outside the sacred constellation lattice occasionally undergo thermal instability and cataclysmic core collapse. The resulting detonation produces an expanding Figure-8 Bipolar Hourglass Nebula of ionized gas.\n\n" +
                "Origin & Obtaining:\n" +
                "Observed across the night sky via the Looking Glass or Telescope. Over several minutes, the unstable star flares into a blinding flash before settling into a lasting nebula remnant.\n\n" +
                "Crafting Uses:\n" +
                "Aiming a Refractive Astral Lens at a supernova remnant channels mutated high-order essences: STATIC, LIGHTNING, PHOTON, DENSITY, ENTROPICA, and PYRE.\n\n" +
                "Special Properties:\n" +
                "Collapsed cores evolve into Pulsars, Magnetars, White Dwarfs, Strange Quark Stars, or Collapsars.",
                "astral_instruments_and_charts", 2, new ItemStack(ModItems.LOOKING_GLASS.get()),
                580f, 0.0f, a_magic - 0.18f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_black_holes_and_singularities", "Stellar Black Holes & Singularities", "MAGIC",
                "Gravitational singularities, swirling accretion disks, and void essence transmutation.",
                "Overview & Description:\n" +
                "When high-mass stars undergo complete gravitational collapse, they form Stellar Black Holes: infinite density singularities enveloped in luminous spinning accretion discs and relativistic jets.\n\n" +
                "Origin & Obtaining:\n" +
                "Born from Class V stellar collapse events. Located by optical coordinate telemetry in the Looking Glass.\n\n" +
                "Crafting Uses:\n" +
                "Calibrating Astral Lenses to a Black Hole channels pure SINGULARITY, VOID, ESCHATON, NULL, ABYSS, OBLIVION, and CHRONOS essences into downstream machinery.\n\n" +
                "Special Properties:\n" +
                "Channels highest-tier Materia toxicity and extreme transmutation pressure into connected infusers and generators.",
                "astral_supernovae_and_remnants", 3, new ItemStack(ModBlocks.REFRACTIVE_ASTRAL_LENS.get()),
                660f, 0.0f, a_magic - 0.22f, false
        ));

        ALL_NODES.add(new CodexNode(
                "magic_alchemy", "Alchemy & Transmutation", "MAGIC",
                "Transmutation, catalysts, and brewing.",
                "Overview & Description:\n" +
                "Transmuting raw elements into rare alloys using catalyst receptacles.\n\n" +
                "Origin & Obtaining:\n" +
                "Performed at Alchemical Stills and Catalyst Receptacles.",
                "hub_magic", 1, new ItemStack(Items.POTION),
                280f, 0.0f, a_magic + 0.25f, false
        ));

        ALL_NODES.add(new CodexNode(
                "alchemy_vapor_veil_brews", "Vapor Draught Ampoule & Potion of Vapor Veil", "MAGIC",
                "Thermal Vapor & Aura Materia tonics and pearlescent Potions of Vapor Veil brewed from peacefully shed Vapor-Mist Pelts.",
                "Overview & Description:\n" +
                "Distilled from the soothing geothermal mists of Vaporous Alpine, Vapor Draught Ampoules and Potions of Vapor Veil cloak explorers in warm, buoyant mountain vapor.\n\n" +
                "Crafting & Brewing:\n" +
                "▪ Vapor Draught Ampoule: Crafted from 1x Medium Ampoule, 1x Vapor-Mist Pelt, 1x Alpine Mist-Bell, and 1x Sugar (restores 3 Hearts, clears fire, freeze, Blindness, and Slowness, grants 60s of Vapor Veil, and returns the empty Medium Ampoule).\n" +
                "▪ Potion of Vapor Veil: Brewed in a Brewing Stand from Awkward Potion + Vapor-Mist Pelt (3:00 base, extendable to 8:00 with Redstone Dust or strengthened to Vapor Veil II for 1:30 with Glowstone Dust, plus Splash and Lingering variants).\n\n" +
                "Vapor Veil Blessing Effects:\n" +
                "Grants +15% (+25% Strong) movement speed, buoyant +0.14 (+0.22 Strong) updraft jump lift, +5/+8 safe-fall cushioning, continuous passive freeze and fire thaw, and -55% (-75% Strong) monster detection range whenever standing in rain, water, geyser steam, or mist.",
                "magic_alchemy", 1, new ItemStack(ModItems.VAPOR_DRAUGHT_AMPOULE.get()),
                380f, 0.0f, a_magic + 0.27f, false
        ));

        ALL_NODES.add(new CodexNode(
                "alchemy_mire_ward_brews", "Mire-Ward Draught Ampoule & Potion of Mire-Ward", "MAGIC",
                "Antidote bog tonics and chartreuse Potions of Mire-Ward distilled from Boreal Blight-Heather.",
                "Overview & Description:\n" +
                "Brewed from the glowing spore-bells of Boreal Blight-Heather in Boreal Heath, Mire-Ward Draught Ampoules and Potions of Mire-Ward neutralize bog toxins and fortify travelers wading across blighted wetlands.\n\n" +
                "Crafting & Brewing:\n" +
                "▪ Mire-Ward Draught Ampoule: Crafted from 1x Medium Ampoule, 2x Boreal Blight-Heather, 1x Rotten Peat, and 1x Brown Mushroom (restores 3 Hearts, purges Poison, Wither, and Slowness, grants 60s of Mire-Ward, and returns the empty Medium Ampoule).\n" +
                "▪ Potion of Mire-Ward: Brewed in a Brewing Stand from Awkward Potion + Boreal Blight-Heather (3:00 base, extendable to 8:00 with Redstone Dust or strengthened to Mire-Ward II for 1:30 with Glowstone Dust, plus Splash and Lingering bottles).\n\n" +
                "Mire-Ward Blessing Effects:\n" +
                "Grants +20% (+30% Strong) bog-stride movement speed, +4 (+6 Strong) Armor Toughness, and complete continuous immunity to Poison and Necrotic Slime bog slowness.",
                "magic_alchemy", 1, new ItemStack(ModItems.MIRE_WARD_DRAUGHT_AMPOULE.get()),
                380f, 0.0f, a_magic + 0.39f, false
        ));

        ALL_NODES.add(new CodexNode(
                "alchemy_sepulcher_ward_brews", "Sepulcher Ward-Ampoule", "MAGIC",
                "Sister tomb-warding draught to Mire-Ward distilled from Cairn Bell-Heather, Barrow Moss Fiber, and Crypt-Grave Fibers.",
                "Overview & Description:\n" +
                "Brewed in the same corked Medium Ampoule flask tradition as Mire-Ward Draughts, the Sepulcher Ward-Ampoule fortifies explorers delving into the darkened Long-Barrows of Barrow Heath.\n\n" +
                "Crafting & Restoration:\n" +
                "▪ Sepulcher Ward-Ampoule: Crafted from 1x Medium Ampoule, 1x Cairn Bell-Heather, 1x Barrow Moss Fiber, and 1x Crypt-Grave Fibers (restores 3 Hearts, cleanses Hunger, Darkness, Blindness, and Wither, grants 60s of Sepulcher-Ward, and returns the empty Medium Ampoule).\n\n" +
                "Sepulcher-Ward Blessing Effects:\n" +
                "Grants +4 (+6 Strong) Armor Toughness, +50% Knockback Resistance, continuous cleansing of Hunger, Darkness, and Blindness, and Shroud-Proof Tomb-Sight that cannot be snuffed out inside enclosed Long-Barrow chambers.",
                "magic_alchemy", 1, new ItemStack(ModItems.SEPULCHER_WARD_AMPOULE.get()),
                420f, 0.0f, a_magic + 0.44f, false
        ));

        ALL_NODES.add(new CodexNode(
                "alchemy_void_verge_brews", "Void-Verge Draught Ampoule", "MAGIC",
                "Sister spatial-grace draught to Mire-Ward and Sepulcher-Ward distilled from Phase-Snap Bellflower, Void Fiber, and Moss.",
                "Overview & Description:\n" +
                "Bottled in a corked Medium Ampoule flask, the Void-Verge Draught Ampoule safeguards explorers crossing circular Void sinkholes, floating terrain spires, and deep Void dungeons.\n\n" +
                "Crafting & Restoration:\n" +
                "▪ Void-Verge Draught Ampoule: Crafted from 1x Medium Ampoule, 1x Phase-Snap Bellflower, 1x Void Fiber, and 1x Moss Block (restores 3 Hearts, purges Levitation, Slowness, and Weakness, grants 60s of Void-Verge Grace, and returns the empty Medium Ampoule).\n\n" +
                "Void-Verge Grace Blessing Effects:\n" +
                "Grants +0.5 step height, +16 safe fall distance, continuous Levitation purging, and an automatic emergency phase-blink back onto solid ground if falling deep into a sinkhole or chasm.",
                "magic_alchemy", 1, new ItemStack(ModItems.VOID_VERGE_AMPOULE.get()),
                465f, 0.0f, a_magic + 0.50f, false
        ));

        ALL_NODES.add(new CodexNode(
                "caprine_duality_arcana", "Caprine Duality Arcana", "MAGIC",
                "Esoteric secrets of Radiant Fire and Umbral Waters mastered by the Gemini Goat Mage.",
                "Overview & Description:\n" +
                "The Caprine Sages discovered that opposing elemental extremes—blinding Radiant Fire and deep Umbral Waters—do not annihilate when harmonized through an Equinox focal matrix. Instead, they unlock phase-inversion alchemy and steam-cavitation shockwaves.\n\n" +
                "Origin & Obtaining:\n" +
                "Unlocked by presenting an Entropic Codex or astronomical instrument to an elusive Gemini Goat Mage wandering the alpine summits.\n\n" +
                "Crafting & Transmutation:\n" +
                "Unlocks the Gemini Scepter of Equinox, Equinox Velvet Cloth, Equinox Robes & Floppy Wizard Hat, and lossless Radiant-Fire <-> Umbral-Water alchemy.\n\n" +
                "Special Properties:\n" +
                "The Floppy Caprine Wizard Hat provides a +20% bonus in the Materia Advantage damage calculation.",
                "hub_magic", 2, new ItemStack(ModItems.GEMINI_FOCUS_HORN.get()),
                340f, 0.0f, a_magic + 0.35f, false
        ));

        ALL_NODES.add(new CodexNode(
                "firmament_weaver", "Firmament Weaver & Forcefield Barriers", "MAGIC",
                "Celestial tool for weaving customizable iridescent forcefield barriers, elastic deflectors, and directional one-way valves.",
                "Overview & Description:\n" +
                "The Firmament Weaver is an advanced celestial focus wand that weaves paper-thin, shimmering forcefield barriers across doorways, arches, and arenas. Placed barriers take up no solid block space—allowing blocks and pipes to coexist freely while blocking unauthorized creatures and incoming projectiles.\n\n" +
                "Origin & Obtaining:\n" +
                "Crafted at a crafting table using an Astral Crystal, Materia Crystals, and Astral Silver Rods.\n\n" +
                "Weaving & Barrier Operations:\n" +
                "▪ Two-Point Drag & Snap: Right-click Point A to set an anchor beacon, then right-click Point B across an opening to automatically span a flat barrier flush with the frame.\n" +
                "▪ Seamless Edge-Fusing: Placing adjacent barriers within half a block automatically joins their edges together cleanly with no visible seam.\n" +
                "▪ Configuration Screen: Sneak + Right-Click an existing barrier while holding the Weaver to customize shape, filter modes, size, bounce strength, redstone control, and allowed players.\n" +
                "▪ Live Placement Outline: Holding the Weaver projects a shimmering outline showing exact placement before you commit.\n" +
                "▪ Quick Dispel: Left-click a placed barrier you created to dissolve it into starlight motes.\n\n" +
                "Special Properties & Defenses:\n" +
                "Stops even fast-moving arrows and spells without letting shots slip through, bounces projectiles back along their incoming side, supports one-way directional starlight gates, responds to Redstone and Materia signals, accepts dye or crystal color tinting, and protects boss arenas.",
                "hub_magic", 1, new ItemStack(ModItems.FIRMAMENT_WEAVER.get()),
                280f, 0.0f, a_magic + 0.16f, false));

        ALL_NODES.add(new CodexNode(
                "spellcrafting_workstations", "Spellcrafting Workstations & Apparatuses", "MAGIC",
                "Arcane Scribing Table 6-Ring Spell Circle (0m-128m Distance Rim), Runic Anvil, Research Bench study, and 4 Casting Apparatuses.",
                "Overview & Description:\n" +
                "Physical spellcrafting revolves around dedicated arcane workstations and multi-socketed Casting Apparatuses.\n\n" +
                "Workstations & Tools:\n" +
                "▪ Arcane Scribing Table: 2-block drafting desk with pull-out side drawers and a 6-part Concentric Rotating Spell Circle (Outer Rim Travel Distance Circle [0m/8m/16m/24m/32m/48m/64m/96m/128m] -> Trigger Logic Ring -> Flow Ring -> Delivery Form Ring -> Primary Effect Ring -> Center Dual-Verb Core) that emits a light carved-stone grinding & notch-click sound as each ring turns. Drag out the Left Drawer to pick Combat/Utility/Misc wax seals, set Single (I) to Octuple (VIII) Multi-Cast tabs (left-click to select/expand, right-click or scroll wheel to shrink), spin or click the Outer Rim Distance Circle to set exact spell travel reach (Shift + Right-Click to snap back to 16m), right-click the Trigger Ring or Flow pill to tune Timed Fuse (0.5s-3.0s) or Self-Timed (30s/60s/120s) intervals, infuse colored Materia vials (including Void or Void-created Materia with Mutation: ACTIVE to unlock Void-Warp on the Flow Ring), and flip the Mutation lever; spin all 6 zones under the golden 12 o'clock needle while reading Spell Decision Tooltips; and slide open the Right Supply Drawer to load Blank Parchment and Arcane Scribing Ink, press the golden SCRIBE wax seal, copy blueprints, scrub Spellgems, or safely swap sockets.\n" +
                "▪ Runic Anvil: 2-block metallurgic anvil for 100% safe, zero-lockout Spellgem socketing/extraction, weapon & tool spell socket engraving, and Alloy Efficiency Tempering (+5% to +30% fuel discount). Load the two parts onto the anvil to conjure a 3D Magic Circle between them and smash them together with an Ethereal Hammer, leaving the finished item floating above the anvil until picked up.\n" +
                "▪ Research Bench: Finalizes Observed spell nodes and Signature Mutations over 5 seconds using Scribing Ink, Blank Parchment, and a matching Materia sample.\n" +
                "▪ Casting Apparatuses: Arcanum Focus (1 gem), Arcanist Wand (2 gems), Arcanist Staff (4 gems), and Spellweaver Grimoire (9 gems), each displaying live Materia-tinted crystal gems in 3D and supporting hold-and-release compression casting for On-Release triggers.",
                "spell_modular_architecture", 2, new ItemStack(ModItems.ARCANE_SCRIBING_TABLE_ITEM.get()),
                550f, 0.0f, a_magic - 0.14f, false
        ));

        ALL_NODES.add(new CodexNode(
                "autocast_pedestals", "Autocast Pedestals & Blank Spellgems", "MAGIC",
                "Starlight-condensed & water-grown Blank Spellgems, plus automated Stone, Marble, Quartz, and Astral Slate spell turrets.",
                "Overview & Description:\n" +
                "Blank Spellgems serve as the crystalline vessel for every bound spell, while Autocast Pedestals automate continuous utility and defensive spellcasting.\n\n" +
                "Obtaining Blank Spellgems:\n" +
                "▪ Pathway A (Starlight Condensation): Focus Starlight onto Glass or Glass Panes at an Astral Collector, Astral Infusion Pedestal, or Resonance Starlight Fountain.\n" +
                "▪ Pathway B (Crystal Seed Growth): Craft a Spellgem Crystal Seed (Amethyst Shard + 4 Redstone + 4 Quartz) and submerge the dropped seed in water for 10 minutes.\n\n" +
                "Autocast Pedestals:\n" +
                "Available in Stone, Marble, Quartz, and Astral Slate. Mount an Inscribed Spellgem or Apparatus, supply an Orbis Cell (internally or placed adjacent), and configure the 1.0s–60.0s Cast Timer, -90°..+90° Aim Pitch, and Redstone mode. Sneak-right-click a chest with any Casting Apparatus and then sneak-right-click the pedestal to link harvested item routing!",
                "spellcrafting_workstations", 3, new ItemStack(ModItems.AUTOCAST_PEDESTAL_ASTRAL_SLATE_ITEM.get()),
                640f, 0.0f, a_magic - 0.16f, false
        ));

        ALL_NODES.add(new CodexNode(
                "astral_scholar_journals", "Scholar's Journals (Volumes I–XIII)", "MAGIC",
                "All 13 personal field journals, memoirs, and chronicles of the Astral Spire scholars with 233 readable entries.",
                "Overview & Description:\n" +
                "Across thirteen leather-bound volumes and 233 chapters, the great scholars of Mount Aetheria and the Grand Observatorium—Archon Valerius, Master Oron, Lady Vespera, Ronald of Oakhaven, Master Artificer Kaelen, High Alchemist Justinian, Brother Cadmus, Archon Aurelius, High Astrologer Gerald, and High Astrologer Vaelin—recorded their discoveries of stellar Materia fountains, all 50 constellations, optical engineering, supernovae, the Red Void wars, and the Starlight Covenant.\n\n" +
                "Origin & Obtaining:\n" +
                "▪ Survival Crafting: Bind a Book with Scribing Ink (or an Ink Sac) and two thematic reagents matching each volume.\n" +
                "▪ Exploration & Combat: Found in Stronghold Libraries, Ancient Cities, Woodland Mansions, Temples, Dungeons, Bastions, End Cities, and Trial Vaults, or dropped by Gemini Goat Mages, Evokers, Witches, Cosmic Denizens, and major Bosses.\n\n" +
                "Reading & Shelving:\n" +
                "Right-click any volume to open the dual-page Scholar's Journal reader with an interactive chapter directory, persistent ribbon bookmarks, read-entry tracking, and Chiseled Bookshelf storage support.",
                "astral_celestial_atlas", 2, new ItemStack(ModItems.CELESTIAL_JOURNAL_VOL1.get()),
                560f, 0.0f, a_magic + 0.13f, false
        
        ));

        ALL_NODES.add(new CodexNode(
                "magic_space_ring", "Space Ring & Sealed Enchantment", "MAGIC",
                "Arcanite spatial storage curio ring (1 to 90 slots, oversized stack capacity up to 8,192, Eidolite upgrades, and Sealed I-X locks).",
                "Overview & Description:\n" +
                "The Space Ring is an Arcanite accessory worn in the Curios or Accessories ring slot that folds an expandable pocket of spatial storage around the wearer's hand. Both its total slot count (from 1 up to 90 slots) and its per-slot item stack capacity (from 64 up to 8,192 items per slot) scale dynamically with the amount of Materia infused into it.\n\n" +
                "Forging & Expanding:\n" +
                "▪ Base Arcanite Ring Band: Arrange 4x Arcanite Ingots in a circle inside a 3x3 crafting grid (top, left, right, and bottom) to forge an Arcanite Ring Band.\n" +
                "▪ Infusing Materia: Combine the Arcanite Ring Band (or the 4-ingot Arcanite circle directly) with one or more filled Materia Cells, Ampoules, or Raw Essences in a Crafting Table or Aetheric Synthesizer. All cells are drained and returned empty, while an existing Space Ring can be combined with more filled Materia Cells later to expand its space and stack size.\n" +
                "▪ Optional Eidolite Functions: Forging or upgrading a Space Ring with an Eidolite Core (or 2x Eidolite Ingots) plus a Crafting Table installs a slide-out Auto-Crafter drawer along the right side of the ring screen, while combining Eidolite with a Furnace or Materia Furnace installs a slide-out Materia Furnace drawer that smelts items on the go while keeping your ring storage open.\n\n" +
                "Accessing On the Go:\n" +
                "Open a Space Ring at any time by pressing the Open Space Ring keybind while worn (with bookmark tabs on the top-left to switch between two worn rings and a slide-out search/sort/stash drawer on the left), right-clicking while held in hand, or right-clicking the ring directly inside your inventory with an empty cursor. Each open draws a tiny spark of Materia from any carried Materia Cell, Ampoule, or Raw Essence.\n\n" +
                "The Sealed Enchantment (Tiers I-X):\n" +
                "Space Rings can be enchanted at an Enchanting Table with Sealed (Tiers 1 through 10), an enchantment unique to Space Rings. The first player to open a newly enchanted ring binds it to themselves, locking out everyone else. Another player can only break a Sealed lock by clicking Break Seal and spending a strictly higher stage of Materia than the seal's tier—except for Tier 10 (Sealed X), which is anchored by peak Materia Liminalia and can never be unsealed.",
                "hub_magic", 1, new ItemStack(ModItems.SPACE_RING.get()),
                320f, 0.0f, a_magic - 0.34f, false
        ));
    }


    private static ItemStack resolveBiome11Icon(String itemPath, Item fallback) {
        var itemOpt = BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("entropica", itemPath));
        if (itemOpt.isPresent() && itemOpt.get() != Items.AIR) {
            return new ItemStack(itemOpt.get());
        }
        return new ItemStack(fallback);
    }

    public static CodexNode getNodeById(String id) {
        for (CodexNode node : ALL_NODES) {
            if (node.id.equals(id)) {
                return node;
            }
        }
        return null;
    }
}
