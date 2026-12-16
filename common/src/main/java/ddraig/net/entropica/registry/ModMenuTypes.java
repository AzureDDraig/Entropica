package ddraig.net.entropica.registry;

import ddraig.net.entropica.Entropica;
import ddraig.net.entropica.inventory.ArcaneScribingTableMenu;
import ddraig.net.entropica.inventory.AutocastPedestalMenu;
import ddraig.net.entropica.inventory.SynthesizerUserInterfaceMenu;
import ddraig.net.entropica.inventory.barrier.BarrierConfigMenu;
import dev.architectury.registry.menu.MenuRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

public class ModMenuTypes {
    // Create the DeferredRegister for Menu Types
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Entropica.MODID, Registries.MENU);

    // Register the Synthesizer User Interface Menu using MenuRegistry.ofExtended
    public static final RegistrySupplier<MenuType<SynthesizerUserInterfaceMenu>> SYNTHESIZER_USER_INTERFACE_MENU =
            MENU_TYPES.register("synthesizer_user_interface", () -> MenuRegistry.ofExtended(SynthesizerUserInterfaceMenu::new));

    // Register the Barrier Configuration Menu using MenuRegistry.ofExtended
    public static final RegistrySupplier<MenuType<BarrierConfigMenu>> BARRIER_CONFIG_MENU =
            MENU_TYPES.register("barrier_config", () -> MenuRegistry.ofExtended(BarrierConfigMenu::new));

    // Spellcrafting Workstation Menus
    public static final RegistrySupplier<MenuType<ArcaneScribingTableMenu>> ARCANE_SCRIBING_TABLE_MENU =
            MENU_TYPES.register("arcane_scribing_table", () -> MenuRegistry.ofExtended(ArcaneScribingTableMenu::new));

    public static final RegistrySupplier<MenuType<AutocastPedestalMenu>> AUTOCAST_PEDESTAL_MENU =
            MENU_TYPES.register("autocast_pedestal", () -> MenuRegistry.ofExtended(AutocastPedestalMenu::new));

    // Space Ring Portable Dynamic Storage Menu
    public static final RegistrySupplier<MenuType<ddraig.net.entropica.inventory.SpaceRingMenu>> SPACE_RING_MENU =
            MENU_TYPES.register("space_ring", () -> MenuRegistry.ofExtended(ddraig.net.entropica.inventory.SpaceRingMenu::new));
}
