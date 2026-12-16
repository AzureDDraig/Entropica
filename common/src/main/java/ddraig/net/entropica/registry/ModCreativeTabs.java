package ddraig.net.entropica.registry;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.api.EssenceType;
import ddraig.net.entropica.item.EssenceAmpouleItem;
import ddraig.net.entropica.item.EssenceItem;
import ddraig.net.entropica.item.VisFumeAmpouleItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.architectury.registry.registries.DeferredRegister;

public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Entropica.MODID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> BLOCKS_TAB = CREATIVE_MODE_TABS.register("blocks_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("itemGroup.entropica.blocks"))
            .icon(() -> ModItems.MATERIA_FURNACE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                ModBlocks.BLOCKS.getEntries().forEach(blockHolder -> {
                    if (blockHolder.isBound()) {
                        Item blockItem = blockHolder.get().asItem();
                        if (blockItem != Items.AIR && !isLogisticsItem(blockItem) && !isAestheticItem(blockItem) && !isWorldItem(blockItem)) {
                            output.accept(blockItem);
                        }
                    }
                });
            }).build());

    public static final RegistrySupplier<CreativeModeTab> ITEMS_TAB = CREATIVE_MODE_TABS.register("items_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 1)
            .title(Component.translatable("itemGroup.entropica.items"))
            .icon(() -> ModItems.ARCANUM_FOCUS.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                ModItems.ITEMS.getEntries().forEach(itemRegistryObject -> {
                    if (itemRegistryObject.isBound()) {
                        Item item = itemRegistryObject.get();

                        if (!(item instanceof net.minecraft.world.item.BlockItem) &&
                                !(item instanceof EssenceItem) &&
                                !(item instanceof EssenceAmpouleItem) &&
                                !(item instanceof VisFumeAmpouleItem) &&
                                !(item instanceof ddraig.net.entropica.item.ChalkItem) &&
                                !(item instanceof ddraig.net.entropica.item.SpectralDyeItem) &&
                                !itemRegistryObject.getId().getPath().contains("ampoule_base") &&
                                item != ModItems.SOULBOUND_BLADE.get() &&
                                item != ModItems.OBLIVION_BLADE.get() &&
                                item != ModItems.TIDAL_TRIDENT.get() &&
                                item != ModItems.VOID_SWORD.get() &&
                                item != ModItems.ESSENCE_HARVESTING_BLADE.get() &&
                                item != ModItems.BASALT_PICKAXE.get() &&
                                item != ModItems.WHISPERWOOD_WAND.get() &&
                                item != ModItems.SHIMMERING_FOCUS.get() &&
                                item != ModItems.AETHERIC_MONOCLE.get() &&
                                item != ModItems.MATERIA_VALUE_DETECTOR.get()) {

                            output.accept(item);
                        }
                    }
                });
            }).build());

    public static final RegistrySupplier<CreativeModeTab> MATERIA_ITEMS_TAB = CREATIVE_MODE_TABS.register("materia_items_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 2)
            .title(Component.translatable("itemGroup.entropica.materia_items"))
            .icon(() -> {
                ItemStack iconStack = new ItemStack(ModItems.LARGE_ESSENCE_AMPOULE.get());
                EssenceAmpouleItem.setEssenceType(iconStack, EssenceType.CHIMERA);
                return iconStack;
            })
            .displayItems((parameters, output) -> {
                output.accept(ModItems.SMALL_AMPOULE_BASE.get());
                output.accept(ModItems.MEDIUM_AMPOULE_BASE.get());
                output.accept(ModItems.LARGE_AMPOULE_BASE.get());

                for (EssenceType type : EssenceType.values()) {
                    if (type.isFragment()) {
                        ItemStack fragmentOrb = new ItemStack(ModItems.FRAGMENT_ESSENCE.get());
                        EssenceItem.setEssenceType(fragmentOrb, type);
                        output.accept(fragmentOrb);
                    } else {
                        ItemStack weakOrb = new ItemStack(ModItems.WEAK_ESSENCE.get());
                        EssenceItem.setEssenceType(weakOrb, type);
                        output.accept(weakOrb);

                        ItemStack avgOrb = new ItemStack(ModItems.AVERAGE_ESSENCE.get());
                        EssenceItem.setEssenceType(avgOrb, type);
                        output.accept(avgOrb);

                        ItemStack strongOrb = new ItemStack(ModItems.STRONG_ESSENCE.get());
                        EssenceItem.setEssenceType(strongOrb, type);
                        output.accept(strongOrb);

                        ItemStack smallEssenceAmp = new ItemStack(ModItems.SMALL_ESSENCE_AMPOULE.get());
                        EssenceAmpouleItem.setEssenceType(smallEssenceAmp, type);
                        output.accept(smallEssenceAmp);

                        ItemStack medEssenceAmp = new ItemStack(ModItems.MEDIUM_ESSENCE_AMPOULE.get());
                        EssenceAmpouleItem.setEssenceType(medEssenceAmp, type);
                        output.accept(medEssenceAmp);

                        ItemStack largeEssenceAmp = new ItemStack(ModItems.LARGE_ESSENCE_AMPOULE.get());
                        EssenceAmpouleItem.setEssenceType(largeEssenceAmp, type);
                        output.accept(largeEssenceAmp);

                        ItemStack smallFumeAmp = new ItemStack(ModItems.SMALL_MATERIA_FUMUS_AMPOULE.get());
                        VisFumeAmpouleItem.setEssenceType(smallFumeAmp, type);
                        output.accept(smallFumeAmp);

                        ItemStack medFumeAmp = new ItemStack(ModItems.MEDIUM_MATERIA_FUMUS_AMPOULE.get());
                        VisFumeAmpouleItem.setEssenceType(medFumeAmp, type);
                        output.accept(medFumeAmp);

                        ItemStack largeFumeAmp = new ItemStack(ModItems.LARGE_MATERIA_FUMUS_AMPOULE.get());
                        VisFumeAmpouleItem.setEssenceType(largeFumeAmp, type);
                        output.accept(largeFumeAmp);
                    }
                }
            }).build());

    public static final RegistrySupplier<CreativeModeTab> TOOLS_TAB = CREATIVE_MODE_TABS.register("tools_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 3)
            .title(Component.translatable("itemGroup.entropica.tools"))
            .icon(() -> ModItems.WHISPERWOOD_WAND.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.BASALT_PICKAXE.get());
                output.accept(ModItems.RUBBER_TAP.get());
                output.accept(ModItems.WHISPERWOOD_WAND.get());
                output.accept(ModItems.SHIMMERING_FOCUS.get());
                output.accept(ModItems.AETHERIC_MONOCLE.get());
                output.accept(ModItems.PROPAGATION_LENS.get());
                output.accept(ModItems.AETHERIC_LENS.get());
                output.accept(ModItems.VITAE_LENS.get());
                output.accept(ModItems.MATERIA_LENS.get());
                output.accept(ModItems.ARKANIST_MONOCLE.get());
                output.accept(ModItems.MATERIA_VALUE_DETECTOR.get());
                output.accept(ModItems.ARCANUM_FOCUS.get());
                output.accept(ModItems.SPELL_WAND.get());
                output.accept(ModItems.SPELL_STAFF.get());
                output.accept(ModItems.SPELL_GRIMOIRE.get());
                output.accept(ModItems.BLANK_SPELLGEM.get());
                output.accept(ModItems.SPELLGEM_SEED.get());
                output.accept(ModItems.BLANK_PARCHMENT.get());
                output.accept(ModItems.SCRIBING_INK.get());
                output.accept(ModItems.SPELL_PARCHMENT.get());
                output.accept(ModBlocks.ARCANE_SCRIBING_TABLE.get());
                output.accept(ModBlocks.RUNIC_ANVIL.get());
                output.accept(ModBlocks.AUTOCAST_PEDESTAL_STONE.get());
                output.accept(ModBlocks.AUTOCAST_PEDESTAL_MARBLE.get());
                output.accept(ModBlocks.AUTOCAST_PEDESTAL_QUARTZ.get());
                output.accept(ModBlocks.AUTOCAST_PEDESTAL_ASTRAL_SLATE.get());
                output.accept(ModItems.SPIKED_ARMOR_LINING.get());
                output.accept(ModItems.AEGIS_SHIELDING_LINING.get());
                output.accept(ModItems.THERMAL_INSULATED_BLANKET.get());
                output.accept(ModItems.GLACIAL_FOCUS_LENS.get());
                output.accept(ModItems.CAMOUFLAGE_CLOAK.get());
                output.accept(ModItems.AURORAL_WAND.get());
                output.accept(ModItems.CRYO_INSULATED_HELMET.get());
                output.accept(ModItems.CRYO_INSULATED_CHESTPLATE.get());
                output.accept(ModItems.CRYO_INSULATED_LEGGINGS.get());
                output.accept(ModItems.CRYO_INSULATED_BOOTS.get());
                output.accept(ModItems.AEGIS_WARDING_EMBLEM.get());
                output.accept(ModItems.AEGIS_SHIELDING_CHARM.get());
                output.accept(ModItems.SILENT_STRIDERS.get());
                output.accept(ModItems.CRYO_GRENADE.get());
                output.accept(ModItems.VAPOR_SHROUD_CLOAK.get());
                output.accept(ModItems.GROUNDING_COIL.get());
                output.accept(ModItems.BARROW_SLATE_GREAVES.get());
                output.accept(ModItems.RIME_CAP_SPORES.get());
                output.accept(ModItems.PHASE_RECALL_STONE.get());
                output.accept(ModItems.LEVIATHAN_RIFT_BELT.get());
                output.accept(ModItems.NULL_WEAVE_MANTLE.get());
                output.accept(ModItems.QILIN_PRISM_CIRCLET.get());
                output.accept(ModItems.SUN_GLAZED_TALISMAN.get());
                output.accept(ModItems.RADIANT_SNOWBALL.get());
                output.accept(ModItems.VITAE_FERTILIZER.get());
                output.accept(ModItems.STORM_KITE_GLIDER.get());
                output.accept(ModItems.CRYO_TEMPEST_HORN.get());
                output.accept(ModItems.TEMPEST_BOTTLE.get());
                output.accept(ModItems.SPORE_FILTER_MASK.get());
                output.accept(ModItems.CRYO_SPORE_POULTICE.get());
                output.accept(ModItems.GLAZED_SPORE_BOMB.get());
                output.accept(ModItems.MIRAGE_VEIL_GOGGLES.get());
                output.accept(ModItems.MIRAGE_DECOY_PRISM.get());
                output.accept(ModItems.SALAMANDER_WADER_HOOD.get());
                output.accept(ModItems.COPPER_SILT_SIEVE.get());
                output.accept(ModItems.DUST_DEVIL_AMPOULE.get());
                output.accept(ModItems.DUST_CORE_GOLEM_SPAWN_EGG.get());
                output.accept(ModItems.SANGUINE_ICE_LANCET.get());
                output.accept(ModItems.SANGUINE_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.SANGUINE_SEA_ANGEL_SPAWN_EGG.get());
                output.accept(ModItems.STARLIGHT_TUNING_CHISEL.get());
                output.accept(ModItems.STARLIGHT_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.ASTRAL_NAUTILUS_ARMOR.get());
                output.accept(ModItems.STARLIGHT_NAUTILUS_SPAWN_EGG.get());
                output.accept(ModItems.VAPOR_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.ARCANITE_GEYSER_BELLOWS.get());
                output.accept(ModItems.RESONITE_GEYSER_BELLOWS.get());
                output.accept(ModItems.VISCANITE_GEYSER_BELLOWS.get());
                output.accept(ddraig.net.entropica.item.SpellgemItem.createInscribedGem(ddraig.net.entropica.spell.assembly.SpellAssembly.createMagicMissileStarter(1)));
                output.accept(ddraig.net.entropica.item.SpellgemItem.createInscribedGem(ddraig.net.entropica.spell.assembly.SpellAssembly.createBasicBreakStarter(1)));
                output.accept(ddraig.net.entropica.item.SpellgemItem.createInscribedGem(ddraig.net.entropica.spell.assembly.SpellAssembly.createBasicWardStarter(1)));
                output.accept(ddraig.net.entropica.item.SpellgemItem.createInscribedGem(ddraig.net.entropica.spell.assembly.SpellAssembly.createBasicHealStarter(1)));
                output.accept(ddraig.net.entropica.item.SpellgemItem.createInscribedGem(ddraig.net.entropica.spell.assembly.SpellAssembly.createBasicWispStarter(1)));
                output.accept(ModItems.CHALK.get());
                output.accept(ModItems.DULL_CHALK.get());
                output.accept(ModItems.CONDUCTIVE_CHALK.get());
                output.accept(ModItems.RESONANT_CHALK.get());
                output.accept(ModItems.EIDOLIC_CHALK.get());
                output.accept(ModItems.ADVANCED_CHALK.get());
                output.accept(ModItems.ADVANCED_DULL_CHALK.get());
                output.accept(ModItems.ADVANCED_CONDUCTIVE_CHALK.get());
                output.accept(ModItems.ADVANCED_EIDOLIC_CHALK.get());
                // Astral Materia Instruments, Tools & Baubles
                output.accept(ModItems.LOOKING_GLASS.get());
                output.accept(ModItems.ASTROLABE.get());
                output.accept(ModItems.DRAFTING_COMPASS.get());
                output.accept(ModItems.STAR_CHART_BLANK.get());
                output.accept(ModItems.STAR_CHART_COMPLETED.get());
                output.accept(ModItems.ASTRAL_LINKING_WAND.get());
                output.accept(ModItems.CELESTIAL_ATLAS.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL1.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL2.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL3.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL4.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL5.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL6.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL7.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL8.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL9.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL10.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL11.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL12.get());
                output.accept(ModItems.CELESTIAL_JOURNAL_VOL13.get());
                output.accept(ModItems.MATERIA_FLUX_DISTRIBUTOR_ITEM.get());
                output.accept(ModItems.MORTAR_AND_PESTLE.get());
                output.accept(ModItems.CRYSTAL_SWORD.get());
                output.accept(ModItems.FROST_BITE_DAGGER.get());
                output.accept(ModItems.CRYSTAL_PICKAXE.get());
                output.accept(ModItems.CRYSTAL_AXE.get());
                output.accept(ModItems.CRYSTAL_SHOVEL.get());
                output.accept(ModItems.CRYSTAL_HOE.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_SWORD.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_PICKAXE.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_AXE.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_SHOVEL.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_HOE.get());
                output.accept(ModItems.SUN_WARDED_BUCKLER.get());

                // Biome 28: Storm-Swept Ridges Fulgurite Blocks, Gyro-Arc Lantern, Tempest-Ward Draught & Storm Gear
                output.accept(ModItems.WIND_SHEARED_FULGURITE_ITEM.get());
                output.accept(ModItems.CHARGED_FULGURITE_ITEM.get());
                output.accept(ModItems.STORM_RIDGE_LANTERN_ITEM.get());
                output.accept(ModItems.FULGURITE_BRAMBLE_ITEM.get());
                output.accept(ModItems.FULGURITE_SHARD.get());
                output.accept(ModItems.TEMPEST_WARD_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.GALE_ANCHOR_CRAMPONS.get());
                output.accept(ModItems.FULGURITE_STORM_MACE.get());

                // Biome 29: Spore-Wood Alpine Blocks, Polypore-Baffle Lantern, Spore Pods & Taiga-Spore Gear
                output.accept(ModItems.MYCELIAL_TAIGA_LOAM_ITEM.get());
                output.accept(ModItems.GOLDEN_SPORE_POLYPORE_ITEM.get());
                output.accept(ModItems.GOLDEN_SPORE_POLYPORE_SLAB_ITEM.get());
                output.accept(ModItems.SPORE_WARDEN_LANTERN_ITEM.get());
                output.accept(ModItems.YELLOW_SPORE_POD_ITEM.get());
                output.accept(ModItems.GOLDEN_PINE_BEARD_ITEM.get());
                output.accept(ModItems.GOLDEN_SPORE_SAC.get());
                output.accept(ModItems.SPORE_PINE_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.SPORE_STALKER_MOCCASINS.get());
                output.accept(ModItems.MYCELIAL_SPORE_CROOK.get());

                // Biome 30: Mirage Peaks Blocks, Flora, Draught, Boots & Disposable Sun-Spears (0 Aegis, 0 Sedge)
                output.accept(ModItems.VITREOUS_STONE_ITEM.get());
                output.accept(ModItems.MIRAGE_STRATA_STONE_ITEM.get());
                output.accept(ModItems.MIRAGE_STRATA_SLAB_ITEM.get());
                output.accept(ModItems.SHIMMERING_MIRAGE_BLOSSOM_ITEM.get());
                output.accept(ModItems.VITREOUS_GLASS_SHARD.get());
                output.accept(ModItems.MIRAGE_POLLEN.get());
                output.accept(ModItems.MIRAGE_CLARITY_AMPOULE.get());
                output.accept(ModItems.MIRAGE_STEP_BOOTS.get());
                output.accept(ModItems.REFRACTIVE_SUN_SPEAR.get());

                // Biome 31: Amber Pine-Vale Blocks, Flora, Draught, Boots & Disposable Sticky Pitch Bolas (Pure Oasis + Taiga)
                output.accept(ModItems.RESINOUS_PINE_DUFF_ITEM.get());
                output.accept(ModItems.SEEPING_PINE_PITCH_ITEM.get());
                output.accept(ModItems.AMBER_SUNDEW_ITEM.get());
                output.accept(ModItems.FOSSILIZED_AMBER_INCLUSION.get());
                output.accept(ModItems.PINE_ROSIN_BEAD.get());
                output.accept(ModItems.AMBER_VALE_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.RESIN_TREAD_BOOTS.get());
                output.accept(ModItems.STICKY_PITCH_BOLA.get());

                // Biome 32: Dust-Scoured Alpine Blocks, Shards & Disposable Scouring Grit-Pots (Pure Dust + Aegis)
                output.accept(ModItems.WIND_SCOURED_LOESS_ITEM.get());
                output.accept(ModItems.ABRASIVE_GRIT_DRIFT_ITEM.get());
                output.accept(ModItems.SCOURED_GRIT_SHARD.get());
                output.accept(ModItems.SCOURING_GRIT_POT.get());

                // Biome 33: Blood-Stone Ridges Blocks, Shared Sanguine Flora, Shards & Hematite Ridge-Spikes (Pure Blood + Aegis)
                output.accept(ModItems.SANGUINE_STONE_ITEM.get());
                output.accept(ModItems.CRIMSON_RIDGE_MOSS_ITEM.get());
                output.accept(ModItems.TALL_SANGUINE_LILY_ITEM.get());
                output.accept(ModItems.SANGUINE_CHALICE_BLOOM_ITEM.get());
                output.accept(ModItems.CRIMSON_VEIN_FERN_ITEM.get());
                output.accept(ModItems.SANGUINE_CLIFF_TENDRIL_ITEM.get());
                output.accept(ModItems.HEMATITE_SPURGE_ITEM.get());
                output.accept(ModItems.SANGUINE_HEMATITE_SHARD.get());
                output.accept(ModItems.HEMATITE_RIDGE_SPIKE.get());

                // Biome 34: Astral Valleys Blocks, Shared Astral/Taiga Flora, Boots & Stardust Flare-Darts (Pure Astral + Taiga)
                output.accept(ModItems.STAR_SPARKLE_GRASS_BLOCK_ITEM.get());
                output.accept(ModItems.STARLIT_TAIGA_LOAM_ITEM.get());
                output.accept(ModItems.ASTRAL_LUPINE_ITEM.get());
                output.accept(ModItems.SILVER_STAR_FERN_ITEM.get());
                output.accept(ModItems.STAR_DEW_BEARD_MOSS_ITEM.get());
                output.accept(ModItems.STAR_STRIDER_BOOTS.get());
                output.accept(ModItems.STARDUST_FLARE_DART.get());
                // Biome 35: Aura Alpine Flora & Zephyr Gale-Disc (Pure Aura + Aegis)
                output.accept(ModItems.ALPINE_EDELWEISS_ITEM.get());
                output.accept(ModItems.AURA_WIND_BELL_ITEM.get());
                output.accept(ModItems.ZEPHYR_RIBBON_VINE_ITEM.get());
                output.accept(ModItems.ZEPHYR_GALE_DISC.get());

                // Biome 36: Cold Abyssal Chasm Terrain, Shared Abyss/Taiga Flora & Diving Gear (Pure Abyss + Taiga)
                output.accept(ModItems.ABYSSAL_CHASM_MOSS_ITEM.get());
                output.accept(ModItems.DEEP_SEA_SLATE_ITEM.get());
                output.accept(ModItems.ABYSSAL_LICHEN_ITEM.get());
                output.accept(ModItems.HADAL_BELL_ANEMONE_ITEM.get());
                output.accept(ModItems.ABYSS_RIME_TENDRIL_ITEM.get());
                output.accept(ModItems.ABYSSAL_BALLAST_BOOTS.get());
                output.accept(ModItems.HADAL_DEPTH_CHARGE.get());
                output.accept(ModItems.ABYSSAL_DRAUGHT_AMPOULE.get());

                // Biome 37: Mossy Meadow Blocks, Shared Temperate Flora & Meadow Vitality Ampoule (Pure Overgrowth + Vitae)
                output.accept(ModItems.VITAE_MOSS_ITEM.get());
                output.accept(ModItems.VITAE_MOSS_SLAB_ITEM.get());
                output.accept(ModItems.OVERGROWN_STONE_ITEM.get());
                output.accept(ModItems.OVERGROWN_STONE_SLAB_ITEM.get());
                output.accept(ModItems.OVERGROWN_CALCITE_ITEM.get());
                output.accept(ModItems.OVERGROWN_CALCITE_SLAB_ITEM.get());
                output.accept(ModItems.OVERGROWN_DIORITE_ITEM.get());
                output.accept(ModItems.OVERGROWN_DIORITE_SLAB_ITEM.get());
                output.accept(ModItems.OVERGROWN_GRANITE_ITEM.get());
                output.accept(ModItems.OVERGROWN_GRANITE_SLAB_ITEM.get());
                output.accept(ModItems.OVERGROWN_DEEPSLATE_ITEM.get());
                output.accept(ModItems.OVERGROWN_DEEPSLATE_SLAB_ITEM.get());
                for (ddraig.net.entropica.block.biome37.DeepMossType mossType : ddraig.net.entropica.block.biome37.DeepMossType.specialVariants()) {
                    output.accept(mossType.applyToStack(new ItemStack(ModItems.OVERGROWN_DEEPSLATE_ITEM.get()),
                            ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock.MOSS_TYPE));
                }
                output.accept(ModItems.SCRAPER.get());
                output.accept(ModItems.DEEP_MOSS_TEAL_SCRAP.get());
                output.accept(ModItems.DEEP_MOSS_YELLOW_SCRAP.get());
                output.accept(ModItems.DEEP_MOSS_RED_SCRAP.get());
                output.accept(ModItems.DEEP_MOSS_BLUE_SCRAP.get());
                output.accept(ModItems.DEEP_MOSS_PURPLE_SCRAP.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_ORANGE_SCRAP.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_LIME_SCRAP.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_BLUE_SCRAP.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_NEON_SCRAP.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_ARGON_SCRAP.get());
                output.accept(ModItems.DEEP_MOSS_TEAL_BLOCK_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_YELLOW_BLOCK_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_RED_BLOCK_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_BLUE_BLOCK_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_PURPLE_BLOCK_ITEM.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_ORANGE_BLOCK_ITEM.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_LIME_BLOCK_ITEM.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_BLUE_BLOCK_ITEM.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_NEON_BLOCK_ITEM.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_ARGON_BLOCK_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_MUSHROOM_STEM_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_MUSHROOM_HYPHAE_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_MUSHROOM_PORE_BLOCK_ITEM.get());
                for (ddraig.net.entropica.block.biome37.DeepMossType mossType : ddraig.net.entropica.block.biome37.DeepMossType.values()) {
                    output.accept(mossType.applyToStack(new ItemStack(ModItems.DEEP_MOSS_MUSHROOM_CAP_BLOCK_ITEM.get()),
                            ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock.MOSS_TYPE));
                }
                for (ddraig.net.entropica.block.biome37.DeepMossType mossType : ddraig.net.entropica.block.biome37.DeepMossType.values()) {
                    output.accept(mossType.applyToStack(new ItemStack(ModItems.DEEP_MOSS_MUSHROOM_GILL_BLOCK_ITEM.get()),
                            ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock.MOSS_TYPE));
                }
                for (ddraig.net.entropica.block.biome37.DeepMossType mossType : ddraig.net.entropica.block.biome37.DeepMossType.values()) {
                    output.accept(mossType.applyToStack(new ItemStack(ModItems.DEEP_MOSS_MUSHROOM_ITEM.get()),
                            ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock.MOSS_TYPE));
                }
                output.accept(ModItems.SUN_DEW_CLOVER_ITEM.get());
                output.accept(ModItems.MEADOW_BUTTER_BELL_ITEM.get());
                output.accept(ModItems.MOSS_CURTAIN_VINE_ITEM.get());
                output.accept(ModItems.MEADOW_VITALITY_AMPOULE.get());

                // Biome 38: Whispering Grove Blocks, Future-Reuse Lagoon Blocks, 2-Tall Reeds, 3D Hush-Chime & Ampoule (Pure Abyss + Overgrowth)
                output.accept(ModItems.WHISPERING_MOSS_ITEM.get());
                output.accept(ModItems.ABYSSAL_ROOT_STONE_ITEM.get());
                output.accept(ModItems.LAGOON_TURF_MOSS_ITEM.get());
                output.accept(ModItems.LAGOON_OVERGROWN_STONE_ITEM.get());
                output.accept(ModItems.LAGOON_OVERGROWN_STONE_SLAB_ITEM.get());
                output.accept(ModItems.WHISPER_REED_ITEM.get());
                output.accept(ModItems.HUSH_BELL_LILY_ITEM.get());
                output.accept(ModItems.CANOPY_WHISPER_TENDRIL_ITEM.get());
                output.accept(ModItems.ECHOING_HUSH_CHIME_ITEM.get());
                output.accept(ModItems.WHISPERING_HUSH_AMPOULE.get());

                // Biome 39: Static Steppe Blocks & Flora (Pure Lightning + Overgrowth, 0 Ampoule, 0 Tuning-Rod)
                output.accept(ModItems.STEPPE_TURF_STONE_ITEM.get());
                output.accept(ModItems.MAGNETIC_IRON_SAND_ITEM.get());
                output.accept(ModItems.SHATTERED_FULGURITE_ITEM.get());
                output.accept(ModItems.FULGURITE_GRAVEL_GLASS_ITEM.get());
                output.accept(ModItems.GALVANIC_FEATHER_GRASS_ITEM.get());
                output.accept(ModItems.SPARK_THISTLE_ITEM.get());
                output.accept(ModItems.LODESTONE_LICHEN_MAT_ITEM.get());
                output.accept(ModItems.BLIGHTED_BARK_MULCH_ITEM.get());
                output.accept(ModItems.BLIGHT_FUNGAL_CAP_BLOCK_ITEM.get());
                output.accept(ModItems.BLIGHT_BLOSSOM_BELL_ITEM.get());
                output.accept(ModItems.BLIGHTED_GROUNDSKEEPER_SPAWN_EGG.get());
                output.accept(ModItems.ROTTING_OVIS_SPAWN_EGG.get());
                output.accept(ModItems.BARROW_HEATH_TURF_ITEM.get());
                output.accept(ModItems.CAIRN_BELL_HEATHER_ITEM.get());
                output.accept(ModItems.SEPULCHER_LYCH_BELL_ITEM.get());
                output.accept(ModItems.BARROW_TREAD_BOOTS.get());
                output.accept(ModItems.SEPULCHER_WARD_AMPOULE.get());
                output.accept(ModItems.NULL_CLOVER_TURF_ITEM.get());
                output.accept(ModItems.RIFT_PLUME_GRASS_ITEM.get());
                output.accept(ModItems.PHASE_SNAP_BELLFLOWER_ITEM.get());
                output.accept(ModItems.HORIZON_PHASE_WAYSTONE_ITEM.get());
                output.accept(ModItems.RIFT_SHEPHERDS_CROOK.get());
                output.accept(ModItems.POCKET_GLADE_POD.get());
                output.accept(ModItems.VOID_VERGE_AMPOULE.get());
                output.accept(ModItems.RED_VOID_SHADE_SPAWN_EGG.get());

                // Biome 43: 4.43 Radiant Fields Gilded Turf, 3D Flora, Pollen Ampoules, Thurible, 3D Vitae Core & Guardians
                output.accept(ModItems.GILDED_VITAE_TURF_ITEM.get());
                output.accept(ModItems.OVERGROWN_AUREATE_CALCITE_ITEM.get());
                output.accept(ModItems.OVERGROWN_AUREATE_CALCITE_SLAB_ITEM.get());
                output.accept(ModItems.GOLDEN_POLLEN_GRASS_ITEM.get());
                output.accept(ModItems.SUN_CHALICE_LILY_ITEM.get());
                output.accept(ModItems.VITAE_CORE_ITEM.get());
                output.accept(ModItems.GOLDEN_POLLEN_AMPOULE.get());
                output.accept(ModItems.SUN_FONT_THURIBLE.get());
                output.accept(ModItems.SOLAR_POLLEN_AMPOULE.get());
                output.accept(ModItems.HELIO_PRISM_SENTINEL_SPAWN_EGG.get());
                output.accept(ModItems.SUN_ROOT_WARDEN_SPAWN_EGG.get());

                // Biome 44: 4.44 Storm-Swept Plains Storm Capacitor, Wind-Runner Feather, Scute, Feather & Spawn Eggs
                output.accept(ModItems.STORM_CAPACITOR_ITEM.get());
                output.accept(ModItems.WIND_RUNNER_FEATHER.get());
                output.accept(ModItems.CHARGED_COPPER_SCUTE.get());
                output.accept(ModItems.ZEPHYR_FEATHER.get());
                output.accept(ModItems.STORM_CHARGED_DRAGONFLY_SPAWN_EGG.get());
                output.accept(ModItems.AURORA_WINGED_ZEPHYR_SPAWN_EGG.get());
                output.accept(ModItems.FUNGAL_MUD_PEAT.get());
                output.accept(ModItems.DENSE_PEAT_FIBER.get());
                output.accept(ModItems.FUNGAL_MUD_SOW_SPAWN_EGG.get());
                output.accept(ModItems.PEAT_COMPOST_BEAST_SPAWN_EGG.get());

                // Biome 46: 4.46 Shimmering Glade Flora, Mirage Sun-Catcher, Moss-Grown Prism Relic, Fauna Drops & Spawn Eggs
                output.accept(ModItems.SUN_DEW_PRISM_LILY_ITEM.get());
                output.accept(ModItems.MIRAGE_SUN_CATCHER_ITEM.get());
                output.accept(ModItems.MOSS_GROWN_RELIC.get());
                output.accept(ModItems.SOFT_MOSS_FEATHER.get());
                output.accept(ModItems.BARK_CHAMELEON_SCALE.get());
                output.accept(ModItems.SYLVAN_BOAR_HIDE.get());
                output.accept(ModItems.MOSSY_LOG_OWL_SPAWN_EGG.get());
                output.accept(ModItems.MOSSY_BARK_CHAMELEON_SPAWN_EGG.get());
                output.accept(ModItems.SYLVAN_BARK_BOAR_SPAWN_EGG.get());

                // Biome 47: 4.47 Amber Glade Flora, Amber Sap-Condenser, Moss-Wrapped Amber-Tear Charm, Fauna Drops & Spawn Eggs
                output.accept(ModItems.AMBER_TEAR_ORCHID_ITEM.get());
                output.accept(ModItems.AMBER_SAP_CONDENSER_ITEM.get());
                output.accept(ModItems.AMBER_TEAR_CHARM.get());
                output.accept(ModItems.SYLVAN_THORN_FUR.get());
                output.accept(ModItems.LICHEN_COATED_CLAW.get());
                output.accept(ModItems.SYLVAN_BRAMBLE_FOX_SPAWN_EGG.get());
                output.accept(ModItems.LICHEN_BACK_BADGER_SPAWN_EGG.get());

                // Biome 48: 4.48 Dust-Silt Heath — Dust-Woven Heath Talisman, Fused Silica Plate & Silica Scarab Spawn Egg
                output.accept(ModItems.DUST_WOVEN_TALISMAN.get());
                output.accept(ModItems.FUSED_SILICA_PLATE.get());
                output.accept(ModItems.SILICA_SCARAB_SPAWN_EGG.get());

                // Biome 49: 4.49 Crimson Orchard — Sinew-Blade Turf (+ Slab), Sanguine Sap-Press, Sanguine Heart-Root Talisman, Fauna Drops & Spawn Eggs
                output.accept(ModItems.SINEW_BLADE_TURF_ITEM.get());
                output.accept(ModItems.SINEW_BLADE_TURF_SLAB_ITEM.get());
                output.accept(ModItems.SANGUINE_SAP_PRESS_ITEM.get());
                output.accept(ModItems.SANGUINE_HEART_ROOT_TALISMAN.get());
                output.accept(ModItems.NIGHTHAUNT_FUR.get());
                output.accept(ModItems.IRONWOOD_HEART_CORE.get());
                output.accept(ModItems.NIGHTHAUNT_FELINE_SPAWN_EGG.get());
                output.accept(ModItems.MOSS_CORE_IRONROOT_GOLEM_SPAWN_EGG.get());

                // Biome 50: 4.50 Astral Grove — Liquid Starlight Bucket, Star-Moss Astrolabe Charm, Star-Dew Condenser, Drops & Spawn Egg
                output.accept(ModItems.LIQUID_STARLIGHT_BUCKET.get());
                output.accept(ModItems.STAR_MOSS_ASTROLABE_CHARM.get());
                output.accept(ModItems.STAR_DEW_CONDENSER_ITEM.get());
                output.accept(ModItems.MIRAGE_DUST.get());
                output.accept(ModItems.STARDUST_WHISKERS.get());
                output.accept(ModItems.ASTRAL_MIRAGE_STALKER_SPAWN_EGG.get());

                output.accept(ModItems.HEART_ROOT_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.DRAINED_CRYSTAL_SWORD.get());
                output.accept(ModItems.DRAINED_CRYSTAL_PICKAXE.get());
                output.accept(ModItems.DRAINED_CRYSTAL_AXE.get());
                output.accept(ModItems.DRAINED_CRYSTAL_SHOVEL.get());
                output.accept(ModItems.DRAINED_CRYSTAL_HOE.get());
                output.accept(ModItems.DRAINED_CRYSTAL_TOOL.get());
                output.accept(ModItems.RESPLENDENT_PRISM.get());
                output.accept(ModItems.MANTLE_OF_THE_STARS.get());
                output.accept(ModItems.GRAVITON_WAND.get());
                output.accept(ModItems.GRAVITON_SOLES.get());
                output.accept(ModItems.INERTIAL_ANCHOR_AMULET.get());
                output.accept(ModItems.ARCANITE_RING_BAND.get());
                output.accept(ModItems.SPACE_RING.get());
                net.minecraft.world.item.ItemStack apexSpaceRing = new net.minecraft.world.item.ItemStack(ModItems.SPACE_RING.get());
                ddraig.net.entropica.util.SpaceRingHelper.setState(
                        apexSpaceRing,
                        ddraig.net.entropica.component.SpaceRingState.fromInvestedMfum(
                                ddraig.net.entropica.component.SpaceRingState.MAX_MFUM_REF, true, true));
                output.accept(apexSpaceRing);
                output.accept(ModItems.SINGULARITY_GRENADE.get());
                output.accept(ModItems.FIRMAMENT_WEAVER.get());
                output.accept(ModBlocks.GRAVITON_BOUNCEPAD.get());
            }).build());

    public static final RegistrySupplier<CreativeModeTab> WEAPON_CRAFTING_TAB = CREATIVE_MODE_TABS.register("weapon_crafting_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 4)
            .title(Component.translatable("itemGroup.entropica.weapon_crafting"))
            .icon(() -> ModItems.ORBIS_ACCEPTOR.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModBlocks.EIDOLIC_FOCAL_PEDESTAL.get());
                output.accept(ModBlocks.ATTUNEMENT_PEDESTAL.get());
                output.accept(ModBlocks.MORPHIC_LOOM.get());
                output.accept(ModBlocks.CRUCIBLE.get());
                output.accept(ModBlocks.MARBLE_RITUAL_BOWL.get());
                output.accept(ModBlocks.BASALT_RITUAL_BOWL.get());
                output.accept(ModBlocks.GRANITE_RITUAL_BOWL.get());
                output.accept(ModItems.SPELL_GEM.get());

                output.accept(ModItems.ARCANITE_WEAPON_CORE.get());
                output.accept(ModItems.CHARGED_ARCANITE_WEAPON_CORE.get());
                output.accept(ModItems.ANCIENT_ARCANITE_WEAPON_CORE.get());

                output.accept(ModItems.VISCANITE_WEAPON_CORE.get());
                output.accept(ModItems.CHARGED_VISCANITE_WEAPON_CORE.get());
                output.accept(ModItems.ANCIENT_VISCANITE_WEAPON_CORE.get());

                output.accept(ModItems.RESONITE_WEAPON_CORE.get());
                output.accept(ModItems.CHARGED_RESONITE_WEAPON_CORE.get());
                output.accept(ModItems.ANCIENT_RESONITE_WEAPON_CORE.get());

                output.accept(ModItems.ARCANITE_TOOL_CORE.get());
                output.accept(ModItems.CHARGED_ARCANITE_TOOL_CORE.get());
                output.accept(ModItems.ANCIENT_ARCANITE_TOOL_CORE.get());

                output.accept(ModItems.VISCANITE_TOOL_CORE.get());
                output.accept(ModItems.CHARGED_VISCANITE_TOOL_CORE.get());
                output.accept(ModItems.ANCIENT_VISCANITE_TOOL_CORE.get());

                output.accept(ModItems.RESONITE_TOOL_CORE.get());
                output.accept(ModItems.CHARGED_RESONITE_TOOL_CORE.get());
                output.accept(ModItems.ANCIENT_RESONITE_TOOL_CORE.get());

                output.accept(ModItems.EIDOLITE_CORE.get());
                output.accept(ModItems.CHARGED_EIDOLITE_CORE.get());
                output.accept(ModItems.ANCIENT_EIDOLITE_CORE.get());

                output.accept(ModItems.GLADIUS_SHAPE_CONCEPT.get());
                output.accept(ModItems.LONGSWORD_SHAPE_CONCEPT.get());
                output.accept(ModItems.SHORTSWORD_SHAPE_CONCEPT.get());
                output.accept(ModItems.AKRAFENA_SHAPE_CONCEPT.get());

                output.accept(ModItems.HAND_AXE_SHAPE_CONCEPT.get());
                output.accept(ModItems.WAR_AXE_SHAPE_CONCEPT.get());
                output.accept(ModItems.POLE_AXE_SHAPE_CONCEPT.get());
                output.accept(ModItems.HALBERD_SHAPE_CONCEPT.get());
                output.accept(ModItems.BEARD_AXE_SHAPE_CONCEPT.get());

                output.accept(ModItems.SHORTBOW_SHAPE_CONCEPT.get());
                output.accept(ModItems.LONGBOW_SHAPE_CONCEPT.get());
                output.accept(ModItems.CROSSBOW_SHAPE_CONCEPT.get());
                output.accept(ModItems.REPEATER_SHAPE_CONCEPT.get());
                output.accept(ModItems.WAR_BOW_SHAPE_CONCEPT.get());

                output.accept(ModItems.PICKAXE_SHAPE_CONCEPT.get());
                output.accept(ModItems.SHOVEL_SHAPE_CONCEPT.get());
                output.accept(ModItems.ADZE_SHAPE_CONCEPT.get());
                output.accept(ModItems.PAXEL_SHAPE_CONCEPT.get());

                output.accept(ModItems.SPEAR_SHAPE_CONCEPT.get());
                output.accept(ModItems.MACE_SHAPE_CONCEPT.get());
                output.accept(ModItems.MORNING_STAR_SHAPE_CONCEPT.get());
                output.accept(ModItems.WARHAMMER_SHAPE_CONCEPT.get());
            }).build());

    public static final RegistrySupplier<CreativeModeTab> WEAPONS_TAB = CREATIVE_MODE_TABS.register("weapons_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 5)
            .title(Component.translatable("itemGroup.entropica.weapons"))
            .icon(() -> ModItems.SOULBOUND_BLADE.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.ESSENCE_HARVESTING_BLADE.get());
                output.accept(ModItems.SOULBOUND_BLADE.get());
                output.accept(ModItems.OBLIVION_BLADE.get());
                output.accept(ModItems.TIDAL_TRIDENT.get());
                output.accept(ModItems.VOID_SWORD.get());
                output.accept(ModItems.CRYSTAL_SWORD.get());
                output.accept(ModItems.FROST_BITE_DAGGER.get());
            }).build());

    public static final RegistrySupplier<CreativeModeTab> LOGISTICS_TAB = CREATIVE_MODE_TABS.register("logistics_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 6)
            .title(Component.translatable("itemGroup.entropica.logistics"))
            .icon(() -> ModItems.VAPOR_PNEUMATIC_PIPE_COPPER_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                ModBlocks.BLOCKS.getEntries().forEach(blockHolder -> {
                    Item blockItem = blockHolder.get().asItem();
                    if (blockItem != Items.AIR && isLogisticsItem(blockItem)) {
                        output.accept(blockItem);
                    }
                });
            }).build());

    private static boolean isLogisticsItem(Item item) {
        if (item == null) return false;
        net.minecraft.resources.ResourceLocation key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
        if (key == null) return false;
        String path = key.getPath();
        return path.contains("pipe") ||
               path.contains("pipeline") ||
               path.contains("conduit") ||
               path.contains("valve") ||
               path.contains("diverter") ||
               path.contains("port") ||
               path.contains("pump") ||
               path.contains("generator") ||
               path.contains("coupling") ||
               path.contains("distributor") ||
               path.contains("agitator") ||
               path.contains("bulb") ||
               path.contains("lamp_post") ||
               path.contains("fountain") ||
               path.contains("arbor") ||
               path.contains("vitrine") ||
               path.contains("clock") ||
               path.contains("balustrade") ||
               path.contains("optic");
    }

    public static final RegistrySupplier<CreativeModeTab> AESTHETICA_TAB = CREATIVE_MODE_TABS.register("aesthetica_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 0)
            .title(Component.translatable("itemGroup.entropica.aesthetica"))
            .icon(() -> ddraig.net.entropica.registry.AestheticGlassRegistry.ESSENCE_ENRICHED_GLASS.get().asItem().getDefaultInstance())
            .displayItems((parameters, output) -> {
                ddraig.net.entropica.registry.AestheticGlassRegistry.ALL_GLASS_ITEMS.forEach(itemSup -> output.accept(itemSup.get()));
            }).build());

    public static final RegistrySupplier<CreativeModeTab> WORLD_TAB = CREATIVE_MODE_TABS.register("world_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 1)
            .title(Component.translatable("itemGroup.entropica.world"))
            .icon(() -> ModItems.GREATER_MATERIA_BLESSING_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                // Materia Blessings
                output.accept(ModItems.MATERIA_BLESSING_ITEM.get());
                output.accept(ModItems.GREATER_MATERIA_BLESSING_ITEM.get());

                // Ores
                output.accept(ModBlocks.ENTROPIC_ORE.get());
                output.accept(ModItems.VORPALITE_ORE_ITEM.get());
                output.accept(ModItems.SORROWSTONE_ORE_ITEM.get());
                output.accept(ModItems.UMBRALITE_ORE_ITEM.get());

                // Aeterium Crystals & Buds
                output.accept(ModItems.AETERIUM_CRYSTAL_BLOCK_ITEM.get());
                output.accept(ModItems.BUDDING_AETERIUM_ITEM.get());
                output.accept(ModItems.AETERIUM_CLUSTER_ITEM.get());
                output.accept(ModItems.LARGE_AETERIUM_BUD_ITEM.get());
                output.accept(ModItems.MEDIUM_AETERIUM_BUD_ITEM.get());
                output.accept(ModItems.SMALL_AETERIUM_BUD_ITEM.get());

                // Ignisite Crystals & Buds
                output.accept(ModItems.IGNISITE_CRYSTAL_BLOCK_ITEM.get());
                output.accept(ModItems.BUDDING_IGNISITE_ITEM.get());
                output.accept(ModItems.IGNISITE_CLUSTER_ITEM.get());
                output.accept(ModItems.LARGE_IGNISITE_BUD_ITEM.get());
                output.accept(ModItems.MEDIUM_IGNISITE_BUD_ITEM.get());
                output.accept(ModItems.SMALL_IGNISITE_BUD_ITEM.get());

                // Mortisite Crystals & Buds
                output.accept(ModItems.MORTISITE_CRYSTAL_BLOCK_ITEM.get());
                output.accept(ModItems.BUDDING_MORTISITE_ITEM.get());
                output.accept(ModItems.MORTISITE_CLUSTER_ITEM.get());
                output.accept(ModItems.LARGE_MORTISITE_BUD_ITEM.get());
                output.accept(ModItems.MEDIUM_MORTISITE_BUD_ITEM.get());
                output.accept(ModItems.SMALL_MORTISITE_BUD_ITEM.get());

                // Flora & Trees
                output.accept(ModItems.RUBBER_LOG_ITEM.get());
                output.accept(ModItems.RUBBER_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_RUBBER_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_RUBBER_WOOD_ITEM.get());
                output.accept(ModItems.RUBBER_PLANKS_ITEM.get());
                output.accept(ModItems.RUBBER_LEAVES_ITEM.get());
                output.accept(ModItems.RUBBER_SAPLING_ITEM.get());
                output.accept(ModItems.RAW_RUBBER.get());
                output.accept(ModItems.SHIMMERPETAL_ITEM.get());
                output.accept(ModItems.SILVER_PINE_LOG_ITEM.get());
                output.accept(ModItems.SILVER_PINE_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_SILVER_PINE_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_SILVER_PINE_WOOD_ITEM.get());
                output.accept(ModItems.SILVER_PINE_PLANKS_ITEM.get());
                output.accept(ModItems.SILVER_PINE_LEAVES_ITEM.get());
                output.accept(ModItems.SILVER_PINE_SAPLING_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_ASTRAL_VEIL_WILLOW_WOOD_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_STAIRS_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_SLAB_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_FENCE_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_FENCE_GATE_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_DOOR_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_TRAPDOOR_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_BUTTON_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_CHEST_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_BARREL.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_VOID_BLIGHT_MANGROVE_WOOD_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_STAIRS_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_SLAB_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_FENCE_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_FENCE_GATE_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_DOOR_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_TRAPDOOR_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_BUTTON_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_CHEST_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_BARREL.get());
                output.accept(ModItems.RUBBER_STAIRS_ITEM.get());
                output.accept(ModItems.RUBBER_SLAB_ITEM.get());
                output.accept(ModItems.RUBBER_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.RUBBER_FENCE_ITEM.get());
                output.accept(ModItems.RUBBER_FENCE_GATE_ITEM.get());
                output.accept(ModItems.RUBBER_DOOR_ITEM.get());
                output.accept(ModItems.RUBBER_TRAPDOOR_ITEM.get());
                output.accept(ModItems.RUBBER_BUTTON_ITEM.get());
                output.accept(ModItems.RUBBER_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.RUBBER_CHEST_ITEM.get());
                output.accept(ModItems.RUBBER_BARREL.get());
                output.accept(ModItems.SILVER_PINE_STAIRS_ITEM.get());
                output.accept(ModItems.SILVER_PINE_SLAB_ITEM.get());
                output.accept(ModItems.SILVER_PINE_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.SILVER_PINE_FENCE_ITEM.get());
                output.accept(ModItems.SILVER_PINE_FENCE_GATE_ITEM.get());
                output.accept(ModItems.SILVER_PINE_DOOR_ITEM.get());
                output.accept(ModItems.SILVER_PINE_TRAPDOOR_ITEM.get());
                output.accept(ModItems.SILVER_PINE_BUTTON_ITEM.get());
                output.accept(ModItems.SILVER_PINE_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.SILVER_PINE_CHEST_ITEM.get());
                output.accept(ModItems.SILVER_PINE_BARREL.get());
                // Pine #1: Amber-Resin Pine Wood Suite
                output.accept(ModItems.AMBER_PINE_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_AMBER_PINE_LOG_ITEM.get());
                output.accept(ModItems.AMBER_PINE_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_AMBER_PINE_WOOD_ITEM.get());
                output.accept(ModItems.AMBER_PINE_PLANKS_ITEM.get());
                output.accept(ModItems.AMBER_PINE_STAIRS_ITEM.get());
                output.accept(ModItems.AMBER_PINE_SLAB_ITEM.get());
                output.accept(ModItems.AMBER_PINE_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.AMBER_PINE_FENCE_ITEM.get());
                output.accept(ModItems.AMBER_PINE_FENCE_GATE_ITEM.get());
                output.accept(ModItems.AMBER_PINE_DOOR_ITEM.get());
                output.accept(ModItems.AMBER_PINE_TRAPDOOR_ITEM.get());
                output.accept(ModItems.AMBER_PINE_BUTTON_ITEM.get());
                output.accept(ModItems.AMBER_PINE_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.AMBER_PINE_CHEST_ITEM.get());
                output.accept(ModItems.AMBER_PINE_BARREL_ITEM.get());
                output.accept(ModItems.AMBER_PINE_LEAVES_ITEM.get());
                output.accept(ModItems.AMBER_PINE_SAPLING_ITEM.get());
                // Pine #2: Barrow Black-Pine Wood Suite
                output.accept(ModItems.BARROW_PINE_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_BARROW_PINE_LOG_ITEM.get());
                output.accept(ModItems.BARROW_PINE_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_BARROW_PINE_WOOD_ITEM.get());
                output.accept(ModItems.BARROW_PINE_PLANKS_ITEM.get());
                output.accept(ModItems.BARROW_PINE_STAIRS_ITEM.get());
                output.accept(ModItems.BARROW_PINE_SLAB_ITEM.get());
                output.accept(ModItems.BARROW_PINE_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.BARROW_PINE_FENCE_ITEM.get());
                output.accept(ModItems.BARROW_PINE_FENCE_GATE_ITEM.get());
                output.accept(ModItems.BARROW_PINE_DOOR_ITEM.get());
                output.accept(ModItems.BARROW_PINE_TRAPDOOR_ITEM.get());
                output.accept(ModItems.BARROW_PINE_BUTTON_ITEM.get());
                output.accept(ModItems.BARROW_PINE_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.BARROW_PINE_CHEST_ITEM.get());
                output.accept(ModItems.BARROW_PINE_BARREL_ITEM.get());
                output.accept(ModItems.BARROW_PINE_LEAVES_ITEM.get());
                output.accept(ModItems.BARROW_PINE_SAPLING_ITEM.get());
                // Pine #3: Bristlecone Crag-Pine Wood Suite
                output.accept(ModItems.BRISTLECONE_PINE_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_BRISTLECONE_PINE_LOG_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_BRISTLECONE_PINE_WOOD_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_PLANKS_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_STAIRS_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_SLAB_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_FENCE_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_FENCE_GATE_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_DOOR_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_TRAPDOOR_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_BUTTON_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_CHEST_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_BARREL_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_LEAVES_ITEM.get());
                output.accept(ModItems.BRISTLECONE_PINE_SAPLING_ITEM.get());
                // Pine #4: Astral Star-Pine Wood Suite
                output.accept(ModItems.ASTRAL_PINE_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_ASTRAL_PINE_LOG_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_ASTRAL_PINE_WOOD_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_PLANKS_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_STAIRS_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_SLAB_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_FENCE_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_FENCE_GATE_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_DOOR_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_TRAPDOOR_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_BUTTON_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_CHEST_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_BARREL_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_LEAVES_ITEM.get());
                output.accept(ModItems.ASTRAL_PINE_SAPLING_ITEM.get());
                // Pine #5: Sanguine Red-Pine Wood Suite
                output.accept(ModItems.SANGUINE_PINE_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_SANGUINE_PINE_LOG_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_SANGUINE_PINE_WOOD_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_PLANKS_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_STAIRS_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_SLAB_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_FENCE_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_FENCE_GATE_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_DOOR_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_TRAPDOOR_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_BUTTON_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_CHEST_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_BARREL_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_LEAVES_ITEM.get());
                output.accept(ModItems.SANGUINE_PINE_SAPLING_ITEM.get());
                // Biome 50 Wood Suites: L1 Astral Wood & L2 Constellation Wood
                output.accept(ModItems.ASTRAL_WOOD_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_ASTRAL_WOOD_LOG_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_ASTRAL_WOOD_WOOD_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_PLANKS_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_STAIRS_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_SLAB_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_FENCE_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_FENCE_GATE_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_DOOR_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_TRAPDOOR_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_BUTTON_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_CHEST_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_BARREL_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_LEAVES_ITEM.get());
                output.accept(ModItems.ASTRAL_WOOD_SAPLING_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_CONSTELLATION_WOOD_LOG_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_CONSTELLATION_WOOD_WOOD_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_PLANKS_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_STAIRS_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_SLAB_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_FENCE_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_FENCE_GATE_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_DOOR_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_TRAPDOOR_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_BUTTON_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_CHEST_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_BARREL_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_LEAVES_ITEM.get());
                output.accept(ModItems.CONSTELLATION_WOOD_SAPLING_ITEM.get());
                // Mushroom #1: Verdant Canopy-Parasol Giant Mushroom Suite
                output.accept(ModItems.VERDANT_PARASOL_STEM_ITEM.get());
                output.accept(ModItems.VERDANT_PARASOL_HYPHAE_ITEM.get());
                output.accept(ModItems.VERDANT_PARASOL_CAP_BLOCK_ITEM.get());
                output.accept(ModItems.VERDANT_PARASOL_PORE_BLOCK_ITEM.get());
                output.accept(ModItems.VERDANT_PARASOL_GILL_BLOCK_ITEM.get());
                output.accept(ModItems.VERDANT_PARASOL_MUSHROOM_ITEM.get());
                // Mushroom #2: Abyssal Lantern-Cap Giant Mushroom Suite
                output.accept(ModItems.ABYSSAL_LANTERN_CAP_STEM_ITEM.get());
                output.accept(ModItems.ABYSSAL_LANTERN_CAP_HYPHAE_ITEM.get());
                output.accept(ModItems.ABYSSAL_LANTERN_CAP_BLOCK_ITEM.get());
                output.accept(ModItems.ABYSSAL_LANTERN_CAP_PORE_BLOCK_ITEM.get());
                output.accept(ModItems.ABYSSAL_LANTERN_CAP_GILL_BLOCK_ITEM.get());
                output.accept(ModItems.ABYSSAL_LANTERN_CAP_MUSHROOM_ITEM.get());
                // Mushroom #3: Ochre Dune-Bolete Giant Mushroom Suite
                output.accept(ModItems.OCHRE_BOLETE_STEM_ITEM.get());
                output.accept(ModItems.OCHRE_BOLETE_HYPHAE_ITEM.get());
                output.accept(ModItems.OCHRE_BOLETE_CAP_BLOCK_ITEM.get());
                output.accept(ModItems.OCHRE_BOLETE_PORE_BLOCK_ITEM.get());
                output.accept(ModItems.OCHRE_BOLETE_TUBE_BLOCK_ITEM.get());
                output.accept(ModItems.OCHRE_BOLETE_MUSHROOM_ITEM.get());
                // Tree #1 (Beyond Pines): Aureate Blossom-Pear Wood Suite
                output.accept(ModItems.AUREATE_PEAR_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_AUREATE_PEAR_LOG_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_AUREATE_PEAR_WOOD_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_PLANKS_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_STAIRS_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_SLAB_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_FENCE_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_FENCE_GATE_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_DOOR_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_TRAPDOOR_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_BUTTON_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_CHEST_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_BARREL_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_LEAVES_ITEM.get());
                output.accept(ModItems.AUREATE_PEAR_SAPLING_ITEM.get());
                // Tree #2 (Beyond Pines): Blight-Thorn Hawthorn Wood Suite
                output.accept(ModItems.BLIGHT_THORN_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_BLIGHT_THORN_LOG_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_BLIGHT_THORN_WOOD_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_PLANKS_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_STAIRS_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_SLAB_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_FENCE_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_FENCE_GATE_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_DOOR_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_TRAPDOOR_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_BUTTON_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_CHEST_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_BARREL_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_LEAVES_ITEM.get());
                output.accept(ModItems.BLIGHT_THORN_SAPLING_ITEM.get());
                // Tree #3 (Beyond Pines): Sepulcher Weeping-Yew Wood Suite
                output.accept(ModItems.SEPULCHER_YEW_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_SEPULCHER_YEW_LOG_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_SEPULCHER_YEW_WOOD_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_PLANKS_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_STAIRS_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_SLAB_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_FENCE_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_FENCE_GATE_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_DOOR_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_TRAPDOOR_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_BUTTON_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_CHEST_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_BARREL_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_LEAVES_ITEM.get());
                output.accept(ModItems.SEPULCHER_YEW_SAPLING_ITEM.get());
                // Tree #4 (Beyond Pines): Auroral Prism-Maple Wood Suite
                output.accept(ModItems.AURORAL_MAPLE_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_AURORAL_MAPLE_LOG_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_AURORAL_MAPLE_WOOD_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_PLANKS_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_STAIRS_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_SLAB_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_FENCE_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_FENCE_GATE_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_DOOR_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_TRAPDOOR_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_BUTTON_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_CHEST_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_BARREL_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_LEAVES_ITEM.get());
                output.accept(ModItems.AURORAL_MAPLE_SAPLING_ITEM.get());
                // Tree #5 (Beyond Pines): Eclipse Ebony Wood Suite
                output.accept(ModItems.ECLIPSE_EBONY_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_ECLIPSE_EBONY_LOG_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_ECLIPSE_EBONY_WOOD_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_PLANKS_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_STAIRS_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_SLAB_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_FENCE_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_FENCE_GATE_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_DOOR_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_TRAPDOOR_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_BUTTON_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_CHEST_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_BARREL_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_LEAVES_ITEM.get());
                output.accept(ModItems.ECLIPSE_EBONY_SAPLING_ITEM.get());
                // Tree #6 (Beyond Pines): Zephyr Whisper-Ash Wood Suite
                output.accept(ModItems.ZEPHYR_ASH_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_ZEPHYR_ASH_LOG_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_ZEPHYR_ASH_WOOD_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_PLANKS_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_STAIRS_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_SLAB_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_FENCE_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_FENCE_GATE_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_DOOR_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_TRAPDOOR_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_BUTTON_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_CHEST_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_BARREL_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_LEAVES_ITEM.get());
                output.accept(ModItems.ZEPHYR_ASH_SAPLING_ITEM.get());
                // Tree #7 (Beyond Pines): Lagoon Banyan Wood Suite
                output.accept(ModItems.LAGOON_BANYAN_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_LAGOON_BANYAN_LOG_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_LAGOON_BANYAN_WOOD_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_PLANKS_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_STAIRS_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_SLAB_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_FENCE_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_FENCE_GATE_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_DOOR_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_TRAPDOOR_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_BUTTON_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_CHEST_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_BARREL_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_LEAVES_ITEM.get());
                output.accept(ModItems.LAGOON_BANYAN_SAPLING_ITEM.get());
                // Tree #8 (Beyond Pines): Oasis Fan-Palm Wood Suite
                output.accept(ModItems.OASIS_PALM_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_OASIS_PALM_LOG_ITEM.get());
                output.accept(ModItems.OASIS_PALM_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_OASIS_PALM_WOOD_ITEM.get());
                output.accept(ModItems.OASIS_PALM_PLANKS_ITEM.get());
                output.accept(ModItems.OASIS_PALM_STAIRS_ITEM.get());
                output.accept(ModItems.OASIS_PALM_SLAB_ITEM.get());
                output.accept(ModItems.OASIS_PALM_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.OASIS_PALM_FENCE_ITEM.get());
                output.accept(ModItems.OASIS_PALM_FENCE_GATE_ITEM.get());
                output.accept(ModItems.OASIS_PALM_DOOR_ITEM.get());
                output.accept(ModItems.OASIS_PALM_TRAPDOOR_ITEM.get());
                output.accept(ModItems.OASIS_PALM_BUTTON_ITEM.get());
                output.accept(ModItems.OASIS_PALM_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.OASIS_PALM_CHEST_ITEM.get());
                output.accept(ModItems.OASIS_PALM_BARREL_ITEM.get());
                output.accept(ModItems.OASIS_PALM_LEAVES_ITEM.get());
                output.accept(ModItems.OASIS_PALM_SAPLING_ITEM.get());
                // Tree #9 (Beyond Pines): Canyon Mesquite Wood Suite
                output.accept(ModItems.CANYON_MESQUITE_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_CANYON_MESQUITE_LOG_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_CANYON_MESQUITE_WOOD_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_PLANKS_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_STAIRS_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_SLAB_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_FENCE_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_FENCE_GATE_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_DOOR_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_TRAPDOOR_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_BUTTON_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_CHEST_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_BARREL_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_LEAVES_ITEM.get());
                output.accept(ModItems.CANYON_MESQUITE_SAPLING_ITEM.get());
                // Tree #10 (Beyond Pines, Final #18/18): Soulfire Char-Ash Wood Suite
                output.accept(ModItems.SOULFIRE_ASH_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_SOULFIRE_ASH_LOG_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_SOULFIRE_ASH_WOOD_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_PLANKS_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_STAIRS_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_SLAB_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_FENCE_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_FENCE_GATE_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_DOOR_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_TRAPDOOR_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_BUTTON_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_CHEST_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_BARREL_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_LEAVES_ITEM.get());
                output.accept(ModItems.SOULFIRE_ASH_SAPLING_ITEM.get());
                output.accept(ModItems.AMBER_STAIRS_ITEM.get());
                output.accept(ModItems.AMBER_SLAB_ITEM.get());
                output.accept(ModItems.AMBER_VERTICAL_SLAB_ITEM.get());
                output.accept(ModItems.AMBER_FENCE_ITEM.get());
                output.accept(ModItems.AMBER_FENCE_GATE_ITEM.get());
                output.accept(ModItems.AMBER_DOOR_ITEM.get());
                output.accept(ModItems.AMBER_TRAPDOOR_ITEM.get());
                output.accept(ModItems.AMBER_BUTTON_ITEM.get());
                output.accept(ModItems.AMBER_PRESSURE_PLATE_ITEM.get());
                output.accept(ModItems.AMBER_CHEST_ITEM.get());
                output.accept(ModItems.AMBER_BARREL.get());

                
                // Astral-Veil Willow Set
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_ASTRAL_VEIL_WILLOW_LOG_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_PLANKS_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_LEAVES_ITEM.get());
                output.accept(ModItems.ASTRAL_VEIL_WILLOW_SAPLING_ITEM.get());

                // Void-Blight Mangrove Set
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_VOID_BLIGHT_MANGROVE_LOG_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_PLANKS_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_LEAVES_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_ROOT_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_MANGROVE_SAPLING_ITEM.get());
                output.accept(ModItems.VOID_BLIGHT_POD.get());

                // Nether Flora Blocks
                output.accept(ModItems.SPORE_CANNON_PUFFBALL_ITEM.get());
                output.accept(ModItems.PYRE_THORN_LAUNCHER_ITEM.get());
                output.accept(ModItems.SPORE_BEARING_PITCHER_PLUMP_ITEM.get());
                output.accept(ModItems.BLOOD_TENDRIL_BRAMBLE_ITEM.get());
                output.accept(ModItems.SOOT_VEIL_BLIGHT_CAP_ITEM.get());
                output.accept(ModItems.MAGMA_GRIP_TENDRILS_ITEM.get());

                // Amber-Wood Set
                output.accept(ModItems.AMBER_LOG_ITEM.get());
                output.accept(ModItems.AMBER_WOOD_ITEM.get());
                output.accept(ModItems.STRIPPED_AMBER_LOG_ITEM.get());
                output.accept(ModItems.STRIPPED_AMBER_WOOD_ITEM.get());
                output.accept(ModItems.AMBER_PLANKS_ITEM.get());
                output.accept(ModItems.AMBER_LEAVES_ITEM.get());
                output.accept(ModItems.AMBER_SAPLING_ITEM.get());
                output.accept(ModItems.AMBER_CHUNK.get());


                output.accept(ModItems.RIMEBLOOM_ITEM.get());

                output.accept(ModItems.AEGIS_ROSE_ITEM.get());
                output.accept(ModItems.AEGIS_ROSE_PETALS.get());
                output.accept(ModItems.AMBER_NECTAR_BLOSSOM_ITEM.get());
                output.accept(ModItems.AMBER_NECTAR_CUP.get());
                output.accept(ModItems.AMBER_NECTAR.get());
                output.accept(ModItems.SOUL_FLAME_ORCHID_ITEM.get());
                output.accept(ModItems.SOUL_FLAME_PETAL.get());
                output.accept(ModItems.SOULFIRE_NECTAR.get());
                output.accept(ModItems.AURORAL_BUTTERCUP_ITEM.get());
                output.accept(ModItems.AURORAL_PETAL.get());
                output.accept(ModItems.AURORAL_POLLEN.get());
                output.accept(ModItems.STARDUST_BELL_ITEM.get());
                output.accept(ModItems.STARDUST_BELL_PETAL.get());
                output.accept(ModItems.STARDUST_NECTAR.get());
                output.accept(ModItems.FULGURITE_SWAMP_BLOOM_ITEM.get());
                output.accept(ModItems.FULGURITE_PETAL.get());
                output.accept(ModItems.FULGURITE_STIGMA.get());
                output.accept(ModItems.GALE_BLOOM_DANDELION_ITEM.get());
                output.accept(ModItems.GALE_SPORE_PUFF.get());
                output.accept(ModItems.GALE_POPPED_SPORE.get());
                output.accept(ModItems.CRYO_STATIC_SHRUB_ITEM.get());
                output.accept(ModItems.CRYO_STATIC_TWIG.get());
                output.accept(ModItems.CRYO_STATIC_LEAF.get());
                output.accept(ModItems.CRYO_STATIC_ROOTLING.get());
                output.accept(ModItems.VITREOUS_CACTUS_ITEM.get());
                output.accept(ModItems.VITREOUS_NEEDLE.get());
                output.accept(ModItems.VITREOUS_CACTUS_FLESH.get());
                output.accept(ModItems.BARROW_MOSS_ITEM.get());
                output.accept(ModItems.BARROW_MOSS_CARPET_ITEM.get());
                output.accept(ModItems.BARROW_MOSS_FIBER.get());
                output.accept(ModItems.ABYSSAL_WEEPROOT_ITEM.get());
                output.accept(ModItems.ABYSSAL_TENDRIL.get());
                output.accept(ModItems.BLOOD_ROOT_SUCCULENT_ITEM.get());
                output.accept(ModItems.BLOOD_ROOT_PULP.get());

                // Round 2 Flora Additions
                output.accept(ModItems.VITAE_ORCHID_ITEM.get());
                output.accept(ModItems.VITAE_PETAL.get());
                output.accept(ModItems.SPORE_BURST_PUFFBALL_ITEM.get());
                output.accept(ModItems.SPORE_PUFF.get());
                output.accept(ModItems.FULGURITE_REED_ITEM.get());
                output.accept(ModItems.GALE_THISTLE_ITEM.get());
                output.accept(ModItems.GALE_SEED.get());
                output.accept(ModItems.MIST_VEIL_MARSHMALLOW_ITEM.get());
                output.accept(ModItems.MIST_VEIL_MARSHMALLOW_POD.get());

                // Round 3 Flora Additions
                output.accept(ModItems.AEGIS_SPIRE_ORCHID_ITEM.get());
                output.accept(ModItems.TALL_AEGIS_SPIRE_ORCHID_ITEM.get());
                output.accept(ModItems.AEGIS_SPIRE_PETAL.get());
                output.accept(ModItems.PYRE_SPROUT_ITEM.get());
                output.accept(ModItems.PYRE_SPROUT_SEED.get());
                output.accept(ModItems.EMBER_PULP.get());
                output.accept(ModItems.AURA_DRIFT_SEDGE_ITEM.get());
                output.accept(ModItems.AURA_DRIFT_FIBER.get());
                output.accept(ModItems.STATIC_SPEAR_GRASS_ITEM.get());
                output.accept(ModItems.SPECTRAL_LANTERN_FLOWER_ITEM.get());
                output.accept(ModItems.SPECTRAL_LANTERN_POD.get());
                output.accept(ModItems.CINDER_SPORE_MUSHROOM_ITEM.get());
                output.accept(ModItems.CINDER_SPORE_CAP.get());

                // Round 4 Flora Additions
                output.accept(ModItems.NECROTIC_ROSE_OF_JERICHO_ITEM.get());
                output.accept(ModItems.NECROTIC_ROSE_PETAL.get());
                output.accept(ModItems.VOID_STALKER_ORCHID_ITEM.get());
                output.accept(ModItems.VOID_STALKER_PETAL.get());
                output.accept(ModItems.STARDUST_ALOE_ITEM.get());
                output.accept(ModItems.STARDUST_ALOE_LEAF.get());
                output.accept(ModItems.SANGUINE_LILY_ITEM.get());
                output.accept(ModItems.SANGUINE_LILY_PAD.get());
                output.accept(ModItems.AURORAL_LILY_PAD_ITEM.get());
                output.accept(ModItems.CINDER_GRIP_LICHEN_ITEM.get());
                output.accept(ModItems.CINDER_LICHEN_FLAKES.get());
                output.accept(ModItems.SOOT_SHROUD_FUNGI_ITEM.get());
                output.accept(ModItems.SOOT_SHROUD_CAP.get());
                output.accept(ModItems.PYROCYST_ALGAE_ITEM.get());
                output.accept(ModItems.PYROCYST_VESICLE.get());

                output.accept(ModItems.BARROW_FUNGAL_SHELF_CAP_ITEM.get());
                output.accept(ModItems.BARROW_FUNGAL_CAP.get());
                output.accept(ModItems.SPORE_FUNGAL_SHELF_CAP_ITEM.get());
                output.accept(ModItems.SPORE_FUNGAL_CAP.get());
                output.accept(ModItems.BLIGHT_FUNGAL_SHELF_CAP_ITEM.get());
                output.accept(ModItems.BLIGHT_FUNGAL_CAP.get());
                output.accept(ModItems.FROST_FUNGAL_SHELF_CAP_ITEM.get());
                output.accept(ModItems.FROST_FUNGAL_CAP.get());
                output.accept(ModItems.CINDER_FUNGAL_SHELF_CAP_ITEM.get());
                output.accept(ModItems.CINDER_FUNGAL_CAP.get());
                output.accept(ModItems.ASTRAL_FUNGAL_SHELF_CAP_ITEM.get());
                output.accept(ModItems.ASTRAL_FUNGAL_CAP.get());
                output.accept(ModItems.DAWN_FUNGAL_SHELF_CAP_ITEM.get());
                output.accept(ModItems.DAWN_FUNGAL_CAP.get());
                output.accept(ModItems.SANGUINE_FUNGAL_SHELF_CAP_ITEM.get());
                output.accept(ModItems.SANGUINE_FUNGAL_CAP.get());
                output.accept(ModItems.STATIC_FUNGAL_SHELF_CAP_ITEM.get());
                output.accept(ModItems.STATIC_FUNGAL_CAP.get());

                // 4 Tree Families Wood Suites
                                output.accept(ModItems.ECHO_FRUIT.get());
                output.accept(ModItems.MATERIA_ECHO_BARK.get());
                output.accept(ModItems.MATERIA_ECHO_LOG.get());
                output.accept(ModItems.STRIPPED_MATERIA_ECHO_LOG.get());
                output.accept(ModItems.MATERIA_ECHO_WOOD.get());
                output.accept(ModItems.STRIPPED_MATERIA_ECHO_WOOD.get());
                output.accept(ModItems.MATERIA_ECHO_PLANKS.get());
                output.accept(ModItems.MATERIA_ECHO_LEAVES.get());
                output.accept(ModItems.MATERIA_ECHO_SAPLING.get());
                output.accept(ModItems.MATERIA_ECHO_STAIRS.get());
                output.accept(ModItems.MATERIA_ECHO_SLAB.get());
                output.accept(ModItems.MATERIA_ECHO_VERTICAL_SLAB.get());
                output.accept(ModItems.MATERIA_ECHO_FENCE.get());
                output.accept(ModItems.MATERIA_ECHO_FENCE_GATE.get());
                output.accept(ModItems.MATERIA_ECHO_DOOR_ITEM.get());
                output.accept(ModItems.MATERIA_ECHO_TRAPDOOR_ITEM.get());
                output.accept(ModItems.MATERIA_ECHO_BUTTON.get());
                output.accept(ModItems.MATERIA_ECHO_PRESSURE_PLATE.get());
                output.accept(ModItems.MATERIA_ECHO_CHEST_ITEM.get());
                output.accept(ModItems.MATERIA_ECHO_BARREL.get());
                output.accept(ModItems.CINDER_ASH_FLAKES.get());
                output.accept(ModItems.BIOLUMINESCENT_SPORE_POD.get());
                output.accept(ModItems.AETHERIC_BIRCH_BARK.get());
                output.accept(ModItems.STARLIGHT_FLAKES.get());
                output.accept(ModItems.IRON_ROOT_SAP.get());
                output.accept(ModItems.ASTRAL_WILLOW_FIBRE.get());
                output.accept(ModItems.BLIGHTED_BARK_FLAKES.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_LOG.get());
                output.accept(ModItems.STRIPPED_PYRE_ASH_CEDAR_LOG.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_WOOD.get());
                output.accept(ModItems.STRIPPED_PYRE_ASH_CEDAR_WOOD.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_PLANKS.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_LEAVES.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_SAPLING.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_STAIRS.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_SLAB.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_VERTICAL_SLAB.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_FENCE.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_FENCE_GATE.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_DOOR_ITEM.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_TRAPDOOR_ITEM.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_BUTTON.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_PRESSURE_PLATE.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_CHEST_ITEM.get());
                output.accept(ModItems.PYRE_ASH_CEDAR_BARREL.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_LOG.get());
                output.accept(ModItems.STRIPPED_ABYSSAL_SPORE_CYPRESS_LOG.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_WOOD.get());
                output.accept(ModItems.STRIPPED_ABYSSAL_SPORE_CYPRESS_WOOD.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_PLANKS.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_LEAVES.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_SAPLING.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_STAIRS.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_SLAB.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_VERTICAL_SLAB.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_FENCE.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_FENCE_GATE.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_DOOR_ITEM.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_TRAPDOOR_ITEM.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_BUTTON.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_PRESSURE_PLATE.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_CHEST_ITEM.get());
                output.accept(ModItems.ABYSSAL_SPORE_CYPRESS_BARREL.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_LOG.get());
                output.accept(ModItems.STRIPPED_STARLIGHT_AETHER_BIRCH_LOG.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_WOOD.get());
                output.accept(ModItems.STRIPPED_STARLIGHT_AETHER_BIRCH_WOOD.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_PLANKS.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_LEAVES.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_SAPLING.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_STAIRS.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_SLAB.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_VERTICAL_SLAB.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_FENCE.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_FENCE_GATE.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_DOOR_ITEM.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_TRAPDOOR_ITEM.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_BUTTON.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_PRESSURE_PLATE.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_CHEST_ITEM.get());
                output.accept(ModItems.STARLIGHT_AETHER_BIRCH_BARREL.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_LOG.get());
                output.accept(ModItems.STRIPPED_BLOOD_ROOT_IRON_OAK_LOG.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_WOOD.get());
                output.accept(ModItems.STRIPPED_BLOOD_ROOT_IRON_OAK_WOOD.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_PLANKS.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_LEAVES.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_SAPLING.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_STAIRS.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_SLAB.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_VERTICAL_SLAB.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_FENCE.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_FENCE_GATE.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_DOOR_ITEM.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_TRAPDOOR_ITEM.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_BUTTON.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_PRESSURE_PLATE.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_CHEST_ITEM.get());
                output.accept(ModItems.BLOOD_ROOT_IRON_OAK_BARREL.get());




                // Dynamic Spectral Dye Category
                for (var dyeSupplier : ModItems.SPECTRAL_DYES.values()) {
                    output.accept(dyeSupplier.get());
                }

                // Indigenous Fauna Spawn Eggs
                output.accept(ModItems.GROT_SPAWN_EGG.get());
                output.accept(ModItems.VEIL_FOX_SPAWN_EGG.get());
                output.accept(ModItems.ASHEN_STALKER_SPAWN_EGG.get());
                output.accept(ModItems.SPORE_DRIFTER_SPAWN_EGG.get());
                output.accept(ModItems.RIME_BACK_OVIS_SPAWN_EGG.get());
                output.accept(ModItems.OVERGROWTH_OVIS_SPAWN_EGG.get());
                output.accept(ModItems.ROTTING_OVIS_SPAWN_EGG.get());
                output.accept(ModItems.BLIGHTED_GROUNDSKEEPER_SPAWN_EGG.get());
                output.accept(ModItems.RIME_SHEPHERD_SPAWN_EGG.get());
                output.accept(ModItems.BLOOM_CRAWLER_SPAWN_EGG.get());
                output.accept(ModItems.GLACIAL_FROST_CORE_SPAWN_EGG.get());
                output.accept(ModItems.FROST_TUSK_MAMMOT_SPAWN_EGG.get());
                output.accept(ModItems.AURORA_JELLY_SPAWN_EGG.get());
                output.accept(ModItems.CRYO_STALKER_SPAWN_EGG.get());
                output.accept(ModItems.VAPOR_BELLOWS_CRAB_SPAWN_EGG.get());
                output.accept(ModItems.PATINA_OVIS_SPAWN_EGG.get());
                output.accept(ModItems.CRYO_STATIC_HEDGEHOG_SPAWN_EGG.get());

                // Biome 1: Blue-Glacier Shelf & Runic Spire Natural Blocks & Drops
                output.accept(ModItems.AEGIS_CRYSTAL_BLOCK_ITEM.get());
                output.accept(ModItems.AEGIS_CRYSTAL_BUD_ITEM.get());
                output.accept(ModItems.AEGIS_CRYSTAL_CLUSTER_ITEM.get());
                output.accept(ModItems.AEGIS_CRYSTAL_SHARD.get());
                output.accept(ModItems.RUNIC_BLUE_ICE_ITEM.get());
                output.accept(ModItems.RUNED_BASALT_PILLAR_ITEM.get());
                output.accept(ModItems.GLACIAL_HEART_ROOT_ITEM.get());
                output.accept(ModItems.SHIELDING_BRAMBLE_ITEM.get());
                output.accept(ModItems.SHIELDING_THORN_FIBER.get());
                output.accept(ModItems.RIMEBLOOM_PETAL.get());
                output.accept(ModItems.RIMEBLOOM_DYE.get());
                output.accept(ModItems.FROST_CORE_SHARD.get());
                output.accept(ModItems.INSULATED_GLACIAL_WOOL.get());
                output.accept(ModItems.RAW_MAMMOT_MEAT.get());
                output.accept(ModItems.COOKED_MAMMOT_MEAT.get());
                output.accept(ModItems.GLACIAL_FOCUS_LENS.get());

                // Biome 2: Auroral Skerries & Auroral Wellspring Blocks & Items
                output.accept(ModItems.GLIMMER_ICE_ITEM.get());
                output.accept(ModItems.COARSE_GRAVEL_ITEM.get());
                output.accept(ModItems.AURORAL_FEATHER_MOSS_ITEM.get());
                output.accept(ModItems.MIST_VEIL_FERN_ITEM.get());
                output.accept(ModItems.AURORAL_LANTERN_ITEM.get());
                output.accept(ModItems.THERMAL_HEAT_LAMP_ITEM.get());
                output.accept(ModItems.GLOW_GEL_PATHING_ITEM.get());
                output.accept(ModItems.STATIC_REDSTONE_COUPLER_ITEM.get());
                output.accept(ModItems.AURORAL_LENS_BLOCK_ITEM.get());
                output.accept(ModItems.AURORA_DUST.get());
                output.accept(ModItems.GLOWING_AURORAL_FIBER.get());
                output.accept(ModItems.MIST_VEIL_FROND.get());
                output.accept(ModItems.WARM_AURORA_PETAL.get());
                output.accept(ModItems.CAMOUFLAGE_CLOAK.get());
                output.accept(ModItems.AURORAL_GELATIN.get());
                output.accept(ModItems.CHARGED_GLOW_TENTACLE.get());
                output.accept(ModItems.AURORAL_WAND.get());
                output.accept(ModItems.VAPOR_CONDENSATE_CRYSTALS.get());

                // Biome 3: Frost-Bite Floes Blocks & Items
                output.accept(ModItems.ROTTEN_ICE_ITEM.get());
                output.accept(ModItems.BLIGHTED_PACKED_ICE_ITEM.get());
                output.accept(ModItems.NECROTIC_SLIME_PATCH_ITEM.get());
                output.accept(ModItems.NECROTIC_SLIME_BLOCK_ITEM.get());
                output.accept(ModItems.FROZEN_SPRUCE_BRANCH_ITEM.get());
                output.accept(ModItems.CURED_FROST_HIDE_BLOCK_ITEM.get());
                output.accept(ModItems.ROT_POWDER.get());
                output.accept(ModItems.NECROTIC_SLIME.get());
                output.accept(ModItems.NECROTIC_SLIME_BUCKET.get());
                output.accept(ModItems.SEA_SALT_CRYSTALS.get());
                output.accept(ModItems.CRYO_CRYSTALLINE_FANG.get());
                output.accept(ModItems.FROST_VEINED_HIDE.get());
                output.accept(ModItems.CURED_FROST_VEINED_HIDE.get());
                output.accept(ModItems.FROST_BITE_DAGGER.get());
                output.accept(ModItems.CRYO_INSULATED_HELMET.get());
                output.accept(ModItems.CRYO_INSULATED_CHESTPLATE.get());
                output.accept(ModItems.CRYO_INSULATED_LEGGINGS.get());
                output.accept(ModItems.CRYO_INSULATED_BOOTS.get());

                // Biome 4: Crystalline Pack-Ice & Aegis Shielding Monolith Blocks & Items
                output.accept(ModItems.AEGIS_QUARTZ_BLOCK_ITEM.get());
                output.accept(ModItems.AEGIS_QUARTZ_CLUSTER_ITEM.get());
                output.accept(ModItems.BISMUTH_ORE_ITEM.get());
                output.accept(ModItems.BISMUTH_BLOCK_ITEM.get());
                output.accept(ModItems.AEGIS_PLATED_STONE_ITEM.get());
                output.accept(ModItems.BISMUTH_KEY_PEDESTAL_ITEM.get());
                output.accept(ModItems.AEGIS_QUARTZ.get());
                output.accept(ModItems.RAW_BISMUTH.get());
                output.accept(ModItems.BISMUTH_INGOT.get());
                output.accept(ModItems.AEGIS_WARDING_EMBLEM.get());
                output.accept(ModItems.AEGIS_SHIELDING_CHARM.get());

                // Biome 5: Silent Fjord Blocks & Items
                output.accept(ModItems.BASALT_COLUMN_ITEM.get());
                output.accept(ModItems.CHISELED_ECLIPSE_BASALT_ITEM.get());
                output.accept(ModItems.BLUE_FROZEN_MOSS_ITEM.get());
                output.accept(ModItems.BLUE_FROZEN_MOSS_CARPET_ITEM.get());
                output.accept(ModItems.SHADOWED_ECLIPSE_MOSS_ITEM.get());
                output.accept(ModItems.FROZEN_MOSS_CLUMP.get());
                output.accept(ModItems.CRYO_GRENADE.get());
                output.accept(ModItems.SILENT_STRIDERS.get());
                output.accept(ModItems.BASALT_PICKAXE.get());

                // Biome 6: Steaming Skerries & Vaporous Grotto Blocks & Items
                output.accept(ModItems.STEAMING_ICE_ITEM.get());
                output.accept(ModItems.STEAMING_SPRING_STONE_ITEM.get());
                output.accept(ModItems.VAPOR_WEAVER_LICHEN_ITEM.get());
                output.accept(ModItems.STEAM_VENT_ITEM.get());
                output.accept(ModItems.VAPOR_LIFT_MAT_ITEM.get());
                output.accept(ModItems.VAPOR_CONDENSER_ITEM.get());
                output.accept(ModItems.VAPOR_CONDENSER_SPORE.get());
                output.accept(ModItems.VAPOR_SHROUD_CLOAK.get());
                output.accept(ModItems.POROUS_BASALT_SHELL.get());

                // Biome 7: Static Ice-Plains Blocks & Items
                output.accept(ModItems.FULGURITE_ICE_ITEM.get());
                output.accept(ModItems.FULGURITE_PINE_LOG_ITEM.get());
                output.accept(ModItems.FULGURITE_PINE_LEAVES_ITEM.get());
                output.accept(ModItems.STATIC_CONDUCTIVE_MAT_ITEM.get());
                output.accept(ModItems.BIOMASS_CAPACITOR_ITEM.get());
                output.accept(ModItems.STATIC_FROST_POWDER.get());
                output.accept(ModItems.CHARGED_STATIC_NEEDLE.get());
                output.accept(ModItems.STATIC_QUILL.get());
                output.accept(ModItems.GROUNDING_COIL.get());

                // Biome 8: Barrow-Mound Tundra Blocks, Items & Fauna Eggs
                output.accept(ModItems.NECROTIC_SOIL_ITEM.get());
                output.accept(ModItems.BARROW_STONE_BRICKS_ITEM.get());
                output.accept(ModItems.CRACKED_BARROW_BRICKS_ITEM.get());
                output.accept(ModItems.MOSSY_BARROW_BRICKS_ITEM.get());
                output.accept(ModItems.GRAVE_MOSS_ITEM.get());
                output.accept(ModItems.CRYPT_GRAVE_ROOT_ITEM.get());
                output.accept(ModItems.RIME_CAP_MUSHROOM_ITEM.get());
                output.accept(ModItems.RUNED_BRAZIER_ITEM.get());
                output.accept(ModItems.CRYPT_SIPHON_LANTERN_ITEM.get());
                output.accept(ModItems.BARROW_SENTINEL_TOTEM_ITEM.get());
                output.accept(ModItems.RIME_CAP_SPORES.get());
                output.accept(ModItems.CRYPT_GRAVE_FIBERS.get());
                output.accept(ModItems.BLEACHED_BONE_MEAL.get());
                output.accept(ModItems.GRAVE_GLOW_FEATHER.get());
                output.accept(ModItems.BARROW_SKULL_PLATE.get());
                output.accept(ModItems.BARROW_SLATE_GREAVES.get());
                output.accept(ModItems.BARROW_HOUND_SPAWN_EGG.get());
                output.accept(ModItems.BARROW_CRYPT_GLOW_OWL_SPAWN_EGG.get());

                // Biome 9: Null-Fringe Bay Blocks, Items & Fauna Eggs
                output.accept(ModItems.VOID_SAND_ITEM.get());
                output.accept(ModItems.VOID_SAND_TURF_ITEM.get());
                output.accept(ModItems.VOID_STONE_ITEM.get());
                output.accept(ModItems.OBSIDIAN_BRICKS_ITEM.get());
                output.accept(ModItems.VOID_CRYSTAL_BLOCK_ITEM.get());
                output.accept(ModItems.VOID_CRYSTAL_BUD_ITEM.get());
                output.accept(ModItems.VOID_CRYSTAL_CLUSTER_ITEM.get());
                output.accept(ModItems.NULL_FRINGE_TUSSOCK_ITEM.get());
                output.accept(ModItems.SPATIAL_PHASE_ANCHOR_ITEM.get());
                output.accept(ModItems.VOID_CRYSTAL_SHARD.get());
                output.accept(ModItems.VOID_FIBER.get());
                output.accept(ModItems.VOID_WEAVE_FABRIC.get());
                output.accept(ModItems.SERPENT_VOID_SCALE.get());
                output.accept(ModItems.PHASE_RECALL_STONE.get());
                output.accept(ModItems.LEVIATHAN_RIFT_BELT.get());
                output.accept(ModItems.NULL_WEAVE_MANTLE.get());
                output.accept(ModItems.VOID_SEA_SERPENT_SPAWN_EGG.get());
                output.accept(ModItems.VOID_RIFT_SHADE_SPAWN_EGG.get());

                // Biome 10: Sun-Glazed Sanctuary Blocks, Items & Fauna Eggs
                output.accept(ModItems.RADIANT_SNOW_BLOCK_ITEM.get());
                output.accept(ModItems.RADIANT_GLAZE_ICE_ITEM.get());
                output.accept(ModItems.GLAZED_AMBER_LEAVES_ITEM.get());
                output.accept(ModItems.GOLDEN_LICHEN_ITEM.get());
                output.accept(ModItems.VITAE_SPRING_STONE_ITEM.get());
                output.accept(ModItems.QILIN_LIGHT_REFRACTOR_ITEM.get());
                output.accept(ModItems.SUN_GLAZED_LANTERN_ITEM.get());
                output.accept(ModItems.RADIANT_SNOWBALL.get());
                output.accept(ModItems.JADE_QILIN_SCALE.get());
                output.accept(ModItems.LIQUID_VITAE_RESIN.get());
                output.accept(ModItems.VITAE_FERTILIZER.get());
                output.accept(ModItems.QILIN_PRISM_CIRCLET.get());
                output.accept(ModItems.SUN_GLAZED_TALISMAN.get());
                output.accept(ModItems.WEEPING_AMBER_TEAR.get());
                output.accept(ModItems.LUMINOTH_DUST.get());
                output.accept(ModItems.AURORAFOWL_FEATHER.get());
                output.accept(ModItems.RAW_AURORAFOWL.get());
                output.accept(ModItems.COOKED_AURORAFOWL.get());
                output.accept(ModItems.CRYSTALLINE_QILIN_SPAWN_EGG.get());
                output.accept(ModItems.AMBER_WEEPING_STAG_SPAWN_EGG.get());
                output.accept(ModItems.AURORAFOWL_SPAWN_EGG.get());
                output.accept(ModItems.LUMINOTH_SPAWN_EGG.get());

                // Biome 11: Storm-Swept Icebergs Blocks, Items & Fauna Eggs
                output.accept(ModItems.FULGURITE_BLOCK_ITEM.get());
                output.accept(ModItems.ZEPHYR_ICE_ITEM.get());
                output.accept(ModItems.ZEPHYR_GLASS_GRASS_ITEM.get());
                output.accept(ModItems.ZEPHYR_UPDRAFT_GRATE_ITEM.get());
                output.accept(ModItems.SIMURGH_WIND_TURBINE_ITEM.get());
                output.accept(ModItems.ZEPHYR_GLASS_FIBER.get());
                output.accept(ModItems.STORM_KITE_MEMBRANE.get());
                output.accept(ModItems.HYDRA_GLACIAL_HORN.get());
                output.accept(ModItems.STORM_KITE_GLIDER.get());
                output.accept(ModItems.CRYO_TEMPEST_HORN.get());
                output.accept(ModItems.TEMPEST_BOTTLE.get());
                output.accept(ModItems.STORM_KITE_SPAWN_EGG.get());
                output.accept(ModItems.GLACIAL_HYDRA_SPAWN_EGG.get());

                // Biome 12: Spore-Glazed Pack Blocks, Items & Fauna Eggs
                output.accept(ModItems.FROZEN_SPORE_MOSS_ITEM.get());
                output.accept(ModItems.FROZEN_SPORE_MOSS_CARPET_ITEM.get());
                output.accept(ModItems.SPORE_GLAZED_ICE_ITEM.get());
                output.accept(ModItems.SPORE_WOOD_LOG_ITEM.get());
                output.accept(ModItems.SPORE_WOOD_ITEM.get());
                output.accept(ModItems.SPORE_WOOD_PLANKS_ITEM.get());
                output.accept(ModItems.SPORE_WOOD_STAIRS_ITEM.get());
                output.accept(ModItems.SPORE_WOOD_SLAB_ITEM.get());
                output.accept(ModItems.SPORE_WOOD_FENCE_ITEM.get());
                output.accept(ModItems.FROZEN_SPORE_LEAVES_ITEM.get());
                output.accept(ModItems.GLAZE_CAP_MUSHROOM_BLOCK_ITEM.get());
                output.accept(ModItems.SPORE_BELLOWS_ITEM.get());
                output.accept(ModItems.CRYO_SPORE_CENSER_ITEM.get());
                output.accept(ModItems.MYCELIAL_SPORE_CAP.get());
                output.accept(ModItems.SPORE_FILTER_MASK.get());
                output.accept(ModItems.CRYO_SPORE_POULTICE.get());
                output.accept(ModItems.GLAZED_SPORE_BOMB.get());
                output.accept(ModItems.MYCELIAL_SPORE_WEAVER_SPAWN_EGG.get());

                // Biome 13: Mirage Glacier Blocks, Items & Fauna Eggs
                output.accept(ModItems.GLASS_SAND_ITEM.get());
                output.accept(ModItems.GLASS_SANDSTONE_ITEM.get());
                output.accept(ModItems.GLASS_SANDSTONE_STAIRS_ITEM.get());
                output.accept(ModItems.GLASS_SANDSTONE_SLAB_ITEM.get());
                output.accept(ModItems.MIRAGE_ICE_ITEM.get());
                output.accept(ModItems.MIRAGE_PRISM_LANTERN_ITEM.get());
                output.accept(ModItems.SILICA_GLASS_PLATE.get());
                output.accept(ModItems.MIRAGE_VEIL_GOGGLES.get());
                output.accept(ModItems.MIRAGE_DECOY_PRISM.get());
                output.accept(ModItems.SHIMMERING_FOCUS.get());
                output.accept(ModItems.SILICA_GLASS_SCARAB_SPAWN_EGG.get());

                // Biome 14: Oasis Floes Blocks, Items & Fauna Eggs
                output.accept(ModItems.FROST_WILLOW_LEAVES_ITEM.get());
                output.accept(ModItems.FROST_WILLOW_VINES_ITEM.get());
                output.accept(ModItems.AMBER_RESIN_BLOCK_ITEM.get());
                output.accept(ModItems.AMBER_TORCH_ITEM.get());
                output.accept(ModItems.OASIS_DEW_BASIN_ITEM.get());
                output.accept(ModItems.AMBER_NECTAR_BOTTLE.get());
                output.accept(ModItems.AMBER_ADHESIVE.get());
                output.accept(ModItems.WATERPROOF_SALAMANDER_SKIN.get());
                output.accept(ModItems.SALAMANDER_WADER_HOOD.get());
                output.accept(ModItems.MUD_LURKER_SALAMANDER_SPAWN_EGG.get());

                // Biome 15: Dust-Crusted Bergs Blocks & Items
                output.accept(ModItems.DUST_CRUSTED_ICE_ITEM.get());
                output.accept(ModItems.GREY_SAND_ITEM.get());
                output.accept(ModItems.WIND_BLOWN_DUST_SCRUB_ITEM.get());
                output.accept(ModItems.TOUGH_FIBER_ROPE_ITEM.get());
                output.accept(ModItems.WIND_BAFFLE_LANTERN_ITEM.get());
                output.accept(ModItems.DRY_FIBERS.get());
                output.accept(ModItems.DUST_CORE_SHARD.get());
                output.accept(ModItems.COPPER_SILT_SIEVE.get());
                output.accept(ModItems.DUST_DEVIL_AMPOULE.get());
                output.accept(ModItems.DUST_CORE_GOLEM_SPAWN_EGG.get());

                // Biome 16: Blood-Ice Shallows Blocks, Items & Fauna Eggs
                output.accept(ModItems.SANGUINE_ICE_ITEM.get());
                output.accept(ModItems.RED_CLAY_SAND_ITEM.get());
                output.accept(ModItems.SANGUINE_CLAY_BRICKS_ITEM.get());
                output.accept(ModItems.SANGUINE_CLAY_BRICK_STAIRS_ITEM.get());
                output.accept(ModItems.SANGUINE_CLAY_BRICK_SLAB_ITEM.get());
                output.accept(ModItems.RED_ALGAE_ITEM.get());
                output.accept(ModItems.CRIMSON_TIDE_LANTERN_ITEM.get());
                output.accept(ModItems.SANGUINE_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.SANGUINE_ICE_LANCET.get());
                output.accept(ModItems.SANGUINE_HEART_GEL.get());
                output.accept(ModItems.SANGUINE_SEA_ANGEL_SPAWN_EGG.get());

                // Biome 17: Astral Skerries Blocks, Items, Star-Fish & Fauna Eggs
                output.accept(ModItems.STARLIGHT_ICE_ITEM.get());
                output.accept(ModItems.STARDUST_CRYSTAL_BLOCK_ITEM.get());
                output.accept(ModItems.STARDUST_CRYSTAL_CLUSTER_ITEM.get());
                output.accept(ModItems.RIME_STAR_TUSSOCK_ITEM.get());
                output.accept(ModItems.CELESTIAL_ORRERY_LANTERN_ITEM.get());
                output.accept(ModItems.STARDUST_FRAGMENT.get());
                output.accept(ModItems.STARLIGHT_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.STARLIGHT_TUNING_CHISEL.get());
                output.accept(ModItems.ASTRAL_NAUTILUS_NACRE.get());
                output.accept(ModItems.ASTRAL_NAUTILUS_ARMOR.get());
                output.accept(ModItems.NEBULA_DARTER.get());
                output.accept(ModItems.COOKED_NEBULA_DARTER.get());
                output.accept(ModItems.STARWING_FLYING_FISH.get());
                output.accept(ModItems.COOKED_STARWING_FLYING_FISH.get());
                output.accept(ModItems.STARFALL_RAY.get());
                output.accept(ModItems.COOKED_STARFALL_RAY.get());
                output.accept(ModItems.COMET_RIBBONFISH.get());
                output.accept(ModItems.COOKED_COMET_RIBBONFISH.get());
                output.accept(ModItems.ZENITH_MOONFISH.get());
                output.accept(ModItems.COOKED_ZENITH_MOONFISH.get());
                output.accept(ModItems.SUPERNOVA_PUFFER.get());
                output.accept(ModItems.ASTRAL_LANTERNFISH.get());
                output.accept(ModItems.STARLIGHT_NAUTILUS_SPAWN_EGG.get());

                // Biome 18: Aura-Glazed Peak Blocks, Mountaineer Gear & Fauna Eggs
                output.accept(ModItems.CLOUD_BANK_BLOCK_ITEM.get());
                output.accept(ModItems.AURA_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.AURA_GLAZED_PINION.get());
                output.accept(ModItems.ZEPHYR_ALPENSTOCK.get());
                output.accept(ModItems.CLOUD_STEP_CRAMPONS.get());
                output.accept(ModItems.CLOUD_PLUME_JACKALOPE_SPAWN_EGG.get());

                // Biome 19: Silver-Pine Taiga Blocks, Boreal Gear & Fauna Egg
                output.accept(ModItems.SILVER_NEEDLE_CARPET_ITEM.get());
                output.accept(ModItems.SILVER_PINE_LANTERN_ITEM.get());
                output.accept(ModItems.SILVER_WINTERGREEN_ITEM.get());
                output.accept(ModItems.SILVER_NEEDLES.get());
                output.accept(ModItems.THICK_TUNDRA_FUR.get());
                output.accept(ModItems.BOREAL_TIMBER_HATCHET.get());
                output.accept(ModItems.BOREAL_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.ARCTIC_LYNX_SPAWN_EGG.get());

                // Biome 20: Cragged Scree Blocks, Prospector Gear & Aegis Tortoise Egg
                output.accept(ModItems.LOOSE_SCREE_SLAB_ITEM.get());
                output.accept(ModItems.QUARTZ_RUBBLE_ITEM.get());
                output.accept(ModItems.AEGIS_SCREE_LANTERN_ITEM.get());
                output.accept(ModItems.QUARTZ_SAXIFRAGE_ITEM.get());
                output.accept(ModItems.RUNIC_AEGIS_SHELL_SHARD.get());
                output.accept(ModItems.RUNIC_SCREE_MATTOCK.get());
                output.accept(ModItems.BASTION_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.AEGIS_TORTOISE_SPAWN_EGG.get());

                // Biome 21: Shaded Ridge Void Quartz, Flora, Climber Gear & Eclipse Crag-Ibex Egg
                output.accept(ModItems.VOID_QUARTZ_BLOCK_ITEM.get());
                output.accept(ModItems.BUDDING_VOID_QUARTZ_ITEM.get());
                output.accept(ModItems.SMALL_VOID_QUARTZ_BUD_ITEM.get());
                output.accept(ModItems.MEDIUM_VOID_QUARTZ_BUD_ITEM.get());
                output.accept(ModItems.LARGE_VOID_QUARTZ_BUD_ITEM.get());
                output.accept(ModItems.VOID_QUARTZ_CLUSTER_ITEM.get());
                output.accept(ModItems.ECLIPSE_RIDGE_LANTERN_ITEM.get());
                output.accept(ModItems.PENUMBRA_BELLWORT_ITEM.get());
                output.accept(ModItems.ECLIPSE_IBEX_HORN.get());
                output.accept(ModItems.ECLIPSE_CLIMBERS_PICK.get());
                output.accept(ModItems.PENUMBRA_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.ECLIPSE_IBEX_SPAWN_EGG.get());

                // Biome 22: Vaporous Alpine Hot-Spring Blocks, 3-Tier Bellows, Tonic & Vapor-Mist Wolf Egg
                output.accept(ModItems.GEYSER_SINTER_ITEM.get());
                output.accept(ModItems.GEYSER_SPOUT_ITEM.get());
                output.accept(ModItems.ALPINE_VAPOR_LANTERN_ITEM.get());
                output.accept(ModItems.ALPINE_MIST_BELL_ITEM.get());
                output.accept(ModItems.VAPOR_MIST_PELT.get());
                output.accept(ModItems.VAPOR_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.ARCANITE_GEYSER_BELLOWS.get());
                output.accept(ModItems.RESONITE_GEYSER_BELLOWS.get());
                output.accept(ModItems.VISCANITE_GEYSER_BELLOWS.get());
                output.accept(ModItems.VAPOR_MIST_WOLF_SPAWN_EGG.get());

                // Biome 23: Boreal Heath Peat, Heather, Lantern, Mire-Ward Tonic & Boreal Mire-Badger Egg
                output.accept(ModItems.ROTTEN_PEAT_ITEM.get());
                output.accept(ModItems.BOREAL_HEATHER_ITEM.get());
                output.accept(ModItems.PEAT_WARD_LANTERN_ITEM.get());
                output.accept(ModItems.MIRE_WARD_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.BOREAL_MIRE_BADGER_SPAWN_EGG.get());

                // Biome 25: Frost-Tomb Barrow Ancient Weathered Tomb Blocks
                output.accept(ModItems.FROST_BARROW_PILLAR_ITEM.get());
                output.accept(ModItems.CHISELED_FROST_BARROW_STONE_ITEM.get());
                output.accept(ModItems.FROST_BREATH_TRAP_ITEM.get());
                output.accept(ModItems.BARROW_BURIAL_URN_ITEM.get());

                // Biome 26: Void-Cracked Alpine Chasm Blocks, Flora, Rift-Step Gear & Void-Root Maw-Lizard Egg
                output.accept(ModItems.VOID_STONE_PILLAR_ITEM.get());
                output.accept(ModItems.CHISELED_VOID_STONE_ITEM.get());
                output.accept(ModItems.VOID_GRAVITY_TRAP_ITEM.get());
                output.accept(ModItems.FISSURED_VOID_ROCK_ITEM.get());
                output.accept(ModItems.VOID_WEAVER_VINE_ITEM.get());
                output.accept(ModItems.NULL_FIELD_BRAMBLE_ITEM.get());
                output.accept(ModItems.VOID_ROOT_CORD.get());
                output.accept(ModItems.VOID_WARPED_WINGS.get());
                output.accept(ModItems.RIFT_BOOTS.get());
                output.accept(ModItems.NULL_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.VOID_ROOT_MAW_LIZARD_SPAWN_EGG.get());

                // Biome 27: Luminous Crags Calcite, Gold-Veined Aegis Crystals, Kintsugi Sapphire Gear & Sanctuary Relics
                output.accept(ModItems.AUREATE_CALCITE_ITEM.get());
                output.accept(ModItems.AUREATE_CALCITE_SLAB_ITEM.get());
                output.accept(ModItems.GOLD_VEINED_AEGIS_CRYSTAL_ITEM.get());
                output.accept(ModItems.GOLD_VEINED_AEGIS_CLUSTER_ITEM.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_ORE_ITEM.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_BLOCK_ITEM.get());
                output.accept(ModItems.LUMINOUS_CRAG_LANTERN_ITEM.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE.get());
                output.accept(ModItems.GILDED_AEGIS_PLATE.get());
                output.accept(ModItems.HEART_ROOT_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_SWORD.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_PICKAXE.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_AXE.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_SHOVEL.get());
                output.accept(ModItems.KINTSUGI_SAPPHIRE_HOE.get());
                output.accept(ModItems.SUN_WARDED_BUCKLER.get());

                // Biome 28: Storm-Swept Ridges Fulgurite Blocks, Gyro-Arc Lantern, Tempest-Ward Draught & Storm Gear
                output.accept(ModItems.WIND_SHEARED_FULGURITE_ITEM.get());
                output.accept(ModItems.CHARGED_FULGURITE_ITEM.get());
                output.accept(ModItems.STORM_RIDGE_LANTERN_ITEM.get());
                output.accept(ModItems.FULGURITE_BRAMBLE_ITEM.get());
                output.accept(ModItems.FULGURITE_SHARD.get());
                output.accept(ModItems.TEMPEST_WARD_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.GALE_ANCHOR_CRAMPONS.get());
                output.accept(ModItems.FULGURITE_STORM_MACE.get());

                // Biome 29: Spore-Wood Alpine Blocks, Polypore-Baffle Lantern, Spore Pods & Taiga-Spore Gear
                output.accept(ModItems.MYCELIAL_TAIGA_LOAM_ITEM.get());
                output.accept(ModItems.GOLDEN_SPORE_POLYPORE_ITEM.get());
                output.accept(ModItems.GOLDEN_SPORE_POLYPORE_SLAB_ITEM.get());
                output.accept(ModItems.SPORE_WARDEN_LANTERN_ITEM.get());
                output.accept(ModItems.YELLOW_SPORE_POD_ITEM.get());
                output.accept(ModItems.GOLDEN_PINE_BEARD_ITEM.get());
                output.accept(ModItems.GOLDEN_SPORE_SAC.get());
                output.accept(ModItems.SPORE_PINE_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.SPORE_STALKER_MOCCASINS.get());
                output.accept(ModItems.MYCELIAL_SPORE_CROOK.get());

                // Biome 30: Mirage Peaks Blocks, Flora, Draught, Boots & Disposable Sun-Spears (0 Aegis, 0 Sedge)
                output.accept(ModItems.VITREOUS_STONE_ITEM.get());
                output.accept(ModItems.MIRAGE_STRATA_STONE_ITEM.get());
                output.accept(ModItems.MIRAGE_STRATA_SLAB_ITEM.get());
                output.accept(ModItems.SHIMMERING_MIRAGE_BLOSSOM_ITEM.get());
                output.accept(ModItems.VITREOUS_GLASS_SHARD.get());
                output.accept(ModItems.MIRAGE_POLLEN.get());
                output.accept(ModItems.MIRAGE_CLARITY_AMPOULE.get());
                output.accept(ModItems.MIRAGE_STEP_BOOTS.get());
                output.accept(ModItems.REFRACTIVE_SUN_SPEAR.get());

                // Biome 31: Amber Pine-Vale Blocks, Flora, Draught, Boots & Disposable Sticky Pitch Bolas (Pure Oasis + Taiga)
                output.accept(ModItems.RESINOUS_PINE_DUFF_ITEM.get());
                output.accept(ModItems.SEEPING_PINE_PITCH_ITEM.get());
                output.accept(ModItems.AMBER_SUNDEW_ITEM.get());
                output.accept(ModItems.FOSSILIZED_AMBER_INCLUSION.get());
                output.accept(ModItems.PINE_ROSIN_BEAD.get());
                output.accept(ModItems.AMBER_VALE_DRAUGHT_AMPOULE.get());
                output.accept(ModItems.RESIN_TREAD_BOOTS.get());
                output.accept(ModItems.STICKY_PITCH_BOLA.get());

                // Biome 32: Dust-Scoured Alpine Blocks, Shards & Disposable Scouring Grit-Pots (Pure Dust + Aegis)
                output.accept(ModItems.WIND_SCOURED_LOESS_ITEM.get());
                output.accept(ModItems.ABRASIVE_GRIT_DRIFT_ITEM.get());
                output.accept(ModItems.SCOURED_GRIT_SHARD.get());
                output.accept(ModItems.SCOURING_GRIT_POT.get());

                // Biome 33: Blood-Stone Ridges Blocks, Shared Sanguine Flora, Shards & Hematite Ridge-Spikes (Pure Blood + Aegis)
                output.accept(ModItems.SANGUINE_STONE_ITEM.get());
                output.accept(ModItems.CRIMSON_RIDGE_MOSS_ITEM.get());
                output.accept(ModItems.TALL_SANGUINE_LILY_ITEM.get());
                output.accept(ModItems.SANGUINE_CHALICE_BLOOM_ITEM.get());
                output.accept(ModItems.CRIMSON_VEIN_FERN_ITEM.get());
                output.accept(ModItems.SANGUINE_CLIFF_TENDRIL_ITEM.get());
                output.accept(ModItems.HEMATITE_SPURGE_ITEM.get());
                output.accept(ModItems.SANGUINE_HEMATITE_SHARD.get());
                output.accept(ModItems.HEMATITE_RIDGE_SPIKE.get());

                // Biome 34: Astral Valleys Blocks, Shared Astral/Taiga Flora, Boots & Stardust Flare-Darts (Pure Astral + Taiga)
                output.accept(ModItems.STAR_SPARKLE_GRASS_BLOCK_ITEM.get());
                output.accept(ModItems.STARLIT_TAIGA_LOAM_ITEM.get());
                output.accept(ModItems.ASTRAL_LUPINE_ITEM.get());
                output.accept(ModItems.SILVER_STAR_FERN_ITEM.get());
                output.accept(ModItems.STAR_DEW_BEARD_MOSS_ITEM.get());
                output.accept(ModItems.STAR_STRIDER_BOOTS.get());
                output.accept(ModItems.STARDUST_FLARE_DART.get());

                // Biome 35: Aura Alpine Flora & Zephyr Gale-Disc (Pure Aura + Aegis)
                output.accept(ModItems.ALPINE_EDELWEISS_ITEM.get());
                output.accept(ModItems.AURA_WIND_BELL_ITEM.get());
                output.accept(ModItems.ZEPHYR_RIBBON_VINE_ITEM.get());
                output.accept(ModItems.ZEPHYR_GALE_DISC.get());

                // Biome 36: Cold Abyssal Chasm Terrain, Shared Abyss/Taiga Flora & Diving Gear (Pure Abyss + Taiga)
                output.accept(ModItems.ABYSSAL_CHASM_MOSS_ITEM.get());
                output.accept(ModItems.DEEP_SEA_SLATE_ITEM.get());
                output.accept(ModItems.ABYSSAL_LICHEN_ITEM.get());
                output.accept(ModItems.HADAL_BELL_ANEMONE_ITEM.get());
                output.accept(ModItems.ABYSS_RIME_TENDRIL_ITEM.get());
                output.accept(ModItems.ABYSSAL_BALLAST_BOOTS.get());
                output.accept(ModItems.HADAL_DEPTH_CHARGE.get());
                output.accept(ModItems.ABYSSAL_DRAUGHT_AMPOULE.get());

                // Biome 37: Mossy Meadow Blocks, Shared Temperate Flora & Meadow Vitality Ampoule (Pure Overgrowth + Vitae)
                output.accept(ModItems.VITAE_MOSS_ITEM.get());
                output.accept(ModItems.VITAE_MOSS_SLAB_ITEM.get());
                output.accept(ModItems.OVERGROWN_STONE_ITEM.get());
                output.accept(ModItems.OVERGROWN_STONE_SLAB_ITEM.get());
                output.accept(ModItems.OVERGROWN_CALCITE_ITEM.get());
                output.accept(ModItems.OVERGROWN_CALCITE_SLAB_ITEM.get());
                output.accept(ModItems.OVERGROWN_DIORITE_ITEM.get());
                output.accept(ModItems.OVERGROWN_DIORITE_SLAB_ITEM.get());
                output.accept(ModItems.OVERGROWN_GRANITE_ITEM.get());
                output.accept(ModItems.OVERGROWN_GRANITE_SLAB_ITEM.get());
                output.accept(ModItems.OVERGROWN_DEEPSLATE_ITEM.get());
                output.accept(ModItems.OVERGROWN_DEEPSLATE_SLAB_ITEM.get());
                for (ddraig.net.entropica.block.biome37.DeepMossType mossType : ddraig.net.entropica.block.biome37.DeepMossType.specialVariants()) {
                    output.accept(mossType.applyToStack(new ItemStack(ModItems.OVERGROWN_DEEPSLATE_ITEM.get()),
                            ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock.MOSS_TYPE));
                }
                output.accept(ModItems.SCRAPER.get());
                output.accept(ModItems.DEEP_MOSS_TEAL_SCRAP.get());
                output.accept(ModItems.DEEP_MOSS_YELLOW_SCRAP.get());
                output.accept(ModItems.DEEP_MOSS_RED_SCRAP.get());
                output.accept(ModItems.DEEP_MOSS_BLUE_SCRAP.get());
                output.accept(ModItems.DEEP_MOSS_PURPLE_SCRAP.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_ORANGE_SCRAP.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_LIME_SCRAP.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_BLUE_SCRAP.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_NEON_SCRAP.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_ARGON_SCRAP.get());
                output.accept(ModItems.DEEP_MOSS_TEAL_BLOCK_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_YELLOW_BLOCK_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_RED_BLOCK_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_BLUE_BLOCK_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_PURPLE_BLOCK_ITEM.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_ORANGE_BLOCK_ITEM.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_LIME_BLOCK_ITEM.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_BLUE_BLOCK_ITEM.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_NEON_BLOCK_ITEM.get());
                output.accept(ModItems.GLOWING_DEEP_MOSS_ARGON_BLOCK_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_MUSHROOM_STEM_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_MUSHROOM_HYPHAE_ITEM.get());
                output.accept(ModItems.DEEP_MOSS_MUSHROOM_PORE_BLOCK_ITEM.get());
                for (ddraig.net.entropica.block.biome37.DeepMossType mossType : ddraig.net.entropica.block.biome37.DeepMossType.values()) {
                    output.accept(mossType.applyToStack(new ItemStack(ModItems.DEEP_MOSS_MUSHROOM_CAP_BLOCK_ITEM.get()),
                            ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock.MOSS_TYPE));
                }
                for (ddraig.net.entropica.block.biome37.DeepMossType mossType : ddraig.net.entropica.block.biome37.DeepMossType.values()) {
                    output.accept(mossType.applyToStack(new ItemStack(ModItems.DEEP_MOSS_MUSHROOM_GILL_BLOCK_ITEM.get()),
                            ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock.MOSS_TYPE));
                }
                for (ddraig.net.entropica.block.biome37.DeepMossType mossType : ddraig.net.entropica.block.biome37.DeepMossType.values()) {
                    output.accept(mossType.applyToStack(new ItemStack(ModItems.DEEP_MOSS_MUSHROOM_ITEM.get()),
                            ddraig.net.entropica.block.biome37.OvergrownDeepslateBlock.MOSS_TYPE));
                }
                output.accept(ModItems.SUN_DEW_CLOVER_ITEM.get());
                output.accept(ModItems.MEADOW_BUTTER_BELL_ITEM.get());
                output.accept(ModItems.MOSS_CURTAIN_VINE_ITEM.get());
                output.accept(ModItems.MEADOW_VITALITY_AMPOULE.get());

                // Biome 38: Whispering Grove Blocks, Future-Reuse Lagoon Blocks, 2-Tall Reeds, 3D Hush-Chime & Ampoule (Pure Abyss + Overgrowth)
                output.accept(ModItems.WHISPERING_MOSS_ITEM.get());
                output.accept(ModItems.ABYSSAL_ROOT_STONE_ITEM.get());
                output.accept(ModItems.LAGOON_TURF_MOSS_ITEM.get());
                output.accept(ModItems.LAGOON_OVERGROWN_STONE_ITEM.get());
                output.accept(ModItems.LAGOON_OVERGROWN_STONE_SLAB_ITEM.get());
                output.accept(ModItems.WHISPER_REED_ITEM.get());
                output.accept(ModItems.HUSH_BELL_LILY_ITEM.get());
                output.accept(ModItems.CANOPY_WHISPER_TENDRIL_ITEM.get());
                output.accept(ModItems.ECHOING_HUSH_CHIME_ITEM.get());
                output.accept(ModItems.WHISPERING_HUSH_AMPOULE.get());

                // Biome 39: Static Steppe Blocks & Flora (Pure Lightning + Overgrowth, 0 Ampoule, 0 Tuning-Rod)
                output.accept(ModItems.STEPPE_TURF_STONE_ITEM.get());
                output.accept(ModItems.MAGNETIC_IRON_SAND_ITEM.get());
                output.accept(ModItems.SHATTERED_FULGURITE_ITEM.get());
                output.accept(ModItems.FULGURITE_GRAVEL_GLASS_ITEM.get());
                output.accept(ModItems.GALVANIC_FEATHER_GRASS_ITEM.get());
                output.accept(ModItems.SPARK_THISTLE_ITEM.get());
                output.accept(ModItems.LODESTONE_LICHEN_MAT_ITEM.get());

                // Biome 40: 4.40 Blighted Orchard Blocks & Flora
                output.accept(ModItems.BLIGHTED_BARK_MULCH_ITEM.get());
                output.accept(ModItems.BLIGHT_FUNGAL_CAP_BLOCK_ITEM.get());
                output.accept(ModItems.BLIGHT_BLOSSOM_BELL_ITEM.get());

                // Biome 41: 4.41 Barrow Heath Blocks, Flora, Boots, Ampoule & 3D Lych-Bell
                output.accept(ModItems.BARROW_HEATH_TURF_ITEM.get());
                output.accept(ModItems.CAIRN_BELL_HEATHER_ITEM.get());
                output.accept(ModItems.SEPULCHER_LYCH_BELL_ITEM.get());
                output.accept(ModItems.BARROW_TREAD_BOOTS.get());
                output.accept(ModItems.SEPULCHER_WARD_AMPOULE.get());

                // Biome 42: 4.42 Void-Touched Grasslands Clover-Turf, Flora, Crook, Pod, Ampoule & 3D Waystone
                output.accept(ModItems.NULL_CLOVER_TURF_ITEM.get());
                output.accept(ModItems.RIFT_PLUME_GRASS_ITEM.get());
                output.accept(ModItems.PHASE_SNAP_BELLFLOWER_ITEM.get());
                output.accept(ModItems.HORIZON_PHASE_WAYSTONE_ITEM.get());
                output.accept(ModItems.RIFT_SHEPHERDS_CROOK.get());
                output.accept(ModItems.POCKET_GLADE_POD.get());
                output.accept(ModItems.VOID_VERGE_AMPOULE.get());
                output.accept(ModItems.RED_VOID_SHADE_SPAWN_EGG.get());

                // Biome 43: 4.43 Radiant Fields Gilded Turf, 3D Flora, Pollen Ampoules, Thurible, 3D Vitae Core & Guardians
                output.accept(ModItems.GILDED_VITAE_TURF_ITEM.get());
                output.accept(ModItems.OVERGROWN_AUREATE_CALCITE_ITEM.get());
                output.accept(ModItems.OVERGROWN_AUREATE_CALCITE_SLAB_ITEM.get());
                output.accept(ModItems.GOLDEN_POLLEN_GRASS_ITEM.get());
                output.accept(ModItems.SUN_CHALICE_LILY_ITEM.get());
                output.accept(ModItems.VITAE_CORE_ITEM.get());
                output.accept(ModItems.GOLDEN_POLLEN_AMPOULE.get());
                output.accept(ModItems.SUN_FONT_THURIBLE.get());
                output.accept(ModItems.SOLAR_POLLEN_AMPOULE.get());
                output.accept(ModItems.HELIO_PRISM_SENTINEL_SPAWN_EGG.get());
                output.accept(ModItems.SUN_ROOT_WARDEN_SPAWN_EGG.get());

                // Biome 44: 4.44 Storm-Swept Plains Storm Capacitor, Wind-Runner Feather, Scute, Feather & Spawn Eggs
                output.accept(ModItems.STORM_CAPACITOR_ITEM.get());
                output.accept(ModItems.WIND_RUNNER_FEATHER.get());
                output.accept(ModItems.CHARGED_COPPER_SCUTE.get());
                output.accept(ModItems.ZEPHYR_FEATHER.get());
                output.accept(ModItems.STORM_CHARGED_DRAGONFLY_SPAWN_EGG.get());
                output.accept(ModItems.AURORA_WINGED_ZEPHYR_SPAWN_EGG.get());
                output.accept(ModItems.FUNGAL_MUD_PEAT.get());
                output.accept(ModItems.DENSE_PEAT_FIBER.get());
                output.accept(ModItems.FUNGAL_MUD_SOW_SPAWN_EGG.get());
                output.accept(ModItems.PEAT_COMPOST_BEAST_SPAWN_EGG.get());

                // Biome 46: 4.46 Shimmering Glade Flora, Mirage Sun-Catcher, Moss-Grown Prism Relic, Fauna Drops & Spawn Eggs
                output.accept(ModItems.SUN_DEW_PRISM_LILY_ITEM.get());
                output.accept(ModItems.MIRAGE_SUN_CATCHER_ITEM.get());
                output.accept(ModItems.MOSS_GROWN_RELIC.get());
                output.accept(ModItems.SOFT_MOSS_FEATHER.get());
                output.accept(ModItems.BARK_CHAMELEON_SCALE.get());
                output.accept(ModItems.SYLVAN_BOAR_HIDE.get());
                output.accept(ModItems.MOSSY_LOG_OWL_SPAWN_EGG.get());
                output.accept(ModItems.MOSSY_BARK_CHAMELEON_SPAWN_EGG.get());
                output.accept(ModItems.SYLVAN_BARK_BOAR_SPAWN_EGG.get());

                // Biome 47: 4.47 Amber Glade Flora, Amber Sap-Condenser, Moss-Wrapped Amber-Tear Charm, Fauna Drops & Spawn Eggs
                output.accept(ModItems.AMBER_TEAR_ORCHID_ITEM.get());
                output.accept(ModItems.AMBER_SAP_CONDENSER_ITEM.get());
                output.accept(ModItems.AMBER_TEAR_CHARM.get());
                output.accept(ModItems.SYLVAN_THORN_FUR.get());
                output.accept(ModItems.LICHEN_COATED_CLAW.get());
                output.accept(ModItems.SYLVAN_BRAMBLE_FOX_SPAWN_EGG.get());
                output.accept(ModItems.LICHEN_BACK_BADGER_SPAWN_EGG.get());

                // Biome 48: 4.48 Dust-Silt Heath — Dust-Woven Heath Talisman, Fused Silica Plate & Silica Scarab Spawn Egg
                output.accept(ModItems.DUST_WOVEN_TALISMAN.get());
                output.accept(ModItems.FUSED_SILICA_PLATE.get());
                output.accept(ModItems.SILICA_SCARAB_SPAWN_EGG.get());

                // Biome 49: 4.49 Crimson Orchard — Sinew-Blade Turf (+ Slab), Sanguine Sap-Press, Sanguine Heart-Root Talisman, Fauna Drops & Spawn Eggs
                output.accept(ModItems.SINEW_BLADE_TURF_ITEM.get());
                output.accept(ModItems.SINEW_BLADE_TURF_SLAB_ITEM.get());
                output.accept(ModItems.SANGUINE_SAP_PRESS_ITEM.get());
                output.accept(ModItems.SANGUINE_HEART_ROOT_TALISMAN.get());
                output.accept(ModItems.NIGHTHAUNT_FUR.get());
                output.accept(ModItems.IRONWOOD_HEART_CORE.get());
                output.accept(ModItems.NIGHTHAUNT_FELINE_SPAWN_EGG.get());
                output.accept(ModItems.MOSS_CORE_IRONROOT_GOLEM_SPAWN_EGG.get());

                // Biome 50: 4.50 Astral Grove — Liquid Starlight Bucket, Star-Moss Astrolabe Charm, Star-Dew Condenser, Drops & Spawn Egg
                output.accept(ModItems.LIQUID_STARLIGHT_BUCKET.get());
                output.accept(ModItems.STAR_MOSS_ASTROLABE_CHARM.get());
                output.accept(ModItems.STAR_DEW_CONDENSER_ITEM.get());
                output.accept(ModItems.MIRAGE_DUST.get());
                output.accept(ModItems.STARDUST_WHISKERS.get());
                output.accept(ModItems.ASTRAL_MIRAGE_STALKER_SPAWN_EGG.get());

                // Arid Spellcraft: Petrified Wood Blocks
                output.accept(ModItems.PETRIFIED_LOG_ITEM.get());
                output.accept(ModItems.PETRIFIED_WOOD_ITEM.get());

                // Fauna Bestiary Pass: Drops & Spawn Eggs
                output.accept(ModItems.HARD_SANDSTONE_SHARD.get());
                output.accept(ModItems.SANDSTONE_GOLEM_SPAWN_EGG.get());
                output.accept(ModItems.KELPIE_WATER_PELT.get());
                output.accept(ModItems.PEAT_MUD_KELPIE_SPAWN_EGG.get());
                output.accept(ModItems.SPHINX_SAND_STONE.get());
                output.accept(ModItems.SILT_SPHINX_SPAWN_EGG.get());
                output.accept(ModItems.SIMURGH_FEATHER.get());
                output.accept(ModItems.ZEPHYR_SIMURGH_SPAWN_EGG.get());
                output.accept(ModItems.SHIMMERING_MIRAGE_AURA.get());
                output.accept(ModItems.MIRAGE_FATA_SPRITE_SPAWN_EGG.get());
                output.accept(ModItems.CHERUFE_BASALT_CRUST.get());
                output.accept(ModItems.MAGMA_CHERUFE_SPAWN_EGG.get());
                output.accept(ModItems.PHENEX_EMBER_FEATHER.get());
                output.accept(ModItems.SOULFIRE_PHENEX_SPAWN_EGG.get());
                output.accept(ModItems.VOID_WEB_SPINDLE.get());
                output.accept(ModItems.VOID_ARACHNE_SPAWN_EGG.get());
                output.accept(ModItems.BARROW_RUNE_STONE.get());
                output.accept(ModItems.ASH_BARROW_GNOME_SPAWN_EGG.get());
                output.accept(ModItems.MAGMA_ORTHRUS_PELT.get());
                output.accept(ModItems.ORTHRUS_MAGMA_BEAST_SPAWN_EGG.get());
                output.accept(ModItems.CINDER_WISP_CORE.get());
                output.accept(ModItems.ASH_CINDER_WISP_SPAWN_EGG.get());
                output.accept(ModItems.HYDRA_SOUL_GLAND.get());
                output.accept(ModItems.SOUL_SAND_HYDRA_SPAWN_EGG.get());
                output.accept(ModItems.OBSIDIAN_GARGOYLE_WING.get());
                output.accept(ModItems.VOID_SHADOW_GARGOYLE_SPAWN_EGG.get());
                output.accept(ModItems.RUNIC_CRYPT_STONE.get());
                output.accept(ModItems.BARROW_WIGHT_GOLEM_SPAWN_EGG.get());
                output.accept(ModItems.SCORPIOID_TAIL_SPIKE.get());
                output.accept(ModItems.OBSIDIAN_SCORPIOID_SPAWN_EGG.get());
                output.accept(ModItems.WYVERN_SCALE.get());
                output.accept(ModItems.BRIMSTONE_WYVERN_SPAWN_EGG.get());
                output.accept(ModItems.OBSIDIAN_CORE.get());
                output.accept(ModItems.OBSIDIAN_GOLEM_SPAWN_EGG.get());
                output.accept(ModItems.BRASS_DJINN_COLLAR.get());
                output.accept(ModItems.SOULFIRE_DJINN_SPAWN_EGG.get());
                output.accept(ModItems.CHIMERA_VENOM_GLAND.get());
                output.accept(ModItems.BRIMSTONE_CHIMERA_SPAWN_EGG.get());
                output.accept(ModItems.WENDIGO_SKULL_PLATE.get());
                output.accept(ModItems.OBSIDIAN_WENDIGO_SPAWN_EGG.get());

                // Entropica Potions (Frost Resistance, Freezing, Decay, Iron Skin, Eclipse Shroud, Dampening, Galvanic Surge, Barrow Ward, Null Buoyancy, & Radiant Vitality)
                parameters.holders().lookup(Registries.POTION).ifPresent(potionLookup -> {
                    for (String potionId : new String[]{"frost_resistance", "freezing", "decay", "iron_skin", "eclipse_shroud", "dampening", "long_dampening", "galvanic_surge", "long_galvanic_surge", "barrow_ward", "long_barrow_ward", "null_buoyancy", "long_null_buoyancy", "radiant_vitality", "long_radiant_vitality", "strong_radiant_vitality", "tempest_stride", "long_tempest_stride", "spore_clarity", "long_spore_clarity", "mirage_phasing", "long_mirage_phasing", "oasis_renewal", "long_oasis_renewal", "zephyr_weight", "long_zephyr_weight", "sanguine_vigor", "long_sanguine_vigor", "starlight_grace", "long_starlight_grace", "aura_crest", "long_aura_crest", "boreal_vigor", "long_boreal_vigor", "bastion_poise", "long_bastion_poise", "umbral_aegis", "long_umbral_aegis", "strong_umbral_aegis", "vapor_veil", "long_vapor_veil", "strong_vapor_veil", "mire_ward", "long_mire_ward", "strong_mire_ward", "rift_stride", "long_rift_stride", "strong_rift_stride", "luminous_bastion", "long_luminous_bastion", "strong_luminous_bastion", "tempest_ward", "long_tempest_ward", "strong_tempest_ward", "mycelial_ward", "long_mycelial_ward", "strong_mycelial_ward", "polarized_sight", "long_polarized_sight", "resin_stride", "long_resin_stride"}) {
                        potionLookup.get(net.minecraft.resources.ResourceKey.create(
                                Registries.POTION,
                                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Entropica.MODID, potionId)
                        )).ifPresent(holder -> {
                            output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION, holder));
                            output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.SPLASH_POTION, holder));
                            output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.LINGERING_POTION, holder));
                            output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.TIPPED_ARROW, holder));
                        });
                    }
                });
            }).build());

    public static final RegistrySupplier<CreativeModeTab> SPELLGEMS_TAB = CREATIVE_MODE_TABS.register("spellgems_tab", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 2)
            .title(Component.translatable("itemGroup.entropica.spellgems"))
            .icon(ddraig.net.entropica.spell.CreativeSpellgemCatalog::createTabIconStack)
            .displayItems((parameters, output) -> {
                // Row 1: Quick-grab casting apparatuses & spellcrafting workstations for immediate Creative testing
                output.accept(ModItems.ARCANUM_FOCUS.get());
                output.accept(ModItems.SPELL_WAND.get());
                output.accept(ModItems.SPELL_STAFF.get());
                output.accept(ModItems.SPELL_GRIMOIRE.get());
                output.accept(ModItems.BLANK_SPELLGEM.get());
                output.accept(ModBlocks.ARCANE_SCRIBING_TABLE.get());
                output.accept(ModBlocks.RUNIC_ANVIL.get());
                output.accept(ModBlocks.AUTOCAST_PEDESTAL_STONE.get());
                output.accept(ModBlocks.AUTOCAST_PEDESTAL_ASTRAL_SLATE.get());

                // Single-Materia-locked Spellgems across all Forms, Delivery Vectors, Triggers & Core Effects (fixed 16m length)
                ddraig.net.entropica.spell.CreativeSpellgemCatalog.populateCreativeTab(output);
            }).build());

    private static boolean isAestheticItem(Item item) {
        if (item == null) return false;
        return ddraig.net.entropica.registry.AestheticGlassRegistry.ALL_GLASS_ITEMS.stream().anyMatch(sup -> sup != null && sup.get() == item);
    }

    private static boolean isWorldItem(Item item) {
        if (item == null) return false;
        net.minecraft.resources.ResourceLocation key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
        if (key == null) return false;
        String path = key.getPath();

        if (path.equals("zephyr_glass_grass") || path.equals("glass_sand")) {
            return true;
        }

        if (path.contains("core") || path.contains("glass") || path.contains("machine") || path.contains("pipe")) {
            return false;
        }

        return path.equals("materia_blessing") ||
               path.equals("greater_materia_blessing") ||
               path.endsWith("_ore") ||
               path.contains("aeterium") ||
               path.contains("ignisite") ||
               path.contains("mortisite") ||
               path.equals("aegis_crystal_block") ||
               path.equals("aegis_crystal_bud") ||
               path.equals("aegis_crystal_cluster") ||
               path.equals("glacial_heart_root") ||
               path.equals("shielding_bramble") ||
               path.equals("glimmer_ice") ||
               path.equals("coarse_gravel") ||
               path.equals("mist_veil_fern") ||
               path.equals("rotten_ice") ||
               path.equals("blighted_packed_ice") ||
               path.equals("necrotic_slime_patch") ||
               path.equals("frozen_spruce_branch") ||
               path.equals("aegis_quartz_block") ||
               path.equals("aegis_quartz_cluster") ||
               path.equals("basalt_column") ||
               path.equals("steaming_ice") ||
               path.equals("steaming_spring_stone") ||
               path.equals("vapor_weaver_lichen") ||
               path.equals("steam_vent") ||
               path.equals("fulgurite_ice") ||
               path.equals("fulgurite_pine_log") ||
               path.equals("fulgurite_pine_leaves") ||
               path.equals("necrotic_soil") ||
               path.equals("crypt_grave_root") ||
               path.equals("void_sand") ||
               path.equals("void_sand_turf") ||
               path.equals("void_stone") ||
               path.equals("void_crystal_block") ||
               path.equals("void_crystal_bud") ||
               path.equals("void_crystal_cluster") ||
               path.equals("null_fringe_tussock") ||
               path.equals("radiant_snow_block") ||
               path.equals("radiant_glaze_ice") ||
               path.equals("glazed_amber_leaves") ||
               path.equals("golden_lichen") ||
               path.equals("vitae_spring_stone") ||
               path.equals("fulgurite_block") ||
               path.equals("zephyr_ice") ||
               path.equals("spore_glazed_ice") ||
               path.equals("mirage_ice") ||
               path.equals("spore_wood_log") ||
               path.equals("spore_wood") ||
               path.equals("frozen_spore_leaves") ||
               path.equals("frost_willow_leaves") ||
               path.equals("frost_willow_vines") ||
               path.equals("dust_crusted_ice") ||
               path.equals("grey_sand") ||
               path.equals("wind_blown_dust_scrub") ||
               path.equals("sanguine_ice") ||
               path.equals("red_clay_sand") ||
               path.equals("red_algae") ||
               path.equals("starlight_ice") ||
               path.equals("stardust_crystal_block") ||
               path.equals("stardust_crystal_cluster") ||
               path.equals("rime_star_tussock") ||
               path.equals("cloud_bank_block") ||
               path.equals("silver_needle_carpet") ||
               path.equals("silver_wintergreen") ||
               path.equals("loose_scree_slab") ||
               path.equals("quartz_rubble") ||
               path.equals("quartz_saxifrage") ||
               path.equals("void_quartz_block") ||
               path.equals("budding_void_quartz") ||
               path.equals("small_void_quartz_bud") ||
               path.equals("medium_void_quartz_bud") ||
               path.equals("large_void_quartz_bud") ||
               path.equals("void_quartz_cluster") ||
               path.equals("penumbra_bellwort") ||
               path.equals("geyser_sinter") ||
               path.equals("geyser_spout") ||
               path.equals("alpine_mist_bell") ||
               path.equals("rotten_peat") ||
               path.equals("boreal_heather") ||
               path.equals("fissured_void_rock") ||
               path.equals("void_weaver_vine") ||
               path.equals("null_field_bramble") ||
               path.equals("aureate_calcite") ||
               path.equals("gold_veined_aegis_crystal") ||
               path.equals("gold_veined_aegis_cluster") ||
               path.equals("wind_sheared_fulgurite") ||
               path.equals("charged_fulgurite") ||
               path.equals("fulgurite_bramble") ||
               path.equals("mycelial_taiga_loam") ||
               path.equals("golden_spore_polypore") ||
               path.equals("golden_spore_polypore_slab") ||
               path.equals("yellow_spore_pod") ||
               path.equals("golden_pine_beard") ||
               path.equals("vitreous_stone") ||
               path.equals("mirage_strata_stone") ||
               path.equals("mirage_strata_slab") ||
               path.equals("shimmering_mirage_blossom") ||
               path.equals("resinous_pine_duff") ||
               path.equals("seeping_pine_pitch") ||
               path.equals("amber_sundew") ||
               path.equals("wind_scoured_loess") ||
               path.equals("abrasive_grit_drift") ||
               path.equals("deep_sea_slate") ||
               path.equals("abyssal_lichen") ||
               path.equals("hadal_bell_anemone") ||
               path.equals("abyss_rime_tendril") ||
               path.equals("overgrown_stone") ||
               path.equals("sun_dew_clover") ||
               path.equals("moss_curtain_vine") ||
               path.equals("abyssal_root_stone") ||
               path.equals("lagoon_overgrown_stone") ||
               path.equals("canopy_whisper_tendril") ||
               path.equals("echoing_hush_chime") ||
               path.equals("blighted_bark_mulch") ||
               path.equals("blight_fungal_cap_block") ||
               path.equals("blight_blossom_bell") ||
               path.equals("barrow_heath_turf") ||
               path.equals("cairn_bell_heather") ||
               path.equals("sepulcher_lych_bell") ||
               path.equals("null_clover_turf") ||
               path.equals("rift_plume_grass") ||
               path.equals("phase_snap_bellflower") ||
               path.equals("horizon_phase_waystone") ||
               path.equals("gilded_vitae_turf") ||
               path.equals("golden_pollen_grass") ||
               path.equals("sun_chalice_lily") ||
               path.equals("vitae_core") ||
               path.equals("storm_capacitor") ||
               path.equals("wind_runner_feather") ||
               path.equals("charged_copper_scute") ||
               path.equals("zephyr_feather") ||
               path.equals("sun_dew_prism_lily") ||
               path.equals("mirage_sun_catcher") ||
               path.equals("moss_grown_relic") ||
               path.equals("soft_moss_feather") ||
               path.equals("bark_chameleon_scale") ||
               path.equals("sylvan_boar_hide") ||
               path.equals("amber_tear_orchid") ||
               path.equals("amber_sap_condenser") ||
               path.equals("amber_tear_charm") ||
               path.equals("sylvan_thorn_fur") ||
               path.equals("lichen_coated_claw") ||
               path.equals("dust_woven_talisman") ||
               path.equals("fused_silica_plate") ||
               path.equals("sinew_blade_turf") ||
               path.equals("sinew_blade_turf_slab") ||
               path.equals("sanguine_sap_press") ||
               path.equals("sanguine_heart_root_talisman") ||
               path.equals("nighthaunt_fur") ||
               path.equals("ironwood_heart_core") ||
               path.equals("liquid_starlight_bucket") ||
               path.equals("star_moss_astrolabe_charm") ||
               path.equals("star_dew_condenser") ||
               path.equals("mirage_dust") ||
               path.equals("stardust_whiskers") ||
               path.contains("astral_wood") ||
               path.contains("constellation_wood") ||
               path.contains("rubber") ||
               path.contains("silver_pine") ||
               path.contains("amber") ||
               path.contains("rose") ||
               path.contains("lily") ||
               path.contains("orchid") ||
               path.contains("buttercup") ||
               path.contains("bell") ||
               path.contains("bloom") ||
               path.contains("shrub") ||
               path.contains("cactus") ||
               path.contains("moss") ||
               path.contains("weeproot") ||
               path.contains("succulent") ||
               path.contains("puffball") ||
               path.contains("reed") ||
               path.contains("thistle") ||
               path.contains("marshmallow") ||
               path.contains("sprout") ||
               path.contains("sedge") ||
               path.contains("lantern") ||
               path.contains("mushroom") ||
               path.contains("aloe") ||
               path.contains("shimmerpetal") ||
               path.contains("blossom") ||
               path.contains("sapling") ||
               path.contains("chest") ||
               path.contains("spawn_egg");
    }


}
